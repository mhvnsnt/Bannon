#!/usr/bin/env python3
"""Graft a hair mesh into a target GLB (pure JSON/BIN surgery).

The target GLB is never re-exported through Blender, so nothing else in
the file changes (no 'Scene' joint, no re-export drift).

Graft: hair mesh (POSITION/NORMAL/indices from the hair GLB) + JOINTS_0 =
the head joint (J_Head by name, resolved against the target's skin) +
WEIGHTS_0 = 1.0 on every vertex, reusing the target's existing skin. New
black DoubleSide material. New node M_Hair added as a child of the default
scene's first root node, alongside the other mesh nodes.

The grafted hair is 100% head-weighted (rigid): it turns with the head.
Long-hair donors with a simulation chain (Hair_b*/Ct_sim_*) get their
chain copied at RUNTIME by the part-swap bricks (BANNON_CUSTOMIZE.setPart
/ BANNON_BODY_MORPHS.swapPart, PS-6) — this tool is the offline graft for
chain-less hair (bobs, buzz cuts, caps).

DOUBLE-GRAFT GUARD (PS-6, 2026-11-23): re-running the original script on
an already-grafted target appended a SECOND M_Hair mesh (the #268
melissa_hairswap.glb shipped with two). This tool REFUSES (exit 2, writes
nothing) when the target already carries a scene-reachable hair mesh.
--replace strips the existing hair meshes first (detach their nodes from
their parents' children lists — node/mesh/accessor arrays are untouched,
so no index shifts; the orphaned node + mesh remain as valid glTF dead
bytes), then grafts, so exactly one hair mesh renders afterwards.

Usage:
  graft_hair.py TARGET.glb HAIR.glb [--out OUT.glb] [--replace]
      [--head-joint J_Head | --head-joint 17] [--hair-mesh NAME]
      [--backup PATH | --no-backup]

  --out: write to OUT.glb instead of modifying TARGET in place.
  --head-joint: head joint by node NAME (default J_Head), or an integer
      joints-list index (e.g. 17) to use directly.
  --hair-mesh: mesh name to take from the hair GLB (default: first mesh).
  --backup: keep a copy of the pre-graft target (default: alongside the
      target as <name>_nohair.glb, only if it does not already exist).

Validates after writing: chunk lengths, bufferView bounds, JOINTS_0 <
joint count, weight sums == 1.0, mesh/node counts (before+1), and exactly
one scene-reachable hair mesh.
"""
import argparse
import json
import os
import struct
import sys

import numpy as np


def load_glb(path):
    raw = open(path, "rb").read()
    magic, _ver, _length = struct.unpack_from("<III", raw, 0)
    assert magic == 0x46546C67, f"{path}: not a GLB"
    jlen, _jt = struct.unpack_from("<II", raw, 12)
    js = json.loads(raw[20:20 + jlen])
    boff = 20 + jlen
    blen, _bt = struct.unpack_from("<II", raw, boff)
    return js, raw[boff + 8:boff + 8 + blen]


def read_accessor(js, binary, idx):
    acc = js["accessors"][idx]
    bv = js["bufferViews"][acc["bufferView"]]
    off = bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
    n = acc["count"]
    comp = acc["componentType"]
    ncomp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}[acc["type"]]
    dt = {5120: np.int8, 5121: np.uint8, 5122: np.int16, 5123: np.uint16,
          5125: np.uint32, 5126: np.float32}[comp]
    stride = bv.get("byteStride")
    if stride and stride != np.dtype(dt).itemsize * ncomp:
        raise ValueError("strided accessor not supported")
    return np.frombuffer(binary, dtype=dt, count=n * ncomp,
                         offset=off).reshape(n, ncomp)


def reachable_nodes(js):
    """Node indices reachable from any scene root (what renders)."""
    seen = set()
    stack = []
    for scene in js.get("scenes", []):
        stack.extend(scene.get("nodes", []))
    nodes = js.get("nodes", [])
    while stack:
        i = stack.pop()
        if i in seen or i < 0 or i >= len(nodes):
            continue
        seen.add(i)
        stack.extend(nodes[i].get("children", []))
    return seen


def find_hair_meshes(js):
    """Scene-reachable nodes whose mesh name contains 'hair'.

    Returns [(node_idx, mesh_idx, mesh_name)]. The mesh name (not the
    node name) is the test — a grafted node is named M_Hair and its
    mesh is named M_Hair; a native hair mesh is likewise named for its
    mesh, whatever its node is called.
    """
    reach = reachable_nodes(js)
    out = []
    for ni in sorted(reach):
        node = js["nodes"][ni]
        if "mesh" not in node:
            continue
        mesh = js["meshes"][node["mesh"]]
        if "hair" in str(mesh.get("name", "")).lower():
            out.append((ni, node["mesh"], mesh.get("name", "")))
    return out


def strip_hair_meshes(js, hair_nodes):
    """Detach hair nodes from the scene graph (no index shifts).

    Each hair node is removed from its parent node's children list, or
    from the scene root list when it is a root. The node, mesh,
    accessor and bufferView entries stay in place as dead bytes — glTF
    allows unreferenced entries, and keeping the arrays untouched means
    no index in the file moves. Returns the number of nodes detached.
    """
    parent = {}
    for ni, node in enumerate(js.get("nodes", [])):
        for c in node.get("children", []):
            parent[c] = ni
    detached = 0
    for ni, _mi, _name in hair_nodes:
        if ni in parent:
            kids = js["nodes"][parent[ni]].get("children", [])
            if ni in kids:
                kids.remove(ni)
                detached += 1
        else:
            for scene in js.get("scenes", []):
                roots = scene.get("nodes", [])
                if ni in roots:
                    roots.remove(ni)
                    detached += 1
    return detached


def resolve_skin(js):
    """The target's main skin: the skin of the first skinned mesh node,
    else skin 0. Returns (skin_index, skin_dict)."""
    skins = js.get("skins", [])
    if not skins:
        raise ValueError("target has no skins — cannot graft skinned hair")
    for node in js.get("nodes", []):
        if "mesh" in node and "skin" in node:
            return node["skin"], skins[node["skin"]]
    return 0, skins[0]


def resolve_head_joint(js, skin, head_joint_arg):
    """Head joint as an index into the skin's joints list.

    head_joint_arg is a node NAME (default J_Head) or an integer
    joints-list index. Returns (joints_index, node_index_or_None,
    display_name).
    """
    joints = skin["joints"]
    try:
        idx = int(head_joint_arg)
        if idx < 0 or idx >= len(joints):
            raise ValueError(f"--head-joint {idx} out of range "
                             f"(skin has {len(joints)} joints)")
        node_idx = joints[idx]
        name = js["nodes"][node_idx].get("name", f"joint {idx}")
        return idx, node_idx, name
    except ValueError as e:
        if "out of range" in str(e):
            raise
    name = str(head_joint_arg)
    node_idx = None
    for i, node in enumerate(js.get("nodes", [])):
        if node.get("name") == name:
            node_idx = i
            break
    if node_idx is None:
        raise ValueError(f"head joint node {name!r} not found in target")
    if node_idx not in joints:
        raise ValueError(f"head joint node {name!r} (node {node_idx}) is "
                         f"not in the skin's joints list")
    return joints.index(node_idx), node_idx, name


def main(argv=None):
    ap = argparse.ArgumentParser(
        description="Graft a hair mesh into a target GLB.")
    ap.add_argument("target", help="target GLB (modified in place unless --out)")
    ap.add_argument("hair", help="hair GLB (single-mesh export)")
    ap.add_argument("--out", default=None,
                    help="write to this file instead of modifying the target")
    ap.add_argument("--replace", action="store_true",
                    help="strip existing scene-reachable hair meshes first")
    ap.add_argument("--head-joint", default="J_Head",
                    help="head joint node name (default J_Head) or "
                         "joints-list index")
    ap.add_argument("--hair-mesh", default=None,
                    help="mesh name to take from the hair GLB "
                         "(default: first mesh)")
    ap.add_argument("--backup", default=None,
                    help="pre-graft backup path (default: <target>_nohair.glb)")
    ap.add_argument("--no-backup", action="store_true",
                    help="do not write a pre-graft backup")
    args = ap.parse_args(argv)

    tjs, tbin = load_glb(args.target)
    hjs, hbin = load_glb(args.hair)

    # --- double-graft guard (before anything is written) -------------
    existing = find_hair_meshes(tjs)
    if existing:
        desc = ", ".join(f"mesh {name!r} (node {ni})"
                         for ni, _mi, name in existing)
        if not args.replace:
            print(f"REFUSED: {args.target} already carries a hair mesh: "
                  f"{desc}. Re-grafting would append a second M_Hair. "
                  f"Re-run with --replace to strip the existing hair "
                  f"first, or graft onto a hairless target.",
                  file=sys.stderr)
            return 2
        print(f"--replace: stripping existing hair: {desc}", flush=True)

    # Hair source mesh: named, or the first mesh in the file.
    if args.hair_mesh:
        hmesh = next((m for m in hjs["meshes"]
                      if m.get("name") == args.hair_mesh), None)
        if hmesh is None:
            print(f"hair GLB has no mesh named {args.hair_mesh!r}",
                  file=sys.stderr)
            return 1
    else:
        hmesh = hjs["meshes"][0]
    prim = hmesh["primitives"][0]
    attrs = prim["attributes"]
    for req in ("POSITION", "NORMAL"):
        if req not in attrs:
            print(f"hair mesh lacks {req} — cannot graft",
                  file=sys.stderr)
            return 1
    if "indices" not in prim:
        print("hair mesh lacks indices — cannot graft", file=sys.stderr)
        return 1
    pos = read_accessor(hjs, hbin, attrs["POSITION"]).astype(np.float32)
    nor = read_accessor(hjs, hbin, attrs["NORMAL"]).astype(np.float32)
    idx = read_accessor(hjs, hbin, prim["indices"]).reshape(-1)
    nverts = len(pos)
    print(f"hair: {nverts} verts, {len(idx)} indices", flush=True)
    print(f"hair POSITION bbox min {pos.min(axis=0)}, max {pos.max(axis=0)}",
          flush=True)

    try:
        skin_idx, skin = resolve_skin(tjs)
        head_idx, _head_node, head_name = resolve_head_joint(
            tjs, skin, args.head_joint)
    except ValueError as e:
        print(f"cannot graft: {e}", file=sys.stderr)
        return 1
    print(f"target skin {skin_idx} ({len(skin['joints'])} joints), "
          f"head joint {head_name!r} at joints index {head_idx}",
          flush=True)

    # indices as uint32 (verts < 65536 but uint32 is unambiguous)
    idx32 = idx.astype(np.uint32)
    joints = np.zeros((nverts, 4), dtype=np.uint16)
    joints[:, 0] = head_idx
    weights = np.zeros((nverts, 4), dtype=np.float32)
    weights[:, 0] = 1.0

    out_path = args.out or args.target
    # Pre-graft backup (the pre-strip state when --replace runs, so a
    # rollback restores the old hair). Only when writing in place.
    if not args.no_backup and not args.out:
        backup = args.backup
        if backup is None:
            stem, _ext = os.path.splitext(args.target)
            backup = stem + "_nohair.glb"
        if not os.path.exists(backup):
            import shutil
            shutil.copyfile(args.target, backup)
            print(f"pre-hair backup: {backup}", flush=True)

    n_meshes_before = len(tjs["meshes"])
    n_nodes_before = len(tjs["nodes"])

    if existing:
        n = strip_hair_meshes(tjs, existing)
        print(f"stripped {n} hair node(s) from the scene graph",
              flush=True)

    new_bin = bytearray(tbin)
    bvs = tjs["bufferViews"]
    accs = tjs["accessors"]

    def append_bv(data, target=None):
        while len(new_bin) % 4:
            new_bin.append(0)
        bv = {"buffer": 0, "byteOffset": len(new_bin),
              "byteLength": len(data)}
        if target is not None:
            bv["target"] = target
        bvs.append(bv)
        new_bin.extend(data)
        return len(bvs) - 1

    def append_acc(bv_idx, comp, count, type_, mn=None, mx=None):
        acc = {"bufferView": bv_idx, "componentType": comp,
               "count": count, "type": type_}
        if mn is not None:
            acc["min"] = [float(v) for v in mn]
            acc["max"] = [float(v) for v in mx]
        accs.append(acc)
        return len(accs) - 1

    bv_pos = append_bv(pos.tobytes(), 34962)
    bv_nor = append_bv(nor.tobytes(), 34962)
    bv_idx = append_bv(idx32.tobytes(), 34963)
    bv_jnt = append_bv(joints.tobytes(), 34962)
    bv_wgt = append_bv(weights.tobytes(), 34962)
    a_pos = append_acc(bv_pos, 5126, nverts, "VEC3",
                       pos.min(axis=0), pos.max(axis=0))
    a_nor = append_acc(bv_nor, 5126, nverts, "VEC3")
    a_idx = append_acc(bv_idx, 5125, len(idx32), "SCALAR")
    a_jnt = append_acc(bv_jnt, 5123, nverts, "VEC4")
    a_wgt = append_acc(bv_wgt, 5126, nverts, "VEC4")

    mat_idx = len(tjs.get("materials", []))
    tjs.setdefault("materials", []).append({
        "name": "M_Hair_grafted",
        "pbrMetallicRoughness": {
            "baseColorFactor": [0.012, 0.012, 0.014, 1.0],
            "metallicFactor": 0.0,
            "roughnessFactor": 0.55,  # 0.42 read vinyl-shiny (Pablo v2)
        },
        "doubleSided": True,
    })
    mesh_idx = len(tjs["meshes"])
    tjs["meshes"].append({
        "name": "M_Hair",
        "primitives": [{
            "attributes": {"POSITION": a_pos, "NORMAL": a_nor,
                           "JOINTS_0": a_jnt, "WEIGHTS_0": a_wgt},
            "indices": a_idx,
            "material": mat_idx,
        }],
    })
    node_idx = len(tjs["nodes"])
    tjs["nodes"].append({"mesh": mesh_idx, "skin": skin_idx, "name": "M_Hair"})
    # Parent: the default scene's first root node (the scene root the
    # other mesh nodes hang from), else node 0.
    root = 0
    scenes = tjs.get("scenes", [])
    if scenes:
        roots = scenes[tjs.get("scene", 0)].get("nodes", [])
        if roots:
            root = roots[0]
    tjs["nodes"][root].setdefault("children", []).append(node_idx)
    tjs["buffers"][0]["byteLength"] = len(new_bin)

    jbytes = json.dumps(tjs, separators=(",", ":")).encode()
    while len(jbytes) % 4:
        jbytes += b" "
    while len(new_bin) % 4:
        new_bin.append(0)
    total = 12 + 8 + len(jbytes) + 8 + len(new_bin)
    out = bytearray()
    out += struct.pack("<III", 0x46546C67, 2, total)
    out += struct.pack("<II", len(jbytes), 0x4E4F534A)
    out += jbytes
    out += struct.pack("<II", len(new_bin), 0x004E4942)
    out += new_bin
    open(out_path, "wb").write(bytes(out))
    print(f"wrote grafted {out_path} ({len(out):,} bytes)", flush=True)

    # --- validate -------------------------------------------------------
    vjs, vbin = load_glb(out_path)
    assert vjs["buffers"][0]["byteLength"] == len(vbin), "BIN length mismatch"
    for i, bv in enumerate(vjs["bufferViews"]):
        end = bv.get("byteOffset", 0) + bv["byteLength"]
        assert end <= len(vbin), f"bufferView {i} overruns BIN"
    assert len(vjs["meshes"]) == n_meshes_before + 1, (
        f"meshes {len(vjs['meshes'])} != {n_meshes_before + 1}")
    assert len(vjs["nodes"]) == n_nodes_before + 1, (
        f"nodes {len(vjs['nodes'])} != {n_nodes_before + 1}")
    j = read_accessor(vjs, vbin, a_jnt)
    w = read_accessor(vjs, vbin, a_wgt)
    assert j.max() < len(skin["joints"]), (
        f"JOINTS_0 out of range: {j.max()}")
    assert np.allclose(w.sum(axis=1), 1.0), "weight sums != 1.0"
    assert set(np.unique(j[:, 0])) == {head_idx}, (
        f"hair not 100% head joint {head_idx}")
    after = find_hair_meshes(vjs)
    assert len(after) == 1, (
        f"expected exactly 1 reachable hair mesh after graft, got {after}")
    p = read_accessor(vjs, vbin, a_pos)
    print(f"VALIDATE PASS: {len(vjs['meshes'])} meshes, "
          f"{len(vjs['nodes'])} nodes, hair {len(p)} verts 100% "
          f"{head_name!r} (joints index {head_idx}), weight sums 1.0, "
          f"exactly 1 reachable hair mesh", flush=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())
