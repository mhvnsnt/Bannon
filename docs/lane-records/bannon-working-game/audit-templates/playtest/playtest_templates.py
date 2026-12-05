#!/usr/bin/env python3
"""Playtest: CAW template flow (lane i1) at phone conditions, 412x915.

Drives: main menu -> CREATE tile -> CREATE A WRESTLER -> CREATE NEW -> 200-template
picker -> pick Template 3000 (moveset) -> assert body + moveset pre-fill -> INFO tab
provenance -> pick Template 3100 (body-only) -> assert body-only behavior.

Outputs: playtest/shots/*.png + playtest/video/*.webm + PASS/FAIL summary on stdout.
Exit code 0 only if every assertion passes.
"""
import json, os, subprocess, sys, time
from pathlib import Path

HERE = Path(__file__).resolve().parent
SITE = HERE / "site"
SHOTS = HERE / "shots"
VIDEO = HERE / "video"
PORT = 8765

SHOTS.mkdir(exist_ok=True)
VIDEO.mkdir(exist_ok=True)

FAILS = []
def check(name, cond, detail=""):
    print(f"  [{'PASS' if cond else 'FAIL'}] {name}" + (f" — {detail}" if detail else ""))
    if not cond:
        FAILS.append(name)

def main():
    from playwright.sync_api import sync_playwright
    srv = subprocess.Popen([sys.executable, "-m", "http.server", str(PORT)],
                           cwd=str(SITE), stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    try:
        with sync_playwright() as pw:
            browser = pw.chromium.launch(headless=True, args=["--no-sandbox", "--use-gl=swiftshader"],
                                         executable_path="/home/hatch/.cache/ms-playwright/chromium-1187/chrome-linux/chrome")
            ctx = browser.new_context(viewport={"width": 412, "height": 915},
                                      is_mobile=True, has_touch=True, device_scale_factor=2,
                                      record_video_dir=str(VIDEO), record_video_size={"width": 412, "height": 915})
            page = ctx.new_page()
            errors = []
            page.on("pageerror", lambda e: errors.append(f"pageerror: {e}"))
            page.on("console", lambda m: errors.append(f"console.{m.type}: {m.text}") if m.type == "error" else None)

            print("== boot ==")
            page.goto(f"http://127.0.0.1:{PORT}/BANNON_v150.html", timeout=300000, wait_until="domcontentloaded")
            page.wait_for_function("window.BANNON_CAW_TEMPLATES && window.BANNON_CAW_TEMPLATES.all().length === 200",
                                   timeout=240000)
            page.screenshot(path=str(SHOTS / "00_boot.png"))
            n = page.evaluate("window.BANNON_CAW_TEMPLATES.all().length")
            nms = page.evaluate("window.BANNON_CAW_TEMPLATES.all().filter(t=>t.has_moveset).length")
            check("templates loaded (200)", n == 200, f"got {n}")
            check("templates with movesets (100)", nms == 100, f"got {nms}")
            page.wait_for_selector("#btnHubCreationSuite", state="visible", timeout=180000)

            print("== open creation suite -> CAW front -> template picker ==")
            page.click("#btnHubCreationSuite")
            page.wait_for_selector('[data-cs="0"]', state="visible", timeout=120000)
            page.click('[data-cs="0"]')  # CREATE A WRESTLER
            page.wait_for_selector('[data-cf="new"]', state="visible", timeout=120000)
            page.click('[data-cf="new"]')  # CREATE NEW
            page.wait_for_function("document.querySelectorAll('[data-cf=\"tpl2k\"]').length === 200", timeout=120000)
            tiles = page.evaluate("document.querySelectorAll('[data-cf=\"tpl2k\"]').length")
            check("picker shows 200 template tiles", tiles == 200, f"got {tiles}")
            page.screenshot(path=str(SHOTS / "01_picker.png"))
            # spot-check tile content for 3000 + 3100
            t3000 = page.evaluate("document.querySelector('[data-cf=\"tpl2k\"][data-id=\"3000\"]').innerText")
            check("tile 3000 shows sig moves", "DDT 1" in t3000 and "Rock Bottom 1" in t3000, repr(t3000[:120]))
            check("tile 3000 shows 106 slots", "106 slots" in t3000, repr(t3000[:120]))

            print("== pick Template 3000 (moveset) ==")
            page.click('[data-cf="tpl2k"][data-id="3000"]')
            page.wait_for_selector("#cawWrap", state="visible", timeout=120000)
            time.sleep(1.0)
            st = page.evaluate("""() => {
              const f = (typeof fighterFor==='function') ? fighterFor('p1') : window.fighters[0];
              const ms = JSON.parse(localStorage.getItem('bannon_caw_movesets_v1') || '{}');
              return { shape: f.shape, spec: { cawTemplate: f.spec && f.spec.cawTemplate, movesetTemplate: f.spec && f.spec.movesetTemplate },
                       msKeys: Object.keys(ms), ms: ms.BANNON || null };
            }""")
            check("body fem=0 (M_ATHLETIC)", st["shape"].get("fem") == 0, json.dumps(st["shape"]))
            check("body musc=0.7", st["shape"].get("musc") == 0.7, json.dumps(st["shape"]))
            check("body fat=0.18", st["shape"].get("fat") == 0.18, json.dumps(st["shape"]))
            check("body height=1.0", st["shape"].get("height") == 1.0, json.dumps(st["shape"]))
            check("spec.cawTemplate=3000", st["spec"].get("cawTemplate") == 3000, json.dumps(st["spec"]))
            check("spec.movesetTemplate=3000", st["spec"].get("movesetTemplate") == 3000, json.dumps(st["spec"]))
            check("moveset stored in localStorage", st["ms"] is not None, f"keys={st['msKeys']}")
            if st["ms"]:
                check("stored template_char_id=3000", st["ms"].get("template_char_id") == 3000)
                check("stored sigs DDT 1 + Rock Bottom 1",
                      "DDT 1" in (st["ms"].get("signature_moves") or []) and "Rock Bottom 1" in (st["ms"].get("signature_moves") or []),
                      json.dumps(st["ms"].get("signature_moves")))
                check("stored moveset_bannon has 23 slots",
                      len(st["ms"].get("moveset_bannon") or {}) == 23,
                      f"got {len(st['ms'].get('moveset_bannon') or {})}")
                check("stored grapple_front_heavy = Powerbomb 1",
                      (st["ms"].get("moveset_bannon") or {}).get("grapple_front_heavy", {}).get("name") == "Powerbomb 1",
                      json.dumps((st["ms"].get("moveset_bannon") or {}).get("grapple_front_heavy")))
            page.screenshot(path=str(SHOTS / "02_editor_body_3000.png"))

            # INFO tab provenance
            page.evaluate("""() => {
              const btns = [...document.querySelectorAll('#cawWrap button')];
              const b = btns.find(x => x.textContent.trim() === 'INFO');
              if (b) b.click();
            }""")
            time.sleep(0.7)
            info = page.evaluate("document.getElementById('cawTemplateInfo') ? document.getElementById('cawTemplateInfo').textContent : null")
            check("INFO tab shows Template 3000", info is not None and "Template 3000" in info, repr(info))
            check("INFO tab shows sigs + 106 slots + 23 curated",
                  info is not None and "DDT 1" in info and "106 slots" in info and "23 curated slots" in info, repr(info))
            page.screenshot(path=str(SHOTS / "03_editor_info_3000.png"))

            print("== pick Template 3100 (body-only) ==")
            page.evaluate("window.openCawFront && window.openCawFront()")
            page.wait_for_selector('[data-cf="new"]', state="visible", timeout=120000)
            page.click('[data-cf="new"]')
            page.wait_for_function("document.querySelectorAll('[data-cf=\"tpl2k\"]').length === 200", timeout=120000)
            t3100 = page.evaluate("document.querySelector('[data-cf=\"tpl2k\"][data-id=\"3100\"]').innerText")
            check("tile 3100 marked BODY ONLY", "BODY ONLY" in t3100, repr(t3100[:120]))
            page.click('[data-cf="tpl2k"][data-id="3100"]')
            page.wait_for_selector("#cawWrap", state="visible", timeout=120000)
            time.sleep(1.0)
            st2 = page.evaluate("""() => {
              const f = (typeof fighterFor==='function') ? fighterFor('p1') : window.fighters[0];
              const ms = window.BANNON_CAW_TEMPLATES.movesetForFighter(f);
              return { shape: f.shape, spec: { cawTemplate: f.spec && f.spec.cawTemplate, movesetTemplate: f.spec && f.spec.movesetTemplate }, msForFighter: ms };
            }""")
            check("3100 body = M_CRUISE (musc 0.55)", st2["shape"].get("musc") == 0.55, json.dumps(st2["shape"]))
            check("3100 body fat=0.15", st2["shape"].get("fat") == 0.15, json.dumps(st2["shape"]))
            check("3100 body height=0.92", st2["shape"].get("height") == 0.92, json.dumps(st2["shape"]))
            check("3100 spec.cawTemplate=3100", st2["spec"].get("cawTemplate") == 3100, json.dumps(st2["spec"]))
            check("3100 spec.movesetTemplate=0 (no moveset)", st2["spec"].get("movesetTemplate") == 0, json.dumps(st2["spec"]))
            check("3100 movesetForFighter is null", st2["msForFighter"] is None, json.dumps(st2["msForFighter"])[:200])
            page.evaluate("""() => {
              const btns = [...document.querySelectorAll('#cawWrap button')];
              const b = btns.find(x => x.textContent.trim() === 'INFO');
              if (b) b.click();
            }""")
            time.sleep(0.7)
            info2 = page.evaluate("document.getElementById('cawTemplateInfo') ? document.getElementById('cawTemplateInfo').textContent : null")
            check("INFO tab shows Template 3100 body only",
                  info2 is not None and "Template 3100" in info2 and "body only" in info2, repr(info2))
            page.screenshot(path=str(SHOTS / "04_editor_info_3100.png"))

            print("== console/page errors ==")
            for e in errors[:20]:
                print("   ", e[:300])
            check("no page errors", len(errors) == 0, f"{len(errors)} errors (see above)")

            ctx.close()
            browser.close()
    finally:
        srv.terminate()

    print()
    if FAILS:
        print(f"RESULT: FAIL ({len(FAILS)} failed: {', '.join(FAILS)})")
        return 1
    print("RESULT: ALL PASS")
    return 0

if __name__ == "__main__":
    sys.exit(main())
