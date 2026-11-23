#!/usr/bin/env python3
"""Wave 2 — extract name fields from CharProfileTable.jsfb for all 922 profiles.

Profile nested-table fields (verified against The Rock / Austin / dummy):
  f6  = height (float32, cm)        f17 = weight (u16, lbs)
  f7  = real name (SDB id)          f8  = entrance name (SDB id)
  f9  = 2-line real name (SDB id)   f10 = short name (SDB id)
  f11 = 2-line ring name (SDB id)   f12 = social handle (SDB id)
  f36 = real name again (SDB id)    f30 = unknown hash (not in SDB)
  f39 = u8 (Rock 13, dummy 0)       f52 = u8 (dummy 1, absent in real)

30 records are 6-byte blobs (no nested table) -> no name data.
Resolves all SDB ids in ENG + ENG_Orion and writes profile_names.json.
"""
import struct, json

VM = "/home/hatch/workspace/moveset-library-2k/work/vm-data"
BASE = "/home/hatch/workspace/bannon-2k26-model-audit"
pd = open(f"{VM}/CharProfileTable.jsfb", "rb").read()
eng = json.load(open(f"{BASE}/wave2/inputs/ENG.strings.json"))
orion = json.load(open(f"{BASE}/wave2/inputs/ENG_Orion.strings.json"))


def u32(d, o): return struct.unpack_from("<I", d, o)[0]
def i32(d, o): return struct.unpack_from("<i", d, o)[0]
def u16(d, o): return struct.unpack_from("<H", d, o)[0]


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


def scalar(d, tpos, offs, olen, fi):
    """Scalar field value (or None if absent). Size from vtable layout."""
    if fi >= len(offs):
        return None
    fo = offs[fi]
    if fo == 0:
        return None
    nxt = [x for x in offs if x > fo] + [olen]
    sz = min(nxt) - fo
    fp = tpos + fo
    if sz == 1:
        return d[fp]
    if sz == 2:
        return u16(d, fp)
    if sz == 4:
        return u32(d, fp)
    if sz == 8:
        return struct.unpack_from("<Q", d, fp)[0]
    return d[fp:fp + sz].hex()


def resolve(v):
    if v is None:
        return None
    if str(v) in eng:
        return {"sdb": "ENG", "text": eng[str(v)]}
    if str(v) in orion:
        return {"sdb": "ORION", "text": orion[str(v)]}
    return {"sdb": None, "text": None}


root_off = u32(pd, 0)
_, _, _, offs = read_vtable(pd, root_off)
vp = root_off + offs[0]
vec = vp + u32(pd, vp)
count = u32(pd, vec)

profiles = []
for i in range(count):
    epos = vec + 4 + 4 * i
    tpos = epos + u32(pd, epos)
    _, _, olen, roffs = read_vtable(pd, tpos)
    cid = u16(pd, tpos + roffs[0])
    rec = {"char_id": cid, "blob": olen == 14}
    if olen == 14:
        rec["blob_hex"] = pd[tpos + 8:tpos + 14].hex()
        profiles.append(rec)
        continue
    nt = follow(pd, tpos, roffs[1])
    _, vlen, nolen, noffs = read_vtable(pd, nt)
    rec["nfields"] = len(noffs)
    rec["olen"] = nolen
    # height float
    h = scalar(pd, nt, noffs, nolen, 6)
    if h is not None and isinstance(h, int):
        rec["height_cm"] = struct.unpack("<f", struct.pack("<I", h))[0]
    rec["weight_lbs"] = scalar(pd, nt, noffs, nolen, 17)
    for fi in (7, 8, 9, 10, 11, 12, 30, 36):
        v = scalar(pd, nt, noffs, nolen, fi)
        rec[f"f{fi}_id"] = v
        rec[f"f{fi}"] = resolve(v) if fi != 30 else None
    rec["f30_id"] = scalar(pd, nt, noffs, nolen, 30)
    rec["f39"] = scalar(pd, nt, noffs, nolen, 39)
    rec["f52"] = scalar(pd, nt, noffs, nolen, 52)
    rec["f16"] = scalar(pd, nt, noffs, nolen, 16)
    rec["f18"] = scalar(pd, nt, noffs, nolen, 18)
    rec["f19"] = scalar(pd, nt, noffs, nolen, 19)
    rec["f20"] = scalar(pd, nt, noffs, nolen, 20)
    profiles.append(rec)

json.dump(profiles, open(f"{BASE}/wave2/output/profile_names.json", "w"), indent=1)

# ---- stats
nested = [p for p in profiles if not p["blob"]]
print(f"profiles: {len(profiles)} ({len(nested)} nested, {len(profiles)-len(nested)} blob)")
for fi in (7, 8, 9, 10, 11, 12, 36):
    got = sum(1 for p in nested if p.get(f"f{fi}") and p[f"f{fi}"]["text"])
    print(f"f{fi} resolves: {got}/{len(nested)}")
dummies = [p for p in nested if p.get("f7") and p["f7"]["text"] and p["f7"]["text"].startswith("DUMMY")]
print(f"DUMMY f7 profiles: {len(dummies)} -> {[p['char_id'] for p in dummies]}")
# height/weight ranges
hs = [p["height_cm"] for p in nested if "height_cm" in p]
ws = [p["weight_lbs"] for p in nested if p.get("weight_lbs") is not None]
print(f"height: n={len(hs)} range {min(hs)}-{max(hs)}" if hs else "height: none")
print(f"weight: n={len(ws)} range {min(ws)}-{max(ws)}" if ws else "weight: none")
# inventory join: which profile charIds are NOT in the inventory?
inv = json.load(open(f"{BASE}/output/audit_w1.json"))
inv_ids = {e["char_id"] for e in inv["entries"]}
prof_ids = {p["char_id"] for p in profiles}
print(f"profile charIds NOT in inventory: {sorted(prof_ids - inv_ids)}")
print(f"inventory charIds with NO profile: {sorted(inv_ids - prof_ids)}")
