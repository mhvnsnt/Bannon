# Bannon — the North Star: what the game is, what the owner built, and how the base and his inventions fit together

Date: 2026-11-23. Coordinator record, built from three read-only research lanes.
Lane records: `bannon-north-star-lane-docs.md`, `bannon-north-star-lane-mechanics.md`,
`bannon-north-star-lane-base.md` (all in `~/workspace/`).

Owner's rule, in his own words (2026-11-23): his game has specific mechanics and
physics no other wrestling game has. Get all the things from the working games
working FIRST and correctly — WWE 2K26 code and stuff, and all the stuff from all
the games talked about in the North Star — then his innovative stuff goes on top.
Without the working commercial standard, his hand-tooled stuff feels like a
prototype; without his innovations working, the old stuff stays boring. The two
have to come together to feel new and different.

Standing architecture rule (owner 2026-11-23): get ALL the 2K26 stuff working
first, the industry-standard way 2K26 does it — then the owner's mechanics/physics
build ON TOP of that, hand in hand. Never replace the base 2K26 animation with a
stand-in, never skip the base layer.

---

## 1. The North Stars, in plain words

Bannon copies the design DNA of **two indie wrestling games**. Not their code —
neither game has any obtainable files, builds, or code anywhere. What Bannon takes
is the *ideas*, rebuilt as its own systems.

**UltraViolence Pro Wrestling (UVPW)** — a solo-dev deathmatch game by "Adam"
(@Gackdaw). Its big idea is *the logistics of deathmatches*: calling spots live
(Shot Caller), combo/rhythm flow, high spots, Create-A-Weapon, light-tube ropes,
table scaffolds. **Cancelled May 8, 2026** (indefinite hold, no team). No public
build, demo, or files exist anywhere. The owner is on Adam's team and has the
go-ahead to recreate and build on Adam's systems, keeping Bannon its own game.
Gackdaw's own design target, quoted in the research: "I'm just trying to clone
WrestleMania 19, dude." Engine: Unreal Engine 4, confirmed.

**Neckbreaker: Visceral Pro Wrestling** — physics-driven indie game by Steve
Masson, Steam app 3083730. Its big idea is *active ragdoll physics*: no two
impacts the same, lifting is a strength-vs-exhaustion struggle, the environment
is a weapon (turnbuckles, rope tangles, balcony/ladder dives, tables, exploding
light tubes), and crowd momentum feeds performance. **Unreleased, Steam TBA, no
build ever uploaded, no developer post since Oct 10, 2026** (six weeks of silence
as of the Nov 19 research; fans on Steam are asking if it is vaporware). Its
newest documented idea is the "Spike" impalement mechanic — a spiked plank that
lodges in a wrestler's back and stays there; no released wrestling game is
documented to have that.

**The standing rule** (owner, 2026-07-25, `docs/NORTH_STARS.md`): research both
north stars every session and keep pulling from them. They sit **on top of** the
existing MDickie + WWE 2K goals, not instead of them.

**The feel target** (Mars, 2026-11-19, in the system map): "the game should feel
like everything WWE games have always been missing, built on a commercial
industry standard — the AKI / 2K / VPW2 / King of Colosseum 2 moves and systems,
driven by Bannon's physics (momentum, weight, collision — not canned clips),
with the Ultra Violence + Neckbreaker mechanics on top. Shot Caller + Flow ARE
that top layer."

**What the "mix" really is — verified, not assumed:** the owner's physics is
described as a mix of Ultraviolence + Neckbreaker + Euphoria + Endorphin + 2K26
ragdoll. What is actually true: **real Euphoria/Endorphin cannot be bought,
licensed, or pulled in by anyone at any price** (NaturalMotion was bought by
Zynga in 2014; Euphoria licensing ended by 2017; Endorphin support ended 2014).
No Euphoria/Endorphin code is in Bannon. What exists is a native rebuild of the
*behaviour* (PD active ragdoll, impact-driven blend) plus a plan to use UE5's
built-in stack and Cascadeur as the living Endorphin equivalent. Same for
Neckbreaker and UVPW: design DNA rebuilt in-house, no copied code.

**Sourcing rule change (Mars, 2026-11-19):** "get every game's files from wherever
they can be gotten — Steam, archive.org, modding communities, repacks,
file-sharing, anywhere. Don't ask, don't wait, never purchase-gated as the
fallback." This supersedes the old ownership gate. But for the two north stars
there is still nothing to get — watch only, do not chase. Content-farm pages
pretending to offer Neckbreaker downloads are spam; do not download from them.

---

## 2. The North Star files — named, one line each

All in `docs/northstars/` (plus `docs/NORTH_STARS.md`). Every one is byte-identical
on `main` and `muse/web-upgrade` — no branch difference anywhere in this material.

- `docs/NORTH_STARS.md` (Jul 25, 2026, 7,153 B) — **the standing doc, read first.**
  Names both north stars, why each matters, what to build from each, IP guardrails
  (no real names/likenesses/promotions/trademarks; systems/DNA only; no copied
  code/art/text). Its status table is from Jul 25 and is now STALE (says Shot Caller
  NOT BUILT — see the system map).
- `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` (Nov 19, 2026, 18,787 B) — **the current
  state.** All nine targets P1–P9 built and wired (native laws ctest 20/20; UE
  components structurally verified only, never compiled). Shot Caller P1, Flow P2,
  turnbuckle/corner P3, ragdoll blend P4, light tubes/rope tangle P5, deathmatch
  logistics P6, Create-A-Weapon P7, crowd momentum P8, overexertion P9.
- `docs/northstars/BANNON_GAP_PLAN.md` (Oct 5, 2026, 8,552 B) — the gap plan.
  Fifteen targets, Shot Caller first, combo/rhythm second. The plan the system map
  later reports as built.
- `docs/northstars/NECKBREAKER_DEEP_DIVE.md` (Oct 5, 2026, 4,174 B) — first
  Neckbreaker pass: baseline facts, engine unconfirmed.
- `docs/northstars/NECKBREAKER_RESEARCH.md` (Nov 19, 2026, 31,334 B) — deep round-2
  pass: the Spike impalement mechanic, the PAC tribute, six weeks of developer
  silence, fans asking if it is vaporware.
- `docs/northstars/ULTRAVIOLENCE_DEEP_DIVE.md` (Oct 5, 2026, 5,699 B) — first UVPW
  pass: solo dev Adam, cancelled, do not confuse with "Ultra Pro Wrestling" (a
  different game).
- `docs/northstars/UVPW_RESEARCH.md` (Nov 19, 2026, 89,850 B) — the big round-2 pass:
  overturns four first-pass claims (Shot Caller IS documented, stamina IS documented,
  tournaments WERE planned, a private Steam page DOES exist); Ghoul system,
  Create-A-Deathmatch, Create-A-Weapon, Create-A-Ring, match types as building blocks,
  Unreal Engine 4 confirmed.
- `docs/northstars/UVPW-RESEARCH-INDEX.md` (Nov 19, 2026, 4,865 B) — index of the UVPW
  research; notes the design doc lives in open PR #123, not in the folder.
- `docs/northstars/UVPW-FILES-MANIFEST.md` (Nov 19, 2026, 635 B) — pointer to the raw
  evidence folder.
- `docs/northstars/FILE_HUNT_LOG.md` (Nov 19, 2026, 16,812 B) — the hunt verdict: no
  files exist anywhere public for either game; only a creator handing over a private
  build would change that; download-spam pages are fake.
- `docs/northstars/STEAM-NECKBREAKER-ADDENDUM.md` (Nov 19, 2026, 4,708 B) — carries
  the new sourcing rule in full; supersedes the old ownership gate.
- `docs/northstars/VERIFICATION_2026-11-19.md` (Nov 19, 2026, 4,989 B) — lane C
  verification log. STALE in one place: still states the old sourcing gate while the
  same-day addendum says it is superseded.
- `docs/northstars/sources/README.md` + six Neckbreaker source notes + the UVPW raw
  evidence folder (podcast RSS, 21 transcripts, 3 tweet files, 28 video-metadata
  files) — the evidence behind the research.
- W5 north-star lane records (`docs/verify-program/lanes/w5-northstars/W5_NORTHSTARS.md`,
  `W5_PLAN.md`, `docs/verify-program/grok-lanes/lane-northstars/WORKLOG.md`) — both PRs
  #117 and #118 open, no merges, Mars reviews first. Native 20/20 ctest; UE structural
  only; first real UE compile still ahead.

## 3. The important repo docs — named, one line each

- `docs/HANDOFF_CURRENT_WORK.md` — the running work log, append don't rewrite.
  Differs between branches (web adds two arena sections). Carries the owner-ordered
  open-work list: every model on the 2K26 skeleton; decode the clips; paired moves +
  euphoria ragdoll on top; mobile full speed; arena/ring/crowd from 2K26 files; Bannon
  physics/mechanics, UVPW, Neckbreaker, MDickie stacked ON the 2K26 base, never
  replacing it.
- `CHECKPOINT.md` (root) — **two different documents sharing one name**: main's
  land-all pack checkpoint vs web's Bannon save point. Always say which branch.
- `README.md` — says Bannon is a Three.js browser wrestling game inspired by the
  books, MDickie, WWE, and Neckbreaker. CONTRADICTION: claims Unreal is primary and
  Three.js is legacy — but the web build is what the owner actually plays, and the
  Unreal project has never compiled. Also says the repo is public in one place and
  private in another.
- `INDEX.md` (root, main only) — the land-all landing-pack index: 129 docs, 18 bricks.
- `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md` (Nov 21, 2026) — **the commercial-grade
  handoff, ACTIVE.** Stop being a procedural demo; do it the industry way on Unreal
  with Lyra; keep the physics. Honest state: Unreal is 387 .cpp files, 69% shells or
  stubs, 0 .uasset, 0 .umap, Lyra wired ~0%, **nothing ever compiled — the #1
  blocker.** KEEP list: euphoria-style active ragdoll, the sine-wave struggle lift
  (the teeter — "it was beautiful", do not damp it), struggle/botched lifts from
  physics, poise-driven crumple, no timing-minigame lock-ups (owner veto).
- `000_BANNON_PRIME_DIRECTIVE.md` — **the binding prime directive (v115).** Deepen the
  living engine, never reinvent it. Apex Forklift; Release Matrix (A = SLAM, B = LAZY
  DROP, X = THROW, Y = TOSS); botch physics from constraint failure, never canned
  animations; no timing-minigame grapples (owner veto); poise independent of HP;
  weapons as physical objects with mass. Immutable constants: MAX_HP 10000,
  DMG_SCALE 8.0, MAX_BODY_VEL 3.8 m/s, MAX_STAMINA 440, fixed step 1/120.
- `AAA_ARCHITECTURE_TARGET.md` — the same rules in short form.
- `MUSE_MISSION_BRIEF.md` (Oct 5, 2026) — coordinator briefing; owner's services
  business; never commit secrets (a hardcoded GitHub token and Telegram token were
  once in history).
- `HEY_CLAUDE_READ_ME_FIRST.md` — the primary hand-off: AAA upgrade, Euphoria ragdolls,
  God Within story. Its "where left off" is Jul 2026-era — history, not current state.
- `BANNON_CONTEXT.md` — the architecture ledger: everything the engine is supposed to
  do (physics, CAW, combat, crowd, audio, God Within, Tyneshia's Reality Check).
  Much of it is not yet built or wired.
- `UNIFY.md` (Oct 9, 2026, DRAFT) — model unification plan; owner approval required
  before any moves. The fix must be BUILT, not found.
- `docs/GAME_SOUL_TOP100.md` (Oct 6, 2026) — ten design laws from the 200 most
  profitable games: cosmetics only, never pay-to-win; generosity as growth; community
  as co-designer. (One leak: a "CONCRETE DRAGON" reference is a different project.)
- `docs/SURROUNDING_GAME.md` — the game around the combat is fragmented; structure it
  from the MDickie zip. Build order: Universe/Career loop first.
- `docs/AI_WORKING_CONTRACT.md` (Jul 18, 2026, binding) — ONE complete cohesive
  shippable game; pull, don't reinvent; verify with the senses; never commit secrets.
- `docs/FORGE_blueprint.md` — BANNON FORGE, in-game character generation, ~80% exists.
- `docs/BANNON_SHOWS.md` — the seven weekly shows of the OTTR universe (two Mondays +
  two Wednesdays is canon).
- `docs/CREATION_SUITE.md` — models, characters, movesets, entrances; drop-in GLB import
  is live, entrance editor queued.
- `docs/GRAPPLING-SYSTEM.md` (Nov 19, 2026) — grappling design notes from Def Jam:
  Fight for NY; whether to build it is Mars's call.
- `docs/controls_and_mechanics_spec.md` — a pasted AI-studio chat transcript, early
  vision raw material, NOT a clean spec (alternate project name "Sovereign Strike"
  inside).
- `docs/design/THE-BASTARD-GOD-WITHIN-MODE-INTEGRATION.md` — concept for later, not a
  current production requirement.
- `docs/production-bible/KIT_NAMES.md` (Oct 14, 2026, owner decision) — entrance kit /
  promo kit / cutscene kit are all ONE method; leave the names alone.
- `docs/production-bible/RIG_REPAIR_PIPELINE.md` — how to fix weight painting on any
  model; never edit the original.
- `docs/production-bible/ENTRANCE_VIDEO_METHOD.md` — the entrance-video production
  bible: only the owner's model on screen, music is the clock, proof or it didn't
  happen.
- `docs/production-bible/Evolution_Tracker.md` — the Living Nexus AI roadmap and patch
  logs, July 2026.
- `docs/production-bible/NEW_ROSTER_CANDIDATES.md` — nineteen proposed characters,
  proposals only, nothing canon until the owner approves.
- `HANDOFF.md` (main, updated Nov 22, 2026) — what is done, in progress, blocked,
  standing rules.
- `MUSE_AGENT_HANDOFF.md` — persistent handoff for character video and GLB work: real
  GLB, real runtime gameplay, no guessing.
- `HANDOFF_TO_CLAUDE_MERGE.md` (Mars, Nov 20, 2026) — push your work, don't hold it in
  your container.
- `BANNON_FULL_SYSTEM_REALITY_MATRIX.md` (Sep 1, 2026) — whole-repo reality check: the
  Unreal port is further along than claimed, but the content layer and engine glue
  are missing.
- `docs/hyperscaler_roadmap.md` — aspirational agent-infrastructure doc, not game
  direction.
- `docs/WORKING-METHOD.md` — three lines: source material is a construction kit;
  proprietary stuff gets replaced with the owner's own material.

---

## 4. The owner's own mechanics — 19 systems, what each is, does it work today, what it needs underneath

How to read "works today": **code present in the live file** is not the same as
**works in the owner's hands**. The live file the owner playtested (5,614,597 B,
2026-11-22 16:49 GMT) holds far more than "ring kit + chop only" — the forklift,
lift physics, pins, Shot Caller and Flow bricks are all in it. The failure is
functional (delivery, strikes, touch buttons, under 2 FPS), not missing code.
Only the carry is owner-confirmed working. Full detail per system is in
`bannon-north-star-lane-mechanics.md`.

| # | System — plain words | Works today? | Needs underneath (2K26 base first) |
|---|---|---|---|
| 1 | **Apex Forklift** — grab an opponent, hoist them onto your shoulders, walk around carrying them (the "forklift stick"); weight-class gate decides if you can lift them at all | **YES — the one owner-confirmed working system** (carry/move works) | A real 2K26 lift/carry animation underneath (the hoist and carry poses for the move being done) |
| 2 | **Struggle-Lift teeter** — hoisting a heavy body is a fight: the two-body stack wobbles, knees sag, spine bends, worse as stamina drains; never a timing minigame (owner veto — physics and stamina only) | Code present, unproven in play (can't be judged at <2 FPS) | The 2K26 lift animation first, plus working stamina drain and the Forklift reaching the lift stage |
| 3 | **4-Quadrant Release Matrix** — at the apex, four buttons finish differently: A = SLAM, B = LAZY DROP, X = THROW, Y = TOSS; result computed from stamina and weight difference, not a canned animation | **NO — this is the delivery that is broken** (owner got stuck holding the opponent) | A working 2K26 delivery animation for each move (spine buster, chokeslam, powerbomb), a grapple state machine that reaches the apex, working touch buttons |
| 4 | **Botch physics** — lifts fail like real lifts fail: DROPPED (slides out of your hands), COLLAPSE (legs go under the load, both come down), CRASH (both topple in the lean direction); from the lift model, never a dice roll | Code present, not proven in play | Forklift + Struggle-Lift actually running, so the lift model has real hoist progress and lean to fail on |
| 5 | **Active ragdoll** — every body is a live physics puppet: joints pulled toward animation targets by PD motors, giving way on impact, recovering after; harder hits make the body limper (Neckbreaker: no two impacts the same); fixed 1/120 s step | Runs but looks wrong — owner: "Human Fall Flat ragdoll marionette puppets, no weight, no stepping" | Real 2K26 walk/step/idle animations driving the PD targets (the motors need a real animation to pull toward — without it the body is a limp puppet), plus playable frame rate |
| 6 | **Euphoria / Endorphin rebuild plan** — the named "mix", as a plan (see §1: the real products cannot be bought or licensed by anyone) | **NO — docs only, not a runnable system** | UE5 built-in stack / Cascadeur pipeline built and wired, on top of the 2K26 animation base |
| 7 | **Poise system** — crumple is separate from health: hits drain poise, poise break folds the body, independent of HP | Code present, unverified in play | Working strikes (real 2K26 strike animations landing) so poise has hits to respond to |
| 8 | **Weapon physics** — weapons have mass: carrying one leans your body, swings cost stamina by mass × speed, whiffs cost 2.5×, a damaged arm caps swing speed; hard hits dent the weapon | Native law only (ctest-verified), not proven live | Working 2K26 weapon-swing animations and a working strike system |
| 9 | **Dynamic Pin + 38-pin catalogue** — a pin triggers from geometry (shoulder blades touching the mat), not a button prompt; 38 distinct pins; escaping eats up to 35% stamina when fatigued | Catalogue code present; the geometry trigger itself unverified | Working 2K26 pin/cover animations and a downed state that puts a body on the mat |
| 10 | **Modifier Network** — modifier + input triggers deep positional logic, e.g. Corner-Stalk Ambush on a grounded opponent in the corner; contextual finisher/signature routing; reversals stay on the DODGE button | UNVERIFIED — claimed in the Prime Directive, no module found under that name | Working 2K26 positional/grounded/corner animations and a working finisher/signature system to route between |
| 11 | **Shot Caller** (UVPW DNA) — call a spot live (up to 6 moves in 20 seconds); pull it off in order and crowd heat + score multiplier climb; go off-script and you lose the bonus | Web brick present, wired native version not in the live build, unproven | Working strikes/grapples that actually land (spots are scored off real landed moves) |
| 12 | **Flow combo / rhythm scoring** (UVPW DNA) — hits chained inside a timing window build a flow score and damage multiplier (+30% on a 5-chain); taunts link into chains; getting hit kills your flow | Web brick present, native not in live, unproven | Working 2K26 strike/grapple animations landing in rhythm |
| 13 | **Crowd Momentum** (Neckbreaker DNA) — the crowd feeds performance: dead room drags you (regen 0.80×, damage 0.95×), hot room lifts you (regen 1.40×, damage 1.10×, kickout +0.15) | **NO (live)** — native law verified, feedback loop absent from the live web build | Working hits/pins for the crowd to react to, plus a port of the coupling into the web engine |
| 14 | **Turnbuckle API + corner trap + rope tangle + climb** (Neckbreaker DNA) — turnbuckles are breakable (bare steel hurts 4×); whipped into a corner you are trapped until a stamina-gated struggle frees you; slow/gassed rope runs tangle you; climb to the perch for a dive | **NO (live)** — native built + wired, not in the live web build | Working 2K26 whip/corner/turnbuckle/climb/dive animations plus a web port |
| 15 | **Dive tiers** (Neckbreaker DNA) — dive damage comes from how far you fell (real fall physics, deliberately NOT capped), so a 20 ft balcony dive hits harder than a top-rope splash | **NO (live)** — native built + wired, not in the live web build | Working 2K26 dive animations and a working climb to the perch, plus a web port |
| 16 | **Submission struggle + overexertion (BANNON_EXERT)** — lift/struggle/exertion physics applied to *every* move: a submission is a live strength-vs-overexertion contest that can break a grip; gassed big swings take 1.5–2 s | PARTIAL — exertion brick in the live file (grapple/dive phases); submission law native-only | Working 2K26 grapple/strike/dive/submission animations for each move family; submission law needs a web port |
| 17 | **Visceral selling** — damage is shown on the body: parts wear out, wrestler limps, guards ribs, hunches; adrenaline surge + crash (with HUD bar); damage tells telegraph what is hurt; a 15-surface matrix scales knockdown damage by what you land on (mat, apron, concrete, steel…) | Code present, unverified in play (rides on strikes landing, which don't work yet) | Working 2K26 strike/knockdown/sell animations (tells and sells layer on real hit reactions, not replacements for them) |
| 18 | **GOD WITHIN personas + God Mode OS** (from the OTTR books) — one man, three fightable states as physics multipliers: Marquis (technician, best counters), Bannon (powerhouse, high stagger resistance), Maime (feral, highest damage, erratic movement on purpose); God Mode OS is a live overlay (radar map, weapon-degradation tracking, Corruption vs Purity meter) | Code present, unverified in play; story acts are design only, not a playable mode yet | The full 2K26 combat base working first (personas multiply strikes, stagger, movement — they need real strikes, stagger, and movement to multiply) |
| 19 | **Native grapple limb-lock solver** — the hold itself is pure physics state, not a canned animation: locked joint driven onto the grip point, grip tension drains, leverage swings on stamina, hold breaks on tension-out or reversal | **NO (live)** — native only, ctest-verified as a law | A 2K26 grapple animation to drive the locked joint toward, plus a web port if it is meant to replace the web grapple |

**Counts:** 19 systems. Owner-confirmed working today: **1** (Forklift carry).
Code present in the live file but unproven/broken in playtest: **9**. Native/UE
only, not in the live build at all: **7**. Not a runnable system: **1** (the
Euphoria/Endorphin plan).

**Not owner mechanics (excluded on purpose):** real Euphoria/Endorphin,
Neckbreaker, Ultra Violence (no code/builds in Bannon); 2K26 systems themselves
(the base layer, not his inventions); standard wrestling systems (Irish whip,
rope rebound, reversals on DODGE, match types, CAW/DNA, entrances); tooling
(God Mode OS terminal, model import, rigging).

---

## 5. The industry-standard base — what must work first, and its state

Full tables (96 rows) are in `bannon-north-star-lane-base.md`. Summary counts,
compiled 2026-11-23 ~08:00 EST from the verified records (no re-audit):

| Bucket | Count | What it means |
|---|---|---|
| WORKING LIVE | 8 | In the playable build today — but 5 of the 8 are only partial (ring kit, string DB, deploy pipeline, partial Create-A-Show, Universe, Championships, settings, championship creator) |
| DECODED / WIRED, NOT LIVE | 17 | Built in workspace or on `muse/web-upgrade`, headless-proven, not in the live build |
| DECODED, NOT WIRED | 44 | Decoded/catalogued as files, not wired to anything playable — the biggest pile |
| MISSING / NOT STARTED | 27 | No clip, no file, no build, or only a plan |
| **Total** | **96 rows / 95 distinct items** | (Create-A-Championship is listed twice: modes + creators) |

**The plain reading:** decoding is far ahead of wiring. 61 items exist as files
waiting on a merge, an append, or a wire — not another decode. Only 8 of 96 are
live. The live build is still the stale one from Nov 22 (ring kit + chop), and
the owner's playtest found it under 2 FPS with fight delivery broken — that is a
defect in what is live, not a missing system.

Key base items by group (state as of 2026-11-23):

**2K26 animations / moves:** 135 mod clips decoded, 27 moves choosable, anim-live
wire headless-proven — WIRED NOT LIVE. Stock MotionArea: 3,629 unique clips
decoded, 63 named — NOT WIRED. 150 baked STUDIO clips: data merged, engine half
blocked on PR #130 (open). Move-execution seam PR #130: OPEN, stacked on #117.
8 defs-only mod moves: MISSING (no clip anywhere, refuse never fake). Named stock
idle/walk/run: MISSING (no named idle/walk/run exists; VPW2 stance 1A92 is the only
wired idle). Stock pin clips, submission holds, dive clips: MISSING. Stock
move-name join (motion IDs 10,330–65,535 → names): MISSING — the root blocker for
all named stock moves. Mega-bank decode: 40/78 banks done, 31 banks / 20,775
entries remain. Paired moves: FK-solved for only 4 mod pairs.

**2K26 ring / arenas:** ring kit (17 real 2K26 GLBs) WORKING LIVE (~121k tris —
~80% of the phone budget; mattress untextured by design, owner now wants
re-extract). Ring steps default, PropsSets (88 decoded), arena profiles (37):
WIRED NOT LIVE or NOT WIRED. Six/eight-sided rings, 2K19 shells, 819-prop
registry: NOT WIRED. 806 prop GLBs: MISSING (conversion is VM-only). 8 arena
.caks unextracted: MISSING.

**2K26 modes (28 systems):** 1 at score 2 (string DBs only), 16 at score 1, 11 at
score 0; structure 17/28 ≈ 61%. Play harness: PLAY 6 of 28, SIM-ONLY 6, BLOCKED
16. Create-A-Show, Universe, Championships: WORKING LIVE (partial). Island:
WIRED NOT LIVE (brick appended, loads inert — kill switch defaults to enabled,
whether the game calls it is unverified). MyGM, MyRISE/Career, Showcase→Story,
MyFACTION, Tournament, Performance Center, cutscene engine, Highlight Reel,
Jukebox: DECODED NOT WIRED. Universe Wizard, Draft, Watch Show, GhostWriter,
MyStats, Director, post effects, Hide/culling, Tutorials, Community Creations,
Online: MISSING.

**Creators:** CAS, Create-A-Moveset, Create-A-Finisher, Create-An-Entrance:
DECODED NOT WIRED. Create-An-Arena: WIRED NOT LIVE. Create-A-Championship:
WORKING LIVE (partial).

**Attributes / combos / classes:** 25 attribute labels (cap 150, performance-only,
never gate a move — owner rule), 25 payback names (effects NOT decoded), combo
grammar + 118 linker sets (count only), class labels (2K26 5, SvR 8, Def Jam 5;
TNA naming conflict unresolved — owner call). All bricks exist in workspace only
(tests 58/58 green) — WIRED NOT LIVE / NOT WIRED. No decoded 2K26 attribute
values/formulas in hand.

**Other games:** VPW2 — 6,291 clips converted + verified + Batch 1 wired
(1,101 clips, 98 movesets), binaries NOT landed (8-chunk plan, ~101 MB staged).
Tekken — 383 clips, all PARTIAL (attacker only, receiver null), King .tkmvst
extraction lives ONLY as a GitHub Actions artifact expiring ~2027-02-19. TNA —
7 venues + 45-wrestler roster decoded, 850 animation names, 230 paired moves,
128 finishers named; keyframe curves NOT decoded, 0 TNA clips play. Def Jam —
0 clips decoded ever (450 .orl files, no decoder; recomp code only, not built).
KoC2 — 0 decoded ever (bitstream reader unidentified). 2K19 — 973 clips in
Bannon format, move study 141 FULL / 34 GAP of 175. Wrestling Empire — 0 clips
(no copy of the game, $19.99 Steam, not bought, owner's decision). WMXIX —
1,905 clips in Western Heart only, not in Bannon. 2K25/24/23/22/20, Fire Pro,
Urban Reign, MDickie — 0 decoded (docs/specs only).

**The delivery pipe (everything is stuck behind this):** PR #424 OPEN, DIRTY
(head 73c7a8a at last check, 467 commits; GitHub UI: 25 conflicting files).
Reconciled HANDOFF + CHECKPOINT ready, merged clips manifest ready (234 rows),
GLB pick table ready (95 web / 28 main / 1 settled — referee_f_10 is the CORRECT
textured model, big because of its 2.8 MB hair texture; merge keeps the web copy).
Append run sim-proven and idempotent (14 append / 1 replace / 8 skip + 8
anim-live bricks). Merge machine: the game server's own runner (oracle-bannon,
online/Idle) does the merge and auto-deploys on push to main. **UPDATE
~08:15 EST: Bucket C (anim-live kit + GLB picks + restore list) is PUSHED to
`muse/web-upgrade`, new head cc12d566.** Next: Bucket B text merges, then
model_sources.json in its own call, workflow file LAST. The "BANNON Integrity"
check failure is a billing/spending-limit block ("recent account payments have
failed"), NOT a broken file — the job never started.

---

## 6. The application plan — base first, innovations on top, in order

**Gate 0 — the game has to run before anything can be proven.** The owner's
playtest (under 2 FPS, 5-minute load, fight buttons not responding) gates every
item below: even landed base items cannot be shown working on the phone until the
performance fix and a fresh phone census land. The performance + playability
diagnosis lanes run separately; their fixes land through the same merge/deploy
pipe. Nothing in this plan is "done" until the owner can open the live link and
see it and play it.

**Step 1 — the delivery pipe (PR #424 merge + engine rebuild + auto-deploy).**
Everything else rides on this. Remaining: author the 10 Bucket B text merges,
push Buckets A/B/C + the transient merge workflow, owner clicks Merge once.
The game server's runner does the merge and deploys on push to main. (Bucket C
already pushed ~08:15 EST, head cc12d566.)

**Step 2 — the anim-live wire goes live.** The first real moves beyond the chop:
27 mod moves, CDG2 Finn→Cass attacker+receiver. This proves the whole
clip→seam→match chain and is the base layer the owner's physics must sit on — a
move has to deliver before his mechanics can layer on it.

**Step 3 — the Tier 0 + modes/creation append.** UniverseData (29 shows),
MatchCreatorTables (156 configs), entrances (631 sets), teams (40), MyGM stars
(479) are decoded and sitting in the repo while their Tier 0 JSONs 404 live.
The append is sim-proven and idempotent — it is the one step that moves the live
percent.

**Step 4 — PR #130, the move-execution seam.** The engine half for ALL clip
wiring. It blocks the 150 baked STUDIO clips' engine half, every clip going
through toBannonClip, and the Def Jam retarget route.

**Step 5 — stock locomotion: the name join + idle/walk/run + strike/slam library.**
No named stock idle, walk, or run exists; the motion-ID→name join is the root
blocker. Without it fighters cannot move or strike the 2K26 way, and the owner's
complaint (marionette puppets, no stepping) has no base to fix against. Needs the
VM pull of the stock name join plus finishing the mega decode (31 banks / 20,775
entries remain).

Then the innovations, each on its base:

| # | Base that must work first | Owner innovation that sits on it | "Done" looks like |
|---|---|---|---|
| 1 | **Spine buster / chokeslam / powerbomb: the real 2K26 clip + seam + anim-live + delivery state machine + working touch buttons** | Forklift lift + Struggle-Lift teeter + 4-Quadrant Release (A slam / B drop / X throw / Y toss) + botch physics | You grab, hoist (the stack wobbles, knees sag), hold at the apex, pick a finish — and the real 2K26 slam plays with your physics driving how hard, how far, and whether it botches |
| 2 | **Named 2K26 walk / run / idle + root motion** | Active ragdoll PD motors | Fighters walk with weight and stepping like 2K26, and the ragdoll pulls toward real animation targets instead of flopping like a puppet |
| 3 | **2K26 strike clips landing + working buttons + playable FPS** | Poise crumple + Flow combo/rhythm + visceral selling + Shot Caller scoring | Strikes land, poise breaks fold bodies, chains build multipliers, taunts pay heat, called spots score off real landed moves |
| 4 | **2K26 pin / cover clips + a downed state** | Dynamic Pin (geometry trigger) + 38-pin catalogue + crowd-helped kickouts | Pins happen because shoulders touch the mat, with the right pin for the situation, and a gassed kickout costs real stamina |
| 5 | **2K26 whip / corner / climb / dive clips** | Turnbuckle API + corner trap + rope tangle + dive tiers + Create-A-Weapon | Bare-steel turnbuckle smashes hurt 4×, corner traps hold, rope tangles catch, and a balcony dive hits harder than a top-rope splash because it fell further |
| 6 | **Working hits and pins** | Crowd Momentum feedback loop (needs a web port) | A hot crowd lifts regen, damage, and kickouts; a dead room drags them down |
| 7 | **Working 2K26 submission animations per move family** | Submission struggle + overexertion (BANNON_EXERT, needs a web port) | A hold is a live strength-vs-overexertion contest that can break a grip — no canned escape |
| 8 | **The full 2K26 combat base working** | GOD WITHIN personas (Marquis / Bannon / Maime as physics multipliers) + God Mode OS | One man, three fightable states — technician, powerhouse, feral — multiplying real strikes, stagger, and movement; the overlay reads the live match |
| 9 | **2K26 grapple animations** | Native grapple limb-lock solver (needs a web port, if it replaces the web grapple) | Holds as grip tension and leverage, not canned animation |

**What is deliberately NOT in the plan:** buying or licensing Euphoria/Endorphin
(impossible), waiting on Neckbreaker/UVPW files (none exist), re-decoding what is
already decoded (61 items are waiting on wiring, not decoding), and any "stand-in"
base animation. The commercial-grade handoff's order still stands for the Unreal
side: compile first, then Lyra base, then one finished match loop in-editor —
but the game the owner plays is the web build, and that is where this plan lands
first.

---

## 7. Contradictions and flags (not silently resolved)

- **NORTH_STARS.md status table is stale** (Jul 25: Shot Caller NOT BUILT) vs the
  system map (Nov 19: all P1–P9 BUILT + WIRED). Anyone reading only the standing
  doc gets the old picture.
- **README says Unreal is primary and Three.js is legacy** — but the web build is
  what the owner plays, and Unreal has never compiled.
- **Repo public vs private** is stated three different ways in three places.
- **CHECKPOINT.md is two different documents with one name** (main land-all pack
  vs web save point). The merge keeps the root file canonical and folds the
  docs/ duplicate in.
- **The verification log still states the old sourcing gate** while the same-day
  addendum says it is superseded.
- **Engine line counts** are given as ~36k, ~50k, and 60,064 in different places.
- **"Only ring kit + chop live" understates the live file** — the forklift,
  LIFTPHYS, pins, Shot Caller and Flow bricks are in it; the failure is
  functional (delivery/strikes/touch/<2 FPS), not absence of code. Fix the
  function, don't re-add the code.
- **The North Star wiring is built in branches and verified in a sandbox — none
  of it is in the live game yet.** Same for the anim-live wire, the Tier 0 data,
  and the 61 decoded-not-live items: the gap is landing, not building.
- **A different project name, "Concrete Dragon", leaks into GAME_SOUL_TOP100.md.**
- **The controls spec is a pasted chat transcript, not a spec** ("Sovereign
  Strike" alternate name inside).
- **HANDOFF says PRs #309–#311 are conflicted; the web checkpoint says they
  merged Nov 22.** Unresolved in the docs lane; the merge-prep records treat
  #309/#310/#311 as closed/merged.

## Sources

- Lane records (2026-11-23): `bannon-north-star-lane-docs.md`,
  `bannon-north-star-lane-mechanics.md`, `bannon-north-star-lane-base.md`.
- Repo docs (both branches, read in full by the docs lane): `docs/NORTH_STARS.md`,
  `docs/northstars/NORTHSTAR_SYSTEM_MAP.md`, `BANNON_GAP_PLAN.md`,
  `NECKBREAKER_DEEP_DIVE.md`, `NECKBREAKER_RESEARCH.md`,
  `ULTRAVIOLENCE_DEEP_DIVE.md`, `UVPW_RESEARCH.md`, `UVPW-RESEARCH-INDEX.md`,
  `UVPW-FILES-MANIFEST.md`, `FILE_HUNT_LOG.md`, `STEAM-NECKBREAKER-ADDENDUM.md`,
  `VERIFICATION_2026-11-19.md`, `docs/northstars/sources/*`,
  `docs/HANDOFF_CURRENT_WORK.md`, `CHECKPOINT.md`, `README.md`, `INDEX.md`,
  `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md`, `000_BANNON_PRIME_DIRECTIVE.md`,
  `AAA_ARCHITECTURE_TARGET.md`, `MUSE_MISSION_BRIEF.md`,
  `HEY_CLAUDE_READ_ME_FIRST.md`, `BANNON_CONTEXT.md`, `UNIFY.md`,
  `docs/GAME_SOUL_TOP100.md`, `docs/SURROUNDING_GAME.md`,
  `docs/AI_WORKING_CONTRACT.md`, `docs/FORGE_blueprint.md`, `docs/BANNON_SHOWS.md`,
  `docs/CREATION_SUITE.md`, `docs/GRAPPLING-SYSTEM.md`,
  `docs/controls_and_mechanics_spec.md`,
  `docs/design/THE-BASTARD-GOD-WITHIN-MODE-INTEGRATION.md`,
  `docs/production-bible/KIT_NAMES.md`, `RIG_REPAIR_PIPELINE.md`,
  `ENTRANCE_VIDEO_METHOD.md`, `Evolution_Tracker.md`, `NEW_ROSTER_CANDIDATES.md`,
  `HANDOFF.md`, `MUSE_AGENT_HANDOFF.md`, `HANDOFF_TO_CLAUDE_MERGE.md`,
  `BANNON_FULL_SYSTEM_REALITY_MATRIX.md`, `docs/hyperscaler_roadmap.md`,
  `docs/WORKING-METHOD.md`.
- Base records: `bannon-424-merge-prep.md`, `bannon-animations-live/RECORD.md`,
  `bannon-all-moves-all-games-100.md`, `bannon-424-finish-sync.md`,
  `bannon-424-merge-prep/merge-machine-route.md`, `bannon-HANDOFF-2K26-100-percent.md`,
  `bannon-2k26-choosable-inventory.md`, `bannon-audit-lane-c-*.md`,
  `bannon-arenas-audit.md`, `bannon-attributes-paybacks-precracked-100.md`.
- Owner words: playtest 2026-11-23 ~07:49 EST; architecture rule 2026-11-23
  (2K26 first, his mechanics on top); North Star order 2026-11-23 ~07:53 EST.
- Update noted after the lanes: Bucket C pushed 2026-11-23 ~08:15 EST
  (anim-live kit + GLB picks + restore list, head cc12d566).
