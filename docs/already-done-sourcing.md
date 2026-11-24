# Bannon clips push — Lane H: ALREADY-DONE SOURCING

Date: 2026-11-23. Lane H. Status: **done, workspace only — NOT live, NOT in the repo.**
Staging: `~/workspace/bannon-clips-all/already-done/` — `clips/` (19 files, 13 MB),
`manifest.json` (machine-readable, same rows + sha256), `SHA256SUMS.txt`.
Record: `~/workspace/bannon-clips-all/already-done-sourcing.md` (this file).
Rule followed: already-done first, free only, no paywalls, no piracy, no buying,
no login bypasses, no bulk decode run, no repo writes, no pushes, no merges,
no Steam install, no faked clips. Single-clip verification decodes only: none
needed — every staged clip was verified from its pulled file, no decode run.

## Headline (plain)

- **19 clips found already done and staged, all verified:** the 8 stock strike
  clips (chop, 3 clotheslines, running forearm, 2 corner elbows, grounded kick),
  Double Chokeslam 2 (3 variants) and Powerbomb 16 (4 variants) — all sitting
  in the Bannon repo itself since PR #231, pulled from the owner's live game
  server — plus 4 VPW2 locomotion clips (idle / walk / run / jump) that Lane D
  already retargeted and headless-proved.
- **The "bank not in hand" blocker was wrong for Double Chokeslam 2 and
  Powerbomb 16.** Their banks (`MotionArea_01000_01300.clips`,
  `MotionArea_11750_11800.clips`) were decoded back in PR #231 from
  `bakedfile01` — the clips were landed in the repo the whole time. Lane E's
  "manifest rows only" was a sandbox-only fact: the files were never in the
  sandbox, but they were in the repo. Same for the 8 stock strikes: the
  inventory lane's "0 registered in-sandbox" was a sandbox-only fact.
- **Still needs decoding from scratch: 9 plainest-strike motions** (Jab,
  Left/Right Jab 1, Left/Right Hook 1, Uppercut 4, both Front Kicks, Low Kick 1)
  — their banks are in no hand anywhere, and no public already-done source
  exists for them. **Plus the groups:** TNA (0 clips, no decoder), Def Jam
  (0 clips, no decoder), KoC2 (0 clips, bitstream uncracked), 2K23 (0 clips,
  install-gated), and named 2K26 walk/run/idle (no named motion exists).
- **Cheapest locomotion unlocks need no decode at all:** the 9 unnamed
  walk/run-shaped candidates are already decoded in hand (eye-check owed),
  and the VPW2 fallback is now staged (4 retargeted clips).

## 1. Per-clip table

Route is either `already-done` (source named) or `decode-from-scratch`
(unlock named). Verification is per clip; PASS = JSON parses, clip_hash
matches filename, frames/tracks match the manifest row, q unit-norm
deviation < 1e-6, all values finite, t/q lengths == frames. FK = the Lane E
`fk_paired.py` method (rest pose `skeleton_ref_26.json`, 2K cm, -Y up).

### 1.1 Already done — staged (19 files)

| Clip | Motion / name | Route + source | Verification |
|---|---|---|---|
| `17926A6CD2694320` | 4662 Reach - Chop, 138f, 73tr | already-done — Bannon repo `assets/moves/2k26/clips-animit/` (PR #231), pulled via live server `http://132.145.194.139/bannon/assets/moves/2k26/clips-animit/17926A6CD2694320.json`, HTTP 200, 479,180 B = repo listing size | PASS (q-dev 7.47e-07) |
| `650300B75FD7102D` | 11704 Sliding Clothesline 1, 189f, 73tr | already-done — same repo + live-server pull, 663,934 B | PASS (7.40e-07) |
| `DDA853BB4CF3A88D` | 18152 Sliding Clothesline 2, 302f, 73tr | already-done — same, 1,075,063 B | PASS (8.05e-07) |
| `BD06C923BF4124D3` | 11706 Kneeling Clothesline, 298f, 73tr | already-done — same, 1,052,560 B | PASS (8.69e-07) |
| `FB73B9FF458A72A1` | 54 Running Forearm vs Apron, 138f, 64tr | already-done — same, 442,172 B | PASS (7.15e-07) |
| `3E067FB6643DD2C2` | 132 Corner Front Breaker - Right Elbow to Head, 228f, 73tr | already-done — same, 785,034 B | PASS (7.95e-07) |
| `ADC23899BFF5A95B` | 133 Rear Kneeling Breaker - Back Elbow to Gut, 226f, 64tr | already-done — same, 709,529 B | PASS (7.73e-07) |
| `3AF6984C790147DF` | 130 Supine Upper Breaker - Kick to Head, 160f, 64tr | already-done — same, 506,752 B | PASS (6.89e-07) |
| `A9338FF6FCF11BD4` | 1294 Double Chokeslam 2, 471f, 73tr — ATTACKER | already-done — same repo + live pull, 1,524,650 B; manifest source `MotionArea_01000_01300.clips`, archive `bakedfile01` | PASS (7.53e-07). FK: hips 1.06→0.99 m, stays up, root travel 2.515 m — attacker verified |
| `B3EF541139EECE27` | 1294 Double Chokeslam 2, 471f, 73tr — receiver cand. 1 | already-done — same, 1,510,331 B | PASS (7.62e-07). FK: starts standing (1.00 m), ends flat (0.14 m), apex f352 1.66 m, impact f385 (8.2 m/s down), hips<30 cm 12.7%, spine-horiz 18.9% — does NOT pass strict CDG2 rule (≥50%). Slot vs attacker at impact (−0.456, −0.878) m, gap −0.11 m, attacker feet 0.11 m. Corroborated, not FK-evidenced to CDG2 standard |
| `FEC5480846B93C36` | 1294 Double Chokeslam 2, 471f, 73tr — receiver cand. 2 | already-done — same, 1,486,114 B | PASS (7.84e-07). FK: starts standing (0.99 m), ends flat (0.14 m), apex f353 1.66 m, impact f384 (8.1 m/s), hips<30 cm 16.6%, spine-horiz 20.8% — does NOT pass strict CDG2 rule. Slot (+0.596, −1.049) m, gap −0.12 m. Mirror-side victim to B3EF (X slot sign flips). Likely structure: 1 attacker + 2 victims (a double chokeslam hits two opponents) — eye-check owed |
| `2EA6540934CE2177` | 11753 Powerbomb 16, 491f, 26tr — ATTACKER | already-done — same repo + live pull, 634,927 B; manifest source `MotionArea_11750_11800.clips`, archive `bakedfile01` | PASS (7.77e-07). FK: hips 1.09→0.99 m — attacker verified. 26-track only: same buildThreeClip wiring question as Chokeslam 1 / Repeating Low Kick |
| `2EC4C90934E7E5D5` | 11753 Powerbomb 16, 530f, 26tr — ATTACKER | already-done — same, 681,663 B | PASS (7.46e-07). FK: hips 1.03→0.99 m — attacker verified. 26-track only |
| `CD7915118A083CA6` | 11753 Powerbomb 16, 530f, 26tr — receiver cand. | already-done — same, 680,206 B | PASS (8.39e-07). FK: hips 0.55→0.13 m, ends flat, apex f306 1.94 m, impact f325 (7.9 m/s), hips<30 cm 32.6%, spine-horiz 55.8% — does NOT start standing, fails strict CDG2 rule's first leg. Slot vs 530f attacker (+0.115, +1.236) m, gap −0.43 m (weakest gap in this lane; same class as Chokeslam 4's −0.56), attacker feet 0.10 m. Corroborated, not FK-evidenced. 26-track only |
| `CD97AA118A223764` | 11753 Powerbomb 16, 491f, 26tr — UNCLASSIFIED | already-done — same, 634,661 B | PASS (7.93e-07). FK: hips 0.61→0.99 m, apex f332 1.92 m, ends standing — NOT a receiver. Role unclear (lift-phase segment or second attacker variant). Eye-check owed before any seam use. 26-track only |
| `VPW2_1A92` | VPW2 0x1A92, 10f — IDLE | already-done — Lane D retarget `vpw2-retarget/retargeted/VPW2_1A92.retarget.json` (v1.0.0, v3.2 conversion, stance 1A92); scan class idle-candidate; loop closure 0.0002 m | PASS: parses, role idle in file + manifest. Lane D headless chain 53/53. VPW2 fallback only, never the 2K26 base. No root motion (net 0.0 m) |
| `VPW2_1E9A` | VPW2 0x1E9A, 49f — WALK | already-done — Lane D retarget, scan class walk-candidate | PASS: parses, role walk. Root motion +X, net 0.825 m, 1.013 m/s, loop closure 0.0278 m. Headless 53/53. Fallback only |
| `VPW2_1AE1` | VPW2 0x1AE1, 27f — RUN | already-done — Lane D retarget, scan class run-candidate, in run-loop list | PASS: parses, role run. Root motion −X, net 0.4 m, 0.901 m/s, loop closure 0.1333 m. Headless 53/53. Fallback only |
| `VPW2_2015` | VPW2 0x2015, 30f — JUMP | already-done — Lane D retarget, scan class run-candidate, in run-loop list (best closure 11.7) | PASS: parses, role jump. Root motion +X, net 0.178 m. Headless 53/53. Fallback only |

Notes on the staged 2K26 clips:
- **Pull route.** The GitHub connector's `get_file_contents` lists the repo dir
  fine (99 files) but withholds large file contents ("verification-code
  protection failed" for the 442 KB–1.5 MB clip JSONs; the 28–35 KB manifest
  and decode-report came through inline). The pull that worked is plain HTTP
  from the owner's own live game server, which serves the same files the repo
  holds: every pulled file's byte size matches the repo directory listing
  exactly (all 15), and every pulled file's `clip_hash`/`frames`/`tracks`
  matches its `clips-manifest.json` row. Source of truth is the repo on main
  (PR #231, 97 stock clips, 26 motions); the live server is the delivery
  path, not a different source. No login, no token, no bypass involved.
- **What this fixes.** The fixes lane's 8 stock strike clips go from
  "wired-in-code only, 0/8 registered in-sandbox" to files in hand — the
  live-fetch proof in priority-2k26 §7.4 can now be done from these files,
  and the sandbox/live disagreement is closed for these 8. Double Chokeslam 2
  and Powerbomb 16 go from "manifest rows only" to decoded clips in hand.
- **Receiver caveats, stated plainly.** The DC2/PB16 victim variants do NOT
  pass the strict CDG2 receiver rule (hips<30 cm ≥50% AND starts standing),
  exactly like Lane E's Chokeslam 1/2/4 and Powerbomb 3/9 victims — the
  victim is held aloft most of the clip. They are receiver candidates
  corroborated by coherent slot solves (attacker feet on the mat at impact,
  gaps −0.11/−0.12 m for DC2, −0.43 m for the PB16 530f pair), not
  FK-evidenced receivers. The seam's `fire(..., {needReceiver:true})` would
  refuse them today; a render eye-check is owed before any `FK_RECEIVERS`
  entry, same as Lane E §7.2. The PB16 491f second variant is unclassified,
  not a receiver at all.
- **26-track warning.** All four Powerbomb 16 clips are 26-track only. The
  26-track wiring question (does `buildThreeClip` play a 26-track clip
  correctly?) applies here exactly as for Chokeslam 1 and Repeating Low Kick
  — owed at wiring time, not assumed.

### 1.2 Already done, not staged (in hand elsewhere)

| Item | Where it already exists | Why not staged |
|---|---|---|
| Full VPW2 locomotion candidate set: 140 idle + 374 walk + 763 run candidates as converted Bannon JSONs | `bannon-vpw2-batch/clips/` — 6,292 files, manifest `passed 6291 failed 0` (`vpw2_to_bannon.py` v3.2). Spot-checked: `VPW2_1D37.json`, `VPW2_2011.json`, `VPW2_1A90.json`, `VPW2_1AAF.json`, `VPW2_1B65.json` all present | Only the 4 retargeted ones are staged: retarget (IK + root motion) is what makes a VPW2 clip playable on the rigs. The raw converted set still needs the retarget lane per clip. Do NOT use the v3.1 staging copy (`bannon-vpw2-land-staging`): the retarget refuses v3.1 inputs (spine flip). The 6,276-remaining queue item may be verify + re-stage, not re-conversion (Lane D §1) |
| Motion-65535 port-pack clips (entrance/camera) | `bannon-clips-all/portpack-decoded/` — 1,207 clip JSONs in hand; Lane C converted 996, refused 211, all refused are motion 65535 with no mappable joints | Low value per brief, skipped as instructed. The refusal is a conversion refusal (camera-only tracks), not a missing clip. NOTE: the brief's "404 refused" figure is NOT reproduced in Lane C's records — verified Lane C numbers are 996 converted / 211 refused / 1,207 accounted |
| 9 unnamed walk/run-shaped 2K26 candidates | Already decoded in hand (`bannon-2k26-extract-batch/motionarea/decoded/` + `raw-26000/`): motions 10676 ×2, 26064, 26042/26043/26130/26133 (Lane E §5 stats: 0.8–2.0 s, 0.5–3.0 m/s, closure ≤45°; one known false positive, the Kamigoye dive `A343801FA9893433`) | Not staged as files: Lane E recorded motions + stats but not the exact 9 hashes, and none has a name in the join. They are candidates awaiting render/eye-check, not finds. Re-running `scanLoopCandidates` over the already-decoded clips (no decode) pins the exact hashes — that is the cheap unlock, not a decode |

## 2. Decode-from-scratch table (no already-done source exists)

| Clip / group | Route | Exact unlock |
|---|---|---|
| Jab — m41007 "Jab" | decode-from-scratch | Bank `MotionArea_41000_41050.clips` not in hand anywhere (checked: 104 bank files in workspace, mega manifest 78 banks, GOO'S PATCH BakeMe dirs, repo manifest). Obtain the bank (CAK extraction from `bakedfile*.cak` / community pack), then one-motion `--decodebank-select` with the vendored AnimIT K26 decoder. No bulk run needed |
| Left Jab 1 — m40170; Right Jab 1 — m40205 | decode-from-scratch | Banks `MotionArea_40129_40200.clips` + `MotionArea_40200_40300.clips` not in hand. Same unlock as above |
| Left Hook 1 — m40172; Right Hook 1 — m40201 | decode-from-scratch | Same two banks (`40129_40200` / `40200_40300`). Same unlock |
| Uppercut 4 — m40175 (plainest-named uppercut) | decode-from-scratch | Bank `40129_40200`. Same unlock |
| Left Front Kick — m40144; Right Front Kick — m40145 | decode-from-scratch | Bank `40129_40200`. Same unlock |
| Low Kick 1 — m34121 | decode-from-scratch | Bank `MotionArea_34100_34400.clips` not in hand (neighbours `33901_34000` and `34400_34700` are in hand; this one is not). Same unlock |
| Walk / run / idle, 2K26 — named | decode-from-scratch (or eye-check, §1.2) | No named walk/run/standing-idle motion exists in the 8,167-motion join. Cheapest unlocks in order: (a) render/eye-check the 9 unnamed candidates already decoded (§1.2); (b) resolve the motion-id → move-name join for the 26000/40900 banks (absent from the linkage, which covers only 26 banks); (c) obtain `MotionArea_60560_61000.clips` and decode m60560 "Cell Corner Looping Idle" — a corner idle only, not a neutral idle |
| TNA iMPACT! — 850 names, 0 clips play | decode-from-scratch | Keyframe curves NOT decoded. No PHA decoder found anywhere (see §3). Unlock: decode the PHA keyframe curves from scratch. The only TNA project found is `dotGrx/TNA-IMPACT-Recomp` (static recompilation of the Xbox 360 game, code only, bring-your-own-disc) — it extracts no animations |
| Def Jam FFNY — 306 motion files, no decoder | decode-from-scratch | No `.ord` decoder found anywhere (see §3). Unlock: build the `.ord` decoder from scratch. The only Def Jam projects found are static recompilations (`vyanhursky/DefJamFFNY-recomp`, 267 stars, and forks) — code only, bring-your-own-disc, no extracted clips |
| King of Colosseum 2 — 16,660 MVS files, uncracked | decode-from-scratch | No MVS motion decoder found anywhere (see §3). Archive format IS documented (XentaxWiki `King_of_Colosseum_II_000_001`: header + entry table, LZSS compression; tools `King_of_Colosseum_2_Tool.py` / `TM2Decompress` handle archives/textures, not motion). Unlock: the disassembly work on the MVS bitstream |
| 2K23 — all clips | decode-from-scratch, owner-gated | No public extracted 2K23 clips exist (Lane G proved it; re-confirmed: mega batch has 0 2K23 items). Motion PACs come only from a 2K23 install with CakeTools v1.03, and the owner said no Steam. Community motion PACs are login-gated (PWM — see §4). Then a YANM→Bannon converter still has to be built (2K23 YANM compatibility untested, no sample in hand) |

## 3. Sources checked (already-done search, per group)

- **Own repo first (the hit).** Bannon `assets/moves/2k26/clips-animit/` —
  GitHub connector directory listing, 99 files: all 8 strike hashes + all 7
  DC2/PB16 hashes present. Manifest `clips-manifest.json` (234 rows: 97 stock
  + 137 mod rows) confirms motions 1294 (3 rows), 11753 (4 rows), 4662, 54,
  130, 132, 133, 11704, 11706, 18152 — and confirms the 9 plainest strikes
  have NO rows at all. Decode-report confirms landed counts: 1294: 3/3,
  11753: 4/4, 4662: 1/1. Local workspace copies checked and found NOT to hold
  these files (`bannon-424-merge-prep/combined-proof/.../clips-animit/` holds
  135 mod rows + 232 `CLIPxxxx` files, only 1 of the 97 stock hashes).
- **Workspace banks (the missing-bank check).** 104 `.clips` files across the
  workspace, 78 banks in the mega manifest (now 15,179 landed, still growing):
  the 8 missing banks (`01000_01300`, `11750_11800`, `34100_34400`,
  `40129_40200`, `40200_40300`, `41000_41050`, `51300_51400`, `60560_61000`)
  are in NONE of them. The bulk decode lane cannot reach them — it can only
  decode banks in hand.
- **Mega batch (~3.97 GB, all 2K26) + GOO'S PATCH + PORTS PACK.** Contents
  walked: `.move` files searched by name for jab/hook/uppercut/front-kick/
  low-kick/chokeslam/powerbomb/walk/run/idle — 18 hits, none a missing clip
  (Kane Chokeslam, Chokeslam From Hell HCTP port, Crucifix Powerbomb, etc.
  are different motions with different motion IDs; no plain Jab/Hook/
  Uppercut/Front Kick/Low Kick `.move` exists in either pack). CleanSuds.cak
  (1.19 GB) is in hand but unextracted — it is a possible bank source, not
  an already-done one.
- **GitHub code search.** `search_code "MotionArea WWE 2K26"`: 24 hits, ALL
  in `mhvnsnt/Bannon` or `isMrSUL/AnimIT` (the decoder itself, already
  vendored). `search_repositories "wwe 2k26 animation"`: 0 results. No
  third-party repo hosts extracted 2K26 MotionArea banks or clips. Plain
  `search_code "MotionArea"`: 3,808 hits, top hits unrelated (Qt/OpenGL).
- **SmackTalks / Nexus Mods / PWM (public search only).** No MotionArea bank
  pack, no extracted-clip download found. Nexus 2K26 section holds a handful
  of files (VRAM bypass, ReShade) — no animation/move packs. SmackTalks
  results are DLC-move news and gameplay videos, not extracted clips. PWM
  downloads are login-gated (see §4). One lead, unverified and NOT pursued:
  "WWE 2K26 ANIMATION PACKS PORT" (JMA/PWM, 2K25 packs #1–3 ported to 2K26,
  Facebook post by Energy Six, 2026-09-14) — entrance/pose packs,
  distribution via PWM/Discord, contents not verified to include any missing
  stock clip; needs a browser/login step the parent can route if wanted.
- **The Models Resource.** Searched; no 2K26 animation source. TMR hosts
  models, not motion clips. The search surfaced only CAWs, Community
  Creations, and `rigmodels.com` (login-gated model downloads, not
  animations).
- **TNA.** Web search: only `dotGrx/TNA-IMPACT-Recomp` (Xbox 360 static
  recomp, 11 stars, code only) and PSRetrox (generic PS2 analysis tool, no
  TNA PHA handling). No PHA animation decoder, no extracted TNA clips.
- **Def Jam.** Web search: only static recompilations (`vyanhursky/
  DefJamFFNY-recomp` 267 stars, `defjam-sw`, `DEFJAM-XBERecomp-Android`,
  `defjam-ffny-decomp` matching decomp) — all code only, bring-your-own-disc.
  The user's own repo `mhvnsnt/def-jam-fight-for-ny` is a working repo
  (AGENTS.md, HANDOFF.md, lane-logs), not a decoded-clips store. No `.ord`
  decoder, no extracted FFNY clips.
- **KoC2.** Web search + XentaxWiki: archive format documented, LZSS tools
  exist for archives/textures, ResHax threads cover TIM2 textures and head
  models only. No MVS motion decoder, no extracted KoC2 clips.
- **VPW2 (the locomotion hit).** Retarget manifest cross-checked against
  `vpw2-locomotion.json` (1,478 system clips: 140 idle / 374 walk / 763 run
  candidates) and `vpw2-locomotion-loops.json` (20 run-loop entries): 4 of
  Lane D's 23 retargeted clips are locomotion — 1A92 idle, 1E9A walk, 1AE1
  run, 2015 jump — and 2 of those (1AE1, 2015) are in the run-loop list.
  The full 6,291-clip v3.2 converted bank holds every locomotion candidate
  as a converted JSON (§1.2).

## 4. Blocked / paywalled — listed, not bypassed

| Source | What it holds | Why blocked |
|---|---|---|
| https://prowrestlingmods.io | 1,500+ free 2K23 mods; character PACs. 2K23 motion PACs would live here if anywhere | Free account + login to download. Public search only; do not log in (this lane). Listed from Lane G |
| https://www.patreon.com/PWMods/posts/caketools-v1-03-83507753 | CakeTools v1.03 — the 2K23 PAC tool | Patreon login-gated. Listed from Lane G |
| https://www.nexusmods.com/wwe2k23/mods/4?tab=files | Bray Wyatt RR '23 character mod (26.3 MB PAC) | Nexus login required. Listed from Lane G |
| https://www.deviantart.com/dexpac/art/Roman-Reigns-WWE-2K23-%28advanced-rig%29-1012951715 and https://www.deviantart.com/dexpac/art/Kurt-Angle-%2701-WWE-2K23-963270867 | DexPac rigged 2K23 Blender models | Free login to download. Listed from Lane G |
| https://www.patreon.com/GorillaModding/posts/def-jam-pack-for-173291330 | Def Jam Finishers Pack for WWE 2K26 — 8 finishers (Pushover, Balls to the Wall, Hostility, Over Hard, Pogo Stick, Swing Time, Tumbling Act, Flatline), "real Def Jam animation, frame for frame" | PAID Patreon membership + Discord — paywalled, excluded by the free-only rule. Recorded, not bought, not bypassed. Covers 8 finishers only, not the missing-clip list; a purchase would still be an owner decision, not this lane's |
| https://steamcommunity.com/sharedfiles/filedetails/?id=3199948646 | 2K23 menu background video | Video only, not clips. Listed from Lane G |
| 2K23 install + CakeTools v1.03 | The only route to 2K23 motion PACs | Owner said no Steam. Do not work around |

## 5. What this lane did NOT do (boundaries kept)

- No bulk decode run (no `--decodebank` on any bank). The MotionArea/loose
  lane owns the decoders already running.
- No repo writes, no pushes, no merges, no purchases, no paywall bypasses,
  no logins, no Steam install.
- No clip invented, no stand-in presented as the real move: DC2/PB16
  receivers are labelled corroborated, not proven; the PB16 491f second
  variant is labelled unclassified; the 9 walk/run candidates are labelled
  candidates, not walks/runs; the 67 frozen "idles" are still frozen poses,
  not idle loops.
- No seam/engine edits — landing steps are for the staging/seam lanes
  (priority-2k26 §7 pattern: copy staged clips to `clips-animit/` + manifest
  refresh, add seam move ids, render eye-check before any `FK_RECEIVERS`
  entry for DC2/PB16).
- The GitHub connector could not return the large clip files directly
  (verification-code protection withholds them); the live-server HTTP pull
  is the route that worked, with byte-size + manifest cross-checks as the
  verification that the pulled files are the repo's files.

## 6. Files produced by this lane

- `bannon-clips-all/already-done/clips/<hash>.json` — 15 2K26 clips (8 stock
  strikes + 3 Double Chokeslam 2 + 4 Powerbomb 16), 12.8 MB.
- `bannon-clips-all/already-done/clips/VPW2_<id>.retarget.json` — 4 VPW2
  locomotion retargets (idle/walk/run/jump), copied from Lane D.
- `bannon-clips-all/already-done/manifest.json` — 19 staged rows with
  source, route, frames/tracks, verification, sha256.
- `bannon-clips-all/already-done/SHA256SUMS.txt` — sha256 of all 19 files.
- This record.
