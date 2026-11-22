# DLC + Persona 2K26 Movesets — Report

**Lane:** bannon-dlc-personas · **Date:** 2026-11-21 · **Order:** Mars ~19:38 — get ALL the DLC
and season pass moves from WWE 2K26 (incl. the Street Fighter stuff) + all the persona models.

## What landed: moveset_dlc_index.json

**130 characters / 130 charIds / 33,625 assigned slots**, all REAL 2K26 movesets from the
CharMoveSetDataTable.jsfb decode (673 movesets, bf02). No invented moves, no guessed names.
Unions with moveset_2k26_index.json (PR #278, 33 characters / 51 charIds) — the 50 charIds
already covered there are EXCLUDED here, so the two files together cover 181 charIds.

| Group | Count | What it is |
|---|---:|---|
| Ringside Pass Season 1 DLC | 4 | Mr. Iguana (1503), El Hijo del Vikingo (1504), Psycho Clown (1505), Flammer (1506) — the ONLY confirmed-DLC movesets in the v1.06 snapshot |
| Joe Hendry Pack (pre-order) | 1 | Joe Hendry (1500) |
| Persona (era / MyFACTION) | 15 | Named era personas: CM Punk '08/'13, Rock '13, Orton '14, Miz '17, Lesnar '13, AJ Lee, etc. |
| Persona (MyFACTION, name unresolved) | 44 | Short-name-only 1400s slots (AJ 1417, Kurt 1418, Dusty 1460, Jordynne 1461, …) — full names live in the encrypted SDB; the name-pass lane resolves them |
| Post-launch (2026-only titantron) | 66 | Moveset-holding charIds whose titantron year is 2026 only and who are NOT in the #278 index |

## The 2026-only proxy — read this before calling them DLC

The 66 "post-launch" entries are grouped by the stock audit's era proxy (titantron year 2026
only), NOT by a confirmed DLC tag — the game does not tag charIds as DLC in the tables we
hold. The group includes base-roster stars (Rey Mysterio, Trish Stratus, John Cena, Randy
Orton, Kofi Kingston, Mr. Perfect) whose titantron video is dated 2026. They are real 2K26
movesets that belong in the index (the creator switcher needs them), but they are NOT all DLC.
The only CONFIRMED DLC movesets in this file are Season 1 (4) + Joe Hendry (1).

## What is NOT in hand (never invented — listed here, not in the index)

Our snapshot is v1.06. Everything below shipped after it and has NO charId, NO moveset and
NO model in any file we hold:

- **Seasons 2–6:** Demolition (Ax/Crush/Smash), Kelly Kelly, Pillman, La Parka, Cardona,
  Torrie Wilson, Jelly Roll, Lady Shani, Matt Hardy, Jeff Hardy, Bigelow, Brie Bella,
  Pagano, Danhausen, Earthquake, Typhoon, Octagón Jr., Royce Keys + S6 personas (AJ Styles
  Masked, Bray Wyatt '23, AJ Styles Retro, Rhea Ripley '20, Eddie Guerrero '05) + S6's 43
  new moves/taunts (Hellbound, Butterfly Destroyer, 3× Kata-Ha-Jime).
- **Street Fighter Elite Pack** (Oct 28, 2026, standalone — NOT in the Season Pass): Rock
  as M. Bison, Rey Mysterio as Ryu, Bianca Belair as Cammy, Ultimate Warrior as Blanka,
  Dominik Mysterio as Ken. Announced moves: Shinku Hadoken, Tatsumaki Senpukyaku, Shoryuken,
  Dragonlash, OD Jinrai combo, Psycho Crusher, Double Knee Press, Devil Reverse, Electric
  Thunder, Rolling Attack, Spiral Arrow, Spin Knuckle. Zero SF strings exist in the v1.06
  SDB — the pack is entirely post-v1.06.
- **Persona Card Packs** (Oct 7, 2026): Randy Orton '09, Jade Cargill SNME '25,
  Trish Stratus '00, Io Shirai, Shinsuke '23, Penta WrestleMania 41.
- **WrestleMania 42 Pack** (Aug 19, 2026): Alexa Bliss WM42, Cody Rhodes WM42,
  Liv Morgan WM42 personas + WM42 Night 1 + Night 2 arenas.

The route for all of the above is (a) a newer game snapshot — the depot's 15th CAK (142.03
GiB total vs v1.06's 14) likely holds the Oct 28 content; reaching it needs the DODI 2K26
download, queued behind the +200GB Oracle expansion (needs Mars's console sign-in); and
(b) community mods for the MODELS (the mod hunt is running — see DLC_INVENTORY.md).
ALL stock/DLC .mcds live in Tier 4 CAKs (bf51/52/56/57/60/61/80/90/100); bf51 is genuinely
corrupt in the FitGirl repack as authored.

## Model status for Mars's two named priorities

- **Retro Jeff Hardy (~2000): DONE except the merge.** Smokey's 2K26 RAW '02 mod, converted
  + wired as Jett Gnarly's default in PR #262 (wave 3e, open, in the merge queue). FLAG: 3e
  converted with the pre-#264 converter (no ZYX Euler fix) — the #262 resolution should
  re-convert with the fixed converter.
- **Retro AJ Styles: NO model anywhere.** The S6 free persona "AJ Styles Retro" is
  post-v1.06 (no data in hand); the hunt list's true default (TNA 2002–2005 AJ) has no known
  modder source — PWM hunt running. The game currently uses NotJulian's Sept 2025 AJ as a
  placeholder default.

## Files

- `assets/moves/moveset_dlc_index.json` — the index (130 characters).
- `tools/moves/build_moveset_dlc_index.py` — the generator (reproduces the index from the
  decode + the stock audit inventory + the #278 index).
- Full DLC inventory (packs, personas, per-persona status): see the lane workdir
  `~/workspace/bannon-dlc-personas/DLC_INVENTORY.md`.
