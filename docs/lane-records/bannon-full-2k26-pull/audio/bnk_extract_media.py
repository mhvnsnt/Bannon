#!/usr/bin/env python3
"""Extract embedded .wem media from Wwise .bnk DATA chunks (via DIDX index).

Usage: bnk_extract_media.py <file.bnk>... --out DIR [--inventory FILE.json]
Output: <out>/<bank-id>/<media-id>.wem (+ JSON inventory with codec tags).
"""
import json
import os
import struct
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pck_extract import codec_of  # noqa: E402


def extract_media(path, outdir):
    data = open(path, 'rb').read()
    bank_id = os.path.splitext(os.path.basename(path))[0]
    # walk chunks
    pos = 0
    didx = []
    data_off = None
    while pos + 8 <= len(data):
        tag = data[pos:pos + 4].decode('latin1')
        size = struct.unpack_from('<I', data, pos + 4)[0]
        if tag == 'DIDX':
            for i in range(size // 12):
                mid, o, s = struct.unpack_from('<III', data, pos + 8 + i * 12)
                didx.append((mid, o, s))
        elif tag == 'DATA':
            data_off = pos + 8
        pos += 8 + size
    out = []
    if not didx or data_off is None:
        return out
    dest = os.path.join(outdir, bank_id)
    os.makedirs(dest, exist_ok=True)
    for mid, o, s in didx:
        blob = data[data_off + o:data_off + o + s]
        # STUB FILTER (verified 2026-11-22): most bank-embedded entries are
        # stream stubs — the RIFF header declares the FULL file size while the
        # bank holds only the first ~3 KB. A complete file's declared RIFF
        # size matches the stored size; skip anything declaring much more.
        if len(blob) >= 8 and blob[:4] == b'RIFF':
            declared = struct.unpack_from('<I', blob, 4)[0] + 8
            if declared > s + 8:
                continue
        with open(os.path.join(dest, f'{mid}.wem'), 'wb') as f:
            f.write(blob)
        out.append({'id': mid, 'size': s, 'bank': bank_id,
                    'codec': codec_of(blob), 'magic': blob[:4].decode('latin1')})
    return out


def main(argv):
    files, outdir, inv_path = [], None, None
    i = 0
    while i < len(argv):
        a = argv[i]
        if a == '--out':
            outdir = argv[i + 1]; i += 2
        elif a == '--inventory':
            inv_path = argv[i + 1]; i += 2
        else:
            files.append(a); i += 1
    if not files or not outdir:
        print(__doc__)
        return 2
    all_media = []
    for path in files:
        media = extract_media(path, outdir)
        print(f'{os.path.basename(path)}: {len(media)} embedded wem')
        all_media.extend(media)
    print(f'TOTAL embedded wem: {len(all_media)}')
    if inv_path:
        json.dump(all_media, open(inv_path, 'w'), indent=1)
        print(f'inventory -> {inv_path}')
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
