#!/usr/bin/env python3
"""WS5 reference-pack downloader: fetch picks, validate, normalize, manifest."""
import json, os, subprocess, hashlib, datetime, sys
from pathlib import Path
from PIL import Image
import io

BASE = Path.home() / "workspace" / "newer-models-round2"
REFS = BASE / "references"
PICKS = BASE / "ws5" / "picks4.json"
MAX_W = 1400
MAX_BYTES = 400 * 1024
UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36"

picks = json.load(open(PICKS))
manifest = []
failures = []
seen_hashes = {}
seen_urls = set()

for p in picks:
    slug, fname, url = p["slug"], p["file"], p["url"]
    if url in seen_urls:
        failures.append({"pick": f"{slug}/{fname}", "reason": "duplicate URL skipped"})
        continue
    seen_urls.add(url)
    dest_dir = REFS / slug
    dest_dir.mkdir(parents=True, exist_ok=True)
    tmp = dest_dir / (".tmp-" + fname)
    # curl fetch
    r = subprocess.run(
        ["curl", "-fsSL", "--connect-timeout", "15", "--max-time", "60",
         "-A", UA, "-H", "Accept: image/png,image/jpeg,image/gif,image/webp,image/*;q=0.5",
         "-H", "Referer: https://www.google.com/", "-o", str(tmp), url],
        capture_output=True, text=True)
    if r.returncode != 0 or not tmp.exists() or tmp.stat().st_size == 0:
        failures.append({"pick": f"{slug}/{fname}", "url": url,
                         "reason": f"curl failed rc={r.returncode} {r.stderr.strip()[:200]}"})
        if tmp.exists():
            tmp.unlink()
        continue
    raw = tmp.read_bytes()
    # validate + normalize with PIL
    try:
        img = Image.open(io.BytesIO(raw))
        img.load()
    except Exception as e:
        failures.append({"pick": f"{slug}/{fname}", "url": url, "reason": f"not a valid image: {e}"})
        tmp.unlink()
        continue
    w, h = img.size
    out_path = dest_dir / fname
    # normalize: JPEG, max width 1400, quality 82, if too big / not jpeg / too wide
    needs_convert = (len(raw) > MAX_BYTES or w > MAX_W or img.format not in ("JPEG",))
    if needs_convert:
        if img.mode in ("RGBA", "LA", "P"):
            img = img.convert("RGB")
        elif img.mode != "RGB":
            img = img.convert("RGB")
        if w > MAX_W:
            img = img.resize((MAX_W, int(h * MAX_W / w)), Image.LANCZOS)
            w, h = img.size
        buf = io.BytesIO()
        q = 82
        img.save(buf, "JPEG", quality=q, optimize=True)
        while len(buf.getvalue()) > MAX_BYTES and q > 55:
            q -= 10
            buf = io.BytesIO()
            img.save(buf, "JPEG", quality=q, optimize=True)
        data = buf.getvalue()
        out_path = dest_dir / (Path(fname).stem + ".jpg")
    else:
        data = raw
        # keep original extension if not jpg
        ext = {"JPEG": ".jpg", "PNG": ".png", "WEBP": ".webp", "GIF": ".gif"}.get(img.format, ".jpg")
        out_path = dest_dir / (Path(fname).stem + ext)
    hsh = hashlib.sha256(data).hexdigest()
    if hsh in seen_hashes:
        failures.append({"pick": f"{slug}/{fname}", "url": url,
                         "reason": f"duplicate content of {seen_hashes[hsh]}"})
        tmp.unlink()
        continue
    seen_hashes[hsh] = str(out_path.relative_to(REFS))
    out_path.write_bytes(data)
    tmp.unlink()
    manifest.append({
        "wrestler": p["wrestler"],
        "slug": slug,
        "file": f"references/{slug}/{out_path.name}",
        "source_url": url,
        "page_url": p.get("page", ""),
        "shows": p["shows"],
        "width": w,
        "height": h,
        "size_bytes": len(data),
        "sha256": hsh[:16],
        "downloaded_at": datetime.datetime.now(datetime.timezone.utc).isoformat(timespec="seconds"),
    })
    print(f"OK  {slug}/{out_path.name} {w}x{h} {len(data)//1024}KB")

old = json.load(open(REFS / "manifest.json")); old.extend(manifest); json.dump(old, open(REFS / "manifest.json", "w"), indent=2)
json.dump(failures, open(BASE / "ws5" / "failures4.json", "w"), indent=2)
total = sum(m["size_bytes"] for m in manifest)
print(f"\nDONE: {len(manifest)} images, {total/1024/1024:.1f} MB total, {len(failures)} failures")
for f in failures:
    print("FAIL", f)
