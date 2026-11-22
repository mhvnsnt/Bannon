# Birth data + numbers — canon entries 133–307 (Section 3, KoC2 new faces, first half)

Section B of the Bannon canon program. Mars's directive (2026-11-19): unmatched pulled-in wrestlers get NEW bios + canon entries with NUMBERED astrology and numerology based on their REAL SOURCE — the real wrestler's birth data drives the numbers, same method as the four Numbered characters. This file is the data layer only: birth data + computed numbers. Bios come later, after the re-match round. Nothing here has been committed.

## Method validation — the four Numbered reproduced: YES (4/4 PASS)

Computed with the D3 lane's validated script, `lanes/bookchar-numbers/bannon_numbers.py` (re-run here as a sanity check — all four pass). Method per `canon/godwithin/numbered_roster.md`, section "How the numbers were computed (Bannon's method)":

- **Life Path:** reduce month, day, year SEPARATELY to single digits, add, reduce; master 11/22/33 KEPT if the final total lands on one.
- **Expression:** Pythagorean 1–9 chart (1=AJS, 2=BKT, 3=CLU, 4=DMV, 5=ENW, 6=FOX, 7=GPY, 8=HQZ, 9=IR); sum each name part separately, reduce each part, add parts, reduce; final total keeps master.
- **Soul Urge:** vowels (A,E,I,O,U) in the full name only, reduce; a master total is noted, the reduced digit stored.

| Numbered character | Real counterpart | Birth data | Computed (LP, Exp, SU) | Expected |
|---|---|---|---|---|
| Perk Spangled | Kurt Steven Angle | Dec 9, 1968 | (9, 5, 1) | (9, 5, 1) — PASS |
| Stone Core | Steven James Anderson | Dec 18, 1964 | (5, 7, 1) | (5, 7, 1) — PASS |
| O. Godd Damme | Robert Szatkowski | Dec 18, 1970 | (2, 7, 9) | (2, 7, 9) — PASS |
| Wildebeest | Terrance Guido Gerin | Oct 7, 1975 | (3, 22, 7) | (3, 22, 7) — PASS (only with Mars's special keep-11 call on "Guido"; standard method gives Exp 4) |

Cautions applied: the C++ GematriaCalculator uses A=1..Z=26 ordinal mapping — that feeds a physics multiplier only, NOT the roster method; it was not used. The Wildebeest keep-11 exception was NOT applied to anyone else (`keep_part_masters=False` for all 131 computed entries). Accented letters were normalized to base Latin before computing (é→e, ü→u, ç→c, ã→a, etc.) because the script silently skips non-ASCII characters. Generational suffixes (Jr./Sr./II) were dropped for computation and noted per row. Japanese names use Hepburn romanization, given-name-first, as spelled in the cited source.

## Summary

| Category | Count |
|---|---:|
| Full triples computed (birth date + real name) | **131** |
| &nbsp;&nbsp;— direct real-person entries | 45 |
| &nbsp;&nbsp;— Fire Pro model-mapped entries | 70 |
| &nbsp;&nbsp;— version variants (same person as another entry) | 14 |
| &nbsp;&nbsp;— INFERRED links (flagged, need Mars's call) | 2 |
| PARTIAL (name or date incomplete — half the numbers only) | **2** |
| NO-SOURCE (no identifiable real person) | **42** |
| **Total entries 133–307** | **175** |

**Astrology:** sun sign from birth date for every entry with a birth date (133 entries). Birth time is unknown for essentially everyone, so there is no rising sign, moon sign, or house data — recorded as "birth time unknown" on every row. The repo manifest stores only the (LP, Exp, SU) triple plus occasional comments, so the sun sign is the astrology deliverable here.

## Judgment calls — these are the agent's calls, NOT Mars's rulings

1. **Fire Pro model mapping (70 entries).** Many KoC2 entries are fictional Spike/Fire Pro characters with a DOCUMENTED real-life model on the Japanese Wikipedia page "ファイヤープロレスリングの登場レスラー" (Fire Pro Wrestling appearing wrestlers). For those, the MODEL's birth data drives the numbers — consistent with the Numbered pattern (fictional name, real person's numbers). If Mars disagrees, those 70 rows flip to NO-SOURCE.
2. **INFERRED links (2 entries + 3 flagged model links).** #271 Muhammad Dari → Muhammad Ali and #273 Ryan Stacy → Ryan Gracie follow documented patterns but are NOT directly documented; they are flagged INFERRED and flip to NO-SOURCE if Mars rejects them. Three more are documented-but-weak and flagged in their notes: #152 Kasa Kokushimusou (unexplained "Kasa" prefix), #215 Haiti (alias-level link to Hayabusa), #282 Rugall Robhankin (surname matches Vovchanchyn's Fire Pro alias, first name differs).
3. **Birth-name rule.** Where a source gives a birth name distinct from the famous name, the birth name was used (Ken Shamrock → Kenneth Wayne Kilpatrick; Antonio Inoki → Kanji Inoki; Muhammad Ali → Cassius Marcellus Clay), following the Numbered precedent (Steve Austin → Steven James Anderson). The famous-name alternative is noted where it changes the triple.
4. **Date discrepancies.** Where sources disagree on a birth date, Wikipedia's date was used as primary and the alternative (with its effect on the triple) is noted: #157 King Adamo, #176 The Predator, #228 Big Bear Wiley.
5. **Research method.** Birth data was gathered from Wikipedia (English + Japanese) via the Wikipedia API, plus profightdb and Accelerator3359 where Wikipedia has no date. Every row carries its source URL.

## Entries

### 133. マスク・ド・パンサーV (Mask de Panther V) (KoC2)

- **V2 suggested canon name:** Vance Pard
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: fictional masked variant. Base Mask de Panther = 1st Tiger Mask (Satoru Sayama), but the V/W numbering implies distinct people (cf. Panther 2 = Misawa, IV = 4th Tiger Mask) and no real Tiger Mask V exists.

### 134. マスク・ド・パンサーW (Mask de Panther W) (KoC2)

- **V2 suggested canon name:** Wade Pard
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: fictional masked variant; no real Tiger Mask W exists (the anime Tiger Mask W is a fictional character, 2016 — after KoC2).

### 135. えぼすさん (Ebosu-san (Ebessan)) (KoC2)

- **V2 suggested canon name:** Lucky Finn
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: Ebessan is a real masked comedy wrestler, but his real identity is not public and his claimed birthday (Jan 10, 1976) is kayfabe (the Toka Ebisu festival date), not a real birth date. Multiple generations have played the role.

### 136. おいしんぼ仮面 (Oishinbo Kamen) (KoC2)

- **V2 suggested canon name:** Umami Kid
- **Status:** PARTIAL — person identified, but name or birth date incomplete
- **Real source:** Kuishinbo Kamen (real name not public)
- **Real name:** (real name not public)
- **Birth date:** Aug 19, 1975
- **Source:** https://ja.wikipedia.org/wiki/くいしんぼう仮面
- **Numerology (LP, Exp, SU):** LP 4 only (partial — see note)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** PARTIAL: Fire Pro model is Kuishinbo Kamen himself. Birth date Aug 19, 1975 is public, but his real name is not — LP + sun sign computed; Exp/SU pending a real name.

### 137. かっぱ (Kappa) (KoC2)

- **V2 suggested canon name:** Kappa Kid
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: generic animal mascot (kappa, river imp) — no real person.

### 138. くま (Kuma (Bear)) (KoC2)

- **V2 suggested canon name:** Kodiak
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: generic animal mascot (bear) — no real person.

### 139. ひょう (Hyou (Leopard)) (KoC2)

- **V2 suggested canon name:** Amur
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: generic animal mascot (leopard) — no real person.

### 140. アイアン・ブラスター (Iron Blaster) (KoC2)

- **V2 suggested canon name:** Ike Cannon
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Road Warrior Animal (Joseph Michael Laurinaitis)
- **Real name:** Joseph Michael Laurinaitis
- **Birth date:** Sep 12, 1960
- **Source:** https://en.wikipedia.org/wiki/Road_Warrior_Animal
- **Numerology (LP, Exp, SU):** (1, 5, 4)
- **Astrology:** Sun in Virgo; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Road Warrior Animal. Died Sep 22, 2020.

### 141. アステカ・ジュニア (Azteca Junior) (KoC2)

- **V2 suggested canon name:** Sol Marquez
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Dragon Kid (Nobuyoshi Nakamura)
- **Real name:** Nobuyoshi Nakamura
- **Birth date:** Feb 2, 1976
- **Source:** https://en.wikipedia.org/wiki/Dragon_Kid
- **Numerology (LP, Exp, SU):** (9, 1, 3)
- **Astrology:** Sun in Aquarius; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Dragon Kid. Real name is public (Nobuyoshi Nakamura).

### 142. アックス・ドゥガン (Axe Dugan) (KoC2)

- **V2 suggested canon name:** Hatchet Doyle
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Hulk Hogan (Terry Gene Bollea)
- **Real name:** Terry Gene Bollea
- **Birth date:** Aug 11, 1953
- **Source:** https://en.wikipedia.org/wiki/Hulk_Hogan
- **Numerology (LP, Exp, SU):** (1, 11, 9)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Hulk Hogan. Died Jul 24, 2025.

### 143. アブドル・ザ・デンジャー (Abdul the Danger) (KoC2)

- **V2 suggested canon name:** Rex Hazard
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Abdullah the Butcher (Lawrence Robert Shreve)
- **Real name:** Lawrence Robert Shreve
- **Birth date:** Jan 11, 1941
- **Source:** https://en.wikipedia.org/wiki/Abdullah_the_Butcher
- **Numerology (LP, Exp, SU):** (9, 2, 5)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Abdullah the Butcher. Parody rename (Abdul the Danger).

### 144. アンドレィ・ジルバ (Andrei Silva) (KoC2)

- **V2 suggested canon name:** Vanya Kovac
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Wanderlei Silva (Wanderlei Cesar da Silva)
- **Real name:** Wanderlei Cesar da Silva
- **Birth date:** Jul 3, 1976
- **Source:** https://en.wikipedia.org/wiki/Wanderlei_Silva
- **Numerology (LP, Exp, SU):** (6, 7, 1)
- **Astrology:** Sun in Cancer; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Wanderlei Silva (listed as an alias of Andre Dynamite). 'da' counted as a name part.

### 145. ウイニング亀村 (Winning Kamemura) (KoC2)

- **V2 suggested canon name:** Toby Terrapin
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: Fire Pro original character; no documented real-life model.

### 146. ウォルフ・バーン (Wolf Burn) (KoC2)

- **V2 suggested canon name:** Blaze Wolford
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Volk Han (Magomedkhan Amanulayevich Gamzatkhanov)
- **Real name:** Magomedkhan Amanulayevich Gamzatkhanov
- **Birth date:** Apr 15, 1961
- **Source:** https://en.wikipedia.org/wiki/Volk_Han
- **Numerology (LP, Exp, SU):** (9, 6, 6)
- **Astrology:** Sun in Aries; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Volk Han. Full Russian name incl. patronymic used.

### 147. エイジ・ナコタ (Eiji Nakota) (KoC2)

- **V2 suggested canon name:** Coyote Cole
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 148. エドワード・アイフル (Edward Ifle) (KoC2)

- **V2 suggested canon name:** Gus Ironwood
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 149. エル・サムライ (El Samurai) (KoC2)

- **V2 suggested canon name:** Ronin
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** El Samurai (Osamu Matsuda)
- **Real name:** Osamu Matsuda
- **Birth date:** Apr 19, 1966
- **Source:** https://en.wikipedia.org/wiki/El_Samurai
- **Numerology (LP, Exp, SU):** (9, 4, 6)
- **Astrology:** Sun in Aries; birth time unknown (no moon/rising/houses)

### 150. オオカミ (Ookami (Wolf)) (KoC2)

- **V2 suggested canon name:** Fenrir
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: generic animal mascot (wolf) — no real person.

### 151. オッキー沖田 (Okkie Okita) (KoC2)

- **V2 suggested canon name:** Ollie Underwood
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 152. カサ黒師無双 (Kasa Kokushimusou) (KoC2)

- **V2 suggested canon name:** Kuro Kage
- **Status:** Version variant — same person as another entry; same birth data
- **Real source:** Keiji Muto (Kokushimusou persona)
- **Real name:** Keiji Muto
- **Birth date:** Dec 23, 1962
- **Source:** https://en.wikipedia.org/wiki/Keiji_Muto
- **Numerology (LP, Exp, SU):** (8, 5, 5)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)
- **Notes:** Variant of #164: Kokushimusou is Muto's black-clad persona (ja.wp redirects Kokushimusou to Muto). The 'Kasa' prefix is unexplained in sources; same birth data as #164. Spelling note: en.wp 'Muto'; canon uses 'Mutoh' — 'Keiji Mutoh' would give (8,4,5) instead of (8,5,5).

### 153. カズ・ハヤシ (Kaz Hayashi) (KoC2)

- **V2 suggested canon name:** Trey Grove
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Kaz Hayashi (Kazuhiro Hayashi)
- **Real name:** Kazuhiro Hayashi
- **Birth date:** May 18, 1973
- **Source:** https://en.wikipedia.org/wiki/Kaz_Hayashi
- **Numerology (LP, Exp, SU):** (7, 9, 3)
- **Astrology:** Sun in Taurus; birth time unknown (no moon/rising/houses)

### 154. カリー・マスク (Curry Mask) (KoC2)

- **V2 suggested canon name:** Tikka Masala
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Curry Man / Christopher Daniels (Christopher Daniel Covell)
- **Real name:** Christopher Daniel Covell
- **Birth date:** Mar 24, 1970
- **Source:** https://en.wikipedia.org/wiki/Christopher_Daniels
- **Numerology (LP, Exp, SU):** (8, 1, 1)
- **Astrology:** Sun in Aries; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro 'Curry Mask' = Curry Man (Fire Pro Returns/Z guides confirm the name mapping). Current Wikipedia order 'Christopher Daniel Covell'; older sources 'Daniel Christopher Covell' — same triple either way (addition is order-independent).

### 155. カルロス・クラウザー (Carlos Krauser) (KoC2)

- **V2 suggested canon name:** Klaus Voss
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Karl Gotch (Charles Istaz)
- **Real name:** Charles Istaz
- **Birth date:** Aug 3, 1924
- **Source:** https://en.wikipedia.org/wiki/Karl_Gotch
- **Numerology (LP, Exp, SU):** (9, 6, 7)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Karl Gotch. Died Jul 28, 2007.

### 156. カルロス・ヒューストン (Carlos Houston) (KoC2)

- **V2 suggested canon name:** Cosmo Reyes
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 157. キング・アダモ (King Adamo) (KoC2)

- **V2 suggested canon name:** Adam Crown
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** King Adamo / Skulu (Televise Masalosalo)
- **Real name:** Televise Masalosalo
- **Birth date:** Apr 2, 1973
- **Source:** https://en.wikipedia.org/wiki/Skulu
- **Numerology (LP, Exp, SU):** (8, 7, 3)
- **Astrology:** Sun in Aries; birth time unknown (no moon/rising/houses)
- **Notes:** Died Dec 21, 2020. Discrepancy: profightdb gives Apr 1, 1973 + middle name 'Samuelu' (Televise Samuelu Masalosalo) — that variant would give (7,9,6). Wikipedia (Apr 2) used as primary.

### 158. キング・ジョー (King Joe) (KoC2)

- **V2 suggested canon name:** Joey Royale
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Samoa Joe (Nuufolau Joel Seanoa)
- **Real name:** Nuufolau Joel Seanoa
- **Birth date:** Mar 17, 1979
- **Source:** https://en.wikipedia.org/wiki/Samoa_Joe
- **Numerology (LP, Exp, SU):** (1, 1, 4)
- **Astrology:** Sun in Pisces; birth time unknown (no moon/rising/houses)
- **Notes:** SDH roster lists him as 'King (Samoa) Joe'; KoC2 shortens to King Joe.

### 159. キース・ラーニング (Keith Learning) (KoC2)

- **V2 suggested canon name:** Les Tome
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 160. ギガンテス (Gigantes) (KoC2)

- **V2 suggested canon name:** Jotun
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Gigantes / The Wall / Malice (Jerry Tuite)
- **Real name:** Jerry Tuite
- **Birth date:** Dec 27, 1966
- **Source:** https://www.accelerator3359.com/Wrestling/bios/malice.html
- **Numerology (LP, Exp, SU):** (7, 7, 4)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)
- **Notes:** Tuite wrestled as Gigantes in AJPW RO&D (2003). Died Dec 5, 2003. DOB per Accelerator3359 bio (12/27/66).

### 161. ギャランドゥー・リベラ (Garandou Rivera) (KoC2)

- **V2 suggested canon name:** Garland Rivers
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Juventud Guerrera (Eduardo Anibal Gonzalez Hernandez)
- **Real name:** Eduardo Anibal Gonzalez Hernandez
- **Birth date:** Nov 23, 1974
- **Source:** https://en.wikipedia.org/wiki/Juventud_Guerrera
- **Numerology (LP, Exp, SU):** (1, 2, 4)
- **Astrology:** Sun in Sagittarius; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Juventud Guerrera.

### 162. クリントン・Ｌ・ジョンソン (Clinton L. Johnson) (KoC2)

- **V2 suggested canon name:** Prez Landry
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 163. グラン・マリポーサ (Gran Mariposa) (KoC2)

- **V2 suggested canon name:** Flutter Byrd
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Gran Hamada (Hiroaki Hamada)
- **Real name:** Hiroaki Hamada
- **Birth date:** Nov 27, 1950
- **Source:** https://en.wikipedia.org/wiki/Gran_Hamada
- **Numerology (LP, Exp, SU):** (8, 9, 1)
- **Astrology:** Sun in Sagittarius; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Gran Hamada. Died Feb 15, 2025.

### 164. グレート・ムタ (Great Muta) (KoC2)

- **V2 suggested canon name:** Malachi Hood
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** The Great Muta / Keiji Muto
- **Real name:** Keiji Muto
- **Birth date:** Dec 23, 1962
- **Source:** https://en.wikipedia.org/wiki/Keiji_Muto
- **Numerology (LP, Exp, SU):** (8, 5, 5)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)
- **Notes:** Spelling note: en.wp 'Muto'; canon uses 'Mutoh' — 'Keiji Mutoh' would give (8,4,5) instead of (8,5,5). Same birth data also drives #152, #266–270.

### 165. グレート司馬 (Great Shiba) (KoC2)

- **V2 suggested canon name:** Akita Ridge
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Giant Baba (Shohei Baba)
- **Real name:** Shohei Baba
- **Birth date:** Jan 23, 1938
- **Source:** https://en.wikipedia.org/wiki/Giant_Baba
- **Numerology (LP, Exp, SU):** (9, 7, 4)
- **Astrology:** Sun in Aquarius; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Giant Baba. Died Jan 31, 1999.

### 166. ケイン・ハーロック (Kane Harlock) (KoC2)

- **V2 suggested canon name:** Rover Harlow
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Ken Shamrock (Kenneth Wayne Kilpatrick)
- **Real name:** Kenneth Wayne Kilpatrick
- **Birth date:** Feb 11, 1964
- **Source:** https://en.wikipedia.org/wiki/Ken_Shamrock
- **Numerology (LP, Exp, SU):** (6, 3, 8)
- **Astrology:** Sun in Aquarius; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Ken Shamrock. Birth name per Wikipedia is Kenneth Wayne Kilpatrick (ne Kilpatrick, later Nance) — birth name used per the Numbered method (cf. Austin/Anderson). 'Kenneth Wayne Shamrock' would give (6,8,5).

### 167. ケリー・テキサン (Kelly Texan) (KoC2)

- **V2 suggested canon name:** Tex Callahan
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Terry Funk (Terrance Dee Funk)
- **Real name:** Terrance Dee Funk
- **Birth date:** Jun 30, 1944
- **Source:** https://en.wikipedia.org/wiki/Terry_Funk
- **Numerology (LP, Exp, SU):** (9, 6, 6)
- **Astrology:** Sun in Cancer; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Terry Funk. Died Aug 23, 2023.

### 168. ケリー・ボギー (Kelly Bogie) (KoC2)

- **V2 suggested canon name:** Bayou Beaumont
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Terry Gordy (Terry Ray Gordy)
- **Real name:** Terry Ray Gordy
- **Birth date:** Apr 23, 1961
- **Source:** https://en.wikipedia.org/wiki/Terry_Gordy
- **Numerology (LP, Exp, SU):** (8, 1, 3)
- **Astrology:** Sun in Taurus; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Terry Gordy. 'Sr.' suffix dropped for computation. Died Jul 16, 2001.

### 169. ケンタウロ・ボヘミア (Kentauro Bohemia) (KoC2)

- **V2 suggested canon name:** Chet Centaur
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Antonio Rodrigo Nogueira
- **Real name:** Antonio Rodrigo Nogueira
- **Birth date:** Jun 2, 1976
- **Source:** https://en.wikipedia.org/wiki/Antônio_Rodrigo_Nogueira
- **Numerology (LP, Exp, SU):** (4, 3, 4)
- **Astrology:** Sun in Gemini; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro alias 'Kentauros Bohemia' under Brazilian Anaconda (Nogueira).

### 170. ケンドー・カシン (Kendo Ka Shin) (KoC2)

- **V2 suggested canon name:** Shinai Kato
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Kendo Kashin (Tokimitsu Ishizawa)
- **Real name:** Tokimitsu Ishizawa
- **Birth date:** Aug 5, 1968
- **Source:** https://en.wikipedia.org/wiki/Kendo_Kashin
- **Numerology (LP, Exp, SU):** (1, 8, 2)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Same person as Section 1 entry #15 (Kendo Ka Shin). DOB is Aug 5, 1968 (not Aug 8).

### 171. ゴールデンハンマー (Golden Hammer) (KoC2)

- **V2 suggested canon name:** Auric Mallet
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Bill Goldberg (William Scott Goldberg)
- **Real name:** William Scott Goldberg
- **Birth date:** Dec 27, 1966
- **Source:** https://en.wikipedia.org/wiki/Bill_Goldberg
- **Numerology (LP, Exp, SU):** (7, 1, 9)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Goldberg.

### 172. サクソン春樹 (Saxon Haruki) (KoC2)

- **V2 suggested canon name:** Saxon Harwood
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Hiromichi Fuyuki
- **Real name:** Hiromichi Fuyuki
- **Birth date:** May 11, 1960
- **Source:** https://en.wikipedia.org/wiki/Hiromichi_Fuyuki
- **Numerology (LP, Exp, SU):** (5, 5, 3)
- **Astrology:** Sun in Taurus; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Hiromichi (Kodo) Fuyuki. Died Mar 19, 2003.

### 173. サム・ポップ (Sam Pop) (KoC2)

- **V2 suggested canon name:** Fizz Pop
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Bob Sapp (Robert Malcolm Sapp)
- **Real name:** Robert Malcolm Sapp
- **Birth date:** Sep 22, 1973
- **Source:** https://en.wikipedia.org/wiki/Bob_Sapp
- **Numerology (LP, Exp, SU):** (6, 1, 1)
- **Astrology:** Sun in Virgo; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Bob Sapp.

### 174. サル (Saru (Monkey)) (KoC2)

- **V2 suggested canon name:** Jocko Vine
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: generic animal mascot (monkey) — no real person.

### 175. ザ・グラジエーター (The Gladiator) (KoC2)

- **V2 suggested canon name:** Spartan Cross
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Mike Awesome (Michael Lee Alfonso)
- **Real name:** Michael Lee Alfonso
- **Birth date:** Jan 24, 1965
- **Source:** https://en.wikipedia.org/wiki/Mike_Awesome
- **Numerology (LP, Exp, SU):** (1, 11, 2)
- **Astrology:** Sun in Aquarius; birth time unknown (no moon/rising/houses)
- **Notes:** The Gladiator was Awesome's ECW/AJPW ring name. Died Feb 17, 2007.

### 176. ザ・プレデター (The Predator) (KoC2)

- **V2 suggested canon name:** Apex Hunt
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** The Predator / Sylvester Terkay (Sylvester Matthew Terkay)
- **Real name:** Sylvester Matthew Terkay
- **Birth date:** Dec 4, 1970
- **Source:** https://en.wikipedia.org/wiki/Sylvester_Terkay
- **Numerology (LP, Exp, SU):** (6, 9, 4)
- **Astrology:** Sun in Sagittarius; birth time unknown (no moon/rising/houses)
- **Notes:** Terkay wrestled as The Predator in Zero-One (2001–2004). Discrepancy: profightdb gives Dec 3, 1970 (LP 5). Wikipedia Dec 4 used as primary.

### 177. ザ・ミステリアス・カグラ (The Mysterious Kagura) (KoC2)

- **V2 suggested canon name:** Ritual Sato
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** The Great Kabuki (Akihisa Mera)
- **Real name:** Akihisa Mera
- **Birth date:** Sep 8, 1948
- **Source:** https://en.wikipedia.org/wiki/The_Great_Kabuki
- **Numerology (LP, Exp, SU):** (3, 5, 8)
- **Astrology:** Sun in Virgo; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: The Great Kabuki.

### 178. ジェット (Jet) (KoC2)

- **V2 suggested canon name:** Jett Lawson
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: 'Jet' appears in Fire Pro only as a minor alias of a Minoru Tanaka-model character — too weak to identify a real person. No standalone real wrestler named Jet.

### 179. ジェネラル・ボルドー (General Bordeaux) (KoC2)

- **V2 suggested canon name:** Claret Duval
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Gerard Gordeau
- **Real name:** Gerard Gordeau
- **Birth date:** Mar 30, 1956
- **Source:** https://en.wikipedia.org/wiki/Gerard_Gordeau
- **Numerology (LP, Exp, SU):** (9, 7, 3)
- **Astrology:** Sun in Aries; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Gerard Gordeau.

### 180. ジミー・ミラン (Jimmy Milan) (KoC2)

- **V2 suggested canon name:** Gino Vogue
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 181. ジム・スティール (Jim Steele) (KoC2)

- **V2 suggested canon name:** Jack Steel
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Jim Steele / Wolf Hawkfield (James Rocha)
- **Real name:** James Rocha
- **Birth date:** May 4, 1967
- **Source:** https://en.wikipedia.org/wiki/Jim_Steele_(wrestler)
- **Numerology (LP, Exp, SU):** (5, 3, 4)
- **Astrology:** Sun in Taurus; birth time unknown (no moon/rising/houses)

### 182. ジャイアント・ロシュモフ (Giant Roshumov) (KoC2)

- **V2 suggested canon name:** Ruslan Kirov
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Andre the Giant (Andre Rene Roussimoff)
- **Real name:** Andre Rene Roussimoff
- **Birth date:** May 19, 1946
- **Source:** https://en.wikipedia.org/wiki/André_the_Giant
- **Numerology (LP, Exp, SU):** (8, 9, 4)
- **Astrology:** Sun in Taurus; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Andre the Giant. Died Jan 28, 1993.

### 183. ジャクソン・フレージア (Jackson Freesia) (KoC2)

- **V2 suggested canon name:** Jesse Bloom
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 184. ジャマール (Jamal) (KoC2)

- **V2 suggested canon name:** Jamboree Jones
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Jamal / Umaga (Edward Smith Fatu)
- **Real name:** Edward Smith Fatu
- **Birth date:** Mar 28, 1973
- **Source:** https://en.wikipedia.org/wiki/Umaga_(wrestler)
- **Numerology (LP, Exp, SU):** (6, 1, 1)
- **Astrology:** Sun in Aries; birth time unknown (no moon/rising/houses)
- **Notes:** Jamal was Fatu's RO&D ring name. Died Dec 4, 2009.

### 185. ジョシュ・バーネット (Josh Barnett) (KoC2)

- **V2 suggested canon name:** Barnaby Barnes
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Josh Barnett (Joshua Lawrence Barnett)
- **Real name:** Joshua Lawrence Barnett
- **Birth date:** Nov 10, 1977
- **Source:** https://en.wikipedia.org/wiki/Josh_Barnett
- **Numerology (LP, Exp, SU):** (9, 1, 9)
- **Astrology:** Sun in Scorpio; birth time unknown (no moon/rising/houses)

### 186. ジョン・ピース (John Peace) (KoC2)

- **V2 suggested canon name:** Pax Mercer
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Johnny Ace (John Hodger Laurinaitis)
- **Real name:** John Hodger Laurinaitis
- **Birth date:** Jul 31, 1962
- **Source:** https://en.wikipedia.org/wiki/John_Laurinaitis
- **Numerology (LP, Exp, SU):** (2, 3, 4)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Johnny Ace.

### 187. ジョージ・ハインズ (George Hines) (KoC2)

- **V2 suggested canon name:** G-Man
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** George Hines (Jackie Fulton)
- **Real name:** George Hines
- **Birth date:** Jun 1, 1963
- **Source:** https://en.wikipedia.org/wiki/Jackie_Fulton
- **Numerology (LP, Exp, SU):** (8, 4, 3)
- **Astrology:** Sun in Gemini; birth time unknown (no moon/rising/houses)
- **Notes:** en.wp (Jackie Fulton) and ja.wp agree: June 1, 1963.

### 188. スコット・ノートン (Scott Norton) (KoC2)

- **V2 suggested canon name:** North Sterling
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Scott Norton (Scott Michael Norton)
- **Real name:** Scott Michael Norton
- **Birth date:** Jun 15, 1958
- **Source:** https://ja.wikipedia.org/wiki/スコット・ノートン
- **Numerology (LP, Exp, SU):** (8, 8, 6)
- **Astrology:** Sun in Gemini; birth time unknown (no moon/rising/houses)
- **Notes:** Full name 'Scott Michael Norton' per ja.wp; en.wp gives only 'Scott Norton', same DOB.

### 189. スコーピオ (Scorpio) (KoC2)

- **V2 suggested canon name:** Stinger Reed
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** 2 Cold Scorpio (Charles Bernard Scaggs)
- **Real name:** Charles Bernard Scaggs
- **Birth date:** Oct 25, 1965
- **Source:** https://en.wikipedia.org/wiki/2_Cold_Scorpio
- **Numerology (LP, Exp, SU):** (11, 4, 4)
- **Astrology:** Sun in Scorpio; birth time unknown (no moon/rising/houses)

### 190. スター・バイソン (Star Bison) (KoC2)

- **V2 suggested canon name:** Stampede Starr
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Stan Hansen (John Stanley Hansen)
- **Real name:** John Stanley Hansen
- **Birth date:** Aug 29, 1949
- **Source:** https://en.wikipedia.org/wiki/Stan_Hansen
- **Numerology (LP, Exp, SU):** (6, 6, 9)
- **Astrology:** Sun in Virgo; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Stan Hansen. 'II' suffix dropped for computation.

### 191. スティル・ジェイムス (Still James) (KoC2)

- **V2 suggested canon name:** Still Waters
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Steve Williams (Steven Franklin Williams)
- **Real name:** Steven Franklin Williams
- **Birth date:** May 14, 1960
- **Source:** https://en.wikipedia.org/wiki/Steve_Williams_(wrestler)
- **Numerology (LP, Exp, SU):** (8, 7, 3)
- **Astrology:** Sun in Taurus; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: 'Dr. Death' Steve Williams. Died Dec 29, 2009. DOB is May 14, 1960 (not May 15).

### 192. スティーブ・コリノ (Steve Corino) (KoC2)

- **V2 suggested canon name:** Coroner Cruz
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Steve Corino (Steven Eugene Corino)
- **Real name:** Steven Eugene Corino
- **Birth date:** May 29, 1973
- **Source:** https://en.wikipedia.org/wiki/Steve_Corino
- **Numerology (LP, Exp, SU):** (9, 9, 4)
- **Astrology:** Sun in Gemini; birth time unknown (no moon/rising/houses)

### 193. スモール・スタミナ (Small Stamina) (KoC2)

- **V2 suggested canon name:** Piston Pete
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Scott Steiner (Scott Rechsteiner)
- **Real name:** Scott Rechsteiner
- **Birth date:** Jul 29, 1962
- **Source:** https://en.wikipedia.org/wiki/Scott_Steiner
- **Numerology (LP, Exp, SU):** (9, 3, 3)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro alias 'Small Stamina' under Superstar Alex (Scott Steiner); pairs with #231 Big Stamina = Rick Steiner.

### 194. セイバー (Saber) (KoC2)

- **V2 suggested canon name:** Cutlass Vega
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Vader (Leon Allen White)
- **Real name:** Leon Allen White
- **Birth date:** May 14, 1955
- **Source:** https://en.wikipedia.org/wiki/Big_Van_Vader
- **Numerology (LP, Exp, SU):** (3, 11, 4)
- **Astrology:** Sun in Taurus; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Vader (Leon White). Died Jun 18, 2018. DOB is May 14, 1955 (not Oct 14).

### 195. タイガー服部 (Tiger Hattori) (KoC2)

- **V2 suggested canon name:** Bengal Briggs
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Tiger Hattori (Masao Hattori) — referee
- **Real name:** Masao Hattori
- **Birth date:** Jul 20, 1945
- **Source:** https://ja.wikipedia.org/wiki/タイガー服部
- **Numerology (LP, Exp, SU):** (1, 5, 6)
- **Astrology:** Sun in Cancer; birth time unknown (no moon/rising/houses)
- **Notes:** NJPW referee; real name Masao Hattori per ja.wp.

### 196. ダイナミック・キッド (Dynamic Kid) (KoC2)

- **V2 suggested canon name:** Dynamo Diaz
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Dynamite Kid (Thomas Billington)
- **Real name:** Thomas Billington
- **Birth date:** Dec 5, 1958
- **Source:** https://en.wikipedia.org/wiki/Dynamite_Kid
- **Numerology (LP, Exp, SU):** (4, 1, 4)
- **Astrology:** Sun in Sagittarius; birth time unknown (no moon/rising/houses)
- **Notes:** Parody rename of Dynamite Kid. Died Dec 5, 2018.

### 197. ダン・ダダーン (Dan Dadaan) (KoC2)

- **V2 suggested canon name:** Dada Dane
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Dan Severn (Daniel DeWayne Severn)
- **Real name:** Daniel DeWayne Severn
- **Birth date:** Jun 8, 1958
- **Source:** https://en.wikipedia.org/wiki/Dan_Severn
- **Numerology (LP, Exp, SU):** (1, 7, 9)
- **Astrology:** Sun in Gemini; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Dan Severn.

### 198. チャップス丸藤　正道１ (Chaps Marufuji 1) (KoC2)

- **V2 suggested canon name:** Buckskin Marlow
- **Status:** Version variant — same person as another entry; same birth data
- **Real source:** Naomichi Marufuji
- **Real name:** Naomichi Marufuji
- **Birth date:** Sep 26, 1979
- **Source:** https://en.wikipedia.org/wiki/Naomichi_Marufuji
- **Numerology (LP, Exp, SU):** (7, 9, 5)
- **Astrology:** Sun in Libra; birth time unknown (no moon/rising/houses)
- **Notes:** Variant of #298 (same person, 'chaps' costume version). Same birth data as #199 and #298.

### 199. チャップス丸藤　正道２ (Chaps Marufuji 2) (KoC2)

- **V2 suggested canon name:** Rawhide Marlow
- **Status:** Version variant — same person as another entry; same birth data
- **Real source:** Naomichi Marufuji
- **Real name:** Naomichi Marufuji
- **Birth date:** Sep 26, 1979
- **Source:** https://en.wikipedia.org/wiki/Naomichi_Marufuji
- **Numerology (LP, Exp, SU):** (7, 9, 5)
- **Astrology:** Sun in Libra; birth time unknown (no moon/rising/houses)
- **Notes:** Variant of #298 (same person, 'chaps' costume version 2). Same birth data as #198 and #298.

### 200. チョータ・ポポビッチ (Chota Popovich) (KoC2)

- **V2 suggested canon name:** Parish Dunn
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 201. チーター・カール (Cheetah Karl) (KoC2)

- **V2 suggested canon name:** Fleet Foster
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Peter Aerts
- **Real name:** Peter Aerts
- **Birth date:** Oct 25, 1970
- **Source:** https://en.wikipedia.org/wiki/Peter_Aerts
- **Numerology (LP, Exp, SU):** (7, 1, 7)
- **Astrology:** Sun in Scorpio; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Peter Aerts.

### 202. ツノ天山　広吉 (Tsuno Tenzan (Horned Tenzan)) (KoC2)

- **V2 suggested canon name:** Oni
- **Status:** Version variant — same person as another entry; same birth data
- **Real source:** Hiroyoshi Tenzan (Hiroyoshi Yamamoto)
- **Real name:** Hiroyoshi Yamamoto
- **Birth date:** Mar 23, 1971
- **Source:** https://en.wikipedia.org/wiki/Hiroyoshi_Tenzan
- **Numerology (LP, Exp, SU):** (8, 4, 8)
- **Astrology:** Sun in Aries; birth time unknown (no moon/rising/houses)
- **Notes:** Variant of Section 1 entry #5 (Hiroyoshi Tenzan), horned-costume version. Same birth data.

### 203. テングカイザー (Tengu Kaiser) (KoC2)

- **V2 suggested canon name:** Karasu
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Tengu Kaiser / Kamikaze (Shoichi Maruyama)
- **Real name:** Shoichi Maruyama
- **Birth date:** Nov 1, 1971
- **Source:** https://en.wikipedia.org/wiki/Kamikaze_(wrestler)
- **Numerology (LP, Exp, SU):** (3, 11, 3)
- **Astrology:** Sun in Scorpio; birth time unknown (no moon/rising/houses)
- **Notes:** Tengu Kaiser is Kamikaze's Zero-One masked identity (ja.wp redirects Tengu Kaiser to KAMIKAZE). Name-reading variant: profightdb/TV Tropes give 'Akikazu Maruyama' for the same kanji (Maruyama Shoichi/Akikazu) — 'Akikazu Maruyama' would give (3,11,2).

### 204. ディック・スレンダー (Dick Slender) (KoC2)

- **V2 suggested canon name:** Slim Rourke
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Ric Flair (Richard Morgan Fliehr)
- **Real name:** Richard Morgan Fliehr
- **Birth date:** Feb 25, 1949
- **Source:** https://en.wikipedia.org/wiki/Ric_Flair
- **Numerology (LP, Exp, SU):** (5, 7, 4)
- **Astrology:** Sun in Pisces; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Ric Flair.

### 205. ディー・ロウ・ブラウン (D'Lo Brown) (KoC2)

- **V2 suggested canon name:** Low Rider
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** D'Lo Brown (Accie Julius Connor)
- **Real name:** Accie Julius Connor
- **Birth date:** Oct 22, 1973
- **Source:** https://en.wikipedia.org/wiki/D%27Lo_Brown
- **Numerology (LP, Exp, SU):** (7, 3, 6)
- **Astrology:** Sun in Libra; birth time unknown (no moon/rising/houses)
- **Notes:** DOB is Oct 22, 1973 per Wikipedia (not 1970).

### 206. デルタ (Delta) (KoC2)

- **V2 suggested canon name:** Triton
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Gamma (Yoshihito Sugamoto)
- **Real name:** Yoshihito Sugamoto
- **Birth date:** May 16, 1973
- **Source:** https://en.wikipedia.org/wiki/Gamma_(wrestler)
- **Numerology (LP, Exp, SU):** (5, 5, 1)
- **Astrology:** Sun in Taurus; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Gamma (Dragon Gate). Not the CMLL luchador Delta.

### 207. トミー・ボンバー (Tommy Bomber) (KoC2)

- **V2 suggested canon name:** Fuse Fallon
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Jumbo Tsuruta (Tomomi Tsuruta)
- **Real name:** Tomomi Tsuruta
- **Birth date:** Mar 25, 1951
- **Source:** https://en.wikipedia.org/wiki/Jumbo_Tsuruta
- **Numerology (LP, Exp, SU):** (8, 7, 1)
- **Astrology:** Sun in Aries; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Jumbo Tsuruta. Died May 12, 2000.

### 208. トム・ハワード (Tom Howard) (KoC2)

- **V2 suggested canon name:** Howitzer Hale
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Tom Howard (Thomas Merrett Howard)
- **Real name:** Thomas Merrett Howard
- **Birth date:** Dec 26, 1969
- **Source:** https://en.wikipedia.org/wiki/Tom_Howard_(wrestler)
- **Numerology (LP, Exp, SU):** (9, 1, 6)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)

### 209. ドン・アンダーソン (Don Anderson) (KoC2)

- **V2 suggested canon name:** Capo Marchetti
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 210. ドン・ローガン (Don Logan) (KoC2)

- **V2 suggested canon name:** Lumber Jack
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 211. ナイト・ブラスター (Night Blaster) (KoC2)

- **V2 suggested canon name:** Nate Cannon
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Road Warrior Hawk (Michael James Hegstrand)
- **Real name:** Michael James Hegstrand
- **Birth date:** Jan 26, 1957
- **Source:** https://en.wikipedia.org/wiki/Road_Warrior_Hawk
- **Numerology (LP, Exp, SU):** (4, 6, 9)
- **Astrology:** Sun in Aquarius; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Road Warrior Hawk; pairs with #140 Iron Blaster = Animal. Died Oct 19, 2003. DOB is Jan 26, 1957 (not Sep 12).

### 212. ニクソン・ステイシー (Nixon Stacy) (KoC2)

- **V2 suggested canon name:** Nix Stacy
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Rickson Gracie
- **Real name:** Rickson Gracie
- **Birth date:** Nov 21, 1959
- **Source:** https://en.wikipedia.org/wiki/Rickson_Gracie
- **Numerology (LP, Exp, SU):** (11, 6, 3)
- **Astrology:** Sun in Scorpio; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Rickson Gracie (Stacy family = Gracie family). DOB is Nov 21, 1959 (not Nov 20, 1958).

### 213. ネイマン・ショーンズ (Neiman Showns) (KoC2)

- **V2 suggested canon name:** Shine Bright
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 214. ネモ (Nemo) (KoC2)

- **V2 suggested canon name:** Nobody "The Man From Nowhere"
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: fictional character (Latin 'nemo' = nobody); no real person.

### 215. ハイチ (Haiti) (KoC2)

- **V2 suggested canon name:** Creole Storm
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Hayabusa (Eiji Ezaki)
- **Real name:** Eiji Ezaki
- **Birth date:** Nov 29, 1968
- **Source:** https://en.wikipedia.org/wiki/Hayabusa_(wrestler)
- **Numerology (LP, Exp, SU):** (1, 4, 2)
- **Astrology:** Sun in Sagittarius; birth time unknown (no moon/rising/houses)
- **Notes:** Listed as a Ranmaru-family alias ('Haiti (H)') under Hayabusa in the Fire Pro roster — alias-level link, same data as #278. Died Mar 3, 2016.

### 216. ハシフ・カーン (Hashif Khan) (KoC2)

- **V2 suggested canon name:** Steppe Khan
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Hashif Khan / Shinya Hashimoto
- **Real name:** Shinya Hashimoto
- **Birth date:** Jul 3, 1965
- **Source:** https://en.wikipedia.org/wiki/Shinya_Hashimoto
- **Numerology (LP, Exp, SU):** (4, 4, 5)
- **Astrology:** Sun in Cancer; birth time unknown (no moon/rising/houses)
- **Notes:** Hashif Khan was Hashimoto's Zero-One/Stampede alter ego. Died Jul 11, 2005. Same birth data as #217.

### 217. ハシフ・カーン帽子 (Hashif Khan (hat)) (KoC2)

- **V2 suggested canon name:** Topper Khan
- **Status:** Version variant — same person as another entry; same birth data
- **Real source:** Hashif Khan / Shinya Hashimoto
- **Real name:** Shinya Hashimoto
- **Birth date:** Jul 3, 1965
- **Source:** https://en.wikipedia.org/wiki/Shinya_Hashimoto
- **Numerology (LP, Exp, SU):** (4, 4, 5)
- **Astrology:** Sun in Cancer; birth time unknown (no moon/rising/houses)
- **Notes:** Variant of #216 (same person, hat version).

### 218. ハリー・テキサンＪｒ． (Harry Texan Jr.) (KoC2)

- **V2 suggested canon name:** Lil Tex Callahan
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Dory Funk Jr. (Dorrance Earnest Funk)
- **Real name:** Dorrance Earnest Funk
- **Birth date:** Feb 3, 1941
- **Source:** https://en.wikipedia.org/wiki/Dory_Funk_Jr.
- **Numerology (LP, Exp, SU):** (11, 5, 8)
- **Astrology:** Sun in Aquarius; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Dory Funk Jr.

### 219. ハンク・フォレスト (Hank Forrest) (KoC2)

- **V2 suggested canon name:** Timber Wolfe
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Michael Modest (Michael K. Cariglio)
- **Real name:** Michael K Cariglio
- **Birth date:** Jul 19, 1971
- **Source:** https://en.wikipedia.org/wiki/Michael_Modest
- **Numerology (LP, Exp, SU):** (8, 1, 4)
- **Astrology:** Sun in Cancer; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Michael Modest. Middle initial 'K.' has no expansion in sources — computed on 'Michael K Cariglio' (K=2 as its own part). DOB is Jul 19, 1971 (not Jul 26).

### 220. ハンター五条 (Hunter Gojo) (KoC2)

- **V2 suggested canon name:** Tracker Vance
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Tarzan Goto (Seiji Goto)
- **Real name:** Seiji Goto
- **Birth date:** Aug 16, 1963
- **Source:** https://en.wikipedia.org/wiki/Tarzan_Goto
- **Numerology (LP, Exp, SU):** (7, 1, 8)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Tarzan Goto. Died May 29, 2022. DOB is Aug 16, 1963 (not 1956).

### 221. バット・サファリ (Bat Safari) (KoC2)

- **V2 suggested canon name:** Echo Vane
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Matt Ghaffari (Siamak Ghaffari)
- **Real name:** Siamak Ghaffari
- **Birth date:** Nov 11, 1961
- **Source:** https://en.wikipedia.org/wiki/Matt_Ghaffari
- **Numerology (LP, Exp, SU):** (3, 11, 4)
- **Astrology:** Sun in Scorpio; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Matt Ghaffari. 'Bat' is a misreading of 'Bad' in the katakana (バット).

### 222. バッファロー・ルイス (Buffalo Lewis) (KoC2)

- **V2 suggested canon name:** Biff Holloway
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model. (The Fire Pro 'Buffalo Amamoto' maps to Tenzan — a different character.)

### 223. バンダナ佐々木　健介 (Bandana Sasaki Kensuke) (KoC2)

- **V2 suggested canon name:** Bandit Bamboo
- **Status:** Version variant — same person as another entry; same birth data
- **Real source:** Kensuke Sasaki
- **Real name:** Kensuke Sasaki
- **Birth date:** Aug 4, 1966
- **Source:** https://en.wikipedia.org/wiki/Kensuke_Sasaki
- **Numerology (LP, Exp, SU):** (7, 11, 6)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Variant of #305 (same person, bandana version). Same birth data as #225 and #305.

### 224. バードマスク (Bird Mask) (KoC2)

- **V2 suggested canon name:** Kestrel
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: generic masked-animal mascot — no real person.

### 225. パワー・ウォリアー (Power Warrior) (KoC2)

- **V2 suggested canon name:** Brute Force
- **Status:** Version variant — same person as another entry; same birth data
- **Real source:** Kensuke Sasaki
- **Real name:** Kensuke Sasaki
- **Birth date:** Aug 4, 1966
- **Source:** https://en.wikipedia.org/wiki/Kensuke_Sasaki
- **Numerology (LP, Exp, SU):** (7, 11, 6)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Power Warrior is Sasaki's alter ego. Same birth data as #223 and #305.

### 226. ヒロ斎藤 (Hiro Saito) (KoC2)

- **V2 suggested canon name:** Hero Tanaka
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Hiro Saito (Hiroyuki Saito)
- **Real name:** Hiroyuki Saito
- **Birth date:** May 25, 1961
- **Source:** https://en.wikipedia.org/wiki/Hiro_Saito
- **Numerology (LP, Exp, SU):** (2, 9, 7)
- **Astrology:** Sun in Gemini; birth time unknown (no moon/rising/houses)

### 227. ビクトリー武蔵 (Victory Musashi) (KoC2)

- **V2 suggested canon name:** Victor Daisho
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Antonio Inoki (Kanji Inoki)
- **Real name:** Kanji Inoki
- **Birth date:** Feb 20, 1943
- **Source:** https://en.wikipedia.org/wiki/Antonio_Inoki
- **Numerology (LP, Exp, SU):** (3, 4, 7)
- **Astrology:** Sun in Pisces; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Antonio Inoki (founder-figure of the NJPW-analogue stable). Birth name Kanji Inoki used per the Numbered method. Died Oct 1, 2022.

### 228. ビッグベア・ワイリー (Big Bear Wiley) (KoC2)

- **V2 suggested canon name:** Grizzly Paw
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Willie Williams
- **Real name:** Willie Williams
- **Birth date:** Apr 14, 1951
- **Source:** https://en.wikipedia.org/wiki/Willie_Williams_(karateka)
- **Numerology (LP, Exp, SU):** (7, 6, 6)
- **Astrology:** Sun in Aries; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro alias 'Big Bear Wiley' under Bear Murderwill (Willie Williams). Died Jun 8, 2019. Discrepancy: older sources give Jul 14, 1951 (LP 1); current Wikipedia + hometown paper give Apr 14, 1951 — used as primary.

### 229. ビッグ・ザ・グレート・ブル (Big the Great Bull) (KoC2)

- **V2 suggested canon name:** Longhorn Luke
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Bruiser Brody (Frank Donald Goodish)
- **Real name:** Frank Donald Goodish
- **Birth date:** Jun 18, 1946
- **Source:** https://en.wikipedia.org/wiki/Bruiser_Brody
- **Numerology (LP, Exp, SU):** (8, 6, 2)
- **Astrology:** Sun in Gemini; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Bruiser Brody. Died Jul 17, 1988.

### 230. ビッグ・ジョン・テンタ (Big John Tenta) (KoC2)

- **V2 suggested canon name:** Big Top Tanner
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** John Tenta (John Anthony Tenta)
- **Real name:** John Anthony Tenta
- **Birth date:** Jun 22, 1963
- **Source:** https://en.wikipedia.org/wiki/John_Tenta
- **Numerology (LP, Exp, SU):** (11, 6, 1)
- **Astrology:** Sun in Cancer; birth time unknown (no moon/rising/houses)
- **Notes:** 'Jr.' suffix dropped for computation. Died Jun 7, 2006.

### 231. ビッグ・スタミナ (Big Stamina) (KoC2)

- **V2 suggested canon name:** Marathon Mack
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Rick Steiner (Robert Rechsteiner)
- **Real name:** Robert Rechsteiner
- **Birth date:** Mar 9, 1961
- **Source:** https://en.wikipedia.org/wiki/Rick_Steiner
- **Numerology (LP, Exp, SU):** (2, 4, 8)
- **Astrology:** Sun in Pisces; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro alias 'Big Stamina' under Sergeant Smith (Rick Steiner); pairs with #193 Small Stamina = Scott Steiner.

### 232. ブキャナン (Buchanan) (KoC2)

- **V2 suggested canon name:** Buckshot Baker
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Bull Buchanan (Barry Buchanan)
- **Real name:** Barry Buchanan
- **Birth date:** Jan 15, 1968
- **Source:** https://en.wikipedia.org/wiki/Bull_Buchanan
- **Numerology (LP, Exp, SU):** (4, 2, 6)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)

### 233. ブラック・キャット (Black Cat) (KoC2)

- **V2 suggested canon name:** Hex Jinx
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Black Cat (Victor Mar Manuel)
- **Real name:** Victor Mar Manuel
- **Birth date:** Oct 17, 1954
- **Source:** https://en.wikipedia.org/wiki/Black_Cat_(wrestler)
- **Numerology (LP, Exp, SU):** (1, 5, 7)
- **Astrology:** Sun in Libra; birth time unknown (no moon/rising/houses)
- **Notes:** Died Jan 28, 2006. Name-order variant: the Wikipedia infobox gives 'Victor Manuel Mar' — same letters, same triple.

### 234. ブラック・タイガー (Black Tiger) (KoC2)

- **V2 suggested canon name:** Onyx Stripe
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Black Tiger III / Silver King (Cesar Cuauhtemoc Gonzalez Barron)
- **Real name:** Cesar Cuauhtemoc Gonzalez Barron
- **Birth date:** Jan 9, 1968
- **Source:** https://en.wikipedia.org/wiki/Silver_King_(wrestler)
- **Numerology (LP, Exp, SU):** (7, 6, 7)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)
- **Notes:** SDH roster identifies KoC2's Black Tiger as Black Tiger III = Silver King. Died May 11, 2019.

### 235. ブランチ・ノルディック (Branch Nordic) (KoC2)

- **V2 suggested canon name:** Birch Larsen
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 236. ブリッツ・フォン・エルリック (Blitz von Ehrlich) (KoC2)

- **V2 suggested canon name:** Donner Blitz
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Fritz Von Erich (Jack Barton Adkisson)
- **Real name:** Jack Barton Adkisson
- **Birth date:** Aug 16, 1929
- **Source:** https://en.wikipedia.org/wiki/Fritz_Von_Erich
- **Numerology (LP, Exp, SU):** (9, 7, 6)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Fritz Von Erich. 'Sr.' suffix dropped for computation. Died Sep 10, 1997.

### 237. ブルー・ウルフ (Blue Wolf) (KoC2)

- **V2 suggested canon name:** Cobalt Frost
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Blue Wolf (Dolgorsurengiin Serjbudee)
- **Real name:** Dolgorsurengiin Serjbudee
- **Birth date:** Dec 1, 1976
- **Source:** https://ja.wikipedia.org/wiki/ブルー・ウルフ
- **Numerology (LP, Exp, SU):** (9, 6, 2)
- **Astrology:** Sun in Sagittarius; birth time unknown (no moon/rising/houses)
- **Notes:** Mongolian name: Dolgorsurengiin Serjbudee (ü normalized to u). DOB per ja.wp (en.wp lead omits it).

### 238. ブレンダン・クランク (Brendan Crank) (KoC2)

- **V2 suggested canon name:** Crank Casey
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model. (The Fire Pro 'Brendan Jackson' maps to Brian Johnston — a different character.)

### 239. ブレンダン・ダイモス (Brendan Daimos) (KoC2)

- **V2 suggested canon name:** Dread Moon
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 240. ブレード・ハヤテ (Blade Hayate) (KoC2)

- **V2 suggested canon name:** Gale Kaze
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** The Great Sasuke (Masanori Murakawa)
- **Real name:** Masanori Murakawa
- **Birth date:** Jul 18, 1969
- **Source:** https://en.wikipedia.org/wiki/The_Great_Sasuke
- **Numerology (LP, Exp, SU):** (5, 8, 5)
- **Astrology:** Sun in Cancer; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: The Great Sasuke. Real name is Masanori Murakawa (not Masaaki Eto).

### 241. ヘッド・ステイシー (Head Stacy) (KoC2)

- **V2 suggested canon name:** Chief Stacy
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Renzo Gracie
- **Real name:** Renzo Gracie
- **Birth date:** Mar 11, 1967
- **Source:** https://en.wikipedia.org/wiki/Renzo_Gracie
- **Numerology (LP, Exp, SU):** (1, 4, 8)
- **Astrology:** Sun in Pisces; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Renzo Gracie (Stacy family = Gracie family).

### 242. ヘラクレス・アレビン (Hercules Arebin) (KoC2)

- **V2 suggested canon name:** Herc Labors
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Aleksandr Karelin (Aleksandr Aleksandrovich Karelin)
- **Real name:** Aleksandr Aleksandrovich Karelin
- **Birth date:** Sep 19, 1967
- **Source:** https://en.wikipedia.org/wiki/Aleksandr_Karelin
- **Numerology (LP, Exp, SU):** (6, 9, 8)
- **Astrology:** Sun in Virgo; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Aleksandr Karelin. Full Russian name incl. patronymic used.

### 243. ヘラクレス大月 (Hercules Otsuki) (KoC2)

- **V2 suggested canon name:** Atlas Skye
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Alexander Otsuka (Takashi Otsuka)
- **Real name:** Takashi Otsuka
- **Birth date:** Jul 17, 1971
- **Source:** https://en.wikipedia.org/wiki/Alexander_Otsuka
- **Numerology (LP, Exp, SU):** (6, 3, 3)
- **Astrology:** Sun in Cancer; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Alexander Otsuka. Real name is Takashi Otsuka.

### 244. ベイク・ゲルハルト (Bake Gerhardt) (KoC2)

- **V2 suggested canon name:** Oven Mitt
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Mike Bernardo (Michael Shawn Bernardo)
- **Real name:** Michael Shawn Bernardo
- **Birth date:** Jul 28, 1969
- **Source:** https://en.wikipedia.org/wiki/Mike_Bernardo
- **Numerology (LP, Exp, SU):** (6, 4, 1)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Mike Bernardo. Died Feb 14, 2012.

### 245. ベイビー・バッドエッジ (Baby Bad Edge) (KoC2)

- **V2 suggested canon name:** Rascal Riot
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Gary Goodridge
- **Real name:** Gary Goodridge
- **Birth date:** Jan 17, 1966
- **Source:** https://en.wikipedia.org/wiki/Gary_Goodridge
- **Numerology (LP, Exp, SU):** (4, 9, 9)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro 'B.B. Bad Edge' (B.B. = Baby Bad) maps to Gary Goodridge.

### 246. ベーム・シュトゥルム (Beam Sturm) (KoC2)

- **V2 suggested canon name:** Tempest Bauer
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Semmy Schilt (Sem Schilt)
- **Real name:** Sem Schilt
- **Birth date:** Oct 27, 1973
- **Source:** https://en.wikipedia.org/wiki/Semmy_Schilt
- **Numerology (LP, Exp, SU):** (3, 9, 5)
- **Astrology:** Sun in Scorpio; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Semmy Schilt (full name Sem Schilt).

### 247. ホーネット・ゴースト (Hornet Ghost) (KoC2)

- **V2 suggested canon name:** Vic Hornet
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Ernesto Hoost (Ernesto Frits Hoost)
- **Real name:** Ernesto Frits Hoost
- **Birth date:** Jul 11, 1965
- **Source:** https://en.wikipedia.org/wiki/Ernesto_Hoost
- **Numerology (LP, Exp, SU):** (3, 2, 1)
- **Astrology:** Sun in Cancer; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Ernesto Hoost.

### 248. ボス・ドッケン (Boss Dokken) (KoC2)

- **V2 suggested canon name:** Boss Dock
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Bas Rutten (Sebastiaan Rutten)
- **Real name:** Sebastiaan Rutten
- **Birth date:** Feb 24, 1965
- **Source:** https://en.wikipedia.org/wiki/Bas_Rutten
- **Numerology (LP, Exp, SU):** (11, 9, 7)
- **Astrology:** Sun in Pisces; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Bas Rutten.

### 249. ボーン・クライ (Bone Cry) (KoC2)

- **V2 suggested canon name:** Rattle Bones
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Don Frye (Donald Frye)
- **Real name:** Donald Frye
- **Birth date:** Nov 23, 1965
- **Source:** https://en.wikipedia.org/wiki/Don_Frye
- **Numerology (LP, Exp, SU):** (1, 5, 3)
- **Astrology:** Sun in Sagittarius; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Don Frye.

### 250. ポール・サバンナ (Paul Savannah) (KoC2)

- **V2 suggested canon name:** Pampas King
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Jerome Le Banner (Jerome Philippe Le Banner)
- **Real name:** Jerome Philippe Le Banner
- **Birth date:** Dec 26, 1972
- **Source:** https://en.wikipedia.org/wiki/Jérôme_Le_Banner
- **Numerology (LP, Exp, SU):** (3, 3, 5)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Jerome Le Banner. 'Le' counted as a name part.

### 251. マイク・アント (Mike Anto) (KoC2)

- **V2 suggested canon name:** Mighty Mite
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2 original character; no documented real-life model.

### 252. マイク・オールマン (Mike Allman) (KoC2)

- **V2 suggested canon name:** Johnny Alltrades
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2 original character; no documented real-life model.

### 253. マイク・ベアー (Mike Bear) (KoC2)

- **V2 suggested canon name:** Ursus Cave
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Mark Kerr
- **Real name:** Mark Kerr
- **Birth date:** Dec 21, 1968
- **Source:** https://en.wikipedia.org/wiki/Mark_Kerr_(fighter)
- **Numerology (LP, Exp, SU):** (3, 5, 6)
- **Astrology:** Sun in Sagittarius; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Mark Kerr.

### 254. マイティ井上 (Mighty Inoue) (KoC2)

- **V2 suggested canon name:** Milo Wellspring
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Mighty Inoue (Sueo Inoue)
- **Real name:** Sueo Inoue
- **Birth date:** Apr 12, 1949
- **Source:** https://en.wikipedia.org/wiki/Mighty_Inoue
- **Numerology (LP, Exp, SU):** (3, 7, 1)
- **Astrology:** Sun in Aries; birth time unknown (no moon/rising/houses)
- **Notes:** Died Nov 27, 2024.

### 255. マサ・サイトー (Masa Saito) (KoC2)

- **V2 suggested canon name:** Righteous Yamada
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Masa Saito (Masanori Saito)
- **Real name:** Masanori Saito
- **Birth date:** Aug 7, 1942
- **Source:** https://en.wikipedia.org/wiki/Masa_Saito
- **Numerology (LP, Exp, SU):** (22, 1, 6)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Died Jul 14, 2018.

### 256. マスカラ・イーグル (Mascara Eagle) (KoC2)

- **V2 suggested canon name:** Talon Eagle
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Dos Caras (Jose Luis Rodriguez Arellano)
- **Real name:** Jose Luis Rodriguez Arellano
- **Birth date:** Feb 21, 1951
- **Source:** https://en.wikipedia.org/wiki/Dos_Caras
- **Numerology (LP, Exp, SU):** (3, 5, 5)
- **Astrology:** Sun in Pisces; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Dos Caras. DOB is Feb 21, 1951 (not Jul 21).

### 257. マスカラ・イーグルＪｒ． (Mascara Eagle Jr.) (KoC2)

- **V2 suggested canon name:** Fletch Eagle
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Dos Caras Jr. / Alberto Del Rio (Jose Alberto Rodriguez Chucuan)
- **Real name:** Jose Alberto Rodriguez Chucuan
- **Birth date:** May 25, 1977
- **Source:** https://en.wikipedia.org/wiki/Alberto_Del_Rio
- **Numerology (LP, Exp, SU):** (9, 1, 8)
- **Astrology:** Sun in Gemini; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Dos Caras Jr. (Alberto Del Rio).

### 258. マスカラ・コンドル (Mascara Condor) (KoC2)

- **V2 suggested canon name:** Andean Condor
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Mil Mascaras (Aaron Rodriguez Arellano)
- **Real name:** Aaron Rodriguez Arellano
- **Birth date:** Jul 15, 1942
- **Source:** https://en.wikipedia.org/wiki/Mil_Máscaras
- **Numerology (LP, Exp, SU):** (2, 7, 8)
- **Astrology:** Sun in Cancer; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Mil Mascaras.

### 259. マスク・ド・パンサー (Mask de Panther) (KoC2)

- **V2 suggested canon name:** Obsidian Pard
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** 1st Tiger Mask (Satoru Sayama)
- **Real name:** Satoru Sayama
- **Birth date:** Nov 27, 1957
- **Source:** https://en.wikipedia.org/wiki/Satoru_Sayama
- **Numerology (LP, Exp, SU):** (6, 1, 4)
- **Astrology:** Sun in Sagittarius; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: the original Tiger Mask (Satoru Sayama). Cf. #133/#134 (V/W have no real counterpart).

### 260. マスター・トーゴー (Master Togo) (KoC2)

- **V2 suggested canon name:** Sensei
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Mister Pogo (Tetsuo Sekigawa)
- **Real name:** Tetsuo Sekigawa
- **Birth date:** Feb 5, 1951
- **Source:** https://en.wikipedia.org/wiki/Mr._Pogo
- **Numerology (LP, Exp, SU):** (5, 5, 3)
- **Astrology:** Sun in Aquarius; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Mister Pogo — NOT Dick Togo (the name is a play on 'Mister Pogo'). Died Jun 23, 2017.

### 261. マッスル・モンスター (Muscle Monster) (KoC2)

- **V2 suggested canon name:** Bulk Brawn
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model. (The Fire Pro 'Strong Monster' maps to Brock Lesnar — a different character.)

### 262. マッド・タイガー (Mad Tiger) (KoC2)

- **V2 suggested canon name:** Rabid Fang
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Tiger Jeet Singh (Jagjeet Singh Hans)
- **Real name:** Jagjeet Singh Hans
- **Birth date:** Apr 3, 1944
- **Source:** https://en.wikipedia.org/wiki/Tiger_Jeet_Singh
- **Numerology (LP, Exp, SU):** (7, 4, 3)
- **Astrology:** Sun in Aries; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Tiger Jeet Singh.

### 263. ミクロ・プロポリス (Micro Propolis) (KoC2)

- **V2 suggested canon name:** Drone Hive
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Mirko Cro Cop (Mirko Filipovic)
- **Real name:** Mirko Filipovic
- **Birth date:** Sep 10, 1974
- **Source:** https://en.wikipedia.org/wiki/Mirko_Cro_Cop
- **Numerology (LP, Exp, SU):** (4, 5, 3)
- **Astrology:** Sun in Virgo; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro alias 'Micro Propolis' under Cyborg Propolis (Mirko Cro Cop).

### 264. ミスターフェイク (Mister Fake) (KoC2)

- **V2 suggested canon name:** Faux Pas
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: fictional character (an impostor gimmick); no real person.

### 265. ミステリーマン (Mystery Man) (KoC2)

- **V2 suggested canon name:** Enigma
- **Status:** PARTIAL — person identified, but name or birth date incomplete
- **Real source:** The Monsterman (Everett Eddy)
- **Real name:** Everett Eddy
- **Birth date:** (exact DOB unknown — b. 1946 or 1947)
- **Source:** http://karate-in-english-lewis-wallace.blogspot.com/2009/07/everett-monster-man-eddy.html
- **Numerology (LP, Exp, SU):** Exp 7, SU 2 only (partial — see note)
- **Astrology:** — (no birth date)
- **Notes:** PARTIAL: Fire Pro model is the Monsterman (Everett Eddy), but no exact birth date is public — only 'born 1946 or 1947'. Exp/SU computed from the name; LP + sun sign pending a birth date.

### 266. ムタグレーズキン (Muta Glaze Hood) (KoC2)

- **V2 suggested canon name:** Ash Hood
- **Status:** Version variant — same person as another entry; same birth data
- **Real source:** Keiji Muto (Great Muta hood variant)
- **Real name:** Keiji Muto
- **Birth date:** Dec 23, 1962
- **Source:** https://en.wikipedia.org/wiki/Keiji_Muto
- **Numerology (LP, Exp, SU):** (8, 5, 5)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)
- **Notes:** Variant of #164 (Great Muta costume/hood version). Same birth data as #164, #267–270.

### 267. ムタスパイダーズキン (Muta Spider Hood) (KoC2)

- **V2 suggested canon name:** Weaver Hood
- **Status:** Version variant — same person as another entry; same birth data
- **Real source:** Keiji Muto (Great Muta hood variant)
- **Real name:** Keiji Muto
- **Birth date:** Dec 23, 1962
- **Source:** https://en.wikipedia.org/wiki/Keiji_Muto
- **Numerology (LP, Exp, SU):** (8, 5, 5)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)
- **Notes:** Variant of #164 (Great Muta costume/hood version).

### 268. ムタズキン (Muta Hood) (KoC2)

- **V2 suggested canon name:** Rook Hood
- **Status:** Version variant — same person as another entry; same birth data
- **Real source:** Keiji Muto (Great Muta hood variant)
- **Real name:** Keiji Muto
- **Birth date:** Dec 23, 1962
- **Source:** https://en.wikipedia.org/wiki/Keiji_Muto
- **Numerology (LP, Exp, SU):** (8, 5, 5)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)
- **Notes:** Variant of #164 (Great Muta costume/hood version).

### 269. ムタドクロズキン (Muta Skull Hood) (KoC2)

- **V2 suggested canon name:** Calavera Hood
- **Status:** Version variant — same person as another entry; same birth data
- **Real source:** Keiji Muto (Great Muta hood variant)
- **Real name:** Keiji Muto
- **Birth date:** Dec 23, 1962
- **Source:** https://en.wikipedia.org/wiki/Keiji_Muto
- **Numerology (LP, Exp, SU):** (8, 5, 5)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)
- **Notes:** Variant of #164 (Great Muta costume/hood version).

### 270. ムタメカズキン (Muta Mecha Hood) (KoC2)

- **V2 suggested canon name:** Chrome Hood
- **Status:** Version variant — same person as another entry; same birth data
- **Real source:** Keiji Muto (Great Muta hood variant)
- **Real name:** Keiji Muto
- **Birth date:** Dec 23, 1962
- **Source:** https://en.wikipedia.org/wiki/Keiji_Muto
- **Numerology (LP, Exp, SU):** (8, 5, 5)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)
- **Notes:** Variant of #164 (Great Muta costume/hood version).

### 271. ムハンマド・ダリ (Muhammad Dari) (KoC2)

- **V2 suggested canon name:** Crescent Moon
- **Status:** INFERRED — identity inferred from a documented pattern, NOT directly documented
- **Real source:** Muhammad Ali (Cassius Marcellus Clay) — INFERRED
- **Real name:** Cassius Marcellus Clay
- **Birth date:** Jan 17, 1942
- **Source:** https://en.wikipedia.org/wiki/Muhammad_Ali
- **Numerology (LP, Exp, SU):** (7, 11, 5)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)
- **Notes:** INFERRED, not directly documented: no real 'Muhammad Dari' exists; SDH lists Muhammad Ali as a KoC2 edit exclusive, and the one-kana alteration (Ali→Dari) matches the game's parody-rename pattern (cf. #143, #196, #154). Birth name Cassius Marcellus Clay used per the Numbered method ('Jr.' dropped). Died Jun 3, 2016. If Mars rejects the link, flip to NO-SOURCE.

### 272. モハメド・ヨネ (Mohammed Yone) (KoC2)

- **V2 suggested canon name:** Golden Grain
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Mohammed Yone (Satoshi Yoneyama)
- **Real name:** Satoshi Yoneyama
- **Birth date:** Feb 23, 1976
- **Source:** http://www.profightdb.com/wrestlers/mohammed-yone-2997.html
- **Numerology (LP, Exp, SU):** (3, 1, 2)
- **Astrology:** Sun in Pisces; birth time unknown (no moon/rising/houses)
- **Notes:** DOB per profightdb (consistent across its pages); Wikipedia lists no birth date for Yone — single-source date.

### 273. ライアン・ステイシー (Ryan Stacy) (KoC2)

- **V2 suggested canon name:** Rye Stacy
- **Status:** INFERRED — identity inferred from a documented pattern, NOT directly documented
- **Real source:** Ryan Gracie — INFERRED
- **Real name:** Ryan Gracie
- **Birth date:** Aug 13, 1974
- **Source:** https://en.wikipedia.org/wiki/Ryan_Gracie
- **Numerology (LP, Exp, SU):** (6, 11, 7)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** INFERRED from the documented Stacy=Gracie pattern: the other three Stacys are documented as Rickson (#212), Renzo (#241) and Royce (#293); Ryan Gracie is the matching fourth Gracie. Not directly listed in the Fire Pro roster. Died Dec 15, 2007. If Mars rejects the link, flip to NO-SOURCE.

### 274. ライオン (Lion) (KoC2)

- **V2 suggested canon name:** Leo Roark
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: generic animal mascot (lion) — no real person.

### 275. ライダーマスク (Rider Mask) (KoC2)

- **V2 suggested canon name:** Saddle Tramp
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: generic masked mascot — no real person.

### 276. ラッシャー木村 (Rusher Kimura) (KoC2)

- **V2 suggested canon name:** Surge Tide
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Rusher Kimura (Masao Kimura)
- **Real name:** Masao Kimura
- **Birth date:** Jun 30, 1941
- **Source:** https://en.wikipedia.org/wiki/Rusher_Kimura
- **Numerology (LP, Exp, SU):** (6, 5, 3)
- **Astrology:** Sun in Cancer; birth time unknown (no moon/rising/houses)
- **Notes:** Died May 24, 2010.

### 277. ランドル・ロビィコフ (Landel Robikov) (KoC2)

- **V2 suggested canon name:** Ruble Kostov
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Andrei Kopylov
- **Real name:** Andrei Kopylov
- **Birth date:** Jul 16, 1965
- **Source:** https://en.wikipedia.org/wiki/Andrei_Kopylov
- **Numerology (LP, Exp, SU):** (8, 5, 9)
- **Astrology:** Sun in Cancer; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro alias 'Landel Robikov' under Landel Robyukov (Andrei Kopylov).

### 278. ランマル (Ranmaru) (KoC2)

- **V2 suggested canon name:** Squire Ran
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Hayabusa (Eiji Ezaki)
- **Real name:** Eiji Ezaki
- **Birth date:** Nov 29, 1968
- **Source:** https://en.wikipedia.org/wiki/Hayabusa_(wrestler)
- **Numerology (LP, Exp, SU):** (1, 4, 2)
- **Astrology:** Sun in Sagittarius; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Hayabusa. Died Mar 3, 2016. Same birth data as #215 (Haiti).

### 279. リカルド・マローナ (Ricardo Marona) (KoC2)

- **V2 suggested canon name:** Maroon Bello
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 280. リチャード・スリンガー (Richard Slinger) (KoC2)

- **V2 suggested canon name:** Sixgun Smith
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Richard Slinger (Richard Aslinger)
- **Real name:** Richard Aslinger
- **Birth date:** Sep 16, 1971
- **Source:** https://en.wikipedia.org/wiki/Richard_Slinger
- **Numerology (LP, Exp, SU):** (7, 11, 7)
- **Astrology:** Sun in Virgo; birth time unknown (no moon/rising/houses)
- **Notes:** Real name is Richard Aslinger; DOB Sep 16, 1971.

### 281. リック　西城 (Rick Nishijo) (KoC2)

- **V2 suggested canon name:** West Castle
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Dick Togo (Shigeki Sato)
- **Real name:** Shigeki Sato
- **Birth date:** Aug 17, 1969
- **Source:** https://en.wikipedia.org/wiki/Dick_Togo
- **Numerology (LP, Exp, SU):** (5, 6, 3)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Dick Togo. (Not to be confused with #260 Master Togo = Mister Pogo.)

### 282. ルガール・ロブハンキン (Rugall Robhankin) (KoC2)

- **V2 suggested canon name:** Regal Robb
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Igor Vovchanchyn (Igor Yaroslavovych Vovchanchyn)
- **Real name:** Igor Yaroslavovych Vovchanchyn
- **Birth date:** Aug 6, 1973
- **Source:** https://en.wikipedia.org/wiki/Igor_Vovchanchyn
- **Numerology (LP, Exp, SU):** (7, 1, 9)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Link via the distinctive shared surname: Fire Pro's 'Sergei Robhankin' maps to Vovchanchyn, and Robhankin appears nowhere else. First name differs (Rugall vs Sergei) — flagged; if Mars rejects it, flip to NO-SOURCE.

### 283. レオモンド・スパイキー (Leomond Spiky) (KoC2)

- **V2 suggested canon name:** Thorn Mane
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 284. レッドシューズ海野 (Red Shoes Unno) (KoC2)

- **V2 suggested canon name:** Ruby Shoes
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Red Shoes Unno (Hiroyuki Unno) — referee
- **Real name:** Hiroyuki Unno
- **Birth date:** Feb 16, 1967
- **Source:** https://ja.wikipedia.org/wiki/レッドシューズ海野
- **Numerology (LP, Exp, SU):** (5, 9, 9)
- **Astrology:** Sun in Aquarius; birth time unknown (no moon/rising/houses)
- **Notes:** NJPW referee; real name Hiroyuki Unno per ja.wp.

### 285. レッドデビル・パスカ (Red Devil Pasca) (KoC2)

- **V2 suggested canon name:** Vermilion Imp
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 286. レビン・ガッシュ (Levin Gash) (KoC2)

- **V2 suggested canon name:** Bolt Cutter
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Kevin Nash (Kevin Scott Nash)
- **Real name:** Kevin Scott Nash
- **Birth date:** Jul 9, 1959
- **Source:** https://en.wikipedia.org/wiki/Kevin_Nash
- **Numerology (LP, Exp, SU):** (22, 9, 3)
- **Astrology:** Sun in Cancer; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Kevin Nash.

### 287. ロシアンエンペラー・ピョートル (Russian Emperor Pyotr) (KoC2)

- **V2 suggested canon name:** Tsar Scepter
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model. (The Fire Pro 'Russian Blizzard Warhol' maps to Fedor — a different character.)

### 288. ロナウド・トバル (Ronaldo Toval) (KoC2)

- **V2 suggested canon name:** Striker Santos
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 289. ワイルド・ファントム (Wild Phantom) (KoC2)

- **V2 suggested canon name:** Feral Boone
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: 'Wildman David' and 'Phantom Guy' appear in Fire Pro only as separate aliases of a Chris Benoit-model character — 'Wild Phantom' itself is not listed and the link is too weak to identify a real person.

### 290. ワルサーＫＹＯＴＯ (Walther Kyoto) (KoC2)

- **V2 suggested canon name:** Kyoto
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Magnum TOKYO (Katsumasa Kuroki)
- **Real name:** Katsumasa Kuroki
- **Birth date:** Jan 9, 1973
- **Source:** https://en.wikipedia.org/wiki/Magnum_Tokyo
- **Numerology (LP, Exp, SU):** (3, 11, 6)
- **Astrology:** Sun in Capricorn; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Magnum TOKYO.

### 291. ヴァイティング・パイソン (Viting Python) (KoC2)

- **V2 suggested canon name:** Coil Asp
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: KoC2/Fire Pro original character; no documented real-life model.

### 292. ヴァンサック・アシッド (Vansack Acid) (KoC2)

- **V2 suggested canon name:** Acid Tongue
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Vansack Acid / Van Acid (Van Ayasit)
- **Real name:** Van Ayasit
- **Birth date:** May 9, 1976
- **Source:** http://www.profightdb.com/wrestlers/van-acid-6427.html
- **Numerology (LP, Exp, SU):** (1, 4, 3)
- **Astrology:** Sun in Taurus; birth time unknown (no moon/rising/houses)
- **Notes:** NOT Trent Acid: 'Vansack Acid' is the actual ring name of Van Ayasit (Van Acid), a Muay Thai fighter turned wrestler who worked 26 Zero-One matches in 2003. DOB per profightdb.

### 293. ヴォイス・ステイシー (Voice Stacy) (KoC2)

- **V2 suggested canon name:** Vox Stacy
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Royce Gracie
- **Real name:** Royce Gracie
- **Birth date:** Dec 12, 1966
- **Source:** https://en.wikipedia.org/wiki/Royce_Gracie
- **Numerology (LP, Exp, SU):** (1, 1, 8)
- **Astrology:** Sun in Sagittarius; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Royce Gracie (Stacy family = Gracie family).

### 294. 下山　龍飛 (Shimoyama Tatsuhi) (KoC2)

- **V2 suggested canon name:** Dragon Flynn
- **Status:** NO-SOURCE — no identifiable real person; numbers pending Mars's assignment
- **Real source:** —
- **Birth date:** —
- **Numerology (LP, Exp, SU):** pending Mars's assignment
- **Astrology:** —
- **Notes:** NO-SOURCE: no real wrestler found under this name (not on ja/en Wikipedia, not in the Fire Pro roster, no match in search). Possibly a KoC2-original young lion / trainee name with no public record.

### 295. 中嶋　勝彦 (Katsuhiko Nakajima) (KoC2)

- **V2 suggested canon name:** Isle Prince
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Katsuhiko Nakajima
- **Real name:** Katsuhiko Nakajima
- **Birth date:** Mar 11, 1988
- **Source:** https://en.wikipedia.org/wiki/Katsuhiko_Nakajima
- **Numerology (LP, Exp, SU):** (4, 4, 4)
- **Astrology:** Sun in Pisces; birth time unknown (no moon/rising/houses)

### 296. 中西　学 (Manabu Nakanishi) (KoC2)

- **V2 suggested canon name:** Scholar West
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Manabu Nakanishi
- **Real name:** Manabu Nakanishi
- **Birth date:** Jan 22, 1967
- **Source:** https://en.wikipedia.org/wiki/Manabu_Nakanishi
- **Numerology (LP, Exp, SU):** (1, 3, 7)
- **Astrology:** Sun in Aquarius; birth time unknown (no moon/rising/houses)

### 297. 中邑　真輔 (Shinsuke Nakamura) (KoC2)

- **V2 suggested canon name:** Hamlet True
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Shinsuke Nakamura
- **Real name:** Shinsuke Nakamura
- **Birth date:** Feb 24, 1980
- **Source:** https://en.wikipedia.org/wiki/Shinsuke_Nakamura
- **Numerology (LP, Exp, SU):** (8, 6, 5)
- **Astrology:** Sun in Pisces; birth time unknown (no moon/rising/houses)

### 298. 丸藤　正道 (Naomichi Marufuji) (KoC2)

- **V2 suggested canon name:** Wisteria Vale
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Naomichi Marufuji
- **Real name:** Naomichi Marufuji
- **Birth date:** Sep 26, 1979
- **Source:** https://en.wikipedia.org/wiki/Naomichi_Marufuji
- **Numerology (LP, Exp, SU):** (7, 9, 5)
- **Astrology:** Sun in Libra; birth time unknown (no moon/rising/houses)
- **Notes:** DOB is Sep 26, 1979 (not Sep 18). Same birth data as #198 and #199.

### 299. 井上　亘 (Wataru Inoue) (KoC2)

- **V2 suggested canon name:** Ford Wells
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Wataru Inoue
- **Real name:** Wataru Inoue
- **Birth date:** Jul 27, 1973
- **Source:** https://en.wikipedia.org/wiki/Wataru_Inoue
- **Numerology (LP, Exp, SU):** (9, 4, 1)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Same birth data as #300.

### 300. 井上　亘マスク (Wataru Inoue (mask)) (KoC2)

- **V2 suggested canon name:** Veil Wells
- **Status:** Version variant — same person as another entry; same birth data
- **Real source:** Wataru Inoue
- **Real name:** Wataru Inoue
- **Birth date:** Jul 27, 1973
- **Source:** https://en.wikipedia.org/wiki/Wataru_Inoue
- **Numerology (LP, Exp, SU):** (9, 4, 1)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Variant of #299 (same person, masked version).

### 301. 井上　雅央 (Masao Inoue) (KoC2)

- **V2 suggested canon name:** Mason Wells
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Masao Inoue
- **Real name:** Masao Inoue
- **Birth date:** Mar 6, 1970
- **Source:** https://en.wikipedia.org/wiki/Masao_Inoue_(wrestler)
- **Numerology (LP, Exp, SU):** (8, 5, 4)
- **Astrology:** Sun in Pisces; birth time unknown (no moon/rising/houses)
- **Notes:** DOB is Mar 6, 1970 (not 1971).

### 302. 仮面小島　聡 (Masked Kojima Satoshi) (KoC2)

- **V2 suggested canon name:** Incognito
- **Status:** Version variant — same person as another entry; same birth data
- **Real source:** Satoshi Kojima
- **Real name:** Satoshi Kojima
- **Birth date:** Sep 14, 1970
- **Source:** https://en.wikipedia.org/wiki/Satoshi_Kojima
- **Numerology (LP, Exp, SU):** (22, 6, 5)
- **Astrology:** Sun in Virgo; birth time unknown (no moon/rising/houses)
- **Notes:** Masked version of Section 1 entry #14 (Satoshi Kojima). Same birth data.

### 303. 仲田　龍 (Ryu Nakata) (KoC2)

- **V2 suggested canon name:** Draco Field
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Ryu Nakata — ring announcer
- **Real name:** Ryu Nakata
- **Birth date:** Mar 14, 1962
- **Source:** https://ja.wikipedia.org/wiki/仲田龍
- **Numerology (LP, Exp, SU):** (8, 4, 6)
- **Astrology:** Sun in Pisces; birth time unknown (no moon/rising/houses)
- **Notes:** NOAH ring announcer. Died Feb 15, 2014.

### 304. 会津　義幸 (Yoshiyuki Aizu) (KoC2)

- **V2 suggested canon name:** Fortune Road
- **Status:** Fire Pro model — fictional Spike/Fire Pro character; numbers from the documented real-life model
- **Real source:** Yoshiaki Yatsu
- **Real name:** Yoshiaki Yatsu
- **Birth date:** Jul 19, 1956
- **Source:** https://en.wikipedia.org/wiki/Yoshiaki_Yatsu
- **Numerology (LP, Exp, SU):** (11, 3, 2)
- **Astrology:** Sun in Cancer; birth time unknown (no moon/rising/houses)
- **Notes:** Fire Pro model: Yoshiaki Yatsu. Corroborated: the fictional character's in-game birthday (Jul 19, no year) matches Yatsu's real birthday.

### 305. 佐々木　健介 (Kensuke Sasaki) (KoC2)

- **V2 suggested canon name:** Kenji Bamboo
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Kensuke Sasaki
- **Real name:** Kensuke Sasaki
- **Birth date:** Aug 4, 1966
- **Source:** https://en.wikipedia.org/wiki/Kensuke_Sasaki
- **Numerology (LP, Exp, SU):** (7, 11, 6)
- **Astrology:** Sun in Leo; birth time unknown (no moon/rising/houses)
- **Notes:** Same birth data as #223 and #225.

### 306. 佐々木　有生 (Yuki Sasaki) (KoC2)

- **V2 suggested canon name:** Seiji Bamboo
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Yuki Sasaki (MMA fighter)
- **Real name:** Yuki Sasaki
- **Birth date:** Sep 12, 1976
- **Source:** https://ja.wikipedia.org/wiki/佐々木有生
- **Numerology (LP, Exp, SU):** (8, 9, 5)
- **Astrology:** Sun in Virgo; birth time unknown (no moon/rising/houses)
- **Notes:** Shoot fighter (MMA), not a pro wrestler — KoC2 includes shoot-fighter samples. Reading: Sasaki Yuki (ささき ゆうき).

### 307. 佐々木　義人 (Yoshihito Sasaki) (KoC2)

- **V2 suggested canon name:** Yoshio Bamboo
- **Status:** Direct — KoC2 name is the real wrestler (or a documented alter ego / parody rename)
- **Real source:** Yoshihito Sasaki
- **Real name:** Yoshihito Sasaki
- **Birth date:** Mar 12, 1982
- **Source:** https://ja.wikipedia.org/wiki/佐々木義人_(プロレスラー)
- **Numerology (LP, Exp, SU):** (8, 8, 5)
- **Astrology:** Sun in Pisces; birth time unknown (no moon/rising/houses)
- **Notes:** DOB per ja.wp (en.wp lead omits it).
