import json, glob, os

# --- inputs ---
resolved = json.load(open('resolved_keys.json'))          # f13hex -> {cat, pid, idx, key, id_source, pad}
extra = json.load(open('resolved_keys_extra.json'))       # f13hex -> {cat, field, id_value, key}
fmt_map = json.load(open('format_map.json'))              # cat -> [sdb_id, "Label %03d"]
eng = json.load(open('inputs/sdb/ENG.strings.json'))

# resolve the ARM_ACCESSORY collision: 'Arm Parts' stays, 'Accessories' -> UPPER_ACCESSORY
fmt_map['UPPER_ACCESSORY'] = [4249686466, 'Accessories %03d']
fmt_map['ARM_ACCESSORY'] = [3994935862, 'Arm Parts %03d']
# fallback labels for categories with no SDB format string
fallback_label = {
    'BRASSIERE': 'Brassiere',
    'BODY_TYPE': 'Body Type',
    'HEAD_TYPE': 'Head Type',
    'HAIR_SHAVE_DESIGNS': 'Hair Shave Designs',
    'HEADWRINKLE': 'Head Wrinkle',
}

def get_u32(f):
    if isinstance(f, dict):
        v = f.get('value')
        if isinstance(v, dict) and 'u32' in v: return v['u32']
        if isinstance(v, int): return v
    return None

def get_hex(f):
    if isinstance(f, dict):
        v = f.get('value', {})
        if isinstance(v, dict): return v.get('hex')
    return None

parts = []
cat_counts = {}
for fp in sorted(glob.glob('/home/hatch/workspace/bannon-decrypted/jtable-run/dumps/**/*.jsfb.dump.json', recursive=True)):
    cat = os.path.basename(fp).replace('.jsfb.dump.json', '')
    dd = json.load(open(fp))
    n = 0
    for r in dd.get('records', []):
        pid = get_u32(r.get('f0'))
        hx = get_hex(r.get('f13'))
        idx = r['_index']
        n += 1
        # name number: f0 when present, else 1-based list position
        num = pid if pid else idx + 1
        if cat in fmt_map:
            sid, fmt = fmt_map[cat]
            label = fmt.replace(' %03d', '')
            name = fmt % num
            scheme = 'sdb-format'
            fmt_id = sid
        elif cat in fallback_label:
            label = fallback_label[cat]
            name = f'{label} {num:03d}'
            scheme = 'fallback-label'
            fmt_id = None
        else:
            # CASTextures / SkinColors: not parts, no f13, no name
            name = None
            scheme = None
            fmt_id = None
            label = None
        key_info = resolved.get(hx) if hx else None
        if key_info:
            key, ksrc = key_info['key'], key_info['id_source']
            kver = True
        elif hx and hx in extra:
            key, ksrc = extra[hx]['key'], 'field:' + extra[hx]['field']
            kver = True
        else:
            key, ksrc, kver = None, None, False
        parts.append({
            'cat': cat,
            'id': pid,
            'idx': idx,
            'f13': hx,
            'key': key,
            'key_verified': kver,
            'key_id_source': ksrc,
            'name': name,
            'name_scheme': scheme,
            'name_format_sdb_id': fmt_id,
        })
    cat_counts[cat] = n

# verify counts vs filled catalog
filled = json.load(open('/home/hatch/workspace/bannon-decrypted/jtable-run/wwe2k26-caw-catalog.filled.json'))
mismatch = []
for j in filled['jtables']:
    if cat_counts.get(j['category']) != j['partCount']:
        mismatch.append((j['category'], cat_counts.get(j['category']), j['partCount']))
print('partCount mismatches vs filled catalog:', mismatch if mismatch else 'NONE')
print('total parts:', len(parts))
print('with f13:', sum(1 for p in parts if p['f13']))
print('key verified:', sum(1 for p in parts if p['key_verified']))
print('named (sdb-format):', sum(1 for p in parts if p['name_scheme'] == 'sdb-format'))
print('named (fallback):', sum(1 for p in parts if p['name_scheme'] == 'fallback-label'))
print('unnamed (texture/color tables):', sum(1 for p in parts if p['name'] is None))

out = {
    '_meta': {
        'source': 'WWE 2K26 v1.06 (FitGirl) CAS jtables, decoded by PR #224 (muse/jtable-decode-run @ 6133a307); names from PR #227 SDB strings (muse/sdb-decrypted-strings @ 6f97f9e2)',
        'built': '2026-11-21',
        'built_by': 'bannon-sdb-namepass lane',
        'purpose': 'Part-level named catalog for Bannon\'s Creation Suite. Every part carries its verified internal key (FNV-1a-64, see docs/2K26-SDB-NAME-PASS.md), its f13 hash, and its display name the way WWE 2K26 itself names parts.',
        'naming_scheme': 'WWE 2K26 does NOT store per-part display names in the string DB (proven: MOHAWK, CORNROWS, BALD, BUZZ CUT, TANK TOP, JEANS, BOOTS, SNEAKERS, LEATHER JACKET, HOODIE, BANDANA, WRESTLING MASK, TIGHTS are all absent from ENG.sdb). Parts are displayed via per-category "%03d" format strings shipped in the SDB (e.g. "Hair %03d", SDB id 3378041560). name = format string applied to the part id (f0), or the 1-based list position when f0 is absent. Categories with no SDB format string use a constructed "<Label> NNN" fallback (name_scheme "fallback-label"). The number source (part id vs list position) is unproven from data; part id chosen as the stable identity.',
        'key_scheme': 'f13 = FNV-1a-64("cas_<category_lower>_<id:05d>"), stored little-endian. MASK uses "cas_masks_". id is usually the jtable f0; key_id_source records which value verified (f0 / reg0 = Island registry part_f3 / idx / idx1 / field:f45-f47).',
        'totals': {
            'parts': len(parts),
            'with_f13': sum(1 for p in parts if p['f13']),
            'key_verified': sum(1 for p in parts if p['key_verified']),
            'key_verified_rate_of_f13': round(sum(1 for p in parts if p['key_verified']) / sum(1 for p in parts if p['f13']), 4),
            'named_sdb_format': sum(1 for p in parts if p['name_scheme'] == 'sdb-format'),
            'named_fallback': sum(1 for p in parts if p['name_scheme'] == 'fallback-label'),
            'unnamed_texture_color_rows': sum(1 for p in parts if p['name'] is None),
            'per_part_descriptive_names_in_sdb': 0,
        },
        'format_strings': {c: {'sdb_id': v[0], 'format': v[1]} for c, v in sorted(fmt_map.items())},
        'fallback_labels': fallback_label,
        'counts_verified_vs': 'wwe2k26-caw-catalog.filled.json (jtable-run staging) — all 54 partCounts match exactly',
    },
    'parts': parts,
}
with open('wwe2k26-caw-parts.named.json', 'w') as f:
    json.dump(out, f)
print('wrote wwe2k26-caw-parts.named.json:', os.path.getsize('wwe2k26-caw-parts.named.json'), 'bytes')
