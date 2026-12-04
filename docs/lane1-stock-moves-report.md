# Lane 1 — WWE 2K26 STOCK MOVES (MotionArea banks) — lane record

Date: 2026-11-23 ~03:20 UTC. Owner order 2026-11-22: ALL 2K26 moves decoded,
extracted, wired, merged clean. Repo: mhvnsnt/Bannon.
Work dir: `~/workspace/bannon-stock-moves-lane1/` (scripts + reports + library
extension). This lane did NOT start a third decoder: two sibling decoders were
already running on the same banks (see §1). This lane verified, indexed,
analysed, and wired what is decoded, and leaves exact resume state.

## 0. Headline — honest first

- Stock 2K26 clips decoded + verified in the workspace NOW: **3,629 unique
  clips** (2,670 mega-bank + 959 MotionArea 26000/40900), 957 distinct motion
  IDs, 1,219,980 frames = 338.9 min @ 60 fps. Plus 135 mod-pack clips and
  6,291 VPW2 clips from prior lanes (not re-run).
- This lane's independent spot verification: **64/64 PASS** (1-in-60 sample),
  worst |q|-1 9.05e-07 (a rounded-landing clip; threshold 1e-6). Sibling
  decoders verify every clip on landing (worst 3.33e-16 on raw decodes).
- **NOT 100%.** 31 of 78 mega banks remain (20,775 entries, incl. the 2,214-
  entry MotionArea_50375_50990 bank). No stock clip has a move NAME — the
  motion-id→move-name join does not exist in hand (Sdb checked: no join).
  Nothing was merged to the repo and nothing is live in a match from this
  lane: no Bannon checkout and no GitHub auth in this sandbox
  (`gh auth status`: not logged into any GitHub hosts). Live playable build
  still has only ring kit + chop clip 4662.
- No move faked, no bind pose presented as a move, no name invented.

## 1. Decode runs in flight when this lane started (NOT this lane's work)

| Run | Owner lane | Status at ~03:20 UTC |
|---|---|---|
| `bannon-2k26-extract-batch/decode_banks.py` (mega MotionArea banks, K26Decode sha256 08ed1272…47dda2) | sibling lane (started 01:41 UTC) | 40/78 distinct banks done, landed_new 2,866, dups skipped 610, real failures 0 (the 40-odd `failed_clips` rows are all the spurious `hash == "manifest"` artifact, already diagnosed by the extract-batch lane). Decoded dir held 2,991 files (manifest lags the live run). Remaining: 31 banks / 20,775 entries. Largest remaining: MotionArea_50375_50990 (2,214), MotionArea_15037_15340 (1,622 + 1,562 dup-name cut), MotionArea_50000_50369 (1,289), MotionArea_63101_64199 (989 + 854). |
| `bannon-all-clips-100/portpack-decode-all.sh` (30 port-pack banks) | sibling lane | 30 bank dirs decoded at ~03:20 UTC (was 5 at 02:41). |
| `bannon-decode-next-batch-scratch/decode_indiv2.py` (named mod moves) + `decode_ma_all.py` | sibling lane | indiv2: 61 moves listed, 60 done, 366 clips passed, 0 failed, 342 new landed, worst \|q\|-1 3.33e-16. MA banks: 3/4 done in its progress file, 76 new landed. |

Resume (exact, do NOT re-run finished banks): `cd ~/workspace &&
python3 bannon-2k26-extract-batch/decode_banks.py` — it skips banks in
`motionarea-mega/decode-manifest.json` and clip_hashes already landed.
Tier 0 + Sdb were NOT re-run (done, per brief).

## 2. This lane's verification (independent, sampled — box is I/O/CPU-starved)

Load average was 11–22 on 1.5 shared CPUs while sibling decoders ran. A full
re-verify of 3,630 files was attempted twice and killed for starvation; the
evidence that stands is the 1-in-60 sample below plus the sibling lanes'
per-clip verification. Full-verify script kept at
`bannon-stock-moves-lane1/verify_mega.py` for a quiet machine.

- `fastpass2.py` → `sample-report.json`: **64/64 PASS** (48 mega + 16
  ma-decoded), 0 failures. Checks: ok/finite, hash==filename, tracks==bones,
  t/q length==frames, all finite, every q unit-norm ≤1e-6. Worst |q|-1
  9.05e-07, clip 3DCEEDA81DF4F440 (a rounded-landing file; q rounded to 6dp —
  same magnitude as the prior lane's 9.155e-07, not a decode error).
- Header index (`header-index.json`, first-400-bytes parse of every file):
  3,630 entries (one is `clips-manifest.json`, not a clip) → **3,629 real
  clips**, 957 distinct motion IDs (range 10,330–65,535), 1,219,980 frames.
  Track counts: 73-track full skeleton 1,711; 26-track partial 1,270;
  64-track 603; camera/partial segments (3–28 tracks) ~30. Largest motion-ID
  groups: 20052 (54 clips), 20050 (48), 20054/20053/20051/20055 (46 each),
  60502 (37), 60503 (25) — content of these groups is UNKNOWN, do not label
  them; motion 20050–20055 is the prime suspect for system/locomotion content
  and is flagged for investigation, not claimed.
- FK / floor: NOT re-run in full here (prior lanes: MotionArea 960/960 PASS
  quaternion/finite; FK sampling 150/150 raw-26000 PASS, rigid-bone spread
  0.0 cm; root single-frame steps up to 136 cm are source splices, recorded
  not errors). This lane's sample confirms the same splice class: max root
  single-frame step 124.1 cm (motion 11814 clip 469F6699E5BC64C9, @f24).

## 3. Name join — searched, NOT found for stock

- Sdb ENG (`bannon-cas-sdb-eng.json`, 112,310 keys): only 3 keys fall in the
  motion-ID range 10,000–65,560; the single short-name-like value is
  `45376 → "CHRIS JERICHO '00"` (a wrestler name, not a move name). **No
  motion-id→move-name join in Sdb.** Confirmed, not assumed.
- Mod `.move` folder names give a real partial join for MOD clips only: 61 of
  254 `.move` files sit in folders named `<Move Name> - <motion_id>`
  (e.g. `21-Plex 4 (Deadlift) - 64080`, `619 2 (Superkick & Dropkick) -
  64125`, `Cody Spear - 51598`). The sibling indiv2 lane turns those folder
  names into verified `move_name` attachments (63 of this lane's 3,629 library
  entries are named that way).
- Stock MotionArea clips: **unnamed, by motion_id only.** Nothing was named
  by guessing. Exact file needed for a stock name join: the 2K26 move-name
  database mapping stock motion IDs (AnimIT move DB / stock `.move`+`.adefs`
  mapping). It is not in this workspace; a VM pull is the route.

## 4. Motion analysis (1-in-60 sample, 64 clips — heuristic, labelled as such)

- **J_Opponent track: 29/64 clips.** Paired-candidate presence is common.
  BUT per the anim-seam lane (FK-verified): J_Opponent is NOT a slot
  transform — in the CDG2 attacker it is constant (7.6, 133, −302.9) 2K cm,
  133 cm below the mat, at every frame. Paired PLAY still has FK-solved slots
  for only 4 mod pairs (CDG2 f213, Chaotic f124, Stinger f247, Kamigoye f233).
  No new stock pair was solved this lane. Do not claim J_Opponent presence =
  paired-ready.
- **Idle / walk / run loops: NOT FOUND (named).** Strict loop test
  (mean first-vs-last pose gap <1° AND root end gap <5 cm) passes 1/64:
  clip 8AADDE1B517704B1, motion 40944, 238f — but hips sit at 14 cm (grounded/
  crouched) and root XZ range is 42×25 cm, so it is a ground segment that
  returns near its start, NOT an idle/walk/run loop. VPW2 stance 1A92 remains
  the only wired idle (anim-seam lane); walk/run slots are still empty and
  still refuse. Locomotion-like travel EXISTS unnamed: motion 34422
  (535 cm Z travel, 646f), motion 26041 (391 cm, 701f), motion 26359 (455 cm,
  361f), motion 26035 (454 cm, 270f) — hips 100–118 cm (upright). Walk vs run
  cannot be labelled without names or a speed/gait analysis; not labelled.
- **Impact timing (clip-driven): mod moves YES, stock HEURISTIC ONLY.**
  Mod: `impact_audit.json` covers 150 clips (135 mod + 15 VPW2); 4 pairs have
  FK-computed frames. Stock sample: hips-max-downward-velocity frames computed
  per clip (e.g. motion 26404 @f77, 5.14 m/s) and wrist-speed frames — but
  several stock peaks are CONTAMINATED by root splices (70+ m/s "down velocity"
  at the same frame as a 110–124 cm root step, e.g. motions 50372, 11814).
  Stock impact frames must be run through `impact_audit.py`'s
  contamination-flag method before any are trusted. Not done this lane (CPU).
- **Dive gap: STILL OPEN for stock 2K26.** Unnamed airborne candidate exists:
  clip 964C9E3EC4A3E73F, motion 26404, 331f, hips peak 174.7 cm, max down-vel
  5.14 m/s @f77 — a real airborne arc, but NOT verified as a dive (no name,
  no turnbuckle context, no landing verified). VPW2 dives are converted
  (Frog Splash 0x2FED, SSP 0x2FE3, Moonsault 0x2FDE, springboard 0x30D9–0x30E2)
  but end mid-air (no landing in source). Mod packs: dive-adjacent decoded by
  indiv2 (Apron Diving Thrust Kick, Avalanche Death Rider / Dragon Suplex /
  Tombstone / OWA, Black Arrow). Exact file needed for a stock dive: a named
  stock dive clip — needs the name join (§3) or a VM pull of the stock dive
  bank (MotionArea_50375_50990 is undecoded and a candidate by range only,
  NOT verified).
- **Submission gap: STILL OPEN for stock 2K26.** No stock submission-hold clip
  identifiable (no name join). Named holds exist elsewhere: mod "Bulldog
  Choke 1 (FF)" 12 clips decoded+verified by indiv2; VPW2 submission clips
  are inside the converted 6,291 (catalogued in `vpw2-pin-submission.json`
  as file IDs, not yet wired as holds). No poseHold/poseSub engine slot exists
  yet (prior lane).
- **Pin clip: MISSING for stock 2K26** (same blocker: no name join). Named
  pins exist elsewhere: mod "Deadeye 2 (pin) (FF)" 12 clips decoded+verified
  by indiv2; VPW2 pins catalogued (`vpw2-pin-submission.json`: Undertaker Pin
  2D5C, Roll Forward Pin 24FC, Sunset Flip Pin 30B6, La Magistral 2E1C,
  Powerbomb Pin 245A, Ground Abdominal Stretch Pin 2844, Roll Backward Pin
  3109) inside the converted VPW2 bank. Exact file needed for a stock pin:
  the name join (§3).
- **Strike / slam library (stock):** no named stock strike/slam library can
  be listed — same name-join blocker. The named strike/slam library that
  exists is the 35-move mod library (`strike_slam_library.json`). Stock
  strike/slam clips are inside the 3,629 decoded (motion IDs only).

## 5. Loose .clip files — dedupe (head-hash method, verified this lane)

Loose `.clip` files under `mega-rars/` (+ `bannon-fill-gaps/clips/`):
**1,232 files.** First 8 bytes LE = clip_hash — PROVEN this lane: the
indiv2 lane's landed hashes (e.g. D470487DBDC36472 for motion 64077) match
the loose files' head hashes exactly. Against the 3,630-hash landed set:
**258 already landed, 974 still need `--decodeclip`.** (An earlier
in-lane count said 167/1,065 — that used a smaller landed set and OR'd a
whole-file FNV candidate; the head-hash-only count against the current set
is the correct one.) Note: a sibling run was already `--decodeclip`-ing
loose clips when this lane looked (pid 58163, Goo patch clip) — do not start
a competing loose-clip run; resume/dedupe after the mega banks finish.
The 24 raw clips in `bannon-fill-gaps/clips/` are inside the 1,232 count.

## 6. Wiring — moveset library extension (this lane)

`bannon-stock-moves-lane1/moveset-library-stock2k26.json` — built by
`build_stock_library.py` from `header-index.json` + indiv2 verified names.
**3,629 entries, 3,629 decoded, 63 named, 57 sample-verified-pass,
0 clip_path missing** (every `clip_path` stat-checked on disk). Rules:
fail-closed (`needs decode` unless the clip file exists); `move_name` only
from indiv2 verified folder/file names; stock clips stay unnamed by
motion_id. The base library `bannon-big-batch/moveset-library.json`
(7,472 entries) was NOT modified — sibling lanes may be using it; this file
is an extension to load alongside it. Move-creator HTML was NOT rebuilt
here: the creator in `bannon-big-batch/` is the 35-move mod-pack fragment,
and a stock creator needs the name join to be choosable by move name (by
motion_id it is choosable from this library file as-is via `applyDecoded()`).
Models: Finn Bálor, Big Cass, Elias, Enzo Amore GLBs were converted by the
extract-batch lane (25/25 OK) and the retarget (`retarget.js` v2) is
model-agnostic — nothing in this library is model-locked, but no stock clip
has been play-tested on any model in a match this lane.

## 7. Landing / PR / live — NOT done from here (exact blocker)

- No Bannon checkout in this workspace; `gh` is not logged in. **No branch,
  no PR, no merge was created by this lane. PR numbers from this lane: none.**
- Binaries (3.9 GB mega decoded dir alone; 71 MB AnimIT landed set; 146 MB
  mod set) need a git-authed machine / LFS / Release — prepared, not faked.
- **VM-lane prep (append / redeploy / phone census):** land, in order —
  (1) CHECKPOINT the live build first (no checkpoint exists in this sandbox
  to verify); (2) land `motionarea-mega/decoded/` (2,991 files at 03:20 UTC,
  still growing — re-snapshot at land time) + `motionarea/decoded/` (960
  rounded files) under `assets/moves/2k26/clips-motionarea/` (new dir — do
  NOT mix into `clips-animit/`); (3) land `moveset-library-stock2k26.json`
  + refresh manifests; (4) append the move-execution seam + creator bricks
  (PR #130 is the open seam PR, stacked, unmerged — do not bypass it);
  (5) redeploy, then a fresh `phone_play` census: ring kit + chop 4662 must
  still play, and the census must count stock clips playable, not just
  present. Nothing here is claimed live until that census runs.
- No buying, no paywall bypass, no Windows .exe run, no credential use.

## 8. Counts roll-up (this lane + prior lanes, workspace state ~03:20 UTC)

| Set | Decoded | Verified | Landed in workspace | In repo / live |
|---|---|---|---|---|
| Stock 2K26 MotionArea (mega + 26000/40900) | 3,629 unique | 64/64 sample PASS this lane; 960/960 prior lane; siblings verify per-clip on landing | 3,629 JSONs | 0 (not in repo) |
| Stock 2K26 AnimIT (repo) | 169 full (97 landed + 72 decoded-but-unlanded) | prior lanes | — | 97 in repo, 1 live (chop 4662) |
| Mod packs (Dexter 60 + Golden 77) | 135 unique hashes | 135/135 PASS | 135 JSONs | 0 from this lane |
| Mod named moves (indiv2 sibling) | 366 clips / 61 moves | 366/366 PASS, worst 3.33e-16 | 342 new | 0 from this lane |
| VPW2 | 6,291 | 6,291/6,291 PASS | 6,291 JSONs | VPW2 data on main via PR #128 (merged) |
| Port packs | 214 unique (prior) + 30 banks decoding (sibling) | 214/214 PASS | 214 JSONs | — |
| 2K26 mega banks remaining | 31 banks / 20,775 entries NOT decoded | — | — | — |
| Loose .clip still needing --decodeclip | 974 of 1,232 | — | — | — |

## 9. Next unblock steps (in order)

1. Let the mega decode run finish (resume cmd §1); then dedupe + `--decodeclip`
   the 974 remaining loose clips.
2. Run `impact_audit.py` over the mega decoded set (contamination-flagged
   impact frames for stock clips) + full `verify_mega.py` on a quiet machine.
3. Stock name join: VM pull of the 2K26 move-name DB / stock `.move`+`.adefs`
   mapping for motion IDs 10,330–65,535. Until then: no named stock idle/walk/
   run, strike/slam library, dive, pin, or submission-hold can be honestly
   listed — only motion IDs + motion features.
4. FK-solve paired slots for stock pairs (J_Opponent-bearing clips are the
   candidate pool: 29/64 in sample) once pairs are identified by the join.
5. Git-authed machine / VM: CHECKPOINT, land §7, PR vs `muse/web-upgrade`,
   merge, redeploy, phone census.
