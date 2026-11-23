# Bannon live check — 2026-11-22 (run 2026-11-23 00:07 EST / 05:07 UTC)

No git auth used. All checks via public curl + local file inspection.

## 1. Live build — http://132.145.194.139/bannon/BANNON_v150.html

- HTTP: **200 OK** (nginx/1.24.0 Ubuntu)
- Size: **5,614,597 B** — exactly matches the earlier verified size (5,614,597 B)
- SHA256: `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c`
- Last-Modified: **Sun, 22 Nov 2026 16:49:46 GMT**
- ETag: `"6b031d2a-55ac05"` (hex 0x55ac05 = 5,614,597)
- Fetch time: 2.87 s; copy saved at /tmp/BANNON_v150.html

### vs the 663,248 B reading in bannon-all-md-landed.md (line 17)

That file records a run where the same URL returned HTTP 200 but only
663,248 B with 0 hits for the new bricks. **The current live fetch does NOT
reproduce that reading**: the server now returns the full 5,614,597 B.
The 663,248 B figure was therefore a transient/truncated fetch (or a
different server state at that moment), not the current live state.
Caveat: size match alone does not prove byte-identical content to the
earlier verified build — no earlier SHA256 is on record to compare against.
The SHA256 above is now the baseline for future comparisons.

### Marker grep counts (in the 5,614,597 B file)

| Marker | Count |
|---|---|
| BANNON_2K26_TIER0 | 0 |
| BANNON_SDB2K26 | 8 |
| BANNON_CREATE_SHOW_2K26 | 10 |
| BANNON_2K26_MODES | 4 |
| BANNON_GODWITHIN_ISLAND | 11 |
| BANNON_HIDDEN_PROPS | 0 |
| BANNON_DIVING_FINISHERS | 0 |
| BANNON_MOVESET_CREATOR | 0 |
| BANNON_COMEBACKS | 0 |

So 4 of 9 markers are present (SDB, CREATE_SHOW, MODES, GODWITHIN_ISLAND);
the 5 "new brick" markers (TIER0, HIDDEN_PROPS, DIVING_FINISHERS,
MOVESET_CREATOR, COMEBACKS) are all still absent from the live build.
Largest other marker families present: BANNON_UNIVERSE 156, BANNON_FX 87,
BANNON_STORY 82. Nothing new is live beyond what the marker counts show;
a fresh phone_play census on a git-authed machine is still the real proof
step, per the note in bannon-all-md-landed.md.

## 2. Shinobi lighting — ~/workspace/bannon-rings-6-8/

- `viewer/render.html`: 50,374 B, modified Nov 23 00:07. `shinobiRig`
  referenced 2× (definition + wrapper comment, lines ~250–252, 507).
  SHINOBI_CFG at line 35 (label 'SHINOBI 99 / Level 99', dark:true,
  accent #39ff14 green, accent2 #00e5ff cyan). Lighting + crowd rig
  section lines 227+. `shinobi_arena` / `shinobi_ring` configs at lines 65.
- Lit renders in `renders/` (all 1280×720 except inside 1280×520):
  - shinobi_arena_inside_lit.png — 228,992 B, Nov 22 22:50
  - shinobi_arena_wide_lit.png — 430,010 B, Nov 23 00:03
  - shinobi_arena_close_lit.png — 704,207 B, Nov 23 00:03
  - shinobi_ring_wide_lit.png — 171,082 B, Nov 23 00:03
  - shinobi_ring_close_lit.png — 667,489 B, Nov 23 00:03
  - (unlit counterparts from Nov 22 22:38–22:47 also present)
- Textured, not grey — pixel sampling of the lit renders: close-ups show
  1,489–1,680 distinct sampled colours with grey fraction 0.42–0.48;
  wide shots are darker (mean brightness 4–8, grey fraction 0.73–0.93),
  consistent with the dark-venue config (dark:true) and a mostly-dark
  arena, not with untextured grey geometry.
- GLB texture counts (parsed JSON chunk):
  - `glb/shinobi_island_arena.glb` — 2,853,124 B, **33 embedded images /
    33 textures, 35 materials, 36 meshes** (shinobi_tex_*.png set)
  - `glb/shinobi_island_ring.glb` — 1,668,060 B, **2 images / 2 textures,
    7 materials, 8 meshes** (shinobi_mat.png, shinobi_apron.png)
- `viewer/shinobi_tron.png` — 119,359 B, Nov 23 00:04.
- Verdict: Shinobi lighting rig + lit renders exist and the arena/ring
  GLBs carry real embedded textures. The renders are dark by design
  (night venue); brightness is an owner creative call, not a texture gap.

## 3. Disk

- /tmp (tmpfs 512M): **31M used, 482M avail, 6%** — recovered; the
  earlier 100%-full state is gone.
- / (overlay 7.5G): 382M used, 6.9G avail, 6%.
- /home/hatch: 150G, 29G used, 121G avail, 20%.
