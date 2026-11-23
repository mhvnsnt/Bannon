#!/usr/bin/env python3
"""Verify the 8 built movesets before push. Fails loudly on any problem."""
import json, os, sys

WD = os.path.dirname(os.path.abspath(__file__))
LIB_PATH = "/home/hatch/workspace/bannon-2k26-movesets/out/library/2k26-moves.json"
OUT = os.path.join(WD, "out")

lib = json.load(open(LIB_PATH))
by_id = {}
for m in lib["moves"]:
    by_id.setdefault(m["source"]["move_id"], []).append(m)

slotmap = json.load(open(os.path.join(WD, "ref_slot-map.json")))
SLOT_INFO = {s["slot"]: s for s in slotmap["slots"]}

# import the derivation + plans from the build script by re-running its
# validation part only (it rebuilds files — harmless, deterministic)
sys.argv = ["build_movesets.py"]
exec(open(os.path.join(WD, "build_movesets.py")).read().split(
    "# ---------------------------------------------------------------- templates")[0])

MANAGER = json.load(open(os.path.join(WD, "ref_template_manager_1238.json")))
REFEREE = json.load(open(os.path.join(WD, "ref_template_referee_684.json")))

ORIG = {
    249: "ref_249_empty.json",
    273: "orig_273_ring_bell_staff_2017.json",
    274: "orig_274_unknown.json",
    276: "orig_276_unknown.json",
    374: "orig_374_unknown.json",
    444: "orig_444_unknown.json",
    554: "orig_554_michael_cole.json",
    663: "orig_663_referee_chad_patton.json",
}
# swap plans re-declared here (single source of truth is build_movesets.py;
# this is a cross-check read from the built files' built_moveset block)
fails = []
def check(cond, msg):
    if not cond:
        fails.append(msg)

for char_id, orig_name in ORIG.items():
    orig = json.load(open(os.path.join(WD, orig_name)))
    fname = orig_name.replace("orig_", "").replace("ref_249_empty.json",
                                                   "249_unknown.json")
    built = json.load(open(os.path.join(OUT, fname)))
    assert built["char_id_2k26"] == char_id
    oshape, bshape = orig["moveset_2k26_shape"], built["moveset_2k26_shape"]
    # 1. decoded vectors untouched
    for k in ("assigned_moves_36", "combo_linkers_f1", "paybacks_f5", "f3", "f6"):
        check(oshape[k] == bshape[k], f"{char_id}: {k} changed!")
    check(orig["format"] == built["format"], f"{char_id}: format changed")
    check(orig["source_moveset"] == built["source_moveset"],
          f"{char_id}: source_moveset changed")
    # 2. slots well-formed
    slots = bshape["slots"]
    seen = set()
    for s in slots:
        check(0 <= s["slot"] <= 357, f"{char_id}: slot out of range {s['slot']}")
        check(s["slot"] not in seen, f"{char_id}: dup slot {s['slot']}")
        seen.add(s["slot"])
        info = SLOT_INFO[s["slot"]]
        check(s["situation"] == info["situation"],
              f"{char_id}: slot {s['slot']} situation mismatch")
        check(s["bannon_slots"] == info["bannon_slots"],
              f"{char_id}: slot {s['slot']} bannon_slots mismatch")
        check(s.get("f4") == 4, f"{char_id}: slot {s['slot']} f4 != 4")
        recs = by_id.get(s["move_id"])
        check(recs is not None, f"{char_id}: slot {s['slot']} move "
              f"{s['move_id']} not in library")
        if recs:
            check(s["variant_records"] == len(recs),
                  f"{char_id}: slot {s['slot']} variant_records "
                  f"{s['variant_records']} != {len(recs)}")
    check(bshape["slots_assigned"] == len(slots),
          f"{char_id}: slots_assigned mismatch")
    check(sorted(seen) == [s["slot"] for s in slots],
          f"{char_id}: slots not sorted")
    # 3. swapped slots are NAMED library moves with the right display name
    custom = set(built["built_moveset"]["custom_slots"])
    for s in slots:
        if s["slot"] in custom:
            named = [r for r in by_id[s["move_id"]] if r.get("display_name")]
            check(bool(named), f"{char_id}: swapped slot {s['slot']} "
                  f"move {s['move_id']} has no named record")
            check(s["name_status"] == "named" and
                  s["display_name"] == named[0]["display_name"],
                  f"{char_id}: swapped slot {s['slot']} name mismatch: "
                  f"{s['display_name']} vs {named[0]['display_name']}")
    # 4. non-swapped slots identical to the template
    template = MANAGER if len(slots) == 283 else REFEREE
    tslots = {s["slot"]: s for s in template["moveset_2k26_shape"]["slots"]}
    for s in slots:
        if s["slot"] not in custom:
            check(s == tslots[s["slot"]],
                  f"{char_id}: non-swapped slot {s['slot']} differs from template")
    # 5. curated_109 re-derives exactly
    got = derive_curated(slots)
    check(got == bshape["curated_109"], f"{char_id}: curated_109 mismatch")
    check(len(got) == bshape["curated_109_filled"],
          f"{char_id}: curated_109_filled mismatch")
    # 6. sig/fin block sanity: slot 47 is the finisher
    fin = {s["slot"]: s for s in slots}[47]
    print(f"{char_id}: OK slots={len(slots)} curated={len(got)} "
          f"finisher(47)={fin['display_name']} ({fin['move_id']}) "
          f"custom={sorted(custom)}")

if fails:
    print("\nFAILURES:")
    for f in fails:
        print(" -", f)
    sys.exit(1)
print("\nALL CHECKS PASSED")
