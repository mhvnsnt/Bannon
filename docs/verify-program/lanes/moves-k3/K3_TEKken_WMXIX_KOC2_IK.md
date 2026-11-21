# Lane K3 — Tekken + WrestleMania XIX + KoC2 move study (IK / positioning / reaction)

**Status: DONE 2026-11-19. PR open, unmerged, awaiting Mars's review.**
**Branch:** `muse/k3-tekken-wmxix-koc2-study` (off Bannon `main` @ `e3f2d4b0`)
**PR:** **#136** — https://github.com/mhvnsnt/Bannon/pull/136

Mars's directive (2026-11-19 ~18:13): "study all the wrestling moves from
all of the games to help you get the ik and the positioning and the reaction
to pretty much to help build all our animations for all our moves." His
words: "a lot of hand tooling and guessing and amateur b******* went into
this game that using real commercial game stuff is going to fix." The real
game data replaces the guesses — and where no real data exists, this lane
records a GAP, never a guess.

Side-by-side addendum (Mars, ~18:13): every move gets a side-by-side view
(Bannon vs. source game) shown to him one by one. This lane does NOT build
the viewer — it makes the pairing mechanical: every per-move file carries
the Bannon clip ID alongside the source-game clip ref.

Naming rule (Mars, ~18:23): pulled moves KEEP their original names; the
same base name in multiple games gets the source game in parentheses
("Chokeslam 1 (No Mercy)"). Every per-move file carries `base_name` and
`display_name`. Checked against M1 VPW2 (PR #128) and M2 2K (PR #127).

## Coverage — the honest table

| Source | FULL | PARTIAL | GAP |
|---|---|---|---|
| Tekken (383 clips) | 0 | **383** | 0 clips; 86 registry moves with no clip at all |
| WMXIX (1,900 clips) | 0 | 0 | **all** (0 clips identified to a move) |
| KoC2 (271 slots) | 0 | 0 | **all** (MVS motion bitstream undeciphered) |

FULL = attacker IK + attacker↔receiver positioning + receiver reaction, all
from source data. **No source reaches FULL in this lane** — and the reason
is different for each one:

- **Tekken:** clips are single-fighter. Attacker IK + solo positioning are
  fully derived; there is no receiver clip anywhere in the batch, so
  attacker↔receiver positioning and receiver reaction cannot exist.
- **WMXIX:** 0 of 1,900 gameplay clips is identified to a move (W7's
  Dolphin/GDB job, in progress), AND the YANM track→joint anatomy is mostly
  unresolved — two independent blockers.
- **KoC2:** no motion data is readable at all (MVS bitstream undeciphered)
  and the 271 moveset slots have no move table.

The most likely FULL source is WMXIX after W7: its two-man moves have P1/P2
clip pairs in the `move.mpc` data, so attacker AND receiver motion exists.

## Tekken — 383 clips, all PARTIAL

### What was analyzed

All 383 converted Bannon clips from the sibling web-game lane
(`assets/moves/clips/` on `muse/web-upgrade`, via the GitHub API,
read-only): 230 T3 + 96 T7 + 54 DW + 3 MADE. 383/383 fetched, 0 missing.
25,239 keys analyzed — matches the sibling README's frame count exactly.

Per clip, derived from the converted clip positions (Bannon space: forward
+X, up +Y, left +Z, meters, 60fps):

- **IK:** per-joint position ranges (11 key joints), pelvis height profile
  (start/min/max/end + times), reach (max forward + max height per hand/foot
  + time), max joint speeds (m/s), joint angles at every keyframe (elbows,
  knees, trunk lean — derived from positions, 180° = straight limb).
- **Positioning (solo):** keyframe poses — start / contact / peak /
  landing-or-lowest_point / end — each with the full 18-joint pose + angles.
  Contact from the registry's `active_frames` (first active frame, 60fps).
  Root horizontal travel is NOT in the data: the converter drops root x/z
  in v1 (recorded on every file).
- **Attacker↔receiver / reaction:** null, with the reason recorded on every
  file (single-fighter source, no receiver clip exists).

### The move unit (read this before complaining about "per-move")

The file unit is the **clip**, not the Bannon library move. The sibling
registry wires Tekken clips to Tekken registry moves (Pantera + Yukihyō
movesets), and several registry moves share one clip (361 Pantera T3 moves
over 230 rows). Each file lists every `registry_moves` entry using that
clip; moves sharing a clip share its IK data by construction.

**No clip is mapped to a named Bannon library move** — and that is
deliberate, not an omission:

- The sibling registry carries no `library_move` link for Tekken entries.
- Tekken-side move names are generated ("PANTERA 1 (T3 king r110)") — the
  source movesets carry no real Tekken move names (no "Giant Swing") to
  match against library names.
- Matching a Tekken jab to a specific library move name would be guessing.

Category-level matching only: `move_class` (T3, from the western-heart
moveset join), `is_throw`, `name_token_hints` (tokens in the source clip
name, e.g. `nage` = throw, `lp/rp/lk/rk` = limb — labeled as name-derived).

### Move-class join — the bug that was caught

Input-only joining is WRONG: 128/527 registry T3 inputs hit a moveset entry
with a different `t3_row` (e.g. registry `f+1` → T3 row 110 joined the
moveset's `f+1` = "Tail-Tip Lunge [WH SIGNATURE]", row None — wrong class).
The join now uses precedence: (1) input+row exact (396), (2) row+name
unique (128), (3) row-consensus (3). 0 ambiguous, 0 unmatched. Per-entry
method recorded in `registry_moves[].move_class_source`. The registry's own
`throw` flag wins; the moveset only fills a gap (it never fires — all T3
registry entries carry `throw`). Throw clips: **18**, exactly matching the
registry's throw=true distinct clips.

### Per-clip move class (383)

strike 136 · throw 27 · special 2 · signature 4 · mixed 63 (one clip
serving moves of different classes, e.g. a row used by both a strike and a
string step) · none 151 (96 T7 + 54 DW carry no class data in their packs +
T3_KING_R203, which has no registry moves).

### Registry-move coverage (1,002 moves in scope)

- **916 with a clip:** Pantera T3 361, T7 166, DW 54, WH 3 · Yukihyo T3 166,
  T7 166.
- **86 GAP (no clip anywhere):** 82 T8 (western-heart holds clip-MAPS only,
  no T8 clip data packs) + 4 Western Heart originals (animation not
  authored: Pantera 2, Yukihyo 2). Listed explicitly in
  `tekken/manifest.json` (`registry_moves.without_clip_moves`).
- **T3_KING_R203** (0 registry moves): verified — row 203 is referenced only
  by Pantera's string "2,1" (a combo); the registry holds single moves only.
  Recorded on the file, not silently dropped.

### Findings worth knowing

- **14 T3 clips end before their active frame** (flagged
  `contact_beyond_clip`): the converted clip is truncated before the hit
  lands (e.g. R112 is 0.05 s long, active frame 12 = 0.2 s). The full motion
  lives in the western-heart source pack row. 54 DW clips have no active
  frames at all by design.
- **Keyframes:** start/peak/end on all 383; contact on 314; landing on 75
  (pelvis drops ≥0.25 m and recovers); lowest_point on 67 (pelvis drops and
  stays down — the move ends grounded, e.g. rolling throws).
- **Deepest throw:** T3_KING_R417, pelvis drops 0.837 m and ends at 0.07 m
  (attacker ends on the ground with the opponent).
- **Fastest limb:** 98.9 m/s on MADE Battle Itself — the documented splice
  seam (flagged spike exception), not real motion.
- **3 MADE clips** are adaptations, NOT decoded motion — `made: true` on
  every file + manifest + README. Never described as decoded.
- **DW beam clips** (Devil Within energy attacks) are flagged
  `non_wrestling_motion` — body motion analyzed as-is, the move itself is
  not a wrestling move.
- **3 T7 motbin names map to 2 clips each** (Kg_AmericaRK, Kg_lk00F,
  Kg_sjplrp) — same motbin_id, two clip captures of ONE move. Not a name
  collision; recorded in the manifest.

### Naming (Mars's rule)

682 unique Tekken registry names checked against M1 VPW2 (934 names) and
M2 2K (181 names), exact + case-insensitive. **4 collisions** take the
parenthetical — each belongs to exactly one registry entry / one clip:

| base_name | display_name | clip | collides with |
|---|---|---|---|
| Brain Chop | Brain Chop (Tekken) | T3_KING_R132 | M1 VPW2 |
| Front Kick | Front Kick (Tekken) | T3_KING_R113 | M1 VPW2 |
| Jab | Jab (Tekken) | T3_KING_R38 | M1 VPW2 |
| Rolling Sobat | Rolling Sobat (Tekken) | T3_KING_R114 | M1 VPW2 |

678 names stay bare. 0 collisions with M2 2K. Every `registry_moves` entry
carries `base_name` + `display_name`; file-level `naming` block records the
rule, the check sources, and that file's conflicts.

## WMXIX — ALL GAP (two independent blockers)

No per-move files. `assets/moves/ik/wmxix/` holds `manifest.json` + README
only. It does NOT duplicate the M4 clip registry (branch
`muse/m4-wmxix-moves`, PR #126, `assets/moves/wmxix/clips.json`).

**Blocker 1 — no clip→move identification (W7's job, in progress).**
0/1,900 gameplay clips identified. `move.mpc` has no name strings; the
`wprm` tables are keyed by 4-character motion IDs (`0101`, `B210`, …), not
move names; the 99 specials names live in `menu.mpq` per-wrestler profile
blocks with no motion-ID link. W7's Dolphin/GDB observation is the path.
Unidentifiable clips stay unassigned — no guessed move names.

**Blocker 2 — YANM track→joint anatomy mostly unresolved.** Even clip-level
IK is blocked: the sibling track-joint map
(`assets/moves/wmxix-yanm-track-joint-map.json` on `muse/web-upgrade`)
covers 3 ringmotion clips / 87 tracks: 45 LOW, 24 no-confidence, 6
LOW-MED, 6 HIGH (LEG chain), 6 MED-HIGH (ARM chain). Only the arm/leg
chains are confident; torso/spine/head tracks are unresolved. Track hashes
are shared across clips (same skeleton), so the ARM/LEG resolution
transfers — but a full-skeleton IK pass needs the rest resolved first.

**Duration calibration — SOLVED by W7 (brief caveat superseded).** The K3
brief said durations were uncalibrated (median ~94 s wrong) and to use raw
ticks as relative timing only. W7 solved this while M4 ran: ticks advance
at 60 Hz, `duration_seconds = duration_ticks / 60`, verified against
win-clip ground truth (10/10 plausible, 6.2–15.4 s) and cross-checked by M4
(1,898/1,898, 0 mismatches). Over the 1,900 dated clips: min 3.68 s, p10
4.83 s, median 7.32 s, p90 9.88 s, max 20.75 s. Never use W6 `est_seconds`.
Ringmotion `.yag` files use a different scale — ticks/60 is verified for
`.mpc`-embedded YANM only.

**Naming pre-computed for the future pass:** the 99 specials' 83 unique
names were checked against M1, M2, and Tekken: **29 collide** and must take
"(WMXIX)" when identified (10 vs M1, 26 vs M2, 0 vs Tekken; full list in
`wmxix/manifest.json`); 54 stay bare. The older note in
`wmxix-specials-99.json` about Bannon-canon renames predates Mars's
keep-original-names rule and is superseded by it.

**Future pass:** (1) W7 lands identifications → (2) M4 registry updated +
`moveset_sources.json` `wmxix` entries → (3) YANM anatomy resolved →
(4) K3-style analysis re-run for identified moves into `ik/wmxix/`, with
attacker+receiver clips (WMXIX two-man moves have P1/P2 pairs — the
receiver side exists here).

## KoC2 — ALL GAP (the MVS bitstream)

No per-move files. `assets/moves/ik/koc2/` holds `manifest.json` + README
only. No KoC2 motion data is analyzable.

**The blocker:** the MVS motion bitstream is undeciphered. 16,660 files,
8,205 distinct contents (max 36 copies of one motion). Byte 1 is very
likely a frame count (corr with file size 0.83; size ≈ 596 + 16.1 × byte 1).
At ~16 B/frame the format is keyframed/sparse or delta-compressed, not
dense per-frame joints. Families by bytes 2–3: A `(0,2)` 15,672; B `(1,0)`
964 (larger files); rare `(2,0)`/`(3,0)` 24. All files end in 0x00
(bitstream padding). Nothing else is known — no joint layout, no keyframe
scheme, no quantization. No MVS file has been decoded to joints. (W2 lane,
§7; western-heart `muse/koc2`, PR #1770.)

**What cracking it needs:**

1. **Disassemble the ELF MotionBase loader** (xref 0x1189B8, located by W2)
   — the game's own decoder defines the format. PS2 MIPS64
   (`capstone CS_MODE_MIPS64`); compiler uses hi+1 when the low half ≥
   0x8000, so scan xrefs with `(T+0x8000)>>16`.
2. **Or a known-plaintext attack** — a motion whose joint content is known
   independently. No candidate plaintext identified yet.
3. **Then the moveset join:** crack the file 01999 interior (2285-byte
   wrestler records) to map the 271 moveset slots → MVS files → move names,
   or decoded motions stay unidentified.

Related open items (W2): `.mdl` geometry needs a VIF unpack interpreter
(community open problem since May 2026); TIM2 layout/CSM2 needs the ELF
TIM2 loader. KoC2 binaries live on the Oracle VM at `/data/koc2/`
(49,208 files, 2.76 GB, verified).

## File layout (Bannon, branch `muse/k3-tekken-wmxix-koc2-study`)

```
assets/moves/ik/
  README.md                  schema + coverage + naming + rules
  tekken/
    <CLIP>.json              383 per-clip files (T3_KING_* / T7_KING_* / T5DW_* / MADE_*)
    manifest.json            counts, classes, throws, gaps, naming, provenance
    README.md
  wmxix/
    manifest.json            gap record + calibration + naming pre-check + future pass
    README.md
  koc2/
    manifest.json            gap record + MVS blocker + what cracking needs
    README.md
```
390 files, ~6.9 MB. No clip data copied (referenced, not duplicated); no
ROM/ISO content; no invented names, durations, or values.

Per-clip file schema: `move_id` (clip id), `source`, `clip_refs`
(attacker Bannon clip + source clip ref; receiver null),
`side_by_side` (Bannon↔source pairing), `registry_moves` (with
`base_name`/`display_name` + `move_class` + `move_class_source`),
`move_class`, `bannon_library_move` (always null + reason), `ik`,
`positioning` (solo keyframes; attacker↔receiver null),
`reaction` (null + gap reason), `coverage` (`partial` + `gap_reason`),
`quality_flags`, `provenance`, `naming`.

## Verification performed

- All 383 Tekken clips fetched from `muse/web-upgrade` via API: 383/383
  ok, 0 missing, 0 failed; every file JSON-validated on fetch.
- Total keys 25,239 — matches the sibling README's frame count exactly.
- Sanity: T3_KING_R110 (left jab) — contact frame 10, elbowL 179.8° at
  contact (fully extended left arm), peak haL reach 0.938 m at the same
  time. Gate T5's handedness result reproduced in the derived data.
- Throw clips (18) exactly match the registry's throw=true distinct clips.
- All 383 files validate: required fields present, keyframes ordered
  start→end, no NaN/Infinity, naming fields on all 916 registry entries.
- Naming checks: exact + case-insensitive against M1 (934) + M2 (181) +
  Tekken (682) + WMXIX specials (83). M1∩M2 = 21 names (e.g. Ankle Lock,
  Chokeslam, Tombstone Piledriver) — N1's audit scope, noted for context.
- WMXIX sample clip (`0101_00A`) + track-joint map inspected to confirm
  both blockers from the data itself (29 tracks, anatomy UNRESOLVED/LOW).
- PR verified via API: 390 files added, 0 other changes, open, mergeable,
  base `main`. Nothing else touched — no engine HTML files, no bricks, no
  sibling branches. (First push briefly included an intermediate
  `tekken_summary.json`; removed in a follow-up commit `9f5b95cf` before
  the PR was opened. The PR body was also fixed after shell backtick
  expansion ate several fragments on creation — verified correct after
  the PATCH.)

## Boundaries kept

- `muse/web-upgrade` read-only via the API (converter, manifest, registry,
  clips — schema + data reference only). That branch was not touched.
- No duplication of M4 (clip registry), W7 (Dolphin/GDB), or W2 (MVS/01999
  RE). K3 consumes their published outputs and records the seams.
- No viewer built (separate lane's job); the pairing data is in the files.
- No merge — PR awaits Mars's review.
- Push method: Git Data API only (blobs → tree → commit → ref). A local
  `blob:none` clone was started and then discarded without any checkout or
  git operation inside it, per a security notice on cloned-repo content;
  the API path touches no local repo content.

## Local working files

- Lane report: this file.
- Generator scripts + fetched inputs: `/tmp/k3/` (ephemeral — analyze.py,
  build_rest.py, fetch_clips.py, push.py; inputs fetched via API). The
  built files live only in the PR.
