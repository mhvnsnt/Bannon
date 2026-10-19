#!/usr/bin/env python3
"""Bulk-export WWF No Mercy AKI animation bank to NPY + manifest.

Source: WWF No Mercy (USA) (Rev-A).z64
FileTable @0x16C31D8, FirstFile @0x1BD150 (= VPWStudio NoMercy_NTSC_U_11).
Clip list: every file labeled AkiAnimation in VPWStudio's FileTableDB
(NoMercy.txt, MIT) — 5,789 clips, each with its DB move/stance name.

Output:
  <outdir>/clips/anim_XXXX.npy   per-clip int16 array, shape (nframes, 26, 3)
  <outdir>/manifest.json          joint order/kinds + per-clip metadata
                                 (file_id, toki2, nframes, kind, anim_id, db_label)

NPY layout, frame = 26 joints in ORDER (see anim_extract.ORDER):
  - PivotRotation joints ("PR"): channels = [pivot_x, rotation, pivot_z]
  - OverallMovement ("OM"):       channels = [overall_x, overall_y, overall_z]
  - MovementXYZ ("MV"):           channels = [move_x, move_y, move_z]

Clip kinds: file_id < 0x3322 -> "system" (stances, walks, taunts...);
            file_id >= 0x3322 -> "move" (AnimID = file_id - 0x3322, the key
            that joins move-table entries to clips).

Usage: extract_all_anims.py <filedb.txt> <outdir>
"""
import json, os, re, sys
import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from anim_extract import (FileTable, ORDER, FIRST_ANIM, FIRST_MOVE_ANIM)

ROM = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                   '..', 'WWF No Mercy (USA) (Rev-A).z64')

def encode_frame(fr):
    out = np.zeros((26, 3), dtype=np.int16)
    o = 0
    for i, (name, kind) in enumerate(ORDER):
        if kind == "PR":
            b = fr[o:o + 4]; o += 4
            px = (b[0] << 4) | ((b[1] & 0xF0) >> 4)
            if px & 0x800: px -= 0x1000
            r = ((b[1] & 0x0F) << 4) | ((b[2] & 0xF0) >> 4)
            if r & 0x80: r -= 0x100
            pz = ((b[2] & 0x0F) << 8) | b[3]
            if pz & 0x800: pz -= 0x1000
            out[i] = (px, r, pz)
        elif kind == "OM":
            b = fr[o:o + 4]; o += 4
            ox = (b[0] << 4) | ((b[1] & 0xF0) >> 4)
            if ox & 0x800: ox -= 0x1000
            oy = ((b[1] & 0x0F) << 4) | ((b[2] & 0xF0) >> 4)
            oz = ((b[2] & 0x0F) << 8) | b[3]
            if oz & 0x800: oz -= 0x1000
            out[i] = (ox, oy, oz)
        else:
            out[i] = (fr[o], fr[o + 1], fr[o + 2]); o += 3
    assert o == 0x62
    return out

def load_db(path):
    anims = {}
    for l in open(path):
        s = l.strip()
        if not s or s.startswith('#'):
            continue
        m = re.match(r'(?:\d+:)?([0-9A-Fa-f]{2,})=AkiAnimation;(.*)$', s)
        if m:
            anims[int(m.group(1), 16)] = m.group(2).strip().lstrip(';')
    return anims

def main():
    db_path, outdir = sys.argv[1], sys.argv[2]
    anims = load_db(db_path)
    clips = os.path.join(outdir, 'clips')
    os.makedirs(clips, exist_ok=True)
    data = open(ROM, 'rb').read()
    ft = FileTable(data)
    manifest = {
        "rom": "WWF No Mercy (USA) (Rev-A).z64",
        "filetable": {"offset": hex(0x16C31D8), "first_file": hex(0x1BD150)},
        "format": "npy int16, shape (nframes, 26, 3); channels documented in FORMAT.md",
        "joints": [{"index": i, "name": n, "kind": k}
                   for i, (n, k) in enumerate(ORDER)],
        "move_anim_base": hex(FIRST_MOVE_ANIM),
        "labels_from": "VPWStudio FileTableDB NoMercy.txt (MIT)",
        "clips": [],
    }
    n_sys = n_move = n_bad = 0
    for fid in sorted(anims):
        raw, enc = ft.get(fid)
        if enc or len(raw) < 4 or (len(raw) - 4) % 98 != 0:
            n_bad += 1
            print(f"WARN: {fid:04X} does not parse as animation "
                  f"(enc={enc}, len={len(raw)})")
            continue
        nf = (len(raw) - 4) // 98
        arr = np.stack([encode_frame(raw[4 + f * 98:4 + (f + 1) * 98])
                        for f in range(nf)]).astype(np.int16)
        fn = f"anim_{fid:04X}.npy"
        np.save(os.path.join(clips, fn), arr)
        is_move = fid >= FIRST_MOVE_ANIM
        n_move += is_move
        n_sys += (not is_move)
        manifest["clips"].append({
            "file": f"clips/{fn}", "file_id": hex(fid),
            "toki2": raw[:4].hex(), "nframes": nf,
            "kind": "move" if is_move else "system",
            "anim_id": (fid - FIRST_MOVE_ANIM) if is_move else None,
            "label": anims[fid],
        })
    json.dump(manifest, open(os.path.join(outdir, 'manifest.json'), 'w'), indent=1)
    print(f"exported {len(manifest['clips'])} clips "
          f"({n_sys} system, {n_move} move), {n_bad} unparseable")

if __name__ == '__main__':
    main()
