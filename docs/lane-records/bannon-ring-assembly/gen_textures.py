#!/usr/bin/env python3
"""Generate the show-branded ring textures with the assembly brick's OWN
generator functions (run headlessly in Chromium) — the Blender proof
renders use these PNGs, so the renders prove the brick's drawing code,
not a hand-made lookalike.

Usage: python3 gen_textures.py [show-id] [out-dir]
  show-id default: bannon_nwc. Writes screen.png, apron.png,
  braid.png, cover.png, strip.png + a manifest.json.
"""
import json
import re
import sys
from pathlib import Path

WORKDIR = Path(__file__).resolve().parent
BRICK = WORKDIR / "build" / "tools" / "ring" / "BANNON_RING_ASSEMBLY.html"
SHOW = sys.argv[1] if len(sys.argv) > 1 else "bannon_nwc"
OUT = Path(sys.argv[2]) if len(sys.argv) > 2 else WORKDIR / "renders" / "textures"
OUT.mkdir(parents=True, exist_ok=True)

html = BRICK.read_text()
m = re.search(r"<script>(.*)</script>", html, re.S)
assert m, "no <script> in the assembly brick"
brick_js = m.group(1)

page = """<!DOCTYPE html><html><head><meta charset="utf-8"><title>ring textures</title></head>
<body><script>
%s
</script><script>
(function(){
  var A = window.BANNON_RING_ASSEMBLY;
  A.setShow(%s);
  var ctx = A.resolveContext();
  var G = A.generators;
  function shot(name, w, h, fn){
    var c = G.makeCanvas(w, h);
    fn(c, ctx);
    return { name: name, w: w, h: h, url: c.toDataURL('image/png') };
  }
  window.__textures = {
    context: { kind: ctx.kind, showId: ctx.showId, name: ctx.name,
      color1: ctx.color1, color2: ctx.color2, tron: ctx.tron },
    shots: [
      shot('screen', 1024, 512, function(c, x){ G.drawShowScreen(c, x); }),
      shot('apron', 2048, 384, function(c, x){ G.drawShowApron(c, x); }),
      shot('apron_fabric', 2048, 384, function(c, x){ G.drawShowApron(c, x, A.APRON_FABRIC_BAND); }),
      shot('braid', 256, 64, function(c, x){ G.drawRopeBraid(c, x.color1); }),
      shot('cover', 512, 512, function(c, x){ G.drawCoverArt(c, x); }),
      shot('strip', 1024, 128, function(c, x){ G.drawBarricadeStrip(c, x); })
    ]
  };
})();
</script></body></html>
""" % (brick_js, json.dumps(SHOW))

page_path = OUT / "_gen.html"
page_path.write_text(page)

CHROME = Path.home() / ".cache/ms-playwright/chromium-1255/chrome-linux64/chrome"
assert CHROME.exists(), f"chromium not found at {CHROME}"

from playwright.sync_api import sync_playwright
import base64

with sync_playwright() as p:
    browser = p.chromium.launch(executable_path=str(CHROME), args=["--no-sandbox"])
    pg = browser.new_page(viewport={"width": 1280, "height": 800})
    pg.goto(page_path.as_uri())
    pg.wait_for_function("window.__textures !== undefined", timeout=15000)
    data = pg.evaluate("window.__textures")
    browser.close()

manifest = {"show": SHOW, "context": data["context"], "files": {}}
for shot in data["shots"]:
    raw = base64.b64decode(shot["url"].split(",", 1)[1])
    f = OUT / (shot["name"] + ".png")
    f.write_bytes(raw)
    manifest["files"][shot["name"]] = {"file": f.name, "w": shot["w"], "h": shot["h"], "bytes": len(raw)}
    print(f"{f.name}: {shot['w']}x{shot['h']} {len(raw)} bytes")
(OUT / "manifest.json").write_text(json.dumps(manifest, indent=1))
print("context:", json.dumps(data["context"]))
print("OK:", OUT)
