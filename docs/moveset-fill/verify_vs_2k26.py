#!/usr/bin/env python3
"""Verify the moveset fill against REAL WWE 2K26 movesets.

Decodes all 673 wrestlers' 358-slot movesets from CharMoveSetDataTable.jsfb
(FlatBuffers, helpers copied from jsfb_stage3.py), resolves move IDs to names
via cam_moves.json, identifies Nakamura (Kinshasa) / Tanahashi (High Fly Flow)
/ The Rock (charId 100), and breaks down real 2K26 movesets vs our filled
movesets by the SAME slot-range map (the fill pipeline's SLOT_RANGES +
SYSTEM_RANGES, imported — never a copied list, so it cannot drift).

Usage: python3 verify_vs_2k26.py
Outputs: real2k26_movesets.json + comparison printed to stdout.
"""
import json, struct, sys, os
from collections import Counter, defaultdict

BASE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, BASE)
from fill_movesets import SLOT_RANGES, SYSTEM_RANGES  # noqa: E402
VM = os.path.expanduser('~/workspace/moveset-library-2k/work/vm-data')
ALL_RANGES = SLOT_RANGES + SYSTEM_RANGES

def u32(d, o): return struct.unpack_from('<I', d, o)[0]
def i32(d, o): return struct.unpack_from('<i', d, o)[0]
def u16(d, o): return struct.unpack_from('<H', d, o)[0]

def read_vtable(d, tpos):
    so = i32(d, tpos)
    vt = tpos - so
    vlen, olen = struct.unpack_from('<HH', d, vt)
    nfields = (vlen - 4) // 2
    offs = struct.unpack_from(f'<{nfields}H', d, vt + 4) if nfields else ()
    return vt, vlen, olen, list(offs)

def root_vector(d):
    root_off = u32(d, 0)
    _, _, _, offs = read_vtable(d, root_off)
    vec_pos = root_off + offs[0]
    vec = vec_pos + u32(d, vec_pos)
    return vec, u32(d, vec)

def get_entry(d, vec, i):
    epos = vec + 4 + 4 * i
    return epos + u32(d, epos)

def follow(d, tpos, fo):
    fp = tpos + fo
    return fp + u32(d, fp)


def range_of(slot):
    for lo, hi, sit, ban, kind in ALL_RANGES:
        if lo <= slot <= hi:
            return sit
    return None

def decode_all(path):
    d = open(path, 'rb').read()
    vec, count = root_vector(d)
    out = {}  # charId -> {'slots': [...], 'f2': [...]}
    for idx in range(count):
        tpos = get_entry(d, vec, idx)
        _, _, _, offs = read_vtable(d, tpos)
        if not offs or offs[0] == 0:
            continue
        cid = u16(d, tpos + offs[0])
        if len(offs) < 2 or offs[1] == 0:
            continue
        ms = follow(d, tpos, offs[1])
        _, _, _, moffs = read_vtable(d, ms)
        if not moffs or moffs[0] == 0:
            continue
        v0 = follow(d, ms, moffs[0])
        cnt0 = u32(d, v0)
        slots = []
        for s in range(cnt0):
            spos = v0 + 4 + 4 * s
            st = spos + u32(d, spos)
            _, _, olen, soffs = read_vtable(d, st)
            mid = None
            if soffs and soffs[0]:
                mid = u16(d, st + soffs[0])
            slots.append(mid)
        # f2: vec of 36 scalars (finisher/signature assignments)
        f2 = []
        if len(moffs) > 2 and moffs[2]:
            v2 = follow(d, ms, moffs[2])
            c2 = u32(d, v2)
            f2 = [u32(d, v2 + 4 + 4 * k) for k in range(c2)]
        out[cid] = {'slots': slots, 'f2': f2}
    return out

def breakdown(slots, name_of, label):
    """slots: list of move IDs (real 2K26). Per-RANGE counts (ranges are keyed
    by (lo,hi), not by situation label — several ranges share a label)."""
    filled = sum(1 for m in slots if m is not None and m != 65535)
    print(f"\n== {label}: {filled}/358 filled ==")
    for lo, hi, sit, ban, kind in ALL_RANGES:
        got = [(s, name_of(slots[s])) for s in range(lo, hi + 1)
               if slots[s] is not None and slots[s] != 65535]
        size = hi - lo + 1
        samples = ', '.join(n for _, n in got[:3]) if got else '-'
        print(f"  [{lo:3d}-{hi:3d}] {sit:26s} {len(got):2d}/{size:<2d}  {samples}")
    unmapped = [(s, name_of(slots[s])) for s in range(len(slots))
                if slots[s] is not None and slots[s] != 65535 and range_of(s) is None]
    if unmapped:
        print(f"  (outside fillable map: {len(unmapped)} filled, e.g. {unmapped[:5]})")

def main():
    print("Loading cam_moves.json ...")
    cam = json.load(open(os.path.join(VM, 'cam_moves.json')))
    # f1 values collide across records; prefer a REAL name (not TBD/None).
    names_by_id = defaultdict(list)
    for r in cam:
        f1 = r.get('f1')
        nm = r.get('name')
        if f1 is not None and f1 != 65535 and nm:
            names_by_id[f1].append(nm)
    name_of_id = {}
    for f1, nms in names_by_id.items():
        real = [n for n in nms if n != 'TBD']
        name_of_id[f1] = real[0] if real else nms[0]
    print(f"  {len(name_of_id)} named move IDs")

    def find_ids(pat):
        return sorted(f1 for f1, nm in name_of_id.items() if pat in nm.lower())

    print("Decoding CharMoveSetDataTable.jsfb ...")
    all_ms = decode_all(os.path.join(VM, 'CharMoveSetDataTable.jsfb'))
    print(f"  {len(all_ms)} wrestlers decoded")

    # Identify reference wrestlers by signature moves
    kinshasa = find_ids('kinshasa')
    landslide = find_ids('landslide')
    nak_moves = find_ids('nakamura')
    print(f"  Kinshasa move IDs: {kinshasa}")
    print(f"  Landslide move IDs: {landslide}")
    print(f"  Nakamura-named move IDs: {nak_moves}")
    print(f"  High Fly Flow / Tanahashi in 2K26: {find_ids('fly flow')} / {find_ids('tanahashi')}")

    def holders(ids):
        return [cid for cid, rec in all_ms.items()
                if any(m in ids for m in rec['slots'] if m is not None)]

    kin_holders = holders(kinshasa)
    # The real Nakamura: Kinshasa as FINISHER (in the f2 vector) + Landslide + Nakamura moves
    def nak_score(cid):
        rec = all_ms[cid]
        s = 0
        if any(m in kinshasa for m in rec['f2']):
            s += 10
        if any(m in landslide for m in rec['slots'] if m is not None):
            s += 5
        s += sum(1 for m in rec['slots'] if m in nak_moves)
        return s
    ranked = sorted(kin_holders, key=nak_score, reverse=True)
    print(f"  Kinshasa holders: {len(kin_holders)}; top by Nakamura score: "
          f"{[(c, nak_score(c)) for c in ranked[:5]]}")
    nak_cid = ranked[0] if ranked else None
    print(f"  charId 100 present: {100 in all_ms}")

    refs = {}
    if nak_cid is not None:
        refs['nakamura_2k26'] = {'charId': nak_cid, 'slots': all_ms[nak_cid]['slots'],
                                 'f2': all_ms[nak_cid]['f2']}
    if 100 in all_ms:
        refs['rock_2k26'] = {'charId': 100, 'slots': all_ms[100]['slots'],
                             'f2': all_ms[100]['f2']}
    fills = [sum(1 for m in r['slots'] if m is not None and m != 65535)
             for r in all_ms.values()]
    refs['_stats'] = {'n_wrestlers': len(all_ms),
                      'avg_filled': sum(fills) / len(fills),
                      'min_filled': min(fills), 'max_filled': max(fills)}
    json.dump(refs, open(os.path.join(BASE, 'real2k26_movesets.json'), 'w'), indent=1)
    print(f"  saved real2k26_movesets.json; avg fill {refs['_stats']['avg_filled']:.1f}")

    def nm(mid):
        return name_of_id.get(mid, f"#{mid}")

    for key, label in [('nakamura_2k26', 'REAL 2K26 Nakamura'),
                       ('rock_2k26', 'REAL 2K26 The Rock (charId 100)')]:
        if key in refs:
            breakdown(refs[key]['slots'], nm, label)
            f2n = [nm(m) for m in refs[key]['f2'] if m and m != 65535]
            print(f"  f2 finishers/signatures: {f2n[:8]}")

    # ---- Our filled movesets, same map ----
    for slug, label in [('shinsuke_nakamura', 'OURS Nakamura'),
                        ('hiroshi_tanahashi', 'OURS Tanahashi')]:
        path = os.path.join(BASE, 'movesets', slug + '.json')
        data = json.load(open(path))
        moves = {m['library_id']: m.get('display_name') for m in data['moves']}
        # also index by stripped prefix (library_id is sometimes source-prefixed)
        for m in data['moves']:
            lid = m['library_id']
            for p in ('2k26_', 'vpw2_', 'koc2_', 'nomercy_', 'wk2_', 'kocred_'):
                if lid.startswith(p):
                    moves.setdefault(lid[len(p):], m.get('display_name'))
        sh = data['moveset_2k26_shape']
        by_range = {}
        cats = defaultdict(Counter)
        for entry in sh['slots']:
            s = entry['slot']
            mid = entry['move_id']
            disp = moves.get(mid) or mid
            for lo, hi, sit, ban, kind in ALL_RANGES:
                if lo <= s <= hi:
                    by_range.setdefault((lo, hi), []).append((s, disp))
                    cats[(lo, hi)][entry.get('source_category', '?')] += 1
                    break
        print(f"\n== {label}: {sh['slots_assigned']}/358 assigned, "
              f"{sh['slots_clip_linked']} clip-linked, {len(data['moves'])} total moves ==")
        for lo, hi, sit, ban, kind in ALL_RANGES:
            got = by_range.get((lo, hi), [])
            size = hi - lo + 1
            samples = ', '.join(n for _, n in got[:3]) if got else '-'
            catstr = ', '.join(f"{c}:{n}" for c, n in cats[(lo, hi)].most_common(3)) if (lo, hi) in cats else ''
            print(f"  [{lo:3d}-{hi:3d}] {sit:26s} {len(got):2d}/{size:<2d}  {samples}   [{catstr}]")

    # ---- slot_topmoves spot-check: what does real 2K26 put in key slots? ----
    print("\n== What REAL 2K26 puts in key slots (top move across all 673, from slot_topmoves.json) ==")
    stm = json.load(open(os.path.join(VM, 'slot_topmoves.json')))
    for s in [0, 1, 3, 6, 8, 12, 15, 23, 33, 35, 48, 57, 62, 69, 74, 98, 100, 108, 130, 138, 144, 150, 171, 177, 184, 238, 241, 276]:
        key = str(s)
        if key in stm:
            print(f"  slot {s:3d} ({range_of(s) or 'system/unmapped':22s}): {stm[key]}")

if __name__ == '__main__':
    main()
