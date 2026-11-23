# Bannon — Main Menu, the 2K23 way (live menu, play from the menu)

Date: 2026-11-23. Coordinator synthesis of three lanes; lane records in
`~/workspace/bannon-main-menu-2k/` (`identify-game.md`, `load-benefit.md`,
`menu-design.md`).

Owner's ask (2026-11-23): the main menu should be like that one 2K game —
2K22 or 2K24, or 2K20, the one with John Cena on the cover — where you could
play the game from the main menu, practice and be in the menu at the same
time. He wants Bannon's main menu set up like that because it would help
beat the loading speeds and load times of getting into matches. Build it
from that game's actual code/files, mixed with all the 2K26 code/files,
mixed with all of Bannon's stuff and all of Bannon's menus, in the UI/menu
layout those actual 2K games have.

## 1. The game is WWE 2K23 — with one honest correction

**John Cena is the cover star of WWE 2K23** ("Even Stronger", released
March 17, 2023, all three editions) — confirmed from 2K's own announcement.
The owner's other guesses are ruled out: 2K20 is Roman Reigns and Becky
Lynch, 2K22 is Rey Mysterio, 2K24 is Cody Rhodes.

**The correction:** no source supports a live match actually playing behind
the menu, or jumping into play/practice with no load screen, in 2K23 or
any of the others. What 2K23 really does:

- A tile home — six mode tiles (Play, Showcase, Universe, MyGM, MyFACTION,
  MyRISE) — with wrestlers' entrance videos playing in the background
  instead of a still image.
- Still a brief black load before match setup — but 2K23 loads far faster
  than 2K22, and you can be in a match a couple of seconds from the menu.
- Practice exists as a separate Performance Center tutorial mode, not
  inside the menu.

So the owner is most likely remembering 2K23's *feel* — moving video-backed
menu, fast entry into Play — and the build target is that feel, made real:
**tile home over a live arena backdrop, Play and Practice one tap away with
the match already loaded behind it.** Bannon goes one step further than
2K23 itself: the backdrop is not a video, it is the actual live arena with
two wrestlers in it, and the player can move and practice while the menu is
up.

### What we hold — and what we don't

- **2K23: nothing as files.** Not torn down. Showcase not in hand, only
  scattered mentions in records + one 2K23 attire (Hawk). The 2K23 names in
  our records are legacy project names inside the 2K26 catalog. 2K22–25
  Showcase files NOT in hand; UI screen-file extraction 1/83 parsed.
  No public ready-made fully-decrypted 2K23 dump exists — the community
  route is SmackTalks.org (PAC injection, ARC Tool, pofo files, individual
  mods), not a full teardown. Deep 2K23 files come from the owner's own
  install + the same CAK tooling as 2K26 (Aurora, Windows machine).
  Owner owns the games.
- **2K26: this is the build source.** 52,119 files mapped; UI catalog of
  8,073 paths / 83 screens; main menu is 48 tiles (`MM_Tile_*`); our own
  31-of-48 tile map and `K2MainMenu.tsx` (PR #170, merged, not appended).
  **But the real menu screen file `SmartMenu_Screens.jsfb` (39,560 B bf01)
  is catalogued only, never extracted — VM-only.** (`MainMenu_Screens.jsfb`
  does not exist; do not use that name.) Extracting it is what turns the
  menu from a map into the real thing.
- Consequence: the layout below is built from the 2K26 files in hand plus
  Bannon's menus; the 2K23 extraction checks it later. The 2K23 half of the
  owner's instruction is a pull step from his own install, not something
  buildable today.

## 2. Why the live menu kills the load — measured

Today, tapping FIGHT is a cold load (performance record
`~/workspace/bannon-performance-fix.md`):

- Both fighters rebuilt from scratch — first bind took **62.9 seconds** in
  the file's own measurement.
- Shaders compile at the bell, 50–500 ms stalls.
- Clip warm-up fires **240 fetches in 30 seconds**.
- A **1,023.6 MB roster preload of 105 characters** grinds away in the
  background the whole time.
- No PWA/service worker, no compression — everything re-downloaded and
  re-parsed every load.

That is a big part of why it takes ~5 minutes before he can move.

With a live menu, the arena, the two wrestlers, and the base clips are
already sitting there when the menu is up, so picking a match is just
turning the menu off and the HUD on — no rebuild, no re-request, no compile
at the bell, no clip warm-up. Left at entry: the opponent's special clips
streaming in, the match rules (cheap table work), and the referee.

### What the menu costs (resident set, phone budget)

| Piece | Tris |
|---|---|
| Arena (simplified) | ~30,000 |
| Ring kit (decimated) | ~40,000 |
| Two wrestlers (18k each) | ~36,000 |
| Crowd as flat billboards (2 tris each) | ~3,000 |
| **Menu resident total** | **~109,000** |

That sits under the phone budget (~154k census target, <60 programs),
leaving room for the referee and the real crowd when the match starts. The
menu arena runs at LOW tier on phones, never FULL — pixel ratio capped,
bloom and shadows off.

Two honest catches:

1. That 109k only works **after** the geometry fixes land — today's
   un-fixed set would be ~635k tris.
2. The live menu does **not** fix the cold boot by itself — boot still needs
   the P0 fixes (kill the roster preload, fix the duplicate GLB bug, gzip,
   service worker).

### Streaming fit

The menu resident set IS the streaming "hot set": files live on the
server, the phone pulls only the menu set at boot, everything else streams
on demand. Boot loads the menu set only — never the 105-character roster.
A menu pick streams what that pick needs. The service worker caches the
menu set for next time. (Note: the streaming lane's own record
`bannon-2k26-streaming.md` did not exist when the load-benefit lane ran —
`~/workspace/bannon-2k26-streaming/` was empty ~08:09 EST — so the
streaming fit here is derived from the performance record alone; the
streaming lane should check it against its design.)

### Targets (measured on the owner's phone)

- Match entry from the menu: **<5 s** when the two fighters on screen are
  the match pair; **<10 s** if he picks a different opponent (one wrestler
  streams in).
- Cold boot to first input: **<30 s**.
- Measured as: tap on FIGHT → first input accepted in the ring, backed by a
  fresh phone census confirming the tri/program budgets.

## 3. Bannon's main menu — the full design

Base layout: the 2K26 48-tile grid, exactly as catalogued — four groups in
2K26's order — with every tile opening Bannon's own thing, and the whole
grid sitting over a live arena with two wrestlers in it.

**Live-menu behavior:** the menu sits over a live arena defaulting to
**Toxin vs Locomotive** (the pair the animation lanes already use as their
probe match). While you browse you can idle, walk the ring, throw the chop,
and carry your opponent with the forklift stick. A **FIGHT NOW** button in
the bottom bar starts a match with whoever is already in the ring. On a
phone the grid is two columns with big tiles, group tabs across the top,
and the menu is a panel over the arena rather than a full-screen block, so
the fight controls are never covered.

### HOME — 7 tiles

| Tile | Bannon destination |
|---|---|
| Play | Exhibition + Quick Fight |
| MyRise | Career Mode |
| MyGM | Promoter Mode (MyGM) |
| TheIsland | God Within — the Island folded inside it, never a separate mode |
| Showcase | Story Mode, rebuilt from the books |
| MyFaction | Cards, offline |
| RingsidePass | Offline reward track |

### CREATE — 11 tiles

Superstar, Moveset, Entrance, Arena, Championship, Show, MITB, Victory,
Video, Image, Sign — each opening Bannon's existing creators.

### EXTRAS — 12 tiles

Gameplay, Controls, Audio, Jukebox, Locker Codes, Performance Center,
Roster, Graphic Settings, Input Settings, Benchmark (used as the phone
performance census), Credits, Deletion Utility.

### ONLINE — 4 tiles

Community Creations, Leaderboards, Lobbies, Online Options — all honest
offline equivalents, never pretending a server exists.

**Honest gap:** the catalogue names only 34 of the 48 tiles, so **14 slots
are held as reserved and unnamed** in the design, to be filled only by
extracting the real menu file. The most likely one is **Universe**, which
has no tile in the named list — supported by 2K23's own menu listing
MyGM, Play, MyFaction, Showcase, MyRise and Universe.

**Bannon-only, kept separate on top** (never folded into the 2K layout):
the 8-layouts × 7-themes picker, a Bannon-only Arcade tile, and creator
freedom beyond 2K26.

### Screens beyond the tile grid

Match setup, character select, pause, winner — all entered from the live
menu state, all returning to it, so the resident set is never torn down
between menu and match.

## 4. Build / proof plan

1. **First screen to build:** the HOME tile grid over the live menu arena
   with Play working end to end — grid, live Toxin vs Locomotive practice
   arena, FIGHT NOW, then Play through match setup and character select
   into a match started from the resident set, proven on the phone.
2. Then the remaining groups (CREATE, EXTRAS, ONLINE) in that order, each
   tile wired to its existing Bannon creator/mode or an honest offline
   equivalent — never a dead tile.
3. Extract `SmartMenu_Screens.jsfb` (VM-only) and check the 31-tile map +
   the 14 reserved slots against it; fill Universe and the rest from the
   real file.
4. Pull 2K23 from the owner's own install with the same CAK tooling as
   2K26 and check the layout against the real 2K23 menu (tile order,
   backdrop behavior).
5. Proof: menu live with a wrestler practicing in it, then match entry
   timed on the phone — under 5 s with the on-screen pair, under 10 s with
   a swapped opponent, cold boot to first input under 30 s — plus a fresh
   phone census confirming the budgets. Done only when the owner can open
   the link, see the menu live, and drop into a match in seconds.

## Sources

- `~/workspace/bannon-main-menu-2k/identify-game.md` (200 lines)
- `~/workspace/bannon-main-menu-2k/load-benefit.md` (366 lines)
- `~/workspace/bannon-main-menu-2k/menu-design.md` (502 lines)
- `~/workspace/bannon-performance-fix.md` (load/FPS measurements, budgets)
- `~/workspace/bannon-north-star-lane-base.md` (mode inventory)
- `~/workspace/bannon-2k-art-replacement-map.md` (48-tile catalogue)
- MEMORY.md 2026-11-23: 2K23 teardown status (not torn down; owner's
  install + CAK tooling is the route); 2K26 mapping (52,119 files).

## 5. CORRECTION (2026-11-23, owner pushed back — researched with video and picture evidence)

The owner corrected the record above, and he was right to push back:
"There IS a 2K game like that — it's not a live match, but it has the live
arena, you can literally be in it. It's the one with John Cena on the
cover. He's literally standing behind the menu and the ring is there, and
it's live — like a live match but like a house show or a practice type
thing — and then you can literally go from that to the main menu, like with
pause or something. I know what I'm talking about. Research it."

Three lanes researched it (video, text, cross-game comparison — evidence
list saved at `~/workspace/bannon-main-menu-2k/evidence-2026-11-23.md`).
The earlier lane's line — "no source supports a live match actually
playing behind the menu" — was too narrow and missed what he means. He is
NOT saying a match plays behind the menu. He is saying the menu sits over
a LIVE ARENA with a wrestler standing in the ring behind it. Here is what
the evidence actually says.

### What is REALLY behind the WWE 2K23 main menu

**The game is WWE 2K23, confirmed again.** John Cena is the cover star on
all three editions (Standard, Deluxe, Icon). 2K20 is Reigns/Lynch and its
menu is a plain list; 2K22 (Rey Mysterio) is tiles over a generic looped
background; 2K24 (Cody Rhodes) has no documented live-arena menu and its
menu walkthrough follows the same format as 2K23's.

**What is behind the 2K23 menu: rotating Superstars' entrance videos
(Titantrons), not a live controllable arena.** Two sources read in full
agree. WhatCulture, on the main menu directly: "The only noticeable
difference is the addition of WWE Superstars' entrance videos in the
background, rather than a generic looped background. John Cena and Rhea
Ripley's entrance trons were displayed in this clip." A second review
(HotWorldReport/Daily Star) says the same: the start menu has "snippets
from superstars entrance videos played in the background" behind an
entrance-way tron screen. A boot-to-menu recording shows the sequence:
montage → title screen featuring Cena → tile menu (MyGM, Play, MyFaction,
Showcase, MyRise, Universe) → match setup. No playable live scene appears
before the menu in any recording found.

**Why the owner's memory is real anyway — it is two real things, merged.**
An entrance video IS a full-motion 3D arena scene: the wrestler walks the
ramp, enters the ring, and ends standing in the ring in front of a live
crowd. So "a wrestler literally standing in the ring behind the menu" is
exactly what an entrance video looks like when it ends — Cena's official
2K23 entrance ends with him in the ring. That is the seed of the
live-arena memory. The "house show / practice" seed is separate and also
real: 2K23's first-launch tutorial takes place in the WWE Performance
Center training arena — you play and practice in a ring there (taught by
Xavier Woods, then a match against Cena), and finishing it unlocks the
Performance Center as a playable arena. And the "arena behind a menu" seed
is a third real screen: the **match-setup screen** sits over a rendered
arena (NXT 2021 / NXT Stand & Deliver — ring and crowd under arena
lighting, menu navigation only, nobody in the ring, nobody controllable).

**What no source supports:** a live, controllable 3D arena behind the
main menu in any of 2K20/22/23/24 — no source shows two fighters in a
live match or practice behind the menu, no way to move/play in the scene
behind the menu, and no pause-style move between a live scene and the
menu. The closest real thing to "pause to the menu with a live match
behind it" is the **in-match pause menu** in any 2K game — pause during a
match and the live match genuinely sits behind the menu. That is a pause
menu, not the main menu, but it is the exact interaction the owner is
describing: live scene behind, menu over it, go back and forth.

**Honest verdict, stated plainly:** the owner's description does not
literally match any 2K game as shipped. 2K23 gives him the *feel* — tiles
over a live arena scene, a wrestler standing in the ring, fast into a
match — and the pause menu gives him the *interaction* (live scene behind
the menu, back and forth). The controllable, customizable live match
behind the main menu that he specifies below is **Bannon's own step
beyond 2K23, not a feature 2K23 is evidenced to have**. That matters
against his standing order to do it just like 2K does it: the menu copies
2K23's layout and feel from the real thing, and the live playable match
behind it is his design, specified by him, built on 2K26's engine. It is
not claimed to be a 2K23 feature.

**What would settle it definitively:** a live-browser watch of the
SmackTalks 2K23 main-menu video from 00:00 (or a full boot-to-menu
capture), frame by frame. That needs a browser agent — flagged for the
parent, not done here.

### What Bannon copies from 2K23

- The tile home over a live arena scene (Play, Showcase, Universe, MyGM,
  MyFACTION, MyRISE — same six tiles, same order).
- The feel: a wrestler in the ring behind the menu, arena alive, fast
  entry into a match (2K23: a couple of seconds from the menu).
- The pause-menu interaction: menu panel over the live scene, toggle back
  and forth — in Bannon the menu is a panel over the live arena, and a
  button (pause-style) switches between full menu and the live scene.
- Entrance-video feel as an option: the live scene can play a wrestler's
  entrance on menu entry, the way 2K23's videos do.

### What Bannon invents (owner's design, beyond 2K23)

The live match behind the menu is playable and controllable — two
fighters in the ring, live or practice, while the menu is up. No 2K game
does this behind its main menu. It is the owner's design, and it is the
point of the menu: the arena, the fighters, and the base clips are already
resident, so entering a match is turning the menu off, not loading a game.

## 6. The live match behind the menu — owner's full spec (2026-11-23)

The owner specified the live match behind the menu in full. This is the
spec the design must build to — all of it user-customizable, all of it
saved as the player's home-screen setup.

**The match itself:**
- **Two fighters in it**, a live match OR a practice match (toggle).
- **Replace either fighter** — swap either side of the pair at any time.
- **Auto-swap sometimes** — the pair changes itself on a schedule (on
  menu entry / on a timer; interval is a setting, default off).
- **Two favorites that always show up** — pick two favorites and they are
  the pair unless the player changes it.
- **Multi-man match option** — the live match can be a triple threat,
  fatal 4-way, or bigger, not just one-on-one.
- **Default setting** for what type of match and who pops up in it first.
- **Random setting** — the pair (and match type) can be random.
- **Full customization** of the live match behind the main menu.

**The arena — also customizable (owner addition, 2026-11-23):**
- You can **pick the ARENA** that shows behind the menu, from Bannon's
  arenas. It gives you freedom to set up how you want your home screen /
  main menu to be — what type of match, what type of wrestlers, what type
  of arena, what type of all of it. The whole home screen is customizable.

**Home-screen setup (all of it saved):**
- Match type, wrestlers (pair / favorites / random / multi-man), arena,
  live-vs-practice toggle, auto-swap on/off + interval — and anything else
  the menu shows. All of it is one saved setup: the player's home screen.
- **Where it is stored:** a `liveMenu` section in Bannon's saved settings
  — the same device-persisted settings store as the rest of the settings
  (gameplay, audio, controls), so the setup survives the menu, the match,
  and the next boot. Fields: matchType, fighterA, fighterB, favorites[2],
  mode (live/practice), autoSwap (on/off + interval), random (on/off),
  arena, wrestlerCount. Defaults when nothing is saved: Normal one-on-one,
  Toxin vs Locomotive, default arena, live mode, auto-swap off, random off.
  (The SETTINGS brick is not live yet — this section lands with it.)
- **How you move between the live scene and the menu:** the menu is a
  panel over the live arena. A pause-style button (and the FIGHT NOW
  button in the bottom bar) toggles between the full menu and the live
  scene; picking a tile never tears the resident set down. FIGHT NOW
  starts a match with whoever is already in the ring.

**What it costs on the phone (resident set follows the picks):**

The menu resident set is arena + ring + wrestlers + crowd billboards.
Baseline (from section 2, after the geometry fixes): simplified arena
~30k tris, ring kit decimated ~40k, wrestlers 18k each, crowd as flat
billboards ~3k. Phone budget ~154k.

| Live-menu setup | Resident set | Verdict |
|---|---|---|
| Pair, default arena (Toxin vs Locomotive) | ~30k + ~40k + 2×18k + ~3k = **~109k** | Under budget |
| Triple threat | ~109k + 18k = **~127k** | Under budget |
| Fatal 4-way | ~127k + 18k = **~145k** | Under budget, tight |
| 5-man | ~145k + 18k = **~163k** | OVER — needs a lighter arena or wrestler LODs |
| 6-man | ~163k + 18k = **~181k** | OVER — same |
| Practice mode (1 wrestler + no crowd) | ~30k + ~40k + 18k + 0 = **~88k** | Under budget |

Rules the picker must enforce: the arena choice changes the resident
arena cost — the ~30k above is the simplified-arena baseline; each arena's
simplified cost must be measured at build time and shown in the picker, and
if a pick (big arena + multi-man) pushes the total over ~154k, the picker
says so and offers to drop the crowd billboards (−3k) or drop to wrestler
LODs before it lets the setup save. No setup is allowed to silently exceed
the budget. The arena simplification target from the performance record
(233,531 → ~30k, 0 skinned) applies to every arena offered for the live
menu; an arena that cannot hit ~30k simplified costs what it costs and the
budget math adjusts. All of this is after the geometry fixes — today's
un-fixed set would be ~635k for the pair alone.

**Build order update:** the first screen (section 4, step 1) now includes
the home-screen setup panel — the HOME tile grid over the live menu arena
with Play end to end, plus the live-match setup (pair, match type, arena
picker) saved as the player's home screen. The rest of section 4 stands.
