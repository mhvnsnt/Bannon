#!/usr/bin/env python3
"""build_rest.py (Part B copy) — RESTs for the NATIVE rigs.

Same method as the previous lane (Bannon REST directions + rig segment
lengths, feet shifted to y=0.05), with two corrections from the Part B
measurements (see evidence/joints_*.json):
  * spine: PER-SEGMENT lengths (5 values per rig) instead of one uniform
    factor — the previous lane's uniform spine left the segment ratios
    at 1.36/0.61/1.15 (their own "refinement owed" note). The per-segment
    values come from the source models' bone heads.
  * sole/toe/palm/finger: measured per model (Mixamo sole 0.121, not the
    0.07 the previous lane assumed; 2K26 toe 0.306 / finger 0.119 from
    the mesh extents; GTA palm/finger averaged over the asymmetric hands
    — Ronye's right fingers are genuinely shorter/curled in the source).
Rigs:
  vpw2       — Bannon/Viper shared Mixamo skeleton (video 3 pair)
  koc2_2k26  — Neville, 2K26 rig (video 4 attacker)
  koc2_gta   — Ronye, GTA rig (video 4 receiver)
Outputs: part-b/rest_vpw2.json, rest_koc2_2k26.json, rest_koc2_gta.json
(clip space: +X forward, +Y up, +Z left), loadable by the converters
via --rest.
"""
import json
import math
import os

HERE = os.path.dirname(os.path.abspath(__file__))
PARTB = os.path.dirname(HERE)

# Bannon REST (vpw2_to_bannon_v12.py, verbatim).
REST_BANNON = {
    'pelvis':   [0,    0.90, 0],
    'spineLow': [0,    1.05, 0],
    'spineMid': [0.04, 1.22, 0],
    'chest':    [0,    1.30, 0],
    'neck':     [0.01, 1.49, 0],
    'head':     [0,    1.67, 0],
    'clavL':    [0.02, 1.33, 0.13],  'clavR':    [0.02, 1.33, -0.13],
    'scapL':    [-0.04, 1.28, 0.22], 'scapR':    [-0.04, 1.28, -0.22],
    'shL': [0.04, 1.36, 0.22],  'shR': [0.04, 1.36, -0.22],
    'elL': [0.14, 1.024, 0.232], 'elR': [0.14, 0.968, -0.232],
    'faTwL': [0.224, 0.87, 0.204], 'faTwR': [0.224, 0.842, -0.204],
    'wrL': [0.28, 0.758, 0.162], 'wrR': [0.28, 0.758, -0.162],
    'haL': [0.308, 0.688, 0.148], 'haR': [0.308, 0.688, -0.148],
    'hipL': [0, 0.885, 0.175], 'hipR': [0, 0.885, -0.175],
    'knL': [0.04, 0.46, 0.16], 'knR': [0.04, 0.46, -0.16],
    'ankL': [0.06, 0.12, 0.17], 'ankR': [0.06, 0.12, -0.17],
    'ftL': [0.06, 0.05, 0.17], 'ftR': [0.06, 0.05, -0.17],
}

TREE = [
    ('spineLow', 'pelvis'), ('hipL', 'pelvis'), ('hipR', 'pelvis'),
    ('spineMid', 'spineLow'), ('chest', 'spineMid'),
    ('knL', 'hipL'), ('knR', 'hipR'),
    ('neck', 'chest'), ('clavL', 'chest'), ('clavR', 'chest'),
    ('scapL', 'chest'), ('scapR', 'chest'),
    ('shL', 'chest'), ('shR', 'chest'),
    ('head', 'neck'),
    ('elL', 'shL'), ('elR', 'shR'),
    ('ankL', 'knL'), ('ankR', 'knR'),
    ('ftL', 'ankL'), ('ftR', 'ankR'),
    ('wrL', 'elL'), ('wrR', 'elR'),
    ('faTwL', 'elL'), ('faTwR', 'elR'),
    ('haL', 'wrL'), ('haR', 'wrR'),
]

# Native rig geometry, measured from the source GLBs
# (evidence/joints_*.json). spine = [pelvis->spineLow, spineLow->
# spineMid, spineMid->chest, chest->neck, neck->head].
RIGS = {
    'vpw2': {
        'thigh': 0.4745, 'shin': 0.4856, 'upperarm': 0.2343,
        'forearm': 0.2337, 'palm': 0.0789, 'finger': 0.0789,
        'sole': 0.1212, 'toe': 0.2319,
        'spine': [0.0884, 0.1031, 0.1184, 0.1330, 0.0767],
        'hip_ratio': 0.630, 'sh_ratio': 0.901,
    },
    'koc2_2k26': {
        'thigh': 0.4365, 'shin': 0.4848, 'upperarm': 0.2820,
        'forearm': 0.2810, 'palm': 0.1187, 'finger': 0.1187,
        'sole': 0.0653, 'toe': 0.3055,
        'spine': [0.0654, 0.1349, 0.1349, 0.2259, 0.1354],
        'hip_ratio': 0.611, 'sh_ratio': 0.742,
    },
    'koc2_gta': {
        'thigh': 0.4065, 'shin': 0.4130, 'upperarm': 0.2742,
        'forearm': 0.2592, 'palm': 0.0907, 'finger': 0.0907,
        'sole': 0.0975, 'toe': 0.2273,
        'spine': [0.0212, 0.1706, 0.1129, 0.2485, 0.1131],
        'hip_ratio': 0.549, 'sh_ratio': 0.907,
    },
}

SPINE_IDX = {'spineLow': 0, 'spineMid': 1, 'chest': 2, 'neck': 3,
             'head': 4}

SEG_LEN = {
    'spineLow': 'spine', 'spineMid': 'spine', 'chest': 'spine',
    'neck': 'spine', 'head': 'spine',
    'hipL': 'hip', 'hipR': 'hip',
    'knL': 'thigh', 'knR': 'thigh',
    'ankL': 'shin', 'ankR': 'shin',
    'ftL': 'sole', 'ftR': 'sole',
    'clavL': 'sh', 'clavR': 'sh', 'scapL': 'sh', 'scapR': 'sh',
    'shL': 'sh', 'shR': 'sh',
    'elL': 'upperarm', 'elR': 'upperarm',
    'faTwL': None, 'faTwR': None,
    'wrL': 'forearm', 'wrR': 'forearm',
    'haL': 'palm', 'haR': 'palm',
}


def sub(a, b):
    return [a[i] - b[i] for i in range(3)]


def norm(v):
    n = math.sqrt(sum(x * x for x in v))
    return [x / n for x in v] if n > 1e-9 else [0.0, 0.0, 0.0]


def seg_len(a, b):
    return math.dist(a, b)


def build(rig):
    spec = RIGS[rig]
    out = {'pelvis': list(REST_BANNON['pelvis'])}
    for child, parent in TREE:
        d = norm(sub(REST_BANNON[child], REST_BANNON[parent]))
        kind = SEG_LEN[child]
        if kind == 'spine':
            L = spec['spine'][SPINE_IDX[child]]
        elif kind == 'hip':
            L = seg_len(REST_BANNON[child], REST_BANNON[parent]) \
                * spec['hip_ratio']
        elif kind == 'sh':
            L = seg_len(REST_BANNON[child], REST_BANNON[parent]) \
                * spec['sh_ratio']
        elif kind is None:
            el = out['elL' if child == 'faTwL' else 'elR']
            wr = out['wrL' if child == 'faTwL' else 'wrR']
            b_el = REST_BANNON['elL' if child == 'faTwL' else 'elR']
            b_wr = REST_BANNON['wrL' if child == 'faTwL' else 'wrR']
            b_ft = REST_BANNON[child]
            t = seg_len(b_el, b_ft) / seg_len(b_el, b_wr)
            out[child] = [el[i] + t * (wr[i] - el[i]) for i in range(3)]
            continue
        else:
            L = spec[kind]
        out[child] = [out[parent][i] + d[i] * L for i in range(3)]
    for s in ('L', 'R'):
        hd = norm(sub(out[f'ha{s}'], out[f'wr{s}']))
        out[f'fi{s}'] = [out[f'ha{s}'][i] + hd[i] * spec['finger']
                         for i in range(3)]
        td = norm([1.0, -0.08, 0.0])
        out[f'to{s}'] = [out[f'ft{s}'][i] + td[i] * spec['toe']
                         for i in range(3)]
    dy = 0.05 - min(out['ftL'][1], out['ftR'][1])
    for j in out:
        out[j][1] += dy
    return {j: [round(v, 4) for v in p] for j, p in out.items()}


def main():
    for rig in RIGS:
        rest = build(rig)
        with open(os.path.join(PARTB, f'rest_{rig}.json'), 'w') as f:
            json.dump(rest, f, indent=1)
        leg = (seg_len(rest['hipL'], rest['knL'])
               + seg_len(rest['knL'], rest['ankL'])
               + seg_len(rest['ankL'], rest['ftL']))
        arm = (seg_len(rest['shL'], rest['elL'])
               + seg_len(rest['elL'], rest['wrL'])
               + seg_len(rest['wrL'], rest['haL'])
               + seg_len(rest['haL'], rest['fiL']))
        torso = sum(seg_len(rest[a], rest[b]) for a, b in
                    [('pelvis', 'spineLow'), ('spineLow', 'spineMid'),
                     ('spineMid', 'chest'), ('chest', 'neck'),
                     ('neck', 'head')])
        sp = [round(seg_len(rest[a], rest[b]), 3) for a, b in
              [('pelvis', 'spineLow'), ('spineLow', 'spineMid'),
               ('spineMid', 'chest'), ('chest', 'neck'), ('neck', 'head')]]
        print(f"{rig}: pelvis y={rest['pelvis'][1]:.3f} "
              f"head y={rest['head'][1]:.3f} leg={leg:.3f} arm={arm:.3f} "
              f"torso={torso:.3f} spine={sp} "
              f"sh_hw={rest['shL'][2]:.3f} hip_hw={rest['hipL'][2]:.3f} "
              f"foot_y={rest['ftL'][1]:.3f}")
    print("wrote part-b/rest_vpw2.json + rest_koc2_2k26.json + "
          "rest_koc2_gta.json")


if __name__ == '__main__':
    main()
