# Wave 3b — Full Character Treatment

**Lane:** a61c0f9a · **Workdir:** `~/workspace/bannon-wave3b-characters/` · **Branch (planned):** `muse/wave3b-characters` vs `muse/web-upgrade` · **Date:** 2026-11-21

> CORRECTION 2026-11-21 (Titan split, Mars's order ~17:25): the original version of this treatment folded Abyss + Great Khali into The Titan (Abyss as default, Khali as attire). Mars overruled that — they are standalone characters with their own files (`abyss.md`, `great-khali.md`), their own models, and their own registry entries (`abyss`, `great_khali`); canon names TBD, his call. The Titan file now covers Titan alone.

> CORRECTION 2026-11-21 (Aerialist + Melissa splits, Mars's orders ~19:00–19:01): the original version of this treatment folded Ricochet + Ospreay into The Aerialist as one dual character and described Melissa Kennedy as the Stephanie + Chyna 0.5 blend. Mars ruled Ospreay IS The Aerialist (Ricochet is his own character, canon name TBD — his file is `ricochet.md`, his 2K26 moveset lives under `ricochet` in the registry) and Chyna is her own character (canon name TBD); Melissa is Stephanie with a Chyna-type build via 2K26 body morphing (PR #268), not the blend.

**STATUS: STAGED, NOT PUSHED.** An execution-risk flag fired during this lane (see STAGING-README.md). All work below is complete and staged in this workdir; the PR itself is blocked until the flag is cleared (Mars's go-ahead, per the established pattern).

## The ten + Ricochet — status table

| Wrestler | Canon character | Numbers (LP / Exp / SU) | Astrology | Bio | Moveset source + slots |
|---|---|---|---|---|---|
| Chyna | **None yet — MARS'S CALL** | 1 / 8 / 4 | Capricorn, Earth Rooster | Yes | 2K26 charId 839 (260) + 1399 '97 (261) |
| Pentagon Jr. | The Matador ✓ | 3 / — / — (name not public) | Aquarius, Wood Rat | Yes | 2K26 charId 1351 (276) |
| Great Muta | Kiko Tanaka ✓ | 8 / 5 / 5 | Capricorn, Water Tiger | Yes | 2K26 charId 1117 (257) |
| Abyss | **None yet — MARS'S CALL** | 7 / 6 / 5 | Libra, Water Ox | Yes | 2K26 charId 1347 (257) |
| Great Khali | **None yet — MARS'S CALL** | 9 / 7 / 3 | Virgo, Water Rat | Yes | 2K26 charId 419 (252) |
| Road Warrior Animal | The Animal ✓ | 1 / 5 / 4 | Virgo, Metal Rat | Yes | **NONE — OWED** |
| Matt Hardy | Mokk Gnarly ✓ | 8 / 5 / 6 | Libra, Wood Tiger | Yes | No Mercy 0x234 (109) + WM2K 0x404 (102); finishers owed |
| Shane McMahon | Sam Kennedy ✓ | 6 / 11 / 2 | Capricorn, Earth Rooster | Yes | No Mercy 0x270 (101) + WM2K 0x41e (77); finishers owed |
| Damian Priest | Sombra Negra ✓ | 1 / 5 / 9 | Libra, Water Dog | Yes | 2K26 charId 922 (251) |
| Will Ospreay | The Aerialist ✓ | 7 / 2 / 11-2 | Taurus, Water Rooster | Yes | **OWED** — no moveset in any held game |
| Ricochet | **None yet — MARS'S CALL** | 11 / 2 / 9 | Libra, Earth Dragon | Yes | 2K26 charId 822 (221) |

✓ = canon approved (book evidence in the character file). Ricochet is now his own character (split from The Aerialist 2026-11-21 per Mars's order — Ospreay IS The Aerialist); his row is above.

## What was delivered (staged)

- **12 character files** in `characters/` → PR home `docs/characters/wave3b/*.md`. Twelve files cover eleven wrestlers: the Titan file covers Titan alone (Abyss + Khali split into their own files 2026-11-21 per Mars's order — standalone characters, not Titan attires), the Aerialist file covers Ospreay alone (Ricochet split into his own file 2026-11-21 per Mars's order — his own character, not a second half). Each file: canon + book evidence, real counterpart + sources, numbers with full working, astrology, bio, moveset, model notes, caveats.
- **Moveset registry fragment** `moveset_sources_additions.json`: 9 wrestlers, 12 movesets, 217 moves — ready to merge into `assets/moves/moveset_sources.json` (see STAGING-README.md for the merge + the script extension it needs).
- **Audit data:** `computed_numbers_wave3b.json` (all numerology with working), `key_moves.json` (every extracted move with provenance), `validate_numbers.py` + `compute_wave3b.py` + `extract_moves.py` + `write_characters.py` (the generators, so everything is reproducible).

## Key findings (verified, not assumed)

1. **Chyna stands alone (Mars's ruling, 2026-11-21 ~19:01).** Melissa Kennedy IS Stephanie McMahon with a Chyna-type build via 2K26 body morphing (PR #268) — not the old 0.5 blend. Chyna is her OWN character with a name that is Mars's call. PR #259's Chyna→Melissa mapping is superseded (wiring corrected the same day).
2. **Ricochet IS in 2K26 — charId 822, proven by fingerprint.** 630 Senton + Vertigo finishers, "Puma Comeback", "Puma 1" taunts, "One & Only Feint", "Gun Stun". The SDB string data corroborates ("RICOCHET", "RICOCHET 1", "RICOCHET 2"). CharId 1504 also has a 630 Senton — that is Vikingo, not Ricochet. His moveset lives under `ricochet` in the registry now (split 2026-11-21 — Ospreay IS The Aerialist).
3. **CharId 1097 is NOT Matt Hardy — disproven.** Its finishers are Dominator 1/2, The Last Ride 1, Spinning Powerbomb 2 — a big-man template, an exact duplicate of charId 1084, with no Twist of Fate / Side Effect / Swanton in 264 slots. The stock audit only ever listed it as a "could be Hardy, Riddle, or another Matt" guess.
4. **The AKI games do NOT map finishers.** Their gaps file says so, and the proof is in the data: Austin's "Front Special" reads as "STO 02", Kane's as "TKO", HBK's as "Super Snap Powerbomb 02", Angle's as "Old Man Flop" (dmg 5). So no AKI move is claimed as a finisher or signature for Matt Hardy or Shane McMahon — every AKI move is recorded as a key move, and their true finishers (Twist of Fate, Leap of Faith) are flagged as owed via a later 2K pull.
5. **Animal has no moveset anywhere held.** Not in 2K26, not in any of the five AKI N64 games. Only the VPW64 combined LOD tag-team set exists (Doomsday Device verified in it) — that is the tag team's set, not his singles moveset, and it is not recorded as one.
6. **Numerology method nailed down.** The D3 method was reimplemented and validated 100/100 against the bios-numbers triples. A subtle rule was settled from the bios' own working strings: components reduce FULLY to single digits ("11->2", "22->4", "1957->4"); masters are kept ONLY on the final total. This matters for Ricochet (day 11 → LP 11, master) and for Ospreay's year (1993→4, LP 7 either way). Muta's numbers match the bios-numbers record exactly.
7. **Chinese zodiac boundary cases verified by search.** CNY 1970 was February 6 (not January 27 — that is 1971), so Shane (Jan 15, 1970) is an Earth Rooster of 1969. CNY 1985 was February 20, so Penta (Feb 5, 1985) is a Wood Rat of 1984.
8. **"JKCB" is real.** A finisher-slot move in both the Abyss and Khali movesets; the 2K26 move library confirms it as a named move (move_id 50673). What the letters stand for is unknown — recorded verbatim, not guessed at.
9. **2K26 finisher/signature slots:** slots 38–39 are signatures, 40–47 are finishers — the pattern holds across all eight 2K26 charIds and matches 2K's Create-A-Moveset structure. Duplicates across 45–47 are the same move in different situations; the registry dedupes by move_id and records all source slots.

## What is still owed

- **Chyna's canon name** — Mars's call.
- **Ricochet's canon name** — Mars's call (split from The Aerialist 2026-11-21; working label RICOCHET).
- **Abyss's + Great Khali's canon names** — Mars's call (split from Titan 2026-11-21; working labels ABYSS / GREAT_KHALI).
- **The Animal's moveset** — needs a WWE 2K17/2K18/2K19 legend pull (data not yet held).
- **The Aerialist's (Ospreay's) moveset** — needs an AEW-game pull or a later 2K pull (data not yet held). Registry holds 0 moves for `the_aerialist`; nothing invented.
- **Matt Hardy + Shane McMahon finishers** — Twist of Fate / Leap of Faith / Coast to Coast need a 2K20/2K22-era pull (data not yet held). Their AKI move pools ARE in the registry.
- **Moveset clips** — every registry move has `clip: null` with an honest `clip_status` (2K26 clips do not exist as Bannon clips yet; AKI clips are not yet linked). The roster merge is intentionally skipped (see STAGING-README.md): unclipped moves cannot seed roster sets, and the six existing generic sets must not be overwritten with empty partials.
- **The PR itself** — blocked on the execution-risk flag (see STAGING-README.md).

## Methods (so the next lane can check the work)

- **Numerology:** D3 method, validated 100/100 on `lanes/bios-numbers/computed_numbers.json`. Birth dates from Wikipedia (the D2 convention); disputes recorded as caveats, never hidden.
- **Astrology:** sun sign from birth date; Chinese sign + element with the lunar-new-year boundary checked for January/February births (Shane, Penta). Birth time is not public for anyone — no Moon/Rising.
- **Moveset extraction (`extract_moves.py`):** 2K26 — all finisher/signature slots (38–47) + top-rope/springboard/outside dives + genuine submission holds (tight name pattern; taunts, pins, system, rope, and tag-team slots excluded). AKI — strong grapples + flying/diving attacks + strong strikes, with a per-game damage floor and submission holds exempt; all "Special" categories excluded (see finding 4). Names verbatim from the source data, including quirks ("Diving Moonsault 2 2", "Vise Grip 2 2").
- **Canon:** book-first. Book 6 Part 2, `canon/00_cast_and_world.md`, HUNT_LIST / HUNT_LIST_PHASE2, BOOK_MATCHES.md, and Mars's own rulings. Nothing invented.
