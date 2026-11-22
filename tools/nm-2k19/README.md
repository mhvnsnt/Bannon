# tools/nm-2k19 — No Mercy + 2K19 + WMXIX pull-in tooling

Pulled by the pull-nm-2k19 lane (Phase 2, pull-in coordinator). Every file
here came from one of three repos — western-heart @
`9c3461db41ff00decc216391ef35fcd8c7e57280`, wwe-wrestler-models @
`2d655bd34e0a47368e1af98fda2c89d87131eb74`, wrestlemania-xix-mod @
`3680970e398ae55e6bfa0199e407b48d711b21b2` — except the `build_*.py`
scripts, which are this lane's own builders. Full provenance in
`docs/pullin-nm-2k19/PULL.md`.

## Layout

| Dir | What it is | Source |
|---|---|---|
| `wwe/` | 2K19 toolchain: PAC unpack (HSPC/SHDC/BPE/Oodle Kraken), YOBJ→glTF, YANM parser, catalog tool | western-heart `tools/wwe/` |
| `converters/` | CAW part converters: No Mercy parts, NM catalog builder, WMXIX YMG, generic CAW | western-heart `customization/tools/` |
| `no-mercy/` | CAW parser (`caw_parse.py`), anim/model extractors, AKI→Tekken3 converter + maps, LZSS | wwe-wrestler-models `tools/no-mercy/` + western-heart `teardown/wwf-no-mercy/` |
| `wmxix/` | Wrestler extractor, GameCube FST reader, Yuke's format lib, YOBJ v3 probe | wwe-wrestler-models `tools/wmxix/` |
| `wmxix-assembly/` | Wrestler assembler (v1+v2), bonemap builder, YDSP scanner, assembly docs | wrestlemania-xix-mod `tools/` + `docs/` |
| `wmxix-teardown/` | WMXIX teardown extractors (wrestlers, YANM, TPL textures, CAW catalog) | western-heart `teardown/wmxix/` |
| `yanm-research/` | YANM→Tekken3 converters, YOBJ decode core, YANM semantics | wrestlemania-xix-mod `teardown/wwe-wrestlemania-xix/tools/` |
| `build_caw_catalog.py` | Builds `assets/creation/nm-2k19-caw-parts.json` + slots + CNCT tables | this lane |
| `build_nm_manifest.py` | Builds `assets/moves/nm/clips-manifest.json` (5,787 clips) | this lane |
| `build_2k19_motion_manifest.py` | Builds `assets/moves/2k19/motion-manifest.json` (1,000 motions) | this lane |
| `build_nm_clip_pack.py` | FOLLOW-UP: packs the 5,787 .npy clips into `clips.pack` (flag-held) | this lane |
| `harness.cjs` | Node tests for both bricks (68 checks, all passing) | this lane |

## Known limits (do not re-discover)

- **YANM keyframe values are NOT decoded.** `wwe/yanm.py` reads structure
  (bones, channels, frame counts) and exposes raw keyframe blobs. The
  value decode is the owed reverse-engineering step — see
  `wwe/YOBJ-YANM.md` for the build plan. Every 2K19 motion in
  `assets/moves/2k19/motion-manifest.json` reports
  `yanm-keyframes-pending` until that lands.
- **CNPC has no parser.** The 2K19 CNPC files (24,016 B each) are binary
  part-parameter tables; only the CNCT texture-slot tables are parsed
  (`assets/creation/2k19-cnct-slots.json`). CNPC decode is owed.
- **YMG geometry is pending.** WMXIX CAW parts in YOBJ form need
  `converters/convert_wmxix_ymg.py` run against the ISO-side files;
  the 2,690-part catalog marks each part's geometry status honestly.
- **YOBJ GLBs carry 8 influences/vertex** (JOINTS_0 + JOINTS_1). Skin
  repairs must process BOTH sets (Brodie Lee pants tears, wave 3i).
- **NM .npy clips are int16, shape (nframes, 26, 3).** Verify with
  `numpy.load(..., allow_pickle=False)` only — never unpickle a .npy.
