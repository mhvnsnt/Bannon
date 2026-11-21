#!/usr/bin/env python3
"""Screenshot the v2 viewer in headless Chromium (Playwright).

Serves the workdir over http (so fetch works) and captures the two 3D
panels for chosen (move, pct, view) combos. Usage:
  shot_viewer.py [move pct view ...]  (triples; default: gore phases)
Output: shots/<move>_<pct>_<view>.png + full-page shots.
"""
import os, sys, threading, http.server, functools
from playwright.sync_api import sync_playwright

WORK = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(WORK, "shots")
os.makedirs(OUT, exist_ok=True)

DEFAULTS = [
    ("gore", 0, "34"), ("gore", 12, "34"), ("gore", 26, "34"),
    ("gore", 50, "34"), ("gore", 100, "34"),
    ("gore", 12, "side"), ("gore", 26, "front"),
    ("chokeslam", 50, "34"), ("deadlift_german", 50, "34"),
]

def parse_args(argv):
    if len(argv) < 4:
        return DEFAULTS
    out = []
    for i in range(1, len(argv), 3):
        out.append((argv[i], int(argv[i+1]), argv[i+2]))
    return out

class Quiet(http.server.SimpleHTTPRequestHandler):
    def log_message(self, *a):
        pass

def main():
    shots = parse_args(sys.argv)
    handler = functools.partial(Quiet, directory=WORK)
    httpd = http.server.ThreadingHTTPServer(("127.0.0.1", 0), handler)
    port = httpd.server_address[1]
    threading.Thread(target=httpd.serve_forever, daemon=True).start()
    print("serving", WORK, "on", port)
    with sync_playwright() as p:
        b = p.chromium.launch(args=["--no-sandbox", "--use-gl=swiftshader",
                                    "--enable-unsafe-swiftshader"])
        pg = b.new_page(viewport={"width": 1500, "height": 1100})
        errors = []
        pg.on("pageerror", lambda e: errors.append(str(e)))
        pg.on("console", lambda m: errors.append("console." + m.type + ": " + m.text)
              if m.type in ("error", "warning") else None)
        for move, pct, view in shots:
            pg.goto(f"http://127.0.0.1:{port}/index.html?move={move}&pct={pct}&view={view}")
            try:
                pg.wait_for_function(
                    "window.__viewer && document.getElementById('loadmsg').textContent.includes('loaded')",
                    timeout=30000)
            except Exception as e:
                print(f"{move} {pct} {view}: MODEL LOAD TIMEOUT: {e}")
                print("  loadmsg:", pg.evaluate("document.getElementById('loadmsg').textContent"))
                continue
            pg.wait_for_timeout(800)  # let the pose settle + render
            fn = f"{OUT}/{move}_{pct}_{view}.png"
            pg.screenshot(path=fn)
            print("shot", fn)
        if errors:
            print("\nPAGE ERRORS/WARNINGS:")
            for e in errors[:20]:
                print(" ", e[:300])
        b.close()
    httpd.shutdown()

if __name__ == "__main__":
    main()
