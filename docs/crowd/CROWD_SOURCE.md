# Crowd source — why the 2K crowd is procedural fans on the real 2K19 bowl

Mars's criterion (2026-11-20): the default crowd must be a WWE 2K crowd — 2K26
preferred, but if another 2K game's crowd is lighter (less data, easier to
render, less GPU/CPU), use that — "whatever gets us a good crowd". This doc
records the choice and the numbers behind it.

## The choice

**Procedural seated humanoid fans (instanced primitives) seated on the real
2K19 bowl profiles** — the BANNON_CROWD_2K brick (v1.1.0, 54,475 B). The seat
layout is measured from the real 2K19 stadium bowl GLBs (Raw
`arstadium00029`, SmackDown `arstadium00022`, WrestleMania `arstadium00011` —
PR #141): tier radii, slopes and the stage-side gap are read off the bowl
geometry, not invented. The crowd system is modeled on AudienceLab 2K26's
architecture (crowd defs + shirt variety + bake). The fans are built to 2K
proportions (seated humanoids with articulated arms, signs and phone lights
up close), not boxes.

## What was evaluated

Evidence labels per the repo's EVIDENCE-LABEL LAW (FETCH-VERIFIED = bytes
fetched in this run, size + sha256 recorded; SEARCH-VERIFIED = page text
seen, no artifact bytes; UNVERIFIED = fetch failed, exact error recorded).

| Source | Evidence | Data | Render cost | Verdict |
|---|---|---|---|---|
| **2K26 crowd geometry** | UNVERIFIED (disk-blocked: the remaining 2K26 CAKs need 8–25 GB each to extract; Oracle VM disk cannot hold them) | Not obtainable now. Even if extracted, real rigged crowd models × thousands would be the heaviest option (data + GPU + CPU). | Heaviest | **Follow-up**, not now — disk-blocked, and the heaviest option anyway. |
| **2K19 crowd people** | FETCH-VERIFIED (the 2K19 arena PACs were pulled in the A1 lane, PR #141 — they contain only `crowdseats` textures, 3 DDS; `arenaInfo Crowd` is just an integer ID 0–14) | Don't exist in the arena PACs. Crowd people are a separate 2K system, not in the arena pack. | N/A | Not available. |
| **2K20–2K25 crowd people** | UNVERIFIED (not extracted; same disk + extraction problem as 2K26) | Same problem as 2K26: not extracted, would need game extraction + disk, and crowd people are not in arena PACs. | Heavy | Not available now. |
| **Procedural fans on real 2K19 bowl profiles (chosen)** | FETCH-VERIFIED (bowl GLBs `arstadium00029` 7,894,348 B / `arstadium00011` 1,508,824 B loaded by the harness in this run — `bowl: true` in `metrics.json`; seat layout measured from the GLB geometry by `bowl_profile.cjs`) | 54 KB brick, zero asset downloads (canvas-generated shirt/sign atlases). The bowl GLBs are already in the repo (PR #141) and shared with the arena lane. | Tens of instanced draw calls (see measured numbers below). | **Chosen** — the lightest option that looks like a 2K crowd. |

## Measured numbers (standalone harness, real 2K19 bowl GLBs, Three r128)

Measured 2026-11-20 by `harness/capture_standalone.cjs` (v1.1.0 brick).
Renderer info is the whole scene (bowl + ring + crowd); the crowd's own
draw calls are `crowd.drawCalls` (instanced meshes).

| Shot | Fans | Near (articulated) | Crowd draw calls | Scene draw calls | Scene triangles |
|---|---|---|---|---|---|
| after-low-wide (RAW, low) | 1,500 | 295 | 32 | 180 | 473,728 |
| after-medium-wide (RAW, medium — the default) | 3,000 | 581 | 32 | 180 | 813,096 |
| after-medium-entrance (RAW, medium) | 3,000 | 581 | 32 | 207 | 832,158 |
| after-wide (RAW, high) | 9,000 | 1,219 | 32 | 180 | 2,122,392 |
| after-mania-high (WM, high) | 9,000 | 1,253 | 32 | 146 | 2,014,380 |
| before-wide (old box crowd, KayKit mode) | 227 (old) | — | — | 21 | 11,848 |

The crowd is ALWAYS 32 draw calls regardless of quality (8 part kinds × 4
sectors) — instancing means the fan count changes the triangle count, not
the draw calls. The default (medium) is 3,000 fans / 680K crowd triangles /
32 draw calls — 13× the old crowd's 227 fans for a modest triangle budget.
The scene totals include the bowl GLB + ring + lights; the crowd's own
triangles are 340K (low) / 680K (medium) / 1,989K (high RAW) / 1,992K (high
WM). Scene draw calls vary by camera (frustum culling on the bowl meshes),
which is why the entrance camera shows more calls than the wide camera at
the same quality.

Quality caps: low 1,500 fans / medium 3,000 / high 9,000. The default is
medium. Near fans (world r ≤ 16 m) get articulated arms, shins, signs and
phone lights; far fans are torso + head + hair + thighs (legs/arms hidden by
the row in front at that distance). Sector-split (4 × 90°) with per-frame
frustum culling; bob writes one matrix element per fan per frame; arms
recompose only on change, alternating frames.

## The entrance stays clear (verified, not assumed)

Bannon's stage + entrance ramp are at **-Z** (`buildArenaStage`: stageZ =
-(HZ + 8.5)). v1.0 and the old crowd both guarded +Z, so fans stood ON the
ramp — including two KayKit front-row figures (a Skeleton_Rogue at x≈-0.94,
z=-6 and a Skeleton_Minion at x≈0.55, z≈-6.2) that blocked the entrance way.
v1.1.0 fixes all three:

1. The bowl's stage gap faces -Z (default rotY -90°; v1.0's +90° faced the
   gap at +Z).
2. The floor seats keep the -Z corridor clear (the corridor follows the stage
   direction, so it also matches the ARENA lane's 2K bowl, whose entrance
   side is -X at rotation 0).
3. The old crowd's corridor rule is flipped to -Z (1-line engine fix, both
   HTML files), and the KayKit slots on the ramp are moved out to the sides
   (brick-side, version-agnostic — survives PR #171 either way).

Deterministic check (harness + in-Bannon capture): fans/instances/slots in
the entrance corridor must be **0** — measured BOTH against the stage
direction AND against the true -Z ramp direction as an independent ground
truth (the v1.1.0 scale bug taught us a stageDir-based check alone can lie:
it tilted 13–22° off -Z and passed RAW while the true corridor had fans in
it — see `WORKLOG.md`). Measured (see `evidence/metrics.json`): **0 in every
after shot**, both checks, all qualities and both defs. The WM shot reports
`rampHigh=72` — those are upper-deck fans (7–14 m up, 25–45 m out) in the
2D corridor zone; the height gate (y < 3 m) correctly excludes them because
the ramp is at ground level and they cannot block it.

Note on the old crowd's check: it counts fan BODIES, not parts. Arms reach
at most 0.25 m into the corridor zone from a fan standing outside it (the
closest any part gets is |x|≈1.95, 0.65 m clear of the ramp edge at |x|=1.3)
— a part-counting check flags those arms. Simulation over 200 layouts:
0 bodies in the corridor every time.

## Default / opt-in

- Default: the 2K crowd, in every arena. `window.BANNON_CROWD_MODE` defaults
  to `'2k'`; persisted in `localStorage bannon_crowd_mode`.
- Opt-in: the KayKit fantasy crowd (`'kaykit'`), via the crowd picker (play
  menu tile + pause menu button, same pattern as the UI themes picker) or
  `BANNON_CROWD_2K.setCrowdMode('kaykit')`.
- PR #171 hook: KayKit delegates to `window.BANNON_2K_CROWD.init(arenaGroup)`
  when the mode is `'2k'` — the brick registers that alias. Without PR #171
  the brick's own wraps do the same job.
- Kill switch: `BANNON_CROWD_2K.setEnabled(false)` restores the old crowd.

## Open item (arena lane / coordinator)

The ARENA lane never implemented the bowl-transform contract
(`getBowlTransform` / `bowlObject`), and it attaches the 2K bowl at rotation
0 — so the bowl's stage opening faces -X while Bannon's entrance logic is
at -Z. The crowd brick works around both: it finds the arena group by name
(`BANNON_2K_<PRESET>`) and adopts its world matrix, and the floor corridor
follows the bowl's entrance side. The ARENA lane should consider rotating
its bowl -90° so the 2K entrance faces -Z like Bannon's own stage — that's
the arena lane's call, not this lane's.
