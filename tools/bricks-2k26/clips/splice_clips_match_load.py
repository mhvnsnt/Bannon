#!/usr/bin/env python3
"""Splice the lane-B clips brick into the combined engine.

Input : <repo-root>/BANNON_v150.html (the merged engine — anim-live
        + playability + performance + AUDIT already spliced in by the
        merge job, in that order; see the marker guard in main())
Output: <repo-root>/BANNON_v150.html IN PLACE (+ BANNON_v150.src.html twin)

Brick (spliced LAST, after the FIXES splices and the AUDIT splice):
  CLIPS_MATCH_LOAD  tools/bricks-2k26/clips/_frag_BANNON_CLIPS_MATCH_LOAD.js
                    (v1.1.0: bridge default-on + match-load registerAll
                    guarantee + plain strikes + spinebuster seam moves +
                    grapple map + studio IDLE drive + chop override)

Guards: every required marker present exactly x1 before splice
(anim-live, all 6 playability bricks, 9 performance patches, 13
audit fragments — this brick loads after all of them); my marker
absent before, exactly x1 after; node --check on the fragment;
nothing appended after </html>; rerun is a no-op.
REPO VARIANT — runs on the VM merge job against the merged tree,
after the audit splice, then the merge job rebuilds, tests, and
pushes; the owner clicks Merge once; deploy-vm auto-deploys.
Derived from the workspace splice_clips_match_load_ws.py by
exact-string replacement (make_repo_variant.py) — logic unchanged.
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
CLIPS = HERE  # the fragment lives in this same directory
# argv[1] = engine path (the merge job passes the merged engine); default =
# repo-root BANNON_v150.html, derived by walking up from this file.
BASE = os.path.abspath(sys.argv[1]) if len(sys.argv) > 1 else os.path.join(find_repo_root(HERE), 'BANNON_v150.html')
OUT = BASE  # IN PLACE: the merged engine file itself
OUT_SRC = BASE[:-len('.html')] + '.src.html'  # BANNON_v150.src.html

MARKER = '<!-- BANNON · BANNON_CLIPS_MATCH_LOAD -->'
FRAGMENT = os.path.join(CLIPS, '_frag_BANNON_CLIPS_MATCH_LOAD.js')

# Markers that must already be present: this brick loads AFTER the
# anim-live kit, the 6 playability bricks and the 9 performance
# patches. Anim-live / playability markers occur exactly once; the
# PERF_ markers occur twice each in the combined engine (the
# performance splice emits the marker comment in the fragment header
# as well as at the splice point), so those are >= 1.
REQUIRED_MARKERS_X1 = [
    '<!-- BANNON · BANNON_ANIM_LIVE -->',
    '<!-- BANNON · BANNON_TOUCH_DELIVER -->',
    '<!-- BANNON · BANNON_GRAPPLE_DELIVER -->',
    '<!-- BANNON · BANNON_STRIKE_WINDOW -->',
    '<!-- BANNON · BANNON_ANIM_LIVE_STRIKE_CLIPS -->',
    '<!-- BANNON · BANNON_LOCOMOTION -->',
    '<!-- BANNON · BANNON_STRUGGLE_OUT -->',
    # Audit splice (13 fragments, markers as the audit lane wrote them).
    '<!-- BANNON AUDIT · AUDIT A1 BELL -->',
    '<!-- BANNON AUDIT · AUDIT A2 FALLS -->',
    '<!-- BANNON AUDIT · AUDIT A5 INPUT -->',
    '<!-- BANNON AUDIT · AUDIT A6 AI -->',
    '<!-- BANNON AUDIT · AUDIT A12 FINISHER -->',
    '<!-- BANNON AUDIT · AUDIT A13 FEEDBACK -->',
    '<!-- BANNON AUDIT · AUDIT A18 TAUNT -->',
    '<!-- BANNON AUDIT · AUDIT R2 PREBAKE -->',
    '<!-- BANNON AUDIT · AUDIT R3 TRON -->',
    '<!-- BANNON AUDIT · AUDIT R4 BBODY -->',
    '<!-- BANNON AUDIT · AUDIT R5 DIRECTOR -->',
    '<!-- BANNON AUDIT · AUDIT R6 CLIPS -->',
    '<!-- BANNON AUDIT · AUDIT R7 LAZY -->',
]
REQUIRED_MARKERS_ANY = [
    '<!-- BANNON · PERF_P01 -->',
    '<!-- BANNON · PERF_P02 -->',
    '<!-- BANNON · PERF_P03 -->',
    '<!-- BANNON · PERF_P04 -->',
    '<!-- BANNON · PERF_P16 -->',
    '<!-- BANNON · PERF_P110 -->',
    '<!-- BANNON · PERF_P111 -->',
    '<!-- BANNON · PERF_P212 -->',
    '<!-- BANNON · PERF_P215 -->',
]

def main():
    engine = open(BASE, encoding='utf-8', errors='replace').read()
    base_sha = hashlib.sha256(engine.encode('utf-8', errors='replace')).hexdigest()
    print(f'base: {len(engine.encode("utf-8", errors="replace"))} B sha256 {base_sha[:12]}...')
    # Marker guard (replaces the workspace sha assert — the merged engine's
    # sha is unknowable in advance). The REQUIRED_MARKERS_X1 loop below
    # enforces the run order (anim-live + playability + performance +
    # audit must already be in the engine).
    if base_sha.startswith('9f690e08'):
        print('WARNING: base sha is the workspace combined-audit output (9f690e08…) — '
              'expected the merged engine; continuing only because the marker guard passed')
    for m in REQUIRED_MARKERS_X1:
        c = engine.count(m)
        assert c == 1, f'required marker {m}: count {c}, expected 1 — splice order wrong, STOP'
        print(f'required marker x1: {m}')
    for m in REQUIRED_MARKERS_ANY:
        c = engine.count(m)
        assert c >= 1, f'required marker {m}: count {c}, expected >= 1 — splice order wrong, STOP'
        print(f'required marker x{c}: {m}')
    if engine.count(MARKER) != 0:
        print(f'SKIP BANNON_CLIPS_MATCH_LOAD: marker already present x{engine.count(MARKER)} (rerun is a no-op for this brick)')
    else:
        body = open(FRAGMENT, encoding='utf-8', errors='replace').read()
        r = subprocess.run(['node', '--check', FRAGMENT], capture_output=True, text=True)
        assert r.returncode == 0, f'node --check FAILED for BANNON_CLIPS_MATCH_LOAD: {r.stderr}'
        print(f'node --check clean: BANNON_CLIPS_MATCH_LOAD ({len(body.encode())} B)')
        idx = engine.rfind('</html>')
        assert idx > 0, 'no </html> in engine'
        engine = engine[:idx] + MARKER + '\n<script>\n' + body + '\n</script>\n' + engine[idx:]
    c = engine.count(MARKER)
    assert c == 1, f'marker BANNON_CLIPS_MATCH_LOAD: count {c}, expected 1'
    print('marker x1: BANNON_CLIPS_MATCH_LOAD')
    assert engine.rfind('</html>') > engine.rfind('BANNON_CLIPS_MATCH_LOAD'), 'brick must sit before </html>'
    data = engine.encode('utf-8', errors='replace')
    open(OUT, 'wb').write(data)
    open(OUT_SRC, 'wb').write(data)
    sha = hashlib.sha256(data).hexdigest()
    print(f'OUT: {OUT}  {len(data)} B  sha256 {sha}')
    print(f'OUT_SRC: {OUT_SRC}')
    print('NOTE: repo variant — output is the merged engine in place; the repo test (test_clips_match_load.cjs) runs next on this same file.')

if __name__ == '__main__':
    main()
