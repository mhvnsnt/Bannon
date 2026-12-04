# HUNT — every character still missing a real model, with where to find or make one

**Lane:** bannon-model-count · **Count snapshot:** 2026-11-21 ~17:35 EST (web-upgrade `87b5a42a`) ·
**Hunt completed:** 2026-11-21 ~18:45 EST · **Sources:** `COUNT.md` + batches A/B/C/D1/D2
(`hunt-A-wrestlers.md`, `hunt-B-celebs.md`, `hunt-C-originals.md`, `hunt-D1-originals.md`,
`hunt-D2-originals.md` in this workdir). Nothing bought. No model invented.

## The headline (Mars's order, ~17:13 + ~17:20)

**93 characters have real models on web-upgrade; 25 more are in open PRs (118 once merged).
72 characters still only have procedural 3JS models.** This file is the plan for all 72, by name.

### Hunt scoreboard — all 72 missing characters

| Route | Count | What it means |
|---|---|---|
| **FIND — file in hand or verified-live download** | **27** | A real model exists and is reachable now (mod link, KoC2 GLB, VPW2 in repo, or an existing in-game model that only needs a variant). |
| **FIND — with build/assembly work owed** | **3** | Source confirmed present but a job is owed first (VPW2 assembly, KoC2 build, Discord follow-up). |
| **FIND — thin (MAKE is the practical route)** | **5** | A proposed match exists but no file; the KoC2 decoder is the only FIND path. |
| **MAKE** | **29** | No source exists. Build it (donor-blend / Daz / Tripo3D). Every one has a named donor + a placeholder. |
| **BLOCKED — Mars's ruling needed before any hunt** | **7** | Do NOT hunt until he rules. |
| **No model needed** | **1** | Training Dummy. |
| **TOTAL** | **72** | |

**Bottom line: 30 of the 72 have a real FIND path. 29 need a build. 7 wait on Mars. 1 needs nothing.**

### Global caveats (read before acting on any row)

1. **Stock is NOT in hand for anyone.** Batch A verified: the stock audit's own doc says ALL 43 stock
   charIds are NOT-LOCATED — no `.mcd` is in any catalog held. "Stock pull" in COUNT.md meant roster
   coverage only, not a file. The mod routes below are the fastest real path; stock is the later
   upgrade via FitGirl Tier 4 CAKs.
2. **KoC2 proportion defect — FIXED 2026-11-21 ~18:44.** The small-head/squash Mars flagged on Nakamura
   (~18:09) was a render-driver bug (`face_height()` counted ~0.55 units of neck stub as head), NOT a
   model defect — all 155 KoC2 GLBs were affected, all fixed by the same change (Nakamura face scale
   0.663 → 0.781). The A/D1/D2 "don't wire KoC2 GLBs until the audit lands" caution is now RESOLVED at
   the render level; still verify proportions on wiring, but the GLB geometry was never the problem.
   (Batch A's eye-check of the defect on Kawada/Gedo renders was made on the pre-fix renders.)
3. **481 book matches are PROPOSED, not Mars-confirmed.** Every D1/D2 FIND-first route depends on Mars
   confirming the match (style vs nationality — esp. Nakamura→Raja, Brody→Grit, Hayabusa→Fuego,
   Nakajima→Shaolin, Nakanishi→Great White North). Until he confirms, MAKE stays the fallback.
4. **Tripo3D access is a PENDING question for Mars** — flagged on every MAKE route that needs it, never
   assumed. Daz Genesis: Mars HAS access — usable now.
5. **Placeholders are FALLBACK ONLY, clearly labeled NOT canon.** All picks are from the 93 wired models.

---

## Batch A — real wrestlers (12) — ALL 12 have a FIND path

| Character | Real person | Route | Source | Confidence | Next step |
|---|---|---|---|---|---|
| CRUX | Christian | FIND | JOEMASHUPS 2K22 mod, Drive link VERIFIED ALIVE | HIGH | Pull into pwm-free/ + conversion queue |
| VINCE_M | Vince McMahon | FIND | THREE 2K26 mods by Jeb; '98 Drive VERIFIED ALIVE | HIGH | Pull '98; '98 Suit as 2nd attire |
| CAPTAIN_UNITY | D'Lo Brown | FIND | 2K25 3-attire mod, Drive VERIFIED ALIVE; **NEW: D'Lo IS in 2K26 stock (char 1328)** | HIGH | Pull the 2K25 file |
| X_KID | X-Pac | FIND | 4 live mods under "Syxx" (prior lane's "dead" verdict was wrong — it covered only the 6-pack) | HIGH | Download-test Syxx 2K25 first, then X PAC 2022 |
| AGENT_CANUCK | Gedo | FIND | KoC2 GLB on disk (291 KB, 55 joints, valid) + Dimma 2K19 mod, Drive VERIFIED ALIVE | HIGH | Pull the Dimma mod; KoC2 GLB after proportion check |
| MACHINE_TIGER | Toshiaki Kawada | FIND | KoC2 GLB + VPW2 assembled OBJ in repo (only one of the four with one) + Dimma 2K19 mod, Drive VERIFIED ALIVE | HIGH | Pull the Dimma mod; VPW2 OBJ as 2nd source |
| ASS_MAN_BILLY | Billy Gunn | FIND | Grix 2K19 AEW mod, MediaFire HTTP 200 (download untested). 2K22 mod CONFIRMED dead — don't re-chase | Medium-high | Download-test the Grix file |
| COLD_FROST | Hiroshi Hase | FIND | KoC2 GLB in hand + textured version. No 2K mod exists | Medium-high | Wire `hiroshi-hase.glb` (textured) after proportion check |
| GRIXF | Jinsei Shinzaki | FIND | 2K19 "Hakushi" mod (Mega, untested) + VPW2 parts | Medium-high | Download-test the Mega file; VPW2 assembly is backup |
| THE_PHOENIX | Rey Fenix | FIND (gated) | Stock blocked (Tier 4). NO PWM mod. JOEMASHUPS + Dabas made 2K25 Fenix mods — Discord/Linktree-distributed | Medium | Browser/Discord-capable lane for the JOEMASHUPS 2K25 mod |
| CHAINMAIL | Atsushi Onita | FIND (assembly owed) | VPW2 parts in repo but NOT assembled (not among the 7 assembled OBJs). No 2K mod anywhere | Medium | VPW2 assembly job (arcade side owns it) |
| CHIEF_RED_CLOUD | Eiji Nakota | FIND (build owed) | KoC2 presence VERIFIED (in the 363-entry roster) but no GLB built — not in the 209, so the lane never built him. No 2K mod | Medium | Hand Nakota's KoC2 ID lookup + GLB build to the KoC2 lane |

**No placeholders needed for 11 of 12** (Nakota is the only one with no file in hand yet, and his source
is confirmed present in KoC2).

### Download-ready links (verified alive 2026-11-21 — Drive titles returned, no deleted markers)

| Character | File | Link |
|---|---|---|
| Christian | Christian Cage 2K22 By JOEMASHUPS.rar | https://drive.google.com/file/d/1tSQpYj9fNhDQoxD3DBOHu1yRCedp-Ews/view |
| Christian (alt) | Christian Cage by Kakalvin.rar | https://drive.google.com/file/d/15S2Em-17HyF4hSVOsr9OjieOabyQqvv7/view |
| Vince '98 | Vince McMahon 1998 tank top.zip | https://drive.google.com/file/d/18EnoK9-1iIWwazFJZieLWz0bwEzaqkrI/view |
| D'Lo | D'lo Brown Attires.zip (3 attires) | https://drive.google.com/file/d/1VrAsWCDzODDyXm6CvNq0mjZJIwL4zRxq/view |
| Kawada | toshiaki_kawada_-_Dimma.rar | https://drive.google.com/file/d/1UNvPBsCiCP1J90kLYFOWwZXx5NUdOycB/view |
| Gedo | gedo - dimma.rar | https://drive.google.com/file/d/1h-q1ANwYfCL_U4W245Zk3cdOPTw-D6y0/view |

### Needs a download test (link exists, liveness untested)

- Billy Gunn Grix 2K19 — MediaFire page HTTP 200: https://www.mediafire.com/file/r4dfgvulamxhe1m/Billy_Gunn_-_Bannock.rar/file
- X-Pac "X PAC 2022" 2K22 — Drive folder: https://drive.google.com/drive/folders/1Dr1Qq4saSpG6Z-WiVspnKy0w0XOSIc3l
- X-Pac Syxx 2K25 / Syxx Pac 2K19 / 1-2-3 Kid '94 — Mega single files (tokens in `hunt-A-wrestlers.md` §4)
- Vince '98 Suit / 1980s Announcer — Mega single files (tokens in §5)
- Shinzaki Hakushi 2K19 — Mega single file (§9): https://mega.nz/file/2CAmFbTa#ad-jTn2y1Acnz9a2Qwu0opbpDaKz-Wquu333cwj-XUA

### Needs a browser/Discord-capable lane

- JOEMASHUPS 2K25 Rey Fenix mod — via https://linktr.ee/JoeMashups / Discovery Discord (credited at https://pastebin.com/qSiCAccB)
- Dabas 2K25 Rey Fenix mod — Patreon; check free availability, do NOT pay
- Discovery 2K25 Christian Cage mod (Patreon/Discord) — backup only; the 2K22 JOEMASHUPS mod is already reachable

### Corrections batch A made to prior lanes

1. **D'Lo Brown IS in 2K26 stock** (char 1328 `DLO_BROWN`, moveset + titantron) — COUNT.md's stock check
   answered: yes, but `.mcd` not located.
2. **Gedo / Hase / Kawada are NOT undecodable anymore** — rigged KoC2 GLBs exist (55 joints, verified valid).
3. **The "No Mercy model IN REPO" for D'Lo is unproven at part level** — no D'Lo label in the mesh-pool
   index; parts unidentified among 2,421 unlabeled entries. Treat as "parts present, unidentified,"
   not a usable model. (Moot now given the 2K25 mod.)
4. **X-Pac has live mods after all** — the prior lane's "dead" verdict covered only the 6-pack.
5. **Billy Gunn's 2K22 mod is confirmed dead** (Mega JSON re-verified: folders only, 0 files) — but the
   Grix 2K19 AEW mod is a live lead.

---

## Batch B — celebrities (7) — 2 FIND, 5 MAKE

| Character | Real person | Route | Source / donor | Placeholder (NOT canon) |
|---|---|---|---|---|
| TRUMP | Donald Trump | **FIND** | "The Presidential Pack" by roguegiant, gta5-mods.com, 26.7 MB, 23,000+ downloads, LIVE: https://www.gta5-mods.com/player/the-presidential-pack | — |
| RIHANNA | Rihanna | **FIND** | Free Sketchfab models — best is Hora Timer's low-poly game model (CC BY-NC, 12.1k tris): https://sketchfab.com/3d-models/rihanna-model-305c7cc430f044189674b18baae763dd; plus taylorchavez CC-BY sculpt + lewyluvv headsculpt | — |
| ASAP_ROCKY | ASAP Rocky | MAKE | Only a Franklin retexture ("Asap Rocky Bomber" on gta5-mods) + a Discord-gated full ped by chunkyyaboi. No extractable model | — |
| PUSHA_T | Pusha T | MAKE | Fresh search 2026-11-21: nothing anywhere, confirming the earlier "no model anywhere" finding | — |
| LIL_KEED | Lil Keed | MAKE | Fresh search 2026-11-21: nothing anywhere | — |
| BEATKING | BeatKing | MAKE | Fresh search 2026-11-21: nothing anywhere | — |
| YOUNG_THUG | Young Thug | MAKE | Weak leads only: a 2023 GTA SA skin + an unverified AI "Young Thug" model on Meshy.ai + server-locked FiveM peds | — |

MAKE routes for the 5: Tripo3D from reference (access pending) or Daz Genesis + face work. Full detail
+ per-character placeholders in `hunt-B-celebs.md`.

---

## Batch C — roster originals (11) — all MAKE, with same-person/style donors

| Character | Book identity | MAKE route (donor) | Placeholder (NOT canon) |
|---|---|---|---|
| MARQUIS | Marquis Whitacre, "The Broken Architect" — ring identities Bannon / Maime / Solaris Justice | Build from the BANNON model (same person family); ideal version is Tripo3D from Mars's own likeness (his call) | BANNON |
| KARMA | Tyneshia Hall | Build from QUEEN_TYNESHIA's already-wired model (same person) | QUEEN_TYNESHIA |
| SOLARIS_JUSTICE | Marquis's justice identity | Palette/attire build off BANNON, not a new model | BANNON |
| MDICKIE_LEGEND | MDickie-style legend | Build in MDickie style from the MDICKIE model already in the game | MDICKIE |
| RED_CLOUD | (book original; 481 link: Eiji Nakota) | KoC2 route now possible (Nakota confirmed in KoC2 roster — see Batch A, Chief Red Cloud) or Tripo3D/Daz | — |
| CIERRA | (no book description found) | MAKE from scratch — needs Mars's look direction | — |
| NEXUS_PRIME | (no book description found) | MAKE from scratch — needs Mars's look direction | — |
| BRISK_CJ | (no book description found) | MAKE from scratch — needs Mars's look direction | — |
| BLUE_P6 | (no book description found) | MAKE from scratch — needs Mars's look direction | — |
| CASSIAN_THORNE | "The Golden Ratio" (no book description found) | MAKE from scratch — needs Mars's look direction | — |
| TRAINING_DUMMY | — | **No model needed** | — |

Full detail + per-character placeholders in `hunt-C-originals.md`.

---

## Batch D1 — book-original moveset characters (18) — 2 FIND, 7 low-poly sources, 9 pure MAKE

| Character | Route | Source / donor | Placeholder (NOT canon) |
|---|---|---|---|
| JOHN_FORD | **FIND** | Book 6 is explicit: the John Cena archetype ("CENA! CENA! CENA!" chants). JOHN_CENA already has a model — Ford needs only a variant on that base (grown-out crew cut + beard/stubble head, Marine-era gear) | JOHN_CENA (same man) |
| AKON_WARRIOR | FIND-first | 481 #184 Jamal, tier HIGH, WWE 2K22 in hand **per mapping_481 (file NOT verified on disk)**. KoC2 `jamal.glb` also exists in the bank | BIG_E |
| KENJI_SAITO | MAKE + VPW2 source | 481 #16 Yamazaki — VPW2 model IN REPO (LOW). Donor-blend RONIN → SCIMITAR | RONIN |
| HIKARU_ARASHI | MAKE + VPW2 source | 481 #24 Ohtani — VPW2 model IN REPO (LOW). Donor-blend AJ_STYLES → RICOCHET | AJ_STYLES |
| HEATH_BROKER | MAKE + VPW2 source | 481 #39 Johnny Smith — VPW2 model IN REPO (LOW). Donor-blend CHRIS_JERICHO → NIC_NEMETH; Daz suits strong | CHRIS_JERICHO |
| GHOST_OF_LAHORE | MAKE + KoC2 GLB | KoC2 `hashif-khan.glb` in the bank. Donor-blend KAGE → SCIMITAR | KAGE |
| GREAT_WHITE_NORTH | MAKE + KoC2 GLB | KoC2 `manabu-nakanishi.glb` in the bank (nationality mismatch stands — body, not identity). Donor-blend TEST + KEVIN_NASH | TEST |
| HARDCORE_HARRY | MAKE + KoC2 GLB | KoC2 `yoshihito-sasaki.glb` in the bank. Donor-blend CACTUS_JACK | CACTUS_JACK |
| FINANCE_DEMON | MAKE + KoC2 GLB | KoC2 `fugo-2-yumeji.glb` in the bank. Donor-blend EDWIN_KENNEDY → RIC_FLAIR; Daz suits strong | EDWIN_KENNEDY |
| ASTRID | MAKE (pure) | "The Ice Maiden" — Swedish, cold technician. Donor-blend KELLY_KELLY → KENDAL_GREY; Daz female alternate | KELLY_KELLY |
| AUDITOR_PRIME | MAKE (pure) | Masked corporate auditor — build ONCE as a matched set with Auditor Second. Donor EL_GRANDE_AMERICANO + EDWIN_KENNEDY, or Daz suits | EL_GRANDE_AMERICANO |
| AUDITOR_SECOND | MAKE (pure) | Hooded variant of the pair. Same matched-set build | KAGE |
| CELTIC_FURY | MAKE (pure) | Scottish chaotic brawler. Donor-blend RUSEV + BRUTUS. **UNCERTAIN Sheamus echo — do NOT hunt Sheamus until Mars rules** | RUSEV |
| CHIP | MAKE (pure) | High Rollers gambler (pair with Dice). Donor-blend NIC_NEMETH → CHRIS_JERICHO | NIC_NEMETH |
| DICE | MAKE (pure) | High Rollers gambler (pair with Chip). Donor-blend RICOCHET → FINN_BALOR | RICOCHET |
| GENERAL_VANCE | MAKE (pure) | Military commander; Atlas's estranged uncle. Donor-blend ATLAS_VANCE (same bloodline — family resemblance is the point); Daz military uniform | ATLAS_VANCE |
| LADY_RHIANNON | MAKE (pure) | Regal British diplomat/showwoman. Donor-blend TORRIE_WILSON → KENDAL_GREY; Daz gowns strong | TORRIE_WILSON |
| LION_OF_PUNJAB | MAKE (pure) | Punjabi loyalist / community chef. Donor-blend TITUS_ONEIL → BIG_E | TITUS_ONEIL |

All KoC2 GLBs here are low-poly PS2-era and need pipeline verification (rig/texture/quality bar) before
they count as models — the head-fix (caveat 2) resolved the proportion question at render level. Full
book quotes + detail in `hunt-D1-originals.md`.

---

## Batch D2 — book-original moveset characters (17) — 7 strong FIND, 5 thin, 5 MAKE

| Character | 481 proposed match | Route | Best source / donor | Placeholder (NOT canon) |
|---|---|---|---|---|
| RAJA_ASCENDANT | #297 Nakamura (**HIGH — WWE 2K22 in hand** + KoC2 GLB in bank) | **FIND-first** | 2K22 Nakamura in hand + KoC2 `shinsuke-nakamura.glb`; needs blue Krishna re-skin + Mars's call on the Japanese→Indian gap | AJ_STYLES |
| RYUJI_TATSU | #6 Tenryu (VPW2 in repo + KoC2 GLB in bank) | **FIND-first** | VPW2 Tenryu + `genichiro-tenryu.glb`; near-perfect style fit, no nationality gap | RUSEV |
| SHAOLIN_SHADOW | #295 Nakajima (KoC2 GLB in bank — "UNDECODABLE" tier now stale) | **FIND-first** | KoC2 `katsuhiko-nakajima.glb` | MASTER_SENSEI |
| SLICK_WILLY | #299 Inoue (KoC2 GLB in bank — tier stale) | **FIND-first** | KoC2 `wataru-inoue.glb` | CHRIS_JERICHO |
| MASATO_IIDA | #19 Maeda (VPW2 in repo); alt #18 Hashimoto (KoC2 GLB in bank) | **FIND-first** | VPW2 Maeda; Hashimoto GLB as alternate | RONIN |
| YORKSHIRE_GRIT | #10 Brody (VPW2 in repo) | **FIND-first** | VPW2 Brody; nationality gap (American→Yorkshire) is Mars's call | BRUNO (verify visually first) / CACTUS_JACK |
| REY_FUEGO | #21 Hayabusa (VPW2 in repo) | **FIND-first** | VPW2 Hayabusa; nationality gap (Japanese→Mexican luchador) is Mars's call | RICOCHET |
| LUCHADOR_RELAMPAGO | #256 Mascara Eagle (KoC2, no GLB in bank) | FIND-thin / MAKE | No Eagle GLB → MAKE: EL_GRANDE_AMERICANO donor, purple/blue lightning mask | EL_GRANDE_AMERICANO |
| LUCHADOR_TRUENO | #257 Mascara Eagle Jr. (KoC2, no GLB in bank) | FIND-thin / MAKE | No Eagle Jr. GLB → MAKE: EL_TORO_DE_ORO donor, red/gold thunder mask | EL_TORO_DE_ORO |
| SPIKE | #283 Leomond Spiky (name-pun only, no GLB) | FIND-thin / MAKE | No Spiky GLB. `tomoki-spike.glb` in the bank is UNVERIFIED (no mapping_481 entry) — check its identity before any use | BRON_BREAKKER |
| TANK_SHACKLE | #261 Muscle Monster (no GLB in bank) | FIND-thin / MAKE | No GLB → MAKE: TITAN donor + STICK_UP cyborg refs + Daz chainmail hood | TITAN |
| TIGHTROPE | #332 generic female wrestler (gender-only match, no GLB) | FIND-thin / MAKE | No GLB → MAKE: KELLY_KELLY donor, pink/cyan, ponytail | KELLY_KELLY |
| MR_ZERO_POINT | none — true original | **MAKE** | Daz Genesis primary; donor CACTUS_JACK | CACTUS_JACK |
| RAZOR_GNARLY | none — true original | **MAKE** | Donor GRAVE (Gangrel — same Coven, recolor blonde + trench coat). **NOT the Scott Hall/Razor Ramon archetype — that belongs to Vato** | GRAVE |
| THE_REPETITION | Form of Captain Unity → **Andy Warhol** | **MAKE** | Tripo3D/custom only — no game has Warhol. Blocked on Mars's Tripo3D call. Daz alternate | STING (loose) |
| THE_THINKER | Form of Yorkshire Grit → **Auguste Rodin** | **MAKE** | Tripo3D/custom only — no game has Rodin. Blocked on Mars's Tripo3D call. Daz alternate; donor STONE_CORE | STONE_CORE |
| THE_VELOCITY | Form of Machine Tiger → Futurist Manifesto | **MAKE** | Donor STICK_UP (cyborg) + PAC. **Build order: Tiger's base first** | STICK_UP |

Build-order dependencies: Velocity needs Machine Tiger's base first; Thinker needs the Grit/Brody base;
Repetition needs Captain Unity's base. Full book quotes + detail in `hunt-D2-originals.md`.

---

## BLOCKED — do NOT hunt until Mars rules (7)

| Character | Why blocked |
|---|---|
| AIR_JORDAN | Same character as Shackle III? |
| IRON_TUSK | Road Warrior Hawk? (conflicts with the 481 link to Iron Blaster #140) |
| KID_GLIDE | Identity ruling pending |
| THE_CUBIST | Identity ruling pending |
| THE_VANDAL | Identity ruling pending |
| ZENITH | Misawa → Emerald Ace confirmation pending |
| HAMMER | Kobashi → The Hammer confirmation pending |

---

## What Mars needs to decide (hunt questions)

1. **Confirm the 481 proposed matches** (style vs nationality) — the D1/D2 FIND-first routes all wait on
   this: John Ford = Cena archetype (variant on the Cena model), Akon Warrior = Jamal (2K22), Raja =
   Nakamura, Grit = Brody, Fuego = Hayabusa, Shaolin = Nakajima, Slick Willy = Inoue, Iida = Maeda (or
   Hashimoto), Tatsu = Tenryu, plus the D1 VPW2/KoC2 links (Saito = Yamazaki, Arashi = Ohtani, Heath =
   Johnny Smith, Ghost = Hashif Khan, Great White North = Nakanishi, Hardcore Harry = Y. Sasaki,
   Finance Demon = Fugo).
2. **Tripo3D access** — blocks Warhol, Rodin, and most MAKE routes' face work outright.
3. **Look direction for the 5 no-description originals** — Cierra, Nexus Prime, Brisk CJ, Blue P6,
   Cassian Thorne ("The Golden Ratio"): no book description found in the sources checked.
4. **Marquis's likeness** — Tripo3D from Mars's own likeness is the ideal Marquis build; his call.
5. **Celtic Fury** — the Sheamus echo is UNCERTAIN; do not hunt Sheamus until he rules.
6. **The 7 blocked characters** (table above) — rulings unlock their hunts.
7. **Neck decision on the KoC2 head fix** — necks still read short (the game's own mesh); lengthening
   needs mesh surgery with gap risk across 155 bodies. (Flagged by the fix lane; reads as a thick
   wrestler's neck.)

---

## Files in this workdir

- `COUNT.md` — the official count + full missing list by name (roster 11, moveset 64, union 72),
  the 25 characters with models in open PRs, the pipeline, and the 481 canon context.
- `HUNT.md` — this file (the consolidated hunt).
- `hunt-A-wrestlers.md` / `hunt-B-celebs.md` / `hunt-C-originals.md` / `hunt-D1-originals.md` /
  `hunt-D2-originals.md` — per-batch detail (book quotes, links, placeholders, download tokens).
- `count_webupgrade.json`, `count_final.json`, `wired.json`, `links_481.json`,
  `model_sources_webupgrade_2026-11-21.json` — supporting data.
