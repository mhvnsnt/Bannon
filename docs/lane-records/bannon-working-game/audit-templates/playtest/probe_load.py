#!/usr/bin/env python3
"""Minimal load probe: how long does BANNON_v150.html take to reach DCL + templates?"""
import subprocess, sys, time
from pathlib import Path

HERE = Path(__file__).resolve().parent
SITE = HERE / "site"
PORT = 8766

def main():
    from playwright.sync_api import sync_playwright
    srv = subprocess.Popen([sys.executable, "-m", "http.server", str(PORT)],
                           cwd=str(SITE), stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    try:
        with sync_playwright() as pw:
            browser = pw.chromium.launch(headless=True, args=["--no-sandbox", "--use-gl=swiftshader"],
                                         executable_path="/home/hatch/.cache/ms-playwright/chromium-1187/chrome-linux/chrome")
            ctx = browser.new_context(viewport={"width": 412, "height": 915}, is_mobile=True, has_touch=True)
            page = ctx.new_page()
            errs = []
            page.on("pageerror", lambda e: errs.append(str(e)[:200]))
            t0 = time.time()
            page.goto(f"http://127.0.0.1:{PORT}/BANNON_v150.html", timeout=120000, wait_until="commit")
            print(f"[{time.time()-t0:6.1f}s] commit", flush=True)
            for i in range(120):
                time.sleep(5)
                try:
                    rs, tpl, hub = page.evaluate("""() => [document.readyState,
                        !!(window.BANNON_CAW_TEMPLATES && window.BANNON_CAW_TEMPLATES.all().length),
                        !!document.getElementById('btnHubCreationSuite')]""")
                except Exception as e:
                    print(f"[{time.time()-t0:6.1f}s] evaluate failed: {e}", flush=True)
                    continue
                print(f"[{time.time()-t0:6.1f}s] readyState={rs} templates={tpl} hubTile={hub}", flush=True)
                if rs == "complete" and tpl and hub:
                    break
            print("pageerrors:", errs[:5], flush=True)
            page.screenshot(path=str(HERE / "probe_boot.png"))
            browser.close()
    finally:
        srv.terminate()

if __name__ == "__main__":
    main()
