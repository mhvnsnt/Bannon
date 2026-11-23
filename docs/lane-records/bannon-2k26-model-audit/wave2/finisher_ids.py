#!/usr/bin/env python3
"""Wave 2 — finisher/signature move-ID analysis for the unique-moveset
unnamed slots (slots 38-47 = signatures/finishers per moveset26_slot-map).

For each target charId, lists its slots 38-47 move IDs and every OTHER
charId that uses the same move ID (any slot). A finisher ID shared with
exactly one named wrestler is an identity lead; finisher IDs used by
nobody else mean a genuinely unique (cut/unknown) character.
"""
import json
from collections import defaultdict

BASE = "/home/hatch/workspace/bannon-2k26-model-audit"
ms = {m["char_id"]: m for m in json.load(
    open("/home/hatch/workspace/bannon-2k26-movesets/out/movesets_raw.json"))}
inv = json.load(open(f"{BASE}/output/audit_w1.json"))
by_id = {e["char_id"]: e for e in inv["entries"]}
prof = {p["char_id"]: p for p in json.load(open(f"{BASE}/wave2/output/profile_names.json"))}

# move id -> set of charIds using it (any slot), and (charId, slot) for 38-47
users = defaultdict(set)
fin_users = defaultdict(set)
for cid, m in ms.items():
    for s in m["slots"]:
        users[s["mid"]].add(cid)
        if 38 <= s["s"] <= 47:
            fin_users[s["mid"]].add(cid)


def label(cid):
    e = by_id.get(cid)
    if e is None:
        return f"?{cid}"
    if e["identity_status"] in ("NAMED", "FIRST_NAME_ONLY"):
        return f"{cid} {e['name']}"
    p = prof.get(cid)
    if p and not p.get("blob"):
        for fi in ("f7", "f9", "f11", "f36", "f10"):
            v = p.get(fi)
            if v and v.get("text") and not v["text"].startswith("DUMMY"):
                return f"{cid} [{v['text']}]"
    return f"{cid} [UNNAMED]"


targets = [106, 256, 257, 461, 468, 1010, 1011, 1012, 1013, 1014, 1015,
           822, 264, 418, 194, 258, 289, 553, 791, 905, 908, 983, 1252]
out = {}
for cid in targets:
    m = ms.get(cid)
    if m is None:
        print(f"{cid}: NO MOVESET RECORD")
        continue
    fin = sorted((s["s"], s["mid"]) for s in m["slots"] if 38 <= s["s"] <= 47)
    print(f"\n== {label(cid)} — {len(m['slots'])} slots, finishers/sigs (38-47): ==")
    rec = []
    for slot, mid in fin:
        others = sorted(users[mid] - {cid})
        fin_others = sorted(fin_users[mid] - {cid})
        print(f"  slot {slot}: move {mid} | used by {len(others)} others"
              f"{' (as finisher by: ' + ', '.join(label(c) for c in fin_others) + ')' if fin_others else ''}")
        rec.append({"slot": slot, "move_id": mid,
                    "used_by_n": len(others),
                    "finisher_users": fin_others})
    out[cid] = rec

json.dump(out, open(f"{BASE}/wave2/output/finisher_ids.json", "w"), indent=1)
print("\nwrote wave2/output/finisher_ids.json")
