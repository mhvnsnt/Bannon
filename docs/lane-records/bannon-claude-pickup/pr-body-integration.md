# Integration: Claude pickup — all 64 web-upgrade dependents merged, gates green, boots to character select

**Branch:** `muse/claude-pickup-integration` @ `8d5526c8c11aaad12697c2e0884fd6351f0067ce` (pushed, origin in sync)
**Base:** `muse/web-upgrade` @ `2bf2c80e`
**Status:** open for Mars's review. **Nothing is merged by this PR itself** — it is the integration line, for review.

## What this branch is

The everything-merged integration line — the answer to the merge gap. The coverage audit's #1 finding was that ~40 open PRs hold most of the wired-ready work and merging what exists is worth more than any new extraction. This branch folds **all 64 open PRs with base `muse/web-upgrade`** into one verified line, on top of the Claude-pickup foundation work:

- `main` @ `d7ee5ce4e0` (PR #185) + PR #191 docs (merged `55f638ce`)
- `muse/web-upgrade` @ `2bf2c80e` (merged `d252cb9e`, lossless — see §2)
- The six Claude-pickup work items (§2)
- **64 dependent PRs merged, 66 merge commits** (64 PR merges + 2 head-update merges for #207/#208, whose heads moved mid-run)
- **0 skipped-ancestor, 0 NEEDS ATTENTION, 0 PENDING.** Four enumeration re-checks during the run caught 13 PRs that landed mid-run (#205–#217) + 2 head moves.

Final gates green: `build_web.cjs --check` **BUILD UP TO DATE — 80,993 lines**, exit 0. Full per-PR table + merge log: `PASS3.md` in the lane workdir (`~/workspace/bannon-claude-pickup/`); state checkpoint log: `STATE.md`; boot evidence: `boot/BOOT_REPORT.md`.

## 1. The six Claude-pickup work items

1. **Reconcile src/dist — DONE, gate green.** Merged web-upgrade (`d252cb9e`) losslessly: `BANNON_v150.html` auto-merged clean, `.src.html` resolved per handoff §3.7, 0 files deleted vs main, merged tree 12,089 paths = exact union of main (9,602) + web-upgrade (11,995). Reconcile dry-run showed desync (dist 65,086 vs fresh build 63,179); `--write` regenerated src (65,033 lines), build(src) byte-identical to dist, shipped dist unchanged. Never "just rebuilt."
2. **Roster repair — DONE, counts exact** (commit `a06d2bb2`). `assets/moves/roster_movesets.json`: 2,934 phantom slots upgraded to main's real clips (same-index rule), 820 phantom refs dropped (415 slot-not-in-main / 378 main-slot-shorter / 27 char-not-in-main), 382 single slots dropped, 8 `BS_GU_BASE` slots refilled with `["Kip Up"]` (CRUX, FINXSSE, HARDCORE_HARRY, KID_GLIDE, LUNA_GNARLY, MORTUS, THE_THINKER, THE_VANDAL), 3,599 pin entries untouched. Post-repair: 78,363 entries / 46,041 slots, **0 real phantoms remaining**. Dry-run census reproduced every plan number before repair; the repair script aborted unless counts matched exactly.
3. **Gate corrections — DONE, all 7 adversarial tests pass** (commit `9bb31b34`). Gate #3 (PHANTOM CLIPS in `scripts/verify_shipping.cjs`) is now pin-aware: a value counts as a valid pin only if in the `pin_moves.json` catalogue AND in the same-named slot. Fake clip in a normal slot fails; fake pin ID in a normal slot fails; fake pin ID in its own pin-named slot fails; a real pin added to a character lacking it passes; repaired data passes; `__fakeslot` passes by design; repair is idempotent.
4. **Streaming declaration — DONE** (commit `448f4f66`). `assets/characters` added to gate 7's `STREAMED` set (+ bundler header). Measured independently: **69 GLBs, 1,300.2 MB, 31 folders**. Gate-7 verified with the real code (before: APK ASSETS FAIL listing all 30 character subdirs + parent; after: OK). Optimization of the 1,300 MB recorded as follow-up, not started.
5. **Integration merge + pass 3 — DONE, 64/64 merged.** See §3.
6. **Headless boot — DONE, verdict BOOTS WITH ISSUES.** See §4. The stale Chromium 1194 fallback in `tools/harness/play_and_record.cjs:231` is fixed to 1255 (commit `bf4e303a`) and **verified working** (fallback resolves with `BANNON_CHROMIUM` unset, launches Chrome 159.0.8154.6).

Also on the branch: gitleaks allowlist (`b2666ea1` — 2 localStorage-key false positives; `8d5526c8` — 2 game-content-key false positives, see §5).

## 2. Per-gate verdicts (final, verified 2026-11-21 ~07:47 EST + boot runs)

| Gate | Verdict | Evidence |
|---|---|---|
| `build_web.cjs --check` (shipping) | **GREEN** | "BUILD UP TO DATE — 80,993 lines", exit 0 |
| `verify_shipping.cjs` DOCUMENT | **ok** | Full re-run after pass 3 |
| `verify_shipping.cjs` NATIVE BRIDGE | **ok** | Full re-run after pass 3 |
| `verify_shipping.cjs` PHANTOM CLIPS | **ok** | "every equipped clip resolves to a file"; 0 phantoms remaining |
| `verify_shipping.cjs` VENDORED SCRIPTS | FAIL (sparse artifact) | All 17 files verified present in the repo tree via `ls-tree`; fails only because the sparse worktree doesn't check them out (Phase 4b added them locally for the boot — the branch itself is complete) |
| Checks 4/6/7 (PUBLISH, RIG CONTINUITY, APK ASSETS) | Skip by design (sparse) | Inputs not checked out; they run in a full checkout/CI — **not verified here** |
| Gitleaks (full range, 157 commits) | **Clean** | 4 false positives allowlisted with documented reasons: 2 localStorage key names (`bannon_championship_v1`, pre-existing since Nov 19) + 2 game-content keys quoted in the variants handoff doc. Zero real leaks. |

## 3. Dependents: 64 merged, 0 need attention, 0 pending

66 merge commits (64 PR merges + 2 head-update merges for #207/#208). Enumeration found 51 vs `muse/web-upgrade`; 13 more (#205–#217) landed mid-run and were caught by 4 re-checks.

| # | Head branch | Merge commit | Title (short) |
|---|---|---|---|
| 129 | muse/web-upgrade-exertion-plan | 7f44e6ad | Docs: LIFTPHYS-to-every-move extension plan (Phases 0-7) |
| 131 | muse/web-upgrade-regression | a75beb44 | Investigation: sine struggle lift + real wrestling physics regression |
| 135 | muse/web-upgrade-mocapkit | 72f4b0f2 | Mocap kit: cleanup/foot-lock, SMPL bridge, in-betweening, motion match |
| 150 | muse/web-upgrade-theory-model | fcd1036e | Theory's model upgrade: CPU-rigged Attire 1 as her default |
| 151 | muse/web-upgrade-physicspull | 19207a22 | Physics + game-feel pull-in: BANNON_GAMEFEEL brick |
| 152 | muse/web-upgrade-retargetfix | 36fb9909 | Retarget fix: make the Gore (AKI spear) actually launch + sell |
| 153 | muse/web-upgrade-loadorder | ad39278e | Load order: real GLBs first, procedural opt-in only |
| 154 | muse/web-upgrade-hosting | 816ef0dd | Hosting: deploy tooling + phone-sized play test |
| 155 | muse/web-upgrade-variants | bba76441 | Move variants: variant system + Chokeslam 2-6 |
| 156 | muse/web-upgrade-easymoves | 011b1204 | Easy-move retarget: 20 No Mercy clips (converter v2) + wiring |
| 157 | muse/web-upgrade-coverage | 68a35fbb | Coverage lane: real models + baked portraits for the 11 original cast |
| 158 | muse/web-upgrade-converterv3 | 6767915e | Converter v3 (yaw-capable): fix the torso folds, regenerate 12 clips |
| 159 | muse/web-upgrade-ropefix | ea700e9e | Rope-tangle fix: rope recovery net + stuck-body re-anchor |
| 160 | muse/web-upgrade-exertion-a | eb3eb7f6 | LIFTPHYS Phases 0+1: exertion physics for every grapple |
| 161 | muse/web-upgrade-exertion-b | f5a4ae6b | LIFTPHYS Phases 2+3: strikes + running under the exertion model |
| 162 | muse/web-upgrade-exertion-c | 847674ab | LIFTPHYS Phase 4: dive exertion — climb + perch + leap + landing |
| 163 | muse/web-upgrade-exertion-e | 7b3e5c1a | LIFTPHYS Phase 7 + AI reads: exertion for getups, rebounds, whips, taunts |
| 165 | muse/allmoves-vpw2-koc2 | 8390e672 | All VPW2 + KoC2 moves into the move library (1,515 moves, 47 wrestlers) |
| 168 | muse/sweep-bannon-handoff | 39325141 | Sweep: grokbot handoff, probe scripts + logs, VPW2/KoC2 docs, push records |
| 169 | muse/2k26-cliplink | b367eef7 | 2K26 move→clip linkage: 8,164 of 8,167 moves linked to animation clips |
| 170 | muse/2k26-ui | c0d34c3f | 2K26 UI: tile menu, options, two-meter HUD, engine settings brick |
| 171 | muse/playability-phone | 75ecee3b | Playability: make the web game PLAYABLE on a phone |
| 172 | muse/model-mapping | 4ab49275 | Model mapping: everyone gets a real model (481 + roster + book) |
| 173 | muse/movement-research | 8c0f3c4d | Movement research: flop diagnosis + 2K26 / Gang Beasts / HFF studies |
| 174 | muse/2k26-everything-sweep | 33331510 | 2K26 everything sweep: entrances, championships, match types, creation |
| 177 | muse/web-upgrade-2kcrowd | b4c4673d | 2K crowd is the default — KayKit opt-in, entrance ramp clear |
| 178 | muse/2k26-scale | 45a5556e | 2K26 SCALE: real WWE 2K26 measurements scale Bannon |
| 179 | muse/wh-pullover-cain-vain | 29ce3d25 | Western Heart pull-over: Cain Elias + Vain Abel Elias models |
| 180 | muse/sweep-nomercy-uvpw | d23d656d | Sweep: UVPW/Neckbreaker research docs + full-pull audit trail |
| 181 | muse/ui-themes | d44735b9 | UI themes v2 — every game's look, swappable (7 themes) |
| 182 | muse/menu-layouts | 0deb63a5 | Menu layouts v1: the exact menu LAYOUT from every game, swappable |
| 183 | muse/build-queue | 28db4b21 | Build queue: 11 non-wrestler real-person characters (hunt-first) |
| 184 | muse/sweep-verify-canon | 45d5a65f | Sweep: verify-program records + canon docs + 2K19 PAC toolchain |
| 186 | muse/godwithin-we-dw | f7af1fac | God Within: WE v1.8.0 + Devil Within foundation (brick + data + wiring) |
| 187 | muse/canon-sweep | 46a8d12d | Canon model sweep — coverage map + file findings |
| 188 | muse/2k26-arena-show | c1e7831e | 2K26 arena + show creator: wire the full creation suite into Bannon |
| 189 | muse/select-opt | eef6f1a7 | Pre-fight select optimization — keep the live ring preview, make it playable |
| 190 | muse/2k26-boltin-append | 8f203989 | 2K26 bolt-in: append 5 everything-sweep bricks to BANNON_v150.html + .src.html |
| 192 | muse/godwithin-saves | 34b372f0 | God Within: per-character multi-slot saves + per-person storylines (v2) |
| 193 | muse/sweep-renders-2k | 0a5afb72 | Sweep: renders + 2K reference (hidden-25/VPW2, Numbered, creation screens) |
| 194 | muse/2k26-boltin-coverage | 8f746eec | 2K26 coverage: measured pulled-vs-total — 98% missing by extraction |
| 195 | muse/coverage-audit | 6199d126 | Coverage audit — measured percentage of everything wired up in Bannon |
| 196 | muse/godwithin-island | 9794bb64 | God Within: the 2K26 Island folded in (brick + data + fold-in map) |
| 197 | muse/2k26-boltin-tier0 | 1ca6d340 | 2K26 pull tiers: Tier 0 decoded tables + Tier 2-3 tables + Tier 4 plan |
| 198 | muse/joemashups-2k26 | 6eb8d786 | JOEMASHUPS 2K26 mods — 23 free mods wired in, fully textured, render-fixed |
| 199 | muse/godwithin-we-dw-v2 | c6708325 | God Within: WE v1.8.0 100% + Devil Within 100% (brick v1.1.0 + gap audit) |
| 200 | muse/sweep-upgrade-lanes | 65501bc4 | Sweep: upgrade-program leftovers — coordinator notes, capture scripts |
| 201 | muse/2k26-boltin-entrance | a868b6b6 | 2K26 bolt-in: entrance + victory 100% (Stream 4) |
| 202 | muse/canon-resweep | cae715d1 | docs: full book re-sweep — 4 new finds, 12 corrections, 12 hard ones |
| 203 | muse/2k26-boltin-modes | a6870449 | 2K26 bolt-in (stream 5): all modes/menus/settings/sliders/HUDs as bricks |
| 204 | muse/godwithin-roster-select | 39801a16 | God Within: roster select — pick anybody to be (whole roster + 200 CAW) |
| 205 | muse/canon-docfix-resweep | 03715ae4 | Canon docs: re-sweep corrections + phase-2 withdrawals (49 standing, 58 matched) |
| 206 | muse/sweep-liftphys-plan | 20f8bf39 | Sweep: land LIFTPHYS every-move extension plan (recovered doc) |
| 207 | muse/auto-rig-cain-vain | 8634c69b | Auto-rig Cain + Vain — 5 WH models rigged from their twins, verified |
| 208 | muse/show-logos-2k26 | c881c0fe | Show logos + custom images for all 17 shows (2K26 image model) |
| 209 | muse/web-upgrade-2karena | 77fb7021 | Real 2K19 arenas — BANNON_ARENA_2K brick + payload (RAW/SD/WM/NXT) |
| 210 | muse/2k26-boltin-creation | da7959bd | 2K26 bolt-in (stream 5): complete creation system + the unlock (every model editable) |
| 211 | muse/2k26-boltin-reconvert119 | c67c0007 | 2K26: re-convert 119 GLBs with the fixed converter (UV un-flip) |
| 212 | muse/roam-combat | 49b44927 | God Within: free-roam combat (brick + data + mix doc) |
| 213 | muse/converter-section-lods | a74c640a | Converter: section-aware LOD parsing + gate A0 (indices) |
| 214 | muse/bannon-shows-2k26 | e334092e | Bannon's own shows from the 2K26 show creator (BANNON_SHOWS) |
| 215 | muse/wave2-models | 15fd7273 | Wave-2 conversions: Scott Hall, Boogeyman, Ricochet as main attires |
| 216 | muse/jboy-gangrel | b47c59a5 | JBOY: Gangrel → Grave (2K20 JOEMASHUPS mod) + fixed YOBJ converter + gate |
| 217 | muse/2k26-rig-mechanics | a6705daa | 2K26 universal rig + mechanics: 175-joint rig verified, 5 models retargeted |

Head-update merges (heads moved after the first merge; both clean fast-forward deltas, merged so the PRs land whole): #207 @ `71da3e18` (Blender pose renders for Vain a2+a4) → `83592570`; #208 @ `16aeefe7` (the #208 lane's own src/dist reconcile restoring 2,750 dist-only lines) → `1b7b7fa3`.

### Manual resolutions (all evidenced in PASS3.md + commit messages)

- **#153** — single src.html hunk (KayKit script vs SkeletonUtils script at same anchor): kept BOTH, ordered SkeletonUtils-then-KayKit to mirror the auto-merged dist.
- **#155** — 3 files: HTML+src bricks kept BOTH (LOAD_GATE then VARIANT_MOVES, in deploy order); `roster_movesets.json` slot-level 3-way JSON merge (theirs touched only WILDEBEEST + BANNON Chokeslam 2-6 appends, disjoint from the repair slots); assignments recomputed 78,363 → 78,383.
- **#156** — 19 files: CAPTURES + PAIRS blocks kept BOTH; 10 AKI clip JSONs add/add took OURS, blob-verified == #158 converter-v3 versions (v3 supersedes v2 by design); 5 move-map JSONs recursive 3-way merges, ZERO same-entry conflicts; 2 mocap `.cjs` kept BOTH.
- **#157** — 4 files: `BANNON_MODEL_SOURCES` JSON-level 3-way merge, ZERO overlap (43 characters); `gen_model_wiring.py` kept BOTH 1c steps, took THEIRS on hunk 2; `patch_roster.py` kept BOTH. **#157's own branch shipped desynced** (dist had 3 TITAN legacy rows its src lacked; src had BANNON/BRUTUS Repaired rows its dist lacked) — fixed by manual reconcile `e64026fd` (MODEL_LIBRARY union; new dist = committed dist + 2 src-only rows). A `gate.sh` bug was found + fixed in the same hour (it read `$?` after a pipe — `tail`'s exit, always 0 — masking the red build; now uses `PIPESTATUS` and the literal BUILD line is always read).
- **#162** — 7 HTML hunks (×2 files) + 8 harness hunks: genuine parallel-evolution merge of the single BANNON_EXERT brick (Lanes A+B strike/running vs Lane C dives). Brace trap found via brace-depth scan; all 227 script blocks pass in BOTH files.
- **#163** — 13 harness hunks (HTML merged clean). LIVE VALIDATION: `node --preamble-only` runs 23/23 PASS, 0 FAIL.
- **#171** — 1-hunk src resolve (KayKit script tag: kept OURS). Follow-up fix `2a7ced29`: #171's brick comments contain literal `</html>` 3×, tripping DOCUMENT (#171's own head already fails this gate) — reworded identically in dist+src (comment-only).
- **#189** — 1-hunk resolve in BOTH files: PLAYABILITY early-half brick (757 lines, ours) vs SELECT_OPT brick (283 lines, theirs) at the same anchor — kept BOTH.
- **#190** — add/add on `BANNON_2K26_MATCHTYPES.html`: took THEIRS (2-line styling diff). Follow-up fix `20537f10`: **#190 shipped broken on its own head** — its branch appended its 728-line 2K26 brick block AFTER `</html>`, tripping DOCUMENT. Moved the identical 64,159-byte block before `</html>` in dist+src (bricks stay last in execution order).
- **#196** — brick-level resolve of 7 hunks ×2 files: the God Within WE_DW brick (ours) and ISLAND brick (theirs) are sibling bricks from one template, so hunk-by-hunk concat would have produced one Franken-brick. Resolved by replacing the whole span with [ours' full region] + [theirs' complete 877-line ISLAND brick], extracted whole from each parent. Verified: GAMEFEEL/WE_DW/ISLAND/2K26_MODES each exactly once in both files.
- **#198** — JSON-level 3-way merges (3 files): `model_sources.json` merged by key — 0 deletions, 0 both-changed entries; ours' 43 + theirs' 19 JOEMASHUPS 2K26 chars = 62; CHAR_TARGET_HEIGHT union 62, verified consistent.
- **#200** — 1-hunk doc resolve (`HANDOFF_CURRENT_WORK.md`: both sides appended a section at EOF — kept BOTH, chronological).
- **#201** — add/add on `BANNON_2K26_ENTRANCE.html`: took THEIRS (v2, 487 lines, supersedes v1 — same pattern as #156 converter v3). NOTE: #201 does not touch `BANNON_v150.html` — the engine still carries the inlined v1 ENTRANCE brick from #190; inlining v2 is out of this PR's scope.
- **#205** — add/add on `BOOK_MATCHES.md` (12 hunks) + `BOOK_MATCHES_ROUND2.md` (3 hunks): took THEIRS (the 2026-11-20 re-sweep update; verified every ours-only line is a deliberate supersession — nothing lost).
- **#208** — 1-hunk dist resolve (vendor block: kept OURS). **Judgment call — dist rebuild direction:** #208's branch deleted 2,815 dist lines (it synced its dist DOWN toward its src, discarding web-upgrade's dist-only content). Proved all 277 of its dist additions exist in its own src, so the merge rebuilt dist←src (fix `62c59d12`) instead of the reconcile tool's src←dist direction, which would have deleted 2,219 preserved lines. The #208 lane later independently made the same fix, and merging their head-update converged cleanly.
- **#209** — add/add on `capture_2k_arenas.cjs`: took THEIRS (154 lines, a strict hardening of ours 98).
- **#213** — add/add on 4 files: took THEIRS for all 4 (section-aware LOD walk, `--lod0` filter + warnings, gate A0, docs).
- **#214** — dist 1 hunk + src 2 hunks: brick-level resolve — ours' 3,086-line tail region + explicit `})();`+`</script>` closer for ARENA_2K's IIFE (both sides relied on the ONE shared tail closer — the brace-trap pattern) + theirs' SHOWS brick. NOTE: the ARENA_2K brick is DUPLICATED in the file (pre-existing at the pre-#214 head, not caused by this merge) — flagged for follow-up.
- **#215** — 6 conflicted files: HTML H1 kept BOTH attire lines; H2 blob + `model_sources.json` JSON 3-way merge (65 chars); `texture_glbs.py` + `verify_gate.py` took THEIRS (BC7 dds_load fallback, painted-face gate handling; A0 present in both); `gen_model_wiring.py` 6 hunks (theirs' refreshing versions).
- **#216** — 5 conflicted files: HTML H1/H2/H3 kept BOTH; H4 blob + `model_sources.json` JSON 3-way merge (66 chars); `verify_gate.py` genuine two-sided merge (OURS A0 + painted-face + BC7 + theirs' UV wrap + A5/A6); `gen_model_wiring.py` took only `NEW_CANON += 'GRAVE'` (theirs' incremental fix subsumed by #215's refreshing versions).
- **#217** — merged clean (100 files, no HTML).

Fix commits on top of merges (all pushed, all gated): `e64026fd` (#157 desync reconcile), `2a7ced29` (#171 `</html>`-in-comments DOCUMENT fix), `20537f10` (#190 bricks-after-`</html>` fix), `62c59d12` (#208 rebuild dist from src), `8d5526c8` (gitleaks allowlist).

## 4. Headless boot: BOOTS WITH ISSUES

Full evidence: `boot/BOOT_REPORT.md` in the lane workdir (menu + char-select screenshots, raw logs).

Phase 4 initially FAILED on an environment cause (THREE.js never loads: all 17 vendored scripts 404 in the sparse worktree + all 13 CDN fallbacks blocked by the sandbox proxy). Phase 4b added `assets/vendor/` + `assets/js/` to the sparse checkout (measured first: exactly 932,372 B / 17 files; worktree grew 911 KB — local-only, no repo change) and re-ran:

- **THREE.js loads. Zero page errors.** No BOOT FAIL banner.
- **Time to menu: 197.6s** (3b run: 382.4s under contention — VM contention + warm caches, not game nondeterminism). Boot takes ~3–6 min on this VM (1.5 shared CPUs, swiftshader).
- **Menu screenshot-verified** (viewed with own eyes): BANNON title, ▶ PLAY, QUICK FIGHT, DIFFICULTY: VETERAN, OPPONENT: VIPER, full Creation Suite grid. Loader gate passed at a *real* menu (gameState + btnFight + screenshot confirmed).
- **Character select reached:** BANNON vs VIPER, stat bars, full match options (PLAYER vs CPU, ONE ON ONE, FIRE PIT, SINGLE FALL…), procedural RAW 2K arena in the background.
- **Fight NOT reached — designed behaviour + missing models, not an engine defect.** Both fighter GLBs 404 in the sparse tree; char select shows "⚠ BANNON — MODEL UNAVAILABLE · ⚠ VIPER — MODEL UNAVAILABLE"; the BANNON_PLAYABILITY match-start gate refuses a silent start with failed models (shows a retry/placeholder/back dialog and waits for the player's call; `startFight` fallback ignored while the gate is open). In a full checkout the GLBs would bind and the gate would proceed — **that remains unverified**.
- **Console errors: all noise, zero fatal.** Page errors 0; console errors 227 in exactly 2 groups (209× 404 + 18× CDN SSL blocks from the sandbox proxy). Failed requests hit the harness's 200 cap (true count higher); biggest item is a 99× retry storm for one missing move clip (`CIPHER_FERAL_RUN.json.jgz` in ~2s — noisy, not fatal). Only 11 console errors after the char-select click; page quiet after 393.2s.
- **Duplicate `BANNON_ARENA_2K` brick: NO harm on a working boot.** Both copies log "live" (170.7s + 188.1s); the second overwrites `window.BANNON_ARENA_2K` with an identical object. Arena GLBs fail → graceful fallback ("keeping procedural arena"). One arena renders; no doubled geometry, no errors. Only trace is the double log line.
- **"ARENA: ARENA: RAW_2K" is NOT from the duplication** — pre-existing single-copy cosmetic bug (button HTML already says `ARENA: <span id="arenaName">`, brick writes `'ARENA: '+preset` into the span). Reported, not fixed.
- **v1 ENTRANCE brick:** loads cleanly, all 12 keys present, but `play()` is called inside `startFight`, which the gate never let execute — function still unverified.
- **Loader-gate false-pass finding stands:** the predicate ("boot screen hidden + no loading text") passed at a real menu this time but would still false-pass on the failure screen; the repo harness shares it. Reported, not fixed.
- Caveats: the load-failure dialog itself was never screenshotted (harness captures menu/charselect/fight only) — recommend a post-char-select screenshot next run + raising the 200 failed-request cap. The 3a log file was accidentally overwritten (outcome recorded verbatim in the report §10.2). Still unverified: fight start + fighter binding in a full checkout, ENTRANCE `play()`, late-brick streaming, real-hardware boot time.

## 5. Enumerated but NOT merged (for Mars's call)

**34 open PRs vs `main`** — report only, per brief (not merged here):

#108 (CI self-hosted light workflows), #110 (owner-source-integration), #111 (owner-multisource), #112 (owner-arena-suite), #113 (sourcing rule — Xbox/disc), #114 (W1 Fire Pro decompile path fixes), #115 (W1 carry_firemans slot), #117 (W5 north-star systems wiring), #119 (W3 Atlas + CPU Logic), #122 (book identity assignments — 53 approved matches), #123 (UVPW reverse-engineering wire-up), #124 (pulled-in roster doc — 481 wrestlers), #125 (book character numbers), #126 (M4 WMXIX gameplay clips), #127 (M2 2K moves → No Mercy anims), #128 (M1 VPW2 movesets), #132 (D4a bios A), #133 (D4b bios B), #134 (L1 canon landing), #136 (K3 Tekken/WMXIX/KoC2 study), #137 (M3 No Mercy moves), #138 (D4c bios C), #139 (K1 AKI move study), #141 (A1 2K19 arenas), #142 (K2 2K19 per-move IK), #143 (model coverage), #145 (model-upgrade sourcing), #146 (mod-content hunt), #149 (industry pull), #164 (pre-made parts first rule), #166 (universal console — wrestling arcade), #167 (research notes — games), #175 (2K moveset library), #176 (VPW2↔KoC2 move side-by-side).

**9 PRs vs other bases (stacked PRs)** — report only, not merged here:

#116 (base `wwe2k-wireup`), #118 (base `muse/w5-northstars-wiring`), #120 (base `muse/w3-mdickie`), #121 (base `wwe2k-wireup`), #130 (base `muse/w5-northstars-wiring`), #140 (base `muse/w3-mdickie-ue`), #144 (base `muse/m5-physics-seam`), #147 (base `muse/k2-2k-move-study`), #148 (base `muse/k2-2k-move-study`).

Full titles + head branches for all 43 are in PASS3.md (§ Enumeration).

## 6. Open follow-ups (not blockers)

1. Duplicated `BANNON_ARENA_2K` brick (harmless, but should be deduped); `ARENA: ARENA:` cosmetic bug.
2. #201's v2 ENTRANCE brick exists only as a tool file; engine carries inlined v1 from #190.
3. HTML syntax checker: 1 pre-existing block-17 failure (`vm.SourceTextModule is not a constructor` — checker-environment limitation).
4. Loader-gate predicate false-passes on failure screens (repo harness shares it).
5. Stale Chromium 1194 path in 29 more harness files (only `play_and_record.cjs` was fixed).
6. Compress the 1,300 MB character GLBs (optimization follow-up).
7. Gate checks 4/6/7 need a full checkout/CI to verify; fight start + fighter binding need a full checkout to verify.
8. Claude's copy: Claude's session was due to auto-resume 2026-11-20 23:31 EST and push + merge its copy; when its copy lands, the two get folded together (better evidence wins, merge commit says which + why). Mars's handoff doc is at `~/workspace/claude-handoff-merge.md` (also on main as `docs/HANDOFF_TO_CLAUDE_MERGE.md` via PR #191).

## 7. Notes

- The roster repair/gate test scripts (`roster-research/dryrun_roster.cjs`, `repair_roster.cjs`, `gate_tests.cjs`) are workdir-only, uncommitted — consider committing them as evidence/tooling when the branch lands.
- Three children died on infrastructure mid-program (DB write timeout, sqlx pool timeout, daemon restart) and were respawned with no work lost — every phase checkpointed to disk + pushed promptly. The VM rebooted once during Phase 1.
- Go-ahead: Mars 2026-11-20 ~20:53 (plain words — complete ALL of this, don't wait for Claude).
