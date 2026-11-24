#!/usr/bin/env python3
"""Build per-wrestler render mapping for all 98 VPW2 roster wrestlers.

Reads roster.json + costume0.json + VPW2 FileTable DB, outputs work/mapping.json
with everything the assembly driver needs:
  gbase/hbase/attire_base model ids, height, per-part texture (tex,pal) pairs,
  color overrides (0E50 sub-palettes), boot mapping, skin tint, mask info.

All mappings derived from ROM + VPWStudio source (see header comments).
"""
import json, re, struct, sys
from collections import defaultdict

WD = "/home/hatch/workspace/creator-vpw2-renders"
ROSTER = "/home/hatch/workspace/moveset-creator-v2/app/data/roster.json"
DB_PATH = f"{WD}/tools/VPW2-FileTableDB.txt"
COSTUME0 = f"{WD}/work/costume0.json"
ROM = "/home/hatch/workspace/vpw2-hidden25-renders/Virtual Pro Wrestling 2 - Oudou Keishou (Japan).z64"

# ---- fixed tables -----------------------------------------------------------
# BodyType index -> assemble base file id (chest). Verified vs BODYTYPE_MODELS @0x438D0.
GBASE = {0: 0x098B, 1: 0x098B, 2: 0x0978, 3: 0x0978, 4: 0x0965, 5: 0x0965,
         6: 0x093F, 7: 0x0952, 8: 0x092C}
# BodyType index -> ring-attire base file id (pelvis). BT0-3 use 0CE3 (bounds-proven:
# it matches body pelvis height and wraps width/depth; see work notes).
ATTIRE_BASE = {0: 0x0CE3, 1: 0x0CE3, 2: 0x0CE3, 3: 0x0CE3, 4: 0x0CE3, 5: 0x0CE3,
               6: 0x0C88, 7: 0x0CB6, 8: 0x0C4E}
# Head groups: A = BT 6,7 (0x15D5), B = all others (0x1689).
HEAD_GROUP_A = 0x15D5
HEAD_GROUP_B = 0x1689
# HairType -> head hair-variant index (VPWStudio head layout: 5 HeadShapes x 12 variants).
HAIR_VARIANT = {0: 0, 1: 1, 2: 0, 3: 0, 4: 2, 5: 3, 6: 3, 7: 4, 8: 0, 9: 5,
                10: 0, 11: 0, 12: 6, 13: 10, 14: 3, 15: 11}
# Skin tint ratios (skinN / skin0) from Face palettes 1745-1748, for body textures.
SKIN_TINT = {0: None, 1: None, 2: (0.93, 0.75, 0.70), 3: (0.90, 0.71, 0.60)}

def ra_to_attire(ra):
    """RingAttire byte -> (series, number). Verified vs 8 wrestlers + series counts."""
    if ra <= 24: return ('A', ra + 1)
    if ra <= 35: return ('B', ra - 24)
    if ra <= 70: return ('C', ra - 35)
    if ra <= 95: return ('D', ra - 70)
    if ra <= 102: return ('E', ra - 95)
    return ('F', ra - 102)

def boots_to_boot(b):
    """Boots byte -> (series, number). 0=D1 bare feet; 1-26=A; 27-31=B; 32-41=C; 42-51=D2-D11.
    Verified: Misawa Boots 9 -> A9 white boots; Kimala Boots 0 -> D1 bare feet."""
    if b == 0: return ('D', 1)
    if b <= 26: return ('A', b)
    if b <= 31: return ('B', b - 26)
    if b <= 41: return ('C', b - 31)
    return ('D', b - 40)  # 42->D2 ... 51->D11

def parse_db():
    """Parse VPW2-FileTableDB.txt -> {fid: (type, label, palette_fid or None)}."""
    db = {}
    for line in open(DB_PATH):
        m = re.match(r'([0-9A-F]+)=([^;]*);?(.*)$', line.strip())
        if not m: continue
        fid = int(m.group(1), 16)
        typ, label = m.group(2), m.group(3)
        pm = re.search(r'p:([0-9A-F]+)', label)
        pal = int(pm.group(1), 16) if pm else None
        db[fid] = (typ, label, pal)
    return db

def collect_series(db, prefix):
    """Collect '[Ring Attire] X##' or '[Boots] X##' entries -> {(series, num): [(tex_fid, pal_fid, part_label)]}."""
    out = defaultdict(list)
    for fid, (typ, label, pal) in sorted(db.items()):
        m = re.match(rf'\[{prefix}\] ([A-Z])(\d+)(.*)$', label)
        if m and typ.endswith('Texture'):
            out[(m.group(1), int(m.group(2)))].append((fid, pal, m.group(3).strip()))
    return out

def attire_parts(pairs, tex_sizes):
    """Assign body parts to an attire's (tex,pal,label) pairs in file order.
    Uses DB part labels when present; else size/position heuristics.
    Returns {part: (tex_fid, pal_fid)} with parts in
    {pelvis, upper_legs, lower_legs, chest, stomach}."""
    # labelled parts
    labelled = {}
    for tex, pal, label in pairs:
        low = label.lower()
        if 'chest' in low: labelled['chest'] = (tex, pal)
        elif 'stomach' in low: labelled['stomach'] = (tex, pal)
        elif 'pelvis' in low: labelled['pelvis'] = (tex, pal)
        elif 'upper leg' in low: labelled['upper_legs'] = (tex, pal)
        elif 'lower leg' in low: labelled['lower_legs'] = (tex, pal)
    if labelled:
        # fill any unlabeled pairs positionally only if they add new parts
        return labelled
    n = len(pairs)
    if n == 1:
        return {'pelvis': pairs[0][:2]}
    if n == 2:
        return {'pelvis': pairs[0][:2], 'upper_legs': pairs[1][:2]}
    if n == 3:
        return {'pelvis': pairs[0][:2], 'upper_legs': pairs[1][:2],
                'lower_legs': pairs[2][:2]}
    if n == 4:
        # E-style singlet: first texture 64x64 -> Chest,Stomach,Pelvis,UpperLeg
        if tex_sizes.get(pairs[0][0]) == (64, 64):
            return {'chest': pairs[0][:2], 'stomach': pairs[1][:2],
                    'pelvis': pairs[2][:2], 'upper_legs': pairs[3][:2]}
        # F3 skirt: pelvis + upper legs only (pairs 3-4 unused; shins stay bare)
        return {'pelvis': pairs[0][:2], 'upper_legs': pairs[1][:2]}
    return {'pelvis': pairs[0][:2]}

def boot_parts(pairs, skin):
    """Assign boot (tex,pal,label) pairs -> {lower_legs: (tex,pal), feet: (tex,pal)}.
    D10/D11 have per-skin foot variants; D1 is a single bare-foot texture."""
    out = {}
    for tex, pal, label in pairs:
        low = label.lower()
        if 'lower leg' in low:
            out['lower_legs'] = (tex, pal)
        elif 'foot' in low or 'feet' in low:
            sm = re.search(r'skin color (\d+)', low)
            if sm:
                if int(sm.group(1)) == skin:
                    out['feet'] = (tex, pal)
            else:
                out['feet'] = (tex, pal)
        elif 'upper leg' in low:
            out['upper_legs'] = (tex, pal)
    return out

def body_textures_from_rom():
    """Read BODYTYPE_TEXTURES @0x43918 -> {bt: {part: palette_fid}}."""
    data = open(ROM, 'rb').read()
    def p2r(ptr): return (ptr & 0x0FFFFFFF) + 0xC00
    parts = ['pelvis', 'stomach', 'chest', 'l_lower_leg', 'l_upper_leg', 'l_foot',
             'unused1', 'unused2', 'l_lower_arm', 'l_upper_arm', 'r_lower_leg',
             'r_upper_leg', 'r_foot', 'r_lower_arm', 'unused3', 'unused4',
             'r_upper_arm', 'extra']
    out = {}
    for i in range(9):
        ptr = struct.unpack('>I', data[0x43918 + i*4:0x43918 + i*4 + 4])[0]
        addr = p2r(ptr)
        pals = struct.unpack('>18H', data[addr:addr + 36])
        out[i] = dict(zip(parts, pals))
    return out

def main():
    db = parse_db()
    attires = collect_series(db, 'Ring Attire')
    boots = collect_series(db, 'Boots')
    bt_tex = body_textures_from_rom()
    # texture sizes (for E-vs-F disambiguation)
    sys.path.insert(0, f"{WD}/tools")
    import vpw2ft
    rom_data = vpw2ft.load_rom()
    ft = vpw2ft.FileTable(rom_data)
    tex_sizes = {}
    for (s, n), pairs in list(attires.items()):
        for tex, pal, label in pairs:
            raw = ft.get_decoded(tex)
            tex_sizes[tex] = (raw[0] + 1, raw[1] + 1)

    roster = json.load(open(ROSTER))
    cost = json.load(open(COSTUME0))
    mapping = {}
    problems = []
    for w in roster['wrestlers']:
        slot = w.get('vpw2')
        if slot is None:
            continue
        c = cost[str(slot)]
        rid = w['id']
        bt = c['BodyType']
        skin = c['SkinColor']
        # --- models ---
        gbase = GBASE[bt]
        group = HEAD_GROUP_A if bt in (6, 7) else HEAD_GROUP_B
        hv = HAIR_VARIANT.get(c['HairType'])
        if hv is None:
            problems.append(f"{rid}: unknown HairType {c['HairType']}")
            hv = 0
        hbase = group + (c['HeadShape'] * 12 + hv) * 3
        # --- body skin textures (palette -> texture = pal+1) ---
        btp = bt_tex[bt]
        def sk(part_pal_key):
            pal = btp[part_pal_key]
            return [pal + 1, pal]
        skin_tex = {
            'chest': sk('chest'), 'stomach': sk('stomach'),
            'pelvis': sk('pelvis'),
            'l_lower_leg': sk('l_lower_leg'), 'r_lower_leg': sk('r_lower_leg'),
            'l_upper_leg': sk('l_upper_leg'), 'r_upper_leg': sk('r_upper_leg'),
            'l_foot': sk('l_foot'), 'r_foot': sk('r_foot'),
            'l_lower_arm': sk('l_lower_arm'), 'r_lower_arm': sk('r_lower_arm'),
            'l_upper_arm': sk('l_upper_arm'), 'r_upper_arm': sk('r_upper_arm'),
            'l_hand': [0x1A33, 0x1A32], 'r_hand': [0x1A33, 0x1A32],
            'l_fingers': [0x1A35, 0x1A34], 'r_fingers': [0x1A35, 0x1A34],
        }
        # --- head textures ---
        head_tex = {
            'face': [0x17F0 + c['FaceNumber'], 0x1745 + skin],
            'neck': [0x1769, 0x1796],
            'head': [0x1768, 0x173D + skin],
        }
        # --- ring attire ---
        aser, anum = ra_to_attire(c['RingAttire'])
        apairs = attires.get((aser, anum))
        if not apairs:
            problems.append(f"{rid}: attire {aser}{anum} (RA {c['RingAttire']}) not in DB")
            attire = {}
        else:
            attire = {k: list(v) for k, v in attire_parts(apairs, tex_sizes).items()}
        # --- boots ---
        bser, bnum = boots_to_boot(c['Boots'])
        bpairs = boots.get((bser, bnum))
        if not bpairs:
            problems.append(f"{rid}: boot {bser}{bnum} (Boots {c['Boots']}) not in DB")
            boot = {}
        else:
            boot = {k: list(v) for k, v in boot_parts(bpairs, skin).items()}
        # --- mask ---
        mask = None
        if c['Mask'] == 1:
            mask = {
                'head_shape': c['MaskHeadShape'], 'number': c['MaskNumber'],
                'colors': [c['MaskColor1'], c['MaskColor2'], c['MaskColor3'], c['MaskColor4']],
                'hair_type': c['MaskHairType'],
                'acc1': c['MaskAccessory1'], 'acc2': c['MaskAccessory2'],
                # textures (model fids resolved in assemble step; see notes)
                'face_tex': [0x19CE + c['MaskNumber'], 0x1929],
                'sides_tex': [0x19AA + c['MaskNumber'], 0x1929],
                'neck_tex': [0x19CA + min(c['MaskHairType'], 2), 0x1929],
            }
        mapping[rid] = {
            'roster_id': rid, 'name': w['name'], 'vpw2': slot,
            'height_cm': w['height_cm'], 'weight_kg': w.get('weight_kg'),
            'body_type': bt, 'skin': skin,
            'gbase': gbase, 'hbase': hbase, 'attire_base': ATTIRE_BASE[bt],
            'head_shape': c['HeadShape'], 'hair_type': c['HairType'],
            'hair_color': c['HairColor'],
            'hair_variant': hv, 'face_number': c['FaceNumber'],
            'skin_tex': skin_tex, 'head_tex': head_tex,
            'attire': {'series': aser, 'number': anum, 'ra': c['RingAttire'],
                       'colors': [c['RingAttireColor1'], c['RingAttireColor2']],
                       'parts': attire},
            'boots': {'series': bser, 'number': bnum, 'value': c['Boots'],
                      'colors': [c['BootsColor1'], c['BootsColor2']],
                      'parts': boot},
            'skin_tint': SKIN_TINT[skin],
            'mask': mask,
        }
    json.dump(mapping, open(f"{WD}/work/mapping.json", 'w'), indent=1)
    print(f"wrote {len(mapping)} wrestlers to work/mapping.json")
    print(f"problems: {len(problems)}")
    for p in problems:
        print("  !!", p)
    # summary stats
    from collections import Counter
    print("attire series:", dict(Counter(v['attire']['series'] for v in mapping.values())))
    print("boot series:", dict(Counter(v['boots']['series'] for v in mapping.values())))
    print("masked:", sum(1 for v in mapping.values() if v['mask']))
    print("skin2/3:", sum(1 for v in mapping.values() if v['skin'] >= 2))

if __name__ == '__main__':
    main()
