import json, glob, collections

seen = {}
for f in sorted(glob.glob("raw/pwm_*.json")):
    term = f[8:-5]
    d = json.load(open(f))
    for it in d.get("data", []):
        key = it.get("id")
        if key not in seen:
            seen[key] = it
            seen[key]["_terms"] = [term]
        else:
            seen[key]["_terms"].append(term)

print(f"unique mods across searches: {len(seen)}")
print("games:", collections.Counter((v.get("game") or "?") for v in seen.values()))
print("categories:", collections.Counter((v.get("category") or "?") for v in seen.values()))
# 2K26 items
k26 = [v for v in seen.values() if (v.get("game") or "").lower() == "wwe 2k26"]
print(f"\n2K26-game items: {len(k26)}")
for v in sorted(k26, key=lambda x: x.get("date") or "", reverse=True):
    print(f"  {v.get('date','')[:10]} | {v.get('title')} | {v.get('category')} | dl={v.get('downloads')} | id={v.get('id')} | terms={','.join(v['_terms'])}")
