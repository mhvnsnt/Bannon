# COMMUNITY SOURCES — 2K26 bolt-in, stream 5 (creation)

Per Mars's standing rule (2026-11-20 ~22:13): pull fully already-decoded
community work first, always; only hand-decode what truly has no
community-decoded equivalent, and say plainly what that is.

**Evidence labels** (repo AGENTS.md): FETCH-VERIFIED = bytes were fetched in
this run (size + sha256 recorded); SEARCH-VERIFIED = page text was seen, no
artifact bytes pulled; UNVERIFIED = fetch failed, exact error recorded;
BROWSER-GATED = needs a live-browser check.

## Sources actually used

### 1. The 2K26 CAW payload — our own lane's decoded inventory (FETCH-VERIFIED)
- **What:** `~/workspace/bannon-2k26-caw/payload/` (90 KB, complete +
  verified by the CAW lane, not landed until this PR): 54-category CAS
  catalog, typed taxonomy module, jtable decoder, spec doc.
- **Provided:** the 54 jtable categories + Bannon mappings, 12 body-morph
  regions, 41 system files, official limits (200 CAW / 2,000 image slots),
  6 missing morph sliders named. Landed verbatim in this PR (5 files) +
  the CREATION_SUITE.md addendum applied.
- **Note:** our own lane's work, not outside community work — but it is
  the pre-made part this stream builds on instead of redoing.

### 2. PR #174's creation inventory (FETCH-VERIFIED)
- **What:** `wwe2k26-creation-suite-extended.json` (7,722 B, sha256
  `fcb05a4fe12a67a2…`), fetched via `gh api` from the
  `muse/2k26-everything-sweep` branch.
- **Provided:** 17 CAS-adjacent systems, 6 more editors, official limits,
  6 missing morph sliders named, 0 unmapped parts in vm-data. The
  creation brick composes with `BANNON_2K26_CREATION_EXT` when present.

### 3. CAS_Screens.jsfb — the real 2K26 CAS menu layout (FETCH-VERIFIED)
- **What:** `CAS_Screens.jsfb` (159,872 B, file_id `CasS`) + walk JSON
  (332 strings), from the UI lane's extraction.
- **Provided:** the CAS screen vocabulary the brick's hub mirrors:
  create_onboarding, persona_select, create_body_template,
  create_body_height_weight, body_customize, create_block_body_*,
  face_outline/position/region, 2K23_CASFaceTextureSelect, skin_color,
  attire_overview, color_parts, parts_placement, custom_images,
  gimmick_select/hub, create_paybacks, attributes,
  edit_personality_traits, edit_superstar_abilities/skills,
  edit_superstar_hit_point_ratio, superstar_statistics, name_info,
  import_create_superstar, FullBodyPaintingMenu, select_side_plates.

### 4. 2K26 lockdown grounding (SEARCH-VERIFIED)
- **Facebook thread** (Oba Femi hair, 2026-02-26): base-game superstar
  models cannot have hairstyles edited, only created characters via mods
  or CC.
- **PC trainer** (codesprince.com, 2026-03-19): exists precisely because
  the game locks height/gender/NPCs/attributes.
- **2K26 patch 1.07 notes:** CAS Face/Body menus, layers, personas exist
  for CAWs.
- **2K Ringside Report — Universe and Creations (2k.com) + Operation
  Sports 2K26 Creation Suite report:** the official limits (200 CAW
  slots, 40+ body templates, 40 body layers, 60 attire layers/slot,
  4 attire slots, 2,000 image slots, two-tone hair).

### 5. 2K modding tools — checked, not creation data (SEARCH-VERIFIED)
- **Pro Wrestling Mods:** CakeView (CAK/baked-file tool + Material
  Editor, Patreon-gated installer), TRIBUTE 26 (character wizard),
  Gorilla Model Formatter (free 2K25→2K26 model converter). Scene
  focuses on models/textures, not CAS part tables.
- **Keshire/WWE2K15-Tools** — PACTool (.pac parser) + `.hsl` docs for
  2K15 (older gen; not applicable to 2K26 .jsfb).
- No community-decoded 2K26 CAS part tables exist publicly (same
  searches as the modes stream: `gh search code` for jtable/CAS table
  contents returns nothing; see the modes
  [COMMUNITY_SOURCES.md](../2k26-boltin-modes/COMMUNITY_SOURCES.md)
  for the full negative-search list).

## What was hand-derived (no community equivalent exists)

- The 6 new morph sliders' DNA shape keys (back, buttocks, armsUpper,
  armsLower, legsUpper, legsLower) — Bannon's own DNA system, which never
  had a fixed key list; the keys are new, the mechanism is the engine's.
- The unlock routing (bindEditTarget → sculpt editor → Face Lab → DNA
  save) — composed from the engine's own existing systems, verified by
  grep against `BANNON_v150.src.html`.
- The other-games parts registry — assembled from the repo's own indexes
  (No Mercy mesh-pool index, XIX catalog) + the engine's model sources.

## What was NOT done (pending, named honestly)

- **The jtable FlatBuffers decode** (part names/counts per category):
  the decoder is landed (`tools/caw2k26/decode_jtables.py`) but NOT run —
  it needs Mars's approval to process the pulled `.jsfb` files in
  `vm-data/`, and per the community-first rule the decode only runs
  because no community-decoded equivalent exists. Until it runs,
  partCount stays null in the registry and part-level picks stay pending.
- **No Mercy edit-part file-level fold-in:** the mesh-pool index is in
  the repo (3,570 entries) but most entries are unlabeled — part
  identification is open work; no identity is guessed from a file id.
- **VPW2/KoC2 edit parts:** moves only in hand, no edit-part inventory.

Local copies of the fetched community files:
`~/workspace/bannon-2k26-boltin/modes-menus/community/`
