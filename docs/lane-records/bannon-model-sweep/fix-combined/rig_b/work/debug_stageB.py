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
print("stage A matched:", matched.sum(), "/", len(B), "clusters:", [round(c,4) for c in clusters])
remap_set = set(int(i) for i in B)
v_skin, v_stripe = du.sample_skin_mask(uv, rgb)
print("total verts:", len(pos), "skin-sampling:", int(v_skin.sum()))
good_pool = np.array([i for i in range(len(pos)) if side[i] == good or (side[i] is None and pos[i, 0] < 0.005)])
print("good_pool size:", len(good_pool))
strag_cands = [int(i) for i in range(len(pos)) if v_skin[i] and int(i) not in remap_set]
print("strag_cands:", len(strag_cands))
match_b, cand_b = du.match_pool(strag_cands, good_pool, pos, uv, clusters)
print("match_b size:", len(match_b))
n_skip = sum(1 for v in strag_cands if v in match_b and v_skin[match_b[v]])
n_copy = sum(1 for v in strag_cands if v in match_b and not v_skin[match_b[v]])
n_nomatch = sum(1 for v in strag_cands if v not in match_b)
print(f"copy={n_copy} skip(counterpart also skin)={n_skip} nomatch={n_nomatch}")
# sample a few copy candidates
shown = 0
for v in strag_cands:
    if v in match_b and not v_skin[match_b[v]] and shown < 5:
        j = match_b[v]
        print(f"  v{v} joint={lm['names'][lm['dom_joint'][v]]} pos={np.round(pos[v],3)} u={uv[v,0]:.4f} -> match v{j} u={uv[j,0]:.4f}")
        shown += 1
