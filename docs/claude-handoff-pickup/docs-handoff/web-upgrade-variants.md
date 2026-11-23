# Bannon Web Upgrade — Move Variants Lane (2026-11-19)

Branch: `muse/web-upgrade-variants` (off `muse/web-upgrade` @ `6eec7cde`).
Status: IN PROGRESS — data + engine wiring done; base verified at
ph 0.16 + 0.46 on the rigged GLBs; all 5 variants pass the look-check
at ph 0.15/0.45 (see Frames). Gate run 5 attempt 1: V1/V2/V3/V5 PASS,
V4 FAIL — the ph-0.75 milestone could never hit (the clip stops at the
ph-0.50 release by engine design; see "The delivery interruption").
The gate now keys `_aftermath` to the victim's HP DROP at the release
(the landing itself) and reads V4 damage AT the release (the drive-end
read is wiped by the pinfall match-over reset). Run 7 attempt 1
(2026-11-19 ~22:06–22:21 EST): V1/V2/V3/V5 PASS, V4 FAIL on maxDmg=0
(the state-keyed `_aftermath` fired late + the drive-end hp read) —
all 6 drives landed all 3 shots (`_1:ph0.15 _2:ph0.45
_aftermath:landed`, P1 37–42 / RECV 74–84). Attempt 2 died mid-base
on a VM restart (2026-11-20 03:33 UTC); run 7b (attempts 2+3, with
the hp-keyed `_aftermath` + at-hit damage capture) is running to
close V4 and the landing frames. Attempt 2 (resumed) was a wash:
the box load spiked to 51 (three lanes' chromiums + mednafen +
apt-get at once) and its drives timed out (base first try
`_aftermath:timeout` on the poll-start-baseline race; base retry all
timeouts, P1 183/RECV 366 — the delivery looping; var2's _1/_2
snapshots identical, clipW=0 — the game starved). The loop was
killed at 04:06 UTC, but it had already launched attempt 3 (gate
pid 10771, orphaned, running detached with the FIXED gate:
`fullHpV`-baseline `_aftermath` + state fallback + at-hit damage
capture). Attempt 3 finished: V1/V2/V3/V5 PASS, V4 FAIL (maxDmg=0
— the at-hit capture is diagnosed in run 8). Run 8 attempt 4
(freeze-first + modal dismiss + damage logging) died at 23 min on
the disk-quota outage (tee SIGTERM'd writing run.log) after the
base retry (P1 36/72, all 3 hit) + var2/var3 partial frames; its
var2 _1 frame exposed the MATCH-END screen (see "Gate finding —
the match-end screen"). The lane's core is DONE (variant system +
5 real variants, wired, V1/V2/V3/V5 PASS, look-checked at ph
0.15/0.45 in run 5); V4 (gate damage read) + true landing frames
remain open, blocked on the quota + the two gate fixes above.

## What Mars asked for

Study the real commercial game animations, then make OUR OWN variations —
or tweak the actual ones and save each as a NEW MOVE with a NEW NAME.
His example: "like how they have chokeslam one, chokeslam two, all the way
through like 13." Every new animation and every tweak/edit gets saved as a
completely new move with its own name.

## Mars's core ruling (2026-11-19 ~19:17): VERIFY THE BASE FIRST

The moves are the #1 priority of the whole program, and the retarget +
playback was never verified by watching it play on a real body next to the
real game. The standard for EVERY move now: (1) study the real game move
frame by frame; (2) retarget the full body onto a real rigged model;
(3) play it back side-by-side with the real game footage; (4) if it
doesn't match — positions, timing, contact, sell — it's WRONG, fix the
retarget, don't ship it. For this lane that changes the sequencing:
Chokeslam 1's FBX retarget goes through all 4 steps BEFORE variants ship
on it, and every variant then goes through the same 4 steps. If the base
retarget is wrong, this lane reports it (with the frames showing the
mismatch) instead of building variants on a broken base.

The "real footage" for Chokeslam 1 is the FBX capture itself
(`WRESTLING_CHOKESLAM`, staged from mhvnsnt/wrestling-game) — there is no
separate video of it, so the side-by-side is the capture's own motion
played on the rig (the base drive) against each variant's motion on the
same rig at the same phases. Step 1 (frame-by-frame study of the capture)
is done — see Verification. Steps 2–4 are the harness gate + look-check.

## Mars's move order (2026-11-19 ~19:22): EASY first, PERFECTED

Easy list: powerbombs, chokeslams, punches (different styles), suplexes,
fallaway slam, clotheslines, lariats, big boots, strikes (different
styles), elbows. This lane's Chokeslam family is IN the easy list, and so
is the queued German Suplex family — good alignment. His method note:
moves SHARE setups (a powerbomb starts almost like a piledriver setup) —
study move FAMILIES, one setup covers several moves; study REAL wrestling
(real matches/footage) + the real games, don't guess. A separate
easy-move retarget lane owns filling the clip gaps (clothesline/lariat/
big boot/fallaway have ZERO clips; several easy moves map to the wrong
'Climbing A Rope' fallback) — this lane does NOT duplicate that work; it
stays on the VARIANT system + Chokeslam variants from the verified base.

## What was already here (the brief was outdated)

Two variant systems already existed in the engine (July 2026), but neither
one was the variant system Mars asked for:

1. **BANNON_VARIANTS** — 42 PROCEDURAL moves (24 families, numbered names
   like SWANTON BOMB 1/2/3) with VAR_* pose-math clips. Numbered, but the
   clips are procedural, not real captures — and none of the 42 are in
   `bannon_move_library.json`; they live only in `move_variants.json`.
2. **BANNON_MOVE_VARIANTS** — 728 manifest entries (104 bases × 7 kinds:
   MIRROR/SNAP/SLOW/KNEELING/SITOUT/HARD/DELAYED) derived ON DEMAND at
   runtime via `window.__deriveVariant`. Real selectable moves, but the
   clips are runtime derivations, not files — and the names are pretty
   ("Snap Powerbomb"), not numbered.

What did NOT exist: variants IN the move library as first-class entries,
variants derived from REAL clips with lineage/provenance, numbered naming
for real-clip variants, source_game/display-name computation, or
registry/moveset wiring for variants. That is what this lane built.

## The variant system (design)

### Data model

Each variant is a FULL library entry in `assets/moves/bannon_move_library.json`:
its own name, its own grapple position (`CHOKESLAM_2`), its own clip
binding, its own data (power/from/style/deliver). Linkage fields on every
variant entry:

| Field | Meaning |
|---|---|
| `base_name` | the working name the display name is computed from |
| `display_name` | computed (see the naming rule below) |
| `source_game` | `"Bannon"` for our own variations |
| `variant_of` | the base move's name (`"Chokeslam"`) |
| `variant_number` | the number (`2`) |
| `variant_kind` | the derivation kind (`SNAP`, `MIRROR`, …) |
| `base_move` / `base_clip` | the real base animation it derives from |
| `provenance` | WHAT CHANGED, in plain words |

The base entry carries `source_game`, `base_name`, `display_name`, and a
`variants` list (the variant names). The single source of truth is the
spec file `tools/moves/variant_families.json` — the derivation tool and
the builder both read it.

### Clip rule

Every variant's animation is a NEW clip file with its own ID, derived from
the real base capture through `tools/moves/derive_clip_variants.py`, which
reuses `tools/mocap/harvest.py`'s own recipes (the same math the engine's
`BANNON_CLIP_VARIANTS` runs at runtime) — applied OFFLINE so each variant
is a real file. The base clip is never overwritten, and a variant is only
ever derived from an ORIGINAL, never from a derivation. Two-performer
clips derive BOTH halves with the same recipe, so the P1 + `__RECV` pair
stays in step.

Clip keys are NUMBERED (`WRESTLING_CHOKESLAM_2`), not kind-suffixed:
`loadClipFor` tries `__deriveVariant` FIRST for `_SNAP`/`_SLOW`/… keys,
which would shadow the file with a runtime derivation. Numbered keys
always fetch the file; the kind lives in the library entry + index
metadata instead.

**Ingest note:** the task brief said to ingest new clips through
`node tools/mocap/ingest.cjs`, but ingest.cjs ingests `.fbx`/`.bvh`/`.glb`
from `assets/mocap/` — these derived clips are JSON, and the repo's own
variant tool is `harvest.py` (which is what writes derived JSON clips +
index entries). Same outcome (new files, own IDs, maps consistent);
documented here rather than forced through the wrong tool.

### Distinctness (the bar a variant must clear)

Measured at the same ABSOLUTE TIME (harvest.py's rule — a retimed variant
has an identical pose path and would read as a duplicate under phase
alignment, while on screen it is already finishing as the base is still
winding up). TWO measures, because the clip families differ in shape:

- **pose divergence** (harvest.divergence): per-joint displacement, body
  heights. Only defined for clips WITH pose blocks (AKI clips).
- **bones divergence** (new, in derive_clip_variants.py): per-bone angular
  distance in radians, sampled at absolute times. The WRESTLING clips are
  bones-only (no pose joints), so harvest.divergence() reads 0.0 on them
  and this is the measure that decides.

A variant SHIPS (its files are written) only if it clears the bar in
`derive_clip_variants.py` (bones mean ≥ 0.05 rad OR bones peak ≥ 0.30 rad
OR pose mean ≥ 0.06 OR pose peak ≥ 0.18 OR duration delta ≥ 0.30s).
Anything under it is reported as QUEUED with its exact numbers and its
files are NOT written — the derivation is deterministic from the spec +
base clip, so nothing is lost, and an undistinct variant must not reach
the library as a real move.

### Display names (Mars's rule, 2026-11-19)

Pulled moves keep their ORIGINAL names. When the same base name exists in
more than one source game, disambiguate with the source game in
PARENTHESES: "Chokeslam 1 (No Mercy)", "Chokeslam 1 (VPW2)",
"Chokeslam 1 (2K22)". NO TWO moves may share the same display name.
Bannon-original variations get Bannon names, parenthetical only on
collision (source Bannon). The parenthetical is a disambiguator on top of
the working name, not a canon name — numbered working names
(Chokeslam 2, 3, …) still rule until Mars names them in the canon pass.

Implementation: `name` stays the working name (this lane renames nothing);
`display_name` is COMPUTED from `base_name` + `source_game` + collision
state by `compute_display_names()` in `tools/moves/build_move_variants.py`
and by `BANNON_VARIANT_MOVES.displayName()` in the brick. The builder's
`--check` mode enforces uniqueness over the computed display names of the
WHOLE library and fails the run on any collision. v1 has no collisions, so
no parentheticals appear anywhere yet.

**Follow-up (not v1):** the engine's editor/pickers display `m.name`
today; when the first real collision lands, they must prefer
`display_name`. The field + computation are in place; the display switch
is a one-line change per surface, deliberately deferred until a collision
exists to display.

### Wiring: library → registry → moveset → game

For a variant (Chokeslam 2 as the example), the full path is:

1. **Library** — `bannon_move_library.json` grapples entry (name, pos
   `CHOKESLAM_2`, power 88, lineage fields). Live in-game automatically
   via BANNON_MOVE_LIBRARY.
2. **Maps** — `move_clip_map.json` (`Chokeslam 2` → `WRESTLING_CHOKESLAM_2`,
   engine `CHOKESLAM_2`, score 99, exact); `combat_clip_map.json`
   (`CHOKESLAM 2` → clip, limb BODY, score 99, exact);
   `fbx_move_map.json` catalog entry APPENDED AT END (clipFor returns the
   FIRST clip per engine key, so the base stays the default for its key);
   `clips_available.json` gains the 10 new keys (else the pools drop them
   as phantoms).
3. **Registry** — `moveset_sources.json`: a `"bannon"` moveset for
   wildebeest, APPENDED after `no_mercy` (it must NOT become first —
   merge_roster seeds roster defaults from the FIRST moveset, and no_mercy
   stays first). 5 entries, slot `grapple_front_heavy`, kind null.
4. **Roster** — `roster_movesets.json`: variant clip keys appended to
   BANNON + WILDEBEEST `ST_F_HGRAP`/`ST_F_LGRAP` buckets (WILDEBEEST's
   string bucket became a list; his missing `ST_F_LGRAP` was created).
5. **Engine** — the `BANNON_VARIANT_MOVES` brick (canonical source
   `tools/variants/bricks/BANNON_VARIANT_MOVES.js`, injected into BOTH
   engine files by `tools/variants/inject_variant_wiring.py`):
   `CHOKESLAM_2..6` grapple positions (shallow copies of CHOKESLAM's
   setup, own `.mocap.DELIVER` clips), the base CHOKESLAM `.mocap`
   binding (only if unbound — a manual equip always wins), the variant
   positions pushed into `GRAPPLE_POS_NAMES` (the AI random pool), and
   the VARIANT PIN wrapping `__resolveMoveClip` (manual-equip-wins, same
   shape as the AKI-EXACT PIN). CAPTURES + PAIRS entries for the 5 variant
   clips in both engine files (the PAIRS hook makes the receiver play the
   `__RECV` clip in step, automatically).
6. **Pickers** — `BANNON_FRONTEND.js` sourceLabel + `src/data/model_sources.ts`
   gameLabel both gain `bannon: 'Bannon'`; the moveset index
   (`src/data/moveset_sources_index.ts`) is regenerated — wildebeest now
   lists no_mercy (5) + bannon (5), default still no_mercy. The bannon
   moveset is an additional picker option, not the default.

All of it is built by `tools/moves/build_move_variants.py` (idempotent,
additive-only, `--check` mode validates without writing) from
`tools/moves/variant_families.json`. Regen-safety: the two mappers
(`auto_map_moves.cjs`, `map_combat_moves.cjs`) load
`tools/mocap/variant_overrides.json` (written by the builder from the
spec), so a mapper regen keeps the variant bindings instead of re-scoring
"Chokeslam 2" onto the base clip — same role as AKI_OVERRIDES, driven
from the spec instead of hand-edited.

**Regen ordering:** `build_moveset_sources.py` rebuilds
`moveset_sources.json` from scratch, and `gen_roster_movesets.cjs`
rebuilds `roster_movesets.json` from scratch — either regen wipes this
lane's patches to those two files. After any regen of either file, re-run
`build_move_variants.py` to re-apply the variant wiring (same pattern as
merge_roster). The fbx_move_map catalog entries are the roster pool's
source, so a roster regen also re-seeds variant clips into buckets on its
own.

## The first variants — Chokeslam family

Base: **Chokeslam 1** = the existing "Chokeslam" (`WRESTLING_CHOKESLAM`,
5.667s, 32 keys, bones-only Mixamo capture, staged from
mhvnsnt/wrestling-game — recorded as source_game `"wrestling-game"`, the
staging origin, NOT a commercial game title).

| Move | Kind | Power | Clip | Dur | What changed | Bones divergence (mean / peak) |
|---|---|---|---|---|---|---|
| Chokeslam 2 | SNAP | 88 | WRESTLING_CHOKESLAM_2 | 4.08s | retimed snap curve (u^2.2, 0.72x) — the grip-to-slam rips through | 0.460 / 3.585 |
| Chokeslam 3 | DELAYED | 86 | WRESTLING_CHOKESLAM_3 | 8.50s | delayed curve, 1.5x — the victim hangs at the top before the drop | 0.570 / 2.440 |
| Chokeslam 4 | MIRROR | 84 | WRESTLING_CHOKESLAM_4 | 5.67s | mirrored — thrown with the other hand | 0.926 / 4.651 |
| Chokeslam 5 | SITOUT | 90 | WRESTLING_CHOKESLAM_5 | 5.10s | sit-out finish — retimed delivery (u^1.4, 0.9x), amplitude 0.80 | 0.326 / 4.224 |
| Chokeslam 6 | HARD | 92 | WRESTLING_CHOKESLAM_6 | 3.51s | hard slam — fast retime (u^2.6, 0.62x), amplitude 1.12 | 0.503 / 3.585 |

All five clear the distinctness bar by wide margins (bar: bones mean
0.05 / peak 0.30; lowest variant is SITOUT at 0.326 mean, 6.5x the bar).
Pose divergence is 0.000 for all five — expected: the WRESTLING clips are
bones-only, which is why the bones measure exists. Every variant's
`__RECV` half diverges too (bones mean 0.27–0.68), so the receiver's
animation differs as well. P1/RECV pairs verified in sync (same dur + key
times). Mirror math verified exact (max error 0.000000 over 192 checks).
Base clips unmodified.

**5 of 5 planned variants are REAL by data** (distinct clips, measured
above). Under Mars's core ruling, "real" also requires playback
verification — base verified first, then each variant side-by-side
against the base on the rig. That verification is in progress (see the
harness gate below); no variant ships until it passes the look-check.
0 queued by distinctness.

## Verification

### Offline checks (all passing)

- `build_move_variants.py --check`: display names unique across all 185
  library moves (0 collision groups); base is an original capture; all 5
  variants wired library+maps+catalog+avail+registry+roster.
- `derive_clip_variants.py --report`: divergence numbers above.
- Mapper regen: `auto_map_moves.cjs` re-run reproduces the map with the
  variant bindings intact (count 255 → 260; new keys exactly the 5
  variants; no removed keys; no changed values; key order is the
  generator's canonical order). The combat mapper could NOT be re-run
  end-to-end in this checkout — it scans `assets/mocap/*.fbx`, which is
  excluded from this sparse checkout (the FBX download stalled twice);
  running it here saw 0 clips on disk and would have wiped the map, so
  the map was restored and the override was verified by direct
  application test instead (5 keys applied, CHOKESLAM 6 correct, GORE
  untouched). A full combat-mapper regen needs a checkout with
  `assets/mocap/` present.
- `node --check` sweep over ALL inline `<script>` blocks in BOTH engine
  files (final, 2026-11-19 ~20:50 EST, after the frontend re-injection):
  **223 blocks (v150) + 215 blocks (.src.html), 0 failures.** HEAD is
  222 + 214 by the same count — the delta is exactly the one new
  BANNON_VARIANT_MOVES brick block per file (the frontend re-injection
  replaced its brick in place, adding no block). Re-run after the
  displayName re-injection (~21:40 EST): 223 + 215, 0 failures again.
- **Clip conventions (DONE 2026-11-19 ~20:45 EST):** the census
  (`tools/model_diag/clip_convention_census.cjs --json` — the plain run
  crashes at the report write on a pre-existing `CONV_DEG is not
  defined` bug, line 212; `--json` exits before it) measured all 10
  variant clips OFFSET, confidence 1, margins 131.7–151.5 deg. The 10
  rows are appended to `assets/moves/clip_conventions.json` (decided
  655 → 665) in the table's own format (margin = min across voting
  tracks, same as the WRESTLING_* rows). The base row reproduces exactly
  (131.2), validating the conversion. Diff: 142 insertions, 2 deletions
  (the note line + the decided count — both intended).
- gitleaks: CLEAN for this lane (2026-11-20 ~05:44 UTC): full-scan
  found 54 `generic-api-key` hits, ALL pre-existing base content —
  52 in the engine files at lines ≤40,030 (my brick starts at line
  65,100 in v150 / 62,412 in .src.html) and 2 elsewhere; the flagged
  lines are game-content keys (`key:'brick54.heavy_punch_ufc'`,
  `key:'combat.reversal2k'`), not secrets. ZERO leaks in any file
  or line this lane added or changed.
- Deletion check: CLEAN (2026-11-20 ~05:39 UTC):
  `git diff --no-renames --diff-filter=D` vs `6eec7cde` is EMPTY —
  zero deleted files.

### Base capture study (ruling step 1 — done 2026-11-19)

`WRESTLING_CHOKESLAM` studied frame by frame (32 keys, 5.667s) before any
variant is judged against it:

- **Attacker:** the LEFT arm is the grip arm (LeftArm rx +52–72° through
  the middle of the clip); hips lean ~+20–31° forward; hips rz swings to
  −133.7° at ph 0.75 (the slam follow-through twist); spine stays near
  upright throughout.
- **Receiver:** hips rx never exceeds ±30° at any phase — **the victim is
  NEVER inverted in the capture**; they dangle upright by the throat and
  are driven down. Arms flail (RightArm +75° at ph 0.60, −63° at ph 0.90).
- **Consequence:** any frame showing the victim upside-down during the
  clip is NOT faithful to the capture — it is a playback problem, not the
  move. (The run-2 var2 ph0.15 frame showed the victim upside down; it is
  flagged for re-judgment against the base reference frames, not taken as
  evidence the variant is wrong — the capture says upright.)

### Harness gate (V1–V5) — run 7 attempt 1 (2026-11-19 ~22:06–22:21 EST)

`tools/harness/variant_chokeslam_gate.cjs` (modeled on
`aki_gore_gate.cjs`, port 8912):

- V1 wiring (in-page probes) — PASS (library/registry/moveset/clip-map
  queries all resolve the 5 variants + the base).
- V2 clip-diff probe (in-engine numeric distinctness) — PASS (SNAP
  mean 0.42–0.69 / peak 1.14–2.23, MIRROR 0.81–1.13 / 1.98–4.67,
  round-trip 0, 16 bones — every variant differs from the base).
- V3 live drive (base + variants actually playing, clip log) — PASS
  (attempt 1: base 37/74, var2 37/74, var3 36/72, var4 38/76,
  var5 42/84, var6 26/52 — P1/RECV plays in step, own clip each;
  attempt 3: base 39/78, var2 6/12 [retry — first try interrupted
  at ph 0.34, attacker grabbed], var3 35/70, var4 36/72, var5 36/72,
  var6 36/72).
- V4 health (hit lands, no NaN, no page errors) — FAIL in attempts 1
  AND 3: max per-drive damage read 0 both times. Attempt 1's cause
  was the drive-END hp read (wiped by the pinfall match-over reset).
  Attempt 3 (with the at-hit capture) STILL read 0 — the capture is
  being diagnosed (run 8 base-only probe, with explicit damage logging:
  baseline/hitHp/dmg per drive). The release itself deals 240
  (probe-measured, no-freeze). V4's other signals are clean in
  attempt 3 (NaN 0, page errors [], inRing true; deformation spikes
  69 — noted, not a V4 criterion).
- V5 regression (normal strike still works) — PASS.

**Gate finding — the match-end screen (2026-11-19 ~23:50 EST):** the
modal dismiss fixed the PROMO, but run 8's var2 _1 frame shows the
MATCH-END screen ("VIPER WINS" + REMATCH / MAIN MENU) — a different
overlay (`#btnRematch` / `#btnRematch2`, engine lines 1607/1628).
The previous drive's pinfall ends the match and the result screen
stays up; the gate's drive fires without restarting the match, so
later drives' screenshots catch the result screen. Next gate fix
(not yet implemented): click REMATCH (or hide the result overlay)
between drives. **Gate finding — the landing frame needs an in-page
freeze (same night):** freeze-first did NOT produce the landing —
run 8's base `_aftermath` still shows the post-move clinch. The
poll's iterations are seconds-long under load, so the hp-drop hit is
detected seconds after the release, by which time the victim has
recovered. The robust fix is an IN-PAGE hook (wrap `_releaseSlam`
at gate setup to set `TUNE.timeScale=0` the moment the release
fires — no Playwright round-trip), so the game freezes AT the
release and the slow poll finds it already frozen. Not yet
implemented — blocked by the disk-quota outage (see below).
**Disk-quota outage (2026-11-20 ~05:00–05:30 UTC):** writes to
`/home/hatch` failed intermittently with "Disk quota exceeded"
(EDQUOT) although `df` shows 48G free — a quota, not disk-full.
It killed run 8 attempt 4 (tee died writing run.log, session
SIGTERM'd after 23 min) and blocked edits/commits until it cleared
~05:30 UTC. Top consumers (other lanes' work, not this lane's):
`unreal-engine/` 34G, `grok-declined-items/` 31G,
`bannon-glb-copy/` 13G. This lane's footprint is ~1.2G. If the
quota fills again, the gate runs + the push block until the
coordinator frees space or raises the quota.

**Gate finding — the `_explicitMove` flag (2026-11-19):** the first two
gate runs' base drives never played the base clip (0/0 plays) while the
var2 drive played its clip. Root cause, found by reading the engine:
`BANNON_STYLE`'s `hookDeliver` wrapper (BANNON_v150.html ~57685) wraps
`grappleDeliver` and re-picks a RANDOM move from the position pool on
every delivery unless `attacker._explicitMove` is set — and NOTHING in
the engine ever sets it. For position CHOKESLAM the pool is all 8
chokeslam-family moves (`matchesPos` is a substring match, so
CHOKESLAM_2..6 match 'CHOKESLAM'), so the base drive delivered a random
family member; for CHOKESLAM_2 the pool is Chokeslam 2 alone, so the
var2 drive was deterministic. The gate now sets `_explicitMove` on the
attacker before `execGrappleMove` (cleared after the drive) so the move
fired is the move driven. In NORMAL play the re-pick is the intended
variety mechanism — and the variants ARE in that pool, so they appear in
real matches.

**Gate history:** run 1 (325s) V1 PASS / V2 FAIL (wrong probe channel —
J joints on bones-only clips) / V3 partial / V4 PASS / V5 PASS. Run 2
crashed at ~9.4 min (browser died; no report). Run 3 attempt 1 reached
the base drive (V1 all-wired, style hook confirmed armed in-page) then
crashed on a `page.screenshot` 30s timeout; attempt 2's browser died
during boot; the retry loop itself was SIGTERM'd at ~10 min. Run 4
attempt 1 PROVED the base clip plays (milestones ph 0.15 AND ph 0.45 hit
— the `_explicitMove` fix works) but the renderer died during the
`_aftermath` poll. Run 4 attempt 2 COMPLETED: V1 PASS, V3 PASS (base
played P1 1 / RECV 2 — PARTIAL, base only), V2 FAIL ("no model on either
fighter"), V4 FAIL (hitLanded=false, damage=0 — the delivery ABORTED
after one clip frame at ph 0.02; see below), V5 PASS. Run 4 attempt 3
reached ph 0.46 with the delivery progressing (no abort — the abort is
FLAKY, not deterministic) and landed frozen _1/_2 frames, then the VM
RESTARTED mid-run (uptime showed 2 min) and killed the loop. **Run 5
attempt 1 (GLB-bound, all 6 drives, 2026-11-19 ~20:45–21:08 EST):
V1 PASS, V2 PASS, V3 PASS, V4 FAIL, V5 PASS (exit 1, V4 only).**
V2 numbers (in-engine, 16 bones): SNAP mean 0.42–0.69 / peak 1.14–2.23;
MIRROR mean 0.81–1.13 / peak 1.98–4.67; round-trip mean 0 / peak 0
(perfectly stable). V3 counts: base 36/72, var2 36/72, var3 36/72,
var4 36/72, var5 35/70, var6 26/52 (P1/RECV). V4 failed on the
interruption (hitLanded=false, damage=0 — no drive completed past
ph 0.48); no NaN, no page errors, in ring. **Run 5 attempt 2: the base
drive NEVER STARTED** (no clip in the window, attacker idle at the _1
snapshot — the grappleDeliver guard aborted, or the grab broke inside
the 220ms case-(a) window), then the browser died during the
`_aftermath` poll (exit 2). Attempt 2 did confirm the roster is exactly
2 fighters (the new all-fighters GLB diag) — so the BANNON in attempt
1's clip log is a STALE object, not a roster member — and that the
boneWY fix works (UPRIGHT via GLB bones). Attempt 3 was killed before
its first drive (loop stopped to add the never-started retry to the
gate). **Run 6** (fresh out dir `run6-glb-retry`, 3 attempts) carries
the full diagnostics + the generalized retry (interrupted AND
never-started drives) and is the run that closes V4 + the ph-0.75
frames. The browser deaths track VM contention (other lanes running
heavy jobs at the same time; load avg ~18 on 1.5 shared CPUs); the gate
now runs detached (nohup) under a 3-attempt shell retry loop,
screenshots have a 120s timeout + retry, and `--moves` splits the drives
into shorter runs (base+2+3, then 4+5+6). A VM restart kills even a
detached loop — the run must simply be re-launched. NOTE: run 5's loop
script passed `--moves=base` (with `=`), but the harness's `arg()` only
parses space-separated `--moves base` — so the `=` form silently
defaulted to ALL moves. Attempt 1 therefore drove all 6 (which is what
the lane wanted anyway); the script's intent and the outcome coincided
by luck, not by parsing. Run 6 uses the space form.

**The delivery abort (run 4 attempt 2 — UNRESOLVED, flaky):** the base
drive played the clip EXACTLY ONCE (P1 ph 0.02 + RECV ph 0.02), then the
attacker went to a taunt and idled, the victim walked away, 0 damage.
Ruled out by reading the engine: strain-break (the threshold check is
INSIDE the pre-delivery branch; during a delivery strain only decays),
`_dropLink` (touches no fighter state), `poseDeliver`'s own exits (only
`t>=dur`, 2.62s — and dt is clamped to 0.05s/frame, so a one-frame
delivery is impossible through it), the grappleDeliver wrappers (FX
only), the style hook (blocked by `_explicitMove`). Attempt 3's drive
progressed to ph 0.46 with no abort, so the abort is timing/contention
dependent, not a deterministic engine bug. The gate now traces the
attacker's state every 0.5s during each drive (stateTrace in
drive_windows.jsonl) — a jump to idle with the root at (0,1.2,0) would
be the corruption guard's teleport signature; anything else names the
interrupter by its timing.

**The GLB requirement (2026-11-19 ~20:30 EST — the finding that
re-sequences verification):** `studioApplyClipPose` stamps bone
rotations into `f.model.userData.clipBones` ONLY `if (f.model)` — and
`f.model` is set ONLY when a GLB model is bound. On a procedural body
(`f.model` null) the bones-only WRESTLING clips play in the clip log but
NEVER reach the rendered skeleton: the rendered bodies are posed only by
J joints (procedural) + ragdoll, which bones-only clips cannot move. The
harness runs 1–4 had NO GLBs bound — the sparse checkout did not include
`assets/models/`, so the GLB fetches 404'd and the fighters fell back to
procedural bodies. Consequences: (1) V2's bones probe cannot run without
`f.model` (run 4 attempt 2's V2 FAIL is exactly this); (2) base and
variant frames on procedural bodies are pixel-identical procedural
deliveries — the clip differences are invisible; (3) WORSE, binding
`.mocap` on a procedural body FREEZES the victim in the carry pose: the
mocap branch of `_slamVictimKin` applies the RECV clip (which moves
nothing without a model) and SKIPS the procedural slave rotation that
would have animated her through the slam arc — so she stays draped over
the shoulder, legs up, while the root descends. Attempt 3's frozen _1
frame shows exactly this (see below). The gate now WAITS for both
fighters' rigged GLBs to bind (up to 600s) before any drive, and FAILS
the run instead of driving procedurally. The checkout now includes the
three GLBs the gate needs: `assets/models/WILDEBEEST_rigged.glb`
(186,188 B, 22-joint Mixamo-style, rigged),
`assets/models/VIPER.glb` (904,208 B, 58-joint Mixamo, rigged), and
`assets/models/BANNON.glb` (474,584 B, the P1 fallback). Bone-name
resolution is verified by reading the engine: `boneByName` is keyed
lowercased-and-colon-stripped with suffix aliases
(`__buildBoneNorm`/`__boneOf`), so the clip's `mixamorigLeftArm` finds
VIPER's `mixamorig:LeftArm` AND WILDEBEEST's plain `LeftArm`. **Run 5
attempt 1 CONFIRMED the bind works in the harness** (both fighters
`model: true` with the correct modelUrls; the victim's `clipW=1` at
full weight during the drives).

**BASE VERIFIED at ph 0.16 + 0.46 on the GLBs (run 5 attempt 1,
2026-11-19 ~20:45 EST):** the frozen base frames show REAL RIGGED
BODIES in a RECOGNIZABLE CHOKESLAM. `_1` (ph 0.16): WILDEBEEST's LEFT
arm extended up gripping (the capture's grip arm), VIPER held up high,
UPRIGHT, head up, legs dangling down — the capture's dangle, matched.
`_2` (ph 0.46): WILDEBEEST driving her down, leaning forward into the
slam, her body lower and still upright — the capture's drive-down,
matched. The base is verified through the ruling's steps 2–3 at these
two phases. The ph 0.75 frame (the slam landing) is NOT yet verified —
see the interruption below.

**The delivery interruption — RESOLVED 2026-11-19 ~22:00 EST (it was
engine design + a wrong gate milestone, not a random interrupter):**
EVERY drive ended at ph ~0.46–0.51 with the attacker idle, deliverType
still 'slam', no grabber, no error, no third fighter in the roster —
deterministically, including retries. The no-freeze probe
(`tools/harness/probe_nofreeze_delivery.cjs`, report in
`~/workspace/bannon-variants-frames/probe-nofreeze/`) proved the freeze
is NOT the trigger (maxPh 0.51 with no freeze at all) and showed the
real sequence: the delivery reaches ph 0.50, `_releaseSlam` fires
(240 damage dealt, victim 'falling' — THE MOVE LANDS), and the clip
then stops. Root cause, found by reading `_releaseSlam`: it resets
`grapplePos='STANDARD'` (line ~9779), and STANDARD has no `.mocap` —
so the mocap branch is skipped on every later frame and the clip can
never reach ph 0.75. **The ph-0.75 milestone was wrong for mocap
deliveries** (it can never hit, for ANY mocap grapple, not just this
lane's). The gate's `_aftermath` shot is now HP-KEYED: the release's
damage (the victim's hp drop, 9000→8760 in the probe) fires the shot
within one poll iteration of the release — the victim mid-fall. (The
first version keyed it to the victim's STATE (falling/down), but the
victim's 'falling' is brief enough that the poll missed it and fired
on the attacker idling instead, by which time the victim had
recovered and was pinning — run 7 attempt 1's base `_aftermath` frame
shows both men standing, not the landing. The hp drop cannot be
missed: it persists until the next drive's reset.) The baseline is
the drive's KNOWN full hp (`fullHpV` — the fire resets the victim to
it), NOT a poll-start capture: the release (ph 0.50) is only ~2-4
frames after _2 (0.46), so the release can land during the _2 shot's
snapshot→freeze gap, before the `_aftermath` poll's first read — a
poll-start baseline would then be the ALREADY-DAMAGED hp and the poll
would never hit (run 7 attempt 2's base drive timed out exactly that
way). The state key stays as a fallback (victim falling/down, or the
attacker leaving the delivery) in case the release ever deals 0
damage. V4 reads damage AT
the release, not at the drive end: by the drive end the victim has
pinned the attacker, the pinfall ended the match, and the match-over
reset restored both fighters to full hp (run 7 attempt 1: every
drive-end hp read 9000 although the release deals 240 — V4 failed on
maxDmg=0 for exactly that reason). The gate now captures the victim's
hp at the `_aftermath` hit (baseline minus hit-iteration hp = the
release's damage) and V4 takes the max across drives.
The one piece still unexplained is why the attacker idles right after
the release instead of playing the procedural follow-through to
t>=dur — every `state='idle'` path was reviewed (strain-break, the
UNIVERSAL BREAK in poseGrabbed's wrapper, the corruption guard,
reversal, rope break, `_dropLink`, the pin, the zone throw-over) and
none fits the evidence (idle + deliverType kept + grappleStage kept at
4 + no teleport + no error). It does not block the lane: the move
lands (damage + knockdown), the clip's full mocap span (ph 0–0.5) is
captured in the _1/_2 frames, and the landing is captured in the
hp-keyed _aftermath. Flagged for the engine lane as a follow-up
(the follow-through after a mocap release).

**Base frame finding (2026-11-19, ruling step 3 — the lag diagnosis was
WRONG, corrected 20:35 EST):** run 3 attempt 1's `_1` frame and run 4
attempt 1's `_1` frame both showed the victim inverted. The first
diagnosis was screenshot latency (the game advancing while the
compositor catches up). That diagnosis is WRONG: run 4 attempt 3's
FROZEN `_1` frame (game-time stopped via `TUNE.timeScale=0` before the
screenshot, pose snapshot at the milestone hit) STILL shows VIPER
inverted — legs up, draped over WILDEBEEST's shoulder. The real cause is
the frozen carry above: on a procedural body the clip cannot move the
rendered skeleton, so the visible body is stuck in the carry pose. The
pose snapshot's J-based UPRIGHT verdict was ALSO wrong (J headY 0.73 >
pelvisY 0.27 while the frame shows legs up) — the J joints freeze at the
carry pose and do not describe the visible body. The gate's snapshot now
reads the GLB bones' WORLD positions (head bone vs hips bone) for the
upright/inverted verdict, and falls back to J only when no GLB is bound
(flagged `(J)` = unreliable). The base is still NOT verified until a
GLB-bound phase-accurate frame shows the victim upright per the capture
— run 5 carries the fix.

**Convention table gap (DONE 2026-11-19 ~20:45 EST):** the 10 variant
clips are now listed in `assets/moves/clip_conventions.json` (all OFFSET,
confidence 1 — see Offline checks above). Unlisted would have defaulted
to OFFSET anyway (the correct treatment), but the table now carries the
rows for correctness of the record.

### Frames (Mars's standing rule: visual proof, not just data diffs)

Sheets composed by `tools/harness/make_variant_sheets.py` into
`~/workspace/bannon-variants-frames/run5-glb-base/` (sheets/ +
frames/ + manifest.json). The composer crops each frame to the ring
interior (the raw frames are 412x915 with the sign up top and the apron
below) and pairs base vs variant at the SAME clip phase. It only pairs
shots that HIT their phase milestone (read from drive_windows.jsonl) —
a frame taken after a timeout is NOT the moment its name claims, so
those pairs are reported missing, not composed.

**Look-check results (run 5 attempt 1, my eyes on every frame below):**

| Sheet | What it shows (judged by eye) |
|---|---|
| chokeslam1_vs_chokeslam2_2 | SNAP at ph 0.45: VIPER visibly FURTHER ALONG the slam than the base — body more folded, legs kicked up, WILDEBEEST's arm driven further down. The snap retime reads on screen. PASS. |
| chokeslam1_vs_chokeslam3_2 | DELAYED at ph 0.45: VIPER still HELD UP HIGH, body vertical, legs dangling — the base is mid-drive-down at the same phase. The hang time reads on screen. PASS. |
| chokeslam1_vs_chokeslam4_2 | MIRROR at ph 0.45: the whole pose FLIPPED — WILDEBEEST leans the other way, grip arm on the opposite side, VIPER angled the opposite direction. The mirror reads on screen (shot from further away — the fighters were near the corner). PASS. |
| chokeslam1_vs_chokeslam5_2 | SITOUT at ph 0.45: WILDEBEEST visibly LOWER — crouched/dropping to the seat, wider stance, head below the base's height at the same phase, VIPER folded over him. The sit-out reads on screen. PASS. |
| chokeslam1_vs_chokeslam6_1 | HARD at ph 0.15: WILDEBEEST's arms ALREADY driving down/forward (both arms bent, driving) where the base still holds her up with the grip arm extended; VIPER's body more compressed. The hard/fast retime reads even this early. PASS. |

All 5 variants have at least one PASSING look-check sheet at ph 0.15
or 0.45 (attempt 1). The _1 (ph 0.15) sheets for var2/3/4/5 are composed
and show the early dangle on both sides (the timing variants differ
least this early, as expected — the divergence is in WHEN the poses
arrive). Var6's _2 sheet is missing — its drive was interrupted BEFORE
ph 0.45 (the only drive cut that early; P1 26/52). ALL _aftermath
sheets from run 5 are MISSING — the gate keyed `_aftermath` to ph 0.75,
which a mocap delivery can never reach (the clip stops at the ph-0.50
release; see "The delivery interruption"). Run 7 attempt 1 keyed
`_aftermath` to the landing STATE (victim falling/down) — it fired
late (both men standing, not the landing) — and attempt 2+ key it to
the victim's HP DROP at the release (the landing itself). Run 7 will
produce the 5 landing sheets + var6's _2.

**BANNON-ONLY rule (Mars, 2026-11-19 ~19:35, standing):** ALL visual
proof is BANNON ITSELF — his game, using the pulled-in stuff correctly,
looking good. NO emulator/console screenshots as a substitute. Every
frame in this lane is a harness frame of the move playing in Bannon on a
real rigged body (WILDEBEEST). Real game footage is only the COMPARISON
REFERENCE next to the Bannon frame — and for the Chokeslam family the
reference is the FBX capture's own motion (studied frame by frame above),
so the side-by-side is base-vs-variant, both Bannon frames on the same
rig at the same phases. Footage without a Bannon frame next to it is not
proof of anything, and this lane presents none.

## What remains open / next families queued

- **German Suplex Pin family** (spec status: queued): derive from
  `AKI_GERMAN_SUPLEX_PIN_P1` (No Mercy decode). The two distinct real AKI
  clips already exist as separate library moves (German Suplex Pin +
  Multiple German Suplex), so the family starts from the pin clip.
  Activate by flipping the spec status + adding variants, then re-running
  the derivation + builder + injector (the brick's VARIANTS table needs
  the new rows).
- **KNEELING + SLOW** kinds for the Chokeslam family (harvest.py has the
  recipes; not derived in v1).
- **Editor display_name switch**: when the first real collision lands,
  pickers/editors must prefer `display_name` over `name` (see above).
  The brick's `BANNON_VARIANT_MOVES.displayName()` now COMPUTES the
  name live from the library (same rule as the builder); the gate's V1
  probe asserts it returns the plain name while no collision exists.
  (Re-injected 2026-11-19 ~21:35 EST, after run 6's browser had the
  engine loaded; node --check sweep re-run pending.)
- **pinsFired: 0 is EXPECTED for grapple drives:** the VARIANT PIN
  wraps `__resolveMoveClip`, which the grapple flow never calls
  (grapples play their clip from `GRAPPLE_POSITIONS[].mocap` directly).
  The pin is defense-in-depth for any path that resolves a variant move
  by name (strikes/poseAttack); the grapple binding is the mocap, and
  V3 (clip log) is the proof it works.
- **Full combat-mapper regen** in a checkout with `assets/mocap/`
  present (see above).
- **CHOKESLAM `.mocap` side effects**: binding the base position's
  delivery clip means every move that resolves to pos CHOKESLAM now plays
  the WRESTLING_CHOKESLAM clip in delivery instead of the procedural
  fallback — Gooseneck Hoist, Deadlift Chokeslam, and the GHOST_OF_LAHORE
  / KOBRA signatures included. The maps already bound those moves to the
  same clip, so this is the maps' intent made real, but it is a behavior
  change for those moves worth a look in the side-by-side review lane.
- **Procedural-body limitation (NEW, 2026-11-19 ~20:35):** binding
  `.mocap` on a grapple position assumes GLB-bound fighters. On a
  procedural body (`f.model` null) the bones-only clip moves nothing AND
  the mocap branch skips the procedural slave rotation, freezing the
  victim in the carry pose (see "The GLB requirement" above). The AKI
  brick has the same shape, so this is a pre-existing engine limitation,
  not something this lane introduced uniquely — but this lane's base
  CHOKESLAM `.mocap` binding extends it to every CHOKESLAM-position move.
  Proposed engine fix (OUT OF SCOPE for this lane — data + maps + tools
  only): `_slamVictimKin` and `poseDeliver`'s mocap branch should take
  the procedural path when the fighter has no model bound
  (`if (f.model && .mocap…)`), so procedural fighters fall back to the
  animated slave rotation instead of freezing. Flagged here for the
  engine lane; the ruling's proof standard is real rigged bodies, so the
  GLB path is what this lane verifies.
- **Setup-phase poses**: the variant positions fall to the generic
  collar-tie setup (the st===1 branches check `gp==='CHOKESLAM'` etc.
  by exact key). Same as the AKI precedent — the variant identity is the
  DELIVER clip + borrowed liftPoses. Noted, not fixed.

## Files changed

vs base `6eec7cde` (`muse/web-upgrade`). 16 tracked files modified
(+1,142/−36), 20 new files. Zero deleted files (verified by
`git diff --no-renames --diff-filter=D` before push; the 36 deleted
lines are counters/commas/reordered keys inside the edited JSON/JS,
verified by JSON comparison).

**Engine (brick only — no engine code refactored):**

| File | Change |
|---|---|
| `BANNON_v150.html` | +239: `BANNON_VARIANT_MOVES` brick (positions CHOKESLAM_2..6, base CHOKESLAM mocap if unbound, AI pool push, VARIANT PIN, live `displayName()`), CAPTURES+PAIRS entries |
| `BANNON_v150.src.html` | +239: same brick, mirrored identically |

**Move data:**

| File | Change |
|---|---|
| `assets/moves/bannon_move_library.json` | +117: 5 variant entries (185 moves, 0 display-name collisions) |
| `assets/moves/clip_conventions.json` | +144: 10 variant-clip convention rows (decided 655→665) |
| `assets/moves/clips/index.json` | +170: 10 variant clips indexed (202→212) |
| `assets/moves/clips_available.json` | 1,414→1,424 clips |
| `assets/moves/combat_clip_map.json` | +37: 118→123 mapped |
| `assets/moves/fbx_move_map.json` | +79: 206→211 |
| `assets/moves/move_clip_map.json` | +72: 255→260 |
| `assets/moves/moveset_sources.json` | +56: wildebeest/bannon movesets (5 moves each) |
| `assets/moves/roster_movesets.json` | assignments 79,175→79,195 |

**Frontend / mappers:**

| File | Change |
|---|---|
| `src/data/model_sources.ts` | +1: gameLabel for the variant source |
| `src/data/moveset_sources_index.ts` | +1: moveset index regen |
| `tools/frontend/bricks/BANNON_FRONTEND.js` | +3: `bannon: 'Bannon'` sourceLabel |
| `tools/mocap/auto_map_moves.cjs` | +8: variant-override guard |
| `tools/mocap/map_combat_moves.cjs` | +8: variant-override guard |

**New files (20):** 10 variant clips (`assets/moves/clips/
WRESTLING_CHOKESLAM_2..6.json` + `__RECV` pairs, ~33.6 KB each);
`tools/moves/variant_families.json` (spec), `tools/moves/
derive_clip_variants.py` (derivation), `tools/moves/
build_move_variants.py` (wiring builder), `tools/variants/bricks/
BANNON_VARIANT_MOVES.js` (brick source), `tools/variants/
inject_variant_wiring.py` (injector), `tools/mocap/
variant_overrides.json` (regen-safety), `tools/harness/
variant_chokeslam_gate.cjs` (V1–V5 gate), `tools/harness/
make_variant_sheets.py` (side-by-side composer), `tools/harness/
probe_nofreeze_delivery.cjs` (no-freeze delivery probe), and this
handoff doc (`docs/handoff/web-upgrade-variants.md`).
