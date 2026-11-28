#!/usr/bin/env python3
"""Recursive FlatBuffers walker for MoveSetPatch.jsfb.

For each 4-byte field, tries: nested table (soffset -> plausible vtable),
vector (sane count), else scalar. Prints the full tree.
"""
import struct, sys

d = open('/home/hatch/workspace/moveset-library-2k/work/vm-data/MoveSetPatch.jsfb', 'rb').read()
N = len(d)

def u32(o): return struct.unpack_from('<I', d, o)[0]
def i32(o): return struct.unpack_from('<i', d, o)[0]
def u16(o): return struct.unpack_from('<H', d, o)[0]

def vtable_ok(vt):
    if vt < 0 or vt + 4 > N:
        return False
    vlen, olen = u16(vt), u16(vt + 2)
    if vlen < 4 or vlen > 64 or vlen % 2 or olen < 4 or olen > 512:
        return False
    if vt + vlen > N:
        return False
    nf = (vlen - 4) // 2
    offs = [u16(vt + 4 + 2*i) for i in range(nf)]
    return all(o == 0 or 4 <= o < olen for o in offs)

def read_vtable(tpos):
    vt = tpos - i32(tpos)
    vlen, olen = u16(vt), u16(vt + 2)
    nf = (vlen - 4) // 2
    return vt, olen, [u16(vt + 4 + 2*i) for i in range(nf)]

def walk_table(tpos, depth, label):
    pad = '  ' * depth
    vt, olen, offs = read_vtable(tpos)
    print(f'{pad}{label} table@{tpos} (vt@{vt} olen={olen} nfields={len(offs)})')
    for fi, fo in enumerate(offs):
        if fo == 0:
            print(f'{pad}  f{fi}: <absent>')
            continue
        nxt = [x for x in offs if x > fo] + [olen]
        sz = min(nxt) - fo
        fp = tpos + fo
        if sz == 1:
            print(f'{pad}  f{fi}: u8={d[fp]}')
        elif sz == 2:
            print(f'{pad}  f{fi}: u16={u16(fp)}')
        elif sz == 4:
            v = u32(fp)
            tgt = fp + v
            # nested table?
            if 0 <= tgt < N - 4 and vtable_ok(tgt - i32(tgt)):
                print(f'{pad}  f{fi}: uoffset->{tgt} TABLE:')
                walk_table(tgt, depth + 2, f'f{fi}')
            elif 0 <= tgt < N - 4 and 0 <= u32(tgt) <= 1000:
                n = u32(tgt)
                # vector of tables? check first element as uoffset
                elems = [u32(tgt + 4 + 4*i) for i in range(min(n, 12))]
                is_tbl_vec = n > 0 and all(
                    0 <= tgt + 4 + 4*i + e < N and vtable_ok(tgt + 4 + 4*i + e - i32(tgt + 4 + 4*i + e))
                    for i, e in enumerate(elems))
                if is_tbl_vec:
                    print(f'{pad}  f{fi}: uoffset->{tgt} VECTOR of {n} tables:')
                    for i, e in enumerate(elems):
                        walk_table(tgt + 4 + 4*i + e, depth + 2, f'[{i}]')
                    if n > 12:
                        print(f'{pad}    ... ({n-12} more)')
                else:
                    print(f'{pad}  f{fi}: uoffset->{tgt} VECTOR len={n} u32s={elems[:12]}')
            else:
                print(f'{pad}  f{fi}: u32 scalar={v}')
        elif sz == 8:
            print(f'{pad}  f{fi}: u64={struct.unpack_from("<Q", d, fp)[0]}')
        else:
            print(f'{pad}  f{fi}: sz={sz} bytes={d[fp:fp+sz].hex()}')

root = u32(0)
print(f'file {N} bytes, identifier={d[4:8]!r}, root@{root}')
walk_table(root, 0, 'root')
