# Section C Bios — Canon #308–481

Game-only Numbered / On-Engine wrestler bios for Section C (King of Colosseum II
entries, second half). One JSON file per wrestler, in the coordinator common schema
(union of the Section A + Section B schemas — see `canon/bios/README.md` when it
lands; Sections A + B are normalized into this same schema by a separate lane).

**Status:** v2 suggested canon names — nothing here is canon until Mars approves it.
Bios written 2026-11-19 by the D4c lane (restart — the first D4c agent's verified
parse was reused; this lane wrote the bios). Branch `muse/d4c-bios-c`, PR open, NO merge.

## Counts

| Set | Count |
|---|---|
| Section C universe (#308–481) | 174 |
| − Approved round-1 book matches (become book characters) | 2 |
| − Pending round-2 primaries (bios wait for Mars's ruling) | 4 |
| **Bios in this directory** | **168** |
| &nbsp;&nbsp;with verified birth data + numbers | 148 |
| &nbsp;&nbsp;NO-SOURCE (numbers pending, nothing invented) | 20 |
| &nbsp;&nbsp;of the 148: Fire Pro model-mapped (L1 flag, pending Mars) | 29 |
| &nbsp;&nbsp;of the 148: provisional (#389, single-source link) | 1 |
| &nbsp;&nbsp;of the 148: version variants (same person, shared numbers) | 8 |
| &nbsp;&nbsp;of the 148: master-part entries (alt Exp in the bio) | 36 |
| &nbsp;&nbsp;of the 148: with a birthplace (Wikidata P19) | 148 |

## Excluded (no bio here)

| # | V2 name | Why no bio |
|---|---|---|
| 325 | Apostate | Round-2 pending → Agent Canuck (bios wait for Mars's ruling) |
| 332 | Bryn Shield | Round-1 approved → Tightrope (Jayda Neeley); BECOMES a book character |
| 335 | Loyal Brandt | Round-2 pending → Gorgon (bios wait for Mars's ruling) |
| 340 | Tycoon Tate | Round-1 approved → The Finance Demon; BECOMES a book character |
| 362 | Lone Rook | Round-2 pending → Auditor 1 (bios wait for Mars's ruling) |
| 363 | Hooded Rook | Round-2 pending → Auditor 2 (bios wait for Mars's ruling) |

## The index

Type: D = direct real-person entry, M = Fire Pro model-mapped (L1 flag),
V = version variant (same person as another entry), P = provisional, N = NO-SOURCE.
Numbers are (LP, Exp, SU) with the Soul Urge display as stored (e.g. 22/4).

| # | Canon name | Type | Real counterpart | (LP, Exp, SU) | Sun | File |
|---|---|---|---|---|---|---|
| 308 | Knox Summit | M | Masaaki Satake | (1, 4, 1) | Leo | `308-knox-summit.json` |
| 309 | Colt Rivers | N | — | — | — | `309-colt-rivers.json` |
| 310 | Rustin Plow | D | Kohei Sato | (9, 4, 9) | Virgo | `310-rustin-plow.json` |
| 311 | Truett Craft | D | Naoki Sano (Takuma Sano) | (7, 9, 5) | Aquarius | `311-truett-craft.json` |
| 312 | Ronin Kaze | N | — | — | — | `312-ronin-kaze.json` |
| 313 | Timber Locke | D | Hideki Hosaka | (22, 2, 4) | Leo | `313-timber-locke.json` |
| 314 | Asher Rise | D | Norio Honaga | (3, 9, 11/2) | Leo | `314-asher-rise.json` |
| 315 | Cole Arsenal | M | Takehiro Murahama | (11, 1, 9) | Sagittarius | `315-cole-arsenal.json` |
| 316 | Keene Blade | M | Go Il-myeong (Akira Maeda) | (4, 5, 8) | Aquarius | `316-keene-blade.json` |
| 317 | Rex Ironfist | D | Takeshi Inoue (Rikiō) | (6, 2, 11/2) | Sagittarius | `317-rex-ironfist.json` |
| 318 | Hoss Bounty | D | Yutaka Yoshie | (9, 7, 7) | Capricorn | `318-hoss-bounty.json` |
| 319 | Metro Maddox | D | Kyohei Wada | (5, 3, 22/4) | Scorpio | `319-metro-maddox.json` |
| 320 | Duncan Castle | D | Kuniyoshi Wada | (7, 7, 11/2) | Pisces | `320-duncan-castle.json` |
| 321 | Kirin | D | Kiuma Kunioku | (1, 4, 7) | Scorpio | `321-kirin.json` |
| 322 | Gage Terra | D | Takayuki Yagi (Ryuji Hijikata) | (2, 6, 6) | Taurus | `322-gage-terra.json` |
| 323 | Vance Conquest | D | Seiji Sakaguchi | (8, 6, 1) | Aquarius | `323-vance-conquest.json` |
| 324 | Longarm | D | Wataru Sakata | (7, 11, 8) | Pisces | `324-longarm.json` |
| 326 | Sequoia Holt | N | — | — | — | `326-sequoia-holt.json` |
| 327 | Drake Vanguard | D | Shinjiro Otani | (11, 8, 4) | Cancer | `327-drake-vanguard.json` |
| 328 | Zenith | D | Hiroyoshi Yamamoto (Hiroyoshi Tenzan) | (8, 4, 8) | Aries | `328-zenith.json` |
| 329 | Wyrm | D | Genichiro Shimada (Genichiro Tenryu) | (1, 8, 4) | Aquarius | `329-wyrm.json` |
| 330 | Sol Braddock | D | Maunakea Mossman (Taiyo Kea) | (6, 8, 9) | Scorpio | `330-sol-braddock.json` |
| 331 | Deacon Root | D | Shigeo Okumura | (4, 1, 33/6) | Gemini | `331-deacon-root.json` |
| 333 | Void | D | Takashi Uwano | (9, 8, 3) | Libra | `333-void.json` |
| 334 | Xeno | N | — | — | — | `334-xeno.json` |
| 336 | Blockade | M | Yoji Anjo | (9, 9, 22/4) | Aries | `336-blockade.json` |
| 337 | Bullion | M | Tsuyoshi Kosaka | (8, 5, 8) | Pisces | `337-bullion.json` |
| 338 | Gideon Irons | M | Tetsuhiro Kuroda | (7, 7, 33/6) | Sagittarius | `338-gideon-irons.json` |
| 339 | Cyrus Temple | D | Kazushi Miyamoto | (5, 8, 8) | Pisces | `339-cyrus-temple.json` |
| 341 | Tempest | V | Keiichi Yamada (Jushin Thunder Liger) | (5, 9, 8) | Scorpio | `341-tempest.json` |
| 342 | Pilgrim | D | Michiyoshi Ohara | (4, 8, 5) | Scorpio | `342-pilgrim.json` |
| 343 | Pocket Boone | D | Satoshi Kojima | (22, 6, 5) | Virgo | `343-pocket-boone.json` |
| 344 | Country Slade | D | Kuniaki Kobayashi | (6, 5, 3) | Capricorn | `344-country-slade.json` |
| 345 | Kasa | D | Kazuhiko Ogasawara | (3, 8, 11/2) | Sagittarius | `345-kasa.json` |
| 346 | Sanctum | D | Keiichiro Yamamiya | (11, 4, 5) | Cancer | `346-sanctum.json` |
| 347 | Bluff | D | Kazuo Yamazaki | (5, 8, 22/4) | Leo | `347-bluff.json` |
| 348 | Tetsu | D | Masaru Yamamoto (Kotetsu Yamamoto) | (1, 5, 1) | Scorpio | `348-tetsu.json` |
| 349 | August Vale | D | Naofumi Yamamoto (YOSHITATSU) | (6, 11, 33/6) | Leo | `349-august-vale.json` |
| 350 | Matsuri | D | Shinsuke Sumitani (Yamagasa Jet Shinsuke) | (6, 5, 3) | Aries | `350-matsuri.json` |
| 351 | Dae Striker | D | Ryoji Sai | (9, 7, 7) | Gemini | `351-dae-striker.json` |
| 352 | Squall | D | Isao Takagi (Arashi) | (9, 3, 9) | Scorpio | `352-squall.json` |
| 353 | Levee | D | Hikaru Kawabata (Kishin Kawabata) | (9, 11, 8) | Taurus | `353-levee.json` |
| 354 | Masala | D | Christopher Daniel Covell (Curry Man) | (8, 1, 1) | Aries | `354-masala.json` |
| 355 | Flatline | D | Nobukazu Hirai | (4, 3, 5) | Capricorn | `355-flatline.json` |
| 356 | Prairie | D | Junji Hirata | (8, 4, 5) | Sagittarius | `356-prairie.json` |
| 357 | Gates Porter | N | — | — | — | `357-gates-porter.json` |
| 358 | Moonrise | M | Masaaki Mochizuki | (8, 8, 3) | Capricorn | `358-moonrise.json` |
| 359 | Flank | D | Hirooki Goto | (3, 7, 6) | Cancer | `359-flank.json` |
| 360 | Apex | D | Tatsutoshi Goto | (6, 11, 4) | Gemini | `360-apex.json` |
| 361 | Rage Chord | M | Yoshikuni Kimura (Gran Naniwa) | (5, 6, 4) | Aquarius | `361-rage-chord.json` |
| 364 | Risen | D | Masayuki Naruse | (11, 7, 5) | Pisces | `364-risen.json` |
| 365 | Clean Slate | D | Akitoshi Saito | (1, 3, 5) | Leo | `365-clean-slate.json` |
| 366 | Harlan Brightfield | N | — | — | — | `366-harlan-brightfield.json` |
| 367 | River Starr | D | Naohiro Hoshikawa | (1, 4, 3) | Sagittarius | `367-river-starr.json` |
| 368 | Starling | D | Yo Konbu (Kantaro Hoshino) | (9, 4, 6) | Libra | `368-starling.json` |
| 369 | Daybreak | M | Chadwick Ha'aheo Rowan (Akebono) | (2, 9, 3) | Taurus | `369-daybreak.json` |
| 370 | Deke Sawyer | D | Fumihito Kihara | (11, 5, 11/2) | Taurus | `370-deke-sawyer.json` |
| 371 | Barlow Woodgate | D | Osamu Kido | (1, 9, 7) | Aquarius | `371-barlow-woodgate.json` |
| 372 | Burl Oak | D | Seiei Kimura (Kengo Kimura) | (22, 3, 5) | Virgo | `372-burl-oak.json` |
| 373 | North Warden | D | Tamon Honda | (6, 6, 5) | Leo | `373-north-warden.json` |
| 374 | Keystone | D | Tomoaki Honma | (7, 9, 11/2) | Scorpio | `374-keystone.json` |
| 375 | Cedar | D | Takashi Sugiura | (8, 3, 9) | Gemini | `375-cedar.json` |
| 376 | Hamlet | D | Kazunari Murakami | (6, 8, 1) | Sagittarius | `376-hamlet.json` |
| 377 | Evergreen | N | — | — | — | `377-evergreen.json` |
| 378 | Dale Oakwood | M | Kazushi Sakuraba | (1, 7, 1) | Cancer | `378-dale-oakwood.json` |
| 379 | Draco Wicker | D | Ryushi Yanagisawa | (11, 3, 7) | Cancer | `379-draco-wicker.json` |
| 380 | Kindle | D | Katsuyori Shibata | (9, 1, 3) | Scorpio | `380-kindle.json` |
| 381 | Jet Sakura | N | — | — | — | `381-jet-sakura.json` |
| 382 | Nashi | M | Hidehiko Yoshida | (1, 6, 9) | Virgo | `382-nashi.json` |
| 383 | Scull | N | — | — | — | `383-scull.json` |
| 384 | Coxswain | M | Yoshiaki Fujiwara | (9, 6, 3) | Taurus | `384-coxswain.json` |
| 385 | Paddle Creek | M | Minoru Fujita | (2, 4, 4) | Virgo | `385-paddle-creek.json` |
| 386 | Ferryman | M | Kazuyuki Fujita | (7, 3, 11/2) | Libra | `386-ferryman.json` |
| 387 | Sky Bridge | D | Hiroshi Tanahashi | (11, 5, 9) | Scorpio | `387-sky-bridge.json` |
| 388 | Forest Isle | D | Takeshi Morishima | (5, 7, 4) | Libra | `388-forest-isle.json` |
| 389 | Camphor | P | Katsumi Usuda | (1, 7, 2) | Pisces | `389-camphor.json` |
| 390 | Sakaki | M | Tadashi Takagi (Sanshiro Takagi) | (4, 3, 22/4) | Capricorn | `390-sakaki.json` |
| 391 | Sidewinder | D | Hirotaka Yokoi | (3, 5, 11/2) | Gemini | `391-sidewinder.json` |
| 392 | True Bridge | D | Makoto Hashi | (3, 3, 5) | Taurus | `392-true-bridge.json` |
| 393 | Pylon | D | Shinya Hashimoto | (4, 4, 5) | Cancer | `393-pylon.json` |
| 394 | Hachi One | V | Shinya Hashimoto | (4, 4, 5) | Cancer | `394-hachi-one.json` |
| 395 | Hachi Two | V | Shinya Hashimoto | (4, 4, 5) | Cancer | `395-hachi-two.json` |
| 396 | Wisteria Creed | D | Keiji Muto | (8, 5, 5) | Capricorn | `396-wisteria-creed.json` |
| 397 | Eternal Spring | D | Haruka Eigen | (5, 1, 6) | Capricorn | `397-eternal-spring.json` |
| 398 | Ever Field | D | Yuji Nagata | (7, 1, 6) | Taurus | `398-ever-field.json` |
| 399 | Still Pond | D | Daisuke Ikeda | (3, 1, 33/6) | Aquarius | `399-still-pond.json` |
| 400 | Offshore | M | Atsushi Onita | (3, 3, 11/2) | Scorpio | `400-offshore.json` |
| 401 | River Dragon | M | Ryuji Yamakawa | (5, 6, 7) | Aries | `401-river-dragon.json` |
| 402 | Headwaters | M | Yoshihisa Yamamoto | (1, 9, 3) | Cancer | `402-headwaters.json` |
| 403 | Floodplain | D | Masayuki Kono | (7, 2, 8) | Aries | `403-floodplain.json` |
| 404 | Shallow Ford | D | Satoru Asako | (5, 6, 9) | Pisces | `404-shallow-ford.json` |
| 405 | Bitter Valley | D | Osami Shibuya | (4, 7, 11/2) | Capricorn | `405-bitter-valley.json` |
| 406 | Deep Eddy | D | Masanobu Fuchi | (7, 7, 5) | Capricorn | `406-deep-eddy.json` |
| 407 | Scorch | N | — | — | — | `407-scorch.json` |
| 408 | Thunderbeast | D | Keiichi Yamada (Jushin Thunder Liger) | (5, 9, 8) | Scorpio | `408-thunderbeast.json` |
| 409 | Thunderbeast Reborn | V | Keiichi Yamada (Jushin Thunder Liger Ver.2) | (5, 9, 8) | Scorpio | `409-thunderbeast-reborn.json` |
| 410 | Center Field | D | Masato Tanaka | (5, 9, 11/2) | Pisces | `410-center-field.json` |
| 411 | Prime Field | N | — | — | — | `411-prime-field.json` |
| 412 | Harvest Moon | D | Minoru Tanaka | (5, 3, 3) | Sagittarius | `412-harvest-moon.json` |
| 413 | Portal | D | Ryusuke Taguchi | (9, 9, 6) | Aries | `413-portal.json` |
| 414 | Terrace Hill | D | Masao Kaneda (Masao Tayama) | (3, 4, 6) | Capricorn | `414-terrace-hill.json` |
| 415 | Rustic Fields | D | Kiyoshi Tamura | (9, 8, 11/2) | Sagittarius | `415-rustic-fields.json` |
| 416 | White Oni | N | — | — | — | `416-white-oni.json` |
| 417 | Hundred Fields | D | Mitsuo Momota | (7, 3, 4) | Virgo | `417-hundred-fields.json` |
| 418 | True Wall | D | Shinya Makabe | (3, 1, 8) | Libra | `418-true-wall.json` |
| 419 | Verity Field | M | Nobuhiko Takada | (7, 7, 9) | Aries | `419-verity-field.json` |
| 420 | Wind Arrow | N | — | — | — | `420-wind-arrow.json` |
| 421 | Field Arrow | D | Toru Yano | (3, 3, 7) | Taurus | `421-field-arrow.json` |
| 422 | Granite Well | D | Tomohiro Ishii | (8, 5, 9) | Sagittarius | `422-granite-well.json` |
| 423 | Winter Stone | M | Toyohiko Ishikawa (Yuki Ishikawa) | (6, 1, 11/2) | Aquarius | `423-winter-stone.json` |
| 424 | Flint Hunter | D | Taichiro Maki (Taichi) | (4, 9, 8) | Pisces | `424-flint-hunter.json` |
| 425 | Divine Cape | M | Kensuke Shinzaki (Jinsei Shinzaki) | (9, 3, 5) | Sagittarius | `425-divine-cape.json` |
| 426 | Empty Hand | N | — | — | — | `426-empty-hand.json` |
| 427 | Bamboo | D | Katsushi Takemura | (3, 9, 5) | Leo | `427-bamboo.json` |
| 428 | Shipwright | D | Masaharu Funaki (Masakatsu Funaki) | (5, 9, 1) | Pisces | `428-shipwright.json` |
| 429 | Rough Valley | D | Nobutaka Araya | (7, 5, 5) | Pisces | `429-rough-valley.json` |
| 430 | Kiku | D | Tsuyoshi Kikuchi | (7, 1, 3) | Scorpio | `430-kiku.json` |
| 431 | Sprout | D | Sanae Kikuta | (1, 5, 2) | Virgo | `431-sprout.json` |
| 432 | Kudzu | D | Jun Kasai | (3, 5, 5) | Virgo | `432-kudzu.json` |
| 433 | Dragon Wave | D | Tatsumi Fujinami | (4, 6, 8) | Capricorn | `433-dragon-wave.json` |
| 434 | Wisteria Wave | V | Tatsumi Fujinami | (4, 6, 8) | Capricorn | `434-wisteria-wave.json` |
| 435 | Summer Butterfly | D | Masahiro Chono | (9, 4, 11/2) | Virgo | `435-summer-butterfly.json` |
| 436 | West Village | D | Osamu Nishimura | (5, 1, 5) | Libra | `436-west-village.json` |
| 437 | Eternal West | D | Shuichi Nishinaga | (9, 6, 5) | Sagittarius | `437-eternal-west.json` |
| 438 | Moonwatcher | M | Minoru Suzuki | (2, 8, 33/6) | Gemini | `438-moonwatcher.json` |
| 439 | Moongazer | M | Kenzo Suzuki | (8, 7, 8) | Leo | `439-moongazer.json` |
| 440 | Humble Meek | D | Kengo | (1, 7, 11/2) | Aquarius | `440-humble-meek.json` |
| 441 | Fertile Field | N | — | — | — | `441-fertile-field.json` |
| 442 | Border Cross | D | Shiro Koshinaka | (9, 5, 5) | Virgo | `442-border-cross.json` |
| 443 | Creeper | D | Yuki Kondo | (1, 8, 6) | Cancer | `443-creeper.json` |
| 444 | Wicked Path | D | Shoji Akiyoshi (Jado) | (7, 5, 4) | Libra | `444-wicked-path.json` |
| 445 | Home Field | D | Akihiro Gono | (11, 5, 1) | Libra | `445-home-field.json` |
| 446 | High Field | D | Akira Nogami (AKIRA) | (11, 9, 9) | Pisces | `446-high-field.json` |
| 447 | Field River | M | Naoya Ogawa | (4, 4, 7) | Aries | `447-field-river.json` |
| 448 | Gold Circle | D | Yoshinobu Kanemaru | (1, 5, 7) | Libra | `448-gold-circle.json` |
| 449 | Gold Castle | M | Hiromitsu Kanehara | (5, 11, 8) | Libra | `449-gold-castle.json` |
| 450 | Gold Root | D | Koji Kanemoto | (9, 4, 33/6) | Scorpio | `450-gold-root.json` |
| 451 | Ring Bell | D | Minoru Suzuki | (2, 8, 33/6) | Gemini | `451-ring-bell.json` |
| 452 | Bell Drum | D | Yasuhiro Suzuki (Kotaro Suzuki) | (22, 7, 7) | Gemini | `452-bell-drum.json` |
| 453 | Long Well | D | Hirokazu Nagai (Mitsuya Nagai) | (9, 6, 3) | Scorpio | `453-long-well.json` |
| 454 | Long Tail | D | Hiroshi Nagao | (1, 7, 5) | Capricorn | `454-long-tail.json` |
| 455 | Revolt | D | Kwak Kwang-Woong (Riki Choshu) | (4, 5, 5) | Sagittarius | `455-revolt.json` |
| 456 | Alpha | D | Shinsuke Abe | (5, 6, 5) | Cancer | `456-alpha.json` |
| 457 | Blue Willow | D | Masashi Aoyagi | (6, 11, 1) | Capricorn | `457-blue-willow.json` |
| 458 | Rice Mound | D | Takayuki Iizuka (Takashi Iizuka) | (5, 5, 9) | Leo | `458-rice-mound.json` |
| 459 | Dragon Rock | D | Go Yong-Il (Tatsuhito Takaiwa) | (4, 5, 3) | Cancer | `459-dragon-rock.json` |
| 460 | Winter Bridge | D | Fuyuki Takahashi | (7, 9, 9) | Cancer | `460-winter-bridge.json` |
| 461 | Justice Bridge | D | Kazuo Takahashi (Yoshiki Takahashi) | (5, 8, 22/4) | Pisces | `461-justice-bridge.json` |
| 462 | The First Demon | N | — | — | — | `462-the-first-demon.json` |
| 463 | The Second Demon | N | — | — | — | `463-the-second-demon.json` |
| 464 | The Fourth Demon | N | — | — | — | `464-the-fourth-demon.json` |
| 465 | The Fifth Demon | N | — | — | — | `465-the-fifth-demon.json` |
| 466 | Blacklight | M | Osamu Kawahara (Tachihikari) | (4, 7, 5) | Virgo | `466-blacklight.json` |
| 467 | Peerless Master | V | Keiji Muto (Kokushimusou) | (8, 5, 5) | Capricorn | `467-peerless-master.json` |
| 468 | Wagyu Bull | D | Yusaku Shimoda (Rikiya Fudo) | (9, 5, 5) | Libra | `468-wagyu-bull.json` |
| 469 | Bright Steel | V | Akira Nogami (AKIRA) | (11, 9, 9) | Pisces | `469-bright-steel.json` |
| 470 | C.W. Ashford | D | Christopher Wright (C.W. Anderson) | (8, 8, 11/2) | Capricorn | `470-cw-ashford.json` |
| 471 | Bright Star | M | Gary Mitchell Albright (Gary Albright) | (6, 3, 7) | Taurus | `471-bright-star.json` |
| 472 | Brave Heart | D | Isami Kodaka (isami) | (1, 4, 9) | Libra | `472-brave-heart.json` |
| 473 | Izu Peninsula | D | Jun Izumida (IZU) | (5, 11, 7) | Scorpio | `473-izu-peninsula.json` |
| 474 | Orange Bullet | D | Kenta Kobayashi (KENTA) | (7, 7, 5) | Pisces | `474-orange-bullet.json` |
| 475 | Ebb | D | Brandon Silvestry (Low Ki) | (5, 1, 3) | Virgo | `475-ebb.json` |
| 476 | Reed House | D | Masashi Honda (Mr. Gannosuke) | (5, 4, 9) | Gemini | `476-reed-house.json` |
| 477 | Porpoise | D | Hiroto Wakita (Super Delfin) | (9, 6, 5) | Virgo | `477-porpoise.json` |
| 478 | Steel Engine | V | Junji Hirata (Super Strong Machine) | (8, 4, 5) | Sagittarius | `478-steel-engine.json` |
| 479 | Daimyo | N | — | — | — | `479-daimyo.json` |
| 480 | Waka Snow | M | Takao Yoshida (TAKA Michinoku) | (11, 3, 6) | Scorpio | `480-waka-snow.json` |
| 481 | Zyme Catalyst | M | Nobuhiko Oshima (CIMA) | (5, 7, 4) | Scorpio | `481-zyme-catalyst.json` |

## Caveats carried (nothing hidden)

Every D2 caveat is carried into the affected bio file(s) — the D2 note is quoted
verbatim in each bio's `caveats`, and L1 flags that add information the D2 note
missed are carried as `L1:` caveats. The full list:

- **Model-mapping (29, L1 authority):** #308, #315, #316, #336, #337, #338, #358, #361,
  #369, #378, #382, #384, #385, #386, #390, #400, #401, #402, #419, #423, #425, #438,
  #439, #447, #449, #466, #471, #480, #481. These are fictional Spike/Fire Pro
  characters whose numbers come from their DOCUMENTED real-life model. If Mars rejects
  the principle, all 29 flip to NO-SOURCE. (Count resolution: the D2c report's §6 list
  has 29; the first D4c parse counted 30 by adding #476, whose Table 1 note cites the
  Fire Pro Returns FAQ — L1 lands #476 as plain `verified` (a direct ring-name
  identification, not a parody-model mapping), so the flag follows L1 at 29. The
  '31' figure counts the 30 plus #389, which is PROVISIONAL, not model-mapped.
  Triples are identical under every count — only the flag differs.)
- **#389 Camphor — PROVISIONAL:** the link to Katsumi Usuda rests on a single KoC2
  edit-mode fan blog identifying the 楠田政美 face part as Usuda's face. If Mars
  rejects it, flip to NO-SOURCE.
- **Master-part entries (36, L1-complete):** the D2c §5 table lists 25 (name parts whose
  raw sum IS a master number); L1 also flags 11 pass-through cases (raw sum passes
  through 11/22/33 while reducing — the same situation as Section A #1 'Izumida').
  Each bio's `numerology.master_part_alternative` holds the alt Exp. Five change the
  final Exp if Mars makes the Guido-style keep call: #401 Yamakawa 6→33, #404 Asako
  6→33, #433/#434 Fujinami 6→33, #473 Izumida 11→2. The other 31 leave Exp unchanged.
  Four §5 entries also carry an extra pass-through part L1 surfaces: #376 'Kazunari',
  #401 'Ryuji', #433/#434 'Fujinami'.
- **#328 Zenith — NAME COLLISION:** collides with the uncertain filler book character
  Zenith. Mars may want to rename one of them; not fixed unilaterally. Flagged in the
  bio file and here.
- **#480 Waka Snow = TAKA Michinoku — MALE (verified).** The KoC2 name reads feminine;
  the documented model is Takao Yoshida, male. The Fire Pro X in-game birthday
  (Nov 13, 1974) is fictional; the real Oct 26, 1973 is used.
- **#456 Alpha (Shinsuke Abe) — YEAR DISPUTE:** infobox (added Apr 2023) says 1972, but
  lead text + category + original 2005 article all say 1974 — using 1974. He is a referee.
- **#461 Justice Bridge — DATE CONFLICT:** martialbot says Mar 12, 1969; most sources
  incl. ja.wiki say Mar 13 — using Mar 13. Real name Kazuo Takahashi (ring name Yoshiki
  Takahashi). Ring-name alt triple (5, 3, 9) in the bio's D2 note.
- **Date/name conflicts carried in the bios:** #365 Saito year 1965 from en.wiki +
  Cagematch (ja.wiki has month-day only); #369 Akebono birth name — en.wiki form used
  (ja.wiki gives 'Chad George Haaheo Rowan'); #396/#467 'Muto' not 'Mutoh' ('Mutoh'
  would give (8, 4, 5)); #374 'Honma' not 'Homma'; #337 'Kosaka' not 'Kohsaka';
  #379 'Ryushi' (not 'Ryuji') and #457 'Masashi' (not 'Seiji') per the articles' own
  readings; #424 Taichiro Maki real name caveated in ja.wiki ('from past news
  articles'); #440 Kengo is a single-name entry (real name not stated — numbers
  computed from 'Kengo').
- **Birth-name drivers (Exp/SU from the birth name, not the ring name):** #316 Go
  Il-myeong (not Akira Maeda — alt triple (4, 1, 9) in the bio), #455 Kwak Kwang-Woong
  (not Mitsuo Yoshida — alt (4, 7, 7)), #459 Go Yong-Il (not Tatsuhito Takaiwa — alt
  (4, 1, 4)), #461 Kazuo Takahashi, #428 Masaharu Funaki (not Masakatsu Funaki),
  #368 Yo Konbu (not Tatsuo Hoshino — alt (9, 4, 4)). #351 Ryoji Sai: Korean name Choi
  Yong-i also listed, numbers use the article's primary reading. #450 Koji Kanemoto:
  Korean name Kim Il-woo listed but not identified as the birth name — numbers use
  Kanemoto (same call as Section A #61).
- **Same-person groups in this section:** #393/#394/#395 Shinya Hashimoto; #341/#408/#409
  Keiichi Yamada (Liger); #433/#434 Tatsumi Fujinami; #396/#467 Keiji Muto; #438/#451
  Minoru Suzuki; #446/#469 Akira Nogami; #356/#478 Junji Hirata. Same birth data, same
  numbers, multiple canon entries. #343 Satoshi Kojima shares his person with the
  EXCLUDED #362/#363 (round-2 pending → Auditors 1/2).
- **Same person as another section:** #316 Akira Maeda = Section A #19; #455 Riki Choshu
  = Section A #52; #459 Tatsuhito Takaiwa = Section A #60; #461 Yoshiki Takahashi =
  Section A #89; #428 Masakatsu Funaki = Section A #88; #450 Koji Kanemoto = Section A
  #61; #396/#467 Keiji Muto = Section A #54/#57 and Section B #152; #354 Curry Man =
  Section B #154.
- **The Demons (#462–465):** The First/Second/Fourth/Fifth Demon — Mars likes these WITH
  'the'; they are a set. NO-SOURCE (fictional Makai Club members, KoC2 originals).
  There is no Third Demon.
- **#357 Gates Porter:** a real person was identified (Soichi Hiroto, sports therapist,
  4-Stance Theory founder) but only the birth YEAR (1961) is public — no month/day, so
  LP and sun sign cannot be computed. NO-SOURCE.
- **#411 Prime Field:** a kickboxer of this name exists (debut Dec 2004) but has no
  public birth date and no Wikipedia article; no wrestler of this name. NO-SOURCE.
- **#479 Daimyo:** string-table-only; the only known SHOGUN is Shogun Okamoto (pro debut
  2012, postdates KoC2). NO-SOURCE.
- **Deaths recorded:** #361 Gran Naniwa (d. Oct 6, 2010), #471 Gary Albright (d. Jan 7,
  2000), #473 Jun Izumida (d. c. Jan 25, 2017, approximate).
- **Referees:** #319 Kyohei Wada, #320 Kuniyoshi Wada, #414 Masao Tayama, #456 Shinsuke
  Abe — `role: "referee"` in their counterpart blocks.
- **Soul Urge displays:** L1's `su_disp` is used (28 entries show a master/reduced form
  such as 22/4 or 11/2); the D2c table showed 14 — L1 also flags reductions that PASS
  THROUGH a master (e.g. raw 29 → 11 → 2). The stored SU digit is the same either way.
- **Sun sign only** — birth time is unknown for everyone; no Moon/Rising, no full natal
  chart, nothing invented. Birthplaces are Wikidata P19 (place of birth) for all 148
  verified entries (147 via Wikidata, #315 via the ja.wiki infobox `birth_place`).

## Schema

Coordinator common schema (union of A + B). Every bio carries:

- `canon_number`, `canon_name`, `canon_name_status`, `canon_name_source`, `canon_name_why`
- `section` ("C"), `source_game` ("KoC2"), `source_identity`, `source_name_jp`,
  `source_name_romaji`, `source_link` ({type, status, d2_status, flags}), `vpw2_slot`,
  `vpw2_stable`, `size` (all null — KoC2 entries, not VPW2)
- `book_match` (null), `book_match_note`, `group`, `character_type`, `suggested_style`
- `real_counterpart` (null for NO-SOURCE), `bio` (2–4 paragraphs), `sources`, `caveats`
- `numerology` ({life_path, expression, soul_urge, soul_urge_display, sun_sign, status,
  method, working, master_part_alternative}) — status is `computed` | `pending`
  (no `partial` entries in this section); `working` shows the arithmetic, A's style;
  `master_part_alternative` holds the alt-Exp where a name part passes through a master
- `astrology` ({sun_sign, birth_time_known, note}) — sun_sign repeats the numerology value

`source_link.type` values: `direct` (110), `fire_pro_model` (29), `no_source` (20),
`version_variant` (8), `provisional` (1). `source_link.status` is the L1 landed status
(`verified` / `fire_pro_model` / `provisional` / `no_source`).

## Sources

- `lanes/bios-numbers/BIRTH_NUMBERS_308-481.md` (D2c report — birth data, triples, §5
  master-part table, §6 caveats) + `parsed_section_c.json` (verified parse)
- `CANON_NAMES_SUGGESTIONS.md` (v2 canon names + Why lines)
- `canon/birth_data/computed_numbers.json` (L1 landed numbers, PR #134 — the authority
  for the model-mapped flag, `exp_parts`, `su_raw`, `su_disp`, `alt_exp_keep_master`)
- `BOOK_MATCHES.md` + `BOOK_MATCHES_ROUND2.md` (set derivation)
- Wikidata P19 (birthplaces) + `lanes/bookchar-numbers/bannon_numbers.py` (D3 engine)

## Verification performed

- All 148 Section C triples re-computed with the validated D3 script and compared
  against BOTH the D2c parse and the L1 landed JSON: 148/148 reproduce exactly
  (LP, Exp, SU, sun sign, `su_raw`, `exp_parts`).
- All 36 master-part alternative Exp values cross-checked against L1's
  `alt_exp_keep_master` (25 match the D2c §5 table; 11 are L1-only pass-throughs).
- All 168 JSON files validate (parse + structural checks: 2–4 bio paragraphs, numbers
  present for verified entries and null for NO-SOURCE, no duplicate canon names,
  slugs unique, filenames match canon numbers, all required common-schema keys present).
- Birthplaces: 148/148 (147 Wikidata P19 + #315 Murahama from the ja.wiki infobox).
