# LANDING NOTE — coordinator lane D, 2026-11-23 (read first)

This is the matrix lane's proof record as written. ONE section is
SUPERSEDED and must not be quoted as current: §5 (the two-engine
divergence). Both engines have since been corrected IN CODE to the same
one rule set — shared-slot strict clothing (no transplant-ADD), rigged
hair refuses cross-model (no unrigged fallback — the fallback was the
same weighted mesh), beard geometry EXISTS (M_Combinations + painted
head_color). See docs/bannon-cas-swap-reconciliation.md and the
cross-engine proof BANNON_CAS_SWAP_RECONCILE_CHECK.cjs (37/37). The
test counts in §0 are also stale (matrix swap is now 161/161, parallel
29/29, hair 30/30 — re-run this lane). Everything else in this record
(the measured matrices, the refusals, the blockers) stands.

---
# Bannon — CAS universal part-swap proof + landing prep (Lane 3)

Owner order 2026-11-22. **Workspace only — nothing pushed, merged, or
live.** Headless proof only: no Blender render and no phone render of any
swapped character exists yet.

## 0. What happened in this lane (read first — two collisions)

1. **The swap brick and inventory did not exist when this lane started**
   (first check 2026-11-23 ~00:57 UTC: `bannon-cas-swap/` and
   `bannon-cas-swappable-inventory.md` both absent). Per the task, this
   lane built them from measured geometry:
   - `bannon-cas-swap/bannon-cas-swap.js` (696 lines, namespace
     `BANNON_CAS_SWAP`) + `bannon-cas-swap/bannon-cas-swap.test.cjs`
     (245 lines) — **158 tests, 158 pass, 0 fail** (`node
     bannon-cas-swap.test.cjs`, re-run 2026-11-23).
   - `bannon-cas-swappable-inventory.md` (434 lines) — the measured
     ground truth: mesh presence per model, joint-compat matrix, texture
     presence per character, per-category mechanism table.
2. **A parallel lane built a second swap brick in the SAME directory
   while this lane ran** (`bannon-cas-swap/src/cas-swap.js`,
   `src/inventory.js`, `src/persistence.js`, `src/hair-joints.json`,
   `test/cas-swap.test.cjs`, `BANNON_CAS_SWAP.md` — timestamps
   01:01–01:07 UTC). Its tests were re-run here: **27/27 pass**.
   The two bricks AGREE on the facts and DISAGREE on two engine rules —
   see §5. They must be reconciled into one engine before landing; do
   NOT land both unreconciled.
3. **Parallel lanes kept editing the dependencies during this run.**
   The hair-growth brick went from 19 to 21 tests and now claims beard
   is painted in `head_color.dds` (eye-checked) with 5 verified 2K26
   CAS facial-hair categories; the CAS-parts tests went from 24 to 31.
   Counts in this record are as re-run at the end of this lane
   (hair 21/21, CAS-parts 31/31, swap-this-lane 158/158, swap-parallel
   27/27). Do not quote the mid-run numbers (hair 19, CAS-parts 24).

## 1. Method (how "proven" was decided — measured, not invented)

- Parsed all 4 fighter GLBs (`bannon-list3-work/glb/`): JSON chunk +
  `JOINTS_0`/`WEIGHTS_0` BIN data + `POSITION` bboxes. Finn 17 meshes /
  177 skin joints, Cass 14 / 175, Elias 19 / 310, Enzo 20 / 462.
- **Joint-compat rule:** a mesh transplant is PROVEN only if every
  weight>0 driving joint (excluding the static `vector` root) exists in
  the recipient's skin. Computed for the full 4x4 donor/recipient
  matrix, per mesh. Result: **every mesh except `M_Hair` passes on
  every recipient** — the shared core is 175 skin joints / 100 `J_`
  nodes, identical in Finn/Cass, +`J_Hair`/`J_Hair_b` in Elias/Enzo.
- **Texture rule:** a texture swap is TEXTURE (file-level only) when the
  `*_color.dds` file exists for donor and recipient. UV layout was NOT
  measured — a TEXTURE verdict is not a fit proof.
- **Data rule:** book-named and custom characters (no model) prove at
  the data layer only: style/colour/catalog assignment, never geometry.
- **Refuse rule:** anything unknown returns `{ok:false,
  status:'MISSING'|'INVALID', reason, supply}` — exact reason + exact
  file/pack needed. No silent fallback, no invented value.
- **Verdicts:** PROVEN (mesh + joints) / TEXTURE (file-level) / DATA
  (data-layer only) / UNVERIFIED (file exists, meaning unproven) /
  REFUSED (ok:false + reason + supply).

## 2. Per-category results (16 categories)

"Proven on N characters" = same-character + cross-character matrix
among the 4 model-backed characters (12 ordered pairs), plus data-layer
coverage on the 4 data-only characters (custom, Bannon/Marquis, Finxsse,
Maime) where the category has an assignable value.

| # | Category | Mechanism (measured) | Model-backed (4) | Cross pairs (12) | Data-only (4) |
|---|---|---|---|---|---|
| 1 | clothing | Mesh transplant (`M_Tops/Bottoms/Shoes/Jacket/Underwear/Socks/Outfit`/wrists/kneepads/elbowpad) | PROVEN 4/4 own | **12/12 PROVEN** (transplant model — mesh added where recipient has none) | DATA 4/4 (catalog ids) |
| 2 | hairstyles | `M_Hair` mesh swap (+ `M_H_Other` Elias-only) | PROVEN 4/4 own | **6/12 PROVEN, 6/12 REFUSED** — Finn/Cass hair (J_Head-only) goes anywhere; Elias/Enzo rigged hair refuses everywhere else (see §3) | DATA 4/4 (10 Bannon-original styles; length gate via hair brick) |
| 3 | beard | NO geometry (no beard mesh/node/texture on any model) | REFUSED 4/4 as geometry | **0/12 PROVEN, 12/12 REFUSED** | DATA 4/4 (10 Bannon-original beard styles — style only, no geometry) |
| 4 | skin | Texture swap (`head_color` + `body_color`, both exist all 4) | TEXTURE 4/4 | **12/12 TEXTURE** (file-level; UV unmeasured) | DATA 4/4 (tone value) |
| 5 | hair | Colour: `hair_color.dds` ONLY Enzo; length/style: hair-brick data | TEXTURE 1 donor only | **3/12 TEXTURE** (Enzo donor), **9/12 REFUSED** (Finn/Cass/Elias have no `hair_color.dds`) | DATA 4/4 (11 dye colours; growth 1.0 mm/day Bannon-defined) |
| 6 | tattoos | NOTHING in hand (no mesh, no texture, no image) | REFUSED 4/4 | **0/12, 12/12 REFUSED** | REFUSED 4/4 (nothing to assign) |
| 7 | eyes | `M_EYE` mesh swap (`J_Eye_L/R` shared) | PROVEN 4/4 own | **12/12 PROVEN** (Enzo 578 verts vs 626 others — topology differs, noted) | DATA 4/4 |
| 8 | eyebrows | NO independent part (no brow mesh/node/texture; brows painted into `head_color.dds`) | REFUSED 4/4 independent | **0/12, 12/12 REFUSED** independent (bundled with skin-texture swap only) | REFUSED 4/4 (nothing to assign) |
| 9 | eyelashes | `M_TransB_eyelash` mesh swap (J_Head-driven, all 4) | PROVEN 4/4 own | **12/12 PROVEN** (name case differs `M_TransB` vs `M_transB` — same mesh) | DATA 4/4 |
| 10 | eye color | Texture swap (`eye_color.dds`, exists all 4; Enzo also per-eye L/R) | TEXTURE 4/4 | **12/12 TEXTURE** (file-level; UV unmeasured) | DATA 4/4 (colour value) |
| 11 | teeth | `M_Teeth` mesh swap (`J_lowerTeeth/J_upperTeeth` shared) | PROVEN 4/4 own | **12/12 PROVEN** (Elias 4,960 verts vs 4,700 others) | DATA 4/4 |
| 12 | face | `M_Head` mesh swap (shared joints; bboxes near-identical) | PROVEN 4/4 own | **12/12 PROVEN** | DATA 4/4 |
| 13 | body | `M_Body` mesh swap (108/109 joints, all core; Finn/Cass identical 12,699 verts) | PROVEN 4/4 own | **12/12 PROVEN** | DATA 4/4 |
| 14 | accessories | Mesh transplant (`M_U_Acce/U_acce/A_Acce/Pierce/Caruncle`) | PROVEN 3/4 own (Finn has NO accessory mesh — his wrist/kneepad/elbowpad meshes count under clothing) | **9/12 PROVEN, 3/12 REFUSED** (the 3 refusals are all Finn-as-donor: no mesh to give) | DATA 4/4 |
| 15 | masks | NOTHING in hand (no mesh/texture; Vega Mask DLC catalogued-not-in-hand) | REFUSED 4/4 | **0/12, 12/12 REFUSED** | DATA 1/4 (Maime wire mask only — book fact, no mesh); REFUSED 3/4 |
| 16 | face paint | NO paint mesh/texture as such; candidate carrier `M_Combinations`, meaning UNVERIFIED; `combinations_color.dds` ONLY Enzo | UNVERIFIED 1 donor only | **3/12 UNVERIFIED** (Enzo donor), **9/12 REFUSED** (no colour map) | REFUSED 4/4 (no part to assign) |

Totals across the 12-pair matrices: PROVEN 87, TEXTURE 27, UNVERIFIED
3, REFUSED 75 (of 192 ordered pairs). No morph targets exist in any
GLB (0 in every primitive) — body/face MORPH (sliders) is refused in
every category where it would apply; body/face change = whole-mesh
swap only.

## 3. Cross-character swaps — named results

### PROVEN (sampled; full 12-pair matrices in the brick's `swapMatrix()`)

- Finn hair → Elias, Finn hair → Enzo, Cass hair → Finn, Cass hair →
  Enzo (rig-less hair transplants anywhere).
- Elias tops → Finn (ADD — Finn has no `M_Tops`), Finn jacket → Elias
  (ADD), Cass bottoms → Finn (ADD), Enzo shoes → Finn, Enzo outfit →
  Cass (ADD), Enzo socks → Finn (ADD).
- Elias `M_H_Other` (2nd hair chunk) → Finn (ADD, PROVEN by joints).
- Enzo pierce → Finn (ADD), Elias `M_U_Acce` → Finn (ADD), Cass
  `M_U_acce` → Elias (ADD).
- Elias eyes → Cass, Enzo eyes → Finn, Elias teeth → Cass, Finn teeth
  → Enzo, Cass eyelashes → Elias, Finn eyelashes → Enzo, Finn head →
  Enzo, Cass body → Finn.
- Skin / eye color: every ordered pair TEXTURE (12/12 each).
- Bald (hide `M_Hair`): PROVEN on all 4 — removing a mesh needs no
  joints.

### REFUSED with exact reasons (required cases first)

- **Elias hair on Finn: REFUSED — 132 of 132 strand joints missing
  from Finn's skin (Finn has 0 hair joints).** Supply: a hair rig on
  Finn with joints matching the donor strands, or a re-rigged `M_Hair`.
- **Elias hair on Big Cass: REFUSED — 132/132 missing.** Same supply.
- Elias hair on Enzo: REFUSED — 108/132 missing (only 24 strand
  names coincide; e.g. `Hair_b00_01`… do not exist on Enzo).
- Enzo hair on Finn: REFUSED — 277/278 missing (only `J_Head`
  shared). Enzo hair on Cass: REFUSED — 277/278 missing. Enzo hair
  on Elias: REFUSED — 258/278 missing (only 20 coincide; e.g.
  `Hair_b100` is Enzo-only).
- **Big Cass beard on Enzo: REFUSED — no beard mesh or beard texture
  file exists on Cass to take.** Beard on these models can only be
  painted in `head_color.dds` or carried by the `M_Combinations`
  overlay, and Cass has no `combinations_color.dds`. (Any beard swap
  as geometry refuses the same way on all 12 pairs.)
- Finn/Cass/Elias as hair-colour donors: REFUSED — no
  `hair_color.dds` for Finn, Cass, or Elias (only Enzo has one).
- Finn/Cass/Elias as face-paint donors: REFUSED — no
  `combinations_color.dds` (only Enzo has one).
- Accessories from Finn: REFUSED on all 3 recipients — Finn has no
  accessory mesh to give (his wrist/kneepad/elbowpad meshes are
  clothing in this inventory).
- Tattoos / eyebrows (independent) / masks: REFUSED on all 12 pairs —
  no geometry or file exists (see §2 rows 6, 8, 15).
- Data-only donor as mesh source (e.g. Finxsse hair → Finn):
  REFUSED — donor has no model, there is no mesh to take.

### Counting-convention note (hair joints)

This lane counts weight>0 strand joints: Elias 132, Enzo 277. The
parallel lane counts all hair joints in the skin including the 2
zero-influence grouping nodes per rig: Elias 134, Enzo 287. Same
geometry, different convention — the refusals are identical, only the
totals differ (132 vs 134; 277 vs 287). Its `src/hair-joints.json`
(134 / 287) independently confirms the joint sets measured here.

## 4. Book-named people + custom character (data layer only)

- **Custom character:** no model in hand. Hairstyle/beard/clothing/
  skin/eye-colour assignments work as DATA (e.g. mohawk, goatee,
  `sf-ryu-top` as a catalog id). Every explicit mesh request (e.g.
  `M_Head`) REFUSES "no model in hand". Tattoos/eyebrows refuse even
  in data — nothing to assign.
- **Bannon / Marquis Deshaun Whitacre:** book-named, data only.
  "Bannon" is Marquis's persona / defense mechanism, NOT a separate
  body (Book 1 notes; cast file: "Marquis Whitacre (The Free
  Agent)", Protagonist/Redeemed Anti-Hero). Hairstyle/beard DATA ok;
  mesh swaps refuse; tattoos refuse.
- **Finxsse:** book-named, data only. Cast file: AWE Asset, "The
  Street Avenger (Independent brawler)", Independent Variable; Book 5
  Level 99 Team Resistance with Maime. Hairstyle/beard DATA ok; mesh
  swaps refuse.
- **Maime:** book-named, data only. Book 5 Level 99: "Maime turned
  around, the wire mask glinting in the drone light"; Team Resistance
  (Maime, Finxsse, Stick-Up, Cain Elias, Atlas Vance); runs SUNDAY
  NIGHT CORE UNLOCKED pirate feed; also the inner antagonist voice
  born in the jail cell — a part of Marquis, not a separate body.
  Wire mask assigns as DATA (book fact, NO mesh in hand). All mesh
  swaps refuse.
- The parallel lane's engine does NOT enumerate book-named people
  (it takes any name with `model: null` and refuses `NO_MODEL`);
  it cites 86 book-named people as a brief-given count, not
  re-counted. This lane proves 3 named people with book citations;
  the 86 figure is not verified here.

## 5. Divergences with the parallel swap lane (reconcile before landing)

The two bricks agree on every measured fact (mesh lists, joint counts,
no beard/tattoo/mask/paint/brow geometry, rigged-hair refusals). They
disagree on two engine rules and differ in scope:

1. **Rigged hair — transplant vs unrigged fallback.** This lane
   refuses Elias/Enzo hair onto foreign models (the hair AS IT EXISTS
   on the donor, strand joints driving it). The parallel lane ALSO
   refuses the rigged part — but registers a separate UNRIGGED mesh
   part (`elias-hair` / `enzo-hair`: the `M_Hair` mesh with strands
   at rest, rigid to `J_Head`) that it allows anywhere. Both are
   coherent; they answer different questions. If the owner wants
   "Elias's hair shape on Finn", the unrigged fallback is the honest
   form — and it must be labelled unrigged (strands will not move),
   not presented as the rigged transplant.
2. **Clothing / accessories — transplant (ADD) vs shared-slot
   strictness.** This lane transplants a donor mesh onto a recipient
   that lacks it (ADD), because the mesh is self-contained and its
   joints exist in the recipient skin (e.g. Elias tops → Finn
   PROVEN). The parallel lane refuses when the TARGET lacks that
   exact mesh name (e.g. `elias-tops` → Cass `MISSING_MESH`,
   `finn-jacket` → Elias `MISSING_MESH`, `enzo-pierce` → Finn
   `MISSING_MESH`), on the grounds that these GLBs are baked
   per-model files, not a separable CAS library. It also treats
   case-differing names as different meshes (`M_U_acce` vs
   `M_U_Acce`, `M_L_a_acce` vs `M_L_A_Acce` — this lane agrees they
   are distinct names; it differs only on whether a missing-name
   transplant is an ADD or a refusal). Neither rule is render-proven.
   The reconciled engine must pick one rule and say which — and a
   visual fit check is owed either way (clipping/scale unverified).
3. **Scope this lane lacks, the parallel lane has:** a 60-attire +
   40-head/body layer model with conflicts (`LAYER_OCCUPIED`,
   hair-vs-bald, mask-vs-face-paint `faceOverlay`, beard-vs-
   clean-shaven, 61st-layer `LAYER_FULL`), 200 CAS slots + 10,000
   extension cap with `SLOT_CAP`, and mode persistence (Story /
   Career / Universe write-through to a JSON save; Exhibition
   overlay discarded by `endSession()`). This lane covers
   persistence only via the hair-growth brick's mode sessions (hair
   length/style), not for part swaps.
4. **Scope the parallel lane lacks, this lane has:** texture-level
   verdicts (TEXTURE/UNVERIFIED with per-character DDS presence),
   the full 12-pair matrix per category, book-named people with
   citations, and the CAS-parts `MODEL_SLOTS` corrections (§6).

## 6. Corrections found by this lane

- **CAS-parts lane `MODEL_SLOTS` is wrong in four places** (re-
  measured from the GLBs 2026-11-23): it gives Finn `M_Tops`,
  `M_U_Acce`, `M_L_a_acce`, `M_R_wrist` (Finn has none — his
  clothing is `M_Jacket` + `M_Underwear` + kneepads + elbowpad +
  wrists); it gives Cass `M_Tops` (none — bare `M_Body` +
  `M_U_acce`); it gives Enzo `M_Tops` (none — `M_Outfit` +
  `M_Socks` instead); it omits Elias `M_transB_eyeshadow` /
  `M_Head_Caruncle` and the kneepad/elbowpad meshes. The swap
  brick uses the corrected table in `bannon-cas-swappable-inventory.md`.
- **Duplicate-`missing` collision in this lane's own first draft:**
  the brick defined `function missing(reason, extra)` (refusal
  helper) AND `function missing()` (missing-map API) — the second
  hoisted over the first, so every refusal returned the whole
  missing-map instead of `{ok:false, reason, supply}`. Caught by
  the test run (42 failures), fixed by renaming the helper to
  `refuse()`; final run 158/158. **The hair-growth brick has the
  SAME latent collision** (`missing(reason, extra)` line 58 vs
  `missing()` line 803) — currently UNTRIGGERED there because its
  refusal paths all go through `fail()`, never `missing()`. Flagged
  for its owner lane; this lane did not edit another lane's file.
- **Hair-lane beard correction (new claim, NOT verified by this
  lane):** the hair-growth brick was updated during this run to say
  beard EXISTS — painted into `head_color.dds` on all 4 fighters
  (eye-checked) + `M_Combinations` strand cards (textured on Enzo,
  flat on Finn/Cass/Elias), with 5 verified 2K26 CAS facial-hair
  categories from `ENG.strings.json`. This lane did NO texture/
  visual check and does NOT claim that verification. What is
  undisputed across lanes: no `M_Beard` mesh, no beard joints, no
  per-stage beard variants in hand. This lane's beard verdicts stay
  as measured here (geometry REFUSED; carrier UNVERIFIED-by-this-
  lane) until the texture claim is reconciled by the coordinator —
  do not present the eye-checked claim as this lane's proof.
- **Hair-lane attire base correction:** `baseSlotCount2K26` is now 2
  (two attire slots per superstar — in-ring + entrance), 200 CAS
  slots, 2,000 image slots (research-lane verified). Consistent
  with what this lane cited; this lane's brick never encoded the
  old TBD(null) value, so no change was needed.

## 7. Landing prep — big-batch plan (DO NOT PUSH from this lane)

GitHub checks done read-only in this lane (account `mhvnsnt`,
connected): no code in `mhvnsnt/Bannon` matches `BANNON_CAS_SWAP`
or `bannon-cas-parts` (search 0 results) — neither lane has landed.
No open PR/issue matches "cas swap". `list_branches` is NOT in the
connector's reviewed read-only set, so branch collision could NOT be
verified from here — the git-authed lane must check with
`git ls-remote` before creating the branch. Freshest `muse/web-upgrade`
anchor available read-only: PR #406's base, sha
`236f5ff6380e88e2182bfbd9939b2bef39512399` (2026-11-23T01:01:48Z).
Repo docs already reference the 4 fighter GLBs by workspace path
(`docs/bannon-models-inventory.md`, `docs/bannon-list3-cak-done.md`)
and the `.mcd` sources are indexed in
`assets/models/2k26/joemashups-index.json` — but no evidence the GLB
binaries themselves are in the repo; the git-authed lane must verify.

### Target

- Repo: `mhvnsnt/Bannon` (private).
- Branch (proposed, verify no collision first): `muse/cas-swap-proof`.
- PR base (target): `muse/web-upgrade`.
- Do NOT merge from the PR — the merge coordinator owns sequencing
  (same rule as PR #399). No push/merge was attempted by this lane;
  the GitHub connector here is text-only and cannot push binaries.

### Batch A — text only (landable by the git-authed lane; ~180 KB)

| # | Workspace file | Repo path (proposed) | Kind | Bytes |
|---|---|---|---|---|
| A1 | `bannon-cas-swap/bannon-cas-swap.js` | `tools/wwe2k26/bricks/BANNON_CAS_SWAP.js` | text (JS) | 40,951 |
| A2 | `bannon-cas-swap/bannon-cas-swap.test.cjs` | `tools/wwe2k26/bricks/BANNON_CAS_SWAP.test.cjs` | text (JS) | 15,738 |
| A3 | `bannon-cas-swappable-inventory.md` | `docs/bannon-cas-swappable-inventory.md` | text (MD) | 26,999 |
| A4 | `bannon-cas-swap-proof.md` (this file) | `docs/bannon-cas-swap-proof.md` | text (MD) | — (this file) |
| A5 | `bannon-cas-swap/src/cas-swap.js` (parallel lane) | reconcile with A1 first — see §5 | text (JS) | 37,149 dir total |
| A6 | `bannon-cas-swap/src/inventory.js` (parallel lane) | reconcile with A1/A3 first | text (JS) | (in A5 total) |
| A7 | `bannon-cas-swap/src/persistence.js` (parallel lane) | `tools/wwe2k26/bricks/BANNON_CAS_SWAP_PERSISTENCE.js` (proposed, if kept) | text (JS) | (in A5 total) |
| A8 | `bannon-cas-swap/src/hair-joints.json` (parallel lane) | `tools/wwe2k26/bricks/BANNON_CAS_SWAP_HAIR_JOINTS.json` (proposed) | text (JSON) | (in A5 total) |
| A9 | `bannon-cas-swap/test/cas-swap.test.cjs` (parallel lane) | reconcile with A2 first | text (JS) | 21,684 |
| A10 | `bannon-cas-swap/BANNON_CAS_SWAP.md` (parallel lane) | `docs/BANNON_CAS_SWAP.md` (proposed) | text (MD) | 10,041 |

**Reconciliation gate (before Batch A lands):** A1+A2 (this lane) and
A5–A10 (parallel lane) overlap in purpose. The merge coordinator (or
one lane) must pick ONE swap engine rule for §5 items 1–2 (rigged
hair: refuse vs unrigged fallback; clothing: transplant-ADD vs
shared-slot strict) and merge the layer/conflict model (§5 item 3)
and the texture verdicts (§5 item 4) into it. Landing both engines
unreconciled would ship two contradictory swap rules.

**Dependency (Batch A2, same PR or immediate follow-up):** the hair-
growth brick (`bannon-hair-growth-bricks/bannon-hair-growth.js` +
`.test.cjs` + `.md`, ~86 KB workspace) is also unlanded (repo search
for `BANNON_HAIR_GROWTH`: 0 results). The swap brick's hair/beard
length gates inject it optionally (`setHairGrowth()`), so the swap
brick lands and runs WITHOUT it — but without it, style-length gates
are unchecked. Land it alongside, or record the gate as unchecked.

### Batch B — binaries (git-authed machine / VM ONLY — the connector cannot push these)

| # | Workspace files | Repo path (proposed, verify on machine) | Kind | Bytes |
|---|---|---|---|---|
| B1 | `bannon-list3-work/glb/finn_balor_2019.glb` | `assets/models/2k26/cas-swap/finn_balor_2019.glb` (proposed) | binary (GLB) | 3,551,084 |
| B2 | `bannon-list3-work/glb/big_cass.glb` | `assets/models/2k26/cas-swap/big_cass.glb` (proposed) | binary (GLB) | 4,040,840 |
| B3 | `bannon-list3-work/glb/elias.glb` | `assets/models/2k26/cas-swap/elias.glb` (proposed) | binary (GLB) | 3,706,116 |
| B4 | `bannon-list3-work/glb/enzo_amore.glb` | `assets/models/2k26/cas-swap/enzo_amore.glb` (proposed) | binary (GLB) | 3,580,532 |
| B5 | 55 `*_color.dds` files (4 characters) | `assets/models/2k26/cas-swap/textures/` (proposed) | binary (DDS) | 75,418,556 |
| B6 | 4 textured fighter GLBs (`glb-textured/`) | only if the deploy needs textured models instead of B1–B4 + B5 | binary (GLB) | 27,013,784 |

- B1–B4 total: 15,078,128 B. B1–B5 total: ~90.5 MB.
- **Do NOT land:** the `mcd-stage/` port dirs (~376 MB: EnzoAndCass
  143,552,148 + Elias 113,577,156 + Finn 119,422,620) — staging only;
  the full per-character DDS sets (122 files, ~298 MB incl. `_nrm` /
  `_flow` / `_rai`) — land B5 (colour only) or convert to smaller
  web formats on the git-authed machine; the 13 weapon GLBs in
  `glb/` (not fighters); the `glb-textured/` 13 non-fighter files.
- The git-authed lane must also: CHECKPOINT first (established
  convention), `node --check` both bricks, run both test suites
  (158 + 27), secrets-grep, verify the 4 GLBs are not already in the
  repo under another path, add any landed binary dir to BOTH deploy
  lists (the Tier 0 lesson: files outside both deploy lists 404
  live), then open the PR vs `muse/web-upgrade`.

## 8. What is playable now

- **Headless only, nothing live, nothing in-game.** What exists is a
  proven decision procedure: for any of the 16 categories, any of the
  8 characters, and any donor→recipient pair, the brick answers
  PROVEN / TEXTURE / DATA / UNVERIFIED / REFUSED with the exact
  reason — 158 headless tests pass, plus the parallel lane's 27.
- The hair-growth rules the swaps depend on are also headless-proven
  (21/21): growth 1.0 mm/day scalp / 1.2 mm/day beard (Bannon-
  defined), shaved→buzz 3d / short 15d / medium 60d / long 150d,
  Story/Career/Universe persist, Exhibition reverts.
- The CAS-parts catalog the custom/book data assignments draw on is
  headless-proven (31/31 at final re-run): 200 CAS slots, 2,000
  image slots, 60+40 layers, 2 attire slots per superstar, 14/15
  Street Fighter Elite Pack names, OrionRewards 113-part join.
- **No swapped character has been rendered or played.** No
  `BANNON_CAS_SWAP` code is appended to any live build, no CAS
  picker exists, no part is choosable in-game. The choosable
  inventory stands: 3 of 28 2K26 systems choosable, CAS not among
  them.

## 9. Still blocked — exact blockers in plain words

1. **Rigged hair cannot move between models.** Elias's long hair
   needs 132 strand joints and Enzo's needs 277; Finn and Big Cass
   have zero hair joints, and the two rigs share only 20–24 strand
   names. The blocker is a missing rig: either author hair joints
   onto Finn/Cass, or re-rig the donor hair to the shared core
   skeleton, or accept the parallel lane's unrigged fallback (hair
   shape rigid to the head, strands frozen). A file copy alone will
   not work.
2. **Beard, tattoos, masks, eyebrows, and face paint have no
   geometry.** There is no beard mesh, no tattoo file, no mask mesh,
   no brow mesh, and no proven face-paint part in hand on any of the
   4 models. The blocker is missing source assets: a beard mesh (or
   the `combinations_color.dds` texture check proving the overlay
   carries the beard — claimed eye-checked by the hair lane, not
   verified by this lane), tattoo image files, the Vega Mask DLC,
   a brow part table, and a face-paint part table (82/83 CAS screens
   still unparsed; the full 2K26 CAS part library is not decoded).
3. **Body/face shape sliders have no mechanism.** Zero morph
   targets exist in any GLB, so there is no way to morph a body or
   face — only whole-mesh swaps. The blocker is missing authored
   morph targets (or a 2K26 morph-table decode).
4. **No model exists for the book-named people or a custom
   character.** Bannon/Marquis, Finxsse, Maime, and any custom
   character are names + data only. The blocker is a missing model
   GLB per character (or a Create-A-Wrestler authoring pass).
5. **Texture swaps are file-level only.** UV compatibility between
   characters was not measured, so a TEXTURE verdict does not mean
   the texture will look right on the other body. The blocker is
   an unmeasured UV comparison (or a render check).
6. **Nothing is rendered or playable.** The blocker is the whole
   landing + wiring chain: reconcile the two swap bricks (§5),
   land Batch A (+ optional Batch B) via a git-authed machine, wire
   the brick into a CAS picker / Edit Character screen, append it
   to the live build, and eye-check swapped characters in Blender
   and on the phone. The connector cannot push binaries, and this
   lane did not push or merge anything.
7. **Two swap engines exist.** The blocker is a coordination call:
   one engine rule for rigged hair and one for clothing ADD vs
   slot-strictness (§5). Landing both unreconciled ships two
   contradictory answers to "can Elias's hair go on Finn?"
