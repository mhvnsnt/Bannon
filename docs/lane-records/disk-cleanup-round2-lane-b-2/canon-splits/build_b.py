#!/usr/bin/env python3
"""Canon splits — commit B (#275, muse/wave3b-characters): docs + registry.

Mars's rulings 2026-11-21 ~19:00-19:01:
  * Ospreay IS The Aerialist; Ricochet is his own character (canon TBD).
    Registry: the_aerialist (Ricochet's 2K26 moveset, charId 822) ->
    ricochet; NEW the_aerialist for Ospreay with the moveset OWED
    (0 moves — nothing invented).
  * Chyna is her own character; Melissa is Stephanie with a Chyna-type
    build via 2K26 body morphing (PR #268), NOT the old 0.5 blend.
    Registry chyna note + chyna.md updated to match.

Writes (into chars/):
  moveset_sources.corrected.json, build_moveset_sources.corrected.py,
  the-aerialist.md.new, ricochet.md, chyna.md.new,
  WAVE3B_CHARACTERS.md.new

Registry serialization: json.dumps(indent=1) + trailing newline (the
script's own serialization — verified byte-stable first). Build-script
entries are rendered with the 3b lane's own recipe (pprint.pformat,
width=100, single-key dict, outer braces stripped) — verified to
reproduce the ORIGINAL entries byte-exactly before any edit.
"""
import ast
import json
import pprint
import subprocess
import sys

W = '/home/hatch/workspace/bannon-canon-splits/aerialist-melissa/chars/'

RICOCHET_NOTE = (
    "Ricochet's WWE 2K26 moveset (charId 822, proven by the moveset "
    "fingerprint: 630 Senton + Vertigo + Puma Comeback + One & Only "
    "Feint + Gun Stun). Ricochet is his OWN character (Mars, 2026-11-21 "
    "~19:00) \u2014 split from The Aerialist; Will Ospreay IS The Aerialist "
    "now (see the_aerialist, moveset owed). Canon name TBD \u2014 Mars's call.")

AERIALIST_NOTE = (
    "Will Ospreay IS The Aerialist (Mars, 2026-11-21 ~19:00 \u2014 split "
    "from Ricochet, who has his own entry under ricochet). Ospreay has NO "
    "moveset in any held game: he is AEW, not WWE \u2014 not in 2K26 "
    "(confirmed by the stock audit), in none of the AKI N64 games (too "
    "young for them). His moveset needs an AEW-game pull or a later 2K "
    "pull if he ever appears in one. 0 moves recorded \u2014 nothing invented.")

AERIALIST_COVERAGE_NOTE = (
    "No moveset data held \u2014 the 358-slot set is owed, not empty by design.")

CHYNA_NOTE = (
    "Chyna's own moveset. Chyna is her OWN character (Mars, 2026-11-21); "
    "she is not a Melissa Kennedy attire. Melissa is Stephanie McMahon "
    "with a Chyna-type build via 2K26 body morphing (Mars, 2026-11-21 "
    "~19:01) \u2014 a separate character, not the old 0.5 blend.")


def render_entry(key, value):
    """The 3b lane's recipe (see Titan lane's build_registry.py)."""
    body = pprint.pformat({key: value}, width=100, sort_dicts=False)
    blines = body.splitlines()
    assert blines[0].startswith('{') and blines[-1].endswith('}')
    blines[0] = ' ' + blines[0][1:]
    blines[-1] = blines[-1][:-1] + ','
    return '\n'.join(blines)


def extract_wave3b(script_text):
    """WAVE3B dict from the script source, without executing the module."""
    tree = ast.parse(script_text)
    for node in tree.body:
        if isinstance(node, ast.Assign) and any(
                isinstance(t, ast.Name) and t.id == 'WAVE3B'
                for t in node.targets):
            return ast.literal_eval(node.value)
    raise SystemExit('WAVE3B assignment not found')


def total_moves(reg):
    return sum(len(ms.get('moves', []))
               for w in reg['wrestlers'].values()
               for ms in w['movesets'].values())


def main():
    raw = open(W + 'moveset_sources.json', encoding='utf-8').read()
    reg = json.loads(raw)
    assert json.dumps(reg, indent=1) + '\n' == raw, \
        'registry serialization NOT byte-stable — aborting'
    assert total_moves(reg) == 1244, total_moves(reg)
    assert len(reg['wrestlers']) == 15
    wrestlers = reg['wrestlers']
    assert list(wrestlers) == ['stone_core', 'perk_spangled', 'o_godd_damme',
                               'wildebeest', 'pantera', 'yukihyo', 'chyna',
                               'the_matador', 'sombra_negra', 'abyss',
                               'great_khali', 'kiko_tanaka', 'the_aerialist',
                               'mokk_gnarly', 'sam_kennedy']

    old_aer = wrestlers['the_aerialist']
    assert old_aer['name'] == 'The Aerialist'
    ms = old_aer['movesets']['2k26']
    assert len(ms['moves']) == 28
    assert 'charId 822 (Ricochet)' in ms['source_ref']
    assert ms['coverage']['slots_assigned'] == 221
    old_chyna_note = wrestlers['chyna']['movesets']['2k26']['note']
    assert 'Stephanie + Chyna body-morph blend' in old_chyna_note

    # --- Build the new registry entries.
    ricochet = {'name': 'Ricochet',
                'movesets': {'2k26': dict(ms, note=RICOCHET_NOTE)}}
    aerialist = {'name': 'The Aerialist',
                 'movesets': {'owed': {
                     'source_game': 'None \u2014 no moveset in any held game',
                     'source_ref': 'No source data held.',
                     'note': AERIALIST_NOTE,
                     'coverage': {'slots_total': 358,
                                  'slots_assigned': 0,
                                  'moves_in_registry': 0,
                                  'note': AERIALIST_COVERAGE_NOTE},
                     'moves': []}}}
    new_w = {}
    for key, val in wrestlers.items():
        if key == 'the_aerialist':
            new_w['ricochet'] = ricochet
            new_w['the_aerialist'] = aerialist
        else:
            new_w[key] = val
    new_w['chyna'] = dict(wrestlers['chyna'])
    new_w['chyna']['movesets'] = dict(wrestlers['chyna']['movesets'])
    new_w['chyna']['movesets']['2k26'] = dict(
        wrestlers['chyna']['movesets']['2k26'], note=CHYNA_NOTE)
    reg['wrestlers'] = new_w
    assert len(new_w) == 16, len(new_w)
    assert list(new_w).index('ricochet') == 12
    assert list(new_w).index('the_aerialist') == 13
    assert total_moves(reg) == 1244, total_moves(reg)
    # Everything except the three touched wrestlers is byte-identical.
    for key in wrestlers:
        if key in ('the_aerialist', 'chyna'):
            continue
        assert json.dumps(new_w[key], indent=1) == \
            json.dumps(wrestlers[key], indent=1), key
    out = json.dumps(reg, indent=1) + '\n'
    open(W + 'moveset_sources.corrected.json', 'w', encoding='utf-8').write(out)
    print('WROTE moveset_sources.corrected.json: 16 wrestlers, 1,244 moves')

    # --- Build script: verify the render recipe on the ORIGINAL entries,
    # then replace the_aerialist with ricochet + the_aerialist and the
    # chyna entry with its new note.
    script = open(W + 'build_moveset_sources.py', encoding='utf-8').read()
    lines = script.splitlines()
    aer_start = next(i for i, l in enumerate(lines)
                     if l.startswith(" 'the_aerialist':"))
    aer_end = next(i for i, l in enumerate(lines)
                   if i > aer_start and l.startswith(" 'mokk_gnarly':"))
    assert aer_start == 1800 and aer_end == 2158, (aer_start, aer_end)
    original_aer_text = '\n'.join(lines[aer_start:aer_end])
    rendered_orig = render_entry('the_aerialist', old_aer)
    assert rendered_orig == original_aer_text, \
        'render recipe does NOT reproduce the original the_aerialist entry'
    print('render recipe reproduces the original the_aerialist entry '
          'byte-exactly (%d lines)' % (aer_end - aer_start))

    chy_start = next(i for i, l in enumerate(lines)
                     if l.startswith("WAVE3B = {'chyna':"))
    chy_end = next(i for i, l in enumerate(lines)
                   if i > chy_start and l.startswith(" 'the_matador':"))
    original_chy_text = '\n'.join(lines[chy_start:chy_end])
    # The first line carries the "WAVE3B = {" prefix; the rest is the
    # plain render. Compare accordingly.
    rendered_chy = render_entry('chyna', wrestlers['chyna'])
    expected_chy = "WAVE3B = {" + rendered_chy[1:]
    assert expected_chy == original_chy_text, \
        'render recipe does NOT reproduce the original chyna entry'
    print('render recipe reproduces the original chyna entry byte-exactly '
          '(%d lines)' % (chy_end - chy_start))

    new_aer_text = (render_entry('ricochet', ricochet) + '\n'
                    + render_entry('the_aerialist', aerialist))
    new_chy_text = "WAVE3B = {" + render_entry(
        'chyna', new_w['chyna'])[1:]
    # Replace chyna first (earlier in the file), then the_aerialist —
    # recompute the_aerialist's span after the chyna replacement.
    new_lines = lines[:chy_start] + new_chy_text.split('\n') + lines[chy_end:]
    aer_start2 = next(i for i, l in enumerate(new_lines)
                      if l.startswith(" 'the_aerialist':"))
    aer_end2 = next(i for i, l in enumerate(new_lines)
                    if i > aer_start2 and l.startswith(" 'mokk_gnarly':"))
    new_lines = (new_lines[:aer_start2] + new_aer_text.split('\n')
                 + new_lines[aer_end2:])
    new_script = '\n'.join(new_lines) + '\n'

    old_header = """# The eight wave-3b wrestlers' registry entries, exactly as merged into
# assets/moves/moveset_sources.json on 2026-11-21 (docs/characters/wave3b/).
# Unlike FOUR, these entries already hold their final registry shape (name +
# movesets with source_game/source_ref/coverage/moves) — build_registry
# copies them in verbatim. All 217 moves are data-only (clip: null +
# clip_status): 2K26/AKI clips don't exist as Bannon clips yet. The Animal
# has no moveset anywhere (no source data) and is NOT here.
"""
    new_header = """# The ten wave-3b wrestlers' registry entries, exactly as merged into
# assets/moves/moveset_sources.json on 2026-11-21 (docs/characters/wave3b/).
# Unlike FOUR, these entries already hold their final registry shape (name +
# movesets with source_game/source_ref/coverage/moves) — build_registry
# copies them in verbatim. All 217 moves are data-only (clip: null +
# clip_status): 2K26/AKI clips don't exist as Bannon clips yet. The Animal
# has no moveset anywhere (no source data) and is NOT here.
# Splits (Mars, 2026-11-21): the_titan was replaced by abyss + great_khali
# (~17:25, Titan split); the_aerialist was split into ricochet (Ricochet's
# own 2K26 moveset, charId 822) + the_aerialist (Ospreay IS The Aerialist,
# moveset owed — 0 moves, nothing invented) (~19:00, Aerialist split).
"""
    assert new_script.count(old_header) == 1
    new_script = new_script.replace(old_header, new_header)
    open(W + 'build_moveset_sources.corrected.py', 'w',
         encoding='utf-8').write(new_script)
    r = subprocess.run([sys.executable, '-m', 'py_compile',
                        W + 'build_moveset_sources.corrected.py'],
                       capture_output=True, text=True)
    assert r.returncode == 0, r.stderr
    print('WROTE build_moveset_sources.corrected.py')

    # --- Round-trip: the corrected WAVE3B table must reproduce the
    # corrected registry's wave-3b wrestlers exactly.
    table = extract_wave3b(new_script)
    assert len(table) == 10, len(table)
    assert list(table) == ['chyna', 'the_matador', 'sombra_negra', 'abyss',
                           'great_khali', 'kiko_tanaka', 'ricochet',
                           'the_aerialist', 'mokk_gnarly', 'sam_kennedy']
    for key, val in table.items():
        assert val == reg['wrestlers'][key], 'round-trip mismatch: %s' % key
    print('ROUND-TRIP VERIFIED: corrected WAVE3B table reproduces the '
          'corrected registry exactly (10 entries)')


if __name__ == '__main__':
    main()
