"""Generic FlatBuffer dumper v2: size-aware fields, bounded reads."""
import struct, sys

def u32(d,o):
    if o < 0 or o+4 > len(d): return None
    return struct.unpack_from('<I',d,o)[0]
def i32(d,o): return struct.unpack_from('<i',d,o)[0]
def u16(d,o): return struct.unpack_from('<H',d,o)[0]
def f32(d,o): return struct.unpack_from('<f',d,o)[0]

def parse_table(d, tpos):
    if tpos < 0 or tpos+4 > len(d): return None
    soff = i32(d, tpos)
    vpos = tpos - soff
    if vpos < 0 or vpos + 4 > len(d): return None
    vlen, olen = struct.unpack_from('<HH', d, vpos)
    if vlen < 4 or vlen > 1024 or olen < 4 or olen > 4096: return None
    nfields = (vlen - 4) // 2
    offs = [u16(d, vpos + 4 + 2*i) for i in range(nfields)]
    return olen, offs

def try_string(d, pos):
    if pos is None or pos < 0 or pos+4 > len(d): return None
    n = u32(d, pos)
    if n is None or not (0 < n < 300) or pos + 4 + n > len(d): return None
    s = d[pos+4:pos+4+n]
    if all(32 <= b < 127 for b in s):
        return s.decode('ascii')
    return None

def field_str(d, tpos, olen, offs, fj, fo):
    fp = tpos + fo
    nxt = sorted([o for o in offs if o > fo] + [olen])
    sz = nxt[0] - fo
    if sz <= 0: return f"f{fj}=?raw"
    if sz == 1: return f"f{fj}=u8:{d[fp]}"
    if sz == 2: return f"f{fj}=u16:{u16(d,fp)}"
    if sz == 4:
        v = u32(d, fp)
        # maybe uoffset to string or vector
        tgt = fp + v
        s = try_string(d, tgt)
        if s is not None: return f"f{fj}=str:{s!r}"
        if tgt is not None and 0 <= tgt < len(d):
            n = u32(d, tgt)
            if n is not None and 0 < n < 1000:
                return f"f{fj}=vec?(n={n})@off->{tgt} u32:{v}"
        return f"f{fj}=u32:{v}/f32:{f32(d,fp):.4g}"
    if sz == 8:
        return f"f{fj}=u64:{struct.unpack_from('<Q',d,fp)[0]:#018x}"
    raw = d[fp:fp+sz]
    return f"f{fj}=raw[{sz}]:{raw.hex()}"

def dump_table_vec(d, vec_pos, label, max_recs=8):
    n = u32(d, vec_pos)
    print(f"  {label}: vector @{vec_pos} count={n}")
    if n is None or n > 100000: return
    for i in range(min(n, max_recs)):
        ep = vec_pos + 4 + 4*i
        rpos = ep + u32(d, ep)
        tt = parse_table(d, rpos)
        if tt is None:
            print(f"   [{i}] @{rpos}: not table; u32={u32(d,ep)}")
            continue
        olen, offs = tt
        parts = [field_str(d, rpos, olen, offs, fj, fo) for fj, fo in enumerate(offs) if fo]
        print(f"   [{i}] @{rpos} olen={olen}: " + "; ".join(parts))
    if n > max_recs: print(f"   ... ({n-max_recs} more)")

def dump(path, max_recs=8):
    d = open(path, 'rb').read()
    print(f"== {path} ({len(d)} bytes) fileid={d[4:8]!r}")
    root = u32(d, 0)
    t = parse_table(d, root)
    if t is None:
        print("  root not a table"); return
    olen, offs = t
    print(f" root@{root} olen={olen} offs={offs}")
    for fi, off in enumerate(offs):
        if not off: continue
        print("  root " + field_str(d, root, olen, offs, fi, off))
        # if it looks like a vector of tables, dump it
        fp = root + off
        nxt = sorted([o for o in offs if o > off] + [olen])
        if nxt[0] - off == 4:
            tgt = fp + u32(d, fp)
            if tgt is not None and 0 <= tgt < len(d):
                n = u32(d, tgt)
                if n is not None and 0 < n <= 100000 and tgt + 4 + 4*min(n,1) <= len(d):
                    # check first elem parses as table
                    ep = tgt + 4
                    rpos = ep + u32(d, ep)
                    if parse_table(d, rpos) is not None:
                        dump_table_vec(d, tgt, f"root.f{fi}", max_recs)

if __name__ == '__main__':
    for p in sys.argv[1:]:
        dump(p)
        print()
