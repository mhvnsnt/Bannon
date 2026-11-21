#!/usr/bin/env python3
"""Build all 12 VPW64 hidden-12 wrestlers: assemble textured OBJs from
vpw64/targets.json (body models + costume textures + mask, all parsed from
the ROM — see vpw64/MAPPING_VPW64.md).

Texture mapping (CostumeDef_Early / MaskDef_Early):
  pelvis/stomach/chest <- pelvis/stomach/chest tex (trunks are PAINTED on
  the pelvis texture — VPW64 has no separate attire models)
  thigh <- leg tex, shin <- boot tex, foot <- foot tex, sole <- footbottom tex
  palm/fingers/forearm/upperarm <- matching costume tex
  neck/head/extra <- mask def tex

Usage: build_wrestler_vpw64.py [name ...]   (default: all 12)
Output: vpw64/assembled/<name>.obj + .mtl
"""
import json, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from assemble_vpw64 import assemble, write_obj_mtl

ROOT = '/home/hatch/workspace/vpw2-hidden25-renders'
TEX = os.path.join(ROOT, 'vpw64', 'textures')
OUT = os.path.join(ROOT, 'vpw64', 'assembled')
os.makedirs(OUT, exist_ok=True)

TG = json.load(open(os.path.join(ROOT, 'vpw64', 'targets.json')))


def texfile(t, p):
    return os.path.join(TEX, f'tex_{t:04X}_pal_{p:04X}.png')


def build(name):
    t = TG[name]
    c = t['costume']
    m = t['mask']
    P, T, scale, info = assemble(name)
    mats = {
        'pelvis': ('tex', texfile(c['pelvis_tex'], c['pelvis_pal'])),
        'stomach': ('tex', texfile(c['stomach_tex'], c['stomach_pal'])),
        'chest': ('tex', texfile(c['chest_tex'], c['chest_pal'])),
        'neck': ('tex', texfile(m['neck_tex'], m['neck_pal'])),
        'head': ('tex', texfile(m['head_tex'], m['head_pal'])),
        'l_thigh': ('tex', texfile(c['l_leg_tex'], c['l_leg_pal'])),
        'r_thigh': ('tex', texfile(c['r_leg_tex'], c['r_leg_pal'])),
        'l_shin': ('tex', texfile(c['l_boot_tex'], c['l_boot_pal'])),
        'r_shin': ('tex', texfile(c['r_boot_tex'], c['r_boot_pal'])),
        'l_foot': ('tex', texfile(c['l_foot_tex'], c['l_foot_pal'])),
        'r_foot': ('tex', texfile(c['r_foot_tex'], c['r_foot_pal'])),
        'l_sole': ('tex', texfile(c['l_footbottom_tex'], c['l_footbottom_pal'])),
        'r_sole': ('tex', texfile(c['r_footbottom_tex'], c['r_footbottom_pal'])),
        'l_palm': ('tex', texfile(c['l_palm_tex'], c['l_palm_pal'])),
        'r_palm': ('tex', texfile(c['r_palm_tex'], c['r_palm_pal'])),
        'l_fingers': ('tex', texfile(c['l_fingers_tex'], c['l_fingers_pal'])),
        'r_fingers': ('tex', texfile(c['r_fingers_tex'], c['r_fingers_pal'])),
        'l_forearm': ('tex', texfile(c['l_forearm_tex'], c['l_forearm_pal'])),
        'r_forearm': ('tex', texfile(c['r_forearm_tex'], c['r_forearm_pal'])),
        'l_upperarm': ('tex', texfile(c['l_upperarm_tex'], c['l_upperarm_pal'])),
        'r_upperarm': ('tex', texfile(c['r_upperarm_tex'], c['r_upperarm_pal'])),
    }
    if 'extra' in P:
        mats['extra'] = ('tex', texfile(m['extra_tex'], m['extra_pal']))
    # sanity: every texture file must exist
    for k, (kind, path) in mats.items():
        if kind == 'tex' and not os.path.exists(path):
            raise SystemExit(f'{name}: MISSING texture for {k}: {path}')
    out = os.path.join(OUT, f'{name}.obj')
    write_obj_mtl(out, P, T, scale, mats)
    print(f'{name}: head_top={info["head_top"]:.1f} scale={scale:.3f} -> {out}')


if __name__ == '__main__':
    names = sys.argv[1:] or list(TG)
    for n in names:
        build(n)
