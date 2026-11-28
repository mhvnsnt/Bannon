#!/usr/bin/env python3
"""Scan Wwise .bnk files: BKHD version, DIDX media, HIRC object histogram.

Best-effort; prints structure only (no audio decode). For Sound objects
(type 2) in modern banks (>= v112): u32 pluginID, u8 streamType, u32 audioID,
u32 sourceID — the audioID is the .wem ID the sound plays.
Usage: bnk_scan.py <file.bnk>...
"""
import struct
import sys
from collections import Counter

HIRC_NAMES = {1: 'Settings', 2: 'Sound', 3: 'EventAction', 4: 'Event',
              5: 'RandomContainer', 6: 'SwitchContainer', 7: 'ActorMixer',
              8: 'AudioBus', 9: 'BlendContainer', 10: 'MusicSegment',
              11: 'MusicTrack', 12: 'MusicSwitch', 13: 'MusicPlaylist',
              14: 'Attenuation', 15: 'Effect', 16: 'AuxBus'}


def chunks(data):
    pos = 0
    out = []
    while pos + 8 <= len(data):
        tag = data[pos:pos + 4].decode('latin1')
        size = struct.unpack_from('<I', data, pos + 4)[0]
        out.append((tag, pos + 8, size))
        pos += 8 + size
    return out


def scan(path):
    data = open(path, 'rb').read()
    info = {'file': path, 'bytes': len(data)}
    hirc_types = Counter()
    audio_ids = []
    didx = []
    version = None
    info['chunks'] = [t for t, _, _ in chunks(data)]
    for tag, off, size in chunks(data):
        if tag == 'BKHD':
            # BKHD: u32 version, u32 bankID, ... (version first)
            version = struct.unpack_from('<I', data, off)[0]
            info['bank_version'] = version
            info['bank_id'] = struct.unpack_from('<I', data, off + 4)[0]
        elif tag == 'DIDX':
            n = size // 12
            for i in range(n):
                mid, o, s = struct.unpack_from('<III', data, off + i * 12)
                didx.append((mid, o, s))
            info['didx_media'] = n
        elif tag == 'HIRC':
            count = struct.unpack_from('<I', data, off)[0]
            info['hirc_objects'] = count
            p = off + 4
            for _ in range(count):
                if p + 9 > off + size:
                    break
                otype = data[p]
                osize = struct.unpack_from('<I', data, p + 1)[0]
                oid = struct.unpack_from('<I', data, p + 5)[0]
                hirc_types[otype] += 1
                if otype == 2 and osize >= 17:
                    # modern layout: pluginID u32, streamType u8, audioID u32, sourceID u32
                    plugin = struct.unpack_from('<I', data, p + 9)[0]
                    stream = data[p + 13]
                    audio_id = struct.unpack_from('<I', data, p + 14)[0]
                    audio_ids.append(audio_id)
                p += 5 + osize
    info['hirc_types'] = {HIRC_NAMES.get(k, f'type{k}'): v for k, v in sorted(hirc_types.items())}
    info['sound_audio_ids'] = sorted(set(audio_ids))
    info['didx_ids'] = sorted(m for m, _, _ in didx)
    return info


if __name__ == '__main__':
    for path in sys.argv[1:]:
        info = scan(path)
        print(f"{info['file']} ({info['bytes']} B) bank_version={info.get('bank_version')} "
              f"bank_id={info.get('bank_id')} chunks={info.get('chunks')} didx={info.get('didx_media', 0)} "
              f"hirc={info.get('hirc_objects', 0)}")
        print(f"  hirc types: {info['hirc_types']}")
        print(f"  sound->wem ids ({len(info['sound_audio_ids'])}): {info['sound_audio_ids'][:40]}"
              f"{'...' if len(info['sound_audio_ids']) > 40 else ''}")
        if info.get('didx_ids'):
            print(f"  embedded wem ids ({len(info['didx_ids'])}): {info['didx_ids'][:20]}")
