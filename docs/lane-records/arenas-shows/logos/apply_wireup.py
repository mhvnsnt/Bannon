#!/usr/bin/env python3
"""Apply the show-images wiring edits to BANNON_v150.src.html.

Every edit asserts its anchor matched exactly once. Run from the repo clone:
  python3 apply_wireup.py /path/to/BANNON_v150.src.html
"""
import json, os, re, sys

SRC = sys.argv[1]
HERE = os.path.dirname(os.path.abspath(__file__))
shows = json.load(open(os.path.join(HERE, 'src', 'shows.json')))['shows']
FLAGSHIPS = {'BUC', 'BANNON', 'AWE', 'SHINOBI', 'STICKUP', 'LUCHA'}
AI_TRONS = {'BUC', 'BANNON', 'AWE', 'SHINOBI', 'STICKUP', 'LUCHA'}

s = open(SRC).read()
orig_len = len(s)

def once(old, new, name):
    global s
    n = s.count(old)
    assert n == 1, f'{name}: anchor matched {n}x (expected 1)'
    s = s.replace(old, new)
    print('ok', name)

# --- A. Preset image fields -------------------------------------------------
for sh in shows:
    k = sh['id'].lower()
    ext = 'jpg' if sh['id'] in AI_TRONS else 'png'
    floor = f"'assets/images/shows/{k}/floor.png'" if sh['id'] in FLAGSHIPS else 'null'
    wall = f"'assets/images/shows/{k}/wall.png'" if sh['id'] in FLAGSHIPS else 'null'
    fields = (f", logo:'assets/images/shows/{k}/logo.png', apron:'assets/images/shows/{k}/apron.png', "
              f"titantron:'assets/images/shows/{k}/titantron.{ext}', floor:{floor}, wall:{wall}")
    # match the preset's line: key + ... + venue:'...' },
    pat = re.compile(r"(^  " + re.escape(sh['id']) + r":\s*\{.*?venue:'[^']+')(\s+\},?)$", re.M)
    m = pat.search(s)
    assert m, f"preset line not found: {sh['id']}"
    s = s[:m.start()] + m.group(1) + fields + m.group(2) + s[m.end():]
    print('ok preset', sh['id'])

# --- B. Splice the registry + API + Image Manager block ----------------------
block = open(os.path.join(HERE, 'src', 'show_images_block.js')).read()
once("window.promoVibe = function(k){ return window.PROMO_VIBES[k] || window.PROMO_VIBES.BANNON; };\nlet _arenaTronTex=null;",
     "window.promoVibe = function(k){ return window.PROMO_VIBES[k] || window.PROMO_VIBES.BANNON; };\n" + block + "\nlet _arenaTronTex=null;",
     'registry block splice')

# --- C. Tron canvas takes an image path --------------------------------------
once("""function _makeTronCanvas(label, accentHex, tagline){
  const c=document.createElement('canvas'); c.width=512; c.height=256; const g=c.getContext('2d');""",
     """function _makeTronCanvas(label, accentHex, tagline, imgPath){
  const c=document.createElement('canvas'); c.width=512; c.height=256; const g=c.getContext('2d');""",
     'tron signature')
once("""  if(tagline){ g.font='bold 30px Arial, sans-serif'; g.globalAlpha=0.85; g.fillStyle='#e8e8ee'; g.fillText(tagline,256,196); g.globalAlpha=1; }
  const t=new THREE.CanvasTexture(c); t.anisotropy=4; return t;
}""",
     """  if(tagline){ g.font='bold 30px Arial, sans-serif'; g.globalAlpha=0.85; g.fillStyle='#e8e8ee'; g.fillText(tagline,256,196); g.globalAlpha=1; }
  const t=new THREE.CanvasTexture(c); t.anisotropy=4;
  // Show Titantron image (assets/images/shows/<show>/titantron.*): drawn over the procedural
  // fallback once loaded, and stashed for BANNON_TRON.draw so the animated tron keeps the image.
  if(imgPath && typeof Image!=='undefined'){
    window.__arenaTronImage=null;
    const img=new Image();
    img.onload=function(){ try{ window.__arenaTronImage=img; g.drawImage(img,0,0,512,256); t.needsUpdate=true; }catch(e){} };
    img.onerror=function(){ window.__arenaTronImage=null; };
    img.src=imgPath;
  } else { window.__arenaTronImage=null; }
  return t;
}""",
     'tron image load')
once("  _arenaTronTex = _arenaTronTex || _makeTronCanvas(P.label, acc, _vibe.tagline);",
     "  _arenaTronTex = _arenaTronTex || _makeTronCanvas(P.label, acc, _vibe.tagline, P.titantron);",
     'tron call site')

# --- D. Apron canvas takes an image path -------------------------------------
once("""function _makeApronCanvas(label, accentHex, mood){
  const c=document.createElement('canvas'); c.width=1024; c.height=128; const g=c.getContext('2d');""",
     """function _makeApronCanvas(label, accentHex, mood, imgPath){
  const c=document.createElement('canvas'); c.width=1024; c.height=128; const g=c.getContext('2d');""",
     'apron signature')
once("""  const t=new THREE.CanvasTexture(c); t.wrapS=THREE.RepeatWrapping; t.repeat.set(2,1); t.anisotropy=4; return t;
}""",
     """  const t=new THREE.CanvasTexture(c); t.wrapS=THREE.RepeatWrapping; t.repeat.set(2,1); t.anisotropy=4;
  // Show apron image (assets/images/shows/<show>/apron.png): drawn over the procedural band.
  if(imgPath && window.BANNON_IMAGES) window.BANNON_IMAGES.paintOnto(c, t, imgPath);
  return t;
}""",
     'apron image load')
once("    const skirtTex=_makeApronCanvas(P.label, acc, _vibe.mood);",
     "    const skirtTex=_makeApronCanvas(P.label, acc, _vibe.mood, P.apron);",
     'apron call site')

# --- E. Animated tron: image-aware base + guarded bind -----------------------
once("""  function bind(){ // grab the tron texture the arena built
    if(window.__arenaTronTexObj){ tex=window.__arenaTronTexObj; cv=tex.image; ctx=cv.getContext('2d'); return true; } return false; }""",
     """  function bind(){ // grab the tron texture the arena built (canvas textures only — an image texture has no 2d context)
    try{ if(window.__arenaTronTexObj){ tex=window.__arenaTronTexObj; cv=tex.image; if(!cv || typeof cv.getContext!=='function') return false; ctx=cv.getContext('2d'); return true; } }catch(e){} return false; }""",
     'tron bind guard')
once("""  function draw(t){ if(!ctx&&!bind()) return; if(!ctx) return;
    const acc='#'+('000000'+(accent>>>0).toString(16)).slice(-6);
    ctx.fillStyle='#05060a'; ctx.fillRect(0,0,512,256);
    const pulse=0.55+0.45*Math.sin(t*2.2);
    const grd=ctx.createRadialGradient(256,128,10,256,128,300); grd.addColorStop(0,acc); grd.addColorStop(1,'#05060a');
    ctx.globalAlpha=0.25+0.25*pulse; ctx.fillStyle=grd; ctx.fillRect(0,0,512,256); ctx.globalAlpha=1;
    // scanline sweep
    const sy=(t*80)%256; ctx.globalAlpha=0.15; ctx.fillStyle=acc; ctx.fillRect(0,sy,512,3); ctx.globalAlpha=1;
    ctx.font='bold 110px Arial Black, sans-serif'; ctx.textAlign='center'; ctx.textBaseline='middle';
    ctx.fillStyle=acc; ctx.shadowColor=acc; ctx.shadowBlur=20+30*pulse;
    ctx.fillText(mode==='entrance'?nameText:label, 256, mode==='entrance'?110:128);
    if(mode==='entrance'){ ctx.font='bold 34px Arial'; ctx.fillStyle='#fff'; ctx.shadowBlur=8; ctx.fillText('NOW ENTERING', 256, 200); }
    ctx.shadowBlur=0; if(tex) tex.needsUpdate=true;
  }""",
     """  function draw(t){ if(!ctx&&!bind()) return; if(!ctx) return;
    const acc='#'+('000000'+(accent>>>0).toString(16)).slice(-6);
    // Image tron: the show's Titantron art is the base (it already carries the logo), the pulse
    // glow + scanline sweep play over it, and the entrance banner still draws on top. No image:
    // the old procedural label path, unchanged.
    const img=(typeof window!=='undefined'?window.__arenaTronImage:null);
    const hasImg=!!(img && img.complete && img.naturalWidth);
    if(hasImg){ ctx.drawImage(img,0,0,512,256); }
    else { ctx.fillStyle='#05060a'; ctx.fillRect(0,0,512,256); }
    const pulse=0.55+0.45*Math.sin(t*2.2);
    const grd=ctx.createRadialGradient(256,128,10,256,128,300); grd.addColorStop(0,acc); grd.addColorStop(1,'#05060a');
    ctx.globalAlpha=(hasImg?0.10:0.25)+0.25*pulse; ctx.fillStyle=grd; ctx.fillRect(0,0,512,256); ctx.globalAlpha=1;
    // scanline sweep
    const sy=(t*80)%256; ctx.globalAlpha=0.15; ctx.fillStyle=acc; ctx.fillRect(0,sy,512,3); ctx.globalAlpha=1;
    if(mode==='entrance'){ ctx.font='bold 110px Arial Black, sans-serif'; ctx.textAlign='center'; ctx.textBaseline='middle';
      ctx.fillStyle=acc; ctx.shadowColor=acc; ctx.shadowBlur=20+30*pulse; ctx.fillText(nameText,256,110);
      ctx.font='bold 34px Arial'; ctx.fillStyle='#fff'; ctx.shadowBlur=8; ctx.fillText('NOW ENTERING', 256, 200); }
    else if(!hasImg){ ctx.font='bold 110px Arial Black, sans-serif'; ctx.textAlign='center'; ctx.textBaseline='middle';
      ctx.fillStyle=acc; ctx.shadowColor=acc; ctx.shadowBlur=20+30*pulse; ctx.fillText(label,256,128); }
    ctx.shadowBlur=0; if(tex) tex.needsUpdate=true;
  }""",
     'tron draw image-aware')

# --- F. Mat centre logo from the show's logo file -----------------------------
once("""    const tex = new THREE.CanvasTexture(C);
    tex.anisotropy = 8;  // max anisotropy for sharp reads at glancing angles
    return tex;""",
     """    const tex = new THREE.CanvasTexture(C);
    tex.anisotropy = 8;  // max anisotropy for sharp reads at glancing angles
    // 10. SHOW LOGO — the current show's logo image over the centre badge (the procedural
    // BANNON wordmark above stays as the fallback when the show has no logo file or it fails).
    try{ const _P=(window.ARENA_PRESETS||{})[window.ARENA_PRESET||'BUC']||{};
      if(_P.logo && typeof Image!=='undefined'){ const _im=new Image();
        _im.onload=function(){ try{ g.save(); g.globalAlpha=0.92; g.drawImage(_im,512-150,384-150,300,300); g.restore(); tex.needsUpdate=true; }catch(e){} };
        _im.src=_P.logo; } }catch(e){}
    return tex;""",
     'mat logo')

# --- G. Arena floor texture for flagship shows --------------------------------
once("""  const floor = new THREE.Mesh(new THREE.PlaneGeometry(26,20),
    new THREE.MeshStandardMaterial({ color:floorCol, roughness:0.72, metalness:0.18, envMapIntensity:0.7 }));""",
     """  const _floorImg=(window.ARENA_PRESETS && window.ARENA_PRESETS[window.ARENA_PRESET] || {}).floor;
  const _floorTex=(_floorImg && typeof THREE!=='undefined') ? (function(){ try{ const t=new THREE.TextureLoader().load(_floorImg); t.anisotropy=4; return t; }catch(e){ return null; } })() : null;
  const floor = new THREE.Mesh(new THREE.PlaneGeometry(26,20),
    new THREE.MeshStandardMaterial(_floorTex ? { map:_floorTex, roughness:0.72, metalness:0.18, envMapIntensity:0.7 } : { color:floorCol, roughness:0.72, metalness:0.18, envMapIntensity:0.7 }));""",
     'floor texture')

open(SRC, 'w').write(s)
print(f'wrote {SRC}: {orig_len} -> {len(s)} bytes (+{len(s)-orig_len})')
