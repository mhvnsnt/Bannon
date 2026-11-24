# Bannon — clips inventory (Lane A, read-only)

Date: 2026-11-23. Snapshot time for disk counts: **13:29:52 UTC (08:29 EST)**.
Author: Lane A inventory subagent. Read-only: nothing decoded, converted,
run as a batch, pushed, merged, or bought. Counts measured from disk and from
the records named per row; where a count comes from a prior record instead of
a fresh measurement, it says so.

## 0. Definitions (strict — do not mix them)

- **DECODED** = clip data extracted to JSON or equivalent (AnimIT JSON,
  Bannon pose-key JSON, IK JSON, NPY→Bannon JSON). A clip-map row that was
  merely parsed is NOT decoded.
- **CONVERTED** = run through a converter into Bannon format / a playable
  clip object (toBannonClip, buildThreeClip → THREE.AnimationClip, or the
  AKI→Bannon converter). A decoded JSON sitting on disk is NOT converted.
- **WIRED** = registered in ANIM_LIB / playable via the anim-live seam and
  headless-proven in a test run. Code that *would* register a clip is NOT
  wired; a registration that refused (e.g. fetch failed in-sandbox) is NOT
  wired.
- **LIVE** = actually in the playable build at
  http://132.145.194.139/bannon/BANNON_v150.html. Per the records below the
  live build is still 5,614,597 B, Last-Modified 2026-11-22 16:49:46 GMT —
  stale, ring kit + chop only. LIVE was **not** re-fetched in this inventory
  (no live browser in this lane); see §7 for what would settle it.

## 1. Headline totals

| Bucket | Count | What it is |
|---|---|---|
| DECODED (unique clips, all sources, deduped where measured) | **8,663** | 2K26 workspace unique hashes 5,472 + 2K19 973 + VPW2 15 + Tekken 383 + No Mercy 499 + Urban Reign 1,151 + WMXIX 170. See caveats below the table. |
| CONVERTED (actually run through a converter, proven) | **1,897** | 27 mod primaries (buildThreeClip) + 15 VPW2 (AKI→Bannon) + 973 2K19 (already Bannon format) + 383 Tekken (PARTIAL IK JSON) + 499 No Mercy (Bannon JSON). |
| WIRED (ANIM_LIB / anim-live seam, headless-proven) | **27** | The 27 mod-move primaries only. Strike clips are 0 actually registered (see §3). |
| LIVE (in the playable build) | **1** | Chop, motion 4662 "Reach - Chop", via the FBX animKey path (PR #353) — NOT via the anim-live seam. |

Caveats on the DECODED total (8,663):
- The 2K26 workspace figure (5,472) is a **moving snapshot**: the
  motionarea-mega folder was growing while this inventory ran
  (3,988 → 4,163 → 4,249 unique hashes in ~11 minutes, 13:19–13:29 UTC).
  A staging/decode lane is actively landing there right now. Any mega number
  below is stale within minutes; re-count at use time.
- Overlap between the workspace 2K26 sets and the repo's 97 landed AnimIT
  clips is **unmeasured**: the chop hash (17926A6CD2694320) is NOT on disk
  here, so at least some of the 97 are outside the workspace sets. Up to 97
  further unique decoded clips may exist in the repo. Needs a hash join
  against `assets/moves/2k26/clips-animit/`.
- Urban Reign (1,151) and WMXIX (170) are "in JSON / indexed", not proven
  Bannon-format; they are counted as DECODED in the loose sense only and
  are NOT counted as CONVERTED.
- Bank-record total for scale (not a decoded total): 19,655 clip records
  across six banks (2K26 11,372 clip-map rows + mods 137 + 2K19 973 +
  VPW2 6,291 + No Mercy 499 + Tekken 383), per
  `bannon-all-clips-100.md` §1. 2K26 full-bank estimate 73,986–84,138
  (bytes-scaled estimate, NOT a count).

## 2. Per-source table

| Source | DECODED | CONVERTED | WIRED | LIVE |
|---|---|---|---|---|
| 2K26 stock MotionArea banks (workspace) | 5,208 unique hashes (959 + 4,249 mega, snapshot 13:29 UTC, growing) | 1 proven path clip (powerbomb, buildThreeClip proof) + toBannonClip fix proven on a test clip; bulk conversion NOT run | 0 stock clips (only mod primaries are registered) | 1 (chop 4662 only) |
| 2K26 loose .clip files (mod packs: Dexter 60 + Golden 77) | 135 unique / 137 manifest rows | 27 primaries (one per decoded move) | 27 (MOD_ entries in ANIM_LIB) | 0 |
| 2K26 port packs (28 `.clips` banks) | 1,173 unique hashes / 1,207 clip JSON files (1,237 files incl. 30 per-bank manifests; 34 duplicate copies across banks) | 0 (decoded JSONs only) | 0 | 0 |
| 2K19 | 973 Bannon-format clips | 973 (already in Bannon format) | 0 under the strict definition (engine samples the bank via loadClipFor/samplePose — a sampling path, not ANIM_LIB registration) | 0 (partial sampling only; no 2K19 clip plays as a match move) |
| VPW2 | 15 of 6,291 | 15 (AKI→Bannon converter v3.1-adapted) | 0 | 0 |
| Tekken | 383 (T3 230 / T7 96 / DW 54 / MADE 3), ALL PARTIAL | 383 (PARTIAL IK JSON — attacker-only, no receiver, root x/z dropped) | 0 | 0 |
| TNA iMPACT! | 0 (850 PHA names / 230 paired / 128 finishers indexed, keyframe curves NOT decoded) | 0 | 0 | 0 |
| Def Jam | 0 (306 `.ord` files indexed; FFNY 141 anim sets + 676 WAZA moves = same content, counted once) | 0 | 0 | 0 |
| King of Colosseum 2 | 0 (16,660 MVS files, bitstream uncracked) | 0 | 0 | 0 |
| 2K23 | 0 (pull lane proved no public clips exist; animations dir empty) | 0 | 0 | 0 |
| No Mercy (AKI, extra — not in the brief) | 499 JSON clips in repo | 499 (Bannon JSON) | 0 / unverified | unknown |
| Urban Reign / WMXIX / MDickie (extra — not in the brief) | 1,151 / 170 / 191 (JSON/indexed/sequences) | unverified — NOT counted | 0 | 0 |

Notes on the 2K26 workspace union (measured this lane, snapshot 13:29:52 UTC):
- motionarea/decoded: 959 clip JSONs (960 files incl. clips-manifest.json).
  Manifest: rows 974, unique_files 959, decoded_files 959 — matches disk.
  No move names: motion-id → move-name join unresolved.
- motionarea-mega/decoded: 4,249 unique hashes and **growing fast**
  (see §1). Manifest `landed_new` 3,931 + `dups_skipped` 905 at read time —
  already stale; the manifest lags the folder.
- mod decoded: 135 clip JSONs (136 files incl. manifest), rows 137,
  2 shared hashes (Powerbomb H-Bomb 1/2, motion 55251/55252, identical t/q).
  8 defs-only moves have no clips at all.
- portpack-decoded: 1,207 clip JSON files, 1,173 unique hashes
  (34 duplicate copies across banks), 30 per-bank manifest.json files,
  manifest total_entries 1,221 (14 more than the 1,207 files on disk —
  unresolved: 14 entries with no landed file, or manifest counting
  duplicates/failed entries; needs a manifest-vs-disk join).
- Overlaps (hash-joined this lane): motionarea's 959 are a **subset** of
  portpack's 1,173. Mod ∩ portpack = 85, mod ∩ motionarea = 85. Mega is
  disjoint from all three (0 overlap). Union of all four 2K26 workspace
  sets: **5,472 unique hashes** (5,208 stock + 50 mod-only + 1,173
  portpack, with the overlaps above already removed — 5,472 = 1,173 +
  4,249 + 50).
- The 97 repo-landed AnimIT clips (PR #231, 26 motions, 71.1 MB) and the
  150 baked STUDIO clips (PR #352, .jgz 9.20 MB: 97 full + 48 grapple
  LIFT/DLV segments + 5 windowed strikes) are repo-side, not counted in
  the workspace union; their overlap with the workspace sets is the
  unmeasured item in §1. The 100 jsfb-decoded JSONs in
  `bannon-2k26-extract-batch/jsfb-decoded/` are cutscene/assembly data,
  not animation clips — excluded from all totals.

## 3. The fixes lane (2026-11-23 08:26 EST) — counted, with two corrections

Record: `bannon-fixes-2k26/RECORD.md`. Status: authored + headless-proven,
**workspace only, NOT live, NOT in the repo**. 5 playability bricks +
9 performance patches + PWA files + 5 step docs. Tests 89/89 (playability)
+ 43/43 (performance). Two spliced engines exist, separately:
`BANNON_v150.playability.html` 6,529,538 B (sha e1a0b738…) and
`BANNON_v150.perffix.html` 6,519,773 B (sha b1ea01e7…).
**A combined splice (both sets of bricks on one engine) has NOT been run.**
The fixes are in NO pushed bucket (A and C pushed; B + workflow pending);
landing needs a follow-up bucket + a merge-job step running both splice
scripts, and the workflow file must include the fixes' splice step.
A staging lane is running (08:26 EST) to land them.

What the fixes add to the buckets (strict):
- **Strike clips — WIRED 0, not 8.** The fixes record's headline says "8
  landed stock strike clips wired", but its own fine print
  (PLAYABILITY_NOTES.md, Brick 4) says: NONE of the 8 clip JSONs is in this
  sandbox; `registerStrikeClips()` fetches them at runtime from the live
  server and refuses on fetch-failed; in-sandbox the test records **8
  attempts, 0 registered, 8 refusals, ZERO fake STRIKE_ entries**. The
  registration *code path* is proven (buildThreeClip on the real powerbomb
  clip 1145318C3C435AC2), and lane 2 probed all 8 hashes 200 on the live
  server. So: 8 clips are **wired-in-code, pending live fetch** — they
  count as WIRED only after a run where registration actually succeeds.
  The 8: chop 4662 → 17926A6CD2694320 (138f); clotheslines 11704 →
  650300B75FD7102D, 18152 → DDA853BB4CF3A88D, 11706 → BD06C923BF4124D3;
  running forearm 54 → FB73B9FF458A72A1; corner elbows 132 →
  3E067FB6643DD2C2, 133 → ADC23899BFF5A95B; grounded kick 130 →
  3AF6984C790147DF. Only 5 of the 8 have a dispatch mapping to a move
  branch (chop, clothesline 11704, running forearm, back elbow 133,
  grounded kick); motion 132 has no front-elbow corner move to attach to,
  and RUNNING SHOULDER TACKLE is a tackle, not a lariat. **25 plain
  strikes stay procedural** — no decoded 2K26 clip exists for any of them.
- **Grapple-deliver brick — PROVISIONAL, must be stripped before landing.**
  As authored it contains player auto-advance + **auto-deliver after 3 s**
  of no input. Owner correction 2026-11-23 **08:28 EST: NO automatic
  delivery, EVER.** The hold lasts until the PLAYER delivers via ZONE or
  the opponent struggles out. The auto-deliver + auto-advance must be
  STRIPPED from the brick (staging lane told 08:28 EST). The **2.5 s
  input-gate ceiling stays** (it only makes the button pressable, it never
  delivers). A **struggle-out brick is required** and the grapple brick
  lands WITH it, not before it. Owner correction 08:29 EST: it is the
  **HELD fighter who hits/kicks the CARRIER** while struggling out —
  carrier strikes during a carry are NOT in scope (they would need extra
  inputs; pressing any face button delivers a move). Owner principle
  08:29 EST, recorded for the struggle-out design: a fighter can only
  strike with a hand that is FREE — the carrier's hands are occupied
  holding the opponent, the held fighter's hands are free, so the held
  fighter is the one hitting/kicking while struggling out. This governs
  strikes during holds/carries. So the fixes'
  grapple-deliver WIRED status is provisional: the brick as written is
  NOT the brick that will land. ZONE-calls-real-delivery + lift-press
  buffering + the 2.5 s ceiling are unaffected and stay counted as wired
  (headless-proven: gate opens in all lift cases A–G, 89/89).
- **Locomotion — 0 clips wired, math proven.** Root-motion math proven on
  the real powerbomb clip: J_Root travels 0.3787 m, group moves exactly
  that per cycle, no skate. No walk/run/idle clip exists; the brick is a
  skeleton that refuses gracefully with no resident loco clip.
  `scanLoopCandidates()` over the decoded clips is the proposed way to
  find one (now over ~5,200 clips, not the 959 the fixes record cites).
- **Strike-window brick** (75/75 land at sdt 0.090, baseline 36/75) and the
  **touch-deliver brick** need no clips; they are playability code, not
  clip inventory — counted here only as gating context (§5).
- Performance patches need no clips. Noted for the totals only: dedupe
  (62.9 s first bind → seconds), roster preload kill (1,023.6 MB → 0),
  crowd 203,355 → ~58,720 tris, real PWA (sw.js + manifest).

## 4. What each batch unlocks in play (and what gates it)

- **Stock MotionArea (5,208 unique, growing):** the big unlock. Still
  missing inside it: the **real 2K26 spinebuster clip** (no spinebuster
  move id in the seam at all — grapple delivery today is procedural/AKI
  fallback), **all 25 plain strike clips** (jab/cross/kick — none decoded),
  **walk/run/idle clips** (none identified; motion-id → move-name join
  unresolved, so finding them is a scan, not a lookup). Gates: playability
  fixes 1–2 (real spinebuster delivery), 4 (plain strikes stop being
  procedural), 5 (locomotion stops being a refusing skeleton). Also gates
  the remaining 29-of-78 banks the fixes record cites as not yet wired.
- **Mod clips (135):** 27 moves choosable in the moveset creator
  (11 finishers / 14 signatures / 10 regulars across the 35-move registry;
  8 defs-only, never faked). Only **1 move has an FK-evidenced paired
  receiver**: Coup De Grace 2 (receiver 44702D8ACFA6B6F9; Rope Walk shares
  the same receiver hash). The grapple-deliver wire is proven ONLY on
  CDG2; the fixes record corrects the earlier brief — `fire(
...[truncated 4057 chars]