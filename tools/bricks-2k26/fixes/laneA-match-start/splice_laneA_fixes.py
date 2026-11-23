#!/usr/bin/env python3
"""BANNON LANE A (match actually starts) — splice script.

Chain (merge-job order): playability -> performance -> AUDIT -> lane A.
  1. Runs the audit splice IN-PROCESS on the combined-proof engine
     (playability + performance already spliced, 6,622,245 B) by importing
     ~/workspace/bannon-audit-all/fixes/splice_audit_fixes.py and overriding
     its BASE / BASE_MD5 / OUT / OUT_SRC. The audit script itself is NOT
     edited or copied — its own assertions (2 span deletions + 76 edits +
     13 fragments) must all pass on the combined engine or this fails loudly.
  2. Asserts all 13 audit markers present exactly once.
  3. Applies lane A's ONE text edit: the pin count-integrity stall inside
     startPin's 20 ms tick, right after the referee-sightline stall.
     Anchor asserted exactly once. If the __laneA fragment is ever absent
     the edit's typeof guard skips the stall and old behaviour stands.
  4. Appends the 2 lane A fragments before the last </html> with
     <!-- BANNON LANEA · <NAME> --> markers, each exactly once.
  5. Writes the output + .src.html twin into this staging dir.

Run: python3 splice_laneA_fixes.py
Exit non-zero on any failed assertion. Never a silent partial splice.
"""
import hashlib, importlib.util, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
WS = os.path.expanduser('~/workspace')
COMBINED = os.path.join(WS, 'bannon-424-merge-prep/combined-proof/BANNON_v150.html')
AUDIT_SPLICE = os.path.join(WS, 'bannon-audit-all/fixes/splice_audit_fixes.py')
AUDIT_OUT = os.path.join(HERE, 'BANNON_v150.auditfix-combined.html')
OUT = os.path.join(HERE, 'BANNON_v150.laneA.html')
OUT_SRC = os.path.join(HERE, 'BANNON_v150.laneA.src.html')

FRAGMENTS = [
    ('LANEA BELL SETTLE', '_frag_LANEA_BELL_SETTLE.js'),
    ('LANEA PIN GUARD', '_frag_LANEA_PIN_GUARD.js'),
]

# (id, old, new) — old must occur EXACTLY ONCE in the audit-spliced engine.
EDITS = []
def edit(eid, old, new):
    EDITS.append((eid, old, new))

# LANEA-1: count-integrity stall in startPin's tick (defect D14). Inserted
# AFTER the complete referee-sightline if/else — NOT between the if and its
# else (an insert there would orphan the else and break the block's syntax).
# Same pattern as the sightline stall: the count only advances while the
# condition holds. The victim's shoulders must stay on the mat (BANNON_PINS'
# own 15 cm test) and the attacker must stay in reach (1.15 m). The first
# 400 ms are grace — a roll-up's pinnedDown pose needs one frame to drop
# the shoulders from standing.
edit('LANEA-1 pin count-integrity stall',
"""      if (refSees){ refTimer += (_pdt || 20); meter._losWarned = false; }
      else if (!meter._losWarned){ meter._losWarned = true; try{ if(typeof announce==='function') announce(window.BANNON_REF&&BANNON_REF.isDown()?'NO REFEREE':'REF CAN\\'T SEE IT','the count is held'); }catch(e){} }""",
"""      if (refSees){ refTimer += (_pdt || 20); meter._losWarned = false; }
      else if (!meter._losWarned){ meter._losWarned = true; try{ if(typeof announce==='function') announce(window.BANNON_REF&&BANNON_REF.isDown()?'NO REFEREE':'REF CAN\\'T SEE IT','the count is held'); }catch(e){} }
      // LANE A (D14): COUNT-INTEGRITY STALL — the count only advances while the
      // victim's shoulders are actually on the mat (the same 15 cm the
      // procedural pin probe uses) and the attacker is still covering them
      // (1.15 m). A pin that started honestly cannot complete after the bodies
      // separate; the count holds where it was, exactly like the sightline
      // stall above. First 400 ms are grace: a roll-up's pinnedDown pose needs
      // one frame to drop the shoulders. Absent __laneA fragment: skipped.
      var _laneA = (typeof window !== 'undefined') ? window.__laneA : null;
      if (_laneA && typeof _laneA.pinCountMayAdvance === 'function' &&
          !_laneA.pinCountMayAdvance(attacker, victim, _pnow).ok){
        if (refSees){ refTimer = Math.max(0, refTimer - (_pdt || 20)); }
        if (!meter._laneAWarned){ meter._laneAWarned = true; try{ if(typeof announce==='function') announce('NO COUNT','the shoulders are off the mat'); }catch(e){} }
      } else { meter._laneAWarned = false; }""")

def md5_like_audit(path):
    with open(path, 'r', encoding='utf-8', errors='replace') as f:
        src = f.read()
    return hashlib.md5(src.encode('utf-8')).hexdigest()

def main():
    # --- Step 1: audit splice on the combined engine, in-process. ---
    spec = importlib.util.spec_from_file_location('splice_audit_fixes', AUDIT_SPLICE)
    audit = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(audit)
    audit.BASE = COMBINED
    audit.BASE_MD5 = md5_like_audit(COMBINED)
    audit.OUT = AUDIT_OUT
    audit.OUT_SRC = AUDIT_OUT + '.src.html'
    print('--- audit splice on combined engine ---')
    audit.main()
    print('audit splice OK -> %s' % AUDIT_OUT)

    with open(AUDIT_OUT, 'r', encoding='utf-8', errors='replace') as f:
        src = f.read()
    print('audit output: %d bytes' % len(src))

    # --- Step 2: assert every audit marker exactly once. ---
    for name, _fname in audit.FRAGMENTS:
        marker = '<!-- BANNON AUDIT \u00b7 %s -->' % name
        n = src.count(marker)
        assert n == 1, 'audit marker %s occurs %d times (want 1)' % (marker, n)
    print('PASS audit markers: %d present, each exactly once' % len(audit.FRAGMENTS))

    # --- Step 3: lane A text edit(s), each asserted exactly once. ---
    for eid, old, new in EDITS:
        n = src.count(old)
        assert n == 1, '%s: anchor occurs %d times (want exactly 1)' % (eid, n)
        src = src.replace(old, new, 1)
        print('PASS edit %-42s' % eid)

    # --- Step 4: append lane A fragments before the last </html>. ---
    assert src.count('</html>') >= 1, 'no </html> found'
    blocks = []
    for name, fname in FRAGMENTS:
        path = os.path.join(HERE, fname)
        with open(path, 'r', encoding='utf-8') as f:
            code = f.read()
        marker = '<!-- BANNON LANEA \u00b7 %s -->' % name
        assert marker not in src, 'marker already present: %s' % marker
        blocks.append('%s\n<script>\n%s\n</script>' % (marker, code))
    idx = src.rfind('</html>')
    src = src[:idx] + '\n'.join(blocks) + '\n' + src[idx:]

    # --- Step 5: verify every lane A marker exactly once; write outputs. ---
    for name, _ in FRAGMENTS:
        marker = '<!-- BANNON LANEA \u00b7 %s -->' % name
        assert src.count(marker) == 1, 'marker %s occurs %d times' % (marker, src.count(marker))
    print('PASS fragments: %d appended, each marker exactly once' % len(FRAGMENTS))

    for out in (OUT, OUT_SRC):
        with open(out, 'w', encoding='utf-8') as f:
            f.write(src)
    print('WROTE %s (%d bytes)' % (OUT, len(src)))
    print('WROTE %s (twin)' % OUT_SRC)
    print('ALL LANEA SPLICE CHECKS PASSED: %d audit fragments asserted + %d edits + %d fragments'
          % (len(audit.FRAGMENTS), len(EDITS), len(FRAGMENTS)))

if __name__ == '__main__':
    try:
        main()
    except AssertionError as e:
        print('SPLICE FAILED: %s' % e, file=sys.stderr)
        sys.exit(1)
