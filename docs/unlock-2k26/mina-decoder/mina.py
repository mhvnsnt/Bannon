#!/usr/bin/env python3
"""MINA (.anims) bank decoder for WWE 2K22 motion data.

Decodes the container framing completely (bank header, entry table, TBUF
entries, relocation table, track directory) and decodes constant tracks
(12-byte quat xyz) to keyframes. Bit-packed tracks are extracted raw with
their embedded (u32 32, u16 N, u16 packed, f32 step) descriptors located;
their bitstream semantics are NOT yet decoded (see DECODER.md).

Usage:
  python3 mina.py <bank.anims> [--out DIR] [--emit-clips]
"""
import struct, math, json, os, sys, hashlib

BONE_CONSTS = (0x00140001, 0x00200101)

def parse_bank(data):
    """Parse a MINA bank. Returns (entries, info)."""
    if data[:4] != b'MINA':
        raise ValueError('not a MINA bank')
    n, = struct.unpack_from('<I', data, 4)
    sizes = struct.unpack_from('<%dI' % n, data, 8)
    # index section: 10*n bytes at 8+4n, then pad to 16-byte boundary
    idx_off = 8 + 4 * n
    idx = data[idx_off:idx_off + 10 * n]
    u64s = struct.unpack_from('<%dQ' % n, idx, 0)
    u16s = struct.unpack_from('<%dH' % n, idx, 8 * n)
    off = (idx_off + 10 * n + 15) // 16 * 16
    entries = []
    for i in range(n):
        e = data[off:off + sizes[i]]
        entries.append(parse_entry(e, i))
        off += sizes[i]
    if off != len(data):
        raise ValueError(f'bank framing mismatch: entries end at {off}, file is {len(data)}')
    return entries, dict(count=n, index_u64s=u64s, index_u16s=u16s,
                         entries_start=(idx_off + 10 * n + 15) // 16 * 16)

def parse_entry(e, idx):
    """Parse one TBUF entry. Returns dict with header, payload, directory."""
    if e[:4] != b'TBUF':
        raise ValueError(f'entry {idx}: not TBUF')
    ver, decl, reloc = struct.unpack_from('<III', e, 4)
    if ver != 1 or e[16:20] != b'ANIM':
        raise ValueError(f'entry {idx}: bad TBUF/ANIM version')
    anim_ver, = struct.unpack_from('<I', e, 20)
    # Relocation table: at entry offset 16+decl; u32 entryWidth + reloc entries.
    t = 16 + decl
    entry_width, = struct.unpack_from('<I', e, t)
    rel_entries = list(e[t + 4:t + 4 + reloc * entry_width])
    # The 3 pointer slots are the first 24 bytes of the ANIM payload
    # (payload offsets 0, 8, 16); each is an i64 displacement from its own
    # field offset (dataStart = entry offset 16).
    ptrs = []
    for r in rel_entries:
        foff = 16 + r
        disp, = struct.unpack_from('<q', e, foff)
        ptrs.append(dict(field_offset=foff, displacement=disp,
                         target=foff + disp if disp else None))
    # ANIM payload excludes the 8-byte ANIM header and the reloc table.
    payload = e[24:24 + decl - 8]
    h, = struct.unpack_from('<I', payload, 24)
    cnt, v30 = struct.unpack_from('<HH', payload, 28)
    recs, dir_start = parse_directory(payload, cnt)
    return dict(index=idx, size=len(e), tbuf_version=ver, anim_version=anim_ver,
                declared=decl, reloc_count=reloc, entry_width=entry_width,
                rel_entries=rel_entries, pointers=ptrs, payload=payload,
                entry_hash=h, count=cnt, v30=v30, records=recs,
                dir_start=dir_start)

def _score_dir(payload, start, cnt):
    """Score a candidate directory start: count valid records 3+."""
    ok = 0
    offs = []
    for r in range(cnt):
        try:
            tag, bh, const, doff, zero = struct.unpack_from('<IIIII', payload, start + r * 20)
        except struct.error:
            return -1, []
        offs.append(doff)
        if r >= 3:
            if const in BONE_CONSTS and zero == 0 and 0 <= doff < len(payload):
                ok += 1
    # offsets should be non-decreasing
    mono = sum(1 for a, b in zip(offs, offs[1:]) if b >= a)
    return ok * 10 + mono, offs

def parse_directory(payload, cnt):
    """Parse the 20-byte track directory, auto-detecting its start offset.

    Standard start is payload 40 (after the 16-byte body header at 24..40),
    but some entries use a shifted grid. Returns (records, dir_start).
    Records are (tag, bone_hash, const, data_offset, zero); records 0-2 are
    a prologue with a different field arrangement.
    """
    best, best_start = -1, 40
    for start in range(32, 201, 4):
        s, _ = _score_dir(payload, start, cnt)
        if s > best:
            best, best_start = s, start
    recs = []
    for r in range(cnt):
        tag, bh, const, doff, zero = struct.unpack_from('<IIIII', payload, best_start + r * 20)
        recs.append(dict(tag=tag, bone_hash=bh, const=const,
                         offset=doff, zero=zero))
    return recs, best_start

def first_track_index(ent):
    """Index of the first real bone-track record.

    The prologue is 3 records in most entries but 4 in some (e.g. 73-record
    entries, whose directory grid starts at payload 52). A real track
    record has a tag with byte2 == 0x01, a nonzero bone hash, a bone const,
    and an in-bounds offset; find the first run of 3 consecutive such records.
    """
    recs = ent['records']
    n = len(recs)
    for r in range(n - 2):
        good = True
        for k in range(r, r + 3):
            rec = recs[k]
            if ((rec['tag'] >> 16) & 0xff) != 0x01 or rec['bone_hash'] == 0 \
                    or rec['const'] not in BONE_CONSTS \
                    or not (0 <= rec['offset'] < len(ent['payload'])):
                good = False
                break
        if good:
            # offsets must be non-decreasing across the run
            if recs[r]['offset'] <= recs[r + 1]['offset'] <= recs[r + 2]['offset']:
                return r
    return 3

def track_span(ent, r):
    """Byte span of track r's data (next offset - offset; last to payload end)."""
    recs = ent['records']
    off = recs[r]['offset']
    if r + 1 < len(recs):
        nxt = recs[r + 1]['offset']
    else:
        nxt = len(ent['payload'])
    return max(0, nxt - off)

def decode_constant_track(ent, r):
    """Decode a 12-byte constant track as quat xyz -> xyzw. Returns None if not 12B."""
    if track_span(ent, r) != 12:
        return None
    x, y, z = struct.unpack_from('<3f', ent['payload'], ent['records'][r]['offset'])
    n2 = x * x + y * y + z * z
    if n2 > 1.0001:
        return None
    w = math.sqrt(max(0.0, 1.0 - n2))
    return [x, y, z, w]

def find_descriptors(ent, r):
    """Locate embedded (u32 32, u16 N, u16 packed, f32 step) descriptors in a track's data."""
    recs = ent['records']
    off = recs[r]['offset']
    span = track_span(ent, r)
    data = ent['payload'][off:off + span]
    out = []
    idx = 0
    pat = struct.pack('<I', 32)
    while True:
        j = data.find(pat, idx)
        if j < 0 or j + 12 > len(data):
            break
        n_, packed = struct.unpack_from('<HH', data, j + 4)
        step, = struct.unpack_from('<f', data, j + 8)
        out.append(dict(at=off + j, n=n_, packed=packed, step=step))
        idx = j + 4
    return out

def bone_key(bh):
    return 'bone_0x%08x' % bh

def entry_to_clip(ent, bank_name):
    """Emit a Bannon-format clip JSON for an entry.

    Constant tracks become single-keyframe tracks (t=0). Bit-packed tracks
    are listed under _mina_undecoded with their raw span + descriptors.
    Returns (clip_dict, n_const, n_packed).
    """
    tracks = {}
    undecoded = []
    n_const = n_packed = 0
    first = first_track_index(ent)
    for r, rec in enumerate(ent['records']):
        if r < first:
            continue  # prologue records, not bone tracks
        q = decode_constant_track(ent, r)
        if q is not None:
            tracks[bone_key(rec['bone_hash'])] = [{'t': 0.0, 'q': q}]
            n_const += 1
        else:
            n_packed += 1
            undecoded.append(dict(
                record=r, bone='0x%08x' % rec['bone_hash'],
                tag='0x%08x' % rec['tag'], offset=rec['offset'],
                span=track_span(ent, r),
                descriptors=find_descriptors(ent, r)))
    dur = ent['v30'] / 60.0 if ent['v30'] else 1.0
    clip = {
        'move': '%s_entry_%d' % (bank_name, ent['index']),
        'fps': 60,
        'duration': dur,
        'loop': False,
        'performers': [{'role': 'attacker', 'tracks': tracks}],
        '_mina': {
            'entry': ent['index'], 'entry_hash': '0x%08x' % ent['entry_hash'],
            'v30': ent['v30'], 'record_count': ent['count'],
            'dir_start': ent['dir_start'], 'first_track': first,
            'constant_tracks': n_const, 'packed_tracks': n_packed,
        },
    }
    if undecoded:
        clip['_mina_undecoded'] = undecoded
    return clip, n_const, n_packed

def main():
    import argparse
    ap = argparse.ArgumentParser()
    ap.add_argument('bank')
    ap.add_argument('--out', default=None)
    ap.add_argument('--emit-clips', action='store_true')
    ap.add_argument('--only-full', action='store_true',
                    help='only emit clips whose tracks are all constant')
    args = ap.parse_args()
    data = open(args.bank, 'rb').read()
    entries, info = parse_bank(data)
    bank_name = os.path.splitext(os.path.basename(args.bank))[0]
    outdir = args.out or os.path.join(os.path.dirname(os.path.abspath(__file__)), 'out')
    os.makedirs(outdir, exist_ok=True)
    stats = dict(entries=len(entries), full_constant=0, partial=0,
                 const_tracks=0, packed_tracks=0, dir_starts={})
    for ent in entries:
        stats['dir_starts'][ent['dir_start']] = stats['dir_starts'].get(ent['dir_start'], 0) + 1
        clip, nc, np_ = entry_to_clip(ent, bank_name)
        stats['const_tracks'] += nc
        stats['packed_tracks'] += np_
        if np_ == 0 and nc > 0:
            stats['full_constant'] += 1
        elif np_ == 0:
            stats['empty'] = stats.get('empty', 0) + 1
        else:
            stats['partial'] += 1
        if args.emit_clips and (not args.only_full or np_ == 0):
            fn = os.path.join(outdir, '%s_entry_%03d.json' % (bank_name, ent['index']))
            with open(fn, 'w') as f:
                json.dump(clip, f, indent=1)
    print(json.dumps(dict(bank=os.path.basename(args.bank), sha256=hashlib.sha256(data).hexdigest(), **stats), indent=1))

if __name__ == '__main__':
    main()
