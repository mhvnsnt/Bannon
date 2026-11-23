# Converter fix fold-in — progress log

## 2026-11-21 ~00:55 UTC — investigation
- Read CONVERTER_FIX_REPORT.md (crowd-arena lane, 2026-11-21 ~00:57 UTC).
- FINDING: the "fixed copy" at ~/workspace/bannon-real-crowd-arena/tools/mcd.py does
  NOT contain the fix. Proven by probe: C_00.mcd parses only model 0's indices
  (4572); models 1-11 get indices=None. The file was overwritten at 00:43 UTC
  (after C_00_fixed.glb was produced at 00:26 UTC) with the old version —
  same sha256 (4723db8c) as all other copies. The section-aware parser exists
  ONLY as a specification + proof numbers in the report. I am re-implementing
  it from the spec and verifying against the report's numbers.
- Section-aware walk reproduced from the spec: all 12 C_00 index counts match
  the report exactly (4572/4665/2694/2046/1554/924/834/396/318/180/192/102);
  midx is the GLOBAL model index (0-11); final offset = chunk end exactly (79,368).
- Chad Gable baseline (OLD parser): 7 models, 1752/23694/1839/69498/3312/1752/24942
  — matches the report's regression numbers exactly. Gable: lod_count=4 but ALL
  7 models in ONE section (model_count=7); 761,580 trailing bytes ignored by
  both old and new parsers (loop ends when models are exhausted).
- Copy inventory (all byte-identical per file): mcd.py x6, mcd2glb.py x6,
  verify_gate.py x3, PIPELINE_GATE.md x2. tools/mcd2glb does NOT exist on
  muse/web-upgrade (API 404) — it lives only on unmerged PR #198's branch.
  My PR vs muse/web-upgrade will ADD the paths (overlap with #198 flagged).
- C_00.glb (pre-fix, 352,316 B): 12 meshes, only mesh 0 indexed — NEGATIVE
  CONTROL for the gate. C_00_fixed.glb (181,688 B): 2 meshes (LOD0 only),
  both indexed (4572/4665). C_00_LOD0.glb (172,192 B): 2 meshes, head
  unindexed (953 verts, %3=2) — also fails the new gate.

## 2026-11-21 ~01:05-01:20 EST — implementation + verification
- Re-implemented section-aware _parse_lods from the report spec (my workdir
  copy). C_00: all 12 models indexed, counts EXACTLY the report's
  (4572/4665/2694/2046/1554/924/834/396/318/180/192/102), max idx < verts
  for all 12, final offset = chunk end exactly (79,368). Gable: identical
  counts to old parser (1752/23694/1839/69498/3312/1752/24942).
- mcd2glb.py: --lod0 flag (per-file C0_* filter) + lod_error WARNING print.
- Full conversions: C_00 full 12 meshes all indexed (381,932 B, 6,159 tris);
  C_00 --lod0 BYTE-IDENTICAL to the lane's C_00_fixed.glb (cc37bc51...);
  Gable base+attire BYTE-IDENTICAL old-vs-new (2031886b...); Gable base-only
  BYTE-IDENTICAL (8143fdaa...). Character files provably unaffected.
- Gate A0 (check_indices) added to verify_gate.py + wired into gate_one and
  the props loop + docstring. PIPELINE_GATE.md updated (A0 row, step-1 row,
  negative-control proof). Fix report docs/CONVERTER_SECTION_LODS_FIX.md.
- Gate proof: C_00.glb (pre-fix) FAILS A0 on 11/12 meshes (10 soup + 1
  dropped); C_00_LOD0.glb FAILS (head soup); fixed C_00 (12/12), lane
  C_00_fixed.glb, Gable (19/19) all PASS. Regression: 31/31 render-fixed
  GLBs PASS A0. Fixtures: tools/mcd2glb/tests/ (C_00_prefixed.glb +
  C_00_fixed.glb + README.md).
- Fold-in: 7 of 9 mcd.py/mcd2glb.py copies FIXED (sha256 2b8d3b2b /
  35550df2): my workdir, bannon-2k26-models x3, crowd-arena, bolt-in
  reconvert-119, wave-2 (wave-2's converter already had the fixed hash
  when checked — the lane copied it from a synced location after my sync).
  verify_gate.py: canonical fixed (ecc1a8d6) in my workdir + bolt-in;
  wave-2 variant merged (dbb28cf4 = A0 + its BC7 change, verified + atomic
  rename). PIPELINE_GATE.md fixed (e3fb9ce8) in my workdir + bolt-in.
  STILL OLD (untouchable): joemashups-wireup payload + root copies (JBOY
  lane active, read-only per brief) and bannon-upgrade (shared clone —
  lands via this PR). Flag to parent: sync joemashups-wireup after JBOY
  finishes.

## 2026-11-21 ~01:25 EST — LANDED
- Gitleaks clean (0 findings). Base muse/web-upgrade @ 2bf2c80e (unchanged).
- PR #213: https://github.com/mhvnsnt/Bannon/pull/213
  branch muse/converter-section-lods @ 7c94600740, vs muse/web-upgrade,
  open + mergeable, 8 files, +1,645/−0, 0 deletions.
- Blob SHAs verified live: 8/8 match.
- Files: tools/mcd2glb/{mcd.py, mcd2glb.py, verify_gate.py},
  tools/mcd2glb/tests/{C_00_prefixed.glb, C_00_fixed.glb, README.md},
  docs/{PIPELINE_GATE.md, CONVERTER_SECTION_LODS_FIX.md}.
- OVERLAP flagged in PR body + fix report: tools/mcd2glb/ exists only on
  PR #198's branch; whoever merges second rebases keeping this PR's
  converter + gate files.
- STILL OWED (not mine to do): sync joemashups-wireup payload + root
  copies (old hashes) after the JBOY lane finishes there.
