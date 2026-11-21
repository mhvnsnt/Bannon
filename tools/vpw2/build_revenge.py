#!/usr/bin/env python3
"""Build the 2 Revenge hidden-25 wrestlers (Raven, Giant) into textured OBJs.

Data from tools/parse_revenge.py + the mask-list walk (HeadDefs @ 0x33744)
+ the VPW docs archive (defaultcos.txt + cosdump.txt + screenshots):
- Raven: def 14 (mask), ID2 2C -> set 42, costume 39, BT27 (models
  0x04C2-0x04D1 + pelvis/thighs 0x04E6-0x04E8, NON-contiguous), 6'1" (185 cm).
  Costume 39 = dark red top + blue jeans (verified textures).
  CORRECTION 2026-11-20: costume 3 was WRONG (that's Zbyszko's set 14).
  The default-costume SETS are ID2-ordered with Wrath (2A) skipped (he
  points at the fallback set 73), so Raven (2C) = set 42, not set 43.
- Giant: def 1 (mask), ID2 02 -> set 1, costume 4, BT49 (models
  0x051E-0x052E, contiguous), 7'4" (224 cm). Costume 4 = BLACK SINGLET
  (chest 0x0578 black + skin scoop-neck oval, stomach 0x0584 black,
  pelvis 0x0590 black, SKIN arms/legs) — matches BOTH intro screenshots
  in the VPW archive (big_giant_intro.png, big_giant_intro2.png) and is
  the ONLY black-torso costume in the game with skin arms+legs (verified
  by scanning all 147 costumes' limb textures). CORRECTION 2026-11-20:
  costume 1 (red shirt) was WRONG, and costume 2 (first fix attempt) was
  a BLACK BUSINESS SUIT with a tie, not a singlet — the default-costume
  numbers are PER-WRESTLER indices (Sting and Giant both list "costume
  1" but wear different outfits), so the global table index cannot be
  used directly; the screenshots + the all-costume texture scan are the
  ground truth. Costume 5 (BT50, shirtless + white trunks) is his other
  look from giantmatch.png — an alternate attire, not the default.
Body def order (17 models): pelvis, stomach, chest, L shin, L thigh, L foot,
L palm, L fingers, L forearm, L upperarm, R shin, R thigh, R foot, R forearm,
R palm, R fingers, R upperarm.
Mask def: neck_model + neck_tex, head_model (=face) + head_tex,
extra_model (=hair shell) + extra_tex.
Revenge has NO separate ring-attire meshes: the trunks/tights ARE the pelvis
texture (verified: Raven jeans, Giant black singlet).

Assembly reuses the VPW2 chain math (assemble.py): endpoint-chained Y,
right-side parts shifted X by -15 (verified symmetric for Revenge bounds).

Usage: build_revenge.py [raven|giant]   (default: both)
Output: revenge/assembled/<name>.obj + .mtl
"""
import os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from assemble import read_obj, bounds, write_obj_mtl

ROOT = '/home/hatch/workspace/vpw2-hidden25-renders'
MODELS = os.path.join(ROOT, 'revenge', 'models')
TEX = os.path.join(ROOT, 'revenge', 'textures')
OUT = os.path.join(ROOT, 'revenge', 'assembled')
os.makedirs(OUT, exist_ok=True)

# (bt models: explicit 17-fid list in slot order, or bt base fid if contiguous)
WRESTLERS = {
    'raven': dict(
        # BT27, NON-contiguous: pelvis/thighs come from 0x04E6-0x04E8
        models=[0x04E6, 0x04C2, 0x04C3, 0x04C4, 0x04E7, 0x04C6, 0x04C7,
                0x04C8, 0x04C9, 0x04CA, 0x04CB, 0x04E8, 0x04CD, 0x04CE,
                0x04CF, 0x04D0, 0x04D1],
        height=185,
        neck=0x0AE4, face=0x0AE7, hair=0x0AE1,
        tex=dict(
            pelvis='tex_0822_pal_0821.png', stomach='tex_06B6_pal_06B5.png',
            chest='tex_0680_pal_067F.png',
            l_boot='tex_0726_pal_0725.png', l_leg='tex_08EC_pal_08EB.png',
            l_foot='tex_0966_pal_0965.png', l_palm='tex_0884_pal_0883.png',
            l_fingers='tex_089C_pal_089B.png', l_forearm='tex_06E8_pal_06E7.png',
            l_uarm='tex_06DC_pal_06DB.png',
            r_boot='tex_0726_pal_0725.png', r_leg='tex_08EC_pal_08EB.png',
            r_foot='tex_0966_pal_0965.png', r_palm='tex_0884_pal_0883.png',
            r_fingers='tex_089C_pal_089B.png', r_forearm='tex_0A3C_pal_0A3B.png',
            r_uarm='tex_0A3A_pal_0A39.png',
            neck='tex_0AE5_pal_0AE3.png', face='tex_0AE8_pal_0AE6.png',
            hair='tex_0AE2_pal_0AE0.png'),
    ),
    'giant': dict(
        bt=0x051E, height=224,
        neck=0x0A81, face=0x0A84, hair=0x0A7E,
        tex=dict(
            pelvis='tex_0590_pal_058F.png', stomach='tex_0584_pal_0583.png',
            chest='tex_0578_pal_0577.png',
            l_boot='tex_05C8_pal_05C7.png', l_leg='tex_05BC_pal_05BB.png',
            l_foot='tex_05D2_pal_05D1.png', l_palm='tex_05B2_pal_05B1.png',
            l_fingers='tex_05B6_pal_05B5.png', l_forearm='tex_05A8_pal_05A7.png',
            l_uarm='tex_059C_pal_059B.png',
            r_boot='tex_05C8_pal_05C7.png', r_leg='tex_05BC_pal_05BB.png',
            r_foot='tex_05D2_pal_05D1.png', r_palm='tex_05B2_pal_05B1.png',
            r_fingers='tex_05B6_pal_05B5.png', r_forearm='tex_05A8_pal_05A7.png',
            r_uarm='tex_059C_pal_059B.png',
            neck='tex_0A82_pal_0A80.png', face='tex_0A85_pal_0A83.png',
            hair='tex_0A7F_pal_0A7D.png'),
    ),
}

# BodyModelDef slot order -> part name
SLOTS = ['pelvis', 'stomach', 'chest', 'l_shin', 'l_thigh', 'l_foot',
         'l_hand', 'l_fingers', 'l_forearm', 'l_upperarm',
         'r_shin', 'r_thigh', 'r_foot', 'r_forearm', 'r_hand', 'r_fingers',
         'r_upperarm']


def load(fid):
    # extractor sorts by DB label into subdirs; search them all
    for sub in ('unlabeled', 'face', 'neck', 'head', 'belt', 'ring_post',
                'turnbuckle_links'):
        p = os.path.join(MODELS, sub, f'model_{fid:04X}.obj')
        if os.path.exists(p):
            return read_obj(p)
    raise FileNotFoundError(f'model_{fid:04X}.obj not found under {MODELS}')


def build(name):
    w = WRESTLERS[name]
    if 'models' in w:
        fids = w['models']
    else:
        fids = [w['bt'] + i for i in range(17)]
    P = {}
    for i, slot in enumerate(SLOTS):
        P[slot] = load(fids[i])
    P['neck'] = load(w['neck'])
    P['face'] = load(w['face'])
    P['head'] = load(w['hair'])
    if w.get('r_hand_from_l'):
        P['r_hand'] = P['l_hand']

    B = {k: bounds(v) for k, (v, vt, f) in P.items()}
    y0 = lambda k: B[k][1][0]
    y1 = lambda k: B[k][1][1]

    OV_ANKLE, OV_KNEE, OV_HIP = 4, 6, 16
    OV_WAIST, OV_CHEST, OV_NECK, OV_HEAD = 14, 14, 4, 4

    foot_y = -y0('l_foot')
    ankle_y = foot_y
    shin_y = ankle_y - y0('l_shin') - OV_ANKLE
    knee_y = shin_y + y1('l_shin')
    thigh_y = knee_y - y0('l_thigh') - OV_KNEE
    hip_y = thigh_y + y1('l_thigh')
    # pelvis: leg holes ~ local y0+14 at hip. Revenge has no ring-attire
    # meshes to close the crotch, so the pelvis must overlap 14 into the
    # thighs (not 4 as in VPW2) — at 14 above its bottom point the pelvis is
    # wide enough (x+/-17) to cover the thigh tops and close the see-through
    # slits on either side of the pelvis point (verified in the Raven render).
    pelvis_y = hip_y - (y0('pelvis') + 14)
    pelvis_top = pelvis_y + y1('pelvis')
    stomach_y = pelvis_top - y0('stomach') - OV_WAIST
    stomach_top = stomach_y + y1('stomach')
    chest_y = stomach_top - y0('chest') - OV_CHEST
    chest_top = chest_y + y1('chest')
    neck_y = chest_top - y0('neck') - OV_NECK
    neck_top = neck_y + y1('neck')
    head_y = neck_top - y0('head') - OV_HEAD
    head_top = head_y + y1('head')
    face_y = head_y

    chest_hw = B['chest'][0][1]
    shoulder_y = chest_top - 4
    arm_x = chest_hw - 7
    elbow_y = shoulder_y - y1('l_upperarm')
    wrist_y = elbow_y - y1('l_forearm') + 6
    hand_y = wrist_y - y1('l_hand') + 3
    hand_bottom = hand_y + y0('l_hand')
    fingers_y = hand_bottom - y1('l_fingers') + 2

    neck_z = -(B['neck'][2][0] + B['neck'][2][1]) / 2
    T = {
        'pelvis': (0, pelvis_y, 0), 'stomach': (0, stomach_y, 0),
        'chest': (0, chest_y, 0), 'neck': (0, neck_y, neck_z),
        'head': (0, head_y, 0), 'face': (0, face_y, 0),
        'l_foot': (0, foot_y, 0), 'l_shin': (0, shin_y, 0), 'l_thigh': (0, thigh_y, 0),
        'r_foot': (-15, foot_y, 0), 'r_shin': (-15, shin_y, 0), 'r_thigh': (-15, thigh_y, 0),
        'l_upperarm': (arm_x, elbow_y, 0), 'r_upperarm': (-arm_x - 15, elbow_y, 0),
        'l_forearm': (arm_x, wrist_y, 0), 'r_forearm': (-arm_x - 15, wrist_y, 0),
        'l_hand': (arm_x, hand_y, 0), 'r_hand': (-arm_x - 15, hand_y, 0),
        'l_fingers': (arm_x, fingers_y, 0), 'r_fingers': (-arm_x - 15, fingers_y, 0),
    }

    scale = w['height'] / head_top
    t = w['tex']
    mats = {
        'pelvis': ('tex', os.path.join(TEX, t['pelvis'])),
        'stomach': ('tex', os.path.join(TEX, t['stomach'])),
        'chest': ('tex', os.path.join(TEX, t['chest'])),
        'neck': ('tex', os.path.join(TEX, t['neck'])),
        'face': ('tex', os.path.join(TEX, t['face'])),
        'head': ('tex', os.path.join(TEX, t['hair'])),
        'l_thigh': ('tex', os.path.join(TEX, t['l_leg'])),
        'r_thigh': ('tex', os.path.join(TEX, t['r_leg'])),
        'l_shin': ('tex', os.path.join(TEX, t['l_boot'])),
        'r_shin': ('tex', os.path.join(TEX, t['r_boot'])),
        'l_foot': ('tex', os.path.join(TEX, t['l_foot'])),
        'r_foot': ('tex', os.path.join(TEX, t['r_foot'])),
        'l_upperarm': ('tex', os.path.join(TEX, t['l_uarm'])),
        'r_upperarm': ('tex', os.path.join(TEX, t['r_uarm'])),
        'l_forearm': ('tex', os.path.join(TEX, t['l_forearm'])),
        'r_forearm': ('tex', os.path.join(TEX, t['r_forearm'])),
        'l_hand': ('tex', os.path.join(TEX, t['l_palm'])),
        'r_hand': ('tex', os.path.join(TEX, t['r_palm'])),
        'l_fingers': ('tex', os.path.join(TEX, t['l_fingers'])),
        'r_fingers': ('tex', os.path.join(TEX, t['r_fingers'])),
    }
    out = os.path.join(OUT, f'{name}.obj')
    write_obj_mtl(out, P, T, scale, mats)
    print(f'{name}: head_top={head_top:.1f} scale={scale:.3f} '
          f'hip={hip_y:.1f} chest_top={chest_top:.1f} -> {out}')


if __name__ == '__main__':
    names = sys.argv[1:] or list(WRESTLERS)
    for n in names:
        build(n)
