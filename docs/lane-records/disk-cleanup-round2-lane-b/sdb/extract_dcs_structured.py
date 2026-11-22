import json, glob, os

orion = json.load(open('inputs/sdb/ENG_Orion.strings.json'))
eng = json.load(open('inputs/sdb/ENG.strings.json'))
orion_ids = set(int(k) for k in orion.keys())
eng_ids = set(int(k) for k in eng.keys())

files = sorted(glob.glob('/home/hatch/workspace/bannon-decrypted/island-jsfb/decoded/**/*DCS*.jsfb.json', recursive=True))
print('DCS files:', len(files))
rows = []
skipped = []
for fp in files:
    try:
        d = json.load(open(fp))
    except Exception as e:
        skipped.append((fp, str(e))); continue
    try:
        recs = d['root']['fields']['f0']['table']['fields']['f0']['vecTables']['records']
    except KeyError:
        skipped.append((fp, 'no records path')); continue
    for r in recs:
        f = r.get('fields', {})
        f4 = f.get('f4', {}).get('table', {})
        f12 = f4.get('fields', {}).get('f12', {}).get('table', {})
        f12f = f12.get('fields', {})
        play = f12f.get('f4', {}).get('str')
        if not play or not play.startswith('Play_'):
            continue
        f3 = f12f.get('f3', {}).get('u32')
        f0t = f12f.get('f0', {}).get('table', {}).get('fields', {})
        spk = f0t.get('f0', {}).get('u16')
        rows.append({'file': os.path.basename(fp), 'play': play, 'f3': f3, 'speaker': spk,
                     'f0f2': f0t.get('f2', {}).get('hex'), 'f0f3': f0t.get('f3', {}).get('hex'),
                     'f0f10': f0t.get('f10', {}).get('hex'), 'rec_f0': f.get('f0', {}).get('u32')})
print('skipped files:', len(skipped), skipped[:5])
print('Play_ rows:', len(rows))
print('files with rows:', len(set(r['file'] for r in rows)))
with_f3 = [r for r in rows if r['f3'] is not None]
print('with f3:', len(with_f3), '| in Orion:', sum(1 for r in with_f3 if r['f3'] in orion_ids),
      '| in ENG:', sum(1 for r in with_f3 if r['f3'] in eng_ids))
print('distinct f3:', len(set(r['f3'] for r in with_f3)))
# resolve dialogue
for r in rows:
    if r['f3'] is not None:
        if str(r['f3']) in orion:
            r['dialogue'] = orion[str(r['f3'])]
            r['dialogue_source'] = 'ENG_Orion'
        elif str(r['f3']) in eng:
            r['dialogue'] = eng[str(r['f3'])]
            r['dialogue_source'] = 'ENG'
print('resolved:', sum(1 for r in rows if 'dialogue' in r))
print('distinct dialogue texts:', len(set(r['dialogue'] for r in rows if 'dialogue' in r)))
json.dump(rows, open('dcs_dialogue_resolved.json', 'w'))
# compare with old extraction
old = json.load(open('dcs_play_rows.json'))
old_keys = set((r['file'], r['play']) for r in old)
new_keys = set((r['file'], r['play']) for r in rows)
print('new pairs vs old:', len(new_keys - old_keys), '| lost:', len(old_keys - new_keys))
