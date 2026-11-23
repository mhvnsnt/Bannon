# Community sources — Stream 1 (append + prove), 2K26 bolt-in

Mars's directive (2026-11-20 ~22:13): pull in fully already-decomped / recomped /
decrypted / extracted community work first; hand-decode only what truly has no
community equivalent, and say plainly what that is.

## Hand-decoding done by this stream: NONE

This stream appends existing bricks (PR #174) into the engine files and proves
them live in-game. No game data was decoded, decrypted, decompiled, or
hand-extracted by this stream. The bricks' embedded data was produced by the
2K26-everything-sweep lane (PR #174) from in-repo registries; that lane owns
the sourcing record for the underlying 2K26 catalog data.

## Community / open-source tools and work used by this stream

| Source | What it provided |
|---|---|
| PR #174 bricks (`mhvnsnt/Bannon`, branch `muse/2k26-everything-sweep` @ 45daad5f) — the sweep lane's already-built work | The 5 append-only bricks + `append_bricks.py` + `test_bricks.cjs`. Reused as-is, verified byte-identical by blob SHA; nothing re-derived. |
| Playwright (Microsoft, Apache-2.0) v1.65.1, `~/workspace/bannon-2k-wireup/harness/node_modules` | Headless-browser proof harness (already installed by the wireup lane; no new install). |
| Chromium 1255 (chromium-1255, `~/.cache/ms-playwright/`) | Full-Chrome browser binary for the proof shoot (headless shell crashed twice for prior lanes). |
| gitleaks 8.21.2 (GitHub, MIT) `~/workspace/bannon-build-queue/tools/gitleaks` | Pre-push secret scan (reused binary). |
| `node scripts/build_web.cjs` + `src/modules/editor.js` (in-repo, PR #185) | src/dist build contract + baseline-delta verification; no rebuild run (would delete dist-only work). |

## Provenance chain for the brick data (not decoded by this stream)

Per `tools/bricks-2k26/README.md` (PR #174), brick data is a compact embedded
copy of the 7 in-repo registries under `assets/`, built by the sweep lane's
`tools/2k26-everything-sweep/build_bricks.py` from decoded 2K26 CAK catalogs
(`.adefs`, `.jsfb`, HUD layouts). The sweep lane's sourcing record lives in
`docs/2K26-EVERYTHING-SWEEP.md` (PR #174) — this stream did not re-verify or
re-derive any of it.
