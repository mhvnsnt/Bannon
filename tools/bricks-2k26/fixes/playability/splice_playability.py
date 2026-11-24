#!/usr/bin/env python3
"""Splice the playability-fix bricks into the anim-live engine.

Input : <repo-root>/BANNON_v150.html (the merged engine — anim-live
        already spliced in by the merge job; see the marker guard in main())
Output: <repo-root>/BANNON_v150.html IN PLACE (+ BANNON_v150.src.html twin)

Bricks, in dependency order, inserted before the LAST </html>:
  1 TOUCH_DELIVER     _frag_BANNON_TOUCH_DELIVER.js
                      (input/lock half: monotonic _liftMinT, wall-clock
                      ceiling, buffered lift-time press — installs FIRST)
  2 GRAPPLE_DELIVER   _frag_BANNON_GRAPPLE_DELIVER.js
                      (ZONE -> grappleDeliver, grappleDeliver clip wire.
                      v1.1.0: NO auto-advance, NO auto-deliver — owner
                      rule 2026-11-23, no automatic delivery ever)
  3 STRIKE_WINDOW     _frag_BANNON_STRIKE_WINDOW.js
                      (poseAttack hit-window crossing detection)
  4 STRIKE_CLIPS      _frag_BANNON_ANIM_LIVE_STRIKE_CLIPS.js
                      (ANIM_LIVE v1.1: registerStrikeClips + branch wire
                      + registerAll/registerStrikeClips at match load)
  5 LOCOMOTION        _frag_BANNON_LOCOMOTION.js
                      (BANNON_LOCOMOTION skeleton: scan + root-motion math
                      + graceful refusal while no 2K26 loco clip is resident)
  6 STRUGGLE_OUT      _frag_BANNON_STRUGGLE_OUT.js
                      (the hold's other half: held fighter hits/kicks the
                      carrier via registerHit, passive _gripStrain accrual
                      for non-Rapier sessions, AI-victim struggle, break
                      mirroring poseGrabbed. Lands WITH GRAPPLE_DELIVER.)

Guards: every marker absent before splice, exactly x1 after; node --check
on every fragment; nothing appended after </html>; rerun is a no-op.
REPO VARIANT — runs on the VM merge job against the merged tree.
Fragments live in this same directory; the repo root is derived by
walking up from this file until BANNON_v150.html exists (or pass the
engine path as argv[1]). Output is IN PLACE: the merged engine file
itself, so the next step (performance splice) runs on the same file.
Derived from the workspace splice_playability.py by exact-string
replacement (make_repo_variants.py) — logic unchanged.
"""
import hashlib, os, subprocess, sys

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

BRICKS = [
    ('BANNON_TOUCH_DELIVER', os.path.join(HERE, '_frag_BANNON_TOUCH_DELIVER.js')),
    ('BANNON_GRAPPLE_DELIVER', os.path.join(HERE, '_frag_BANNON_GRAPPLE_DELIVER.js')),
    ('BANNON_STRIKE_WINDOW', os.path.join(HERE, '_frag_BANNON_STRIKE_WINDOW.js')),
    ('BANNON_ANIM_LIVE_STRIKE_CLIPS', os.path.join(HERE, '_frag_BANNON_ANIM_LIVE_STRIKE_CLIPS.js')),
    ('BANNON_LOCOMOTION', os.path.join(HERE, '_frag_BANNON_LOCOMOTION.js')),
    ('BANNON_STRUGGLE_OUT', os.path.join(HERE, '_frag_BANNON_STRUGGLE_OUT.js')),
]

def main():
    engine = open(BASE, encoding='utf-8', errors='replace').read()
    base_sha = hashlib.sha256(engine.encode('utf-8', errors='replace')).hexdigest()
    print(f'base: {len(engine.encode("utf-8", errors="replace"))} B sha256 {base_sha[:12]}...')
    # Marker guard (replaces the workspace sha assert — the merged engine's
    # sha is unknowable in advance): the anim-live wire must already be in
    # the engine, or these bricks have nothing to wire to.
    assert engine.count('<!-- BANNON · BANNON_ANIM_LIVE -->') == 1, 'anim-live brick marker missing — run splice_anim_live.py first — STOP'
    assert 'BANNON_CLIPS2K26 v1.1.0' in engine, 'anim-live clips v1.1.0 not present — STOP'
    assert 'BANNON_CLIPS2K26 v1.0.0' not in engine, 'anim-live clips v1.0.0 still present (stale) — STOP'
    if base_sha.startswith('ea566b3e'):
        print('WARNING: base sha is the workspace anim-live output (ea566b3e…) — '
              'expected the merged engine; continuing only because the marker guard passed')
    markers = {}
    fragments = []
    for name, path in BRICKS:
        marker = f'<!-- BANNON · {name} -->'
        markers[name] = marker
        if engine.count(marker) != 0:
            print(f'SKIP {name}: marker already present x{engine.count(marker)} (rerun is a no-op for this brick)')
            continue
        body = open(path, encoding='utf-8', errors='replace').read()
        r = subprocess.run(['node', '--check', path], capture_output=True, text=True)
        assert r.returncode == 0, f'node --check FAILED for {name}: {r.stderr}'
        print(f'node --check clean: {name} ({len(body.encode())} B)')
        fragments.append(marker + '\n<script>\n' + body + '\n</script>')
    if fragments:
        idx = engine.rfind('</html>')
        assert idx > 0, 'no </html> in engine'
        engine = engine[:idx] + '\n'.join(fragments) + '\n' + engine[idx:]
    for name, marker in markers.items():
        c = engine.count(marker)
        assert c == 1, f'marker {name}: count {c}, expected 1'
        print(f'marker x1: {name}')
    assert engine.rfind('</html>') > engine.rfind('BANNON_STRUGGLE_OUT'), 'struggle-out brick must sit before </html>'
    data = engine.encode('utf-8', errors='replace')
    open(OUT, 'wb').write(data)
    open(OUT_SRC, 'wb').write(data)
    sha = hashlib.sha256(data).hexdigest()
    print(f'OUT: {OUT}  {len(data)} B  sha256 {sha}')
    print(f'OUT_SRC: {OUT_SRC}')
    print('NOTE: repo variant — output is the merged engine in place; the performance splice runs next on this same file.')

if __name__ == '__main__':
    main()
