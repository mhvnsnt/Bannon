# Shinobi Island vs a real WWE 2K26 arena — comparison + upgrades

Owner: "This goes so hard, bro. How can we add more stuff from the WWE 2K files, compared to one of the actual arenas that already come in WWE 2K26 — how close is this to a 2K26 arena, what is all missing, what else can we add to upgrade this?"

Status: comparison audited + v2 upgrades built and eye-checked. Record saved 2026-11-22.
Sources: bannon-shinobi-vs-2k26-audit.md (audit lane), bannon-shinobi-upgrades-built.md (build lane),
bannon-shinobi-lighting-crowd.md, bannon-faceclub-shinobi-island.md.

## 1. Comparator chosen

RAW 2026 NG, slot 186, byRev FREE PACK, template SMALL VENUE — one of only 4 SMALL VENUE
profiles in the 37 (DEFAULT 21, NXT 7, GM METLIFE 5, SMALL VENUE 4). Shinobi is a small
nightclub (600 floor fans, no tiers), so a small-venue weekly-TV profile is the right class.
The RAW/SmackDown stadium shells (arstadium00029/00022, 162,604 tris, 172x54x206 m bowl)
are the wrong class — used only as a ceiling.

Honest limitation: no SMALL VENUE shell GLB exists — a .arenaprofile carries no geometry
or textures, so the 2K26 side is a composite: slot-186 profile + measured 2K26 ring kit
(119,360 tris rendered) + 2K19 NXT entrance shell (60,852 tris) + 88 PropsSets
(128 prop points/arena) + 819 Props/ dirs. Also: 2K26 has no six-sided ring — Shinobi's
hex geometry is real Def Jam Face Club, not 2K; no 2K file can close the shape gap.

## 2. Gap table — Shinobi now (v1, before upgrades) vs real 2K26 composite

| Category | Shinobi v1 | Real 2K26 composite | Score |
|---|---|---|---|
| Arena shell geometry | Face Club real, 7,719 tris / 11 meshes | No small-venue shell GLB in hand; NXT stage 60,852 tris | 6/10 |
| Ring geometry | Hex, 1,224 tris, side 4.041 m, corner-to-corner 8.083 m, mat 1.05 m (1.7 cm off 2K's 1.067 m), ropes 1.36/0.88/0.40 m | 4-sided kit, 119,360 rendered, mat 5.959 m, posts ±2.943 m, ropes 0.46/0.91/1.37 m, rope 26 joints / apron 66 / mat 19 — Shinobi 0 joints | 5/10 |
| Tris / phone budget | Lit arena ~8,307 + crowd ~28.8k ≈ 37k total (v1 claim; v2 lane measured old crowd at 36.0k) | Ring alone 119,360; phone budget ~150k total | 8/10 |
| Textures | 85% (6,563/7,719), 7 PNGs, real 2K26 Diamond_Plate + chair textures, zero grey — but no normal maps, no emissive maps, 4/20 branding surfaces done | Kit: 56 files / 42 unique blobs; colour + normal + emissive everywhere (mat normal 2048², 4.87 MB); 2K19 shells 814/866 meshes textured | 6/10 |
| Lighting rig | Procedural truss y=10.5, 4 moving heads, 8 lasers, pyro per 9108 spec, 1 shadow spot 1024, hemi + ambient, FogExp2 0.004, AO discs, no SSAO (deliberate) | Real rigs unconverted: 9271 (1.35 MB .mcd) / 9289 / 9250 / 9251 / 9282; ceiling-light shell 116,237 tris | 7/10 |
| Crowd | 600 fans, 3 draw calls, ~48 tris/fan, floor annulus r 7–15.5, 10% phones, baked bob, no reactions | 2K ships no crowd people as geometry; Bannon 2K-style brick: low 1,500 / med 3,000 / high 9,000 on real bowls, 32 instanced meshes; real seats 6058 (45.59 MB .mcd) unconverted; kit chairs 679 KB never placed | 4/10 |
| Stage / tron / ramp | No stage geometry; tron is a generated image on backdrop panels; no ramp | Titantron GLB 364 tris, face 19.544×5.954 m, 7 images incl. emissive — in hand; NXT stage 60,852 tris; lift 2925, platform 2926 | 2/10 |
| Barricade | None — no mesh, art, or collider | LED barricade 48,448 tris / 24 meshes, 12.438×1.101×17.361 m — in hand | 0/10 |
| Announce table | None | 0006 table (534 KB .mcd, 8 tex, 3 .hkt) + 0007 cover — VM-only, no GLB | 0/10 |
| Props breadth | 24 AR HUD panels, pyramid centrepiece, banners, LED strips; no picker | 819 props, 88 PropsSets, 128 points; 0/819 as GLB in repo, 0/819 in any picker | 3/10 |
| Audio | None | 90 .pck banks 27.16 GB; MusicList.jsfb 64 KB missing; 75 in-repo clips unwired | 0/10 |
| Camera | Hex ×0.744 preset, arithmetic only, unverified live | No measured 2K26 camera preset in hand | 4/10 |
| Physics | Rapier trimesh bake, 18 rope chains at Face Club heights, measured steps default — not wired yet | .hkt Havok per prop (533/819), rebuilt in Rapier; CAS barricade rules | 5/10 |

No single overall % — the categories are not commensurate. Summary: look and lighting
are close; real 2K parts and wiring are far.

## 3. Missing, ranked by visual impact

1. Real titantron + stage (tron GLB in hand — wiring job, not extraction)
2. LED barricade (GLB in hand; needs hex-line placement, Shinobi art 1024×768, decimation — 8k target unproven, measured floor 35,551)
3. Real light-rig geometry 9271 family — VM/CAK extraction
4. Seated/tiered crowd + real seats 6058 — VM extraction, split + heavy decimation; plus variation, reactions, impostors
5. Announce table 0006/0007 — VM extraction
6. Normal + emissive maps (kit maps in hand)
7. Pyro hardware 9108 (+6009/6070/6050) — VM extraction; spec already followed procedurally
8. Ramp/entrance lift 2925 / platform 2926 — VM extraction
9. Branding surfaces 05–20 (16 missing) — generate at measured canvases
10. Crowd dressing (9363 signs, 9213 4K camera, 6056 tube men, 0003 ring bell) — VM extraction
11. Skinned ropes/apron/mat (0 joints now) — procedural, owner call owed first
12. Wiring — shinobiRig is harness-only; arena spec, showprofile, creator picker, both deploy lists, phone_play census all open
13. Steps polish (nearly closed — measured default, stand-in texture)
14. Audio — total gap, zero visual impact
15. Camera verification — ×0.744 is arithmetic only

## 4. Upgrades built — Shinobi v2 (harness only, bannon-rings-6-8/viewer/render.html)

- Real 2K26 titantron — 2k26_titantron.glb (220 tris after strip), screen retextured with
  the reskin's SHINOBI 99 tron art. Measured catch: its native position (z −32..−34) is
  ~90% occluded by the Face Club backdrop wall (z=−21.15) plus the pyramid, so the real
  GLB was shifted +13.0 m in z (screen front −18.9) to stand in front of the wall.
  Stage deck (11 m) + 3.5 m ramp moved with it.
- LED barricade — hex ring at apothem 5.6 m (not the square 6.2 m line), 144 tris.
  The 2K26 kit GLB was not used: 48,448 tris and square.
- Announce table (240×75×76 cm slot default, branded front now facing the hard camera)
  + steel steps ×2 at the owner-confirmed (+304.4, 0, ±304.4) cm default.
- Tiered crowd — near 360 articulated on the floor, far 240 as merged torso+head
  impostors on a new raised tier (y 1.18, fascia, LED edges, neon grid, 1.1 rad stage
  cutout); glowing phones + 12 LEVEL 99 crowd signs. Crowd now ≈25.6k tris in 5 draw
  calls (≤30k budget met). Correction to v1: the old flat crowd was actually 36.0k
  tris, not 28.8k.
- Lighting depth — second moving-head sweep (4 cyan Lissajous heads under the truss),
  4 far-wall green uplights, tron glow spill. Still 1 shadow map, no SSAO.
- Props (labelled stand-ins) — arcade machines 9350 ×2, belt pedestal 9438 on the
  stage deck. Banners + pyramid already existed — kept.

Costs: ≈1,926 new static tris; crowd 36.0k → ~25.6k; ≈62 new draw calls; lights
1 shadow spot + 8 moving spots + 3 points + hemi/ambient. All dark black + #39ff14,
nothing washed out. Six eye-check failures found and fixed in the pass (occluded tron,
camera-side uplight bars, black-void tier, white-blown pyro, floating second-set heads,
backwards table front).

Renders (1280×720 PNGs — this run produced 720, not the v1 record's 520):
bannon-rings-6-8/renders/shinobi_arena_inside_lit_v2.png (297,948 B),
shinobi_arena_wide_lit_v2.png (499,274 B), shinobi_arena_close_lit_v2.png (822,071 B),
shinobi_ring_wide_lit_v2.png (171,097 B), shinobi_ring_close_lit_v2.png (667,616 B).
Eye-check verdict: pass on all five. Tron reads "SHINOBI 99 / LEVEL 99" (not mirrored),
table branding faces the camera, barricade/steps/tier/crowd all read, no floating
objects, no streaks, no white blobs.

## 5. Figure discrepancies flagged

- Brief's "2K19 shells textured 781/866" conflicts with measured 814/866 (94.4% of
  triangles) in both the catalogue and texture-hunt files — use 814/866.
- "88 PropsSets 128 spots each" is imprecise: 128 is prop placement points per arena,
  not per PropsSet; only Prop 32 (stairs) has been censused.
- "85% textured" checks out (6,563/7,719 = 85.0%) but is distinct from the reskin doc's
  "no grey anywhere" (100% of meshes covered by texture or real black) — do not conflate.
- "Chairs 679 KB never placed" is the catalogue's figure; kit GLBs on disk sum to
  ~776 KB — reported as the catalogue's number, not re-measured.

## 6. Still open — what needs the VM / CAK, and what to do next

- Real .mcd light rigs (9271 family), announce table 0006/0007, seats 6058, pyro
  hardware 9108, lift 2925 / platform 2926, crowd dressing — all VM/CAK extraction
  (Aurora on Windows + 2K26 install); no real geometry for them exists in hand.
- Normal + emissive maps for Shinobi surfaces (kit maps in hand — apply next).
- Branding surfaces 05–20 (16 missing) — generate at measured canvases.
- Skinned ropes/apron/mat — owner call owed before building.
- Game wiring: shinobiRig is harness-only; arena spec, SATURDAY NIGHT LEVEL 99
  .showprofile, creator picker, both deploy lists, phone_play census all open.
- Camera ×0.744 is arithmetic only — verify live.
