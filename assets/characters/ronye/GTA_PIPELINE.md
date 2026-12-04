# GTA V ped → GLB pipeline

Converts GTA V add-on peds (`.ydd` + `.ytd`) to rigged, textured GLBs.
Converter: `tools/gta/convert_ydd_glb.py`. Built 2026-11-21 for Ronye
(Kanye West, full ped) and Kray-Z (Jay-Z, head-only part).

## Toolchain

- **fivefury 0.5.1** (pip) — parses `.ydd`/`.ytd`. Install with a workspace
  TMPDIR: the VM's /tmp is a 512M tmpfs and the pip build runs out of
  space there (`mkdir -p tmp && TMPDIR=$PWD/tmp pip install fivefury==0.5.1`).
- **Pillow** — DDS → PNG (reads BC1/BC3/A8R8G8B8; BC7 needs FFmpeg, see
  `tools/mcd2glb/dds_load.py` if a ped ever ships BC7).
- The converter writes the GLB itself (no pygltflib dependency for writing);
  it embeds diffuse + normal as PNG.

## The data model (proven by probe, not guessed)

- A ped `.ydd` is 6 component drawables: hand, feet, lowr (legs), head,
  uppr (torso), hair. The **98-bone skeleton lives on the head drawable**;
  every mesh is skinned; `mesh.bone_ids` is the identity map, so blend
  indices are direct skeleton indices; weights sum to 1.0.
- Meshes are genuinely indexed. UV channel 0 is real; channel 1 (where
  present) is denormal garbage (~1.4e-45) — use channel 0 only. UVs are
  used as-is: GTA's DirectX convention is already the glTF convention
  (same as the `.mcd` pipeline proved — never flip).
- Materials name textures via params: `DiffuseSampler` / `BumpSampler` /
  `SpecSampler`. Texture formats: BC1=0, BC3=1, BC7=4, A8R8G8B8=5.
- Bones expose clean TRS (`translation`, `rotation` quaternion, `scale`,
  `parent_index`) plus `inverse_bind_transform`. The `transformations`
  matrices are row-major with translation in the last row and a junk
  `transform_unk` Vector4 (0, 4, -3) in the 4th column — **do not decode
  them; compute inverse bind matrices from TRS instead.**
- GTA is Z-up; glTF is Y-up. Rotation R = -90 deg about X:
  (x, y, z) -> (x, z, -y), baked into the ROOT bone's local TRS only
  (child bones unchanged); IBMs computed from the rotated hierarchy.
  The ped faces +Z in glTF space (verified: eye bones +0.09 ahead of the
  head joint).
- Head-only peds (Jay-Z) have their own small skeletons: the head
  `.ydd` carries 7 bones, the teef `.ydd` 32 facial bones. Convert each
  `.ydd` to its own GLB; do not merge into one multi-skin GLB.

## Quirks fixed permanently in the converter

1. **Trailing checksum after the deflate stream.** The Kanye `.ydd`
   carries 4 trailing bytes (`d8e17d1c`) after its deflate stream and
   fivefury is strict — it rejects any trailing data. The converter
   decompresses tolerantly and trims the tail only after verifying the
   decompressed size == the header total size (15,466,496 B for Kanye).
2. **Embedded textures.** A drawable's `embedded_textures` (head normal,
   spec, wrinkle maps/masks) live in the `.ydd`, not the `.ytd`. The
   converter merges them into the texture pool, extracted to a separate
   `embedded/` subdir so an embedded copy can never overwrite the `.ytd`
   copy on disk; the `.ytd` copy wins on a name conflict.
3. **Stub textures.** Mods ship <= 8 px placeholder textures (the Jay-Z
   head's embedded normal is a 4x4 ATI2 stub decoding to flat (128,128,0)
   — tangent-space (0,0,-1), normals pointing into the mesh, which
   blacks the whole head out in PBR). The converter skips any texture
   <= 8 px on its longest side, logs it, and the report records the
   named texture separately from what was actually embedded.
4. **Hair material** gets `alphaMode: MASK`, cutoff 0.5 (shader
   `ped_hair_cutout_alpha`).

## Rendering (Blender 4.0.2, Cycles CPU)

- Env fixes (post-reboot Blender aborts without them):
  `XDG_RUNTIME_DIR=/tmp/xdg-runtime`, `LD_LIBRARY_PATH` to the local
  libEGL copy, under `xvfb-run -a`. `scene.world` is None after
  `read_factory_settings(use_empty=True)` — create it.
- **Blender is Z-up; the glTF importer maps glTF (x, y, z) to Blender
  (x, -z, y).** Camera, light, and pose axes in render scripts must be
  in Blender space: the figure stands along Z, faces -Y.
- **Blender synthesizes a radius-1 "Icosphere" mesh per glTF import**
  (not in the GLB — trimesh/pygltflib confirm the mesh counts). It sits
  at the origin, swallows the camera and any bbox computed from
  `bound_box`. Delete `Icosphere*` objects after import and compute
  bboxes from vertex data.
- Light energies are distance-sensitive: the full-body rig (300/120/200 W
  at ~3 m) overexposes a head close-up at 0.85 m — use ~60/25/40 W there.

## Verification gate (run before landing)

- Structural: joint count, skeleton root, bbox height, max
  |IBM x world - I| (Ronye: 5.9e-08), no NaN, JOINTS_0 < joint count,
  weights sum to 1.
- Renders, look-checked: front, back, side, head close-up, and a POSED
  render (arms raised, elbows bent — bind-pose renders alone are not
  enough; the posed render is the skinning proof).
- Text + logos must read correctly, not mirrored (Champion chest logo,
  SUPREME back print, sleeve script — all verified on Ronye).
