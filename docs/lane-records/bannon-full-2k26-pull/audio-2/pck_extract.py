#!/usr/bin/env python3
"""Extract Wwise AKPK (.pck) packages -> .bnk / .wem files + JSON inventory.

Format per bnnm/wwiser-utils wwise_pck_extractor.bms (v2, Nicknine/bnnm):
  Header: "AKPK", u32 header_size, u32 flag, u32 sec1(langs), u32 sec2(banks),
          u32 sec3(sounds), [u32 sec4(externals) if sec1+sec2+sec3+0x10 < header_size]
  Langs:  u32 count, then (u32 str_offset rel. to section start, u32 lang_id) x N;
          names are UTF-8 (or UTF-16) strings at those offsets.
  Tables (banks/sounds/externals): u32 count, then entries of
          (SECTION_SIZE-4)/COUNT bytes each:
    normal (0x14): u32 id, u32 block_size, u32 size, u32 offset_blocks, u32 lang_id
    alt    (0x18): u32 id, u32 block_size, u64 size, u32 offset_blocks, u32 lang_id
          real offset = offset_blocks * block_size (if block_size != 0).
  Output names: <id>.<ext>, under <lang>/ when lang_id != 0.

Usage: pck_extract.py <file.pck>... [--out DIR] [--inventory FILE.json] [--list-only]
"""
import json
import os
import struct
import sys

def u32(b, o, le=True):
    return struct.unpack_from('<I' if le else '>I', b, o)[0]

def u64(b, o, le=True):
    return struct.unpack_from('<Q' if le else '>Q', b, o)[0]

def parse_pck(path):
    data = open(path, 'rb').read()
    if data[:4] != b'AKPK':
        raise ValueError(f'{path}: not AKPK (magic {data[:4]!r})')
    # endianness guess: value at 0x08 should be small (flag, usually 1)
    le = u32(data, 8, True) < 0x10000
    header_size = u32(data, 4, le)
    flag = u32(data, 8, le)
    sec1 = u32(data, 0x0C, le)
    sec2 = u32(data, 0x10, le)
    sec3 = u32(data, 0x14, le)
    pos = 0x18
    sec4 = 0
    if sec1 + sec2 + sec3 + 0x10 < header_size:
        sec4 = u32(data, 0x18, le)
        pos = 0x1C
    langs = {}
    # languages section
    lang_start = pos
    nlang = u32(data, pos, le)
    pos += 4
    lang_entries = []
    for _ in range(nlang):
        off = u32(data, pos, le); lid = u32(data, pos + 4, le)
        lang_entries.append((off, lid))
        pos += 8
    for off, lid in lang_entries:
        p = lang_start + off
        # UTF-16 detect: null in first two bytes
        if data[p] == 0 or data[p + 1] == 0:
            end = p
            while not (data[end] == 0 and data[end + 1] == 0):
                end += 2
            name = data[p:end].decode('utf-16-le', 'replace')
        else:
            end = data.index(b'\x00', p)
            name = data[p:end].decode('utf-8', 'replace')
        langs[lid] = name
    pos = lang_start + sec1

    def parse_table(section_size, ext, is_externals=False):
        nonlocal pos
        entries = []
        if section_size == 0:
            return entries
        count = u32(data, pos, le)
        pos += 4
        if count == 0:
            return entries
        entry_size = (section_size - 4) // count
        alt = (entry_size == 0x18)
        for _ in range(count):
            if alt and is_externals:
                if le:
                    id2 = u32(data, pos, le); id1 = u32(data, pos + 4, le)
                else:
                    id1 = u32(data, pos, le); id2 = u32(data, pos + 4, le)
                fid = (id1 << 32) | id2
                block_size = u32(data, pos + 8, le)
                size = u32(data, pos + 12, le)
                off_blocks = u32(data, pos + 16, le)
                lang_id = u32(data, pos + 20, le)
            elif alt:
                fid = u32(data, pos, le)
                block_size = u32(data, pos + 4, le)
                size = u64(data, pos + 8, le)
                off_blocks = u32(data, pos + 16, le)
                lang_id = u32(data, pos + 20, le)
            else:
                fid = u32(data, pos, le)
                block_size = u32(data, pos + 4, le)
                size = u32(data, pos + 8, le)
                off_blocks = u32(data, pos + 12, le)
                lang_id = u32(data, pos + 16, le)
            offset = off_blocks * block_size if block_size else off_blocks
            entries.append({'id': fid, 'size': size, 'offset': offset,
                            'lang_id': lang_id, 'ext': ext,
                            'lang': langs.get(lang_id, '')})
            pos += entry_size
        return entries

    banks = parse_table(sec2, 'bnk')
    sounds = parse_table(sec3, 'wem')
    externals = parse_table(sec4, 'wem', is_externals=True)
    return {'file': os.path.basename(path), 'bytes': len(data),
            'header_size': header_size, 'flag': flag, 'little_endian': le,
            'sec_sizes': [sec1, sec2, sec3, sec4], 'langs': langs,
            'banks': banks, 'sounds': sounds, 'externals': externals,
            '_data': data}

def codec_of(chunk):
    """Best-effort codec tag from the first bytes of a .wem (RIFF) blob."""
    if chunk[:4] not in (b'RIFF', b'RIFX'):
        return 'non-riff:' + chunk[:4].hex()
    # find "fmt " chunk
    try:
        i = chunk.index(b'fmt ')
        code = struct.unpack_from('<H', chunk, i + 8)[0]
        ch = struct.unpack_from('<H', chunk, i + 10)[0]
        sr = struct.unpack_from('<I', chunk, i + 12)[0]
        return f'fmt=0x{code:04x} ch={ch} sr={sr}'
    except ValueError:
        return 'riff-no-fmt'

def main(argv):
    files, outdir, inv_path, list_only = [], None, None, False
    i = 0
    while i < len(argv):
        a = argv[i]
        if a == '--out':
            outdir = argv[i + 1]; i += 2
        elif a == '--inventory':
            inv_path = argv[i + 1]; i += 2
        elif a == '--list-only':
            list_only = True; i += 1
        else:
            files.append(a); i += 1
    if not files:
        print(__doc__); return 2
    all_inv = []
    for path in files:
        info = parse_pck(path)
        data = info.pop('_data')
        base = os.path.splitext(os.path.basename(path))[0]
        dest = os.path.join(outdir, base) if outdir else base
        n_bnk = len(info['banks']); n_wem = len(info['sounds']) + len(info['externals'])
        print(f"{info['file']}: {len(data)} B, header={info['header_size']}, "
              f"langs={info['langs']}, banks={n_bnk}, sounds={len(info['sounds'])}, "
              f"externals={len(info['externals'])}")
        for group in ('banks', 'sounds', 'externals'):
            for e in info[group]:
                blob = data[e['offset']:e['offset'] + e['size']]
                e['codec'] = codec_of(blob)
                e['magic'] = blob[:4].decode('latin1')
                if not list_only:
                    sub = os.path.join(dest, e['lang']) if e['lang'] else dest
                    os.makedirs(sub, exist_ok=True)
                    with open(os.path.join(sub, f"{e['id']}.{e['ext']}"), 'wb') as f:
                        f.write(blob)
        if not list_only:
            print(f"  -> extracted {n_bnk} bnk + {n_wem} wem into {dest}/")
        all_inv.append(info)
    if inv_path:
        with open(inv_path, 'w') as f:
            json.dump(all_inv, f, indent=1)
        print(f"inventory -> {inv_path}")
    return 0

if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
