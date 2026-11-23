# CHECKPOINT — Bannon

**Last updated: 2026-11-22 (America/New_York).**
**Repo:** `mhvnsnt/Bannon` (PRIVATE), default branch `main`, main tip `eb352e4` (PR #357, merged 2026-11-22 16:45 UTC) at last re-check. Main = `muse/web-upgrade` at the same head.

**Purpose of this file:** the save point. Read this first alongside `HANDOFF.md`, then resume from the stated next step — never restart, never re-derive finished work. Update this file in the same PR whenever the state changes (add, don't delete).

## Current checkpoint — 2026-11-22: six/eight-sided rings wired (web) + Face Club textured

- **What:** rings wiring PR — creator picker (Size/Shape/GLB-variant rows in `ArenaCustomizer.tsx`), web loader brick `tools/ring/BANNON_RING_NSIDED.html` (5 variants, true-scale hex + N-sided rope chains + N-gon rope catch), UE N-gon `BuildRing` branch + steel steps on the caged-octagon branch, rings dir added to **both** deploy lists, `18ft-hex`/`octagon-rope` size rows, octagon mat 91.4 → 106.7 cm, `octagon.json` props → `eightsided_cage.glb`, draft arena specs `lucha_six_sided.json` / `octagon_roped.json`. Branch `muse/rings-wiring-2k` → PR vs `muse/web-upgrade`.
- **Hex scale — OWNER DECISION 2026-11-22: ×1.0 true scale, shrink the gameplay rect to the hex bbox (5.486 × 4.752 m), do NOT inflate to 31.5 ft.** Implemented in the brick: on attach it sets `__ringRX/__ringRZ` to the polygon bbox (2.743 × 2.376 m). The ×1.75 playable variant (`six_bannon_play`) was drafted, then removed from the brick/creator/data tables before the PR was opened, per this decision.
- **Fixed in the GLBs this lane (verified numerically):** steel steps tall-end toward ring (nearest tread 0.90 m); planar `TEXCOORD_0` UVs on all meshes; turnbuckle fix — 3 pads + 3 covers per post at the rope heights (pad 0.427×0.09×0.427, cover 0.249×0.231×0.253 = 2K26 cover size), ropes pass through pads+covers at every post. 2K26 kit itself verified non-floating: bracket spans post inner edge, rope ends inside covers.
- **Face Club textured (verified by eye):** `glb/faceclub_arena.textured.glb` + `glb/faceclub_ring.textured.glb` (7,719 / 1,224 tris, unchanged) — @22BE Def Jam SOUTH mat logo on the mat top (216 arena tris + 6 ring top-cap tris), @23F7 floor tile under the ring; renders `renders/faceclub_*_textured_*.png`. Still to promote: `cp` the `.textured.glb` files over `glb/faceclub_arena.glb` / `glb/faceclub_ring.glb` once the parallel rebuild lane settles (it is rewriting `glb/` right now).
- **NOT in this PR (VM git push needed — binaries can't go through text push):** the 7 ring GLBs to `assets/reference/modhunt/glb/rings/`; the `BANNON_RING_NSIDED.html` append to `BANNON_v150.html` + `BANNON_v150.src.html` (after the 2K brick); `phone_play` census + headless-browser harness run. TNA PHM decode, `.cak` extraction, Sketchfab downloads, 2K19 texture re-attach: see `~/workspace/bannon-wired-rings.md` (lane record) — all prepared-for-VM / blocked with exact next steps.
- **Open owner decisions (unchanged):** LUCHA rebrand + roped-octagon brand (RISING vs IRONDOJO); cage fence 2.40 m vs spec 1.753 m; octagon mat 106.7 vs `octagon.json` 91.4 cm (patch moves the catalog row; the JSON still says 91.4); one vs two staircases on N-sided rings; ChucketCharls64 $5/mo (do not buy unasked).

## Current checkpoint — 2026-11-22: WWE 2K26 to 100% handoff landed

- **What:** `docs/HANDOFF_2K26_100_PERCENT.md` — the single consolidated handoff for the 100% WWE 2K26 pull-in (100% content, 100% structure, 100% files and code, starting Create-A-Show / Universe / Island, then everything else). Branch `muse/2k26-100-percent-handoff` → PR vs `muse/web-upgrade`.
- **Gap list item 5 — rebrands APPROVED 2026-11-22 (PR #392):** JCW Lunacy → NETFED, GM Construct → PROVING GROUND, Nuketown → SANDLOT. Free-only — Nuketown's paid source ($10/mo Patreon, Prince) NOT pulled; Bannon-original equivalent only. Branch `muse/gap5-rebrands` → PR vs `muse/web-upgrade`. Mapping in `docs/ARENA_MAP_WWE.md`, targets in `src/data/arena_reskin.ts` (`BANNON_ARENA_TARGETS`: `netfed` / `proving` / `sandlot`).
- **Re-scored baseline (2026-11-22 ~13:45 ET):** content ~10%, structure 12/28 ≈ 43%, files mapped 38.5% / extracted ≤1.8% / decoded ≤0.2%, code 0/28 systems at score 2, appended/live 0%. Live footholds: ring kit (PR #351) + chop clip 4662 (PR #353). 7 show/mode PRs merged (#169/#170/#174/#178/#186/#188/#196) but bricks only under `tools/` — **not** appended to `BANNON_v150.html`. The append (Batch A3) is the headline gap.
- **Retired lines — do not repeat:** "zero 2K26 data live" (ring kit + chop are live); "0% merged" (7 show/mode PRs merged 2026-11-21); "#309/#310/#311 dirty/conflicted" (all three merged True 2026-11-22); "abandoned arcade" (Bannon Arcade is live, merged 2026-11-19).
- **Next step (do this first): Batch A1 — Tier 0 bf02 decodes, on the VM.** 8 files (~1.1 MB, already extracted) via `tools/2k26-pull-tiers/jsfb-walk.js`, land as compact JSONs, branch `muse/tier0-bf02-decodes` → PR vs `muse/web-upgrade`. Cannot run in this workspace — inputs and walker lib are on the Oracle VM. After A1: A2 (merge #369 → #352 → #356), then A3 (the append — first batch that moves live % off 0%), then A4 (show-creator merge + 7 weekly shows).
- **Standing rules:** branch → PR → merge always, never push to main directly, no force pushes, add-only zero-conflict PRs. Any asset loaded BY NAME at runtime must be added to **BOTH** `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` **and** `scripts/bundle_apk_assets.cjs`, or it 404s on phone.
- **Blockers:** VM-only work (A1, A3 `phone_play`, A8 CAK extraction); CI down / Pages frozen at run #213; GitHub write from this VM needs the PAT (browser task waiting on owner's login); Sdb encrypted (0 decoded); Steam login for prowrestlingmods.io (future pulls only — all 9 packs have landed).

## How to pick up

1. Read `HANDOFF.md` first, then `docs/HANDOFF_2K26_100_PERCENT.md` (§4 batches, §7 blockers, §8 open owner decisions).
2. Check what other agents are already doing before starting anything (never start a duplicate session).
3. Resume from the stated next step above — never restart.
4. Land work branch → PR → merge, add-only. Update this CHECKPOINT.md in the same PR when the state changes.

## 2026-11-22 — hidden-props registry wired (PR: muse/hidden-props-registry-wired)
- Owner: the 819-prop registry goes into the game; all hidden props get used, none stays hidden. Owner already approved the rings work — no re-review.
- Registry `tools/hidden-assets/BANNON_HIDDEN_PROPS_REGISTRY.json` (819 props) + wired map `BANNON_HIDDEN_PROPS_WIRED.json` (arena 114 / weapon 111 / cage 32 / backstage 116 / crowd 19 / library-only 427; GLB: 12 converted in workspace, 797 need conversion, 10 collider-only) + picker brick `BANNON_HIDDEN_PROPS_PICKER.html` (reads registry, Props[128] placement, skips missing GLBs, never 404s) + default PropsSet `BANNON_PROPS_SET.json` (128 points, 20 pre-placed, steps at measured +304.4, 0, ±304.4 cm).
- How 2K does it: Props/<id>_<name>/ (.mcd + .mtls + PropConfig.jsfb + .dds + .hkt) -> pick list -> 128 placement points (PropsSets) -> .arenaprofile part_slots/part_hashes. Bannon mirror: arena_parts_2k.ts -> ArenaCustomizer.tsx picker (cap 20 -> 128) -> Props[128] -> GLB dir assets/props/2k26/ in BOTH deploy lists.
- Still VM-only: 797x .mcd -> GLB (no .mcd in workspace; bakedfile01 on Oracle VM), GLB/binary git pushes, deploy-list add for assets/props/2k26/, PR #391 append + phone_play census.
- PR #391 rings: open, zero reviews, mergeable null / unstable at last check; merge attempted under owner instruction (already approved, no re-review) — see docs/HANDOFF_REGISTRY_WIRED_2026-11-22.md for outcome. Close #389 (near-duplicate, older base) once #391 lands.

## 2026-11-22 — All-animations wiring, mod-move decode batch landed (135 clips)
- Branch `muse/all-animations-mod-moves` -> `muse/web-upgrade`. PR (open): mod-move
  decode batch — 135 decoded AnimIT K26 clip JSONs + merged `clips-manifest.json`
  (234 rows / 232 files, 207.5 MiB) under `assets/moves/2k26/clips-animit/`,
  alongside the 97 stock clips (PR #231). Registry
  `tools/2k26-clips-animit/MOD_MOVES_REGISTRY.json` (35 moves / 137 clips,
  Dexter + Golden Modders). Decoded + verified in workspace
  (`verification-report.json` 135/135 PASS, FK-checked); all four named moves
  are MODS, not stock 2K26 files.
- Coup De Grace 2 (motion 54889, source clip [45139a000]) = decoded file
  `3F4D42E950B75DE4.json` (346f / 73 tracks / 5.767s). It is resolvable NOW via
  the clips brick (`clipsForMotion(54889)` / `clipByHash(3F4D42E950B75DE4)`)
  once the manifest ships; it is NOT playable yet — `toBannonClip()` still
  returns `retarget-pending`, and the move-execution seam (PR #130, open,
  stacked on #117) has no code on this branch. `BANNON_DIVING_FINISHERS`
  exists only in workspace spec/demo, not in the repo — do not claim the
  finisher is wired through the seam until that code lands.
- Deploy: `assets/moves/2k26/clips-animit` added to `WHOLE_DIRS` in
  `tools/hosting/build_deploy_tree.py` (web) and gzipped (.jgz) in
  `scripts/bundle_apk_assets.cjs` (APK). Clips-brick header updated 97 -> 234.
- NOT in this PR: splicing `BANNON_CLIPS2K26` into `BANNON_v150.html`
  (8.0 MB — too large for the connector; needs a real checkout / VM lane),
  retarget onto Bannon's rig, any model shown doing these moves.
- Live state unchanged: ring kit (PR #351) + chop 4662 (PR #353) only.
