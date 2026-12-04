#!/usr/bin/env python3
"""Render Worker 2 replacement scenes, 1280x720 viewport, eye-check set."""
import os, sys
from playwright.sync_api import sync_playwright
BASE = os.path.expanduser("~/workspace/bannon-rings-6-8")
OUT = os.path.expanduser("~/workspace/bannon-real-2k26-replacements/renders")
os.makedirs(OUT, exist_ok=True)
SCENES = [("bannon2k", ["wide", "close", "top"]),
          ("tna_lucha", ["wide", "close", "top"]),
          ("ringkit", ["top"]),
          ("apron_bannon", ["wide"]),
          ("realchairs", ["wide", "close"]),
          ("realrig", ["wide"]),
          ("weapon_crowbar", ["wide"])]
only = sys.argv[1:] or None
with sync_playwright() as p:
    browser = p.chromium.launch(
        args=["--no-sandbox", "--disable-gpu-sandbox", "--use-angle=swiftshader",
              "--enable-unsafe-swiftshader", "--disable-dev-shm-usage"])
    page = browser.new_page(viewport={"width": 1280, "height": 720})
    errors = []
    page.on("console", lambda m: print("CONSOLE", m.type, m.text[:300]) if m.type in ("error", "warning") else None)
    page.on("pageerror", lambda e: print("PAGEERROR", str(e)[:300]))
    for sc, views in SCENES:
        if only and sc not in only:
            continue
        for v in views:
            url = f"http://127.0.0.1:8903/render.html?scene={sc}&view={v}"
            page.goto(url)
            try:
                page.wait_for_function("document.title.startsWith('READY')", timeout=90000)
            except Exception:
                print("TIMEOUT/FAIL", sc, v, page.title()); errors.append((sc, v, page.title())); continue
            tris = page.evaluate("window.__tris")
            out = f"{OUT}/{sc}_{v}.png"
            page.screenshot(path=out, timeout=120000)
            from PIL import Image
            im = Image.open(out)
            print(f"SHOT {sc} {v} tris~{int(tris)} size={im.size} -> {out} {os.path.getsize(out)} bytes")
    browser.close()
    print("ERRORS:", errors)
