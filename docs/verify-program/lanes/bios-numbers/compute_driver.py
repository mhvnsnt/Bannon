#!/usr/bin/env python3
"""Driver: compute Bannon numerology + sun signs for entries 1-132.

Uses the D3 validated engine (lanes/bookchar-numbers/bannon_numbers.py) --
NOT a re-derivation. Reads birth_data.json, parses v2 canon names from
CANON_NAMES_SUGGESTIONS.md and original identities from CANONIZATION_LIST.md,
writes BIRTH_NUMBERS_001-132.md.
"""
import json, re, sys
sys.path.insert(0, "/home/hatch/workspace/bannon-verify-and-complete/lanes/bookchar-numbers")
import bannon_numbers as bn

BASE = "/home/hatch/workspace/bannon-verify-and-complete"
LANE = BASE + "/lanes/bios-numbers"

MASTERS = (11, 22, 33)

def reduction_chain(n):
    chain = [n]
    while n > 9:
        n = sum(int(d) for d in str(n))
        chain.append(n)
    return chain

def master_in_chain(n):
    """Master number the reduction of n passes through (before the final
    single digit), or None. E.g. 29 -> 11 -> 2 returns 11."""
    for v in reduction_chain(n)[:-1]:
        if v in MASTERS:
            return v
    return None

# ---------- 1. Run D3 validation checks ----------
checks = [
    ("Kurt Steven Angle", 12, 9, 1968, (9, 5, 1), False),
    ("Steven James Anderson", 12, 18, 1964, (5, 7, 1), False),
    ("Robert Szatkowski", 12, 18, 1970, (2, 7, 9), False),
    ("Terrance Guido Gerin", 10, 7, 1975, (3, 22, 7), True),
]
val_lines = []
val_ok = True
for name, m, d, y, expected, keep in checks:
    r = bn.compute(name, m, d, y, keep_part_masters=keep)
    got = (r["LP"], r["Exp"], r["SU"])
    status = "PASS" if got == expected else "FAIL"
    if got != expected:
        val_ok = False
    val_lines.append(f"{status}: {name} ({m}/{d}/{y}) -> {got} expected {expected} sun={r['sun']}")
r = bn.compute("Terrance Guido Gerin", 10, 7, 1975, keep_part_masters=False)
val_lines.append(f"INFO: Gerin standard method (no Guido exception): ({r['LP']}, {r['Exp']}, {r['SU']}) — Exp 22 needs Mars's keep-11 call on 'Guido'")
print("\n".join(val_lines))
print("VALIDATION:", "ALL FOUR REPRODUCED" if val_ok else "MISMATCH — STOP")
if not val_ok:
    sys.exit(1)

# ---------- 2. Load birth data ----------
birth = json.load(open(LANE + "/birth_data.json"))
print(f"birth_data.json: {len(birth)} entries")
# non-ASCII check on real names (accents should already be stripped)
for k, v in birth.items():
    if any(ord(c) > 127 for c in v["real_name"]):
        print(f"WARNING: non-ASCII in real_name #{k}: {v['real_name']!r}")

# ---------- 3. Parse v2 canon names (entries 1-132) ----------
sugg_text = open(BASE + "/CANON_NAMES_SUGGESTIONS.md", encoding="utf-8").read()
sugg_parts = re.split(r"\n### (\d+)\. ", sugg_text)
canon = {}   # n -> (name, status)
for i in range(1, len(sugg_parts), 2):
    n = int(sugg_parts[i])
    if n > 132:
        continue
    body = sugg_parts[i + 1]
    m = re.search(r"- \*\*(?:Suggested canon name|Canon name \([^)]*\)):\*\* (.+)\n", body)
    if not m:
        print(f"WARNING: no canon name parsed for #{n}")
        continue
    label = re.search(r"- \*\*((?:Suggested canon name|Canon name \([^)]*\))):\*\*", body).group(1)
    canon[n] = (m.group(1).strip(), label)
print(f"canon names parsed: {len(canon)} (1-132)")

# ---------- 4. Parse canon-list headings (original identity, 1-132) ----------
canon_text = open("/home/hatch/workspace/grok-declined-items/CANONIZATION_LIST.md", encoding="utf-8").read()
head_parts = re.split(r"\n### (\d+)\. ", canon_text)
heading = {}
for i in range(1, len(head_parts), 2):
    n = int(head_parts[i])
    if n > 132:
        continue
    heading[n] = head_parts[i + 1].split("\n", 1)[0].strip()
print(f"canon headings parsed: {len(heading)} (1-132)")

# ---------- 5. Compute ----------
results = {}   # n -> dict
master_part_entries = []
for n in range(1, 101):
    v = birth[str(n)]
    y, m, d = map(int, v["dob"].split("-"))
    r = bn.compute(v["real_name"], m, d, y, keep_part_masters=False)
    # master-part flags (Mars-call territory)
    flags = []
    for part, raw, red in r["exp_parts"]:
        mm = master_in_chain(raw)
        if mm is not None:
            flags.append(f"MASTER-PART: '{part}' sums {raw} -> passes through {mm} (Mars-call territory, cf. Guido)")
            master_part_entries.append(n)
    # SU master notation
    su_disp = str(r["SU"])
    su_m = master_in_chain(r["su_raw"])
    if su_m is not None:
        su_disp = f"{su_m}/{r['SU']}"
        flags.append(f"SU passes through master {su_m} (raw {r['su_raw']})")
    # LP master kept on final total
    if r["LP"] in MASTERS:
        flags.append(f"LP is master {r['LP']}")
    if r["Exp"] in MASTERS:
        flags.append(f"Exp is master {r['Exp']}")
    results[n] = {
        "lp": r["LP"], "exp": r["Exp"], "su": r["SU"], "su_disp": su_disp,
        "sun": r["sun"], "flags": flags, "exp_parts": r["exp_parts"],
        "su_raw": r["su_raw"],
    }

print(f"computed: {len(results)} entries")
print(f"entries with master name-parts: {sorted(set(master_part_entries))}")

# spot-check a few by hand-printing parts
for n in (1, 19, 52, 54, 57, 80, 81, 98):
    rr = results[n]
    print(f"#{n} {birth[str(n)]['real_name']} {birth[str(n)]['dob']} -> "
          f"({rr['lp']},{rr['exp']},{rr['su_disp']}) {rr['sun']} parts={rr['exp_parts']} su_raw={rr['su_raw']}")

json.dump(
    {str(k): {kk: vv for kk, vv in v.items() if kk != "exp_parts"} | {"exp_parts": [[p, s, r] for p, s, r in v["exp_parts"]]}
     for k, v in results.items()},
    open(LANE + "/computed_numbers.json", "w"), indent=2, ensure_ascii=False)
print("wrote computed_numbers.json")
