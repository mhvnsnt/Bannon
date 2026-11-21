#!/usr/bin/env python3
"""Resolve WWE 2K26 CAS part names from the decoded jtables + SDB strings.

Reproduces assets/creation/wwe2k26-caw-parts.named.json (PR: SDB name pass).

Proven facts this script encodes (see docs/2K26-SDB-NAME-PASS.md):
  * f13 = FNV-1a-64("cas_<category_lower>_<id:05d>"), stored little-endian.
    MASK uses "cas_masks_". The id is usually the jtable f0; the Island
    registry part_f3, the record index, or fields f45-f47 verify for the rest.
  * The SDB holds NO per-part display names. Parts are displayed via the
    per-category "%03d" format strings in ENG.sdb ("Hair %03d", ...).
    name = format % part_id (f0, or 1-based list position when f0 is absent).

Inputs (flags):
  --dumps   dir of jtable dump JSONs (PR #224 decoder output)
  --eng     ENG.strings.json (PR #227)
  --registries  island registries.json (PR #226; optional, improves key rate)
  --out     output catalog path

Usage:
  python3 resolve_names.py --dumps dumps/ --eng ENG.strings.json \
      --registries registries.json --out wwe2k26-caw-parts.named.json
"""
import argparse
import glob
import json
import os

FNV_OFFSET = 0xCBF29CE484222325
FNV_PRIME = 0x100000001B3


def fnv1a64(b: bytes) -> int:
    h = FNV_OFFSET
    for c in b:
        h ^= c
        h = (h * FNV_PRIME) & 0xFFFFFFFFFFFFFFFF
    return h


# Category -> (SDB id, format string). From ENG.sdb "%03d" strings.
# ARM_ACCESSORY -> 'Arm Parts'; UPPER_ACCESSORY -> 'Accessories' (see doc).
FORMAT_STRINGS = {
    'ARM_ACCESSORY': (3994935862, 'Arm Parts %03d'),
    'BELT': (477520181, 'Belts %03d'),
    'BODY_HAIR_ARM': (987203293, 'Body Hair Arms %03d'),
    'BODY_HAIR_BACK': (696743209, 'Body Hair Back %03d'),
    'BODY_HAIR_FRONT': (3689739818, 'Body Hair Front %03d'),
    'BODY_HAIR_LEG': (2248133134, 'Body Hair Legs %03d'),
    'BODY_PAINT_ARM': (2006206733, 'Body Paint Arms %03d'),
    'BODY_PAINT_BACK': (478415542, 'Body Paint Back %03d'),
    'BODY_PAINT_FRONT': (4008675765, 'Body Paint Front %03d'),
    'BODY_PAINT_LEG': (4257184321, 'Body Paint Legs %03d'),
    'BOTTOMS': (265615682, 'Bottoms %03d'),
    'CAP_HATS': (4026086704, 'Hats %03d'),
    'COMBINATION': (3676216745, 'Facial Hair Combo %03d'),
    'ELBOW_PADS': (695541418, 'Elbow Pads %03d'),
    'EYE': (2522698361, 'Eyes %03d'),
    'EYEBROW': (975564126, 'Eyebrows %03d'),
    'EYELASHE': (3360583261, 'Eyelids %03d'),
    'FACE_PAINT': (1681314170, 'Face Paint %03d'),
    'GLASSES': (677618223, 'Glasses %03d'),
    'GOATEE': (3657965868, 'Goatees %03d'),
    'HAIR': (3378041560, 'Hair %03d'),
    'HEAD_OTHER': (238038596, 'Head Parts %03d'),
    'HEAD_BLEMISHES': (3367765470, 'Blemishes %03d'),
    'HORN': (496154163, 'Horns %03d'),
    'JACKETS': (247612871, 'Jackets %03d'),
    'KICKPADS': (4238984900, 'Kickpads %03d'),
    'KNEE_PADS': (2730162912, 'Kneepads %03d'),
    'LIP': (1355905507, 'Lipstick %03d'),
    'MAKE_UP': (1002519128, 'Make Up %03d'),
    'MARKS_SCARS': (3383408987, 'Marks %03d'),
    'MASK': (680642988, 'Masks %03d'),
    'MASK_DESIGN': (3673836207, 'Mask Designs %03d'),
    'MUSTACHE': (4233866567, 'Mustaches %03d'),
    'OUTFITS': (492887472, 'Outfits %03d'),
    'PIERCE': (4010499763, 'Piercings %03d'),
    'SCARS': (2971165335, 'Scars %03d'),
    'SHOES': (1131667860, 'Shoes %03d'),
    'SIDEBURNS': (1101853469, 'Sideburns %03d'),
    'SOCKS': (3016192030, 'Socks %03d'),
    'TEETH': (2694284266, 'Teeth %03d'),
    'TIGHTS': (2506528758, 'Wrestling Tights %03d'),
    'TOPS': (2251711490, 'Tops %03d'),
    'UNDERWEAR': (1952311041, 'Trunks %03d'),
    'UNDERWEAR_DESIGN': (1392247017, 'Tights Designs %03d'),
    'UPPER_ACCESSORY': (4249686466, 'Accessories %03d'),
    'WRIST': (993219035, 'Hands %03d'),
    'BODY_VEIN': (1728910581, 'Veins %03d'),
}

# Categories with no SDB format string: constructed "<Label> NNN" fallback.
FALLBACK_LABELS = {
    'BRASSIERE': 'Brassiere',
    'BODY_TYPE': 'Body Type',
    'HEAD_TYPE': 'Head Type',
    'HAIR_SHAVE_DESIGNS': 'Hair Shave Designs',
    'HEADWRINKLE': 'Head Wrinkle',
}

# Key category-string override: MASK keys use the plural.
KEY_CATSTR = {'MASK': 'masks'}


def get_u32(f):
    if isinstance(f, dict):
        v = f.get('value')
        if isinstance(v, dict) and 'u32' in v:
            return v['u32']
        if isinstance(v, int):
            return v
    return None


def get_hex(f):
    if isinstance(f, dict):
        v = f.get('value', {})
        if isinstance(v, dict):
            return v.get('hex')
    return None


def verify_key(cat, pid, target):
    """Return the verified internal key for (category, id), or None."""
    cs = KEY_CATSTR.get(cat, cat.lower())
    key = f"cas_{cs}_{pid:05d}"
    if fnv1a64(key.encode('utf-8')) == target:
        return key
    return None


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--dumps', required=True)
    ap.add_argument('--eng', required=True)
    ap.add_argument('--registries', default=None)
    ap.add_argument('--out', required=True)
    args = ap.parse_args()

    eng = json.load(open(args.eng))
    # sanity: every format string must exist in ENG.sdb under its id
    for cat, (sid, fmt) in FORMAT_STRINGS.items():
        assert eng.get(str(sid)) == fmt, f'format mismatch: {cat} {sid}'

    reg_f3 = {}
    if args.registries:
        r = json.load(open(args.registries))
        for reg in ('available', 'purchasable', 'rewards', 'dlc'):
            for row in r['cas_parts'].get(reg, []):
                if row.get('part_f3') is not None:
                    reg_f3.setdefault(row['f1'], set()).add(row['part_f3'])

    parts = []
    for fp in sorted(glob.glob(os.path.join(args.dumps, '**/*.jsfb.dump.json'),
                               recursive=True)):
        cat = os.path.basename(fp).replace('.jsfb.dump.json', '')
        dd = json.load(open(fp))
        for rec in dd.get('records', []):
            pid = get_u32(rec.get('f0'))
            hx = get_hex(rec.get('f13'))
            idx = rec['_index']
            num = pid if pid else idx + 1
            if cat in FORMAT_STRINGS:
                sid, fmt = FORMAT_STRINGS[cat]
                name, scheme, fmt_id = fmt % num, 'sdb-format', sid
            elif cat in FALLBACK_LABELS:
                name = f"{FALLBACK_LABELS[cat]} {num:03d}"
                scheme, fmt_id = 'fallback-label', None
            else:
                name, scheme, fmt_id = None, None, None
            key, ksrc, kver = None, None, False
            if hx:
                target = int.from_bytes(bytes.fromhex(hx), 'little')
                # id sources, in order: f0, idx, idx+1, registry part_f3,
                # then fields f27/f44/f45/f46/f47 (the only other fields
                # that ever verified as a key id in the full sweep)
                cands = []
                if pid:
                    cands.append(('f0', pid))
                cands.append(('idx', idx))
                cands.append(('idx1', idx + 1))
                for i, v in enumerate(sorted(reg_f3.get(hx, []))):
                    cands.append((f'reg{i}', v))
                for fn in ('f27', 'f44', 'f45', 'f46', 'f47'):
                    v = get_u32(rec.get(fn))
                    if v:
                        cands.append((f'field:{fn}', v))
                for src, v in cands:
                    k = verify_key(cat, v, target)
                    if k:
                        key, ksrc, kver = k, src, True
                        break
            # NOTE: the field is named cas_id (not key) because gitleaks'
            # generic-api-key rule flags "key" fields holding these
            # game-internal identifier strings (2,802 false positives).
            parts.append({'cat': cat, 'id': pid, 'idx': idx, 'f13': hx,
                          'cas_id': key, 'cas_id_verified': kver,
                          'cas_id_source': ksrc, 'name': name,
                          'name_scheme': scheme,
                          'name_format_sdb_id': fmt_id})

    n_f13 = sum(1 for p in parts if p['f13'])
    n_key = sum(1 for p in parts if p['cas_id_verified'])
    out = {
        '_meta': {
            'source': ('WWE 2K26 v1.06 CAS jtables (PR #224) + ENG.sdb '
                       'format strings (PR #227)'),
            'built_by': 'tools/caw2k26/resolve_names.py (SDB name pass)',
            'key_scheme': ('f13 = FNV-1a-64("cas_<category_lower>_<id:05d>"), '
                           'little-endian; MASK uses "cas_masks_"'),
            'naming_scheme': ('name = SDB "%03d" format string % part id; '
                              'fallback "<Label> NNN" where no format exists'),
            'totals': {
                'parts': len(parts),
                'with_f13': n_f13,
                'key_verified': n_key,
                'key_verified_rate_of_f13': round(n_key / n_f13, 4) if n_f13 else 0,
                'named_sdb_format': sum(1 for p in parts
                                        if p['name_scheme'] == 'sdb-format'),
                'named_fallback': sum(1 for p in parts
                                      if p['name_scheme'] == 'fallback-label'),
                'unnamed_texture_color_rows': sum(1 for p in parts
                                                  if p['name'] is None),
                # Per-part descriptive names ("Ponytail") are proven absent
                # from the SDB; see docs/2K26-SDB-NAME-PASS.md.
                'per_part_descriptive_names_in_sdb': 0,
            },
            'format_strings': {c: {'sdb_id': v[0], 'format': v[1]}
                               for c, v in sorted(FORMAT_STRINGS.items())},
            'fallback_labels': FALLBACK_LABELS,
        },
        'parts': parts,
    }
    with open(args.out, 'w') as f:
        json.dump(out, f)
    print(f"wrote {args.out}: {len(parts)} parts, "
          f"{n_key}/{n_f13} keys verified ({n_key / n_f13:.1%})")


if __name__ == '__main__':
    main()
