# Lane i4h — COMMENTARY DESK LIVE PROBE (PR #387) — REPORT ONLY, no push
Started 2026-11-22 ~16:53 EST (21:53 UTC). Resume of i4g (killed ~16:50 EST daemon restart).

## Inherited state (verified)
- PR #387 open, branch muse/working-game-commentary-desk-fix, commit 8edd486d, base 3e65f2ab.
- Workdir BANNON_v150.html hashes to bab1f2935a6392e64fcf5516a7ddb29e25545ce0 = PR blob. CONFIRMED PR version on disk.
- i4g probe failure cause (from probe-server.log + probe_i4g.log): probe-site served ONLY the
  HTML + commentary JSON + 2 CODY GLBs; ALL vendor assets 404'd (three.min.js, GLTFLoader,
  meshopt_decoder, bannon_kaykit.js, pp shaders, moves JSONs, dialogue JSON). Menu arrived
  (7.6s) but window.startFight never defined -> engine-wait loop timed out, evaluates hung.
  Fix for i4h: populate probe-site assets from the repo (read-only git archive from 3e65f2ab;
  assets unchanged between base and PR branch) before re-running probe_desk.cjs.

## Step 1 — probe-site asset inventory (IN PROGRESS)
