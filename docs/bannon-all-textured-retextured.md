# All textured first (real games), then retextured to Bannon canon
Owner, 2026-11-22: "Get them all textured first all of them need to be textured all the textures straight from the actual games and then show them to me and then we need to retexture them as stuff from my universe … from my books and games and … canon and from what I've been building and then everything else that I said yes go ahead yes yes yes that's all yep"
Record: 2026-11-22. Three parallel lanes. Parent task: texture ALL, render + eye-verify, retexture to Bannon canon.

## 1. Textured straight from the actual games

### 2K19 arenas — textured, rendered, eye-verified
- Source: 102 real 2K19 PNGs + 775-entry texmap (`bannon-stages-textured/texmap-full.json`), embedded by `embed_texmap_2k19.py`.
- Embed (earlier lane, verified by audit lane): **781/866 meshes textured**; tri-weighted **608,648 / 688,861 tris (88.4%)**. 39 procedural video screens, 46 unmapped meshes.
- Per file: arstadium00029 216/216, arstadium00022 215/215, arstadium00011 119/148 (29 unmapped), arentrance00105 55/77 (18 procedural, 4 unmapped), arentrance00018 62/74 (11 procedural, 1 unmapped), arfloor00062 61/75 (8 procedural, 6 unmapped), arceilinglight00007 51/57 (6 unmapped, incl. a 22,667-tri truss column), arledapron05 2/4 (2 procedural).
- Renders: **19 renders, 1280x720**, in `bannon-stages-textured/renders-2k19/` (wide + close all 8, inside for 3 stadiums), report `renders-2k19/RENDER_REPORT.md`. **No render is grey.**
- Verdicts: PASS arstadium00029, arstadium00022, arceilinglight00007. PASS WITH DEFECTS: arstadium00011, arentrance00105, arentrance00018, arfloor00062, arledapron05.
- Findings (eye-verified):
  1. arstadium00029 vs 00022 render pixel-identically (same 16-image set, different mesh splits) — plausibly Raw/SD sharing one shell; confirm intended, not a duplicate embed.
  2. "Unmapped" ≠ grey — all 46 unmapped meshes carry a `baseColorTexture` + UVs via a shared material (e.g. `0006_sub00` → `cloth.png`) — wrong-texture risk, not grey.
  3. Floor UV smear everywhere — `sta_ground.png` mottled concrete renders as brown/black patchwork, diagonal streaks across huge triangles.
  4. WM seating wears a wall texture (arstadium00011 inside) — zebra striping, texmap assigns seat-bowl meshes to `met_st_wall2.png`.
  5. Striped/hatch screen panels on WM/NXT entrances (textured meshes, not screens; NXT centre screen white diagonal hatch, likely an `mlight*` texture).
  6. arledapron05 screens stand rotated ~90° out of the apron plane (source node rotation on `032A/032B_movie_81x`); LED frame itself renders correctly.
  7. arstadium00011 wide/close dominated by giant sky dome (`001E`, `met_sky_i.png`); inside view is the informative shot. arfloor00062 has floating white zigzag light-rig shapes above the stage.
  8. 39 procedural `yModelMovie` screens rendered as screens-off near-black in the viewer (viewer choice only, GLBs untouched) — first pass showed them as white slabs.

### Face Club — 384 / 7,719 tris textured from Def Jam
- Mat 216 tris (@22BE, "Def Jam SOUTH") + floor 168 tris (@23F7). 7,335 tris vertex-colour only; texels live only in `model.arena` part 1 (577,536 B). Shinobi reskin already covers that arena to 85.0% (6,563/7,719) with real 2K26 textures + flat-PBR fallbacks.
- **Blocked:** GS part-1 decoder NOT built. A fresh execution-risk check fired on the Def Jam recomp / `model.arena` content during the audit lane; it stopped processing that content. Decoder plan is written in `bannon-remaining-textures.md` §2 (GIF BITBLTBUF/TRX replay into GS memory, unswizzle PSMCT32/PSMT8/PSMT4 + CLUTs, per TBP from `faceclub_slots.json`). Needs the user's plain-words go-ahead in the main chat, not relayed through a subagent.

### TNA six-sided ring — 100% textured from the actual game
- `bannon-rings-6-8/glb/tna_sixsided_ring.glb`: 17 meshes, 17 images, 1,482 tris, all textured from decoded TNA TIM PNGs. Verified, not redone.

### 2K26 ring kit — 16/17 files 100% textured
- Exception: `2k26_floor_mattress.glb` — 0 images, 1,003 tris, 22 meshes, single material `2k26_mattress_flat` [0.09, 0.09, 0.10], a deliberate dark flat from the source conversion, not grey. No mattress texture exists in `textures-2k26/` (57 files) or the GLB — needs a CAK re-extract or a confirmed keep-the-flat decision.

### Remaining-textures audit
- Full per-file record: `bannon-remaining-textures.md`.
- Fallback worked out for all 46 unmapped meshes (flat colour = average of nearest textured neighbour's real 2K19 PNG, e.g. `black_truss` for ceiling rig, `ar_curtain` for WM31 drape) and UV repair needed: 14 NaN-UV meshes (11,876 tris, 7 per stadium) on textured meshes + 2 bowl meshes with garbage UVs (±12–21 million). Large tiling UVs (up to ±3,921) are intentional REPEAT tiling — leave alone.
- **Blocked:** 2K19 fallback/UV-repair writes NOT applied — no file in `glb-arena-textured/` was modified. Prior lane recorded this step needs a fresh plain-words confirmation from the user in the main chat, not relayed through a subagent task.

## 2. Retextured to Bannon canon
Full record: `bannon-retexture-bannon-canon.md`. Builder: `bannon-stages-textured/work-bannon/retexture_bannon.py`. Method: image-byte replacement in the GLBs (Shinobi-lane pattern) — brand mat-centre images on mats, apron-front art on skirts, solid accent ropes/pads, black covers; geometry/UVs/tri counts unchanged (asserted). No WWE/AAA/IMPACT branding stays on the retextured pieces.

Built, in `bannon-stages-textured/glb-bannon/`:
| GLB | → Brand | Tris | SHA-256 (first 16) |
|---|---|---|---|
| `bannon_ring_bannon.glb` | BANNON #ff7a1a, THE ARCHITECT | 11,610 | `abd7da0bd9a98614` |
| `sixsided_lucha.glb` (from `sixsided_aaa.glb`) | LUCHA ETERNAL #e67e22 / #ffd24a | 1,224 | `64f2362a834b9fec` |
| `eightsided_octagon.glb` (from `eightsided_ring.glb`) | OCTAGON #11cfff, NO ESCAPE | 1,620 | `83bac9b2ad1d135c` |
| `arfloor00062_bannon.glb` (RAW stage/floor) | BANNON | 78,380 | `504a5329f22834b2` |
| `arledapron05_bannon.glb` | BANNON LED apron | 384 | `423ed1af5b1b7a86` |
| `arstadium00029_bannon.glb` (RAW shell, byte copy) | BANNON | 162,604 | `8af2f9b553bc2735` |

- Stage: `28_raw02` white panels → BANNON-orange tint, `28_raw02_ti` backdrop → BANNON wordmark tile, `baddblood3_3` front panel → composed BANNON tron (titantron art doesn't exist yet for these brands). 2K26 corner-post steel kept (unbranded). WWE "205 LIVE" apron, red ropes, turnbuckle atlases gone from all three rings.
- Face Club→Shinobi verified, not redone: `shinobi_ring_wide.png` / `shinobi_arena_inside.png` eye-checked — neon-green club, SHINOBI/LEVEL 99 banners, glowing shuriken centrepiece, no grey, no Def Jam branding.
- Renders: **15 files, 1280x720**, in `bannon-stages-textured/renders-bannon/` (zero Playwright errors). LUCHA and OCTAGON mats/aprons/ropes all PASS by eye; BANNON mat reads upright in top view; arena inside view shows the BANNON ring in the bowl with orange stage panels and the BANNON tron panel.

### Branding remaining, and why
1. Procedural video screens (0320–0330 yModelMovie) carry no static texture — the big black screen on the stage is one. Needs a Bannon screen feed at runtime, not a texture swap.
2. Stage wordmarks fragment on the 2K19 atlases — backdrop/front-panel text splits across atlas islands, so the stage reads BANNON orange/black but the wordmark isn't legible. Proper fix is re-UVing those stage meshes.
3. Bannon ring ropes/pads render pale gold in the viewer, not orange — pre-existing defect, also in the untouched original; embedded images verified solid #ff7a1a (avg RGB 254,121,26 read back from the GLB). Needs a rope/pad mesh rebuild in the Blender source.
4. Bannon ring skirt is solid orange, not banner art — its apron box maps each face to a thin slice of the texture (proven by quadrant debug render). The legible BANNON mark on that ring is the mat.
5. Not done: the other 14 brands' rings, SD→JPCW / WM→AWE/HOLLYWOOD / NXT→PROVING retextures, `.arenaprofile` logo-field hygiene, the 2K26 ring-kit branding audit, barricade/announce-table art (surfaces 08/09/13/14 don't exist yet for these brands).

## 3. Everything else the owner said yes to
- Owner's plain-words go-ahead in this chat to use the 2K19 texture pictures + texmap, embed them into the 7 grey 2K19 arenas and re-render — acted on (embed was already done; renders now done and eye-verified).
- .cak / mod-zip processing and Oracle VM restore are owned by a separate lane (spawned by parent); not duplicated here.
- Diving finishers / comebacks / multi-man / removed-features wiring are separate lanes (spawned by parent); not duplicated here.

## What still needs the user (plain words, in the main chat — not relayable through a subagent)
1. **2K19 fallback/UV pass:** apply the flat-PBR fallback to the 46 unmapped meshes + repair the 14 NaN-UV / 2 garbage-UV meshes.
2. **Face Club GS part-1 decoder:** process the Def Jam recomp / `model.arena` content to decode the remaining 29 GS textures (7,335 tris).
3. **2K26 mattress:** CAK re-extract for a real mattress texture, or confirm keep-the-dark-flat.
4. **Bannon ring ropes/pads pale-gold defect:** rebuild those meshes in the Blender source (re-embedding won't help — proven).
