# Handoff — Web Upgrade: Redeploy (PRs #150–#153 into the live game)

**Lane:** redeploy. **Date:** 2026-11-20 (00:03–06:40 EST). **Agent:** redeploy subagent (parent: web-upgrade coordinator).
**Live game:** http://132.145.194.139/bannon/ (game: `BANNON_v150.html`), nginx on Oracle VM `bannon-oracle-vm` (132.145.194.139), served from `/var/www/bannon/`.
**Repo:** `mhvnsnt/Bannon` (private). **Nothing was pushed to any branch. Nothing was merged into any remote branch.** The merge lives only on the VM.

## TL;DR

All four open PRs are now in the DEPLOYED game. Merge was clean (4/4, zero conflicts). Syntax 226+218 blocks / 0 failures. models_verify 5/5. Two full 56-check phone playtests: **55/56 both times** — the only failing check is "ropes straight in-fight", which I proved is a **real regression introduced by PR #152's engine fixes (E1–E4)**: the old engine keeps ropes clean for a full 150 s fight; the redeployed engine tangles a rope in every fight and (with the new clips) never recovers. It is visible in the game (a rope hangs diagonally across the ring — see `evidence/run2-05-fight-mid.png`). **Recommendation: the retarget lane must fix E1–E4 (prime suspects E1 poseGuard gate + E2 spring tightening) before this deploy is called done.** I did NOT roll back — that decision belongs to the coordinator / Mars; rollback is one command away (see below). Everything else the four PRs promised is verified live: Theory as herself, load gate + chip, parse cache, Gore launch, gamefeel brick present.

## 1. Local merge (VM only, never pushed)

- Clone: sparse partial (`--filter=blob:none`) at `/home/ubuntu/bannon-redeploy`, branch `muse/web-upgrade-redeploy-local`, base `muse/web-upgrade @ c84407a0`. Trust check done first: only `.sample` hooks, no `.gitattributes` filters; `core.hooksPath` set to `/dev/null` for the merge.
- Merges, in order, all **clean, zero conflicts** (the expected gamefeel/load-gate end-of-file conflict did not happen — git auto-merged both bricks):
  - `muse/web-upgrade-theory-model @ 8f68e07` (PR #150) — clean, 13 files, +924/−28.
  - `muse/web-upgrade-physicspull @ e43f23f` (PR #151) — clean, 15 files, +3,503/−20.
  - `muse/web-upgrade-retargetfix @ 0f6ed999` (PR #152) — clean, 51 files, +1,006/−64.
  - `muse/web-upgrade-loadorder @ 1c17f1b` (PR #153) — clean, 19 files, +3,744/−82.
- Diff vs deployed base `6eec7cde`: **99 files, +10,236/−194** (full list: `/home/ubuntu/redeploy-diff.txt` on the VM).
- Brick order verified in both engine files: existing bricks → `BANNON_GAMEFEEL` → `BANNON_LOAD_GATE` at end of file; load-gate early half before init.
  - `BANNON_v150.html` (65,844 lines): GAMEFEEL 65210–65559, LOAD_GATE 65564–end, early half line 552.
  - `BANNON_v150.src.html` (63,156 lines): GAMEFEEL 62522–62871, LOAD_GATE 62876–end, early half line 505.
- Verification before deploy: `tools/loadorder/syntax_sweep.py` → **226 + 218 inline blocks, 0 failures**; `tools/harness/models_verify.cjs` → **5/5** (THEORY: rigged GLB, height 1.757 m vs 1.70 target, 22 bones, 19 mapped joints; log `/home/ubuntu/models_verify.log`).

## 2. Incremental redeploy (51 files + 46 gzip twins)

VM disk was 4.2 GB free — a full 3.4 GB rebuild did not fit, so only changed runtime files were rsynced (log: `/home/ubuntu/bannon-redeploy-deploy.log`). Deploy mapping follows `tools/hosting/build_deploy_tree.py` on the #154 branch (deploy tree mirrors repo paths).

**Deployed (51 files, 36.7 MB):**
- `BANNON_v150.html` (4,365,603 bytes, sha256 `a7b0bd91ee1ec6f0…`)
- `assets/characters/theory/theory_attire01_rigged.glb` (31,377,772 bytes, NEW)
- `assets/vendor/SkeletonUtils.js` (12,211 bytes, NEW — load-gate clone helper)
- `roster.json`, `src/data/model_sources.json`
- 46 regenerated AKI clips under `assets/moves/clips/` (ANGLE_SLAM, ANKLE_LOCK ×6, FROG_SPLASH ×5, GERMAN_SUPLEX_PIN ×8, LOU_THESZ_PRESS, PILEDRIVER, ROCK_BOTTOM, ROLLING_GERMANS ×4, SENTON_SPLASH, SPEAR ×2, SPINEBUSTER ×2, SPINNING_HEEL_KICK, STANCE, STUNNER ×2 — full list in `/home/ubuntu/redeploy-files.txt`)

**Deliberately NOT deployed** (per the builder + live tree): `BANNON_v150.src.html` (dev snapshot, never served), `src/data/roster.json` (builder ships only root `roster.json` + `src/data/model_sources.json`), all `tools/` + `docs/` + `visuals/` changes.

**.jgz twins:** all 46 regenerated clips got fresh deterministic gzip twins (`mtime=0`, same logic as the builder), 0.18 MB total. Verified: served `AKI_SPEAR_P1.json.jgz` decompresses to sha256-identical bytes vs the repo clip.

**Manifest updated:** `files` 3297 → 3299 (+2 new files), `total_bytes` 3,593,973,792 → 3,625,415,251, engine sha256/bytes refreshed.

**Serve checks (all HTTP 200):** engine (contains `BANNON_LOAD_GATE` ×6, `BANNON_GAMEFEEL` ×20), clip `.jgz`, Theory rigged GLB (full 31,377,772 bytes), SkeletonUtils.js, roster, model_sources, landing page, arcade root. Nginx config untouched; arcade unaffected (its check passes in both playtests).

**Rollback:** live run-8 engine backed up at `/home/ubuntu/BANNON_v150.html.run8-backup` (sha256 `d50844dc…`, matches the run-8 manifest). Old clips are in git at `6eec7cde`. Full rollback = restore engine + 46 clips + regenerate their twins + restore roster/model_sources + manifest — all scriptable from `/home/ubuntu/redeploy-files.txt`.

## 3. Play tests (deployed URL, 390×844 touch, both runs)

Harness: `/home/ubuntu/bannon-playtest/tools/harness/hosting_playtest.cjs`, `BANNON_PROXY=direct BANNON_SKIP_SELECT=1`, chromium-1255.

| | Run 1 (redeploy) | Run 2 (re-run) | Run 8 (baseline, old deploy) |
|---|---|---|---|
| Result | **55/56** | **55/56** | 56/56 |
| Failing check | ropes straight in-fight (rope 10, maxAdjY 0.726, maxDisp 6.68) | ropes straight in-fight (rope 0, maxAdjY 1.251, maxDisp 4.871) | — (run 7 failed the same check pre-redeploy: 0.499/2.909) |
| Page errors | **685** (all one Rapier message — see §4) | **0** | 0 |
| Failed requests | 597 | 599 | 608 |
| First-boot load | 10,834 ms / bricks 12,773 ms | 11,436 ms / bricks 13,806 ms | 9,619 ms / bricks 16,889 ms |
| Evidence | `dist/playtest/hosting_1795151408084/` | `dist/playtest/hosting_1795153895335/` | `dist/playtest/hosting_1795141975396/` |

Both redeploy runs pass everything else, including: G9 Gore check ("Gore clip drove attacker + receiver in step — spear x2 recv x2"), all spawn checks (WILDEBEEST / PERK_SPANGLED / STONE_CORE / O_GODD_DAMME / YUKIHYO / PANTERA with real non-procedural bodies), iframe/HUD bridge phase, arcade-root regression check. Videos: `playtest-match.webm` in each evidence dir (run 1: 20.5 MB, 293 s).

## 4. The two anomalies — investigated, not just reported

### 4a. Rope tangle — REAL REGRESSION from PR #152 (E1–E4). User-visible.

The playtest samples the rope metric once per fight, so I ran a settle probe (same metric every 10 s over a 150 s PANTERA vs BANNON fight) under four conditions:

| Condition | Result |
|---|---|
| OLD engine + OLD clips (run-8 backup, served locally) | **Clean all 15 samples**: maxAdjY 0.047–0.077, maxDisp ≤ 0.36. 0 page errors. |
| NEW engine + NEW clips (deployed) | Rope 1 explodes at ~52 s (maxAdjY 1.04, maxDisp 11.0) and **never recovers** (stuck ~0.4–0.86 / 9.05 for 2 min). |
| NEW engine + OLD clips (bisect) | Rope 2 tangled by first sample (~28 s: 0.901/2.5) but **recovers** over ~2 min (ends 0.078/0.10). |
| NEW engine + NEW clips + `GAMEFEEL_DI06=false` | Rope 8 explodes at first sample (maxAdjY 6.345, maxDisp 28.5), **never recovers** (~1.9/2.8). DI-06 exonerated. |

Elimination chain: the trigger is in the **engine files** (new engine + old clips still tangles); it is **not DI-06** (disabled → still tangles); it is **not the load gate or Theory** (neither makes any Rapier call — verified by grep); the gamefeel brick's remaining parts touch no physics bodies (hit-stop/trauma are camera/freeze; slow-mo only scales dt during finisher-KO, and no KO happened). **Prime suspect: E1–E4** — most likely **E1** (poseGuard gate: clip targets now flow unguarded in `walk` states, which is what entrances are) and/or **E2** (Spring3 tightening: stiffer springs → bigger impulses). The new clips worsen recovery (permanent 9 m tangle vs healing in ~2 min with old clips) — secondary factor, same PR.

Visible impact: in re-run frame `05-fight-mid.png` a rope hangs diagonally across the ring apron for the whole fight. Mars will see this. Logs: `/home/ubuntu/bannon-playtest/probe-rope-settle*.log`, `/home/ubuntu/bannon-playtest/probe-rope-settle*.json`; A/B mirrors at `/home/ubuntu/bannon-ab-old` (old engine) and `/home/ubuntu/bannon-ab-neweng-oldclips` (bisect) — small (symlink farms, 14 MB each), left in place for the fix lane.

### 4b. Rapier page-error storm (685) — intermittent, NOT reproduced.

Run 1 logged 685 identical page errors: `recursive use of an object detected which would lead to unsafe aliasing in rust` (a Rapier/wasm-bindgen borrow error). It did **not** reproduce: run 2 had 0, and four focused probes (boot/menu/fight with in-page stack capture; preload ON vs OFF A/B — no difference; 4-fighter spawn cycle incl. THEORY) all had 0. One early dense-evaluate probe saw 35, first at boot. No stack was ever captured (the error objects carry none). Neither new brick calls Rapier directly. Best current read: an intermittent bad-physics-state event, possibly in the same family as the rope blow-up (run 1 had both; run 2 had the tangle but 0 errors, so they are not directly coupled). **Not blocking, but the fix lane should watch for it** — if it recurs with the rope fix in place, it is a separate bug. Probes: `/home/ubuntu/bannon-playtest/tools/harness/probe_*.cjs` (VM-local scratch, not repo code), logs `probe-*.log`, JSONs `probe-*.json`.

## 5. Proof captures (four PRs live)

Captures (a)–(c) ran against a **mirror** at `/home/ubuntu/bannon-redeploy-mirror`: byte-identical merged engine + the **live deployed assets via symlink** (the capture scripts boot from a local repo dir, so the mirror serves the deployed bytes). The playtests + videos ran against the live URL directly.

- **(a) Load order** — `loadorder_verify.cjs --tag redeploy`: **PASS** — "both phases bound real models; procedural never visible". Select: BANNON (`BANNON_rigged.glb`) + VIPER bound in 5,686 ms, 19 mapped each, `segVis 0`, `procVisible false`. Match: bound in **744 ms from cache** (parse cache working). Frames: `loadorder_redeploy_select_early.png` (select screen + `LOAD MOCAP` chip), `loadorder_redeploy_select.png`, `loadorder_redeploy_match.png`; report `loadorder_report_redeploy.json`. The playtest video also shows the select screen with `PANTERA — LOADING MODEL…` / `BANNON — LOADING MODEL…` and MODEL: `Procedural (legacy)` as an opt-in choice (see `evidence/video-t200.jpg`).
- **(b) Theory** — `capture_spawn.cjs --key THEORY`: bound `assets/characters/theory/theory_attire01_rigged.glb`, 22 bones, 1 skinned mesh, 19 mapped, 0 page errors. The phone-size frame was poorly framed (default camera, Theory at the edge), so a landscape retake was shot: **`redeploy2_THEORY.png`** — Theory clearly visible center-ring in black goth attire ("THEORY — The Goth Valet"), unmistakably not the shared male brawler body. Sidecar `redeploy2_THEORY.json`.
- **(c) Gore / retarget** — `capture_gore_retargetfix.cjs` (phase-posed, WILDEBEEST vs BANNON): **15/15 shots, exit 0, `proc=none` throughout**. Phase log: attacker runs in (ax −2.20 → 1.70), contact at phase 0.42, receiver driven back (rx 2.20 → 2.45) with pelvis peak **0.915 m at phase 0.84** — a launch, not a standing clinch. Frames `gore-redeploy/gore-f00.png` … `gore-f14.png`; sequence strip `evidence/gore-sequence-strip.jpg` (f00/f06/f10/f12/f14). The playtest's own G9 check also passed on the live URL. Honest note: at the locked FREECAM angle the vertical launch is subtle in any single still — the phase log + G9 check are the quantitative proof.
- **(d) Fight + video** — playtest videos (boot + full match, phone size): run 1 `dist/playtest/hosting_1795151408084/playtest-match.webm` (293 s), run 2 `dist/playtest/hosting_1795153895335/playtest-match.webm`. Extracted frames `evidence/video-t*.jpg`. Game-feel is in the motion (hit-stop/trauma/slow-mo), not a still — the video is the proof; the brick's presence is verified in the served bytes (§2).

Local evidence copies: `~/workspace/bannon-upgrade-redeploy/evidence/` (frames + strip, 9.1 MB). Videos stay on the VM (20 MB each) — see paths above. VM originals: `/home/ubuntu/bannon-redeploy-mirror/visuals/` (captures) and `/home/ubuntu/bannon-playtest/dist/playtest/hosting_*/` (playtests).

## 6. Cleanup / state left behind

- **VM git credentials deleted and verified gone** (`/home/ubuntu/.git-credentials` removed; global credential helper unset). Local `~/.git-credentials-bannon` untouched. Token never printed.
- No stray servers or harness processes left running (A/B `http.server` instances killed after use).
- Left on the VM (intentionally, for the coordinator/fix lanes): `/home/ubuntu/bannon-redeploy` (the local-only merge, 1.3 GB, branch `muse/web-upgrade-redeploy-local` — **never push**), `/home/ubuntu/bannon-redeploy-mirror` (32 MB), `/home/ubuntu/bannon-ab-old` + `/home/ubuntu/bannon-ab-neweng-oldclips` (A/B mirrors, 14 MB each), `/home/ubuntu/BANNON_v150.html.run8-backup`, all probe/capture scripts + logs in `/home/ubuntu/bannon-playtest/`, deploy log `/home/ubuntu/bannon-redeploy-deploy.log`, merge log `/home/ubuntu/bannon-redeploy-merge.log`.
- VM disk: 2.8 GB free. Local workdir: `~/workspace/bannon-upgrade-redeploy/` (scripts, reference clone `bannon-ref/`, this doc, `evidence/`).
- **Local disk quota blocked all local writes for ~40 min mid-task** ("Disk quota exceeded" despite 48 GB free per `df` — a quota, not a full disk; other lanes hold ~140 GB). It cleared on its own. Scripts written during the blockage were created directly on the VM instead; nothing was lost.

## 7. Open items for the coordinator

1. **Rope regression (PR #152, E1–E4)** — the one real blocker. Retarget lane to fix; re-run the rope settle probe (`probe_rope_settle.cjs` vs the deployed URL) to confirm before calling the deploy done. Suspects in order: E1 poseGuard gate in walk/entrance states, E2 spring tightening, E3 model-Y follow, E4 `_calm`.
2. **Decide on rollback vs. ship-with-known-issue.** The game is playable and everything else passes, but a rope hangs diagonally across the ring in every fight. Rollback is ready (§2) if Mars would rather have the clean old ropes than the four PRs while E1–E4 is fixed.
3. **Rapier error storm** — watch item (§4b). If it recurs after the rope fix, it is a separate bug.
4. **PR review still pending with Mars** — nothing here changes that: no branch was pushed or merged remotely. The deployed game is a deploy artifact of the local merge, not a branch state.
5. The playtest's own Gore frames (08–10) are byte-identical (frozen at ~1 fps SwiftShader during entrances) — the phase-posed capture is the real Gore evidence, not those three frames.
