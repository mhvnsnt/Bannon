# GTA conversion — PR landing record

**PR #239 — https://github.com/mhvnsnt/Bannon/pull/239**
Branch `muse/gta-ronye-krayz` @ `c775204d8e19ffbb11b84f74ea0bb5ad7c10772d`
vs `muse/web-upgrade` @ `2bf2c80ef78430da48fb801d4ad70f38714be147`.
Open, mergeable: true, mergeable_state: unstable (the known systemic CI
pattern — same 8 failing checks as #203/#210/#211/#220; base commit
2bf2c80 also fails integrity, not caused by this PR). 1 commit,
18 files, +766/−38. NOT merged (Mars reviews first).

## What landed

- **Ronye (Kanye West) — full character, wired as main attire.**
  `assets/characters/ronye/ronye.glb` (30,956,248 B; 215,216 verts;
  99,837 tris; 58 meshes; 98 joints; 1.838 m) + README + GTA_PIPELINE.md
  + 5 renders. RONYE entry in model_sources.json (canon, The Dynasty,
  freeAgent); RONYE in NEW_CANON; generator emits his defaults +
  library rows in both HTMLs; canon backfill registers him.
- **Kray-Z (Jay-Z) — PARTS ONLY.** `assets/characters/kray_z/`
  head (1,271,316 B; 4,123 verts; 7 bones) + teef (459,488 B; 1,180
  verts; 32 facial bones) + README + 2 renders. No character entry, no
  graft — grafting is Mars's call, still open.
- **Converter:** `tools/gta/convert_ydd_glb.py` (fivefury 0.5.1).
- **Generator:** `tools/models/gen_model_wiring.py` = PR #221-head
  version (391d1a26) + RONYE in NEW_CANON + the brick-count fix
  (registration count computed from the JSON, not hardcoded 23/19).

## Verification evidence

- Renders 7/7 look-checked PASS: ronye front/back/side/head/posed
  (T-pose skinning proof) + kray_z head front/side (teef alignment
  proven — eyes in sockets).
- Structural: max |IBM x world - I| = 5.9e-08; no NaN; weights sum to 1.
- Wiring set-comparison vs base, both HTMLs: defaults +1 RONYE,
  library +1 RONYE, 0 existing rows changed, alts unchanged. Generator
  re-run byte-identical. Exactly one </html> per file.
- Tree verified via Git Data API: exactly 14 added + 4 changed +
  0 removed; blob SHAs 18/18 match local.
- Gitleaks: 0 new findings (81 pre-existing generic-api-key hits in the
  base HTMLs, also in untouched index.html).
- NO-SPARSE-COMMIT check: base tree 11,995 files -> new tree 12,009
  (+14, exactly the new files); diff HEAD~1 HEAD = exactly the 18 files.

## Fixes found during this lane (all permanent, in the converter)

1. Stub textures (<=8 px) skipped — the Jay-Z head's 4x4 normal stub
   decodes to (0,0,-1) and blacks the mesh out. Found by look-check:
   the first kray_z renders were a black silhouette (then a blank frame
   from the Icosphere issue below). Report records named vs embedded.
2. Blender synthesizes a radius-1 "Icosphere" mesh per glTF import —
   delete after import, compute bboxes from vertex data. (First
   kray_z render was a blank grey frame: camera inside the icosphere.)
3. Close-up light energies: full-body 300/120/200 W overexposes a head
   at 0.85 m (skin rendered pale white); ~60/25/40 W is correct.
4. Generator brick count now data-driven (was hardcoded 23/19).

## Owed / open (not in this PR)

- In-game fight verification for Ronye (showing/fighting/playing) —
  owed to the roster-completeness lane per new-model complete wiring.
- Kray-Z graft — Mars's call, still open.
- Merge note: NEW_CANON must be the UNION when this merges with
  PR #215 / #221.
- Remaining GTA peds (Will Smith x5, Trump Pack, Musk, Travis
  re-download) are browser-only, queued until the machine quiets.

## Workdir

~/workspace/bannon-gta-convert/ — convert_ydd_glb.py (canonical copy;
the repo copy under tools/gta/ is identical), render_ronye.py,
render_krayz.py, probe*.py, out/ (GLBs, reports, renders),
bannon-pr/ (sparse clone on muse/gta-ronye-krayz @ c775204d).
