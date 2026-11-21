# WrestleMania XIX — INVENTORY (what exists where, counts, sizes)

Lane: XIX track of the wrestling full-pull. Inventoried 2026-11-19 from the
repos (GitHub git-trees API + contents API; no ISO — it lives in another
agent's local working copy and was not hunted). All counts below were
counted by this lane, not copied from the brief; where they differ from a
repo doc, the difference is flagged.

## Sources (all in the repos already)

| Location | Files | Bytes | What it is |
|---|---|---|---|
| `western-heart/teardown/wmxix/` | 1,568 | 62,849,554 | Extracted asset store: animations, textures, wrestler OBJs, arena OBJs, CAW catalog, move JSONs, docs |
| `western-heart/teardown/wwe-wrestlemania-xix/` | 160 | 3,498,145 | Research / solver store: format specs, 60+ tools, skeleton data, retarget maps, proof OBJs/renders |
| `wwe-wrestler-models/wmxix/` | 128 | 2,128,219 | Mirror of the wrestler OBJs: 126 OBJs + manifest (×2 copies) |
| **Total** | **1,856** | **~68.5 MB** | |

Note: the brief's "30 top entries" for `teardown/wmxix/` checks out
(9 subdirs + 21 files at top level). The `WIRING-INVENTORY.md` (2026-10-20)
counted 1,560 + 148 files; the trees have grown slightly since (1,568 + 160).

## Wrestlers — 111 numbered slots, 77 with geometry

Source: `teardown/wmxix/wrestlers/` (126 OBJs) + `wrestler-extraction-manifest.txt`
(staged at this dir's root) + `teardown/wwe-wrestlemania-xix/WRESTLER-IDENTITY-MAP.md`.

| Fact | Value |
|---|---|
| Numbered positions | 111 (slots 000–110) |
| Slot dirs with OBJs | **77** (000–020, 022–059, 081–085, 090–097, 099–102, 110) |
| OBJs total | **126** (120 batch-table + 6 pool-scan fallback) |
| Verts / tris total | **62,034 / 44,233** (recomputed from the manifest this lane — matches TEARDOWN.md) |
| Slots with NO `.ymg` (tex+ycg only) | **34**: 021, 060–080, 086–089, 098, 103–109 |
| DUMY placeholder variants (no mesh) | 9 (`_2` variants on slots 003, 005, 011, 014, 023, 024, 027, 029, 032) |
| Sub-variant files (pool-scan fallback OBJs) | 6: 110_0 (v1), 100_0/101_0/102_0 (v2), 096_0/097_0 (named-bone v4) — batch boundaries unknown, heuristic extraction |
| Per-slot contents | OBJ files only — **no textures, no UVs, no materials** in any slot dir. Typical slot: `_0` (+`_1` alt attire on most; `_2`/`_3` on a handful). Byte-identical variants deduped per slot (e.g. 000_1 == 000_0 — alt attires are texture-only). |
| Slot 000 | 1 OBJ: `000_0.obj` (19,859 B; 13 batches, 606 verts, 383 tris). **= Triple H, the ONLY confirmed identity** (confirmed 2026-10-15 from `hhh_` textures). |
| Other slots | **ALL UNNAMED.** Identity needs Mars's eyes on face textures. Never invent one. (The identity map's heuristic — slots WITH `_1` ≈ playable roster — is unverified.) |

Per-slot detail: see `wrestler-extraction-manifest.txt` (169 lines: batches /
verts / tris per variant, DUMY + NO-YMG notes).

Extra slot-000 artifacts (research folder): `wrestler-000-solved.obj`
(606v point cloud, assembled), `wrestler-000-solved-faced.obj` (606v/580f —
see the conversion note, the faces are broken),
`docs/proof/yobj-000_0_assembled.obj` (older matrix-based assembly, point
cloud), `objs/wrestler_000_0.obj` (606v/383f raw strip mesh),
`objs/elbow_me0_000_l0.obj` (CAW elbow proof, 148v/113f).

## Skeleton — 70 bones, decoded

Source: `teardown/wwe-wrestlemania-xix/WRESTLER-SKELETON.md` +
`docs/wrestler-skeleton-000.json`. Measured from `000_0.ymg` (64-byte slots
at file `0xF3BC`): parent, local translation, local euler XYZ, bone length.
Structure: Bip → Pelvis → Spine → Spine1 → Neck → Head (+12 face bones) +
R/L arms (5 × 3-segment fingers each) + R/L legs. Universal across slots.

The ANIMATION rig is separate: `.ycg` joint groups, 42 records = 8 singles
+ 5 L/R pairs + 8 3-chains, every record a 1-DOF hinge (see
`skeleton/ycg-groups.json`).

## Animations — 170 YANM clips decoded to JSON

Source: `teardown/wmxix/animations/` (170 files, 33,482,495 B).

| Fact | Value |
|---|---|
| Clip JSONs | **170** (a ×35 incl. bare `a.yag`, b ×24 incl. `b.yag`, c ×105 incl. `c.yag`, d ×6) |
| What they are | **Entrance / taunt / win motions** — NOT gameplay grapples |
| Format per clip | `{file, size, header{ payload_size, sec_per_tick, params }, n_tracks: 29, est_seconds, tracks[29], atr}`. Single keys `[dt, ch1, ch2, asin_deg1, asin_deg2]`; dual keys A `[dt, flags, value, deg]` + B as single. |
| Name-mapped | **115 of 170** via EMotName (see `moves/emotname-clip-map.json`); 52 files blank, 3 bare clips (a/b/c) not in the survey table |
| Decode status | 169/170 clean; `c138_0a.yag` is a **72-byte stub** (wrong magic, no track directory) |
| `.atr` companions | `atr_all_events.json` (242,384 B): per-clip event records for 167 clips |
| Clip lengths | 0.25 s (d000 NEUTRAL) to 173 s (c000 ROCK trio entrance); Triple H entrance a001 = 57.4 s |

Gameplay move animations are NOT here — they live in `//motion/move.mpc`
on the ISO (870 motion IDs → 1,905 clips; index only, see Moves).

## Arenas — 40 point-cloud OBJs + 1,167 textures

Source: `teardown/wmxix/arenas/` (44 files) + `teardown/wmxix/textures/`
(1,169 files).

| Fact | Value |
|---|---|
| Arena OBJs | **40** files, **324,425 verts, 0 faces** — all point clouds (verified this lane). 3 more `.ymg` files have zero verts (c_mat, dummy_x8, mat — material/dummy files, correctly absent). |
| Breakdown | Main arenas 00/01/02 (16,831 / 13,792 / 10,995 verts); ring (809); kaijo_x8 (14,170); backstage `bs/` sets 0/1/2/5 (12 base + 13 `_ad2` + 1 `_ad`); small pieces (f01, eff_x8, s2_ad2, gt_x8, add_x8, scr_x8, scr_wm, post) |
| Face indices | **OPEN.** One 20-byte record pattern cracked (249 validated triangles in bg/00); full-coverage extraction needs more block variants. Fallback: Blender Poisson reconstruction. |
| Textures | **1,167 PNGs** (17.6 MB) in 19 per-arena dirs; 19 of 43 arenas have `.tex` companions (notably `01` has none). Decoded from GameCube TPL, validated vs artist `.tga` (mean abs diff 4.2/255). See `arenas/TEX-MANIFEST.txt`. |
| NOT extracted | Steel cage + Hell in a Cell `.pac` packages; 35 Revenge Mode `.pac` environment packages; 61 objects + 61 weapons + 51 placards (FST listing only) |

Arena identities: `00` = primary weekly show arena (doc: likely RAW),
`01` = secondary weekly show arena (doc: likely SmackDown), `02` = PPV main
arena (doc: likely WrestleMania XIX) — all **likely**, not proven. Backstage
location identities (construction site vs parking lot vs mall) are open.
Full map: `arenas/ARENA-MAP.md`.

## Moves — names decoded, clips NOT name-mapped

| File | What it holds |
|---|---|
| `WMXIX-MPC-INDEX.json` (254 KB) | 870 motion IDs → 1,905 YANM clips in `//motion/move.mpc` (offset + size each). Container fully decoded. Numeric IDs only — no names, no wrestler assignment. |
| `WMXIX-WPRM-DECODE.json` (430 KB) | The `sys/wprm` move-definition DB: Table A (69 groups, 1,149 named records) + Table B (26 groups, 94 records). Maps move commands → motion names + variants + flags. Keyed by move, not wrestler. |
| `WMXIX-MOVE-NAME-SURVEY-2026-10-21.md` | **99 named specials** across 45 wrestlers (menu.mpq profile blocks) + **177 EMotName code→name pairs** (115 clips mapped). The Rock's specials confirmed: Rock Bottom [Front Grapple], People's Elbow [Upper Down Grapple Facing Up], People's Spine Buster [Irish Whip Grapple]. |
| `WMXIX-MPC-ASSIGNMENT-DECODE-2026-10-21.md` | The wrestler → motion-ID assignment table was NOT found in any data surface. No gameplay clip is claimed for any named special. |
| `WMXIX-GHIDRA-MOVESET-XREF-2026-10-21.md` | Ghidra traced the runtime chain (loader → motion manager → wprm lookups → move execution `FUN_800364F0`) except the last link: per-wrestler default-moveset data. Route 3 (Dolphin runtime observation) specified as the crack. |
| `moveset-library/movesets/WMXIX-MOVES.json` (WH) | 169 provisional "Mat Legends Grapple" entries — MISLABELED (they are entrance/taunt/win clips); 111 annotated with provenance corrections + emotname labels. NOT staged as move data. |

## CAW parts — catalog only

Source: `teardown/wmxix/caw-parts/` (`CATALOG.md` + `files.tsv`, 158 KB).

| Fact | Value |
|---|---|
| Cataloged files | **2,690** (54.3 MB on the ISO): 1,470 `.tex` textures, 1,200 `.ymg` part meshes, 8 `.ycg`, + artist files (`.tga` ×2, `.psd` ×2, `.tpl` ×2, `.tm2`, `.tpg`, `.txt`) |
| Categories | 10 (Elbow, Face, Gears, Gloves, Hair, Knee, Lower_Body, Shoes, Upper_Body, Wrist) × Man/Woman |
| Extracted part meshes | **1** (elbow proof, 148v/113f). The other 1,199 meshes + 1,470 textures are catalog rows only — still on the ISO. |
| Save layout | Blocked on a Dolphin `.gci` memory-card dump. |

## What this lane staged

`~/workspace/wrestling-full-pull/xix/` — **1,244 files, 30 MB**:

| Dir | Files | Size | Contents |
|---|---|---|---|
| `skeleton/` | 4 | 84 KB | 70-bone skeleton JSON + TS (FK-verified rest pose), ycg hinge-rig map, notes |
| `triple-h-attire/` | 7 | 864 KB | Slot 000 OBJs (faced + points + raw strip), repo scatter proof, 2 problem renders, conversion note. **No GLB — triangulation broken (see note).** |
| `arenas/` | 1,209 | 27 MB | 40 OBJ point clouds, 1,167 PNG textures (19 dirs), TEX-MANIFEST, arena map |
| `moves/` | 6 | 768 KB | 99 specials JSON + MD, EMotName clip map, MPC-INDEX + WPRM-DECODE copies, dedupe note |
| `caw-parts/` | 4 | 168 KB | Catalog MD + TSV + WH index + note (catalog only) |
| `animations/` | 11 | 1.4 MB | FORMAT.md, 7 sample clip JSONs, full CLIP-INDEX, track-joint map, atr events |
| (root) | 3 | — | `INVENTORY.md`, `WIRING-SPEC.md`, `wrestler-extraction-manifest.txt` |

## What was NOT pulled (and why)

- **The other 76 wrestler slots' OBJs** (125 OBJs): unnamed, and the task
  scopes this lane to slot 000 as an attire. They stay in the repos; a
  future lane pulls them after Mars IDs them (or as unnamed spares).
- **The other 163 animation clips** (33.5 MB total): staged as 7 samples
  + full index, per the task (do not copy all 170 blindly).
- **Gameplay move clips** (1,905 in `move.mpc`): still on the ISO; only
  the index is in the repo.
- **CAW part meshes/textures**: still on the ISO; only the catalog is in
  the repo.
- **Cage / Hell in a Cell / Revenge `.pac` packages, props, weapons,
  placards**: never decoded; no geometry exists in the repos.
- **Wrestler textures (incl. the Triple H face)**: never extracted; the
  `.tex` files are on the ISO.
- **The ISO itself**: not on this VM, not on TeraBox; lives in another
  agent's local working copy. Not hunted, per the task.
