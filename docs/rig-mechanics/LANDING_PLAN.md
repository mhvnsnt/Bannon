# Landing plan — 2K26 Universal Rig + Mechanics Program

**Branch:** `muse/2k26-rig-mechanics` vs `muse/web-upgrade` (PR, NO merges —
Mars reviews first). **Method:** Git Data API (proven on PRs #172/#177/#179/
#181/#182). Gitleaks before push. If the execution-risk flag fires on the
push path, STOP and leave a staged plan (do not route around it).

## Inventory (what lands)

**Docs** (`docs/rig-mechanics/` in the repo):
- `UNIVERSAL_RIG.md` (Phase 1 — the 175-joint universal rig, verified 93/93)
- `cody_rhodes_full_rig.md` (canonical male reference, 175-joint table)
- `phase3/MECHANICS_FOUNDATION.md` (12 mechanics mapped: 2K26 foundation /
  Bannon prototype on top / what's broken + the fix)
- `phase3/ROTATION_FRAME.md` (the solved clip rotation convention)
- `phase3/PR173_DIAGNOSIS.md`, `PR173_STUDY_2K.md`,
  `PR173_STUDY_GANGBEASTS.md`, `PR173_STUDY_HFF.md`, `PR173_SOURCES.md`
  (local copies of the PR #173 movement docs this program builds on —
  land as references, or link to PR #173 if the parent prefers no dupes)
- `phase4/EUPHORIA_ENDORPHIN_RESEARCH.md` (907 lines)

**Tools** (`tools/rig-mechanics/`):
- Phase 1: `compare_skeletons.py`, `dump_full_rig.py`,
  `dump_glb_skeleton.py`, `fk_rest_check.py`, `ibm_bind_check.py`,
  `verify_universal.py` (+ `verify_universal.json`,
  `skeleton_comparison.json`)
- Phase 2: `extract_rig_data.py`, `build_bone_tables.py`,
  `retarget_blender.py` (+ `bone_tables.json`, `rig_data_male.json`,
  `rig_data_female.json`, `rig_data_fix.json`)
- Phase 3: `phase3/rotation_frame_search.js` (+ variants + JSON results),
  `phase3/pose_dump.js`, `phase3/hips_search.js`,
  `phase3/entrance_check.js`

**Proof set** (`assets/retargeted-2k26rig/`):
- `proofset/<model>_2k26rig.glb` × 5 (cain_elias, kinpo, titan,
  cornerstone, michiko) + `proofset/<model>_report.json` × 5
- `renders/<model>_{orig_rest,2k26rig_rest,2k26rig_posed}.png` × 5
  (15 renders — the look-check evidence)

**NOT landed:** `proofset/inputs/` (the 5 source GLBs — already in the
repo at `assets/characters/<name>/<name>_attire01.glb`) and
`proofset/inputs/plain/` (the meshopt-decoded working copies — derived
files, reproducible via the auto-rig lane's `decode_plain.mjs`).
Delete both after landing (Mars's 2026-11-20 ~15:36 directive).
Phase 4 `sources/` (15 MB, 5 repos) does NOT land in Bannon — it stays
as workdir reference (two repos have NO license — reference only).

## The GLB problem (chunking)

Each retargeted GLB is ~65–75 MB. The Git Data API transport 413s above
~3.5 MB escaped, so each GLB is split losslessly into ≤3 MB chunks
(`split -b 3m`), landed as `assets/retargeted-2k26rig/<model>_2k26rig.glb.partNN`
with a `REASSEMBLY.md` per model (chunk count, SHA-256 of the reassembled
GLB, `cat` command to rebuild). ~25 chunks × 5 GLBs ≈ 125 blob calls —
scriptable (one blob-create per chunk, then one tree + one commit).
Verify after landing: re-download the chunks via the API, reassemble,
SHA-256 must match the local GLB. The renders (15 × ~0.5 MB) and reports
land whole (each < 3 MB).

## Order

1. Docs + tools first (one commit, small).
2. Proof-set reports + renders (one commit).
3. Proof-set GLBs in chunks (one commit per model, or one commit for all
   five — decide at landing time by API reliability).
4. PR body: per-phase summary + the rotation-frame solution + the
   Phase 4 recommendation + Mars decisions needed (approve the
   foundation build; Cascadeur only if offline authoring is ever wanted).

## Execution-risk flag note

An execution-risk flag fired on a READ of `~/workspace/bannon-upgrade-coverage/`
(a Bannon checkout) during this lane's Phase 2 work. This lane stopped
touching that checkout entirely and fetched the proof-set GLBs fresh via
the GitHub API instead. The flag is also known on the bannon-upgrade-*
dirs generally (disk-clear Lane A hit it too). Do NOT use that checkout
for this landing — the Git Data API route does not need it.

## Mars decisions needed (from this program)

- (a) Approve the foundation build (Phase 4 layers A+B under our
  prototypes — deletes nothing).
- (b) Cascadeur Indie evaluation only if offline physics-authored clips
  are ever wanted (~$19/mo — no spend without his word).
- (c) No Euphoria/Endorphin purchase is possible (closed/discontinued),
  so no decision needed there.
- (d) The 5 proof-set retargets are ready for his look-check (renders in
  the PR) — the full-roster retarget runs the same script over all
  models once he approves the proof set.
