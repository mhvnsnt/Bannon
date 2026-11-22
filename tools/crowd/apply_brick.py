#!/usr/bin/env python3
"""apply_brick.py — splice the crowd-upgrade changes into the 2K-REAL brick.

Applies to THREE files (the brick must stay byte-identical in src + dist,
and the standalone brick is what the harness evaluates):
  * tools/crowd/BANNON_CROWD_2K_REAL.html (standalone)
  * BANNON_v150.html (dist — embedded copy)
  * BANNON_v150.src.html (src — embedded copy)
Plus two engine-only splices (dist + src, NOT the brick):
  * the playability brick's setCrowdMode allowlist ('2k-real' accepted)
  * applyArena's default crowd ('2k-real' instead of '2k')

Every replacement asserts its OLD string occurs EXACTLY ONCE in each target
file — a miss means the base moved and the splice must be re-derived, never
forced. Verifies: brick byte-identical in src + dist after the splice, and
the extracted <script> passes `node --check`.

Usage: python3 tools/crowd/apply_brick.py   (run from anywhere; splices the
v1.3.0 crowd-upgrade changes into the brick + engine files IN PLACE.
Idempotent only on the v1.2.0 base — every replacement asserts its OLD
string occurs exactly once, so re-running on an already-spliced tree
aborts instead of double-applying.)
"""
import os
import subprocess
import sys

# Repo layout: this script lives in tools/crowd/; the repo root is three up.
ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

# ---------------------------------------------------------------- registry
REGISTRY_OLD = """var BODY_REGISTRY = {
  M_00: { cls: 'man',   weight: 7.0, hMin: 165, hMax: 185, status: 'missing', glb: null },
  M_01: { cls: 'man',   weight: 7.0, hMin: 165, hMax: 185, status: 'missing', glb: null },
  M_02: { cls: 'man',   weight: 7.0, hMin: 165, hMax: 185, status: 'missing', glb: null },
  M_03: { cls: 'man',   weight: 7.0, hMin: 165, hMax: 185, status: 'missing', glb: null },
  M_04: { cls: 'man',   weight: 7.0, hMin: 165, hMax: 185, status: 'missing', glb: null },
  M_05: { cls: 'man',   weight: 7.0, hMin: 165, hMax: 185, status: 'missing', glb: null },
  M_06: { cls: 'man',   weight: 7.0, hMin: 165, hMax: 185, status: 'missing', glb: null },
  F_00: { cls: 'woman', weight: 9.0, hMin: 155, hMax: 180, status: 'missing', glb: null },
  F_01: { cls: 'woman', weight: 9.0, hMin: 155, hMax: 180, status: 'missing', glb: null },
  F_02: { cls: 'woman', weight: 9.0, hMin: 155, hMax: 180, status: 'missing', glb: null },
  F_03: { cls: 'woman', weight: 9.0, hMin: 155, hMax: 180, status: 'missing', glb: null },
  C_00: { cls: 'child', weight: 3.3, hMin: 110, hMax: 130, status: 'present', glb: 'C_00_textured.glb',
          notes: 'textured body (RAW shirt), flat head — no h0 texture exists; no normals' },
  C_01: { cls: 'child', weight: 3.3, hMin: 110, hMax: 130, status: 'missing', glb: null },
  C_02: { cls: 'child', weight: 3.3, hMin: 110, hMax: 130, status: 'missing', glb: null }
};"""

MEN = ['M_00', 'M_01', 'M_02', 'M_03', 'M_04', 'M_05', 'M_06']
WOMEN = ['F_00', 'F_01', 'F_02', 'F_03']
CHILDREN = ['C_00', 'C_01', 'C_02']


def registry_new():
    lines = ['var BODY_REGISTRY = {']
    for m in MEN:
        lines.append(f"  {m}: {{ cls: 'man', weight: 7.0/3, hMin: 165, hMax: 185, status: 'present', glb: '{m}_textured.glb' }},")
        lines.append(f"  {m}_h1: {{ cls: 'man', weight: 7.0/3, hMin: 165, hMax: 185, status: 'present', glb: '{m}_h1_textured.glb', base: '{m}' }},")
        lines.append(f"  {m}_h2: {{ cls: 'man', weight: 7.0/3, hMin: 165, hMax: 185, status: 'present', glb: '{m}_h2_textured.glb', base: '{m}' }},")
    for f in WOMEN:
        lines.append(f"  {f}: {{ cls: 'woman', weight: 4.5, hMin: 155, hMax: 180, status: 'present', glb: '{f}_textured.glb' }},")
        lines.append(f"  {f}_h1: {{ cls: 'woman', weight: 4.5, hMin: 155, hMax: 180, status: 'present', glb: '{f}_h1_textured.glb', base: '{f}' }},")
    for c in CHILDREN:
        if c == 'C_00':
            lines.append(f"  {c}: {{ cls: 'child', weight: 3.3, hMin: 110, hMax: 130, status: 'present', glb: '{c}_textured.glb',")
            lines.append("          notes: 'textured body (RAW shirt) + real face (h0 color + normal)' },")
        else:
            lines.append(f"  {c}: {{ cls: 'child', weight: 3.3, hMin: 110, hMax: 130, status: 'present', glb: '{c}_textured.glb' }},")
    lines[-1] = lines[-1].rstrip(',')  # no trailing comma on the last entry
    lines.append('};')
    return '\n'.join(lines)


# ------------------------------------------------------- brick replacements
BRICK_REPLACEMENTS = [
    ('header HTML comment', """<!-- CROWD MODE (PR #171 hook): window.BANNON_CROWD_MODE — '2k' (default) or 'kaykit' -->
<!-- (opt-in). The brick mirrors the mode there so the playability brick's KayKit hook -->
<!-- delegates to window.BANNON_2K_CROWD.init(arenaGroup) when the 2K crowd is on. -->
<!-- 'auto' is accepted for compatibility and means the default ('2k'). -->
<!--
     2K-REAL (CROWD lane, 2026-11-21) — this brick SUPERSEDES PR #177. It carries
     #177's crowd system VERBATIM (CROWD_DEFS bowl profiles, seat layout +
     ramp-clear corridor, mode wiring, bowl-transform adoption, kill switch)
     and adds ONE thing: a real-model fan factory ('2k-real' mode) that loads
     the real 2K26 Audience bodies instead of building procedural fans.
     BODY REGISTRY (decoded from Crowd00.jsfb — see docs/crowd/CROWD_2K_REAL.md):
     14 bodies; 1 IN HAND (C_00, child 110-130 cm — textured body, flat head,
     no normals) and 13 MISSING (M_00-M_06, F_00-F_03, C_01-C_02 — stuck in
     sparse-CAK holes). '2k-real' is an OPT-IN PREVIEW: with only a child body
     in hand, a C_00-only crowd would be a crowd of children, so the DEFAULT
     stays '2k' (procedural fans on the 2K layout) until the adult bodies land
     — and missing bodies are NEVER silently replaced by procedural fans in
     '2k-real' mode. Do NOT load this brick together with #177's brick: it
     refuses to install if BANNON_CROWD_2K already exists. -->""",
     """<!-- CROWD MODE (PR #171 hook): window.BANNON_CROWD_MODE — '2k-real' (default), '2k' or 'kaykit' -->
<!-- (opt-in). The brick mirrors the mode there so the playability brick's KayKit hook -->
<!-- delegates to window.BANNON_2K_CROWD.init(arenaGroup) when the 2K crowd is on. -->
<!-- 'auto' is accepted for compatibility and means the default ('2k-real'). -->
<!--
     2K-REAL (CROWD lane, 2026-11-21; crowd-upgrade lane, 2026-11-22) — this
     brick SUPERSEDES PR #177. It carries #177's crowd system VERBATIM
     (CROWD_DEFS bowl profiles, seat layout + ramp-clear corridor, mode
     wiring, bowl-transform adoption, kill switch) and adds ONE thing: a
     real-model fan factory ('2k-real' mode) that loads the real 2K26
     Audience bodies instead of building procedural fans.
     BODY REGISTRY (decoded from Crowd00.jsfb — see docs/crowd/CROWD_2K_REAL.md):
     all 14 bodies IN HAND, textured + faced (32 head variants: every h0,
     most h1, Man h2 — each a real head mesh + real textures from
     bakedfile01.cak). '2k-real' IS the default crowd. '2k' (procedural
     fans on the 2K layout) is the legacy option, 'kaykit' the fantasy
     opt-in. Do NOT load this brick together with #177's brick: it
     refuses to install if BANNON_CROWD_2K already exists. -->"""),
    ('VERSION', "var VERSION = '1.2.0-2kcrowd-real';",
     "var VERSION = '1.3.0-2kcrowd-real';"),
    ('v1.2.0 header comment', """   v1.2.0 (2K-REAL): + '2k-real' mode — the same seats/bowl/corridor, but the
   fans are REAL 2K26 Audience bodies (BODY_REGISTRY; 1 of 14 in hand: C_00).
   Opt-in preview, honestly labelled; the default stays '2k' until the adult
   bodies land. Missing bodies are never replaced by procedural fans.""",
     """   v1.2.0 (2K-REAL): + '2k-real' mode — the same seats/bowl/corridor, but the
   fans are REAL 2K26 Audience bodies (BODY_REGISTRY; 1 of 14 in hand: C_00).
   Opt-in preview, honestly labelled; the default stays '2k' until the adult
   bodies land. Missing bodies are never replaced by procedural fans.
   v1.3.0 (crowd-upgrade): all 14 bodies in hand, textured + faced (32 head
   variants) — '2k-real' is now the DEFAULT crowd. '2k' (procedural) is the
   legacy option; KayKit stays the fantasy opt-in."""),
    ('mode comment + normalizeMode', """// --- crowd mode: '2k' is the DEFAULT (Mars 2026-11-20); 'kaykit' is opt-in ---
// '2k-real' is a second opt-in: the same 2K crowd, but the fans are REAL 2K26
// Audience bodies (BODY_REGISTRY — 1 of 14 in hand, so a PREVIEW, honestly
// labelled in the picker). The default stays '2k' until the adult bodies land.
// Persisted in localStorage 'bannon_crowd_mode' and mirrored to
// window.BANNON_CROWD_MODE so the playability brick (PR #171) and its KayKit
// hook see the same mode ('2k' delegates to BANNON_2K_CROWD.init).
// 'auto' is accepted for compatibility and means the default ('2k').
var MODE_KEY = 'bannon_crowd_mode';
function normalizeMode(m){ return (m === 'kaykit') ? 'kaykit' : (m === '2k-real' ? '2k-real' : '2k'); }""",
     """// --- crowd mode: '2k-real' is the DEFAULT (Mars 2026-11-22); '2k' is the ---
// legacy procedural option, 'kaykit' the fantasy opt-in. '2k-real' seats
// REAL 2K26 Audience bodies (BODY_REGISTRY — all 14 in hand, textured +
// faced, 32 head variants). Persisted in localStorage 'bannon_crowd_mode'
// and mirrored to window.BANNON_CROWD_MODE so the playability brick
// (PR #171) and its KayKit hook see the same mode ('2k' delegates to
// BANNON_2K_CROWD.init). 'auto' is accepted for compatibility and means
// the default ('2k-real').
var MODE_KEY = 'bannon_crowd_mode';
function normalizeMode(m){ return (m === 'kaykit') ? 'kaykit' : (m === '2k' ? '2k' : '2k-real'); }"""),
    ('readMode fallback', """  try{ var w = window.BANNON_CROWD_MODE; if (w === '2k' || w === 'kaykit' || w === '2k-real' || w === 'auto') return normalizeMode(w); }catch(e){}
  return '2k';
}""",
     """  try{ var w = window.BANNON_CROWD_MODE; if (w === '2k' || w === 'kaykit' || w === '2k-real' || w === 'auto') return normalizeMode(w); }catch(e){}
  return '2k-real';
}"""),
    ('setCrowdMode log', """  log('crowd mode -> ' + crowdMode + (crowdMode === 'kaykit' ? ' (KayKit fantasy crowd, opt-in)' : crowdMode === '2k-real' ? ' (REAL 2K26 bodies — PREVIEW, 1 of 14 bodies in hand)' : ' (2K crowd, default)'));""",
     """  log('crowd mode -> ' + crowdMode + (crowdMode === 'kaykit' ? ' (KayKit fantasy crowd, opt-in)' : crowdMode === '2k-real' ? ' (REAL 2K26 bodies — all 14 in hand, default)' : ' (2K crowd, procedural legacy)'));"""),
    ('registry header comment', """// The registry is the plug-in point: when a body lands, flip its status to
// 'present', point `glb` at the converted file, and it joins the mix — no
// other code changes. MISSING bodies are never substituted: the weighted pick
// runs over PRESENT bodies only, and the picker/status report the mix honestly
// (today: 1 of 14, C_00 only). CAK source for every body (bakedfile01.cak —
// the missing ones sit in sparse-CAK holes): Audience/Man_0X/M_0X.mcd,
// Audience/Female_0X/F_0X.mcd, Audience/Child_0X/C_0X.mcd (+ .mtls each).""",
     """// ALL 14 bodies are IN HAND (2026-11-22, crowd-upgrade lane), textured +
// faced — 32 registry entries: every head variant is its own real head mesh
// + real textures (children h0; women h0+h1; men h0+h1+h2). A body's weight
// is SPLIT equally across its variants (men 7.0/3, women 9.0/2) so the class
// mix stays ~52/38/10 and no body is over-represented. `base` names the base
// body a variant belongs to (h0 entries omit it — the id IS the base).
// CAK source for every body (bakedfile01.cak): Audience/Man_0X/M_0X.mcd,
// Audience/Female_0X/F_0X.mcd, Audience/Child_0X/C_0X.mcd (+ .mtls each)."""),
    ('BODY_REGISTRY', REGISTRY_OLD, registry_new()),
    ('presentBaseCount helper', """function presentBodies(){
  var out = [];
  for (var id in BODY_REGISTRY){ if (BODY_REGISTRY[id].status === 'present') out.push(id); }
  return out;
}""",
     """function presentBodies(){
  var out = [];
  for (var id in BODY_REGISTRY){ if (BODY_REGISTRY[id].status === 'present') out.push(id); }
  return out;
}
// Distinct BASE bodies present (variants share a base — 32 entries, 14 bases).
function presentBaseCount(){
  var seen = {};
  presentBodies().forEach(function(id){ seen[BODY_REGISTRY[id].base || id] = 1; });
  return Object.keys(seen).length;
}"""),
    ('bakeRealBody head detection', """    if (m.name && m.name.indexOf('_h0') !== -1) head = rec;""",
     """    if (m.name && /_h[012]/.test(m.name)) head = rec; // head mesh: _h0/_h1/_h2 variant"""),
    ('buildReal log', """  log('baked ' + fans.length + ' REAL fans (' + JSON.stringify(mix) + ') in ' + ims.length + ' instanced meshes — def ' + defId + ' / ' + quality + ' / bowl ' + (CROWD_DEFS[defId]||{}).bowl + ' @' + matrixScale(bowlMatrix).toFixed(2) + ' (' + bowlSource + ') — PREVIEW: ' + presentBodies().length + ' of 14 bodies in hand');""",
     """  log('baked ' + fans.length + ' REAL fans (' + JSON.stringify(mix) + ') in ' + ims.length + ' instanced meshes — def ' + defId + ' / ' + quality + ' / bowl ' + (CROWD_DEFS[defId]||{}).bowl + ' @' + matrixScale(bowlMatrix).toFixed(2) + ' (' + bowlSource + ') — ' + presentBodies().length + ' head variants in the mix (' + presentBaseCount() + ' of 14 base bodies)');"""),
    ('status() body counts', """           realBodiesPresent: presentBodies().length, realBodiesMissing: 14 - presentBodies().length,""",
     """           realBodiesPresent: presentBaseCount(), realVariantsPresent: presentBodies().length,
           realBodiesMissing: 14 - presentBaseCount(),"""),
    ('picker header', """    '<div style="font-size:12px;color:#9a9aa8;margin-bottom:18px;">Who fills the arena. The 2K crowd is the default; the KayKit fantasy crowd is an option. The real-2K26-body crowd is a preview — 1 of 14 bodies so far.</div>' +""",
     """    '<div style="font-size:12px;color:#9a9aa8;margin-bottom:18px;">Who fills the arena. The real crowd is the default — all 14 real bodies, textured and faced. The procedural 2K crowd and the KayKit fantasy crowd are options.</div>' +"""),
    ('picker cards', """    crowdCardHtml('2k', 'WWE 2K Crowd', 'Seated humanoid fans in the real 2K19 bowl layout — colourful shirts, signs, phone lights, heat-driven cheers and the stadium wave. The default.') +
    crowdCardHtml('kaykit', 'KayKit Fantasy Crowd', 'The original front row — knights, rogues, barbarians, mages and skeletons. An option, not the default.') +
    crowdCardHtml('2k-real', 'WWE 2K26 Real Crowd — PREVIEW', 'Real 2K26 Audience models on the 2K bowl — a pipeline preview. Only 1 of 14 bodies is in hand (C_00, a child), so every fan is that body for now; the default flips to real bodies when the adult bodies land. Textured body, flat head (no head texture exists yet).');""",
     """    crowdCardHtml('2k-real', 'Real Crowd', 'Real 2K26 Audience models on the 2K bowl — all 14 bodies, textured and faced, 32 head variants. The default.') +
    crowdCardHtml('2k', '2K Crowd (Procedural)', 'Seated humanoid fans in the real 2K19 bowl layout — colourful shirts, signs, phone lights, heat-driven cheers and the stadium wave. Legacy option; the real crowd is the default.') +
    crowdCardHtml('kaykit', 'KayKit Fantasy Crowd', 'The original front row — knights, rogues, barbarians, mages and skeletons. An option, not the default.');"""),
    ('console log', """try{ console.log('%c[BANNON_CROWD_2K] live v' + VERSION + ' — 2K crowd is the DEFAULT (KayKit opt-in via crowd picker; 2k-real is the real-2K26-body PREVIEW, 1 of 14 bodies). setCrowdMode("kaykit") for the fantasy crowd; setEnabled(false) restores the old crowd.', 'color:#ff7a1a'); }catch(e){}""",
     """try{ console.log('%c[BANNON_CROWD_2K] live v' + VERSION + ' — real 2K26 bodies are the DEFAULT crowd (all 14 in hand, 32 head variants; procedural 2K + KayKit opt-in via crowd picker). setCrowdMode("2k") for the procedural crowd; setEnabled(false) restores the old crowd.', 'color:#ff7a1a'); }catch(e){}"""),
]

# ------------------------------------------------------ engine-only splices
# The playability allowlist exists in BOTH files; applyArena exists ONLY in
# the dist (pre-existing src/dist drift — the whole applyArena "room" block
# is absent from src, so there is nothing to splice there).
ENGINE_REPLACEMENTS_BOTH = [
    ('playability setCrowdMode allowlist', """    // Crowd mode: 'auto' (instanced + progressive KayKit), 'kaykit' (same for now),
    // '2k' (WWE 2K crowd when registered — falls back to 'auto' until then).
    setCrowdMode: function(m){
      if (m === 'auto' || m === 'kaykit' || m === '2k'){ window.BANNON_CROWD_MODE = m; return true; }
      return false;
    },""",
     """    // Crowd mode: 'auto' (the default — real 2K26 bodies), 'kaykit' (fantasy),
    // '2k' (procedural 2K crowd), '2k-real' (real 2K26 bodies, the default).
    setCrowdMode: function(m){
      if (m === 'auto' || m === 'kaykit' || m === '2k' || m === '2k-real'){ window.BANNON_CROWD_MODE = m; return true; }
      return false;
    },"""),
]
ENGINE_REPLACEMENTS_DIST_ONLY = [
    ('applyArena default crowd', """        // '2k' = procedural fans on the real 2K seat layout (the
        // default). NEVER force '2k-real' here: with only the C_00
        // child body in hand it would be a crowd of children. The
        // parent may pass crowdMode:'2k-real' once adult bodies land.
        var want = crowdMode || '2k';""",
     """        // '2k-real' = real 2K26 Audience bodies on the real 2K seat
        // layout (the default — all 14 bodies in hand, textured +
        // faced). '2k' = procedural fans on the same layout (legacy
        // option, never the default).
        var want = crowdMode || '2k-real';"""),
]


def apply_all(text, replacements, label):
    for name, old, new in replacements:
        n = text.count(old)
        if n != 1:
            raise SystemExit(f'{label}: replacement {name!r} found {n}x '
                             f'(want exactly 1) — base moved, re-derive.')
        text = text.replace(old, new)
        print(f'  {label}: {name} OK')
    return text


def brick_region(text):
    marker = '<!-- BANNON · 2K CROWD (web-upgrade workstream'
    i = text.find(marker)
    if i == -1:
        raise SystemExit('brick marker not found')
    return text[i:text.find('</script>', i) + len('</script>')]


def main():
    # 1. Standalone brick.
    p = os.path.join(ROOT, 'tools', 'crowd', 'BANNON_CROWD_2K_REAL.html')
    sa = open(p, encoding='utf-8').read()
    sa = apply_all(sa, BRICK_REPLACEMENTS, 'standalone brick')
    open(p, 'w', encoding='utf-8').write(sa)
    # 2. Engine files: brick replacements + engine-only splices.
    outs = {}
    for name in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        text = open(os.path.join(ROOT, name), encoding='utf-8').read()
        text = apply_all(text, BRICK_REPLACEMENTS, name + ' [brick]')
        text = apply_all(text, ENGINE_REPLACEMENTS_BOTH, name + ' [engine]')
        if name == 'BANNON_v150.html':
            text = apply_all(text, ENGINE_REPLACEMENTS_DIST_ONLY,
                             name + ' [engine-dist-only]')
        outs[name] = text
        open(os.path.join(ROOT, name), 'w', encoding='utf-8').write(text)
    # 3. Brick byte-identical in src + dist.
    ra = brick_region(outs['BANNON_v150.src.html'])
    rb = brick_region(outs['BANNON_v150.html'])
    assert ra == rb, 'brick region differs between src and dist after splice!'
    print(f'brick byte-identical in src + dist ({len(ra)} bytes)')
    # 4. node --check on the extracted script.
    js = sa[sa.find('<script>') + len('<script>'):sa.rfind('</script>')]
    import tempfile
    tmp = tempfile.mktemp(suffix='_brick_check.js')
    open(tmp, 'w', encoding='utf-8').write(js)
    r = subprocess.run(['node', '--check', tmp], capture_output=True, text=True)
    if r.returncode != 0:
        print(r.stderr)
        raise SystemExit('node --check FAILED on the spliced brick')
    print('node --check clean on the spliced brick')
    os.remove(tmp)
    print('SPLICE DONE — brick + engine files updated in place')
    return 0


if __name__ == '__main__':
    sys.exit(main())
