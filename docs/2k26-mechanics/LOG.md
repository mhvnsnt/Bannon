# LANE D LOG — mechanics-data spec

## 2026-11-23 ~19:39 EST — start
- Workdir created: `~/workspace/arcade-fight-move-2k26/lane-mechanics/`.
- Read the 10 Bannon mechanics docs from the local clone first (baseline),
  then re-verified ALL of them via the GitHub API on origin per the
  parent's API-first correction (see below).
- Local clone is stale: HEAD `945cd4235` (2026-11-21). Origin main at read
  time `74d6a41cabd8` (2026-11-24T00:38:31Z).

## 2026-11-23 ~19:40–19:47 — API-first repo reads
- Wrote `gh_read.py` (read-only API fetcher, pattern from
  `landing-round2-2026-11-23/gh_check.py`).
- Fetched from origin main: all 10 mechanics docs + both clip maps.
  Diff vs clone: 7 prose docs + 3 physics-reference files byte-identical;
  `move_clip_map.json` (241→256 entries) and `combat_clip_map.json`
  (119→133 + 11 changed) differ — API versions used in the spec.
- PR #433 verified on origin: "Move variants: pin 193 real 2K26 moves
  into 7 wrestlers", merged 2026-11-23T03:15:30Z into
  `muse/wrestling-arcade`. Fetched VARIANTS-REPORT.md, pin-plan.json,
  2k26-mapping.json.
- PR #231 verified: 97 AnimIT clips, merged 2026-11-22 into
  `muse/web-upgrade`; branch `muse/animit-k26-clips` @ `b81e119a5f87`.
- `assets/moves/2k26/` on main holds 17 entries (more than PR #231's 97
  clips: coverage/contact-timing/roles/opponent-tracks/move-slots maps).
  Fetched all small ones + clip-catalog.json + animit-move-slots.json
  (raw download path added to gh_read.py — contents API doesn't inline
  >1 MB files; first attempt returned 0-byte files).
- Fetched `docs/moveset-fill/` set from `muse/wrestling-arcade`:
  BANNON-EXTENDED-SLOTS.md (read fully), system_slots.json,
  system_move_table.json, real2k26_movesets.json, system_moves.json,
  fill_movesets.py (SLOT_RANGES + SYSTEM_RANGES extracted), FILL-REPORT.md
  (slot-map section read).

## 2026-11-23 ~19:47–20:00 — local .jsfb decoding
- `cam_moves.json` analyzed: 14,999 records; f1 = motion ID (8,167
  distinct non-sentinel); f2 distribution + name-class correlation;
  position-keyword taxonomy; " - " suffix taxonomy; Reach subsystem (153);
  f1-vs-f4 (4,981 differ); f3/f5 hash stats.
- Found pre-made decoder `~/workspace/2k26-extraction/jsfb_fields.py`
  (used as-is for small tables); wrote recursive extension `jsfb_walk.py`
  for nested tables (genuine gap — no existing nested decoder arcade-side).
- Decoded: MoveSetComboLinkersTable (118 sets, full name list; FNV tests
  negative; no chain payload), CharMoveSetDataTable structure (673 records,
  7-field table, f0 = 358-vector, f2 = 36-vector per VARIANTS-REPORT),
  CharProfileTable (922 profiles, 53-field table; f6 = height inference
  153–222 cm; most scalar fields are offsets/hashes), CAMMoveData full
  field-presence scan (56-field vtable; f10/f14/f15/f16/f17/f18/f32/f54
  distributions; 1,982-record subset found).
- MoveSetPatch (9), InvalidMovesetMoves (1 hash), CAMoveSet_Blocker
  (undecoded — root shape differs, dumper crashes).

## 2026-11-23 ~20:00–20:05 — SPEC.md hunt (negative result)
- `moveset-library-2k/SPEC.md` not found: absent locally, branch
  `moveset-library-2k` 404 on origin, path 404s on main / web-upgrade /
  wrestling-arcade. Also missing locally: cam_move_names.json,
  slot_topmoves.json, moveset2k.ts. Recorded as HANDOFF NEED H2 in the
  spec (§7) and HANDOFF.md.

## 2026-11-23 ~20:05–20:15 — spec + handoff written
- `2k26-mechanics-data-spec.md` (841 lines): §§1–9 + appendices.
- Three precision fixes on re-check: f32 field-count totals (12,688 /
  2,243 / 68, not the top-shape counts); slot 196 + 237 fill-rate
  attributions (modal_n vs slot fill rate separated).
- `HANDOFF.md` written (landing path proposed:
  `docs/2k26-mechanics/2k26-mechanics-data-spec.md`).
- No pushes made (round-2 coordinator active). No `bannon-*` workdir
  touched. No browser work needed. No approvals triggered.
