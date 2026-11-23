"""Compare the two failing checks against the SOURCE suit GLB:
if the source fails identically, the graft introduced nothing."""
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import verify_gate as G
import verify_gate_jboy as J
import numpy as np

def ibm_check(path):
    js, binary = G.load_glb(path)
    nodes = js["nodes"]
    def mat4(t, r, s):
        x, y, z, w = r
        R = np.array([[1-2*(y*y+z*z), 2*(x*y-z*w), 2*(x*z+y*w)],
                      [2*(x*y+z*w), 1-2*(x*x+z*z), 2*(y*z-x*w)],
                      [2*(x*z-y*w), 2*(y*z+x*w), 1-2*(x*x+y*y)]])
        M = np.eye(4); M[:3,:3] = R * np.array(s); M[:3,3] = t
        return M
    world = {}
    def node_world(i):
        if i in world: return world[i]
        n = nodes[i]
        M = mat4(n.get("translation",[0,0,0]), n.get("rotation",[0,0,0,1]), n.get("scale",[1,1,1]))
        for j, p in enumerate(nodes):
            if "children" in p and i in p["children"]:
                M = node_world(j) @ M
                break
        world[i] = M
        return M
    skin = js["skins"][0]
    raw = np.array(G.accessor_data(js, binary, skin["inverseBindMatrices"]), dtype=float)
    ibm = raw.reshape(-1,4,4).transpose(0,2,1)  # glTF matrices are column-major
    worst = 0.0; worst_j = None
    for k, ji in enumerate(skin["joints"]):
        err = np.abs(ibm[k] @ node_world(ji) - np.eye(4)).max()
        if err > worst: worst, worst_j = float(err), nodes[ji].get("name")
    return worst, worst_j

for label, path in [("SOURCE suit", "/home/hatch/workspace/joemashups-convert-wave3g/converted-textured/titus_oneil_suit.glb"),
                    ("GRAFT", "kray_z_default.glb")]:
    js, binary = G.load_glb(path)
    log = []
    J.check_normals_winding(js, binary, log, torso_names=("M_Body",))
    w, wj = ibm_check(path)
    print(f"{label}: A5/A6 -> {[(n,c,d) for n,c,d in log]}")
    print(f"{label}: IBM worst={w:.2e} at joint {wj}")
