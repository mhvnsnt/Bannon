# Handoff — Bannon web-game upgrade: HOSTING lane

Branch: `muse/web-upgrade-hosting` (off `muse/web-upgrade` @ `6eec7cde`).
Status: DEPLOYED + PLAY-TESTED (numbers below).

## The playable link

- **Primary: http://132.145.194.139/bannon/** — landing page, PLAY goes to the game.
- **Direct game: http://132.145.194.139/bannon/BANNON_v150.html**
- HTTPS (same game, arcade lane's Let's Encrypt site): https://132-145-194-139.nip.io:8443/bannon/ — the /bannon/ location IS installed there, but public 8443 is blocked at the OCI cloud security list as of 2026-11-19 (arcade lane's item; needs Mars's Oracle sign-in to add the ingress rule). Local 8443 smoke check passed.

## What is deployed

- Engine: `BANNON_v150.html` (the LIVE engine; `index.html` is stale v116 and is NOT served as the game). Engine sha256: `d50844dc6237791c...` (full hash in the deploy manifest).
- Deploy tree: `dist-bannon/` built by `tools/hosting/build_deploy_tree.py` — only what the engine fetches (refs re-derived by grepping the engine file + the data JSONs, not guessed).
- Served from `/var/www/bannon/` on `bannon-oracle-vm` (132.145.194.139), under the arcade nginx site as a PATH — no new port, no new server block. The arcade tree (`/var/www/arcade/`) was never touched.
- Deploy tree contents + size: **3,297 files, 3,427.5 MB** (manifest: `/var/www/bannon/manifest.json` on the VM. The local staging dir `dist-bannon/` was deleted after the deploy to free disk quota — it is fully reproducible via `python3 tools/hosting/build_deploy_tree.py`).
- Included: full `assets/moves/clips/` (1,414 JSONs) PLUS a generated `.json.jgz` (gzip) twin of every clip (1,414 files, 26.8 MB — see the probe-storm fix below); full `assets/mocap/` (206 files, 1.6 GB); KayKit crowd + arena dressing `assets/models/crowd/` (11 files) + `assets/models/arena_props/` (25 files) — loaded dynamically by `assets/js/bannon_kaykit.js`, found missing by the deployed boot probe (125× 404s until shipped); 15 jukebox audio tracks; `roster.json`, `src/data/model_sources.json`, `assets/moves/moveset_sources.json`, ring/vendor/dialogue/icons/js/tron dirs, character + model GLBs.
- Deliberately NOT deployed: `assets/models/env/` (303 MDickie roam-venue GLBs, 195.5 MB — free-roam only; `venues.json` IS deployed); `assets/moves/{fbx,datasets,urban-reign,def-jam,sheets,wmxix-*}`; `assets/{stages,customizer,fonts,data,creation,reference,voice_references,mdickie_extracted}/` — zero runtime refs from the engine for any of these.
- Referenced-but-absent (engine refs with no file in the repo — pre-existing gaps, not deploy gaps): `assets/BANNON_mocap_full_data.json`, `assets/audio/dbz.m4a` (15/16 jukebox tracks exist).

## nginx change

- Added `location /bannon/ { alias /var/www/bannon/; index index.html; }` to BOTH `/etc/nginx/sites-available/arcade` (port 80) and `/etc/nginx/sites-available/arcade-tls` (port 8443). Timestamped backups kept next to each file (`.bak-<ts>` and `.bak-fix-<ts>`). `nginx -t` passed; `systemctl reload nginx` (not restart).
- **try_files incident (2026-11-19 ~19:05):** the first install included `try_files $uri $uri/ =404` and passed `nginx -t`, but ALL `/bannon/` URLs 404'd while the arcade root stayed 200 — `try_files` resolves against `root`, not `alias`, so inside the alias location it looked under `/var/www/arcade/bannon/...`. Fix: removed the try_files line from both live site files (fresh backups taken) and reloaded — all smoke checks then 200 on port 80 and local 8443. `deploy.sh` and `nginx-bannon.conf` carry the corrected block (no try_files, with a NOTE explaining why).
- The location defines NO headers of its own, so it inherits the server-level COOP (`same-origin`) + COEP (`require-corp`). Verified safe for the game: same-origin assets are always allowed; three.js comes from jsDelivr (sends `Cross-Origin-Resource-Policy: cross-origin`); Rapier comes from esm.sh via dynamic `import()` (CORS mode, `Access-Control-Allow-Origin: *`). The ropes-built assertion below is the empirical proof.
- Fallback (not needed): any `add_header` inside the location drops the inherited headers for `/bannon/` only — the game uses no SharedArrayBuffer (Rapier compat is single-threaded).

## No React build exists — GameClient-serving gap (OPEN)

The root `package.json` is the `bannon-daemon` Express backend (8 server deps, no react/vite); `vite.config.ts` exists but vite/react are not installed; root `index.html` has no `main.tsx` reference. The `wwe2k-wireup` branch's `package.json` is identical. Per the task, no build system was invented: `BANNON_v150.html` is served directly with a minimal landing page (`tools/hosting/landing.html`). The React/TSX GameClient in `src/` has no build/serve entry in this repo — that is an open item for a follow-up lane. The engine↔parent protocol (`BANNON_HUD_BRIDGE`) IS verified working via the deployed iframe test page (`tools/hosting/iframe-test.html`, not linked from the landing page).

## Verification — phone-sized play test (390x844, touch, deployed URL)

Final run: **run 8, 56/56 PASS** (run 2026-11-19 on the Oracle VM, `~/bannon-playtest/dist/playtest/hosting_1795141975396/`, JSON + video pulled to the workspace — see the frames table). Run 6 was also 56/56; run 5 was 46/56 (before the `.jgz` fix); run 7 was 54/56 (ropes tangled that fight + the old in-ring check). Zero page errors in run 8.

- Load time to boot/menu on the deployed site (first boot, VM browser, direct internet): **nav-commit 29 ms, loader 9,619 ms, bricks 16,889 ms** (run 6: 12,175/17,967; run 5 pre-`.jgz`: 22,860/23,474; sandbox run 1: 5,687/107,585 — the sandbox proxy + contention inflated it). The frontend lane's local boot was 26–32 s; the deployed boot on a real network is faster than local.
- `BANNON_RING_GLB.info().status === 'glb'`: **PASS** (status=glb).
- `BANNON_ROPES_RAPIER.status().built === true` (12 ropes / 108 bodies): **PASS** (built=true, rapierLive=true, 12 ropes, 108 bodies — CDN Rapier works under COEP).
- Rope straightness (worst adjacent-Y step, settled ≈0.05 m; tangled defect read 0.3–0.9 m): at menu **PASS** (maxAdjY 0, maxDisp 0); in-fight run 8 **PASS** (maxAdjY 0.049 m, maxDisp 0.052 m). BUT run 7 measured rope 5 at maxAdjY 0.499 m / maxDisp 2.909 m with visibly crossed ropes (frames 04–06) — the tangle is intermittent, not every fight (open item 9).
- `BANNON_FRONTEND` + `BANNON_HUD_BRIDGE` present: **PASS**.
- HUD live during match: **PASS** (live=true, p1 PANTERA, p2 BANNON).
- Select-screen cyclers (`#csModel` / `#csMoveset`) visible + cycling, MODEL cycler clear of the LOAD MOCAP pill: **PASS** (both visible "Default"; MODEL click cycles Default → "Retro (Procedural)"; overlap=false). Note: the P1/P2 plates clip past both screen edges at 390 px (open item 12).
- Main match PANTERA vs BANNON (tekken7 moveset pick): **PASS** (match starts, gameState=fight, active moveset=tekken7; P1 PANTERA spawns with a real model — attire03, 32.6 MB rigged, hasModel=true; P2 BANNON with `BANNON_rigged.glb`). Entrances are skipped via the `#bannonSeqSkipAll` chip so the fight frames show the fight, not the entrance camera.
- Spawn checks — WILDEBEEST, PERK_SPANGLED, STONE_CORE, O_GODD_DAMME, YUKIHYO: **all PASS** (each with its `*_rigged.glb` / Yukihyo attire01, hasModel=true, modelFailed=false). The checks poll until each model settles (loaded/failed/procedural) — a snapshot at the bell reads null for the 4–33 MB GLBs.
- G9 Gore (No Mercy clip 0x3BBA): **clip-log PASS, mid-flight frame NOT captured (honest).** `startAttack` fired the Gore and the AKI clip log shows the spear on the attacker + the receiver clip in step (spear x1, recv x1 — the G6-equivalent proof). The 0.43 s clip plays in 1–2 game-frames at ~1 fps under SwiftShader, so no mid-flight frame was caught (frames 08–10 show the entrance camera around the attempt). The full-speed read needs Mars's eyes.
- Iframe phase (HUD messages at the parent, LIVE sample): **all PASS** (live HUD messages arrive; parent posted picks + `BANNON_START_MATCH`; MATCH_SETUP PANTERA vs BANNON; gameState fight; tekken7 applied; HUD sample names the fighters).
- Arcade regression (http://132.145.194.139/ still loads): **PASS** (Universal Console home, 29 cards — frame 12).
- Failed requests in run 8: 608 (same profile as run 6's 601) — 100 missing clips × 3 tries each (open item 11), the 2 known phantoms, the undeployed daemon API, GitHub-main fallbacks, and navigation aborts. Zero page errors. No missing deploy file among them.
- Presentation standard: no full-screen/centre-screen move-name text during play observed in any frame — the only big text is "RING THE BELL" (match start) and the tron banners. Confirmed by eye on all frames below.

### Frames viewed (all by the hosting agent's own eyes; durable workspace paths)

Run 8 is the primary evidence set (`dist/playtest/hosting_1795141975396/`); the hierarchy pair is run 5 (`dist/playtest/hosting_1795138595923/`, better framing); the tangle frames are run 7 (`dist/playtest/hosting_1795141058868/`); before-frames are the v116 captures. All paths below are under `~/workspace/bannon-upgrade-hosting/`.

| Frame | What it shows (judged by eye) |
|---|---|
| `dist/playtest/before_v116-vm/01-before-menu.png` | BEFORE, v116 menu: same BANNON menu shell (PLAY/QUICK FIGHT, FIRE PIT/VETERAN/VIPER, CREATION SUITE grid) — the menu did not change; the upgrade is in the ring. |
| `dist/playtest/before_v116-vm/02-before-ring.png` | BEFORE, v116 fight at "RING THE BELL": pyro flash, thin procedural rope lines, procedural-looking bodies, full touch HUD. The old look. |
| `dist/playtest/hosting_1795141975396/01-menu.png` | AFTER, v150 menu: clean BANNON menu, MOVES/ANIMS pills, "BUILD — (unstamped source) · 2 FPS POTATO". |
| `dist/playtest/hosting_1795141975396/02-select-cyclers.png` | Select screen: P1 BANNON / P2 VIPER plates (clipped at both edges at 390 px), cards BANNON/VIPER/KAGE/BRUTUS, MODEL: Default, MOVESET below, FIGHT button, crowd behind. |
| `dist/playtest/hosting_1795141975396/04-fight-early.png` | AFTER fight, early: Pantera (leopard) grappling Bannon (orange/black) in the ring, STRAIGHT Rapier ropes, GLB ring + apron, KayKit crowd behind, ref in stripes. Looks like a wrestling game. |
| `dist/playtest/hosting_1795141975396/05-fight-mid.png` | AFTER fight, mid: ref center-ring, fighters at the ropes, straight ropes, announce table foreground, white blob center-frame (open item 10). |
| `dist/playtest/hosting_1795141975396/06-fight-late.png` | AFTER fight, late: Pantera has Bannon in a clinch at the left ropes — a real wrestling lock-up, straight ropes. |
| `dist/playtest/hosting_1795138595923/13-pantera-rigged.png` | HIERARCHY, rigged: Pantera in-ring in the rigged attire02 GLB (tiger-striped, detailed, mid-stride) — the forefront model. |
| `dist/playtest/hosting_1795138595923/14-pantera-procedural.png` | HIERARCHY, legacy: the same wrestler as a featureless brown procedural mannequin — the back-of-line option. The contrast with 13 is stark. |
| `dist/playtest/hosting_1795141975396/11-iframe-match.png` | Iframe/GameClient path: live HUD (Pantera health bar, ROUND 1), full touch controls, game in the iframe — the HUD bridge works. |
| `dist/playtest/hosting_1795141058868/04-fight-early.png` | RUN 7 TANGLE (defect evidence): middle ropes visibly crossed in an X in empty ring space, maxAdjY 0.499 m — the intermittent ropes defect (open item 9). |
| `dist/playtest/hosting_1795141975396/12-arcade-root.png` | Arcade regression only (NOT Bannon proof): Universal Console home loads fine after the deploy. |
| `dist/playtest/hosting_1795141975396/playtest-match.webm` | Video, 8.8 min (32.4 MB): the deployed game booting + the full main match playing at phone size (entrances, skip, fight, HUD). Extracted video frames in `video-frames/` (run 7's set). |

Run-1 frames (`dist/playtest/hosting_1795133824927/`, sandbox) also exist but are superseded — Pantera was procedural there (the sandbox-proxy model-ceiling artifact) and the crowd was absent (pre-KayKit fix).

## How the play test ran (two methods — the VM one is the final evidence)

**Method 2 — on the Oracle VM (final runs 4–8, the evidence below).** The sandbox's shared CPU was oversubscribed (load 27–40 on 1.5 shared CPUs) — runs 2–3 timed out on boot there and run 4's sandbox attempt crawled. The harness was moved to the VM itself (`~/bannon-playtest/`, Playwright 1.55.0 + Chromium 1187 + ffmpeg 1011, installed 2026-11-19; Node 18 on the VM, so Playwright 1.55.0 not latest). The browser on the VM loads the SAME public deployed URL (`http://132.145.194.139/bannon/...`) with direct internet — no proxy (`BANNON_PROXY=none`), which is closer to Mars's phone than the sandbox proxy path. The VM's 4 vCPUs + direct internet boot the game in ~18 s (vs ~108 s sandboxed). Reproduce: rsync `tools/harness/hosting_playtest.cjs` + `harness_lib.cjs` to `~/bannon-playtest/tools/harness/`, then `BANNON_PROXY=none BANNON_SKIP_SELECT=1 BANNON_CHROMIUM=/home/ubuntu/.cache/ms-playwright/chromium-1187/chrome-linux/chrome node tools/harness/hosting_playtest.cjs` (run detached with `setsid nohup ... &` — a plain `&` holds the SSH session open).

**Method 1 — sandboxed browser via localhost forward proxy (runs 1–3).** Sandboxed Chromium's own outbound TCP is refused by the sandbox (connection refused against the egress proxy directly, while curl works). The play test ran through a localhost forward proxy — `tools/hosting/fwd_proxy.cjs` on 127.0.0.1:18080 — which relays all browser traffic THROUGH the sandbox's sanctioned egress proxy (198.19.0.1:3128). Nothing bypasses the egress proxy. Launch also needs `--disable-features=HttpsFirstMode,HttpsFirstBalancedMode,HttpsUpgrades` (otherwise Chrome upgrades the http:// VM URL to https:// and lands on the ttyd terminal that owns port 443) and `--ignore-certificate-errors` (the sandbox MITM CA is not in Chromium's store; needed for CDN HTTPS fetches). Reproduce with: `node tools/hosting/fwd_proxy.cjs 18080` in the background, then `NODE_PATH=$HOME/workspace/.pw-tmp/node_modules BANNON_SKIP_SELECT=1 BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome node tools/harness/hosting_playtest.cjs`.

## Two deploy gaps the play test found (both fixed in the deploy, not the game)

1. **KayKit crowd + arena props missing (found by the boot probe, 2026-11-19).** The engine's `assets/js/bannon_kaykit.js` loads `assets/models/crowd/` + `assets/models/arena_props/` dynamically (dir + name + `.glb`) — no literal refs in the engine HTML, so the first deploy missed them: 125× 404s, and the arena rendered without crowd or dressing. Fixed: both dirs (36 files, 10.5 MB) verified-copied from a sibling clone (SHA-1 blob hash vs HEAD) and added to `build_deploy_tree.py` permanently. The crowd now renders (visible in every fight frame).
2. **The `.jgz` probe storm (found by run 5, 2026-11-19).** The engine's `__clipJsonFetch` tries `<clip>.json.jgz` first and only stops asking after the first miss — but it loads clips in PARALLEL, so every concurrent fetch probed `.jgz` before any miss landed: run 5 measured **1,011 failed requests** (mostly `.jgz` 404s), and the storm starved the moveset-registry fetch (`loaded=false`) and the Rapier init (ropes unbuilt) on that boot. Fixed at deploy time: `build_deploy_tree.py` now generates a gzip `.json.jgz` twin of every clip (1,414 files, 26.8 MB, deterministic `mtime=0`) — the engine gunzips them with its vendored fflate, every probe hits, the storm is gone. The twins are GENERATED, never committed. Run 6 after the fix: 56/56 PASS, boot 23.5 s → 18.0 s, failed requests 1,011 → 601 (the rest are missing clips — see open item 9 — plus the known phantoms and the undeployed daemon API).

## Open items

1. GameClient-serving gap (above) — React app has no build/serve entry.
2. Rapier still loads from the esm.sh CDN (vendoring deferred — three.js/GLTFLoader/FBXLoader also come from jsDelivr, so vendoring Rapier alone would not remove the CDN dependency). Test-first decision: CDN verified working under COEP.
3. Env-venue GLBs (`assets/models/env/`, 195.5 MB) not deployed — free-roam only; deploy if free-roam ships on the web.
4. G9 ultimately needs Mars's eyes (see verification section).
5. Public HTTPS for the game waits on the arcade lane's OCI 8443 ingress rule (needs Mars's Oracle sign-in).
6. Phone browsers with HTTPS-First may upgrade the http:// game link to https://132.145.194.139/ — port 443 is the ttyd terminal (another lane; no auth on it as of 2026-11-19). Until the console's HTTPS is public, the safe link to share is the http:// one and Mars's phone may need a tap-through if his browser forces HTTPS.
7. VM disk was 5.6 GB free (98% used) at the last check (2026-11-19) — the arcade lane keeps adding content; the game tree is 3.4 GB. Watch disk before the next big deploy.
8. `assets/BANNON_mocap_full_data.json` + `assets/audio/dbz.m4a` are referenced by the engine but absent from the repo (pre-existing).
9. **Ropes CAN tangle during a real fight (REAL game defect, intermittent — for the ropes-fix/physics lane, NOT hosting).** At the menu the Rapier ropes are straight (check PASSED, maxAdjY 0). Run 7, the first run where the entrances were skipped and the fight actually played, measured rope 5 at maxAdjY 0.499 m / maxDisp 2.909 m (the tangled-defect range is 0.3–0.9 m), and frames 04/05/06 + the video show the middle ropes visibly crossed in an X in empty ring space, staying tangled for 40+ s. Run 8, same build, measured maxAdjY 0.049 m (straight) through its fight — the fight is AI-driven, so whether a fighter disturbs the ropes varies run to run. The tangle mode still exists in the physics: when a fighter hits the ropes a certain way they cross and do not recover. The ropes-fix lane verified the fix at rest — it does not always hold in a fight. The deploy serves the engine faithfully; no deploy change affects rope physics.
10. **White pixelated blob, center-frame (unresolved, likely a SwiftShader artifact).** A white/gray pixelated cloud persists center-frame behind the ropes in run-1, run-5, run-6 and run-7 fight frames. All four `.png` refs in the engine are deployed and no texture 404s appear in the failed-request lists, so it is not a missing deploy file — most likely the FIRE PIT fire/particle effect rendering wrong under SwiftShader software GL. Needs a real-GPU look (Mars's phone) to confirm it renders as fire there.
11. **100 moveset moves have no clip file (content gap, for the physics lane).** The run-6/7 failed-request lists show 100 distinct clip names 404ing on all three tries (`.jgz` + same-origin `.json` + GitHub `.json`) — e.g. `MADE_PANTERA_BATTLE_ITSELF`, `MADE_PANTERA_HONEST_HOLD`, `T7_KING_*`, `DIVING_HEADBUTT_GABLE__RECV`. The files do not exist in the repo (verified: `git ls-tree` empty). The game tolerates them (clip loader returns null, the move is unavailable). ~514 of the ~600 failed requests per run are these.
12. **Select-screen plates clip at 390 px.** The P1/P2 plates run past both screen edges on a phone viewport (frames 02/03, run 1 and run 5+) — a frontend-layout item, not hosting.
13. **Pantera/Yukihyo default GLBs are large vs the engine's 60 s model ceiling.** Pantera's default attire01 is 23.6 MB (static, needs rigging) and Yukihyo's attires ~33 MB each; the engine falls back to the procedural body if a model takes >60 s total / 9 s without bytes. On direct internet they load in seconds (run 6/7: both PASS), but on a slow phone connection they could trip the ceiling — the models lane may want smaller defaults.
14. **Daemon API not deployed (by design).** The engine calls `/api/commentary/*`, `/api/forge/characters`, `/api/list-mocap-files` and `/health` — no backend runs on the VM, so these 404; the engine tolerates the failure (no page errors). Deploying `bannon-daemon` is a separate decision.

## Files this lane added

- `tools/hosting/build_deploy_tree.py` — builds the deploy tree from the repo (re-derives refs, writes `manifest.json`).
- `tools/hosting/deploy.sh` — build + rsync + one-SSH nginx install/reload/smoke-check.
- `tools/hosting/nginx-bannon.conf` — the location block (documented copy; installed by deploy.sh).
- `tools/hosting/landing.html` — minimal phone-first landing page (deployed as `/bannon/index.html`).
- `tools/hosting/iframe-test.html` — deployed parent-frame bridge test page (not linked from the landing page).
- `tools/hosting/fwd_proxy.cjs` — localhost forward proxy for the sandboxed play test (see above).
- `tools/hosting/boot_probe.cjs` — deployed-boot diagnostic (pageerrors + failed requests + brick polling; found the KayKit 404 gap).
- `tools/hosting/before_capture.cjs` — captures the BEFORE look (stale v116 `index.html`, localhost) at phone size into `dist/playtest/before_v116/`.
- `tools/harness/hosting_playtest.cjs` — phone-sized deployed-URL play test.
- `docs/handoff/web-upgrade-hosting.md` — this file.
