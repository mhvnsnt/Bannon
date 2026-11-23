# BANNON — LAND + MERGE + WIRE + SHOW (all) — record

Date: 2026-11-23 early (UTC), owner order 2026-11-22 evening.
Coordinator: land-merge-wire-show-all.

## Merged into muse/web-upgrade (verified by merge tool, merged:true)
- PR #409 — mod clips, 135 AnimIT K26 JSONs, 234-row manifest, both deploy lists. Merge sha 81593c0f14bd9b86a99fe057887f95b3d240f705.
- PR #419 — CAS reconciled (created + merged by this coordinator). Branch muse/cas-swap-reconciled, push commit a8befb516a3016beedd4cfa57744d104bdf41cc9, 21 text files. Merge sha 50d4aeb42f3dba620bbf2cb4452438703be069f8. Rules picked: rigged hair REFUSES cross-model; clothing SHARED-SLOT STRICT; beard carrier is M_Combinations + painted head_color.dds (old "no beard mesh" claim retired). Tests re-run by coordinator: swap 29/29 pass.
- PR #417 — unified append script append_all.py (Tier 0 first, exact markers, append-once proven in simulation). Merge sha 8ef9656dcc8831bb1d97f011fd1e6f91063a2c0d.
- PR #407 — 16-influence JOINTS_0..3 converter. Merge sha 5c68dad1f20916eaba950e7d14f0cbe76b59995b.
- PR #406 — 2K26 arena parts. Merge tool reported merged:true with sha 2cd0353ed4fc73f1662a11623aa33a031bfb8eab — NOTE: that sha is also the web-upgrade head at CAS branch creation, so treat the #406 merge commit as UNVERIFIED; verify via PR state before quoting a merge commit for #406. Web-upgrade head after all merges: 5c68dad1 (#407 merge).
- Already merged before this run: PR #408 brawl arenas (48 arenas), PR #411 choosable bricks (1,877 options), PR #412 CAW infinite.

## Web-upgrade -> main sync — OPEN, NOT merged
- PR #424, muse/web-upgrade -> main. Created by this coordinator (first create returned a 502 but the PR was in fact created; second attempt confirmed "a pull request already exists").
- Merge attempts: twice failed with GitHub 500 on PUT /pulls/424/merge. Main head still 158a088f0c (merge #413). No merge happened.
- Branch-update attempt (update_pull_request_branch on #424) was NOT performed: the approval card timed out (approval_expired). Do NOT retry that step unless the user asks again.
- Next step for the sync: retry the #424 merge (transient 500 possible), or check for a real merge conflict (main vs web-upgrade diverged on docs/HANDOFF_CURRENT_WORK.md: main 101,414 chars vs web-upgrade 91,203 chars at branch base) via a git-authed checkout; resolve on a git-authed machine if it is a conflict.

## Wired / playable in the LIVE build now — HONEST ANSWER: almost nothing new
- Live build fetched 2026-11-23 01:17 UTC: HTTP 200, 5,614,597 B, Last-Modified Sun 22 Nov 2026 16:49:46 GMT, ETag 6b031d2a-55ac05, sha256 starting cb20104b. Title tag says v151 (combat-freeze fix) though file is named v150.
- Marker grep: BANNON_BRAWL_ARENAS 0, BANNON_CHOOSABLE 0, BANNON_2K26_TIER0 0, BANNON_CAS_SWAP 0, BANNON_HAIR 0, CAW_INFINITE 0. None of PRs #408/#411/#412 has any trace. Build is stale.
- What IS live: real 2K26 ring kit as default ring; chop "Reach - Chop" (decoded clip hash 17926A6CD2694320, id 4662 appears nowhere as a string); BANNON_CLIPS2K26 v1.0.0 lookup brick (PR #231, 97 clips, lazy loading only); BANNON_STORY as logic only (82 hits, not rendered cutscenes).
- Live in a real match: still only ring kit + chop clip 4662.
- Append run: NOT run on the real engine. Unified script tools/bricks-2k26/append_all.py is merged (#417) and proven in headless simulation only: dry run 14 would append, 1 would replace (Clips v1.0.0 -> v1.1.0), 8 already present; run 1 appended 14, replaced 1, skipped 8, engine 5,614,597 -> 6,139,515 B; runs 2-3 no changes, identical sha. Real run + redeploy + phone census need a git checkout / VM lane: no git checkout in sandbox, no SSH to the VM, 8 MB engine too large for the connector. Exact VM steps are in bannon-append-wire-all.md.
- Phone census: NOT obtained. Show lane found zero paired devices; no census invented.

## Show proof (workspace only, NOT live)
Folder: ~/workspace/bannon-landed-show/ , index INDEX.md, full record bannon-landed-show-record.md.
- Story B1-01 Coup De Grace: story/b1-01-cdg-proof-reel.mp4 (87 frames, 5.8 s, real decoded clip), story/b1-01-cdg_f190_apex.png, story/b1-01-cdg_f224_impact.png. Untextured-standin (white models); jagged white mesh spike on lying receiver, cause undiagnosed.
- Story B1-04 powerbomb partial: story/b1-04-powerbomb_f039_hold.png, story/b1-04-powerbomb_f054_slam.png. Video story/b1-04-powerbomb_PARTIAL_23frames_1.5s.mp4 is MISNAMED: ffprobe reads exactly 1 frame, 0.067 s — do not quote 1.5 s.
- Modded moves: moves/kamigoye-f180-setup.png, moves/kamigoye-f240-press.png, moves/cdg2-f213-impact.png, moves/coup-de-grace-2-f207.png (figures ~4 m apart, motion proof only), moves/rainmaker-f169.png, moves/rainmaker-f304.png (receiver in bind pose, attacker-motion proof only). Paired placement is not proven anywhere.
- CAS swaps (NEW, bind-pose mesh-overlay, not a skinned rebind, not a CAS UI, not in-game): cas/cas-enzo-finn-hair.png + cas/cas-enzo-baseline.png; cas/cas-finn-elias-tops.png + cas/cas-finn-baseline.png.
- Beard (NEW): cas/cas-enzo-head.png (full beard) + cas/cas-enzo-head-clean.png (M_Combinations hidden, beard gone, scalp hair untouched) — real clean-vs-full comparison. Plus 4 diagnostic stills proving facial hair lives on M_Combinations.
- Brawl arenas (NEW, headless brick stand-in stage only): brawl/brawl-backstage.png, brawl/brawl-warehouse.png, brawl/brawl-oval-office.png. Weapons/prop names are text only; "Resolute Desk" is an orange cube.
- Could NOT be rendered: beard stages stubble/short/medium/long (no separate beard mesh, beard is all-or-nothing on M_Combinations, zero embedded textures to tint); brawl picker UI (no picker UI exists, no mock rendered — would be fabrication); live gameplay of any of this (nothing in live build).

## Still blocked, in plain words
1. Sync PR #424 merge: GitHub 500 twice; branch-update approval timed out and must not be retried unless the user asks. Possibly a real conflict (HANDOFF_CURRENT_WORK.md divergence) — needs a git-authed checkout to tell.
2. Append run + redeploy + phone census: needs a git checkout / VM lane with SSH to 132.145.194.139. Nothing here can do it from the sandbox.
3. Retarget: toBannonClip still returns retarget-pending; no clip plays in a match until FK + rotation-frame retarget lands (PR #130 seam).
4. Paired placement: adef slot transforms missing; CDG2 stomp does not land on Cass in renders.
5. Beard per-stage variants, picker UI for new systems, moveset-creator / hidden-assets / N-sided-ring bricks not in repo — still owed.
6. Binaries (2,151 files, 9.6 GB) cannot go through the connector (text-only) — need git-authed machine/VM/LFS/Release.
