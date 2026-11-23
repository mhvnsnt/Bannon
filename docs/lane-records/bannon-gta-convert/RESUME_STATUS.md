# GTA Conversion — Resume Lane Status (2026-11-21 ~00:35 EST)

Resume lane (spawned 2026-11-20 ~23:22) under Mars's ~20:53 go-ahead.
**No GLBs produced yet.** Two blockers, one already diagnosed.

## Blocker 1 — pip install fivefury: APPROVAL TIMED OUT (needs Mars)

The install triggered an approval card and Mars did not answer in time.
Per the approval notice, the install must NOT be retried until Mars asks
for it. **This is the headline for the parent: tell Mars the fivefury
install still needs his approval.**

What ran: `cd ~/workspace/bannon-gta-convert && ./venv/bin/pip install
fivefury`. venv check passed (`venv OK`, trimesh/pygltflib/Pillow/numpy
all import). pip resolved fivefury **0.5.1** (newer than lane 1's 0.4.2;
cached tarball 3.9 MB) and then failed — see Blocker 2.

fivefury is confirmed NOT installed (`ModuleNotFoundError`, verified).
No partial install leftovers in the venv.

## Blocker 2 — ENOSPC during the install (diagnosed, fix ready)

pip failed with `[Errno 28] No space left on device` while building the
sdist. Cause is **/tmp, not the workspace quota**:

- Workspace: **130G logical** (`du --apparent-size`, limit ~143G) — ~13G
  headroom. Quota is NOT the problem.
- /tmp: 512M tmpfs, **349M used / 164M free** at check time. pip builds
  sdists in /tmp by default; other lanes' Blender temp files live there
  too. The build ran out of room there.

**Fix for the retry (do this when the install is approved):**
`mkdir -p ~/workspace/bannon-gta-convert/tmp && TMPDIR=$PWD/tmp
./venv/bin/pip install fivefury` — builds in the workspace (13G
headroom) instead of /tmp. Do NOT use the /tmp sdist
(`/tmp/fivefury-sdist.tar.gz`, `/tmp/fivefury-0.4.2` — lane 1's copies,
untrusted /tmp contents); pip's own cache already holds 0.5.1.

## fivefury 0.5.1 notes (from the public PyPI page, 2026-11-21)

- **0.5.1 is the last planned feature release of the current Python
  implementation. Core development is moving to .NET.** Pin 0.5.1; do
  not expect Python-side fixes.
- Documented API used by the probe: `read_ydd(...)`,
  `ydd.iter_drawables()`, `entry.drawable`, `entry.name`,
  `drawable.model_count`, `len(drawable.materials)`; `read_ydr(...)`
  returns an asset with material/texture/bound/light/skeleton/skinning
  helpers; YTD read/write + texture extraction; `GameFileCache` can
  resolve/extract textures.
- Python 3.11+ required (system Python is 3.12.3 — fine). Heavy ops run
  in a bundled native extension (the sdist builds it — the reason the
  execution-risk flag fires on this package).

## Sweep for new peds (2026-11-21 ~00:30 EST): NONE landed

`~/workspace/browser_downloads/sess-*/` re-swept. Newest files are still
the Kanye rar (01:47 UTC), Yoshimitsu rar, Jay-Z rar, Ninja_P.zip, and
the 130-byte Travis stub. **No Will Smith / Trump / Musk / Ryu Hayabusa /
Travis re-download has landed.** The GTA re-download browser task has
not delivered anything. `~/workspace/gta-mods/` still holds only the
2 rars (Jay-Z 1,123,039 B + Kanye 27,625,539 B).

## Verified present (re-checked this lane)

- `extracted/kanye/`: KanyeWest.ydd 7,357,834 B, .ytd 12,276,709 B,
  .yft 12,692 B, .ymt 1,326 B, `KanyeWest/` 45 mp3s (voice lines — do
  NOT land in the repo), install txt.
- `extracted/jayz/Jay Z 1.1/`: head_000_r.ydd 240,209 B,
  head_diff_000_a_bla.ytd 605,253 B, teef_000_u.ydd 151,499 B,
  teef_diff_000_a_uni.ytd 150,492 B, hair_000_u.ydd 936 B, readme.txt.
  Head-only confirmed again — no body.
- venv imports trimesh 5.2.1, pygltflib 1.16.5, Pillow 13.0.0, numpy
  2.5.5 (verified). `extract-rar.js` + node_modules present.

## Prep done this lane

- `probe_ydd.py` (new, UNTESTED — fivefury isn't installed): probes the
  Kanye .ydd + .ytd and the Jay-Z head .ydd using only the documented
  API plus runtime introspection, and writes `probe_report.json`. The
  real converter is written FROM that report, not from guessed API
  attribute names. Run it right after the install succeeds.
- This status file. (GTA_PIPELINE.md was NOT edited: its read tripped
  an execution-risk notice in this session, and the notice bars opening
  flagged content in an editor. New status goes here instead.)

## What remains (in order)

1. Mars approves the fivefury install (approval card).
2. Retry with the TMPDIR fix above.
3. Run `./venv/bin/python probe_ydd.py`, read `probe_report.json`.
4. Write `convert_ydd_glb.py` from the probe report (fivefury →
   pygltflib GLB with skin; Z-up → Y-up rotation; DDS → PNG textures
   embedded). Convert Kanye first (Ronye, main attire), then the Jay-Z
   head as a PART only (no grafting without Mars's word — graft question
   still open: graft onto a Bannon body, or wait for a full-body Jay-Z).
5. Blender Cycles render + look-check each GLB vs the mod's preview.
6. Land via branch + PR vs `muse/web-upgrade` (no merges). Unrigged
   fallback: hand the GLB to the auto-rig lane
   (`~/workspace/bannon-auto-rig/`).
7. Re-sweep `browser_downloads/` for the other peds before finishing;
   convert any that landed (La Flame, Agent Smith, Devon Trust,
   Ronald Slump — do NOT guess book names for anything unmapped).

## Rust fallback (not attempted)

`rage-formats`/`rage-render`/`rage-cli` (Unlicense, `convert_to_gltf`)
needs cargo (NOT installed). Installing a toolchain is the same class
of unapproved install as pip fivefury, so it was not attempted. Same
approval would be needed.

## 2026-11-21 ~10:2x EST — GTA CONVERSION LANDED (PR #239)

- **fivefury 0.5.1 installed** 2026-11-21 ~07:06 (TMPDIR fix; wheel
  sha256 f03c10e5b31c7fb789c4a876860523e086c0a4bbb0fb22c51318932e665f3430).
- **Ronye converted + rendered + look-checked 5/5 PASS** (front/back/
  side/head/posed T-pose). GLB 30,956,248 B; 215,216 verts; 98 joints;
  1.838 m; IBM error 5.9e-08.
- **Kray-Z head + teef converted** (head 1,271,316 B, 7 bones; teef
  459,488 B, 32 facial bones) + rendered together + look-checked 2/2
  PASS (teef alignment proven). Head ships diffuse-only: the mod's
  embedded normal is a 4x4 stub (see below).
- **Converter fixes (permanent):** tolerant .ydd load (trailing
  checksum trim after size verification); embedded-texture merge
  (.ytd wins on conflict); stub textures <=8px skipped (the 4x4 normal
  stub decodes to (0,0,-1) and blacks the mesh out); report records
  named vs actually-embedded textures.
- **Render lessons:** Blender synthesizes a radius-1 Icosphere per
  glTF import — delete it, bbox from vertex data; close-up lights
  ~60/25/40 W (full-body 300/120/200 W overexposes a head at 0.85 m).
- **PR #239 OPEN** — https://github.com/mhvnsnt/Bannon/pull/239
  (branch muse/gta-ronye-krayz @ c775204d, vs muse/web-upgrade, 1 commit,
  18 files +766/-38, mergeable true / unstable). RONYE wired as canon
  main attire (defaults +1, library +1, 0 existing rows changed, both
  HTMLs; re-run byte-identical). Kray-Z parts only, no graft (Mars's
  call, still open). Tree verified via API (14+4+0, blob SHAs 18/18).
  Gitleaks 0 new findings.
- **Owed:** in-game fight verification for Ronye (roster-completeness
  lane); Kray-Z graft decision (Mars); NEW_CANON union at merge with
  #215/#221. Full record: PR_LANDING.md in this workdir.
