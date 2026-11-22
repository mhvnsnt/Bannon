# VM sweep C1 evidence — 2026-11-21

Landed by VM sweep Lane C1 (round 3) from Oracle VM dirs before deletion.
All files below were verified NOT on origin (blob-level promisor check) before landing.

- `gamefeel/` — game-feel gate + diag playtest reports and frames from `/home/ubuntu/gamefeel/dist/playtest/` (Nov 20 runs).
- `playtest-ropefix/logs/` — rope/rapier probe logs + JSONs from `/home/ubuntu/bannon-playtest/` (gore-ropefix verification runs).
- `playtest-hosting/` — hosting playtest screenshots (PNG) + run JSONs from `/home/ubuntu/bannon-playtest/dist/playtest/` (9 runs, Nov 20).
- `tools/harness/probe_*.cjs` (repo root `tools/harness/`) — the 8 rope/rapier probe scripts from `/home/ubuntu/bannon-playtest/tools/harness/`.
- `docs/handoff/web-upgrade-easymoves.md` (repo root `docs/handoff/`) — easy-moves v2 handoff from `/home/ubuntu/bannon-easymoves/`.

NOT landed (intentional):
- 23 `.webm` Playwright video captures from the hosting playtest runs (~326 MB) — same runs as the PNGs/JSONs above; regenerable by re-running the harness. Deleted with the VM dir.
- `package.json` / `package-lock.json` scaffolding from the VM workdirs (trivial, regenerable).
- `node_modules/`, `dist/` build output, `__pycache__` bytecode (deleted, regenerable).
