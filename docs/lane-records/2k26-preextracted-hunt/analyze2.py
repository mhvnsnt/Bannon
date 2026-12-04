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
    print(f"--- id={v.get('id')} | {v.get('title')} | game={v.get('game')} | cat={v.get('category')} | {v.get('date','')[:10]} | dl={v.get('downloads')} | terms={','.join(v['_terms'])}")
    print(f"    url={v.get('url')}")
    desc = (v.get("description") or "").strip()
    if desc:
        print(f"    desc={desc[:400]!r}")

print("=== A. '2K26' in title but game is NOT 2K26 (port OUT of 2K26?) ===")
for v in sorted(seen.values(), key=lambda x: x.get("date") or "", reverse=True):
    t = (v.get("title") or "").lower()
    g = (v.get("game") or "").lower()
    if "2k26" in t and g != "wwe 2k26":
        show(v)

print("\n=== B. 'Complete Port' / 'port pack' / 'WAYS DEAD' ===")
for v in sorted(seen.values(), key=lambda x: x.get("date") or "", reverse=True):
    if any(x in v["_terms"] for x in ("Complete_Port","port_pack")) or "ways dead" in (v.get("title") or "").lower():
        show(v)
