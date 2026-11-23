# HANDOFF — Bannon

**Last updated: 2026-11-23 (America/New_York).**
**Repo:** `mhvnsnt/Bannon` (PRIVATE), default branch `main`, main tip 4f02c16 (#427, 2026-11-23).
**Purpose of this file:** any agent that picks up work here reads this FIRST, then the linked docs. It states what we've done, where we're at, and what we're working toward — so the owner can say "go to this repo, pick up the work" and you just know. Update this file in the same PR whenever the state changes (add, don't delete).

**Repo note:** Bannon is Claude Code's repo and the main chat is Western Heart — do not mix them. Work here follows Bannon's own lanes and docs.

## 1. What this repo is

Bannon — "the wrestling game based on my life and book." A wrestling game built from the owner's life and his book, with real wrestling systems (ring, ropes, tables, crowd, Create-A-Ring / Create-A-Weapon, overexertion), a match engine, and a moveset pipeline fed by WWE 2K teardowns (2K19 / 2K26) and Wrestling Empire work.

Stick-Up is a core piece: GMG JackBoy is the real-world inspiration for Bannon's Stick-Up, and his track "Out My Body" is Stick-Up's entrance theme, queued for the game-menu soundtrack.

**Correct-model rule (owner, 2026-10-06):** the correct Bannon models live in Brutal Fist Grok v10 / his Drive folders, NOT in bannon-repair copies (ruined/wrong). Never pull models from bannon-repair copies.

## 2. Where we're at

### DONE
- **2K26 integration (2026-11-22, PR #347 merged, 74aee38).** Toxin on the real 2K26 rig; 2K rig adapter in the engine + rig2k_probe harness + handoff docs.
- **Mocap kit follow-up landed on main (2026-11-23, PR #427 merged, 4f02c16 — main tip).** Licence queue resolved + first live video capture.
- **#309 / #310 / #311 MERGED 2026-11-22 — the "dirty with conflicts, cannot merge as-is" line that was in this file is WRONG now.** #309 Retro AJ Styles pack (9eaca42, 08:15:44Z) · #310 Hunt-72 Batch C (bb330b5, 08:44:25Z) · #311 Batch B2 celeb stand-ins (2c88154, 08:50:53Z). All three are on main. Do not re-open them as conflict work.
- **Fold lane — landings on `muse/web-upgrade` (NOT on main yet; branch tip e094389, verified 2026-11-23).** #447 Hidden 2K26 wire-up 100% + all 737 characters on the roster (b0a9894) · #451 Default upgrades batch 1 (0b0178c) · #454 Legion of Doom: THE_ANIMAL + Hawk 2K23 attire (09eb8c9) · #455 Sweep 4 dupe fix-up (1b78c58) · #456 Phone speed: arena + crowd LODs + ringside scale fix (e094389) · #457 Crush regression permanent pipeline fix (2509b03). These live on the web-upgrade branch; they reach main only through the sync PR #424 (see below). **This chat is Western Heart — Bannon is worked in Claude Code separately; this handoff records the fold state, it does not do Bannon main-merge work.** Queue: **65 open PRs** as of 2026-11-23 (67 at the 15:44Z pipeline run; #456/#457 landed on web-upgrade after it).
- **Repair 158 inverted 2K skeletons (2026-11-22, 9708fff).** XYZ → ZYX rest Euler fix, tools/model fixes.
- **Locomotive wave 3h merged into the 2K26 integration (2026-11-22, b7847b3, PR #269).**
- **STICK-UP HQ model — PR #78 MERGED 2026-11-19T14:16Z despite the do-not-merge exclusion.** Stays-or-reverted is STILL the owner's call (see §6). Do not re-litigate it in a lane.
- **Stick-Up entrance themes:** Release `stickup-entrance-v1` and `stickup-entrance-v2` (2026-10-14). Release `wrestling-moves-local-20261023` (2026-10-24).

- **2K26 ring kit really loads + Rapier freeze fixed (2026-11-22, PR #351 merged, ab76f83).** ring_mat.glb had a weightless primitive in a skinned mesh, so the kit never appeared; fixed with tools/model_diag/fix_skin_complete.cjs (also big_e_outfit, bron_breakker_outfit). A panicked Rapier world is now discarded and rebuilt instead of freezing the match (proven by --poison and a natural failure).
- **Native 2K26 animation on 2K bodies (2026-11-22, BANNON_K26).** 2K26 clips play straight onto the J_ skeleton (FK-measured frame conversion); 2K bodies stand in the 2K26 stance and strike with the 2K26 chop instead of the procedural puppet that crushed them. Diagnosis of the crushed/stretched bodies + owed work in docs/HANDOFF_CURRENT_WORK.md (wave 3).

- **The torso balloon was BANNON_SCULPT (2026-11-22).** It pushed every fighter's vertices out at model bind; now it only sculpts inside the CREATE editor, so a model in a match is exactly its source file (Locomotive: 0 vertices moved, was up to 0.28 m). 2K-style body shape = morph targets (#268). Crowd: camera-side floor seats cleared.

- **Live VM build was missing every runtime-loaded 2K asset (2026-11-22, wave 5).** The deploy tree ships only literally-named files; the 2K26 ring kit, decoded 2K26 clips, 2K19 arenas and textures were all 404 on the phone, so the procedural ring showed. All six folders are now in the deploy and APK lists. RULE: any runtime-built asset path → add its folder to BOTH tools/hosting/build_deploy_tree.py WHOLE_DIRS and scripts/bundle_apk_assets.cjs.
- **Decode every 2K26 strike and grapple:** tools/2k26-clips-animit/selection-all-verified.json — 932 verified moves, 4,829 clips in 26 banks, 4,779 not yet decoded. Run the existing pull-animit pipeline on the VM with it.
- **THE FULL OPEN-WORK LIST (9 items, owner-ordered) is in docs/HANDOFF_CURRENT_WORK.md wave 5** — every model on the 2K26 skeleton, decode, paired moves + active ragdoll, clean skinning, mobile full speed, arena/crowd from 2K26 files, removable attire, 2K26-style menus, BANNON/UVPW/Neckbreaker/MDickie built on top.

### IN PROGRESS
- **Fold lane (active on `muse/web-upgrade`, tip e094389).** See DONE for the Nov 23 landings on the branch. **Sync PR #424 — "Sync web-upgrade to main" — is OPEN, head e094389 == web-upgrade tip, mergeability UNKNOWN (CONFLICTING per the merge queue, 2026-11-23).** The fold lane owns it; do not force it, do not merge it from this chat. New fold-lane PRs keep opening (#475–#487, incl. #487 C2 lateral crush fix, head 9da0f0b, UNSTABLE) — all fold-lane owned, all base `muse/web-upgrade`.
- **Many open work PRs (10+).** The live queue, oldest first: #116 W1 fixes (2K19 app ID 846350 → 817130; move_clip_map count 249 → 235) · #118 W5 PR B (P5–P7/P9: light tubes, rope tangle, Create-A-Ring, crowd throws, tables, dive tiers, Create-A-Weapon, overexertion) · #120 W3 UE wiring (BookMatch, Atlas, AI controller, WazaCraft — structural) · #121 wwe2k19 converted GLBs + unblocked status (W4 lane) · #123 UVPW reverse-engineering wire-up (design doc, deep-dive corrections, 9 native laws + 3 tests) · #130 M5 move-execution seam (wired moves play with Bannon physics) · #140 W3b Wrestling Empire match engine (decompile + wiring, stacked on #120) · #144 S5 physics wire-up (four studies, one coherent package, native + UE) · #147 side-by-side move viewer (rigged bodies) + Gore method proof · #148 ik/2k: J_Hips root motion decoded — 138 PARTIAL moves to FULL.
- **Owed after wave 3 (Claude, 2026-11-22):** 2K GLB re-conversion wave (16-influence weights; only 4 re-converted), twist-helper driver for H_*_tw* joints, decode 2K26 idle/walk/run + strike/slam clips, paired moves aligned by J_Opponent, engine attack timing from the clip, euphoria-style active ragdoll on top of the 2K26 base layer, cactus_jack_default + torrie_wilson_default re-convert (BIN overrun), ringside crowd figures are oversized procedural people, 2K26 ring kit costs 323k tris.
- **Owner asks queued (2026-11-22):** real 2K26 crowd default + procedural crowd kept as an editable legacy preset; rebrand all corporate imagery to the Off The Top Rope canon; procedural Three.js only when chosen; removable attire mid-match (Toxin's jacket); spring-bone tassels/fringe/hair + twist-helper driver; every model clean (16-influence re-conversion wave). Details in docs/HANDOFF_CURRENT_WORK.md wave 4.
- **Merge queue is dirty in places:** Bannon #309, #310, #311 were dirty with conflicts on the web-upgrade branch — **they MERGED 2026-11-22 (see DONE), so that conflict is closed.** The live sync question is now **#424 (web-upgrade → main), head e094389, mergeability UNKNOWN / CONFLICTING per the queue** — fold lane owns it.

### BLOCKED
- **#424 — sync web-upgrade to main.** Head e094389 == web-upgrade tip; mergeability UNKNOWN (CONFLICTING per the merge queue). Cannot merge as-is. Next step: the fold lane resolves the conflicts on the branch, re-verifies, then merges. Do not force anything. Do not merge from this chat.
- **#78 stay-or-revert — owner call, still open.** See §6.

## 3. What we're working toward

**The goal:** a playable wrestling game based on his life and book — real ring systems, real moves playing with Bannon physics, the Stick-Up entrance and HQ in the game, the 2K26 rig integration carried through so moves decoded from 2K files play correctly (J_Hips root motion, full moves not partials).

**The bar:** real-source-only, wired up fully to industry standard. Moves come from the actual 2K / Wrestling Empire teardowns, not hand-tooled lookalikes. Proof is the work playing in the game, verified by own eyes — not a lane's claim.

## 4. Standing rules that apply here

- **Branch → PR → merge, always.** Never push to main directly. Add-only, zero-conflict PRs, no force pushes. (#309–#311 prove why: conflicts get resolved, never forced.)
- **Checkpoint-and-save law:** CHECKPOINT.md first, update after every step; the repo is the save; resume, never restart.
- **No-temp-storage law:** nothing in /tmp or any wipeable location, ever. Everything goes straight into the repo or a durable folder the second it exists.
- **No-gaps / solve-it law:** a gap or block is never the end of the work — route-switch until it's done or every reasonable route is exhausted with exact errors recorded.
- **Real-source-only:** every part comes from the actual source code and files, wired up fully. No hand-tooled lookalikes, no fake panels.
- **Correct models only from Brutal Fist Grok v10 / his Drive folders.** Never bannon-repair copies (ruined/wrong per owner 2026-10-06).
- **Archive.org first:** for any game acquisition or teardown pull, archive.org is checked first, live, with the item's actual files inspected.
- **Never kill in-progress work.** Never delete game files or other lanes' work without the standing verification rules.
- **Sign-in standing approval:** Google/Gmail (fmmg.mars@gmail.com) and GitHub (mhvnsnt) are blanket-approved forever. Never ask him to do sign-in steps himself.

## 5. Key files and paths

| What | Where |
|---|---|
| Engine + 2K rig adapter + probe harness | Engine source / `tools/model_*` (see README; PR #347) |
| 2K26 integration handoff docs | Handoff docs landed with PR #347 |
| Stick-Up HQ model | PR #78 (merged 2026-11-19 — owner call on stay/revert) |
| Releases | `wrestling-moves-local-20261023`, `stickup-entrance-v2`, `stickup-entrance-v1` |
| Open PR queue | #116, #118, #120, #121, #123, #130, #140, #144, #147, #148 (see §2) |
| Conflicted PRs | #424 (web-upgrade → main sync, head e094389, mergeability UNKNOWN — fold lane owns) |

## 6. Open decisions needing the owner

- **PR #78 (STICK-UP HQ model) — stays or reverted?** It was merged despite the do-not-merge exclusion. Only he decides. Lanes do not re-merge, revert, or re-litigate it.
- **Merge order for the open queue (#116–#148):** the lanes know their stacking (#140 stacks on #120); if the order needs his call, put it to him plainly with the trade-off. Lanes do not self-pick the order of work across projects.

## 7. How to pick up

1. Read this HANDOFF.md first, then the README / handoff docs landed with PR #347.
2. Check what other agents are already doing before starting anything (never start a duplicate session). Bannon is Claude Code's repo — follow its lanes, don't mix in Western Heart work.
3. Resume from the stated next step — never restart, never re-derive finished work.
4. Land work branch → PR → merge, add-only. Resolve conflicts; never force. Stage finished work to the repo as it lands.
5. Update this HANDOFF.md in the same PR when the state changes. Verify with your own eyes before claiming anything done.
