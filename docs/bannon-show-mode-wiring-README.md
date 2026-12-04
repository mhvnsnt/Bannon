# fixtures-bsmw — durable copy of the /tmp/bsmw marker-guard fixtures

`test_show_mode_wiring.cjs` section 4 checks the append-script markers
against REAL brick headers. The prior lane stored those headers under
`/tmp/bsmw`, which is ephemeral: the 2026-11-23 service restart wiped
them and the suite failed with ENOENT (fixture missing). This directory
is the durable copy; the test prefers `/tmp/bsmw` when present and falls
back here.

- MODES / MATCHTYPES / CREATION_EXT / ENTRANCE / CHAMPIONSHIPS: header
  line extracted verbatim from `bannon-show-mode-play/BANNON_v150.live.html`.
- TIER0: first line from
  `bannon-append-wire/verified/tools/bricks-2k26/BANNON_2K26_TIER0.html`.
- CREATION: no workspace copy of the brick file exists; the header is the
  em-dash marker from the patched `append_bricks_creation.py` table.
- ENTRANCE note: the live header has NO "v2" (verified fresh 2026-11-23,
  0 hits for "ENTRANCE v2" in the live build). The script's marker is the
  bare prefix `<!-- BANNON · 2K26 ENTRANCE`, a substring of both the live
  header and the repo brick's claimed "v2" first line.

To refresh /tmp/bsmw: `cp fixtures-bsmw/* /tmp/bsmw/` (mkdir first).
