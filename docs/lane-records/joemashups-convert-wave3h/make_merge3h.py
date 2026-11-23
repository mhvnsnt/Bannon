#!/usr/bin/env python3
"""Adapt tools/models/merge_wave3c_models.py -> merge_wave3h_models.py.

Wave 3h (Lane 6, Matt Bloom): Locomotive (A-Train / Albert / Tensai) —
7 attires: Albert 1999 (TRUE default) + Albert 2000 T&A + Tensai '12 +
Albert Kanetaru (.mdl, canonical converter) + Giant Bernard + Prince
Albert 2k18 + Prince Albert TNA (.pac, JBOY pipeline).
"""
import re

SRC = '/home/hatch/workspace/joemashups-convert-wave3h/tools/merge_wave3c_models.py'
DST = '/home/hatch/workspace/bannon-wave3h/tools/models/merge_wave3h_models.py'

s = open(SRC).read()

NEW_DOC = '''"""Merge the WAVE-3h mods (Lane 6, Matt Bloom: Locomotive) into
src/data/model_sources.json (the file the engine's model wiring reads).
Run from the repo root after the GLBs land in assets/models/2k26/:

  python3 tools/models/merge_wave3h_models.py [--check]

Then re-run tools/models/gen_model_wiring.py to regenerate the engine bricks.

Adapted from tools/models/merge_wave3c_models.py. Differences (all deliberate):
  * Reads wave3h-index.json + roster-meta-wave3h.json (separate files,
    so this merge never touches the official-2K26, JOEMASHUPS, wave-2 or
    wave-3a/3c/3g payloads' inputs). Locomotive is a NEW roster entry on
    this branch — no existing entry to append to.
  * Default attire is EXPLICIT per character (roster-meta default_attire):
    Locomotive defaults to albert_1999 — the hunt list's TRUE default
    (1999-2001 Albert, HUNT_LIST.md #23, oldest-is-default). This is a
    true default, not a placeholder. A-Train (2002-2004) has NO mod
    anywhere; the Albert 2000 T&A attire is the closest coverage.
  * NEVER demotes an existing default: if a later merge appends to this
    entry, the wave-3h models fill FREE attire slots only.
  * Carries canon identity: canon_name (Locomotive is a book character —
    The Shooters, Book 5 Pt 2; Manifest: 'A-Train Archetype'), numerology
    + astrology (null for book characters — the manifest has 0,0,0),
    status canon. When appending to an existing entry, canon fields are
    filled ONLY where the existing entry has them null — never
    overwritten. Status only ever moves toward canon/numbered, never away.
  * Slot 609 collision: both Albert .mdl mods use slot 609 (Braun
    Strowman stock slot). The two mods are separate attires in the index
    and are never wired to one slot; the collision is a source-mod fact,
    not a wiring fact.
  * derive_meta passes attire_order through (wave 3c bug fix: the 3c
    script reads meta.get('attire_order') in build_character but
    derive_meta never put it in the dict, so the tail was always
    alphabetical. With 7 attires and 4 slots, Locomotive needs the
    explicit order: 1999, 2000, Tensai '12, Bernard in the slots).
  * Canon names that are still PROPOSALS stay null in canon_name; the
    proposal lives in the bio + docs/WAVE3H_CANON.md, never as canon.
    (Wave 3h has no proposals — Locomotive is a confirmed book name.)

MODEL-QUALITY HIERARCHY (Mars's standing rule): newest first for new-canon
characters, oldest first for book characters. Never replace: this script only
ADDS model_sources entries and only moves a previous default into
legacy_default (never deletes). Idempotent: re-running changes nothing.
"""'''

# Replace the whole module docstring (the first """...""" block — the file
# starts with a shebang line, so no ^ anchor).
s = re.sub(r'""".*?"""', NEW_DOC, s, count=1, flags=re.S)

replacements = [
    ("INDEX = os.path.join(ROOT, 'assets', 'models', '2k26', 'wave3c-index.json')",
     "INDEX = os.path.join(ROOT, 'assets', 'models', '2k26', 'wave3h-index.json')"),
    ("META = os.path.join(ROOT, 'assets', 'models', '2k26', 'roster-meta-wave3c.json')",
     "META = os.path.join(ROOT, 'assets', 'models', '2k26', 'roster-meta-wave3h.json')"),
    ("""GAME_BY_SOURCE = {
    'notjulian-pwm-free': 'WWE 2K25 (NotJulian mod)',
    'pudabrown-pwm-free': 'WWE 2K26 (pudabrown mod)',
    'nicolassync-pwm-free': 'WWE 2K25 (NicolasSync mod)',
    'markrampage-pwm-free': 'WWE 2K23 (Mark/Rampage mod)',
}""",
     """GAME_BY_SOURCE = {
    'pudabrown-pwm-free': 'WWE 2K23 (pudabrown mod)',
    'breezus-pwm-free': 'WWE 2K24 (Breezus mod)',
    'kanetaru-pwm-free': 'WWE 2K23 (Kanetaru mod)',
    'grix-pwm-free': 'WWE 2K19 (Grix mod)',
    'rahmanrefat16-pwm-free': 'WWE 2K19 (rahmanrefat16 mod)',
}"""),
    ("""RIG_BY_SOURCE = {
    'notjulian-pwm-free': '2K25',
    'nicolassync-pwm-free': '2K25',
    'markrampage-pwm-free': '2K23',
}""",
     """RIG_BY_SOURCE = {
    'pudabrown-pwm-free': '2K23',
    'breezus-pwm-free': '2K24',
    'kanetaru-pwm-free': '2K23',
    'grix-pwm-free': '2K19',
    'rahmanrefat16-pwm-free': '2K19',
}"""),
    # derive_meta: pass attire_order through (see docstring).
    ("""        'status': ov.get('status') or 'candidate',
        'default_attire': ov.get('default_attire'),
    }""",
     """        'status': ov.get('status') or 'candidate',
        'default_attire': ov.get('default_attire'),
        'attire_order': ov.get('attire_order'),
    }"""),
    ("'target_height_source': 'measured from the wave-3c GLB itself (bind pose)',",
     "'target_height_source': 'measured from the wave-3h GLB itself (bind pose)',"),
    ("""    # Wave-3c models fill FREE attire slots only — the existing default
    # (official 2K26 model) is never demoted.""",
     """    # Wave-3h models fill FREE attire slots only — the existing default
    # (official 2K26 model) is never demoted."""),
    ("    print('WAVE-3c mods (AJ Styles / Ric Flair / The Miz / Karl Anderson): %d characters, %d model entries'",
     "    print('WAVE-3h mods (Locomotive — Matt Bloom: Albert / Tensai / Giant Bernard / Prince Albert): %d characters, %d model entries'"),
    ('    """Add a character or append wave-2 models to an existing one. Never\n    deletes, never demotes an existing default."""',
     '    """Add a character or append wave-3h models to an existing one. Never\n    deletes, never demotes an existing default."""'),
]
for old, new in replacements:
    assert old in s, 'NOT FOUND: %r' % old[:70]
    s = s.replace(old, new)

# No leftover wave-3c references.
# The only 'wave3c' allowed to survive is the "Adapted from" provenance line.
assert s.count('wave3c') == 1 and 'Adapted from tools/models/merge_wave3c_models.py' in s, \
    'unexpected wave3c reference: %r' % [l for l in s.splitlines() if 'wave3c' in l]
assert 'wave-3c' not in s, 'leftover wave-3c reference'

open(DST, 'w').write(s)
print('wrote', DST)
