#!/usr/bin/env python3
"""Build the hunt-72 batch-u5 model_sources.json entries + NEW_CANON patch.

Pattern: GRAVE (canon key == model key) — each book character gets a
model_sources entry under its OWN canon key (status canon, canon_name
the book name), so gen_model_wiring.py emits CHAR_MODEL_DEFAULTS +
library + alt rows directly under the canon key. No alias rows needed
(the alias file is for model-key entries claimed by a DIFFERENT canon
key; here they are the same key).

GLB paths: 2k26 for the .mcd four; 2k19 for the Hawk JBOY pair (wave-3i
precedent: YOBJ GLBs live under assets/models/2k19/<char>/).

Proc blocks mirror the engine _addChar rows verbatim (label/col/accent/
skin/faction/archetype/attire/hair/body from BANNON_v150.src.html).
Heights are measured from the GLBs themselves (bind pose Y extent).
"""
import json
import os
import re

WORK = os.path.dirname(os.path.abspath(__file__))
MS_PATH = os.path.join(WORK, "wiring", "src", "data", "model_sources.json")
GEN_PATH = os.path.join(WORK, "wiring", "tools", "models",
                        "gen_model_wiring.py")

NEW_KEYS = ["THE_VANDAL", "THE_CUBIST", "KID_GLIDE", "IRON_TUSK",
            "AIR_JORDAN"]


def entry(key, name, label, canon_name, faction, archetype, bio,
          attires, default_model, sources, target_height_m,
          height_source, proc):
    return {
        "archetype": archetype,
        "astrology": None,
        "attires": attires,
        "bio": bio,
        "canon_name": canon_name,
        "default_model": default_model,
        "faction": faction,
        "key": key,
        "label": label,
        "legacy_default": None,
        "model_sources": sources,
        "name": name,
        "numerology": None,
        "parts": [],
        "proc": proc,
        "status": "canon",
        "target_height_m": target_height_m,
        "target_height_source": height_source,
    }


def src(attire, game, glb, height, rig):
    return {"attire": attire, "game": game, "glb": glb,
            "measured_height_m": height, "rig": rig, "rigged": True,
            "scale": 1.0, "status": "rigged"}


ENTRIES = [
    entry(
        "THE_VANDAL", "Hollywood Hogan", "The Vandal · NWC Boss",
        "The Vandal", "Independent Variables", "powerhouse",
        "The Vandal \u2014 Mars's book character (NWC leader, Book 3: "
        "\u201ca man built like a truck with a chaotic, charismatic "
        "snarl\u201d; Book 6 Hollywood Hogan 1998 echo, street-slang "
        "register). Based on Hollywood Hogan, Halloween Havoc '98 "
        "(pudabrown 2K26 mod, slot 958, PWM free). SOURCE DEFECT FIXED: "
        "the mod's base .mcd mislabels its 12,755-vert BODY mesh as "
        "M_Head (two M_Head records, same string index) \u2014 the "
        "converter's last-wins override kept the body as the head and "
        "dropped the real head; convert_hogan.py renames the body-sized "
        "record to M_Body in memory before build_glb (canonical "
        "converter untouched). Gate 8/8 PASS; posed renders look-checked.",
        {"ring1": {"glb": "assets/models/2k26/the_vandal/"
                          "the_vandal_hollywood_hogan_98.glb",
                   "label": "Hollywood Hogan '98"}},
        "assets/models/2k26/the_vandal/the_vandal_hollywood_hogan_98.glb",
        [src("Hollywood Hogan '98", "WWE 2K26 (pudabrown mod)",
             "assets/models/2k26/the_vandal/"
             "the_vandal_hollywood_hogan_98.glb",
             1.962, "233-joint 2K26")],
        1.962, "measured from the pudabrown 2K26 GLB itself (bind pose)",
        {"accent": 0xe0e0e0, "attire": "TRUNKS",
         "body": {"fat": 0.3, "musc": 0.82}, "col": 0x0a0a0a,
         "hair": "BALD", "skin": 0xe0b088}),
    entry(
        "THE_CUBIST", "Vader", "The Cubist",
        "The Cubist", "Agents of Chaos", "technician",
        "The Cubist \u2014 Mars's book character (Book 4/5: \u201ca new, "
        "blocky monster made of sewn-together jobbers\u201d; \u201ca "
        "wrestler wearing boxy, concrete armor\u201d; The Minotaur's "
        "Masterpiece 2.0). No person basis \u2014 attached to Vader "
        "RAW '12 (Breezus 2K26 mod, slot 337, PWM free): the blocky "
        "mastodon build is the book's monster. NOTE: the engine's "
        "_addChar archetype is technician (lean proc body); the book "
        "says monster, and the book wins for the visual. Gate 8/8 PASS; "
        "posed renders look-checked.",
        {"ring1": {"glb": "assets/models/2k26/the_cubist/"
                          "the_cubist_vader_raw_12.glb",
                   "label": "Vader RAW '12"}},
        "assets/models/2k26/the_cubist/the_cubist_vader_raw_12.glb",
        [src("Vader RAW '12", "WWE 2K26 (Breezus mod)",
             "assets/models/2k26/the_cubist/the_cubist_vader_raw_12.glb",
             1.940, "175-joint 2K26")],
        1.940, "measured from the Breezus 2K26 GLB itself (bind pose)",
        {"accent": 0xe0e000, "attire": "LONG_TIGHTS",
         "body": {"fat": 0.14, "musc": 0.56}, "col": 0x1a1a2a,
         "hair": "SHORT", "skin": 0xc08a54}),
    entry(
        "KID_GLIDE", "Adrian Neville", "Kid Glide",
        "Kid Glide", "Free Agent", "highFlyer",
        "Kid Glide \u2014 Mars's book character (Book 4 only: a young "
        "wrestler ordered to run to a crate through mines as a human "
        "shield; he dies. No physical description, no real-person "
        "basis). Attached to Adrian Neville NXT (JOEMASHUPS 2K26 mod, "
        "slot 957, PWM free) \u2014 \u201cThe Man That Gravity "
        "Forgot,\u201d indie background (Dragon Gate/PWG); the "
        "weightless flyer fits \u201cGlide.\u201d Gate 8/8 PASS; posed "
        "renders look-checked.",
        {"ring1": {"glb": "assets/models/2k26/kid_glide/"
                          "kid_glide_neville_nxt.glb",
                   "label": "Neville NXT"}},
        "assets/models/2k26/kid_glide/kid_glide_neville_nxt.glb",
        [src("Neville NXT", "WWE 2K26 (JOEMASHUPS mod)",
             "assets/models/2k26/kid_glide/kid_glide_neville_nxt.glb",
             1.993, "287-joint 2K26")],
        1.993, "measured from the JOEMASHUPS 2K26 GLB itself (bind pose)",
        {"accent": 0x33ccff, "attire": "SINGLET",
         "body": {"fat": 0.1, "musc": 0.5}, "col": 0x0d2a3a,
         "hair": "SHORT", "skin": 0xd9a066}),
    entry(
        "IRON_TUSK", "Road Warrior Hawk", "Iron Tusk",
        "Iron Tusk", "Agents of Chaos", "powerhouse",
        "Iron Tusk \u2014 Mars's book character (Book 4: \u201ca massive, "
        "steroid-heavy brute named 'Iron Tusk.' He was a throwback to "
        "the 80s\u2014muscles on muscles, wearing spiked, "
        "black-and-silver shoulder pads (Legion of Doom style) and "
        "heavy combat boots\u201d). Explicit LoD/Hawk echo \u2014 "
        "attached to Road Warrior Hawk NWA (Maze/matt2282p 2K19 .pac "
        "mods, ch78102 ring + ch78104 entrance, MediaFire). Entrance "
        "attire carries the spiked shoulder pads (u_acce). CONFLICT "
        "NOTE: mapping_481 #140 links \u201cIron Tusk\u201d to Iron "
        "Blaster/Ike Cannon (r1 book-match, NOT Mars-confirmed); the "
        "book's own description points at Hawk, so Hawk is the attach "
        "and Iron Blaster stays a separate canon character. The "
        "entrance .pac first downloaded truncated (17,170,432 of "
        "17,381,376 B) and was resumed to the full Content-Length. "
        "JBOY gate 7/7 PASS on both attires; posed renders look-checked.",
        {"ring1": {"glb": "assets/models/2k19/iron_tusk/"
                          "iron_tusk_hawk_nwa.glb",
                   "label": "Hawk NWA"},
         "entrance1": {"glb": "assets/models/2k19/iron_tusk/"
                              "iron_tusk_hawk_nwa_entrance.glb",
                       "label": "Hawk NWA Entrance"}},
        "assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa.glb",
        [src("Hawk NWA", "WWE 2K19 (Maze/matt2282p mod)",
             "assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa.glb",
             1.938, "433-joint JBOY"),
         src("Hawk NWA Entrance", "WWE 2K19 (Maze/matt2282p mod)",
             "assets/models/2k19/iron_tusk/"
             "iron_tusk_hawk_nwa_entrance.glb",
             1.938, "433-joint JBOY")],
        1.938, "measured from the Maze 2K19 GLB itself (bind pose)",
        {"accent": 0xb0b0b8, "attire": "LONG_TIGHTS",
         "body": {"fat": 0.36, "musc": 0.96}, "col": 0x2a2418,
         "hair": "BALD", "skin": 0x8a6a4a}),
    entry(
        "AIR_JORDAN", "El Grande Americano",
        "\u201cAir\u201d Jordan \u00b7 Shackle III",
        "\u201cAir\u201d Jordan", "Independent Variables", "highFlyer",
        "Air Jordan \u2014 Mars's book character, CONFIRMED Shackle III "
        "(Book 4 Ch. 69 \u201cThe Conditioning\u201d: climbs a boulder, "
        "screams \u201cFOR THE MARTYR!\u201d, Flying Headbutt; brain "
        "swollen, fear erased, giggles; chainmail hood / shackle mask; "
        "scrambles up walls like a spider). The name is a pun, NOT "
        "Michael Jordan the person. HUNT EXHAUSTED: no free masked "
        "indie high-flyer mod exists anywhere (Bandido 2K26 Patreon-"
        "paywalled; Bandido 2K19 FKR thread deleted; G1 pack "
        "passworded; Fenix/Puma King/Dralistico/Komander/Vikingo not "
        "found; Dragon Lee/Vikingo 2K26 stock .mcd not located). "
        "DONOR-BLEND FALLBACK (PR #268 pattern): El Grande Americano "
        "mod (JOEMASHUPS 2K26, slot 1393 \u2014 the only masked "
        "luchador on disk with a separate M_Mask mesh + mask texture). "
        "The frame blend was ATTEMPTED and REFUSED by blend_bodies.py's "
        "topology check (male 2K26 M_Body meshes do not share vertex "
        "order: Neville mean 309mm, Balor 960mm vs the 100mm bar), so "
        "distinctness comes from a dark-steel palette transform of the "
        "mask/outfit/jacket/pads/shoes textures (recolor_air_jordan.py) "
        "\u2014 the red/white/blue eagle Americana becomes dark "
        "gunmetal; skin/head/eyes untouched, no geometry invented. "
        "Gate 8/8 PASS; posed renders look-checked.",
        {"ring1": {"glb": "assets/models/2k26/air_jordan/"
                          "air_jordan_americano_dark.glb",
                   "label": "Dark Steel"}},
        "assets/models/2k26/air_jordan/air_jordan_americano_dark.glb",
        [src("Dark Steel", "WWE 2K26 (JOEMASHUPS mod, recolored)",
             "assets/models/2k26/air_jordan/"
             "air_jordan_americano_dark.glb",
             1.992, "175-joint 2K26")],
        1.992, "measured from the JOEMASHUPS 2K26 GLB itself (bind pose)",
        {"accent": 0xcc0033, "attire": "TRUNKS",
         "body": {"fat": 0.1, "musc": 0.58}, "col": 0x1a1a2a,
         "hair": "FADE", "skin": 0x6a4326}),
]


def main():
    data = json.load(open(MS_PATH, encoding="utf-8"))
    have = {c["key"] for c in data["characters"]}
    for e in ENTRIES:
        assert e["key"] not in have, f"{e['key']} already present!"
        data["characters"].append(e)
    json.dump(data, open(MS_PATH, "w", encoding="utf-8"),
              indent=2, ensure_ascii=False)
    print(f"model_sources.json: {len(have)} -> "
          f"{len(data['characters'])} characters")

    # NEW_CANON patch in the generator (canon-status entries need an
    # explicit list entry to get a CHAR_MODEL_DEFAULTS row).
    gen = open(GEN_PATH, encoding="utf-8").read()
    anchor = ("'BRET_HART', 'GOLDBERG']  # wave 3f (2026-11-21)")
    assert anchor in gen, "NEW_CANON anchor not found"
    assert "THE_VANDAL" not in gen, "already patched?"
    repl = ("'BRET_HART', 'GOLDBERG',  # wave 3f (2026-11-21)\n"
            "             'THE_VANDAL', 'THE_CUBIST', 'KID_GLIDE',\n"
            "             'IRON_TUSK', 'AIR_JORDAN']  # hunt-72 unblocked-5 "
            "(2026-11-21)")
    gen = gen.replace(anchor, repl)
    open(GEN_PATH, "w", encoding="utf-8").write(gen)
    print("gen_model_wiring.py: NEW_CANON += 5 keys")

    # Fix the index iron_tusk GLB paths (2k26 -> 2k19, wave-3i precedent).
    idx_path = os.path.join(WORK, "converted", "index.json")
    idx = json.load(open(idx_path))
    for _k, att in idx["characters"]["iron_tusk"]["attires"].items():
        att["glb"] = att["glb"].replace("assets/models/2k26/",
                                        "assets/models/2k19/")
    json.dump(idx, open(idx_path, "w"), indent=1)
    print("index.json: iron_tusk GLB paths -> 2k19")


if __name__ == "__main__":
    main()
