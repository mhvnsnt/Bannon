# WrestleMania XIX — WIRING SPEC (where each payload goes in Bannon)

Target branch: **`wwe2k-wireup`** (Bannon repo, `mhvnsnt/Bannon`).
Branch-tip state used here: move library 144 moves + 6 positions; local
sparse clone at `~/workspace/bannon-glb-copy/Bannon` is at 55ec872 (one
commit behind the tip — the tip adds Core Stunner, Piledriver, Tusk Driver,
Gore, Spear). All target paths below were confirmed to exist on the branch
by `git ls-tree` this lane.

**This lane staged only. Nothing was pushed, merged, or written into
Bannon.** The wiring lane does the single branch update.

## Summary: what wires cleanly vs what needs a decision

| Payload | Verdict |
|---|---|
| 70-bone skeleton (JSON + TS) | **WIRES CLEANLY** — data file drop-in |
| Move names (99 specials, deduped) | **WIRES WITH RENAMES** — 2 dupes excluded, 5 family overlaps flagged, 56 persona names need Mars's Bannon-canon renames |
| Move indexes (MPC + WPRM) | **REFERENCE ONLY** — no live consumer yet; stage as data for a future extraction lane |
| EMotName clip map + animation samples | **REFERENCE ONLY** — entrance/taunt/win library; Bannon's entrance system is QUEUED and YANM needs a retarget build |
| Arena OBJs + textures | **BLOCKED ON FACES** — point clouds, no faces; cannot render until faced (face-index extraction or Poisson reconstruction) |
| CAW parts catalog | **REFERENCE ONLY** — catalog, no part meshes (still on ISO) |
| Triple H attire (slot 000) | **BLOCKED** — triangulation broken (see conversion note); no GLB staged. Needs a re-triangulation lane + textures + rig. |
| Skeleton as a rig option | **DECISION** — Bannon's engine uses the Mixamo rig (`mixamorig*` bones); the XIX 70-bone rig is an alternative, not a drop-in replacement |

## 1. Skeleton → `src/data/wmxix-skeleton-70.ts` (+ JSON alongside)

| Staged file | Bannon target | Action |
|---|---|---|
| `skeleton/wmxix-skeleton-70.ts` | `src/data/wmxix-skeleton-70.ts` (new) | Copy as-is. Typed `WMXIX_SKELETON_70: WmxixBone[]`, validated by parsing. Follows the `src/data/*.ts` pattern (`numbered_roster.ts`, `arena_reskin.ts`). |
| `skeleton/wmxix-skeleton-70.json` | `assets/data/wmxix-skeleton-70.json` (new) or next to the TS | Copy as-is. Same data + `_meta` conventions block. |
| `skeleton/ycg-groups.json` | `assets/data/wmxix-ycg-groups.json` (new) | Copy as-is. The animation-rig reference for the YANM retarget. |
| `skeleton/SKELETON-NOTES.md` | `docs/WMXIX-SKELETON.md` (new) | Copy/adapt. |

**Wires cleanly.** No code changes needed to land the data. Using it as a
live rig is a separate decision (below).

**Decision — rig option, not a replacement:** Bannon's clips and engine use
the Mixamo bone set (`mixamorigHips`, `mixamorigSpine`, … — see
`assets/moves/clips/BOX_IDLE.json` and `tools/unirig/rename_bones.cjs`,
which renames rigs to the engine BONE_MAP). The XIX 70-bone skeleton is a
different hierarchy (Bip-named, with face bones and `_s` twist bones). It
lands as a **rig option / reference skeleton** — e.g. for the YANM retarget
target, or for a future XIX-rigged model — not as a swap-in for the engine
rig. If a future lane rigs a XIX model to this skeleton, it also needs a
bone-map entry (cf. `rename_bones.cjs`) before engine clips will drive it.

## 2. Moves → `assets/moves/bannon_move_library.json` (append, renamed)

| Staged file | Bannon target | Action |
|---|---|---|
| `moves/wmxix-specials-99.json` | `assets/moves/bannon_move_library.json` (append entries) | Add the 92 `new_candidate` entries ONLY, each with a Bannon-canon name (Mars's call for the 56 persona names). Each entry needs a `pos` (GRAPPLE_POSITIONS engine key) assigned by the wiring lane — the JSON carries `bannon_position` (the `_positions` slot), not the engine key. |
| `moves/WMXIX-MPC-INDEX.json` | `assets/moves/wmxix-mpc-index.json` (new, reference) | Copy as-is. No live consumer; the index for a future ISO extraction lane. |
| `moves/WMXIX-WPRM-DECODE.json` | `assets/moves/wmxix-wprm-decode.json` (new, reference) | Copy as-is. Move-definition DB reference. |
| `moves/emotname-clip-map.json` | `assets/moves/wmxix-emotname-map.json` (new, reference) | Copy as-is. Entrance/taunt/win index — NOT move-library entries. |
| `moves/wmxix-specials-99.md`, `moves/DEDUPE-NOTE.md` | `docs/WMXIX-MOVES.md` (new, or fold into the move-library `_note`) | Copy/adapt as the provenance record. |

**Do NOT add:** the 2 exact duplicates (`Spear`, `Full Nelson Slam` —
already in the library). **Decide first:** the 5 family overlaps (Dragon
Sleeper, Tombstone Pile Driver, Power Bomb, Brainbuster, Super Kick) —
each has a related Bannon entry; the wiring lane decides same-move vs
distinct-variant per the note in `DEDUPE-NOTE.md`.

**Schema reminder** (from the library's `_note`): entries are
`{name, pos, mode, from, style[], deliver, power, desc}`; `pos` must be a
real in-engine GRAPPLE_POSITIONS / DIVE_TYPES key routing through
`resolveGrapPos` into Bannon's physics. Names are proprietary (no
trademarks) — that is why the persona names need renames, not a copy-paste.

**Also note:** `assets/moves/roster_movesets.json` (`sets.TRIPLE_XXX` etc.)
assigns moves per character from the clip pool — the XIX specials have no
clips, so they cannot be assigned to any character's moveset until clips
exist (or until they route through physics-only entries, which is the
wiring lane's call per move).

## 3. Animations → reference only (no live consumer yet)

| Staged file | Bannon target | Action |
|---|---|---|
| `animations/samples/*.json` (7) | `assets/moves/wmxix-samples/` (new, reference) | Copy as-is. Decoded YANM — not Bannon clip format. |
| `animations/CLIP-INDEX.json` | `assets/moves/wmxix-clip-index.json` (new, reference) | Copy as-is. Full 170-clip index (canon IDs, SHAs, sizes). |
| `animations/yanm-track-joint-map.json` | `assets/moves/wmxix-yanm-track-joint-map.json` (new, reference) | Copy as-is. Retarget mapping evidence. |
| `animations/atr_all_events.json` | `assets/moves/wmxix-atr-events.json` (new, reference) | Copy as-is. Per-clip event records. |
| `animations/FORMAT.md` | `docs/WMXIX-YANM.md` (new) | Copy/adapt. |

**Why reference-only:** Bannon's clip format is
`{dur, keys: [{t, pose: {joint positions}, bones: {mixamorig*: {rx,ry,rz}}}]}`
(see `assets/moves/clips/BOX_IDLE.json`, 973 clips). YANM clips are hinge
tracks on the ycg rig — a different animal. Consuming them needs a retarget
build (YANM → ycg FK → Bannon Mixamo rig → Bannon clip JSON), following the
proven YANM→Tekken3 v2 pipeline as a template (see `FORMAT.md`). That build
is not this lane. **Do NOT copy YANM JSONs into `assets/moves/clips/`** —
the engine would not know what to do with them, and `clip_conventions.json`
classifies clips by measured composition.

**Also:** Bannon's entrance system is QUEUED (`docs/CREATION_SUITE.md` —
entrance hub tile present but "soon"; music live, motion/pyro timeline
editor pending). The XIX entrance/taunt/win clips' natural home is that
future entrance system, not the moveset editor.

## 4. Arenas → BLOCKED on faces (stage as data, do not wire as stages)

| Staged file | Bannon target | Action |
|---|---|---|
| `arenas/obj/*.obj` (40) | `assets/stages/wmxix/obj/` (new, reference) | Copy as-is. Point clouds — NOT playable stages. |
| `arenas/textures/*/*.png` (1,167) | `assets/stages/wmxix/textures/` (new, reference) | Copy as-is. Nothing to texture until faces exist. |
| `arenas/TEX-MANIFEST.txt`, `arenas/ARENA-MAP.md` | `assets/stages/wmxix/` + `docs/WMXIX-ARENAS.md` (new) | Copy/adapt. |

**Blocked:** 0 faces across all 40 OBJs. Bannon's arena creator
(`src/components/ArenaCustomizer.tsx`) and reskin pipeline
(`src/data/arena_reskin.ts`) work with arena settings + meshes; a point
cloud is neither. Unblockers, in order: (a) finish the face-index
extraction (one 20-byte record pattern cracked; more block variants
needed); (b) Blender Poisson reconstruction on the point clouds. Either
is a separate lane. The `ring.obj` (809 verts, 14 textures incl. the
verified apron banner) is the smallest, highest-value first facing target.

**Mapping needs Mars's call (two unconfirmed steps):**
`docs/ARENA_MAP_WWE.md` is explicit that every Bannon-arena ↔ WWE-arena row
is unconfirmed. The suggested slots (Fire ← RAW-scale, Cold ←
SmackDown-scale, Void ← WrestleMania-scale, Backyard ← ECW-style, God
Within ← Bannon-only) are suggestions, and the XIX side is itself only
"likely" (00 ≈ RAW, 01 ≈ SmackDown, 02 ≈ WrestleMania XIX per the WH doc).
Do not wire `00.obj` → Fire etc. as fact. When faces exist, the wiring
lane should present the mapping to Mars with both uncertainty layers
named. The reskin pipeline (`ReskinPlan` in `arena_reskin.ts`) is the
mechanism that turns a WWE arena into a Bannon arena (palette, logos,
names, trim) — it runs after the asset lands, not before.

**Also note:** `ARENA_MAP_WWE.md` says the WWE arena assets were expected
from the Steam downloads on the Oracle VM (2K games). The XIX point clouds
are a different source — older, lower-poly, GameCube-era. They are a
supplement to, not a replacement for, the 2K arena pull.

## 5. CAW parts → reference only (catalog, no meshes)

| Staged file | Bannon target | Action |
|---|---|---|
| `caw-parts/files.tsv`, `caw-parts/CATALOG.md` | `assets/creation/wmxix-caw-catalog.tsv` + doc (new, reference) | Copy as-is. |
| `caw-parts/mat-legends-caw.json` | `assets/creation/wmxix-caw-index.json` (new, reference) | Copy as-is. By-category index. |
| `caw-parts/CAW-NOTE.md` | `docs/WMXIX-CAW.md` (new) | Copy/adapt. |

**Reference-only:** no part meshes exist in the repos (1,199 meshes +
1,470 textures still on the ISO). Bannon's creation suite screens
(`src/components/wwe2k/BodyPartsScreen.tsx`, `UpperBodyScreen.tsx`,
`LowerBodyScreen.tsx`, `AttireScreen.tsx`) work with GLB models and DNA
payloads — there is nothing here to point them at yet. The catalog's value
today is the part taxonomy (10 categories × Man/Woman × styles) for the
part browser, and the scope reference for a future ISO extraction lane.

## 6. Triple H attire → BLOCKED (do not wire as an attire)

| Staged file | Bannon target | Action |
|---|---|---|
| `triple-h-attire/*` | **NONE yet** | Do NOT copy into `assets/models/` or `assets/models/dropins/` as a playable attire. |

**Blocked:** the faced assembly's triangulation is broken (227/580 faces
have a max edge ≥ 0.2 m; renders show giant slivers, not a humanoid —
see `triple-h-attire/CONVERSION-NOTE.md` and the `*-PROBLEM.png` renders).
No GLB was staged. No textures/UVs exist (wrestler `.tex` never
extracted). No detail verts (1,254: head details, fingers). No rig.

**When it is fixed,** the path is Bannon's standard drop-in flow
(`docs/CREATION_SUITE.md`, `assets/models/dropins/README.md`):
fixed mesh → GLB → `assets/models/dropins/TRIPLE_XXX_wmxix.glb` →
`HF_TOKEN=… python3 tools/unirig/batch_rerig.py --dropins` (needs GPU,
hosted UniRig space) → `assets/models/TRIPLE_XXX_wmxix_rigged.glb` →
gate with `tools/model_diag/skinqa.cjs` → attach to TRIPLE_XXX in the
Creation Suite (MODEL_LIBRARY in `index.html`) as an attire alongside
the existing `TRIPLE_XXX.glb` / `_suit` / `_tights` / `_trunks`.
Note TRIPLE_XXX is not in either `roster.json` (32 entries) — it lives
in `assets/moves/roster_movesets.json` (`sets.TRIPLE_XXX`) and
`assets/models/CANON_MODELS.md` (rivalry mention); the wiring lane should
check how attires attach for a character outside the roster files.

## 7. What the wiring lane must NOT do

- **Do not name any slot other than 000.** The 125 other XIX slots stay
  UNNAMED. No identity may be invented for any slot; matching more needs
  Mars's eyes on face textures.
- **Do not copy YANM JSONs into `assets/moves/clips/`** (wrong format —
  see §3).
- **Do not add the 2 duplicate move names** (`Spear`, `Full Nelson
  Slam`) to the move library.
- **Do not wire arena OBJs as playable stages** until they have faces.
- **Do not wire the Triple H mesh as an attire** until it is
  re-triangulated (see §6).
- **Do not present any arena mapping as decided** — both layers (XIX
  number → WWE show, WWE show → Bannon arena) need Mars's call.
- **Do not import WH's `WMXIX-MOVES.json`** as move data — its 169
  "grapple" entries are mislabeled entrance/taunt/win clips (WH already
  corrected this with provenance notes; this lane deliberately did not
  stage that file).
