#!/usr/bin/env python3
"""Adapt tools/models/merge_wave3c_models.py -> merge_wave3g_models.py.

Wave 3g (Lane 5): Ric Flair Starrcade '87 (Donny Jr.'s TRUE default) +
Titus O'Neil 2019 + suit (additional attires; branch default 2019, reverts
to the 2K24 port at merge time with wave 3a / PR #222).
"""
import re

SRC = '/home/hatch/workspace/joemashups-convert-wave3g/tools/merge_wave3c_models.py'
DST = '/home/hatch/workspace/bannon-wave3g/tools/models/merge_wave3g_models.py'

s = open(SRC).read()

NEW_DOC = '''"""Merge the WAVE-3g mods (Lane 5: Ric Flair Starrcade '87 / Titus O'Neil
2019 + suit) into src/data/model_sources.json (the file the engine's model
wiring reads). Run from the repo root after the GLBs land in
assets/models/2k26/:

  python3 tools/models/merge_wave3g_models.py [--check]

Then re-run tools/models/gen_model_wiring.py to regenerate the engine bricks.

Adapted from tools/models/merge_wave3c_models.py. Differences (all deliberate):
  * Reads wave3g-index.json + roster-meta-wave3g.json (separate files,
    so this merge never touches the official-2K26, JOEMASHUPS, wave-2 or
    wave-3a/3c payloads' inputs). The two wave-3g characters (Ric Flair,
    Titus O'Neil) are NEW roster entries on this branch — no existing
    entry to append to (waves 3a/3c are unmerged).
  * Default attire is EXPLICIT per character (roster-meta default_attire):
    Flair defaults to starrcade_87 — Mars confirmed 2026-11-21 ~08:14 that
    the Starrcade '87 young Flair IS Donny Jr.'s default main look, and the
    '95 Clash robe moves to an attire slot. This is the first wave default
    that is NOT a placeholder. Titus defaults to 2019 on this branch (the
    pack's default); at merge time with wave 3a (PR #222) the default
    reverts to the 2K24 port ('default') and 2019 + suit become additional
    attires — the task orders no default change for Titus.
  * NEVER demotes an existing default: if a later merge appends to these
    entries, the wave-3g models fill FREE attire slots only.
  * Carries canon identity: canon_name (both are book characters —
    Donny Jr., "Big Dawg" Titus), numerology + astrology (null for book
    characters — the manifest has 0,0,0), status canon. When appending to
    an existing entry, canon fields are filled ONLY where the existing
    entry has them null — never overwritten. Status only ever moves
    toward canon/numbered, never away.
  * Flair IS Donny Jr. alone (Donald Slump Jr., Mars 2026-11-21) — the Miz
    half split off to a new character in The Saint's group (wave 3c).
  * Canon names that are still PROPOSALS stay null in canon_name; the
    proposal lives in the bio + docs/WAVE3G_CANON.md, never as canon.
    (Wave 3g has no proposals — both names are confirmed book names.)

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
     "INDEX = os.path.join(ROOT, 'assets', 'models', '2k26', 'wave3g-index.json')"),
    ("META = os.path.join(ROOT, 'assets', 'models', '2k26', 'roster-meta-wave3c.json')",
     "META = os.path.join(ROOT, 'assets', 'models', '2k26', 'roster-meta-wave3g.json')"),
    ("""GAME_BY_SOURCE = {
    'notjulian-pwm-free': 'WWE 2K25 (NotJulian mod)',
    'pudabrown-pwm-free': 'WWE 2K26 (pudabrown mod)',
    'nicolassync-pwm-free': 'WWE 2K25 (NicolasSync mod)',
    'markrampage-pwm-free': 'WWE 2K23 (Mark/Rampage mod)',
}""",
     """GAME_BY_SOURCE = {
    'wherethefdidtheego-pwm-free': 'WWE 2K25 (WhereTheFdidTheEgo mod)',
    'biskii-pwm-free': 'WWE 2K25 (Biskii mod)',
}"""),
    ("""RIG_BY_SOURCE = {
    'notjulian-pwm-free': '2K25',
    'nicolassync-pwm-free': '2K25',
    'markrampage-pwm-free': '2K23',
}""",
     """RIG_BY_SOURCE = {
    'wherethefdidtheego-pwm-free': '2K25',
    'biskii-pwm-free': '2K25',
}"""),
    ("'target_height_source': 'measured from the wave-3c GLB itself (bind pose)',",
     "'target_height_source': 'measured from the wave-3g GLB itself (bind pose)',"),
    ("""    # Wave-3c models fill FREE attire slots only — the existing default
    # (official 2K26 model) is never demoted.""",
     """    # Wave-3g models fill FREE attire slots only — the existing default
    # (official 2K26 model) is never demoted."""),
    ("    print('WAVE-3c mods (AJ Styles / Ric Flair / The Miz / Karl Anderson): %d characters, %d model entries'",
     "    print('WAVE-3g mods (Ric Flair / Titus O\\'Neil): %d characters, %d model entries'"),
    ('    """Add a character or append wave-2 models to an existing one. Never\n    deletes, never demotes an existing default."""',
     '    """Add a character or append wave-3g models to an existing one. Never\n    deletes, never demotes an existing default."""'),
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
