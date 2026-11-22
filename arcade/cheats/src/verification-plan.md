# Cheat verification plan (run after the switcher + cheats deploy)

Source: arcade/cheats/n64.json (7,969 entries) + psx.json (166 entries), wired via
EJS_cheatPath = 'cheats/' in play.html. Codes come from the libretro cheat
database (.cht files in ~/workspace/cheats-src/).

## What to check per game (browser task, phone-sized viewport)
1. Start the game, open the emulator menu (☰), tap Cheats — the game's codes
   must be listed (proves the JSON loaded AND the title matched).
2. Toggle ONE code on, confirm it stays on (no error, no crash).
3. Where observable, confirm the effect in-game (see candidates below).
4. Confirm the list shows ONLY that game's codes (per-game isolation).

## Spot-check candidates (one per game)
- WWF No Mercy: "Starting Special Modifier" (81116394 341B...) — special meter
  full at match start. (Most No Mercy codes are raw memory modifiers; pick an
  observable one from the menu if this one doesn't show clearly.)
- WWF No Mercy Plus V3: same code list as clean No Mercy — test whether the
  codes even apply to the mod (different memory layout; may not work).
- WWF No Mercy — Unlocked: same list; should behave like clean No Mercy.
- WWF WrestleMania 2000: "Have All Characters" (8109ED5A FFFF) — full roster
  on the character select screen.
- WCW/nWo Revenge — Unlocked: "Infinite Time" (800FAF87 0000) — match timer
  stops counting down.
- Virtual Pro Wrestling 2 (all 3 entries): "Enable Code (Must Be On)"
  (F10384C0 2400) FIRST, then "Unlock All Extras" (810A440E FFFF+...) —
  extras unlocked in the menus. Master code is required for VPW2 codes.
- Virtual Pro Wrestling 64 (both entries): "Unlock All Extras"
  (810712D4 FFFF+810712D6 FFFF+810712D8 FFFF+810712DA FFFF).
- Tekken 3: "Infinite Health P1" (300A961E+008C) — P1 health bar doesn't drop
  when hit.
- Street Fighter EX2 Plus: "P1 Infinite Health" (301E977C+00C8).

## If a game's codes don't appear in the menu
The title key in the JSON didn't match what EmulatorJS sees. Try the ROM
filename as the key instead (e.g. "no-mercy-rev-a" / the inner .z64 name) —
the doc says EmulatorJS matches the loaded game file's name to the keys.
