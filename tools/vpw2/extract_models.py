#!/usr/bin/env python3
"""Bulk-extract VPW2 AkiModel meshes to Wavefront OBJ.

Adapted from the No Mercy lane's wh_extract_all_models.py (same AkiModel
format, VPWStudio AkiModel.cs):
  u8 Scale, u8 numVerts (bit7 = model type), u8 numFaces (bit7 = ?),
  u8 VertexInfluence, s8 OffsetX/Y/Z, u8 TextureSize (nibbles *8),
  then numVerts x AkiVertex (s8 X/Y/Z, u8 U/V, u8 R/G/B = 8 bytes),
  then numFaces x AkiFace (u8 v1/v2/v3).
OBJ export: v (x+offx)*(scale+1); vt u,v normalized by TextureSize
nibbles (x8); f v/vt. Vertex colors in sidecar .vc.

Usage: extract_models.py <VPW2.txt> <outdir>
"""
import json, os, re, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from vpw2ft import FileTable, load_rom  # noqa: E402


def s8(v):
    return v - 0x100 if v & 0x80 else v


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


def write_obj(path, m):
    s1 = m["scale"] + 1
    ox, oy, oz = m["offset"]
    tsx, tsy = m["texsize"]
    with open(path, 'w') as f:
        f.write("# VPW2 AkiModel exported by extract_models.py\n")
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
    db_path, outdir = sys.argv[1], sys.argv[2]
    models = load_db(db_path)
    data = load_rom()
    ft = FileTable(data)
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
        write_obj(os.path.join(sub, fn), m)
        n_ok += 1
        # bounds in exported (body) space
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
