#!/usr/bin/env python3
"""Lane (c): decode MoveSetPatch.jsfb (536B) and fold it into the 2K26
moveset library (the landing copy under staging/movesets/).

Decoded structure (verified by hand against the raw bytes + the
CharMoveSetDataTable dump in movesets_raw.json):
  root.f0: vector of 9 patch records {char_id u16, slot u16, payload}
  payload: {new: -> {move_id u16}, expected: -> {move_id u16}}
  root.f1: 1 header record {sentinel u16=0xFFFE, version u8=23, payload}
           (metadata only — NOT applied as a moveset change; see report)
  root.f2: empty vector

Semantics (established by cross-check against the live table):
  conditional patch — for (char, slot): if the current move == expected,
  set it to new; otherwise leave it. Evidence: expected == current in 5
  of 6 filled cases; the 3 non-matching records (slot 34 x3) are exactly
  the ones where the table has since moved on (58508 / empty / empty).
  A record with NO char_id (absent f0 -> 0) is a wildcard: it applies to
  every character whose slot matches (34 chars at slot 181).
  The reverse reading (new==expected-current, i.e. already-applied) fails
  on those 3 records, so the patch is LIVE, not vestigial.

Fold-in: applies the patch to the landing copy of the library
(staging/movesets/), writes the decoded patch + application report to
staging/movesets/moveset-patch.json, and appends a note to the library
README. The source dump (movesets_raw.json) is left pristine (pre-patch
record); the library files carry the patched data + a file-level
"moveset_patch_applied" note on each changed file.
"""
import json, os, shutil, struct, sys

WORK = os.path.dirname(os.path.abspath(__file__))
PATCH_SRC = '/home/hatch/workspace/moveset-library-2k/work/vm-data/MoveSetPatch.jsfb'
LIB_SRC = '/home/hatch/workspace/bannon-2k26-movesets/out/library'
STAGE_LIB = os.path.join(WORK, 'staging', 'movesets')
RAW = '/home/hatch/workspace/bannon-2k26-movesets/out/movesets_raw.json'

d = open(PATCH_SRC, 'rb').read()
N = len(d)

def u32(o): return struct.unpack_from('<I', d, o)[0]
def i32(o): return struct.unpack_from('<i', d, o)[0]
def u16(o): return struct.unpack_from('<H', d, o)[0]

def vtable_ok(vt):
    if vt < 0 or vt + 4 > N:
        return False
    vlen, olen = u16(vt), u16(vt + 2)
    if vlen < 4 or vlen > 64 or vlen % 2 or olen < 4 or olen > 512:
        return False
    if vt + vlen > N:
        return False
    nf = (vlen - 4) // 2
    return all((lambda o: o == 0 or 4 <= o < olen)(u16(vt + 4 + 2*i)) for i in range(nf))

def read_vtable(tpos):
    vt = tpos - i32(tpos)
    vlen, olen = u16(vt), u16(vt + 2)
    nf = (vlen - 4) // 2
    return vt, olen, [u16(vt + 4 + 2*i) for i in range(nf)]

def follow_table(tpos, fo):
    fp = tpos + fo
    return fp + u32(fp)

def leaf_u16(tpos):
    """A 1-field table holding one u16 (or a 2-field table whose f0 is it)."""
    _, olen, offs = read_vtable(tpos)
    fo = offs[0]
    assert fo != 0, 'leaf has no f0'
    return u16(tpos + fo)

def payload_pair(tpos):
    """Payload table: two fields, each EITHER an inline u16 (field size 2,
    as in the header's payload table) OR a uoffset to a leaf u16 table
    (field size 4, as in the 9 patch records; rec0's second field spans
    6 bytes = 4-byte uoffset + 2 pad bytes). Returns (new, expected)."""
    _, olen, offs = read_vtable(tpos)
    assert len(offs) == 2 and offs[0] and offs[1], 'payload shape'
    vals = []
    for fi, fo in enumerate(offs):
        nxt = [x for x in offs if x > fo] + [olen]
        sz = min(nxt) - fo
        fp = tpos + fo
        if sz == 2:
            vals.append(u16(fp))
        else:  # 4-byte uoffset (sz 4, or 6 with trailing pad on rec0)
            vals.append(leaf_u16(fp + u32(fp)))
    return vals[0], vals[1]

def main():
    root = u32(0)
    assert d[4:8] == b'Move', d[4:8]
    _, _, roffs = read_vtable(root)
    # root.f0: vector of patch records
    vec = follow_table(root, roffs[0])
    n = u32(vec)
    records = []
    for i in range(n):
        ep = vec + 4 + 4*i
        tpos = ep + u32(ep)
        _, _, offs = read_vtable(tpos)
        char_id = u16(tpos + offs[0]) if offs[0] else None
        slot = u16(tpos + offs[1])
        new, exp = payload_pair(follow_table(tpos, offs[2]))
        records.append({'char_id': char_id, 'slot': slot,
                        'new_move_id': new, 'expected_move_id': exp})
    # root.f1: header (1 record, different table shape)
    vec1 = follow_table(root, roffs[1])
    n1 = u32(vec1)
    headers = []
    for i in range(n1):
        ep = vec1 + 4 + 4*i
        tpos = ep + u32(ep)
        _, _, offs = read_vtable(tpos)
        # f0 u16 @offs[0], f1 u8 @offs[1], f2 table @offs[2]
        h0 = u16(tpos + offs[0]) if offs[0] else None
        h1 = d[tpos + offs[1]] if offs[1] else None
        new, exp = payload_pair(follow_table(tpos, offs[2]))
        headers.append({'field0_u16': h0, 'field1_u8': h1,
                        'new_move_id': new, 'expected_move_id': exp})
    # root.f2: empty vector
    vec2 = follow_table(root, roffs[2])
    assert u32(vec2) == 0, 'root.f2 not empty'
    print('decoded %d patch records, %d header records' % (len(records), len(headers)))
    for r in records:
        print('  ', r)
    print('   header:', headers)

    # ---- fold-in ----
    if os.path.exists(STAGE_LIB):
        shutil.rmtree(STAGE_LIB)
    shutil.copytree(LIB_SRC, STAGE_LIB)
    print('library copied to', STAGE_LIB)

    # move display names as the library itself uses them (most consistent):
    # scan all moveset files for move_id -> (display_name, name_status)
    lib_moves = {}
    ms_dir = os.path.join(STAGE_LIB, 'movesets', '2k26')
    files = sorted(os.listdir(ms_dir))
    docs = {}
    for fn in files:
        doc = json.load(open(os.path.join(ms_dir, fn)))
        docs[fn] = doc
        for s in doc['moveset_2k26_shape']['slots']:
            prev = lib_moves.get(s['move_id'])
            if prev is None or (prev[0] is None and s['display_name'] is not None):
                lib_moves[s['move_id']] = (s['display_name'], s['name_status'])
    # fall back to 2k26-moves.json for move_ids unused in any moveset
    moves2k = json.load(open(os.path.join(STAGE_LIB, '2k26-moves.json')))
    for e in moves2k['moves']:
        mid = e['source']['move_id']
        prev = lib_moves.get(mid)
        if prev is None or (prev[0] is None and e['display_name'] is not None):
            lib_moves[mid] = (e['display_name'], e['name_status'])

    raw = json.load(open(RAW))
    by_char = {e['char_id']: e for e in raw}
    fn_by_char = {}
    for fn, doc in docs.items():
        fn_by_char[doc['char_id_2k26']] = fn

    applied, skipped = [], []
    for r in records:
        targets = [r['char_id']] if r['char_id'] is not None else sorted(fn_by_char)
        for ch in targets:
            fn = fn_by_char.get(ch)
            if fn is None:
                continue
            doc = docs[fn]
            slots = doc['moveset_2k26_shape']['slots']
            ent = next((s for s in slots if s['slot'] == r['slot']), None)
            cur = ent['move_id'] if ent else None
            if cur == r['expected_move_id']:
                dn, ns = lib_moves.get(r['new_move_id'], (None, 'unnamed'))
                ent['move_id'] = r['new_move_id']
                ent['display_name'] = dn
                ent['name_status'] = ns
                note = {'slot': r['slot'], 'from_move_id': cur,
                        'to_move_id': r['new_move_id'],
                        'to_display_name': dn, 'source': 'MoveSetPatch.jsfb'}
                doc.setdefault('moveset_patch_applied', []).append(note)
                applied.append({'char_id': ch, 'slot': r['slot'],
                                'from_move_id': cur, 'to_move_id': r['new_move_id'],
                                'to_display_name': dn})
            else:
                skipped.append({'char_id': ch, 'slot': r['slot'],
                                'current_move_id': cur,
                                'expected_move_id': r['expected_move_id'],
                                'reason': 'current != expected; patch does not apply'})
    applied.sort(key=lambda a: (a['char_id'], a['slot']))
    skipped.sort(key=lambda a: (a['char_id'], a['slot']))
    changed_files = sorted({fn_by_char[a['char_id']] for a in applied})
    for fn in changed_files:
        with open(os.path.join(ms_dir, fn), 'w') as f:
            json.dump(docs[fn], f, indent=1)
    print('applied %d slot changes across %d files; skipped %d (condition failed)' % (
        len(applied), len(changed_files), len(skipped)))

    report = {
        'format': 'bannon-2k26-moveset-patch v1',
        'source_file': 'MoveSetPatch.jsfb (536 bytes, md5 f568d7fecadee0c23c3b147c19e9d860)',
        'source_archive': 'bakedfile02/Roster (via moveset-library-2k/work/vm-data/)',
        'decoded': '2026-11-22, lane (c) full-2K26-pull',
        'semantics': 'conditional patch: for (char_id, slot), if current move == expected_move_id, set to new_move_id. A record with no char_id (absent f0) is a wildcard over all 673 movesets. The header record (root.f1) is metadata (sentinel 0xFFFE, version byte 23, payload {40002, 50236}) and is NOT applied as a moveset change.',
        'evidence': 'expected == current in 5 of 6 filled cases; the 3 slot-34 records fail their condition (currents 58508/empty/empty), which rules out the already-applied reading and confirms the patch is live.',
        'header': headers,
        'records': records,
        'applied': applied,
        'applied_count': len(applied),
        'files_changed': changed_files,
        'skipped': skipped,
        'skipped_count': len(skipped),
        'note': 'movesets_raw.json (the CharMoveSetDataTable dump) is the PRE-patch record and is left unchanged; the library moveset files under movesets/2k26/ carry the patched data, each changed file noting its edits in moveset_patch_applied.',
    }
    with open(os.path.join(STAGE_LIB, 'moveset-patch.json'), 'w') as f:
        json.dump(report, f, indent=1)
    # README note
    readme = os.path.join(STAGE_LIB, 'README.md')
    with open(readme, 'a') as f:
        f.write('\n## MoveSetPatch.jsfb (folded in 2026-11-22, lane (c))\n\n')
        f.write('The game\'s `MoveSetPatch.jsfb` (536 bytes, 9 records) is a conditional\n')
        f.write('patch: for (char, slot), if the current move equals the record\'s\n')
        f.write('expected move, it is replaced by the record\'s new move. Applied here:\n')
        f.write('%d slot changes across %d files (see `moveset-patch.json` for the\n' % (len(applied), len(changed_files)))
        f.write('full decode + per-slot record). Records whose condition failed\n')
        f.write('(the three slot-34 records) were left unchanged, as the game would.\n')
    print('report written to staging/movesets/moveset-patch.json')
    return report

if __name__ == '__main__':
    main()
