#!/usr/bin/env python3
"""Stage 4: list the 194 verified 2K26 moves; check which are useful for
Albert (pins, powerbombs, big-man grapples)."""
import json, os

CLINK = os.path.expanduser("~/workspace/bannon-2k26-clip-link")
LIB2K = os.path.expanduser("~/workspace/bannon-2k26-movesets/out/library")

link = json.load(open(f"{CLINK}/move-clip-linkage.json"))
lib = json.load(open(f"{LIB2K}/2k26-moves.json"))["moves"]
by_mid = {}
for rec in lib:
    by_mid.setdefault(rec["source"]["move_id"], rec)

verified = []
for mid, e in link.items():
    if e.get("status") == "verified":
        r = by_mid.get(int(mid))
        verified.append((int(mid), r["display_name"] if r else None,
                         r["library_id"] if r else None, len(e.get("clips", [])),
                         e.get("clip_file")))
print("verified moves:", len(verified))
interesting = [v for v in verified if v[1] and any(
    k in v[1].lower() for k in ["pin", "package", "school", "powerbomb",
                                "slam", "suplex", "clothesline", "chokeslam",
                                "spinebuster", "ddt", "driver", "bomb",
                                "boot", "splash", "elbow", "stomp"])]
print("interesting verified:", len(interesting))
for v in sorted(interesting, key=lambda x: x[1] or ""):
    print(f"  move_id={v[0]:6d} {str(v[1]):45s} lib={v[2]} clips={v[3]}")
json.dump(verified, open(os.path.expanduser(
    "~/workspace/bannon-locomotive-perfected/moveset/_verified2k26.json"), "w"),
    indent=1)
# also dump all verified names for reference
print()
print("ALL verified move names:")
for v in sorted(verified, key=lambda x: x[1] or ""):
    print(f"  {v[0]:6d} {v[1]}")
