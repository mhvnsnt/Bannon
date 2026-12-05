# PS-4b LOG
Mon Nov 23 11:55:47 UTC 2026

## 2026-11-23 ~07:05 — donor-pair search
- Read PLAN.md §3/§7, PS-1 REPORT §0-§1.5, 2K26-BODY-MORPHS.md, blend_bodies.py.
- Local JOEMASHUPS lita/stephanie share 12,699-vert female M_Body, BUT repo paths hold different (2K24/2K25) mods, wave 3, NOT in the 59 DONE pool — rejected as the proof pair (task says DONE pool).
- Locomotive albert_1999/2000/kanetaru: M_Body 12,725, but bodies IDENTICAL (0.0mm) — zero delta, useless as blend. Same for Sting era pairs (12,755, 0.0mm).
- PROOF PAIR FOUND: Sting havoc89 (base) vs Tensai 2012 (donor): both M_Body 12,755 verts, mean 26.2mm / median 30.0mm / max 109.4mm — passes blend gates. Same height (1.975 vs 1.977m) so delta is bulk, not height. Both DONE pool (Sting 7 PR #315, Locomotive 7 PR #302). Local rigged copies in hand.
- Giant Bernard / Prince Albert are 2K19 .pac sources (subNN_yCS naming) — different topology family, not candidates.

## 2026-11-23 ~07:10 — pair verified + repo-fresh base
- verify_pair (Sting havoc89 vs Tensai 2012): 12,755 verts, mean 26.2mm, median 30.0mm, max 109.4mm; UVs 92.4% identical; 80.4% shared triangles. Passes blend gates (mean<100, median<50). Compare Melissa: 5.4/1.9mm, UV 95.8%, tris 84.8%.
- Repo blob check: tensai local rigged == repo blob 99eef26e (exact). Sting local out/ differs 28B from repo blob ae3506b3 — fetched the REPO sting_havoc89.glb (4,333,856 B, hash-verified) as the blend base.
- muse/web-upgrade head moved: 09eb8c99 -> 73c7a8a8 (re-check at push time).
- Proof pair: base = sting_havoc89 (repo DONE, PR #315), donor = tensai_2012 (repo DONE, PR #302), target Body_Tensai.

## 2026-11-23 ~07:20 — bake script + checks
- Wrote bake_donor_blend.py (check/bake/batch; imports blend_bodies recipe; append-aware targets; flip counts; JSON reports).
- Env note: system python3 has numpy 2.5.5 vs scipy 1.11.4 binary-incompatible — blend_bodies.py cannot import. Built .venv (numpy 1.26.4 + scipy 1.11.4) in the workdir; bake script + docs must record this.
- check sting+tensai: ok=true (26.2/30.0mm, UV 92.4%, tris 80.4%).
- check refusals work: sting vs albert_1999 (12755 vs 12725) and sting vs giant_bernard (no M_Body) both refuse with reasons.
- DISK-CLEAR: wave3e/converted-textured/ wiped 12:05 UTC mid-lane (lita/stephanie sources gone). My donors/ copies are safe. Do NOT depend on joemashups wave dirs.

## 2026-11-23 ~07:35 — proof bake DONE + mechanism tests
- Baked out/sting_havoc89_tensai_blend.glb (4,938,776 B): Body_Tensai @ 0.5 on 6 meshes (M_Body + M_Jacket/M_R_A_Acce/M_Shoes/M_Tights/M_U_Acce); 9 head-group meshes excluded. Flips: 4/23166 @0.5 (0.017%), 67/23166 @1.0 (0.29%) — far below Melissa's 1.3%/2.6%.
- Static bake exact: max err 0.00e+00 on M_Body/M_Tights/M_Jacket/M_Shoes.
- Append-aware test PASS: 2nd target Body_Havoc93 onto the blend -> weights [0.5, 0.25], targetNames both kept, 2 targets. Duplicate-name bake REFUSED with clear message.
- Quirk found: clearance push applies even with a zero-delta donor (4mm outward at w=1.0) — document it.
- Fixed: bake() now creates output parent dirs.

## 2026-11-23 ~07:45 — renders eye-checked 9/9 PASS
- All 9 renders eye-checked by me: 000/050/100 bind, 000/100 posed, 000/100 posed2 (shoulder+spine), 050 bodyonly, baked50. All PASS.
- 100 bind: full Tensai bulk on Sting, outfit holds, face unchanged. 100 posed2: jacket holds over bigger chest under twist, no tears.
- Disclosed: naive-pose fringe artifact identical at 0.0 and 1.0 (pre-existing source skinning + Y-down naive pose, not the morph).
- baked50 visually identical to 050_bind (math exact 0.00e+00).
- Doc render log updated with real verdicts; render_ps4b.py takes env overrides for repo paths.
- Rate limit OK (4828/5000). Push next: branch muse/part-swap-ps4b-donor-blend.

## 2026-11-23 ~07:55 — PUSHED: PR #482
- Branch muse/part-swap-ps4b-donor-blend @ cd0ecf7e, base muse/web-upgrade @ 73c7a8a8 (verified at push time; head had moved from 09eb8c99).
- PR #482: https://github.com/mhvnsnt/Bannon/pull/482 — OPEN + mergeable, 14 files, +1171/−0, 14/14 blobs verified on origin.
- Push notes: recursive-tree GET 500s on this repo (fixed by per-path contents checks — matches the new AGENTS.md truncation lesson); blobs via gh api (urllib unusable for large POSTs); token via GH_TOKEN env only.
- DONE. All done criteria met: bake script + docs + 1 proven second donor blend (Sting/Tensai, Body_Tensai, 9 renders eye-checked PASS).
