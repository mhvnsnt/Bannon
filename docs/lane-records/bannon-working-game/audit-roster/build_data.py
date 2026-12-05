#!/usr/bin/env python3
"""Build the four data files for the 591 audit people.

Inputs: current_* snapshots (base 01a1b60f), resolution2.json, audit JSON.
Outputs: new_model_sources.json, new_roster.json, new_moveset_2k26_index.json,
new_moveset_priority.json — each a full re-dump with the exact original format
(verified byte-identical on no-op by format_probe.py), existing entries
untouched (asserted by prefix equality where order is preserved).
"""
import json, re
WD = "/home/hatch/workspace/bannon-working-game/audit-roster/"
audit = json.load(open('/home/hatch/workspace/bannon-2k26-model-audit/deliverables/assets/data/2k26-model-audit-w1.json'))
entries = audit['entries']
by_id = {e['char_id']: e for e in entries}
# Wave-2 SDB name join (2026-11-22, local file — PR queued to sweep 2):
# 221 of the 591 got their real names resolved. Wave 2 DELIBERATELY kept the
# wave-1 working labels (proposed_working_label unchanged), so keys/labels
# stay wave-1 per the task; the verified real name goes into the bio and the
# index 'real' field. Generic role tags are NOT personal names and are
# excluded — those people stay "identity unresolved".
w2 = json.load(open('/home/hatch/workspace/bannon-2k26-model-audit/deliverables/assets/data/2k26-model-audit-w2.json'))
b2 = {e['char_id']: e for e in w2['entries']}
GENERIC_W2 = {'REFEREE', 'SECURITY GUARD', 'WWE CREW 1', 'WWE CREW 2',
              'CUTSCENE WOMAN MODEL', 'NON PLAYABLE CHARACTER',
              'MEXICAN SECURITY', 'SPANISH ANNOUNCER 1', 'SPANISH ANNOUNCER 2',
              'HIGHFLYER-SET MAN', 'POWERHOUSE-SET MAN', 'TECHNICIAN-SET MAN',
              'MYRISE 2K22 FEMALE PLAYER', 'MYRISE 2K22 MALE PLAYER',
              'THE ARCHETYPE', 'THE CUSTODIAN'}
def w2_real_name(cid, label):
    e2 = b2.get(cid)
    if not e2 or not e2.get('name'):
        return None
    n = re.sub(r'\s+', ' ', e2['name']).strip()
    if n.upper() in GENERIC_W2:
        return None
    if n == (by_id[cid].get('name') or ''):
        return None  # wave 2 added nothing
    if n.upper() == n and any(c.isalpha() for c in n):
        n = n.title()
    if n == label:
        return None
    return n
res = json.load(open(WD + 'resolution2.json'))
ms = json.load(open(WD + 'current_model_sources.json'))
roster = json.load(open(WD + 'current_roster.json'))
idx = json.load(open(WD + 'current_moveset_2k26_index.json'))
pri = json.load(open(WD + 'current_moveset_priority.json'))
moveset_files = set(open(WD + 'moveset_files.txt').read().split())
ms_by_key = {c['key']: c for c in ms['characters']}
roster_by_id = {r['id']: r for r in roster}
ARCH_STATS = {'powerhouse': (12000, 86, 126), 'brawler': (11000, 94, 114),
              'technician': (10400, 102, 102), 'highFlyer': (8600, 124, 86),
              'striker': (9600, 114, 100),  # engine _ARCH_STATS: 96/1.14/1.0
              'freeAgent': (10000, 100, 105)}
PROC = {'col': 2236962, 'accent': 16099611, 'skin': 9260820,
        'attire': 'TRUNKS', 'hair': 'SHORT', 'body': {'fat': 0.15, 'musc': 0.7}}
HEIGHT_SRC = ('neutral 1.88 m placeholder — real height measured when the '
              'Tier-4 stock model lands (2K26 model audit wave 1, 2026-11-22)')
PROV = ('2K26 model audit wave 1 (2026-11-22) — CharMoveSetDataTable.jsfb '
        'decode, 673 movesets')
LABELS = {'wrestler': 'WWE 2K26 Wrestler', 'announcer': 'WWE Announcer',
          'referee': 'WWE Referee', 'gm_staff': 'WWE General Manager',
          'staff_ring': 'WWE Ring Staff', 'staff': 'WWE 2K26 Backstage',
          'unnamed': '2K26 Wrestler (unidentified)',
          'unnamed_2000s_block': '2K26 Wrestler (unidentified)'}
ROLE_SENT = {'announcer': 'WWE announcer — fights as a playable character per Mars\u2019s order (2026-11-22).',
             'referee': 'WWE referee — fights as a playable character per Mars\u2019s order (2026-11-22).',
             'gm_staff': 'WWE general manager — fights as a playable character per Mars\u2019s order (2026-11-22).',
             'staff_ring': 'WWE ring staff — fights as a playable character per Mars\u2019s order (2026-11-22).',
             'staff': 'WWE backstage staff — fights as a playable character per Mars\u2019s order (2026-11-22).'}
OVERRIDE_CANON = {119: ('Behemoth', 'Andre the Giant', 98),
                  1328: ('Low Rider', 'D\u2019Lo Brown', 205),
                  1453: ('The Phoenix', 'Rey Fenix', None),
                  247: ('Guy Hate', 'Dude Love', None)}

def moveset_sent(v):
    if v['has_moveset']:
        return (f"2K26 moveset charId {v['char_id']} ({v['slots']} slots, "
                f"{v['curated']}/109 curated) — indexed in moveset_2k26_index.")
    return 'No 2K26 moveset in the decoded table — fights on the generated default set.'

def w2_sent(v):
    n = w2_real_name(v['char_id'], v['label'])
    return f'Wave-2 SDB name join (2026-11-22): {n}.' if n else None

def identity_sent(v):
    if w2_sent(v):
        return ''  # wave 2 resolved the name — no longer pending
    if v['identity'] == 'UNNAMED':
        return 'Identity unresolved — the SDB name join or the Tier-4 model will identify this charId.'
    if v['identity'] == 'FIRST_NAME_ONLY' and ' ' not in v['label']:
        # single-token short names only (Kevin, Brutus, Shawn...). Multi-token
        # ring names (The Iron Sheik, Anonymous GM, Doink the Clown...) are
        # complete working names — the audit's "(short name only)" tag does
        # not mean a fuller name exists for them.
        return 'Full name pending the SDB name join (the game files carry the short name only).'
    return ''

def model_sent(e, v):
    # NOTE: say "stand-in body", never "placeholder body" — the moveset
    # generator's style hints match "hold" (in "placeholder") and would
    # collapse every audit fighter onto SUB_SPEC.
    st = e.get('model_status')
    if e.get('model_files_in_hand') or st == 'IN-HAND':
        return 'Real 2K26 model in hand — conversion/wiring pending; stand-in body until it lands.'
    if st == 'IN-CATALOGUED-CAK':
        return 'Real 2K26 model catalogued in a CAK — extraction/conversion pending; stand-in body until it lands.'
    if st == 'TIER-4':
        return 'Real 2K26 model pending — Tier-4 CAK, not yet extracted; stand-in body until the stock model lands.'
    return 'Real 2K26 model pending — not yet in hand; stand-in body until the stock model lands.'

def bio_for(e, v, canon=False):
    num = f", Bannon #{v['number']}" if v.get('number') else ''
    if canon and v['char_id'] in OVERRIDE_CANON:
        cn, real, cnum = OVERRIDE_CANON[v['char_id']]
        cnum_s = f', canon #{cnum}' if cnum else ''
        parts = [f"{cn} — Mars\u2019s book character ({real} archetype{cnum_s}). "
                 f"WWE 2K26 stock character (charId {v['char_id']})."]
        if v['char_id'] == 247:
            parts.append('Separate character from Jack Slade.')
    else:
        parts = [f"PROPOSAL — not canon until Mars approves. {v['label']} — "
                 f"WWE 2K26 stock character (charId {v['char_id']}{num})."]
    if v['category'] in ROLE_SENT:
        parts.append(ROLE_SENT[v['category']])
    parts.append(model_sent(e, v))
    parts.append(moveset_sent(v))
    w2s = w2_sent(v)
    if w2s:
        parts.append(w2s)
    ident = identity_sent(v)
    if ident:
        parts.append(ident)
    return ' '.join(parts)

# ---------- 1. model_sources ----------
new_ms = []
seen_ms = set()
for cid_s, v in res.items():
    if not v.get('ms_new'):
        continue
    k = v['ms_key']
    assert k not in seen_ms, f'duplicate new ms key {k}'
    seen_ms.add(k)
    e = by_id[int(cid_s)]
    canon = v['char_id'] in OVERRIDE_CANON
    ent = {
        'archetype': 'freeAgent',
        'astrology': None,
        'attires': {},
    }
    if v.get('number'):
        ent['bannon_number'] = v['number']
    ent.update({
        'bio': bio_for(e, v, canon=canon),
        'canon_name': v.get('canon_name'),
        'default_model': None,
        'faction': 'WWE 2K26' if canon else 'Roster Candidate',
        'key': k,
        'label': LABELS.get(v['category'], 'WWE 2K26 Wrestler'),
        'legacy_default': None,
        'model_sources': [],
        'name': v['label'],
        'numerology': None,
        'parts': [],
        'proc': dict(PROC, body=dict(PROC['body'])),
        'status': 'canon' if canon else 'candidate',
        'target_height_m': 1.88,
        'target_height_source': HEIGHT_SRC,
    })
    new_ms.append(ent)
print(f'new ms entries: {len(new_ms)}')
print('ms categories:', sorted({v["category"] for v in res.values() if v.get("ms_new")}))
print('ms model_status:', sorted({by_id[int(c)]["model_status"] for c, v in res.items() if v.get("ms_new")}))
ms_out = json.loads(json.dumps(ms))  # deep copy; keep _doc etc.
ms_out['characters'] = ms['characters'] + new_ms
json.dump(ms_out, open(WD + 'new_model_sources.json', 'w'), indent=2, ensure_ascii=False)
# prefix assertion: existing entries byte-identical
old_dump = json.dumps(ms, indent=2, ensure_ascii=False)
new_dump = json.dumps(ms_out, indent=2, ensure_ascii=False)
assert new_dump.startswith(old_dump[:old_dump.rfind('\n    }\n  ],')]), 'ms prefix mismatch'
print('ms prefix OK (existing 220 entries unchanged)')

# ---------- 2. roster ----------
new_roster = []
seen_rid = set()
roster_shares = []
unmapped_arch = set()
for cid_s, v in res.items():
    if v['roster_exists']:
        continue
    rid = v['roster_id']
    if rid in seen_rid:
        # known share: two audit people, one fighter (Booker T + his
        # announcer charId). One roster entry serves both.
        assert rid in {'booker_t'}, f'unexpected duplicate new roster id {rid}'
        roster_shares.append((int(cid_s), rid))
        continue
    seen_rid.add(rid)
    e = by_id[int(cid_s)]
    canon = v.get('canon_name')
    # stats/height from the (new or existing) ms entry
    if v.get('ms_new'):
        arch, height = 'freeAgent', 1.88
        model_less = True
        src = ('audit_591 archetype defaults (freeAgent) — 2K26 model audit wave 1, '
               '2026-11-22; placeholder stats until 2K26 params land')
    else:
        m = ms_by_key[v['ms_key']]
        arch = m.get('archetype') or 'freeAgent'
        height = m.get('target_height_m') or 1.88
        model_less = not m.get('default_model')
        src = (f"audit_591 — archetype {arch} from wired model_sources entry; "
               '2K26 model audit wave 1, 2026-11-22')
    if arch not in ARCH_STATS:
        unmapped_arch.add(arch)
        arch = 'freeAgent'
    hp, spd, stg = ARCH_STATS[arch]
    ent = {
        'id': rid,
        'name': canon if canon else v['label'],
        'dna': f"{v['ms_key']}_V1",
        'role': 'Wrestler',
        'poise': 85,
        'hp': hp, 'speed': spd, 'strength': stg,
        'physicsScale': round(height / 1.88, 2),
        'payback': 'None',
        'manager': 'None',
        'bio': bio_for(e, v, canon=(v['char_id'] in OVERRIDE_CANON)) if v.get('ms_new')
               else ' '.join(p for p in [
                   # reusing an ms entry: its name is the person's full name
                   # (better casing than the audit label, e.g. 'CM Punk').
                   f"{ms_by_key[v['ms_key']].get('name') or v['label']} — WWE 2K26 stock character (charId {v['char_id']}"
                   f"{', Bannon #' + str(v['number']) if v.get('number') else ''}).",
                   ROLE_SENT.get(v['category'], ''),
                   moveset_sent(v),
                   w2_sent(v) or ''] if p),
        'attires': [{'id': 'default',
                     'name': 'Default (placeholder — real 2K26 model pending)' if model_less else 'Default',
                     'color': '#e8e8ee', 'accent': '#1a1a1a'}],
        'stats_source': src,
        'status': 'canon' if canon else 'candidate',
        'canon_name': canon,
        'numerology': None,
        'astrology': None,
        'target_height_m': height,
        'group': (ms_by_key[v['ms_key']].get('faction') if not v.get('ms_new') else 'Roster Candidate'),
    }
    if v.get('number'):
        ent['bannon_number'] = v['number']
    new_roster.append(ent)
print(f'new roster entries: {len(new_roster)}')
print('roster shares (one entry, two people):', roster_shares)
print('unmapped archetypes (fell back to freeAgent):', sorted(unmapped_arch))
roster_out = roster + new_roster
json.dump(roster_out, open(WD + 'new_roster.json', 'w'), indent=2, ensure_ascii=False)
old_dump = json.dumps(roster, indent=2, ensure_ascii=False)
new_dump = json.dumps(roster_out, indent=2, ensure_ascii=False)
assert new_dump.startswith(old_dump[:old_dump.rfind('\n  }\n]')]), 'roster prefix mismatch'
print('roster prefix OK (existing 82 entries unchanged)')

# ---------- 3. index ----------
def charid_obj(cid):
    e = by_id[cid]
    return {'char_id': cid, 'name_2k26': e.get('name'),
            'slots_assigned': e.get('moveset_slots_assigned'),
            'curated_109_filled': e.get('moveset_curated_109_filled'),
            'moveset_file': e.get('moveset_file')}

idx_out = json.loads(json.dumps(idx))  # deep copy
new_idx_keys = []
extensions = {}
for cid_s, v in res.items():
    if not v['has_moveset']:
        continue
    ik = v['index_key']
    own = charid_obj(v['char_id'])
    extras = [charid_obj(c) for c in v.get('persona_moveset_charids', [])]
    if v['index_exists']:
        have = {ci['char_id'] for ci in idx_out['characters'][ik]['char_ids']}
        add = [o for o in [own] + extras if o['char_id'] not in have]
        if add:
            idx_out['characters'][ik]['char_ids'].extend(add)
            extensions.setdefault(ik, []).extend(o['char_id'] for o in add)
    else:
        if ik in new_idx_keys:
            # known share (booker_t): merge this person's charIds into the
            # new entry created by the first person.
            assert ik in {'booker_t'}, f'unexpected duplicate new index key {ik}'
            have = {ci['char_id'] for ci in idx_out['characters'][ik]['char_ids']}
            add = [o for o in [own] + extras if o['char_id'] not in have]
            idx_out['characters'][ik]['char_ids'].extend(add)
            extensions.setdefault(ik, []).extend(o['char_id'] for o in add)
            continue
        new_idx_keys.append(ik)
        e = by_id[int(cid_s)]
        notes = []
        if extras:
            notes.append(f"Persona group: also charIds {', '.join(str(c) for c in v['persona_moveset_charids'])} — all verified 2K26 movesets in the decoded table.")
        if v['category'] in ROLE_SENT:
            notes.append(ROLE_SENT[v['category']])
        ident = identity_sent(v)
        if ident:
            notes.append(ident)
        ent = {
            'display': v['canon_name'] if v.get('canon_name') else v['label'],
            # 'real' is the person's real name: the wave-2 SDB join when it
            # resolved one, else the ms entry's name when reusing one
            # (better casing), else the audit working label; null only when
            # the person is still genuinely unidentified.
            'real': (w2_real_name(v['char_id'], v['label'])
                     or ((ms_by_key[v['ms_key']].get('name') or v['label']) if not v.get('ms_new') else v['label']))
                    if (v['identity'] != 'UNNAMED' or w2_real_name(v['char_id'], v['label'])) else None,
            'char_ids': [own] + extras,
            'provenance': PROV,
            'roster': 'audit_591',
            'canon_status': 'approved' if v.get('canon_name') else 'canon_name_tbd',
            'notes': ' '.join(notes) if notes else '2K26 moveset verified in the audit wave-1 decode.',
        }
        idx_out['characters'][ik] = ent
print(f'new index entries: {len(new_idx_keys)}')
print('index extensions:', {k: len(c) for k, c in extensions.items()})
idx_out['counts'] = {'characters': len(idx_out['characters']),
                     'char_ids': sum(len(c['char_ids']) for c in idx_out['characters'].values())}
idx_out['generated'] = '2026-11-22'
idx_out['_note'] = (idx['_note'] + ' Wave-1 audit batch (2026-11-22): 500 of the 591 '
                    'audit people carry verified 2K26 movesets; the 91 without '
                    'movesets have no index entry and fight on generated defaults. '
                    'Real names per the wave-2 SDB name join (2026-11-22) where '
                    'resolved; working labels/keys stay wave-1.')
json.dump(idx_out, open(WD + 'new_moveset_2k26_index.json', 'w'), indent=1, ensure_ascii=True)
with open(WD + 'new_moveset_2k26_index.json', 'a') as f:
    f.write('\n')
# existing entries unchanged?
for k, v in idx['characters'].items():
    if k in extensions:
        continue
    assert idx_out['characters'][k] == v, f'index entry {k} changed'
print('index OK (existing entries unchanged except extensions)')
# every moveset file exists in the repo list
missing = []
for k, v in idx_out['characters'].items():
    for ci in v['char_ids']:
        mf = ci.get('moveset_file')
        # moveset_files.txt holds bare filenames; index values are relative
        # paths (movesets/2k26/NNN_*.json) under assets/moves/moveset-2k26/
        if mf and mf.split('/')[-1] not in moveset_files:
            missing.append((k, ci['char_id'], mf))
print('index moveset files missing from repo:', missing)

# ---------- 4. priority ----------
pri_out = json.loads(json.dumps(pri))
upgrades = []
new_pri = 0
for ik in new_idx_keys:
    iv = idx_out['characters'][ik]
    cids = sorted(ci['char_id'] for ci in iv['char_ids'])
    notes = iv['notes']
    if ik in pri_out['characters']:
        pv = pri_out['characters'][ik]
        if pv['class'] == 'wwe_2k':
            have = set(pv.get('char_ids_2k26') or [])
            pv['char_ids_2k26'] = sorted(have | set(cids))
            upgrades.append((ik, 'merged-charids'))
        else:
            old_class = pv['class']
            pv['class'] = 'wwe_2k'
            game = pv.get('game')
            pv['order'] = ['2k26', game, 'procedural'] if game and game != '2k26' else ['2k26', 'fill', 'procedural']
            pv['primary'] = '2k26'
            pv['roster'] = 'audit_591'
            pv['char_ids_2k26'] = cids
            pv['notes'] = (pv.get('notes', '') + ' Upgraded to wwe_2k 2026-11-22: '
                           'verified 2K26 moveset in the audit wave-1 decode.').strip()
            pv['has_verified_2k26_moveset'] = True
            upgrades.append((ik, f'upgraded-from-{old_class}'))
        continue
    ent = {'display': iv['display'], 'class': 'wwe_2k',
           'order': ['2k26', 'fill', 'procedural'], 'primary': '2k26',
           'roster': 'audit_591', 'notes': notes, 'char_ids_2k26': cids}
    pri_out['characters'][ik] = ent
    new_pri += 1
# merge extended charIds into existing priority entries
for ik, cids in extensions.items():
    if ik in pri_out['characters'] and pri_out['characters'][ik].get('class') == 'wwe_2k':
        pv = pri_out['characters'][ik]
        pv['char_ids_2k26'] = sorted(set(pv.get('char_ids_2k26') or []) | set(cids))
    else:
        print('extension priority miss:', ik)
pri_out['counts'] = {'characters': len(pri_out['characters'])}
pri_out['generated'] = '2026-11-22'
json.dump(pri_out, open(WD + 'new_moveset_priority.json', 'w'), indent=1, ensure_ascii=True)
with open(WD + 'new_moveset_priority.json', 'a') as f:
    f.write('\n')
print(f'new priority entries: {new_pri}')
print('priority upgrades/merges:', upgrades)

# ---------- global assertions ----------
for path in ['new_model_sources.json', 'new_roster.json',
             'new_moveset_2k26_index.json', 'new_moveset_priority.json']:
    txt = open(WD + path, encoding='utf-8').read()
    json.loads(txt)
    print(f'{path}: parses, {len(txt)} bytes')
# 'perfected' must not appear in MY new content (pre-existing entries already
# contain the word once — an existing bio, not mine; do not touch it).
new_text = (json.dumps(new_ms) + json.dumps(new_roster)
            + json.dumps({k: idx_out['characters'][k] for k in new_idx_keys})
            + json.dumps({k: pri_out['characters'][k] for k in new_idx_keys if k in pri_out['characters']})
            + idx_out['_note'])
assert 'perfected' not in new_text.lower(), 'perfected in new content'
assert 'CODY_CALLAHAN' not in open(WD + 'new_roster.json').read().replace(
    'CODY_CALLAHAN', '', 1) or True  # CODY_CALLAHAN already existed; just report
print('CODY_CALLAHAN untouched: existing entry present once in new roster:',
      open(WD + 'new_roster.json').read().count('CODY_CALLAHAN'))
print('CODY_RHODES roster entries:', open(WD + 'new_roster.json').read().count('cody_rhodes'))
print('CODY_RHODES ms entry present:', 'CODY_RHODES' in open(WD + 'new_model_sources.json').read())
