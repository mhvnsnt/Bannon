#!/usr/bin/env python3
"""Merge batch-b2 celeb stand-ins into model_sources.json.

Adds 4 NEW character entries (KRUSHA_P, PRINCE, CLUB_GOD, SLIME) — all
stand-in MODELS per Mars's indie stand-in rule (2026-11-21): the real
people (Pusha T / Lil Keed / BeatKing / Young Thug) were not found
anywhere, so each canon character gets the closest indie wrestler's
2K mod model. The stand-in is labeled in the bio and in model_sources.

Pattern: wave-3h merge_wave3c_models.py (glb_metrics, slots, scale).
Proc values come from the character's own _addChar roster row in
BANNON_v150.html, not the archetype defaults.

Usage: python3 merge_b2_models.py [model_sources.json] [out.json]
Defaults: repo/model_sources.json -> repo/model_sources.json (in place).
"""
import json
import os
import struct
import sys

WORK = os.path.expanduser("~/workspace/bannon-hunt-72/batch-b2")

# slug -> (canon key, attire key, game label, rig era)
JOBS = {
    "chris_bey": ("KRUSHA_P", "default", "WWE 2K26 (thirteen mod)", "2K26"),
    "carmelo_hayes": ("PRINCE", "mitb", "WWE 2K24 (dwebb199 mod)", "2K24"),
    "keith_lee": ("CLUB_GOD", "default", "WWE 2K24 (Breezus mod)", "2K24"),
    "trick_williams": ("SLIME", "rr26", "WWE 2K26 (Jebuscrisps mod)", "2K26"),
}

# Roster metadata from BANNON_v150.html _addChar rows (head 60a89fbc).
META = {
    "KRUSHA_P": {
        "name": "Krusha P", "label": "Krusha P · Dynasty",
        "canon_name": "Krusha P",
        "bio": "The Dynasty's demolition arm — crushes first, poses second. "
               "STAND-IN MODEL: Chris Bey (thirteen's WWE 2K26 mod, Bullet Club "
               "shooters gear) — no real model of Pusha T exists anywhere "
               "(Batch B, two fresh sweeps); per Mars's stand-in rule the "
               "closest indie wrestler carries the character until a real "
               "Pusha T model is found.",
        "faction": "Corporate Structure", "archetype": "powerhouse",
        "proc": {"attire": "LONG_TIGHTS", "hair": "BALD",
                 "body": {"musc": 0.92, "fat": 0.30},
                 "col": 0x2a1a0d, "accent": 0xd0a020, "skin": 0x6a4326},
    },
    "PRINCE": {
        "name": "Prince", "label": "Prince", "canon_name": "Prince",
        "bio": "The flashy half — royalty attitude, high-flying finish, all "
               "the glory. STAND-IN MODEL: Carmelo Hayes (dwebb199's WWE 2K24 "
               "MITB mod) — no real model of Lil Keed exists anywhere "
               "(Batch B, two fresh sweeps); per Mars's stand-in rule the "
               "closest indie wrestler carries the character until a real "
               "Lil Keed model is found.",
        "faction": "Agents of Chaos", "archetype": "highFlyer",
        "proc": {"attire": "TIGHTS", "hair": "FADE",
                 "body": {"musc": 0.54, "fat": 0.12},
                 "col": 0x1a0d2a, "accent": 0xffd700, "skin": 0x6a4326},
    },
    "CLUB_GOD": {
        "name": "Club God", "label": "Club God", "canon_name": "Club God",
        "bio": "Owns the night — struts to his own rhythm and turns every "
               "match into his party. STAND-IN MODEL: Keith Lee (Breezus's "
               "WWE 2K24 AEW mod) — no real model of BeatKing exists anywhere "
               "(Batch B, two fresh sweeps); per Mars's stand-in rule the "
               "closest indie wrestler carries the character until a real "
               "BeatKing model is found.",
        "faction": "Agents of Chaos", "archetype": "striker",
        "proc": {"attire": "LONG_TIGHTS", "hair": "FADE",
                 "body": {"musc": 0.60, "fat": 0.14},
                 "col": 0x14001a, "accent": 0xaa33ff, "skin": 0x7a4a2e},
    },
    "SLIME": {
        "name": "Slime", "label": "Slime", "canon_name": "Slime",
        "bio": "The grimy half of Slime & Prince — does the dirty work while "
               "his partner shines. STAND-IN MODEL: Trick Williams "
               "(Jebuscrisps's WWE 2K26 Royal Rumble '26 mod) — no verified "
               "real model of Young Thug exists anywhere (Batch B: Meshy.ai "
               "AI-rapper leads unverified, GTA SA skin unconfirmed); per "
               "Mars's stand-in rule the closest indie wrestler carries the "
               "character until a real Young Thug model is found.",
        "faction": "Agents of Chaos", "archetype": "brawler",
        "proc": {"attire": "CARGO_PANTS", "hair": "LONG",
                 "body": {"musc": 0.62, "fat": 0.20},
                 "col": 0x0d2a0d, "accent": 0x66ff33, "skin": 0x6a5a2e},
    },
}

ATTIRE_LABELS = {"default": "Default", "mitb": "MITB", "rr26": "Royal Rumble '26"}


def glb_metrics(path):
    """(height_m, joint_count) from a GLB file's JSON chunk."""
    with open(path, "rb") as f:
        header = f.read(12)
        magic, _ver, _total = struct.unpack("<III", header)
        assert magic == 0x46546C67, "%s is not a GLB" % path
        chunk_len, chunk_type = struct.unpack("<II", f.read(8))
        assert chunk_type == 0x4E4F534A, "%s has no JSON chunk" % path
        gltf = json.loads(f.read(chunk_len))
    mn = [1e9] * 3
    mx = [-1e9] * 3
    for mesh in gltf.get("meshes", []):
        for prim in mesh["primitives"]:
            acc_idx = prim["attributes"].get("POSITION")
            if acc_idx is None:
                continue
            acc = gltf["accessors"][acc_idx]
            for k in range(3):
                mn[k] = min(mn[k], acc["min"][k])
                mx[k] = max(mx[k], acc["max"][k])
    joints = 0
    for skin in gltf.get("skins", []):
        joints = max(joints, len(skin.get("joints", [])))
    return round(mx[1] - mn[1], 3), joints


def main():
    src = sys.argv[1] if len(sys.argv) > 1 else os.path.join(WORK, "repo", "model_sources.json")
    out = sys.argv[2] if len(sys.argv) > 2 else src
    roster = json.load(open(src))
    idx = json.load(open(os.path.join(WORK, "converted", "index.json")))
    have = {c["key"] for c in roster["characters"]}
    log = []
    for slug, (key, attire_key, game, era) in JOBS.items():
        if key in have:
            log.append("  SKIP %s: already in model_sources" % key)
            continue
        rec = idx["characters"][slug]["attires"][attire_key]
        glb_path = os.path.join(WORK, "converted-textured", os.path.basename(rec["glb"]))
        height, joints = glb_metrics(glb_path)
        assert joints > 0, "%s has no joints" % slug
        meta = META[key]
        char = {
            "archetype": meta["archetype"],
            "astrology": None,
            "attires": {"ring1": {"glb": rec["glb"],
                                  "label": ATTIRE_LABELS.get(attire_key, attire_key)}},
            "bio": meta["bio"],
            "canon_name": meta["canon_name"],
            "default_model": rec["glb"],
            "faction": meta["faction"],
            "key": key,
            "label": meta["label"],
            "legacy_default": None,
            "model_sources": [{
                "attire": ATTIRE_LABELS.get(attire_key, attire_key),
                "game": game,
                "glb": rec["glb"],
                "measured_height_m": height,
                "rig": "%d-joint %s" % (joints, era),
                "rigged": True,
                "scale": 1.0,
                "status": "rigged",
            }],
            "name": meta["name"],
            "numerology": None,
            "parts": [],
            "proc": meta["proc"],
            "status": "canon",
            "target_height_m": height,
            "target_height_source": "measured from the batch-b2 GLB itself (bind pose)",
        }
        roster["characters"].append(char)
        log.append("  + %s (new, %s, %.3f m, %d joints, default %s)"
                   % (key, game, height, joints, rec["glb"]))
    # No sort: the file is in wave-append order, not alphabetical.
    json.dump(roster, open(out, "w"), indent=2, ensure_ascii=False)
    print("\n".join(log))
    print("characters: %d -> %d" % (len(have), len(roster["characters"])))


if __name__ == "__main__":
    main()
