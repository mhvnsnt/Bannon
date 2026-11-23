# Pre-Fight Select — Profile (baseline = PR #171 state)

**Run:** `evidence/profile-baseline/` (attempt 3, tmux `selectprof`), phone
412×915, Slow 4G, CPU 2×, SwiftShader. Build: `muse/playability-phone`
HTMLs + rewritten KayKit. Menu 265s, select open 345s (harness wall clock —
SwiftShader runs ~0.04 fps, so absolute times do NOT transfer to a real phone;
ratios and structure do).

## What the select renders

Full ring + both fighters (live 3D, frozen stance poses) + full arena +
crowd + tron + broadcast lights. Physics, ropes, cloth are already paused
during select (all gated on `_live` = fight or move-preview). The sim is off;
the cost is per-frame JS + a full render of a nearly-static scene.

Scene at select (PERF census, attempt 2): 1,211 objects, 821 meshes,
16 lights (7 lit), 1 shadow light, 244 shadow casters, pixel ratio 1.0.
Instanced crowd: 207 members / 19–20 banks. KayKit: progressive, 0 → 8
mixers placed by select time (of 32 slots).

## Where the time goes — micro-benchmarks (median ms/call, CPU 2×)

The harness page runs at ~0.04 fps, so a 60 s window yields ~0 real frames —
frame-rate measurement is impossible here. Instead each select-phase
subsystem was called directly 100×, 3 rounds, median taken:

| subsystem | median ms/call | per-frame cost (2 fighters) |
|---|---|---|
| `Fighter.update(0)` P1 (BANNON) | **30.5** | 30.5 ms |
| `Fighter.update(0)` P2 (VIPER) | **13.1** | 13.1 ms |
| `updateArenaAnim` (incl. KayKit + tron + FX) | **11.2** | 11.2 ms |
| └ `BANNON_KAYKIT.update` (inside arena) | 6.8 | — |
| └ `BANNON_TRON.draw` (inside arena) | 0.87 | — |
| └ `BANNON_FX.step` (inside arena) | 0.0 | — |
| `updateCamera` | 0.17 | 0.17 ms |
| **Total JS per frame** | | **~55 ms** |

The 60 fps frame budget is 16.7 ms. **The select's JS alone is ~3.3× over
budget — before any rendering.** And it is almost entirely waste:

- The fighters are **frozen stance poses** (`f.update(0)`). The full
  procedural solve + `applyShape` + `applyMesh` produce an identical result
  every frame. ~44 ms/frame for nothing.
- The arena anim re-writes the crowd-bob `instanceMatrix` and re-uploads
  every visible bank's buffer **every frame** for a slow sine bob.
- The render runs at full rate on a scene that barely changes; PERF's own
  profile says 95.6% of wall time is GPU-driver time (fill rate / lights /
  shadows), not JS.

## The tier-climb mechanism (confirmed)

Phones open at POTATO. By ~420 s into attempt 2 the tier had climbed to
**MEDIUM** — PERF's rAF sampler reads the gaps between long script tasks as
high-FPS bursts and climbs, even while the device is effectively frozen.
A tier climbed on the frozen sim's FPS makes the fight start heavier than
the phone can sustain, then stalls and hard-drops (each drop reallocates
the post chain). The select genuinely can make the game slow this way.

## Preview rebuild (character tap)

Tap → `spawnPreview` rebuilds correctly: plates showed KAGE/VIPER and
fighters[0] became KAGE within ~190 s of the tap in the harness. The fresh
GLB parse is the bottleneck (minutes under SwiftShader, ~1–2 s on a real
phone per the playability caveat) — that is parse time, not select cost,
and it is out of this brick's scope.

## What the brick targets (BANNON_SELECT_OPT v1.0.0)

1. **Frozen-pose fighter skip** — run `Fighter.update(0)` once per pose,
   skip repeats while the pose key is unchanged. Expected: ~44 ms → ~0 ms.
2. **Arena-anim decimation** — every 2nd frame during select. Expected:
   11.2 → ~5.6 ms/frame average.
3. **Render decimation** — every 2nd frame during select (30 fps
   effective). Halves GPU cost; visually identical on a near-static scene.
4. **PERF tier pin** — `BANNON_PERF_AUTO=false` while select is open. No
   climbs, no post-chain churn during select; auto re-arms at fight start.

Projected select-phase JS: ~55 ms/frame → ~6 ms/frame (~89% reduction).

## Verification (v1.0.1)

**v1.0.0 caught a real bug.** The first version used a shared FRAME counter
for decimation; the self-healing re-wraps nest wrappers, and nested arena
wrappers each incremented the counter, so the inner wrapper always saw the
opposite parity — the arena froze entirely (arena benchmark 0.002 ms/call,
16/16 renders skipped, video frames identical 200 s apart). Fixed in
v1.0.1 with TIME-bucket decimation (nesting-safe: wrappers in the same call
read the same bucket and agree).

**v1.0.1 select-phase counters** (`evidence/verify-fixed-v101b/`, same phone
profile, probes during select):

| lever | calls during select | skipped | rate |
|---|---|---|---|
| renders | 92 | 32 | 35% (preview live, not frozen) |
| arena updates | 32 | 12 | 37.5% (arena live, not frozen) |
| fighter updates (dt=0) | 44 | 44 | 100% (frozen-pose skip) |

- Fighter benchmark (v1.0.0 run, fighter wrap unchanged in v1.0.1):
  30.5 / 13.1 ms/call → **0.001 ms/call** (both fighters).
- PERF tier held at **POTATO** throughout select (pin works; baseline
  climbed to MEDIUM).
- Preview rebuild after a character tap: 42.7 s (cached VIPER, v1.0.0 run)
  — the pose cache invalidates correctly on rebuild.
- Fight start with v1.0.1: `evidence/verify-fight-v101/` (short run).
- PR-content smoke test (web-upgrade base + brick): `evidence/verify-basefixed/`.
- Look-check: baseline video frames (select-400s/600s = menu; v800 =
  BANNON vs VIPER select with live ring + both fighters at the ring edges;
  v1700 = KAGE vs VIPER after tap) + fixed-run canvas readback of the arena
  (menu-canvas.png) + v1.0.0 video frames (v700/v900 — frozen arena,
  the bug; v1.0.1 counters prove the arena runs).

Resulting select-phase JS: ~55 ms/frame → ~7 ms/frame (~87% reduction):
fighters ~44 → ~0, arena ~11 → ~7, camera ~0.2 unchanged. Render calls
down ~35% (GPU savings on top).
