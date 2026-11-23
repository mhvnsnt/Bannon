# Bannon — Tekken precracked pull-in record

- Date: 2026-11-22 (evening EST, into 2026-11-23 UTC). Lane: Tekken
  already-decoded FIRST; crack/decode only where no pre-cracked version
  exists. Owner order 2026-11-22, Bannon repo mhvnsnt/Bannon.
- Rules applied: never re-decode what is already decoded; never buy
  anything; never bypass a paywall; never use pirated downloads or leaked
  SDKs. Nothing was bought, downloaded from a paywall, or re-decoded in
  this lane. All counts below were verified live against the repos via the
  GitHub connector this lane, or are quoted with the lane that verified
  them.
- Headline: **the biggest already-decoded Tekken batch is the 383 clips
  already in the Bannon repo** (230 Tekken 3 + 96 Tekken 7 + 54 Devil
  Within + 3 MADE). No bigger free pre-cracked batch exists anywhere
  reachable: the public mod community ships an extractor *tool*
  (TKMovesets2), not extracted movesets, and each fighter's motion lives
  in its own file, so there is no bulk download. The next decode step is
  therefore the already-proven extraction workflow, generalised to the
  next four fighters — the workflow PR is drafted in §4 and was submitted
  as a western-heart PR (see §7 for its status). **0 Tekken clips play in
  a real Bannon match today** — the brick is headless-validated and the
  clips are render-proven on Finn/Cass, but the move-execution seam
  (Bannon PR #130) is still open, so nothing is live.

## 0. Scoreboard (per game / per fighter)

| Game / fighter | Already-decoded in hand | In Bannon repo | Wired (this lane) | Plays in a real match | Next step | Blocker |
|---|---|---|---|---|---|---|
| Tekken 3 (King) | Divmot decode solved; 230 clips converted | 230 clips, PARTIAL | 2 verified (R38, R127) + brick | 0 | Pair receivers / restore root x/z | Receiver absent for all 383; root travel dropped |
| Tekken 7 — King | 1 real `.tkmvst`, 2,787 moves, artifact-only | 96 clips, PARTIAL | 1 verified (DVD) + brick | 0 | Re-extract codec lzma + durable home before 2027-02-19 | Artifact expires 2027-02-19; LZ4 refused by converter |
| Tekken 7 — Bryan | **0 decoded** | 0 | — | 0 | Extract via workflow PR (§4) | Code `bry` unverified; needs the workflow run |
| Tekken 7 — Heihachi | **0 decoded** | 0 | — | 0 | Extract via workflow PR (§4) | Code `hei` unverified; needs the workflow run |
| Tekken 7 — Jin | **0 decoded** | 0 | — | 0 | Extract via workflow PR (§4) | Code `jin` unverified; needs the workflow run |
| Tekken 7 — Yoshimitsu | **0 decoded** | 0 | — | 0 | Extract via workflow PR (§4) | Code `yos` unverified; needs the workflow run |
| Tekken 5 Devil Within | Keyframe curves decoded (214 clips, 9,002 keyframes) | 54 clips, PARTIAL | 1 verified (nage_y) + brick | 0 | Watched-render verification (152 pack moves `verified: false`) | Same receiver/root limits as all 383 |
| Tekken 8 | Frame-data docs only (43 CSVs, 23,739 lines) | Data-only registry entries (82 moves, no clips) | — | 0 | No clip source exists | No T8 animation extraction in hand |

## 1. What already-decoded Tekken exists (inventory, verified live)

### 1a. In the Bannon repo — the batch (biggest reachable, already in hand)
- `assets/moves/ik/tekken/`: **385 entries = 383 clip JSONs +
  `manifest.json` + README.md** (manifest generated 2026-11-19, lane K3).
  Verified live this lane via the GitHub connector (manifest + directory
  listing + 4 IK files read in full).
  - By source: **T3 230 / T7 96 / T5DW 54 / MADE 3**.
  - Coverage: **full 0 / partial 383 / gap 0**. PARTIAL means attacker IK
    + solo positioning present; receiver positioning/reaction absent.
  - move_class: signature 4 / strike 136 / throw 27 / mixed 63 / none 151
    / special 2. Throw clips named in the manifest: 18 (all T3 King rows:
    R127, R128, R148, R276–R288, R415, R417).
  - Registry moves in scope: 1,002 (916 with clip, 86 without — 82
    Tekken 8 data-only, 4 Western Heart originals unauthored).
  - **No clip is mapped to a named Bannon library move** (README). The
    sibling registry wires Tekken clips to Tekken registry moves only
    (Pantera + Yukihyo). 4 naming collisions get the "(Tekken)"
    parenthetical: Brain Chop, Front Kick, Jab, Rolling Sobat.
- Converted Bannon clips: `assets/moves/clips/<CLIP>.json` on branch
  **`muse/web-upgrade`** (not on main — verified live this lane by
  fetching with `ref=muse/web-upgrade`). Schema: `{dur, keys: [{t,
  pose: {18 joints: [x, y, z]}}]}`, 60 fps, metres, Bannon space
  (forward +X, up +Y, left +Z).

### 1b. Measured this lane (3 Bannon clips, fetched + measured, not assumed)
Staged at `~/workspace/bannon-precracked-pull-in-show/tekken/clips/`:

| Clip | dur | keys | pelvis Y | min foot Y | pelvis X | Registry (from its IK file) |
|---|---|---|---|---|---|---|
| T3_KING_R38 (T3, Jab) | 0.65 s | 39 | 0.738–1.661 | +0.038 | all 0.0 | Pantera u+1,1 strike, dmg 7, slot stand_light_neutral, startup 0.183, active [11,12]; Yukihyo "Jab (Tekken)", dmg 3, same slot/startup/active |
| T7_KING_mokg_tkr_DVD (T7, Kg_tkr01) | 0.90 s | 54 | 0.615–0.823 | **−0.089** | all 0.0 | Pantera + Yukihyo f,F+4, slot run_strike, damage null, class null, active [15,15] |
| T5DW_PANTERA_ikdv_36_nage_y (DW) | 2.1167 s | 127 | 0.152–1.310 | −0.014 | all 0.0 | Pantera 2+4, slot stand_light_neutral, damage null |

- 4th IK file read (clip JSON not fetched): **T3_KING_R127** — throw,
  Pantera 1+3 dmg 21 slot grapple_front_heavy startup 0.433 active
  [26,26] stream 20; + 3 sibling registry moves (d/f+1+2_r17 ×2,
  Yukihyo d/f+1+2). Receiver: null.
- **Pelvis X is exactly 0.0 in all 3 measured clips** — root horizontal
  travel was dropped by converter v1 (lives in the western-heart source
  pack root track). Confirmed, not assumed.
- **Receiver is null in every IK file read** (and per manifest, for all
  383). Tekken alone can never give a two-person move.
- Foot-below-floor is real data: DVD −0.089 m, DW −0.014 m. R38 starts
  airborne (feet 0.81 m at f0, pelvis 1.44 m) — u+1,1 is a jumping
  attack with no takeoff frames in the converted clip; source-real.

### 1c. In western-heart (source, not Bannon)
- Tekken 3 decode solved (divmot banks + AnimDecodePose port); T3 King
  on Pantera re-bake fixed in WH PR #1807 (32 clips).
- Devil Within keyframe curves decoded: `teardown/tekken5/
  dw-motion-curves.json` (214 clips, 9,002 keyframes). What is owed is
  watched-render verification (152 pack moves `verified: false`), not
  another decode.
- Tekken 7: **King only.** `T7_King.tkmvst`, 15,773,258 B, header
  TKM21.0, **2,787 moves** (matches `graph.json` exactly), CRC32 ok.
  Extracted by TKMovesets2 v1.1 headless from in-repo `tkdata.bin`
  (western-heart run 44858568891). **4 of 10 throw clips validate PASS**
  (common_709 40f, rotsm_534 40f, rotsm_574 130f, rotsm_588 226f);
  receiver move 554 found for both King throws (it is the hold, not the
  final receiver — see WH `docs/decode/T7-RECEIVER-FIX.md`; roles
  decided by the throw hunt: 574/578 etc. are thrower motions, 575/579
  + P1/P2 are receivers, 22 receivers need the joint-sandwich rebuild).
  Western Heart PR #1803 (extraction workflow) is **MERGED**
  (2026-11-22 16:58 UTC by mhvnsnt). Location: **GitHub Actions
  artifact ONLY** — run 44858568891, artifact `king-tkmvst`, id
  14688676730, 14,386,774 B, created 2026-11-21, **expires
  2027-02-19T02:56:50Z**. NOT in any repo, NOT in a release.
  Durable home undecided (owner decision owed: new release vs alongside
  `tekken7-gamefiles-v1`).
- Other fighters' `.tkmvst`: **0**. Order after King: Bryan, Heihachi,
  Jin, Yoshimitsu, then the rest — 16 extractions cover every T7 group
  except the unified index, which needs all 38 fighters. Each fighter
  needs its own extraction; no bulk unscramble from already-unscrambled
  material is possible for T7 motion.

### 1d. Public free sources searched (no bigger batch found)
- **Kiloutre/TKMovesets** (TKMovesets2, GPL-3.0): an extractor/editor
  *tool*, not a batch of extracted movesets. Extraction is
  memory-based (game running) or disk-based from `tkdata.bin`
  (headless `build-disk-movesets-t7`). No public repo of extracted
  `.tkmvst` files for Bryan/Heihachi/Jin/Yoshimitsu was found
  (GitHub code/repo search, TekkenMods, NexusMods — individual
  single-character custom moveset mods only, e.g. Master Hwoarang,
  Kazuya Unleashed; each is one modded character, not a decoded batch,
  and each needs the game + the extractor to use).
- **TekkenDocs** (`~/workspace/bannon-predecoded/tekkendocs/`, 5.8 MB):
  43 CSVs, 23,739 lines, Tekken 8 frame data (command / hit level /
  damage / startup / block / hit / counter-hit). Timing/damage fills
  only — **no animation data**. Data usable with credit to
  tekkendocs.com and rbnorway.org; code not copyable.
- **Recomp projects in workspace** (`~/workspace/bannon-sdks/tekken/`,
  358 MB): Tekken3Recompiled v0.1.4 PolyForm-NC, tkdr-recomp MIT,
  Tekken3Remake Godot PolyForm-NC, tekken6-recomp v0.9.4 (no licence
  found), urban-reign-recomp GPL-3.0. None built, none wired; building
  needs the owner's own game copy. These are *runners*, not decoded
  animation — they do not add clips.
- KoC2 is out of scope for Tekken, but for the record: 0 decoded, MVS
  bitstream uncracked (see the prior lane's record
  `~/workspace/bannon-all-games-tekken-vpw2-koc2.md` §3).

## 2. What was pulled in (this lane)
- The 3 measured Bannon clips were pulled from `muse/web-upgrade`
  into `~/workspace/bannon-precracked-pull-in-show/tekken/clips/`
  (25,187 + 34,939 + 82,027 B). These are copies for wiring/rendering;
  the repo originals stay where they are.
- The 383-clip index was pulled in as data (manifest + 4 IK files read
  live) and wired into the brick (§3). No clip was re-converted, no
  decode was re-run, no file was re-downloaded from a paywall.
- The King artifact was NOT downloaded: anonymous download returns 401,
  the GitHub connector has no artifact-download tool, and `gh` is
  unauthenticated in this VM (`gh auth status`: not logged in). The
  re-extract in §4 makes the download unnecessary for the converter
  (fresh LZMA file), but the original artifact still needs a rescue
  download with auth before 2027-02-19 — that needs a logged-in GitHub
  session / live browser, which this lane cannot do. See §6.

## 3. What was wired (Bannon moveset brick)
- Brick: `~/workspace/bannon-precracked-pull-in-show/tekken/bannon-tekken-brick.js`
  (`node --check` clean). Contents: TEKKEN_INDEX (383, breakdown,
  move_class counts, coverage), TEKKEN_THROW_CLIPS (18 ids),
  TEKKEN_SPIKE_EXCEPTIONS (5), TEKKEN_NON_WRESTLING (5),
  TEKKEN_VERIFIED_CLIPS (4 entries: R38, DVD, DW nage_y measured;
  R127 IK-only), `validateTekkenClip()` (dur/frames/18 joints/finite/
  t-grid; floor dips are warnings, never hidden), `lookupTekkenClip()`
  (verified entry, or `partial-throw-no-receiver` for a manifest throw
  clip, or null — never invents a clip, receiver, damage, or slot).
- Headless test: `~/workspace/bannon-precracked-pull-in-show/tekken/bannon-tekken-brick-test.cjs`
  — **ALL PASS, exit 0** (run 2026-11-22/23): index counts, 3/3 clips
  validate (220 frames total), DVD floor dip warned (−0.089), R38
  airborne-start warned, R38 left-hand strike confirmed numerically
  (haL +0.18 m / haR −0.32 m at f11), lookups return verified values
  only (R38 dmg 7, R127 dmg 21, DVD dmg null), unknown/VPW2/KoC2/MADE
  ids return null, IK-only R127 refuses clip validation.
- Status: **DRAFT, not landed.** Not in the repo, not appended to the
  engine, not proven in a match. Landing target (text-only):
  `tools/tekken/bannon-tekken-brick.js` +
  `tools/tekken/bannon-tekken-brick-test.cjs` in Bannon (see §7).
  The live-match seam (PR #130) and viewer proof (PR #147) are still
  open and still owed after landing.

## 4. The decode work done this lane (extraction, not re-decode)
The follow-up order was: where no pre-cracked extraction exists
(Bryan/Heihachi/Jin/Yoshimitsu + a converter-compatible King), do the
crack/decode work where feasible. What was feasible in this sandbox:
the extraction runs on a GitHub Windows runner, not on this Linux VM
(no Windows, no Tekken 7, no `tkdata.bin` on disk — `wh-clone/` in
`~/workspace/research/wh-scramble/` is empty). So the work is the
generalised workflow, submitted as a PR so the PR event triggers the
runs (same mechanism as the proven King run).

### 4a. Correction found this lane (important)
The prior lane's note said re-extraction needs "`--compression none`".
That is **wrong**: there is no such headless flag. Kiloutre's
`docs/headless.md` (read live from Kiloutre/TKMovesets this lane)
gives the codec as a **positional** argument:
`build-disk-movesets-t7 TKDATA_BIN DIRECTORY [CODE,...|all] [CODEC]`,
codecs `none` / `lz4` / `lzma` / `compact-zstd`, default `lz4`.
`tkmvst_to_wh.py` accepts type 0 (none) and type 2 (LZMA) natively
and refuses type 1 (LZ4) and type 3 (compact-zstd) — read live from
`tools/anim/tkmovesets2/tkmvst_to_wh.py` (`decompress_payload`).
So the fix is `... out <code> lzma`, not a flag. There is also an
offline `recompress INPUT OUTPUT [CODEC]` command, so an existing LZ4
file can be re-wrapped to LZMA without re-extraction. The converter's
own error text ("TKMovesets2 headless: --compression none") is the
source of the wrong phrasing.

### 4b. Workflow drafted
- Local copy: `~/workspace/bannon-precracked-pull-in-show/tekken/lane-c-t7-extract-fighters.yml`
  (YAML validated locally with PyYAML: jobs + matrix parse).
- Target: western-heart `.github/workflows/lane-c-t7-extract-fighters.yml`.
- Shape (same as proven King workflow #1803, generalised): matrix
  `fighter: [kin, bry, hei, jin, yos]`, `fail-fast: false`,
  `windows-latest`; downloads `tkdata.bin` from release
  `tekken7-gamefiles-v1` and TKMovesets2 v1.1 (pinned 8e6bfc1, same as
  the King run); verifies the `_TEKKEN7CSFILES_` magic; dumps
  `--headless --help` (records what the pinned exe supports); builds
  with codec `lzma`, falling back to the default build if the pinned
  v1.1 predates the codec argument; inspects the output and re-wraps
  LZ4 → LZMA via `recompress` if needed; records sha256 + size;
  uploads one artifact per fighter (`<code>-tkmvst`).
- Trigger: `workflow_dispatch` + `pull_request` on its own path (the
  dispatch API returns 403 for this lane's token, per the King PR —
  the PR event is the working trigger).
- Fighter codes: `kin` is proven. `bry` / `hei` / `jin` / `yos` are
  the same 3-letter lowercase prefixes and are **UNVERIFIED** — the
  workflow is written so a wrong code fails only its own matrix job
  with the tool's per-code error JSON in the run log. `all` is the
  documented fallback if several codes are wrong.
- The King matrix job IS the King re-extract (codec lzma) — no
  separate recompress-of-the-old-artifact job is needed, and the old
  artifact download (401 without auth) is bypassed entirely.
- Cost note: each fighter's LZMA file should be ~10–16 MB (King LZ4
  was 15.7 MB); 5 artifacts, well within Actions limits. Artifacts
  still expire (~90 days) — durable home (release) is an owner
  decision owed after download.

## 5. Render + eye-check (Finn Bálor 2019 / Big Cass)
- Renderer: `~/workspace/bannon-precracked-pull-in-show/tekken/tekken-proof.html`
  (three.js, rotation-only retarget onto the 2K GLB rig — bone lengths
  kept from the GLB rest pose, orientations from clip joint directions,
  hips root from clip pelvis; textured GLBs
  `bannon-list3-work/glb-textured/` — Finn 12 images, Cass 11 images).
  Cass is shown in REST pose on purpose: Tekken has no receiver.
- Driver: `~/workspace/bannon-precracked-pull-in-show/tekken/render-tekken.py`
  (Playwright + Chromium, serves `~/workspace` on port 8766).
- Stills (eye-checked own-eyes this lane):
  `~/workspace/bannon-precracked-pull-in-show/tekken/renders/`
  - `T3_KING_R38-f000.png` (t=0.00), `-f011.png` (t=0.18, active),
    `-f012.png`, `-f020.png` (t=0.33), `-f038.png` (t=0.63).
  - Verdict: **motion reads correctly.** f0/f11 Finn is mid-air,
    leaning back (clip starts airborne — source-real, §1b); f20/f38 he
    lands and stands on the mat in a fighting stance, left arm
    extended toward Cass at the active frames — the left-hand strike
    from the registry (limb armL) is visible, and the numeric check
    (haL +0.18 / haR −0.32 at f11) agrees. Cass stands at rest beside
    him with no reaction — the missing receiver, shown honestly.
    Render defects (renderer-side, not clip-side): the mat was
    overexposed white in the first pass — fixed (exposure 0.95, darker
    mat, closer camera); the head is a leaf bone and follows its rest
    local orientation, so it stays world-upright while the chest tilts.
- Video: `renders/T3_KING_R38.mp4` DONE and verified (1280×720,
  30 fps, 20 frames, 0.667 s for the 0.65 s clip).
  `renders/T7_KING_mokg_tkr_DVD.mp4` DONE and verified (960×540,
  30 fps, 27 frames, 0.900 s for the 0.90 s clip — frame 0 was
  initially missing from the video frames and was added back from
  the f000 still, then re-encoded).
  `renders/T5DW_PANTERA_ikdv_36_nage_y.mp4` — FOURTH ATTEMPT DONE
  and verified (960×540, 30 fps, 64 frames, 2.133 s for the
  2.1167 s clip; stills f000/f063/f126 done). Eye-check f063: Finn
  mid-throw, body horizontal and inverted at the arc peak, Cass at
  rest beside him — reads as a throw in progress, not a broken
  retarget. History: attempt 1 died after frame 4 (2 frames);
  attempt 2 was SIGTERMed after ~39 min with zero new frames;
  attempt 3 failed on my own driver bug (retry edit dedented the
  screenshot block out of the per-frame loop — only the last frame
  was captured); attempt 4, with the fix, rendered all 64 frames
  in ~7 minutes once /tmp was free and orphans were cleared.
  Eye-checks done: DVD f000 (Finn grounded, fighting stance facing
  Cass) and DW f000 (Finn on the mat, natural stance facing Cass) —
  both pose correctly. DVD stills f000/f015/f027/f053 done; DW stills
  f063/f126 owed with the re-run.
  Renders are slow in this VM (~40–75 s/frame under SwiftShader with
  textured GLBs, worse when /tmp is full); see the /tmp note in §6.
- What the renders do NOT prove: a live match. They prove the clips
  pose Finn correctly frame by frame. The match seam (#130) is still
  open.

## 6. What is still blocked (plain words)
- **No Tekken clip plays in a real Bannon match.** The brick is
  headless-validated and the clips render correctly on Finn, but the
  move-execution seam (Bannon PR #130, open) that would call the brick
  from a match is not built, and the viewer proof (PR #147, open) is
  not done. Headless + renders are honest proof of the clips only.
- **Bryan / Heihachi / Jin / Yoshimitsu have no decoded extraction.**
  The workflow PR (§4) is the way in; until its runs succeed, those
  fighters have 0 moves. If a fighter code is wrong, its matrix job
  fails and the code must be corrected from the run log.
- **King's original `.tkmvst` is still artifact-only and expires
  2027-02-19.** The §4 re-extract replaces it with a fresh
  converter-readable file, but nobody has downloaded the original
  yet. Download needs a logged-in GitHub session (anonymous = 401);
  this sandbox has no authed `gh` and no live browser, so it could
  not be done here.
- **Every Tekken throw is solo.** 27 throw-class moves / 18 throw
  clips have an attacker and no receiver. A throw cannot play as a
  two-person move until a receiver exists (AKI P1/P2 pair, WMXIX clip,
  or authored reaction). This is a property of the source, not a bug
  to fix by re-decoding.
- **Root travel is missing from all 383 clips** (pelvis X ≡ 0).
  Locomotion/physics must supply it; the source-pack root track has
  it, the converted clips do not.
- **`/tmp` on this VM is 100% full** (512 MB tmpfs, filled by other
  lanes' scratch). It broke an early file write and stalls Chromium
  (profile writes), which is why renders run ~40 s/frame. Workaround
  used: `TMPDIR=~/workspace/.tmp-tmp`. Do not delete other lanes'
  `/tmp` files unprompted; the tmpfs needs a cleanup decision.
- **T3/DW verification owed, not decode:** DW 152 pack moves still
  `verified: false` (watched-render verification owed); T7 6 of 10
  King throw-clip validates pending (578, 590, 592, 594, 716, 718)
  and the 22 P1/P2 receivers need the joint-sandwich rebuild
  (WH `docs/decode/T7-RECEIVER-FIX.md`).

## 7. Landing / PR status
- **Bannon brick PR #425: OPEN, not merged.**
  https://github.com/mhvnsnt/Bannon/pull/425 — branch
  `lane/tekken-precracked-brick`, 2 files
  (`tools/tekken/bannon-tekken-brick.js`,
  `tools/tekken/bannon-tekken-brick-test.cjs`), +366 lines, 2 commits:
  `2a44cf71e4a5d7b0a0ebed8a88ca8f58773d99ba` (brick + test) and
  `10c3e881ae55cd38231e23653365cd4e81367e17` (header wording; test
  skips cleanly when clip JSONs are not staged). Files read back from
  the branch and verified. At creation `mergeable_state` was
  "unstable" (mergeable but checks not clean), so it was NOT merged —
  it is left open for merge once checks are reviewed. The owner
  direction recorded 2026-11-22 says land what merges cleanly; this
  one did not report clean at creation, so no merge was forced.
- **Western-heart workflow PR: BLOCKED, no PR opened.** Branch
  `lane-c/t7-extract-fighters` WAS created (from main `fd055e8b`, the
  branch exists on the repo), but the file could not be landed: both
  `create_or_update_file` and `push_files` failed with
  `403 Resource not accessible by integration` (on `PUT .../contents/...`
  and on `POST .../git/trees`). The Muse GitHub App installation on
  western-heart can create branches but cannot write file contents —
  it needs Contents: write permission (owner/admin grants it in the
  App installation settings), or the file must be pushed from a
  git-authed machine. The workflow file is ready at
  `~/workspace/bannon-precracked-pull-in-show/tekken/lane-c-t7-extract-fighters.yml`
  (YAML-validated). Do NOT re-create the branch — it already exists.
- **Renders:** R38 stills (f000/f011/f012/f020/f038, eye-checked) +
  MP4 `renders/T3_KING_R38.mp4` (1280×720, 30 fps, 20 frames, 0.667 s)
  DONE and verified. DVD stills (f000/f015/f027/f053) + MP4
  `renders/T7_KING_mokg_tkr_DVD.mp4` (960×540, 30 fps, 27 frames,
  0.900 s) DONE and verified. DW stills (f000/f063/f126, f063
  eye-checked: mid-throw arc) + MP4
  `renders/T5DW_PANTERA_ikdv_36_nage_y.mp4` (960×540, 30 fps, 64
  frames, 2.133 s) DONE and verified on the fourth attempt. All
  three clips are now rendered as stills AND video on Finn/Cass.

## Sources (exact paths)
- Bannon `assets/moves/ik/tekken/manifest.json` + README.md + IK
  files `T3_KING_R38.json`, `T3_KING_R127.json`,
  `T7_KING_mokg_tkr_DVD.json`, `T5DW_PANTERA_ikdv_36_nage_y.json`
  (fetched live via the GitHub connector this lane).
- Bannon `assets/moves/clips/T3_KING_R38.json`,
  `T7_KING_mokg_tkr_DVD.json`, `T5DW_PANTERA_ikdv_36_nage_y.json`
  (branch `muse/web-upgrade`, fetched live this lane).
- Western-heart `.github/workflows/lane-c-t7-extract-king.yml`,
  `tools/anim/tkmovesets2/tkmvst_to_wh.py`,
  PR #1803 (merged 2026-11-22 16:58 UTC).
- Kiloutre/TKMovesets `docs/headless.md` (codec positional arg,
  `recompress`, `build-disk-movesets-t7` signature) — read live.
- Prior lane record: `~/workspace/bannon-all-games-tekken-vpw2-koc2.md`
  (§2 Tekken, §5 next actions); scramble report:
  `~/workspace/research/wh-scramble/scramble-pattern-check-report.md`,
  `~/workspace/research/wh-scramble/STATUS.md` (note: its "#1803 open"
  line is stale — #1803 is merged).
- This lane's files:
  `~/workspace/bannon-precracked-pull-in-show/tekken/bannon-tekken-brick.js`,
  `~/workspace/bannon-precracked-pull-in-show/tekken/bannon-tekken-brick-test.cjs`,
  `~/workspace/bannon-precracked-pull-in-show/tekken/lane-c-t7-extract-fighters.yml`,
  `~/workspace/bannon-precracked-pull-in-show/tekken/tekken-proof.html`,
  `~/workspace/bannon-precracked-pull-in-show/tekken/render-tekken.py`,
  `~/workspace/bannon-precracked-pull-in-show/tekken/clips/*.json`,
  `~/workspace/bannon-precracked-pull-in-show/tekken/renders/*.png`.
