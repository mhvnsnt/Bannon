# Moveset Fill — WORKLOG

Mars ordered 2026-11-20 ~10:09: FILL IN ALL the movesets. The Pancrase movesets
(51/49/50 moves, 38 slotted) are ~10% of a real WWE 2K26 moveset. Fill every
moveset to the full 2K26 shape from the pooled library, and design Bannon's
extended slot model that goes BEYOND 2K26.

## Verified facts (from the real 2K26 files — SPEC.md)
- A 2K26 moveset has **358 slots** (CharMoveSetDataTable: 673 wrestlers × 358
  slots, 65.1% average fill ≈ 233 moves/wrestler; slots 325–349 are 0% fill,
  unused in v1.06).
- SPEC: `~/workspace/moveset-library-2k/SPEC.md` — §1.4 slot→situation map
  (data-inferred), §2 mapping tables (VPW2/KoC2/No Mercy/Fire Pro → 2K26),
  §3 Mars's naming (source-game prefix, numbered if needed), §4 entry format.
- Template: `~/workspace/moveset-library-2k/pancrase/funaki.json`
  (moves[] + moveset_2k26_shape, exact structure).
- Full per-slot table: `work/vm-data/slot_topmoves.json` (top assigned moves
  per slot index across all 673 wrestlers).
- 2K26 move names: `work/cam_move_names.json` (8,084 IDs);
  full records: `work/vm-data/cam_moves.json` (14,999).

## Sources
- `~/workspace/koc2-vpw2-moveside/side-by-side.json` — VPW2/KoC2 moves for
  all 44 compared wrestlers (741 shared / 2,890 VPW2-only / 3,989 KoC2-only).
- `~/workspace/koc2-vpw2-moveside/work/koc2-rosterdb.json` — 155 KoC2
  wrestlers, 441 costumes, 285 slots each.
- VPW2 decoded movesets (M1): `~/workspace/bannon-verify-and-complete/lanes/moves-m1/build/assets/moves/vpw2/*.json`
  (107 entries/wrestler — reconcile: named / unnamed-but-real / empty).
- Bannon PR #165's 1,515-move library (560 VPW2 clip-linked, 955 KoC2
  gap-marked) — cross-check source.

## Workers
- Fill worker — phase 1 (47 shared + Pancrase 3): pipeline + 50 moveset
  JSONs + FILL-REPORT.md + pooled_library.json.
- Extended-slots designer — BANNON-EXTENDED-SLOTS.md (structure only).
- Phase 2 (rest of VPW2 98 + KoC2 363 where moveset data exists) — spawns
  after the phase-1 pipeline lands.

## Rules
- REAL MOVES ONLY, every move cited to its source game + source file/record.
  No invented moves, no invented combat/animation values (null with reason).
- Each wrestler's OWN game's moves go in their REAL slots first.
- Pooled fill matched to the wrestler's style AND the slot's situation.
- Mars's naming throughout ("KoC2 Elbow" / "VPW2 Elbow", numbered if needed).
- Every variation is a DISTINCT move with a DISTINCT name.
- No repo pushes (the sweep handles it). No ROMs/ISOs. Read-only on other
  lanes' workdirs.

## Phase 1 — DONE 2026-11-20 (fill worker)

### Scope correction (found during the work)
- The brief said "47 shared + Pancrase 3 = 50", but Funaki / Suzuki /
  Takahashi ARE the 3 without KoC2 movesets inside the 47 keys of
  `side-by-side.json["wrestlers"]`. Unique phase-1 scope is **47 wrestlers**,
  not 50. No wrestler skipped; the 3 built from their existing JSONs and
  expanded. Stated in FILL-REPORT.md.
- The "107 entries/wrestler" figure in the Sources section above is the
  Pancrase count, not roster-wide: most M1 files carry 152–154 entries;
  only the Pancrase 4 (Funaki, Suzuki, Takahashi, Tamura) carry 107.
  Reconciliation in FILL-REPORT.md is per-wrestler and totals correctly
  (6,986 entries across the 47).

### Deliverables (all in this workdir)
- `movesets/<slug>.json` — 47 files, one per wrestler, SPEC §4 format
  following the funaki.json template.
- `FILL-REPORT.md` + `fill_report.json` — per-wrestler before/after, sources
  per move, unfillable slots with reasons, VPW2 reconciliation, variation
  capacity, pooled-library counts, verification results.
- `fill_movesets.py` (~2,400 lines) — the pipeline. Deterministic; re-run
  rebuilds everything. `--wrestlers "Name,Name"` builds a subset.
- `pooled_library.json` — 13,447 deduped Mars-named entries with provenance
  (VPW2 973, KoC2 2,933, No Mercy 1,255, 2K26 8,269, guides 17).

### Results
- Every wrestler: **235/358 slotted (65.6%)** — right at the 2K26 average
  (~233). 0 fillable slots left empty. 16,422 total moves across 47 files;
  5,491 clip-linked slotted moves (49.7% of assigned slots); 5,136 pooled
  fill moves used.
- Pancrase 3 before/after: Funaki 51/38 → 254/235; Suzuki 49/38 → 252/235;
  Takahashi 50/38 → 253/235. The other 44 had no prior moveset file.
- ALL VERIFICATION PASSED on the final run (JSON valid; display names +
  library_ids unique per file; slots unique, in 0–357, in the fillable set;
  slots_assigned / slots_clip_linked recompute; assigned_moves_36 resolves
  ≤36 and slotted unless the role takes no slot; every move slotted or
  unslotted-with-reason; no TBD display names; every move cites source).

### Slot map (derived, in `SLOT_RANGES` + `SYSTEM_SLOTS`)
- Fillable: **235 slots = 184 wrestling + 51 taunt**, from SPEC §1.4 +
  `slot_topmoves.json` top moves per slot. Unfillable by design: **123**
  (system/reversal/evasion, tag, entrance/victory 299–307, rope climb,
  ring in/out, barricade/ladder/table, TBD-only, no-data, unused 325–349).
- Slots 37 and 53 stay fillable despite near-zero 2K26 fill (inside
  fillable ranges with known situations).

### Key decisions (all in code comments)
- Pool keys: VPW2 (name, anim, category); KoC2 move ID; No Mercy move_id;
  2K26 (move ID, name); guides by name. Same name + different anim/category
  = different moves (392 same-name multi-category VPW2 cases, all different
  anims — variants split per Mars's rule).
- Mars naming groups by BASE name (trailing variant number stripped), not
  full name; cross-game base collision prefixes all with game; within a
  (base, game) group, originally-numbered entries keep their number,
  unnumbered take the bare name if free else smallest free number ≥ 2.
  Library_id collisions (slug erases punctuation/case) get numeric suffixes.
- Own moves first (VPW2 from M1 by slot; KoC2 rosterdb variant 0 only;
  Pancrase 3 guides reused verbatim, re-slotted). Own-move allocation
  prioritises finishers/signatures/VPW2 special grapples, then strength,
  then narrowest range, then name.
- Pooled fill: best-scoring candidate per empty slot (clip-linked +30;
  VPW2 +10 / No Mercy +8 / KoC2 +5 / 2K26 +0; donor style match +10;
  2K26 slot evidence +20; same-animation guard; flyer gate weight ≤115 kg;
  shoot-style wrestlers get no flyer dives). Fill entries flagged
  `pooled_fill` + note.
- Taunt fill: own taunts first (276–279 per template precedent), then
  pooled GENERIC taunts only — another wrestler's signature taunt never
  fills someone else's slots (`is_generic_taunt`, curated person-name
  sets verified against the full VPW2/NM/KoC2 taunt lists; 180 barred,
  405 usable). NM "Taunt NNN" placeholders + "NONE" excluded at load.
- 2K26 moves: named records only, combat/animation null-with-reason
  (SPEC §5 G1/G4). Names stripped of trailing whitespace at load.
- VPW2 numeric/generic-label entries (461 numeric taunt labels + menu text
  like "Strong Attack B") are real anims with no real name: reconciled in
  each file's `vpw2_unnamed_slots` block, NOT entered as moves (SPEC §3.6).
  The 193 unnamed-but-real strikes (menu 55/68) ARE entered with
  display_name null + `vpw2_unnamed_<anim>_<menu>` library_id.
- KoC2 specials matched by move ID (not name): Gedo's finisher and 4th
  signature are both named "Complete Shot" but different move IDs — the
  signature one is a reversal-category move, so it's flagged signature,
  in assigned_moves_36, and legitimately unslotted with reason.
- 20 assigned_moves_36 entries across the 47 are legitimately unslotted
  (role reversal — special grapples/signatures in counter categories);
  0 slottable ones unslotted (verified).

### Bugs fixed during the run
1. Slots 37/53 double-counted (fillable ranges AND system list) — removed
   from SYSTEM_SLOTS; 235 + 123 = 358.
2. `mars_naming` grouped by full name → generated "Elbow 2" collided with
   original "Elbow 2" — rewrote to base-name grouping.
3. Library_id slug collisions (punctuation/case erased) — numeric suffixes.
4. Person-named taunts filling slots ("Kobashi", "Misawa" on Funaki) —
   `is_generic_taunt` gate in FillIndexes.
5. VPW2 special grapples losing slots to ordinary own moves (81 unslotted
   assigned36 entries) — special grapples join the tier-0 allocation
   priority; re-ran, 0 bad remain.

### Open issues / phase 2 notes
- 2K26 combat values + clip linkage (G1/G4) still open; KoC2 variants
  beyond variant 0 not built; Fire Pro has no local extraction (G8);
  No Mercy is pooled fill only (no per-wrestler NM movesets in scope).
  NOTE 2026-11-20 ~11:28: Bannon PR #169 reportedly closed move→clip
  linkage (8,164/8,167) — a phase-2 refresh could upgrade this lane's
  2K26 fill moves from null-with-reason animation to real clip refs.
- The moveset creator (deployed 2026-11-20 ~11:15, 47 wrestlers at avg
  101.8 slots) regenerates from this lane's `movesets/` when it lands.
- Pipeline inputs: SPEC.md, slot_topmoves.json, cam_move_names.json,
  cam_moves.json, pancrase/*.json, side-by-side.json, M1 vpw2/*.json,
  koc2-rosterdb.json, K1 no-mercy by-category files. Outputs: movesets/,
  pooled_library.json, FILL-REPORT.md, fill_report.json. All read-only
  sources untouched; no pushes; no ROMs/ISOs.

## Phase 2 — COMPLETE 2026-11-20 ~17:11 (coordinator close-out)

### What happened
Two phase-2 workers were killed by runtime daemon restarts. The first
(died ~16:40, minutes after spawning) did no work and no damage. The
second extended the pipeline to all 209 wrestlers and completed the
full run at ~17:11 (FILL-REPORT.md + fill_report.json written
17:11:36) but was killed at 17:12 before reporting back. The
coordinator verified the outputs directly and wrote this section —
no work was lost.

### Enumeration (method + counts)
- VPW2-only: 51 — M1 decoded-moveset slots not in phase 1 (VPW2 has
  98 real wrestlers; 47 done in phase 1).
- KoC2-only: 111 — rosterdb wrestler IDs with movesets not in phase 1
  (rosterdb has 155 with movesets; 44 shared ones done in phase 1).
  Variant 0 only, same as phase 1.
- Total: 209 wrestlers (47 phase 1 + 162 phase 2).
- `koc2-no-moveset.json` lists the 216 KoC2 roster entries with no
  moveset data (staff entries etc.) — no movesets invented for them.

### Results (verified by the coordinator)
- All 209 files valid JSON, all at 235/358 slotted (65.6%) — right at
  the 2K26 average (~233). 61,918 total moves (phase 1: 16,417;
  phase 2: 45,501). 0 unfilled fillable slots. `verify_errors: []`.
- Phase-1 regeneration is byte-identical: sha256 snapshot check
  (`.phase1-snapshot/sha256.txt`) passed with 0 mismatches, and the
  phase-1 move total still sums to exactly 16,417.
- Clip-linked: 25,991 of 49,115 assigned slots (52.9%).
- Pool unchanged: 13,447 entries (VPW2 973, KoC2 2,933, No Mercy
  1,255, 2K26 8,269, guides 17).

### Finisher/signature gap (honest — needs a follow-up lane)
- 158/209 files carry a finisher flag, 159/209 a signature flag,
  50/209 carry NEITHER — essentially all VPW2-only wrestlers.
- Cause: VPW2 finishers live in unmapped params fields f37–f40 (known
  gap from the side-by-side work — Chono's STF, Misawa's Emerald
  Flowsion etc. do not appear as named moves in their VPW2 decoded
  movesets). KoC2 wrestlers ARE covered (rosterdb carries finisher +
  4 signatures — e.g. Chono's KoC2 STF is flagged finisher).
- Example: Stan Hansen has lariats (Corner Lariat Rush, Sky High
  Lariat, VPW2 Lariat 3, VPW2 Short Range Lariat) but no finisher
  flag and only 2 specials in assigned36.
- Closing it needs the VPW2 decomp's code or the remaining OSR/Impact
  Zone text movesets (only 5 of 47 available; rest need a browser
  fetch — Tapatalk serves JS shells to curl).

### 2K26 clip-linkage note (SPEC §5 G4 — NOT done)
- The PR #169 upgrade was NOT attempted: the phase-2 worker was
  killed before reaching it, and the coordinator did not re-run for
  a secondary objective. 2K26 fill moves still carry
  `clip_ref: null` with the G4 note.
- The only local move_clip_map.json files
  (`bannon-verify-and-complete/lanes/moves-k2/work/` and
  `lanes/w1-fixes/evidence/wireup/`, identical 23,613 B) map move
  NAMES → Bannon mocap clips (auto-generated by
  `tools/mocap/auto_map_moves.cjs`) — they are NOT the 2K26
  CAMMoveData-ID → Animation/*.clips linkage G4 needs.
- PR #169's reported 8,164/8,167 linkage was not verified from this
  lane (`pull_request_read` requires write-capable approval; not
  pursued for a secondary objective).
- Refresh recipe for a future lane: pull PR #169's actual mapping
  file (2K26 move ID → clip ref) from the repo, patch the pipeline's
  2K26 animation block, deterministic re-run (~25 min for 209
  wrestlers), re-verify.

### Pipeline
- `fill_movesets.py` now covers phases 1 + 2 (docstring updated).
  `--phase 1 / 2` builds one phase; `--wrestlers "Name,Name"` builds
  a subset. Default run builds all 209 (deterministic; phase-1 files
  regenerate byte-identically).

## Slot-correctness fix (2026-11-20, Mars's question ~12:27)

Mars asked to PROVE the fill put moves in the correct slots the way 2K
does — real 2K26 moveset vs ours side by side. The audit found three
systematic gaps; all three are fixed, the pipeline re-run, and the
verification re-run. Pre-fix outputs preserved in
`movesets-prefix-2026-11-20.tar.gz` (9 MB); the `.phase1-snapshot`
byte-identical check no longer matches BY DESIGN (every file changed).

### What was wrong (baseline, `audit_baseline.out`, 49,115 slots)
- Moonsaults at slots 122/124 on nearly every wrestler (260) — real
  2K26 puts strikes there (Head Punch 1 x367 at 122). Cause: No Mercy
  "Rope Inside Attack" pooled fill at 122 + VPW2 "Rope Rebound Attack"
  own moves (ranges [(87,89),(124,124)]) at 124.
- Pins in strike/grapple slots: 960 outside 177-178, 814 outside
  pin+ground-grapple. Cause: AKI pin attempts (VPW2/KoC2 grapple-category
  pins) slotting by source category. `classify_name` MISSED real AKI
  pins ("Forward Rolling Pin", "Leg Hook Pin", "Ground Abdominal Stretch
  Pin", "Rolling Pin") — bare 'pin' was not a pin word.
- Distance strikes in core grapple slots 12-47: 371 (Middle Kick, Toe
  Kick) — you cannot middle-kick someone you are locked up with.
- Flyer slots 150-168 filled 15/15 for ALL 209 wrestlers; taunts 51/51
  for all. Real 2K26: flyer mean 4.41/15 (34% at zero), taunts mean
  47.9/51. Real Nakamura + Rock: 0/15 flyer; real Nakamura: 36/51 taunts.
- Super Stomp x209 at slot 43 + Running Springboard Headbutt 1 x209 at
  slot 44 (2K26 slot-evidence scoring +20 on thin evidence; real 2K26:
  slot 43 is Super Stomp only x4, slot 44 is the Headbutt only x1).

### The fix (`fill_movesets.py`, `audit_mismatches.py`)
- **Kind-vs-situation gate** (`kind_ranges`, runs in `new_entry` at pool
  build AND in `make_entry` on final ranges): pins -> pin slots
  (177-178) + ground grapple (74-81, 83-86) only; dives -> dive ranges
  only (sentons also ground-strike 57-68; a dive with no dive range
  falls back to top-rope dive ranges); distance strikes (kick/stomp/
  dropkick words, except `Break*` clutch moves) barred from ranges
  overlapping 12-47 + (94,97), (184,192), (225,227), (229,230).
  Close-range strikes (elbow/knee/forearm/headbutt/punch/chop/hammer/
  lariat) STAY in grapple slots — real 2K26 puts 13-19% strikes there
  (Rear Forearm Smash x366, Headlock Punch, Argentine Knee Strike).
  Taunts exempt. Gated-out own moves become library entries with a
  reason (`_kind_gated_reason`), not wrong slots.
- **Assigned36 fallback**: a finisher/signature/VPW2-special-grapple
  whose kind leaves no valid range falls back to its RAW source ranges
  (verify_doc requires assigned_moves_36 slotted). The fallback MUST
  run from `_ranges_raw`: `new_entry` already empties the ranges at
  pool build, so `make_entry` sees `[]` — the first version only
  handled non-empty ranges and failed verification on 2 wrestlers
  (Fujinami's 'K. Yamazaki Kick Combo', Masakado's 'KO High Kick').
- **PIN_WORDS / classify fixes**: bare 'pin' via `\bpin\b` regex (a
  leading-space substring match false-positived on 'Pinpoint Stomping'
  — a stomp, 75 slots); 'spladle' added; '> pin'/'> cover' fixed
  (the old ' > pin' entries never matched — double space — so '> Cover'
  combos classified as strikes/dives). Bare 'crucifix' deliberately NOT
  a pin word (Crucifix Bomb is a bomb).
- **Leave-empty rules** (gate POOLED fill only; own moves always slot):
  35-37 + 42-44 no pooled fill (real 2K26: 80-81% zero); 150-160 pooled
  fill only with springboard evidence in own moveset (16/209 have any);
  163-168 pooled fill only with outside-dive evidence AND weight
  <=115kg AND style != shoot; 138-149 pooled fill only with dive
  evidence (21 wrestlers have none); 238-240 stays fillable for all
  (real 2K26: 99.7% full); taunts capped at 48 (real mean 47.9).
  Style 'combo' is NOT flyer evidence (Vader, Giant Baba, Hashimoto —
  combo-strike style). 'Running Tope Feint' is NOT outside-dive
  evidence (a feint is not a dive).
- **Pin deprioritization** in `fill_slot`: pins lose 15 points at
  non-pin slots, so a real grapple wins a ground-grapple slot.
- **Judgment call (flagged honestly)**: pins in ground grapple are 0 /
  4,827 in real 2K26 — but our wrestlers carry far more pins than 2K's
  ~2 each (AKI gives everyone pin attempts), so overflow pins go to
  ground grapple as the least-wrong home (a pin is done to a downed
  opponent). Documented in the code, not presented as 2K evidence.

### Results (after, `audit_after.out` + `verify_vs_2k26_after.out`)
- ALL VERIFICATION PASSED (run 3; runs 1-2 failed on the 2 assigned36
  moves above — root-caused and fixed, see fallback note).
- Total slotted 49,115 -> 44,960; mean 235.0 -> 215.1 (min 199 Funaki,
  max 226 Masakado).
- Pins outside pin+ground-grapple: 814 -> **0** (502 pins sit in ground
  grapple by design, 0 anywhere else). Pins outside 177-178: 960 -> 502.
- Dives outside dive ranges: 503 -> **0**. Dives in 8-11/122-124:
  273 -> **0**. Moonsaults at 122-124: 260 -> **0**. Super Stomp gone
  from slot 43 (42-44 empty unless the wrestler owns an avalanche move).
- Distance strikes in 12-47: 371 -> **8** — all 8 are the wrestler's OWN
  finisher/signature/special grapple kept in its real slot by the
  assigned36 fallback (Buchanan 'Scissors Kick' finisher, Kasai 'Low
  Blow Kick 2', Yamazaki 'High Kick Rush', Aoyagi/Nagai/Acid 'Middle
  Kick 5/6', Fujinami 'K. Yamazaki Kick Combo', Masakado 'KO High
  Kick'). Total strikes in 12-47: 1,903 -> 1,637 (the rest are
  close-range strikes, as in real 2K26).
- Flyer mean 15.0 -> **5.3**/15 (real 2K26: 4.41); 22 wrestlers at 0
  (real: 34% at zero — ours is lower because our NJPW/AJPW roster is
  more dive-heavy than 2K26's roster and 124 wrestlers have real
  outside-dive evidence). Taunts 51.0 -> **48.0**/51 for all 209 (real
  mean 47.9).
- Nakamura: 235 -> **217**/358 (real 2K26 Nakamura: 248). Now matches
  real on 35-37 (0/3 both), 150-160 (0 both), 122-124 (strikes both —
  ours puts Head Punch 1 at 122, real 2K26's #1 move there), 177-178
  (pins both). Honest gaps: real Nakamura fills 42-44 3/3 with Kinshasa
  variants (2K26-original moves we do not own; he is in the 19% who
  fill avalanche); real Nakamura has 0/6 outside dives while ours has
  6/6 (his VPW2/KoC2 movesets DO contain tope/con Hilo moves — our
  Nakamura is the puroresu Nakamura, not 2K26's); taunt distribution
  differs (see below). Real Nakamura's other 57 filled slots are
  OUTSIDE the fillable map (system slots) — see next section.

### Parent-baseline discrepancy (definitions)
- The parent's audit reported 747 pins / 273 dives / 177 strikes. The
  273 reproduces EXACTLY as dives-C (dives in slots 8-11 + 122-124).
  The 747 and 177 could not be reproduced under any definition tried:
  pins range 309-1,002 and strikes-C 371 / strikes-A 373 / strikes-B
  1,577 depending on definition. `audit_mismatches.py` reports all
  variants (A/B/C) so the numbers are checkable; the BEFORE/AFTER in
  this entry uses the audit's own consistent definitions.

### Known gap queued for the system-slots phase
- Taunt DISTRIBUTION: ours fills 241-251 (11/11) + 255-279 (25/25) +
  283-294 (12/12) and leaves 296-298 (wake-up taunts) 0/3, because the
  cap binds in ascending slot order. Real 2K26 means: 10.23/11, 22.84/
  25, 11.17/12, wake-ups 2.96/3 (full for 99% of wrestlers). Fix queued:
  exempt 296-298 from the cap, cap the other 48 taunt slots at 45
  (45 + 3 = 48 total, unchanged). Folded into the system-slots phase's
  pipeline edit + re-run rather than a standalone re-run.

## System slots (2026-11-20) — Mars's directive ~13:13

Mars: pull in ALL the 2K system slots. The 57 system slots the fill
excluded on purpose must now be FILLED from 2K's own data: decode which
slots they are from the real 2K26 movesets, pull names + animations via
the 2K26 clip linkage (PR #169), fill them per wrestler, re-verify.

### Decode (analyze_system_slots.py -> system_slots.json)
- 123 non-fillable slots: 42 system (>=90% filled) + 10 near-system
  (50-90%) + 28 sparse (<50%) + 43 never filled.
- Fill decision: **50 slots** = 42 system + 8 near-system (82, 91, 170,
  193, 213-216). Skip 181 and 197 (no clear modal — wrestler-specific),
  all 28 sparse, all 43 never-filled. Uniform rules for all 209 — NO
  per-wrestler real-data exceptions even though real Nakamura exists.
- Name overrides (explicit table, documented in system_moves.json):
  155 -> 'Normal Rope Climb', 154 -> 'Quick Rear Rope Climb', 17600 ->
  'Front Row Finger Point' (the 'IYO SKY 1' name is IYO's version of
  the same taunt), 55702 -> 'Ankle Stomp Reversal', 40308/40310/40312/
  40304/40300 -> base 'Dual X' names (drop the '- reversal' suffix).
  Slot 196 modal 'Normal' kept as-is (it IS the 2K26 name).
- Matched variants: 195 weight >115kg -> Powerhouse Comeback (ID
  42081, x139) else Fighting Spirit Comeback (42560, x283). 196 own
  dive evidence AND weight <=100kg -> Kip Up (9150) else Normal (9151).
  Weight-correlation grounding was NOT possible: CharProfileTable.jsfb
  strings are obfuscated/encrypted, so no 2K26 weights were decoded.
  Gender matching NOT possible: no gender field in KoC2 rosterdb;
  modal (male) ring in/out used for all, noted.
- Display-name dedup: no system display name collides with existing
  moveset names (checked: NONE). Dedup needed only WITHIN the system
  set: 17600 x7 slots, 29000 x3 (308-310 'Pacing 1'), 29300 x2
  (312-313 'Challenger 1') — numbered per the pipeline's existing
  collision rule ('Front Row Finger Point', '... 2', ... '... 7',
  ascending slot order). verify_doc forbids duplicate display names
  and requires each slot's move_id to have matching
  mapping_2k26.slot, so each slot needs its own moves[] entry.
- The old pipeline labels calling 137/222/223/228/237 'TBD-only' were
  WRONG — direct.jsfb decode resolves them (Apron Splash 2, Head Punch
  2, Powerful Punch, Buckle Bomb 2, Diving Double Axe Handle 4).

### PR #169 clip linkage
- PR mhvnsnt/Bannon #169, "2K26 move->clip linkage: 8,164 of 8,167
  moves linked", OPEN, branch muse/2k26-cliplink @ fb62057368.
  Local copies at ~/workspace/bannon-2k26-clip-link/ (the PR lane's
  own workdir); the 2.84 MB move-clip-linkage.json is too large for the
  MCP get_file_contents tool.
- Join chain: CAMMoveData f1 == motion ID; MotionAreaData 393 ranges
  tile 0-65534; clip record header u32 @ 0x08 == motion ID. Statuses:
  verified (194 — clip file extracted AND >=1 clip record parsed),
  file-known (7,962 — file named by range rule, present in
  bakedfile01/03 CAKs, not extracted), cae-only (8), unlinked (3).
- **All 50 system modal moves are linked: 48 file-known + 2 verified**
  (rope climbs 155 with 14 clips, 154 with 3 clips). Alternates also
  file-known (42081, 9150). system_moves.json is the pipeline's input
  (50 slots: 37 wrestling + 13 taunt; record_index + record_hash_u64 +
  family_hash_u64 from the name-matching cam record; all 50 matched).

### Pipeline changes (fill_movesets.py)
- SYSTEM_RANGES (24 range tuples covering the 50 slots) + SYSTEM_FILLABLE
  dict + asserts (50 total, 37 wrestling, 13 taunt). SYSTEM_SLOTS reduced
  to the 73 that stay empty, with corrected reasons. Assert now
  len(FILLABLE) + len(SYSTEM_FILLABLE) + len(SYSTEM_SLOTS) == 358 +
  three disjointness asserts. STRENGTH_ORDER gained 'system': 1
  (defensive). DIVE_RANGES gained (137,137) and (237,237). Module
  docstring gained step 4 (system fill).
- make_system_entry() builds the SPEC §4.1 entry directly (NOT via
  pool): library_id 2k26_sys_{move_id}_{slot}, role 'taunt' if kind ==
  'taunt' else 'move' (NOT role 'system' — existing 'system' role means
  library-only/no slot), slot_strength 'system', combat = NULL_COMBAT
  '2K26', animation.clip_ref {clip_file}#motion={move_id} + linkage
  status + PR #169, flags ['system_fill'], _clip True.
- System-fill step in build_wrestler (after pooled fill): iterate
  sorted(SYSTEM_FILLABLE), pick modal or matched alternate, dedupe
  display names within the doc, append; stats system_moves = 50,
  system_clip_verified = 2/wrestler. slots[] assembly picks system
  entries up automatically; clip_linked count also automatic (this
  changes its meaning — see report note).
- main() loads system_moves.json into ctx['system_moves'] with a
  key-set assert against SYSTEM_FILLABLE.
- verify_doc accepts SYSTEM_FILLABLE slots. write_report: 285 fillable
  (184 + 51 + 50 system), fully-filled = 285/358, system-fill summary
  line, honest note that ours now lands ABOVE the real 2K26 average
  233.1 (we fill more in-map slots than real wrestlers + all system
  slots). slot_assignment_rule + format_note mention system fill.
- Wake-up taunt fix (queued from the slot-correctness phase): WAKEUP_SLOTS
  = (296,297,298) exempt from the cap; other taunts capped at 45
  (TAUNT_CAP_NONWAKE); 45 + 3 = 48 total, unchanged.
- verify_vs_2k26.py: hardcoded SLOT_RANGES copy DELETED — now imports
  SLOT_RANGES + SYSTEM_RANGES from fill_movesets (ALL_RANGES); the
  breakdown shows system ranges for real + ours; "(outside fillable
  map...)" now lists only sparse/never slots.
- audit_mismatches.py: DIVE_RANGES gained (137,137) and (237,237).

### Bugs caught in testing
- Matched-alternate notes: the first make_system_entry printed the
  MODAL's count next to the alternate's name ('Powerhouse Comeback ...
  n=283' — 283 is Fighting Spirit's count). Fixed: alternates get a
  'matched variant' note citing the modal by name + count, in notes,
  wrestler_source, and origins.

### Results (full run #4, full_rerun_sys.log, ALL VERIFICATION PASSED)
- Total slotted 44,960 -> **55,410**; mean 215.1 -> **265.1** (min 249
  Funaki, max 276); total moves 68,113 (avg 325.9); clip-linked
  slotted 34,929 (63.0% of assigned slots — includes the 10,450
  PR #169 file-level links, 418 verified).
- System fill: 10,450 moves (50/wrestler), 418 verified (2/wrestler:
  the rope climbs). Variants: Powerhouse Comeback at 195 for 46/209
  (all >115kg), Kip Up at 196 for 70/209 (dive evidence + <=100kg).
- Mismatch counts UNCHANGED by the system fill (audit_after_sys.out):
  pins A/C 502 (all in ground grapple by design), B/C-noGG 0; dives
  A/B/C 0; strikes A 130, B 1,311, C 8 (the 8 own finisher/signature/
  special grapples kept by the assigned36 fallback). Flyer mean 5.3
  (same distribution); taunts 48.0/51 for all 209, now with the
  corrected distribution 11/11 + 25/25 + 9/12 + 3/3 wake-ups.
- Nakamura: 217 -> **267**/358 (real 2K26 Nakamura: 248). The +19
  overshoot is honest: our in-map fill (217) already exceeds real
  Nakamura's in-map (191) by 26 (taunts +12, flyer +6, scattered
  singles real leaves empty); system 50 vs his 48 filled of our 50
  system slots (+2 — he leaves 1 idle + 1 entrance slot empty) and
  his 9 sparse outside-map fills we skip (181 Landslide, 197 'Joe
  Gacy 5', entrance themes 299/301 'The Protector 1', 302/304 'The
  Protector 2', 303/305/307 'Golden Lynx 1'). Real Rock: 257/358,
  fills all 50 system slots, 8 sparse outside-map fills (181/183
  'Rock Bottom 1', 197 'The Rock 1', 300 'No Holds Barred 1',
  302/304 'Scorpion 3', 305/307 'Undisputed Strength 1').
- System moves landed per category (all 209 wrestlers, modal 2K26
  move unless noted): reversal — Ankle Stomp Reversal (82), Shove
  Back Reversal (221); evasion — Drop Down (90), Leapfrog (91);
  apron dive — Apron Splash 2 (137); barricade grapple — Head Slam
  (170); dual tag — Dual Powerbombs (193); comeback — Fighting
  Spirit Comeback, Powerhouse Comeback for 46 heavyweights (195);
  get-up — Normal, Kip Up for 70 athletic divers (196); ring in/out —
  Normal Ring In 1 / Normal Ring Out 1 / Normal Ring In 2 / Normal
  Ring Out 2 / Normal Apron Out 1 (198-202); rope climb — Normal Rope
  Climb, Quick Rear Rope Climb (203-204, both VERIFIED clips); tag —
  Stereo Suplex, Tag Punch, Stereo Flapjack 2, Stereo Russian Leg
  Sweep, Stereo Back Body Drop 1, Flying Shoulder Block, Aided
  Shoulder Block, Pinioning Body Blow (205-212); dual tag —
  Dual Suplexes / Dual Chops / Dual Spears / Dual DDTs (213-216);
  leg-caught counter — Leg Caught Clothesline 2, Leg Caught Dragon
  Screw (217-218); environment — Head Punch 2, Powerful Punch
  (222-223), Ladder Smash 1 (224), Buckle Bomb 2 (228), Powerbomb 13
  (232), Whipped into Barricade (234); top-rope dive — Diving Double
  Axe Handle 4 (237); system taunts — Front Row Finger Point x7
  (252-254, 280-282, 295); idle — Pacing 1 x3 (308-310);
  entrance/victory — Champion 5, Challenger 1 x2 (311-313).
