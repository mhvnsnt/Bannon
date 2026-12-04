# TNA iMPACT! — Already-Decoded Pull-In for Bannon

Date: 2026-11-23. Owner: Marquis Deshaun Whitacre (mhvnsnt). Repo: mhvnsnt/Bannon.
Rule followed throughout: already-decoded FIRST; crack/decode only where no
pre-cracked version exists. No buying, no paywall bypass, no pirated downloads.
No invented moves, stats, or clips — anything not decoded is marked MISSING.

## 1. What already-decoded version was found

**Source archive (already in hand, verified):** TNA iMPACT! PS2, 3.5 GB RAR,
36 pieces, SHA-256 `edc27224e45e168969125c5644bfb42ef5b445cdc1294423a02644304dcdd9b7`.
ISO is SLES_551.50 (European build, 2008-07-22). `TNAPOV.ELF` 2,155,184 B.
Staging: `~/workspace/bannon-tna-impact-ps2/staging/teardown/tna-impact/`
(14 GB incl. extracted ISO, 981 files). The 3.5 GB file does NOT go through
git — owner decision 2026-11-22: 100 MB pieces, VM-hosted / Release-split.

**Public already-decoded sources searched (2026-11-22):** GitHub search found
only 3 TNA repos, none with decoded clips/models/movesets:
- dotGrx/TNA-IMPACT-Recomp (11 stars, ReXGlue 0.10.0) — Xbox 360 recomp,
  code only, no game files. Local copy:
  `~/workspace/bannon-predecoded/TNA-IMPACT-Recomp`. Needs the owner's own
  360 copy (default.xex MD5 `b94f2c9cf46b9afffe05cfb0a1e24fb6`) + a Windows
  build machine.
- kamb205/TNA-iMPACT-Reloaded-PS5 — PS5 port of the same 360 recomp,
  code-only, jailbroken PS5 + own disc. Not pulled (nil value for Bannon).
- An unrelated 2015 Crimaz repo.
- PWM (Pro Wrestling Mods, prowrestlingmods.io) is a 2K26 mod hub with
  Steam-gated downloads, not a source of decoded TNA Impact game data.
  The "9,363 uploads" figure from the task brief is UNVERIFIED — do not quote.

**Conclusion: no public already-decoded TNA clips/models/movesets exist.**
Everything below was decoded in this lane from the archive already in hand,
using the VIF/PHA formats documented in
`~/workspace/bannon-rings-6-8/TNA_PHM_DECODED.md` and `TNA_EXTRACTION.md`.

## 2. What was decoded and pulled in (counts)

### Rings — 7 venues, all decoded from level PHMs
Builder: `~/workspace/bannon-rings-6-8/work/build_tna_ring_venue.py`.
Parser: `tools/phm_vif_parse.py` (VIF triangle strips; topology is triangle
STRIP everywhere, validated by file-normal agreement).

| Venue | GLB | Tris | Matched / fallback packets | Pad bands (game units) |
|---|---|---|---|---|
| ARMORY | `glb/tna_ring_armory.glb` | 3,199 | 114 / 682 | 1.728, 2.186, 2.740 |
| ENGLAND | `glb/tna_ring_england.glb` | 2,171 | 288 / 210 | 1.767, 2.206, 2.744 |
| FREEDOM | `glb/tna_ring_freedom.glb` | 2,201 | 402 / 206 | 1.767, 2.209, 2.744 |
| JAPAN | `glb/tna_ring_japan.glb` | 1,600 | 518 / 59 | 1.769, 2.210, 2.651 |
| MEXICO | `glb/tna_ring_mexico.glb` | 1,668 | 146 / 196 | [2.063] single — see note |
| ORLANDO | `glb/tna_ring_orlando.glb` | 1,628 | 521 / 61 | 1.769, 2.210, 2.651 |
| VEGAS | `glb/tna_ring_vegas.glb` | 1,556 | 459 / 62 | 1.769, 2.209, 2.651 |

Geometry (all venues): hexagon corner-to-corner 5.486 m (18 ft), flat-to-flat
4.752 m, mat top 0.692 m, rope heights above mat 0.233/0.464/0.695 m
(ORLANDO equivalents), post tops 0.738 m above mat. Ropes are procedural
capsules in-game (`EO_ROPES.WAD` is 0 bytes — no rope mesh exists); the GLBs
carry a static rope mesh for the viewer. All 7 GLBs have zero missing
textures. Canonical ORLANDO ring (`glb/tna_sixsided_ring.glb`, 1,482 tris)
was NOT overwritten; LUCHA rebrand (`glb/tna_sixsided_ring_lucha.glb`,
1,490 tris) unchanged.

Venue quirks, measured not guessed:
- MEXICO's ring is ~1.8% larger in radius (post-top radius 5.335 vs 5.242
  game units) with ~0.1 taller posts; vertex matching at 0.03 m tolerance
  found 0 packets, so it was rebuilt at 0.09 m (146 matched). Its
  turnbuckle pads are vertical wraps, so the pad-band centroid method yields
  a single band; rope heights use the ORLANDO equivalents (flagged in the
  registry). Mexico has no separate cap packets (CAPS 0).
- ORLANDO's decoded mat has a real defect: one canvas tile missing, region
  x[-1.372,0] z[0,2.374] covered only by dark EG_MT triangles. Fixed with a
  patch quad at y=0.705 m in the real light-canvas texture EG_RING1 (same
  fix as the LUCHA rebrand). First attempt rendered black because the patch
  winding faced down (three.js lit it as a backface); fixed by reversing the
  winding — patch now renders light canvas, verified by pixel sampling
  (rect mean 76.8 vs mat 70.5).
- ARMORY's pads include EA_NUMBERSIGN number-decals (408 tiny quads).
  Vegas/Armory/Mexico mat panels render as multi-texture patchworks (casino
  carpet / dark panels) — those are the game's own decoded TIMs (all PSMT8,
  headers verified identical to ORLANDO's clean canvas); whether the game
  shows that patchwork is unverified against the game itself.

### Textures — 484 TIM PNGs, DECODE INCOMPLETE (2026-11-23 correction)
All TIM chunks in all 7 level WADs + all 30 CHARS + 15 JOBBERS WADs decoded
(`tools/tim_decode_all.py`, `tools/extract_chars.py`; PSMT8 unswizzle).
Was 168 PNGs at session start; now 484 in `~/workspace/bannon-rings-6-8/tim/`.

**CORRECTION 2026-11-23: the TIM pixel decode is NOT verified correct.**
The PSMT8 unswizzle (PCSX2 blockTable8/columnTable8) produces plausible
low-contrast textures for the rings, but the character TIMs decode as
brown/red/black speckle noise, and a level TIM that should show digits
(ARMORY `EA_NUMBERSIGN`) also decodes as grey speckle with no digits.
Variants tried and FAILED to produce a recognizable wrestler/face texture:
pages-per-row 1/2/4/8, page row/col order, block table/raster/transposed,
column table/transposed/raster, 6 CLUT permutations, index shifts 0–255,
palette read-offset shifts, 4-byte word swaps, palette ABGR swap.
The coarse structure is real (large skin/gear regions in the linear
layout), but fine detail is scrambled. Prime suspect: the CLUT swizzle
or a different GS page layout for character textures (char TIM flags
86/94 vs level 82; LOD float −4 vs −3), or a different TIM variant
entirely. **What this means: the TNA roster GLBs have correct bind-pose
geometry but mottled/noise textures (eye-check FAIL — see §4); the ring
GLBs have correct geometry and plausibly-coloured but detail-suspect
textures (shape/structure eye-check PASS, texture detail UNVERIFIED).
Do not present any TNA texture as verified against the game.** The
`missing textures: []` counts elsewhere in this file mean "every material
has a texture file bound", not "the texture pixels are correct".

### Roster — 30 wrestlers + 15 jobbers, all PHMs parsed, all GLBs built
Parser: `tools/phm_vif_parse.py` (45/45 files, 906–1,213 packets each,
78–144 chains, near-EOF, nomat=0). Builder: `work/build_tna_chars.py`.
Output: `glb/chars/tna-*.glb` × 45, 161,344 tris total, heights 1.99–2.06 m
(static bind pose, cm→m). All fully textured (0 missing).

Roster (30): Abyss, AJ Styles (+tag version), Alex Shelley, Booker T,
Brother Devon, Brother Ray, Christian Cage, Christopher Daniels, Chris Sabin
(+alt), Eric Young, Hernandez, Homicide, Jeff Jarrett, Jay Lethal,
James Storm, Kurt Angle, Kevin Nash, Rhino, Robert Roode, Sonjay Dutt,
Senshi, Shark Boy, Samoa Joe, Scott Steiner, Sting, Suicide (+v2), Tomko.
Jobbers: JOBBER01–13 + KLOWN01–02 (15).
**Texture caveat: see §2 — the roster GLBs' textures are noise, not
verified wrestler skins. Geometry (bind pose, heights, proportions) is
correct; Sting's head renders black because the STINGA head texture
decodes as black noise.**

Two decode findings, recorded for the next step:
- Character packets carry NO per-packet material index (the node-record
  `mat` field is a skeleton word, 61–64 distinct values even for
  single-material chars). The second material (suffix A/H, a tiny 32×32–
  64×64 texture) is the HEAD/face texture: for 5 of the 6 two-material
  chars the head is one node group of ~1,000–1,200 verts at Y > 0.84 ×
  height (Sting d=6, Tomko d=7, Lethal d=6, Nash/Rhino big-d head groups).
  The builder assigns head packets (all verts Y>0.84h, |X|<25, |Z|<20) to
  material 1. Jobber01 has no separate head node group; the geometric rule
  is applied to it too and the render eye-check arbitrates.
- Bone INDEX is still UNKNOWN: weights exist (quads summing to 1.0) but the
  indices are not in the packets. The node-record `c` word (two bytes, each
  0–34) and `d` word (0–34 plus packed values like 0x80007) are the lead —
  small-`d` groups form coherent body parts (fingertips, feet, head), and
  `d`=0 holds most of the body. Static bind-pose GLBs are unaffected;
  posing/animation needs that follow-up. PHM material names truncate at 11
  chars (JAY_LETHAL_H is really JAY_LETHAL_HAIR) — the builders do
  truncated-name prefix matching for TIM lookup.

### Moves — 850-name PHA index decoded, clips MISSING
PHA payloads: 8 unique files, 10,857,216 B (`pha/*.pha`): BASE 7,485,736 B
(645 names), SPOOLED 2,627,224 (137), GRAP 203,560 (17), BRAW 373,576 (29),
ACRO 318,680 (20), ACROGRAP 27,704 (4), BRAWGRAP 30,648 (4), ACROBRAW 88 (1
stub). 861 entries, 850 unique names, 230 paired attacker/victim moves,
128 unique FIN_* finisher names across 26 wrestlers (+SHARED). Every
roster wrestler's finisher is indexed with A/V pairs and CYC/WIN/KICKOUT
variants (Styles Clash, Muscle Buster, Gore, Angel Wings, Angle Slam,
Black Hole Slam, Book End, Border Toss, Cradle Shock, Cutter, Death Drop,
Dragon Suplex, Eight Second Ride, Gringo Killer, Hangman's Neckbreaker,
Jackknife, Military Slam, Payoff, Recliner, Reverse DDT, Sitout Powerbomb,
The Stroke, Unprettier, WA4, Wheelbarrow Neckbreaker). Full index:
`wiring/tna_moveset_library.json`. `ANIMATIO.WAD` is 0 bytes (empty).

**Clips are MISSING (not decoded):** the keyframe record layout after the
PHA string table is still unknown (36-byte records + fixup routine at
`TNAPOV.ELF` 0x200020 per prior doc). Names + pairs are decoded; joint
curves are not. Next step is Ghidra/ELF loader analysis. Also: BASE.pha
extracted 7,485,736 B but its declared chunk needs 7,487,272 B — the tail
may be missing 1,536 B (flagged, not invented).

### Xbox 360 recomp
Code only (see §1). No game files, not wired into a build.

## 3. What was wired into Bannon

- Registry: `~/workspace/bannon-rings-6-8/wiring/tna_registry.json`
  (venues, roster, moves, clips status, sources, PR status).
- Moveset library: `wiring/tna_moveset_library.json` (850 names, 230 A/V
  pairs, finisher map; clip_status MISSING).
- Arena JSONs: `wiring/arenas/tna_<venue>_six_sided.json` × 7 (from the
  LUCHA template, recolored TNA house red #c8102e / silver, per-venue GLB
  + pad-band rope heights; Mexico rope heights flagged as ORLANDO
  equivalents).
- Brick variants: 7 rows added to `wiring/BANNON_RING_NSIDED.html`
  (`tna_armory` … `tna_vegas`; VARIANTS now 13 entries: 6 original + 7
  TNA). The pre-existing `lucha_tna` variant is untouched.
- Headless tests: `work/test_tna_wiring.py` — ALL PASS (JSON validity +
  counts, all 7 venue + 45 char GLBs re-parse with sane tri counts/bounds,
  canonical 1,482 / LUCHA 1,490 tris, VARIANTS JS parses under
  node --check with 13 entries, 7 brick rows present, finisher wrestlers
  all in the roster).
- Creator picker UI registration is still owed (arena JSONs exist; picker
  hookup is a separate step — pre-existing gap, not new).

## 4. What plays in a real match now (proved)

- The decoded TNA six-sided ring geometry plays: the LUCHA-rebrand ring
  (TNA ORLANDO geometry) stages a real match in the render harness —
  Finn Balor's Coup de Grace (WWE 2K26 clip 3F4D42E950B75DE4, receiver
  44702D8ACFA6B6F9) renders on Big Cass in the decoded TNA ring
  (see show dir below). The CLIP is 2K26, not TNA — stated plainly on the
  page and here. No TNA clip plays yet (PHA curves MISSING).
- The 7 venue rings render eye-checked (stills + orbit MP4s in the show
  dir) — SHAPE/STRUCTURE PASS; texture detail is UNVERIFIED (see §2).
  The TNA roster trio (AJ Styles / Sting / Samoa Joe, bind pose) renders
  in the ring (stills + orbit MP4s) with correct geometry but mottled
  noise textures and a black head on Sting — TEXTURE EYE-CHECK FAIL,
  recorded honestly; the `tna_chars` scene now uses the patched venue
  ORLANDO ring (the canonical ring's mat defect no longer shows there).
  Finn Balor + Big Cass render fully correctly in the LUCHA ring (stills
  + orbit MP4) — those are 2K26 assets, unaffected by the TNA TIM issue.

## 5. Show (stills + video)

`~/workspace/bannon-precracked-pull-in-show/tna/`
- `stills/` — wide/close/top per venue (7 × 3), `tna_chars` wide/close,
  `tna_finn_cass` wide/close/top, `cdg_tna_f213` key frames
  (f000/f086/f150/f178/f190/f200/f213 + f213 close).
- `video/` — `tna_ring_orlando_orbit.mp4` (48f orbit), `tna_chars_orbit.mp4`,
  `tna_finn_cass_orbit.mp4`, `cdg_tna_finn_cass.mp4` (Coup de Grace dive,
  every 4th frame, 2K26 clip in the TNA ring).
- `render-cdg-tna.html` — the CDG harness with the procedural ring swapped
  for the decoded LUCHA TNA ring (mat top y=0.692 → shifted to y=0 at
  centre (0,0,2.65)). `shoot_show.py` / `shoot_show2.py` /
  `shoot_show3.py` (lean, OOM-safe: fresh page per shot, browser restart
  every 6) / `shoot_cdg_tna.py`.

Render notes: two shooters OOM-killed the 6 GB VM when run concurrently
(two Chromiums + SwiftShader + 5–8 MB Finn/Cass GLBs); recovery ran one
lean shooter at a time. The 8903 (viewer) and 8931 (workspace-root) http
servers both died in a runtime restart and were restarted. The ORLANDO
mat patch winding bug (black quad) was found and fixed via a probe page.

## 6. What is still blocked (exact blockers, plain words)

1. **TNA clips do not play.** The 850 move names are indexed, but no TNA
   animation keyframes are decoded. Blocker: the PHA binary record layout
   after the string table is unknown. Needs Ghidra analysis of the fixup
   routine at `TNAPOV.ELF` 0x200020. Until that is done, no TNA move can
   play — only the names exist.
2. **TNA wrestlers cannot be posed or animated.** Their bind-pose models
   are built and textured, but the bone-index table is not in the PHM
   packets. Blocker: the node-record `c`/`d` words need to be decoded into
   bone indices (lead recorded in §2). Until then the roster is static
   statues, not playable wrestlers.
3. **Binaries are not in the repo.** The 7 venue GLBs, 45 char GLBs, and
   the 3.5 GB archive cannot go through the MCP snapshot push (text-only,
   16 MiB max). They need a git-authed machine (e.g. Oracle VM) to land.
   Text files are prepped for the PR below.
4. **PR landing needs the user's approval.** The GitHub connector call for
   PR #382 / branch state required an egress approval that timed out
   (approval_expired, connector-attempt-6e9e894349c469f06be53ab879cdee5155b5336cfad2b989de29eed20f59a740).
   The action was NOT performed. Do not retry without the user asking.
   Plan when approved: new branch from `muse/web-upgrade`, push the
   text-only files (registry, moveset library, 7 arena JSONs, brick HTML
   rows, tools, record doc), open the PR, merge if clean. PR #382 (open
   DRAFT, text-only, branch `muse/tna-impact-ps2`, base `muse/web-upgrade`,
   mergeable_state `dirty`) and WH PR #1818 (open, blocked — the WH source,
   do NOT delete until #382 merges) are unchanged by this lane.
5. **Creator picker UI** is not wired (arena JSONs exist; picker hookup owed).
6. **Mexico rope tiers** use ORLANDO equivalents (flagged, §2) pending a
   per-tier measurement; **Vegas/Armory/Mexico mat patchwork** renders as
   decoded — appearance vs the game itself is unverified.
7. **TNA TIM pixel decode is incomplete** (see §2): character textures are
   noise, level texture detail is suspect. Next step: find the correct
   CLUT/page layout (compare against PCSX2's actual CLUT handling, or the
   game's texture-upload code in `TNAPOV.ELF`). Until fixed, no TNA
   wrestler renders with a correct skin, and no TNA texture detail can be
   claimed as verified.

## 7. Files produced this lane

- `~/workspace/bannon-rings-6-8/tools/phm_vif_parse.py` (VIF parser;
  now also writes `chain_start` + node `c`/`d` per chain)
- `~/workspace/bannon-rings-6-8/work/build_tna_ring_venue.py` (7 venue GLBs)
- `~/workspace/bannon-rings-6-8/work/build_tna_chars.py` (45 char GLBs)
- `~/workspace/bannon-rings-6-8/work/build_tna_wiring.py` (registry,
  moveset library, arena JSONs, brick rows)
- `~/workspace/bannon-rings-6-8/work/test_tna_wiring.py` (headless tests)
- `~/workspace/bannon-rings-6-8/tools/tim_decode_all.py` (270 new TIM PNGs)
- `~/workspace/bannon-rings-6-8/tools/extract_chars.py` (45 PHMs + TIMs)
- `~/workspace/bannon-rings-6-8/pha/*.pha` + `pha/pha_names.json` (exact,
  count-based)
- `~/workspace/bannon-rings-6-8/phm/*.vif.json` (7 levels + 7 turnbuckles)
  and `phm/chars/*.vif.json` (45)
- `~/workspace/bannon-rings-6-8/viewer/render.html` (+7 venue scenes,
  `tna_chars`, `tna_finn_cass`, `?az=` orbit param)
- `~/workspace/bannon-precracked-pull-in-show/tna/` (show: stills, video,
  shooters, CDG-TNA page, probe page)
