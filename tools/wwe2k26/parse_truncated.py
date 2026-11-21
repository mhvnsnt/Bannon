"""Parse truncated multi-part archives to rescue small entries (.arenaprofile).

ZIP: walk local file headers sequentially; decompress deflate entries whose
  data lies fully inside the downloaded part.
RAR5: walk block headers; slice a target entry (+ main header) into a minimal
  .rar and let libarchive decompress it. Fails on solid archives (by design).
"""
import struct, sys, zlib, os

def read_vint(buf, off):
    result = 0; shift = 0
    while True:
        b = buf[off]; off += 1
        result |= (b & 0x7F) << shift
        if not (b & 0x80): break
        shift += 7
    return result, off

def rar5_entries(path):
    """Yield (name, data_off, data_size, unpacked_size, hdr_off, hdr_total, flags)."""
    data = open(path, 'rb').read()
    assert data[:8] == b'Rar!\x1a\x07\x01\x00', "not RAR5"
    off = 8
    entries = []
    main_hdr = None
    while off + 4 < len(data):
        hdr_start = off
        off += 4  # header crc32
        try:
            hdr_size, off = read_vint(data, off)
            hdr_type, off = read_vint(data, off)
            hdr_flags, off = read_vint(data, off)
        except IndexError:
            break
        hdr_end = hdr_start + 4 + hdr_size
        data_size = 0
        if hdr_type == 1:  # main header
            main_hdr = (hdr_start, hdr_end)
            # archive flags vint follows
            try:
                aflags, _ = read_vint(data, off)
                main_hdr = (hdr_start, hdr_end, aflags)
            except IndexError:
                pass
        elif hdr_type in (2, 3):  # file / service header
            try:
                fflags, p = read_vint(data, off)
                unpacked, p = read_vint(data, p)
                attrs, p = read_vint(data, p)
                if fflags & 0x02:  # mtime present
                    p += 4
                if fflags & 0x04:  # data crc present
                    p += 4
                compinfo, p = read_vint(data, p)
                hostos, p = read_vint(data, p)
                name_len, p = read_vint(data, p)
                name = data[p:p+name_len].decode('utf-8', 'replace')
                p += name_len
                extra_size, p = read_vint(data, p)
                data_size, p = read_vint(data, p)
                entries.append(dict(name=name, data_off=hdr_end, data_size=data_size,
                                    unpacked=unpacked, hdr_off=hdr_start, hdr_total=hdr_end-hdr_start,
                                    flags=fflags, type=hdr_type))
            except IndexError:
                break
        elif hdr_type == 5:  # end header
            break
        off = hdr_end + data_size
        if data_size == 0 and hdr_type not in (1,):
            # no data: next block starts at hdr_end (already)
            pass
        if off <= hdr_start:
            break
    return main_hdr, entries

def zip_entries(path):
    """Yield local-header entries: (name, method, flags, comp, uncomp, data_off)."""
    data = open(path, 'rb').read()
    off = 0
    entries = []
    while off + 30 <= len(data):
        if data[off:off+4] != b'PK\x03\x04':
            # scan forward for next local header
            nxt = data.find(b'PK\x03\x04', off + 1)
            if nxt < 0: break
            off = nxt
        (ver, flags, method, mtime, mdate, crc, comp, uncomp, nlen, elen) = struct.unpack('<HHHHHIIIHH', data[off+4:off+30])
        name = data[off+30:off+30+nlen].decode('utf-8', 'replace')
        data_off = off + 30 + nlen + elen
        entries.append(dict(name=name, method=method, flags=flags, comp=comp, uncomp=uncomp, data_off=data_off))
        if comp == 0 and (flags & 0x08):
            # data descriptor: size unknown; can't walk reliably
            entries[-1]['unknown_size'] = True
            break
        off = data_off + comp
    return entries

if __name__ == '__main__':
    base = '/home/hatch/workspace/bannon-verify-and-complete/lanes/mod-content-hunt/downloads/pwm_arenas'
    print("== WM20 RAR5 ==")
    mh, ents = rar5_entries(os.path.join(base, 'wrestlemania-20-2k26.zip'))
    print("main header:", mh)
    for e in ents:
        print(f"  {e['data_size']:>10} comp  {e['unpacked']:>10} raw  {e['name']}")
    print("== Colosseum ZIP ==")
    for e in zip_entries(os.path.join(base, 'the-colosseum-2k26.zip')):
        print(f"  {e['comp']:>10} comp  {e['uncomp']:>10} raw  m{e['method']} f{e['flags']}  {e['name']}")
