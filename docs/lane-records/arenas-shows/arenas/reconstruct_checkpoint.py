#!/usr/bin/env python3
"""Reconstruct the landed checkpoint from per-run LOGS, not checkpoint JSONs.

Why: checkpoint files were clobbered by concurrent capture runs (two agents
sharing stage/evidence/capture_bannon_arenas.json). The per-run logs are
append-only per process, so their [shot] lines are the trustworthy record of
exact reskin counts. Method: take the final `all` pass checkpoint structure
(50 entries, written by the finisher's own run after the chain finished) and
enrich each entry with preset/reskin/counts from the NEWEST [shot] line for
that shot name across all run logs (ordered by file mtime, later wins).
"""
import glob, json, os, re, sys

W = os.path.expanduser("~/workspace/bannon-arenas-shows/arenas")
CKPT = os.path.join(W, "stage/evidence/capture_bannon_arenas.json")

LOGS = ["full_capture.log", "full_capture2.log",
        "full_capture3_presets.log", "full_capture3_themes.log",
        "full_capture3_envs.log", "full_capture3_checks.log",
        "capture_presets_v3.log", "capture_pit_v3.log",
        "reshoot_presets.log", "reshoot_themes.log", "reshoot_envs.log",
        "reshoot_checks.log", "final_all.log",
        "smoke_awe2k_v3.log", "smoke_awe2k_v3b.log",  # AWE evidence JPGs were shot by the v3 smoke runs
        "reshoot_envs_v31b.log", "final_all_v31.log"]  # v3.1 env re-shoot + final `all`
LOGS = [os.path.join(W, f) for f in LOGS if os.path.exists(os.path.join(W, f))]
LOGS.sort(key=os.path.getmtime)  # oldest first; newest [shot] wins

SHOT = re.compile(r'^\[shot\] (\S+) ok=true (\{.*\})\s*$')
best = {}   # name -> (info dict, log basename)
for path in LOGS:
    with open(path, errors="replace") as f:
        for line in f:
            m = SHOT.match(line.rstrip("\n"))
            if not m:
                continue
            try:
                info = json.loads(m.group(2))
            except json.JSONDecodeError:
                continue
            best[m.group(1)] = (info, os.path.basename(path))

ckpt = json.load(open(CKPT))
shots = ckpt.get("shots", [])
missing, enriched = [], 0
for entry in shots:
    name = entry.get("name")
    if name in best:
        info, src = best[name]
        entry["preset"] = info.get("preset")
        entry["reskin"] = info.get("reskin")
        entry["counts"] = info.get("counts")
        entry["shotSource"] = src
        enriched += 1
    else:
        missing.append(name)

ckpt["reconstructed"] = {
    "method": "final `all` pass structure (50 entries) + per-shot preset/reskin/counts "
              "from the newest [shot] line per shot name across run logs; checkpoint "
              "JSON files were NOT trusted (concurrent-write contamination).",
    "sources": [os.path.basename(p) for p in LOGS],
    "enriched": enriched,
    "missing": missing,
}
tmp = CKPT + ".tmp"
json.dump(ckpt, open(tmp, "w"), indent=1)
os.replace(tmp, CKPT)
print(f"shots={len(shots)} enriched={enriched} missing={missing}")
for name in missing:
    print("MISSING:", name)
