# Birth Data + Numbers — Entries 1–132 (Section A)

Bannon canon program — birth-data + numbers lane. Generated 2026-11-19 from
`birth_data.json` (100 verified birth records) + the D3 validated computation
engine (`lanes/bookchar-numbers/bannon_numbers.py`). No bios written here;
nothing committed. Source list: `~/workspace/grok-declined-items/CANONIZATION_LIST.md`
(Section 1 Hidden 25 + Section 2 VPW2 remainder). v2 suggested canon names from
`~/workspace/bannon-verify-and-complete/CANON_NAMES_SUGGESTIONS.md` (suggestions
only — nothing is canon until Mars approves it).

## 0. Method validation — PASS (4/4 reproduced)

Method: `canon/godwithin/numbered_roster.md`, section "How the numbers were
computed (Bannon's method)" (repo mhvnsnt/Bannon). Computed with the D3
validated script (`lanes/bookchar-numbers/bannon_numbers.py`), re-run in this
lane as a sanity check — 4/4 PASS:

| Numbered character | Real counterpart | Birth data (looked up, not from memory) | Computed (LP, Exp, SU) | Expected |
|---|---|---|---|---|
| Perk Spangled | Kurt Steven Angle | Dec 9, 1968 | (9, 5, 1) | (9, 5, 1) — MATCH |
| Stone Core | Steven James Anderson | Dec 18, 1964 | (5, 7, 1) | (5, 7, 1) — MATCH |
| O. Godd Damme | Robert Szatkowski | Dec 18, 1970 | (2, 7, 9) | (2, 7, 9) — MATCH |
| Wildebeest | Terrance Guido Gerin | Oct 7, 1975 | (3, 22, 7) with Mars's keep-11 call on "Guido" | (3, 22, 7) — MATCH |

Method summary:

- **Life Path (LP):** reduce birth month, day, year SEPARATELY to single digits,
  add, reduce again. Master numbers 11/22/33 kept if the FINAL total lands on one.
- **Expression (Exp):** Pythagorean 1–9 letter chart (1=A,J,S; 2=B,K,T; 3=C,L,U;
  4=D,M,V; 5=E,N,W; 6=F,O,X; 7=G,P,Y; 8=H,Q,Z; 9=I,R). Sum each name part
  separately, reduce each part to a single digit, add parts, reduce again. Master
  kept if the FINAL total lands on one.
- **Soul Urge (SU):** sum only vowels (A,E,I,O,U) in the full name, reduce. If the
  reduction passes through a master number it is noted as e.g. 11/2, with the
  reduced digit stored.
- **Sun sign:** standard tropical zodiac date ranges from the birth date.
  **Birth time is unknown for all 100 entries — sun sign only; no full natal chart
  is possible.** (No birth times were invented.)
- **Wildebeest exception NOT applied here:** the standard method gives Gerin Exp 4;
  Exp 22 needs Mars's special keep-11 call on "Guido". That call was made for the
  Wildebeest only. All 100 entries below use the STANDARD method. Entries whose
  name parts pass through a master number (the same situation as "Guido") are
  flagged MASTER-PART in the table and listed in §5 with the alternative Exp Mars
  would get if he made the same keep-11 call for them — his call, not assumed.
- The C++ GematriaCalculator's A=1..Z=26 ordinal mapping is NOT this method (it
  feeds a physics multiplier only) and was not used.

## Counts

- **100 entries with verified birth data** (entries 1–100) — numbers computed.
- **32 NO-SOURCE entries** (entries 101–132, the Originals — blank CAW templates,
  no real counterpart) — numbers pending Mars's assignment.
- **29 of the 100** have a name part passing through a master number
  (MASTER-PART, §5) — Mars-call territory.
- **#54 and #57 are the same person** (Keiji Muto / The Great Muta) — same birth
  data, same numbers, two canon entries.

## Conventions (Mars rules on disputes)

- **Birth name drives Exp/SU**, not the later/ring name: #19 Go Il-myeong (not
  Akira Maeda), #51 Kanji Inoki (not Antonio Inoki; later Muhammad Hussain Inoki),
  #52 Kwak Kwang-Woong (not Mitsuo Yoshida), #60 Go Yong-Il (not Tatsuhito
  Takaiwa), #88 Masaharu Funaki (not Masakatsu Funaki), #89 Kazuo Takahashi (not
  Yoshiki Takahashi).
- **Japanese romanization:** EN Wikipedia article-title romanization, macrons
  stripped. "Muto" not "Mutoh" (#54); "Kosaka" not "Kohsaka" (#78). Spelling
  changes the Expression number — flagged where it matters.
- **Accents stripped:** Andre Rene Roussimoff (#98), Juan Manuel Gonzalez Barron (#62).
- **Suffixes excluded:** II (#7 Wight, #34 Hansen), Jr. (#36 Polchlopek, #33 Dory Funk Jr.),
  Sr. (#40 Gordy).
- **Hyphenated names are ONE part** (D3 convention — hyphen ignored, letters summed
  together): #19 "Il-myeong", #52 "Kwang-Woong".
- **Russian patronymics included as name parts** (part of the full legal name):
  #80 Amanulayevich, #81 Aleksandrovich.
- **Mexican double surnames both count as parts:** #62 Gonzalez + Barron.
- **Middle names included where verified** (#2 Anthony, #7 Paul Donald Wight (II excluded),
  #10 Frank Donald Goodish, #11 Leon Allen White, #33 Dorrance Earnest Funk,
  #34 John Stanley Hansen, #35 John Hodger Laurinaitis, #38 Gary Mitchell Albright,
  #39 John Robert Hindley, #40 Terry Ray Gordy, #41 Steven Franklin Williams,
  #56 Scott Michael Norton, #70 Michael Lee Alfonso, #72 Terrance Dee Funk,
  #76 Enson Shoji Inoue, #100 Lawrence Robert Shreve). RVD's middle name is NOT
  Alexander (his own statement + Mars's call) — Robert Szatkowski, no middle name.

## Table 1 — Entries 1–100 (birth data verified, numbers computed)

Triple = (Life Path, Expression, Soul Urge). SU shown as e.g. 11/2 where its
reduction passes through a master number. Source links point at the page the
birth date was taken from.

| # | Original identity | v2 suggested canon name | Real name | Birth date | Source | Triple (LP, Exp, SU) | Sun sign | Notes |
|---|---|---|---|---|---|---|---|---|
| 1 | Jun Izumida | Gus Oxley | Jun Izumida | 1965-10-28 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Jun_Izumida) | (5, 11, 7) | Scorpio | MASTER-PART: 'Izumida' 38->11->2; Exp is master 11 |
| 2 | Raven | Nevermore | Scott Anthony Levy | 1964-09-08 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Raven_(wrestler)) | (1, 4, 9) | Virgo |  |
| 3 | Atsushi Onita | Silas Vane | Atsushi Onita | 1957-10-25 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Atsushi_Onita) | (3, 3, 11/2) | Scorpio | SU passes through master (11/2, raw 29) |
| 4 | Jinsei Shinzaki | Ezra Pilgrim | Kensuke Shinzaki | 1966-12-02 | [accelerator3359.com](https://www.accelerator3359.com/Wrestling/bios/shinzaki.html) | (9, 3, 5) | Sagittarius |  |
| 5 | Hiroyoshi Tenzan | Rocco Granite | Hiroyoshi Yamamoto | 1971-03-23 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Hiroyoshi_Tenzan) | (8, 4, 8) | Aries |  |
| 6 | Genichiro Tenryu | Daito Kurogane | Genichiro Shimada | 1950-02-02 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Genichiro_Tenryu) | (1, 8, 4) | Aquarius |  |
| 7 | Big Show | **Colossus** (APPROVED by Mars) | Paul Donald Wight | 1972-02-08 | [televisionstats.com](https://televisionstats.com/a/paul-wight) | (11, 5, 2) | Aquarius | LP is master 11; Fire Pro FAQ says 1971 — game error |
| 8 | Jun Akiyama | Cade Rampart | Jun Akiyama | 1969-10-09 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Jun_Akiyama) | (8, 7, 6) | Libra | one JP birthdays page says Oct 2 |
| 9 | Akira Taue | Emmett Redwood | Akira Taue | 1961-05-08 | [wiki-gateway.eudic.net](https://wiki-gateway.eudic.net/wikipedia_en/Akira_Taue.html) | (3, 6, 2) | Taurus | MASTER-PART: 'Akira' 22->4; MASTER-PART: 'Taue' 11->2 |
| 10 | Bruiser Brody | Bruno Feral | Frank Donald Goodish | 1946-06-18 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Bruiser_Brody) | (8, 6, 11/2) | Gemini | SU passes through master (11/2, raw 29) |
| 11 | Vader | **Mammoth** (APPROVED by Mars) | Leon Allen White | 1955-05-14 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Big_Van_Vader) | (3, 11, 4) | Taurus | MASTER-PART: 'White' 29->11->2; Exp is master 11; NOT Oct 14, 1955 / Oct 15, 1956 |
| 12 | Kenta Kobashi | **The Hammer** (Mars's pick, pending ruling) | Kenta Kobashi | 1967-03-27 | [wiki-gateway.eudic.net](https://wiki-gateway.eudic.net/wikipedia_en/Kenta_Kobashi.html) | (8, 8, 22/4) | Aries | MASTER-PART: 'Kobashi' 29->11->2; SU passes through master (22/4, raw 22) |
| 13 | Mitsuharu Misawa | **Emerald Ace** (Mars's pick, pending ruling) | Mitsuharu Misawa | 1962-06-18 | [prowrestlingstories.com](https://prowrestlingstories.com/pro-wrestling-stories/mitsuharu-misawa/) | (6, 7, 9) | Gemini |  |
| 14 | Satoshi Kojima | Deke Cannon | Satoshi Kojima | 1970-09-14 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Satoshi_Kojima) | (22, 6, 5) | Virgo | LP is master 22 |
| 15 | Kendo Ka Shin | Ronin Sato | Tokimitsu Ishizawa | 1968-08-05 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Kendo_Kashin) | (1, 8, 11/2) | Leo | MASTER-PART: 'Tokimitsu' 38->11->2; SU passes through master (11/2, raw 47); NOT Aug 8 |
| 16 | Kazuo Yamazaki | Vic Scalpel | Kazuo Yamazaki | 1962-08-15 | [wiki-gateway.eudic.net](https://wiki-gateway.eudic.net/wikipedia_en/Kazuo_Yamazaki.html) | (5, 8, 22/4) | Leo | MASTER-PART: 'Yamazaki' 33->6; SU passes through master (22/4, raw 22) |
| 17 | Masahiro Chono | Reno Castellano | Masahiro Chono | 1963-09-17 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Masahiro_Chono) | (9, 4, 11/2) | Virgo | SU passes through master (11/2, raw 29) |
| 18 | Shinya Hashimoto | Tank Malone | Shinya Hashimoto | 1965-07-03 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Shinya_Hashimoto) | (4, 4, 5) | Cancer |  |
| 19 | Akira Maeda | Soren Voss | Go Il-myeong | 1959-01-24 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Akira_Maeda) | (4, 5, 8) | Aquarius |  |
| 20 | Toshiaki Kawada | Slade Mercer | Toshiaki Kawada | 1963-12-08 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Toshiaki_Kawada) | (3, 7, 1) | Sagittarius | MASTER-PART: 'Toshiaki' 38->11->2 |
| 21 | Hayabusa | Hayden Gale | Eiji Ezaki | 1968-11-29 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Eiji_Ezaki) | (1, 4, 11/2) | Sagittarius | SU passes through master (11/2, raw 38) |
| 22 | Mil Mascaras | Rio Mascaro | Aaron Rodriguez Arellano | 1942-07-15 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Mil_Mascaras) | (2, 7, 8) | Cancer | MASTER-PART: 'Aaron' 22->4; MASTER-PART: 'Arellano' 33->6; birth year disputed — 1938/1941/1944 also listed |
| 23 | Great Sasuke | Shadowblade | Masanori Murakawa | 1969-07-18 | [en.wikipedia.org](https://en.wikipedia.org/wiki/The_Great_Sasuke) | (5, 8, 5) | Cancer |  |
| 24 | Shinjiro Ohtani | Dex Flynn | Shinjiro Ohtani | 1972-07-21 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Shinjiro_Otani) | (11, 7, 4) | Cancer | LP is master 11; EN Wikipedia spells Otani (not Ohtani) |
| 25 | CIMA | Rex Coyle | Nobuhiko Oshima | 1977-11-15 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Nobuhiko_Oshima) | (5, 7, 4) | Scorpio | MASTER-PART: 'Oshima' 29->11->2 |
| 26 | 小川良成 (VPW2 slot 1) = Yoshinari Ogawa | Deacon Holt | Yoshinari Ogawa | 1966-11-02 | [wikiwand.com](https://www.wikiwand.com/en/Yoshinari_Ogawa) | (8, 3, 33/6) | Scorpio | SU passes through master (33/6, raw 33) |
| 27 | 馳　浩 (VPW2 slot 6) = Hiroshi Hase | Alden North | Hiroshi Hase | 1961-05-05 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Hiroshi_Hase) | (9, 11, 3) | Taurus | Exp is master 11 |
| 28 | マウナケア・モスマン (VPW2 slot 7) = Maunakea Mossman / Taiyo Kea | Kimo Ashford | Maunakea Mossman | 1975-11-18 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Taiy%C5%8D_Kea) | (6, 8, 9) | Scorpio | MASTER-PART: 'Maunakea' 22->4; MASTER-PART: 'Mossman' 22->4 |
| 29 | 高山善廣 (VPW2 slot 8) = Yoshihiro Takayama | Gage Tallis | Yoshihiro Takayama | 1966-09-19 | [gamefaqs.gamespot.com](https://gamefaqs.gamespot.com/ps/197349-fire-prowrestling-g/faqs/13057) | (5, 1, 7) | Virgo |  |
| 30 | 垣原賢人 (VPW2 slot 9) = Masahito Kakihara | Sal Grinder | Masahito Kakihara | 1972-04-29 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Masahito_Kakihara) | (7, 11, 11/2) | Taurus | MASTER-PART: 'Kakihara' 33->6; SU passes through master (11/2, raw 29); Exp is master 11 |
| 31 | ジャイアント馬場 (VPW2 slot 10) = Giant Baba | Gideon Tallman | Shohei Baba | 1938-01-23 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Giant_Baba) | (9, 7, 22/4) | Aquarius | SU passes through master (22/4, raw 22) |
| 32 | ボンバー塚本 (VPW2 slot 11) = Jumbo Tsuruta | Boomer Walsh | Tomomi Tsuruta | 1951-03-25 | [wiki-gateway.eudic.net](https://wiki-gateway.eudic.net/wikipedia_en/Jumbo_Tsuruta.html) | (8, 7, 1) | Aries |  |
| 33 | ダディ・ファング・Ｊｒ (VPW2 slot 12) = Dory Funk Jr. | Jett Sabre | Dorrance Earnest Funk | 1941-02-03 | [en.wikipedia.org](https://en.wikipedia.org/w/index.php?title=Dory_Funk_Jr.&mobileaction=toggle_view_mobile) | (11, 5, 8) | Aquarius | LP is master 11; variant 'Dory Ernest Funk' exists |
| 34 | スタン・ハンセン (VPW2 slot 13) = Stan Hansen | "Lariat" Lou Callahan | John Stanley Hansen | 1949-08-29 | [puroresusystem.fandom.com](https://puroresusystem.fandom.com/wiki/Stan_Hansen) | (6, 6, 9) | Virgo |  |
| 35 | ジョニー・エース (VPW2 slot 15) = Johnny Ace | Ace Delacroix | John Hodger Laurinaitis | 1962-07-31 | [puroresusystem.fandom.com](https://puroresusystem.fandom.com/wiki/Johnny_Ace) | (2, 3, 4) | Leo | accelerator3359 lists just John Laurinaitis |
| 36 | マイク・バートン (VPW2 slot 16) = Mike Barton / Bart Gunn | Rye Donovan | Michael Polchlopek | 1965-12-27 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Bart_Gunn) | (6, 11, 5) | Capricorn | MASTER-PART: 'Michael' 33->6; Exp is master 11 |
| 37 | ジャイアント・キマラ (VPW2 slot 17) = Giant Kimala / Uganda | Bram Massaro | Benjamin Peacock | 1964-02-19 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Giant_Kimala) | (5, 5, 9) | Pisces |  |
| 38 | ゲーリー・オブライト (VPW2 slot 19) = Gary Albright | Duke Rail | Gary Mitchell Albright | 1963-05-18 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Gary_Albright) | (6, 3, 7) | Taurus |  |
| 39 | ジョニー・スミス (VPW2 slot 20) = Johnny Smith | Cole Forge | John Robert Hindley | 1965-08-07 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Johnny_Smith_(wrestler)) | (9, 4, 4) | Leo | MASTER-PART: 'Robert' 33->6; ProFightDB says Aug 6 |
| 40 | テディ・バリー (VPW2 slot 22) = Terry Gordy | Bruin | Terry Ray Gordy | 1961-04-23 | [wiki.lexgopc.com](http://wiki.lexgopc.com/index.php?title=Terry_Gordy&oldid=1014172) | (8, 1, 3) | Taurus | MASTER-PART: 'Gordy' 33->6 |
| 41 | プロフェッサー・キル (VPW2 slot 23) = Dr. Death Steve Williams | Professor Edwin Killbrew | Steven Franklin Williams | 1960-05-14 | [en-academic.com](https://en-academic.com/dic.nsf/enwiki/915339/) | (8, 7, 3) | Taurus | MASTER-PART: 'Steven' 22->4 |
| 42 | 大森隆男 (VPW2 slot 24) = Takao Omori | Axel Hatchett | Takao Omori | 1969-10-16 | [accelerator3359.com](https://www.accelerator3359.com/Wrestling/bios/omori.html) | (6, 1, 11/2) | Libra | SU passes through master (11/2, raw 29); accelerator lists real name unknown; kanji name universal |
| 43 | 志賀賢太郎 (VPW2 slot 25) = Kentaro Shiga | Jesse Upchurch | Kentaro Shiga | 1974-12-06 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Kentaro_Shiga) | (3, 11, 22/4) | Sagittarius | SU passes through master (22/4, raw 22); Exp is master 11 |
| 44 | 舟越拓郎 (VPW2 slot 27) = Tatsumi Fujinami | Dane Ferry | Tatsumi Fujinami | 1953-12-28 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Tatsumi_Fujinami) | (4, 6, 8) | Capricorn | MASTER-PART: 'Tatsumi' 22->4; MASTER-PART: 'Fujinami' 38->11->2; real-name kanji differs from ring-name kanji, same reading |
| 45 | 佐久間慶太 (VPW2 slot 28) = Kensuke Sasaki | Drew Anker | Kensuke Sasaki | 1966-08-04 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Kensuke_Sasaki) | (7, 11, 6) | Leo | Exp is master 11 |
| 46 | 小堀茂三 (VPW2 slot 31) = Shiro Koshinaka | Milo Porter | Shiro Koshinaka | 1958-09-03 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Shiro_Koshinaka) | (8, 5, 5) | Virgo | MASTER-PART: 'Shiro' 33->6 |
| 47 | 仲本勇太 (VPW2 slot 32) = Yuji Nagata | Yuma Brave | Yuji Nagata | 1968-04-24 | [profightdb.com](http://www.profightdb.com/wrestlers/yuji-nagata-676.html?prom_id=492) | (7, 1, 6) | Taurus |  |
| 48 | 長瀬正雄 (VPW2 slot 33) = Manabu Nakanishi | Slim Langford | Manabu Nakanishi | 1967-01-22 | [actoragecheck.com](https://www.actoragecheck.com/movie/Tatsutoshi-Goto/NJPW-Wrestling-Dontaku-2001/782381) | (1, 3, 7) | Aquarius |  |
| 49 | 山田貴史 (VPW2 slot 34) = Tadao Yasuda | Everest Dunn | Tadao Yasuda | 1963-10-09 | [encyclopedia.thefreedictionary.com](https://encyclopedia.thefreedictionary.com/Tadao+Yasuda) | (11, 4, 4) | Libra | LP is master 11 |
| 50 | 大山仲道 (VPW2 slot 35) = Naoya Ogawa | Pike Masterson | Naoya Ogawa | 1968-03-31 | [accelerator3359.com](http://www.accelerator3359.com/Wrestling/bios/ogawa.html) | (4, 4, 7) | Aries |  |
| 51 | アミーゴ稲村 (VPW2 slot 36) = Antonio Inoki | Chico Delgado | Kanji Inoki | 1943-02-20 | [xrthnty.blogspot.com](https://xrthnty.blogspot.com/2019/04/antonio-inoki.html) | (3, 4, 7) | Pisces |  |
| 52 | 千葉倫太郎 (VPW2 slot 37) = Riki Choshu | Marty Fix | Kwak Kwang-Woong | 1951-12-03 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Riki_Choshu) | (4, 5, 5) | Sagittarius |  |
| 53 | ゴードン・クライ (VPW2 slot 38) = Don Frye | Howie Whelan | Donald Frye | 1965-11-23 | [encyclopedia.thefreedictionary.com](https://encyclopedia.thefreedictionary.com/Don+Frye) | (1, 5, 3) | Sagittarius |  |
| 54 | 村田健一 (VPW2 slot 41) = Keiji Mutoh | Garth Fields | Keiji Muto | 1962-12-23 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Keiji_Mutoh) | (8, 5, 5) | Capricorn | 'Mutoh' spelling would change Exp |
| 55 | ゴロー斉木 (VPW2 slot 43) = Hiro Saito | Brick Saxton | Hiroyuki Saito | 1961-05-25 | [puroresusystem.fandom.com](https://puroresusystem.fandom.com/wiki/Hiro_Saito) | (2, 9, 7) | Gemini |  |
| 56 | スコッチ・バーボン (VPW2 slot 44) = Scott Norton | Sonny Mashburn | Scott Michael Norton | 1961-06-15 | [thesmackdownhotel.com](https://www.thesmackdownhotel.com/wrestlers/scott-norton) | (2, 8, 33/6) | Gemini | MASTER-PART: 'Michael' 33->6; MASTER-PART: 'Norton' 33->6; SU passes through master (33/6, raw 33) |
| 57 | クレイジー・ジョーカー (VPW2 slot 45) = The Great Muta | Danny Jester | Keiji Muto | 1962-12-23 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Keiji_Mutoh) | (8, 5, 5) | Capricorn | same person as #54 (Keiji Muto) |
| 58 | マスク・ド・デンジャー (VPW2 slot 46) = Jushin Thunder Liger | Marco Danger | Keiichi Yamada | 1964-11-10 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Jushin_Liger) | (5, 9, 8) | Scorpio | DATE CONFLICT: Wikipedia Nov 10 vs puroresucentral/TCDB Nov 30 |
| 59 | ザ・デスグリーン (VPW2 slot 47) = El Samurai | Arlo Arsenic | Osamu Matsuda | 1966-04-19 | [profightdb.com](http://www.profightdb.com/wrestlers/el-samurai-615.html?prom_id=40&year=2004&res=100) | (9, 4, 6) | Aries |  |
| 60 | 谷口龍彦 (VPW2 slot 50) = Tatsuhito Takaiwa | Tanner Drake | Go Yong-Il | 1972-07-05 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Tatsuhito_Takaiwa) | (4, 5, 3) | Cancer |  |
| 61 | 梶田小次郎 (VPW2 slot 51) = Koji Kanemoto | Ryo Duello | Koji Kanemoto | 1966-10-31 | [accelerator3359.com](http://www.accelerator3359.com/Wrestling/bios/kanemoto.html) | (9, 4, 33/6) | Scorpio | SU passes through master (33/6, raw 33); Zainichi Korean descent; no Korean birth name public |
| 62 | ドクターＪｒ． (VPW2 slot 52) = Dr. Wagner Jr. | Dr. Felix Marsh | Juan Manuel Gonzalez Barron | 1965-08-12 | [wikiless.privhub.space](https://wikiless.privhub.space/w/index.php?title=Dr._Wagner_Jr.&oldid=1356567138) | (5, 7, 5) | Leo |  |
| 63 | ザ・ジャッカル (VPW2 slot 53) = Tiger Mask (Satoru Sayama) | Jack Hyde | Satoru Sayama | 1957-11-27 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Satoru_Sayama) | (6, 1, 4) | Sagittarius | MASTER-PART: 'Satoru' 22->4 |
| 64 | シーザー・マサカド (VPW2 slot 55) = Magnum Tokyo | Tiberius Quinn | Katsumasa Kuroki | 1973-01-09 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Magnum_Tokyo) | (3, 11, 6) | Capricorn | Exp is master 11; SWAP RISK with #73 — see notes |
| 65 | 風吹春道 (VPW2 slot 57) = Kodo Fuyuki | Zephyr Okafor | Hiromichi Fuyuki | 1960-05-11 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Kodo_Fuyuki) | (5, 5, 3) | Taurus | MASTER-PART: 'Hiromichi' 65->11->2 |
| 66 | 我狼 (VPW2 slot 58) = Jado | Damon Wolfe | Shoji Akiyoshi | 1968-09-28 | [fmwwrestling.us](http://fmwwrestling.us/Profiles.html) | (7, 5, 4) | Libra |  |
| 67 | 下狼 (VPW2 slot 59) = Gedo | Rudy Wolfe | Keiji Takayama | 1969-02-20 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Gedo_(wrestler)) | (11, 9, 9) | Pisces | LP is master 11 |
| 68 | ミキサー鍛冶郎 (VPW2 slot 60) = Mr. Gannosuke | Nate Anvil | Masashi Honda | 1968-06-20 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Mr._Gannosuke) | (5, 4, 9) | Gemini |  |
| 69 | 竹中雅史 (VPW2 slot 61) = Masato Tanaka | Duncan Cane | Masato Tanaka | 1973-02-28 | [fmwwrestling.us](http://fmwwrestling.us/Profiles.html) | (5, 9, 11/2) | Pisces | SU passes through master (11/2, raw 11) |
| 70 | ザ・ラジエター (VPW2 slot 62) = Mike Awesome | Hank Heater | Michael Lee Alfonso | 1965-01-24 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Mike_Awesome) | (1, 11, 11/2) | Aquarius | MASTER-PART: 'Michael' 33->6; SU passes through master (11/2, raw 38); Exp is master 11 |
| 71 | ミニ・ドラグーン (VPW2 slot 63) = Dragon Kid | Pip Dragoon | Nobuyoshi Nakamura | 1976-02-02 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Dragon_Kid) | (9, 1, 3) | Aquarius | MASTER-PART: 'Nobuyoshi' 47->11->2 |
| 72 | テディ・ファング (VPW2 slot 65) = Terry Funk | Victor Fang | Terrance Dee Funk | 1944-06-30 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Terry_Funk) | (9, 6, 6) | Cancer |  |
| 73 | スペース・エルウィン (VPW2 slot 68) = Super Delfin | Orion Bell | Hiroto Wakita | 1967-09-22 | [thesmackdownhotel.com](https://www.thesmackdownhotel.com/wrestlers/super-delfin) | (9, 6, 5) | Virgo | SWAP RISK with #64 — see notes |
| 74 | 無乱難波 (VPW2 slot 69) = Gran Naniwa | Pax Delaney | Yoshikuni Kimura | 1977-02-15 | [thesmackdownhotel.com](https://www.thesmackdownhotel.com/wrestlers/gran-naniwa) | (5, 6, 4) | Aquarius | NAME CONFLICT: Yoshikuni vs Yoshinori Kimura |
| 75 | ＭＩＣＨＩたかもく (VPW2 slot 70) = Taka Michinoku | Wade Roamer | Takao Yoshida | 1973-10-26 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Taka_Michinoku) | (11, 3, 6) | Scorpio | LP is master 11 |
| 76 | エイソン猪下 (VPW2 slot 72) = Enson Inoue | Grady Tusk | Enson Shoji Inoue | 1967-04-15 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Ensen_Inoue) | (6, 3, 4) | Aries | MASTER-PART: 'Enson' 22->4 |
| 77 | 納村仁志 (VPW2 slot 73) = Kiyoshi Tamura | Joey Scrapiron | Kiyoshi Tamura | 1969-12-17 | [gamefaqs.gamespot.com](https://gamefaqs.gamespot.com/ps/197349-fire-prowrestling-g/faqs/13057) | (9, 8, 11/2) | Sagittarius | SU passes through master (11/2, raw 29) |
| 78 | 高中恒彦 (VPW2 slot 74) = Tsuyoshi Kosaka | Rory Tide | Tsuyoshi Kosaka | 1970-03-06 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Tsuyoshi_Kosaka) | (8, 5, 8) | Pisces | 'Kohsaka' spelling would change Exp |
| 79 | グルジャン・タムウェル (VPW2 slot 75) = Tariel Bitsadze | Sampson Rourke | Tariel Bitsadze | 1966-01-12 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Tariel_Bitsadze) | (8, 7, 3) | Capricorn | MASTER-PART: 'Tariel' 29->11->2; MMAtown says Jan 11 |
| 80 | ウォルフ・マン (VPW2 slot 76) = Volk Han | Remy Lycan | Magomedkhan Amanulayevich Gamzatkhanov | 1961-04-15 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Volk_Han) | (9, 6, 6) | Aries | MASTER-PART: 'Magomedkhan' 47->11->2; Fire Pro G FAQ says Apr 16 — game error |
| 81 | カサンドラ・ガリレイ (VPW2 slot 78) = Aleksandr Karelin | Boris Volkov | Aleksandr Aleksandrovich Karelin | 1967-09-19 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Alexander_Karelin) | (6, 9, 8) | Virgo | v2 name renamed 2026-11-19 ("Cassian Thorne" collided with a core book character) |
| 82 | 石塚有司 (VPW2 slot 79) = Yuki Ishikawa | Slate Kavanagh | Yuki Ishikawa | 1967-02-08 | [profightdb.com](http://www.profightdb.com/facts-and-stats/yoshiaki-fujiwara-3973.html) | (6, 3, 5) | Aquarius |  |
| 83 | カサンドラ鬼塚 (VPW2 slot 80) = Alexander Otsuka | Kenji Oni | Takashi Otsuka | 1971-07-17 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Alexander_Otsuka) | (6, 3, 3) | Cancer |  |
| 84 | 池波大吾 (VPW2 slot 81) = Daisuke Ikeda | Kai Surge | Daisuke Ikeda | 1968-02-13 | [profightdb.com](http://www.profightdb.com/facts-and-stats/yoshiaki-fujiwara-3973.html) | (3, 1, 33/6) | Aquarius | SU passes through master (33/6, raw 33) |
| 85 | 竹中　充 (VPW2 slot 82) = Minoru Tanaka | Mikey Cane | Minoru Tanaka | 1972-11-29 | [profightdb.com](http://www.profightdb.com/facts-and-stats/yoshiaki-fujiwara-3973.html) | (5, 3, 3) | Sagittarius |  |
| 86 | 辻原嘉幸 (VPW2 slot 83) = Yoshiaki Fujiwara | Dario Cruz | Yoshiaki Fujiwara | 1949-04-27 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Yoshiaki_Fujiwara) | (9, 6, 3) | Taurus |  |
| 87 | 斎藤ナルミ (VPW2 slot 84) = Rumina Sato | Puck Mallory | Rumina Sato | 1973-12-29 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Rumina_Sato) | (7, 5, 2) | Capricorn |  |
| 88 | 浦木利克 (VPW2 slot 85) = Masakatsu Funaki | Sterling Vance | Masaharu Funaki | 1969-03-13 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Masakatsu_Funaki) | (5, 9, 1) | Pisces |  |
| 89 | 滝橋芳信 (VPW2 slot 86) = Yoshiki Takahashi | Rainier Cascade | Kazuo Takahashi | 1969-03-13 | [alchetron.com](https://alchetron.com/Kazuo-Takahashi) | (5, 8, 22/4) | Pisces | MASTER-PART: 'Takahashi' 33->6; SU passes through master (22/4, raw 22); martialbot says Mar 12 |
| 90 | 須崎ひかる (VPW2 slot 87) = Minoru Suzuki | Lucian Day | Minoru Suzuki | 1968-06-17 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Minoru_Suzuki) | (2, 8, 33/6) | Gemini | SU passes through master (33/6, raw 33) |
| 91 | ラガー綿内 (VPW2 slot 88) = Kengo Watanabe | Colton Ruckman | Kengo Watanabe | 1976-01-31 | [sherdog.com](http://www.sherdog.com/fighter/Kengo-Watanabe-1049) | (1, 11, 1) | Aquarius | MASTER-PART: 'Watanabe' 22->4; Exp is master 11; nuxt-movies says Jan 30 |
| 92 | ボウ・ラッセン (VPW2 slot 89) = Bas Rutten | "Handsome" Hugo Vale | Sebastiaan Rutten | 1965-02-24 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Bas_Rutten) | (11, 9, 7) | Pisces | LP is master 11; 'Sebastian' spelling variant |
| 93 | セイラ・シュミット (VPW2 slot 90) = Semmy Schilt | Moses Stiles | Semmy Schilt | 1973-10-27 | [mixedmartialarts.fandom.com](https://mixedmartialarts.fandom.com/wiki/Semmy_Schilt) | (3, 11, 5) | Scorpio | Exp is master 11 |
| 94 | 高間宣弘 (VPW2 slot 91) = Nobuhiko Takada | Chase Poster | Nobuhiko Takada | 1962-04-12 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Nobuhiko_Takada) | (7, 7, 9) | Aries | MASTER-PART: 'Takada' 11->2 |
| 95 | 笹木場一成 (VPW2 slot 92) = Kazushi Sakuraba | Reed Cassidy | Kazushi Sakuraba | 1969-07-14 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Kazushi_Sakuraba) | (1, 7, 1) | Cancer |  |
| 96 | マイク・ケアンズ (VPW2 slot 93) = Mark Kerr | Blaze Madsen | Mark Kerr | 1968-12-21 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Mark_Kerr_(fighter)) | (3, 5, 6) | Sagittarius | 'Mark Robert Kerr' middle name unverified — one weak source |
| 97 | ニクソン・ブレイシー (VPW2 slot 94) = Rickson Gracie | Thaddeus Ballot | Rickson Gracie | 1958-11-20 | [mixedmartialarts.fandom.com](https://mixedmartialarts.fandom.com/wiki/Rickson_Gracie) | (9, 6, 3) | Scorpio | two BJJ sites say Nov 21 |
| 98 | アンディ・ザ・ギガント (VPW2 slot 95) = Andre the Giant | Behemoth | Andre Rene Roussimoff | 1946-05-19 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Andre_The_Giant) | (8, 9, 4) | Taurus |  |
| 99 | アステカ・ドラグーン (VPW2 slot 96) = Ultimo Dragon | Kukulkan | Yoshihiro Asai | 1966-12-12 | [en.wikipedia.org](https://en.wikipedia.org/wiki/%C3%9Altimo_Drag%C3%B3n) | (1, 3, 5) | Sagittarius |  |
| 100 | アブダラ・ザ・ボッチャー (VPW2 slot 97) = Abdullah the Butcher | Mort Sweeney | Lawrence Robert Shreve | 1941-01-11 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Abdullah_The_Butcher) | (9, 2, 5) | Capricorn | MASTER-PART: 'Robert' 33->6; stale wiki mirror says Nov 2, 1936 |

## Table 2 — Entries 101–132 (NO-SOURCE: the 32 Originals)

All 32 are identical blank CAW templates (190 cm / 100 kg, same appearance, same
moveset file) with no real counterpart — NO-SOURCE by definition. No birth data
was invented. Their numbers stay pending Mars's assignment.

| # | Original identity | v2 suggested canon name | Status |
|---|---|---|---|
| 101 | オリジナルＡ (VPW2 slot 98) | Marcus Reyes | **NO-SOURCE** — blank CAW template, no real counterpart |
| 102 | オリジナルＢ (VPW2 slot 99) | Jagger Sloane | **NO-SOURCE** — blank CAW template, no real counterpart |
| 103 | オリジナルＣ (VPW2 slot 100) | Wreckage | **NO-SOURCE** — blank CAW template, no real counterpart |
| 104 | オリジナルＤ (VPW2 slot 101) | Luis Vega | **NO-SOURCE** — blank CAW template, no real counterpart |
| 105 | オリジナルＥ (VPW2 slot 102) | "Bulldozer" Benny Dugan | **NO-SOURCE** — blank CAW template, no real counterpart |
| 106 | オリジナルＦ (VPW2 slot 103) | Vinnie Caruso | **NO-SOURCE** — blank CAW template, no real counterpart |
| 107 | オリジナルＧ (VPW2 slot 104) | Bedlam | **NO-SOURCE** — blank CAW template, no real counterpart |
| 108 | オリジナルＨ (VPW2 slot 105) | Otto Kessler | **NO-SOURCE** — blank CAW template, no real counterpart |
| 109 | オリジナルＩ (VPW2 slot 106) | Boyd Hollis | **NO-SOURCE** — blank CAW template, no real counterpart |
| 110 | オリジナルＪ (VPW2 slot 107) | "Lightning" Leo Frost | **NO-SOURCE** — blank CAW template, no real counterpart |
| 111 | オリジナルＫ (VPW2 slot 108) | Amos Beckett | **NO-SOURCE** — blank CAW template, no real counterpart |
| 112 | オリジナルＬ (VPW2 slot 109) | Torpedo | **NO-SOURCE** — blank CAW template, no real counterpart |
| 113 | オリジナルＭ (VPW2 slot 110) | Dmitri Sokolov | **NO-SOURCE** — blank CAW template, no real counterpart |
| 114 | オリジナルＮ (VPW2 slot 111) | Harlan Boone | **NO-SOURCE** — blank CAW template, no real counterpart |
| 115 | オリジナルＯ (VPW2 slot 112) | "Midnight" Miles Serrano | **NO-SOURCE** — blank CAW template, no real counterpart |
| 116 | オリジナルＰ (VPW2 slot 113) | Fabian Locke | **NO-SOURCE** — blank CAW template, no real counterpart |
| 117 | オリジナルＡ (VPW2 slot 114) | Gale | **NO-SOURCE** — blank CAW template, no real counterpart |
| 118 | オリジナルＢ (VPW2 slot 115) | Yusuf Demir | **NO-SOURCE** — blank CAW template, no real counterpart |
| 119 | オリジナルＣ (VPW2 slot 116) | Barnaby Wexler | **NO-SOURCE** — blank CAW template, no real counterpart |
| 120 | オリジナルＤ (VPW2 slot 117) | "Concrete" Carl Braddock | **NO-SOURCE** — blank CAW template, no real counterpart |
| 121 | オリジナルＥ (VPW2 slot 118) | Orlando Fuentes | **NO-SOURCE** — blank CAW template, no real counterpart |
| 122 | オリジナルＦ (VPW2 slot 119) | Uproar | **NO-SOURCE** — blank CAW template, no real counterpart |
| 123 | オリジナルＧ (VPW2 slot 120) | Stellan Marlowe | **NO-SOURCE** — blank CAW template, no real counterpart |
| 124 | オリジナルＨ (VPW2 slot 121) | Marv Deluca | **NO-SOURCE** — blank CAW template, no real counterpart |
| 125 | オリジナルＩ (VPW2 slot 122) | "Showtime" Simon Pryce | **NO-SOURCE** — blank CAW template, no real counterpart |
| 126 | オリジナルＪ (VPW2 slot 123) | Terrence Ashby | **NO-SOURCE** — blank CAW template, no real counterpart |
| 127 | オリジナルＫ (VPW2 slot 124) | Maelstrom | **NO-SOURCE** — blank CAW template, no real counterpart |
| 128 | オリジナルＬ (VPW2 slot 125) | Kenzo Mori | **NO-SOURCE** — blank CAW template, no real counterpart |
| 129 | オリジナルＭ (VPW2 slot 126) | Declan O'Brien | **NO-SOURCE** — blank CAW template, no real counterpart |
| 130 | オリジナルＮ (VPW2 slot 127) | "Rocket" Robbie Lane | **NO-SOURCE** — blank CAW template, no real counterpart |
| 131 | オリジナルＯ (VPW2 slot 128) | Emilio Navarro | **NO-SOURCE** — blank CAW template, no real counterpart |
| 132 | オリジナルＰ (VPW2 slot 129) | Monolith | **NO-SOURCE** — blank CAW template, no real counterpart |

## 5. Master-part entries — Mars-call territory (29 entries)

Same situation as "Guido" (29 -> 11 -> 2) in the Wildebeest: the name part's
reduction passes through a master number, and the standard method reduces past
it. Mars kept the 11 for Guido. If he makes the same call for any of these, the
Exp changes as shown. Standard-method Exp is what Table 1 carries; the
"keep" column is the alternative, NOT assumed.

| # | Real name | Part (raw sum -> chain) | Standard Exp | Exp if Mars keeps the part-master(s) |
|---|---|---|---|---|
| 1 | Jun Izumida | 'Izumida' 38 -> 38->11->2 | 11 | 2 |
| 9 | Akira Taue | 'Akira' 22 -> 22->4; 'Taue' 11 -> 11->2 | 6 | 33 |
| 11 | Leon Allen White | 'White' 29 -> 29->11->2 | 11 | 2 |
| 12 | Kenta Kobashi | 'Kobashi' 29 -> 29->11->2 | 8 | 8 |
| 15 | Tokimitsu Ishizawa | 'Tokimitsu' 38 -> 38->11->2 | 8 | 8 |
| 16 | Kazuo Yamazaki | 'Yamazaki' 33 -> 33->6 | 8 | 8 |
| 20 | Toshiaki Kawada | 'Toshiaki' 38 -> 38->11->2 | 7 | 7 |
| 22 | Aaron Rodriguez Arellano | 'Aaron' 22 -> 22->4; 'Arellano' 33 -> 33->6 | 7 | 7 |
| 25 | Nobuhiko Oshima | 'Oshima' 29 -> 29->11->2 | 7 | 7 |
| 28 | Maunakea Mossman | 'Maunakea' 22 -> 22->4; 'Mossman' 22 -> 22->4 | 8 | 8 |
| 30 | Masahito Kakihara | 'Kakihara' 33 -> 33->6 | 11 | 11 |
| 36 | Michael Polchlopek | 'Michael' 33 -> 33->6 | 11 | 11 |
| 39 | John Robert Hindley | 'Robert' 33 -> 33->6 | 4 | 4 |
| 40 | Terry Ray Gordy | 'Gordy' 33 -> 33->6 | 1 | 1 |
| 41 | Steven Franklin Williams | 'Steven' 22 -> 22->4 | 7 | 7 |
| 44 | Tatsumi Fujinami | 'Tatsumi' 22 -> 22->4; 'Fujinami' 38 -> 38->11->2 | 6 | 33 |
| 46 | Shiro Koshinaka | 'Shiro' 33 -> 33->6 | 5 | 5 |
| 56 | Scott Michael Norton | 'Michael' 33 -> 33->6; 'Norton' 33 -> 33->6 | 8 | 8 |
| 63 | Satoru Sayama | 'Satoru' 22 -> 22->4 | 1 | 1 |
| 65 | Hiromichi Fuyuki | 'Hiromichi' 65 -> 65->11->2 | 5 | 5 |
| 70 | Michael Lee Alfonso | 'Michael' 33 -> 33->6 | 11 | 11 |
| 71 | Nobuyoshi Nakamura | 'Nobuyoshi' 47 -> 47->11->2 | 1 | 1 |
| 76 | Enson Shoji Inoue | 'Enson' 22 -> 22->4 | 3 | 3 |
| 79 | Tariel Bitsadze | 'Tariel' 29 -> 29->11->2 | 7 | 7 |
| 80 | Magomedkhan Amanulayevich Gamzatkhanov | 'Magomedkhan' 47 -> 47->11->2 | 6 | 6 |
| 89 | Kazuo Takahashi | 'Takahashi' 33 -> 33->6 | 8 | 8 |
| 91 | Kengo Watanabe | 'Watanabe' 22 -> 22->4 | 11 | 11 |
| 94 | Nobuhiko Takada | 'Takada' 11 -> 11->2 | 7 | 7 |
| 100 | Lawrence Robert Shreve | 'Robert' 33 -> 33->6 | 2 | 11 |

## 6. Date & name conflicts and identification notes

### Date conflicts (value used is in Table 1; the rival value is recorded here)

- **#58 Jushin Thunder Liger (Keiichi Yamada):** Wikipedia (+ twnpnews) say Nov 10,
  1964; puroresucentral + TCDB/BBM cards say Nov 30, 1964. Using Nov 10.
- **#89 Yoshiki Takahashi (Kazuo Takahashi):** most sources say Mar 13, 1969;
  martialbot says Mar 12, 1969. Using Mar 13.
- **#91 Kengo Watanabe:** Sherdog + MMAtown say Jan 31, 1976; nuxt-movies says
  Jan 30, 1976. Using Jan 31.
- **#97 Rickson Gracie:** most sources incl. Wikipedia-derived pages say Nov 20,
  1958; two BJJ sites say Nov 21, 1958. Using Nov 20.
- **#79 Tariel Bitsadze:** Wikipedia + Sherdog + TCDB say Jan 12, 1966; MMAtown
  says Jan 11, 1966. Using Jan 12.
- **#39 Johnny Smith (John Robert Hindley):** Wikipedia says Aug 7, 1965;
  ProFightDB says Aug 6, 1965. Using Aug 7.
- **#22 Mil Mascaras (Aaron Rodriguez Arellano):** birth YEAR disputed across bios
  — 1938, 1941, 1942, 1944 all listed; July 15, 1942 is the most common per
  Luchawiki. Using 1942-07-15. If the year is wrong, the LP changes.
- **#8 Jun Akiyama:** one JP birthdays page lists Oct 2; Wikipedia + others say
  Oct 9, 1969. Using Oct 9.
- **#100 Abdullah the Butcher (Lawrence Robert Shreve):** one stale wiki-mirror
  infobox says Nov 2, 1936, but its own body text + current Wikipedia + many
  sources say Jan 11, 1941. Using Jan 11, 1941.
- **#11 Vader (Leon Allen White):** NOT Oct 14, 1955 and NOT Oct 15, 1956 (both
  circulate). May 14, 1955 per Wikipedia.
- **#15 Kendo Ka Shin (Tokimitsu Ishizawa):** Aug 5, 1968, not Aug 8.
- **#7 Big Show (Paul Donald Wight II):** Fire Pro FAQ lists 1971 — game-data
  error. Feb 8, 1972.
- **#80 Volk Han (Magomedkhan Amanulayevich Gamzatkhanov):** Fire Pro G FAQ says
  Apr 16 — game error. Apr 15, 1961.

### Name conflicts / spelling

- **#74 Gran Naniwa:** smackdownhotel (+ kanji 木村吉公) says Yoshikuni Kimura;
  ProFightDB says Yoshinori Kimura. Using Yoshikuni. (A different first name
  changes Exp and SU.)
- **#96 Mark Kerr:** one weak source (signaldesk) claims middle name Robert ("Mark
  Robert Kerr"); Wikipedia and other bios list just Mark Kerr. Using Mark Kerr.
- **#33 Dory Funk Jr.:** prowrestling.fandom variant "Dory Ernest Funk" exists;
  using Dorrance Earnest Funk (Wikipedia).
- **#35 Johnny Ace:** accelerator3359 lists just John Laurinaitis; using John
  Hodger Laurinaitis (puroresusystem.fandom).
- **#72 Terry Funk:** Simple Wikipedia spells the first name "Terrence"; using
  Terrance Dee Funk (EN Wikipedia).
- **#92 Bas Rutten:** some sources spell the first name "Sebastian"; using
  Sebastiaan Rutten (EN Wikipedia).
- **#54 Keiji Muto:** "Mutoh" spelling would change the Expression number;
  convention is EN Wikipedia romanization (Muto). Same for #78 Kosaka (not
  Kohsaka).
- **#24 Shinjiro Ohtani:** EN Wikipedia spells the surname Otani (article title
  Shinjiro Otani); the canon list spells it Ohtani. Numbers use the canon-list
  spelling "Shinjiro Ohtani" as recorded in birth_data.json. If Mars wants the
  Wikipedia spelling, Exp changes 7 -> 8 (Otani sums 23 -> 5; Ohtani sums 31 -> 4);
  LP (11) and SU (4) are unchanged. Flagged for his call.
- **#42 Takao Omori:** accelerator3359 lists the real name as unknown, but the
  kanji name Takao Omori is universally used; numbers computed on it.
- **#44 Tatsumi Fujinami:** real-name kanji differs from ring-name kanji but the
  reading is the same, so the numbers are unaffected.
- **#61 Koji Kanemoto:** of Zainichi Korean descent; no Korean birth name is
  public, so numbers use Koji Kanemoto.

### Identification notes (VPW2 parody-name mapping)

- **#64 / #73 SWAP RISK (Local Pro stable):** ja.wikipedia's in-game stable order
  puts CIMA 6th, FAQ/EN order puts Magnum Tokyo 6th and CIMA 7th. CIMA = Python
  Tokio is anchored (Hidden 25, verified on disk), so ja.wiki order is trusted:
  #73 Space Erwin = Super Delfin (Hiroto Wakita), #64 Caesar = Magnum Tokyo
  (Katsumasa Kuroki). A Japanese web search for the parody names found nothing
  beyond ja.wiki to resolve it. Corroboration (not proof): an arcade-history.com
  Fire Pro Wrestling S rename list independently confirms "Space Elwin = Super
  Delfin" and "Mini Dragon = Dragon Kid" — a different game in the series, so it
  corroborates rather than proves the VPW2 mapping. If the two are swapped, #64
  and #73 trade birth data and numbers.
- **#37 Giant Kimala = Uganda (Benjamin Peacock), NOT Kamala.** Verified:
  Wikipedia (Giant Kimala / Botswana Beast) + ProFightDB + smackdownhotel all
  confirm Benjamin Peacock, Feb 19, 1964, Macon GA; Giant Kimala was his AJPW
  ring name. Kamala is James Harris, a different man.
- **#54 / #57 same person:** Keiji Muto appears twice — #54 as himself (Murata)
  and #57 as The Great Muta (Crazy Joker). Same birth data, same numbers.
- **#57 note:** the VPW2 slot 45 entry "Crazy Joker" maps to The Great Muta by
  stable position (Legendary Strongmen) + size match (188 cm / 110 kg = Muto).
- Full identification map: `lanes/bios-numbers/ident_map.md`. Lane F's verified
  index was NOT found locally — this map was built from public web sources (EN +
  JA Wikipedia VPW2 roster pages, cheaters-heaven FAQ), confirmed by height/weight
  matches and name-pun corroboration.

### Weak sources (kept, with the caveat recorded)

- **#29 Yoshihiro Takayama:** GameFAQs Fire Pro G FAQ + TCDB 1996 BBM checklist
  (no Wikipedia URL captured).
- **#48 Manabu Nakanishi:** ActorAgeCheck + TCDB 1998.
- **#51 Kanji Inoki:** xrthnty.blogspot.com (Wikipedia mirror).
- **#73 Hiroto Wakita:** thesmackdownhotel.com (+ TheFreeDictionary +
  accelerator3359).
- **#74 Yoshikuni Kimura:** thesmackdownhotel.com (see name conflict above).
- **#93 Semmy Schilt:** mixedmartialarts.fandom.com (Wikipedia import).
- **#97 Rickson Gracie:** mixedmartialarts.fandom.com (Wikipedia import).
- **#9 Akira Taue, #12 Kenta Kobashi, #16 Kazuo Yamazaki:** wiki-gateway.eudic.net
  (Wikipedia mirror).
- **#13 Mitsuharu Misawa:** prowrestlingstories.com.
- **#40 Terry Ray Gordy:** wiki.lexgopc.com (Wikipedia mirror).
- **#41 Steven Franklin Williams:** en-academic.com (Wikipedia mirror).

## 7. Per-entry source notes (from birth_data.json)

Only entries with a note are listed; the rest were single-source clean (mostly
EN Wikipedia).

- **#2 Raven** (Scott Anthony Levy, 1964-09-08): EN Wikipedia lists 'Scott Levy'; middle name Anthony per ProFightDB + Simple Wikipedia
- **#7 Big Show** (Paul Donald Wight, 1972-02-08): Fire Pro FAQ lists 1971 (game-data error); Wikipedia + multiple sources say Feb 8, 1972. Full name is Paul Donald Wight II — the suffix II is excluded from the numbers per convention.
- **#8 Jun Akiyama** (Jun Akiyama, 1969-10-09): Real-name kanji 秋山潤 vs ring-name kanji 秋山準; both read Jun Akiyama. One Japanese birthdays page lists Oct 2; Wikipedia says Oct 9
- **#11 Vader** (Leon Allen White, 1955-05-14): NOT Oct 14, 1955 (common error) and NOT Oct 15, 1956 (twnpnews); Wikipedia + TMDB + multiple sources agree May 14, 1955
- **#15 Kendo Ka Shin** (Tokimitsu Ishizawa, 1968-08-05): Aug 5, not Aug 8
- **#19 Akira Maeda** (Go Il-myeong, 1959-01-24): Birth name Go Il-myeong (Korean); Akira Maeda is his Japanese naturalized/ring name. Numerology computed from birth name Go Il-myeong; per the D3 script convention the hyphenated 'Il-myeong' is ONE name part (hyphen ignored)
- **#22 Mil Mascaras** (Aaron Rodriguez Arellano, 1942-07-15): Birth year disputed in some bios (1938/1941/1944 also listed); July 15, 1942 is the most common per Luchawiki. Name as listed on current EN Wikipedia: Aaron Rodriguez Arellano
- **#24 Shinjiro Ohtani** (Shinjiro Ohtani, 1972-07-21): Date confirmed by ActorAgeCheck + bornglorious + FB birthday posts; source upgraded to EN Wikipedia. Note spelling: Otani, not Ohtani, on EN Wikipedia.
- **#25 CIMA** (Nobuhiko Oshima, 1977-11-15): Date confirmed by ActorAgeCheck; source upgraded to EN Wikipedia.
- **#29 Yoshihiro Takayama** (Yoshihiro Takayama, 1966-09-19): Corroborated by TCDB 1996 BBM checklist (Sep 19, 1966)
- **#33 Dory Funk Jr.** (Dorrance Earnest Funk, 1941-02-03): Suffix Jr. excluded from numerology; prowrestling.fandom variant 'Dory Ernest Funk' differs — using EN Wikipedia
- **#34 Stan Hansen** (John Stanley Hansen, 1949-08-29): Full name John Stanley Hansen II — suffix II excluded from numerology
- **#35 Johnny Ace** (John Hodger Laurinaitis, 1962-07-31): Middle name Hodger per Puroresu System Wiki (mirrors Wikipedia); accelerator3359 lists just John Laurinaitis
- **#36 Mike Barton / Bart Gunn** (Michael Polchlopek, 1965-12-27): ProFightDB lists 'Michael Polchlopek Jr.' — suffix Jr. excluded from numerology
- **#37 Giant Kimala / Uganda** (Benjamin Peacock, 1964-02-19): VERIFIED: Wikipedia (Giant Kimala / Botswana Beast) + ProFightDB + smackdownhotel all confirm Benjamin Peacock, Feb 19, 1964, Macon GA; Giant Kimala was his AJPW ring name. NOT Kamala (James Harris).
- **#39 Johnny Smith** (John Robert Hindley, 1965-08-07): ProFightDB says Aug 6, 1965; Wikipedia + OWW + TCDB + puroresu fandom say Aug 7 — using Aug 7
- **#40 Terry Gordy** (Terry Ray Gordy, 1961-04-23): Suffix Sr. excluded from numerology
- **#41 Dr. Death Steve Williams** (Steven Franklin Williams, 1960-05-14): My earlier guess May 10, 1960 was wrong — May 14 confirmed by multiple sources
- **#42 Takao Omori** (Takao Omori, 1969-10-16): DOB corroborated by TCDB 2005 BBM checklist; accelerator3359 lists real name as unknown but the kanji name Takao Omori is universally used
- **#43 Kentaro Shiga** (Kentaro Shiga, 1974-12-06): My earlier guess Dec 26, 1974 was wrong — Dec 6 confirmed by Wikipedia + ProFightDB + puroresucentral
- **#44 Tatsumi Fujinami** (Tatsumi Fujinami, 1953-12-28): Real-name kanji vs ring-name kanji differ but reading is the same, so numbers unaffected
- **#45 Kensuke Sasaki** (Kensuke Sasaki, 1966-08-04): Wikipedia confirms Aug 4, 1966, Fukuoka.
- **#48 Manabu Nakanishi** (Manabu Nakanishi, 1967-01-22): Also TCDB 1998 BBM checklist
- **#50 Naoya Ogawa** (Naoya Ogawa, 1968-03-31): accelerator3359 lists real name as unknown but Naoya Ogawa is his real name (Olympic judoka)
- **#51 Antonio Inoki** (Kanji Inoki, 1943-02-20): Birth name Kanji Inoki; later converted to Islam as Muhammad Hussain Inoki — numerology uses birth name
- **#52 Riki Choshu** (Kwak Kwang-Woong, 1951-12-03): Birth name Kwak Kwang-Woong (Korean); later Mitsuo Yoshida after naturalization — numerology uses birth name; per the D3 script convention the hyphenated 'Kwang-Woong' is ONE name part (hyphen ignored)
- **#54 Keiji Mutoh** (Keiji Muto, 1962-12-23): Wikipedia romanization 'Muto' (macron stripped) used; 'Mutoh' spelling would change the Expression number — flagged as a convention note in the output file
- **#55 Hiro Saito** (Hiroyuki Saito, 1961-05-25): Full real name Hiroyuki Saito; 'Hiro Saito' is the shortened ring name
- **#57 The Great Muta** (Keiji Muto, 1962-12-23): The Great Muta is Keiji Muto (same person as #54); data copied from #54. Wikipedia romanization Muto (macron stripped) used.
- **#58 Jushin Thunder Liger** (Keiichi Yamada, 1964-11-10): DATE CONFLICT: Wikipedia (+ twnpnews) say Nov 10, 1964; puroresucentral + TCDB/BBM cards say Nov 30, 1964. Using Wikipedia's Nov 10 — flagged in output file
- **#60 Tatsuhito Takaiwa** (Go Yong-Il, 1972-07-05): Birth name Go Yong-Il (Korean); Tatsuhito Takaiwa is his Japanese name — numerology uses birth name
- **#61 Koji Kanemoto** (Koji Kanemoto, 1966-10-31): Zainichi Korean descent; no Korean birth name is public — Koji Kanemoto is the listed real name
- **#62 Dr. Wagner Jr.** (Juan Manuel Gonzalez Barron, 1965-08-12): Accents stripped for numerology (González Barrón); both surnames count as name parts
- **#65 Kodo Fuyuki** (Hiromichi Fuyuki, 1960-05-11): Source upgraded to EN Wikipedia (FMW specialist site corroborates). My earlier guess May 21, 1960 was wrong.
- **#66 Jado** (Shoji Akiyoshi, 1968-09-28): Also wrestlingclassics.com forum history; my earlier guess Oct 12, 1968 was wrong
- **#69 Masato Tanaka** (Masato Tanaka, 1973-02-28): Also TPWW + ActorAgeCheck + Wikipedia 1973 in pro wrestling
- **#72 Terry Funk** (Terrance Dee Funk, 1944-06-30): Simple Wikipedia spells it 'Terrence Dee Funk' — using EN Wikipedia 'Terrance'
- **#73 Super Delfin** (Hiroto Wakita, 1967-09-22): Also TheFreeDictionary + accelerator3359; Fire Pro S rename list independently confirms Space Elwin = Super Delfin
- **#74 Gran Naniwa** (Yoshikuni Kimura, 1977-02-15): NAME CONFLICT: smackdownhotel (+ kanji 木村吉公) says Yoshikuni Kimura; ProFightDB says Yoshinori Kimura. Using Yoshikuni — flagged in output file
- **#75 Taka Michinoku** (Takao Yoshida, 1973-10-26): accelerator3359 spells it 'Takeo Yoshida' — using Wikipedia 'Takao'
- **#77 Kiyoshi Tamura** (Kiyoshi Tamura, 1969-12-17): Fire Pro G FAQ + Cagematch (17.12.1969) agree; my earlier guess Mar 17, 1969 was wrong
- **#78 Tsuyoshi Kosaka** (Tsuyoshi Kosaka, 1970-03-06): Also romanized 'Kohsaka' (long o) — Wikipedia title 'Kosaka' used per convention; spelling changes the Expression number, flagged in output file
- **#79 Tariel Bitsadze** (Tariel Bitsadze, 1966-01-12): Wikipedia + Sherdog + TCDB confirm Jan 12, 1966. MMAtown lists Jan 11, 1966 (1-day conflict, flag in output).
- **#80 Volk Han** (Magomedkhan Amanulayevich Gamzatkhanov, 1961-04-15): Russian patronymic Amanulayevich included as a name part; Fire Pro G FAQ says Apr 16 (game error) — Wikipedia + Cagematch + quebrada agree Apr 15
- **#81 Aleksandr Karelin** (Aleksandr Aleksandrovich Karelin, 1967-09-19): Russian patronymic Aleksandrovich included as a name part (part of full legal name)
- **#82 Yuki Ishikawa** (Yuki Ishikawa, 1967-02-08): Corroborated by bornglorious + TCDB 2005 + ProFightDB
- **#84 Daisuke Ikeda** (Daisuke Ikeda, 1968-02-13): Also bornglorious + TCDB 2005; my earlier guess Feb 22, 1968 was wrong
- **#86 Yoshiaki Fujiwara** (Yoshiaki Fujiwara, 1949-04-27): Wikipedia + ProFightDB confirm Apr 27, 1949.
- **#87 Rumina Sato** (Rumina Sato, 1973-12-29): My earlier guess Jul 29, 1973 was wrong — July 29 was a 1995 fight date, not his birthday
- **#88 Masakatsu Funaki** (Masaharu Funaki, 1969-03-13): Wikipedia confirms birth name Masaharu Funaki, Mar 13, 1969, Hirosaki. Birth name (Masaharu) drives the numbers, not the ring name Masakatsu.
- **#89 Yoshiki Takahashi** (Kazuo Takahashi, 1969-03-13): Real name Kazuo Takahashi; Yoshiki is the ring name. DATE CONFLICT (1 day): most sources say Mar 13, 1969; martialbot says Mar 12, 1969. Using Mar 13 — flagged in output file
- **#91 Kengo Watanabe** (Kengo Watanabe, 1976-01-31): Sherdog + MMAtown say Jan 31, 1976; nuxt-movies says Jan 30, 1976 (1-day conflict, flag in output).
- **#92 Bas Rutten** (Sebastiaan Rutten, 1965-02-24): Dutch spelling 'Sebastiaan' per Wikipedia; some sources spell 'Sebastian'
- **#93 Semmy Schilt** (Semmy Schilt, 1973-10-27): Also known as Sem Schilt
- **#96 Mark Kerr** (Mark Kerr, 1968-12-21): Wikipedia confirms Dec 21, 1968, Toledo OH. One weak source (signaldesk) claims middle name Robert ("Mark Robert Kerr"); Wikipedia and other bios list just Mark Kerr — using Mark Kerr, flag in output.
- **#97 Rickson Gracie** (Rickson Gracie, 1958-11-20): DATE CONFLICT: most sources incl. Wikipedia-derived pages say Nov 20, 1958; two BJJ sites say Nov 21, 1958. Using Nov 20 — flagged in output file
- **#98 Andre the Giant** (Andre Rene Roussimoff, 1946-05-19): Accents stripped for numerology (André René Roussimoff)
- **#99 Ultimo Dragon** (Yoshihiro Asai, 1966-12-12): Wikipedia confirms birth name Yoshihiro Asai, Dec 12, 1966, Nagoya.
- **#100 Abdullah the Butcher** (Lawrence Robert Shreve, 1941-01-11): One stale wiki mirror infobox says Nov 2, 1936 but its own body text + current Wikipedia + many sources say Jan 11, 1941

## Files

- `lanes/bios-numbers/birth_data.json` — the 100 verified birth records
  (identity, real name, DOB, source URL, notes).
- `lanes/bios-numbers/computed_numbers.json` — the computed triples + sun signs
  (machine-readable).
- `lanes/bios-numbers/compute_driver.py` — the driver that ran the D3 engine and
  produced this file.
- `lanes/bios-numbers/ident_map.md` — VPW2 parody-name -> real wrestler map.
- Engine: `lanes/bookchar-numbers/bannon_numbers.py` (D3 validated script).
