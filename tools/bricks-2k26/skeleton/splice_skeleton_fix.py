#!/usr/bin/env python3
"""Splice the skeleton/clip-authority fix (lane C, F3/F5/F7) into the engine.

Workspace proof (default, no args):
  Input : ~/workspace/bannon-424-merge-prep/combined-proof/BANNON_v150.html
          (anim-live + playability + performance already spliced,
          6,622,245 B, sha 0b8a058b...)
  Output: <this dir>/BANNON_v150.skeleton.html (+ .src.html twin)

Repo variant (merge job): pass the merged engine path as argv[1].
  Output is IN PLACE (the merged engine file itself + .src.html twin).
  The sha assert is replaced by marker guards (anim-live present,
  playability bricks present); a stale base only WARNS. Repo root is
  derived by walking up from this file until BANNON_v150.html exists,
  or argv[1] is used directly. Fragments live in this same directory.

Two kinds of change:
  A. TEXT EDITS (10) to the base engine — exact-string anchors, each
     asserted x1 (or already-applied on rerun). The engine code these
     touch is not reachable at runtime (top-level const / inline
     expressions inside engine functions), so a runtime patch cannot
     do them; the fragment (B) does everything that IS runtime-reachable.
       E1  BONE_MAP_EXACT spine rows + J_Hips row (F3).
       S1-S6  clip-authority read sites: fixed 120 ms / 60 ms windows
              -> window.BANNON_SKELETON_FIX.__clipDriving(f) (F5), with
              the old rule as fallback if the brick is absent.
              S7 (the 12 ms higher-layer gate) is DELIBERATELY untouched:
              a same-frame dedup gate, not clip authority.
       E8  native-pose hold becomes opt-in only (F7) + comment.
  B. ONE FRAGMENT, appended before the LAST </html>:
       BANNON_SKELETON_FIX  _frag_BANNON_SKELETON_FIX.js
       (Mixamo<->J_ alias wrap, clip-authority stamp + fade floor,
       playAnimClip stamp, bind-time yaw measurement, toBannonClipBones
       rotation emitter. Marker x1; rerun is a no-op.)

Guards: every edit anchor x1 before/after as stated; node --check on
the fragment; nothing appended after </html>.
Workspace only — no repo writes, no pushes, no merges, no redeploys.
The output is the merge job's input, not a deploy.
"""
import hashlib, os, subprocess, sys

HERE = os.path.dirname(os.path.abspath(__file__))
WS = os.path.expanduser('~/workspace')
COMBINED = os.path.join(WS, 'bannon-424-merge-prep/combined-proof/BANNON_v150.html')
COMBINED_SHA = '0b8a058b'

MARKER = '<!-- BANNON · BANNON_SKELETON_FIX -->'
FRAG = os.path.join(HERE, '_frag_BANNON_SKELETON_FIX.js')

HELPER = 'window.BANNON_SKELETON_FIX.__clipDriving'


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


# --- edit helpers -------------------------------------------------------
def replace_once(text, old, new, label):
    c = text.count(old)
    if c == 0 and new in text:
        print(f'  SKIP {label}: already applied')
        return text, True
    assert c == 1, f'{label}: anchor occurs x{c}, expected x1:\n{old[:160]!r}'
    return text.replace(old, new), False


def replace_lines(text, anchor_line, n_old, new_block, label):
    """Replace n_old lines starting at the unique line == anchor_line."""
    lines = text.split('\n')
    idxs = [i for i, ln in enumerate(lines) if ln == anchor_line]
    if len(idxs) == 0 and new_block in text:
        print(f'  SKIP {label}: already applied')
        return text, True
    assert len(idxs) == 1, f'{label}: anchor line occurs x{len(idxs)}, expected x1:\n{anchor_line[:160]!r}'
    i = idxs[0]
    old_block = '\n'.join(lines[i:i + n_old])
    if old_block == new_block:
        print(f'  SKIP {label}: already applied')
        return text, True
    lines[i:i + n_old] = new_block.split('\n')
    return '\n'.join(lines), False


EDITS = []
# E1 — spine rows + J_Hips row (F3). Old rows skip a segment each:
#   J_Spine1 pelvis->spineMid (skips spineLow), J_Spine2 spineLow->chest
#   (skips spineMid). New rows: pelvis->spineLow, spineLow->spineMid,
#   spineMid->chest. J_Hips row added first (pelvis->spineLow).
EDITS.append(('E1 spine rows + J_Hips',
    "  [['mixamorigSpine','Spine','spine_01','J_Spine1'],   'pelvis','spineMid'],\n"
    "  [['mixamorigSpine1','Spine1','spine_02','J_Spine2'], 'spineLow','chest'],",
    "  [['J_Hips','mixamorigHips','Hips','hips'], 'pelvis','spineLow'],\n"
    "  [['mixamorigSpine','Spine','spine_01','J_Spine1'],   'pelvis','spineLow'],\n"
    "  [['mixamorigSpine1','Spine1','spine_02','J_Spine2'], 'spineLow','spineMid'],"))
# S1 — spring half-life tightening (owner var).
EDITS.append(('S1 spring HL',
    "    if (owner && owner._clipDriveAt && ((typeof performance!=='undefined' ? performance.now() : Date.now()) - owner._clipDriveAt) < 120) {",
    "    if ((window.BANNON_SKELETON_FIX ? window.BANNON_SKELETON_FIX.__clipDriving(owner) : (owner && owner._clipDriveAt && ((typeof performance!=='undefined' ? performance.now() : Date.now()) - owner._clipDriveAt) < 120))) {"))
# S2 — updateProcedural dispatch gate.
EDITS.append(('S2 dispatch',
    "  const _clipDriving = !!(this._clipDriveAt && (performance.now() - this._clipDriveAt) < 120);",
    "  const _clipDriving = (window.BANNON_SKELETON_FIX ? window.BANNON_SKELETON_FIX.__clipDriving(this) : !!(this._clipDriveAt && (performance.now() - this._clipDriveAt) < 120));"))
# S3 — poseGuard spring tightening.
EDITS.append(('S3 guard spring',
    "  if (this._clipDriveAt && (performance.now() - this._clipDriveAt) < 120){",
    "  if ((window.BANNON_SKELETON_FIX ? window.BANNON_SKELETON_FIX.__clipDriving(this) : (this._clipDriveAt && (performance.now() - this._clipDriveAt) < 120))){"))
# S4 — poseGuard stand-down gate.
EDITS.append(('S4 guard gate',
    "  if (this._clipDriveAt && (performance.now() - this._clipDriveAt) < 120) return;",
    "  if ((window.BANNON_SKELETON_FIX ? window.BANNON_SKELETON_FIX.__clipDriving(this) : (this._clipDriveAt && (performance.now() - this._clipDriveAt) < 120))) return;"))
# S5 — updateFighterModel pelvis follow + calm gate.
EDITS.append(('S5 model',
    "  var _clipDriving = !!(f._clipDriveAt && (performance.now() - f._clipDriveAt) < 120);",
    "  var _clipDriving = (window.BANNON_SKELETON_FIX ? window.BANNON_SKELETON_FIX.__clipDriving(f) : !!(f._clipDriveAt && (performance.now() - f._clipDriveAt) < 120));"))
# S6 — pose crossfade skip (60 ms window, same defect).
EDITS.append(('S6 crossfade',
    "        if (!(this._clipDriveAt && (performance.now() - this._clipDriveAt) < 60)){",
    "        if (!(window.BANNON_SKELETON_FIX ? window.BANNON_SKELETON_FIX.__clipDriving(this) : (this._clipDriveAt && (performance.now() - this._clipDriveAt) < 60))){"))
# E8a — native-pose hold becomes opt-in only (F7).
EDITS.append(('E8 native-pose line',
    "  const _nativePose = (window.GLB_NATIVE_POSE!==false && _skinnedGLB && _calm && !(m.userData.rig2k));  // a 2K bind is a T-pose, not a stance (2K RIG ADAPTER)  // hold the model's own perfect pose (no retarget mangling) while standing/idling/walking",
    "  const _nativePose = (window.GLB_NATIVE_POSE===true && _skinnedGLB && _calm && !(m.userData.rig2k));  // [C-SKELETON] bind-pose hold is opt-in only (GLB_NATIVE_POSE===true): calm states run the retarget (guard pose) for every skinned GLB, 2K or not — never hold bind pose as stance (F7). A 2K bind is a T-pose, so 2K never holds."))

NATIVE_ANCHOR = "  // NATIVE POSE (window.GLB_NATIVE_POSE, default ON for skinned GLBs): PROVEN — the raw models render"
NATIVE_NEW = ("  // NATIVE POSE (window.GLB_NATIVE_POSE, opt-in only since C-SKELETON — GLB_NATIVE_POSE===true restores the hold):\n"
              "  // the raw models render perfect, and the old per-bone retarget did mangle them (reversed arms/twist).\n"
              "  // But the hold left every non-2K skinned GLB standing in bind pose (arms-out statue) in calm states,\n"
              "  // and the mangling is fixed since STABLE_LIMB_AIM + the arm leash. So calm states now RUN the retarget\n"
              "  // (guard pose) for every skinned GLB, 2K or not — never hold bind pose as stance (F7). A proper\n"
              "  // idle/locomotion clip (lane B, F1) layers on next and supersedes the aim where it plays.")


def main():
    in_place = len(sys.argv) > 1
    if in_place:
        base = os.path.abspath(sys.argv[1])
        out = base
        out_src = base[:-len('.html')] + '.src.html'
    else:
        base = COMBINED
        out = os.path.join(HERE, 'BANNON_v150.skeleton.html')
        out_src = os.path.join(HERE, 'BANNON_v150.skeleton.src.html')
    engine = open(base, encoding='utf-8', errors='replace').read()
    base_sha = hashlib.sha256(engine.encode('utf-8', errors='replace')).hexdigest()
    print(f'base: {len(engine.encode("utf-8", errors="replace"))} B sha256 {base_sha[:12]}...')
    if in_place:
        # Marker guard (replaces the workspace sha assert — the merged
        # engine's sha is unknowable in advance).
        assert engine.count('<!-- BANNON · BANNON_ANIM_LIVE -->') == 1, 'anim-live brick marker missing — run splice_anim_live.py first — STOP'
        assert 'BANNON_CLIPS2K26 v1.1.0' in engine, 'anim-live clips v1.1.0 not present — STOP'
        assert engine.count('<!-- BANNON · BANNON_TOUCH_DELIVER -->') == 1, 'playability bricks missing — run splice_playability.py first — STOP'
        assert engine.count('<!-- BANNON · BANNON_STRUGGLE_OUT -->') == 1, 'struggle-out brick missing — run splice_playability.py first — STOP'
        if base_sha.startswith(COMBINED_SHA):
            print('WARNING: base sha is the workspace combined-proof output — '
                  'expected the merged engine; continuing only because the marker guard passed')
    else:
        assert base_sha.startswith(COMBINED_SHA), 'base engine is not the combined-proof output — STOP'

    # A. text edits
    n_applied = 0
    for label, old, new in EDITS:
        engine, skipped = replace_once(engine, old, new, label)
        if not skipped:
            n_applied += 1
            print(f'  edit applied: {label}')
    engine, skipped = replace_lines(engine, NATIVE_ANCHOR, 6, NATIVE_NEW, 'E8 native-pose comment')
    if not skipped:
        n_applied += 1
        print('  edit applied: E8 native-pose comment')
    print(f'text edits applied this run: {n_applied} / {len(EDITS) + 1}')

    # B. fragment append
    if engine.count(MARKER) != 0:
        print(f'SKIP fragment: marker already present x{engine.count(MARKER)} (rerun is a no-op)')
    else:
        body = open(FRAG, encoding='utf-8', errors='replace').read()
        r = subprocess.run(['node', '--check', FRAG], capture_output=True, text=True)
        assert r.returncode == 0, f'node --check FAILED for skeleton fix: {r.stderr}'
        print(f'node --check clean: BANNON_SKELETON_FIX ({len(body.encode())} B)')
        idx = engine.rfind('</html>')
        assert idx > 0, 'no </html> in engine'
        engine = engine[:idx] + MARKER + '\n<script>\n' + body + '\n</script>\n' + engine[idx:]
    assert engine.count(MARKER) == 1, f'marker count {engine.count(MARKER)}, expected 1'
    print('marker x1: BANNON_SKELETON_FIX')
    assert engine.rfind('</html>') > engine.rfind('BANNON_SKELETON_FIX'), 'skeleton brick must sit before </html>'
    # every helper call site present
    assert engine.count(HELPER) == 6, f'helper call sites: x{engine.count(HELPER)}, expected 6'
    print('helper call sites x6: __clipDriving')
    data = engine.encode('utf-8', errors='replace')
    open(out, 'wb').write(data)
    open(out_src, 'wb').write(data)
    sha = hashlib.sha256(data).hexdigest()
    print(f'OUT: {out}  {len(data)} B  sha256 {sha}')
    print(f'OUT_SRC: {out_src}')
    if in_place:
        print('NOTE: repo variant — output is the merged engine in place.')
    else:
        print('NOTE: workspace only — deploy is a separate step (git-authenticated push + redeploy + phone check).')


if __name__ == '__main__':
    main()
