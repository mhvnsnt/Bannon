#!/usr/bin/env python3
"""BANNON LANE E — splice script.

Applies, in order, playability + performance (already in the base) ->
AUDIT splice -> LANE E edits + fragment, producing the lane-E proof engine.

Base:  ~/workspace/bannon-424-merge-prep/combined-proof/BANNON_v150.html
        6,561,248 B, md5 7c6e95f10de9dd664dc5f310d3a762c8
        (anim-live + playability + performance already spliced, 16/16 markers)
Output: ~/workspace/bannon-playtest-fixes-staging/E-camera/BANNON_v150.laneE.html

Conventions (same bar as the audit + fixes lanes):
- Every exact-string edit is asserted to occur EXACTLY ONCE before replacing.
  Any miss fails loudly; never a silent partial splice.
- The audit splice is applied by IMPORTING its module and reusing its EDITS,
  FRAGMENTS and span-delete machinery (C14/C15) — not by re-authoring them.
  All 76 audit anchors occur exactly once in combined-proof (verified
  2026-11-23); the script asserts that again at run time.
- Audit markers are asserted present before the lane-E edits run.
- The lane-E fragment is appended as a <script> block before the last
  </html> with the marker <!-- BANNON LANE E · CAMERA/BLOOM/ENTRANCE -->.
- Rerun is a no-op for fragments only if the output is fresh; the script
  always rebuilds from the base, so rerunning is safe.

Run: python3 splice_lane_E.py
"""
import hashlib, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
BASE = os.path.expanduser('~/workspace/bannon-424-merge-prep/combined-proof/BANNON_v150.html')
BASE_MD5 = '7c6e95f10de9dd664dc5f310d3a762c8'
OUT = os.path.join(HERE, 'BANNON_v150.laneE.html')
AUDIT_DIR = os.path.expanduser('~/workspace/bannon-audit-all/fixes')

sys.path.insert(0, AUDIT_DIR)
import splice_audit_fixes as AUDIT

FRAG = ('LANE E · CAMERA/BLOOM/ENTRANCE', '_frag_E1_CAMERA_BLOOM_ENTRANCE.js')

# (id, old, new) — old must occur EXACTLY ONCE in the audit-spliced base.
EDITS = [
    ('E-CAM-1 match dist',
     '  let dist = clamp(4.8 + sep*0.5, 5.2, 9.5);',
     '  let dist = clamp(3.6 + sep*0.45, 4.0, 6.5); // LANE E: [INFERRED] 2K26-style framing — fighter ~37% frame height at sep 2 (was ~9 m back, ~20%)'),
    ('E-CAM-2 hardZ',
     '    const hardZ = 6.5 + dist*0.48;',
     '    const hardZ = 2.6 + dist*0.55; // LANE E: hard cam follows the closer dist'),
    ('E-ENT-1 STAGE shot',
     '        return { px: 0, py: fy + 1.15, pz: -(hz) + 1.2,',
     '        return { px: 0, py: fy + 2.1, pz: -(hz) + 1.2, // LANE E: above seated heads'),
    ('E-ENT-2 RAMP shot',
     '        return { px: fx + 3.1, py: fy + 1.45, pz: fz + 1.6,',
     '        return { px: fx + 1.4, py: fy + 2.05, pz: fz + 1.6, // LANE E: inside the ramp corridor, above heads'),
    ('E-ENT-3 APRON shot',
     '        return { px: fx * 0.4, py: fy + 1.5, pz: -(hz) + 2.4,',
     '        return { px: fx * 0.4, py: fy + 2.05, pz: -(hz) + 2.4, // LANE E: above heads'),
    ('E-ENT-4 RING shot',
     '        return { px: fx + 1.7, py: fy + 0.85, pz: fz + 1.9,',
     '        return { px: fx + 1.2, py: fy + 1.6, pz: fz + 1.4, // LANE E: raised off the mat, tightened'),
    ('E-BLOOM-1 retune',
     '      const bloom=new THREE.UnrealBloomPass(new THREE.Vector2(window.innerWidth*pxRatio, window.innerHeight*pxRatio), 1.35, 0.52, 0.72);',
     '      const bloom=new THREE.UnrealBloomPass(new THREE.Vector2(window.innerWidth*pxRatio, window.innerHeight*pxRatio), 0.9, 0.45, 0.85); // LANE E: [INFERRED] angle-specific retune — threshold up so only true emissives bloom'),
    ('E-ROPE-1 procedural ropes',
     '    const ropeMat = new THREE.MeshStandardMaterial({ color:accentCol, emissive:accentCol, emissiveIntensity:2.2, roughness:0.38, metalness:0.15, envMapIntensity:0.9 });',
     '    const ropeMat = new THREE.MeshStandardMaterial({ color:accentCol, emissive:accentCol, emissiveIntensity:0.7, roughness:0.38, metalness:0.15, envMapIntensity:0.9 }); // LANE E: D11+D18 — was 2.2, blew out to cream under bloom'),
    ('E-ROPE-2 hex-ring ropes',
     '  var ropeMat = new THREE.MeshStandardMaterial({ color:acc, emissive:acc, emissiveIntensity:1.4, roughness:0.38, metalness:0.15, envMapIntensity:0.9 });',
     '  var ropeMat = new THREE.MeshStandardMaterial({ color:acc, emissive:acc, emissiveIntensity:0.7, roughness:0.38, metalness:0.15, envMapIntensity:0.9 }); // LANE E: D11+D18 — was 1.4'),
    ('E-PROPS-1 spawns',
     "  var SPAWNS=[ ['STEEL_CHAIR',4.6,0,2.6], ['BASEBALL_BAT',-4.6,0,2.6], ['BARBWIRE_BAT',-4.6,0,-2.6], ['SHOVEL',4.6,0,-2.6],\n"
     "               ['TABLE',0,0,3.9], ['LADDER',-5.4,0,0],",
     "  var SPAWNS=[ ['STEEL_CHAIR',-5.8,0,-3.2], ['BASEBALL_BAT',5.8,0,-3.2], ['BARBWIRE_BAT',-4.6,0,-2.6], ['SHOVEL',4.6,0,-2.6],\n"
     "               ['TABLE',-4.2,0,-4.8], ['LADDER',4.2,0,-4.8], // LANE E: B4 — the four foreground items move to the far side, out of the hard-cam corridor, clear of the ramp corridor; nothing removed"),
    ('E-CROWD-1 spec bucket',
     '  var spec = { torso: [], head: [], hair: [], thigh: [], shin: [], arm: [], sign: [], phone: [] };',
     '  var spec = { torso: [], head: [], hair: [], thigh: [], shin: [], arm: [], sign: [], phone: [], billboard: [] }; // LANE E: P1-6 completion — the missing bucket; without it build() threw on the first far fan'),
    ('E-CROWD-2 billboard material',
     '    torso: patchAtlasMaterial(new THREE.MeshBasicMaterial({ map: shirtTex }), 4, 4),',
     '    torso: patchAtlasMaterial(new THREE.MeshBasicMaterial({ map: shirtTex }), 4, 4),\n'
     '    billboard: patchAtlasMaterial(new THREE.MeshBasicMaterial({ map: shirtTex, side: THREE.DoubleSide }), 4, 4), // LANE E: P1-6 completion — the missing material (shirt atlas, DoubleSide per the P1-6 NOTE)'),
    ('E-CROWD-3 billboard aPattern',
     "      if (kind === 'torso' || kind === 'sign'){",
     "      if (kind === 'torso' || kind === 'sign' || kind === 'billboard'){ // LANE E: P1-6 completion — the billboard kind needs its atlas pattern too"),
]


def main():
    with open(BASE, 'r', encoding='utf-8', errors='replace') as f:
        src = f.read()
    md5 = hashlib.md5(src.encode('utf-8')).hexdigest()
    assert md5 == BASE_MD5, 'base md5 mismatch: got %s, want %s' % (md5, BASE_MD5)
    print('base OK: %d bytes, md5 %s' % (len(src), md5))

    # ---- 1. AUDIT splice (imported, not re-authored) ----
    for eid, start, end, must_c, must_nc, repl in [
        ('C15 delete first BANNON_ITEMS copy', AUDIT.C15_START, AUDIT.C15_END,
         AUDIT.C15_MUST_CONTAIN, AUDIT.C15_MUST_NOT_CONTAIN,
         "/* AUDIT C15: first BANNON_ITEMS copy deleted — byte-identical second\n   copy below is the live one; the first only shadowed it. */"),
        ('C14 delete startEntrance/updateEntrance', AUDIT.C14_START, AUDIT.C14_END,
         AUDIT.C14_MUST_CONTAIN, [],
         "  // AUDIT C14: startEntrance/updateEntrance deleted — dead code, zero\n  // callers; entrances run through BANNON_WALKOUT + SEQ + BANNON_ENTRANCE.play."),
    ]:
        src, n = AUDIT.apply_span_delete(src, eid, start, end, must_c, must_nc, repl)
        print('PASS span %-42s (%d chars removed)' % (eid, n))
    for eid, old, new in AUDIT.EDITS:
        n = src.count(old)
        assert n == 1, 'AUDIT %s: anchor occurs %d times (want exactly 1)' % (eid, n)
        src = src.replace(old, new, 1)
        print('PASS audit edit %-42s' % eid)
    assert src.count('</html>') >= 1, 'no </html> found'
    blocks = []
    for name, fname in AUDIT.FRAGMENTS:
        path = os.path.join(AUDIT_DIR, fname)
        with open(path, 'r', encoding='utf-8') as f:
            code = f.read()
        marker = '<!-- BANNON AUDIT · %s -->' % name
        assert marker not in src, 'audit marker already present: %s' % marker
        blocks.append('%s\n<script>\n%s\n</script>' % (marker, code))
    idx = src.rfind('</html>')
    src = src[:idx] + '\n'.join(blocks) + '\n' + src[idx:]
    for name, _ in AUDIT.FRAGMENTS:
        marker = '<!-- BANNON AUDIT · %s -->' % name
        assert src.count(marker) == 1, 'audit marker %s occurs %d times' % (marker, src.count(marker))
    print('PASS audit fragments: %d appended, each marker exactly once' % len(AUDIT.FRAGMENTS))

    # ---- 2. LANE E edits ----
    for eid, old, new in EDITS:
        n = src.count(old)
        assert n == 1, '%s: anchor occurs %d times (want exactly 1)' % (eid, n)
        src = src.replace(old, new, 1)
        print('PASS lane E edit %-42s' % eid)

    # ---- 3. LANE E fragment ----
    name, fname = FRAG
    with open(os.path.join(HERE, fname), 'r', encoding='utf-8') as f:
        code = f.read()
    marker = '<!-- BANNON LANE E · %s -->' % name
    assert marker not in src, 'lane E marker already present'
    idx = src.rfind('</html>')
    src = src[:idx] + '%s\n<script>\n%s\n</script>\n' % (marker, code) + src[idx:]
    assert src.count(marker) == 1, 'lane E marker occurs %d times' % src.count(marker)
    print('PASS lane E fragment: marker exactly once')

    with open(OUT, 'w', encoding='utf-8') as f:
        f.write(src)
    print('WROTE %s (%d bytes)' % (OUT, len(src)))
    print('ALL LANE E SPLICE CHECKS PASSED: 2 audit spans + %d audit edits + %d audit fragments + %d lane E edits + 1 lane E fragment'
          % (len(AUDIT.EDITS), len(AUDIT.FRAGMENTS), len(EDITS)))


if __name__ == '__main__':
    try:
        main()
    except AssertionError as e:
        print('SPLICE FAILED: %s' % e, file=sys.stderr)
        sys.exit(1)
