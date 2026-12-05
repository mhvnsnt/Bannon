import sys
sys.path.insert(0, "/home/hatch/workspace/bannon-model-sweep/fix-combined/uv/work")
import numpy as np
import diag_uv as du
P = "../staging/2k26__referee_2_50__base.glb"
diag, js, blob, lm, rgb = du.diagnose(P, verbose=False)
bad, good = diag["bad_side"], ("R" if diag["bad_side"] == "L" else "L")
pos, uv, side = lm["pos"], lm["uv"], lm["side"]
B, gmatch, gdist, n_repick, clusters, n_flagged, candidates = du.match_legs(pos, uv, side, bad, good)
matched = gmatch >= 0
sums = uv[B[matched], 0] + uv[gmatch[matched], 0]
counts = [int((np.abs(sums - c) < 0.01).sum()) for c in clusters]
axis = float(clusters[int(np.argmax(counts))] / 2)
print(f"[A] matched {matched.sum()}/{len(B)} clusters={[round(c,4) for c in clusters]} axis={axis:.5f} repick={n_repick} flagged={n_flagged}")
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
# stage B (current mirror-island logic)
good_pool = np.array([i for i in range(len(pos)) if side[i] == good or (side[i] is None and pos[i, 0] < 0.005)])
strag_cands = [int(i) for i in range(len(pos)) if int(i) not in remap_set]
match_b, cand_b = du.match_pool(strag_cands, good_pool, pos, uv, clusters)
n_b = 0; b_joints = {}
for v in strag_cands:
    if v not in match_b: continue
    j = match_b[v]
    s = uv[v, 0] + uv[j, 0]
    on_cluster = min((abs(s - c) for c in clusters), default=9) < 0.01
    if not on_cluster or not (uv[v, 0] > uv[j, 0] + 0.05): continue
    new_uv[v, 0] = uv[j, 0]
    gmatch_map[v] = j; candidates_map[v] = cand_b[v]; remap_set.add(v)
    n_b += 1
    b_joints[lm["names"][lm["dom_joint"][v]]] = b_joints.get(lm["names"][lm["dom_joint"][v]], 0) + 1
print(f"[B] remapped {n_b}: {b_joints}")
n_rep3 = du.repair_outliers(remap_set, gmatch_map, candidates_map, new_uv, uv, lm["idx"], pos)
print(f"pass-3: {n_rep3} re-picked")
tris = lm["idx"].reshape(-1, 3)
def edges(u):
    return np.concatenate([np.linalg.norm(u[tris[:,0]]-u[tris[:,1]],axis=1),
                           np.linalg.norm(u[tris[:,1]]-u[tris[:,2]],axis=1),
                           np.linalg.norm(u[tris[:,2]]-u[tris[:,0]],axis=1)])
e_new = edges(new_uv); e_old = edges(uv)
print(f"global max edge before {e_old.max():.4f} after {e_new.max():.4f}; edges>0.05 after: {(e_new>0.05).sum()} (before {(e_old>0.05).sum()})")
names = lm["names"]; dom = lm["dom_joint"]
long_idx = np.nonzero(e_new > 0.05)[0]
verts = {}
for ei in long_idx:
    seg = ei // len(tris); ti = ei % len(tris)
    t = tris[ti]
    a, b = [(0,1),(1,2),(2,0)][seg]
    for v in (int(t[a]), int(t[b])):
        verts.setdefault(v, []).append(round(float(e_new[ei]), 3))
print(f"long-edge verts: {len(verts)}")
for v, es in sorted(verts.items(), key=lambda kv: -max(kv[1]))[:25]:
    print(f"  v{v} joint={names[dom[v]]} pos={np.round(pos[v],3)} u {uv[v,0]:.4f}->{new_uv[v,0]:.4f} maxedge={max(es)} in_remap={v in remap_set}")
