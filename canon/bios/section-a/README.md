# Section A Bios — canon #1–132 (Hidden 25 + VPW2 remainder)

**111 bios. Written 2026-11-19 by the D4a bio lane (verify-and-complete program).**
Each wrestler gets one JSON file: canon name, real counterpart, bio prose, numerology
(Life Path / Expression / Soul Urge + sun sign), source URLs, and every caveat the
birth-data lane (D2) recorded — date disputes, name conflicts, and master-part
alternative Expression values. Nothing is hidden and nothing is invented.

## Schema normalization (2026-11-19)

A follow-up commit on this branch brings all 111 bios into the coordinator common
schema (the Section C schema, PR #138) — the same 26 top-level keys, the same
numerology and astrology blocks. No names, numbers, caveats, or flags changed:
every triple was verified unchanged against the pre-normalization files and the
L1 landed numbers (PR #134). What changed: `canon_name_source` / `canon_name_why`
added (Why lines from `CANON_NAMES_SUGGESTIONS.md` v2; null for #40/#81/#117,
whose bio names differ from the v2 suggestion); `source_game` added (`VPW2`,
except #2 Nevermore and #7 Colossus, which are No Mercy moveset-only entries);
`character_type` derived from `group`; `astrology` block added (Sun sign only);
`numerology.status` added (`computed` / `pending`); the 32 Originals' `numerology`
is now a full pending object instead of `null` + `numerology_status` (the status
text is preserved verbatim as the pending `method`). Still null — not derivable
from the bios: `source_name_jp`, `source_name_romaji`, `source_link`,
`suggested_style`. Full report: `lanes/bios-normalize/NORMALIZE_BIOS.md`.

## Counts

| | Count |
|---|---|
| Section A universe (canon #1–132) | 132 |
| Excluded — approved book matches (wrestler BECOMES a book character) | 18 |
| Excluded — pending round-2 proposals (bios wait for Mars's ruling) | 3 |
| **Bios in this section** | **111** |
| &nbsp;&nbsp;Numbered / On-Engine (verified birth data, numbers computed) | 79 |
| &nbsp;&nbsp;Unnumbered / numbers-pending (the 32 Originals, no real counterpart) | 32 |

## How the set was derived

Programmatically, from `BOOK_MATCHES.md` (53 approved matches across all sections,
18 of them in Section A) and `BOOK_MATCHES_ROUND2.md` (12 primaries, 3 in Section A).
No guessing: 132 − 18 − 3 = 111. The derivation script and full report live in the
verify-and-complete workdir at `lanes/bios-d4a/D4A_BIOS.md`.

## Excluded — approved book matches (18)

These wrestlers BECOME book characters and do not get standalone bios here.
★ = the book character already has a real story role (Mars's ruling stands).

| # | Wrestler | Becomes (book character) |
|---|---|---|
| 3 | Atsushi Onita | Chainmail ★ |
| 4 | Jinsei Shinzaki | Grixf ★ |
| 6 | Genichiro Tenryu | Ryuji "The Dragon" Tatsu |
| 8 | Jun Akiyama | The Silver Blade |
| 10 | Bruiser Brody | The Yorkshire Grit |
| 16 | Kazuo Yamazaki | Kenji "The Masterpiece" Saito ★ |
| 19 | Akira Maeda | Masato "The Silent Samurai" Iida ★ |
| 20 | Toshiaki Kawada | Machine Tiger ★ |
| 21 | Hayabusa | Rey "La Pluma" Fuego ★ |
| 22 | Mil Mascaras | El Toro de Oro ★ |
| 24 | Shinjiro Ohtani | Hikaru "The Storm" Arashi ★ |
| 25 | CIMA | The Aviator |
| 26 | 小川良成 (VPW2 slot 1) | Silas "The System" ★ |
| 27 | 馳　浩 (VPW2 slot 6) | Cold Frost ★ |
| 30 | 垣原賢人 (VPW2 slot 9) | Gridlock |
| 37 | ジャイアント・キマラ (VPW2 slot 17) | Avalanche |
| 39 | ジョニー・スミス (VPW2 slot 20) | "The London Broker" Heath |
| 98 | アンディ・ザ・ギガント (VPW2 slot 95) | The Titan |

## Excluded — pending round-2 proposals (3)

Bios wait for Mars's ruling on these proposals:

| # | Wrestler | Proposed book character |
|---|---|---|
| 15 | Kendo Ka Shin | Kenji Kaneshiro |
| 34 | Stan Hansen | Aaron Reiner |
| 100 | Abdulla the Butcher | Curtis Bowe |

Note: #9 Akira Taue's round-1 match was REJECTED by Mars (Titus is Titus O'Neil) and
he is not a round-2 primary, so he DOES get a bio here (Emmett Redwood).

## Numbered / On-Engine bios (79)

Numbers computed by Bannon's method (`canon/godwithin/numbered_roster.md`) from the real
counterpart's real birth date and real birth name, with the validated D3 script — all 100
Section A triples re-verified 2026-11-19. Sun sign from birth date only: birth time is
unknown for everyone, so there is no Moon, no Rising, and no full natal chart.

| # | Canon name | Real counterpart | Numbers | Name status | File |
|---|---|---|---|---|---|
| 1 | Gus Oxley | Jun Izumida | LP 5, Exp 11, SU 7 · Scorpio | suggested | `001-gus-oxley.json` |
| 2 | Nevermore | Raven | LP 1, Exp 4, SU 9 · Virgo | suggested | `002-nevermore.json` |
| 5 | Rocco Granite | Hiroyoshi Tenzan | LP 8, Exp 4, SU 8 · Aries | suggested | `005-rocco-granite.json` |
| 7 | Colossus | Big Show | LP 11, Exp 5, SU 2 · Aquarius | APPROVED | `007-colossus.json` |
| 9 | Emmett Redwood | Akira Taue | LP 3, Exp 6, SU 2 · Taurus | suggested | `009-emmett-redwood.json` |
| 11 | Mammoth | Vader | LP 3, Exp 11, SU 4 · Taurus | APPROVED | `011-mammoth.json` |
| 12 | The Hammer | Kenta Kobashi | LP 8, Exp 8, SU 22/4 · Aries | Mars's pick, pending | `012-the-hammer.json` |
| 13 | Emerald Ace | Mitsuharu Misawa | LP 6, Exp 7, SU 9 · Gemini | Mars's pick, pending | `013-emerald-ace.json` |
| 14 | Deke Cannon | Satoshi Kojima | LP 22, Exp 6, SU 5 · Virgo | suggested | `014-deke-cannon.json` |
| 17 | Reno Castellano | Masahiro Chono | LP 9, Exp 4, SU 11/2 · Virgo | suggested | `017-reno-castellano.json` |
| 18 | Tank Malone | Shinya Hashimoto | LP 4, Exp 4, SU 5 · Cancer | suggested | `018-tank-malone.json` |
| 23 | Shadowblade | Great Sasuke | LP 5, Exp 8, SU 5 · Cancer | suggested | `023-shadowblade.json` |
| 28 | Kimo Ashford | マウナケア・モスマン (VPW2 slot 7) | LP 6, Exp 8, SU 9 · Scorpio | suggested | `028-kimo-ashford.json` |
| 29 | Gage Tallis | 高山善廣 (VPW2 slot 8) | LP 5, Exp 1, SU 7 · Virgo | suggested | `029-gage-tallis.json` |
| 31 | Gideon Tallman | ジャイアント馬場 (VPW2 slot 10) | LP 9, Exp 7, SU 22/4 · Aquarius | suggested | `031-gideon-tallman.json` |
| 32 | Boomer Walsh | ボンバー塚本 (VPW2 slot 11) | LP 8, Exp 7, SU 1 · Aries | suggested | `032-boomer-walsh.json` |
| 33 | Jett Sabre | ダディ・ファング・Ｊｒ (VPW2 slot 12) | LP 11, Exp 5, SU 8 · Aquarius | suggested | `033-jett-sabre.json` |
| 35 | Ace Delacroix | ジョニー・エース (VPW2 slot 15) | LP 2, Exp 3, SU 4 · Leo | suggested | `035-ace-delacroix.json` |
| 36 | Rye Donovan | マイク・バートン (VPW2 slot 16) | LP 6, Exp 11, SU 5 · Capricorn | suggested | `036-rye-donovan.json` |
| 38 | Duke Rail | ゲーリー・オブライト (VPW2 slot 19) | LP 6, Exp 3, SU 7 · Taurus | suggested | `038-duke-rail.json` |
| 40 | Bruin | テディ・バリー (VPW2 slot 22) | LP 8, Exp 1, SU 3 · Taurus | suggested | `040-bruin.json` |
| 41 | Professor Edwin Killbrew | プロフェッサー・キル (VPW2 slot 23) | LP 8, Exp 7, SU 3 · Taurus | suggested | `041-professor-edwin-killbrew.json` |
| 42 | Axel Hatchett | 大森隆男 (VPW2 slot 24) | LP 6, Exp 1, SU 11/2 · Libra | suggested | `042-axel-hatchett.json` |
| 43 | Jesse Upchurch | 志賀賢太郎 (VPW2 slot 25) | LP 3, Exp 11, SU 22/4 · Sagittarius | suggested | `043-jesse-upchurch.json` |
| 44 | Dane Ferry | 舟越拓郎 (VPW2 slot 27) | LP 4, Exp 6, SU 8 · Capricorn | suggested | `044-dane-ferry.json` |
| 45 | Drew Anker | 佐久間慶太 (VPW2 slot 28) | LP 7, Exp 11, SU 6 · Leo | suggested | `045-drew-anker.json` |
| 46 | Milo Porter | 小堀茂三 (VPW2 slot 31) | LP 8, Exp 5, SU 5 · Virgo | suggested | `046-milo-porter.json` |
| 47 | Yuma Brave | 仲本勇太 (VPW2 slot 32) | LP 7, Exp 1, SU 6 · Taurus | suggested | `047-yuma-brave.json` |
| 48 | Slim Langford | 長瀬正雄 (VPW2 slot 33) | LP 1, Exp 3, SU 7 · Aquarius | suggested | `048-slim-langford.json` |
| 49 | Everest Dunn | 山田貴史 (VPW2 slot 34) | LP 11, Exp 4, SU 4 · Libra | suggested | `049-everest-dunn.json` |
| 50 | Pike Masterson | 大山仲道 (VPW2 slot 35) | LP 4, Exp 4, SU 7 · Aries | suggested | `050-pike-masterson.json` |
| 51 | Chico Delgado | アミーゴ稲村 (VPW2 slot 36) | LP 3, Exp 4, SU 7 · Pisces | suggested | `051-chico-delgado.json` |
| 52 | Marty Fix | 千葉倫太郎 (VPW2 slot 37) | LP 4, Exp 5, SU 5 · Sagittarius | suggested | `052-marty-fix.json` |
| 53 | Howie Whelan | ゴードン・クライ (VPW2 slot 38) | LP 1, Exp 5, SU 3 · Sagittarius | suggested | `053-howie-whelan.json` |
| 54 | Garth Fields | 村田健一 (VPW2 slot 41) | LP 8, Exp 5, SU 5 · Capricorn | suggested | `054-garth-fields.json` |
| 55 | Brick Saxton | ゴロー斉木 (VPW2 slot 43) | LP 2, Exp 9, SU 7 · Gemini | suggested | `055-brick-saxton.json` |
| 56 | Sonny Mashburn | スコッチ・バーボン (VPW2 slot 44) | LP 2, Exp 8, SU 33/6 · Gemini | suggested | `056-sonny-mashburn.json` |
| 57 | Danny Jester | クレイジー・ジョーカー (VPW2 slot 45) | LP 8, Exp 5, SU 5 · Capricorn | suggested | `057-danny-jester.json` |
| 58 | Marco Danger | マスク・ド・デンジャー (VPW2 slot 46) | LP 5, Exp 9, SU 8 · Scorpio | suggested | `058-marco-danger.json` |
| 59 | Arlo Arsenic | ザ・デスグリーン (VPW2 slot 47) | LP 9, Exp 4, SU 6 · Aries | suggested | `059-arlo-arsenic.json` |
| 60 | Tanner Drake | 谷口龍彦 (VPW2 slot 50) | LP 4, Exp 5, SU 3 · Cancer | suggested | `060-tanner-drake.json` |
| 61 | Ryo Duello | 梶田小次郎 (VPW2 slot 51) | LP 9, Exp 4, SU 33/6 · Scorpio | suggested | `061-ryo-duello.json` |
| 62 | Dr. Felix Marsh | ドクターＪｒ． (VPW2 slot 52) | LP 5, Exp 7, SU 5 · Leo | suggested | `062-dr-felix-marsh.json` |
| 63 | Jack Hyde | ザ・ジャッカル (VPW2 slot 53) | LP 6, Exp 1, SU 4 · Sagittarius | suggested | `063-jack-hyde.json` |
| 64 | Tiberius Quinn | シーザー・マサカド (VPW2 slot 55) | LP 3, Exp 11, SU 6 · Capricorn | suggested | `064-tiberius-quinn.json` |
| 65 | Zephyr Okafor | 風吹春道 (VPW2 slot 57) | LP 5, Exp 5, SU 3 · Taurus | suggested | `065-zephyr-okafor.json` |
| 66 | Damon Wolfe | 我狼 (VPW2 slot 58) | LP 7, Exp 5, SU 4 · Libra | suggested | `066-damon-wolfe.json` |
| 67 | Rudy Wolfe | 下狼 (VPW2 slot 59) | LP 11, Exp 9, SU 9 · Pisces | suggested | `067-rudy-wolfe.json` |
| 68 | Nate Anvil | ミキサー鍛冶郎 (VPW2 slot 60) | LP 5, Exp 4, SU 9 · Gemini | suggested | `068-nate-anvil.json` |
| 69 | Duncan Cane | 竹中雅史 (VPW2 slot 61) | LP 5, Exp 9, SU 11/2 · Pisces | suggested | `069-duncan-cane.json` |
| 70 | Hank Heater | ザ・ラジエター (VPW2 slot 62) | LP 1, Exp 11, SU 11/2 · Aquarius | suggested | `070-hank-heater.json` |
| 71 | Pip Dragoon | ミニ・ドラグーン (VPW2 slot 63) | LP 9, Exp 1, SU 3 · Aquarius | suggested | `071-pip-dragoon.json` |
| 72 | Victor Fang | テディ・ファング (VPW2 slot 65) | LP 9, Exp 6, SU 6 · Cancer | suggested | `072-victor-fang.json` |
| 73 | Orion Bell | スペース・エルウィン (VPW2 slot 68) | LP 9, Exp 6, SU 5 · Virgo | suggested | `073-orion-bell.json` |
| 74 | Pax Delaney | 無乱難波 (VPW2 slot 69) | LP 5, Exp 6, SU 4 · Aquarius | suggested | `074-pax-delaney.json` |
| 75 | Wade Roamer | ＭＩＣＨＩたかもく (VPW2 slot 70) | LP 11, Exp 3, SU 6 · Scorpio | suggested | `075-wade-roamer.json` |
| 76 | Grady Tusk | エイソン猪下 (VPW2 slot 72) | LP 6, Exp 3, SU 4 · Aries | suggested | `076-grady-tusk.json` |
| 77 | Joey Scrapiron | 納村仁志 (VPW2 slot 73) | LP 9, Exp 8, SU 11/2 · Sagittarius | suggested | `077-joey-scrapiron.json` |
| 78 | Rory Tide | 高中恒彦 (VPW2 slot 74) | LP 8, Exp 5, SU 8 · Pisces | suggested | `078-rory-tide.json` |
| 79 | Sampson Rourke | グルジャン・タムウェル (VPW2 slot 75) | LP 8, Exp 7, SU 3 · Capricorn | suggested | `079-sampson-rourke.json` |
| 80 | Remy Lycan | ウォルフ・マン (VPW2 slot 76) | LP 9, Exp 6, SU 6 · Aries | suggested | `080-remy-lycan.json` |
| 81 | Boris Volkov | カサンドラ・ガリレイ (VPW2 slot 78) | LP 6, Exp 9, SU 8 · Virgo | suggested | `081-boris-volkov.json` |
| 82 | Slate Kavanagh | 石塚有司 (VPW2 slot 79) | LP 6, Exp 3, SU 5 · Aquarius | suggested | `082-slate-kavanagh.json` |
| 83 | Kenji Oni | カサンドラ鬼塚 (VPW2 slot 80) | LP 6, Exp 3, SU 3 · Cancer | suggested | `083-kenji-oni.json` |
| 84 | Kai Surge | 池波大吾 (VPW2 slot 81) | LP 3, Exp 1, SU 33/6 · Aquarius | suggested | `084-kai-surge.json` |
| 85 | Mikey Cane | 竹中　充 (VPW2 slot 82) | LP 5, Exp 3, SU 3 · Sagittarius | suggested | `085-mikey-cane.json` |
| 86 | Dario Cruz | 辻原嘉幸 (VPW2 slot 83) | LP 9, Exp 6, SU 3 · Taurus | suggested | `086-dario-cruz.json` |
| 87 | Puck Mallory | 斎藤ナルミ (VPW2 slot 84) | LP 7, Exp 5, SU 2 · Capricorn | suggested | `087-puck-mallory.json` |
| 88 | Sterling Vance | 浦木利克 (VPW2 slot 85) | LP 5, Exp 9, SU 1 · Pisces | suggested | `088-sterling-vance.json` |
| 89 | Rainier Cascade | 滝橋芳信 (VPW2 slot 86) | LP 5, Exp 8, SU 22/4 · Pisces | suggested | `089-rainier-cascade.json` |
| 90 | Lucian Day | 須崎ひかる (VPW2 slot 87) | LP 2, Exp 8, SU 33/6 · Gemini | suggested | `090-lucian-day.json` |
| 91 | Colton Ruckman | ラガー綿内 (VPW2 slot 88) | LP 1, Exp 11, SU 1 · Aquarius | suggested | `091-colton-ruckman.json` |
| 92 | "Handsome" Hugo Vale | ボウ・ラッセン (VPW2 slot 89) | LP 11, Exp 9, SU 7 · Pisces | suggested | `092-handsome-hugo-vale.json` |
| 93 | Moses Stiles | セイラ・シュミット (VPW2 slot 90) | LP 3, Exp 11, SU 5 · Scorpio | suggested | `093-moses-stiles.json` |
| 94 | Chase Poster | 高間宣弘 (VPW2 slot 91) | LP 7, Exp 7, SU 9 · Aries | suggested | `094-chase-poster.json` |
| 95 | Reed Cassidy | 笹木場一成 (VPW2 slot 92) | LP 1, Exp 7, SU 1 · Cancer | suggested | `095-reed-cassidy.json` |
| 96 | Blaze Madsen | マイク・ケアンズ (VPW2 slot 93) | LP 3, Exp 5, SU 6 · Sagittarius | suggested | `096-blaze-madsen.json` |
| 97 | Thaddeus Ballot | ニクソン・ブレイシー (VPW2 slot 94) | LP 9, Exp 6, SU 3 · Scorpio | suggested | `097-thaddeus-ballot.json` |
| 99 | Kukulkan | アステカ・ドラグーン (VPW2 slot 96) | LP 1, Exp 3, SU 5 · Sagittarius | suggested | `099-kukulkan.json` |

## Unnumbered / numbers-pending bios (32 — the Originals)

Identical blank CAW templates (190 cm / 100 kg, same appearance, same moveset file) with
no real counterpart. No birth data was invented and no numbers computed — the numerology
stays pending Mars's assignment. The personas are starting points built from the suggested
names only; Mars may rename these wholesale once they are customized.

| # | Canon name | Original | Numbers | File |
|---|---|---|---|---|
| 101 | Marcus Reyes | オリジナルA (VPW2 slot 98) — blank CAW template | numbers-pending | `101-marcus-reyes.json` |
| 102 | Jagger Sloane | オリジナルB (VPW2 slot 99) — blank CAW template | numbers-pending | `102-jagger-sloane.json` |
| 103 | Wreckage | オリジナルC (VPW2 slot 100) — blank CAW template | numbers-pending | `103-wreckage.json` |
| 104 | Luis Vega | オリジナルD (VPW2 slot 101) — blank CAW template | numbers-pending | `104-luis-vega.json` |
| 105 | "Bulldozer" Benny Dugan | オリジナルE (VPW2 slot 102) — blank CAW template | numbers-pending | `105-bulldozer-benny-dugan.json` |
| 106 | Vinnie Caruso | オリジナルF (VPW2 slot 103) — blank CAW template | numbers-pending | `106-vinnie-caruso.json` |
| 107 | Bedlam | オリジナルG (VPW2 slot 104) — blank CAW template | numbers-pending | `107-bedlam.json` |
| 108 | Otto Kessler | オリジナルH (VPW2 slot 105) — blank CAW template | numbers-pending | `108-otto-kessler.json` |
| 109 | Boyd Hollis | オリジナルI (VPW2 slot 106) — blank CAW template | numbers-pending | `109-boyd-hollis.json` |
| 110 | "Lightning" Leo Frost | オリジナルJ (VPW2 slot 107) — blank CAW template | numbers-pending | `110-lightning-leo-frost.json` |
| 111 | Amos Beckett | オリジナルK (VPW2 slot 108) — blank CAW template | numbers-pending | `111-amos-beckett.json` |
| 112 | Torpedo | オリジナルL (VPW2 slot 109) — blank CAW template | numbers-pending | `112-torpedo.json` |
| 113 | Dmitri Sokolov | オリジナルM (VPW2 slot 110) — blank CAW template | numbers-pending | `113-dmitri-sokolov.json` |
| 114 | Harlan Boone | オリジナルN (VPW2 slot 111) — blank CAW template | numbers-pending | `114-harlan-boone.json` |
| 115 | "Midnight" Miles Serrano | オリジナルO (VPW2 slot 112) — blank CAW template | numbers-pending | `115-midnight-miles-serrano.json` |
| 116 | Fabian Locke | オリジナルP (VPW2 slot 113) — blank CAW template | numbers-pending | `116-fabian-locke.json` |
| 117 | Gale | オリジナルA (VPW2 slot 114) — blank CAW template | numbers-pending | `117-gale.json` |
| 118 | Yusuf Demir | オリジナルB (VPW2 slot 115) — blank CAW template | numbers-pending | `118-yusuf-demir.json` |
| 119 | Barnaby Wexler | オリジナルC (VPW2 slot 116) — blank CAW template | numbers-pending | `119-barnaby-wexler.json` |
| 120 | "Concrete" Carl Braddock | オリジナルD (VPW2 slot 117) — blank CAW template | numbers-pending | `120-concrete-carl-braddock.json` |
| 121 | Orlando Fuentes | オリジナルE (VPW2 slot 118) — blank CAW template | numbers-pending | `121-orlando-fuentes.json` |
| 122 | Uproar | オリジナルF (VPW2 slot 119) — blank CAW template | numbers-pending | `122-uproar.json` |
| 123 | Stellan Marlowe | オリジナルG (VPW2 slot 120) — blank CAW template | numbers-pending | `123-stellan-marlowe.json` |
| 124 | Marv Deluca | オリジナルH (VPW2 slot 121) — blank CAW template | numbers-pending | `124-marv-deluca.json` |
| 125 | "Showtime" Simon Pryce | オリジナルI (VPW2 slot 122) — blank CAW template | numbers-pending | `125-showtime-simon-pryce.json` |
| 126 | Terrence Ashby | オリジナルJ (VPW2 slot 123) — blank CAW template | numbers-pending | `126-terrence-ashby.json` |
| 127 | Maelstrom | オリジナルK (VPW2 slot 124) — blank CAW template | numbers-pending | `127-maelstrom.json` |
| 128 | Kenzo Mori | オリジナルL (VPW2 slot 125) — blank CAW template | numbers-pending | `128-kenzo-mori.json` |
| 129 | Declan O'Brien | オリジナルM (VPW2 slot 126) — blank CAW template | numbers-pending | `129-declan-obrien.json` |
| 130 | "Rocket" Robbie Lane | オリジナルN (VPW2 slot 127) — blank CAW template | numbers-pending | `130-rocket-robbie-lane.json` |
| 131 | Emilio Navarro | オリジナルO (VPW2 slot 128) — blank CAW template | numbers-pending | `131-emilio-navarro.json` |
| 132 | Monolith | オリジナルP (VPW2 slot 129) — blank CAW template | numbers-pending | `132-monolith.json` |

## Caveats carried (summary)

Every caveat below also appears in the affected bio file(s). See the D2 report
(`lanes/bios-numbers/BIRTH_NUMBERS_001-132.md` §5–§7) for the full record.

- **#54 and #57 are the same person** (Keiji Muto / The Great Muta) — same birth data,
  same numbers (LP 8, Exp 5, SU 5, Capricorn), two canon entries. Said so in both bios.
- **#64 / #73 swap risk** (Magnum Tokyo vs Super Delfin): ja.wiki's stable order is
  trusted but not proven. If swapped, the two trade birth data and numbers. Flagged in both bios.
- **#58 Liger date dispute:** Nov 10 vs Nov 30, 1964 — using Nov 10. If Nov 30 is right,
  LP becomes 7 and the sun sign becomes Sagittarius.
- **#22 Mil Mascaras birth year disputed** — but #22 is an approved book match (El Toro de
  Oro), so he has no bio here. The dispute is recorded in the D2 report, not lost.
- **One-day date conflicts:** #79 (Jan 11 vs 12), #89 (Mar 12 vs 13), #91 (Jan 30 vs 31),
  #97 (Nov 20 vs 21) — the value used and the LP consequence of the rival date are in each bio.
- **Name conflicts:** #74 Yoshikuni vs Yoshinori Kimura (using Yoshikuni); #96 'Mark Robert
  Kerr' middle name unverified (using Mark Kerr); #33 'Dory Ernest Funk' variant; #35 middle
  name Hodger; #72 'Terrence' vs Terrance; #92 'Sebastian' vs Sebastiaan; #54/#57 'Mutoh'
  vs Muto; #78 'Kohsaka' vs Kosaka; #75 'Takeo' vs Takao.
- **Master-part entries (Mars-call territory):** 29 entries in Section A have a name part
  passing through a master number. The standard-method Expression is stored; the alternative
  Expression if Mars makes the Guido-style keep-the-master call is in each bio's
  `master_part_alternative` field and caveats. It changes the final Expression for #1 (11→2),
  #9 (6→33), #11 (11→2), and #44 (6→33); for the rest the final Expression is the same either way.
- **Weak sources** (kept, flagged): #9, #12, #13, #29, #32, #40, #41, #48, #51, #73, #74, #93, #97.
- **#81 renamed:** 'Cassian Thorne' collided with a core book character; renamed Boris Volkov 2026-11-19.
- **Birth-name drivers:** #51 Kanji Inoki, #52 Kwak Kwang-Woong, #60 Go Yong-Il, #88 Masaharu
  Funaki, #89 Kazuo Takahashi — the numbers use the birth name, not the ring name.
- **#7 Colossus and #11 Mammoth are APPROVED by Mars (2026-11-19).** #12 The Hammer and
  #13 Emerald Ace are Mars's morning picks, pending his ruling. All other names are v2
  suggestions pending his approval — nothing here is canon until he says so.

## File format

One JSON file per wrestler, named `<canon-number>-<slug>.json`. Fields: `canon_number`,
`canon_name`, `canon_name_status`, `section`, `source_identity`, `vpw2_slot`, `vpw2_stable`,
`size`, `book_match` / `book_match_note`, `group`, `real_counterpart` (name, ring identity,
birth date, birthplace where recorded), `bio` (persona, real-life grounding, numerology
reading), `numerology` (LP/Exp/SU + sun sign + method + working + master-part alternative),
`sources`, `caveats`. Originals carry `numerology: null` and a `numerology_status` of
numbers-pending.
