# Six-sided and eight-sided rings — got another way

Owner, 2026-11-22: "You gotta get the six-sided and eight-sided rings another
way. They're not in the WWE 2K files. There's mods and stuff for them though.
And that's why you couldn't render them because you gotta go get them first."

Done 2026-11-22. Everything below is in `~/workspace/bannon-rings-6-8/`.

## 1. What the mod search found

### Six-sided — the 2K26 mod is real, and it is paywalled (not bought)
- The AAA six-sided ring (yellow mat, BARDAHL branding, turquoise ropes)
  and the IMPACT six-sided ring (blue ropes) in the Oct 14–16 2026 footage
  were shared on X by **Titavius**; the Nov 4 2026 footage credits
  **@ChucketCharls64 and team**.
- The mod is **ChucketCharls64's**. Distribution: early access on Discord
  (`#early-access-mods`) for Patreon members — same pattern as his other
  2K26 mods (BoothLab, AltBelts, LA YESCA, AAA Mixed Tag titles).
- **Price: Patreon starting at $5/month** (1,517 members, 53 exclusive
  posts, verified 2026-11-22 on patreon.com/ChucketCharls). No per-mod
  price listed; the six-sided ring has no public Patreon post of its own
  found.
- **No public download found anywhere**, searched 2026-11-22:
  prowrestlingmods.io, Patreon, X, Operation Sports, Facebook/Instagram
  reels (Oct 14 – Nov 4 2026). The reels are video only. Do NOT bypass
  the paywall — getting the actual mod file is a $5/mo Patreon join
  (owner decision, not bought here) or waiting for it to go free.
- Titavius's own Patreon (patreon.com/titavius) lists arenas as
  "Available Now! On Discord" — the six-sided ring is not listed there
  as a separate download either.

### Eight-sided — no mod exists anywhere found
- Searched 2026-11-22: 2K26 mods, TNA/WCW, other wrestling games, Blender
  models, mod sites. **No eight-sided ring mod or file exists.** Built
  one instead (see §3) by generalising Bannon's six-sided builder.

### Other real six-sided sources in hand
- **Def Jam Vendetta recomp (GPL-3.0)** — a real six-sided ring file:
  `standard/arenas/THE FACE CLUB SIX SIDES/model.arena` (2,774,816 B)
  + `arena.json` (6 sides, rope distance 35 dm, mat height 10.5 dm,
  rope heights 24.1/19.3/14.5 dm, apron inner 34 / line 38.5 / outer
  43 dm, ring side 41 dm, outside wall 77 dm). Extracted to
  `source/defjam-face-club-six-sides/` with its two screenshots and
  textures. Its parameters agree with the TNA dimensions used to build
  the GLBs below. `model.arena` is a binary arena format — not yet
  converted to GLB; the parameters were used, the file is kept as source.
- **TNA Impact! PS2** — the game itself has a six-sided ring. The full
  archive is on disk in `~/workspace/bannon-tna-impact-ps2/` (36 pieces,
  3,516,743,481 B, SHA-256 edc27224…, being landed into Bannon as its
  own PR). Extracting its ring geometry is a follow-up lane — the PS2
  archive format is not decoded yet.
- **Neckbreaker: Visceral Pro Wrestling** (unreleased) advertises a
  4- or 6-sided ring choice — no build, no file, design only.

## 2. What was built

`build_rings.py` — a generalisation of Bannon's own
`assets/reference/modhunt/glb/rings/build_sixsided_ring.py`
(SHA 6f445e4f, mod-content-hunt lane 2026-11-19) from 6 sides to N sides.
Two bugs in the original fixed along the way: the steel-steps yaw
rotated the steps 90° off (depth ran sideways), and the steps floated
~0.6 m off the mat edge (first step now touches the skirt).

Dimensions (metres, Y-up, centred at origin):
- **6-sided:** TNA/AAA dimensions from the repo script — 18 ft
  (5.486 m) corner-to-corner inside the ropes, 9 ft (2.7432 m) per
  side; mat 40 in (1.016 m) above the floor; apron 12 in (0.3048 m)
  beyond the ropes; 3 ropes at 20/38/56 in; 6 posts, 6 in dia,
  60 in above the mat. Flat-top hexagon, flat sides at +/-Z.
- **8-sided:** UFC-octagon diameter, 30 ft (9.144 m) corner-to-corner,
  side 3.499 m; mat 1.067 m (2K26 scale, matches the live ring kit);
  same rope/post heights as the 6-sided ring.

## 3. Files — GLBs, verified

`glb/` — all parsed back and tri-counted after writing.

| File | Sides | Look | Meshes | Tris | Bytes |
|---|---|---|---|---|---|
| `sixsided_aaa.glb` | 6 | AAA mod look — yellow mat, turquoise ropes | mat, skirt, posts, ropes, turnbuckle_pads, steel_steps | 864 | 77,384 |
| `sixsided_impact.glb` | 6 | IMPACT mod look — dark blue mat, blue ropes | same 6 | 864 | 77,436 |
| `sixsided_bannon.glb` | 6 | Bannon orange accent (repo script colours) | same 6 | 864 | 77,404 |
| `eightsided_ring.glb` | 8 | Roped octagon, red ropes/pads | mat, skirt, posts, ropes, turnbuckle_pads, steel_steps | 1,140 | 100,628 |
| `eightsided_cage.glb` | 8 | UFC-style octagon cage, translucent dark fence panels instead of ropes | mat, skirt, posts, turnbuckle_pads, cage_fence, steel_steps | 660 | 60,308 |

Branding note: the AAA and IMPACT looks reproduce the mod footage's
colours. Per the owner's rebrand direction (no WWE/AAA/IMPACT branding
stays on a ring in Bannon), these are **mod replicas, labelled as such** —
the Bannon-canon rebrand of these rings (LUCHA ETERNAL six-sided,
OCTAGON eight-sided) is a separate step, using the branding measurements
in `~/workspace/bannon-branding-measurements.md`.

## 4. Renders — real geometry, not schematics

`renders/` — 10 PNGs, 1280×720, rendered the same way as the actual
arenas: three.js r160 GLTFLoader in headless Chromium (SwiftShader),
from the GLBs above. Viewer in `viewer/` (`render.html` + `vendor/`,
scenes `six_aaa`, `six_impact`, `six_bannon`, `eight_ring`,
`eight_cage`; shoot with `shoot.py`). All 10 shots completed, 0 errors;
tri counts in the render match the GLB counts exactly (864 / 864 /
864 / 1,140 / 660). Three renders were visually checked:
- `six_aaa_wide.png` — yellow hexagonal mat, teal ropes, 6 posts/pads.
- `six_impact_wide.png` — blue hexagonal mat, blue ropes, 6 posts/pads.
- `eight_cage_wide.png` — octagonal translucent fence enclosure, 8 posts.
- `eight_ring_wide.png` — roped octagon, 8 posts, red ropes.

Known render quirk: the skirt is near-black, so against the dark
background the steel steps can read as floating beside the ring — the
geometry touches the skirt; it is a contrast artifact, not a gap.

## 5. What is still NOT in hand

1. The actual ChucketCharls64 2K26 six-sided mod file — Patreon
   $5/mo + Discord, not bought, not downloaded. Owner call.
2. The TNA Impact! PS2 ring geometry — archive on disk, extraction
   lane still open.
3. The Def Jam `model.arena` binary converted to GLB — parameters
   used, file kept as source.
4. These GLBs are **not yet wired into Bannon** (creator, collision,
   camera) and **not yet in the actual-arenas artifact** — hand the
   verified GLBs + renders to that artifact next.
   - UPDATE 2026-11-22 (TNA rebrand lane): the TNA six-sided ring IS now
     wired — rebranded LUCHA ETERNAL as `glb/tna_sixsided_ring_lucha.glb`
     (1,490 tris), brick variant `lucha_tna` in `wiring/BANNON_RING_NSIDED.html`,
     arena JSON `wiring/arenas/lucha_six_sided.json` finalised. Full record:
     `~/workspace/bannon-list2-tna-rebrand-done.md`. Still not pushed to the
     repo (needs a git landing) and not in the actual-arenas artifact.

## 6. Sources

- ChucketCharls Patreon: https://www.patreon.com/ChucketCharls
  (starting $5/month, 1,517 members, 53 exclusive posts).
- Six-sided footage: Titavius on X, Oct 14 2026 (IMPACT);
  @ChucketCharls64 and team, Nov 4 2026 (AAA).
- Def Jam Vendetta recomp v0.7.3, GPL-3.0:
  https://github.com/jcsix694/def-jam-vendetta-recomp
  (zip in `~/workspace/bannon-mods/def-jam-vendetta-recomp-main.zip`).
- Bannon six-sided builder:
  `assets/reference/modhunt/glb/rings/build_sixsided_ring.py`
  (SHA 6f445e4f, branch `muse/web-upgrade`).
- TNA Impact! PS2: Western Heart PR #1818 / Bannon landing in
  progress, `~/workspace/bannon-tna-impact-ps2/`.
