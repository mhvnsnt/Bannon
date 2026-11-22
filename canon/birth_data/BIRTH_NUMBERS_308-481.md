# Birth Data + Numbers — Entries 308–481 (Section C)

Bannon canon program — birth-data + numbers lane. Generated 2026-11-19 from
Japanese + English Wikipedia (API), Cagematch (via search index), and the
Fire Pro character table, computed with the D3 validated computation engine
(`lanes/bookchar-numbers/bannon_numbers.py`). No bios written here; nothing
committed. Source list: `~/workspace/grok-declined-items/CANONIZATION_LIST.md`
(Section 3 KoC2 new faces, second half). v2 suggested canon names from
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
  raw total is a master number it is shown as e.g. 22/4, with the reduced digit
  stored.
- **Sun sign:** standard tropical zodiac date ranges from the birth date.
  **Birth time is unknown for all 153 entries — sun sign only; no full natal chart
  is possible.** (No birth times were invented.)
- **Wildebeest exception NOT applied here:** the standard method gives Gerin Exp 4;
  Exp 22 needs Mars's special keep-11 call on "Guido". That call was made for the
  Wildebeest only. All 153 entries below use the STANDARD method. Entries whose
  name parts pass through a master number (the same situation as "Guido") are
  flagged MASTER-PART in the table and listed in §5 with the alternative Exp Mars
  would get if he made the same keep-11 call for them — his call, not assumed.
- The C++ GematriaCalculator's A=1..Z=26 ordinal mapping is NOT this method (it
  feeds a physics multiplier only) and was not used.

## Counts

- **152 entries with verified birth data** — numbers computed.
- **1 PROVISIONAL entry** (#389, single-source face-part link) — numbers computed, flagged for Mars.
- **21 NO-SOURCE entries** — numbers pending Mars's assignment.
- **25 of the 153** have a name part passing through a master number
  (MASTER-PART, §5) — Mars-call territory.
- **26 entries have a master number as a final LP or Exp** (kept per method).
- **Same-person groups in this section:** #343/#362/#363 Satoshi Kojima; #393/#394/#395
  Shinya Hashimoto; #341/#408/#409 Keiichi Yamada (Liger); #433/#434 Tatsumi Fujinami;
  #396/#467 Keiji Muto; #438/#451 Minoru Suzuki; #446/#469 Akira Nogami; #356/#478
  Junji Hirata — same birth data, same numbers, multiple canon entries.
- **Same person as another section (triples match the sibling lanes):** #316 Akira
  Maeda = Section A #19; #455 Riki Choshu = Section A #52; #459 Tatsuhito Takaiwa =
  Section A #60; #461 Yoshiki Takahashi = Section A #89; #428 Masakatsu Funaki =
  Section A #88; #450 Koji Kanemoto = Section A #61; #396/#467 Keiji Muto = Section A
  #54/#57 and Section B #152; #354 Curry Man = Section B #154.

## Conventions (Mars rules on disputes)

- **Birth name drives Exp/SU**, not the later/ring name: #316 Go Il-myeong (not
  Akira Maeda), #455 Kwak Kwang-Woong (not Mitsuo Yoshida), #459 Go Yong-Il (not
  Tatsuhito Takaiwa), #461 Kazuo Takahashi (not Yoshiki Takahashi), #428 Masaharu
  Funaki (not Masakatsu Funaki), #368 Yo Konbu (not Tatsuo Hoshino — both triples
  shown, primary follows the Austin precedent).
- **Japanese romanization:** EN Wikipedia article-title romanization, macrons
  stripped. "Muto" not "Mutoh" (#396/#467); "Kosaka" not "Kohsaka" (#337);
  "Honma" not "Homma" (#374). Spelling changes the Expression number — flagged
  where it matters.
- **Hyphenated names are ONE part** (D3 convention — hyphen ignored, letters summed
  together): #316 "Il-myeong", #455 "Kwang-Woong", #459 "Yong-Il".
- **SU shown as master/reduced** when the raw vowel total is a master (e.g. 22/4).
- **Fire Pro model principle:** KoC2's string table holds many Fire Pro Wrestling
  parody names (Spike made both games). For parody entries, the DOCUMENTED real-life
  model drives the numbers — documented on the Japanese Wikipedia page
  「ファイヤープロレスリングの登場レスラー」 and cross-checked against the Fire Pro
  Returns FAQ roster. If Mars disagrees with a mapping, that row flips to NO-SOURCE.
- **Version variants of the same person share birth data**, with the link noted.
- **No birth data was invented.** Where no identifiable person exists (or no full
  birth date is public), the entry is NO-SOURCE with the reason recorded.

## Table 1 — Entries 308–481 (birth data verified, numbers computed; 153 rows)

| # | Original identity | V2 canon name | Real name | Birth date | Source | (LP, Exp, SU) | Sun | Notes |
|---|---|---|---|---|---|---|---|---|
| 308 | 佐岳 雅之 (KoC2) = Masaaki Satake | Knox Summit | Masaaki Satake | 1965-08-17 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E4%BD%90%E7%AB%B9%E9%9B%85%E6%98%AD) | (1, 4, 1) | Leo | Fire Pro parody of Masaaki Satake. |
| 310 | 佐藤 耕平 (KoC2) | Rustin Plow | Kohei Sato | 1977-09-21 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E4%BD%90%E8%97%A4%E8%80%95%E5%B9%B3) | (9, 4, 9) | Virgo |  |
| 311 | 佐野 巧真 (KoC2) = Takuma Sano | Truett Craft | Naoki Sano | 1965-02-02 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E4%BD%90%E9%87%8E%E5%B7%A7%E7%9C%9F) | (7, 9, 5) | Aquarius | Ring name 佐野巧真 (Takuma Sano); real name 佐野直喜. |
| 313 | 保坂 秀樹 (KoC2) | Timber Locke | Hideki Hosaka | 1971-08-05 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E4%BF%9D%E5%9D%82%E7%A7%80%E6%A8%B9) | (22, 2, 4) | Leo | Life Path is a master number (22), kept per method |
| 314 | 保永 昇男 (KoC2) | Asher Rise | Norio Honaga | 1955-08-11 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E4%BF%9D%E6%B0%B8%E6%98%87%E7%94%B7) | (3, 9, 2) | Leo |  |
| 315 | 倉仲 武博 (KoC2) = Takehiro Murahama | Cole Arsenal | Takehiro Murahama | 1974-12-05 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%9D%91%E6%B5%9C%E6%AD%A6%E6%B4%8B) | (11, 1, 9) | Sagittarius | Fire Pro parody of Takehiro Murahama (real name 村濱武洋, same reading). Life Path is a master number (11), kept per method |
| 316 | 冴刃 明 (KoC2) = Akira Maeda | Keene Blade | Go Il-myeong | 1959-01-24 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Akira_Maeda) | (4, 5, 8) | Aquarius | Fire Pro parody of Akira Maeda. Birth name Go Il-myeong (Korean 고일명); Akira Maeda is his Japanese naturalized name — birth name used per the Numbered precedent. Same person as Section A #19 (same triple). ALT-FORM (Akira Maeda, 前田日明): (4, 1, 9). Japanese naturalized-name alternative. |
| 317 | 力皇 猛 (KoC2) = Rikiō | Rex Ironfist | Takeshi Inoue | 1972-12-20 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%8A%9B%E7%9A%87%E7%8C%9B) | (6, 2, 2) | Sagittarius | Ring name 力皇猛 (Rikiō); real name 井上猛. |
| 318 | 吉江 豊 (KoC2) | Hoss Bounty | Yutaka Yoshie | 1974-01-05 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%90%89%E6%B1%9F%E8%B1%8A) | (9, 7, 7) | Capricorn |  |
| 319 | 和田 京平 (KoC2) | Metro Maddox | Kyohei Wada | 1954-11-20 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%92%8C%E7%94%B0%E4%BA%AC%E5%B9%B3) | (5, 3, 22/4) | Scorpio | MASTER-PART: 'Wada' 11->2; SU passes through master (22/4, raw 22) |
| 320 | 和田 城功 (KoC2) | Duncan Castle | Kuniyoshi Wada | 1978-03-15 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%92%8C%E7%94%B0%E5%9F%8E%E5%8A%9F) | (7, 7, 2) | Pisces | MASTER-PART: 'Wada' 11->2 |
| 321 | 國奥 麒樹真 (KoC2) | Kirin | Kiuma Kunioku | 1976-11-12 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%9C%8B%E5%A5%A5%E9%BA%92%E6%A8%B9%E7%9C%9F) | (1, 4, 7) | Scorpio |  |
| 322 | 土方 隆司 (KoC2) = Ryuji Hijikata | Gage Terra | Takayuki Yagi | 1978-05-17 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%9C%9F%E6%96%B9%E9%9A%86%E5%8F%B8) | (2, 6, 6) | Taurus | Ring name 土方隆司 (Ryuji Hijikata); real name 八木隆幸. |
| 323 | 坂口 征二 (KoC2) | Vance Conquest | Seiji Sakaguchi | 1942-02-17 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%9D%82%E5%8F%A3%E5%BE%81%E4%BA%8C) | (8, 6, 1) | Aquarius |  |
| 324 | 坂田 亘 (KoC2) | Longarm | Wataru Sakata | 1973-03-11 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%9D%82%E7%94%B0%E4%BA%98) | (7, 11, 8) | Pisces | Expression is a master number (11), kept per method |
| 325 | 外道 (KoC2) = Gedo | Apostate | Keiji Takayama | 1969-02-20 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%A4%96%E9%81%93_%28%E3%83%97%E3%83%AD%E3%83%AC%E3%82%B9%E3%83%A9%E3%83%BC%29) | (11, 9, 9) | Pisces | Ring name 外道 (Gedo). Life Path is a master number (11), kept per method |
| 327 | 大谷 晋二郎 (KoC2) | Drake Vanguard | Shinjiro Otani | 1972-07-21 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%A4%A7%E8%B0%B7%E6%99%8B%E4%BA%8C%E9%83%8E) | (11, 8, 4) | Cancer | Life Path is a master number (11), kept per method |
| 328 | 天山 広吉 (KoC2) = Hiroyoshi Tenzan | Zenith | Hiroyoshi Yamamoto | 1971-03-23 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%A4%A9%E5%B1%B1%E5%BA%83%E5%90%89) | (8, 4, 8) | Aries | Ring name 天山広吉 (Hiroyoshi Tenzan); real name 山本広吉. |
| 329 | 天龍 源一郎 (KoC2) = Genichiro Tenryu | Wyrm | Genichiro Shimada | 1950-02-02 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%A4%A9%E9%BE%8D%E6%BA%90%E4%B8%80%E9%83%8E) | (1, 8, 4) | Aquarius | Ring name 天龍源一郎 (Genichiro Tenryu); real name 嶋田源一郎. |
| 330 | 太陽ケア (KoC2) = Taiyo Kea | Sol Braddock | Maunakea Mossman | 1975-11-18 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%A4%AA%E9%99%BD%E3%82%B1%E3%82%A2) | (6, 8, 9) | Scorpio | Ring name 太陽ケア (Taiyo Kea). MASTER-PART: 'Maunakea' 22->4; MASTER-PART: 'Mossman' 22->4 |
| 331 | 奥村 茂雄 (KoC2) | Deacon Root | Shigeo Okumura | 1972-05-25 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%A5%A5%E6%9D%91%E8%8C%82%E9%9B%84) | (4, 1, 33/6) | Gemini | SU passes through master (33/6, raw 33) |
| 333 | 宇和野 貴史 (KoC2) | Void | Takashi Uwano | 1976-10-03 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%AE%87%E5%92%8C%E9%87%8E%E8%B2%B4%E5%8F%B2) | (9, 8, 3) | Libra |  |
| 335 | 安田 忠夫 (KoC2) | Loyal Brandt | Tadao Yasuda | 1963-10-09 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%AE%89%E7%94%B0%E5%BF%A0%E5%A4%AB) | (11, 4, 4) | Libra | Life Path is a master number (11), kept per method |
| 336 | 安藤 障二 (KoC2) = Yoji Anjo | Blockade | Yoji Anjo | 1967-03-28 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%AE%89%E7%94%9F%E6%B4%8B%E4%BA%8C) | (9, 9, 22/4) | Aries | Fire Pro parody of Yoji Anjo. SU passes through master (22/4, raw 22) |
| 337 | 宝坂 大志 (KoC2) = Tsuyoshi Kosaka | Bullion | Tsuyoshi Kosaka | 1970-03-06 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%AB%98%E9%98%AA%E5%89%9B) | (8, 5, 8) | Pisces | Fire Pro parody of Tsuyoshi Kosaka. Spelling 'Kosaka' not 'Kohsaka' per section convention (Section A #78). |
| 338 | 室田 鉄彦 (KoC2) = Tetsuhiro Kuroda | Gideon Irons | Tetsuhiro Kuroda | 1971-11-23 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%BB%92%E7%94%B0%E5%93%B2%E5%BA%83) | (7, 7, 33/6) | Sagittarius | Fire Pro parody of Tetsuhiro Kuroda. SU passes through master (33/6, raw 33) |
| 339 | 宮本 和志 (KoC2) | Cyrus Temple | Kazushi Miyamoto | 1979-02-22 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%AE%AE%E6%9C%AC%E5%92%8C%E5%BF%97) | (5, 8, 8) | Pisces |  |
| 340 | 富豪２夢路 (KoC2) = Fugō Fugō Yumero | Tycoon Tate | Tadahiro Fujisaki | 1969-06-21 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%AF%8C%E8%B1%AA%E5%AF%8C%E8%B1%AA%E5%A4%A2%E8%B7%AF) | (7, 9, 3) | Cancer | Ring name 富豪富豪夢路 (Fugō Fugō Yumero). |
| 341 | 対ヘビー級用ライガー (KoC2) = Jushin Thunder Liger (heavyweight ver.) | Tempest | Keiichi Yamada | 1964-11-10 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Jushin_Liger) | (5, 9, 8) | Scorpio | Heavyweight version of Jushin Thunder Liger; same person as #408/#409. |
| 342 | 小原 道由 (KoC2) | Pilgrim | Michiyoshi Ohara | 1967-11-15 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B0%8F%E5%8E%9F%E9%81%93%E7%94%B1) | (4, 8, 5) | Scorpio |  |
| 343 | 小島 聡 (KoC2) | Pocket Boone | Satoshi Kojima | 1970-09-14 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B0%8F%E5%B3%B6%E8%81%A1) | (22, 6, 5) | Virgo | Life Path is a master number (22), kept per method |
| 344 | 小林 邦昭 (KoC2) | Country Slade | Kuniaki Kobayashi | 1956-01-11 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B0%8F%E6%9E%97%E9%82%A6%E6%98%AD) | (6, 5, 3) | Capricorn |  |
| 345 | 小笠原 和彦 (KoC2) | Kasa | Kazuhiko Ogasawara | 1959-12-12 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B0%8F%E7%AC%A0%E5%8E%9F%E5%92%8C%E5%BD%A6) | (3, 8, 2) | Sagittarius |  |
| 346 | 山宮 恵一郎 (KoC2) | Sanctum | Keiichiro Yamamiya | 1972-07-12 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/KEI%E5%B1%B1%E5%AE%AE) | (11, 4, 5) | Cancer | Article is under the ring name KEI山宮; real name 山宮恵一郎. Life Path is a master number (11), kept per method |
| 347 | 山崎 一夫 (KoC2) | Bluff | Kazuo Yamazaki | 1962-08-15 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B1%B1%E5%B4%8E%E4%B8%80%E5%A4%AB_%28%E3%83%97%E3%83%AD%E3%83%AC%E3%82%B9%E3%83%A9%E3%83%BC%29) | (5, 8, 22/4) | Leo | Plain title is a disambiguation page; wrestler article is 山崎一夫 (プロレスラー). MASTER-PART: 'Yamazaki' 33->6; SU passes through master (22/4, raw 22) |
| 348 | 山本 小鉄 (KoC2) = Kotetsu Yamamoto | Tetsu | Masaru Yamamoto | 1941-10-30 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B1%B1%E6%9C%AC%E5%B0%8F%E9%89%84) | (1, 5, 1) | Scorpio | Ring name 山本小鉄 (Kotetsu Yamamoto); real name 山本勝. |
| 349 | 山本 尚文 (KoC2) = YOSHITATSU | August Vale | Naofumi Yamamoto | 1977-08-01 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Yoshi_Tatsu) | (6, 11, 33/6) | Leo | Ring name YOSHITATSU / Yoshi Tatsu. En.wiki gives his kanji as 山本尚史; KoC2 uses 山本尚文 (same reading). SU passes through master (33/6, raw 33); Expression is a master number (11), kept per method |
| 350 | 山笠Ｚ”信介 (KoC2) = Yamagasa Jet Shinsuke | Matsuri | Shinsuke Sumitani | 1977-04-14 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E7%82%AD%E8%B0%B7%E4%BF%A1%E4%BB%8B) | (6, 5, 3) | Aries | Renamed to 山笠Zﾞ信介 (Yamagasa Jet Shinsuke) at his Fukuoka homecoming. |
| 351 | 崔 リョウジ (KoC2) | Dae Striker | Ryoji Sai | 1980-06-03 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B4%94%E9%A0%98%E4%BA%8C) | (9, 7, 7) | Gemini | Korean name 최영이 (Choi Yong-i) also listed; numbers use the article's primary reading (Ryoji Sai). MASTER-PART: 'Sai' 11->2 |
| 352 | 嵐 (KoC2) = Arashi | Squall | Isao Takagi | 1961-11-08 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%AB%98%E6%9C%A8%E5%8A%9F_%28%E3%83%97%E3%83%AD%E3%83%AC%E3%82%B9%E3%83%A9%E3%83%BC%29) | (9, 3, 9) | Scorpio | Ring name 嵐 (Arashi). Article 嵐 (プロレスラー) redirects here. MASTER-PART: 'Takagi' 22->4 |
| 353 | 川畑 輝鎮 (KoC2) = Kishin Kawabata | Levee | Hikaru Kawabata | 1965-04-29 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B7%9D%E7%95%91%E8%BC%9D%E9%8E%AE) | (9, 11, 8) | Taurus | Ring name 川畑輝鎮 (Kishin Kawabata); real name 川畑輝. Expression is a master number (11), kept per method |
| 354 | 帽子カリー・マスク (KoC2) = Curry Man | Masala | Christopher Daniel Covell | 1970-03-24 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E3%82%AF%E3%83%AA%E3%82%B9%E3%83%88%E3%83%95%E3%82%A1%E3%83%BC%E3%83%BB%E3%83%80%E3%83%8B%E3%82%A8%E3%83%AB%E3%82%BA) | (8, 1, 1) | Aries | Curry Man (カリー・マスク) variant; ring name Christopher Daniels. |
| 355 | 平井 伸和 (KoC2) | Flatline | Nobukazu Hirai | 1969-12-30 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B9%B3%E4%BA%95%E4%BC%B8%E5%92%8C) | (4, 3, 5) | Capricorn |  |
| 356 | 平田 淳嗣 (KoC2) | Prairie | Junji Hirata | 1956-12-20 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B9%B3%E7%94%B0%E6%B7%B3%E5%97%A3) | (8, 4, 5) | Sagittarius |  |
| 358 | 後月 正成 (KoC2) = Masaaki Mochizuki | Moonrise | Masaaki Mochizuki | 1970-01-17 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%9C%9B%E6%9C%88%E6%88%90%E6%99%83) | (8, 8, 3) | Capricorn | Fire Pro parody of Masaaki Mochizuki. |
| 359 | 後藤 洋央紀 (KoC2) | Flank | Hirooki Goto | 1979-06-25 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%BE%8C%E8%97%A4%E6%B4%8B%E5%A4%AE%E7%B4%80) | (3, 7, 6) | Cancer |  |
| 360 | 後藤 達俊 (KoC2) | Apex | Tatsutoshi Goto | 1956-05-25 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%BE%8C%E8%97%A4%E9%81%94%E4%BF%8A) | (6, 11, 4) | Gemini | Expression is a master number (11), kept per method |
| 361 | 怒乱 音羽 (KoC2) = Gran Naniwa | Rage Chord | Yoshikuni Kimura | 1977-02-15 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%84%9A%E4%B9%B1%E3%83%BB%E6%B5%AA%E8%8A%B1) | (5, 6, 4) | Aquarius | Fire Pro 怒乱・音羽 = 愚乱・浪花 (Gran Naniwa). Died Oct 6, 2010. |
| 362 | 愚零斗孤士 (KoC2) = Great Koji | Lone Rook | Satoshi Kojima | 1970-09-14 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B0%8F%E5%B3%B6%E8%81%A1) | (22, 6, 5) | Virgo | グレート・コジ (Great Koji), Kojima's persona; same person as #343. Life Path is a master number (22), kept per method |
| 363 | 愚零斗孤士ズキン (KoC2) = Great Koji (hooded) | Hooded Rook | Satoshi Kojima | 1970-09-14 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B0%8F%E5%B3%B6%E8%81%A1) | (22, 6, 5) | Virgo | Hooded variant of #362; same person as #343/#362. Life Path is a master number (22), kept per method |
| 364 | 成瀬 昌由 (KoC2) | Risen | Masayuki Naruse | 1973-03-15 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%88%90%E7%80%AC%E6%98%8C%E7%94%B1) | (11, 7, 5) | Pisces | Life Path is a master number (11), kept per method |
| 365 | 斎藤 彰俊 (KoC2) | Clean Slate | Akitoshi Saito | 1965-08-08 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Akitoshi_Saito) | (1, 3, 5) | Leo | Entry spells 斎藤; ja.wiki gives month-day only (Aug 8), year 1965 from en.wiki + Cagematch. |
| 367 | 星川 尚浩 (KoC2) | River Starr | Naohiro Hoshikawa | 1974-12-13 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%98%9F%E5%B7%9D%E5%B0%9A%E6%B5%A9) | (1, 4, 3) | Sagittarius |  |
| 368 | 星野 勘太郎 (KoC2) = Kantaro Hoshino | Starling | Yo Konbu | 1943-10-09 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%98%9F%E9%87%8E%E5%8B%98%E5%A4%AA%E9%83%8E) | (9, 4, 6) | Libra | Ring name 星野勘太郎. Birth name 呂建夫 (Korean 여건부), read ヨ・コンブ; 通名 (common-use Japanese name) is 星野建夫 (Tatsuo Hoshino) — see alt triple below. ALT-FORM (Tatsuo Hoshino, 星野建夫): (9, 4, 4). 通名 (common-use Japanese name) alternative. |
| 369 | 暁 (KoC2) = Akebono | Daybreak | Chadwick Ha'aheo Rowan | 1969-05-08 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Akebono_Tar%C5%8D) | (2, 9, 3) | Taurus | Akebono. Ja.wiki gives the birth name as 'Chad George Haaheo Rowan'; numbers use the en.wiki form. |
| 370 | 木原 文人 (KoC2) | Deke Sawyer | Fumihito Kihara | 1966-05-20 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%9C%A8%E5%8E%9F%E6%96%87%E4%BA%BA) | (11, 5, 2) | Taurus | Life Path is a master number (11), kept per method |
| 371 | 木戸 修 (KoC2) | Barlow Woodgate | Osamu Kido | 1950-02-02 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%9C%A8%E6%88%B8%E4%BF%AE) | (1, 9, 7) | Aquarius |  |
| 372 | 木村 健悟 (KoC2) = Kengo Kimura | Burl Oak | Seiei Kimura | 1953-09-04 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%9C%A8%E6%9D%91%E5%81%A5%E6%82%9F) | (22, 3, 5) | Virgo | Ring name 木村健悟 (Kengo Kimura); real name 木村聖裔. Life Path is a master number (22), kept per method |
| 373 | 本田 多聞 (KoC2) | North Warden | Tamon Honda | 1963-08-15 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%9C%AC%E7%94%B0%E5%A4%9A%E8%81%9E) | (6, 6, 5) | Leo |  |
| 374 | 本間 朋晃 (KoC2) | Keystone | Tomoaki Honma | 1976-11-18 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%9C%AC%E9%96%93%E6%9C%8B%E6%99%83) | (7, 9, 2) | Scorpio | En.wiki spelling 'Honma' (strict Hepburn would be 'Homma'); numbers use the en.wiki form per section convention. |
| 375 | 杉浦 貴 (KoC2) | Cedar | Takashi Sugiura | 1970-05-31 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%9D%89%E6%B5%A6%E8%B2%B4) | (8, 3, 9) | Gemini | MASTER-PART: 'Sugiura' 33->6 |
| 376 | 村上 和成 (KoC2) | Hamlet | Kazunari Murakami | 1973-11-29 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%9D%91%E4%B8%8A%E5%92%8C%E6%88%90) | (6, 8, 1) | Sagittarius | Real name 村上 一成 (same reading as ring name). MASTER-PART: 'Murakami' 33->6 |
| 378 | 柏田 一樹 (KoC2) = Kazushi Sakuraba | Dale Oakwood | Kazushi Sakuraba | 1969-07-14 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%A1%9C%E5%BA%AD%E5%92%8C%E5%BF%97) | (1, 7, 1) | Cancer | Fire Pro parody of Kazushi Sakuraba. |
| 379 | 柳澤 龍志 (KoC2) | Draco Wicker | Ryushi Yanagisawa | 1972-06-22 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%9F%B3%E6%BE%A4%E9%BE%8D%E5%BF%97) | (11, 3, 7) | Cancer | Life Path is a master number (11), kept per method |
| 380 | 柴田 勝頼 (KoC2) | Kindle | Katsuyori Shibata | 1979-11-17 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%9F%B4%E7%94%B0%E5%8B%9D%E9%A0%BC) | (9, 1, 3) | Scorpio |  |
| 382 | 梨田 秀吉 (KoC2) = Hidehiko Yoshida | Nashi | Hidehiko Yoshida | 1969-09-03 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%90%89%E7%94%B0%E7%A7%80%E5%BD%A6) | (1, 6, 9) | Virgo | Fire Pro parody of Hidehiko Yoshida. |
| 384 | 梶原 丈 (KoC2) = Yoshiaki Fujiwara | Coxswain | Yoshiaki Fujiwara | 1949-04-27 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%97%A4%E5%8E%9F%E5%96%9C%E6%98%8E) | (9, 6, 3) | Taurus | Fire Pro parody of Yoshiaki Fujiwara. |
| 385 | 梶田 ミツル (KoC2) = Minoru Fujita | Paddle Creek | Minoru Fujita | 1977-09-05 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%97%A4%E7%94%B0%E3%83%9F%E3%83%8E%E3%83%AB) | (2, 4, 4) | Virgo | Fire Pro parody of Minoru Fujita (ring name 藤田ミノル; real name 藤田穣, same reading). MASTER-PART: 'Fujita' 22->4 |
| 386 | 梶田 政之 (KoC2) = Kazuyuki Fujita | Ferryman | Kazuyuki Fujita | 1970-10-16 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%97%A4%E7%94%B0%E5%92%8C%E4%B9%8B) | (7, 3, 2) | Libra | Fire Pro parody of Kazuyuki Fujita. MASTER-PART: 'Fujita' 22->4 |
| 387 | 棚橋 弘至 (KoC2) | Sky Bridge | Hiroshi Tanahashi | 1976-11-13 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%A3%9A%E6%A9%8B%E5%BC%98%E8%87%B3) | (11, 5, 9) | Scorpio | Life Path is a master number (11), kept per method |
| 388 | 森嶋 猛 (KoC2) | Forest Isle | Takeshi Morishima | 1978-10-15 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%A3%AE%E5%B6%8B%E7%8C%9B) | (5, 7, 4) | Libra |  |
| 389 | 楠田 政美 (KoC2) = (Usuda's face — edit-mode face part) | Camphor | Katsumi Usuda | 1970-03-17 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%87%BC%E7%94%B0%E5%8B%9D%E7%BE%8E) | (1, 7, 2) | Pisces | ⚠ PROVISIONAL — PROVISIONAL: 楠田政美 is a KoC2 edit-mode FACE PART, not a roster wrestler. A KoC2 edit-mode fan blog (EVERGREEN, Rakuten, https://plaza.rakuten.co.jp/evergreeeen/14002/) identifies the 楠田政美 face as 臼田勝美's face — single source. Numbers computed from Usuda pending Mars's confirmation. MASTER-PART: 'Katsumi' 22->4 |
| 390 | 榊 四五朗 (KoC2) = Sanshiro Takagi | Sakaki | Tadashi Takagi | 1970-01-13 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%AB%98%E6%9C%A8%E4%B8%89%E5%9B%9B%E9%83%8E) | (4, 3, 22/4) | Capricorn | Fire Pro parody of Sanshiro Takagi (ring name 高木三四郎; real name 髙木規). MASTER-PART: 'Takagi' 22->4; SU passes through master (22/4, raw 22) |
| 391 | 横井 宏考 (KoC2) | Sidewinder | Hirotaka Yokoi | 1978-06-08 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%A8%AA%E4%BA%95%E5%AE%8F%E8%80%83) | (3, 5, 2) | Gemini |  |
| 392 | 橋 誠 (KoC2) | True Bridge | Makoto Hashi | 1977-05-10 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%A9%8B%E8%AA%A0) | (3, 3, 5) | Taurus |  |
| 393 | 橋本 真也 (KoC2) | Pylon | Shinya Hashimoto | 1965-07-03 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%A9%8B%E6%9C%AC%E7%9C%9F%E4%B9%9F) | (4, 4, 5) | Cancer |  |
| 394 | 橋本 真也ハチマキ１ (KoC2) = Shinya Hashimoto (hachimaki 1) | Hachi One | Shinya Hashimoto | 1965-07-03 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%A9%8B%E6%9C%AC%E7%9C%9F%E4%B9%9F) | (4, 4, 5) | Cancer | Hachimaki variant 1; same person as #393. |
| 395 | 橋本 真也ハチマキ２ (KoC2) = Shinya Hashimoto (hachimaki 2) | Hachi Two | Shinya Hashimoto | 1965-07-03 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%A9%8B%E6%9C%AC%E7%9C%9F%E4%B9%9F) | (4, 4, 5) | Cancer | Hachimaki variant 2; same person as #393. |
| 396 | 武藤 敬司 (KoC2) | Wisteria Creed | Keiji Muto | 1962-12-23 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%AD%A6%E8%97%A4%E6%95%AC%E5%8F%B8) | (8, 5, 5) | Capricorn | Spelling note: en.wiki 'Muto'; 'Keiji Mutoh' would give (8, 4, 5). Same person as #467 and Section A #54/#57. |
| 397 | 永源 遙 (KoC2) | Eternal Spring | Haruka Eigen | 1946-01-11 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%B0%B8%E6%BA%90%E9%81%99) | (5, 1, 6) | Capricorn |  |
| 398 | 永田 裕志 (KoC2) | Ever Field | Yuji Nagata | 1968-04-24 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%B0%B8%E7%94%B0%E8%A3%95%E5%BF%97) | (7, 1, 6) | Taurus |  |
| 399 | 池田 大輔 (KoC2) | Still Pond | Daisuke Ikeda | 1968-02-13 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%B1%A0%E7%94%B0%E5%A4%A7%E8%BC%94) | (3, 1, 33/6) | Aquarius | Real name 池田 大助 (same reading as ring name). SU passes through master (33/6, raw 33) |
| 400 | 沖田 勝志 (KoC2) = Atsushi Onita | Offshore | Atsushi Onita | 1957-10-25 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%A4%A7%E4%BB%81%E7%94%B0%E5%8E%9A) | (3, 3, 2) | Scorpio | Fire Pro parody of Atsushi Onita. |
| 401 | 河山 龍次 (KoC2) = Ryuji Yamakawa | River Dragon | Ryuji Yamakawa | 1970-04-02 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B1%B1%E5%B7%9D%E7%AB%9C%E5%8F%B8) | (5, 6, 7) | Aries | Fire Pro parody of Ryuji Yamakawa. MASTER-PART: 'Yamakawa' 22->4 |
| 402 | 河本 信宏 (KoC2) = Yoshihisa Yamamoto | Headwaters | Yoshihisa Yamamoto | 1970-07-04 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B1%B1%E6%9C%AC%E5%AE%9C%E4%B9%85) | (1, 9, 3) | Cancer | Fire Pro parody of Yoshihisa Yamamoto. |
| 403 | 河野 真幸 (KoC2) | Floodplain | Masayuki Kono | 1980-04-12 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%B2%B3%E9%87%8E%E7%9C%9F%E5%B9%B8) | (7, 2, 8) | Aries |  |
| 404 | 浅子 覚 (KoC2) | Shallow Ford | Satoru Asako | 1971-03-02 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%B5%85%E5%AD%90%E8%A6%9A) | (5, 6, 9) | Pisces | MASTER-PART: 'Satoru' 22->4; MASTER-PART: 'Asako' 11->2 |
| 405 | 渋谷 修身 (KoC2) | Bitter Valley | Osami Shibuya | 1976-01-07 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%B8%8B%E8%B0%B7%E4%BF%AE%E8%BA%AB) | (4, 7, 2) | Capricorn |  |
| 406 | 渕 正信 (KoC2) | Deep Eddy | Masanobu Fuchi | 1954-01-14 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%B8%95%E6%AD%A3%E4%BF%A1) | (7, 7, 5) | Capricorn |  |
| 408 | 獣神サンダー・ライガー (KoC2) | Thunderbeast | Keiichi Yamada | 1964-11-10 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Jushin_Liger) | (5, 9, 8) | Scorpio | Jushin Thunder Liger; same person as #341/#409. |
| 409 | 獣神サンダー・ライガーＶｅｒ２ (KoC2) = Jushin Thunder Liger Ver.2 | Thunderbeast Reborn | Keiichi Yamada | 1964-11-10 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Jushin_Liger) | (5, 9, 8) | Scorpio | Liger Ver.2; same person as #408/#341. |
| 410 | 田中 将斗 (KoC2) | Center Field | Masato Tanaka | 1973-02-28 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E7%94%B0%E4%B8%AD%E5%B0%86%E6%96%97) | (5, 9, 11/2) | Pisces | Real name 田中 正人 (same reading as ring name). SU passes through master (11/2, raw 11) |
| 412 | 田中 稔 (KoC2) | Harvest Moon | Minoru Tanaka | 1972-11-29 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E7%94%B0%E4%B8%AD%E7%A8%94_%28%E3%83%97%E3%83%AD%E3%83%AC%E3%82%B9%E3%83%A9%E3%83%BC%29) | (5, 3, 3) | Sagittarius | Plain title 田中稔 is a disambiguation page. |
| 413 | 田口 隆祐 (KoC2) | Portal | Ryusuke Taguchi | 1979-04-15 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E7%94%B0%E5%8F%A3%E9%9A%86%E7%A5%90) | (9, 9, 6) | Aries | MASTER-PART: 'Taguchi' 33->6 |
| 414 | 田山 正雄 (KoC2) = Masao Tayama | Terrace Hill | Masao Kaneda | 1971-01-02 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E7%94%B0%E5%B1%B1%E6%AD%A3%E9%9B%84) | (3, 4, 6) | Capricorn | Referee; ring name 田山正雄. Stated 本名 is 金田正雄 (former surname Yamada). |
| 415 | 田村 潔司 (KoC2) | Rustic Fields | Kiyoshi Tamura | 1969-12-17 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E7%94%B0%E6%9D%91%E6%BD%94%E5%8F%B8) | (9, 8, 2) | Sagittarius |  |
| 417 | 百田 光雄 (KoC2) | Hundred Fields | Mitsuo Momota | 1948-09-21 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E7%99%BE%E7%94%B0%E5%85%89%E9%9B%84) | (7, 3, 4) | Virgo |  |
| 418 | 真壁 伸也 (KoC2) | True Wall | Shinya Makabe | 1972-09-29 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E7%9C%9F%E5%A3%81%E5%88%80%E7%BE%A9) | (3, 1, 8) | Libra | Entry name IS the real name (now wrestling as 真壁刀義 Togi Makabe). |
| 419 | 真田 伸久 (KoC2) = Nobuhiko Takada | Verity Field | Nobuhiko Takada | 1962-04-12 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%AB%98%E7%94%B0%E5%BB%B6%E5%BD%A6) | (7, 7, 9) | Aries | Fire Pro parody of Nobuhiko Takada (ring name 高田延彦; real name 髙田伸彦, same reading). MASTER-PART: 'Takada' 11->2 |
| 421 | 矢野 通 (KoC2) | Field Arrow | Toru Yano | 1978-05-18 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E7%9F%A2%E9%87%8E%E9%80%9A) | (3, 3, 7) | Taurus |  |
| 422 | 石井 智宏 (KoC2) | Granite Well | Tomohiro Ishii | 1975-12-10 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E7%9F%B3%E4%BA%95%E6%99%BA%E5%AE%8F) | (8, 5, 9) | Sagittarius |  |
| 423 | 石原 冬威 (KoC2) = Yuki Ishikawa | Winter Stone | Toyohiko Ishikawa | 1967-02-08 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E7%9F%B3%E5%B7%9D%E9%9B%84%E8%A6%8F) | (6, 1, 2) | Aquarius | Fire Pro parody of Yuki Ishikawa (ring name 石川雄規; real name 石川豊彦). |
| 424 | 石狩 太一 (KoC2) = Taichi | Flint Hunter | Taichiro Maki | 1980-03-19 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E3%82%BF%E3%82%A4%E3%83%81_%28%E3%83%97%E3%83%AD%E3%83%AC%E3%82%B9%E3%83%A9%E3%83%BC%29) | (4, 9, 8) | Pisces | Ring name タイチ (Taichi). Real name per ja.wiki, caveated there as '(from past news articles)'. |
| 425 | 神崎 仁水 (KoC2) = Jinsei Shinzaki | Divine Cape | Kensuke Shinzaki | 1966-12-02 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%96%B0%E5%B4%8E%E4%BA%BA%E7%94%9F) | (9, 3, 5) | Sagittarius | Fire Pro parody of Jinsei Shinzaki (ring name 新崎人生; real name 新崎健介). |
| 427 | 竹村 豪氏 (KoC2) | Bamboo | Katsushi Takemura | 1972-08-21 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E7%AB%B9%E6%9D%91%E5%85%8B%E5%8F%B8) | (3, 9, 5) | Leo | Entry name 竹村豪氏 is the ring name; real name 竹村克司, same reading. Also a politician (Shimonoseki city councillor). |
| 428 | 船木 誠勝 (KoC2) = Masakatsu Funaki | Shipwright | Masaharu Funaki | 1969-03-13 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%88%B9%E6%9C%A8%E8%AA%A0%E5%8B%9D) | (5, 9, 1) | Pisces | Ring name 船木誠勝 (Masakatsu Funaki); real name 船木優治. |
| 429 | 荒谷 望誉 (KoC2) | Rough Valley | Nobutaka Araya | 1968-03-07 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%8D%92%E8%B0%B7%E6%9C%9B%E8%AA%89) | (7, 5, 5) | Pisces | Real name 荒谷 信孝 (same reading as ring name). MASTER-PART: 'Nobutaka' 22->4 |
| 430 | 菊地 毅 (KoC2) | Kiku | Tsuyoshi Kikuchi | 1964-11-21 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%8F%8A%E5%9C%B0%E6%AF%85) | (7, 1, 3) | Scorpio |  |
| 431 | 菊田 早苗 (KoC2) | Sprout | Sanae Kikuta | 1971-09-10 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%8F%8A%E7%94%B0%E6%97%A9%E8%8B%97) | (1, 5, 2) | Virgo |  |
| 432 | 葛西 純 (KoC2) | Kudzu | Jun Kasai | 1974-09-09 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%91%9B%E8%A5%BF%E7%B4%94) | (3, 5, 5) | Virgo |  |
| 433 | 藤波 辰巳 (KoC2) | Dragon Wave | Tatsumi Fujinami | 1953-12-28 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%97%A4%E6%B3%A2%E8%BE%B0%E7%88%BE) | (4, 6, 8) | Capricorn | MASTER-PART: 'Tatsumi' 22->4 |
| 434 | 藤波 辰爾 (KoC2) | Wisteria Wave | Tatsumi Fujinami | 1953-12-28 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%97%A4%E6%B3%A2%E8%BE%B0%E7%88%BE) | (4, 6, 8) | Capricorn | MASTER-PART: 'Tatsumi' 22->4 |
| 435 | 蝶野 正洋 (KoC2) | Summer Butterfly | Masahiro Chono | 1963-09-17 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%9D%B6%E9%87%8E%E6%AD%A3%E6%B4%8B) | (9, 4, 2) | Virgo |  |
| 436 | 西村 修 (KoC2) | West Village | Osamu Nishimura | 1971-09-23 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%A5%BF%E6%9D%91%E4%BF%AE) | (5, 1, 5) | Libra |  |
| 437 | 西永 秀一 (KoC2) | Eternal West | Shuichi Nishinaga | 1967-12-10 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%A5%BF%E6%B0%B8%E7%A7%80%E4%B8%80) | (9, 6, 5) | Sagittarius |  |
| 438 | 観月 みつる (KoC2) = Minoru Suzuki | Moonwatcher | Minoru Suzuki | 1968-06-17 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%88%B4%E6%9C%A8%E3%81%BF%E3%81%AE%E3%82%8B) | (2, 8, 33/6) | Gemini | Fire Pro parody of Minoru Suzuki (real name 鈴木実, same reading); same person as #451. SU passes through master (33/6, raw 33) |
| 439 | 観月 慶三 (KoC2) = Kenzo Suzuki | Moongazer | Kenzo Suzuki | 1974-07-25 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%88%B4%E6%9C%A8%E5%81%A5%E6%83%B3) | (8, 7, 8) | Leo | Fire Pro KOUZO/観月慶三 = KENSO/鈴木健想 (table row verified); real name 鈴木健三, same reading. |
| 440 | 謙吾 (KoC2) | Humble Meek | Kengo | 1976-01-31 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%AC%99%E5%90%BE) | (1, 7, 11/2) | Aquarius | Single-name entry; real name not stated in the article — numbers computed from 'Kengo'. SU passes through master (11/2, raw 11) |
| 442 | 越中 詩郎 (KoC2) | Border Cross | Shiro Koshinaka | 1958-09-04 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%B6%8A%E4%B8%AD%E8%A9%A9%E9%83%8E) | (9, 5, 5) | Virgo | MASTER-PART: 'Shiro' 33->6 |
| 443 | 近藤 有己 (KoC2) | Creeper | Yuki Kondo | 1975-07-17 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E8%BF%91%E8%97%A4%E6%9C%89%E5%B7%B1) | (1, 8, 6) | Cancer |  |
| 444 | 邪道 (KoC2) = Jado | Wicked Path | Shoji Akiyoshi | 1968-09-28 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%82%AA%E9%81%93_%28%E3%83%97%E3%83%AD%E3%83%AC%E3%82%B9%E3%83%A9%E3%83%BC%29) | (7, 5, 4) | Libra | Ring name 邪道 (Jado). |
| 445 | 郷野 聡寛 (KoC2) | Home Field | Akihiro Gono | 1974-10-07 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%83%B7%E9%87%8E%E8%81%A1%E5%AF%9B) | (11, 5, 1) | Libra | Life Path is a master number (11), kept per method |
| 446 | 野上 彰 (KoC2) = AKIRA | High Field | Akira Nogami | 1966-03-13 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/AKIRA_%28%E3%83%97%E3%83%AD%E3%83%AC%E3%82%B9%E3%83%A9%E3%83%BC%29) | (11, 9, 9) | Pisces | Ring name AKIRA; same person as #469. MASTER-PART: 'Akira' 22->4; Life Path is a master number (11), kept per method |
| 447 | 野川 裕也 (KoC2) = Naoya Ogawa | Field River | Naoya Ogawa | 1968-03-31 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B0%8F%E5%B7%9D%E7%9B%B4%E4%B9%9F) | (4, 4, 7) | Aries | Fire Pro parody of Naoya Ogawa. |
| 448 | 金丸 義信 (KoC2) | Gold Circle | Yoshinobu Kanemaru | 1976-09-23 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%87%91%E4%B8%B8%E7%BE%A9%E4%BF%A1) | (1, 5, 7) | Libra |  |
| 449 | 金城 久志 (KoC2) = Hiromitsu Kanehara | Gold Castle | Hiromitsu Kanehara | 1970-10-05 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%87%91%E5%8E%9F%E5%BC%98%E5%85%89) | (5, 11, 8) | Libra | Fire Pro parody of Hiromitsu Kanehara. Expression is a master number (11), kept per method |
| 450 | 金本 浩二 (KoC2) | Gold Root | Koji Kanemoto | 1966-10-31 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%87%91%E6%9C%AC%E6%B5%A9%E4%BA%8C) | (9, 4, 33/6) | Scorpio | Zainichi Korean descent; Korean name 김일우 (Kim Il-woo) is listed in the article but not identified as the birth name — numbers use Koji Kanemoto (same call as Section A #61). SU passes through master (33/6, raw 33) |
| 451 | 鈴木 みのる (KoC2) | Ring Bell | Minoru Suzuki | 1968-06-17 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%88%B4%E6%9C%A8%E3%81%BF%E3%81%AE%E3%82%8B) | (2, 8, 33/6) | Gemini | SU passes through master (33/6, raw 33) |
| 452 | 鈴木 鼓太郎 (KoC2) = Kotaro Suzuki | Bell Drum | Yasuhiro Suzuki | 1978-06-18 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%88%B4%E6%9C%A8%E9%BC%93%E5%A4%AA%E9%83%8E) | (22, 7, 7) | Gemini | Ring name 鈴木鼓太郎 (Kotaro Suzuki); real name 鈴木康弘. Life Path is a master number (22), kept per method |
| 453 | 長井 満也 (KoC2) = Mitsuya Nagai | Long Well | Hirokazu Nagai | 1968-11-10 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%95%B7%E4%BA%95%E6%BA%80%E4%B9%9F) | (9, 6, 3) | Scorpio | Ring name 長井満也 (Mitsuya Nagai); real name 長井弘和. |
| 454 | 長尾 浩志 (KoC2) | Long Tail | Hiroshi Nagao | 1979-12-26 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%95%B7%E5%B0%BE%E6%B5%A9%E5%BF%97) | (1, 7, 5) | Capricorn |  |
| 455 | 長州 力 (KoC2) = Riki Choshu | Revolt | Kwak Kwang-Woong | 1951-12-03 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%95%B7%E5%B7%9E%E5%8A%9B) | (4, 5, 5) | Sagittarius | Ring name 長州力 (Riki Choshu). Birth name Kwak Kwang-Woong (Korean 곽광웅); Japanese name Mitsuo Yoshida (吉田光雄) — see alt triple below. Primary follows the Austin precedent (birth name over later legal names). ALT-FORM (Mitsuo Yoshida, 吉田光雄): (4, 7, 7). Japanese-name alternative. |
| 456 | 阿部 真輔 (KoC2) | Alpha | Shinsuke Abe | 1974-07-04 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%98%BF%E9%83%A8%E4%BF%A1%E8%BC%94) | (5, 6, 5) | Cancer | Referee; entry spells 阿部真輔 (same reading). YEAR DISPUTE: infobox (added Apr 2023) says 1972, but lead text + category + original 2005 article all say 1974 — using 1974. |
| 457 | 青柳 政司 (KoC2) | Blue Willow | Masashi Aoyagi | 1956-12-27 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%9D%92%E6%9F%B3%E6%94%BF%E5%8F%B8) | (6, 11, 1) | Capricorn | Expression is a master number (11), kept per method |
| 458 | 飯塚 高史 (KoC2) = Takashi Iizuka | Rice Mound | Takayuki Iizuka | 1966-08-02 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%A3%AF%E5%A1%9A%E9%AB%98%E5%8F%B2) | (5, 5, 9) | Leo | Ring name 飯塚高史 (Takashi Iizuka); real name 飯塚孝之. |
| 459 | 高岩 竜一 (KoC2) = Tatsuhito Takaiwa | Dragon Rock | Go Yong-Il | 1972-07-05 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Tatsuhito_Takaiwa) | (4, 5, 3) | Cancer | Birth name Go Yong-Il (Korean 고용일); Tatsuhito Takaiwa (高岩竜一) is his Japanese name — birth name used per the Numbered precedent. Same person as Section A #60 (same triple). ALT-FORM (Tatsuhito Takaiwa, 高岩竜一): (4, 1, 4). Japanese-name alternative. |
| 460 | 高橋 冬樹 (KoC2) | Winter Bridge | Fuyuki Takahashi | 1975-06-24 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%AB%98%E6%A9%8B%E5%86%AC%E6%A8%B9) | (7, 9, 9) | Cancer | MASTER-PART: 'Takahashi' 33->6 |
| 461 | 高橋 義生 (KoC2) = Yoshiki Takahashi | Justice Bridge | Kazuo Takahashi | 1969-03-13 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E9%AB%98%E6%A9%8B%E7%BE%A9%E7%94%9F) | (5, 8, 22/4) | Pisces | Ring name 高橋義生 (Yoshiki Takahashi); real name Kazuo Takahashi per Section A #89 (Alchetron). DATE CONFLICT: martialbot says Mar 12, 1969; most sources incl. ja.wiki say Mar 13 — using Mar 13. MASTER-PART: 'Takahashi' 33->6; SU passes through master (22/4, raw 22) ALT-FORM (Yoshiki Takahashi, 高橋義生): (5, 3, 9). Ring-name alternative. |
| 466 | 黒光 (KoC2) = Tachihikari | Blacklight | Osamu Kawahara | 1963-09-12 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%A4%A7%E5%88%80%E5%85%89%E9%9B%BB%E5%8F%B3%E3%82%A8%E9%96%80) | (4, 7, 5) | Virgo | Fire Pro 黒光 (太刀光); ex-sumo, later pro wrestler as 大和 / 大刀光修. |
| 467 | 黒師無双 (KoC2) = Kokushimusou | Peerless Master | Keiji Muto | 1962-12-23 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%AD%A6%E8%97%A4%E6%95%AC%E5%8F%B8) | (8, 5, 5) | Capricorn | Kokushimusou — Muto's third persona (black-clad); same person as #396. Spelling note: en.wiki 'Muto'; 'Keiji Mutoh' would give (8, 4, 5). Same persona as Section B #152 (Kasa Kokushimusou). |
| 468 | 黒毛和牛太 (KoC2) = Rikiya Fudo | Wagyu Bull | Yusaku Shimoda | 1977-10-02 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E4%B8%8D%E5%8B%95%E5%8A%9B%E4%B9%9F) | (9, 5, 5) | Libra | Ring name 不動力也 (Rikiya Fudo); Hashimoto named him 黒毛和牛太 on joining ZERO-ONE in 2002, renamed 不動力也 in 2004. Real name 下田勇作. MASTER-PART: 'Shimoda' 33->6 |
| 469 | ＡＫＩＲＡ (KoC2) = AKIRA | Bright Steel | Akira Nogami | 1966-03-13 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/AKIRA_%28%E3%83%97%E3%83%AD%E3%83%AC%E3%82%B9%E3%83%A9%E3%83%BC%29) | (11, 9, 9) | Pisces | Ring name AKIRA; same person as #446. MASTER-PART: 'Akira' 22->4; Life Path is a master number (11), kept per method |
| 470 | Ｃ・Ｗ・アンダーソン (KoC2) = C.W. Anderson | C.W. Ashford | Christopher Wright | 1971-01-07 | [en.wikipedia.org](https://en.wikipedia.org/wiki/C._W._Anderson) | (8, 8, 2) | Capricorn | Ring name C.W. Anderson. |
| 471 | Ｇ・Ｏ＝ブライト (KoC2) = Gary Albright | Bright Star | Gary Mitchell Albright | 1963-05-18 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Gary_Albright) | (6, 3, 7) | Taurus | Fire Pro G・O＝ブライト = Gary Albright (table lists G・O＝ブライト as an alt name). Died Jan 7, 2000. |
| 472 | ＩＳＡＭＩ (KoC2) = isami | Brave Heart | Isami Kodaka | 1981-09-27 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%9C%A8%E9%AB%99%E3%82%A4%E3%82%B5%E3%83%9F) | (1, 4, 9) | Libra | Wrestled as 'isami' (lowercase) after leaving KAIENTAI DOJO — the KoC2-era name. |
| 473 | ＩＺＵ (KoC2) = IZU | Izu Peninsula | Jun Izumida | 1965-10-28 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E6%B3%89%E7%94%B0%E7%B4%94) | (5, 11, 7) | Scorpio | IZU was his painted-wrestler alter ego in NOAH. Died ~Jan 25, 2017. Expression is a master number (11), kept per method |
| 474 | ＫＥＮＴＡ (KoC2) = KENTA | Orange Bullet | Kenta Kobayashi | 1981-03-12 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Kenta_Kobayashi) | (7, 7, 5) | Pisces | Ring name KENTA. |
| 475 | Ｌｏｗｋｉ (KoC2) = Low Ki | Ebb | Brandon Silvestry | 1979-09-06 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Low_Ki) | (5, 1, 3) | Virgo | Ring name Low Ki. |
| 476 | Ｍｒ．芦屋 (KoC2) = Mr. Gannosuke | Reed House | Masashi Honda | 1968-06-20 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E3%83%9F%E3%82%B9%E3%82%BF%E3%83%BC%E9%9B%81%E4%B9%8B%E5%8A%A9) | (5, 4, 9) | Gemini | Ring name ミスター雁之助 (Mr. Gannosuke); Fire Pro Returns FAQ maps Mr.芦屋 to him. |
| 477 | Ｓ・ドルフィン (KoC2) = Super Delfin | Porpoise | Hiroto Wakita | 1967-09-22 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E3%82%B9%E3%83%9A%E3%83%AB%E3%83%BB%E3%83%87%E3%83%AB%E3%83%95%E3%82%A3%E3%83%B3) | (9, 6, 5) | Virgo | Ring name スペル・デルフィン (Super Delfin). Family name is Wakita, not Wakabayashi. |
| 478 | Ｓ・Ｓ・マシン (KoC2) = Super Strong Machine | Steel Engine | Junji Hirata | 1956-12-20 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/%E5%B9%B3%E7%94%B0%E6%B7%B3%E5%97%A3) | (8, 4, 5) | Sagittarius | Ring name スーパー・ストロング・マシン (Super Strong Machine); same person as #356. Birth date is Dec 20, not Dec 21. |
| 480 | ＷＡＫＡゆきぐに (KoC2) = TAKA Michinoku | Waka Snow | Takao Yoshida | 1973-10-26 | [en.wikipedia.org](https://en.wikipedia.org/wiki/Taka_Michinoku) | (11, 3, 6) | Scorpio | Fire Pro WAKAゆきぐに = TAKAみちのく. Real name per en.wiki + National Diet Library authority record (ja.wiki omits it; one low-quality site claims 佐藤隆 instead). Life Path is a master number (11), kept per method |
| 481 | ＺＹＭＡ (KoC2) = CIMA | Zyme Catalyst | Nobuhiko Oshima | 1977-11-15 | [ja.wikipedia.org](https://ja.wikipedia.org/wiki/CIMA_%28%E3%83%97%E3%83%AD%E3%83%AC%E3%82%B9%E3%83%A9%E3%83%BC%29) | (5, 7, 4) | Scorpio | Fire Pro ZYMA = CIMA. |

## Table 2 — NO-SOURCE entries (21)

| # | Original identity | V2 canon name | Reason |
|---|---|---|---|
| 309 | 佐川 哲 (KoC2) | Colt Rivers | **NO-SOURCE** — No wrestler found (only a fictional movie character and a baseball-game character); presumed fictional/CAW name. |
| 312 | 侍 (KoC2) | Ronin Kaze | **NO-SOURCE** — Generic label ('samurai'), not a person. KoC2 article shows 侍 only in move names. |
| 326 | 大坪 一樹 (KoC2) | Sequoia Holt | **NO-SOURCE** — No wrestler found; presumed fictional/CAW name. |
| 332 | 女子レスラー (KoC2) | Bryn Shield | **NO-SOURCE** — Generic label ('female wrestler'), not a person. |
| 334 | 宇宙人 (KoC2) | Xeno | **NO-SOURCE** — Generic label ('alien'), not a person. |
| 357 | 廣戸 聡一 (KoC2) | Gates Porter | **NO-SOURCE** — Real person identified (Soichi Hiroto, sports therapist, 4-Stance Theory founder) but only the birth YEAR (1961) is public — no month/day, so LP and sun sign cannot be computed. |
| 366 | 明田 幸三 (KoC2) | Harlan Brightfield | **NO-SOURCE** — No wrestler found; presumed fictional/CAW name. (武田幸三 is a different person, a kickboxer, and is not the Fire Pro model.) |
| 377 | 松木 光次郎 (KoC2) | Evergreen | **NO-SOURCE** — No wrestler found; presumed fictional/CAW name. (Fire Pro's 松永光弘 parody is デンジャー松原, not this.) |
| 381 | 桜木“ジェット”旅人 (KoC2) | Jet Sakura | **NO-SOURCE** — No wrestler found; presumed fictional/CAW name. |
| 383 | 梶井 直久 (KoC2) | Scull | **NO-SOURCE** — No wrestler found; presumed fictional/CAW name. |
| 407 | 火野 まさる (KoC2) | Scorch | **NO-SOURCE** — No wrestler found; presumed fictional/CAW name. (火野裕士 is a different person.) |
| 411 | 田中 秀和 (KoC2) | Prime Field | **NO-SOURCE** — A kickboxer of this name exists (debut Dec 2004) but has no public birth date and no Wikipedia article; no wrestler of this name. |
| 416 | 白鬼 (KoC2) | White Oni | **NO-SOURCE** — No wrestler found ('white demon/oni' label); presumed fictional/CAW name. |
| 420 | 矢吹 光世 (KoC2) | Wind Arrow | **NO-SOURCE** — No wrestler found; presumed fictional/CAW name. (矢吹正道 is a boxer, different person.) |
| 426 | 空手家 (KoC2) | Empty Hand | **NO-SOURCE** — Generic label ('karateka'), not a person. |
| 441 | 豊田 みつる (KoC2) | Fertile Field | **NO-SOURCE** — No wrestler found; presumed fictional/CAW name. |
| 462 | 魔界１号 (KoC2) | The First Demon | **NO-SOURCE** — Fictional Makai Club member (KoC2 original). |
| 463 | 魔界２号 (KoC2) | The Second Demon | **NO-SOURCE** — Fictional Makai Club member (KoC2 original). |
| 464 | 魔界４号 (KoC2) | The Fourth Demon | **NO-SOURCE** — Fictional Makai Club member (KoC2 original). Note: there is no 魔界３号. |
| 465 | 魔界５号 (KoC2) | The Fifth Demon | **NO-SOURCE** — Fictional Makai Club member (KoC2 original). |
| 479 | ＳＨＯＧＵＮ (KoC2) | Daimyo | **NO-SOURCE** — String-table-only; no 2004-era wrestler found. The only known SHOGUN is Shogun Okamoto (pro debut 2012, postdates KoC2). |

## 5. Master-part entries — Mars-call territory (25 entries)

Each name part below sums to a master number (11/22/33) before reduction — the
same situation as "Guido" in Terrance Guido Gerin. The standard method reduces
the part; the last column shows the Expression Mars would get if he made the same
keep-11/keep-22/keep-33 call for that entry. His call, not assumed.

| # | Real name | Master part(s) | Standard Exp | Exp if Mars keeps the master |
|---|---|---|---|---|
| 319 | Kyohei Wada | 'Wada' 11->2 | 3 | 3 |
| 320 | Kuniyoshi Wada | 'Wada' 11->2 | 7 | 7 |
| 330 | Maunakea Mossman | 'Maunakea' 22->4; 'Mossman' 22->4 | 8 | 8 |
| 347 | Kazuo Yamazaki | 'Yamazaki' 33->6 | 8 | 8 |
| 351 | Ryoji Sai | 'Sai' 11->2 | 7 | 7 |
| 352 | Isao Takagi | 'Takagi' 22->4 | 3 | 3 |
| 375 | Takashi Sugiura | 'Sugiura' 33->6 | 3 | 3 |
| 376 | Kazunari Murakami | 'Murakami' 33->6 | 8 | 8 |
| 385 | Minoru Fujita | 'Fujita' 22->4 | 4 | 4 |
| 386 | Kazuyuki Fujita | 'Fujita' 22->4 | 3 | 3 |
| 389 | Katsumi Usuda | 'Katsumi' 22->4 | 7 | 7 |
| 390 | Tadashi Takagi | 'Takagi' 22->4 | 3 | 3 |
| 401 | Ryuji Yamakawa | 'Yamakawa' 22->4 | 6 | 33 |
| 404 | Satoru Asako | 'Satoru' 22->4; 'Asako' 11->2 | 6 | 33 |
| 413 | Ryusuke Taguchi | 'Taguchi' 33->6 | 9 | 9 |
| 419 | Nobuhiko Takada | 'Takada' 11->2 | 7 | 7 |
| 429 | Nobutaka Araya | 'Nobutaka' 22->4 | 5 | 5 |
| 433 | Tatsumi Fujinami | 'Tatsumi' 22->4 | 6 | 33 |
| 434 | Tatsumi Fujinami | 'Tatsumi' 22->4 | 6 | 33 |
| 442 | Shiro Koshinaka | 'Shiro' 33->6 | 5 | 5 |
| 446 | Akira Nogami | 'Akira' 22->4 | 9 | 9 |
| 460 | Fuyuki Takahashi | 'Takahashi' 33->6 | 9 | 9 |
| 461 | Kazuo Takahashi | 'Takahashi' 33->6 | 8 | 8 |
| 468 | Yusaku Shimoda | 'Shimoda' 33->6 | 5 | 5 |
| 469 | Akira Nogami | 'Akira' 22->4 | 9 | 9 |

## 6. Date & name conflicts and identification notes

### Date conflicts (value used is in Table 1; the rival value is recorded here)

- **#456 Shinsuke Abe (referee):** the ja.wiki infobox (added in a single Apr 2023
  revision) says 1972, but the lead text, the [[Category:1974年生]] category, and the
  original 2005 article all say 1974 — the infobox year looks like a typo introduced
  with the infobox. Using Jul 4, 1974 (LP 5; 1972 would give LP 3).
- **#461 Kazuo Takahashi:** martialbot says Mar 12, 1969; most sources incl. ja.wiki
  say Mar 13. Using Mar 13 (LP 5; Mar 12 would give LP 4).
- **#341/#408/#409 Keiichi Yamada (Liger):** some sources say Nov 30, 1964; ja + en
  Wikipedia agree Nov 10, 1964. Using Nov 10 (LP 5; Nov 30 would give LP 7).
- **#424 Taichiro Maki (Taichi):** some sources say July 19, 1980; ja.wiki says Mar 19,
  1980. Using Mar 19 (LP 4; Jul 19 would give LP 8).
- **#356/#478 Junji Hirata:** some sources say Dec 21, 1956; ja.wiki says Dec 20. Using
  Dec 20 (LP 8; Dec 21 would give LP 9).
- **#365 Akitoshi Saito:** ja.wiki gives month-day only (Aug 8); year 1965 from en.wiki
  + Cagematch.

### Name conflicts / spelling

- **#396/#467 Keiji Muto:** en.wiki spelling 'Muto' used; 'Keiji Mutoh' would give
  (8, 4, 5) instead of (8, 5, 5). Same call as Sections A and B.
- **#374 Tomoaki Honma:** en.wiki spelling 'Honma' used; strict Hepburn 'Homma'
  would give (7, 8, 2) instead of (7, 9, 2).
- **#337 Tsuyoshi Kosaka:** 'Kosaka' not 'Kohsaka' (Section A #78).
- **#369 Akebono:** en.wiki birth name 'Chadwick Ha'aheo Rowan' used; ja.wiki gives
  the variant 'Chad George Haaheo Rowan'.
- **#349 Naofumi Yamamoto:** en.wiki gives his kanji as 山本尚史; KoC2 uses 山本尚文
  (same reading, numbers unaffected).
- **#351 Ryoji Sai:** Korean name 최영이 (Choi Yong-i) is listed in the article but
  not identified as the birth name — numbers use Ryoji Sai (same call as Kanemoto,
  Section A #61). If Mars rules the Korean name is the birth name, the triple changes.
- **#450 Koji Kanemoto:** Korean name 김일우 (Kim Il-woo) listed but not identified as
  the birth name — numbers use Koji Kanemoto (Section A #61).
- **#368 Yo Konbu / Tatsuo Hoshino:** the article's 本名 is 呂建夫 (read ヨ・コンブ);
  星野建夫 (Tatsuo Hoshino) is his 通名 (common-use Japanese name). Primary follows
  the birth-name rule; the alt triple is in the table note.
- **#455 Kwak Kwang-Woong / Mitsuo Yoshida:** birth name Kwak Kwang-Woong is primary
  (Austin precedent); the Mitsuo Yoshida alt triple is in the table note.
- **#424 Taichiro Maki:** real name per ja.wiki, caveated there as '(from past news
  articles)'.
- **#440 Kengo:** single-name entry; no real name is stated in the article.
- **#379 Ryushi Yanagisawa** (not 'Ryuji') and **#457 Masashi Aoyagi** (not 'Seiji'):
  the articles' own readings are りゅうし and まさし.
- **#459 Tatsuhito Takaiwa:** the article's own reading is たつひと (not the usual
  りゅういち for 竜一); birth name Go Yong-Il used per Section A #60.

### Identification notes (Fire Pro parody mapping + other links)

Parody entries and their documented models: #308 Satake, #315 Murahama, #316 Maeda,
#336 Anjo, #337 Kosaka, #338 Kuroda, #358 Mochizuki, #361 Gran Naniwa, #369 Akebono,
#378 Sakuraba, #382 Yoshida, #384 Fujiwara, #385 Minoru Fujita, #386 Kazuyuki Fujita,
#390 Sanshiro Takagi, #400 Onita, #401 Yamakawa, #402 Yoshihisa Yamamoto, #419 Takada,
#423 Yuki Ishikawa, #425 Jinsei Shinzaki, #438 Minoru Suzuki, #439 Kenzo Suzuki, #447
Ogawa, #449 Kanehara, #466 Tachihikari, #471 Gary Albright, #480 TAKA Michinoku, #481
CIMA. Other identifications: #340 Fugō Fugō Yumero = Tadahiro Fujisaki; #350 Yamagasa
Jet Shinsuke = Shinsuke Sumitani; #352 Arashi = Isao Takagi; #354 Curry Man =
Christopher Daniel Covell (same person as Section B #154); #362/#363 Great Koji =
Satoshi Kojima; #467 Kokushimusou = Keiji Muto's third persona; #468 Kuroge Wagyuta =
Rikiya Fudo (real name Yusaku Shimoda); #472 isami = Isami Kodaka; #473 IZU = Jun
Izumida's painted alter ego; #476 Mr. Ashiya = Mr. Gannosuke (Masashi Honda).

### Weak sources (kept, with the caveat recorded)

- **#389 Katsumi Usuda — PROVISIONAL:** the link rests on a single KoC2 edit-mode fan
  blog (EVERGREEN, Rakuten) saying the 楠田政美 face part is Usuda's face. If Mars
  rejects it, flip to NO-SOURCE.
- **#365 Akitoshi Saito:** year 1965 from en.wiki + Cagematch (ja.wiki has month-day
  only).
- **#480 Takao Yoshida:** real name is not in ja.wiki; confirmed via en.wiki, Rakuten
  Books author bio, and the National Diet Library authority record. One low-quality
  site claims 本名：佐藤隆 — rejected against 6+ sources. The Fire Pro X in-game
  birthday for the character (Nov 13, 1974) is fictional; the real Oct 26, 1973 is used.
- **#424 Taichiro Maki:** real name caveated in ja.wiki (see above).
- **#456 Shinsuke Abe:** year dispute (see above).

## Files

- This file: `lanes/bios-numbers/BIRTH_NUMBERS_308-481.md`
- Computation engine: `lanes/bookchar-numbers/bannon_numbers.py` (D3 validated)
- Method: `canon/godwithin/numbered_roster.md` in repo mhvnsnt/Bannon
- Sources: `~/workspace/grok-declined-items/CANONIZATION_LIST.md`,
  `~/workspace/bannon-verify-and-complete/CANON_NAMES_SUGGESTIONS.md`
