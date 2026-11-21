#!/usr/bin/env python3
"""L1 canon landing: convert Sections B/C birth+numbers reports into JSON.

Reads the Section A machine-readable JSONs (birth_data.json, computed_numbers.json)
plus the three BIRTH_NUMBERS_*.md reports, and writes merged JSONs covering all
481 canon entries in the Section A schema, extended with:
  - "status" on every entry (verified / fire_pro_model / version_variant /
    inferred / provisional / partial / no_source)
  - "alt_exp_keep_master" on computed entries (int when a name part passes
    through a master number, else null)
  - FIRE-PRO-MODEL / INFERRED / PROVISIONAL flags in computed "flags"

Recomputation uses the D3 validated engine (lanes/bookchar-numbers/bannon_numbers.py)
and every recomputed triple is checked against the triple printed in the report.
NO-SOURCE entries carry nulls -- nothing invented.
"""
import json, re, sys, unicodedata
from datetime import datetime

sys.path.insert(0, "/home/hatch/workspace/bannon-verify-and-complete/lanes/bookchar-numbers")
import bannon_numbers as bn

BASE = "/home/hatch/workspace/bannon-verify-and-complete"
LANE = BASE + "/lanes/bios-numbers"
OUT = BASE + "/lanes/canon-landing"
MASTERS = (11, 22, 33)

def norm(name):
    return "".join(c for c in unicodedata.normalize("NFKD", name)
                   if not unicodedata.combining(c))

def reduction_chain(n):
    chain = [n]
    while n > 9:
        n = sum(int(d) for d in str(n))
        chain.append(n)
    return chain

def master_in_chain(n):
    for v in reduction_chain(n)[:-1]:
        if v in MASTERS:
            return v
    return None

def build_flags(r):
    """Same flag-building code as the Section A compute_driver.py."""
    flags = []
    for part, raw, red in r["exp_parts"]:
        mm = master_in_chain(raw)
        if mm is not None:
            flags.append(f"MASTER-PART: '{part}' sums {raw} -> passes through {mm} (Mars-call territory, cf. Guido)")
    su_disp = str(r["SU"])
    su_m = master_in_chain(r["su_raw"])
    if su_m is not None:
        su_disp = f"{su_m}/{r['SU']}"
        flags.append(f"SU passes through master {su_m} (raw {r['su_raw']})")
    if r["LP"] in MASTERS:
        flags.append(f"LP is master {r['LP']}")
    if r["Exp"] in MASTERS:
        flags.append(f"Exp is master {r['Exp']}")
    return flags, su_disp

def alt_exp_for(real_name, m, d, y, has_master_part):
    if not has_master_part:
        return None
    return bn.compute(norm(real_name), m, d, y, keep_part_masters=True)["Exp"]

# ---------- 0. Section A base ----------
birth = json.load(open(LANE + "/birth_data.json"))
comp = json.load(open(LANE + "/computed_numbers.json"))
assert sorted(map(int, birth)) == list(range(1, 101)), "A birth keys"
assert sorted(map(int, comp)) == list(range(1, 101)), "A comp keys"

# ---------- 1. Parse A/C section-5 alt-Exp tables ----------
def parse_sec5(path):
    txt = open(path, encoding="utf-8").read()
    sec = txt.split("## 5. Master-part entries")[1].split("## 6.")[0]
    alt = {}
    for line in sec.splitlines():
        m = re.match(r"\| (\d+) \| ([^|]+) \| ([^|]+) \| (\d+) \| (\d+) \|", line)
        if m:
            alt[int(m.group(1))] = int(m.group(5))
    return alt

alt_A = parse_sec5(LANE + "/BIRTH_NUMBERS_001-132.md")
alt_C = parse_sec5(LANE + "/BIRTH_NUMBERS_308-481.md")
print(f"alt-Exp tables: A={len(alt_A)} entries, C={len(alt_C)} entries")

# ---------- 2. Parse Section B blocks ----------
B = {}
btxt = open(LANE + "/BIRTH_NUMBERS_133-307.md", encoding="utf-8").read()
parts = re.split(r"\n### (\d+)\. ", btxt)
for i in range(1, len(parts), 2):
    n = int(parts[i])
    body = parts[i + 1]
    if "\n### " in body:
        body = body.split("\n### ", 1)[0]
    def field(label):
        m = re.search(r"- \*\*" + re.escape(label) + r":\*\* (.*)", body)
        return m.group(1).strip() if m else None
    B[n] = {
        "heading": body.split("\n", 1)[0].strip(),
        "canon_name": field("V2 suggested canon name"),
        "status_raw": field("Status"),
        "real_source": field("Real source"),
        "real_name": field("Real name"),
        "dob_raw": field("Birth date"),
        "source": field("Source"),
        "triple_raw": field("Numerology (LP, Exp, SU)"),
        "astro": field("Astrology"),
        "notes": field("Notes"),
    }
print(f"B blocks parsed: {len(B)} (range {min(B)}-{max(B)})")
assert sorted(B) == list(range(133, 308)), "B range"

def b_status(r):
    s = r["status_raw"]
    if s.startswith("Direct"): return "verified"
    if s.startswith("Fire Pro model"): return "fire_pro_model"
    if s.startswith("INFERRED"): return "inferred"
    if s.startswith("NO-SOURCE"): return "no_source"
    if s.startswith("PARTIAL"): return "partial"
    if s.startswith("Version variant"): return "version_variant"
    raise ValueError(f"unknown B status: {s!r}")

def parse_b_dob(raw):
    if raw is None or raw == "—" or raw.startswith("("):
        return None
    return datetime.strptime(raw, "%b %d, %Y").strftime("%Y-%m-%d")

def parse_b_triple(raw):
    m = re.match(r"\((\d+), (\d+), (\d+)\)", raw or "")
    return tuple(map(int, m.groups())) if m else None

def parse_b_sun(astro):
    m = re.search(r"Sun in (\w+)", astro or "")
    return m.group(1) if m else None

def b_identity(r):
    src = (r["real_source"] or "").replace(" — INFERRED", "")
    m = re.match(r"^(.*?)\s*\(", src)
    return m.group(1).strip() if m else src.strip()

# ---------- 3. Parse Section C tables ----------
ctxt = open(LANE + "/BIRTH_NUMBERS_308-481.md", encoding="utf-8").read()
t1 = ctxt.split("## Table 1")[1].split("## Table 2")[0]
t2 = ctxt.split("## Table 2")[1].split("## 5.")[0]
C, C_NS = {}, {}
for line in t1.splitlines():
    m = re.match(r"\| (\d+) \| (.*) \|$", line)
    if not m:
        continue
    cells = [c.strip() for c in line.strip().strip("|").split("|")]
    if len(cells) != 9 or cells[0] == "#":
        continue
    n = int(cells[0])
    tm = re.match(r"\((\d+), (\d+), (\d+(?:/\d+)?)\)", cells[6])
    assert tm, f"C #{n} triple parse: {cells[6]!r}"
    su_raw_s = tm.group(3)
    su = int(su_raw_s.split("/")[1]) if "/" in su_raw_s else int(su_raw_s)
    urlm = re.search(r"\((https?://[^)]+)\)", cells[5])
    C[n] = {"orig": cells[1], "canon_name": cells[2], "real_name": cells[3],
            "dob": cells[4], "source": urlm.group(1) if urlm else cells[5],
            "triple": (int(tm.group(1)), int(tm.group(2)), su),
            "su_disp": su_raw_s, "sun": cells[7], "notes": cells[8]}
for line in t2.splitlines():
    m = re.match(r"\| (\d+) \| (.*) \|$", line)
    if not m:
        continue
    cells = [c.strip() for c in line.strip().strip("|").split("|")]
    if len(cells) != 4 or cells[0] == "#":
        continue
    C_NS[int(cells[0])] = {"orig": cells[1], "canon_name": cells[2],
                           "reason": cells[3].replace("**NO-SOURCE** — ", "")}
print(f"C Table 1 rows: {len(C)}, Table 2 rows: {len(C_NS)}")
assert len(set(C) | set(C_NS)) == 174 and min(set(C) | set(C_NS)) == 308 and max(set(C) | set(C_NS)) == 481
assert not (set(C) & set(C_NS)), "C overlap"

# C Fire Pro parody list from section 6 identification notes
sec6 = ctxt.split("### Identification notes")[1].split("### Weak sources")[0]
c_model = sorted({int(x) for x in re.findall(r"#(\d+)", sec6.split("Other identifications:")[0])})
c_model_table = sorted(n for n, r in C.items() if "Fire Pro parody" in r["notes"])
print(f"C Fire-Pro-model: sec6 list={len(c_model)}, Table-1-note={len(c_model_table)}, "
      f"table-not-in-sec6={sorted(set(c_model_table)-set(c_model))}, sec6-not-in-table={sorted(set(c_model)-set(c_model_table))}")

# ---------- 4. Parse Section A Table 2 (NO-SOURCE 101-132) ----------
atxt = open(LANE + "/BIRTH_NUMBERS_001-132.md", encoding="utf-8").read()
a2 = atxt.split("## Table 2")[1].split("## 5.")[0]
A_NS = {}
for line in a2.splitlines():
    cells = [c.strip() for c in line.strip().strip("|").split("|")]
    if len(cells) == 4 and cells[0].isdigit():
        A_NS[int(cells[0])] = {"orig": cells[1], "canon_name": cells[2],
                               "reason": cells[3].replace("**NO-SOURCE** — ", "")}
print(f"A Table 2 rows: {len(A_NS)}")
assert sorted(A_NS) == list(range(101, 133))

# ---------- 5. Build merged JSONs ----------
new_birth, new_comp = {}, {}
mismatches, alt_mismatches = [], []
counts = {}
def bump(s):
    counts[s] = counts.get(s, 0) + 1

FP_FLAG = "FIRE-PRO-MODEL: numbers rest on the documented real-life model (Fire Pro model-mapping principle, unruled by Mars); flips to NO-SOURCE if Mars rejects the mapping"
INF_FLAG = "INFERRED: identity inferred from a documented pattern, NOT directly documented; flips to NO-SOURCE if Mars rejects the link"
PROV_FLAG = "PROVISIONAL: link rests on a single source; numbers computed pending Mars's confirmation"

# --- A verified (1-100): keep as-is, add status + alt_exp ---
for n in range(1, 101):
    k = str(n)
    b = dict(birth[k]); b["status"] = "verified"
    new_birth[k] = b
    c = dict(comp[k])
    c["status"] = "verified"
    has_mp = any(f.startswith("MASTER-PART") for f in c["flags"])
    y, m, d = map(int, b["dob"].split("-"))
    ae = alt_exp_for(b["real_name"], m, d, y, has_mp)
    c["alt_exp_keep_master"] = ae
    if n in alt_A and alt_A[n] != ae:
        alt_mismatches.append((n, "A", alt_A[n], ae))
    if n not in alt_A and ae is not None:
        alt_mismatches.append((n, "A-missing-from-table", None, ae))
    new_comp[k] = c
    bump("verified")

# --- A NO-SOURCE (101-132) ---
for n, r in A_NS.items():
    k = str(n)
    new_birth[k] = {"identity": r["orig"], "real_name": None, "dob": None,
                    "source": None, "status": "no_source", "note": r["reason"]}
    new_comp[k] = {"lp": None, "exp": None, "su": None, "su_disp": None, "sun": None,
                   "flags": [f"NO-SOURCE: {r['reason']}"], "su_raw": None,
                   "exp_parts": [], "status": "no_source", "alt_exp_keep_master": None}
    bump("no_source")

# --- B (133-307) ---
for n in range(133, 308):
    r, k = B[n], str(n)
    st = b_status(r)
    bump(st)
    if st == "no_source":
        reason = (r["notes"] or "").removeprefix("NO-SOURCE: ").strip()
        new_birth[k] = {"identity": r["heading"], "real_name": None, "dob": None,
                        "source": None, "status": "no_source", "note": reason}
        new_comp[k] = {"lp": None, "exp": None, "su": None, "su_disp": None, "sun": None,
                       "flags": [f"NO-SOURCE: {reason}"], "su_raw": None,
                       "exp_parts": [], "status": "no_source", "alt_exp_keep_master": None}
        continue
    dob = parse_b_dob(r["dob_raw"])
    rn = r["real_name"]
    rn = None if rn in (None, "(real name not public)") else rn
    nb = {"identity": b_identity(r), "real_name": rn, "dob": dob,
          "source": r["source"], "status": st}
    if r["notes"]:
        nb["note"] = r["notes"]
    new_birth[k] = nb
    if st == "partial":
        if n == 136:  # LP + sun only
            y, m, d = map(int, dob.split("-"))
            lp = bn.life_path(m, d, y)
            sun = bn.sun_sign(m, d)
            if (lp, sun) != (4, "Leo"):
                mismatches.append((n, "B-partial", (4, "Leo"), (lp, sun)))
            new_comp[k] = {"lp": lp, "exp": None, "su": None, "su_disp": None, "sun": sun,
                           "flags": ["PARTIAL: LP + sun sign computed; Exp/SU pending a real name (not public)",
                                     FP_FLAG],
                           "su_raw": None, "exp_parts": [], "status": "partial",
                           "alt_exp_keep_master": None}
        elif n == 265:  # Exp/SU only
            rr = bn.compute(norm(rn), 1, 1, 2000, keep_part_masters=False)
            if (rr["Exp"], rr["SU"]) != (7, 2):
                mismatches.append((n, "B-partial", (7, 2), (rr["Exp"], rr["SU"])))
            flags, su_disp = build_flags({**rr, "LP": 0})
            flags = [f for f in flags if not f.startswith("LP is master")]
            flags.append("PARTIAL: Exp/SU computed from the name; LP + sun sign pending an exact birth date (only 'born 1946 or 1947' is public)")
            flags.append(FP_FLAG)
            has_mp = any(f.startswith("MASTER-PART") for f in flags)
            ae = bn.compute(norm(rn), 1, 1, 2000, keep_part_masters=True)["Exp"] if has_mp else None
            new_comp[k] = {"lp": None, "exp": rr["Exp"], "su": rr["SU"], "su_disp": su_disp,
                           "sun": None, "flags": flags, "su_raw": rr["su_raw"],
                           "exp_parts": [[p, s, rd] for p, s, rd in rr["exp_parts"]],
                           "status": "partial", "alt_exp_keep_master": ae}
        else:
            raise ValueError(f"unexpected B partial #{n}")
        continue
    # full triple: recompute + verify
    y, m, d = map(int, dob.split("-"))
    rr = bn.compute(norm(rn), m, d, y, keep_part_masters=False)
    got = (rr["LP"], rr["Exp"], rr["SU"])
    rep = parse_b_triple(r["triple_raw"])
    rsun = parse_b_sun(r["astro"])
    if got != rep or rr["sun"] != rsun:
        mismatches.append((n, "B", (rep, rsun), (got, rr["sun"])))
    flags, su_disp = build_flags(rr)
    if su_disp != str(rep[2]) and "/" not in (r["triple_raw"] or ""):
        pass  # B reports reduced SU only; su_disp derived by A rule
    if st == "fire_pro_model":
        flags.append(FP_FLAG)
    elif st == "inferred":
        flags.append(FP_FLAG)
        flags.append(INF_FLAG)
    elif st == "version_variant":
        flags.append("Version variant: same person as another canon entry; same birth data")
    has_mp = any(f.startswith("MASTER-PART") for f in flags)
    new_comp[k] = {"lp": rr["LP"], "exp": rr["Exp"], "su": rr["SU"], "su_disp": su_disp,
                   "sun": rr["sun"], "flags": flags, "su_raw": rr["su_raw"],
                   "exp_parts": [[p, s, rd] for p, s, rd in rr["exp_parts"]],
                   "status": st, "alt_exp_keep_master": alt_exp_for(rn, m, d, y, has_mp)}

# --- C (308-481) ---
for n in range(308, 482):
    k = str(n)
    if n in C_NS:
        r = C_NS[n]
        bump("no_source")
        new_birth[k] = {"identity": r["orig"], "real_name": None, "dob": None,
                        "source": None, "status": "no_source", "note": r["reason"]}
        new_comp[k] = {"lp": None, "exp": None, "su": None, "su_disp": None, "sun": None,
                       "flags": [f"NO-SOURCE: {r['reason']}"], "su_raw": None,
                       "exp_parts": [], "status": "no_source", "alt_exp_keep_master": None}
        continue
    r = C[n]
    provisional = (n == 389)
    st = "provisional" if provisional else ("fire_pro_model" if n in c_model else "verified")
    bump(st)
    ident = r["orig"].split(" = ", 1)[1].strip() if " = " in r["orig"] else r["real_name"]
    nb = {"identity": ident, "real_name": r["real_name"], "dob": r["dob"],
          "source": r["source"], "status": st}
    if r["notes"]:
        nb["note"] = r["notes"]
    new_birth[k] = nb
    y, m, d = map(int, r["dob"].split("-"))
    rr = bn.compute(norm(r["real_name"]), m, d, y, keep_part_masters=False)
    got = (rr["LP"], rr["Exp"], rr["SU"])
    if got != r["triple"] or rr["sun"] != r["sun"]:
        mismatches.append((n, "C", (r["triple"], r["sun"]), (got, rr["sun"])))
    flags, su_disp = build_flags(rr)
    if su_disp != r["su_disp"]:
        mismatches.append((n, "C-su_disp", r["su_disp"], su_disp))
    if st == "fire_pro_model":
        flags.append(FP_FLAG)
    if provisional:
        flags.append(PROV_FLAG)
    has_mp = any(f.startswith("MASTER-PART") for f in flags)
    ae = alt_exp_for(r["real_name"], m, d, y, has_mp)
    if n in alt_C and alt_C[n] != ae:
        alt_mismatches.append((n, "C", alt_C[n], ae))
    if n not in alt_C and ae is not None:
        alt_mismatches.append((n, "C-missing-from-table", None, ae))
    new_comp[k] = {"lp": rr["LP"], "exp": rr["Exp"], "su": rr["SU"], "su_disp": su_disp,
                   "sun": rr["sun"], "flags": flags, "su_raw": rr["su_raw"],
                   "exp_parts": [[p, s, rd] for p, s, rd in rr["exp_parts"]],
                   "status": st, "alt_exp_keep_master": ae}

# ---------- 6. Verification ----------
print("\n=== COUNTS ===")
print(counts)
full = sum(1 for v in new_comp.values() if v["status"] in ("verified", "fire_pro_model", "version_variant", "inferred"))
print(f"keys: birth={len(new_birth)} comp={len(new_comp)}")
print(f"full triples: {full} (expect 383)")
print(f"partial: {counts.get('partial',0)} (expect 2), provisional: {counts.get('provisional',0)} (expect 1), no_source: {counts.get('no_source',0)} (expect 95)")
assert len(new_birth) == 481 and len(new_comp) == 481
assert sorted(map(int, new_birth)) == list(range(1, 482))
assert sorted(map(int, new_comp)) == list(range(1, 482))
fp = sum(1 for v in new_comp.values() if any(f.startswith("FIRE-PRO-MODEL") for f in v["flags"]))
fp_triples = sum(1 for v in new_comp.values() if v["status"] in ("fire_pro_model", "inferred"))
print(f"FIRE-PRO-MODEL flagged entries (incl. 2 partials): {fp}")
print(f"FIRE-PRO-MODEL full triples (model + inferred): {fp_triples} (expect 101)")
mp = sum(1 for v in new_comp.values() if v.get("alt_exp_keep_master") is not None)
print(f"MASTER-PART entries (alt Exp present): {mp}")
print(f"triple mismatches: {len(mismatches)}")
for mm in mismatches[:20]:
    print("  MISMATCH:", mm)
print(f"alt-Exp mismatches vs sec-5 tables: {len(alt_mismatches)}")
for mm in alt_mismatches[:20]:
    print("  ALT-MISMATCH:", mm)

json.dump(new_birth, open(OUT + "/birth_data.json", "w"), indent=2, ensure_ascii=False)
json.dump(new_comp, open(OUT + "/computed_numbers.json", "w"), indent=2, ensure_ascii=False)
print("wrote", OUT + "/birth_data.json + computed_numbers.json")
