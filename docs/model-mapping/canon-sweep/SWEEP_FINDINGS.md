# CANON MODEL SWEEP — File Findings

**Date:** 2026-11-20 · **Workdir:** `~/workspace/bannon-canon-sweep/`
**Companion:** `SWEEP_MAP.md` (coverage map + browser-hunt plan, same PR).
**Method:** every file source below was checked directly (inventories read,
indexes parsed, dirs listed) — nothing here is claimed from memory or from
another lane's summary alone. Where this lane re-checked a prior lane's claim,
the result is stated.

**Quality note (Mars ~18:36):** the bar for a DEFAULT model is WWE 2K26-level.
Low-poly sources (No Mercy / VPW2) are LEGACY ATTIRES under Mars's
keep-every-version rule — they do NOT close a hunt. A character with only a
LOW source still needs its 2K mod hunt.

---

## Finding 1 — Gangrel: TWO mods in hand (downloaded, pending conversion)

| Archive | Size | SHA-256 (prefix) | Location |
|---|---|---|---|
| `Gangrel_By_JOEMASHUPS.rar` | 21,569,068 B | `15a1d463…` | `~/workspace/joemashups-pull/sources/pwm-free/` |
| `GANGREL.zip` | 102,781,020 B | `af2acf18…` | `~/workspace/joemashups-pull/sources/pwm-free/` |

- Source: the first Gangrel browser hunt (downloaded before the hunt died on a
  transport error; found in `~/workspace/browser_downloads/sess-2745215760/`).
- Book character: **Grave → Gangrel** (phase 1 #1, Mars's named example).
- Conversion status: NOT YET EXTRACTED OR CONVERTED. Extract, then convert
  through the FIXED pipeline only (the JOEMASHUPS fix lane owns it — V-flip
  root cause proven, all 31 GLBs re-converted). Render textured + verify
  against the source mod before Mars sees it (his standing rule).
- The restarted Gangrel hunt was told NOT to re-download these — it hunts for
  OTHER Gangrel mods (other eras/attires).

## Finding 2 — No Mercy: 11 hunt targets in the ROM (LOW-tier AKI parts)

**Source:** WWF No Mercy (N64, 2000), full-ROM extraction —
`~/workspace/no-mercy-reextract/full-rom/extracted/models/` (3,586 AkiModels,
all parseable, `.obj` parts under `body_parts/` + `face/` + `attire_parts/`).
Roster confirmed from the ROM-verified wrestler ID table (`0x168D930`,
`wh_CHARACTER-DATA.md` — 42 entries).

| Book character → wrestler | No Mercy ID | Note |
|---|---|---|
| The Boulder → The Rock | 29 ROCK | |
| Judas Messiah → Chris Jericho | 22 JERICHO | |
| Jett Gnarly → Jeff Hardy | 18 HARDY BOYZ | Tag entry — both brothers |
| Mokk Gnarly → Matt Hardy | 18 HARDY BOYZ | Tag entry — both brothers |
| Jack Slade → Cactus Jack | 9 CACTUS | + ID 24 MANKIND (same performer, alternate gimmick) |
| Melissa Kennedy → Chyna | 10 CHYNA | Chyna half only — Stephanie is NOT in No Mercy |
| Jack Crippler → Chris Benoit | 39 BENOIT | |
| X-Kid → X-Pac | 36 X-PAC | |
| "Ass-Man" Billy → Billy Gunn | 26 MR. ASS | |
| The Dogg → Road Dogg | 27 N.A.O. | Tag entry + ROAD DOGG in the CAW preset table (§3) |
| Gorgon → Viscera | 35 VISCERA | Viscera era only — Mabel + Big Daddy V still need hunts |

**NOT in No Mercy** (checked against the 42-entry table): Lita, Stephanie
McMahon, Shane McMahon, Sting, Scott Hall, Kevin Nash, Scott Steiner, A-Train,
Gallows, Anderson, Matanza, Penta, Fénix, Ospreay, Ricochet, Boogeyman, Road
Warrior Animal, Terry Funk, Titus O'Neil, Christian (Edge IS in — ID 15 — but
Christian is not a separate entry), Ric Flair, The Miz, JBL, Dario Cueto.

**Conversion status:** parts extracted, assembly NOT done. The OBJ→GLB +
rigging path is PROVEN — the four (Angle/Austin/RVD/Rhino) already have No
Mercy GLBs via a Blender rigid-part rig (22-joint Mixamo-style). **Known gap:**
per-wrestler face OBJ unmapped (generic "[Face] Male N") — the face→wrestler
mapping needs WrestlerDefs parsing (`0x465B8`) before these assemble
correctly. A conversion lane owns that work; this lane records the find.

## Finding 3 — VPW2: Terry Funk in the 481 (LOW-tier)

| Book character → wrestler | 481 entry | Tier / source |
|---|---|---|
| Mangle → Terry Funk | #72 Terry Funk → Victor Fang | LOW, Virtual Pro Wrestling 2 `in_repo` |

- Same AKI part family as No Mercy — the same OBJ→GLB path applies.
- **False positives ruled out:** #36 Mike Barton / Bart Gunn is NOT Billy
  Gunn (different person); #33 Dory Funk Jr. is NOT Terry Funk; #209 Don
  Anderson / #470 C.W. Anderson are NOT Karl Anderson; #71 Dragon Kid / #99
  Ultimo Dragon are NOT Drago (the LU luchador); #404 "Shallow Ford" / #382
  "Nashi" / #130 "Rocket Robbie Lane" / #459 "Dragon Rock" / #189 "Stinger
  Reed" are substring false positives, not Hall/Nash/Rock/Sting.

## Finding 4 — Billy Gunn IS in 2K26's stock roster (slot 317)

- Evidence: the JOEMASHUPS Edge Rated RKO mod's source files are
  `Edge_Rated_RKO/317_Billy_Gunn/BaseModel/baseModel.mcd` — the mod reuses
  Billy Gunn's character slot (317). The `.mcd` files in the mod are EDGE's
  model data, NOT Billy Gunn's — this is NOT a Billy Gunn model in hand.
- What it means: when the remaining 8 2K26 CAKs are extracted, Billy Gunn's
  STOCK 2K26 model will be among them (fallback; the community mod is still
  the preference).
- Other slot IDs seen in the JOEMASHUPS mods (stock roster members, not hunt
  targets): Ken Shamrock (1127), Eddie Guerrero 1997 (957), Sid Justice
  (1356), Julius Creed (1027), Nathan Frazer (1055), Chad Gable (1173).

## Finding 5 — Andre Chase: complete 2K25 mod in hand (NOT a book character)

| Item | Detail |
|---|---|
| Location | `~/workspace/joemashups-pull/sources/pwm-free/Andre_Chase_By_Jebuscrisps_2K25/` |
| Size | 37 MB, extracted |
| Contents | `1054_Default_Attire/1054_Attire.mcd` + `1054_Attire.mtls` + full textures (`.dds`) |
| Source | Mega folder linked on the "EDGE 2002/03" PWM page — the link was WRONG (folder holds Andre Chase, not Edge) |

- **Book-match check: NONE.** Grepped both hunt lists + `BOOK_MATCHES.md` +
  `BOOK_MATCHES_ROUND2.md` + `mapping_481.json` for "Chase" — only false
  positives ("purchases", "do not chase", #94 Nobuhiko Takada's canon name).
  Andre Chase matches NO book character.
- Recorded as a side find: a complete, convertible 2K25 mod in hand if a use
  is ever found. Convert through the fixed pipeline only. Do NOT hunt for
  more Andre Chase — he is not a target.

## Finding 6 — Uncertain-relevant sources (BLOCKED characters — recorded, not hunted)

| Book character | If Mars rules them real-person-based | File source already in hand |
|---|---|---|
| The Butcher (if Abdullah-based) | Abdullah the Butcher | VPW2 LOW #100 (in_repo) — legacy attire only |
| Zenith (if Misawa-based) | Mitsuharu Misawa | VPW2 LOW #13 (in_repo) — legacy attire only |
| The Vandal (if Hogan-based) | Hulk Hogan | NONE in any local game file |
| Shackle III (if Jordan-based) | Michael Jordan | NONE locally — NBA 2K is the source (not in workspace) |

## Negative results (checked, empty — so nobody re-checks)

| Source checked | What it holds | Hunt targets found |
|---|---|---|
| 2K26 extracted CAKs (6 of 14, 7,096 files, 157 `.mcd`) | 10 wrestlers (Cody, Punk, Jey, Roman, Nia, Liv, Bianca, Rhea, Alexa, Iyo) + announcers + referees + arena files | **0** — The Rock is NOT among the extracted `.mcd` files |
| 2K26 payload GLBs (`bannon-2k26-models/payload/`, 80 GLBs, 57 chars) | Same 10 wrestlers + staff (37 referees) | **0** |
| JOEMASHUPS conversions (`joemashups-wireup/converted/`, 19 people, 28 GLBs) | Test, Orton, Edge, Cena, Punk, Bálor, PAC, etc. — all already-modeled characters | **0** |
| 2K22 `.mdl` (Oracle VM, `/data/2k` area) | Vader, Andre, Jamal/Umaga, Nakamura (partial) — HIGH tier, needs a `.mdl`→GLB converter | **0** (Andre = The Giant, already sourced) |
| Game GLB libraries (`bannon-upgrade/assets/characters/` + `assets/models/`, 129 + 69 GLBs) | Bannon originals + already-modeled characters | **0** (only "hit" is HALL_NIGHTER — HBK, already has a model) |
| 2K25 / 2K24 / 2K20 / 2K19 game files (local) | None in the workspace (2K19 PACs here are arena-only; 2K23 Saturn mod is Gary Venus, already sourced) | **0** |
| KoC2 (481 mapping) | Japanese roster — no hunt targets (all matches were substring false positives) | **0** |
| Def Jam / Tekken / other extracted games | No hunt-target wrestlers (Def Jam has OTHER rappers, not ours) | **0** |
| Edge hunt downloads (4 Edge + 2 Christian, reported ~19:23) | **NOT on disk** — `browser_downloads/` has no Edge/Christian files; receipts show `browser_download_not_started` + `connection_lost`. A re-download task is running (~19:32) | **0 verified** — Crux stays COVERED-pending, not IN HAND |
| Roster hunt downloads (15 mods, reported ~19:43) | **NOT on disk** — same failed-download pattern (`download_not_started` / `download_interrupted` / `connection_lost`). A re-download task is running (~19:45, 15 items + GameBanana Diddy check) | **0 verified** — Bret + Goldberg + HBK/HHH/Kane/Undertaker eras stay COVERED-pending, not IN HAND |

---

## Conversion-status summary

| Find | Status | Next step (owner) |
|---|---|---|
| Gangrel (2 archives) | Downloaded, not extracted/converted | Extract + convert via FIXED pipeline (JOEMASHUPS fix lane owns the pipeline) |
| No Mercy 11 (AKI parts) | Parts extracted, assembly + face mapping not done | AKI OBJ→GLB + rigging lane (path proven by the four); face→wrestler mapping first |
| VPW2 Terry Funk (LOW) | Source in_repo, not converted | Same AKI path as No Mercy |
| Billy Gunn 2K26 stock (slot 317) | Confirmed in roster, files not extracted | Available when the remaining 8 2K26 CAKs extract |
| Andre Chase 2K25 mod | Extracted, not converted | Convert only if a use is found (NOT a book character) |
| Abdullah #100 / Misawa #13 (VPW2 LOW) | Sources in_repo | Only if Mars rules The Butcher / Zenith real-person-based |
