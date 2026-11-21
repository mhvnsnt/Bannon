#!/usr/bin/env python3
"""M2 lane: link 2K moves to verified No Mercy animation + damage data.

Sources (all verified live 2026-11-19):
  - western-heart main, teardown/wwf-no-mercy/moves/moves.json
    (1,682 entries; the game's own move table: name, anim_id, anim_file_id,
    damage_info, master_move_id, menu label). Spot-checked against the
    hand-verified MOVE-ANIM-MAP.md / DT_BannonMoveAnimMap_AKI.json on 8 moves
    (Stunner 1228, German 01 1360, German Pin 1416, Multiple German 1649,
    Piledriver 01 191, Frog Splash 3517, Spear 2200, Senton 01 3468) — exact.
  - western-heart main, teardown/wwf-no-mercy/moves/move-damage.json
    (2,136 rows; damage_index == list position, verified for all rows).

Rules (no guessing):
  - NEW AnimId link only on an EXACT normalized-name match between the 2K
    DisplayName and a No Mercy move name, where the match is unambiguous
    (one AnimID) OR resolved by the 2K row's own required position/context
    with all other candidates excluded by that same signal.
  - Confidence Medium for all machine-matched links (the hand-verified 10
    stay High/Medium as the No Mercy lane set them).
  - DamageIndex + damage split fields copied VERBATIM from the damage row
    the NM move entry points at (damage_info), following the converter's
    own AKI precedent (spirit_drain kept negative as stored).
  - AkiMenuLabel copied verbatim from the NM entry's menu label.
  - The 10 hand-verified links are NEVER overwritten (their AnimId/
    AnimFileId/AnimConfidence stay exactly as the lane set them); they only
    gain damage + menu label.
  - MoveMontage / GrappleScenePath / PreviewThumbnail untouched (blocked on
    UE compile + montage authoring; no assets exist).
"""
import json
import re
import sys
from collections import defaultdict

WORK = "/home/hatch/workspace/bannon-verify-and-complete/lanes/moves-m2/work"

FIRST_MOVE_ANIM = 0x3322

# --- Explicit new links: 2K slug -> No Mercy move name.
# The AnimID/file/damage are READ from moves.json; only the pairing is stated
# here. 'pick' disambiguates when the name has several NM entries.
NEW_LINKS = {
    # Unambiguous exact-name matches (single AnimID in the NM table).
    "backslide_pin":         ("Backslide Pin", None),
    "brainbuster":           ("Brainbuster", None),
    "chokeslam":             ("Chokeslam", None),
    "death_valley_driver":   ("Death Valley Driver", None),
    "diving_headbutt":       ("Diving Headbutt", None),
    "dragon_sleeper_hold":   ("Dragon Sleeper Hold", None),
    "electric_chair_drop":   ("Electric Chair Drop", None),
    "eye_rake":              ("Eye rake", None),
    "full_nelson_face_drop": ("Full Nelson Face Drop", None),
    "full_nelson_slam":      ("Full Nelson Slam", None),
    "guillotine_drop":       ("Guillotine Drop", None),
    "low_blow":              ("Low Blow", None),
    "roundhouse_kick":       ("Roundhouse Kick", None),
    "running_knee_strike":   ("Running Knee Strike", None),
    "sharpshooter":          ("Sharpshooter", None),
    "small_package":         ("Small Package", None),
    "standing_armbar":       ("Standing Armbar", None),
    "suplex":                ("Suplex", None),
    "tombstone_piledriver":  ("Tombstone Piledriver", None),
    # Ambiguous names, resolved by the 2K row's own required position/context.
    # reverse_suplex: 2K requires Rear (STANDING_REAR) -> Back Grapple Strong
    #   entry (1342); the other candidate is Front Grapple Strong (369).
    "reverse_suplex":        ("Reverse Suplex", "Back Grapple Strong"),
    # knee_drop: 2K is a grounded Face-Up attack (Power 34), not a dive ->
    #   Running Ground Attack (3463); the other candidate is a Flying Attack
    #   Strong (top-rope aerial, 3553).
    "knee_drop":             ("Knee Drop", "Running Ground Attack"),
}

# --- The 10 hand-verified links: slug -> (NM name, AnimID to pin the entry).
# AnimId/AnimFileId/AnimConfidence are NOT touched; only damage + menu label
# are added, read from the NM entry the lane's AnimID points at.
EXISTING_LINKS = {
    "core_stunner":           ("Stone Cold Stunner", 1228),
    "german_suplex":          ("German Suplex 01", 1360),
    "german_suplex_pin":      ("German Suplex Pin", 1416),
    "multiple_german_suplex": ("Multiple German Suplex", 1649),
    "ankle_lock":             ("Ankle Lock", 3210),   # ground face-up pick
    "gore":                   ("Spear", 2200),
    "spear":                  ("Spear", 2200),
    "piledriver":             ("Piledriver 01", 191),
    "frog_splash":            ("Frog Splash", 3517),
    "senton_splash":          ("Senton Splash 01", 3468),
}


def norm(s):
    return re.sub(r"[^a-z0-9]+", " ", s.lower()).strip()


def main():
    moves2k = json.load(open(f"{WORK}/DT_BannonMoves_2K.json"))
    nm = json.load(open(f"{WORK}/moves-nm.json"))
    dmg_table = json.load(open(f"{WORK}/move-damage-nm.json"))

    # damage_index == list position (verified for all 2,136 rows).
    assert all(r["damage_index"] == i for i, r in enumerate(dmg_table))

    entries = []
    for f in nm["files"]:
        for e in f["entries"]:
            entries.append({"file_id": f["file_id"], "label": f["label"], **e})
    by_name = defaultdict(list)
    for e in entries:
        if e["name"] and e["name"] != "None":
            by_name[norm(e["name"])].append(e)

    def resolve_new(slug, nm_name, pick_label):
        hits = by_name[norm(nm_name)]
        assert hits, f"{slug}: no NM entry named {nm_name!r}"
        if pick_label is None:
            aids = set(h["anim_id"] for h in hits)
            assert len(aids) == 1, f"{slug}: ambiguous {nm_name} {sorted(aids)}"
            assert len(hits) == 1, f"{slug}: {len(hits)} entries share one anim"
            return hits[0]
        cands = [h for h in hits if pick_label in h["label"]]
        assert len(cands) == 1, f"{slug}: pick {pick_label!r} -> {len(cands)}"
        return cands[0]

    def resolve_existing(slug, nm_name, anim_id):
        hits = [h for h in by_name[norm(nm_name)] if h["anim_id"] == anim_id]
        assert len(hits) == 1, f"{slug}: {nm_name} anim {anim_id} -> {len(hits)}"
        return hits[0]

    def hex4(fid):
        # '0x37ee' (NM file) -> '0x37EE' (2K table convention: uppercase).
        return "0x" + fid[2:].upper()

    links = {}   # slug -> dict of all fields to set
    for slug, (nm_name, pick) in NEW_LINKS.items():
        assert slug in moves2k, slug
        assert moves2k[slug]["AnimId"] == -1, f"{slug} already linked"
        e = resolve_new(slug, nm_name, pick)
        anim_id = e["anim_id"]
        assert anim_id >= 0, slug
        file_hex = hex4(e["anim_file_id"])
        # AKI numbering rule (proved by the No Mercy lane): file = AnimID + 0x3322.
        assert int(file_hex, 16) == anim_id + FIRST_MOVE_ANIM, slug
        d = dmg_table[e["damage_info"]]
        links[slug] = {
            "nm_name": e["name"], "anim_id": anim_id, "file_hex": file_hex,
            "confidence": "Medium", "damage_index": e["damage_info"],
            "menu_label": e["label"], "dmg": d, "new_anim": True,
        }

    for slug, (nm_name, anim_id) in EXISTING_LINKS.items():
        row = moves2k[slug]
        assert row["AnimId"] == anim_id, f"{slug}: table AnimId {row['AnimId']} != {anim_id}"
        e = resolve_existing(slug, nm_name, anim_id)
        assert int(hex4(e["anim_file_id"]), 16) == anim_id + FIRST_MOVE_ANIM
        assert row["AnimFileId"] == hex4(e["anim_file_id"]), slug
        d = dmg_table[e["damage_info"]]
        links[slug] = {
            "nm_name": e["name"], "anim_id": anim_id, "file_hex": row["AnimFileId"],
            "confidence": row["AnimConfidence"], "damage_index": e["damage_info"],
            "menu_label": e["label"], "dmg": d, "new_anim": False,
        }

    # Apply to the table.
    dmg_fields = ["spirit_gain", "spirit_drain", "blood_chance", "ko_chance",
                  "head_damage", "body_damage", "arm_damage", "leg_damage",
                  "move_type"]
    dt_fields = ["SpiritGain", "SpiritDrain", "BloodChance", "KOChance",
                 "HeadDamage", "BodyDamage", "ArmDamage", "LegDamage", "MoveType"]
    for slug, L in links.items():
        row = moves2k[slug]
        if L["new_anim"]:
            row["AnimId"] = L["anim_id"]
            row["AnimFileId"] = L["file_hex"]
            row["AnimConfidence"] = L["confidence"]
        row["DamageIndex"] = L["damage_index"]
        for df, tf in zip(dmg_fields, dt_fields):
            row[tf] = L["dmg"][df]
        row["AkiMenuLabel"] = L["menu_label"]

    # Write the updated table with the converter's exact dump settings.
    with open(f"{WORK}/DT_BannonMoves_2K.new.json", "w", encoding="utf-8") as f:
        json.dump(moves2k, f, indent=1, ensure_ascii=False)
        f.write("\n")

    # Per-link report for M2_DATATABLE.md.
    report = []
    for slug in sorted(links):
        L = links[slug]
        d = L["dmg"]
        report.append({
            "slug": slug, "nm_name": L["nm_name"], "anim_id": L["anim_id"],
            "file_hex": L["file_hex"], "confidence": L["confidence"],
            "damage_index": L["damage_index"], "menu_label": L["menu_label"],
            "new_anim": L["new_anim"],
            "damage": d["damage"], "spirit_gain": d["spirit_gain"],
            "spirit_drain": d["spirit_drain"], "blood_chance": d["blood_chance"],
            "ko_chance": d["ko_chance"], "head": d["head_damage"],
            "body": d["body_damage"], "arm": d["arm_damage"],
            "leg": d["leg_damage"], "move_type": d["move_type"],
        })
    json.dump(report, open(f"{WORK}/link_report.json", "w"), indent=1)

    new_anim = sum(1 for L in links.values() if L["new_anim"])
    print(f"linked moves total: {len(links)} "
          f"({new_anim} new AnimId, {len(links) - new_anim} existing + damage)")
    print(f"AnimId filled after: {sum(1 for v in moves2k.values() if v['AnimId'] != -1)}")
    print(f"DamageIndex filled after: {sum(1 for v in moves2k.values() if v['DamageIndex'] >= 0)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
