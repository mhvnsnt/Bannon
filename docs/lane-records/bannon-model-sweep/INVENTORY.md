# Full Model Sweep — Inventory (v1, 2026-11-24 ~12:15 EST)

Mars's order (2026-11-24 12:03–12:05): a lot of models are broken or
glitched in different ways — black seam lines (shoulder/armpit), crush
defects, poke-through, flat-image clothing, anything else that doesn't
pass the standard. Go through ALL of them, fix all of them, bring them
all up to standard. He will NOT go through them batch by batch — the
sweep must be complete before anything reaches him.

Standard: `~/workspace/bannon-model-standard/MODEL-STANDARD.md` (read first).
Per-file table: `inventory_table.csv` in this dir (670 rows).
Build script: `build_inventory.py` (re-runnable).

## Scope correction: 670 shipped GLBs, not 966

The task brief said "all 966 roster GLBs" — that number is the
**audit universe** (`bannon-era-fix/gate_audit.csv`, 966 rows), which
includes unshipped files. The **shipped set** — what the game actually
loads, from repo main `src/data/model_sources.json` @ `9ebfa7b3`
(fetched 2026-11-24, sha `d523d2ad`) — is **670 GLB paths**
(655 non-legacy + 15 legacy-default-only). The ~296 audit files not
in model_sources are NOT in the game: no fixes unless shipped later.

By source: 520 × 2K/KoC2/VPW2 paths, 86 × Tripo/western-heart
(`assets/characters/`), 64 × other. 842 characters in model_sources.

## Status by defect class (from existing records — nothing re-measured)

### Crush (gate C1/C2/C3, pre-fix values from gate_audit.csv)
- C1: FAIL 14, WARN 226, PASS 178, ERROR 12, INCONCLUSIVE 12, no gate row 228.
- C2: FAIL 36, PASS 379, SKIP 15, no gate row 240.
- C3: FAIL 33, PASS 395, SKIP 2, no gate row 240.
- Remaining gate FAILs NOT fixed by the program: **C1 3, C2 4, C3 0**.
  The crush program covered nearly all gate FAILs. BUT 228 shipped
  paths have no gate row at all (added after the audit) — crush
  status unknown there. The gap-scan lane (S2) gates them.
- C1 WARN (226) = lean zone: eye-check only, NEVER morph on the
  number (NOAH precedent). The program's W1/W2/W3 lanes eye-checked
  132 unique WARN files: zero fixes, all clean.

### Poke-through (program scan results, 355 + 128)
- EXPOSED 341 (333 + 8 ranked-alt-paths), SKIP 134, OK 2,
  **NOT-SCANNED 193**.
- Fixed by the program: 109 of the 670 join to
  `crush_fixed_shipped.txt` (the program fixed 143 total; the rest
  are web-upgrade paths or renamed since).
- EXPOSED and not fixed: 246 (30 owned by the 128-lane, 211 sweep).
  **Most of the 211 were already adjudicated render-clean by the
  program lanes** (all-clear batches P12/P13/P15/P16 + WARN
  eye-checks + default-attire) — the scanner over-flags
  (foot-in-boot, hip-under-belt, boundary verts). Do NOT re-queue
  them as broken. The sweep re-checks them for SEAM + other defects
  only, and re-opens poke only if the eye-check shows VISIBLE
  poke-through.
- SKIP 134: 72 Tripo single-mesh (poke N/A — no separate garments),
  24 2K ("no skin/garment prims" — untestable; eye-check only).

### The 193 never scanned (THE GAP)
193 shipped paths were never poke-scanned by the program or the
128-lane (shipped after the Nov 23 target build, or missed by the
target builder). **154 are real 2K/KoC2/VPW2 paths**, 13 Tripo,
26 other. 104 have no gate row either. Gap-scan lane S2 owns them:
gate_crush + scan_poke + eye-check renders for flagged files.

### Seam lines (black lines at shoulder/armpit/neck/...)
- Status: **UNKNOWN for all except Brock/Mil** (fixed by round-2).
  The crush/poke gates never checked seams — that is the regression
  Mars caught in the 146 pictures.
- Root cause (Brock/Mil round-2, proven): the seams are HOLES that
  open UNDER POSE — delt-cap verts and torso verts carry different
  skin weights, so the meshes pull apart (22–24mm mean, 68–85mm max
  pre-fix). Fix = weight repair, NOT a vertex weld:
  `repair_seams4.py` (v4: wide cosine falloff band) + `repair_seams5.py`
  Part A (neck/delt pairs), measured by `measure_seam_gap2.py`.
  Final state on Brock/Mil: all 5 seam pairs 0.0mm.
  **v3 FAILED** (hard SET tore slits) and **v5 Part B FAILED**
  (tore armpits open — ABANDONED). Use v4 + v5A only.
  Tools: `~/workspace/bannon-brock-mil-round2/work/`.
- Known seam cases from program reports (fix queue seeds):
  484-A2 "black shoulder-seam wedges pre-existing"; 484-B "suicide
  armpit seam gap"; forest_isle ~2cm skin flap at right armpit
  (far-weights mis-map — repair_far_weights.py exists).
- Seam-scan lane S1 measures posed seam gaps on all multi-mesh
  shipped GLBs and produces the ranked fix queue. Single-mesh Tripo
  bodies have no part seams (seam N/A; eye-check only).

### Flat clothing
- Black Tiger singlet = flat painted image (owned by the
  Black Tiger singlet lane — DO NOT TOUCH). Fix: real singlet mesh
  from his mod attires.
- Other flat clothing: UNKNOWN — found by eye-check, not by any
  gate. Fix lanes flag any painted-on garment they see in renders.

### Floating / displaced parts
- Unknown — found by eye-check. (Abyss hair was flagged by Mars;
  Abyss is owned by the revert lane.)

### Known mesh-surgery residuals (need NEW geometry — Mars decides)
1. Abyss mask panel TRUNCATED (top 3 rows missing) — with the
   revert lane; Mars's call on the repair.
2. Astrid bra layering (white keyhole panel through Cena's shirt) —
   PS-9 honest non-fix.
3. trevor_lee kneepad C-shell gap.
4. edge-coat elbow tear sliver.
Plus Brock/Mil KNOWN LIMITATION: delt flips remain (49/59 Brock,
39/43 Mil) — invisible in Cycles, matter for Three.js backface
culling; pipeline-level fix (drive the helpers in the pose).

## Ownership (do NOT duplicate work)
- **128-lane (coordinator 08e86aed, running)**: the 128 unscanned
  paths' crush+poke scan + fix. Fix lanes U1/U2/U3 running (36
  EXPOSED). Sweep does NOT fix crush/poke on those 47 paths. Seam
  checks on the 128 wait until that lane reports (avoid PR
  conflicts on the same GLB). Measurement (read-only) is fine now.
- **Abyss revert lane (running)**: `assets/models/2k26/abyss/*`.
  DO NOT TOUCH.
- **Black Tiger singlet lane (running)**: all 5 `black_tiger*`
  shipped paths. DO NOT TOUCH.
- **Sweep**: everything else (617 paths).

## Plan
- **S1 seam scan** (lane, running): generalize `measure_seam_gap2.py`,
  classify body type per file, measure posed seam gaps on all
  multi-mesh shipped GLBs, output `ranked_seam.json` + fix batches
  (15–25 files each).
- **S2 gap scan** (lane, running): gate + poke-scan the 193
  NOT-SCANNED shipped paths, eye-check renders for flagged files,
  output `ranked_gap193.json` + fix batches.
- **Fix lanes** (spawned when S1/S2 report): fix per
  MODEL-STANDARD.md, before/after renders (front + threeq, real
  2K26 idle pose), eye-check, open PR vs main (DO NOT MERGE —
  parent merges after origin verification).
- **128 seam follow-up**: after the 128-lane reports, seam-check
  its fixed files.
- **Mesh-surgery list**: cases needing new geometry flagged
  separately with Mars's call noted.

## Standing rules for all sweep lanes
- Read MODEL-STANDARD.md first. Fix invisibly, restore the SOURCE
  look. Never change a character's visible design (Abyss lesson).
  If a "defect" is the design, leave it and flag it.
- Fetch shipped blobs from repo main and verify SHA before fixing
  (C1 lesson: locals differ from shipped — never push local-derived
  fixes over shipped bytes).
- C3 gate bug: uint8-normalized WEIGHTS_0 false-FAILs C3 — do NOT
  "renormalize" those files (use `audit/verify_c3_normalized.py`).
- C2 zone needs height scaling (tall variant default).
- Blender 4.0.2 env fixes (XDG_RUNTIME_DIR + LD_LIBRARY_PATH under
  xvfb-run). Background long runs; ~117 min SIGTERM cap — chunk
  work with resume (append results per file, cache blob SHAs).
- Disk: workspace is at ~147G logical, effectively FULL. Fetch →
  process → DELETE each GLB; keep only front+threeq renders per
  fixed file; scan-phase eye-checks as JPEG; delete intermediates.
- Push via `~/workspace/bannon-merge-coordinator/gh.sh`, batches
  ≤ ~3 MB (transport 413s above ~3.5 MB). Verify every push on
  origin via the compare API. NEVER put secrets (.env, tokens,
  credentials, ~/.ssh) in any repo.
- Comply with any runtime execution-risk notice: stop and report,
  never work around it.


## S1 seam scan — DONE 2026-11-24 ~13:37 EST
- Measured 664/664 in-scope shipped GLBs, 0 errors. All blobs
  SHA-verified vs main @ 9ebfa7b3. Workdir 23 MB (no GLBs left).
- Method: generalized round-2 measure_seam_gap2.py + program numpy
  skinning under the real 2K26 idle pose. Validated exactly vs
  round-2 (pre-fix Brock 21.6-23.7mm mean / 68-85mm max; fixed
  Brock/Mil all pairs 0.0mm; hand flips 607/547 reproduced).
- Threshold (render-validated): FIX iff a coincident pair has mean
  gap > 2.0mm AND max gap > 5.0mm. Bimodal pilot data: visible black
  lines mean 6.0-24mm; invisible openings mean 0.5-0.7mm.
  Coincidence rule: only bind-coincident pairs (<1mm bind mean)
  are seams — leg-leg contact and layered face parts excluded.
- Fix queue: **99 files** (95 sweep + 4 128-lane), 383 pairs.
  Body: YOBJ 72, wk 17, single_mbody 10 (neck seams). Regions:
  shoulder 292 pairs, hip 65, thigh 21, torso 5.
- Surprises: (1) wk thigh tears worst in the scan (59-154mm,
  Hansen wk2 inner thighs torn open + dangling flap; wk meshes
  have no skin/garment labels — torn parts include garments);
  (2) hip/thigh + waist seams never measured before — 77/99 fix
  files have a hip/thigh pair, INCLUDING the fixed Brock/Mil
  bodies (17-26mm) — round-2 only covered the 5 shoulder/neck
  pairs; (3) left-delt asymmetry (worst pair left delt in 54
  YOBJ fix files vs 8 right — converter-lane flag); (4)
  single-mesh neck seams real (Nash 22.4mm, Steiner, Rock,
  Cactus Jack x4); (5) **25 shipped files are UNRIGGED** (static
  mesh, no skin — mostly Tripo attire01s; can't animate — a
  sweep-level defect, needs a rigging decision, not a seam fix).
- Pinhole class: 6 files (max >10mm but mean <2mm — invisible
  at idle, eye-check only). Eye-check list: 507 files.
- **Overlap with S2's 193: 45 of the 95 sweep fix files** are
  also never crush/poke-scanned. Split: 50 seam-only files spawn
  now (fix-seam/seam_only_b01-b03.csv, 17/17/16); 45 held
  (fix-seam/seam_held_for_s2.csv) for COMBINED lanes after S2
  reports (one fix per GLB — no two PRs touching the same file).
- The 4-file 128 batch (red_cloud x2, lion_of_punjab,
  celtic_fury) waits for the 128-lane's report.
- Outputs: scan-seam/REPORT.md, ranked_seam.json, batches/,
  clean_seam.csv (565), eyecheck_seam.csv (507).


## Restart drain 2026-11-24 ~14:18 EST — 3 lanes killed, all resumed
- A runtime restart drain errored S2 (gap scan) + seam fix lanes
  F-S1 + F-S3. F-S2 kept running. Work survived in all three
  workdirs; resume lanes spawned, no redo.
- S2 state at kill: scan COMPLETE (193/193 in results_merged.jsonl);
  eye-check 10/191 done (render_list.csv 191 flagged files);
  batches/ empty (ranked output + batches not yet written).
  Resume: finish eye-checks, write ranked_gap193.json + batches +
  REPORT.md.
- F-S1 state at kill: 3/17 DONE (gideon_tallman, ever_field,
  kiko_tanaka_nwo — gates PASS after, worst_max 2.39/2.39/3.72mm;
  fixed GLBs in staging/, 33 renders). 14 remaining.
- F-S3 state at kill: 1/16 FIXED (pylon — all pairs below
  threshold, gates PASS, fixed GLB in fixed/); cactus_jack_default
  in progress (pairs + gate_before done). 15 remaining.
  LESSON from pylon: run ALL pairs together — a 3-pair run pushed
  neck pairs OVER threshold; the 6-pair run fixed all.
- NEW DEFECT CLASS (S2 eyecheck, vincent_jean_graft): bad graft
  left a WHOLE EXTRA HEAD + shoulder mass (long-haired bearded
  donor head) grafted at the figure's right shoulder, visible in
  both views. Standard #6 violation. Fix = remove the donor
  head/shoulder geometry (graft cleanup, not a crush/poke tool).
  MODEL-STANDARD.md update owed when S2 completes (fold in any
  further new classes at the same time).
- S2 eyecheck also found: chris_jericho_2003_entrance VISIBLE
  poke-through (flesh through the jersey at BOTH shoulder tops).


## F-S1 seam fix — DONE 2026-11-24 ~15:41 EST (PR #570, verified on origin)
- Resume lane finished the batch: 17/17 fixed, 0 unfixable.
  Worst max gaps 35.7-50.4mm -> 2.35-4.98mm; all qualifying pairs
  end mean <=2.0mm AND max <=5.0mm (most 0.0mm). All gates
  C1/C2/C3 PASS before -> after.
- PR #570: branch muse/sweep-seam-f01 @ 5ef59aa30bdc, 4 commits,
  17 files, OPEN + mergeable (state "unstable" = pre-existing CI
  breakage, not a conflict). NOT merged. Verified by coordinator
  on origin (pulls API + compare: ahead by 4, 17 files, all
  batch files present).
- Findings: below-threshold residuals invisible at idle (hip
  pairs ~4.9mm max, waist pair 4.97mm max on golden_grain —
  left alone per threshold); flips rise slightly after repair
  (known round-2 delt-flip limitation); no visible poke/flat
  clothing/crush/floating on any after-render; small black navel
  square pre-existing on some bodies (in before-renders too).
- Renders: fix-seam/f01/renders/ (65 MB, before/after front +
  threeq + crops per file). Report: fix-seam/f01/REPORT.md.


## Second restart drain 2026-11-24 ~16:21 EST — S2 resume lane killed
- S2-RESUME errored on another restart drain. Progress survived:
  eye-checks 10 -> 103/191 adjudicated (96 adjudicated-artifact,
  7 visible-defect). Batches still empty; ranked_gap193.json +
  REPORT.md still owed. Second resume lane spawned (continue from
  row 104 of render_list.csv).
- NEW DEFECT CLASS #2 (S2 eyecheck): flipped-frame rig on
  goldust/default_attire — arms stretch into long drooping arcs
  reaching below the knees, fingers trail. SAME geometry shared by
  3 Pablo attires (pablo_goldust_blackreign / abstract /
  minotaur) — one geometry fix covers all 4 paths. NOTE: Pablo
  files were excluded from the crush program (own lanes), but the
  sweep covers ALL shipped models and the defect is in the shared
  goldust geometry. Flagged to parent.
- Also visible: iron_tusk_hawk_nwa_entrance — flesh patch through
  black tights at right lower thigh/upper knee.


## F-S2 seam fix — DONE 2026-11-24 ~16:42 EST (PR #572, verified on origin)
- 17/17 fixed, 0 unfixable. Worst max gaps 17.2-47.4mm -> 0.0-4.99mm;
  all pairs end mean <=2.0mm AND max <=5.0mm. All gates PASS
  before -> after, no regressions. Eye-checked front + threeq +
  crops. No visible poke-through on any file.
- PR #572: branch muse/sweep-seam-f02 @ 4cc21506bf, 1 commit,
  17 files, OPEN + mergeable ("unstable" = pre-existing CI).
  NOT merged. Verified by coordinator on origin (pulls API +
  compare: ahead by 1, 17 files).
- THREE CATCHES (all fixed, none shipped broken):
  1. Cedar NEAR-MISS: sub01<>sub03 bind mean 1.02mm missed S1's
     1.0mm coincidence cutoff by 0.02mm, opened 36.8mm with a
     visible slit. Patched repair tool with a near-miss rule
     (non-coincident, bind <1.5mm, posed mean >2.0, max >5.0,
     opens >2x bind); re-repaired from pristine bytes, slit gone.
  2. GRAY-ZONE pairs the S1 mean screen missed (coincident, mean
     1.5-2.0mm, max >5.0mm): 5 pairs (machine_tiger neck
     1.9/13.33, wrist-R pairs on machine_tiger/kenji/takeshi/
     forest_isle). Added as --extra pairs, re-repaired, worst
     max now 4.99mm.
  3. REPAIR-INDUCED REGRESSION on both shipwrights: overlapping
     bands pulled unrepaired sub00<>sub03 apart (0.55 -> 2.18mm
     mean). Re-repaired with the pair included: 0.0/0.0.
     RULE: after every repair, re-measure ALL pairs and confirm
     none worsened.
- Single-mbody neck path validated (M_Body<>M_Head 50/50 ->
  0.0/0.0, zero flip changes on all 4 files).
- CORRECTION: sub02<>sub04 is the WRIST seam (arm<>hand), not
  elbow — S1 REPORT.md corrected.
- Renders: fix-seam/f02/renders/. Patched tool:
  fix-seam/f02/work/repair_seams_general.py (near-miss rule +
  --extra pairs) + rerepair.py + diag_tear.py.

## Near-miss + gray-zone supplement (coordinator, 2026-11-24 ~16:5x)
- Ran F-S2's two rules over S1's raw results (results_all.jsonl):
  10 near-miss pairs + 44 gray-zone pairs, saved to
  scan-seam/near_miss_supplement.csv.
- F-S1's PR #570: ZERO supplement pairs — no fix-up needed.
- F-S2's PR #572: lane already handled its 1 near-miss + 5 gray
  pairs — no fix-up needed.
- F-S3 (running): 7 extra pairs on 6 files (anaconda near-miss;
  axel x2, mort_sweeney, pocket_boone x3 gray) — STEER SENT to
  the running resume lane (submitted, pending application): add
  the pairs via F-S2's patched tool, re-repair affected files
  from pristine bytes if already fixed, re-measure ALL pairs
  after every repair.
- HELD set: 30 files carry 37 supplement pairs (21 Jericho +
  9 wk) — combined lanes use near_miss_supplement.csv.
- the_animal_nwa + nwa_entrance (near-miss only, in S2-193):
  ADDED to seam_held_for_s2.csv (now 47 files) for combined lanes.
- red_cloud_tatanka_2k19 + alt (gray, owner 128-lane): already
  in the 128 seam batch — the 128 seam follow-up picks up the
  extra pairs from the supplement CSV.


## S2 gap scan — DONE 2026-11-24 ~18:53 EST
- Eye-check 191/191: 148 adjudicated-artifact, 43 visible-defect
  (fix queue). NO crush fixes queued — every C1/C2 FAIL in this
  set was a proxy artifact or anatomy on the render (tightrope
  hourglass waist = anatomy; wk C2 FAILs = t-shirt shoulder verts
  on unlabelled meshes).
- Fix queue: 43 files in 3 batches — rig-reframe 21, texture-uv
  17, missing-garment 2, poke-tighten 2, graft-cleanup 1.
- New defect classes (MODEL-STANDARD.md updated to v1.1):
  (1) bad graft — vincent_jean extra head + shoulder mass;
  (2) flipped-frame rig — goldust (4 paths, one geometry) + 17
  male referee bases (J_Head bind y=0.398, 163/175 IBM failures;
  render-only detectable); (3) one-sided UV mis-map — 17 refs
  (leg UVs mirrored about u=0.6565, one brown leg vs one striped;
  fix u' = 1.313 - u); (4) missing garment — magdalena_abadon
  (nude waist-down) + yamamoto_wk2 (bare-breasted).
  NOTE: several rig-reframe refs ALSO carry the UV mis-map —
  fix lanes remap UVs in the same pass (per-file eye_notes).
- Outputs: scan-gap193/ranked_gap193.json (193), REPORT.md,
  batches/gap_fix_b01-b03.csv (15/15/13), eyecheck.jsonl (191),
  renders/ (385 JPEGs), diag_flip.py (flipped-frame diagnostic).

## Queue merge (coordinator, 2026-11-24 ~18:5x)
- Overlap between 47 held seam files and 43 gap-fix files: only
  2 (jericho_2003_entrance seam+poke; magdalena seam+garment).
- HELD FOR MARS (fix-combined/held_for_mars.csv): magdalena_abadon
  + yamamoto_wk2 — missing garments need his DESIGN call (what
  garment to graft). Magdalena's seam fix waits too (one fix per
  GLB). Do NOT spawn fix lanes for these until Mars rules.
- Fixable now (fix-combined/): seam_held_b01-b03.csv (15 each,
  45 files); rig_a.csv (11: goldust 4 + 7 refs) + rig_b.csv (10
  refs); texture_uv.csv (17); mixed_c01.csv (3: jericho_2003_
  entrance seam+poke, iron_tusk poke, vincent_jean graft-cleanup).
- 7 fix lanes: 3 seam-held + 2 rig-reframe + 1 texture-uv + 1
  mixed. Rig lanes need the PS-6 flip + IBM-recompute tools
  (grep for their location pending at spawn time — briefs name
  diag_flip.py + the AGENTS.md PS-6 lesson; lanes locate the
  PS-6 implementation in the part-swap workdirs).


## Animation-clip scan — DONE 2026-11-24 ~19:4x EST (coordinator-run)
- Checked 90 shipped files (70 remaining Tripo + 20 non-Tripo
  spot-checks; U5's 16 already covered): 19 carriers, 70 clean,
  1 clean-by-render (trap_shinobi — 74MB blob, contents API
  stream-CANCELs on all attempts; U6 before-render eye-checked
  by coordinator: coherent A-pose, no clip effect).
- Carriers: 14x CMU135_04_boxing (219 or 150 channels) + 5x
  'Idle' (147 channels). All 20 non-Tripo spot-checks clean —
  stray clips are Tripo-only in the sample.
- Standard v1.2 class 12: defect = shred/displace only; coherent
  carriers recorded but left alone (U5 precedent).
- C-ANIM lane adjudicating all 19 (render frame-1 vs rest pose),
  strips the shredders, one PR muse/sweep-anim-strip.
- raw.githubusercontent.com range-fetch NOT usable for this repo
  (genuine GitHub 404 with token + full SHA) — scan used the API
  contents endpoint (full blob, parse JSON chunk, delete).
- Scan script: scan_anim.py; targets: scan-anim-targets.csv;
  results: scan-anim-results.jsonl; carriers:
  scan-anim-carriers.csv (19 rows).

## Summer sleeve — SETTLED 2026-11-24 ~19:1x EST
- Fresh re-render from shipped blob (main @ 9ecf777b): right
  sleeve covers the forearm fully, front + threeq + 3x crop —
  NO skin patch. P14's sleeve-widening fix holds; the P14 crop's
  patch was the stale pre-fix render. No further action.
  Renders: summer-sleeve/renders/.


## F-S3 — DONE 2026-11-24 ~19:20 EST, PR #577 VERIFIED
- 16/16 fixed, 0 unfixable. PR #577, branch muse/sweep-seam-f03
  @ cb78f57b, base main @ 9ecf777b, OPEN + mergeable, NOT merged.
  Coordinator-verified on origin: 16 files exact batch match,
  16/16 blob SHAs match the lane's fixed SHAs.
- All 7 supplement pairs applied (anaconda near-miss 1.01/4.45;
  axel x2 gray 0.0/0.0; mort gray 0.64/4.99; pocket_boone x3
  gray 0.6/4.91). Zero seam regressions across all 16 (7
  pre-patch files re-checked by check_regressions.py).
- RESIDUAL (partial fix, shipped honestly): axel_hatchett_
  attire_04 armpit skin nubs — front view eliminated, threeq
  ~50% reduced, small tip remains at figure-left armpit hem
  (bulge passes the sleeve hem edge, not the fabric face; needs
  a skin-push-in fix, no proven tool). Seam fix complete.
- NOTE: recursive-tree guard 500s on the 40k-file repo now —
  F-S3 patched push_f03.py to verify per-path via contents API.
  Later lanes reuse that (F-S2's per-blob upload + compare API
  still works).
- Seam-only batches COMPLETE: F-S1 #570 + F-S2 #572 + F-S3 #577
  = 50/50 files fixed, all three PRs verified, none merged.


## C-RIG-A — DONE 2026-11-24 ~21:02 EST, PR #578 VERIFIED
- 11/11 fixed, 0 unfixable. PR #578, branch muse/sweep-rig-a
  @ 9bc28028, base main @ 61a17460 (PR #575 merged during the
  lane), OPEN + mergeable, NOT merged. Coordinator-verified on
  origin: 11 files exact batch match, 11/11 blob SHAs match.
- TWO CORRECTIONS to the briefed diagnosis, both proven by the
  lane: (1) diag_flip.py's "163/175 IBM failures" was a TRANSPOSE
  BUG (MAT4 read row-major, glTF is column-major) — true state
  0/175 before AND after; the IBMs were never broken. diag_flip.py
  fixed in place by the rig_b lane; corrected diag at
  fix-combined/rig_a/work/diag_fixed.py. (2) The pure PS-6 flip
  MIRRORS the arms on a full body — the fix actually applied is a
  canonical-rotation transplant (19 J_* joints from referee_2_00)
  + full IBM recompute (reframe.py). Rest vs canonical worst
  0.25mm, idle FK worst 0.16mm, C=2.1741, J_Head y 0.398→1.776.
- UV remap on the 7 refs: copy paired right-leg UVs (NOT the
  u'=1.313-u formula — per-pair sums have std 0.13, two UV
  clusters). Catches fixed: seam twins (v-matched pairing),
  thigh (H_Hip helpers dominate, not J_Leg), waistband (ALL
  pants-island J_Hips verts y 1.05-1.14; 0/402 triangles sample
  brown). Tool: fix-combined/rig_a/work/uv_remap.py.
- MODEL-STANDARD.md updated to v1.3 (class 9 corrected) + S2
  REPORT.md annotated with the correction. RIG-B + C-UV steered
  to reuse reframe.py / uv_remap.py / diag_fixed.py.
- Main head now 61a17460 (PR #575 merged ~20:xx EST).


## C-MIX — DONE 2026-11-24 ~21:11 EST, PR #580 VERIFIED
- 3/3 fixed, 0 unfixable. PR #580, branch muse/sweep-mixed-c01
  @ a38e9311, base main @ 61a17460, OPEN + mergeable, NOT merged.
  Coordinator-verified on origin: 3 files exact batch match,
  3/3 blob SHAs match (Jericho 54e56901, Hawk 0d1c7f5c, Vincent
  1eda3135).
- Jericho 2003 entrance: seam 5 pairs -> 0 (worst max 28.4->4.7);
  poke 270->144, shoulder flesh 128->0. Root cause was a skinning
  mismatch (jersey J_Chest vs delt skin J_Shoulder) — tightening
  BACKFIRED (59->192) and was reverted; fix was jersey inflate
  16mm + delt skin pushed in 8mm. Also fixed an upper-back-centre
  flesh speck (3 tris through the centre-seam valley).
- Hawk NWA entrance: poke 119->90, thigh flesh 29->0. No hole in
  the tights; R kneecap skin pushed inward 20mm max under intact
  tights (same mismatch pattern: tights J_Leg_R vs skin J_Knee_R).
- Vincent graft: 11 donor meshes removed (extra head + eyes/
  tongue/teeth/mouthbag/eyeshadow/eyelash + hair + shoulder +
  both donor body halves); meshes 39->28, poke 721->156. Gloves/
  wrists KEPT (hide-test proved they are the visible white hand
  tape + left armband). Removed meshes' accessors/bufferViews
  remain as orphans (~2MB dead bytes in a 21.3MB file — valid
  glTF; compaction possible later).
- NEW PROVEN TOOL: push_skin_in.py / push_skin_spot.py (under-
  garment skin push) in fix-combined/mix/work/. This UNBLOCKS the
  F-S3 axel_hatchett_attire_04 residual (small armpit-hem tip,
  "no proven tool" at the time) — follow-up fix OWED AFTER PR
  #577 merges (do NOT spawn before: same file, would conflict).
- NEW FINDING (not fixed, out of scope): Jericho has black slits
  at both jersey/sleeve junctions (garment skinning mismatch) +
  faint 0.4mm centre-back seam hairline. Garment-garment seam
  class — the body-seam scan doesn't cover it. Follow-up OWED
  AFTER PR #580 merges (same file).


## C-S1 — DONE 2026-11-24 ~21:27 EST, PR #581 VERIFIED
- 15/15 fixed, 0 unfixable. PR #581, branch muse/sweep-seam-h01
  @ 3b471b5d, base main @ 61a17460, OPEN + mergeable, NOT merged.
  Coordinator-verified on origin: 15 files exact batch match,
  15/15 blob SHAs match the upload log (8-char prefixes).
- Worst fixes: inoue_wk2_alt2 20.11/90.98 -> 0.50/3.14; hansen
  17.69/154.53 -> 0.30/2.74; Jericho x11 shoulder wedges visibly
  gone (sub00<>sub03 13.9 -> 0.4; sub01 pairs -> 0.0/0.0). No pair
  worsened in any file. All gates PASS.
- METHOD FIXES (first wk seam repairs — F-S3 had no wk files):
  (1) F-S2's tool reads only primitives[0] and SKIPS wk seams on
  later prims — C-S1's repair_seams_multiprim.py merges all prims
  per mesh (like scan_seam.py's posed_mesh) with per-prim
  write-back. (2) Global-avg target TORE Hansen's chaps open —
  reverted; unified-group method (connected components over the
  5mm bind graph, one shared target per group, J_Shoulder*
  excluded) worked. C-S2 (8 wk) + C-S3 (6 wk) STEERED to use both.
- Contact/layered pairs (bind 2.1-4.8mm, meshes never touch)
  confirmed OUT of scope — a different defect class, invisible
  in renders, left alone. inoue mesh_06<>mesh_13 improved
  37.92 -> 2.08 mean as a side effect (non-coincident, invisible).
- Flip deltas (known-limitation class, invisible in Cycles):
  inoue_alt +45 (upper back), Jericho groups +115/+81. Noted for
  the converter lane.
- Findings (pre-existing, not fixed): small black rectangle on
  the left pec of ALL 11 Jericho files (texture artifact on the
  shared body); brick neck fold / trunk slit / delt mark (in the
  round-2 handoff); Hansen vest shoulder holes. No visible
  poke-through on any of the 15.


## C-UV — DONE 2026-11-24 ~21:28 EST, PR #582 VERIFIED
- 17/17 fixed, 0 unfixable. PR #582, branch muse/sweep-texuv
  @ ad95c307, base main @ 61a17460, OPEN + mergeable, NOT merged.
  Coordinator-verified on origin: 17 files exact batch match,
  17/17 blob SHAs match.
- Fix: per-vertex UV copy from the anatomically corresponding
  good-leg vertex (mirrored-position NN + v-band + mirror-sum
  cluster re-pick + neighbourhood repair) — NOT S2's single-axis
  formula, proven wrong as a blanket fix (foot-top mirrors about
  1.4333, toe bimodal, ~11 seam verts are identity pairs; RIG-A
  found the same: per-pair sums std 0.13, two clusters). The
  mirrored island extends past the legs to J_Hips hip/pelvis +
  bicep-top (stage-B sweep). v never changed; all accessors
  except M_Body TEXCOORD_0 byte-identical. Gates identical
  before -> after on all 17. Eye-check 17/17 PASS.
- RIG-A steer: cross-checked (not reworked) against all three
  catches using rig_a's own definitions — 17/17 PASS (seam
  twins v-matched max |dv| 0.0091; thigh covered; waistband
  triangles brown 0 after fix, was 24-25/file). f_90 catch: a
  J_Elbow_L vert tore a 0.609 UV edge; stage B + final sweep now
  joint-family guarded (forearm/hand never remapped).
- NEW FINDING (out of scope, needs separate diagnosis): forearm
  white band — the bad forearm's island differs from the good
  forearm by a v-translation (~-0.225) plus mixed u-mirrors;
  unclear whether converter defect or source 2K layout. This
  lane's v-constraint guarantees it was never touched. Follow-up
  diagnosis OWED (not a fix lane until diagnosed).


## C-RIG-B — DONE 2026-11-24 ~21:33 EST, PR #579 VERIFIED
- 10/10 fixed, 0 unfixable. PR #579, branch muse/sweep-rig-b
  @ c4dac9cf (4 commits), base main @ 61a17460, OPEN + mergeable,
  NOT merged. Coordinator-verified on origin: 10 files exact
  batch match, 10/10 blob SHAs match the final push records.
- STEER CONFORMANCE (steer arrived after the PR was open): the
  lane read rig_a's REPORT + tools, measured the exact delta
  (41 joints: eyes 120 deg, tongue 0.39 deg, fingers <=0.21 deg,
  36 H_* helpers up to 174 deg; 1-5 H_* helper translations),
  and conformed the branch to rig_a's 19-transplant method
  EXACTLY (merge_riga.py: rig_a reframe.py output + rig_b UV
  accessor). Posed mesh identical either way (leaf locals cancel
  in skinning); merged renders visually identical to the first
  pass. Verified with rig_a's own tools: J_Head y 0.398->1.776,
  IBM 0/175 (worst 1.01e-07), rest vs canonical worst 0.25mm,
  idle FK worst 0.16mm, gates PASS -> PASS, eye-check PASS.
- UV verified (not redone) against rig_a's three catches with
  uv_check.py — all 10 pass (waistband 0 brown triangles on
  149-171/file; seam twins v-matched max |dv| 0.0024). 8 unique
  geometries among the 10 (40_2019 = 2_20, 2_10 = 30_2019).
- Lane-critical findings (in the PR body): (1) the brief's
  uniform PS-6 flip breaks arms — F puts the left wrist 1380mm
  from its mesh vertex, wrong side; Fix A renders broken arms
  yet passes the brief's stated checks — only the wrist-side
  check + posed render catch it. (2) diag_flip.py transpose bug
  — the lane had already fixed it in place at lane start, so
  rig_a REPORT follow-up #1 is done.
- Tooling notes: push_chunk.py staleness check crashed on
  rework records lacking blob_sha (fixed, filter to fetch
  records only); `gh pr edit` FAILS on this token (lacks
  read:org scope) — PR body updated via REST PATCH instead.
  Later lanes: use REST PATCH for PR-body edits, not gh pr edit.
- Rig-reframe work COMPLETE: 21/21 files fixed (RIG-A 11 +
  RIG-B 10), PRs #578 + #579 both verified, none merged.


## C-S2 — DONE 2026-11-24 ~21:35 EST, PR #583 VERIFIED
- 14/15 fixed, 1 unfixable (tanaka_wk2, NOT shipped). PR #583,
  branch muse/sweep-seam-h02 @ 288548bd, base main @ 61a17460,
  OPEN + mergeable, NOT merged. Coordinator-verified on origin:
  14 files (exact batch minus tanaka_wk2), 14/14 blob SHAs match.
- Fixed: retro_22, retro_44/52/54/62/64, iron_tusk_hawk_nwa,
  nishimura_wk1, nakanishi_wk1, arashi_wk1, murakami_wk2,
  murakami_wk2_alt (MECHANICAL_OK + eye PASS, gates 0->0).
  Worst: retros 13.86/28.37->0.40/4.29; iron_tusk
  11.33/29.83->0.52/2.61; wk thighs e.g. nishimura_wk1
  10.45/102.43->0.53/4.53, arashi 8.55/106.69->0.61/4.82.
- PARTIAL (ship: true, eye PASS): nakanishi_wk2_alt +
  nishimura_wk1_alt — all BODY pairs closed, 0 worsened; only
  still-open pairs are GARMENT pairs (shirt-shirt 3.94/17.73;
  3 necktie pairs) skipped by the garment guard, UNCHANGED from
  pristine.
- UNFIXABLE (not shipped): tanaka_wk2 — target closable
  (9.57/97.88->0.69/4.67) but every repair opens neighbors ring
  by ring (attempt 3 opened 4 pairs from 0.0 to 3-8mm mean);
  overlap closure spans 35 pairs (torso+thighs), no unified
  target can work. Tear hidden by white tights at idle. Needs a
  different method (mesh surgery?) — follow-up owed, not a
  weight-repair lane.
- STEER COMPLIANCE (steer arrived after wk repairs done): the
  lane's independently-built multi-prim tool + unified-component
  targets already comply (no global-avg target anywhere;
  J_Shoulder* exclusion moot — targets were knee/leg joints
  only). Recommend adding the exclusion to the h02 tool for
  future shoulder-adjacent wk pairs.
- NEW FINDINGS: (1) retro_22 duplicate-name collision (S1-level):
  two `sub00_yCS_skin` meshes; name-keyed scan/repair missed the
  sub00 pairs — fixed via indexed tool. (2) GARMENT GUARD: weight
  repair warps loose shirts/neckties — proven by two warped
  renders that were eye-check FAILs despite MECHANICAL_OK numbers;
  the eye-check is the gate. (3) murakami_wk2 armpit hole: visible
  dark triangular hole, pre-existing, NOT a seam (nearby pairs
  0.0/0.0) — single-mesh hole/pose artifact, not weight-repairable
  (mesh-surgery candidate). (4) Pre-existing: black pec/navel
  squares on several retros; collar flesh patches on the
  nakanishis; tanaka thigh speckles.
- DUPLICATE-NAME CHECK (coordinator, b03): 4 of C-S3's 15 files
  carry two meshes named `sub00_yCS_gear`: mil_muertes_default,
  mil_muertes_masked, the_animal_nwa, the_animal_nwa_entrance.
  C-S3 STEERED to use indexed mesh identification + verify the
  S1 pair list for missed sub00 pairs. The other 11 b03 files
  are clean. (S1 scan coverage question: any OTHER shipped file
  with duplicate mesh names may have missed pairs — the eye-check
  pass should watch for it.)


## C-S3 — DONE 2026-11-24 ~21:52 EST, PR #585 VERIFIED
- 14/15 fixed, 1 unfixable (misawa_wk1, NOT shipped). PR #585,
  branch muse/sweep-seam-h03 @ 43713ae0, base main @ 61a17460,
  OPEN + mergeable, NOT merged. Coordinator-verified on origin:
  14 files (exact batch minus misawa_wk1), 14/14 blob SHAs match.
- Clean (11): mars_bronson_reed (neck 4.68->0.0),
  yorkshire_grit_cactus (neck 4.46->0.0), mil_muertes_default
  + masked (wrists 4.27->0.51), jericho_1999 x3 (worst 3.06->
  0.52), nishimura_wk2 (4.07->0.28), tanaka_wk2_alt (3.89->0.47),
  yamamoto_wk2_alt (2.46->0.08), tenryu_wk2_alt (2.62->0.17).
  All gates pass, all eye-checked.
- Accepted with residuals (3): the_animal x2 — 1-pair near-miss
  repair closes the target to its bind value (3.26->1.05, no
  pose opening); 2 adjacent pairs worsened but stay below
  threshold (1.31, 0.69), no visible line. The 3-pair/4-pair
  variants warped the R shoulder (raised flap; evidence in
  renders/warp_evidence_animal_4pair/) and were rejected.
  inoue_wk2 — run 3 closes all 4 targets (0.11-0.49); 4 pairs
  worsened, all below threshold (worst mesh_08<>mesh_17 2.36
  mean but max only 2.91 — shallow gap, no visible line).
  Flips 143->196.
- UNFIXABLE (not shipped): misawa_wk1 — unified-group method
  diverges across 4 runs: run 1 closed all targets but ripped
  mesh_26<>mesh_29 open 0.00 -> 74.04/135.85mm; runs 2-3
  reopened the target with growing cascades. Cause: 35 torso
  seam verts carry no J_ weights in a densely connected cluster.
  Evidence in renders/misawa_unfixable_evidence/. Needs a
  different method — follow-up owed, not a weight-repair lane.
- STEERS APPLIED: (1) wk multi-prim + unified-group (F-S2's
  tool missed 5 wk seams on later prims; per-pair averaged
  fallback tore misawa/tenryu open; unified-group converged
  for tanaka + tenryu, run 3, 0 worsened; fallback blobs
  superseded). (2) Duplicate `sub00_yCS_gear`: verified by
  index with C-S2's diag_indexed.py on all 4 files — every
  adjacent pair is contact_or_layered, bind 3.44-4.10mm (layered
  gear floating ~4mm off the skin), NOT coincident seams. No
  missed pair; no repair needed. The retro_22 failure mode
  doesn't apply (that dup was coincident skin; these are
  floating gear). Recorded per file in results.jsonl.
- Other findings: Nishimura's visible chest "tears" are NOT
  seams — 103 flipped triangles in torso meshes under the idle
  pose (skin-collapse class), unchanged by repair; needs the
  skin-repair chain, out of scope. Jericho x3: shoulder slits
  gone; tiny gray armpit wedge remains (known delt-flip
  limitation); small black pec square pre-existing.
- Seam-held work COMPLETE: 45/45 files (C-S1 15 + C-S2 14 +
  C-S3 14 fixed; tanaka_wk2 + misawa_wk1 unfixable, not
  shipped). Held-seam PRs #581 + #583 + #585 all verified.

## Cody brown lines — ADJUDICATED 2026-11-24 ~21:5x EST
- The thin stretched brown lines near Cody's left hand (PR #584
  render proof, Suplex 8 frame 300) are a symptom of the
  FLIPPED-FRAME RIG (Standard class 9) in the NON-SHIPPED baked
  variant `default_attire__bakedfile01.glb` — NOT a wrist/jacket
  accessory with stray weights (the vector-strip lane's
  hypothesis is WRONG).
- Proof: baked file J_Head bind y=0.398 (flipped; canonical
  1.776), IBM 0/175 (corrected diag — IBMs fine, only the frame
  is flipped). Idle render of the baked file shows BOTH arms
  stretched into long drooping arcs with tan strands dangling
  from BOTH hands (not just the left — the Suplex framing only
  showed the left prominently). The strands are hand/wrist mesh
  verts stretched by the flipped arm joints; no verts sit within
  6cm of the flipped J_Wrist_L bind. The only accessory mesh is
  M_R_A_Acce (RIGHT wrist, renders as a clean white band in the
  shipped file); there is NO left-wrist accessory.
- The SHIPPED file `assets/models/2k26/cody_rhodes/default_attire.glb`
  is CANONICAL (J_Head 1.776) and renders CLEAN at idle (normal
  arms at sides, normal hands, no strands) — S2 already
  eye-checked it as adjudicated-artifact. The brown lines do NOT
  exist in any shipped model.
- Disposition: NO sweep fix owed (the baked variant is not in
  model_sources / not shipped). Recorded: IF the baked variant
  is ever shipped, it needs the rig-reframe fix (reframe.py
  transplant + IBM recompute) before it can ship. Renders:
  cody-lines/renders/ (baked idle front/threeq = defect;
  shipped idle front/threeq = clean).


## C-ANIM — DONE 2026-11-24 ~22:58 EST, PR #587 VERIFIED
- 19/19 adjudicated, 5 STRIP + 14 LEAVE_ALONE. PR #587, branch
  muse/sweep-anim-strip @ 6b77ce9a, base main @ 5b9faa6b (PR #584
  vector-strip merged during the lane), OPEN + mergeable, NOT
  merged. Coordinator-verified on origin: 5 files exact, 5/5
  blob SHAs match.
- VERDICT (the clip decided it, not the channel count): ALL 5
  'Idle' (147ch) carriers SHRED at frame 1 — kinpo_attire01
  (legs melted into a displaced slab, boots merged),
  kronos_attire01 (severe: lower-body slab, feet displaced,
  right arm stretched, chest torn), kronos_attire02 (same),
  purple_rain_attire01 (legs smeared into slabs, boots
  displaced), skull_attire01 (same). Rest pose clean T-pose on
  all 5. ALL 14 CMU135_04_boxing carriers (219/150ch) are
  COHERENT — carrying but benign, left alone (vain_abel_attire03
  needed a side view to confirm; pose reads correctly).
- Fixes: strip animations from decomp copy -> gltfpack -cc ->
  re-decompress + re-gate + KD-tree + re-render. After-renders
  clean on all 5; KD-tree max 0.091-0.094mm both ways (bar
  0.5mm); no animations key in any fixed file. Gate note: raw
  gate_after is unmeasurable on gltfpack output (uint16 positions
  + node scale + uint8 weights read raw: C1 INCONCLUSIVE, C2 SKIP,
  C3 FAIL max 255.0 — encoding artifacts, not defects; proven by
  re-gating an unquantized float32 copy: before-gate == after-gate
  exactly on all 5, corrected C3 passes at 1.0/1.0).
- In-lane fixes: gate() wrapper crashed (gate --json writes a
  list); verify_c3() called the hardcoded-list main() instead of
  check_c3(glb); KD-tree count rule relaxed to delta <= 50 for
  gltfpack's degenerate-triangle weld (2-10 tris of ~1.9M).
- ALL SWEEP FIX LANES COMPLETE. Main head now 5b9faa6b (PR #584
  merged ~21:52 EST — web-player change only, no model files).

## FINAL TALLY (2026-11-24 ~23:00 EST)
- Fix PRs (all verified on origin, all OPEN + mergeable, NONE
  merged): #570 (17) #572 (17) #577 (16) #578 (11) #579 (10)
  #580 (3) #581 (15) #582 (17) #583 (14) #585 (14) #587 (5) =
  11 PRs, 139 files fixed, 0 blob mismatches anywhere.
- Seam: 93/95 fixed (50 seam-only + 43 held); 2 unfixable
  (tanaka_wk2, misawa_wk1). The 4-file 128 seam batch still
  waits for the 128-lane's report.
- S2 gap: 41/43 fixed (rig 21, UV 24 incl. 7 inside the rig
  PRs, poke 2, graft 1); 2 held for Mars (missing garments).
- Animation: 19 carriers -> 5 stripped, 14 coherent left alone.
- Cody brown lines: flipped rig on a NON-SHIPPED baked variant;
  shipped file clean; no fix owed.
- Summer sleeve: settled clean (P14 fix holds).
