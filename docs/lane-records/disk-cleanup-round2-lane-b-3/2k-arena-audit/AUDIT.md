# 2K ARENA PROGRAM — AUDIT

**Date:** 2026-11-21 ~07:25 EST · **Lane:** audit (read-only) · **Order:** Mars 2026-11-21 ~06:49 — ring, ring posts, ropes, arenas, barricades, crowd layout ALL straight from the WWE 2K games + the 2K arena creator; procedural 3JS moves to legacy.

**Method:** served-HTML analysis of both live entry points, GitHub MCP reads (PRs, branches, commits, files), local workdir inspection. No renders, no Blender, no harness runs, no repo writes. No execution-risk flag fired during this audit.

## Headline findings

1. **The live game at the default URL is 100% procedural.** `http://132.145.194.139/bannon/` serves `index.html` (3,856,369 B, 58,405 lines, v116-era) — ring, posts, ropes, barricades, crowd, stage/Titantron are all procedural Three.js. No 2K brick of any kind is in it.
2. **The newer build exists but is NOT the default document.** `/bannon/BANNON_v150.html` (4,852,148 B, 73,780 lines) contains `BANNON_CROWD_2K` + `BANNON_SCALE_2K` — but its ring/posts/ropes/barricades/stage are still procedural; only the crowd fans and the dimensions are 2K-derived. A player hitting the bare `/bannon/` URL never sees it.
3. **The full real 2K26 ring kit is ALREADY IN HAND — as converted GLBs in a workdir, not in any repo.** `ring_mat`, `apron01`, `corner_post`, `led_corner_post`, `turnbuckle`, `turnbuckle_cover`, `rope`, `barricade_modern_led` (+ variants), chairs, floor, floor mattress, Titantron — 39 arena GLBs total. They are **untextured** (single collapsed `2k26_default` material, 0 embedded images). Nothing about them is in the repo: PR #178 measured them but landed only docs/tools/brick, and the `muse/2k26-models` branch does not exist.
4. **PR #209's 8 arena GLBs contain NO ring parts.** Shell/bowl/stage/floor/ceiling only. The brick itself says so: "the ring itself is Bannon's, not part of the GLBs."
5. **The ropes brick is 2K-style physics, not 2K geometry.** `BANNON_ROPES_2K` (no PR yet) upgrades the procedural ropes to 17-node chains with a wave equation; it does not use the real `rope__bakedfile01.glb`.
6. **The crowd is the furthest from real 2K.** Only 1 of 14 bodies (C_00) exists; only shirt colour maps exist (no heads, no normals, F_03 missing). A textured C_00 render is half-possible: body yes, head flat, no normal detail.
7. **`.arenaprofile` data says nothing about ring/ropes/barricades.** The 37 decoded 2K26 profiles carry only opaque u64 part hashes — no ring/rope/barricade fields, no colours, no parts lists.
8. **The planned integration branch `muse/web-upgrade-2k-arena` does not exist**, and PR #220 (the integration line) already merged #209/#188/#178/#177 but missed #218 and has no ropes brick.

## 1. Per-piece state in the live game

Two live entry points, both byte-verified against branch `muse/deploy-2026-11-20` @ `9cfb506e` (root listing: `BANNON_v150.html` 4,852,148 B sha `0914dcf7bb21`; `index.html` 3,856,369 B sha `6d958b993775`):

| Piece | Default URL `/bannon/` (index.html, 58,405 lines) | Direct URL `/bannon/BANNON_v150.html` (73,780 lines) |
|---|---|---|
| Ring deck/mat | Procedural. `buildArena()` BoxGeometry deck 7.0×0.24×5.0 + canvas-texture mat/apron (`buildRingMatTexture`, `buildApronTexture`) — index.html:12229–12406 | Procedural, same code (v150:13298+), **resized by `BANNON_SCALE_2K.applyRingScale()`** to 2K dims (mat 5.96 m square, posts ±2.94 m) — v150:72156–72157, 72603. Dimensions 2K, geometry procedural |
| Ring posts | Procedural chrome cylinders (Ø0.15–0.18, 2.20 m) + base disc + cap sphere — index.html:12452–12460 | Same procedural posts, rescaled by SCALE_2K |
| Turnbuckles | Procedural instanced box pads (12) + torus rings — index.html:12440–12472 | Same |
| Ropes | Procedural 9-node Verlet chains, CylinderGeometry Ø0.11, heights 0.65/1.11/1.57 m — index.html:12406–12439 | Same 9-node procedural ropes, rescaled by SCALE_2K to 0.46/0.91/1.37 m. `BANNON_ROPES_2K` (17-node) is **not** in the deploy (0 mentions) |
| Apron/skirt | Procedural box + canvas pleat texture + canvas promo band — index.html:12262–12276, 12793–12808 | Same |
| Barricades | Procedural `makeSeg()` guardrail (2 posts + 3 bars) or broadcast panel, rounded corners — index.html:12764–12790. Default preset BUC uses guardrail | Same |
| Crowd layout | Procedural `buildCrowdBand()` — 227 instanced box-body/sphere-head fans in 5 flat bands, random placement — index.html:12494–12577 | **PR #177 `BANNON_CROWD_2K`** (v150:71230+): procedural seated humanoid fans on bowl profiles **measured from real 2K19 stadium GLBs**, ramp-clear corridor, canvas shirt atlas. Default mode `'2k'`; KayKit opt-in. Layout 2K-derived, fans procedural |
| Crowd fan models | Procedural boxes/spheres (above) | Procedural humanoids (above). No real 2K26 Audience body in either build |
| Arena shell/bowl | Procedural: 26×20 m floor plane, fog, no bowl — index.html:12244–12250 | Same procedural shell. `BANNON_ARENA_2K` appears only as 3 guarded references inside the crowd brick (v150:71133, 71346, 71779) — the arena brick itself is **not** in the deploy |
| Stage/ramp/Titantron | Procedural `buildArenaStage()`: box stage/ramp, canvas-texture Tron + 2 mini-trons + hung cube tron, box truss — index.html:12710–12763 | Same |
| Default arena | BUC (procedural, gold-on-black) — index.html:12660 | BUC — v150:13712 |

**What the player actually sees by default:** fully procedural everything at the default URL; at the v150 URL, procedural everything except 2K-measured crowd layout + 2K-measured ring dimensions. **No real 2K geometry renders in either live build.**

**Why no GLB ring loads:** `loadRing3D()` (index.html:12839–12846; v150:13893) loads only if `RING_GLB_B64`/`OCTAGON_GLB_B64` is defined — neither constant is assigned anywhere in either served file (grep: 0 assignments), so the function returns immediately and `ringProcGroup` stays visible. The `loadCustomRing()` device-file path exists but is user-initiated only.

## 2. Is 2K ring geometry in hand?

**Yes — the complete 2K26 ring kit, as converted GLBs in a workdir. No — not in any repo branch.**

### 2.1 The 2K26 ring kit (workdir-only)

`~/workspace/bannon-2k26-models/converted/arena/` — 39 GLBs, ~46 MB, converted 2026-11-20 from `bakedfile01` (+2 from `bakedfile03`). Manifest: `converted/index.json` (`arena` list, with exact `.mcd` source per GLB). Source `.mcd`+`.mtls` files: `~/workspace/bannon-2k26-models/mcd-pull/all/bakedfile01/` (768 MB).

| GLB | Size | Meshes / verts / tris | Exact source (.mcd) |
|---|---|---|---|
| `ring_mat__bakedfile01.glb` | 25,332 B | 2 / 290 / 464 | `bakedfile01/Arena/Global/Ring_Mat/Ring_Mat.mcd` |
| `apron01__bakedfile01.glb` (+ bf03 twin) | 164,064 B | 2 / 1,960 / 3,648 | `bakedfile01/Arena/Global/Apron/Apron01.mcd` |
| `corner_post__bakedfile01.glb` | 133,228 B | 1 / 1,788 / 2,728 | `bakedfile01/Arena/Global/Corner_Post/Corner_Post.mcd` |
| `led_corner_post__bakedfile01.glb` | 216,864 B | 4 / 3,602 / 3,852 | `bakedfile01/Arena/Commonness/LED_Corner_Post/CAA/LED_Corner_Post.mcd` |
| `turnbuckle__bakedfile01.glb` | 58,632 B | 1 / 794 / 842 | `bakedfile01/Arena/Global/Turnbuckle/Turnbuckle.mcd` |
| `turnbuckle_cover__bakedfile01.glb` | 20,856 B | 1 / 255 / 346 | `bakedfile01/Arena/Global/Turnbuckle/Turnbuckle_Cover.mcd` |
| `rope__bakedfile01.glb` | 172,276 B | 2 / 2,700 / 4,064 | `bakedfile01/Arena/Global/Rope/Rope.mcd` |
| `barricade_modern_led__bakedfile01.glb` | 2,783,280 B | 24 / 71,611 / 48,448 | `bakedfile01/Arena/Commonness/Barricade/Modern_LED/Barricade_Modern_LED.mcd` |
| `barricade_modern_led_full_a/b__bakedfile01.glb` | 4,252 / 4,172 B | 1 / ~55 / ~39 each | `.../Barricade/Modern_LED_Full_A|B/....mcd` |
| `arena_chair__bakedfile01.glb` | 71,712 B | 4 / 1,484 / 352 | `bakedfile01/Arena/Global/Arena_Chair/Arena_Chair.mcd` |
| `stadium_chair__bakedfile01.glb` | 24,888 B | 3 / 469 / 152 | `bakedfile01/Arena/Global/Stadium_Chair/Stadium_Chair.mcd` |
| `floor__bakedfile01.glb` | — | 15 / 1,421 / 1,197 | `bakedfile01/Arena/Commonness/Floor/00128_Raw_2024/Floor.mcd` |
| `floor_mattress__bakedfile01.glb` | — | 22 / 1,425 / 1,003 | `bakedfile01/Arena/Commonness/Floor_Mattress/Smackdown_2024/Floor_Mattress.mcd` |
| `titantron__bakedfile01.glb` | — | 4 / 328 / 364 | `bakedfile01/Arena/Commonness/Titantron/00128_RAW_2024/Titantron.mcd` |
| `led_apron__bakedfile01.glb` | 50,648 B | 4 / 812 / 432 | `bakedfile01/Arena/Commonness/LED_Apron/CAA/LED_Apron.mcd` |
| + `curtain`, `fence`, `header`, `wall_l/r`, 2 ceiling lightings, 9 moving lights, 5 FleetCenter pieces | — | — | see `converted/index.json` |

**Caveat — untextured:** spot-checked `ring_mat`, `rope`, `barricade_modern_led` GLBs: each has exactly one material named `2k26_default` and **0 embedded images**. The `.mtls` files exist in `mcd-pull/` but the arena `.dds` textures were never pulled (same as the character payload — `LANDING.md`: "untextured (textures not pulled yet)"). Wiring these needs a texture pass (extract arena `.dds` from `bakedfile01`, or ship flat/vertex-coloured first).

**Repo status:** NOT in any repo branch. `LANDING.md` (bannon-2k26-models) says the arena GLBs were "explicitly excluded from the payload — the 2K26 ARENAS lane's territory", and the character payload itself never landed either — branch `muse/2k26-models` does not exist (GitHub API 404, verified 2026-11-21). PR #178's file list (docs, `tools/scale/`, brick, HTMLs) contains no GLBs.

### 2.2 PR #209's 2K19 arena GLBs — shell only, no ring

Payload (branch `muse/web-upgrade-2karena` @ `998d0bdd`, PR #209 open): 8 GLBs under `assets/reference/wwe2k19/glb/arenas/` — `arstadium00029` (RAW shell), `arstadium00022` (SD shell), `arstadium00011` (WM bowl), `arentrance00105` (WM31 stage), `arentrance00018` (NXT stage), `arfloor00062` (floor), `arceilinglight00007` (WM truss), `arledapron05` (LED apron board, 4 meshes, 851 verts). Source: `ARENA_INDEX.md` (same branch) + `LANDING_RESULT.json` in `~/workspace/bannon-real-crowd-arena/`.

**No ring, posts, ropes, barricades, or crowd in any of the 8.** The brick states it outright (`tools/wwe2k26/bricks/BANNON_ARENA_2K.html`, ~line 274, read on the integration branch): *"Nothing legitimate in a 2K arena GLB sits at the ring centre at floor level — the ring itself is Bannon's, not part of the GLBs."* The 2K presets still register procedural `barricadeStyle:'broadcast'` and the brick hides only "the procedural stage/floor/trons" — barricades stay procedural under 2K presets.

The underlying index confirms why: `arena-index.json` (173 PACs from the Modding Militia 2K19 Essential Pack, `pac/arena/`) contains only the families `arapron` (50), `arentrance` (67), `arfloor` (29), `arstadium` (13), `arceilinglight` (3), `arledapron` (1), `misc` (2) — **no ring, barricade, or crowd PAC family exists in `pac/arena/`**. Text hits: "rope" = only `ten_rope.dds` textures (54 PACs); "crowd" = only `crowdseats.dds` in `arstadium00013`; "post" = only poster textures. The game's own `arenaInfo` table (`arenaInfo.json`, from `misc04_arena.pac`) **does** name a Barricade part ID per arena (RAW 17, SmackDown 16, NXT 2, WCW Nitro 4, etc.) plus Apron IDs — but the PACs holding those barricade/apron parts were not in the indexed set, so their location is unconfirmed (likely outside `pac/arena/`). 14 of the 50 `arapron` PACs do carry YOBJ geometry (2 YOBJs, 268,840 B each) — unconverted; only `arledapron05` was converted.

### 2.3 What PR #178 measured the ring FROM

`docs/2K26-SCALE.md` (branch `muse/2k26-scale` @ `3937776b`, PR #178 open): measured from the real 2K26 arena GLBs in §2.1 — `ring_mat`, `apron01`, `corner_post`, `led_corner_post`, `turnbuckle`, `rope` (all `__bakedfile01`). Key numbers: mat 5.959×5.959 m, mat top 1.067 m above floor, apron 1.092 m tall, posts ±2.943 m, post top 1.398 m above mat, rope span 4.992 m, rope Ø 0.032 m, barricade height 1.10 m, floor mattress 12.10×16.78 m. **Rope heights (0.46/0.91/1.37 m) are DERIVED, not measured** — "the rope GLB carries no placement"; derived from real WWE 18"/36"/54" and cross-checked against the post top. The source GLBs live only in the workdir (§2.1), not in the repo.

### 2.4 What the 2K26 `.arenaprofile` data says about ring/ropes/barricades

**Nothing directly.** The 37 decoded profiles (`~/workspace/bannon-2k26-arenas/profiles/raw/`, parser `tools/arenaprofile_parser.py`) are single-line 56/58-field CSV: slot ID, base template (DEFAULT/NXT/SMALL VENUE/GM METLIFE), name, **seven opaque u64 part hashes (fields 4–10) + six (slot, hash) part-slot pairs (fields 11–25)**, menu image, announcer, logo style/position, show/brand, venue size, era, and boolean flags. There are **no ring, rope, barricade, colour, or parts-list fields** — the part slots are unresolved hashes ("NOT FNV-1a/1 of 2K19 part names"). Until those hashes resolve to part names, the creator profiles cannot tell us which ring/ropes/barricades an arena uses. PR #188 (`BANNON_CREATE_ARENA_2K26` + `BANNON_CREATE_SHOW_2K26`) wires the profiles as presets + editor, and maps 35/37 profiles onto the 2K19 GLB sets — it does not add ring geometry.

## 3. Exact missing sources (per piece with no 2K source in hand)

| Piece | Exact source needed | Obtainable from sources in hand? |
|---|---|---|
| Ring kit (mat/apron/posts/turnbuckles/rope) | **Nothing to hunt — in hand** (§2.1). Needs: repo landing + a wiring brick + textures (see below) | Yes — GLBs + `.mcd`/`.mtls` in `~/workspace/bannon-2k26-models/` |
| Ring-kit textures | Arena `.dds` set from `bakedfile01.cak` (paths in `cak-known-paths.json`, e.g. `Arena/Global/Ring_Mat/...`, `Arena/Global/Rope/...`) | Plausibly — same sparse-CAK extraction that yielded the `.mcd` files; needs a targeted texture pull (Stage-2 texture work was parked on disk headroom — route via VM `/dev/shm` batches per `CROWD_SYSTEM.md` §"What's still blocked") |
| Barricades (2K26) | In hand: `Barricade_Modern_LED` + Full_A/B GLBs (§2.1). Dozens more variants exist as `.mcd` in `mcd-pull/all/bakedfile01/Arena/Commonness/Barricade/` (Steel_Classic, Mat_WWE, NXT_2024, CAA_*, etc.) — convert on demand | Yes |
| Barricades (2K19) | PAC location unknown — `arenaInfo.json` gives part IDs only (RAW 17, SD 16, NXT 2); no barricade PAC in the `pac/arena/` index | Unknown — needs a hunt in the 2K19 install outside `pac/arena/` (or accept the 2K26 barricades, already in hand) |
| Crowd bodies (13) | `bakedfile01.cak`: `Audience/Man_00–06/M_00–M_06.mcd` + `.mtls`, `Audience/Female_00–03/F_00–F_03.mcd`, `Audience/Child_01–02/C_01–C_02.mcd` (paths confirmed in `cak-known-paths.json`) | **No — all 13 sit in sparse-CAK holes** (bakedfile01 12.6% present, torrent stalled, re-checked 2026-11-21 ~01:05, no progress). Alternatives: FitGirl unpack (~115 GB disk, blocked), community ASK (TRIBUTE Discord 1255082425600442438 / GORILLA — Mars's call; no public download exists per `CROWD_SOURCES.md`), older-2K Audience data (2K25/2K24/2K22/2K20 — unchecked) |
| Crowd props (8) | `bakedfile01.cak`: `board`, `Camera`, `CameraFlash` ×2, `FoamHand` ×3, `Mobile` `.mcd` + `.mtls` (exist in CAK per `CROWD_SYSTEM.md`, all failed extraction — sparse holes) | Same as bodies — no |
| Crowd textures (652 `.dds`, 3.4 GB) | `bakedfile01.cak`, `Audience/*/*/Textures/*.dds` (1,200 Audience `.dds` paths in the known-paths map) | Partially — 296 shirt `*_b0_color.dds` in hand (§4); all `_nrm` + all head textures + F_03 still missing, same sparse-hole problem |
| Crowd animation/behaviour (v2) | `Animation/animbanks/ingame/crowd/crowd.clips`, `AI/BehaviorTree/CrowdAI/CrowdAI.jsfb`, `.../PedestrianAI/...`, `.../RingsideSpectatorAI/...` | Paths known (`cak-known-paths.json`), files not extracted — same CAK route |
| Arena shells (2K26-native) | ERAS 2K26 + Free Pack #1 CAKs → true 2K26 geometry for 20 arenas; `WM42_MF` + WM20 + Colosseum (last two truncated, need re-download); 2K26 backstage/parking/gym/street CAKs → real envs (per `COORDINATOR.md` .cak upgrade queue) | Disk-blocked on VM `/data/2k`; the 2K19 shells in PR #209 are the in-hand substitute |
| Cage/octagon CAK | No source exists (per `COORDINATOR.md`) | No — no hunt target known |

**No procedural substitute is proposed for any of the above.** Where 2K geometry is in hand (§2.1), the next step is landing + wiring it; where it is not (crowd bodies/props/textures), the next step is the CAK/community route, not a procedural stand-in.

## 4. Crowd texture assessment (C_00)

**What C_00 has:** `converted/C_00_fixed.glb` (181,688 B) — 2 meshes (`C0_C_00_b0` body, `C0_C_00_h0` head), 104 nodes, 1 skin, 101-bone skeleton incl. facial rig + fingers, 0 animations. **Caveat:** both meshes share ONE collapsed material `2k26_default` — the converter did not preserve the two `.mtls` materials, so textures cannot be applied per-mesh until the material split is redone (re-run the texturing step with per-mesh materials).

**`.mtls` slots** (`audience-2k26/Audience/Child_00/C_00.mtls`, read via strings): 2 materials × 2 maps:

| Slot | Texture | In hand? |
|---|---|---|
| `c_00_b0` colorMap | `c_00_b0_color` | **YES — 18 copies** (all 6 shirt packs × RAW/SD/NXT/PPV variants), valid DDS, DXT1, 1024×1024 (524,416–699,192 B) |
| `c_00_b0` g_nrmMap | `c_00_b0_nrm` | **NO** — zero `_nrm` files in `community-textures/` |
| `c_00_h0` colorMap | `c_00_h0_color` | **NO** — zero `_h0` files in `community-textures/` |
| `c_00_h0` g_nrmMap | `c_00_h0_nrm` | **NO** |

**Whole-pack picture:** all 296 landed `.dds` are `*_b0_color` only (0 bad magic), covering 13 of 14 bodies (M_00–M_06, F_00–F_02, C_00–C_02). **F_03_b0_color is absent.** No `_nrm`, no head (`_h0`/`_h1`/`_h2`) textures at all. (The known-paths map shows heads have h0/h1/h2 variants per body, e.g. `M_00_h0/h1/h2_color` + `_nrm`.) The shirt packs' 2K26 compatibility is **settled** (exact `.mtls` name match — MEMORY 2026-11-21 lane-2 note). Sign pack: `Crowd_Signs_MiniPack_by_Austonishing1.zip`, 55 entries, board `no01.dds` textures in hand — but no board `.mcd` model, so the signs have nothing to sit on.

**Can a textured C_00 render be produced from what's in hand?** **Half.** The body mesh can be textured with a real 2K26-named shirt/body colour map (after the material split is redone). What would still be flat/missing: the **entire head** (face + hair — no `h0` texture at all, so flat default-material), **all normal detail** (no `_nrm` anywhere — the shirt weave/face relief is lost), and any per-show variant beyond the shirt colour map. A crowd of C_00s would read as textured bodies with blank heads at any near distance; at far/bowl distance the heads are sub-pixel and the body textures carry the read. (No render was produced by this lane — assessment from files only, per brief.)

**Replacement brick status:** `CROWD_BRICK_DESIGN.md` — designed, not built; blocked on the 13 bodies + 652 textures. It keeps #177's layout/mode wiring and swaps only the fan factory (weighted body mix 52/38/10, height scaling, LOD thresholds 52/40/28/16/4 m, seated pose via rig transforms v1, real `crowd.clips` v2).

## 5. Landing-path recommendation

**Verified branch state (GitHub API, 2026-11-21):**
- `muse/web-upgrade-2k-arena` — **does not exist** (404). The standing plan's combined branch was never created.
- `muse/web-upgrade-2kropes` — exists, head now `233739f5` ("Sweep: land 2k-ropes leftover brick files"), not the brief's `c5fd9960` (that commit is its parent). Brick at `tools/ropes/brick.html` (21,537 B) + `tools/ropes/apply_brick.py`. **No PR.**
- `muse/web-upgrade-2karena` (PR #209) — exists @ `998d0bdd`, PR open vs `muse/web-upgrade`.
- `muse/claude-pickup-integration` (PR #220) — exists @ `d47ebc26`, PR open vs `muse/web-upgrade`. Merged #209 (`77fb7021`), #188 (`c1e7831e`), #178 (`45a5556e`), #177 (`b4c4673d`). **Did NOT merge #218** (no merge commit in the first 100 commits; `tools/wwe2k26/bricks/` on the branch holds only `BANNON_ARENA_2K.html`, `BANNON_CREATE_ARENA_2K26.html`, `BANNON_CREATE_SHOW_2K26.html` — no `BANNON_ARENAS_2K26.html`). #218 was created 10:20Z, after #220's final enumeration (PR #220 body says it caught #205–#217).

**Recommendation — do NOT create the combined `muse/web-upgrade-2k-arena` branch. The integration branch already is the combined line; duplicating it would fork the merge work. Instead:**

1. **Ropes brick → its own PR** (`muse/web-upgrade-2kropes` → `muse/web-upgrade`). Small, additive, harness 33/33, brick + applier + HTML append only. Then fold it into the integration branch the way #220 folded the other 64 (a merge commit on `muse/claude-pickup-integration`, not a re-creation of #220).
2. **2K26 ring kit + barricades + a `BANNON_RING_2K` wiring brick → a NEW branch** (e.g. `muse/web-upgrade-2kring`) → PR vs `muse/web-upgrade`, then fold into integration the same way. Do NOT append it to #209's branch: #209 is already open and already merged into #220 — follow-up commits there would change #220's merge base and force a re-merge of the arena payload. The ring kit (~46 MB GLBs + textures) is also a different payload with different review (untested textures, physics coupling) from #209's shell payload.
3. **#218 needs folding into #220** (it missed the enumeration cutoff) — flag to the integration owner; do not re-create it on a new branch.
4. **Crowd replacement brick** (when bodies/textures land) → its own branch/PR vs `muse/web-upgrade`, same pattern; it is designed to sit on top of #177 + #209, both already in the integration line.

**Why not follow-up commits on #209's branch:** #209 is open and consumed by #220; stacking unrelated payloads on it muddies review and invalidates #220's merge. **Why not a new combined branch:** it would re-do #220's 64-PR merge from a different base and immediately diverge from the line Mars is reviewing; the deploy-v2 lane is already building `/bannon-v2/` from the integration branch.

## 6. Deploy vs repo contradictions

1. **Default URL serves the old build.** `/bannon/` → `index.html` (v116-era, 58,405 lines, no 2K bricks). The deploy branch's real dist is `BANNON_v150.html` (73,784 lines, incl. #177 + #178) — served only at the direct `/bannon/BANNON_v150.html` URL. Both files byte-match the deploy branch, so the deploy was faithful; the issue is the default document. **A player hitting the bare URL gets the pre-2K-crowd game.**
2. **Deploy merge commit vs served index.** Commit `7f5c83f7` ("merge 25 landed PRs… #177 2K crowd, #178 2K26 scale…") is true of `BANNON_v150.html` and false of the default `index.html`.
3. **"Real ring GLB as the default" is not live.** `muse/web-upgrade` history contains merge `e7a728f3` / commit `eacd062c` ("Ropes + ring: Rapier rope chains as physics objects, real ring GLB as the default") — but `RING_GLB_B64` is undefined in both served files, so no ring GLB loads anywhere. The claim does not survive into the served build.
4. **PR #220's body is stale on its own head.** Body says branch @ `8d5526c8`; actual head is `d47ebc26` (PR #198 fix commit).
5. **Brief's ropes head is stale.** Task said `c5fd9960`; actual head is `233739f5` (sweep commit landed the brick files after the brief's snapshot).
6. **#218 is not in #220** despite #220's "all 64" claim — it missed the enumeration cutoff (§5).
7. **PR #209's own honest gaps (still open):** RAW_2K screenshots, kill-switch, and bowl-transform contract are "NOT live-verified yet"; Titantron is black in every shot (`screen:null`); crowd is still the procedural #177 fans; texmap covers 94.4% of triangles.
8. **#178's source data is not in the repo.** The scale numbers come from GLBs that exist only in `~/workspace/bannon-2k26-models/` — no branch holds them, so the measurement cannot be re-derived from the repo.

## Appendix — source index

- Live default: `http://132.145.194.139/bannon/` → `index.html`, 3,856,369 B, 58,405 lines, sha256 `aca3e87a…` (fetched 2026-11-21 ~07:00 EST; `buildArena` :12229, ropes :12406, posts :12452, crowd :12494, stage :12710, `loadRing3D` :12839, default BUC :12660).
- Live v150: `http://132.145.194.139/bannon/BANNON_v150.html`, 4,852,148 B, 73,780 lines, sha256 `c32b8378…` (fetched ~07:20 EST; crowd brick :71230+, `BANNON_SCALE_2K` :72140–72603, guarded `BANNON_ARENA_2K` refs :71133/:71346/:71779).
- Deploy branch: `mhvnsnt/Bannon`, `muse/deploy-2026-11-20` @ `9cfb506e`; merge `7f5c83f7` (25 PRs incl. #177 + #178; dist 73,784 lines).
- PRs (all open, base `muse/web-upgrade`, listed 2026-11-21): #177 `muse/web-upgrade-2kcrowd` @ `a1cd7406`; #178 `muse/2k26-scale` @ `3937776b`; #188 `muse/2k26-arena-show` @ `e3cec610`; #209 `muse/web-upgrade-2karena` @ `998d0bdd`; #218 `muse/bannon-arenas-2k26` @ `3fc91f86`; #220 `muse/claude-pickup-integration` @ `d47ebc26`.
- Ropes brick: `tools/ropes/brick.html` (21,537 B) on `muse/web-upgrade-2kropes` @ `233739f5`; header comment describes 17-node chains + Catmull-Rom 32-subsegment rendering + FTCS wave equation; no 2K GLB referenced.
- Arena brick: `tools/wwe2k26/bricks/BANNON_ARENA_2K.html` (18,880 B) on `muse/claude-pickup-integration`; ring disclaimer ~line 274; presets table ~lines 29–34.
- 2K19 index: `assets/reference/wwe2k19/arenas/ARENA_INDEX.md` + `arena-index.json` on `muse/web-upgrade-2karena` (173 PACs; families counted from the JSON).
- Scale doc: `docs/2K26-SCALE.md` on `muse/2k26-scale` (ring table + "How the ring was measured" + derived-rope-heights footnote).
- Ring kit: `~/workspace/bannon-2k26-models/converted/arena/` (39 GLBs) + `converted/index.json` + `LANDING.md` (arena GLBs excluded from payload; `muse/2k26-models` branch never created — 404 verified) + `mcd-pull/all/bakedfile01/Arena/` (`.mcd`+`.mtls` sources).
- Profiles: `~/workspace/bannon-2k26-arenas/tools/arenaprofile_parser.py` (field map) + `profiles/raw/` (37 `.arenaprofile` files; RAW 2026 MSG sample read).
- Crowd: `~/workspace/bannon-real-crowd-arena/CROWD_SYSTEM.md`, `CROWD_BRICK_DESIGN.md`, `COMMUNITY_HUNT_LIST.md`, `cak-known-paths.json` (393,431 entries; Audience paths grepped), `audience-2k26/Audience/Child_00/C_00.mtls` (strings read), `converted/C_00_fixed.glb` (JSON chunk read: 2 meshes, 1 material), `community-textures/` (296 `.dds`, all magic-checked; sign zip 55 entries); `~/workspace/bannon-crowd-sources/CROWD_SOURCES.md`; `~/workspace/bannon-arenas-shows/COORDINATOR.md` (.cak upgrade queue, 18 presets).
