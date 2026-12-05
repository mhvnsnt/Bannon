import sys
sys.path.insert(0, ".")
import numpy as np
import diag_uv as du
import scan_poke as sp

# replicate apply_fix up to new_uv (import pieces)
js, blob = sp.read_glb("/tmp/ref10.glb")
tex, tex_sha, _ = du.extract_body_texture(js, blob)
rgb = np.asarray(tex)
lm = du.leg_masks(js, blob)
pos, uv, side = lm["pos"], lm["uv"], lm["side"]
diag, _, _, _, _ = du.diagnose("/tmp/ref10.glb", verbose=False)
bad, good = diag["bad_side"], "R"
B, gmatch, gdist, n_repick, clusters, n_flagged, candidates = du.match_legs(pos, uv, side, bad, good)
matched = gmatch >= 0
sums = uv[B[matched], 0] + uv[gmatch[matched], 0]
counts = [int((np.abs(sums - c) < 0.01).sum()) for c in clusters]
axis = float(clusters[int(np.argmax(counts))] / 2)
new_uv = uv.copy()
gmatch_map, candidates_map = {}, {}
remap_set = set()
for k, i in enumerate(B):
    i = int(i); remap_set.add(i)
    if gmatch[k] >= 0:
        gmatch_map[i] = int(gmatch[k]); candidates_map[i] = [int(c) for c in candidates[k]]
        new_uv[i, 0] = uv[gmatch[k], 0]
    elif uv[i, 0] > axis:
        new_uv[i, 0] = 2 * axis - uv[i, 0]
good_pool = np.array([i for i in range(len(pos)) if side[i] == good or (side[i] is None and pos[i, 0] < 0.005)])
strag = [int(i) for i in range(len(pos)) if int(i) not in remap_set]
match_b, cand_b = du.match_pool(strag, good_pool, pos, uv, clusters)
for v in strag:
    if v not in match_b: continue
    j = match_b[v]
    s = uv[v, 0] + uv[j, 0]
    if min((abs(s - c) for c in clusters), default=9) < 0.01 and uv[v, 0] > uv[j, 0] + 0.05:
        new_uv[v, 0] = uv[j, 0]
        gmatch_map[v] = j; candidates_map[v] = cand_b[v]; remap_set.add(v)
n3 = du.repair_outliers(remap_set, gmatch_map, candidates_map, new_uv, uv, lm["idx"], pos)
print(f"pass3: {n3}")
tris = lm["idx"].reshape(-1, 3)
# find long edges after remap
for ti, t in enumerate(tris):
    for a, b in ((0,1),(1,2),(2,0)):
        e = np.linalg.norm(new_uv[t[a]] - new_uv[t[b]])
        e0 = np.linalg.norm(uv[t[a]] - uv[t[b]])
        if e > 0.1:
            print(f"tri {ti} edge {a}-{b}: {e0:.4f} -> {e:.4f}")
            for v in t:
                print(f"   v{v} {lm['names'][lm['dom_joint'][v]]} side={side[v]} "
                      f"pos=({pos[v,0]:+.3f},{pos[v,1]:.3f},{pos[v,2]:+.3f}) "
                      f"uv=({uv[v,0]:.4f},{uv[v,1]:.4f}) u'={new_uv[v,0]:.4f} "
                      f"remapped={int(v) in remap_set} match={gmatch_map.get(int(v))}")
            break
