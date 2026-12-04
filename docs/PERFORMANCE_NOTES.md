# Bannon performance fixes — per-patch notes

Date: 2026-11-23. Author: performance-fixes lane. Workspace only — no repo
writes, no pushes, no merges, no redeploys. Nothing here is live. The live
build is still 5,614,597 B, 2026-11-22 16:49 GMT.

Base engine verified against: `~/workspace/bannon-animations-live/BANNON_v150.animlive.html`
(6,447,335 B, sha256 `ea566b3e…`). Every anchor below is a line number in THAT
file, verified by grep/read in this pass — no symbol was guessed.

## 0. Grounding bar (owner standing order, 2026-11-23)

Every fix must come from 2K26's actual code and files that we hold, or say
plainly that the behavior is NOT in hand and name the closest verified code.
What we actually hold (checked this pass):

- **IN HAND:** decrypted Sdb ENG strings (`bannon-cas-sdb-eng.json` —
  commentary/UI strings, NOT loader/graphics/streaming settings); extracted
  2K26 GLBs with real embedded textures + authored low variants (`_rope_low`
  81 tris vs `_rope` 4,064; `_low` meshes; GI proxies stripped at load —
  lane B §1a); 2K19 bowl profiles measured from GLBs; 97 decoded 2K26 clips
  as individual per-move files (`clips-manifest.json`, 71.1 MB); 2K19 arena
  GLBs; VPW2/Tekken/TNA/Def Jam holdings (none of which carry graphics or
  streaming settings either).
- **NOT IN HAND:** no 2K26 engine source, no graphics/quality-settings table,
  no streaming/chunk manifest, no loader code, no shadow/camera settings.
  2K26 is 52,119 files mapped, ≤1.8% extracted, ~0.2% decoded. Any patch
  whose header says "NOT IN HAND" is exactly that — Bannon-side engineering
  built on the closest verified evidence named in its header, never a 2K26
  behavior invented and dressed up as one.

## 1. Streaming design + reconciliation — DONE 2026-11-23 (staging lane)

Owner rule (2026-11-23): loading/rendering/storage must work the cloud/server
way like 2K26 — all files stay in the game, nothing pulled in or rendered all
at once. The phone pulls only the match's two fighters + the arena + the clips
in play; everything else streams on demand.

- **`~/workspace/bannon-2k26-streaming.md` LANDED 08:15 EST** (300 lines,
  §§0–5). The earlier "DOES NOT EXIST" note in this file and in the P0-2
  fragment header is stale — re-checked against the landed record below.
  These patches follow the STATED on-demand principle as ONE streaming
  design: server store → pull the match set → cache it → never preload
  the roster. They do NOT invent a 2K26 streaming behavior.

**Reconciliation (staging lane, 2026-11-23 — per patch, against the landed
streaming record):**
- **P0-2 FOLLOWS** (§3c/§3g: resident = the menu pair at most; one
  prefetched opponent, fetch only, only after the player has picked the
  match; M-1 resolved the resident set as the PAIR, not one fighter).
- **P0-1 FOLLOWS** (§3c Phase 2 single-flight).
- **P0-3 / P0-4 / P1-10 / P2-15 FOLLOW** (§2 rows F1/F2/F3, §3e: keep
  `map`, drop normal/rough/metal/AO/env; phones start LOW; casters
  fighters+ring only, 1024²; grade pass only).
- **P1-6 FOLLOWS** (§3e, F-3: far bands stay as impostors, dropping them
  is fallback only — P2-15's far-band drop is gated on the phone check,
  NOT in this splice). The bob wrap is now edit #25 in the splice.
- **P1-11 MOSTLY FOLLOWS, one flagged gap (not a blocker):** it cuts the
  global sweeps and moves compile to the entrance + one settle compile
  (§3d clip rule: warm set = the two fighters' moveset clips; lazy per
  move) — but the settle compile is TIMED (+4000 ms) rather than GATED on
  the bell as §3c Phase 2 requires ("the bell rings only after the warm
  set is bound and compiled, or waits on a short explicit gate with a
  visible loading state — never a silent freeze"). The gap is a missing
  gate, not a wrong behavior: `watch()` already runs on a 1500 ms
  interval, so the +4000 ms call is largely redundant; the patch's real
  win is removing the immediate bell compile + the 4 timed watchers that
  FORCED compiles regardless of movement. Gating the bell needs engine
  knowledge of the bell trigger — follow-up for the fixes lane, do not
  rebuild the patch here. The two JSON deferrals (`mdickie_moves.json`
  L42575, `move_variants.json` L51924) stay OWED with exact anchors +
  reason: no verified first-use trigger exists to gate on (the move
  library is consumed match-time by the AI; the variants file has NO
  in-engine consumer at all), the fetches are async, and both are small
  move-data files — not the 71.1 MB clip corpus the design's warm rule is
  about.
- **P2-12 FOLLOWS §3f after the 2026-11-23 sw.js fix** (staging lane):
  precache is now shell + vendor + manifest + icons ONLY (the two fighter
  GLBs were removed — fighters load on first use into the runtime cache,
  never precached); the resident set is PINNED (`RESIDENT_PINS` +
  `isResident` + pin-aware `trimCache`, rule 7: never evict the resident
  set, never evict mid-match) with a `postMessage`
  (`bannon-pin-resident`) handler so the page can update the pins at
  runtime. Pin defaults follow the engine that actually runs today:
  BANNON + VIPER (the boot pair, lane A §2 step 5, P0-2's MENU_PAIR);
  the menu design's Toxin vs Locomotive pair (M-1) becomes the pin set
  when the live-menu brick lands and sends it. Follow-up owed (fixes/menu
  lane): the fragment side that SENDS the pin update on match pick /
  arena switch — the register fragment does not send it yet.
- **P2-14 is MISSING, not divergent:** the design (F-1) needs part of it
  earlier — defer the named non-boot JS blocks (AI 133 KB, God Within
  174 KB, creation suite, director, anim browser) for the Phase 0 boot
  target (≤ ~3 MB wire). No P2-14 patch exists in this folder; flagged as
  owed, not authored in the staging lane.
- **M-1b crowd swap is OPEN, not a divergence:** the menu crowd
  (billboards ~3k) → match crowd (impostors + articulated near fans)
  swap on match entry must be defined by the fixes lane — no patch
  defines it yet; follow-up for the menu lane + fixes lane.

## 2. Premise corrections (the brief vs the real code)

Three brief premises were stale on inspection. The patches close the
remaining gap; they do not re-do what is already there.

1. **P0-4 — phones do NOT start at FULL.** `guessTier()` (L55361-55383)
   already returns POTATO (4) for mobile UA/touch, and `autoTier()`
   (L55343-55357) already climbs only if FPS > 1.6× target (>48) for 6
   windows and only if the device never dropped. What was missing: no
   `(pointer: coarse)` check, no phone ceiling on the climb (could reach
   MEDIUM 1.5 / HIGH 1.75), and no verification that the composer ratio
   actually settles. The patch adds all three.
2. **P1-6 — crowd `update()` already only flags visible banks** (L71717)
   and arms already update at 30 Hz (L71675). What was missing: the bob
   writes run every frame and visible banks are flagged every frame; far
   fans still cost 122 tris each. The patch throttles bob to 30 Hz and
   makes far fans 2-tri billboards.
3. **P1-11 — `BANNON_WARM` already scopes to the match** (combatTargets +
   rosterTargets, L59319-59348) and already fires before `startFight`
   (L59365). What was still wrong: `combatTargets()` sweeps the GLOBAL
   combat map (every capture any move could reach), and `BANNON_PREWARM`
   still compiles at the bell + 4 timed watchers during the opening
   exchange. The patch cuts the global sweeps and moves compile into the
   entrance + one settle compile.

## 3. Per-patch record

| Fix | Bug (measured) | 2K26 grounding | Patch / step | Proof |
|---|---|---|---|---|
| P0-1 dedupe GLB | First bind 62.9 s; same URL twice at identical ms; stale guard disposes the finished parse | NOT IN HAND (no 2K26 loader code; Sdb strings are commentary/UI). Closest: per-move clip files (individual fetch granularity) + Bannon's own `__glbCache` (parse-once, kept) | `_frag_P0-1_DEDUPE_GLB.js`: module-level side+url registry wrapping `window.loadFighterModel` + text edit to `_bindFighterGltf` stale guard (L18533): same-URL finished parse never discarded | Headless: dedupe matrix 7/7 (same side+url blocked, other side/url allowed, 45 s expiry, same-URL stale allowed, different-URL stale discarded). Live: `BANNON_LOAD_GATE.stats()` / `?boottime` first bind — target seconds, not 62.9 s |
| P0-2 roster preload kill | 105 GLBs / 1,023.6 MB serial-parsed from 3 s after load | NOT IN HAND (no 2K26 streaming code). Closest: per-move clip files + `__glbCache`/`LOAD_GATE.warm` (parse-once, on-pick). Streaming design §3c/§3g: resident = menu pair at most — **FOLLOWS** (see §1) | `_frag_P0-2_STREAMING_PRELOAD.js`: sets `LOAD_GATE_PRELOAD=false` (engine's own kill switch, L68508); allowlist = menu pair + next-match pair, max 4; warms the next match's pair when `MATCH_SETUP` changes; text edit to `preloadRoster` queue build (L68511) | Headless: queue matrix 4/4 (menu pair only with no match; 4 max with a match; 0 of 105 roster URLs in queue; 0 roster GLBs before a pick). Live: network log 60 s on menu — 0 roster GLBs before a pick |
| P0-3 Lambert swap | POTATO still 1.4 FPS, 815 Standard materials, 176k drawn tris; swap refuses map-carrying materials | NOT IN HAND (no 2K26 shader/quality code). Closest: 2K26 GLBs ship authored `_low` variants (`_rope_low` etc.) — cheap variant selected where full is not needed; swap keeps `map` because 2K textures ARE the look | `_frag_P0-3_LAMBERT_SWAP.js`: TEXT EDIT ONLY for the swap — deletes the refusal (L55121-55122), records dropped maps; fragment itself only verifies (no live mutation — the engine's own `applyMaterialTier` owns the swap/restore cycle). Fighters stay PBR (`isPrincipalMesh`), multi-material skipped | Headless: swap-decision matrix 5/5 (map-carrying non-fighter swaps, PBR maps dropped / map kept, fighter stays PBR, Basic/multi never swap). Live: `BANNON_PERF.report()` at settled POTATO — non-fighter Standard → ~0; FPS before/after |
| P0-4 tier start | (See §2 premise correction) | NOT IN HAND (no 2K26 quality table; ≤1.8% extracted). Closest: authored `_low` GLB variants (quality scaling exists in the assets) | `_frag_P0-4_TIER_START.js`: text edits — `(pointer: coarse)` in `guessTier()` (L55364) + phone climb cap at LOW/tier 3 in `autoTier()` (L55355); fragment adds `checkComposerSettled()` (re-applies `__prWant` if drifted) | Headless: tier matrix 6/6 (coarse→POTATO, touch→POTATO, desktop 8-core→FULL, climb needs >48 for 6 windows + never dropped, phone stops at LOW, composer drift flagged). Live: `?perf` HUD first 30 s — no FULL-tier frames on touch; composer settles at 1.0 |
| P1-6 crowd impostors | Crowd 203,355 tris at touch-low; ~570 KB/frame instance upload | NOT IN HAND as a 2K26 behavior. Closest: measured 2K19 bowl profiles + `CROWD_DEFS` in the brick; far fans already reduced by distance in the brick itself. Streaming design §3e F-3: **FOLLOWS** (see §1) | `_frag_P1-6_CROWD_IMPOSTORS.js`: text edits — `'billboard'` part + `PlaneGeometry(0.55, 0.95)` + far fans (r > 16 m) get one billboard instead of 5 parts; bob throttle to 30 Hz — the bob WRAP is edit P16-bob-wrap in the splice (staging lane 2026-11-23, was a manual step) + flag uploads only on write frames. Near fans + 32 KayKit front-row untouched. Billboards' shirt-atlas material wiring in the bake step is still a manual merge-job step (fallback: plain shirt colour, never blocks the splice) | Headless: projection 6/6 (far 122→2, low 203,355→~58,720 with phones, near unchanged at 186, 30 Hz bob, split at r > 16 m, bob-wrap edit present in the splice). Live: crowd harness `crowd.tris` + fresh census + wide-shot look-check (no flat cards, bowl not empty) |
| P1-7 barricade+ropes | Ring 119,360; barricade 48,448 + ropes 48,768 = 81.5% | IN HAND: 2K26 GLBs ship authored `_low` variants (`_rope_low`); decimation of real 2K geometry, not a replacement | `steps/STEP_P1-7_BARRICADE_ROPES.md` — VM/merge-job step: `optimize_gltf --mode=simplify` (barricade → ~8k, rope → ~1k/span), binary route (browser upload or VM run, never connector), skin-QA + `ring_2k_truth.cjs` re-run | Fresh census ring ≈40k + live-frame look-check (LED apron/mat after rope decimation) |
| P1-8 arena | Raw arena 233,531 tris, 23 visible skinned | MIXED: these are 2K19 files, not 2K26 — stated in the step doc. Precedent is the same `_low`-variant pattern | `steps/STEP_P1-8_ARENA.md` — VM/merge-job step: simplify `arstadium00029` + `arfloor00062` → ~30k, 0 skinned (bake the 23 skinned fixtures static first) | Fresh census arena ≈30k, 0 skinned + fight-camera look-check (never grey/untextured) |
| P1-9 fighters | Locomotive 61,277 / 20 meshes; teeth+head 15,550 | IN HAND: KOBRA at 18,000 / 1 mesh is the proof the target works; 2K26 model spec (175 joints, 72–90k tris) | `steps/STEP_P1-9_FIGHTERS.md` — VM/merge-job step: `decimate_rigs.cjs --target 18000` on used Locomotive attires, teeth/head first, skin-QA gate, in-game look-check | Fresh census fighters+ref ≤54k; attacks still read on the decimated body |
| P1-10 shadow/casters | 449 casters; 2048² PCFSoft every frame; `frustumCulled=false` on loaded GLBs | NOT IN HAND (no 2K26 lighting/shadow config). Closest: 2K `_low` variants (pay cost only where earned) + the engine's own tier table (casters fighters-only below FULL — the loaders disagreed with it) | `_frag_P1-10_SHADOW_CASTERS.js`: 8 text edits (shadow 2048→1024; fighter bind keeps cast + skinned-only `frustumCulled=false`; MDickie env / cage wall / props / cell roof → no cast + cullable; model viewer → cullable) + `report()` | Headless: caster-rule matrix 7/7 (fighter/ring cast, arena/prop never, skinned keeps false, rest cullable, phone 1024 PCF off). Live: `BANNON_PERF.report()` caster count + fresh census |
| P1-11 warm off bell | 240 fetches / 30 s; compile at bell + 4 watchers; `roster_movesets.json` 2.08 MB eager | MIXED: (a) IN HAND for per-move granularity (individual clip files); (b) NOT IN HAND for compile timing (no 2K26 loading code — entrance compile is Bannon-side, PREWARM's own reasoning); (c) NOT IN HAND for JSON deferral — closest is the engine's own lazy `moveset_schema.json` | `_frag_P1-11_WARM_OFF_BELL.js`: text edits — cut the two global sweeps in `combatTargets()`; PREWARM compiles in the entrance (400 ms) + ONE settle compile (was bell + 4 watchers); `roster_movesets.json` deferred to first `slot()` use via `ensureLoaded()` | Headless: warm-scope/budget 3/3 (global clips excluded, <40 fetches budget, 3 tables defer). Live: fetches in first 30 s before/after (240 → <40) + `BANNON_WARM.stats()` |
| P2-12 real PWA | sw.js 404; manifest link = 4.48 GB deploy inventory, no name/start_url/display/icons | NOT APPLICABLE — web-platform behavior, not a 2K behavior. Closest: Bannon's own `__glbCache` + HTTP-cache warming (parse-once, reuse across visits). Streaming design §3f: **FOLLOWS after the 2026-11-23 sw.js fix** (see §1) | `sw.js` (versioned `bannon-v150-1`: precache shell + vendor + manifest + icons ONLY — fighters removed 2026-11-23; cache-first GLBs/clips, 60-entry cap; stale-while-revalidate engine; resident set PINNED — boot pair BANNON + VIPER + default arena Raw shell/floor, never evicted; `postMessage` `bannon-pin-resident` updates the pins at runtime) + `bannon.webmanifest` (real manifest) + `_frag_P2-12_PWA_REGISTER.js` + manifest-link text edit | Headless: manifest parses (name/start_url/display/icons, no inventory keys), sw precache list verified (no fighter GLB in PRECACHE), resident pins verified (boot pair + arena), no roster GLB precached. Live: repeat-visit load time, Android install prompt, offline shell load. CHECK ON VM: precache vendor paths (`assets/vendor/...`) and icon sizes (apple-touch-icon listed 180×180 — standard size, VERIFY); pinned menu-pair paths (hard fail if the model_sources default_model path is absent from the checkout — the menu needs those files to work at all). FOLLOW-UP: the fragment side that SENDS the pin update on match pick / arena switch (fixes/menu lane) |
| P2-13 WebP+meshopt | GLBs raw float32; decoder registered but files never compressed; VIPER precedent 5.63→1.11 MB (−80%) | IN HAND for the files (real 2K textures, re-encoded not replaced); NOT IN HAND for any 2K26 compression setting. KTX2 NOT wired — not promised | `steps/STEP_P2-13_COMPRESSION.md` — VM/merge-job step: `optimize_gltf --mode=texture --max=1024` (WebP via sharp) + meshopt-compress character GLBs; `--gate`/`--report` + re-read verify | `--gate` output; census programs <60; per-GLB sizes before/after (VIPER −80% is a precedent, not a promise) |
| P0-5 nginx | `.js`/`.json` never gzipped (three.min.js 603 KB, roster 2.08 MB full-price); no Cache-Control | NOT APPLICABLE — server config, not a game behavior | `steps/STEP_P0-5_NGINX.md` — VM config step (NOT a merge-job file): gzip + `Cache-Control` (immutable for versioned assets, must-revalidate for the engine shell). `immutable` ONLY where the URL changes with content | `curl -H 'Accept-Encoding: gzip' -I` shows `Content-Encoding: gzip` on `.js`/`.json`; repeat visit 304s; phone check after reload (bad gzip config breaks JS parsing — revert `gzip_types` first if so) |
| P2-15 camera | FULL→POTATO is 82% fewer post pixels, 6.7× FPS (engine's own measurement); composer up to 2.5× linear | NOT IN HAND (no 2K26 camera/render config). Closest: the broadcast-grade pass itself (ported palmier suite, one cheap pass — KEPT) + the engine's own FULL→POTATO measurement | `_frag_P2-15_CAMERA_PHONE.js`: text edits — camera far 100→40 (L13561), setupBloom mobile ratio 1.5→1.0 (L20613); phone climb cap shared with P0-4 (not duplicated); fragment reports + enforces ratios only | Headless: phone-settings matrix 2/2 (pr 1.0, shadows/bloom off, far 40, grade kept; climb 1.25 max after >48 for 6 windows). Live: `?perf` FPS at settled POTATO/LOW + palette look-check. Far-band crowd drop (70 far + 55 mid only, never near/KayKit) is gated on the phone check — NOT in this splice |

## 4. What was proven headless (real numbers)

- `node test_performance_fixes.cjs`: **45 passed, 0 failed** (was 43/43 —
  2 new checks: P16 bob-wrap edit present in the splice; P212 resident
  pinning).
- `python3 splice_performance_fixes.py`: **25/25 text edits applied ×1**
  (P01 1, P02 1, P03 1, P04 2, P16 5, P111 4, P212 1, P215 2, P110 8),
  **9/9 fragments `node --check` clean, 9/9 markers ×1.**
- Output (workspace proof only, NOT live):
  `BANNON_v150.perffix.html` + `.src.html`, **6,520,360 B**,
  sha256 `fe2afaf9860e9aca37fd8e742e7c2ecc89adc04cdc87ed2035f8732716c4d502`
  (base animlive 6,447,335 B, sha `ea566b3e…`).
- Sanity check on the output: the only remaining occurrences of the old
  strings (`prewarm('at the bell')`, `mapSize.set(2048,2048)`,
  `href="manifest.json"`) are quotations inside the fragments' own header
  comments documenting the OLD/NEW edits — the base file has exactly one
  live `prewarm('at the bell')` (L59743) and the splice replaced it.
  No bare `module.exports = {` lines in the output.

## 5. Manual steps the merge job still owes (splice does NOT do these)

1. **P1-6:** bob wrap DONE (edit P16-bob-wrap in the splice, staging lane
   2026-11-23 — was a manual step). Remaining manual step: wire the
   billboard material to the shirt atlas in the bake step (fallback if
   unwired: plain shirt colour, still correct, never block the splice on
   it).
2. **P1-11:** gate `mdickie_moves.json` (fetch L42575) and
   `move_variants.json` (fetch L51924) at their call sites — deferred in
   principle, edit NOT authored. Reason (researched 2026-11-23, staging
   lane): `BANNON_MOVE_LIBRARY.load()` IS called at script evaluation
   (eager), but the library is consumed match-time by the AI
   (`tauntOrStrike()`, L14936) — gating it on editor-open would starve
   the AI in a match, and the fetch is async with no verified preload
   trigger. `BANNON_VARIANTS.load()` is also eager (L51924), but NO
   in-engine consumer calls `BANNON_VARIANTS.family()/families()/play()`
   anywhere (only the console.log at L51948) — no verified first-use
   trigger exists to gate on. Both are small move-data files, not clips,
   and not the 71.1 MB corpus. Do not present them as deferred until a
   gating edit is verified. The P1-11 bell-gate gap (§1) is a separate
   follow-up for the fixes lane.
3. **P1-10:** L48534 traverse CLASSIFIED (staging lane 2026-11-23): the
   traverse is in `wearOn()` (wearables system — MDickie wear:
   shoes/boots/hats attached to a fighter's bone):
   `g.traverse(function(o){ if(o.isMesh){ o.castShadow=true;
   o.frustumCulled=false;}})`. Classification: FIGHTER-ATTACHED — keep
   `castShadow=true` (it IS a fighter part; casters = fighters + ring
   only), keep `frustumCulled=false` (correct for a bone-attached mesh).
   Verified no-op; record in the workflow as a grep check, do not touch.
4. **P2-12:** verify the `sw.js` precache vendor paths and the manifest icon
   sizes on the VM (apple-touch-icon 180×180 is assumed standard), that
   `sw.js` is served from `/bannon/` so its scope covers the game, and
   the pinned menu-pair paths (hard fail if a `RESIDENT_PINS` path is
   absent from the checkout — the menu needs those files to work at all).
5. **P1-7/8/9/13:** verify the tool paths exist on the VM before running
   (`optimize_gltf`, `decimate_rigs.cjs`, `tools/harness/ring_2k_truth.cjs`)
   — fail closed if absent.

## 6. NOT changed here (other lanes own them)

- **`SIM_PACE = 1.8` — NOT changed.** It belongs to the playability lane's
  cross-references (sim runs 80% faster than wall clock; doubles down at low
  FPS and feeds the floaty puppet feel). Flagged, untouched.
- **No fight/playability bugs touched** (grapple watchdog, `touchcancel`,
  movement gated on the bell). FPS fixes will make them *feel* less dead;
  the grapple-delivery bug is a fight-system bug, not a frame-time bug.
- **No 2K26 animation replaced, no anim-live path touched.** The 27 mod
  moves / CDG2 wire stays as the anim-live lane built it. 2K26 first: the
  base animation layer is untouched by every patch here.
- **Frame-rate independence:** every fix is a load/quality/scheduling change,
  not a per-frame timestep change — no fix alters `dt` handling, substepping,
  or `SIM_PACE`.

## 7. What counts as DONE (nothing else does)

Nothing in this folder counts as done without ALL of these, in order:

1. **Fresh `phone_play` census on the VM** — `node
   tools/harness/phone_play.cjs --out <dir> --url
   http://132.145.194.139/bannon/BANNON_v150.html`, read `report.json`:
   total tris, skinned, `census.groups`, `census.heaviest`,
   `renderer.programs`, draws/frame median/p90, fighters list, fan count +
   quality. Settles the 60,939-tri remainder, the real program count, and
   whether the tiers stepped down.
2. **Owner's phone, `?boottime` + `?perf`:** `BANNON_BOOT.report()`,
   `BANNON_LOAD_GATE.stats()`, `BANNON_PREWARM.stats()`,
   `BANNON_PERF.report()` (fpsNow / fpsMedian / fpsWorst / tier /
   hardStalls / worstFrameMs / scene census) + the new checkers:
   `BANNON_PERF_FIX_P04.checkComposerSettled()` (must read settled, pr 1.0),
   `BANNON_PERF_FIX_P03.report()` (non-fighter Standard → ~0 at POTATO),
   `BANNON_PERF_FIX_P16.status()` (billboards live).
3. **Look-checks on the live phone after every cut** (impostor flatness,
   decimated barricade/arena, LED apron/mat, attacks on decimated bodies).
   A census cannot pass these.
4. **Targets, all together:** first input <30 s (from ~5 min); sustained
   FPS ≥30 at settled LOW/POTATO on the phone; census total ≈154k
   (fighters+ref 54k + ring 40k + arena 30k + crowd ~30k with impostors —
   at budget, no slack); programs <60; repeat-visit load uses cache (SW).

## 8. Files in this folder

- `_frag_P0-1_DEDUPE_GLB.js`, `_frag_P0-2_STREAMING_PRELOAD.js`,
  `_frag_P0-3_LAMBERT_SWAP.js`, `_frag_P0-4_TIER_START.js`,
  `_frag_P1-6_CROWD_IMPOSTORS.js`, `_frag_P1-10_SHADOW_CASTERS.js`,
  `_frag_P1-11_WARM_OFF_BELL.js`, `_frag_P2-12_PWA_REGISTER.js`,
  `_frag_P2-15_CAMERA_PHONE.js` — 9 fragments, anim-live brick style.
- `sw.js`, `bannon.webmanifest` — PWA files (push as new text files).
- `splice_performance_fixes.py` — applies the 25 text edits + 9 fragments
  to a workspace engine copy; the merge job runs it against the merged tree.
- `BANNON_v150.perffix.html` (+ `.src.html`) — splice proof output, workspace only.
- `test_performance_fixes.cjs` — 45 headless checks (45/45 pass).
- `steps/STEP_P1-7_BARRICADE_ROPES.md`, `steps/STEP_P1-8_ARENA.md`,
  `steps/STEP_P1-9_FIGHTERS.md`, `steps/STEP_P2-13_COMPRESSION.md`,
  `steps/STEP_P0-5_NGINX.md` — VM / merge-job step docs.
- `PERFORMANCE_NOTES.md` — this file.
