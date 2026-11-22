# DLC / Persona Mod Hunt — Report

Lane: DLC/persona. Date: 2026-11-21/22. Method: Pro Wrestling Mods public API
(`GET https://api.prowrestlingmods.io/api/data/2km_uploads?approved=1&per_page=N&search=<q>`,
`X-API-Token` header; token re-fetched from the PWM homepage Nuxt config —
see `~/workspace/joemashups-pull/REFRESH-2026-11-21.md` for the method).
Only character-category results are listed. Download = Drive
(`drive.usercontent.google.com/download?id=<id>&export=download&confirm=t`)
or MEGA (mega.py / megadl). Every download verified on disk by size + hash.

## DOWNLOADED + VERIFIED

### Chep — AJ STYLES '02-'23 (WWE 2K23, PWM id 11012)
- File: `hunt/downloads/AJ_STYLES_02-23_by_Chep_2K23.rar`
- Size: 694,665,216 B; sha256 `cc32d459c989b25a328e8ada5f760828c8a6769af650f07d2ee758cf4ed11bf2`
- Drive file `1tiElqBlaYKr7BGVT8v6bWPTIGNotx6h0`.
- **TRUNCATED DOWNLOAD**: the archive lists 1,039 entries but ends abruptly at
  `2007-2016/04 Lockdown '08` ("Unexpected end of archive") — the curl was cut
  off at the 180s exec timeout. The full 2002-2006 era (20 attires, June '02 →
  Turning Point '06) extracted intact (1.4 GB, 21 baseModel.mdl + 22
  Attire.mdl + 779 DDS). The 2007-2023 attires are NOT in hand; resume with
  `curl -C -` if the later eras are ever wanted.
- Extracted: `hunt/downloads/aj-2002/` (1.4 GB).
- Converted (Phase 3): June '02 (NEW DEFAULT for The Phenom), Nov '02,
  Unbreakable '05, Bound For Glory '05 — see `convert/`.

## FOUND ON PWM (not yet downloaded)

### DLC superstars
| Who | Mod | PWM id | Game | Modder |
|---|---|---|---|---|
| Demolition Ax + Smash | Demolition | 10729 | 2K23 | tkn57 |
| Crush | Crush | 5855 | 2K19 | Joe |
| Brian Pillman | Brian Pillman | 1658 | 2K19 | Joe (+ Pillman Jr. 5135) |
| La Parka | La Parka | 12828 | 2K25 | ChucketCharls64 (+ AAA Pack 13376) |
| Matt Cardona | Matt Cardona | 13671 | 2K25 | Jebuscrisps |
| Earthquake | Earthquake (2 attires) | 12966 | 2K25 | Breezus |
| Bam Bam Bigelow | Bam Bam Bigelow | 13045 | 2K25 | j_m_s |
| Danhausen | Danhausen BACKLASH '26 | 14161 | **2K26** | Breezus (+ 14404) |
| Pagano | Pagano | 13052 | 2K25 | Willywardorion (+ AAA SUPERPACK 2, 13785) |
| Brie Bella | Brie Bella Evolution '18 | 6977 | 2K22 | itschstr |
| Psycho Clown | AAA SUPERPACK 2 / THIS IS LUCHA AAA Pack | 13785 / 13376 | 2K25 | ChucketCharls64 |
| Flammer | Flammer Retextured Attire Pack | 14174 | **2K26** | korvusthekanine (attire retexture, not a full model) |
| Typhoon | only inside Natural Disasters 2K16 port | 4804 | 2K19 | Tricky McGee |

### Personas / persona packs
| Who | Mod | PWM id | Game | Modder |
|---|---|---|---|---|
| Randy Orton '09 | Randy Orton '09 | 12675 | 2K25 | "r" (1,038 dl) |
| Randy Orton '09 (alt) | Randy Orton '09 | 12711 | 2K24 | shady7011 |
| Trish Stratus SummerSlam 2000 | Trish Stratus SS2000 | 14355 | **2K26** | DivaDash2026 (2026-08-28) |
| Jade Cargill '26 | Jade Cargill '26 | 14589 | **2K26** | DivaDash2026 (2026-11-08) |
| Io Shirai | Io Shirai '21 | 4991 | 2K19 | Joe |
| Io Shirai (alt) | Io Shirai 2020 | 1517 | 2K19 | NotJulian (2,164 dl) |
| Shinsuke Nakamura '23 | Shinsuke Nakamura 23 | 10381 | 2K23 | Jebuscrisps |
| Penta (WM41) | Penta WM41 | 13857 | 2K25 | WILLAMAZIN |
| Penta '26 | PENTA '26 | 14379 | **2K26** | thirteen |
| Cody Rhodes WM42 | Cody Rhodes - WrestleMania 42 | 14593 | **2K26** | red (2026-11-09, 99 dl) |
| Randy Orton WM42 | RANDY ORTON WRESTLEMANIA 42 | 13922 | **2K26** | awdghoaiw |
| Roman Reigns WM42 | Roman Reigns WM42 | 13910 | **2K26** | Jebuscrisps (966 dl) |

### AJ Styles (other)
| Mod | PWM id | Game | Modder | Note |
|---|---|---|---|---|
| AJ Styles TNA '03 | 958 | 2K19 | Joe | j.gs/DQWr shortener — unresolved, may be dead |
| AJ Styles TNA '08 | 969 | 2K19 | Joe | j.gs/DRqF shortener — unresolved, may be dead |
| AJ Styles (TNA Impact) | 10711 | 2K23 | tkn57 | MEGA file opUDzIxD — backup for the Chep pack |
| AJ Styles BONUS PACK (8 attires) | 11017 | 2K23 | Chep | Drive 1_C2wEGUG0qq5Oldg_W_-k4YQ_KuInArU |
| AJ Styles SummerSlam 2016 | 11423 | 2K24 | Lord Chugga0921 | MEGA folder hpgyEI5T |
| AJ Styles Wrestlemania 41 | 12790 | 2K25 | NotJulian | Drive 1fscc3zEd2X2GUOR2V-ABtM21OmPi7F8e |
| AJ Styles Sept 2025 | 13305 | 2K25 | NotJulian | ALREADY IN HAND (current placeholder default) |

### Street Fighter
| Who | Mod | PWM id | Game | Modder | Note |
|---|---|---|---|---|---|
| Blanka | Blanka 26 | 14510 | **2K26** | CaW Life | 2026-10-26, 81 dl |
| M. Bison | M. Bison | 3996 | 2K19 | CaW Life | CAW, not Rock-as-Bison |
| Ryu | Ryu | 4106 | 2K19 | CaW Life | CAW |
| Cammy | Cammy | 3997 | 2K19 | CaW Life | CAW, 299 dl — not Bianca-as-Cammy |

## NOT FOUND on PWM (searched, zero usable character mods)
- **Jelly Roll** — 1 hit, non-character. (Web search still owed.)
- **Lady Shani** — 0 hits.
- **Royce Keys** — 1 hit, non-character.
- **Octagón Jr.** standalone — 0; possibly inside AAA Pack 13376 (contents unverified).
- **El Hijo del Vikingo** standalone — 1 hit, non-character (likely in the AAA packs).
- **Mr. Iguana** — 0 hits.
- **AJ Styles Masked** — 0 hits.
- **Bray Wyatt '23** — 0 hits. (Bray Wyatt 2018 by Breezus IS in hand from the refresh.)
- **Rhea Ripley '20** — no '20-specific mod (newest: shad 2K25 id 13057; '23 versions by Jebuscrisps/Joe).
- **Eddie Guerrero '05** — 0 hits. (Eddie '04 by Jebuscrisps IS in hand.)
- **Trish Stratus '00** exact title — 0 (but the SummerSlam 2000 2K26 mod above covers the era).
- **Shinsuke '23** exact title — 0 (Jebuscrisps 2K23 covers it).
- **Penta WrestleMania** exact title — 0 (WILLAMAZIN WM41 covers it).
- **Street Fighter** as a search — 3 hits, NO character mods. No Rey-as-Ryu /
  Rock-as-Bison / Bianca-as-Cammy / Warrior-as-Blanka / Dominik-as-Ken mods
  found. **Ken** not searched separately (too noisy a query; the SF pack
  characters are only in the post-v1.06 DLC CAK — see DLC_INVENTORY.md).

## Already in hand from earlier lanes (no hunt needed)
- Retro Jeff Hardy ~2000: Smokey's 2K26 RAW '02 mod, converted + wired as Jett
  Gnarly's default in PR #262 (open, in merge queue). FLAG: converted with the
  pre-#264 converter (no ZYX Euler fix) — the #262 resolution should re-convert
  with the fixed converter. Merge coordinator owns #262; do NOT re-convert here.
- Matt Hardy Team Xtreme era: Jebuscrisps Matt Hardy V1 in pwm-free
  (slot 1449_Matt_Hardy_2000).
- Kelly Kelly + Torrie Wilson mod dirs exist in repo `assets/models/2k26/`
  (eras TBD).
- Bray Wyatt 2018 (Breezus), Eddie Guerrero '04 (Jebuscrisps) in pwm-free.

## Phase 2b — 2K26-native downloads (2026-11-22 ~05:16 UTC)
Downloaded + verified on disk in `hunt/downloads2/` (follow-up lane converts):
- **PENTA '26** (2K26, thirteen, PWM id 14379) — `penta26_2k26.zip`, 124,896,327 B, sha256 3222340c32fc21ad2a3714c8449dcba40631f5a5f0dd5a8faece516f51cf3909. 106 entries, 60 DDS. NOTE: inner dir is labelled 2K25 (`1351_Penta_Red26`) despite the 2K26 listing — converter handles both; check the .mcd version at conversion. Drive file 1EoL7VAzVt0a121qVQrfPuB4aty9DhjJ3.
- **Blanka 26** (2K26, CaW Life, PWM id 14510) — `blanka26_2k26.zip`, 76,968,101 B, sha256 a2e0ee9cf3ef9ec1bd3edb9fb1825a9c9a348276be44590ef306792069204860. 30 entries, 12 DDS, slot 299, has 299_Attire.mcd. The ONLY Street Fighter-adjacent 2K26 mod found. MediaFire (direct link scraped from the download page — plain curl gets HTML).

Resolved links (NOT downloaded — follow-up lane):
- **Trish Stratus SummerSlam 2000** (2K26, DivaDash2026, id 14355): Drive FOLDER 1CU34JjS-eX940qBExyXZDVuhXKIUZRVA — needs gdown or Drive API folder listing.
- **Jade Cargill '26** (2K26, DivaDash2026, id 14589): Drive FOLDER 16iREcmnWBSVhrUAAc4fjbmmWR-XJSXuj — same.
- **Danhausen BACKLASH '26** (2K26, Breezus, id 14161): MEGA file https://mega.nz/file/Qs4nxZiA#jPxucwozUxUzFoImKftn6DOGbVldiwsIRcXh0DwGIFA — MEGA IS BLOCKED from this VM (Batch A: blocked from two IPs). Needs a browser lane or another route. Also Danhausen WWE 2026 (id 13880, 1,112 dl): https://mega.nz/file/c94HyKwI#KLySMboXBAeZod0_qhGQcOUPX2T_TPJyRbGdx-g8YPs
- **Cody Rhodes WrestleMania 42** (2K26, red, id 14593): PWM search by exact title returned nothing this pass — re-fetch via the PWM page or browse; id is recorded.

PWM API note: the single-item endpoint `/api/data/2km_uploads/<id>` returns EMPTY — use the list endpoint with `search=` and read the `url` field.
