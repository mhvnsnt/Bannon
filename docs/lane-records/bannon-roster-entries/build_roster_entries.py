#!/usr/bin/env python3
"""Roster-entry lane build script (2026-11-22).

Builds 5 files from the current-head snapshots in this workdir:
  1. src/data/roster.json                  +20 entries (19 book chars + Ronye)
  2. src/data/model_sources.json           +TRAP_SHINOBI character object
  3. src/modules/canon_model_alias.js      +8 rows, THE_AERIALIST fix, header
  4. BANNON_v150.html (dist)               alias brick sync + TRAP_SHINOBI x4
  5. BANNON_v150.src.html                  TRAP_SHINOBI x4 (no alias brick)

All edits are string splices: everything else stays byte-identical.
All new text is ASCII-only (avoids the blob's mixed \\uXXXX/literal escaping).
"""
import json
import re
import sys

WD = "/home/hatch/workspace/bannon-roster-entries/"

ARCH_STATS = {
    "powerhouse": (12000, 86, 126),
    "brawler": (11000, 94, 114),
    "technician": (10400, 102, 102),
    "highFlyer": (8600, 124, 86),
    "freeAgent": (10000, 100, 105),
}

# id, name, key, archetype, height_m, canon_name, bio (all sourced from
# model_sources.json bios / book-count records — no invented facts).
ENTRIES = [
    ("sam_kennedy", "Sam Kennedy", "SAM_KENNEDY", "brawler", 1.969,
     "Sam Kennedy", "The Stuntman of The Administration."),
    ("the_animal", "The Animal", "THE_ANIMAL", "powerhouse", 2.014,
     "The Animal", "Bartender at the Doomsday Saloon, guardian of the Medallion of War."),
    ("the_exam", "The Exam", "THE_EXAM", "powerhouse", 1.957,
     "The Exam", "One of The Shooters."),
    ("big_lg", "Big LG", "BIG_LG", "powerhouse", 1.937,
     "Big LG", "The Shooters' big man."),
    ("gunner", "Gunner", "GUNNER", "brawler", 1.943,
     "Gunner", "The Machine Gun of The Shooters."),
    ("the_phenom", "The Phenom", "THE_PHENOM", "highFlyer", 1.96,
     "The Phenom", "The Phenomenal One, a Shooter."),
    ("razor", "Razor", "RAZOR", "technician", 1.965,
     "Razor", "A blade of The Coven."),
    ("gorgon", "Gorgon", "GORGON", "powerhouse", 1.963,
     "Gorgon", "The Blob. Pure mass."),
    ("jack_slade", "Jack Slade", "JACK_SLADE", "brawler", 2.003,
     "Jack Slade", "The Warden, unaligned, and nobody's prisoner."),
    ("the_algorithm", "The Algorithm", "THE_ALGORITHM", "highFlyer", 1.979,
     "The Algorithm", "The Algorithm of the Mainland."),
    ("the_aerialist", "The Aerialist", "THE_AERIALIST", "highFlyer", 1.981,
     "The Aerialist", "Untouchable. He uses the ladder like a trampoline."),
    ("the_hitman", "The Hitman", "THE_HITMAN", "technician", 1.971,
     "The Hitman", "Guardian of the Medallion of Technique in the Hart Dungeon."),
    ("bill_dozer", "Bill Dozer", "BILL_DOZER", "powerhouse", 1.928,
     "Bill Dozer", "Rumble entrant 29, breathing dragon fire. The Spear."),
    ("secretary_of_defense", "The Secretary of Defense", "SECRETARY_OF_DEFENSE",
     "powerhouse", 1.995, "The Secretary of Defense",
     "The Tycoon, big cowboy hat, massive lariat arm."),
    ("maroon", "Maroon", "MAROON", "powerhouse", 1.957,
     "Maroon", "A brickhouse of a man with a do-rag, sunglasses, and a stare that could melt steel."),
    ("big_dawg_titus", "Big Dawg Titus", "BIG_DAWG_TITUS", "powerhouse", 1.954,
     '"Big Dawg" Titus', "The Biggest Dad. Finishers: The Dog Pound Driver and The Alpha Strike."),
    ("papa_bones", "Papa Bones", "PAPA_BONES", "brawler", 1.976,
     "Papa Bones", "The Voodoo King, guardian of a medallion."),
    ("jack_crippler", "Jack Crippler", "JACK_CRIPPLER", "technician", 1.992,
     "Jack Crippler", "The Ghost, Rumble entrant 10. Crossface for everyone."),
    ("trap_shinobi", "Trap Shinobi", "TRAP_SHINOBI", "highFlyer", 1.94,
     "Trap Shinobi", "Jaleel Friday, the ninja they call Trap Shinobi."),
    ("ronye", "Ronye", "RONYE", "freeAgent", 1.838,
     "Ronye", "The Visionary, The Cultist. He knows the Spells to bind Vain."),
]

STATS_SOURCE = ("engine _ARCH_STATS archetype table (hp=maxHp*100, speed=speedMultiplier*100, "
                "strength=powerMultiplier*100); poise 85 neutral placeholder; "
                "physicsScale=target_height_m/1.88; payback None, dna {key}_V1 placeholder - "
                "roster-entries lane, 2026-11-22; tune before treating as final")

TRAP_GLB = "assets/characters/trap_shinobi/trap_shinobi.glb"

TRAP_MS = {
    "archetype": "highFlyer",
    "astrology": None,
    "attires": {"ring1": {"glb": TRAP_GLB, "label": "Default"}},
    "bio": ("Trap Shinobi - Jaleel Friday (Book 4). The Tekken 8 T3 Yoshimitsu ninja "
            "(Carlos Suzara / fertexhid mod, tekkenmods.com/mod/4808) - body + katana, "
            "two skins, fully textured; the ninja is the default form. Converted 2026-11-21 "
            "with the Tekken 8 pipeline (PR #219)."),
    "canon_name": "Trap Shinobi",
    "default_model": TRAP_GLB,
    "engine_canon": True,
    "faction": "Unaligned",
    "key": "TRAP_SHINOBI",
    "label": "The Ninja",
    "legacy_default": None,
    "model_sources": [{
        "attire": "Default",
        "game": "Tekken 8 (fertexhid mod)",
        "glb": TRAP_GLB,
        "measured_height_m": 1.94,
        "rig": "326-joint Tekken 8",
        "rigged": True,
        "scale": 1.0,
        "status": "rigged",
    }],
    "name": "Yoshimitsu",
    "numerology": None,
    "parts": [],
    "proc": {"accent": 16099611, "attire": "TRUNKS",
             "body": {"fat": 0.1, "musc": 0.7},
             "col": 2236962, "hair": "SHORT", "skin": 9260820},
    "status": "canon",
    "target_height_m": 1.94,
    "target_height_source": "README height, assets/characters/trap_shinobi/README.md (PR #219)",
}

NEW_ALIAS_ROWS = [
    ("SAM_KENNEDY", "SHANE_MCMAHON"),
    ("THE_ANIMAL", "ROAD_WARRIOR_ANIMAL"),
    ("BIG_LG", "LUKE_GALLOWS"),
    ("SECRETARY_OF_DEFENSE", "BRADSHAW"),
    ("MAROON", "FAROOQ"),
    ("JACK_CRIPPLER", "CHRIS_BENOIT"),
    ("THE_HITMAN", "BRET_HART"),
    ("BILL_DOZER", "GOLDBERG"),
]


def fail(msg):
    print("FAIL:", msg, file=sys.stderr)
    sys.exit(1)


def must_once(text, needle, what):
    n = text.count(needle)
    if n != 1:
        fail(f"{what}: anchor {needle!r} occurs {n}x, expected 1")


def roster_entry(e):
    rid, name, key, arch, height, canon, bio = e
    hp, speed, strength = ARCH_STATS[arch]
    obj = {
        "id": rid,
        "name": name,
        "dna": f"{key}_V1",
        "role": "Wrestler",
        "poise": 85,
        "hp": hp,
        "speed": speed,
        "strength": strength,
        "physicsScale": round(height / 1.88, 2),
        "payback": "None",
        "manager": "None",
        "bio": bio,
        "attires": [{"id": "default", "name": "Default",
                     "color": "#e8e8ee", "accent": "#1a1a1a"}],
        "stats_source": STATS_SOURCE.format(key=key),
        "status": "canon",
        "canon_name": canon,
        "numerology": None,
        "astrology": None,
        "target_height_m": height,
    }
    return obj


def build_roster():
    raw = open(WD + "current_roster.json", encoding="utf-8").read()
    old = json.loads(raw)
    assert len(old) == 59, f"expected 59 roster entries, got {len(old)}"
    old_ids = {e["id"] for e in old}
    for e in ENTRIES:
        if e[0] in old_ids:
            fail(f"roster id {e[0]} already exists")
    texts = []
    for e in ENTRIES:
        dumped = json.dumps(roster_entry(e), indent=2, ensure_ascii=False)
        # roster entries sit at indent 2
        texts.append("\n".join("  " + line for line in dumped.split("\n")))
    assert raw.endswith("\n]") and not raw.endswith("\n]\n"), "roster tail shape changed"
    new = raw[:-2] + ",\n" + ",\n".join(texts) + "\n]"
    parsed = json.loads(new)
    assert len(parsed) == 79, f"expected 79 entries, got {len(parsed)}"
    assert parsed[:59] == old, "existing 59 entries changed!"
    assert [e["id"] for e in parsed[59:]] == [e[0] for e in ENTRIES]
    open(WD + "new_roster.json", "w", encoding="utf-8").write(new)
    print("roster.json: 59 -> 79 entries OK")


def build_model_sources():
    raw = open(WD + "current_model_sources.json", encoding="utf-8").read()
    old = json.loads(raw)
    assert len(old["characters"]) == 218, f"expected 218 chars, got {len(old['characters'])}"
    assert "TRAP_SHINOBI" not in raw
    # find LION_OF_PUNJAB entry start: the '    {' before its key line
    ki = raw.find('"key": "LION_OF_PUNJAB"')
    assert ki > 0
    start = raw.rfind("    {\n", 0, ki)
    assert start >= 0
    dec = json.JSONDecoder()
    # raw_decode does NOT skip leading whitespace — idx must be the brace
    obj, end = dec.raw_decode(raw, raw.index("{", start))
    assert obj["key"] == "LION_OF_PUNJAB", obj.get("key")
    assert raw[end:end + 3] == ",\n ", f"expected ',\\n ' after LION entry, got {raw[end:end+10]!r}"
    dumped = json.dumps(TRAP_MS, indent=2, sort_keys=True, ensure_ascii=False)
    text = "\n".join("    " + line for line in dumped.split("\n"))
    new = raw[:end] + ",\n" + text + raw[end:]
    parsed = json.loads(new)
    assert len(parsed["characters"]) == 219
    idx = [c["key"] for c in parsed["characters"]].index("TRAP_SHINOBI")
    assert parsed["characters"][:idx] == old["characters"][:idx], "chars before TRAP changed!"
    assert parsed["characters"][idx + 1:] == old["characters"][idx:], "chars after TRAP changed!"
    assert parsed["characters"][idx - 1]["key"] == "LION_OF_PUNJAB", "TRAP not after LION"
    assert parsed["characters"][idx] == TRAP_MS
    open(WD + "new_model_sources.json", "w", encoding="utf-8").write(new)
    print(f"model_sources.json: 218 -> 219 characters OK (TRAP_SHINOBI at index {idx})")


def build_alias_module():
    mod = open(WD + "current_canon_model_alias.js", encoding="utf-8").read()
    assert mod.count("THE_MATADOR: 'PENTAGON_JR'") == 1
    assert "THE_MARINE" not in mod, "module still has THE_MARINE"
    # 1. row count
    must_once(mod, "a 26-row alias", "row count")
    mod = mod.replace("a 26-row alias", "a 34-row alias")
    # 2. LIVE / FORWARD paragraph
    old_live = """ *   14 aliases are LIVE today (the canon key has a roster entry on
 *   muse/web-upgrade): VATO, DRAKE_VANE, THE_SAINT, FINN_MAC, JUDAS_MESSIAH,
 *   BIG_CASH, AARON_REINER, TOXIN, THE_BOULDER, RONALD_SLUMP_JR,
 *   MOKK_GNARLY, SOMBRA_NEGRA, THE_MATADOR, JOHN_FORD.
 *   12 are FORWARD: the canon key has no roster entry yet (GOLIATH, RAZOR,
 *   THE_BASTARD, THE_EXAM, PAPA_BONES, THE_AERIALIST, THE_PHENOM,
 *   GUNNER, JACK_SLADE, BIG_DAWG_TITUS, THE_ALGORITHM, DONNY_JR). They fire
 *   the moment a roster entry lands — the dedup guard below keeps the model
 *   entry visible until then, so nothing disappears early."""
    new_live = """ *   31 aliases are LIVE today (the canon key has a roster entry on
 *   muse/web-upgrade): VATO, DRAKE_VANE, THE_SAINT, FINN_MAC, JUDAS_MESSIAH,
 *   BIG_CASH, AARON_REINER, TOXIN, THE_BOULDER, RONALD_SLUMP_JR,
 *   MOKK_GNARLY, SOMBRA_NEGRA, THE_MATADOR, JOHN_FORD, RAZOR, THE_EXAM,
 *   PAPA_BONES, THE_AERIALIST, THE_PHENOM, GUNNER, JACK_SLADE,
 *   BIG_DAWG_TITUS, THE_ALGORITHM, SAM_KENNEDY, THE_ANIMAL, BIG_LG,
 *   SECRETARY_OF_DEFENSE, MAROON, JACK_CRIPPLER, THE_HITMAN, BILL_DOZER.
 *   3 are FORWARD: the canon key has no roster entry yet (GOLIATH,
 *   THE_BASTARD, DONNY_JR). They fire the moment a roster entry lands — the
 *   dedup guard below keeps the model entry visible until then, so nothing
 *   disappears early."""
    must_once(mod, old_live, "LIVE/FORWARD paragraph")
    mod = mod.replace(old_live, new_live)
    # 3. THE ALGORITHM NOTE (post-split)
    old_algo = """ * THE ALGORITHM NOTE: two models map here (LOGAN_PAUL + AUSTIN_THEORY).
 * Book 6 lists Logan Paul first ("The Algorithm (Logan Paul / Austin Theory
 * Archetype)") and the character's voice is the streamer ("What's up, chat?!
 * ... like and subscribe!"), so LOGAN_PAUL is the primary; AUSTIN_THEORY
 * stays as its own pickable model entry."""
    new_algo = """ * THE ALGORITHM NOTE: LOGAN_PAUL is the primary (Book 6 lists Logan Paul
 * first, and the character's voice is the streamer). AUSTIN_THEORY is his
 * own character now (Mars's 2026-11-21 split ruling), not a second half of
 * the Algorithm — he stays as his own pickable model entry.
 * THE AERIALIST NOTE: THE_AERIALIST -> OSPREAY per Mars's 2026-11-21 split
 * ruling (Ospreay IS the Aerialist; the Ricochet mapping was pre-split).
 * RICOCHET is his own character now, canon name TBD — his moveset stays
 * under his own key and is NOT attached to the Aerialist."""
    must_once(mod, old_algo, "ALGORITHM note")
    mod = mod.replace(old_algo, new_algo)
    # 4. THE_AERIALIST fix
    must_once(mod, "THE_AERIALIST: 'RICOCHET'", "AERIALIST row")
    mod = mod.replace("THE_AERIALIST: 'RICOCHET'", "THE_AERIALIST: 'OSPREAY'")
    # 5. append 8 rows after THE_MATADOR (last row, no trailing comma)
    anchor = "    THE_MATADOR: 'PENTAGON_JR'\n  };"
    must_once(mod, anchor, "table tail")
    rows = ",\n".join(f"    {k}: '{v}'" for k, v in NEW_ALIAS_ROWS)
    mod = mod.replace(anchor, "    THE_MATADOR: 'PENTAGON_JR',\n" + rows + "\n  };")
    # validate: 34 rows
    table = re.search(r"var CANON_MODEL_ALIAS = \{([^}]*)\};", mod, re.S).group(1)
    n = len(re.findall(r"^\s+[A-Z0-9_]+: '", table, re.M))
    assert n == 34, f"expected 34 alias rows, got {n}"
    assert "RICOCHET" not in table, "RICOCHET still in table"
    open(WD + "new_canon_model_alias.js", "w", encoding="utf-8").write(mod)
    print("canon_model_alias.js: 26 -> 34 rows OK (THE_AERIALIST -> OSPREAY)")
    return mod


def splice_trap_engine(text, fname):
    """Insert TRAP_SHINOBI in the 4 model spots, right after RONYE. Returns new text."""
    assert text.count("TRAP_SHINOBI") == 0, f"{fname}: TRAP_SHINOBI already present"
    assert text.count("charKey:'RONYE'") == 1, f"{fname}: RONYE library anchor"
    # 1. MODEL_LIBRARY — after RONYE's entry
    lib_anchor = "charKey:'RONYE' },"
    must_once(text, lib_anchor, f"{fname} MODEL_LIBRARY")
    lib_entry = ("   { name:'YOSHIMITSU · Default', url:'" + TRAP_GLB +
                 "', charKey:'TRAP_SHINOBI' },")
    text = text.replace(lib_anchor, lib_anchor + lib_entry, 1)
    # 2. CHAR_MODEL_DEFAULTS — after RONYE's row
    def_anchor = "RONYE:{url:'assets/characters/ronye/ronye.glb',name:'KANYE WEST · Default — Champion hoodie'},"
    must_once(text, def_anchor, f"{fname} CHAR_MODEL_DEFAULTS")
    def_row = ("TRAP_SHINOBI:{url:'" + TRAP_GLB +
               "',name:'YOSHIMITSU · Default'},")
    text = text.replace(def_anchor, def_anchor + "   " + def_row, 1)
    # 3. BANNON_MODEL_SOURCES blob — after LION_OF_PUNJAB's object
    bi = text.find("BANNON_MODEL_SOURCES =")
    assert bi > 0, f"{fname}: blob not found"
    ki = text.find('"key":"LION_OF_PUNJAB"', bi)
    assert ki > 0, f"{fname}: LION_OF_PUNJAB not in blob"
    start = text.rfind('{"archetype":', bi, ki)
    assert start > 0
    dec = json.JSONDecoder()
    obj, end = dec.raw_decode(text, start)
    assert obj["key"] == "LION_OF_PUNJAB", obj.get("key")
    assert text[end] == ",", f"{fname}: expected ',' after LION blob object, got {text[end:end+10]!r}"
    mini = json.dumps(TRAP_MS, separators=(",", ":"), sort_keys=True, ensure_ascii=False)
    text = text[:end] + "," + mini + text[end:]
    # 4. CHAR_TARGET_HEIGHT — after RONYE
    h_anchor = '"RONYE":1.838,'
    must_once(text, h_anchor, f"{fname} CHAR_TARGET_HEIGHT")
    text = text.replace(h_anchor, h_anchor + '"TRAP_SHINOBI":1.94,', 1)
    # validate
    assert text.count("TRAP_SHINOBI") == 4, f"{fname}: TRAP count {text.count('TRAP_SHINOBI')}"
    assert text.count("RONYE") == 4, f"{fname}: RONYE count changed"
    # blob still parses and has 219 characters
    bi = text.find("BANNON_MODEL_SOURCES =")
    bj = text.find("};", bi)
    js = text[bi:bj + 2].split("=", 1)[1].strip()
    blob = json.loads(js[:-1])
    assert len(blob["characters"]) == 219, f"{fname}: blob chars {len(blob['characters'])}"
    keys = [c["key"] for c in blob["characters"]]
    assert keys.index("TRAP_SHINOBI") == keys.index("LION_OF_PUNJAB") + 1
    assert blob["characters"][keys.index("TRAP_SHINOBI")] == TRAP_MS
    return text


def build_engines(new_mod):
    for src, out in [("current_BANNON_v150.html", "new_BANNON_v150.html"),
                     ("current_BANNON_v150.src.html", "new_BANNON_v150.src.html")]:
        text = open(WD + src, encoding="utf-8", errors="replace").read()
        if src.endswith(".html") and "src" not in src:
            # dist only: sync the inlined alias brick to the updated module
            start = text.find("/* ===== BANNON_CANON_MODEL_ALIAS")
            assert start > 0, "dist alias brick not found"
            tail_marker = ("  if(document.readyState === 'loading'){\n"
                           "    document.addEventListener('DOMContentLoaded', applyHeightAlias);\n"
                           "  }else{\n"
                           "    applyHeightAlias();\n"
                           "  }\n})();")
            ti = text.find(tail_marker, start)
            assert ti > 0, "dist alias brick tail not found"
            tail_end = ti + len(tail_marker)
            old_brick = text[start:tail_end]
            assert "a 23-row alias" in old_brick, "dist brick is not the stale 23-row version"
            replacement = new_mod.rstrip("\n")
            assert replacement.endswith("})();")
            text = text[:start] + replacement + text[tail_end:]
            # validate: table in dist matches module table
            dtab = re.search(r"var CANON_MODEL_ALIAS = \{([^}]*)\};", text, re.S).group(1)
            mtab = re.search(r"var CANON_MODEL_ALIAS = \{([^}]*)\};", new_mod, re.S).group(1)
            assert dtab == mtab, "dist alias table != module table after sync"
            print(f"{src}: alias brick synced (23-row stale -> 34-row)")
        else:
            assert "CANON_MODEL_ALIAS" not in text, ".src.html unexpectedly has the alias brick"
        text = splice_trap_engine(text, src)
        open(WD + out, "w", encoding="utf-8").write(text)
        print(f"{src}: TRAP_SHINOBI spliced in 4 spots OK")


def main():
    build_roster()
    build_model_sources()
    new_mod = build_alias_module()
    build_engines(new_mod)
    print("ALL BUILDS OK")


if __name__ == "__main__":
    main()
