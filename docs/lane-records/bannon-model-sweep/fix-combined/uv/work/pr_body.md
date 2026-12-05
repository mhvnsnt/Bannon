## C-UV — one-sided UV mis-map fix (17 referee bases, defect class 10)

**Branch:** `muse/sweep-texuv` (base main @ `61a17460`, 1 commit `ad95c307`). **Do NOT merge** — parent merges after origin verification. 17/17 blobs verified on origin via the compare API.

### The defect
Leg UVs are mirrored about u=0.6566 against an ASYMMETRIC body texture (stripes at low u, skin-tone at high u), so the left leg samples skin — solid brown on 15 files, pale leg + brown knee patch on the two light textures (`referee_f_90`, `referee_f_60`) — while the right leg samples stripes.

### The fix (per file, verified — not assumed)
Per-vertex UV copy from the anatomically corresponding good-leg vertex (mirrored-position nearest neighbour, v-matched among seam twins, mirror-sum cluster-consistent re-pick, neighbourhood repair). S2's single-axis formula (u' = 1.313 − u) is WRONG as a blanket fix: thigh+shin mirror about 1.3131, foot-top about 1.4333, toe is bimodal, ~11 seam verts are identity pairs (mirroring them would push them INTO the skin region). The mirrored island extends past the legs to J_Hips hip/pelvis verts (up to y≈1.15) + bicep-top — caught by a stage-B mirror-sum sweep (joint-family guarded: a J_Elbow_L vert landed on a cluster by coincidence on `referee_f_90` and is excluded — the forearm island is v-shifted, not u-mirrored, and stays out of scope). v is NEVER changed; parsed-level audit on every file: all accessors except M_Body TEXCOORD_0 byte-identical.

### Per-file diagnosis

| File | Bad leg | Axis | Stage-A matched | Stage-B remapped | u-values changed | Gate before→after | Rig-A x-check | Notes |
|---|---|---|---|---|---|---|---|---|
| `referee_f_10` | L | 0.65656 | 878/878 | 121 | 999 | WARN/PASS/PASS | PASS |  |
| `referee_f_2_10` | L | 0.65656 | 878/878 | 122 | 1000 | WARN/PASS/PASS | PASS |  |
| `referee_f_2_30` | L | 0.65656 | 878/878 | 122 | 1000 | WARN/PASS/PASS | PASS |  |
| `referee_f_2_40` | L | 0.65656 | 878/878 | 124 | 1000 | WARN/PASS/PASS | PASS |  |
| `referee_f_50` | L | 0.65656 | 868/872 | 124 | 994 | PASS/PASS/PASS | PASS |  |
| `referee_f_80` | L | 0.65656 | 868/872 | 124 | 994 | PASS/PASS/PASS | PASS |  |
| `referee_f_30` | L | 0.65656 | 878/878 | 122 | 1000 | WARN/PASS/PASS | PASS |  |
| `referee_2_00` | L | 0.65656 | 863/863 | 130 | 993 | PASS/PASS/PASS | PASS |  |
| `referee_f_90` | L | 0.65656 | 868/872 | 101 | 972 | WARN/PASS/PASS | PASS | light tex |
| `referee_00_2019` | L | 0.65656 | 863/863 | 131 | 993 | PASS/PASS/PASS | PASS |  |
| `referee_f_00` | L | 0.65656 | 878/878 | 124 | 999 | WARN/PASS/PASS | PASS |  |
| `referee_f_20` | L | 0.65656 | 878/878 | 124 | 999 | WARN/PASS/PASS | PASS |  |
| `referee_f_2_00` | L | 0.65656 | 878/878 | 121 | 999 | WARN/PASS/PASS | PASS |  |
| `referee_f_2_20` | L | 0.65656 | 868/872 | 123 | 993 | PASS/PASS/PASS | PASS |  |
| `referee_f_40` | L | 0.65656 | 868/872 | 123 | 993 | PASS/PASS/PASS | PASS |  |
| `referee_f_70` | L | 0.65656 | 868/872 | 125 | 993 | PASS/PASS/PASS | PASS |  |
| `referee_f_60` | L | 0.65656 | 868/872 | 104 | 973 | WARN/PASS/PASS | PASS | light tex |

Gates C1/C2/C3 are IDENTICAL before → after on all 17 (UV-only edit; the C1 lean-zone WARN on the female refs is pre-existing and unchanged). All 17 eye-checked (front + threeq, real 2K26 idle pose, before/after + leg A/B sheets): both legs striped, knee + hip patches gone, no other texture change.

### Cross-check vs C-RIG-A's three catches (rig_a/REPORT.md §2)
Verified with rig_a's own definitions (`work/crosscheck_riga.py`, `work/crosscheck.jsonl`): **17/17 PASS** — (1) seam twins v-matched (max |dv| 0.0091, p99 0.0024); (2) thigh: H_Hip-dominated verts included in stage A (J_Leg_/H_Quad_ have NO dominant verts on these files); thigh triangles brown 0 after fix; (3) waistband triangles (y 1.05–1.14, pants island) brown 0 after fix on all 17 (was 24–25/file). Leg-triangle brown counts match the good leg exactly (the remaining brown-centroid triangles are the foot sole, which samples brown on BOTH legs in the source texture).

### Pre-existing, untouched (not this defect)
- Gray/dark chest patch on the refs (in the source texture, identical in BEFORE renders).
- Forearm white band (bad forearm's island differs by a v-translation + mixed u-mirrors — needs a separate diagnosis; the v-constraint guarantees this lane never touched it).
