# MOCAP KIT — web-upgrade lane handoff

Branch: `muse/web-upgrade-mocapkit` (off `muse/web-upgrade` @ 5526397).
Owner directive (2026-11-19 ~18:18): expand the mocap/animation toolkit with
other free industry-level stuff we don't have — pull open-source in directly,
tear down free-but-closed tools from public sources and rebuild equivalents,
wire it all into the repo. This lane did that. Nothing here was merged; the
coordinator merges.

## The one-paragraph version

The pipeline already had more than the brief assumed: MediaPipe video capture
(+ YOLOX detection via rtmlib), BVH retarget, MoMask/MDM/MotionGPT text-to-motion,
and a dataset ingester with a licence registry. What it did NOT have: any
cleanup/foot-lock (the pipeline doc itself admits feet are "not contact-locked"),
any way to read SMPL motion (the ingester registered an SMPL source it could not
convert), any in-betweening, any motion matching, or the two shippable datasets
that matter most after CMU (100STYLE, ACCAD). This lane built all five, wired
them into the existing ingest/capture flow, and verified each with a smoke test
that actually runs. The GPU video-mocap models (WHAM, GVHMR, 4D-Humans, etc.)
were researched and deliberately NOT pulled in: every one of them is GPU-gated
and sits on the non-commercial SMPL model or research-only checkpoints — the
SMPL bridge is what makes their *outputs* usable instead.

## What was pulled in + how it is wired (each one runnable, each smoke-tested)

### 1. clean_clip.py — mocap cleanup + foot-lock (NEW, original code)
- **Path:** `tools/mocap/clean_clip.py`
- **What:** denoise (moving average) + despike (single-frame pops) + foot-lock
  (contact detection → pin planted feet) on engine clip-JSON. The cleanup pass
  Cascadeur charges for, rebuilt for our format; foot-locking follows the
  published FreeMoCap/BVH-Retargeter approach (height + speed contact test,
  eased pin) without copying their code.
- **Invoke:** `python3 tools/mocap/clean_clip.py in.json --out out.json --report`
- **Produces:** cleaned clip-JSON in the same format, plus before/after stats.
- **Wiring:** `video_to_clip.py --clean` runs it on every clip banked;
  `ingest_dataset.cjs --clean` runs it on every converted clip. Foot-lock
  auto-skips pelvis-relative (video) clips with a printed note — there is no
  world foot to pin there, and silently faking it would corrupt the clip.
- **Smoke test:** `--synthetic-test` builds a noisy 60-frame walk with a
  drifting stance foot and two planted pops. Result (2026-11-19, this VM):
  foot slide **0.794 m → 0.051 m** (−94%), jitter RMS **0.0520 → 0.0060**
  (−88%), both pops fixed, 63 foot frames locked in 4 runs. **PASS.**

### 2. smpl_to_clip.py — the SMPL bridge (NEW, original code)
- **Path:** `tools/generative/retarget/smpl_to_clip.py`
- **What:** SMPL `.npz` → clip-JSON. Reads AMASS-style `poses`/`trans` and
  WHAM/GVHMR/4D-Humans-style `joints` arrays; forward kinematics through the
  SMPL 24-joint tree using our own approximate rest offsets. It never reads
  an SMPL model file, so the tool itself touches no MPI-licensed asset. Output
  matches the ingest_dataset format (metres, 1.70 m frame, floor at y=0) and
  is stamped with `--source` + `--licence`; `--ship-safe` refuses to write
  unless the licence is a known shippable one.
- **Invoke:** `python3 tools/generative/retarget/smpl_to_clip.py --npz m.npz
  --out c.json --source aistpp --licence "CC BY 4.0"`
- **Produces:** engine clip-JSON with licence + shipSafe stamped on it.
- **Wiring:** `ingest_dataset.cjs` shells out to it for every `format:'smpl'`
  source — before this lane, `combat` declared SMPL but the walker only ever
  picked up `.bvh`, so no SMPL source could be ingested at all. Verified
  end-to-end: synthetic `.npz` → `ingest_dataset.cjs --name aistpp --clean`
  → `assets/moves/datasets/aistpp/synth_smpl.json` (21 keys, 2.0 s) +
  `_manifest.json` with licence + shipSafe=true.
- **Smoke test:** `--synthetic-test` builds a synthetic AMASS-style `.npz`
  (leg swing via hip/knee axis-angles) and converts it. **PASS** (foot moves,
  20 joints, 21 keys).

### 3. inbetween.py — transitions between clips (NEW, original code)
- **Path:** `tools/mocap/inbetween.py`
- **What:** generates transition frames between clip A's last pose and clip
  B's first pose (5 easing curves, optional pelvis hop arc), or splices
  A + transition + B into one clip. The Cascadeur-inbetweener / Harvey et al.
  in-betweening job, no model, no GPU. Different from harvest.py's splice,
  which cross-fades two whole clips — this creates NEW frames between poses.
- **Invoke:** `python3 tools/mocap/inbetween.py --a A.json --b B.json
  --frames 12 --ease smooth --out T.json` (add `--splice` for one clip)
- **Produces:** transition clip-JSON, or one spliced clip-JSON.
- **Wiring:** standalone side tool operating on the same clip-JSON the
  pipeline banks; documented in `docs/MOCAP_PIPELINE.md` and
  `tools/mocap/README.md`.
- **Smoke test:** `--synthetic-test` — 12 frames, endpoints exact (a gap here
  would be a pop in-game), arc lifts the mid-frame +0.15 m, splice times
  strictly increasing. **PASS.**

### 4. motion_match.py — motion matching, query half (NEW, original code)
- **Path:** `tools/mocap/motion_match.py`
- **What:** indexes a clip directory by root (pelvis) velocity + mean pose
  signature, then ranks clips for a desired speed/heading (+ optional current
  pose). The Ubisoft/UE5 motion-matching idea, kept deliberately small: this
  is the index + query half, not a runtime — the caller blends the winner in.
- **Invoke:** `python3 tools/mocap/motion_match.py --index assets/moves/clips
  --out mm.json`, then `--index mm.json --vel 1.4 --heading 0 --top 5`
- **Produces:** `mm.json` index; ranked matches on stdout.
- **Wiring:** reads the clip-JSONs the pipeline already banks; documented in
  the pipeline doc + mocap README.
- **Smoke test:** `--synthetic-test` — 4 clips (idle/walk/run/backstep);
  each query returns its correct winner. **PASS.**

### 5. fetch_datasets.sh — licence-gated dataset downloads (NEW)
- **Path:** `tools/mocap/fetch_datasets.sh`
- **What:** downloads 100STYLE (Zenodo 8127870, 1.47 GB), the CMU BVH mirror
  (git clone preferred; codeload zip fallback), LaFAN1 (dev-only, refused
  under `--commercial-only`). Writes a `LICENSE.md` next to each set. ACCAD
  has no bulk URL — the script prints the manual step instead of pretending.
- **Invoke:** `bash tools/mocap/fetch_datasets.sh --list` /
  `bash tools/mocap/fetch_datasets.sh 100style cmu`
- **Smoke test:** `--list` runs and prints the table. The downloads themselves
  were NOT run here (1.1–1.5 GB each; see "What remains open"). The URLs were
  verified with HEAD requests (200 OK) and the Zenodo API record (below).

### 6. Registry + wiring edits (existing files, additive)
- `tools/mocap/ingest_dataset.cjs` — 7 new sources (`100style`, `accad`,
  `lafan1`, `aistpp`, `kit`, `bmlmovi`, `eyesjapan`); the walker now picks up
  `.npz` for `format:'smpl'` sources and converts via the bridge; `--clean`
  flag added. BVH path regression-tested with a synthetic 17-joint BVH:
  16 keys, 1 s, 13 joints mapped, `--clean` ran clean. `--list` verified.
- `tools/mocap/video_to_clip.py` — `--clean` flag (default off); a failed
  cleanup warns and keeps the uncleaned clip — cleanup must never lose a
  capture. `--help` verified.
- `docs/MOCAP_PIPELINE.md` — license table extended (6 new rows) + a new
  "MOCAP KIT" section. Additive; nothing rewritten.
- `tools/generative/retarget/README.md` — smpl_to_clip.py line added.
- `tools/mocap/README.md` — NEW short tool index.
- `tools/mocap/mocapkit_smoke.py` — NEW one-command runner for all four
  kit smoke tests. **4/4 PASS**, twice in a row (idempotent).

## What was torn down + built (free-but-closed, public sources only)

| Closed tool | What it does that we lacked | What we built instead |
|---|---|---|
| Cascadeur (Free: full toolset, non-commercial, `.casc` export only — no FBX out) | physics cleanup, foot planting, in-betweening, pop removal | `clean_clip.py` (cleanup + foot-lock) + `inbetween.py` (transitions). Original code, from the published descriptions of the techniques. |
| FreeMoCap (AGPL-3.0 — study-only for a closed product) | multi-camera capture, foot-locking, jitter filtering | Foot-lock + smoothing techniques in `clean_clip.py`, re-implemented from the documented approach; no FreeMoCap code copied. Its motion-output-is-yours point is recorded in the registry (`own` source). |
| Rokoko Vision / Plask / Move AI / DeepMotion (free tiers) | video → motion, cloud | Nothing to build — MediaPipe + rtmlib already cover this locally. Verdicts below. |
| Blender BVH Motion Retargeter 5 / Mocap Cleanup for Blender (Nov 2026, MIT/GPL) | contact marking, root correction, batch cleanup | Same job as `clean_clip.py`, headless, on our format. Noted as the Blender-side complement. |
| Harvey et al. in-betweening (LaFAN1 paper) | learned motion in-betweening | `inbetween.py` — the deterministic version (easing + arc), no trained model. The learned version needs LaFAN1 (NC) training data. |

## Research findings — per tool (what / licence / usable? / gap / GPU)

### Video-to-motion, open source
| Tool | What | Licence (verdict) | Usable? | Gap it fills | GPU? |
|---|---|---|---|---|---|
| MediaPipe Pose (already in use) | monocular 3D pose, 33 landmarks | Apache-2.0 — SHIPPABLE | yes, in the pipeline | baseline | No (CPU) |
| RTMPose/RTMW via rtmlib (already in use for detection) | 2D pose, 17/133 keypoints, 90+ fps CPU | Apache-2.0 — SHIPPABLE | yes, alive | 2D only; a 2D→3D lift would still be needed for capture | No |
| WHAM | world-grounded 3D motion from video | Code MIT; SMPL + AMASS-trained weights non-commercial — STUDY-ONLY | stale (last push 2024-04), installable, documented | world-frame trajectories, foot-slide-free output | YES |
| GVHMR | world-grounded motion, gravity-view coords | Custom NC licence (fetched: "educational, research and non-profit purposes only") — STUDY-ONLY | alive (2026-09), PyPI package, needs SMPL-X registration | best current world-frame quality | YES |
| 4D-Humans / HMR2.0 | image+video mesh recovery + tracking | MIT per GitHub API (no LICENSE file in repo root); SMPL + H36M/3DPW-trained checkpoints — STUDY-ONLY | alive (2026-02), 1740 stars | strongest single-image poses | YES |
| MotionBERT | 2D→3D motion lifting (DSTformer) | Code Apache-2.0; stock checkpoints trained on Human3.6M (academic-only) — STUDY-ONLY | alive (2026-03), installable | the 2D→3D lift RTMPose lacks | GPU-preferred (CPU possible, slow) |
| HybrIK | 3D pose via twist/swing IK | Code MIT; SMPL-gated — STUDY-ONLY | installable | IK-based 3D from 2D | YES |
| ROMP | multi-person 3D mesh, one-shot | Apache-2.0 per GitHub API; SMPL-gated — STUDY-ONLY | stale (2024-11) | multi-person in one pass | YES |
| VIBE | video mesh recovery (temporal) | MPI non-commercial licence (fetched) — STUDY-ONLY | superseded by WHAM/GVHMR | — | YES |
| OpenPose | multi-person 2D keypoints | CMU non-commercial research only — STUDY-ONLY | STALE (last push ~838 days ago), C++/Caffe build | none — MediaPipe/RTMPose are better and shippable | CPU build exists |
| OpenCap Monocular | single-phone 3D kinematics + kinetics | CONFLICTING: paper says code Apache-2.0; an independent licence audit records PolyForm Noncommercial 1.0.0 for the model — UNCLEAR, needs a manual check | new (Mar 2026 paper), needs OpenSim, cloud-deployed | kinetics (forces), not just kinematics | Cloud/GPU |
| FreeMoCap | multi-camera markerless capture | AGPL-3.0 (tool) — STUDY-ONLY for code; motion you record is yours | alive (v1.8.2, Apr 2026), pip-installable | multi-camera volume capture | No (CPU) |
| Motion2MixamoRig | video → Mixamo-rigged GLB (GVHMR-based) | Apache-2.0 code; GVHMR + SMPL-X registration-gated — STUDY-ONLY | new (Aug 2026), 1583 stars, CPU-able (8–15 min/30 s clip) | direct-to-Mixamo-rig output | No (CPU, slow) |
| RGB MoCap | Windows app, video → 3D animation | App code MIT; ExMR base model non-commercial — STUDY-ONLY | niche, Windows-only | — | Unclear |
| human-humanoid-tools | BVH/GLB/SMPL retarget adapters (incl. 100STYLE, LaFAN1) | Apache-2.0 — SHIPPABLE (code) | alive (2026-11), 292 stars | robot-mimic focus; our retargeters already cover the humanoid half | No |

**Bottom line:** the whole SMPL video-mocap family is study-only for a
commercial game because of the SMPL model licence, not the code licences —
and every one of them wants a GPU we don't have. The shippable path stays
MediaPipe (+ RTMPose 2D) on CPU, and the SMPL bridge lets us USE the
study-only tools' outputs as reference/dev motion where that is lawful.

### AI animation tools with free tiers (closed)
| Tool | Actually free? | Commercial use on free tier? | Verdict |
|---|---|---|---|
| Rokoko Vision (in Rokoko Create) | Starter: 30 s/month video processing, FBX export, unlimited text-to-motion clips (5 Studio imports/month) | YES — FAQ says all video/text-to-motion data can be used commercially | The ONLY commercially-usable free video-mocap tier. Vision 3.0 rebuilt Jul 2026 (no finger tracking at launch). Worth using for short reference captures. |
| Cascadeur Free | Full toolset, no time limit, 300-frame / 120-joint cap | NO — non-commercial, and exports `.casc` only (no FBX/DAE out) | Teardown target (done — see above). Cannot feed the pipeline on the free tier. Indie ($8/mo annual) unlocks FBX under $100k revenue. |
| DeepMotion Animate 3D Freemium | ~25 credits/month (1 credit = 1 s), clips ≤ 20 s | NO — personal, non-commercial | Study-only. Release notes stale since Dec 2023. |
| Plask Motion | 15 s/day, FBX/GLB/BVH | NOT STATED on the pricing page | Unclear — do not ship from it without a written answer. Changelog stopped Oct 2024. |
| Move One Free | 30 one-time credits (never expire), ≤ 30 s recordings | Royalty-free licence to the OUTPUT per the app EULA (Move keeps ownership) | Usable but tiny (30 s total, ever). iPhone app. |
| PINOC (Viggle) | 60 trial credits (~1 min motion), retargeting free | NO — free tier non-commercial | Study-only. |

### Mocap libraries (licence for SHIPPING is the question)
| Set | Licence | Ship? | Notes |
|---|---|---|---|
| CMU (already in registry) | free for all uses | YES | 2,605 clips. Fetch: `fetch_datasets.sh cmu`. |
| Truebones CC0 (already in registry) | CC0 | YES | Prior lane's finding; Gumroad page is browser-gated for re-verification (see queue). |
| Mixamo (already in registry) | royalty-free in a product | YES | No raw redistribution; no ML training on it. |
| **100STYLE (NEW)** | CC BY 4.0 | **YES** | 810 BVH, 22.1 h, 100 locomotion styles, Xsens 60 fps. Zenodo 8127870 verified (below). Registry + fetcher added. |
| **ACCAD Open Motion Project (NEW)** | CC BY 3.0 | **YES** | 115 clips, incl. martial arts. Verified on ACCAD's own page (below). Registry added; manual download (no bulk URL). |
| **AIST++ annotations (NEW)** | CC BY 4.0 | **YES (annotations only)** | 1,408 dance sequences as SMPL params. Source video is separately gated (academic application). Converts via the SMPL bridge. |
| LaFAN1 (NEW in registry) | CC BY-NC-ND 4.0 | NO | Ubisoft. Dev/reference only. Fetcher refuses it under `--commercial-only`. |
| KIT Whole-Body DB (NEW in registry) | non-commercial scientific research | NO | 3,900+ motions; SMPL format via AMASS. Dev only. |
| BMLmovi (NEW in registry) | non-commercial research | NO | 90 subjects, 21 actions; SMPL via AMASS. Dev only. |
| Eyes Japan (NEW in registry) | non-commercial research | NO | Terms at mocapdata.com. Dev only. |
| AIST DanceDB (video) | academic application | NO | Source video for AIST++, not motion data. Not in the registry. |
| Bandai Namco (already in registry) | CC BY-NC 4.0 | NO | Dev only. |
| AMASS / SFU (already in pipeline doc) | research only | NO | Unchanged. |
| Quaternius UAL (via KinemIQ) | CC0 | YES | 175 hand-made clips, not mocap. Not in the registry (no bulk source verified). |
| MotionFix | CC BY 4.0 | UNCLEAR | Text-driven motion EDITING dataset, but derived from AMASS timestamps — the CC BY label sits on AMASS-derived data. Flagged, not registered. |
| KinemIQ (285 free clips: 100STYLE + ACCAD, cleaned, one skeleton) | CC BY 3.0/4.0 per clip | YES (with credit) | Browser-gated bulk pull (account after first export) — see browser queue. |

### Other tooling
- **Blender Retarget extension** (official, Blender 5.0+, GPL): free retargeting
  inside Blender — the Blender-side complement to our headless retargeters.
  Not pulled in (it's a Blender extension, not repo code); noted for the
  Blender half of the pipeline (`tools/blender/`, `bannon_blender_rig.py`).
- **Editable Motion Paths** (Blender, GPL-3.0, v2.0.7 Nov 2026): edit mocap
  curves as paths in the viewport, incl. a Dissolve brush for baked mocap.
  Same category — Blender-side, noted not pulled in.
- **BVH Motion Retargeter 5.0** (MIT, Nov 2026) / **Mocap Cleanup for
  Blender 0.1** (GPL-3.0, Nov 2026): the newest free cleanup benches; our
  `clean_clip.py` is the headless equivalent on our own format.
- **Large Motion Matching Model** (MIT, Nov 2026): Mamba-based learned motion
  matching — research code, LaFAN1-gated (NC). Our `motion_match.py` is the
  deterministic version that needs no training data.
- **Mesh2Motion** (art CC0, code MIT): rigs + CMU-derived clips. Not pulled
  in — duplicates what CMU + our retargeters already do.
- **awesome-animation-datasets** (Shimingyi, Oct 2026): a 43-dataset catalog
  with previews — the best single reference for future dataset hunts.

## Smoke-test results (all run 2026-11-19 on this VM, CPU, no GPU, no network)

| Test | Result | Numbers |
|---|---|---|
| `mocapkit_smoke.py` (all four tools) | **4/4 PASS** (twice, idempotent) | — |
| clean_clip synthetic walk | PASS | slide 0.794 m → 0.051 m; jitter 0.0520 → 0.0060; 2 pops fixed; 63 frames locked / 4 runs |
| inbetween synthetic | PASS | 12 frames, endpoints exact, arc +0.15 m, splice clean |
| motion_match synthetic | PASS | 4 clips indexed; walk/idle/back/run each win their query |
| smpl_to_clip synthetic | PASS | 60-frame .npz → 21 keys, 2.0 s, 20 joints |
| ingest_dataset `--list` | PASS | 14 sources, 7 new, licences shown |
| ingest_dataset SMPL end-to-end (`--name aistpp --clean`) | PASS | 1 clip + manifest, shipSafe=true, licence stamped |
| ingest_dataset BVH regression (17-joint synthetic BVH, `--clean`) | PASS | 16 keys, 1 s, 13 joints mapped |
| fetch_datasets.sh `--list` | PASS | table prints |
| video_to_clip.py `--help` | PASS | `--clean` flag present |
| py_compile (6 files) / node --check / bash -n | PASS | — |

Two honest failures on the way (both fixed, not hidden): the first clean_clip
synthetic walk anchored the stance foot to the moving pelvis, so it slid at
1.26 m/s and the lock correctly refused it — the TEST was wrong, the tool was
right; fixed the synthetic gait to plant the foot in world space. And
smpl_to_clip's test asserted 18 joints where the map has 20 — a miscount in
the test, fixed.

## What I could NOT verify / could NOT run (exact reasons)

- **CLIFF** (mesh recovery): the published repo address `hs-yn/CLIFF` returns
  404 via the GitHub API and no LICENSE file could be fetched (main + master).
  UNVERIFIED — repo may have moved or been removed. GPU + SMPL-gated anyway,
  so no loss to the pipeline.
- **4D-Humans / ROMP licences**: no LICENSE file at either repo root
  (404 on main + master for both). GitHub API reports MIT (4D-Humans) and
  Apache-2.0 (ROMP) — recorded as SEARCH-VERIFIED (API metadata seen), not
  FETCH-VERIFIED. Both are SMPL-gated and study-only regardless.
- **OpenCap Monocular licence**: the Mar 2026 paper says the code is
  Apache-2.0; an independent licence audit records PolyForm Noncommercial
  1.0.0 for the model. CONFLICTING — needs a manual read of the repo's
  LICENSE before any use. On the browser queue.
- **Truebones CC0**: carried over from the pipeline doc (prior lane's
  finding); the Gumroad page needs a live browser to re-verify. On the
  browser queue.
- **WHAM weights licence**: the project page / license.html return JS shells
  to headless fetchers (confirmed by the BioLiminal audit too). Code is MIT
  (fetched); weights treated as MPI non-commercial until a human opens the
  page. On the browser queue.
- **Dataset downloads NOT run**: 100STYLE (1.47 GB) and CMU BVH (~1.1 GB)
  were verified reachable (HEAD 200 + Zenodo API record) but not downloaded
  in this lane — disk/time on a shared VM, and the fetcher exists precisely
  so the download is a one-command step for the coordinator or the Oracle VM.
  `fetch_datasets.sh` is the handoff for that step.
- **No live video capture tested**: no camera, no test footage on this VM.
  video_to_clip.py's `--clean` hook is wired and help-verified, but no real
  video was captured through it in this lane. The `--clean` path itself was
  exercised end-to-end through ingest_dataset instead.
- **No GPU tools run**: WHAM/GVHMR/4D-Humans/MotionBERT were not installed
  or executed — no GPU on this VM or the Oracle VM, and all are study-only.
  Their outputs remain usable through the SMPL bridge on a GPU machine later.
- **Plask commercial terms**: not stated on the pricing page; no answer found
  in public sources. Do not ship Plask output without a written answer.

## Browser queue (needs a live browser; never left unverified forever)

1. WHAM licence page — https://wham.is.tue.mpg.de/license.html — confirm the
   model-weights licence (code is MIT; weights presumed MPI non-commercial).
2. OpenCap Monocular repo — https://github.com/utahmobl/opencap-monocular —
   read the LICENSE file and resolve the Apache-2.0 vs PolyForm NC conflict.
3. Truebones Gumroad — https://truebones.gumroad.com/ — re-confirm the CC0
   packs and whether a bulk download exists.
4. KinemIQ — https://kinemiq.app/free-motion-capture-data/ — 285 cleaned
   clips (100STYLE + ACCAD) on one skeleton, FBX/BVH/GLB; first export free,
   then a free account. Bulk pull needs clicking through the export flow.
5. ACCAD bulk — https://accad.osu.edu/research/motion-lab/system-data —
   check whether a bulk/zip download exists behind the per-clip browsing.
6. Plask terms — https://www.plask.ai/ pricing/terms — confirm commercial
   use on the free tier (currently unstated).

## Verify log (evidence labels per the repo's evidence-label law)

FETCH-VERIFIED = bytes fetched in this run, size + sha256 recorded.
SEARCH-VERIFIED = page text seen, no artifact bytes pulled — never ranked as pullable.

| Source | Label | Evidence |
|---|---|---|
| WHAM LICENSE (MIT) | FETCH-VERIFIED | 1,068 B, sha256 3b67efe227d6d4cf70b36b59a6c5388bc500a829e36443f02c2ac77fddc1903e |
| MotionBERT LICENSE (Apache-2.0) | FETCH-VERIFIED | 11,372 B, sha256 045ee95b545fb51f5c6e28e1a50644fe618f6278f3c8720852c6fe96f53b472f |
| GVHMR LICENSE (custom NC) | FETCH-VERIFIED | 768 B, sha256 57c994b3417515f2fa311937da8ff270f00ab2ddac7d3ae52c8a72d6794f09cc |
| HybrIK LICENSE (MIT) | FETCH-VERIFIED | 1,100 B, sha256 070a813dea32feec3eb7b85c035052da4e1a6de1449292b2acd039e2914bca44 |
| VIBE LICENSE (MPI NC) | FETCH-VERIFIED | 6,476 B, sha256 282a47eddcc11a0661d3515867e10f4016593cffcc76dab4cec6f2c587df9044 |
| OpenPose LICENSE (CMU NC) | FETCH-VERIFIED | 9,686 B, sha256 be0b0fc17147b2c5f85fdfde41ea8cd08dacef8ea846082a3f727672104718a6 |
| rtmlib LICENSE (Apache-2.0) | FETCH-VERIFIED | 11,346 B, sha256 ec0a9c27a980866653f5a9901ea0e2458df074b1516e45c6842736ee5c5a4a1c |
| FreeMoCap LICENSE (AGPL-3.0) | FETCH-VERIFIED | 34,523 B, sha256 8486a10c4393cee1c25392769ddd3b2d6c242d6ec7928e1414efff7dfb2f07ef |
| MoMask LICENSE (MIT) | FETCH-VERIFIED | 1,066 B, sha256 89d4bed7dc369fecd1788de4be01931740fa96558aa0a4edc0d254d7850bf4a7 |
| MDM LICENSE (MIT) | FETCH-VERIFIED | 1,066 B, sha256 2532b783ef384bdcffb6d71af662b41f8365965c943fe5d2174695717d7a90a2 |
| 100STYLE Zenodo record 8127870 (CC BY 4.0) | FETCH-VERIFIED | API JSON 4,279 B, sha256 7d86a75248d669c23662de3251231756b2d7d1f0cd42956fb853476e33c99db4; 100STYLE.zip 1,468,515,354 B; HEAD 200 OK |
| ACCAD system-data page (CC BY 3.0) | FETCH-VERIFIED | 49,703 B, sha256 a9d3fbd3f7dfc489e124500b37bb3a33a690f5d377a7ae09a053816b7d06d9f5; page carries "Creative Commons Attribution 3.0 Unported License" |
| CMU BVH mirror zip (Shriinivas/cmubvh) | FETCH-VERIFIED | HEAD 200 OK (via codeload redirect) |
| LaFAN1 zip (ubisoft) | FETCH-VERIFIED | HEAD 200 OK (via media.githubusercontent redirect) |
| fetch_library.py (3d-animator-skill, MIT) — source of the dataset URLs | FETCH-VERIFIED | 12,274 B, sha256 1e7e7d53cef08189c5db8d85adf8b0894ebf0d056f7827960478c2acdb21340f |
| KIT database page (no licence text found on the page) | FETCH-VERIFIED | 18,595 B, sha256 82c5e8a7b0859f2bb41c09e605ef0cc027d0ebfb4b1f1014214dbfea4ab8c059; NC verdict comes from the MinT appendix (SEARCH-VERIFIED, below) |
| CMU licence (free for all uses) | SEARCH-VERIFIED | CMU READMEFIRST text via DeepWiki + roboticscenter.ai; matches the pipeline doc's existing row |
| LaFAN1 licence (CC BY-NC-ND 4.0) | SEARCH-VERIFIED | DeepWiki licence pages for ubisoft-laforge-animation-dataset + lafan1-resolved |
| AIST++ annotations (CC BY 4.0) | SEARCH-VERIFIED | 4DGS dataset audit (2026-06-18, checked against the GitHub downloader + licence) |
| KIT / BMLmovi / EyesJapan (non-commercial research) | SEARCH-VERIFIED | MinT paper appendix (NeurIPS 2024): "All of these datasets allow usage of their data for non-commercial scientific research" + per-dataset licence links |
| 4D-Humans licence (MIT per API) | SEARCH-VERIFIED | GitHub API license field; no LICENSE file in repo (404 main + master) |
| ROMP licence (Apache-2.0 per API) | SEARCH-VERIFIED | GitHub API license field; no LICENSE file in repo (404 main + master) |
| Mixamo (royalty-free commercial) | SEARCH-VERIFIED | Adobe Mixamo FAQ via assetforgeindex (checked 2026-10-15/18); matches the pipeline doc's existing row |
| Rokoko/Cascadeur/DeepMotion/Plask/Move AI/PINOC free tiers | SEARCH-VERIFIED | Vendor pricing pages via starterloot (checked Oct 22, 2026), viggle.ai (Aug 2026), bake3d.ai (Oct 8, 2026), gamedevaitools (Nov 19, 2026) |
| CLIFF repo | UNVERIFIED | `hs-yn/CLIFF` 404 via GitHub API; LICENSE fetch 404 on main + master (14 B "404: Not Found" bodies) |
| OpenCap Monocular licence | UNVERIFIED (conflicting sources) | Paper says Apache-2.0; BioLiminal audit says PolyForm Noncommercial 1.0.0 — see browser queue |
| WHAM weights licence | BROWSER-GATED | Project page + license.html return JS shells to headless fetchers |

## Files changed (this branch)

New: `tools/mocap/clean_clip.py`, `tools/mocap/inbetween.py`,
`tools/mocap/motion_match.py`, `tools/mocap/mocapkit_smoke.py`,
`tools/mocap/fetch_datasets.sh`, `tools/mocap/README.md`,
`tools/generative/retarget/smpl_to_clip.py`,
`docs/handoff/web-upgrade-mocapkit.md` (this file).
Modified: `tools/mocap/ingest_dataset.cjs` (registry + SMPL walk + `--clean`),
`tools/mocap/video_to_clip.py` (`--clean` flag),
`docs/MOCAP_PIPELINE.md` (license table + kit section, additive),
`tools/generative/retarget/README.md` (one tool line).
Deleted: none.

## What remains open (for the coordinator / next lane)

1. Run the downloads: `bash tools/mocap/fetch_datasets.sh 100style cmu`
   (2.6 GB total) — best on the Oracle VM, then ingest into the repo.
2. Browser queue above (6 items) — WHAM weights + OpenCap licence are the
   two that could change a verdict.
3. A real video through `video_to_clip.py --clean` (needs footage + the
   MediaPipe model download) to confirm the cleanup pass on a real capture.
4. GPU lane (when a GPU exists): WHAM or GVHMR for world-frame capture,
   outputs converted through the SMPL bridge — study-only motion, reference
   and dev builds only.
5. Motion2MixamoRig as a candidate second capture path if a Mixamo-rigged
   output is ever wanted directly (CPU-able, study-only via GVHMR/SMPL-X).
