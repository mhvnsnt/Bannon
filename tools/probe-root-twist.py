#!/usr/bin/env python3
"""Numeric root-motion + twist-driver probe for the CDG demo (item 2).
Loads demo.html?clip=3F4D42E950B75DE4 in headless Chromium, steps frames,
records attacker/receiver group positions and twist helper quats."""
from playwright.sync_api import sync_playwright
import json
import numpy as np

with sync_playwright() as p:
    b = p.chromium.launch(args=["--no-sandbox", "--disable-gpu-sandbox",
                                "--use-angle=swiftshader", "--enable-unsafe-swiftshader",
                                "--disable-dev-shm-usage"])
    pg = b.new_page(viewport={"width": 1280, "height": 720})
    errs = []
    pg.on("pageerror", lambda e: errs.append(str(e)))
    pg.goto("http://127.0.0.1:8917/bannon-models-fighting/demo.html?clip=3F4D42E950B75DE4&frame=0&shot=1")
    pg.wait_for_function("document.title==='READY'", timeout=180000)
    print("MODE vector:", pg.evaluate("window.__demo.vectorMode()"))
    print("HELPERS keys:", pg.evaluate("Object.keys(window.__demo.helpers())"))
    frames = [0, 60, 120, 174, 175, 176, 190, 207, 224, 225, 226, 250, 300, 345]
    out = {}
    for f in frames:
        pg.evaluate(f"window.__demo.renderFrame({f})")
        pg.evaluate("()=>document.getElementById('view').toDataURL().length")
        st = pg.evaluate("window.__demo.state()")
        h = pg.evaluate("window.__demo.helpers()")
        out[f] = {"attGroup": st["attackerGroup"], "recGroup": st["receiverGroup"], "helpers": h}
        print(f"f{f}: att={st['attackerGroup']} rec={st['receiverGroup']}")
    pts = np.array([out[f]["attGroup"] for f in frames])
    seg = np.linalg.norm(np.diff(pts, axis=0), axis=1)
    print("attacker group step sizes between sampled frames (m):", [round(float(x), 3) for x in seg])
    print("total sampled path:", round(float(seg.sum()), 2), "m")
    for f in (207, 224):
        print(f"f{f} helpers:", json.dumps(out[f]["helpers"])[:600])
    print("ERRORS:", errs)
    b.close()
