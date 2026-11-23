#!/usr/bin/env python3
"""build_rest.py — per-rig Bannon REST poses (true-proportions retarget).

The Bannon REST (VPW2 v1.2 / KoC2 v1, identical segment lengths) defines
the clip proportions: leg 0.838 / arm 0.736 / torso 0.785. The rigs differ
wildly per body part (Mixamo leg +14%, arm -36%, torso -34%; 2K leg +10%,
arm -24%, torso -11%; GTA leg -2%, arm -28%, torso -15%), so no uniform
scale fixes the render squash — the clip must be re-proportioned per rig.

Method: walk the Bannon hierarchy from the pelvis, scaling each segment's
LENGTH to the rig's geometry length (head-to-child-head, measured in
rig_measurements.json) while keeping the Bannon REST's segment DIRECTION.
Directions are what the FK base-dir computation uses (normalized), so the
re-proportioned FK produces the same POSE in the rig's proportions.
  * limbs: per-segment scaling (thigh, shin, upper arm, forearm, palm,
    finger, sole, toe each matched exactly — the knee/elbow land exactly).
  * spine: UNIFORM scaling (one factor = rig torso total / clip torso
    total) — the per-segment correspondence is unclear for GTA's 4 spine
    bones; the total matches and the head lands correctly.
  * hips/shoulders: lateral offsets scaled to the rig's hip/shoulder
    half-widths (Bannon REST hips are far wider than any rig: 0.175 vs
    0.096-0.110).
  * pelvis height: the whole REST is shifted so the feet sit at y=0.05
    (the Bannon REST foot height) — the pelvis rises to the rig's
    standing height automatically (Mixamo ~1.09, 2K ~1.06, GTA ~0.96).
New joints (no-bone-limiting extension): fiL/fiR continue the hand
direction by the rig's finger length; toL/toR go forward (+X) and
slightly down from the sole by the rig's foot length.

Outputs: rest_bannon.json (original, reference), rest_mixamo.json,
rest_2k26.json, rest_gta.json — each a {joint: [x, y, z]} dict in clip
space (+X forward, +Y up, +Z left), loadable by the v1.3/v1.2 converters
via --rest.
"""
import json
import math
import os

HERE = os.path.dirname(os.path.abspath(__file__))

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

# (child, parent) hierarchy for the walk (parents before children).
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
    ('faTwL', 'elL'), ('faTwR', 'elR'),  # after wr: placed by fraction
    ('haL', 'wrL'), ('haR', 'wrR'),
]

# Rig geometry (head-to-child-head, from rig_measurements.json).
# spine_factor = rig torso total (pelvis->head center) / clip 0.785.
# hip/shoulder ratios scale the lateral offsets to the rig's widths.
RIGS = {
    'mixamo': {
        'thigh': 0.474, 'shin': 0.485, 'upperarm': 0.234, 'forearm': 0.234,
        'palm': 0.079, 'finger': 0.079, 'sole': 0.07, 'toe': 0.37,
        'spine_factor': 0.803, 'hip_ratio': 0.629, 'sh_ratio': 0.90,
    },
    '2k26': {
        'thigh': 0.436, 'shin': 0.485, 'upperarm': 0.282, 'forearm': 0.281,
        'palm': 0.094, 'finger': 0.094, 'sole': 0.07, 'toe': 0.26,
        'spine_factor': 1.027, 'hip_ratio': 0.611, 'sh_ratio': 0.741,
    },
    'gta': {
        'thigh': 0.407, 'shin': 0.413, 'upperarm': 0.274, 'forearm': 0.259,
        'palm': 0.113, 'finger': 0.113, 'sole': 0.07, 'toe': 0.28,
        'spine_factor': 0.990, 'hip_ratio': 0.549, 'sh_ratio': 0.909,
    },
}

# Which rig length each tree segment takes ('spine' = uniform factor,
# 'hip'/'sh' = width ratio, None = keep the Bannon length).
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
    'faTwL': None, 'faTwR': None,  # mid-forearm marker: keep Bannon dir/len ratio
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
    """Build the per-rig REST by walking the tree with rig lengths."""
    spec = RIGS[rig]
    out = {'pelvis': list(REST_BANNON['pelvis'])}
    for child, parent in TREE:
        d = norm(sub(REST_BANNON[child], REST_BANNON[parent]))
        kind = SEG_LEN[child]
        if kind == 'spine':
            L = seg_len(REST_BANNON[child], REST_BANNON[parent]) \
                * spec['spine_factor']
        elif kind == 'hip':
            L = seg_len(REST_BANNON[child], REST_BANNON[parent]) \
                * spec['hip_ratio']
        elif kind == 'sh':
            L = seg_len(REST_BANNON[child], REST_BANNON[parent]) \
                * spec['sh_ratio']
        elif kind is None:
            # faTw sits mid-forearm: place it at the same fraction along
            # the (new) elbow->wrist segment as in the Bannon REST.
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
    # new joints: fingers continue the hand direction; toes go forward/down
    for s in ('L', 'R'):
        hd = norm(sub(out[f'ha{s}'], out[f'wr{s}']))
        out[f'fi{s}'] = [out[f'ha{s}'][i] + hd[i] * spec['finger']
                         for i in range(3)]
        td = norm([1.0, -0.08, 0.0])
        out[f'to{s}'] = [out[f'ft{s}'][i] + td[i] * spec['toe']
                         for i in range(3)]
    # shift so the feet sit at y=0.05 (Bannon REST foot height)
    dy = 0.05 - min(out['ftL'][1], out['ftR'][1])
    for j in out:
        out[j][1] += dy
    return {j: [round(v, 4) for v in p] for j, p in out.items()}


def main():
    # reference: the original Bannon REST + the new joints at Bannon lengths
    ref = {j: list(p) for j, p in REST_BANNON.items()}
    for s in ('L', 'R'):
        hd = norm(sub(ref[f'ha{s}'], ref[f'wr{s}']))
        ref[f'fi{s}'] = [round(ref[f'ha{s}'][i] + hd[i] * 0.09, 4)
                         for i in range(3)]
        td = norm([1.0, -0.08, 0.0])
        ref[f'to{s}'] = [round(ref[f'ft{s}'][i] + td[i] * 0.10, 4)
                         for i in range(3)]
    with open(os.path.join(HERE, 'rest_bannon.json'), 'w') as f:
        json.dump(ref, f, indent=1)
    for rig in RIGS:
        rest = build(rig)
        with open(os.path.join(HERE, f'rest_{rig}.json'), 'w') as f:
            json.dump(rest, f, indent=1)
        # report the key lengths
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
        print(f"{rig}: pelvis y={rest['pelvis'][1]:.3f} head y={rest['head'][1]:.3f} "
              f"leg={leg:.3f} arm={arm:.3f} torso={torso:.3f} "
              f"sh_halfwidth={rest['shL'][2]:.3f} hip_halfwidth={rest['hipL'][2]:.3f} "
              f"foot_y={rest['ftL'][1]:.3f} toe={[round(v,3) for v in rest['toL']]}")
    print("wrote rest_bannon.json + rest_mixamo.json + rest_2k26.json + rest_gta.json")


if __name__ == '__main__':
    main()
