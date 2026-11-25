# Bannon CAS swap — RECONCILIATION (one rule, coordinator lane D, 2026-11-23)

Owner: mhvnsnt. Repo: mhvnsnt/Bannon. Base: `muse/web-upgrade`.

## Status

**RECONCILED.** The two swap engines disagreed when the proof lane wrote
its record (`docs/bannon-cas-swap-proof.md` §5). Both engines have since
been corrected — in code, in their own headers, dated 2026-11-22 — to the
SAME one rule set below, and this lane PROVED the agreement with a
cross-engine check: `BANNON_CAS_SWAP_RECONCILE_CHECK.cjs`,
**37 passed, 0 failed** (run from the landed layout, 2026-11-23).
The proof doc's §5 is SUPERSEDED by this document; do not quote it.

## The ONE rule (both engines implement it)

### (a) Rigged hair REFUSES cross-model — there is NO unrigged fallback

- Elias `M_Hair` is driven by 134 strand joints, Enzo `M_Hair` by 287
  (all-joints count, incl. 2 zero-influence grouping nodes per rig;
  weight>0 count: Elias 132, Enzo 277 — same geometry, different
  convention). Finn and Big Cass have 0 hair joints.
- The parallel lane's original "unrigged fallback" (`elias-hair` /
  `enzo-hair` as unrigged mesh parts) was the SAME mesh: its
  `WEIGHTS_0` still points at strand joints the target does not have.
  Transplanting it "unrigged" would need the weights stripped /
  re-rigged to `J_Head` — a re-rig, not a fallback. There is no safe
  fallback to offer, so the ids are the rigged parts and they refuse
  cross-model with `MISSING_JOINTS` (parallel engine) / `REFUSED` +
  `missingJoints` (matrix engine), naming the missing joints.
- What DOES work: Finn/Cass hair (J_Head-only, 0 strand joints)
  transplants anywhere; rigged hair fits its own model; bald/hide
  always works (removing a mesh needs no joints).

### (b) Clothing / accessories are SHARED-SLOT STRICT — no transplant-ADD

- A mesh applies only onto a target whose GLB already has that exact
  mesh name (case-sensitive). Otherwise refuse `MISSING_MESH`, naming
  the exact mesh.
- The matrix lane's original transplant-ADD rule is RETIRED: the meshes
  are baked per model with no refit step in hand, so grafting a mesh
  onto a body that lacks the slot invents a fit (clip/float unverified).
  The joint-compat proof (every non-hair mesh passes on every
  recipient) shows the joints would fit — it does NOT show the mesh
  fits the body. Shared-slot strict is the honest rule until a refit
  step or the real 2K26 CAS part assets exist.
- Decided cases (proven in both engines, 37/37 check): Elias tops →
  Finn REFUSES (Finn has no `M_Tops`); Finn jacket → Elias REFUSES;
  Enzo pierce → Finn REFUSES; Cass bottoms → Finn REFUSES (Finn has
  no `M_Bottoms`); Elias bottoms → Cass APPLIES (`M_Bottoms` shared);
  Finn shoes → Elias APPLIES (`M_Shoes` shared).

### (c) Beard geometry EXISTS — carrier is M_Combinations + painted head_color

- No mesh is NAMED `M_Beard` — the beard is real anyway. It lives in
  (a) `M_Combinations`, a front-face chin-to-brow overlay mesh on all
  4 models (beard-zone verts Finn 460, Cass 334, Elias 1,360,
  Enzo 1,145; 100% rigid to `J_Head`, no beard joint), textured with
  hair-strand alpha cards on Enzo (`combinations_color.dds`) and flat
  on the other three; and (b) beard stubble PAINTED into
  `head_color.dds` on `M_Head` (all 4 fighters, eye-checked).
- The old "no beard mesh" claim in both lanes is RETIRED — it searched
  names only. Beard parts (`finn/cass/elias/enzo-beard`) are registered
  on `M_Combinations` and swap on the shared-slot rule; beard STYLES
  (10 Bannon-original) are data via the hair-growth brick, length-gated.
- Still missing: per-stage `head_color` variants (each fighter has only
  their own default painted beard) and the region mapping from the 5
  verified 2K26 CAS facial-hair categories (BEARD / FULL BEARD /
  GOATEE / MOUSTACHE / SIDEBURNS, from `ENG.strings.json`, 112,310
  strings) to zones inside `M_Combinations`. Face-paint meaning on
  `M_Combinations` is still UNVERIFIED (beard vs paint vs other overlay).

## What each engine owns (complementary, not competing)

| | Matrix engine `BANNON_CAS_SWAP.js` | Roster/layer engine `cas-swap/src/` |
|---|---|---|
| Answers | PROVEN / TEXTURE / DATA / UNVERIFIED / REFUSED per (category, donor, recipient) | apply/refuse per (part, character, attire slot), with layers + persistence |
| Unique scope | Full 12-pair matrix per category; texture verdicts (per-character DDS presence); book-named people with citations (Bannon/Marquis, Finxsse, Maime); corrected `MODEL_MESHES` | 60 attire + 40 head/body layer pools; conflicts (`LAYER_OCCUPIED`, `faceOverlay`, beard-vs-clean-shaven, hair-vs-bald, `LAYER_FULL`); 2 attire slots (in-ring / entrance); mode persistence (Story/Career/Universe write-through, Exhibition overlay discarded) |
| Tests | 161/161 | 29/29 (`node --test`) |
| Shared facts | Same mesh lists (re-measured from the GLBs); same hair-joint sets; same beard carrier; same empty categories (tattoos, masks, face paint, eyebrows — no geometry on any model); same no-morph-targets fact (0 in every GLB — body/face change is whole-mesh swap only) | |

Both engines use the corrected mesh tables, never the parallel
CAS-parts lane's `MODEL_SLOTS` (wrong in 4+ places: Finn has no
`M_Tops` / `M_U_Acce` / `M_L_a_acce` / `M_R_wrist`; Cass has no
`M_Tops`; Enzo has no `M_Tops`; Elias `M_transB_eyeshadow` /
`M_Head_Caruncle` omitted). The cross-check asserts the corrected
tables in both engines.

## Known divergence NOT resolved in code (documented decision, follow-up owed)

**Caps: CAW-infinite (MERGED PR #412) says unlimited; the landed swap
engines still encode 2K26-base caps.** The parallel engine caps the
roster at 10,000 (`SLOT_CAP`) and the layer pools at 60/40
(`LAYER_FULL`); the hair-growth brick caps the attire extension at
10,000. PR #412 explicitly retires the 10,000 cap for Bannon
("unlimited CAW slots, attire slots and layers; only a warning
threshold"). Decision: **for Bannon characters, CAW-infinite governs —
unlimited; the 60+40 / 200 / 2,000 / 10,000 numbers stay true as
2K26-BASE values only.** The caps in the landed engines are 2K26-base
modelling, and the wiring lane must NOT enforce `SLOT_CAP` /
`LAYER_FULL` on Bannon characters (gate them behind a 2K26-base-fidelity
mode, or bypass them on the CAW-infinite resolver path). This lane did
NOT rewrite the engines' caps, because their own tests assert the
2K26-base behaviour; changing the numbers without changing the tests
would ship a lie. The follow-up is a Bannon-mode flag + a test proving
a 61st layer and a 10,001st character succeed — owed before the CAS
picker ships.

## Landing fixes applied in this PR (staged copies only)

- **Hair-growth brick dead-code trap REMOVED.** `bannon-hair-growth.js`
  defined `function missing(reason, extra)` (line 63) AND `function
  missing()` (the map API, line 1549). The later declaration wins in
  JS, so the helper was dead (zero call sites — all refusals go through
  `fail()`) but any future `missing('reason')` call would have returned
  the whole missing-map instead of a refusal. Removed in the landed
  copy, with a comment at the site; the `missing()` API is untouched.
  Hair tests still pass: 30/30 after the removal.
- **Test requires re-pointed to landed filenames** (staged test copies
  only): `BANNON_HAIR_GROWTH.test.cjs` and `BANNON_CAS_SWAP.test.cjs`
  now require `./BANNON_HAIR_GROWTH.js` / `./BANNON_CAS_SWAP.js`
  (the swap test previously required the hair brick via a workspace
  path `../bannon-hair-growth-bricks/…`, which does not exist in the
  repo). All suites re-run from the landed layout: hair 30/30, matrix
  swap 161/161, roster swap 29/29, reconcile check 37/37.
- **Stale docs corrected at landing.** The workspace hair-growth record
  still said 19 tests / attire base TBD (null); the landed
  `docs/bannon-hair-growth-bricks.md` is rewritten to the current
  30-test state (RDR2 curve, beard corrected, base 2 slots). The
  parallel lane's `docs/BANNON_CAS_SWAP.md` still said "Elias hair →
  any model" under "What swaps WORK"; the landed copy carries a
  correction header (the code + this doc supersede that line). The
  matrix lane's `docs/bannon-cas-swap-proof.md` §5 is superseded by
  this document (header note on the landed copy).

## Files landed by this PR

Under `tools/wwe2k26/bricks/`: `BANNON_CAS_SWAP.js`,
`BANNON_CAS_SWAP.test.cjs`, `BANNON_CAS_SWAP_RECONCILE_CHECK.cjs`,
`BANNON_HAIR_GROWTH.js`, `BANNON_HAIR_GROWTH.test.cjs`,
`cas-swap/src/cas-swap.js`, `cas-swap/src/inventory.js`,
`cas-swap/src/persistence.js`, `cas-swap/src/hair-joints.json`,
`cas-swap/test/cas-swap.test.cjs`.
Under `docs/`: `bannon-cas-swap-reconciliation.md` (this file),
`bannon-cas-swappable-inventory.md`, `bannon-cas-swap-proof.md`,
`BANNON_CAS_SWAP.md`, `bannon-hair-growth-bricks.md`.

## Still blocked — exact blockers in plain words

1. **Rigged hair cannot move between models.** Elias hair needs 132
   strand joints, Enzo's 277; Finn/Cass have zero; the rigs share only
   20–24 strand names. The blocker is a missing rig: author hair joints
   onto Finn/Cass, re-rig the donor hair to the shared core skeleton,
   or accept hair that does not move. A file copy alone will not work.
2. **Beard, tattoos, masks, eyebrows, face paint have no per-part
   geometry.** Beard exists only as the whole-overlay `M_Combinations`
   + painted texture (no per-stage variants, no zone mapping); tattoos,
   masks, brows and face paint have nothing at all. The blocker is
   missing source assets / part tables (82/83 CAS screens unparsed).
3. **Body/face shape sliders have no mechanism.** Zero morph targets in
   any GLB — only whole-mesh swaps. The blocker is missing authored
   morph targets (or a 2K26 morph-table decode).
4. **No model exists for book-named people or a custom character.**
   Bannon/Marquis, Finxsse, Maime and any custom character are names +
   data only. The blocker is a missing model GLB per character (or a
   Create-A-Wrestler authoring pass).
5. **Texture swaps are file-level only.** UV compatibility was not
   measured, so a TEXTURE verdict does not mean the texture will look
   right on the other body. The blocker is an unmeasured UV comparison
   (or a render check).
6. **Nothing is rendered or playable.** No swapped character has been
   rendered or played; no CAS picker exists; no part is choosable
   in-game; nothing is appended to the live build. The blocker is the
   whole landing + wiring chain: wire the reconciled engines into a CAS
   picker / Edit Character screen, append to the live build, eye-check
   swapped characters in Blender and on the phone. Binaries (4 fighter
   GLBs, 15 MB; colour DDS set, 75 MB) cannot go through the text-only
   connector and need a git-authed machine / VM.
