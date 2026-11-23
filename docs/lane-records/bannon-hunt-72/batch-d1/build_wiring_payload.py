#!/usr/bin/env python3
"""Build the 18 D1 model_sources entries + NEW_CANON keys (hunt-72 batch D1).

Schema follows the AUSTIN_THEORY single-source template (2K26, 175-joint).
target_height_m == measured height (scale 1.0) — the established pattern in
the current file ("measured from the <game> GLB itself (bind pose)").
canon_name == display name: these are book-original characters (481 canon
confirmed by Mars 2026-11-21). label == display name (TREVOR_LEE precedent
— no epithet invented). faction null (ZH precedent: unknown from any source
in hand). status canon.

Writes:
  wiring_root/src/data/model_sources.json  (18 entries appended)
  wiring_root/tools/models/gen_model_wiring.py  (18 keys in NEW_CANON)
  model_sources_new_entries.json  (the 18 entries, for the PR record)
"""
import json
import os

WORK = "/home/hatch/workspace/bannon-hunt-72/batch-d1"
ROOT = os.path.join(WORK, "wiring_root")

# key, name, archetype, measured height, rig, game, attire label, glb dir,
# bio (basis + flags; numerology not computed for any D1 character)
CHARS = [
    ("JOHN_FORD", "John Ford", "powerhouse", 1.977, "175-joint 2K26",
     "WWE 2K26 (JOEMASHUPS mod, reworked)", "Marine-era", "2k26",
     "John Ford \u2014 Mars's book character, the in-fiction real name of The "
     "Marine (JOHN_CENA). John Cena SNME model (JOEMASHUPS 2K26 mod) "
     "reworked: cap and towel removed, short-hat hair removed, grown-out "
     "crew cut kept, stubble painted on the head texture. Numerology not "
     "computed."),
    ("AKON_WARRIOR", "Akon Warrior", "powerhouse", 1.963, "276-joint 2K23",
     "WWE 2K23", "Umaga", "2k26",
     "Akon Warrior \u2014 Mars's book character (Umaga/Jamal archetype, Samoan "
     "power striker). Jamal as Umaga, WWE 2K23. Numerology not computed."),
    ("KENJI_SAITO", "Kenji Saito", "technician", 1.983,
     "175-joint 2K26 universal", "Virtual Pro Wrestling 2 (N64)", "VPW2",
     "vpw2",
     "Kenji Saito \u2014 Mars's book character (Kazuo Yamazaki archetype). Real "
     "VPW2 Yamazaki model, assembled from parts and rigged to the 175-joint "
     "2K26 universal rig by nearest-surface transfer. Inter-part gaps are in "
     "the source assembly. Numerology not computed."),
    ("HIKARU_ARASHI", "Hikaru Arashi", "highFlyer", 1.983,
     "175-joint 2K26 universal", "Virtual Pro Wrestling 2 (N64)", "VPW2",
     "vpw2",
     "Hikaru Arashi \u2014 Mars's book character (Shinjiro Otani archetype). "
     "Real VPW2 Otani model, assembled from parts and rigged to the "
     "175-joint 2K26 universal rig by nearest-surface transfer. Inter-part "
     "gaps are in the source assembly. Numerology not computed."),
    ("HEATH_BROKER", "Heath Broker", "technician", 1.983,
     "175-joint 2K26 universal", "Virtual Pro Wrestling 2 (N64)", "VPW2",
     "vpw2",
     "Heath Broker \u2014 Mars's book character (Johnny Smith archetype). Real "
     "VPW2 Johnny Smith model, assembled from parts and rigged to the "
     "175-joint 2K26 universal rig by nearest-surface transfer. Inter-part "
     "gaps are in the source assembly. Numerology not computed."),
    ("GHOST_OF_LAHORE", "Ghost of Lahore", "striker", 1.922, "55-joint KoC2",
     "King of Colosseum II (PS2)", "KoC2", "koc2",
     "Ghost of Lahore \u2014 Mars's book character (Hashif Khan archetype). "
     "Real King of Colosseum II Hashif Khan model, full-color textured build, 55-joint KoC2 rig. "
     "Numerology not computed."),
    ("GREAT_WHITE_NORTH", "Great White North", "powerhouse", 1.922,
     "55-joint KoC2", "King of Colosseum II (PS2)", "KoC2", "koc2",
     "Great White North \u2014 Mars's book character (Manabu Nakanishi "
     "archetype). Real King of Colosseum II Nakanishi model, full-color textured build, 55-joint KoC2 "
     "rig. Numerology not computed."),
    ("HARDCORE_HARRY", "Hardcore Harry", "powerhouse", 1.846, "55-joint KoC2",
     "King of Colosseum II (PS2)", "KoC2", "koc2",
     "Hardcore Harry \u2014 Mars's book character (Yoshihito Sasaki archetype). "
     "Real King of Colosseum II Sasaki model, 55-joint KoC2 rig. Numerology "
     "not computed."),
    ("FINANCE_DEMON", "Finance Demon", "striker", 1.976, "130-joint 2K23",
     "WWE 2K23", "Chono", "2k26",
     "Finance Demon \u2014 Mars's book character (Masahiro Chono archetype). "
     "Chono, WWE 2K23. Numerology not computed."),
    ("ASTRID", "Astrid", "striker", 1.932, "344-joint 2K26",
     "WWE 2K26", "Maryse", "2k26",
     "Astrid \u2014 Mars's book character (Maryse archetype). Maryse, WWE 2K26. "
     "Numerology not computed."),
    ("AUDITOR_PRIME", "Auditor Prime", "powerhouse", 2.005, "235-joint 2K23",
     "WWE 2K23", "Vince '98", "2k26",
     "Auditor Prime \u2014 Mars's book character (Vince McMahon '98 suit "
     "archetype). Vince '98, WWE 2K23; stray joint-0 vector weights stripped "
     "from M_Shoes. Numerology not computed."),
    ("AUDITOR_SECOND", "Auditor Second", "powerhouse", 2.018,
     "235-joint 2K23", "WWE 2K23 + WWE 2K26 (body blend)", "Blended Suit",
     "2k26",
     "Auditor Second \u2014 Mars's book character, matched set with Auditor "
     "Prime (Vince '98 suit + El Grande mask, Miz '26 body blend). "
     "Numerology not computed."),
    ("CELTIC_FURY", "Celtic Fury", "powerhouse", 1.979, "809-joint 2K19",
     "WWE 2K19 (JBOY pipeline)", "Kilt '20", "2k26",
     "Celtic Fury \u2014 Mars's book character (Drew McIntyre archetype, "
     "kilted Scottish brawler). Drew McIntyre Kilt '20, WWE 2K19 via the "
     "JBOY pipeline (body + hair + beard + arm accessory + kilt). NOTE: the "
     "hunt's 'Joe Hendry 2K26' source turned out to be Xia Brookside, not "
     "Hendry — Drew was the hunt's named alternate. Numerology not "
     "computed."),
    ("CHIP", "Chip", "striker", 1.964, "193-joint 2K26",
     "WWE 2K26", "Miz '26", "2k26",
     "Chip \u2014 Mars's book character (The Miz archetype). The Miz, WWE 2K26; "
     "stray joint-0 vector weights stripped from M_L_Kneepad. Numerology not "
     "computed."),
    ("DICE", "Dice", "striker", 2.032, "193-joint 2K26",
     "WWE 2K26", "Miz '26", "2k26",
     "Dice \u2014 Mars's book character (The Miz archetype). The Miz, WWE 2K26; "
     "stray joint-0 vector weights stripped from M_L_Kneepad. Numerology not "
     "computed."),
    ("GENERAL_VANCE", "General Vance", "powerhouse", 2.013, "296-joint 2K22",
     "WWE 2K22", "Rection", "2k26",
     "General Vance \u2014 Mars's book character (General Rection archetype). "
     "Rection, WWE 2K22. Numerology not computed."),
    ("LADY_RHIANNON", "Lady Rhiannon", "technician", 1.971, "337-joint 2K22",
     "WWE 2K22 (mod port)", "Paige", "2k26",
     "Lady Rhiannon \u2014 Mars's book character (Paige archetype). Paige port "
     "on Mia Yim, WWE 2K22; skin stored as BLENDINDICES/BLENDWEIGHTS vertex "
     "attributes in the source .mdl, injected post-conversion (the fixed "
     "converter reads only the trailing skin block). Numerology not "
     "computed."),
    ("LION_OF_PUNJAB", "Lion of Punjab", "powerhouse", 1.932, "433-joint 2K21",
     "WWE 2K21 (JBOY pipeline)", "Jinder '21", "2k26",
     "Lion of Punjab \u2014 Mars's book character (Jinder Mahal archetype). "
     "Jinder '21, WWE 2K21 via the JBOY pipeline. Numerology not computed."),
]

PROC = {"powerhouse": (0.9, 0.2), "striker": (0.8, 0.15),
        "technician": (0.75, 0.12), "highFlyer": (0.7, 0.1)}


def height_source(game):
    if "Virtual Pro Wrestling 2" in game:
        return "measured from the rigged VPW2 GLB itself (bind pose)"
    if "King of Colosseum II" in game:
        return "measured from the KoC2 GLB itself (bind pose)"
    if "reworked" in game:
        return "measured from the reworked 2K26 GLB itself (bind pose)"
    if "body blend" in game:
        return "measured from the blended GLB itself (bind pose)"
    if "JBOY" in game:
        return "measured from the JBOY GLB itself (bind pose)"
    if "mod port" in game:
        return "measured from the 2K22 GLB itself (bind pose)"
    return "measured from the %s GLB itself (bind pose)" % game.split()[1]


def entry(key, name, arch, height, rig, game, attire, gdir, bio):
    slug = key.lower()
    glb = "assets/models/%s/%s/%s_default.glb" % (gdir, slug, slug)
    musc, fat = PROC[arch]
    return {
        "archetype": arch,
        "astrology": None,
        "attires": {"ring1": {"glb": glb, "label": attire}},
        "bio": bio,
        "canon_name": name,
        "default_model": glb,
        "faction": None,
        "key": key,
        "label": name,
        "legacy_default": None,
        "model_sources": [{
            "attire": attire,
            "game": game,
            "glb": glb,
            "measured_height_m": height,
            "rig": rig,
            "rigged": True,
            "scale": 1.0,
            "status": "rigged",
        }],
        "name": name,
        "numerology": None,
        "parts": [],
        "proc": {
            "accent": 16099611,
            "attire": "TRUNKS",
            "body": {"fat": fat, "musc": musc},
            "col": 2236962,
            "hair": "SHORT",
            "skin": 9260820,
        },
        "status": "canon",
        "target_height_m": height,
        "target_height_source": height_source(game),
    }


def main():
    entries = [entry(*c) for c in CHARS]
    ms_path = os.path.join(ROOT, "src/data/model_sources.json")
    data = json.load(open(ms_path, encoding="utf-8"))
    have = {c["key"] for c in data["characters"]}
    for e in entries:
        assert e["key"] not in have, "key already present: %s" % e["key"]
    # measured heights must match the gate report
    gate = json.load(open(os.path.join(WORK, "verify-gate-d1-all.json")))
    import re
    for e in entries:
        g = gate[e["key"].lower() + "_default"]
        h = [c for c in g["checks"] if c[0] == "H-height"][0][2]
        m = float(re.search(r"height ([\d.]+) m", h).group(1))
        assert m == e["target_height_m"], \
            "%s: gate height %s != payload %s" % (e["key"], m,
                                                 e["target_height_m"])
    data["characters"].extend(entries)
    with open(ms_path, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
    print("model_sources.json: %d -> %d characters"
          % (len(have), len(data["characters"])))
    with open(os.path.join(WORK, "model_sources_new_entries.json"), "w",
              encoding="utf-8") as f:
        json.dump(entries, f, indent=1, ensure_ascii=False)

    gen_path = os.path.join(ROOT, "tools/models/gen_model_wiring.py")
    gen = open(gen_path, encoding="utf-8").read()
    # Anchor on the NEW_CANON list's closing bracket via ast (the tail key
    # changes every merge — a fixed anchor broke on #269's LOCOMOTIVE).
    import ast as _ast
    tree = _ast.parse(gen)
    nc = next(n for n in _ast.walk(tree)
              if isinstance(n, _ast.Assign)
              and getattr(n.targets[0], "id", None) == "NEW_CANON")
    lines = gen.split("\n")
    close_idx = nc.end_lineno - 1  # 0-based line holding the closing ']'
    assert lines[close_idx].rstrip().endswith("]") or "]  #" in lines[close_idx], \
        "NEW_CANON close line not found: %r" % lines[close_idx]
    assert "'JOHN_FORD'" not in gen, "D1 keys already in NEW_CANON?"
    close_line = lines[close_idx]
    # split at the FIRST ']' on the close line (the list terminator)
    head, sep, tail = close_line.partition("]")
    assert sep, "no ] on NEW_CANON close line"
    d1_keys = ("             'JOHN_FORD', 'AKON_WARRIOR', 'KENJI_SAITO',  # hunt-72 D1 (2026-11-22)\n"
               "             'HIKARU_ARASHI', 'HEATH_BROKER', 'GHOST_OF_LAHORE',\n"
               "             'GREAT_WHITE_NORTH', 'HARDCORE_HARRY', 'FINANCE_DEMON',\n"
               "             'ASTRID', 'AUDITOR_PRIME', 'AUDITOR_SECOND',\n"
               "             'CELTIC_FURY', 'CHIP', 'DICE', 'GENERAL_VANCE',\n"
               "             'LADY_RHIANNON', 'LION_OF_PUNJAB'")
    # head ends with the last key: e.g. "  'LOCOMOTIVE'" + tail comment.
    # -> "'LOCOMOTIVE',  # <original comment>" then the D1 lines + ']'.
    lines[close_idx] = head.rstrip() + "," + tail + "\n" + d1_keys + "]"
    gen = "\n".join(lines)
    open(gen_path, "w", encoding="utf-8").write(gen)
    print("gen_model_wiring.py: 18 keys added to NEW_CANON")


if __name__ == "__main__":
    main()
