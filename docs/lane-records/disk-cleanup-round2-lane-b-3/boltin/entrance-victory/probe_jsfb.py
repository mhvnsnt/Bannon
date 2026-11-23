#!/usr/bin/env python3
"""Fast targeted FlatBuffers/.jsfb probe: root fields + nested records.
Usage: probe_jsfb.py <file.jsfb> [out.json]
Resolves each 4-byte field as string / table / vector-of-tables / scalar
vector / scalar, with strict vtable validation. No full graph walk.
"""
import struct, sys, json

def u32(d, o): return struct.unpack_from('<I', d, o)[0]
def i32(d, o): return struct.unpack_from('<i', d, o)[0]
def u16(d, o): return struct.unpack_from('<H', d, o)[0]
def u64(d, o): return struct.unpack_from('<Q', d, o)[0]
def f32(d, o): return struct.unpack_from('<f', d, o)[0]

def valid_table(d, tpos):
    """Strict vtable check; returns (vt, vlen, olen, offs) or None."""
    try:
        if tpos < 4 or tpos + 4 > len(d): return None
        so = i32(d, tpos)
        if so == 0: return None  # soffset may be NEGATIVE: shared vtables can sit after their tables
        vt = tpos - so
        if vt < 0 or vt + 4 > len(d): return None
        vlen, olen = struct.unpack_from('<HH', d, vt)
        if vlen < 4 or vlen % 2 or vlen > 4096 or vt + vlen > len(d): return None
        if olen < 4 or olen > 65536 or tpos + olen > len(d): return None
        nf = (vlen - 4) // 2
        offs = list(struct.unpack_from(f'<{nf}H', d, vt + 4)) if nf else []
        if any(o >= olen for o in offs if o): return None
        return vt, vlen, olen, offs
    except Exception:
        return None

def try_string(d, o):
    if o + 4 > len(d): return None
    n = u32(d, o)
    if n == 0 or n > 4096 or o + 4 + n >= len(d): return None
    try: s = d[o+4:o+4+n].decode('utf-8')
    except UnicodeDecodeError: return None
    if all(32 <= ord(c) < 127 for c in s) and d[o+4+n] == 0: return s
    return None

def field_size(offs, olen, fo):
    nxt = [x for x in offs if x > fo] + [olen]
    return min(nxt) - fo

def scalar(d, p, sz):
    if sz == 1: return d[p]
    if sz == 2: return u16(d, p)
    if sz == 4: return u32(d, p)
    if sz == 8: return u64(d, p)
    return d[p:p+sz].hex()

MAX_VEC = 5000

def read_table(d, tpos, depth=0):
    vt, vlen, olen, offs = valid_table(d, tpos)
    if vt is None:
        raise ValueError(f'not a table at {tpos}')
    out = {}
    for fi, fo in enumerate(offs):
        if fo == 0: continue
        sz = field_size(offs, olen, fo)
        p = tpos + fo
        if sz >= 4:  # last field may include trailing padding; uoffset is 4 bytes
            tgt = p + u32(d, p)
            if 0 <= tgt < len(d):
                s = try_string(d, tgt)
                if s is not None:
                    out[fi] = s; continue
                # table?
                if valid_table(d, tgt) and depth < 4:
                    try:
                        out[fi] = read_table(d, tgt, depth + 1); continue
                    except Exception:
                        pass
                # vector?
                cnt = u32(d, tgt)
                if 0 < cnt <= MAX_VEC and tgt + 4 + cnt * 4 <= len(d):
                    # vector of tables?
                    entries, ok = [], True
                    for i in range(cnt):
                        ep = tgt + 4 + 4 * i
                        tp = ep + u32(d, ep)
                        if valid_table(d, tp) is None:
                            ok = False; break
                        entries.append(tp)
                    if ok and entries:
                        if depth < 3:
                            out[fi] = [read_table(d, tp, depth + 1) for tp in entries]
                        else:
                            out[fi] = {'_vec_tables': len(entries)}
                        continue
                    # scalar vector (u32)
                    out[fi] = {'_vec_u32': [u32(d, tgt + 4 + 4 * i) for i in range(cnt)]}
                    continue
        out[fi] = scalar(d, p, sz)
        if sz == 4:
            fv = f32(d, p)
            if fv == fv and 1e-6 < abs(fv) < 1e6 and abs(fv - round(fv)) > 1e-6:
                out[fi] = {'u32': out[fi], 'f32': round(fv, 4)}
    return out

def main():
    path = sys.argv[1]
    outpath = sys.argv[2] if len(sys.argv) > 2 else None
    d = open(path, 'rb').read()
    root_off = u32(d, 0)
    fid = d[4:8]
    print(f"file={path} size={len(d)} id={fid} root_off={root_off}")
    root = read_table(d, root_off)
    def brief(v, n=300):
        s = json.dumps(v)
        return s if len(s) <= n else s[:n] + f'... [len {len(s)}]'
    for k in sorted(root.keys()):
        print(f"  f{k}: {brief(root[k])}")
    if outpath:
        json.dump({'file': path, 'size': len(d), 'ident': fid.decode('latin1'),
                   'root': root}, open(outpath, 'w'), indent=1)
        print(f"wrote {outpath}")

if __name__ == '__main__':
    main()
