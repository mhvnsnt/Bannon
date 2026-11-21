# FEEL-VIDEO lane — handoff (BANNON_GAMEFEEL, PR #151)

Capture-only lane: video proof of the game-feel brick working in the LIVE
deployed game (http://132.145.194.139/bannon/BANNON_v150.html). No repo
changes, no deploy changes. Matchup in all videos: **VIPER (P1, driven) vs
BANNON (P2 CPU)**. Phone viewport 390×844, touch, Playwright video (VP8).

## The headline (watch these first)

- **`feel-on_reel.webm`** — the feel-ON reel (17 s, trimmed from the v5
  capture): the finisher-KO slow-mo at ring center (3.4 s), then a Gore
  hit-stop + trauma shake (13.8 s).
- **`feel-on_big-hits.webm`** — the biggest freezes (10 s, v3 capture):
  two Gores at 7.45f / 7.75f with trauma 0.94.
- **`feel-off_reel.webm`** — the same matchup with the brick's shake
  disabled (`BANNON_GAMEFEEL.enabled=false`): hit-stop and slow-mo still
  fire (see "Contrast" below); only the trauma shake is gone.
- **`feel-on_slowmo-replay.webm`** — the finisher-KO slow-mo moment,
  replayed at 0.25× so the 0.2 s game-time slow-mo is watchable.
  (Filename says what it is; the reel itself is unaltered game footage.)

## Feel moments (exact timestamps, verified frame by frame)

All videos are VIPER (P1, driven) vs BANNON (P2 CPU) on the live deploy.
Reel timestamps are seconds into that reel file; full-video timestamps are
seconds into the matching `_full.webm`. Every timestamp below was checked
against an extracted frame showing the logged event.

### `feel-on_reel.webm` — 17.0 s (the main reel; source: v5 capture)

| reel time | full time | moment | engine evidence |
|---|---|---|---|
| 3.3 s | 44.28 s | VENOM STRIKE lands (VIPER's finisher) | triggerLaw finisher, dmg 131, 9.275f |
| 3.4 s | 44.34 s | **KO** — BANNON's hp hits 0 | triggerLaw finisher+ko, 12f (capped) |
| 3.4–4.3 s | 44.38–45.33 s | **SLOW-MO** (~1 s near-total stillness) | slowMoT 0.2 s game-time; trauma 0.85 |
| 13.8 s | 54.81 s | Gore — hit-stop + trauma shake | triggerLaw dmg 134, 5.35f, trauma 0.58; BANNON knocked down |

### `feel-on_big-hits.webm` — 10.0 s (the biggest freezes; source: v3 capture)

| reel time | full time | moment | engine evidence |
|---|---|---|---|
| 1.7 s | 41.73 s | Gore — hit-stop + trauma shake | triggerLaw dmg 218, 7.45f, trauma 0.94 |
| 7.7 s | 47.74 s | Gore — hit-stop + trauma shake | triggerLaw dmg 230, 7.75f, trauma 0.94 |

### `feel-off_reel.webm` — 19.0 s (shake disabled; source: v2 OFF capture)

| reel time | full time | moment | engine evidence |
|---|---|---|---|
| 2.6 s | 39.63 s | Gore — hit-stop, NO trauma (shake off) | triggerLaw dmg 218, 7.45f; trauma stays 0 |
| 7.8 s | 44.78 s | Gore — hit-stop, NO trauma (shake off) | triggerLaw dmg 193, 6.825f; trauma stays 0 |
| 15.1–16.2 s | 52.15–53.15 s | **SLOW-MO still fires** (not gated by `enabled`) | triggerLaw finisher+ko, 12f; slowMoT 0.2 s |

### `feel-on_slowmo-replay.webm` — 8.8 s (the v5 KO moment at 0.25×)

Source window 43.8–46.0 s of `feel-on_full.webm`, slowed 4×. The slow-mo
itself spans 2.3–6.1 s into the replay. Filename says what it is; the
footage is unaltered game output, only played back slower.

### Full captures (untrimmed, for reference)

- `feel-on_full.webm` (83.5 s, v5): slow-mo 44.38–45.33; Gore 54.81;
  a blocked Gore (0.04 s block freeze, no law) at 51.7.
- `feel-off_full.webm` (81.6 s, v2 OFF): Gores 39.63, 44.78; slow-mo
  52.15–53.15; extra law hits at 57.49 (5.125f) and 60.85 (PISTON JAB, 3.775f).
- `feel-on_big-hits_full.webm` (98.0 s, v3): Gores 41.73, 47.74 (the
  finisher attempts in this capture all failed — see failure #4).

## What the video shows (look-check, verified frame by frame)

- **Hit-stop READS.** Frame pairs across a Gore impact (e.g. 37.7 s vs
  38.0 s in the v2 ON capture) are nearly identical — the fighters hold
  still for ~0.5 s of real video while the camera keeps shaking. That is
  the law's 6–8 frame freeze, stretched by the slow capture frame rate
  (see "Capture conditions").
- **Trauma shake READS** as whole-frame jitter during and after each heavy
  hit (trauma peaks 0.94–0.96, near the 1.0 max). It is smooth drift, not
  the old white-noise jitter — the difference vs the OFF video is subtle
  at this frame rate but the ON shake visibly eases out over ~1–4 s while
  the OFF shake snaps randomly per frame.
- **Slow-mo READS** as a ~1 s near-total stillness right after the
  finisher lands: the KO'd fighter stays down, the standing fighter stays
  put, nothing moves for ~1 s of video. Frame pairs 0.9 s apart inside the
  window are nearly identical. The 0.25× replay makes it unmissable.
- **Rope-tangle regression IS visible** in these videos: a rope hangs
  diagonally across the ring in the fight frames (e.g. the OFF slow-mo
  frames). PR #159 fixes it but is not deployed yet. Noted, not fixed,
  per lane instructions.

## Contrast: was a feel-OFF video possible? PARTIALLY — read this

There is **no full kill-switch** for the brick. What the flags do:

- `BANNON_GAMEFEEL.enabled=false` — restores the LEGACY white-noise
  camera shake only. The hit-stop law and the finisher-KO slow-mo are NOT
  gated by `enabled` and keep firing (proven in the OFF capture:
  triggerLaw still routes, slow-mo still fired on the finisher-KO, but
  zero trauma events — trauma stays 0 because `sample()` is never called).
- `window.GAMEFEEL_DI06=false` — disables only the DI-06 throw-arc
  resistance wrapper (slams). Irrelevant to these strike-heavy captures;
  left ON in both videos.

So the OFF video is a **shake-only contrast**: same hits, same freezes,
same slow-mo — the difference is smooth trauma shake vs legacy white-noise
shake. That is the honest contrast the brick supports; no engine change
was made to add a fuller switch.

## Capture conditions (why the video looks the way it does)

- The game runs under SwiftShader (software WebGL) at **~2–4 fps early,
  rising to ~30 fps** late in a run as models/shaders settle. Game time
  runs at ~0.15–0.55× real time (dt clamped to 0.05 s/frame). So a 0.11 s
  game-time hit-stop reads as ~0.5 s of frozen video, and the 0.2 s
  game-time slow-mo reads as ~1 s. The feel is real engine behaviour;
  the capture frame rate stretches it in time. On Mars's phone at full
  frame rate the same moments play at full speed.
- The broadcast fight camera is a WIDE shot in portrait: the fighters are
  small in frame. The freeze and the shake still read because they are
  frame-wide effects. A closer camera (e.g. a narrower `__baseFov`) would
  make individual hits read bigger — suggested follow-up, not done here
  (this lane films the game as it plays on a phone).
- The camera follows the action's midpoint; near the ropes it can end up
  behind an arena pillar (this ruined the framing of the first ON slow-mo
  — see "What failed"). Later captures keep the scripted action at ring
  center.

## How the moments were driven (staging, disclosed)

- **Gores / heavy strikes:** fired through the game's own
  `fighter.startAttack(move)` with the move spec the G9 gate used
  (Gore, power 88). The hits, damage, hit-stop and shake are all real
  engine behaviour; only the timing/positioning is scripted.
- **Finisher-KO slow-mo:** VIPER's own finisher VENOM STRIKE, fired via
  `startAttack` with BANNON's hp held at 1 (a 50 ms pin, never
  resurrecting — it only sets hp while hp > 0), BANNON's stamina held
  at 0 so the CPU cannot start an attack mid-finisher, and reversals
  blocked (`_revCd`/`_revLock`). The KO, the `triggerLaw({finisher:true,
  ko:true})` call and the slow-mo are real engine behaviour; the setup
  only creates the conditions (a natural finisher-KO needs ~45 landed
  heavy hits at these hp scales and did not occur in any organic match).
- **Entrances:** skipped via the game's own SKIP ENTRANCES chip; the
  capture waits for the walkout camera (`window.__camShot`) to clear
  before filming, so the video shows the broadcast fight camera.
- No game files, deploy, or engine code were modified. All staging was
  done through the page's own console-accessible state during capture.

## What failed, with the exact cause

1. **v1 capture filmed the entrance camera, not the fight** — the script
   clicked SKIP but never waited for the walkout to finish, so the whole
   video shows `__camShot` directed entrance shots (crowd in front,
   wrestlers tiny). Fixed in v2 by waiting for the chip to disappear AND
   `__camShot` to clear (settles ~13–15 s after SKIP).
2. **v1 finisher-KO failed (both attempts)** — (a) the first VENOM STRIKE
   whiffed (BANNON was mid-attack and moving); (b) the retry was
   REVERSED by BANNON (the 0.07 s freeze in the log is the engine's
   reversal freeze, not the law); (c) BANNON's hp restored from 1 to
   ~4000 within seconds — the engine has an hp-restore mechanic (exact
   source unidentified; ~600 hp/s real-time; the round system is
   infinite-time so it is not `nextRound`). Fixed in v2+ with the hp pin
   and reversal block.
3. **v2 ON slow-mo framed behind a pillar** — the finisher landed at the
   right ropes (x ≈ 2.5) after attempt 1 whiffed and BANNON walked right;
   the broadcast camera followed and ended up behind an arena pillar
   (frames go grey-wall by ~1.5 s after the KO). The slow-mo itself is
   visible but poorly framed. Fixed in v3/v4 by centering the action.
4. **v3 finisher never landed (all 3 attempts)** — VIPER stayed in
   'attack' state for 24 s and each 8 s retry re-fired `startAttack`,
   resetting `attackPhase` to 0 (the player zero-gate always accepts),
   so the strike never reached its hit point. Fixed in v4: fire once,
   poll up to 25 s, re-fire only when the attacker is idle.
5. **Probe run (first attempt) saw zero triggerLaw calls** — the Gore was
   blocked by the CPU (the 0.02 s freeze sampled was the 0.04 s block
   freeze mid-decay) and no other clean hit landed in 60 s. Diagnostic,
   not a game defect: later runs prove the law routes on every clean hit.
6. **Direct `applyDamage()` call from the console throws** a Rapier
   (Rust/WASM) aliasing error — `recursive use of an object detected
   which would lead to unsafe aliasing in rust`. Only the direct console
   call does this; in-game damage paths are unaffected. Avoided by
   driving hits through `startAttack` only.
7. **Post-KO flow (observation, not a failure of this lane):** after a
   KO, the match does NOT end — both fighters come back around 55% hp
   and the fight continues (gameState stays 'fight'). The KO'd fighter
   revives from 0 hp within seconds. Worth a look by the gameplay lane;
   it does not affect the slow-mo proof (the slow-mo fires on the KO).
8. **v4 finisher hit but did NOT KO (vicHp stayed 1)** — a stale-timeout
   bug in MY script: attempt 1's 25 s pin auto-clear fired 0.2 s after
   attempt 2 created its pin and killed it, so the hp restore rebuilt
   ~188 hp before the hit landed (VENOM STRIKE dealt 188 damage,
   vicHp 1, ko:false). Attempt 2 also froze at attackPhase 0.45 for
   25+ s while BANNON was mid-attack (SHOVEL HOOK). Fixed in v5:
   generation-guarded pin (the auto-clear only clears the pin it
   created) plus a stamina pin at 0 so the CPU cannot attack
   mid-finisher. v5's finisher landed first attempt, KO at 44.34 s.
9. **Slow-mo replay needed local ffmpeg** — Playwright's bundled ffmpeg
   on the VM is a minimal build (only pad/crop/scale filters; no
   `setpts`), so the 0.25× replay was built locally with full ffmpeg
   8.1.2 after downloading the v5 full capture. (First local attempt
   produced a 2.2 s file because `-t` as an output option limits the
   OUTPUT duration; fixed by putting `-t` on the input side.)

## Files

(under `~/workspace/bannon-upgrade-feelvideo/`)

- `evidence/feel-on_reel.webm` — feel-ON reel, 17.0 s, 1.9 MB (v5).
- `evidence/feel-on_big-hits.webm` — biggest freezes, 10.0 s, 0.7 MB (v3).
- `evidence/feel-off_reel.webm` — feel-OFF (shake-only) reel, 19.0 s,
  2.2 MB (v2).
- `evidence/feel-on_slowmo-replay.webm` — slow-mo moment at 0.25×,
  8.8 s, 1.0 MB (v5 window 43.8–46.0 s).
- `evidence/feel-on_full.webm` — full raw ON capture, 83.5 s, 8.2 MB (v5).
- `evidence/feel-off_full.webm` — full raw OFF capture, 81.6 s, 8.6 MB (v2).
- `evidence/feel-on_big-hits_full.webm` — full raw v3 capture, 98.0 s,
  5.8 MB.
- `evidence/feel-on_events.json`, `evidence/feel-off_events.json`,
  `evidence/feel-on_big-hits_events.json` — the instrumented event logs
  (triggerLaw / slow-mo / trauma with video-relative timestamps).
  Total evidence dir: ~28 MB.
- `feel_capture.cjs`, `feel_capture2.cjs`, `feel_capture3.cjs`,
  `feel_capture4.cjs`, `feel_capture5.cjs` — the capture scripts
  (v5 is the final one, the one that worked).
- `probe_fps.cjs`, `diag.cjs` — the fps probe + the triggerLaw diagnostic.
- `frames_on/`, `frames_on2/`, `frames_off2/`, `frames_on3/`,
  `frames_on5/`, `verify/` — verification frames extracted from the
  videos (intermediate, not deliverables).
- VM copies of everything remain at `/home/ubuntu/bannon-feelvideo/`
  (`deliver/` holds the same deliverables; per-run dirs hold the raw
  captures, logs, and JSONs).
