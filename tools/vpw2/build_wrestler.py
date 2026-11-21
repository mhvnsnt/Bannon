#!/usr/bin/env python3
"""Build all 7 VPW2 hidden-25 wrestlers: composite face, assemble textured OBJ.

Per-wrestler data derived from roster.json (defs + costumes) and the mappings
documented in MAPPING.md:
- BodyType -> base-body group (bulk ranking; G4/G5 near-identical, see notes)
- HeadShape/HairType/BodyType -> head/face/neck triple
- FaceNumber -> face texture 0x17F0+FaceNumber; SkinColor -> face palette
- FrontHair/FacialHair -> overlay textures composited onto the face
- HairType -> side-hair texture 0x176A+HairType; HairColor+Skin -> hair palette
- Boots value -> boot style index (D1=0, A1=1, ...) -> LL + Foot textures
- Trunks: RingAttire models NOT mapped yet; pelvis rendered as flat dark
  trunks color (Kobashi orange is his signature; others black = approximation).

Usage: build_wrestler.py [name ...]   (default: all 7)
Output: assembled/<name>.obj + .mtl, textures/composite/<name>_face.png
"""
import os, subprocess, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from assemble import assemble, write_obj_mtl

ROOT = '/home/hatch/workspace/vpw2-hidden25-renders'
TEX = os.path.join(ROOT, 'textures')
OUT = os.path.join(ROOT, 'assembled')
os.makedirs(OUT, exist_ok=True)
os.makedirs(os.path.join(TEX, 'composite'), exist_ok=True)

# body textures per BodyType: (chest, stomach, uarm, farm, uleg, hand, fingers)
# (lower leg is replaced by the boot LL texture for all 7; bare-foot fallback
# would be tex_0E98_pal_0E97)
BODY = {
    5: dict(chest='tex_0E88_pal_0E87.png', stomach='tex_0E86_pal_0E85.png',
            uarm='tex_0E8E_pal_0E8D.png', farm='tex_0E90_pal_0E8F.png',
            uleg='tex_0E96_pal_0E95.png', hand='tex_0E92_pal_0E91.png',
            fingers='tex_0E94_pal_0E93.png'),
    3: dict(chest='tex_0E84_pal_0E83.png', stomach='tex_0E86_pal_0E85.png',
            uarm='tex_0E8E_pal_0E8D.png', farm='tex_0E90_pal_0E8F.png',
            uleg='tex_0E96_pal_0E95.png', hand='tex_0E92_pal_0E91.png',
            fingers='tex_0E94_pal_0E93.png'),
    7: dict(chest='tex_0E70_pal_0E6F.png', stomach='tex_0E72_pal_0E71.png',
            uarm='tex_0E74_pal_0E73.png', farm='tex_0E76_pal_0E75.png',
            uleg='tex_0E7C_pal_0E7B.png', hand='tex_0E78_pal_0E77.png',
            fingers='tex_0E7A_pal_0E79.png'),
    6: dict(chest='tex_0E62_pal_0E61.png', stomach='tex_0E64_pal_0E63.png',
            uarm='tex_0E66_pal_0E65.png', farm='tex_0E68_pal_0E67.png',
            uleg='tex_0E6E_pal_0E6D.png', hand='tex_0E6A_pal_0E69.png',
            fingers='tex_0E6C_pal_0E6B.png'),
}

# group base fid per BodyType (bulk mapping; see MAPPING.md)
GROUP = {5: 0x0965, 3: 0x0978, 7: 0x0952, 6: 0x093F}

# ring-attire trunks triple base fid per BodyType (models/ring_attire/; the
# only trunks style extracted is "Trunks F1/F2", in 4 body-type groups).
# BT3 has no exact group — BT5/6 is the closest (pelvis ±20 vs BT3's ±19).
ATTIRE = {5: 0x0CE3, 3: 0x0CE3, 7: 0x0CB6, 6: 0x0C88}

WRESTLERS = {
    # name: (def_index, height_cm, group_bt, head_triple_fid, skin, face_fid,
    #        front_hair_png_or_None, facial_hair_png_or_None,
    #        side_hair_png, boot_ll_png, boot_foot_png, trunks_rgb)
    'misawa':   (0, 185, 5, 0x16D1, 0, 'tex_17F1_pal_1745.png',
                 'tex_185E_pal_17E5.png', 'tex_18CC_pal_17EE.png',
                 'tex_176D_pal_17AB.png', 'tex_1326_pal_1325.png', 'tex_1328_pal_1327.png',
                 (0.08, 0.08, 0.08)),
    'kawada':   (2, 183, 5, 0x1689, 1, 'tex_17F7_pal_1746.png',
                 'tex_1864_pal_17DD.png', 'tex_18CE_pal_17EE.png',
                 'tex_176C_pal_17A3.png', 'tex_1364_pal_1363.png', 'tex_1366_pal_1365.png',
                 (0.08, 0.08, 0.08)),
    'taue':     (3, 192, 5, 0x1689, 0, 'tex_17F8_pal_1745.png',
                 'tex_1865_pal_17E5.png', 'tex_18CD_pal_17EE.png',
                 'tex_176C_pal_17AB.png', 'tex_132A_pal_1329.png', 'tex_132C_pal_132B.png',
                 (0.08, 0.08, 0.08)),
    'kobashi':  (4, 186, 5, 0x1689, 1, 'tex_17F4_pal_1746.png',
                 'tex_1861_pal_17DD.png', 'tex_18CE_pal_17EE.png',
                 'tex_176D_pal_17A3.png', 'tex_1336_pal_1335.png', 'tex_1338_pal_1337.png',
                 (0.85, 0.42, 0.08)),  # Kobashi's signature orange trunks
    'akiyama':  (5, 188, 3, 0x16AD, 1, 'tex_17F5_pal_1746.png',
                 'tex_1862_pal_17DD.png', None,
                 'tex_176C_pal_17A3.png', 'tex_133E_pal_133D.png', 'tex_1340_pal_133F.png',
                 (0.08, 0.08, 0.08)),
    'vader':    (14, 190, 7, 0x1641, 0, 'tex_17FE_pal_1745.png',
                 None, None,
                 'tex_1774_pal_17AD.png', 'tex_132E_pal_132D.png', 'tex_1330_pal_132F.png',
                 (0.08, 0.08, 0.08)),
    'izumida':  (18, 185, 6, 0x16D1, 1, 'tex_17FC_pal_1746.png',
                 'tex_1869_pal_17DE.png', None,
                 'tex_176C_pal_17A4.png', 'tex_1306_pal_1305.png', 'tex_1308_pal_1307.png',
                 (0.08, 0.08, 0.08)),
}


def build(name):
    (di, h, bt, htri, skin, face_png, fh_png, fch_png, side_png,
     boot_ll, boot_ft, trunks) = WRESTLERS[name]
    # 1. composite face
    face_out = os.path.join(TEX, 'composite', f'{name}_face.png')
    cmd = [sys.executable, os.path.join(ROOT, 'tools', 'composite_face.py'),
           os.path.join(TEX, 'faces', face_png), face_out]
    if fh_png:
        cmd += ['--fronthair', os.path.join(TEX, 'hair', fh_png)]
    if fch_png:
        cmd += ['--facialhair', os.path.join(TEX, 'hair', fch_png)]
    subprocess.run(cmd, check=True, capture_output=True)
    # 2. assemble (with ring-attire trunks: pelvis + upper-leg shells)
    import os as _os
    _frame = _os.environ.get('VPW2_ATTIRE_FRAME', 'thigh')
    P, T, scale, info = assemble(GROUP[bt], htri, h,
                                 attire_base=ATTIRE[bt], attire_frame=_frame)
    b = BODY[bt]
    body_dir = os.path.join(TEX, 'body')
    mats = {
        'chest': ('tex', os.path.join(body_dir, b['chest'])),
        'stomach': ('tex', os.path.join(body_dir, b['stomach'])),
        'pelvis': ('flat', trunks),
        'att_pelvis': ('flat', trunks),
        'att_l_thigh': ('flat', trunks),
        'att_r_thigh': ('flat', trunks),
        'neck': ('tex', os.path.join(body_dir, f'tex_1769_pal_174{1+skin}.png')),
        'head': ('tex', os.path.join(TEX, 'hair', side_png)),
        'face': ('tex', face_out),
        'l_thigh': ('tex', os.path.join(body_dir, b['uleg'])),
        'r_thigh': ('tex', os.path.join(body_dir, b['uleg'])),
        'l_shin': ('tex', os.path.join(TEX, 'boots', boot_ll)),
        'r_shin': ('tex', os.path.join(TEX, 'boots', boot_ll)),
        'l_foot': ('tex', os.path.join(TEX, 'boots', boot_ft)),
        'r_foot': ('tex', os.path.join(TEX, 'boots', boot_ft)),
        'l_upperarm': ('tex', os.path.join(body_dir, b['uarm'])),
        'r_upperarm': ('tex', os.path.join(body_dir, b['uarm'])),
        'l_forearm': ('tex', os.path.join(body_dir, b['farm'])),
        'r_forearm': ('tex', os.path.join(body_dir, b['farm'])),
        'l_hand': ('tex', os.path.join(body_dir, b['hand'])),
        'r_hand': ('tex', os.path.join(body_dir, b['hand'])),
        'l_fingers': ('tex', os.path.join(body_dir, b['fingers'])),
        'r_fingers': ('tex', os.path.join(body_dir, b['fingers'])),
    }
    out = os.path.join(OUT, f'{name}.obj')
    write_obj_mtl(out, P, T, scale, mats)
    print(f'{name}: head_top={info["head_top"]:.1f} scale={scale:.3f} -> {out}')


if __name__ == '__main__':
    names = sys.argv[1:] or list(WRESTLERS)
    for n in names:
        build(n)
