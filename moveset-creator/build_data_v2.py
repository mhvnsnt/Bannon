#!/usr/bin/env python3
"""Build the moveset creator v2 data from the moveset-fill program output.

Reads:  ~/workspace/moveset-fill/pooled_library.json (13,447 deduped moves)
        ~/workspace/moveset-fill/movesets/*.json (209 wrestlers, run #4:
        phase 1 slot-correctness fix + phase 2 system slots — 249-276
        of 358 slots each, 55,410 slotted total)
Writes: app/data/roster.json            (meta + categories + wrestler list)
        app/data/library.json           (deduped move library, trimmed)
        app/data/wrestlers/<id>.json    (one file per wrestler: slots+unslotted)

Deterministic and re-runnable — re-run when the fill refreshes (G4 clip
linkage, VPW2 finishers, new wrestlers). The viewer stays on the 358 shape;
BANNON-EXTENDED-SLOTS.md (522 positions) is the in-game editor's design,
not the viewer's.

Slot->category map is derived from fill_movesets.py SLOT_RANGES (SPEC §2.2)
plus SYSTEM_RANGES (the 50 system slots: reversals, evasion, ring in/out,
rope climbs, tag/dual, comebacks, get-ups, environment, system taunts,
idle, entrance); the converter parses those ranges out of the pipeline
file and asserts the viewer categories cover exactly the 235 fillable
slots + 50 system slots (+ 5 tag slots, kept editable as in v1 even
though the fill leaves them empty). System slots live in their own
"system" category (shown as the SYSTEM row in the MOVES list, after
PRE-MATCH) — the fill pipeline itself classifies them as system, and
in real 2K26 they are system-assigned, not user-editable moveset slots,
so folding them into FRONT/ROPE/etc. would misfile them.
"""
import ast
import collections
import glob
import json
import os
import sys

FILL = os.path.expanduser("~/workspace/moveset-fill")
OUT = os.path.expanduser("~/workspace/moveset-creator-v2/app/data")
WORK = os.path.expanduser("~/workspace/moveset-creator-v2")


def R(ranges):
    out = []
    for lo, hi in ranges:
        out.extend(range(lo, hi + 1))
    return sorted(out)


# slot -> viewer category, from the fill SLOT_RANGES situations
CATEGORIES = [
    ("strike_stand", "Standing Strikes", R([(0, 5)])),
    ("strike_run", "Running Attacks", R([(6, 11)])),
    ("grapple_front", "Front Grapples", R([(12, 22), (38, 41), (45, 47)])),
    ("grapple_back", "Back Grapples", R([(23, 32)])),
    ("corner", "Corner", R([(33, 34), (35, 37), (42, 44), (98, 99), (100, 107),
                            (108, 108), (109, 111), (112, 113), (114, 114),
                            (116, 119), (121, 121)])),
    ("ground", "Ground", R([(48, 49), (50, 55), (57, 61), (62, 68), (69, 73),
                            (74, 81), (83, 86), (171, 176), (177, 178), (220, 220)])),
    ("rope", "Rope", R([(87, 89), (120, 120), (122, 123), (124, 124),
                        (125, 127), (128, 128)])),
    ("whip", "Irish Whip", R([(92, 93)])),
    ("carry", "Carry", R([(94, 97), (184, 192), (225, 227), (229, 230)])),
    ("apron", "Apron", R([(130, 136)])),
    ("dive", "Diving", R([(138, 143), (144, 149), (163, 168), (238, 240)])),
    ("springboard", "Springboard", R([(150, 153), (156, 160)])),
    ("tag", "Tag Team", R([(179, 183)])),
    ("taunt", "Taunts", R([(241, 251), (255, 279), (283, 294), (296, 298)])),
    ("finisher", "Finishers", []),
    # The 50 system slots, from fill_movesets.py SYSTEM_RANGES (asserted
    # equal to the parsed set in main()): reversals 82/221, evasion 90-91,
    # apron dive 137, barricade grapple 170, dual tag 193/213-216, comeback
    # 195, get-up 196, ring in/out 198-202, rope climb 203-204, tag
    # stereo/aided 205-212, leg-caught counters 217-218, environment
    # 222-224/228/232/234, top-rope dive 237, system taunts 252-254/
    # 280-282/295, idle 308-310, entrance/victory 311-313.
    ("system", "System", R([(82, 82), (90, 91), (137, 137), (170, 170),
                            (193, 193), (195, 196), (198, 202), (203, 204),
                            (205, 212), (213, 216), (217, 218), (221, 221),
                            (222, 224), (228, 228), (232, 232), (234, 234),
                            (237, 237), (252, 254), (280, 282), (295, 295),
                            (308, 310), (311, 313)])),
]

SLOT_TO_CAT = {}
for cid, _label, slots in CATEGORIES:
    for s in slots:
        assert s not in SLOT_TO_CAT, f"slot {s} in two categories"
        SLOT_TO_CAT[s] = cid


def ranges_from_pipeline(name):
    """Parse a *_RANGES list out of fill_movesets.py (no import — the
    module does work on import) and return the slot set."""
    src = open(os.path.join(FILL, "fill_movesets.py")).read()
    tree = ast.parse(src)
    for node in ast.walk(tree):
        if isinstance(node, ast.Assign):
            for t in node.targets:
                if isinstance(t, ast.Name) and t.id == name:
                    ranges = ast.literal_eval(node.value)
                    out = set()
                    for lo, hi, _sit, _ban, _kind in ranges:
                        out.update(range(lo, hi + 1))
                    return out
    raise SystemExit(f"{name} not found in fill_movesets.py")


def fillable_from_pipeline():
    return ranges_from_pipeline("SLOT_RANGES")


def system_from_pipeline():
    return ranges_from_pipeline("SYSTEM_RANGES")


def cat_for_ranges(ranges):
    for lo, hi in ranges or []:
        if lo in SLOT_TO_CAT:
            return SLOT_TO_CAT[lo]
        if hi in SLOT_TO_CAT:
            return SLOT_TO_CAT[hi]
    return None


def cat_for_move(e):
    c = cat_for_ranges(e.get("ranges"))
    if c:
        return c
    role = e.get("role")
    if role == "double_team":
        return "tag"
    if role == "taunt":
        return "taunt"
    return "system"


def gr_for_move(e):
    role = e.get("role")
    kind = e.get("kind")
    b = e.get("bannon_slot") or ""
    s = e.get("strength")
    if role == "reversal":
        return "reversal"
    if role == "taunt" or e.get("situation") == "taunt" or "taunt" in b:
        return "taunt"
    if kind == "submission" or s == "submission":
        return "sub"
    if kind == "dive":
        return "dive"
    if b.startswith("spring_"):
        return "spring"
    if b.startswith("whip_"):
        return "whip"
    if b.startswith("run_"):
        return None  # slot's category label ("Running Attack") says it
    if s == "weak":
        return "light"
    if s == "strong":
        return "strong"
    if s in ("special", "maximum"):
        return "heavy"
    if s == "finisher":
        return "fin"
    return None


def display_name(e, anim_id=None):
    """Display name, with an honest label for the 14 unnamed VPW2 moves
    (real clip, no name in the VPW2 anim map): 'Unnamed VPW2 Move
    (Anim 2851)' — distinct per clip, never an invented name."""
    n = e.get("display_name")
    if n:
        return n
    g = e.get("game") or (e.get("source") or {}).get("game") or "?"
    aid = anim_id
    if aid is None:
        donors = e.get("donors") or []
        if donors:
            aid = (donors[0].get("animation") or {}).get("anim_id")
    if aid is None:
        aid = (e.get("animation") or {}).get("anim_id")
    if aid is None:
        aid = e.get("library_id", "").replace("vpw2_unnamed_", "")
    return f"Unnamed {g} Move (Anim {aid})"


def convert_pool_move(e):
    g = e["game"]
    cat = cat_for_move(e)
    c = e.get("category") or ""
    if g == "2K26" or c == "CAMMoveData" or not c:
        c = e.get("situation") or c
    m = {"n": display_name(e), "g": g, "c": c, "cat": cat}
    gr = gr_for_move(e)
    if gr:
        m["gr"] = gr
    if e.get("clip_linked"):
        m["clip"] = 1
    if g == "2K26" and (e.get("record") or {}).get("move_id"):
        m["k26"] = e["record"]["move_id"]
    if e.get("role") and e["role"] != "move":
        m["role"] = e["role"]
    return m


def convert_file_move(e):
    """Fallback for a move id referenced by a wrestler file but missing
    from the pooled library — convert from the per-file entry shape."""
    g = e["source"]["game"]
    mp = e.get("mapping_2k26") or {}
    cat = None
    if mp.get("slot") is not None and mp["slot"] in SLOT_TO_CAT:
        cat = SLOT_TO_CAT[mp["slot"]]
    elif mp.get("slot_range"):
        cat = cat_for_ranges([tuple(mp["slot_range"])])
    if not cat:
        role = mp.get("role")
        if role == "double_team":
            cat = "tag"
        elif role == "taunt":
            cat = "taunt"
        else:
            cat = "system"
    c = e["source"].get("category") or ""
    if g == "2K26" or c == "CAMMoveData" or not c:
        c = mp.get("slot_situation") or c
    m = {"n": display_name(e), "g": g, "c": c, "cat": cat}
    gr = gr_for_move({"role": mp.get("role"), "kind": None,
                      "bannon_slot": mp.get("bannon_slot"),
                      "strength": mp.get("slot_strength"),
                      "situation": mp.get("slot_situation")})
    if gr:
        m["gr"] = gr
    if (e.get("animation") or {}).get("clip_ref"):
        m["clip"] = 1
    k26 = (e.get("twok26_equivalent") or {}).get("move_id")
    if g == "2K26" and k26:
        m["k26"] = k26
    if mp.get("role") and mp["role"] != "move":
        m["role"] = mp["role"]
    return m


def main():
    fillable = fillable_from_pipeline()
    system = system_from_pipeline()
    assert len(fillable) == 235, f"fillable slots: {len(fillable)}"
    assert len(system) == 50, f"system slots: {len(system)}"
    assert not (fillable & system), "fillable/system overlap"
    sys_cat = {s for s, c in SLOT_TO_CAT.items() if c == "system"}
    assert sys_cat == system, (
        f"system category != SYSTEM_RANGES: missing {sorted(system - sys_cat)} "
        f"extra {sorted(sys_cat - system)}")
    covered = {s for s, c in SLOT_TO_CAT.items() if c != "tag"}
    assert covered == fillable | system, (
        f"category map != fillable+system set: "
        f"missing {sorted((fillable | system) - covered)} "
        f"extra {sorted(covered - (fillable | system))}")
    print(f"category map covers exactly the 235 fillable + 50 system slots "
          f"(+ 5 tag slots = {len(SLOT_TO_CAT)} editable)")

    # ---- library from the pooled master ----
    pool = json.load(open(os.path.join(FILL, "pooled_library.json")))
    moves = {}
    for e in pool["moves"]:
        lid = e["library_id"]
        assert lid not in moves, f"duplicate pool id {lid}"
        moves[lid] = convert_pool_move(e)
    print(f"pool: {len(moves)} distinct moves")

    # ---- wrestlers ----
    files = sorted(glob.glob(os.path.join(FILL, "movesets", "*.json")))
    assert len(files) == 209, f"moveset files: {len(files)}"
    roster = []
    wrestler_files = {}
    missing_ids = collections.Counter()
    name_mismatch = []
    no_fin = []
    no_sig = []
    total_slotted = 0
    total_unslotted = 0
    slot_counts = []
    for f in files:
        d = json.load(open(f))
        wid = os.path.basename(f)[:-5].replace("_", "-")
        s2 = d["moveset_2k26_shape"]
        # Run #4: slot counts vary per wrestler (phase 1 leave-empty rules
        # + 50 system slots each) — assert internal consistency, not 235.
        assert s2["slots_assigned"] == len(s2["slots"]), (wid, s2["slots_assigned"], len(s2["slots"]))
        slot_counts.append(len(s2["slots"]))
        slots = {}
        for s in s2["slots"]:
            assert s["slot"] in SLOT_TO_CAT, (wid, s["slot"], "no category")
            slots[str(s["slot"])] = s["move_id"]
            if s["move_id"] not in moves:
                missing_ids[s["move_id"]] += 1
        unslotted = []
        for u in s2["unslotted"]:
            unslotted.append(u["move_id"])
            if u["move_id"] not in moves:
                missing_ids[u["move_id"]] += 1
        a36 = s2.get("assigned_moves_36", [])
        for a in a36:
            if a["move_id"] not in moves:
                missing_ids[a["move_id"]] += 1
        fins = [a["display_name"] for a in a36 if a.get("kind") == "finisher"]
        sigs = [a["display_name"] for a in a36
                if a.get("kind") == "signature"][:4]
        if not fins:
            no_fin.append(d["wrestler"])
        if not sigs:
            no_sig.append(d["wrestler"])
        # cross-check per-file move names against the pool master
        by_id = {m["library_id"]: m for m in d["moves"]}
        for mid, m in by_id.items():
            if mid in moves and m["display_name"] and \
                    moves[mid]["n"] != m["display_name"]:
                name_mismatch.append((mid, m["display_name"], moves[mid]["n"]))
        sm = d.get("source_moveset") or {}
        koc2 = sm.get("koc2") or {}
        prof = d.get("profile") or {}
        roster.append({
            "id": wid,
            "name": d["wrestler"],
            "promo": d.get("promotion"),
            "style": d.get("style"),
            "vpw2": sm.get("slot"),
            "koc2": koc2.get("id"),
            "fin": fins[0] if fins else None,
            "sig": sigs,
            "spec": sm.get("vpw2_special_grapples") or [],
            "slots_n": len(slots),
            "unslotted_n": len(unslotted),
            "model": None,
            "height_cm": prof.get("height_cm"),
            "weight_kg": prof.get("weight_kg"),
        })
        wrestler_files[wid] = {"id": wid, "slots": slots,
                               "unslotted": unslotted}
        total_slotted += len(slots)
        total_unslotted += len(unslotted)
    print(f"wrestlers: {len(roster)}, slots {min(slot_counts)}-{max(slot_counts)}/358 "
          f"(mean {sum(slot_counts) / len(slot_counts):.1f}; "
          f"{total_slotted} slotted, {total_unslotted} unslotted, "
          f"{total_slotted + total_unslotted} moves in movesets)")
    print(f"no finisher flagged: {len(no_fin)} | no signatures: {len(no_sig)}")
    print(f"name mismatches vs pool: {len(name_mismatch)}")
    for mm in name_mismatch[:5]:
        print("   mismatch:", mm)
    print(f"referenced ids missing from pool: {len(missing_ids)} "
          f"({sum(missing_ids.values())} references)")
    if missing_ids:
        # fallback: convert the missing moves from the per-file entries
        by_id = {}
        for f in files:
            d = json.load(open(f))
            for m in d["moves"]:
                by_id.setdefault(m["library_id"], m)
        added = 0
        for mid in missing_ids:
            if mid not in by_id:
                raise SystemExit(f"move {mid} missing from pool AND files")
            moves[mid] = convert_file_move(by_id[mid])
            added += 1
        print(f"fallback-merged {added} moves from per-file entries")
    # Clip-linked slot count AFTER the merge: system moves (2k26_sys_*)
    # are not in the pooled library, so counting before the merge would
    # miss all 10,450 system slots.
    clip_linked_slots = sum(
        1 for wf in wrestler_files.values()
        for mid in wf["slots"].values()
        if moves.get(mid, {}).get("clip"))
    print(f"clip-linked slots: {clip_linked_slots} "
          f"({100.0 * clip_linked_slots / total_slotted:.1f}% of slotted)")

    # every fin/sig name must resolve to a library move (browser pre-select)
    names = {m["n"].lower(): lid for lid, m in moves.items()}
    unresolvable = []
    for w in roster:
        if w["fin"] and w["fin"].lower() not in names:
            unresolvable.append((w["name"], "fin", w["fin"]))
        for s in w["sig"]:
            if s.lower() not in names:
                unresolvable.append((w["name"], "sig", s))
    print(f"fin/sig names not in library: {len(unresolvable)}")
    for u in unresolvable[:10]:
        print("   unresolvable:", u)

    # ---- write ----
    os.makedirs(os.path.join(OUT, "wrestlers"), exist_ok=True)
    meta = {
        "counts": {
            "wrestlers": len(roster),
            "moves_total": len(moves),
            "moves_in_movesets": total_slotted + total_unslotted,
            "slots_total": 358,
            "slots_filled": total_slotted,
            "slots_min": min(slot_counts),
            "slots_max": max(slot_counts),
            "system_slots": len(system),
            "clip_linked_moves": sum(1 for m in moves.values()
                                     if m.get("clip")),
            "clip_linked_slots": clip_linked_slots,
        },
        "source": ("moveset-fill (fill_movesets.py) run #4: phase 1 slot-"
                   "correctness fix + phase 2 system slots, 209 wrestlers "
                   f"at {min(slot_counts)}-{max(slot_counts)}/358"),
        "shape": "2K26 358-slot",
        "built": "2026-11-20",
    }
    with open(os.path.join(OUT, "roster.json"), "w") as fh:
        json.dump({"meta": meta,
                   "categories": [{"id": cid, "label": label, "slots": slots}
                                  for cid, label, slots in CATEGORIES],
                   "wrestlers": roster},
                  fh, separators=(",", ":"))
    with open(os.path.join(OUT, "library.json"), "w") as fh:
        json.dump({"moves": moves}, fh, separators=(",", ":"))
    for wid, wf in wrestler_files.items():
        with open(os.path.join(OUT, "wrestlers", wid + ".json"), "w") as fh:
            json.dump(wf, fh, separators=(",", ":"))
    print(f"wrote roster.json + library.json + {len(wrestler_files)} "
          f"wrestler files to {OUT}")
    for p in ["roster.json", "library.json"]:
        print(f"  {p}: {os.path.getsize(os.path.join(OUT, p))} bytes")
    tot = sum(os.path.getsize(os.path.join(OUT, "wrestlers", wid + ".json"))
              for wid in wrestler_files)
    print(f"  wrestlers/: {tot} bytes total")
    with open(os.path.join(WORK, "build_report.json"), "w") as fh:
        json.dump({"meta": meta,
                   "slot_counts": {"min": min(slot_counts),
                                   "max": max(slot_counts),
                                   "mean": sum(slot_counts) / len(slot_counts)},
                   "system_slots": sorted(system),
                   "system_mapping": ("all 50 SYSTEM_RANGES slots -> 'system' "
                                      "category -> SYSTEM row in MOVES list, "
                                      "after PRE-MATCH; see WORKLOG"),
                   "no_finisher": no_fin,
                   "no_signatures": no_sig,
                   "name_mismatches": len(name_mismatch),
                   "missing_from_pool": len(missing_ids),
                   "unresolvable_fin_sig": unresolvable},
                  fh, indent=1)


if __name__ == "__main__":
    main()
