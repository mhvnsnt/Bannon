import sys, os, json
from playwright.sync_api import sync_playwright
BASE = os.path.expanduser("~/workspace/bannon-actual-arenas")
SCENES = ["raw2k","sd2k","wm","nxt","ringkit","ringmat","barricade","titantron","bannonring","sixsided"]
VIEWS = ["wide","close"]
EXTRA = {"raw2k":["inside","inside2"],"sd2k":["inside","inside2"],"wm":["inside","inside2"],"nxt":["inside","inside2"]}
only = sys.argv[1:] or None
with sync_playwright() as p:
    browser = p.chromium.launch(
        args=["--no-sandbox","--disable-gpu-sandbox","--use-angle=swiftshader","--enable-unsafe-swiftshader","--disable-dev-shm-usage"])
    page = browser.new_page(viewport={"width":1280,"height":720})
    errors=[]
    page.on("console", lambda m: print("CONSOLE", m.type, m.text[:300]) if m.type in ("error","warning") else None)
    page.on("pageerror", lambda e: print("PAGEERROR", str(e)[:300]))
    for sc in SCENES:
        if only and sc not in only: continue
        for v in VIEWS + EXTRA.get(sc, []):
            url = f"http://127.0.0.1:8901/render.html?scene={sc}&view={v}"
            page.goto(url)
            try:
                page.wait_for_function("document.title.startsWith('READY')", timeout=90000)
            except Exception as e:
                print("TIMEOUT/FAIL", sc, v, page.title()); errors.append((sc,v,page.title())); continue
            tris = page.evaluate("window.__tris")
            out = f"{BASE}/renders/{sc}_{v}.png"
            page.screenshot(path=out)
            print(f"SHOT {sc} {v} tris~{int(tris)} -> {out} {os.path.getsize(out)} bytes")
    browser.close()
    print("ERRORS:", errors)
