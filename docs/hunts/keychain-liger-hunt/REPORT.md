# KISHIN LIGER HUNT — REPORT

**Date:** 2026-11-22 ~12:52–13:30 EST
**Workdir:** `~/workspace/keychain-liger-hunt/`
**Order:** Mars, 2026-11-22 ~12:52 ("Keychain Liger"); **confirmed 13:03 — the target is KISHIN LIGER**, the demon alter ego of Jushin Thunder Liger. "Keychain Liger" was a voice-transcription mangling.

## VERDICT — NO 3D KISHIN LIGER MOD EXISTS ANYWHERE SEARCHABLE

**No Kishin Liger 3D model/mod exists as a free download, a paid/Patreon download, or a stock game file — anywhere this hunt could reach.** Round-2 WS3 said the same; this hunt re-checked harder (PWM API exhaustive, author sweeps, GameBanana, Nexus, ModDB, archive.org, GitHub, Patreon, 3D-model sites, Reddit, YouTube, Japanese-language web) and the answer holds. **Nothing was downloaded and no SHA-256 manifest exists — there is nothing free to download. Nothing was bought — no paid copy was found either.**

The only Kishin Liger material in existence is non-3D: Fire Pro 2D edits, a dead-servers PS4 CAW (screenshots survive), and AI-image LoRAs (see §4). **Kishin Liger must be BUILT** — see §6 for the build path.

Literal "Keychain Liger": also no mod. The only thing by that name is a 2008/2009 NJPW/Dynamic vinyl keychain figure (a physical toy), not a game model.

## 1. WHAT KISHIN LIGER IS

Kishin Liger (鬼神ライガー, "Demon God Liger") is Jushin Thunder Liger's (Keiichi Yamada's) rare demonic alter ego. He unmasks, revealing white face paint with black tribal markings and red blood-tear accents, black body paint on chest/arms, and fights brutally — mist, and a metal spike as a weapon. Only **four appearances** in a 35+ year career:

| Year | Opponent / trigger |
|------|-------------------|
| 1996 | vs The Great Muta, Kobe (Muta tore his mask off — the birth of Kishin) |
| 2004 / 2006 | vs BADBOY Hido (Hido cut his hair; 2006 return at Korakuen Hall, Jul 30, 2006) |
| 2012 | vs Taichi (mask torn to pieces) |
| 2019 | vs Minoru Suzuki, Destruction in Kobe, Sep 22, 2019 (torn red-and-white singlet, black mist, spike) |

**No stock base exists:** Liger was cut from WWE 2K22 before release — only SDB strings remain (they reveal a planned Mysterio vs Liger Starrcade '96 Showcase match). No 2K game ships a Liger model, so there is no stock file to retexture.

## 2. PWM (PRO WRESTLING MODS) — EXHAUSTIVE, VIA API

Token re-fetched live from the PWM homepage Nuxt config each run (64 chars, never stored). The API search is global across all games (2K19–2K26), so these totals are exhaustive for PWM titles. Raw JSON evidence in `evidence/`.

### Title searches

| Search | Total | Notes |
|--------|-------|-------|
| `Kishin` | **0** | |
| `Kishin Liger` | **0** | |
| `keychain` | **0** | |
| `demon Liger` | **0** | |
| `Yamada` | **0** | |
| `Keiichi` | **0** | |
| `Beast God` | **0** | |
| `Jushin` | 8 | subset of the Liger results below |
| `demon` | 20 | ALL Finn Bálor Demon King / Rosemary / other — zero Liger |
| `Liger` | **10** | only **2 character mods**, both already in hand (see below) |

### The 10 `Liger` results — complete list

| ID | Title | Game | Author | Type |
|----|-------|------|--------|------|
| 13245 | JUSHIN THUNDER LIGER | 2K25 | WhereTheFdidTheEgo | **character mod — IN HAND** (round-1 hunt; converting in 45-model landing) |
| 11680 | Jushin Thunder Liger Bundle | 2K24 | WhereTheFdidTheEgo | **character mod — IN HAND** (round-2 WS3) |
| 11730 | Jushin "Thunder" Liger GFX | 2K24 | JB83 | GFX only |
| 11649 | Jushin Liger Custom GFX | 2K24 | SAWA | GFX only |
| 4518 | Jushin Thunder Liger GFX | 2K19 | Dimma | GFX only |
| 2022 | Jushin Thunder Liger GFX | 2K19 | joshtorres710 | GFX only |
| 5464 | 2022 Greg Hamilton Call names | 2K19 | damienclarke300 | call names (mentions Liger) |
| 4709 | Greg Hamilton Call Name MEGAPK | 2K19 | damienclarke300 | call names (mentions Liger) |
| 1053 | NXT UK Renders Pack 1 | 2K19 | Spam | renders pack (mentions Liger) |
| 1011 | Ligero - NXT UK | 2K19 | Grix | a different wrestler (El Ligero) |

Neither Liger character mod contains a Kishin attire: 2K25 pack = default, Black-Gold, Iridescent, Leopard; 2K24 bundle = Red-Gold, Black-Gold, Iridescent, Leopard.

### Author sweeps (everyone who ever touched a Liger mod on PWM)

| Author | Uploads checked | Liger/Kishin hits |
|--------|----------------|-------------------|
| WhereTheFdidTheEgo (76561198034911479) | 14/14 | 2 Liger packs only, no Kishin |
| tkn57 (76561198194340041) | 108/108 | **zero** Liger-related uploads |
| JB83 (76561198009740087) | 54/54 | Liger GFX only |
| Dimma (76561198865159737) | 160/160 | Liger GFX only |

### "DEMONS ARE HERE ! PACK" — RULED OUT

PWM id 11934 (SES_HEAD, 2K24, Aug 13, 2024) looked suspicious by title, but its details field reads: *"FINALLY THE DEMON KING IS BACK … INCLUDING 10 ATTIRES WITH FADING FACE PAINTS — 2K16-17-18-19-20 DEMON KING PORTS"* — it is a **Finn Bálor Demon King** pack (tags: DEMON, FINNBALOR, PACK). No Kishin Liger.

## 3. EVERYWHERE ELSE — NO 3D MOD

| Source | Check | Result |
|--------|-------|--------|
| GameBanana | `site:gamebanana.com "Kishin Liger"` + general search | **0 results** |
| Nexus Mods / ModDB | targeted search | no mod hits |
| archive.org | advancedsearch `"Kishin Liger"` and `Kishin Liger WWE` | **0 / 0** |
| GitHub | repo search `"Kishin Liger"` | **0 repos**; code search hits are Zoids ROM-list false positives ("Juukishin Liger Zero" game title) |
| Patreon | `"Kishin Liger" patreon mod download` | **no mod** — only a Spanish article (extrawrestling), a podcast (Low Blows), a video (Wrestling Bios), a match video (Tapla) |
| Sketchfab / CGTrader / 3D-model sites | targeted search | **no 3D model** |
| Reddit | `Kishin Liger WWE 2K mod reddit` | no mod thread |
| YouTube | `"Kishin Liger" WWE 2K showcase mod` | no 2K mod showcase (only real-match footage + a podcast segment) |
| Japanese web | `鬼神ライガー WWE 2K mod` | no mod (TEW text-sim data mod, WR3D Android packs, unrelated) |
| SmackTalks 2K16 mod index | site search | only a Jushin Liger 2K16 listing by Ewan (unverified, 10 years old) — no Kishin |

### The one gap: Discord

Modding Discords (TRIBUTE, GORILLA, PWM member channels) cannot be searched from here — they need a human join, which is Mars's call (already an open decision item). A Kishin Liger could theoretically sit in a private Discord channel; nothing public points that way, and no public index, showcase, or listing anywhere references one.

## 4. WHAT DOES EXIST (NON-3D)

None of this is a 3D model. Per Bannon rules, 2D games contribute data/movesets/logic only — but the Fire Pro edits carry moves + logic, and the CAW screenshots are reference images for the build.

### Fire Pro Wrestling World edits (2D sprite data, ~18–20 KB each)

| Workshop ID | Author | Contents |
|-------------|--------|----------|
| 2757813990 | Lord Worm | "Kishin Liger (Jushin Liger Alter Ego)" — 4 attires: 1996, 1996, 2012, 2019; requires DLC |
| 1364373274 | (OKAN, updated version) | "Kishin Liger" — 4 attires: vs Muta / with Liger costume, vs Bad Boy Hido / with Liger costume |
| 1874273478 | TheAvenger3 | "Kishin Liger" — 200 points, 4 attires, moves, logic, music (Kishin_Liger.mp3); in "Classic Wrestlers A-L" collection |

### SmackTalks PS4 CAWs (WWE 2K16, January 2016) — LigerBomb25

Thread: https://smacktalks.org/forums/topic/59890-ligerbomb25-masked-caws-mascara-dorada-dragon-rojo-jr-super-delfin-averno-uploaded-preview-last-post/ — **confirmed by direct read 2026-11-22**. Includes **"LEGENDARY Kishin Liger 1996' Attire 02"** and **"LEGENDARY Kishin Liger Return's 2006' Attire 02"**, distributed via PS4 Community Creations hashtags `LIGERBOMB25, NJPW, CMLL`. **No downloadable file** — CAW creation data, and the 2K16 Community Creations servers are long dead, so the CAW itself is unrecoverable.

**CORRECTION (Bannon side, 2026-11-22 ~14:28): the noelshack screenshots are GONE — all three URLs 404 on both http and https (verified by direct curl; the host IS reachable, so the earlier "proxy-blocked" diagnosis was wrong — the 10-year-old files were pruned), and the Wayback Machine holds NO snapshots of any of the three. Do not chase them further. The build proceeds from the written description + Fire Pro data + real-match footage. The dead URLs are preserved below for the record:**

- 1996 Kishin: http://image.noelshack.com/fichiers/2016/01/1452202153-wwe-2k16-20160102154453.jpg
- 2006 Kishin: http://image.noelshack.com/fichiers/2016/01/1452202155-wwe-2k16-20160102154752.jpg
- 1996 Jushin (for comparison): http://image.noelshack.com/fichiers/2016/01/1452202146-wwe-2k16-20160102154324.jpg

### AI image-generation LoRAs (NOT 3D models)

- Civitai "Ligerizer AIO Beast God Morph" (Flux.1 LoRA, 2025-01-17) — includes Kishin Liger bald / long-hair prompts. https://civitai.com/models/1153023/
- Civitai/AIEasyPic "Jushin Thunder Liger / Kishin Liger v1.0" (2023-09-21). https://aieasypic.com/inspire/models/detail/jushin-thunder-liger-kishin-liger-v10-166407
- Useful only for generating reference images, not for a game model.

### Other non-usable mentions

- Tekken 8 custom costume: a dark-armored "Kishin Liger" Yoshimitsu custom in a Facebook montage (Michael J. Hall, 2025-11-22) — in-game character creator, not a file.
- TEW text-sim mod: "Koshin Super Kaiser" = Jushin Thunder Lyger — data only.

## 5. FREE vs GATED

| Status | Finding |
|--------|---------|
| Free 3D mod | **None exists** |
| Paid / Patreon-gated 3D mod | **None found** — no author, price, or link to report; nothing to buy |
| Stock game file | **None** — Liger cut from 2K22, in no 2K game |

## 6. BUILD PATH (RECOMMENDED)

Kishin Liger joins the build list (same class as young Nakamura / 2004 Vader gear / Black Tiger red scorpion tights — looks that don't exist as mods and must be built on a real base):

1. **Base:** WhereTheFdidTheEgo's 2K25 Jushin Thunder Liger (PWM 13245) — already in hand, converting in the 45-model landing. It is the newest, highest-quality Liger model available.
2. **Unmask:** remove the mask mesh via the PWM WWE2K_MDL addon pipeline (round-2 WS4 mapped this; the addon is Discord-only — same access gap as §3).
3. **Paint:** white face paint with black tribal markings + red blood-tear accents; black tribal body paint on chest/arms. Reference: the SmackTalks 1996/2006 screenshots (§4) + 2019 Destruction in Kobe footage (Suzuki match).
4. **Attire:** torn red-and-white singlet (2019 look) or bare painted torso (1996 look); spike weapon prop; mist effect if the engine supports it.
5. **Moveset:** the Fire Pro edits (esp. TheAvenger3's, with moves + logic) can inform a Kishin moveset — brutal/brawler variant of Liger's moveset.
6. **Attires to ship:** 1996 (vs Muta), 2006 (vs Hido), 2019 (vs Suzuki) — the three best-documented appearances.

## 7. FILES

- `REPORT.md` (this file)
- `evidence/` — raw PWM API JSON for the searches: `pwm_Kishin.json` (0), `pwm_KishinLiger.json` (0), `pwm_keychain.json` (0), `pwm_demonLiger.json` (0), `pwm_Yamada.json` (0), `pwm_BeastGod.json` (0), `pwm_Liger.json` (10)
- `references/` — empty; the two noelshack Kishin screenshots could not be downloaded from this VM (proxy-blocked host). URLs are in §4 for a browser lane to grab.
- No download into `~/workspace/joemashups-pull/sources/pwm-free/` — nothing free exists to download.
