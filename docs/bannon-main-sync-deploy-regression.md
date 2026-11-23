# Bannon — Main sync, deploy, regression

Date: 2026-11-23 ~01:20–01:45 UTC (audit ~01:32–01:36 UTC; live check ~01:22 UTC; append sim ~01:45 UTC)
Owner order: push + merge cleanly into main, into the deployable testable playable build, in game — prove it works and does NOT break the game or slow it down.
Coordinator record. Three lanes: repo-state audit, live-build check, append + regression simulation. All workspace / read-only; nothing pushed, merged, created, deployed, or appended to the real engine.

## Verdict up front

NOT DONE. No sync to main happened in this run. No append run happened on real bricks. No redeploy happened. Nothing in this run is live in the playable build beyond what was already live.

What this run DID prove:
- The hosted build IS reachable and byte-identical to before (5,614,597 B, SHA-256 cb20104b…).
- The fixed append script is idempotent in simulation: 12 bricks appended, every marker exactly x1, second run appends nothing.
- The sync is NOT a fast-forward. Main and web-upgrade have diverged two-way since b44ef25d (2026-11-22 01:35 UTC). A web-upgrade→main merge would have to reconcile overlapping Batch landings, not just fast-forward.
- Two real regressions were found in workspace code: hair-growth Witcher freeze flag lost in a merge; show-mode harness stale ENTRANCE "v2" expectation.

## 1. Repo state (audit 2026-11-23 ~01:32–01:36 UTC, read-only MCP)

Heads:
- main: 158a088f0c45cc78914ff378804498ea0cf179e0 — Merge PR #413, 2026-11-23 01:20:23 UTC.
- muse/web-upgrade: 81593c0f14bd9b86a99fe057887f95b3d240f705 — Merge PR #409, 2026-11-23 01:20:24 UTC (one second newer, different commit).
- eb352e4 (Merge PR #357, 2026-11-22 16:45:15 UTC) is at index 15 in main's list. 15 commits above it on main.
- Newest commit shared by both sampled histories: b44ef25d5a51faf0985f1a4cc6bc87aaa0f9d720, "Merge PR #224 (2K26 jtable decode) into muse/web-upgrade", 2026-11-22 01:35:00 UTC. eb352e4 itself is NOT on web-upgrade.
- Caveat: MCP read tools expose no compare/merge-base endpoint; comparisons are from list_commits listings (main: 300 sampled back to 2026-11-21 04:42 UTC; web-upgrade: 400 sampled back to 2026-11-21 18:51 UTC) and pull_request_read. pull_request_read returns merge_commit_sha: null and mergeable: null for every PR; merge commits below were identified from commit messages.

Merges to main since eb352e4 — exactly 4:
- #404 — fae70b2f70d1219062bf1d8d58bddb5e0b1152ab — 2026-11-23 00:51:14 UTC — Batch 2 (head 735b1e85)
- #405 — 24480739b634f87bfa6efb3efd4fad524763788f — 2026-11-23 00:59:39 UTC — Batch 3 (head bc952fee)
- #410 — 4954e7fa07090bbceb1990d253f8f823a9179d5b — 2026-11-23 01:15:14 UTC — Batch 4 (head 2f1a9cf1)
- #413 — 158a088f0c45cc78914ff378804498ea0cf179e0 — 2026-11-23 01:20:23 UTC — Batch 5 (head e04649c7)
- The other 11 commits above eb352e4 are direct Batch branch commits, not merges: Batch 5 (e04649c7), Batch 4 2/2 (2f1a9cf1) and 1/2 (06b1a3ad), Batch 3 (bc952fee), Batch 2 (735b1e85), Batch 1 (fc6d6b56, 422 files) plus Batch 1 parts 5/5–1/5 (5c6a1d8a, 6b98d0ed, 09114656, 672bd809, 947ec0d4). Batch 1 landed on main as a direct commit, not via a PR merge.

PR status table (merged_by mhvnsnt where merged):
- #401 closed/merged → web-upgrade, head muse/landing-everything-1 a1e186cf, merge c1fe9df8, 2026-11-23 00:39:51 UTC.
- #403 closed/merged → web-upgrade, head muse/handoff-docs-consolidated 95bbf75c, merge 236f5ff6, 2026-11-23 00:52:49 UTC.
- #404 closed/merged → main, head muse/big-batch-2-2k26-land-2026-11-22 735b1e85, merge fae70b2f, 00:51:15 UTC.
- #405 closed/merged → main, head muse/big-batch-3-2k26-land-2026-11-22 bc952fee, merge 24480739, 00:59:40 UTC.
- #408 closed/merged → web-upgrade, head muse/brawl-arenas-2026-11-22 01b9f9e4, merge 65c1041c, 01:12:43 UTC.
- #409 closed/merged → web-upgrade, head muse/all-animations-mod-moves bcec4533, merge 81593c0f, 01:20:25 UTC. (Task premise said #409 open — it is NOT open; it merged to web-upgrade while this task ran.)
- #410 closed/merged → main, head muse/big-batch-4-2k26-land-2026-11-22 2f1a9cf1, merge 4954e7fa, 01:15:14 UTC.
- #411 closed/merged → web-upgrade, head muse/choosable-2k26-bricks b1403db8, merge 4f601c73, 01:15:15 UTC.
- #412 closed/merged → web-upgrade, head muse/caw-infinite fdb4c472, merge 55f4f1ce, 01:15:58 UTC.
- #413 closed/merged → main, head muse/big-batch-5-2k26-land-2026-11-22 e04649c7, merge 158a088f, 01:20:23 UTC.
- #406 OPEN, not draft → web-upgrade, head muse/arena-parts-2k26-g6 3c35eb8b, mergeable_state unstable.
- #407 OPEN, not draft → web-upgrade, head muse/16-influence-reconvert b0d27246, mergeable_state unstable.
- #388 closed/merged → web-upgrade, head muse/audit-roster-591 f28312e1, merge 2bd33d7d, 01:11:57 UTC.
- #382 OPEN, DRAFT → web-upgrade, head muse/tna-impact-ps2 0949107f, mergeable_state unknown.
- #198 OPEN, not draft → web-upgrade, head muse/joemashups-2k26 5a4c89fe, mergeable_state DIRTY (conflicts with web-upgrade).
- #130 OPEN, not draft → muse/w5-northstars-wiring, head muse/m5-physics-seam 0a3ab68a, unstable.
- #147 OPEN, not draft → muse/k2-2k-move-study, head muse/side-by-side-viewer 770b19f8, unstable.
- #148 OPEN, not draft → muse/k2-2k-move-study, head muse/jhips-root-motion 0fac5cd8, unstable.
- Other open PRs: #399 (base muse/wrestling-arcade, head muse/lane-c-vm-arcade-verify-2026-11-22 c469f4ea, unstable), #359 (base muse/wrestling-arcade, head muse/creator-renders-switcher 78a24f83, unstable). Total open at audit time: 5 (#382, #406, #407, #399, #359) plus older #198, #130, #147, #148. No PR #414 or later existed yet. No open PR has base=main with head=muse/web-upgrade.

What is NOT yet on main (web-upgrade merges):
- 7 most recent: #401 c1fe9df8 (Land everything batch 1, 18 verified bricks), #403 236f5ff6 (handoff docs consolidated), #388 2bd33d7d (roster + movesets, 591 audit people), #408 65c1041c (Brawl Arenas, 48 arenas), #411 4f601c73 (2K26 choosable bricks, 1,877 picker options), #412 55f4f1ce (CAW infinite), #409 81593c0f (mod-pack decoded clips, 135 AnimIT K26 JSONs).
- Plus 72 earlier web-upgrade merges in the sampled window (all 2026-11-22, #386 67fd4dbb back through #264 60a89fbc) — likewise absent from main in sampled history. Full list in the audit lane's report; headline numbers: 79 web-upgrade merge commits absent from main's sampled 300.
- The sync is two-way: main also holds merges web-upgrade lacks — #404, #405, #410, #413 (Batch 2–5) plus #347, #349, #351, #353, #354, #355, #357 (Nov 22 afternoon). Merging web-upgrade into main without first bringing main's Batch content into web-upgrade (or vice versa) risks double-landing the same material. Overlapping landings already exist: main Batch 1 (422 files, fc6d6b56) vs web-upgrade #401 landing-everything-1; main Batch 5 / mod clips vs web-upgrade #409 (141 files).

Conflicts for a web-upgrade→main PR: UNKNOWN from PR data, do not guess. No such PR exists, so GitHub has computed no mergeable state. Established facts: #198 is already dirty against web-upgrade, #406/#407 unstable against web-upgrade. Both branches edited the same files with different content (HANDOFF_CURRENT_WORK.md, overlapping landings above).

### HANDOFF_CURRENT_WORK.md divergence — NOT resolved, gap narrowed
- main: 101,414 chars / 102,263 bytes / 476 lines, blob SHA ba46564eb23f9cee835fdfcd7c8f79b256345d42.
- web-upgrade: 97,684 chars / 98,613 bytes / 369 lines, blob SHA 766e8362a3225a95ea48b4492aab0a30cb495799.
- Old figures (101,414 vs 91,203) are stale: main unchanged at exactly 101,414 chars; web-upgrade grew by 6,481 chars (via #403 and later merges). Gap shrank from 10,211 chars to 3,730 chars (3,650 bytes, 107 lines). Line diff: 253 differing lines. Main's tail is the Claude 2K26-integration section (Toxin/Locomotive/2K ring kit landed on main, barricades + steps from the 2K26 arena profile); web-upgrade's tail is different (Unreal 5.8 long-term / VM RAM note). Genuinely different documents, not one behind the other. Needs manual reconciliation, not a merge that picks one side.

## 2. Live build (fresh check ~01:22 UTC)

Hosted build IS reachable from this sandbox right now. Prior "HTTP 000 / timeout / policy-blocked" reports do not reproduce. Server nginx/1.24.0 at 132.145.194.139.
- BANNON_v150.html: HTTP 200, 5,614,597 B, Last-Modified Sun 22 Nov 2026 16:49:46 GMT, ETag "6b031d2a-55ac05", SHA-256 cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c. Matches earlier 200/size/date exactly.
- Tier 0 JSON: both guessed paths 404 — assets/data/wwe2k26-tier0/tier0.json (404), assets/creation/tier0.json (404). Also 404: assets/creation/wwe2k26-tier0.json, assets/data/wwe2k26-tier0.json, assets/data/wwe2k26-tier0/tier0-manifest.json. Word "tier0" in any case appears 0 times in served HTML. Live creation files the HTML actually references are all 200: assets/creation/wwe2k26-caw-catalog.json (200, 31,404 B, SHA-256 3df83209…), assets/creation/wwe2k26-caw-parts.json (200, 2,286,759 B, SHA-256 9c111752…), wwe2k26-creation-suite-extended.json (200, 7,722 B), wwe2k26-championship-registry.json (200, 20,460 B). Tier 0 content, if it exists, lives under the wwe2k26-* creation files, not a tier0 path.
- Clips manifest + CDG2: assets/moves/2k26/clips-animit/clips-manifest.json HTTP 200, 35,662 B, Last-Modified 22 Nov 2026 16:49:11 GMT, SHA-256 5cf910dc…; declares 97 clips / 71,066,320 B, WWE 2K26 v1.06, AnimIT decoder. 3F4D42E950B75DE4.json: HTTP 404, hash appears 0 times in the manifest — not one of the 97 landed clips. Spot-check of a real entry, 5CD13FDCA555CD75.json: 200, 61,743 B, matches manifest.
- Brick markers in served HTML: BANNON_BRAWL_ARENAS absent. BANNON_CHOOSABLE_2K26 absent. CAW-INFINITE / caw-infinite absent. BANNON_2K26_TIER0 absent. BANNON_CLIPS2K26 present (6 occurrences, v1.0.0 brick, "PR #231: 97 clips landed, 26 motions, 71.1 MB", fetches clips-manifest.json).
- Ring kit + chop: ring kit present — BANNON_RING_2K brick (7 occurrences): "the REAL WWE 2K26 ring kit as the default ring… ring-kit GLBs converted from bakedfile01.cak." Literal ringKit / RING_KIT / steelSteps: absent. Chop present by name and hash, not numeric id — literal 4662 appears 0 times in HTML, but var STANCE = '17926A6CD2694320', STRIKE = '17926A6CD2694320' plus a comment naming frame 0 of the decoded 2K26 'Reach - Chop' as the stance. Manifest confirms motion_id 4662 = "Reach - Chop" = hash 17926A6CD2694320, and that clip file serves 200, 479,180 B, SHA-256 19a6878a…
- Caveats: no browser/JS execution — served content only, not proof bricks run client-side. One transient curl write failure downloading caw-parts.json because /tmp was 99–100% full (512 MB tmpfs); retried via streaming SHA, no status/size result affected.

## 3. Append simulation + regression (workspace only, ~01:45 UTC)

- Ran the fixed 19-brick script (bannon-2k26-choosable-bricks/append_bricks_choosable.py) against a fresh copy of the live engine (both workspace copies identical, 5,614,597 B, sha256 cb20104b…). --check said already-has x6, would append 12. Run 1 appended 12 bricks, engine grew 5,614,597 → 5,781,902 B (+167,305 B, +3.0%), both engine copies identical. All 18 appendable markers exactly x1 in both engines — 6 live markers stayed x1 (ENTRANCE x1, so the v2 fix works; CREATION x1 despite the CREATION_EXT prefix collision). Run 2 appended nothing, delta 0 B. The 19th brick, moveset creator, was refused by design (standalone doc, needs its script extracted first).
- Honesty note: 12 of the 19 bricks exist only in the repo, so they were staged as header stubs — marker idempotency is proven, real brick content is not; the real run needs a repo checkout.

Test suites re-run fresh (no reused numbers):
- choosable 141/141 PASS; marker-fix 28/28 PASS; show-mode append sim 17/17 PASS; land-all append-fix PASS; brawl 22/22 PASS; CAW-infinite 44/44 PASS; hair physics 9/9 PASS; CAS swap 161/161 PASS plus CAS swap node:test 29/29 PASS plus CAS parts 37/37 PASS; big-batch play 25/25 PASS; show-mode-play harness re-run 85 checks, PLAY 62 / SIM-ONLY 7 / BLOCKED 16, identical to run4.
- Two failures:
  1. Show-mode harness 118/119 — the 1 fail is a stale harness expectation for an ENTRANCE "v2" marker that doesn't exist live; the fixed script is right, the harness needs fixing. It also needed 4 missing /tmp/bsmw fixtures reconstructed first.
  2. Hair-growth FAILS — 7 pass, then aborts at test 8/28 (Witcher freeze: trimBeard('goatee') never sets the freeze flag; the source was edited after the doc's 28/28 claim, a real regression — the flag-setting call was lost in a merge).
- "Clips 41" does not exist as a standalone suite anywhere in the workspace (no file claims "41 passed", no test harness under bannon-all-clips-100); clips coverage came from the choosable harness's clip-census checks and the show-mode-play harness loading the live clips brick.

Performance delta vs baseline:
- Baseline is 617,185 tris / 77 skinned (Wave 5 phone_play, 2026-11-22), 75 shader programs hosted, phone budget ~150k tris / <60 programs — already 4.1x over before this sync.
- This sync adds +167,305 B of engine file but zero new geometry at boot, zero new tris, zero new shader programs, zero new draw calls at startup: choosable and show-mode bricks are data/registration JS, hidden-assets is an unwired draft loader stub, and the N-sided ring loads its GLB only when a 6/8-sided ring is picked. Nothing in the data would slow the game down at startup, and the sync neither fixes nor worsens the 617k-tri problem.
- Could NOT measure live FPS/tris — no phone, browser run, or live deploy exists in this sandbox — and the 6/8-sided ring GLB tri cost is unmeasured.

## 4. What is live in the playable build now

Unchanged from before this run: ring kit (PR #351) + chop clip 4662 (PR #353) are the only things live in a real match. Served HTML proves: clips brick v1.0.0 (97 clips), Tier 0 absent, brawl/choosable/CAW-infinite absent, CDG2 clip 404. Nothing merged in this run is live, because nothing was merged or deployed in this run.

## 5. What is still blocked, in plain words

1. No git checkout in this sandbox (connector is text-only, no gh/git auth, SSH reset via proxy). A real web-upgrade→main sync needs a git-authed machine / VM lane: create the sync branch, resolve the two-way divergence per-file with a diff (never blind-overwrite), reconcile HANDOFF_CURRENT_WORK.md manually (253 differing lines; main tail = Claude 2K26-integration section, web-upgrade tail = Unreal 5.8 / VM RAM note), reconcile overlapping Batch 1–5 vs #401/#409 landings so nothing double-lands, open the PR, merge, then redeploy.
2. Append run needs that same checkout: run append_bricks_choosable.py against the 12 real brick files (not header stubs), verify markers x1, then redeploy and run a fresh phone_play census for tris/programs/FPS.
3. Moveset creator brick still needs converting from a standalone document into an append fragment before it can be appended (19th brick refused by design).
4. Hair-growth Witcher freeze regression must be fixed (trimBeard('goatee') must set the freeze flag) and re-run to 28/28; show-mode harness ENTRANCE "v2" expectation must be fixed and re-run to 119/119.
5. Tier 0 deploy path is unresolved: repo path is assets/creation/… while live probes used assets/data/wwe2k26-tier0/… — the VM lane must confirm the intended deploy URL path before claiming Tier 0 serves.
6. Open PRs #406/#407 (unstable vs web-upgrade), #382 (draft, TNA, unknown), #198 (dirty vs web-upgrade), #130/#147/#148 (other bases, unstable) are not part of this sync and need their own merge decisions; they are not included in the 79 web-upgrade merges above.
7. /tmp on the sandbox VM is 99–100% full (512 MB tmpfs); move /tmp/bsmw fixtures into the workspace, since /tmp is ephemeral.

## 6. Exact next steps for the VM / git-authed lane

1. Checkout main at 158a088f and web-upgrade at 81593c0f; compute the real merge base (last shared commit in sampled history is b44ef25d, 2026-11-22 01:35 UTC — verify with git merge-base).
2. Create branch muse/main-sync-2026-11-23 from main; merge web-upgrade into it; resolve conflicts per-file; reconcile HANDOFF_CURRENT_WORK.md by hand (keep both tails' content); de-duplicate Batch 1–5 vs #401/#409 files by content hash, not by name.
3. Fix hair-growth freeze bug + show-mode harness v2 expectation; re-run both suites to green.
4. Run append_bricks_choosable.py for real (19 bricks; expect 18 appended, moveset creator refused until converted); grep markers x1; run 2 appends nothing.
5. PR → merge (owner = Mars, already approved, no re-review), redeploy to 132.145.194.139, verify: HTML 200 + new SHA, Tier 0 JSON 200, clips manifest 234 rows, CDG2 clip 200, brawl/choosable/CAW markers present.
6. Fresh phone_play census: tris/programs/FPS vs 617,185 / 77 / 75 baseline; ring kit + chop still play; no new errors.

Lane records: ~/workspace/bannon-main-sync-live-check.md, ~/workspace/bannon-main-sync-append-regression-sim.md (append lane), repo audit in the coordinator handoff (no separate file named in that lane's report).
