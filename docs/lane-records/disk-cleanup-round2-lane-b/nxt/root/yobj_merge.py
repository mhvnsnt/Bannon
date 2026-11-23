#!/usr/bin/env python3
"""Merge the Ospreay part GLBs into complete attires (generic JBOY merge).

Adapted from tools/yobj2glb/jboy_merge_hair.py (the Gangrel driver):
joints remap by NAME (shared joints onto the main skeleton, new joints
appended with their local transforms + inverse bind matrices copied
verbatim), then the part's textures/materials/meshes are appended with
JOINTS_0 remapped to the merged skin.

Why a generic merge instead of jboy_merge_gear.py: the gear driver
assumes the gear skeleton is IDENTICAL to the main's (1:1 joint
indices). That held for Gangrel (421 = 421) but NOT for Ospreay:
main 709 joints, gear1 710, gear2/jackets 421. The name-based remap
handles all three shapes.

Merges (sequential — each step's output feeds the next):
  rb: main_rb + hair_rb + gear1_rb + gear2_rb -> osprey_default.glb
  wp: main_wp + hair_wp + gear1_wp + gear2_wp -> osprey_white_purple.glb
  rb+jack: osprey_default + jacket_rb         -> osprey_entrance_rb.glb
  wp+jack: osprey_white_purple + jacket_wp    -> osprey_entrance_wp.glb

Usage: python3 osprey_merge.py   (paths relative to the workdir)
Outputs into osprey-merged/.
"""
import json
import os
import struct
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)),
                                "tools", "yobj2glb"))
from jboy_merge_hair import (  # noqa: E402
    read_glb, write_glb, bv_bytes, acc_bytes, acc_values,
    append_data, append_accessor)

HERE = os.path.dirname(os.path.abspath(__file__))
TEX = os.path.join(HERE, "yobj-textured")
OUT = os.path.join(HERE, "yobj-merged")


def merge(main_path, part_path, out_path, label):
    m, mb = read_glb(main_path)
    h, hb = read_glb(part_path)
    mskin = m["skins"][0]
    hskin = h["skins"][0]
    mname = {n["name"]: i for i, n in enumerate(m["nodes"])}
    hname = {n["name"]: i for i, n in enumerate(h["nodes"])}

    # --- joint remap: part skin joint idx -> merged skin joint idx ---
    joint_map = {}
    new_joints = []
    for hj_pos, hj_node in enumerate(hskin["joints"]):
        name = h["nodes"][hj_node]["name"]
        if name in mname:
            joint_map[hj_pos] = mskin["joints"].index(mname[name])
        else:
            joint_map[hj_pos] = len(mskin["joints"]) + len(new_joints)
            new_joints.append((hj_node, name))
    print(f"  {label}: part joints {len(hskin['joints'])} = "
          f"{len(hskin['joints']) - len(new_joints)} shared + "
          f"{len(new_joints)} new; merged {len(mskin['joints']) + len(new_joints)}")

    # --- sanity: a shared joint's IBM must match between the two ---
    m_ibm = acc_values(m, mb, mskin["inverseBindMatrices"])
    h_ibm = acc_values(h, hb, hskin["inverseBindMatrices"])
    probe = None
    for cand in ("J_Head", "J_Hips", "J_Spine"):
        if cand in mname and cand in hname:
            probe = cand
            break
    if probe is None:
        shared = [h["nodes"][j]["name"] for j in hskin["joints"]
                  if h["nodes"][j]["name"] in mname]
        probe = shared[0] if shared else None
    if probe is not None:
        hj = hskin["joints"].index(hname[probe])
        mj = mskin["joints"].index(mname[probe])
        diff = max(abs(a - b) for a, b in zip(m_ibm[mj], h_ibm[hj]))
        print(f"  {probe} IBM max diff: {diff:.2e} (must be ~0)")
        assert diff < 1e-4, f"{probe} IBM mismatch — merge would shift {label}"

    # --- append the new joint nodes ---
    new_node_idx = {}
    for hj_node, name in new_joints:
        new_node_idx[hj_node] = len(m["nodes"]) + len(new_node_idx)
    hparent = {}
    for i, n in enumerate(h["nodes"]):
        for c in n.get("children", []):
            hparent[c] = i
    for hj_node, name in new_joints:
        hn = h["nodes"][hj_node]
        node = {"name": name}
        for k in ("translation", "rotation", "scale"):
            if k in hn:
                node[k] = list(hn[k])
        kids = []
        for c in hn.get("children", []):
            cname = h["nodes"][c]["name"]
            if c in new_node_idx:
                kids.append(new_node_idx[c])
            elif cname in mname:
                # Shared child: it ALREADY has a parent in main's hierarchy.
                # Re-parenting it under this new joint would give it TWO
                # parents — invalid glTF (Blender refuses to import it:
                # "assert gltf.vnodes[child].parent is None"). The part
                # skeleton's parentage for shared nodes is DISCARDED; main's
                # hierarchy is canonical. (Gear1's Hair_b96_01 claims
                # m000_0102/m012_0102/m012_0202, which hang under Hair_b47/51/
                # 54 in main — those three broke the first merge.)
                print(f"  {label}: shared child {cname} keeps main's "
                      f"parent (not re-parented under {name})")
            else:
                raise AssertionError(f"unmapped child {cname}")
        if kids:
            node["children"] = kids
        m["nodes"].append(node)
        p = hparent.get(hj_node)
        if p is not None and p not in new_node_idx:
            pname = h["nodes"][p]["name"]
            assert pname in mname, f"parent {pname} not in main"
            m["nodes"][mname[pname]].setdefault("children", []).append(
                new_node_idx[hj_node])

    # --- merged IBM accessor ---
    merged_ibm = [tuple(row) for row in m_ibm]
    for hj_node, name in new_joints:
        hj_pos = hskin["joints"].index(hj_node)
        merged_ibm.append(tuple(h_ibm[hj_pos]))
    ibm_data = struct.pack("<" + "f" * (len(merged_ibm) * 16),
                           *[v for row in merged_ibm for v in row])
    ibm_bvi = append_data(m, mb, ibm_data)
    m["accessors"].append({"bufferView": ibm_bvi, "componentType": 5126,
                           "count": len(merged_ibm), "type": "MAT4"})
    mskin["inverseBindMatrices"] = len(m["accessors"]) - 1
    mskin["joints"] = (list(mskin["joints"]) +
                       [new_node_idx[hj] for hj, _ in new_joints])

    # --- part images / textures ---
    tex_map = {}
    for hti, ht in enumerate(h.get("textures", [])):
        himg = h["images"][ht["source"]]
        assert "bufferView" in himg, "external part image?"
        img_bytes = bv_bytes(h, hb, himg["bufferView"])
        bvi = append_data(m, mb, img_bytes)
        m.setdefault("images", []).append(
            {"bufferView": bvi, "mimeType": himg["mimeType"],
             "name": himg.get("name", f"{label}_{hti}")})
        m.setdefault("textures", []).append(
            {"source": len(m["images"]) - 1, "sampler": 0})
        tex_map[hti] = len(m["textures"]) - 1

    # --- part materials ---
    mat_map = {}
    for hmi, hm in enumerate(h.get("materials", [])):
        nm = json.loads(json.dumps(hm))
        pbr = nm.get("pbrMetallicRoughness", {})
        if "baseColorTexture" in pbr:
            pbr["baseColorTexture"]["index"] = \
                tex_map[pbr["baseColorTexture"]["index"]]
        m.setdefault("materials", []).append(nm)
        mat_map[hmi] = len(m["materials"]) - 1

    # --- part meshes (remap JOINTS_0, USHORT) ---
    mesh_map = {}
    for hmesh_i, hm in enumerate(h["meshes"]):
        nm = {"name": hm.get("name", f"{label}_mesh_{hmesh_i}"),
              "primitives": []}
        for hp in hm["primitives"]:
            np = {"mode": hp.get("mode", 4), "attributes": {}}
            for attr, hai in hp["attributes"].items():
                ha = h["accessors"][hai]
                if attr == "JOINTS_0":
                    vals = acc_values(h, hb, hai)
                    remapped = [[joint_map[j] for j in row] for row in vals]
                    data = struct.pack(
                        "<" + "H" * (len(remapped) * 4),
                        *[v for row in remapped for v in row])
                    np["attributes"][attr] = append_accessor(
                        m, mb, data, 5123, len(remapped), "VEC4",
                        target=34962)
                else:
                    raw = acc_bytes(h, hb, hai)
                    np["attributes"][attr] = append_accessor(
                        m, mb, raw, ha["componentType"], ha["count"],
                        ha["type"], target=34962,
                        mn=ha.get("min"), mx=ha.get("max"))
            ia = h["accessors"][hp["indices"]]
            raw = acc_bytes(h, hb, hp["indices"])
            np["indices"] = append_accessor(
                m, mb, raw, ia["componentType"], ia["count"],
                ia["type"], target=34963,
                mn=ia.get("min"), mx=ia.get("max"))
            if "material" in hp:
                np["material"] = mat_map[hp["material"]]
            # morph targets on part meshes (none expected for hair/gear)
            if hp.get("targets"):
                raise AssertionError(f"{label} mesh has morph targets — "
                                     "merge does not remap them")
            nm["primitives"].append(np)
        m.setdefault("meshes", []).append(nm)
        mesh_map[hmesh_i] = len(m["meshes"]) - 1

    # --- part mesh nodes -> scene ---
    for hn in h["nodes"]:
        if "mesh" not in hn:
            continue
        node = {"name": hn["name"], "mesh": mesh_map[hn["mesh"]],
                "skin": 0}
        m["nodes"].append(node)
        m["scenes"][0]["nodes"].append(len(m["nodes"]) - 1)

    m["buffers"][0]["byteLength"] = len(mb)
    write_glb(out_path, m, mb)
    print(f"  -> {out_path} ({os.path.getsize(out_path):,} B, "
          f"{len(m['meshes'])} meshes, "
          f"{len(m['skins'][0]['joints'])} joints)")


def main():
    os.makedirs(OUT, exist_ok=True)
    tmp = os.path.join(OUT, "_tmp.glb")

    def chain(parts, final):
        print(f"=== {final} ===")
        cur = os.path.join(TEX, parts[0])
        for part in parts[1:-1]:
            merge(cur, os.path.join(TEX, part), tmp, part)
            cur = tmp
        merge(cur, os.path.join(TEX, parts[-1]),
              os.path.join(OUT, final), parts[-1])

    chain(["brodie_40102_main.glb", "brodie_40102_hair.glb",
           "brodie_40102_eyelash.glb", "brodie_40102_5610.glb",
           "brodie_40102_5611.glb", "brodie_40102_5612.glb"],
          "brodie_lee_40102.glb")
    chain(["brodie_40104_main.glb", "brodie_40104_eyelash.glb",
           "brodie_40104_5610.glb", "brodie_40104_5611.glb",
           "brodie_40104_5612.glb", "brodie_40104_5613.glb"],
          "brodie_lee_40104.glb")
    chain(["skip_90902_main.glb", "skip_90902_001B.glb",
           "skip_90902_2716.glb"],
          "skip_sheffield_90902.glb")
    chain(["skip_90904_main.glb", "skip_90904_001B.glb",
           "skip_90904_2716.glb", "skip_90904_2718.glb"],
          "skip_sheffield_90904.glb")
    if os.path.exists(tmp):
        os.remove(tmp)


if __name__ == "__main__":
    main()
