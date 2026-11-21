# Clip → Move: the whole flow, one command

You drop clips in. You run one thing. They're playing on moves.

```
cp  your-clips/*.fbx   assets/mocap/          # or .bvh, or .glb with animation
node tools/mocap/ingest.cjs
cp BANNON_v150.html index.html && cp BANNON_v150.html public/index.html
```

That's it. `--dry` first if you want to see what it would do without changing anything.

## What the command actually does

| step | what happens |
|---|---|
| **1. scan** | walks `assets/mocap/**` for any `.fbx` / `.bvh` / `.glb` the index has never seen |
| **2. classify** | reads each filename → category, ring position, engine key, fighting styles |
| **3. index** | appends to `assets/moves/fbx_move_map.json` — **the file everything else reads** |
| **4. map** | re-runs the library mapper and the combat mapper so moves bind to the new clips |
| **5. retreat** | re-runs the procedural generator so pose-math clips step aside wherever a real capture now covers the position |
| **6. report** | prints what each clip became, and coverage before vs after |

Every step is idempotent. Running it twice changes nothing the second time.

**Step 3 is the one that was missing.** Every mapper in the project keys off `fbx_move_map.json`, and
nothing ever added a clip to it. You could drop fifty captures in and all fifty stayed invisible —
files on disk, no move referencing them, looking exactly like "the import didn't work".

## Formats

| format | supported | notes |
|---|---|---|
| `.fbx` | yes | what the existing 202 clips are |
| `.bvh` | yes | what almost every free/CC0 set ships in — CMU, Truebones, 100STYLE |
| `.glb` | yes | only if it carries animation; the MDickie GLBs do not |

BVH support is recent. Before it, no free mocap was usable at all regardless of how much arrived.

## Naming matters, because the filename is the classifier's only signal

Good names classify themselves:

```
Running Clothesline      -> strike     RUNNING
Top Rope Moonsault       -> dive       TURNBUCKLE_TOP
German Suplex            -> grapple    STANDING_FRONT
Armbar Submission        -> submission GROUNDED_HEAD_UP
Getting Up From Ground   -> getup      GROUND_TO_STANDING_WAKEUP
Corner Dropkick          -> strike     CORNER_FRONT
Capoeira Armada          -> strike     STANDING_FRONT  [lucha, highFlyer]
```

Opaque names cannot be:

```
subject_86_trial_02      -> misc       STANDING_FRONT     <- CMU's raw naming
```

They still ingest and still work — `misc` gets a usable default — but they land in a generic slot.
If a pack ships an index of what each file contains, rename from it before ingesting and you get the
right position for free. The report lists every `misc` so you can see what needs a rename.

## Rules of the pipeline

- **A real capture always beats pose math.** Procedural clips register as `PROC_<slot>` and are only
  reached after an equip, the position's capture, and the alias chain have all missed. Adding
  captures silently upgrades whatever they cover — you never have to remove anything.
- **A manual equip always beats the auto-map.** What you set in the Move Set editor wins, always.
- **Rigs are excluded.** `X Bot`, `crash_dummy`, `*_nonPBR`, `*IKRig*` are skeletons, not actions,
  and are never offered as a move.

## Licensing — this is a commercial game

| source | licence | ship it |
|---|---|---|
| CMU Graphics Lab Motion Capture Database | free for all uses | yes |
| Truebones CC0 packs | CC0 | yes |
| Mixamo | royalty-free in a product | yes |
| 100STYLE (Mason/Starke/Komura) | CC BY 4.0 | yes |
| ACCAD Open Motion Project | CC BY 3.0 | yes |
| AIST++ annotations (SMPL params only) | CC BY 4.0 | yes |
| AMASS, SFU, most academic sets | research only | **no** |
| Ubisoft LAFAN1 | non-commercial | **no** |
| KIT Whole-Body DB, BMLmovi, Eyes Japan | non-commercial research | **no** |
| Bandai Namco Research Motiondataset | CC BY-NC 4.0 | **no** |

Record every pack's source and licence in `assets/mocap/open/LICENSES.md` as you add it. Nobody
remembers where a clip came from six months later, and an unrecorded clip has to be treated as
unusable.

## Checking coverage any time

```
node tools/mocap/ingest.cjs --report
```

Current: 184 clips indexed, 15 ring positions covered, 215 of 350 moveset picks on real capture,
137 combat moves mapped, the rest on pose math.

## VIDEO CAPTURE — the multi-person path (2026-07-27)

Owner: "I'm not doing video editing to blank out salient bodies, you can find a way to do that open
source". The masking was never manual — it was automatic, in code, per frame — but he was right that
it was a workaround standing in for a real detector.

**YOLOX-tiny (Apache-2.0, ONNX, CPU) via `rtmlib`** now finds the bodies, and MediaPipe poses each
crop in turn. Top-down, which is the standard shape for multi-person capture: the detector says
where people are, the single-person estimator runs on one person at a time — the case it is
genuinely good at. MediaPipe keeps the pose job because its world landmarks are metric 3D and that
is exactly what the retarget already consumes; a 2D keypoint model would mean rewriting the retarget
for no gain.

Frames where BOTH wrestlers are found, measured on the owner's own clips:

| clip | `num_poses=2` | mask workaround | YOLOX detector |
|---|---|---|---|
| tiger feint (619) | 6.6% | 65.6% | **100.0%** |
| falcon arrow | 1.1% | 43.0% | **95.5%** |
| ultra german | 2.7% | 43.8% | **57.5%** |
| benoit headbutt | 6.6% | 34.2% | 31.6% |
| feral run (1 man) | — | — | 2.5% |

The feral-run number is the detector being RIGHT: one wrestler in the clip, one body to find. The
Benoit clip is a distant broadcast shot where nothing sees much.

    pip install rtmlib onnxruntime          # weights cache to ~/.cache/rtmlib on first run
    python3 tools/mocap/verify_capture.py clip.mp4 --out sheet.png
    python3 tools/mocap/video_to_clip.py clip.mp4 --name X --two            # attacker + receiver
    python3 tools/mocap/video_to_clip.py clip.mp4 --name X --two --people 3 # tag double-team
    python3 tools/mocap/video_to_clip.py clip.mp4 --name X --two --swap     # roles are backwards

ALWAYS run verify_capture and LOOK at the sheet before banking. Coverage and visibility numbers do
not tell you whether the skeleton was on the right man — twice now they have been green on a clip
where the roles were inverted.

## MOCAP KIT — cleanup, SMPL bridge, in-betweening, motion matching (2026-11-19)

The owner asked for the rest of the industry's free toolkit wired in alongside this pipeline.
Full research + verify log: `docs/handoff/web-upgrade-mocapkit.md`. Everything below runs on
CPU with no model download and no GPU.

| tool | what it does | invoke |
|---|---|---|
| `tools/mocap/clean_clip.py` | denoise + despike + **foot-lock** for clip-JSON. The cleanup pass Cascadeur charges for, rebuilt for the engine's format. Foot-lock pins planted feet (world-space clips only — video captures are pelvis-relative, so it skips the lock there and says so). | `python3 tools/mocap/clean_clip.py in.json --out out.json --report` |
| `tools/generative/retarget/smpl_to_clip.py` | **SMPL bridge**: AMASS / WHAM / GVHMR / 4D-Humans `.npz` → clip-JSON. FK through the SMPL 24-joint tree with our own rest offsets — it never reads an SMPL model file. Most SMPL motion is research-only; the clip is stamped with its licence, and `--ship-safe` refuses non-shippable ones. | `python3 tools/generative/retarget/smpl_to_clip.py --npz m.npz --out c.json --source aistpp --licence "CC BY 4.0"` |
| `tools/mocap/inbetween.py` | transition frames between two clips (or a spliced A + transition + B), with easing curves and an optional pelvis hop. The Cascadeur-inbetweener / LaFAN1-in-betweening job, no model. | `python3 tools/mocap/inbetween.py --a A.json --b B.json --frames 12 --out T.json` |
| `tools/mocap/motion_match.py` | index the clip library by root velocity + pose signature, then query "which clip continues this motion best" — the Ubisoft/UE5 motion-matching query half. | `python3 tools/mocap/motion_match.py --index assets/moves/clips --out mm.json` then `--index mm.json --vel 1.4 --top 5` |
| `tools/mocap/fetch_datasets.sh` | download the shippable open sets with licence gating: 100STYLE (Zenodo, CC BY 4.0), CMU BVH mirror, LaFAN1 (dev-only, refused under `--commercial-only`). ACCAD is manual (no bulk URL). | `bash tools/mocap/fetch_datasets.sh --list` |
| `tools/mocap/mocapkit_smoke.py` | one command, all four tools' synthetic tests, PASS/FAIL each. | `python3 tools/mocap/mocapkit_smoke.py` |

Wired into the existing flow, not sitting beside it:
- `ingest_dataset.cjs` gained 7 sources (`100style`, `accad`, `lafan1`, `aistpp`, `kit`,
  `bmlmovi`, `eyesjapan`) and now actually converts SMPL sources — before, `combat`
  declared `format:'smpl'` but the walker only picked up `.bvh`. `--clean` runs
  clean_clip.py on every converted clip.
- `video_to_clip.py --clean` runs clean_clip.py on every clip it banks.

Smoke results (2026-11-19, this VM, CPU): 4/4 PASS. clean_clip on a synthetic
noisy walk: foot slide 0.794 m → 0.051 m, jitter RMS 0.0520 → 0.0060, both
planted pops fixed. See the handoff doc for the full numbers.

What was researched and deliberately NOT pulled in: WHAM / GVHMR / 4D-Humans /
MotionBERT / HybrIK / ROMP / VIBE all need a GPU and sit on the non-commercial
SMPL model or research-only checkpoints — study-only, and the SMPL bridge above
is what makes their *outputs* usable anyway. OpenPose is non-commercial and
unmaintained. FreeMoCap is AGPL-3.0 (study the technique, don't copy the code).
Of the closed free tiers, only Rokoko Vision's free plan allows commercial use
(30 s/month, FBX) — Cascadeur Free can't export FBX at all and DeepMotion's
free tier is non-commercial. Details + licence verdicts in the handoff doc.
