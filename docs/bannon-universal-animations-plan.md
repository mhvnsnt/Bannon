# Bannon — universal animations plan: ALL animations, 100%, on ALL rigs, merged into the playable build

- Repo: `mhvnsnt/Bannon` (private, primary) + `mhvnsnt/western-heart` (public, home repo / source packs)
- Main tip: `eb352e4` (PR #357 merged 2026-11-22 16:45 UTC)
- Date: 2026-11-22
- Method: GitHub read tools only. No local clone, no `phone_play` run, no code changes.
- Builds on: `bannon-animations-plan.md` (2026-11-22) — chop-only to all moves, all games. That file is the base; this file does NOT redo its per-game counts where they are already measured there. It adds: the universal rig/retarget layer, the arcade-game inventory, the abandoned-game identification problem, and the 100% / all-rigs plan.
- Labels: **measured** (a repo file / PR / census), **stated** (prose in a handoff doc, no file behind it), **unknown** (searched, not found — do not invent).

## 0. Headline — where we are

**Measured:** in a live match today exactly one 2K26 clip plays as an attack — motion 4662 'Reach - Chop', 138 frames, 73 tracks, via `BANNON_K26` (PR #353, merged). The stance is frame 0 of that same chop. Everything else a fighter does is the procedural engine / physics states, not a source-game clip.

**Owner direction (2026-11-22, MEMORY):** get ALL animations 100% in, working, wired up, merged to main, on the deployable testable build — every animation from every game involved/talked about in these projects, in the abandoned arcade, and in the abandoned game — working perfectly on ALL rigs/models universally.

**What "100%" means in this plan, and what it does not mean:**
- 100% = every decoded clip that exists in the repo plays correctly on every rig it is mapped to, through the move-execution seam (#130), with paired attacker/receiver where the source game has one, and is proven in a live match + `phone_play` on the hosted build — not "every clip ever recorded in every game on earth is decoded". Decoding is bounded by the banks in hand (2K26: 4,829 clip records; 2K19: 973 clips + 285 MB packs; VPW2: 6,291 clips; Tekken: 383; KoC2: 0 decoded — see §1).
- "Perfectly on all rigs" = the universal retarget layer in §3, with a per-rig proof (rig sweep + side-by-side viewer + live match), not a claim that one clip file fits every skeleton with no mapping.

## 1. Inventory per game — decoded, landed, wired, blocker

Carried forward from `bannon-animations-plan.md` §1–§3 (measured there, not re-measured here unless noted). New rows are the arcade games (§2) and the abandoned-game candidates (§2b).

| Game / source | Decoded / landed | Wired into a live Bannon match? | Exact blocker |
|---|---|---|---|
| **WWE 2K26** | 169 decoded, 97 landed (26 motions, 71.1 MB, PR #231 merged); 932 verified moves (774 named), 4,829 clip records in 26 banks, **4,779 not yet decoded** (`selection-all-verified.json`) | Only the chop (4662) + stance (frame 0 of chop) via BANNON_K26 AUTO | Decode run on the VM (`pull-animit-*.sh`, AnimIT vendored, MIT); disk check first (bf03 was disk-gated at 5.0 GB free). Engine half of PR #352 (open, 150 baked clips) owed; #130 seam open |
| **WWE 2K19** | 973 clips in Bannon format; 279 YANM clips; move study 175 moves: FULL 3 / PARTIAL 138 / GAP 34 | Partial — 973-clip bank is sampled by the engine (`loadClipFor`, `samplePose`/`sampleBones`); YANM→Bannon retarget is the gap | #148 open (J_Hips root motion, 138→FULL); #147 viewer open; 285 MB animation packs (34 motion + 445 entrance PACs) **secured, not staged** — PAC unpacker `tools/wwe/pac_unpack.py` missing from every mhvnsnt repo; entrance-motion system does not exist yet |
| **VPW2** | 98 wrestlers, 14,118 moves, 10,765 linked, 6,291 clips (4,813 move + 1,478 system), 1,101 used by the 98 movesets, 5,190 unused; 5,291 with verified receiver (P2) clip | **No** — PR #128 open, no merge, Mars reviews first | Merge review (#128); NPY clip → Bannon clip conversion for the 1,101 used clips; retarget VPW2 skeleton → Bannon rig |
| **King of Colosseum II** | **0 decoded.** 16,660 MVS files, 8,205 distinct contents; 271 moveset slots, no move table | No | **Longest pole.** Crack the MVS bitstream: disassemble the ELF MotionBase loader (xref 0x1189B8, PS2 MIPS64) or known-plaintext attack (no candidate plaintext identified). Then crack file 01999 (2,285-byte wrestler records) to map slots → MVS → names |
| **Tekken (T3/T7/DW/MADE)** | 383 clips (230 T3 + 96 T7 + 54 DW + 3 MADE), IK + solo positioning; **PARTIAL for all 383** | Partial — registry moves wire Tekken clips to Tekken registry moves (Pantera + Yukihyo); **no clip mapped to a named Bannon library move** | Single-fighter only: receiver positioning + reaction absent. Root horizontal travel NOT in the data (converter drops root x/z in v1; lives in western-heart source pack root track). 4 name collisions get "(Tekken)" |
| **Wrestling Empire** | Engine logic decompiled, not clips: `DFOGOCNBECG` 92,013 lines / 379 methods, `MBLIOKEDHHB` move DB 2,240 lines, AI strikes 1000–1017 / kicks 1021–1025 | No (engine logic) — PR #140 open, stacked on #120 | No WE clip bank found. Wiring WE means: extract Unity Animator clips → Bannon clip JSON (new pipeline, not built), OR wire WE *rules* into Bannon's resolver. Do not claim WE moves play |
| **MDickie / Fire Pro** | **Unknown — no decoded clip count found.** Docs/specs + CPU logic, not a clip bank. PRs #103/#106/#107 are logic/specs | No (logic/specs) | Inventory first, then pick a decode path |
| **WMXIX** | Reference-only in Bannon. Source in western-heart (1,905 clips there, not re-verified here). YANM clips are hinge tracks on the ycg rig | No | Retarget build: YANM → ycg FK → Bannon Mixamo rig → Bannon clip JSON, following the proven YANM→Tekken3 v2 pipeline. That build does not exist in Bannon yet |
| **Other / shared** | Western-heart multi-source index: 25 wrestlers × 22 games, 141 appearances; canonization list 481 entries | Index only | Canonization naming walk with Mars; do not wire a game before its moves are named per Mars's rule (original names kept; same name in multiple games gets "(Game)") |

**Naming rule (Mars, 2026-11-19, measured):** pulled moves keep their original names; the same base name in multiple games gets the source game in parentheses.

### 1a. Owed work from HANDOFF_CURRENT_WORK, BANNON_K26 (measured, verbatim paraphrase)

(a) **More decoded 2K26 clips** — idle/walk/run loops + a strike/slam library. Only 97 landed; one standalone standing strike (the chop).
(b) **PAIRED moves** — attacker + receiver clips aligned per frame by the attacker's J_Opponent track (2K's grapple contract, in the data).
(c) **Engine attack timing driven by the clip (impact frame)** — "the move ends when the clip/physics says it ends".

### 1b. Dive + submission gaps (measured, HANDOFF_CURRENT_WORK)

- **Dive-clip gap:** `poseDive` is fully procedural — Frog Splash is data-only. No dive clip plays in a match.
- **Submission-clip gap:** no `poseHold` / `poseSub` — no submission clip plays in a match.
- Both gaps are in the same owed list as (a)–(c) above. A dive or submission is not "done" until a source clip (2K26 dive/slam banks, AKI dive, Tekken aerial) is decoded, retargeted, paired, and proven in a live match — not when a procedural pose is named after it.

## 2. The abandoned arcade — identified. The abandoned game — NOT identified

### 2a. "The abandoned arcade" = the Bannon Arcade / Universal Console (identified, measured)

There is no file in either repo that calls anything "the abandoned arcade" by that exact name. The closest — and only — match is the arcade that lives in this repo:

- **`arcade/` in `mhvnsnt/Bannon`** — "Grown from the Bannon Arcade (the wrestling-games arcade), now a 30-game library" (`arcade/README.md`). Branch `muse/wrestling-arcade`, merged into main 2026-11-19 (`HANDOFF_MUSE_ARCADE_PROGRESS.md`, merge evidence `docs/evidence/muse-merge-20261119/muse-wrestling-arcade.txt`).
- **Universal Console:** one place to play all of Mars's games from all consoles on his phone. Live at `http://132.145.194.139/` (Oracle VM, nginx). EmulatorJS v4.2.3, self-hosted, Mupen64Plus-Next (N64) / PCSX ReARMed (PS1). **Rule: no game files in this repo** — ROMs/ISOs live server-side only (`roms/` on the Oracle VM), never in git; each entry records SHA-1 + source.
- **Status (measured, 2026-11-19):** 13 playable in-browser, 12 desktop with guides, 5 coming soon. Speed without threads (http-only, `SharedArrayBuffer` needs https): PS1 ~55–60% of full speed, N64 mixed (VPW2 English full speed, No Mercy ~65%, WrestleMania 2000 ~65–68%). The bar is 100% for every game; https + threads is the first fix.

**The 30 arcade games (`arcade/games.json`, measured) — and what each one means for Bannon animations:**

| # | Arcade game | System | Arcade status | Bannon animation state |
|---|---|---|---|---|
| 1–4 | Virtual Pro Wrestling 2 (English Complete, English Beta 3, Freem Edition, Japanese) | N64 | playable | VPW2 pipeline — see §1. 6,291 clips, PR #128 open |
| 5–7 | WWF No Mercy, No Mercy Plus V3, No Mercy — Unlocked | N64 | playable | AKI engine, same family as VPW2. No Mercy is "the move bank Bannon is built from" (`games.json` blurb). No separate Bannon clip count found for No Mercy alone — it is inside the AKI/VPW2 work |
| 8 | WWF WrestleMania 2000 | N64 | playable | AKI. Same family as VPW2/No Mercy. No separate Bannon clip count found |
| 9 | WCW/nWo Revenge — Unlocked | N64 | playable | AKI. Same family. No separate Bannon clip count found |
| 10–11 | Virtual Pro Wrestling 64 (English v1.77 beta, Japanese) | N64 | playable | AKI, first VPW. No separate Bannon clip count found |
| 12 | Tekken 3 | PS1 | playable | Tekken pipeline — 383 clips, PARTIAL all (§1). ~36 fps in fights (speed work owed) |
| 13 | Street Fighter EX2 Plus | PS1 | playable | **No Bannon animation pipeline found.** Fighting-game clips (not wrestling) — inventory first. ~33–37 fps |
| 14 | King of Colosseum II | PS2 | desktop | KoC2 pipeline — 0 decoded, longest pole (§1) |
| 15 | TNA iMPACT! | PS2 | desktop | **No Bannon animation pipeline found.** Six-sided ring source (TNA dimensions are the reference for Bannon's own six-sided ring). Inventory first |
| 16 | WWE WrestleMania XIX | GameCube | desktop | WMXIX pipeline — reference-only in Bannon, retarget build owed (§1) |
| 17 | Urban Reign | PS2 | desktop | **No Bannon animation pipeline found.** Namco brawler — inventory first |
| 18 | Soulcalibur II | PS2 | desktop | **No Bannon animation pipeline found.** Weapon fighter — inventory first |
| 19 | Dead or Alive 4 | Xbox 360 | desktop | **No Bannon animation pipeline found.** Inventory first |
| 20 | Virtua Fighter 5 | PS3 | desktop | **No Bannon animation pipeline found.** Inventory first |
| 21 | Tekken Tag Tournament 2 | PS3 | desktop | Tekken family — source in western-heart (T7 packs); no Bannon clip count found for TTT2 alone. Inventory first |
| 22 | Toukon Retsuden | PS1 | coming_soon | Western-heart: Toukon Retsuden English work in progress (2026-11-22). No Bannon clip count found. Inventory first |
| 23 | WWF SmackDown! 2: Know Your Role | PS1 | coming_soon | **No Bannon animation pipeline found.** Yuke's arcade era — the "SmackDown! Arcade Era" in `godmode/src/components/GamestudyLibrary.tsx`. Inventory first |
| 24 | Fire Pro Wrestling (GBA) | GBA | coming_soon | Fire Pro family — see MDickie/Fire Pro row (§1). Inventory first |
| 25 | Giant Gram 2000 | Dreamcast | coming_soon | **No Bannon animation pipeline found.** Inventory first |
| 26 | Tekken 6 | PSP | coming_soon | Tekken family. Inventory first |
| 27 | Fire Pro Wrestling World | Steam | desktop | Fire Pro family — see §1. Inventory first |
| 28 | Wrestling Empire | Steam | desktop | WE pipeline — engine logic only, PR #140 (§1) |
| 29 | WWE 2K series | modern | desktop | 2K19 pipeline (§1) |
| 30 | WWE 2K26 | modern | desktop | 2K26 pipeline (§1) |

**What "animations from the abandoned arcade" means, concretely:** the arcade games are ROMs played in an emulator — their animations are native to the ROM, not Bannon clips. Pulling an arcade game's animations into Bannon means the same per-game decode/retarget work as §1, for each of the 30 games above. The 8 games with an existing Bannon pipeline (VPW2 family, No Mercy family, Tekken 3, KoC2, WMXIX, Fire Pro, Wrestling Empire, 2K19/2K26) go first. The 12 games with **no pipeline found** (SF EX2 Plus, TNA iMPACT!, Urban Reign, Soulcalibur II, DOA4, VF5, TTT2, Toukon, SmackDown 2, Fire Pro GBA, Giant Gram 2000, Tekken 6) need an inventory lane first — count what animation data exists, what format it is in, and whether a decoder exists — before any decode is scheduled. Do not schedule a game before its inventory lands.

**"Abandoned" in the arcade sense:** the arcade itself was not abandoned — it merged into main 2026-11-19 and is live. If the owner meant a *different* arcade (an older, pre-Universal-Console arcade that was abandoned), no file in either repo names one. That is an owner question, not a research gap to fill by guessing.

### 2b. "The abandoned game" — NOT identified (do not invent)

Searched both repos for "abandoned" + game names. No file names a game as "the abandoned game". The closest candidates found in the repo, with why each is only a candidate:

| Candidate | What the repo actually says | Why it is only a candidate |
|---|---|---|
| **The Wrestling Code** (Virtual Basement, UE5) | Announced Aug 2020, still TBA, no public build. Trademark **abandoned Dec 29, 2025** (second time); dev says still in development, self-funded 6-person passion project. Source: `docs/research/closest-games-neckbreaker-ultraviolence-20261119-1601/report.md` §14 | The word "abandoned" here is the *trademark*, not the game — the dev says it is still in development. No Bannon animation pipeline for it exists |
| **Ultra Pro Wrestling** (HyperFocus / Sam Vallely) | Kickstarter £61,801 (Feb 2023); **no released game, no playable demo**; Patreon still taking subscriptions; animations allegedly extracted from other companies' titles (Insider Gaming, 2026); sole programmer without version control who once deleted the whole project; team exodus Aug 2026. Source: same report §14 | "Abandoned" is an inference from the reporting, not a repo label. And the alleged extracted animations are a **do-not-copy** flag for Bannon, not a source to pull |
| **Ultra Violence** (Gackdaw) / **Neckbreaker: Visceral Pro Wrestling** (Steve Masson) | Both unreleased/TBA, design-only for Bannon (see `bannon-systems-physics-mechanics.md`) | Neither is described as abandoned anywhere in the repo |
| **The owner's own abandoned game** | No file in either repo names an owner game as abandoned | Cannot be identified from the repos. If this is what the owner meant, he has to name it |

**Gate:** do not schedule any "abandoned game" animation work until the owner names the game. The plan below covers every game that *is* identified; the abandoned game is a named slot (Phase 5, step 30) that stays empty until then.

## 3. Universal rig problem — every rig, and what "works on all rigs" needs

### 3a. Rig inventory (measured)

**Bannon canonical rig — Mixamo lineage (`docs/RIG_PIPELINE_STATUS.md`, 2026-10-05, `glb_audit.cjs` over all 76 GLBs):**

| Rig | Count | Notes |
|---|---|---|
| `mixamorig:` 58-joint | 61 GLBs | Canonical. What the repaired roster uses; `BONE_MAP_EXACT` maps it |
| `mixamorig:` 52-joint | 1 | CIPHER_rigged (+ repaired) |
| `mixamorig:` 65-joint | 1 | xbot.glb (Mixamo reference, not roster) |
| bare 49-joint | 1 | wrestler_base.glb (template, not roster) |
| bare 46-joint | 1 | EDWIN_KENNEDY_unchained (missing spineChain/clavicles) — needs Blender re-skin (`MANUAL_RECIPE.md`) |
| zero joints | 11 | Raw sources / rigready intermediates — all have repaired counterparts |

Clip library against this rig (same doc, corrected 2026-10-05): **973 JSON clips — 673 `mixamorig*` bone names** (map directly via `window.__boneOf`, prefix strip, no retargeting needed) + **298 MDickie-convention clips** (`J_*` joints, `F_*` facial, `N_*` prop/aim helpers, `Root`; `J_*` maps via the same prefix-strip; `N_*`/`F_*` safe to miss for body animation). NOT empty: CHOKESLAM 24 keys/519 bones, SUPLEX 24/607, DDT 24/712. 2 clips truly empty; 45 refs have no file (garbage like `2026-07-27` — map cleanup owed). **Bone-convention unification is DONE in the engine** — canonical = `mixamorig:` 58-joint; adapters = `__boneOf` + `__buildBoneNorm` + `BONE_MAP_EXACT` (19 rows) + `BONE_MAP` + `BONE_MAP_OVERRIDES` (for `jin`/`chunli`), all in `BANNON_v150.html`. The gap was the models, not the clip format.

**2K rig — J_ skeleton (measured, CLAUDE.md + HANDOFF.md):**
- **One template: 169/171 2K GLBs on the identical stance** (hips 1.087, head 1.776, feet 0.099 m). 166-joint rest skeleton in AnimIT (`skeleton_ref_26.json` — not vendored in Bannon).
- 158 inverted 2K skeletons repaired 2026-11-22 (XYZ → ZYX rest Euler fix, `tools/model_diag/fix_2k_euler.cjs`, validated 175/175 joints).
- BANNON_K26 frame conversion (measured by FK): `q -> (x,-y,-z,w)`, `t -> rest + (x,-y,-z)/100`. J_Opponent/J_Dock/J_anim_origin/J_Cam* skipped (2K alignment tracks). J_Root stays on the mat; J_Root horizontal travel stays with the fighter.
- **2K26 clip tracks:** 26-track = 22-joint body core + `vector` + `J_Root` + `J_anim_origin` + 1 unnamed prop/IK track; 64-track adds fingers; 73-track adds 9 more. Facial (8 tracks), camera (3), object (17–28) carry no skeleton joints.

**WMXIX rig — two rigs, not one (`docs/WMXIX-SKELETON.md`, `docs/WMXIX-YANM.md`):**
- **Mesh skeleton:** 70 bones, Bip-named, with face bones and `_s` twist bones (`src/data/wmxix-skeleton-70.ts`, `WMXIX_SKELETON_70`). Rest pose: standing, arms out, pelvis y=0, head bone y=0.695, toes y=-1.028. **Rig option / reference skeleton, not a swap-in for the engine rig.**
- **Animation rig:** `.ycg` 42 records = 8 singles + 5 L/R pairs + 8 3-chains; every record is a 1-DOF hinge with a uniform axis per group. YANM clips (29 tracks) drive ycg groups, not the 70 bones directly — 21 of 29 track hashes match ycg group hashes.

**Other source rigs (measured, `bannon-animations-plan.md` §3):**
- **YANM (2K19):** hinge tracks on the ycg rig — a different animal from Bannon's clip format. 279 YANM clips.
- **Tekken:** IK + solo positioning per clip; root x/z dropped in converter v1.
- **VPW2/AKI:** NPY clips; skeleton is the AKI N64 rig (retarget owed).
- **KoC2:** MVS bitstream undeciphered — no rig known yet. No retarget can be designed until the decode lands.
- **Wrestling Empire:** Unity Animator clips — no Bannon clip bank, no rig mapping.
- **MDickie:** `J_*` / `F_*` / `N_*` convention (298 clips in the Bannon bank already map this way).
- **Western-heart source packs:** Tekken T3/T7 packs, VPW2 (28,302 files, 13,090/13,090 verified), KoC2 (49,214 files, Spike LZSS cracked), Toukon Retsuden, WMXIX (1,905 clips). The western-heart rigs are the *source* rigs; Bannon's Mixamo 58-joint is the *target* rig for the web build, and the 2K J_ skeleton is the target for 2K bodies.

### 3b. Skinning — the two defects that break "perfect on all rigs" (measured, HANDOFF_CURRENT_WORK wave 3)

1. **Truncated skin weights:** the old converter kept **4 of up to 16 influences per vertex** and dropped the rest (body mean 2.3%, jacket mean 7.7%, max 34%) — real stretching at elbows/shoulders/jackets. Only **Cody, Punk, AJ and Flair** were re-converted with the fix. **Owed: the re-conversion wave for every other 2K GLB** (fixed converter, source `.mcd` on the VM), then `fix_2k_euler.cjs --sweep` (leaves upright files alone). A clip cannot play "perfectly" on a body whose skinning stretches at the elbow — the retarget is not the only fix; the skin is.
2. **Undriven twist/helper joints:** 2K rigs carry H_ helper joints (H_Elbow_L_tw01/tw02, H_Bicep, H_Delt, H_Quad_Jig…). 2K's runtime drives them; **Bannon leaves them at rest**, so a twisted wrist candy-wraps the forearm. **Owed: a twist-distribution driver** (UE TwistCorrective / RBF pose-driver pattern) for H_*_tw* joints.

### 3c. Two writers per bone / pose ledger (measured, HANDOFF_CURRENT_WORK wave 3)

While a 2K26 clip owned the body, J_Root sat on the mat (0.000), hips 0.91–0.96, feet 0.06–0.17 m. The instant the clip ended and the procedural retarget took the bones back, the left foot rose to 0.52–0.70 m and hips to 1.18 m — the crushed/folded body. **BANNON_K26 is the fix for 2K bodies: clip authority over procedural aim.** The same principle is owed for non-2K bodies: **one writer per bone at a time, with a pose ledger** — a clip owns the bones it drives until it releases them, and the procedural engine never aims a bone the clip owns. Without this, "works on all rigs" fails on every rig, because the failure is in the handoff, not in the clip.

### 3d. What the universal retarget layer needs (design, from the measured pieces above)

1. **One canonical target per build, with adapters — not one mega-skeleton.** Web build: Mixamo 58-joint canonical (`BONE_MAP_EXACT` + `__boneOf`). 2K bodies: J_ skeleton, played natively by BANNON_K26 (no conversion — the clip *is* in J_ space). UE build: PoseSearch/Chooser over the 2K26 clip library, PhysicsControl for active ragdoll, ContextualAnimation for paired moves (J_Opponent maps onto it). A clip is retargeted *into* a target rig, never played raw on a rig it was not mapped to.
2. **Per-source joint map, measured by FK, not by name.** The 2K26 map is already FK-measured (q/t conversion above). Each new source needs the same: rest-pose FK through its own skeleton, then a bone-by-bone map into the target (Mixamo 58 or J_), with scale (2K26 clips are in centimetres; Bannon is in metres — the `/100` in the BANNON_K26 conversion), axis permutation, and rest-pose offset. Name-matching alone is not a retarget — the 2K Euler inversion (158 skeletons) proves why.
3. **Root motion as a first-class channel.** J_Root/J_Hips travel is what makes a move *move* across the ring instead of sliding in place. 2K26 has it in the clip (root `t` is world-space root motion on the ground plane). 2K19 needs #148. Tekken needs root x/z restored from the western-heart source pack. A retarget that drops root motion is not done.
4. **Paired moves as a pair, not two singles.** Attacker + receiver aligned per frame by the attacker's J_Opponent track (2K's grapple contract). For AKI/VPW2, the receiver (P2) clips are already verified for 5,291 moves — use them. For Tekken, there is no receiver — pair from AKI P1/P2, WMXIX once identified, or authored reactions; do not ship a Tekken move as FULL with no receiver.
5. **Fingers, face, and props are separate channels.** 64/73-track 2K26 clips add fingers; facial (8-track) and object (17–28-track) clips carry no skeleton joints. The universal layer maps body first, fingers second, face/props last — and skips what a target rig does not have (a Mixamo body has no 2K finger chains; do not fail the whole clip for a missing finger track).
6. **Skinning and twist are part of the retarget, not after it.** No rig is "done" until its skin weights are 16-influence (re-conversion wave) and its twist helpers are driven. A clip proven on a stretched elbow is not proven.
7. **One writer per bone, always.** Clip authority during a clip; procedural aim only on bones the clip does not own; the pose ledger is the arbiter. This is the rule that stops the crushed/folded body on every rig.

## 4. Merge-to-main / playable-build path

### 4a. Standing rules (HANDOFF.md §4, measured)

Branch → PR → merge, always. Never push to main directly. Add-only, zero-conflict PRs, no force pushes. CHECKPOINT.md first, update after every step; the repo is the save. No-temp-storage law: nothing in `/tmp` or any wipeable location. Real-source-only: every part from the actual source code and files, wired up fully. Correct models only from Brutal Fist Grok v10 / Drive folders — never bannon-repair copies. Archive.org first for any game acquisition/teardown pull. Never kill in-progress work.

### 4b. The three playable surfaces (measured, `bannon-animations-plan.md` §4b)

1. **GitHub Pages PWA** (`.github/workflows/pages.yml`): push to `main` → assemble `_site` (`BANNON_v150.html` → `index.html`, `manifest.json`, icons, `node scripts/bundle_apk_assets.cjs` — measured 2026-11-21: 1,107 files, ~194 MB, Pages limit 1 GB), write `runtime-version.json` with the exact main commit, verify payload, deploy. This is the surface that identifies its commit.
2. **Hosted VM build** (`http://132.145.194.139/bannon/BANNON_v150.html`): the URL `phone_play.cjs --url` plays and the owner plays in the browser. Updated by the deploy tree (`tools/hosting/build_deploy_tree.py`), not by Pages.
3. **APK / OTA** (`dist/`, `scripts/bundle_apk_assets.cjs`): `dist/` has been empty since 2026-10-08; the APK/OTA build can't run (see §4c).

**Deploy-tree rule (measured, HANDOFF_CURRENT_WORK wave 5 — the last two regressions were this):** the deploy tree ships only literally-named files. Any asset loaded BY NAME at runtime (2K26 clips `BANNON_K26: DIR + hash + '.json'`, 2K19 arenas + textures, 2K26 arena profiles, six-sided ring) must be added to **BOTH** `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` **and** `scripts/bundle_apk_assets.cjs`, or it works locally and 404s on the phone. **Every new clip batch must go through this check before it is called "in the build".**

### 4c. CI / deploy status — the merge gate is broken (measured, HANDOFF_CURRENT_WORK 2026-11-21; check-runs 403 via the GitHub integration in the prior plan, so treat as stated-down, not independently proven here)

- **CI is down for billing; nothing has deployed since Oct 14.** No PR since ~Oct 23 was CI-verified; the Pages site is frozen at run #213 (2026-10-14); `dist/` empty since 2026-10-08.
- Owner decided 2026-11-21 to make the repo **public** (free GitHub-hosted runners; also makes OTA/model raw URLs reachable). **Agents can't flip it — the owner clicks it.** Self-hosted runner kit: `tools/ci/self-hosted-runner/` (Oracle Always Free arm64 for gates/Pages; x86_64 needed for the APK — aapt2 is x86_64-only on Linux). Every workflow's `runs-on` reads `vars.BANNON_RUNNER` (APK: `vars.BANNON_RUNNER_X64`); unset = GitHub-hosted.
- **Consequence:** merging to `main` today does **not** mean the Pages PWA updates. The hosted VM build **is** the currently testable surface, proven by `phone_play`. Do not present a merge as "in the playable build" until a `phone_play` census on the hosted URL (or a Pages `runtime-version.json` matching the merge commit, once unfrozen) proves it.

### 4d. Open PRs that gate this plan (measured, `bannon-animations-plan.md` §4d — 27 open PRs at time of writing; re-check live before merging)

| PR | What it gates |
|---|---|
| #130 (open, stacked on #117) | M5 move-execution seam — the gate that turns a playable clip into a fought move (lift/struggle/exertion gates). Mars reviews first |
| #148 (open) | 2K19 J_Hips root motion — 138 PARTIAL → FULL |
| #147 (open, stacks on #142) | Side-by-side move viewer + Gore proof — the verification gate: no move ships until its Bannon side plays full-length against its source clip |
| #352 (open) | 150 baked 2K26 clips from the 97 landed (data half; engine half owed) |
| #128 (open) | VPW2 movesets (98 wrestlers / 14,118 moves). Mars reviews first |
| #140 (open, stacked on #120) | Wrestling Empire match engine. Mars reviews first |
| #118 (open) | W5 PR B: Create-A-Ring, crowd throws, tables, dives, Create-A-Weapon, overexertion |
| #144 (open) | S5 physics wire-up |
| #123 (open) | UVPW reverse-engineering wire-up (design doc, 9 native laws + 3 tests) |
| #369 (open) | Ring steps from the 2K26 PropsSet (Prop 32 `0032_silver_stair_low.mcd`) |
| #198 (open) | JOEMASHUPS 2K26 mods — 23 free mods wired in |
| #322 (open) | Other games 100%: splice 10 PPP/M-Hero modules into dist (#300 live). PPP wrote against Rapier 0.21.0, live engine pins 0.14.0 — **do NOT bump Rapier**; modules kill-switched + never-throw |

**Discrepancy carried forward:** HANDOFF.md / HANDOFF_CURRENT_WORK say #309/#310/#311 are dirty with conflicts on the web-upgrade branch. The PR API says all three are **closed, merged True** (2026-11-22 05:04–05:17 UTC). Re-check the web-upgrade branch itself before blocking on those numbers. **No animation PR above is mergeable on code alone; each needs Mars's review.**

### 4e. Verification gates — a move / rig is not done until all of these pass

1. **Decode proof:** exact bit consumption + finite samples + unit quaternions (the AnimIT standard: 124/124, 1.0000).
2. **FK proof:** bone lengths rigid across frames (the motion-24 standard: 20/21 body bones, root path smooth, no teleports).
3. **Rig proof:** `rig2k_probe.cjs` (2K bodies) / rig sweep (Mixamo bodies, `docs/rig_proof/`) — joints on the mat, hips/head/feet in range, skinning follows the skeleton (no stretch at elbows/shoulders).
4. **Viewer proof (#147):** Bannon side plays **full-length** side by side with the source clip, Mars's eyes-on check. A 0.43 s fragment (the Gore finding) is not a pass.
5. **Live-match proof:** a Toxin-vs-Locomotive match (or the equivalent per game) with the move actually landing, damage landing, 0 page errors.
6. **Phone proof:** `phone_play` census on the hosted URL after the merge — tris, skinned, draws/frame, programs, fan count + quality, stick-control time, attacks landing. A move that plays in the viewer but not in that match is not done.

## 5. Ordered plan

### Phase 0 — Gate the merge (do first; blocks everything else being called "in the build")

0. **Restore a deployable test surface.** Owner clicks repo → public, OR set up the self-hosted runner in `tools/ci/self-hosted-runner/`. Owner-only — agents cannot do it.
1. **Fresh `phone_play` census on main at head** (`node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html`), save `report.json`. Baseline (Wave 5, stated): 617,185 tris / 77 skinned, stick control 8.66 s, 4 attacks hurt, 0 page errors. **Blocked in this environment** — run on the VM.
2. **Re-check the merge queue against live PR state** (the #309–#311 discrepancy; stacked PRs #130/#117, #140/#120, #147/#142; Mars-review gates). Do not merge on a stale queue list.
3. **Name the abandoned game.** Owner names it (see §2b). Until then, Phase 5 step 30 stays an empty named slot — no work is scheduled against an unnamed game.

### Phase 1 — 2K26: decode the next batch, in handoff order

4. Run `tools/2k26-clips-animit/pull-animit-*.sh` on the VM with `selection-all-verified.json` (932 moves / 4,829 clips, 4,779 to decode; 97 landed skipped by hash). Check VM disk first. Land per-clip JSON in `assets/moves/2k26/clips-animit/`, refresh `clips-manifest.json`. **First batch: idle/walk/run loops + the next strike set** — locomotion is currently frame 0 of a chop.
5. Bake the new clips the way PR #352 did the 97 (150 baked STUDIO clips, `.jgz`, roles in `k26-clip-roles.json`, grapple segments split at receiver apex, windowed strikes). Land as a PR, data half first.
6. Wire the next attack into BANNON_K26 AUTO (after the chop): **one strike at a time**, each with `rig2k_probe.cjs` + `k26_play_truth.cjs` + a live Toxin-vs-Locomotive match + look-check. Do not wire 10 moves in one PR.
7. **Dive clips:** decode the 2K26 dive/slam banks first (they are in the 4,829), wire one dive (Frog Splash first — it is the named gap), prove it in a live match. `poseDive` stays procedural until a dive clip lands.
8. **Submission clips:** decode the 2K26 submission/hold banks, build `poseHold` / `poseSub` from them, wire one submission, prove it in a live match.
9. **Paired moves:** for each grapple, align attacker + receiver per frame by the attacker clip's J_Opponent track, engine timing from the clip's impact frame. Verify with the side-by-side viewer (#147) — Bannon side must play full-length.
10. **Clip-driven impact timing:** engine attack timing from the clip (impact frame); "the move ends when the clip/physics says it ends". This is owed work (c) — a separate wiring step, not part of a decode PR.

### Phase 2 — Merge the seam, the viewer, and the root motion

11. Merge #148 (2K19 root motion, 138→FULL) **or** its 2K26 equivalent, so moves travel across the ring instead of sliding in place.
12. Merge #130 (move-execution seam) after #117 merges and Mars reviews.
13. Merge #147 (side-by-side viewer) — this becomes the gate for every later move.
14. Merge #352 (150 baked clips, data half), then the engine half that follows it, in that order.

### Phase 3 — Universal rig / retarget (runs alongside Phases 1–2, not after them)

15. **Skinning wave:** re-convert every 2K GLB except Cody/Punk/AJ/Flair with the fixed 16-influence converter (source `.mcd` on the VM), then `fix_2k_euler.cjs --sweep`. One PR per batch, rig-proof per GLB.
16. **Twist driver:** build the twist-distribution driver for H_*_tw* joints (UE TwistCorrective / RBF pose-driver pattern). Prove on a twisted-wrist clip — no candy-wrap.
17. **Pose ledger / one writer per bone:** clip authority during a clip, procedural aim only on bones the clip does not own. Prove by the wave-3 test: clip ends, left foot stays on the mat (0.06–0.17 m, not 0.52–0.70 m), hips stay 0.91–0.96 m (not 1.18 m).
18. **Per-source joint maps, FK-measured:** 2K26 map exists (BANNON_K26). Build the same for 2K19/YANM→Mixamo, VPW2/AKI→Mixamo, Tekken→Mixamo (with root x/z restored from the western-heart source pack), WMXIX/YANM→ycg FK→Mixamo. Each map gets an FK proof before any clip ships on it.
19. **Fingers / face / props as separate channels:** body first, fingers second, face/props last; skip what a target rig does not have — do not fail a whole clip for a missing finger track.
20. **Active ragdoll on top (owner direction):** 2K26 animation as the base layer, Bannon active ragdoll (euphoria-style: physics follows the animation with per-joint motor strength, blends to full ragdoll on impact and back via get-up clips) on top, Rapier as the physics world. **Pinned at Rapier 0.14.0 — do NOT bump to 0.21.0** (PR #322 conflict). In UE: PoseSearch/Chooser over the 2K26 clip library, PhysicsControl for active ragdoll, ContextualAnimation for paired moves. This is a separate lane after paired moves play — do not bundle it into a decode PR.

### Phase 4 — Other games, in priority order (do not start a game before the previous one's first batch plays)

21. **2K19** — closest to done: #148 + #147, then the 973-clip bank. Then the PAC unpacker: re-port `pac_unpack.py` / YANM decode (tooling lane first), then 34 motion PACs → YANM → Bannon clips; 445 entrance PACs need a new entrance-motion system (design decision first).
22. **VPW2** — Mars review + merge #128 (98 wrestlers / 14,118 moves / 1,101 used clips), then NPY → Bannon clip conversion for the 1,101 used clips, retarget VPW2 skeleton → Mixamo, use the already-verified receiver clips (5,291 moves). Then the 5,190 unused clips as a second batch.
23. **Tekken** — pair the 383 PARTIAL clips: AKI P1/P2 pairs, WMXIX once identified, or authored reactions; restore root x/z from the western-heart source pack. No Tekken move is FULL until it has a receiver.
24. **Wrestling Empire** — engine rules first (#140, stacked on #120): wire WE resolver rules into Bannon's resolver. Animation extraction (Unity Animator → Bannon clip JSON) is a new pipeline — inventory and build it as its own lane.
25. **MDickie / Fire Pro** — inventory first (no clip count found), then pick a decode path. PRs #103/#106/#107 are logic/specs, not clips.
26. **WMXIX / other Japanese games** — retarget build YANM → ycg FK → Bannon Mixamo rig → Bannon clip JSON, following the proven YANM→Tekken3 v2 pipeline. Source is in western-heart; the build does not exist in Bannon yet.
27. **KoC2 — last, longest pole.** Do not schedule KoC2 clips until the MVS bitstream is cracked (ELF MotionBase loader, xref 0x1189B8, or known-plaintext), then crack file 01999 to map slots → MVS → names.

### Phase 5 — The arcade games (the 30-game library, §2a)

28. **Inventory lane for the 12 arcade games with no Bannon pipeline:** Street Fighter EX2 Plus, TNA iMPACT!, Urban Reign, Soulcalibur II, Dead or Alive 4, Virtua Fighter 5, Tekken Tag Tournament 2, Toukon Retsuden, WWF SmackDown! 2: Know Your Role, Fire Pro Wrestling (GBA), Giant Gram 2000, Tekken 6. For each: what animation data exists, what format, does a decoder exist. No decode is scheduled before its inventory lands.
29. **Wire the arcade games that already have a pipeline** (VPW2 family, No Mercy family, Tekken 3, KoC2, WMXIX, Fire Pro, Wrestling Empire, 2K19/2K26) through Phases 1–4 above — the arcade is the *source list*, not a separate pipeline. The arcade's own speed work (https + threads to 100% for every game) is a separate hosting lane, not an animation lane.
30. **The abandoned game — named slot, empty until the owner names it (§2b).** Once named: inventory first (what animation data exists, what format, decoder), then the same Phase 1–4 treatment as any other game. Do not invent a game for this slot.

### Phase 6 — Merge every batch to main with phone proof

31. Each batch: branch → PR (add-only, zero-conflict, no force, CHECKPOINT.md updated) → truth harnesses (`ring_2k_truth.cjs`, `rope_2k_truth.cjs`, `k26_play_truth.cjs`, `rig2k_probe.cjs`) + `build_web.cjs --check` where the HTML is touched → deploy-tree check (both `build_deploy_tree.py` WHOLE_DIRS and `bundle_apk_assets.cjs` — every new clip batch, or it 404s on the phone) → Mars review → merge.
32. **Prove the whole build, not the parts:** after each merge, re-run `phone_play` on the hosted URL, check `runtime-version.json` (Pages, once unfrozen) matches the merge commit, and do a live Toxin-vs-Locomotive match with the new moves + new crowd + new ring in the same frame. A move that plays in the viewer but not in that match is not done.
33. **Universal proof per rig:** for each target rig (Mixamo 58-joint, Mixamo 52-joint CIPHER, Mixamo 46-joint Edwin, 2K J_ skeleton, WMXIX 70-bone option), the same clip set must pass the rig proof + viewer proof + live-match proof. A clip that plays on Mixamo but crushes on a 2K body (or vice versa) is not universal — it is a per-rig bug, and it goes back to the joint map or the skinning wave, not to the clip.

## 6. What is unknown / unverified — do not present as fact

- **What "the abandoned game" is.** No file in either repo names one. Closest candidates are The Wrestling Code (trademark abandoned, dev says still in development) and Ultra Pro Wrestling (no release/demo, team exodus) — both are candidates, neither is identified. Owner must name it.
- Whether "the abandoned arcade" is the Bannon Arcade / Universal Console (the only arcade in either repo, merged 2026-11-19, live) or an older abandoned arcade that no file names. This plan treats it as the Universal Console's 30-game library; if the owner meant a different arcade, the inventory in §2a needs to be re-pointed.
- Whether FIX 3 landed in the live brick; whether the Wave 5 census (617,185 / 77 skinned) reconciles (stated split sums to 754k; no Wave 5 `report.json` exists).
- Which fighters were in the Wave 5 match; whether #309–#311 are actually blocked (PR API says merged; handoff says dirty — re-check the web-upgrade branch).
- CI status via the GitHub integration (403 on check runs) — the billing-down note is stated in HANDOFF_CURRENT_WORK, not independently verified here.
- MDickie / Fire Pro decoded clip counts (no count found); WE animation clip bank (none found); WMXIX clip count in Bannon (reference-only, source in western-heart, 1,905 clips there not re-verified here).
- Whether the 2K26 root-motion wiring exists anywhere (no PR found; #148 is 2K19 only). The engine half of PR #352 (stated as "follows in a second PR" — no such PR was found in the open list).
- The status of PRs #360–#368 / #370 (not in the verified open list; do not quote as open).
- Per-game clip counts for the arcade games with no Bannon pipeline (SF EX2 Plus, TNA iMPACT!, Urban Reign, Soulcalibur II, DOA4, VF5, TTT2, Toukon, SmackDown 2, Fire Pro GBA, Giant Gram 2000, Tekken 6) — inventory lane (Phase 5, step 28) is owed before any count is quoted.
- **Correction from MEMORY (owner, 2026-11-22): Casual Pro Wrestling IS out — findable as a free download on the internet, go get it.** It is pullable, not design-only. Neckbreaker: Visceral Pro Wrestling and Ultra Violence by Gackdaw may never release — study them so heavily that Bannon feels like they shipped, as good as theirs would have been or better. Study design/systems only, do not copy proprietary code/assets.

## Sources

- `bannon-animations-plan.md` (2026-11-22) — base plan: chop-only state, 2K26/2K19/VPW2/KoC2/Tekken/WE/MDickie/WMXIX inventory, #130/#148/#147/#352, merge/deploy path, 27 open PRs
- `docs/HANDOFF_CURRENT_WORK.md` — BANNON_K26, OWED (a)(b)(c), dive-clip gap (poseDive procedural, Frog Splash data-only), submission-clip gap (no poseHold/poseSub), skin weights (4 of 16, Cody/Punk/AJ/Flair only), twist helpers undriven, two-writers-per-bone, CI-down / Pages-frozen note, VPW2/KoC2 owner-source integration
- `HANDOFF.md` — standing rules (branch → PR → merge, CHECKPOINT.md, no force, real-source-only, Brutal Fist Grok v10 models only, Archive.org first)
- `docs/RIG_PIPELINE_STATUS.md` — Mixamo 58-joint canonical, 61/1/1/1/1/11 audit, 973-clip library (673 mixamorig + 298 MDickie), `__boneOf` / `BONE_MAP_EXACT`, rig_proof per character
- `docs/WMXIX-SKELETON.md`, `docs/WMXIX-YANM.md`, `src/data/wmxix-skeleton-70.ts` — WMXIX 70-bone Bip rig + ycg 42-record 1-DOF hinge rig, YANM 29-track → 21 ycg groups
- `arcade/README.md`, `arcade/games.json` (30 games), `HANDOFF_MUSE_ARCADE_PROGRESS.md` — Bannon Arcade / Universal Console, EmulatorJS 4.2.3, live at 132.145.194.139, no ROMs in repo, speed without threads
- `docs/research/closest-games-neckbreaker-ultraviolence-20261119-1601/report.md` §14 — The Wrestling Code (trademark abandoned Dec 29, 2025), Ultra Pro Wrestling (no release/demo, team exodus, alleged extracted animations — do-not-copy)
- `godmode/src/components/GamestudyLibrary.tsx` — SmackDown! Arcade Era (Yuke's), AKI Golden N64 Era
- `docs/2K26-CLIPS-ANIMIT.md`, `tools/2k26-clips-animit/selection-all-verified.json` — 169 decoded / 97 landed, 932 verified moves, 4,829 clip records, 4,779 not yet decoded
- `bannon-systems-physics-mechanics.md` — Rapier pinned 0.14.0, do NOT bump; active ragdoll as a layer, not a replacement
- `~/MEMORY.md` (2026-11-22 update) — owner direction: ALL animations 100%, every game, abandoned arcade, abandoned game, all rigs universally; owed (a)(b)(c); dive + submission gaps
