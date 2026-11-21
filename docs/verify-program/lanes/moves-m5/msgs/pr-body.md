## M5 — move-execution seam: wired moves play with Bannon physics

Mars's directive: *"let's start getting the actual moves from the actual games wired up and then adding our physics on top of them."* The clips are choreography (position targets the animation plays toward); the physics decides whether the move completes, how much it costs, and what it does.

**Stacked on #117** (`muse/w5-northstars-wiring`) — the resolver this wires into exists only there. Retarget to `main` after #117 merges. No merge until Mars reviews.

### What it does

A wired DataTable move, referenced by MoveID, flows into the combat resolver through `ExecuteWiredMove` and runs four gates **before/during** the choreography — for **every** move type, not just lifts (Mars's physics-extension ruling):

1. **Lift** — hoists run the native `liftStep` sim (18-key hoist family) with live stamina drain; outcomes are Clean / Struggle / Dropped / Collapse / Crash / Stall. No dice — the model decides.
2. **Struggle** — resistance from the victim's poise/stamina/mash through `liftResistance`; submissions lock on through the `submissionStep` net (crank ≥ resist × 0.8).
3. **Exertion** — row cost + hoist drain + botch cost, spent through the existing `SpendStamina` path. The row cost is never charged twice.
4. **Balance** — teeter bands for the attacker, the UE 2× poise rule for the victim's crumple prediction, corrected from live state after damage (only ever made worse).

Damage then flows through the resolver's existing typed paths. Botched lifts take **fall** damage from `botchRelease` (HP-scale ÷ 8 before `ApplyImpact`), not the move's damage.

### Shot Caller — both forms

Pre-match spot calling (UVPW's form) **and** live impromptu calls (Bannon's form): planned queue (max 8), `PlanSpot` / `StartNextPlannedSpot`, window runs only after activation, auto-advance on planned completion.

### Proof set

The 10 AnimId-linked moves (core_stunner, piledriver, german_suplex ×3, frog_splash, ankle_lock, gore, spear, senton_splash) — **none hardcoded**. The seam reads the row, so it scales to all 181 rows once M2's linkage lands.

### Verification

- **Native test** `test_m5_physics_seam` (8 checks) — written, **not run in this session** (no ctest-capable sandbox here). Needs a build-capable run: expected 20/20 once it lands.
- **UE: structural only** — no toolchain in the sandbox. Every new cross-reference verified by grep against the headers it calls: 88 checks, `verify_m5_structural.py` in the lane workdir (all passing).
- Proof-set numbers verified against `DT_BannonMoves_2K.json`; all 18 hoist keys verified as real EngineKeys.

### Still blocked

- UE compile (no toolchain; the UE5/Lyra build program is the path)
- Native ctest run (needs a build-capable sandbox)
- M2 linkage (171 rows without AnimId) and montage authoring
- Live mid-hoist mash is v2 (this seam is synchronous)

Design doc: `docs/MOVE_EXECUTION_PHYSICS.md`. Lane report: `lanes/moves-m5/M5_PHYSICS_TOP.md` (in the workspace, not the repo).
