#!/usr/bin/env python3
"""Apply the CAW-templates (i1) patch to BANNON_v150.html + BANNON_v150.src.html.

Edits (identical in both files):
1. NEW module BANNON_CAW_TEMPLATES before BANNON_CAW_FRONT — loads
   assets/creation/caw-templates-2k26.json; apply(charId) pre-fills body + moveset.
2. BANNON_CAW_FRONT.renderTemplates() — data-driven 200-template picker (WITH MOVESET /
   BODY ONLY groups); falls back to the 6 legacy shapes if the JSON is unreachable.
3. BANNON_CAW_FRONT.applyTemplate2k() + wireGrid hook for data-cf="tpl2k".
4. INFO tab: BASE TEMPLATE provenance row (template + moveset summary).
5. startEditor() idempotent open: #cawBtn is a toggle — a template re-pick with
   the drawer already open must not close the editor it just filled (playtest #3).

Every replacement asserts a unique exact match before replacing; aborts otherwise.
"""
import sys

# ---------------------------------------------------------------- module (edit 1)
MODULE = """<script>
// ============================================================================================
// BANNON_CAW_TEMPLATES — the 200 2K26 CAW TEMPLATE SLOTS (charIds 3000-3199) as creation
// starting points, the WWE way. Data: assets/creation/caw-templates-2k26.json (audit wave-1
// JSON + the decoded CharMoveSetDataTable.jsfb). 100 templates carry a real 2K26 moveset
// (3000-3099, 13 distinct variants); 100 are body-only (3100-3199). A template pick
// pre-fills BOTH halves: the body preset (f.shape) + the moveset preset (the curated-109
// view: Bannon slot -> {2K26 move_id, display name}, stored per-CAW in localStorage
// bannon_caw_movesets_v1). Templates stay UNNAMED — they are not roster characters.
// Provenance rides in f.spec (cawTemplate / movesetTemplate) so it persists in DNA saves
// (BANNON_DNA clones spec value-only) and the full moveset re-derives from the data file.
// Clip resolution is NOT done here: no 2K26 move name matches an engine clip name (0/210
// vs clips_available.json) — the stored move_ids join to assets/moves/2k26/animit-move-map.json
// for the clip program. Body presets are Bannon-side starting points (see the JSON _meta).
// ============================================================================================
window.BANNON_CAW_TEMPLATES=(function(){
  var DATA=null, BY_ID={}, LOAD_P=null;
  var LS='bannon_caw_movesets_v1';
  function keyOf(name){ return String(name||'BANNON').toUpperCase().replace(/[^A-Z0-9]/g,'_'); }
  function load(){
    if(DATA) return Promise.resolve(DATA);
    if(LOAD_P) return LOAD_P;
    var cdn=window.MODEL_CDN_BASE||'https://raw.githubusercontent.com/mhvnsnt/Bannon/main/';
    var urls=['assets/creation/caw-templates-2k26.json', cdn+'assets/creation/caw-templates-2k26.json'];
    LOAD_P=(function next(i){
      if(i>=urls.length) return Promise.resolve(null);
      return fetch(urls[i]).then(function(r){ return r.ok?r.json():Promise.reject(); }).then(function(j){
        DATA=j; (j.templates||[]).forEach(function(t){ BY_ID[t.char_id]=t; });
        try{ console.log('%c[BANNON_CAW_TEMPLATES] '+(j.templates||[]).length+' 2K26 CAW templates ('+
          (j.templates||[]).filter(function(t){return t.has_moveset;}).length+' with movesets)','color:#7CFC00'); }catch(e){}
        return DATA;
      }).catch(function(){ return next(i+1); });
    })(0);
    return LOAD_P;
  }
  function get(id){ return BY_ID[+id]||null; }
  function all(){ return (DATA&&DATA.templates)||[]; }
  function variantOf(tpl){ return (tpl&&tpl.moveset_variant&&DATA&&DATA.variants)?DATA.variants[tpl.moveset_variant]:null; }
  function summary(id){
    var t=get(id); if(!t) return 'Template '+id;
    var s='TEMPLATE '+t.char_id+' · '+t.body_archetype;
    if(t.has_moveset) s+=' · '+(t.signature_moves||[]).join(' / ')+' · '+t.moveset_slots_assigned+' slots';
    else s+=' · BODY ONLY';
    return s;
  }
  function movesetFor(id){
    var t=get(id); if(!t||!t.has_moveset) return null;
    var v=variantOf(t);
    return { template_char_id:t.char_id, moveset_file:t.moveset_file, variant:t.moveset_variant,
      slots_assigned:t.moveset_slots_assigned, curated_109_filled:t.moveset_curated_109_filled,
      signature_moves:t.signature_moves||[], moveset_bannon:(v&&v.moveset_bannon)||{} };
  }
  function store(){ try{ return JSON.parse(localStorage.getItem(LS)||'{}'); }catch(e){ return {}; } }
  function write(m){ try{ localStorage.setItem(LS, JSON.stringify(m)); }catch(e){} }
  // apply(id) — the WWE-way template pick: body preset + moveset preset onto the P1 edit fighter.
  function apply(id){
    var t=get(id); if(!t) return null;
    try{
      var f=(typeof fighterFor==='function')?fighterFor('p1'):(window.fighters&&window.fighters[0]);
      if(f){
        f.shape=Object.assign(f.shape||{}, t.body||{});
        if(!f.spec) f.spec={};
        f.spec.cawTemplate=t.char_id;                  // DNA-persisted provenance (spec clones value-only)
        f.spec.movesetTemplate=t.has_moveset?t.char_id:0;
        f.cawTemplate=t.char_id; f.movesetTemplate=t.has_moveset?t.char_id:0;
        if(t.has_moveset){
          var m=store(); var k=keyOf(f.specName||(f.spec&&f.spec.name)||'BANNON');
          m[k]=movesetFor(t.char_id); m[k].applied_at=new Date().toISOString(); write(m);
        }
        if(window.restyleFighter) window.restyleFighter(f);
        if(window.enterCreatePreview) window.enterCreatePreview(0);
      }
    }catch(e){}
    try{ (window.toast||function(m){console.log('[CAW_TEMPLATE]',m);})(summary(t.char_id)); }catch(e){}
    return t;
  }
  function movesetForName(name){ try{ return store()[keyOf(name)]||null; }catch(e){ return null; } }
  // movesetForFighter(f) — spec.movesetTemplate first (DNA-persisted, survives renames),
  // then the name-keyed store. The full moveset always re-derives from the data file.
  function movesetForFighter(f){
    try{
      var tid=(f&&((f.spec&&f.spec.movesetTemplate)||f.movesetTemplate))||0;
      if(tid) return movesetFor(tid);
      var nm=f&&(f.specName||(f.spec&&f.spec.name));
      if(nm) return movesetForName(nm);
    }catch(e){}
    return null;
  }
  try{ load(); }catch(e){}
  return { load:load, get:get, all:all, summary:summary, movesetFor:movesetFor, apply:apply,
    movesetForName:movesetForName, movesetForFighter:movesetForFighter, variantOf:variantOf };
})();
console.log('%c[BANNON_CAW_TEMPLATES] 200 2K26 CAW templates — body + moveset presets','color:#7CFC00');
</script>
<script>"""

ANCHOR_MODULE = """</script>
<script>
// ============================================================================================
// BANNON_CAW_FRONT — WWE-2K CAW FRONT DOOR (owner spec 2026-07-24). Entering CAW must NOT dump you"""

REPL_MODULE = """</script>
""" + MODULE + """
// ============================================================================================
// BANNON_CAW_FRONT — WWE-2K CAW FRONT DOOR (owner spec 2026-07-24). Entering CAW must NOT dump you"""

# ---------------------------------------------------------------- renderTemplates (edit 2)
OLD_RENDER_TEMPLATES = """  function renderTemplates(){
    let h='<div style="display:flex;justify-content:space-between;align-items:center;padding:12px 14px;border-bottom:1px solid #ff7a1a55">'+
      '<b style="color:#7CFC00;font-size:15px;letter-spacing:2px">✚ PICK A BASE TEMPLATE</b>'+
      '<span><button data-cf="back" style="background:#14100c;border:1px solid #543;color:#ffd9a8;padding:6px 10px;border-radius:6px;cursor:pointer">◀ BACK</button> '+
      '<button data-cf="close" style="background:none;border:none;color:#ffd9a8;font-size:19px;cursor:pointer">✕</button></span></div>'+
      '<div style="flex:1;overflow-y:auto;min-height:0;padding:12px;display:grid;grid-template-columns:repeat(auto-fill,minmax(150px,1fr));gap:10px">';
    TEMPLATES.forEach((t,i)=>{ h+='<button data-cf="tpl" data-i="'+i+'" style="background:linear-gradient(160deg,#1e2416,#12180c);border:1px solid #7CFC0055;border-radius:9px;padding:18px 10px;cursor:pointer;color:#dfffcf;font:bold 12px ui-var(--f-mono);min-height:70px">'+esc(t[0])+'</button>'; });
    h+='</div>'; panel.innerHTML=h; wireGrid();
  }"""

NEW_RENDER_TEMPLATES = """  // 2K26 TEMPLATE PICKER (create_body_template, the WWE way): all 200 unnamed 2K26 CAW
  // template slots — 100 WITH a real 2K26 moveset, 100 body-only. A pick pre-fills the body
  // preset + the moveset preset. If the data file is unreachable (offline download), the
  // 6 legacy shapes below still work (body only).
  function renderTemplates(){
    var T=window.BANNON_CAW_TEMPLATES;
    var head='<div style="display:flex;justify-content:space-between;align-items:center;padding:12px 14px;border-bottom:1px solid #ff7a1a55">'+
      '<b style="color:#7CFC00;font-size:15px;letter-spacing:2px">✚ PICK A BASE TEMPLATE</b>'+
      '<span><button data-cf="back" style="background:#14100c;border:1px solid #543;color:#ffd9a8;padding:6px 10px;border-radius:6px;cursor:pointer">◀ BACK</button> '+
      '<button data-cf="close" style="background:none;border:none;color:#ffd9a8;font-size:19px;cursor:pointer">✕</button></span></div>';
    function renderLegacy(){
      var h=head+'<div style="flex:1;overflow-y:auto;min-height:0;padding:12px;display:grid;grid-template-columns:repeat(auto-fill,minmax(150px,1fr));gap:10px">';
      TEMPLATES.forEach((t,i)=>{ h+='<button data-cf="tpl" data-i="'+i+'" style="background:linear-gradient(160deg,#1e2416,#12180c);border:1px solid #7CFC0055;border-radius:9px;padding:18px 10px;cursor:pointer;color:#dfffcf;font:bold 12px ui-var(--f-mono);min-height:70px">'+esc(t[0])+'</button>'; });
      h+='</div>'; panel.innerHTML=h; wireGrid();
    }
    function tile(t){
      var sub=t.has_moveset? esc((t.signature_moves||[]).join(' · '))+' · '+t.moveset_slots_assigned+' slots' : 'BODY ONLY · no moveset';
      var bd=t.has_moveset?'#7CFC0055':'#ff7a1a55';
      return '<button data-cf="tpl2k" data-id="'+t.char_id+'" style="background:linear-gradient(160deg,#1e2416,#12180c);border:1px solid '+bd+';border-radius:9px;padding:12px 10px;cursor:pointer;color:#dfffcf;font:bold 12px ui-var(--f-mono);min-height:76px;text-align:left">'+
        'TEMPLATE '+t.char_id+
        '<div style="color:#9fd08a;font-weight:400;font-size:10px;margin-top:4px">'+esc(t.body_archetype)+'</div>'+
        '<div style="color:#8a9a7a;font-weight:400;font-size:9px;margin-top:3px">'+sub+'</div></button>';
    }
    function renderData(list){
      var withMs=list.filter(function(t){return t.has_moveset;}), bodyOnly=list.filter(function(t){return !t.has_moveset;});
      var h=head+
        '<div style="padding:8px 14px 0;color:#9a8;font-size:10px;letter-spacing:1px">200 UNNAMED 2K26 TEMPLATES · A PICK PRE-FILLS BODY + MOVESET</div>'+
        '<div style="flex:1;overflow-y:auto;min-height:0;padding:12px;display:grid;grid-template-columns:repeat(auto-fill,minmax(150px,1fr));gap:10px">';
      h+='<div style="grid-column:1/-1;color:#7CFC00;letter-spacing:2px;font-size:10px">WITH MOVESET · 2K26 PRESETS ('+withMs.length+')</div>';
      withMs.forEach(function(t){ h+=tile(t); });
      h+='<div style="grid-column:1/-1;color:#ff7a1a;letter-spacing:2px;margin-top:6px;font-size:10px">BODY ONLY · NO MOVESET ('+bodyOnly.length+')</div>';
      bodyOnly.forEach(function(t){ h+=tile(t); });
      h+='</div>'; panel.innerHTML=h; wireGrid();
    }
    if(T&&T.all().length){ renderData(T.all()); return; }
    if(T){ panel.innerHTML=head+'<div style="padding:28px;text-align:center;color:#9a8">Loading 2K26 templates…</div>'; wireGrid();
      T.load().then(function(){ if(T.all().length) renderData(T.all()); else renderLegacy(); }); return; }
    renderLegacy();
  }"""

# ---------------------------------------------------------------- applyTemplate (edit 3)
OLD_APPLY = """  function applyTemplate(tpl){ // apply base shape to the P1 edit fighter, then open the editor
    try{ var f=(typeof fighterFor==='function')?fighterFor('p1'):(window.fighters&&window.fighters[0]);
      if(f){ f.shape=Object.assign(f.shape||{}, tpl); if(window.restyleFighter) window.restyleFighter(f); if(window.enterCreatePreview) window.enterCreatePreview(0); } }catch(e){}
    startEditor();
  }"""

NEW_APPLY = """  function applyTemplate(tpl){ // LEGACY 6-shape path (data file unreachable) — body only, then open the editor
    try{ var f=(typeof fighterFor==='function')?fighterFor('p1'):(window.fighters&&window.fighters[0]);
      if(f){ f.shape=Object.assign(f.shape||{}, tpl); if(window.restyleFighter) window.restyleFighter(f); if(window.enterCreatePreview) window.enterCreatePreview(0); } }catch(e){}
    startEditor();
  }
  function applyTemplate2k(id){ // 2K26 template path — body preset + moveset preset, the WWE way
    try{ if(window.BANNON_CAW_TEMPLATES) window.BANNON_CAW_TEMPLATES.apply(id); }catch(e){}
    startEditor();
  }"""

OLD_WIRE_TPL = """    panel.querySelectorAll('[data-cf="tpl"]').forEach(b=>b.onclick=()=>applyTemplate(TEMPLATES[+b.dataset.i][1]));"""
NEW_WIRE_TPL = """    panel.querySelectorAll('[data-cf="tpl"]').forEach(b=>b.onclick=()=>applyTemplate(TEMPLATES[+b.dataset.i][1]));
    panel.querySelectorAll('[data-cf="tpl2k"]').forEach(b=>b.onclick=()=>applyTemplate2k(+b.dataset.id));"""

# ---------------------------------------------------------------- INFO tab row (edit 4)
OLD_INFO_ANCHOR = """    srow.appendChild(slab); srow.appendChild(sb); wrap.appendChild(srow);
    // ---------- SAVE tab: DNA recipe + fighter slots ----------"""

NEW_INFO_ANCHOR = """    srow.appendChild(slab); srow.appendChild(sb); wrap.appendChild(srow);
    // ---------- INFO tab: 2K26 template provenance (body + moveset preset) ----------
    const trow2=document.createElement('div'); trow2.style.cssText='margin:6px 0;padding:7px 8px;border:1px solid #7CFC0033;border-radius:5px;background:#0e1a08;';
    const tlab=document.createElement('div'); tlab.style.cssText='color:#7CFC00;font-weight:bold;letter-spacing:1px;font-size:10px;margin-bottom:3px;'; tlab.textContent='BASE TEMPLATE';
    const tval=document.createElement('div'); tval.id='cawTemplateInfo'; tval.style.cssText='color:#ffd9a8;font-size:11px;';
    syncers.push(()=>{ const f=F(); var ms=null; try{ ms=window.BANNON_CAW_TEMPLATES&&window.BANNON_CAW_TEMPLATES.movesetForFighter(f); }catch(e){}
      var tid=f&&((f.spec&&f.spec.cawTemplate)||f.cawTemplate)||0;
      if(!tid){ tval.textContent='— none (built from scratch)'; return; }
      var s='Template '+tid;
      if(ms) s+=' · '+(ms.signature_moves||[]).join(' / ')+' · '+ms.slots_assigned+' slots · '+Object.keys(ms.moveset_bannon||{}).length+' curated slots';
      else s+=' · body only';
      tval.textContent=s; });
    trow2.appendChild(tlab); trow2.appendChild(tval); cur.appendChild(trow2);
    // ---------- SAVE tab: DNA recipe + fighter slots ----------"""


# ---------------------------------------------------------------- startEditor idempotent (edit 5)
OLD_START_EDITOR = """  function startEditor(){ close();
    try{ var cb=document.getElementById('cawBtn'); if(cb){ cb.click(); return; } }catch(e){}
    try{ if(typeof openModelLab==='function') openModelLab(); }catch(e){}
  }"""

NEW_START_EDITOR = """  function startEditor(){ close();
    // IDEMPOTENT open: #cawBtn is a toggle — clicking it while the drawer is already
    // open CLOSES it. A template re-pick with the drawer open (the front door is
    // reachable above the drawer) must not close the editor it just filled. (i1.)
    try{ var dw=document.getElementById('cawWrap'); if(dw && dw.style.display==='block') return; }catch(e){}
    try{ var cb=document.getElementById('cawBtn'); if(cb){ cb.click(); return; } }catch(e){}
    try{ if(typeof openModelLab==='function') openModelLab(); }catch(e){}
  }"""


def patch(path):
    html = open(path, encoding="utf-8").read()
    edits = [
        ("module insert", ANCHOR_MODULE, REPL_MODULE),
        ("renderTemplates", OLD_RENDER_TEMPLATES, NEW_RENDER_TEMPLATES),
        ("applyTemplate", OLD_APPLY, NEW_APPLY),
        ("wireGrid tpl2k", OLD_WIRE_TPL, NEW_WIRE_TPL),
        ("INFO tab row", OLD_INFO_ANCHOR, NEW_INFO_ANCHOR),
        ("startEditor idempotent", OLD_START_EDITOR, NEW_START_EDITOR),
    ]
    for name, old, new in edits:
        n = html.count(old)
        if n != 1:
            sys.exit(f"{path}: {name}: expected 1 match, found {n} — ABORTING")
        html = html.replace(old, new)
        print(f"  {path}: {name} OK")
    open(path, "w", encoding="utf-8").write(html)
    print(f"  {path}: patched ({len(html)} bytes)")


if __name__ == "__main__":
    patch("BANNON_v150.src.html")
    patch("BANNON_v150.html")
    print("both files patched")
