# CHECKPOINT — reconciled union (PR #424)

<!-- RECONCILED UNION — PR #424 (mhvnsnt/Bannon), built 2026-11-23
Sources: CHECKPOINT.md @ main (blob fbbe5d66, 3,692 chars, 37 lines) — the
'land-all' batch record; CHECKPOINT.md @ muse/web-upgrade (blob 0ad8a874,
9,475 chars, 64 lines) — the 'Bannon' standing save-point.
The two files are DIFFERENT documents, not two edits of one file: they share
no non-empty line. Both are kept below in full, verbatim, under provenance
markers. Genuine contradictions are listed in CONFLICT-TO-RESOLVE at the end
— neither wording was silently picked. -->

---

<!-- ============ PART 1 — FROM muse/web-upgrade (CHECKPOINT — Bannon, standing save-point) ============ -->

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

---

<!-- ============ PART 2 — FROM main (CHECKPOINT — land-all, batch record) ============ -->

# CHECKPOINT — land-all

Branch: muse/land-all-bannon-docs-bricks -> muse/web-upgrade. Add-only. No force.
Updated: 2026-11-22 — pack is now 160 files, 5.6 MB: 129 docs + 18 bricks +
8 registries + APPEND_FIX.patch + APPEND_FIX_TEST.py + this checkpoint + INDEX.md.

Append marker bug: fix is WRITTEN and TESTED (APPEND_FIX.patch + APPEND_FIX_TEST.py,
all checks PASS, exit 0) but NOT yet applied — it must be applied in the repo checkout.
Do NOT run append_bricks.py unpatched: its filename-derived marker matches nothing in
the live engine and would double-append the 5 bricks already live on main @ eb352e4.
VM lane: check the real @@ line numbers first (grep -n BRICKS / def marker / WHOLE_DIRS),
apply the patch, copy the 16 pack bricks into tools/bricks-2k26/ (only the
tools/diving-finishers/ BANNON_DIVING_FINISHERS.html copy — never both variants),
then run the three append scripts in order. Modes x4 + creation x1 are already listed
in append_bricks_modes.py / append_bricks_creation.py — run them, do not re-add them
to append_bricks.py. Both deploy lists must be updated (WHOLE_DIRS hunk is in the patch;
bundle_apk_assets.cjs needs the same dirs added by hand).

Live verification: fresh phone_play census + live build check required before claiming
merged/playable. Correction to older checkpoint text: "appended/live 0%" is STALE —
the A0 append (5 bricks + Create-Show + Create-Arena + Shows + Island + Sdb) IS live
on main @ eb352e4. What is still 0: modes x4, creation x1, TIER0, all 16 pack bricks,
and all 28 systems at score 2 (structure 12/28 ≈ 43%).

First batch after the append: Tier 0 + Sdb + Universe + MatchCreator + Island-enable —
see docs/bannon-show-mode-systems-100.md §2 for the per-item brick, node --check status,
and exit test. Clips: 135 decoded mod-pack clips verified (135 passed, 0 failed) at
~/workspace/bannon-modded-move-packs/decoded/raw/ — NOT in this pack (213 MB); land via
branch muse/all-animations-mod-moves -> muse/web-upgrade.

## Batch 1 execution — 2026-11-22 (this push)
- Branch: muse/big-batch-1-2k26-land-2026-11-22, from main @ eb352e4bf6ed2a54fb6beaeb56d4e56e12c571b1. PR to main, merge, no force, no direct push to main.
- Pack grown from 160 files / 5.6 MB to 422 files / ~8.5 MB: +4 docs (percent-to-100 audit, career/GM/Universe, universe/GM rosters/shows, arenas lighting), +4 JS mode bricks in tools/modes/ (career, GM season, GodWithin Island, Universe sim — all node --check PASS), +6 show-mode bricks in tools/show-mode/ (GM/Rosters/Universe HTML + shows wiring JSON), +84 created-arenas files in tools/created-arenas/ (16 arena JSONs, 11 .showprofile shows, 53 propsets, 2 picker/lighting HTMLs, 2 map JSONs), +164 branding text files in assets/branding/ (INDEX.md + 163 per-image JSON manifests).
- Verified before push: every .json parses, every file UTF-8, 4 JS bricks node --check PASS, 25 HTML <script> blocks node --check PASS, 0 symlinks.
- NOT in this push (connector cannot carry them — push_files is UTF-8 text only, 16 MiB cap): 189 branding PNGs (322 MB), 76 Universe/GM show images (3.6 MB PNG), 135 decoded mod clips (213 MB JSON), 15 six-sided/TNA ring GLBs (14 MB), weapon/prop GLBs. Those need git LFS / Releases / VM push.
- Already on main, NOT re-pushed: Tier 0 (teams 40, match-creator 156 configs, universe-data 29 shows, mygm-stars 479), Sdb ENG.strings.json (8,548,195 B) — all blob SHAs re-verified live against main before this push.
- Story-mode matches list: no standalone bannon-story-mode-all-matches.md exists in workspace; the 136-match count (Bk1 14, Bk2 15, Bk3 31, Bk4 34, Bk5 21, Bk6 21, Bk7 0) is in docs/bannon-2k26-percent-to-100.md §6 and the story-mode design docs in this pack.

---

## CONFLICT-TO-RESOLVE — do not resolve silently; owner/coordinator call needed

1. **Appended/live percentage.** Web Part 1 says (re-scored baseline, ~13:45 ET):
   "appended/live 0%". Main Part 2 says that line is STALE: "the A0 append
   (5 bricks + Create-Show + Create-Arena + Shows + Island + Sdb) IS live on
   main @ eb352e4. What is still 0: modes x4, creation x1, TIER0, all 16 pack
   bricks, and all 28 systems at score 2". Both wordings kept above.
2. **Sdb decode state.** Web Part 1 Blockers says "Sdb encrypted (0 decoded)".
   Main Part 2 says Sdb `ENG.strings.json` (8,548,195 B) is already on main, and
   the web-side handoff consolidation (docs/HANDOFF_CURRENT_WORK.md,
   web-upgrade tail) says "Sdb 0 decoded — encrypted" is FALSE — Sdb was
   decoded 2026-11-21, PR #227, 714,104 strings. Both wordings kept above.
3. **Structure score.** Both checkpoint parts say structure 12/28 ≈ 43%. The
   web-side handoff consolidation says structure is 17/28 ≈ 61% (not 12/28).
   Which count is current is unresolved.
4. **"Main = muse/web-upgrade at the same head."** Web Part 1 states main tip
   `eb352e4` and "Main = `muse/web-upgrade` at the same head." That was true at
   last re-check (2026-11-22) but is STALE at reconcile time: PR #424 head is
   `09eb8c99`, main is `158a088f`. Do not rely on the same-head claim.
5. **Which file is canonical.** Web Part 1 is the standing save-point
   ("Read this first"); main Part 2 is a one-batch landing record that happens
   to share the filename. Decide whether CHECKPOINT.md stays one file (merge
   the batch record into the save-point and delete the duplication) or the
   batch record moves to a dated file. Also note the web-side handoff says a
   `docs/CHECKPOINT.md` was created in the consolidation PR — its state on
   main was NOT fetched here and needs a fetch before any delete/rename.
6. **Stale pointer in web Part 1:** "Read `HANDOFF.md` first" — the repo file
   is `docs/HANDOFF_CURRENT_WORK.md`; confirm whether a root `HANDOFF.md`
   exists or the pointer should be updated.

---

## Direction addendum — 2026-11-23 (Bannon chat)

Full text lives in `direction-2026-11-23.md` in this same directory and is appended to `docs/HANDOFF_CURRENT_WORK.md` with this merge. In short, from the owner on 2026-11-23:

- Playtest: the live game loads ~5 minutes before first movement and runs under 2 FPS, often under 1, hitting 0 on the phone — unacceptable. Characters move like ragdoll puppets, no weight, no stepping like 2K26. The fight is broken: a grapple (spine buster) starts and lifts but cannot be delivered, strikes do not work, fight buttons do not tap. The owner's "forklift stick" carry mechanic WORKS and must be kept; delivery must work with it.
- Architecture rule (the rule for everything): 2K26 stuff working FIRST, the industry-standard way 2K26 does it — the real 2K26 animation for every move — then the owner's own mechanics/physics build ON TOP of it, hand in hand. Never replace the base animation with a stand-in, never skip the base layer.
- Referee: referee_f_10 big web file (4,883,812 B) is the correct model — keep her file, just make it all work. The size is pictures (hair 2,824,891 B, body 1,258,062 B), not a bigger body. Texture defects (mismatched legs, grey chest patch, noisy stripes) are being fixed and re-shown.
- Standing rules (already in the handoff above): everything merges cleanly into main always; done means he can open the live link and SEE it; never ask him to decide what he cannot see — show him; do not redo work from scratch; all Bannon decisions happen in the Bannon chat.
- Still open: North Star findings (lane running — fold into the direction record when they arrive); GitHub billing / spending-limit decision for the Integrity check (owner has not answered); TerraBox code (backup route only).

## 2026-11-23 — Batch 1 land-all checkpoint (ported from main #402)

- Pack: Batch 1 (muse/big-batch-1-2k26-land-2026-11-22) — 422 files / ~8.5 MB: docs, bricks, registries, arenas/shows, modes. Grown from 160 files / 5.6 MB (+4 docs, +4 JS mode bricks in tools/modes/, +6 show-mode bricks in tools/show-mode/, +84 created-arenas files, +164 branding text files in assets/branding/). Verified before push: every .json parses, every file UTF-8, 4 JS bricks node --check PASS, 25 HTML <script> blocks node --check PASS, 0 symlinks.
- **APPEND-MARKER BUG — fix WRITTEN and TESTED (APPEND_FIX.patch + APPEND_FIX_TEST.py, all checks PASS, exit 0) but NOT yet applied — it must be applied in the repo checkout. Do NOT run append_bricks.py unpatched: its filename-derived marker matches nothing in the live engine and would double-append the 5 bricks already live on main @ eb352e4.** VM lane: check the real @@ line numbers first (grep -n BRICKS / def marker / WHOLE_DIRS), apply the patch, copy the 16 pack bricks into tools/bricks-2k26/ (only the tools/diving-finishers/ BANNON_DIVING_FINISHERS.html copy — never both variants), then run the three append scripts in order. Modes x4 + creation x1 are already listed in append_bricks_modes.py / append_bricks_creation.py — run them, do not re-add them to append_bricks.py. Both deploy lists must be updated (WHOLE_DIRS hunk is in the patch; bundle_apk_assets.cjs needs the same dirs added by hand).
- Correction to older checkpoint text: "appended/live 0%" is STALE — the A0 append (5 bricks + Create-Show + Create-Arena + Shows + Island + Sdb) IS live on main @ eb352e4. What is still 0: modes x4, creation x1, TIER0, all 16 pack bricks, and all 28 systems at score 2 (structure 12/28 ≈ 43%).
- First batch after the append: Tier 0 + Sdb + Universe + MatchCreator + Island-enable — see docs/bannon-show-mode-systems-100.md §2 for the per-item brick, node --check status, and exit test. Live verification: fresh phone_play census + live build check required before claiming merged/playable.
- NOT in this pack (connector cannot carry them — push_files is UTF-8 text only, 16 MiB cap): 189 branding PNGs (322 MB), 76 Universe/GM show images (3.6 MB PNG), 135 decoded mod clips (213 MB JSON), 15 six-sided/TNA ring GLBs (14 MB), weapon/prop GLBs. Those need git LFS / Releases / VM push.
- Story-mode matches: no standalone bannon-story-mode-all-matches.md exists; the 136-match count (Bk1 14, Bk2 15, Bk3 31, Bk4 34, Bk5 21, Bk6 21, Bk7 0) is in docs/bannon-2k26-percent-to-100.md §6 and the story-mode design docs in this pack.
