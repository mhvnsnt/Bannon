# Bannon — fighters / rigs / animations: everything NOT put together like WWE 2K26

- **Repo:** `mhvnsnt/Bannon` (private)
- **Date:** 2026-11-22, audit run ~22:00 UTC (17:00 EST)
- **Method:** GitHub read tools only (`list_pull_requests`, `pull_request_read`, `list_commits`, `search_code` repo-scoped, `get_file_contents` for `docs/HANDOFF_CURRENT_WORK.md` on `main`) + the three workspace plan files named in the task. No local clone, no code changes, no `phone_play` run, no PRs opened.
- **Task:** owner 2026-11-22 — what else about the game needs to be fully put together just like the WWE 2K26 code? Audit fighters/rigs/animations against 2K26 code and find everything not put together like 2K26.
- **Labels:** **measured** (a repo file / PR / search result read in this lane), **carried** (measured in the prior plans `bannon-animations-plan.md` / `bannon-universal-animations-plan.md` / `bannon-2k26-data-live-wiring.md`, not re-measured here), **unknown** (searched, not found — do not invent).

## 0. Headline — the one-paragraph verdict

**One 2K26 clip plays as an attack in a live match: the chop, motion 4662 'Reach – Chop', 138f, 73 tracks, via `BANNON_K26` / `K26_AUTO` (PR #353, merged to `main`). The stance is frame 0 of that same chop. Everything else a fighter does is procedural engine / physics states, not a 2K26 clip.** That headline is unchanged — but the ground under it moved a lot since the prior plans were written (see §1). The biggest new finding of this lane is not a clip count, it is a **fighter** finding: open PR #388 puts **587 fighters** on the roster, but **894 of 936 models are Tier-4 gated** and the model-less fighters fight on **one shared archetype body with a stand-in look**, and their real 2K26 moves are **indexed but NOT pinned** into their movesets. So Bannon now has 587 selectable fighters of whom almost none fight on their own 2K26 rig with their own 2K26 moves. That is the furthest thing in the game from "put together like 2K26", and it did not exist as a gap when the prior plans were written.

**Scoreboard (measured this lane unless noted):**

| Measure | Value |
|---|---|
| 2K26 clips live in a match (of 97 landed) | **1** — chop 4662 |
| 2K26 clips decoded (of 4,829 records) | **169** (carried; 4,779 not decoded) |
| 2K26 clips baked, merged (PR #352) | **150**, merged to `muse/web-upgrade` only — **not in `main`**, engine half owed |
| Paired moves live (attacker + receiver via J_Opponent) | **0** — no runtime code uses `J_Opponent` |
| Locomotion clips live (idle / walk / run) | **0** — locomotion is frame 0 of the chop |
| Dive clips live / submission clips live | **0 / 0** — `poseDive` procedural, Frog Splash data-only; no `poseHold` / `poseSub` |
| 2K GLBs re-converted to 16-influence skinning | **4** (Cody, Punk, AJ, Flair — per HCW on `main`); converter fix merged as PR #264, re-conversion wave owed |
| Twist/helper joints driven | **0** — `H_*_tw*` left at rest |
| Fighters on their own 2K26 rig with their own 2K26 moves | **~0 of 587** (PR #388, open — see G12) |
| `main` head | `eb352e4` (PR #357, 2026-11-22 16:45 UTC) — **unchanged** |
| `muse/web-upgrade` head | `2ce41ce0` (PR #390 merged 2026-11-22 21:52 UTC) — **~20+ merges ahead of `main`** |
| Open PRs | **23** (was 27 in the animations plan, 21 in the gap audit) |

## 1. What changed since the prior plans — corrections this lane makes to the record

The prior plans were baselined at head `eb352e4` with 27–28 open PRs. All of the following were **verified live in this lane** and supersede the prior plans where they conflict. (This is the "fixed here" part of the task: no repo code was changed — there is no local clone and no write approval in this lane — but the audit record is corrected, with sources, so no later lane works off stale PR states.)

1. **PR #352 (150 baked 2K26 clips) is MERGED** — closed, merged True, 2026-11-22 19:51 UTC, into `muse/web-upgrade`. The prior plans call it "open, data half". It is now merged data — but only to `web-upgrade`, not to `main`, and the engine half is still owed (PR #130, open). Do not cite #352 as open; do not cite it as live.
2. **PR #128 (VPW2 movesets — 98 wrestlers, 14,118 moves) is MERGED** — closed, merged True, 2026-11-21 15:25 UTC, base `main`. The prior plans call it "open, no merge, Mars reviews first". The VPW2 moveset data is in `main`. What is still owed is unchanged: NPY clip → Bannon clip conversion for the 1,101 used clips, VPW2 skeleton → Bannon rig retarget, and **0 VPW2 clips play in a match**.
3. **PR #117 is MERGED** (2026-11-21 15:25 UTC, base `main`) — so **PR #130 (M5 move-execution seam) is no longer stacked/blocked on #117**. Its only remaining gate is Mars's review. Same for **PR #142 (merged 2026-11-21)** — **PR #147 (side-by-side viewer) is no longer stacked on #142**; Mars review is its remaining gate. The prior plans' "stacked on #117 / #142" blocker lines are stale.
4. **PR #264 (2K skinning fix) is MERGED** — closed, merged True, 2026-11-22 04:01 UTC: "the converter inverted every skeleton + dropped AJ's skins". The converter fix exists. The **re-conversion wave for every other 2K GLB is still owed** (HCW on `main`, verbatim: "Only Cody, Punk, AJ and Flair were re-converted with the fix … the re-conversion wave … is owed for every other 2K GLB; then run `fix_2k_euler.cjs --sweep` … and `fix_skin_complete.cjs --sweep`").
5. **Euler inversion is DONE, not owed.** 158 inverted 2K skeletons repaired (`tools/model_diag/fix_2k_euler.cjs`, XYZ → ZYX, validated 175/175 joints); HANDOFF.md: "Repair 158 inverted 2K skeletons (2026-11-22, 9708fff)". Do not schedule a re-conversion to fix skeletons — HCW is explicit: "do not re-convert these 158 to fix the skeleton — it is done." New GLBs from the old converter still need `fix_2k_euler.cjs` per file / `--sweep`.
6. **PR #384 and #385 are MERGED** (to `web-upgrade`, 2026-11-22 20:51 / 21:10 UTC): bf01 create-a-moveset layouts + `.mcd` handoff; wave-2 model audit ("SDB name join: 247 slots unmasked"). The 247-slot join is a **name join, not "Sdb decoded"** — do not cite it as Sdb progress.
7. **PR #390 is MERGED** (to `web-upgrade`, 2026-11-22 21:52 UTC): Cody Callahan full wiring — 3 Tripo models as front/default attires. PR body, measured: "no real moveset yet (technician archetype template via the runtime backfill)". Tripo is AI-generated geometry, not 2K26 files — see G12.
8. **PR #388 is OPEN (new): "Roster + movesets for all 591 audit people"** — 587 distinct fighters, `src/data/roster.json` 82 → 650 entries, 689 moveset sets / 450,209 assignments. PR body, measured: "894 of 936 are Tier-4 gated", model-less characters "fight on the shared archetype body with a stand-in look", and "the real 2K26 moves are indexed but NOT pinned into the 439 `roster_movesets` slots — same owed work as for the existing 37 index characters." This is the largest new fighter/rig/animation gap in this lane (G12).
9. **Open PRs now 23**, not 27/21. Still open and animation-gating: **#130** (seam), **#147** (viewer), **#148** (J_Hips root motion), **#144** (physics wire-up), **#140** (Wrestling Empire engine), **#118** (P5–P7/P9 incl. dive tiers), **#198** (Joemashups mods), **#388** (591 roster), **#386** (Tripo Kiko Tanaka), **#387** (desk fix), **#382** (TNA, DRAFT), **#359 / #272 / #270 / #229** (creator), **#241 / #237 / #166 / #123 / #121 / #120 / #116**. Merged since the plans and no longer open: #352, #356, #358, #369, #371, #372, #374, #375, #376, #384, #385, #390, #128, #117, #142.
10. **`main` vs `web-upgrade` divergence is worse, not better.** `main` is still `eb352e4` (16:45 UTC); `web-upgrade` is now `2ce41ce0` (21:52 UTC). Everything merged since 16:45 UTC — #352 baked clips, #369 steps, #371 desk, #384 moveset layouts, #385 audit wave 2, #390 Cody Callahan — exists in `web-upgrade` only. Until `web-upgrade` is merged/fast-forwarded into `main` (or the hosted build is built from `web-upgrade`), the owner-played build contains none of it.

## 2. The 2K26 reference — what "put together like 2K26" means for fighters/rigs/animations

Consolidated from the measured pieces (HCW on `main`, CLAUDE.md, `docs/2K26-CLIPS-ANIMIT.md` via prior plans, `docs/2k-skinning/*`, `docs/RIG_PIPELINE_STATUS.md` via prior plans). This is the bar every gap in §3 is scored against.

- **One template rig.** 169/171 2K GLBs on the identical stance (hips 1.087 m, head 1.776 m, feet 0.099 m). **166-joint rest skeleton** in AnimIT (`skeleton_ref_26.json` — **not vendored in Bannon**; fetch from the AnimIT repo). Every 2K26 clip plays on every 2K26 wrestler because the clips write local joint rotations onto the same joints; proportions live in the mesh.
- **Skinning: up to 16 influences per vertex.** 2K stores up to 16; the mesh deforms through helper bones as well as main bones.
- **Twist/helper joints are driven.** `H_Elbow_L_tw01/tw02` at 1/3 and 2/3 of the forearm, `H_Bicep`, `H_Delt`, `H_Quad_Jig`, etc. 2K's runtime drives them (twist distribution / jiggle); a twist applied at the wrist is distributed down the forearm instead of candy-wrapping it.
- **Clips: one JSON per clip, 60 fps, per-track translation offsets (cm) + absolute local quaternions, 166-joint skeleton space.** 26-track = 22-joint body core + `vector` + `J_Root` + `J_anim_origin` + 1 unnamed prop/IK track. 64-track adds fingers, 73-track adds 9 more. Facial (8 tracks), camera (3), object (17–28 tracks) carry no skeleton joints.
- **Frame conversion (FK-measured, BANNON_K26):** `q -> (x,-y,-z,w)`, `t -> rest + (x,-y,-z)/100`. `J_Opponent` / `J_Dock` / `J_anim_origin` / `J_Cam*` are alignment tracks, not body joints. `J_Root` stays on the mat; `J_Root` horizontal travel stays with the fighter.
- **Paired moves are authored as pairs.** Grapple clips are authored on a shared root frame and aligned at runtime by the `J_Dock` / `J_Opponent` anchor nodes, with feet pinned by `J_FootIK_L/R` effectors (`docs/movement/STUDY_2K.md`, measured this lane). Attacker and receiver are one move, not two singles.
- **Root motion is a first-class channel.** `J_Root` / `J_Hips` travel is what makes a move travel across the ring instead of sliding in place. 2K26 has it in the clip (root `t` is world-space root motion on the ground plane).
- **Timing comes from the clip.** The move ends when the clip/physics says it ends — attack timing is driven by the clip's impact frame.
- **Capture-first.** 2K22 shipped 3,400+ new mocap animations; current stars are photogrammetry-scanned. Moves are captured, not hand-keyed; faces are scanned, sculpt is the fallback for legends without a modern scan.

## 3. Gap table — fighters / rigs / animations

Each gap: **what is broken** (measured) → **what 2K26 does** (§2) → **fix** → **exact VM step**. Ordered by live difference, not by ease. Gaps G1–G7 are "the fighter does not move like 2K26"; G8–G11 are "the body does not deform/move like 2K26"; G12 is "the fighter is not the fighter"; G13–G18 are the missing layers and channels; G19–G22 are the other games, carried forward with status updates.

### G1 — Only 1 of 97 landed clips plays in a match (the chop)

- **Broken (measured, HCW on `main`):** `BANNON_K26.play(fighter, clipHash, {loop, speed, start})` exists and is proven — one clip, motion 4662 'Reach – Chop', 138f, 73 tracks, via `window.K26_AUTO`. The other **96 landed clips** (powerbombs 50005/50079/11753, suplexes 4022/11752/15409, clotheslines 11704/11706/18152, chokeslams 1294/50378/50552/50199, ground reversals 23–27, breakers 130/132/133, kick reversal 825 ×16, entrance 8407) are decoded and numerically verified (exact bit consumption 124/124, finite samples 124/124, unit quaternions 1.0000) but have **no AUTO wiring and no move-execution wiring**. PR #352 baked 150 STUDIO clips from the 97 (`.jgz`, roles in `k26-clip-roles.json`, grapple segments split at receiver apex, windowed strikes) — merged to `web-upgrade` only (§1.1), engine half owed.
- **2K26 does:** every verified move is playable; the clip library is the moveset.
- **Fix:** wire one move at a time into `K26_AUTO` after the chop — idle/walk/run loops first, then strikes, grapples, slams, reversals (HCW owed order (a)). One move, one proof, one PR; never 10 moves in one PR.
- **Exact VM step:** on a checkout of `muse/web-upgrade` (after #352 is in hand there): `node tools/harness/rig2k_probe.cjs --p1 STING --p2 LOCOMOTIVE` → `node tools/harness/k26_play_truth.cjs` with the next clip hash → live Toxin-vs-Locomotive match → `node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html`, save `report.json`. Land per-clip JSON in `assets/moves/2k26/clips-animit/`, refresh `clips-manifest.json`, add the clip dir to **both** deploy lists if not already there (`tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` + `scripts/bundle_apk_assets.cjs`) — the dir is already listed in both per the data-live plan, confirm at PR time, do not assume.

### G2 — There is no locomotion: idle / walk / run is frame 0 of a chop

- **Broken (measured, HCW):** AUTO calm/locomotion = "the 2K26 stance (frame 0 of 'Reach - Chop', measured fighting stance)". A fighter standing, walking, or running is frozen in the first frame of an attack animation. There is no idle loop, no walk cycle, no run cycle live.
- **2K26 does:** distinct idle, walk, run, and turn locomotion clips, blended by speed; stance is a stance, not an attack's first frame.
- **Fix:** decode the locomotion banks first out of the 4,779 undecoded clips (see G3's decode run — same run, locomotion selection first), wire idle → walk → run as the AUTO locomotion set, with blend by speed. The chop's frame 0 retires as the stance the day the first real idle lands.
- **Exact VM step:** `tools/2k26-clips-animit/pull-animit-*.sh` with `selection-all-verified.json` (932 moves / 4,829 clips), locomotion selection first. Check VM disk first — the bf03 batch was disk-gated at 5.0 GB free. Then G1's proof chain per clip.

### G3 — 4,779 of 4,829 clips still not decoded

- **Broken (carried, selection file in repo):** 169 decoded, 97 landed (26 motions, 71.1 MB). `selection-all-verified.json`: 932 verified moves (774 named), 4,829 clip records in 26 MotionArea banks (bakedfile01 + bakedfile03), 93,859,816 compressed bytes. **4,779 not yet decoded.** No new decode PR has landed since PR #231.
- **2K26 does:** the full bank is the game; 26 motions is a demo, not a roster.
- **Fix:** run the full decode on the VM with the vendored AnimIT K26 decoder (MIT, `tools/2k26-clips-animit/`, 8 decoder `.cs` files + .NET 8 headless harness). Land per-clip JSON + refresh manifest; 97 landed skipped by hash.
- **Exact VM step:** `cd tools/2k26-clips-animit && ./pull-animit-*.sh` with `selection-all-verified.json`; verify each clip the AnimIT way (exact bit consumption, finite samples, unit quaternions) and FK-verify (bone lengths rigid, root path smooth, no teleports) before landing. Disk check first (see G2).

### G4 — Paired moves do not exist: `J_Opponent` is never read by any runtime code

- **Broken (measured this lane, repo-scoped `search_code`):** `J_Opponent` appears in the repo only in `docs/movement/STUDY_2K.md` (prose: grapples aligned at runtime by `J_Dock`/`J_Opponent`, feet pinned by `J_FootIK_L/R`) and in `assets/moves/2k26/clip-joint-hashes.json` (hash → name table, incl. `H_Elbow_L_tw01`). **No engine, brick, or harness file reads `J_Opponent`, `J_Dock`, or `J_FootIK_*` at runtime.** `BANNON_K26` explicitly *skips* `J_Opponent`/`J_Dock`/`J_anim_origin`/`J_Cam*` — correct for a single-body play, fatal for a paired move. The receiver variants exist in the clip data (tell apart by FK — receiver hips lifted/inverted — never by name), but no paired playback exists. Every grapple/slam in a live match today is a single-body clip or procedural physics, never a 2K26 attacker+receiver pair.
- **2K26 does:** grapples authored as pairs on a shared root frame; attacker clip's `J_Opponent` track places the receiver per frame; `J_FootIK` pins the feet. That is 2K's grapple contract, and it is in the data.
- **Fix:** build paired playback in `BANNON_K26`: for each grapple, load attacker + receiver clips, align per frame by the attacker clip's `J_Opponent` track (`J_Dock` / `J_anim_origin` as the contract), drive engine attack timing from the clip's impact frame. Verify with the side-by-side viewer (#147) — Bannon side must play full-length, not the 0.43 s Gore fragment.
- **Exact VM step:** (a) merge #147 (viewer — now unblocked on #142, §1.3) so paired moves have a gate; (b) in a checkout, extend the `BANNON_K26` brick with a `playPaired(attacker, receiver, clipHash)` path that reads the `J_Opponent` track from the attacker clip JSON instead of skipping it, positions the receiver body from it each frame, and pins feet from `J_FootIK_L/R`; (c) prove on one grapple first (a powerbomb — 50005 has the FK proof already: 411f, root path 332.2 cm) with `k26_play_truth.cjs` + live match + viewer side-by-side; (d) one paired move per PR. **Do not** start by writing a new pairing system — the contract is already in the clip data; the missing piece is the 30-odd lines that read it.

### G5 — No clip-driven impact timing: the engine decides when a move ends, not the clip

- **Broken (measured, HCW owed (c)):** "engine attack timing driven by the clip (impact frame), 'the move ends when the clip/physics says it ends'." Today attack timing is engine/procedural; the clip is choreography the engine may cut short or overrun.
- **2K26 does:** the clip's impact frame is the hit; the move's duration is the clip's duration as resolved by physics.
- **Fix:** wire the impact frame from `k26-clip-roles.json` (roles file already carries strike windows/contacts for the 150 baked clips) into the move-execution seam (#130) so `ExecuteWiredMove` times the hit and the end from the clip.
- **Exact VM step:** merge #130 (now unblocked on #117, Mars review only, §1.3), then land the impact-frame wiring as the seam's first clip-driven behaviour, proven by a live match where damage lands on the clip's impact frame, not on a timer.

### G6 — The move-execution seam is still open: a playable clip is not a fought move

- **Broken (measured, open PR list this lane):** PR #130 "M5: move-execution seam — wired moves play with Bannon physics" is **open, not merged**. A wired DataTable move must flow MoveID → `ExecuteWiredMove` → four gates (Lift / Struggle / Exertion / …) before a clip becomes a move with cost, resistance, and a resolved outcome. Until it merges, new clips can be *played* (probe / viewer) but not *fought with*.
- **2K26 does:** moves are gated, costed, and resolved by the game's systems; a lift can be Clean / Struggle / Dropped / Collapse / Crash / Stall.
- **Fix:** merge #130 after Mars review. Its base #117 is merged (§1.3) — there is no longer a stacking excuse; the only gate is the review.
- **Exact VM step:** Mars reviews #130 → merge → re-run the G1 proof chain for the chop through the seam (chop as a wired move, not as an AUTO demo) → then wire the next move through the seam, not around it.

### G7 — Dive gap and submission gap: two whole move families are procedural or absent

- **Broken (measured this lane, repo-scoped search):** `poseDive` exists in the engine (`Fighter.prototype.poseDive`) and is **fully procedural today; Frog Splash clip is data-only** (`docs/liftphys-every-move-plan.md`, `docs/HANDOFF_CURRENT_WORK.md`). No dive clip plays in a match. Submissions are worse: **no `poseHold` / `poseSub`** — "no dedicated clip path for submissions was found", "NO dedicated hold mechanic" (`docs/handoff/web-upgrade-physics.md`, `docs/handoff/web-upgrade-exertion-d-BRIEF.md`); Ankle Lock wires via `move_clip_map` + PAIRS only; `GROUND_CHOKE` has states `['grab','deliver']` and no hold.
- **2K26 does:** dives and submissions are mocap clips with attacker + receiver, impact frames, and hold states.
- **Fix:** decode the 2K26 dive/slam banks first (they are inside the 4,829), wire one dive — Frog Splash first, it is the named gap — prove it in a live match; then decode the submission/hold banks, build `poseHold` / `poseSub` from them, wire one submission, prove it. `poseDive` stays procedural until a dive clip lands; do not rename a procedural pose and call it done.
- **Exact VM step:** same decode run as G3, dive + submission selections prioritised after locomotion; one dive PR, one submission PR, each with the G1 proof chain + a live match where the dive/submission actually lands.

### G8 — Skin weights truncated: 4 of up to 16 influences; only 4 fighters re-converted

- **Broken (measured, HCW on `main` + `docs/2k-skinning/DEFECT_CATALOG.md` D3):** "2K stores up to 16 influences/vertex; the converter kept 4 and discarded the rest (body mean 2.3%, jacket mean 7.7%, max 34% on single verts), deleting helper-bone influence disproportionately." Real stretching at elbows/shoulders/jackets. "Only Cody, Punk, AJ and Flair were re-converted with the fix." PR #264 merged the converter fix (2026-11-22 04:01 UTC) — the fix exists, the **re-conversion wave for every other 2K GLB is owed**. `docs/2k-skinning/DIAGNOSIS.md` records the pre-fix extreme: AJ Styles' attire shipped 12 of 19 meshes with no skinning at all (gloves, jacket, hood, tights, kneepads, shoes, hair frozen at bind pose while the body moved) — that specific defect is what #264 ("dropped AJ's skins") fixed for AJ; the wave is what fixes it for everyone else.
- **2K26 does:** up to 16 influences per vertex, helper-bone influence intact; jackets and elbows do not stretch.
- **Fix:** re-convert every 2K GLB except Cody/Punk/AJ/Flair with the fixed converter (source `.mcd` on the VM), then `fix_2k_euler.cjs --sweep` (leaves upright files alone) and `fix_skin_complete.cjs --sweep`. One PR per batch, rig-proof per GLB (`skinqa` + `rig2k_probe.cjs`).
- **Exact VM step (and one verification this lane could not settle — do it first):** count the influence sets on a re-converted GLB. glTF carries 4 influences per `JOINTS_n`/`WEIGHTS_n` set, so 16 influences needs `JOINTS_0`–`JOINTS_3`. The repo's `tools/yobj2glb/yobj_to_gltf.py` writes top-4 → `JOINTS_0`/`WEIGHTS_0` and next-up-to-4 → `JOINTS_1`/`WEIGHTS_1` (8 max), and `jboy_merge_part.py` comments "2K uses 8-influence skinning" — which contradicts HCW's "16 influences, not 4". **Before the wave, run on the VM:** `node -e` / a GLB dump on a re-converted Cody/Punk/AJ/Flair GLB listing which `JOINTS_n` sets exist and the max influences per vertex. If the fixed converter tops out at 8, the wave's target is 8, not 16, and HCW's "16" needs correcting — do not run a 16-influence wave through an 8-influence converter and call it done. If it writes `JOINTS_0`–`JOINTS_3`, proceed as written.
- **Also:** a clip cannot play "perfectly" on a body whose skinning stretches at the elbow — skinning is part of the retarget, not after it. No rig is "done" until its skin weights are fixed *and* its twist helpers are driven (G9).

### G9 — Twist / helper joints undriven: the forearm candy-wraps

- **Broken (measured, HCW on `main` + repo-scoped search this lane):** "2K rigs carry H_ helper joints (H_Elbow_L_tw01/tw02 at 1/3 and 2/3 of the forearm, H_Bicep, H_Delt, H_Quad_Jig...). 2K's runtime drives them (twist distribution / jiggle); we leave them at rest, so a twisted wrist candy-wraps the forearm." The joints exist in the data — `H_Elbow_L_tw01/tw02` are in `docs/rig-mechanics/cody_rhodes_full_rig.md` (parent `J_Elbow_L`, offsets 0.0973 / 0.1917) and in `assets/moves/2k26/clip-joint-hashes.json` — but **no driver code was found anywhere in the repo**: repo-scoped search for `H_Elbow_L_tw01` returns docs + hash tables only, and for `TwistCorrective` returns nothing in Bannon (only Unreal Engine sources in other repos).
- **2K26 does:** twist distribution — a wrist twist is spread across `tw01`/`tw02` so the forearm rotates without collapsing.
- **Fix:** build a twist-distribution driver (UE TwistCorrective / RBF pose-driver pattern): for each `H_*_tw*` joint, drive its rotation as a fraction of its parent joint's twist (tw01 ≈ 1/3, tw02 ≈ 2/3 along the forearm, per the rig doc offsets). Prove on a twisted-wrist clip — no candy-wrap — with a before/after `rig2k_probe` shot.
- **Exact VM step:** (a) in a checkout, add a twist pass to the `BANNON_K26` frame application (web) — after the clip writes the parent joint, distribute the parent's twist-axis rotation to `H_*_tw*` children by their rest-pose fraction; (b) same pattern in UE as a TwistCorrective node once the UE lane takes it; (c) prove with a clip that twists the wrist (any grapple with a wrist lock; if none is landed yet, use the chop's windup as a negative control and a 73-track clip with finger/wrist tracks as the positive proof); (d) land as its own PR — do not bundle it into a decode PR.

### G10 — Two writers per bone: the pose ledger exists for 2K bodies only

- **Broken (measured, HCW on `main`):** while a 2K26 clip owned the body, J_Root sat on the mat (0.000), hips 0.91–0.96 m, feet 0.06–0.17 m. "The instant the clip ended and the retarget took the bones back the left foot rose to 0.52–0.70 m and hips to 1.18 m — the crushed/folded body. FIX (2K bodies): BANNON_K26 below — 2K animation owns a 2K body. FIX (non-2K bodies): same principle — clip authority over procedural aim; owed."
- **2K26 does:** one writer per bone at a time; the clip owns the bones it drives until it releases them.
- **Fix:** extend the pose ledger to non-2K bodies: a clip owns the bones it drives until it releases them, and the procedural engine never aims a bone the clip owns.
- **Exact VM step:** implement the ledger in the engine's pose application (the same place `BANNON_K26` asserts clip authority for 2K bodies), then prove by the wave-3 test on a Mixamo body: clip ends, left foot stays on the mat (0.06–0.17 m, not 0.52–0.70 m), hips stay 0.91–0.96 m (not 1.18 m). Until that test passes on a non-2K body, "works on all rigs" fails on every rig — the failure is in the handoff, not in the clip.

### G11 — Two clip universes that do not cross: 2K26 clips play only on J_ bodies, the 973-clip bank plays only on Mixamo bodies

- **Broken (measured, HCW + CLAUDE.md + prior plans):** `BANNON_K26.play` works "on any rig2k body" — the 2K J_ skeleton only. The canonical web rig is Mixamo 58-joint (`docs/RIG_PIPELINE_STATUS.md`: 61 GLBs, `BONE_MAP_EXACT` + `__boneOf`), and the 973-clip Bannon bank (673 `mixamorig*` + 298 MDickie-convention `J_*`/`F_*`/`N_*` clips) maps onto Mixamo — but **no J_ → Mixamo retarget exists**, and no Mixamo → J_ retarget exists. A 2K26 clip cannot play on a Mixamo body; a Bannon-bank clip cannot play on a 2K body. The two libraries are mutually unplayable, so a fighter's rig decides which moves they can ever do.
- **2K26 does:** one skeleton, one clip library, every wrestler.
- **Fix:** build the per-source joint maps FK-measured, one at a time: 2K26 J_ → Mixamo 58 first (rest-pose FK through the J_ skeleton, bone-by-bone map into Mixamo, scale cm → m via the `/100`, axis permutation `q -> (x,-y,-z,w)`, rest-pose offset). Each map gets an FK proof before any clip ships on it. Root motion is a first-class channel in the map (G13) — a retarget that drops it is not done. Fingers/face/props are separate channels (G15): body first, fingers second, face/props last; skip what a target rig does not have — do not fail a whole clip for a missing finger track.
- **Exact VM step:** (a) vendor `skeleton_ref_26.json` into the repo (see G14 — it is currently fetched from AnimIT, not in Bannon); (b) write the J_ → Mixamo map as a data file + a `fk_verify`-style proof script, proven on the chop first (chop on a Mixamo body must match chop on a J_ body joint-for-joint within tolerance); (c) land map + proof as one PR, then one clip family at a time. Do not attempt a mega-skeleton — one canonical target per build, with adapters (Mixamo 58 web, J_ for 2K bodies, UE PoseSearch/Chooser over the 2K26 library).

### G12 — NEW, biggest fighter gap: 587 fighters, almost none on their own rig with their own moves

- **Broken (measured, PR #388 body + open-PR list, this lane):** PR #388 "Roster + movesets for all 591 audit people" — 587 distinct fighters, `src/data/roster.json` 82 → 650 entries, 689 moveset sets / 450,209 assignments. PR body, verbatim substance: **894 of 936 models are Tier-4 gated**; model-less characters "fight on the shared archetype body with a stand-in look, and their bios say so plainly"; "the real 2K26 moves are indexed but NOT pinned into the 439 `roster_movesets` slots". And PR #390 (merged to `web-upgrade`): Cody Callahan wired with 3 **Tripo** models as front/default attires, "no real moveset yet (technician archetype template via the runtime backfill)". Tripo is AI-generated geometry, not 2K26 files.
- **2K26 does:** every roster member fights on their own scanned body, on the one template rig, with their own moveset decoded from their own moveset file.
- **Fix (in order):** (1) merge #388 only with its own caveats attached — it is selectability, not fighters; do not present 587 selectable names as 587 fighters. (2) Pin the real 2K26 moves: the moveset files exist in-repo (PR #384 merged bf01 create-a-moveset layouts; #388 verified 673 moveset files present) — pin indexed 2K26 moves into the `roster_movesets` slots per fighter, starting with the existing 37 index characters, then the 500 new ones. (3) Un-gate the models: the 936-charId audit (waves 1+2 merged, #358/#385) is the queue — texture and land the stock GLBs per batch (the #359–367 texturing queue was not re-verified in this lane; re-check live before citing), decimate to the 18k fighter target, re-convert skinning (G8), and replace the shared-archetype stand-in per fighter as their real model lands. (4) Tripo stand-ins (Cody Callahan, Kiko Tanaka #386) stay labelled as stand-ins until a real 2K26 model replaces them; never present a Tripo body as a 2K26 body.
- **Exact VM step:** (a) pinning lane: `assets/moves/moveset_2k26_index.json` → `assets/moves/roster_movesets.json` slot fill, one batch per PR, proven by a live match per batch where the fighter does their own move; (b) model lane: per-batch `decimate_rigs.cjs --target 18000` + `skinqa` + validate + Toxin-vs-Locomotive probe + `phone_play` (fighters+ref target 54k tris); (c) do not merge #388's "587 fighters" language into any user-facing roster count without the stand-in label.

### G13 — Root motion is not wired through the engine (2K26 has it in the clip; Bannon does not use it)

- **Broken (measured):** the 2K26 root-motion problem is the same as 2K19's, and only 2K19 has a PR for it: **PR #148 "J_Hips root motion decoded — 138 PARTIAL moves to FULL" is open, not merged, and is 2K19 YANM clips, not 2K26.** No PR in the repo wires 2K26 root motion through the engine. `BANNON_K26` keeps "J_Root horizontal travel … with the fighter" visually, but there is no engine-side root-motion channel: no proof that the physics body, the ring position, and the opponent's distance follow the clip's travel, and no 2K26 equivalent of #148's validation (big boot 2.6 m at 2.8–4.6 m/s; German suplex min separation 30.9 cm at frame 83 = exactly the FK fall-onset frame).
- **2K26 does:** root motion drives the fighter across the ring; a move that travels 2.6 m travels 2.6 m in the game, not in place.
- **Fix:** merge #148 for the 2K19 method, then build the 2K26 equivalent: the `J_Root`/`J_Hips` tracks already in the AnimIT clips are the source — wire them as the engine's root-motion channel so the physics body follows the clip.
- **Exact VM step:** (a) merge #148; (b) add a `J_Root` root-motion channel to `BANNON_K26.play` that moves the fighter's physics root by the clip's root `t` each frame (with the mat clamp: J_Root stays on the mat); (c) validate on the chop and on a travelling move (Powerbomb 3, motion 50005, root path 332.2 cm — the FK proof already exists) that the fighter ends where the clip says, and the opponent's separation matches FK at the fall-onset frame; (d) land as its own PR. Do not conflate #148 (2K19, open) with a 2K26 root-motion landing.

### G14 — The 166-joint rest skeleton is not in Bannon: FK verification depends on a file fetched from AnimIT

- **Broken (measured, `tools/2k26-clips-animit/README.md` via search this lane):** "`skeleton_ref_26.json` is NOT vendored; fetch it from the AnimIT repo (`app/Porter/engine/data/skeleton_ref_26.json`)." `fk_verify.py <clip.json> <skeleton_ref_26.json> <out.png>` runs FK through AnimIT's 166-joint rest skeleton — but the skeleton file is not in Bannon. Every FK proof in this program depends on a file Bannon does not own.
- **2K26 does:** the skeleton is the game's own data, always in hand.
- **Fix:** vendor `skeleton_ref_26.json` into Bannon (it is AnimIT's data file; AnimIT is MIT — record the licence + commit `0fb2c28` in `THIRD-PARTY-NOTICES.md`, same as the decoder files), next to the decoder, so `fk_verify.py` runs from a clean checkout with no fetch step.
- **Exact VM step:** fetch `app/Porter/engine/data/skeleton_ref_26.json` from isMrSUL/AnimIT at commit `0fb2c28`, place at `tools/2k26-clips-animit/skeleton_ref_26.json`, add the THIRD-PARTY-NOTICES entry, verify `fk_verify.py` runs on motion 4662 and motion 50005 from a clean checkout. Small PR; do it before the G3 decode run, not after.

### G15 — Fingers, face, and props are unplayed channels

- **Broken (carried + unknown):** 64-track clips add fingers, 73-track add 9 more; facial (8 tracks), camera (3), object (17–28 tracks) carry no skeleton joints. The chop is a 73-track clip, so its extra tracks exist in the landed data — but **whether `BANNON_K26` drives fingers, face, or props was not verified in this lane** (no code read of the brick's track application; the brick is in the end bricks of `BANNON_v150.src.html`, which is too large for the read tools and not code-search-indexed). Treat as **unknown, not as done**.
- **2K26 does:** fingers grip, faces sell, props/objects move with the clip.
- **Fix:** body first, fingers second, face/props last; skip what a target rig does not have — do not fail a whole clip for a missing finger track.
- **Exact VM step (VM checkout read, not this lane):** read the `BANNON_K26` brick's track loop in `BANNON_v150.src.html` and record, per track class (body 22 / fingers / facial / camera / object / `vector` / prop-IK): applied, skipped, or errored. Land the answer as a one-paragraph note in `docs/2K26-CLIPS-ANIMIT.md` before claiming any 64/73-track clip "plays fully".

### G16 — Active ragdoll on top: not built (2K26 animation as base layer, Bannon ragdoll on top)

- **Broken (carried, owner direction 2026-11-22):** the engine should work "more like the WWE 2K26 engine but with all our engine stuff built in … euphoria type stuff … real endorphin type falls and ragdolls … all really working and wired in on top of the WWE 2K26 stuff". In the web build that means 2K26 animation as the base layer, Bannon active ragdoll (physics follows the animation with per-joint motor strength, blends to full ragdoll on impact and back via get-up clips) on top, Rapier as the physics world. **No active-ragdoll layer was found in this lane's searches; physics states and grapples stay with the engine (HCW).** Rapier is pinned at **0.14.0 — do NOT bump to 0.21.0** (PR #322 conflict: PPP wrote against 0.21.0, live engine pins 0.14.0; modules kill-switched + never-throw). Get-up clips — the return path from ragdoll — are named in the direction but no get-up clip set was identified in this lane; treat as **unknown**.
- **2K26 does:** (the reference here is the owner's direction, not a 2K26 file — 2K26 itself does not ship euphoria; this is Bannon's layer on top of 2K26's base, and it must be labelled as such, not as "how 2K26 does it").
- **Fix:** separate lane after paired moves play — do not bundle it into a decode PR. Per-joint motor strength, blend to full ragdoll on impact, back via get-up clips.
- **Exact VM step:** (a) inventory the get-up clips in the 4,829 (they are in the banks; name them before building the return path); (b) build the motor layer on Rapier 0.14.0 in a branch, proven on one slam (Powerbomb 3) with the blend visible in a live match; (c) UE parallel: PoseSearch/Chooser over the 2K26 clip library, PhysicsControl for active ragdoll, ContextualAnimation for paired moves.

### G17 — The seam gates are review-gated, not code-gated — and the queue to merge them through is broken

- **Broken (measured):** #130, #147, #148 are all open, all now unblocked on their stacking bases (§1.3), all gated only by Mars review. But merging to `main` today does not update the playable build: **CI is down for billing; Pages frozen at run #213 (2026-10-14); `dist/` empty since 2026-10-08** (carried from HCW). `main` is behind `web-upgrade` by ~20+ merges. The hosted VM build (`http://132.145.194.139/bannon/BANNON_v150.html`) is the currently testable surface, updated via the deploy tree, not via Pages.
- **Fix:** (1) owner clicks repo → public (free GitHub-hosted runners) or sets up the self-hosted runner in `tools/ci/self-hosted-runner/` — owner-only, agents cannot do it; (2) merge `web-upgrade` → `main` before any new "in the build" claim; (3) Mars reviews #130/#147/#148 in that order (seam, viewer, root motion); (4) every new clip batch passes the deploy-tree check in **both** lists or it 404s on the phone (the Wave 5 regression, twice).
- **Exact VM step:** fresh `phone_play` census on `main` at head first (`node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html`, save `report.json`; baseline Wave 5, stated: 617,185 tris / 77 skinned, stick control 8.66 s, 4 attacks hurt, 0 page errors — no `report.json` exists in the repo, so do not quote a new baseline until the census exists). Then merge in order: #148 → #130 → #147 → #352's engine half, each with its proof chain.

### G18 — Other games, carried forward (status updates only — full inventory is in the prior plans)

| Game | Status after this lane | What is still not put together like its source |
|---|---|---|
| **VPW2** | **#128 MERGED to `main`** (2026-11-21). Movesets landed; 0 clips playable | NPY → Bannon clip conversion for the 1,101 used clips; VPW2 skeleton → Bannon rig retarget; use the already-verified receiver clips (5,291 moves). Then the 5,190 unused clips |
| **WWE 2K19** | 973 clips in Bannon format (engine samples them); 279 YANM clips; move study 175 moves: FULL 3 / PARTIAL 138 / GAP 34 | #148 (root motion, open) + #147 (viewer, open); PAC unpacker `tools/wwe/pac_unpack.py` missing from every mhvnsnt repo; 285 MB packs (34 motion + 445 entrance PACs) secured, not staged; entrance-motion system does not exist yet |
| **Tekken (T3/T7/DW/MADE)** | 383 clips, PARTIAL for all 383, single-fighter only | Receiver positioning + reaction absent; root horizontal travel NOT in the data (converter v1 drops root x/z — lives in the western-heart source pack); no clip mapped to a named Bannon library move; 4 name collisions get "(Tekken)" |
| **King of Colosseum II** | 0 decoded; 16,660 MVS files, 271 slots, no move table | Longest pole. Crack the MVS bitstream (ELF MotionBase loader, xref 0x1189B8, or known-plaintext — no candidate plaintext identified), then file 01999 (2,285-byte records) to map slots → MVS → names. Do not schedule clips before that |
| **Wrestling Empire** | Engine logic decompiled only; PR #140 open, stacked on #120 | No WE clip bank found. Wire WE resolver rules first; Unity Animator → Bannon clip JSON is a new pipeline, not built |
| **MDickie / Fire Pro** | Specs + CPU logic only (PRs #103/#106/#107); no decoded clip count found | Inventory first, then pick a decode path |
| **WMXIX** | Reference-only in Bannon; source in western-heart (1,905 clips there, not re-verified here) | Retarget build YANM → ycg FK → Bannon Mixamo rig → Bannon clip JSON does not exist yet |
| **Arcade 30 games** | 12 games with no Bannon pipeline (SF EX2 Plus, TNA iMPACT!, Urban Reign, Soulcalibur II, DOA4, VF5, TTT2, Toukon, SmackDown! 2, Fire Pro GBA, Giant Gram 2000, Tekken 6) | Inventory lane per game first (data? format? decoder?) before any decode is scheduled |
| **"Abandoned game"** | Still NOT identified (candidates only: The Wrestling Code — trademark abandoned, dev says still in development; Ultra Pro Wrestling — no release/demo) | Owner must name it. Empty named slot until then — do not invent a game for it |

## 4. Ordered fix plan (fighters / rigs / animations only)

| Step | What | Depends on | Proof gate |
|---|---|---|---|
| 0 | Fresh `phone_play` census on `main` at head; re-check live PR state; merge `web-upgrade` → `main`; owner: repo public or self-hosted runner | VM checkout + Playwright | `report.json` saved; `runtime-version.json` (Pages, once unfrozen) matches the merge commit |
| 1 | Vendor `skeleton_ref_26.json` (G14) | Fetch from AnimIT @ `0fb2c28` | `fk_verify.py` runs from a clean checkout on 4662 + 50005 |
| 2 | Decode run: locomotion first, then strikes (G2, G3) | VM disk check | Decode proof + FK proof per clip |
| 3 | Wire idle → walk → run into `K26_AUTO`; retire chop frame 0 as stance (G2) | Step 2 | `rig2k_probe` → `k26_play_truth` → live match → `phone_play`, one move per PR |
| 4 | Merge #148 (2K19 root motion) + build the 2K26 root-motion channel (G13) | #148 Mars review | Fighter ends where the clip says; separation matches FK at fall-onset frame |
| 5 | Merge #130 (seam) after Mars review (G6); wire impact-frame timing (G5) | #117 merged (done) | Chop as a wired move through `ExecuteWiredMove`; damage lands on the clip's impact frame |
| 6 | Merge #147 (viewer) after Mars review; it becomes the gate for every later move | #142 merged (done) | Bannon side plays full-length side by side with the source clip |
| 7 | Skinning wave: verify 8-vs-16 first (G8), then re-convert every 2K GLB except Cody/Punk/AJ/Flair | Fixed converter (PR #264 merged); source `.mcd` on VM | `skinqa` + `rig2k_probe` per GLB, one PR per batch |
| 8 | Twist-distribution driver (G9) | Rig docs (offsets known) | Twisted-wrist clip with no candy-wrap, before/after probe shot |
| 9 | Pose ledger for non-2K bodies (G10) | Step 5 | Clip-end test on a Mixamo body: foot 0.06–0.17 m, hips 0.91–0.96 m |
| 10 | Paired moves via `J_Opponent` (G4) | Steps 5–6 | One grapple (Powerbomb 3 first) paired + live match + viewer |
| 11 | Dive clip (Frog Splash) then submission clip (`poseHold`/`poseSub`) (G7) | Step 2 decode | Live match where the dive/submission actually lands |
| 12 | J_ → Mixamo retarget map, FK-proven on the chop (G11) | Step 1 | Chop on Mixamo matches chop on J_ joint-for-joint |
| 13 | Pin real 2K26 moves into `roster_movesets` (G12); un-gate models per batch | #384 moveset layouts (merged); audit waves 1+2 (merged) | Live match per batch: fighter does their own move on their own model |
| 14 | Fingers/face/props channel audit (G15) | VM checkout read of the `BANNON_K26` brick | One-paragraph note in `docs/2K26-CLIPS-ANIMIT.md` per track class |
| 15 | Active ragdoll on top, Rapier 0.14.0 pinned (G16) | Steps 10–11 | One slam with visible blend to ragdoll on impact, back via get-up clip |
| 16 | VPW2 NPY conversion → retarget → live match; then Tekken receiver pairing + root x/z restore | #128 merged (done) | VPW2 first batch plays in a live match; no Tekken move is FULL until it has a receiver |
| 17 | KoC2 last (G18) | MVS crack | Decode proof only — do not schedule before the crack lands |

## 5. What was fixed here vs what is VM-only

**Fixed in this lane (record corrections, §1):** #352 / #128 / #117 / #142 / #264 / #384 / #385 / #390 merged (not open); #130 / #147 no longer stacked on merged bases; Euler fix done (158 skeletons, not owed); open-PR count 23, not 27/21; `web-upgrade` head `2ce41ce0`, not `3e65f2a`; the new #388 roster gap (587 fighters, shared archetype body, moves not pinned) identified and documented here for the first time in the fighter audit. No repo code was changed in this lane — no local clone, no write approval, no PR opened. That is the correct scope: the fixes in §3–§4 are all VM steps by design (they need the checkout, the `.mcd`/`.clips` banks, Playwright, and the hosted build).

**VM-only (cannot be done from this workspace):** the decode run, the re-conversion wave, `phone_play` census, `fix_2k_euler --sweep` / `fix_skin_complete --sweep`, any GLB push, any merge, any in-browser proof, the 8-vs-16 influence count, and the `BANNON_K26` brick track-loop read (G15).

## 6. What is unknown / unverified — do not present as fact

- Whether `BANNON_K26` drives fingers / face / props on 64/73-track clips (G15 — brick unreadable in this lane).
- Whether the fixed converter writes 8 or 16 influences (G8 — the repo contradicts itself: HCW says 16, `yobj2glb` code writes max 8; count the sets on a re-converted GLB before running the wave).
- Whether the Wave 5 census (617,185 tris / 77 skinned) reconciles (stated split sums to 754k; no Wave 5 `report.json` exists in the repo).
- Which fighters were in the Wave 5 match; whether the 2K26 root-motion channel exists anywhere in engine code (no PR found; #148 is 2K19 only).
- The engine half of PR #352 (stated as "follows in a second PR" — no such PR was found in the open list; it is #130's job now).
- Whether any get-up clips are identified in the 4,829 (G16 return path — inventory owed).
- The status of PRs #359–367 (texturing queue — not re-verified in this lane; do not quote from MEMORY).
- MDickie / Fire Pro decoded clip counts (no count found); WE animation clip bank (none found); per-game clip counts for the 12 arcade games with no pipeline.
- What "the abandoned game" is (owner must name it).

## Sources (all read in this lane unless noted)

- `docs/HANDOFF_CURRENT_WORK.md` on `main` (`eb352e4`, SHA `ba46564eb2…`) — BANNON_K26 section, OWED (a)(b)(c), owner direction verbatim, truncated skin weights (§2), undriven twist (§3), two-writers/pose ledger, all read verbatim via `get_file_contents` in this lane
- `list_pull_requests` open (23) + `pull_request_read` get for #128 / #117 / #142 / #352 / #384 / #385 / #388 / #390 / #386 / #359 / #198 / #264 — states, merge times, bases, PR-body facts (esp. #388: 587 fighters, 894/936 Tier-4 gated, shared archetype body, moves not pinned; #390: Tripo, no real moveset)
- `list_commits`: `main` head `eb352e4` (PR #357, 2026-11-22 16:45 UTC); `muse/web-upgrade` head `2ce41ce0` (PR #390, 2026-11-22 21:52 UTC)
- Repo-scoped `search_code`: `J_Opponent` (only `docs/movement/STUDY_2K.md` + `clip-joint-hashes.json` in Bannon), `K26_AUTO` (only HCW), `poseDive` (procedural, Frog Splash data-only), `poseSub`/`poseHold` (do not exist), `H_Elbow_L_tw01` (docs + hash tables only, no driver), `JOINTS_1` (8-influence handling in `yobj2glb`), `fix_2k_euler` (repair tool + CLAUDE.md/HANDOFF.md), `skeleton_ref_26` (NOT vendored), `rig2k` (PR #347 2K rig adapter + `rig2k_probe.cjs`)
- `docs/2k-skinning/DEFECT_CATALOG.md` D3 + `docs/2k-skinning/DIAGNOSIS.md` (AJ 12/19 meshes unskinned, pre-fix)
- Workspace plans (carried counts, not re-measured): `bannon-animations-plan.md`, `bannon-universal-animations-plan.md`, `bannon-2k26-data-live-wiring.md` — 169 decoded / 97 landed / 4,829 records / 932 moves, clip families, per-game inventory, deploy-tree rule, CI-down/Pages-frozen
- `bannon-what-else-to-do.md` + `bannon-gap-2k26.md` (2026-11-22 gap audit — the 21-open-PR baseline this lane updated to 23)
