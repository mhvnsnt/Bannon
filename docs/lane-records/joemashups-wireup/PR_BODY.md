# JOEMASHUPS 2K26 mods — 23 free mods wired in, fully textured, render-fixed

23 free public mods from Pro Wrestling Mods (JOEMASHUPS) + the SES_HEAD
retro Orton pack, extracted, converted to GLB, TEXTURED from the mods' own
`.DDS` files, and wired into the roster with canon mapping.

**This PR supersedes the first (rejected) render batch.** Mars rejected all
31 first-batch renders — every texture was wrong. The root cause was found
in the converter (below), all 31 GLBs were re-converted, re-textured and
re-rendered, and every render was verified against the source before this
PR was opened. Full diagnosis + per-model verification:
`docs/JOEMASHUPS_RENDER_FIX.md`.

## What lands

- **19 characters, 30 attires + Cena towel prop** (31 textured GLBs, ~227 MB)
  at `assets/models/2k26/<slug>/` — PAC '26 (default PAC) + NXT Neville retro
  attire, Test, Rated RKO (Orton + Edge), Big E NXT, El Grande Americano,
  Kelly Kelly, Bron Breakker, Torrie Wilson, Nic Nemeth '26, Enjoy the Show
  pack (Roman, CM Punk, Kendal Grey, Austin Theory Vision, Logan Paul Vision,
  John Cena SNME), WM42 pack (Roman, CM Punk, Rusev, IShowSpeed, Finn Bálor
  '26, Randy Orton WM42), **plus the SES_HEAD retro Orton (2004–06 Legend
  Killer era — Drake Vane's DEFAULT; Rated RKO/WM42/tee/polo behind it)**.
- **ROOT CAUSE FIXED — the V-flip (render-fix, 2026-11-20):**
  `tools/mcd2glb/mcd.py` returned `(u, 1-v)` for every UV. 2K stores UVs in
  DirectX convention (v=0 at top), which is ALREADY glTF convention — the
  flip put every texture region on the wrong body part (thighs sampled the
  underwear region, abdomen sampled the hand islands, chest sampled black
  regions). Proven with a 4-way Blender render test against the mod's own
  screenshot: raw V is the only correct convention. The fix is in the
  canonical converter shipped here (byte-identical in all 5 workdir copies).
  **All 31 GLBs in this PR were re-converted with the fix.** Flag: the
  models lane's 119 already-converted official-2K26 GLBs were built with
  the flipped converter — they need re-conversion when that lane resumes.
- **Beard fix (2026-11-20):** `M_Combinations` (the facial-hair mesh) was
  colored flat grey (0.16, 0.16, 0.17) — Mars's "wrong beard color" defect.
  It now takes the wrestler's `HAIR_COLOR` like every other hair part.
  Verified on all 14 bearded models.
- **Verification gate (Mars's permanent-fix order, 2026-11-20):**
  `tools/mcd2glb/verify_gate.py` + `docs/PIPELINE_GATE.md`. Every converted
  model now passes an automatic gate before it can be delivered: structure,
  UV orientation (skin-region sampling — catches V-flips), texture
  assignment (embedded textures match the source DDS), parts completeness,
  render sanity, and reference match where the mod ships a screenshot.
  Proven with a negative control (a flipped-UV GLB fails A2 decisively).
  A model that fails the gate stops there — it never reaches Mars or a PR.
- **2K15–2K24 `.mdl` support:** `tools/mcd2glb/mcd.py` now reads `.mdl` files
  too (same container, `MDL!` at offset 0; vert count = high u16 of u32[9],
  attr count = high u16 of u32[10]; POSITION attr carries its format in the
  semantic slot; 8 skin influences). This also unlocks the 2K23 Saturn mod
  and any other 2K15–2K24 CAK mod with the same converter.
- **Converter bug fixed (u32 indices):** `tools/mcd2glb/mcd.py` read all
  `.mcd` indices as u16 — meshes with >65,535 verts use u32 in the file, so
  the old parser wrapped their indices AND broke every later mesh in the
  same file. Found from the Kelly Kelly + Kendal Grey renders (triangle fan
  / shredded outfit). Fixed in this PR; 4 GLBs re-converted + re-textured
  (Kelly, Kendal ×2, Nic Nemeth). The models lane's 119-GLB batch needs the
  same scan — see LANDING.md.
- **Outfit-variant bug fixed:** 2K `*_Outfit.mcd` files carry ONE mesh
  (M_Outfit, the singlet) meant to layer over the default attire — converting
  one alone renders a bald barefoot mannequin. `mcd2glb.py` now dedupes mesh
  names across input files (last file wins), so outfits convert as a 3-way
  merge [base, default, outfit]; `texture_glbs.py` lets the last source
  file's textures win. 4 GLBs re-converted + re-textured (PAC, Big E, Bron,
  Kendal outfits).
- **Fully textured GLBs.** The `.mcd` converter drops textures (one white
  material for every mesh — grey clay). `tools/mcd2glb/texture_glbs.py`
  embeds the extracted `.DDS` colour textures as glTF images (340 textured
  parts, 141 intentional flat-colour parts, 0 unresolved, 0 warnings) and
  strips `COLOR_0` (a greyscale mask, not a colour — leaving it in
  darkens/blackens the model). See `docs/JOEMASHUPS_TEXTURES.md`.
- **Canon mapping** (`docs/JOEMASHUPS_CANON.md`): 8 book characters
  (Orton → Drake Vane, Cena → The Marine, Logan Paul + Austin Theory →
  The Algorithm, CM Punk → The Saint, Edge → Razor, Test → The Exam,
  Finn Bálor → **Finn Mac** — Mars's ruling, spelling from the book, no K);
  PAC → **The Bastard** (approved by Mars 2026-11-20, with the
  disambiguation note: the wrestler is NOT the show "The Bastard", which
  is based on Bannon); Big E → **Goliath** (approved 2026-11-20 — book
  re-check found no book character based on Big E); 9 new-canon NAME
  PROPOSALS with numerology + astrology from real birth data (canon_name
  stays null until Mars approves). All 12 original proposals were
  re-checked against all seven books first — 2 withdrawn (Theory, Balor:
  both already had book characters), 1 approved (Goliath), 9 stand.
- **Default rule (Mars):** book characters default to the OLDEST version
  (Orton → SES_HEAD retro 2004–06, not Rated RKO or WM42); new-canon
  characters default to the newest (PAC '26, not Neville NXT).
- **No-demote merge** (`tools/models/merge_joemashups_models.py`): for CM Punk
  and Roman Reigns (already covered by the official 2K26 payload) the
  JOEMASHUPS models are EXTRA ATTIRES only — the official default stays.
  Canon fields are filled only where the existing entry has them null.
  The procedural model stays as the LAST attire slot (legacy), never the
  default — per Mars's standing rule.

## Verified

- **Automated gate: 31/31 PASS** (Stage A + Stage B) — structure, UV
  orientation, texture assignment (embedded body/head textures match the
  source DDS, mean abs diff < 2), parts completeness, render sanity
  (central-band black 1.0–2.5%, max 12%), reference match.
- **Eyes-on verification: 31/31 PASS.** Every render checked against the
  mod's own texture files + Mars's defect checklist (no thigh pattern, no
  black chest square, no black face mark, correct beard color, textures on
  the right meshes). The 3 retro Ortons were checked SIDE BY SIDE against
  the mod's own in-archive screenshots and match exactly (tribal tattoo on
  the LEFT upper arm, "RANDY ORTON / LEGEND KILLER TOUR" tee text legible
  and right-side up, red/maroon polo). Neville matches Mars's spec exactly:
  grey trunks with a YELLOW/GOLD panel + UNION JACK on the left hip, long
  hair, little goatee. JOEMASHUPS mods ship no reference screenshots — said
  explicitly per model in the report; verification for those is render +
  texture cross-check + gate.
- All 31 GLBs validate clean (0 joint-index problems, 0 zero-weight verts).
- Merge + wiring generation ran end-to-end in scratch: 19 characters, 27
  model entries, 17 new roster entries (91 → 108); CM Punk +2 models
  (default unchanged, canon_name filled: The Saint, status → canon); Roman
  +2 models (default unchanged, numerology/astrology filled).
- Textured front renders of all 31 GLBs (Blender Cycles, 32 samples,
  768×1024, 3/4 front). The pink/grey Neville variant is NOT in the `.rar`
  (separate pull needed).

## Not in this PR

- Normal maps (`*_nrm.DDS`) — need a DXT5nm swizzle first (follow-up).
- 2000s Edge for Razor's default (Edge 2000 / 2001–02, Brood + Edge &
  Christian eras) — hunt running; Rated RKO is the placeholder default
  until it lands.
- Finn Mac manifest entry — Finn Mac is not in the roster manifest yet;
  the manifest needs an entry when the mapping lands (book details in
  `docs/JOEMASHUPS_CANON.md`).
- Numerology for the 6 book characters (manifest has 0,0,0 — follow-up).
- In-game screenshots — owed after merge + deploy (renders are Blender proofs).

## Landing

Branch `muse/joemashups-2k26` vs `muse/web-upgrade`. No merges — for Mars's
review. Composes with the models lane's PR either way round (separate index/
meta/merge filenames; the no-demote rule keeps the official 2K26 defaults).
