#!/usr/bin/env python3
"""Generate CANONIZATION_LIST.md from the roster JSONs the lanes pulled.

Sources (all in the coordinator workdir):
  - lane-jp-sourcing/stage-wh/teardown/virtual-pro-wrestling-2/roster/hidden25.json
  - lane-jp-sourcing/stage-wh/teardown/virtual-pro-wrestling-2/roster/roster.json (VPW2, 130)
  - lane-koc2/stage-bannon/assets/moves/koc2-roster.json (363 distinct)
Re-run as the pull covers more games; append new sections, never renumber
existing entries (the naming workflow walks the list in pull order).

Rules: NO invented canon names (canon name stays blank until Mars approves);
no transliterated names invented from memory (English/real names for the
VPW2/KoC2 blocks come from Lane F's verified index, not from guessing).
"""
import json
import re

BASE = '/home/hatch/workspace/grok-declined-items'
H25 = f'{BASE}/lane-jp-sourcing/stage-wh/teardown/virtual-pro-wrestling-2/roster/hidden25.json'
VPW2 = f'{BASE}/lane-jp-sourcing/stage-wh/teardown/virtual-pro-wrestling-2/roster/roster.json'
KOC2 = f'{BASE}/lane-koc2/stage-bannon/assets/moves/koc2-roster.json'
OUT = f'{BASE}/CANONIZATION_LIST.md'


def norm_jp(s):
    """Normalize a Japanese name for matching: strip all whitespace."""
    return re.sub(r'\s+', '', s or '')


# Kanji variants of the same person's name between games (normalized forms).
# Extend as Lane F's English-name verification finds more; each maps the
# variant spelling to the canonical spelling already listed.
KNOWN_VARIANTS = {
    '小橋建太': '小橋健太',  # Kenta Kobashi: KoC2 uses 建, VPW2 uses 健
}


def canonical_jp(normed):
    return KNOWN_VARIANTS.get(normed, normed)


def decode_koc2_name(raw):
    """KoC2 roster names are raw Shift-JIS byte escapes like <0x837d...>."""
    m = re.fullmatch(r'<0x([0-9a-fA-F]+)>', (raw or '').strip())
    if not m:
        return raw or ''
    try:
        return bytes.fromhex(m.group(1)).decode('shift_jis', errors='replace')
    except Exception:
        return raw


def main():
    h25 = json.load(open(H25))['wrestlers']
    vpw2 = json.load(open(VPW2))['wrestlers']
    koc2 = json.load(open(KOC2))['wrestlers']

    # VPW2 slots of the 23 mapped hidden-25 members (Raven + Big Show unmapped).
    h25_slots = {w['vpw2_slot'] for w in h25 if w.get('vpw2_slot') is not None}
    # Japanese names already listed (Sections 1+2), for KoC2 dedupe.
    listed_jp = {}
    for w in h25:
        if w.get('vpw2_name'):
            listed_jp[norm_jp(w['vpw2_name'])] = w['real_name']
    for w in vpw2:
        listed_jp.setdefault(norm_jp(w.get('name', '')), w.get('name', ''))

    lines = []
    lines.append('# Canonization List')
    lines.append('')
    lines.append('The running list for the canon-naming program (Mars, 2026-11-19).')
    lines.append('Every wrestler pulled into the full pull gets canonized into Mars\u2019s')
    lines.append('universe as a game-only character (Numbered / On-Engine group) with a')
    lines.append('CUSTOM name (not their real name), a bio, numerology + astrology')
    lines.append('(the real counterpart\u2019s birth data drives the numbers).')
    lines.append('')
    lines.append('Workflow: go down the list together — Muse presents each wrestler (what')
    lines.append('models/movesets/parts we got, who they were) + a suggested canon name;')
    lines.append('Mars approves or renames. Repeat for hundreds/thousands.')
    lines.append('')
    lines.append('RULES: canon names are NEVER invented here — the field stays blank until')
    lines.append('Mars approves one. English/real names for the VPW2 and KoC2 blocks are')
    lines.append('filled from Lane F\u2019s verified index, never transliterated from memory.')
    lines.append('Entries are in PULL order; never renumber existing entries when new')
    lines.append('games are added — append new sections at the end.')
    lines.append('')
    lines.append('Models and parts mix freely across games (Tekken, AKI, 2K, etc.) for')
    lines.append('custom versions; a model can be an attire. The roster frontend lets the')
    lines.append('player pick a model and a moveset separately per wrestler.')
    lines.append('')

    # ---- Section 1: the hidden 25 ----
    lines.append('## Section 1 — The Hidden 25 (No Mercy movesets + VPW2 models)')
    lines.append('')
    lines.append('Pull order 1\u201325. No Mercy moveset fids 0x2a6\u20130x2be (western-heart main,')
    lines.append('`wrestler-movesets-params.json`). 23 of 25 mapped to VPW2 slots')
    lines.append('(stable-order method, proven on all 3 AJPW stables); Raven and Big Show')
    lines.append('are NOT in VPW2 — recorded unmapped, do not force a match.')
    lines.append('Lane F is verifying 2K / KoC2 / Fire Pro appearances for each.')
    lines.append('')
    n = 0
    for w in h25:
        n += 1
        real = w['real_name']
        fid = w.get('no_mercy_moveset_fid', '?')
        slot = w.get('vpw2_slot')
        jp = w.get('vpw2_name', '')
        h = w.get('height_cm', '?')
        kg = w.get('weight_kg', '?')
        lines.append(f'### {n}. {real}')
        lines.append(f'- **Original identity:** {real}. No Mercy moveset fid {fid}.')
        if slot is not None:
            lines.append(
                f'- **VPW2:** slot {slot} (id4 {w.get("vpw2_id4", "?")}), {jp}. '
                f'{h} cm / {kg} kg. Model: appearance {w.get("appearance_index", "?")} '
                f'(face/head/neck + ring-attire label-matched, verified on disk). '
                f'Moveset: VPW2 moveset data (see Lane F index). '
                f'Parts: costume slots {w.get("costume_slots", [])}.')
        else:
            lines.append('- **VPW2:** NOT in VPW2 (no model, no moveset there).')
        lines.append('- **No Mercy:** moveset + params only (fid ' + fid + '); no model/costume in No Mercy.')
        lines.append('- **KoC2 / 2K / Fire Pro / other games:** Lane F verifying.')
        lines.append('- **Canon name:** _(blank \u2014 Mars\u2019s call)_')
        lines.append('- **Bio:** _(blank \u2014 filled at canonization)_')
        lines.append('- **Numerology / astrology:** _(blank \u2014 needs birth data, filled at canonization)_')
        lines.append('- **Status:** ready for naming once Lane F finishes the multi-source check.')
        lines.append('')

    # ---- Section 2: rest of the VPW2 roster ----
    rest = [w for w in vpw2 if w.get('slot') not in h25_slots]
    lines.append('## Section 2 — VPW2 roster (remainder)')
    lines.append('')
    lines.append(f'{len(rest)} wrestlers: the VPW2 roster (130) minus the 23 hidden-25')
    lines.append('members already listed in Section 1. Names are as extracted (Japanese);')
    lines.append('English/real names come from Lane F\u2019s verified index.')
    lines.append('Each has a VPW2 model + moveset + parts (costumes) in the extraction')
    lines.append('(western-heart `muse/jp-sourcing`, `teardown/virtual-pro-wrestling-2/`).')
    lines.append('')
    for w in rest:
        n += 1
        lines.append(f'### {n}. {w.get("name", "?")} (VPW2 slot {w.get("slot")})')
        lines.append(f'- **Original identity:** English/real name to confirm (Lane F). VPW2 slot {w.get("slot")} (id4 {w.get("id4", "?")}). {w.get("height_cm", "?")} cm / {w.get("weight_kg", "?")} kg.')
        lines.append(f'- **What we got (VPW2):** model (appearance {w.get("appearance_index", "?")}) + moveset (file {w.get("moveset_file_index", "?")}) + params (file {w.get("params_file_index", "?")}) + parts (costumes — see costumes.json).')
        lines.append('- **Other games:** Lane F verifying (KoC2 / 2K / Fire Pro).')
        lines.append('- **Canon name:** _(blank \u2014 Mars\u2019s call)_')
        lines.append('- **Bio:** _(blank)_')
        lines.append('- **Numerology / astrology:** _(blank \u2014 needs birth data)_')
        lines.append('- **Status:** awaiting Lane F English-name confirmation.')
        lines.append('')

    # ---- Section 3: KoC2 roster (deduped against Sections 1+2) ----
    koc2_new = []
    koc2_dup = 0
    variant_merged = []
    for w in koc2:
        name = decode_koc2_name(w.get('name', ''))
        canon = canonical_jp(norm_jp(name))
        if canon in listed_jp:
            koc2_dup += 1
            if canon != norm_jp(name):
                variant_merged.append(f'{name} = {listed_jp[canon]}')
            continue
        koc2_new.append((name, w))
    lines.append('## Section 3 — King of Colosseum 2 roster (new faces only)')
    lines.append('')
    lines.append(f'{len(koc2_new)} wrestlers: the KoC2 roster (363 distinct) minus '
                 f'{koc2_dup} already listed in Sections 1\u20132 (same Japanese name).')
    if variant_merged:
        lines.append('Kanji-variant merges (same person, different spelling between games): '
                     + '; '.join(variant_merged) + '.')
    lines.append('A small number of entries may still be kanji-variant duplicates of the')
    lines.append('same person \u2014 Lane F\u2019s English-name verification pass merges them.')
    lines.append('Names decoded from the Shift-JIS string table; English/real names')
    lines.append('come from Lane F\u2019s verified index. KoC2 models are in the extraction')
    lines.append('(western-heart `muse/koc2` — binaries ~2.7 GB, home TBD); KoC2')
    lines.append('MOVESETS are a GAP (per-wrestler records in binary file 02010, layout')
    lines.append('still open RE — see the KoC2 TEARDOWN).')
    lines.append('')
    for name, w in koc2_new:
        n += 1
        versions = w.get('versions') or []
        vnote = f' Versions: {len(versions)}.' if versions else ''
        lines.append(f'### {n}. {name} (KoC2)')
        lines.append(f'- **Original identity:** English/real name to confirm (Lane F). KoC2 string-table entry.{vnote}')
        lines.append('- **What we got (KoC2):** model in the KoC2 extraction (binary, home TBD). Moveset: GAP (file 02010 record layout open). Parts: KoC2 CAW parts — to map.')
        lines.append('- **Other games:** Lane F verifying (VPW2 / 2K / Fire Pro).')
        lines.append('- **Canon name:** _(blank \u2014 Mars\u2019s call)_')
        lines.append('- **Bio:** _(blank)_')
        lines.append('- **Numerology / astrology:** _(blank \u2014 needs birth data)_')
        lines.append('- **Status:** awaiting Lane F English-name confirmation + KoC2 moveset RE.')
        lines.append('')

    lines.append('## Counts')
    lines.append('')
    lines.append(f'- Total entries: {n}')
    lines.append(f'- Section 1 (Hidden 25): 25')
    lines.append(f'- Section 2 (VPW2 remainder): {len(rest)}')
    lines.append(f'- Section 3 (KoC2 new faces): {len(koc2_new)} (KoC2 dupes vs Sections 1\u20132: {koc2_dup})')
    lines.append('- Named so far: 0 (naming starts when Mars walks the list).')
    lines.append('')
    lines.append('## How to extend')
    lines.append('')
    lines.append('When the pull covers a new game, append a section here (new numbers,')
    lines.append('never renumber), deduping against the names already listed, and record')
    lines.append('per wrestler: original identity, source games, models + movesets +')
    lines.append('parts with repo paths, and gaps with routes. Regenerate with')
    lines.append('`gen_canon_list.py` (extend the script for the new game\u2019s roster file).')
    lines.append('')

    open(OUT, 'w').write('\n'.join(lines))
    print(f'wrote {OUT}: {n} entries '
          f'(S1 25, S2 {len(rest)}, S3 {len(koc2_new)}, KoC2 dupes {koc2_dup})')


if __name__ == '__main__':
    main()
