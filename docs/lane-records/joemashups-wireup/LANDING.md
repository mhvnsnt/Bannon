# LANDING — joemashups-wireup payload (for the parent agent)

**LANDED 2026-11-21 ~04:10 UTC as Bannon PR #198**
(https://github.com/mhvnsnt/Bannon/pull/198) — branch
`muse/joemashups-2k26` @ 945cd423 (2 commits: ef5c7f1e payload + wiring,
945cd423 doc sync), vs `muse/web-upgrade`, open + mergeable, no merges.
48 files, +6,435/−1,187. Gitleaks clean (both commits). Blob SHAs
verified live via the API. Do NOT re-land — any further change goes as a
new commit on the same branch.

The payload is complete and verified. The execution-risk flag that blocked
git work earlier in the day was CLEARED by Mars's plain-words go-ahead
~20:53 EST 2026-11-20 ("pick up on any of the work... and get everything
done"). Land with the steps here. If the flag fires again anyway, stop all
git work and leave a staged landing plan instead.

## Payload → repo destinations

Workdir: `~/workspace/joemashups-wireup/payload/` (mirrors repo paths).
45 files, 227,468,099 bytes (~227 MB).

| Payload | Repo destination | Notes |
|---|---|---|
| `assets/models/2k26/<slug>/<attire>.glb` (31 files, ~227 MB) | `assets/models/2k26/...` (same) | NEW. 19 characters, 30 attires + Cena towel prop. TEXTURED GLBs (see below). Includes the 3 SES_HEAD retro Orton attires (2K24 `.mdl` source). |
| `assets/models/2k26/joemashups-index.json` | `assets/models/2k26/joemashups-index.json` | NEW. Conversion manifest (same schema as `index.json`). 31 GLBs. |
| `assets/models/2k26/roster-meta-joemashups.json` | `assets/models/2k26/roster-meta-joemashups.json` | NEW. Identity overrides for the merge script (canon names, numerology, astrology, status, default attire, attire order). |
| `tools/models/merge_joemashups_models.py` | `tools/models/merge_joemashups_models.py` | NEW. Merges the index into `src/data/model_sources.json`. NEVER demotes an existing default. Per-attire game label (2K26 JOEMASHUPS / 2K24 SES_HEAD) + `attire_order` override. |
| `tools/mcd2glb/mcd.py` | `tools/mcd2glb/mcd.py` | **CANONICAL FIXED VERSION — the one fixed converter, byte-identical in all 5 workdir copies** (joemashups payload, models payload/tools/scratch, real-crowd-arena). Raw V (no flip — the 2026-11-20 render-fix), u32 indices for >65,535-vert meshes, 2K15–2K24 `.mdl` support. Supersedes every other copy; sync from here, never edit a copy in place. |
| `tools/mcd2glb/mcd2glb.py` | `tools/mcd2glb/mcd2glb.py` | **CANONICAL FIXED VERSION — byte-identical in all 5 workdir copies.** Unified skeleton by bone name, last-wins mesh dedup across input files (outfit fix), S_* proxy / entrance / belt variant skips. |
| `tools/mcd2glb/texture_glbs.py` | `tools/mcd2glb/texture_glbs.py` | NEW. The texture-wiring tool (embeds the extracted `.DDS` colour textures into converted GLBs). Last-wins for same-named textures across source files (outfit fix). `combinations` (beard mesh) takes the wrestler's hair colour (2026-11-20 beard fix — was flat grey). |
| `tools/mcd2glb/render_all.py` | `tools/mcd2glb/render_all.py` | NEW. Batch front-view renderer (one Blender process, all GLBs). EEVEE — broken on the VM; kept for machines where EEVEE works. |
| `tools/mcd2glb/render_fixed.py` | `tools/mcd2glb/render_fixed.py` | NEW (2026-11-20, render-fix lane). Canonical batch renderer: Cycles CPU, 32 samples, 768×1024, 3/4 front. Takes `<glb_dir> <out_dir>` args. |
| `tools/mcd2glb/verify_gate.py` | `tools/mcd2glb/verify_gate.py` | NEW (2026-11-20, Mars's permanent-fix order). The verification gate — every converted model passes through it before delivery. Stage A: structure + UV orientation (skin-region sampling — catches V-flips) + texture assignment + parts completeness. Stage B (`--render`): render sanity + reference match. Exit 0 = pass, 1 = fail. Proven with a negative control (flipped-UV GLB fails A2 decisively). |
| `docs/PIPELINE_GATE.md` | `docs/PIPELINE_GATE.md` | NEW (2026-11-20). The gate's documentation: why it exists, the checks, how to run it, the rules for future conversions. |
| `docs/CONVERSION_QUEUE.md` | `docs/CONVERSION_QUEUE.md` | NEW (2026-11-20). The conversion queue after this batch: Gangrel (JBOY format — needs a new converter), 11 No Mercy legacy attires, VPW2 Terry Funk. |
| `docs/JOEMASHUPS_RENDER_FIX.md` | `docs/JOEMASHUPS_RENDER_FIX.md` | NEW (2026-11-20). The full diagnosis + fix + per-model verification report for the rejected batch. |
| `docs/JOEMASHUPS_CANON.md` | `docs/JOEMASHUPS_CANON.md` | NEW. Canon mapping: 8 book characters (incl. Finn Mac + The Algorithm shared with Theory), PAC "The Bastard" (approved), Goliath (approved), 9 name PROPOSALS + numerology/astrology + the Bastard disambiguation + the book re-check. Updated 2026-11-20 by the render-fix lane. |
| `docs/JOEMASHUPS_TEXTURES.md` | `docs/JOEMASHUPS_TEXTURES.md` | NEW. How the texture wiring works (mapping rules, COLOR_0 finding, flat-colour parts, normal maps as follow-up). |

NOT in the payload (stays in the workdir):
- `converted/` (31 untextured GLBs, 140 MB) — superseded by the textured
  versions. The payload ships ONLY textured GLBs (Mars's rule: never grey clay).
- `converted-textured/` — the payload's GLBs are copies of these.
- `extracted/` (2.6 GB of `.mcd`/`.mdl` + `.DDS` sources), `renders/`,
  `texture-check/`, `merge-test/`, `gl-libs/`, `*.log`, `numerology.py`,
  `validate_glbs.py`, `batch_convert_joemashups.py` — lane working files,
  never committed (game binaries + scratch). `texture_glbs.py` and
  `render_all.py` ARE in the payload (they are tools, not scratch).
- `renders/untextured-quarantine/` — the 4 grey-clay renders made before
  Mars's 2026-11-20 ~14:42 rule. NEVER show to Mars. Kept only as geometry
  proofs.
- The `src/data/model_sources.json` merge + the `BANNON_v150*.html`
  regeneration are NOT pre-baked files: they are produced at landing time
  by running the two scripts (step 4), because they must apply to the
  CURRENT `muse/web-upgrade` tree, not to this lane's scratch copy.

## The .mdl format (2K15–2K24 support, added 2026-11-20)

The SES_HEAD retro Orton mod is 2K24 CAK format: `.mdl` files, not `.mcd`.
`mcd.py` now reads both. The `.mdl` is the same container with the `MDL!`
section directly at offset 0 (no `MCD!` wrapper/trailer); the string table,
BONE, MTL!, MBfD and LODs chunks parse identically. Three differences,
all proven from the data:

1. **MBfD record header:** 48 bytes like `.mcd`, but no bbox and no u32
   vert/attr counts — vert count is the HIGH u16 of u32[9], attr count the
   HIGH u16 of u32[10]. (M_Head u32[9]=0x0f6040ec → nv=3936 = LODs maxIdx+1;
   M_Body → nv=12726 = LODs maxIdx+1; u32[10]=0x00060000 → na=6.)
2. **POSITION attr header:** the POSITION attr carries its FORMAT in the
   semantic slot (`R32_G32_B32` + `float` + `vector`); all other attrs carry
   (semantic, format, type) exactly like `.mcd`. Detected by whether the
   semantic string looks like a format (`R*_G*_B*`).
3. **Skin:** 8 influences per vertex (`.mcd` uses 4) — validated by weight
   sums (~255) and indices < bone count. The converter exports the top 4.
   The head record carries ~3.1 MB of trailing morph data (face animation)
   after the skin block; the parser skips it via ENDM like `.mcd`.

Also: `.mdl` BaseModel has `M_transB_eyesha` (eyeshadow, no texture in the
pack — the texturer pairs it 1:1 with the unused `eyelash_color.dds`) and
`M_Head_Caruncle`, but no `M_TransB_eyelash` and no `M_Combinations`. The
`.mdl` skeleton is 209 bones (vs 175 base / ~330 attire in 2K26).

This unlocks the 2K23 Saturn mod (same CAK `.mdl` format) and any other
2K15–2K24 mod with the same converter — no new tool needed.

## The u32 index bug (fixed in this payload — FLAG for the models lane)

`tools/mcd2glb/mcd.py` read ALL `.mcd` indices as u16. Meshes with >65,535
verts use u32 indices in the file, so the old parser wrapped their indices
(maxIdx stuck at 65,535) AND under-advanced the LOD cursor, breaking every
LATER model's LOD entry in the same file (they parsed with `idx=[]` and the
converter emitted them unindexed — sequential triangulation, which renders as
shredded garbage). Found 2026-11-20 from the Kelly Kelly render (a white
triangle fan across the torso) and the Kendal Grey render (shredded bodysuit
+ boots). Fixed in `mcd.py` `_parse_lods`: meshes with >65,535 verts read
u32 indices. Verified: Kendal M_Outfit maxIdx 65,535 → 69,606 (verts
69,607), all 15 models in the file parse with indices (was 2); Kelly M_Gems
maxIdx 65,524 → 151,220; edge-length scan clean on all 4 re-converted GLBs
(worst median edge 0.029 m, was 0.39 m).

4 GLBs were re-converted + re-textured with the fix: `kelly_kelly_default`,
`kendal_grey_default`, `kendal_grey_outfit`, `nic_nemeth_2026`. The other 27 have no >65k-vert mesh and were unaffected.

**FLAG FOR THE MODELS LANE:** their 119-GLB official-2K26 batch was converted
with the UNFIXED parser. Any official 2K26 mesh with >65,535 verts is broken
the same way (wrapped indices + cascade). Their payload's `mcd.py` in
`~/workspace/bannon-2k26-models/payload/tools/mcd2glb/` has been fixed in
place by this lane (same file this payload ships), but their CONVERTED GLBs
need re-conversion for affected meshes + re-rendering. The coordinator should
have them scan their batch the same way (edge-length scan over all GLBs).

## The outfit-variant bug (fixed in this payload)

2K `*_Outfit.mcd` files are PARTIAL: each contains exactly ONE mesh
(M_Outfit — the singlet), meant to layer over the default attire in-game.
Converting an outfit as base + Outfit file alone renders a bald, barefoot
mannequin with singlet fragments (proven on PAC's outfit render,
2026-11-20). Fixed two ways:

1. `tools/mcd2glb/mcd2glb.py` now dedupes mesh names across input files,
   LAST file wins — so a 3-way conversion [base, default attire, outfit]
   keeps the full default model and the outfit's M_Outfit overrides the
   default's. (This payload ships `mcd2glb.py` with the fix; the models
   lane's copy was fixed in place too — same file, no conflict if theirs
   lands first, but the coordinator should take the NEWEST version of the
   file on merge.)
2. `texture_glbs.py` `collect_textures` now lets the LAST `.mcd` dir win
   for same-named textures (was first-wins), so an outfit's own
   `outfit_color` beats the default attire's. Verified on Big E (embedded
   texture matches the outfit file's, mean abs diff 0.22, vs 5.43 for the
   default's). Zero base/attire texture-name overlaps in the other 28
   attires, so the change is a no-op for them. (PAC/Bron/Kendal outfit
   textures are pixel-identical to their defaults anyway — the outfit
   differs in geometry, not texture.)

4 GLBs re-converted (3-way) + re-textured: `pac_26_outfit` (19 meshes,
81,004 tris), `big_e_outfit` (15 meshes, 65,466 tris),
`bron_breakker_outfit` (17 meshes, 89,666 tris), `kendal_grey_outfit`
(20 meshes, 257,937 tris). All 31 GLBs re-validate clean.

## Render notes (from the look-checks, 2026-11-20)

- **IShowSpeed WM42 cape:** the red cape (M_Jacket) renders flared up behind
  his head instead of draping down his back. This is FAITHFUL to the source
  `.mcd` — its own bbox extends 8.3 cm above the head top, so the mod's cape
  is modeled in a flared bind pose (2K's cloth sim drapes it in-game; Bannon
  has no cloth sim, so it stays flared). NOT a converter bug, NOT altered.
  Mars's call whether to re-pose it or leave it.
- **Beards — FIXED 2026-11-20 (render-fix lane):** the grey beards in the
  first batch were a REAL wiring error, not lighting. `M_Combinations` is
  the facial-hair mesh (beard/mustache shell, lower face) and it was
  colored flat grey (0.16, 0.16, 0.17). It now takes the wrestler's
  `HAIR_COLOR` like every other hair part. (The old note blaming EEVEE
  lighting was wrong — the renders were Cycles, and the grey was the flat
  color. See RENDER_FIX_REPORT.md.)
- **Finn Balor tights:** the tan thigh panels are the tights' texture design
  (cut-out style panels), not holes.
- **UV fix (render-fix lane, 2026-11-20):** the whole first batch was
  rejected by Mars — every texture was vertically mirrored because `mcd.py`
  flipped V (`(u, 1-v)`) when 2K's raw V is already glTF convention. All 31
  GLBs re-converted with raw V + re-textured + re-rendered. See
  RENDER_FIX_REPORT.md for the proof (4-way Blender test vs the mod's own
  screenshot).

## Textured GLBs — what changed vs the models lane

The models lane's GLBs are untextured (single white material). These are
TEXTURED: `texture_glbs.py` embeds the extracted `.DDS` colour textures as
glTF images (JPEG q88, max 2048px; PNG for real alpha), one material per
part, mapped by name. It also strips `COLOR_0` (a greyscale mask, not a
colour — leaving it in darkens/blackens the model). 340 textured parts,
141 intentional flat-colour parts (hair/teeth/tongue/mouthbag), 0
unresolved, 0 warnings. All 31 validate clean (0 joint-index problems, 0
zero-weight verts). PAC '26 was look-checked textured before the batch ran.

## Landing steps

1. **Flag.** CLEARED — Mars's plain-words go-ahead ~20:53 EST 2026-11-20
   covers the flagged work, including this landing. (The payload files were
   authored/converted in this workdir and were never flagged — only the
   repo git work was.)
2. **Branch:** `muse/joemashups-2k26` from `muse/web-upgrade`.
   NO merges — PR for Mars's review.
3. **Copy the payload** into the branch (paths above). The Bannon repo is
   5.87 GB — partial clone (`--filter=blob:none`) + sparse checkout ONLY,
   never a full clone. **NO-SPARSE-COMMIT LAW applies:** never commit from
   a sparse checkout without verifying the tree against the branch's real
   tree first (diff the root listing / compare tree SHAs). If the trees
   don't match, STOP. Prefer building the commit via the Git Data API from
   verified tree SHAs (the clip-link lane's PR #169 is the precedent).
4. **Run the wiring, in the branch:**
   ```
   python3 tools/models/merge_joemashups_models.py --check   # expect: 19 characters, 27 model entries, 17 new
   python3 tools/models/merge_joemashups_models.py
   python3 tools/models/gen_model_wiring.py
   ```
   This updates `src/data/model_sources.json` (91 → 108 characters on the
   scratch copy) and regenerates the bricks in `BANNON_v150.html` +
   `BANNON_v150.src.html`. Verified end-to-end in
   `~/workspace/joemashups-wireup/merge-test/` (merge + wiring generation
   both ran clean; PAC appears 3× in each HTML file).
   NOTE: `gen_model_wiring.py` is the models lane's file — it must already
   be in the tree (it lands with their PR) or be copied from
   `~/workspace/bannon-2k26-models/payload/tools/models/` first.
5. **gitleaks** before pushing (the payload has no secrets, but the rule is
   the rule).
6. **Push + open the PR** vs `muse/web-upgrade`. PR body: see PR_BODY.md
   in this workdir (or the summary in the lane's final report).

## Merge-order notes

- This branch adds NEW files only, except `src/data/model_sources.json`
  and the two HTML files (generated by the scripts). It does NOT touch the
  models lane's `index.json` / `roster-meta.json` / `merge_2k26_models.py`
  (separate filenames), so it composes with their PR either way round.
- If the models lane's PR lands FIRST: the merge appends to their
  `CM_PUNK` / `ROMAN_REIGNS` entries (verified in merge-test: +2 models
  each, defaults unchanged, canon fields filled where null).
- If THIS PR lands first: their merge will append the official 2K26 models
  to my `CM_PUNK` / `ROMAN_REIGNS` entries and PROMOTE the official model
  to default (their merge promotes 2K26 best) — which is the correct
  outcome either way (official 2K26 stays the default for Punk/Roman).
- The 12 canon-name proposals are NOT in `canon_name` (null until Mars
  approves). When he approves a name, set `canon_name` + flip status
  `candidate` → `numbered` in `roster-meta-joemashups.json` and re-run the
  merge (it fills null canon fields on existing entries).

## Follow-ups (not in this payload)

- **Normal maps** (`*_nrm.DDS`): need a DXT5nm channel swizzle + B
  reconstruction before they are valid glTF normal maps. Colour first,
  normals second.
- **2000s Edge for Razor's default**: hunt running (PWM → SmackTalks, 2K26
  first then older games, free/public only). When it lands, convert +
  render through the fixed pipeline and wire as Razor's default; Rated
  RKO demotes to 2nd/3rd attire.
- **Finn Mac manifest entry**: Finn Mac is NOT in the roster manifest —
  the manifest needs an entry when the mapping lands (book details in
  CANON_MAPPING.md).
- **Pink/grey Neville trunk variant**: not in the Neville `.rar` (only the
  grey/yellow Union Jack attire). Needs a separate pull.
- **Numerology for the 6 book characters**: the manifest has 0,0,0 (not
  computed). Computing them from the real counterparts' birth data is a
  mechanical follow-up if Mars wants the book characters numbered too.
- **Cena towel prop** (`cena_towel_prop.glb`): ships in the payload but has
  no roster wiring — the SNME attire already has the towel mesh built in
  (`M_Towel`). The prop is a spare for a future prop system.
- **In-game proof**: the renders are Blender proofs. In-game screenshots
  (models loaded in Bannon on the phone) are owed after the PR lands +
  deploys.
