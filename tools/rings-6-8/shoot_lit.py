"""Shoot production-lit renders for every arenaRig scene (see
bannon-arenas-lighting-build.md). 1280x720, swiftshader, port 8903.
Output: renders/<scene>_<view>_lit.png. Only scenes in ARENA_RIGS are shot;
Gap-5 (netfed/proving_ground/sandlot) are spec-only and have no scene."""
import sys, os
from playwright.sync_api import sync_playwright
BASE = os.path.expanduser("~/workspace/bannon-rings-6-8")
RINGS = ["shinobi_arena", "shinobi_ring", "tna_lucha", "lucha_ring", "six_aaa",
         "six_impact", "six_bannon", "eight_ring", "eight_cage", "octagon",
         "faceclub_ring", "faceclub_arena", "ringkit", "bannonring"]
STADIUMS = ["raw2k", "sd2k", "wm", "nxt", "bannon_stadium"]
only = sys.argv[1:] or None
jobs = []
for sc in RINGS:
    if only and sc not in only:
        continue
    jobs += [(sc, "wide"), (sc, "close")]
for sc in STADIUMS:
    if only and sc not in only:
        continue
    jobs += [(sc, "wide")]
    if sc in ("raw2k", "sd2k", "wm", "nxt", "bannon_stadium"):
        jobs += [(sc, "inside")]
with sync_playwright() as p:
    browser = p.chromium.launch(
        args=["--no-sandbox", "--disable-gpu-sandbox", "--use-angle=swiftshader",
              "--enable-unsafe-swiftshader", "--disable-dev-shm-usage"])
    page = browser.new_page(viewport={"width": 1280, "height": 720})
    errors = []
    page.on("console", lambda m: print("CONSOLE", m.type, m.text[:300]) if m.type in ("error", "warning") else None)
    page.on("pageerror", lambda e: print("PAGEERROR", str(e)[:300]))
    for sc, v in jobs:
        url = f"http://127.0.0.1:8903/render.html?scene={sc}&view={v}"
        page.goto(url)
        try:
            page.wait_for_function("document.title.startsWith('READY')", timeout=120000)
        except Exception:
            print("TIMEOUT/FAIL", sc, v, page.title()); errors.append((sc, v, page.title())); continue
        tris = page.evaluate("window.__tris")
        out = f"{BASE}/renders/{sc}_{v}_lit.png"
        page.screenshot(path=out, timeout=120000)
        print(f"SHOT {sc} {v} tris~{int(tris)} -> {out} {os.path.getsize(out)} bytes")
    browser.close()
    print("ERRORS:", errors)
