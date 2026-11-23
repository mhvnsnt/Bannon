#!/usr/bin/env python3
"""Stage 5: full CharMoveSetDataTable extraction for the 2K26 moveset library.

Reads the local CharMoveSetDataTable.jsfb (673 wrestlers x 358 slots) and
CharProfileTable.jsfb (922 charIds) and dumps every moveset in full:
  - 358 slot tables: move ID (f0) + optional f1/f2/f3/f4
  - f1: 5-vector, f2: 36-vector, f3: variable vector, f5: 2-vector, f6: variable
Also runs SPEC §5 gap G7: within-moveset duplicate move-ID check.
And verifies the f1/f2/f5 vector element width (u16 vs u32) against the
spec's known distributions before trusting either reading.

Writes: out/movesets_raw.json, out/g7_report.json, out/profile_charids.json
"""
import struct, sys, json, collections, os

VM = os.path.expanduser('~/workspace/moveset-library-2k/work/vm-data')
OUT = os.path.expanduser('~/workspace/bannon-2k26-movesets/out')
os.makedirs(OUT, exist_ok=True)

def u32(d, o): return struct.unpack_from('<I', d, o)[0]
def i32(d, o): return struct.unpack_from('<i', d, o)[0]
def u16(d, o): return struct.unpack_from('<H', d, o)[0]
def u64(d, o): return struct.unpack_from('<Q', d, o)[0]

def read_vtable(d, tpos):
    so = i32(d, tpos)
    vt = tpos - so
    vlen, olen = struct.unpack_from('<HH', d, vt)
    nf = (vlen - 4) // 2
    offs = struct.unpack_from(f'<{nf}H', d, vt + 4) if nf else ()
    return vt, vlen, olen, list(offs)

def follow(d, tpos, fo):
    fp = tpos + fo
    return fp + u32(d, fp)

def root_vector(d):
    root_off = u32(d, 0)
    _, _, _, offs = read_vtable(d, root_off)
    vp = root_off + offs[0]
    vec = vp + u32(d, vp)
    return vec, u32(d, vec)

def scalar_at(d, tpos, offs, olen, fi):
    """Read field fi of a table as a scalar, size from vtable layout."""
    fo = offs[fi]
    if fo == 0:
        return None
    nxt = [x for x in offs if x > fo] + [olen]
    sz = min(nxt) - fo
    fp = tpos + fo
    if sz == 1: return d[fp]
    if sz == 2: return u16(d, fp)
    if sz == 4: return u32(d, fp)
    if sz == 8: return u64(d, fp)
    return d[fp:fp+sz].hex()

def vec_vals(d, vecpos, count, width):
    if width == 2:
        return [u16(d, vecpos + 4 + 2*k) for k in range(count)]
    return [u32(d, vecpos + 4 + 4*k) for k in range(count)]

# ---------------------------------------------------------------- profiles
pd = open(os.path.join(VM, 'CharProfileTable.jsfb'), 'rb').read()
pvec, pcount = root_vector(pd)
profile_ids = []
for i in range(pcount):
    epos = pvec + 4 + 4*i
    tpos = epos + u32(pd, epos)
    _, _, _, offs = read_vtable(pd, tpos)
    profile_ids.append(u16(pd, tpos + offs[0]))
print(f'profiles: {pcount} entries, distinct charIds: {len(set(profile_ids))}, '
      f'range {min(profile_ids)}-{max(profile_ids)}')
json.dump(sorted(profile_ids), open(os.path.join(OUT, 'profile_charids.json'), 'w'))

# ------------------------------------------------------- movesets: width check
d = open(os.path.join(VM, 'CharMoveSetDataTable.jsfb'), 'rb').read()
vec, count = root_vector(d)
print(f'movesets: {count} entries')

# Width verification on the first 20 entries: try u16 and u32 for f1/f2/f5.
# Spec §1.4 (verified by the spec lane): f1 values in 29100-29125 (24 distinct),
# f2 values overlap CAMMoveData f1 (move IDs), f5 small values (payback slots).
cam = json.load(open(os.path.join(VM, 'cam_moves.json')))
cam_ids = set(m['f1'] for m in cam if 'f1' in m)
f1_16, f1_32, f2_16, f2_32, f5_16, f5_32 = [], [], [], [], [], []
for idx in range(20):
    epos = vec + 4 + 4*idx
    tpos = epos + u32(d, epos)
    _, _, _, offs = read_vtable(d, tpos)
    ms = follow(d, tpos, offs[1])
    _, _, _, moffs = read_vtable(d, ms)
    for fi, a16, a32 in ((1, f1_16, f1_32), (2, f2_16, f2_32), (5, f5_16, f5_32)):
        vp = follow(d, ms, moffs[fi])
        c = u32(d, vp)
        a16.extend(vec_vals(d, vp, c, 2))
        a32.extend(vec_vals(d, vp, c, 4))
print('f1 as u16 sample:', f1_16[:10], 'in 29100-29125:', sum(1 for v in f1_16 if 29100 <= v <= 29125), '/', len(f1_16))
print('f1 as u32 sample:', f1_32[:10], 'in 29100-29125:', sum(1 for v in f1_32 if 29100 <= v <= 29125), '/', len(f1_32))
print('f2 as u16: overlap with CAM f1:', sum(1 for v in f2_16 if v in cam_ids), '/', len(f2_16), 'sample:', f2_16[:8])
print('f2 as u32: overlap with CAM f1:', sum(1 for v in f2_32 if v in cam_ids), '/', len(f2_32), 'sample:', f2_32[:8])
print('f5 as u16 sample:', sorted(set(f5_16))[:12], ' max:', max(f5_16))
print('f5 as u32 sample:', sorted(set(f5_32))[:12], ' max:', max(f5_32))
WIDTH = 2 if sum(1 for v in f1_16 if 29100 <= v <= 29125) > sum(1 for v in f1_32 if 29100 <= v <= 29125) else 4
print(f'vector element width chosen: u{WIDTH*8}')
assert WIDTH == 2, 'width check failed: u16 expected per spec'

# ------------------------------------------------------------- full extraction
movesets = []
slot_f0_total = 0
slot_f0_present = 0
slot_f1_vals = collections.Counter()
slot_f4_vals = collections.Counter()
g7_dup_wrestlers = []   # (charId, {moveId: [slots]}) for wrestlers reusing an ID
f1_all = collections.Counter()
f2_all = collections.Counter()
f5_patterns = collections.Counter()
f3_lens = collections.Counter()
f6_lens = collections.Counter()
slot_shapes = collections.Counter()

for idx in range(count):
    epos = vec + 4 + 4*idx
    tpos = epos + u32(d, epos)
    _, _, _, offs = read_vtable(d, tpos)
    cid = u16(d, tpos + offs[0])
    ms = follow(d, tpos, offs[1])
    _, _, _, moffs = read_vtable(d, ms)
    # f0: 358 slot tables
    v0 = follow(d, ms, moffs[0])
    nslots = u32(d, v0)
    assert nslots == 358, f'char {cid}: {nslots} slots, expected 358'
    slots = []
    seen_ids = collections.defaultdict(list)
    for s in range(nslots):
        spos = v0 + 4 + 4*s
        st = spos + u32(d, spos)
        _, vl, ol, soffs = read_vtable(d, st)
        slot_shapes[(vl, ol, len(soffs))] += 1
        mid = scalar_at(d, st, soffs, ol, 0) if len(soffs) > 0 else None
        slot_f0_total += 1
        if mid is not None:
            slot_f0_present += 1
            seen_ids[mid].append(s)
            entry = {'s': s, 'mid': mid}
            if len(soffs) > 1:
                v1 = scalar_at(d, st, soffs, ol, 1)
                if v1 is not None:
                    entry['f1'] = v1
                    slot_f1_vals[v1] += 1
            if len(soffs) > 2:
                v2 = scalar_at(d, st, soffs, ol, 2)
                if v2 is not None:
                    entry['f2'] = v2
            if len(soffs) > 3:
                v3 = scalar_at(d, st, soffs, ol, 3)
                if v3 is not None:
                    entry['f3'] = v3
            if len(soffs) > 4:
                v4 = scalar_at(d, st, soffs, ol, 4)
                if v4 is not None:
                    entry['f4'] = v4
                    slot_f4_vals[v4] += 1
            slots.append(entry)
        else:
            # still record f4-only slots' f4 value distribution
            if len(soffs) > 4:
                v4 = scalar_at(d, st, soffs, ol, 4)
                if v4 is not None:
                    slot_f4_vals[v4] += 1
    dups = {m: ss for m, ss in seen_ids.items() if len(ss) > 1}
    if dups:
        g7_dup_wrestlers.append({'char_id': cid, 'dups': {str(k): v for k, v in dups.items()}})
    def read_vec(fi):
        vp = follow(d, ms, moffs[fi])
        c = u32(d, vp)
        return vec_vals(d, vp, c, WIDTH)
    f1v = read_vec(1)
    f2v = read_vec(2)
    f3v = read_vec(3)
    f5v = read_vec(5)
    f6v = read_vec(6)
    f1_all.update(f1v)
    f2_all.update(f2v)
    f5_patterns[tuple(f5v)] += 1
    f3_lens[len(f3v)] += 1
    f6_lens[len(f6v)] += 1
    movesets.append({
        'char_id': cid,
        'slots': slots,
        'f1': f1v, 'f2': f2v, 'f3': f3v, 'f5': f5v, 'f6': f6v,
    })

print(f'slots total: {slot_f0_total}, assigned: {slot_f0_present} '
      f'({100.0*slot_f0_present/slot_f0_total:.1f}%)')
print(f'G7: wrestlers reusing a move ID within their own moveset: {len(g7_dup_wrestlers)}')
print(f'f1 distinct values: {len(f1_all)}, range {min(f1_all)}-{max(f1_all)}, top: {f1_all.most_common(5)}')
print(f'f2 distinct values: {len(f2_all)}, overlap CAM f1: {sum(1 for v in f2_all if v in cam_ids)}/{len(f2_all)}')
print(f'f5 distinct patterns: {len(f5_patterns)}, top: {f5_patterns.most_common(5)}')
print(f'f3 lengths: {dict(sorted(f3_lens.items()))}')
print(f'f6 lengths: {dict(sorted(f6_lens.items()))}')
print(f'slot f4 values: {slot_f4_vals.most_common(8)}')
print(f'slot f1 values: {slot_f1_vals.most_common(15)}')
print(f'slot table shapes (top 5): {slot_shapes.most_common(5)}')
ms_ids = set(m['char_id'] for m in movesets)
print(f'moveset charIds missing a profile: {sorted(ms_ids - set(profile_ids))}')
print(f'profiles with no moveset: {len(set(profile_ids) - ms_ids)}')

json.dump(movesets, open(os.path.join(OUT, 'movesets_raw.json'), 'w'))
g7 = {
    'wrestlers_with_reuse': len(g7_dup_wrestlers),
    'total_wrestlers': count,
    'rule_2_3_3_holds': len(g7_dup_wrestlers) == 0,
    'examples': g7_dup_wrestlers[:10],
    'all': g7_dup_wrestlers,
}
json.dump(g7, open(os.path.join(OUT, 'g7_report.json'), 'w'), indent=1)
print('wrote out/movesets_raw.json + out/g7_report.json')
