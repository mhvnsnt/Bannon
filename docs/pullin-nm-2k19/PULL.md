# PULL — No Mercy + WWE 2K19 + WrestleMania XIX creation/motion data

**Lane:** G (pull-nm-2k19), Phase 2 pull-in. **Date:** 2026-11-21/22.
**Branch:** `muse/pull-nm-2k19` vs `muse/web-upgrade`.
**Sources (pinned):** western-heart @ `9c3461db` (main, 2026-11-21),
wwe-wrestler-models @ `2d655bd` (main), wrestlemania-xix-mod @ `3680970`
(main). All fetches via the GitHub API (contents endpoint); no clones.

## What this lane pulled (verified absent from web-upgrade first)

Every item below was checked against `muse/web-upgrade` before pulling —
Bannon already held much of this material from the M3/M4 lanes, and this
lane pulls ONLY the gaps (see "Deliberately NOT pulled").

### Creation / CAW — the core deliverable

| What | Size | Lands at |
|---|---|---|
| NM CAW menu options (243, 15 cats) + name table (50) | 42 KB | `assets/creation/nm-caw-categories.json`, `nm-caw-name-table.json` |
| NM default-costume recipes (260, 65 slots) | 235 KB | `assets/creation/nm-default-costumes.json` |
| 2K19 CAW part data: 5× CNPC + 5× CNCT | 160 KB | `assets/creation/2k19/ch/<ch>/<hash>/` |
| 2K19 CNCT texture-slot tables (parsed, 110 unique slots) | 16 KB | `assets/creation/2k19-cnct-slots.json` |
| WMXIX wrestler OBJs (126) + extraction manifest | 2.12 MB | `assets/models/wmxix/wrestlers/` |
| **Unified supplemental CAW catalog (3,043 parts)** | 1.69 MB | `assets/creation/nm-2k19-caw-parts.json` |
| **Supplemental slot map (32 categories)** | 5 KB | `assets/creation/nm-2k19-slots.json` |

The catalog is in the CUSTOMIZE catalog shape (`{parts:[{cat, cas_id,
name, ...}]}`) so the provider brick merges it into
`BANNON_CUSTOMIZE.catalog`. `cas_id` values are namespaced
(`nm_`/`wmxix_`/`k19_`) with `cas_id_verified:false` — they are NOT 2K26
SDB ids. Every part carries `geometry_status`; NO pulled part is
directly appliable by `setPart` today (unrigged OBJs / undecoded YMG /
texture names) and the provider `apply()` says so per part.

### Moves / motion — indexes + raw sources not yet in Bannon

| What | Size | Lands at |
|---|---|---|
| NM raw moves data: moves, moves-enriched (1,682), move-damage (2,136), reversals | 4.24 MB | `assets/moves/nm/` |
| **NM full-bank clips manifest (5,787 clips, 545 converted)** | 3.16 MB | `assets/moves/nm/clips-manifest.json` |
| NM animation format + move→anim map docs | 30 KB | `assets/moves/nm/FORMAT.md`, `MOVE-ANIM-MAP.md` |
| WMXIX testbed: 70-bone skeleton + 5 anims (idle/grapple/kick/punch/walk) | 790 KB | `assets/moves/wmxix-samples/testbed/` |
| WMXIX provisional move registry (169 moves) | 274 KB | `assets/moves/wmxix/ringmotion-moves-provisional.json` |
| **2K19 motion manifest (1,000 .bins, 127 empty, all sha256'd)** | 520 KB | `assets/moves/2k19/motion-manifest.json` |
| 2K19 provenance (FILES-SHA256, PULL, README, batch1) | 200 KB | `assets/moves/2k19/` |

The NM manifest joins the WH bank manifest + `moves-enriched.json`
(move names per clip) + Bannon's own `batch-manifest.json` (499 M3
converted) + `already-wired.json` (46 sibling clips): 545 converted,
5,242 unconverted. Converted clips play from their Bannon JSON files
today; unconverted ones resolve to WH source file + blob SHA.

### Tools — `tools/nm-2k19/` (~250 KB code + docs)

- **2K19 toolchain** (`wwe/`): PAC unpack, YOBJ→glTF, YANM parser,
  catalog tool, YOBJ-YANM doc. **Coordination note:** Bannon's existing
  2K pipes are 2K26 CAK/AnimIT — a different format family. This Yuke's
  PAC/YOBJ/YANM toolchain is complementary, not a second 2K pipeline.
- **Converters** (`converters/`): No Mercy parts, NM catalog builder,
  WMXIX YMG, generic CAW.
- **No Mercy** (`no-mercy/`): CAW parser, anim/model extractors,
  AKI→Tekken3 converter + v1/v2 maps, LZSS.
- **WMXIX** (`wmxix/`, `wmxix-assembly/`, `wmxix-teardown/`,
  `yanm-research/`): wrestler extractor, FST reader, Yuke's format lib,
  assembler v1+v2, bonemap builder, YANM→Tekken3, YOBJ decode core.
- **This lane's builders** (`build_*.py`) + **harness** (`harness.cjs`,
  68 checks, all passing).

### Wiring — bricks

| Brick | What it does |
|---|---|
| `tools/bricks-2k26/BANNON_CUSTOMIZE_NM_2K19.html` | Merges the supplemental catalog (3,043 parts) + slot map (32 cats) into `BANNON_CUSTOMIZE` (append-only, dedupe by cas_id, never overwrites 2K26 data); registers `parts` + `hair` providers per the v1.1.0 contract; standalone data API works without the engine. Honest no-op when the engine isn't landed. |
| `tools/bricks-2k26/BANNON_CLIPS_NM_2K19.html` | Move-library lookup mirroring `BANNON_CLIPS2K26`: NM bank (5,787), WMXIX ringmotion (170) + gameplay (1,905, lazy), 2K19 motions (1,000). `loadClipAnim` serves converted NM Bannon JSONs + 11 loadable WMXIX samples; everything else returns the specific reason (`not-converted`, `referenced-not-copied`, `yanm-keyframes-pending`). `toBannonClip` passes converted NM clips through (already Bannon schema) and returns `retarget-pending` for WMXIX YANM. |

Both bricks are appended to `BANNON_v150.html` + `BANNON_v150.src.html`
(the #257/#268 pattern). Both have kill switches
(`BANNON_CUSTOMIZE_NM_2K19_ENABLED` / `BANNON_CLIPS_NM_2K19_ENABLED`)
and never throw (every op returns `{ok, reason}`).

## Deliberately NOT pulled (already in Bannon, or repo convention)

- **NM mesh pool OBJs** — indexed at `assets/creation/nomercy-mesh-pool-index.json`
  (3,570 entries), meshes referenced from wwe-wrestler-models. Not copied.
- **WMXIX CAW file catalog** — `assets/creation/wmxix-caw-catalog.tsv` is
  byte-identical to the WH source. Referenced, not copied.
- **NM moves universe + 545 converted clips** — M3 lane
  (`assets/moves/no-mercy/`: assignments, verified map, roster, clips).
  This lane adds the raw sources + full-bank manifest, not the clips.
- **WMXIX motion indexes + decodes** — already in Bannon
  (`wmxix-clip-index.json`, `wmxix-atr-events.json`, `wmxix-mpc-index.json`,
  `wmxix-wprm-decode.json`, `wmxix/clips.json` 1,905-clip registry,
  `wmxix-samples/`, specials-99, emotname map, yanm track-joint map).
- **WMXIX 170 ringmotion clip JSONs (33 MB)** — deliberately NOT copied.
  The M4 lane's convention is reference-not-copy (the WH branch stays the
  single source of truth for the animation bytes). This lane follows it.
- **2K19 motion .bins (22.4 MB) + edit DDS textures (597) + body/head/
  hair/fullbody .bins** — opaque blobs Bannon cannot use yet (YANM
  keyframes undecoded; textures unmapped). Indexed, not copied.
- **2K19 ch/ YOBJ models (66 MB)** — hash-named, unidentified wrestlers;
  Bannon's 2K model pipes already cover identified models.
- **NM recomp source tree (C, 1.3 MB), NM arenas, NM textures/sound** —
  out of scope for a creation/motion lane (native/arena/presentation
  lanes own those). Noted as follow-ups below.
- **WH `moveset-library` wrestling bank / T3 bank, owner motion bank** —
  other lanes' scope (F moves+retarget owns the motion-bank pulls).

## The execution-risk flag (NM .npy pack — HELD)

A bulk binary fetch of the 5,787 NM `.npy` clips via
`raw.githubusercontent.com` drew an execution-risk flag (2026-11-21).
The lane did **not** push past it: no `.npy` file was fetched, loaded,
or copied. Consequences, all handled honestly:

- `assets/moves/nm/clips.pack` does **not** ship in this PR.
  `clips-manifest.json` carries `pack_status: 'pending'` and per-clip
  WH source file + blob SHA, so the follow-up loses nothing.
- `tools/nm-2k19/build_nm_clip_pack.py` is the resumable pack builder
  (API fetch, `allow_pickle=False` verification, 25 MB piece rule).
  Note: the API path needs 5,787 requests — over the 5,000/hr REST
  limit, so it must run in two sessions an hour apart, or after the
  flag clears.
- The clips that matter most for play are unaffected: the 545 converted
  Bannon JSONs play today, and follow-up conversion batches use the
  existing converter + assignments file (M3's process), not the pack.

## Follow-ups (not this lane)

1. **NM clip pack** (above) — needs the flag cleared + two API sessions.
2. **NM conversion batches 2+** — 5,242 unconverted clips, from
   `no-mercy-move-assignments.json` + `tools/aki/aki_to_bannon.py`
   (M3's documented process; extend `batch-manifest.json`).
3. **YANM keyframe decode** — the owed step for 2K19 motion (873
   non-empty .bins) and WMXIX retarget. Build plan in
   `tools/nm-2k19/wwe/YOBJ-YANM.md`.
4. **Geometry conversions** — NM/WMXIX OBJ→GLB + rig (makes the CAW
   catalog appliable); WMXIX YMG decode (`convert_wmxix_ymg.py`);
   2K19 YOBJ→glTF for the edit body/head/hair .bins.
5. **CNPC decode** — the 2K19 part-parameter tables (24,016 B each).
6. **NM arenas + recomp** — the 17 arena assemblies + converter live in
   WH (`teardown/wwf-no-mercy/arenas/`, `tools/stage-arena-pull/`); the
   recomp C tree is reference for a native lane.
7. **WMXIX move identification (W7)** — Dolphin observation to name the
   1,905 gameplay clips + 170 ringmotion clips (provisional labels only
   today). When W7 lands, the registries take the identifications as
   updates (M4's documented seam).

## Verification

- Harness: `node tools/nm-2k19/harness.cjs` — **68/68 checks pass**
  (engine-absent no-op, engine-present merge + providers, kill switches,
  clip lookup across all three banks, seam behavior).
- Catalog counts cross-checked against sources: 243 NM options (15 cats),
  2,690 WMXIX rows, 110 CNCT slots, 5,787 NM clips (545 converted =
  499 M3 + 46 sibling, matching the M3 README exactly), 1,000 2K19
  motions (127 empty), 170 WMXIX ringmotion, 1,905 gameplay.
- Gitleaks scan of the payload: clean (see PR).
- Every blob verified on origin after push (see PR).
