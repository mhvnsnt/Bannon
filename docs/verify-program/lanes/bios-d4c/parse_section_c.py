#!/usr/bin/env python3
"""D4c lane: parse Section C sources, derive the bio set, verify numbers.

Sources (all under ~/workspace/bannon-verify-and-complete/):
  - lanes/bios-numbers/BIRTH_NUMBERS_308-481.md (D2 report: Table 1 verified,
    Table 2 NO-SOURCE, section 5 master-part)
  - CANON_NAMES_SUGGESTIONS.md (v2 canon names + Why lines, entries 308-481)
  - BOOK_MATCHES.md (53 approved round-1 matches)
  - BOOK_MATCHES_ROUND2.md (12 pending round-2 primaries)
  - lanes/bookchar-numbers/bannon_numbers.py (D3 validated computation engine)

Output: parsed_section_c.json in this lane dir.
"""
import json
import re
import sys
from pathlib import Path

BASE = Path.home() / "workspace" / "bannon-verify-and-complete"
sys.path.insert(0, str(BASE / "lanes" / "bookchar-numbers"))
import bannon_numbers as bn  # noqa: E402  (D3 validated engine; task says re-run it)

D2 = BASE / "lanes" / "bios-numbers" / "BIRTH_NUMBERS_308-481.md"
CANON = BASE / "CANON_NAMES_SUGGESTIONS.md"
BM1 = BASE / "BOOK_MATCHES.md"
BM2 = BASE / "BOOK_MATCHES_ROUND2.md"

# ---------------------------------------------------------------- D2 tables
d2 = D2.read_text(encoding="utf-8")

t1 = d2.split("## Table 1")[1].split("## Table 2")[0]
t2 = d2.split("## Table 2")[1].split("## 5.")[0]
s5 = d2.split("## 5.")[1].split("## 6.")[0]

verified = {}   # n -> dict
for line in t1.splitlines():
    if not line.startswith("| ") or not line[2].isdigit():
        continue
    cells = [c.strip() for c in line.strip().strip("|").split("|")]
    # #, Original identity, V2 canon name, Real name, Birth date, Source,
    # (LP, Exp, SU), Sun, Notes
    n = int(cells[0])
    m = re.search(r"\(([^)]+)\)", cells[6])
    lp, exp, su = m.group(1).split(",")
    su = su.strip()
    su_raw = None
    if "/" in su:
        su_raw, su = su.split("/")
        su_raw = int(su_raw)
    src = re.search(r"\((https?://[^)]+)\)", cells[5])
    verified[n] = {
        "original_identity": cells[1],
        "v2_name_d2": cells[2],
        "real_name": cells[3],
        "birth_date": cells[4],
        "source_url": src.group(1) if src else None,
        "lp": int(lp), "exp": int(exp), "su": int(su), "su_raw": su_raw,
        "sun": cells[7],
        "notes": cells[8],
    }

nosource = {}
for line in t2.splitlines():
    if not line.startswith("| ") or not line[2].isdigit():
        continue
    cells = [c.strip() for c in line.strip().strip("|").split("|")]
    nosource[int(cells[0])] = {
        "original_identity": cells[1],
        "v2_name_d2": cells[2],
        "reason": cells[3],
    }

master_part = {}  # n -> {master_parts, std_exp, alt_exp}
for line in s5.splitlines():
    if not line.startswith("| ") or not line[2].isdigit():
        continue
    cells = [c.strip() for c in line.strip().strip("|").split("|")]
    master_part[int(cells[0])] = {
        "real_name": cells[1],
        "master_parts": cells[2],
        "std_exp": int(cells[3]),
        "alt_exp": int(cells[4]),
    }

# Fire Pro model-mapped set: union of the S6 parody list and "Fire Pro" in
# Table 1 notes (D2's two records of the same principle; they differ by one
# entry each way: S6-only #369, notes-only #476).
s6 = d2.split("Parody entries and their documented models:")[1].split(".")[0]
s6_list = set(int(x) for x in re.findall(r"#(\d+)", s6))
notes_fp = {n for n, v in verified.items() if "Fire Pro" in v["notes"]}
model_mapped = sorted(s6_list | notes_fp)

# ---------------------------------------------------------------- canon names
canon_txt = CANON.read_text(encoding="utf-8")
canon_names = {}
canon_why = {}
for m in re.finditer(
    r"^### (\d+)\. .*?\n\n- \*\*Suggested canon name:\*\* (.+?)\n- \*\*Why:\*\* (.+?)\n",
    canon_txt, re.MULTILINE | re.DOTALL,
):
    n = int(m.group(1))
    if 308 <= n <= 481:
        canon_names[n] = m.group(2).strip()
        canon_why[n] = m.group(3).strip()

# ---------------------------------------------------------------- book matches
bm1 = BM1.read_text(encoding="utf-8")
approved = {}  # n -> book character
for m in re.finditer(
    r"^### (\d+)\. (.+?)\n(.*?)(?=^### |\Z)", bm1, re.MULTILINE | re.DOTALL
):
    n = int(m.group(1))
    body = m.group(3)
    pm = re.search(r"\*\*Proposed book character:\*\* (.+)", body)
    if not pm:
        continue
    char = pm.group(1).strip()
    if char.startswith("NONE") or "REJECTED by Mars" in body:
        continue
    approved[n] = char

bm2 = BM2.read_text(encoding="utf-8")
round2 = {}  # n -> book character (primaries only)
for m in re.finditer(r"^### (\d+)\. .*?→ (.+?)$", bm2, re.MULTILINE):
    n = int(m.group(1))
    char = m.group(2).strip()
    # paired headers carry "— PAIRED with #NNN" after the char; strip it
    char = re.sub(r"\s*— PAIRED.*$", "", char).strip()
    round2[n] = char

# ---------------------------------------------------------------- set derivation
section = set(range(308, 482))
assert set(verified) | set(nosource) == section, (
    f"D2 coverage gap: missing={sorted(section - set(verified) - set(nosource))} "
    f"extra={sorted((set(verified) | set(nosource)) - section)}"
)
assert not (set(verified) & set(nosource)), "overlap verified/no-source"
assert set(canon_names) == section, "canon-name coverage gap"

approved_c = {n: c for n, c in approved.items() if n in section}
round2_c = {n: c for n, c in round2.items() if n in section}
excluded = set(approved_c) | set(round2_c)
bio_set = sorted(section - excluded)

# v2 name cross-check: D2 table vs canon file
name_mismatch = {
    n: (verified.get(n, nosource.get(n))["v2_name_d2"], canon_names[n])
    for n in section
    if verified.get(n, nosource.get(n))["v2_name_d2"] != canon_names[n]
}

# ---------------------------------------------------------------- verify numbers
mismatches = []
alt_mismatches = []
for n, v in verified.items():
    y, mo, d = (int(x) for x in v["birth_date"].split("-"))
    r = bn.compute(v["real_name"], mo, d, y)
    got = (r["LP"], r["Exp"], r["SU"], r["sun"])
    want = (v["lp"], v["exp"], v["su"], v["sun"])
    if got != want:
        mismatches.append((n, v["real_name"], v["birth_date"], want, got))
    if v["su_raw"] is not None and r["su_raw"] != v["su_raw"]:
        mismatches.append((n, v["real_name"], "su_raw", v["su_raw"], r["su_raw"]))
    if n in master_part:
        r2 = bn.compute(v["real_name"], mo, d, y, keep_part_masters=True)
        if r2["Exp"] != master_part[n]["alt_exp"]:
            alt_mismatches.append(
                (n, v["real_name"], master_part[n]["alt_exp"], r2["Exp"]))

# provisional flag
provisional = [n for n, v in verified.items() if "PROVISIONAL" in v["notes"]]

out = {
    "verified": verified, "nosource": nosource, "master_part": master_part,
    "model_mapped": model_mapped,
    "canon_names": canon_names, "canon_why": canon_why,
    "approved_all": approved, "approved_c": approved_c,
    "round2_all": round2, "round2_c": round2_c,
    "bio_set": bio_set, "excluded": sorted(excluded),
    "provisional": provisional,
    "name_mismatch": name_mismatch,
    "number_mismatches": mismatches,
    "alt_exp_mismatches": alt_mismatches,
}
Path(__file__).with_name("parsed_section_c.json").write_text(
    json.dumps(out, ensure_ascii=False, indent=1), encoding="utf-8")

print(f"Section C entries: {len(section)}")
print(f"Verified w/ numbers: {len(verified)} (incl. provisional {provisional})")
print(f"NO-SOURCE: {len(nosource)}")
print(f"Approved round-1 matches (all sections): {len(approved)}")
print(f"Approved round-1 matches in C: {approved_c}")
print(f"Round-2 primaries (all sections): {len(round2)} -> {round2}")
print(f"Round-2 primaries in C: {round2_c}")
print(f"Excluded from bios: {sorted(excluded)}")
print(f"BIO SET: {len(bio_set)}")
print(f"  - with numbers: {len([n for n in bio_set if n in verified])}")
print(f"  - NO-SOURCE: {len([n for n in bio_set if n in nosource])}")
print(f"  - model-mapped (in bio set): "
      f"{len([n for n in model_mapped if n in bio_set])} of {len(model_mapped)} in section")
print(f"  - master-part (in bio set): "
      f"{len([n for n in master_part if n in bio_set])} of {len(master_part)} in section")
print(f"  - master-part jumping to Exp 33: "
      f"{[n for n in master_part if master_part[n]['alt_exp'] == 33 and n in bio_set]}")
print(f"Name mismatches D2-vs-canon-file: {name_mismatch}")
print(f"Number verification mismatches: {mismatches}")
print(f"Alt-Exp mismatches: {alt_mismatches}")
