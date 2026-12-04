#!/usr/bin/env python3
"""Byte-exact splice for Procedural Bannon #2 legacy attire.

Applies the IDENTICAL edit to BANNON_v150.html and BANNON_v150.src.html
(both fetched from muse/web-upgrade). Asserts each anchor occurs exactly
once per file; aborts without writing on any mismatch.
"""
import hashlib
import sys

OLD_BANNON_LINE = (
    "  BANNON:          [ {id:'BANNON_HEAVYWEIGHT',label:'Heavyweight',"
    "url:'assets/models/BANNON_muscular_skinned.glb'}, "
    "{id:'BANNON_entrance1',label:'Muscular',"
    "url:'assets/models/BANNON_muscular_skinned.glb'}, "
    "{id:'BANNON_ring2',label:'Repaired',"
    "url:'assets/models/BANNON_repaired.glb'}, "
    "{id:'BANNON_entrance2',label:'Muscular Rig28',"
    "url:'assets/models/BANNON_muscular_rig28.glb'}],"
)

NEW_BANNON_BLOCK = (
    "  // Procedural Bannon #2 (owner 2026-11-21): the generic BANNON rig body from the animation proof\n"
    "  // videos (BANNON_repaired.glb) as a legacy attire. It lives in this list so altModelUrl()\n"
    "  // resolves it at fight setup, but altsFor() holds it at the VERY BACK of BANNON's attire list\n"
    "  // (after the Retro procedural body) — never in the GLB-attire run. Same GLB as BANNON_ring2\n"
    "  // 'Repaired' (kept — owner LAW: never drop generated content); that one is the mid-list attire,\n"
    "  // this one is the deliberate last-slot legacy pick.\n"
    "  BANNON:          [ {id:'BANNON_HEAVYWEIGHT',label:'Heavyweight',"
    "url:'assets/models/BANNON_muscular_skinned.glb'}, "
    "{id:'BANNON_entrance1',label:'Muscular',"
    "url:'assets/models/BANNON_muscular_skinned.glb'}, "
    "{id:'BANNON_ring2',label:'Repaired',"
    "url:'assets/models/BANNON_repaired.glb'}, "
    "{id:'BANNON_entrance2',label:'Muscular Rig28',"
    "url:'assets/models/BANNON_muscular_rig28.glb'}, "
    "{id:'BANNON_PROCEDURAL_2',label:'Procedural Bannon #2',"
    "url:'assets/models/BANNON_repaired.glb'}],"
)

OLD_ALTSFOR = """window.altsFor = function(name){
  const k=String(name||'').toUpperCase();
  // 'Default' = the character's AAA GLB model (never the procedural body). The procedural/Three.js body
  // is relegated to the LAST option ('Retro') — an opt-in legacy/nostalgia attire, so it's never seen
  // during normal play/testing unless deliberately picked.
  // Attire layers, in order: Default (AAA GLB) -> character alts -> MDickie Base (a shared low-poly
  // MDickie-style base body mapped to the character by archetype/real-wrestler inspiration — a rung
  // ABOVE the procedural body, for anyone who otherwise only has the legacy look) -> Retro (procedural).
  // order: Default (main GLB) -> GLB alternate attires (attire 2,3,…) -> persona/recolor alts ->
  // MDickie Base -> Retro (procedural).
  const glbAttires = (window.CHAR_ALT_MODELS && window.CHAR_ALT_MODELS[k]) ? window.CHAR_ALT_MODELS[k].map(a=>({id:a.id,label:a.label,glb:true,url:a.url})) : [];
  return [{ id:null, label:'Default (Attire 1)' }].concat(glbAttires, window.CHAR_ALTS[k]||[], [{ id:'MDICKIE', label:'MDickie Base' }, { id:'PROCEDURAL', label:'Procedural (legacy)' }]);
};"""

NEW_ALTSFOR = """window.altsFor = function(name){
  const k=String(name||'').toUpperCase();
  // 'Default' = the character's AAA GLB model (never the procedural body). The procedural/Three.js body
  // is relegated to the BACK of the list ('Retro') — an opt-in legacy/nostalgia attire, so it's never seen
  // during normal play/testing unless deliberately picked. (BANNON has one more legacy slot after it —
  // Procedural Bannon #2, the proof-video rig body; see below.)
  // Attire layers, in order: Default (AAA GLB) -> character alts -> MDickie Base (a shared low-poly
  // MDickie-style base body mapped to the character by archetype/real-wrestler inspiration — a rung
  // ABOVE the procedural body, for anyone who otherwise only has the legacy look) -> Retro (procedural).
  // order: Default (main GLB) -> GLB alternate attires (attire 2,3,…) -> persona/recolor alts ->
  // MDickie Base -> Retro (procedural) -> Procedural Bannon #2 (BANNON only).
  // Procedural Bannon #2 is filtered OUT of the GLB-attire run and appended at the very back, so it
  // only ever appears when the player deliberately cycles to the last slot.
  const glbAttires = (window.CHAR_ALT_MODELS && window.CHAR_ALT_MODELS[k]) ? window.CHAR_ALT_MODELS[k].filter(a=>a.id!=='BANNON_PROCEDURAL_2').map(a=>({id:a.id,label:a.label,glb:true,url:a.url})) : [];
  const tail = [{ id:'MDICKIE', label:'MDickie Base' }, { id:'PROCEDURAL', label:'Procedural (legacy)' }];
  if (k==='BANNON' && window.CHAR_ALT_MODELS && window.CHAR_ALT_MODELS.BANNON) {
    const p2 = window.CHAR_ALT_MODELS.BANNON.find(a=>a.id==='BANNON_PROCEDURAL_2');
    if (p2) tail.push({ id:p2.id, label:p2.label, glb:true, url:p2.url });
  }
  return [{ id:null, label:'Default (Attire 1)' }].concat(glbAttires, window.CHAR_ALTS[k]||[], tail);
};"""


def splice(path):
    with open(path, "r", encoding="utf-8") as f:
        text = f.read()
    n1 = text.count(OLD_BANNON_LINE)
    n2 = text.count(OLD_ALTSFOR)
    assert n1 == 1, f"{path}: BANNON line anchor count {n1} (want 1)"
    assert n2 == 1, f"{path}: altsFor anchor count {n2} (want 1)"
    assert "BANNON_PROCEDURAL_2" not in text, f"{path}: edit already applied?"
    text = text.replace(OLD_BANNON_LINE, NEW_BANNON_BLOCK, 1)
    text = text.replace(OLD_ALTSFOR, NEW_ALTSFOR, 1)
    with open(path, "w", encoding="utf-8") as f:
        f.write(text)
    import os
    nbytes = os.path.getsize(path)
    h = hashlib.sha256(text.encode("utf-8")).hexdigest()
    print(f"{path}: spliced OK, {nbytes} bytes on disk, sha256 {h}")
    return h


def main():
    for path in ("BANNON_v150.html", "BANNON_v150.src.html"):
        splice(path)
    # The edited regions must stay identical between dist and src.
    import subprocess
    a = subprocess.run(["sed", "-n", "8230,8330p", "BANNON_v150.html"],
                       capture_output=True, text=True).stdout
    b = subprocess.run(["sed", "-n", "8230,8330p", "BANNON_v150.src.html"],
                       capture_output=True, text=True).stdout
    assert a == b, "edited regions DIVERGE between dist and src"
    print("edited regions identical between dist and src: OK")


if __name__ == "__main__":
    main()
