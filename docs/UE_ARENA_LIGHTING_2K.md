# UE arena lighting + CAW data — the look of the show (Lane A)

How an arena is lit and how Create-a-Wrestler parts land in the UE5.8
build: the lighting rig actor, the Lumen baseline and the mobile tiers,
the post-process baseline, and the CAW part/body data. Plain language
throughout — Mars reads these files.

Sources: the 2K teardown
(`research_notes/wwe2k-moveset-ui-teardown-2026-11-18/report.md` — 2K26's
layer limits, head/body 40, each attire 60); the XIX CAW catalog and the
2K19 inventory (already in the repo as DataTable JSON from push 1);
`BANNON_UNREAL_VERSION_MIGRATION_DECISION.md` (UE5.8, mobile-first).

## 1. The arena asset (`UBannonArenaAsset`, BannonEngine)

The original fields (ArenaID, BarricadeMesh, RampMesh, TronMaterial)
are untouched. New fields:

- **Tron material per surface** — stage, ramp, apron, barricade. Each
  falls back to the shared TronMaterial when empty.
- **Ring-post LED colors** — one color per post, four entries, in post
  order. The rig applies them as a dynamic material's `LEDColor`
  parameter.
- **Lights** — the rig's light list (`FArenaLight`: name, position,
  rotation, color, intensity in candela, spotlight or point, cone angle,
  shadows on/off).
- **Pyro cue points** — named positions the pyro system aims at
  (`FArenaPyroPoint`: cue name, position, turnbuckle or not).
- **Crowd lighting** — how bright the house lights on the crowd are,
  and the ambient wash color (cool blue by default — the arena at night).
- **`bUseLumen`** — the intent for this arena (Win64 baseline on). The
  actual switch is a project setting, not a per-actor one — see §3.

## 2. The lighting rig (`ABannonArenaLightingRig`, BannonCore)

Place one in the level, give it the arena asset, and it builds the rig
at BeginPlay: one real light component per asset light, and a
scene-component marker at every pyro cue point (the pyro system asks
the rig for a marker by cue name with `GetPyroPoint`).

The rig does **not** own the stage/ramp/apron/barricade meshes — the
level does. The level BP calls `ApplyTronMaterials` with its four mesh
components, and `ApplyRingPostLEDs` with its four ring-post meshes.
`BuildRig` is safe to call again after swapping the asset (old
components are destroyed first).

**Mobile tier.** The GameMode sets `bMobileTier` from the device
profile. When it is on, the rig turns off every shadow except the key
light's and caps the rig at `MaxMobileLights` (4 by default — the rest
go dark). That is the whole mobile lighting change at the actor level;
the Lumen switch is project-wide (§3).

## 3. Lumen baseline + mobile tiers (project settings)

Lumen is the Win64 baseline: global illumination and reflections on,
hardware ray tracing off (software tracing — the arenas are big, mostly
static rooms, and software tracing is enough for the bounce light off
the ring and the crowd).

On the mobile tier Lumen is off entirely (no mobile GPU runs it well
enough for a 60 fps wrestling game) and the look leans on the baked
ambient wash + the emissive tron materials + the rig's capped lights.
The switch lives in the project settings, NOT in code — the ini
snippet below is documentation only; do not paste it into a fresh
`DefaultEngine.ini` from scratch (the repo's ini already exists and
carries the Chaos substepping, Android SDK and Vulkan settings).

```ini
; Win64 baseline (DefaultEngine.ini, [/Script/Engine.RendererSettings])
r.DynamicGlobalIlluminationMethod=1   ; Lumen GI
r.ReflectionMethod=2                  ; Lumen reflections
r.Lumen.HardwareRayTracing=0          ; software tracing

; Mobile tier (DefaultDeviceProfiles.ini, Android/iOS profiles)
r.DynamicGlobalIlluminationMethod=0   ; Lumen off
r.ReflectionMethod=0                  ; reflections off (SSR is too costly too)
r.Mobile.ShadingPath=1                ; deferred on mobile where supported
```

The asset's `bUseLumen` is the per-arena intent; the device profile is
what actually enforces it. If the two disagree, the device profile wins
(the rig cannot turn Lumen on for one arena).

## 4. Post-process baseline

One post-process volume over the arena, with the broadcast look:

- **Tonemapper:** ACES filmic (UE default — the punchy TV look).
- **Bloom:** on, threshold ~1.0, so only the pyro, the trons and the
  LED posts bloom — not the ring canvas.
- **Vignette:** light (0.25) — the TV frame, not a tunnel.
- **Exposure:** auto-exposure off for matches (a fixed exposure keeps
  the ring bright and the crowd dark); the min/max brightness is set
  per arena in the volume.
- **Color grading:** slight warm lift on the ring, cool shadows in the
  crowd — the arena-at-night look the ambient wash starts.

Mobile tier: bloom off or threshold raised (bloom is the most
expensive post effect on a phone GPU), vignette kept (it is nearly
free), anti-aliasing FXAA instead of TSR.

## 5. CAW data (`BannonCreationData.h`, BannonEngine)

**Part rows** (`FBannonCreationPartRow`) match the pushed DataTable
JSONs field for field: ItemID, DisplayName, Category, Gender,
SourceGame, SourcePartId, SourcePath, PartMesh, Format, FileSizeBytes,
bAllowsLayering, MaxLayerCount, MaterialVariants, SlotTags,
DecodeStatus, TextureCount, PartDataFiles. Category / SourceGame /
Format stay names and strings on purpose — new games add new
categories without a code change. Gender (Any/Man/Woman) and
DecodeStatus (Cataloged/Undecoded/Decoded/Converted/Failed) are closed
sets, so they are enums.

What the tables actually hold today: the XIX table has 1,200 rows
(670 Man, 530 Woman), of which **202 are DUMY placeholders** — empty
slots in the catalog, not real meshes. The 2K19 table has 45 rows, all
Undecoded (the CNPC/CNCT part data is not decoded yet — that is the
PAC toolchain lane's work, not this lane's).

**Body templates** (`FBannonBodyTemplateRow`,
`DT_BannonBodyTemplates.json`): six presets — Lean, Athletic, Muscular,
Heavy, Super Heavy, Cruiser. Every slider is 0..1 with 0.5 as the
average build; the editor shows the same 0..1 sliders 2K26 shows, and
the character BP maps them onto the skeleton's bone scales. The preset
values are Bannon's own defaults, tuned by eye, not copied from any
game's data. Two-tone hair (2K26's option) is on the row as a flag plus
two hex colors.

**The part asset** (`UCreationPartAsset`) gained the 2K fields
(Category, SourceGame, SourcePartId, Gender, MaterialVariants,
SlotTags, DecodeStatus, DisplayName, SourcePath, Format) and a
`FillFromRow` that mirrors a DataTable row into the asset. The
original fields are untouched. Layer defaults follow 2K26: head/body
parts 40, each attire part 60 (`BannonCreation::HeadBodyMaxLayers` /
`AttireMaxLayers`).

## Verification state

`STRUCTURALLY_VERIFIED`. The row struct was checked field-by-field
against the pushed JSONs (XIX rows lack TextureCount/PartDataFiles —
the struct defaults cover them); the body templates were validated
(all sliders 0..1); the rig follows standard UE component creation
(NewObject + AttachToComponent + RegisterComponent). Nothing has been
compiled and no arena has been lit — the first UE machine run proves
the rig builds and the mobile tier culls.
