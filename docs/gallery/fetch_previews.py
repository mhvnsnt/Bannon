#!/usr/bin/env python3
"""Fetch PWM listing preview images for the 71 gallery versions.

Sources, in order:
  1. Local PWM API dumps already on disk (ws3/raw owner dumps, ws7 pwm_*.json,
     koc2-newer-models pwm_search_raw.json).
  2. Live PWM API search (token re-fetched from homepage each run, never stored).
  3. Deep-dive previews already on disk (koc2-newer-models/deepdive_previews/).

Downloads preview1 (fallback preview2, preview3) into previews/<key>.<ext>.
Writes preview_manifest.json with per-version status.
"""
import glob, json, os, re, sys, time, urllib.parse, urllib.request

sys.path.insert(0, os.path.expanduser("~/workspace/koc2-newer-models"))
import pwm as pwm_mod

WD = os.path.expanduser("~/workspace/version-gallery")
PV = os.path.join(WD, "previews")
os.makedirs(PV, exist_ok=True)
UA = {"User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36"}

versions = json.load(open(os.path.join(WD, "versions.json")))

# ---- 1. scan local dumps for id -> previews -------------------------------
def walk(o, out):
    if isinstance(o, dict):
        if isinstance(o.get("id"), int) and ("preview1" in o or "preview2" in o):
            out[o["id"]] = o
        for v in o.values():
            walk(v, out)
    elif isinstance(o, list):
        for v in o:
            walk(v, out)

by_id = {}
dump_files = (
    glob.glob(os.path.expanduser("~/workspace/newer-models-round2/ws3/raw/*.json"))
    + glob.glob(os.path.expanduser("~/workspace/newer-models-round2/ws7/pwm_*.json"))
    + glob.glob(os.path.expanduser("~/workspace/koc2-newer-models/pwm_search_raw.json"))
    + glob.glob(os.path.expanduser("~/workspace/koc2-newer-models/deepdive_raw.json"))
)
for f in dump_files:
    try:
        walk(json.load(open(f)), by_id)
    except Exception as e:
        print("dump skip", f, e)
print("records in local dumps:", len(by_id))

# deep-dive previews already on disk (keyed by pwm id from filename)
DD = os.path.expanduser("~/workspace/koc2-newer-models/deepdive_previews")
dd_by_id = {}
for f in glob.glob(os.path.join(DD, "*")):
    m = re.search(r"_(\d{4,5})_preview", os.path.basename(f))
    if m:
        dd_by_id.setdefault(int(m.group(1)), []).append(f)

def extract_items(res):
    if isinstance(res, list):
        return res
    if isinstance(res, dict):
        d = res.get("data", res)
        if isinstance(d, dict):
            return d.get("data") or d.get("uploads") or []
        if isinstance(d, list):
            return d
    return []

token = None
def api_search(q, per_page=25):
    global token
    if token is None:
        token = pwm_mod.get_token()
    return extract_items(pwm_mod.search(q, per_page=per_page, token=token))

def download(url, dest):
    # quote path spaces etc., keep scheme/host intact
    parts = urllib.parse.urlsplit(url)
    path = urllib.parse.quote(parts.path, safe="/")
    q = ("?" + urllib.parse.quote(parts.query, safe="=&")) if parts.query else ""
    u = urllib.parse.urlunsplit((parts.scheme, parts.netloc, path, q, ""))
    req = urllib.request.Request(u, headers=UA)
    with urllib.request.urlopen(req, timeout=60) as r:
        data = r.read()
    if len(data) < 5000:
        raise RuntimeError("too small: %d bytes" % len(data))
    with open(dest, "wb") as f:
        f.write(data)
    return len(data)

manifest = {}
for v in versions:
    key = v["key"]
    rec = by_id.get(v["pwm_id"]) if v.get("pwm_id") else None
    source = None
    if rec is None and v.get("pwm_id"):
        # live search by version title, match id
        for q in (v["version"], v["person"]):
            try:
                for it in api_search(q, per_page=25):
                    if it.get("id") == v["pwm_id"]:
                        rec = it
                        break
                time.sleep(0.3)
            except Exception as e:
                print(key, "search err", q, e)
            if rec:
                break
        source = "api-search"
    elif rec is not None:
        source = "local-dump"
    if rec is None and not v.get("pwm_id"):
        # unknown id: search by title + author, require game + owner match
        try:
            for it in api_search(v["version"], per_page=25):
                if (it.get("owner_name") or "").lower() == v["author"].lower() and v["game"].lower().replace("wwe ", "wwe ") in (it.get("game") or "").lower():
                    rec = it
                    v["pwm_id"] = it["id"]
                    break
            time.sleep(0.3)
        except Exception as e:
            print(key, "search err", e)
        source = "api-search-noid"
    if rec is None:
        # last resort: deep-dive previews on disk
        dd = dd_by_id.get(v.get("pwm_id") or -1)
        if dd:
            import shutil
            ext = os.path.splitext(dd[0])[1].lower()
            dest = os.path.join(PV, key + ext)
            shutil.copyfile(dd[0], dest)
            manifest[key] = {"status": "ok", "source": "deepdive_previews", "file": os.path.basename(dest), "url": None, "pwm_id": v.get("pwm_id")}
            print(key, "OK via deepdive_previews")
            continue
        manifest[key] = {"status": "missing", "source": None, "file": None, "url": None, "pwm_id": v.get("pwm_id"), "reason": "no PWM record found"}
        print(key, "MISSING - no record")
        continue
    # pick first non-null preview
    url = rec.get("preview1") or rec.get("preview2") or rec.get("preview3")
    if not url:
        manifest[key] = {"status": "missing", "source": source, "file": None, "url": None, "pwm_id": rec.get("id"), "reason": "record has no previews"}
        print(key, "MISSING - no previews on record")
        continue
    ext = os.path.splitext(urllib.parse.urlsplit(url).path)[1].lower()
    if ext not in (".jpg", ".jpeg", ".png", ".webp"):
        ext = ".jpg"
    dest = os.path.join(PV, key + ext)
    try:
        n = download(url, dest)
        manifest[key] = {"status": "ok", "source": source, "file": os.path.basename(dest), "url": url, "pwm_id": rec.get("id"), "bytes": n, "title": rec.get("title")}
        print(key, "OK", n, "B via", source)
    except Exception as e:
        # try preview2/3
        ok = False
        for alt in (rec.get("preview2"), rec.get("preview3")):
            if not alt or alt == url:
                continue
            try:
                ext2 = os.path.splitext(urllib.parse.urlsplit(alt).path)[1].lower()
                if ext2 not in (".jpg", ".jpeg", ".png", ".webp"):
                    ext2 = ".jpg"
                dest2 = os.path.join(PV, key + ext2)
                n = download(alt, dest2)
                manifest[key] = {"status": "ok", "source": source + " (alt preview)", "file": os.path.basename(dest2), "url": alt, "pwm_id": rec.get("id"), "bytes": n, "title": rec.get("title")}
                print(key, "OK via alt preview", n, "B")
                ok = True
                break
            except Exception as e2:
                print(key, "alt failed", e2)
        if not ok:
            manifest[key] = {"status": "missing", "source": source, "file": None, "url": url, "pwm_id": rec.get("id"), "reason": "download failed: %s" % e}
            print(key, "MISSING - download failed", e)

json.dump({"versions": versions, "manifest": manifest}, open(os.path.join(WD, "preview_manifest.json"), "w"), indent=1)
ok = sum(1 for m in manifest.values() if m["status"] == "ok")
print("DONE: %d/%d ok" % (ok, len(versions)))
