#!/usr/bin/env python3
"""Rename .mdl meshes by patching the TEXT/ATEXT string table (workdir copies).

WHY (found 2026-11-21, wave-3b): some 2K22-2K24 .mdl mods name every mesh
"ObjectN" instead of the semantic M_* names, and two meshes can share one
name. The converter merges by mesh NAME (last wins), so Khali's base file
lost its HEAD mesh (Object0, 3936v) and one eye mesh (Object0, 450v) to the
attire's HAIR mesh (Object0, 4884v) — the GLB came out headless. The
texture step also maps by name, so ObjectN meshes resolve 0 textures.

This script appends semantic names to the file's string table and repoints
each named model's shape_idx at its new string. Existing string indices are
unchanged (new strings append at the end), so bone names and attribute
semantics are untouched. The converter itself is NOT modified. The patched
.mdl is a workdir intermediate — it does NOT land in the repo.

Usage: python3 rename_mdl_meshes.py <in.mdl> <out.mdl> <model_idx:new_name> ...
  e.g. python3 rename_mdl_meshes.py base.mdl base_renamed.mdl 0:M_Body 5:M_Head
Model indices are the MBfD order (0-based) as the converter sees them.
"""
import os
import struct
import sys


def u32(d, o):
    return struct.unpack_from('<I', d, o)[0]


def find_strtab(d):
    """(tag, off, size, count, base) — same validation as mcd._find_strtab,
    simplified: take the FIRST candidate that validates."""
    cands = []
    i = d.find(b'ATEXT')
    while i != -1:
        cands.append((i, 'ATEXT'))
        i = d.find(b'ATEXT', i + 1)
    i = d.find(b'TEXT')
    while i != -1:
        if d[i - 1:i] != b'A':
            cands.append((i, 'TEXT'))
        i = d.find(b'TEXT', i + 1)
    cands.sort()
    for off, tag in cands:
        tl = len(tag)
        hdr = tl + 4
        size = u32(d, off + tl)
        count = u32(d, off + tl + 4)
        if not (0 < count <= 200000):
            continue
        if size < 4 * count + 4 or off + hdr + size > len(d):
            continue
        offs_start = off + hdr + 4
        base = offs_start + 4 * count
        o0 = u32(d, offs_start)
        o_last = u32(d, offs_start + 4 * (count - 1))
        if o0 >= size or o_last >= size:
            continue
        e = d.find(b'\x00', base + o0)
        if e == -1 or e - (base + o0) > 256:
            continue
        return tag, off, size, count, base
    raise ValueError('no valid string table found')


def main():
    src, dst = sys.argv[1], sys.argv[2]
    renames = {}
    for arg in sys.argv[3:]:
        idx, name = arg.split(':', 1)
        renames[int(idx)] = name
    d = open(src, 'rb').read()
    assert d[:4] in (b'MDL!', b'MCD!'), '%s is not MCD/MDL' % src
    tag, off, size, count, base = find_strtab(d)
    hdr = len(tag) + 4
    offs_start = off + hdr + 4
    # Read the existing strings
    offs = [u32(d, offs_start + 4 * i) for i in range(count)]
    strings = []
    for o in offs:
        e = d.find(b'\x00', base + o)
        strings.append(d[base + o:e])
    # Append the new names (dedupe: same name twice reuses one entry)
    new_index = {}
    for idx in sorted(renames):
        name = renames[idx].encode()
        if name in strings:
            new_index[idx] = strings.index(name)
        else:
            new_index[idx] = len(strings)
            strings.append(name)
    new_count = len(strings)
    # Rebuild the table: [tag][size][count][offsets][strings]
    new_offs_start = off + hdr + 4
    new_base = new_offs_start + 4 * new_count
    blob = b''.join(s + b'\x00' for s in strings)
    new_size = 4 + 4 * new_count + len(blob)
    new_offs = []
    pos = 0
    for s in strings:
        new_offs.append(pos)
        pos += len(s) + 1
    table = bytearray()
    table += tag.encode()
    table += struct.pack('<I', new_size)
    table += struct.pack('<I', new_count)
    for o in new_offs:
        table += struct.pack('<I', o)
    table += blob
    assert len(table) == hdr + new_size
    # Splice the new table in; everything after the old table shifts.
    old_end = off + hdr + size
    shift = len(table) - (old_end - off)
    out = bytearray(d[:off]) + table + d[old_end:]
    # Repoint each renamed model's shape_idx. Use the converter's own parser
    # to find the model record offsets (mod['off']) in the ORIGINAL file;
    # records sit after the strtab, so they shift by the same delta.
    sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)),
                                    'tools', 'mcd2glb'))
    import mcd as _mcd
    _mcd.MCD._parse_lods = lambda self: None
    parsed = _mcd.MCD(src)
    for mi, name in sorted(renames.items()):
        mod = parsed.models[mi]
        rec_off = mod['off'] + shift
        old_idx = u32(out, rec_off)
        assert old_idx == mod['shape_idx'], \
            f'model {mi}: record mismatch ({old_idx} != {mod["shape_idx"]})'
        struct.pack_into('<I', out, rec_off, new_index[mi])
        print(f'  model {mi}: shape_idx {old_idx} -> {new_index[mi]} ({name})')
    open(dst, 'wb').write(bytes(out))
    print(f'{src}: strtab {tag} {count} -> {new_count} strings, '
          f'file {len(d)} -> {len(out)} B (shift {shift:+d}) -> {dst}')


if __name__ == '__main__':
    main()
