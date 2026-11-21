Per Mars's 2026-11-19 directive: for each of the 53 APPROVED book matches, check whether the Off the Top Rope book character already has astrology and numerology. If it doesn't, ADD it from the matched wrestler's REAL birth data. If it does, leave it alone.

**Method:** Bannon's method from `canon/godwithin/numbered_roster.md` (LP: reduce month/day/year separately, add, reduce; Exp: Pythagorean 1–9 chart, per-part reduce; SU: vowels only). Validated by reproducing all four Numbered characters exactly: Perk Spangled (9,5,1), Stone Core (5,7,1), O. Godd Damme (2,7,9), Wildebeest (3,22,7 — with Mars's Guido-11 call). Sun sign from birth date; birth times are not public, so no Moon/Rising — recorded as "birth time unknown".

**Added in this PR — 8 characters** (none of them are in the cast doc, so the numbers went into the book summary where each character is defined):

| Character | Real source (birth data) | Numbers |
|---|---|---|
| The Silver Blade | Jun Akiyama, b. Oct 9, 1969 | LP 8, Exp 7, SU 6; Sun in Libra |
| The Aviator | Nobuhiko Oshima (CIMA), b. Nov 15, 1977 | LP 5, Exp 7, SU 4; Sun in Scorpio |
| Gridlock | Masahito Kakihara, b. Apr 29, 1972 | LP 7, Exp 11, SU 2; Sun in Taurus |
| Avalanche | Benjamin Peacock (Giant Kimala in AJPW 1990–2005), b. February 19, 1964 | LP 5, Exp 5, SU 9; Sun in Pisces |
| The Titan | André René Roussimoff (André the Giant — GameFAQs VPW2 list: "Andy the Gigant (André the Giant)"), b. May 19, 1946 | LP 8, Exp 9, SU 4; Sun in Taurus |
| The Sumo | John Anthony Tenta, b. June 22, 1963 | LP 11, Exp 6, SU 1; Sun in Cancer |
| "Slick" Willy | Wataru Inoue, b. July 27, 1973 | LP 9, Exp 4, SU 1; Sun in Leo |
| "Hardcore" Harry | Yoshihito Sasaki, b. March 12, 1982 | LP 8, Exp 8, SU 5; Sun in Pisces |

Notes: Gridlock's Exp 11 and the Sumo's LP 11 are master numbers kept at the final total, per the method. "Kakihara" sums to 33 in the working (reduced to 6, standard method). Tenta's "Jr." suffix excluded from the name computation. André's accents stripped for the letter chart. Sasaki's kanji 佐々木義人 reads **Yoshihito**, not "Yoshito" as written in the match file — corrected here.

**Left alone — already had numbers (24):** Chainmail (LP 8), Grixf (LP 9 + full natal chart), Ryuji Tatsu (LP 2/Exp 8, manifest), The Yorkshire Grit (LP 1/Exp 5), Kenji Saito (LP 3/Exp 6, manifest), Masato Iida (LP 6/Exp 7, manifest), Machine Tiger (LP 4), Rey Fuego (LP 3/Exp 9), El Toro de Oro (LP 4/Exp 2), Hikaru Arashi (LP 5/Exp 2, manifest), Silas (LP 4/Exp 8 + Sun Capricorn/Moon Gemini/Mercury Aquarius), Cold Frost (LP 7 + Libra/Virgo flavor), Heath (LP 8/Exp 4), Chief Red Cloud (LP 9/Exp 6), Akon (LP 5/Exp 1), Captain Unity (LP 1/Exp 2), Ghost of Lahore (LP 7/Exp 1), Chainlink (LP 8, manifest + "Libra core"), Lion of Punjab (LP 6/Exp 5), Shaolin Shadow (LP 7/Exp 4), Great White North (LP 8/Exp 7), Raja (LP 9/Exp 3), Tightrope (LP 9, source cast file), Finance Demon (LP 8/Exp 3, manifest). Note: Tatsu, Saito, Iida, Arashi, Chainlink and the Finance Demon carry numbers in the C++ roster manifest even though the cast doc omits them — those count as "already has numbers", so they were left alone. The manifest itself was not touched.

**Skipped — numbers pending, no identifiable real counterpart (21):** Kraken (Kappa), Iron Tusk (Iron Blaster), The Luchador (Azteca Jr. — no matching real wrestler; the real Ángel Azteca Jr. took the name in 2005/06, after KoC2, and his real name is not public), Pyro (Wolf Burn), The Patriot (Clinton L. Johnson), Hammer (Golden Hammer), The Widowmaker (The Predator), Cruz (Dynamic Kid), Vortex (Cheetah Carl), Voltage (Night Blaster), Unit URSUS (Big Bear Wiley), Blitz (Blitz von Ehrlich), The Luchador Twins ×2 (Mascara Eagle + Jr. — no identifiable real counterpart; Dos Caras's real name is not public), Tank (Muscle Monster), Unit TIGER (Mad Tiger), Lil Bill (Micro Propolis — also has no canon-doc entry at all, manifest-only), The Silent Guard (Mystery Man), Spike (Leomond Spiky), Viper (Whiting Python), Red Dragon (Shimoyama Ryuuhi — no real wrestler found). No birth data was invented for any of these.

Full per-character table + method validation: `lanes/bookchar-numbers/BOOKCHAR_NUMBERS.md` in the workspace (bannon-verify-and-complete).

**No merge — Mars reviews first.**
