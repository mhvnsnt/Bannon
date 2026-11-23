# Claude Code Handoff Pickup — REPORT

**Date:** 2026-11-22 (America/New_York). **Lane:** claude-handoff-pickup
(`~/workspace/claude-handoff-pickup/`). **Order:** Mars, 2026-11-22 ~11:24 —
pick up the work Claude Code has been doing; handoff documents in the repo say
what needs working on.

**Bottom line:** the handoff docs DO exist (54 files read, Bannon + western-heart).
Claude Code is actively working RIGHT NOW on branch
`claude/aaa-bannon-leg-stepping-sdwcjb` (7 PRs merged today, main head
`eb352e4b`). The web-upgrade program's PRs are ALL merged (the #220 integration
batch, 2026-11-21 18:24 UTC) — most of the docs' "open PR" items are already
done. I picked up and finished the mocap-kit licence queue (5 of 6 resolved)
and ran the first real video through `video_to_clip.py --clean`. The remaining
arcade-side work is inventoried below; Bannon-side items are listed for relay.

## 1. Handoff docs found + read

### Bannon repo (`mhvnsnt/Bannon`, main) — 44 files

**Root (16 files, 492K)** — in `docs-root/`:
`HANDOFF.md` (10,113 B — read in full), `HANDOFF_MUSE_ARCADE_PROGRESS.md`,
`HANDOFF_MUSE_OWNER_SOURCE_INTEGRATION_PROGRESS.md`,
`HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md`, `HEY_CLAUDE_READ_ME_FIRST.md`,
`MUSE_AGENT_HANDOFF.md`, `MUSE_MISSION_BRIEF.md`, `MUSE_WORK_LOG.md`,
`CLAUDE.md` (~213K — sampled: first 200 lines + all TODO/FIXME/UNFINISHED/
STILL OPEN/BLOCKED/PENDING grep hits), `docs/HANDOFF_CURRENT_WORK.md` (101 KB —
the big one, waves 1–5, read in full by the bannon-root slice),
`docs/HANDOFF_TO_CLAUDE_MERGE.md`, `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md`,
`docs/handoffs/STICKUP_V2_DECISIONS.md`, `docs/handoffs/STICKUP_V2_STATUS.md`,
`docs/agent-handoff/PRODUCERBOT_WORKFLOW.md`, `.claude/agents/bannon_dev_agent.md`.

**`docs/handoff/` (28 files, 592K)** — in `docs-handoff/` (Claude's EXISTING
web-upgrade docs on main; the Bannon-side lane's NEW docs there are a separate
PR, not yet on main — not confused with these): `HANDOFF_OWNER_CURRENT.md`,
`web-upgrade-2k26-ui.md`, `-converterv3.md`, `-coverage-locate.json`,
`-coverage.md`, `-easymoves.md`, `-exertion-a/b/c/d-BRIEF/e.md`,
`-feelvideo.md`, `-frontend.md`, `-hosting.md`, `-loadorder.md`,
`-mocapkit.md`, `-models.md`, `-physics-study.md`, `-physics.md`,
`-physicspull.md`, `-redeploy.md`, `-regression.md`, `-retargetfix.md`,
`-ropefix.md`, `-ropes-fix.md`, `-ropes.md`, `-theory-model.md`, `-variants.md`.

### western-heart (`mhvnsnt/western-heart`, main) — 10 files

In `docs-western-heart/`: root `HANDOFF.md` (2026-11-22, current),
`CLAUDE.md`, `docs/HANDOFF-CAPE-JONES-X-WESTERN-HEART.md`,
`HOW-TO-CONTINUE.md`, `PR-STATUS.md`, `CRITICAL-PATH-STATUS.md`,
`WH-100-GAP-INVENTORY-2026-10-30.md`, `WORKLOG.md`, `BUILD-LOG.md`,
`docs/agent-handoff/PRODUCERBOT_WORKFLOW.md`.

**Per-slice summaries (full detail):**
- [web-upgrade-summary.md](sandbox://workspace/claude-handoff-pickup/web-upgrade-summary.md) — 28 files, 153 deduplicated items (19 arcade / 134 Bannon).
- [bannon-root-summary.md](sandbox://workspace/claude-handoff-pickup/bannon-root-summary.md) — 16 files, 117 items (37 arcade / 80 Bannon).
- [western-heart-summary.md](sandbox://workspace/claude-handoff-pickup/western-heart-summary.md) — 10 files, ~40 items (1 arcade group / rest WH-game).

**Not read (noted for completeness):** `.claude/agents/` (18 subagent
definitions) + `.claude/skills/bannon-verify/` in Bannon (standing
instructions, not handoffs); western-heart `docs/handoff/HOW-TO-WORK-LIKE-GROK.md`
+ `HANDOFF-2026-10-23.md` (referenced by WH CLAUDE.md, not downloaded);
Bannon `claude-plugins-official-main/` + zip.

## 2. Repo state verified via API (2026-11-22 ~12:00–13:00 EST)

- **Bannon main head: `eb352e4b`** (merge of PR #357, 2026-11-22 16:45 UTC).
  Claude Code is ACTIVELY working now: #347 (2K26 integration), #349 (HANDOFF.md
  pickup doc), #351 (2K26 ring kit + Rapier freeze fix), #353 (BANNON_K26 native
  2K26 animation), #354 (BANNON_SCULPT torso fix + camera-side crowd cleared),
  #355 (runtime 2K assets to phone + decode selection), #357 (live re-check —
  "kit loads on the phone, 617k tris is the new top priority, crowd still too
  close"), #360 (2K26 arena data part 2b) — all merged 2026-11-22.
- **Bannon open PRs: 27 at ~12:20 EST** (saved in `open-prs-p1.json`). Still
  open from HANDOFF.md's queue: #116, #118, #120, #121, #123, #130, #140,
  #144, #147, #148. Other open then: #166 (universal console), #198, #229,
  #237, #241, #270 (creator v9), #272 (creator v9.1), #322, #331, #339, #342,
  #345 (Bannon-side handoff docs PR), #348, #352, #356, #358 (2K26 model audit
  wave 1), #359 (creator renders 418 + switcher v10). **UPDATE ~14:35 EST
  (merge sweep complete, per MEMORY.md):** the sweep merged its 11 PRs + #358
  into `muse/web-upgrade` (head `cbfe3adb`); era PRs #331/#339/#342 merged
  despite the hold (follow-up PRs now, not branch amendments); #348 CLOSED
  unmerged (superseded by #367). Still open (9, for sweep 2): #364 (John
  Ford), #371 (commentary desk), #369 (ring steps), #352 (combat data), #345
  (handoff docs), #376, #374, #372, #356. **Main head unchanged** (`eb352e4b`,
  re-verified 19:37 UTC) — the sweep merged into web-upgrade, not main.
- **All web-upgrade PRs MERGED** (verified against closed-PR pages 1–3):
  #95, #96, #99 (2026-11-19), #129, #131, #135, #150, #151, #152, #153, #154,
  #155, #156, #157, #159, #160, #162, #177, #200 (all 2026-11-21 18:24:59Z,
  the #220 integration batch), #218, #221, #222, #224, #226, #231 (169 decoded
  / 97 landed AnimIT clips, merged 2026-11-22 01:57 UTC), #239. **#177 merged
  despite the doc's "must not merge as-is (2K crowd, 679,662 tris)"** —
  flagged for the Bannon side (relevant to the phone-speed priority).
  #309/#310/#311 ALL MERGED 2026-11-22 08:15–08:50 UTC — HANDOFF.md's
  "BLOCKED — merge conflicts" note is STALE.
- **western-heart open PRs: 43** (saved in `wh-open-prs.json`). Arcade-feeding:
  #1814 (KoC2 raw), #1770 (KoC2 teardown), #1783 (Toukon English), #1798
  (No Mercy re-extract), #1817 (WMXIX), #1818 (TNA Impact), #1772/#1773/#1775/
  #1777/#1778 (WMXIX/YANM). #1792 MERGED 2026-11-22 15:30 UTC (WH HANDOFF.md's
  §6 "#1792 merge" owner item is already resolved). #1830/#1831/#1832/#1833
  merged today (canon sync, DOA6 bank, SFIV/SFxT wiring, WH HANDOFF.md doc).

## 3. What I picked up and finished (arcade-side)

### 3a. Mocap-kit browser queue — 5 of 6 RESOLVED (licences)

Source: `docs/handoff/web-upgrade-mocapkit.md` browser queue (6 items, "WHAM
weights + OpenCap are the two that could change a verdict"). Full findings in
[mocap-licence-findings.md](sandbox://workspace/claude-handoff-pickup/mocap-licence-findings.md).

1. **WHAM weights — RESOLVED: non-commercial (research only).** Code is MIT
   (verified directly from `yohanshin/WHAM` LICENSE). Weights are NOT covered
   by the repo LICENSE; the project page returns JS shells, and WHAM
   checkpoints are trained on AMASS (MPI custom non-commercial licence,
   verified by the BioLiminal audit). Kit stance unchanged (already study-only).
2. **OpenCap Monocular — RESOLVED: PolyForm Noncommercial 1.0.0.** Verified
   directly from `utahmobl/opencap-monocular` LICENSE. The "conflict" is two
   repos: OpenCap Core is Apache-2.0; OpenCap Monocular is PolyForm NC.
   Non-commercial only; study-only use permitted.
3. **Truebones — CORRECTED: CC0 NOT confirmed.** No CC0 statement on the
   Gumroad pages. Third-party survey (2026-11-08) records "Royalty free, any
   purpose" — downgrade the kit's CC0 claim; save the licence text with any
   download. Store live with many FREE packs (code `truebonesfree`); no bulk
   download (per-pack checkout).
4. **KinemIQ (285 clips) — STILL OPEN, needs a live browser** (click-through
   export flow). Flagged for the parent to arrange a browser task.
5. **ACCAD — RESOLVED: CC BY 3.0, no whole-collection zip.** Per-set zips
   (~25 links) on the ACCAD page; martial-arts sets (Kicks 21, Punches 15,
   Stances 15, Walks/Turns 22) most relevant for wrestling. Commercial-safe
   with attribution.
6. **Plask — RESOLVED: free tier non-commercial only.** Freemium = 15 s/day,
   FBX/GLB/BVH export; ToS limits free use to personal non-commercial;
   commercial licence only on the paid "Commercial subscription plan" (pricing
   page doesn't say which plan that is — ask Plask before shipping).

### 3b. First real video through `video_to_clip.py --clean` — DONE, PASS

Source: mocapkit doc item 4 ("A real video through `video_to_clip.py --clean`…
No live video capture tested"). **First live video capture test: PASS.**

- **Footage:** Mixkit 591, a young man doing jumping lunges at the gym
  (1.67 MB, 24.5 s, single person, full-body, free stock, no attribution).
- **Environment built:** mediapipe 1.2.3 + opencv-contrib-python 5.1.0 +
  matplotlib 3.11.2 (pip --user); MediaPipe pose landmarker full model
  (9,398,198 B, Google storage). Fixes found along the way: numpy 2.x breaks
  the system matplotlib (needed pip matplotlib 3.11.2); MediaPipe needs
  libEGL.so.1 (from `~/workspace/.blender-libs/`) + libGLESv2.so.2 (extracted
  from the Ubuntu libglvnd .deb — Chromium's libGLESv2 is a stub lacking
  `glBindBuffer`; apt was lock-held by another lane).
- **Result:** `596 frames @ 30fps -> 20.43s, 28 keys, 14 bones, visibility
  0.87, 45.6 KB` — exit 0. Clip JSON `{dur: 20.4333, keys: 28}` with 20 pose
  joints + 14 Mixamo-named bones per key. **Clean pass confirmed on a real
  capture:** 43 spikes fixed, jitter RMS 0.58944 → 0.07999 (7.4× reduction),
  foot slide 0.000 m. `index.json` updated by the tool.
- **Footage sources that FAILED along the way:** mediapipe-assets URL (404),
  GTV bucket (AccessDenied), GitHub mediapipe test video (404), Wikimedia
  Commons (429 — shared egress IP rate-limited), Pexels (connection cut),
  archive.org Muybridge film (a documentary ABOUT Muybridge, no moving subject).
  Mixkit + archive.org downloads work from this VM.
- **Artifacts:** clip at `mocap-test/out/JUMPING_LUNGE_TEST.json`, run log
  `mocap-test/run1.log`, model + footage in `mocap-test/`.

### 3c. PR — STAGED, awaiting approval (branch card pending)

One PR combining the licence findings + the capture proof, staged and ready.
Branch `muse/handoff-mocapkit-followup` from main @ `eb352e4b`.

**Staged files** (`pr-staging/`, 58 KB total, well under the 3 MB batch limit):
- `docs/handoff/web-upgrade-mocapkit-licences.md` (7,077 B) — the licence
  queue resolutions (§3a).
- `docs/handoff/web-upgrade-mocapkit-video-proof.md` (4,015 B) — the capture
  proof (§3b: stats, footage source, environment fixes, command).
- `docs/handoff/evidence/JUMPING_LUNGE_TEST.json` (46,729 B) — the captured
  clip (proof artifact only; key `JUMPING_LUNGE_TEST` is referenced nowhere
  in the engine).

**State as of 20:11 UTC:** the `create_branch` call is in flight — approval
card `connector-attempt-0a9c978848eabf5739f9c8b610bfc691c73dd20f6e3172b66c8c9cb492739272`
requested 19:56:27 UTC, expires 20:26:27 UTC, still awaiting Mars's decision
after ~10 min. The write is deduped server-side ("an equivalent connector
write is already running") — do NOT re-fire create_branch while the card is
pending. If Mars approves, the branch is created even without a live waiter;
verify with `get_file_contents` on the ref, then finish with:
1. `github push-files` (source `pr-staging/`, 3 files, message "Mocap kit
   follow-up: licence queue + first live video capture proof") — 1 approval.
2. `create_pull_request` head `muse/handoff-mocapkit-followup` → base `main`,
   title "Mocap kit follow-up: licence queue resolved + first live video
   capture" — 1 approval. Do NOT merge (merge coordinator owns sequencing).

**CLI syntax note:** `github call-tool` takes `--name <tool>
--arguments-json '<json>'` — NOT a positional tool name (the positional form
errors "unexpected argument").

## 4. Arcade-side unfinished items (inventory, cross-checked)

Items from the three summaries, deduplicated and checked against current repo
state + already-owned work (round-2 hunt, pre-extracted hunt, landing lane,
era attires, version gallery, hall-nash hunt, camera fix, merge coordinator,
goldust show-me, audit wave 2, cody models, nakamura hair fix — NOT duplicated
here). Numbering: W# = web-upgrade summary, R# = bannon-root summary (A#),
WH# = western-heart summary.

### Moveset creator / move library
- **W1/W2 (R—): 2K26 create_moveset .jsfb files (13) + other UI/Projects +
  UI/Screens files (8,073 paths) — pull still open.** The block (no CAK source)
  is RESOLVED: bf01 was extracted 2026-11-21 and the 13 layout files confirmed
  present. The pull needs a bf01 re-extract (disk-gated — Bannon full-pull
  owns CAK extraction; VM expansion pending). Creator v9/v9.1 shipped with
  measured geometry; the .jsfb pull would verify it against the real layouts.
- **R19: 691 roster slots carry wrong data** (`ShoulderBag` 6-second running
  shoulder-tackle in 691 auto-built `roster_movesets.json` slots). Regenerate
  from measured clip features (duration, airborne fraction, contact limb), not
  `pos/engine` labels.
- **R20: no good standing strikes in the library** (best matches score 6–16/100).
  PR #231 has LANDED (169 decoded / 97 landed) — map real 2K strikes from it,
  or generate with `tools/mocap/text_to_clip.py` (MoMask, CPU). Score < 20 = no
  match.
- **R24: all-moves follow-ups (`gaps.md`):** VPW2 finishers (params f37–f40);
  193 unnamed VPW2 moves; KoC2 variant movesets (24 of 44 differ); the other
  108 KoC2 wrestlers; the 3 Pancrase guys' KoC2 movesets don't exist (roster
  cut). Naming-scheme unification is Mars's call later.
- **R34: per-wrestler 2K movesets 0/25 (Lane F)** — 2K work is a generic
  library + editor slots only; 2K19 PAC batch 2+ for Big Show + Vader; WMXIX
  slot ID — Big Show's model among the 127 OBJs in-repo, unidentified, needs
  Mars's eye.

### Animation proofs / footage
- **W6 (R—): footage comparison PENDING for all moves** (easymoves + all 12
  converter-v3 clips + AKI G5 handedness). No move is claimed to match No Mercy
  footage yet. Owned by the move-review lane (stopped pending Mars's go-ahead
  per B76) — NOT started by me to avoid duplication. Needs a dedicated lane +
  real footage when the go-ahead lands.
- **W12: easymoves 4-move re-judge — MOOT.** Elbow Drop / Flying Lariat / Jab /
  Uppercut verdict disagreement (v1 vs v2 frames) is superseded: PR #156 merged
  with the v2 verdicts as the lane record, and converter v3 regenerated the
  clips. Close, don't re-judge.
- **W7/R15 (G9): Gore at full speed needs Mars's eyes** on the live game (or a
  capture from a real machine). Headless harness cannot produce it. Blocked on
  Mars.
- **R28: feel-video follow-up** — a before/after feel VIDEO is still owed
  (PR #151 merged; the gate ran on procedural bodies only). Closer camera
  (narrower `__baseFov`) would make hits read bigger.
- **R31: character video packages — NO verified finished video batch yet**
  (issues #46/#47). First batch: `BANNON_rigged.glb`, `VIPER.glb`,
  `KOBRA.glb`, `AARON_RUBEN.glb`. Weak models out until fixed: CIPHER, CAIN
  ELIAS, CODY, ECHO, STATIC, STICK-UP, ONYX.

### Universal console / emulators
- **R1 (A1): HTTPS → threads → 100% speed.** OCI security-list rule for port
  8443 is the last step; cert issued, nginx TLS live locally. PARKED at Mars's
  direction (needs his Oracle sign-in + Authenticator — main chat owns).
  Once open: verify https, flip `EJS_threads` true, re-measure every playable
  game (bar: 100%). Port 443 is not an alternative (ttyd owns it).
- **R2: Tekken 6 (PSP)** playable only after R1 (PPSSPP needs threaded mode;
  856 MB `.iso` already on the server).
- **R3: KoC2 English version.** Main text 4,018/4,021 translated; move-name
  table found (3,022 entries, ~1,000 left); then wrestler data, patched build
  + boot test with a sourced PS2 BIOS (Mars: source the BIOS, don't dump his
  own PS2). Patch pipeline proven (western-heart `muse/koc2` @ `9d84de38`).
  Note: kactusken v0.2 is in WH #1814 (open).
- **R4: Toukon Retsuden TR1 English** — build from scratch (no patch exists
  anywhere); lane started 2026-11-19, still running; WH #1783 open.
- **R5: Plus V3 phone check** — pressing Start past the title screen + minor
  intro graphics glitches on parallel_n64 (unverified on a phone, not broken).
- **R6: Revenge Unlocked, VPW2 Freem, VPW64 never reached the ring** — retest
  after threads; if they still stall, it's an input problem, not just speed.
- **R7: Fire Pro (GBA)** — file still needs adding.
- **R8: Giant Gram 2000 (Dreamcast)** — needs a Dreamcast core sourced from
  elsewhere (none in EmulatorJS 4.2.3) plus its v1.0 English patch applied.
- **R9: streaming install + pairing** needs Mars at his PC (guide live at
  `guides/streaming.html`; PC off, no Tailscale, no live tunnel). Blocked on Mars.
- **R10: GPU VM host spending question** (RunPod/Vast.ai ~$0.35–0.50/hr) — only
  after Mars answers; Oracle A10 quota still 0.
- **R11: more catalog games** available to add the same way: AJPW64 (Beta 3),
  PRIDE Never Die, VPW Salvo, ECW mods, rest of `n64patchedwrestlingroms`.
- **R12: chimera-emulator-hub** — 32 game links still point at private GitHub
  Pages URLs that 404; repoint at the console once its repo home is decided
  (branch + PR).
- **R13: phone layout/touch verification** — all arcade verification so far is
  desktop browser viewport; Mars's phone is the live check. Blocked on Mars.
- **R14: arcade branch merge** (`muse/wrestling-arcade`) needs Mars's visual
  confirmation before merging to main. Blocked on Mars.

### Hunts / decodes / datasets
- **R23: KoC2 MVS decode — 0/955 KoC2 moves linked** to clips (data exists,
  16,660 files; no public format doc). Route: disassemble the ELF MotionBase
  loader or known-plaintext; file 01999's move-group table is the link. Plus
  file 02010 binary wrestler-parameter/moveset record layout (32-byte records,
  `04 04 05 05` family, ~208 occurrences) still open RE.
- **R25: VPW2 moveset/params bit-packed parser doesn't exist**; VPW2 body-part
  selection table; 734 move anims unlabeled in VPWStudio DB; Sng→MIDI needs
  Windows N64MidiTool; `.tbl` sound blobs undecoded.
- **R35: other JP games researched but not pulled:** Wrestle Kingdom, Toukon
  Retsuden, All Star Pro Wrestling, Rumble Roses, Fire Pro series. Fire Pro
  decompile re-pull (95 files) + cross-check against `Cpu_Fight.cs`,
  `Dialog_CpuLogic.cs`, `AIOpt_*`. `unity_extract.py` restore NOT done.
  (Overlaps round-2 WS2's WK1/WK2 extraction lead — full-pull lane's job.)
- **R36: KoC2 binaries (~2.7 GB) home TBD** (git-lfs, a release, or the Oracle
  VM). VPW2 ROM → TeraBox? is Mars's call.
- **R37: Steam-gated downloads + purchase decisions — PARTLY SUPERSEDED.**
  2K26 is in hand via FitGirl/DODI (unpack program) — the Steam download is
  moot for it. Still open: newer Wrestling Empire (1620340), Fire Pro
  (564230) — need Oracle VM downloads + Mars's Steam login. Do NOT buy
  2K25/2K26 on Steam per the sourcing-rule correction.
- **W14/R27: mocap dataset downloads NOT run** — `fetch_datasets.sh 100style
  cmu` (2.6 GB total: 100STYLE 1.47 GB + CMU BVH ~1.1 GB). Best on the Oracle
  VM, then ingest into the repo. Disk-gated (workspace over quota; VM ~25G
  free). Ready-to-run pickup with exact commands in the mocapkit doc.
- **W17/W18: GPU lane (WHAM/GVHMR) + Motion2MixamoRig** — blocked on a GPU
  (none exists); study-only. Not actionable now.
- **WH (arcade group): 7 western-heart PRs feed the arcade** (#1814 KoC2 raw,
  #1770 KoC2 teardown, #1783 Toukon, #1798 No Mercy, #1817 WMXIX, #1818 TNA,
  #1772/#1773/#1775/#1777/#1778 WMXIX/YANM) — all OPEN, awaiting merge/review.
  Per WH HANDOFF §6, reviews of #1817/#1818/#1820/#1814 are Mars's call.
  Whether the merge sweep covers western-heart PRs is NOT stated — parent to
  confirm with the Bannon side / main chat.

### Mocap kit (remaining)
- **W15: KinemIQ bulk pull (285 clips)** — needs a live browser (click-through
  export flow). Parent to arrange a browser task.
- **W16: video_to_clip real-video test** — in progress by this lane (§3b).
- **R27 (rest): CLIFF UNVERIFIED** (repo + LICENSE 404); **4D-Humans/ROMP
  licences SEARCH-VERIFIED only** (GitHub API metadata; no LICENSE file at
  either repo root). Both SMPL-gated and study-only regardless.
- **W19/R—: portrait busts for no-GLB characters — RESOLVED by the renders
  lane** (209/209 portraits + headshots, PR #359 open). The loadorder doc
  predates the renders.

### Reclassified to Bannon-side (not arcade work)
CreationSuite in-ring application (R—/W3 — engine consumer, customization
engine lane); GameClient serving + in-browser visual check (W4/W5 — the React
app is the Bannon game client); variants V4 gate / landing frames / freeze
hook / match-end screen (W8–W11, R26 — engine proof harness); dive/submission
clip gaps (R16/R17 — 2K26 decode program); 100 moves with no clip file (R18 —
physics lane); decode 4,779 clips (R21 — Bannon decode program); paired moves
+ engine attack timing (R22 — engine); retarget follow-ups (R29 — engine);
Pantera/Yukihyō integration (R30 — game content); STICK-UP v2 follow-ups
(R32 — rig/character work); El Toro hometown (R33 — canon, Mars's call).

## 5. Bannon-side items for relay

Full detail in the two summaries (web-upgrade §(b): 134 items; bannon-root
§(b): 80 items). Headlines, cross-checked against current state:

**Top priorities (per the docs + current state):**
- **B33: phone speed — NEW TOP PRIORITY.** Live census 617,185 tris / 77
  skinned meshes vs ~150k phone budget. Sources: 2K26 ring kit 323k tris,
  2K Raw arena 233k + 23 skinned pieces, crowd 198k. Needs meshopt + LODs,
  arena skinned pieces baked static, crowd as impostors/instancing, texture
  compression. (Claude's #357: "617k tris is the new top priority.")
- **B1: every model on the 2K26 skeleton** (universal rig order — Mars
  2026-11-22 ~11:31). Non-2K (~150) still to fit; 2K-sourced GLBs done (171
  upright on the template).
- **B2: re-conversion wave (16-influence weights)** — only Cody/Punk/AJ/Flair
  done; owed for every other 2K GLB.
- **Decode 4,779 remaining 2K26 clips** (selection-all-verified.json: 932
  verified moves, 4,829 clips in 26 banks; 97 landed). Run pull-animit on the VM.
- **B8: euphoria-style active ragdoll** on top of the 2K26 base layer.
- **B39: removable attire mid-match** (Toxin's jacket; Sting's fringe jacket).
- **B31/B32: real 2K26 crowd as default** + crowd/barricade/steps placement
  from the 2K26 arena profile (crowd still too close per #357).
- **B47–B51: UE5 Phase 0 compile** — nothing has ever been compiled; needs the
  owner (PC/Mac with UE 5.8, or a cloud GPU VM). First real UE compile is the
  shared next proof for ALL UE work.

**Blocked on Mars / owner decisions:**
- Exertion Lane D (Phases 5+6, ground/subs + pins) — entirely unimplemented,
  blocked on Mars's explicit go-ahead after execution-risk notices. Regression
  lane's harness reproduction likewise blocked on a go-ahead that "has NOT
  arrived." Shot-caller + move-review lanes stopped (B76).
- PR #78 STICK-UP HQ model — stays or reverted (merged 2026-11-19 despite
  do-not-merge exclusion; lanes do not re-litigate).
- Merge order for the open queue (#116–#148; #140 stacks on #120).
- Canon decisions (B72): 18 canon-name candidates are PROPOSALS ONLY; 53 move
  renames pending; `canon_name` null until he approves.
- CI/billing block (B64): fix the payment method / raise the Actions spending
  limit, OR flip the repo public (his 2026-11-21 decision — agents can't do it).
- 8443 rule (A1 above) + Oracle sign-in (main chat owns).
- GPU VM spending (A10 above); TeraBox for VPW2 ROM (R36); 2K download order.

**Stale items in the docs (do NOT relay as open):** #309/#310/#311 conflicts
(all merged); web-upgrade PRs #150–#162/#131/#135/#154/#155/#177/#200 (all
merged in the #220 batch); #218/#221/#222/#224/#226/#231/#239 (all merged);
#95/#96 (merged 2026-11-19); the redeploy lane's "stale 6eec7cde engine"
(v3 deployed Nov 22); HANDOFF.md's "main tip e3f2d4b" header; the live deploy
being a "local-only VM merge of #150–153" (superseded by the v3 deploy).

**Western-heart game items (main-chat relay):** scramble fix (102 files, 0
landed); Pantera throw regression + owner's throw-range call; Demonio fix (20
Devil inputs unwired + 18 displaced-key records + GLB inventory); Pantera T7
clips 458/643 remaining; Wave 2 portrait gate (CI fails on placeholder cards);
WH-100 gaps (F1–F5, F7–F9, F11, F12 partial; C1–C5; L1–L2; T1–T3; rig audit
165 GLBs unaudited); Cape Jones show-animation next steps (4) + owner
decisions (2); T5/T7/T8/TTT2 extraction blocker; 0x64 joint frame + bake
pipeline + 0x8000 gap; 13 conflicted + 6 failing WH PRs (state as of Nov 3 —
re-verify). Full detail in
[western-heart-summary.md](sandbox://workspace/claude-handoff-pickup/western-heart-summary.md).

## 6. Blockers

- **Disk quota:** workspace ~148G logical, past the ~143G quota. Small writes
  still land (9 MB model, 1.7 MB video OK), but big downloads fail
  unpredictably. The 2.6 GB mocap datasets + any bf01 re-extract are gated
  behind the disk cleanup / VM expansion.
- **DB pool timeouts:** subagent spawn + `subagent.list` fail intermittently
  ("pool timed out while waiting for an open connection"). The western-heart
  slice spawn failed 3× — I read those 9 files myself instead. Both running
  children eventually completed.
- **Exec session metadata timeouts:** several `exec` calls failed with
  "timed out after 15s registering session metadata" (the command usually ran
  anyway — verified by checking outputs before retrying).
- **apt lock:** another lane held the dpkg lock (PID 5910) during my run —
  worked around by extracting libGLESv2 from the Ubuntu archive .deb directly.
- **Footage sources:** Wikimedia 429 (shared egress IP), Pexels connection cut,
  GTV bucket AccessDenied — Mixkit + archive.org work from this VM.
- **KinemIQ:** needs a live browser (parent to arrange).
