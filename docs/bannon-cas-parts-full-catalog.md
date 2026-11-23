# Bannon — FULL Create-A-Superstar / Create-A-Wrestler Parts Catalog

**Date:** 2026-11-22. **Owner order 2026-11-22:** way more hairstyles, beard styles,
shirts, outfits, clothes, accessories, masks, face paints, EVERYTHING from the
WWE 2K files and all their games, especially WWE 2K26 — all the custom
superstar / create-a-wrestler parts should be in.

**Status:** workspace-only drafts unless a PR number is listed in §7. Nothing
here is live or playable yet. Nothing is invented: every number below is either
measured from a file in hand or marked UNVERIFIED / Bannon-original.

## 1. Headline — the full catalog exists, as counts

The single largest verified CAS fact in hand is the **Island CAS-parts decode**:

- **1,617 Available / 1,096 Purchasable / 122 Rewards / 2 DLC CAS parts**
  (`bannon-2k-art-replacement-map.md:145`; repeated in
  `bannon-wired-shows-branding-phone.md:134` and
  `bannon-hair-growth-research.md:129-131`).
- Status: **decoded as counts only — catalogued in a table, NOT split by
  category, NOT wired into a CAS picker.** No file states whether the four
  buckets are disjoint, so **no combined total is quoted** (1,617+1,096+122+2
  = 2,837 only if disjoint — not claimed).
- What would supply the per-category split: the **Island `CASPartsRegistry`
  4 files** (Tier 0 / Island parts-table decode). The per-category split was
  **never run**. Secondary source: grep of the decoded 2K26 SDB strings
  (714,104 strings, repo PR #227) for hair/beard/part names — still open,
  SDB JSONs are not in this workspace.
- Largest verified named CAS-part subset: **OrionRewards.jsfb, 861 rows,
  type 8 = CAS-part reward, 113/113 joined** (repo, decoded). Categories of
  those 113 are not split out anywhere.

## 2. Per-category verified counts

| Category | Verified count | Status / supply |
|---|---|---|
| Hairstyles | **0 verified as a 2K26 catalog count**; 4 `M_Hair` meshes in hand (one per fighter GLB); 10 NAMED Bannon-original styles choosable (see §3) | No complete 2K26 hair list exists anywhere in hand. Supply: CASPartsRegistry 4 files + SDB grep |
| Beard / facial hair | **11 VERIFIED 2K26 labels** (ENG.strings.json) + 10 NAMED Bannon-original styles choosable; beard mesh `M_Combinations` in 4/4 fighters (see §4) | Labels: FACIAL HAIR, FULL BEARD, BEARD, MOUSTACHE, GOATEE, SIDEBURNS, RUGGED MOUSTACHE, Facial Hair Combo %03d, Goatees %03d, Mustaches %03d, Sideburns %03d. Supply for region mapping inside the mesh: CASPartsRegistry 4 files + SDB grep |
| Shirts / tops | **0 verified** | Slot name `M_Tops` exists in all 4 GLBs; no slot-ID/style table in hand |
| Outfits / clothes (bottoms, shoes) | **0 verified** | Slot names `M_Bottoms`, `M_Shoes` only |
| Accessories | **0 verified** | Slot name `M_U_Acce` only |
| Masks | **0 verified** (1 named DLC part, Vega Mask — catalogued, file not in hand) | Only candidate carrier is `M_Combinations` front-face overlay; beard vs face paint undecidable from geometry alone |
| Face paints | **0 verified** | Same as masks |
| Tattoos | **0 verified** | No tattoo count/list in any file searched |
| Gloves | **0 verified** (1 named DLC part, Ryu Fingerless Gloves — catalogued) | No count/table |
| Boots / shoes | **0 verified** (2 named DLC parts, Bison Boots + Chun-Li Boots — catalogued) | Only mesh slot `M_Shoes` |
| Hats | **0 verified** (1 named DLC part, Ryu Headband — catalogued) | No count/list |
| Glasses | **0 verified** | No count/list |
| Belts (championship, CAC not CAS) | **99 belts, 12 logo groups — registry only** | Registry `assets/creation/wwe2k26-championship-registry.json` (20 KB) live; belt art/geometry 2.3 GB in bf01/02/03 NOT extracted; preview is a procedural placeholder |
| Entrance gear | **0 verified** (1 named DLC part, Bison Cape — catalogued) | 1 entrance look per attire slot is structure only (2K25-carried, not re-verified for 2K26). Only entrance content in hand is the Finn Bálor entrance port pack |
| Body morph / skin tone | **0 verified as counts** | Structure verified: body morphing + 40+ body templates (2K26) |

**Named DLC parts in hand (public source, Steam Community, Oct 28 2026):**
Street Fighter Elite Pack, announcement says 15 parts, **14 names captured**:
Ryu Top, Ryu Pants, Ryu Headband, Ryu Fingerless Gloves, Bison Top, Bison
Pants, Bison Cape, Bison Boots, Akuma Neckbeads, Vega Mask, Chun-Li
Wristbands, Chun-Li Hair Buns, Chun-Li Dress, Chun-Li Boots. The 15th name
was NOT captured — do not invent it. Plus 5 Persona characters' parts
assignable to customs — names not in hand. Ringside Pass Season 6: 6 new
CAS parts — names NOT in hand.

**Public sources publish NO per-category totals** for 2K26/25/24/19/14.
Only vague copy exists: "hundreds of outfits, hairstyles, and physical
features" (2K24 marketing), "thousands of parts" (2K19, whole Creation
Suite). The per-category totals can only come from counting in-game or from
the decoded parts tables.

## 3. What IS choosable now (the brick)

Brick: `~/workspace/bannon-cas-parts/bannon-cas-parts.js`
(namespace `BANNON_CAS_PARTS`), tests
`bannon-cas-parts.test.cjs` — **24 passed, 0 failed**, `node --check` clean.

- **16 categories**, searchable/filterable (`searchParts`, `countByCategory`).
- **46 named parts, 20 choosable now:**
  - Hairstyles: 11 named (10 Bannon-original + Chun-Li Hair Buns), 10 choosable.
  - Beards: 21 named (10 Bannon-original choosable + 11 VERIFIED 2K26
    ENG.strings labels, catalogued — region mapping inside the mesh open),
    10 choosable.
  - Mask / top / bottom / shoes / gloves / hat / accessory / entrance-gear:
    14 named DLC parts, **0 choosable** — catalogued, files not in hand;
    each refuses with the exact supplying pack.
  - Face paint / tattoo / glasses / belt / body-morph / skin-tone: 0 named.
- **Bannon-original named styles (NOT 2K26 counts — labelled as such):**
  - Hair (10): bald, buzz, crew, short-crop, medium, long, very-long,
    ponytail, mohawk, topknot.
  - Beard (10): clean-shaven, stubble, soul-patch, moustache-only, goatee,
    short-beard, mutton-chops, full-beard, long-beard, very-long-beard.
  - Dye colours (11): natural, black, brown, blonde, red, grey, white,
    blue, purple, green, pink (in the hair-growth brick).
- **2K26 suite structure (VERIFIED, official sources):** 200 CAS save slots,
  2,000 Create-An-Image slots (doubled from 100 / 1,000); 60 attire layers
  + 40 head/body layers (was 60 total); 2 attire slots per superstar
  (in-ring + entrance look); two-tone hair; body morphing; improved hair
  physics. Bannon extension: practical cap **10,000 attire slots per
  character** ("almost infinite", cap only bounds memory).
- **Refuse contract:** a part whose file is not in hand returns
  `{ok:false, status:'MISSING', supply:'<exact file/pack needed>'}`.
  Nothing is invented.
- **Mesh slots measured from the 4 fighter GLBs** (the swappable-slot seed):
  Finn Bálor 2019 (17 meshes), Big Cass (14), Elias (19), Enzo Amore (20).
  Shared slots: `M_Hair`, `M_Head`, `M_Body`, `M_Tops`, `M_Bottoms`,
  `M_Shoes`, `M_Combinations`, `M_U_Acce`, wrist/glove meshes. Each model
  has exactly **1 attire** (BaseModel + one Attire MCD), no alternates.
  Hair joints in hand: **417 influencing (Elias 132 + Enzo 285)**; **0 of
  417 driven by any clip in hand**. One CAS artifact: Elias
  `BaseModel/CAS/headhair_mask.dds` (mask texture only).
- **Hair vs Hair is NOT a match type in 2K26** (nor 2K14/2K20 per public
  lists). Bannon's Hair vs Hair is Bannon-original (lucha de apuestas
  rules) — see `bannon-hair-growth-bricks/`.

## 4. Beard geometry — the owner's correction, VERIFIED (corrected 2026-11-22)

Owner (2026-11-22): "there actually IS beard geometry / beard mesh on a lot
of them" — the hair lane's "no beard mesh exists in any model" was **wrong
in its conclusion, though literally true about names**. The corrected
statement, proven from the files by the beard-verification lane and
re-verified here:

**There IS a separate beard mesh in every one of the four models — it is
called `M_Combinations`, not `M_Beard`.** Evidence files:
`~/workspace/bannon-beard-scan.txt` (1,300 lines) and
`~/workspace/bannon-beard-allglb.txt` (247-file inventory).

1. **The converter code names it.** `mcd2glb/texture_glbs.py`: *"combinations
   = the FACIAL-HAIR mesh (beard/mustache shell on the lower face, Y
   1.65-1.84, verified by bounds on all 14 GLBs that have it)."* It sits in
   `HAIR_PARTS = {"joe", "object0", "h_acce", "mesh", "combinations"}` and
   takes the wrestler's HAIR_COLOR — fixing Mars's "wrong beard color"
   defect (Austin Theory's full grey beard, 2026-11-20).
2. **Geometry:** front-only lower-face shell, standing proud of the `M_Head`
   skin surface (median 3.9 mm Finn, 14.6 mm Cass, 31.6 mm Elias,
   20.5 mm Enzo off the skin). Beard-zone verts (Y 1.57–1.70, Z > 0.05):
   Finn 460, Cass 334, Elias 1,360, Enzo 1,145.
3. **Vertex colour is hair-dark, not skin:** beard-zone COLOR_0 means
   Finn (0.008, 0.008, 0.008), Cass (0.100, 0.051, 0.025) brown,
   Elias (0.009, 0.004, 0.004), Enzo (0.016, 0.012, 0.008) — vs `M_Head`
   chin-zone ≈ (0.94–1.0) skin tone.
4. **Texture is hair-strand cards:** `combinations_color.dds` is an atlas
   of dark hair-strand cards on black — no skin, no face paint.
5. **Renders show the beards** (`_beard-scan/tex/`): Elias full dark beard
   + mustache; Cass beard + mustache + soul patch; Finn beard +
   mustache/stubble — even Finn, who reads clean-shaven at a glance.
6. **Beard stubble is ALSO painted into `head_color.dds`** on `M_Head`
   (Elias, Cass, Finn, Scott Hall '98 grey-streaked beard) — mesh shell +
   painted stubble coexist, they are not alternatives.

| Model | `M_Combinations` beard mesh | `M_Hair` (scalp only) |
|---|---|---|
| Finn Bálor 2019 | 5,932 verts, 3,114 tris | 9,001 verts, 6,872 tris |
| Big Cass | 4,650 verts, 2,672 tris | 9,277 verts, 9,596 tris |
| Elias | 3,988 verts, 3,059 tris | 8,685 verts, 8,142 tris |
| Enzo Amore | 4,647 verts, 4,601 tris | 7,101 verts, 7,459 tris |

Skinning: **100% rigid to `J_Head` in all four** (5,932/5,932 Finn;
4,650/4,650 Cass; 3,988/3,988 Elias; 4,647/4,647 Enzo). **No beard joint**
exists (`J_Beard`, `J_Mustache` absent); face joints are only `J_Jaw`,
`J_Tongue1–4`, `J_lowerTeeth`, `J_upperTeeth`, `J_Eye_L/R`. Elias alone
has a joint named `FA_Comb01` in its skin list.

**What is NOT a beard:** `M_Hair` is scalp hair only (0 front chin-zone
verts on Finn/Cass/Enzo; Elias's 12 are back-of-neck, not chin). Elias
`M_H_Other` (913 verts) is a back/top-of-head hair chunk, 0 chin-zone
verts. **No mesh/node/material literally NAMED beard/mustache/goatee**
exists in any of the 247 workspace GLBs (7,524 meshes, 0 keyword hits —
independently confirmed by two scans). `M_Combinations` appears in 12/247
files (the 4 fighters × 3 copies); no other character GLBs exist in the
workspace. The converter's "all 14 GLBs" refers to its wider corpus
outside this workspace (Orton, Test, Kelly Kelly, Scott Hall, etc.).

**Source `.mcd` files:** `mcd/` is empty; the 8 fighter `.mcd` files in
`mcd-stage/` contain zero beard/facial/mustache/goatee/sideburn strings.
Names found: `M_Head`, `M_Head_Caruncle`, `M_Hair`, `M_Combinations`,
`S_Hair`, `J_Head`, `J_Jaw`, `FA_Comb01` (Elias base only). `S_Hair`
exists in source (Elias Attire 305 verts, Enzo Attire 1,360 verts) but
the converter drops all `S_` meshes — it is a secondary hair shell, not
a beard. Total `.mcd` files in workspace: 36 (28 weapons/props + 8 fighter).

**Real 2K26 CAS facial-hair vocabulary — VERIFIED in
`ENG.strings.json` (112,310 entries, in workspace):**

| String ID | Label |
|---|---|
| 1917337796 | FACIAL HAIR |
| 1765401971 | FACIAL HAIR (FULL BEARD) |
| 2547315555 | FACIAL HAIR (BEARD) |
| 1146528600 | FACIAL HAIR (MOUSTACHE) |
| 1591248525 | FACIAL HAIR (GOATEE) |
| 2542055134 | FACIAL HAIR (SIDEBURNS) |
| 2782809068 | RUGGED MOUSTACHE |
| 173957401 | FACIAL HAIR COLOR |
| 3676216745 | Facial Hair Combo %03d |
| 3657965868 | Goatees %03d |
| 4233866567 | Mustaches %03d |
| 1101853469 | Sideburns %03d |
| 116870808 / 1877970262 / 1003989207 | GOATEE / MOUSTACHE / SIDEBURNS |

"Facial Hair Combo %03d" — "Combo" matches the `M_Combinations` naming.
CAS colour help (id 3342891912): "Hair and Facial Hair can have up to two
colors… Blend Point… Blend Sharpness…" — two-tone hair/facial hair is a
real 2K26 CAS feature. **Open:** no mapping file links a string ID to a
mesh region inside `M_Combinations`; within the mesh there are no sub-part
names, so geometry alone does not split mustache vs beard vs sideburn
zones. `M_Combinations` Y range (1.61–1.85) extends above the beard into
the brow/eye band, so it likely carries more than the beard alone.

**Consequence for the brick:** beard styles are choosable as **real mesh
variants on `M_Combinations`** (hide/show, recolour to hair colour,
region swaps once the string-ID → mesh-region mapping is decoded) plus
the painted stubble in `head_color.dds`. A beard mesh does NOT need to be
authored — it already exists in 4/4 fighters. What is still missing is
the per-style region mapping and the full parts-table split.

## 5. What is in the mods (wearable-relevant)

`~/workspace/bannon-mods/` — 31 top-level entries, all downloaded, none
unpacked into the repo as parts:
- `EliasPorts.zip` (167 MB), `EnzoAndCassPorts.zip` (1.1 GB, 181 entries,
  69 DDS, 35 JMTL, 28 JSFB), `FinnBalorEntrancePort.zip` (83 MB) — source
  of the 4 GLBs; 1 attire per character; Elias pack holds the single
  `headhair_mask.dds` CAS artifact.
- `altbelts-2k26.zip` — NOT belt geometry; it is the AltBelts 2.1.5 tool
  + README.
- Everything else is arenas, weapons, or move packs — no verified wearable
  CAS parts. `bannon-mods/extracted/` holds only arena packs (9 dirs).
- `~/workspace/bannon-list3-work/glb/` — 17 files, **zero standalone
  wearable parts**: 13 weapons/props + the 4 full wrestlers (attire/hair
  baked in as meshes, not separable parts).

## 6. Per game (2K26 first, then the rest)

- **2K26:** 200 CAS slots / 2,000 image slots / 60+40 layers; aggregate
  1,617/1,096/122/2 parts (counts only); OrionRewards 113 CAS-part join;
  CAS screens 1/83 parsed (332 strings); 99 belts registry; Hair vs Hair
  NOT a match type. Full per-category catalog = decode CASPartsRegistry
  4 files + SDB grep.
- **2K25/2K24:** 100 CAS slots / 1,000 image slots (2K26 doubled from
  these); "hundreds of outfits, hairstyles" (marketing only, no counts).
  No per-category counts in hand.
- **2K19:** "thousands of parts" (whole Creation Suite, not CAS-only).
  973 clips in Bannon format; no CAS parts table in hand.
- **2K14:** recomp v1.0.1 BSD-3 on disk, unbuilt; Rivalry Manager + 8 PPV
  themes wired as rules only. No CAS parts table in hand. Hair vs Hair
  NOT a match type (full match-type list checked).
- **SmackDown vs Raw era:** Hair vs Hair last existed as a story-only
  device, not a selectable match type in the 2K era.

## 7. Landing (repo)

- Branch / PR: (to be filled in by the landing run — connector is
  text-only; the brick + test + this record are text files and can go
  through the GitHub connector in one big batch. Binaries — GLBs, DDS
  textures, the 3.5 GB TNA file — cannot go through the connector and
  need a git-authed machine / VM / LFS / Release.)
- The brick is workspace-only until that PR merges. Nothing here is live
  or playable yet: the picker is a draft brick with headless tests, not
  wired into Create-A-Superstar in the playable build.

## 8. Still blocked, in plain words

1. **Per-category 2K26 totals are UNVERIFIED everywhere** — no public
   source publishes them. The only honest route is decoding the Island
   `CASPartsRegistry` 4 files (the 1,617/1,096/122/2 aggregate proves the
   table exists) + the SDB grep (714,104 strings, repo PR #227).
2. **82/83 CAS screens unparsed** — only `CAS_Screens.jsfb` (332 strings)
   is parsed. Decode the rest for the full in-game menu.
3. **Beard/face-paint ground truth — RESOLVED as beard** (see §4):
   `M_Combinations` IS the facial-hair mesh (converter code + texture +
   renders). Still open: the string-ID → mesh-region mapping (mustache vs
   beard vs sideburn zones inside the one mesh), and whether the brow/eye
   band of the mesh carries non-beard cards.
4. **Beard mesh exists in 4/4 fighters** (`M_Combinations`) — no longer a
   blocker for the 4 models in hand. Still open: beard meshes on the
   repo-only 80 stock GLBs / 936 charIds (not scanned here).
5. **DLC parts are catalogued, not in hand** — 14 named Street Fighter
   parts + 6 unnamed Season 6 parts need the DLC packs (do NOT buy
   without owner say-so; paid items stay on the one-time list).
6. **Belt geometry 2.3 GB** in bf01/02/03, not extracted (VM disk-gated).
7. **Hair strand motion: 0 of 417 hair joints driven by any clip** —
   procedural jiggle or baked strand animation still needs building.
8. **Nothing here is live** — the picker needs wiring into
   Create-A-Superstar / Create-A-Wrestler / barber / attire slots in the
   playable build, then append + both deploy lists + a fresh phone census.

## 9. Owner decisions owed (none decided here)

- Whether the 10+10 Bannon-original style names stand or get replaced by
  the real 2K26 names once the parts tables are decoded.
- Whether dye stays Bannon-original or is cut.
- Whether to buy (or wait for free) the Street Fighter Elite Pack /
  Ringside Pass Season 6 for the 20 DLC parts — paid items, owner call.
