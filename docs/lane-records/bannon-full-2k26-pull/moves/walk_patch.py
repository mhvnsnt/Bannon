#!/usr/bin/env python3
"""Generic FlatBuffers (.jsfb) structure dump — crack MoveSetPatch.jsfb (536B)."""
import struct, sys

def u32(d, o): return struct.unpack_from('<I', d, o)[0]
def i32(d, o): return struct.unpack_from('<i', d, o)[0]
def u16(d, o): return struct.unpack_from('<H', d, o)[0]
def u64(d, o): return struct.unpack_from('<Q', d, o)[0]
def u8(d, o): return d[o]

def read_vtable(d, tpos):
    so = i32(d, tpos)
    vt = tpos - so
    vlen, olen = struct.unpack_from('<HH', d, vt)
    nf = (vlen - 4) // 2
    offs = list(struct.unpack_from(f'<{nf}H', d, vt + 4)) if nf else []
    return vt, vlen, olen, offs

def follow(d, tpos, fo):
    fp = tpos + fo
    return fp + u32(d, fp)

def dump_table(d, tpos, depth, label, maxdepth=4):
    pad = '  ' * depth
    try:
        vt, vlen, olen, offs = read_vtable(d, tpos)
    except Exception as e:
        print(f'{pad}{label}: <vtable read failed: {e}>')
        return
    print(f'{pad}{label}: table@{tpos} vtable@{vt} vlen={vlen} olen={olen} nfields={len(offs)}')
    for fi, fo in enumerate(offs):
        if fo == 0:
            print(f'{pad}  f{fi}: <absent>')
            continue
        nxt = [x for x in offs if x > fo] + [olen]
        sz = min(nxt) - fo
        fp = tpos + fo
        if sz in (1, 2, 4, 8):
            v = d[fp] if sz == 1 else u16(d, fp) if sz == 2 else u32(d, fp) if sz == 4 else u64(d, fp)
            # could be a uoffset to a vector/table/string — try to interpret
            extra = ''
            if sz == 4:
                tgt = fp + v
                if 0 <= tgt < len(d):
                    # string? vector of u32?
                    try:
                        n = u32(d, tgt)
                        if 0 < n <= 10000 and tgt + 4 + n <= len(d) + 4:
                            raw = d[tgt+4:tgt+4+min(n, 64)]
                            try:
                                s = raw.decode('utf-8')
                                if all(32 <= ord(c) < 127 or c in '\n\r\t' for c in s):
                                    extra = f' -> str? len={n} {s!r}'
                            except UnicodeDecodeError:
                                pass
                            if not extra and n <= 64:
                                vals = [u32(d, tgt+4+4*k) for k in range(min(n, 8))]
                                extra = f' -> vec? len={n} first={vals}'
                    except Exception:
                        pass
            print(f'{pad}  f{fi}: off={fo} sz={sz} val={v}{extra}')
        else:
            print(f'{pad}  f{fi}: off={fo} sz={sz} bytes={d[fp:fp+sz].hex()}')

def main():
    path = sys.argv[1] if len(sys.argv) > 1 else \
        '/home/hatch/workspace/moveset-library-2k/work/vm-data/MoveSetPatch.jsfb'
    d = open(path, 'rb').read()
    print(f'file: {path} ({len(d)} bytes)')
    print('hex head:', d[:64].hex())
    print('hex tail:', d[-64:].hex())
    root = u32(d, 0)
    print(f'root table offset: {root}')
    dump_table(d, root, 0, 'root')
    # root field 0 is usually the vector of records — walk it
    _, _, _, offs = read_vtable(d, root)
    if offs and offs[0]:
        vec = follow(d, root, offs[0])
        n = u32(d, vec)
        print(f'\nroot.f0 vector @ {vec}: count={n}')
        for i in range(min(n, 50)):
            ep = vec + 4 + 4*i
            tpos = ep + u32(d, ep)
            dump_table(d, tpos, 1, f'rec[{i}]')
            if i >= 9 and n > 10:
                print(f'  ... ({n-10} more records, first 10 shown)')
                break
    # also try: is it a vector of tables at root, or a single table?
if __name__ == '__main__':
    main()
