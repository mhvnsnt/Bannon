# SYNTHESIS CORRECTIONS — authored at synthesis, applied by splice_playtest_all.py

These four edits are NEW at synthesis time: they belong to no lane. Each was
found by running the audit splice on the combined-proof engine and reading
what it left behind. Each is asserted exactly once before replacing, like
every other edit in the driver. They run right after the audit step, before
any lane.

## C14 — the audit C14 span deletion leaves a dangling return object

Audit C14 deletes `startEntrance` / `updateEntrance` (dead code, zero
callers). But the module's return object at the end of the same IIFE still
names them:

```js
  return {
    startEntrance,
    updateEntrance,
    triggerPyro
  };
```

A return object naming deleted functions throws `ReferenceError` at load —
the whole engine would not start. Verified in the audit-spliced combined
engine (`BANNON_v150.auditfix-combined.html`): the old return object occurs
exactly once, `startEntrance,` and `updateEntrance,` each occur exactly once
(as code, in that return object), and `triggerPyro` is still defined above
in the same module, so only it survives:

```js
  // SYNTHESIS C14-CORRECTION: startEntrance/updateEntrance were deleted by AUDIT C14 but left named in this return object, which threw ReferenceError at load. Only triggerPyro survives — it is still defined above in this module.
  return {
    triggerPyro
  };
```

Post-check in the driver: `startEntrance,` and `updateEntrance,` occur 0
times as code afterwards.

## V1 / V2 / V3 — the engine version literal is 'v160', everywhere else is v150

Decision (already made, not re-decided here): VERSION = 150 everywhere. The
file is `BANNON_v150.html`, the URL is v150, the owner calls it v150, the
merge job stamps from the filename. Audit B2's mechanism wins
(`bumpVersion()` is the single runtime authority) and lane F's E1–E3 static
edits + E4 stamp win. The only version conflict left is the
`BANNON_VERSION` literal `'v160'` — three occurrences, each asserted
exactly once in the audit-spliced combined engine before replacing:

- **V1** — `const BANNON_VERSION = (window.BANNON_VERSION = 'v160');`
  → `'v150'`. (Line ~30740 in the base engine.)
- **V2** — `  const _V = (window.BANNON_VERSION||'v160');` → `'v150'`.
  (Line ~34185 in the base engine.)
- **V3** — the console.log banner line containing `BANNON v160` (line 30865
  in the audit-spliced engine; the driver extracts the exact line by
  grepping for `BANNON v160` and asserts it occurs exactly once — it is
  not retyped, it contains a lightning emoji and middle dots) — replace
  only `v160` with `v150` inside that one line.

After V1–V3, `'v160'` occurs exactly 4 times in the final engine, all four
the `v160 BOOK CAST` / `v160 STABLES` / `v160 UNIRIG PIPELINE PASS` comment
lines (base lines ~16981–18219). Those are content-milestone labels, NOT
the engine version — left alone, and the driver asserts the count stays 4.

Pre-correction census in the audit-spliced combined engine: `v160` × 7
(4 comments + V1 + V2 + V3). Post-correction: × 4 (comments only).

## S5 — Lane F's final sweep tripped on the audit's own comment

The sweep as lane F wrote it forbids the bare prefix `v77 · WWE`
anywhere in the engine. In full order that prefix survives exactly
once at sweep time — inside audit B2-5's own comment
(`"v77 · WWE 2K26 CONTROLS …"` — the comment explaining the fix,
not a footer). The real footer WAS replaced by F E3 (x1). The first
driver run failed loudly here, exactly as designed; the diagnostic
run proved the only survivor was that comment line.

Fix (coordinator, 2026-11-23): the sweep now checks the FULL old
footer text — `v77 · WWE 2K26 CONTROLS · VISCERAL PRO WRESTLING` —
the text the player would see. The abbreviated quote in the audit
comment cannot trip it, and the full text is still forbidden
anywhere it would be visible. Same scoping in lane F's own A16
test check (`test_branding_hud_repo.cjs`), which now checks the
full footer instead of the bare prefix. The driver passes
end-to-end after this change and produces byte-identical output to
the diagnostic run (sha `fe5d1228…`), proving the change is
guard-only, not behaviour.

The diagnostic variant (`diag_splice_playtest_all.py`) that proved
this is NOT shipped — the resolution lives in the shipped driver
and the F test. Do not re-add it to the bucket.

## S6 — the base-sha guard pinned the workspace proof engine

The driver asserted the base engine's sha starts with the workspace
combined-proof prefix (`0b8a058b…`). The merge job rebuilds the
engine from the merged tree, so its sha differs — the driver would
have failed the job on the first step. Fix (coordinator): the sha
is now a WARNING only (still printed, with the workspace prefix
for reference). The real base gate is the marker pre-guards
(anim-live ×1, playability 6×1, performance 9 present, audit +
lanes absent) — the same marker-only pattern the fixes lane's repo
variants already use (a stale-base sha only warns there). A wrong
base still fails loudly, on the markers.

## Audit landing path — `tools/bricks-2k26/fixes/audit/`

The audit fixes land at `tools/bricks-2k26/fixes/audit/` (Bucket F,
land-everything sweep — same 17 files as the AUDIT bucket,
byte-identical), NOT at `tools/bricks-2k26/audit/`. The driver's
audit paths (`load_module` + `audit_dir`) follow the landing path.
The AUDIT bucket manifest was superseded by Bucket F; the workflow
references repo paths, so nothing else changes.

## Test fixes that make the merge job pass (coordinator, 2026-11-23)

All four tests exit non-zero on any failure, so under the workflow's
`set -e` a wrong expectation stops the job. Each was fixed to follow
the FILES, not the environment, and re-proven in both environments:

- **Playability C3/C5** (`test_playability_fixes.cjs`, both variants):
  asserted `registerStrikeClips` registers 0 (files absent in the
  workspace). Now the test counts the 8 strike-clip files through
  the same fetch stub the brick reads and expects registration to
  match exactly — 0 in the workspace, 8 in the merge job (after the
  workflow's check (a) proves the files). 111/111 in BOTH
  environments. (C5's count is `2 × (8 − present)` — the refusals
  array accumulates across the C3 call and the match-load hook's call.)
- **Lane C B11** (`test_skeleton_fix.cjs`): read the twin from the
  test's own directory (`BANNON_v150.skeleton.src.html`), which does
  not exist in the repo — it crashed the harness in the job. It now
  resolves the twin from the engine's own directory
  (`BANNON_v150.src.html` next to `BANNON_v150.html`, written
  byte-identical by the driver) and fails the check instead of
  crashing when absent. 74/74.
- **Lane F A16** (`test_branding_hud_repo.cjs`): see S5 above. 102/102.
- **Lane B K5** needed NO change: it duplicates the workflow's
  check (d) (same coverage) and passes exactly when (d) passes. The
  185/186 number is the PRE-port-pack workspace/synthesis state (77
  port-pack hashes missing from the tree); in the job, after (d),
  lane B is 186/186.
