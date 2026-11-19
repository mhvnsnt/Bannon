# UE camera director + entrances — the 2K broadcast in Unreal (Lane A)

How the show looks and how the walk-outs run in the UE5.8 build: the
camera director (broadcast / entrance / replay / ramp-facing /
third-person) and the entrance runner (2K's order, five beats, skips,
2K26's interactive breakouts). Plain language throughout — Mars reads
these files.

Sources: the entrance evidence in main
(`docs/evidence/entrance_sequence_2026-11-19/RESEARCH_2K_ENTRANCE_FLOW.md`
— five beats, ring-in types, who waits where, per-entrance skipping, 2K26
interactivity, all SEARCH-VERIFIED with links); the web build's broadcast
(`BANNON_BROADCAST.shotFor` — the per-phase shot list); the Lyra
integration matrix (`BANNON_LYRA_FULL_INTEGRATION_MATRIX.md` — Camera =
ADAPT).

## 1. The camera director (`UBannonCameraDirector`, BannonCore)

The director does not replace the camera pieces that already exist — it
tells them what to do:

| Piece | What it does | The director's use of it |
|---|---|---|
| `ABannonCameraCraneController` | Bezier crane, stage to ring | Fires `TransitionCameraStageToRing` when the entrance reaches the Ring-In beat |
| `UBannonDirectorCamera` | Midpoint tracking, impact punch-in | `TriggerImpactPunchIn` passes straight through |
| `UBannonDynamicCamera` | Framing maths (where the camera stands so both fighters fit) | The broadcast mode asks it for the shot every tick |
| Lyra camera-mode stack | Penetration avoidance, mode blending | Sits underneath, per the matrix (ADAPT) |

**Modes** (2K's gameplay camera options, plus Replay):

- **Broadcast** (default, and the mobile default): the fixed hard-cam on
  the side of the ring, framed by the dynamic camera so both fighters
  stay in shot. One camera, no per-frame allocation, cheapest to render.
- **Entrance**: directed per-phase shots, following the walking wrestler
  — the same shot list as the web broadcast: Intro close, Stage wide from
  the ring, Ramp tracking, Apron from inside the ring, Ring low hero.
  Each shot is an offset + look-at + FOV, editable in the editor.
- **Replay**: slow motion (0.3× by default) + a slow orbit around the
  target, for 3 seconds by default. Leaving replay restores normal time.
- **RampFacing**: 2K's Ramp-Facing option — the same framing, shot from
  the entrance side.
- **ThirdPerson**: 2K25's player-controlled third-person camera —
  over-the-shoulder of the local player. The player rotates it with the
  right stick (that input lives on the player controller); the director
  holds the over-shoulder position.

**Wiring.** Attach the director to the GameMode (or a camera rig actor),
bind a camera actor with `BindCameraActor`, and point the player
controller at that camera actor (`SetViewTargetWithBlend` — the level
BP's job, not this component's). The director moves the bound camera
actor every tick, easing toward each new shot so cuts never snap. The
entrance system calls `SetEntrancePhase` on every beat change, and the
director switches shots.

## 2. The entrance asset (`UBannonEntranceAsset`, BannonEngine)

One saved entrance per wrestler, in 2K's five-beat shape. The original
`FSequenceNode` / `SequenceNodes` fields are untouched — older data keeps
working; the runner reads `Phases` first and falls back to the default
beat length when `Phases` is empty.

Each beat (`FEntrancePhase`) carries its motion montage + preset name,
its duration, up to two pyro cues, a light-show pattern, a screen
effect, a show/hide movie flag, and a nameplate time. The whole
entrance carries the music, the five movies (titantron, banner,
stage/ramp, apron/ringpost, barricade — as soft paths, so the schema
module stays free of the MediaAssets dependency), the light-show
patterns (2K's limit is five), the ring-in type, and the 2K26
interactive options.

**Ring-in types** (2K's list): steps + through the ropes, steps + apron
+ between the ropes, slide under the bottom rope, flip/vault over the
top rope, stall at the steps.

**2K26 interactivity.** `bAllowInteractiveBreakout` turns on the D-pad
breakouts (face taunt, heel taunt, stage pyro, turnbuckle fireworks),
and `FirstActionOptions` lists the first actions the player can pick
after the Ring beat (rush, pose, handshake, punch-off, chain wrestling).
`Validate()` reports plain-language problems: wrong phase count, a
phase over two pyro cues, more than five light patterns.

**Sample.** `unreal/Content/Bannon/Data/Entrance_Default.json` is Stone
Core's entrance in the five-beat shape (44 seconds: glass shatter,
slow walk, through the ropes, beer-bash turnbuckle pose). It maps 1:1
to the asset's properties — the fields are the same names.

## 3. The entrance runner (`UBannonEntranceSystem`, BannonCore)

The old system only logged. It now runs the show, in 2K's order:

1. **The queue.** `RunEntrances` takes the order, challenger first. The
   runner plays it in order and does not re-sort.
2. **One man at a time.** Each entrance runs its five beats on the
   phase clock (timed from the asset). Pyro cues fire at their offsets,
   the nameplate appears at its time, and every phase change fires
   `OnEntrancePhaseChanged` (the camera director listens).
3. **The finished man waits in the ring**, visible, on his side
   (`OnEntrantWaitingInRing`). The next man waits behind the curtain,
   zone FLOOR (`OnEntrantBehindCurtain`).
4. **One bell** after the last man is in (`OnBellRung`, then
   `OnAllEntrancesFinished`).
5. **Skipping is per entrance** (`SkipCurrentEntrance` — that man goes
   straight to waiting in the ring, the next one still walks out), and
   `SkipAllEntrances` is 2K's "Entrance Off" (everyone goes straight to
   the ring, then the bell).
6. **Breakouts and first actions.** `TriggerBreakout` fires the 2K26
   D-pad breakout (pyro breakouts also fire the pyro cue);
   `PickFirstAction` records the first action during the Ring beat, and
   the match reads it back with `GetPickedFirstAction`.
7. **Interruptions** still work the old way: `InterruptEntrance`
   switches the match state machine to Entrance Brawl, and now also
   sets the runner state to Interrupted and fires
   `OnEntranceInterrupted`.

**What the runner does NOT own** (other systems listen to its
delegates): the fighter's feet (the fighter BP walks the ramp), the
pyro (a pyro system listens for `OnPyroCue`), the music and movies
(the audio/media systems listen for `OnEntranceStarted` and read them
off the asset), the bell sound (the audio system listens for
`OnBellRung`), the cameras (the director listens for
`OnEntrancePhaseChanged`).

## Verification state

`STRUCTURALLY_VERIFIED`. The director follows the existing camera
pieces' APIs (crane transition, director punch-in, dynamic framing);
the runner's order matches the SEARCH-VERIFIED 2K evidence in main;
the sample entrance passes the asset's own `Validate()` rules (5
phases, ≤2 pyro per phase, 3 light patterns). Nothing has been
compiled and no entrance has been watched — the first UE machine run
proves the shots frame and the clock advances.
