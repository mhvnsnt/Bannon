# Canon audit — re-runnable.
# RULING 2026-12-05 (Mars, his words): game canon diverges from book canon —
# same universe, storyline branches; the game is built off the Off the Top Rope
# books but the book came first and the extra stuff wasn't thought of yet until
# the game was made; the game would be boring if it was only the book with no
# extra characters, modes, or content. The extra characters, modes, and content
# STAY. They are NOT cut candidates. The REMAP below applies that ruling: the
# old REMOVE / VERIFY / VERDICT recommendations become KEEP_GAME_CANON, the
# unnamed become IDENTIFY (kept, identity TBD), proposals become
# KEEP_GAME_CANON_MAPPING (kept, book-fit mapping TBD). The `verdict` column
# (in the books or not, per book_persons.json) is unchanged — it is a fact
# about the books, not a cut list. `game_canon_status` records the framing.
# Original audit 2026-11-25; reframe 2026-12-05.
#!/usr/bin/env python3
"""Canon audit: every roster character Mars did NOT ask for.

Inputs (all built from existing work, nothing from scratch):
  - model_sources_main.json : shipped roster, 842 chars, fetched from main @ 67f4dca7
    (blob d523d2ade11c3136d19c0838662aa73dfc688b75)
  - book_persons.json       : the books' canon (168 persons, 106 keys)
  - canon_matching.json     : canon-matching program, PR #435 (27 full treatments)
  - classification.json     : per-target 529 classification (UNNAMED/BATCH_1/...)
  - target_join.json        : 529 targets joined to roster keys (head_key/head_canon)
Outputs:
  - audit.csv               : one row per roster character with canon + source + verdict
  - not_in_books.csv        : the headline list — every character NOT in the books
  - SUMMARY.md              : readable summary for Mars
"""
import json, csv, re
from collections import Counter, defaultdict

W = '/home/hatch/workspace/bannon-canon-audit'
BOOK = '/home/hatch/workspace/bannon-book-count/game/book_persons.json'
CMDIR = '/home/hatch/workspace/bannon-canon-matching'

# ---- load ----
bp = json.load(open(BOOK))
persons = bp['persons']
book_keys = {}          # key -> person
book_names = {}         # normalized name -> person
for p in persons:
    for k in p.get('keys', []):
        book_keys[k] = p
    book_names[p['name'].strip().lower()] = p

cm = json.load(open(f'{CMDIR}/canon_matching.json'))
entries = cm.get('entries', {})          # roster key -> full treatment
tj = json.load(open(f'{CMDIR}/target_join.json'))
join_by_key = {}                          # roster key -> target row
for t in tj:
    join_by_key[t['head_key']] = t
cls = json.load(open(f'{CMDIR}/classification.json'))  # num(str) -> {class, note}

ms = json.load(open(f'{W}/model_sources_main.json'))
chars = ms['characters']

# ---- Mars-approved (verbatim from his 2026-11-25 messages) ----
APPROVED = {
    'KRONOS': 'Mars 2026-11-25: "fine with getting added to the game"',
    'SUMMER_BUTTERFLY': 'Mars 2026-11-25: "good" / "cool"',
    'GOLDUST': 'Mars 2026-11-25: "good" / "cool"',
    'FIELD_ARROW': 'Mars 2026-11-25: "good" / "cool"',
}
# referees: every REFEREE_* key (2K26 referee bases) — approved as a class
def is_referee(key):
    return key.startswith('REFEREE') or key.startswith('REF_')

# ---- source classification ----
def src_of_path(p):
    if not p:
        return None
    if p.startswith('assets/characters/'):
        return 'Tripo'
    if p.startswith('assets/models/2k26/'):
        return '2K26'
    if p.startswith('assets/models/2k22/'):
        return '2K22'
    if p.startswith('assets/models/2k23/'):
        return '2K23'
    if p.startswith('assets/models/2k24/'):
        return '2K24'
    if p.startswith('assets/models/2k25/'):
        return '2K25'
    if p.startswith('assets/models/2k19/'):
        return '2K19'
    if p.startswith('assets/models/koc2/'):
        return 'KoC2'
    if p.startswith('assets/models/vpw2/'):
        return 'VPW2'
    if p.startswith('assets/models/wk1/') or p.startswith('assets/models/wk2/'):
        return 'WrestleKingdom'
    if p.startswith('assets/models/'):
        return 'Legacy/other-model'
    if p.startswith('assets/reference/'):
        return 'Reference'
    if p.startswith('assets/'):
        return 'Other-asset'
    return 'Other'

def norm(s):
    return re.sub(r'[^a-z0-9]+', ' ', (s or '').lower()).strip()

rows = []
for c in chars:
    key = c.get('key') or ''
    name = c.get('name') or ''
    canon_name = c.get('canon_name') or ''
    status = c.get('status') or ''
    # all glb paths
    paths = []
    if c.get('default_model'):
        paths.append(('default', c['default_model']))
    if (c.get('legacy_default') or {}).get('glb'):
        paths.append(('legacy', c['legacy_default']['glb']))
    for slot, a in (c.get('attires') or {}).items():
        if a.get('glb'):
            paths.append((f'attire:{slot}', a['glb']))
    for s in (c.get('model_sources') or []):
        if s.get('glb'):
            paths.append(('model_source', s['glb']))
    games = sorted({(s.get('game') or '') for s in (c.get('model_sources') or []) if s.get('game')})
    srcs = Counter(src_of_path(p) for _, p in paths)
    # primary source: default model's source, else most common attire source
    primary = None
    if c.get('default_model'):
        primary = src_of_path(c['default_model'])
    if not primary and srcs:
        primary = srcs.most_common(1)[0][0]
    if not primary:
        primary = 'No-GLB'
    src_list = ';'.join(f'{k}:{v}' for k, v in sorted(srcs.items()))
    default_glb = c.get('default_model') or ''

    # ---- canon determination ----
    book_person = book_keys.get(key)
    name_match = None
    book_key_via_name = None
    if not book_person:
        for cand in (canon_name, name):
            if cand and cand.strip().lower() in book_names:
                name_match = book_names[cand.strip().lower()]
                break
        # canon_name / name keyified against the book KEYS themselves:
        # a real-wrestler roster key (CHRIS_JERICHO) whose canon_name is a
        # book character (Judas Messiah) -> book key JUDAS_MESSIAH.
        for cand in (canon_name, name):
            kk = re.sub(r'[^A-Z0-9]+', '_', (cand or '').upper()).strip('_')
            if kk and kk in book_keys:
                book_key_via_name = kk
                book_person = book_keys[kk]
                break
    j = join_by_key.get(key)
    head_canon = (j or {}).get('head_canon')
    jclass = None
    if j is not None:
        jclass = cls.get(str(j['num']), {}).get('class')
    entry = entries.get(key)
    entry_status = (entry or {}).get('status')
    entry_type = ((entry or {}).get('proposal') or {}).get('type')
    entry_name = ((entry or {}).get('proposal') or {}).get('name')
    entry_book = ((entry or {}).get('proposal') or {}).get('book')

    approved_note = ''
    if key in APPROVED:
        approved_note = APPROVED[key]
    elif is_referee(key):
        approved_note = 'Mars 2026-11-25: referee bases "fine with getting added" (approved as a class)'

    # ---- verdict ----
    if book_person:
        verdict = 'IN_BOOKS'
        if book_key_via_name:
            reason = f"canon_name {canon_name!r} is book key {book_key_via_name} ({book_person['name']}, {book_person['book']}, {book_person['status']})"
        else:
            reason = f"key {key} is a book key ({book_person['name']}, {book_person['book']}, {book_person['status']})"
        rec = 'KEEP'
    elif name_match:
        verdict = 'IN_BOOKS'
        reason = f"name/canon_name matches book person {name_match['name']} ({name_match['book']})"
        rec = 'KEEP'
    elif head_canon and head_canon in book_keys:
        verdict = 'IN_BOOKS_MAPPED'
        reason = f"canon-matching program maps this roster key to book key {head_canon} ({book_keys[head_canon]['name']}); program class {jclass}"
        rec = 'KEEP' if jclass in ('DECIDED', 'BATCH_1', 'ALREADY_CANON_SLOT') else 'KEEP_PENDING_CANON_CALL'
    elif entry and entry_status == 'decided':
        verdict = 'IN_BOOKS_MAPPED'
        reason = f"canon-matching DECIDED entry: {entry_type} -> {entry_name} ({entry_book})"
        rec = 'KEEP'
    elif entry:
        verdict = 'PROPOSAL_PENDING'
        reason = f"canon-matching proposal (not approved): {entry_type} -> {entry_name} ({entry_book}); status {entry_status}"
        rec = 'KEEP_PENDING_CANON_CALL'
    elif status == 'canon':
        verdict = 'ROSTER_CANON_NO_RECORD'
        reason = 'roster status is canon but NO record in book_persons.json (no key/name match, no mapping); canon_name is ' + repr(canon_name or '(none)') + ' — Mars to confirm if this is really a book character'
        rec = 'VERIFY_WITH_MARS'
    elif status == 'original':
        verdict = 'ORIGINAL'
        reason = 'roster status original — Mars-approved original character (not a book fit)'
        rec = 'KEEP'
    elif status == 'numbered':
        verdict = 'NUMBERED'
        reason = 'roster status numbered — game-only numbered character (Mars design, God Within)'
        rec = 'KEEP'
    elif is_referee(key) or (jclass in ('REFEREE', 'STAFF')):
        verdict = 'FUNCTIONARY'
        reason = f"referee/staff functionary (program class {jclass}); approved by Mars as a class"
        rec = 'KEEP'
    elif jclass == 'UNNAMED' or not name:
        verdict = 'NOT_IN_BOOKS_UNNAMED'
        reason = f"no name/identity (program class {jclass}); cannot tell who this is"
        rec = 'REMOVE_OR_IDENTIFY'
    elif jclass == 'NEEDS_NEW_ENTRY':
        verdict = 'NOT_IN_BOOKS'
        reason = 'canon program: needs a new entry (real person, not yet given a canon slot)'
        rec = 'VERDICT_NEEDED'
    else:
        verdict = 'NOT_IN_BOOKS'
        reason = 'key not a book key, no canon mapping, no proposal'
        if primary == 'Tripo':
            rec = 'REMOVE'
        elif primary in ('2K26', '2K22', '2K23', '2K24', '2K25', '2K19', 'KoC2', 'VPW2', 'WrestleKingdom'):
            rec = 'VERDICT_NEEDED'
        elif not paths:
            rec = 'VERDICT_NEEDED'  # stub, no model yet
        else:
            rec = 'VERDICT_NEEDED'
    if approved_note:
        rec = 'KEEP'
        reason += ' | MARS APPROVED 2026-11-25 — overrides the rule'

    # ---- RULING 2026-12-05: game canon vs book canon (Mars) ----
    # Extra characters stay; they are game-canon divergences, not a cut list.
    _REMAP = {
        'REMOVE': 'KEEP_GAME_CANON',
        'VERIFY_WITH_MARS': 'KEEP_GAME_CANON',
        'VERDICT_NEEDED': 'KEEP_GAME_CANON',
        'REMOVE_OR_IDENTIFY': 'IDENTIFY',
        'KEEP_PENDING_CANON_CALL': 'KEEP_GAME_CANON_MAPPING',
    }
    if verdict in ('IN_BOOKS', 'IN_BOOKS_MAPPED'):
        game_canon_status = 'BOOK_CANON'
    elif verdict == 'FUNCTIONARY':
        game_canon_status = 'FUNCTIONARY'
    elif verdict == 'NOT_IN_BOOKS_UNNAMED':
        game_canon_status = 'GAME_CANON_IDENTIFY'
    elif verdict == 'PROPOSAL_PENDING':
        game_canon_status = 'GAME_CANON_MAPPING'
    else:
        game_canon_status = 'GAME_CANON'
    if rec in _REMAP:
        rec = _REMAP[rec]
        reason += ' | RULING 2026-12-05 (Mars): game canon diverges from book canon - same universe, storyline branches; kept as game canon, NOT a cut candidate.'

    rows.append({
        'key': key, 'name': name, 'canon_name': canon_name, 'roster_status': status,
        'verdict': verdict, 'recommendation': rec, 'reason': reason,
        'game_canon_status': game_canon_status,
        'primary_source': primary, 'sources': src_list, 'games': ';'.join(games),
        'default_glb': default_glb, 'attire_count': len(c.get('attires') or {}),
        'program_class': jclass or '', 'head_canon': head_canon or '',
        'approved_note': approved_note,
        'book': (book_person or {}).get('book', '') if book_person else '',
        'has_model': bool(paths),
        'canon_name_matched_book': bool(name_match),
    })

# ---- write audit.csv ----
with open(f'{W}/audit.csv', 'w', newline='') as f:
    w = csv.DictWriter(f, fieldnames=list(rows[0].keys()))
    w.writeheader()
    w.writerows(rows)

not_in = [r for r in rows if r['verdict'].startswith('NOT_IN_BOOKS')]
with open(f'{W}/not_in_books.csv', 'w', newline='') as f:
    w = csv.DictWriter(f, fieldnames=list(rows[0].keys()))
    w.writeheader()
    w.writerows(not_in)

# ---- stats for the summary ----
print('total roster:', len(rows))
print('verdicts:', Counter(r['verdict'] for r in rows))
print('recommendations:', Counter(r['recommendation'] for r in rows))
print('not-in-books:', len(not_in))
print('not-in-books by primary source:', Counter(r['primary_source'] for r in not_in))
print('not-in-books by recommendation:', Counter(r['recommendation'] for r in not_in))
print('roster status x book-key match:')
print('  status=canon & key in books:', sum(1 for r in rows if r['roster_status']=='canon' and r['verdict']=='IN_BOOKS'))
print('  status=canon & NOT direct:', sum(1 for r in rows if r['roster_status']=='canon' and r['verdict']!='IN_BOOKS'))
print('  status=candidate & IN_BOOKS:', sum(1 for r in rows if r['roster_status']=='candidate' and r['verdict']=='IN_BOOKS'))
print('  status=candidate & NOT_IN_BOOKS*:', sum(1 for r in rows if r['roster_status']=='candidate' and r['verdict'].startswith('NOT_IN_BOOKS')))
print()
print('Tripo primary, all roster:', sum(1 for r in rows if r['primary_source']=='Tripo'))
print('Tripo primary, not in books:', sum(1 for r in not_in if r['primary_source']=='Tripo'))
print('Tripo primary, in books:', sum(1 for r in rows if r['primary_source']=='Tripo' and r['verdict']=='IN_BOOKS'))
print()
print('sample NOT_IN_BOOKS Tripo:', [r['key'] for r in not_in if r['primary_source']=='Tripo'][:20])
print('sample NOT_IN_BOOKS 2K26:', [r['key'] for r in not_in if r['primary_source']=='2K26'][:20])
print('sample NOT_IN_BOOKS No-GLB:', [r['key'] for r in not_in if r['primary_source']=='No-GLB'][:10])
