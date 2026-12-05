#!/usr/bin/env python3
"""PS-1: extract the 10 x u64 values from each Body_Morph region file + BodyMorphTypes."""
import struct, collections, json, os, glob, hashlib
from deep_decode import read_vtable, root_vector, iter_records_raw, u32, raw_fields

CAS = '/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS'
BM = f'{CAS}/Body_Morph'

def extract_region(fn):
    d = open(fn, 'rb').read()
    root_off = u32(d, 0)
    _, _, _, offs = read_vtable(d, root_off)
    assert len(offs) == 1 and offs[0] == 4, (fn, offs)
    fp = root_off + 4
    vec = fp + u32(d, fp)
    cnt = u32(d, vec)
    # element size from remaining bytes
    rem = len(d) - (vec + 4)
    assert rem == cnt * 8, (fn, cnt, rem)
    vals = [struct.unpack_from('<Q', d, vec + 4 + 8*j)[0] for j in range(cnt)]
    return vals

regions = {}
all_hashes = collections.Counter()
for fn in sorted(glob.glob(f'{BM}/*/*.jsfb')):
    region = os.path.basename(os.path.dirname(fn))
    variant = os.path.basename(fn)
    vals = extract_region(fn)
    regions[f'{region}/{variant}'] = [f'{v:016x}' for v in vals]
    for v in vals:
        all_hashes[v] += 1
    print(f"{region}/{variant}: md5={hashlib.md5(open(fn,'rb').read()).hexdigest()[:12]} "
          f"hashes={[f'{v:016x}' for v in vals]}")

print(f"\ntotal distinct u64 values across 24 files: {len(all_hashes)}")
print(f"values appearing in >1 file: {sum(1 for v, c in all_hashes.items() if c > 1)}")
for v, c in all_hashes.most_common(10):
    if c > 1:
        print(f"  {v:016x} x{c}")

# min/max pair identity check per region
print("\nmin/max pair check:")
for region in sorted({os.path.basename(os.path.dirname(f)) for f in glob.glob(f'{BM}/*/*.jsfb')}):
    a = regions.get(f'{region}/{region}_00000.jsfb')
    b = regions.get(f'{region}/{region}_10000.jsfb')
    print(f"  {region}: identical={a == b}")

json.dump(regions, open('region_hashes.json', 'w'), indent=1)

# ---- BodyMorphTypes.jsfb ----
print("\n" + "=" * 78)
print("BodyMorphTypes.jsfb raw dump")
d = open(f'{BM}/BodyMorphTypes.jsfb', 'rb').read()
vec, count, fid = root_vector(d)
print(f"size={len(d)} id={fid} records={count}")
bmt = []
for i, tpos, vlen, olen, offs, rf in iter_records_raw(d, vec, count):
    rec = {'i': i, 'vlen': vlen, 'olen': olen, 'offs': offs}
    # f0: follow uoffset to vector
    if offs and offs[0]:
        fp = tpos + offs[0]
        tgt = fp + u32(d, fp)
        cnt = u32(d, tgt)
        rem = len(d) - (tgt + 4)
        raw = d[tgt+4:tgt+4+cnt*8] if cnt*8 <= rem else d[tgt+4:]
        vals = [struct.unpack_from('<Q', raw, 8*j)[0] for j in range(cnt)] if cnt*8 <= len(raw) else []
        rec['f0_vec_count'] = cnt
        rec['f0_u64s'] = [f'{v:016x}' for v in vals]
        rec['f0_raw'] = d[tgt+4:tgt+4+min(cnt*8+8, rem)].hex()
    if len(offs) > 1 and offs[1]:
        rec['f1_raw'] = rf[1].hex()
    bmt.append(rec)
    print(f"  rec {i}: vlen={vlen} olen={olen} f0_count={rec.get('f0_vec_count')} "
          f"u64s={rec.get('f0_u64s')} f1={rec.get('f1_raw')}")
json.dump(bmt, open('bodymorphtypes.json', 'w'), indent=1)

# cross-check: do BodyMorphTypes hashes appear in region files?
region_set = set(all_hashes)
print("\nBodyMorphTypes u64s vs region-file u64s:")
for rec in bmt:
    for h in rec.get('f0_u64s', []):
        print(f"  rec {rec['i']} {h}: in_region_files={int(h, 16) in region_set}")
