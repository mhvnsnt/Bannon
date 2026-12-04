#!/usr/bin/env python3
"""Build the WK1/WK2 wiring update for model_sources.json.

Adds WK model_sources + attire/default updates for the 4 existing
entries (ZENITH, GREAT_WHITE_NORTH, SLICK_WILLY, RYUJI_TATSU) and
new candidate entries for the 7 without entries (TAIYO_KEA,
KAZUNARI_MURAKAMI, OSAMU_NISHIMURA, NAOFUMI_YAMAMOTO, STAN_HANSEN,
ARASHI, MINORU_TANAKA). Hase (COLD_FROST) is untouched — no WK model found.

Conventions (from the live file + locomotive template Stage 8):
- New model_source entries: {game, glb, attire, rig, rigged,
  measured_height_m, scale, status}. rig =
  '175-joint 2K26 universal (named retarget, fixed-Cody donor)'.
  measured_height_m = GLB bind-pose height (fk_check.py).
  scale = target_height_m / measured (target kept from the entry,
  or = measured for new entries).
- The old default becomes legacy_default (kept as a selectable alt
  by the generator) and the WK front model becomes default_model +
  ring1. Attires fill ring1/entrance1/ring2/entrance2 in quality
  order (WK2 front, then WK2 alts, then WK1, then the legacy KoC2).
  Models beyond the 4 attire slots stay in model_sources (library
  rows) but get no attire slot.
- New candidates: status 'candidate', canon_name null, faction
  'Roster Candidate', bio starts 'PROPOSAL — not canon until Mars
  approves.', no NEW_CANON row (canon only), no bannon_number.

Usage: build_wiring.py [model_sources.json] [out.json]
Defaults: model_sources_live.json -> model_sources_new.json (here).
Prints a wiring report.
"""
import json, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
RIG = '175-joint 2K26 universal (named retarget, fixed-Cody donor)'

# (glb repo path, local rigged file, measured height, attire label)
WK = {
    # Misawa (ZENITH) — WK1 only
    'misawa_wk1': ('assets/models/wk1/zenith/misawa_wk1.glb',
                   'wk1_rigged/wk1_005_all_b_rigged.glb', 1.855,
                   'Wrestle Kingdom'),
    # Arashi — WK1 only
    'arashi_wk1': ('assets/models/wk1/arashi/arashi_wk1.glb',
                   'wk1_rigged/wk1_005_all_rigged.glb', 1.901,
                   'Wrestle Kingdom'),
    # Nakanishi — WK2 front + WK2 alt + WK1 alt
    'nakanishi_wk2': ('assets/models/wk2/great_white_north/nakanishi_wk2.glb',
                      'wk2_rigged/wk2_003_rigged.glb', 1.902,
                      'Wrestle Kingdom 2'),
    'nakanishi_wk2b': ('assets/models/wk2/great_white_north/nakanishi_wk2_alt.glb',
                       'wk2_rigged/wk2_402_rigged.glb', 1.886,
                       'Wrestle Kingdom 2 (Alt)'),
    'nakanishi_wk1': ('assets/models/wk1/great_white_north/nakanishi_wk1.glb',
                      'wk1_rigged/wk1_003_all_rigged.glb', 1.886,
                      'Wrestle Kingdom'),
    # Inoue — WK2 x3
    'inoue_wk2': ('assets/models/wk2/slick_willy/inoue_wk2.glb',
                  'wk2_rigged/wk2_016_rigged.glb', 1.799,
                  'Wrestle Kingdom 2'),
    'inoue_wk2b': ('assets/models/wk2/slick_willy/inoue_wk2_alt.glb',
                   'wk2_rigged/wk2_058_rigged.glb', 1.870,
                   'Wrestle Kingdom 2 (Alt)'),
    'inoue_wk2c': ('assets/models/wk2/slick_willy/inoue_wk2_alt2.glb',
                   'wk2_rigged/wk2_058_c_rigged.glb', 1.870,
                   'Wrestle Kingdom 2 (Alt 2)'),
    # Tenryu — WK2 x2
    'tenryu_wk2': ('assets/models/wk2/ryuji_tatsu/tenryu_wk2.glb',
                   'wk2_rigged/wk2_031_c_rigged.glb', 1.905,
                   'Wrestle Kingdom 2'),
    'tenryu_wk2b': ('assets/models/wk2/ryuji_tatsu/tenryu_wk2_alt.glb',
                    'wk2_rigged/wk2_032_rigged.glb', 1.905,
                    'Wrestle Kingdom 2 (Alt)'),
    # Kea — WK2 x2
    'kea_wk2': ('assets/models/wk2/taiyo_kea/kea_wk2.glb',
                'wk2_rigged/wk2_022_rigged.glb', 1.843,
                'Wrestle Kingdom 2'),
    'kea_wk2b': ('assets/models/wk2/taiyo_kea/kea_wk2_alt.glb',
                 'wk2_rigged/wk2_022_c_rigged.glb', 1.843,
                 'Wrestle Kingdom 2 (Alt)'),
    # Murakami — WK2 x2
    'murakami_wk2': ('assets/models/wk2/kazunari_murakami/murakami_wk2.glb',
                     'wk2_rigged/wk2_037_rigged.glb', 1.857,
                     'Wrestle Kingdom 2'),
    'murakami_wk2b': ('assets/models/wk2/kazunari_murakami/murakami_wk2_alt.glb',
                      'wk2_rigged/wk2_038_rigged.glb', 1.857,
                      'Wrestle Kingdom 2 (Alt)'),
    # Nishimura — WK2 x4 + WK1 x2
    'nishimura_wk2': ('assets/models/wk2/osamu_nishimura/nishimura_wk2.glb',
                      'wk2_rigged/wk2_029_rigged.glb', 1.870,
                      'Wrestle Kingdom 2'),
    'nishimura_wk2b': ('assets/models/wk2/osamu_nishimura/nishimura_wk2_alt.glb',
                       'wk2_rigged/wk2_029_c_rigged.glb', 1.870,
                       'Wrestle Kingdom 2 (Alt)'),
    'nishimura_wk2c': ('assets/models/wk2/osamu_nishimura/nishimura_wk2_alt2.glb',
                       'wk2_rigged/wk2_059_rigged.glb', 1.834,
                       'Wrestle Kingdom 2 (Alt 2)'),
    'nishimura_wk2d': ('assets/models/wk2/osamu_nishimura/nishimura_wk2_alt3.glb',
                       'wk2_rigged/wk2_059_c_rigged.glb', 1.834,
                       'Wrestle Kingdom 2 (Alt 3)'),
    'nishimura_wk1a': ('assets/models/wk1/osamu_nishimura/nishimura_wk1.glb',
                       'wk1_rigged/wk1_002_088_rigged.glb', 1.934,
                       'Wrestle Kingdom'),
    'nishimura_wk1b': ('assets/models/wk1/osamu_nishimura/nishimura_wk1_alt.glb',
                       'wk1_rigged/wk1_006_094_rigged.glb', 1.934,
                       'Wrestle Kingdom (Alt)'),
    # Yamamoto — WK2 x2
    'yamamoto_wk2': ('assets/models/wk2/naofumi_yamamoto/yamamoto_wk2.glb',
                     'wk2_rigged/wk2_062_rigged.glb', 1.881,
                     'Wrestle Kingdom 2'),
    'yamamoto_wk2b': ('assets/models/wk2/naofumi_yamamoto/yamamoto_wk2_alt.glb',
                      'wk2_rigged/wk2_062_c_rigged.glb', 1.881,
                      'Wrestle Kingdom 2 (Alt)'),
    # Hansen — WK2 x2
    'hansen_wk2': ('assets/models/wk2/stan_hansen/hansen_wk2.glb',
                   'wk2_rigged/wk2_052_rigged.glb', 1.955,
                   'Wrestle Kingdom 2'),
    'hansen_wk2b': ('assets/models/wk2/stan_hansen/hansen_wk2_alt.glb',
                    'wk2_rigged/wk2_052_c_rigged.glb', 2.017,
                    'Wrestle Kingdom 2 (Alt)'),
    # Tanaka — WK2 x2 (l2: converted + rigged by (l), never wired)
    'tanaka_wk2': ('assets/models/wk2/minoru_tanaka/tanaka_wk2.glb',
                   'wk2_rigged/wk2_015_rigged.glb', 1.749,
                   'Wrestle Kingdom 2'),
    'tanaka_wk2b': ('assets/models/wk2/minoru_tanaka/tanaka_wk2_alt.glb',
                    'wk2_rigged/wk2_015_c_rigged.glb', 1.764,
                    'Wrestle Kingdom 2 (Alt)'),
}

# Existing entries: key -> (ordered WK model ids, front id).
# The front becomes default_model + ring1; the rest fill the other
# attire slots in order; the old default becomes legacy_default.
EXISTING = {
    'ZENITH': (['misawa_wk1'], 'misawa_wk1'),
    'GREAT_WHITE_NORTH': (['nakanishi_wk2', 'nakanishi_wk2b',
                           'nakanishi_wk1'], 'nakanishi_wk2'),
    'SLICK_WILLY': (['inoue_wk2', 'inoue_wk2b', 'inoue_wk2c'],
                    'inoue_wk2'),
    'RYUJI_TATSU': (['tenryu_wk2', 'tenryu_wk2b'], 'tenryu_wk2'),
}

# New candidates: key -> dict(name, label, archetype, bio, models
# in attire order, front id, target height = front measured height).
NEW = {
    'TAIYO_KEA': {
        'name': 'Taiyo Kea', 'label': 'Taiyo Kea',
        'archetype': 'powerhouse',
        'bio': ('PROPOSAL — not canon until Mars approves. Taiyo Kea — '
                'WWE 2K-era AJPW heavyweight (Hawaiian). Wrestle Kingdom 2 '
                'model (Yuke\'s PS2, 2007), converted + re-rigged onto the '
                '175-joint 2K26 universal rig. One of the 112 gap names; '
                'WK is his upgrade path (no newer model exists anywhere).'),
        'models': ['kea_wk2', 'kea_wk2b'], 'front': 'kea_wk2'},
    'KAZUNARI_MURAKAMI': {
        'name': 'Kazunari Murakami', 'label': 'Kazunari Murakami',
        'archetype': 'striker',
        'bio': ('PROPOSAL — not canon until Mars approves. Kazunari '
                'Murakami — AJPW/NOAH heavyweight, shoot-style striker. '
                'Wrestle Kingdom 2 model (Yuke\'s PS2, 2007), converted + '
                're-rigged onto the 175-joint 2K26 universal rig. One of '
                'the 112 gap names; WK is his upgrade path.'),
        'models': ['murakami_wk2', 'murakami_wk2b'],
        'front': 'murakami_wk2'},
    'OSAMU_NISHIMURA': {
        'name': 'Osamu Nishimura', 'label': 'Osamu Nishimura',
        'archetype': 'technician',
        'bio': ('PROPOSAL — not canon until Mars approves. Osamu Nishimura '
                '— NJPW/AJPW technical heavyweight. Wrestle Kingdom 1 + 2 '
                'models (Yuke\'s PS2), converted + re-rigged onto the '
                '175-joint 2K26 universal rig; WK2 is the front attire. '
                'One of the 112 gap names; WK is his upgrade path.'),
        'models': ['nishimura_wk2', 'nishimura_wk2b', 'nishimura_wk2c',
                   'nishimura_wk2d', 'nishimura_wk1a', 'nishimura_wk1b'],
        'front': 'nishimura_wk2'},
    'NAOFUMI_YAMAMOTO': {
        'name': 'Naofumi Yamamoto', 'label': 'Naofumi Yamamoto',
        'archetype': 'powerhouse',
        'bio': ('PROPOSAL — not canon until Mars approves. Naofumi '
                'Yamamoto — NJPW heavyweight. Wrestle Kingdom 2 model '
                '(Yuke\'s PS2, 2007), converted + re-rigged onto the '
                '175-joint 2K26 universal rig. One of the 112 gap names; '
                'WK is his upgrade path.'),
        'models': ['yamamoto_wk2', 'yamamoto_wk2b'],
        'front': 'yamamoto_wk2'},
    'STAN_HANSEN': {
        'name': 'Stan Hansen', 'label': 'Stan Hansen',
        'archetype': 'brawler',
        'bio': ('PROPOSAL — not canon until Mars approves. Stan Hansen — '
                'AJPW legend, the Lariat. Wrestle Kingdom 2 model '
                '(Yuke\'s PS2, 2007; Legend slot), converted + re-rigged '
                'onto the 175-joint 2K26 universal rig. One of the 112 '
                'gap names; WK is his upgrade path.'),
        'models': ['hansen_wk2', 'hansen_wk2b'], 'front': 'hansen_wk2'},
    'ARASHI': {
        'name': 'Arashi', 'label': 'Arashi',
        'archetype': 'powerhouse',
        'bio': ('PROPOSAL — not canon until Mars approves. Arashi — AJPW '
                'heavyweight (Isao Takagi). Wrestle Kingdom 1 model '
                '(Yuke\'s PS2, 2005), converted + re-rigged onto the '
                '175-joint 2K26 universal rig. Identified by elimination '
                'from the WK1 AJPW set (Mutoh/Kojima/Muta/Hayashi all '
                'accounted for elsewhere) + the All Japan shirt in the '
                'render. One of the 112 gap names; WK is his upgrade path.'),
        'models': ['arashi_wk1'], 'front': 'arashi_wk1'},
    'MINORU_TANAKA': {
        'name': 'Minoru Tanaka', 'label': 'Minoru Tanaka',
        'archetype': 'technician',
        'bio': ('PROPOSAL — not canon until Mars approves. Minoru Tanaka '
                '— NJPW junior heavyweight, technical wrestler. Wrestle '
                'Kingdom 2 model (Yuke\'s PS2, 2007), converted + '
                're-rigged onto the 175-joint 2K26 universal rig. One of '
                'the 112 gap names; WK is his upgrade path.'),
        'models': ['tanaka_wk2', 'tanaka_wk2b'], 'front': 'tanaka_wk2'},
}

SLOTS = ['ring1', 'entrance1', 'ring2', 'entrance2']


def model_entry(wk_id, target_h):
    glb, _local, measured, label = WK[wk_id]
    game = ('Wrestle Kingdom 2 (Yuke\'s PS2, 2007)' if '_wk2' in wk_id
            else 'Wrestle Kingdom (Yuke\'s PS2, 2005)')
    return {'game': game, 'glb': glb, 'attire': label, 'rig': RIG,
            'rigged': True, 'measured_height_m': measured,
            'scale': round(target_h / measured, 4), 'status': 'rigged'}


def main():
    src = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
        HERE, 'model_sources_live.json')
    out = sys.argv[2] if len(sys.argv) > 2 else os.path.join(
        HERE, 'model_sources_new.json')
    d = json.load(open(src))
    chars = {c['key']: c for c in d['characters']}
    report = []
    # --- existing entries ---
    for key, (model_ids, front_id) in EXISTING.items():
        c = chars[key]
        old_default = c.get('default_model')
        target_h = c.get('target_height_m')
        # add WK model_sources FIRST (front first), keep existing ones
        new_ms = [model_entry(mid, target_h) for mid in model_ids]
        c['model_sources'] = new_ms + c.get('model_sources', [])
        # legacy default = old default as a {glb, label} dict (the
        # generator's alt_entries reads leg['glb']; KIKO precedent:
        # the label matches the slotted old-default attire's label,
        # and the generator dedupes it against the slot).
        old_label = (c.get('attires', {}).get('ring1', {})
                     .get('label', 'Legacy'))
        if old_default:
            c['legacy_default'] = {'glb': old_default,
                                   'label': old_label}
        front_glb = WK[front_id][0]
        c['default_model'] = front_glb
        # attires: WK models in order, then the old default in the
        # remaining slot (if any slot is free)
        attires = {}
        slots = list(SLOTS)
        for mid in model_ids:
            if not slots:
                break
            slot = slots.pop(0)
            attires[slot] = {'glb': WK[mid][0], 'label': WK[mid][3]}
        if old_default and slots:
            attires[slots.pop(0)] = {'glb': old_default,
                                     'label': old_label}
        c['attires'] = attires
        report.append(f'{key}: +{len(model_ids)} WK models, default -> '
                      f'{front_glb}, legacy={old_default}')
    # --- new candidates ---
    for key, spec in NEW.items():
        assert key not in chars, f'{key} already exists!'
        front_glb, _l, front_h, _lb = WK[spec['front']]
        target_h = front_h  # scale 1.0; measured from the WK GLB
        ms = [model_entry(mid, target_h) for mid in spec['models']]
        attires = {}
        for slot, mid in zip(SLOTS, spec['models']):
            attires[slot] = {'glb': WK[mid][0], 'label': WK[mid][3]}
        entry = {
            'faction': 'Roster Candidate', 'status': 'candidate',
            'canon_name': None, 'numerology': None, 'astrology': None,
            'legacy_default': None, 'key': key, 'name': spec['name'],
            'label': spec['label'], 'archetype': spec['archetype'],
            'bio': spec['bio'], 'target_height_m': target_h,
            'target_height_source': ('measured from the WK GLB itself '
                                     '(bind pose)'),
            'model_sources': ms, 'attires': attires,
            'default_model': front_glb, 'parts': [],
            'proc': {'col': 2236962, 'accent': 16099611,
                     'skin': 9260820, 'attire': 'TRUNKS',
                     'hair': 'SHORT',
                     'body': {'fat': 0.15, 'musc': 0.7}},
        }
        d['characters'].append(entry)
        report.append(f'{key}: NEW candidate, {len(ms)} WK models, '
                      f'default -> {front_glb}')
    json.dump(d, open(out, 'w'), indent=1, ensure_ascii=False)
    print(f'wrote {out}: {len(d["characters"])} characters '
          f'(was {len(chars)})')
    for line in report:
        print(' ', line)
    # verify every referenced local GLB exists
    missing = []
    for wk_id, (_g, local, _h, _l) in WK.items():
        if not os.path.exists(os.path.join(HERE, local)):
            missing.append((wk_id, local))
    if missing:
        print('MISSING local GLBs:')
        for wk_id, local in missing:
            print('  ', wk_id, local)
    else:
        print(f'all {len(WK)} local rigged GLBs present')


if __name__ == '__main__':
    main()
