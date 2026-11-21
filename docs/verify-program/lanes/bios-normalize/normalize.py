#!/usr/bin/env python3
"""Bio-schema normalization lane: bring Section A + B bios into the common union
schema (Section C's schema, coordinator spec), preserving all data.

Inputs: snapshots/section-a|b/*.json (pre-normalization, fetched via GitHub API),
  L1 landed numbers (lanes/bios-d4c/l1_computed_numbers.json),
  v2 name suggestions (lanes/canon-a/SUGGESTIONS_001-132_v2.md),
  validated D3 engine (lanes/bookchar-numbers/bannon_numbers.py).
Outputs: out/section-a/*.json, out/section-b/*.json (+ updated READMEs).
No repo clone, no network in this script.
"""
import json
import re
import sys
from pathlib import Path

LANE = Path.home() / "workspace" / "bannon-verify-and-complete" / "lanes" / "bios-normalize"
SNAP = LANE / "snapshots"
OUT = LANE / "out"
BASE = Path.home() / "workspace" / "bannon-verify-and-complete" / "lanes"

sys.path.insert(0, str(BASE / "bookchar-numbers"))
import bannon_numbers as D3  # noqa: E402  (validated D3 engine, local workspace copy)

L1 = json.loads((BASE / "bios-d4c" / "l1_computed_numbers.json").read_text())

TOP_ORDER = ["canon_number", "canon_name", "canon_name_status", "canon_name_source",
             "canon_name_why", "section", "source_game", "source_identity",
             "source_name_jp", "source_name_romaji", "source_link", "vpw2_slot",
             "vpw2_stable", "size", "book_match", "book_match_note", "group",
             "character_type", "suggested_style", "real_counterpart", "bio",
             "numerology", "astrology", "sources", "caveats"]
NUM_ORDER = ["life_path", "expression", "soul_urge", "soul_urge_display",
             "sun_sign", "status", "method", "working", "master_part_alternative"]
ASTRO_NOTE = "Sun sign from birth date only — birth time unknown, no Moon/Rising"
ASTRO_PENDING_NOTE_C = "No sun sign — no birth date (NO-SOURCE). Pending Mars's assignment."
BOOK_NOTE_C = "No book match — keeps the v2 suggested canon name as fallback."
NAME_SOURCE = "CANON_NAMES_SUGGESTIONS.md (v2)"

REPORT = {"a": {}, "b": {}, "fallbacks": [], "notes": []}


def order(d, keys):
    return {k: d[k] for k in keys if k in d}


def reduce_chain(n):
    """Full digit-sum reduction chain, e.g. 38 -> [38, 11, 2]."""
    chain = [n]
    while n > 9:
        n = sum(int(c) for c in str(n))
        chain.append(n)
    return chain


def reduce_plain(n):
    while n > 9:
        n = sum(int(c) for c in str(n))
    return n


def su_display(su_raw, su):
    """C convention: 'M/F' if the SU reduction passes through/is a master, else str(su)."""
    for v in reduce_chain(su_raw):
        if v in (11, 22, 33):
            return f"{v}/{su}"
    return str(su)


def lp_working(birth_date, stored_lp):
    y, m, d = (int(x) for x in birth_date.split("-"))
    rm, rd, ry = reduce_plain(m), reduce_plain(d), reduce_plain(y)
    s = rm + rd + ry
    lp = D3.reduce_num(s, keep_master_final=True)
    assert lp == stored_lp, f"LP working {lp} != stored {stored_lp} ({birth_date})"
    return f"{m}->{rm} + {d}->{rd} + {y}->{ry} = {s} -> {lp}"


def exp_working(exp_parts, stored_exp):
    segs = [f"{p.upper()} {raw}->{red}" for p, raw, red in exp_parts]
    s = sum(red for _, _, red in exp_parts)
    exp = D3.reduce_num(s, keep_master_final=True)
    assert exp == stored_exp, f"Exp working {exp} != stored {stored_exp}"
    return f"{', '.join(segs)} = {s} -> {exp}"


def su_working(su_raw, su):
    return f"vowels sum {su_raw} -> {su_display(su_raw, su)}"


def master_part_alt(exp_parts, birth_name, stored_exp, l1_alt):
    """Build master_part_alternative from exp_parts (C/A shape), or None."""
    chains = []
    for part, raw, _red in exp_parts:
        chain = reduce_chain(raw)
        if any(v in (11, 22, 33) for v in chain):
            chains.append(f"'{part}' {raw} -> {'->'.join(str(v) for v in chain)}")
    if not chains:
        assert l1_alt is None, f"L1 alt {l1_alt} but no master parts in {exp_parts}"
        return None
    alt, _parts = D3.expression(birth_name, keep_part_masters=True)
    assert alt == l1_alt, f"alt {alt} != L1 alt {l1_alt} for {birth_name}"
    return {"part_chain": "; ".join(chains),
            "standard_exp": stored_exp,
            "exp_if_mars_keeps_part_master": alt}


# ---------------------------------------------------------------- Section A
def parse_suggestions_v2():
    """{canon_number: (suggested_name, why)} from SUGGESTIONS_001-132_v2.md."""
    text = (BASE / "canon-a" / "SUGGESTIONS_001-132_v2.md").read_text()
    out = {}
    blocks = re.split(r"^### (\d+)\. .*$", text, flags=re.MULTILINE)
    # blocks: [preamble, num, body, num, body, ...]
    for i in range(1, len(blocks), 2):
        n = int(blocks[i])
        body = blocks[i + 1]
        # #11 has an APPROVED canon-name line above the (superseded) suggestion.
        m = re.search(r"^- \*\*Canon name \(APPROVED[^:]*\):\*\* (.+)$",
                      body, re.MULTILINE)
        if m:
            name = m.group(1).strip()
        else:
            name = re.search(r"^- \*\*Suggested canon name:\*\* (.+)$",
                             body, re.MULTILINE).group(1).strip()
        why = re.search(r"^- \*\*Why:\*\* (.+)$", body, re.MULTILINE).group(1).strip()
        out[n] = (name, why)
    return out


def normalize_a(d, why_map):
    n = d["canon_number"]
    out = {}
    out["canon_number"] = d["canon_number"]
    out["canon_name"] = d["canon_name"]
    out["canon_name_status"] = d["canon_name_status"]
    out["canon_name_source"] = NAME_SOURCE
    sug, why = why_map.get(n, (None, None))
    if sug is not None and sug == d["canon_name"]:
        out["canon_name_why"] = why
    else:
        out["canon_name_why"] = None
        REPORT["fallbacks"].append(
            f"A #{n} {d['canon_name']}: canon_name_why null "
            f"(v2 file suggests {sug!r}, bio name differs or entry missing)")
    out["section"] = d["section"]
    # source_game: #2/#7 are No Mercy (v2 Why lines say so verbatim; bios say
    # "no VPW2 model"); every other A bio has a VPW2 slot/stable/prose tie.
    if n in (2, 7):
        assert "No Mercy" in (why_map.get(n, ("", ""))[1] or ""), f"A #{n} not No Mercy per v2"
        out["source_game"] = "No Mercy"
    else:
        blob = json.dumps(d)
        assert (d["vpw2_slot"] is not None or d["vpw2_stable"] is not None
                or "VPW2" in blob or d["size"] is not None), f"A #{n} has no VPW2 tie"
        out["source_game"] = "VPW2"
    out["source_identity"] = d["source_identity"]
    out["source_name_jp"] = None
    out["source_name_romaji"] = None
    out["source_link"] = None  # no link-type data in A bios; see report
    out["vpw2_slot"] = d["vpw2_slot"]
    out["vpw2_stable"] = d["vpw2_stable"]
    out["size"] = d["size"]
    out["book_match"] = d["book_match"]
    out["book_match_note"] = d["book_match_note"]
    out["group"] = d["group"]
    out["character_type"] = ("game-only Numbered / On-Engine"
                             if d["group"] == "Numbered / On-Engine" else
                             "game-only, numbers pending (Off-Engine until Mars assigns numbers)")
    out["suggested_style"] = None  # no style labels in A bios
    out["real_counterpart"] = d["real_counterpart"]
    out["bio"] = d["bio"]
    if d["numerology"] is None:
        # Pending Originals: numerology_status text preserved verbatim as method.
        out["numerology"] = order({
            "life_path": None, "expression": None, "soul_urge": None,
            "soul_urge_display": None, "sun_sign": None, "status": "pending",
            "method": d["numerology_status"], "working": None,
            "master_part_alternative": None}, NUM_ORDER)
        out["astrology"] = {"sun_sign": None, "birth_time_known": False,
                            "note": "No sun sign — no birth date (blank CAW template, "
                                    "no real counterpart). Pending Mars's assignment."}
    else:
        num = dict(d["numerology"])
        num["status"] = "computed"
        out["numerology"] = order(num, NUM_ORDER)
        out["astrology"] = {"sun_sign": num["sun_sign"], "birth_time_known": False,
                            "note": ASTRO_NOTE}
    out["sources"] = d["sources"]
    out["caveats"] = d["caveats"]
    return order(out, TOP_ORDER)


# ---------------------------------------------------------------- Section B
def normalize_b(d):
    n = d["canon_number"]
    l1 = L1[str(n)]
    out = {}
    out["canon_number"] = d["canon_number"]
    out["canon_name"] = d["canon_name"]
    out["canon_name_status"] = d["canon_name_status"]
    out["canon_name_source"] = d["canon_name_source"]
    out["canon_name_why"] = d["canon_name_why"]
    out["section"] = "B"
    out["source_game"] = "KoC2"  # was "King of Colosseum II (KoC2)"; spec value
    out["source_identity"] = f"{d['source_name_jp']} (KoC2)"
    out["source_name_jp"] = d["source_name_jp"]
    out["source_name_romaji"] = d["source_name_romaji"]
    # source_link: add L1 landed status (C convention); type mapping verified 0 mismatches.
    sl = dict(d["source_link"])
    expected = "verified" if sl["type"] == "direct" else sl["type"]
    if l1["status"] == expected:
        sl["status"] = l1["status"]
    else:
        sl["status"] = None
        REPORT["fallbacks"].append(
            f"B #{n} {d['canon_name']}: source_link.status null "
            f"(type {sl['type']!r} vs L1 status {l1['status']!r})")
    out["source_link"] = {"type": sl["type"], "status": sl["status"],
                          "d2_status": sl["d2_status"], "flags": sl["flags"]}
    out["vpw2_slot"] = None
    out["vpw2_stable"] = None
    out["size"] = None
    out["book_match"] = None
    out["book_match_note"] = BOOK_NOTE_C
    status = d["numerology"]["status"]
    out["group"] = ("Unnumbered / numbers-pending" if status == "pending"
                    else "Numbered / On-Engine")
    out["character_type"] = d["character_type"]
    out["suggested_style"] = d["suggested_style"]
    out["real_counterpart"] = d["real_counterpart"]
    out["bio"] = d["bio"]

    num = dict(d["numerology"])
    rc = d["real_counterpart"]
    if status == "pending":
        num.update({"soul_urge_display": None, "sun_sign": None,
                    "working": None, "master_part_alternative": None})
        out["numerology"] = order(num, NUM_ORDER)
        out["astrology"] = {"sun_sign": None, "birth_time_known": False,
                            "note": ASTRO_PENDING_NOTE_C}
    else:
        # Derived keys, all verified against stored triple + L1; any failure
        # falls back to nulls for the DERIVED keys only (stored triple untouched).
        try:
            sun = d["astrology"]["sun_sign"]
            assert sun == l1["sun"], f"sun {sun} != L1 {l1['sun']}"
            assert (num["life_path"], num["expression"], num["soul_urge"]) == \
                   (l1["lp"], l1["exp"], l1["su"]), "stored triple != L1"
            lp_w = lp_working(rc["birth_date"], num["life_path"])
            if status == "partial":
                assert num["expression"] is None and num["soul_urge"] is None
                assert l1["su_disp"] is None and l1["alt_exp_keep_master"] is None
                num.update({"soul_urge_display": None, "sun_sign": sun,
                            "working": {"life_path": lp_w, "expression": None,
                                        "soul_urge": None},
                            "master_part_alternative": None})
            else:
                # D3 cross-check from the bio's own birth name + birth date.
                m, dd, y = (int(x) for x in rc["birth_date"].split("-"))
                r = D3.compute(rc["birth_name"], m, dd, y)
                assert (r["LP"], r["Exp"], r["SU"]) == \
                       (num["life_path"], num["expression"], num["soul_urge"]), \
                       f"D3 triple {(r['LP'], r['Exp'], r['SU'])} != stored"
                assert [list(p) for p in r["exp_parts"]] == l1["exp_parts"], \
                    f"D3 exp_parts != L1 for {rc['birth_name']}"
                assert r["su_raw"] == l1["su_raw"], "D3 su_raw != L1 su_raw"
                disp = su_display(l1["su_raw"], num["soul_urge"])
                assert disp == l1["su_disp"], f"su_disp {disp} != L1 {l1['su_disp']}"
                num.update({
                    "soul_urge_display": disp, "sun_sign": sun,
                    "working": {"life_path": lp_w,
                                "expression": exp_working(l1["exp_parts"], num["expression"]),
                                "soul_urge": su_working(l1["su_raw"], num["soul_urge"])},
                    "master_part_alternative": master_part_alt(
                        l1["exp_parts"], rc["birth_name"], num["expression"],
                        l1["alt_exp_keep_master"])})
        except AssertionError as e:
            REPORT["fallbacks"].append(f"B #{n} {d['canon_name']}: {e} — derived keys nulled")
            num.update({"soul_urge_display": None,
                        "sun_sign": d["astrology"]["sun_sign"] if d["astrology"] else None,
                        "working": None, "master_part_alternative": None})
        out["numerology"] = order(num, NUM_ORDER)
        out["astrology"] = d["astrology"]
    out["sources"] = d["sources"]
    out["caveats"] = d["caveats"]
    return order(out, TOP_ORDER)


def main():
    why_map = parse_suggestions_v2()
    assert len(why_map) == 132, len(why_map)
    counts = {"a_why_filled": 0, "a_why_null": 0, "a_no_mercy": 0, "a_vpw2": 0,
              "b_mpa": 0, "b_working": 0, "b_partial": 0, "b_pending": 0}
    for sec, fn in (("section-a", lambda d: normalize_a(d, why_map)),
                    ("section-b", normalize_b)):
        src = sorted((SNAP / sec).glob("*.json"))
        src = [f for f in src if f.name != "HEAD.json"]
        dest = OUT / sec
        dest.mkdir(parents=True, exist_ok=True)
        for f in src:
            d = json.loads(f.read_text())
            nd = fn(d)
            (dest / f.name).write_text(
                json.dumps(nd, indent=2, ensure_ascii=False) + "\n")
            if sec == "section-a":
                counts["a_why_filled" if nd["canon_name_why"] else "a_why_null"] += 1
                counts["a_no_mercy" if nd["source_game"] == "No Mercy" else "a_vpw2"] += 1
            else:
                if nd["numerology"]["working"] is not None:
                    counts["b_working"] += 1
                if nd["numerology"]["master_part_alternative"] is not None:
                    counts["b_mpa"] += 1
                if nd["numerology"]["status"] == "partial":
                    counts["b_partial"] += 1
                if nd["numerology"]["status"] == "pending":
                    counts["b_pending"] += 1
        print(f"{sec}: {len(src)} bios normalized")
    print(json.dumps(counts, indent=1))
    print(f"fallbacks: {len(REPORT['fallbacks'])}")
    for fb in REPORT["fallbacks"]:
        print("  -", fb)
    (LANE / "normalize_report.json").write_text(
        json.dumps({"counts": counts, "fallbacks": REPORT["fallbacks"]}, indent=2))


if __name__ == "__main__":
    main()
