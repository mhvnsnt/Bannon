import re, urllib.request, json, sys, os
UA = {"User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/120 Safari/537.36"}
def fetch(fid):
    url = f"https://drive.google.com/embeddedfolderview?id={fid}#list"
    req = urllib.request.Request(url, headers=UA)
    return urllib.request.urlopen(req, timeout=60).read().decode("utf-8", "ignore")
def parse(html):
    entries = re.findall(r'flip-entry[^>]*>.*?(?:/file/d/([A-Za-z0-9_-]+)|/folders/([A-Za-z0-9_-]+))', html, re.S)
    names = re.findall(r'flip-entry[^>]*>.*?<div[^>]*class="[^"]*flip-entry-title[^"]*"[^>]*>([^<]+)<', html, re.S)
    out = []
    for (fid, did), nm in zip(entries, names):
        out.append({"id": fid or did, "name": nm.strip().replace("&#39;", "'"), "type": "file" if fid else "folder"})
    return out
def walk(fid, path, depth=0):
    try:
        items = parse(fetch(fid))
    except Exception as e:
        print(f"ERR {path}: {e}")
        return []
    res = []
    for it in items:
        p = f"{path}/{it['name']}"
        if it["type"] == "file":
            res.append({"id": it["id"], "path": p})
        elif depth < 2:
            res.extend(walk(it["id"], p, depth + 1))
    return res
targets = {
    "B4G_RAZOR_PACK_2K19": "1bVmiJUUjhzj5wie0yTdPrRj145LKMhrt",
    "NASH_1999_2K19": "1Ao34vu3q_9jmqR6L2rU4jcyEdcMJZJFr",
}
all_files = {}
for label, fid in targets.items():
    files = walk(fid, label)
    all_files[label] = files
    print(f"{label}: {len(files)} files")
    for f in files:
        print(f"  {f['id']}  {f['path']}")
json.dump(all_files, open(os.path.join(os.path.dirname(__file__), "drive_folders.json"), "w"), indent=1)
