#!/usr/bin/env python3
"""Canon splits — commit C (#262, muse/wave3e-huntb): Stephanie bio only.

Mars's ruling 2026-11-21 ~19:01: Melissa Kennedy IS Stephanie McMahon
with a Chyna-type build via 2K26 body morphing (PR #268) — not the old
dual archetype; Chyna is her own character now (canon name TBD).

SCOPE (per task): the STEPHANIE_MCMAHON bio ONLY — in
src/data/model_sources.json, in assets/models/2k26/roster-meta-wave3e.json
(which carries the same bio + a dual sentence in its _doc), and in the
two HTMLs (already in the PR diff — the bio occurs exactly once per
file, inside the BANNON_MODEL_SOURCES brick literal, so a targeted
string replacement is exact). Canon stays "Melissa Kennedy".
Models/default UNCHANGED. NO converter files touched. The merge
script's docstring + WAVE3E_CANON.md still carry the old dual/blend
language — out of scope here, flagged in the lane report.

Serializations (verified byte-stable first):
  model_sources.json: indent=2, ensure_ascii=False, trailing newline.
  roster-meta-wave3e.json: compact separators, no trailing newline.
"""
import json
import re

W = '/home/hatch/workspace/bannon-canon-splits/aerialist-melissa/hunt3e/'

NEW_BIO = (
    "Melissa Kennedy \u2014 Mars's book character ('The Heiress', The "
    "Administration; Books 5 Pt 1 + Pt 2, 6 Pt 2). Melissa IS Stephanie "
    "McMahon with a Chyna-type build via 2K26 body morphing (Mars, "
    "2026-11-21 ~19:01; PR #268) \u2014 not the old dual archetype, and "
    "Chyna is her own character now (canon name TBD \u2014 Mars's call). "
    "legitboss11221's 2K25 'Stephanie McMahon RAW March 25, 2002' is the "
    "default (oldest Stephanie in hand; the hunt list's true default for "
    "Stephanie is 1999\u20132001) + AlcLegacy's 2K24 'Stephanie McMahon "
    "2018' (WM16, later attire). Numbers not computed (manifest has 0,0,0).")

OLD_DOC_SENTENCE = (
    "Stephanie McMahon + Chyna share ONE book character (Melissa Kennedy, "
    "dual archetype) but keep separate roster entries when Chyna lands, "
    "like Ricochet/Ospreay share The Aerialist \u2014 the dual lives in "
    "canon_name + the bios, not in a merged entry.")
NEW_DOC_SENTENCE = (
    "Melissa Kennedy IS Stephanie McMahon with a Chyna-type build via "
    "2K26 body morphing (Mars, 2026-11-21 ~19:01; PR #268) \u2014 Chyna is "
    "her own character now (canon name TBD \u2014 Mars's call), and "
    "Ospreay IS The Aerialist (Mars ~19:00) with Ricochet his own "
    "character too.")


def main():
    # --- model_sources.json
    raw = open(W + 'model_sources.json', encoding='utf-8').read()
    data = json.loads(raw)
    assert json.dumps(data, indent=2, ensure_ascii=False) + '\n' == raw, \
        '3e model_sources serialization NOT byte-stable — aborting'
    assert len(data['characters']) == 39
    steph = next(c for c in data['characters']
                 if c['key'] == 'STEPHANIE_MCMAHON')
    old_bio = steph['bio']
    assert 'shares the character with the Chyna half' in old_bio
    assert 'no Chyna model yet' in old_bio
    assert steph['canon_name'] == 'Melissa Kennedy'
    before = json.dumps(steph, indent=2, ensure_ascii=False)
    steph['bio'] = NEW_BIO
    after = json.dumps(steph, indent=2, ensure_ascii=False)
    # Only the bio line may differ within the block.
    assert [l for l in before.split('\n') if l not in after.split('\n')] == \
        ['  "bio": %s,' % json.dumps(old_bio, ensure_ascii=False)], \
        'non-bio drift in STEPHANIE_MCMAHON block'
    out = json.dumps(data, indent=2, ensure_ascii=False) + '\n'
    open(W + 'model_sources.corrected.json', 'w', encoding='utf-8').write(out)
    print('WROTE model_sources.corrected.json (Stephanie bio only)')

    # --- roster-meta-wave3e.json (compact, no trailing newline)
    rawm = open(W + 'roster-meta-wave3e.json', encoding='utf-8').read()
    meta = json.loads(rawm)
    assert json.dumps(meta, separators=(',', ':'), ensure_ascii=False) == rawm, \
        '3e roster-meta serialization NOT byte-stable — aborting'
    assert meta['stephanie_mcmahon']['bio'] == old_bio
    assert OLD_DOC_SENTENCE in meta['_doc']
    meta['stephanie_mcmahon']['bio'] = NEW_BIO
    meta['_doc'] = meta['_doc'].replace(OLD_DOC_SENTENCE, NEW_DOC_SENTENCE)
    assert meta['stephanie_mcmahon']['canon_name'] == 'Melissa Kennedy'
    outm = json.dumps(meta, separators=(',', ':'), ensure_ascii=False)
    open(W + 'roster-meta-wave3e.corrected.json', 'w',
         encoding='utf-8').write(outm)
    print('WROTE roster-meta-wave3e.corrected.json (bio + _doc sentence)')

    # --- HTMLs: targeted replacement of the bio inside the brick literal.
    # The bio has no '"' or '\\' and no '</script', so its JSON-literal
    # form is the raw bio. Verify exactly one occurrence per file, and
    # audit the parsed brick afterwards.
    for f in ('BANNON_v150.html', 'BANNON_v150.src.html'):
        text = open(W + f, encoding='utf-8').read()
        assert text.count(old_bio) == 1, '%s: bio occurs %d times' % (
            f, text.count(old_bio))
        assert text.count(NEW_BIO) == 0
        new = text.replace(old_bio, NEW_BIO, 1)
        assert new.count(old_bio) == 0 and new.count(NEW_BIO) == 1
        # Audit: parse the brick JSON from old + new; only the Stephanie
        # bio may differ.
        def brick(t):
            m = re.search(r'window\.BANNON_MODEL_SOURCES = (\{.*?\});\n',
                          t, re.S)
            assert m, 'brick not found in %s' % f
            return json.loads(m.group(1))
        o_b, n_b = brick(text), brick(new)
        o_by = {c['key']: c for c in o_b['characters']}
        n_by = {c['key']: c for c in n_b['characters']}
        assert set(o_by) == set(n_by)
        for k in o_by:
            if k == 'STEPHANIE_MCMAHON':
                assert o_by[k]['bio'] == old_bio
                assert n_by[k]['bio'] == NEW_BIO
                for fld in o_by[k]:
                    if fld != 'bio':
                        assert o_by[k][fld] == n_by[k][fld], fld
            else:
                assert o_by[k] == n_by[k], 'brick drift on %s' % k
        # Line diff: exactly one line changes (the giant brick line).
        import difflib
        sm = difflib.SequenceMatcher(a=text.split('\n'), b=new.split('\n'),
                                     autojunk=False)
        ops = [op for op in sm.get_opcodes() if op[0] != 'equal']
        assert len(ops) == 1 and ops[0][0] == 'replace', ops
        dest = W + f.replace('.html', '.corrected.html')
        open(dest, 'w', encoding='utf-8').write(new)
        print('WROTE %s (1 line: the brick literal)' % dest)


if __name__ == '__main__':
    main()
