# Showcase match — test report (TOXIN vs LOCOMOTIVE)

Playwright capture on the v3 deploy (`/var/www/bannon-v3/`, web-upgrade
HEAD `2765971` + these 5 bricks), phone conditions: 412×915, isMobile,
touch, Slow 4G (375 KB/s, 100 ms latency), CPU 2×, SwiftShader.
Two runs, 2026-11-21 ~20:00–21:45 EST. Videos are silent (no sound in
the game yet).

## What passed

- **All 5 bricks load.** `BANNON_PERF_BOOT`, `BANNON_PERF_MATCH`,
  `BANNON_PERF_FRAME`, `BANNON_FACEPAINT` v2.0.0, `BANNON_SHOWCASE_MATCH`
  v1.0.0 all present with their full APIs.
- **Menu button.** `SHOWCASE · TOXIN vs LOCOMOTIVE` renders in the main
  menu (below the fold — the menu scrolls; the button is at y≈1506 on a
  915 px viewport).
- **Preflight fails closed.** Before the Locomotive scaffold, preflight
  reports TOXIN → `sting_havoc89.glb` and LOCOMOTIVE → null, `ok: false`.
  After the runtime scaffold injection (test-only, NOT in this PR),
  preflight is `ok: true`.
- **play() books the match.** Arena BUC, ring `2k/led-apron`, crowd `2k`,
  camera broadcast, run-ins off. Both finish hooks install
  (`fall: true, sub: true`). Movesets: no registry entry for either
  fighter — the showcase plays on legacy clips (see limits).
- **Entrances.** Both men walk: Locomotive's tron card first, then
  Toxin's — the walkout already covers P2, so `playP2Entrance` stays
  off (firing a second entrance would double it). Bell 17.6 s after
  play() (run 2) / 32 s (run 3).
- **Real models.** Both fighters load as real GLBs — TOXIN
  `sting_havoc89.glb` (15 skinned meshes, 15/15 visible), LOCOMOTIVE
  `locomotive_albert_1999.glb` (20 skinned, 20/20 visible) — no
  procedural fallback once loaded. They take ~2 min to stream in under
  Slow 4G; the entrance plays on the procedural placeholder meanwhile.
- **Paint wear (contact-driven, Mars's ruling).** Verified live:
  wear 0.074 → 0.649 after 10 head hits, 0.0575 per hit — exactly the
  designed increments. Posed `setWear(1)` holds. NOTE: `setWear(f, 1)`
  is sticky — releasing the hold leaves wear at the held value; the
  contact path is unaffected. Visual wear was not eye-checked at match
  camera distance (the broadcast camera never frames the face).
- **Pin declare (the pinfall-bug fix).** `_fall` → `declareFinish` →
  `declareWinner`: TOXIN def. LOCOMOTIVE by PIN, `finished: true`,
  correct method/winner.
- **Tapout declare.** `_v77StartSubmission` + hp drop ≥ 50 with the
  meter closed → the poll declares: TOXIN def. LOCOMOTIVE by
  SUBMISSION. The meter closed on its own within ~6 s; the hp drop was
  applied by console (the live submission tick's own damage was not
  observed — see the freeze below).
- **Winner screen.** After a declare, the game reaches `gs: 'winner'`
  and shows `TOXIN WINS` with REMATCH / MAIN MENU. The brick tears
  itself down (`active: false`).

## What failed (pre-existing engine defects, NOT this PR)

- **The match does not play.** 11.5 s after the bell, Rapier starts
  throwing `recursive use of an object detected which would lead to
  unsafe aliasing in rust` (16,536 occurrences in run 2) and later
  `memory access out of bounds` (701). At the same moment
  `Fighter.update` stops being called entirely (frozen at 5,312 calls):
  both fighters freeze mid-pose, hp never changes, no clips play, no
  movement for 150+ s. The render loop keeps drawing the frozen scene
  at 50–55 fps — that number is render fps of a static scene, not
  gameplay fps. Run 3 (no fighter-vs-fighter contact) had ZERO Rapier
  errors, confirming the fault triggers on physics contact. Owned by
  the physics work (#273 / movement-fix lane).
- **The full pin flow never completes.** `startPin` enters the pin
  states (`pinCover` / `pinnedDown`) but the 3-count never advances in
  180 s — the count needs the simulation that is frozen (same defect).
  The declare half of the fix is verified (above); the count half
  needs the physics fix first.
- **Back-to-back replay does not work.** A second `play()` after a
  finish books cleanly (`ok: true`) but never rings the bell in 180 s.
  The showcase is one-shot per page load until the brick routes
  through the engine's rematch path (or the page is reloaded).
- **Broadcast camera never frames the fighters.** The fight footage
  shows a mostly empty ring; the fighters sit at the frame edge or out
  of frame. (The #287 port's "camera clear" fixes postdate this
  deploy's base.)
- **Move clips missing from the deploy.** 42 404s for legacy move
  clips (`.json.jgz`) and `BANNON_mocap_full_data.json` — the v3 tree
  is a copy of the v2 tree, which predates the moves landing. The
  fighters' movesets reference clips that are not served.
- **Menu overlays bleed into the fight.** CREATE-A-SHOW /
  CREATE-A-ARENA buttons stay visible over the fight and the winner
  screen. Pre-existing UI bug.

## Honest numbers

| | run 2 | run 3 |
|---|---|---|
| Boot to menu | 73.3 s | 51.8 s |
| Play → bell | 17.6 s | 32.0 s |
| Fight fps (rig, frozen scene) | 50.9–55.1 | — |
| Rapier page errors | 17,237 | 0 (no contact) |
| Pin declare | via `_fall` ✓ | — |
| Tapout declare | not attempted | live via poll ✓ |
| Winner screen | not reached in time | `TOXIN WINS` ✓ |

## Limits of this test

- LOCOMOTIVE's model is a **runtime test scaffold**: #269 has not
  merged, so the harness injects the `CHAR_MODEL_DEFAULTS.LOCOMOTIVE`
  row from the console before `play()`. The video shows a real
  Toxin-vs-Locomotive match; the PR itself contains no Locomotive
  files and no scaffold.
- Neither fighter has 2K26 moveset data — the showcase plays on
  legacy clips until the AnimIT mapping lands.
- The perfection lanes (Toxin / Locomotive model polish) have not
  delivered; the models shown are the #252 / #269 versions.
- Video is silent. The run-2 video ends before the pin declare (the
  recording stopped ~5 s short); the run-3 video carries the
  submission finish + winner screen.

## Evidence

- `evidence/showcase_toxin_locomotive.webm` (16 MB, 7:12) — run 2:
  boot, menu, entrances, bell, frozen fight, paint test, pin setup.
- `evidence_finish/showcase_finishes.webm` (23.6 MB, 5:07) — run 3:
  submission finish + `TOXIN WINS` winner screen, second-match
  no-bell.
- `evidence/showcase_report.json` (run 2 probes + 17,237 page errors),
  `evidence_finish/finish_report.json` (run 3).
- Screenshots: `evidence/01_menu.png`, `04_entrance_10s.png`,
  `07_bell.png`, `08/09/10_fight_*.png`, `11/12_paint_*.png`,
  `13_pin_result.png`, `evidence_finish/f1_winner_sub.png`.
