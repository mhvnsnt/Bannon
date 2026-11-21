# The Titan — Abyss (default) / Great Khali (attire)

> Wave 3b character treatment — generated 2026-11-21. Canon first, numbers second, moves third. Everything here is public record or real game data; anything draft is marked draft. Method note: numerology follows the D3 method (see Numbers); moves come from real moveset data only, never invented.

## Canon character

- **Canon name:** The Titan — APPROVED. One character, two real counterparts: Abyss is the default, Great Khali is the other attire.
- **Book evidence:** Book 6, Part 2, line 2251 (the Titan rebranded as Crevice), lines 2288–2289: "(He is the Abyss / Great Khali Archetype. A monster from the deep)." The Titan IS Crevice — same character. HUNT_LIST_PHASE2 #3.
- **Working labels:** Abyss / Great Khali.

## Real counterpart — Abyss (the default)

- **Real name:** Christopher Joseph Park
- **Born:** October 4, 1973, Washington, D.C., USA
- **Source:** https://simple.wikipedia.org/wiki/Abyss_(wrestler)
- **Caveats:** ProFightDB lists his surname as "Parks" (with an S). "Park" gives Expression 6; "Parks" gives Expression 7. "Park" is used here (Wikipedia convention).

### Numbers — Abyss

- **Life Path:** 7 — `10->1 + 4->4 + 1973->2 = 7 -> 7`
- **Expression:** 6 — `CHRISTOPHER 67->4 + JOSEPH 28->1 + PARK 19->1 = 6 -> 6`
- **Soul Urge:** 5 — `vowels sum 32 -> 5`

### Astrology — Abyss

- **Sun sign:** Libra
- **Chinese zodiac:** Water Ox
- Born October 4, 1973 — Libra; 1973 is the Year of the Water Ox.


## Real counterpart — Great Khali (the attire)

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

The Titan is the monster from the deep — the book's Abyss/Khali archetype, a force of nature that walks into the ring and makes everyone else look small. Abyss was TNA's monster for two decades: "The Monster", the hardcore king, NWA World Heavyweight Champion, TNA Hall of Famer, the man behind the Black Hole Slam and the Shock Treatment — and, in one of wrestling's strangest storylines, his own "brother" Joseph Park, a lawyer. He now works behind the scenes as a WWE producer.

The Khali half is the giant: Dalip Singh Rana, 7 foot 1, who debuted in WWE in 2006 and took the World Heavyweight Championship in 2007, the first Indian-born world champion in WWE history, his Vise Grip ending matches and his sheer size ending arguments. WWE Hall of Fame, 2021.

Their numbers are two kinds of monster. Abyss: Life Path 7, the Seeker — the thinking monster, the one who plays chess while everyone else plays checkers; Expression 6, the Guardian; Soul Urge 5, the hunger for freedom underneath the chains. Khali: Life Path 9, the Humanitarian — the giant with the widest reach, the man whose presence spans continents; Expression 7, the Thinker; Soul Urge 3, the performer underneath the mountain.

## Moveset

- **Source game:** WWE 2K26 (the base). Two movesets, one per counterpart:
  - **Abyss (default):** charId **1347**, 257 of 358 slots assigned. Finishers: Black Hole Slam 2, Black Hole Slam 1, JKCB. Signatures: Shock Treatment 1, Shock Treatment 2. Registry: 19 moves (including Full Nelson Slam 1, Seated Choke Bomb, Neck Crank 1, Diving Clothesline 4, Diving Hammer Strike).
  - **Khali (attire variant):** charId **419**, 252 slots assigned. Finishers: Vise Grip 2 2, Vise Grip 4, Vise Grip 3 , Vise Grip 5, JKCB. Signature: Khali Bomb . Registry: 20 moves (including Full Nelson Slam 1, Seated Choke Bomb, Neck Crank 1, Diving Hammer Strike, Diving Brain Chop 2).
- **Note on "JKCB":** both movesets carry a finisher-slot move the game names "JKCB" (move_id 50673). That is the game's own name for the move — the library confirms it as a named move — and what the letters stand for is not known. It is recorded verbatim, not guessed at.
- **Note on the Vise Grip names:** the game's names carry small quirks ("Vise Grip 2 2", trailing spaces). They are recorded verbatim in the registry.

## Model

- **PR #259:** Abyss mod → The Titan (NEW DEFAULT); Great Khali mod → The Titan (other attire).
- **Converter note (PR #259):** Abyss was re-converted with 12/12 skinned meshes. Khali KEEPS his old-converter GLB — the new converter regresses his 2K24 model to 0 joints.

## Caveats / flags

- Abyss surname: "Park" vs "Parks" changes Expression 6 → 7.
- "JKCB" — the game's abbreviation, expansion unknown.
