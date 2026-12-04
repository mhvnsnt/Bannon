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

def show(v, desc=False):
    print(f"--- id={v.get('id')} | {v.get('title')} | game={v.get('game')} | cat={v.get('category')} | {str(v.get('date'))[:10]} | dl={v.get('downloads')}")
    print(f"    url={v.get('url')}")
    if desc:
        d=(v.get("description") or "").strip()
        if d: print(f"    desc={d[:300]!r}")

print("=== 'from 2k26' / '2k26 to' / 'ported to 25' / 'ported to 2k25' / '26 port' / 'dump' / '2k26 update' / '2K26 Pack' ===")
want = {"from_2k26","2k26_to","ported_to_25","ported_to_2k25","26_port","dump","2k26_update","2K26_Pack"}
for v in sorted(seen.values(), key=lambda x: str(x.get("date") or ""), reverse=True):
    if any(t in want for t in v["_terms"]):
        show(v)

print("\n=== 'mcd' search results ===")
for v in sorted(seen.values(), key=lambda x: str(x.get("date") or ""), reverse=True):
    if "mcd" in v["_terms"]:
        show(v)

print("\n=== 'jsfb' search results ===")
for v in sorted(seen.values(), key=lambda x: str(x.get("date") or ""), reverse=True):
    if "jsfb" in v["_terms"]:
        show(v)
