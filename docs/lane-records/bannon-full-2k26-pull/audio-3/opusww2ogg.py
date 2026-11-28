#!/usr/bin/env python3
"""Wwise Opus .wem (fmt 0x3041, OPUSWW) -> standard Ogg Opus (.opus).

vgmstream decodes OPUSWW only via its FFmpeg path (this build has FFmpeg
off, and the FFmpeg build does not fit the local disk quota), so this
script reimplements the demux from vgmstream's own source
(src/meta/wwise.c OPUSWW case + src/coding/ffmpeg_decoder_custom_opus.c):

- the RIFF 'seek' chunk holds ALL frame sizes (u16 each, table_count
  entries, sum == data chunk size); the 'data' chunk holds the Opus
  packets back-to-back in table order.
- output is a standard Ogg Opus stream: OpusHead page (BOS) + OpusTags
  page + one Ogg page per packet, granule = cumulative samples (parsed
  from each packet's Opus TOC byte, RFC 6716 §3.1).
- pre-skip comes from the fmt extra field (usually 312); sample rate is
  fixed 48000; mapping family 0 (mono/stereo).

Usage: opusww2ogg.py <in.wem> <out.opus>  (or --all DIR --outdir DIR)
"""
import os
import struct
import sys

# Opus TOC config (bits 3-7) -> frame duration in ms (RFC 6716 §3.1)
FRAME_MS = ([10, 20, 40, 60] * 3 + [10, 20, 10, 20] +
            [2.5, 5, 10, 20] * 4)
assert len(FRAME_MS) == 32


def packet_samples(pkt):
    """Samples in one Opus packet at 48 kHz, from its TOC byte."""
    if not pkt:
        return 0
    toc = pkt[0]
    config = (toc >> 3) & 0x1F
    code = toc & 0x03
    if code == 0:
        frames = 1
    elif code in (1, 2):
        frames = 2
    else:
        frames = pkt[1] & 0x3F if len(pkt) > 1 else 1
    return int(frames * FRAME_MS[config] * 48)


# --- Ogg CRC (poly 0x04C11DB7, MSB-first, init 0) ---
def _make_crc_table():
    table = []
    for i in range(256):
        r = i << 24
        for _ in range(8):
            r = ((r << 1) ^ 0x04C11DB7) & 0xFFFFFFFF if r & 0x80000000 else (r << 1) & 0xFFFFFFFF
        table.append(r)
    return table


CRC_TABLE = _make_crc_table()


def ogg_crc(data):
    crc = 0
    for b in data:
        crc = ((crc << 8) ^ CRC_TABLE[((crc >> 24) ^ b) & 0xFF]) & 0xFFFFFFFF
    return crc


def ogg_page(payload, seq, granule, bos=False, eos=False):
    """One Ogg page holding a single packet (vgmstream's layout)."""
    flags = (2 if bos else 0) | (4 if eos else 0)
    # lacing values: 255-chunks, trailing 0 if size is an exact multiple of 255
    seg = []
    n = len(payload)
    while True:
        take = min(n, 255)
        seg.append(take)
        n -= take
        if n == 0:
            if take == 255:
                seg.append(0)
            break
    header = bytearray()
    header += b'OggS'
    header.append(0)                    # version
    header.append(flags)
    header += struct.pack('<Q', granule)
    header += struct.pack('<I', 0x7667)  # serial (vgmstream's)
    header += struct.pack('<I', seq)
    header += struct.pack('<I', 0)       # crc placeholder
    header.append(len(seg))
    header += bytes(seg)
    page = bytes(header) + payload
    crc = ogg_crc(page)
    page = page[:22] + struct.pack('<I', crc) + page[26:]
    return page


def parse_wem(path):
    d = open(path, 'rb').read()
    assert d[:4] == b'RIFF' and d[8:12] == b'WAVE', 'not a RIFF/WAVE file'
    chunks = {}
    pos = 12
    while pos + 8 <= len(d):
        tag = d[pos:pos + 4].decode('latin1')
        size = struct.unpack_from('<I', d, pos + 4)[0]
        chunks[tag] = (pos + 8, size)
        pos += 8 + size + (size % 2)
    fmt_off, fmt_size = chunks['fmt ']
    assert struct.unpack_from('<H', d, fmt_off)[0] == 0x3041, 'not OPUSWW (fmt 0x3041)'
    channels = struct.unpack_from('<H', d, fmt_off + 2)[0]
    assert channels <= 2, f'{channels} channels: mapping family 0 only supports mono/stereo'
    num_samples = struct.unpack_from('<i', d, fmt_off + 0x18)[0]
    table_count = struct.unpack_from('<I', d, fmt_off + 0x1c)[0]
    skip = struct.unpack_from('<H', d, fmt_off + 0x20)[0]
    assert d[fmt_off + 0x22] == 1, 'unsupported OPUSWW codec version'
    seek_off, seek_size = chunks['seek']
    assert seek_size // 2 == table_count, 'seek table size mismatch'
    table = struct.unpack_from(f'<{table_count}H', d, seek_off)
    data_off, data_size = chunks['data']
    assert sum(table) == data_size, f'frame sizes sum {sum(table)} != data size {data_size}'
    return {'channels': channels, 'num_samples': num_samples, 'skip': skip,
            'table': table, 'data': d[data_off:data_off + data_size]}


def convert(in_path, out_path):
    w = parse_wem(in_path)
    # OpusHead (19 bytes, mapping family 0)
    head = (b'OpusHead' + bytes([1, w['channels']]) +
            struct.pack('<H', w['skip']) + struct.pack('<I', 48000) +
            struct.pack('<h', 0) + bytes([0]))
    vendor = b'bannon-audio2k'
    comment = b'ENCODER=opusww2ogg (Wwise OPUSWW demux)'
    tags = (b'OpusTags' + struct.pack('<I', len(vendor)) + vendor +
            struct.pack('<I', 1) + struct.pack('<I', len(comment)) + comment)
    out = bytearray()
    out += ogg_page(head, 0, 0, bos=True)
    out += ogg_page(tags, 1, 0)
    off = 0
    granule = 0
    for i, size in enumerate(w['table']):
        pkt = w['data'][off:off + size]
        off += size
        granule += packet_samples(pkt)
        eos = (i == len(w['table']) - 1)
        out += ogg_page(pkt, 2 + i, granule, eos=eos)
    with open(out_path, 'wb') as f:
        f.write(out)
    return {'packets': len(w['table']), 'samples': granule,
            'declared_samples': w['num_samples'],
            'duration_s': round(granule / 48000, 2),
            'channels': w['channels'], 'skip': w['skip']}


def main(argv):
    if len(argv) == 3 and argv[1] == '--all':
        src, outdir = argv[2], argv[3] if len(argv) > 3 else None
        raise SystemExit('use: opusww2ogg.py <in.wem> <out.opus>')
    if len(argv) != 3:
        print(__doc__)
        return 2
    info = convert(argv[1], argv[2])
    print(f"{os.path.basename(argv[1])} -> {argv[2]}: {info['packets']} packets, "
          f"{info['duration_s']}s, declared {info['declared_samples']} samples "
          f"vs computed {info['samples']}")
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv))
