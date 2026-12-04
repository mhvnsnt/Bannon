#!/usr/bin/env python3
"""Screenshot just the two 3D panels (element screenshots)."""
import os, sys, threading, http.server, functools
from playwright.sync_api import sync_playwright
WORK = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(WORK, "shots")
os.makedirs(OUT, exist_ok=True)
DEFAULTS = [("gore", 0, "34"), ("gore", 12, "34"), ("gore", 26, "34"),
            ("gore", 50, "34"), ("gore", 100, "34"),
            ("gore", 12, "side"), ("gore", 26, "front"),
            ("chokeslam", 50, "34"), ("deadlift_german", 50, "34")]
def parse_args(argv):
    if len(argv) < 4: return DEFAULTS
    return [(argv[i], int(argv[i+1]), argv[i+2]) for i in range(1, len(argv), 3)]
class Quiet(http.server.SimpleHTTPRequestHandler):
    def log_message(self, *a): pass
def main():
    shots = parse_args(sys.argv)
    handler = functools.partial(Quiet, directory=WORK)
    httpd = http.server.ThreadingHTTPServer(("127.0.0.1", 0), handler)
    port = httpd.server_address[1]
    threading.Thread(target=httpd.serve_forever, daemon=True).start()
    with sync_playwright() as p:
        b = p.chromium.launch(args=["--no-sandbox", "--use-gl=swiftshader", "--enable-unsafe-swiftshader", "--disable-dev-shm-usage"])
        pg = b.new_page(viewport={"width": 1500, "height": 1100})
        errs = []
        pg.on("pageerror", lambda e: errs.append(str(e)))
        for move, pct, view in shots:
            ok = False
            for attempt in range(3):
                try:
                    pg.goto(f"http://127.0.0.1:{port}/index.html?move={move}&pct={pct}&view={view}", timeout=90000, wait_until="domcontentloaded")
                    pg.wait_for_function("window.__viewer && document.getElementById('loadmsg').textContent.includes('loaded')", timeout=60000)
                    pg.wait_for_timeout(700)
                    for cid in ("cv2k", "cvban"):
                        el = pg.locator(f"#{cid}")
                        if el.is_visible():
                            el.screenshot(path=f"{OUT}/{move}_{pct}_{view}_{cid}.png")
                    print("shot", move, pct, view, "attempt", attempt + 1)
                    ok = True
                    break
                except Exception as e:
                    print(f"{move} {pct} {view}: attempt {attempt+1} failed: {type(e).__name__}")
            if not ok:
                print("FAILED", move, pct, view)
        if errs: print("PAGEERRORS:", errs[:5])
        b.close()
    httpd.shutdown()
if __name__ == "__main__":
    main()
