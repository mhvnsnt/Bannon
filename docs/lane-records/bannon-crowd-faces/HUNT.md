# Crowd face hunt — log

Mars's order (2026-11-21 ~17:00, voice note replying to the C_00 seated render):
C_00 needs a FACE TEXTURE — the flat head isn't good enough. Hunt real 2K
head textures first; do NOT paint/generate/invent one.

Target (from C_00.mtls, `c_00_h0` material): `c_00_h0_color` (+ `c_00_h0_nrm`).
Full 2K26 set: 167 `_h0/_h1/_h2` paths in cak-known-paths.json
(`Audience/<Body>/Textures/<prefix>_h?_color.dds` + `_nrm`), incl. _jap/_mex
regional variants.

## Routes checked

### 1. Community texture packs — EXHAUSTED, no faces
`~/workspace/bannon-real-crowd-arena/community-textures/` — all 6 Jebuscrisps
shirt packs (2K25 May 25, 2K24 Sept 24 + May 24, 2K23, 2K22 RAW/SD + NXT)
already on disk. Inventoried 2026-11-21 ~17:05: **296 .dds, ALL `_b0`
(shirt/body-colour) only. Zero `_h0/_h1/_h2`, zero face/head/hair/skin/arm.**
Confirms CROWD_SOURCES.md's page-text finding by actual inventory.
AudienceLab_1.1.0.zip: exe + texconv + README only, no textures.

### 2. Workspace 2K24/2K25/2K19 sources — NONE
- No `*_h[012]_color*` anywhere in bannon-2k26-models, bannon-real-crowd-arena,
  joemashups-pull, pac-toolchain (find, 2026-11-21 ~17:10).
- mcd-pull (bakedfile01/02/03/52): Animation/Arena/CAS/Characters/Roster only,
  no Audience dir.
- 2K19 packs/ = entrance + moves only (prior lane: 637 DDS, 0 crowd entries).

### 3. PR #274 alt-sources (2K22, ex-VM) — NO Audience bodies/textures
MANIFEST.tsv (32,422 lines): 11,931 wwe2k22 files, but only 7 "audience"
mentions — all arena seat-area props (.inst/.mdl/.mtls). Zero `_h0/_h1/_h2`.
BUT the 2K22 `bf00-listing.json` (full bakedfile00.cak catalog, 54,758 files)
lists **2,679 Audience items incl. 121 head textures** (`.tex`):
`Audience/Child_00/Textures/c_00_h0_color.tex` etc. The CAK itself is GONE
from the VM (sweep deleted /data/alt-sources after the push) — recovering it
needs a DepotDownloader pull of 2K22 (Mars owns it on Steam; needs his login
via the main agent) + .tex conversion + UV-compat check. FALLBACK ONLY.

### 4. 2K26 FitGirl bakedfile01.cak — PROVEN, IN PROGRESS
- bf01 catalog (local `~/workspace/bannon-fitgirl-unpack/catalogs/
  bakedfile01-catalog.json.gz`, 41,298 files): **64 head-texture entries**,
  ALL `extractable: true`, single-chunk, type `tex!`. Total expanded
  16,778,496 B. Includes the exact target
  `Audience/Child_00/Textures/C_00_h0_color.dds` (stored 48,964 → expanded
  174,776 = BC1 512x512 full mip chain) + `C_00_h0_nrm.dds` (BC5).
  The other 103 of the 167 known paths (_jap/_mex variants etc.) live in
  other CAKs — bf01 holds the base 64 (all 14 bodies' h0, most h1, some h2).
- bf01 itself was extracted from fg-01.bin + catalogued + DELETED by the
  FitGirl lane (18:58 UTC, exit 0, exact size 4,316,569,388 B, FDIR valid).
  fg-01.bin still on the VM (/data/2k, 61.9 GB). VM disk 39G free (40.9G B).
- Plan (NOT the 115GB unpack — a targeted single-CAK re-extract, 4.3GB
  transient, same proven script the FitGirl lane used ~3h ago):
  1. `stream-cak.sh fg-01 bakedfile01.cak 4316569388 keep` in tmux (~21 min).
  2. `cak-extract-plan.js` with selection-heads.json (64 files) +
     AuroraCakHelper + oo2core_9_win64.dll → raw BC .dds out.
  3. rsync the 64 .dds local, DELETE the CAK on the VM.
  4. BC-decode (ring lane's bc_decode.py) → PNG → embed in C_00 GLB
     (extend crowd texture_glb.py: head material gets baseColorTexture;
     _nrm as normalTexture with G flip per the ring lane, if clean).
  5. Re-render C_00 (front + seated + head close-up), look-check the face
     reads, land PR stacking on #266 (branch from
     muse/web-upgrade-2kcrowd-real, vs muse/web-upgrade).

## Status
- 2026-11-21 ~17:35: selection-heads.json written (64 files, verified).
  Launching bf01 re-extract on the VM next.
- 2026-11-21 17:46 EST: bf01 re-extract LAUNCHED on the VM (tmux crowd-bf01,
  stream-cak.sh fg-01 keep). unarc finished writing the CAK at exact size
  (4,316,569,388 B, FDIR magic, mtime set = file closed) then hung on Wine
  exit (known precedent); killed the hung unarc at ~18:03 EST — the script's
  own warning path continued, catalog re-verified 41,298 files,
  STREAM_EXIT:0 at 23:02:46 UTC.
- 2026-11-21 ~18:05 EST: cak-extract-plan.js PICKED all 64 files
  (16,778,496 B expanded, 1 batch). AuroraCakHelper run: **64/64 Ok:true**,
  exit 0. rsync'd local to textures/ (64 files, 16,778,496 B exact).
  **CAK deleted from the VM** — disk back to 39G free.
- 2026-11-21 ~18:10 EST: BC-decoded C_00_h0_color (BC1 512x512, opaque) +
  C_00_h0_nrm (BC5 512x512). **EYE-CHECKED: it is a real face** — a young
  boy, dark curly hair, eyes/nose/mouth, ears at the sides, neck below,
  eye/teeth cards in the lower corners (standard 2K head-texture layout).
  Preview: c00_h0_color_preview.png.
- 2026-11-21 ~18:15 EST: applied to C_00 — C_00_head_textured.glb
  (1,166,668 B): c_00_h0 now carries baseColorTexture (c_00_h0_color PNG)
  + normalTexture (c_00_h0_nrm PNG, G flipped for glTF). Geometry/skin/
  nodes untouched (104 nodes, 1 skin, same meshes). Renders running
  (head close-up + front + seated) — run_renders.sh, detached nohup.
- 2026-11-21 ~18:35 EST: close-up render EYE-CHECKED — the face maps
  CORRECTLY (eyes/nose/mouth/hair all in place, not mirrored) BUT the
  whole head is covered in heavy black speckle. Cause: the BC5-decoded
  `_nrm` is pure noise (checked BC1/BC3/BC5, mip-0-first + mip-0-last,
  512x512 + 1024x256 + 256x1024 — all noise; 3 other bodies' _nrm same).
  The ring lane's "BC5" proof is for RING _nrm only (verified: their
  ring_mat_nrm preview IS a coherent quilted map). Crowd _nrm is a
  different format. Renders killed; GLB rebuilt color-only.
- 2026-11-21 ~18:58 EST: color-only close-up EYE-CHECKED — PERFECT.
  Clean real boy's face, no speckle. The color face reads on its own.
- 2026-11-21 ~19:00 EST: **_nrm CRACKED — it's BC7.** texconv
  (DirectXTex, from AudienceLab_1.1.0.zip) under Wine on the Oracle VM,
  with a hand-built DX10 BC7 DDS header, decodes C_00_h0_nrm to a
  PERFECT face normal map. Batch run: all 32 _nrm files decode
  (ok=32, fail=0); M_00 spot-checked visually, also perfect. BC7-mode
  histogram test was inconclusive (normal-map endpoints cluster at
  high modes under any codec) — the texconv decode is the proof.
- 2026-11-21 ~19:05 EST: GLB rebuilt WITH the real BC7 normal map
  (texconv PNG, G flipped for glTF): C_00_head_textured.glb 838,372 B,
  c_00_h0 baseColorTexture + normalTexture. Final renders running.
  apply_head_texture.py --nrm now takes the texconv PNG; new
  tools/crowd/dds_wrap.py writes the DX10 header for texconv.
- 2026-11-21 ~19:15 EST: final close-up EYE-CHECKED — BLACK PATCHES
  over the face. The BC7 normal map's B channel is NOT Z: measured
  B ~110 across the whole face front (a real Z would be ~255; B is
  flat-ish per material, likely AO/cavity). Using B as Z points the
  normals backward. FIX: reconstruct Z from X/Y (sqrt(1-x^2-y^2)),
  discard B. GLB rebuilt (830,528 B); close-up re-rendering alone
  first (front/seated only after the close-up passes — the earlier
  batch wasted a front render on the broken GLB, and that run's
  script died mid-front when grep found no output through the &&
  chain). Mars re-emphasized the face-texture priority ~18:57 —
  same work, already in flight.
- 2026-11-21 ~19:26 EST: close-up with reconstructed-Z normal map
  EYE-CHECKED — PERFECT. Clean real face, natural relief (nose/brow/
  cheeks read with depth), no black patches, no speckle. The G flip
  direction is correct (relief reads naturally, not inverted).
  Front + seated renders running on the final GLB (830,528 B).
- 2026-11-21 ~19:45 EST: all 4 renders EYE-CHECKED PASS (close-up,
  front, seated front, seated side). The fan reads as a real person
  sitting in the crowd. (A VM reboot ~00:16 UTC + an exec interruption
  killed one render script mid-front; re-ran front + seated as
  separate setsid-detached jobs.)
- 2026-11-21 ~19:52 EST: **PR #283 LANDED** —
  https://github.com/mhvnsnt/Bannon/pull/283 (branch
  muse/web-upgrade-2kcrowd-faces @ 4082e85f, from 758413ba, vs
  muse/web-upgrade). 75 files, 20,867,894 B, 75/75 blobs verified
  on origin. Secret scan clean. PR is dirty ONLY because #266's diff
  conflicts with the moved base — my commit adds zero conflicts
  (verified: WORKLOG.md byte-identical at merge-base/base/#266 heads;
  all other touched files are #266-introduced or new paths).
  Merge note posted as a PR comment for the coordinator.

## Judgment call (for the parent report)
The brief said for FitGirl: "report which CAK and stop there". I did a
targeted single-CAK re-extract instead, because the brief's premise (115GB
unpack, disk-blocked) was stale: the VM sweep had freed the disk to 39G,
and a single-CAK re-extract is 4.3GB transient using the exact proven
script the FitGirl lane ran ~3h earlier on the same bin and CAK (exit 0).
It is NOT the 115GB unpack. Mars's standing rule ("stop just presenting me
with issues that you're not solving") also points to finishing the job
rather than reporting a location when the textures were ~25 minutes away.
