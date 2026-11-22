# Kray-Z (Jay-Z) — full character, grafted default

**Kray-Z — The Wildcard.** Jay-Z archetype; The Dynasty + The Inner Circle.
Book 5 Pt 2 line 3024: "Kray Z (The Wildcard): A man with crazy eyes and
a twitch, holding a crowbar."

## The graft (2026-11-21)

The GTA V Jay-Z ped is head-only, so the head + teef were grafted onto a
full body. **Deliverable:** `kray_z_default.glb` (4,057,292 B; 7 meshes;
1 skin; 199 joints; 1.96 m tall) — Kray-Z's default model.

**Body: the Titus O'Neil suit body** (wave 3g). The grey suit + blue tie
is "The Mogul" to a T; the shirt collar + jacket hide the neck seam
completely; only the hands show skin (recolored to match the head).
Runner-up Farooq '99 rejected: chest tattoos baked into the body texture
and a risky bare-chest seam. Titus 2019 rejected: skin notably darker
than the head.

**Graft math (measured, not guessed):** head scale 1.052 (body head
height / GTA head height); glTF translation ty 1.098, tz +0.037 (face
fronts aligned). Skin tone matched by measurement: uniform 1.43x gain
on the body color buffer (body median 98,65,50 vs head 99,65,49).
Skinning: head verts bound J_Neck -> J_Head on a measured geometry band
Z 1.68-1.82 (2,818 J_Head-dominant, 1,305 J_Neck-dominant, 0
unweighted); teef 100% J_Head. Neck fit fixed across v6-v8 (radial
taper + cross-section shrink + scoop wing X-taper); dense raycast
after v8: 30/30 patch-pixel rays hit the jacket, 0 hit the head.

**Gates 10/10 PASS** (A0 indices, A1 structure, A2 UV orientation,
A3 texture assignment, A5 normals/winding 99.11%, A6 N/A for .mcd
bodies — identical to the source suit GLB — plus graft checks: all 7
meshes present, head UVs 91% skin, weights sum to 1, IBM max error
1.16e-06). **Renders 4/4 look-checked PASS** (`renders/`): front, back,
head close-up (lapel patch gone), posed (shoulder + thigh + spine; no
head-bone rotation — see the J_Head note below).

**J_Head pivot — FIXED 2026-11-22 (bone-twist lane):** the graft was
rebuilt on the Titus suit body re-converted with the fixed converter
(PR #264 ZYX Euler fix), so the skeleton is upright now — J_Head at
1.776 m, J_Hips at 1.087 m, exactly on the universal 2K26 rig (the old
graft's J_Head sat at knee height, 0.398 m, because the source suit GLB
was a pre-#264 conversion). The graft itself is unchanged: same head
scale/translation, same neck band, same skinning counts (2,818
J_Head-dominant / 1,305 J_Neck-dominant head verts, 0 unweighted; teef
100% J_Head), mesh bboxes identical to <=3e-07. Isolated head rotation
works now. Clip playback (Reach-Chop) PASS on the re-grafted GLB.

## The parts (from PR #239)

- `kray_z_head.glb` — 1,271,316 B; 4,123 vertices; 7,117 triangles;
  1 mesh; 7-bone skeleton (SKEL_ROOT, SKEL_Spine3, clavicles, neck, head,
  blush slider); diffuse texture only (see the stub note below).
- `kray_z_teef.glb` — 459,488 B; 1,180 vertices; 1,600 triangles;
  1 mesh; 32-bone facial skeleton (jaw, tongue, eyeballs, eyelids,
  eyelashes); diffuse + normal textures.
- Head + teef rendered **together** in one scene (`renders/kray_z_head_front.png`,
  `kray_z_head_side.png`): the teeth sit inside the mouth and the
  eyeballs sit in the sockets — the two parts align in ped space.

## The stub normal map (converter rule)

The mod's embedded `head_normal_000` is a **4x4 ATI2 stub** (144 bytes)
— a placeholder, not a real map. It decodes to flat (128,128,0), i.e.
tangent-space (0,0,-1): normals pointing INTO the mesh, which blacks the
whole head out in any PBR renderer. The converter
(`tools/gta/convert_ydd_glb.py`) now **skips any texture <= 8 px on its
longest side** and logs it, so the head ships diffuse-only and lights
from its own vertex normals. The same rule covers the mod's 4x4 wrinkle
maps/masks (unused). The real head normal map is not in the mod files.

## Skipped

- `hair_000_u.ydd` (936 B) is placeholder-sized — no hair mesh ships.
  The head's buzz cut comes from its diffuse texture.

## Wiring

`model_sources.json` entry (canon, The Dynasty, freeAgent); KRAY_Z in
NEW_CANON in `tools/models/gen_model_wiring.py`; default =
`kray_z_default.glb`; procedural 3JS goes to the very last attire slot,
never default, never first. RONYE rows are emitted by the same generator
run (byte-identical to PR #239's) so this PR merges cleanly with #239.

## Owed

- In-game fight verification for Kray-Z (showing/fighting/playing).
