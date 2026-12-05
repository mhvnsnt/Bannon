#!/usr/bin/env python3
"""PS-1: bounded brute-force — FNV-1a-64 of candidate morph-target names/paths."""
import json, itertools

WD = '/home/hatch/workspace/bannon-working-game/part-swap/ps1-decode'
targets = json.load(open(f'{WD}/hash_targets.json'))['targets']
tset = set(targets)

MASK = (1 << 64) - 1; OFF = 0xcbf29ce484222325; PRIME = 0x100000001b3
def fnv(b):
    h = OFF
    for x in b: h = ((h ^ x) * PRIME) & MASK
    return h

regions = ['Arms', 'Arms_Lower', 'Arms_Upper', 'Back', 'Buttocks', 'Chest',
           'Legs', 'Legs_Lower', 'Legs_Upper', 'Neck', 'Shoulders', 'Stomach']
dna = {'Arms': 'arms', 'Arms_Lower': 'forearms', 'Arms_Upper': 'arms',
       'Back': None, 'Buttocks': 'glutes', 'Chest': 'chest', 'Legs': 'thighs',
       'Legs_Lower': 'calves', 'Legs_Upper': 'thighs', 'Neck': 'neck',
       'Shoulders': 'shoulders', 'Stomach': 'waist'}

cands = set()
for r in regions:
    rl = r.lower()
    dk = dna[r]
    # bare names
    for base in [r, rl, r.upper()]:
        cands.add(base)
        for j in list(range(10)) + [0, 10000]:
            cands.add(f'{base}_{j}')
            cands.add(f'{base}_{j:05d}')
        cands.add(f'{base}_Size'); cands.add(f'{base}_size'); cands.add(f'{base}Size')
        cands.add(f'Body_{base}'); cands.add(f'body_{base.lower()}')
        cands.add(f'FullBody_{base}'); cands.add(f'fullbody_{base.lower()}')
        cands.add(f'Morph_{base}'); cands.add(f'morph_{base.lower()}')
        cands.add(f'BodyMorph_{base}'); cands.add(f'Body_Morph_{base}')
        cands.add(f'{base}_00000'); cands.add(f'{base}_10000')
        cands.add(f'{base}_Morph'); cands.add(f'{base}_morph')
    if dk:
        cands.add(dk); cands.add(f'{dk}_size'); cands.add(f'{dk}Size')
        cands.add(f'Body_{dk}'); cands.add(dk.capitalize())
    # paths
    for folder in ['cas/body_morph', 'cas/bodymorph', 'cas/body_morphs',
                   'cas/morph', 'cas/bodymorphs', 'characters/bodymorph',
                   'cas/body', 'cas']:
        for ext in ['jsfb', 'mcd', 'morph', 'msh', 'dat', 'bin', 'mtls', '']:
            e = f'.{ext}' if ext else ''
            for j in list(range(10)):
                cands.add(f'{folder}/{r}/{r}_{j:05d}{e}')
                cands.add(f'{folder}/{r}/{r}_{j}{e}')
                cands.add(f'{folder}/{r}/{r}_{j:02d}{e}')
            for v in ['00000', '10000']:
                cands.add(f'{folder}/{r}/{r}_{v}{e}')
                for j in range(10):
                    cands.add(f'{folder}/{r}/{r}_{v}_{j}{e}')
                    cands.add(f'{folder}/{r}/{r}_{v}_{j:02d}{e}')
            cands.add(f'{folder}/{r}{e}')
            cands.add(f'{folder}/{r}/{r}{e}')
# BodyMorphTypes candidates
for i in range(20):
    for base in ['bodymorphtype', 'body_morph_type', 'morph_type', 'morphtype',
                 'bodytype', 'body_type', 'BodyMorphType', 'BodyMorphTypes']:
        cands.add(f'{base}_{i}'); cands.add(f'{base}{i}')
        cands.add(f'cas/body_morph/{base}_{i}.jsfb')
        cands.add(f'cas/body_morph/bodymorphtypes_{i}.jsfb')
# generic
for s in ['bodymorph', 'body_morph', 'bodymorphtypes', 'body_morph_types',
          'fullbody_blend', 'fullbodyblend', 'body_blend', 'casbodyadjustments',
          'cas_body_adjustments', 'morph', 'morphs']:
    cands.add(s)

print(f"candidates: {len(cands)}")
hits = []
for s in sorted(cands):
    for form in (s, s.lower()):
        h = f'{fnv(form.encode()):016x}'
        if h in tset:
            hits.append((s, form, h, targets[h]))
print(f"hits: {len(hits)}")
for h in hits:
    print("  ", h)
