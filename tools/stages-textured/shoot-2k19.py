#!/usr/bin/env python3
"""Render the 8 textured 2K19 arena GLBs (glb-arena-textured/) with Playwright.
1280x720, swiftshader, viewer-2k19/render.html served on port 8905.
Views: wide + close for all 8; inside for the 3 stadiums."""
import sys, os
from playwright.sync_api import sync_playwright

BASE = os.path.expanduser("~/workspace/bannon-stages-textured")
OUT = os.path.join(BASE, "renders-2k19")
SCENES = ["arstadium00029", "arstadium00022", "arstadium00011",
          "arentrance00105", "arentrance00018", "arfloor00062",
          "arceilinglight00007", "arledapron05"]
INSIDE = {"arstadium00029", "arstadium00022", "arstadium00011"}
only = sys.argv[1:] or None

with sync_playwright() as p:
    browser = p.chromium.launch(
        args=["--no-sandbox", "--disable-gpu-sandbox", "--use-angle=swiftshader",
              "--enable-unsafe-swiftshader", "--disable-dev-shm-usage"])
    page = browser.new_page(viewport={"width": 1280, "height": 720})
    errors = []
    page.on("console", lambda m: print("CONSOLE", m.type, m.text[:300])
            if m.type in ("error", "warning") else None)
    page.on("pageerror", lambda e: print("PAGEERROR", str(e)[:300]))
    for sc in SCENES:
        if only and sc not in only:
            continue
        views = ["wide", "close"] + (["inside"] if sc in INSIDE else [])
        for v in views:
            url = f"http://127.0.0.1:8905/render.html?scene={sc}&view={v}"
            page.goto(url)
            try:
                page.wait_for_function("document.title.startsWith('READY')",
                                       timeout=120000)
            except Exception:
                print("TIMEOUT/FAIL", sc, v, page.title())
                errors.append((sc, v, page.title()))
                continue
            tris = page.evaluate("window.__tris")
            out = f"{OUT}/{sc}_{v}.png"
            page.screenshot(path=out)
            print(f"SHOT {sc} {v} tris~{int(tris)} -> {out} {os.path.getsize(out)} bytes")
    browser.close()
    print("ERRORS:", errors)
