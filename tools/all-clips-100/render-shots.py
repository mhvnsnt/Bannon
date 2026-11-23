#!/usr/bin/env python3
"""Render proof stills for Bannon mod-pack clips with Playwright + Chromium.

Serves ~/workspace over HTTP (file:// cannot fetch the GLBs/clips), loads
render-proof.html with query params for one frame, waits for
window.__rendered, and screenshots to renders/<name>.png.

Usage:
  python3 render-shots.py <shot-list.json>
  python3 render-shots.py --one cdg-f000 --params "frame=0&cam=wide"
Shot list JSON: [{"name": "...", "params": "clip=...&frame=...&..."}]
"""
import json, os, subprocess, sys, time, urllib.request
from pathlib import Path

WS = Path.home() / "workspace"
OUT = WS / "bannon-all-clips-100" / "renders"
PORT = 8765
BASE = f"http://127.0.0.1:{PORT}/bannon-all-clips-100/render-proof.html"

def wait_server(timeout=20):
    t0 = time.time()
    while time.time() - t0 < timeout:
        try:
            urllib.request.urlopen(f"http://127.0.0.1:{PORT}/", timeout=2)
            return True
        except Exception:
            time.sleep(0.3)
    return False

def main():
    shots = None
    if len(sys.argv) >= 3 and sys.argv[1] == "--one":
        shots = [{"name": sys.argv[2], "params": sys.argv[3]}]
    elif len(sys.argv) >= 2:
        shots = json.load(open(sys.argv[1]))
    else:
        print(__doc__); sys.exit(2)
    OUT.mkdir(parents=True, exist_ok=True)
    srv = subprocess.Popen([sys.executable, "-m", "http.server", str(PORT)],
                           cwd=str(WS), stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    try:
        assert wait_server(), "http server did not come up"
        from playwright.sync_api import sync_playwright
        with sync_playwright() as p:
            browser = p.chromium.launch(args=["--use-gl=swiftshader", "--enable-unsafe-swiftshader"])
            page = browser.new_page(viewport={"width": 1280, "height": 720})
            for shot in shots:
                url = BASE + "?" + shot["params"]
                page.goto(url)
                try:
                    page.wait_for_function("window.__rendered === true", timeout=60000)
                except Exception:
                    status = page.evaluate("window.__status")
                    print(f"FAIL {shot['name']}: {status}")
                    continue
                status = page.evaluate("window.__status")
                path = OUT / (shot["name"] + ".png")
                page.screenshot(path=str(path))
                print(f"OK {shot['name']}: {status} -> {path}")
            browser.close()
    finally:
        srv.terminate()

if __name__ == "__main__":
    main()
