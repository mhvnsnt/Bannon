#!/usr/bin/env python3
"""Assemble the REAL 2K26 arena (FleetCenter) for the moveset creator
from the converted 2K26 arena GLBs (~/workspace/bannon-2k26-models/
converted/arena/, mcd2glb output from WWE 2K26 bakedfile01.cak;
verified by the 2K26 extraction lane 2026-11-21).

2K26 has NO single arstadium/arfloor mesh — the arena is modular
arena-creator parts, all in world coords with the ring at the origin
and the floor at y~0, so they drop straight into the creator scene
with no placement math (unlike the 2K19 arena, which needed a -0.85
drop). Skins are bind-pose-identity (verified for the ring parts),
so raw POSITIONs are final; the assembler strips JOINTS/WEIGHTS/
COLOR_0 and keeps POSITION/NORMAL/TEXCOORD_0.

Included (all 2K26, bakedfile01):
  fleetcenter_new  stadium shell: seating tiers, VIP boxes, upper
                   level, hallways, rafters, glass, exit signs,
                   railings, ringside fences. DROPPED: gi_blocker*
                   (6) + pasted__Arena_GI_Blocker12 — GI light
                   blockers, giant invisible-in-game boxes that would
                   render as solid walls across the bowl.
  floor            arena floor tiles + entrance carpet + stage +
                   ramp. DROPPED: GI_Proxy (coplanar lightmap dup of
                   the Stage). Z-FIGHT FIX: the floor is 3 layers of
                   coplanar planes at y=-0.03 (two giant underlay
                   planes + 9 centre tiles + carpet). Staggered
                   lifts, 1 cm apart, invisible at arena scale:
                   _ar_ground18 as-is, _ar_ground022 +0.01, centre
                   tiles +0.02, _Carpet02 +0.03.
  titantron        frame + _movie_823_Titan screen (pushed +0.02
                   toward the ring so it can't z-fight the frame's
                   front face). DROPPED: GI_Proxy, _caa_scroll.
  header           stage-header truss + 2 movie strips + ceiling
                   ropes. DROPPED: _caa_scroll (spans both strips).
  curtain          _movie_830_Curtain (the lit backdrop, gets the
                   BANNON screen texture) + ropes + truss. DROPPED:
                   Curtain_Back (coplanar with the movie plane).
  wall_l / wall_r  stage side walls: movie screen (pushed 0.02
                   toward the ring) + truss. DROPPED: _caa_scroll.

NOT included (v1): modern_ceiling_lighting (74,928 tris — the
creator camera barely sees the ceiling; the shell's Rafters cover
it), fence (37,102 tris, ramp-side), individual light fixtures,
arena/stadium_chair (single templates — a crowd needs instancing;
the creator shows empty seats), banners/signs (blank geometry
without textures; wmmr26_sign is WrestleMania-specific and doesn't
belong in a Bannon arena). All are follow-ups if the frame needs
them.

Output: app/arena/glb/arena2k26.glb
"""
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from assemble_ring2k26 import Assembler, I3, read_glb, extract_mesh, acc_array, planar_uv, SRC, OUT


def extract_mesh_merged(js, binn, mesh_name):
    """Like extract_mesh but merges ALL primitives of the mesh and
    handles non-indexed primitives (some FleetCenter meshes have no
    `indices` — positions are already expanded triangles)."""
    for m in js["meshes"]:
        if m.get("name") != mesh_name:
            continue
        pos_list, nrm_list, uv_list, idx_list = [], [], [], []
        voff = 0
        for prim in m["primitives"]:
            pos = acc_array(js, binn, prim["attributes"]["POSITION"]).astype(np.float64)
            nrm = acc_array(js, binn, prim["attributes"]["NORMAL"]).astype(np.float64)
            uv = None
            if "TEXCOORD_0" in prim["attributes"]:
                uv = acc_array(js, binn, prim["attributes"]["TEXCOORD_0"]).astype(np.float32)
            if "indices" in prim:
                idx = acc_array(js, binn, prim["indices"]).astype(np.uint32)
            else:
                idx = np.arange(len(pos), dtype=np.uint32)
            pos_list.append(pos)
            nrm_list.append(nrm)
            if uv is not None:
                uv_list.append(uv)
            idx_list.append(idx + voff)
            voff += len(pos)
        uv_all = np.concatenate(uv_list) if uv_list else None
        return (np.concatenate(pos_list), np.concatenate(nrm_list), uv_all,
                np.concatenate(idx_list))
    raise KeyError(mesh_name)

DROP_EXACT = {"GI_Proxy", "_caa_scroll", "Curtain_Back"}


def drop_name(name):
    if name in DROP_EXACT:
        return True
    if name.startswith("gi_blocker"):
        return True
    if "GI_Blocker" in name:
        return True
    return False


def add_file(a, fname, prefix, lifts=None, pushes=None, planar_names=None):
    """Add a whole source file minus the drop-list. lifts: {mesh: dy};
    pushes: {mesh: (dx, dy, dz)}; planar_names: {mesh} whose atlas UVs
    get replaced with planar 0..1 UVs (screen meshes — see planar_uv)."""
    lifts = lifts or {}
    pushes = pushes or {}
    planar_names = planar_names or set()
    js, binn = read_glb(os.path.join(SRC, fname))
    kept, dropped = 0, 0
    for m in js["meshes"]:
        name = m.get("name", "mesh")
        if drop_name(name):
            dropped += 1
            continue
        pos, nrm, uv, idx = extract_mesh_merged(js, binn, name)
        dy = lifts.get(name, 0.0)
        p = pushes.get(name, (0.0, 0.0, 0.0))
        if dy or any(p):
            pos = pos + np.array([p[0], dy + p[1], p[2]], dtype=np.float64)
        if name in planar_names:
            uv = planar_uv(pos)
        a.add(prefix + name, pos, nrm, uv, idx)
        kept += 1
    print(f"  {fname}: kept {kept}, dropped {dropped}")


def main():
    os.makedirs(OUT, exist_ok=True)
    a = Assembler()
    print("fleetcenter shell:")
    add_file(a, "fleetcenter_new__bakedfile01.glb", "shell_")
    print("floor (staggered lifts kill the coplanar z-fight):")
    floor_lifts = {"_ar_ground022": 0.01, "_Carpet02": 0.03}
    for n in ("_ar_ground02", "_ar_ground03", "_ar_ground04", "_ar_ground05",
              "_ar_ground06", "_ar_ground07", "_ar_ground08", "_ar_ground10",
              "_ar_ground11"):
        floor_lifts[n] = 0.02
    add_file(a, "floor__bakedfile01.glb", "floor_", lifts=floor_lifts)
    print("titantron:")
    add_file(a, "titantron__bakedfile01.glb", "tron_",
             pushes={"_movie_823_Titan": (0.0, 0.0, 0.02)},
             planar_names={"_movie_823_Titan"})
    print("header:")
    add_file(a, "header__bakedfile01.glb", "hdr_")
    print("curtain:")
    add_file(a, "curtain__bakedfile01.glb", "curt_")
    print("walls:")
    add_file(a, "wall_l__bakedfile01.glb", "wallL_",
             pushes={"_movie_830_StageR": (0.02, 0.0, 0.0)},
             planar_names={"_movie_830_StageR"})
    add_file(a, "wall_r__bakedfile01.glb", "wallR_",
             pushes={"_movie_830_StageR": (-0.02, 0.0, 0.0)},
             planar_names={"_movie_830_StageR"})
    a.write(os.path.join(OUT, "arena2k26.glb"))


if __name__ == "__main__":
    main()
