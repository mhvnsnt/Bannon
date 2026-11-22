#!/usr/bin/env python3
"""Build the Batch C wiring data into the api_tree_new working copy
(model_sources.json + roster.json + NEW_CANON in gen_model_wiring.py),
then the generator (run separately) regenerates both HTMLs.

All per-character facts come from REPORT.md (book research) + the
measured GLBs + Mars's 2026-11-21 rulings (indie stand-in rule).
Heights are AABB-Y measured from the GLB accessors (bind pose);
target == measured, scale 1.0, per the 2K lane convention — EXCEPT
MDICKIE_LEGEND, whose WR3D model is authored in non-metre units
(665.79 units tall): target 1.80 m, scale target/measured.
"""
import json
import os
import re

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, "api_tree_new")

SRC = "measured from the hunt-72 Batch C GLB itself (bind pose)"

# key, name, canon_name, label, archetype, faction, bio,
# numerology, astrology, target, measured, rig, rigged, game,
# attire, ring1_label, glb, extra model_sources/attires
CHARS = [
    {
        "key": "MARQUIS",
        "name": "Marquis",
        "canon_name": "Marquis Whitacre",
        "label": "The Broken Architect",
        "archetype": "technician",
        "faction": "The Alliance",
        "bio": ("Marquis Whitacre (full name Marquis Deshaun Whitacre) — "
                "'The Broken Architect' (manifest: Marquis Whitacre | Bannon / "
                "Maime / Solaris Justice | The Alliance | LP 3, Exp 5, SU 2). "
                "'The Driven Artist… hates pretense.' Style Agile/Technical/"
                "High-Risk. No physical description exists in the books. "
                "Marquis's ideal version (Tripo3D from Mars's own likeness) "
                "is his call and pending; per Mars's 2026-11-21 indie "
                "stand-in ruling, the closest indie wrestler with a "
                "2K26/25/24 mod stands in meanwhile: Rhaziel's 2K25 Kushida "
                "port (from 2K22)."),
        "numerology": {"life_path": 3, "expression": 5, "soul_urge": 2},
        "astrology": {"sun": "Scorpio", "rising": "Leo", "mars": "Virgo"},
        "target": 1.975, "measured": 1.975,
        "rig": "266-joint 2K25", "rigged": True,
        "game": "WWE 2K25 (Rhaziel mod)",
        "attire": "Kushida (2K25 port)", "ring1_label": "Kushida 2K25",
        "glb": "assets/models/2k26/marquis/marquis_kushida_2k25.glb",
    },
    {
        "key": "KARMA",
        "name": "Karma",
        "canon_name": "Tyneshia Hall",
        "label": "The Anchor",
        "archetype": "powerhouse",
        "faction": "The Alliance",
        "bio": ("Tyneshia Hall — 'The Anchor / Structural Builder' (manifest: "
                "The Alliance | LP 4, Exp 7). Book 5: 'I am the Queen of "
                "Clubs. I am Karma. And I am joining the roster.' The quiet "
                "structural force — 'the only person who sees both Marquis "
                "AND Bannon AND Maime clearly and stays anyway.' No physical "
                "description exists in the books. Per Mars's 2026-11-21 "
                "ruling, Karma wears QUEEN_TYNESHIA's model in a DIFFERENT "
                "ATTIRE — the street attire (TYNESHIA_street_repaired.glb), "
                "not a new build. (Book 4's 'tall, gaunt' Karma is Saturn "
                "the Timekeeper, not her.)"),
        "numerology": {"life_path": 4, "expression": 7, "soul_urge": None},
        "astrology": None,
        "target": 1.729, "measured": 1.729,
        "rig": "58-joint Mixamo-style", "rigged": True,
        "game": "western-heart",
        "attire": "Street", "ring1_label": "Street",
        "glb": "assets/models/2k26/karma/karma_default.glb",
    },
    {
        "key": "SOLARIS_JUSTICE",
        "name": "Solaris Justice",
        "canon_name": "Solaris Justice",
        "label": "The Idealist",
        "archetype": "technician",
        "faction": "The Alliance",
        "bio": ("Marquis's pre-Bannon identity — 'the charismatic performer,' "
                "'The Idealist / The Technician / The Performer' (Book 1 "
                "Ch 1, 'The Fall of Solaris Justice'; 'officially dead' "
                "after the GSW expulsion; Ch 6 'The Disintegration: Solaris "
                "Justice → Bannon'). Same person as Bannon/Marquis. No "
                "physical description exists in the books; the gold/solar "
                "palette is the hunt's brief, not a book quote. Per Mars's "
                "2026-11-21 indie stand-in ruling, the closest indie "
                "wrestler with a 2K26/25/24 mod stands in: "
                "JackCrimsonCAWs' 2K23 Komander."),
        "numerology": {"life_path": 3, "expression": 5, "soul_urge": 2},
        "astrology": {"sun": "Scorpio", "rising": "Leo", "mars": "Virgo"},
        "target": 1.985, "measured": 1.985,
        "rig": "262-joint 2K23", "rigged": True,
        "game": "WWE 2K23 (JackCrimsonCAWs mod)",
        "attire": "Komander", "ring1_label": "Komander",
        "glb": "assets/models/2k26/solaris_justice/solaris_justice_komander_2k23.glb",
    },
    {
        "key": "RED_CLOUD",
        "name": "Red Cloud",
        "canon_name": "Chief Red Cloud",
        "label": "The Moral Core",
        "archetype": "technician",
        "faction": "The Alliance",
        "bio": ("Chief Red Cloud — 'Moral Core' (manifest: The Alliance | "
                "LP 9, Exp 6). Cast: 'Native American (Ally),' Grounding "
                "Technician/Submissions, finisher The Ancestor's Lock "
                "(Texas Cloverleaf). 481 #147 Nakota (Mars-confirmed "
                "2026-11-21). Per Mars's 2026-11-21 Tatanka-type ruling, "
                "Joe's 2K19 Tatanka stands in (ch22502 default, ch22504 alt "
                "with the upper-accessory chest piece); the KoC2 Eiji "
                "Nakota build remains the fallback (exact entry with the "
                "KoC2 lane: koc2-roster-romanized.json index 14, "
                "wrestlers.txt @ 324)."),
        "numerology": {"life_path": 9, "expression": 6, "soul_urge": None},
        "astrology": None,
        "target": 1.986, "measured": 1.986,
        "rig": "635-joint JBOY (2K19)", "rigged": True,
        "game": "WWE 2K19 (Joe mod)",
        "attire": "Tatanka", "ring1_label": "Tatanka",
        "glb": "assets/models/2k26/red_cloud/red_cloud_tatanka_2k19.glb",
        "extra_ms": [{
            "attire": "Tatanka (Alt)", "game": "WWE 2K19 (Joe mod)",
            "glb": "assets/models/2k26/red_cloud/red_cloud_tatanka_2k19_alt.glb",
            "measured_height_m": 1.986, "rig": "635-joint JBOY (2K19)",
            "rigged": True, "scale": 1.0, "status": "rigged",
        }],
        "extra_attires": {
            "ring2": {"glb": "assets/models/2k26/red_cloud/red_cloud_tatanka_2k19_alt.glb",
                      "label": "Tatanka (Alt)"},
        },
    },
    {
        "key": "MDICKIE_LEGEND",
        "name": "MDickie Legend",
        "canon_name": "MDickie Legend",
        "label": "MDickie Legend",
        "archetype": "brawler",
        "faction": "Unaligned",
        "bio": ("Game-only tribute — no book presence (not in the manifest, "
                "no hits in any book text). The MDickie low-poly retro "
                "combatant (classic shorts), wired from the MDickie source "
                "model itself (MDICKIE_tinted.glb, static — same precedent "
                "as MDICKIE). Best-guess look; Mars's call. The WR3D model "
                "is authored in non-metre units (665.79 units tall); the "
                "bind hook scales it to the 1.80 m target."),
        "numerology": None,
        "astrology": None,
        "target": 1.80, "measured": 665.794,
        "rig": None, "rigged": False,
        "game": "Wrestling Empire (MDickie)",
        "attire": "Classic", "ring1_label": "Classic",
        "glb": "assets/models/2k26/mdickie_legend/mdickie_legend_default.glb",
        "target_source": ("default 1.80 m — the WR3D model is authored in "
                          "non-metre units (665.79 units tall), scaled to "
                          "1.80 m by the bind hook"),
    },
    {
        "key": "CIERRA",
        "name": "Cierra",
        "canon_name": "Cierra",
        "label": "Cierra",
        "archetype": "powerhouse",
        "faction": "Unaligned",
        "bio": ("Game-only original — ZERO book presence anywhere (all 7 "
                "books + cast + manifest searched). No description exists; "
                "this build is best-guess, Mars's call. Per the indie "
                "stand-in rule, rahmanrefat16's 2K24 Kris Statlander '21 "
                "stands in."),
        "numerology": None,
        "astrology": None,
        "target": 1.956, "measured": 1.956,
        "rig": "538-joint 2K24", "rigged": True,
        "game": "WWE 2K24 (rahmanrefat16 mod)",
        "attire": "Kris Statlander '21", "ring1_label": "Statlander '21",
        "glb": "assets/models/2k26/cierra/cierra_statlander_2k24.glb",
    },
    {
        "key": "NEXUS_PRIME",
        "name": "Nexus Prime",
        "canon_name": "Nexus Prime",
        "label": "Nexus Prime",
        "archetype": "powerhouse",
        "faction": "Unaligned",
        "bio": ("Game-only original — ZERO book presence as a character "
                "('Nexus' appears only as the Nexus build system). No "
                "description exists; this build is best-guess, Mars's call. "
                "Per the indie stand-in rule, Crusp's 2K25 Nanao Misaki "
                "(Robot Alchemic Drive) stands in — a 3-mesh low-poly "
                "robot, complete as authored (Head/Legs/Shirt)."),
        "numerology": None,
        "astrology": None,
        "target": 2.006, "measured": 2.006,
        "rig": "209-joint 2K25", "rigged": True,
        "game": "WWE 2K25 (Crusp mod)",
        "attire": "Nanao Misaki", "ring1_label": "Nanao Misaki",
        "glb": "assets/models/2k26/nexus_prime/nexus_prime_nanao_2k25.glb",
    },
    {
        "key": "BRISK_CJ",
        "name": "Brisk CJ",
        "canon_name": "Brisk CJ",
        "label": "Brisk CJ",
        "archetype": "highFlyer",
        "faction": "Unaligned",
        "bio": ("Game-only original — ZERO book presence (the word 'brisk' "
                "never appears in any book text). No description exists; "
                "this build is best-guess, Mars's call. Per the indie "
                "stand-in rule, dwebb199's 2K22 Lio Rush WK17 stands in. "
                "(The mod names its base meshes generically (ObjectN); "
                "bounds + UV probing proved their identity and they were "
                "renamed to standard 2K names in the GLB.)"),
        "numerology": None,
        "astrology": None,
        "target": 2.017, "measured": 2.017,
        "rig": "232-joint 2K22", "rigged": True,
        "game": "WWE 2K22 (dwebb199 mod)",
        "attire": "Lio Rush WK17", "ring1_label": "Lio Rush WK17",
        "glb": "assets/models/2k26/brisk_cj/brisk_cj_lio_rush_2k22.glb",
    },
    {
        "key": "BLUE_P6",
        "name": "Blue P6",
        "canon_name": "Blue P6",
        "label": "Blue P6",
        "archetype": "powerhouse",
        "faction": "Unaligned",
        "bio": ("Game-only original — ZERO book presence ('P6' has zero "
                "hits anywhere). No description exists; this build is "
                "best-guess, Mars's call. Per the indie stand-in rule, "
                "Breezus' 2K24 Keith Lee AEW stands in."),
        "numerology": None,
        "astrology": None,
        "target": 1.939, "measured": 1.939,
        "rig": "128-joint 2K24", "rigged": True,
        "game": "WWE 2K24 (Breezus mod)",
        "attire": "Keith Lee AEW", "ring1_label": "Keith Lee AEW",
        "glb": "assets/models/2k26/blue_p6/blue_p6_keith_lee_2k24.glb",
    },
    {
        "key": "CASSIAN_THORNE",
        "name": "Cassian Thorne",
        "canon_name": "Cassian Thorne",
        "label": "The Golden Ratio",
        "archetype": "technician",
        "faction": "Agents of Temptation",
        "bio": ("'The Golden Ratio' — 'The System's Perfect Weapon/"
                "Temptation… flawless, solitary power' (cast: LP 1, SU 4, "
                "Sun in Leo). 'The Ultimate Lure/Temptation' (Book 3, "
                "Agents of Temptation); style Flawless/Regal/Technical; "
                "'smooth, calculated voice,' 'slight, cold smile.' Only "
                "attire note in all 7 books (Book 5): 'wearing a pristine, "
                "albeit dirty, white suit… inspecting a diamond necklace "
                "through a jeweler's loupe.' No physical description exists "
                "— the 'ideal proportions' brief comes from the title + "
                "'perfect physical conditioning' only. Per the indie "
                "stand-in rule, Joe's 2K22 Bryan Danielson stands in; the "
                "final look is Mars's call."),
        "numerology": {"life_path": 1, "expression": None, "soul_urge": 4},
        "astrology": {"sun": "Leo"},
        "target": 1.987, "measured": 1.987,
        "rig": "130-joint 2K22", "rigged": True,
        "game": "WWE 2K22 (Joe mod)",
        "attire": "Bryan Danielson", "ring1_label": "Bryan Danielson",
        "glb": "assets/models/2k26/cassian_thorne/cassian_thorne_danielson_2k22.glb",
    },
]


def ms_entry(c):
    scale = round(c["target"] / c["measured"], 4) if c["measured"] != c["target"] else 1.0
    return {
        "attire": c["attire"],
        "game": c["game"],
        "glb": c["glb"],
        "measured_height_m": c["measured"],
        "rig": c["rig"],
        "rigged": c["rigged"],
        "scale": scale,
        "status": "rigged" if c["rigged"] else "static-needs-rig",
    }


def model_sources_entry(c):
    ms = [ms_entry(c)] + c.get("extra_ms", [])
    attires = {"ring1": {"glb": c["glb"], "label": c["ring1_label"]}}
    attires.update(c.get("extra_attires", {}))
    # key order matches the existing entries (alphabetical, engine_canon last)
    return {
        "archetype": c["archetype"],
        "astrology": c["astrology"],
        "attires": attires,
        "bio": c["bio"],
        "canon_name": c["canon_name"],
        "default_model": c["glb"],
        "faction": c["faction"],
        "key": c["key"],
        "label": c["label"],
        "legacy_default": None,
        "model_sources": ms,
        "name": c["name"],
        "numerology": c["numerology"],
        "parts": [],
        "status": "canon",
        "target_height_m": c["target"],
        "target_height_source": c.get("target_source", SRC),
        "engine_canon": None,
    }


def main():
    ms_path = os.path.join(ROOT, "src/data/model_sources.json")
    data = json.load(open(ms_path, encoding="utf-8"))
    have = {c["key"] for c in data["characters"]}
    for c in CHARS:
        assert c["key"] not in have, f"{c['key']} already in model_sources.json"
    # TEXT SURGERY, not a re-dump: the file is raw UTF-8 except 3 Ronye
    # lines that use \u2014 escapes, so any full re-dump rewrites
    # unrelated lines (ensure_ascii=True escapes 100 lines; False
    # un-escapes 3). Splice the 10 new entries in before the closing
    # bracket of the characters array, leaving every other byte alone.
    orig_text = open(ms_path, encoding="utf-8").read()
    tail = '  ],\n  "version": 1\n}'
    assert orig_text.endswith(tail), "unexpected file tail"
    rendered = []
    for c in CHARS:
        dumped = json.dumps(model_sources_entry(c), indent=2,
                            ensure_ascii=False)
        rendered.append("\n".join("    " + line for line in dumped.split("\n")))
    insertion = ",\n" + ",\n".join(rendered) + "\n"
    new_text = orig_text[:orig_text.rfind(tail)] + insertion + tail
    check = json.loads(new_text)
    assert len(check["characters"]) == len(have) + 10
    assert check["characters"][:len(have)] == data["characters"]
    open(ms_path, "w", encoding="utf-8").write(new_text)
    print(f"model_sources.json: {len(have)} -> {len(check['characters'])} characters (spliced)")

    r_path = os.path.join(ROOT, "src/data/roster.json")
    roster = json.load(open(r_path, encoding="utf-8"))
    by_id = {e["id"]: e for e in roster}
    for c in CHARS:
        rid = c["key"].lower()
        e = by_id.get(rid)
        assert e is not None, f"roster entry missing: {rid}"
        assert "default_model" not in e, f"{rid} already has a default_model"
        ms = [ms_entry(c)] + c.get("extra_ms", [])
        attires = {"ring1": {"glb": c["glb"], "label": c["ring1_label"]}}
        attires.update(c.get("extra_attires", {}))
        e["target_height_m"] = c["target"]
        e["default_model"] = c["glb"]
        e["model_sources"] = ms
        e["model_attires"] = attires
        print(f"roster: {rid} wired (target {c['target']} m)")
    json.dump(roster, open(r_path, "w", encoding="utf-8"),
              indent=2, ensure_ascii=False)
    print(f"roster.json: {len(roster)} entries, 10 wired")

    gen_path = os.path.join(ROOT, "tools/models/gen_model_wiring.py")
    text = open(gen_path, encoding="utf-8").read()
    # Anchor on the END of the NEW_CANON list, not a hardcoded lane line:
    # each merged wave appends after the previous tail, so the tail moves.
    start = text.index("NEW_CANON = [")
    close = text.index("]", start)
    line_start = text.rfind("\n", 0, close) + 1
    line_end = text.index("\n", close)
    tail_line = text[line_start:line_end]
    assert tail_line.rstrip().endswith("]") or "]  #" in tail_line, (
        f"unexpected NEW_CANON tail: {tail_line!r}")
    assert "MARQUIS" not in text[start:close], "NEW_CANON already has MARQUIS"
    # tail_line looks like "             'BRET_HART', 'GOLDBERG']  # wave 3f ..."
    # -> turn the closing ] into ",\n" + our 10 keys + "]  # hunt-72 batch C"
    indent = tail_line[:len(tail_line) - len(tail_line.lstrip())]
    head, _sep, comment = tail_line.partition("]")
    new_tail = (head.rstrip() + ",\n"
                + indent + "'MARQUIS', 'KARMA', 'SOLARIS_JUSTICE', 'RED_CLOUD',\n"
                + indent + "'MDICKIE_LEGEND', 'CIERRA', 'NEXUS_PRIME',\n"
                + indent + "'BRISK_CJ', 'BLUE_P6', 'CASSIAN_THORNE']  # hunt-72 batch C (2026-11-21)")
    text = text[:line_start] + new_tail + text[line_end:]
    open(gen_path, "w", encoding="utf-8").write(text)
    print("gen_model_wiring.py: 10 keys appended to NEW_CANON")
    print("DONE — now run: python3 tools/models/gen_model_wiring.py <root>")


if __name__ == "__main__":
    main()
