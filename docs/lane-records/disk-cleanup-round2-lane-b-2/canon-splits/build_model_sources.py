#!/usr/bin/env python3
"""Algorithm canon split — build the corrected src/data/model_sources.json.

Canon + bio ONLY for the three keys (Mars, 2026-11-21 ~19:00):
- LOGAN_PAUL keeps canon "The Algorithm" (he IS The Algorithm); bio updated.
- AUSTIN_THEORY canon_name -> null; bio rewritten (own character, canon TBD).
- RICOCHET canon_name -> null; bio rewritten (own character, canon TBD;
  Ospreay IS The Aerialist now — his models move to the OSPREAY key on
  PR #259, handled by a separate lane).

No GLB, attire, or default touched for any of the three keys.

Serialization: the base file is json.dumps(indent=2, ensure_ascii=False),
no trailing newline — EXCEPT three Ronye lines carry literal \u2014 escapes
(the GTA lane wrote them escaped). A plain re-serialization would un-escape
those three lines, so they are re-escaped after the dump; the final diff
must touch ONLY the three characters' bio/canon lines.
"""
import json

W = '/home/hatch/workspace/bannon-canon-splits/algorithm/'

LOGAN_BIO = (
    "The Algorithm — Mars's book character (Book 6 line 535; Mainland). "
    "Logan Paul IS The Algorithm (Mars, 2026-11-21): Austin Theory is his "
    "own character now, not a second half of the Algorithm. Vision attire "
    "— JOEMASHUPS free mod. Numbers not computed (manifest has 0,0,0).")

THEORY_BIO = (
    "Austin Theory, as he appears in WWE 2K26 — JOEMASHUPS free mod "
    "(Vision attire). Split from The Algorithm 2026-11-21 per Mars's "
    "ruling: Logan Paul IS The Algorithm; Theory is his own character. "
    "Canon name TBD — Mars's call. Numbers not computed (manifest has "
    "0,0,0).")

RICOCHET_BIO = (
    "Ricochet, as he appears in WWE 2K25 — j_m_s's 'Ricochet PWG Era' "
    "(2010s PWG / Lucha Underground). Split from The Aerialist "
    "2026-11-21 per Mars's ruling: Will Ospreay IS The Aerialist; "
    "Ricochet is his own character. Canon name TBD — Mars's call. The "
    "four FKR 2K19 Ospreay models are wired here meanwhile and move to "
    "the OSPREAY key via a separate lane. Numbers not computed "
    "(manifest has 0,0,0).")


def main():
    raw = open(W + 'base/model_sources.json', encoding='utf-8').read()
    ms = json.loads(raw)
    chars = {c['key']: c for c in ms['characters']}
    assert len(ms['characters']) == 86, len(ms['characters'])

    # Preconditions: the fold must be exactly as verified.
    assert chars['LOGAN_PAUL']['canon_name'] == 'The Algorithm'
    assert chars['AUSTIN_THEORY']['canon_name'] == 'The Algorithm'
    assert chars['RICOCHET']['canon_name'] == 'The Aerialist'
    assert 'FLAGGED for Mars' in chars['AUSTIN_THEORY']['bio']
    assert 'FLAGGED for Mars' in chars['RICOCHET']['bio']

    # Snapshot the untouched fields for the post-check.
    snap = {}
    for key in ('LOGAN_PAUL', 'AUSTIN_THEORY', 'RICOCHET'):
        snap[key] = {k: v for k, v in chars[key].items()
                     if k not in ('bio', 'canon_name')}

    chars['LOGAN_PAUL']['bio'] = LOGAN_BIO
    # canon stays "The Algorithm"
    chars['AUSTIN_THEORY']['canon_name'] = None
    chars['AUSTIN_THEORY']['bio'] = THEORY_BIO
    chars['RICOCHET']['canon_name'] = None
    chars['RICOCHET']['bio'] = RICOCHET_BIO

    for key in ('LOGAN_PAUL', 'AUSTIN_THEORY', 'RICOCHET'):
        for k, v in snap[key].items():
            assert chars[key][k] == v, (key, k)

    # No duplicate canon_name may remain.
    from collections import Counter
    c = Counter(x.get('canon_name') for x in ms['characters']
                if x.get('canon_name'))
    assert not [k for k, v in c.items() if v > 1], c

    out = json.dumps(ms, indent=2, ensure_ascii=False)
    # Re-escape the four Ronye lines the base file carries escaped.
    out = out.replace('Default — Champion hoodie', 'Default \\u2014 Champion hoodie')
    out = out.replace('Ronye — The Visionary', 'Ronye \\u2014 The Visionary')
    out = out.replace("add-on ped — peach", "add-on ped \\u2014 peach")
    assert out.count('\\u2014') == 4, out.count('\\u2014')

    open(W + 'model_sources.corrected.json', 'w', encoding='utf-8').write(out)
    print('WROTE model_sources.corrected.json: %d chars, %d bytes'
          % (len(ms['characters']), len(out.encode('utf-8'))))

    # Diff must touch ONLY the three characters' bio/canon lines.
    import difflib
    diff = [l for l in difflib.unified_diff(
        raw.splitlines(), out.splitlines(), lineterm='') if l[:1] in '+-'
        and not l.startswith(('+++', '---'))]
    print('changed lines:', len(diff))
    for line in diff:
        print(' ', line[:160])
    assert len(diff) == 10, len(diff)  # 5 old + 5 new
    assert all(any(k in l for k in ('"bio"', '"canon_name"'))
               for l in diff)


if __name__ == '__main__':
    main()
