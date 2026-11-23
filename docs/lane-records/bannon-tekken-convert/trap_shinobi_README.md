# Trap Shinobi — Tekken 8 T3 Yoshimitsu (default form)

Trap Shinobi's REAL default form: the T3 Yoshimitsu ninja model by
Carlos Suzara (Tekken 8 mod by fertexhid, tekkenmods.com/mod/4808).
The Urkel stand-in is NOT this character — the ninja is the default.

## Files

- `trap_shinobi.glb` (73.8 MB) — body + katana, two skins, fully textured.
  - `TrapShinobi` mesh: 150,225 verts / 273,136 faces, 4 materials
    (Head / Legs / Body / Arms), skin `Armature` (326 bones).
  - `TrapShinobi_Katana` mesh: 8,197 verts / 12,760 faces, 1 material
    (Swords, uses the Arms texture set), skin `Armature_Katana`
    (344 bones — all 326 body bones + 18 sword bones).
  - Textures embedded at 2K: diffuse as JPEG, normal / ORM
    (R=occlusion, G=roughness, B=metalness) / emissive as PNG.
    The emissive map drives the glowing eyes and muscle.
  - Height 1.94 m, meters, Y-up. No animations (bind pose).

## Notes for the game

- Two armatures, not one: the mod's body and katana skeletons differ
  by up to 7 cm in rest pose, so merging them would deform the mesh.
  Drive both with the same animation (same bone names) or attach the
  katana as a prop.
- The mod's `*_PRP` mesh is the same body geometry (+19 verts) and is
  NOT included — shipping both would double the vertex count and
  z-fight. The katana is the `*_KAT` mesh.
- The orange muscle (neck, spine, inner arms, calves) is the source
  design — exposed muscle tissue in the diffuse + emissive maps.
  Verified against the mod's preview images 2026-11-21.

## Provenance / pipeline

Converted 2026-11-21 with the Tekken 8 pipeline documented in
`TEKKEN_PIPELINE.md` (same directory): retoc unpack → ZenTools
Zen-to-legacy → `fix_classes.py` class repair → CUE4Parse GLB export
→ Blender texture binding + assembly + look-check render.

Source mod license: the mod is a community fan work; credit
fertexhid / Carlos Suzara. The "Ninja For Everyone" ESNOL mod
(tekkenmods.com/mod/5296) contains no model data (it only references
Raven's in-game model) and was NOT used.
