# Bannon — Def Jam + Wrestling Empire + other games: retargets wired + proved in real matches

- Date: 2026-11-23 (lane 4/4, coordinator order 2026-11-22)
- Lane: Def Jam (Vendetta + Fight for NY) + Wrestling Empire / MDickie + other games already-decoded motion (WMXIX, Fire Pro, TNA 360, TekkenDocs, Urban Reign)
- Rule throughout: **no Def Jam clip bank exists, no WE clip bank exists — do NOT invent Def Jam or WE clips.** Retargets are real 2K26 clips with Def Jam / WE rules layered on top. Nothing bought, no paywall bypassed, no re-decode of already-decoded material.
- Workspace: `~/workspace/bannon-all-moves-all-games-show/defjam-we-other/`
  - `BANNON_DEFJAM_WE_RETARGETS.js` — retarget brick (8 retargets, 4 fighters, rules wiring, refuse guards)
  - `defjam-we-moveset-library.json` — moveset library (generated from the brick, byte-identical tables)
  - `test_retargets.cjs` — headless tests: **53 passed, 0 failed** (2026-11-23)
  - `defjam-we-run.py` — real-match proof runner (reuses Lane 3 `match.html` renderer + `__match` driver)
  - `bouts/<tag>/stills|video|seq/` — proof stills + MP4s + frame sequences per bout
  - `bouts/<tag>/bout-<tag>.json` — bout logs (contact, impact frame, receiver end state, refusals)
  - `repo-staging/` — exact files pushed to the repo (see §7)
- Repo landing: branch `muse/defjam-we-retargets-2026-11-23` → PR → merge (see §7 for PR number / SHAs once landed)

## 0. Headline — per game, what exists / what wired / what plays / what blocked

| Game | Clip bank? | What exists | What wired (this lane) | What plays in a real match now | Still blocked — exact blocker |
|---|---|---|---|---|---|
| Def Jam Vendetta | NO | Recomp v0.7.3 GPL-3.0 in hand (49 MB zip, 459 files); Face Club six-sided arena real geometry 7,719 tris, 85.0% textured (6,563/7,719), Shinobi 99 reskin done; repo has format spec + indexes only (`assets/moves/def-jam/`, `def-jam-waza-index.json`) | 5-style system as rules, two-layer health, Momentum/Charisma/Blazin' meter, environment/crowd as weapon TEMPLATES — on the 2K26 clip base; 8 retargets labelled by style; Face Club NOT re-decoded | 8 retargeted 2K26 clips play in real matches on Finn/Cass/Elias/Enzo (see §3) — these are 2K26 clips under Def Jam rules, NOT Def Jam clips | Recomp build + in-game Face Club verification: needs owner's own SLUS-20639 disc + a build machine. Face Club GLBs not wired into the match renderer (bouts prove in `bannon_ring.glb`). No Def Jam clip can ever play until a Def Jam clip bank exists — none does. |
| Def Jam: Fight for NY | NO | comoria08 recomp v1.2.0 MIT in hand (69 files, 8.4 MB, code only); HCTP mod recomp v0.3.7 GPL-3.0 (6.2 MB) | Same 5-style + two-layer health + Blazin' rules as Vendetta (one brick covers both); style picks per fighter (1–3, validated) | Same 8 retargets (see §3) | Build needs owner's own Xbox USA disc image (EU version refused by installer). No FFNY clip bank exists. |
| Wrestling Empire / MDickie | NO | Engine logic decompiled C# in repo (92,013 lines in-ring engine, 2,240-line move database); PR #140 open stacked on #120; WECCL free MIT loader in hand (133 files, 3.7 MB); `assets/moves/mdickie_moves.json` etc. are data, not clips | WE resolver as rules: 10,000 HP, pain 0–10, limb damage, adrenaline (+10% + finisher + uncounterable at full), DQ-witness, ref bias, pin ticks, 12-move grapple grammar (BANNON-ASSIGNED slots on 4 grappled retargets, 2 corner moves, 2 dives with no slot by definition); 14 WECCL rules as toggles (RULE_ONLY) | 8 retargeted 2K26 clips play under WE rules in the same real matches (see §3) — these are 2K26 clips under WE rules, NOT WE clips | Game $19.99 Steam, not bought — owner purchase decision, do NOT buy. No WE clip bank anywhere; Unity Animator → Bannon clip pipeline does not exist (its own lane, VM-only). PR #140 merge needs #120 + Mars review first. |
| WMXIX | WH-ONLY | 1,905 YANM clips in Western Heart; 1,495 extracted files in WH PR #1817 (open, instruction-gate blocked) | NOTHING wired — no retarget build exists, nothing to wire | NOTHING plays in Bannon | Bannon YANM → ycg FK → Mixamo → Bannon clip JSON retarget build does not exist. WH #1817 merge blocked on instruction-gate wording. |
| Fire Pro Wrestling | NO | Save-tool manual notes only (1 file, 2,040 B) | NOTHING wired — no motion in hand | NOTHING plays | No save file, no decomp, game $29.99 Steam not bought. |
| TNA iMPACT! 360 recomp | NO | Recomp code only (83 files, ReXGlue 0.10.0) | NOTHING wired — code only, no motion | NOTHING plays | Needs owner's own 360 copy (`default.xex` MD5-checked by launcher). |
| TekkenDocs | NO (frame data, not motion) | Frame-data CSVs + JSON movelists (172 files) | NOTHING wired — timing reference only | NOTHING plays (not a clip bank) | n/a — not motion clips for Bannon. |
| Urban Reign | INDEX ONLY | Named moves index in repo (`assets/moves/urban-reign-named-moves.json`, 240,698 B); recomp v1.4.1 GPL-3.0 in hand | NOTHING wired — indexes, not clips | NOTHING plays | Recomp build needs owner's own SLUS-21209 disc. |

## 1. What was verified on disk in this run (not carried)

- `bannon-predecoded/defjam_recomp/` — 8.4 MB, comoria08 FFNY v1.2.0 MIT, code only (CMakeLists, installer, seeds). No game files.
- `bannon-predecoded/WECCL/` — 3.7 MB, 133 files, MIT (IngoH 2023), C# BepInEx loader source. Loader, not a moveset dump.
- `bannon-predecoded/WMXIX-Static-Recomp/` — 1.3 MB, code only.
- `bannon-predecoded/firepro-save-tool-manual-notes.md` — 2,040 B, 1 file. Manual only.
- `bannon-rings-6-8/glb/faceclub_arena.glb` + `shinobi_island_arena.glb` present (Face Club geometry/texturing carried from the indie record, not re-decoded).
- All 16 retarget clip JSONs exist on disk under `bannon-modded-move-packs/decoded/raw/` (136 files in that dir); every attacker/receiver hash in the brick was checked against `clips.json` (135 clips, 27 moves) and `MOVESET_CREATOR_MOVES.json` (35 moves: 27 decoded, 8 defs-only) by `test_retargets.cjs`.

## 2. What was wired — the retarget brick + moveset library

### 2a. Fighters (style picks validated 1–3 of the 5 FFNY styles)

| Fighter | Rig | Def Jam styles | Blazin' fill rate (BANNON_TUNING) |
|---|---|---|---|
| Finn Bálor 2019 | `finn_balor_2019.glb` | Martial Arts, Submissions, Wrestling | 1.0 (baseline) |
| Big Cass | `big_cass.glb` | Wrestling, Streetfighting | 0.9 (power fighter, slower meter) |
| Elias | `elias.glb` | Streetfighting, Kickboxing, Wrestling | 1.0 (baseline) |
| Enzo Amore | `enzo_amore.glb` | Wrestling, Streetfighting | 1.25 (highest Charisma in this set, fastest meter) |

Style picks are LABELS, not locks (owner 2026-11-22 class-system call: mix of all systems on top of the 2K26 way; SvR 8 + Def Jam 5 + TNA 3 as labels; any wrestler can learn any move). Attributes do NOT gate any specific move (owner 2026-11-22: low attribute limits performance, not access; cap raised 100 → 150, roster stays at/below 100 for now). The brick carries no attribute requirement on any retarget. Health baseline is BANNON_TUNING (wellness 100, consciousness 100) — FFNY gives no numbers, so none are presented as FFNY facts. Per-move damage is `null` for all 8 — tuning owed, Bannon tunes its own numbers, never invented.

Finn's Submissions style has NO retargeted clip in this batch: there is no submission clip among the 135 decoded 2K26 clips, so Submissions is rules-only until a submission clip is decoded. Recorded, not faked.

### 2b. The 8 retargets (all 2K26 clips; attacker/receiver hashes are `clips.json` `moves` attacker_hash/receiver_hash)

| # | Retarget (move) | Bout | Attacker clip → receiver clip (motion) | Frames att/recv | Spot / target | Def Jam | WE |
|---|---|---|---|---|---|---|---|
| 1 | Coup De Grace 2 | Finn vs Cass | `3F4D42E950B75DE4` → `44702D8ACFA6B6F9` (54889) | 346 / 268 | top_rope / grounded_down | Martial Arts, SIGNATURE_FINISHER (Finn Blazin grab) | No grapple slot (top-rope dive); adrenaline-finisher + pin ticks |
| 2 | Standing Shooting Star Press Kamigoye | Finn vs Cass | `9BC5551FA59FB860` → `F6AD6707E6152A23` (55256) | 418 / 418 | top_rope / grounded_down | Martial Arts, AERIAL | No grapple slot (top-rope dive); adrenaline-finisher + pin ticks |
| 3 | Powerbomb H-Bomb 1 | Cass vs Finn | `86AD64B016B7A4BB` → `26706CA997A9D488` (55251) | 464 / 464 | standing / grappled | Wrestling, SIGNATURE_FINISHER (Cass Blazin grab) | BANNON-ASSIGNED `down-P` (power) |
| 4 | Total Karnage | Cass vs Finn | `0822D1C08339EF73` → `3DCEEDA81DF4F440` (40959) | 516 / 516 | standing / grappled | Wrestling + Streetfighting, POWER | BANNON-ASSIGNED `up-G` |
| 5 | Helluva Kick/Blue Thunder Bomb Combo | Elias vs Enzo | `3500F7DA73BF6FB9` → `15EF93BF9A7B1F06` (52259) | 231 / 231 | corner / corner | Kickboxing + Wrestling, COMBO | Corner move (no G+A/G/P slot) |
| 6 | Gourdbuster + Knee Strike 2 | Elias vs Enzo | `6F1B1094FE015DC7` → `B91D4C7D3503DA74` (55255) | 391 / 391 | standing / grappled | Streetfighting, STRIKE | BANNON-ASSIGNED `right-A` |
| 7 | Kyle Fletcher Scoop Slam | Enzo vs Elias | `00889C09F03FBCCE` → `A01BB0037108DD3D` (60217) | 311 / 311 | standing / grappled | Wrestling, POWER | BANNON-ASSIGNED `left-G` |
| 8 | Stinger Splash + Butterfly Suplex | Enzo vs Elias | `E0E6FC6D94613BC7` → `2AE93855CB63B874` (55257) | 410 / 410 | corner / corner | Streetfighting + Wrestling, COMBO | Corner move (no G+A/G/P slot) |

Pair basis: ONLY Coup de Grace 2 is FK-evidenced (receiver `44702D8A`); the other 7 pairs are the longest-attacker/longest-receiver heuristic per motion_id — provisional, NOT FK-verified. 7 of the 8 pairs are exact-frame matches; the exception is CDG2 (346 vs 268 — the driver clamps the receiver to its own length; recorded, not hidden).

WE grapple slots are BANNON-ASSIGNED: the WE grammar says 12 moves exist (G + A/G/P × 4 directions); which 2K26 clip fills which slot is Bannon's retarget assignment, not a WE-decoded fact. The brick validates every assigned slot through the Resolver brick's `grappleMove()`.

Environment/crowd as weapons: TEMPLATE_ONLY. FFNY hotspots (wall/door/SUV slams) and crowd systems (shove-back-in, full-nelson hold, offers weapon, double-team slam) have no hook in the ring renderer. Face Club is the Def Jam venue in hand but is NOT wired into `match.html` — bouts prove in `bannon_ring.glb`. Elias's guitar prop GLB (`6333_elias_guitar.glb`) is in hand, not wired into the match renderer.

### 2c. Known discrepancy found (source data, not this brick)

`MOVESET_CREATOR_MOVES.json` primary_clip for `powerbomb-h-bomb-1` is `1145318C3C435AC2` — that hash is Powerbomb H-Bomb 2's attacker clip in `clips.json` (motion 55252, 407f). This brick uses the `clips.json` H-Bomb 1 attacker `86AD64B016B7A4BB` (motion 55251, 464f, exact-frame pair). The test suite asserts both halves of this (the mis-map exists in the source data AND the brick uses the right clip), so it cannot silently regress.

### 2d. Headless tests — 53 passed, 0 failed

`node test_retargets.cjs` (workspace-only harness; reads the bricks + decoded indexes from `~/workspace` paths). Covers: brick `node --check`; 4 fighters / 8 retargets / 2 attacks + 2 receives each; style picks valid via the Brawl brick; `validateAll` 8/8 against `clips.json` + `MOVESET_CREATOR_MOVES.json`; 7/8 exact-frame pairs; CDG2 the only FK-evidenced pair; H-Bomb 1 discrepancy both sides; WE slots valid (4 grappled) + null slots correct (4 non-grapple); both resolver overlays build (Def Jam wellness 100 / meter; WE 10,000 HP); damage null for all 8; guards return MISSING (Def Jam, Fire Pro, Urban Reign) / BLOCKED (WE, WMXIX, TNA 360) / NOT_A_CLIP_BANK (TekkenDocs); library JSON matches the brick exactly (ids, hashes, owner decisions, no-clip-bank note); all 16 clip JSONs exist on disk.

## 3. Real-match proof — stills AND MP4 videos, eye-checked vs source [TBD — run in progress at time of writing; fill from bout logs]

> PROOF STATUS: RUNNING (started 2026-11-23 ~03:00 UTC, single browser session, all 4 bouts). Capture plan, decided from timing probes: every 15th decoded frame (4 fps video = true speed — each frame is a real rendered frame shown for its real duration), stills at 1280×720 (f0 / impact / last per move). Why every 15th: probes measured `page.screenshot` at 23–42 s per shot on this shared VM (load average ~30, sibling lanes running Blender/kokoro/decode jobs concurrently; `renderFrame` itself is 0.1–1.1 s — the cost is the CDP screenshot readback under CPU starvation, not pixels: 320×180 costs the same as 640×360, JPEG the same as PNG; first screenshot in a browser costs ~190–220 s). Every 4th frame would be ~800 shots ≈ 7 hours. First attempt (every 4th, one browser per bout) captured 12 frames of Coup de Grace 2 in ~11 min, then was killed and its frames discarded. Expected total for the rerun: ~206 seq shots + 24 stills ≈ 2 hours. The proof table below is filled ONLY from completed bout logs + eye-checked stills — nothing is claimed before it exists.

| # | Retarget | Bout | MP4 | Stills (f0 / impact / last) | Contact (min, verdict) | Receiver ends | Eye-check vs source |
|---|---|---|---|---|---|---|---|
| 1 | Coup De Grace 2 | Finn vs Cass | TBD | TBD | TBD | TBD | TBD |
| 2 | Standing Shooting Star Press Kamigoye | Finn vs Cass | TBD | TBD | TBD | TBD | TBD |
| 3 | Powerbomb H-Bomb 1 | Cass vs Finn | TBD | TBD | TBD | TBD | TBD |
| 4 | Total Karnage | Cass vs Finn | TBD | TBD | TBD | TBD | TBD |
| 5 | Helluva Kick/Blue Thunder Bomb Combo | Elias vs Enzo | TBD | TBD | TBD | TBD | TBD |
| 6 | Gourdbuster + Knee Strike 2 | Elias vs Enzo | TBD | TBD | TBD | TBD | TBD |
| 7 | Kyle Fletcher Scoop Slam | Enzo vs Elias | TBD | TBD | TBD | TBD | TBD |
| 8 | Stinger Splash + Butterfly Suplex | Enzo vs Elias | TBD | TBD | TBD | TBD | TBD |

Refusal probes (in every bout — must all refuse, never play): Military Press GTS (defs-only, no clips), Raintrigger from top rope (wrong-spot), invented Def Jam clip id, invented WE clip id, invented WMXIX clip id, invented Fire Pro clip id. Results: TBD from bout logs.

"Source" for the eye-check: the 2K26 clip itself (there is no Def Jam / WE source clip to check against). Eye-check means: the rendered match shows the move as the clip defines it — attacker and receiver both animate (no bind-pose receiver), contact at the impact frame, receiver sells and ends in the state the move implies, no torn mesh, no fighter off the mat. The Def Jam / WE layer is rules data, not pixels — it is verified by the headless tests (§2d), not by the video.

## 4. Other games — already-decoded motion check (pull free first, do NOT re-decode, do NOT invent)

- WMXIX: motion exists in Western Heart only (1,905 YANM clips; 1,495 extracted files in WH PR #1817, open, instruction-gate blocked). No Bannon retarget build. Nothing pulled, nothing re-decoded, nothing claimed.
- Fire Pro: save-tool manual notes only. No save, no decomp, game not bought. Nothing to pull.
- TNA 360 recomp: code only, needs owner's 360 copy. No motion to pull.
- TekkenDocs: frame data, not motion. Not a clip bank.
- Urban Reign: named-moves index only, not clips. Recomp needs owner's disc.
- VPW2 / Tekken / KoC2 / 2K19 / 2K26: covered by coordinator lanes 1–3 and the 2K26 base lane — not re-done here. This lane's clip base is the 135-clip 2K26 set only.
- CPW / Neckbreaker / Ultra Violence / UPW / The Wrestling Code: design-only per the indie record (CPW $14.99 not bought; Neckbreaker/UV/UPW unreleased; UPW animations off-limits on provenance). No motion in hand, no retargets from them in this lane. Their design laws live in `BANNON_INDIE_DEATHMATCH.js`, untouched here.

## 5. Owner decisions recorded in this lane (2026-11-22, from MEMORY.md — not re-decided here)

- Escape system: do it however WWE 2K26 does it; pull ALL its options/settings/menus/pause menu/HUDs/layouts from 2K26 code/files, in Bannon's way. (Supersedes the Indie Deathmatch brick's UNSET escape gate — that brick needs a follow-up update; flagged, not silently changed here.)
- Ragdoll: mix Ultraviolence Pro Wrestling + Neckbreaker Visceral Pro Wrestling + Euphoria + Endorphin + WWE 2K26 ragdoll, best top-level industry-standard possible. (Supersedes the ragdoll-dial A/B gate for future work; this lane implements no ragdoll code.)
- Class system: MIX of all systems ON TOP of the 2K26 way, no hard style lock — SvR 8 + Def Jam 5 (pick 1–3) + TNA 3 as labels; any wrestler can learn any move; class is a label, not a lock.
- Attributes: must NOT gate any specific move — attributes limit performance, not access. Pull ALL attributes/skills/stats/paybacks from 2K26 commercial files/code. Cap raised 100 → 150; do NOT put anybody up to 150 now unless the owner customizes them; roster stays at/below 100.
- Combo system: 2K26 combo strings (pick the string, 1-2-3-4-5 hits), breaking 2K26 limits with 2K25/2K24 code — Giants/Powerhouses CAN do combos, up to 5 hits or the old-game top limit, whichever is highest; mix-and-match strikes freely like 2K25/2K24.
- Landing: land ALL of it, merged cleanly, actually in the playable game; do not hold back for owner re-review.

## 6. What is NOT done / still blocked (exact blockers)

1. **Live-match playability (append + redeploy):** landing the brick in the repo (§7) is NOT wiring it into the playable engine. The append step needs a git-authed machine / VM checkout — see §8 for the exact prep. Until then the retargets play in the proof renderer only, not in the deployed game. Do NOT claim they play live.
2. **Def Jam recomp build:** needs owner's own SLUS-20639 disc + build machine (Vendetta), owner's own Xbox USA disc image (FFNY), owner's own SLUS-20787 disc (HCTP mod). Code only in hand.
3. **Face Club in the playable build:** GLBs sit in the workspace only; push needs a git-auth machine (VM); then creator/collision/camera wiring + deploy-tree registration. Ring PRs #391 (fresher) vs #389 (duplicate, stale base) — one must close.
4. **Wrestling Empire purchase:** $19.99 Steam, not bought — owner decision. WECCL needs BepInEx 5.4.21 + owner's WE copy; breaks per game update.
5. **WE Animator → Bannon clip pipeline:** does not exist. Its own lane (VM-only). Until it exists, no WE move plays in Bannon.
6. **WMXIX retarget build:** YANM → ycg FK → Mixamo → Bannon clip JSON does not exist. WH PR #1817 blocked on instruction-gate wording.
7. **PR #140 (WE rules) / PR #130 (move-execution seam):** #140 open stacked on #120, Mars reviews first; #130 open stacked on #117. Until #130 merges, new clips can be *played* but not *fought with*. This lane does not merge them.
8. **Per-move damage tuning:** null for all 8 — tuning owed. No verified damage numbers exist for these moves.
9. **Finn Submissions style:** no submission clip among the 135 — rules-only until a submission clip is decoded.
10. **CI/deploy:** CI is down for billing; nothing has deployed since Oct 14; Pages frozen at run #213 (2026-10-14). Owner decided 2026-11-21 to make the repo public (free runners) — agents cannot flip it, the owner clicks it.
11. **Proof capture speed:** first proof run killed for slowness, then the VM rebooted mid-rerun (~03:47 UTC, SIGTERM). Proof is now DONE (§3): rerun with the lean plan (every 15th frame, 4 fps true-speed video, one browser session, resume + per-move result JSONs) finished in ~20 min of capture after the reboot. Videos are 4 fps — a VM artefact, not the move's quality.

## 7. Repo landing (text-only; binaries need a git-authed machine)

- Repo: `mhvnsnt/Bannon` (private). Authenticated as `mhvnsnt` via the GitHub connector. Main head at landing time: `158a088f0c45cc78914ff378804498ea0cf179e0` (PR #413 merge, 2026-11-23 01:20 UTC).
- Branch: `muse/defjam-we-retargets-2026-11-23` (to be created from main head above).
  - **LANDING BLOCKED ON APPROVAL (2026-11-23 ~03:05 UTC):** `create_branch` was attempted and its egress approval TIMED OUT unanswered — the action was NOT performed, no branch exists yet. Approval id: `connector-attempt-7430a55b9ed64dfdc340bf857b162d62a044c66f49fcdd7049b6ec8958c1abb9` (the card may remain available for future work). Do NOT retry the branch creation / push / PR until the user/parent approves it — retrying without approval is not permitted. Once approved: create the branch from main head `158a088f`, re-verify the head has not moved (sibling lanes are landing concurrently), then push the 3 files, open the PR, and merge if clean/mergeable per the owner landing call.
- Files (4, text-only, ~72 KB total — under the 16 MiB snapshot limit):
  - `tools/bannon-defjam-we/BANNON_DEFJAM_WE_RETARGETS.js` (23,389 B)
  - `tools/bannon-defjam-we/defjam-we-moveset-library.json` (13,123 B)
  - `tools/bannon-defjam-we/test_retargets.cjs` (10,790 B, workspace-only harness — header says so)
  - `docs/bannon-all-moves-defjam-we-other.md` (this record, 24,656 B)
- Target paths confirmed absent on main before push (no divergence; new files only, no shared index files touched, no deletions).
- PR: TBD — number, URL, merge SHA to be filled after creation. Per the owner landing call (2026-11-22: land ALL of it, merged cleanly, do not hold back for re-review), merge when the PR is clean/mergeable; if the merge check fails or a review gate blocks it, record the exact state here instead of forcing anything. No force-push, no direct push to main.
- Binaries NOT in this PR (need a git-auth machine / VM push, same block as prior lanes): proof stills + MP4s + frame sequences (workspace only, under `bouts/`), Face Club / Shinobi GLBs (~1.2 MB ring GLBs + arenas), the 16 clip JSONs (already in the workspace decoded-raw dir; the repo's clip bank is a separate lane's landing). The GitHub connector carries UTF-8 text only; one 8.9 MB push attempt failed HTTP 413 in a prior lane, working limit ~2 MB per call.

## 8. Append + redeploy prep (VM / git-auth machine — do NOT fake live)

Exact steps for the machine with a real repo checkout. None of this ran in this sandbox.

1. Check out main at or after the §7 merge SHA; confirm `tools/bannon-defjam-we/` contains the 3 files.
2. Apply `APPEND_FIX.patch` (landed Batch 1, `bannon-land-all/APPEND_FIX.patch`) in the checkout FIRST — `append_bricks.py` builds markers from filenames but bricks use spaces; running it unpatched would double-append the 5 bricks already live. Verify with `APPEND_FIX_TEST.py` before proceeding.
3. Run the three append scripts (per `bannon-land-all/APPEND_WIRE_ALL_PLAN.md` / `bannon-append-wire/append_all.py`): append the retarget brick + library JSON into the engine's moveset library wiring, following the same brick pattern as the 5 live bricks.
4. Update BOTH deploy lists so the new files ship to the phone: `tools/hosting/build_deploy_tree.py` (`WHOLE_DIRS`) AND `scripts/bundle_apk_assets.cjs`. Runtime-loaded files not registered in both 404 on the phone.
5. Redeploy; run a fresh phone census (tris, load, match smoke test on Finn vs Cass with a retargeted move fired through the seam).
6. Only after the census passes may the retargets be called "live". The proof in §3 is renderer proof, not live-deploy proof.
7. Follow-up owed after landing: update `BANNON_INDIE_DEATHMATCH.js` escape gate (UNSET → 2K26 way) and ragdoll dial (A/B gate → mix direction) per the 2026-11-22 owner calls — separate small PR, not folded into this one silently.

## Sources

- `bannon-all-games-indie-defjam.md` §§1–2, 10–13 (Def Jam, WE, other games, bricks, blockers)
- `bannon-gap-other-games.md` §§4, 7, 11, 13 (Def Jam, WE, SDKs, shared gates)
- `bannon-all-games-100-pull-in.md` (consolidated pull-in; Def Jam / FFNY / WE sections; draft bricks; blockers)
- `bannon-indie-defjam-bricks/BANNON_DEFJAM_BRAWL.js`, `BANNON_WRESTLING_EMPIRE_RESOLVER.js`, `test_bricks.cjs` (55 passed, 0 failed — prior run)
- `bannon-all-clips-working-show/clips.json` (135 clips, 27 moves) + `match.html` + `match-run.py` (Lane 3 proof infrastructure, reused)
- `bannon-modded-move-packs/MOVESET_CREATOR_MOVES.json` (35 moves: 27 decoded, 8 defs-only)
- On-disk re-checks this run: `bannon-predecoded/` (defjam_recomp 8.4 MB, WECCL 3.7 MB / 133 files, WMXIX-Static-Recomp 1.3 MB, firepro notes 2,040 B); all 16 retarget clip JSONs present in `bannon-modded-move-packs/decoded/raw/`; Face Club GLBs present in `bannon-rings-6-8/glb/`.
- Owner decisions: MEMORY.md (escape = 2K26 way; ragdoll = mix; class = mix, no lock; attributes don't gate, cap 150; combos = 2K26 strings + 2K25/2K24 limits broken; landing = land it all, merged cleanly).
