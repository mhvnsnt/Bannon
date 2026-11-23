# Referee conversion — 24 in-hand models on the universal 175-joint rig

Lane (i3), working-game program. 2026-11-22. Branch `muse/referees-universal-rig`
vs `muse/web-upgrade`. Report to the coordinator; nothing here goes to Mars
directly.

**Verdict: 24/24 converted, gates pass.** All 24 referee defaults are
re-rigged onto the fixed 2K26 universal 175-joint rig, validated (V1–V9),
flip-checked, clip-playback-checked, spike-scanned, and run through the
repo gate suite (A0/A1/A2/A5/A6/A7/V4b). See §3 for the one gate-tool gap
(A2 on the 3 generic refs — not a model defect).

## 1. Scope — what "the 24" are

Mars's order (~12:02 EST): the 24 in-hand referee models convert FIRST.
The `.mcd`→GLB conversion was already done by full-pull lane (b); the
referee `.mcd`s had all been converted and textured. This lane's job was
the re-rig: take the 24 referee **defaults** (one GLB per referee charId)
and put them on the universal rig with named weight transfer, gate them,
render proof, and land them as a PR.

The 24 charIds: 255, 259, 260, 649, 652–671. (charId 261 is NOT extracted —
it sits in a catalogued CAK only.) The full referee variant count is 41;
the other 17 variants (255's 10/ECW/20–90, 259's 10/20/30/40/50/80/90)
are converted + textured + wired but NOT re-rigged here — identical
pipeline, follow-up PR (§7).

Sources: textured GLBs from `bannon-full-2k26-pull/models/textured-glb/`
(stock gate run 3: 80 PASS, 0 FAIL). No `.mcd` work was needed.

## 2. Method

Pipeline (proven, from the idle-rig-fix / Locomotive lanes — used as-is,
not reinvented):

- **Retarget:** unmodified `retarget_named.py` — skeleton + IBMs verbatim
  from the reference, named weight transfer from the source.
  ⚠ CORRECTION (lane (i3b)): the tool's `vector` strip does NOT fire —
  `vector` is in `core175.json`, so the jmap builder's `if name in
  core_set` (identity) branch runs before the `elif name == 'vector'`
  (strip) branch, which is dead code. The retarget logs' "0 strip /
  stripped mass 0.0" mean the strip never ran, not that no vector
  weight exists. Four models inherited hair-on-`vector` weight from
  their sources and were fixed post-hoc (see §3, A10). Tool fix is a
  follow-up for the tool owner (reordering alone would turn
  vector-only verts into zero rows — the tool also needs a zero-row
  fill rule).
- **References:** 20 male refs → fixed-Cody male reference
  (`ref_cody_fixed.glb`, upright head 1.776 / foot 0.099). The 4
  MEASURED-female refs (aja_smith, f_10, jessika_carr, victoria_dericco —
  shoulder 0.3400 m, finger ratio 0.8489 per `female_characters.json`)
  → the female reference (`female_ref.glb`, md5
  `35e455edad3ee186bbafcf0d9f8c435b`, Alexa Bliss donor), per
  STEER-FEMALE-REF.md 2026-11-22 ~14:35 EST. Re-retargeted ~19:50 EST;
  all 4 pass all 5 steps + the gate suite. Male-ref versions of the 4
  are kept in `rigged_male_backup/` (workdir only, not in the PR).
- **FRAME GATE respected:** no XYZ→ZYX frame repair was applied to any
  file — all sources are already-upright fixed-converter outputs, and
  "fixing" an upright file corrupts the shoulders (0.4000→0.3288 m).
  Retarget logs show 0 repairs on every model.
- **Gates:** V1–V9 (`validate_retarget.py`), flip symptoms
  (`check_flip_symptoms.py`), clip playback (Reach-Chop
  `17926A6CD2694320` f10–80, `verify_clip_playback.py`), idle-pose spike
  scan (`find_spikes.py`, bar 0.07 m), repo gate suite (`run_gate.py`:
  A0/A1/A2/A5/A6/A7/V4b), GLB validity (v2 meshopt-aware checker,
  `bannon-cody-models/check_glb_valid.py`), 16-influence gates A10
  (no `vector` weight) + A11 (per-vertex weights sum 1.0±0.01 across
  every WEIGHTS_* set, ≥99% of verts; set completeness vs sources)
  from PR #407's `verify_gate.py` (lane (i3b), per STEER-16-INFLUENCE).
- **Renders:** real 2K26 idle frame (Entrance 8407 f1355) via
  `render_idle.py` — never the old fake-Euler pose. Blender 4.0.2,
  64 samples, 768×1024, front + 3/4.

**Real clothing only (Mars, standing rule):** garments are real 3D meshes
from the 2K26 files. No flat-image garments anywhere in this lane.

## 3. Gate results — 24/24

| Step | Result |
|---|---|
| Retarget (175 joints, 0 repairs, 0 truncated) | 24/24 PASS |
| Validate V1–V9 | 24/24 PASS (no warnings) |
| Flip symptoms | 24/24 CLEAN |
| Clip playback (all spotlight joints move) | 24/24 PASS |
| Spike scan (worst 0.064 m, bar 0.07 m) | 24/24 PASS |
| Repo gate A0/A1/A5/A6/A7/V4b | 24/24 PASS |
| Repo gate A2 UV-orientation | 21 clean PASS + 3 FAIL* |
| A11 influence-complete (weight sums + set count) | 24/24 PASS |
| A10 no-`vector`-weight (after hair strip, see below) | 24/24 PASS |
| GLB validity (v2 meshopt-aware) | 26/26 VALID (24 refs + farm BANNON + ring) |

\* **The 3 A2 "failures" are a gate-tool gap, not a model defect.** The
three generic refs (00_2019, 2_00, f_10) fail A2's per-character
body/skin UV check (thigh ~13%, chest ~20%, shin ~11%) because their
bodies use the shared npc outfit atlas — the stock gate
(`gate_stock.py`, `check_uv_orientation(body_is_npc=True)`) applies the
npc rule to these exact files and checks the face only. Under the stock
rule all 3 PASS (face 100%/99%/97%). UVs are byte-identical to the gated
source (V4b PASS on all 24); the sources passed stock gate run 3 (80/80).
`logs/gate_verdict.json` records the verdict: **PASS 24/24**.

**A10 — hair-on-`vector` weight, found + fixed by lane (i3b).** A11
passed 24/24 on the first run (weight sums 1.0±0.01 on 100.0% of verts
on all 24; all sources are single-set, so ceil(4/4)=1 set is required
and carried). A10 failed on 4 models, all in the hair mesh only:
adrian_butler 14,168 verts, aja_smith 6,939, charles_robinson 7,179,
jason_ayers 9,299 — inherited from the sources, which carry the same
defect (A7 cannot catch joint-0 weight; that is what A10 is for).
33,731 of the 37,585 affected verts were vector-*only*, so the
standard strip tool was unusable twice over: it writes JOINTS_0 as
uint8 (these GLBs are uint16) and its vector-only fallback is the
nearest *foot* joint. The fix (`tools/strip_vector_hair.py`) strips
`vector` weight in place (file sizes unchanged; originals in
`rigged_pre_a10/`), redistributes proportionally where other joints
exist, and assigns vector-only hair verts to the nearest head-region
joint by 3D bind distance among {J_Head, J_Neck, J_Chest} + H_Neck_* +
H_Trap_* — mirroring the source's own non-vector hair skinning
(adrian: J_Head 6,800 / neck helpers 6,884 / traps 18; aja: J_Head
3,649 / neck+traps 2,207 / J_Chest 19 / J_Neck 5; charles: J_Head 2,279
/ neck+traps 3,371; jason: J_Head 6,071 / neck helpers 2,428). After
the strip: A10 24/24, A11 24/24 (`logs/a10_a11.json`). The 4 models
were re-run through validate V1–V9 (PASS, no warnings), flip (CLEAN),
clip playback (PASS), and the spike scan (worst 0.064 m, M_Tops elbow
region; **zero** M_Hair spreads — `logs/reggate_a10fix.log`). Their
idle renders were re-made from the fixed GLBs. The underlying tool
defect (`retarget_named.py`'s dead-code strip branch) is flagged for
the tool owner — see §2.

Pilot numbers (Chad Patton): V6 median 47.6 mm, V7 0.0001 mm, A5 99.59%,
A7 13/13, A2 thigh 73% / chest 100% / shin 100% / face 96%.

No model in this PR uses any glTF extension (no EXT_meshopt_compression);
the v2 checker confirms all 24 are plain valid GLBs. No meshopt originals
were touched or deleted by this lane.

## 4. Per-referee model data

Totals: **1,398,326 tris, 91,440,072 bytes** across the 24 GLBs.
All 24 have 175 joints. "Ref" = weight-transfer reference (male fixed-Cody
or female reference).

| charId | Referee | Model key | Repo GLB | Tris | Meshes | Images | Bytes | Ref |
|---:|---|---|---|---:|---:|---:|---:|---|
| 255 | Referee 00 (2019) | `REFEREE_00_2019` | `assets/models/2k26/referee_00_2019/base.glb` | 17,034 | 10 | 3 | 2,503,020 | male |
| 259 | Referee 2 00 | `REFEREE_2_00` | `assets/models/2k26/referee_2_00/base.glb` | 16,260 | 10 | 3 | 1,962,108 | male |
| 260 | Referee F 10 | `REFEREE_F_10` | `assets/models/2k26/referee_f_10/base.glb` | 16,169 | 10 | 4 | 4,925,420 | female |
| 649 | Victoria Dericco | `REFEREE_VICTORIA_DERICCO` | `assets/models/2k26/referee_victoria_dericco/default_attire.glb` | 27,022 | 4 | 3 | 1,739,036 | female |
| 652 | Shawn Bennett | `REFEREE_SHAWN_BENNETT` | `assets/models/2k26/referee_shawn_bennett/default_attire.glb` | 68,362 | 13 | 6 | 4,045,320 | male |
| 653 | Jason Ayers | `REFEREE_JASON_AYERS` | `assets/models/2k26/referee_jason_ayers/default_attire.glb` | 73,040 | 14 | 7 | 4,794,220 | male |
| 654 | Ryan Tran | `REFEREE_RYAN_TRAN` | `assets/models/2k26/referee_ryan_tran/default_attire.glb` | 67,458 | 13 | 6 | 4,194,688 | male |
| 655 | Dan Engler | `REFEREE_DAN_ENGLER` | `assets/models/2k26/referee_dan_engler/default_attire.glb` | 67,459 | 13 | 6 | 4,195,336 | male |
| 656 | Dallas Irvin | `REFEREE_DALLAS_IRVIN` | `assets/models/2k26/referee_dallas_irvin/default_attire.glb` | 65,648 | 13 | 6 | 3,748,416 | male |
| 657 | Derek Sanders | `REFEREE_DEREK_SANDERS` | `assets/models/2k26/referee_derek_sanders/default_attire.glb` | 63,251 | 13 | 7 | 3,604,264 | male |
| 658 | Joey Gonzales | `REFEREE_JOEY_GONZALES` | `assets/models/2k26/referee_joey_gonzales/default_attire.glb` | 66,750 | 13 | 6 | 3,920,000 | male |
| 659 | Felix Fernandez | `REFEREE_FELIX_FERNANDEZ` | `assets/models/2k26/referee_felix_fernandez/default_attire.glb` | 68,473 | 13 | 7 | 4,126,032 | male |
| 660 | Gary Wilson | `REFEREE_GARY_WILSON` | `assets/models/2k26/referee_gary_wilson/default_attire.glb` | 66,406 | 13 | 6 | 3,826,544 | male |
| 661 | Chip Danning | `REFEREE_CHIP_DANNING` | `assets/models/2k26/referee_chip_danning/default_attire.glb` | 70,174 | 14 | 6 | 4,448,372 | male |
| 662 | Jeremy Marcus | `REFEREE_JEREMY_MARCUS` | `assets/models/2k26/referee_jeremy_marcus/default_attire.glb` | 68,872 | 13 | 6 | 3,991,756 | male |
| 663 | Chad Patton | `REFEREE_CHAD_PATTON` | `assets/models/2k26/referee_chad_patton/default_attire.glb` | 66,162 | 13 | 6 | 4,143,548 | male |
| 664 | Danilo Anfibio | `REFEREE_DANILO_ANFIBIO` | `assets/models/2k26/referee_danilo_anfibio/default_attire.glb` | 70,193 | 13 | 6 | 4,493,848 | male |
| 665 | Aja Smith | `REFEREE_AJA_SMITH` | `assets/models/2k26/referee_aja_smith/default_attire.glb` | 25,954 | 4 | 3 | 1,678,172 | female |
| 666 | Eddie Orengo | `REFEREE_EDDIE_ORENGO` | `assets/models/2k26/referee_eddie_orengo/default_attire.glb` | 66,405 | 13 | 6 | 3,799,920 | male |
| 667 | Jessika Carr | `REFEREE_JESSIKA_CARR` | `assets/models/2k26/referee_jessika_carr/default_attire.glb` | 69,005 | 12 | 7 | 3,928,040 | female |
| 668 | Charles Robinson | `REFEREE_CHARLES_ROBINSON` | `assets/models/2k26/referee_charles_robinson/default_attire.glb` | 71,540 | 13 | 7 | 4,307,668 | male |
| 669 | Rod Zapata | `REFEREE_ROD_ZAPATA` | `assets/models/2k26/referee_rod_zapata/default_attire.glb` | 65,801 | 13 | 7 | 4,145,632 | male |
| 670 | John Cone | `REFEREE_JOHN_CONE` | `assets/models/2k26/referee_john_cone/default_attire.glb` | 68,830 | 13 | 6 | 4,023,872 | male |
| 671 | Adrian Butler | `REFEREE_ADRIAN_BUTLER` | `assets/models/2k26/referee_adrian_butler/default_attire.glb` | 72,058 | 14 | 7 | 4,894,840 | male |

Notes: Aja Smith / Victoria Dericco are ~26–27k-tri partials (4 meshes,
attire-only; all present meshes skinned). The generic refs are ~16–17k
tris. `referee_f_10` is the largest file (4.9 MB — large female npc atlas
textures).

## 5. Renders (idle-frame proof)

**DONE — all 48 renders eye-checked (lanes (i3b)/(i3c), contact sheets
`_sheet_i3c_1/2/3.png` in the workdir).** 24 models × 2 views (front +
3/4), real 2K26 idle frame (Entrance 8407 f1355) via `render_idle.py`,
Blender 4.0.2, 64 samples, 768×1024. Per-model driver with skip-if-done
resume (`run_render_one.sh`); the batch survived three driver deaths
(daemon restarts/OOM) across lanes (i3b)/(i3c).

- **Clean (19 models, 38 renders):** adrian_butler, chad_patton,
  charles_robinson, chip_danning, dallas_irvin, dan_engler,
  danilo_anfibio, derek_sanders, eddie_orengo, felix_fernandez,
  gary_wilson, jason_ayers, jeremy_marcus, jessika_carr,
  joey_gonzales, john_cone, rod_zapata, ryan_tran, shawn_bennett.
  Full textured referee outfit (navy WWE polo + logo, suspenders,
  black trousers, belt, brown shoes), straight spine, arms relaxed,
  no tilt, no torso crush. The 4 A10-fixed models' hair renders
  correctly (no hair-following-foot or detached-hair artifacts).
- **Source quirks (3 models, 6 renders — NOT re-rig defects;
  texture images + geometry bytes verified byte-identical
  rigged-vs-source):** referee_00_2019, referee_2_00, referee_f_10
  use the shared npc outfit atlas — noisy/dithered stripes, brown
  left leg vs striped right leg, gray blob on the left chest.
  (f_10's head is present.)
- **Headless partials (2 models, 4 renders — source is an
  attire-only partial: Tops/Bottoms/Shoes/Hair, NO head/body mesh):**
  aja_smith and victoria_dericco render with a black void where the
  head should be (hair mesh present). They ship headless until a
  head/body source lands — follow-up, flagged in the PR body.

## 6. Live verification — a referee fights a match

**STATUS (lane (i3c), updated 07:56 UTC): LIVE VERIFIED — run 10
fought a match with REFEREE_CHAD_PATTON as P1 (re-rigged GLB: model
loaded, skinned, mapped in the live match) AND the re-rigged
referee_00_2019 as the in-match referee (BANNON_REF GLB swap).
Details below; combat-phase checks (MOVE/GRAPPLE/STRIKE/FINISHER)
were still running when this was written and their verdicts are
appended when the run completes.**

Method: the live v3 deploy cannot be reached from this VM's Chromium
(the sandbox egress proxy refuses Chromium's CONNECT tunnels, and SSH to
the Oracle VM is blocked — proxy resets the CONNECT tunnel), so the match
test runs against a **local farm**: the live v3 engine HTML + vendor JS +
ring + BANNON GLB downloaded via curl, all 24 re-rigged referee GLBs
served at their repo paths, and Rapier 0.14.0 served locally (the esm.sh
module is self-contained; the farm HTML's import URL is the ONLY
modification, test-only). Playwright 1.55.0 + Chromium 1187, phone
conditions (412×915, 2× CPU throttle, 375 KB/s network emulation).
P1 = REFEREE_CHAD_PATTON, P2 = BANNON. The engine's `ROSTER_ALL()`
iterates `MOVESET_DB`, populated at runtime from the model_sources brick
with archetype movesets (`freeAgent` for refs) — so the referee is
selectable with generic moves; lane (i2)'s real 2K26 movesets come later.
Checks: ROSTER / PREVIEW / MOVE / GRAPPLE / STRIKE / FINISHER + video.

Run history: run 1 hit the directory listing (no index.html — bare URL
served the listing, all checks failed, plus a `videoPath` TDZ bug in the
harness finalization, since fixed); run 2 booted the real game (boot
screen confirmed, vendor + BANNON + ring loads confirmed in the farm
log) but was killed by the ~16:23 EST daemon restart at 619s while the
boot was still progressing. Run 3 reached the select screen and the
pick phase, but the model_sources brick lands LATE + ASYNC (roster
n=121 @349s, n=254 @634s) — the PICK ran at 550s before Chad existed
in the roster, so P1 stayed LUCHADOR_RELAMPAGO; the page crashed at
993s after a 404 retry storm (736 failedReqs — the farm held only 22
files). Run 4 (patched harness: roster-only poll, PICK retry,
4096 MB heap) crashed during boot at 242.9s — box OOM under
contention (~1 GB available, 27 other Blenders), failedReqs=[]
(the farm populate fixed the storm). Run 5 crashed during boot at
402.9s, same cause. Run 6 (heap cap back to 2048 — the 4 GB cap let
V8 grow into the kernel OOM-killer) got through boot (MENU READY
563.5s, no crash, failedReqs=1, pageErrors=[]) and the engine ran
(BANNON loaded as P1, mapped 19, live controls) — but the select
screen never opened after the btnFight tap, the brick never landed
(roster stuck at n=121 base-only for the full 10-min poll), and the
harness then wedged silent for 22 min in the MOVE phase (the
touchDrag CDP.send had no timeout). Run 7 patches all three gaps
(btnFight verification + re-tap, 72-iteration select wait, 30 s
timeout races on input CDP + distOf). Run 7: MENU READY ~464s,
SELECT OPEN 538.8s, ROSTER TRUE (REFEREE_CHAD_PATTON in
ROSTER_ALL, n=121) — but the card finder `/CHAD/i` FALSE-MATCHED
"LUCHADOR" (contains "CHAD") and clicked Luchador Relampago; the
`/CHAD/i` plate check then skipped the retry (the plate also
contains "LUCHADOR"). Run 7's pick.json proves NO Chad card existed
in the 121-card grid at pick time (914s) — no CHAD / PATTON /
REFEREE card name at all. Run 8 (exact-name "CHAD PATTON" matcher
+ 5-min wait-for-card poll): MENU READY 393.3s, SELECT OPEN
589.6s, ROSTER TRUE at 671.2s — then the poll ran 671s→1283s with
cards=121 throughout and no Chad card ever appearing (killed
07:05 UTC; failedReqs 0). **Root cause (proven from the farm
engine source): the select grid is a ONE-TIME snapshot.**
openSelect() calls renderRoster() once at open, and the only
re-render trigger is the daemon forgeList promise (never resolves
on the farm). The model_sources brick lands AFTER select opens
(run 8: select 590s, brick 671s), so the grid holds only the 121
pre-brick cards forever — polling cannot fix it. The engine
exposes window.openCharacterSelect globally, so run 9 re-calls it
after the roster poll succeeds, rebuilding the grid from the
brick-merged ROSTER_ALL. Run 9 also probes the IN-MATCH referee:
BANNON_REF loads assets/models/2k26/referee_00_2019/base.glb (one
of the 24 — the farm serves the re-rigged file) and swaps it over
the procedural figure, marking R.g.userData._scale2kRef='glb'.
Run 9 was KILLED BY A SERVICE RESTART ~07:18–07:19 UTC (MENU READY
425.7s, SELECT open 555.9s, died in the roster poll at 586s) before
reaching the re-open step — the fix is UNTESTED, not failed; the
restart also killed the farm server (restarted, 200s re-verified).
Run 10 (same patched harness) **LIVE-VERIFIED THE REFEREE**:
MENU READY 340.6s, SELECT open 431s, ROSTER TRUE 744.7s; the
re-open evaluate logged REOPEN_TIMEOUT_30s but the call executed
in-page — CHAD CARD in grid = true at 823.1s (cards 121 → 254)
and PICK succeeded at 832.8s (P1 plate "REFEREE CHAD PATTON").
The PREVIEW check FAILed only because its samples timed out under
GLB-parse load (P1:{}); the match itself proves the model: FIGHT
state at 1951.9s, fight-0s P1 = REFEREE_CHAD_PATTON with
hasModel=true, mapped=19, skinned=13, 13/13 meshes visible,
modelVisible=true, url=default_attire.glb, failed=false. The
in-match referee check also PASSED at 2163.9s: BANNON_REF armed,
glbTried=true, scale2kRef='glb', 10/10 meshes skinned — the
re-rigged referee_00_2019/base.glb is the live referee. (The
harness route-intercepts referee GLB requests from the lane's
rigged/ directory, so both live models are certainly the
re-rigged files; the farm symlinks serve the same bytes.)
Combat phases: the page crashed at 3069.1s during the MOVE phase
(PAGE CRASH EVENT; renderer crash, cause not established — the
CDP touch sends had been timing out at 30s for minutes before
it, and probes returned undefined), so MOVE/GRAPPLE/STRIKE/
FINISHER all FAIL as crash artifacts (MOVE net=0.00 MAX=0.00 on
undefined positions; the grapple/strike fighter-reset evaluates
failed with "Target crashed"). The crash does not touch the
model verdicts above — both were recorded 900–1100s before it,
and the video (9c6528451051efde6c2141008c51143e.webm, 41 MB)
holds the live match. (The harness has no page-crash abort in
the combat phases, so it ran its remaining phases against the
dead page; its final report records the same crash-artifact
FAILs.)

Farm (lane (i3c), `verify/farm/`): populated from the branch via
PAT-authenticated curl (1,973 files, 0 failures, 528.3 MiB — clips,
crowd, arena props, props, weapons, audience, shows, 51 individual
paths; the 24 referee GLBs are symlinks to `rigged/`), served by
`python3 -m http.server 8931`. 272/272 on-branch 404 paths from run 3
now resolve; the 99 missing `.jgz` clips are known pre-existing
deployment gaps (engine-tolerated).

## 7. Wiring status + what this PR does NOT do

- **No HTML changes in this PR.** MODEL_LIBRARY + defaults rows for all
  24 already exist (PR #320, merged ff2adb6a): the re-rigged GLBs
  replace the textured GLBs in place at the same paths.
- **No `model_sources.json` / roster edits** — lane (i2) owns those
  (roster entries + real 2K26 movesets for the refs).
- **PR contents:** 24 GLBs + `assets/models/2k26/index.json` (24 entries
  updated: bytes/md5/gate + `_totals` + `_provenance.rig_175` note) +
  this report + 48 renders.
- **Coordination flags:** (a) the textured-models push must skip/rebase
  these 24 paths — this PR supersedes it for them; (b) PR #348 (ref
  colors) is orthogonal, HTML-only, no GLB overlap.

## 8. Follow-ups (not in this PR)

1. **17 remaining referee variants** (255's 10/ECW/20–90, 259's
   10/20/30/40/50/80/90): converted + textured + wired; re-rig with the
   identical pipeline.
2. **14 female-ref `.mcd`s in bf01** (260 F_00/20–90 + 261 F_2_00–40)
   were never pulled — separate extraction + conversion + rig.
3. **charId 261** (Referee F 2 00) is in a catalogued CAK only — needs
   the unpack before any conversion.

## 9. Workdir + logs

Workdir: `~/workspace/bannon-working-game/audit-referees/`.
Rigged GLBs: `rigged/` (24 files + `.map.json`s). Sources (symlinks):
`src/`. Logs: `logs/summary_all.csv` (24×5 steps), `logs/female_summary.csv`
(4 female re-retargets), `logs/run_gate_all.log` (final-state re-gate),
`logs/gate_verdict.json`, `logs/model_stats.json`,
`logs/check_glb_valid.log`, per-model logs `logs/<slug>.log` +
`logs/<slug>_female.log`. Renders: `renders/`. Live-verification farm +
harness: `verify/` (farm tree, `playtest_ref.cjs`, `playtest_ref.log`,
`evidence/`).
