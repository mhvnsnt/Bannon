#!/usr/bin/env python3
"""Bulk-extract AKI AkiModel meshes to Wavefront OBJ for any AKI N64 game.

Generic version of extract_models.py (VPW2): same AkiModel format
(VPWStudio AkiModel.cs), file-table constants passed on the command line.

Usage: extract_game_models.py <rom.z64> <ft_addr_hex> <ft_bytes> <first_hex> <db.txt> <outdir>
  e.g. VPW64:   ... vpw64.z64 0xC7B578 37432 0x4AD00 VPW64.txt out/
       Revenge: ... revenge.z64 0xCE2752 30632 0xDAC50 Revenge.txt out/
"""
import json, os, re, struct, sys

sys.path.insert(0, '/home/hatch/workspace/no-mercy-reextract/full-rom/tools')
from lzss import asmik_decode  # noqa: E402


def s8(v):
    return v - 0x100 if v & 0x80 else v


class FileTable:
    def __init__(self, data, ft, first, n_entries):
        self.data, self.ft, self.first, self.n = data, ft, first, n_entries

    def entry(self, i):
        v = struct.unpack('>I', self.data[self.ft + i * 4:self.ft + i * 4 + 4])[0]
        return (v & 0xFFFFFFFE, bool(v & 1))

    def get(self, fid):
        loc, enc = self.entry(fid - 1)
        nloc, _ = self.entry(fid)
        return self.data[self.first + loc:self.first + nloc], enc

    def get_decoded(self, fid):
        raw, enc = self.get(fid)
        return asmik_decode(raw) if enc else raw


def parse_model(dec):
    if len(dec) < 8:
        return None
    scale = dec[0]
    nv = dec[1] & 0x7F
    model_type = dec[1] & 0x80
    nf = dec[2] & 0x7F
    vinf = dec[3]
    ox, oy, oz = s8(dec[4]), s8(dec[5]), s8(dec[6])
    tsize = dec[7]
    tsx = ((tsize & 0xF0) >> 4) * 8 or 64
    tsy = (tsize & 0x0F) * 8 or 64
    expect = 8 + nv * 8 + nf * 3
    if expect != len(dec) and not (expect == len(dec) - 1 and dec[-1] == 0):
        return None
    verts = []
    o = 8
    for _ in range(nv):
        x, y, z = s8(dec[o]), s8(dec[o + 1]), s8(dec[o + 2])
        u, vv = dec[o + 3], dec[o + 4]
        r, g, b = dec[o + 5], dec[o + 6], dec[o + 7]
        verts.append((x, y, z, u, vv, r, g, b))
        o += 8
    faces = []
    for _ in range(nf):
        faces.append((dec[o], dec[o + 1], dec[o + 2]))
        o += 3
    return {"scale": scale, "nverts": nv, "nfaces": nf,
            "model_type": model_type, "vinf": vinf,
            "offset": [ox, oy, oz], "texsize": [tsx, tsy],
            "verts": verts, "faces": faces}


def write_obj(path, m, tag):
    s1 = m["scale"] + 1
    ox, oy, oz = m["offset"]
    tsx, tsy = m["texsize"]
    with open(path, 'w') as f:
        f.write(f"# {tag} AkiModel exported by extract_game_models.py\n")
        f.write(f"# scale={m['scale']} vinf={m['vinf']} model_type={m['model_type']:02x}\n")
        for (x, y, z, u, vv, r, g, b) in m["verts"]:
            f.write(f"v {(x + ox) * s1} {(y + oy) * s1} {(z + oz) * s1}\n")
        for (x, y, z, u, vv, r, g, b) in m["verts"]:
            f.write(f"vt {u / tsx:.6f} {1.0 - vv / tsy:.6f}\n")
        nv = m["nverts"]
        for (a, b, c) in m["faces"]:
            if a < nv and b < nv and c < nv:
                f.write(f"f {a + 1}/{a + 1} {b + 1}/{b + 1} {c + 1}/{c + 1}\n")
    with open(path[:-4] + '.vc', 'w') as f:
        for (x, y, z, u, vv, r, g, b) in m["verts"]:
            f.write(f"{r} {g} {b}\n")


def load_db(path):
    models = {}
    for l in open(path):
        s = l.strip()
        if not s or s.startswith('#'):
            continue
        m = re.match(r'(?:\d+:)?([0-9A-Fa-f]{2,})=AkiModel;(.*)$', s)
        if m:
            models[int(m.group(1), 16)] = m.group(2).strip()
    return models


def category_of(label):
    m = re.match(r'\[([^\]]*)\]', label)
    if not m:
        return 'unlabeled'
    c = m.group(1).strip().lower().replace(' ', '_')
    return c or 'unlabeled'


def main():
    rom_path, ft_addr, ft_bytes, first, db_path, outdir = sys.argv[1:7]
    ft_addr = int(ft_addr, 16)
    first = int(first, 16)
    ft_bytes = int(ft_bytes)
    tag = os.path.basename(rom_path).split('.')[0]
    models = load_db(db_path)
    data = open(rom_path, 'rb').read()
    ft = FileTable(data, ft_addr, first, ft_bytes // 4)
    # validate table monotonicity
    prev = -1
    for i in range(ft_bytes // 4):
        loc, _ = ft.entry(i)
        if loc < prev:
            print(f"table not monotonic at entry {i}: {loc} < {prev}")
            sys.exit(1)
        prev = loc
    last, _ = ft.entry(ft_bytes // 4 - 1)
    print(f"table OK: {ft_bytes // 4 - 1} files, data ends at {first + last:#x} (ROM {len(data):#x})")
    manifest = {"models": [], "unparseable": []}
    n_ok = 0
    for fid in sorted(models):
        label = models[fid]
        cat = category_of(label)
        dec = ft.get_decoded(fid)
        m = parse_model(dec)
        sub = os.path.join(outdir, cat)
        os.makedirs(sub, exist_ok=True)
        if m is None:
            manifest["unparseable"].append({"file_id": hex(fid),
                                            "label": label,
                                            "declen": len(dec)})
            continue
        fn = f"model_{fid:04X}.obj"
        write_obj(os.path.join(sub, fn), m, tag)
        n_ok += 1
        s1 = m["scale"] + 1
        ox, oy, oz = m["offset"]
        xs = [(x + ox) * s1 for (x, y, z, u, v, r, g, b) in m["verts"]]
        ys = [(y + oy) * s1 for (x, y, z, u, v, r, g, b) in m["verts"]]
        zs = [(z + oz) * s1 for (x, y, z, u, v, r, g, b) in m["verts"]]
        manifest["models"].append({
            "file": f"{cat}/{fn}", "file_id": hex(fid), "label": label,
            "nverts": m["nverts"], "nfaces": m["nfaces"],
            "scale": m["scale"], "offset": m["offset"],
            "model_type": hex(m["model_type"]),
            "bounds": {"x": [min(xs), max(xs)], "y": [min(ys), max(ys)],
                       "z": [min(zs), max(zs)]},
        })
    json.dump(manifest, open(os.path.join(outdir, 'manifest.json'), 'w'), indent=1)
    print(f"exported {n_ok} models, {len(manifest['unparseable'])} unparseable")


if __name__ == '__main__':
    main()
