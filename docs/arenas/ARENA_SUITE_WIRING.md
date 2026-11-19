# Arena suite wiring plan — how the 2K creation-suite concepts map to Bannon

Written 2026-11-19 by Lane G (arena suite). This is the plan for wiring
the 2K arena/ring creation suite into Bannon the way the 2K menus were
wired (K2 UI kit on `wwe2k-wireup`). The scaffold that goes with this
plan is in push 2 of this lane: the arena-part DataTable
(`unreal/Content/Bannon/Data/DT_BannonArenaParts_2K.json`), the web
part catalog (`src/data/arena_parts_2k.ts`), and the web→UE bridge
(`src/data/arena_spec_bridge.ts`).

## 0. The one-sentence version

Bannon already has all three layers the 2K suite needs — the Unreal
data model (PR #102), the web creator (K2 ArenaCustomizer), and the
reskin pipeline (WWE asset → Bannon arena). Wiring the 2K suite in
means: (1) filling the part catalogs with the real 2K part ids when
the Steam downloads land, (2) adding the 2K fields the web creator is
still missing, (3) bridging web saves to UE definitions, and (4) never
letting a WWE look reach the player without a reskin.

## 1. The map: 2K category → Bannon system

| 2K CAA category | Bannon UE (`FBannonArenaSpec`) | Bannon web (ArenaCustomizer tab) | Status |
|---|---|---|---|
| Venue | `venue` (`FBannonVenueSlot`) | Venue Features (toggles only — no shell size/capacity) | UE done; web partial (G8) |
| Crowd | `crowd` (`FBannonCrowdSlot`) | — (no crowd tab) | UE done; web missing (G8) |
| Movie | `FBannonArenaPart.Movie` + `Led` mode | — (movies live in EntranceEditor, not the arena creator) | UE done; web split across editors |
| Arena Lighting | `lighting` (`FBannonLightingSlot`) + Lane A `ABannonArenaLightingRig` | Lighting tab (rig style, colour, intensity) | UE done (two systems — see §5); web partial |
| Arena Props | `props[]` (`FBannonPropPlacement`, max 128) | Stage tab (20 stage parts, stage-only) | UE done; web partial (20 vs 128, stage-only) |
| Stage | `stage` + `titantron` + `miniTrons` | Stage tab + Visuals tab (tron scale, side trons) | Both done at Bannon depth; 2K part ids pending |
| Ring | `ring` (`FBannonRingSlot`) | Ring tab (mat, rope colour, apron, post LEDs) | UE done; web partial (one rope colour, no size/shape/type — G8) |
| Ring Side | `ringside` (`FBannonRingsideSlot`) | Tables tab + Barricades tab | Both done at Bannon depth; LED barricade is 2K26 content (Steam-gated) |
| Ribbons / signage | `signage` (`FBannonSignageSlot`) | — (apron skirt text only, via branding) | UE done; web missing |
| Templates | 26 JSONs in `unreal/Content/Data/Arenas/` | Templates tab (6 templates) | Both done; the 26 UE arenas are not yet offered as web templates |
| Reskin | — (UE has no reskin step yet) | Reskin tab + `src/data/arena_reskin.ts` | Web done; UE needs the equivalent (see §4) |

## 2. Web side — what to add to the creator (no Steam files needed)

The ArenaCustomizer on `wwe2k-wireup` is the arena creator. Do NOT
build a second one. The gaps below are additive fields + tabs on the
existing component, specified here so the follow-up pass (or the
integration lane) can add them without re-researching. The exact
types + defaults ship in this lane's scaffold:
`src/data/arena_parts_2k.ts` (part catalog) and the
`ArenaSuite2KFields` interface in `src/data/arena_spec_bridge.ts`.

### 2.1 Ring tab — per-side × per-tier ropes, ring size/shape/type

- **Rope colours:** replace the single `ropeColor` with
  `ropeColorBySide` (Stage / Hardcam / Announce / Crowd) and
  `ropeColorByTier` (bottom / middle / top), mirroring
  `FBannonRingSlot`. Keep `ropeColor` as the fallback: when a side or
  tier has no colour set, it uses `ropeColor` (old saves keep working).
- **Ring size:** `insideRopesCm` — 20ft (609.6), 18ft (548.6), 16ft
  (487.7), with mat height following (40in / 36in / 30in). The web
  build today uses one 7.0 x 5.0 m ring for every arena; the size
  picker is new.
- **Ring shape:** FourSided / SixSided / Octagon / None (octagon =
  30ft cage, fence height 175.3 cm).
- **Rope type:** TapedRope / SteelCable / BarbedWire / Fence / None
  (2K does not have this — Bannon-only, canon needs steel cable for
  The Pit). **Rope diameter:** 2.5–3.8 cm.
- **Turnbuckle pads:** colour per tier + single-corner-pad toggle.
- **Steel steps** and **LED apron** toggles (the LED apron takes a
  movie/LED mode like the tron).
- **Mat logo slot:** the mat already takes a colour/texture; add the
  logo image slot (1024x1024 in Bannon's JSONs).

### 2.2 New Crowd tab

Density slider, seating tiers, first-row distance, shirt palette
(the 12-colour palette from the UE JSONs), sign frequency, phone-light
frequency, chair back/seat image pickers, crowd weapons list, standing
room toggle. Mirrors `FBannonCrowdSlot` field for field.

### 2.3 Stage tab — movie / LED options per screen

Each screen (titantron, mini-trons, walls, header) gets the 2K LED
mode picker: Off / Show Movie / Always Custom / Entrance Custom /
Superstar. The movie picker reuses the EntranceEditor's movie lists
(`BUILTIN_MOVIES` + Video Creator plans + image groups). This closes
the loop between the arena creator and the entrance editor.

### 2.4 Props — 20 stage parts → 128 prop points

Raise the stage-part cap from 20 to 128 and allow placement anywhere
except the ramp, the ring, and most of ringside (the 2K rule). The
prop catalog is the KayKit arena-props set (already in-repo) +
MDickie props + (later) 2K props from the downloads. Each placement
records mesh/GLB source, position, yaw, scale, physics flag —
mirroring `FBannonPropPlacement`.

### 2.5 Venue tab — shell size + capacity

Add the venue shell picker (the 12 `EBannonVenueSize` classes) with
capacity + floor/ceiling readouts, next to the existing feature
toggles. The 6 venue-shell JSONs (`venues/*.json`) are the data.

### 2.6 Templates — offer the 26 UE arenas

The Templates tab has 6 templates today. Add the 26
`UBannonArenaDefinition` arenas as starting templates (read the JSONs,
present name + screenshot from `docs/arenas/img/`). This is the
cheapest high-value wiring in the plan: the data already exists.

### 2.7 Save shape — keep `customArena`, add the list

`customArena` (single object) stays the live arena. The 2K extension
fields ride on the same object as optional fields, so old saves load
(the same "original fields unchanged, everything new optional" rule
the ArenaCustomizer already follows). A saved-arenas list
(`bannon_arena_v1`, same shape as the other creators) is follow-up
work — Community Creations already lists the single arena.

## 3. UE side — what to add (no Steam files needed)

### 3.1 The part DataTable (this lane, push 2)

`unreal/Content/Bannon/Data/DT_BannonArenaParts_2K.json` — one row per
known 2K arena part slot, in the same shape as Lane A's
`DT_BannonCreationParts_2K19.json` (`FBannonCreationPartRow`):
ItemID, DisplayName, Category, Gender (Any), SourceGame, SourcePartId,
SourcePath, PartMesh, Format, FileSizeBytes, bAllowsLayering,
MaxLayerCount, MaterialVariants, SlotTags, DecodeStatus, TextureCount,
PartDataFiles.

Rows fall into three evidence bands (recorded per row in `SlotTags`
and the doc header):
- **Layout-known:** the pac path is confirmed by modding docs
  (`pac/arena/entrance/arentrance#####.pac`, `stadium/arstadium#####.pac`,
  `barricade/`, `apron/`, `trons/`, `minitrons/`, `walls/`,
  `headers/`, `floors/`, `misc objects/`, `pac/prop/`,
  `pac/audio/assetconv_p30.pac`, `movies/titantron/`).
  `DecodeStatus: "Cataloged"`.
- **Part-known, path-unverified:** the part type is confirmed but its
  subfolder is not (ring ropes/posts/mats/fences/seats/steps/pads).
  `DecodeStatus: "Cataloged"`, `SourcePath` left as the parent
  `pac/arena/` with a note — no invented subfolder.
- **CAK targets:** 2K25/2K26 rows carry the CAK file as the source
  (`bakedfileXX.cak`, inner path TBD at listing time).
  `DecodeStatus: "Cataloged"`.

When the downloads land, the extraction lane updates the rows:
`DecodeStatus` → `Decoded`/`Converted`, `PartMesh` → the converted
GLB/uasset path, `TextureCount` → the real count, `FileSizeBytes` →
the real size. No row is ever deleted for being unconfirmed — it is
updated.

### 3.2 Proposed additive fields (NOT implemented in this lane)

Two gaps between the 2K suite and `FBannonArenaSpec`, recorded here
for the integration pass. Both are additive (new optional fields —
existing JSONs keep validating, because the validator rejects unknown
keys in JSON, not missing ones):

1. **Per-post LED:** `FBannonRingSlot` has one `PostLed` part; 2K25
   1.07 edits each inner LED post individually, and Lane A's asset
   already carries 4 per-post colours. Proposed:
   `TArray<FString> PostLedColorByPost` (4 entries, post order) on
   `FBannonRingSlot`, with the single `PostLed` part as the fallback.
2. **Per-tier turnbuckle pads:** `FBannonRingSlot` has one
   `TurnbucklePads` part; 2K colours pads by tier. Proposed:
   `TArray<FString> PadColorByTier` (bottom..top) on
   `FBannonRingSlot`.

Why not implemented here: `BannonArenaDefinition.h` is PR #102's file
and the integration merge already has a known conflict on the arena
headers (Lane A's `BannonArenaAsset.h`). Header surgery on a third
branch would add a third side to that merge. The wiring doc records
the exact fields; the integration pass applies them once, against the
merged tree.

### 3.3 Reskin on the UE side

The web reskin pipeline (`src/data/arena_reskin.ts`) has no UE
equivalent yet. The UE version is a data-only step, not code: a
reskinned arena is a new `UBannonArenaDefinition` JSON whose
`branding` block carries the Bannon palette/label/tagline and whose
part images point at Bannon sources. The rule is the same as the web:
**nothing ships looking like WWE** — a 2K mesh drops into an
`FBannonArenaPart` slot only inside a Bannon-branded definition.
The `SourceJson` + `legacyWeb` fields record the provenance. A
`ReskinPlan`-equivalent struct (source slot → target + swaps) is
follow-up work for the UE pass, not this lane.

### 3.4 What NOT to change

- `BannonArenaDefinition.h` / `.cpp` — PR #102's files; the
  integration pass owns any change (see §3.2).
- `BannonArenaAsset.h` — Lane A owns the extension; the integration
  merge reconciles it with #102 (see §5).
- `BannonArena.h` (BannonCore) — the rope-physics owner; the builder
  already writes ring extents into it by reflection.
- The 26 arena JSONs — generated by `tools/arenas/export_web_arenas.cjs`
  from the web build; hand-editing them breaks the `--check` gate.
  New arenas from 2K content get new JSONs, never edits to these.
- `ArenaCustomizer.tsx` on this branch — this lane branches from main,
  where the old 9-field customizer lives. The K2 customizer is on
  `wwe2k-wireup`; the §2 changes land on it after the integration
  merge, not here.

## 4. The bridge — web save → UE definition (this lane, push 2)

`src/data/arena_spec_bridge.ts` is pure TypeScript (no React, no
imports from the creator components — it works on main today and
against the `wwe2k-wireup` ArenaCustomizer after the merge, because
it takes structural types):

- `ArenaSuite2KFields` — the §2 extension fields as one optional
  interface (ropes by side/tier, ring size/shape/type, pads by tier,
  crowd, movies, props, venue shell).
- `DEFAULT_2K_FIELDS` — Bannon's defaults (20ft ring, taped rope,
  Fire-theme colours).
- `arenaSettingsToSpec(settings, fields, meta)` — builds an
  `FBannonArenaSpec`-shaped JSON object (schemaVersion 1) from a web
  arena save. Field mapping is 1:1 with `buc.json` (verified against
  the real JSON in this run): venue → `venue`, stage → `stage`,
  tron → `titantron`, mini-trons → `miniTrons`, ramp → `ramp`, ring
  → `ring`, tables/barricade → `ringside`, lighting → `lighting`,
  crowd → `crowd`, signage → `signage`, stage parts → `props[]`,
  branding → `branding`, reskin plan → `canon.notes` + `legacyWeb`.
- `validateArenaSpec(spec)` — the web mirror of
  `UBannonArenaDefinition::Validate()`: ring 14–20ft, ropes ascending,
  barricade clearance ≥ 6ft, barricade ≥ 42in, props ≤ 128. Returns
  human-readable warnings, same rules as the UE side.
- `CANVAS_SIZES` — the §2 image canvas table, exported for the image
  pickers.

The bridge output is a JSON object the UE side can save with
`UBannonArenaJsonLibrary::SaveArenaFile` (or drop into
`unreal/Content/Data/Arenas/` and validate with
`tools/arenas/validate_arena_json.cjs`). It is deliberately NOT a
React component: the creator UI calls it on export, and the UE
import path reads its output.

## 5. Merge notes for the integration pass

1. **Base:** this branch (`muse/owner-arena-suite`) is off main
   `55758c12`. It adds only new files (4 docs, 1 DataTable JSON,
   2 TS data modules) — no edits to existing files, no deletions.
2. **Lane A conflict (known):** Lane A's `BannonArenaAsset.h`
   vs PR #102's arena system. Keep both sides: the definition system
   owns arena data; Lane A's rig fields (per-post LED, light list,
   pyro points, crowd lighting, `bUseLumen`) merge into the asset.
   This lane adds no third side.
3. **`wwe2k-wireup` merge:** the K2 kit + expanded ArenaCustomizer +
   reskin module + WMXIX/Urban Reign stages arrive with that branch.
   This lane's TS modules (`src/data/arena_parts_2k.ts`,
   `src/data/arena_spec_bridge.ts`) are dependency-free and slot in
   beside `src/data/arena_reskin.ts` with no conflicts. The §2
   creator changes are specified here, not implemented — they land
   on the merged ArenaCustomizer.
4. **Docs:** `docs/arenas/` gains 4 files; `ARENA_CATALOG.md` and
   `ARENA_CREATOR_DESIGN.md` are untouched. `docs/CREATORS_2K.md`
   (on `wwe2k-wireup`) has one stale line (the K2 arena rebuild is
   described as follow-up work — it already exists); fix it in the
   integration pass.
5. **Validation after merge:** run
   `node tools/arenas/validate_arena_json.cjs` (26 arenas must still
   pass) and `node tools/arenas/export_web_arenas.cjs --check`
   (committed JSON must still match the web build). Neither is
   affected by this lane (no JSON edits), but the merge itself must
   not break them.
