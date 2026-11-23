#!/usr/bin/env python3
"""Headless screenshot helper for the Bannon mod-move render pages.

Usage: shot.py <url> <out.png> [wait_ms]
Loads the page in headless Chromium (Playwright), waits for
window.__rendered === true (or the timeout), screenshots 1280x720.
"""
import sys, time
from playwright.sync_api import sync_playwright

url, out = sys.argv[1], sys.argv[2]
wait_ms = int(sys.argv[3]) if len(sys.argv) > 3 else 30000

with sync_playwright() as p:
    b = p.chromium.launch(args=[
        '--use-gl=angle', '--use-angle=swiftshader',
        '--enable-unsafe-swiftshader', '--disable-gpu-sandbox',
        '--no-sandbox',
    ])
    pg = b.new_page(viewport={'width': 1280, 'height': 720})
    errors = []
    pg.on('console', lambda m: errors.append(f'console.{m.type}: {m.text}') if m.type in ('error', 'warning') else None)
    pg.on('pageerror', lambda e: errors.append(f'pageerror: {e}'))
    pg.goto(url)
    t0 = time.time()
    status = None
    while time.time() - t0 < wait_ms / 1000:
        try:
            status = pg.evaluate('window.__status')
            if pg.evaluate('window.__rendered === true'):
                break
        except Exception:
            pass
        time.sleep(0.3)
    # let one more frame settle, then screenshot
    time.sleep(0.5)
    try:
        status = pg.evaluate('window.__status')
    except Exception:
        status = 'unknown'
    pg.screenshot(path=out)
    print('status:', status)
    print('saved:', out)
    for e in errors[:20]:
        print('  ', e)
    b.close()
