# Wave 3i landing record (Data API only, no git)

PR: https://github.com/mhvnsnt/Bannon/pull/296 (open, mergeable=true)
Branch: muse/wave3i-nxt vs muse/web-upgrade
Base at branch creation: d9c00a1bb13e (head moved d19aa157 -> d9c00a1b during the push;
the wiring was regenerated on the new base — see below).
Head: 68df28ac4122f3135d0700e10dff9b61246f071b

## Commits (4, all via api_push.py, Data API only)
1. c1581ffa9c06 — MCD models (25 GLBs, 162.4 MB)
2. 867b0b90157b — 2K19 YOBJ models (6 GLBs, 63.0 MB)
3. 84e60ed991bb — posed renders (62), lane records (8), converter/tool fixes (8 files)
4. 68df28ac4122 — wiring: wave3i-index.json, roster-meta-wave3i.json,
   model_sources.json, BANNON_v150.html, BANNON_v150.src.html + PR #296

## Totals
114 files: 107 added, 7 modified, 0 deleted. ~290.6 MB.
Blob verification: 114/114 match on origin (0 missing, 0 mismatch) —
verify_blobs.py recomputes git blob SHAs from local files and compares
against the branch tree on origin.

## Wiring (generated, not hand-edited)
- merge_wave3i_models.py (tools/models/) built the model_sources.json
  update from wave3i-index.json + roster-meta-wave3i.json:
  86 -> 94 characters; 8 new (BRAY_WYATT 11, THE_FIEND 3, HUSKY_HARRIS 1,
  RYBACK 3, SKIP_SHEFFIELD 3, LUKE_HARPER 2, BRODIE_LEE 4, TREVOR_LEE 1),
  all status candidate, canon_name null; FINN_BALOR +1 (Demon '20, free
  slot entrance1), BIG_E +1 (2012, free slot ring2), defaults unchanged.
  Heights measured from the GLBs (bind pose); game/era labels derived per
  attire from the source path (by_<modder>_2K<yy>).
- gen_model_wiring.py (repo version) regenerated both engine files:
  8 new default rows, library 181 -> 211 rows, 7 new alt rows, brick
  44 new characters (39 candidates + 5 Numbered). All 8 generated
  sections node --check OK in both files. .src.html re-run byte-identical.
- Mallet prop: assets/models/2k26/fiend/fiend_mallet_default.glb (Cena
  towel precedent — character folder, NOT the index's fiend_mallet/ path;
  the index props entry was corrected). No model_sources entry, per the
  towel precedent; the THE_FIEND bio mentions it.

## Tool merges (nothing clobbered)
- mcd.py: local copy is a strict superset of origin (BONE-variant
  detection, R8 skin fallback, palette cap 512->2000) — pushed as-is.
- texture_glbs.py: DIVERGED — origin had wave-3a/3g content the local
  lacked. Merged: origin + wave-3b hair colors + TEXTURE_OVERRIDE
  (priest tops->vest, bray/fiend subhide/subdisp->body) + husky hair part
  + bottoms->tights + wrist_cs aliases + override lookup. Origin WORK
  kept. Verified: all local functional content present, no origin
  content lost; compiles.
- verify_gate_jboy.py: local is a strict superset (INTENTIONAL_REMOVED)
  — pushed as-is.
- render_posed.py -> tools/mcd2glb/ (derives from render_fixed.py there).
- repair_yobj_skin.py, drop_mesh.py -> tools/yobj2glb/.
- yobj_gate.py -> docs/lane-records/wave3i/ (wave-specific driver with
  hardcoded workdir paths, per the wave3c precedent; the reusable
  INTENTIONAL_REMOVED support is in verify_gate_jboy.py).
- gen_model_wiring.py: ONE-LINE FIX (wave 3i) — the alts skip check
  tested only entries[0], so appending a new alt to a character that
  already had one (Big E '12) was silently dropped. Now skips only when
  ALL entries are present; the merge branch dedupes by id + URL.

## Base moved mid-push (handled)
- The showcase merge (#291) landed on web-upgrade while batch 1 was
  uploading (d19aa157 -> d9c00a1b) and modified BANNON_v150.html. The
  change is a single pure insertion (+2,156 lines, 0 deletions: the perf
  bricks). The dist wiring was regenerated on the new base; the perf
  bricks are preserved and the 4 generated sections are byte-identical
  to the parse-checked fragments. model_sources.json was untouched by
  the move. Head re-checked before batch 4: still d9c00a1b.

## Secret scan
Gitleaks not installed on the VM — manual pattern scan over all PR text
content + strings scan over all GLBs/PNGs: 0 findings.

## Excluded (workdir-only, per the brief)
Diagnostic scripts (bind_render.py, posed_disp.py, posed_dump.py,
bind_dump.py, vg_check.py, posed_only.py, posed_hide.py) and
yobj-merged/*.glb.bak originals.
