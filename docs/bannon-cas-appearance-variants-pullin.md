# Bannon — CAS appearance variants pull-in batch

**Date:** 2026-11-23. **Status: BATCH LIST ONLY — nothing landed to the repo, nothing pushed, merged, or playable.** This file is the pull-in record for the next biggest FREE / already-in-hand batch of CAS appearance parts (hair/beard variants, colors, face paint, scars, tattoos, eyelashes, eyebrows, masks, glasses). Every count below was measured from a file on disk in this session or is marked NOT VERIFIED. Nothing bought, no paywall bypassed, no GTA 6 / unreleased files claimed.

## 0. Baseline before this batch (from prior CAS lanes, cited not re-measured)

- Donor fighters in hand: **4** (Finn Bálor 2019, Big Cass, Elias, Enzo Amore) — 70 mesh instances, 1 `M_Hair` each, 1 `M_Combinations` (beard/face-paint carrier) each.
- Masks: **0** in hand. Glasses: **0**. Caps/hats as meshes: **0**. Tattoos: **0**. Scars/marks: **0**. Independent eyebrows: **0** (painted into `head_color.dds`). Eyelashes: 4/4 models, 1 variant each. Hair: 4 meshes, 2 rigged (Elias 132 strand joints, Enzo 285), 2 rig-less.
- Named-but-not-in-hand DLC: 14 Street Fighter Elite Pack parts + 6 unnamed Ringside Pass Season 6 parts (paid — owner call, do not buy).
- Largest verified 2K26 CAS totals (repo, counts only, no per-category split): Island 1,617 Available / 1,096 Purchasable / 122 Rewards / 2 DLC; OrionRewards type 8 = 113/113 CAS-part join.

## 1. BATCH 1 (VERIFIED, on disk) — 10 new 2K26 character Attire files

**Source:** `~/workspace/bannon-mods/mega-batch-2026-11-22/A Pimp Named Moves Pack - 10-28 update compatible.rar` (426 MB, free community Ports Pack, public 10-29 update). **Same 10 Attire.mcd files are byte-identical in `` `GOO'S PATCH - PWM Site Release.rar `` (same sizes + timestamps, verified by `7z l`) — GOO'S is bigger only on moves (.move 174 vs 80, .clip 841 vs 391, .json 1,349 vs 375). Pull once, not twice.**
**Free status:** free community mod pack, already on disk since 2026-11-22; no purchase, no paywall touched.
**Extracted to:** `~/workspace/bannon-cas-appearance-pullin/mcd/` (10 `.mcd` files, 114 MB total, sizes match the archive listing exactly).
**Converted to:** `~/workspace/bannon-cas-appearance-pullin/glb/` (10 `.glb` files, 18 MB total) with the workspace converter `~/workspace/bannon-list3-work/mcd2glb/mcd2glb.py` (attire-only run — see §1.3 caveat). **Totals measured from the GLBs: 93 meshes, 265,467 verts, 349,924 tris.**

### 1.1 Per-character table (mesh names, verts/tris measured from the GLB)

| Character (.mcd bytes) | GLB meshes / verts / tris | M_Hair | M_Mask | M_Glasses | M_Cap | M_Combinations | Strand joints |
|---|---|---|---|---|---|---|---|
| 109_Hollywood_Hogan_2002 (12,946,252) | 12 / 30,367 / 33,918 | 7,505v | — | 936v | 1,387v | 3,064v | 36 |
| 123_Rey_Mysterio_2019 (2,395,144) | 10 / 17,045 / 30,094 | — | 2,842v | — | — | — | 0 |
| 1506_Flammer (10,253,336) | 11 / 36,932 / 54,526 | 10,808v | 2,184v | — | — | — | 106 |
| 210_Undertaker_BigEvil_2003 (13,123,524) | 11 / 37,627 / 46,331 | 8,086v | — | — | — | 2,602v | 0 |
| 246_Mankind (10,750,572) | 8 / 26,984 / 36,296 | 11,948v | 2,270v | — | — | — | 120 |
| 312_CM_Punk (17,846,908) | 10 / 28,469 / 34,769 | 9,407v | — | — | — | 5,804v | 0 |
| 337_Vader (14,175,272) | 9 / 23,611 / 30,967 | 5,829v | 2,424v | — | — | 3,945v | 0 |
| 343_Brock_Lesnar (10,301,340) | 6 / 27,358 / 30,466 | 11,003v | — | — | — | 6,683v | 40 |
| 927_Raquel_Rodriguez (8,286,264) | 6 / 13,025 / 19,580 | 68v * | — | 361v | — | — | 169 |
| 958_Hulk_Hogan_2002_nWo (12,237,452) | 10 / 24,049 / 32,977 | 7,515v | — | 936v | 1,387v | 3,064v | 40 |

\* Raquel `M_Hair` is **68 verts / 64 tris** — not a full hairstyle; most likely a hair-tie/bun stub. Flagged suspect, needs an eye-check before anyone counts it as a hairstyle.
Full mesh lists per GLB (all measured): Hogan 109 — M_L_Kneepads, M_Glasses, M_R_Kneepads, M_Cap, M_Tights, M_Shoes, M_Tops, M_L/R_Wrist, M_U_Acce, M_Hair, M_Combinations. Rey — M_R/L_A_Acce, M_Mask, M_L/R_Wrist, M_Shoes, M_R/L_Elbowpad, M_Tops, M_Tights. Flammer — M_R/L_A_Acce (+A_Acce1 pair), M_Brassiere, M_Shoes, M_Tights, M_U_Acce, M_Mask, M_Jacket, M_Hair. Undertaker — M_Hair, M_Combinations, M_Bottoms, M_Outfit, M_Shoes, M_H_Other, M_L_Elbowpad, M_Tops_strapsDown, M_Tops, M_R/L_A_Acce. Mankind — M_Tops, M_R_A_Acce, M_Tights, M_L_Wrist, M_Hair, M_Mask, M_Shoes, M_R_Wrist. CM Punk — M_R/L_A_Acce, M_L/R_Kneepad, M_Underwear, M_Hair, M_Shoes, M_R_ElbowPad, M_Combinations, M_Jacket. Vader — M_R/L_A_Acce, M_Mask, M_Outfit, M_Hair, M_Combinations, M_Shoes, M_L/R_Kneepad. Brock — M_Hair, M_Combinations, M_R/L_A_Acce, M_Bottoms, M_Shoes. Raquel — M_R_Wrist, M_Shoes, M_Outfit, M_L_A_Acce, M_Glasses, M_Hair (68v). Hogan 958 — M_Hair, M_Combinations, M_R_A_Acce, M_Belt, M_Shoes, M_Cap, M_Tops, M_Glasses, M_Tights, M_L_A_Acce.

### 1.2 What Batch 1 actually supplies (category deltas vs baseline)

- **Masks: 0 → 4 meshes** — Rey Mysterio 2019 (2,842v), Flammer (2,184v), Mankind (2,270v), Vader (2,424v). First mask geometry in hand anywhere in the workspace.
- **Glasses: 0 → 3 meshes** — Hollywood Hogan (936v), Hulk Hogan nWo (936v — same asset reused, identical vert count), Raquel Rodriguez (361v). First glasses geometry in hand.
- **Caps/hats: 0 → 2 meshes** — `M_Cap` on both Hogans (1,387v each; 2,366 vs 2,365 tris — same asset). New CAS category in hand.
- **Hairstyles: 4 → 12 meshes** (8 new `M_Hair`; 7 full + Raquel's 68v stub). Rig-less (0 strand joints, J_Head-driven like Finn/Cass — transplantable by joints in principle): Undertaker, CM Punk, Vader. Rigged (strand joints, same transfer problem as Elias/Enzo): Hogan 109 (36), Flammer (106), Mankind (120), Brock (40), Raquel (169), Hogan 958 (40).
- **Beard/face-paint carrier `M_Combinations`: 4 → 10** (6 new: both Hogans, Undertaker, CM Punk, Vader, Brock). Beard-vs-face-paint assignment per mesh still UNVERIFIED — texture check still open (no `combinations_color.dds` in these packs, see §1.3).
- **Clothing/accessories (bonus, not appearance-face):** new `M_Tops`/`M_Tights`/`M_Outfit`/`M_Jacket`/`M_Brassiere`/`M_Belt` (Hogan 958 belt mesh, 1,182v) variants; `M_H_Other` second hair chunk on Undertaker (883v).
- **Donor pool: 4 → 14 characters** for mesh swaps (4 full BaseModel+Attire fighters + 10 attire-only).

### 1.3 Hard limits of Batch 1 (do not over-claim)

- **Attire-only files.** These 10 packs contain **only `Attire.mcd` — no `BaseModel.mcd`, no `.dds` textures (0 `.dds` in either RAR), no `.mtls`.** So there is **no `M_Head`, `M_Body`, `M_EYE`, or `M_TransB_eyelash` in any of the 10 GLBs.** Batch 1 supplies **zero** new skin tones, eye colors, eyelash variants, or body/head meshes.
- **Tattoos: still 0.** Tattoos live in `body_color.dds` / `M_Body` (BaseModel) — not in these packs. CM Punk / Brock / Undertaker tattoos are NOT in hand from this batch despite the characters being famous for them.
- **Face paint as a named part: still 0.** `M_Combinations` may carry it, but no texture file exists to prove which mesh is paint vs beard.
- **Eyebrows: still 0 independent.** No brow mesh in any of the 10 GLBs.
- **Scars/marks: still 0.** No scar mesh/texture.
- **Hair colors: still 0 named 2K values.** No `hair_color.dds` in these packs; hair tint is vertex COLOR_0 only.
- **No BaseModel = no face/head to wear the masks on.** Mask meshes exist, but the head they sit on (`M_Head`) is not in these packs — a mask swap still needs a recipient head from the 4 full fighters or the stock GLBs.

### 1.4 Extraction finding (tooling, for later lanes)

- **`7z` / p7zip 23.01 CANNOT extract these RARs: "ERROR: Unsupported Method".** Measured by `7z t`: Lightsaber Pack 59/76 entries error, Pimp Named Moves Pack 944/1,235, CleanSuds 9/14, GOO'S PATCH 2,433/2,942. Listing (`7z l`) works; extraction creates 0-byte files.
- **`bsdtar` (libarchive) CAN extract them** — all 10 `.mcd` extracted with sizes matching the listing exactly. Use `bsdtar -xf <rar> -C <dir> <exact-entry-path>` for this mega-batch. Do not re-try 7z on these files.
- **`/tmp` is full** — a bsdtar test into `/tmp/rartest` failed with "No space left on device" (CleanSuds.cak). Extract into `~/workspace/...` staging, never `/tmp`.

### 1.5 What the rest of the mega-batch holds (checked, not CAS)

- `2K26 Lightsaber Pack.rar` (14 MB, 76 entries): 3 weapon `.mcd` (Kylo Ren / Darth Maul / lightsaber) + 43 `.dds` (5 alt blade colors: Blue, Green, LightBlue, Purple, Yellow). **0 CAS appearance parts.**
- `CleanSuds - 7.rar` (914 MB, 14 entries): 7 `.arenaprofile` (Stardom arenas) + `CleanSuds.cak` + propmaps. **0 CAS appearance parts.**
- `T-MAX_X-H - JCW_Lunacy_2K26_arena_ShowAssets_and_weapons.zip` (2.1 GB, 11 entries): 1 `.arenaprofile` + 2 `.propmaps` + 1 `.cak` + audio. **0 CAS appearance parts.**
- `gm_construct_2k26.zip` (23 MB, 4 entries): 1 `.arenaprofile` + 1 `.cak`. **0 CAS appearance parts.**
- `ERAS '26 V4_20260705.sharesdb` (1,074 B): 13 arena HashIDs only. **0 CAS parts.**

## 2. BATCH 2 (VERIFIED, on disk) — MakeHuman community CC0 beards/moustaches

**Source:** MakeHuman Community asset packs, `bodyparts05` pack page — "A set of beards and moustaches shared under CC0" (5 assets, page-verified CC0, each asset's `packs/bodyparts05.json` entry also says `"license": "CC0"`).
**File:** `~/workspace/bannon-cas-appearance-pullin/makehuman-cc0/bodyparts05.zip` (6,616,507 B, 36 entries, `testzip` clean).
**Contents — 5 beard/moustache meshes, each with `.obj` + `.mhclo` + texture + `.mhmat` + thumbnail:**

| Asset | .obj verts / faces | Texture |
|---|---|---|
| culturalibre_faun_beard | 5,218 / 5,216 | brown.png |
| grinsegold_beard_sigmund_wip | 503 / 439 | Material_Diffuse_Color1_*.png (4 maps) |
| rehmanpolanski_beard_viking | 6,557 / 2,841 | BeardViking.png |
| rehmanpolanski_moustache_viking | 1,598 / 682 | MoustacheViking.png |
| wdg_scruffy_beard | 2,300 / 1,380 | beard2_texture-SMUDGE2.png |

**Category supplied:** beard / facial hair — first independently-named beard meshes in hand (all previous beard supply was the `M_Combinations` carrier inside 2K models, never a separately-named beard mesh).
**Quality caveat (do not hide):** these are MakeHuman-base `.obj` meshes (`.mhclo` "clothes" type), NOT 2K26-rigged. They need a refit/re-rig to the 2K26 `J_Head` skeleton before any CAS use, and they are low-poly/stylized — below the owner's 2K-quality bar as-is. They are variant *supply*, not drop-in 2K parts.

## 3. BATCH 3 (IN FLIGHT — background download, NOT verified yet)

MakeHuman Community CC0 packs, same source as Batch 2. Download pattern (verified from the `bodyparts05` mirror link): `https://files2.makehumancommunity.org/asset_packs/<pack>/<pack>_cc0.zip`. A background job started 2026-11-23 01:35 UTC is downloading these into `~/workspace/bannon-cas-appearance-pullin/makehuman-cc0/` with `curl -C -` resume; progress in `download.log` in that directory. **Server is slow (~60 KB/s observed) — `makehuman_system_assets.zip` was 31 MB of ~267 MB at 01:38 UTC, so the full set will take on the order of an hour; do not claim any of these until each zip passes `testzip`.**

| Pack | Expected contents (per its pack page, NOT verified until downloaded) | Category it would supply |
|---|---|---|
| makehuman_system_assets (~267 MB) | System hair (afro01, bob01/02, braid01, long01, ponytail01, short01–04…), eyebrow001, eyelashes01, eyes, teeth, skins — all CC0 | Hair variants, eyebrows (first independent), eyelashes (new variants), eyes, teeth, skins |
| hair01 (12 MB partial) | Mostly low-poly and stylized hair, CC0 | Hair variants |
| eyebrows01 (5.9 MB partial) | High-res eyebrows by Mindfront, CC0 | Eyebrows (first independent) |
| eyelashes01 | High-res eyelashes by Mindfront (page lists it under the eyebrows heading — verify on download), CC0 | Eyelash variants |
| masks01 | A set of masks, CC0 | Mask variants (non-2K) |
| glasses01 | A set of glasses, CC0 | Glasses variants (non-2K) |
| skins01 / skins02 / skins03 | Natural female / natural male / non-natural skins, CC0 | Skin tones/textures |
| hats01 | Hats and caps, CC0 | Hat variants |
| system_hair_materials01 | Extra materials for system hair, CC0 | Hair colors |

**Partial files on disk (truncated by an exec timeout, being resumed by the background job — do NOT use until `testzip` passes):** `makehuman_system_assets.zip` (~31 MB of ~267 MB), `hair01.zip` (12,087,947 B), `eyebrows01.zip` (6,135,808 B). Resume command: `curl -C - -o <pack>.zip https://files2.makehumancommunity.org/asset_packs/<pack>/<pack>_cc0.zip`.
**CC-BY packs deliberately NOT pulled:** Hair 02, Hair 03, Bodyparts 06 (beards/moustaches), Glasses 02, Masks 02 — CC-BY needs a credits screen; they stay as a separate optional pull, not in this CC0 batch.

## 4. Other CC0 sources checked (not pulled — why)

- **Quaternius Universal Base Characters** (quaternius.itch.io/universal-base-characters, CC0): 6 base models, **20 hairstyles** mix-and-match, customizable eye/skin color; per-asset listing shows Eyebrows Female/Regular, Hair Beard, Hair Buns, Hair Buzzed (M/F), Hair Long, Hair Simple Parted. **Not downloaded:** the free Standard edition is behind itch.io / Google Drive and needs a browser-session download (per the officelapse CREDITS.md mirror note); also low-poly stylized, same quality caveat as MakeHuman. Next pull needs a browser agent, or the GitHub mirror `deepak982/officelapse` (which redistributes the Standard-edition hair GLBs under CC0 — 6 hair files listed there, unverified here).
- **BlendSwap "Ultimate Hairstyle Pack"**: 10 styles, but only 1/10 is free on BlendSwap and the full pack is paid on Blender Market — **not a free batch, not pulled.**
- **Meshy AI-generated hairstyles**: listed as CC0 for community models, but AI-generated and the same page says the free plan is CC BY 4.0 — license conflict + below the quality bar. **Not pulled.**
- **Evalynn Seamless Skin Textures (itch.io, free, 336 textures / 7 palettes)**: free for commercial games but **not CC0** — "cannot resell, repackage, or include the original textures as standalone assets in any asset pack." **Not pulled** — license conflicts with shipping textures in Bannon.
- **Penny's Body Tattoo (Gumroad, $0)**: 1 tattoo mask texture for a VRChat base, credit required, no reselling the texture alone. **Not pulled** — 1 texture, wrong base, license friction.
- **Texture Ninja (CC0, 5,000+ textures)**: surfaces/reference photos, no face/tattoo/scar content found. **Not applicable.**

## 5. Still missing — exact supplier file/pack per gap

| Missing | Exact supplier (file/pack that would supply it) |
|---|---|
| Tattoos (any) | 2K26 `BaseModel.mcd` + `body_color.dds` per stock character — **80 stock GLBs / 936 charIds, repo-only (PRs #358–#367), 0 on disk**; or the 2,000 Create-An-Image slots with a tattoo image file — none in hand. SDB proves the category exists: `FACE TATTOO`, `FACE PAINT & FACE TATTOO` in `bannon-cas-sdb-eng.json`. |
| Scars / marks | 2K26 CAS category `MARKS & SCARS` (SDB string id 48492991, ENG.strings.json) — supplier is the Island `CASPartsRegistry` 4 files (per-category split never run) + stock GLB `body_color.dds`/`head_color.dds` texture check. No scar file in hand anywhere. |
| Face paint (named parts) | Island `CASPartsRegistry` 4 files + SDB format strings `Body Paint Front / Back / Arms / Legs %03d`; the `M_Combinations` texture check (`combinations_color.dds` — Enzo only in hand) to prove which carrier mesh is paint. No named face-paint part file in hand. |
| Eyebrows (independent, 2K) | Island `CASPartsRegistry` 4 files; SDB `Eyebrows %03d`, `LEFT EYEBROW`, `RIGHT EYEBROW`. CC0 fallback is Batch 3 `eyebrows01` (in flight, unverified). |
| Eyelash variants (beyond 1/model) | Stock GLBs (80, repo-only) for 2K variants; CC0 fallback is Batch 3 `eyelashes01` (in flight, unverified). |
| Eye color (named values) | Stock GLBs + `eye_color.dds` per stock character (repo-only); SDB has only 3 eye-color mentions, no value list. |
| Skin tones (named values) | Stock GLBs + `body_color.dds`/`head_color.dds` per stock character (repo-only); 40+ body templates is 2K26 structure only, values not in hand. CC0 fallback is Batch 3 `skins01/02/03` (in flight, unverified). |
| Hair colors (2K named values) | SDB `HAIR COLOR`, `FACIAL HAIR COLOR`, `TWO TONE HAIR COLOR` strings only — no value table; supplier is the Island `CASPartsRegistry` 4 files. CC0 fallback is Batch 3 `system_hair_materials01` (in flight, unverified). |
| Per-category 2K26 part totals | Island `CASPartsRegistry` 4 files (`assets/data/godwithin/island/` on main — counts only in hand) + grep of the decoded 2K26 SDB strings (714,104 strings, repo PR #227) + decode of the 82/83 unparsed CAS screens (only `CAS_Screens.jsfb`, 332 strings, parsed). |
| DLC parts (14 SF Elite + 6 S6) | Street Fighter Elite Pack DLC + Ringside Pass Season 6 — **paid, owner call required; do NOT buy.** Names captured: Ryu Top/Pants/Headband/Gloves, Bison Top/Pants/Cape/Boots, Akuma Neckbeads, Vega Mask, Chun-Li Wristbands/Hair Buns/Dress/Boots (14 of 15 announced — 15th name not captured, do not invent). |
| Body/face morph sliders | No mechanism exists — **0 morph targets in any GLB** (4 original + 10 new, all checked). Supplier would be authored morph targets per model or a 2K26 morph-table decode. |
| Beard-vs-face-paint proof | Visual/texture check of `combinations_color.dds` per model (Enzo only in hand) + string-ID → mesh-region mapping inside `M_Combinations`. Now 10 carriers to check instead of 4. |

## 6. Landing plan (for the landing lane — this lane did NOT land anything)

- **Batch A (text + small binaries, GitHub-connector feasible):** this file + the 10 new GLBs (18 MB total, `~/workspace/bannon-cas-appearance-pullin/glb/`) + `bodyparts05.zip` (6.6 MB). Do NOT land the 114 MB of raw `.mcd` files or the RARs.
- **Batch B (needs a git-authed machine / LFS / Release):** nothing new here — the `.mcd` files stay in workspace staging.
- **Batch 3 (MakeHuman) lands only after each zip passes `testzip`** — check `download.log` in `~/workspace/bannon-cas-appearance-pullin/makehuman-cc0/` first; the background job may still be running.
- **Before any landing:** eye-check renders of the 4 new masks, 3 glasses, 2 caps, and Raquel's 68v `M_Hair`; re-run the CAS swap brick tests against the 14-character donor pool (rig-less hair: Finn, Cass, Undertaker, CM Punk, Vader — 5 transplantable; rigged hair still refuses cross-model).
- **Repo search note:** no CAS-appearance batch PR was opened by this lane; the 10 new GLBs are workspace-only until a landing run files them.
