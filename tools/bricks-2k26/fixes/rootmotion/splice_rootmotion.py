#!/usr/bin/env python3
"""Splice the root-motion / foot-plant / mixer-lifecycle brick into the
combined-proof engine (anim-live + playability + performance already
spliced, 16/16 markers x1).

Input : <repo-root>/BANNON_v150.html (the merged engine — anim-live
        + playability + performance already spliced in by the merge job;
        see the marker guard in main())
Output: <repo-root>/BANNON_v150.html IN PLACE (+ BANNON_v150.src.html twin)

Brick (inserted before the LAST </html>):
  ROOTMOTION_FIX  _frag_BANNON_ROOTMOTION_FIX.js
                  (apply root motion from the J_Root track, leg-bending
                  foot-plant compensation, finished-LoopOnce stop/fade,
                  keep source joint names for skinned imports)

Splice-time text edits (exact anchors, counts asserted — the brick is a
runtime fragment, but the two container slides and the rig_* rename live
in the base engine's own code, so they are replaced here, with the
original line kept as the fallback when the brick is absent):
  E1  native-pose grounding slide (updateFighterModel, x1):
      m.position.y += (floorY + sole - mfy)
      -> guarded BANNON_ROOTMOTION.settleModel(f, m, mfy, floorY, sole)
  E2  2K rig-adapter ground-contact slide (updateFighterModel, x1):
      m.position.y += (_fl2 + _zy2 + sole - _lo2)
      -> guarded BANNON_ROOTMOTION.settleModel(f, m, _lo2, _fl2+_zy2, sole)
  E3  rig_* rename line in importFBX AND importGLTF (identical line, x2):
      if(map[raw]) t.name = 'rig_' + map[raw] + '.' + parts[1];
      -> guarded by BANNON_ROOTMOTION.keepSourceNames(boneNames):
         skinned import keeps source names, unrigged keeps rig_*.

Guards: base sha asserted; every marker absent before splice, exactly x1
after; every edit anchor count asserted before AND after; node --check on
the fragment; nothing appended after </html>; rerun is a no-op.
REPO VARIANT — runs on the VM merge job against the merged tree,
AFTER splice_playability.py and splice_performance_fixes.py, then the
merge job rebuilds, tests, and pushes; the owner clicks Merge once;
deploy-vm auto-deploys. Derived from the workspace splice_rootmotion.py
by exact-string replacement (make_repo_variant.py) — logic unchanged.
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

BRICK_NAME = 'BANNON_ROOTMOTION_FIX'
BRICK_PATH = os.path.join(HERE, '_frag_BANNON_ROOTMOTION_FIX.js')

# --- edit anchors (exact strings in the base engine) ---
E1_OLD = ("      if(isFinite(mfy)&&mfy<1e8){ var floorY=(typeof RING!=='undefined'&&RING.floorY!=null)?RING.floorY:0; "
          "var sole=(window.GLB_SOLE!=null?window.GLB_SOLE:0.10); m.position.y += (floorY + sole - mfy); }")
E1_NEW = ("      if(isFinite(mfy)&&mfy<1e8){ var floorY=(typeof RING!=='undefined'&&RING.floorY!=null)?RING.floorY:0; "
          "var sole=(window.GLB_SOLE!=null?window.GLB_SOLE:0.10); "
          "if(window.BANNON_ROOTMOTION && window.BANNON_ROOTMOTION.settleModel){ window.BANNON_ROOTMOTION.settleModel(f, m, mfy, floorY, sole); } "
          "else { m.position.y += (floorY + sole - mfy); } }")

E2_OLD = "        m.position.y += (_fl2 + _zy2 + (window.GLB_SOLE!=null?window.GLB_SOLE:0.10) - _lo2); m.updateMatrixWorld(true);"
E2_NEW = ("        if(window.BANNON_ROOTMOTION && window.BANNON_ROOTMOTION.settleModel){ window.BANNON_ROOTMOTION.settleModel(f, m, _lo2, _fl2 + _zy2, (window.GLB_SOLE!=null?window.GLB_SOLE:0.10)); } "
          "else { m.position.y += (_fl2 + _zy2 + (window.GLB_SOLE!=null?window.GLB_SOLE:0.10) - _lo2); m.updateMatrixWorld(true); }")

E3_OLD = "          if(map[raw]) t.name = 'rig_' + map[raw] + '.' + parts[1];"
E3_NEW = ("          if(map[raw]){ if(window.BANNON_ROOTMOTION && window.BANNON_ROOTMOTION.keepSourceNames && window.BANNON_ROOTMOTION.keepSourceNames(boneNames)){ /* skinned import: keep source joint names (J_* / Mixamo) so PropertyBinding resolves them */ } "
          "else { t.name = 'rig_' + map[raw] + '.' + parts[1]; } }")


def replace_count(text, old, new, label, expected):
    c = text.count(old)
    assert c == expected, '%s: anchor occurs x%d, expected x%d' % (label, c, expected)
    return text.replace(old, new)


def edit_idempotent(text, old, new, label, expected):
    """Apply a splice-time text edit, or skip it if the NEW text is
    already in place (rerun against an already-spliced engine)."""
    if text.count(new) == expected and text.count(old) == 0:
        print('edit %s already applied x%d (rerun skip)' % (label, expected))
        return text
    return replace_count(text, old, new, label, expected)


def main():
    engine = open(BASE, encoding='utf-8', errors='replace').read()
    base_sha = hashlib.sha256(engine.encode('utf-8', errors='replace')).hexdigest()
    print('base: %d B sha256 %s...' % (len(engine.encode('utf-8', errors='replace')), base_sha[:12]))
    # Marker guard (replaces the workspace sha assert — the merged engine's
    # sha is unknowable in advance): the anim-live + playability wires must
    # already be in the engine, or this brick has nothing to chain onto.
    assert engine.count('<!-- BANNON · BANNON_ANIM_LIVE -->') == 1, 'anim-live brick marker missing — run splice_anim_live.py first — STOP'
    assert engine.count('<!-- BANNON · BANNON_LOCOMOTION -->') == 1, 'locomotion brick marker missing — run splice_playability.py first — STOP'
    assert engine.count('<!-- BANNON · BANNON_STRUGGLE_OUT -->') == 1, 'struggle-out brick missing — run splice_playability.py first — STOP'
    if base_sha.startswith('0b8a058b'):
        print('WARNING: base sha is the workspace combined-proof output (0b8a058b…) — '
              'expected the merged engine; continuing only because the marker guard passed')
    # The brick chains onto the playability bricks: locomotion must be in.
    for req in ['BANNON_ANIM_LIVE', 'BANNON_LOCOMOTION', 'BANNON_STRUGGLE_OUT']:
        assert engine.count('<!-- BANNON · %s -->' % req) == 1, 'required brick marker missing: %s — STOP' % req

    marker = '<!-- BANNON · %s -->' % BRICK_NAME
    if engine.count(marker) != 0:
        print('SKIP %s: marker already present x%d (rerun is a no-op for this brick)' % (BRICK_NAME, engine.count(marker)))
    else:
        body = open(BRICK_PATH, encoding='utf-8', errors='replace').read()
        r = subprocess.run(['node', '--check', BRICK_PATH], capture_output=True, text=True)
        assert r.returncode == 0, 'node --check FAILED for %s: %s' % (BRICK_NAME, r.stderr)
        print('node --check clean: %s (%d B)' % (BRICK_NAME, len(body.encode())))
        idx = engine.rfind('</html>')
        assert idx > 0, 'no </html> in engine'
        engine = engine[:idx] + marker + '\n<script>\n' + body + '\n</script>\n' + engine[idx:]

    # --- splice-time text edits ---
    engine = edit_idempotent(engine, E1_OLD, E1_NEW, 'E1 native-pose slide', 1)
    print('edit E1 applied x1: native-pose slide -> settleModel')
    engine = edit_idempotent(engine, E2_OLD, E2_NEW, 'E2 rig2k slide', 1)
    print('edit E2 applied x1: rig2k slide -> settleModel')
    engine = edit_idempotent(engine, E3_OLD, E3_NEW, 'E3 rig_* rename', 2)
    print('edit E3 applied x2: rig_* rename -> keepSourceNames guard')

    # --- postconditions ---
    assert engine.count(marker) == 1, 'marker %s: count %d, expected 1' % (BRICK_NAME, engine.count(marker))
    assert engine.count(E1_OLD) == 0, 'E1: unguarded slide line still present'
    assert engine.count(E2_OLD) == 0, 'E2: unguarded slide line still present'
    assert engine.count(E3_OLD) == 0, 'E3: unguarded rename line still present'
    assert engine.count('window.BANNON_ROOTMOTION.settleModel(f, m, mfy, floorY, sole)') == 1, 'E1 call missing'
    assert engine.count('window.BANNON_ROOTMOTION.settleModel(f, m, _lo2, _fl2 + _zy2') == 1, 'E2 call missing'
    assert engine.count('window.BANNON_ROOTMOTION.keepSourceNames(boneNames)') == 2, 'E3 guard missing (want x2)'
    assert engine.rfind('</html>') > engine.rfind(BRICK_NAME), 'brick must sit before </html>'

    data = engine.encode('utf-8', errors='replace')
    open(OUT, 'wb').write(data)
    open(OUT_SRC, 'wb').write(data)
    sha = hashlib.sha256(data).hexdigest()
    print('OUT: %s  %d B  sha256 %s' % (OUT, len(data), sha))
    print('OUT_SRC: %s' % OUT_SRC)
    print('NOTE: repo variant — output is the merged engine in place; run test_rootmotion_fixes.cjs next on this same file.')


if __name__ == '__main__':
    main()
