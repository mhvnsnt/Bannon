#!/usr/bin/env python3
"""Build the D2 wiring payload: 5 model_sources.json entries + file manifest.

Reads the CURRENT model_sources.json (from the bannon-fresh sparse clone at
e67f1934 — STALE by merge time; the push lane MUST re-verify the 5 keys are
still absent and re-append against the then-current head) and writes:
  wiring/model_sources_new_entries.json — the 5 entries (append to
      data.characters, then re-serialize the whole file as the repo does)
  wiring/file_manifest.json — repo path <- staged file + size + sha256
  wiring/NEW_CANON_additions.txt — keys to append to NEW_CANON in
      tools/models/gen_model_wiring.py
  wiring/README.md — landing instructions for the push lane

Entry schema follows the AUSTIN_THEORY single-source template exactly.
'proc' blocks use the hunt doc's game values where exact; omitted where the
hunt doc gives no exact hex (several shipped entries omit 'proc' — verified
in-script).
"""
import hashlib, json, os

FRESH = "/home/hatch/workspace/bannon-hunt-72/batch-d2/bannon-fresh"
WORK = "/home/hatch/workspace/bannon-hunt-72/batch-d2"
SRC = os.path.join(FRESH, "src/data/model_sources.json")
OUT = os.path.join(WORK, "wiring")
os.makedirs(OUT, exist_ok=True)

data = json.load(open(SRC))
chars = data["characters"]
print(f"base: {len(chars)} chars, head e67f1934 (STALE — re-verify at land time)")
print(f"entries missing 'proc': {sum(1 for c in chars if 'proc' not in c)}")
print(f"entries missing 'legacy_default': {sum(1 for c in chars if 'legacy_default' not in c)}")
keys = {c["key"] for c in chars}

def sha256(p):
    return hashlib.sha256(open(p, "rb").read()).hexdigest()

# (key, name, canon_name, label, bio, faction, archetype, target_h, measured_h,
#  staged_glb, repo_glb, attire_label, proc_or_None)
SPECS = [
    ("RAJA_ASCENDANT", "Raja", "Raja", "The Ascendant",
     "Flamboyant artistry — could yet align with freedom. Hindu ascetic, skin painted blue like Krishna, levitates. 481 #297 Nakamura (Mars-confirmed 2026-11-21): KoC2 Nakamura GLB with a blue Krishna re-skin (skin pixels only; boots/tights/hair untouched). Nakamura is 2K22 STOCK (patch 1.12) — no 2K mod exists; the KoC2 GLB is the only in-hand source.",
     "Independent", "striker", 1.88, 1.922,
     "raja_ascendant_blue_krishna.glb", "assets/models/koc2/raja_ascendant_blue_krishna.glb",
     "Krishna Blue",
     {"accent": 0x33ccff, "attire": "TIGHTS", "body": {"fat": 0.16, "musc": 0.62}, "col": 0xcc6600, "hair": "FADE", "skin": 0x3a6ec8}),
    ("RYUJI_TATSU", "Ryuji Tatsu", "Ryuji Tatsu", "The Dragon",
     "The physical wall — endurance made flesh. Rugged veteran; Dragon Chop + Lariat from Hell. 481 #6 Tenryu (Mars-confirmed 2026-11-21): KoC2 Tenryu GLB, full color. Near-perfect style fit, no nationality gap. VPW2 Tenryu parts also in repo (unassembled); 2K-mod upgrade hunt queued (PWM/Smacktalks).",
     "JPCW", "powerhouse", 1.89, 1.922,
     "ryuji_tatsu_tenryu_fullcolor.glb", "assets/models/koc2/ryuji_tatsu_tenryu.glb",
     "KoC2 Tenryu",
     {"accent": 0xcc2222, "attire": "SINGLET", "body": {"fat": 0.42, "musc": 0.8}, "col": 0x228822, "hair": "SHORT", "skin": 0xc8987a}),
    ("SHAOLIN_SHADOW", "Shaolin Shadow", "Shaolin Shadow", "Technical Assassin",
     "Limb-targeting striker — counters versatility with precision. Chinese/JPCW asset; Iron Palm finisher. 481 #295 Nakajima (Mars-confirmed 2026-11-21): KoC2 Nakajima GLB, full color. FOLLOW-UP OWED: book Shadow is BALD with black/gold gear; this model has hair + white trunks — bald/black-gold re-skin is a texture/mesh follow-up, not blocking the wire.",
     "JPCW", "striker", 1.87, 1.846,
     "shaolin_shadow_nakajima_fullcolor.glb", "assets/models/koc2/shaolin_shadow_nakajima.glb",
     "KoC2 Nakajima",
     {"accent": 0xccaa00, "attire": "TIGHTS", "body": {"fat": 0.1, "musc": 0.62}, "col": 0x111111, "hair": "BALD", "skin": 0xc8987a}),
    ("SLICK_WILLY", "Slick Willy", "Slick Willy", "'Slick' Willy",
     "A silver-tongued ring general — every escape looks like luck until you realize he planned it three moves ago. Indie technical wrestler. 481 #299 Inoue (Mars-confirmed 2026-11-21): KoC2 Inoue GLB, full color. Style-only fit (smooth technician).",
     "Independent", "technician", 1.80, 1.884,
     "slick_willy_inoue_fullcolor.glb", "assets/models/koc2/slick_willy_inoue.glb",
     "KoC2 Inoue",
     {"accent": 0xcccccc, "attire": "LONG_TIGHTS", "body": {"fat": 0.18, "musc": 0.56}, "col": 0x223366, "hair": "FADE", "skin": 0xc8987a}),
    ("MASATO_IIDA", "Masato Iida", "Masato Iida", "The Silent Samurai",
     "Honorable enforcer — JPCW strong-style, honor code intact. The Bushido Code, Iron Grip, Rising Sun Driver. 481 #19 Maeda (Mars-confirmed 2026-11-21) via the #18 Hashimoto ALTERNATE: KoC2 Hashimoto GLB, full color (Maeda exists only as unassembled VPW2 parts in repo — assembly + rig owed, arcade side owns the VPW2 converter; Maeda becomes the MAIN if/when it lands).",
     "JPCW", "striker", 1.84, 1.922,
     "masato_iida_hashimoto_fullcolor.glb", "assets/models/koc2/masato_iida_hashimoto.glb",
     "KoC2 Hashimoto (alt)",
     {"accent": 0xcccccc, "attire": "TRUNKS", "body": {"fat": 0.2, "musc": 0.72}, "col": 0x442211, "hair": "SHORT", "skin": 0xc8987a}),
]

entries = []
manifest = []
for (key, name, canon, label, bio, faction, arch, th, mh,
     staged, repo_glb, attire_label, proc) in SPECS:
    assert key not in keys, f"{key} ALREADY in model_sources — re-check!"
    assert os.path.exists(os.path.join(WORK, "glb", staged)), staged
    size = os.path.getsize(os.path.join(WORK, "glb", staged))
    h = sha256(os.path.join(WORK, "glb", staged))
    scale = round(th / mh, 4)
    e = {
        "archetype": arch,
        "astrology": None,
        "attires": {"ring1": {"glb": repo_glb, "label": attire_label}},
        "bio": bio,
        "canon_name": canon,
        "default_model": repo_glb,
        "faction": faction,
        "key": key,
        "label": label,
        "legacy_default": None,
        "model_sources": [{
            "attire": attire_label,
            "game": "King of Colosseum II (KoC2)",
            "glb": repo_glb,
            "measured_height_m": mh,
            "rig": "55-joint KoC2",
            "rigged": True,
            "scale": scale,
            "status": "rigged",
        }],
        "name": name,
        "numerology": None,
        "parts": [],
        "status": "canon",
        "target_height_m": th,
        "target_height_source": f"real wrestler height ({name} basis); GLB measured {mh} m in bind pose",
    }
    if proc is not None:
        e["proc"] = proc
    entries.append(e)
    manifest.append({"key": key, "repo_path": repo_glb,
                     "staged_file": f"glb/{staged}", "bytes": size,
                     "sha256": h})

json.dump(entries, open(os.path.join(OUT, "model_sources_new_entries.json"), "w"), indent=1)
json.dump(manifest, open(os.path.join(OUT, "file_manifest.json"), "w"), indent=1)
open(os.path.join(OUT, "NEW_CANON_additions.txt"), "w").write(
    "# Append to NEW_CANON in tools/models/gen_model_wiring.py (after 'DAMIAN_PRIEST'):\n"
    + "".join(f"             '{k}',\n" for k in
              ["RAJA_ASCENDANT", "RYUJI_TATSU", "SHAOLIN_SHADOW", "SLICK_WILLY", "MASATO_IIDA"])
    + "# D2 KoC2 batch (2026-11-22): 5 canon chars, imported KoC2 defaults.\n")
print(f"wrote {len(entries)} entries + manifest ({sum(m['bytes'] for m in manifest)} total GLB bytes)")
for m in manifest:
    print(f"  {m['key']}: {m['repo_path']} ({m['bytes']} B, sha256 {m['sha256'][:16]}...)")
