#!/usr/bin/env python3
"""Build assets/creation/caw-templates-2k26.json — all 200 2K26 CAW template slots.

Sources (all local, no guessing):
- audit wave-1 JSON: ~/workspace/bannon-2k26-model-audit/deliverables/assets/data/2k26-model-audit-w1.json
  (200 entries, category unnamed_caw_template, charIds 3000-3199; 100 with movesets)
- decoded movesets: ~/workspace/bannon-2k26-movesets/out/library/movesets/2k26/<id>_unknown.json
  (CharMoveSetDataTable.jsfb decode; 100 template movesets = 13 distinct move-content variants)
- slot-map: assets/moves/moveset-2k26/slot-map.json (358-slot situation + Bannon-109 bridge)

Provenance rules:
- MOVESET data is verbatim 2K26 (CharMoveSetDataTable.jsfb). moveset_bannon is a pure
  derivation: curated_109 (bannon slot -> 2K26 slot number) joined to the slots list
  (2K26 slot number -> move_id + display_name). Join verified 0-missing on every variant.
- BODY presets are Bannon-side starting points (body_source "bannon-derived"). The 2K26
  body-template tables (CAS/BodyTypeMatrixData.jsfb, CAS/Defaults/*Archetypes.jsfb,
  CAS/Defaults/*CharacterAppearances.jsfb) are inventoried but NOT decoded yet, and the
  CharMoveSetDataTable rows carry no body/gender data. When the decode lands, replace
  the body values with the real table values. The 6 shapes reuse the game's existing
  template-picker vocabulary verbatim (BANNON_CAW_FRONT TEMPLATES).
- Templates stay UNNAMED. No names are assigned; display is "TEMPLATE <charId>".
"""
import json, hashlib

AUDIT = "/home/hatch/workspace/bannon-2k26-model-audit/deliverables/assets/data/2k26-model-audit-w1.json"
MOVESET_DIR = "/home/hatch/workspace/bannon-2k26-movesets/out/library/movesets/2k26"
OUT = "/home/hatch/workspace/bannon-working-game/audit-templates/caw-templates-2k26.json"

# The game's existing 6 base shapes, verbatim (BANNON_CAW_FRONT TEMPLATES).
SHAPES = {
    "M_CRUISE":   {"label": "Male · Cruiserweight", "body": {"fem": 0, "musc": 0.55, "fat": 0.15, "height": 0.92}},
    "M_ATHLETIC": {"label": "Male · Athletic",      "body": {"fem": 0, "musc": 0.7,  "fat": 0.18, "height": 1.0}},
    "M_POWER":    {"label": "Male · Powerhouse",    "body": {"fem": 0, "musc": 0.9,  "fat": 0.32, "height": 1.06}},
    "M_GIANT":    {"label": "Male · Giant",         "body": {"fem": 0, "musc": 0.85, "fat": 0.5,  "height": 1.18}},
    "F_ATHLETIC": {"label": "Female · Athletic",    "body": {"fem": 1, "musc": 0.5,  "fat": 0.2,  "height": 0.9}},
    "F_POWER":    {"label": "Female · Powerhouse",  "body": {"fem": 1, "musc": 0.72, "fat": 0.28, "height": 0.98}},
}

# 13 distinct move-content variants (content hash over slots + assigned_moves_36 +
# curated_109; the char_id field itself excluded). Membership recomputed 2026-11-22.
VARIANT_MEMBERS = {
    "V01": [3000, 3001],
    "V02": [3002],
    "V03": list(range(3003, 3050)),
    "V04": [3050],
    "V05": [3051],
    "V06": [3052, 3065, 3066, 3067, 3068, 3069, 3070, 3071, 3080, 3081, 3082, 3083, 3084, 3085],
    "V07": [3053],
    "V08": [3054],
    "V09": [3055],
    "V10": [3056],
    "V11": [3057],
    "V12": [3058, 3059, 3060, 3061, 3062, 3063, 3064],
    "V13": list(range(3072, 3080)) + list(range(3086, 3100)),
}

# Variant -> body shape, with the move evidence for each choice. These are STARTING
# POINTS (the user edits them in the editor), not 2K26 body data — see module docstring.
VARIANT_BODY = {
    "V01": ("M_ATHLETIC", "Generic base moveset (DDT 1 / Rock Bottom 1) — neutral athletic start."),
    "V02": ("M_ATHLETIC", "Generic base moveset +1 ring-entry slot — neutral athletic start."),
    "V03": ("M_ATHLETIC", "The default template moveset (47 slots share it) — neutral athletic start."),
    "V04": ("M_ATHLETIC", "Diamond Cutter 2 + Belly to Back Inverted Slam — agile all-rounder."),
    "V05": ("M_ATHLETIC", "Curtain Call + Shattered Dreams — agile all-rounder."),
    "V06": ("M_CRUISE",   "Rose Plant 1 + Avalanche Hurricanrana 1 — aerial lean."),
    "V07": ("M_ATHLETIC", "Glorious DDT 2 + Tornado DDTs — all-rounder."),
    "V08": ("M_POWER",    "Samoan Driver 1 + Rump Shaker 1 — power lean."),
    "V09": ("M_CRUISE",   "Diving Body Splash 4 + Fisherman Suplex 3 — diving lean."),
    "V10": ("M_POWER",    "Attitude Adjustment 2 — power lean."),
    "V11": ("M_POWER",    "Full Nelson Facebuster + Bulldog 8 — power lean."),
    "V12": ("M_POWER",    "Full Nelson Facebuster + Bulldog 8 — power lean."),
    "V13": ("M_ATHLETIC", "Overhead Belly-to-Belly 1 + Thesz Press base — all-rounder."),
}

# Body-only templates (3100-3199) cycle the full 6-shape vocabulary in charId order,
# so every body-only template still gives a distinct starting body.
BODY_ONLY_CYCLE = ["M_CRUISE", "M_ATHLETIC", "M_POWER", "M_GIANT", "F_ATHLETIC", "F_POWER"]


def load_moveset(cid):
    with open(f"{MOVESET_DIR}/{cid}_unknown.json") as f:
        return json.load(f)["moveset_2k26_shape"]


def signature_moves(shape):
    sigs = sorted({s["display_name"] for s in shape["slots"]
                   if s.get("situation") == "signatures / finishers" and s.get("display_name")})
    return sigs


def curated_bannon_view(shape):
    """curated_109 (bannon slot -> 2K26 slot no.) joined to slots (2K26 slot no. -> move)."""
    by_slot = {s["slot"]: s for s in shape["slots"]}
    out = {}
    for bannon_slot, slot_no in sorted(shape.get("curated_109", {}).items()):
        rec = by_slot.get(slot_no)
        assert rec is not None, f"curated join failed: {bannon_slot} -> slot {slot_no}"
        out[bannon_slot] = {"move_id": rec["move_id"], "name": rec["display_name"],
                            "slot_2k26": slot_no}
    return out


def main():
    audit = json.load(open(AUDIT))
    entries = {e["char_id"]: e for e in audit["entries"]
               if isinstance(e.get("char_id"), int) and 3000 <= e["char_id"] <= 3199}
    assert len(entries) == 200, f"expected 200 template entries, got {len(entries)}"

    # Verify variant membership covers exactly 3000-3099 with no overlap.
    covered = sorted(c for members in VARIANT_MEMBERS.values() for c in members)
    assert covered == list(range(3000, 3100)), "variant membership != 3000-3099"

    # Verify every variant's members share identical move content (content hash).
    def content_sig(cid):
        s = load_moveset(cid)
        slots = tuple(sorted((x["slot"], x["move_id"]) for x in s["slots"]))
        am = tuple(sorted((a["index"], a["move_id"]) for a in s.get("assigned_moves_36", [])))
        cur = tuple(sorted(s.get("curated_109", {}).items()))
        return hashlib.md5(repr((slots, am, cur)).encode()).hexdigest()

    variants = {}
    variant_of = {}
    for vid, members in sorted(VARIANT_MEMBERS.items()):
        sigs = {content_sig(c) for c in members}
        assert len(sigs) == 1, f"{vid} members differ in content: {members}"
        rep = load_moveset(members[0])
        shape_key, evidence = VARIANT_BODY[vid]
        variants[vid] = {
            "templates": members,
            "template_count": len(members),
            "slots_assigned": rep["slots_assigned"],
            "curated_109_filled": rep["curated_109_filled"],
            "signature_moves": signature_moves(rep),
            "body_shape": shape_key,
            "body_archetype": SHAPES[shape_key]["label"],
            "body": SHAPES[shape_key]["body"],
            "body_evidence": evidence,
            "moveset_bannon": curated_bannon_view(rep),
        }
        for c in members:
            variant_of[c] = vid

    templates = []
    for cid in range(3000, 3200):
        e = entries[cid]
        assert e["category"] == "unnamed_caw_template" and e["proposed_use"] == "CAS_TEMPLATE"
        assert e["name"] is None, f"template {cid} unexpectedly named in audit"
        if cid < 3100:
            assert e["has_moveset"], f"{cid} should have a moveset per audit"
            vid = variant_of[cid]
            v = variants[vid]
            assert e["moveset_slots_assigned"] == v["slots_assigned"], f"{cid} slots mismatch"
            assert e["moveset_curated_109_filled"] == v["curated_109_filled"], f"{cid} curated mismatch"
            templates.append({
                "char_id": cid,
                "has_moveset": True,
                "moveset_file": f"assets/moves/moveset-2k26/movesets/2k26/{cid}_unknown.json",
                "moveset_slots_assigned": e["moveset_slots_assigned"],
                "moveset_curated_109_filled": e["moveset_curated_109_filled"],
                "moveset_variant": vid,
                "signature_moves": v["signature_moves"],
                "body_shape": v["body_shape"],
                "body_archetype": v["body_archetype"],
                "body": v["body"],
                "body_source": "bannon-derived",
                "moveset_source": "2k26 CharMoveSetDataTable",
            })
        else:
            assert not e["has_moveset"] and e["moveset_file"] is None, f"{cid} should lack a moveset"
            shape_key = BODY_ONLY_CYCLE[(cid - 3100) % len(BODY_ONLY_CYCLE)]
            templates.append({
                "char_id": cid,
                "has_moveset": False,
                "moveset_file": None,
                "moveset_slots_assigned": 0,
                "moveset_curated_109_filled": 0,
                "moveset_variant": None,
                "signature_moves": [],
                "body_shape": shape_key,
                "body_archetype": SHAPES[shape_key]["label"],
                "body": SHAPES[shape_key]["body"],
                "body_source": "bannon-derived",
                "moveset_source": None,
            })

    out = {
        "_meta": {
            "source": "WWE 2K26 v1.06 (FitGirl) — CharMoveSetDataTable.jsfb (bakedfile02/Roster), "
                      "decoded by the 2K26 moveset library lane; audit wave-1 JSON (2k26-model-audit-w1.json).",
            "built": "2026-11-22",
            "built_by": "working-game lane (i1) — CAW templates",
            "purpose": "The 200 unnamed CAW template slots (charIds 3000-3199) as Create-A-Wrestler "
                       "starting points, the WWE way: a template pick pre-fills a body preset + a "
                       "moveset preset. Templates stay UNNAMED — they are not roster characters.",
            "counts": {
                "templates": 200,
                "with_moveset": 100,
                "body_only": 100,
                "moveset_variants": 13,
                "moveset_variant_note": "100 moveset files, 13 distinct move-content variants "
                                        "(content hash over slots + assigned_moves_36 + curated_109).",
            },
            "wwe_flow": "2K26 CAS screens (CAS_Screens.jsfb): create_onboarding -> gimmick_select -> "
                        "create_body_template -> create_body_height_weight -> create_block_body_* -> "
                        "create_superstar_performance -> create_paybacks. The body template + the "
                        "moveset preset together form the creation starting point.",
            "body_provenance": "Body presets are Bannon-side starting points (body_source "
                               "'bannon-derived'), NOT 2K26 body data: the CharMoveSetDataTable rows "
                               "carry no body/gender data, and the 2K26 body-template tables "
                               "(CAS/BodyTypeMatrixData.jsfb, CAS/Defaults/Male|FemaleSuperstarArchetypes.jsfb, "
                               "CAS/Defaults/Male|FemaleCharacterAppearances.jsfb) are inventoried but "
                               "not decoded yet. Replace these values with the real table values when "
                               "the decode lands. The 6 shapes reuse the game's existing template-picker "
                               "vocabulary verbatim.",
            "moveset_provenance": "Moveset data is verbatim 2K26. moveset_bannon (per variant) is a pure "
                                  "derivation: curated_109 (bannon slot -> 2K26 slot number) joined to the "
                                  "slots list (2K26 slot number -> move_id + display_name); join verified "
                                  "0-missing on all 13 variants. move_id joins to assets/moves/2k26/animit-move-map.json "
                                  "(210/215 distinct template move_ids in the map, all with a known 2K26 clip file) "
                                  "for clip resolution when the AnimIT conversion lands the clips.",
            "clip_note": "No template move name matches an existing engine clip name "
                         "(0/210 vs clips_available.json, exact + normalized) — the 2K26 move names and "
                         "the engine clip names are different vocabularies. The stored moveset_bannon is "
                         "the input the moveset-fill/clip program resolves to clips; do NOT write 2K26 "
                         "display names into engine slots (the phantom filter drops them).",
            "tiers": {
                "3000-3049": "standard templates — 106-107 slots assigned, 23 curated slots filled",
                "3050-3099": "expanded templates — 144-146 slots assigned, 34 curated slots filled",
                "3100-3199": "body-only templates — no moveset in the 2K26 table; body preset only",
            },
        },
        "body_shapes": {k: {"label": v["label"], "body": v["body"]} for k, v in SHAPES.items()},
        "variants": variants,
        "templates": templates,
    }
    with open(OUT, "w") as f:
        json.dump(out, f, indent=1)
    print(f"wrote {OUT}")
    print(f"templates: {len(templates)}, with moveset: {sum(1 for t in templates if t['has_moveset'])}, "
          f"variants: {len(variants)}")
    import os
    print(f"size: {os.path.getsize(OUT)} bytes")


if __name__ == "__main__":
    main()
