#!/usr/bin/env python3
"""Moveset recheck (canon-name keys) + missing-library-row hunt + 59/127 totals."""
import json, os, re

WORK = os.path.expanduser("~/workspace/bannon-roster-completeness")
P = os.path.join(WORK, "parsed")
b = json.load(open(os.path.join(P, "branches.json")))
ms = json.load(open(os.path.join(P, "modelsources.json")))
moveset_keys = set(json.load(open(os.path.join(P, "moveset_registry_keys.json"))))
audit = json.load(open(os.path.join(P, "audit.json")))

def snake(name):
    if not name:
        return None
    s = re.sub(r"[^A-Za-z0-9]+", "_", name).strip("_").upper()
    return re.sub(r"_+", "_", s)

print("=== MOVESET recheck (model key AND canon-name key) ===")
for key, a in audit.items():
    m = ms[a["branch"]].get(key, {})
    canon = m.get("canon_name") or a["canon"]
    cands = {key, snake(canon)}
    # also try the 'name' working label
    if m.get("name"):
        cands.add(snake(m["name"]))
    cands.discard(None)
    hits = sorted(c for c in cands if c in moveset_keys)
    print(f"{key:<18} canon={canon!r:<28} tried={sorted(cands)} -> {'HIT ' + str(hits) if hits else 'NO MOVESET'}")

print()
print("=== MISSING LIBRARY ROW per wave (URL-set diff vs web-upgrade) ===")
base_urls = set(e.get("url") for e in b["web-upgrade"]["dist"]["library"] if e.get("url"))
for br in ["pr198", "pr215", "pr216", "pr221", "pr222"]:
    urls = set(e.get("url") for e in b[br]["dist"]["library"] if e.get("url"))
    removed = sorted(base_urls - urls)
    added = sorted(urls - base_urls)
    print(f"{br}: added={len(added)} removed={len(removed)}")
    for u in removed:
        print(f"   REMOVED: {u}")
    # which removed URL belonged to which charKey in base?
    base_by_url = {e.get("url"): e for e in b["web-upgrade"]["dist"]["library"]}
    for u in removed:
        e = base_by_url.get(u, {})
        print(f"   removed row was: name={e.get('name')!r} charKey={e.get('charKey')!r}")

print()
print("=== 59 ROSTER totals (integration) ===")
rows59 = json.load(open(os.path.join(P, "roster59_coverage.json")))
print(f"defaults {sum(r['defaults'] for r in rows59)}/59, model_sources {sum(r['model_sources'] for r in rows59)}/59, "
      f"library {sum(r['library'] for r in rows59)}/59, moveset {sum(r['moveset'] for r in rows59)}/59")
print("No defaults row:", [r["key"] for r in rows59 if not r["defaults"]])
print("No model_sources:", [r["key"] for r in rows59 if not r["model_sources"]])
print("No library:", [r["key"] for r in rows59 if not r["library"]])
print("No moveset:", [r["key"] for r in rows59 if not r["moveset"]])

print()
print("=== 127 MOVESET-KEY coverage (integration) ===")
mc = json.load(open(os.path.join(P, "moveset_coverage.json")))
print(mc["counts"])
print("no-model keys:", mc["no_model"])
print("DONE")
