#!/usr/bin/env python3
"""Wave 2 — join CharProfileTable names to the inventory.

Questions:
 1. Which of the 152 unnamed NEW_CHARACTER slots does the profile table name?
 2. Which of the 73 still-first-only get a full name from the profile?
 3. Do profile names agree with the stars join (205 unmasked)?
 4. What are the DUMMY f7 variants (CAS templates vs sentinels)?
 5. What about the 42 ENTRANCE_RECORD unnamed + the 15 no-profile charIds?
"""
import json
from collections import Counter

BASE = "/home/hatch/workspace/bannon-2k26-model-audit"
inv = json.load(open(f"{BASE}/output/audit_w1.json"))
prof = json.load(open(f"{BASE}/wave2/output/profile_names.json"))
stars = json.load(open(f"{BASE}/wave2/output/name_join_pass2.json"))

by_id = {e["char_id"]: e for e in inv["entries"]}
prof_by_id = {p["char_id"]: p for p in prof}
# pass2 file shape: unmasked=[cid, inventory_label, full_name],
# still_first=[cid, inventory_label, last_raw], disagree=[cid, inv_name, stars_name]
stars_by_id = {u[0]: {"full_name": u[2], "inv_label": u[1]} for u in stars["unmasked"]}
still_first = {u[0]: {"inv_label": u[1], "first_name": u[1].split(" (")[0]}
               for u in stars["still_first"]}


def pname(p):
    """Best display name from a profile record, or None.

    Prefer the longest non-DUMMY full-name field (f7/f9/f11/f36 are the
    full-name slots; f10 is the short name; f8 the entrance name).
    """
    if p is None or p.get("blob"):
        return None
    cands = []
    for fi in ("f7", "f9", "f11", "f36", "f8", "f10"):
        v = p.get(fi)
        if v and v.get("text") and not v["text"].startswith("DUMMY"):
            cands.append(v["text"])
    if not cands:
        return None
    # longest wins; ties -> first in field priority order
    return max(cands, key=lambda s: len(s.replace("\n", " ")))


def is_dummy(p):
    if p is None or p.get("blob"):
        return False
    v = p.get("f7")
    return bool(v and v.get("text") and v["text"].startswith("DUMMY"))


# --- 1. the 152 unnamed NEW_CHARACTER
# audit_w1 stores the kind in `category`: 'unnamed' (115) + 'unnamed_2000s_block' (37)
unnamed_new = [e for e in inv["entries"]
               if e["identity_status"] == "UNNAMED"
               and e.get("category") in ("unnamed", "unnamed_2000s_block")]
print(f"unnamed NEW_CHARACTER: {len(unnamed_new)}")
named_by_profile, dummy, blob, no_profile, no_name = [], [], [], [], []
for e in unnamed_new:
    cid = e["char_id"]
    p = prof_by_id.get(cid)
    if p is None:
        no_profile.append(cid)
    elif p.get("blob"):
        blob.append(cid)
    elif is_dummy(p):
        dummy.append(cid)
    else:
        n = pname(p)
        if n:
            named_by_profile.append((cid, n, p.get("height_cm"), p.get("weight_lbs"),
                                     e.get("has_moveset"), e.get("in_myGM")))
        else:
            no_name.append(cid)
print(f"  named by profile: {len(named_by_profile)}")
print(f"  DUMMY: {len(dummy)} -> {dummy}")
print(f"  blob (empty profile): {len(blob)} -> {blob}")
print(f"  no profile row: {len(no_profile)} -> {no_profile}")
print(f"  nested but no name fields resolve: {len(no_name)} -> {no_name}")
print()
for cid, n, h, w, ms, gm in sorted(named_by_profile):
    print(f"  {cid}: {n!r} h={h} w={w} moveset={ms} myGM={gm}")

# --- 2. the 73 still-first-only
print()
print(f"still first-only: {len(still_first)}")
full_from_profile, still_short = [], []
for cid, u in sorted(still_first.items()):
    p = prof_by_id.get(cid)
    n = pname(p)
    if n and n.strip().upper() != u["first_name"].strip().upper() and "DUMMY" not in n:
        full_from_profile.append((cid, u["first_name"], n))
    else:
        still_short.append((cid, u["first_name"], n))
print(f"  full name from profile: {len(full_from_profile)}")
for cid, first, full in full_from_profile:
    print(f"    {cid}: {first!r} -> {full!r}")
print(f"  still short/mononym: {len(still_short)}")

# --- 3. stars vs profile agreement
print()
agree, disagree, no_prof_name = 0, [], 0
for cid, u in sorted(stars_by_id.items()):
    p = prof_by_id.get(cid)
    n = pname(p)
    if n is None:
        no_prof_name += 1
        continue
    stars_full = u["full_name"]
    # normalize: uppercase, strip quotes/newlines
    def norm(s):
        return " ".join(s.replace('"', "").replace("\n", " ").split()).upper()
    if norm(n) == norm(stars_full):
        agree += 1
    else:
        disagree.append((cid, stars_full, n))
print(f"stars vs profile: agree={agree} disagree={len(disagree)} no_profile_name={no_prof_name}")
for cid, s, p in disagree:
    print(f"  {cid}: stars={s!r} profile={p!r}")

# --- 4. DUMMY f7 variants
print()
dummies = [p for p in prof if is_dummy(p)]
print("DUMMY f7 distinct texts:", Counter(p["f7"]["text"] for p in dummies))
print("DUMMY f10 distinct texts:", Counter(
    (p.get("f10") or {}).get("text") for p in dummies))
# CAS template DUMMY vs sentinel DUMMY: any difference in f29 or weight?
sent = [p for p in dummies if p["char_id"] >= 65500]
cas = [p for p in dummies if 3000 <= p["char_id"] <= 3199]
print(f"sentinel dummies: {[p['char_id'] for p in sent]}, weights: {[p.get('weight_lbs') for p in sent]}")
print(f"CAS dummies: n={len(cas)}, weights sample: {[p.get('weight_lbs') for p in cas[:5]]}, "
      f"heights sample: {[p.get('height_cm') for p in cas[:5]]}")

# --- 5. ENTRANCE_RECORD unnamed
print()
ent = [e for e in inv["entries"]
       if e["identity_status"] == "UNNAMED" and e.get("category") == "unnamed_intro_record"]
print(f"unnamed ENTRANCE_RECORD: {len(ent)}")
for e in ent:
    cid = e["char_id"]
    p = prof_by_id.get(cid)
    if p is None:
        print(f"  {cid}: NO PROFILE")
    elif p.get("blob"):
        print(f"  {cid}: blob")
    else:
        print(f"  {cid}: {pname(p)!r} dummy={is_dummy(p)} h={p.get('height_cm')} w={p.get('weight_lbs')}")

# --- save the join
out = {
    "unnamed_new_named_by_profile": [
        {"char_id": c, "profile_name": n, "height_cm": h, "weight_lbs": w,
         "has_moveset": ms, "in_myGM": gm}
        for c, n, h, w, ms, gm in sorted(named_by_profile)],
    "unnamed_new_dummy": dummy,
    "unnamed_new_blob": blob,
    "unnamed_new_no_profile": no_profile,
    "unnamed_new_no_name": no_name,
    "still_first_full_from_profile": [
        {"char_id": c, "first": f, "full": n} for c, f, n in full_from_profile],
    "stars_profile_disagree": [
        {"char_id": c, "stars": s, "profile": p} for c, s, p in disagree],
    "stars_profile_agree": agree,
    "stars_profile_no_name": no_prof_name,
}
json.dump(out, open(f"{BASE}/wave2/output/profile_name_join.json", "w"), indent=1)
print()
print("wrote wave2/output/profile_name_join.json")
