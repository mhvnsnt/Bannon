import json, glob

seen = {}
for f in sorted(glob.glob("raw/pwm_*.json")):
    term = f[8:-5]
    d = json.load(open(f))
    for it in d.get("data", []):
        if it.get("id") not in seen:
            seen[it["id"]] = it; seen[it["id"]]["_terms"]=[term]
        else:
            seen[it["id"]]["_terms"].append(term)

def show(v):
    print(f"--- id={v.get('id')} | {v.get('title')} | game={v.get('game')} | cat={v.get('category')} | {str(v.get('date'))[:10]} | dl={v.get('downloads')}")
    print(f"    url={v.get('url')}")
    d=(v.get("description") or "").strip()
    if d: print(f"    desc={d[:250]!r}")

print("=== ALL 'backport' results ===")
for v in sorted(seen.values(), key=lambda x: str(x.get("date") or ""), reverse=True):
    if "backport" in v["_terms"]:
        show(v)

print("\n=== 'bakedfile' results ===")
for v in sorted(seen.values(), key=lambda x: str(x.get("date") or ""), reverse=True):
    if "bakedfile" in v["_terms"]:
        show(v)

print("\n=== 'ripped' results (2K26-relevant only) ===")
for v in sorted(seen.values(), key=lambda x: str(x.get("date") or ""), reverse=True):
    if "ripped" in v["_terms"] and ("2k26" in (v.get("title") or "").lower() or (v.get("game") or "").lower()=="wwe 2k26"):
        show(v)

print("\n=== 'extracted' results (2K26 game or 2k26 in title) ===")
for v in sorted(seen.values(), key=lambda x: str(x.get("date") or ""), reverse=True):
    if "extracted" in v["_terms"] and ("2k26" in (v.get("title") or "").lower() or (v.get("game") or "").lower()=="wwe 2k26"):
        show(v)

print("\n=== 'stock' results ===")
for v in sorted(seen.values(), key=lambda x: str(x.get("date") or ""), reverse=True):
    if "stock" in v["_terms"]:
        show(v)

print("\n=== 'baseModel' results for 2K26 game ===")
for v in sorted(seen.values(), key=lambda x: str(x.get("date") or ""), reverse=True):
    if "baseModel" in v["_terms"] and (v.get("game") or "").lower()=="wwe 2k26":
        show(v)
