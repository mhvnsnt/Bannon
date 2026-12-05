#!/usr/bin/env python3
"""Build the model-sweep inventory table (v1) from existing records.

Sources (all existing work, nothing re-measured):
- repo main model_sources.json (fetched 2026-11-24, main 9ebfa7b3) = shipped GLB set
- bannon-era-fix/gate_audit.csv (966 audit GLBs, C1/C2/C3 gate verdicts)
- crush/poke program scans/results*.jsonl (355) + results_unscanned128.jsonl (128)
- program scans/crush_fixed_shipped.txt (fixed shipped paths)
- 128-lane briefs unscanned_u1/u2/u3.md (36 EXPOSED owned by U-lanes)
- delivery MANIFEST.csv (143 fixed, by local name)

Output: inventory_table.csv + counts printed to stdout.
Seam status is UNKNOWN for all except Brock/Mil (fixed by round-2) --
the seam-scan lane measures it. Do NOT infer seam status from any gate.
"""
import csv, json, glob, os, collections

WS = os.path.expanduser("~/workspace")
SWEEP = os.path.join(WS, "bannon-model-sweep")
PROG = os.path.join(WS, "bannon-crush-pokethrough-program")

# 1. Shipped set from repo main model_sources.json
ms = json.load(open(os.path.join(SWEEP, "model_sources_main.json")))
shipped = {}  # glb path -> {chars, legacy}
for ch in ms["characters"]:
    key = ch.get("key", "?")
    for src in ch.get("model_sources") or []:
        g = src.get("glb")
        if g and g.endswith(".glb"):
            shipped.setdefault(g, {"chars": set(), "legacy": False})
            shipped[g]["chars"].add(key)
    for att in (ch.get("attires") or {}).values():
        g = att.get("glb")
        if g and g.endswith(".glb"):
            shipped.setdefault(g, {"chars": set(), "legacy": False})
            shipped[g]["chars"].add(key)
    dm = ch.get("default_model")
    if dm and dm.endswith(".glb"):
        shipped.setdefault(dm, {"chars": set(), "legacy": False})
        shipped[dm]["chars"].add(key)
    leg = (ch.get("legacy_default") or {}).get("glb")
    if leg and leg.endswith(".glb"):
        e = shipped.setdefault(leg, {"chars": set(), "legacy": True})
        e["chars"].add(key)
        e["legacy"] = True  # legacy if ANY char lists it as legacy_default

# 2. Gate audit (966) joined by basename
gate = {}  # basename -> row
with open(os.path.join(WS, "bannon-era-fix/gate_audit.csv")) as f:
    for row in csv.DictReader(f):
        gate.setdefault(os.path.basename(row["path"]), row)

# 3. Poke results (355 + 128) keyed by shipped path
poke = {}  # shipped path -> status
for fn in glob.glob(os.path.join(PROG, "scans/results*.jsonl")):
    for line in open(fn):
        r = json.loads(line)
        p = r.get("shipped") or r.get("ships", [""])[0] if isinstance(r.get("ships"), list) else r.get("shipped")
        if not p and isinstance(r.get("ships"), list) and r["ships"]:
            p = r["ships"][0]
        if p:
            poke[p] = r.get("status", "?")
# also ranked_355 'ships' expansion (alt paths sharing a geometry)
try:
    for r in json.load(open(os.path.join(PROG, "scans/ranked_355.json"))):
        for p in r.get("ships", []):
            poke.setdefault(p, "EXPOSED-ranked")
except FileNotFoundError:
    pass

# 4. Fixed by the crush/poke program (shipped paths)
fixed = set()
fixed_path = os.path.join(PROG, "scans/crush_fixed_shipped.txt")
if os.path.exists(fixed_path):
    fixed = {l.strip() for l in open(fixed_path) if l.strip()}
# delivery manifest local names -> basename match for poke-fixed
fixed_basenames = set()
man = os.path.join(PROG, "delivery/all-fixed-renders/MANIFEST.csv")
if os.path.exists(man):
    with open(man) as f:
        for row in csv.DictReader(f):
            # dest_name like anaconda_default_A1_after.png -> strip batch+after
            dn = row["dest_name"].replace("_after.png", "")
            fixed_basenames.add(dn)

# 5. 128-lane ownership (U1/U2/U3 briefs) + Abyss / Black Tiger exclusions
owned128 = set()
for b in ["unscanned_u1.md", "unscanned_u2.md", "unscanned_u3.md"]:
    p = os.path.join(PROG, "briefs", b)
    if os.path.exists(p):
        import re
        owned128 |= set(re.findall(r"assets/[^\s]*?\.glb", open(p).read()))

rows = []
for path, meta in sorted(shipped.items()):
    bn = os.path.basename(path)
    g = gate.get(bn, {})
    poke_status = poke.get(path, "NOT-SCANNED")
    is_fixed = path in fixed
    owner = "sweep"
    if path in owned128:
        owner = "128-lane(U1/U2/U3)"
    if "abyss" in path.lower():
        owner = "abyss-revert-lane"
    if "black_tiger" in path.lower():
        owner = "black-tiger-singlet-lane"
    seam = "UNKNOWN-scan-pending"
    if bn in ("brick_default.glb", "mil_muertes_default.glb") or "brick_luster" in path or "mil_muertes" in path:
        seam = "FIXED-round2"
    rows.append({
        "shipped_path": path,
        "characters": ";".join(sorted(meta["chars"])),
        "legacy": "yes" if meta["legacy"] else "no",
        "gate_c1": g.get("c1", ""),
        "gate_c2": g.get("c2", ""),
        "gate_c3": g.get("c3", ""),
        "gate_error": g.get("error", ""),
        "audit_verdict": g.get("audit_verdict", ""),
        "poke_status": poke_status,
        "fixed_by_program": "yes" if is_fixed else "no",
        "owner": owner,
        "seam_status": seam,
    })

out = os.path.join(SWEEP, "inventory_table.csv")
with open(out, "w", newline="") as f:
    w = csv.DictWriter(f, fieldnames=list(rows[0].keys()))
    w.writeheader()
    w.writerows(rows)

print("shipped GLB paths (repo main model_sources):", len(shipped))
print("  legacy_default only:", sum(1 for r in rows if r["legacy"] == "yes"))
print("  non-legacy:", sum(1 for r in rows if r["legacy"] == "no"))
print("poke status:", dict(collections.Counter(r["poke_status"] for r in rows)))
print("gate C1:", dict(collections.Counter(r["gate_c1"] for r in rows)))
print("gate C2:", dict(collections.Counter(r["gate_c2"] for r in rows)))
print("gate C3:", dict(collections.Counter(r["gate_c3"] for r in rows)))
print("fixed_by_program:", sum(1 for r in rows if r["fixed_by_program"] == "yes"))
print("owners:", dict(collections.Counter(r["owner"] for r in rows)))
print("in gate audit (basename match):", sum(1 for r in rows if r["gate_c1"]))
print("NOT in gate audit:", sum(1 for r in rows if not r["gate_c1"]))
print("wrote", out, len(rows), "rows")
