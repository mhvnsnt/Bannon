#!/usr/bin/env python3
"""Convert Bannon's web moveset library + 2K moveset system (+ AKI-family move
tables, + CAW catalogs) into Unreal DataTable JSON files.

What it reads (all plain-language sources, no game binaries):
  * assets/moves/bannon_move_library.json — the 175-move catalogue (lives on
    branch wwe2k-wireup today; the coordinator merges it to main).
  * src/data/moveset2k.ts — the 2K slot list (109 slots), the 19 paybacks,
    the 30-combo system and the default moveset (same branch).
  * An AKI-family moves-enriched.json — the No Mercy lane's move-table format
    (moves.json + move-damage.json joined). VPW2 arrives in this same shape
    from Lane D; King of Colosseum 2 tables use the same columns.
  * The No Mercy move-to-animation map (MOVE-ANIM-MAP.md) — the 58-row
    hand-verified table joining the four's signature moves to real AKI
    animation clips (AnimID, clip file, frames, P1/P2, confidence).
  * assets/creation/wmxix-caw-catalog.tsv — the WrestleMania XIX CAW catalog.
  * A western-heart teardown/wwe2k19/extracted tree — the 2K19 CAW inventory.

What it writes (Unreal DataTable JSON: {"RowName": {row fields...}}, imported
in the editor with the DataTable "Import JSON" action, or loaded at runtime by
UBannonMovesetDataLibrary):
  * DT_BannonMoves_2K.json          — the 175-move 2K library
  * DT_BannonMovesetSlots_2K.json   — the 109 moveset slots + their filters
  * DT_BannonPaybacks_2K.json       — the 19 paybacks
  * DefaultMoveset_2K.json          — the default filled moveset (plain JSON)
  * DT_BannonMoves_AKI.json         — AKI-family moves, same row shape
  * DT_BannonMoveAnimMap_AKI.json   — move -> AKI clip links (AnimID map)
  * DT_BannonCreationParts_XIX.json — XIX CAW part meshes (catalog rows)
  * DT_BannonCreationParts_2K19.json — 2K19 CAW inventory (catalog rows)

The 2K conversion replicates src/data/moveLibrary.ts EXACTLY (same section
order, same slug rule, same first-wins dedupe, same position/class/gating
rules) so the UE table and the web library can never drift apart silently:
if the counts below change, the web library changed and this script must be
re-run. Expected counts are asserted at the end of the run.

AKI mapping rules (documented, Lane D can recalibrate):
  * Identity is master_move_id (the AKI move id), not the name — the same
    move appears in several menu files. First menu wins; every menu label
    the move appears under is kept in AkiMenuLabel.
  * Power is NOT the raw AKI damage number (different scale). It comes from
    AKI's own Weak / Strong / Special menu taxonomy: Weak 35, Strong 62,
    Special 82, anything else 50, then +/- the raw damage as a small
    adjustment (clamped to 5..95). The raw numbers stay in the AKI fields.
  * Position / class / engine kind come from the menu label's keywords
    (Front/Back/Turnbuckle/Apron/Running/Ground/Top Rope...). Labels that
    match no keyword fall back to Standing / Grapples Front and are listed
    in the run report so a human can fix the mapping.
  * Moves named "None" with no animation and no master id are skipped —
    they are empty menu slots, not moves.

AKI animation numbering (the rules the No Mercy lane proved, 2026-11-19):
  * AnimID = clip file ID - 0x3322. The bank runs 0x2DD9-0x4473 (5,787
    clips, fresh extraction, western-heart main 11ebc898): system anims
    0x2DD9-0x3321, move anims 0x3322-0x445A, plus 25 clips past 0x445A.
  * A move usually has a P1 clip (attacker) and a P2 clip (victim) at
    ADJACENT AnimIDs. Submissions/pins add phase clips (Repeat/Release/
    Win/Break Up). Some families have NO dedicated P2 (running attacks,
    Irish-whip grapples) — the nearest (Reversal N) clip is the victim
    side, and the map marks those MEDIUM.
  * File IDs in this script's output are 1-BASED and GAME-EXACT. The old
    repo data was shifted two different ways and must never be used for
    motion: old .npy clips were repo fid = game fid + 0x19, and old
    OBJ/PNG models/textures were 0-based (label N holds game file N+1).
    Only the fresh extraction (western-heart main 11ebc898) is valid.
  * Frame counts in the map come from the W3c correction (validated 11/11
    against the Rock clips); the re-extracted bank confirms them.
  * The 2K-library join below is HAND-VERIFIED, name by name — a 2K move
    only gets an AnimId when the No Mercy clip is the same move (HIGH
    confidence), or the same move family with a note (MEDIUM). No fuzzy
    matching: a wrong clip is worse than no clip.

Usage (from the Bannon repo root):
  python3 unreal/Tools/convert_moveset_to_ue.py --all --out unreal/Content/Bannon/Data
  python3 unreal/Tools/convert_moveset_to_ue.py --aki <moves-enriched.json> --aki-source VPW2 --out <dir>

Run with --check to validate an existing output directory without writing.
"""
import argparse
import json
import re
import sys
from collections import Counter
from pathlib import Path

# ---------------------------------------------------------------------------
# Shared helpers
# ---------------------------------------------------------------------------

def slugify(name):
    """Turn a move name into its stable id: "Deadlift German" -> "deadlift_german".
    Same rule as moveLibrary.ts slugifyMoveName."""
    slug = re.sub(r'[^a-z0-9]+', '_', name.lower()).strip('_')
    return slug

def ue_table(rows, key_field):
    """A list of row dicts -> UE DataTable JSON object keyed by row name."""
    table = {}
    for row in rows:
        key = row[key_field]
        if key in table:
            raise ValueError(f"duplicate DataTable row name: {key}")
        table[key] = row
    return table

def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(obj, f, indent=1, ensure_ascii=False)
        f.write('\n')

# ---------------------------------------------------------------------------
# 2K library — replicates src/data/moveLibrary.ts
# ---------------------------------------------------------------------------

SECTIONS = ['grapples', 'dives', 'submissions', 'strikes',
            'ground', 'pins', 'taunts', 'positions']

def position_group_for(frm):
    if frm in ('STANDING_FRONT', 'STANDING_REAR'):
        return 'Standing'
    if frm in ('GROUNDED_HEAD', 'GROUNDED_LEG', 'GROUNDED_LEGS',
               'GROUNDED_SIDE', 'GROUNDED'):
        return 'Ground'
    if frm == 'CORNER':
        return 'Corner'
    if frm in ('TOP_ROPE', 'MIDDLE_ROPE'):
        return 'Top Rope'
    if frm == 'SPRINGBOARD':
        return 'Springboard'
    if frm == 'APRON':
        return 'Apron'
    if frm in ('ROPE_REBOUND', 'RUNNING'):
        return 'Running'
    return 'Standing'

def move_class_for(section, entry):
    frm = entry.get('from', '')
    if section == 'grapples':
        if frm == 'CORNER':
            return 'Standing Corner'
        if frm == 'TOP_ROPE':
            return 'Top Rope'
        return 'Grapples Rear' if entry.get('mode') == 'rear' else 'Grapples Front'
    if section == 'dives':
        if frm == 'MIDDLE_ROPE':
            return 'Middle Rope'
        if frm == 'SPRINGBOARD':
            return 'Standing Springboard'
        if frm == 'APRON':
            return 'Dive to Outside'
        return 'Top Rope'
    if section == 'submissions':
        return 'Submissions'
    if section == 'strikes':
        if frm == 'CORNER':
            return 'Standing Corner'
        if frm in ('ROPE_REBOUND', 'RUNNING'):
            return 'Running Strikes'
        if frm.startswith('GROUNDED'):
            return 'Face Up'
        return 'Light Strikes' if (entry.get('power') or 40) < 45 else 'Heavy Strikes'
    if section == 'ground':
        return 'Face Up'
    if section == 'pins':
        return 'Leverage Pin'
    if section == 'taunts':
        if entry.get('taunt') == 'opponent':
            return 'Opponent Taunt'
        if entry.get('taunt') == 'wakeup':
            return 'Wake-up Taunt'
        return 'Crowd Taunt'
    if section == 'positions':
        return 'Position'
    return 'All Moves'

def state_gating_for(entry):
    """Returns (opponent state, facing, location); 'Any' where the web code
    leaves the field undefined."""
    mode = entry.get('mode')
    facing = 'Rear' if mode == 'rear' else ('Front' if mode == 'front' else 'Any')
    frm = entry.get('from', '')
    if frm == 'STANDING_FRONT':
        return ('Standing', 'Front', 'CenterRing')
    if frm == 'STANDING_REAR':
        return ('Standing', 'Rear', 'CenterRing')
    if frm in ('GROUNDED_HEAD', 'GROUNDED_LEG', 'GROUNDED_LEGS',
               'GROUNDED_SIDE', 'GROUNDED'):
        return ('GroundedFaceUp', facing, 'CenterRing')
    if frm == 'CORNER':
        return ('StunnedInCorner', facing, 'Corner')
    if frm == 'TOP_ROPE':
        return ('OnTopRope', facing, 'TopRope')
    if frm == 'MIDDLE_ROPE':
        return ('Any', facing, 'TopRope')
    if frm == 'APRON':
        return ('OnApron', facing, 'Apron')
    if frm in ('ROPE_REBOUND', 'RUNNING', 'SPRINGBOARD'):
        return ('Standing', facing, 'NearRopes')
    return ('Any', facing, 'Any')

def stamina_cost_for(section, entry):
    power = entry.get('power')
    if isinstance(power, (int, float)):
        return max(2, min(45, round(power / 3)))
    return {'submissions': 15, 'pins': 5, 'taunts': 0, 'positions': 2}.get(section, 10)

KIND_MAP = {'strike': 'Strike', 'grapple': 'Pos', 'dive': 'Dive',
            'submission': 'Sub', 'pin': 'Pin', 'position': 'Position',
            'taunt': 'Taunt'}
# Slot filters use the EngineKind names directly ('pos', not 'grapple').
FILTER_KIND_MAP = {'pos': 'Pos', 'dive': 'Dive', 'sub': 'Sub', 'pin': 'Pin',
                   'strike': 'Strike', 'position': 'Position', 'taunt': 'Taunt'}

def convert_2k_entry(section, entry):
    kind = KIND_MAP.get(entry.get('kind'))
    if kind is None:
        if entry.get('dive'):
            kind = 'Dive'
        elif entry.get('sub'):
            kind = 'Sub'
        elif entry.get('pin'):
            kind = 'Pin'
        elif entry.get('action'):
            kind = 'Position'
        elif entry.get('taunt'):
            kind = 'Taunt'
        elif entry.get('pos'):
            kind = 'Pos'
        else:
            kind = 'Strike'
    engine_key = (entry.get('dive') or entry.get('sub') or entry.get('pin')
                  or entry.get('action') or entry.get('taunt')
                  or entry.get('pos') or '')
    move_id = slugify(entry['name'])
    opp_state, facing, location = state_gating_for(entry)
    taunt = entry.get('taunt')
    return {
        'MoveID': move_id,
        'DisplayName': entry['name'],
        'SourceGame': 'TwoKLibrary',
        'SourceMoveId': '',
        'PositionGroup': position_group_for(entry.get('from', '')),
        'MoveClass': move_class_for(section, entry),
        'EngineKind': kind,
        'EngineKey': engine_key,
        'FromPosition': entry.get('from', ''),
        'Power': entry.get('power', -1),
        'StaminaCost': float(stamina_cost_for(section, entry)),
        'Styles': list(entry.get('style') or []),
        'RequiredOpponentState': opp_state,
        'RequiredFacing': facing,
        'RequiredLocation': location,
        'DirectionalVariant': 'Any',
        'bDirty': entry.get('dirty') is True,
        'bShowmanship': entry.get('showmanship') is True,
        'TauntKind': {'crowd': 'Crowd', 'opponent': 'Opponent',
                      'wakeup': 'Wakeup', 'favorite': 'Favorite'}.get(taunt, 'None'),
        'Limb': entry.get('limb', ''),
        'Description': entry.get('desc', ''),
        'MoveMontage': '',
        'AnimRefName': f"anim_{move_id}",
        'PreviewThumbnail': '',
        'UnlockState': 'Unlocked',
        'StunContribution': 0.0,
        'bIsChainWrestlingTrigger': False,
        'DamageType': '',
        'RequiredTechnicalSkill': 0,
        'AnimId': -1,
        'AnimFileId': '',
        'AnimConfidence': 'None',
        'DamageIndex': -1,
        'SpiritGain': 0,
        'SpiritDrain': 0,
        'BloodChance': 0,
        'KOChance': 0,
        'HeadDamage': 0,
        'BodyDamage': 0,
        'ArmDamage': 0,
        'LegDamage': 0,
        'MoveType': -1,
        'AkiMenuLabel': '',
        'GrappleScenePath': '',
    }

def convert_2k_library(library_path):
    with open(library_path, encoding='utf-8') as f:
        lib = json.load(f)
    seen = set()
    moves = []
    raw_total = 0
    for section in SECTIONS:
        for entry in lib.get(section) or []:
            raw_total += 1
            row = convert_2k_entry(section, entry)
            if row['MoveID'] in seen:
                continue  # same first-wins dedupe as moveLibrary.ts
            seen.add(row['MoveID'])
            moves.append(row)
    return moves, raw_total

# ---------------------------------------------------------------------------
# 2K moveset system — parsed out of src/data/moveset2k.ts
# ---------------------------------------------------------------------------

SLOT_RE = re.compile(
    r"\{ id: '([a-z0-9_]+)', category: '([a-z_]+)', subpanel: '([^']+)', "
    r"label: (?:'([^']+)'|\"([^\"]+)\"), plain: '([^']*)', filter: \{([^}]*)\} \}")
# NOTE: the label alternation accepts single- OR double-quoted labels.
# carry_firemans uses double quotes ("Carry — Fireman's Carry") because
# the label itself contains an apostrophe; the old single-quote-only
# pattern silently skipped that slot (108 parsed of 109).
PAYBACK_RE = re.compile(
    r"\{ id: '([a-z_]+)', name: '([^']+)', plain: '([^']*)', dqRisk: (true|false), "
    r"effect: EPaybackEffect\.(\w+), trigger: '([^']*)' \}")

def parse_filter(body):
    out = {'AllowedFrom': [], 'AllowedKinds': [], 'MaxPower': -1, 'MinPower': -1,
           'bDirtyOnly': False, 'bShowmanshipOnly': False,
           'TauntKind': 'None', 'Limb': ''}
    m = re.search(r"from: \[([^\]]*)\]", body)
    if m:
        out['AllowedFrom'] = re.findall(r"'([^']+)'", m.group(1))
    m = re.search(r"kinds: \[([^\]]*)\]", body)
    if m:
        out['AllowedKinds'] = [FILTER_KIND_MAP[k] for k in re.findall(r"'([^']+)'", m.group(1))]
    m = re.search(r"maxPower: (\d+)", body)
    if m:
        out['MaxPower'] = int(m.group(1))
    m = re.search(r"minPower: (\d+)", body)
    if m:
        out['MinPower'] = int(m.group(1))
    out['bDirtyOnly'] = 'dirtyOnly: true' in body
    out['bShowmanshipOnly'] = 'showmanshipOnly: true' in body
    m = re.search(r"tauntKind: '([^']+)'", body)
    if m:
        out['TauntKind'] = {'crowd': 'Crowd', 'opponent': 'Opponent',
                            'wakeup': 'Wakeup', 'favorite': 'Favorite'}[m.group(1)]
    m = re.search(r"limb: '([^']+)'", body)
    if m:
        out['Limb'] = m.group(1)
    return out

CATEGORY_LABELS = {
    'standing': 'STANDING', 'ground': 'GROUND', 'corner': 'CORNER',
    'rope': 'ROPE', 'irish_whip': 'IRISH WHIP', 'apron': 'APRON',
    'signatures': 'SIGNATURES', 'finisher': 'FINISHER', 'diving': 'DIVING',
    'springboard': 'SPRINGBOARD', 'holds': 'HOLDS', 'match_type': 'MATCH TYPE',
    'other_attacks': 'OTHER ATTACKS', 'pre_match': 'PRE-MATCH',
    'combos': 'COMBOS', 'paybacks': 'PAYBACKS', 'taunts': 'TAUNTS',
}

def parse_moveset_ts(ts_path):
    src = Path(ts_path).read_text(encoding='utf-8')
    slots = []
    for m in SLOT_RE.finditer(src):
        slot_id, category, subpanel, label_sq, label_dq, plain, filt = m.groups()
        label = label_sq if label_sq is not None else label_dq
        row = {'SlotId': slot_id, 'Category': CATEGORY_LABELS.get(category, category),
               'Subpanel': subpanel, 'Label': label, 'Plain': plain}
        row.update(parse_filter(filt))
        slots.append(row)
    paybacks = []
    for m in PAYBACK_RE.finditer(src):
        pid, name, plain, dq, effect, trigger = m.groups()
        paybacks.append({'PaybackId': pid, 'DisplayName': name, 'Plain': plain,
                         'bDQRisk': dq == 'true', 'Effect': effect,
                         'Trigger': trigger})
    # Default moveset: the `filled` map + sig/fin arrays + combos + paybacks.
    filled = {}
    filled_m = re.search(r"const filled: Record<string, string> = \{(.*?)\n    \};",
                         src, re.DOTALL)
    if filled_m:
        filled = dict(re.findall(r"(\w+): '([^']+)'", filled_m.group(1)))
    def arr(name):
        m = re.search(name + r": \[([^\]]*)\]", src)
        return re.findall(r"'([^']+)'", m.group(1)) if m else []
    signatures = arr('signatures')
    finishers = arr('finishers')
    super_fin = re.search(r"superFinisher: '([^']+)'", src)
    pay_m = re.search(r"paybacks: \[([^\]]*)\]", src)
    paybacks_equipped = re.findall(r"'([^']+)'|null", pay_m.group(1)) if pay_m else []
    combos = []
    for m in re.finditer(
            r"combos\[\d+\] = \{ id: '(combo_\d+)', name: '([^']+)', "
            r"steps: \[([^\]]*)\], ender: '([a-z_]+)', enderMoveId: '([^']+)' \};", src):
        cid, name, steps, ender, ender_move = m.groups()
        combos.append({'Id': cid, 'Name': name,
                       'Steps': re.findall(r"'([^']+)'", steps),
                       'Ender': ender, 'EnderMoveId': ender_move})
    default = {
        'Version': 1,
        'Slots': filled,
        'Combos': combos,
        'Signatures': signatures,
        'Finishers': finishers,
        'SuperFinisher': super_fin.group(1) if super_fin else None,
        'Paybacks': [p if p != 'null' else None for p in paybacks_equipped],
        'PrimaryPayback': 0,
        'AISettings': {},
    }
    return slots, paybacks, default

# ---------------------------------------------------------------------------
# AKI-family move tables (No Mercy format = the template; VPW2 / KoC2 same shape)
# ---------------------------------------------------------------------------

AKI_SOURCES = {'NoMercy': 'AkiNoMercy', 'VPW2': 'AkiVPW2', 'KoC2': 'AkiKingOfColosseum2'}

def aki_power(menu_label, damage):
    """Power from AKI's own Weak / Strong / Special taxonomy, nudged by the
    raw damage number. Documented heuristic — Lane D recalibrates."""
    label = menu_label.lower()
    if 'special' in label:
        base = 82
    elif 'strong' in label:
        base = 62
    elif 'weak' in label:
        base = 35
    else:
        base = 50
    try:
        dmg = int(damage or 0)
    except (TypeError, ValueError):
        dmg = 0
    return max(5, min(95, base + max(-10, min(10, dmg - 10))))

def aki_position(menu_label):
    """(from, opponent state, facing, location, position group, move class)"""
    label = menu_label.lower()
    if 'back turnbuckle' in label or 'back grapple' in label or 'rear' in label:
        rear = True
    else:
        rear = False
    if 'turnbuckle' in label or 'corner' in label:
        return ('CORNER', 'StunnedInCorner', 'Rear' if rear else 'Front',
                'Corner', 'Corner', 'Standing Corner')
    if 'apron' in label or 'ringside' in label:
        return ('APRON', 'OnApron', 'Rear' if rear else 'Front',
                'Apron', 'Apron', 'Dive to Outside' if 'dive' in label else 'Grapples Front')
    if 'running' in label or 'irish whip' in label:
        return ('RUNNING', 'Standing', 'Rear' if rear else 'Front',
                'NearRopes', 'Running', 'Running Strikes')
    if 'ground' in label or 'downed' in label or 'lying' in label or 'recovering' in label:
        return ('GROUNDED', 'GroundedFaceUp', 'Front', 'CenterRing',
                'Ground', 'Face Up')
    if 'top rope' in label or 'diving' in label or 'flying' in label:
        return ('TOP_ROPE', 'OnTopRope', 'Front', 'TopRope',
                'Top Rope', 'Top Rope')
    if rear:
        return ('STANDING_REAR', 'Standing', 'Rear', 'CenterRing',
                'Standing', 'Grapples Rear')
    return ('STANDING_FRONT', 'Standing', 'Front', 'CenterRing',
            'Standing', 'Grapples Front')

def aki_engine_kind(menu_label, name):
    label = (menu_label + ' ' + name).lower()
    if any(w in label for w in ('submission', 'hold', 'lock', 'stretch', 'crab', 'clutch')):
        return 'Sub'
    if 'pin' in label or 'roll up' in label or 'rollup' in label:
        return 'Pin'
    if any(w in label for w in ('dive', 'flying', 'splash', 'moonsault', 'plancha', 'senton')):
        return 'Dive'
    if any(w in label for w in ('strike', 'striking', 'kick', 'punch', 'chop', 'stomp',
                                'elbow', 'knee', 'slap', 'dropkick', 'recovering')):
        return 'Strike'
    if 'taunt' in label:
        return 'Taunt'
    if any(w in label for w in ('stance', 'walking', 'waist')):
        return 'Position'
    return 'Pos'

def convert_aki_table(enriched_path, source_key):
    with open(enriched_path, encoding='utf-8') as f:
        entries = json.load(f)
    source = AKI_SOURCES[source_key]
    prefix = {'NoMercy': 'nm', 'VPW2': 'vpw2', 'KoC2': 'koc2'}[source_key]
    rows = []
    by_master = {}
    used_ids = set()
    skipped_none = 0
    fallback_labels = Counter()
    for e in entries:
        name = (e.get('name') or '').strip()
        master = e.get('master_move_id')
        if name in ('', 'None') and (master in (None, -1)):
            skipped_none += 1
            continue
        if master in (None, -1):
            master = None
        # Identity is the AKI master id; fall back to the slug for id-less rows.
        identity = f"m{master}" if master is not None else slugify(name)
        if identity in by_master:
            prev = by_master[identity]
            label = e.get('menu_label') or ''
            if label and label not in prev['AkiMenuLabel']:
                prev['AkiMenuLabel'] += f"; {label}"
            continue
        label = e.get('menu_label') or ''
        dmg = e.get('damage') or {}
        frm, opp, facing, loc, pgroup, mclass = aki_position(label)
        if label and not any(w in label.lower() for w in (
                'grapple', 'turnbuckle', 'apron', 'ringside', 'running',
                'irish whip', 'ground', 'downed', 'top rope', 'diving',
                'flying', 'strike', 'striking', 'kick', 'pin', 'submission', 'hold',
                'taunt', 'dive', 'counter', 'double team', 'test of strength',
                'recovering', 'stance', 'walking', 'waist')):
            fallback_labels[label] += 1
        # MoveID is source-prefixed so AKI rows can never collide with the 2K
        # library when the tables merge; same-name AKI moves get _m<master>.
        move_id = f"{prefix}_{slugify(name)}"
        if move_id in used_ids:
            move_id = f"{move_id}_m{master}" if master is not None else f"{move_id}_x"
        used_ids.add(move_id)
        row = {
            'MoveID': move_id,
            'DisplayName': name,
            'SourceGame': source,
            'SourceMoveId': str(master) if master is not None else '',
            'PositionGroup': pgroup,
            'MoveClass': mclass,
            'EngineKind': aki_engine_kind(label, name),
            'EngineKey': '',
            'FromPosition': frm,
            'Power': aki_power(label, dmg.get('damage')),
            'StaminaCost': float(max(2, min(45, round(aki_power(label, dmg.get('damage')) / 3)))),
            'Styles': [],
            'RequiredOpponentState': opp,
            'RequiredFacing': facing,
            'RequiredLocation': loc,
            'DirectionalVariant': 'Any',
            'bDirty': False,
            'bShowmanship': False,
            'TauntKind': 'None',
            'Limb': '',
            'Description': '',
            'MoveMontage': '',
            'AnimRefName': '',
            'PreviewThumbnail': '',
            'UnlockState': 'Unlocked',
            'StunContribution': 0.0,
            'bIsChainWrestlingTrigger': False,
            'DamageType': '',
            'RequiredTechnicalSkill': 0,
            'AnimId': e.get('anim_id', -1),
            'AnimFileId': e.get('anim_file_id') or '',
            'AnimConfidence': 'None',
            'DamageIndex': e.get('damage_index') if e.get('damage_index') is not None else -1,
            'SpiritGain': dmg.get('spirit_gain', 0) or 0,
            'SpiritDrain': dmg.get('spirit_drain', 0) or 0,
            'BloodChance': dmg.get('blood_chance', 0) or 0,
            'KOChance': dmg.get('ko_chance', 0) or 0,
            'HeadDamage': dmg.get('head_damage', 0) or 0,
            'BodyDamage': dmg.get('body_damage', 0) or 0,
            'ArmDamage': dmg.get('arm_damage', 0) or 0,
            'LegDamage': dmg.get('leg_damage', 0) or 0,
            'MoveType': dmg.get('move_type', -1),
            'AkiMenuLabel': label,
            'GrappleScenePath': '',
        }
        by_master[identity] = row
        rows.append(row)
    return rows, {'skipped_none': skipped_none, 'fallback_labels': fallback_labels}

# ---------------------------------------------------------------------------
# AKI move -> animation map (No Mercy MOVE-ANIM-MAP.md)
# ---------------------------------------------------------------------------

# Hand-verified join: 2K MoveID -> (AnimID, AnimFileId hex, confidence).
# Only moves where the No Mercy clip IS the same move. Gore and Spear share
# one clip — the Gore IS a spear (the game's only spear, 0x898).
AKI_ANIM_JOIN_2K = {
    'core_stunner':            (0x4CC, '0x37EE', 'High'),    # Stone Cold Stunner P1
    'german_suplex':           (0x550, '0x3872', 'High'),    # German Suplex 01 P1
    'german_suplex_pin':       (0x588, '0x38AA', 'High'),    # German Suplex Pin P1
    'multiple_german_suplex':  (0x671, '0x3993', 'High'),    # Multiple German Suplex P1
    'ankle_lock':              (0xC8A, '0x3FAC', 'High'),    # Ankle Lock, ground face-up P1
    'gore':                    (0x898, '0x3BBA', 'High'),    # Spear P1 (running attack)
    'spear':                   (0x898, '0x3BBA', 'High'),    # same clip as Gore
    'piledriver':              (0xBF,  '0x33E1', 'High'),    # Piledriver 01 P1
    'frog_splash':             (0xDBD, '0x40DF', 'High'),    # Frog Splash P1
    'senton_splash':           (0xD8C, '0x40AE', 'Medium'),  # Senton Splash 01 P1
}

# Table-matched join (M2 lane, 2026-11-19): 2K MoveID -> (AnimID,
# AnimFileId hex, confidence). Machine-matched against the No Mercy
# move table itself (western-heart main,
# teardown/wwf-no-mercy/moves/moves.json, 1,682 entries) — exact
# name match, unambiguous AnimID (or resolved by the 2K row's own
# required position; see M2_DATATABLE.md). The game's own anim_ids
# were spot-checked against the hand-verified map on 8 moves (exact).
# All Medium: right move, best pick, visuals unconfirmed by hand.
# Hand-verified AKI_ANIM_JOIN_2K above always wins on conflict.
AKI_ANIM_JOIN_2K_TABLE = {
    'backslide_pin':             (0x2A1, '0x35C3', 'Medium'),  # Backslide Pin — [Move Names] Front Grapple Strong
    'brainbuster':               (0x307, '0x3629', 'Medium'),  # Brainbuster — [Move Names] Front Grapple Strong
    'chokeslam':                 (0xE1E, '0x4140', 'Medium'),  # Chokeslam — [Move Names] Running Front Grapple
    'death_valley_driver':       (0x19F, '0x34C1', 'Medium'),  # Death Valley Driver — [Move Names] Front Grapple Strong
    'diving_headbutt':           (0xDD5, '0x40F7', 'Medium'),  # Diving Headbutt — [Move Names] Flying Attack Strong Laying Opponent
    'dragon_sleeper_hold':       (0xBBB, '0x3EDD', 'Medium'),  # Dragon Sleeper Hold — [Move Names] Upper Body Sitting Up Ground Grapple
    'electric_chair_drop':       (0x576, '0x3898', 'Medium'),  # Electric Chair Drop — [Move Names] Back Grapple Special
    'eye_rake':                  (0x5F, '0x3381', 'Medium'),  # Eye rake — [Move Names] Front Grapple Weak (A)
    'full_nelson_face_drop':     (0x586, '0x38A8', 'Medium'),  # Full Nelson Face Drop — [Move Names] Back Grapple Special
    'full_nelson_slam':          (0x55E, '0x3880', 'Medium'),  # Full Nelson Slam — [Move Names] Back Grapple Strong
    'guillotine_drop':           (0xEA3, '0x41C5', 'Medium'),  # Guillotine Drop — [Move Names] (Apron) Strong Grapple From Apron
    'knee_drop':                 (0xD87, '0x40A9', 'Medium'),  # Knee Drop — [Move Names] Running Ground Attack
    'low_blow':                  (0xA53, '0x3D75', 'Medium'),  # Low Blow — [Move Names] Recovering Attack
    'reverse_suplex':            (0x53E, '0x3860', 'Medium'),  # Reverse Suplex — [Move Names] Back Grapple Strong
    'roundhouse_kick':           (0xEBC, '0x41DE', 'Medium'),  # Roundhouse Kick — [Move Names] (Apron) Apron Attack to inside
    'running_knee_strike':       (0x177, '0x3499', 'Medium'),  # Running Knee Strike — [Move Names] Front Grapple Strong
    'sharpshooter':              (0xCBC, '0x3FDE', 'Medium'),  # Sharpshooter — [Move Names] Special Ground Grapple Facing Up (Feet)
    'small_package':             (0x239, '0x355B', 'Medium'),  # Small Package — [Move Names] Front Grapple Strong
    'standing_armbar':           (0x381, '0x36A3', 'Medium'),  # Standing Armbar — [Move Names] Front Grapple Strong
    'suplex':                    (0x91, '0x33B3', 'Medium'),  # Suplex — [Move Names] Weak Grapple (B)
    'tombstone_piledriver':      (0x4F6, '0x3818', 'Medium'),  # Tombstone Piledriver — [Move Names] Front Grapple Special
}

# Damage join (M2 lane, 2026-11-19): 2K MoveID -> (DamageIndex,
# SpiritGain, SpiritDrain, BloodChance, KOChance, HeadDamage,
# BodyDamage, ArmDamage, LegDamage, MoveType, AkiMenuLabel). Values
# copied VERBATIM from the No Mercy damage table (western-heart
# main, teardown/wwf-no-mercy/moves/move-damage.json, 2,136 rows;
# damage_index == row position, verified) via the NM move entry's
# damage_info pointer — the source game's own damage data. Covers
# the 10 hand-verified links AND the 21 table-matched links above.
# SpiritDrain stays negative as stored (same as the AKI import).
AKI_DAMAGE_JOIN_2K = {
    'ankle_lock':                (24, 2, 3, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Lower Body Facing Up Ground Grapple'),
    'backslide_pin':             (84, 10, -12, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Front Grapple Strong'),
    'brainbuster':               (96, 5, -7, 0, 0, 1, 2, 0, 0, 0, '[Move Names] Front Grapple Strong'),
    'chokeslam':                 (48, 0, -2, 0, 0, 0, 0, 2, 0, 0, '[Move Names] Running Front Grapple'),
    'core_stunner':              (130, 0, -2, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Front Grapple Special'),
    'death_valley_driver':       (82, 10, -12, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Front Grapple Strong'),
    'diving_headbutt':           (80, 7, -10, 0, 0, 3, 0, 0, 0, 0, '[Move Names] Flying Attack Strong Laying Opponent'),
    'dragon_sleeper_hold':       (40, 5, -7, 0, 0, 0, 2, 0, 0, 4, '[Move Names] Upper Body Sitting Up Ground Grapple'),
    'electric_chair_drop':       (98, 10, -12, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Back Grapple Special'),
    'eye_rake':                  (32, 7, -10, 0, 0, 0, 4, 0, 0, 0, '[Move Names] Front Grapple Weak (A)'),
    'frog_splash':               (84, 10, -12, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Flying Attack Weak Laying Opponent'),
    'full_nelson_face_drop':     (96, 5, -7, 0, 0, 1, 2, 0, 0, 0, '[Move Names] Back Grapple Special'),
    'full_nelson_slam':          (80, 7, -10, 0, 0, 3, 0, 0, 0, 0, '[Move Names] Back Grapple Strong'),
    'german_suplex':             (80, 7, -10, 0, 0, 3, 0, 0, 0, 0, '[Move Names] Back Grapple Strong'),
    'german_suplex_pin':         (84, 10, -12, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Back Grapple Strong'),
    'gore':                      (48, 0, -2, 0, 0, 0, 0, 2, 0, 0, '[Move Names] Running Attack (Opp standing)'),
    'guillotine_drop':           (48, 0, -2, 0, 0, 0, 0, 2, 0, 0, '[Move Names] (Apron) Strong Grapple From Apron'),
    'knee_drop':                 (35, 7, -10, 0, 0, 0, 0, 0, 0, 8, '[Move Names] Running Ground Attack'),
    'low_blow':                  (16, 2, 3, 1, 0, 0, 0, 0, 0, 0, '[Move Names] Recovering Attack'),
    'multiple_german_suplex':    (80, 7, -10, 0, 0, 3, 0, 0, 0, 0, '[Move Names] Back Grapple Special'),
    'piledriver':                (64, 10, -12, 0, 0, 1, 0, 0, 0, 0, '[Move Names] Weak Grapple (B)'),
    'reverse_suplex':            (80, 7, -10, 0, 0, 3, 0, 0, 0, 0, '[Move Names] Back Grapple Strong'),
    'roundhouse_kick':           (16, 2, 3, 1, 0, 0, 0, 0, 0, 0, '[Move Names] (Apron) Apron Attack to inside'),
    'running_knee_strike':       (48, 0, -2, 0, 0, 0, 0, 2, 0, 0, '[Move Names] Front Grapple Strong'),
    'senton_splash':             (16, 2, 3, 1, 0, 0, 0, 0, 0, 0, '[Move Names] Running Ground Attack'),
    'sharpshooter':              (24, 2, 3, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Special Ground Grapple Facing Up (Feet)'),
    'small_package':             (84, 10, -12, 0, 0, 0, 0, 0, 0, 0, '[Move Names] Front Grapple Strong'),
    'spear':                     (48, 0, -2, 0, 0, 0, 0, 2, 0, 0, '[Move Names] Running Attack (Opp standing)'),
    'standing_armbar':           (40, 5, -7, 0, 0, 0, 2, 0, 0, 4, '[Move Names] Front Grapple Strong'),
    'suplex':                    (48, 0, -2, 0, 0, 0, 0, 2, 0, 0, '[Move Names] Weak Grapple (B)'),
    'tombstone_piledriver':      (131, 10, -12, 0, 0, 1, 0, 0, 0, 0, '[Move Names] Front Grapple Special'),
}

# AKI move name -> Bannon-side MoveId, for map rows with no exact 2K move.
# Rows WITH a 2K move use that MoveId (see AKI_ANIM_JOIN_2K and the table).
AKI_ANIM_MOVE_IDS = {
    'Stone Cold Stunner': 'core_stunner',
    'Lou Thesz Press (Knuckle)': 'lou_thesz_press',
    'Lou Thesz Press Knuckle — Reversal 1 (victim-side candidate)': 'lou_thesz_press',
    'Lou Thesz Press Pin (alternate)': 'lou_thesz_press_pin',
    'Olympic Slam': 'angle_slam',
    'German Suplex Pin': 'german_suplex_pin',
    'German Suplex 01': 'german_suplex',
    'German Suplex 02': 'german_suplex_02',
    'German Suplex 03': 'german_suplex_03',
    'German Suplex 04': 'german_suplex_04',
    'Multiple German Suplex': 'multiple_german_suplex',
    'Ankle Lock (Special, face down)': 'ankle_lock_special',
    'Ankle Lock (Ground, face up)': 'ankle_lock',
    'Standing Ankle Lock (counter)': 'ankle_lock_standing_counter',
    'Spear': 'gore',  # the Gore IS a spear; the 2K spear joins the same clip
    'Spear — Reversal 1 (victim-side candidate)': 'gore',
    'Piledriver 01': 'piledriver',
    'Piledriver 02': 'piledriver_02',
    'Piledriver 03': 'piledriver_03',
    'Piledriver 04': 'piledriver_04',
    'Spinebuster': 'spinebuster',
    'Spinebuster — Reversal 1 (victim-side candidate)': 'spinebuster',
    'Faarooq Spinebuster (alternate)': 'spinebuster_faarooq',
    'Frog Splash': 'frog_splash',
    'Frog splash — extra clips (probable miss/landing)': 'frog_splash',
    'Senton Splash 01 (impact half)': 'senton_splash',
    'Senton Splash 02 (alternate)': 'senton_splash_02',
    'Senton Splash 03 (alternate)': 'senton_splash_03',
    'Back Spinning Heel Kick (kick half)': 'spinning_heel_kick',
    'Spinning Wheel Kick 01 (alternate)': 'spinning_wheel_kick_01',
    'Spinning Wheel Kick 03 (alternate)': 'spinning_wheel_kick_03',
}

HEX_RE = re.compile(r'0x([0-9A-Fa-f]+)')
RANGE_RE = re.compile(r'0x([0-9A-Fa-f]+)[\u2013-](0x[0-9A-Fa-f]+)')

def _anim_confidence(notes):
    # Word boundaries: "follow" contains "low" but is not a LOW rating.
    if re.search(r'\bLOW\b', notes, re.IGNORECASE):
        return 'Low'
    if re.search(r'\bHIGH\b', notes, re.IGNORECASE):
        return 'High'
    return 'Medium'

def _anim_side(cell):
    cell = cell.strip()
    if cell.startswith('P1'):
        return 'Attacker'
    if cell.startswith('P2'):
        return 'Victim'
    return 'Single'

def _split_table_row(line):
    cells = [c.strip() for c in line.strip().strip('|').split('|')]
    return cells

def parse_anim_map(md_path):
    """Parse MOVE-ANIM-MAP.md's two tables into FBannonMoveAnimRow dicts.
    Range rows (the Frog Splash extra clips) expand to one row per clip."""
    lines = Path(md_path).read_text(encoding='utf-8').splitlines()
    rows = []
    in_main = in_rock = False
    for line in lines:
        if line.startswith('## Master mapping table'):
            in_main, in_rock = True, False
            continue
        if line.startswith('| Move | AnimID |'):
            in_main, in_rock = False, True
            continue
        if not line.startswith('|'):
            if in_rock and line.strip() and not line.startswith('#'):
                pass
            continue
        cells = _split_table_row(line)
        if cells[0].startswith('---') or cells[0].lower() in ('bannon character', 'move'):
            continue
        if in_main and len(cells) != 7:
            continue
        if in_rock and len(cells) != 4:
            continue
        if in_main:
            character, move_col, anim_col, clip_col, frames_col, side_col, notes = cells
            # "★ Stunner / Stone Cold Stunner" -> real name after the slash;
            # rows without a slash keep the full text.
            if ' / ' in move_col:
                aki_name = move_col.split(' / ', 1)[1].strip()
            else:
                aki_name = move_col.replace('★ ', '').strip()
            source = 'FourSignatures'
        else:
            move_col, anim_col, clip_col, frames_col = cells
            character, notes = '', 'Rock validation clip (6/6 known-good match).'
            aki_name = re.sub(r'\s+P[12]$', '', move_col).strip()
            side_col = 'P1' if move_col.rstrip().endswith('P1') else (
                'P2' if move_col.rstrip().endswith('P2') else 'Single')
            source = 'RockValidation'
        move_id = AKI_ANIM_MOVE_IDS.get(aki_name) or slugify(aki_name)
        confidence = _anim_confidence(notes) if in_main else 'High'
        side = _anim_side(side_col)
        # Expand ranges ("0xDBF–0xDC1", "anim_40E1–40E3.npy", "16/12/19").
        anim_m = RANGE_RE.search(anim_col)
        if anim_m:
            starts = [int(anim_m.group(1), 16), int(anim_m.group(2), 16)]
            anim_ids = list(range(starts[0], starts[1] + 1))
            clip_m = re.search(r'anim_([0-9A-Fa-f]+)[\u2013-]([0-9A-Fa-f]+)', clip_col)
            clip_ids = list(range(int(clip_m.group(1), 16), int(clip_m.group(2), 16) + 1))
            frame_list = [int(x) for x in frames_col.split('/')]
        else:
            anim_ids = [int(HEX_RE.search(anim_col).group(1), 16)]
            clip_ids = [int(re.search(r'anim_([0-9A-Fa-f]+)', clip_col).group(1), 16)]
            frame_list = [int(re.search(r'\d+', frames_col).group(0))]
        for anim_id, clip_id, frames in zip(anim_ids, clip_ids, frame_list):
            assert clip_id - anim_id == 0x3322, (
                f"AnimID rule broken for {aki_name}: clip 0x{clip_id:X} - "
                f"anim 0x{anim_id:X} != 0x3322")
            row_side = side if len(anim_ids) == 1 else 'Unknown'
            rows.append({
                'RowName': f"nm_{anim_id:04x}_{row_side.lower()[:1]}",
                'MoveId': move_id,
                'BannonCharacter': character,
                'AkiMoveName': aki_name,
                'SourceGame': 'AkiNoMercy',
                'AnimId': anim_id,
                'AnimIdHex': f"0x{anim_id:X}",
                'ClipFileId': clip_id,
                'ClipFileIdHex': f"0x{clip_id:X}",
                'ClipFile': f"anim_{clip_id:04X}.npy",
                'Frames': frames,
                'Side': row_side,
                'Confidence': confidence,
                'Notes': notes,
                'Source': source,
            })
    return rows

def link_aki_anims(moves, anim_rows):
    """Fill AnimId/AnimFileId/AnimConfidence + damage fields on 2K rows from
    the AKI joins. Hand-verified AKI_ANIM_JOIN_2K first; the table-matched
    AKI_ANIM_JOIN_2K_TABLE fills moves the hand join does not cover; the
    AKI_DAMAGE_JOIN_2K damage join applies to both sets. Returns
    (moves linked, moves with damage)."""
    linked = 0
    damaged = 0
    for row in moves:
        join = AKI_ANIM_JOIN_2K.get(row['MoveID'])
        if not join:
            join = AKI_ANIM_JOIN_2K_TABLE.get(row['MoveID'])
        if join:
            anim_id, clip_hex, conf = join
            row['AnimId'] = anim_id
            row['AnimFileId'] = clip_hex
            row['AnimConfidence'] = conf
            linked += 1
        else:
            row.setdefault('AnimConfidence', 'None')
        dmg = AKI_DAMAGE_JOIN_2K.get(row['MoveID'])
        if dmg:
            (dmg_idx, sg, sd, blood, ko, head, body, arm, leg, mtype,
             label) = dmg
            row['DamageIndex'] = dmg_idx
            row['SpiritGain'] = sg
            row['SpiritDrain'] = sd
            row['BloodChance'] = blood
            row['KOChance'] = ko
            row['HeadDamage'] = head
            row['BodyDamage'] = body
            row['ArmDamage'] = arm
            row['LegDamage'] = leg
            row['MoveType'] = mtype
            row['AkiMenuLabel'] = label
            damaged += 1
    return linked, damaged

# ---------------------------------------------------------------------------
# CAW catalogs
# ---------------------------------------------------------------------------

XIX_CATEGORIES = {
    'Elbow': 'Elbow', 'Face': 'Face', 'Gears': 'Gears', 'Gloves': 'Gloves',
    'Hair': 'Hair', 'Knee': 'Knee', 'Lower_Body': 'LowerBody',
    'Shoes': 'Shoes', 'Upper_Body': 'UpperBody', 'Wrist': 'Wrist',
}

def convert_xix_catalog(tsv_path):
    """One DataTable row per XIX part mesh (.ymg). Textures (.tex) are counted
    per category in the taxonomy, not rowed — a part row points at the mesh;
    the texture set comes with the extraction lane."""
    rows = []
    by_category = Counter()
    by_ext = Counter()
    total = 0
    with open(tsv_path, encoding='utf-8') as f:
        header = f.readline()
        assert header.strip().split('\t')[:2] == ['path', 'size'], 'unexpected TSV header'
        for line in f:
            # Rows carry 3 fields (path, size, type); the header names 4
            # columns but the 'bytes' column is empty in the data.
            parts = line.rstrip('\n').split('\t')
            if len(parts) < 3:
                continue
            path, size = parts[0], parts[1]
            ftype = parts[3] if len(parts) >= 4 else parts[2]
            total += 1
            ext = Path(path).suffix.lower()
            by_ext[ext] += 1
            m = re.match(r"edit_data/MODEL/(Man|Woman)/([^/]+)/(.+)/([^/]+)\.ymg$", path)
            if not m:
                continue
            gender, category, style, side = m.groups()
            style = style.replace('/', '_')
            by_category[f"{gender}/{category}"] += 1
            rows.append({
                'ItemID': slugify(f"xix_{gender}_{category}_{style}_{side}"),
                'DisplayName': f"XIX {gender} {category} {style} ({side})",
                'Category': XIX_CATEGORIES.get(category, category),
                'Gender': gender,
                'SourceGame': 'WrestleManiaXIX',
                'SourcePartId': style,
                'SourcePath': path,
                'PartMesh': '',
                'Format': ftype,
                'FileSizeBytes': int(size),
                'bAllowsLayering': False,
                'MaxLayerCount': 0,
                'MaterialVariants': [],
                'SlotTags': [gender, category],
                'DecodeStatus': 'Cataloged',
            })
    taxonomy = {'TotalFiles': total, 'ByExtension': dict(by_ext),
                'ByCategory': dict(by_category), 'MeshRows': len(rows)}
    return rows, taxonomy

def convert_2k19_inventory(root):
    """Inventory rows for the western-heart 2K19 batch-1 extraction. The CNPC /
    CNCT part-data blobs are NOT decoded (no parser exists yet), so these rows
    are an honest inventory: what exists, where, how big, what it still needs."""
    root = Path(root)
    rows = []
    # edit/ch slots: one row per slot, with its texture count + part-data files.
    for slot_dir in sorted((root / 'extracted' / 'edit' / 'ch').glob('*')):
        if not slot_dir.is_dir():
            continue
        for hspc in sorted(slot_dir.glob('*')):
            dds = sorted(hspc.glob('*.dds'))
            cnpc = sorted(hspc.glob('*.cnpc'))
            cnct = sorted(hspc.glob('*.cnct'))
            rows.append({
                'ItemID': slugify(f"wwe2k19_edit_ch_{slot_dir.name}_{hspc.name[:8]}"),
                'DisplayName': f"2K19 CAW slot {slot_dir.name}",
                'Category': 'FullBody',
                'Gender': 'Any',
                'SourceGame': 'WWE2K19',
                'SourcePartId': slot_dir.name,
                'SourcePath': f"teardown/wwe2k19/extracted/edit/ch/{slot_dir.name}/{hspc.name}",
                'PartMesh': '',
                'Format': 'CNPC' if cnpc else ('CNCT' if cnct else 'DDS'),
                'FileSizeBytes': sum(p.stat().st_size for p in list(dds) + cnpc + cnct),
                'bAllowsLayering': False,
                'MaxLayerCount': 0,
                'MaterialVariants': [],
                'SlotTags': ['2K19', 'edit-ch', slot_dir.name],
                'DecodeStatus': 'Undecoded',
                'TextureCount': len(dds),
                'PartDataFiles': [p.name for p in cnpc + cnct],
            })
    # edit/body + fullbody_type + hair + head: one row per directory.
    for sub in ('body', 'fullbody_type', 'hair', 'head'):
        base = root / 'extracted' / 'edit' / sub
        if not base.is_dir():
            continue
        for d in sorted(base.glob('*')):
            files = list(d.rglob('*')) if d.is_dir() else [d]
            files = [p for p in files if p.is_file()]
            rows.append({
                'ItemID': slugify(f"wwe2k19_edit_{sub}_{d.name}"),
                'DisplayName': f"2K19 edit/{sub}/{d.name}",
                'Category': {'body': 'Body', 'fullbody_type': 'FullBody',
                             'hair': 'Hair', 'head': 'Head'}[sub],
                'Gender': 'Any',
                'SourceGame': 'WWE2K19',
                'SourcePartId': d.name,
                'SourcePath': f"teardown/wwe2k19/extracted/edit/{sub}/{d.name}",
                'PartMesh': '',
                'Format': 'BIN',
                'FileSizeBytes': sum(p.stat().st_size for p in files),
                'bAllowsLayering': False,
                'MaxLayerCount': 0,
                'MaterialVariants': [],
                'SlotTags': ['2K19', f"edit-{sub}", d.name],
                'DecodeStatus': 'Undecoded',
                'TextureCount': 0,
                'PartDataFiles': [p.name for p in files[:8]],
            })
    # ch models: the 6 YOBJ wrestler models.
    for yobj in sorted((root / 'extracted' / 'ch').rglob('*.yobj')):
        rel = yobj.relative_to(root / 'extracted')
        rows.append({
            'ItemID': slugify(f"wwe2k19_ch_{rel.parts[1]}_{yobj.stem}"),
            'DisplayName': f"2K19 wrestler model {rel.parts[1]} {yobj.stem}",
            'Category': 'FullBody',
            'Gender': 'Any',
            'SourceGame': 'WWE2K19',
            'SourcePartId': rel.parts[1],
            'SourcePath': f"teardown/wwe2k19/extracted/{rel}",
            'PartMesh': '',
            'Format': 'YOBJ',
            'FileSizeBytes': yobj.stat().st_size,
            'bAllowsLayering': False,
            'MaxLayerCount': 0,
            'MaterialVariants': [],
            'SlotTags': ['2K19', 'ch', rel.parts[1]],
            'DecodeStatus': 'Undecoded',
            'TextureCount': 0,
            'PartDataFiles': [],
        })
    return rows

# ---------------------------------------------------------------------------
# Main
# ---------------------------------------------------------------------------

def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--library', default='assets/moves/bannon_move_library.json')
    ap.add_argument('--moveset-ts', default='src/data/moveset2k.ts')
    ap.add_argument('--aki', default=None, help='moves-enriched.json (AKI format)')
    ap.add_argument('--aki-source', default='NoMercy', choices=list(AKI_SOURCES))
    ap.add_argument('--anim-map', default=None,
                    help='No Mercy MOVE-ANIM-MAP.md — writes the anim map table '
                         'and links AnimIds into the 2K library (hand-verified join)')
    ap.add_argument('--xix-tsv', default='assets/creation/wmxix-caw-catalog.tsv')
    ap.add_argument('--wwe2k19-root', default=None,
                    help='western-heart teardown/wwe2k19 directory')
    ap.add_argument('--out', required=True)
    ap.add_argument('--all', action='store_true')
    args = ap.parse_args()
    out = Path(args.out)
    report = []

    moves, raw_total = convert_2k_library(args.library)
    if args.anim_map:
        anim_rows = parse_anim_map(args.anim_map)
        linked, damaged = link_aki_anims(moves, anim_rows)
        write_json(out / 'DT_BannonMoveAnimMap_AKI.json', ue_table(anim_rows, 'RowName'))
        high = sum(1 for r in anim_rows if r['Confidence'] == 'High')
        report.append(f"AKI anim map: {len(anim_rows)} clip rows "
                      f"({high} HIGH confidence), {linked} 2K moves linked "
                      f"({damaged} with AKI damage)")
    write_json(out / 'DT_BannonMoves_2K.json', ue_table(moves, 'MoveID'))
    report.append(f"2K library: {raw_total} raw entries -> {len(moves)} unique moves")

    slots, paybacks, default = parse_moveset_ts(args.moveset_ts)
    write_json(out / 'DT_BannonMovesetSlots_2K.json', ue_table(slots, 'SlotId'))
    write_json(out / 'DT_BannonPaybacks_2K.json', ue_table(paybacks, 'PaybackId'))
    write_json(out / 'DefaultMoveset_2K.json', default)
    report.append(f"2K slots: {len(slots)} (categories: "
                  + ', '.join(f"{k} {v}" for k, v in sorted(Counter(s['Category'] for s in slots).items())) + ')')
    report.append(f"2K paybacks: {len(paybacks)}")
    report.append(f"default moveset: {len(default['Slots'])} filled slots, "
                  f"{len(default['Combos'])} named combos, "
                  f"{len(default['Signatures'])} sigs, {len(default['Finishers'])} fins")

    if args.aki:
        aki_rows, aki_report = convert_aki_table(args.aki, args.aki_source)
        write_json(out / 'DT_BannonMoves_AKI.json', ue_table(aki_rows, 'MoveID'))
        report.append(f"AKI ({args.aki_source}): {len(aki_rows)} moves "
                      f"({aki_report['skipped_none']} empty 'None' slots skipped)")
        if aki_report['fallback_labels']:
            report.append('AKI labels with no keyword mapping (fell back to '
                          'Standing/Grapples Front):')
            for label, n in aki_report['fallback_labels'].most_common(10):
                report.append(f"  {n}x {label}")

    if args.all:
        xix_rows, taxonomy = convert_xix_catalog(args.xix_tsv)
        write_json(out / 'DT_BannonCreationParts_XIX.json', ue_table(xix_rows, 'ItemID'))
        write_json(out / 'XIX_CAWTaxonomy.json', taxonomy)
        report.append(f"XIX CAW: {taxonomy['TotalFiles']} catalog files -> "
                      f"{len(xix_rows)} part-mesh rows")
        if args.wwe2k19_root:
            k19_rows = convert_2k19_inventory(args.wwe2k19_root)
            write_json(out / 'DT_BannonCreationParts_2K19.json', ue_table(k19_rows, 'ItemID'))
            report.append(f"2K19 CAW inventory: {len(k19_rows)} rows")

    # Expected counts — if the web library changed, re-run and update these.
    # The library JSON holds 181 rows: 175 moves + 6 position entries (the
    # position rows are real slots — Irish Whip etc. — so they are ported too;
    # the "175" in the e6bbc72 commit message counts moves only).
    assert len(moves) == 181, f"expected 181 2K rows (175 moves + 6 positions), got {len(moves)}"
    assert len(slots) == 109, f"expected 109 slots, got {len(slots)}"
    assert len(paybacks) == 19, f"expected 19 paybacks, got {len(paybacks)}"
    print('\n'.join(report))
    print('OK — all expected counts match.')

if __name__ == '__main__':
    sys.exit(main())
