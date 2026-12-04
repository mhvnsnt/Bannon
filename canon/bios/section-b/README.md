# Section B bios — canon #133–307 (King of Colosseum II)

**Lane D4b, 2026-11-19.** New bios + canon entries for the still-unmatched wrestlers in Section B, with NUMBERED astrology + numerology from their real source — the same method as the four Numbered characters in `canon/godwithin/numbered_roster.md`. One JSON file per wrestler. Branch `muse/d4b-bios-b`; PR open, not merged.

## Schema normalization (2026-11-19)

A follow-up commit on this branch brings all 137 bios into the coordinator common
schema (the Section C schema, PR #138) — the same 26 top-level keys, the same
numerology and astrology blocks. No names, numbers, caveats, or flags changed:
every triple was verified unchanged against the pre-normalization files and the
L1 landed numbers (PR #134). What changed: `section` (`B`), `source_identity`
(`{jp} (KoC2)`), `group`, `book_match` (null) + `book_match_note` added;
`source_game` normalized to `KoC2` (was `King of Colosseum II (KoC2)`);
`source_link.status` added from the L1 landed status (137/137); `numerology`
gained `sun_sign`, `soul_urge_display`, `working`, and `master_part_alternative`
— derived with the validated D3 engine from the birth data already in each bio
and cross-checked against L1 (104 working blocks, 27 master-part alternatives,
0 mismatches); the 33 NO-SOURCE bios' `astrology` is now a full pending object
instead of null. `vpw2_slot` / `vpw2_stable` / `size` are null (KoC2 entries,
not VPW2). Full report: `lanes/bios-normalize/NORMALIZE_BIOS.md`.

## Set derivation

Section B is canon #133–307: **175 entries**. The bio set is derived programmatically, not guessed:

| Step | Count |
|---|---:|
| Section B total (133–307) | 175 |
| − Approved book matches (BOOK_MATCHES.md primaries in 133–307 — those wrestlers BECOME book characters, no standalone bio) | −33 |
| − Round-2 pending proposals (BOOK_MATCHES_ROUND2.md primaries in 133–307 — bios wait for Mars's ruling) | −5 |
| **= Bios in this section** | **137** |

## Counts (the 137 bios)

| Source-link type | Count | Meaning |
|---|---:|---|
| Direct real person | 30 | Numbers from the real wrestler himself |
| Fire Pro model-mapped ⚠️ | 57 | Fictional Spike/Fire Pro character; numbers from the DOCUMENTED real-life model — flagged, pending Mars's ruling (see caveats) |
| Version variant | 14 | Same real person as another canon entry; numbers shared, not recomputed |
| INFERRED ⚠️ | 2 | Link inferred from a documented pattern, not directly documented — needs Mars's call |
| PARTIAL | 1 | Half the triple only (#136: LP + sun; Exp/SU pending a real name) |
| NO-SOURCE | 33 | No identifiable real person; bio without numbers, marked numbers-pending |
| **Total** | **137** | |

Full triples computed: 103 (30 direct + 57 model-mapped + 14 variants + 2 inferred). Birthplaces from Wikipedia infoboxes: 100 of the 101 Wikipedia-sourced entries (#306 Yuki Sasaki has none in the cited source; #160, #272, #292 use non-Wikipedia sources and carry a birthplace caveat instead). Death dates recorded: 28.

## Caveats summary (carried, not hidden)

- **Fire Pro model-mapping (57 bios in this section; 70 in all of Section B).** These are fictional Spike/Fire Pro characters given their DOCUMENTED real-life model's birth data (per the ja.wikipedia Fire Pro characters page). Every such bio is flagged `model-mapped` in its `source_link.flags` and carries a caveat: if Mars rejects the principle, those 57 flip to NO-SOURCE and their numbers are withdrawn. Model-mapped numbers are NEVER presented as direct.
- **2 INFERRED links:** #271 Crescent Moon → Muhammad Ali, #273 Rye Stacy → Ryan Gracie. Flagged `inferred` in the bio; both flip to NO-SOURCE if Mars rejects them.
- **3 flagged-but-weak model links:** #152 Kuro Kage (unexplained 'Kasa' prefix), #215 Creole Storm (alias-level link to Hayabusa), #282 Regal Robb (surname matches Vovchanchyn's Fire Pro alias, first name differs). Flagged `weak-link` in the bio.
- **1 PARTIAL:** #136 Umami Kid — LP 4 + Sun in Leo only; Exp/SU pending a real name (Kuishinbo Kamen's real name is not public). The section's other partial, #265 Mystery Man, is EXCLUDED here — it is an approved book match, so it gets no standalone bio.
- **33 NO-SOURCE bios have no numbers and no sun sign** — nothing was invented. Numbers pending Mars's assignment. Includes #214 Nobody "The Man From Nowhere" — the name Mars LIKED ('about the best one'), but no real person stands behind it.
- **Per-entry D2 caveats are carried verbatim** in each bio's `caveats` array (date discrepancies, name-reading variants, single-source dates, spelling notes).
- **Astrology is Sun sign only.** Birth time is unknown for everyone — no Moon, no Rising, no houses, nothing invented.
- **Numbers re-verified:** every triple in these bios was recomputed with the validated script `lanes/bookchar-numbers/bannon_numbers.py` at generation time (0 mismatches against the D2 report).

## Index — the 137 bios

| # | Canon name | Link | Real counterpart | LP/Exp/SU | Sun | File |
|---:|---|---|---|:---:|:---:|---|
| 133 | Vance Pard | no-source | — | pending | — | `133-vance-pard.json` |
| 134 | Wade Pard | no-source | — | pending | — | `134-wade-pard.json` |
| 136 | Umami Kid | partial | Kuishinbo Kamen | LP 4 only | Leo | `136-umami-kid.json` |
| 138 | Kodiak | no-source | — | pending | — | `138-kodiak.json` |
| 139 | Amur | no-source | — | pending | — | `139-amur.json` |
| 142 | Hatchet Doyle | model ⚠️ | Hulk Hogan | 1/11/9 | Leo | `142-hatchet-doyle.json` |
| 143 | Rex Hazard | model ⚠️ | Abdullah the Butcher | 9/2/5 | Capricorn | `143-rex-hazard.json` |
| 144 | Vanya Kovac | model ⚠️ | Wanderlei Silva | 6/7/1 | Cancer | `144-vanya-kovac.json` |
| 145 | Toby Terrapin | no-source | — | pending | — | `145-toby-terrapin.json` |
| 148 | Gus Ironwood | no-source | — | pending | — | `148-gus-ironwood.json` |
| 149 | Ronin | direct | El Samurai | 9/4/6 | Aries | `149-ronin.json` |
| 150 | Fenrir | no-source | — | pending | — | `150-fenrir.json` |
| 151 | Ollie Underwood | no-source | — | pending | — | `151-ollie-underwood.json` |
| 152 | Kuro Kage | variant | Keiji Muto | 8/5/5 | Capricorn | `152-kuro-kage.json` |
| 154 | Tikka Masala | model ⚠️ | Curry Man / Christopher Daniels | 8/1/1 | Aries | `154-tikka-masala.json` |
| 155 | Klaus Voss | model ⚠️ | Karl Gotch | 9/6/7 | Leo | `155-klaus-voss.json` |
| 156 | Cosmo Reyes | no-source | — | pending | — | `156-cosmo-reyes.json` |
| 157 | Adam Crown | direct | King Adamo / Skulu | 8/7/3 | Aries | `157-adam-crown.json` |
| 158 | Joey Royale | direct | Samoa Joe | 1/1/4 | Pisces | `158-joey-royale.json` |
| 159 | Les Tome | no-source | — | pending | — | `159-les-tome.json` |
| 160 | Jotun | direct | Gigantes / The Wall / Malice | 7/7/4 | Capricorn | `160-jotun.json` |
| 161 | Garland Rivers | model ⚠️ | Juventud Guerrera | 1/2/4 | Sagittarius | `161-garland-rivers.json` |
| 163 | Flutter Byrd | model ⚠️ | Gran Hamada | 8/9/1 | Sagittarius | `163-flutter-byrd.json` |
| 164 | Malachi Hood | direct | The Great Muta / Keiji Muto | 8/5/5 | Capricorn | `164-malachi-hood.json` |
| 165 | Akita Ridge | model ⚠️ | Giant Baba | 9/7/4 | Aquarius | `165-akita-ridge.json` |
| 166 | Rover Harlow | model ⚠️ | Ken Shamrock | 6/3/8 | Aquarius | `166-rover-harlow.json` |
| 167 | Tex Callahan | model ⚠️ | Terry Funk | 9/6/6 | Cancer | `167-tex-callahan.json` |
| 168 | Bayou Beaumont | model ⚠️ | Terry Gordy | 8/1/3 | Taurus | `168-bayou-beaumont.json` |
| 169 | Chet Centaur | model ⚠️ | Antonio Rodrigo Nogueira | 4/3/4 | Gemini | `169-chet-centaur.json` |
| 170 | Shinai Kato | direct | Kendo Kashin | 1/8/2 | Leo | `170-shinai-kato.json` |
| 172 | Saxon Harwood | model ⚠️ | Hiromichi Fuyuki | 5/5/3 | Taurus | `172-saxon-harwood.json` |
| 173 | Fizz Pop | model ⚠️ | Bob Sapp | 6/1/1 | Virgo | `173-fizz-pop.json` |
| 174 | Jocko Vine | no-source | — | pending | — | `174-jocko-vine.json` |
| 175 | Spartan Cross | direct | Mike Awesome | 1/11/2 | Aquarius | `175-spartan-cross.json` |
| 177 | Ritual Sato | model ⚠️ | The Great Kabuki | 3/5/8 | Virgo | `177-ritual-sato.json` |
| 178 | Jett Lawson | no-source | — | pending | — | `178-jett-lawson.json` |
| 179 | Claret Duval | model ⚠️ | Gerard Gordeau | 9/7/3 | Aries | `179-claret-duval.json` |
| 180 | Gino Vogue | no-source | — | pending | — | `180-gino-vogue.json` |
| 181 | Jack Steel | direct | Jim Steele / Wolf Hawkfield | 5/3/4 | Taurus | `181-jack-steel.json` |
| 182 | Ruslan Kirov | model ⚠️ | Andre the Giant | 8/9/4 | Taurus | `182-ruslan-kirov.json` |
| 183 | Jesse Bloom | no-source | — | pending | — | `183-jesse-bloom.json` |
| 186 | Pax Mercer | model ⚠️ | Johnny Ace | 2/3/4 | Leo | `186-pax-mercer.json` |
| 188 | North Sterling | direct | Scott Norton | 8/8/6 | Gemini | `188-north-sterling.json` |
| 189 | Stinger Reed | direct | 2 Cold Scorpio | 11/4/4 | Scorpio | `189-stinger-reed.json` |
| 190 | Stampede Starr | model ⚠️ | Stan Hansen | 6/6/9 | Virgo | `190-stampede-starr.json` |
| 191 | Still Waters | model ⚠️ | Steve Williams | 8/7/3 | Taurus | `191-still-waters.json` |
| 192 | Coroner Cruz | direct | Steve Corino | 9/9/4 | Gemini | `192-coroner-cruz.json` |
| 193 | Piston Pete | model ⚠️ | Scott Steiner | 9/3/3 | Leo | `193-piston-pete.json` |
| 194 | Cutlass Vega | model ⚠️ | Vader | 3/11/4 | Taurus | `194-cutlass-vega.json` |
| 195 | Bengal Briggs | direct | Tiger Hattori | 1/5/6 | Cancer | `195-bengal-briggs.json` |
| 197 | Dada Dane | model ⚠️ | Dan Severn | 1/7/9 | Gemini | `197-dada-dane.json` |
| 198 | Buckskin Marlow | variant | Naomichi Marufuji | 7/9/5 | Libra | `198-buckskin-marlow.json` |
| 199 | Rawhide Marlow | variant | Naomichi Marufuji | 7/9/5 | Libra | `199-rawhide-marlow.json` |
| 200 | Parish Dunn | no-source | — | pending | — | `200-parish-dunn.json` |
| 202 | Oni | variant | Hiroyoshi Tenzan | 8/4/8 | Aries | `202-oni.json` |
| 203 | Karasu | direct | Tengu Kaiser / Kamikaze | 3/11/3 | Scorpio | `203-karasu.json` |
| 204 | Slim Rourke | model ⚠️ | Ric Flair | 5/7/4 | Pisces | `204-slim-rourke.json` |
| 206 | Triton | model ⚠️ | Gamma | 5/5/1 | Taurus | `206-triton.json` |
| 207 | Fuse Fallon | model ⚠️ | Jumbo Tsuruta | 8/7/1 | Aries | `207-fuse-fallon.json` |
| 208 | Howitzer Hale | direct | Tom Howard | 9/1/6 | Capricorn | `208-howitzer-hale.json` |
| 209 | Capo Marchetti | no-source | — | pending | — | `209-capo-marchetti.json` |
| 210 | Lumber Jack | no-source | — | pending | — | `210-lumber-jack.json` |
| 212 | Nix Stacy | model ⚠️ | Rickson Gracie | 11/6/3 | Scorpio | `212-nix-stacy.json` |
| 213 | Shine Bright | no-source | — | pending | — | `213-shine-bright.json` |
| 214 | Nobody "The Man From Nowhere" | no-source | — | pending | — | `214-nobody-the-man-from-nowhere.json` |
| 215 | Creole Storm | model ⚠️ | Hayabusa | 1/4/2 | Sagittarius | `215-creole-storm.json` |
| 217 | Topper Khan | variant | Hashif Khan / Shinya Hashimoto | 4/4/5 | Cancer | `217-topper-khan.json` |
| 218 | Lil Tex Callahan | model ⚠️ | Dory Funk Jr. | 11/5/8 | Aquarius | `218-lil-tex-callahan.json` |
| 219 | Timber Wolfe | model ⚠️ | Michael Modest | 8/1/4 | Cancer | `219-timber-wolfe.json` |
| 220 | Tracker Vance | model ⚠️ | Tarzan Goto | 7/1/8 | Leo | `220-tracker-vance.json` |
| 221 | Echo Vane | model ⚠️ | Matt Ghaffari | 3/11/4 | Scorpio | `221-echo-vane.json` |
| 222 | Biff Holloway | no-source | — | pending | — | `222-biff-holloway.json` |
| 223 | Bandit Bamboo | variant | Kensuke Sasaki | 7/11/6 | Leo | `223-bandit-bamboo.json` |
| 224 | Kestrel | no-source | — | pending | — | `224-kestrel.json` |
| 225 | Brute Force | variant | Kensuke Sasaki | 7/11/6 | Leo | `225-brute-force.json` |
| 226 | Hero Tanaka | direct | Hiro Saito | 2/9/7 | Gemini | `226-hero-tanaka.json` |
| 227 | Victor Daisho | model ⚠️ | Antonio Inoki | 3/4/7 | Pisces | `227-victor-daisho.json` |
| 229 | Longhorn Luke | model ⚠️ | Bruiser Brody | 8/6/2 | Gemini | `229-longhorn-luke.json` |
| 231 | Marathon Mack | model ⚠️ | Rick Steiner | 2/4/8 | Pisces | `231-marathon-mack.json` |
| 232 | Buckshot Baker | direct | Bull Buchanan | 4/2/6 | Capricorn | `232-buckshot-baker.json` |
| 233 | Hex Jinx | direct | Black Cat | 1/5/7 | Libra | `233-hex-jinx.json` |
| 234 | Onyx Stripe | direct | Black Tiger III / Silver King | 7/6/7 | Capricorn | `234-onyx-stripe.json` |
| 235 | Birch Larsen | no-source | — | pending | — | `235-birch-larsen.json` |
| 237 | Cobalt Frost | direct | Blue Wolf | 9/6/2 | Sagittarius | `237-cobalt-frost.json` |
| 238 | Crank Casey | no-source | — | pending | — | `238-crank-casey.json` |
| 239 | Dread Moon | no-source | — | pending | — | `239-dread-moon.json` |
| 240 | Gale Kaze | model ⚠️ | The Great Sasuke | 5/8/5 | Cancer | `240-gale-kaze.json` |
| 241 | Chief Stacy | model ⚠️ | Renzo Gracie | 1/4/8 | Pisces | `241-chief-stacy.json` |
| 242 | Herc Labors | model ⚠️ | Aleksandr Karelin | 6/9/8 | Virgo | `242-herc-labors.json` |
| 243 | Atlas Skye | model ⚠️ | Alexander Otsuka | 6/3/3 | Cancer | `243-atlas-skye.json` |
| 244 | Oven Mitt | model ⚠️ | Mike Bernardo | 6/4/1 | Leo | `244-oven-mitt.json` |
| 245 | Rascal Riot | model ⚠️ | Gary Goodridge | 4/9/9 | Capricorn | `245-rascal-riot.json` |
| 246 | Tempest Bauer | model ⚠️ | Semmy Schilt | 3/9/5 | Scorpio | `246-tempest-bauer.json` |
| 247 | Vic Hornet | model ⚠️ | Ernesto Hoost | 3/2/1 | Cancer | `247-vic-hornet.json` |
| 248 | Boss Dock | model ⚠️ | Bas Rutten | 11/9/7 | Pisces | `248-boss-dock.json` |
| 249 | Rattle Bones | model ⚠️ | Don Frye | 1/5/3 | Sagittarius | `249-rattle-bones.json` |
| 250 | Pampas King | model ⚠️ | Jerome Le Banner | 3/3/5 | Capricorn | `250-pampas-king.json` |
| 251 | Mighty Mite | no-source | — | pending | — | `251-mighty-mite.json` |
| 252 | Johnny Alltrades | no-source | — | pending | — | `252-johnny-alltrades.json` |
| 253 | Ursus Cave | model ⚠️ | Mark Kerr | 3/5/6 | Sagittarius | `253-ursus-cave.json` |
| 254 | Milo Wellspring | direct | Mighty Inoue | 3/7/1 | Aries | `254-milo-wellspring.json` |
| 258 | Andean Condor | model ⚠️ | Mil Mascaras | 2/7/8 | Cancer | `258-andean-condor.json` |
| 259 | Obsidian Pard | model ⚠️ | 1st Tiger Mask | 6/1/4 | Sagittarius | `259-obsidian-pard.json` |
| 260 | Sensei | model ⚠️ | Mister Pogo | 5/5/3 | Aquarius | `260-sensei.json` |
| 264 | Faux Pas | no-source | — | pending | — | `264-faux-pas.json` |
| 266 | Ash Hood | variant | Keiji Muto | 8/5/5 | Capricorn | `266-ash-hood.json` |
| 267 | Weaver Hood | variant | Keiji Muto | 8/5/5 | Capricorn | `267-weaver-hood.json` |
| 268 | Rook Hood | variant | Keiji Muto | 8/5/5 | Capricorn | `268-rook-hood.json` |
| 269 | Calavera Hood | variant | Keiji Muto | 8/5/5 | Capricorn | `269-calavera-hood.json` |
| 270 | Chrome Hood | variant | Keiji Muto | 8/5/5 | Capricorn | `270-chrome-hood.json` |
| 271 | Crescent Moon | INFERRED ⚠️ | Muhammad Ali | 7/11/5 | Capricorn | `271-crescent-moon.json` |
| 272 | Golden Grain | direct | Mohammed Yone | 3/1/2 | Pisces | `272-golden-grain.json` |
| 273 | Rye Stacy | INFERRED ⚠️ | Ryan Gracie | 6/11/7 | Leo | `273-rye-stacy.json` |
| 275 | Saddle Tramp | no-source | — | pending | — | `275-saddle-tramp.json` |
| 276 | Surge Tide | direct | Rusher Kimura | 6/5/3 | Cancer | `276-surge-tide.json` |
| 277 | Ruble Kostov | model ⚠️ | Andrei Kopylov | 8/5/9 | Cancer | `277-ruble-kostov.json` |
| 278 | Squire Ran | model ⚠️ | Hayabusa | 1/4/2 | Sagittarius | `278-squire-ran.json` |
| 279 | Maroon Bello | no-source | — | pending | — | `279-maroon-bello.json` |
| 280 | Sixgun Smith | direct | Richard Slinger | 7/11/7 | Virgo | `280-sixgun-smith.json` |
| 281 | West Castle | model ⚠️ | Dick Togo | 5/6/3 | Leo | `281-west-castle.json` |
| 282 | Regal Robb | model ⚠️ | Igor Vovchanchyn | 7/1/9 | Leo | `282-regal-robb.json` |
| 284 | Ruby Shoes | direct | Red Shoes Unno | 5/9/9 | Aquarius | `284-ruby-shoes.json` |
| 285 | Vermilion Imp | no-source | — | pending | — | `285-vermilion-imp.json` |
| 286 | Bolt Cutter | model ⚠️ | Kevin Nash | 22/9/3 | Cancer | `286-bolt-cutter.json` |
| 287 | Tsar Scepter | no-source | — | pending | — | `287-tsar-scepter.json` |
| 288 | Striker Santos | no-source | — | pending | — | `288-striker-santos.json` |
| 289 | Feral Boone | no-source | — | pending | — | `289-feral-boone.json` |
| 290 | Kyoto | model ⚠️ | Magnum TOKYO | 3/11/6 | Capricorn | `290-kyoto.json` |
| 292 | Acid Tongue | direct | Vansack Acid / Van Acid | 1/4/3 | Taurus | `292-acid-tongue.json` |
| 293 | Vox Stacy | model ⚠️ | Royce Gracie | 1/1/8 | Sagittarius | `293-vox-stacy.json` |
| 298 | Wisteria Vale | direct | Naomichi Marufuji | 7/9/5 | Libra | `298-wisteria-vale.json` |
| 300 | Veil Wells | variant | Wataru Inoue | 9/4/1 | Leo | `300-veil-wells.json` |
| 301 | Mason Wells | direct | Masao Inoue | 8/5/4 | Pisces | `301-mason-wells.json` |
| 302 | Incognito | variant | Satoshi Kojima | 22/6/5 | Virgo | `302-incognito.json` |
| 303 | Draco Field | direct | Ryu Nakata | 8/4/6 | Pisces | `303-draco-field.json` |
| 305 | Kenji Bamboo | direct | Kensuke Sasaki | 7/11/6 | Leo | `305-kenji-bamboo.json` |
| 306 | Seiji Bamboo | direct | Yuki Sasaki | 8/9/5 | Virgo | `306-seiji-bamboo.json` |

## Excluded — approved book matches (33, no standalone bio)

These wrestlers BECOME book characters (BOOK_MATCHES.md, approved by Mars 2026-11-19). Their numbers live with the book-character work, not here.

| # | Wrestler | Becomes (book character) |
|---:|---|---:|
| 137 | かっぱ (KoC2) | The Kraken |
| 140 | アイアン・ブラスター (KoC2) | Iron Tusk |
| 141 | アステカ・ジュニア (KoC2) | The Luchador |
| 146 | ウォルフ・バーン (KoC2) | Pyro |
| 147 | エイジ・ナコタ (KoC2) | Chief Red Cloud |
| 162 | クリントン・Ｌ・ジョンソン (KoC2) | The Patriot |
| 171 | ゴールデンハンマー (KoC2) | Hammer (of the Bash Brothers) |
| 176 | ザ・プレデター (KoC2) | The Widowmaker |
| 184 | ジャマール (KoC2) | Akon "The Warrior" |
| 196 | ダイナミック・キッド (KoC2) | Cruz |
| 201 | チーター・カール (KoC2) | Vortex |
| 205 | ディー・ロウ・ブラウン (KoC2) | Captain Unity |
| 211 | ナイト・ブラスター (KoC2) | Voltage |
| 216 | ハシフ・カーン (KoC2) | The Ghost of Lahore |
| 228 | ビッグベア・ワイリー (KoC2) | Unit URSUS |
| 230 | ビッグ・ジョン・テンタ (KoC2) | The Sumo |
| 236 | ブリッツ・フォン・エルリック (KoC2) | Blitz |
| 255 | マサ・サイトー (KoC2) | Chainlink |
| 256 | マスカラ・イーグル (KoC2) | The Luchador Twins |
| 257 | マスカラ・イーグルＪｒ． (KoC2) | The Luchador Twins |
| 261 | マッスル・モンスター (KoC2) | Shackle IV "Tank" |
| 262 | マッド・タイガー (KoC2) | Unit TIGER |
| 263 | ミクロ・プロポリス (KoC2) | Lil Bill |
| 265 | ミステリーマン (KoC2) | The Silent Guard |
| 274 | ライオン (KoC2) | The Lion of Punjab |
| 283 | レオモンド・スパイキー (KoC2) | Spike (of the Bash Brothers) |
| 291 | ヴァイティング・パイソン (KoC2) | Viper (The Scavenger) |
| 294 | 下山　龍飛 (KoC2) | Red Dragon |
| 295 | 中嶋　勝彦 (KoC2) | The Shaolin Shadow |
| 296 | 中西　学 (KoC2) | The Great White North |
| 297 | 中邑　真輔 (KoC2) | Raja "The Ascendant" |
| 299 | 井上　亘 (KoC2) | "Slick" Willy |
| 307 | 佐々木　義人 (KoC2) | "Hardcore" Harry |

## Excluded — round-2 pending proposals (5, bios wait for Mars's ruling)

BOOK_MATCHES_ROUND2.md primaries in Section B. If Mars rejects a proposal, the wrestler comes back here for a bio.

| # | Wrestler | Proposed book character |
|---:|---|---:|
| 135 | えぼすさん (Ebosu-san) | Dice |
| 153 | カズ・ハヤシ (Kaz Hayashi) | Sam Kennedy |
| 185 | ジョシュ・バーネット (Josh Barnett) | The Professor |
| 187 | ジョージ・ハインズ (George Hines) | Kazuya |
| 304 | 会津　義幸 (Aizu Yoshiyuki) | Chip |

## File format

Each `<nnn>-<slug>.json` carries: `canon_number`, `canon_name` (+ `canon_name_status`: `suggested`, or `liked_by_mars` for #214), `canon_name_why`, source-game + KoC2 names (Japanese + romaji), `character_type` (Numbered / On-Engine, or numbers-pending), `suggested_style`, `real_counterpart` (ring name, birth name, birth date, birthplace, death date where known, role), `source_link` (type + flags), `bio` (2–4 short paragraphs), `numerology` (LP/Exp/SU + method), `astrology` (Sun only), `sources` (D2 source URLs), `caveats` (flags + the D2 note verbatim).
