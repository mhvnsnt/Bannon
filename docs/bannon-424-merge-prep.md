# Bannon — PR #424 merge prep: the merge can go through

Date: 2026-11-23, lanes run ~06:33–06:41 EST (11:33–11:41 UTC).
PR #424: mhvnsnt/Bannon, muse/web-upgrade -> main, OPEN, DIRTY.
Heads at prep time: main **4f02c164** (PR #427, 2026-11-23 — main has moved 2 commits past the reconcile base 158a088f, so the conflict inventory must be re-checked against 4f02c164 before merging); web-upgrade **09eb8c99** (PR #454). Merge-base b44ef25d.
Live build still stale: 5,614,597 B, 2026-11-22 16:49:46 GMT, ring kit + chop only.
Owner orders for this prep: unblock the merge the industry-standard way (no redoing work from scratch), get it merged, and ask decisions HERE in the Bannon chat, not the main chat.
Lane records: ~/workspace/bannon-424-merge-prep/lane-a-glb.md, lane-b-manifest.md, lane-c-contradictions.md, lane-d-route.md; merged manifest clips-manifest-merged.json; fetched files in fetched/.

## 0. Update — browser upload LANDED; GitHub's own conflict count is 25, not 142

Added 2026-11-23 ~06:40 EST, after the lanes ran (from a MEMORY.md update, i.e. from the browser task's own result):
- The GitHub browser task SUCCEEDED: `BANNON_v150.animlive.html` is now in the repo on `muse/web-upgrade` as a NEW file at repo root, commit **73c7a8a**. The original `BANNON_v150.html` is untouched. The file is on the branch, NOT on main, NOT live. Web head is now past 09eb8c99 (73c7a8a).
- GitHub's web UI lists **25 conflicting files** for PR #424 (engine, .src, CHECKPOINT.md, 22 model GLBs) — not 142. The 142 in the inventory are "both sides changed to a different blob" candidates; GitHub's auto-merge can evidently resolve most of them cleanly (text files whose edits touch different regions). The 25 are the ones that actually fail auto-merge. **The merge machine must verify this itself** (`git merge` output) — do not take either number on faith, and do not shrink the G4 GLB table on the strength of the UI count alone: the UI's 22 GLBs are a subset of the 124 GLB candidates, and the per-group evidence in G4 still governs which side each file takes.
- The web conflict editor refuses ("too complex") and the merge button is disabled — as expected (binary conflicts can't be resolved in the UI). This confirms the route in §4: a git machine is required.
- **New flag: 1 failing check, "BANNON Integrity".** It was not in any lane's evidence. It may block the merge even after conflicts resolve (if it is a required check). The merge machine / owner must look at what it checks and why it fails before the Merge click — do not click through a failing integrity check blind.

## Headline

The merge is preparable. Of the 142 conflict candidates, **141 are resolvable from evidence with a rule — no owner choice needed**. One file genuinely needs a check (one referee model). The 6 contradictions are all settled from evidence. The merged clip list is done (234 rows). The engine must be rebuilt on the merged tree — never picked from either side — and the uploaded anim-live file is a reference, not the deployable engine. The only step no tool here can do is the merge commit itself, which needs a git machine; the route for everything else is now worked out (connector for text, browser upload + TerraBox for the big file).

## 1. Decision groups — all 142 conflict candidates

Counts: 131 file-level conflicts + 11 add/add directories. (The 11 directories were leaf-enumerated in the inventory; all are union cases.)

### G1 — The engine files (2): REBUILD, never pick a side. No owner choice.
- `BANNON_v150.html`: main 5,614,597 B vs web 8,589,008 B. `BANNON_v150.src.html`: main 5,603,412 B vs web 7,589,203 B. Neither side is the merged engine.
- Industry-standard resolution: merge the code/data, then rebuild the engine on the merged tree — run `append_all.py` (expect 14 append / 1 replace / 8 skip, then a no-op rerun), then the anim-live splice (8 bricks, markers x1), then the headless chain test (must pass: 27/27 mod moves, CDG2 Finn→Cass attacker+receiver, 8 defs-only refused). Verify markers + sha before committing.
- The rebuilt engine's sha will NOT be ea566b3e… — that sha belongs to the splice of the STALE live engine. If the rebuild sha equals ea566b3e…, it ran on the wrong base.
- The in-flight browser upload of `BANNON_v150.animlive.html` (6,447,335 B) as a NEW file on web-upgrade is a reference/proof artifact and rebuild input. It is NOT deployable as-is — it was spliced onto the stale engine and is missing main-side changes. Do not deploy it as `BANNON_v150.html`.

### G2 — HANDOFF (1): union, web is a strict superset. No owner choice.
- `docs/HANDOFF_CURRENT_WORK.md`: first 288 lines byte-identical; main's tail is a strict subsequence of web's tail; 74 web-only lines, 0 main-only lines. Reconciled file ready: 568 lines, 118,162 chars (handoff-reconciled.md), verification PASS.

### G3 — CHECKPOINT (1 root file + 1 docs duplicate): union + one canonical file. No owner choice, owner can veto.
- Root `CHECKPOINT.md` is a true add/add: web = standing save-point (64 lines), main = one-batch land-all record (37 lines), zero shared lines. Reconciled file ready: 153 lines, both kept verbatim, 6 flagged items (all settled below in §3). Verification PASS.
- Canonical = **root CHECKPOINT.md** (it is the file both branches' agents actually use as the resume point; the standing rules say "CHECKPOINT.md first").
- `docs/CHECKPOINT.md` exists only on web (3,714 chars). It was created on the false premise "no CHECKPOINT.md existed in the repo, 0 results" — the root file existed on both branches at the time. Recommendation: fold its fresh "State right now" summary into the root file (after fixing its Island-inert line and stale heads), then **delete docs/CHECKPOINT.md**. Do not keep two save-points with the same filename — that is how the next stale-pointer contradiction is born.

### G4 — Model GLBs (124 files, 40 groups): per-group rule from evidence. Owner confirms the rule; 1 file needs a check.
Lane A (lane-a-glb.md) traced every group to the commit that landed it. The web side's largeness is four different things, not one:
- Texturing commit dae0695e (2026-11-22 17:38, "texture all 80 stock character GLBs, real .tex colour") — the bulk of the groups.
- 16-influence converter, PR #407 (b0d27246, 2026-11-23) — ONLY Cactus Jack + Torrie Wilson (11 files). The idea that "web = 16-influence" is wrong for every other group.
- "Perfected" lane — Sting (15e97f72) and Locomotive (0cfe4123).
- Fixed-converter wave reconverts (24f1aff8 / 288e219b / 051b96b7) — web output within ±48 B of base: no texture, no 16-influence.
- Main side is nearly one commit: 9708fff5 ("Repair 158 inverted 2K skeletons, XYZ→ZYX"), untextured, base −0.2% to −1.3%. Exception: CM Punk / Cody Rhodes main blobs trace to bb10ae5b ("untextured by design").

Rules (apply per group, not per file):
- **R1 Textured on web → KEEP WEB.** Real 2K colour textures. Owner bar: never show grey/untextured renders. Textures add download bytes, not triangles — the 617k-tri phone census is unaffected (geometry unchanged).
- **R2 16-influence on web → KEEP WEB.** Deliberate, gated (A11), newest work; strict skinning upgrade, same geometry/tris.
- **R3 Perfected on web → KEEP WEB.** Deliberate character-quality lane on the 175-joint rig; Locomotive web is also SMALLER than main in total (−0.8 MB).
- **R4 Web ≈ base (wave reconvert), main = Euler repair → KEEP MAIN.** No measurable content gain either side; tiebreak is stability — main is what the live phone build already runs and what the Wave 5 census ran against. Do not churn the live build for zero gain.

Results: **KEEP WEB 21 groups + 1 split file (95 files); KEEP MAIN 17 groups + 1 split file (28 files); NEEDS PHONE CHECK 1 file.** Totals: main 488.8 MB vs web 661.1 MB across the 124; keeping the recommended sides lands at ~655.9 MB (excluding the one TBD file).
- KEEP WEB — textured (79 files): CM Punk (13), Cody Rhodes (4), Iyo Sky, Bianca Belair 2019 (2), Liv Morgan 2019 (2), Nia Jax 2019 (4), Rhea Ripley 2019 (2), Jey Uso 2019 (2), Roman Reigns (2), Alexa Bliss 2019, Corey Graves, Booker T, Wade Barrett, Michael Cole, Mike Rome, generic referees (19), named referees (21), ring bell staff 2017.
- KEEP WEB — 16-influence (2 files): Torrie Wilson, Cactus Jack default.
- KEEP WEB — perfected (14 files): Sting (7), Locomotive (7).
- KEEP MAIN — wave reconverts (27 files): Abyss, Animal, Chris Jericho, Chyna, Karl Anderson, Kevin Nash, Khali, Matt Hardy, Muta, Penta (2), Priest, Ric Flair (4), Scott Steiner, Shane McMahon (5), The Miz, The Rock, Titus O'Neil (3).
- SPLIT — Cactus Jack: default → WEB (16-influence), nowayout → MAIN (web is byte-size-identical to base, nothing added).
- NEEDS PHONE CHECK (1 file): `assets/models/2k26/referee_f_10/base.glb` — same texturing commit as the other 19 generic refs but 6.37× main (+4.12 MB vs siblings' +0.31–1.64 MB). Either a much bigger texture set or a mis-land; size + commit message cannot tell. Check with skinqa/viewer on phone before merging; if it is the correct model, keep web; if a mis-land, keep main.
- Caveats: no GLB could be parsed (connector withheld the binary fetch), so "texture-only, tris unchanged" rests on commit messages + size patterns — strong but not byte-level proof. Closing check on the git machine after merge: skinqa + tri count on a 3-file sample (CM Punk default_attire, generic referee_2_20, Torrie Wilson). It would only overturn a verdict if it showed geometry change. Tri figures are base-era; any two stock wrestlers + ref already strain the ~150k phone budget on EITHER side — that problem is side-independent and not decided by this pick.

### G5 — Clip manifest (1): take web — main is a strict subset. DONE, no owner choice.
- Merged manifest ready: `clips-manifest-merged.json` (106,870 B, sha256 221cfd66…b707dd), 234 rows / 232 unique clip hashes / 232 unique files.
- Diff: main 97 rows, web 234 rows; all 97 main rows byte-identical in web; 0 main-only rows; 0 shared rows differing. Merged = web's rows, re-headed with merge provenance.
- Two hashes are listed twice on purpose (do NOT collapse by hash): 1145318C3C435AC2 (Powerbomb H-Bomb 1/2, motions 55251/55252) and 5C87C5834969F791 — one landed file serves two moves; dedup is by (clip_hash, motion_id).
- Validation: parses as JSON; 0 manifest rows point at a missing file (all 232 files exist in the web tree; the 135 web-only files are all present); byte totals reconcile (unique-file total 217,554,436; row sum 220,428,494, differing only by the two double-counted shared files). Both CDG2 clips present (3F4D42E950B75DE4 attacker, 44702D8ACFA6B6F9 receiver). The 8 defs-only moves correctly have no clip rows. The workspace sim manifest turned out byte-identical to the web manifest.
- Landing it is a merge-time action (read-only lane did not land it).

### G6 — Other text conflicts (10): three-way merge, authorable. No owner choice.
- `scripts/bundle_apk_assets.cjs`, `src/data/arena_parts_2k.ts`, `src/data/arena_spec_bridge.ts`, `src/data/model_sources.json` (web 1,081,003 B vs main 177,096 B — roster metadata, biggest text file, put in its own push call), `tools/hosting/build_deploy_tree.py` (the deploy-tree script — its merged version matters for the deploy step), `tools/mcd2glb/mcd.py`, `tools/mcd2glb/mcd2glb.py`, `tools/mcd2glb/texture_glbs.py`, `tools/mcd2glb/verify_gate.py`, `tools/models/gen_model_wiring.py`. Total ~1.33 MB web-side.
- Each needs a real three-way merge (base vs main vs web), not a side-pick. A lane can author them from connector reads. Not yet authored — this is the one remaining authoring job before the merge.

### G7 — Conflict directories (11): union, automatic. No owner choice.
- All 11 are add/add with disjoint or unionable trees; a git merge takes both sides. Verify counts after (e.g. `assets/branding/` = main's 164 + web's 22 files, 0 overlaps). Same for `assets/models/2k26/locomotive/` (6 files identical both sides, 7 differ — covered by G4), `assets/moves/2k26/clips-animit/` (covered by G5), `tools/show-mode-wiring/` (main 28 vs web 2, zero overlap), and the other 7 dirs in the inventory.

### G8 — Referenced handoff files (5, fetched on both refs): no conflicts. No owner choice.
- `docs/CHECKPOINT.md`: web-only (covered by G3 — fold and delete).
- `docs/HANDOFF_2K26_100_PERCENT.md`: web-only, and it is the CORRECTED version, not the stale one the audit flagged (Sdb scored 2, §4 A1 marked DONE). Three residual stale lines to fix as it lands: §1 "Structure alone (43% today)", §2 header date line, Batch A3 title "first batch that moves live % off 0%".
- `docs/HANDOFF_PUSH_MERGE_ALL_2026-11-22.md`, `docs/HANDOFF_REGISTRY_WIRED_2026-11-22.md`: web-only, clean PR files.
- Root `HANDOFF.md`: byte-identical both sides (blob 913215f2…, 10,041 chars) — but frozen/stale (main tip e3f2d4b, 2026-11-19; still claims #309–#311 dirty, retired). Background only; refresh its header or mark it frozen at merge time. The live handoff is docs/HANDOFF_CURRENT_WORK.md.

## 2. The 6 contradictions — ALL SETTLED from evidence (0 need the owner)

1. **Appended/live 0% vs A0 append IS live — main is right, with a correction.** Fresh curl of the live build (5,614,597 B, sha cb20104b…) shows live: MODES, MATCHTYPES, CHAMPIONSHIPS, CREATE_SHOW, CREATE_ARENA, GODWITHIN_ISLAND, SDB2K26, plus ENTRANCE / CREATION_EXT / CAW PARTS, ring kit, K26, CROWD_2K, ARENA_2K, RING_2K, CLIPS v1.0.0. "0%" is FALSE. But main's "5 bricks" understates it — 8 of append_all.py's 23 bricks are already present. Correct wording: "Appended/live is NOT 0%. The A0 set is live on main @ eb352e4 and in the deployed build: MODES, MATCHTYPES, CHAMPIONSHIPS, CREATE_SHOW, CREATE_ARENA, GODWITHIN_ISLAND, SDB2K26, plus ENTRANCE / CREATION_EXT / CAW PARTS, and ring kit, K26, CROWD_2K, ARENA_2K, RING_2K, CLIPS v1.0.0 from earlier PRs. Still NOT live: TIER0, RENAMES, MODE_SCREENS, SETTINGS, HUDS, VICTORY, CREATION, SHOW MODE WIRING, CREATED ARENAS SHOWS PICKER, BRAWL ARENAS, CHOOSABLE ×3, CAW INFINITE, CLIPS v1.1.0, HIDDEN_ASSETS, RING_NSIDED, DESK. Only 2 live footholds in a real match: ring kit (PR #351) + chop clip 4662 (PR #353)."
   - Bonus correction, applies everywhere the line appears (both checkpoints, docs/CHECKPOINT.md, web handoff): "Island loads inert (ENABLED=false)" is NOT evidenced — the live file never sets it false; the kill switch defaults to enabled (`!== false`). Correct wording: "Island brick is appended and live; its kill switch defaults to enabled (nothing sets it false); whether the game actually calls it during play is unverified."
2. **Sdb encrypted / 0 decoded vs decoded PR #227 — FACT, settled.** ENG.strings.json exists on main AND web, byte-identical (8,548,195 B, blob 811dea94…); manifest on main: decoded 2026-11-21, 714,104 strings in 12 files, ENG 112,310 keys, sha256 49b46193…. Correct wording: "Sdb is DECODED (2026-11-21, PR #227): 714,104 strings; ENG 112,310 keys, 8,548,195 B. Brick BANNON_SDB2K26 is appended and live. The line 'Sdb encrypted (0 decoded)' is FALSE — delete it, do not re-run the decode. Remaining Sdb work is joins, not decoding."
3. **Structure 12/28 vs 17/28 — 17/28 is right.** Both 28-row tables counted programmatically, twice: 17 at score ≥1, 11 at 0, row-for-row agreement on which systems. 12/28 is the pre-Stables count (stale); 13/28 appears only in the percent audit's own headline and contradicts its own table (a miscount). Correct wording: "Structure 17/28 ≈ 61% (score ≥1; 11 systems still at 0). The old 12/28 and 13/28 figures are miscounts — the 28-system table itself counts 17." Sub-point pinned by coordinator (not an owner question): score 2 means "decoded + wired + playable" per the handoff's own definition, so **code is 0/28**, with the footnote "Sdb is the closest — decoded + brick live, joins open." (The looser "decoded + brick live" definition would give 1/28; if anyone wants that, the definition must be written into the file.)
4. **"Main = muse/web-upgrade at the same head eb352e4" — stale, settled.** Heads now: main 4f02c164 (PR #427), web 09eb8c99 (PR #454). Correct wording: "Heads at merge prep (2026-11-23): main 4f02c164 (PR #427), muse/web-upgrade 09eb8c99 (PR #454). The same-head line was true on 2026-11-22 and is now FALSE — do not rely on it. PR #424's base 158a088f is 2 commits behind current main; re-check the conflict inventory against 4f02c164 before merging."
5. **Which CHECKPOINT is canonical — root file, settled (G3).** Fold docs/CHECKPOINT.md's fresh state summary in, then delete it.
6. **"Read HANDOFF.md first" — pointer resolves but points at a frozen file, settled.** Root HANDOFF.md exists and is identical both sides, but it is a frozen 2026-11-22 snapshot. Correct wording: "Read docs/HANDOFF_CURRENT_WORK.md first (the live handoff). Root HANDOFF.md exists but is a frozen 2026-11-22 snapshot — background only, do not resume from it."

## 3. Owner decision list — plain words, asked HERE in the Bannon chat

Only 4 questions. Everything else above is already decided from evidence.

**Q1 — The model rule. Do you agree with this rule for the 124 model files?**
"Textured, perfected, or 16-influence versions win — those are the web side. Plain re-exports with nothing new win for the main side, because that's what's already running on your phone. That puts the textured Punk, Cody, Rhea, all the referees and the rest on the web side, and keeps the plain ones like The Rock, Sting's rivals and Shane on the main side."
Recommendation: YES, use the rule. (If you say no, tell me which groups flip.)

**Q2 — One weird referee file. What do you want done with it?**
"One referee model (referee_f_10) is 6 times bigger than the other referees for no clear reason — it might have a much bigger texture set, or the wrong file might have been saved under that name. It needs a look on the phone before the merge."
Recommendation: check it on the phone first; keep the big textured one if it is the right model, keep the small one if it is a wrong file. (If you would rather not wait, say "take the small one" and the merge goes ahead without it.)

**Q3 — Which machine does the merge? (The one step nobody here can do.)**
"The merge itself has to happen on a machine with real git access — this workspace can't do it. Either you run the listed commands on your own computer with your normal GitHub login, or the game server (the VM) does it if it can reach GitHub."
Recommendation: your own computer if you have git on it (commands are listed in §4); the VM if it has git + GitHub access. Tell me which one, and the merge step gets handed there with the exact commands.

**Q4 — Where does the animations kit live on the branch?**
"The 11 small text files that rebuild the engine (the splice script, the 8 brick pieces, the test) need a home on the branch so the merge machine can run them. Suggested home: tools/bricks-2k26/anim-live/."
Recommendation: yes, that folder. (If you have a different spot in mind, say so — it is only a folder name.)

Settled by the coordinator, owner can veto (no question needed unless you disagree):
- Root CHECKPOINT.md is the one save-point; docs/CHECKPOINT.md gets folded in and deleted.
- Code score is 0/28 under the strict "decoded + wired + playable" definition, with Sdb footnoted as closest.
- The engine is rebuilt on the merged tree, never picked from a side; the uploaded anim-live file is a reference, not the deployable engine.

## 4. Execution route — the shortest path to landed + live

Blocks re-verified fresh this session: gh CLI not logged in; SSH to 132.145.194.139 reset by the egress proxy (198.19.0.1:3128, exit 255); no oci / ~/.oci; no Bannon checkout in this sandbox; connector is text-only, ≤16 MiB per snapshot, binary rejected. REVISED with the owner's update: browser upload/transfer IS available (TerraBox + TorBox accounts; browser signs in via Google/GitHub, owner approves sign-in cards). GitHub web upload limit is 25 MiB/file (verified) — the 6.4 MB engine fits.

**Phase 0 — already running (do not duplicate):** (1) GitHub browser task: sign in as mhvnsnt, check PR #424 in the web UI, upload BANNON_v150.animlive.html as a NEW file to muse/web-upgrade, never overwriting BANNON_v150.html. (2) TerraBox browser task: Google sign-in, upload the same file, share link back to the Bannon chat. Owner only approves sign-in cards.

**Step 1 — Connector, from this sandbox (4 push_files calls; approval cards are the only main-chat touchpoint, decisions stay here):**
- Call 1: Bucket A — reconciled docs (docs/HANDOFF_CURRENT_WORK.md 118,162 B + CHECKPOINT.md 16,205 B).
- Call 2: Bucket C — anim-live kit, 11 text files, 341,248 B, to the path Q4 confirms.
- Calls 3–4: Bucket B — the 10 authored text resolutions (model_sources.json in its own call), once a lane authors the three-way merges. This authoring is the one remaining prep job.
- If the GitHub web upload stalls: ignore it for the merge — the TerraBox share link becomes the engine's path to the git machine. The connector pushes are unaffected.

**Step 2 — Git machine: merge + resolve + REBUILD (the one step no browser or connector can do).**
Who: the VM itself, or any computer with git + the owner's GitHub login (Q3 answers which). Commands (from lane-d-route.md §5, verbatim there): partial/sparse clone (`--filter=blob:none`, sparse set BANNON_v150.html, BANNON_v150.src.html, docs, tools, scripts, src, CHECKPOINT.md) — a full clone pulls ~6.26–9.6 GB, do not do that. `git merge origin/main`; resolve text from the connector-pushed resolutions; union the 11 directories (verify counts); pick GLBs per the G4 rule (record picks in the merge commit message or a MERGE_NOTES.md — do not silently pick); leave the engine files conflicted until rebuilt. Then: `append_all.py --check` (expect 14/1/8 per engine) → `append_all.py` → rerun no-op → `splice_anim_live.py` (8 bricks, markers x1, rerun no-op) → `test_anim_live_chain.cjs` (must print ALL CHECKS PASSED) → verify markers/sha (new sha, NOT ea566b3e…; expect ~6.4–6.5 MB; CLIPS v1.1.0 x1 / v1.0.0 x0; `module.exports = {` x0). If any check fails: stop, report the numbers, do not commit, do not deploy.
- Note: the browser CANNOT drive this step — the web UI cannot resolve binary conflicts (117 GLBs + 2 engine HTMLs), so the PR's Merge button stays grey until a git machine pushes the resolutions. The web UI merge button is only usable after Step 2.

**Step 3 — Merge PR #424 (browser, one click).** Owner clicks Merge pull request on PR #424 after re-checking the head sha matches the Step 2 push. Fallback: merge_pull_request via connector. Earlier merges hit GitHub 500 — verify state first, attempt once, report on failure, no blind retries.

**Step 4 — Deploy + verify + phone census (VM lane).** `build_deploy_tree.py` AFTER the append (never before); copy dist-bannon to /bannon/; curl-verify: HTML 200, new sha, Last-Modified newer than 2026-11-22 16:49:46 GMT; Tier 0 JSONs 200 (were 404); clips manifest 234 rows; CDG2 clip 3F4D42E950B75DE4.json 200 (was 404); fresh phone census vs baseline 617,185 tris / 77 skinned / 75 shader programs; confirm CDG2 Finn→Cass plays in a real match.

**Step 5 — Confirm in the Bannon chat.** Post the merged PR state, new live sha + size, curl verification, and phone census numbers here. That closes the lane.

**What still needs a human:** the git machine (Step 2, Q3) and the Merge click (Step 3). No token or PAT is needed — the owner signs in with his normal GitHub login on that machine, or approves the cards the browser/connector present. Nothing in this route asks him to paste a credential anywhere.

**Risks / open items (not blocking):** GitHub 500 on merge (verify first, attempt once); GLB pick rule pending Q1 (default is the evidence rule in G4); model_sources.json merge still to author (Bucket B); repo already far over GitHub's recommended <1 GB / strongly <5 GB size — mitigated by sparse clone, no LFS needed for this merge (largest single file involved is the ~8.6 MB web-side engine, under the 100 MiB git block); BANNON_HIDDEN_PROPS_REGISTRY.json not named in build_deploy_tree.py (check during deploy verification); BANNON_v150.src.html desync is pre-existing — do not run a plain node scripts/build_web.cjs after the append expecting a clean check; entrance version drift (repo brick "ENTRANCE v2" vs live header with no "v2") carried over from the redeploy checklist.

## 5. What is ready now (prepared, not landed)

- Reconciled HANDOFF (568 lines) + CHECKPOINT (153 lines), verification PASS.
- Merged clips manifest: 234 rows / 232 unique hashes, sha256 221cfd66…b707dd, validation PASS.
- GLB decision table: 40 groups, 95 web / 28 main / 1 TBD (lane-a-glb.md).
- 6 contradictions settled with correct wording (§2 above).
- 5 NEEDS-FETCH files fetched on both refs (4 web-only clean, 1 identical) — copies in bannon-424-merge-prep/fetched/.
- Anim-live engine reference file + kit (6,447,335 B, sha ea566b3e…), headless chain test ALL PASSED.
- Append simulation proven (14 append / 1 replace / 8 skip, idempotent, post-append sha 8405236a for the plain engine).
- Redeploy checklist with exact verification gates (bannon-424-reconcile/redeploy-checklist.md).
- Remaining authoring before Step 1 calls 3–4: the 10 Bucket B three-way text merges.
- Remaining before Step 2: owner answers Q1–Q4 here; re-check the conflict inventory against main 4f02c164 (PR #427 landed after the reconcile base).
