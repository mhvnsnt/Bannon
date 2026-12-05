# PART-SWAP PROGRAM — SEQUENCED LANE PLAN

**Lane:** p1 (scoping, planning only) · **Date:** 2026-11-23 · **Coordinator:** working-game coordinator (0148c7dc)
**Order:** Mars, 2026-11-23 ~06:03 — set Bannon's game up like 2K26's part-fit system, STRAIGHT FROM the 2K26 files and code.
**Standing rules (AGENTS.md, Mars's words):** NEVER DO FROM SCRATCH WHAT'S ALREADY BEEN DONE — "go in their files and code" means use the ALREADY-decoded/decrypted/torn-down work, NEVER a from-scratch teardown. From-scratch only when (a) we HAVE to (genuine gap — nothing exists) or (b) it's innovative. NEVER HAND-TOOL WHAT'S ALREADY BEEN MADE — if it exists in game files or community work, PULL IT.

**No engine code, no pushes, no repo modifications in this lane.** Read-only verification only.

---

## 0. What Mars's 06:03 order means for sequencing

1. **2K26-first, decode-first.** The decode lane (PS-1) goes FIRST because every engine lane after it builds from decoded 2K26 data (record semantics, category names, region hashes) — not from invented mechanisms. The one engine lane that can run in parallel with PS-1 is slot proof (PS-2), because its mechanism (`setPart`) is already proven and it needs no decode output.
2. **Already-decoded work only.** PS-1 decodes from files IN HAND with `decode_jtables.py` (already written, Bannon's own new work) and the existing `survey-bf01.json` — it does not re-derive the format. The fg-04 lane already proved there is no public 2K26 decompilation/exe source (Denuvo DRM; the scene works at file level), so "straight from the files and code" is satisfied at the file level. The exe is OUT of scope for this program unless a gap forces it and the coordinator makes a fresh decision — see §6, gate G3.
3. **No from-scratch teardown anywhere in this plan.** Every lane names the existing work it builds from. The only genuinely-new work in the program is: the `CASBodyAdjustments` record semantics (nobody has decoded them — community or us), the hair-chain copy (no public doc of how 2K26 handles hair chains on transfer), and the gray-beard head/face path (no beard mesh exists anywhere — §5). Those three are the (a)-clause exceptions: genuine gaps, nothing exists.
4. **One writer per file.** PS-2 and PS-3 both touch `BANNON_CUSTOMIZE.html` — they run SEQUENCED, not in parallel (AGENTS.md: two writers in one workdir/file is a hazard).
5. **The universal rig is a dependency, not a lane in this program.** PS-5 is an interface spec (§3, PS-5), not a re-plan.

---

## 1. Existing-work inventory (verified this lane — build from this, don't re-derive)

| What | Where | Status (verified 2026-11-23) |
|---|---|---|
| Part-swap research report | `~/workspace/bannon-2k26-part-swap/REPORT.md` (36 KB) | Every claim cited to file + line/field; [C]/[O] provenance marked. REPORT §9 is a 10-step plan; this plan sequences the steer's 9 items and notes REPORT Step 4 (donor-blend bake pipeline) as a coordinator decision (§7, Q1). |
| The steer | `~/workspace/bannon-working-game/STEER-PART-SWAP.md` | 9 missing items, in order. This plan's input. |
| fg-04 exe survey | `~/workspace/bannon-fg04-exe/REPORT.md` | No public 2K26 decomp/exe source (Denuvo); file-level scene only; fg-04 already extracted (PR #374 merged); staged exe reference at `bannon-fg04-exe/fg04/`. |
| `setPart` (joint-name remap + fit + push-out) | Repo `tools/bricks-2k26/BANNON_CUSTOMIZE.html` v1.1.0, PR #306, lines 366–495 | 11/11 proof stages (`bannon-customization/docs/2K26-CUSTOMIZE.md`). `_fitTo` L557, `_pushOutOfBody` L595 (48 bands, 3% + 5 mm). Uint16 JOINTS_0 upgrade included. |
| `swapPart` / `swapHair` + hair-chain-copy follow-up | Repo `tools/bricks-2k26/BANNON_BODY_MORPHS.html` v1.1.0 | Donor blends; 12 2K26 regions REGISTERED with `liveGeometry: false`; `J_Head` fallback for donor hair bones (documented follow-up: copy the chain). NOTE: `swapPart` (PR #268) does NOT have CUSTOMIZE's Uint16 upgrade — PS-2/PS-3 folds it in. |
| SCULPT (skin-weighted bind-space deform) | Repo `src/modules/sculpt.html` | 12 regions from skin weights; the right engine for target-less GLBs. |
| 14,440-part catalog | Repo `src/data/caw2k26-parts.ts` (1.28 MB, blob `30cdbd70…`) + `assets/creation/wwe2k26-caw-parts.json` | ID-only; PR #224 (our jtable decode — the only public one). |
| 54-category mapping | Repo `src/data/caw2k26.ts` (313 lines) + `docs/2K26-CAW.md` §1.1 | Face 18 / Body 12 / Attire 24. |
| Slots file (25 mesh / 23 texture / 6 unmapped) | `~/workspace/bannon-customization/wwe2k26-customize-slots.json` (532-GLB survey) | **Verified this lane:** 25 mesh slots, statuses 47 `mechanism` / 1 `proven` (HAIR, PR #268) / 6 `unmapped` (BODY_TYPE, HEAD_TYPE, CASTextures, SkinColors, HORN, KICKPADS). |
| WH socket/layer designs | Repo `assets/creation/western-heart/` (`PARTS-REGISTRY.json` v3: 1,192 parts, 21 suite_slots; `PARTS-CLOTHING-SYSTEM-SPEC.md`; `creation-suite-ui/js/morph-targets.js`) | Socket+offset model for RIGID accessories only; per-item ops table; layer-stack UI design. Sockets are the fallback, not the primary mechanism (2K26's skin-remap is proven). |
| `CASBodyAdjustments.jsfb` | `~/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS/CASBodyAdjustments.jsfb` | **Verified in hand:** 223,224 B, 8,850 records, file_id `Body`. f4 = 1.0f in all records; f2 = small sequential ints; f3 absent in all. Structure surveyed (`bannon-2k26-part-swap/survey-bf01.json`); record semantics NOT decoded. |
| 12 `Body_Morph` region files | `.../bakedfile01-CAS/Body_Morph/<Region>/<Region>_{00000,10000}.jsfb` | **Verified in hand:** all 112 B; min/max pairs byte-identical (Chest md5 `343ef995…` both). FlatBuffer, file_id `Body`, 10-element root vector, 16-byte hash payload at 0x20+. Hashes do NOT resolve to any extracted file yet. |
| `CASPartCategories.jsfb` (99 records) | `.../bakedfile01-CAS/CASPartCategories.jsfb` | In hand; full dump at `bannon-2k26-part-swap/dump-out/CASPartCategories.jsfb.dump.json`. Names `FULLBODY_BLEND` (71), `BODY_MORPH`→`FullBody_Type` (74). Packed f2/f3/f4 ints (5121/6145/7169/8193) unverified — correlation pass in PS-1. |
| `CASPartTags.jsfb` (132 records) | `.../bakedfile01-CAS/CASPartTags.jsfb` | In hand; hash-linked, meanings undecided — correlation pass in PS-1. |
| `CASFacialParts.jsfb` (112 records) | `.../bakedfile01-CAS/CASFacialParts.jsfb` | In hand; count matches the 112 face morph targets on the 2K19 GLB — correlation worth investigating, NOT proven. PS-1. |
| `BodyTypeMatrixData.jsfb` (39 records) | `.../bakedfile01-CAS/BodyTypeMatrixData.jsfb` | In hand (body-template matrix). PS-1 context. |
| `decode_jtables.py` | Repo `tools/caw2k26/` (+ `~/workspace/bannon-2k26-caw/payload/tools/caw2k26/`) | Written; the only public jtable decoder. PS-1 runs it. |
| `graft_hair.py` | `~/workspace/bannon-pablo-goldust/reskin/graft_hair.py` | **Verified this lane: NO guard** — re-running on an already-grafted GLB appends a SECOND hair mesh (AGENTS.md, Pablo v2). PS-6 adds the guard. |
| `swap_part.py` | `~/workspace/bannon-body-morphs/swap_part.py` | Outfit-transfer recipe (nearest body vertex + falloff + 4 mm push). PS-6 / REPORT Step 4. |
| `retarget_named.py` | 6 workdirs incl. `bannon-locomotive-perfected/tools/`, `bannon-full-2k26-pull/wk1-wk2/` | Canonical-skeleton retarget (universal rig's tool). NOTE: its built-in vector strip is dead code (W1 finding) — post-retarget hair-aware strip is the working path; do NOT modify the tool. |
| `repair_skin.py` | `~/workspace/bannon-model-gap/build-list/`, `~/workspace/bannon-lod-animal/tools-pac/` | Vector strip incl. JOINTS_1 on retargeted GLBs. |
| Melissa blend proof | `~/workspace/bannon-body-morphs/out/melissa_kennedy_blend.glb` | `Body_Chyna` on 7 meshes; Stephanie↔Chyna 12,699-vert shared topology, 5.4 mm mean. Doc: `bannon-body-morphs/2K26-BODY-MORPHS.md`. |
| CAS screens (194 names) | Repo `assets/creation/wwe2k26-cas-screens.json` (PR #343) | `parts_placement` ×4; `create_block_body_*` (head/torso/appendage blocks). |
| Universal rig program | `~/workspace/bannon-working-game/universal-rig/` (PLAN.md, TRACKER.md) | W0–W6 running, PRs #449–#480. See §3 PS-5 for the interface. |
| Community tools (in repo `tools/`) | AuroraForge, PortIT, CakeView, VCModel, Backporter, AnimIT, StringDB_Cryptor | Per fg-04 REPORT §3 — do NOT re-pull. |
| Community docs pulled | `~/workspace/bannon-fg04-exe/teardowns/` + `docs/` | Nenkai 010 templates (incl. `MCD_Model.bt`), PWM porting guide (pastebin eMTfjbVE), PropIDGuide, SDB-Editor, MusicListEditor (+ only public `.fbs` schema). |

---

## 2. The sequence at a glance

```
PS-1  Decode (CASBodyAdjustments + Body_Morph hashes) ──┐  START NOW, parallel
PS-2  Prove the 25 mesh slots ──────────────────────────┘  START NOW, parallel
        │
        ├─ PS-3  Morph-aware fit (morph → fit → push-out) ── after PS-2 (same file)
        ├─ PS-6  Hair-chain copy + graft_hair guard ─────── after PS-2 (HAIR is the test case);
        │                                                     guard is a micro-fix, can land first
        └─ PS-8  54-category browser + placement + layers ── after PS-2 (needs proven slots)
PS-4  Flip liveGeometry per region ───────────────────── after PS-1, region by region as decode lands
PS-5  Universal rig ──────────────────────────────────── INTERFACE ONLY (running program, W0–W6)
PS-7  Beard via head/face ────────────────────────────── after PS-6 guard (mesh path); texture path
                                                         can start after PS-2
PS-9  Part-swap gate ─────────────────────────────────── LAST; after PS-2, PS-3, PS-5 merges, PS-6
```

**Critical path:** PS-1 → PS-4 (morph regions go live as decoded) and PS-2 → PS-3 → PS-9 (slots proven → fit morph-aware → gate). PS-5 (universal rig) runs alongside and gates full coverage, not the start.

---

## 3. The lanes

### PS-1 — CASBodyAdjustments decode + Body_Morph hash resolution (DECODE LANE, no engine code)
**Steer item (1). Spawn first — brief in §8.**

- **Existing work it builds from:** `CASBodyAdjustments.jsfb` (in hand, surveyed — `survey-bf01.json`), the 12 `Body_Morph` pointer files (in hand), `decode_jtables.py` (written, awaiting a run), `CASPartCategories`/`CASPartTags`/`CASFacialParts`/`BodyTypeMatrixData` dumps, `bannon-body-morphs/2K26-BODY-MORPHS.md` (2026-11-21 decode verdict: weight matrix, not geometry), fg-04 REPORT §1.5 (only public `.fbs` schema is `MusicList.fbs` — no CAS schema exists anywhere).
- **Scope:**
  1. Finish `CASBodyAdjustments` record semantics: which record → which region/vertex. Resolve the table shapes (6 shapes: 5,613 + 2,905 + 228 + 100 + 2 + 2 records), f0 kinds (scalar 6,092 / vec_scalar? 2,027 / table 366 / vec_table 35 / absent 330), f2 sequential ids, f4 = 1.0f weight. Correlate record groups against the 12 regions + `BodyTypeMatrixData`.
  2. Attempt `Body_Morph` hash resolution against EVERYTHING in hand: bf01/bf02 extracted subsets, bf03 45% on the VM, repo catalogs (bf52/bf90 catalogs), the 1,237 bf01 `.mcd` paths. Record per-hash: resolved / unresolved-with-candidate / unresolved.
  3. Correlation passes (files in hand, cheap): `CASPartTags` hashes ↔ jtable f13 hashes; `CASPartCategories` packed ints (5121/6145/7169/8193) ↔ jtable record counts per category; `CASFacialParts` (112) ↔ 112 face morph target names on the 2K19 GLB.
  4. If hashes resolve to geometry, emit per-region morph geometry (or a per-region delta table) in the format PS-4 consumes. If they don't, deliver the PROVEN statement of where the geometry must live (bf100 / fg-02 / bf03 remainder) with the evidence — that statement is a complete deliverable, not a failure.
- **Dependencies:** none (files in hand). The bf03 remainder (k2 lane) and bf100/fg-02 (Oracle expansion) are NOT dependencies of the lane — they are follow-up resolution targets the lane hands off.
- **Done criteria:** decode report with per-record semantics (or per-record-shape semantics where individual mapping is unprovable); per-hash resolution table for all 24 Body_Morph files; correlation results for the three passes; a named handoff for each unresolved hash (which CAK, which lane owns the extraction). No engine code touched.
- **Gap vs gated:** record semantics = genuine gap, decodable from files in hand (nobody has done it — the (a)-clause exception). Per-region geometry = GATED on unextracted CAKs (see §6 G1/G2) — the lane proves the gate, it does not wait on it.

### PS-2 — Prove the 25 mesh slots like HAIR was proven
**Steer item (2). Spawn first — brief in §8.**

- **Existing work it builds from:** `setPart` (proven 11/11, PR #306); the slots file (25 mesh slots, mesh names + donor counts from the 532-GLB survey); HAIR proof as the template (PR #268, runtime `swapHair` + render proof); `2K26-CUSTOMIZE.md` (proof method + honest limits); the 59 already-DONE universal-rig GLBs (tilt-fix 44 + Locomotive 7 + Sting 7 + Vader 1) as the donor pool, plus W1/W2/W3 outputs as their PRs merge.
- **Scope:** wire the 24 unproven mesh slots (ARM_ACCESSORY, BELT, BOTTOMS, BRASSIERE, CAP_HATS, COMBINATION, ELBOW_PADS, EYE, EYELASHE, GLASSES, JACKETS, KNEE_PADS, MAKE_UP, MASK, OUTFITS, PIERCE, SHOES, SOCKS, TEETH, TIGHTS, TOPS, UNDERWEAR, UPPER_ACCESSORY, WRIST) to the creation UI and prove each the way HAIR was proven: swap → render (bind + posed) → eye-check. Add the missing mesh-name variants from the 532-GLB survey (`M_Tops1`, `M_tops`, `M_R_ElbowPad`, `M_L_Kneepad_Chain`, `M_transB_eyelash` spellings, etc.). Fold CUSTOMIZE's Uint16 JOINTS_0 upgrade into `swapPart` (PR #268 lacks it — §4). Update the slots file status `mechanism` → `proven` per slot with the render evidence. The 6 `unmapped` slots are NOT in scope (BODY_TYPE/HEAD_TYPE are whole-model templates; HORN/KICKPADS have no mesh in any GLB; CASTextures/SkinColors are tables).
- **Dependencies:** none to START (mechanism + donor pool exist). Full coverage depends on PS-5 merges for donor GLBs on the canonical skeleton — the lane proves slots on the 59 DONE GLBs first and records which slots need a merged-wave donor.
- **Done criteria:** all 24 slots `proven` in the slots file with render evidence (or a per-slot disposition: proven / blocked-on-donor with the donor named / unprovable with the reason); Uint16 fix in `swapPart`; no regressions to HAIR.

### PS-3 — Morph-aware fit (morph → fit → push-out)
**Steer item (3). After PS-2 (same file: `BANNON_CUSTOMIZE.html`).**

- **Existing work it builds from:** `_fitTo` + `_pushOutOfBody` (CUSTOMIZE L557+); SCULPT (bind-space deform); donor blends (`Body_Chyna` on 7 meshes); the `applyShapeMorphs` wrap chain (already runs sculpt → body-morphs → morphs in order); PS-1's decode output (which morphs exist per region) and PS-2's proven slots (the fit's test surface).
- **Scope:** change the order to morph → fit → push-out: when the target has an active `Body_*` blend or SCULPT deformation, re-run `_fitTo` + `_pushOutOfBody` AFTER the morph applies (hook into the `applyShapeMorphs` wrap chain). Re-prove the PS-2 slots under a morphed target (at least: a wide-body blend + a SCULPT preset) — the fit must hold on the morphed body, not just the bind body.
- **Dependencies:** PS-2 (slots + same-file serialization); PS-1 (partial — needs the morph inventory, not the geometry; SCULPT + donor blends already give it morphs to fit against, so PS-1's full geometry is NOT a blocker).
- **Done criteria:** swapped parts re-fit after morph application on at least the proven slots; renders (morphed target, bind + posed) eye-checked; no fit regression on un-morphed targets.

### PS-4 — Flip liveGeometry per region as the decode lands
**Steer item (4). After PS-1, incremental per region.**

- **Existing work it builds from:** `BANNON_BODY_MORPHS.html` `regions` table (12 regions registered, `liveGeometry: false`); the existing `dnaKey` mapping; PS-1's per-region geometry (or per-region delta tables).
- **Scope:** per region, as PS-1 resolves its geometry: set `liveGeometry: true`, drive through `applyShapeMorphs` via the existing `dnaKey` mapping. Back has `dnaKey: null` — needs a new DNA key or a SCULPT control (the lane decides, SCULPT-first). Each region lands with a render proof (min/max slider extremes on a reference body).
- **Dependencies:** PS-1 output per region (region-by-region — a gated region does not block the others).
- **Done criteria:** every resolved region live with render proof; gated regions documented with their gate (§6). This lane is small — it may be a follow-up task on PS-1's lane rather than a separate spawn; coordinator's call.

### PS-5 — Universal rig: INTERFACE (not a lane — the coordinator's running program)
**Steer item (5). DO NOT re-plan. Program: `bannon-working-game/universal-rig/` (PLAN.md, TRACKER.md).**

- **Status (TRACKER.md, 2026-11-23):** W0 PR #449 open; W1 PR #465 open (50/69 pipeline-pass); W2 PR #462 open (43 pass); W3 PRs #478 + #480 open (48 + 41 pass); W5 PR #467 open (2/2); W6 pilot PR #473 open (4/5, doc_frank deferred to follow-up); W4/W7/W8/W9 not started. **Nothing counts done until its PR merges.** 59 GLBs already DONE pre-program (tilt-fix 44, Locomotive 7, Sting 7, Vader 1).
- **What the part-swap program needs from it, and when:**
  1. **Canonical-skeleton donor pool (needed by PS-2 at start, growing over time).** PS-2 starts on the 59 DONE GLBs; each wave merge widens the pool. Interface: `model_sources.json` rig labels + the wave gate reports.
  2. **Vector strip incl. JOINTS_1 (needed by PS-2/PS-9).** Converter strip is DONE (lane (a), PR #330, `mcd2glb.py` + gates A9/A10). Post-retarget strip runs in the waves (W1: 14/50 needed it; `retarget_named.py`'s built-in strip is dead code — the hair-aware post-retarget strip is the working path). Part-swap's gate (PS-9) re-verifies swapped parts carry no `vector` weight — it does not own the fix.
  3. **Y-mirror fix (needed before PS-9's pose-dependent checks).** In flight: W0 (Kinpo flagged mirrored, mirror fix + re-skin in W7); converter defect owned by the rig program. PS-9 must not run pose checks on mirrored skeletons.
  4. **Crush gate (needed before any swapped part is wired as a default).** PR #457 (gate + morph) merges FIRST in sweep 5; Jericho crush-fix lane (92c1c9c7) running. Interface: the crush gate result per GLB; PS-9 crush-checks swapped parts against it.
  5. **Static-GLB disposition (needed by PS-2/PS-9).** W7 (auto-rig, 25 files, not started) owns the fix. Until then, PS-2 excludes the 4 static GLBs / 23 donor entries from the donor pool and PS-9 flags them.
- **What part-swap gives back:** PS-9's swap gate is a new consumer of the rig gates (it catches the hair-rigidity, `vector`-weight, and static-GLB classes at swap time); PS-6's hair-chain copy needs the canonical skeleton to accept appended chains (a requirement on the rig, not a change to it).

### PS-6 — Hair-chain copy + graft_hair.py double-graft guard
**Steer item (6). After PS-2 (HAIR is the test case); the guard can land first as a micro-fix.**

- **Existing work it builds from:** `swapPart`'s documented follow-up (copy the donor chain into the target skeleton instead of `J_Head` fallback); `graft_hair.py` (Pablo bob precedent: 1,708 verts, 100% `J_Head`); the PWM porting guide's hair gotcha (hair needs a weight transfer from the base skeleton — `bannon-fg04-exe/docs/pastebin-port-all-simple-port-2k25-to-2k26.txt`); the Melissa GLB's 187 hair-ish joints / Chyna's 140-joint `Hair_b00`–`Hair_b17` chains as the chain-shape evidence.
- **Scope:**
  1. **Guard (micro-fix, land first):** `graft_hair.py` must refuse — or strip existing hair meshes first — when the target already carries a hair mesh. Never append a second hair mesh (AGENTS.md, Pablo v2).
  2. **Chain copy:** copy the donor's hair-bone chain into the target skeleton on swap (append after the 175-joint core — per the rig program's rule, per-attire extras are simulation chains appended after the core), rebind the hair mesh's weights to the copied chain, prove with a posed render (hair sways/follows instead of moving rigidly with the head). Fallback to `J_Head` stays for donors with no chain.
- **Dependencies:** PS-2 (HAIR proven = the test case); PS-5 interface item 5 (canonical skeleton accepts appended chains — confirm with the rig program, no change expected).
- **Done criteria:** guard in place + regression test (re-run on a grafted GLB = no second mesh); chain copy proven on at least one long-hair donor (Chyna-class chain) with a posed render showing non-rigid hair; `J_Head` fallback intact for chain-less donors.
- **Gap note:** how 2K26 itself handles hair chains on transfer is undocumented anywhere public (fg-04 REPORT §5 gap 2; REPORT §8) — the chain-copy design is the (a)-clause new work, built from the modding workflow's weight-transfer evidence, not from the exe.

### PS-7 — Beard via head/face (beards are NOT parts)
**Steer item (7). Texture path after PS-2; mesh path after PS-6's guard.**

- **Existing work it builds from:** the 0-beard-mesh finding (0 beard meshes across all converted GLBs; 0 facial-hair CAS parts in the 14,440-part catalog; no FACIAL/BEARD category — REPORT §4); CUSTOMIZE's `addLogo`/`uvAtPoint` texture-composite machinery (L1040); Pablo's bob graft precedent (grafted mesh, 100% `J_Head`); the face-texture pipeline.
- **Scope:** (a) face-texture composite beard (paint the beard into the face texture via the existing composite machinery — the 2K26 way, since beards are baked into head + face texture); (b) grafted-mesh beard for 3D beards (Pablo-bob recipe, guarded `graft_hair.py`). Gray beard for Big Cash is the acceptance case (§5). NEVER a mesh swap — there is no beard mesh to swap.
- **Dependencies:** PS-2 (face/head slots proven); PS-6 guard (mesh path only).
- **Done criteria:** gray beard buildable in-game on a reference head by both paths (or a documented ruling that one path is enough); renders eye-checked; no new mesh slot invented.

### PS-8 — 54-category browser + parts_placement offsets + 60/40 layer stack UI
**Steer item (8). After PS-2.**

- **Existing work it builds from:** the 14,440-part catalog (`caw2k26-parts.ts`); the 54-category mapping (`caw2k26.ts`); `CASPartCategories` names; `wwe2k26-cas-screens.json` (`parts_placement` ×4, `create_block_body_*`); WH's MANIFEST `offsets` + `default_socket` (placement design reference) and layer-stack UI (per-item ops: delete/hide/show/swap/recolor/material/reposition/layer up-down); `src/data/layers.ts` (limits already in code — fix the two exact-match → prefix-match counter changes noted in `CreationSuite-2K26-WIRING.md`); 2K26's limits (60 attire + 40 head/body layers; Body 40, Attire Ring 1/2 60, Entrance Attire 1/2 60 — Ringside Report).
- **Scope:** (a) build the 54-category browser from the catalog + category names (replace the hardcoded placeholder lists per `CreationSuite-2K26-WIRING.md`); (b) `parts_placement` UI — per-part position/rotation/scale offsets, persisted in the save profile; (c) layer-stack UI — 60 attire + 40 head/body layers with WH-style layer up/down + render order.
- **Dependencies:** PS-2 (browser shows proven slots; unproven slots marked as such, not hidden); PS-1 (category names — already in hand, not a blocker).
- **Done criteria:** all 54 categories browsable from real catalog data; placement offsets persist and re-apply; layer stack enforces 60/40 with up/down; Big Cash look buildable end-to-end in the UI (§5).

### PS-9 — Part-swap gate
**Steer item (9). LAST.**

- **Existing work it builds from:** PS-2's proof method (swap → render → eye-check); the converter gate suite (A2/A5/A9/A10/A11, V1–V9 — `tools/mcd2glb/verify_gate.py`); the crush gate (PR #457); the LOD Animal lane's parallel gate proposal for the broken-texture class (coordinate, don't duplicate); the 59 DONE + merged-wave GLBs as the reference-body pool.
- **Scope:** add a swap gate to the converter gate suite: for each converted character, swap each mesh slot onto a reference body, render posed, eye-check. The gate that would have caught the hair-rigidity class, the `vector`-weight class, and the static-GLB class. Runs against crush-gated, canonical-skeleton GLBs only (PS-5 interface items 2–4).
- **Dependencies:** PS-2, PS-3, PS-5 merges (donor pool + crush gate), PS-6 (hair path).
- **Done criteria:** gate runs in the suite; per-slot pass/fail on the reference pool; failures route to the owning lane (§4).

---

## 4. What breaks the fit — ownership

| Failure | Owner | Status / in flight? |
|---|---|---|
| Hair loses sway bones (donor chain missing in target) | **PS-6** (this program) | Not started; `J_Head` fallback exists today. |
| `vector` joint-0 weight (incl. JOINTS_1, which gate A7 can't catch) | **Universal rig (PS-5 interface)** — converter strip DONE (PR #330); post-retarget strip in waves; A10 gate. PS-9 re-verifies at swap time. | In flight (W1: 14/50 needed the strip). |
| Y-mirrored skeletons (converter defect) | **Universal rig** (W0/W7 mirror fix) | In flight (Kinpo flagged; W7 owns the fix). |
| Static GLBs crash three r128's GLTFLoader (4 GLBs / 23 donor entries) | **Universal rig W7** (auto-rig, not started). PS-2 excludes them from the donor pool meanwhile. | Not started. |
| Torso crush in source bind (412/966 GLBs) | **Universal rig** — PR #457 gate + morph (merges first in sweep 5); Jericho crush-fix lane 92c1c9c7 running. PS-9 crush-checks swapped parts. | In flight. |
| Uint8 joint-index wrap (≥256 wraps) | **PS-2/PS-3** — CUSTOMIZE already upgrades to Uint16; `swapPart` (PR #268) does NOT. Fold in. | Fix exists in one place; needs porting to the other. |
| `graft_hair.py` double-graft (second hair mesh) | **PS-6** (guard, land first) | Not started; micro-fix. |
| Fit-pass limits (thigh-top gaps; singlet panel inside a much larger chest) | **PS-3** (morph-aware fit re-proves the limits; some are accepted — 2K clips too) | Accepted limits, documented in `2K26-CUSTOMIZE.md`. |
| Clipping | **Nobody** — 2K's own game clips (2K25 review). Do not chase a zero-clip bar 2K doesn't meet. | Settled. |
| M_Head trailing face morphs dropped by converter (~2.9 MB, first u32 = 375) | **Converter follow-up** (not in this program's 9 items) — needs source `.mcd` heads or a converter change to preserve the trailing data. Flagged to coordinator (§7, Q3). | Open. |

---

## 5. Big Cash check (STEER-BIG-CASH-CUSTOMIZE.md)

Big Cash (Kevin Nash) needs: red TNA pants/singlet + leather vest (separate, swappable entrance piece) + gray long loose hair + gray beard — all buildable in-game from the 2K26 attire-part pool, as real 3D garment meshes.

| Item | Covered by | Status |
|---|---|---|
| Pants/singlet | BOTTOMS + TOPS/OUTFITS categories in the 14,440-part catalog; `setPart` swaps them today | Mechanism — **PS-2 proves the slots** |
| Leather vest as separate entrance piece | JACKETS category; entrance attire is a separate slot set in 2K26 (Attire Ring 1/2, Entrance Attire 1/2, 60 layers each) and in Bannon (`entrance1` wiring exists) | Wiring + UI job — **PS-2 (JACKETS) + PS-8** |
| Gray long loose hair | HAIR category + `swapHair` proven; hair color is single-colour in Bannon today | Proven mechanism — **PS-6** improves sway; 2K26 two-tone blending (two colours + blend position + sharpness) is a follow-up, not required for gray |
| **Gray beard** | **NOT a mesh swap** (no beard mesh exists) — head/face path | **PS-7 — the one item needing new work** |

---

## 6. Gated-items register (what this program does NOT wait on)

| Gate | What it blocks | Unblocker | Owner |
|---|---|---|---|
| **G1 — bf100 / fg-02 unextracted.** bf100 (22.26 GB) extraction aborted on disk 2026-11-21; fg-02 all-3-in-one (~33 GB) needs ≥33 GB free. VM disk below threshold. | Per-region morph geometry (if it lives in bf100/fg-02). | Oracle expansion (+200 GB boot volume, authorized by Mars) — blocked on console sign-in (Mars takeover path; pushes don't land). | Full-pull program / Mars (sign-in). PS-1 proves whether the geometry is even there before anyone waits on it. |
| **G2 — bf03 remainder unextracted.** 45% pulled (3,521/7,800 on VM); remainder (2,798 `.jsfb` + 228 `.clips` + 87 belt/20 props `.mcd` + ~796 `.tex`) recoverable from a 2.04 GB re-extract. NOT expansion-gated. | Per-region morph geometry (if it lives in bf03 — the nearer bet: bf03 holds newer jtable copies of BODY_TYPE/HEAD_TYPE). | (k2) lane (spawned, full-pull program). | Full-pull (k2). PS-1 hands it the hash list to resolve against. |
| **G3 — Runtime morph application (exe code path).** No public decomp; fg-04 exe is a 709 MB Denuvo-protected PE32+. | Nothing on the critical path — the file-level data + modding workflow answer the fit question. | Fresh coordinator decision + a narrowly scoped strings pass (morph-target filenames as anchors) — ONLY if PS-1 hits a gap the files can't answer. | Coordinator decision; NOT spawned by this plan. |
| **G4 — M_Head trailing face morphs.** Need source `.mcd` heads (bf01's 1,237 staged `.mcd` are arena/props/belts, not heads) or a converter change. | Face-morph decode; `CASFacialParts` 112-correlation (half-gated). | Converter change (preserve trailing ~2.9 MB) or a head-`.mcd` pull. | Coordinator to assign (§7, Q3). |
| **G5 — WWE2K_MDL Blender addon.** Discord/Patreon-gated; not on GitHub; not in hand. | Nothing in this program — our converter + `retarget_named.py` cover the workflow. | Human step (Discord join / Patreon). Mars's call. | Mars. |
| **G6 — Disk headroom.** Workspace ~146 GB logical (fg-04 REPORT, 2026-11-23) vs ~143 GB quota figure. | Any lane that stages big files. | All lanes keep staging small; no big downloads; verify with `du --apparent-size`, never df. | Every lane. |

---

## 7. Open questions (need the coordinator or Mars)

1. **REPORT Step 4 — donor-blend bake pipeline (generalize Melissa).** REPORT §9 Step 4 turns the one-off Melissa build into a bake step (any donor body → `Body_<Donor>` target on body + all body-worn meshes — the proven outfit-transfer recipe). It is NOT in the steer's 9 items. Coordinator: does it join this program (as PS-4b, after PS-1, using PS-1's region inventory), or stay a separate body-morphs follow-up?
2. **PS-4 sizing.** PS-4 (flip `liveGeometry` per region) is small enough to be a follow-up task on PS-1's lane rather than a separate spawn. Coordinator's call — the plan works either way.
3. **M_Head trailing face morphs (G4).** Converter change to preserve the trailing ~2.9 MB, or a head-`.mcd` pull — who owns it? It's outside the 9 items but gates the `CASFacialParts` correlation and any face-morph work.
4. **PS-9 vs LOD Animal gate.** The LOD Animal lane owes a parallel gate proposal for the broken-texture class. Coordinator: one gate lane covering both classes, or two coordinated gates?
5. **Two-tone hair colour.** 2K26 blends two hair colours (+ blend position + sharpness); Bannon is single-colour today. Needed for Big Cash's gray? No — single-colour gray covers it. Defer or include in PS-6/PS-8? Coordinator's call.
6. **Mars — Discord join for WWE2K_MDL (G5)?** Not needed for this program; only if he wants the community's standard `.mcd` tool in hand for other work.

---

## 8. Ready-to-spawn briefs (first two lanes)

### BRIEF PS-1 — Decode lane: CASBodyAdjustments + Body_Morph hash resolution

> **Lane PS-1 — part-swap program, decode only (no engine code, no pushes).**
> Workdir `~/workspace/bannon-working-game/part-swap/ps1-decode/` (create it). Checkpoint in `LOG.md` as you go.
>
> **Standing rules (Mars, AGENTS.md):** NEVER DO FROM SCRATCH WHAT'S ALREADY BEEN DONE — build from the existing survey + decoder below; NEVER HAND-TOOL WHAT'S ALREADY BEEN MADE.
>
> **Existing work you build from (read first, don't re-derive):**
> - `~/workspace/bannon-2k26-part-swap/REPORT.md` §2a + §8 (the survey verdicts) and `~/workspace/bannon-2k26-part-swap/survey-bf01.json` (full bf01-CAS survey).
> - `~/workspace/bannon-body-morphs/2K26-BODY-MORPHS.md` (2026-11-21 decode verdict: weight matrix, not geometry; shared-topology proof).
> - Decoder: repo `tools/caw2k26/decode_jtables.py` (the only public jtable decoder — run it, don't rewrite it).
> - fg-04 REPORT §1.5 (`~/workspace/bannon-fg04-exe/REPORT.md`): only public `.fbs` schema is `MusicList.fbs`; no CAS schema exists anywhere.
>
> **Files in hand (all under `~/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS/`):** `CASBodyAdjustments.jsfb` (223,224 B, 8,850 records, file_id `Body`; f4 = 1.0f in all records; f2 sequential ints; f3 absent); `Body_Morph/<12 regions>/<Region>_{00000,10000}.jsfb` (all 112 B; min/max pairs byte-identical; 16-byte hash payload at 0x20); `CASPartCategories.jsfb` (99 records; dump at `bannon-2k26-part-swap/dump-out/CASPartCategories.jsfb.dump.json`); `CASPartTags.jsfb` (132 records); `CASFacialParts.jsfb` (112 records); `BodyTypeMatrixData.jsfb` (39 records).
>
> **Scope:**
> 1. Finish `CASBodyAdjustments` record semantics — which record → which region/vertex. Resolve the 6 table shapes and f0 kinds (scalar 6,092 / vec_scalar? 2,027 / table 366 / vec_table 35 / absent 330); correlate record groups against the 12 regions + `BodyTypeMatrixData`.
> 2. Attempt `Body_Morph` hash resolution against everything in hand (bf01/bf02 subsets, bf03 45% on the VM, repo catalogs, the 1,237 bf01 `.mcd` paths). Per-hash result: resolved / unresolved-with-candidate / unresolved.
> 3. Three correlation passes: `CASPartTags` hashes ↔ jtable f13 hashes; `CASPartCategories` packed ints (5121/6145/7169/8193) ↔ jtable record counts per category; `CASFacialParts` (112) ↔ the 112 face morph target names on `bannon-newer-models-landing/conv-2k19b/converted/axel_hatchett_default.glb`.
> 4. If hashes resolve to geometry, emit per-region morph geometry (or per-region delta tables) in a format the PS-4 lane can consume. If they don't, deliver the PROVEN statement of where the geometry must live (bf100 / fg-02 / bf03 remainder) with the evidence — that is a complete deliverable, not a failure. Do NOT wait on unextracted CAKs; hand off the hash list for the (k2) bf03 lane and the full-pull bf100/fg-02 work.
>
> **Out of scope:** exe work (no strings/disassembly on the fg-04 exe — that needs a fresh coordinator decision); engine code; pushes.
>
> **Done criteria:** decode report with per-record (or per-record-shape) semantics; per-hash resolution table for all 24 Body_Morph files; correlation results for the three passes; a named handoff for each unresolved hash (which CAK, which lane owns the extraction).
>
> **Disk:** workspace is at ~146 GB logical vs a ~143 GB quota figure — keep staging small, no big downloads, measure with `du --apparent-size`.

### BRIEF PS-2 — Prove the 25 mesh slots like HAIR was proven

> **Lane PS-2 — part-swap program, engine + proof. Workdir `~/workspace/bannon-working-game/part-swap/ps2-slots/` (create it). Checkpoint in `LOG.md` as you go.**
>
> **Standing rules (Mars, AGENTS.md):** NEVER DO FROM SCRATCH WHAT'S ALREADY BEEN DONE; NEVER HAND-TOOL WHAT'S ALREADY BEEN MADE.
>
> **Existing work you build from (read first, don't re-derive):**
> - `setPart` — repo `tools/bricks-2k26/BANNON_CUSTOMIZE.html` v1.1.0 (PR #306), lines 366–495: joint-name remap + fit + push-out, 11/11 proof stages. `_fitTo` L557, `_pushOutOfBody` L595. Proof doc: `~/workspace/bannon-customization/docs/2K26-CUSTOMIZE.md` (read the honest-limits section — gaps at thigh tops, singlet panel in a larger chest).
> - HAIR proof as the template — PR #268 (runtime `swapHair` + render proof).
> - Slots file: `~/workspace/bannon-customization/wwe2k26-customize-slots.json` — 25 mesh slots (mesh names + donor counts from a 532-GLB survey); statuses: 47 `mechanism` / 1 `proven` (HAIR) / 6 `unmapped`. Repo copy at `assets/creation/wwe2k26-customize-slots.json`.
> - Donor pool: the 59 already-DONE universal-rig GLBs (tilt-fix 44 + Locomotive 7 + Sting 7 + Vader 1 — see `~/workspace/bannon-working-game/universal-rig/TRACKER.md`); W1/W2/W3 outputs as their PRs (#465/#462/#478/#480) merge. EXCLUDE the 4 static GLBs / 23 donor entries (they crash three r128's GLTFLoader; W7 owns the fix).
>
> **Scope:**
> 1. Wire the 24 unproven mesh slots to the creation UI and prove each the way HAIR was proven: swap → render (bind + posed) → eye-check. Slots: ARM_ACCESSORY, BELT, BOTTOMS, BRASSIERE, CAP_HATS, COMBINATION, ELBOW_PADS, EYE, EYELASHE, GLASSES, JACKETS, KNEE_PADS, MAKE_UP, MASK, OUTFITS, PIERCE, SHOES, SOCKS, TEETH, TIGHTS, TOPS, UNDERWEAR, UPPER_ACCESSORY, WRIST.
> 2. Add the missing mesh-name variants from the 532-GLB survey (`M_Tops1`, `M_tops`, `M_R_ElbowPad`, `M_L_Kneepad_Chain`, `M_transB_eyelash` spellings, etc.).
> 3. Fold CUSTOMIZE's Uint16 JOINTS_0 upgrade into `swapPart` (`BANNON_BODY_MORPHS.html`, PR #268 lacks it — a Uint8 array wraps joint indices ≥ 256).
> 4. Update the slots file status `mechanism` → `proven` per slot, with the render evidence. The 6 `unmapped` slots (BODY_TYPE, HEAD_TYPE, CASTextures, SkinColors, HORN, KICKPADS) are NOT in scope.
>
> **Sequencing note:** PS-3 (morph-aware fit) touches the same file (`BANNON_CUSTOMIZE.html`) and runs AFTER you — do not start it. PS-1 (decode) runs in parallel and does not block you.
>
> **Done criteria:** all 24 slots `proven` with render evidence (or a per-slot disposition: proven / blocked-on-donor with the donor named / unprovable with the reason); Uint16 fix in `swapPart`; no regressions to HAIR. Land as a PR against `muse/web-upgrade` per the repo's push rules (verify base file SHAs at PUSH time — the head moves every ~20 min while the coordinator merges).
>
> **Disk:** workspace is at ~146 GB logical vs a ~143 GB quota figure — keep staging small, measure with `du --apparent-size`.

---

## Appendix — file map for the coordinator

- This plan: `~/workspace/bannon-working-game/part-swap/PLAN.md`
- Lane log: `~/workspace/bannon-working-game/part-swap/LOG.md`
- Sources: `~/workspace/bannon-2k26-part-swap/REPORT.md` · `~/workspace/bannon-working-game/STEER-PART-SWAP.md` · `~/workspace/bannon-fg04-exe/REPORT.md` · `~/workspace/bannon-working-game/universal-rig/{PLAN,TRACKER}.md` · `~/workspace/bannon-working-game/STEER-BIG-CASH-CUSTOMIZE.md`
