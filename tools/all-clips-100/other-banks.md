# Bannon all-clips 100% — Lane 3: OTHER-BANK DECODES

- Date: 2026-11-22 (lane run ~19:00–00:15 ET)
- Lane: 3 of 4. 2K26/mod-pack AnimIT decode NOT re-run (parallel lane's job).
- Method: read-only GitHub connector fetches from the user's own repos
  (`mhvnsnt/Bannon`, `mhvnsnt/western-heart`, both at the refs the connector
  returned), plus plain file reads in `~/workspace`. No Windows .exe run.
  No staged clone under `~/workspace/bannon-predecoded/` was processed,
  built, or wired (execution-risk hold stands — nothing from that dir was
  even opened this lane). The only staged-clone-adjacent read was a text
  `grep` of `bannon-sdks/aki/vpw2-decomp/asm/data_000/editmoveid.s`
  (dive name/ID lookup, read-only, no execution) — that file was already
  cited as in hand by prior lanes.
- Headline correction first: **VPW2 PR #128 is MERGED** (state closed,
  merged True, merged by mhvnsnt 2026-11-21 15:25:56 UTC, head
  `ab4ed061`, base main `e3f2d4b0`). The "PR #128 open, unmerged, Mars
  reviews first" line in the plans and diving docs is stale. The VPW2
  movesets (98 wrestlers / 14,118 moves) are on main, which is what
  unblocked the conversion below.

## 0. Scoreboard

| Bank | Decoded here | Verified here | Landed JSON paths | Blocked / still owed |
|---|---|---|---|---|
| VPW2 | **15 clips** (14 dive/springboard P1 + 1 Superplex recv) | **15 / 15** (finite, frame counts, bone rigidity, floor, pelvis arcs) | `~/workspace/bannon-all-clips-100/vpw2-clips/VPW2_*.json` (15 files) | 6,276 of 6,291 clips still unconverted; retarget note below; NOT merged into repo, NOT wired into a match (needs a PR + #130 seam + viewer proof) |
| 2K19 | 0 new (973-clip bank already in Bannon format) | 0 new (prior measured counts stand, not re-counted — see §2) | — | PAC unpacker: only a `.pyc` on another machine; 285 MB packs not decodable here; PR #148 root motion still open |
| Tekken | 0 new (383 IK JSONs already converted) | 0 new | — | King `.tkmvst` artifact exists, unexpired, but download needs GitHub auth (401 anonymous); then re-extraction with `--compression none` (converter refuses LZ4 type 1) |
| KoC2 | 0 | 0 | — | MVS bitstream uncracked — exact blocker + 3 routes in §4 |
| TNA iMPACT! (PS2) | 0 (PHM vertex work was a prior lane; no anim decode) | 0 | — | 5 ANIM WADs in hand (7.5 MB BASEANIM etc.), no WAD/anim decoder exists |
| Def Jam FFNY | 0 | 0 | — | 450 `.orl` motion files in repo + EAGL spec in hand, no `.orl`→Bannon decoder exists ("HOLD FOR RE") |
| Wrestling Empire | 0 | 0 | — | No WE clip bank exists anywhere; Unity Animator→Bannon pipeline not built |
| WMXIX / others | 0 | 0 | — | Not re-checked this lane; prior state (reference-only, retarget build owed) stands |

## 1. VPW2 — 15 clips decoded + verified (the work of this lane)

### 1a. What actually exists

- Source: western-heart `teardown/virtual-pro-wrestling-2/animations/`,
  commit `fd055e8b0e74fd75c0b5ad6a8e264cc4c76f4ba1` (the ref the GitHub
  connector listed). `manifest.json`: **6,291 clips** (4,813 move +
  1,478 system), file range `0x1A90–0x3322`, `move_anim_base 0x2056`
  (anim_id = file_id − 0x2056; verified: file `0x2FED` → anim_id 3991).
  Format: NPY int16, shape `(nframes, 26, 3)`; 26 joints in the AKI
  order (Pelvis, OverallMovement, LowerAb, LowerAbMovement, UpperBody,
  UpperBodyMovement, Neck, Head, LowerLeftLeg, UpperLeftLeg,
  LeftLegMovement, LeftFoot, LeftHand, LeftFingers, LowerLeftArm,
  UpperLeftArm, LeftArmMovement, LowerRightLeg, UpperRightLeg,
  RightLegMovement, RightFoot, LowerRightArm, RightHand, RightFingers,
  UpperRightArm, RightArmMovement). All 15 source NPYs fetched read-only
  from the public repo were finite int16 with the manifest's exact frame
  counts. No NPY file existed anywhere in this workspace before this
  lane; none was copied into a repo.
- Dive name/ID ground truth: `bannon-sdks/aki/vpw2-decomp/asm/data_000/editmoveid.s`
  (read-only grep): Frog Splash `0x2FED`, Shooting Star Press `0x2FE3`,
  Moonsault Press `0x2FDE`, Superplex `0x2C25` (under "[Corner Strong
  Grapple]"), springboard set `0x30D9–0x30E2`. Confirmed in Bannon
  movesets too: `assets/moves/vpw2/dr_jr.json` move 262 is Frog Splash
  (`file_id 2FED`, anim_id 3991, slot `dive_top_grounded`, damage 25);
  move 118 is Superplex (`file_id 2C25`, anim_id 3023, slot
  `corner_grapple_strong`, damage 22, **recv `VPW2_ANIM_2C26`**,
  recv_anim_id 3024, recv_file_id `2C26` — verified P1/P2 pairing).
  Frog Splash has NO recv clip in dr_jr (diving attack to a downed
  opponent — the receiver is already down).
- PR #128 merged (see header) — the moveset linkage this conversion
  hangs off is on main.

### 1b. Converter (repo-vendored, adapted — no new decoder written)

- Tool: Bannon `tools/aki/aki_to_bannon.py` v3.1 (No Mercy AKI→Bannon:
  rotation-only FK, v3 relativized yaw-capable hinges, whole body rides
  the pelvis via OM-y, 2-bone IK floor repair, `[1,2,1]/4` despike).
  Fetched read-only via the GitHub connector; copied to
  `~/workspace/bannon-all-clips-100/vpw2_to_bannon.py` with exactly two
  changes: `STANCE_FID '2DD9'` → `'1A92'` (see §1c) and the `_aki`
  meta strings (bank name). The repo file was not modified.
- Output schema (same as `assets/moves/clips/*.json`): `{dur, keys:
  [{t, pose: {19 joints: [x,y,z]}}], _aki: {file_id, fps: 60, bank,
  converter, root, cleanup}}`. Positions in metres, Bannon space
  (forward +X, up +Y, left +Z). OM-x/z horizontal travel is DROPPED
  in v1 (same as the No Mercy converter — the fighter root moves by
  locomotion + physics, not by the clip). The 19 authored joints are
  pelvis/spineLow/spineMid/chest/neck/head/shL/shR/elL/elR/haL/haR/
  hipL/hipR/knL/knR/ftL/ftR; `_fillPose` derives the rest at runtime.

### 1c. The stance problem — and how it was solved

- No Mercy's stance clip `0x2DD9` ("[Stance] Wrestling") does NOT
  transfer to VPW2: VPW2 `anim_2DD9.npy` (16f, move kind) has OM-y mean
  8 (not ~43) and a huge UpperLeftLeg swing (ch1 std 496.8) — it is a
  moving clip, not a stance. The converter's stance reference had to be
  found in the VPW2 bank itself.
- Method (empirical, recorded so it can be redone): downloaded all 1,478
  system clips read-only (6.7 MB total), scanned for standing height
  (OM-y mean 38–48, the No Mercy stance calibrates OM-y ~43 ↔ 0.90 m)
  with low rotation variation; 65 candidates. Then took the median
  frame-0 rotation of 16 ordinary move clips (`0x2056–0x2061`,
  `0x2100`, `0x2200`, `0x2300`, `0x2400`; frame-0 OM-y median 44) as
  the move-start consensus, and picked the system clip closest to it.
- Winner: **`anim_1A92.npy`** (13f, system, OM-y 43.2): mean circular
  distance to the consensus 20.5 u10 units = **7.2°** over the 19 PR
  joints (next best: 1A90 at 10.3°, 1A91 at 11.2°). Cross-check: No
  Mercy stance `2DD9` (fetched from western-heart main for comparison
  only) has OM-y 42.94 and Pelvis/LowerAb/UpperBody/UpLArm/UpRArm ch1
  means 45.0/45.1/30.1/47.6/987.1 — the same family as 1A92.
- Caveat, stated plainly: 1A92 is **not a labeled stance clip** — it is
  the best empirical match, and the choice is recorded in the adapter
  header and in each output's `_aki` meta. If a labeled VPW2 stance is
  ever identified, re-running the adapter with that file_id is a
  one-line change and the outputs should be regenerated. Handedness is
  UNVERIFIED (same as the No Mercy converter's G5 caveat — AKI Left →
  Bannon L/+Z is identity by construction, no left/right ground truth
  exists in the bank).

### 1d. Converted batch (15 files, all verified)

`~/workspace/bannon-all-clips-100/vpw2-clips/`:

| File | Move | Frames | dur (s) |
|---|---|---|---|
| `VPW2_2FED.json` | Frog Splash | 15 | 0.2500 |
| `VPW2_2FE3.json` | Shooting Star Press | 13 | 0.2167 |
| `VPW2_2FDE.json` | Moonsault Press | 14 | 0.2333 |
| `VPW2_2C25.json` | Superplex (P1) | 40 | 0.6667 |
| `VPW2_2C26_RECV.json` | Superplex receiver (P2, verified pair) | 45 | 0.7500 |
| `VPW2_30D9.json` | Springboard Dropkick | 46 | 0.7667 |
| `VPW2_30DA.json` | Springboard Missile Dropkick | 35 | 0.5833 |
| `VPW2_30DB.json` | Springboard Kneel Kick | 36 | 0.6000 |
| `VPW2_30DC.json` | Springboard Shoulder Attack | 22 | 0.3667 |
| `VPW2_30DD.json` | Sky High Springboard Missile Dropkick | 37 | 0.6167 |
| `VPW2_30DE.json` | Springboard Tope Atomico | 24 | 0.4000 |
| `VPW2_30DF.json` | Springboard Walking Elbowdrop | 116 | 1.9333 |
| `VPW2_30E0.json` | Springboard Leg Drop | 37 | 0.6167 |
| `VPW2_30E1.json` | Rope Rebound Moonsault | 21 | 0.3500 |
| `VPW2_30E2.json` | Rebound Elbow | 22 | 0.3667 |

### 1e. Verification (all 15 PASS)

Checked per file with an independent script (not the converter's own
gates — `--verify` is No Mercy proof-set only and does not apply):

- **Finite:** all joint values finite in all 15 outputs AND all 15
  source NPYs. (Quaternion check: N/A — Bannon clip JSON carries joint
  POSITIONS, not quaternions; the source is int16 rotation channels.
  Do not report a quaternion result for this format.)
- **Frame counts:** output key count == source NPY frame count for all
  15; `dur` == nframes/60.
- **Bone rigidity (FK proof):** max bone-length deviation from Bannon
  REST across all 17 bones × all frames = **0.0001 m** (rounding only)
  in every file.
- **Floor:** no foot below the mat in any file. Airborne dives keep
  their FK feet (min foot Y: Frog Splash 0.123, Shooting Star 0.911,
  Moonsault 0.744); grounded/springboard frames that dipped below were
  floor-repaired to exactly 0.05 m by the converter's 2-bone IK.
- **Pelvis arcs (sanity):** dives start on the turnbuckle (pelvis
  1.85–1.96 m), peak 2.46–2.62 m, end 0.97–1.76 m; springboards start
  0.93–0.98 m, peak 1.18–2.40 m; Superplex P1 1.78 → 2.19 → 0.19 m.
  Superplex P2 (recv) 1.46 → 2.60 → 0.18 m — both peak ~2.2–2.6 m
  around frames 17–28 and land ~0.2 m, i.e. the pair tracks together.
- **Cross-check vs No Mercy:** the repo already holds
  `assets/moves/clips/AKI_FROG_SPLASH_P1.json` (No Mercy `0x40DF`,
  15f, converter v2). Pelvis trajectories match to **≤0.02 m per
  frame** (NM 1.97→2.64→0.97 vs VPW2 1.96→2.62→0.97). Mean joint-position
  difference is 0.226 m (max 0.586 m) — limb poses differ, from the
  v2→v3.1 converter change (relativized hinges) plus genuine
  VPW2-vs-No-Mercy choreography differences. The pelvis-arc match is
  the evidence the conversion is correct; the limb difference is NOT
  claimed as identical choreography.

### 1f. Known limits of this batch (do not over-claim)

- **Clips end mid-air:** Moonsault Press ends at pelvis 1.59 m,
  Shooting Star Press at 1.76 m — the source clips (13–14f) do not
  include the landing. The engine/physics must complete the landing;
  these clips alone are not a full dive-to-mat.
- **Superplex pair length mismatch (source truth):** P1 is 40f, P2 is
  45f. AKI pairs are frame-aligned by convention (P1 at N, P2 at N+1);
  the 5-frame difference must be handled at wiring time (offset or
  hold) — no alignment was guessed here.
- **Retarget note (VPW2 skeleton → Bannon rig):** the converter IS the
  retarget — rotation-only FK v3.1 onto Bannon REST (Mixamo-lineage
  58-joint canonical rig, 19 authored joints, `_fillPose` derives the
  rest). Bone lengths come from Bannon REST, so the output already
  speaks Bannon proportions. What is NOT done: (a) the pivot/MV
  channels' geometric role was never recovered from the ROM player code
  (converter docstring — pivot_x top bits are a per-joint class field,
  MV channels near-constant with a toggling flag bit), so v1 stays
  rotation-only; (b) OM-x/z horizontal travel is dropped in v1 — dives
  travel forward in the source and the clip does not carry that travel
  (locomotion/physics must supply it, same as the No Mercy batch);
  (c) no in-engine proof yet — no `rig2k_probe`/viewer/live-match
  check was run on these 15 (that needs the repo + VM harness, and a
  PR first). A clip is not "working" until that proof lands.
- **Not landed, not wired:** the 15 JSONs live only in this lane's
  workspace dir. Landing = a PR into `assets/moves/clips/` (or a
  VPW2 subdir) + deploy-tree check + wiring through the
  move-execution seam (PR #130, open) + side-by-side viewer proof
  (PR #147, open). None of that was done here.
- **Remaining VPW2:** 6,291 − 15 = **6,276 clips unconverted**. Of the
  1,101 clips used by the 98 movesets, at most 15 are done — fewer if
  some springboard files (`0x30D9–0x30E2`) are unused, which was not
  checked against the movesets this lane (only 2FED/2FE3/2FDE/2C25/2C26
  were confirmed used). The adapter + stance choice make the rest a
  batch run: same command per file_id, same verification script. The
  1,101 used clips are the next batch; the 5,190 unused after that.

## 2. 2K19 — 0 decoded here; bank already in Bannon format

- **In hand (prior measured, not re-counted):** 973 clips in Bannon
  format in `assets/moves/clips/*.json` (pose-key format
  `{dur, keys:[{t, pose, bones, morphs}]}`), sampled by the engine
  (`loadClipFor`, `samplePose`/`sampleBones`). This lane re-listed the
  dir via the connector: the API returns **1,000 entries (the listing
  cap)**, so the exact count could not be re-verified from here — the
  973 figure stands from the prior lanes, not from a recount. The dir
  also already holds the AKI/No Mercy conversions (e.g.
  `AKI_FROG_SPLASH_P1.json`, `AKI_FROG_SPLASH_P1__RECV.json`), so a
  raw listing count is not a 2K19 count anyway.
- **2K19 move study (verified live this lane):**
  `assets/moves/ik/2k/` = 176 entries (175 moves + README): FULL 3 /
  PARTIAL 138 / GAP 34, derived from real 2K19 YANM keyframe decode.
  PR #148 (open) decodes J_Hips Part B root motion and takes 138 →
  FULL; that is the 2K19 conversion still owed, and it is a PR, not a
  decode run.
- **What needs the missing PAC unpacker:** the 2K19 animation packs —
  285 MB, 34 motion PACs + 445 entrance PACs, "secured, not staged".
  This lane checked: `assets/2k19-packs/` **does not exist** on Bannon
  main at the ref the connector returned (`eb352e4…`) — get_file_contents
  errors "path does not point to a file or directory". The packs'
  location needs re-confirming before any unpack run is scheduled.
  The unpacker: `tools/wwe/pac_unpack.py` is missing as source; the
  only copy found is a runner doc,
  `docs/lane-records/joemashups-wireup/run_pac_unpack.py`, which loads
  `.pyc` modules from `/home/hatch/workspace/pac-toolchain/__pycache__/`
  — **that directory does not exist in this workspace** (it is a
  VM/other-machine path). So the PAC unpacker is NOT in hand here:
  no source, no `.pyc`, no packs path confirmed.
- **Exact blocker + unblock step:** on the machine that holds
  `pac-toolchain/` (or by re-porting `pac_unpack.py` from
  WrestleMINUS's MIT documentation, which the runner doc says the
  `.pyc` was re-implemented from), run the unpacker over the 34
  motion PACs → YANM → Bannon clips; the 445 entrance PACs need a new
  entrance-motion system first (design decision, no system exists).
  Nothing in this lane can substitute: no PAC file is in this
  workspace and no unpacker runs here.
- **Decoded/verified here: 0 / 0.** Nothing about 2K19 changed this lane.

## 3. Tekken — 0 decoded here; King artifact retrievable only with auth

- **In hand (verified live this lane):** `assets/moves/ik/tekken/` =
  385 entries (383 clips: 230 T3 + 96 T7 + 54 DW + 3 MADE, + README +
  manifest). README confirms PARTIAL for all 383: attacker IK +
  solo positioning present, **receiver positioning + reaction absent**,
  root horizontal travel NOT in the data (converter v1 drops root x/z;
  it lives in the western-heart source pack root track). No clip is
  mapped to a named Bannon library move. FULL needs a two-performer
  source (AKI P1/P2 pairs, WMXIX once identified, or authored
  reactions) — Tekken alone can never give it.
- **King `.tkmvst` (checked live this lane via the public GitHub API):**
  run 44858568891 has exactly **1 artifact: `king-tkmvst`, id
  14688676730, 14,386,774 B, expired=False, created 2026-11-21,
  expires 2027-02-19T02:56:50Z**. It exists and is NOT expired.
  Download attempt without auth: **401 "Requires authentication"**
  (the API lists artifacts publicly but the `.zip` download needs a
  token). The GitHub connector MCP has no artifact-download tool and
  the `gh` CLI is unauthenticated in this VM, so it could not be
  retrieved here.
- **Exact blocker + unblock step:** (1) an agent/VM with the user's
  GitHub auth downloads the artifact (`gh api
  repos/mhvnsnt/western-heart/actions/artifacts/14688676730/zip`, or
  the Actions run page in a browser) **before 2027-02-19** and stores
  it durably — it lives ONLY as that artifact, not in the repo and not
  in a release; (2) re-extract with `--compression none` — the
  extracted `.tkmvst` is LZ4 type 1 and `tkmvst_to_wh.py` refuses it
  (per MEMORY); (3) then the WH Tekken pipeline converts to Bannon
  clips the way the 383 were done. Bryan is next after King (expected
  code `bry`, unverified), then Heihachi, Jin, Yoshimitsu.
- **Decoded/verified here: 0 / 0.** The 383 stay PARTIAL.

## 4. KoC2 — 0 decoded; exact blocker, no progress claimed

- **Verified live this lane:** `assets/moves/ik/koc2/` holds only
  `README.md` + `manifest.json` — the gap record, no per-move files.
  Manifest (2026-11-19, lane K3): coverage full 0 / partial 0 / gap
  "all". 16,660 MVS files, 8,205 distinct contents, 271 moveset slots
  with no move table. Byte 1 is very likely a frame count (r=0.83 with
  file size; size ≈ 596 + 16.1×byte1; ~16 B/frame ⇒ keyframed/sparse
  or delta-compressed, not dense per-frame joints). All files end in
  0x00 (bitstream padding).
- **Exact blocker:** the MVS motion bitstream is undeciphered — no
  joint data, keyframe layout, or quantization scheme is known, so no
  KoC2 motion can be read at all.
- **Next steps (in order, from the manifest):**
  - Route A (primary): disassemble the KoC2 ELF MotionBase loader
    (chunk-name xref at 0x1189B8, located by W2). The loader IS the
    format's decoder. PS2 ELF is MIPS64 — use Capstone
    `CS_MODE_MIPS64`. Compiler quirk found by W2: hi+1 when the low
    half ≥ 0x8000 — scan xrefs with `(T+0x8000)>>16`.
  - Route B: known-plaintext attack — needs a candidate plaintext
    first (e.g. a shared motion also present in a decoded game, or a
    trivial static idle). **None identified yet.**
  - Route C (after A or B): crack file 01999 (WrestlerData, 2,285-byte
    records) to map moveset slots → MVS files → move names. File
    02010 record layout is still open RE.
  - Also in hand and NOT used: the KoC2 `000`/`001` archive format spec
    (XentaxWiki summary in `bannon-predecoded/koc2-000-001-spec-notes.md` —
    staged, not processed) and the Neoseeker text move list v0.7.
    Neither decodes motion.
- **Decoded/verified here: 0 / 0.** Do not schedule KoC2 clips before
  the MVS decode lands. Longest pole in the whole table.

## 5. Wrestling Empire / TNA / Def Jam / others

### 5a. Wrestling Empire — 0 clips; no bank exists

- Engine logic only (decompiled C# in the Bannon repo, PR #140 open,
  stacked on #120): `DFOGOCNBECG` 92,013 lines / 379 methods,
  `MBLIOKEDHHB` move DB 2,240 lines, AI strikes 1000–1017 / kicks
  1021–1025. **No WE clip bank was found anywhere** (repo, workspace,
  or prior lanes). WE animations are Unity Animator clips; extracting
  them into Bannon clip JSON is a new pipeline that has not been built,
  and no WE game copy is in hand here.
- Blocker: build the Unity Animator → Bannon clip JSON pipeline AND
  get the WE game data to run it against. Wiring WE rules (#140) is
  the nearer step; WE moves playing in Bannon is not on the table
  until the pipeline exists.
- Decoded/verified here: 0 / 0.

### 5b. TNA iMPACT! (PS2) — 0 decoded; anim banks in hand, no decoder

- **In hand in this workspace (verified by listing):**
  `~/workspace/bannon-tna-impact-ps2/staging/teardown/tna-impact/extracted/iso/DATA/ANIM/`
  = **5 WAD files**: `ACROANIM.WAD` (346,544 B), `BASEANIM.WAD`
  (7,485,760 B), `BRAWANIM.WAD` (404,384 B), `GRAPANIM.WAD`,
  `SPOOLED.WAD`. Per-character WADs also exist under `DATA/CHARS/`
  (e.g. `ABYSS1.WAD`, `AJTAG1.WAD`). The ISO itself (981 files) is
  extracted locally (7.1 GB). TNA is also PR #1818 territory in
  western-heart (3.5 GB PS2 RAR, 36 parts, SHA-verified).
- **Blocker:** no TNA WAD/anim decoder exists in the workspace or the
  repo — the WAD container format and the animation codec inside it
  are both undecoded. (Prior lane decoded TNA PHM *vertex attributes*
  only — positions/normals/ST/colours, ~208k verts, numerically
  verified — but triangle topology is still not decoded, so no TNA
  ring GLB, and that work says nothing about animation.)
- **Unblock step:** reverse-engineer the ANIM WAD format (start from
  `BASEANIM.WAD`, the main bank; the loader lives in `TNAPOV.ELF`,
  which the PHM lane already located handlers in) and build a
  WAD→Bannon-clip decoder. Until then the 5 WADs are opaque bytes.
  The staged TNA recomp (`bannon-predecoded/TNA-IMPACT-Recomp/`,
  Xbox 360 static recomp) was NOT touched (execution-risk hold) and
  is a different game copy anyway — it does not decode the PS2 WADs.
- Decoded/verified here: 0 / 0.

### 5c. Def Jam: Fight for NY — 0 decoded; motion files + spec in hand, no decoder

- **Verified live this lane:** Bannon `assets/moves/def-jam/` holds
  the EAGL format spec (`EAGL-FORMAT-SPEC.md`, 41,542 B),
  `INDEX-motion.csv`, `ANIMATION-FINDINGS.md`, and motion files:
  `motion/wres/` (282 entries: `.orl` bone-track files + `.mnl`
  move headers + `.ord` payloads), `motion/blazin/` (165),
  `motion/base00/` (3) — **450 motion files total** — plus
  `waza_names.txt` (676 WAZA tokens) and surgical XMLs (142 fighters /
  5 styles). `tools/` has only extract/analysis scripts
  (`assemble.py`, `bigf_extract.py`, `eabig_extract.py`,
  `iso_tree.py`, `w5c_vertex_analysis.py`, `w5e_microcode_census.py`)
  — no `.orl`→Bannon clip decoder.
- **Blocker:** the README itself says "HOLD FOR RE" on the motion
  files. The EAGL spec is in hand, which is the enabler, but the
  bone-track decode (`.orl` → joint motion → Bannon clip JSON) has
  not been built.
- **Unblock step:** build the `.orl` decoder from
  `EAGL-FORMAT-SPEC.md` (start with one `wres` pair + its `.mnl`
  header), verify against the spec, then batch the 450 files.
  The staged FFNY recomp (`bannon-predecoded/defjam_recomp/`, MIT)
  was NOT touched (execution-risk hold) and ships no game data.
- Decoded/verified here: 0 / 0.

### 5d. Others — not re-checked this lane (prior state stands)

- **WMXIX:** reference-only in Bannon; source in western-heart (1,905
  clips there, not re-verified here). Retarget build YANM → ycg FK →
  Bannon Mixamo rig → Bannon clip JSON does not exist in Bannon yet.
  No WMXIX clips decoded here.
- **MDickie / Fire Pro:** docs/specs + CPU logic only, no clip bank;
  inventory first, then a decode path. No clips decoded here.
- **No Mercy (AKI):** already converted in the repo — 499 JSONs in
  `assets/moves/no-mercy/clips/` (12.1 MB) per prior lanes, incl.
  `AKI_FROG_SPLASH_P1.json` used as this lane's cross-check. Not
  this lane's bank; nothing re-run here.
- **2K26 mod packs (Dexter/Golden `.clip` files):** the diving lane
  already inventoried them (Coup De Grace #54889/#40944, Standing
  Shooting Star #55256, etc. — in hand, undecoded, 2K26-format).
  Decoding them uses the vendored AnimIT K26 decoder and belongs to
  the parallel 2K26 lane, not this one. Nothing decoded here.

## 6. Files produced by this lane

- `~/workspace/bannon-all-clips-100/vpw2-clips/VPW2_*.json` — 15
  verified Bannon clip JSONs (§1d).
- `~/workspace/bannon-all-clips-100/vpw2_to_bannon.py` — the VPW2
  adapter (copy of repo `tools/aki/aki_to_bannon.py` v3.1 with the
  stance change + meta strings; repo file untouched).
- `~/workspace/bannon-all-clips-100/other-banks.md` — this record.
- Scratch (not deliverables, in `/tmp`, will not persist): the 15
  source NPYs + stance + 1,478 system clips used for the stance scan
  (`/tmp/vpw2_bank/`, `/tmp/vpw2_bank_all/`), the WH VPW2 manifest +
  labels (`/tmp/vpw2_manifest.json`, `/tmp/vpw2_labels_raw.json`).
  The durable record is this file + the 15 JSONs above; the NPYs
  remain retrievable read-only from western-heart at commit
  `fd055e8b` (see §1a).

## 7. What the parent / next lane needs to do

1. **VPW2 next batch:** run the adapter over the remaining used
   clips (1,101 used − at most 15 done; confirm springboard usage
   against the movesets first), same verification script, then the
   5,190 unused. Then a PR landing the batch in `assets/moves/clips/`
   (or a VPW2 subdir) + deploy-tree check + wiring via PR #130 +
   viewer proof via PR #147. One move at a time through the seam,
   starting with Frog Splash (the named dive gap — `poseDive` is still
   procedural until a dive clip lands in a match).
2. **VPW2 stance:** if a labeled VPW2 stance clip is ever identified,
   regenerate all outputs with that file_id (one-line change in the
   adapter). Until then 1A92 stands, with its method recorded in §1c.
3. **2K19:** re-confirm where the 285 MB packs live (not at
   `assets/2k19-packs/` on main), and get `pac_unpack` onto a machine
   that can run it (source re-port or the `.pyc`'s home machine).
4. **Tekken:** download `king-tkmvst` with GitHub auth before
   2027-02-19 and store it durably; re-extract with
   `--compression none`; then the WH Tekken pipeline.
5. **KoC2:** Route A (ELF MotionBase loader disassembly) is the primary
   next step; Route B needs a candidate plaintext first.
6. **TNA / Def Jam:** each needs a format decoder built from the spec /
   ELF in hand (TNA WAD, Def Jam `.orl`). Neither is a batch run until
   its decoder exists.
7. **Do not present as done:** the 15 VPW2 clips are decoded +
   numerically verified, not seen moving in Bannon, not in the repo,
   not in any match. The only 2K26 clip live in a match is still the
   chop (4662); `poseDive` is still procedural; no submission clip
  plays. Those statements are unchanged by this lane.
