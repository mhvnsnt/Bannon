#!/usr/bin/env python3
"""Splice the animation-live chain into the appended Bannon engine.

REPO VARIANT — runs from a repo checkout (the merge-424 job on the VM).
It is the same splice as the workspace original
(~/workspace/bannon-animations-live/splice_anim_live.py), adapted only in
where its inputs come from:

  Workspace original            This repo variant
  -------------------           -----------------
  BASE  ~/workspace/.../sim/     <repo-root>/BANNON_v150.html
        BANNON_v150.html        (the merged tree, append_all.py already run)
  OUT   BANNON_v150.animlive    <repo-root>/BANNON_v150.html (IN PLACE)
        .html + .src twin       + <repo-root>/BANNON_v150.src.html twin
  BRICKS  8 sources scattered   The 8 pre-extracted fragments in THIS
          across ~/workspace     directory (_frag_*.js) — same bytes the
                                 workspace script extracted (node --check
                                 clean, window assignments already applied
                                 to the two .js fixes)
  BASE GUARD  sha must start     Engine must carry CLIPS v1.1.0 x1 and
          8405236a (the sim      v1.0.0 x0 — i.e. append_all.py already ran
          output sha)            on the merged tree. The rebuilt engine's
                                 sha is NOT ea566b3e... (that sha belongs to
                                 the splice of the STALE live engine); if it
                                 matches, the rebuild ran on the wrong base.

Chain, in dependency order, inserted before the LAST </html>:
  1 MATCH_ENGINES       _frag_BANNON_MATCH_ENGINES.js
  2 COMEBACKS_MULTIMAN  _frag_BANNON_COMEBACKS_MULTIMAN.js
  3 DIVING_FINISHERS    _frag_BANNON_DIVING_FINISHERS.js
                        (canonical copy per CHECKPOINT — never the fill-gaps duplicate)
  4 MOVESET_CREATOR     _frag_BANNON_MOVESET_CREATOR.js
                        (126K fragment, decoded:27, UI section REMOVED — the
                        standalone doc's load-time getElementById bindings
                        throw in the engine; never splice the standalone doc)
  5 TOBANNONCLIP_FIX    _frag_BANNON_TOBANNONCLIP_FIX.js
                        (trailing module.exports already replaced with a
                        window assignment in the fragment)
  6 PAIRED_PLAY_FIX     _frag_BANNON_PAIRED_PLAY_FIX.js (same)
  7 MOVE_EXECUTION_SEAM _frag_BANNON_MOVE_EXECUTION_SEAM.js
  8 ANIM_LIVE           _frag_BANNON_ANIM_LIVE.js
                        (source of the shim: BANNON_ANIM_LIVE.html, same dir)

Guards: every marker absent before splice, exactly x1 after; node --check on
every fragment; no bare 'module.exports = {' left in the output; nothing
appended after </html>; rerun is a no-op (all markers present).
"""
import hashlib, os, subprocess, sys

KIT_DIR = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(os.path.dirname(KIT_DIR)))
BASE = os.path.join(ROOT, 'BANNON_v150.html')
OUT = BASE  # in place: the rebuilt engine IS BANNON_v150.html
OUT_SRC = os.path.join(ROOT, 'BANNON_v150.src.html')

BRICKS = [
    'BANNON_MATCH_ENGINES',
    'BANNON_COMEBACKS_MULTIMAN',
    'BANNON_DIVING_FINISHERS',
    'BANNON_MOVESET_CREATOR',
    'BANNON_TOBANNONCLIP_FIX',
    'BANNON_PAIRED_PLAY_FIX',
    'BANNON_MOVE_EXECUTION_SEAM',
    'BANNON_ANIM_LIVE',
]

def main():
    engine = open(BASE, encoding='utf-8', errors='replace').read()
    # Base guard: append_all.py must already have run on the merged tree.
    assert engine.count('BANNON_CLIPS2K26 v1.1.0') == 1, \
        'base engine does not carry CLIPS v1.1.0 x1 — run append_all.py first — STOP'
    assert engine.count('BANNON_CLIPS2K26 v1.0.0') == 0, \
        'base engine still carries CLIPS v1.0.0 — append did not replace it — STOP'
    base_sha = hashlib.sha256(engine.encode('utf-8', errors='replace')).hexdigest()
    print(f'base: {len(engine.encode("utf-8", errors="replace"))} B sha256 {base_sha[:12]}...')
    markers = {}
    fragments = []
    for name in BRICKS:
        marker = f'<!-- BANNON · {name} -->'
        markers[name] = marker
        if engine.count(marker) != 0:
            print(f'SKIP {name}: marker already present x{engine.count(marker)} (rerun is a no-op for this brick)')
            continue
        frag = os.path.join(KIT_DIR, f'_frag_{name}.js')
        body = open(frag, encoding='utf-8', errors='replace').read()
        # node --check the fragment (in place — the fragments are the inputs)
        r = subprocess.run(['node', '--check', frag], capture_output=True, text=True)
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
    # bare module.exports must not remain anywhere except guarded window/module lines
    bare = [l for l in engine.splitlines() if l.strip().startswith('module.exports = {')]
    assert not bare, f'bare module.exports remains: {bare[:3]}'
    assert engine.rfind('</html>') > engine.rfind('BANNON_ANIM_LIVE'), 'anim-live brick must sit before </html>'
    data = engine.encode('utf-8', errors='replace')
    open(OUT, 'wb').write(data)
    open(OUT_SRC, 'wb').write(data)
    sha = hashlib.sha256(data).hexdigest()
    print(f'OUT: {OUT}  {len(data)} B  sha256 {sha}')
    print(f'OUT_SRC: {OUT_SRC}')
    if sha.startswith('ea566b3e'):
        print('WARNING: rebuilt sha equals the stale-engine splice (ea566b3e) — the rebuild ran on the wrong base')
    print('clips v1.1.0:', engine.count('BANNON_CLIPS2K26 v1.1.0'), ' v1.0.0:', engine.count('BANNON_CLIPS2K26 v1.0.0'))

if __name__ == '__main__':
    main()
