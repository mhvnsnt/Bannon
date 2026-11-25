#!/usr/bin/env python3
"""Splice the lane-F branding + HUD + version + menu-flow brick into the
combined-proof engine, and apply the exact-string edits for the strings
the runtime brick cannot reach (closed-over code inside the 2K arena
brick, static HTML version labels).

Input : <repo-root>/BANNON_v150.html (the merged engine — anim-live,
        playability and performance bricks already spliced in by the
        merge job; see the marker guard in main())
Output: <repo-root>/BANNON_v150.html IN PLACE (+ BANNON_v150.src.html twin)

Brick, inserted before the LAST </html>:
  BRANDING_HUD  _frag_BANNON_BRANDING_HUD.js
                (Bannon brands on the arena presets, HUD match-only,
                one version everywhere, creator UI gated out of matches)

Text edits (exact strings, counts asserted — the 2K arena brick occurs
TWICE in this engine, so its strings are replaced x2, not x1):
  E1  <title> v151 -> v150                                  x1
  E2  CODEX version 'v91' -> 'v150'                         x1
  E3  menu footer "v77 · WWE 2K26 CONTROLS · VISCERAL PRO
      WRESTLING" -> "v150 · BANNON CONTROLS"                x1
  E4  __BANNON_BUILD__ placeholder -> 150 (stamped from the
      engine filename, the way CI stamps dist/BANNON.html)  x1
  E5  PREVIEW_OVERLAYS loses 'winnerMenu' (the win screen is
      a result screen, not an editor — it was gaining the
      "LIVE PREVIEW" chip from show())                      x1
  E6  Create-A-Show panel subtitle "WWE 2K26 · UNIVERSE
      SHOW BUILDER" -> "BANNON · UNIVERSE SHOW BUILDER"    x1
  E7  2K arena _add lines: Raw/SmackDown/WrestleMania/NXT
      (WWE 2K19) -> BUC/JPCW/AWE/The Proving Ground, with
      the rebrand-table accents                            x2 each
  E8  2K arena internal PRESETS lines: "RAW — 2K19" etc.
      -> BUC/JPCW/AWE/PROVING, with rebrand accents        x2 each
  E9  PROMO_VIBES taglines RED/BLUE BRAND, THE SHOWCASE,
      TAKEOVER -> UNDERGROUND, STRONG STYLE, GLOBAL
      SPECTACLE, PROVE IT                                   x2 each
  E10 screenTexture "2K ARENA" subline -> "BANNON ARENA"    x2

Guards: base sha asserted; every edit count asserted; brick marker
absent before splice, exactly x1 after; node --check on the fragment;
nothing appended after </html>; rerun is a no-op.
REPO VARIANT — runs on the VM merge job against the merged tree,
after splice_playability.py and splice_performance_fixes.py, then the
merge job rebuilds, tests, and pushes; the owner clicks Merge once;
deploy-vm auto-deploys.
Derived from the workspace splice_branding_hud.py by exact-string
replacement (make_repo_variants.py) — logic unchanged.
"""
import hashlib, os, re, subprocess, sys

def find_repo_root(start):
    d = os.path.abspath(start)
    for _ in range(12):
        if os.path.exists(os.path.join(d, 'BANNON_v150.html')):
            return d
        up = os.path.dirname(d)
        if up == d:
            break
        d = up
    raise SystemExit('repo root not found: no BANNON_v150.html above ' + start)

HERE = os.path.dirname(os.path.abspath(__file__))
# argv[1] = engine path (the merge job passes the merged engine); default =
# repo-root BANNON_v150.html, derived by walking up from this file.
BASE = os.path.abspath(sys.argv[1]) if len(sys.argv) > 1 else os.path.join(find_repo_root(HERE), 'BANNON_v150.html')
OUT = BASE  # IN PLACE: the merged engine file itself
OUT_SRC = BASE[:-len('.html')] + '.src.html'  # BANNON_v150.src.html
FRAG = os.path.join(HERE, '_frag_BANNON_BRANDING_HUD.js')
MARKER = '<!-- BANNON · BANNON_BRANDING_HUD -->'
BASE_SHA = '0b8a058b276a317025bd99fc3b937cd3f8184b8974d9c438d9f4975d6873cceb'

# (old, new, expected_count, label)
EDITS = [
    ('<title>BANNON v151 (combat-freeze fix: angle-wrap infinite loop)</title>',
     '<title>BANNON v150</title>', 1, 'E1 title v151->v150'),
    ("version:'v91',", "version:'v150',", 1, 'E2 CODEX v91->v150'),
    ('v77 · WWE 2K26 CONTROLS · VISCERAL PRO WRESTLING',
     'v150 · BANNON CONTROLS', 1, 'E3 footer v77->v150'),
    # E4 is stamped from the filename below (placeholder -> build number).
    ("const PREVIEW_OVERLAYS = ['creator','modelLab','tuneLab','studio','director','animBrowser','winnerMenu']",
     "const PREVIEW_OVERLAYS = ['creator','modelLab','tuneLab','studio','director','animBrowser']",
     1, 'E5 winnerMenu out of PREVIEW_OVERLAYS'),
    ('WWE 2K26 · UNIVERSE SHOW BUILDER',
     'BANNON · UNIVERSE SHOW BUILDER', 1, 'E6 show panel subtitle'),
    # E7: the four _add lines (whole lines, x2 — the brick occurs twice).
    ("_add('RAW_2K',          { name:'Raw (WWE 2K19)',         accent:0xd21f2c, tron:0xd21f2c, barricade:0x1a1a22, ramp:0x14100c, screen:null, label:'RAW 2K',         barricadeStyle:'broadcast', venue:'arena' });",
     "_add('RAW_2K',          { name:'BUC — Bannon Underground Championship', accent:0xffcf33, tron:0xffcf33, barricade:0x1a1a22, ramp:0x14100c, screen:null, label:'BUC',         barricadeStyle:'broadcast', venue:'arena' });",
     2, 'E7a RAW_2K _add -> BUC'),
    ("_add('SMACKDOWN_2K',    { name:'SmackDown (WWE 2K19)',   accent:0x2b6cff, tron:0x2b6cff, barricade:0x1a1a22, ramp:0x14100c, screen:null, label:'SMACKDOWN 2K',   barricadeStyle:'broadcast', venue:'arena' });",
     "_add('SMACKDOWN_2K',    { name:'JPCW — Japan Proresu Championship Wrestling', accent:0x33ccff, tron:0x33ccff, barricade:0x1a1a22, ramp:0x14100c, screen:null, label:'JPCW',   barricadeStyle:'broadcast', venue:'arena' });",
     2, 'E7b SMACKDOWN_2K _add -> JPCW'),
    ("_add('WRESTLEMANIA_2K', { name:'WrestleMania (WWE 2K19)',accent:0xffd24a, tron:0xffd24a, barricade:0x1a1a22, ramp:0x14100c, screen:null, label:'WRESTLEMANIA 2K', barricadeStyle:'broadcast', venue:'stadium' });",
     "_add('WRESTLEMANIA_2K', { name:'AWE — Apex Wrestling Entertainment', accent:0xffcc33, tron:0xffcc33, barricade:0x1a1a22, ramp:0x14100c, screen:null, label:'AWE', barricadeStyle:'broadcast', venue:'stadium' });",
     2, 'E7c WRESTLEMANIA_2K _add -> AWE'),
    ("_add('NXT_2K',          { name:'NXT TakeOver (WWE 2K19)',accent:0xffd400, tron:0xffd400, barricade:0x1a1a22, ramp:0x14100c, screen:null, label:'NXT 2K',         barricadeStyle:'broadcast', venue:'arena' });",
     "_add('NXT_2K',          { name:'The Proving Ground', accent:0x7f8c8d, tron:0x7f8c8d, barricade:0x1a1a22, ramp:0x14100c, screen:null, label:'PROVING',         barricadeStyle:'broadcast', venue:'arena' });",
     2, 'E7d NXT_2K _add -> PROVING'),
    # E8: the four internal PRESETS lines (whole lines, x2).
    ("  RAW_2K:          { label:'RAW — 2K19',          glbs:['arstadium00029','arfloor00062'],                          accent:0xd21f2c, fog:0.008 },",
     "  RAW_2K:          { label:'BUC',          glbs:['arstadium00029','arfloor00062'],                          accent:0xffcf33, fog:0.008 },",
     2, 'E8a RAW_2K PRESETS -> BUC'),
    ("  SMACKDOWN_2K:    { label:'SMACKDOWN — 2K19',    glbs:['arstadium00022','arfloor00062'],                          accent:0x2b6cff, fog:0.008 },",
     "  SMACKDOWN_2K:    { label:'JPCW',    glbs:['arstadium00022','arfloor00062'],                          accent:0x33ccff, fog:0.008 },",
     2, 'E8b SMACKDOWN_2K PRESETS -> JPCW'),
    ("  WRESTLEMANIA_2K: { label:'WRESTLEMANIA — 2K19', glbs:['arstadium00011','arentrance00105','arceilinglight00007'], accent:0xffd24a, fog:0.006 },",
     "  WRESTLEMANIA_2K: { label:'AWE', glbs:['arstadium00011','arentrance00105','arceilinglight00007'], accent:0xffcc33, fog:0.006 },",
     2, 'E8c WRESTLEMANIA_2K PRESETS -> AWE'),
    ("  NXT_2K:          { label:'NXT TAKEOVER — 2K19', glbs:['arentrance00018','arfloor00062'],                          accent:0xffd400, fog:0.010 }",
     "  NXT_2K:          { label:'PROVING', glbs:['arentrance00018','arfloor00062'],                          accent:0x7f8c8d, fog:0.010 }",
     2, 'E8d NXT_2K PRESETS -> PROVING'),
    # E9: promo taglines (x2).
    ("tagline:'RED BRAND',", "tagline:'UNDERGROUND',", 2, 'E9a RED BRAND -> UNDERGROUND'),
    ("tagline:'BLUE BRAND',", "tagline:'STRONG STYLE',", 2, 'E9b BLUE BRAND -> STRONG STYLE'),
    ("tagline:'THE SHOWCASE',", "tagline:'GLOBAL SPECTACLE',", 2, 'E9c THE SHOWCASE -> GLOBAL SPECTACLE'),
    ("tagline:'TAKEOVER',", "tagline:'PROVE IT',", 2, 'E9d TAKEOVER -> PROVE IT'),
    # E10: GLB screen subline (x2).
    ("g.fillText('2K ARENA', 256, 186)", "g.fillText('BANNON ARENA', 256, 186)",
     2, 'E10 screenTexture 2K ARENA -> BANNON ARENA'),
]


def replace_all(text, old, new, expected, label):
    c = text.count(old)
    assert c == expected, f'{label}: anchor occurs x{c}, expected x{expected}:\n{old[:120]!r}'
    return text.replace(old, new)


def main():
    engine = open(BASE, encoding='utf-8', errors='replace').read()
    base_sha = hashlib.sha256(engine.encode('utf-8', errors='replace')).hexdigest()
    print(f'base: {len(engine.encode("utf-8", errors="replace"))} B sha256 {base_sha[:12]}...')
    # Marker guard (replaces the workspace sha assert — the merged engine's
    # sha is unknowable in advance). The playability + performance markers
    # are required too: this splice runs AFTER splice_playability.py and
    # splice_performance_fixes.py, and the guard enforces that order.
    assert engine.count('<!-- BANNON · BANNON_ANIM_LIVE -->') == 1, 'anim-live brick marker missing — run splice_anim_live.py first — STOP'
    assert 'BANNON_CLIPS2K26 v1.1.0' in engine, 'anim-live clips v1.1.0 not present — STOP'
    assert 'BANNON_CLIPS2K26 v1.0.0' not in engine, 'anim-live clips v1.0.0 still present (stale) — STOP'
    assert engine.count('<!-- BANNON · BANNON_TOUCH_DELIVER -->') == 1, 'playability bricks missing — run splice_playability.py first — STOP'
    assert engine.count('<!-- BANNON · BANNON_STRUGGLE_OUT -->') == 1, 'struggle-out brick missing — run splice_playability.py first — STOP'
    if base_sha == BASE_SHA:
        print('WARNING: base sha is the workspace combined-proof output (0b8a058b…) — '
              'expected the merged engine; continuing only because the marker guard passed')

    if engine.count(MARKER) == 1:
        print('brick already spliced x1 — verifying edits, then no-op')
        # Rerun path: the old strings are gone by design, so verify the
        # NEW strings are in place instead of re-applying the edits.
        for old, new, expected, label in EDITS:
            c = engine.count(new)
            assert c >= expected, f'rerun verify failed: {label}: new string x{c}, expected >=x{expected}'
        assert '__BANNON_BUILD__' not in engine, 'rerun verify failed: placeholder survives'
        for bad in ['RAW 2K', 'SMACKDOWN 2K', 'WRESTLEMANIA 2K', 'NXT 2K',
                    "g.fillText('2K ARENA'", '(unstamped source)', "version:'v91'", 'v77 · WWE']:
            assert bad not in engine, f'rerun verify failed: {bad!r} survives'
        print('rerun verify clean — no-op, output untouched')
        return
    elif engine.count(MARKER) != 0:
        raise SystemExit(f'brick marker occurs x{engine.count(MARKER)} — STOP')

    # E4: stamp the build number from the engine filename (v150 -> 150),
    # the way CI stamps dist/BANNON.html. The placeholder parses to 0
    # ("unstamped source") when it is never stamped.
    m = re.search(r'BANNON_v(\d+)\.html$', os.path.basename(BASE))
    assert m, 'cannot parse build number from base filename'
    build_num = m.group(1)
    print(f'stamping BANNON_BUILD = {build_num} (from filename)')
    engine = replace_all(engine, '__BANNON_BUILD__', build_num, 1,
                         'E4 __BANNON_BUILD__ -> ' + build_num)

    for old, new, expected, label in EDITS:
        engine = replace_all(engine, old, new, expected, label)
        print(f'edit ok: {label} (x{expected})')

    # Final sweep: no match-view "RAW 2K"-style string may survive.
    for bad in ['RAW 2K', 'SMACKDOWN 2K', 'WRESTLEMANIA 2K', 'NXT 2K',
                'RAW — 2K19', 'SMACKDOWN — 2K19', 'WRESTLEMANIA — 2K19',
                'NXT TAKEOVER — 2K19', "g.fillText('2K ARENA'",
                "version:'v91'", 'v77 · WWE']:
        assert bad not in engine, f'forbidden string survives splice: {bad!r}'
    # The "(unstamped source)" literal stays in the badge code as the honest
    # fallback branch for a genuinely unstamped file. What proves the stamp
    # is that the placeholder is gone and the stamped value is in place.
    assert '__BANNON_BUILD__' not in engine, 'placeholder survives splice'
    assert 'var s="150"' in engine, 'stamped BANNON_BUILD value missing'
    print('final sweep clean: no RAW 2K / drawn 2K ARENA / v91 / v77 strings; BANNON_BUILD stamped 150')

    if engine.count(MARKER) == 0:
        body = open(FRAG, encoding='utf-8', errors='replace').read()
        r = subprocess.run(['node', '--check', FRAG], capture_output=True, text=True)
        assert r.returncode == 0, f'node --check FAILED for BRANDING_HUD: {r.stderr}'
        print(f'node --check clean: BRANDING_HUD ({len(body.encode())} B)')
        idx = engine.rfind('</html>')
        assert idx > 0, 'no </html> in engine'
        engine = engine[:idx] + MARKER + '\n<script>\n' + body + '\n</script>\n' + engine[idx:]
    assert engine.count(MARKER) == 1, f'marker count {engine.count(MARKER)}, expected 1'
    print('marker x1: BANNON_BRANDING_HUD')
    assert engine.rfind('</html>') > engine.rfind('BANNON_BRANDING_HUD'), \
        'branding-hud brick must sit before </html>'
    data = engine.encode('utf-8', errors='replace')
    open(OUT, 'wb').write(data)
    open(OUT_SRC, 'wb').write(data)
    sha = hashlib.sha256(data).hexdigest()
    print(f'OUT: {OUT}  {len(data)} B  sha256 {sha}')
    print(f'OUT_SRC: {OUT_SRC}')
    print('NOTE: repo variant — output is the merged engine in place; the merge job rebuilds, tests, and pushes next.')


if __name__ == '__main__':
    main()
