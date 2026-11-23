import json, sys, urllib.request, urllib.parse

TOKEN = "5b9c67439c74afa50637ebeb8360d21e49a49cc2277dec657ebe8dd1c47f45e6"
BASE = "https://api.prowrestlingmods.io/api/data/2km_uploads"

def q(params):
    url = BASE + "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(url, headers={"X-API-Token": TOKEN, "User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)

if __name__ == "__main__":
    term = sys.argv[1]
    per_page = int(sys.argv[2]) if len(sys.argv) > 2 else 50
    data = q({"search": term, "approved": 1, "per_page": per_page})
    items = data.get("data", data if isinstance(data, list) else [])
    print(f"TOTAL: {data.get('total', len(items))}  term={term!r}")
    for it in items:
        print(json.dumps({
            "id": it.get("id"), "title": it.get("title"), "game": it.get("game"),
            "category": it.get("category"), "owner": it.get("owner"),
            "date": it.get("date"), "downloads": it.get("downloads"),
            "token": it.get("token"), "url": it.get("url"),
        }, ensure_ascii=False))
