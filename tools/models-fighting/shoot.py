#!/usr/bin/env python3
"""Headless renders of ~/workspace/bannon-models-fighting/demo.html.

Serves ~/workspace on 127.0.0.1:8902, loads the demo in headless Chromium
(via the bannon-rings-6-8 .venv Playwright), seeks to requested frames and
screenshots 1280x720. Usage:
  shoot.py bind                       -> bind-pose still
  shoot.py cdg                        -> CDG key frames (60,175,190,207,224,250,345)
  shoot.py clip <HASH> <f1,f2,...>    -> arbitrary clip frames
  shoot.py seq <HASH> <every> <outdir> -> frame sequence for video
"""
import sys, os, json, time
BASE = os.path.expanduser("~/workspace")
OUT = os.path.join(BASE, "bannon-models-fighting/renders")
os.makedirs(OUT, exist_ok=True)

def serve():
    import http.server, threading, functools
    h = functools.partial(http.server.SimpleHTTPRequestHandler, directory=BASE)
    srv = http.server.ThreadingHTTPServer(("127.0.0.1", 8902), h)
    threading.Thread(target=srv.serve_forever, daemon=True).start()
    return srv

def main():
    from playwright.sync_api import sync_playwright
    mode = sys.argv[1] if len(sys.argv) > 1 else "cdg"
    serve()
    with sync_playwright() as p:
        browser = p.chromium.launch(args=["--no-sandbox", "--disable-gpu-sandbox",
            "--use-angle=swiftshader", "--enable-unsafe-swiftshader", "--disable-dev-shm-usage"])
        page = browser.new_page(viewport={"width": 1280, "height": 720})
        errors = []
        page.on("console", lambda m: print("CONSOLE", m.type, m.text[:300]) if m.type in ("error", "warning") else None)
        page.on("pageerror", lambda e: (print("PAGEERROR", str(e)[:400]), errors.append(str(e))))
        def goto(url):
            page.goto(url)
            try:
                page.wait_for_function("document.title==='READY'", timeout=120000)
            except Exception as e:
                print("TIMEOUT", url, "title=", page.title()); raise
            print("STATE", page.evaluate("window.__demo.state()"))
        def shot(name):
            out = os.path.join(OUT, name)
            page.screenshot(path=out, timeout=120000)
            print(f"SHOT {name} {os.path.getsize(out)} bytes")
            return out
        def setframe(f):
            page.evaluate(f"window.__demo.renderFrame({f})")
            # force the GPU pipeline to flush: a canvas readback only returns
            # once the frame is actually rasterised (swiftshader is slow)
            page.evaluate("()=>document.getElementById('view').toDataURL().length")
            page.wait_for_timeout(1000)
        if mode == "bind":
            goto("http://127.0.0.1:8902/bannon-models-fighting/demo.html?bind=1&shot=1")
            shot("bind_pose.png")
        elif mode == "cdg":
            goto("http://127.0.0.1:8902/bannon-models-fighting/demo.html?clip=3F4D42E950B75DE4&frame=60&shot=1")
            for f in [60, 175, 190, 207, 224, 250, 345]:
                setframe(f)
                shot(f"cdg2_f{f}.png")
        elif mode == "clip":
            h, frames = sys.argv[2], [int(x) for x in sys.argv[3].split(",")]
            goto(f"http://127.0.0.1:8902/bannon-models-fighting/demo.html?clip={h}&frame={frames[0]}&shot=1")
            for f in frames:
                setframe(f)
                shot(f"{h[:8]}_f{f}.png")
        elif mode == "seq":
            h, every, outdir = sys.argv[2], int(sys.argv[3]), sys.argv[4]
            os.makedirs(outdir, exist_ok=True)
            goto(f"http://127.0.0.1:8902/bannon-models-fighting/demo.html?clip={h}&frame=0&shot=1")
            n = page.evaluate("window.__demo.state().clipA ? 346 : 0")
            meta = json.load(open(os.path.join(BASE, "bannon-models-fighting/clips.json")))
            n = next(c["frames"] for c in meta["clips"] if c["hash"] == h)
            for f in range(0, n, every):
                setframe(f)
                page.screenshot(path=os.path.join(outdir, f"f{f:04d}.png"))
            print(f"SEQ {h} {len(range(0,n,every))} frames -> {outdir}")
        browser.close()
        print("ERRORS:", errors)

if __name__ == "__main__":
    main()
