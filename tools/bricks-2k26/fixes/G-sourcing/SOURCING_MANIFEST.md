# Bannon sourcing lane G — ALREADY-DONE FIRST — manifest

Date: 2026-11-23. Lane G (sourcing hunt only — no fixes, no pushes, no merges).
Owner rule: if it doesn't exist in hand, first go get it where it's already done.
Free only; no paywalls, no piracy, no purchases. Nothing downloaded into the repo.

Staging dir: `~/workspace/bannon-playtest-fixes-staging/G-sourcing/staged/`
(42 files staged, verified below. The 137 mod clips were NOT re-copied — 384 MB
already in workspace at `bannon-modded-move-packs/decoded/`, location given in §6.)

Records read first (no duplicated work):
- `~/workspace/bannon-fixes-2k26/RECORD.md` — the gated list (§"What is still gated").
- `~/workspace/bannon-424-merge-prep/referee-check/referee-texture-from-files.md` — referee sources.
- `~/workspace/bannon-extract-decode-decrypt-all.md` — decrypt coordinator master record (4 lanes).
- `~/workspace/bannon-clips-all/` — clips coordinator: `inventory.md`, `priority-2k26.md`
  (Lane E selective decode), `name-join.md` + `name-join-table.json` (Lane F, 5,988 clips),
  `vpw2-ik.md` (Lane D retarget), `motionarea-loose.md` (bulk decode 77/78 banks),
  `portpack.md`.
- `~/workspace/bannon-2k23-pulled/MANIFEST.md` — taken as given: NO public extracted
  2K23 menu/Showcase/clips/textures exist anywhere. Not re-proved.
- `~/workspace/bannon-precracked-pull-in-all-games.md` — Tekken 383 partial, VPW2 6,291,
  TNA 0 clips play, Def Jam 0, KoC2 0. Taken as given.
- `~/workspace/bannon-decrypt-all/community.md` — 2K26 community pull (PWM 447 uploads,
  AuroraForge NT100 v2.2.25, 5 animation packs, 2 menu UI mods).

## 1. Real spinebuster / chokeslam / powerbomb clips (2K26) — ALREADY-DONE

**Verdict: ALREADY-DONE, decoded in hand in the workspace. The fix lanes can wire
these immediately — nothing needs re-decoding.**

Source: Lane E selective decode (`bannon-clips-all/priority-2k26.md`, 2026-11-23),
K26Decode `--decodebank-select` on banks already in hand. All 32 clips staged here
as byte-identical copies of `bannon-clips-all/decoded-select/landed/` (verified with
`diff -r`, 32 JSONs + `select-manifest.json`, 31,931,979 B total).

| Move | Motion | Attacker hash | Receiver hash | Receiver status |
|---|---|---|---|---|
| Spinebuster 4 | 50179 | `5A7CD27FB559D1AE` (313f, 73tr) | `A552E676C224761D` (313f, 73tr) | **FK-EVIDENCED** — hips <30 cm 58.8%, spine horiz. 61.7%, impact f126, slot (+0.184, +0.279) m. First real 2K26 spinebuster in hand. Seam-ready: `FK_RECEIVERS['spinebuster-4']` per priority-2k26 §7.1. |
| Chokeslam 1 | 50199 | `EFBEF3154604A164` (381f, 26tr) | `FA7AB72F830253B7` (381f) | Corroborated, NOT FK-evidenced (victim hips <30 cm 37%). Slot solve coherent; render eye-check owed before seam receiver entry. |
| Chokeslam 2 | 50378 | `227EDA005FAB61C7` (369f, 73tr) | `6C8115E896ADDE74` (369f) | Corroborated (35%). Render owed. |
| Chokeslam 4 | 50552 | `4535B29607195F35` (389f, 73tr) | `E59CFE9E5DAB4A86` (389f) | Corroborated, weakest (11%, slot gap −0.56 m). Check last. |
| Powerbomb 3 | 50005 | `3F0EEAFDFD146E5E` (411f, 73tr) | `89E4FEF509DF12CD` (411f) | Corroborated (24%). Render owed. |
| Powerbomb 9 | 50079 | `9E55759159BBCA75` (465f, 73tr) | `3EBCC199B04DB5C6` (465f) | Corroborated (37%). Land only the 465f pair; 8 segment variants staged for reference only. |

Already in hand before Lane E (not re-decoded): Powerbomb H-Bomb 1
`1145318C3C435AC2` (motion 55252, 407f) — the root-motion evidence; re-verified
J_Root travel 0.3787 m. H-Bomb 2 variants in the mod pack.

NOT decoded (exact locations, for the decode lane — no community source found):
Double Chokeslam 2 (m1294, bank `MotionArea_01000_01300.clips` not in hand),
Powerbomb 16 (m11753, bank `MotionArea_11750_11800.clips` not in hand). Other
named spinebusters/chokeslams/powerbombs in banks in hand are listed as alternates
in priority-2k26 §2–§3 (e.g. m50009, m50145, m50250, m50417, m50540, m50855, m50897).

**Also already-done, second source (2K19, not 2K26):** paired chokeslam clips in
Bannon format in the repo `assets/moves/clips/` — fetched from the repo and staged
in `staged/2k19/`: `CHOKESLAM.json` (519,044 B, dur 5.667 s, 24 keys),
`WRESTLING_CHOKESLAM_2.json` (33,595 B, dur 4.080 s, 32 keys) +
`WRESTLING_CHOKESLAM_2__RECV.json` (33,662 B, same dur/keys — matched pair).
Repo code search confirms 11 chokeslam entries in that index and ZERO spinebuster
entries in the 2K19 clip JSONs — 2K19 has no spinebuster clip. These are a fallback
only; the 2K26 base layer is the Lane E clips above.

## 2. Plain strike clips — jab / cross / hook / uppercut / kicks (2K26) — ALREADY-DONE

**Verdict: ALREADY-DONE, decoded in hand. Wireable immediately, with one owed
decision: the contact window (only the jab is short).**

Source: same Lane E selective decode, staged in `staged/2k26-priority/` (same 32
files as §1; the 6 strike primaries + alternates are among them).

| Button | Motion / name | Clip hash | Frames / dur | Note |
|---|---|---|---|---|
| Jab | 40034 Quick Jab | `78A4A478D2DD68C5` | 63f / 1.05 s, 73tr | Short — ready as-is. |
| Cross | 40046 Right Cross | `4737C7AEEEB58580` | 241f / 4.02 s, 73tr | Full sequence; contact window owed at wiring. Alt `473B4DAEEEB89F09` (261f). Victim variant `118845C753F79D8A` (261f) passes the strict receiver rule (76%) — knockdown receiver, staged. |
| Hook | 40001 Boxing Hook 1 | `F8E5900799971CA1` | 183f / 3.05 s, 73tr | Stepping/lunging hook (root travel 1.40 m) — render before wiring as plain button hook. |
| Uppercut | 50038 European Uppercut 6 | `CFBABD152FBEA651` | 291f / 4.85 s, 73tr | Stationary; alt `8478291E22980982` staged. |
| Kick | 40031 Roundhouse Kick 12 | `3C1904FF764EAE3A` | 211f / 3.52 s, 73tr | Alt `3C1C6AFF76519163` (201f). Victim variant `86EB72F6831602C0` staged. |
| Low kick | 50449 Repeating Low Kick | `9BAA413880789C42` | 396f / 6.60 s, **26tr** | "Repeating" — multiple kicks, not a single low kick. 26-track wiring question owed (same as Chokeslam 1). Single Low Kick 1 (m34121) is in a bank NOT in hand. |

All q-dev ≤3.3e-16, finite, lengths match (Lane E verification). The 25 STRIKE_MAP
button strikes keep the procedural pose + strike-window brick until these are wired;
never a chop for a jab. The 8 stock strike clips (chop 4662 etc.) are a separate
matter: wired-in-code only, clip JSONs not in this sandbox (see priority-2k26 §6) —
the live fetch must prove 8/8 registered; that is a deploy/proof gap, not a decode gap.

## 3. Walk / run / idle clips (2K26) — FROM-SCRATCH (named), with two already-done fallbacks

**Verdict: FROM-SCRATCH for a named, verified 2K26 walk/run/idle. No named
walk, run, or standing-idle motion exists in the 8,167-motion join, and no
verified gait loop exists. BUT two already-done fallbacks exist — see below.**

What was searched (this lane + taken as given from Lane E §5 / Lane F):
- Name join (`move-clip-linkage.json`, 8,167 motions): walk 1 hit, run 3, idle 3 —
  all false leads (a move name "Side Walk & Reverse DDT", corner idle "Cell Corner
  Looping Idle" m60560 in bank `60560_61000` NOT in hand, top-rope idles, "You
  Should Run" is a named motion, not a run cycle).
- Loop scan over 381 decoded clips (0.8–5 s): 9 walk/run-shaped candidates, all
  UNNAMED. Re-checked today against Lane F's `name-join-table.json` (5,988 clips):
  motions 10676 / 26064 / 26042 / 26043 / 26130 / 26133 still have `name: null` —
  still unnamed. Clips already decoded (in `motionarea-mega/decoded/`, now 14,507
  files; bulk decode at 77/78 banks per `motionarea-loose.md`), so the unlock is a
  render/eye-check, not a decode — cheapest path.
- 0x1F79 is NOT a walk — re-confirmed: 2K26 `F3C1559342931F79` (motion 26008, 311f,
  5.18 s, 64tr) is a long sequence with huge travel; VPW2 0x1F79 is a 16-frame fragment.
- "Idle" hits are static poses: 67 clips pass travel ≤0.05 m + closure ≤45°, but 60+
  have closure exactly 0.0° and travel exactly 0.00 m — frozen/placeholder clips,
  not breathing idle loops.

**Fallback A — ALREADY-DONE (VPW2, phase 2):** the VPW2 IK retarget (Lane D,
`bannon-clips-all/vpw2-ik.md`) is BUILT and headless-proven 53/53 through the
anim-live chain — walk, idle, run, jump, Superplex, Powerbomb Pin, Cross Armbar all
register in ANIM_LIB and fire attacker + receiver headless. Staged in
`staged/vpw2-locomotion/` (83,002 B): `VPW2_1E9A_walk.retarget.json` (49f, 0.82 s,
18 joints), `VPW2_1A92_idle.retarget.json` (10f, 0.17 s), `VPW2_1AE1_run.retarget.json`
(27f, 0.45 s), plus `retarget-manifest.json`. Caveats: VPW2 clips are position-only
with no root motion at conversion; the retarget is the fix for that, and it is the
phase-2 route, not the 2K26 base layer. NOTE the converter conflict in vpw2-ik.md §1:
the batch dir holds a v3.2 run over all 6,291 (manifest says v3.2, flip test proves it)
while the staging dir is v3.1; the retarget refuses v3.1 inputs — use the batch dir
(`bannon-vpw2-batch/clips/`), and re-push chunks 1–2 from it. False positives the
retarget lane already rejected (do NOT use): 2011/1D37/1D3A/2012–2018/2044/1B27/1C2A/
2024 (flips, not runs), 1F33 (crouch/fall), 1E9C (jump/climb), 1C48/1C51/1C38
(flips), 1A94 (frozen airborne frame), 2015 reclassified as jump.

**Fallback B — ALREADY-DONE (2K19 idle/walk, repo):** `IDLE.json` (89,175 B, dur 4 s,
24 keys) and `BOX_IDLE.json` (91,868 B, dur 6.3 s) fetched from the repo and staged
in `staged/2k19/`. Repo index also lists `DWARF_WALK`, `CROUCH_WALK_FORWARD`,
`DRUNK_WALK`, `DRUNK_IDLE_VARIATION`, `INJURED_HURTING_IDLE`, `CROUCH_IDLE_02` —
real Bannon-format clips, but stylised (drunk/dwarf/crouch), NOT neutral 2K26 gait.
Useful as a stopgap idle only, never as the 2K26 base walk/run.

## 4. 2K26 gameplay code (grapple state machine, hit detection, input buffer, locomotion state machine, camera/bloom, match-start/entrance→fight) — FROM-SCRATCH

**Verdict: FROM-SCRATCH. No already-decoded/decompiled 2K26 gameplay code exists
anywhere public. The fixes record's "none of this code is in hand" stands.**

What was searched:
- Web search "WWE 2K26 decompiled source code grapple state machine gameplay logic
  GitHub" — hits were patch notes, controls guides, gameplay videos, slider videos.
  Zero code. (One Pastebin hit was Smash Bros state enums — irrelevant.)
- Web search "\"WWE 2K\" reverse engineering decompiled gameplay code grapple hit
  detection source" — hits were recomp projects for OLD games (below), a file-format
  reversing list, fandom pages. Zero 2K26 gameplay code.
- GitHub repo search "WWE 2K26 decompile" via the connector — **0 repositories**.
- Decrypt community lane (`bannon-decrypt-all/community.md`, taken as given): "no
  public ready-made fully-decrypted 2K26 dump exists anywhere"; no community Sdb
  dump; no AnimIT move-name DB file. PWM (447 2K26 uploads), SmackTalks (2K19-era
  only), Nexus (tiny 2K26 section) hold no code. AuroraForge NT100 v2.2.25 (already
  staged in `bannon-2k26-pulled/`) is a CAK extractor/baker — a tool for getting
  files out of the game archives, NOT gameplay code.

Closest adjacent already-done things (NOT the item — different games/generations,
listed so nobody re-hunts them):
- `mikeflare007/wwe2k14-recomp` — WWE 2K14 native Windows port by Xbox 360 static
  recompilation (BSD-3). Needs the owner's own 360 copy + title update. Real gameplay
  code for 2K14, not 2K26.
- `nefariousjosiah/WWE-SVR2009-RECOMP` v2.2 — SvR 2009 native port, same pattern,
  needs own disc. Not 2K26.
- `iMrBurn/wwe12-pc`, `wwe2k15-pc` — WWE '12 / 2K15 PC recompilation projects.
- 010 Editor binary templates for WWE 2K file formats — format descriptions, not
  gameplay logic.
- In hand already, different games: Wrestling Empire engine decompiled (repo PR #140,
  92,013-line class) and Def Jam Vendetta/FFNY recomps (GPL/MIT, code only, need own
  discs) — engines for other games, not 2K26's grapple/hit/input systems.
- 2K26 gameplay DATA in hand (not code): Sdb strings, move definitions, clip
  manifests, `move-clip-linkage.json` (8,167 motions), GameTypeData. The fixes
  already ground themselves in the closest verified code held (engine's own
  `_punchBuffer`, `execGrappleMove` 12,000 ms ceiling precedent) and label the rest
  NOT IN HAND. That stays the correct posture until a decompilation effort exists —
  none does, for any 2K19–2K26 title.

## 5. Referee source files (.mcd + .tex for Referee_F_10 / Referee_2_20, shared atlas) — FROM-SCRATCH

**Verdict: FROM-SCRATCH. No already-extracted copy of these files exists anywhere
found. The VM fetch / re-extraction from `bakedfile03.cak` remains the route.**

Missing files (from `referee-texture-from-files.md`, confirmed again today):
- `bakedfile03/Characters/260_Referee_F_10/BaseModel/baseModel.mcd`
- `bakedfile03/Characters/259_Referee_2_20/BaseModel/baseModel.mcd`
- Their `.tex` colour texture sources under those character folders, plus the shared
  referee outfit atlas `Characters/_Shared/Textures/` (exact `.tex` filenames not
  recorded anywhere; only listable from the extraction itself).
- Stock scripts `texture_stock.py` / `dds_wrap.py` (rebuildable from `texture_glbs.py`).

What was searched:
- Workspace: 83 `.mcd` files on disk, all community mods (weapons, Enzo/Cass, Finn,
  Elias attires) — zero stock 2K26, zero referee. No `260_Referee_F_10` /
  `259_Referee_2_20` folders, no `bakedfile*` directories, no `_Shared/Textures/`
  anywhere in the workspace (verified by find today).
- Decrypt community lane's PWM keyword sweep (447 2K26 uploads; dump
  `pwm-scratch/pwm_2k26_search.json`): ZERO hits for "referee" across its menu/UI/
  animation/moves/tool/model/texture searches.
- Web search "WWE 2K26 referee mod prowrestlingmods referee attire download": no
  stock referee source. One adjacent lead only — see below.

Adjacent lead (NOT the files — do not mistake it for them):
- PWM "Earl Hebner Attitude Era" mod — https://www.prowrestlingmods.io/file/20261021023606788
  (fetched page text 2026-11-23). A custom HQ Earl Hebner referee model; the page
  confirms in-game refs are low-poly models combining base model + attire in one
  folder, and the mod ships a separated `.mcd` + `.mtls` + attire folder remapped to
  Referee Slot 255 attire 2. It proves referee `.mcd` files circulate as mods, but
  it is a CUSTOM model, not stock `Referee_F_10` / `Referee_2_20`, and it does not
  supply their `.tex` sources or the shared atlas. Download needs a PWM login —
  **browser step, not done here**: sign in at prowrestlingmods.io, open the URL
  above, download, check whether its texture folder contains any usable shared
  referee atlas files. Low value; the VM fetch is still the route.
- Also noted in search results: GORILLA Sweat (PAID Patreon, "every referee now
  shines with real sweat") — paid, excluded. HADY Modder "WWE 2K26 v1" full modded-game
  repack — treated as a pirated game copy route, excluded.

Next step (unchanged from the referee record): read-only fetch of the two referee
folders + `Characters/_Shared/Textures/` from the Oracle VM at
`/data/2k/extracted/2k26-subsets/bakedfile03/` (path NOT verified live — needs a
VM-side check), or re-extract `bakedfile03.cak`. Then re-run `mcd2glb.py` and
re-texture from the `.tex` sources with body as opaque JPEG.

## 6. Other gated items from the fixes record

### 6a. FK receivers for grapple moves — MOSTLY ALREADY-DONE
- **Spinebuster: DONE** — FK-evidenced receiver `A552E676C224761D` (§1). This closes
  the fixes record's gating item 4 for the spinebuster position.
- **Chokeslam 1/2/4 + Powerbomb 3/9: CORROBORATED, render owed** — victim variants
  staged (§1); they do NOT pass the strict CDG2 receiver rule, so the seam must NOT
  add `FK_RECEIVERS` entries until a render eye-check confirms them.
- **Scoop-slam: FROM-SCRATCH.** No FK-evidenced receiver, and no clip at all decoded.
  Checked today in `move-clip-linkage.json`: "Scoop Slam 6" is motion 15343, bank
  `MotionArea_15340_15350.clips`; "Reach - Scoop Slam Right/Left Shoulder" are
  motions 4712/4713, bank `MotionArea_04650_05000.clips`. NEITHER bank file exists in
  the workspace and the join table has 0 rows for motions 4712/4713/15343. Unlock:
  obtain one of those bank files, then one-motion selective decode
  (`K26Decode --decodebank-select`), then FK-evidence the receiver the CDG2 way.
  No community source for these clips was found.

### 6b. The 137 mod clip JSONs that 404 on live — ALREADY-DONE (deploy gap, not sourcing)
- The files exist decoded in the workspace: `~/workspace/bannon-modded-move-packs/decoded/`
  — 136 files (135 unique clip JSONs + manifest), 384 MB, 137 manifest rows
  (Dexter 60 + Golden 77). 27 primaries are already WIRED in ANIM_LIB (headless-proven).
  They 404 on live only because they were never deployed — the fix is landing them
  in the deploy, not finding them. NOT re-copied into staging (384 MB already in hand).

### 6c. Streaming record gaps (P2-14, M-1b crowd swap) — FROM-SCRATCH (authoring, not sourcing)
- No already-done source can exist for these: P2-14 is a code split (defer non-boot
  JS so the boot shell is ≤ ~3 MB wire) to be authored, and M-1b is a crowd-swap
  definition to be authored. The streaming record (`bannon-2k26-streaming.md`)
  already RECONCILED the rule: menu crowd = flat billboards (~3,000 tris); match
  crowd = impostors + articulated near fans + 32 KayKit front-row; the swap happens
  on match entry as part of the stream-in delta (billboard set evicted from memory,
  kept in cache). What is owed is the fixes lane defining that swap in code, not a
  hunt. P2-14 is flagged F-1 in the streaming reconciliation (part of it must move
  earlier: defer AI 133 KB, God Within 174 KB, creation suite, director, anim
  browser; menu management 340 KB stays boot).

### 6d. VPW2 IK retarget + root-motion re-conversion — ALREADY-DONE (retarget built)
- The retarget is BUILT and headless-proven 53/53 (`bannon-clips-all/vpw2-ik.md`,
  Lane D): `vpw2_ik_retarget.py` v1.0.0 + `BANNON_VPW2_RETARGET.html` + chain test.
  Walk/idle/run staged in §3 Fallback A. This closes gating item 7 as a build —
  what remains is landing it (merge route) and the v3.1/v3.2 re-stage note in §3.
  It does NOT close the 2K26 locomotion gap (§3): VPW2 is phase 2, never the 2K26
  base layer.

## Staged files (verified)

`~/workspace/bannon-playtest-fixes-staging/G-sourcing/staged/` — 42 files:
- `2k26-priority/` — 32 clip JSONs + `select-manifest.json` (31,931,979 B). Byte-identical
  copies of `bannon-clips-all/decoded-select/landed/` (`diff -r` clean). Every JSON
  parses; each carries `ok`, `clip_hash`, `motion_id`, `move_name`, `frames`, `fps`.
  Spot sha256 (first 16 hex): spinebuster attacker `5A7CD27FB559D1AE.json`
  `e02fe0a4a82c6570…`, receiver `A552E676C224761D.json` `9d87fb94a358b888f8f4…`.
- `vpw2-locomotion/` — 3 retargeted clips + `retarget-manifest.json` (83,002 B).
  Each parses with `format`, `file_id`, `role`, `dur`, `fps`, `frames`, `joints` (18).
- `2k19/` — 5 files fetched from the repo `mhvnsnt/Bannon` `assets/moves/clips/` via
  the GitHub connector (767,344 B). Each parses with `dur` + `keys`:
  `CHOKESLAM.json` (519,044 B, 5.667 s, 24 keys), `WRESTLING_CHOKESLAM_2.json`
  (33,595 B, 4.080 s, 32 keys), `WRESTLING_CHOKESLAM_2__RECV.json` (33,662 B,
  4.080 s, 32 keys), `IDLE.json` (89,175 B, 4 s, 24 keys), `BOX_IDLE.json`
  (91,868 B, 6.3 s, 24 keys).

## Browser steps owed (not done — no live browser in this lane)
1. PWM login → https://www.prowrestlingmods.io/file/20261021023606788 (Earl Hebner
   referee mod) — check only whether its texture folder holds any shared referee
   atlas files. Low value; does NOT replace the VM fetch in §5.
2. Live-fetch proof for the 8 stock strike clips (8/8 registered on the live build)
   — proof gap, not a sourcing gap (§2).
