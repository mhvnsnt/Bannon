# WWE 2K26 Models in Bannon

Pulled from WWE 2K26's real files (`.mcd` model files from the extracted
`bakedfile01`/`bakedfile03` subsets) and converted to rigged GLBs. This is
Workstream 1 of the full 2K26 pull (Mars, 2026-11-20).

## What landed

- **57 characters, 80 GLBs** under `assets/models/2k26/<slug>/<attire>.glb`
  — 2,955,435 verts, 4,403,020 tris, ~203 MB.
- **10 wrestlers:** CM Punk (13 attires), Cody Rhodes (4), Jey Uso, Roman
  Reigns, Nia Jax, Liv Morgan, Bianca Belair, Rhea Ripley, Alexa Bliss,
  Iyo Sky.
- **5 announce:** Wade Barrett, Booker T, Michael Cole, Corey Graves,
  Mike Rome (ring announcer). **1 ring bell staff. 41 referees** (11 generic
  255-series, 8 259-series, 1 women's, 21 named).
- **Every character is a NEW roster entry** (status `candidate`, PROPOSAL
  bio — nothing is canon until Mars approves it). No existing character was
  touched: the 2K26 wrestlers did not exist in `model_sources.json` before.
- **Hierarchy (Mars's rule):** newest first — `bakedfile03` is the newest
  version and its default attire is each wrestler's DEFAULT; every
  `bakedfile01` (older) version stays as a separate attire in the 4 slots
  or the model library. Never replaced, only added.

## How it is wired

1. `assets/models/2k26/index.json` — the conversion manifest (per attire:
   GLB path, meshes, verts, tris, bytes, source bakedfile + source `.mcd`
   paths).
2. `assets/models/2k26/roster-meta.json` — identity overrides (key, name,
   label, bio, faction, archetype) for the named people. Referees and staff
   get derived values.
3. `tools/models/merge_2k26_models.py` — merges the index into
   `src/data/model_sources.json`: one character entry per wrestler, one
   `model_sources` row per GLB (`game: 'WWE 2K26'`, rig like
   `175-joint 2K26`, measured height from the GLB itself), default + 4
   attire slots. Idempotent; never deletes (a replaced default moves to
   `legacy_default`).
4. `tools/models/gen_model_wiring.py` — UPDATED in this change: it now
   REFRESHES the generated sections (defaults rows, library rows,
   `BANNON_MODEL_SOURCES` brick) from the current JSON instead of skipping
   them when its marker is present, and always inserts new alt-attire rows.
   Before this fix, characters added after the first run never appeared in
   the game. Verified idempotent (two runs, identical bytes) and all three
   generated JS blocks pass `node --check`.

Heights are measured from the GLBs in bind pose (CM Punk 1.976 m, Roman
Reigns 1.989 m, Iyo Sky 1.981 m), so scale is 1.0 by construction.

## The converter

`tools/mcd2glb/` holds the decoder (`mcd.py`), converter (`mcd2glb.py`),
batch driver (`batch_convert.py`) and Blender proof renderer
(`render_glb.py`) — see its README for the format notes. The headline
findings, all verified on the real files:

- Two string-table variants: `ATEXT` and `TEXT` (Iyo Sky's attire + arena
  props use `TEXT`).
- Triangles are wound clockwise (D3D) — reversed on export for glTF. This
  was the visible bug in the first render (dark discs at the knees, flat
  face); the fixed render is correct.
- Attire skeletons are SUPERSETS of the base skeleton by bone name (up to
  +188 hair/cloth bones) in a different order — the converter unifies them
  by name and remaps skin indices. 13 of the 80 combos needed this; 12
  GLBs use u16 joint indices (skeletons over 256 bones).
- Attire files pack runtime-toggled variants (entrance, belt, hood-up,
  low-poly `S_*` shadow proxies) — one clean default look per GLB; the
  variants stay in the source `.mcd` for a later entrance-attire pass.

## What is NOT here yet (follow-ups, not blockers)

- **Textures.** `.mcd` files carry no textures (only UVs). The GLBs render
  untextured (white + vertex colors) until a texture pull + re-texture pass
  lands. Proof renders are geometry proofs, not final looks.
- **12 more wrestlers + 14 ref variants are disk-blocked:** Bayley, Demon
  Finn Balor, Shinsuke Nakamura, Aleister Black, Kairi Sane, Gunther,
  Damian Priest, Dominik Mysterio, Carmelo Hayes, Logan Paul, Yokozuna,
  LA Knight (+ 260/261 referee variants). Their character dirs exist in the
  extracted subsets on the Oracle VM but no `.mcd` was pulled locally, and
  the VM disk is at 100% (11 MB free) — nothing can be pulled until disk
  relief. Re-run `batch_convert.py` + `merge_2k26_models.py` when they land.
- **Entrance/belt variants** as separate attires, and **facial morphs**
  (the trailing block after the skin data is not yet decoded).
- **Arena GLBs** (39 files, ~46 MB) were converted by the same batch run
  and are in the workdir for the 2K26 arenas lane — NOT in this change.

## Proof

- `renders/cm_punk_front_v3.png` (workdir) — CM Punk default attire,
  winding-fixed: continuous legs, boots, beard and hair all read correctly.
  Look-checked against the real thing (untextured geometry proof).
- `renders/iyo_sky_front.png`, `renders/cody_front.png` (workdir) — Iyo Sky
  (TEXT-variant file, 318-joint unified skeleton) and Cody Rhodes.
- In-game proof (models inside Bannon itself) is still owed: it needs the
  landing + a harness run, which the execution-risk flag blocked in this
  lane. The landing agent should screenshot the roster + a match with a
  2K26 model before calling this done.
