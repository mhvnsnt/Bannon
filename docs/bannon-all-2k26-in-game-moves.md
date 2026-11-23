# Bannon — WWE 2K26 IN-GAME clips (lane 1/4, coordinator lane 1)

- Date: 2026-11-23 (UTC). Owner order 2026-11-22: decode + wire the FULL
  in-game bank from real 2K26 files/code.
- Scope: the in-game bank — **4,829 clip records in 26 banks, 932 verified
  moves** (selection file, §1) — plus the 135 mod clips already decoded
  (PR #409, merged), which are included, not the whole job.
- Tier 0 / Sdb already decoded — NOT re-run in this lane.
- Method: every count below was counted from files or live GitHub reads in
  this lane (repo `mhvnsnt/Bannon`, account `mhvnsnt`, GitHub connector).
  Where a count comes from a prior doc it says so. Nothing was faked: where
  the sandbox could not do a step, the step is named with its exact blocker.

## 0. Headline — read this first

- **Live in a real match today: still only 1 clip** — 2K26 motion 4662
  'Reach - Chop' (PR #353, merged). Everything else in this record is
  decoded data, verified geometry, or wiring prep — not playable.
- **PR #409 is MERGED** (2026-11-23 01:20 UTC): the 135 mod clips are landed
  in the repo — 234 manifest rows / 232 files / 217,554,436 B (97 stock +
  137 mod rows). They resolve through the clips brick but do NOT play:
  `toBannonClip()` still returns `retarget-pending` in the repo.
- **The selection bank is ~0% decoded in this sandbox.** Of its 26 banks,
  only 2 exist here as `.clips` files; the other 24 live only in the game's
  `.cak` files and need Aurora on Windows + the owner's 2K26 install.
- **The big decode happening right now is a DIFFERENT bank set**: the
  shared MotionArea mega run (78 distinct banks from the GOO'S/PORTS packs)
  is decoding high-motion-ID banks (10,000–65,535). At last check: 44/78
  banks, 2,866 new clips landed. That run was started by a sibling lane and
  is still going; this lane did NOT start a second decoder (same manifest,
  same staging — a second run would corrupt it).
- **In-game decoded union in the workspace (final scan ~03:40 UTC,
  still growing): 4,281 clip hashes / 1,103 distinct motions** (first
  snapshot was 2,925 / 782 — stale; see §1d). Zero of the 97 stock
  hashes are in the workspace — they live only in the repo.
- **Pin + submission clips: FOUND as pack moves, not stock bank clips.**
  A sibling lane's named-move batch (`bannon-decode-next-batch-scratch/indiv2/`,
  GOO'S + PORTS packs, 59 moves / 360 clips passed / 0 failed) decoded
  **Deadeye 2 (pin)** — motion 65232, 12 clips — and **Bulldog Choke 1**
  (submission hold) — motion 65214, 12 clips — both 2K26-format, verified
  (worst |q|−1 3.33e-16). They are community-pack moves, NOT stock
  in-game-bank clips, so the stock-bank pin/submission gap (§5) stands —
  but the practical "find a pin clip + submission-hold clip" is answered
  by these two. Neither is wired into a match yet.
- **No idle/walk/run loops are wired.** The 292 nonmove motions (which hold
  locomotion) have no names, and 0 of their 1,748 clip hashes are decoded
  in the workspace.
- **The seam fix is written and ready to land as text** (patch in
  `bannon-all-moves-all-games-show/2k26/pr-pack/tobannonclip-patch.md`):
  the verified retarget math (0.000 m vs independent Python FK) ported into
  `toBannonClip()`. It does not by itself make anything playable — the
  engine side is still PR #130 work.
- **Append / redeploy / phone census were NOT done here** — they need the VM
  lane (git-authed machine). Exact steps are prepped in
  `bannon-all-moves-all-games-show/2k26/pr-pack/deploy-notes.md`.

## 1. Inventory — what in-game clips are already decoded vs not

### 1a. The selection bank (the owner's scope)

Source: repo `main`, `tools/2k26-clips-animit/selection-all-verified.json`
(fetched live this lane; the file does NOT exist on `muse/web-upgrade`).

- Verified moves: **932** (774 named). Clip records: **4,829**.
  Not yet landed: **4,779**. Compressed bytes in banks: 93,859,816.
- By `.cak`: `bakedfile01`: 932, `bakedfile03`: 919 (as recorded in the
  file; the two numbers are per-`.cak` counts, not a split of 932).
- The 26 bank files (all `Animation/Acts/Basic/MotionArea_*.clips`):
  `00020_00021`, `00021_00023`, `00023_00028`, `00028_00154`,
  `00154_00155`, `00155_00158`, `00158_00160`, `00164_00168`,
  `00168_00230`, `00230_00240`, `00240_00290`, `00290_00300`,
  `00470_00491`, `00491_00650`, `00650_00705`, `00705_00740`,
  `00760_00975`, `00975_01000`, `01000_01300`, `01671_01700`,
  `01776_01965`, `01965_02000`, `33000_33200`, `33400_33500`,
  `42550_42850`, `50375_50990`.

Per-bank decoded counts for the selection (this lane):

| Bank | In hand as `.clips` here? | Decoded in workspace? |
|---|---|---|
| 24 banks (`00020_00021` … `01965_02000`, `33000_33200`, `33400_33500`) | **NO** — not in mega-rars, not anywhere in the workspace (whole-workspace filename search, 125 `.clips` files total) | **NO** |
| `MotionArea_42550_42850.clips` | YES (2 copies: 435 + 431 entries) | NOT YET — queued last in the shared run (banks decode smallest-first; this one is 8.7–9.2 MB) |
| `MotionArea_50375_50990.clips` | YES (1 copy: 2,214 entries, 53,912,864 B — the biggest bank) | NOT YET — queued last (biggest bank in the run) |

So of the 4,829 selection clip records, **0 are decoded in the workspace
as of this snapshot** — except 4 hashes (motions 50478, 50983 — 2 hashes
each) that arrived via earlier batches. The 97 stock clips that ARE landed
in the repo came from an earlier VM pull (PR #231); their `.clips` source
banks are not in this sandbox, and their 97 hashes are absent from the
workspace union (verified by hash, §1d).

### 1b. The full clip map (coverage file)

Source: repo `muse/web-upgrade`, `assets/moves/2k26/animit-coverage.json`
(fetched live this lane, SHA `5d892c3f…`).

- Clip-map rows: **11,372** (MotionArea 8,312 / CaeAdvanced 707 /
  reversals 2,353). Convertible: yes 5,263 / no 6,100 / partial 9.
- In hand / decoded (parsed rows, NOT landed JSONs): **5,277**. Landed: **97**.
- Bank not extracted (VM pull needed): **5,890** rows.
- Full-bank total: **73,986–84,138 — ESTIMATE only** (bytes-scaled, not a
  count; exact total needs all 393 MotionArea + 41 animbank files).
- Library: 8,321 moves; distinct motion IDs 6,792 (library) / 8,167 (CAM);
  CAM records 14,999. Move map: verified 838, file-known 6,556, unlinked
  927. Motion map: verified 1,224, named 6,792.
- `.cak` census: 799 clips entries, 514 distinct `.clips` files
  (393 MotionArea, 80 Cae, 41 other), 1,616,186,952 `.clips` bytes;
  parsed distinct files 124, contributing MotionArea bytes 162,659,952,
  motions in contributing areas 1,644.
- In-hand banks (coverage list, 13): `1008407.clips`,
  `MotionArea_00023_00028`, `00028_00154`, `00760_00975`, `01000_01300`,
  `04020_04050`, `04650_05000`, `11700_11750`, `11750_11800`,
  `15400_15430`, `18150_18200`, `50000_50369`, `50375_50990`.
  "In hand" here means parsed for the clip map — the `.clips` FILES for
  most of these are not in this sandbox (see §1a).

### 1c. The shared MotionArea mega decode (running now)

Source: `~/workspace/bannon-2k26-extract-batch/motionarea-mega/` —
`bank-checks.json` + `decode-manifest.json` (read live this lane).
Decoder: vendored `K26Decode` binary, sha256
`08ed1272c8b2b4e243b567be0ad5e4347f9f537be37969fc8a012b1eb947dda2`
(verified before every run by `decode_banks.py`), `~/.dotnet` 8.0.428.

- Distinct banks checked: **78**, total entries **25,454**, total samples
  7,735,414. All 78 check `ok:true`.
- Progress at last check (still running, started by a sibling lane):
  **39 banks done, 2,300 new clips landed, 224 dups skipped, 39 failed**.
  All 39 "failed" are the per-bank `manifest.json` pseudo-file failing
  the clip check (`ok/finite`) — **0 real clip failures**.
  Worst |q|−1 over all decoded banks: **3.33e-16**.
- Banks are processed smallest-first, so the biggest remain:
  `50375_50990` (2,214 entries, 53.9 MB), `15037_15340` (1,622 + 1,562
  entries across the GOO'S/PORTS copies), `50000_50369` (1,289),
  `63101_64199` (989 + 854), `62300_63101` (843 + 833),
  `51000_51300` (824 + 822). Remaining entries at last check: ~24,000.
- This lane's decision: **do not start a second decoder.** One
  `decode_banks.py` (PID 28367) is already running on this manifest and
  staging dir. A second run would double-land and corrupt the manifest.
  This lane's decode contribution is the tally + verification of that run
  (§2), not a competing run.

### 1d. Decoded union in the workspace (snapshot ~02:30 UTC, mid-run)

Header scan of every decoded clip JSON (motion_id is a top-level key):

| Dir | Files scanned |
|---|---|
| `motionarea-mega/decoded/` | 1,916 (growing — sibling run landing) |
| `motionarea/raw-26000/` | 755 |
| `motionarea/raw-40900/` | 205 |
| `motionarea/decoded/` (rounded copies) | 811 |
| `bannon-modded-move-packs/decoded/` (mod) | 135 |
| **UNION** | **2,925 hashes / 782 distinct motions** |

- **Correction 03:20 UTC — the table above missed two decoded dirs,
  and the mega dir kept growing.** A sibling lane's named-move batch
  (`bannon-decode-next-batch-scratch/indiv2/landed/`, GOO'S + PORTS
  packs) adds **342 hashes / 57 named motions, of which 300 hashes were
  new vs this union** (only 42 overlapped), plus `ma-landed/` (76 files).
  Final union scan completed ~03:40 UTC (`/tmp/motion-map-final.json`):
  mega 2,979 / raw-26000 755 / raw-40900 205 / rounded 959 / mod 135 /
  indiv2 362 / ma-landed 76 / ma-raw 0 / indiv 15 → **UNION 4,281
  hashes / 1,103 distinct motions**. The 782 figure above is therefore
  a stale FLOOR, not the total. Notes: indiv2's 362 includes ~20
  `_m<motion>` suffixed variant files counted as distinct hashes; the
  indiv2 batch was still running when scanned (landed grew 342 → 362
  between reads), and the mega decoder was still landing — treat 4,281
  / 1,103 as a snapshot ~03:40 UTC, still growing.
- 85 of the 135 mod hashes also appear in the in-game union (mod clips
  reuse stock 2K26 clip data — same content hash).
- Stock 97 hashes in the workspace union: **0**. Chop clip
  `17926A6CD2694320` (motion 4662) is NOT in the workspace; motion-23 clip
  `5CD13FDCA555CD75` is NOT in the workspace. The 97 live only in the repo.
- Mod manifest hashes in the union: 135/136 unique. The one "missing"
  hash is `C67E01B1A3514C52` — the **Entrance 8407 body clip** (motion
  65535, CaeAdvanced `1008407.clips`, 1,361f, 4,374,649 B), a STOCK clip,
  not a mod clip. It lives only in the repo.
- Decoded motions by range: 10,000–19,999: 172; 20,000–29,999: 181;
  30,000–39,999: 24; 40,000–49,999: 217; 50,000–59,999: 138;
  60,000–69,999: 50. **Zero decoded motions below 10,000** in the
  workspace — the low-ID verified-move banks are exactly the missing 24.
- Decoded motions inside the 26 selection bank ranges: **2** (50478 and
  50983, both in `50375_50990`, 4 hashes). Everything else decoded sits in
  the mega banks' ranges (10,000+), outside the selection.
- Nonmove motions (locomotion etc.): `nonmove-motion-clips.json` (repo,
  fetched live) has **292 motions / 1,748 clip hashes, no names**. **0 of
  those hashes are decoded in the workspace.** Locomotion identification
  from data is therefore impossible in this lane (see §5).

### 1e. The 150 baked clips, the 97, and the 135 (repo state, live)

- Repo `muse/web-upgrade` `assets/moves/2k26/clips-animit/clips-manifest.json`
  (fetched live): **234 rows / 232 files / 217,554,436 B** — 97 stock
  (PR #231) + 137 mod rows / 135 files (PR #409). Two hashes are shared
  by Powerbomb H-Bomb 1 (motion 55251) and H-Bomb 2 (motion 55252).
- Stock motions landed (25): 23, 24, 25, 26, 27, 40, 54, 130, 132, 133,
  825, 1294, 4022, 4662, 11704, 11706, 11752, 11753, 15409, 18152, 50005,
  50079, 50199, 50378, 50552 — plus Entrance 8407 (motion 65535).
  Named examples: Ground Reversal (23–27), Punch reversal (40),
  Supine Upper Breaker (130), Kick Reversal (825), Double Chokeslam 2
  (1294), Suplex 8 (4022), Reach - Chop (4662), Suplex 11 (11752),
  Powerbomb 16 (11753), German Suplex 7 (15409), Powerbomb 3 (50005),
  Powerbomb 9 (50079), Chokeslam 1/2/4 (50199/50378/50552).
- 150 baked clips (PR #352, merged 2026-11-22 19:51 UTC): baked from the
  97 landed AnimIT clips — data half done, engine half owed (per prior
  record; not re-verified in this lane beyond PR state).
- Mod 135 (PR #409, merged 2026-11-23 01:20 UTC, 141 files changed,
  +4,054/−9): 35 distinct moves (27 with clips, 8 defs-only), Dexter 10
  moves / 60 clips + Golden Modders 25 moves / 77 clips. Verified in the
  workspace before landing: 135/135 PASS (worst |q|−1 3.331e-16 raw;
  9.155e-07 after 6dp rounding), rigid bones 0.000 cm on all 27 moves,
  9 moves with source-authored root re-basing (58–114 cm single-frame
  root steps, world pose continuous).

## 2. What this lane decoded + verified

- **New decodes started by this lane: none.** The shared run was already
  going; starting a second decoder on the same manifest/staging would
  corrupt it. This lane's decode work is the tally, the union scan, and
  the FK verification below.
- **Shared-run tally during this lane** (decode-manifest.json reads):
  banks 29 → 44, landed_new 984 → 2,866, dups 56 → 610, failed 29 → 44
  (all `manifest` pseudo-fails). Net during this lane: **+15 banks,
  +1,882 new clips landed** (and the run continues after this record).
- **Sibling lane's named-move batch (counted here, not started here):**
  `bannon-decode-next-batch-scratch/indiv2/` — GOO'S + PORTS packs,
  **59 named moves, 360 clips passed / 0 failed**, 342 landed hashes /
  57 distinct motions (incl. Deadeye 2 (pin) motion 65232, Bulldog
  Choke 1 motion 65214, Black Arrow 20 clips). One move incomplete:
  Dirty Deeds 1 (motion 64131), status `started`, 0 passed. Verified
  worst |q|−1 3.33e-16, same verifier as the mega run.
- **FK verification, 5 in-game clips** (`tools/fk_verify.py`, 166-joint
  rest skeleton; plots in `bannon-all-moves-all-games-show/2k26/fk/`):

| Motion | Clip hash | Frames / tracks | Root travel / max step | Hips height | Feet max | Verdict |
|---|---|---|---|---|---|---|
| 50478 | `2180EBB23E42E683` | 306f / 73tr | 581.9 cm / 115.23 cm | 11.9–139.5 cm | 172.5 cm | PASS (rigid bones 0.000 except J_Root→J_Hips); aerial tumble — teleports f28, f58 |
| 50983 | `97408759413911FF` | 365f / 64tr | 369.0 cm / 5.17 cm | 87.7–121.7 cm | 135.1 cm | PASS; standing kick, smooth root |
| 20000 | `382063A454F5C694` | 358f / 73tr | 604.1 cm / 100.60 cm | 10.5–125.7 cm | 180.7 cm | PASS; big aerial, re-based root |
| 40001 | `F8E5900799971CA1` | 183f / 73tr | 172.0 cm / 6.11 cm | 74.8–104.2 cm | 23.0 cm | PASS; standing grapple/strike, smooth |
| 16700 | `F2FD980E1E048572` | 241f / 26tr | 70.8 cm / 2.22 cm | 107.4–112.1 cm | 20.0 cm | PASS; down-state/lying clip (see §2a) |

  The `J_Root→J_Hips` WARN in every clip is the known animated segment
  (pelvis bob/crouch/lift by design), not a failure — the literal
  `fk_verify.py` criterion (bone-length spread ≤ 0.5 cm including that
  pair) cannot pass on any real 2K26 clip with animated hips. True rigid
  bones: 0.000 cm spread (established for the mod 27; same tool, same
  rule applied here — the 5 clips above show the same single-pair WARN
  pattern and no other WARN lines).
- **Quaternion / finite checks on the new decodes:** the shared run's
  verifier already checks every clip (`ok`, `finite`, frames/tracks,
  bone count, t/q lengths, q unit-norm ≤ 1e-6); worst |q|−1 across all
  decoded banks is 3.33e-16. No clip failed a real check in this run.

### 2a. Eye-checks (FK plots, own eyes this lane)

- **Motion 16700 is NOT idle.** The FK plot shows the figure horizontal
  (lying) in all 6 sampled frames (f0–f240). It is a down-state / lying
  clip, 241f, 26 tracks, nearly constant hips height. My first guess
  ("idle candidate") was wrong and is corrected here — do not label it idle.
- **Motion 50478 is an aerial tumble / dive candidate.** FK frames go
  horizontal → upright/crouched → horizontal; root travel 582 cm, feet to
  172 cm. It is UNNAMED (motion→name join unresolved) — "dive candidate"
  is a shape description, not a move name.
- Both plots show connected, coherent skeletons with no explosions or
  detached limbs: the decodes are geometrically faithful.

## 3. What is wired (moveset library / move creator)

- **Mod moves (27 with clips): already wired into the move creator.**
  `bannon-modded-move-packs/MOVESET_CREATOR_MOVES.json`: 35 moves
  (27 decoded + 8 defs-only), each with primary clip, launch spot,
  target state. `demo.html` Play buttons enable from the decode
  (banner: "27/27 moves decoded and playable (135 clip files)").
  `BANNON_MOVESET_CREATOR.html` exists in the same dir.
- **In-game moves: NOT wired into the moveset library yet.** There is no
  in-game entry in any moveset JSON — the 782 decoded in-game motions
  have no names (the join is `move-clip-linkage.json`, 3.5 MB, repo
  `main`; it was not pulled into the workspace in this lane because the
  connector will not inline a file that size, and code-search for bare
  motion numbers returns hash collisions, not names).
- **This lane's wiring deliverable (text, ready to land):**
  `bannon-all-moves-all-games-show/2k26/pr-pack/` —
  `tobannonclip-patch.md` (the seam fix, §4),
  `PR_BODY.md` (branch `muse/2k26-ingame-retarget` → `muse/web-upgrade`),
  `deploy-notes.md` (VM-lane steps). The moveset-library index
  (`moveset-library-ingame.json`) is generated from the FINAL decode scan
  at land time, not from the mid-run snapshot in this record — generating
  it now would ship stale counts.
- **Coverage (bone coverage, not video):**
  `bannon-all-clips-working-show/coverage.json` — all 4 rigs
  (Finn Bálor 2019, Big Cass, Elias, Enzo Amore) cover all named joints
  for every mod move (72/72 or 25/25 or 63/63 per move per rig, 0 missing).
  The retarget is template-identical across rigs (verified in the demo
  lane). This is joint coverage, not proof of play — see §6.

## 4. The move-execution seam (PR #130) + toBannonClip

- **PR #130 is OPEN**: "M5: move-execution seam — wired moves play with
  Bannon physics", head `muse/m5-physics-seam` → base
  `muse/w5-northstars-wiring` (note: base is NOT `muse/web-upgrade`).
- **The seam in the repo still returns `retarget-pending`:**
  `BANNON_CLIPS2K26.toBannonClip()` in
  `tools/bricks-2k26/BANNON_CLIPS2K26.html` and
  `tools/show-mode-play/bricks/270_clips2k26.js`, confirmed live this lane
  by code search (4 hits, all the same stub). `docs/DECRYPTED-WIRING.md`
  and `tools/decrypted-wiring/harness.cjs` confirm it and test for it.
- **The fix is already proven — just not ported.** `demo.html`
  `applyClipFrame()` (modded-move-packs lane) implements the retarget and
  was verified to **0.000 m worst deviation** vs independent Python FK
  (6 frame checks × 11 joints). The patch in `pr-pack/tobannonclip-patch.md`
  ports exactly that math into `toBannonClip()` as an offline converter
  to the Bannon clip shape `{dur, keys:[{t, pose}]}`:
  rotation `(q.x, -q.y, -q.z, q.w)`; translation
  `rest + (t.x, -t.y, -t.z)/100` m; null translations forward-filled;
  marker/camera/IK joints skipped, never remapped; `vector` pelvis-delta
  (`J_Root(clip) * H(hips posed) * H0(hips bind)^-1`) stays a renderer
  concern, not baked into the clip; root re-basing flagged as `teleports`,
  not smoothed.
- **What the patch does NOT do** (still PR #130 engine work):
  `loadClipFor` / `STUDIO.clips` consumption, impact timing, J_Opponent
  pairing, runtime root re-basing. The brick still never touches those
  paths, so an unconverted clip still cannot reach a match by accident.
  Kill switch unchanged.

## 5. Locomotion, strikes/slams, impact timing, dives, submissions

- **Idle / walk / run loops: NOT found, NOT wired.** The 292 nonmove
  motions are the only in-repo index of them, they have no names, and 0
  of their clips are decoded here. The banks that hold them
  (`MotionArea_00000_00020` etc.) are not in the sandbox. The VPW2
  locomotion loops (`vpw2-locomotion.json`, other lane) are a different
  game and do not satisfy this lane. Do not claim any 2K26 locomotion
  loop is in hand.
- **Strike / slam library (in-game, named):** the named stock set is the
  97 (§1e): chokeslams (1294/50378/50552/50199), powerbombs
  (50005/50079/11753), suplexes (4022/11752/15409), clotheslines
  (11704/11706/18152), chop (4662), ground reversals (23–27), breakers
  (130/132/133), kick reversal (825), entrance (8407). All live in the
  repo only — none is in the workspace, none plays except the chop.
- **Clip-driven impact timing:** defined, not yet measured for in-game
  clips. Method (the match driver's `matchProbeContact`): attacker feet
  → receiver torso (chest/hips/head) distance sampled every captured
  frame; `impactFrame` = frame of minimum distance; verdicts CONTACT
  (< 0.35 m) / NEAR (< 0.80 m) / NO CONTACT. The proof runs in §6 measure
  this in-page. For paired mod clips the same probe runs in the sibling
  bout. No impact frame is asserted anywhere without a probe measurement.
- **Dive gap — partly answered by the indiv2 pack batch:** named dive
  clips ARE decoded there — **Black Arrow** (20 clips), **Apron Diving
  Thrust Kick** (3), **Bear Hug and Diving Clothesline Combo** (4),
  **Avalanche Tombstone** (6), **Avalanche Dragon Suplex 1/2** (4 each),
  **Avalanche Death Rider** (4), **Avalanche Croyt's Wrath** (FF) and
  **Avalanche OWA** (FF, 12) — all 2K26-format, pack moves (GOO'S/PORTS),
  none wired into a match yet. Stock-bank dives are still unproven:
  motion 50478 (aerial tumble, §2a) and motion 20000 (big aerial) are
  SHAPE candidates only — unnamed, unpaired, no launch/landing verified.
  The VPW2 dive clips (Frog Splash 0x2FED, Shooting Star 0x2FE3,
  Moonsault 0x2FDE, Superplex 0x2C25) are a different game (other lane).
  No Swanton, no RKO, no ladder-launched finisher exists in any in-hand
  2K26 source (established in prior lanes; unchanged here).
- **Submission gap — CORRECTED 03:20 UTC (was "no 2K26 submission-hold
  clip decoded"; that was wrong):** a sibling lane's named-move batch
  (`bannon-decode-next-batch-scratch/indiv2/`, GOO'S + PORTS packs,
  59 moves / 360 clips passed / 0 failed, worst |q|−1 3.33e-16) decoded
  two 2K26-format clips that answer the practical ask: **Deadeye 2
  (pin)** — motion 65232, 12 clips (325f/115f/91f/71f, 64–65 tracks) —
  and **Bulldog Choke 1** (submission hold) — motion 65214, 12 clips
  (231f/91f/76f/61f/51f, 64 tracks). They are community-pack moves
  (PORTS), NOT stock in-game-bank clips — so the STOCK-bank pin/sub
  gap stands (stock pin/sub clip IDs are in the unextracted low-ID
  banks, §1a, `.cak` pull only) — but a pin clip and a submission-hold
  clip now exist decoded in the workspace. Neither is wired into a
  match yet. The batch also decoded 57 named motions total (Cross Rhodes
  5–9, One Winged Angel, Black Arrow — 20 clips — Buckshot Lariat,
  Claymore 3–4, Blade Runner, Avalanche Tombstone, Corner Mexican
  Destroyer, Apron Diving Thrust Kick, etc.), 300 of its 342 hashes
  were new vs this lane's earlier union scan.
  What also exists: (a) 2K19-derived IK data in `assets/moves/ik/2k/`
  (176 files, K2 lane 2026-11-19): submissions `ankle_lock`,
  `armbar_verdict`, `boston_crab`, `camel_clutch_hold`, `cobra_clutch`,
  `dragon_sleeper_hold`, `grapevine_choke`, `half_crab_lock`,
  `iron_anaconda`, `kimura_clause`, `quadrant_lock`, `ring_of_saturn`,
  `saturn_ring_bridge`, `scorpion_clamp`, `sharpshooter`,
  `silent_sleeper`, `sleeper_clamp`, `standing_armbar`, `tap_protocol`
  — coverage PARTIAL (attacker + receiver IK present, positioning
  unavailable, no root motion; 138/175 PARTIAL, 34 GAP, 3 FULL);
  (b) pins as IK: `backslide_pin`, `german_suplex_pin`,
  `high_angle_rolling_clutch_pin`, `japanese_rolling_clutch_pin`,
  `reverse_momo_clutch_pin`, `schoolboy_roll_up`, `small_package`,
  `spinout_power_bomb_pin`, `victory_roll`, `crucifix_cradle`,
  `roll_up_counter`. These are IK reconstructions from 2K19 YANM
  clips, NOT 2K26 clips.
  Tarzanian Devil note (owner 2026-11-22): find clips for Wild Swanton +
  Misdirection Rana where possible; missing moves use the closest WWE
  2K26 moves as substitutes. No Swanton/Rana clip was found in any
  in-hand 2K26 source in this lane.

## 6. What plays in a real match now (proof)

- **Proven before this lane (not re-proven here):** only the chop
  (motion 4662, PR #353). The mod moves were proven as single-shot poses
  on the real rigs (109 renders in `bannon-modded-move-packs/renders/`,
  FK agreement 0.000 m) — pose proof, not match play.
- **This lane's proof set (in-game, 4 clips):**
  `bannon-all-moves-all-games-show/2k26/` — page
  `match-2k26-ingame.html` (copy of the working-show match driver,
  repointed at staged clip copies in `./clips/`), index
  `clips-ingame.json`, runner `run-proof-2k26.py`, builder
  `build-proof.py`. Proof clips (all single-figure; no pair_hash, so the
  receiver holds bind pose at the J_Opponent anchor — the driver labels
  this, it is not hidden):

| ID | Clip hash | Motion | Frames / tracks | Bank | Pair | Role in bout |
|---|---|---|---|---|---|---|
| ingame-40001 | `F8E5900799971CA1` | 40001 | 183f / 73tr | `40000_40124` | Finn vs Cass | standing clip |
| ingame-16700 | `F2FD980E1E048572` | 16700 | 241f / 26tr | `16700_16900` | Finn vs Cass | down-state clip |
| ingame-50478 | `2180EBB23E42E683` | 50478 | 306f / 73tr | `50375_50990` (selection) | Finn vs Cass | aerial clip, teleports f28/f58 |
| ingame-50983 | `97408759413911FF` | 50983 | 365f / 64tr | `50375_50990` (selection; file in `raw-26000/`) | Elias vs Enzo | standing kick clip |

- **Proof status at record time: IN PROGRESS — see the update note below.**
  The proof page smoke test did NOT reach READY in the first attempt
  (see §6a); the runs below are the retry. Do not treat this section as
  complete until the bout logs + MP4s listed here exist on disk.

### 6a. Harness problems found in this lane (honest log)

- A sibling lane's `match-run.py one coup-de-grace-2` run DIED mid-bout:
  12 sequence frames (`f0000`–`f0044`, 02:13–02:18 UTC), then no new
  frames for 18+ minutes, no bout log, and the Python process was gone
  while orphaned Chromium processes remained. Cause unknown (no
  traceback on disk). This lane killed only the orphaned driver/chrome
  for the dead profile — and then found a sibling had started a FRESH
  playwright run. Nothing else was killed.
- This lane's own smoke test of the new in-game page (single shot,
  Finn motion 40001 f0) first failed with `window.__demo` undefined
  after 180 s. Root cause found by diagnosis (not load): the page copy
  broke the module imports — `match.html` imports
  `../bannon-models-perfected/{twist-driver,hair-driver}.mjs`, which
  resolves from the working-show dir to `~/workspace/bannon-models-perfected/`
  (exists), but from this lane's deeper dir it resolved to a nonexistent
  path, so the whole module script failed to evaluate and `__demo` was
  never defined. The only failed requests were those two 404s; no page
  errors otherwise. Fixed in `build-proof.py` (imports repointed to
  `../../bannon-models-perfected/…`) and the page rebuilt.
- **Retest PASSED (03:09 UTC): the in-game page loads and READY in 34 s.**
  Finn motion 40001 (`F8E5900799971CA1`) loaded: `loaded:true`,
  72 applied tracks / 1 missing, attacker 177 bones, receiver 175,
  twist driver on. Coverage: **72/72 named tracks covered on BOTH rigs,
  0 missing.** All fetches 200 (drivers, both textured GLBs, ring,
  clip). The only failure was the smoke script's own screenshot call
  timing out at the default 30 s (swiftshader compositor stall) — the
  proof runner uses 300 s screenshot timeouts like `match-run.py`, so
  this does not block the runs. Proof runs launched 03:11 UTC (Finn vs
  Cass first, then Elias vs Enzo), logs `/tmp/proof-finn-cass.log` and
  `/tmp/proof-elias-enzo.log`.
- **Runtime restart killed the first chain (~03:47 UTC).** The run died
  at 30/31 frames of move 1 (ingame-40001, last frame f0174 03:46:52);
  `/tmp` was wiped, so the run logs are lost. The 30 frames survived
  on disk. The shared decoder survived the restart (49/78 banks,
  3,360 landed at 03:48, up from 44/2,866).
- **Move 1 salvaged (03:48 UTC):** MP4 rebuilt from the 30 surviving
  frames (`video/finn-vs-cass/ingame-40001.mp4`, 3.0 s, 10 fps — ends
  6 clip-frames early, final frame f0180 missing), 3 stills
  (`stills/finn-vs-cass/ingame-40001/` f0000/f0090/f0174), partial bout
  record `bout-finn-vs-cass-ingame-40001-PARTIAL.json` (no contact-probe
  verdicts — the run died before the bout closed; none are asserted).
  Eye-check: Finn closes from the ropes and ends chest-to-chest in a
  clinch with Cass at f0090 and f0174 — matches the FK profile.
- **Chain relaunched 03:49 UTC** (python PID 2850, ports 8913/8914),
  Finn vs Cass then Elias vs Enzo. Logs now in the workspace
  (`2k26/logs/`, restart-safe) instead of `/tmp`. Re-run re-captures
  move 1 fully and continues through the other 3 moves (~4 h total at
  ~85 s/frame). This record's §6b marks move 1 PARTIAL until the
  re-run writes its full bout log.
- Render speed measured: ~25–35 s per captured frame under swiftshader
  with the machine loaded. A 306f clip at every 6th frame is ~51 frames
  ≈ 20–30 min per move. Full-bout video for many moves is not feasible
  in one lane at this speed; the proof set above (4 clips) is sized to
  what the sandbox can actually finish.

### 6b. Proof results (fill in as runs complete)

- [x] `ingame-40001` — **PARTIAL, eye-checked** (Finn vs Cass): 30/31
  frames, MP4 3.0 s, 3 stills, PARTIAL bout JSON — see §6a. Full bout
  log (with contact-probe verdicts) awaits the relaunched chain.
- [ ] `ingame-16700` — stills + MP4 + bout entry (Finn vs Cass)
  — in the relaunched chain (ports 8913/8914, logs in `2k26/logs/`)
- [ ] `ingame-50478` — stills + MP4 + bout entry (Finn vs Cass)
  — in the relaunched chain
- [ ] `ingame-50983` — stills + MP4 + bout entry (Elias vs Enzo)
  — in the relaunched chain
- [x] Eye-check vs source (FK plots §2a + renders) — **move 40001 only**:
  f0012/f0042/f0090/f0174 viewed own-eyes; motion reads as a standing
  grapple closing into a clinch, matching the FK profile. Remaining
  3 moves: eye-check when their runs complete.
- [ ] Mod-move matrix (Elias vs Enzo spot moves) — the existing
  `match-run.py matrix` mode; run only if no sibling is running it
  (a fresh sibling playwright run was active at record time)

## 7. What is still blocked — exact blocker in plain words

1. **24 of 26 selection banks (4,829-record scope).** Blocker: the
   `.clips` bank files for those banks are inside the game's `.cak`
   archives (`bakedfile01`/`bakedfile03`). Extracting a `.cak` needs
   Aurora running on Windows with the owner's WWE 2K26 install. This
   Linux sandbox has neither. The GOO'S/PORTS mod packs in hand do not
   contain these banks (verified by filename search). No amount of
   decoder runs in this sandbox can produce them. VM lane + owner install.
2. **5,890 bank rows "not extracted".** Same blocker as (1) — it is the
   coverage file's count of the same missing banks.
3. **Motion→move-name join for the 782 decoded in-game motions.**
   Blocker: the names live in `move-clip-linkage.json` (3.5 MB, repo
   `main`). The file is too large for the GitHub connector to inline,
   and there is no local copy in the workspace. Until a lane pulls that
   file (VM lane, or a chunked read) and joins on motion_id, the decoded
   in-game motions must be labelled `motion <id>`, not given invented
   names.
4. **J_Opponent pairing / adef slot transforms for in-game clips.**
   Blocker: the a/b bracket letter lives in the source `.clip` filename
   and is lost when the decode names files by content hash; the adef
   slot transforms for in-game moves were never shipped with any
   in-hand source (mod packs ship adefs only for their own moves).
   Consequence, already measured: paired clips do not coincide in space
   (Finn ends 4.2 m away in −Z and 133 cm below the mat in the raw
   Coup De Grace 2 decode). Routes: bank-index adjacency (clips of one
   motion sit at adjacent bank indices — the nonmove file records
   indices) or adef decoding. Neither was done in this lane.
5. **toBannonClip in the repo.** Blocker: none technical anymore — the
   math is verified (0.000 m) and the patch is written (§4). It needs a
   branch → PR → merge (text only). The engine side (PR #130) remains
   open after it.
6. **Pin clip + submission-hold clip (2K26) — FOUND, not yet wired.**
   Deadeye 2 (pin) motion 65232 and Bulldog Choke 1 motion 65214 are
   decoded (§5, indiv2 batch). What remains: wire them into the moveset
   library / move creator and prove them in a match. The STOCK-bank
   pin/sub clips are still blocked by (1) — their IDs are in the
   unextracted banks. The 2K19 IK versions exist (§5) but are not
   2K26 clips.
7. **Idle / walk / run loops.** Blocker: (1) + (3) — the locomotion banks
   are unextracted and the nonmove index has no names.
8. **Append / redeploy / phone census.** Blocker: needs the VM lane
   (git-authed machine + deploy + a phone). Prepped exactly in
   `pr-pack/deploy-notes.md`. Not faked here.
9. **Proof videos at full-bout scale.** Blocker: sandbox render speed
   (~25–35 s/frame under swiftshader with sibling load) + RAM (1.3 GB
   free with 37 Chromium processes at record time). The 4-clip proof set
   is sized to finish; a 27-move full bout is a multi-hour job for a
   quieter machine, not this lane.

## 8. Files produced by this lane

- This record: `~/workspace/bannon-all-2k26-in-game-moves.md`
- Proof dir: `~/workspace/bannon-all-moves-all-games-show/2k26/` —
  `match-2k26-ingame.html`, `clips-ingame.json`, `clips/` (4 staged
  copies), `build-proof.py`, `run-proof-2k26.py`, `fk/` (5 FK plots),
  `pr-pack/` (`tobannonclip-patch.md`, `PR_BODY.md`, `deploy-notes.md`,
  `build-library-index.py`, `CHECKPOINT_ENTRY.md`),
  `seq/` + `stills/` + `video/` + `bout-*.json` + `logs/` (proof-run
  logs now live in the workspace, restart-safe).
  Completed proof so far: `video/finn-vs-cass/ingame-40001.mp4` (3.0 s,
  30 frames), `stills/finn-vs-cass/ingame-40001/` (3 stills),
  `bout-finn-vs-cass-ingame-40001-PARTIAL.json`.
  (No smoke PNG was produced — the smoke script's screenshot timed out
  at 30 s; the page itself loaded fine.)
- Analysis (ephemeral, `/tmp/`): `selection-all-verified.json`,
  `nonmove-clean.json`, `motion-map.json` (motion → hashes, mid-run
  snapshot — superseded by `motion-map-final.json` below),
  `motion-map-final.json` (motion → hashes, full union incl. indiv2 +
  ma-landed, final tally), `cman.json` (repo clips manifest),
  `cov.json` (coverage file), `proof-finn-cass.log`,
  `proof-elias-enzo.log` (proof-run logs).
- NOT touched by this lane: the shared decoder run (sibling's), the
  sibling match runs, Tier 0 / Sdb, the repo (no branch/PR opened from
  this sandbox — the PR pack is ready to land; see §9).

## 9. Handoff for the parent / next lane

1. Let the shared decode run finish (39/78 banks at record time), then
   re-scan the union and regenerate `moveset-library-ingame.json` from
   the final scan — do not land the mid-run snapshot.
2. Land the text PR (`muse/2k26-ingame-retarget` → `muse/web-upgrade`,
   body in `pr-pack/PR_BODY.md`): brick fix + library index + deploy
   lists + harness check. No clip JSONs in it.
3. VM lane: `.cak` pull for the 24 missing selection banks (§7.1),
   clip-JSON landing by bank (release-split), then append/redeploy/phone
   census (`pr-pack/deploy-notes.md`).
4. Pairing follow-up: bank-index adjacency for in-game a/b pairs (use
   the nonmove file's per-clip indices as the reference) + adef slot
   transforms. Until then, in-game proof stays single-figure with a
   bind-pose receiver, labelled as such.
5. Name join follow-up: pull `move-clip-linkage.json` (repo `main`,
   3.5 MB) on the VM and join the 782+ decoded motions to move names;
   re-label the proof set and the library index.
6. Proof: the chain relaunched 03:49 UTC (python PID 2850, ports
   8913/8914, logs in `2k26/logs/`) is re-capturing move 1 fully and
   continuing through the other 3 moves (~4 h at ~85 s/frame). When it
   finishes, replace the PARTIAL bout JSON for 40001 with the full one
   (contact-probe verdicts included) and eye-check each remaining
   still/MP4 against the FK plots in §2a before calling any of them
   done. If the runtime restarts again, the frames + workspace logs
   survive; rebuild any interrupted move's MP4 from its surviving
   frames the same way (§6a).
