import sys
sys.path.insert(0, "/home/hatch/workspace/bannon-model-sweep/fix-combined/uv/work")
import numpy as np
import diag_uv as du

P = "../staging/2k26__referee_2_50__base.glb"
diag, js, blob, lm, rgb = du.diagnose(P, verbose=True)
bad, good = diag["bad_side"], ("R" if diag["bad_side"] == "L" else "L")
pos, uv, side = lm["pos"], lm["uv"], lm["side"]
B, gmatch, gdist, n_repick, clusters, n_flagged, candidates = du.match_legs(pos, uv, side, bad, good)
matched = gmatch >= 0
axis = float(clusters[int(np.argmax([int((np.abs(uv[B[matched],0]+uv[gmatch[matched],0]-c)<0.01).sum()) for c in clusters]))] / 2)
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
# stage B (same as stock)
v_skin, _ = du.sample_skin_mask(uv, rgb)
good_pool = np.array([i for i in range(len(pos)) if side[i] == good or (side[i] is None and pos[i, 0] < 0.005)])
strag_cands = [int(i) for i in range(len(pos)) if v_skin[i] and int(i) not in remap_set]
match_b, cand_b = du.match_pool(strag_cands, good_pool, pos, uv, clusters)
stageB = []
for v in strag_cands:
    if v not in match_b: continue
    j = match_b[v]
    if v_skin[j]: continue
    stageB.append((v, j))
    new_uv[v, 0] = uv[j, 0]
    gmatch_map[v] = j; candidates_map[v] = cand_b[v]; remap_set.add(v)
print(f"stage B would remap {len(stageB)} verts")
n_rep3 = du.repair_outliers(remap_set, gmatch_map, candidates_map, new_uv, uv, lm["idx"], pos)
print(f"pass-3 re-picked {n_rep3}")
# find long UV edges in new_uv
tris = lm["idx"].reshape(-1, 3)
def edges(u):
    return np.concatenate([np.linalg.norm(u[tris[:,0]]-u[tris[:,1]],axis=1),
                           np.linalg.norm(u[tris[:,1]]-u[tris[:,2]],axis=1),
                           np.linalg.norm(u[tris[:,2]]-u[tris[:,0]],axis=1)])
e_new = edges(new_uv); e_old = edges(uv)
print(f"global max edge before {e_old.max():.4f} after {e_new.max():.4f}")
# which triangles have long edges after?
long_tris = np.nonzero((e_new > 0.05))[0]
print(f"edges >0.05 after: {len(long_tris)} (before: {(e_old>0.05).sum()})")
# map edge index back to triangle + verts
names = lm["names"]; dom = lm["dom_joint"]
shown = 0
for ei in long_tris:
    if shown >= 15: break
    seg = ei // len(tris); ti = ei % len(tris)
    t = tris[ti]
    a, b = [(0,1),(1,2),(2,0)][seg]
    va, vb = t[a], t[b]
    print(f"  tri {ti} edge {e_new[ei]:.3f}: v{va} joint={names[dom[va]]} pos={np.round(pos[va],3)} u {uv[va,0]:.4f}->{new_uv[va,0]:.4f} | v{vb} joint={names[dom[vb]]} pos={np.round(pos[vb],3)} u {uv[vb,0]:.4f}->{new_uv[vb,0]:.4f}")
    shown += 1
# how many of the long-edge verts are stage-B?
sb_verts = {v for v, j in stageB}
long_verts = set()
for ei in long_tris:
    seg = ei // len(tris); ti = ei % len(tris)
    t = tris[ti]
    a, b = [(0,1),(1,2),(2,0)][seg]
    long_verts.add(int(t[a])); long_verts.add(int(t[b]))
print(f"long-edge verts: {len(long_verts)}, of which stage-B: {len(long_verts & sb_verts)}, stage-A: {len(long_verts & set(int(i) for i in B))}")
for v in sorted(long_verts):
    print(f"  v{v} joint={names[dom[v]]} pos={np.round(pos[v],3)} u {uv[v,0]:.4f}->{new_uv[v,0]:.4f} stage={'B' if v in sb_verts else ('A' if v in set(int(i) for i in B) else 'none')}")
