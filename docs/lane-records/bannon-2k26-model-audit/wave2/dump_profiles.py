#!/usr/bin/env python3
"""Wave 2 — dump CharProfileTable.jsfb records in full.

The movesets lane only read field 0 (charId) of each profile record. This
dumps EVERY field: scalars, followed uoffsets (strings / vectors / tables),
so we can find name fields, SDB ids, and whatever the 7 sentinel slots are.
"""
import struct, sys, json

VM = "/home/hatch/workspace/moveset-library-2k/work/vm-data"
pd = open(f"{VM}/CharProfileTable.jsfb", "rb").read()


def u32(d, o): return struct.unpack_from("<I", d, o)[0]
def i32(d, o): return struct.unpack_from("<i", d, o)[0]
def u16(d, o): return struct.unpack_from("<H", d, o)[0]
def u64(d, o): return struct.unpack_from("<Q", d, o)[0]


def read_vtable(d, tpos):
    so = i32(d, tpos)
    vt = tpos - so
    vlen, olen = struct.unpack_from("<HH", d, vt)
    nf = (vlen - 4) // 2
    offs = list(struct.unpack_from(f"<{nf}H", d, vt + 4)) if nf else []
    return vt, vlen, olen, offs


def follow(d, tpos, fo):
    fp = tpos + fo
    return fp + u32(d, fp)


def try_string(d, pos):
    """pos points at a length-prefixed string; return it if printable."""
    if pos + 4 > len(d):
        return None
    n = u32(d, pos)
    if n == 0 or n > 200 or pos + 4 + n > len(d):
        return None
    try:
        s = d[pos + 4:pos + 4 + n].decode("utf-8")
    except UnicodeDecodeError:
        return None
    if all(32 <= ord(c) < 127 or c in "\n\t\r" for c in s):
        return s
    return None


def dump_record(tpos, label):
    vt, vlen, olen, offs = read_vtable(pd, tpos)
    print(f"--- {label} tpos={tpos} vlen={vlen} olen={olen} nfields={len(offs)}")
    for fi, fo in enumerate(offs):
        if fo == 0:
            continue
        nxt = [x for x in offs if x > fo] + [olen]
        sz = min(nxt) - fo
        fp = tpos + fo
        raw = pd[fp:fp + sz]
        parts = [f"f{fi}@{fo} sz={sz}"]
        if sz == 1:
            parts.append(f"u8={raw[0]}")
        elif sz == 2:
            parts.append(f"u16={u16(pd, fp)}")
        elif sz == 4:
            v = u32(pd, fp)
            parts.append(f"u32={v} (0x{v:08x})")
            # try as uoffset -> string / vector / table
            tgt = fp + v
            if 0 <= tgt < len(pd):
                s = try_string(pd, tgt)
                if s is not None:
                    parts.append(f"str={s!r}")
                else:
                    # vector? count + first elements
                    c = u32(pd, tgt) if tgt + 4 <= len(pd) else None
                    if c is not None and 0 < c <= 64 and tgt + 4 + 4 * c <= len(pd):
                        els = [u32(pd, tgt + 4 + 4 * k) for k in range(min(c, 8))]
                        parts.append(f"vec? n={c} head={els}")
                    else:
                        parts.append(f"-> @{tgt} head={pd[tgt:tgt+16].hex()}")
        elif sz == 8:
            parts.append(f"u64={u64(pd, fp)}")
        else:
            parts.append(f"hex={raw.hex()}")
        print("  " + " ".join(parts))


# root vector
root_off = u32(pd, 0)
_, _, _, offs = read_vtable(pd, root_off)
vp = root_off + offs[0]
vec = vp + u32(pd, vp)
count = u32(pd, vec)
print(f"profiles: {count}")

targets = {int(x) for x in sys.argv[1:]} if len(sys.argv) > 1 else {100, 101, 106, 822, 65528}
found = {}
for i in range(count):
    epos = vec + 4 + 4 * i
    tpos = epos + u32(pd, epos)
    _, _, _, roffs = read_vtable(pd, tpos)
    cid = u16(pd, tpos + roffs[0])
    if cid in targets:
        found[cid] = tpos
for cid in sorted(found):
    dump_record(found[cid], f"charId {cid}")
print()
print("targets not found:", sorted(targets - set(found)))
# vtable shape census: how many distinct (vlen, olen, nfields)?
from collections import Counter
shapes = Counter()
for i in range(count):
    epos = vec + 4 + 4 * i
    tpos = epos + u32(pd, epos)
    _, vlen, olen, roffs = read_vtable(pd, tpos)
    shapes[(vlen, olen, len(roffs))] += 1
print("record shapes (vlen, olen, nfields) -> count:")
for k, v in shapes.most_common():
    print("  ", k, v)
