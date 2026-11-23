import re, urllib.request, sys
UA = {"User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/120 Safari/537.36"}
def lst(fid, label):
    url = f"https://drive.google.com/embeddedfolderview?id={fid}#list"
    req = urllib.request.Request(url, headers=UA)
    html = urllib.request.urlopen(req, timeout=60).read().decode("utf-8", "ignore")
    out = []
    for f, name in re.findall(r'/file/d/([A-Za-z0-9_-]+)[^>]*>([^<]+)<', html):
        out.append((f, name.strip()))
    seen, res = set(), []
    for f, n in out:
        if f not in seen:
            seen.add(f); res.append((f, n))
    print(f"{label}: {len(res)} files")
    for f, n in res:
        print(f"  {f}  {n}")
lst("1bVmiJUUjhzj5wie0yTdPrRj145LKMhrt", "B4G RAZOR PACK 2K19")
lst("1Ao34vu3q_9jmqR6L2rU4jcyEdcMJZJFr", "NASH 1999 2K19")
