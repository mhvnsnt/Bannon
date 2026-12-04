#!/usr/bin/env python3
"""Headless render driver for bannon-modded-move-packs/demo.html shot mode.

Usage: render_shots.py <shots.json> <outdir>
shots.json: [{"name": "...", "url": "http://127.0.0.1:PORT/bannon-modded-move-packs/demo.html?shot=1&..."}, ...]
Each shot waits for window.__rendered === true (or timeout), screenshots 1280x720,
prints name + window.__status. Resilient: up to 3 attempts per shot with backoff;
a failed shot is recorded as FAILED and the run continues (the local http servers
wedge intermittently under load with net::ERR_EMPTY_RESPONSE, then recover).
"""
import json, sys, time
from playwright.sync_api import sync_playwright

shots = json.load(open(sys.argv[1]))
outdir = sys.argv[2]

def try_shot(pg, s):
    pg.goto(s['url'])
    t0 = time.time()
    status = 'timeout'
    while time.time() - t0 < 60:
        try:
            if pg.evaluate('window.__rendered === true'):
                status = pg.evaluate('window.__status')
                break
        except Exception:
            pass
        time.sleep(0.3)
    time.sleep(0.4)
    try:
        if status == 'timeout':
            status = pg.evaluate('window.__status || "unknown"')
    except Exception:
        pass
    out = f"{outdir}/{s['name']}.png"
    pg.screenshot(path=out)
    return status

with sync_playwright() as p:
    b = p.chromium.launch(args=[
        '--use-gl=angle', '--use-angle=swiftshader',
        '--enable-unsafe-swiftshader', '--disable-gpu-sandbox',
        '--no-sandbox',
    ])
    for s in shots:
        done = False
        for attempt in range(1, 4):
            try:
                pg = b.new_page(viewport={'width': 1280, 'height': 720})
                errors = []
                pg.on('console', lambda m: errors.append(f'console.{m.type}: {m.text}') if m.type == 'error' else None)
                pg.on('pageerror', lambda e: errors.append(f'pageerror: {e}'))
                status = try_shot(pg, s)
                print(f"{s['name']}: {status} (attempt {attempt})")
                for e in errors[:6]:
                    print(f"   {e}")
                pg.close()
                done = True
                break
            except Exception as e:
                print(f"{s['name']}: ATTEMPT {attempt} FAILED: {str(e)[:160]}")
                try:
                    pg.close()
                except Exception:
                    pass
                time.sleep(8)
        if not done:
            print(f"{s['name']}: FAILED after 3 attempts")
        time.sleep(2)
    b.close()
