#!/usr/bin/env python3
"""uv_check.py — rig_a-criteria UV verification on a fixed referee base.

Replicates C-RIG-A's UV verification (§2 of rig_a/REPORT.md) on a file
fixed by the uv-lane tool (+v2), to prove equivalence without redoing
the UV work:

1. Expanded-leg brown check: rig_a's leg selection (leg-side J_*/H_*
   dominant joints incl. H_Hip thigh + J_Hips y<1.05), brown fraction
   per leg. PASS if bad leg ~= good leg (both low).
2. Waistband triangle check: J_Hips-dominated pants-island (v<0.70)
   verts at y [1.05,1.14) on the bad side; every triangle touching
   one is sampled at its centroid UV. PASS if 0 brown.
3. Seam-twin v check: max |dv| between paired leg verts (rig_a's
   v-matched pairing); PASS if small (<0.01).

Usage: uv_check.py <fixed.glb>
Prints a JSON record. Exits nonzero if the waistband check fails.
"""
import json, struct, sys
import numpy as np

sys.path.insert(0, "/home/hatch/workspace/bannon-model-sweep/fix-combined/rig_a/work")
from diag_fixed import load, acc_array
from uv_remap import body_tex, leg_verts, brown_frac, is_brown_px


def main(path):
    gltf, bin_data = load(path)
    tex = body_tex(gltf, bin_data)
    rec = {"file": path}
    for m in gltf["meshes"]:
        if m["name"] != "M_Body":
            continue
        for prim in m["primitives"]:
            legs = leg_verts(gltf, bin_data, prim)
            idxL, posL, uvL = legs["L"]
            idxR, posR, uvR = legs["R"]
            bL = brown_frac(tex, uvL)
            bR = brown_frac(tex, uvR)
            bad = "L" if bL >= bR else "R"
            rec["leg_brown"] = {"L": round(float(bL), 4),
                                "R": round(float(bR), 4),
                                "bad": bad,
                                "nL": len(idxL), "nR": len(idxR)}
            # paired |dv| (v-matched pairing, rig_a's rule)
            idxB, posB, uvB = legs[bad]
            idxG, posG, uvG = legs["R" if bad == "L" else "L"]
            gmap = {}
            for k, p in enumerate(posG):
                gmap.setdefault((round(-p[0], 4), round(p[1], 4),
                                 round(p[2], 4)), []).append(k)
            max_dv = 0.0
            paired = 0
            for k, p in enumerate(posB):
                key = (round(p[0], 4), round(p[1], 4), round(p[2], 4))
                if key in gmap:
                    gk = min(gmap[key],
                             key=lambda c: abs(uvB[k, 1] - uvG[c, 1]))
                    max_dv = max(max_dv, abs(uvB[k, 1] - uvG[gk, 1]))
                    paired += 1
            rec["seam_twins"] = {"paired": paired, "of": len(idxB),
                                 "max_dv": round(float(max_dv), 4)}
            # waistband triangle check
            at = prim["attributes"]
            pos = acc_array(gltf, bin_data, at["POSITION"])
            uv = acc_array(gltf, bin_data, at["TEXCOORD_0"])
            joints = gltf["skins"][0]["joints"]
            jname = {ji: gltf["nodes"][ni].get("name")
                     for ji, ni in enumerate(joints)}
            j0 = acc_array(gltf, bin_data, at["JOINTS_0"]).astype(int)
            w0 = acc_array(gltf, bin_data, at["WEIGHTS_0"])
            dom = j0[np.arange(len(pos)), w0.argmax(axis=1)]
            if "JOINTS_1" in at:
                j1 = acc_array(gltf, bin_data, at["JOINTS_1"]).astype(int)
                w1 = acc_array(gltf, bin_data, at["WEIGHTS_1"])
                m1 = w1.max(axis=1) > w0.max(axis=1)
                dom = np.where(m1, j1[np.arange(len(pos)),
                                      w1.argmax(axis=1)], dom)
            sgn_bad = 1 if bad == "L" else -1
            wb = set(i for i in range(len(pos))
                     if jname.get(dom[i]) == "J_Hips"
                     and np.sign(pos[i, 0]) == sgn_bad
                     and 1.05 <= pos[i, 1] < 1.14
                     and uv[i, 1] < 0.70)
            idx_acc = gltf["accessors"][prim["indices"]]
            tris = acc_array(gltf, bin_data, prim["indices"]).astype(int)
            tris = tris.reshape(-1, 3)
            n_tri = 0
            n_brown = 0
            for t in tris:
                if not any(int(v) in wb for v in t):
                    continue
                n_tri += 1
                cu, cv = uv[t].mean(axis=0)
                if is_brown_px(tex, float(cu), float(cv)):
                    n_brown += 1
            rec["waistband"] = {"verts": len(wb), "triangles": n_tri,
                                "brown_triangles": n_brown}
    print(json.dumps(rec, indent=1))
    ok = (rec["waistband"]["brown_triangles"] == 0
          and abs(rec["leg_brown"]["L"] - rec["leg_brown"]["R"]) < 0.02
          and rec["seam_twins"]["max_dv"] < 0.01)
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv[1]))
