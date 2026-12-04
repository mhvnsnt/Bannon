#!/usr/bin/env python3
"""Build the image registry (JSON data file + JS block) from shows.json + gen/.

Slot model mirrors 2K26's Logo/CAC numbering (5-digit IDs, family blocks) and
its 2,000 Create-An-Image cap. One source of truth: this script generates both
the repo JSON (assets/images/bannon_show_images.json) and the JS block spliced
into BANNON_v150.src.html, so they can never drift.
"""
import json, os

HERE = os.path.dirname(os.path.abspath(__file__))
GEN = os.path.join(HERE, 'gen')
SRC = os.path.join(HERE, 'src')
shows = json.load(open(os.path.join(SRC, 'shows.json')))['shows']
FLAGSHIPS = ['BUC', 'BANNON', 'AWE', 'SHINOBI', 'STICKUP', 'LUCHA']
AI_TRONS = {'BUC', 'BANNON', 'AWE', 'SHINOBI', 'STICKUP', 'LUCHA'}
TATTOOS = [('crown', 'BUC', 'Crown & Bolts'), ('shuriken', 'SHINOBI', 'Dragon Shuriken'),
           ('mask', 'LUCHA', 'Flame Mask'), ('rose_chain', 'MAPLE', 'Rose & Broken Chain'),
           ('octagon', 'OCTAGON', 'Lion Octagon'), ('hood', 'STICKUP', 'Hooded Candle')]
SHIRTS = [('buc', 'BUC', 'BUC Chevrons Tee'), ('shinobi', 'SHINOBI', 'Shinobi Burst Tee'),
          ('lucha', 'LUCHA', 'Lucha Fiesta Tee'), ('stickup', 'STICKUP', 'Cult Hood Tee')]

def fsize(p):
    return os.path.getsize(os.path.join(HERE, p)) if os.path.exists(os.path.join(HERE, p)) else None

slots = []
def add(slot, surface, show, name, path, w, h, fmt, method, extra=None):
    s = {'slot': slot, 'surface': surface, 'show': show, 'name': name, 'path': path,
         'width': w, 'height': h, 'format': fmt, 'method': method, 'bytes': fsize(path.replace('assets/images/', 'gen/').replace('shows/', '').replace('tattoos/', '').replace('clothing/', '')) if False else None}
    # sizes resolved below from the real workdir files
    if extra:
        s.update(extra)
    slots.append(s)
    return s

# workdir file lookup: repo path -> workdir file
def wfile(s):
    if s['surface'] in ('tattoo', 'clothing'):
        return os.path.join(GEN, os.path.basename(s['path']))
    ext = os.path.splitext(s['path'])[1]
    return os.path.join(GEN, f"{s['surface']}_{s['show'].lower()}{ext}")

for i, s in enumerate(shows):
    k = s['id'].lower()
    base = f'assets/images/shows/{k}'
    add(20011 + i, 'logo', s['id'], f"{s['name']} logo", f'{base}/logo.png', 512, 512, 'PNG', 'vector',
        {'svg': f'{base}/logo.svg', 'transparent': True})
    add(20111 + i, 'apron', s['id'], f"{s['name']} ring apron", f'{base}/apron.png', 1024, 128, 'PNG', 'generative')
    fmt = 'JPG' if s['id'] in AI_TRONS else 'PNG'
    ext = 'jpg' if fmt == 'JPG' else 'png'
    add(20211 + i, 'titantron', s['id'], f"{s['name']} Titantron", f'{base}/titantron.{ext}', 1024, 512, fmt,
        'ai' if s['id'] in AI_TRONS else 'generative')
for i, fid in enumerate(FLAGSHIPS):
    k = fid.lower()
    add(20311 + i, 'floor', fid, f"{fid} arena floor", f'assets/images/shows/{k}/floor.png', 1024, 1024, 'PNG', 'generative')
    add(20411 + i, 'wall', fid, f"{fid} arena wall", f'assets/images/shows/{k}/wall.png', 1024, 1024, 'PNG', 'generative')
for i, (name, show, label) in enumerate(TATTOOS):
    add(20511 + i, 'tattoo', show, label, f'assets/images/tattoos/tattoo_{name}.png', 512, 512, 'PNG', 'ai',
        {'transparent': True})
for i, (name, show, label) in enumerate(SHIRTS):
    add(20611 + i, 'clothing', show, label, f'assets/images/clothing/shirt_{name}.png', 512, 512, 'PNG', 'ai',
        {'transparent': True})

# resolve byte sizes from workdir files
for s in slots:
    wf = wfile(s)
    s['bytes'] = os.path.getsize(wf) if os.path.exists(wf) else None
    if s.get('svg'):
        sv = os.path.join(SRC, f"logo_{s['show'].lower()}.svg")
        s['svg_bytes'] = os.path.getsize(sv) if os.path.exists(sv) else None
    if s['bytes'] is None:
        print('MISSING FILE:', s['path'], '->', wf)

registry = {
    'version': '1.0.0',
    'model': '2K26 Create-An-Image (2,000 slots; 5-digit IDs in family blocks, cf. Logo/CAC)',
    'cap': 2000,
    'used': len(slots),
    'shows': [{k: s[k] for k in ('id', 'name', 'label', 'tagline', 'accent', 'tron', 'bg', 'mood', 'vibe')} for s in shows],
    'surfaces': {
        'logo': {'size': [512, 512], 'format': 'PNG', 'note': 'transparent; SVG vector source kept alongside'},
        'apron': {'size': [1024, 128], 'format': 'PNG', 'note': 'matches the game apron canvas slot (1024x128)'},
        'titantron': {'size': [1024, 512], 'format': 'PNG/JPG', 'note': '2:1, matches the 8.4x4.2 m in-game tron; JPG only for opaque AI photo art'},
        'floor': {'size': [1024, 1024], 'format': 'PNG', 'note': '2K26 Commonness Floor surface; flagships only in v1'},
        'wall': {'size': [1024, 1024], 'format': 'PNG', 'note': '2K26 Commonness Wall surface; flagships only in v1; no wall mesh in the web engine yet (registered for the arenas lane)'},
        'tattoo': {'size': [512, 512], 'format': 'PNG', 'note': 'transparent decal; selectable via the Image Manager; GLB-body application is follow-up work (procedural bodies use vertex-color tattoos)'},
        'clothing': {'size': [512, 512], 'format': 'PNG', 'note': 'transparent shirt graphic; same follow-up as tattoos'},
    },
    'methods': {'generative': 'PIL procedural (gen_textures.py)', 'vector': 'hand-crafted SVG (gen_logos.py), PNG rendered via headless Chromium', 'ai': 'AI-generated (media tools), look-checked, white-keyed/post-processed (process_ai.py)'},
    'slots': slots,
}

os.makedirs(os.path.join(HERE, 'stage', 'assets', 'images'), exist_ok=True)
with open(os.path.join(HERE, 'stage', 'assets', 'images', 'bannon_show_images.json'), 'w') as f:
    json.dump(registry, f, indent=1)
print('registry:', len(slots), 'slots,', sum(s['bytes'] or 0 for s in slots), 'bytes raster')

# JS block for the .src.html splice (registry + loader + Image Manager panel)
js = []
js.append('// ============================================================================================')
js.append('// BANNON_SHOW_IMAGES — show logos + custom images, organized the way 2K26 organizes its')
js.append('// image files (docs/2K26-IMAGE-ORGANIZATION.md). 2,000-slot Create-An-Image model, 5-digit')
js.append('// slot IDs in family blocks (logo 20011+, apron 20111+, titantron 20211+, floor 20311+,')
js.append('// wall 20411+, tattoo 20511+, clothing 20611+), mirroring 2K26 Logo/CAC/<slot>/<id>/.')
js.append('// Every image ships with its format + size from the registry; SVG vector sources live next')
js.append('// to the rasters under assets/images/shows/<show>/. Generated by logos/build_registry.py —')
js.append('// do not hand-edit the slot table; regenerate it.')
js.append('window.BANNON_IMAGE_SLOTS = ' + json.dumps(slots) + ';')
js.append('window.BANNON_IMAGE_CAP = 2000;')
js.append(r'''
window.BANNON_IMAGES = (function(){
  const _texCache = {};
  function slots(){ return window.BANNON_IMAGE_SLOTS || []; }
  function list(surface){ return slots().filter(s => !surface || s.surface === surface); }
  function byShow(show){ return slots().filter(s => s.show === show); }
  function get(slot){ return slots().find(s => s.slot === slot) || null; }
  function textureFor(slot){
    const s = get(slot); if(!s || typeof THREE === 'undefined') return null;
    if(!_texCache[slot]){ try{ const t = new THREE.TextureLoader().load(s.path); t.anisotropy = 4; _texCache[slot] = t; }catch(e){ return null; } }
    return _texCache[slot];
  }
  // Load an image file; on success draw it cover-fit onto the canvas and flag the texture.
  // The canvas keeps its procedural fallback underneath, so a missing/slow file never blanks a surface.
  function paintOnto(canvas, tex, path){
    if(!path || typeof Image === 'undefined') return;
    const img = new Image();
    img.onload = function(){ try{ const g = canvas.getContext('2d'); if(!g) return;
      g.drawImage(img, 0, 0, canvas.width, canvas.height); if(tex) tex.needsUpdate = true; }catch(e){} };
    img.onerror = function(){ /* fallback art stays */ };
    img.src = path;
  }
  // Fighter decal selection (CAS-adjacent image slots). The choice is stored on the fighter
  // profile and survives saves; applying the decal texture onto GLB bodies is follow-up work
  // for the CAW/model lane (procedural bodies paint tattoos as vertex colours, not textures).
  function _fighter(){ try{ if(window.MATCH_SETUP) return window.MATCH_SETUP; return null; }catch(e){ return null; } }
  function applyTattoo(slot, side){
    const s = get(slot); if(!s || s.surface !== 'tattoo') return false;
    try{ const m = _fighter(); if(m){ m.tattooDecal = m.tattooDecal || {}; m.tattooDecal[side || 'p1'] = slot; } }catch(e){}
    try{ (window.toast || function(m){})('Tattoo: ' + s.name + ' (slot ' + slot + ')'); }catch(e){}
    return true;
  }
  function applyShirt(slot, side){
    const s = get(slot); if(!s || s.surface !== 'clothing') return false;
    try{ const m = _fighter(); if(m){ m.shirtDecal = m.shirtDecal || {}; m.shirtDecal[side || 'p1'] = slot; } }catch(e){}
    try{ (window.toast || function(m){})('Shirt: ' + s.name + ' (slot ' + slot + ')'); }catch(e){}
    return true;
  }
  // Swap one surface image on a show's preset and rebuild the arena (Image Manager apply path).
  function setShowSurface(show, surface, slot){
    const s = get(slot); if(!s || s.surface !== surface) return false;
    const P = (window.ARENA_PRESETS || {})[show]; if(!P) return false;
    P[surface] = s.path;
    try{ if(window.setArenaPreset) window.setArenaPreset(show); else if(typeof buildArena === 'function') buildArena(); }catch(e){}
    try{ (window.toast || function(m){})(show + ' ' + surface + ': ' + s.name); }catch(e){}
    return true;
  }
  return { list, byShow, get, textureFor, paintOnto, applyTattoo, applyShirt, setShowSurface,
           cap: function(){ return window.BANNON_IMAGE_CAP; }, used: function(){ return slots().length; } };
})();

// BANNON_IMAGE_MANAGER — the in-game image picker (2K26 Image Manager equivalent): browse every
// image slot by surface with thumbnails, apply show surfaces to the current arena, pick tattoos
// and shirt graphics for the fighters. Open from the hub IMAGES tile or window.openImageManager().
window.BANNON_IMAGE_MANAGER = (function(){
  let panel = null, surf = 'titantron';
  const esc = s => String(s == null ? '' : s).replace(/[<>&]/g, c => ({'<':'&lt;','>':'&gt;','&':'&amp;'}[c]));
  const SURFS = ['logo', 'apron', 'titantron', 'floor', 'wall', 'tattoo', 'clothing'];
  function build(){ if(panel) return; panel = document.createElement('div');
    panel.style.cssText = 'position:fixed;inset:5% 6%;z-index:100007;background:#0a0c12f8;border:1px solid #ff7a1a;border-radius:12px;color:#ffd9a8;font:12px var(--f-ui);display:none;flex-direction:column;box-shadow:0 12px 44px #000d;overflow:hidden;';
    document.body.appendChild(panel); }
  function open(){ build(); panel.style.display = 'flex'; render(); }
  function close(){ if(panel) panel.style.display = 'none'; }
  function render(){
    const items = window.BANNON_IMAGES.list(surf);
    let h = '<div style="display:flex;justify-content:space-between;align-items:center;padding:10px 14px;border-bottom:1px solid #ff7a1a55"><b>🖼️ IMAGE MANAGER — ' + esc(surf.toUpperCase()) + ' (' + items.length + ' of ' + window.BANNON_IMAGES.used() + ' / ' + window.BANNON_IMAGES.cap() + ' slots)</b><button data-im="close" style="background:#ff7a1a;color:#111;border:0;border-radius:6px;padding:4px 12px;font-weight:700">CLOSE</button></div>';
    h += '<div style="display:flex;gap:6px;padding:8px 14px;flex-wrap:wrap;border-bottom:1px solid #ff7a1a33">' + SURFS.map(s => '<button data-im="surf" data-s="' + s + '" style="background:' + (s === surf ? '#ff7a1a' : '#1a1d26') + ';color:' + (s === surf ? '#111' : '#ffd9a8') + ';border:1px solid #ff7a1a66;border-radius:6px;padding:4px 10px">' + s.toUpperCase() + '</button>').join('') + '</div>';
    h += '<div style="display:grid;grid-template-columns:repeat(auto-fill,minmax(150px,1fr));gap:10px;padding:14px;overflow-y:auto">';
    items.forEach(it => {
      const thumb = it.surface === 'apron' ? 'height:28px;object-fit:cover' : it.surface === 'titantron' ? 'height:76px;object-fit:cover' : 'height:120px;object-fit:contain';
      h += '<div data-im="pick" data-slot="' + it.slot + '" style="background:#14161e;border:1px solid #ff7a1a44;border-radius:8px;padding:8px;cursor:pointer;text-align:center"><img src="' + esc(it.path) + '" style="width:100%;' + thumb + ';background:#000;border-radius:4px"><div style="margin-top:6px;font-weight:700">' + esc(it.name) + '</div><div style="opacity:.7">slot ' + it.slot + ' · ' + it.width + 'x' + it.height + ' · ' + it.method + '</div></div>';
    });
    h += '</div><div style="padding:8px 14px;border-top:1px solid #ff7a1a33;opacity:.8">Tap a show image to apply it to the current arena · tap a tattoo/shirt to pick it for P1 (P2 via the API: BANNON_IMAGES.applyTattoo(slot,\'p2\')).</div>';
    panel.innerHTML = h;
    panel.querySelector('[data-im="close"]').onclick = close;
    panel.querySelectorAll('[data-im="surf"]').forEach(b => b.onclick = () => { surf = b.getAttribute('data-s'); render(); });
    panel.querySelectorAll('[data-im="pick"]').forEach(el => el.onclick = () => {
      const slot = +el.getAttribute('data-slot'); const it = window.BANNON_IMAGES.get(slot); if(!it) return;
      if(it.surface === 'tattoo'){ window.BANNON_IMAGES.applyTattoo(slot, 'p1'); return; }
      if(it.surface === 'clothing'){ window.BANNON_IMAGES.applyShirt(slot, 'p1'); return; }
      window.BANNON_IMAGES.setShowSurface(window.ARENA_PRESET || 'BUC', it.surface, slot);
    });
  }
  window.openImageManager = open;
  try{ var host = document.getElementById('btnHubArenaEd') && document.getElementById('btnHubArenaEd').parentElement;
    if(host){ var b = document.createElement('button'); b.className = 'hub-tile'; b.id = 'btnHubImages';
      b.innerHTML = '<span class="hub-ico">🖼️</span><span class="hub-lbl">IMAGES</span>'; b.addEventListener('click', open);
      var anchor = document.getElementById('btnHubArenaEd'); host.insertBefore(b, anchor ? anchor.nextSibling : null); } }catch(e){}
  return { open, close };
})();
console.log('%c[BANNON_IMAGES] show images wired — ' + (window.BANNON_IMAGE_SLOTS || []).length + ' slots / 2000 cap','color:#7CFC00');
''')
open(os.path.join(HERE, 'src', 'show_images_block.js'), 'w').write('\n'.join(js))
print('JS block:', sum(len(x) for x in js), 'bytes')
