# Moveset Fill — FILL-REPORT (phases 1 + 2)

Mars ordered 2026-11-20 ~10:09: FILL IN ALL the movesets. The Pancrase movesets (38/358 slotted) were ~10% of a real WWE 2K26 moveset.

## Scope

- **209 wrestlers** built in this run: **47 phase 1** (the 47 keys of `side-by-side.json["wrestlers"]` — 44 compared + the Pancrase 3, who are already counted in the 47) + **162 phase 2** (**51 VPW2-only** + **111 KoC2-only**).

- Phase-1 scope correction (established in phase 1): the task brief said "50" (47 + Pancrase 3), but Funaki / Suzuki / Takahashi are the 3 without KoC2 movesets inside the 47, so the unique phase-1 scope is **47**, not 50. No wrestler was skipped; the 3 are built from their existing JSONs and expanded, per the brief.

- Phase-2 enumeration (exact, from the games' own data): VPW2-only = the 98 M1 decoded movesets minus the 47 phase-1 VPW2 slots = **51**; KoC2-only = the 155 rosterdb wrestlers (all with movesets) minus the 44 phase-1 KoC2 ids = **111**. Variant 0 only, same as phase 1. VPW2 special grapples and KoC2 summary fields for phase-2 wrestlers are derived by replicating `koc2-vpw2-moveside/work/build_side_by_side.py` verbatim — verified to reproduce side-by-side.json exactly for all 47 phase-1 wrestlers (see WORKLOG.md).

- KoC2 entries with no moveset data: **216** of the 363 names in the romanized KoC2 roster (`koc2-english/data/koc2-roster-romanized.json`) match no rosterdb wrestler by Japanese name — listed below; no movesets invented for them. (8 rosterdb wrestlers are absent from that romanized list, so 363 − 155 = 208 is NOT the right count: 147 of the 363 match rosterdb by JP name, 216 do not.)

- Target: ~the 2K26 average (~233 slots, ~65% of 358) with REAL moves only. No invented moves, no invented combat/animation values.


## The slot map (derived, not guessed)

- Fillable: **285 slots = 184 wrestling + 51 taunt + 50 system**. Wrestling ranges derived from SPEC §1.4 + `slot_topmoves.json` (top assigned moves per slot across all 673 2K26 wrestlers); see `SLOT_RANGES` in `fill_movesets.py`. System ranges (`SYSTEM_RANGES`) are the 50 slots real 2K26 fills for >=50% of wrestlers with a clear modal move — reversals, evasion (Drop Down / Leapfrog), tag-team (stereo/aided/dual), ring in/out, rope climb, comeback, get-up, apron dive, barricade/ladder/table environment, idle + entrance poses — each filled with its modal 2K26 move, clip-linked via Bannon PR #169 (see `system_moves.json`).

- Unfillable by design: **73 slots** — slots real 2K26 never fills (incl. 325–349, 0% fill in v1.06; 314–338 all empty), fills for <50% of wrestlers, or fills with wrestler-specific moves that have no clear modal (announce-table moves, entrance themes, team finishers like Midnight Hour / 1-D). Full per-slot reasons in `SYSTEM_SLOTS` in the pipeline.

- A fully-filled moveset would be **285/358 = 79.6%** — but real 2K26 movesets leave slots empty when the wrestler does not do that kind of move (flyer ranges 150–168 mean 4.4/15 filled, 34% of wrestlers at zero; top-rope grapple 35–37 + avalanche 42–44 empty for ~80%; taunts mean 47.9/51 — verified across all 673 real movesets), so this fill leaves slots empty by the same logic: no pooled fill in 35–37/42–44, flyer/dive fill only with evidence in the wrestler's own moveset, taunts capped at 48 (45 + 3 wake-ups, which real 2K26 fills for 99% of wrestlers). Empty slots and their reasons are reported per wrestler (`unfilled_slots`). Our totals now land ABOVE the real 2K26 average (~233) because we fill more in-map slots than real wrestlers do AND all 50 system slots — the per-range comparison in `verify_vs_2k26.py` is the honest check, not the headline total.


## Headline results

- Movesets built: **209**

- Total moves across all files: **68113** (avg 325.9 per wrestler)

- Total slots assigned: **55410** (avg 265.1 = 74.1% of 358)

- Clip-linked slotted moves: **34929** (63.0% of assigned slots)

- Pooled-fill moves used: **25469**

- System-fill moves used: **10450** (50 per wrestler; 418 with clip records parsed from an extracted file (verified), the rest file-known via PR #169)

- Fillable slots left empty (by design — leave-empty rules — or no fitting real move): **4155**


| Phase | Wrestlers | Total moves | Slots assigned | Clip-linked slotted | Pooled fill | Unfilled fillable |
|---|---|---|---|---|---|---|
| Phase 1 (shared + Pancrase) | 47 | 17803 | 12518 | 7559 | 4167 | 877 |
| Phase 2 VPW2-only | 51 | 14376 | 13343 | 11456 | 7471 | 1192 |
| Phase 2 KoC2-only | 111 | 35934 | 29549 | 15914 | 13831 | 2086 |

## Per-wrestler before / after — phase 1

| Wrestler | Before (moves / slotted) | After (moves / slotted / % of 358) | Clip-linked slotted | Pooled fill | Unfilled fillable |
|---|---|---|---|---|---|
| Akira Taue | no prior file (0 slotted) | 381 / 266 / 74.3% | 153 | 84 | 19 |
| Daisuke Ikeda | no prior file (0 slotted) | 382 / 267 / 74.6% | 154 | 77 | 18 |
| El Samurai | no prior file (0 slotted) | 387 / 267 / 74.6% | 159 | 80 | 18 |
| Gedo | no prior file (0 slotted) | 393 / 268 / 74.9% | 159 | 82 | 17 |
| Genichiro Tenryu | no prior file (0 slotted) | 373 / 267 / 74.6% | 155 | 79 | 18 |
| Great Muta | no prior file (0 slotted) | 401 / 276 / 77.1% | 164 | 87 | 9 |
| Hiro Saito | no prior file (0 slotted) | 375 / 267 / 74.6% | 164 | 87 | 18 |
| Hiroshi Hase | no prior file (0 slotted) | 400 / 267 / 74.6% | 159 | 83 | 18 |
| Hiroyoshi Tenzan | no prior file (0 slotted) | 377 / 267 / 74.6% | 158 | 76 | 18 |
| Jado | no prior file (0 slotted) | 386 / 267 / 74.6% | 153 | 82 | 18 |
| Jun Akiyama | no prior file (0 slotted) | 400 / 267 / 74.6% | 153 | 77 | 18 |
| Jun Izumida | no prior file (0 slotted) | 385 / 266 / 74.3% | 160 | 86 | 19 |
| Jushin Thunder Liger | no prior file (0 slotted) | 389 / 267 / 74.6% | 156 | 78 | 18 |
| Kazuo Yamazaki | no prior file (0 slotted) | 381 / 267 / 74.6% | 168 | 93 | 18 |
| Keiji Mutoh | no prior file (0 slotted) | 403 / 276 / 77.1% | 164 | 87 | 9 |
| Kendo Kashin | no prior file (0 slotted) | 377 / 267 / 74.6% | 166 | 87 | 18 |
| Kensuke Sasaki | no prior file (0 slotted) | 382 / 267 / 74.6% | 157 | 82 | 18 |
| Kenta Kobashi | no prior file (0 slotted) | 402 / 266 / 74.3% | 154 | 79 | 19 |
| Kentaro Shiga | no prior file (0 slotted) | 396 / 276 / 77.1% | 163 | 86 | 9 |
| Kiyoshi Tamura | no prior file (0 slotted) | 335 / 249 / 69.6% | 153 | 111 | 36 |
| Koji Kanemoto | no prior file (0 slotted) | 409 / 267 / 74.6% | 156 | 78 | 18 |
| Manabu Nakanishi | no prior file (0 slotted) | 387 / 266 / 74.3% | 156 | 83 | 19 |
| Masahiro Chono | no prior file (0 slotted) | 370 / 267 / 74.6% | 167 | 86 | 18 |
| Masahito Kakihara | no prior file (0 slotted) | 384 / 267 / 74.6% | 161 | 88 | 18 |
| Masakatsu Funaki | 51 / 38 | 268 / 249 / 69.6% | 204 | 159 | 36 |
| Masato Tanaka | no prior file (0 slotted) | 398 / 267 / 74.6% | 154 | 81 | 18 |
| Mike Barton | no prior file (0 slotted) | 384 / 265 / 74.0% | 153 | 85 | 20 |
| Minoru Suzuki | 49 / 38 | 266 / 249 / 69.6% | 206 | 161 | 36 |
| Minoru Tanaka | no prior file (0 slotted) | 404 / 276 / 77.1% | 164 | 90 | 9 |
| Mitsuharu Misawa | no prior file (0 slotted) | 402 / 267 / 74.6% | 142 | 75 | 18 |
| Riki Choshu | no prior file (0 slotted) | 362 / 267 / 74.6% | 163 | 89 | 18 |
| Satoshi Kojima | no prior file (0 slotted) | 388 / 267 / 74.6% | 154 | 80 | 18 |
| Scott Norton | no prior file (0 slotted) | 370 / 265 / 74.0% | 161 | 88 | 20 |
| Shinjiro Otani | no prior file (0 slotted) | 404 / 276 / 77.1% | 160 | 82 | 9 |
| Shinya Hashimoto | no prior file (0 slotted) | 386 / 265 / 74.0% | 153 | 78 | 20 |
| Shiro Koshinaka | no prior file (0 slotted) | 385 / 267 / 74.6% | 151 | 78 | 18 |
| Tadao Yasuda | no prior file (0 slotted) | 373 / 264 / 73.7% | 156 | 93 | 21 |
| Taiyo Kea | no prior file (0 slotted) | 398 / 267 / 74.6% | 156 | 78 | 18 |
| Takao Omori | no prior file (0 slotted) | 378 / 267 / 74.6% | 154 | 86 | 18 |
| Tatsuhito Takaiwa | no prior file (0 slotted) | 388 / 267 / 74.6% | 157 | 81 | 18 |
| Tatsumi Fujinami | no prior file (0 slotted) | 381 / 267 / 74.6% | 161 | 84 | 18 |
| The Gladiator | no prior file (0 slotted) | 397 / 276 / 77.1% | 162 | 92 | 9 |
| Toshiaki Kawada | no prior file (0 slotted) | 379 / 267 / 74.6% | 160 | 85 | 18 |
| Yoshihiro Takayama | no prior file (0 slotted) | 398 / 266 / 74.3% | 150 | 80 | 19 |
| Yoshiki Takahashi | 50 / 38 | 267 / 249 / 69.6% | 206 | 160 | 36 |
| Yoshinari Ogawa | no prior file (0 slotted) | 383 / 267 / 74.6% | 161 | 83 | 18 |
| Yuji Nagata | no prior file (0 slotted) | 389 / 267 / 74.6% | 159 | 81 | 18 |

## Per-wrestler before / after — phase 2, VPW2-only

| Wrestler | Before (moves / slotted) | After (moves / slotted / % of 358) | Clip-linked slotted | Pooled fill | Unfilled fillable |
|---|---|---|---|---|---|
| Abdullah The Butcher | no prior file (0 slotted) | 283 / 262 / 73.2% | 225 | 144 | 23 |
| Amigo Inamura | no prior file (0 slotted) | 290 / 267 / 74.6% | 230 | 144 | 18 |
| Andy The Gigant | no prior file (0 slotted) | 279 / 262 / 73.2% | 225 | 141 | 23 |
| Asuka Matsunaga | no prior file (0 slotted) | 273 / 249 / 69.6% | 212 | 134 | 36 |
| Azteca Dragoon | no prior file (0 slotted) | 301 / 276 / 77.1% | 239 | 134 | 9 |
| Bo Lassen | no prior file (0 slotted) | 265 / 249 / 69.6% | 212 | 169 | 36 |
| Bomber Tsukamoto | no prior file (0 slotted) | 283 / 263 / 73.5% | 226 | 141 | 22 |
| Caesar Masakado | no prior file (0 slotted) | 301 / 276 / 77.1% | 239 | 137 | 9 |
| Cassandra Galilei | no prior file (0 slotted) | 264 / 249 / 69.6% | 212 | 150 | 36 |
| Cassandra Onizuka | no prior file (0 slotted) | 285 / 267 / 74.6% | 230 | 140 | 18 |
| Daddy Fang Jr | no prior file (0 slotted) | 290 / 267 / 74.6% | 230 | 148 | 18 |
| Dr. Jr. | no prior file (0 slotted) | 288 / 267 / 74.6% | 230 | 137 | 18 |
| Eison Inoshita | no prior file (0 slotted) | 263 / 249 / 69.6% | 212 | 164 | 36 |
| El Masquerade | no prior file (0 slotted) | 287 / 267 / 74.6% | 230 | 139 | 18 |
| Gary Albright | no prior file (0 slotted) | 284 / 263 / 73.5% | 226 | 143 | 22 |
| Giant Baba | no prior file (0 slotted) | 287 / 261 / 72.9% | 224 | 147 | 24 |
| Giant Kimala | no prior file (0 slotted) | 284 / 262 / 73.2% | 225 | 143 | 23 |
| Gordon Cry | no prior file (0 slotted) | 267 / 249 / 69.6% | 212 | 161 | 36 |
| Gurjan Tamwell | no prior file (0 slotted) | 265 / 249 / 69.6% | 212 | 168 | 36 |
| Harumichi Fubuki | no prior file (0 slotted) | 283 / 263 / 73.5% | 226 | 135 | 22 |
| Hayate | no prior file (0 slotted) | 300 / 276 / 77.1% | 239 | 140 | 9 |
| Issei Shintani | no prior file (0 slotted) | 299 / 276 / 77.1% | 239 | 141 | 9 |
| Johnny Ace | no prior file (0 slotted) | 287 / 264 / 73.7% | 227 | 134 | 21 |
| Johnny Smith | no prior file (0 slotted) | 289 / 267 / 74.6% | 230 | 138 | 18 |
| Kazunari Sasakiba | no prior file (0 slotted) | 266 / 249 / 69.6% | 212 | 165 | 36 |
| King Kong Freddie | no prior file (0 slotted) | 282 / 263 / 73.5% | 226 | 136 | 22 |
| MICHI Takamoku | no prior file (0 slotted) | 300 / 276 / 77.1% | 239 | 135 | 9 |
| Mike Cairns | no prior file (0 slotted) | 264 / 249 / 69.6% | 212 | 165 | 36 |
| Mini Dragoon | no prior file (0 slotted) | 301 / 276 / 77.1% | 239 | 137 | 9 |
| Mixer Kajiro | no prior file (0 slotted) | 288 / 267 / 74.6% | 230 | 137 | 18 |
| Muran Nanba | no prior file (0 slotted) | 300 / 276 / 77.1% | 239 | 142 | 9 |
| Nakamichi Oyama | no prior file (0 slotted) | 265 / 249 / 69.6% | 212 | 165 | 36 |
| Narumi Saito | no prior file (0 slotted) | 266 / 249 / 69.6% | 212 | 165 | 36 |
| Ninja Tasuke | no prior file (0 slotted) | 299 / 276 / 77.1% | 239 | 137 | 9 |
| Nixon Bracey | no prior file (0 slotted) | 263 / 249 / 69.6% | 212 | 165 | 36 |
| Nobuhiro Takama | no prior file (0 slotted) | 268 / 249 / 69.6% | 212 | 164 | 36 |
| Professor Kill | no prior file (0 slotted) | 282 / 263 / 73.5% | 226 | 135 | 22 |
| Python TOKIO | no prior file (0 slotted) | 299 / 276 / 77.1% | 239 | 139 | 9 |
| Rugger Mennai | no prior file (0 slotted) | 265 / 249 / 69.6% | 212 | 166 | 36 |
| Seira Schmidt | no prior file (0 slotted) | 266 / 249 / 69.6% | 212 | 166 | 36 |
| Space Elwin | no prior file (0 slotted) | 288 / 267 / 74.6% | 230 | 137 | 18 |
| Stan Hansen | no prior file (0 slotted) | 280 / 262 / 73.2% | 225 | 139 | 23 |
| Teddy Barry | no prior file (0 slotted) | 284 / 263 / 73.5% | 226 | 138 | 22 |
| Teddy Fang | no prior file (0 slotted) | 288 / 267 / 74.6% | 230 | 143 | 18 |
| The Jackal | no prior file (0 slotted) | 305 / 276 / 77.1% | 239 | 143 | 9 |
| Tsunehiko Takanaka | no prior file (0 slotted) | 267 / 249 / 69.6% | 212 | 165 | 36 |
| Tsuyoshi Niota | no prior file (0 slotted) | 287 / 267 / 74.6% | 230 | 135 | 18 |
| Vader | no prior file (0 slotted) | 285 / 262 / 73.2% | 225 | 138 | 23 |
| Wolf Man | no prior file (0 slotted) | 268 / 249 / 69.6% | 212 | 163 | 36 |
| Yoshiyuki Tsujihara | no prior file (0 slotted) | 267 / 249 / 69.6% | 212 | 134 | 36 |
| Yushi Ishizuka | no prior file (0 slotted) | 286 / 267 / 74.6% | 230 | 145 | 18 |

## Per-wrestler before / after — phase 2, KoC2-only

| Wrestler | Before (moves / slotted) | After (moves / slotted / % of 358) | Clip-linked slotted | Pooled fill | Unfilled fillable |
|---|---|---|---|---|---|
| #2 Trainee | no prior file (0 slotted) | 329 / 267 / 74.6% | 123 | 100 | 18 |
| #3 Trainee | no prior file (0 slotted) | 329 / 267 / 74.6% | 123 | 100 | 18 |
| #4 Trainee | no prior file (0 slotted) | 329 / 267 / 74.6% | 123 | 100 | 18 |
| AKIRA | no prior file (0 slotted) | 329 / 267 / 74.6% | 139 | 120 | 18 |
| Akitoshi Saito | no prior file (0 slotted) | 327 / 267 / 74.6% | 145 | 126 | 18 |
| Arashi | no prior file (0 slotted) | 315 / 262 / 73.2% | 134 | 114 | 23 |
| Big John Tenta | no prior file (0 slotted) | 317 / 263 / 73.5% | 151 | 136 | 22 |
| Black Cat | no prior file (0 slotted) | 319 / 267 / 74.6% | 148 | 130 | 18 |
| Black Tiger | no prior file (0 slotted) | 323 / 267 / 74.6% | 141 | 124 | 18 |
| Blue Wolf | no prior file (0 slotted) | 327 / 267 / 74.6% | 157 | 139 | 18 |
| Buchanan | no prior file (0 slotted) | 315 / 264 / 73.7% | 145 | 130 | 21 |
| C.W. Anderson | no prior file (0 slotted) | 325 / 267 / 74.6% | 143 | 125 | 18 |
| D-Lo Brown | no prior file (0 slotted) | 318 / 267 / 74.6% | 144 | 127 | 18 |
| Fugo 2 Yumeji | no prior file (0 slotted) | 321 / 267 / 74.6% | 146 | 128 | 18 |
| Fuyuki Takahashi | no prior file (0 slotted) | 318 / 267 / 74.6% | 149 | 132 | 18 |
| George Hines | no prior file (0 slotted) | 325 / 267 / 74.6% | 143 | 124 | 18 |
| Gigantes | no prior file (0 slotted) | 316 / 262 / 73.2% | 145 | 129 | 23 |
| Haruka Eigen | no prior file (0 slotted) | 319 / 267 / 74.6% | 161 | 145 | 18 |
| Hashif Khan | no prior file (0 slotted) | 322 / 263 / 73.5% | 139 | 119 | 22 |
| Hideki Hosaka | no prior file (0 slotted) | 321 / 267 / 74.6% | 141 | 123 | 18 |
| Hirooki Goto | no prior file (0 slotted) | 319 / 267 / 74.6% | 149 | 132 | 18 |
| Hiroshi Nagao | no prior file (0 slotted) | 318 / 267 / 74.6% | 154 | 137 | 18 |
| Hiroshi Tanahashi | no prior file (0 slotted) | 331 / 267 / 74.6% | 132 | 109 | 18 |
| Hirotaka Yokoi | no prior file (0 slotted) | 323 / 267 / 74.6% | 140 | 120 | 18 |
| Jamal | no prior file (0 slotted) | 315 / 264 / 73.7% | 138 | 118 | 21 |
| Joko Wada | no prior file (0 slotted) | 320 / 267 / 74.6% | 154 | 137 | 18 |
| Josh Barnett | no prior file (0 slotted) | 326 / 264 / 73.7% | 149 | 130 | 21 |
| Jun Kasai | no prior file (0 slotted) | 319 / 267 / 74.6% | 143 | 123 | 18 |
| KAZ Hayashi | no prior file (0 slotted) | 331 / 267 / 74.6% | 135 | 114 | 18 |
| KENTA | no prior file (0 slotted) | 335 / 267 / 74.6% | 129 | 107 | 18 |
| Kaiser | no prior file (0 slotted) | 328 / 267 / 74.6% | 133 | 112 | 18 |
| Kantaro Hoshino | no prior file (0 slotted) | 309 / 267 / 74.6% | 163 | 148 | 18 |
| Katsuhiko Nakajima | no prior file (0 slotted) | 330 / 266 / 74.3% | 146 | 129 | 19 |
| Katsushi Takemura | no prior file (0 slotted) | 329 / 267 / 74.6% | 137 | 119 | 18 |
| Katsuyori Shibata | no prior file (0 slotted) | 328 / 267 / 74.6% | 138 | 120 | 18 |
| Kazuhiko Ogasa | no prior file (0 slotted) | 308 / 267 / 74.6% | 163 | 148 | 18 |
| Kazunari Murakami | no prior file (0 slotted) | 318 / 267 / 74.6% | 158 | 142 | 18 |
| Kazushi Miyamoto | no prior file (0 slotted) | 330 / 267 / 74.6% | 132 | 114 | 18 |
| Kengo Kimura | no prior file (0 slotted) | 318 / 267 / 74.6% | 153 | 135 | 18 |
| King Adamo | no prior file (0 slotted) | 317 / 262 / 73.2% | 150 | 132 | 23 |
| King Joe | no prior file (0 slotted) | 328 / 267 / 74.6% | 134 | 116 | 18 |
| Kohei Sato | no prior file (0 slotted) | 326 / 263 / 73.5% | 133 | 112 | 22 |
| Kokushi Muso | no prior file (0 slotted) | 328 / 267 / 74.6% | 136 | 115 | 18 |
| Kotaro Suzuki | no prior file (0 slotted) | 323 / 267 / 74.6% | 127 | 107 | 18 |
| Kotetsu Yamamoto | no prior file (0 slotted) | 323 / 267 / 74.6% | 159 | 141 | 18 |
| Kuniaki Kobayashi | no prior file (0 slotted) | 318 / 267 / 74.6% | 155 | 137 | 18 |
| Kuroge Wagyuta | no prior file (0 slotted) | 324 / 267 / 74.6% | 136 | 119 | 18 |
| Low Ki | no prior file (0 slotted) | 331 / 267 / 74.6% | 135 | 113 | 18 |
| Makai #1 | no prior file (0 slotted) | 320 / 265 / 74.0% | 144 | 125 | 20 |
| Makai #2 | no prior file (0 slotted) | 324 / 267 / 74.6% | 150 | 132 | 18 |
| Makoto Hashi | no prior file (0 slotted) | 324 / 267 / 74.6% | 141 | 123 | 18 |
| Masa Saito | no prior file (0 slotted) | 323 / 267 / 74.6% | 156 | 139 | 18 |
| Masanobu Fuchi | no prior file (0 slotted) | 330 / 267 / 74.6% | 154 | 135 | 18 |
| Masao Inoue | no prior file (0 slotted) | 325 / 267 / 74.6% | 138 | 119 | 18 |
| Masashi Aoyagi | no prior file (0 slotted) | 326 / 265 / 74.0% | 137 | 117 | 20 |
| Masayuki Kono | no prior file (0 slotted) | 319 / 267 / 74.6% | 155 | 138 | 18 |
| Masayuki Naruse | no prior file (0 slotted) | 325 / 263 / 73.5% | 148 | 128 | 22 |
| Michiyoshi Ohara | no prior file (0 slotted) | 323 / 267 / 74.6% | 147 | 127 | 18 |
| Mighty Inoue | no prior file (0 slotted) | 324 / 267 / 74.6% | 144 | 125 | 18 |
| Mitsu Hirai Jr. | no prior file (0 slotted) | 326 / 267 / 74.6% | 144 | 127 | 18 |
| Mitsuo Momota | no prior file (0 slotted) | 323 / 267 / 74.6% | 149 | 131 | 18 |
| Mitsuya Nagai | no prior file (0 slotted) | 326 / 266 / 74.3% | 142 | 121 | 19 |
| Mohammed Yone | no prior file (0 slotted) | 332 / 267 / 74.6% | 138 | 118 | 18 |
| Naofumi Yamamoto | no prior file (0 slotted) | 317 / 267 / 74.6% | 152 | 136 | 18 |
| Naohiro Hoshikawa | no prior file (0 slotted) | 324 / 267 / 74.6% | 151 | 132 | 18 |
| Naomichi Marufuji | no prior file (0 slotted) | 332 / 267 / 74.6% | 134 | 112 | 18 |
| Nobutaka Araya | no prior file (0 slotted) | 322 / 267 / 74.6% | 148 | 129 | 18 |
| Norio Honaga | no prior file (0 slotted) | 318 / 267 / 74.6% | 150 | 132 | 18 |
| Osamu Kido | no prior file (0 slotted) | 318 / 267 / 74.6% | 168 | 153 | 18 |
| Osamu Nishimura | no prior file (0 slotted) | 328 / 267 / 74.6% | 143 | 124 | 18 |
| Power Warrior | no prior file (0 slotted) | 324 / 267 / 74.6% | 154 | 138 | 18 |
| Richard Slinger | no prior file (0 slotted) | 329 / 267 / 74.6% | 135 | 116 | 18 |
| Rusher Kimura | no prior file (0 slotted) | 311 / 262 / 73.2% | 161 | 146 | 23 |
| Ryoji Sai | no prior file (0 slotted) | 325 / 264 / 73.7% | 148 | 129 | 21 |
| Ryuji Hijikata | no prior file (0 slotted) | 322 / 264 / 73.7% | 146 | 127 | 21 |
| Ryushi Yanagi | no prior file (0 slotted) | 319 / 263 / 73.5% | 150 | 131 | 22 |
| Ryusuke Taguchi | no prior file (0 slotted) | 323 / 267 / 74.6% | 150 | 131 | 18 |
| SHOGUN | no prior file (0 slotted) | 322 / 263 / 73.5% | 140 | 119 | 22 |
| Satoru Asako | no prior file (0 slotted) | 328 / 267 / 74.6% | 142 | 121 | 18 |
| Scorpio | no prior file (0 slotted) | 336 / 267 / 74.6% | 138 | 119 | 18 |
| Seiji Sakaguchi | no prior file (0 slotted) | 312 / 262 / 73.2% | 161 | 145 | 23 |
| Shigeo Okumura | no prior file (0 slotted) | 327 / 267 / 74.6% | 142 | 124 | 18 |
| Shinsuke Nakamura | no prior file (0 slotted) | 332 / 267 / 74.6% | 147 | 126 | 18 |
| Shinya Makabe | no prior file (0 slotted) | 323 / 267 / 74.6% | 138 | 120 | 18 |
| Steve Corino | no prior file (0 slotted) | 324 / 267 / 74.6% | 147 | 129 | 18 |
| Super Strong Machine | no prior file (0 slotted) | 322 / 267 / 74.6% | 146 | 127 | 18 |
| Taichi Ishikari | no prior file (0 slotted) | 318 / 267 / 74.6% | 145 | 127 | 18 |
| Takashi Iizuka | no prior file (0 slotted) | 327 / 267 / 74.6% | 144 | 126 | 18 |
| Takashi Sugiura | no prior file (0 slotted) | 328 / 267 / 74.6% | 132 | 113 | 18 |
| Takashi Uwano | no prior file (0 slotted) | 321 / 267 / 74.6% | 145 | 129 | 18 |
| Takeshi Morishima | no prior file (0 slotted) | 319 / 263 / 73.5% | 145 | 126 | 22 |
| Takeshi Rikio | no prior file (0 slotted) | 322 / 263 / 73.5% | 135 | 116 | 22 |
| Takuma Sano | no prior file (0 slotted) | 333 / 267 / 74.6% | 130 | 107 | 18 |
| Tamon Honda | no prior file (0 slotted) | 331 / 267 / 74.6% | 143 | 123 | 18 |
| Tatsutoshi Goto | no prior file (0 slotted) | 317 / 267 / 74.6% | 155 | 137 | 18 |
| Terushige Kawabata | no prior file (0 slotted) | 323 / 267 / 74.6% | 138 | 120 | 18 |
| The Predator | no prior file (0 slotted) | 321 / 263 / 73.5% | 137 | 119 | 22 |
| Tom Howard | no prior file (0 slotted) | 336 / 267 / 74.6% | 131 | 110 | 18 |
| Tomoaki Honma | no prior file (0 slotted) | 325 / 267 / 74.6% | 143 | 121 | 18 |
| Tomohiro Ishii | no prior file (0 slotted) | 323 / 267 / 74.6% | 136 | 115 | 18 |
| Tomoki Spike | no prior file (0 slotted) | 331 / 267 / 74.6% | 120 | 95 | 18 |
| Toru Yano | no prior file (0 slotted) | 323 / 267 / 74.6% | 152 | 137 | 18 |
| Trainee | no prior file (0 slotted) | 329 / 267 / 74.6% | 121 | 98 | 18 |
| Tsuyoshi Kikuchi | no prior file (0 slotted) | 323 / 267 / 74.6% | 145 | 126 | 18 |
| Vansack Acid | no prior file (0 slotted) | 325 / 267 / 74.6% | 136 | 117 | 18 |
| Wataru Inoue | no prior file (0 slotted) | 324 / 267 / 74.6% | 147 | 130 | 18 |
| Wataru Sakata | no prior file (0 slotted) | 336 / 266 / 74.3% | 134 | 113 | 19 |
| Yamakasa Z Shinsuke | no prior file (0 slotted) | 319 / 267 / 74.6% | 151 | 134 | 18 |
| Yoshihito Sasaki | no prior file (0 slotted) | 318 / 267 / 74.6% | 147 | 129 | 18 |
| Yoshinobu Kanemaru | no prior file (0 slotted) | 329 / 267 / 74.6% | 132 | 111 | 18 |
| Yutaka Yoshie | no prior file (0 slotted) | 328 / 262 / 73.2% | 141 | 124 | 23 |

## Sources per move (totals across all 209 files)

| Source game | Moves | Slotted |
|---|---|---|
| VPW2 | 25953 | 22902 |
| KoC2 | 23336 | 13684 |
| No Mercy | 1577 | 1577 |
| 2K26 | 17227 | 17227 |
| KoC Red | 16 | 16 |
| WK2 | 4 | 4 |

## What could not be filled, and why

### System / unfillable-by-design slots (same for every wrestler, 123 slots)

| Slot range | Reason |
|---|---|
| 56 | no 2K26 assignments — no situation evidence |
| 115 | reversal slot, 7% filled (n=46, 18 distinct) — no clear move |
| 129 | no 2K26 assignments — no situation evidence |
| 154–155 | no 2K26 assignments — no situation evidence |
| 161–162 | no 2K26 assignments — no situation evidence |
| 169 | dive slot, 17% filled (n=116, no clear modal) — left empty |
| 179–180 | tag finisher slots (Midnight Hour / 1-D — team-specific) — left empty |
| 181 | announce-table moves, 74% filled but 112 distinct (modal Powerbomb 2 only 17%) — wrestler-specific, left empty |
| 182 | double-team finisher (Double Attitude Adjustment / Double Chokeslam — wrestler-specific) — left empty |
| 183 | mixed/unknown situation (n=189, 17 distinct, no clear pattern) — left empty |
| 194 | dual (tag) move slot, 11% filled — left empty |
| 197 | intro/entrance animation, 72% filled but 38 distinct (modal King Harley 4 only 19%) — wrestler-specific, left empty |
| 219 | nearly empty in 2K26 (n=6) — no situation evidence |
| 231 | no 2K26 assignments — no situation evidence |
| 233 | no 2K26 assignments — no situation evidence |
| 235–236 | no 2K26 assignments — no situation evidence |
| 299–307 | entrance/victory themes (wrestler-specific names, 25-50% filled) — left empty |
| 314–324 | no 2K26 assignments — no situation evidence |
| 325–349 | unused/reserved in 2K26 v1.06 (0% fill) |
| 350–357 | nearly empty in 2K26 (n<=10) — no situation evidence |

### Fillable slots left empty per wrestler (leave-empty rules or no fitting real move)

| Wrestler | Unfilled fillable slots | Reasons |
|---|---|---|
| #2 Trainee | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| #3 Trainee | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| #4 Trainee | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| AKIRA | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Abdullah The Butcher | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 164, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 5x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Akira Taue | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up; 1x heavyweight |
| Akitoshi Saito | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Amigo Inamura | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Andy The Gigant | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 164, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 5x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Arashi | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 164, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 5x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Asuka Matsunaga | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Azteca Dragoon | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Big John Tenta | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 4x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Black Cat | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Black Tiger | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Blue Wolf | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Bo Lassen | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Bomber Tsukamoto | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 4x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Buchanan | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x heavyweight; 3x taunt cap 45 non-wake-up |
| C.W. Anderson | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Caesar Masakado | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Cassandra Galilei | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Cassandra Onizuka | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| D-Lo Brown | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Daddy Fang Jr | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Daisuke Ikeda | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Dr. Jr. | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Eison Inoshita | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| El Masquerade | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| El Samurai | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Fugo 2 Yumeji | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Fuyuki Takahashi | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Gary Albright | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 4x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Gedo | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 157, 158, 159, 160, 292, 293, 294 | 8x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Genichiro Tenryu | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| George Hines | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Giant Baba | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Giant Kimala | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 164, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 5x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Gigantes | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 164, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 5x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Gordon Cry | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Great Muta | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Gurjan Tamwell | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Haruka Eigen | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Harumichi Fubuki | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 4x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Hashif Khan | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 4x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Hayate | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Hideki Hosaka | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Hiro Saito | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Hirooki Goto | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Hiroshi Hase | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Hiroshi Nagao | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Hiroshi Tanahashi | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Hirotaka Yokoi | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Hiroyoshi Tenzan | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Issei Shintani | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Jado | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Jamal | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x heavyweight; 3x taunt cap 45 non-wake-up |
| Johnny Ace | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x heavyweight; 3x taunt cap 45 non-wake-up |
| Johnny Smith | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Joko Wada | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Josh Barnett | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x heavyweight; 3x taunt cap 45 non-wake-up |
| Jun Akiyama | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Jun Izumida | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up; 1x heavyweight |
| Jun Kasai | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Jushin Thunder Liger | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| KAZ Hayashi | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| KENTA | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kaiser | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kantaro Hoshino | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Katsuhiko Nakajima | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up; 1x shoot style: no pooled outside dives |
| Katsushi Takemura | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Katsuyori Shibata | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kazuhiko Ogasa | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kazunari Murakami | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kazunari Sasakiba | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kazuo Yamazaki | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kazushi Miyamoto | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Keiji Mutoh | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kendo Kashin | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kengo Kimura | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kensuke Sasaki | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kenta Kobashi | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up; 1x heavyweight |
| Kentaro Shiga | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| King Adamo | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 164, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 5x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| King Joe | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| King Kong Freddie | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 4x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kiyoshi Tamura | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kohei Sato | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 4x shoot style: no pooled outside dives; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Koji Kanemoto | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kokushi Muso | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kotaro Suzuki | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kotetsu Yamamoto | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kuniaki Kobayashi | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Kuroge Wagyuta | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Low Ki | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| MICHI Takamoku | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Makai #1 | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up; 2x heavyweight |
| Makai #2 | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Makoto Hashi | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Manabu Nakanishi | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up; 1x heavyweight |
| Masa Saito | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Masahiro Chono | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Masahito Kakihara | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Masakatsu Funaki | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Masanobu Fuchi | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Masao Inoue | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Masashi Aoyagi | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up; 2x shoot style: no pooled outside dives |
| Masato Tanaka | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Masayuki Kono | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Masayuki Naruse | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 4x shoot style: no pooled outside dives; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Michiyoshi Ohara | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Mighty Inoue | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Mike Barton | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up; 2x heavyweight |
| Mike Cairns | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Mini Dragoon | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Minoru Suzuki | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Minoru Tanaka | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Mitsu Hirai Jr. | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Mitsuharu Misawa | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Mitsuo Momota | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Mitsuya Nagai | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up; 1x shoot style: no pooled outside dives |
| Mixer Kajiro | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Mohammed Yone | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Muran Nanba | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Nakamichi Oyama | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Naofumi Yamamoto | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Naohiro Hoshikawa | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Naomichi Marufuji | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Narumi Saito | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Ninja Tasuke | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Nixon Bracey | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Nobuhiro Takama | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Nobutaka Araya | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Norio Honaga | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Osamu Kido | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Osamu Nishimura | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Power Warrior | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Professor Kill | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 4x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Python TOKIO | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Richard Slinger | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Riki Choshu | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Rugger Mennai | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Rusher Kimura | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 164, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 5x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Ryoji Sai | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x shoot style: no pooled outside dives; 3x taunt cap 45 non-wake-up |
| Ryuji Hijikata | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x shoot style: no pooled outside dives; 3x taunt cap 45 non-wake-up |
| Ryushi Yanagi | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 4x shoot style: no pooled outside dives; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Ryusuke Taguchi | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| SHOGUN | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 4x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Satoru Asako | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Satoshi Kojima | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Scorpio | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Scott Norton | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up; 2x heavyweight |
| Seiji Sakaguchi | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 164, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 5x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Seira Schmidt | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Shigeo Okumura | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Shinjiro Otani | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Shinsuke Nakamura | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Shinya Hashimoto | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up; 2x heavyweight |
| Shinya Makabe | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Shiro Koshinaka | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Space Elwin | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Stan Hansen | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 164, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 5x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Steve Corino | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Super Strong Machine | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Tadao Yasuda | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x heavyweight; 3x taunt cap 45 non-wake-up |
| Taichi Ishikari | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Taiyo Kea | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Takao Omori | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Takashi Iizuka | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Takashi Sugiura | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Takashi Uwano | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Takeshi Morishima | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 4x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Takeshi Rikio | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 4x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Takuma Sano | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Tamon Honda | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Tatsuhito Takaiwa | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Tatsumi Fujinami | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Tatsutoshi Goto | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Teddy Barry | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 4x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Teddy Fang | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Terushige Kawabata | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| The Gladiator | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| The Jackal | 35, 36, 37, 42, 43, 44, 292, 293, 294 | 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| The Predator | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 4x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Tom Howard | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Tomoaki Honma | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Tomohiro Ishii | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Tomoki Spike | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Toru Yano | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Toshiaki Kawada | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Trainee | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Tsunehiko Takanaka | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Tsuyoshi Kikuchi | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Tsuyoshi Niota | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Vader | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 164, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 5x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Vansack Acid | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Wataru Inoue | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Wataru Sakata | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up; 1x shoot style: no pooled outside dives |
| Wolf Man | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Yamakasa Z Shinsuke | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Yoshihiro Takayama | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up; 1x heavyweight |
| Yoshihito Sasaki | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Yoshiki Takahashi | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Yoshinari Ogawa | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Yoshinobu Kanemaru | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Yoshiyuki Tsujihara | 35, 36, 37, 42, 43, 44, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 156, 157, 158, 159, 160, 163, 164, 165, 166, 167, 168, 292, 293, 294 | 12x no dive evidence in own moveset; 9x no springboard evidence in own moveset; 6x no outside-dive evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Yuji Nagata | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Yushi Ishizuka | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 292, 293, 294 | 9x no springboard evidence in own moveset; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |
| Yutaka Yoshie | 35, 36, 37, 42, 43, 44, 150, 151, 152, 153, 156, 157, 158, 159, 160, 164, 165, 166, 167, 168, 292, 293, 294 | 9x no springboard evidence in own moveset; 5x heavyweight; 3x top-rope grapple range: no pooled fill — real 2K26 leaves it empty for 80% of wrestlers; 3x avalanche range: no pooled fill — real 2K26 leaves it empty for 81% of wrestlers; 3x taunt cap 45 non-wake-up |

## VPW2 reconciliation (all entries accounted for)

Every VPW2 moveset entry is accounted for: total = named entries + clip-linked-name-unknown (real moves, no name) + unset/empty slots. Most M1 files carry 152–154 entries; the Pancrase 4 (Funaki, Suzuki, Takahashi, Tamura) carry 107 — the "107 entries" figure from the brief was the Pancrase count, not the roster-wide one. Named entries split into real named moves and generic-label entries (numeric labels like "022", menu text like "Strong Attack B") — real animations, not real names, so reconciliation-only (SPEC §3 rule 6). KoC2-only wrestlers have no VPW2 moveset and are not in this table.

- Across the 98 VPW2 wrestlers: **14118** entries = **10572** named + **193** clip-linked-name-unknown + **3353** empty. Named = **9987** real + **585** generic-label. Distinct (name, animation, category) pairs: **8645** (variants split per Mars's rule — every variation is a distinct move).

- Unnamed-but-real moves (193 across all 98 VPW2 wrestlers, 14 distinct anims): **193** in this scope, all entered as library entries with display_name null + descriptive library_id (`vpw2_unnamed_<anim>_<menu>`).


| Wrestler | Total | Named | Real named | Pairs | Unnamed-real | Empty | Generic-label |
|---|---|---|---|---|---|---|---|
| Abdullah The Butcher | 152 | 107 | 100 | 87 | 2 | 43 | 7 |
| Akira Taue | 152 | 113 | 108 | 94 | 2 | 37 | 5 |
| Amigo Inamura | 154 | 114 | 109 | 94 | 2 | 38 | 5 |
| Andy The Gigant | 152 | 105 | 99 | 86 | 2 | 45 | 6 |
| Asuka Matsunaga | 154 | 106 | 101 | 87 | 2 | 46 | 5 |
| Azteca Dragoon | 152 | 131 | 124 | 115 | 2 | 19 | 7 |
| Bo Lassen | 107 | 68 | 60 | 44 | 2 | 37 | 8 |
| Bomber Tsukamoto | 152 | 111 | 105 | 90 | 2 | 39 | 6 |
| Caesar Masakado | 152 | 130 | 123 | 112 | 2 | 20 | 7 |
| Cassandra Galilei | 152 | 102 | 97 | 62 | 2 | 48 | 5 |
| Cassandra Onizuka | 152 | 113 | 106 | 93 | 2 | 37 | 7 |
| Daddy Fang Jr | 152 | 109 | 106 | 90 | 2 | 41 | 3 |
| Daisuke Ikeda | 154 | 116 | 109 | 97 | 2 | 36 | 7 |
| Dr. Jr. | 152 | 117 | 111 | 99 | 2 | 33 | 6 |
| Eison Inoshita | 107 | 68 | 61 | 47 | 2 | 37 | 7 |
| El Masquerade | 152 | 116 | 114 | 96 | 2 | 34 | 2 |
| El Samurai | 152 | 121 | 116 | 104 | 2 | 29 | 5 |
| Gary Albright | 152 | 109 | 103 | 89 | 2 | 41 | 6 |
| Gedo | 152 | 122 | 116 | 105 | 2 | 28 | 6 |
| Genichiro Tenryu | 152 | 116 | 110 | 97 | 2 | 34 | 6 |
| Giant Baba | 154 | 105 | 105 | 88 | 2 | 47 | 0 |
| Giant Kimala | 152 | 108 | 101 | 89 | 2 | 42 | 7 |
| Gordon Cry | 107 | 69 | 62 | 54 | 2 | 36 | 7 |
| Great Muta | 152 | 121 | 115 | 99 | 2 | 29 | 6 |
| Gurjan Tamwell | 107 | 68 | 60 | 45 | 2 | 37 | 8 |
| Harumichi Fubuki | 152 | 113 | 111 | 96 | 2 | 37 | 2 |
| Hayate | 152 | 126 | 120 | 109 | 1 | 25 | 6 |
| Hiro Saito | 152 | 118 | 112 | 100 | 2 | 32 | 6 |
| Hiroshi Hase | 152 | 119 | 113 | 101 | 2 | 31 | 6 |
| Hiroyoshi Tenzan | 152 | 117 | 110 | 98 | 2 | 33 | 7 |
| Issei Shintani | 152 | 124 | 117 | 106 | 2 | 26 | 7 |
| Jado | 152 | 116 | 108 | 95 | 2 | 34 | 8 |
| Johnny Ace | 152 | 118 | 115 | 101 | 2 | 32 | 3 |
| Johnny Smith | 152 | 118 | 111 | 99 | 2 | 32 | 7 |
| Jun Akiyama | 152 | 119 | 115 | 102 | 2 | 31 | 4 |
| Jun Izumida | 152 | 114 | 107 | 94 | 2 | 36 | 7 |
| Jushin Thunder Liger | 152 | 124 | 117 | 105 | 2 | 26 | 7 |
| Kazunari Sasakiba | 107 | 69 | 61 | 49 | 2 | 36 | 8 |
| Kazuo Yamazaki | 154 | 116 | 110 | 95 | 2 | 36 | 6 |
| Keiji Mutoh | 152 | 119 | 112 | 97 | 2 | 31 | 7 |
| Kendo Kashin | 152 | 117 | 112 | 99 | 2 | 33 | 5 |
| Kensuke Sasaki | 152 | 114 | 106 | 92 | 2 | 36 | 8 |
| Kenta Kobashi | 152 | 119 | 116 | 100 | 2 | 31 | 3 |
| Kentaro Shiga | 152 | 119 | 115 | 100 | 2 | 31 | 4 |
| King Kong Freddie | 152 | 115 | 109 | 94 | 2 | 35 | 6 |
| Kiyoshi Tamura | 107 | 69 | 61 | 50 | 2 | 36 | 8 |
| Koji Kanemoto | 154 | 128 | 122 | 109 | 2 | 24 | 6 |
| MICHI Takamoku | 152 | 132 | 125 | 113 | 2 | 18 | 7 |
| Manabu Nakanishi | 152 | 111 | 108 | 92 | 2 | 39 | 3 |
| Masahiro Chono | 152 | 116 | 108 | 90 | 2 | 34 | 8 |
| Masahito Kakihara | 154 | 117 | 109 | 95 | 2 | 35 | 8 |
| Masakatsu Funaki | 107 | 69 | 61 | 49 | 2 | 36 | 8 |
| Masato Tanaka | 152 | 116 | 109 | 97 | 2 | 34 | 7 |
| Mike Barton | 154 | 118 | 111 | 98 | 2 | 34 | 7 |
| Mike Cairns | 107 | 68 | 60 | 47 | 2 | 37 | 8 |
| Mini Dragoon | 152 | 129 | 123 | 112 | 2 | 21 | 6 |
| Minoru Suzuki | 107 | 68 | 60 | 47 | 2 | 37 | 8 |
| Minoru Tanaka | 154 | 122 | 114 | 99 | 2 | 30 | 8 |
| Mitsuharu Misawa | 154 | 116 | 114 | 100 | 1 | 37 | 2 |
| Mixer Kajiro | 152 | 118 | 111 | 99 | 2 | 32 | 7 |
| Muran Nanba | 152 | 125 | 119 | 106 | 2 | 25 | 6 |
| Nakamichi Oyama | 107 | 68 | 61 | 48 | 2 | 37 | 7 |
| Narumi Saito | 107 | 69 | 61 | 49 | 2 | 36 | 8 |
| Ninja Tasuke | 152 | 127 | 121 | 110 | 2 | 23 | 6 |
| Nixon Bracey | 107 | 69 | 62 | 46 | 2 | 36 | 7 |
| Nobuhiro Takama | 107 | 70 | 63 | 52 | 2 | 35 | 7 |
| Professor Kill | 152 | 115 | 108 | 95 | 2 | 35 | 7 |
| Python TOKIO | 152 | 125 | 119 | 108 | 2 | 25 | 6 |
| Riki Choshu | 152 | 111 | 108 | 89 | 2 | 39 | 3 |
| Rugger Mennai | 107 | 69 | 61 | 47 | 2 | 36 | 8 |
| Satoshi Kojima | 152 | 116 | 111 | 95 | 2 | 34 | 5 |
| Scott Norton | 152 | 115 | 108 | 94 | 2 | 35 | 7 |
| Seira Schmidt | 107 | 68 | 61 | 48 | 2 | 37 | 7 |
| Shinjiro Otani | 152 | 122 | 115 | 100 | 2 | 28 | 7 |
| Shinya Hashimoto | 154 | 119 | 113 | 101 | 2 | 33 | 6 |
| Shiro Koshinaka | 152 | 118 | 111 | 96 | 2 | 32 | 7 |
| Space Elwin | 152 | 119 | 112 | 99 | 2 | 31 | 7 |
| Stan Hansen | 152 | 107 | 105 | 89 | 2 | 43 | 2 |
| Tadao Yasuda | 152 | 105 | 101 | 87 | 2 | 45 | 4 |
| Taiyo Kea | 154 | 119 | 113 | 102 | 2 | 33 | 6 |
| Takao Omori | 152 | 115 | 110 | 96 | 2 | 35 | 5 |
| Tatsuhito Takaiwa | 152 | 114 | 111 | 98 | 2 | 36 | 3 |
| Tatsumi Fujinami | 152 | 116 | 111 | 97 | 2 | 34 | 5 |
| Teddy Barry | 152 | 115 | 109 | 94 | 2 | 35 | 6 |
| Teddy Fang | 152 | 112 | 109 | 93 | 2 | 38 | 3 |
| The Gladiator | 152 | 124 | 116 | 103 | 2 | 26 | 8 |
| The Jackal | 154 | 131 | 123 | 111 | 1 | 22 | 8 |
| Toshiaki Kawada | 154 | 116 | 111 | 98 | 2 | 36 | 5 |
| Tsunehiko Takanaka | 107 | 69 | 61 | 50 | 2 | 36 | 8 |
| Tsuyoshi Niota | 152 | 117 | 115 | 100 | 2 | 33 | 2 |
| Vader | 154 | 116 | 110 | 95 | 2 | 36 | 6 |
| Wolf Man | 107 | 70 | 63 | 53 | 2 | 35 | 7 |
| Yoshihiro Takayama | 154 | 114 | 106 | 90 | 2 | 38 | 8 |
| Yoshiki Takahashi | 107 | 68 | 60 | 49 | 2 | 37 | 8 |
| Yoshinari Ogawa | 152 | 117 | 115 | 98 | 2 | 33 | 2 |
| Yoshiyuki Tsujihara | 152 | 102 | 97 | 81 | 2 | 48 | 5 |
| Yuji Nagata | 152 | 115 | 110 | 97 | 2 | 35 | 5 |
| Yushi Ishizuka | 152 | 109 | 103 | 89 | 2 | 41 | 6 |

## KoC2 reconciliation (variant 0, all 155 rosterdb wrestlers)

Moves distinct = distinct move IDs in the variant-0 moveset, after excluding taunt/intro slots and system actions (Do Nothing / Cover / Get Up / Guard / Tie Up / Stalemate / Break Clutch), with move-name aliases canonicalized (same method as side-by-side.json). Variants differ = alternate costumes whose 285-slot moveset differs from variant 0 (those alternate movesets are not built — variant 0 only).

- Across the 155 KoC2 wrestlers: **15977** distinct variant-0 moves (per-wrestler counts; the same move used by many wrestlers is counted many times), **1705** taunt/intro slots, **13368** system slots, **84** alternate variants with a different moveset.


| Wrestler | Rosterdb id | Variants | Variants w/ different moveset | Moves distinct (v0) | Taunt/intro slots | System slots |
|---|---|---|---|---|---|---|
| Tatsumi Fujinami | 0 | 4 | 3 | 94 | 11 | 94 |
| Masahiro Chono | 1 | 4 | 2 | 102 | 11 | 95 |
| Yuji Nagata | 2 | 4 | 1 | 112 | 11 | 66 |
| Manabu Nakanishi | 3 | 4 | 2 | 117 | 11 | 80 |
| Hiroyoshi Tenzan | 4 | 4 | 2 | 110 | 11 | 94 |
| Tadao Yasuda | 5 | 3 | 2 | 96 | 11 | 94 |
| Takashi Iizuka | 6 | 3 | 1 | 94 | 11 | 80 |
| Osamu Nishimura | 7 | 3 | 0 | 104 | 11 | 85 |
| Yutaka Yoshie | 8 | 4 | 0 | 103 | 11 | 94 |
| Shinya Makabe | 9 | 3 | 0 | 109 | 11 | 98 |
| Hiroshi Tanahashi | 10 | 4 | 0 | 114 | 11 | 60 |
| Shinsuke Nakamura | 11 | 4 | 3 | 99 | 11 | 68 |
| Blue Wolf | 12 | 4 | 1 | 95 | 11 | 100 |
| Kantaro Hoshino | 13 | 3 | 2 | 71 | 11 | 115 |
| Kazunari Murakami | 14 | 2 | 1 | 80 | 11 | 102 |
| Ryushi Yanagi | 15 | 2 | 0 | 87 | 11 | 85 |
| Makai #1 | 16 | 2 | 1 | 96 | 11 | 100 |
| Makai #2 | 17 | 2 | 1 | 96 | 11 | 91 |
| Katsuyori Shibata | 18 | 4 | 3 | 106 | 11 | 66 |
| Mitsuya Nagai | 19 | 4 | 0 | 106 | 11 | 71 |
| Michiyoshi Ohara | 20 | 4 | 3 | 101 | 11 | 89 |
| Tatsutoshi Goto | 21 | 4 | 0 | 87 | 11 | 115 |
| Hiro Saito | 22 | 3 | 0 | 96 | 11 | 100 |
| Jushin Thunder Liger | 23 | 4 | 1 | 107 | 11 | 86 |
| El Samurai | 24 | 4 | 0 | 107 | 11 | 79 |
| Koji Kanemoto | 25 | 4 | 0 | 121 | 11 | 72 |
| AKIRA | 26 | 4 | 2 | 108 | 11 | 81 |
| Minoru Tanaka | 27 | 3 | 0 | 103 | 11 | 71 |
| Masayuki Naruse | 28 | 3 | 1 | 94 | 11 | 91 |
| Masahito Kakihara | 29 | 3 | 0 | 102 | 11 | 81 |
| Jado | 30 | 3 | 0 | 112 | 11 | 80 |
| Gedo | 31 | 3 | 0 | 119 | 11 | 86 |
| Wataru Inoue | 32 | 4 | 0 | 99 | 11 | 97 |
| Katsushi Takemura | 33 | 4 | 0 | 111 | 11 | 79 |
| Toru Yano | 34 | 2 | 1 | 90 | 11 | 109 |
| Ryusuke Taguchi | 35 | 1 | 0 | 93 | 11 | 92 |
| Naofumi Yamamoto | 36 | 1 | 0 | 84 | 11 | 109 |
| Hiroshi Nagao | 37 | 1 | 0 | 89 | 11 | 111 |
| Hirooki Goto | 38 | 1 | 0 | 90 | 11 | 93 |
| Seiji Sakaguchi | 39 | 2 | 0 | 81 | 11 | 119 |
| Kengo Kimura | 40 | 3 | 0 | 85 | 11 | 107 |
| Osamu Kido | 41 | 2 | 0 | 75 | 11 | 113 |
| Kazuo Yamazaki | 42 | 2 | 0 | 90 | 11 | 95 |
| Super Strong Machine | 43 | 4 | 2 | 95 | 11 | 98 |
| Kuniaki Kobayashi | 44 | 2 | 0 | 89 | 11 | 103 |
| Kotetsu Yamamoto | 45 | 1 | 0 | 87 | 11 | 102 |
| Scott Norton | 46 | 4 | 0 | 91 | 11 | 109 |
| Josh Barnett | 47 | 4 | 2 | 97 | 11 | 80 |
| Mike Barton | 48 | 3 | 2 | 103 | 11 | 101 |
| Black Tiger | 49 | 1 | 0 | 106 | 11 | 89 |
| Black Cat | 50 | 1 | 0 | 100 | 11 | 102 |
| Mitsuharu Misawa | 51 | 4 | 2 | 126 | 11 | 54 |
| Kenta Kobashi | 52 | 4 | 1 | 123 | 11 | 69 |
| Akira Taue | 53 | 4 | 2 | 109 | 11 | 91 |
| Jun Akiyama | 54 | 4 | 2 | 119 | 11 | 72 |
| Yoshinari Ogawa | 55 | 4 | 0 | 112 | 11 | 88 |
| Takeshi Rikio | 56 | 4 | 0 | 109 | 11 | 91 |
| Takeshi Morishima | 57 | 3 | 0 | 96 | 11 | 89 |
| Tamon Honda | 58 | 4 | 0 | 107 | 11 | 89 |
| Masao Inoue | 59 | 4 | 0 | 110 | 11 | 88 |
| Takuma Sano | 60 | 3 | 0 | 121 | 11 | 59 |
| Akitoshi Saito | 61 | 4 | 0 | 106 | 11 | 96 |
| Jun Izumida | 62 | 4 | 2 | 107 | 11 | 91 |
| Daisuke Ikeda | 63 | 3 | 2 | 110 | 11 | 96 |
| Kentaro Shiga | 64 | 4 | 0 | 106 | 11 | 78 |
| Mohammed Yone | 65 | 3 | 0 | 110 | 11 | 79 |
| Takashi Sugiura | 66 | 3 | 1 | 113 | 11 | 64 |
| Terushige Kawabata | 67 | 2 | 0 | 106 | 11 | 89 |
| Masashi Aoyagi | 68 | 2 | 0 | 116 | 11 | 87 |
| Tsuyoshi Kikuchi | 69 | 4 | 1 | 103 | 11 | 89 |
| Yoshinobu Kanemaru | 70 | 4 | 0 | 120 | 11 | 65 |
| Naomichi Marufuji | 71 | 4 | 2 | 120 | 11 | 69 |
| Makoto Hashi | 72 | 4 | 0 | 104 | 11 | 88 |
| KENTA | 73 | 3 | 1 | 127 | 11 | 55 |
| Kotaro Suzuki | 74 | 2 | 1 | 119 | 11 | 69 |
| Satoru Asako | 75 | 3 | 0 | 111 | 11 | 77 |
| Rusher Kimura | 76 | 1 | 0 | 80 | 11 | 114 |
| Haruka Eigen | 77 | 2 | 0 | 87 | 11 | 111 |
| Mitsuo Momota | 78 | 1 | 0 | 97 | 11 | 94 |
| Mighty Inoue | 79 | 1 | 0 | 106 | 11 | 82 |
| Scorpio | 80 | 3 | 0 | 120 | 11 | 79 |
| Richard Slinger | 81 | 2 | 0 | 123 | 11 | 67 |
| Keiji Mutoh | 82 | 4 | 2 | 113 | 11 | 78 |
| Great Muta | 83 | 4 | 2 | 112 | 11 | 78 |
| Kokushi Muso | 84 | 1 | 0 | 111 | 11 | 74 |
| Toshiaki Kawada | 85 | 4 | 0 | 94 | 11 | 89 |
| Satoshi Kojima | 86 | 4 | 1 | 109 | 11 | 84 |
| Taiyo Kea | 87 | 4 | 2 | 126 | 11 | 80 |
| Masanobu Fuchi | 88 | 2 | 0 | 96 | 11 | 91 |
| Hiroshi Hase | 89 | 4 | 2 | 123 | 11 | 66 |
| Arashi | 90 | 3 | 0 | 105 | 11 | 85 |
| Nobutaka Araya | 91 | 4 | 0 | 102 | 11 | 91 |
| Kendo Kashin | 92 | 4 | 0 | 97 | 11 | 97 |
| Shigeo Okumura | 93 | 3 | 0 | 106 | 11 | 94 |
| Mitsu Hirai Jr. | 94 | 3 | 0 | 111 | 11 | 92 |
| Tomoaki Honma | 95 | 3 | 0 | 103 | 11 | 87 |
| Kazushi Miyamoto | 96 | 3 | 0 | 114 | 11 | 75 |
| KAZ Hayashi | 97 | 4 | 0 | 122 | 11 | 70 |
| Ryuji Hijikata | 98 | 2 | 0 | 94 | 11 | 98 |
| Taichi Ishikari | 99 | 2 | 0 | 96 | 11 | 94 |
| Masayuki Kono | 100 | 1 | 0 | 93 | 11 | 113 |
| Big John Tenta | 101 | 2 | 0 | 89 | 11 | 122 |
| The Gladiator | 102 | 2 | 0 | 101 | 11 | 93 |
| Gigantes | 103 | 2 | 0 | 87 | 11 | 113 |
| George Hines | 104 | 2 | 0 | 108 | 11 | 86 |
| Shinya Hashimoto | 105 | 4 | 1 | 105 | 11 | 87 |
| Hashif Khan | 106 | 1 | 0 | 106 | 11 | 86 |
| SHOGUN | 107 | 1 | 0 | 107 | 11 | 87 |
| Shinjiro Otani | 108 | 4 | 0 | 116 | 11 | 69 |
| Masato Tanaka | 109 | 4 | 0 | 119 | 11 | 74 |
| Tatsuhito Takaiwa | 110 | 2 | 1 | 110 | 11 | 91 |
| Naohiro Hoshikawa | 111 | 2 | 0 | 100 | 11 | 82 |
| Kohei Sato | 112 | 4 | 0 | 103 | 11 | 69 |
| Kaiser | 113 | 2 | 0 | 114 | 11 | 69 |
| Wataru Sakata | 114 | 3 | 0 | 111 | 11 | 65 |
| Hirotaka Yokoi | 115 | 2 | 0 | 93 | 11 | 78 |
| Kazuhiko Ogasa | 116 | 2 | 0 | 69 | 11 | 120 |
| Ryoji Sai | 117 | 1 | 0 | 97 | 11 | 85 |
| Fugo 2 Yumeji | 118 | 2 | 0 | 101 | 11 | 95 |
| Hideki Hosaka | 119 | 4 | 0 | 106 | 11 | 88 |
| Kuroge Wagyuta | 120 | 4 | 0 | 105 | 11 | 86 |
| Jun Kasai | 121 | 3 | 0 | 101 | 11 | 84 |
| Yoshihito Sasaki | 122 | 3 | 0 | 95 | 11 | 90 |
| Yamakasa Z Shinsuke | 123 | 2 | 1 | 89 | 11 | 84 |
| Fuyuki Takahashi | 124 | 3 | 0 | 90 | 11 | 94 |
| Tom Howard | 125 | 3 | 0 | 127 | 11 | 77 |
| The Predator | 126 | 3 | 2 | 103 | 11 | 99 |
| Steve Corino | 127 | 4 | 0 | 106 | 11 | 106 |
| C.W. Anderson | 128 | 2 | 0 | 101 | 11 | 98 |
| King Joe | 129 | 2 | 0 | 107 | 11 | 90 |
| King Adamo | 130 | 2 | 0 | 90 | 11 | 111 |
| Low Ki | 131 | 2 | 0 | 132 | 11 | 71 |
| Vansack Acid | 132 | 2 | 0 | 110 | 11 | 83 |
| Yoshihiro Takayama | 133 | 4 | 1 | 119 | 11 | 60 |
| Riki Choshu | 134 | 4 | 3 | 86 | 11 | 92 |
| Genichiro Tenryu | 135 | 4 | 0 | 104 | 11 | 95 |
| Kensuke Sasaki | 136 | 4 | 3 | 110 | 11 | 81 |
| Power Warrior | 137 | 4 | 0 | 94 | 11 | 105 |
| Takao Omori | 138 | 4 | 3 | 103 | 11 | 101 |
| Shiro Koshinaka | 139 | 4 | 0 | 115 | 11 | 82 |
| Tomohiro Ishii | 140 | 2 | 0 | 107 | 11 | 82 |
| Takashi Uwano | 141 | 1 | 0 | 90 | 11 | 95 |
| Katsuhiko Nakajima | 142 | 2 | 0 | 98 | 11 | 91 |
| Joko Wada | 143 | 1 | 0 | 90 | 11 | 111 |
| Masa Saito | 144 | 1 | 0 | 97 | 11 | 113 |
| Norio Honaga | 145 | 2 | 0 | 96 | 11 | 100 |
| Kiyoshi Tamura | 146 | 4 | 3 | 74 | 11 | 91 |
| Tomoki Spike | 147 | 1 | 0 | 115 | 11 | 17 |
| D-Lo Brown | 148 | 2 | 0 | 93 | 11 | 105 |
| Buchanan | 149 | 2 | 0 | 86 | 11 | 115 |
| Jamal | 150 | 2 | 1 | 97 | 11 | 90 |
| Trainee | 151 | 1 | 0 | 113 | 11 | 17 |
| #2 Trainee | 152 | 1 | 0 | 113 | 11 | 17 |
| #3 Trainee | 153 | 1 | 0 | 113 | 11 | 17 |
| #4 Trainee | 154 | 1 | 0 | 113 | 11 | 17 |

## KoC2 roster entries with no moveset data (not built)

The romanized KoC2 roster (`koc2-english/data/koc2-roster-romanized.json`, 363 names) has **216** entries that match no rosterdb wrestler by Japanese name — no moveset data exists for them in the decoded rosterdb, so no moveset was built and none was invented. Some are costume variants of wrestlers who do have movesets (e.g. "Shinya Hashimoto w/ Headband 1"), staff/referee entries, or machine-romanized names that may be the same person under a different spelling. Machine-romanized names need review before any use as display names. Full list also in `koc2-no-moveset.json`.


| Name (romanized) | Japanese | Source |
|---|---|---|
| Mask Do Panther III | マスク・ド・パンサーⅢ | machine-pykakasi |
| Mask Do Panther IV | マスク・ド・パンサーⅣ | machine-pykakasi |
| Ebessan | えぼすさん | faq-fuzzy |
| Kuishinbo Kamen | おいしんぼ仮面 | faq-fuzzy |
| Kappa | かっぱ | machine-pykakasi |
| Kuma | くま | machine-pykakasi |
| Hyo | ひょう | machine-pykakasi |
| Iron Blaster | アイアン・ブラスター | machine-pykakasi |
| Azteca Jr. | アステカ・ジュニア | machine-pykakasi |
| Axe Dugan | アックス・ドゥガン | machine-pykakasi |
| Abdul The Danger | アブドル・ザ・デンジャー | machine-pykakasi |
| Andorei Jiruba | アンドレィ・ジルバ | machine-pykakasi |
| Winning Kamemura | ウイニング亀村 | machine-pykakasi |
| Wolf Ban | ウォルフ・バーン | machine-pykakasi |
| Eiji Nakota | エイジ・ナコタ | machine-pykakasi |
| Edward Aifuru | エドワード・アイフル | machine-pykakasi |
| Okami | オオカミ | machine-pykakasi |
| Okkii Okita | オッキー沖田 | machine-pykakasi |
| Kokushimusou w/ Hat | カサ黒師無双 | override |
| Curry Mask | カリー・マスク | machine-pykakasi |
| Carlos Kurauza | カルロス・クラウザー | machine-pykakasi |
| Carlos Houston | カルロス・ヒューストン | machine-pykakasi |
| Keith Raningu | キース・ラーニング | machine-pykakasi |
| Gyarandou Ribera | ギャランドゥー・リベラ | machine-pykakasi |
| Clinton L Johnson | クリントン・Ｌ・ジョンソン | machine-pykakasi |
| Gran Mariposa | グラン・マリポーサ | machine-pykakasi |
| Great Shiba | グレート司馬 | machine-pykakasi |
| Kein Harokku | ケイン・ハーロック | machine-pykakasi |
| Kelly Texan | ケリー・テキサン | machine-pykakasi |
| Kelly Bogey | ケリー・ボギー | machine-pykakasi |
| Centaur Bohemia | ケンタウロ・ボヘミア | machine-pykakasi |
| Golden Hammer | ゴールデンハンマー | machine-pykakasi |
| Saxon Haruki | サクソン春樹 | machine-pykakasi |
| Sam Pop | サム・ポップ | machine-pykakasi |
| Saru | サル | machine-pykakasi |
| The Mysterious Kagura | ザ・ミステリアス・カグラ | machine-pykakasi |
| Jet | ジェット | machine-pykakasi |
| General Bordeaux | ジェネラル・ボルドー | machine-pykakasi |
| Jimmy Milan | ジミー・ミラン | machine-pykakasi |
| Jim Steel | ジム・スティール | machine-pykakasi |
| Giant Roshumofu | ジャイアント・ロシュモフ | machine-pykakasi |
| Jackson Freesia | ジャクソン・フレージア | machine-pykakasi |
| John Peace | ジョン・ピース | machine-pykakasi |
| Star Bison | スター・バイソン | machine-pykakasi |
| Still James | スティル・ジェイムス | machine-pykakasi |
| Small Stamina | スモール・スタミナ | machine-pykakasi |
| Saber | セイバー | machine-pykakasi |
| Tiger Hattori | タイガー服部 | machine-pykakasi |
| Dynamic Kid | ダイナミック・キッド | machine-pykakasi |
| Dan Dadan | ダン・ダダーン | machine-pykakasi |
| Naomichi Marufuji (Chaps version 1) | チャップス丸藤　正道１ | override |
| Naomichi Marufuji (Chaps version 2) | チャップス丸藤　正道２ | override |
| Chota Popobitchi | チョータ・ポポビッチ | machine-pykakasi |
| Cheetah Carl | チーター・カール | machine-pykakasi |
| Hiroyoshi Tenzan (Tsuno Ver.) | ツノ天山　広吉 | override |
| Dick Slender | ディック・スレンダー | machine-pykakasi |
| Delta | デルタ | machine-pykakasi |
| Tommy Bomber | トミー・ボンバー | machine-pykakasi |
| Don Anderson | ドン・アンダーソン | machine-pykakasi |
| Don Logan | ドン・ローガン | machine-pykakasi |
| Night Blaster | ナイト・ブラスター | machine-pykakasi |
| Nixon Stacy | ニクソン・ステイシー | machine-pykakasi |
| Neiman Shonzu | ネイマン・ショーンズ | machine-pykakasi |
| Nemo | ネモ | machine-pykakasi |
| Haiti | ハイチ | machine-pykakasi |
| Hashif Khan w/ Headdress | ハシフ・カーン帽子 | override |
| Harry Texan Jr. | ハリー・テキサンＪｒ． | machine-pykakasi |
| Hank Forest | ハンク・フォレスト | machine-pykakasi |
| Hunter Gojo | ハンター五条 | machine-pykakasi |
| Bat Safari | バット・サファリ | machine-pykakasi |
| Buffalo Lewis | バッファロー・ルイス | machine-pykakasi |
| Kensuke Sasaki w/ Bandana | バンダナ佐々木　健介 | override |
| Bird Mask | バードマスク | machine-pykakasi |
| Victory Musashi | ビクトリー武蔵 | machine-pykakasi |
| Big Bear Wiley | ビッグベア・ワイリー | machine-pykakasi |
| Big The Great Bull | ビッグ・ザ・グレート・ブル | machine-pykakasi |
| Big Stamina | ビッグ・スタミナ | machine-pykakasi |
| Branch Nordic | ブランチ・ノルディック | machine-pykakasi |
| Blitz Von Elric | ブリッツ・フォン・エルリック | machine-pykakasi |
| Brendan Crank | ブレンダン・クランク | machine-pykakasi |
| Brendan Deimos | ブレンダン・ダイモス | machine-pykakasi |
| Blade Hayate | ブレード・ハヤテ | machine-pykakasi |
| Head Stacy | ヘッド・ステイシー | machine-pykakasi |
| Hercules Arebin | ヘラクレス・アレビン | machine-pykakasi |
| Hercules Otsuki | ヘラクレス大月 | machine-pykakasi |
| Beiku Gerhardt | ベイク・ゲルハルト | machine-pykakasi |
| Baby Bad Edge | ベイビー・バッドエッジ | machine-pykakasi |
| Bemu Sturm | ベーム・シュトゥルム | machine-pykakasi |
| Hornet Ghost | ホーネット・ゴースト | machine-pykakasi |
| Boss Dokken | ボス・ドッケン | machine-pykakasi |
| Bon Cry | ボーン・クライ | machine-pykakasi |
| Paul Savannah | ポール・サバンナ | machine-pykakasi |
| Mike Anto | マイク・アント | machine-pykakasi |
| Mike Allman | マイク・オールマン | machine-pykakasi |
| Mike Bear | マイク・ベアー | machine-pykakasi |
| Mascara Eagle | マスカラ・イーグル | machine-pykakasi |
| Mascara Eagle Jr. | マスカラ・イーグルＪｒ． | machine-pykakasi |
| Mascara Condor | マスカラ・コンドル | machine-pykakasi |
| Mask Do Panther | マスク・ド・パンサー | machine-pykakasi |
| Master Togo | マスター・トーゴー | machine-pykakasi |
| Muscle Monster | マッスル・モンスター | machine-pykakasi |
| Mad Tiger | マッド・タイガー | machine-pykakasi |
| Micro Propolis | ミクロ・プロポリス | machine-pykakasi |
| Mister Feiku | ミスターフェイク | machine-pykakasi |
| Mystery Man | ミステリーマン | machine-pykakasi |
| Muta Head Cover (Grey) | ムタグレーズキン | override |
| Muta Head Cover (Spider) | ムタスパイダーズキン | override |
| Muta Head Cover | ムタズキン | override |
| Muta Head Cover (Skull) | ムタドクロズキン | override |
| Muta Head Cover (Mecha) | ムタメカズキン | override |
| Muhanmado Dari | ムハンマド・ダリ | machine-pykakasi |
| Ryan Stacy | ライアン・ステイシー | machine-pykakasi |
| Lion | ライオン | machine-pykakasi |
| Rider Mask | ライダーマスク | machine-pykakasi |
| Randoru Robiikofu | ランドル・ロビィコフ | machine-pykakasi |
| Ranmaru | ランマル | machine-pykakasi |
| Rikarudo Marona | リカルド・マローナ | machine-pykakasi |
| Rick Saijo | リック　西城 | machine-pykakasi |
| Rugaru Robuhankin | ルガール・ロブハンキン | machine-pykakasi |
| Reomondo Spiky | レオモンド・スパイキー | machine-pykakasi |
| Red Shoes Umino | レッドシューズ海野 | machine-pykakasi |
| Red Devil Pasuka | レッドデビル・パスカ | machine-pykakasi |
| Rebin Gasshu | レビン・ガッシュ | machine-pykakasi |
| Russian Emperor Pyotr | ロシアンエンペラー・ピョートル | machine-pykakasi |
| Ronaldo Tobaru | ロナウド・トバル | machine-pykakasi |
| Wild Phantom | ワイルド・ファントム | machine-pykakasi |
| Warusa KYOTO | ワルサーＫＹＯＴＯ | machine-pykakasi |
| Vaiteingu Python | ヴァイティング・パイソン | machine-pykakasi |
| Voice Stacy | ヴォイス・ステイシー | machine-pykakasi |
| Gezan Tappi | 下山　龍飛 | machine-pykakasi |
| Wataru Inoue Mask | 井上　亘マスク | override |
| Satoshi Kojima (w/ Mask) | 仮面小島　聡 | override |
| Nakada Ryu | 仲田　龍 | machine-pykakasi |
| Aizu Yoshiyuki | 会津　義幸 | machine-pykakasi |
| Sasaki Yusei | 佐々木　有生 | machine-pykakasi |
| Sagaku Masayuki | 佐岳　雅之 | machine-pykakasi |
| Sagawa Satoshi | 佐川　哲 | machine-pykakasi |
| Samurai | 侍 | machine-pykakasi |
| Kuranaka Takehiro | 倉仲　武博 | machine-pykakasi |
| Koha Mei | 冴刃　明 | machine-pykakasi |
| Wada Kyohei | 和田　京平 | machine-pykakasi |
| Kunioku Kikimakoto | 國奥　麒樹真 | machine-pykakasi |
| Otsubo Kazuki | 大坪　一樹 | machine-pykakasi |
| Female Wrestler | 女子レスラー | override |
| Alien | 宇宙人 | override |
| Ando Shoni | 安藤　障二 | machine-pykakasi |
| Takarasaka Taishi | 宝坂　大志 | machine-pykakasi |
| Murota Tetsuhiko | 室田　鉄彦 | machine-pykakasi |
| Liger (Anti-Heavyweight Ver.) | 対ヘビー級用ライガー | override |
| Kenta Kobashi | 小橋　健太 | faq-full |
| Keiichiro Yamamiya | 山宮　恵一郎 | override |
| Boshi Curry Mask | 帽子カリー・マスク | machine-pykakasi |
| Nobukazu Hirai | 平井　伸和 | faq-full |
| Junji Hirata | 平田　淳嗣 | faq-full |
| Soichi Hiroto | 廣戸　聡一 | override |
| Atogetsu Masashige | 後月　正成 | machine-pykakasi |
| Doran Otowa | 怒乱　音羽 | machine-pykakasi |
| Gureitokosamurai | 愚零斗孤士 | machine-pykakasi |
| Gureitokosamurai Zukin | 愚零斗孤士ズキン | machine-pykakasi |
| Akita Kozo | 明田　幸三 | machine-pykakasi |
| Akatsuki | 暁 | machine-pykakasi |
| Kihara Bunjin | 木原　文人 | machine-pykakasi |
| Matsuki Mitsujiro | 松木　光次郎 | machine-pykakasi |
| Kashiwada Kazuki | 柏田　一樹 | machine-pykakasi |
| Sakuragi "Jet" Tabibito | 桜木“ジェット”旅人 | override |
| Nashida Hidekichi | 梨田　秀吉 | machine-pykakasi |
| Kajii Naohisa | 梶井　直久 | machine-pykakasi |
| Kajiwara Take | 梶原　丈 | machine-pykakasi |
| Kajita Mitsuru | 梶田　ミツル | machine-pykakasi |
| Kajita Masayuki | 梶田　政之 | machine-pykakasi |
| Kusuda Masami | 楠田　政美 | machine-pykakasi |
| Sakaki Shigoakira | 榊　四五朗 | machine-pykakasi |
| Hirotaka Yokoi | 横井　宏考 | faq-family |
| Shinya Hashimoto w/ Headband 1 | 橋本　真也ハチマキ１ | override |
| Shinya Hashimoto w/ Headband 2 | 橋本　真也ハチマキ２ | override |
| Okita Katsushi | 沖田　勝志 | machine-pykakasi |
| Kawayama Ryuji | 河山　龍次 | machine-pykakasi |
| Kawamoto Nobuhiro | 河本　信宏 | machine-pykakasi |
| Shibuya Shushin | 渋谷　修身 | machine-pykakasi |
| Hino Masaru | 火野　まさる | machine-pykakasi |
| Jyushin Thunder Liger Ver 2 | 獣神サンダー・ライガーＶｅｒ２ | faq-fuzzy |
| Tanaka Shuwa | 田中　秀和 | machine-pykakasi |
| Tayama Masao | 田山　正雄 | machine-pykakasi |
| Shironi | 白鬼 | machine-pykakasi |
| Sanada Nobuhisa | 真田　伸久 | machine-pykakasi |
| Yabuki Kosei | 矢吹　光世 | machine-pykakasi |
| Ishihara Fuyui | 石原　冬威 | machine-pykakasi |
| Kanzaki Hitoshimizu | 神崎　仁水 | machine-pykakasi |
| Karateka | 空手家 | machine-pykakasi |
| Funaki Masakatsu | 船木　誠勝 | machine-pykakasi |
| Kikuta Sanae | 菊田　早苗 | machine-pykakasi |
| Tatsumi Fujinami | 藤波　辰巳 | faq-full |
| Nishinaga Shuichi | 西永　秀一 | machine-pykakasi |
| Mizuki Mitsuru | 観月　みつる | machine-pykakasi |
| Mizuki Keizo | 観月　慶三 | machine-pykakasi |
| Kengo | 謙吾 | machine-pykakasi |
| Toyoda Mitsuru | 豊田　みつる | machine-pykakasi |
| Yuki Kondo | 近藤　有己 | override |
| Gono Akihiro | 郷野　聡寛 | machine-pykakasi |
| Akira Nogami | 野上　彰 | faq-full |
| Nogawa Yuya | 野川　裕也 | machine-pykakasi |
| Kinjo Hisashi | 金城　久志 | machine-pykakasi |
| Minoru Suzuki | 鈴木　みのる | faq-full |
| Abe Shinsuke | 阿部　真輔 | machine-pykakasi |
| Takahashi Yoshio | 高橋　義生 | machine-pykakasi |
| Makai Mask 4 | 魔界４号 | override |
| Makai Mask 5 | 魔界５号 | override |
| Kurobikari | 黒光 | machine-pykakasi |
| G.O. Bright | Ｇ・Ｏ＝ブライト | override |
| ISAMI | ＩＳＡＭＩ | machine-pykakasi |
| IZU | ＩＺＵ | faq-full |
| Mr. Ashiya | Ｍｒ．芦屋 | machine-pykakasi |
| S Dolphin | Ｓ・ドルフィン | machine-pykakasi |
| S S Machine | Ｓ・Ｓ・マシン | machine-pykakasi |
| WAKA Yukiguni | ＷＡＫＡゆきぐに | machine-pykakasi |
| ZYMA | ＺＹＭＡ | machine-pykakasi |

## Variation capacity (clip-linked variants per wrestler)

Own clip-linked variants = the wrestler's own VPW2/No Mercy moves with real clips. Pooled available = clip-linked pooled moves that pass this wrestler's style/weight gates. Used = clip-linked moves taken from the pool into this moveset.


| Wrestler | Own clip variants | Pooled clip variants available | Clip-linked fill used |
|---|---|---|---|
| #2 Trainee | 0 | 1751 | 73 |
| #3 Trainee | 0 | 1751 | 73 |
| #4 Trainee | 0 | 1751 | 73 |
| AKIRA | 0 | 1751 | 89 |
| Abdullah The Butcher | 89 | 1714 | 107 |
| Akira Taue | 96 | 1714 | 52 |
| Akitoshi Saito | 0 | 1751 | 95 |
| Amigo Inamura | 96 | 1751 | 107 |
| Andy The Gigant | 88 | 1714 | 104 |
| Arashi | 0 | 1714 | 84 |
| Asuka Matsunaga | 89 | 1751 | 97 |
| Azteca Dragoon | 117 | 1751 | 97 |
| Big John Tenta | 0 | 1714 | 101 |
| Black Cat | 0 | 1751 | 98 |
| Black Tiger | 0 | 1751 | 91 |
| Blue Wolf | 0 | 1751 | 107 |
| Bo Lassen | 46 | 1728 | 132 |
| Bomber Tsukamoto | 92 | 1714 | 104 |
| Buchanan | 0 | 1714 | 95 |
| C.W. Anderson | 0 | 1751 | 93 |
| Caesar Masakado | 114 | 1751 | 100 |
| Cassandra Galilei | 64 | 1714 | 113 |
| Cassandra Onizuka | 95 | 1751 | 103 |
| D-Lo Brown | 0 | 1714 | 94 |
| Daddy Fang Jr | 92 | 1751 | 111 |
| Daisuke Ikeda | 99 | 1751 | 48 |
| Dr. Jr. | 101 | 1751 | 100 |
| Eison Inoshita | 49 | 1728 | 127 |
| El Masquerade | 98 | 1751 | 102 |
| El Samurai | 106 | 1751 | 49 |
| Fugo 2 Yumeji | 0 | 1751 | 96 |
| Fuyuki Takahashi | 0 | 1751 | 99 |
| Gary Albright | 91 | 1714 | 106 |
| Gedo | 107 | 1751 | 51 |
| Genichiro Tenryu | 99 | 1714 | 50 |
| George Hines | 0 | 1751 | 93 |
| Giant Baba | 90 | 1714 | 110 |
| Giant Kimala | 91 | 1714 | 106 |
| Gigantes | 0 | 1714 | 95 |
| Gordon Cry | 56 | 1728 | 124 |
| Great Muta | 101 | 1751 | 58 |
| Gurjan Tamwell | 47 | 1714 | 131 |
| Haruka Eigen | 0 | 1751 | 111 |
| Harumichi Fubuki | 98 | 1714 | 98 |
| Hashif Khan | 0 | 1714 | 89 |
| Hayate | 110 | 1751 | 103 |
| Hideki Hosaka | 0 | 1751 | 91 |
| Hiro Saito | 102 | 1751 | 56 |
| Hirooki Goto | 0 | 1751 | 99 |
| Hiroshi Hase | 103 | 1751 | 54 |
| Hiroshi Nagao | 0 | 1751 | 104 |
| Hiroshi Tanahashi | 0 | 1751 | 82 |
| Hirotaka Yokoi | 0 | 1751 | 90 |
| Hiroyoshi Tenzan | 100 | 1714 | 47 |
| Issei Shintani | 108 | 1751 | 104 |
| Jado | 97 | 1751 | 50 |
| Jamal | 0 | 1714 | 88 |
| Johnny Ace | 103 | 1714 | 97 |
| Johnny Smith | 101 | 1751 | 101 |
| Joko Wada | 0 | 1751 | 104 |
| Josh Barnett | 0 | 1714 | 99 |
| Jun Akiyama | 104 | 1751 | 50 |
| Jun Izumida | 96 | 1714 | 54 |
| Jun Kasai | 0 | 1751 | 93 |
| Jushin Thunder Liger | 107 | 1751 | 49 |
| KAZ Hayashi | 0 | 1751 | 85 |
| KENTA | 0 | 1751 | 79 |
| Kaiser | 0 | 1751 | 83 |
| Kantaro Hoshino | 0 | 1751 | 113 |
| Katsuhiko Nakajima | 0 | 1728 | 96 |
| Katsushi Takemura | 0 | 1751 | 87 |
| Katsuyori Shibata | 0 | 1728 | 88 |
| Kazuhiko Ogasa | 0 | 1751 | 113 |
| Kazunari Murakami | 0 | 1751 | 108 |
| Kazunari Sasakiba | 51 | 1728 | 128 |
| Kazuo Yamazaki | 97 | 1751 | 63 |
| Kazushi Miyamoto | 0 | 1751 | 82 |
| Keiji Mutoh | 99 | 1751 | 59 |
| Kendo Kashin | 101 | 1751 | 58 |
| Kengo Kimura | 0 | 1751 | 103 |
| Kensuke Sasaki | 94 | 1751 | 52 |
| Kenta Kobashi | 102 | 1714 | 50 |
| Kentaro Shiga | 102 | 1751 | 57 |
| King Adamo | 0 | 1714 | 100 |
| King Joe | 0 | 1714 | 84 |
| King Kong Freddie | 96 | 1714 | 99 |
| Kiyoshi Tamura | 52 | 1728 | 81 |
| Kohei Sato | 0 | 1728 | 83 |
| Koji Kanemoto | 111 | 1751 | 49 |
| Kokushi Muso | 0 | 1751 | 86 |
| Kotaro Suzuki | 0 | 1751 | 77 |
| Kotetsu Yamamoto | 0 | 1751 | 109 |
| Kuniaki Kobayashi | 0 | 1751 | 105 |
| Kuroge Wagyuta | 0 | 1751 | 86 |
| Low Ki | 0 | 1751 | 85 |
| MICHI Takamoku | 115 | 1751 | 98 |
| Makai #1 | 0 | 1714 | 94 |
| Makai #2 | 0 | 1751 | 100 |
| Makoto Hashi | 0 | 1751 | 91 |
| Manabu Nakanishi | 94 | 1714 | 52 |
| Masa Saito | 0 | 1751 | 106 |
| Masahiro Chono | 92 | 1751 | 57 |
| Masahito Kakihara | 97 | 1751 | 59 |
| Masakatsu Funaki | 51 | 1728 | 122 |
| Masanobu Fuchi | 0 | 1751 | 104 |
| Masao Inoue | 0 | 1751 | 88 |
| Masashi Aoyagi | 0 | 1728 | 87 |
| Masato Tanaka | 99 | 1751 | 51 |
| Masayuki Kono | 0 | 1751 | 105 |
| Masayuki Naruse | 0 | 1728 | 98 |
| Michiyoshi Ohara | 0 | 1751 | 97 |
| Mighty Inoue | 0 | 1751 | 94 |
| Mike Barton | 100 | 1714 | 52 |
| Mike Cairns | 49 | 1728 | 128 |
| Mini Dragoon | 114 | 1751 | 100 |
| Minoru Suzuki | 49 | 1728 | 124 |
| Minoru Tanaka | 101 | 1751 | 59 |
| Mitsu Hirai Jr. | 0 | 1751 | 94 |
| Mitsuharu Misawa | 101 | 1751 | 48 |
| Mitsuo Momota | 0 | 1751 | 99 |
| Mitsuya Nagai | 0 | 1728 | 92 |
| Mixer Kajiro | 101 | 1751 | 100 |
| Mohammed Yone | 0 | 1751 | 88 |
| Muran Nanba | 108 | 1751 | 105 |
| Nakamichi Oyama | 50 | 1728 | 128 |
| Naofumi Yamamoto | 0 | 1751 | 102 |
| Naohiro Hoshikawa | 0 | 1751 | 101 |
| Naomichi Marufuji | 0 | 1751 | 84 |
| Narumi Saito | 51 | 1728 | 128 |
| Ninja Tasuke | 112 | 1751 | 100 |
| Nixon Bracey | 48 | 1728 | 128 |
| Nobuhiro Takama | 54 | 1728 | 127 |
| Nobutaka Araya | 0 | 1751 | 98 |
| Norio Honaga | 0 | 1751 | 100 |
| Osamu Kido | 0 | 1751 | 118 |
| Osamu Nishimura | 0 | 1751 | 93 |
| Power Warrior | 0 | 1751 | 104 |
| Professor Kill | 97 | 1714 | 98 |
| Python TOKIO | 110 | 1751 | 102 |
| Richard Slinger | 0 | 1751 | 85 |
| Riki Choshu | 91 | 1751 | 56 |
| Rugger Mennai | 49 | 1728 | 129 |
| Rusher Kimura | 0 | 1714 | 111 |
| Ryoji Sai | 0 | 1728 | 98 |
| Ryuji Hijikata | 0 | 1728 | 96 |
| Ryushi Yanagi | 0 | 1728 | 100 |
| Ryusuke Taguchi | 0 | 1751 | 100 |
| SHOGUN | 0 | 1714 | 90 |
| Satoru Asako | 0 | 1751 | 92 |
| Satoshi Kojima | 97 | 1751 | 50 |
| Scorpio | 0 | 1751 | 88 |
| Scott Norton | 96 | 1714 | 56 |
| Seiji Sakaguchi | 0 | 1714 | 111 |
| Seira Schmidt | 50 | 1728 | 129 |
| Shigeo Okumura | 0 | 1751 | 92 |
| Shinjiro Otani | 102 | 1751 | 56 |
| Shinsuke Nakamura | 0 | 1751 | 97 |
| Shinya Hashimoto | 103 | 1714 | 50 |
| Shinya Makabe | 0 | 1751 | 88 |
| Shiro Koshinaka | 98 | 1751 | 51 |
| Space Elwin | 101 | 1751 | 100 |
| Stan Hansen | 91 | 1714 | 102 |
| Steve Corino | 0 | 1751 | 97 |
| Super Strong Machine | 0 | 1751 | 96 |
| Tadao Yasuda | 89 | 1714 | 61 |
| Taichi Ishikari | 0 | 1751 | 95 |
| Taiyo Kea | 104 | 1751 | 50 |
| Takao Omori | 98 | 1714 | 54 |
| Takashi Iizuka | 0 | 1751 | 94 |
| Takashi Sugiura | 0 | 1751 | 82 |
| Takashi Uwano | 0 | 1751 | 95 |
| Takeshi Morishima | 0 | 1714 | 95 |
| Takeshi Rikio | 0 | 1714 | 85 |
| Takuma Sano | 0 | 1728 | 80 |
| Tamon Honda | 0 | 1751 | 93 |
| Tatsuhito Takaiwa | 100 | 1751 | 50 |
| Tatsumi Fujinami | 99 | 1751 | 55 |
| Tatsutoshi Goto | 0 | 1751 | 105 |
| Teddy Barry | 96 | 1714 | 101 |
| Teddy Fang | 95 | 1751 | 106 |
| Terushige Kawabata | 0 | 1751 | 88 |
| The Gladiator | 105 | 1714 | 59 |
| The Jackal | 112 | 1751 | 106 |
| The Predator | 0 | 1714 | 87 |
| Tom Howard | 0 | 1751 | 81 |
| Tomoaki Honma | 0 | 1751 | 93 |
| Tomohiro Ishii | 0 | 1751 | 86 |
| Tomoki Spike | 0 | 1751 | 70 |
| Toru Yano | 0 | 1751 | 102 |
| Toshiaki Kawada | 100 | 1751 | 54 |
| Trainee | 0 | 1751 | 71 |
| Tsunehiko Takanaka | 52 | 1728 | 128 |
| Tsuyoshi Kikuchi | 0 | 1751 | 95 |
| Tsuyoshi Niota | 102 | 1751 | 98 |
| Vader | 97 | 1714 | 101 |
| Vansack Acid | 0 | 1751 | 86 |
| Wataru Inoue | 0 | 1751 | 97 |
| Wataru Sakata | 0 | 1728 | 84 |
| Wolf Man | 55 | 1728 | 126 |
| Yamakasa Z Shinsuke | 0 | 1751 | 101 |
| Yoshihiro Takayama | 92 | 1714 | 54 |
| Yoshihito Sasaki | 0 | 1751 | 97 |
| Yoshiki Takahashi | 51 | 1728 | 123 |
| Yoshinari Ogawa | 100 | 1751 | 51 |
| Yoshinobu Kanemaru | 0 | 1751 | 82 |
| Yoshiyuki Tsujihara | 83 | 1751 | 97 |
| Yuji Nagata | 99 | 1751 | 53 |
| Yushi Ishizuka | 91 | 1751 | 108 |
| Yutaka Yoshie | 0 | 1714 | 91 |

## Pooled library

- Total pooled entries: **13447**

- VPW2: **973** entries (10180 donor instances across 98 wrestlers)

- KoC2: **2933** entries (of 3,022 in rosterdb; 89 placeholders excluded: Do Nothing / Get Up; 762 in no variant's moveset — situation from the name only)

- No Mercy: **1255** entries (7 system + 364 placeholder excluded)

- 2K26: **8269** named (ID, name) pairs (3841 usable as generic wrestling fill, 249 as generic taunt fill; the rest are system/person-specific/match-type entries, library-only)

- KoC Red / WK2 guides: **17** entries

- Taunt fill: **405** generic taunt entries usable as fill; **180** person-named / placeholder taunts ("Kobashi", "Austin", "Taunt 042") barred from fill — another wrestler's signature taunt never fills someone else's slots

- Mars naming: **3736** display names changed from the original (**2684** source-game prefixed on cross-game collisions, **1655** numbered within a game — the two overlap: a name can be both prefixed and numbered, e.g. "VPW2 Elbow 2"). Global uniqueness asserted: no two display names alike, no two library_ids alike.

- PR #165 cross-check: PR #165 landed 1,515 distinct moves (560 VPW2 + 955 KoC2) from the side-by-side scope. This pool covers the same scope plus the full 98-wrestler VPW2 set, all 155 KoC2 wrestlers, No Mercy, and 2K26 — so its VPW2/KoC2 counts are larger by design (variants split by animation/category, all wrestlers included). The PR #165 subset is contained in this pool's sources (same M1 + rosterdb data); no separate PR #165 file was needed as a source.


## Verification

- All checks passed for all 209 files: JSON valid; display names unique within each file; library_ids unique; slots unique, in 0–357, and in the fillable set; every slotted move_id resolves; slots_assigned and slots_clip_linked recompute correctly; assigned_moves_36 resolves (≤36); every move is either slotted or listed in unslotted with a reason; no TBD display names; every move cites source game + source file.


## Open issues

- 2K26 combat values (AttackData.jsfb) are still open — 2K26 fill moves carry null-with-reason combat, per SPEC §5 G1.

- 2K26 clip linkage (SPEC §5 G4): see the linkage note in the phase-2 section of WORKLOG.md.

- KoC2 alternate variants (variants with different movesets, counted in the KoC2 reconciliation table above) are not built yet — variant 0 only. The pool already carries all-variant category evidence, so variant movesets can be built from the same pool.

- Fire Pro contributes data only and has no local extraction yet (SPEC §5 G8) — not in this pool.

- No Mercy moves in this pool come from the K1 by-category move list (no per-wrestler No Mercy movesets were in scope); they are pooled fill only, never "own" moves.

- KoC2 intros / post-match taunts are library entries (role intro) with no 2K26 slot: entrance slots 299–307 are left empty per the fill rules.

- The slot→situation map is data-inferred (SPEC §5 G2). If the Create-A-Moveset UI files land, re-derive SLOT_RANGES and re-run — the pipeline is deterministic, so a re-run rebuilds everything.

