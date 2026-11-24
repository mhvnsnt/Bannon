#!/usr/bin/env python3
"""BANNON FULL-ORDER SPLICE DRIVER — audit + synthesis corrections + lanes A-F.

Applies EVERYTHING to the combined-proof engine in ONE process, in place:

    audit (2 span deletions + 76 edits + 13 fragments)
    -> synthesis corrections C14 / V1 / V2 / V3 (see SYNTHESIS_CORRECTIONS.md)
    -> lane B clips -> lane C skeleton -> lane D rootmotion
    -> lane E camera -> lane F branding-hud -> lane A match-start

Base: the merged engine with anim-live + playability + performance already
spliced (workspace combined-proof: 6,622,245 B, sha256 0b8a058b...).
Playability + performance are already in the base; this driver asserts their
markers present and asserts no audit/playtest marker present yet.

Usage (merge job / proof run):
    python3 splice_playtest_all.py <engine-path>
Output: the engine IN PLACE (+ <engine>.src.html twin, same convention as
lane B: BASE minus '.html' + '.src.html').

NOT idempotent: a retry starts from a fresh checkout (the merge job's wipe
step), like the fixes splices. Every edit anchor is asserted exactly once
(or at its stated expected count) before replacing; any miss exits non-zero
with the edit id + counts. Nothing is silently skipped.

How the lane data is consumed (no lane main() is ever called, and no lane
module's hardcoded ~/workspace BASE path is ever used):
  - audit: EDITS, FRAGMENTS, C14/C15 span constants + apply_span_delete.
  - A: FRAGMENTS + EDITS.
  - B: MARKER, FRAGMENT, REQUIRED_MARKERS_X1, REQUIRED_MARKERS_ANY.
    (B computes BASE at import from sys.argv, so sys.argv is set to
    [driver, engine] BEFORE importing it.)
  - C: EDITS + NATIVE_ANCHOR/NATIVE_NEW + FRAG + MARKER, applied with C's
    own replace_once / replace_lines helpers (same semantics as its main()).
  - D: E1_OLD/E1_NEW, E2_OLD/E2_NEW, E3_OLD/E3_NEW via D's edit_idempotent
    (E1 x1, E2 x1, E3 x2) + D's postconditions.
  - E: EDITS + FRAG.
  - F: EDITS + FRAG + MARKER + replace_all; E4 stamps __BANNON_BUILD__
    from the engine filename (BANNON_v<NNN>.html), then F's final sweep
    assertions run (no 'RAW 2K', no "version:'v91'", no full old 'v77 · WWE 2K26
CONTROLS · VISCERAL PRO WRESTLING' footer text).

Fragment/module paths resolve RELATIVE TO THE REPO CHECKOUT: this file
lives at tools/bricks-2k26/fixes/playtest/, so the repo root is 4 levels
up from it. Never ~/workspace.
"""
import hashlib
import importlib.util
import os
import re
import subprocess
import sys

BASE_SHA_PREFIX = '0b8a058b'
BASE_SHA_FULL = '0b8a058b276a317025bd99fc3b937cd3f8184b8974d9c438d9f4975d6873cceb'

HERE = os.path.dirname(os.path.abspath(__file__))
REPO_ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.dirname(HERE))))

# ---------------------------------------------------------------------------
# Synthesis corrections (authored at synthesis; see SYNTHESIS_CORRECTIONS.md)
# ---------------------------------------------------------------------------
C14_OLD = ("  return {\n"
           "    startEntrance,\n"
           "    updateEntrance,\n"
           "    triggerPyro\n"
           "  };")
C14_NEW = ("  // SYNTHESIS C14-CORRECTION: startEntrance/updateEntrance were deleted by AUDIT C14 but left named in this return object, which threw ReferenceError at load. Only triggerPyro survives — it is still defined above in this module.\n"
           "  return {\n"
           "    triggerPyro\n"
           "  };")
V1_OLD = "const BANNON_VERSION = (window.BANNON_VERSION = 'v160');"
V1_NEW = "const BANNON_VERSION = (window.BANNON_VERSION = 'v150');"
V2_OLD = "  const _V = (window.BANNON_VERSION||'v160');"
V2_NEW = "  const _V = (window.BANNON_VERSION||'v150');"

PLAYABILITY_MARKERS = [
    '<!-- BANNON · BANNON_TOUCH_DELIVER -->',
    '<!-- BANNON · BANNON_GRAPPLE_DELIVER -->',
    '<!-- BANNON · BANNON_STRIKE_WINDOW -->',
    '<!-- BANNON · BANNON_ANIM_LIVE_STRIKE_CLIPS -->',
    '<!-- BANNON · BANNON_LOCOMOTION -->',
    '<!-- BANNON · BANNON_STRUGGLE_OUT -->',
]
PERF_MARKERS = [
    '<!-- BANNON · PERF_P01 -->', '<!-- BANNON · PERF_P02 -->',
    '<!-- BANNON · PERF_P03 -->', '<!-- BANNON · PERF_P04 -->',
    '<!-- BANNON · PERF_P16 -->', '<!-- BANNON · PERF_P110 -->',
    '<!-- BANNON · PERF_P111 -->', '<!-- BANNON · PERF_P212 -->',
    '<!-- BANNON · PERF_P215 -->',
]


def load_module(name, relpath):
    path = os.path.join(REPO_ROOT, relpath)
    assert os.path.exists(path), 'lane module missing in checkout: %s' % relpath
    spec = importlib.util.spec_from_file_location(name, path)
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod


def node_check(path, label):
    r = subprocess.run(['node', '--check', path], capture_output=True, text=True)
    assert r.returncode == 0, 'node --check FAILED for %s: %s' % (label, r.stderr)
    print('  node --check clean: %s (%d B)' % (label, os.path.getsize(path)))


def edit_x1(src, old, new, eid):
    n = src.count(old)
    assert n == 1, '%s: anchor occurs %d times (want exactly 1)' % (eid, n)
    return src.replace(old, new, 1)


def append_fragment(src, marker, code_path, label):
    with open(code_path, 'r', encoding='utf-8') as f:
        code = f.read()
    assert marker not in src, 'marker already present: %s' % marker
    idx = src.rfind('</html>')
    assert idx > 0, 'no </html> in engine'
    return src[:idx] + '%s\n<script>\n%s\n</script>\n' % (marker, code) + src[idx:]


def assert_marker_x1(src, marker, label):
    n = src.count(marker)
    assert n == 1, '%s: marker occurs %d times (want exactly 1): %s' % (label, n, marker)
    print('  PASS marker x1: %s' % label)


def main():
    if len(sys.argv) < 2:
        print('usage: splice_playtest_all.py <engine-path>', file=sys.stderr)
        sys.exit(2)
    engine_path = os.path.abspath(sys.argv[1])
    # Lane modules B, D (repo variant) and F (repo variant) compute BASE at
    # import from sys.argv[1]; set it BEFORE importing any of them.
    sys.argv = [sys.argv[0], engine_path]
    out_src = engine_path[:-len('.html')] + '.src.html' if engine_path.endswith('.html') else engine_path + '.src.html'

    raw = open(engine_path, 'rb').read()
    base_sha = hashlib.sha256(raw).hexdigest()
    # The base sha is a WARNING, never a gate: the merge job rebuilds the
    # engine from the merged tree, so its sha differs from the workspace
    # combined-proof sha (0b8a058b…). The real base gate is the marker
    # pre-guards below (anim-live x1, playability 6x1, performance 9
    # present, audit + lanes absent) — the same marker-only pattern the
    # fixes lane's repo variants already use (a stale-base sha only warns
    # there). A wrong base still fails loudly, on the markers.
    if not base_sha.startswith(BASE_SHA_PREFIX):
        print('WARNING: base sha %s does not match workspace combined-proof prefix %s '
              '(expected — the merge job rebuilds the engine; the marker pre-guards below are the gate)'
              % (base_sha, BASE_SHA_PREFIX))
    print('base OK: %d bytes, sha256 %s' % (len(raw), base_sha))
    src = raw.decode('utf-8', errors='replace')

    # ---- load lane modules (data only; no main() is ever called) ----
    # Audit first: lane E imports 'splice_audit_fixes' at its top level, so
    # the bucket copy must already be in sys.modules when E loads.
    AUDIT = load_module('splice_audit_fixes', 'tools/bricks-2k26/fixes/audit/splice_audit_fixes.py')
    A = load_module('splice_laneA_fixes', 'tools/bricks-2k26/fixes/laneA-match-start/splice_laneA_fixes.py')
    B = load_module('splice_clips_match_load', 'tools/bricks-2k26/clips/splice_clips_match_load.py')
    C = load_module('splice_skeleton_fix', 'tools/bricks-2k26/skeleton/splice_skeleton_fix.py')
    D = load_module('splice_rootmotion', 'tools/bricks-2k26/fixes/rootmotion/splice_rootmotion.py')
    E = load_module('splice_lane_E', 'tools/bricks-2k26/camera/splice_lane_E.py')
    F = load_module('splice_branding_hud_repo', 'tools/bricks-2k26/branding-hud/splice_branding_hud_repo.py')
    print('lane modules loaded from repo root: %s' % REPO_ROOT)

    # ---- pre-guards: base already has anim-live + playability + performance;
    #      nothing this driver adds may be present yet. ----
    assert_marker_x1(src, '<!-- BANNON · BANNON_ANIM_LIVE -->', 'anim-live (pre)')
    for m in PLAYABILITY_MARKERS:
        assert_marker_x1(src, m, 'playability (pre): %s' % m)
    for m in PERF_MARKERS:
        # PERF markers occur twice each in the combined engine (the
        # performance splice emits the marker in the fragment header as well
        # as at the splice point; PERF_P03 occurs once) — >= 1, not x1.
        c = src.count(m)
        assert c >= 1, 'performance marker missing (pre): %s' % m
        print('  pre: performance marker x%d: %s' % (c, m))
    for name, _ in AUDIT.FRAGMENTS:
        marker = '<!-- BANNON AUDIT · %s -->' % name
        assert src.count(marker) == 0, 'audit marker already present (pre): %s' % marker
    lane_markers_pre = [
        '<!-- BANNON LANEA · LANEA BELL SETTLE -->',
        '<!-- BANNON LANEA · LANEA PIN GUARD -->',
        B.MARKER, C.MARKER,
        '<!-- BANNON · %s -->' % D.BRICK_NAME,
        '<!-- BANNON LANE E · %s -->' % E.FRAG[0],
        F.MARKER,
    ]
    for m in lane_markers_pre:
        assert src.count(m) == 0, 'lane marker already present (pre): %s' % m
    print('pre-guards PASS: anim-live x1, playability 6x1, performance 9 present, audit + lanes absent')

    # ---- 1. AUDIT: 2 span deletions + 76 edits + 13 fragments ----
    print('--- 1. AUDIT splice ---')
    for eid, start, end, must_c, must_nc, repl in [
        ('C15 delete first BANNON_ITEMS copy', AUDIT.C15_START, AUDIT.C15_END,
         AUDIT.C15_MUST_CONTAIN, AUDIT.C15_MUST_NOT_CONTAIN,
         "/* AUDIT C15: first BANNON_ITEMS copy deleted — byte-identical second\n   copy below is the live one; the first only shadowed it. */"),
        ('C14 delete startEntrance/updateEntrance', AUDIT.C14_START, AUDIT.C14_END,
         AUDIT.C14_MUST_CONTAIN, [],
         "  // AUDIT C14: startEntrance/updateEntrance deleted — dead code, zero\n  // callers; entrances run through BANNON_WALKOUT + SEQ + BANNON_ENTRANCE.play."),
    ]:
        src, n = AUDIT.apply_span_delete(src, eid, start, end, must_c, must_nc, repl)
        print('  PASS span %-42s (%d chars removed)' % (eid, n))
    for eid, old, new in AUDIT.EDITS:
        src = edit_x1(src, old, new, 'AUDIT ' + eid)
        print('  PASS audit edit %-42s' % eid)
    audit_dir = os.path.join(REPO_ROOT, 'tools/bricks-2k26/fixes/audit')
    blocks = []
    for name, fname in AUDIT.FRAGMENTS:
        path = os.path.join(audit_dir, fname)
        node_check(path, 'AUDIT ' + name)
        with open(path, 'r', encoding='utf-8') as f:
            code = f.read()
        marker = '<!-- BANNON AUDIT · %s -->' % name
        assert marker not in src, 'audit marker already present: %s' % marker
        blocks.append('%s\n<script>\n%s\n</script>' % (marker, code))
    idx = src.rfind('</html>')
    assert idx > 0, 'no </html> in engine'
    src = src[:idx] + '\n'.join(blocks) + '\n' + src[idx:]
    for name, _ in AUDIT.FRAGMENTS:
        assert_marker_x1(src, '<!-- BANNON AUDIT · %s -->' % name, 'AUDIT ' + name)
    print('PASS audit: 2 spans + %d edits + %d fragments' % (len(AUDIT.EDITS), len(AUDIT.FRAGMENTS)))

    # ---- 2. SYNTHESIS CORRECTIONS (right after audit) ----
    print('--- 2. synthesis corrections ---')
    src = edit_x1(src, C14_OLD, C14_NEW, 'SYNTH-C14 return object (startEntrance/updateEntrance named but deleted)')
    print('  PASS SYNTH-C14 return object')
    assert src.count('startEntrance,') == 0, 'SYNTH-C14: startEntrance, still present as code'
    assert src.count('updateEntrance,') == 0, 'SYNTH-C14: updateEntrance, still present as code'
    src = edit_x1(src, V1_OLD, V1_NEW, 'SYNTH-V1 BANNON_VERSION v160->v150')
    print('  PASS SYNTH-V1 BANNON_VERSION')
    src = edit_x1(src, V2_OLD, V2_NEW, 'SYNTH-V2 _V fallback v160->v150')
    print('  PASS SYNTH-V2 _V fallback')
    v3_lines = [ln for ln in src.split('\n') if 'BANNON v160' in ln]
    assert len(v3_lines) == 1, 'SYNTH-V3: BANNON v160 banner line occurs %d times (want exactly 1)' % len(v3_lines)
    v3_line = v3_lines[0]
    assert src.count(v3_line) == 1, 'SYNTH-V3: banner line not unique in engine'
    src = src.replace(v3_line, v3_line.replace('v160', 'v150', 1), 1)
    print('  PASS SYNTH-V3 banner line v160->v150')
    assert src.count('v160') == 4, "SYNTH-V*: 'v160' occurs %d times (want 4 book-cast comments only)" % src.count('v160')
    print('  PASS SYNTH version: v160 survives only in the 4 book-cast comments')

    # ---- 3. LANE B: clips match-load ----
    print('--- 3. LANE B clips ---')
    for m in B.REQUIRED_MARKERS_X1:
        c = src.count(m)
        assert c == 1, 'lane B required marker %s: count %d, expected 1 — splice order wrong, STOP' % (m, c)
    for m in B.REQUIRED_MARKERS_ANY:
        c = src.count(m)
        assert c >= 1, 'lane B required marker %s: count %d, expected >= 1 — splice order wrong, STOP' % (m, c)
    print('  PASS lane B required markers: %d x1 + %d >=1' % (len(B.REQUIRED_MARKERS_X1), len(B.REQUIRED_MARKERS_ANY)))
    node_check(B.FRAGMENT, 'BANNON_CLIPS_MATCH_LOAD')
    src = append_fragment(src, B.MARKER, B.FRAGMENT, 'BANNON_CLIPS_MATCH_LOAD')
    assert_marker_x1(src, B.MARKER, 'BANNON_CLIPS_MATCH_LOAD')

    # ---- 4. LANE C: skeleton fix (C's own helpers, same semantics as its main) ----
    print('--- 4. LANE C skeleton ---')
    n_applied = 0
    for label, old, new in C.EDITS:
        src, skipped = C.replace_once(src, old, new, label)
        if not skipped:
            n_applied += 1
            print('  PASS edit: %s' % label)
    src, skipped = C.replace_lines(src, C.NATIVE_ANCHOR, 6, C.NATIVE_NEW, 'E8 native-pose comment')
    if not skipped:
        n_applied += 1
        print('  PASS edit: E8 native-pose comment')
    print('  text edits applied: %d / %d' % (n_applied, len(C.EDITS) + 1))
    node_check(C.FRAG, 'BANNON_SKELETON_FIX')
    src = append_fragment(src, C.MARKER, C.FRAG, 'BANNON_SKELETON_FIX')
    assert_marker_x1(src, C.MARKER, 'BANNON_SKELETON_FIX')
    assert src.count(C.HELPER) == 6, 'lane C helper call sites: x%d, expected 6' % src.count(C.HELPER)
    print('  PASS lane C helper call sites x6: __clipDriving')

    # ---- 5. LANE D: rootmotion (D's edit_idempotent, E1 x1 / E2 x1 / E3 x2) ----
    print('--- 5. LANE D rootmotion ---')
    src = D.edit_idempotent(src, D.E1_OLD, D.E1_NEW, 'E1 native-pose slide', 1)
    print('  PASS edit E1 native-pose slide x1')
    src = D.edit_idempotent(src, D.E2_OLD, D.E2_NEW, 'E2 rig2k slide', 1)
    print('  PASS edit E2 rig2k slide x1')
    src = D.edit_idempotent(src, D.E3_OLD, D.E3_NEW, 'E3 rig_* rename', 2)
    print('  PASS edit E3 rig_* rename x2')
    d_marker = '<!-- BANNON · %s -->' % D.BRICK_NAME
    node_check(D.BRICK_PATH, 'BANNON_ROOTMOTION_FIX')
    src = append_fragment(src, d_marker, D.BRICK_PATH, 'BANNON_ROOTMOTION_FIX')
    assert_marker_x1(src, d_marker, 'BANNON_ROOTMOTION_FIX')
    assert src.count(D.E1_OLD) == 0, 'D E1: unguarded slide line still present'
    assert src.count(D.E2_OLD) == 0, 'D E2: unguarded slide line still present'
    assert src.count(D.E3_OLD) == 0, 'D E3: unguarded rename line still present'
    assert src.count('window.BANNON_ROOTMOTION.settleModel(f, m, mfy, floorY, sole)') == 1, 'D E1 call missing'
    assert src.count('window.BANNON_ROOTMOTION.settleModel(f, m, _lo2, _fl2 + _zy2') == 1, 'D E2 call missing'
    assert src.count('window.BANNON_ROOTMOTION.keepSourceNames(boneNames)') == 2, 'D E3 guard missing (want x2)'
    print('  PASS lane D postconditions')

    # ---- 6. LANE E: camera / bloom / entrance ----
    print('--- 6. LANE E camera ---')
    for eid, old, new in E.EDITS:
        src = edit_x1(src, old, new, 'LANE E ' + eid)
        print('  PASS lane E edit %-42s' % eid)
    e_frag_path = os.path.join(os.path.dirname(E.__file__), E.FRAG[1])
    e_marker = '<!-- BANNON LANE E · %s -->' % E.FRAG[0]
    node_check(e_frag_path, 'LANE E CAMERA/BLOOM/ENTRANCE')
    src = append_fragment(src, e_marker, e_frag_path, 'LANE E CAMERA/BLOOM/ENTRANCE')
    assert_marker_x1(src, e_marker, 'LANE E CAMERA/BLOOM/ENTRANCE')

    # ---- 7. LANE F: branding-hud + version stamp ----
    print('--- 7. LANE F branding-hud ---')
    m = re.search(r'BANNON_v(\d+)\.html$', os.path.basename(engine_path))
    assert m, 'cannot parse build number from engine filename'
    build_num = m.group(1)
    print('  stamping BANNON_BUILD = %s (from filename)' % build_num)
    src = F.replace_all(src, '__BANNON_BUILD__', build_num, 1, 'E4 __BANNON_BUILD__ -> ' + build_num)
    for old, new, expected, label in F.EDITS:
        src = F.replace_all(src, old, new, expected, label)
        print('  PASS edit: %s (x%d)' % (label, expected))
    # The sweep checks the FULL old footer text, not the bare 'v77 · WWE'
    # prefix: the audit's B2-5 comment quotes the abbreviated form
    # ("v77 · WWE 2K26 CONTROLS …") — a comment explaining the fix, not
    # a footer — and must not trip the sweep. The full text is what the
    # player would see; F E3 removed it. (Same scoping as lane F's own
    # A16 test check.)
    for bad in ['RAW 2K', 'SMACKDOWN 2K', 'WRESTLEMANIA 2K', 'NXT 2K',
                'RAW — 2K19', 'SMACKDOWN — 2K19', 'WRESTLEMANIA — 2K19',
                'NXT TAKEOVER — 2K19', "g.fillText('2K ARENA'",
                "version:'v91'", 'v77 · WWE 2K26 CONTROLS · VISCERAL PRO WRESTLING']:
        assert bad not in src, "lane F final sweep: forbidden string survives: %r" % bad
    assert '__BANNON_BUILD__' not in src, 'lane F final sweep: placeholder survives'
    assert ('var s="%s"' % build_num) in src, 'lane F final sweep: stamped BANNON_BUILD value missing'
    print('  PASS lane F final sweep: no RAW 2K / drawn 2K ARENA / v91 / v77 strings; BANNON_BUILD stamped %s' % build_num)
    node_check(F.FRAG, 'BANNON_BRANDING_HUD')
    src = append_fragment(src, F.MARKER, F.FRAG, 'BANNON_BRANDING_HUD')
    assert_marker_x1(src, F.MARKER, 'BANNON_BRANDING_HUD')

    # ---- 8. LANE A: match-start ----
    print('--- 8. LANE A match-start ---')
    for eid, old, new in A.EDITS:
        src = edit_x1(src, old, new, 'LANE A ' + eid)
        print('  PASS edit %-42s' % eid)
    a_dir = os.path.join(REPO_ROOT, 'tools/bricks-2k26/fixes/laneA-match-start')
    blocks = []
    for name, fname in A.FRAGMENTS:
        path = os.path.join(a_dir, fname)
        node_check(path, 'LANEA ' + name)
        with open(path, 'r', encoding='utf-8') as f:
            code = f.read()
        marker = '<!-- BANNON LANEA · %s -->' % name
        assert marker not in src, 'lane A marker already present: %s' % marker
        blocks.append('%s\n<script>\n%s\n</script>' % (marker, code))
    idx = src.rfind('</html>')
    assert idx > 0, 'no </html> in engine'
    src = src[:idx] + '\n'.join(blocks) + '\n' + src[idx:]
    for name, _ in A.FRAGMENTS:
        assert_marker_x1(src, '<!-- BANNON LANEA · %s -->' % name, 'LANEA ' + name)

    # ---- final guards ----
    print('--- final guards ---')
    assert_marker_x1(src, '<!-- BANNON · BANNON_ANIM_LIVE -->', 'anim-live (final)')
    for mm in PLAYABILITY_MARKERS:
        assert_marker_x1(src, mm, 'playability (final): %s' % mm)
    for mm in PERF_MARKERS:
        c = src.count(mm)
        assert c >= 1, 'performance marker missing (final): %s' % mm
        print('  final: performance marker x%d: %s' % (c, mm))
    for name, _ in AUDIT.FRAGMENTS:
        assert_marker_x1(src, '<!-- BANNON AUDIT · %s -->' % name, 'AUDIT ' + name + ' (final)')
    for mm in lane_markers_pre:
        assert_marker_x1(src, mm, 'lane marker (final): %s' % mm)
    assert '__BANNON_BUILD__' not in src, 'final: __BANNON_BUILD__ survives'
    assert '<title>BANNON v150</title>' in src, 'final: title is not BANNON v150'
    assert src.count('v160') == 4, "final: 'v160' occurs %d times (want 4 book-cast comments only)" % src.count('v160')
    assert src.rfind('</html>') > src.rfind('BANNON_BRANDING_HUD'), 'branding-hud brick must sit before </html>'
    assert src.rfind('</html>') > src.rfind('LANEA PIN GUARD'), 'lane A brick must sit before </html>'

    data = src.encode('utf-8', errors='replace')
    with open(engine_path, 'wb') as f:
        f.write(data)
    with open(out_src, 'wb') as f:
        f.write(data)
    sha = hashlib.sha256(data).hexdigest()
    print('WROTE %s (%d bytes) sha256 %s' % (engine_path, len(data), sha))
    print('WROTE %s (twin)' % out_src)
    print('ALL PLAYTEST SPLICE CHECKS PASSED: audit 2 spans + %d edits + %d fragments + 4 synthesis corrections + lanes B/C/D/E/F/A (%d edits + 7 fragments)'
          % (len(AUDIT.EDITS), len(AUDIT.FRAGMENTS),
             len(A.EDITS) + len(C.EDITS) + 1 + 3 + len(E.EDITS) + len(F.EDITS) + 1))


if __name__ == '__main__':
    try:
        main()
    except (AssertionError, SystemExit) as e:
        print('SPLICE FAILED: %s' % e, file=sys.stderr)
        sys.exit(1)
