#!/usr/bin/env python3
"""Verify normalized Section A + B bios against the pre-normalization snapshots.

Checks (all must pass; any failure is a BLOCKER, exit 1):
1. Every bio parses and carries every union key (top 26, numerology 9, astrology 3).
2. Triples (LP/Exp/SU/sun) identical to snapshot AND to L1.
3. Canon names unchanged (248).
4. Named flags preserved (A #54/#57, #81, #7/#11/#12/#13; B #136, #214, #160, #271).
5. Every pre-existing value deep-equal except the explicitly allowed changes.
6. Key sets + key order identical to Section C's.
"""
import json
import sys
from pathlib import Path

LANE = Path.home() / "workspace" / "bannon-verify-and-complete" / "lanes" / "bios-normalize"
SNAP = LANE / "snapshots"
OUT = LANE / "out"
BASE = Path.home() / "workspace" / "bannon-verify-and-complete" / "lanes"
L1 = json.loads((BASE / "bios-d4c" / "l1_computed_numbers.json").read_text())

TOP = ["canon_number", "canon_name", "canon_name_status", "canon_name_source",
       "canon_name_why", "section", "source_game", "source_identity",
       "source_name_jp", "source_name_romaji", "source_link", "vpw2_slot",
       "vpw2_stable", "size", "book_match", "book_match_note", "group",
       "character_type", "suggested_style", "real_counterpart", "bio",
       "numerology", "astrology", "sources", "caveats"]
NUM = ["life_path", "expression", "soul_urge", "soul_urge_display", "sun_sign",
       "status", "method", "working", "master_part_alternative"]

failures = []
notes = []


def check(cond, msg):
    if not cond:
        failures.append(msg)


def triple(d):
    n = d["numerology"]
    if n is None:
        return (None, None, None, None)
    sun = n.get("sun_sign")
    if sun is None and "sun_sign" not in n:
        # Pre-normalization Section B: sun lives in astrology, not numerology.
        a = d.get("astrology")
        sun = a["sun_sign"] if isinstance(a, dict) else None
    return (n["life_path"], n["expression"], n["soul_urge"], sun)


def verify_section(sec, n_expected):
    files = sorted((OUT / sec).glob("*.json"))
    check(len(files) == n_expected, f"{sec}: {len(files)} files, expected {n_expected}")
    for f in files:
        raw = f.read_bytes()
        check(raw.endswith(b"\n"), f"{sec}/{f.name}: no trailing newline")
        check(b"\\u" not in raw, f"{sec}/{f.name}: contains \\u escapes")
        new = json.loads(raw)
        old = json.loads((SNAP / sec / f.name).read_text())
        n = new["canon_number"]
        tag = f"{sec} #{n} {new.get('canon_name')}"
        # 1. union keys + order
        check(list(new.keys()) == TOP, f"{tag}: top-level keys/order != C schema: {list(new.keys())}")
        check(list(new["numerology"].keys()) == NUM, f"{tag}: numerology keys/order wrong")
        check(isinstance(new["astrology"], dict), f"{tag}: astrology not an object")
        check(list(new["astrology"].keys()) == ["sun_sign", "birth_time_known", "note"],
              f"{tag}: astrology keys/order wrong")
        check(new["numerology"]["status"] in ("computed", "partial", "pending"),
              f"{tag}: bad numerology status {new['numerology']['status']!r}")
        # 2. triple vs snapshot + L1
        check(triple(new) == triple(old),
              f"{tag}: TRIPLE CHANGED snapshot {triple(old)} -> {triple(new)}")
        l1 = L1[str(n)]
        check((new["numerology"]["life_path"], new["numerology"]["expression"],
               new["numerology"]["soul_urge"], new["numerology"]["sun_sign"]) ==
              (l1["lp"], l1["exp"], l1["su"], l1["sun"]),
              f"{tag}: triple != L1 {(l1['lp'], l1['exp'], l1['su'], l1['sun'])}")
        # astrology sun repeats numerology sun
        check(new["astrology"]["sun_sign"] == new["numerology"]["sun_sign"],
              f"{tag}: astrology sun != numerology sun")
        # 3. canon name
        check(new["canon_name"] == old["canon_name"], f"{tag}: canon name changed")
        # 5. preserved values (deep-equal except allowed changes)
        for k in old:
            if sec == "section-a" and k in ("numerology", "numerology_status"):
                continue
            if sec == "section-b" and k in ("numerology", "astrology", "source_link",
                                            "source_game"):
                continue
            check(new.get(k) == old[k], f"{tag}: preserved key {k!r} changed")
        if sec == "section-a" and old["numerology"] is not None:
            for k, v in old["numerology"].items():
                check(new["numerology"][k] == v, f"{tag}: numerology.{k} changed")
        if sec == "section-a" and old["numerology"] is None:
            check(new["numerology"]["method"] == old["numerology_status"],
                  f"{tag}: numerology_status text not preserved in method")
            check("numerology_status" not in new, f"{tag}: numerology_status key remains")
        if sec == "section-b":
            for k, v in old["numerology"].items():
                check(new["numerology"][k] == v, f"{tag}: numerology.{k} changed")
            for k, v in old["source_link"].items():
                check(new["source_link"][k] == v, f"{tag}: source_link.{k} changed")
            if old["astrology"] is not None:
                check(new["astrology"] == old["astrology"], f"{tag}: astrology changed")
    return len(files)


def flag_checks():
    def load(sec, num):
        fs = list((OUT / sec).glob(f"{num:03d}-*.json"))
        assert len(fs) == 1, (sec, num, fs)
        return json.loads(fs[0].read_text())

    # A flags
    a54, a57 = load("section-a", 54), load("section-a", 57)
    for d in (a54, a57):
        check("Muto" in json.dumps(d) or "Mutoh" in json.dumps(d),
              f"A #{d['canon_number']}: same-person Muto flag lost")
    check(triple(a54) == triple(a57), "A #54/#57 triples differ (same person)")
    a81 = load("section-a", 81)
    check(a81["canon_name"] == "Boris Volkov", "A #81 not Boris Volkov")
    check("Cassian Thorne" in json.dumps(a81), "A #81 lost Cassian Thorne collision note")
    a7, a11 = load("section-a", 7), load("section-a", 11)
    check(a7["canon_name_status"] == "APPROVED by Mars 2026-11-19", "A #7 APPROVED lost")
    check(a11["canon_name_status"] == "APPROVED by Mars 2026-11-19", "A #11 APPROVED lost")
    check(a7["source_game"] == "No Mercy", "A #7 source_game not No Mercy")
    a12, a13 = load("section-a", 12), load("section-a", 13)
    check(a12["canon_name_status"] == "Mars's morning pick, pending his ruling",
          "A #12 morning-pick marking lost")
    check(a13["canon_name_status"] == "Mars's morning pick, pending his ruling",
          "A #13 morning-pick marking lost")
    # A #9 rejected-match note
    a9 = load("section-a", 9)
    check("REJECTED" in a9["book_match_note"], "A #9 REJECTED book-match note lost")
    # B flags
    b136 = load("section-b", 136)
    check(b136["numerology"]["status"] == "partial", "B #136 not partial")
    check((b136["numerology"]["life_path"], b136["numerology"]["expression"],
           b136["numerology"]["soul_urge"]) == (4, None, None), "B #136 partial triple changed")
    check(b136["numerology"]["working"]["life_path"] is not None
          and b136["numerology"]["working"]["expression"] is None,
          "B #136 working shape wrong")
    b214 = load("section-b", 214)
    check(b214["canon_name"] == 'Nobody "The Man From Nowhere"',
          f"B #214 name changed: {b214['canon_name']!r}")
    check(b214["numerology"]["status"] == "pending", "B #214 not pending")
    b160 = load("section-b", 160)
    check(b160["canon_name"] == "Jotun", f"B #160 not Jotun: {b160['canon_name']!r}")
    # The "NOT Colossus" note lives in the D4B report/README, not the bio file
    # (verified: no 'Colossus' string in the snapshot bio either) — the flag
    # here is the name Jotun + the Gigantes/Jerry Tuite counterpart, unchanged.
    check(b160["real_counterpart"]["ring_name"] == "Gigantes / The Wall / Malice",
          "B #160 counterpart not Gigantes / The Wall / Malice")
    check(b160["real_counterpart"]["birth_name"] == "Jerry Tuite",
          "B #160 birth name not Jerry Tuite")
    b271 = load("section-b", 271)
    check("inferred" in b271["source_link"]["flags"], "B #271 INFERRED flag lost")
    check(b271["source_link"]["type"] == "inferred", "B #271 type not inferred")
    check(b271["source_link"]["status"] == "inferred", "B #271 L1 status not inferred")
    b273 = load("section-b", 273)
    check(b273["source_link"]["status"] == "inferred", "B #273 L1 status not inferred")
    # B source_link.status coverage
    n_status = 0
    for f in sorted((OUT / "section-b").glob("*.json")):
        d = json.loads(f.read_text())
        if d["source_link"]["status"] is not None:
            n_status += 1
    notes.append(f"B source_link.status filled from L1: {n_status}/137")
    # A why coverage + source_game split
    n_why = n_nm = 0
    for f in sorted((OUT / "section-a").glob("*.json")):
        d = json.loads(f.read_text())
        n_why += d["canon_name_why"] is not None
        n_nm += d["source_game"] == "No Mercy"
    notes.append(f"A canon_name_why filled: {n_why}/111; No Mercy: {n_nm}, VPW2: {111 - n_nm}")
    # B derived-key coverage
    n_work = n_mpa = n_disp = 0
    for f in sorted((OUT / "section-b").glob("*.json")):
        d = json.loads(f.read_text())
        n_work += d["numerology"]["working"] is not None
        n_mpa += d["numerology"]["master_part_alternative"] is not None
        n_disp += d["numerology"]["soul_urge_display"] is not None
    notes.append(f"B working derived: {n_work}/137; master_part_alternative: {n_mpa}; "
                 f"soul_urge_display: {n_disp}")
    # C key-set equality spot check (schema identity, not just key names)
    c = json.loads((SNAP / "section-c" / "308-knox-summit.json").read_text())
    a = load("section-a", 1)
    b = load("section-b", 142)
    check(list(a.keys()) == list(c.keys()), "A top-level key order != C")
    check(list(b.keys()) == list(c.keys()), "B top-level key order != C")
    check(list(a["numerology"].keys()) == list(c["numerology"].keys()),
          "A numerology keys != C")
    check(list(b["numerology"].keys()) == list(c["numerology"].keys()),
          "B numerology keys != C")


def main():
    na = verify_section("section-a", 111)
    nb = verify_section("section-b", 137)
    flag_checks()
    print(f"verified: {na} A bios + {nb} B bios = {na + nb}")
    for note in notes:
        print("  -", note)
    if failures:
        print(f"\nBLOCKER: {len(failures)} verification failures:")
        for f in failures[:50]:
            print("  FAIL:", f)
        sys.exit(1)
    print("ALL VERIFICATION CHECKS PASSED")


if __name__ == "__main__":
    main()
