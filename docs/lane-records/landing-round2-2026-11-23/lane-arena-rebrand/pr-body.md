Arena rebrand (round 3 handoff — SUPERSEDES the textures-lane set; do NOT land `textured/`). Mars's order 2026-11-23 ~22:31: ALL corporate/WWE branding OUT of the 2K26 arena, replaced with his own brands/universe/games/shows art.

**22 rebranded GLBs → `assets/models/2k26/arena/` (same filenames, textures embedded).** Only 2 changed; the other 20 are byte-identical to the textures lane's set (md5-verified by the coordinator):
- `fleetcenter_ads__bakedfile01.glb` (206 KB → 963 KB): all 5 ad materials re-skinned — BANNON (was VISUAL CONCEPTS), MPersona (was the WWE safety message), JPCW (was SNICKERS), NWC (was Minute Maid), AWE (was WWE logo). The textures lane's `doubleSided: true` bowl-side fix is preserved on all 5.
- `wmmr26_sign_01__bakedfile01.glb` (2.79 MB → 1.48 MB): hanging WrestleMania sign rebuilt as the BANNON marquee (gold-gradient BANNON, orange triangle, "OFF THE TOP ROPE" subline). ONE targeted geometry repair: the 3D WWE "W" relief modeled into the mesh (87 verts) was flattened — texture-only could not remove it.
- The other 20 (fleetcenter shells, ceiling/lights/fence/curtain/header/walls/banners): no branding found — generic materials only. The red EXIT sign is generic safety signage, kept.

**Brand-art kit → `assets/branding/kit/` (30 files, new dir):** all 9 brand ads in both sizes (BANNON, NWC, AWE, JPCW, MPersona, Western Heart, Concrete Dragon, Off the Top Rope books, Shinobi 99) + pulled logos (Bannon key art, AWE/JPCW/NWC incl. approved B&W NWC) + approved arena images (incl. the LOCKED NWC boombox arena) + Concrete Dragon screenshot + INDEX.md. The Bannon ring re-brand lane pulls from this kit (repo-pulled art only, generates nothing).

**Handoff doc → `docs/handoffs/arena-rebrand-2026-11-24.md`** (lands with the set).

Verification (lane): all re-skinned GLBs re-rendered + eye-checked PASS (billboards read correctly from the bowl side, not mirrored; sign front v7 + back v7 clean — no W, no WWE, no sunburst, no yellow). 20 pass-through GLBs not re-rendered (byte-identical to the textures lane's 29/29-PASS set).

Flags for Bannon (from the handoff): the 13 ring pieces + 4 ring-kit overlaps are the ring re-brand lane's scope (not inventoried here); soup-flagged ring-kit files (arena_chair, stadium_chair, led_corner_post, rope) still need the `fix_indices.py` treatment; the fleetcenter shells still need decimation before slotting in (302k/324k tris true LOD0 each); Stage_Tron screens are blank/off (available surfaces, not in scope to fill). Wiring lane: use the ring-kit versions for the 4 overlaps (floor, titantron, arena_chair, stadium_chair).

Base note: main and web-upgrade hold identical blobs for all 22 arena paths (verified at push time), so this PR merges cleanly to main via the sweep. The wiring lane slots the 39 in from main once merged; the ring lane pulls from the kit.
