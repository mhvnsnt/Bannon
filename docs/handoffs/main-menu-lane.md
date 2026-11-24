# Handoff — Main-menu lane

Owner order (2026-11-23 ~10:53 EST): get everything landed, nothing held hostage.
Plain words. Owner spec 2026-11-23 08:17–08:18 EST: the main menu is a live,
controllable, customizable match behind the menu — his design, past what 2K does.

## What this lane did
- Proved the game behind the reference is **WWE 2K23** (Cena cover all three
  editions, "Even Stronger", March 17, 2023; 2K20 = Reigns/Lynch, 2K22 = Mysterio,
  2K24 = Cody Rhodes).
- **Correction:** what is actually behind the 2K23 main menu is **rotating
  Superstars' entrance videos (Titantrons)** behind the tile grid — not a live
  controllable arena. There is NO pause-style move between a live scene and the
  menu in 2K23; the closest real things are the in-match pause menu and the
  match-setup screen over a rendered arena (NXT). The owner's "practice" memory
  is the Performance Center tutorial (separate mode). His description is three
  real things merged: entrance videos + Performance Center + match-setup arena.
- **What Bannon copies:** tile home over a live arena scene, the feel, fast entry,
  pause-style interaction (menu panel over the live scene, toggle back and forth,
  FIGHT NOW drops the menu and starts the match from the resident set),
  entrance-video feel as an option on menu entry.
- **What Bannon invents (owner's design, beyond 2K23 — stated honestly, not
  claimed as a 2K feature):** the controllable, customizable live match behind
  the menu: two fighters in the live menu; play as a live match OR practice match;
  replace either fighter; auto-swap sometimes; pick two favorites who always show
  up; multi-man match option; default setting for match type + who pops up first;
  random setting; pick the ARENA too; full freedom to set up your home screen /
  main menu — saved as a `liveMenu` section in device-persisted saved settings
  (matchType, fighterA, fighterB, favorites[2], mode, autoSwap + interval, random,
  arena, wrestlerCount), defaults Normal 1v1, Toxin vs Locomotive, default arena,
  live mode, auto-swap off, random off; lands with the SETTINGS brick.
- Phone cost per option: pair ~109k tris (under ~154k budget), triple threat ~127k,
  fatal 4-way ~145k (tight), 5-man ~163k and 6-man ~181k (both OVER — need a
  lighter arena or wrestler detail levels), practice mode ~88k. The picker must
  enforce the budget: each arena's simplified cost (~30k baseline) measured at
  build time and shown; over-budget picks must offer to drop crowd billboards or
  detail levels before saving.
- Menu design proper: 2K26 48-tile grid in four groups (HOME 7, CREATE 11, EXTRAS
  12, ONLINE 4) with every tile opening Bannon's own thing; the catalogue names
  only 34 of 48 tiles — **14 slots held reserved/unnamed** (most likely Universe);
  the real menu screen file `SmartMenu_Screens.jsfb` (39,560 B) is catalogued only,
  never extracted, VM-only. On a phone: two-column grid as a panel over the arena
  so fight controls are never covered. Bannon-only items (8×7 layout picker,
  Arcade tile) stay separate on top.
- Why it kills the load: today FIGHT is a cold load (first bind 62.9 s, shaders at
  the bell, 240 clip fetches/30 s, 1,023.6 MB roster preload); with the live menu
  the arena, both wrestlers, and base clips are resident — match entry <5 s with
  the on-screen pair, <10 s with a swapped opponent, cold boot to first input <30 s.
  Menu resident set ~109k tris ONLY after geometry fixes (today's un-fixed set ~635k).
  First build: HOME tile grid over the live menu arena with Play working end to end.

## What is landed vs what is still workspace-only
- Workspace records: `~/workspace/bannon-main-menu-2k.md` + evidence at
  `~/workspace/bannon-main-menu-2k/evidence-2026-11-23.md` — staged as docs by the
  land-everything sweep. The menu itself is built by the SETTINGS brick + live-menu
  implementation, which are NOT built yet — they are next-step work, not staged code.
- The real 2K23 menu files are NOT in hand (see the 2K23 pull lane — they live
  inside a 2K23 install's `.cak` files; owner decision owed on the Steam-install
  question).

## Next step
Build the first cut: HOME tile grid over the live menu arena with Play working end
to end, resident set within the tri budget, then the `liveMenu` settings section.

## Owner rules that apply
- His design goes past 2K23 — say honestly what is copied from 2K and what is his
  invention. Never claim a 2K feature that does not exist.
- Fast entry is the point: the menu must make the game load faster, not slower.
- Phone first: two-column grid as a panel, fight controls never covered.
