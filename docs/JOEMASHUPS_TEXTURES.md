# JOEMASHUPS 2K26 Mods — How the Textures Got In

The `.mcd` → GLB converter (`tools/mcd2glb/mcd2glb.py`) drops textures: it
emits ONE white material (`2k26_default`) for every mesh, so the converted
models render as grey clay. Mars's rule (2026-11-20): never show a grey clay
model, never show a flat texture sheet — the full model, textured, in the
full outfit, skin and colour on.

The textures ARE in the mod archives (each `.mcd`/`.mdl` ships with a
`Textures/` dir of `.DDS` files, one `*_color` per part).
`tools/mcd2glb/texture_glbs.py` wires them into the converted GLBs after
conversion. Every GLB in this payload is textured — 31 GLBs, 340 textured
parts + 141 flat-colour parts, 0 unresolved grey.

## How it works

1. **Read the manifest** (`assets/models/2k26/joemashups-index.json`): each
   attire lists its two source `.mcd` files (baseModel + attire). Each
   `.mcd` has a sibling `Textures/` dir.
2. **Map mesh → texture by name.** The converter names meshes after the
   `.mcd` materials (`M_Body`, `M_Head`, `M_Outfit`, `M_Tights`, ...).
   The texture for a part is `<part>_color.DDS` in one of the two
   `Textures/` dirs. Matching rules, in order:
   - direct (`tights` → `tights_color`);
   - strip trailing digits (`l_a_acce8` → `l_a_acce_color`);
   - alias table (`nail` → `nails_color`, `undwear` → `underwear_color`);
   - caruncle → `head_color` (the eye caruncle's UVs sit in the head
     texture);
   - substring (`towel` → `cena_towel_color`);
   - 1:1 elimination: if exactly one mesh and exactly one unused colour
     texture remain, they belong together (Kendal Grey's `l_a_acce` mesh +
     `nails_color`; the Cena towel prop's `6385` mesh + `cena_towel_color`).
   - fallback: every `Textures/` dir under the mod root is searched, with
     the `.mcd`'s own dirs winning — so Cena's SNME attire finds the towel
     texture in the towel prop's dir, while PAC's two attires never swap
     outfit textures.
3. **Convert DDS → JPEG/PNG.** PIL reads the DXT1/DXT5 colour maps. Max
   dimension 2048 (4096 sources are downscaled with LANCZOS). Opaque maps
   become JPEG q88; maps with real alpha (eyelash) become PNG with
   `alphaMode: MASK`, cutoff 0.5.
4. **Embed as glTF.** Images + textures + one material per part
   (`jm_<part>`), each primitive's `material` re-pointed. Materials are
   shared when two meshes use the same texture (e.g. `M_Outfit` +
   `M_Outfit_strapsDown`).
5. **Strip COLOR_0 from every primitive.** The `.mcd` COLOR attribute is a
   GREYSCALE region mask / AO (R=G=B=A, mean ~0.67 on the body, ~0.01 on
   hair), not a colour. Left in, glTF multiplies it into the base colour
   and darkens or blackens the model.

## Parts with no colour texture (flat colours, by design)

- **Hair** (all variants: `hair`, `hair2`, `hair_alpha`, `hair_cs`,
  `hair_cs_nohat`, plus `joe`/`object0`/`h_acce`/`mesh` — hair pieces
  verified by mesh bounds): per-wrestler hair colour from their real look
  (see the `HAIR_COLOR` table in `texture_glbs.py`). Hair has only flow/rai
  maps in 2K; the colour lives in the binary `.jmtl` material tint, which
  this script does not parse.
- **Teeth** (white), **tongue** (dark pink-red), **mouthbag** (dark red).
- **Combinations** (dark grey): the fabric/tape mesh with only flow/rai
  maps and no colour texture.

## What is NOT wired yet

- **Normal maps** (`*_nrm.DDS`): present for nearly every part and PIL CAN
  read them, but they are DXT5nm (normal X in the alpha channel, Y in
  green) and need a channel swizzle + B reconstruction before they are
  valid glTF normal maps. Follow-up pass — colour first, normals second.
- **Flow/rai maps** (`hair_flow`, `hair_rai`, `combinations_flow`): 2K's
  anisotropic hair/fabric shading. No glTF equivalent; skipped.

## 2K24 `.mdl` notes (SES_HEAD retro Orton)

The `.mdl` BaseModel has `M_transB_eyesha` (eyeshadow) instead of
`M_TransB_eyelash`, and no `M_Combinations`. The pack ships no eyeshadow
texture, so 1:1 elimination pairs the eyesha mesh with the unused
`eyelash_color.dds` (alpha-tested dark strands — reads as a lash line).
`M_Head_Caruncle` maps to `head_color` as usual. Hair colour is per
`(slug, attire)` now (`HAIR_COLOR_ATTIRE`): retro Orton gets short dark
brown (0.09, 0.07, 0.05), not Rated RKO's lighter brown.

## Re-running

`python3 tools/mcd2glb/texture_glbs.py` — reads `converted/index.json`,
writes textured GLBs to `converted-textured/` + `texture-report.json`.
Idempotent (re-running rewrites the same files). To re-texture a single
GLB, call `texture_glb(slug, glb_rel, mcd_files, log)` from the module.

## Proof

Textured front renders of all 31 GLBs are in the lane workdir
(`joemashups-wireup/renders/`, `*_front.png`). PAC '26 was look-checked
first: skin tone, black eye paint + grey beard, long dark hair, navy
singlet, black towel, black wrist tape/kneepads, laced boots — all mapping
to the right parts, no flipping, no black patches.
