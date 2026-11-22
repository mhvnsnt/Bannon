# 2K26-first movesets — audit report (2026-11-21)

**Order (Mars 2026-11-21 ~17:20, refined ~17:27):** 2K26 moves at the
forefront for WWE/2K persons; characters from other games keep their own
game's movesets fully; other games' moves are switchable alternatives;
hand-tooled/procedural moves go last (legacy). Bannon's physics +
mechanics layer on top of the 2K moves.

## Headline numbers

| | Count |
|---|---|
| Characters with a VERIFIED 2K26 moveset (index) | **33** (51 charIds) |
| Characters ordered 2K26-first (priority file) | **39** (33 index + 6 more from the 209) |
| WWE/2K persons with NO 2K26 moveset in hand (legacy) | **3** (Wildebeest, Mokk Gnarly, Sam Kennedy) |
| Characters keeping their own game's moveset first | **211** |
| Originals (Bannon / Western Heart) first | **20** |
| Unclassified (keeps current fill, needs a ruling) | **21** |
| Total characters ordered | **294** |
| 209 fill: verified in 2K26 | **7** |
| 209 fill: verified NOT in 2K26 | **44** |
| 209 fill: unchecked (status unknown, NOT negative) | **158** |

## Who has a 2K26 moveset (33, all verified)

Every charId below is a REAL 2K26 moveset from CharMoveSetDataTable.jsfb
(bf02), confirmed by the stock audit (PR #234), the wave-3b key-moves
extraction, or the move-variants signature verification (the candidate's
real finisher block must contain their known signature/finisher moves).
Slot counts are assigned slots out of 358.

- Stone Core (Steve Austin) — 101 — 251 slots
- Perk Spangled (Kurt Angle) — 105 — 266
- O. Godd Damme (Rob Van Dam) — 116 — 275
- Kiko Tanaka (The Great Muta) — 1117 — 257
- Sombra Negra (Damian Priest) — 922 — 251
- Vain Abel (Kane) — 107, 348, 951 — 759 total
- Cain Elias (Undertaker + New Jack, hybrid) — 103, 210, 962, 1412, 1349 — 1,302 total — audit CLEARED it (book hybrid by design, NOT a fold)
- Finxsse (Brock Lesnar + Eddie Guerrero, blend) — 343, 1423, 118, 957 — 1,059 total — UNDER CANON AUDIT (blend ruling open)
- The Phenom (AJ Styles) — 610 — 258
- Ass-Man Billy (Billy Gunn) — 317 — 271
- The Hitman (Bret Hart) — 177 — 259
- Bill Dozer (Goldberg) — 361 — 250
- The Secretary of Defense (JBL) — 114 — 254
- C4. Hawk (JBL) — 114 — 254 (shares the charId with Secretary of Defense)
- Big Cash (Kevin Nash / Diesel) — 395 — 256
- Luna (Lita) — 124 — 265
- Jack Slade (Mick Foley / Cactus Jack / Mankind) — 144, 245, 246 — 735 total
- Guy Hate (Dude Love) — 247 — 246
- The Matador (Pentagón Jr.) — 1351 — 276
- The Phoenix (Rey Fenix) — 1453 — 271 (moveset data exists; no model in hand)
- The Dogg (Road Dogg) — 313, 456 — 540 total
- Vato (Scott Hall) — 396 — 259
- Aaron Reiner (Scott Steiner) — 1037, 1207 — 517 total
- Papa Bones (The Boogeyman) — 970 — 254
- The Boulder (The Rock) — 100, 344, 1157, 1413, 1497 — 1,284 total
- X-Kid (X-Pac / Syxx) — 459 — 266
- Chyna — 839, 1399 — 521 total (canon name TBD — Mars's call)
- The Aerialist (Ricochet half ONLY) — 822 — 221 — UNDER CANON AUDIT (Ospreay half has NO 2K26 moveset)
- Abyss — 1347 — 257 (STANDALONE per the Titan split; canon name TBD)
- Great Khali — 419 — 252 (STANDALONE per the Titan split; canon name TBD)
- Vader — 337 — 257 (209 fill; no book character)
- Austin Theory — 917 — 258 — UNDER CANON AUDIT (The Algorithm — see below)
- Logan Paul — 960 — 270 — UNDER CANON AUDIT (The Algorithm — see below)

Plus 6 more 2K26-first from the 209 (not in the index above because they
are fill-only wrestlers, listed in `moveset_209_2k26.json`): Shinsuke
Nakamura (630), Akira Tozawa (707), Jamal (1301), D-Lo Brown (1328),
Great Muta (1117, same person as Kiko Tanaka), Keiji Mutoh (1117, same
person). That makes 39 ordered 2K26-first in total.

**The Algorithm:** the canon audit (done 2026-11-21 ~18:10) found Logan
Paul + Austin Theory sharing ONE canon name ("The Algorithm") under two
keys. The audit recommends Logan Paul stays as The Algorithm and Theory
gets his own character; Mars has not ruled yet. Both charIds are
verified above so their 2K26 movesets are wired regardless of the
ruling; Bannon keys + canon names are TBD. Do NOT merge Austin Theory
with the roster's `theory` entry (identity unconfirmed).

## Who has NO 2K26 moveset — and what their moves come from instead

### The 59 roster (51 of 59 have no 2K26 moveset)

| Group | Characters | Moves come from |
|---|---|---|
| No Mercy originals (6) | Golem, Zephyr, Kage, Mortus, Ronin, Atlas Vance | No Mercy (own game, kept fully) |
| Bannon originals (3) | Bannon, Viper, Brutus | Bannon (own game) |
| MDickie (1) | MDickie Legend | MDickie (own game) |
| Tekken (2) | Pantera, Yukihyō | Tekken 3/5/7/8 (own game, kept fully) |
| Western Heart (16) | King Tyrant, Star, Kronos, Theory, Awa Pop, Kinpo, Michiko, Bruno, Doc Frank, Kevin, Cornerstone, Purple Rain, Scimitar, Silvertongue, Skull, Zui | Western Heart (own game) |
| WWE legacy (1) | Wildebeest (Rhino — verified NOT in 2K26 stock) | No Mercy; needs older-2K data |
| Book character (1) | Titan | Current fill (no 2K26 moveset — Abyss/Khali split off) |
| Unclassified (21) | Cierra, Marquis, Nexus Prime, Training Dummy, Vince M, Brisk CJ, Blue P6, Stick-Up, Red Cloud, Cassian Thorne, Maime, Solaris Justice, Queen Tyneshia, Karma, Edwin Kennedy, Jager, Master Sensei, Pablo, Tarzanian Devil, Wreck Patterson, Buffalo Bill | Current fill (no verified game mapping — needs classification) |

### The registry (14 wrestlers)

8 have 2K26 movesets (Stone Core, Perk Spangled, O. Godd Damme, Kiko
Tanaka, Sombra Negra, Chyna, The Matador, The Aerialist). 3 are WWE
legacy with no 2K26 moveset in hand (Wildebeest, Mokk Gnarly, Sam
Kennedy — all need older-2K data). 2 are Tekken (Pantera, Yukihyō).
1 (Titan) is pre-split in the registry and is corrected by the Titan
split lane — the priority file uses `titan`, not the registry's
`the_titan`.

### The 209 fill (202 of 209 have no 2K26 moveset)

- **44 verified NOT in 2K26** (name + signature checked): Abdullah The
  Butcher, Akira Taue, Big John Tenta, Buchanan, C.W. Anderson, Gary
  Albright, Genichiro Tenryu, Giant Baba, Hiroshi Tanahashi, Johnny Ace
  (candidate charId 1281 REFUTED — its finisher block is Undertaker's),
  Josh Barnett, Jun Akiyama, Jushin Thunder Liger, KENTA, Kaiser, Kendo
  Kashin, Kensuke Sasaki, Kenta Kobashi, Koji Kanemoto, Kotaro Suzuki,
  Low Ki, Manabu Nakanishi, Masahiro Chono, Masakatsu Funaki, Masato
  Tanaka, Mike Barton, Minoru Suzuki, Minoru Tanaka, Mitsuharu Misawa,
  Riki Choshu, Satoshi Kojima, Scorpio, Scott Norton, Shinjiro Otani,
  Shinya Hashimoto, Stan Hansen, Steve Corino, Taiyo Kea, Tatsumi
  Fujinami, The Gladiator, Tom Howard, Toshiaki Kawada, Yoshihito
  Sasaki, Yuji Nagata. All keep their KoC2/VPW2 movesets fully.
- **158 unchecked** — nobody has verified them against the 2K26
  inventory. That is NOT a negative: a later check may find a 2K26
  moveset for one of them. They keep their own-game movesets by default.
  (The 209's own games: KoC2 111, VPW2 54, VPW2+KoC2 44.)

## What this PR does NOT do (honest limits)

- It does NOT land the full 673-moveset 2K26 library (66 MB). The index
  points at the moveset files by charId; the library landing is a
  separate job.
- It does NOT pin real 2K26 moves into anyone's 358 slots. The
  move-variants pins (193 real moves into 7 wrestlers) are staged
  separately, awaiting approval cards.
- It does NOT change any character's moves — it orders the SOURCES.
  The engine/creator applies the order when building a moveset.
- The 158 unchecked 209 wrestlers and the 21 unclassified roster
  members still need verification/classification. Nothing was guessed
  for them.
- MoveSetPatch.jsfb (bf02) was NOT decoded here — the index uses
  CharMoveSetDataTable.jsfb only. If the patch table changes any
  moveset, the index needs a refresh pass.

## Sources

- WWE 2K26 CharMoveSetDataTable.jsfb (bf02) — 673 movesets, 156,905
  assigned slots, decoded via the FlatBuffers walker.
- Stock audit (PR #234) — 936 charIds, 503 named; 30 book characters
  matched to stock.
- Wave-3b key moves (PR #275) — 2K26 charIds + key moves for 6
  characters.
- Move-variants mapping — 7 of 209 signature-verified in 2K26.
- Registry (`assets/moves/moveset_sources.json`) + `roster.json` (59).
