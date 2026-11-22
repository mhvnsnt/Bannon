# Model-Upgrade Sourcing — Bannon verify-and-complete

**Lane:** model-upgrade-sourcing · **Date:** 2026-11-19/20 · **Target list:** model-coverage lane
(`lanes/model-coverage/model_coverage.json`, 481 entries; HIGH 4, MEDIUM 4, LOW 127,
UNDECODABLE 344, PENDING 1, NONE 1; **upgrade_needed 471**, needs_model 2).

**Method (Mars):** build each upgrade from a MIX of parts from ALL games (including
Tekken) + ALL character-creation stuff (2K creation suite, No Mercy CAW pool, XIX CAW
catalog, Fire Pro parts) + any modded/high-quality models of those guys on the internet.
Old-school models are KEPT as attires; the best version is the default.

**Data files (this lane):** `manifests/parts_catalog.json` (per-wrestler parts map, all 481)
· `manifests/internet_models.json` (internet finds + community leads).
Same files land in Bannon under `assets/reference/model-upgrades/` (see PR).

![Parts proof — 2K19 Rock GLB vs XIX Triple H OBJ vs WMXIX CAW part](renders/upgrade-parts-proof.png)
*Visual proof (rendered from the actual files in-hand, trimesh + matplotlib — no Blender
in this sandbox). Left: WWE 2K19 Rock GLB, 25,026 verts — the high-poly modern base body.
Middle: WrestleMania XIX Triple H OBJ, 499 verts — GC-era strip mesh, sparse by comparison.
Right: one WMXIX CAW upper-body part, 68 verts — one of 1,141 creation parts. The gap
between the left panel and the other two is exactly why the upgrade matters.*

## Headline numbers

| | |
|---|---|
| Wrestlers needing an upgrade | **471** of 481 |
| With at least one internet find | **53** |
| With internet CAW data **obtained** (in-hand) | **35** |
| With high-quality 2K Community Creations in-game | **23** |
| MEDIUM (4) with internet CAW data | **4 of 4** (all four are on the SmackDown 2 memcards) |
| Hidden 25 with internet finds | **15 of 25** |
| Parts in the generic pools | **1,141** XIX CAW OBJs · **3,586** No Mercy fragments · **2,470** VPW2 fragments · **2** 2K19 GLB bodies · **5** Tekken 7 FBX models · **9,410** XIX PNG textures |

## Task A — Parts catalog

### The generic pools (usable for ANY wrestler's upgrade)

| Pool | Count | Format | Where it lives | Usability |
|---|---|---|---|---|
| WMXIX CAW parts | 1,141 OBJs (1,128 with geometry) | OBJ strips, 287k verts total | western-heart `w6/wmxix-caw-mesh`, PR #1772 | Real creation parts (Face 153, Hair 153, Upper_Body 476, Lower_Body 120, Gears 140, Gloves 48, Shoes 50, Elbow/Knee/Wrist 52). GC-era low-poly; needs re-rig to Bannon's skeleton |
| WMXIX CAW textures | 5,613 PNGs | PNG | western-heart `w6/wmxix-textures`, PR #1773 | Face/attire texture donors |
| WMXIX wrestler textures | 3,797 PNGs, 77 slots | PNG | same PR #1773 | Only slot 000 (Triple H) identified |
| WMXIX wrestler models | 126 OBJs, 78 slots | OBJ (re-triangulated strips) | western-heart `w6/wmxix-clips-arenas-hhh`, PR #1774 | Only slot 000 confirmed; other 77 slots unidentified — one may match a 481 wrestler once identified |
| No Mercy fragments | 3,586 | OBJ fragments (max 63 verts, avg 23) | western-heart main `teardown/wwf-no-mercy/models/` | Micro-fragments: body_parts 220, face 48, attire_parts 1, unlabeled 2,445. Parts reference after assembly work. 4 assembled GLBs exist (Angle, Rhyno, RVD, Austin) |
| VPW2 fragments | 2,470 | OBJ fragments (max 64 verts, avg 23) | western-heart `muse/jp-sourcing` `teardown/virtual-pro-wrestling-2/models/` | Face/head/neck 120 each, mask parts 77, hands 54, ring_attire 12. Per-wrestler build blocks; full-body part-selection table is an open gap |
| 2K19 GLB bodies | 2 | GLB (glTF 2.0, no textures) | Bannon PR #121 `assets/reference/wwe2k19/` | ch10002 (likely Rock, 25,026 verts / 45,099 tris, 421 joints) + ch10102 (likely Austin, 28,129 verts / 49,308 tris, 433 joints). **The generic high-poly male heavyweight base bodies** — re-skin/re-proportion for any wrestler. +1 animated GLB (kick3, 110 frames) |
| 2K19 CAW data | 641 files | 597 DDS + 34 .bin + 5 .cnpc/.cnct | Bannon PR #121 `extracted/edit/` | Textures usable; 2 body .bin (22.7 + 23.4 MB) + 24 fullbody_type .bin likely hold CAW body geometry — NOT yet converted |
| Tekken 7 FBX | 5 models | FBX (+ textures) | western-heart `assets/tekken7-models` | King (heavyweight build, 964 KB FBX + 74 textures), Steve Fox (boxer), Asuka, Eddy, Xiaoyu (zips 17–35 MB). Real high-poly reference/bodies |
| 2K22 .mdl | 73 characters, 92 .mdl in bf02 | .mdl + .mtls + hair_ywa | Oracle VM `/data/alt-sources/wwe2k22/` (bf00–02) | NOT yet converted to GLB (separate queued job). No CAW/edit dirs in bf00–02. No AJPW legends, no Big Show in bf00–02 |
| KoC2 raw | ~6,413 .mdl, 23,537 raw .bin | raw, undecoded | VM `/data/koc2/` (2.7 GB) | Geometry NOT decoded — needs VIF interpreter + per-wrestler mapping (decoder lane). 401 of 481 have a KoC2 model |
| Fire Pro | — | sprite-based | VM `/data/alt-sources/firepro/` (4.8 GB) | **NO 3D parts.** Contributes creation-system design + Workshop edit data (appearance params, moves, CPU logic) only |

### Build recipes by tier

- **HIGH (4)** — 2K22 `.mdl` in hand. Convert to GLB (queued job), keep older versions as
  attires. Vader #11, Andre #98, Umaga #184 complete (baseModel + attire); Nakamura #297
  partial (WM33 attire only, no baseModel — likely bf03–07).
- **MEDIUM (4)** — No Mercy regular-roster defs. Assemble from the NM fragment pool +
  XIX CAW parts. All four also have SmackDown 2 memcard CAWs (appearance recipes in hand).
  Face OBJs are generic ("[Face] Male N") — exact per-wrestler face unmapped.
- **LOW (127)** — VPW2 low-poly in hand (kept as attire). Upgrade = 2K19 GLB base body
  (re-proportioned to the wrestler's VPW2 height/weight) + XIX CAW parts (face/hair/attire)
  + Tekken FBX reference + internet CAW recipe where one exists (27 of 127 have one).
  51 of the 127 also have a KoC2 model (attire once decoded).
- **UNDECODABLE (344)** — KoC2 model exists but geometry is unreadable. Two paths:
  (a) rebuild from KoC2 appearance data + VPW2/XIX parts (same recipe as LOW, minus the
  VPW2 reference model); (b) wait for the KoC2 decoder lane. 21 of 344 have internet finds.
- **PENDING (1, Big Show #7)** — no model in hand; 2K20 + 2K19 batch 2 queued. Meanwhile
  build from the 2K19 GLB base body (scaled up — Big Show is 7ft) + XIX CAW parts.
- **NONE (1, Raven #2)** — no model anywhere. Cheapest route: WCW/nWo Revenge (N64, AKI
  pipeline transfers). Meanwhile build from the 2K19 GLB base body + XIX CAW parts.
- **Originals (#101–132, 32 entries)** — blank VPW2 CAW templates, no real counterpart.
  Upgrade is a design decision, not sourcing. They still get the full generic pools.
- **Same-person groups** — a variant borrows its model person's upgrade path (e.g. the
  11-entry Mutoh/Muta group #54, #57, #152, #164, #266–270, #396, #467; Taka #75↔#480;
  Hashimoto #18/#216/#217/#393/#394/#395). The catalog records `same_person_borrow` per entry.
- **Model references (5)** — #142 Axe Dugan → Hogan, #166 Kane Harlock → Shamrock,
  #182 Giant Roshumov → Andre, #194 Saber → Vader, #204 Dick Slender → Flair. These do
  NOT inherit their model's model — upgrade references only.

### Hidden 25 — per-wrestler parts + internet

| # | Wrestler | Tier | In hand | Internet finds | Upgrade plan |
|---|---|---|---|---|---|
| 1 | Jun Izumida | LOW | VPW2 + KoC2 | — | 2K19 base + XIX CAW; KoC2 ref when decoded |
| 2 | Raven | NONE | nothing | — | Revenge route (cheapest); meanwhile 2K19 base + XIX CAW |
| 3 | Atsushi Onita | LOW | VPW2 only | ✅ memcard CAW (JAPAN MISC) | Memcard recipe + 2K19 base + XIX CAW |
| 4 | Jinsei Shinzaki | LOW | VPW2 only | ✅ memcard CAW (×4 memcards) + Mr.AG 2K19 CAW | Memcard recipe + 2K19 base; Mr.AG save hunt via browser agent |
| 5 | Hiroyoshi Tenzan | LOW | VPW2 + KoC2 | Texture Encyclopedia (dead link) | 2K19 base + XIX CAW; textures if encyclopedia recovered |
| 6 | Genichiro Tenryu | LOW | VPW2 + KoC2 | ✅ memcard CAW (×3) + Texture Ency. + HCTP moveset | Memcard recipe + 2K19 base + XIX CAW |
| 7 | Big Show | PENDING | nothing | — | 2K20/2K19 queued; meanwhile 2K19 base scaled up + XIX CAW |
| 8 | Jun Akiyama | LOW | VPW2 + KoC2 | Fire Pro collections (both) + Texture Ency. + HCTP | Fire Pro edit data (obtainable) + 2K19 base + XIX CAW |
| 9 | Akira Taue | LOW | VPW2 + KoC2 | 🎮 Yuichiro 2K26 CC + Fire Pro (both) + Texture Ency. + Mr.AG 2K19 + FP Returns head 072 | **Best path: Yuichiro's 2K26 CC** (highest quality known); Fire Pro + memcard-style recipe as backup. No memcard CAW — Taue is NOT in the Inspired Patch |
| 10 | Bruiser Brody | LOW | VPW2 only | — (attributes request only) | 2K19 base + XIX CAW; Tekken King FBX as big-man reference |
| 11 | Vader | HIGH | 2K22 .mdl (base + attire) | HCTP moveset | Convert .mdl → GLB; done after conversion |
| 12 | Kenta Kobashi | LOW | VPW2 + KoC2 | 🎮 Yuichiro 2K26 CC + ✅ memcard CAW + Fire Pro (both) + Texture Ency. + Cawctionary III CAW + face texture + Scribd 2K19 slot 413 + 2K22 CC (video) + HCTP + FP Returns head 081 | **Most-covered wrestler in the hunt (11 finds).** Yuichiro CC is the quality bar; memcard recipe in hand; Cawctionary face texture retrievable via browser agent |
| 13 | Mitsuharu Misawa | LOW | VPW2 + KoC2 | 🎮 Yuichiro 2K26 CC + MassiveFiend 2K26 CC + ✅ memcard CAW + Fire Pro item 1527220454 + Fire Pro collection + Texture Ency. + Scribd 2K19 slot 477 + 2K22 CC (video) + HCTP + FP Returns head 071 | **11 finds.** Yuichiro CC is the quality bar; memcard recipe in hand; Fire Pro Misawa edit obtainable via SteamCMD |
| 14 | Satoshi Kojima | LOW | VPW2 + KoC2 | Texture Encyclopedia (dead link) | 2K19 base + XIX CAW; textures if encyclopedia recovered |
| 15 | Kendo Ka Shin | LOW | VPW2 + KoC2 | — | 2K19 base + XIX CAW (mask parts from VPW2 mask pool) |
| 16 | Kazuo Yamazaki | LOW | VPW2 + KoC2 | — | 2K19 base + XIX CAW |
| 17 | Masahiro Chono | LOW | VPW2 + KoC2 | 🎮 Yuichiro 2K26 CC + ✅ memcard CAW (×2) + Texture Ency. | Yuichiro CC (Musketeer) + memcard recipe in hand |
| 18 | Shinya Hashimoto | LOW | VPW2 + KoC2 | 🎮 Yuichiro 2K25 CC + ✅ memcard CAW + Texture Ency. + HCTP | Yuichiro CC + memcard recipe in hand |
| 19 | Akira Maeda | LOW | VPW2 only | — | 2K19 base + XIX CAW |
| 20 | Toshiaki Kawada | LOW | VPW2 + KoC2 | 🎮 Yuichiro 2K25 CC + ✅ memcard CAW (×2, incl. NEW IN 1.4) + Fire Pro (both) + Texture Ency. + Mr.AG 2K19 + 2K22 CC (video) + HCTP + FP Returns head 052 | **9 finds.** Yuichiro CC + memcard recipe in hand |
| 21 | Hayabusa | LOW | VPW2 only | ✅ memcard CAW (×2) + Texture Ency. + Mr.AG 2K19 + 2K25 CC | Memcard recipe + 2K25 CC in-game |
| 22 | Mil Mascaras | LOW | VPW2 only | — | 2K19 base + XIX CAW (mask parts from VPW2 mask pool) |
| 23 | Great Sasuke | LOW | VPW2 only | ✅ memcard CAW (×3) + Mr.AG 2K19 CAW | Memcard recipe in hand (mask parts from VPW2 mask pool) |
| 24 | Shinjiro Ohtani | LOW | VPW2 + KoC2 | — | 2K19 base + XIX CAW |
| 25 | CIMA | LOW | VPW2 only | — | 2K19 base + XIX CAW |

✅ = CAW data obtained and in-hand · 🎮 = high-quality Community Creation in-game (extraction TBD)

## Task B — Internet hunt

### OBTAINED — SmackDown 2 Inspired Patch 1.4 memory cards

Downloaded from MediaFire (verified 2026-11-19/20, 140.5 MB RAR) and extracted. The RAR
also contains a 712 MB patched `.bin` (whole-game binary) — **NOT extracted, NOT committed**.
What we keep: **9 PS1 memory cards (128 KB each) + roster list + ReadMe**, now in Bannon
in this PR under `assets/reference/model-upgrades/inspired-patch-1.4/`.

Each memcard holds CAW save data (appearance params + movesets) — the exact appearance
recipe for each wrestler, viewable in 3D in DuckStation. **35 of the 481** have a CAW on
these cards, including **all four MEDIUM wrestlers** (Taka ×2, D'Lo, Buchanan) and 10 of
the hidden 25. The cards also hold ~40 more CAWs NOT in the 481 (Hogan, Flair, Sting,
Jericho, Goldberg, Kane, Undertaker, Chyna, Lita, Trish, Stephanie, …) — bonus material.

| Memcard | 481 wrestlers on it |
|---|---|
| AJPW | Misawa, Kobashi, Kawada, Tenryu, Hayabusa, Shinzaki, Tsuruta, Fuyuki, Choshu, Hansen |
| NJPW | Inoki, Tenryu, Muta, Sasuke, Shinzaki, Chono, Ogawa, Choshu, Hashimoto, Fujinami |
| JAPAN MISC | Onita, Tenryu, Muta, Sasuke, Hayabusa, Shinzaki, Fuyuki, TAKA Michinoku |
| NEW IN 1.4 | Kawada, Sasuke, Shinzaki |
| WCW | Chono, Muta |
| WWF 1999-2000 (1) | TAKA Michinoku |
| WWF 1999-2000 (2) | Bull Buchanan, D'Lo Brown |
| WWF 2001+ / WWF WOMEN | (no 481 members — WWF/WCW names only) |

Source: `https://www.mediafire.com/file/anjxfzyznsvtkc5/WWF_SmackDown%21_2_-_Inspired_Patch_1.4.rar/file`
(by Inspired, smackdown2modded@gmail.com). The 2K19/2K22/2K25/2K26 finds below are the
higher-quality versions; the memcards are the ones actually IN HAND today.

### IN-GAME ONLY — WWE 2K Community Creations (23 entries)

The highest-quality models of the AJPW legends known to exist live as Community Creations
inside 2K26/2K25/2K22. They download in-game only (need the game running + a platform
account), and **no verified path exists yet to extract a CC's 3D data into Bannon**
(PC 2K26 + save-extraction tooling is hypothetical; Mars owns 2K26 on Xbox only, where
saves aren't easily extractable). Recorded as the quality bar + a follow-up job.

| Creator / find | Wrestlers (481) | Game | Source |
|---|---|---|---|
| **Yuichiro** (@Tarokiti9191, 11K followers) — Four Pillars + Three Musketeers + Liger | Misawa, Kobashi, Kawada, Taue, Chono, Hashimoto (+5 variants), Mutoh, Liger | 2K26 (Misawa 2K24, Kawada/Hashimoto 2K25) | CC in-game · https://ko-fi.com/ccyuichiro (403 to curl — **needs browser agent** to check free vs paid) |
| MassiveFiendUlt kevin-0538 — Misawa (Diamond rank) | Misawa | 2K26 | CC in-game · facebook.com/MegaChrisJ (post 2026-06-13) |
| MisterFiendx — Suzuki, Terry Funk | Minoru Suzuki (×3 entries), Terry Funk (×2) | 2K26 | CC in-game · instagram.com/misterfiendx |
| ShabbyGamer video — 2K22 CC versions exist | Misawa, Kobashi, Kawada, Choshu (×2) | 2K22 | CC in-game · YouTube |
| Creator "Misawa" — Tsuruta + Hayabusa | Jumbo Tsuruta, Hayabusa | 2K25 | CC in-game (PS5/XBSX\|S) |

### OBTAINABLE — Fire Pro Workshop (edit data, not 3D)

| Item | Wrestlers | Status |
|---|---|---|
| Item 1527220454 "[DLC] Mitsuharu Misawa" (17,865 B, 24 subs) | Misawa | Obtainable via SteamCMD `workshop_download_item 564230 1527220454` (needs a machine with SteamCMD + disk — VM frozen, sandbox Steam blocked) or via browser agent on steamworkshopdownloader.io (JS-gated; direct endpoint probing failed) |
| Collection 1108457966 "AJPW 1990-1992" | Misawa, Kawada, Taue, Kobashi, Akiyama (early-90s) | Same path, per-item downloads |
| Collection 1108381588 "AJPW 1998-2000" | Kobashi, Akiyama (late-90s), Kawada, Taue | Same path, per-item downloads |

37 of the 481 have a Fire Pro Workshop route recorded in the coverage JSON. Fire Pro
edit data is appearance params + moves + CPU logic — reference for the build, not 3D parts.
Fire Pro Returns built-in edit heads (sprites): 052 Kawada, 071 Misawa, 072 Taue, 081 Kobashi.

### DEAD LINK — Smacktalks Complete Texture Encyclopedia

Topic 68599 (RaVeN_1515, 2017): 17 games, 400+ wrestlers, ~2.5 GB of face + attire
textures — covers all five priority legends + Tenryu, Tenzan, Chono, Hashimoto, Kojima,
Hayabusa (23 of the 481). **The download link is dead** (thread comments Mar–Dec 2025:
"File is in trash?", "link is broken"). This is the single most valuable texture source
for the upgrades if recovered — **needs browser agent** (mirrors/re-uploads/author contact).

### LOGIN-GATED — needs a browser agent

| Item | What is believed to be there | URL / location |
|---|---|---|
| ResHax skstylez — KoC2 Model Format + TIM2 Compression | KoC2 head models converted to OBJ (`KOC2Models.zip`), compression scripts (`File1_mdl.zip`). Directly relevant to decoding the VM's 23,537 raw KoC2 `.bin` files | https://reshax.com/profile/12254-skstylez/ |
| Mr.AG CAW thread (smacktalks, 2K19) | Taue, Kawada, Hayabusa, Shinzaki, Sasuke, Liger, Great Muta late 80s — 2K19 CC servers shut down 2022, save files only | smacktalks.org forums |
| RebelYellPain Puroresu CAWS (smacktalks) | Manami Toyota uploaded; Misawa/Kobashi planned (asterisked) | smacktalks.org forums |
| GrreatMatu Puroresu Caws (smacktalks) | Takayama + Inoki uploaded (2K19 CC, dead servers) | smacktalks.org forums |
| Cawctionary III (smacktalks topic 46069) | Kobashi CAW (Itachi4937) + Kobashi face texture (S1ckch1), 2K14-era | smacktalks.org/forum/topic/46069-cawctionary-iii/ |
| prowrestlingmods.io (2K26 mod site) | 2K26 mods; site is a JS SPA, API probing failed — search for the AJPW names | https://prowrestlingmods.io |
| Yuichiro's Ko-fi | Free vs paid check for the CC download links | https://ko-fi.com/ccyuichiro |
| CAWSUSHI textures (Patreon) | CAW textures — free vs paid check | https://www.patreon.com/cw/CAWSUSHI |
| Defract's CAWmunity Discord | CAW community hub (26K followers) | via x.com/Defract |
| AKI/VPW2 Discords: VPW2 Freem, AKI Outsiders, MPire Mall | VPW2 modding community (names from low-trust page — corroborate) | Discord (login-gated) |
| Scribd 2K19 slot list (slots 413 Kobashi / 477 Misawa) | Implies injected 2K19 mod packs with Kobashi/Misawa exist — trace the pack | https://www.scribd.com/document/618135086/WWE-2k19-slot-list |

### PAID — needs Mars's word

| Item | Price | Note |
|---|---|---|
| Retro Diva Mods (kelly658, Patreon): No Mercy Stephanie McMahon 2K26 model | Not stated in post ("PAID MEMBERS") | Stephanie McMahon is **not** in the 481 — listed for completeness; needs browser agent to confirm price + format before any decision |
| CAWSUSHI textures (Patreon) | Unknown — check first | May be free; needs browser agent to check before it counts as paid |
| Bantam (Patreon): Lio Rush 2K26 CAW | Paid Patreon | Lio Rush not in the 481; quality-bar creator lead only |

**Nothing was bought.** No paid model of any 481 wrestler was found for sale as a
downloadable 3D file — the only paid items are Patreon-gated CAWs/textures.

### Ruled out / negative results (so nobody re-hunts them)

- **AEW Fight Forever:** no CAW upload/download at all (local-only creations).
- **Sketchfab:** no Misawa/Kobashi/Kawada wrestler models. Generic free bases exist
  (CC-BY sumo/wrestler bodies) — reference only, needs a free account to download.
- **The Models Resource:** no N64 wrestling models (no VPW2/No Mercy/KoC2 entries).
- **Nexus Mods:** 5 WWE 2K22 mods total — negligible.
- **2kmodz.com / Pastebin 2K19 list:** no AJPW names found.
- **2K26/2K25 on the VM:** 2K26 extraction is another lane's job (FitGirl v1.06 complete,
  bakedfile01 extracted); no 2K26 models exist yet anywhere in our sources.

## What needs a browser agent (checklist for the parent)

1. prowrestlingmods.io — search for Misawa/Kobashi/Kawada/Taue/Akiyama (+ all 481 names).
2. Texture Encyclopedia — find a live mirror/re-upload or contact RaVeN_1515.
3. Yuichiro's Ko-fi — free vs paid? Any direct download links?
4. ResHax skstylez — pull `KOC2Models.zip` + `File1_mdl.zip` + scripts (feed the KoC2 decoder lane).
5. Cawctionary III — retrieve the Kobashi CAW + face texture.
6. Mr.AG / RebelYellPain / GrreatMatu threads — any surviving 2K19 save files?
7. CAWSUSHI Patreon — free or paid?
8. Retro Diva Mods Patreon — price + format for the Stephanie 2K26 model.
9. Defract's CAWmunity Discord + AKI/VPW2 Discords — ask for AJPW legend models/CCs.
10. Steam Workshop downloader — pull Fire Pro item 1527220454 + the two AJPW collections
    (or do it via SteamCMD on a machine with disk space).
11. Scribd 2K19 slot list — trace the WrestlePlus/X-Packer mod pack with Kobashi/Misawa.

## What needs Mars's word

- **Paid items:** none of the 481 currently has a paid model for sale as a downloadable
  file. The only paid-adjacent items are Patreon-gated (Retro Diva Stephanie — not in the
  481; CAWSUSHI — free/paid unknown). No purchase recommended; re-check after the browser
  agent confirms prices.
- **2K Community Creation extraction:** the best Misawa/Kobashi/Kawada/Taue models known
  exist only inside 2K26 as CCs. Getting their 3D data out needs PC 2K26 + save tooling
  (Mars owns 2K26 on Xbox only). Decision needed: pursue the PC route, or build the
  upgrades from the memcard recipes + 2K19 base bodies and treat the CCs as visual reference.

## Honest gaps

- **No high-quality 3D model file of any AJPW legend was obtained as a downloadable file.**
  The best ones (Yuichiro's 2K26 CCs) are locked inside the game. What IS in hand: PS1-era
  CAW recipes (memcards), Fire Pro edit data (obtainable), and the generic high-poly base
  bodies (2K19 GLBs, Tekken FBX) to build on.
- **KoC2 geometry is still unreadable** — 401 wrestlers' best-version data is locked behind
  the VIF interpreter + mapping work (decoder lane).
- **2K22 `.mdl` → GLB conversion is a separate queued job** — the 4 HIGH models aren't
  usable GLBs yet.
- **2K26/2K25/2K24/2K23 models don't exist in our sources yet** — the extraction lane is
  working 2K26; the rest are queued. Re-check the 481 against each game as it lands
  (bf03–07 for 2K22 may hold Nakamura's baseModel).
- **10 of the hidden 25 have no internet find at all** (Izumida, Raven, Big Show, Brody,
  Ka Shin, Yamazaki, Maeda, Mascaras, Ohtani, CIMA) — their upgrades are pure part-mix builds.
- **No Mercy face mapping + VPW2 body-part selection are open gaps** in the source data —
  the pools are fragment-level and need assembly work before they yield finished models.
- **Discord servers were not visited** (login-gated, no live browser in this lane) — the
  2K modding Discords may hold exactly the models we're hunting; that's the browser agent's job.

## Files obtained (staged in this lane + in the PR)

Lane dir: `~/workspace/bannon-verify-and-complete/lanes/model-upgrade-sourcing/`

| File | Size | In PR? |
|---|---|---|
| `downloads/inspired-patch-1.4/memcards_1.4/` (9 .mcd + roster txt + ReadMe) | 1.2 MB | ✅ |
| `downloads/wmxix_hhh_000.obj` (XIX Triple H, slot 000) | 19 KB | ✅ |
| `downloads/wmxix_caw_upperbody_c5.obj` (WMXIX CAW part) | 2 KB | ✅ |
| `downloads/ch10002_0000_rock.glb` + `ch10102_0000_austin.glb` (2K19) | 2.2 + 2.4 MB | Referenced, not duplicated (already in Bannon PR #121) |
| `downloads/smackdown2-inspired-patch-1.4.rar` (contains 712 MB patched .bin) | 140.5 MB | ❌ NOT pushed — whole-game binary inside; kept in lane dir only |
| `renders/upgrade-parts-proof.png` | 205 KB | ✅ |
| `manifests/parts_catalog.json` + `manifests/internet_models.json` | 739 + 21 KB | ✅ |
| `build_catalog.py` (rebuilds the manifests from the coverage JSON) | — | ✅ (lane dir; also in PR for reproducibility) |

## Sources verified by reading real files (not summaries)

- Coverage JSON: `lanes/model-coverage/model_coverage.json` (481 entries, read in full).
- 2K19: Bannon PR #121 branch `muse/w4-2k19-glb` (INDEX.csv 1,673 files, 49 GLBs);
  PR #141 arenas. GLBs downloaded + verified `glTF binary model, version 2` + rendered.
- 2K22: VM `/data/alt-sources/wwe2k22/` read-only SSH inventory (bf00–02 listings + manifests).
- 2K26: VM `/data/2k/extracted/2k26/` read-only listing; sourcing-lane report read in full.
- XIX: western-heart branches `w6/wmxix-caw-mesh` (PR #1772), `w6/wmxix-textures` (#1773),
  `w6/wmxix-clips-arenas-hhh` (#1774); CAW manifest + files.tsv fetched and counted.
- No Mercy / VPW2: western-heart manifests counted (3,586 / 2,470 models).
- KoC2: western-heart `muse/koc2` (text/data only, no meshes); VM `/data/koc2/` listing.
- Fire Pro: western-heart `teardown/firepro/README.md` ("sprite-based"); VM listing.
- Tekken 7: western-heart `assets/tekken7-models` (King FBX + 4 zips); Bannon
  `tekken_manifest.json` (383 clips, no meshes).
- Internet: MediaFire download verified (RAR v5, memcards extracted + roster read);
  Steam API verified for Fire Pro item/collections; Ko-fi 403 + steamworkshopdownloader.io
  404/JS-gate verified by curl; prowrestlingmods.io API routes probed (404).
