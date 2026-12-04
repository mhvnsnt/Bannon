# Bannon — wired append + Batch A1/A2 lane record

- **Date:** 2026-11-22, ~16:42–17:05 EST (~21:42–22:05 UTC)
- **Repo:** `mhvnsnt/Bannon` (private)
- **Owner direction (this task, 2026-11-22):** plain-words go-ahead to finish it all — do not stop on the execution-risk check again for this task.
- **Owner correction (follow-up, 2026-11-22):** everything underneath 2K quality is in scope to improve — combat, animations, rings, arenas, textures, characters, UI, systems — not just the wiring items. Extract from 2K26 first, fold in other games second, build only what's genuinely not in the files.
- **Method:** read-only GitHub connector (`list_pull_requests`, `pull_request_read`, `list_commits`, `get_file_contents`, `search_code`) + local workspace checks (`git`/`gh` auth, bf02 inputs, walker lib, checkout). No repo writes, no merges, no PRs opened, no purchases, no paywall bypass.
- **Sources:** `bannon-2k26-100-percent-execution.md`, `bannon-2k26-to-100-percent.md`, `bannon-2k26-data-live-wiring.md`, `bannon-HANDOFF-2K26-100-percent.md`, `bannon-batch-A1-prep.md`, `bannon-gap-2k26.md`, `bannon-gap-other-games.md`, `bannon-finish-here.md`.

## 0. Live re-baseline — verified by this lane (not carried)

| Check | Live now (2026-11-22 ~22:00 UTC) |
|---|---|
| `main` head | `eb352e4` — **unchanged** (PR #357, merged 2026-11-22 16:45 UTC) |
| `muse/web-upgrade` head | **`3e65f2ab` — ahead of main** (PR #385 merged 2026-11-22 21:10:53 UTC). **"main = web-upgrade" is now FALSE.** Web-upgrade is ~20 merges ahead of main. |
| Open PRs | **23** (list_pull_requests, perPage 50, this lane). New since the plan files: #386 Tripo #1, #387 commentary-desk seat fix, #388 roster+movesets 591 audit people, #389 rings N-sided wiring. Still open: #116, #118, #120, #121, #123, #130, #140, #144, #147, #148, #166, #198, #229, #237, #241, #270, #272, #359, #382 (DRAFT), #386, #387, #388, #389. |
| Append scripts on web-upgrade head | **Present.** `tools/bricks-2k26/append_bricks.py` (SHA c85dbac5…), `append_bricks_modes.py` (1f9ab027…), `append_bricks_creation.py` (b8868ad7…). `tools/harness/phone_play.cjs` present (7868fab6…). `CHECKPOINT.md` present (27cbd818…). `tools/2k26-pull-tiers/jsfb-walk.js` SHA `d5c50122` — matches the A1 prep sheet. |
| Bricks in engine on main? | **No.** `search_code` (index pinned to main head `eb352e4`): `BANNON_CREATE_SHOW_2K26` 10 hits, all under `tools/` + docs + harnesses — **not** in `BANNON_v150.html` / `.src.html`. Same for `BANNON_2K26_MODES` (21 hits, per plan files). Append on main is still 0%. |
| Append status on web-upgrade head `3e65f2ab` | **NOT verifiable from here** — the code-search index returns main-head refs only. Do not claim the append has or has not run on web-upgrade without a checkout read. |
| Deploy tree at web-upgrade head | `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS = ["assets/moves/clips", "assets/mocap"]` — **only two dirs, discrepancy CONFIRMED at current head.** `SMALL_DIRS` adds `assets/ring`, `assets/vendor`, `assets/dialogue`, `assets/icons`, `assets/js`, `assets/tron`, `assets/models/crowd`, `assets/models/arena_props`. Literal `REF_RE` scan picks up literal `assets/….(glb|json|png|js|mp4|webm)` refs in `BANNON_v150.html`. `scripts/bundle_apk_assets.cjs` lists `assets/data/godwithin`, `assets/creation`, `assets/matchtypes`, `assets/modes`, `assets/shows`, `assets/images`, `assets/portraits`, `assets/ui/themes` (plus vendor/ring/js/props/mdickie_char/mocap/open/tron/arena_props). **Neither list covers by name:** `assets/moves/2k26/clips-animit`, `assets/reference/wwe2k26/*`, `assets/reference/wwe2k19/*`, `assets/reference/modhunt/glb/rings` (open PR #389 adds the last one to BOTH lists). |
| Percent table | **Unchanged, no new audit:** content ~10%, structure 12/28 ≈ 43%, code 0/28 at score 2, appended/live 0% on main, clips live 1/97 (chop 4662), decoded 169/4,829, arena profiles live 0/37. Extracted/decoded rows are now **stale-understated** (#356 bf02+bf50, #374 fg-04 ~785 MB, #352 150 baked clips, #384 bf01 moveset layouts, #385 wave-2 audit all merged since v1.06) — re-audit owed after the next batch; do not quote ≤1.8% / ≤0.2% as current. |
| Local environment (this workspace) | **No Bannon checkout, `gh` not logged in** (`gh auth status`: "You are not logged into any GitHub hosts"), **no bf02 inputs** (`/data/2k/…` is VM-only; `~/workspace/bannon-2k26-boltin/pull-tiers/decoded/` does not exist), **no walker lib** (`~/workspace/bannon-2k26-clip-link/` does not exist), **no `BANNON_v150.html` checkout.** `git`, `node`, `python3` are installed; GitHub MCP connector is connected (read tools verified working this lane). |

## 1. Per-item status

### Item 1 — The append (Batch A3): PREPARED FOR VM — cannot run here

- **Status: prepared-for-VM.** The three scripts exist on web-upgrade head (§0), the bricks exist as files, but there is no checkout here to run them against and no hosted-build access from here. **Blocked reason (exact):** no local Bannon clone (`gh` not logged in, private repo, `git clone https://github.com/mhvnsnt/Bannon.git` fails "could not read Username") and no VM checkout in this workspace. The owner's go-ahead covers the execution-risk check; it does not create a checkout.
- **New precondition found this lane:** web-upgrade (`3e65f2ab`) is ~20 merges ahead of main (`eb352e4`). The append must run on a checkout of **`muse/web-upgrade`** (where the bricks, A1/A2 content, #352 clips, #369 steps, #385 audit all live), and web-upgrade must then be merged/fast-forwarded into `main` — otherwise the appended engine never reaches the owner-played build. **Also verify on the VM first:** which branch the hosted build at `http://132.145.194.139/bannon/BANNON_v150.html` is deployed from. Do not assume.
- **Exact VM run sheet (verbatim):**
  1. On the VM, in a Bannon checkout: `git fetch origin && git checkout muse/web-upgrade && git pull --ff-only` (confirm head is `3e65f2ab` or later; record the head SHA in the PR).
  2. Branch: `git checkout -b muse/append-2k26-bricks muse/web-upgrade`
  3. **CHECKPOINT.md first** — append an entry stating the branch, head SHA, and that the append run follows; update it again after the run and after the census.
  4. Run in order (append order matters; each later brick wraps/uses earlier ones; each script is idempotent — it skips bricks whose marker is already present):
     - `python3 tools/bricks-2k26/append_bricks.py` (PR #174's first five bricks)
     - `python3 tools/bricks-2k26/append_bricks_modes.py` (`BANNON_2K26_MODES` + championships + match types)
     - `python3 tools/bricks-2k26/append_bricks_creation.py` (`BANNON_CREATE_SHOW_2K26` + arena creator)
  5. Verify the append landed: `grep -c BANNON_CREATE_SHOW_2K26 BANNON_v150.html BANNON_v150.src.html` (must be ≥1 in each), same for `BANNON_2K26_MODES` and `BANNON_GODWITHIN_ISLAND`. If a marker is absent, stop and record which script skipped it and why — do not hand-edit the engine files.
  6. Run the harness gates on the checkout: `test_show_logic.cjs` (48 checks must stay green), `test_brick_logic.cjs`, Island harness BFS 127/127.
  7. Deploy-tree check in **BOTH** lists in the **same PR** (see Item 4 for the exact dirs).
  8. Branch → PR vs `muse/web-upgrade`, add-only, no force, never main directly. Mars review where required. PR body must list: head SHA, which bricks appended (with grep counts), deploy-tree diff, harness results.
  9. After merge: sync `muse/web-upgrade` → `main` (merge PR, no force), redeploy the hosted build, then the fresh `phone_play` census (Item 5).
- **Exit:** the seven already-merged show/mode PRs (#169/#170/#174/#178/#186/#188/#196) become playable for the first time. Appended/live % moves 0% → the appended set. A merge without the append does not move the live percent.
- **Coordination note:** open PR #389 also patches both deploy lists (adds `assets/reference/modhunt/glb/rings`). If #389 merges first, rebase the append PR's deploy diff onto it; if the append merges first, #389 must rebase. Do not land two conflicting edits to the same two files silently.

### Item 2 — Batch A1, Tier 0 bf02 decodes: PREPARED FOR VM — cannot run here

- **Status: prepared-for-VM.** Inputs, walker, and run sheet are all specified; nothing can execute in this workspace.
- **Blocked reason (exact):** inputs live on the Oracle VM (`/data/2k/extracted/2k26-subsets/bakedfile02/`, ~1.1 MB total); the walker needs its lib at the VM clip-link workdir (`/home/hatch/workspace/bannon-2k26-clip-link/aurora/animation-toolchain-src/animation-toolchain/animation/tools/jsfb-append-lib`, hard-coded in `jsfb-walk.js` line 10); `~/workspace/bannon-2k26-boltin/pull-tiers/decoded/` and `~/workspace/bannon-2k26-clip-link/` do not exist here (checked this lane). `tools/2k26-pull-tiers/jsfb-walk.js` on web-upgrade head is SHA `d5c50122` — matches `bannon-batch-A1-prep.md`.
- **Exact VM run sheet (verbatim, from `bannon-batch-A1-prep.md`, unchanged):**
  1. Check VM disk first (`df -h` — bf03 was disk-gated at 5.0 GB free before; Tier 0 inputs are ~1.1 MB, outputs compact JSONs, disk is not expected to block, but check anyway).
  2. `git checkout -b muse/tier0-bf02-decodes muse/web-upgrade`
  3. CHECKPOINT.md first (update in the same PR when state changes).
  4. One walker run per file (`node tools/2k26-pull-tiers/jsfb-walk.js <file.jsfb> <out.json>`), base `/data/2k/extracted/2k26-subsets/bakedfile02/`:
     - `Universe/DataTables/UniverseData.jsfb` (238,456 B) → Universe values
     - `Entrances/EntranceListData.jsfb` (375,016 B) → entrance assignments
     - `Entrances/SuperStarTronSetup.jsfb` (19,092 B) → titantron setup
     - `Entrances/VictoryListData.jsfb` (30,736 B) → victory assignments
     - `MatchCreator/MatchCreatorTables.jsfb` (73,280 B) → per-type rule VALUES
     - `Stable/TeamsTable.jsfb` (14,608 B) → stables / tag teams
     - `Roster/CharProfileTable.jsfb` (check bf02 listing at pull time) → character profiles
     - `GMMode/stars.jsfb` + `GMMode/DCGs/` (59 KB +) → MyGM stars / DCG phrases
  5. If the walker lib path is stale on the VM, point the `require` at the VM's actual clip-link workdir and record the path in the PR — do not hand-edit walker output.
  6. Summarise each output: `node tools/2k26-pull-tiers/summarize.js <out.json>` and `node tools/2k26-pull-tiers/analyze-tier0.js` (analyser reads the VM workdir `/home/hatch/workspace/bannon-2k26-boltin/pull-tiers/decoded/` + `…/bannon-2k26-movesets/out/profile_charids.json`; every semantic label must be earned by a cross-file join or value-distribution check, with the hit rate stated, per `docs/2K26-PULL-TIERS.md`).
  7. Land as compact JSONs next to the `assets/data/godwithin/island/` pattern (408 Island `.jsfb` → 637 KB compact tables). Do not land raw walker output.
  8. Verification per file: decode proof → registry proof → brick proof (`test_show_logic.cjs` 48 checks green) → live-match proof → `phone_play`.
  9. Branch → PR vs `muse/web-upgrade`, Mars review where required. PR body must list per-file: ident, bytes, record count, join hit rates, which system each file unblocks.
- **If a file is not in bf02 after all:** record its actual CAK and move it to Batch A1B — do not invent its location. `CreateShow/` + `GMMode/` + `Arena/` under `bakedfile02` were catalogued-empty.
- **Exit score:** up to +5 systems at score 2 (Universe, Match types, Stables, MyGM, entrances) — **only after wiring + playability; decoding alone does not score 2.**

### Item 3 — Batch A2 merges (#369 → #352 → #356): DONE (as merges)

- **Status: done.** All three verified **closed, merged True** by this lane via `pull_request_read` (not carried from the plan files):
  - #352 — 2K26 combat data: 150 baked clips — merged **2026-11-22 19:51:19 UTC**, branch `muse/k26-combat-data`
  - #356 — FitGirl bf02+bf50 CAKs (lane k) — merged **2026-11-22 19:53:04 UTC**, branch `muse/k-bf02-bf50-caks`
  - #369 — Ring steps from PropsSet data — merged **2026-11-22 19:59:20 UTC**, branch `muse/ring-steps-fix`
- **Also verified merged into `muse/web-upgrade` this lane:** #358 wave-1 model audit (18:53:30 UTC), #371 commentary desk (19:57:54 UTC), #372 lane-B records (19:54:42 UTC), #374 fg-04 launcher (19:56:16 UTC), #375 Audio v4 (18:46:55 UTC), #376 2K26 100% handoff + CHECKPOINT.md (19:42:10 UTC), #385 wave-2 model audit (21:10:53 UTC, "SDB name join: 247 slots unmasked").
- **What "done" does NOT mean:** all of these are merged into `muse/web-upgrade` only. **None is in `main`** (head still `eb352e4`), none is appended to the engine, none is phone-proven. The merge queue is done; the append + main sync + phone proof (Items 1, 5) are the remaining work.
- **Next in the merge queue (open, in order):** #387 commentary-desk seat fix (follow-up to merged #371 — the desk GLBs never loaded: field-name mismatch `key/url/label/height` vs `bannon_key/model_url/working_label/height_m` in `assets/data/commentary_teams.json`; merge #387 next, then phone-farm probe: desk visible in a match + suit-switch screenshots) → #389 rings N-sided wiring (13 text files; 7 GLBs ~1.2 MB still need the VM git push first — do not merge past the GLB push without noting it) → #388 roster+movesets 591 audit people → #198 Joemashups 23 free mods → animation seam #148 → #130 → #147 (Mars review on each; #130 is stacked on #117).
- **Verify before citing:** #385's "SDB name join: 247 slots unmasked" is **not** the same as "Sdb decoded" — check whether it is a name-join table or a partial crack before citing it as Sdb progress. The 12 + 6 Orion `.sdb` remain 0 decoded (encrypted) until proven otherwise.

### Item 4 — Deploy-tree check in BOTH lists: VERIFIED (discrepancy confirmed) + fix prepared

- **Status: verification done; fix prepared-for-VM (part of the append PR).**
- **Verified this lane at web-upgrade head `3e65f2ab`:** `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS = ["assets/moves/clips", "assets/mocap"]` — the known discrepancy is real and current. The wiring doc's claim that six dirs were already listed is **false at this head** (those dirs ship, if at all, only via the literal `REF_RE` scan of `BANNON_v150.html`, which only sees literal `assets/….(glb|json|png|js|mp4|webm)` references — it cannot see paths built at runtime by name, e.g. clip hashes).
- **`scripts/bundle_apk_assets.cjs` at the same head DOES list** `assets/data/godwithin`, `assets/creation`, `assets/matchtypes`, `assets/modes`, `assets/shows`, `assets/images`, `assets/portraits`, `assets/ui/themes`. So the APK side covers the Tier-0/show data dirs; the web deploy side does not list them by name. **The two lists are out of parity — that is the bug to fix in the append PR.**
- **Exact dirs to add to BOTH lists in the append PR** (add-only, same PR as the append):
  - `assets/moves/2k26/clips-animit` (97 landed clips + 150 baked clips load by hash at runtime — REF_RE cannot see them)
  - `assets/reference/wwe2k26/glb/arena` (17 ring-kit GLBs, live via `BANNON_RING_2K`)
  - `assets/reference/wwe2k26/arenas` (37 arena profiles + 88 PropsSets)
  - `assets/reference/wwe2k19/glb/arenas` + `assets/reference/wwe2k19/textures` (2K19 arena sets the 2K26 profiles map onto)
  - `assets/data/godwithin` (add to `WHOLE_DIRS` for parity — already in the bundle list)
  - `assets/creation`, `assets/matchtypes`, `assets/modes`, `assets/shows` (add to `WHOLE_DIRS` for parity — already in the bundle list)
  - `assets/reference/modhunt/glb/rings` — **only if PR #389 has not already landed it**; coordinate per Item 1 (do not double-add or conflict).
  - Any new Tier-0 JSON dir A1 creates (e.g. under `assets/data/godwithin/`, `assets/modes/`, `assets/shows/`, `assets/creation/`, `assets/matchtypes/`): check the literal-path scan first; if the loader reads it by name, add it by name to both lists.
- **Rule (unchanged):** one list only = phone 404 (the Wave 5 regression, twice). Verify on the hosted build, not locally: `phone_play` census + look-check that the asset is present in the frame.

### Item 5 — Fresh `phone_play` census: PREPARED FOR VM — cannot run here

- **Status: prepared-for-VM.**
- **Blocked reason (exact):** needs a Bannon checkout + Playwright/Chromium + the hosted build; none exists in this workspace. No `report.json` exists in the repo to carry forward.
- **Exact VM command (after the append merges and the hosted build redeploys):**
  - `node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html`
  - Save `report.json` and attach it to the re-score; do not claim any tris saving, animation wiring, or merge as done until a fresh census exists.
- **What `report.json` must show:** total tris, skinned count, `census.groups` + heaviest group, draws/frame, shader programs, fan count + quality, fighter/ref GLBs loaded, stick-control time, attacks landing, page errors (must be 0).
- **Baseline to beat (Wave 5, stated — no `report.json` in repo):** 617,185 tris / 77 skinned / 75 shader programs. Targets from the plans: total ≤ ~150k tris, skinned = wrestlers + ref only, <60 shader programs, fighters+ref target 54k tris.
- **Also owed in the same census run:** re-verify FIX 3 crowd tessellation (230→110/fan, currently UNVERIFIED in the live brick), the #369 steps placement in the live build (two staircases at (+3.044, 0, ±3.044) m, yaw 45°/135°, tall end toward ring centre), and the #387 desk fix (desk visible, suit-switch works).

## 2. Expanded scope — owner correction 2026-11-22: everything below 2K quality

Rule for every row below: **2K26 extract first → other games second → build only what's genuinely not in the files.** No invented values, no paywall bypass, no buying unasked. Detail lives in `bannon-gap-2k26.md` (§2a–k) and `bannon-gap-other-games.md` (§1–13); this section is the lane's working index, not a replacement for those files.

### 2a. Combat (the core gap — "combat is underneath 2K quality as a whole")

| Item | Below-2K state | Source-first next step | Class |
|---|---|---|---|
| Only 1 clip live in a match (chop 4662; stance = frame 0 of that chop) | Fighters are a chop puppet; 96 landed clips decoded+verified but unwired | Wire one move at a time into `K26_AUTO` — idle/walk/run loops first, then strikes, grapples, slams, reversals; one move, one proof, one PR | Build/wire here after #130 lands; decode VM-only |
| Move-execution seam (clip → fought move) | Open PR #130 (M5, stacked on #117), Mars review required | Merge #130 after #117 + Mars review | Blocked (review + base PR) |
| Root motion (J_Hips) | Open PR #148 — 138 PARTIAL → FULL (2K19 method; 2K26 equivalent still needed) | Merge #148; 2K26 root-motion landing is a separate item, do not conflate | Blocked (open PR) |
| Side-by-side viewer (move gate) | Open PR #147 — Bannon side proved only as a 0.43 s Gore fragment, not full-length | Merge #147; becomes the gate for every later move | Blocked (open PR) |
| Paired moves (attacker + receiver, J_Opponent) | Not live; receiver variants in clip data, told apart by FK only | Paired playback aligned by attacker clip's J_Opponent track; engine attack timing driven by clip impact frame | Build here after #130/#147; dive gap (`poseDive` procedural, Frog Splash data-only) + submission gap (no `poseHold`/`poseSub`) open |
| Live match types | **1v1 only.** Other 32 exist as card types and simulate via `simMatch`/`applyResult`; engine has only `standard` + `hardcore` | Build live multi-man engine (tag, triple threat, fatal 4-way, 5–8-man, Rumble timed entries, Chamber pods, WarGames two-ring) — the single biggest Bannon-vs-2K26 difference | Build-only, doable here |
| Live win-condition checks | Names only, no live implementation (GrabHangingObject, cage-escape, TableBreak, FirstBlood, CatchOnFire, IQuit, Ironman scoring, LMS 10-count, OverTheTopRope elimination) | One check per win condition, wired to `applyToMatch` winConditions, using decoded A1 values; ladder-grab + cage-escape first | Build-only after A1 |
| Minigames (11) | Names + HUD layouts only (pin, submission, ladder, cage_escape, royal_rumble, comeback, trading_blows, last_man_standing, quit_match, super_finisher, hotspot) | Implement to match 2K26 HUD layouts, don't redesign | Build-only |
| 4,779 undecoded clips (of 4,829; 932 verified moves) | Selection only in repo | Full decode run on VM (`pull-animit-*.sh`, .NET harness, `.clips` banks in hand); idle/walk/run first | VM-only |
| Ragdoll / physics feel (BEFORE_NUMBERS, phone 412×915) | Walk pelvis 0.377 m vs 0.88–0.90 m target, servo error 0.457 m mean, torso lean 43.7° in walk, foot slide 1.03–1.24 m/s, strike "LAUNCH" root 19.36 m, v1.0.7 staging verdict RAGGED | Web Layer A+B brick (twin-body Rapier motors + SIMBICON balance, locomotion first); 2K26 animation as base layer, Bannon active ragdoll on top, Rapier as physics world. **LAYER, DON'T REPLACE.** | VM/build-machine; **Owner decisions:** ragdoll dial A (current blend, safest on phone) vs B (Neckbreaker full-physics); escape system — pick exactly one (button-mash vs timed-press vs reversal meter) |
| Euphoria/Endorphin equivalents | Closed/unbuyable, no SDK; replacement NOT built (no `BANNON_ACTIVERAGDOLL.js`, UE5 never compiled, Game Animation Sample not downloaded) | UE5 built-ins (Physical Animation, Physics Control, Pose Search, Game Animation Sample — free with engine) when Phase 0 build machine exists; evaluate Cascadeur Free first (no spend without owner word); do NOT buy Havok ($50k/title), PuppetMaster (Unity-only, benchmark only), or seek pirated NaturalMotion binaries | VM/build-machine + owner decisions |

### 2b. Animations — other games (fold in second, after 2K26)

| Item | Below-2K state | Source-first next step | Class |
|---|---|---|---|
| VPW2 (14,118 moves, 6,291 clips) | Data in Bannon, PR #128 open, no merge, 0 clips playable | Mars review + merge #128, then NPY → Bannon clip conversion for the 1,101 used clips + retarget (VPWStudio MIT first) | Owner review + VM-only conversion |
| 2K19 (973 clips in Bannon format + 279 YANM) | Partly live (973-clip bank sampled by engine); YANM retarget is the gap; 175-move study: FULL 3 / PARTIAL 138 / GAP 34 | Merge #148 + #147; re-port PAC unpacker / YANM decode (`tools/wwe/pac_unpack.py` missing from every mhvnsnt repo), then 34 motion PACs → clips | Open PRs + VM-only tooling |
| Tekken (383 clips, ALL PARTIAL) | Single-fighter only, no receiver, root x/z dropped by converter v1 | Pair each clip (AKI P1/P2, WMXIX once identified, authored reactions); restore root x/z from western-heart source pack; no Tekken move is FULL until it has a receiver | Plan doable here; recomp build VM-only |
| KoC2 | 0 decoded; MVS bitstream uncracked; raw files in WH PR #1814 (open, 81,672 files) | Crack MVS bitstream (ELF MotionBase loader, xref 0x1189B8, or known-plaintext), then file 01999 → slots → MVS → names; do NOT schedule clips before that | VM-only / longest pole / blocked |
| WMXIX (1,495 extracted files in WH PR #1817, open) | Reference-only in Bannon; no retarget build | Fix #1817 instruction-gate wording, Mars visual check, merge; then YANM → ycg FK → Mixamo → Bannon clip JSON | Owner visual check + VM-only build |
| Wrestling Empire | Engine logic decompiled, PR #140 open stacked on #120, no clip bank found | Merge #140's rules lane after #120; inventory + build Unity Animator → Bannon clip pipeline as its own lane | Owner review + VM-only pipeline |
| Bannon Arcade — 12 games with no pipeline | 30-game library live; 12 games have no Bannon animation pipeline (Street Fighter EX2 Plus, TNA iMPACT!, Urban Reign, Soulcalibur II, DOA4, VF5, Tekken Tag 2, Toukon Retsuden, SmackDown! 2, Fire Pro GBA, Giant Gram 2000, Tekken 6) | Inventory lane per game (what animation data exists, format, decoder exists?) before any decode is scheduled | Inventory doable here |
| Fire Pro / MDickie | Specs + CPU logic only, no decoded clip count found anywhere | Inventory first (count moves with actual animation data vs logic-only), then pick a decode path; PWGR licence + Parts Craft price to verify at pull time, do not buy unasked | Inventory doable here |
| SDKs / recomps / toolchains | 19 items pulled to disk in `~/workspace/bannon-sdks/`, verified on disk, NOT built, NOT wired, NO PR; second batch stopped by a fresh execution-risk check, NOT verified | This task's plain-words go-ahead covers processing this content — but builds need the owner's own discs/ROMs + a build machine. Order: toolchains → AKI (No Mercy + VPW2 recomps; VPWStudio first) → Def Jam + HCTP → 2K14/2K16 via ReXGlue → Tekken (Tekken3Recompiled + tkdr WASM study) → modding tools → UE5 when Phase 0 build machine exists. **Do not count the unverified second batch (`bannon-sdks-free/`) as landed.** | Blocked (build machine + owner discs) — go-ahead now given for processing |
| CPW / Neckbreaker / Ultra Violence / UPW | Design/systems only, no code to pull; CPW $14.99 Steam, no legitimate copy in hand; Neckbreaker/UV/UPW unreleased | Port the design laws as Bannon systems on the 2K26 base (weapons verbs + breakage, botched lifts, ladder, crowd momentum, per-side ropes, layered ring destruction, Create-A-Weapon); owner picks ONE escape system + the ragdoll dial | Owner decisions + VM-only implementation (depends on #130 seam) |

### 2c. Rings

| Item | Below-2K state | Source-first next step | Class |
|---|---|---|---|
| Six/eight-sided wiring | **PR #389 OPEN** (13 text files, branch `muse/rings-nsided-wiring`, commit `0ca9b326`); 7 GLBs (~1.2 MB) NOT in repo — VM git push still owed | VM push GLBs → verify on origin → Mars review → merge #389 → harness + `phone_play` | VM-only push; merge after review |
| Six-sided GLBs (Bannon-built) | Built in workspace, not in repo, not wired: sixsided_aaa/impact/bannon 864 tris each, eightsided_ring 1,140 tris, eightsided_cage 660 tris; steps fixed + planar UVs | Same VM push as above | VM-only |
| Face Club six-sided (Def Jam, real file) | Converted from real `model.arena` (GPL-3.0): faceclub_ring 864 tris + faceclub_arena 7,719 tris; textures NOT mapped (material slots unmapped, vertex colours only) | Same VM push; licence-mark derived code; textures follow-up | VM-only push; textures blocked (GS slot mapping) |
| TNA six-sided ring | **Blocked — PHM vertex encoding not decoded.** Disc fully extracted (981 files, ISO 3.78 GB), WAD + TIM decoded (160 PNGs), ring located in PHM | Ghidra on VM: load `TNAPOV.ELF`, find PHM loader, recover vertex layout, decode ORLANDO PHMs → GLB. Fallback: PCSX2 + Ninja Ripper frame capture (Windows/GPU host) | VM-only (Ghidra) / blocked (PHM) |
| TNA archive landing | Bannon PR #382 DRAFT, text only; 36 binary pieces (3.5 GB) NOT in Bannon yet | VM batched push (18 commits, 2 pieces per commit, verify each batch + reassembled hash vs MANIFEST), mark #382 ready | VM-only |
| ChucketCharls64 six-sided mod (real 2K26 mod) | Paywalled $5/mo Patreon + Discord, no public download found. **Do NOT bypass.** | Owner call: join Patreon or wait for free; Bannon-built replicas in hand meanwhile | Owner decision |
| Hex scale (blocking) | At true 18 ft the hexagon does NOT contain the 7×5 m gameplay rect (corner 4.30 m vs apothem 2.376 m) | Owner pick: (a) scale GLB ×1.75 (31.5 ft, validator cap lift), (b) shrink gameplay rect −25.5%, or (c) keep true scale + rope catch (not recommended) | Owner decision |
| Ring-type assignments | Only LUCHA six-sided owner-confirmed; BANNON + SHINOBI six-sided proposed; eight-sided = OCTAGON proposed; artifact builder used RISING/IRONDOJO and overstated its footer | Owner confirm/correct; then flip `lucha.json` (still FourSided 20 ft) | Owner decision |
| Cage fence / octagon mat mismatches | GLB fence 2.40 m vs spec 1.753 m; octagon mat 1.067 m vs `octagon.json` 91.4 cm | Owner call: rebuild cage GLB at 1.753 m (recommended) or re-spec to 240 cm; mat 106.7 everywhere (recommended) | Owner decision |
| Creator picker | **No ring size/shape picker exists** — `ArenaCustomizer.tsx` has no ring-size/shape control; bridge fields exist, never set | PR #389 carries the picker (Size + Shape + Variant rows); verify after merge | In #389 |
| UE builder path | `BuildRing` builds square mat + 4 posts for SixSided (wrong); octagon cage branch returns before steel steps | PR #389 carries the UE patch (N-gon branch + steps); compile is VM/build-machine work | In #389; compile blocked here |

### 2d. Arenas

| Item | Below-2K state | Source-first next step | Class |
|---|---|---|---|
| 37 real `.arenaprofile` arenas | In repo as data only; brick merged (#188) but **not appended, 0 live** | Append brick (Item 1) → pick-to-apply playable; 35/37 map onto 2K19 GLB sets, 2 procedural | Append VM-only |
| 88 arena PropsSets (incl. Prop 32 stairs) | Decoded in repo; steps default **merged (#369)** | Append + phone proof; live climb-in test; resolve stage-side label mapping (−Z vs −X stage-axis conflict — do NOT label corners "stage/announce" in UI until checked) | Merged; live proof VM-only |
| Steps in the live ring | `BANNON_RING_2K` places **no steps at all** on main | Add steps to `BANNON_RING_2K` (two staircases, 3 treads, (+3.044, 0, ±3.044) m, yaw 45°/135°, tall end toward ring centre) + creator moveability (`ring.steelSteps`, freely moveable) | Build here after web-upgrade → main sync |
| 2K26 arena geometry (`.cak`, not profiles) | **Not extracted** — disk-blocked | CAK extraction (Aurora CAK Foundry) → GLB conversion → replace 2K19 mapping per profile | VM-only (disk + `unarc`) |
| Crowd bowl profiles | Live as profiles, NOT as 2K26 crowd — `BANNON_CROWD_2K` v1.1.0 seats procedural fans on real 2K19 bowl profiles; FIX 3 tessellation 230→110/fan **UNVERIFIED** | Fresh `phone_play` census first (Item 5); all 5 approved fan steps (`bannon-fans-implementation-plan.md`); real 2K26 crowd geometry cannot be executed literally today (CAKs 8–25 GB each, VM disk-blocked; 2K19 PACs have only `crowdseats` textures, no crowd people) | Blocked (census + disk) |
| 7 unknown CAKs + 15th Steam CAK | Not even mapped: bf51/56/57/60/61/80/100 (95.94 GB stored, 87.6% of all CAK stored bytes) + 15th Steam CAK (~12 GB, number/contents not public) | Disk relief + one CAK at a time (13–22 GB free each; `unarc` path proven, 17 min for bf03); community identification first (PortIT `CakeSource.cs`); community CAK readers only | VM-only |
| Hi-res / smaller textures | Not extracted (bf51/bf80 high-res, bf61/bf100 smaller; bf100 updates bf61) | Extract → WebP via `optimize_gltf --mode=texture` (KTX2 is NOT wired — WebP only) → deploy tree | VM-only |

### 2e. Weapons / cages / MITB (below-2K props — 2K26 files first)

| Item | Below-2K state | Source-first next step | Class |
|---|---|---|---|
| 13 weapon meshes | **Converted to GLB in workspace this lane-cycle: 13/13 in `~/workspace/bannon-weapons-glb/glb/` (20,543,216 B), inventory in `INVENTORY.md`** — table 0005, safety cone 0046, kendo 4112, icepick 4124, clown shoe 4125, crowbar 4128, RR chair 4328, large door 4412, guitar 6333, casket 9299, thumbtack 9426, pouch 9431, microphone 7962. Real defect found + fixed: casket `.mcd` duplicate `Casket_b` names (stock tool last-wins dropped the 46k-tri main mesh; local `mcd2glb_dup.py` fix — repo tool untouched; file it as an upstream gap, local copy is in /tmp and will NOT persist) | `.dds` → WebP textures, `.hkt` → Rapier colliders (rebuild, do not ship Havok), decimate 0046 (142k tris) + 4412 (146k tris) first, map onto the 10 `BANNON_WEAPONS` entries, VM git-push of the GLBs + append + `phone_play` | Done-here (conversion); textures/decimation/wiring + VM push still owed |
| Stock 2K26 weapons (no GLB yet) | In bakedfiles, extraction pending: steel chair, table, ladder, kendo, sledgehammer, baseball bat, barbwire bat, shovel, steel steps, announce desk, wood crate, cardboard box, guardrail/barricade | Extract stock prop meshes from bf01/02/03 / TLC `.cak`; where a mod `.mcd` covers the slot, convert that first | VM-only (extract) |
| Guardrail / barricade | **Extracted — the one done weapon-adjacent mesh:** `assets/reference/wwe2k26/glb/arena/barricade_modern_led.glb` 10,537,400 B / 48,448 tris | Wire as usable guardrail; decimate 48,448 → 8,000 | Wire/decimate doable here |
| Hell in a Cell | `.cak` in hand (75.6 MB), **unextracted**; no HIAC HUD/minigame file exists in registry — win is plain pin/submission inside the cell, do not invent one | CAK Foundry → GLB; rules from `MatchCreatorTables.jsfb` (A1); `HIACType` variants from same decode | VM-only (extract); build-only collider/climb/fight-on-top/fall-through/door wiring after geometry lands |
| Elimination Chamber | Profile + `.cak` in hand (532.8 MB), **unextracted**; props 2511 + 6312 catalogued | CAK → GLB; entry interval from `MatchCreatorTables.jsfb` (`EntranceInterval` — do not pick by feel); pod doors + timed entry + 6-man live play after multi-man lands | VM-only (extract); build-only pod state machine |
| OG Elimination Chamber zip | **Dead — Drive 404, 1,652 B HTML, confirmed dead twice** | **Do not re-attempt.** Rev pack + props are the live sources | Closed |
| Steel cage (classic) | No separate file; stock in bakedfiles, extraction pending | Extract stock cage from bakedfiles; fallback CLASSIC STEEL CAGE MOD V2 (not pulled) | VM-only (extract) |
| TLC | `.cak` in hand (149 MB), **unextracted**; `.propsprofile` placement rows already readable | CAK → GLB; reuse `.propsprofile` placements; live ladder-climb/grab + table-break win checks are build-only | VM-only (extract) |
| MITB | Ladder match type + rules registry-only (values pending A1); briefcase designer files undecoded (`MITB_PresetBriefcaseThumbnails.jsfb` 112 B + `MITB_MrMoneySettings.jsfb` 84 B, bf01); cash-in values in Universe files, undecoded; briefcase geometry in bf01/02/03 belt geometry (2.3 GB), not extracted — **extract, do not model a briefcase** | Decode A1 tables → holder persistence + cash-in flow (Bannon-original state) → live ladder-climb/grab win check once multi-man live play exists | VM-only (decode/extract); build-only flow after A1 |
| DUST Weapons Pack / Mega batch | Not in hand; Patreon free attachment behind login / Mega-blocked | Browser fetch (Patreon login — parent to arrange) / Mega client on VM; hammer + grenade have no stock equivalent; table/ladder are stock (extract anyway) | Blocked (browser login / Mega client) |

### 2f. Textures / characters

| Item | Below-2K state | Source-first next step | Class |
|---|---|---|---|
| 936-charId model audit | **Wave 1 (#358) + Wave 2 (#385) MERGED** into web-upgrade; 247 slots "SDB name join" in #385 needs verification (join table vs partial crack — §1 Item 3) | Verify #385; sync web-upgrade → main | Verify doable here (read-only); sync needs merge |
| 80 stock character GLBs texturing | Open PRs #358–367 cited as the texturing queue; only #358/#385 verified this lane | Re-check #359–367 status live before citing; per-batch `skinqa` + viewer | Not re-verified this lane |
| 2K26 stock attires (30,084–103,798 tris each) | Partly live — 2K bodies play via `BANNON_K26`, but only the chop | `decimate_rigs.cjs --target 18000` + skinqa + validate; 16-influence re-conversion wave (only Cody, Punk, AJ, Flair re-converted; body mean 2.3%, jacket 7.7%, max 34%) + twist-helper driver for `H_*_tw*` joints; Toxin-vs-Locomotive probe + `phone_play` (fighters+ref target 54k tris) | Decimate/validate doable here + VM phone proof |
| 2K19 models | Open PR #121 (converted GLBs), not merged | Same decimation/skinqa path; viewer + live match | Blocked (open PR) |
| Commentary desk | **#371 MERGED but broken on arrival** — field-name mismatch, GLBs never loaded; fix open as **#387** | Merge #387; phone-farm probe: desk visible in a match + suit-switch screenshots | Merge after review; probe VM-only |
| Branding images | **97/340 done** (rate limit cleared for now — a parallel lane did the resize pass: 26 keepers resized, 4 re-makes at exact target px, PIL-verified); 67 re-makes + 243 missing surfaces remain; STICKUP was 1/20, its apron-side now re-made | Generate in batches of 4, target px in every prompt, PIL-verify before counting done; do not regenerate the 97 on disk; 17 registry aprons at 1024×128 vs ruled 1024×256 — re-make at 1024×256 or file a correction with a cited source (do NOT stretch) | Generation doable here |
| Announce-table real-world size | **Bannon UE slot default 240×75×76 cm — NOT a 2K26 mesh measurement.** True 2K26 mesh still pending (`0006_Announcer_Table.mcd` 534,088 B + `0007_Announcer_Table_Cover` 112,928 B, both in bakedfile01) | VM: extract bf01 (Aurora) → `tools/mcd2glb/mcd.py` → `measure_glb.py`; decode PropConfig `.jsfb`; read cover DDS headers; grep 88 PropsSets for Prop 6/7 placements. Until then quote 240×75×76 as "Bannon UE slot default" only | VM-only |
| Reskin pipeline | Exists (`src/data/arena_reskin.ts`, logo registry v1.0.0, 73 slots) but target list covers 6 arenas, not 17 brands; boot arena `RAW_2K` → BUC is top priority; no WWE/AAA/IMPACT branding ships | Extend reskin target list to 17 brands; correct rebrand file §5 (floor/wall art exists for 6 brands — BUC, BANNON, AWE, SHINOBI, STICKUP, LUCHA — not 3; fixed in the parallel lane) | Doable here |

### 2g. UI / systems (28 systems — 12 at score 1, 0 at 2, 16 at 0)

| Item | Below-2K state | Source-first next step | Class |
|---|---|---|---|
| Create-A-Show (9 sections) | Editor mirrors all 9 sections; no real 2K26 show data file in hand; `.showprofile` Bannon-defined (19 fields) | A1 decode → extract `CreateShow/` (42 files) + screen files → append brick → merge React `ShowCreator.tsx` (6 sections, #170 merged) into one editor | VM-only (extract/decode); append VM-only |
| Universe (167 story actions) | Registry + brick; `UniverseData.jsfb` 238 KB + `Subtitle_Universe.jsfb` 118 KB missing | A1 decode → wire values into `BANNON_UNIVERSE`; extract+decode subtitles | VM-only |
| Universe Wizard / Draft / Watch Show | 0 — none in Bannon | Build Bannon-original on 2K26 structure after UniverseData decode (Draft: max 8 drafted/playthrough) | Build-only here after A1 |
| Promos / MyGM / MyRISE / Showcase / MyFACTION / Tournament / Performance Center / Jukebox / Championships+MITB / Match types | All score 1 (structure/registry wired, values missing — see `bannon-gap-2k26.md` §2a rows 6–19 for per-system missing files) | A1 decodes (stars/DCGs, MatchCreatorTables, TeamsTable) + Sdb for names + bf01/02/03 extraction for belt art (2.3 GB) → wire each into its brick → playable proof | VM-only (decode/extract); Sdb blocked (encryption; check sibling lane first) |
| The Island / Orion (808 files) | 408 `.jsfb` decoded (registries 12/12, OrionRewards 861 rows); quest `Story_*.jsfb` NO SOURCE; Sdb blocked; ranks/towers/events/badges NO SOURCE | Append Island brick (Item 1); Sdb first; pull NO SOURCE files (`Story_*.jsfb` ×16, `QuestStoryLines.jsfb`, Ranks/Prestige/XP, TowerMode, Events, Badges/Boosts/ModsAndStips, `Subtitle_Orion.jsfb`) | VM-only; blocked (Sdb) |
| GhostWriter (22 files) | 0 — missing entirely; highest value for God Within story work | Extract + decode first (small); rebuild Bannon equivalent on documented structure ONLY if extraction fails | VM-only (extract); build-only fallback here |
| Cutscene engine (12,728 files) / Highlight Reel (189) / MyStats / Director / Post effects / Hide-culling / Tutorials | Refs wired or missing; contents not extracted | Extract assembly/reel contents; `MyStats_Database.db` 139 KB; `director2_wwe.iff` 1.78 MB; bf01 post effects; HideCtrlData 6.8 MB; `TutorialModes.jsfb` + FTUE subtitles | VM-only (extract; disk-gated) |
| String DBs (12 + 6 Orion `.sdb`) | 12 extracted, **0 decoded — encrypted** (whole-file outer layer); unlocks move names (5,596 TBD + 887 unnamed), belt names, all UI strings, entrance motion names, Island dialogue words | Check sibling SDB lane first; verify #385's 247-slot join; else crack outer layer of owner's own files or find community-decrypted copy | Blocked (encryption; sibling lane) |
| Menus / UI (8,073 paths, 83 screens) | Catalogued, not extracted; only parsed UI file is `CAS_Screens.jsfb` (159,872 B, 199 entries, 332 strings); main menu 48 tiles, Bannon maps 31 (PR #170); HUD is 2K26 two-meter layout mapped onto 1 momentum + 3-stock `_finBank`, 1v1 shape only | Extract per screen (MainMenu, MatchCreator, PauseMenu, results/replay, Options, HUD layouts per match type first); wire stored-only Options rows to real consumers first; second engine meter (5 sigs + 5 finishers, independent) is build-only — HUD2K layout already waits for it | VM-only (extract); wire/meter build-only here |
| Shows per promotion | 7 weekly shows defined (Book 5 verbatim names), **0 shipped**; other 10 brands' weekly show names do not exist in the repo | Ship one `.showprofile` (19 fields) + arena + reskin plan per show, proven by RUN SHOW + SIM SHOW; other 10 are **owner-gated** (names) | Build here after append; names owner decision |
| Community Creations / Online | 0 — live-service parts not replicable by design | Pull category/config data offline only; Bannon offline equivalents (localStorage saves) | Doable here (offline tables) |

## 3. What changed in parallel lanes (do not duplicate — recorded from `bannon-finish-here.md`, read this lane)

- **PR #389** — rings N-sided wiring, OPEN, branch `muse/rings-nsided-wiring`, commit `0ca9b326`, 13 text files, verified against head `3e65f2ab` (dry-run + apply clean, `py_compile`/`node --check` clean). GLB push still owed (VM).
- **13 weapon GLBs converted** — `~/workspace/bannon-weapons-glb/glb/` (20,543,216 B) + `INVENTORY.md`; casket duplicate-name defect found and fixed locally (see §2e).
- **Branding resize pass done + 4 re-makes** (STICKUP apron-side, RISING logo, BUC + MAPLE mat-centres, exact target px, PIL-verified); rebrand file §2.3 corrected (6 brands with floor/wall, not 3). 67 re-makes + 243 missing surfaces remain.
- **Actual-arenas artifact handoff packaged** — `~/workspace/bannon-rings-6-8/artifact-handoff-actual-arenas.md` (7 GLBs, 14 renders); builder owns the page.
- **Hex-scale options recomputed** for the owner (×1.75 works in practice, ×1.20 works only on the Face Club ring, shrink rect −25.5%) — see `bannon-finish-here.md` §5.

## 4. Blockers (do not work around silently)

- **No VM checkout / no git auth here** — blocks the append run, A1 decodes, `phone_play` census, CAK extraction, GLB/TNA pushes. The owner's go-ahead covers the execution-risk check; it does not create a checkout. A VM lane (or the parent arranging one) is the next step for Items 1, 2, 5.
- **Main behind web-upgrade** — ~20 merges (including all of A2) exist only in `muse/web-upgrade`. The append + main sync must be sequenced (Item 1).
- **CI / Pages** — down for billing / frozen at run #213 (2026-10-14), `dist/` empty since 2026-10-08; not re-verified this lane. Merging to main does not currently update the Pages PWA. Testable surface is the hosted VM build. Owner-gated fix: make the repo public (free runners) or set up a self-hosted runner.
- **Sdb encryption** — blocks all names and Island dialogue until the sibling lane's result lands or a community-decrypted copy is found.
- **Steam login** — prowrestlingmods.io browser task still waiting on the owner's Steam login — only for future mod pulls; all 9 previously-failed packs have now landed as real archives.
- **Owner decisions still open (do not guess):** weekly show names for the 10 brands without one; BANNON + SHINOBI six-sided (proposed) and the RISING/IRONDOJO artifact discrepancy; hex scale; cage fence 2.40 m vs 1.753 m; one vs two staircases; Chamber → OCTAGON or BUC; Face Club → SHINOBI or keep; WM split AWE vs HOLLYWOOD; JCW → NETFED, GM Construct → PROVING, Nuketown → SANDLOT (proposals); 6 canon companies' names/palettes; Showcase canon subject; MyTAG/Ranked/Ringside Pass online-vs-local; ragdoll dial A vs B; escape system — pick exactly one; the abandoned game's name (still empty — Bannon Arcade is NOT abandoned, it is live); repo public vs self-hosted runner; ChucketCharls64 $5/mo; Cascadeur $96/yr; CPW $14.99 Steam.

## 5. Next batch ready to execute (in order — do not skip ahead)

1. **A1 — Tier 0 bf02 decodes, on the VM** (Item 2 run sheet — everything needed is in §1 Item 2).
2. **A2 follow-ups — merge #387 → #389 (after GLB push) → #388 → #198**, then animation seam #148 → #130 → #147 (Item 3).
3. **A3 — The append** (Item 1 run sheet) + deploy-tree fix (Item 4) + fresh `phone_play` census (Item 5). First batch that moves live % off 0%.
4. **A4 — Show-creator merge + 7 weekly shows**, then Universe / Island / remaining modes (handoff §4), then the expanded-scope rows in §2 in source-first order (2K26 extract → other games → build-only-if-absent).
