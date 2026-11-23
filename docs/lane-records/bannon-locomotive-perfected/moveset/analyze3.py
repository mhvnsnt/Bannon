#!/usr/bin/env python3
"""Stage 3: 2K26 candidate linkage + Bannon clip-name availability."""
import json, os
from collections import Counter

CLINK = os.path.expanduser("~/workspace/bannon-2k26-clip-link")
LIB2K = os.path.expanduser("~/workspace/bannon-2k26-movesets/out/library")
MOVES = os.path.expanduser("~/workspace/bannon-upgrade/assets/moves")

link = json.load(open(f"{CLINK}/move-clip-linkage.json"))
print("linkage statuses:", Counter(e.get("status") for e in link.values()))
print("linkage entries with >=1 clip:", sum(1 for e in link.values() if e.get("clips")))
print("linkage entries with clip_file:", sum(1 for e in link.values() if e.get("clip_file")))

lib = json.load(open(f"{LIB2K}/2k26-moves.json"))["moves"]
by_name = {}
for rec in lib:
    if rec.get("display_name"):
        by_name.setdefault(rec["display_name"], rec)

avail = json.load(open(f"{MOVES}/clips_available.json"))
names = set(avail["names"])
print("Bannon clip names:", len(names))

cands = ["Sit-Out Powerbomb 1", "Sit-Out Powerbomb 2", "Sit-Out Powerbomb 3",
         "School Boy 1", "School Boy 2", "School Boy 3",
         "2K26 Small Package Hold", "Small Package Driver",
         "Powerbomb 1", "Powerbomb", "Chokeslam 1", "Spinebuster 1",
         "Clothesline 1", "Big Boot 1", "Running Powerslam 1",
         "Sidewalk Slam 1", "Mudhole Stomping 1", "Corner Clothesline 1"]
for n in cands:
    r = by_name.get(n)
    if not r:
        print(f"{n:28s} NOT IN 2K26 LIBRARY")
        continue
    mid = str(r["source"]["move_id"])
    e = link.get(mid, {})
    # Bannon clip-name guesses: spaceless + variants
    guesses = [n.replace(" ", "").replace("-", ""), n.replace(" ", "_"),
               n.replace("-", "").replace(" ", "")]
    have = [g for g in guesses if g in names]
    print(f"{n:28s} lib={r['library_id']:42s} move_id={mid} "
          f"link={e.get('status')} clips={len(e.get('clips', []))} "
          f"file={bool(e.get('clip_file'))} bannon_clip={have or None}")

# what powerbomb-ish / pin-ish names exist in Bannon's clip library?
print()
print("Bannon clip names containing Powerbomb/Pin/Package/SchoolBoy:")
for nm in sorted(names):
    low = nm.lower()
    if any(k in low for k in ["powerbomb", "schoolboy", "smallpackage",
                              "package", "pin"]) and "RECV" not in nm:
        print("  ", nm)
