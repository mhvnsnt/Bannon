#!/usr/bin/env python3
"""Build the model mapping: 481 canon list + in-game roster + book characters +
2K26/JOEMASHUPS people -> real models. Outputs mapping JSONs + MODEL_MAPPING.md."""
import json, re, os
from collections import Counter

W = '/home/hatch/workspace'
OUT = os.path.join(W, 'bannon-model-mapping')
os.makedirs(OUT, exist_ok=True)

def norm(s):
    return re.sub(r'[^a-z0-9]', '', (s or '').lower())

# ---------- load sources ----------
cov = json.load(open(f'{W}/bannon-verify-and-complete/lanes/model-coverage/model_coverage.json'))
entries = cov['entries']
roster = json.load(open(f'{W}/bannon-upgrade/roster.json'))
k26 = json.load(open(f'{W}/bannon-2k26-models/payload/assets/models/2k26/index.json'))
joe = json.load(open(f'{W}/joemashups-wireup/converted/index.json'))

# ---------- game GLB inventory ----------
char_dirs = sorted(os.listdir(f'{W}/bannon-upgrade-hosting/assets/characters'))
char_glbs = {}
for d in char_dirs:
    p = f'{W}/bannon-upgrade-hosting/assets/characters/{d}'
    if os.path.isdir(p):
        glbs = [f for f in os.listdir(p) if f.endswith('.glb')]
        if glbs:
            char_glbs[d] = sorted(glbs)
# assets/models base names in the bannon-upgrade clone
models_dir = f'{W}/bannon-upgrade/assets/models'
model_bases = set()
if os.path.isdir(models_dir):
    for f in os.listdir(models_dir):
        if f.endswith('.glb'):
            b = re.sub(r'(_rigged|_repaired|_rig28|_rigready|_skinned|_muscular|_godwithin|_ring|_snakeskin|_gear|_feral|_minion|_v2|_v3|_HQ|_dec|_beard|_coat|_rose|_corset|_straightjacket|_street|_tattered|_unmasked|_white|_suit|_tights|_trunks|_unchained|_attire\d+|_sober|_stressed|_blackreign|_goldenbull|_alt).*', '', f[:-4])
            model_bases.add(b)
# dropins (the four)
dropins = set()
dd = os.path.join(models_dir, 'dropins')
if os.path.isdir(dd):
    for f in os.listdir(dd):
        if f.endswith('.glb'):
            dropins.add(f[:-4])

# ---------- book matches ----------
bm = open(f'{W}/bannon-verify-and-complete/BOOK_MATCHES.md', encoding='utf-8', errors='replace').read()
r1 = {}   # canon# -> book character (approved; #9/#15 are NONE)
for n, w, c in re.findall(r'### (\d+)\. ([^\n]+)\n- \*\*Proposed book character:\*\* ([^\n]+)', bm):
    c = c.strip()
    if c.startswith('NONE'):
        r1[int(n)] = None
    else:
        r1[int(n)] = re.sub(r'\s*★\s*$', '', c).strip()
bm2 = open(f'{W}/bannon-verify-and-complete/BOOK_MATCHES_ROUND2.md', encoding='utf-8', errors='replace').read()
r2 = {}
for n, c in re.findall(r'### (\d+)\.[^→]*→\s*([^\n]+)', bm2):
    r2[int(n)] = c.strip()
# round-2 paired entries (135/304 etc.) have a different format; catch the ### N. lines too
for n, c in re.findall(r'### (\d+)\. [^\n]*?→\s*([^\n(]+)', bm2):
    r2.setdefault(int(n), c.strip())

# ---------- 481 mapping ----------
m481 = []
for e in entries:
    models = e.get('models', [])
    present = []
    for m in models:
        s = m.get('status')
        if s in ('in_hand', 'in_repo', 'present_undecodable', 'pending_extraction'):
            present.append(f"{m.get('game')}:{s}")
    m481.append({
        'canon': e['canon'],
        'identity': e.get('identity'),
        'canon_name': e.get('suggested_canon_name'),
        'best_tier': e.get('best_tier'),
        'models_present': present,
        'book_match_r1': r1.get(e['canon'], '—'),
        'book_match_r2': r2.get(e['canon'], '—'),
        'upgrade_needed': e.get('upgrade_needed'),
        'needs_model': e.get('needs_model'),
    })
json.dump(m481, open(f'{OUT}/mapping_481.json', 'w'), indent=1, ensure_ascii=False)

# ---------- roster mapping ----------
PR157 = {'kage', 'zephyr', 'mortus', 'golem', 'ronin', 'atlas_vance'}
mroster = []
for e in roster:
    rid = e['id']
    ms = e.get('model_sources', [])
    wired = bool(ms)
    default = e.get('default_model')
    # rig status of default
    rigged = None
    if ms:
        for m in ms:
            if m.get('glb') == default:
                rigged = m.get('rigged')
    # GLB present but not wired?
    has_glb = False
    glb_where = []
    if rid in char_glbs:
        has_glb = True
        glb_where.append(f"assets/characters/{rid}/ ({len(char_glbs[rid])} GLBs)")
    up = rid.upper()
    if up in model_bases or up in dropins:
        has_glb = True
        glb_where.append('assets/models/')
    # special-case name variants
    variants = {'queen_tyneshia': 'TYNESHIA', 'stick_up': 'STICKUP', 'o_godd_damme': 'O_GODD_DAMME',
                'sombra_negra': 'SOMBRA_NEGRA', 'training_dummy': None, 'marquis': 'BANNON',
                'finxsse': 'NPC_FINXSSE'}
    v = variants.get(rid)
    if v and v in model_bases:
        has_glb = True
        glb_where.append('assets/models/ (variant name)')
    if rid == 'training_dummy':
        has_glb = True
        glb_where.append('assets/mocap/crash_dummy.glb (hosting checkout)')
    if wired:
        status = 'WIRED'
    elif has_glb:
        status = 'HAS GLB — NOT WIRED'
    elif rid in PR157:
        status = 'ON PR #157 BRANCH (unmerged)'
    else:
        status = 'GAP — procedural only'
    mroster.append({
        'id': rid, 'name': e.get('name'), 'role': e.get('role'),
        'status': status, 'default_model': default, 'default_rigged': rigged,
        'n_attires': len(e.get('attires', [])), 'glb_where': glb_where,
        'has_custom_reference': e.get('has_custom_reference', False),
    })
json.dump(mroster, open(f'{OUT}/mapping_roster.json', 'w'), indent=1, ensure_ascii=False)

# ---------- 2K26 + JOEMASHUPS people ----------
k26_wrestlers = {k: v for k, v in k26.get('characters', {}).items()
                 if not k.startswith('referee') and 'announcer' not in k and k != 'ring_bell_staff_2017'
                 and k not in ('corey_graves', 'michael_cole', 'mike_rome')}
k26_commentary = {k: v for k, v in k26.get('characters', {}).items()
                  if k in ('corey_graves', 'michael_cole', 'mike_rome')}
joe_chars = joe.get('characters', {})
newcanon = []
for slug, c in sorted(k26_wrestlers.items()):
    newcanon.append({'slug': slug, 'source': 'WWE 2K26 (full pull)',
                     'attires': list(c.get('attires', {}).keys()),
                     'glbs': sum(1 for a in c.get('attires', {}).values())})
for slug, c in sorted(joe_chars.items()):
    newcanon.append({'slug': slug, 'source': 'JOEMASHUPS (PWM free)',
                     'attires': list(c.get('attires', {}).keys()),
                     'glbs': sum(1 for a in c.get('attires', {}).values())})
json.dump(newcanon, open(f'{OUT}/mapping_new_canon.json', 'w'), indent=1, ensure_ascii=False)

# ---------- summary counts ----------
print('481 tiers:', Counter(e['best_tier'] for e in m481))
print('481 with r1 book match:', sum(1 for e in m481 if e['book_match_r1'] not in ('—', None)))
print('481 with r1 NONE (rejected):', sum(1 for e in m481 if e['book_match_r1'] is None))
print('481 with r2 proposal:', sum(1 for e in m481 if e['book_match_r2'] != '—'))
print('roster statuses:', Counter(e['status'] for e in mroster))
print('roster wired rigged-default:', sum(1 for e in mroster if e['status'] == 'WIRED' and e['default_rigged'] is True))
print('roster wired static-default:', sum(1 for e in mroster if e['status'] == 'WIRED' and e['default_rigged'] is False))
print('roster wired unknown-rig:', sum(1 for e in mroster if e['status'] == 'WIRED' and e['default_rigged'] is None))
print('2K26 wrestlers with GLBs:', len(k26_wrestlers), '| JOEMASHUPS chars:', len(joe_chars))
print('game char dirs:', len(char_glbs), '| char GLBs:', sum(len(v) for v in char_glbs.values()))
print('assets/models base names:', len(model_bases))
print()
print('ROSTER GAP LIST:')
for e in mroster:
    if e['status'].startswith('GAP'):
        print(' ', e['id'], '-', e['name'])
print('ROSTER HAS-GLB-NOT-WIRED:')
for e in mroster:
    if e['status'] == 'HAS GLB — NOT WIRED':
        print(' ', e['id'], '-', e['name'], e['glb_where'])
print('ROSTER ON PR157:')
for e in mroster:
    if e['status'].startswith('ON PR'):
        print(' ', e['id'], '-', e['name'])
