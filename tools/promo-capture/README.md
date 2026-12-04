# promo-capture — HUD-off, deterministic capture for Bannon (tooling only)

Capture tooling only: it drives the live build in headless Chrome and reads engine globals. It does **not** edit
`BANNON_v150*.html` or any engine file (the engine is Claude's lane — coordinate through HANDOFF.md).
Owner focus 2026-11-27: models / animations / promo clips from the extracted 2K26 data. Output is PRIVATE.

- `vclock.js` — deterministic frame stepping: rAF / performance.now / Date.now virtualised after `__vclock.begin()`;
  `__vclock.step(ms)` advances exactly one engine frame (30 fps output even on a slow software renderer).
- `lib.mjs` — `launch`, `startMatch(p1Name, p2Name)` (the engine's own `window.MATCH_SETUP` + `startFight()` path),
  `hudOff` (hides every DOM element except the game canvas and its ancestors, including overlays added later),
  `begin` + `frame(shot)` (camera through the engine's documented verification hook `window.FREECAM` +
  `window.freecamTarget`: two-shot midpoint or one wrestler, dist/yaw/pitch per shot, target placed exactly each frame),
  and per-frame hiding of small foreground props (chair, tarp, crate) that block the lens — ring, ropes and crowd are kept.
- `capture.mjs <outDir> <P1> <P2> [frames]` — entrance follow + in-ring two-shots, JPEG frames per shot + `capture-log.json`.

Known limits (2026-11-27): the live build (bannon.pages.dev) carries 125 roster keys; 2K26 stock wrestlers (Cody Rhodes,
CM Punk, …) are not on it and `assets/models/2k26/*.glb` is not deployed there (URLs fall back to index.html), so 2K26
hero clips need those assets deployed or a local server (`BANNON_URL=http://127.0.0.1:PORT/`).
