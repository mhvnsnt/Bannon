# Bannon — fixes authored the 2K way: record

Date: 2026-11-23. Author: fixes coordinator lane (two workers).
Status: **authored + headless-proven, workspace only — NOT live, NOT in the repo.**
The live build is still stale (5,614,597 B, 2026-11-22 16:49 GMT). Done means
visible at http://132.145.194.139/bannon/BANNON_v150.html — nothing here is done
until the deploy + phone check happen.

## The standing order (owner, 2026-11-23, blunt)

Stop doing it the amateur way — do it just like 2K does it, straight from their
code and files. We have it all decrypted, extracted, and deciphered, so use how
they do their stuff to fix the game. That order was passed to both authoring
workers and is the bar for every brick and patch below: **cite the actual 2K26
file/evidence, or mark the behaviour not-in-hand.** No re-invented fix dressed
up as the 2K way anywhere in this folder.

## Grounding — the honest picture

What we actually hold of 2K26: 52,119 files mapped, ≤1.8% extracted, ~0.2%
decoded. We hold decoded animation clips (quaternion + translation tracks),
motion-id → move-name tables (`clips-manifest.json`, 234 rows), Sdb strings,
move definitions, extracted GLBs with real textures and authored `_low`
variants, and per-move clip files.

**We do NOT hold 2K26's executable gameplay source or any decompilation of its
grapple state machine, hit detection, input buffering, locomotion state machine,
loader, streaming, shader/quality, lighting, or camera code.** Both workers
verified this in their passes and every brick/patch header says so where it
applies. Where 2K26 behaviour is not in hand, the fix is grounded in the
closest verified code we do hold and the header names it. The places a real
2K26 file *does* ground a fix:

- **Locomotion / root motion — CITED:** decoded clip `1145318C3C435AC2.json`
  (Powerbomb H-Bomb 1, motion 55252, 407 frames @ 60): `J_Root` translation
  travels ~38 cm across the clip while `J_Hips` translation stays constant at
  `[0, 6.4844, 0]` cm — direct file evidence that 2K26 stores displacement on
  the `J_Root` track and height/bob on the pelvis track. The locomotion brick
  copies that file structure. Measured: J_Root travel 0.3787 m, group moves
  exactly that per cycle (no skate).
- **Strike clips — CITED:** `clips-manifest.json` hashes for all 8 stock strike
  clips (chop 4662 → `17926A6CD2694320`, clotheslines 11704/18152/11706,
  running forearm 54, corner elbows 132/133, grounded kick 130).
- **Quality scaling — CITED:** 2K26 GLBs ship authored `_low` variants
  (`_rope_low` 81 tris vs `_rope` 4,064) — cheap variants where full is not
  needed. This is the precedent for the Lambert swap, the tier start, the
  shadow/caster cleanup, and the decimation steps.
- **Loading granularity — CITED:** 2K26 clips ship as individual per-move
  files (71.1 MB corpus) — the precedent for on-demand, per-move fetching.
- **Fighter target — CITED:** KOBRA at 18,000 tris / 1 mesh proves the 18k
  fighter target works.

Everything else is Bannon-side engineering on the closest verified evidence,
labelled as such in the headers. The 2.5 s wall-clock ceiling is the lane-3
value, **not** a 2K26 value. The entrance-compile timing is Bannon-side,
from PREWARM's own reasoning.

## What was authored

Folder: `~/workspace/bannon-fixes-2k26/`

### Playability — 6 bricks (`playability/`, notes: `PLAYABILITY_NOTES.md`)

| # | Brick | Bug it fixes | Proof |
|---|---|---|---|
| 1 | `_frag_BANNON_GRAPPLE_DELIVER.js` **v1.1.0** | ZONE called `_releaseSlam()` (silent no-op); delivery never touched the animation wire | ZONE-fire in carried state calls `grappleDeliver('signature', 0)`, leaves `grab` for `deliver`; NO auto-advance, NO auto-deliver (owner rule 2026-11-23 — hold ends only on ZONE or a struggle-out); clip wire plays attacker AND receiver for `coup-de-grace-2` |
| 2 | `_frag_BANNON_TOUCH_DELIVER.js` (installs FIRST) **v1.1.1** | `stepLift` rewrote `_liftMinT` every frame (gate never opens); no wall-clock ceiling; lift-time press swallowed, no buffer, no feedback | Buffered press stored + feedback, never auto-fired; gate opens in ALL lift cases A–G (never opened in B–G before); 2.5 s ceiling opens the BUTTON only (never delivers); sawtooth fix — `_liftMinT` stays 0 once it hits 0 |
| 3 | `_frag_BANNON_STRIKE_WINDOW.js` | Hit registered only inside a containment window — stepped over between frames at the owner's frame rate | Real `poseAttack` at sdt = 0.090, all 25 STRIKE_MAP moves: baseline **36/75**, fixed **75/75**, one fire per contact |
| 4 | `_frag_BANNON_ANIM_LIVE_STRIKE_CLIPS.js` (ANIM_LIVE v1.1) | No decoded 2K26 clip ever played for a button strike; `registerAll()`/`fire()` had zero callers | 8 stock strike clips registered by manifest hash, wired to corner/running/apron/grounded branches, registered at match load; 25 plain strikes stay procedural — never a chop for a jab |
| 5 | `_frag_BANNON_LOCOMOTION.js` (skeleton, on purpose) | No walk cycle — scalar integrator + frozen guard pose + oscillator feet | Root-motion math proven on the real powerbomb clip (0.3787 m travel, no skate); scan rejects powerbomb (6.78 s), `F3C1559342931F79` by hash, `GEN_` by name; with no resident loco clip it refuses gracefully and leaves the procedural guard alone |
| 6 | `_frag_BANNON_STRUGGLE_OUT.js` (lands WITH brick 1) | Held fighter had no way to fight out of a carry; AI victim could never break out in a non-Rapier session; victim mash dealt no HP damage | F1 victim mash is a real registerHit elbow/knee + strain; F2 passive accrual breaks the hold (frame 51); F3 AI victim breaks out on its own (~2.48 s, 7 struggle hits); F4 carrier cannot strike (hands occupied) — a face-button press delivers a move instead |

Test totals (run with `node`, 2026-11-23): main `test_playability_fixes.cjs`
**111/111 PASS** (was 89/89 — flipped A3/A5/A6 + new Section F); lane-1
repro verbatim **31/31 PASS**; flipped lane-1 **14/14 PASS** (was 13/13 —
flipped D2/D3); fixed lift harness **8/8 PASS**. Splice:
`splice_playability.py` (6 bricks) → `BANNON_v150.playability.html`,
6,549,088 B, sha256 `3db9c769…`, rerun is a no-op. All 6 fragments
`node --check` clean.

## Owner correction (2026-11-23 08:28–08:29 EST) — NO automatic delivery, EVER

The forklift hold is the point: carry the opponent around, maneuver them,
they fight/struggle out of it. **The hold NEVER delivers on its own. The
player delivers only by pressing ZONE. Do not add parts the owner didn't
ask for.** Changes made in this staging pass:
- **Grapple-deliver v1.1.0:** player auto-advance + 3 s no-input
  auto-deliver + wall-clock force-open STRIPPED (whole `installUpdateWrap`
  removed, `AUTO_DELIVER_GAME_S` removed). The AI path (`poseGrab`) still
  auto-delivers — the AI is not changed; only the player mirror is gone.
- **Touch-deliver v1.1.1:** the 2.5 s ceiling stays — it only opens the
  BUTTON so it can be pressed, never delivers. The buffer is remembered +
  acknowledged, NEVER auto-fired (only the buffer half of the punch-buffer
  shape was borrowed, not the auto-fire half). v1.1.1 also fixes a sawtooth
  the flipped tests exposed: `_liftMinT` bounced 0 → 0.68 → 0 and the gate
  never stayed open (the old auto-advance had masked it); the clamp now
  holds it at 0.
- **Struggle-out (new Brick 6):** the hold's other half. The HELD fighter
  hits/kicks the CARRIER while struggling out; the carrier's options stay:
  move/maneuver, deliver via ZONE. Nothing else. Carrier strikes during a
  carry are NOT in scope (they would need extra inputs beyond the face
  buttons, which deliver) — possible later addition only.
- **Hands principle (owner's reasoning, governing for ALL "strikes during
  a move" work):** a fighter can only strike with a hand that is FREE.
  During a two-handed carry/hold, the carrier's hands are occupied, so the
  carrier cannot strike — the held fighter's hands are free, so they
  hit/kick the carrier while struggling out. If a carry or move leaves one
  hand free, that free hand could strike — edge case / possible later
  addition, do not build now. Hands-occupied = no strike, free hand = can
  strike.
- **Tests flipped:** A3/A5/A6 + D2/D3 (updates alone never deliver; a fresh
  press after the gate delivers; no-input hold never auto-delivers; hold
  persists until ZONE or struggle-out), plus new Section F (F1–F4
  struggle-out). Main 89/89 → 111/111; flipped lane-1 13/13 → 14/14.

Forklift carry preserved in bricks 1–2: delivery fires FROM the carried state,
`craneLift`/`craneTwist`, `grappleVariant`, `_releaseSlam` steering, and
carry-walk untouched.

**Correction to the original brief (flagged, not papered over):** the brief said
`fire('kyle-fletcher-scoop-slam')` should play attacker AND receiver. It can't
— the seam's `FK_RECEIVERS` has exactly 2 entries (`coup-de-grace-2`,
`rope-walking-coup-de-grace`, both hash `44702D8ACFA6B6F9`); the scoop-slam has
NO FK-evidenced receiver, so `fire()` plays attacker-only and records the
refusal (test D3 asserts that). Faking a receiver would be the amateur move
the owner banned. The wire is proven on `coup-de-grace-2`. FK-evidencing the
scoop-slam receiver is a decode task (gating item 4).

### Performance — 9 patches + PWA files + 5 step docs (`performance/`, notes: `PERFORMANCE_NOTES.md`)

| Fix | Bug (measured) | Patch / step | Proof |
|---|---|---|---|
| P0-1 dedupe GLB | First bind 62.9 s; same URL twice at identical ms; stale guard discards the finished parse | `_frag_P0-1_DEDUPE_GLB.js` | Headless dedupe matrix 7/7. Live: first bind target seconds |
| P0-2 roster preload kill (streaming) | 105 GLBs / 1,023.6 MB serial-parsed from 3 s after load | `_frag_P0-2_STREAMING_PRELOAD.js` (menu pair + next-match pair max, rest on pick only) | Headless queue matrix 4/4 (0 of 105 roster URLs in queue). Live: 0 roster GLBs in 60 s on menu |
| P0-3 Lambert swap | POTATO still 1.4 FPS, 815 Standard materials; swap refuses map-carrying materials — the FPS killer | `_frag_P0-3_LAMBERT_SWAP.js` (text edit deleting the refusal; fighters stay PBR) | Headless swap matrix 5/5. Live: non-fighter Standard → ~0 at POTATO |
| P0-4 tier start | Phones could climb to MEDIUM/HIGH; no `(pointer: coarse)` check; composer ratio never verified settled | `_frag_P0-4_TIER_START.js` (+ `checkComposerSettled()`) | Headless tier matrix 6/6. Live: no FULL-tier frames on touch; composer settles at 1.0 |
| P1-6 crowd impostors | Crowd 203,355 tris; ~570 KB/frame instance upload | `_frag_P1-6_CROWD_IMPOSTORS.js` (far fans r > 16 m → 2-tri billboards; bob 30 Hz) | Headless projection 5/5 (low 203,355 → ~58,720). Live: census + wide-shot look-check |
| P1-10 shadow/casters | 449 casters; 2048² PCFSoft every frame; `frustumCulled=false` on loaded GLBs | `_frag_P1-10_SHADOW_CASTERS.js` (8 text edits; 2048 → 1024; casters fighters + ring only) | Headless caster matrix 7/7. Live: `BANNON_PERF.report()` + census |
| P1-11 warm off bell | 240 fetches / 30 s; compile at bell + 4 watchers; 2.08 MB roster JSON eager | `_frag_P1-11_WARM_OFF_BELL.js` (compile in entrance + one settle; warm scoped to the two fighters; roster JSON deferred) | Headless warm-scope/budget 3/3. Live: fetches 240 → <40 in first 30 s |
| P2-12 real PWA | sw.js 404; manifest link = 4.48 GB deploy inventory | `sw.js` + `bannon.webmanifest` + `_frag_P2-12_PWA_REGISTER.js` | Headless: manifest parses, precache verified, no roster GLB precached. Live: repeat-visit load, install prompt, offline shell |
| P2-15 camera (phones) | Composer up to 2.5× linear; FULL→POTATO is 82% fewer post pixels, 6.7× FPS | `_frag_P2-15_CAMERA_PHONE.js` (pr 1.0, shadows/bloom off, broadcast grade KEPT, far 100 → 40) | Headless phone-settings matrix 2/2. Live: `?perf` FPS + palette look-check |

Test totals: `node test_performance_fixes.cjs` **43/43 PASS**;
`splice_performance_fixes.py` **24/24 text edits applied ×1**, 9/9 fragments
`node --check` clean, 9/9 markers ×1. Proof output:
`BANNON_v150.perffix.html`, 6,519,773 B, sha256 `b1ea01e7…`.

VM / merge-job step docs (NOT connector pushes — binary or server config):
`steps/STEP_P1-7_BARRICADE_ROPES.md` (barricade 48,448 → ~8k; rope → ~1k/span;
ring → ~40k), `steps/STEP_P1-8_ARENA.md` (233,531 → ~30k, 0 skinned),
`steps/STEP_P1-9_FIGHTERS.md` (Locomotive 61,277 → 18,000; fighters+ref ≤54k),
`steps/STEP_P2-13_COMPRESSION.md` (WebP + meshopt; VIPER −80% is a precedent,
not a promise), `steps/STEP_P0-5_NGINX.md` (gzip/Brotli + Cache-Control — VM
config, not a merge file).

Premise corrections found by the performance worker (brief vs real code):
phones ALREADY open at POTATO and climb only after >48 FPS for 6 windows;
crowd `update()` ALREADY flags only visible banks and arms already update at
30 Hz; `BANNON_WARM` ALREADY scopes to the match. The patches close the
remaining gaps (no coarse-pointer check, no phone climb cap, no composer
settle verification; bob writes every frame; global combat-map sweeps;
PREWARM still compiles at the bell). `SIM_PACE = 1.8` was NOT touched —
it belongs to the playability lane.

## Streaming (owner rule, 2026-11-23)

Loading/rendering/storage must work the cloud/server way like 2K26 — all files
stay in the game, nothing pulled in or rendered all at once. The phone pulls
only the match's two fighters + the arena + the clips in play; everything else
streams on demand.

**`~/workspace/bannon-2k26-streaming.md` DOES NOT EXIST** (checked 08:06 EST
and again during authoring). The streaming lane's record is the authority once
it lands. The loading patches (P0-2, P1-11, P2-12) follow the STATED on-demand
principle as ONE design — server store → pull the match set → cache it →
never preload the roster — and do NOT invent a 2K26 streaming behaviour.
**RECONCILIATION OWED:** when the streaming record lands, re-check P0-2,
P1-11, and P2-12 against it. If it contradicts any patch, the streaming record
wins and the patch is revised.

## Bug → grounding → brick → proof (full map)

| Bug | 2K26 grounding | Brick / patch | Proof |
|---|---|---|---|
| ZONE deliver is a silent no-op | NOT IN HAND (grapple state machine). Engine contract held | Grapple-deliver (playability 1) **v1.1.0** | 111/111; ZONE-fire → `grappleDeliver`, `grab` → `deliver`; NO auto-delivery ever |
| Lift-time press swallowed, no buffer, no auto-advance | NOT IN HAND (input buffering). Engine's own `_punchBuffer` (L39678–39712, buffer half only — NOT the auto-fire half) + `execGrappleMove` 12,000 ms ceiling precedent | Touch-deliver (playability 2) **v1.1.1** + Grapple-deliver | 8/8 lift harness; gate opens in A–G; 2.5 s ceiling at 1 FPS opens the BUTTON only |
| Held fighter cannot fight out of a carry; AI victim never breaks out (non-Rapier) | Engine mash + strain-break code held (`playerAttack` ~L15019, `stepGrapple` ~L15895, poseGrabbed ~L31979); AI cadence is a Bannon design decision (no engine precedent) | Struggle-out (playability 6) — lands WITH brick 1 | F1–F4; F2 break at frame 51, F3 AI break ~2.48 s, F4 carrier cannot strike |
| Strikes stepped over between frames (36/75 land) | NOT IN HAND (hit detection). Tekken `.tkmvst` hit frames as timeline points (structural parallel) | Strike-window (playability 3) | 75/75 at sdt 0.090, one fire per contact |
| Strikes stepped over between frames (36/75 land) | NOT IN HAND (hit detection). Tekken `.tkmvst` hit frames as timeline points (structural parallel) | Strike-window (playability 3) | 75/75 at sdt 0.090, one fire per contact |
| No 2K26 clip plays for a button strike; `registerAll` never called | CITED: `clips-manifest.json` hashes (8 stock strike clips) | Strike-clips / ANIM_LIVE v1.1 (playability 4) | 8/8 manifest rows; 0 fake entries in-sandbox (clips fetch live) |
| No walk/run/idle; body slides in frozen pose | CITED: powerbomb clip `J_Root` travel 0.3787 m (root motion = group) | Locomotion skeleton (playability 5) | Root-motion math exact, no skate; refuses honestly with no clip resident |
| Duplicate GLB request, first bind 62.9 s | NOT IN HAND (no 2K26 loader code). Closest: per-move clip files + `__glbCache` | P0-1 | 7/7 dedupe matrix |
| Roster preload 105 GLBs / 1,023.6 MB | NOT IN HAND (no 2K26 streaming code; record missing). Closest: per-move clip files + `__glbCache` | P0-2 | 4/4 queue matrix |
| Lambert swap refuses map-carrying materials (POTATO 1.4 FPS) | NOT IN HAND (no 2K26 shader code). Closest: authored `_low` GLB variants | P0-3 | 5/5 swap matrix |
| Phones start high / climb uncapped / composer ratio unverified | NOT IN HAND (no 2K26 quality table). Closest: `_low` variants | P0-4 | 6/6 tier matrix |
| Crowd 203,355 tris + per-frame buffer upload | NOT IN HAND as a 2K26 behaviour. Closest: measured 2K19 bowl profiles | P1-6 | 5/5 projection (→ ~58,720) |
| 449 casters, 2048² PCFSoft, culling off | NOT IN HAND (no 2K26 lighting config). Closest: `_low` variants + engine tier table | P1-10 | 7/7 caster matrix |
| Compile + clip warm at the bell; 240 fetches / 30 s | MIXED: per-move granularity IN HAND; compile timing NOT IN HAND | P1-11 | 3/3 warm-scope/budget |
| No PWA (sw 404, manifest = deploy inventory) | NOT APPLICABLE (web-platform, not a 2K behaviour) | P2-12 (sw.js + manifest + register) | Manifest parses; precache verified |
| Composer 2.5× linear, bloom/shadows on phones | NOT IN HAND (no 2K26 camera config). Closest: broadcast-grade pass (kept) | P2-15 | 2/2 phone-settings matrix |
| Barricade/ropes/arena/fighters tri counts | IN HAND: `_low` variants; KOBRA 18k proof | Steps P1-7/8/9 (VM/merge-job) | Census + look-check (live) |
| No compression; raw float32 GLBs | IN HAND for files; NOT IN HAND for any 2K26 compression setting | Step P2-13 (VM/merge-job) | `--gate` + census programs <60 |
| `.js`/`.json` never gzipped; no Cache-Control | NOT APPLICABLE (server config) | Step P0-5 (VM config) | curl gzip check; repeat-visit 304s |

## What is still gated (missing decodes / files — not faked)

1. **2K26 spinebuster decode + receiver** — no spinebuster move id in the seam
   at all. Delivery works through bricks 1–2 with the procedural/AKI fallback,
   honestly labelled. Needs: find it in the remaining 2K26 banks (29 of 78 not
   yet wired), add to seam `MOVES` `status:'decoded'`, FK-evidence its receiver
   the way CDG2's was done.
2. **Plain jab/cross/kick 2K26 extraction** — no decoded 2K26 clip exists for
   ANY of the 25 everyday button strikes (5,890 banks unextracted). The 25
   keep procedural pose + strike-window brick until the batch lands.
3. **2K26 walk/run/idle identification** — no verified clip exists. Resolve
   the motion-id → move-name join, or run `scanLoopCandidates()` over the 959
   decoded clips; land three clip JSONs + manifest refresh. Locomotion brick
   stays a refusing skeleton until then.
4. **FK receivers for grapple moves** — the seam's `FK_RECEIVERS` has exactly
   2 entries (both CDG2/Rope Walk, hash `44702D8ACFA6B6F9`). The grapple clip
   map stays empty until a grapple-position move gets an FK-evidenced receiver
   (scoop-slam first).
5. **Deploy files** — the 137 mod clip JSONs are 404 on live today; the 8
   stock strike clip JSONs are 200 on live but not in this sandbox. Both ride
   the deploy.
6. **Streaming record** — `bannon-2k26-streaming.md` LANDED 2026-11-23
   08:15 EST; reconciliation DONE (staging lane, write-up in
   `performance/PERFORMANCE_NOTES.md` §1): P0-1, P0-2, P0-3, P0-4, P1-6,
   P1-10, P2-15 FOLLOW; P1-11 MOSTLY FOLLOWS (one flagged gap: the settle
   compile is timed, not bell-gated — follow-up for the fixes lane);
   P2-12 FOLLOWS after the sw.js pinning fix; P2-14 is MISSING (owed, not
   authored here); M-1b crowd swap is OPEN (menu lane + fixes lane).
7. **VPW2 IK retarget + root-motion re-conversion** — gates ANY VPW2
   locomotion (phase 2). Not blocking the 2K26 locomotion fix.

## Landing — what the merge job still owes

**These fixes are NOT in any pushed bucket yet — they are STAGED as the
fixes bucket** (`~/workspace/bannon-424-merge-prep/buckets/FIXES/`, 35 files,
397,830 B + paths manifest, push-ready; repo-variant splice scripts + tests derived
by `bannon-fixes-2k26/make_repo_variants.py`). Buckets A and C were pushed
2026-11-23 (A: commit `20ded942`, C: commit `cc12d566`); Bucket B + the
workflow file were still pending at authoring time. The fixes bucket pushes
after Bucket B, model_sources.json (own call), Bucket D (Tripo inventory),
and the Bucket D follow-up (attire order rule) — workflow file LAST. The
merge job runs both splice scripts against the merged engine BEFORE the
rebuild (`splice_playability.py`, then `splice_performance_fixes.py`),
in place; the combined splice is proven in the workspace
(`bannon-424-merge-prep/combined-proof/`, 6,622,245 B, sha256 `0b8a058b…`,
16/16 markers ×1, 25/25 text edits ×1, tests 111/111 + 14/14 + 8/8 +
45/45 on the combined engine).

Open items for the merge lane (not resolved here):
- The two splice scripts were each proven against the anim-live engine
  separately (playability 6,529,538 B; performance 6,519,773 B). **A combined
  splice (both sets of bricks on one engine) has NOT been run** — run it in
  the merge job and verify both marker sets ×1 with no anchor collisions.
- Merge-job manual steps from PERFORMANCE_NOTES.md §5: P1-6 bob-section
  30 Hz wrap + billboard material wiring; P1-11 gating edits for
  `mdickie_moves.json` (L42575) and `move_variants.json` (L51924); P1-10
  classification of the L48534 traverse; P2-12 sw.js precache vendor paths
  + manifest icon sizes on the VM + `/bannon/` scope; verify tool paths
  (`optimize_gltf`, `decimate_rigs.cjs`, `ring_2k_truth.cjs`) exist on the VM
  — fail closed if absent.
- The workflow file (merge-424.yml, not yet pushed at authoring time) must
  include the fixes' splice step, or a follow-up workflow/push must carry it.

**First to land:** the touch-deliver + grapple-deliver pair together (one fix
split across two bricks, install in that order — they unblock the owner from
finishing a single move), alongside P0-1 + P0-2 (the minutes-to-seconds load
fix). The strike-window brick rides the same splice; strike clips and
locomotion follow once their files/decodes land.

## Proof still owed (live — DONE only when seen)

- Fresh `phone_play` census on the VM (settles the 60,939-tri remainder, real
  program count, tier step-down) + owner's phone `?boottime` / `?perf`.
- Targets, all together: first input <30 s; sustained ≥30 FPS at LOW/POTATO;
  census ≈154k; programs <60; repeat-visit load uses cache (SW).
- Live-match proof at the live link: spine buster GRAB → hoist → forklift
  carry → ZONE deliver lands, opponent down, attacker recovers; buffered
  lift-time press is stored + acknowledged, and a fresh press after the
  gate delivers; no-input hold NEVER delivers on its own (persists until
  ZONE or a struggle-out); held fighter struggles out with hits/kicks on
  the carrier; carrier cannot strike during a carry; jab/cross/kick land
  damage at the owner's frame rate; corner chop plays the 2K26 chop; running
  lariat plays a 2K26 clothesline; walk/run/idle read as real 2K26 gait
  (after gating item 3). Record video.
