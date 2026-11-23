#!/usr/bin/env python3
"""Stage 5: schema slot defs, existing LOCOMOTIVE tail fields,
recv-clip coverage, additions overlap."""
import json, os

WD = os.path.expanduser("~/workspace/bannon-locomotive-perfected/moveset")
AKI = os.path.expanduser("~/workspace/bannon-tier0-moves/aki-n64-five/output/aki-n64-five")

sch = json.load(open(f"{WD}/moveset_schema.json"))
print("schema keys:", list(sch.keys()))
print("slots type:", type(sch.get("slots")), "cats:", type(sch.get("cats")))
print(json.dumps(sch.get("slots"), indent=1)[:1500])
print()
print("cats sample:", json.dumps(sch.get("cats"), indent=1)[:2000])

r = json.load(open(f"{WD}/roster_movesets.json"))
loc = r["sets"]["LOCOMOTIVE"]
print()
print("=== existing LOCOMOTIVE tail ===")
for k in ["_style", "_styleVia", "_archetype", "_stance", "_gait", "_gaitRun",
          "_gaitHurt", "_taunts", "_pbMajor", "_pbMajorV", "_pbMinor",
          "_ownedConditional", "_skippedConditional"]:
    print(k, "=", json.dumps(loc.get(k))[:600])
filled = {k: v for k, v in loc.items() if not k.startswith("_")}
print("filled fill-slots in existing entry:", len(filled), "of",
      r["slotsPerCharacter"])
n_assign = sum(len(v) if isinstance(v, list) else 1 for v in filled.values())
print("total assignments in existing entry:", n_assign)

# recv coverage
nm = json.load(open(f"{AKI}/nomercy/albert.json"))["moves"]
scm = json.load(open(f"{AKI}/source_clip_map.json"))["map"]
recv_n = sum(1 for m in nm if scm.get(m["display_name"], {}).get("recv_anim_file_id"))
print()
print(f"NM moves with recv_anim_file_id: {recv_n}/{len(nm)}")
add = json.load(open(f"{AKI}/move_clip_map_additions.json"))["map"]
overlap = [m["display_name"] for m in nm if m["display_name"] in add]
print("Albert moves in move_clip_map_additions:", overlap)
