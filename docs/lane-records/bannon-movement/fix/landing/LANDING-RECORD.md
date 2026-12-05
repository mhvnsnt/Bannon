# Movement v1.0.11 landing record (Data API only, no git)

- PR: #303 — https://github.com/mhvnsnt/Bannon/pull/303
- Branch: muse/web-upgrade-movement @ fb4cad30, vs muse/web-upgrade
- Base: web-upgrade @ b740b8b4 (merge of #296 wave 3i, verified live 2026-11-22T04:25Z)
- Files: 2 modified, 0 added, 0 deleted (+2,736/−0)
  - BANNON_v150.html — blob 5304e712ca35b144035af49379137614d313882c
  - BANNON_v150.src.html — blob 375d601f2594c6aa26ed007538a4bcb581d12386
- Blob verification: 2/2 match on origin (git blob SHAs recomputed locally, compared against the branch tree)
- PR state: open, mergeable: true
- Brick: v1.0.11, injected via inject-brick.cjs into fresh origin fetches (base blobs verified by SHA before injection: 481b5333 / 99dbb096); 0 old bricks stripped (none in base), exactly once each, byte-identical, both end with </html>; node --check PASS on the extracted injected script.
- Secret scan: gitleaks on the brick file alone — 0 leaks. Full-file scan: 63 findings, all generic-api-key false positives on pre-existing engine content (brick module names + K26 show keys), all at lines before the injected brick region.
- Push: api_push.py (wave-3i copy) — blobs 2/2, tree d211171a, commit fb4cad30, PR created in the same run (no TypeError this time).
- PR body: landing/PR_BODY.md — includes the two-physics-futures note (PR #273 carries its own BANNON_MOVEMENT.js; coordinator reconciles at merge time) and the honest local-test caveat (load-blocked, VM 4/4 CLEAN is the evidence).
- NOT done (per the plan's checklist, parent already decided to land on VM evidence): after-capture + before/after table (PR_BODY_DRAFT.md table was [TO FILL]); web-upgrade-base browser smoke test (local machine OOM-crashes under render-lane load; the injected brick bytes are identical to the VM-verified brick).
