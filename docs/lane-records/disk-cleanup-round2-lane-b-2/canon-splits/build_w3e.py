#!/usr/bin/env python3
"""#262 follow-up (muse/wave3e-huntb): clean the old dual/blend language
from merge_wave3e_models.py's docstring + WAVE3E_CANON.md, to match
Mars's ~19:01 ruling (Melissa IS Stephanie with a Chyna-type build;
Chyna is her own character). Doc/comment-only; touches NOTHING else on
the branch (special converter resolution in force).

Writes retarget/out3e/merge_wave3e_models.py + WAVE3E_CANON.md.
"""
import os
import subprocess
import sys

W = '/home/hatch/workspace/bannon-canon-splits/retarget/'
OUT = W + 'out3e/'
os.makedirs(OUT, exist_ok=True)


def main():
    script = open(W + 'w3e/merge_wave3e_models.py', encoding='utf-8').read()
    old_doc = """  * Stephanie McMahon + Chyna share ONE book character (Melissa Kennedy,
    dual archetype) but keep SEPARATE roster entries when Chyna lands,
    like Ricochet/Ospreay share The Aerialist — the dual lives in
    canon_name + the bios, not in a merged entry.
"""
    new_doc = """  * Stephanie McMahon IS Melissa Kennedy (Mars 2026-11-21 ~19:01) —
    Melissa is Stephanie with a Chyna-type build via 2K26 body
    morphing (PR #268), NOT the old Chyna/Stephanie dual archetype.
    Chyna is her own character (canon name TBD — Mars's call) with
    her own roster entry (landed on web-upgrade via PR #259).
"""
    assert script.count(old_doc) == 1, 'docstring bullet not unique'
    script = script.replace(old_doc, new_doc)
    open(OUT + 'merge_wave3e_models.py', 'w', encoding='utf-8').write(script)
    r = subprocess.run([sys.executable, '-m', 'py_compile',
                        OUT + 'merge_wave3e_models.py'],
                       capture_output=True, text=True)
    assert r.returncode == 0, r.stderr
    print('merge_wave3e_models.py WROTE (docstring bullet only)')

    canon = open(W + 'w3e/WAVE3E_CANON.md', encoding='utf-8').read()
    old_mix = """- **Book character:** Melissa Kennedy. Faction: The Administration
  (Books 5 Pt 1 + Pt 2, 6 Pt 2). Melissa is a MIX of Stephanie
  McMahon and Chyna together (Mars, 2026-11-21 ~12:48) — solved by
  body-morphing Stephanie with the 2K files' body morphs on the
  in-game model, NOT by making a third character; that morph work is
  the body-morph-unlock lane's, not this PR's. Chyna stays her OWN
  separate character (name TBD — Mars's call). This PR wires the
  Stephanie model as Melissa Kennedy.
"""
    new_mix = """- **Book character:** Melissa Kennedy. Faction: The Administration
  (Books 5 Pt 1 + Pt 2, 6 Pt 2). Melissa IS Stephanie McMahon with
  a Chyna-type build via 2K26 body morphing (Mars, 2026-11-21
  ~19:01) — NOT the old 0.5 blend of the two together; that morph
  work is the body-morph-unlock lane's, not this PR's. Chyna stays
  her OWN separate character (name TBD — Mars's call). This PR wires
  the Stephanie model as Melissa Kennedy.
"""
    assert canon.count(old_mix) == 1, 'MIX paragraph not unique'
    canon = canon.replace(old_mix, new_mix)
    old_half = "  list's true default for the Stephanie half is 1999–2001."
    new_half = "  list's true default for Stephanie is 1999–2001."
    assert canon.count(old_half) == 1, 'Stephanie-half line not unique'
    canon = canon.replace(old_half, new_half)
    open(OUT + 'WAVE3E_CANON.md', 'w', encoding='utf-8').write(canon)
    print('WAVE3E_CANON.md WROTE (MIX paragraph + Stephanie-half line)')

    # No AFFIRMATIVE dual/blend language may remain: the old phrases
    # must be gone; "dual archetype" / "0.5 blend" may appear only in
    # the new text's explicit negations ("NOT the old ...").
    for path in (OUT + 'merge_wave3e_models.py', OUT + 'WAVE3E_CANON.md'):
        t = open(path, encoding='utf-8').read()
        for bad in ('share ONE book character', 'MIX of Stephanie',
                    'Stephanie half', 'Chyna half',
                    'like Ricochet/Ospreay share The Aerialist',
                    'the dual lives in'):
            assert bad not in t, (path, bad)
        for neg, phrase in (
                ('NOT the old Chyna/Stephanie dual archetype',
                 'dual archetype'),
                ('NOT the old 0.5 blend', '0.5 blend')):
            assert t.count(phrase) == t.count(neg), (path, phrase)
    print('verified: no affirmative dual/blend language remains')


if __name__ == '__main__':
    main()
