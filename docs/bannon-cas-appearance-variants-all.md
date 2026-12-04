# Bannon CAS Appearance Variants — All Games, All Sources
Date: 2026-11-22. Owner order: pull in EVERYTHING appearance / Create-A-Superstar — all variants, all games, all sources (2K26 and all other commercial / industry-standard games, open source or closed source, reverse engineering where needed).

## Headline
- Per-category 2K26 totals are UNVERIFIED everywhere in hand. No per-category total is claimed here.
- Only verified 2K26 aggregates (counts, no per-category split): Island CAS 1,617 Available / 1,096 Purchasable / 122 Rewards / 2 DLC (combined 2,837 NOT claimed — disjointness unstated); OrionRewards 861 rows, type 8 CAS-part 113/113 joined; SDB 714,104 strings total, ENG file 112,310 entries in hand; CAS screens 1/83 parsed (CAS_Screens.jsfb, 332 strings).
- In-game choosable is 0 for every category — no CAS picker exists in the playable build. All choosable counts below are headless / data-layer only.
- Nothing in this task was landed to the repo by the lanes. Landing is owed via the GitHub connector (text only); binaries need a git-authed machine / VM.

## 1. Inventory — per category per game
Source record: ~/workspace/bannon-cas-appearance-variants-inventory.md (614 lines).

### 2K26 strings (re-grepped from ENG.strings.json)
20 distinct numbered-catalogue format strings, all %03d, ranges NOT in the SDB — they prove catalogues exist, not totals: Hair, Facial Hair Combo, Goatees, Mustaches, Sideburns, Face Paint, Body Paint x4, Body Hair x4, Eyebrows, Eyes, Eyelids, Teeth, Scars, Masks, Mask Designs.
Label counts only: facial hair 11 verified labels; body hair 10 distinct values; body tattoo 9; movable scars 9 values; face paint 4 labels + 5 paint formats; eyebrows 4; eyes 11; teeth 4; skin tone 3 labels with 0 named tones; eye color 1 label with 0 named values; eyelashes 1 label; hair colour 5 labels + two-tone help text (id 3342891912), 0 named colour values.

### 2K26 geometry in hand — 4 fighter GLBs only (Finn, Big Cass, Elias, Enzo)
- M_Hair 4/4; hair joints 417 influencing (Elias 132, Enzo 285, Finn/Cass 0); 0 of 417 driven by any clip.
- M_Combinations beard/face-paint carrier 4/4; painted beard in head_color.dds 4/4 eye-checked; 0 meshes named beard; 0 beard joints; combinations_color.dds only for Enzo.
- M_EYE 4/4, M_Teeth 4/4, eyelash mesh 4/4, eye_color.dds 4/4, head/body colour textures 4/4.
- Eyebrows 0 independent; tattoos 0; scars 0; body hair 0; face paint 0 named parts; masks 0 in hand.
- 0 morph targets in any GLB. 0 per-stage hair/beard variants for every stage (clean-shaven/stubble/short/medium/long/very-long) — each fighter has exactly one M_Hair and one head_color.

### Brick-choosable (headless, data-layer only)
- CAS-parts brick re-run 31/31 pass: countByCategory 46 named / 20 choosable (hairstyle 11/10, beard 21/10, mask 1/0, top 3/0, bottom 2/0, shoes 2/0, gloves 1/0, hat 1/0, accessory 3/0, entrance-gear 1/0, face-paint/tattoo/glasses/belt/body-morph/skin-tone 0/0). The 20 are 10 Bannon-original hair + 10 Bannon-original beard styles.
- Hair-growth brick 21/21: 6 hair stages, 6 beard stages, 11 dye colours (natural, black, brown, blonde, red, grey, white, blue, purple, green, pink).
- Swap proof, 12 pairs: hairstyles 6/12 PROVEN; eyes/teeth/eyelashes 12/12; skin and eye colour TEXTURE 12/12; hair colour TEXTURE 3/12; beard 0/12 as geometry (Lane 3). Recorded conflict: Lane 1 / beard lane prove M_Combinations IS the beard carrier 4/4, but beard-vs-face-paint split and whole-mesh beard swap remain unproven; tattoos/eyebrows/masks 0/12; face paint UNVERIFIED 3/12.

### Other games — 0 in hand for every category
- 2K25/24/23/22/20/19/14 and SmackDown vs Raw: 0 in hand, 0 named, 0 choosable for every category. 2K25/24 only 100 CAS slots / 1,000 image slots and marketing "hundreds". 2K19 motion/arenas only. 2K14/SvR recomp-only, no game data.
- Def Jam, VPW2, Tekken, Wrestling Empire: 0 for every category (motion/arena/logic only; FFNY Create-a-fighter via police sketch and Charisma via clothes/tattoos/jewellery are design-only, no variant counts).
- RDR2, Witcher 3, GTA 6: 0 files in hand, documented-only. RDR2: hair 10 styles, beard 21 full-beard names + 3 mustaches, 2 chin, 2 sideburns; hair max level 7 / beard max 10; natural cap 7 (6-vs-7 stall boundary unverified). Witcher 3: hair 7 styles, beard 5 styles, stages 0–4 at ~4 days/stage (best-available, not CDPR-confirmed), head hair does not grow. GTA 6: strand physics yes, growth NO (Nelson, Aug 2026), 0 files, no enumerated style total, salons additive-instant and safehouse mirror reductive-only. GTA V/Online/San Andreas documented-only, no full totals in hand.
- All other named creators (CPW, Neckbreaker, Ultra Violence, Ultra Pro Wrestling, Wrestling Code, Fire Pro, TNA, KoC2, WMXIX, RetroMania, Sims/Cyberpunk): 0 in hand for every category.

## 2. What was pulled in (free / already-cracked, nothing bought, no paywalls bypassed)
Source record: ~/workspace/bannon-cas-appearance-variants-pullin.md. Nothing landed to the repo.

### Batch 1 — 10 new 2K26 character Attire files (free community Ports Pack on disk)
Extracted with bsdtar (7-Zip 23.01 cannot extract these RARs — "Unsupported Method" on 59 to 2,433 entries each), converted with workspace mcd2glb to 10 GLBs, 93 meshes, 265,467 verts, 349,924 tris. Characters: Hollywood Hogan 2002, Rey Mysterio 2019, Flammer, Undertaker Big Evil 2003, Mankind, CM Punk, Vader, Brock Lesnar, Raquel Rodriguez, Hulk Hogan 2002 nWo.
Supplies: masks 0→4 (Rey, Flammer, Mankind, Vader — first mask geometry in hand); glasses 0→3 (both Hogans, Raquel — first glasses in hand); caps 0→2 (both Hogans); hairstyles 4→12 meshes (8 new M_Hair; rig-less and transplantable-by-joints: Undertaker, CM Punk, Vader; rigged: Hogan x2, Flammer, Mankind, Brock, Raquel); beard/face-paint carrier M_Combinations 4→10. Raquel's M_Hair is only 68 verts — flagged suspect, likely a hair-tie stub, needs an eye-check.
Hard limit: attire-only files, no BaseModel, no textures (0 DDS in the packs) — no new heads, bodies, eyes, eyelashes, skin, or tattoos from this batch.
Staging: bannon-cas-appearance-pullin/glb (10 GLBs), bannon-cas-appearance-pullin/mcd (10 MCDs).

### Batch 2 — MakeHuman Community bodyparts05, CC0, verified on disk (6.6 MB zip, 36 entries, testzip clean)
5 beard/moustache meshes with textures: culturalibre faun beard (5,218 verts), grinsegold Sigmund beard (503), rehmanpolanski Viking beard (6,557), Viking moustache (1,598), WDG scruffy beard (2,300). First separately-named beard meshes in hand. Caveat: MakeHuman-base OBJ files, need refit/re-rig to the 2K26 skeleton, low-poly/stylized, below the 2K quality bar as-is.

### Batch 3 — in flight, NOT verified
9 more MakeHuman CC0 packs downloading in background to makehuman-cc0 staging dir (system assets ~267 MB, hair01, eyebrows01, eyelashes01, masks01, glasses01, skins01/02/03, hats01, system hair materials 01). Server slow (~60 KB/s); system assets was 37 MB of ~267 MB at last check. Three partial zips (system assets, hair01, eyebrows01) are truncated and must pass testzip before anyone claims them. CC-BY packs (Hair 02/03, Bodyparts 06, Glasses 02, Masks 02) deliberately not pulled.
Also checked, zero CAS parts in: Lightsaber Pack (weapons only), CleanSuds (arenas only), JCW Lunacy and gm_construct zips (arenas only), ERAS sharesdb (13 arena entries only).
Note: /tmp is full — later lanes must stage in the workspace, not /tmp.

### Still missing + exact supplier file/pack
- Tattoos (still 0): BaseModel.mcd + body_color.dds per stock character — 80 stock GLBs / 936 charIds, repo-only (PRs 358-367), 0 on disk; or a tattoo image file via the 2,000 Create-An-Image slots, none in hand.
- Scars/marks (still 0): Island CASPartsRegistry 4 files (per-category split never run) + stock GLB head/body_color.dds texture check. SDB proves the category (MARKS & SCARS, string id 48492991).
- Face paint, named parts (still 0): Island CASPartsRegistry 4 files + SDB Body Paint Front/Back/Arms/Legs %03d strings; plus combinations_color.dds texture check (Enzo only in hand) to prove which M_Combinations mesh is paint vs beard.
- Eyebrows independent (still 0 in 2K): Island CASPartsRegistry 4 files; SDB Eyebrows %03d / LEFT / RIGHT EYEBROW. CC0 fallback Batch 3 eyebrows01, in flight unverified.
- Eyelash variants beyond 1 per model: stock GLBs (repo-only); CC0 fallback Batch 3 eyelashes01, in flight unverified.
- Eye color named values: stock GLBs + eye_color.dds per stock character (repo-only).
- Skin tones named values: stock GLBs + body/head_color.dds per stock character (repo-only); CC0 fallback Batch 3 skins01/02/03, in flight unverified.
- Hair colors, 2K named values: Island CASPartsRegistry 4 files (SDB has only HAIR COLOR / FACIAL HAIR COLOR / TWO TONE HAIR COLOR strings, no value table); CC0 fallback Batch 3 system_hair_materials01, in flight unverified.
- Per-category 2K26 part totals: Island CASPartsRegistry 4 files + SDB grep (714,104 strings, PR 227) + decode of the 82 of 83 unparsed CAS screens (only CAS_Screens.jsfb parsed).
- DLC parts (14 Street Fighter Elite + 6 Season 6): the DLC packs themselves — paid, owner call required, do not buy.
- Body/face morph sliders: no mechanism exists, 0 morph targets in all 14 GLBs; supplier would be authored morph targets or a 2K26 morph-table decode.
- Quaternius Universal Base Characters (CC0, 20 hairstyles, eyebrows + beard meshes): checked but NOT pulled — free edition sits behind itch.io / Google Drive and needs a browser-session download.

## 3. Wiring — appearance-variants brick
Source record: ~/workspace/bannon-cas-appearance-variants-brick.md. Files: ~/workspace/bannon-cas-appearance-variants/bannon-cas-appearance-variants.js + .test.cjs.
- Imports — never duplicates — the three existing bricks (CAS parts, CAS swap, hair growth) and adds full variant coverage in 18 categories via one setVariant dispatcher plus named setters: hairstyle, hair-color, two-tone, beard, mustache, sideburns, goatee, full-beard, face-paint, eyelashes, eyebrows, scars, tattoos, eyes, eye-color, teeth, skin-tone, body-hair.
- Per-stage hair/beard variants use the hair brick's 6-stage ladders (hair bald 0 → very-long 300 mm; beard clean-shaven 0 → very-long-beard 150 mm), with stageVariant/listStageVariants reporting carrier, head_color_<stage>.dds variant name, and M_Combinations card transform.
- Verified carriers throughout: beard in head_color.dds painted beard + M_Combinations strand-card mesh (4/4 fighters, 0 named beard meshes, 0 beard joints); hair joints 417 influencing, 0 driven by clips; 200 CAS slots / 2000 image slots / 60+40 layers / 2 attire slots base, Bannon extension to 10000 practical cap.
- Facial-hair components compose to the 10 Bannon beard styles; sideburns-only refuses MISSING (ENG "Sideburns %03d" catalogued, no mapping to M_Combinations). Two-tone uses verified SDB strings (HAIR DYE / TWO TONE HAIR COLOR / FACIAL HAIR COLOR / two-colour rule) with the 11 Bannon-defined dyes; body hair covers the 9 verified SDB regions as data-only.
- Tests: this brick 96 passed, 0 failed; node --check clean on both files. Upstream re-run, untouched: CAS parts 31 passed, 0 failed; swap src harness 29 passed, 0 failed. No other lane's files were edited.
- Choosable now (headless): 14 of 18 categories — hairstyle, hair-color, two-tone, beard, mustache, sideburns, goatee, full-beard, eyelashes (same-case only), eyes, eye-color, teeth, skin-tone, body-hair (data-only). Face-paint stored as data but UNVERIFIED (M_Combinations meaning unproven); eyebrows move only bundled with a skin-texture swap; scars are data records only; tattoos are plans only (no visual in hand).
- Bald-start rule, per character, precedence owner-override (bioSource citation required) → 4 fighters can-grow (file evidence) → hair-brick book audit (86 book-named: scalp can-grow 16 / never-grows 0 / unknown 70; beard can-grow 6 / never-grows 0 / unknown 80) → UNKNOWN, never guessed. Bald-now-but-nature-unknown (Locomotive, Gunner, Bill Dozer) stay UNKNOWN; no never-grows classification has book evidence anywhere.
- Still blocked (wiring): per-stage beard visuals (0 head_color_<stage>.dds variants in hand; only each fighter's own default painted beard exists); per-stage hair meshes not authored; face-paint texture check of combinations_color.dds not done; cross-case eyelash swap needs a refit step (M_TransB vs M_transB are different meshes under the reconciled swap-brick shared-slot rule); scar/tattoo/body-hair visuals have no textures; sideburns-only mapping missing; no clip drives the 417 hair joints; 0 morph targets (whole-mesh swap only); headless proof only, no render.
- Pre-existing upstream failures left untouched: swap top-level test (157 passed, 1 failed) and hair-growth test (stale assertion expecting the old linear rate 1.0). Two parallel-lane changes landed mid-task and were adapted to, not edited: hair brick's bald-start audit (§2d) and swap brick's shared-slot reconciliation. One inconsistency inside the hair brick itself is flagged: its classifyBaldStart doesn't consult its own fightersInHand list, so a probe of finn_balor_2019 returns unknown — this brick covers it with an explicit 4-fighter file-evidence step. Also noted: /tmp is 100% full from another lane's 492M /tmp/rartest, which caused one transient ENOSPC in a swap-harness run.

## 4. Landing
- NOT landed. Text batch ready: this record + inventory record + pull-in record + brick record + brick JS/test. Connector is text-only; the 10 new GLBs (Batch 1) and MakeHuman OBJs (Batch 2) are binaries and need a git-authed machine / VM / LFS / Release.
- Landing attempt 2026-11-23 ~01:47 UTC: staging dir ~/workspace/bannon-cas-appearance-landing/ built (6 text files, repo paths tools/cas-appearance-variants/ + docs/). create_branch call to muse/cas-appearance-variants from muse/web-upgrade (head 81593c0f) timed out after 180s and the branch does not exist (verified 404 on list_commits) — approval never resolved in this subagent context. Parent lane should retry the branch + push_files from the main agent, where approval cards resolve.
- Landing plan from the swap lane (for the parent): branch muse/cas-swap-proof, PR target base muse/web-upgrade in mhvnsnt/Bannon; git-authed lane must CHECKPOINT first, run both test suites, secrets-grep, add binary dirs to BOTH deploy lists, open PR without merging (merge coordinator owns sequencing).

## 5. What is playable now
- Nothing new in the playable build. Headless only: 96/96 new brick tests, 31/31 CAS parts, 29/29 swap src harness. Live in a real match is still ring kit + chop clip 4662 only.
- Next step to get real per-category 2K26 totals: decode the Island CASPartsRegistry 4 files plus grep the full 714,104-string SDB; per-stage variants and the M_Combinations beard-vs-paint mapping still need authoring / a texture and render check.
