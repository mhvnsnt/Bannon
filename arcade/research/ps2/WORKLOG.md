# Emulator coverage program — WORKLOG

Workdir: `~/workspace/ps2-arcade/`. Parent: Bannon Arcade side chat.
Started 2026-11-20 ~14:27 as the PS2 lane; expanded ~14:29 to full coverage;
Mars's direction ~14:31: for systems with no browser emulator, take the TOP
industry-standard emulator and MAKE IT WORK in the browser; anything that
truly doesn't exist, BUILD it from the best already-made pieces, never from
scratch. Endgame: the arcade becomes a PHONE APP inside Bannon's game — one
phone app that also works in the browser. Everything wired in must work on
phone + in browser.

## Rules
- Pre-made parts first (GitHub first). Never claim "nothing exists" without a check.
- Measure real speed honestly. No full-speed claim until measured.
- No repo pushes without a PR; no merges. Bannon repo clone is blocked by the
  execution-risk flag — work via the API/push-files route and the deployed
  files on the VM; report the flag to the parent if a clone becomes necessary.
- SSH only via the HTTP CONNECT tunnel; rsync needs the absolute key path;
  deploys need --chmod=Du+rwx,go+rx,Fu+rw,go+r. Never touch port 443 (ttyd).
- VM disk is tight (~11G free). Never copy the 4.6GB KoC2 ISO around — serve in place.

## Library inventory (from deployed /var/www/arcade/games.json, 30 games)
- PLAYABLE (13): N64 x11 (mupen64plus_next / parallel_n64), PS1 x2 (pcsx_rearmed).
- DESKTOP-ONLY (10): PS2 x4 (koc2, tna-impact, urbanreign, soulcalibur2),
  GameCube x1 (wmxix), Xbox 360 x1 (doa4), PS3 x2 (vf5, ttt2),
  Steam x2 (firepro, wrestling-empire — native PC games, not emulatable),
  modern x2 (wwe2k, wwe2k26 — native, not emulatable).
- COMING SOON (7): PS1 x2 (toukon, smackdown2 — core test pending),
  GBA x1 (firepro-gba — core test pending), Dreamcast x1 (giant-gram),
  PSP x1 (tekken6 — ROM on server, core present, blocked on HTTPS).

## EmulatorJS 4.2.3 (self-hosted, deployed) — cores present
- mupen64plus_next, parallel_n64, pcsx_rearmed, mednafen_psx_hw, mgba,
  ppsspp (THREADED variant only), + many retro cores.
- NO Dreamcast core in 4.2.3 (per emulatorjs/VERSION.md).
- EJS_threads = false in play.html (HTTP site, no SharedArrayBuffer).

## PS2 — Play! WASM (first priority)
- Upstream: jpd002/Play- (2,737 stars, 8,830 commits, active). Demo: playjs.purei.org.
- PREBUILT FILES FETCHED 2026-11-20 from the official demo site into
  play-prebuilt/: Play.js 206,594 B (SHA-256 5599ff16…), Play.wasm 2,211,610 B
  (SHA-256 fb6788e6…). No Emscripten build needed.
- License: BSD-2-clause-style (Jean-Philip Desjardins 2006-2026) — binary
  redistribution needs the copyright notice + disclaimer reproduced. Include
  License.txt + attribution with the deployment.
- HLE BIOS — no BIOS file needed.
- JIT: Play! compiles MIPS blocks to WASM modules at runtime
  (Ps2VmJs.cpp uses Jitter_CodeGen_Wasm.h + CWasmFunctionRegistry). NOT
  interpreter-only — the "Play! in WASM is slow because interpreter" assumption
  is WRONG. Speed must still be measured.
- THREADS: CMakeLists.txt sets -sPTHREAD_POOL_SIZE=2 → pthreads →
  SharedArrayBuffer REQUIRED → secure context (HTTPS) + COOP/COEP REQUIRED
  on the live site. Same dependency as PSP threaded mode. The 8443 TLS vhost
  exists (cert issued); only the OCI security-list rule for 8443 is missing
  (parent/Mars step — HTTPS was parked at Mars's direction).
- Rendering: WebGL2 (USE_WEBGL2), canvas #outputCanvas, 640x480 FIT.
  Sound: OpenAL → Web Audio.
- JS API (embind, Main.cpp): initVm() [ccall], bootElf(path),
  bootDiscImage(path), getFrames(), clearStats(). NO speed/FF control exposed.
- Disc: PlayModule.discImageDevice — JS object {read(dstPtr,offset,size),
  getFileSize(), isDone(), setFile(file)}; C++ reads sectors on demand via
  async reads (File.slice + arrayBuffer). The disc is NEVER fully loaded.
  → Arcade design: RangeDiscDevice with the same interface, reading the
  server ISO over HTTP Range requests (nginx serves ranges by default).
- Input: KEYBOARD ONLY (Emscripten key callbacks on #outputCanvas, fixed
  bindings: arrows=D-pad, Z=Cross, X=Circle, A=Square, S=Triangle,
  Enter=Start, Backspace=Select, 1/2/3=L1/L2/L3, 8/9/0=R1/R2/R3,
  F/H=left-X, T/G=left-Y, J/L=right-X, I/K=right-Y). NO gamepad API, NO touch.
  → Phone plan: touch DualShock pad dispatching synthetic KeyboardEvents
  (keydown/keyup with matching `code`) to the canvas. Must verify in testing
  that Emscripten's callbacks fire for synthetic events.
- KoC2 compatibility in Play!: NOT found in any Play!-specific list
  (PS3 PS2-Classics says Playable, Retroid/AetherSX2 wiki says "runs
  perfectly" — different emulators, not evidence for Play!). MUST test directly.
- Caveats (upstream README): no memory write protection (JIT cache
  invalidation issues for games loading EE modules); no FP rounding control.

## PS2 — TabStationToo (PCSX2 WASM) — comparison candidate
- github.com/TabStationToo/TabStationToo (created 2026-10-16, branch wasm).
  PCSX2 compiled to WASM with its own runtime WASM JITs (EE/IOP/VU0/VU1),
  WebGPU renderer (+software fallback), SPU2 sound, disc worker with URL
  Range sources built in (no adaptation needed for server ISOs).
- Measured (desktop M1 Max / Ryzen 7 7840U, PERFORMANCE.md): Guitar Hero
  100% in song, GTA SA ~99% on foot, FFXII cutscenes 100%, SVR 2011 fight
  88-93% in Chromium (earlier: live action EE-bound 60-61%).
- GAPS for us: README says "Not there yet: … phones" (no touch controls,
  no mobile numbers); needs WebGPU + SharedArrayBuffer → HTTPS; needs a real
  BIOS (we have scph39001.bin on the VM); GPL-3.0.
- Verdict: stronger raw emulation than Play! but further from phone-ready.
  Play! stays first (simpler, HLE BIOS, BSD, smaller). TabStationToo is the
  fallback if Play! can't run KoC2 or is far too slow.

## PSP — PPSSPP via EmulatorJS (ready except HTTPS)
- ppsspp core IS in the deployed EmulatorJS 4.2.3 (threaded variant only).
  Tekken 6 ISO (855MB) already on the server at roms/tekken6.iso.
  games.json already has the card (core "psp", status coming_soon) and
  play.html already has a PSP touch layout.
- Blocked ONLY on HTTPS/threads (EJS_threads=false until TLS lands).
  No emulator work needed — the unlock is the OCI 8443 rule + flipping
  EJS_threads + marking Tekken 6 playable + a live test.

## Dreamcast — flycast-wasm (pre-made part VERIFIED 2026-11-20)
- github.com/nasomers/flycast-wasm (created 2026-02-20, 89 stars, 1 release,
  GPL-2.0). CORRECTION to the earlier note: the RELEASE ships a built core
  (flycast_libretro.js + .wasm + config) WITH a custom SH4→WASM JIT
  recompiler (built Mar–Aug 2026) — the "interpreter only" description was
  the Feb 2026 state. Author claims locked 60fps at native resolution with
  clean audio in the heaviest titles tested (Shenmue, Jet Grind Radio
  screenshots in README); differential-validated vs the reference
  interpreter. Runs in any EmulatorJS-style frontend. Needs COOP/COEP (SAB).
- Still needed: a real Dreamcast BIOS (dc_boot.bin, dc_flash.bin — NOT yet
  sourced) + the Giant Gram game image (CHD/CDI/GDI/CUE — not yet sourced).
- Wire after PS2/PSP: drop the release core into emulatorjs/data/cores/,
  register it per config/core.json, add a Dreamcast touch layout, test
  Giant Gram, measure.

## Gap systems — VERIFIED 2026-11-20 (real GitHub/web checks each)
- GameCube: a Dolphin WASM port EXISTS — github.com/Remenby31/wasm-dolphin
  (created 2026-10-17, 2,551 commits, GPL-2.0, fork of upstream Dolphin at a
  pinned commit + numbered patch series). PREBUILT core committed in-repo
  (cores/dolphin/dolphin-core-upstream.wasm) — no build needed to play.
  PowerPC→WASM block JIT on by default, AOT regions opt-in; software
  renderer default (WebGPU/WebGL/2D presentation), WebGPU renderer opt-in
  experimental; needs SharedArrayBuffer (COOP/COEP). Keyboard + gamepad
  input, NO touch, NO Wii Remote. Desktop Chrome/Edge is the main target;
  Safari/iOS "runs" but no measurements committed yet; iPhone tuning in
  progress. July 9 2026 performance audit (Kirby-vs-Link, JIT DISABLED):
  fastsw=1 → 95–96% game speed but only ~10.7 unique visual FPS; fastsw=2 →
  63–66% speed, 17–20 unique FPS; hardware WebGPU renderer produced 0
  presentation FPS in that run. wasm.dolphin-emu.org is just Dolphin's
  website mirror, NOT a WASM product. Dolphin-MPN (MarioPartyNetplay) has a
  web-port PoC needing a compiled dolphin-emu-nogui.wasm.
  BUILD PLAN: clone wasm-dolphin, serve the prebuilt core, add a touch
  GameCube pad + server-side disc loading (WORKERFS mount; WMXIX ISO is in
  /data/wmxix on the VM), test WMXIX, measure. Substantial but pre-made.
- Switch: NO playable browser emulator exists. voland-emu/Voland is the
  real web-first project (C core, WebGPU, SAB, ARM64→WASM JIT designed) but
  is pre-execution: Phase 1 (load & memory) done, interpreter arrives Phase
  2, the web JIT lands Phase 5 — nothing executes guest code yet. Ryujinx
  LIVES ON (Forgejo, MIT, ~3,550 of ~4,300 tested titles playable); Eden is
  the leading Yuzu-fork successor. Near-term path = cloud-stream
  Ryujinx/Eden (see streaming fallback below); long-term = Voland.
- Xbox (original): NO WASM build of xemu (xemu-project/xemu v0.8.139,
  2026-10-21, native Windows/macOS/Linux only, active). devcheckra1n/ogxweb
  (Codeberg) runs the Xbox DASHBOARD in a browser (reimplementation) —
  dashboard only, NOT game emulation. "Xbox Labs" 360-in-browser stories
  (bytetechlab, thesiliconreport) are unverified content-farm pieces with no
  repo or demo — do NOT rely on them. Path = stream xemu, or a full
  xemu→WASM port (QEMU-based; very large).
- Xbox 360: Xenia (~9,800 stars, active) + Xenia Canary — NO WASM port.
  Path = stream Xenia.
- PS3: RPCS3 (~20,500 stars, active) — NO WASM port. Path = stream RPCS3.
- STREAMING FALLBACK (pre-made, verified): RomM emulator streaming
  (docs.romm.app) — one docker-webstation container (Selkies WebRTC desktop)
  + romm-broker sidecar ships standalone PCSX2, RPCS3, xemu, Xenia, Dolphin,
  DuckStation, RetroArch. Browser is just a screen; the game runs on the
  server. Works over plain HTTP (no SAB gate). This is the ready-made
  cloud-streaming piece for ALL gap systems AND the PS2 fallback if Play!
  is too slow. Needs Docker on the VM + a GPU for good speed (VM has no
  GPU — CPU/software rendering limits it; measure before promising).
- NOTE on scale: a Dolphin/xemu/Ryujinx-to-WASM port is a very large program
  (new WASM JITs, like TabStationToo's multi-month effort). This lane
  delivers the verification + the build plan from the top pieces; a finished
  port is not a one-lane job and must not be promised as one.

## PS2 player — BUILT + DEPLOYED 2026-11-20
- build/play-ps2.html + build/play/ (Play.js, Play.wasm, LICENSE.txt)
  deployed to /var/www/arcade/ (rsync, verified 200s + sizes).
  Design: RangeDiscDevice (same 4-method interface as Play!'s
  DiscImageDevice) reading the server ISO over HTTP Range requests with a
  2MB windowed prefetch cache (sequential reads = 1 request / 2MB; guards
  against a server ignoring Range — refuses a full-ISO download).
  Touch DualShock pad (D-pad, △○✕□, L1/L2/R1/R2, Start/Select, two drag
  virtual sticks) dispatching synthetic KeyboardEvents to #outputCanvas.
  Real keyboard forwarded to the canvas (no click-to-focus needed). FPS
  meter sampling getFrames()/clearStats() every second (fps + % of 60).
  SAB gate: if no SharedArrayBuffer / not crossOriginIsolated, shows a
  plain "PS2 needs the secure link" panel instead of failing silently.
  Autotest hooks: ?autotest=1 auto-boots; window.__ps2test exposes state,
  fps samples, disc reads/bytes, errors; window.__ps2press(code, ms) for
  scripted keys.
- VERIFIED on the VM 2026-11-20: ISO HEAD 200, Content-Length 4,593,778,688,
  Accept-Ranges: bytes, ranged requests return 206 (start + mid-ISO).
  COOP same-origin + COEP require-corp headers present on play-ps2.html.
- KNOWN GAPS in v1 (report honestly): no FF/slow-motion control (Play!
  exposes no speed API — needs an upstream change or custom build); no
  persistent memory card (MEMFS only — saves vanish on reload; IDBFS
  persistence is a follow-up); no gamepad API (keyboard-only upstream).
- games.json koc2 card NOT yet changed (still "desktop" + the "PS2 games
  can't run in a phone browser" note) — flip it to the PS2 player only
  after measured results + the HTTPS decision.

## Test plan (PS2) — RUNNING 2026-11-20
- Headless Chrome on the Oracle VM (ISO is local there; serve test page from
  localhost = secure context, SAB works). Boot KoC2 English ISO via the
  RangeDiscDevice, get into a match, sample getFrames() for FPS, screenshot
  via CDP. Server CPU ≠ phone CPU — report the hardware honestly and note
  phone numbers will be lower; Mars's own phone test is the final word.
- Toolchain: puppeteer installed on the VM (/home/ubuntu/ps2test/,
  Chrome for Testing in ~/.cache/puppeteer) — cost ~3GB disk (11G → 7.9G
  free). Test driver: test/ps2-test.js (screenshots every 15s, polls
  window.__ps2test, optional key script JSON for menu navigation).
  SwiftShader software WebGL2 (--use-angle=swiftshader) — note in results:
  software GL adds overhead vs a real phone GPU, so VM FPS is a floor for
  the rendering side but the CPU is a server EPYC (faster than a phone).
- Run 1 (boot + title, no keys, 150s) started 2026-11-20 ~19:42 UTC.
  FAILED — stuck in "booting", 0 fps, 0 disc reads, no error surfaced.
  DIAGNOSIS (diag.js): Play.js is an ES-MODULE build (`export default
  Play;` at the end) — loading it via a classic <script> tag threw
  "Unexpected token 'export'", so `Play` was never defined and the
  synchronous ReferenceError bypassed the promise .catch (state stayed
  "booting" with no error recorded). Workers are created with
  type:"module", so module workers are fine.
  FIX: play-ps2.html now uses <script type="module"> with
  `import Play from './play/Play.js'`, and boot() wraps the Play() call
  in try/catch so sync throws surface as errors. Redeployed.
- Run 2 (boot + title, no keys, 180s) 2026-11-20 ~19:45 UTC — KoC2 BOOTS
  AND RUNS IN THE BROWSER. State "running" from t=15s. FPS steady 38
  (avg 37.3, 62.2% of 60; min 3 boot, max 47). Disc: 19 Range requests,
  38.0 MB streamed from the 4.6 GB ISO — the windowed prefetch works.
  ZERO errors. Screenshot t=60s: the game reached the memory-card
  prompt ("no save data on the memory card… start anyway?") — REAL game
  UI rendering, FPS badge showing 37 fps · 62%, touch pad visible.
  FINDING: that memcard prompt is in JAPANESE on the M2 English ISO —
  likely one of the 3 untranslated strings (it only appears when no save
  exists; the M2 PCSX2 verification used a memcard with saves). Flag to
  the parent/KoC2 lane.
  TEST RIG (report honestly): Oracle VM, 4 vCPU AMD EPYC 9J14, headless
  Chrome + SwiftShader SOFTWARE WebGL2 (no GPU). 38 fps is the
  title-screen number on that rig; a real phone has a GPU (faster GL)
  but a weaker CPU (slower WASM JIT) — phone numbers will differ, and
  Mars's own phone test is the final word. In-match FPS still to measure.
- Run 3 (menu navigation via scripted synthetic keys, 300s) 2026-11-20
  ~19:49–19:54 UTC. FPS avg 34.6 (57.7%), steady 34–37. BUT the game
  NEVER left the memcard prompt (19 disc reads, same as run2) — the
  scripted keys had no visible effect. Root cause found by the input
  diagnostic below: the script pressed CROSS to confirm, but in this
  Japanese game CROSS = BACK/CANCEL and CIRCLE = CONFIRM. Every Cross
  press just reset the cursor to NO.
- INPUT DIAGNOSTIC (input-diag.js) 2026-11-20 ~19:58 UTC — SYNTHETIC
  INPUT PROVEN. A plain DOM recorder on the canvas saw every synthetic
  event (down/up, correct codes, trusted=false). Synthetic ArrowUp
  (300ms) MOVED the game's cursor from NO to YES. Synthetic Cross then
  reset it to NO (cancel behavior). Trusted CDP key presses
  (page.keyboard, <10ms hold) were TOO BRIEF to register — the game
  polls input per frame (~28ms at 35fps), so a sub-frame press can fall
  between polls. Test-harness rule: use >=150ms synthetic holds.
  TOUCH-PAD MECHANISM VALIDATED: synthetic KeyboardEvents dispatched
  to #outputCanvas reach Play!'s Emscripten callbacks and drive the game.
- NAV RUN 2 (input-diag2.js) 2026-11-20 ~20:03 UTC — reached the
  EXHIBITION MATCH submenu with Circle confirms. Path: prompt -> Up +
  Circle (dismiss) -> Start/Circle through title -> MODE SELECT
  (English: EXHIBITION MATCH, SURVIVAL ROAD, MATCH MAKER, TITLE MATCH,
  SERIES MODE, EDIT, DO-JO, OPTION, SAVE/LOAD) -> Circle -> EXHIBITION
  MATCH submenu (Singles/Tag/Handicap/Triple Threat/Battle Royal/
  Elimination — submenu items still Japanese; legend confirms
  ○ 決定 = Circle confirm, ✕ 戻る = Cross back). FPS BY SCREEN (VM
  rig, SwiftShader software GL): memcard prompt 35–39 (58–65%), black
  transition 40–41 (68%), title logo 30 (50%), title PUSH START 16–17
  (27% — heaviest screen so far, animated fire bg), Mode Select 19
  (32%), Exhibition submenu 32–33 (53–55%). Overall avg 30.8 (51%).
  The animated full-screen backgrounds tank FPS — consistent with
  SwiftShader fill-rate limits, NOT necessarily CPU emulation limits.
  A real phone GPU would render these 2D screens much faster; the phone
  CPU is weaker for the WASM JIT. Net phone speed is genuinely unknown
  until Mars tests on his phone. In-match FPS still to measure (diag3).
- DISK: a PPP Runner.Worker job started 20:01 UTC and is eating disk
  (7.8G -> 5.5G -> 2.9G free during the nav runs; one ENOSPC killed the
  first nav2 attempt mid-screenshots). NEVER touch _work under a running
  job (Mars's rule). Screenshots moved to /dev/shm/ps2shots (tmpfs,
  7.5G free) for all further test runs; rsync them off promptly.
- HYBRID ISO ALIAS (parent steer 2026-11-20 ~14:52 EST): added
  /koc2/King-of-Colosseum-II-Hybrid-JP-EN.iso -> /home/ubuntu/koc2-english/
  "King of Colosseum II (Hybrid JP-EN).iso" in /etc/nginx/sites-available/
  arcade (same pattern as the M2 alias; backup arcade.bak-ps2lane).
  First verify 404'd: the hybrid file was mode 660 (rsync-preserved
  workspace perms) while the M2 file is 664 — nginx/www-data couldn't
  read it. Fixed with chmod 664 (matching M2). VERIFIED LIVE:
  http://132.145.194.139/koc2/King-of-Colosseum-II-Hybrid-JP-EN.iso —
  HEAD 200, Content-Length 4593778688, Accept-Ranges: bytes, range
  requests 206 (start + tail), first-1MB slice SHA-256 matches the file
  on disk, external check 200.
- NAV RUN 3 (input-diag3.js) 2026-11-20 ~20:06–20:09 UTC — reached the
  corner-select popup (Red Corner 1P / Blue Corner COM) but did NOT get
  into a match: the two Circle presses after the popup appeared did not
  close it (popup still up after 60s idle). FPS in the "match window"
  (actually the Exhibition submenu + popup): avg 28.4 (47.3%), min 22,
  max 33, 61 samples — DO NOT report as in-match FPS. CAVEAT: this run
  happened while a PPP Runner.Worker job filled the disk to 100% (35M
  free) and pushed load to 3.21 — FPS across the run was visibly
  depressed vs nav2 (title 5–13 fps vs 16–17; Mode Select ~10–12 vs 19).
  Disk 100% full at 20:06 — flag to parent (PPP job still running; the
  disk-relief lane owns the clear, never under a running job).
- NAV RUN 4 (input-diag4.js) 2026-11-20 ~20:10–20:15 UTC — GOT INTO A
  LIVE MATCH. Path: prompt -> Up + Circle -> title -> Mode Select ->
  Exhibition -> Singles -> corner popup (Red 1P / Blue COM) -> Circle
  with a 15s wait closed it -> SELECT WRESTLER (English: CHONO,
  NAGATA, TENZAN...; Chono profile card "BLACK COMMANDER", S.T.F.) ->
  blind Circle picks chose Chono for BOTH sides -> NOW LOADING ->
  CHONO (1P) vs CHONO (COM) in the ring, timer running (00:05), HUD
  English, referee + crowd rendering. Disc: 170 Range requests, 340 MB
  streamed from the 4.6 GB ISO total.
  IN-MATCH FPS: ~17 fps (28% of 60) — final 18 samples of the match
  window (15–19 fps, avg 17.1) once the match was live. The 90s window
  avg 30.5 (50.8%) mixes loading (36–40 fps), entrances/transitions
  (20–28) and the live match (15–19). Character select ran 13–19 fps.
  CAVEATS (report all): (1) SwiftShader SOFTWARE WebGL2 — all
  rasterization on the server CPU; the match is the heaviest 3D load.
  A phone GPU would help a lot here. (2) VM was loaded (load avg
  4–5, disk 100% full, 22M free) during the run — numbers depressed by
  contention. (3) A phone CPU is weaker than the EPYC for the WASM JIT
  — pulls the other way. Net phone speed is genuinely UNKNOWN until
  Mars tests on his phone. HONEST HEADLINE: KoC2 fully plays in the
  browser (boot, menus, select, live match, touch input all work) but
  at ~17 fps in-match on the server rig — NOT full speed.
  FULL FPS TABLE (VM rig): memcard prompt 35–39, black transitions
  40–41, title logo 30, title PUSH START 16–17, Mode Select 19,
  Exhibition submenu 32–33, character select 13–19, loading 36–40,
  live match 15–19 (avg 17).
- PSP TEST (psp-test.js + play-psp-test.html, EJS_threads=true) RUN
  2026-11-20 ~20:16–20:19 UTC — TEKKEN 6 DOES NOT RUN. Black screen
  the full 180s, 0 unique visual fps, all screenshots byte-identical.
  DIAGNOSIS (psp-diag.js / diag2 / diag3): the PPSSPP core LOADS and
  the ISO mounts (/tekken6.iso in the virtual FS), the WebGL2 context
  is healthy (error 0), EJS is fully initialized — but the WASM core
  TRAPS after 19 frames: `RuntimeError: float unrepresentable in
  integer range` (a float->int conversion on a NaN/out-of-range value
  in the emulated code — a hard trap in WASM, non-fatal natively).
  getFrameNum() frozen at 19 (t=30s and t=40s). This is a CORE/GAME
  issue, NOT the test rig (a WASM trap is not GPU-dependent) and NOT
  the disk (the ISO mounted fine). VERDICT CHANGE: PSP is NOT "ready
  except HTTPS" — Tekken 6 needs a different PPSSPP build or a core
  fix first. Options for a follow-up: (a) check EmulatorJS 4.3.0-pre's
  ppsspp core (7z not installed locally; archive at
  ~/workspace/emulatorjs-upstream/v430pre/4.3.0-pre.7z); (b) PPSSPP
  standalone WASM build (upstream Emscripten port, different from the
  libretro core); (c) build the libretro core from source with
  sanitized float conversions. Whether the trap is Tekken-6-specific
  is untested (no other PSP ISO on the server; disk full).
  play-psp-test.html DELETED from the live site after testing (404
  verified); play-ps2.html still 200. Screenshots + JSON in
  test-runs/psp1/.

## HTTPS dependency (the one gate for PS2 + PSP + Dreamcast)
- Play! (SAB), PPSSPP-threaded (SAB), flycast-wasm (SAB) ALL need a secure
  context. The arcade is HTTP. The 8443 TLS vhost + cert already exist;
  ONLY the OCI security-list rule for 8443 is missing. Parent to arrange
  (browser task in Oracle console) once Mars gives the word — he parked
  HTTPS on 2026-11-19 ~20:14; PS2/PSP in-browser now depends on resuming it.
- Alternative if HTTPS stays parked: cloud-streamed PCSX2 from the VM
  (server renders, phone gets video + sends input over WebSocket — works
  over plain HTTP). Feasibility only in this lane's report; do NOT build
  without Mars's decision.
