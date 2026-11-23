# Bannon — ring steps: WWE 2K26 default placement + creator moveability

- Repo: `mhvnsnt/Bannon` (private), head `eb352e4` (PR #357, 2026-11-22)
- Date: 2026-11-22
- Method: GitHub read tools only (`get_file_contents`, `search_code`). No local clone, no code changes.
- Owner correction, confirmed: **ring-kit GLBs are just for the ring. Steps are an ARENA part (`ring.steelSteps`), not a ring-kit GLB.** The earlier crowd-plan line "no steps GLB in the ring kit" was true only for the 17-file 2K26 ring kit — it was wrong to read it as "no steps anywhere".

## Headline

1. **There is no WWE 2K26 default steps placement in the repo.** Not in the arena-profile file, not in the ring-kit GLB list, not in the 2K26 scale table, not in the part catalog (its 2K26 inner path is still TBD). Any "2K26 default coordinates" quoted today would be invented. See §1.
2. **The repo already has THREE different steps placements, on three different sides, and they cannot all be right.** UE builder: two staircases, stage side, at the corners. Web Blender ring: one staircase, +X side, centred. Procedural generator: one set, two treads, entrance/+Z side. See §2.
3. **In the creator today you CANNOT move steps anywhere.** Web UI: enable + colour only. UE data model *could* move them (`FBannonArenaPart.OffsetCm` / `Rotation` / `SizeCm`), but the UE builder hard-codes their positions and applies one shared part to both staircases, and no shipped arena JSON sets an offset. In 2K itself, Move Part is a Stage/Props feature, not a Ring feature — steps are a fixed Ring part there. See §3.
4. **Concrete default + creator change are in §4–§5.** Interim default: keep the UE builder's stage-side corner staircases, re-based onto 2K26 ring geometry (posts ±294.3 cm, mat top 106.7 cm). That is Bannon's current shipped default, labelled as interim — it must be replaced by the extracted 2K26 steps part once that lands.

## 0. Coordinate frames (read this first — the three placements use three frames)

| Frame | Origin / axes | Mat top | Entrance / stage |
|---|---|---|---|
| **UE** (`BannonArenaDefinition.h`): 1 UU = 1 cm | Ring centre = origin, floor Z = 0, mat Z = `ring.matHeightCm` | 101.6 cm (20 ft ring) | Entrance axis **−X** (stage), hardcam **+Y**, announce **−Y**. Sides: Stage −X, Crowd +X, Hardcam +Y, Announce −Y. |
| **Web Blender** (`tools/blender/build_bannon_ring.py`): metres, Y-up, game coords (x = wide, y = up, z = deep) | Ring centre = origin, mat y = 0, floor y = −0.85 | y = 0 | No stage axis in this file; +X is the side the steps sit on, +Z is the other horizontal axis. Deck 7.0 × 5.0 m, posts ±3.35 / ±2.35 m. This is a *rectangular* web ring, not the square 2K26 ring. |
| **Procedural generator** (`tools/generative/world/arena_generator.py`): metres, Y-up | Ring centre = origin, canvas y = 1.0, posts ±3.05 m | y = 1.0 | Entrance faces **+Z**: ramp z = +4.5..+13, titantron z = +14.5, stands inner r = 10. "South" in the code comment = +Z side. |
| **2K26** (`docs/2K26-SCALE.md`, measured): metres, 1:1 with Bannon | Mat 5.959 × 5.959 m, posts ±2.943 m, mat top 1.067 m above floor, apron 1.092 m tall, rope span 4.992 m | 1.067 m | Titantron at −Z in the ring brick (`tools/ring/BANNON_RING_2K.html`); stage axis in the crowd brick is −Z, in the UE spec it is −X — that axis conflict is already flagged in the crowd plan and is unresolved. |

Do not compare an X in one frame to an X in another without converting. §2 keeps each placement in its native frame, then converts the UE one into 2K26 geometry in §4.

## 1. WWE 2K26's default steps placement — NOT in the repo

Searched, with results:

| Source checked | Steps placement? |
|---|---|
| `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` — 37 profiles, 94,566 bytes | **No.** Keyword counts over the whole file: `step` 0, `crowd` 0, `barricade` 0, `ring` 0, `seat` 0, `floor` 0, `distance` 0, `radius` 0. Fields are `part_hashes`, `part_slots` (hashes only, no names), `template`, `show`, `announcer`, `menu_image`, `venue_size`, `era`, `logo_position`, flags. `position` appears 37×, all as `logo_position`. There is no coordinate, distance, or part name to place steps from. Wave 5's instruction "Place crowd + barricades + steps from the 2K26 arena profile" **cannot be executed literally for steps** — the file yields venue size/template only. |
| `docs/2K26-RING.md` — the 17-file 2K26 ring kit | **No steps GLB.** List: `ring_mat`, `apron01`, `apron01_sd2024`, `led_apron`, `corner_post`, `led_corner_post`, `turnbuckle`, `turnbuckle_cover`, `rope`, `barricade_modern_led`, `barricade_full_a/b`, `floor`, `floor_mattress`, `titantron`, `arena_chair`, `stadium_chair`. Chairs are "SHIPPED, NOT PLACED". No steps file, no steps placement. Owner is right: the kit is ring-only. |
| `docs/2K26-SCALE.md` + `tools/scale/scale_table.json` — measured 2K26 geometry | **No steps measurement.** It measures mat (5.959 m), posts (±2.943 m), post top (1.398 m above mat), turnbuckles, rope length/diameter/heights, barricade height (1.10 m), floor mattress (12.10 × 16.78 m), chairs, seated-fan crown (~1.35 m). No steps dimensions or position. |
| `src/data/arena_parts_2k.ts` — `wwe2k19_arena_steel_steps` | **Part confirmed, path NOT confirmed.** `bannonField: 'ring.steelSteps'`, `source2K19: 'pac/arena/ (subfolder UNVERIFIED)'`, `sourceCAK: 'bakedfileXX.cak (inner path TBD)'`, `evidence: 'part-known-path-UNVERIFIED'`. `docs/arenas/ARENA_SUITE_WIRING.md` §2.2 repeats: "ring ropes/posts/mats/fences/seats/steps/pads" are part-known, path-unverified; CAK inner path is TBD at listing time. |
| `assets/models/2k26/index.json` — 119 re-converted 2K26 GLBs (39 arena pieces) | No steps entry was found in the ring-kit / arena-piece lists used for Step 1 (ceiling lighting, FleetCenter, fence, curtain, header, walls, rope, barricade, etc.). A dedicated `step` search of the index returned no steps GLB. |
| `docs/HANDOFF_CURRENT_WORK.md` Wave 5 | States only: "ring steps placement unverified. Place crowd + barricades + steps from the 2K26 arena profile … not from the procedural crowd's radii." That is the instruction, not a placement — and §1 above shows the profile file cannot supply it. |

**Verdict: the 2K26 default steps placement must be researched from the game files, not quoted from the repo. The extraction path is: find the steps part inside `bakedfileXX.cak` (AuroraForge listing, inner path TBD today), extract it, measure its mesh (AABB + bone, like the scale lane did for posts/mat), and find its arena placement — either from the arena-profile `part_slots` hash once hash→part mapping exists, or from the 2K arena GLB that places it. Until that lands, any default is Bannon's own, not 2K26's — §4 labels it as such.**

## 2. The three steps placements already in the repo — and how they differ

### 2a. UE builder — `unreal/Source/BannonEngine/Private/Arena/BannonArenaBuilder.cpp`, `BuildRing()`, lines 248–260

> "steel steps at the two stage-side corners: 3 treads up to the apron"

- **Count:** 2 staircases (loop `Sy : {1, -1}`), 3 treads each = 6 boxes, all named `SteelStep`, all using the *same* `R.SteelSteps` part.
- **Frame:** UE cm. `Deck = InsideRopesCm + 2×ApronWidthCm`. For the default 20 ft ring: InsideRopes 609.6, Apron 30.5 → Deck 670.6, `Half` = 335.3, `MatZ` = 101.6.
- **Positions (centre of each tread, cm):**

| Tread k | Height H = MatZ×(k+1)/3 | X = −(Deck/2 + 45 + (2−k)×30) | Y = ±(Half − 60) | Size (X×Y×Z) |
|---|---|---|---|---|
| 0 (lowest) | 33.9, centre Z 16.9 | −440.3 | ±275.3 | 30 × 90 × 33.9 |
| 1 | 67.7, centre Z 33.9 | −410.3 | ±275.3 | 30 × 90 × 67.7 |
| 2 (top) | 101.6, centre Z 50.8 | −380.3 | ±275.3 | 30 × 90 × 101.6 |

- **Reading:** both staircases are on the **Stage side (−X)**, one near each stage-side corner (Hardcam corner Y+, Announce corner Y−). Treads step *up toward the ring* (+X): each higher tread is 30 cm closer to the ring. Top tread top = 101.6 cm = mat top. Top tread centre is 45 cm outside the deck edge (335.3) and ~37 cm outside the post centre line (342.9). Tread width 90 cm runs along Y (parallel to the stage-side apron).
- **Functional sense:** a wrestler coming down the ramp (stage side, −X) finds steps immediately at either stage-side corner. That is the only placement of the three that is entrance-facing.

### 2b. Web Blender ring — `tools/blender/build_bannon_ring.py`, lines 170–175

> "steel steps — ringside on the +X side, ascending toward the apron from the arena floor (y=−0.85) to mat level (y=0). Matches the UBannonArenaDefinition steelSteps part (#5a5f66)."

- **Count:** 1 staircase, 3 boxes.
- **Frame:** web game metres, Y-up, mat y = 0, floor y = −0.85. Deck 7.0 × 5.0 m, posts ±3.35 / ±2.35 m.
- **Positions (centre, m):** `steel_steps_0` (4.55, −0.71, 0.9), `steel_steps_1` (4.20, −0.43, 0.9), `steel_steps_2` (3.85, −0.145, 0.9). Each box size 0.40 (x) × 0.28/0.29 (y, height) × 0.55 (z, width).
- **Reading:** one staircase on the **+X side** (Crowd side in UE terms), centred at z = +0.9 (near the centreline of that side, not a corner), ascending toward the apron as x decreases. Tread tops: −0.57, −0.29, 0.0 = mat top. Lowest tread base = −0.85 = floor. Top tread centre is 0.35 m outside the deck edge (x = 3.5).
- **Note:** the comment claims it "matches" the UE steelSteps part — it matches only in colour (#5a5f66) and in being 3 treads. Side, count, and coordinates do **not** match the UE builder (2 sets, stage side, corners).

### 2c. Procedural generator — `tools/generative/world/arena_generator.py`, lines 145–147

> "# ring steps (south)"

- **Count:** 1 set, **2 treads** (not 3).
- **Frame:** metres, Y-up, entrance faces +Z, canvas y = 1.0, posts ±3.05 m.
- **Positions:** `RingSteps_1` size (1.2, 0.35, 0.9) at (1.8, 0.175, 4.6); `RingSteps_2` size (1.2, 0.7, 0.9) at (1.8, 0.35, 5.3).
- **Reading:** one set on the **+Z / entrance (south) side**, x = +1.8 (east of centreline, inside the post line in x), z = 4.6–5.3 (1.55–2.25 m outside the post line z = 3.05). Tread tops: 0.35 m and 0.70 m — **0.30 m below the canvas (y = 1.0)**, so as written it does not reach the mat; it is a prototype, not a finished placement. Width 1.2 m runs along X, depth 0.9 m along Z, steps ascend away from the ring (+Z) as they get taller — i.e. the higher tread is *farther* from the ring, which is the opposite stair direction to 2a/2b if read as a climb-in (in 2a/2b the higher tread is closer to the ring).
- **Status:** this file is also archived under `archive/procedural-legacy/` — it is legacy procedural work, not the live ring.

### 2d. Comparison

| | UE builder | Web Blender | Generator |
|---|---|---|---|
| Sets | 2 | 1 | 1 |
| Treads per set | 3 | 3 | 2 |
| Side | Stage (−X), both corners | +X, centred (z +0.9) | +Z / entrance, x +1.8 |
| Top tread reaches mat? | Yes (101.6 cm) | Yes (y = 0) | No (top 0.70 vs canvas 1.0) |
| Tread size | 30 × 90 cm | 40 × 55 cm | 120 × 90 cm |
| Live? | UE spec, uncompiled (UE 5.8 not installed) | Web ring GLB `assets/ring/bannon_ring.glb`, built by Blender | Legacy / prototype only |

**None of the three can be confirmed as 2K26's default, and they disagree with each other on side, count, and whether the top tread reaches the mat. The UE builder is the only one that is entrance-facing and reaches the mat at both corners; the Blender one is the only one actually in a shipped web GLB.**

Also note: the **2K26 ring brick** (`tools/ring/BANNON_RING_2K.html`) places **no steps at all** — it is ring-only, as the owner said. So in 2K mode on the web today there are no steps in the scene, regardless of which placement is chosen, until steps are added to that brick or to the arena builder path.

## 3. Creator moveability TODAY

### 3a. What 2K itself allows

From `docs/arenas/ARENA_CREATOR_DESIGN.md` §1 (public sources) and `docs/arenas/ARENA_SUITE_UI_FLOW.md`:

- **Arena Props:** "own menu, 128 prop points, placeable anywhere except the ramp, the ring and most of ringside" — *props* are the freely placeable category.
- **Stage:** "Template, Construction …, **Move Part**, LED Display Options" — Move Part is listed under Stage. UI flow §1.6: "Move Part: select any placed part → move it (2K24 lets the giant screen go anywhere, including above the ring and the seats)".
- **Ring:** "LED apron, ring posts …, aprons …, mat, **steel steps**, ropes by side … and by tier, turnbuckle pads by tier" — **no Move Part is listed for Ring.** Steps are a Ring part, not a Stage part and not a Prop.
- **Conclusion for 2K:** in 2K's own creator, steel steps are a fixed Ring part (pick a style / enable), not a freely placeable prop. Bannon going beyond that — letting the user move steps anywhere — is a Bannon extension, not a 2K feature. That is fine, and it is what the owner asked for, but it should be named as such.

### 3b. Bannon UE — data model CAN, builder and JSONs CANNOT (today)

- **Data model can:** `FBannonArenaPart` (`BannonArenaDefinition.h`, lines 110–126) has `bEnabled`, `Mesh`, `Material`, **`OffsetCm` (FVector, "relative to the slot anchor")**, **`Rotation` (FRotator)**, **`SizeCm` (FVector, "0 = use the slot default")**, colours, image, LED. `FBannonRingSlot.SteelSteps` is one `FBannonArenaPart` (line 229).
- **Builder honours offset/rotation/size:** `AddPiece()` (lines 101–120): `Center = CenterCm + Part->OffsetCm`, `Rotation = Part->Rotation + Rot`, `Size = Part->SizeCm if non-zero else slot default`. So editing `ring.steelSteps.offsetCm` in JSON *would* shift the steps — **but** it shifts *both* staircases by the same vector (the Sy loop re-uses the same `&R.SteelSteps` for all six treads), and it cannot change the side, the count (1 vs 2 sets), or move one staircase independently.
- **Shipped JSONs do not use it:** every one of the 26 arenas in `unreal/Content/Data/Arenas/*.json` has `"steelSteps": {"partId": "steps", "bEnabled": true, "primaryColor": "#5a5f66"}` — no `offsetCm`, no `rotation`, no `sizeCm`, no `mesh`. (One exception: `theme_void_dojo.json` has `bEnabled: false`.) The builder's hard-coded positions are therefore the *actual* default in every arena.
- **UE is uncompiled:** `ARENA_CREATOR_DESIGN.md` status 2026-11-19 — UE 5.8 is not installed, nothing has been compiled or rendered in Unreal. The builder code has never run.

### 3c. Bannon web creator — enable + colour only

`docs/arenas/ARENA_SUITE_UI_FLOW.md` §1.7 Ring, step 8: **"Steel steps: enable + colour. Fence height (octagon only)."** That is the whole steps UI today.

- **Props (§1.5):** tap a prop → drops at arena centre → **drag to move (position), rotate (yaw), scale**. List view with name/position/scale, tap to select, swipe/trash to remove. Placement rules: not on the ramp, not in the ring, not in most of ringside.
- **Stage (§1.6):** Move Part for placed stage parts.
- **Ring (§1.7):** no Move Part, no position/rotation/size/side/count field for steps. No drag-to-move.
- **Wiring (§2, `docs/arenas/ARENA_SUITE_WIRING.md`):** "Steel steps and LED apron toggles" — a toggle, not a placement control. `src/data/arena_spec_bridge.ts` maps steps as `steelSteps: part('steps', { primaryColor: '#5a5f66' })` — colour only, no offset.
- **Conclusion:** in the web creator today a user can turn steps on/off and recolour them. They **cannot** move them, rotate them, pick a side, pick a count, or place them anywhere. That is the gap to close.

## 4. Concrete default placement to use in Bannon

### 4a. Interim default (use this now — Bannon's, not 2K26's)

**Keep the UE builder's placement as the default, re-based onto 2K26 ring geometry.** It is the only placement in the repo that (a) is entrance-facing, (b) reaches the mat at both corners, (c) is already code (not a prototype), and (d) uses the same 3-tread steel-steps part (#5a5f66) everywhere else.

Re-based onto 2K26 geometry (posts ±294.3 cm, mat top 106.7 cm, mat 595.9 cm square; apron edge taken as deck half ≈ 298 cm — see note below):

- **Side:** Stage side (−X in UE), **two staircases**, one at each stage-side corner (Hardcam corner Y+, Announce corner Y−).
- **Treads (per staircase, centre, cm, UE frame):**

| Tread | X | Y | Z (centre) | Size (X×Y×Z) | Top |
|---|---|---|---|---|---|
| Low | −403 | ±234 | 17.8 | 30 × 90 × 35.6 | 35.6 |
| Mid | −373 | ±234 | 35.6 | 30 × 90 × 71.1 | 71.1 |
| Top | −343 | ±234 | 53.4 | 30 × 90 × 106.7 | 106.7 = mat top |

- **Derivation:** H = 106.7×(k+1)/3; X = −(298 + 45 + (2−k)×30); Y = ±(294.3 − 60); size 30 × 90 × H. Top tread centre is 45 cm outside the apron edge (298 cm) and ~49 cm outside the post centre (294.3 cm). Orientation: yaw 0 (treads face +X, toward the ring); long side (90 cm) runs along Y, parallel to the stage-side apron.
- **Source:** UE builder formula (`BannonArenaBuilder.cpp` 248–260) + 2K26 measured ring geometry (`docs/2K26-SCALE.md`: posts ±2.943 m, mat top 1.067 m). **Label this as interim in code/docs: it is NOT a measured 2K26 steps coordinate — no such coordinate exists in the repo (§1).**
- **Note on apron edge:** 2K26 apron length is 5.77–5.86 m, so deck half ≈ 288–293 cm; the 298 cm used above is the mat half (595.9/2) and is within 1 cm of it. Re-measure from the apron GLB if the 45 cm gap is ever tuned.

For the **20 ft UE ring as shipped today** (the code as written, no re-basing), the same table in UE cm is: X −440.3 / −410.3 / −380.3, Y ±275.3, H 33.9 / 67.7 / 101.6, size 30 × 90 × H — see §2a. Use the §4a table when the ring goes to 2K26 square geometry; use the §2a table until then. Do not mix them.

### 4b. What must replace it (the 2K26 research step)

1. List the CAKs with AuroraForge; find the steps part (search part names / hashes for `step`, `stairs`, `steel` — inner path TBD today).
2. Extract it, measure its mesh AABB + any bone/placement data, exactly as the scale lane did for posts/mat.
3. Find its arena placement: resolve the arena-profile `part_slots` hashes to part names, or find the steps placement in a 2K26 arena GLB / arena file. If the extracted part is a *single* staircase (not two), or sits on the Hardcam side rather than the Stage side, **replace the §4a default with the measured one** and record the change in the handoff — do not keep both.
4. Until step 3 lands, do not present §4a as "2K26's default" to the owner or in the UI. Call it "Bannon default (stage corners, interim — 2K26 part not yet extracted)".

## 5. Creator change: make steps freely moveable/placeable

### 5a. Data — split the single part into per-staircase placements

Today `FBannonRingSlot.SteelSteps` is one `FBannonArenaPart` shared by both staircases. That is the blocker: one offset cannot move one staircase.

- `unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h`: change `SteelSteps` to `TArray<FBannonArenaPart> SteelSteps` (one entry per staircase, each with its own `OffsetCm` / `Rotation` / `SizeCm` / `Mesh` / `bEnabled` / colour), **or** add a `FBannonStepsPlacement` struct with `Side` (Stage/Hardcam/Announce/Crowd), `Count` (1–2), and per-set `FBannonArenaPart` entries. Keep a single-part fallback so existing JSONs (all with one `steelSteps` object) still load — map the old object to set 1 at the §4a default.
- `unreal/Content/Data/Arenas/*.json` + `tools/arenas/export_web_arenas.cjs` + `src/data/arena_spec_bridge.ts`: carry the new fields through. Exporter must emit one entry per staircase with its offset/rotation/size; bridge must map them back. `tools/arenas/validate_arena_json.cjs` must accept the new keys and enforce ranges (see §5c).
- Web spec: `src/data/arena_parts_2k.ts` — the `ring.steelSteps` row stays, but its UI is no longer just enable+colour; the spec bridge needs the placement fields too.

### 5b. Builder — stop hard-coding, place from data

- `unreal/Source/BannonEngine/Private/Arena/BannonArenaBuilder.cpp`, `BuildRing()` lines 248–260: replace the fixed `Sy` loop and fixed X/Y formula with a loop over the `SteelSteps` array. Each entry places 3 treads at its stored position (defaulting to the §4a positions when `OffsetCm` is zero, for back-compat with the 26 shipped JSONs). Tread heights stay MatZ×(k+1)/3 so the top tread always meets the mat, whatever the position.
- `tools/blender/build_bannon_ring.py` lines 170–175: the web GLB bakes steps at fixed coordinates. Either (a) rebuild the GLB from parameters when the creator moves them, or (b) take steps *out* of the baked GLB and place them from the arena spec at runtime (preferred — it is the same fix as the UE builder, and the 2K ring brick already places no steps, so the web 2K mode currently has none at all).
- `tools/ring/BANNON_RING_2K.html`: add steps to the 2K ring brick at the §4a default, from the arena spec, not from a ring-kit GLB — steps are arena, not ring kit.

### 5c. Creator UI — give steps the Props / Stage treatment

- `docs/arenas/ARENA_SUITE_UI_FLOW.md` §1.7 Ring, step 8 — replace "Steel steps: enable + colour" with:
  - Enable + colour (as today).
  - **Move Part for steps:** select a staircase → drag to move (floor X/Y), rotate yaw, pick side (Stage/Hardcam/Announce/Crowd), pick count (1 or 2 sets), snap-to-apron toggle. Same interaction as Props §1.5 (drag-to-move) and Stage §1.6 (Move Part).
  - List view: each staircase as a row (side, position, rotation) — tap to select, trash to remove (down to 0 sets, i.e. disabled).
  - **Validator (warnings, not hard errors except the ramp/ring rules):** base must sit on the arena floor; top tread must meet the mat top (±2 cm); not on the ramp; not inside the ring (inside the rope square); not blocking the hard cam; not inside the barricade line unless the user explicitly overrides. Reuse the Props placement rules (§1.5: not on ramp, not in ring, not in most of ringside) as the starting point, with an explicit override for steps — steps *belong* in ringside, so the ringside ban must not apply to them.
- Web creator implementation note: the UI flow doc is a spec — the web creator tabs it describes already exist for templates/visuals/ring/tables/barricades/stage/lighting/venue/logos/reskin/effects (`ARENA_SUITE_UI_FLOW.md` header). The steps Move Part is a new control in the Ring tab, wired to the same `ring.steelSteps` field the bridge already carries.

### 5d. Verification (in order)

1. `node tools/arenas/export_web_arenas.cjs --check` — committed JSONs match the exporter (including the new steps entries, with §4a defaults where no offset was set).
2. `node tools/arenas/validate_arena_json.cjs` — new keys accepted, ranges enforced.
3. UE compile once UE 5.8 is installed (never compiled yet) + test map with an arena JSON whose steps have a non-zero offset — screenshot before/after from the same two cameras as `docs/arenas/img/`.
4. Web: rebuild the Blender ring GLB (or move steps to runtime placement) and look-check the steps in the live game; `phone_play` census to confirm no tri regression (steps are 6 boxes, negligible).
5. Live match test: wrestler climbs in via the steps from the stage side, and via a user-moved set on another side — collision must follow the moved steps (trimesh pass bakes from the placed meshes, per `build_bannon_ring.py` comment and `BPHYS.buildRingModel` behaviour).
6. When the 2K26 steps part lands (§4b), re-run 1–5 against the measured default and update the handoff — do not keep the interim default alongside it.

## Sources (all read via GitHub read tools, head `eb352e4` unless noted)

- `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` — 37 profiles, 94,566 bytes; keyword counts step/crowd/barricade/ring/seat/floor/distance/radius all 0
- `docs/2K26-RING.md` — 17-file 2K26 ring kit, no steps GLB; kitGroup/ropeGroup placement
- `docs/2K26-SCALE.md` — measured 2K26 ring geometry: mat 5.959 m, posts ±2.943 m, mat top 1.067 m
- `src/data/arena_parts_2k.ts` — `wwe2k19_arena_steel_steps`, `ring.steelSteps`, `part-known-path-UNVERIFIED`, CAK inner path TBD; `props[]` 128 prop points; `RING_SIDES` Stage/Hardcam/Announce/Crowd
- `docs/arenas/ARENA_CREATOR_DESIGN.md` — 2K creator categories (Ring includes steel steps, no Move Part for Ring; Move Part under Stage; Props placeable anywhere except ramp/ring/most of ringside), UE layout, world convention (entrance −X, hardcam +Y), ring slot table
- `docs/arenas/ARENA_SUITE_UI_FLOW.md` — §1.5 Props drag-to-move, §1.6 Stage Move Part, §1.7 Ring "Steel steps: enable + colour"
- `docs/arenas/ARENA_SUITE_WIRING.md` — "Steel steps and LED apron toggles"; steps part-known, path-unverified
- `unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h` — `FBannonArenaPart` (OffsetCm/Rotation/SizeCm), `FBannonRingSlot.SteelSteps`, world convention
- `unreal/Source/BannonEngine/Private/Arena/BannonArenaBuilder.cpp` — `AddPiece()` (Center = CenterCm + OffsetCm), `BuildRing()` steps loop 248–260
- `unreal/Content/Data/Arenas/*.json` (e.g. `buc.json`) — `ring.steelSteps: {partId:"steps", bEnabled:true, primaryColor:"#5a5f66"}`, no offset/rotation/size
- `tools/blender/build_bannon_ring.py` — web ring, steps at (4.55,−0.71,0.9)/(4.20,−0.43,0.9)/(3.85,−0.145,0.9), deck 7.0×5.0 m, floor y=−0.85
- `tools/generative/world/arena_generator.py` — `RingSteps_1/2` at (1.8,0.175,4.6)/(1.8,0.35,5.3), entrance +Z, canvas y=1.0
- `docs/HANDOFF_CURRENT_WORK.md` Wave 5 — "ring steps placement unverified. Place … steps from the 2K26 arena profile … not from the procedural crowd's radii"
- `src/data/arena_spec_bridge.ts` — `steelSteps: part('steps', { primaryColor: '#5a5f66' })`
