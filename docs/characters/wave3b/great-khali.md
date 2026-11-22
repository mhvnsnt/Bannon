# The Great Khali

> Wave 3b character treatment — generated 2026-11-21 (split from `the-titan.md` the same day, Mars's order ~17:25: Khali is his own character, not a Titan attire). Canon first, numbers second, moves third. Everything here is public record or real game data; anything draft is marked draft. Method note: numerology follows the D3 method (see Numbers); moves come from real moveset data only, never invented.

## Canon character

- **Canon name:** TBD — Mars's call. Working label: GREAT_KHALI.
- **Standalone character.** The original wave-3b treatment folded Khali into The Titan as an attire; Mars overruled that (2026-11-21 ~17:25) — Khali is his own character, with his own model and moveset. The Titan (the book character, Crevice) is based on the Abyss/Khali archetype but is neither man.

## Real counterpart — The Great Khali

- **Real name:** Dalip Singh Rana
- **Born:** August 27, 1972, Dhiraina, Himachal Pradesh, India
- **Source:** https://en.wikipedia.org/wiki/The_Great_Khali

### Numbers — Khali

- **Life Path:** 9 — `8->8 + 27->9 + 1972->1 = 18 -> 9`
- **Expression:** 7 — `DALIP 24->6 + SINGH 30->3 + RANA 16->7 = 16 -> 7`
- **Soul Urge:** 3 — `vowels sum 21 -> 3`

### Astrology — Khali

- **Sun sign:** Virgo
- **Chinese zodiac:** Water Rat
- Born August 27, 1972 — Virgo; 1972 is the Year of the Water Rat.

Method: the D3 numerology method from the 416-bio program — Life Path reduces month, day, and year separately to single digits, adds them, and reduces the total (master numbers 11/22/33 kept only on the final total). Expression uses the Pythagorean 1–9 chart, each name part summed and reduced separately, then added and reduced. Soul Urge sums the vowels only. Birth time is not public for any of these wrestlers, so there is no Moon or Rising sign — sun sign and Chinese zodiac only. The implementation was validated against all 100 known triples in the bios-numbers lane (100/100 match) before these were computed.

## Bio

The giant: Dalip Singh Rana, 7 foot 1, who debuted in WWE in 2006 and took the World Heavyweight Championship in 2007, the first Indian-born world champion in WWE history, his Vise Grip ending matches and his sheer size ending arguments. WWE Hall of Fame, 2021.

His numbers are the other kind of monster. Khali: Life Path 9, the Humanitarian — the giant with the widest reach, the man whose presence spans continents; Expression 7, the Thinker; Soul Urge 3, the performer underneath the mountain.

## Moveset

- **Source game:** WWE 2K26 (the base). charId **419**, 252 slots assigned. Finishers: Vise Grip 2 2, Vise Grip 4, Vise Grip 3 , Vise Grip 5, JKCB. Signature: Khali Bomb . Registry: 20 moves (including Full Nelson Slam 1, Seated Choke Bomb, Neck Crank 1, Diving Hammer Strike, Diving Brain Chop 2).
- **Note on "JKCB":** the moveset carries a finisher-slot move the game names "JKCB" (move_id 50673). That is the game's own name for the move — the library confirms it as a named move — and what the letters stand for is not known. It is recorded verbatim, not guessed at.
- **Note on the Vise Grip names:** the game's names carry small quirks ("Vise Grip 2 2", trailing spaces). They are recorded verbatim in the registry.

## Model

- **PR #259:** Great Khali mod (felipevaldebbnn, 2K24) → GREAT_KHALI (his own default, `khali_default.glb`).
- **Converter note (PR #259):** Khali KEEPS his old-converter GLB — the new converter regresses his 2K24 model to 0 joints.

## Caveats / flags

- "JKCB" — the game's abbreviation, expansion unknown.
- Vise Grip move names carry the game's own quirks (verbatim in the registry).
