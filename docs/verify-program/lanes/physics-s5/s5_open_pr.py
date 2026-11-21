#!/usr/bin/env python3
"""Open the S5 PR via the GitHub REST API (base: muse/m5-physics-seam)."""
import json, os, urllib.request, urllib.error

REPO = "mhvnsnt/Bannon"


def load_token():
    env_path = os.path.expanduser("~/workspace/mpersona-scaffold/.env")
    for line in open(env_path):
        line = line.strip()
        if line.startswith("GITHUB_PERSONAL_ACCESS_TOKEN="):
            return line.split("=", 1)[1].strip().strip('"').strip("'")
    raise SystemExit("PAT not found in .env")


TOKEN = load_token()

BODY = """## S5: physics wire-up — four studies, one coherent package

Wires the four physics studies (S1 Neckbreaker/UVPW deep, S2 Casual Pro Wrestling, S3 Human Fall Flat, S4 Gang Beasts) into Bannon as **ONE model**:

- **CPW's animation↔ragdoll STATE SWITCH governs move execution** — animated while conscious, ragdoll when incapacitated, blend back. Explicitly NOT active ragdoll, so move choreography stays precise.
- **HFF's FORCE LAYER governs grab/climb/loose play UNDER BANNON_LIFTPHYS** — HFF has no stamina/strength gating; Bannon's decision layer is the one HFF never had (a refused grab never forms; a botched lift releases the weld into a fall).
- **Gang Beasts' TORQUE-AUTHORITY DIAL governs floppiness/stiffness** — `PDJoint::blend` IS the dial: 1.0 posed, 0.0 limp, ramping in recovery.

Full reconciliation: `docs/physics/S5_PHYSICS_DESIGN.md` §1, with the architecture diagram below.

![Reconciled physics architecture](https://raw.githubusercontent.com/mhvnsnt/Bannon/muse/s5-physics-wireup/docs/physics/s5_physics_architecture.png)

![Counter / kickout / Condition / KO formulas](https://raw.githubusercontent.com/mhvnsnt/Bannon/muse/s5-physics-wireup/docs/physics/s5_physics_formulas.png)

### Native laws (10 headers, `native/include/bannon_*.h` — each cites its study + section)

| Header | Law | Source |
|---|---|---|
| `bannon_body.h` | Body Description — 15-part ragdoll, volume×density mass, 146 POI anchors, reach + grapple range | S2 §3 |
| `bannon_condition.h` | Condition coefficient + 3-stat model (Health/Energy/Momentum) | S2 §4, §6 |
| `bannon_counter.h` | Counter formula, CPW-published EXACT — 2% floor, 75% ceiling, six biases | S2 §9 |
| `bannon_kickout.h` | Kickout mash (8 taps/s, 6–24 presses by Condition); submission mash feeds resistance (organic tap-out preserved per the owner veto) | S2 §11 |
| `bannon_botch.h` | Skill gate + rope-run / springboard botch chances | S2 §5 |
| `bannon_grab.h` | Weld grab (20,000 N break), over-extension 2.45 m, anti-mat gates, lift-by-force | S3 §4, S4 §6–7 |
| `bannon_ko.h` | Velocity damage + impulse-KO window + two-trigger down system (3 s base, +1/KO, cap 6 s, mash-to-wake) | S3 §4.8, S4 §9–10 |
| `bannon_rope.h` | Rope verlet sim + over-the-top detection + hold-on / corner-stop chances | S3 §4.10, S2 §12 |
| `bannon_safety.h` | Angular cap 7 rad/s (GB, stricter — reconciled over HFF's 10), velocity-delta clamp, NaN rejection | S3 §3, S4 §3 |
| `bannon_stateswitch.h` | BodyState machine (Animated / Selling / Ragdoll / Recovering), torque authority per state, recovery ramps | S2 §2, S4 §4.4/12, S3 §4.6/7 |

### UE (structural)

- **`UBannonCombatGraph`** — content-driven graph, three-input signature (intent tag + instigator state + target state). Phase 1: the resolver consults it first, typed entries are the fallback (S1 §4.12).
- **`UBannonPreMatchSpotCaller`** — set-piece catalog, call-out flow, shared match-points pool, threshold unlock, three-slot tracker, promoter bonus via the existing GAS path. Meets M5's planned-spot queue — does NOT rebuild it (S1 §1).
- **`UBannonGhoulMeter` + `UBannonGhoulFeed`** — meter 0–100, headlock feed cycling lockup → rear hold → headlock, 3 pose-gated finisher slots, lingering effects that NEVER end the match (S1 §2).
- Resolver feeds the Ghoul meter (weapon hits) and the pre-match pool (Flow / weapon / dive); match manager owns the graph + pre-match caller and binds `OnSetPieceHit` to the GAS ability; fighter gets meter + feed; camera director gains `TriggerCloseUp` (tight frame on the VICTIM) + off-screen swap window.
- Tags: `Bannon.Ghoul.*` + `Bannon.ShotCaller.PreMatchSpot`. Rules wrapper: `Rules_bannon_physics_s5.cpp` (one TU, all ten headers).

### Data

- `assets/data/ghoul/ghoul_finishers.json` — 3 templates (Weed Whacker, Kenzans, Needles).
- `assets/data/prematch/set_pieces.json` — 6 set pieces incl. the 4-stacked-tables piece and the six-table scaffolding max.

### Tests

`test_s5_physics.cpp` added (10 check groups, one per law; 21st ctest target). **WRITTEN, NOT RUN in this sandbox** — the same execution-risk block that barred M5's run; every expected value was hand-recomputed against the headers instead, and two real bugs were caught that way (KO first-down 4 s → 3 s; mid-recovery authority tick timing). The Oracle VM is the run target; do not call it verified until it runs.

Structural verification: `verify_s5_structural.py` — **449 checks pass, 0 fail** (cross-references, name collisions, JSON schema, brace balance, scope guards).

### Provenance (honest labels)

CPW numbers published-exact; GB numbers observed (grab break + stamina drains INFERRED); HFF numbers **[HFF-PROVISIONAL]** — decomp mirror, re-verification against the completed download pending (S3 §6.1, blocked on the disk freeze); the rest is BANNON TUNING, marked in code. Full table: `S5_PHYSICS_DESIGN.md` §5.

### Branch note

This PR is stacked on `muse/m5-physics-seam` (PR #130) because M5's seam + W5's resolver don't exist on main yet — same deviation M5 made, same reason. Retarget to `main` after #117/#130 merge.

### Not in this PR (follow-ups, design doc §9)

Pre-match UMG widget (Blueprint work — the component exposes the contract); UE resolver hooks for the native counter/kickout/botch/velocity-damage/KO laws; per-fighter Momentum; combat graph Phases 2–3; ghoul weakened-multiplier read in the resolver; rope-component parameter driving; 64-scanner body-fit editor tool; per-wrestler ghoul finisher assignment.

**UE side is STRUCTURAL ONLY** — not compiled against the UE toolchain (none in the sandbox). First real compile is the UE5/Lyra build program's job.
"""

payload = {
    "title": "S5: physics wire-up — four studies, one coherent package (native + UE)",
    "head": "muse/s5-physics-wireup",
    "base": "muse/m5-physics-seam",
    "body": BODY,
    "draft": False,
}

req = urllib.request.Request(f"https://api.github.com/repos/{REPO}/pulls",
                             data=json.dumps(payload).encode(), method="POST")
req.add_header("Authorization", f"Bearer {TOKEN}")
req.add_header("Accept", "application/vnd.github+json")
req.add_header("X-GitHub-Api-Version", "2022-11-28")
req.add_header("User-Agent", "muse-s5-lane")
try:
    with urllib.request.urlopen(req) as r:
        pr = json.loads(r.read().decode())
    print(f"PR #{pr['number']}: {pr['html_url']}")
    print(f"head: {pr['head']['sha']}")
    print(f"base: {pr['base']['ref']}  mergeable: {pr.get('mergeable')}  state: {pr['state']}")
except urllib.error.HTTPError as e:
    print(f"PR creation failed: {e.code}\n{e.read().decode()}")
    raise SystemExit(1)
