# State of the game (2026-11-22 ~10:15 EST)

## Branches

| Branch | Head | Notes |
|---|---|---|
| `main` | `a27baf73` | Last merge #249 (2026-11-21T15:55Z). Claude's line. Auto-deploys to `/bannon/`. No new merges since the port — a 6h watch cron (`bannon-main-sync-watch`, first run 10:22 EST 2026-11-22) reports new merges to the Bannon chat. |
| `muse/web-upgrade` | `b91f33bf` | The working branch. All Bannon-side work lands here as PRs, then merges. Merge #343 (2K26 arena + crowd + creation data part 1). |

**Merge queue cleared 2026-11-22 ~04:12** — 61 merges (MERGE_LOG entries 26–86),
head `d618345b` at the time. Post-queue merges: #286 (Anaconda), #318 (Melissa key),
#317 (arena systems), #319 (canon Why-line), #329 (673 movesets), #330 (bone-twist +
39-GLB reconversion), #333 (deform fix), #334 (roster entries), #335 (camera fix),
#336 (audio), #337 (tilt tools), #338 (tilt models), #340 (AnimIT full-bank map),
#343 (arena + crowd + creation data part 1).

## Live deploys (Oracle VM, 132.145.194.139)

| URL | Build | State |
|---|---|---|
| http://132.145.194.139/bannon/ | main `a27baf73` | Claude's latest main build. Deploy run 44975565389, success 2026-11-21 ~21:24. |
| http://132.145.194.139/bannon-v2/ | v2 | Earlier playtest build. Does NOT replace `/bannon/` until Mars approves. |
| http://132.145.194.139/bannon-v3/ | `d82585d2` | **Current v3.** #333 deform + #334 roster + #335 camera. Plays, freeze gone, pin declares. **Link HELD from Mars** — see below. |
| http://132.145.194.139/ | console | 29 games, 12 playable (arcade side). |
| http://132.145.194.139/moveset/ | creator | Moveset creator, switcher live as app.js?v=10 (md5 ce047da8a0d8340f504da4f319068d34). Next app.js deploy MUST build on this file. All 209 wrestler renders live. |

**v3 playtest (2026-11-22 ~06:25, 16.7 min, phone 412×915, Slow 4G, CPU 2×):**
boot→menu 46.2s; roster spot-checks 6/6 (Cody Rhodes, Rhea Ripley, Iron Tusk, John
Ford, Toxin, Locomotive); entrances play; bell 32s after play; back-to-back replay
works; **NO FREEZE** (Fighter.update rose all 9 intervals, zero Rapier errors);
face-paint wear works (0.081→0.656 after 10 head hits); **pin declares: TOXIN def.
LOCOMOTIVE by PIN**. Defects found then: (1) broadcast camera too far + truss beams
obstruct, fighters at frame edges; (2) ring mat falls back to procedural (RING_2K
error "essential GLB missing: ring_mat"); (3) AI mostly idled in the sampled fight
(likely harness 1–3 fps artifact — real-phone check before calling it a defect);
(4) live pin 3-count didn't complete in 180s, submission didn't declare in 240s
(hp drained 11,556→5,547 — meters slow at harness fps); (5) menu nits (doubled
"ARENA: ARENA: BUC_2K" label, half-clipped left icons, bottom row cut off at 412px);
(6) unidentified dark object on the apron; (7) Locomotive has no moveset registry
entry in showcase context; (8) 55 failed requests, none blocking (30 legacy clip-json
404s pre-existing, 19 /health 404s); (9) harness fps 0.73–3.40 (SwiftShader) —
real-phone fps UNKNOWN. Camera fix #335 has since merged and deployed; the camera
lane is still verifying (ring_mat, ref mannequin, apron object, menu nits).
Mars's ~10:11 reply to the deform-fix shots adds five in-game defects (working-game
coordinator owns — fix the 2K26 way, show him again fixed): balloon stretch during
movement (#333 covered static proportions only); T-pose instead of the real 2K26
idle/movements; white blob floating between fighters + no collision; entrances not
separate (both in the ring at once); winner menu + SKIP ENTRANCES coexisting (m22).

**v3 link gate:** camera fix verified + redeploy at current head + re-playtest with
screenshots the parent eye-checks. Then the link goes to Mars with an honest
what's-in/what's-still-coming note. Do NOT hand him a link a test rig passed but his
phone fails.

## Counts (as of #334, on branch head)

- `model_sources.json`: **219 characters**; NEW_CANON **98**; library **418** pairs;
  defaults **185**; alts **64**. Roster: **79** pickable entries.
- Canon: **481** names, all confirmed by Mars 2026-11-21 ~19:19 (v2 list canon; v3
  approval in PR #286, with #328 = ANACONDA per Mars 2026-11-22 ~05:47).
- Book characters: **168** across Books 1–7 (99 in the game: 33 real model live, 6 in
  open PRs, 61 procedural-only at count time — many have since landed via hunt-72).
- Movesets: **673** decoded 2K26 movesets landed (#329); 209 movesets at 235/358
  slots; **8,321** AnimIT clips mapped (#340), 1,952 convertible from files in hand,
  169 decoded, 97 landed in-browser (#231).
- Preview clips (arcade side): **4,831** live of 13,499 library moves (35.8%).

## Engine landmarks

- Live engine is `BANNON_v150.html` — BUILD OUTPUT of `BANNON_v150.src.html` +
  `src/modules/*.js` via `node scripts/build_web.cjs`. **Never deploy the branch's
  root index.html** — it is the stale v116 single-file engine (3.8 MB); the live v3
  index.html is a 661-byte redirect stub to BANNON_v150.html. Leave the stub in place.
- Single-file brick system: add features as bricks, do NOT refactor. Physics = Rapier
  0.14.0 (lazy-loaded at match).
- `src/dist` drift ~2,920 lines (reconcile lane owns; blocks clean builds).
- Bind/pose: `_bindFighterGltf` applies UNIFORM scale from a bone-span height
  measurement with mesh cross-check (rig/mesh disagree >35% → believe the mesh).
  `target_height_m` appears only in the BANNON_MODEL_SOURCES JSON blob — no code
  uses it; code target is `__targetHeightFor(side) || 1.78`.
- **Deform fix (#333, merged, verified live 2026-11-22 ~10:03):** the engine was
  deforming real 2K26 GLBs in three stacked layers, all from `applyForgeMorphs`
  double-applying an archetype preset authored for the normalized procedural tube
  body (Locomotive/powerhouse: height 1.12, shoulders 1.50) — bone scale (legs
  ×1.254, spine ×1.405, arms/head ×1.573), vertex sculpt (chest ×2.17) + lockHeight
  squash, pose targets toward a normalized body. Fix: `__refreshModelSeg` measures
  the bound GLB's own segment lengths at bind; auto shapes skip blendshape +
  bone-scale + sculpt on real GLBs. Gate: bone ratios 1.00 in 8/8 probes (was
  1.12–1.57). This is the INTERIM fix — Mars ordered the real one redone from 2K26's
  own proportion/pose code (full-pull lane owns).
- **Freeze fix (#316, merged, verified live):** game loop ran BPHYS.step(dt) then
  Fighter.update with NO try/catch around BPHYS.step — a throw killed Fighter.update
  every frame = permanent freeze. Fix: try/catch around BPHYS.step (203/203 injected
  throws caught). The "corrupt self-joint" theory is DEAD (Rapier drops self-joints
  gracefully). Rapier 0.14.0 notes: no forEachImpulseJoint; raw field is `.raw` not
  `.rawSet`; detect self-joints by object identity.
- **HEAL quarantine finding (2026-11-22 ~10:03, working-game coordinator owns):**
  Rapier's `recursive use of an object detected which would lead to unsafe aliasing
  in rust` HEAL-quarantined Fighter.update in 3 runs (~78–125s in). The baseline gate
  made ZERO worldJoint calls and still quarantined — the worldJoint hypothesis is
  WRONG; it's a latent intermittent engine defect (a 457s post-fix run did NOT
  quarantine). Separate from the #316 freeze fix. Evidence:
  `~/workspace/bannon-model-deform-fix/` (WORKLOG.md, harness/gate_baseline.log).
- Harness lesson: the old menu check false-passes on #bootScreen (position:fixed) —
  wait for it to LEAVE THE DOM. Playwright Chromium 1255 at
  `~/.cache/ms-playwright/chromium-1255/` (a disk-clear lane deleted it once; runs
  used Chromium 1200 via BANNON_CHROMIUM as fallback).

## 2K26 unpack state (record: `~/workspace/bannon-fitgirl-unpack/PROGRESS.md`)

- **~4.6% unpacked BY BYTES** (6.37 GB of 138.67 GB extracted + catalogued: bf00/bf01/
  bf02/bf03/bf50 — 5 of 14 CAKs). All 4 bins integrity-tested (fg-02/03/04 exit 0;
  fg-01 6/11 clean, bf51 corrupt as authored).
- Repack = 4 bins on the VM at `/data/2k/downloads/2k26fg/` (fg-01 61.9GB, fg-02
  27.9GB, fg-03 25.6GB, fg-04 322MB — fg-04 md5-verified, repack 100% complete).
- **bf51 GENUINELY CORRUPT in the repack as authored** (md5 matches — re-downloading
  won't help); bf52/60/61/80 sit behind it in fg-01's solid block, unreachable from
  FitGirl. Recovery = DODI 2K26 v1.06 repack (~100+GB, staged paused in qB, needs the
  expansion) or the pre-extracted hunt (arcade side, see `02-workstreams.md`).
- **fg-02 ALL CLEAN** (bf56 12.88GB, bf57 12.85GB, bf90 5.45GB) but NOT extracted —
  one unfiltered "x" (~2h, 31.18GB out, needs ~33G free; do NOT run 3 filtered runs).
  Expansion-gated.
- **bf100** (22.26GB, CLEAN) aborted on disk mid-run, re-queued post-expansion.
- fg-03 sound (27GB) + fg-04 exe (0.78GB) verified but not extracted — **now IN SCOPE**
  under Mars's 100% unpack target (2026-11-22 ~10:05), no longer a "separate decision."
- All stock wrestler .mcds live in the Tier 4 CAKs (bf51/52/56/57/60/61/80/90/100).
  Stock audit (PR #234): 936 charIds (535 named, 401 unnamed), ~474 persons, 40
  persona groups / 102 charIds. All four Foley personas in stock (Foley 144, Cactus
  Jack 245, Mankind 246, Dude Love 247) but their .mcds are in missing Tier 4 CAKs.
  Rey Fenix charId 1453 in data, model verified NEGATIVE in all accessible files.
  Rhino NOT in stock. D'Lo Brown IS in stock (char 1328), .mcd not located.
- GameDrive CAKs are SPARSE/INCOMPLETE (~12% downloaded, holes read as zeros) — do
  NOT delete without Mars's word (not in any repo).
- Unpacker: Wine + unarc_cmd.exe on the Oracle VM, one job at a time, tmux (nohup
  hangs SSH); output ALWAYS to a file. Tools on VM + workdir: stream-cak.sh,
  dump-cak-catalog.js, fitgirl-sequence.sh.

## Infrastructure

- **Oracle VM:** bannon-oracle-vm, E5 Flex AD-1, 2 OCPU/16GB, 200GB boot, Ubuntu
  24.04, public IP 132.145.194.139. SSH ONLY via the HTTP CONNECT tunnel:
  `ssh -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" -o IdentitiesOnly=yes
  -i ~/.ssh/id_ed25519 ubuntu@132.145.194.139`. rsync `-e ssh` needs the ABSOLUTE key
  path (`/home/hatch/.ssh/id_ed25519` — `~` expands to /root under rsync).
- OCI iptables REJECTs inbound except 22; 80/443 open (443 owned by ttyd — do not
  put anything else on 443); **8443 rule NOT added** (needs the Oracle console
  sign-in). rsync deploys need `--chmod=Du+rwx,go+rx,Fu+rw,go+r` (workspace files are
  mode 660/2770 — nginx can't read them otherwise).
- VM disk ~23G free (2026-11-22 ~10:03). `/data/2k` ~113G (FitGirl bins ~115G — do
  NOT delete bins without Mars's word). Runners oracle-bannon + oracle-ppp v2.338.2
  systemd. GitHub free Actions minutes ran out ~Nov 5, 2026.
- **Local disk:** workspace ~145G logical vs ~143G quota — ZERO headroom. The quota
  counts LOGICAL (uncompressed) bytes, not physical — measure with
  `du --apparent-size`, never df. `/tmp` is wiped repeatedly — never trust it for
  staging; durable kits go under `~/workspace/.sweep-staging/` or another workspace
  dir. setsid nohup does NOT survive runtime restarts — loop + relaunch only.
- **Git:** PAT = GITHUB_PERSONAL_ACCESS_TOKEN in `~/workspace/mpersona-scaffold/.env`
  (classic, repo + workflow, expires Nov 18, 2027). gh needs GH_TOKEN set explicitly:
  `source ~/workspace/mpersona-scaffold/.env 2>/dev/null; export
  GH_TOKEN="$GITHUB_PERSONAL_ACCESS_TOKEN"`. NEVER print the token. GitHub App
  connector CANNOT write to Bannon or create repos; REST/Data API with PAT can.
  GitHub code search is UNRELIABLE — verify file existence via the contents/tree API
  only. Snapshot-push 413s above ~3.5MB escaped — batch ≤~3MB. Blob API rejects ~99MB
  blobs (422) — use 25MB pieces. `gh api -f content=<base64>` fails on big files —
  build a JSON body file, use `gh api --input body.json`. `gh workflow run` fails
  outside a git repo — use API dispatch.
- **WWE-2k-repo:** https://github.com/mhvnsnt/WWE-2k-repo (private, live 2026-11-20).
  TWO-REPO ORDER: all 2K files go in BOTH repos. Its PR #1 still needs a merge.
- **Bannon is PRIVATE — do NOT make public** (leaked Telegram tokens ×3 + Firebase
  key in history; revoke via @BotFather + Google Cloud Console, owner-only).
- **Blender 4.0.2** post-reboot needs: XDG_RUNTIME_DIR=/tmp/xdg-runtime +
  `unset WAYLAND_DISPLAY` + LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/
  x86_64-linux-gnu, under `xvfb-run -a`, or it aborts (exit 134). `blender` on PATH
  does NOT survive a runtime restart — persistent copy is
  `~/workspace/bin/blender-4.0.2-linux-x64/blender`. Render scripts must use the
  absolute path + a per-output existence check.
