#!/usr/bin/env python3
"""Assemble textured OBJs for VPW2 roster wrestlers.

Usage: assemble_all.py [--only id1,id2,...] [--skip-masks] [--masks-only]

- Monkeypatches assemble.MODELS to this workdir's models/.
- Calls assemble.assemble(gbase, hbase, height, attire_base, attire_frame=None)
  (band-top attire alignment; the hidden25 fix).
- Decodes per-wrestler textures (attire/boot color overrides via 0E50
  sub-palettes, skin tint for skin 2/3) into assembled/tex/<rid>/.
- For masked wrestlers, swaps P['face']/P['neck']/P['head'] for mask models
  after assembly (mask model mapping is a best-effort hypothesis; verify
  visually on Liger).
- Writes assembled/<rid>.obj + .mtl, and work/assemble_info.json
  (head_top etc. for the render script's headshot camera).
"""
import argparse, json, os, struct, sys

WD = "/home/hatch/workspace/creator-vpw2-renders"
sys.path.insert(0, f"{WD}/tools")
import vpw2ft
import extract_game_textures as egt
import assemble

assemble.MODELS = f"{WD}/models"

# ---- mask model mapping (hypothesis; verify visually) -----------------------
# Face: 0x1944 + MHS*3 + MHair (6 groups of 3 in 1944-1955; Group B bodies).
# Neck: 0x199E + MHS (Group B block 199E-19A3; Group A is 1998-199D).
# Sides: Group B set starts 0x1974; groups of 6 by hair: MHair 0->1980 (n=27,
# simplest), 1->197A (n=43), 2->1974 (n=47). Index within group = MHS.
MASK_SIDES_GROUP = {0: 0x1980, 1: 0x197A, 2: 0x1974}

def mask_models(m):
    mhs = m['head_shape']
    mh = m['hair_type']
    face = 0x1944 + mhs * 3 + min(mh, 2)
    neck = 0x199E + mhs
    sides = MASK_SIDES_GROUP.get(min(mh, 2), 0x1980) + mhs
    return face, neck, sides

def load_mask_part(fid, subdir):
    """Load a mask model, falling back to unlabeled/ (DB left some sides untagged)."""
    try:
        return assemble.load(fid, subdir)
    except FileNotFoundError:
        return assemble.load(fid, 'unlabeled')

# ---- texture decoding --------------------------------------------------------
class TexDB:
    def __init__(self):
        self.data = vpw2ft.load_rom()
        self.ft = vpw2ft.FileTable(self.data)
        self.color_pal = self.ft.get_decoded(0x0E50)  # 32 x 32-byte CI4 sub-palettes
        # texture type lookup from DB
        import re
        self.tex_is_ci4 = {}
        for line in open(f"{WD}/tools/VPW2-FileTableDB.txt"):
            m = re.match(r'([0-9A-F]+)=(Ci[48]Texture);', line.strip())
            if m:
                self.tex_is_ci4[int(m.group(1), 16)] = (m.group(2) == 'Ci4Texture')

    def decode(self, tex_fid, pal_fid, color=0):
        """Decode texture; if color != 0, use 0E50 sub-palette instead of own palette."""
        ci4 = self.tex_is_ci4.get(tex_fid, True)
        if color and ci4:
            return self._decode_with_palbytes(tex_fid, self.color_pal[color*32:(color+1)*32])
        return egt.decode_ci(self.ft, tex_fid, pal_fid, ci4)

    def _decode_with_palbytes(self, tex_fid, pal_bytes):
        raw = self.ft.get_decoded(tex_fid)
        w, h = raw[0] + 1, raw[1] + 1
        npc = len(pal_bytes) // 2
        pal = [egt.rgba5551(v) for v in struct.unpack('>' + 'H' * npc, pal_bytes)]
        pxdata = raw[8:]
        ci4 = len(raw) == 8 + w * h // 2
        px = bytearray(w * h)
        if ci4:
            for i in range(0, w * h, 2):
                b = pxdata[i // 2]
                px[i] = (b & 0xF0) >> 4
                px[i + 1] = b & 0x0F
        else:
            px = bytearray(pxdata[:w * h])
        rgba = bytearray(w * h * 4)
        for i, idx in enumerate(px):
            rgba[i*4:(i+1)*4] = bytes(pal[idx % len(pal)])
        return w, h, bytes(rgba)

def tint_rgba(w, h, rgba, tint):
    """Multiply RGB by tint ratios (for skin 2/3 body textures)."""
    out = bytearray(rgba)
    r, g, b = tint
    for i in range(0, len(out), 4):
        out[i] = min(255, int(out[i] * r))
        out[i+1] = min(255, int(out[i+1] * g))
        out[i+2] = min(255, int(out[i+2] * b))
    return bytes(out)

def to_pil(w, h, rgba):
    from PIL import Image
    return Image.frombytes('RGBA', (w, h), rgba)

def main_hair_palette(skin, hair_color):
    """Main Hair palette fid by skin color + hair color (VPW2 DB labels)."""
    base = {0: 0x17AB, 1: 0x17A3}.get(skin, 0x179B)
    return base + min(hair_color, 7)

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--only', default=None, help='comma-separated roster ids')
    ap.add_argument('--skip-masks', action='store_true')
    ap.add_argument('--masks-only', action='store_true')
    args = ap.parse_args()

    mapping = json.load(open(f"{WD}/work/mapping.json"))
    tdb = TexDB()
    info_out = {}
    if os.path.exists(f"{WD}/work/assemble_info.json"):
        info_out = json.load(open(f"{WD}/work/assemble_info.json"))

    only = set(args.only.split(',')) if args.only else None
    done, failed = 0, []
    for rid, v in mapping.items():
        if only and rid not in only:
            continue
        if args.skip_masks and v['mask']:
            continue
        if args.masks_only and not v['mask']:
            continue
        try:
            assemble_one(rid, v, tdb, info_out)
            done += 1
            print(f"OK {rid}")
        except Exception as e:
            failed.append((rid, repr(e)))
            print(f"FAIL {rid}: {e!r}")
    json.dump(info_out, open(f"{WD}/work/assemble_info.json", 'w'), indent=1)
    print(f"assembled {done}, failed {len(failed)}")
    for rid, e in failed:
        print(f"  !! {rid}: {e}")

def assemble_one(rid, v, tdb, info_out):
    texdir = f"{WD}/assembled/tex/{rid}"
    os.makedirs(texdir, exist_ok=True)
    tint = v['skin_tint']

    def prep(name, tex_fid, pal_fid, color=0, is_skin=False, under=None):
        """Decode (with color override / tint) and save PNG; return absolute path.
        under: optional PIL image to composite UNDER this texture (for
        transparent overlays: boot over tights/skin, side hair over head skin).
        """
        w, h, rgba = tdb.decode(tex_fid, pal_fid, color)
        if tint and is_skin:
            rgba = tint_rgba(w, h, rgba, tint)
        fname = f"{name}_{tex_fid:04X}" + (f"_c{color}" if color else "") + ".png"
        abspath = os.path.join(texdir, fname)
        if under is not None:
            img = under.copy()
            img.alpha_composite(to_pil(w, h, rgba))
            img.save(abspath)
        else:
            egt.write_png(abspath, w, h, rgba)
        return abspath  # write_obj_mtl relpaths it against the OBJ dir

    def decode_pil(tex_fid, pal_fid, color=0, is_skin=False):
        """Decode a texture to a PIL image (for use as a compositing underlayer)."""
        w, h, rgba = tdb.decode(tex_fid, pal_fid, color)
        if tint and is_skin:
            rgba = tint_rgba(w, h, rgba, tint)
        return to_pil(w, h, rgba)

    # ---- materials: start from skin, apply attire, then boots ----------------
    st = v['skin_tex']
    mats = {}
    def skinmat(part, key):
        tex, pal = st[key]
        mats[part] = ('tex', prep(part, tex, pal, 0, is_skin=True))
    skinmat('chest', 'chest')
    skinmat('stomach', 'stomach')
    skinmat('pelvis', 'pelvis')
    for s in ('l', 'r'):
        skinmat(f'{s}_thigh', f'{s}_upper_leg')
        skinmat(f'{s}_shin', f'{s}_lower_leg')
        skinmat(f'{s}_foot', f'{s}_foot')
        skinmat(f'{s}_forearm', f'{s}_lower_arm')
        skinmat(f'{s}_upperarm', f'{s}_upper_arm')
        skinmat(f'{s}_hand', f'{s}_hand')
        skinmat(f'{s}_fingers', f'{s}_fingers')

    # attire overrides (color1 -> pelvis/chest/stomach, color2 -> legs)
    att = v['attire']
    c1, c2 = att['colors']
    ap = att['parts']
    att_tex = {}  # part -> prepared path (for attire meshes)
    if 'chest' in ap:
        tex, pal = ap['chest']
        mats['chest'] = ('tex', prep('att_chest', tex, pal, c1))
    if 'stomach' in ap:
        tex, pal = ap['stomach']
        mats['stomach'] = ('tex', prep('att_stomach', tex, pal, c1))
    if 'pelvis' in ap:
        tex, pal = ap['pelvis']
        p = prep('att_pelvis', tex, pal, c1)
        mats['pelvis'] = ('tex', p)
        att_tex['pelvis'] = p
    if 'upper_legs' in ap:
        tex, pal = ap['upper_legs']
        p = prep('att_thigh', tex, pal, c2)
        mats['l_thigh'] = ('tex', p)
        mats['r_thigh'] = ('tex', p)
        att_tex['thigh'] = p
    if 'lower_legs' in ap:
        tex, pal = ap['lower_legs']
        p = prep('att_shin', tex, pal, c2)
        mats['l_shin'] = ('tex', p)
        mats['r_shin'] = ('tex', p)
    # attire meshes (trunks): pelvis texture, else thigh texture for all three
    if 'pelvis' in att_tex:
        mats['att_pelvis'] = ('tex', att_tex['pelvis'])
        thigh_p = att_tex.get('thigh', att_tex['pelvis'])
        mats['att_l_thigh'] = ('tex', thigh_p)
        mats['att_r_thigh'] = ('tex', thigh_p)

    # boot overrides (color1 -> shin, color2 -> foot; boot upper_legs ignored:
    # D10/D11 are transparent knee bands, not full textures).
    # Boot textures have transparent regions (the boot doesn't cover the whole
    # shin); the game layers them over tights/skin, so composite likewise.
    bt = v['boots']
    b1, b2 = bt['colors']
    bp = bt['parts']
    if 'lower_legs' in bp:
        tex, pal = bp['lower_legs']
        if 'lower_legs' in ap:
            utex, upal = ap['lower_legs']
            under = decode_pil(utex, upal, c2)
        else:
            utex, upal = st['l_lower_leg']
            under = decode_pil(utex, upal, 0, is_skin=True)
        p = prep('boot_shin', tex, pal, b1, under=under)
        mats['l_shin'] = ('tex', p)
        mats['r_shin'] = ('tex', p)
    if 'feet' in bp:
        tex, pal = bp['feet']
        is_bare = (bt['series'] == 'D' and bt['number'] == 1)
        utex, upal = st['l_foot']
        under = decode_pil(utex, upal, 0, is_skin=True)
        p = prep('boot_foot', tex, pal, b2, is_skin=is_bare, under=under)
        mats['l_foot'] = ('tex', p)
        mats['r_foot'] = ('tex', p)

    # head
    if v['mask']:
        mk = v['mask']
        tex, pal = mk['face_tex']
        mats['face'] = ('tex', prep('mask_face', tex, pal))
        tex, pal = mk['neck_tex']
        mats['neck'] = ('tex', prep('mask_neck', tex, pal))
        tex, pal = mk['sides_tex']
        mats['head'] = ('tex', prep('mask_sides', tex, pal))
    else:
        ht = v['head_tex']
        tex, pal = ht['face']
        mats['face'] = ('tex', prep('face', tex, pal))
        tex, pal = ht['neck']
        mats['neck'] = ('tex', prep('neck', tex, pal, 0, is_skin=True))
        # Head: Side Hair texture (0x176A + hair_variant, Main Hair palette by
        # hair color + skin) composited over the skin head texture. The game
        # layers them; without this the head renders bald.
        tex, pal = ht['head']
        under = decode_pil(tex, pal, 0, is_skin=True)
        side_hair = 0x176A + v['hair_variant']
        hair_pal = main_hair_palette(v['skin'], v['hair_color'])
        mats['head'] = ('tex', prep('head', side_hair, hair_pal, under=under))

    # ---- assemble ----
    P, T, scale, info = assemble.assemble(
        v['gbase'], v['hbase'], v['height_cm'], v['attire_base'], attire_frame=None)
    if not v['mask'] and v['hair_variant'] in (1, 11):
        # Tall-neck variants (1: 25u, 11: 23u vs normal 13u) are built for
        # long hair hanging down the neck; in a front portrait the bare
        # front-center reads as a giraffe neck even with the Neck Hair layer
        # (it only covers the back/sides). Swap in the same-HeadShape
        # variant-0 neck and drop the head/face onto it; the long hair still
        # shows via the side-hair texture on the head. (Face/head models are
        # the same height across variants, so only the neck swaps.)
        hv = v['hair_variant']
        nverts, nuvs, nfaces = assemble.load(v['hbase'] - hv * 3 + 1, 'neck')
        tall = P['neck'][0]
        tall_ymin = min(vv[1] for vv in tall)
        tall_h = max(vv[1] for vv in tall) - tall_ymin
        norm_ymin = min(vv[1] for vv in nverts)
        norm_h = max(vv[1] for vv in nverts) - norm_ymin
        T['neck'] = (T['neck'][0], T['neck'][1] + (tall_ymin - norm_ymin), T['neck'][2])
        drop = tall_h - norm_h
        T['head'] = (T['head'][0], T['head'][1] - drop, T['head'][2])
        T['face'] = (T['face'][0], T['face'][1] - drop, T['face'][2])
        P['neck'] = (nverts, nuvs, nfaces)
        info['neck_top'] -= drop
        info['head_top'] -= drop
    if v['mask']:
        f_face, f_neck, f_sides = mask_models(v['mask'])
        P['face'] = load_mask_part(f_face, 'mask_face')
        P['neck'] = load_mask_part(f_neck, 'mask_neck')
        P['head'] = load_mask_part(f_sides, 'mask_sides')
        info['mask_models'] = {'face': f_face, 'neck': f_neck, 'sides': f_sides}
    out = f"{WD}/assembled/{rid}.obj"
    assemble.write_obj_mtl(out, P, T, scale, mats)
    info_out[rid] = {'scale': scale, 'info': info,
                     'height_cm': v['height_cm'], 'vpw2': v['vpw2'],
                     'masked': bool(v['mask'])}

if __name__ == '__main__':
    main()
