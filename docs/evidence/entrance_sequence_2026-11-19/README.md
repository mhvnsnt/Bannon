# Entrance sequence: what the game actually did, and the fix (2026-11-19)

Owner (verbatim): "during the character select, they be making their entrance and doing their thing, and
then when you start the game, like, it, like, kinda skips the entrances or does them wrong. ... You have to
look and play the game and test it and see what I'm talking about."

## How it was tested
I played the real web build, `BANNON_v150.html`, headless through `tools/harness/harness_lib.cjs` (system
Chrome 156 with ANGLE/SwiftShader WebGL). The run was boot → FIGHT → the real character select (default
BANNON vs VIPER, Player vs CPU) → the real FIGHT ▶ button → through the opening bell. The tool is
`tools/harness/entrance_flow.cjs` (new), and it ran two scenarios:
- **normal**: wait on the select screen 14 s (the preview walk finishes), then press FIGHT.
- **early** (`SELECT_SEC=3`): press FIGHT 3 s into select, while the preview walk is still going, the way a
  player who already knows his pick does.

"Before" is the PR #95 branch (`fix/zone-height-mismatch-walkout`, d718793). "After" is this branch, same
harness and same settings. State was sampled in-page every 150 ms (`sampler_*.json.gz`), and screenshots
were taken through CDP. The headless renderer runs at roughly 1 fps, so the clips are slideshows (2 fps)
and the timings are slow-device timings.

| file | what |
|---|---|
| `plot_before.png` / `plot_after.png` | normal scenario: each wrestler's z (stage −10.7 → ring 0) and x over time, held/invisible marks, bell lines |
| `plot_before_early.png` / `plot_after_early.png` | early-FIGHT scenario |
| `sheet_*.jpg` | every captured frame with each wrestler's phase/zone/position printed under it |
| `clip_*.mp4` | the same frames as a 2 fps clip |
| `summary_*.txt` | event log from the sampler: phase changes, JUMP (>1.2 m between samples), OVERLAP (<0.35 m) |

## What happened BEFORE (measured, `summary_before*.txt`)
**On the character select screen**
1. Opening select fires a real ramp walk for P1. spawnPreview() calls startFight(), and the
   `BANNON_WALKOUT` startFight wrapper ran `run()` 500 ms later without checking `__PREVIEW_BUILD`. That is
   the "making their entrance during character select" he sees. Only P1 walks; P2 just stands in the ring.
2. The preview put a **TAP TO SKIP** chip over the select menu and finished with **"RING THE BELL"**
   while you were still picking (`sheet_before.jpg` 0001–0005, summary t=22.4).
3. The preview rolled a random INTRO/STAGE/RING clip set (`composeFor`), and the match rolled a new
   one. The match entrance was never the one the preview showed.

**Normal start (FIGHT after the preview finished)**
4. BANNON (still to walk) was "held" at the stage but left in **zone RING**. The ring clamp and the ropes
   dragged him to the near ropes: z −10.7 → −2.16 in under a second (summary t=29.1).
5. VIPER walked down and **passed through him** at the ropes: OVERLAP d=0.11 at t=38.2.
6. When BANNON's turn came, VIPER, who had already made his entrance, was pulled **back out of the
   ring, made invisible**, put at the stage, and then dragged to the near ropes the same way (t=39.2–39.8).
7. **BANNON's entrance was cut off 1.6 s in.** VIPER's 12 s walkout ceiling timer was still pending and
   finished whichever walk was active, so BANNON teleported from the top of the ramp straight into the
   ring: `JUMP BANNON (0,-10.27)->(3.09,-0.7)` at t=40.8. This is the "skips the entrances".
8. Both men were released onto the **same spot** (−0.7, −0.7), because every single-man run passed lane −1.
   The body-separation pass then flung them to opposite ropes (x ±3.09).

**Early start (FIGHT while the preview walk was running), `plot_before_early.png`**
9. The preview walk still held the walkout's one `active` slot, so the director's `W.run(VIPER)` was
   refused. **VIPER never made an entrance.** He stood at his spawn spot while his 15 s timer ran out.
10. Meanwhile BANNON stood held, but **visible**, at the near ropes (`sheet_before_early.jpg` 0001–0003),
    and **"RING THE BELL" was announced at +6 s with nobody having entered**.
11. At +16.5 s BANNON finally walked, VIPER was yanked out of the ring and hidden (red ×), and the bell was
    announced a second time.

## What should happen (2K order, see `RESEARCH_2K_ENTRANCE_FLOW.md`)
The challenger comes out first (Intro → Stage → Ramp → Ring-In → Ring), gets in, and **waits in the ring,
visible, on his side**. The second man is not on screen until his music hits, then makes the same five-beat
entrance. Then one "RING THE BELL". Skip skips the current man; SKIP ENTRANCES skips them all. The
preview shows the same entrance the match plays.

## What happens AFTER (`summary_after*.txt`, `plot_after*.png`)
- **Select screen**: the preview still walks P1 down the ramp, using the same composition the match will
  use. It shows no TAP TO SKIP chip and announces no bell, and it ends with him on his side (−1.5, 0).
- **Normal start**: VIPER walks (+0.4 s) while BANNON waits behind the curtain (z −13.2, zone FLOOR, never
  dragged). VIPER climbs in and walks to his side (1.5, 0) and **stays there, visible, in the ring** while
  BANNON makes his full entrance. Then there is **one "RING THE BELL"** after the last man (+24 s).
- **Early start**: the preview is pre-empted quietly at FIGHT. VIPER walks (+0.8 → +9.5 s) and BANNON
  walks (+10 → +18.9 s), the bell rings once, and FIGHT follows. There are zero OVERLAP events and no
  invisible man in the ring.
- The only JUMP lines left in the after summaries are the intended ones: the man going behind the curtain
  at FIGHT, BANNON stepping from behind the curtain onto the stage when his music hits, sampler gaps on
  the ramp at ~1 fps, and one 12 s-ceiling snap in the slow headless run (see "left open").

## Left open (not fixed here, measured or observed)
- **Wall-clock 12 s ceiling at very low fps.** In the slow headless run (~1 fps) the per-man 12 s ceiling
  still ends a walk during its RING phase and snaps him the last ~2 m to his spot. On a real phone at
  normal frame rates the walk finishes in ~5 s. The ceiling is a safety check, so it was left as it is.
- **Entrance camera.** `BANNON_BROADCAST.shotFor` is followed only partially (the shot blends per frame
  at `dt*speed`). The APRON and RING shots sit low behind the ropes, and the waiting man is rarely in
  frame. A 2K-style reverse shot of the opponent waiting in the ring is a follow-up.
- **"REF BUMP" announcements during the entrance** come from another system before the bell. Not touched.
- **Music.** Headless has no audio capture, so whether the entrance theme plays was not verified (UNKNOWN).
- The 14% "AMBUSH ON THE RAMP" run-in still fires during entrances on purpose (2K has entrance run-ins too).
