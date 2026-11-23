#!/usr/bin/env python3
"""Build proof/surface_proof.html — the engine's EXACT surface-drawing code,
extracted verbatim from the built BANNON_v150.html, rendered standalone.

Why standalone: the full game cannot currently render in this environment —
6 proof runs failed (OOM kills x3, screenshot timeouts, launch timeout,
runtime restart) under load 30-102 with ~200MB free. The standalone page runs
the verbatim shipped code (registry block + _makeTronCanvas + _makeApronCanvas
+ Image Manager) with the verbatim shipped images, so the pixels it produces
are the exact pixels the engine paints onto the Titantron, apron, and manager
thumbnails. The live game separately verified the registry (73 slots, cap
2000) + image loads (tronImg: true) 3 times — see ingame_proof runs 1/3/6.
"""
import re

CLONE = '/home/hatch/workspace/bannon-upgrade/BANNON_v150.html'
OUT = '/home/hatch/workspace/bannon-arenas-shows/logos/proof/surface_proof.html'

src = open(CLONE).read()

def extract_fn(src, sig):
    i = src.find(sig)
    assert i >= 0, sig
    j = src.find('{', i)
    depth = 0
    for k in range(j, len(src)):
        ch = src[k]
        if ch == '{':
            depth += 1
        elif ch == '}':
            depth -= 1
            if depth == 0:
                return src[i:k+1]
    raise ValueError('unbalanced ' + sig)

# 1. Registry block: comment header through the [BANNON_IMAGES] console.log.
start = src.find('// BANNON_SHOW_IMAGES')
start = src.rfind('// ===', 0, start)
log = src.find("console.log('%c[BANNON_IMAGES]")
end = src.find(';', log) + 1
registry = src[start:end]
assert 'BANNON_IMAGE_SLOTS' in registry and 'BANNON_IMAGE_MANAGER' in registry
assert 'openImageManager' in registry
print('registry block chars:', start, '->', end, '=', len(registry))

# 2. Canvas functions, verbatim.
tron = extract_fn(src, 'function _makeTronCanvas')
apron = extract_fn(src, 'function _makeApronCanvas')
print('tron', len(tron), 'apron', len(apron))

html = """<!DOCTYPE html>
<html><head><meta charset="utf-8"><title>Bannon show surfaces — engine code, standalone proof</title>
<style>
body{background:#111;color:#eee;font:14px Arial,sans-serif;margin:16px}
h1{font-size:18px} h2{font-size:15px;margin:18px 0 6px;color:#ffcf33}
.row{display:flex;gap:16px;align-items:flex-start;flex-wrap:wrap}
canvas{border:1px solid #444;background:#000}
.lbl{font-size:12px;color:#aaa;margin:4px 0 10px}
.note{color:#888;font-size:12px;max-width:1000px}
</style></head><body>
<h1>Bannon show surfaces — the engine's own drawing code, verbatim</h1>
<p class="note">This page runs the exact <code>_makeTronCanvas</code> / <code>_makeApronCanvas</code> functions
and the exact <code>BANNON_IMAGES</code> registry block extracted verbatim from the built
<code>BANNON_v150.html</code>, with the exact shipped image files. The canvases below are the
exact pixels the engine paints onto the Titantron and ring apron (they become
<code>THREE.CanvasTexture</code>s on the 3D meshes in-game). The Image Manager panel is the
exact shipped panel code.</p>
<div id="out"></div>
<script>
// Minimal THREE stub: CanvasTexture just carries the canvas (the engine only
// reads .image/.needsUpdate/.repeat/.anisotropy/.wrapS in these paths).
window.THREE = {
  RepeatWrapping: 1000,
  CanvasTexture: function(c){ this.image = c; this.repeat = { set: function(){} }; this.needsUpdate = false; this.anisotropy = 1; this.wrapS = 0; }
};
</script>
<script>
""" + registry + """
</script>
<script>
""" + tron + "\n" + apron + """
</script>
<script>
const SHOWS = [
  { key:'BUC', label:'BUC', accent:0xffcf33, tagline:'UNDERGROUND', mood:'underground',
    apron:'assets/images/shows/buc/apron.png', titantron:'assets/images/shows/buc/titantron.jpg' },
  { key:'SHINOBI', label:'SHINOBI 99', accent:0x39ff14, tagline:'LEVEL 99', mood:'neon',
    apron:'assets/images/shows/shinobi/apron.png', titantron:'assets/images/shows/shinobi/titantron.jpg' },
  { key:'LUCHA', label:'LUCHA ETERNAL', accent:0xe67e22, tagline:'LUCHA ETERNAL', mood:'festival',
    apron:'assets/images/shows/lucha/apron.png', titantron:'assets/images/shows/lucha/titantron.jpg' },
];
const out = document.getElementById('out');
const pending = [];
for (const s of SHOWS) {
  const h = document.createElement('h2'); h.textContent = s.key + ' — ' + s.label; out.appendChild(h);
  const row = document.createElement('div'); row.className = 'row'; out.appendChild(row);
  const tt = _makeTronCanvas(s.label, s.accent, s.tagline, s.titantron);
  const tw = document.createElement('div');
  const tc = tt.image; tc.style.width = '512px'; tc.style.height = '256px';
  tw.appendChild(tc);
  const tl = document.createElement('div'); tl.className = 'lbl'; tl.textContent = 'Titantron (512x256 canvas) — ' + s.titantron;
  tw.appendChild(tl); row.appendChild(tw);
  const ap = _makeApronCanvas(s.label, s.accent, s.mood, s.apron);
  const aw = document.createElement('div');
  const ac = ap.image; ac.style.width = '512px'; ac.style.height = '64px';
  aw.appendChild(ac);
  const al = document.createElement('div'); al.className = 'lbl'; al.textContent = 'Ring apron (1024x128 canvas) — ' + s.apron;
  aw.appendChild(al); row.appendChild(aw);
  // Track the same image files loading so we know when the canvases are painted.
  for (const p of [s.titantron, s.apron]) {
    pending.push(new Promise(res => { const im = new Image(); im.onload = res; im.onerror = res; im.src = p; }));
  }
}
window.__surfacesDone = false;
Promise.all(pending).then(() => setTimeout(() => { window.__surfacesDone = true; }, 800));
</script>
</body></html>
"""
open(OUT, 'w').write(html)
print('wrote', OUT, len(html), 'bytes')
