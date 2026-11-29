# GAPS.md — what the pair system does NOT cover yet (lane C, 2026-11-28)

Everything here is a measured gap with the exact missing piece and the paths
checked. Nothing is invented to fill any of them. Contact IK is OUT OF SCOPE
(P1, later lane) — grip gaps only IK would solve are logged with measurements
below, never faked.

## 1. VPW2 pair-source gap — the real missing pieces

Bank: `arcade/moveset/data/converted/vpw2/` — 988 files: 360 paired stems
(P1+P2), 268 P1-only, 0 P2-only.

- **No separate FID→file index file exists on main** — BUT the FID→file map
  EXISTS inside each file's `_aki` block (`file_id` 0x27E8/0x27E9 for the
  German). The GitHub code search returning 0 hits for `27E8`/`27E9` is a
  search-index gap, not an absence. The re-unite in this lane used the
  `_aki` FIDs directly. What is genuinely missing: any index that maps a
  MOVE (by name or number) to its FID pair without opening each file.
- **No J_Opponent equivalent.** VPW2 clips are 26-joint pose clips with a
  per-key `[x, z]` root — there is no pair anchor joint. The anchor for a
  VPW2 pair is the root delta itself (measured in
  `vpw2_german_suplex_pair.json`: `relative_root_trajectory`). A VPW2
  opponent-track table would have to be built from those trajectories; none
  exists yet.
- **OM frame vs 2K26 glTF frame mapping UNVERIFIED.** The VPW2 root is
  "OM-x/z integrated, scale 0.00525 m/unit" (`_aki.root`). Whether OM +X/+Z
  map to glTF +X/+Z was never established, and the staging yaw sign
  convention is unverified (German relative yaw +12.81 deg under the
  atan2(z,x) shoulder-line convention; the 2K26 `yaw_deg` sign is a
  different convention until proven). Do NOT feed the VPW2 yaw to the engine
  as a 2K26 staging yaw until a known-orientation VPW2 clip pins the frame.
- **268 P1-only stems have no P2 to re-unite.** No pairing source exists for
  them on main; whether their P2 halves were never decoded or live under
  different names is unanswered.
- **GitHub API inconsistency (worked around):** `GET
  /contents/arcade/moveset/data/converted/vpw2/vpw2_german_suplex__P1.json`
  returns 404 while the directory listing returns the same file — three
  separate 404s on 2026-11-28, listing working every time. Workaround that
  works: list the directory, take the entry's blob `sha`, fetch via
  `GET /git/blobs/<sha>`. The two German blobs: P1 `a1f3ea5f…` (21,434 B),
  P2 `54ab2928…` (21,643 B). Flagged here because any later lane fetching
  VPW2 files by path will hit the same 404 and may wrongly conclude the
  files don't exist.

## 2. KoC2 pair-source gap — the real missing pieces

Banks: `arcade/moveset/data/converted/koc2/` (5,090),
`koc2-phases/` (2,927), `koc2-chained/` (5,090).

- **No move-number→name index exists on main.** All entries are `koc2_*`;
  code search for 3491 = 0 hits. **Move 3491 (= 6 motions chained) is
  unlocatable by number.** A chain is only partially reconstructable per
  move from its `koc2-phases/<move>/` dir + `_prep` block, and only if the
  move NAME is known. The exact missing piece: an index mapping KoC2 move
  numbers (3491 et al.) to move names / phase dirs.
- **Chained P1/P2 durations DIFFER** (10_10_chop: P1 4.3167 s / 259 keys vs
  P2 4.5334 s / 272 keys — 0.2167 s overhang). A KoC2 pair file cannot just
  zip the two halves; the overhang needs a measured decision (trim? hold
  last pose?).
- **Chain prep re-bases heights:** chained pelvis t0 (0.9569) differs from
  the raw phase file (1.085). Any KoC2 staging must be measured from the
  CHAINED files, not the raw phases.
- **Lane-1 `sample-koc2-phase.json` is a 404 error payload, not a real
  sample.** Do not cite it as KoC2 data.

## 3. Extension remainder — 567 of 599 candidate motions not extended

Target defined 2026-11-27: 599 new grapple-category motions with built
pairs, ALL with ATK+VIC decoded on main (462 grapple_front / 64 corner /
49 ground / 24 carry; 344 staging-method `opponent` native + 255
`anim-origin` synth). Total pair bytes 1,126 MB — full extension was out of
reach for this lane. Batch attempted 32 `opponent`-method matrix-family
motions (pool of 120 in `evidence-batch-pool.json`; list in
`evidence-batch-32.json`): **28 succeeded, 4 failed.** The 567 not
attempted are NOT lost work: the harness (`extend/extract_one.cjs` +
`extend/run_batch.py`, validated bit-exact on 4022) is reusable — a later
lane resumes with `python3 run_batch.py batch <start_index>` from `extend/`
(per-motion `out/*.json` already exist; the driver rewrites the merged
outputs as it goes).

### The 4 failed motions (exact reasons — all "no usable apex")

| motion | name | pass-1 measurement | why it fails |
|---|---|---|---|
| 42596 | 2K26 Spear 4 | 154 frames, apex=0, impact 31, land 31, anchor 4, j-opponent/hips, meanSc 1.0326 | A spear has no lift phase — the victim never goes up, so there is no apex to split LIFT/DLV. Needs a different segment model (tackle/drive, not lift/deliver), not a retry. |
| 42635 | 2K26 Spear 18 | 331 frames, apex=0, impact 36, land 39, anchor 15, j-opponent/hips, meanSc 1.0414 | Same — spear, no lift. |
| 50081 | 2K26 Powerbomb 10 | 111 frames, apex=0, impact None, land None, anchor 0, j-opponent/**procedural**, meanSc 0.9877 | Only 111 frames, no apex, no impact, already docked from frame 0, procedural height. The clip looks like a fragment (DELIVER-only?) or a ground variant — needs the full ATK clip / phase-clip check before any retry. |
| 50130 | Spinning Powerbomb 2 | 128 frames, apex=0, impact 1, land 2, anchor 0, j-opponent/hips, meanSc 1.076 | Impact at frame 1: the victim is ALREADY at the mat at clip start. The clip starts at/after the slam — a DELIVER-only fragment with no lift to split. Needs the full ATK clip. |

### Other unbound grapples

- **Ground Attack Reversals, motions 24, 25, 26, 27** — baked (in
  `k26-baked-manifest.json`: 150 clips, 25 motions) but with NO tracks and
  NOT in the pair-build candidates (no built pair). Per the K26_COMBAT
  comment, `__tryReversal` refuses downed defenders, so they need a
  ground-attack hook. They are unbound through the pair system until that
  hook exists.
- **Motion 1279, Double Samoan Drop** — excluded from the batch as
  multi-victim. The pair system is a two-body system; a three-body move
  needs its own design.
- **255 `anim-origin` synth motions** — not extended in this batch (all 28
  successes are `opponent`-method native). Their tracks would be
  SYNTHESIZED from VIC J_Root anchored at the dock (the shipped pipeline
  already does this for 11753/11752/50199) — the harness supports it, but
  synth tracks need their own validation pass before they ship.
- **300 unjoined pair-build entries** — `moveset-preview-pair-build-report.json`:
  1,942 entries (1,598 built + 155 ambiguous-multi + 112 rejected + 77
  failed); built entries joined to move-map 1,298/1,598; 300 unjoined (name
  mismatch). Those 300 built pairs have no move-map name to bind to — the
  join needs a name-reconciliation pass, not more extraction.

## 4. Data-quality flags on the NEW tracks (verify in preview, lane D)

- **50157 Butterfly DDT 3** — weakest new track. Apex 10 of 238 frames
  (LIFT is 6 keys), anchor 132 (AFTER apex 10 and after land 24),
  heightSource `procedural` on BOTH keys (the only procedural new entry —
  its VIC clip carries no usable hips height). A DDT has no real lift
  phase; the track is anchor-driven and the DLV segment carries the slam.
  Verify in preview before trusting the dock.
- **50017 Gutwrench Powerbomb 3** — apex 16 (LIFT 9 keys), anchor 94 (after
  apex), land (18) BEFORE impact (22) — release = impact frame per the
  rule, but the clip is only 146 frames and looks like a fragment. Verify.
- **50043 Northern Lights Suplex 4** — impact None → release = land frame
  (84). **50145 High Angle Spinebuster** — impact None → release = land
  frame (85). **11795 Stunner 3 / 50050 Pumphandle Facebuster** — land None
  → release = impact frame. All handled by the later-of-impact/land rule;
  listed so lane D knows which releases rest on a single measurement.
- **15418 Cradle Lift Samoan Drop 2 (0.5141) and 50003 Butterfly
  Backbreaker 1 (0.4785)** release past halfway — the 0.5 default would
  have released them early. Any code that still hardcodes `ph>=0.5` for an
  unbound DELIVER clip will cut these two short.

## 5. Contact-IK-only grip gaps (measured, not faked)

- **VPW2 German:** `grapple_fit` hand_to_belly_mean 0.1866 m,
  hand_to_waist_center_mean 0.1541 m (converter-measured); this lane's
  t=0 world-space check: P1 haL→P2 pelvis 0.2265 m, P1 haR→P2 pelvis
  0.2141 m. The grip floats ~0.19–0.23 m off the body. That is the ~18 cm
  grip gap from the diagnosis. Only contact IK (P1) closes it — do NOT
  close it by moving the receiver; the roots are measured.
- **2K26:** the engine's grip glue (`_gripOpp`: hands grip the REAL body
  over the clip) is procedural, and no per-move grip error was measured for
  the 28 new tracks. If a new track's grip floats in preview, that is a
  contact-IK gap to log with measurements — not a track error to fix by
  editing the track. Corroboration from the render lane (MEMORY.md,
  2026-11-27/28): the real 2K26 suplex renders still do not hold the grip —
  grip 080 measures L 1.323/R 1.567 m at t=0, L 0.660/R 0.855 at t=1, L
  0.673/R 0.936 at t=1.78 — still ~0.7–0.9 m off the 0.15 m bar at
  mid-move. The pair system delivers the choreography, anchor and lock; it
  does not and cannot close a 0.7 m grip error. That is the contact-IK
  lane's job (P1).
- **The brick's boundary:** the attacker's root motion stays procedural
  (the ATK clip `_root` is NOT bound to the attacker by this lane). The
  pair couples the receiver to whatever moves the attacker; when a later
  lane binds the ATK clip `_root`, the receiver follows with no change to
  `BANNON_PAIR`. If a preview shows the ATTACKER sliding instead of the
  pair travelling, that is the missing `_root` bind — not a pair bug.

## 6. Coexistence + follow-ups the coordinator should know

- **BPHYS.linkGrab:** `startGrab` already calls `window.BPHYS.linkGrab(this,
  opp)` when `PHYS_GRAPPLE` is on — the physics joint link. `BANNON_PAIR`
  never calls BPHYS; the lock is the data/kinematic side, linkGrab is the
  physics side, and they coexist. UNVERIFIED: whether BPHYS has a symmetric
  unlink at release and whether a stale joint can outlive a pair unlock —
  check before trusting the physics side of a release.
- **TeraBox fg-01.bin pull is dead** (sign-in window expired 2026-11-27
  19:15 CST, no file landed; restart is the owner's call, unanswered). It
  blocks the ~1,121 taunts and the 15,247 branch-only decoded clips — not
  this lane's scope, but it caps how far the pair extension can go (the
  255 `anim-origin` motions' synth tracks depend on decoded clips that DO
  exist on main; the taunts do not).
- **Harness resume:** `extend/run_batch.py` + `extend/batch-log.json` +
  `extend/out/*.json`. The 4 failures above are recorded with reasons; a
  resume run must SKIP 42596/42635 (no lift — needs a tackle model) and
  re-check 50081/50130 against the full ATK clips before retrying.
