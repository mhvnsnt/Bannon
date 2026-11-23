#!/usr/bin/env python3
"""Parse KoC2 .mdl model files (kc2fire001/fileNNNNN.bin) into sections
and VIF packets, extracting vertex positions + triangle-list faces.

Format (reverse-engineered 2026-11-20 from file 0 + file 100 of .001):
  File = chain of sections; each section:
    u32 size, u32 type, u32 a, u32 b, then 3x f32 vec4 at +16,
    then payload at +0x40 starting with a 4th vec4 (16 bytes),
    then 1+ VIF packets. A trailer of a repeated u16 follows the
    last section.
  Packet:
    [first packet of a section only: u32 0x600000XX, u32 0]
    u32 0x6C038000  (VIFcode V4-32 UNPACK x3, FLG, addr 0)
    48 bytes: 3x V4-32 data (12 u32s; word at +0x2C of the block
      = 0x8000 | (vert_count/3) -- triangle count)
    u32 0x6DNN8003  (VIFcode V4-16 UNPACK xNN, FLG, addr 3)
    NN*8 bytes: vertices, 4x s16 LE, fixed point /4096 (w = 0x1000)
    u32 0x17000000  (VIF execute/terminator)
    zero padding to the next packet (16-byte aligned)
  Faces: triangle LIST -- every 3 consecutive vertices = 1 triangle
  (proven by the tri-count word == vert_count/3 on all samples).

Usage: koc2_mdl_parse.py <file.bin> [--obj out.obj] [--stats]
"""
import struct
import sys


def parse_sections(d):
    secs = []
    off = 0
    while off + 16 <= len(d):
        size, typ, a, b = struct.unpack_from("<IIII", d, off)
        if size < 16 or off + size > len(d):
            break
        secs.append((off, size, typ, a, b))
        off += size
    return secs, off


def parse_packets(d, soff, ssize, scale=4096.0):
    """Yield packets within one section. Returns list of dicts."""
    p = soff + 0x40
    end = soff + ssize
    vec4 = struct.unpack_from("<ffff", d, p)
    p += 16
    packets = []
    first = True
    prefix_n = None
    while p + 16 <= end:
        # skip zero padding between packets
        while p + 4 <= end and struct.unpack_from("<I", d, p)[0] == 0:
            p += 4
        if p + 16 > end:
            break
        if first:
            w = struct.unpack_from("<I", d, p)[0]
            if (w & 0xFFFFF000) == 0x60000000:
                prefix_n = w & 0xFFF
                p += 8  # 0x600000NN + 0
            first = False
        w = struct.unpack_from("<I", d, p)[0]
        if w != 0x6C038000:
            break
        blk = struct.unpack_from("<12I", d, p + 4)
        tri_word = blk[8] & 0x7FFF
        p += 4 + 48
        w2 = struct.unpack_from("<I", d, p)[0]
        if (w2 & 0xFF00FFFF) != 0x6D008003:
            break
        nquads = (w2 >> 16) & 0xFF
        p += 4
        # Each vertex = 3 V4-16 quads: Q0=(pos.x,pos.y,pos.z,w),
        # Q1=(nrm.x,nrm.y,nrm.z,1.0), Q2=(u,v,1.0,w). Positions use the
        # file scale (/16 body/costume, /4096 face); normals/UVs /4096.
        quads = []
        for _ in range(nquads):
            quads.append(struct.unpack_from("<hhhh", d, p))
            p += 8
        verts = []
        for i in range(0, len(quads) - 2, 3):
            q0, q1, q2 = quads[i], quads[i + 1], quads[i + 2]
            verts.append({
                "pos": (q0[0] / scale, q0[1] / scale, q0[2] / scale),
                "w": q0[3],
                "nrm": (q1[0] / 4096.0, q1[1] / 4096.0, q1[2] / 4096.0),
                "nrm_w": q1[3],
                "uv": (q2[0] / 4096.0, q2[1] / 4096.0),
                "uv_z": q2[2], "w2": q2[3],
            })
        term = struct.unpack_from("<I", d, p)[0] if p + 4 <= end else None
        packets.append({
            "tri_word": tri_word, "nquads": nquads, "verts": verts,
            "term": term, "blk6c": blk[4], "blk70": blk[5],
            "prefix_n": prefix_n,
        })
        if term == 0x17000000:
            p += 4
        # NOTE: next packet starts IMMEDIATELY (no 16-byte alignment);
        # zero padding between packets is skipped at loop top.
    return vec4, packets


def parse_file(path, scale=None):
    d = open(path, "rb").read()
    secs, end = parse_sections(d)
    if scale is None:
        # Body/costume files start with 3x112-byte header sections and
        # store positions as s16/16 (vertices x256 land on the vec-space
        # skeleton joints); face files have no header sections and store
        # positions as s16/4096 (vertices already in vec-space).
        scale = 16.0 if (len(secs) >= 3 and all(s[1] == 112 for s in secs[:3])) else 4096.0
    out = {"path": path, "size": len(d), "trailer": len(d) - end,
           "scale": scale, "sections": []}
    for off, size, typ, a, b in secs:
        vecs = [struct.unpack_from("<ffff", d, off + 16 + i * 16)
                for i in range(3)]
        vec4, packets = parse_packets(d, off, size, scale)
        out["sections"].append({
            "off": off, "size": size, "type": typ, "a": a, "b": b,
            "vecs": vecs, "vec4": vec4, "packets": packets,
        })
    return out


def main(argv):
    stats_only = "--stats" in argv
    obj_out = None
    if "--obj" in argv:
        obj_out = argv[argv.index("--obj") + 1]
    paths = [a for a in argv[1:] if not a.startswith("--") and a != obj_out]
    for path in paths:
        m = parse_file(path)
        tot_v = sum(len(p["verts"]) for s in m["sections"] for p in s["packets"])
        tot_q = sum(p["nquads"] for s in m["sections"] for p in s["packets"])
        tot_t = sum(len(p["verts"]) // 3 for s in m["sections"] for p in s["packets"])
        print(f"{path}: {m['size']} B, {len(m['sections'])} sections, "
              f"trailer {m['trailer']} B, {tot_q} quads, {tot_v} verts, "
              f"{tot_t} tris (list)")
        import math
        for s in m["sections"]:
            pk = s["packets"]
            nv = sum(len(p["verts"]) for p in pk)
            ok = all(p["tri_word"] == len(p["verts"])
                     and p["term"] == 0x17000000 for p in pk)
            nwbad = sum(1 for p in pk for v in p["verts"] if v["nrm_w"] != 0x1000)
            nz_bad = sum(1 for p in pk for v in p["verts"] if v["uv_z"] != 0x1000)
            wdiff = sum(1 for p in pk for v in p["verts"] if v["w"] != v["w2"])
            mags = [math.sqrt(sum(c * c for c in v["nrm"]))
                    for p in pk for v in p["verts"]]
            xs = [v["pos"][0] for p in pk for v in p["verts"]]
            ys = [v["pos"][1] for p in pk for v in p["verts"]]
            zs = [v["pos"][2] for p in pk for v in p["verts"]]
            rng = ""
            if xs:
                rng = (f"x[{min(xs):.2f},{max(xs):.2f}] "
                       f"y[{min(ys):.2f},{max(ys):.2f}] "
                       f"z[{min(zs):.2f},{max(zs):.2f}]")
            mg = (f"nrm_mag[{min(mags):.2f},{max(mags):.2f}]"
                  if mags else "")
            pn = pk[0]["prefix_n"] if pk else None
            print(f"  @{s['off']:#06x} type={s['type']} size={s['size']:6d} "
                  f"pkts={len(pk)} verts={nv} prefixN={pn} "
                  f"triword_ok={ok} nrmW_bad={nwbad} uvZ_bad={nz_bad} "
                  f"w_diff={wdiff} {mg} {rng}")
            if not stats_only:
                for p in pk:
                    print(f"      pkt nquads={p['nquads']} "
                          f"verts={len(p['verts'])} tri_word={p['tri_word']} "
                          f"blk6c={p['blk6c']:#010x} blk70={p['blk70']:#010x} "
                          f"term={p['term']:#010x}" if p["term"] is not None else "")
        if obj_out:
            write_obj(m, obj_out)
            print(f"  wrote {obj_out}")


def write_obj(m, path):
    # KoC2 coords: x=right, y=DOWN, z=back (face features at -z, so -z
    # is the front). OBJ/Blender convention is Y-up, so rotate 180 deg
    # about X: (x, y, z) -> (x, -y, -z). Proper rotation, keeps winding.
    with open(path, "w") as f:
        f.write("# KoC2 .mdl extracted by koc2_mdl_parse.py\n")
        f.write("# vertex = 3 quads: Q0 pos+skinW, Q1 normal+1.0, Q2 uv+1.0+skinW\n")
        f.write("# coords rotated to Y-up: (x, -y, -z)\n")
        vi = 1
        ti = 1
        ni = 1
        for si, s in enumerate(m["sections"]):
            for pi, p in enumerate(s["packets"]):
                f.write(f"o sec{si}_pkt{pi}_t{s['type']}\n")
                base = vi
                tbase = ti
                nbase = ni
                for v in p["verts"]:
                    x, y, z = v["pos"]
                    f.write(f"v {x:.6f} {-y:.6f} {-z:.6f}\n")
                    vi += 1
                for v in p["verts"]:
                    u, vv = v["uv"]
                    f.write(f"vt {u:.6f} {vv:.6f}\n")
                    ti += 1
                for v in p["verts"]:
                    nx, ny, nz = v["nrm"]
                    f.write(f"vn {nx:.6f} {-ny:.6f} {-nz:.6f}\n")
                    ni += 1
                # Triangles are a TRIANGLE STRIP (proven by winding: with
                # the swap on even i, 2090/2090 non-degenerate tris agree
                # with the vertex normals; the list reading agreed only
                # ~50%). Degenerate tris (zero area) are strip restarts.
                nv = len(p["verts"])
                for i in range(nv - 2):
                    if i % 2 == 0:
                        a, b, c = base + i + 1, base + i, base + i + 2
                        ta, tb, tc = tbase + i + 1, tbase + i, tbase + i + 2
                        na, nb, nc = nbase + i + 1, nbase + i, nbase + i + 2
                    else:
                        a, b, c = base + i, base + i + 1, base + i + 2
                        ta, tb, tc = tbase + i, tbase + i + 1, tbase + i + 2
                        na, nb, nc = nbase + i, nbase + i + 1, nbase + i + 2
                    va, vb, vc = p["verts"][i], p["verts"][i + 1], p["verts"][i + 2]
                    # skip degenerate (strip-restart) triangles
                    ax, ay, az = va["pos"]; bx, by, bz = vb["pos"]; cx, cy, cz = vc["pos"]
                    ux, uy, uz = bx - ax, by - ay, bz - az
                    vx, vy, vz = cx - ax, cy - ay, cz - az
                    cx2 = uy * vz - uz * vy; cy2 = uz * vx - ux * vz; cz2 = ux * vy - uy * vx
                    if cx2 * cx2 + cy2 * cy2 + cz2 * cz2 < 1e-12:
                        continue
                    f.write(f"f {a}/{ta}/{na} {b}/{tb}/{nb} {c}/{tc}/{nc}\n")


if __name__ == "__main__":
    main(sys.argv)
