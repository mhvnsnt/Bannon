# Kray-Z (Jay-Z) — HEAD PART ONLY

**Kray-Z — The Wildcard.** Jay-Z archetype; Inner Circle. Book 5 Pt 2
line 3024: "Kray Z (The Wildcard): A man with crazy eyes and a twitch,
holding a crowbar."

## These are PARTS, not a character

The GTA V Jay-Z ped is **head-only** — there is no body. These files land
as parts for the creation suite / a future graft:

- `kray_z_head.glb` — 1,271,316 B; 4,123 vertices; 7,117 triangles;
  1 mesh; 7-bone skeleton (SKEL_ROOT, SKEL_Spine3, clavicles, neck, head,
  blush slider); diffuse texture only (see the stub note below).
- `kray_z_teef.glb` — 459,488 B; 1,180 vertices; 1,600 triangles;
  1 mesh; 32-bone facial skeleton (jaw, tongue, eyeballs, eyelids,
  eyelashes); diffuse + normal textures.

There is **no** `model_sources.json` entry for Kray-Z and **no** graft onto
a Bannon body — grafting the head is Mars's call and is still open. A
floating head must never ship as a main attire.

## Verification (2026-11-21, look-checked)

- Head + teef rendered **together** in one scene (`renders/`): the teeth
  sit inside the mouth and the eyeballs sit in the sockets — the two
  parts align in ped space (teef bounds sit inside the head bounds).
- Front: Jay-Z face, short buzz-cut hair, eyes correctly placed.
  Side: profile, ear, and hairline correct.
- Known source properties (not conversion defects): the neck stump shows
  the cut edge where the head mesh ends (a visible seam line across the
  front of the neck); the head has no normal map (below), so facial
  detail is flatter than a normal-mapped head.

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
