# LANDING NOTE — coordinator lane D, 2026-11-23 (read first)

CORRECTION: the line under "What swaps WORK" saying "Elias hair → any
model" (Hairstyles, unrigged mesh) is SUPERSEDED and wrong. There is no
unrigged Elias/Enzo hair: `elias-hair` / `enzo-hair` ARE the rigged
meshes (their WEIGHTS_0 point at strand joints the target lacks), and
rigged hair refuses cross-model in the code. See
docs/bannon-cas-swap-reconciliation.md and
BANNON_CAS_SWAP_RECONCILE_CHECK.cjs (37/37). The rest of this doc
stands as written (the "What REFUSES" section already says rigged hair
refuses; the WORK section's hair line was the stale half).

---
# BANNON — Universal Part-Swap Brick (Create-A-Wrestler + Edit Character)

- **Date:** 2026-11-22
- **Owner order:** ANY part from ANY character/model can be applied to ANY character, in Create-A-Wrestler AND Edit Character.
- **Status:** Draft brick, headless-tested. No engine/render integration, no UI, no repo landing. Workspace only.
- **RECONCILED 2026-11-22:** this brick and the stateless verdict engine
  (`bannon-cas-swap.js`, lane-3 harness) used to disagree in two places.
  They now enforce ONE rule set (see "Reconciled rules" below). The
  transplant-ADD clothing rule and the unrigged-hair fallback are
  retired. The beard claim is corrected: beard geometry EXISTS.
- **Run tests:** `node --test test/cas-swap.test.cjs` (no dependencies, no network)
- **Files:**
  - `src/inventory.js` — verified part inventory (mesh names read from the GLBs)
  - `src/cas-swap.js` — swap engine (categories, layers, conflicts, refusals)
  - `src/persistence.js` — durable save vs exhibition overlay
  - `src/hair-joints.json` — full hair-joint name lists, generated from the GLB files
  - `test/cas-swap.test.cjs` — 29 headless tests, all passing
  - `bannon-cas-swap.js` + `bannon-cas-swap.test.cjs` — stateless verdict
    engine (PROVEN / TEXTURE / DATA / UNVERIFIED / REFUSED) + 161 checks, all passing

## Reconciled rules (ONE rule set, both engines — 2026-11-22)

**1. Rigged hair REFUSES cross-model.** Elias/Enzo M_Hair is driven by
134 / 287 strand joints (measured JOINTS_0/WEIGHTS_0). The old
"unrigged fallback" (`elias-hair` / `enzo-hair` as plain mesh parts) was
the SAME M_Hair mesh — its skin weights still point at strand joints
the target does not have — so there was no safe fallback, and the two
part ids are now both rigged parts (the `-rigged` id is an alias).
Only Finn/Cass hair (J_Head-only) transplants anywhere; rigged hair
fits only its own model; bald/hide always works. Why this pick: safety
— applying a strand-weighted mesh onto a skeleton without those joints
would hang the hair frozen/detached with no error; and 2K26-faithfulness
— 2K26 hair is rigged to its character's rig, it does not re-rig a
strand rig onto a bald skeleton. A refusal names the exact missing
joints and the safe alternatives (Finn/Cass hair, bald).

**2. Clothing (and accessories) are SHARED-SLOT STRICT.** A mesh applies
only onto a target that already has that exact mesh name in its GLB
(case-sensitive — Cass `M_U_acce` vs Elias/Enzo `M_U_Acce` are different
meshes, as are the two eyelash names). The old transplant-ADD rule is
retired: these meshes are baked per model with no refit step in hand,
so grafting a mesh onto a body that lacks the slot would clip/float
and invent a fit. Refusals name the exact missing mesh. Why this pick:
safety — no invented fit; and 2K26-faithfulness — 2K26 CAS clothing is
slot-based, a part occupies a slot the character has. Shared meshes
(`M_Shoes`, `M_Bottoms` Cass/Elias/Enzo, `M_Combinations`, wrists)
still swap freely. Swap logic uses the GLB matrix (`src/inventory.js`
`MODELS` / `MODEL_MESHES`), never the parallel CAS-parts lane's
`MODEL_SLOTS` table (wrong: Finn has no `M_Tops` / `M_U_Acce` /
`M_L_a_acce` / `M_R_wrist`; Cass has no `M_Tops` / `M_U_Acce`; Enzo
has no `M_Tops`).

**3. Beard geometry EXISTS.** `M_Combinations` is the beard carrier on
all 4 models (front-face chin-to-brow overlay; beard-zone verts Finn
460, Cass 334, Elias 1,360, Enzo 1,145; 100% rigid to `J_Head`, no
beard joint) plus beard stubble painted into `head_color.dds` on
`M_Head`. There is no mesh NAMED `M_Beard` — the old "no beard mesh"
claim searched names only and was wrong in its conclusion. Beard parts
(`finn/cass/elias/enzo-beard`) are registered on `M_Combinations` and
swap shared-slot. One mesh, one application: `M_Combinations` cannot
be held as both clothing 'full' and beard at once (CONFLICT — remove
one first). Still missing: per-stage `head_color` variants and the
region mapping from 2K26 CAS facial-hair labels to zones inside
`M_Combinations`.

## Test result

**29 tests, 29 pass, 0 fail** (`node --test`, ~2.5 s). `node --check` clean on all 4 JS files.
Lane-3 harness (`bannon-cas-swap.test.cjs`): **161 checks, 161 pass, 0 fail**
(was 158 with 1 stale failure — the stale check asserted the old linear
hair-growth rates 1.0/1.2 mm/day; the hair-growth brick correctly uses
the RDR2 decelerating curve now, and the check asserts that instead).

## What was built

### 1. Part-swap engine (`src/cas-swap.js`)

- **16 categories:** clothing, hairstyles, beard/facial hair, skin, hair, tattoos, eyes, eyebrows, eyelashes, eye color, teeth, face, body, accessories, masks, face paint.
- **2K26 layer model:** 60 attire layers + 40 head/body layers per attire slot. Clothing/accessories/masks draw from the attire pool; the other 13 categories draw from head/body.
- **Two attire slots per superstar:** `in-ring` and `entrance`. A part applied to one never leaks to the other (tested).
- **CAS slots:** 200 base (2K26 number) + Bannon extension to a **10,000 practical cap**, labelled as Bannon extension, not a 2K26 number. Slot 1–200 = "2K26 base", 201–10,000 = "Bannon extension". The 10,001st character refuses with `SLOT_CAP` (tested by actually creating 10,000).
- **Refuse, never invent:** every refusal names the exact missing mesh or joint, leaves existing state untouched, and returns a machine-readable code (`UNKNOWN_PART`, `MISSING_MESH`, `MISSING_JOINTS`, `NO_MODEL`, `LAYER_OCCUPIED`, `CONFLICT`, `LAYER_FULL`, `SLOT_CAP`).

### 2. Real inventory (`src/inventory.js`, `src/hair-joints.json`)

Verified 2026-11-22 by parsing each GLB's JSON chunk in `~/workspace/bannon-list3-work/glb/` — mesh names, joint counts, hair-joint names, animation/image counts. Nothing asserted from memory.

| Model | File (bytes) | Meshes | Joints | Hair joints | Tris |
|---|---|---|---|---|---|
| Finn Bálor 2019 | finn_balor_2019.glb (3,551,084) | 17 | 177 | 0 | 71,927 |
| Big Cass | big_cass.glb (4,040,840) | 14 | 175 | 0 | 90,344 |
| Elias | elias.glb (3,706,116) | 19 | 310 | 134 (J_Hair, J_Hair_b, Hair_b00–b18) | not measured |
| Enzo Amore | enzo_amore.glb (3,580,532) | 20 | 462 | 287 (J_Hair, J_Hair_b, Hair_b00–b157) | not measured |

All four: 0 embedded animations, 0 embedded images, same core J_/H_ skeleton, max 4 influences/vertex. Elias/Enzo tris are **not measured, not guessed** (null in inventory). 59 real parts are registered from these mesh names, plus 3 material/parameter parts (skin tone, two-tone hair colour, eye colour — CAS values on existing meshes, not geometry).

### 3. Persistence (`src/persistence.js`)

- **Story / Career / Universe PERSIST:** write-through to a JSON durable save (`bannon-cas-swap/1`, stamped with mode + time) on every successful apply. Proven in tests: apply in Story, reload from disk, part still there; same for Career and Universe.
- **Exhibition does NOT stick:** edits apply to a deep-copy overlay; `endSession()` discards it. Proven in tests: jacket visible in the exhibition overlay, durable file byte-identical after the session ends, reload shows no trace of it — while the earlier Story change survives the exhibition session. Direct `save()` in exhibition mode refuses (`NOT_PERSISTENT_MODE`).

## What swaps WORK (proven in tests)

Shared-slot parts — same exact mesh name on source and target — swap freely across all 4 models:

- **Hairstyles (unrigged mesh):** `M_Hair` on Finn/Cass only (J_Head-only) — e.g. Finn hair → Big Cass, Cass hair → any model. Elias/Enzo `M_Hair` is rigged and refuses cross-model (see below).
- **Beard:** `M_Combinations` beard parts swap shared-slot on all 4 (the beard carrier — see "Reconciled rules" §3). A beard STYLE (clean-shaven … very-long-beard) is data via the hair-growth brick; per-stage `head_color` variants do not exist yet.
- **Eyes / teeth / eyelashes / face / body:** `M_EYE`, `M_Teeth`, `M_TransB_eyelash`, `M_Head`, `M_Body` on all 4 — full sample matrix tested (9 cross pairs).
- **Clothing, shared meshes only:** `M_Shoes` (all 4), `M_Bottoms` (Cass/Elias/Enzo), `M_Combinations` (all 4). A 4-source outfit on Elias (Elias tops + Cass bottoms + Finn shoes + Enzo combinations) coexists — different layer sub-slots.
- **Accessories, shared meshes only:** `M_L_Wrist` / `M_R_Wrist` (Finn ↔ Elias).
- **Material params on all 4:** skin tone (on `M_Body`+`M_Head`), two-tone hair colour (on `M_Hair`), eye colour (on `M_EYE`). Eye colour **composes with** an eyes mesh swap — it does not replace it.
- **Rigged hair on its own model only:** Elias rigged hair → Elias works; Enzo rigged hair → Enzo works. There is NO unrigged fallback for them — `elias-hair` / `enzo-hair` are the same rigged mesh (see "Reconciled rules" §1).
- **Custom characters:** material params record as CAS values (no geometry claimed).

## What REFUSES and why (proven in tests)

### No geometry exists in hand — whole categories empty

No tattoo, mask, face-paint, or eyebrow mesh exists on **any** of the 4 models, so every request in these categories refuses. (Beard is NOT in this list any more — beard geometry exists as `M_Combinations` + painted `head_color.dds`; see "Reconciled rules" §3.)

| Category | Code | Reason (exact) |
|---|---|---|
| tattoos | `UNKNOWN_PART` | No `M_Tattoo` mesh on any model |
| masks | `UNKNOWN_PART` | No `M_Mask` mesh on any model |
| face paint | `MISSING_MESH` | No `M_FacePaint` mesh on any model |
| eyebrows | `UNKNOWN_PART` | No separable `M_Eyebrow` mesh on any model |

Elias `M_transB_eyeshadow` is registered as **face/eyeshadow, NOT face paint** — its existence does not make face paint exist (tested).

### Model-specific clothing / accessories — mesh not on the target

Clothing in these GLBs is baked per model, not a separable CAS library. A part refuses when the target file lacks that exact mesh name:

- `elias-tops` → Cass: missing `M_Tops` (only Elias has it)
- `finn-jacket` → Elias: missing `M_Jacket` (only Finn has it)
- `cass-bottoms` → Finn: missing `M_Bottoms`; `enzo-socks` → Elias: missing `M_Socks`; `enzo-outfit` → Finn: missing `M_Outfit`
- `finn-elbowpad-r` → Cass: missing `M_R_Elbowpad`; `enzo-pierce` → Finn: missing `M_Pierce`
- **Case trap (treated as different meshes, not silently matched):** Cass has `M_U_acce`, Elias/Enzo have `M_U_Acce`; Cass has `M_L_a_acce`, Enzo has `M_L_A_Acce`. Cross-swaps between these refuse with `MISSING_MESH` naming the exact string.

### Rigged hair — the other model's rig is not a subset, and there is no unrigged fallback

Rigged hair needs the source model's **full** hair-joint set, exact name match. Neither rig is a subset of the other, so rigged hair fits only its own model. The old "unrigged mesh still applies" reading is retired: `elias-hair` / `enzo-hair` ARE the rigged mesh (same `M_Hair`, same strand weights), so they refuse exactly like the `-rigged` ids. Each refusal names the missing joints and points at the safe alternatives (Finn/Cass J_Head-only hair, or bald/hide).

- `elias-hair-rigged` → Finn / Big Cass: missing all 134 joints (target has 0 hair joints)
- `enzo-hair-rigged` → Finn: missing all 287 joints
- `enzo-hair-rigged` → Elias: missing joints incl. `Hair_b19`, `Hair_b20`, … (Elias rig stops at `Hair_b18`)
- `elias-hair-rigged` → Enzo: missing joints incl. `Hair_b00_00`, `Hair_b00_01`, … (Enzo has `Hair_b00` but not its sub-joints)
- Each refusal names the missing joints and points at the unrigged mesh part (`elias-hair` / `enzo-hair`), which still applies.

### No model at all

- **86 book-named people (brief-given count, names only):** any swap refuses `NO_MODEL` — "book-named only (names only, no model in hand)". The engine does not enumerate the 86 names; a name is supplied at creation and the character is created with `model: null`. (Note: the Book 3 cast audit in the repo lists 41 characters; the 86 figure is the owner's brief for all books and was not independently re-counted here.)
- **Custom characters:** mesh parts refuse `MISSING_MESH` ("no source mesh in hand … author the geometry in Create-A-Wrestler first"). Only material params record.

### Conflicts — resolve by explicit replace, never silently overwrite

- **Occupied layer:** second part on the same layer refuses `LAYER_OCCUPIED`, names the occupant, leaves it untouched. With `replace: true` it replaces and the result names `replaced: <partId>`.
- **Hair vs bald:** hairstyle on a bald-flagged character refuses `CONFLICT` (real parts, tested).
- **Mask vs face paint:** both claim the exclusive group `faceOverlay` — second refuses `CONFLICT`, `replace: true` resolves and records the removed part.
- **Beard vs clean-shaven:** beard on a clean-shaven-flagged character refuses `CONFLICT`.
- **Layer full:** 61st attire layer refuses `LAYER_FULL` (60/60 used).

**Fixture honesty:** mask vs face paint, beard vs clean-shaven, and the 61-layer fill were proven with **labelled test-fixture parts** (`fixture-*`, registered only inside the test process, kind `material` on `M_Head`). Fixtures prove the conflict/capacity *logic* fires — they do **not** prove a real mask or face-paint part exists. (Beard is different now: real beard parts exist on `M_Combinations`; the fixture-beard is used only for the clean-shaven-flag conflict logic.) No real mask / face-paint geometry exists (see above).

## What this brick does NOT do (open gaps)

1. **No separable 2K26 CAS part library is in hand.** The 4 models are baked per-model GLBs, not CAS parts — so most clothing/accessories refuse cross-model (see above). True "any clothing on anyone" needs either the real 2K26 CAS part assets extracted, or a refit step that adapts a source mesh to a different body. Neither is claimed here; inventing a refit would violate the refuse-rather-than-invent rule.
2. **No tattoo / mask / face-paint / eyebrow geometry at all** — those 4 categories are engine-complete but inventory-empty until such meshes are sourced. (Beard geometry EXISTS — `M_Combinations` + painted `head_color.dds`; what is missing for beard is per-stage texture variants + the region mapping.)
3. **No render / fit check.** A swap that passes here means "geometry exists and layers are legal", not "it looks right on that body". Fitting, clipping, and scale are unverified.
4. **No UI, no Edit Character screen wiring, no repo landing.** Engine + persistence + tests only.
5. **Elias / Enzo triangle counts unmeasured.** Finn 71,927 / Cass 90,344 verified; Elias/Enzo left null.
6. **Book-named 86 not enumerated** (see above); custom-character geometry authoring is out of scope.
