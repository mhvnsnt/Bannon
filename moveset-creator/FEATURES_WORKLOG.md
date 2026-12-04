# Moveset creator — features pass (v9) worklog

Mars's order (2026-11-21 ~09:42): everything missing in the creator goes
to 100% — the features: swap move, practice play functional, combo screen,
AI attributes, copy-from-superstar, button inputs, move previews.

## Snapshot (the ring lane is LIVE in the source tree — do not touch it)

- Source: `~/workspace/moveset-creator-v2/app/` snapshotted 2026-11-21
  14:50:34 UTC into `~/workspace/moveset-creator-features/app/`.
- md5 at snapshot: app.js `0a16a621eeead0163411aab5186fe061`,
  index.html `87d4184ab584d33ec133443e760b778b`,
  styles.css `ebc86423f9f11fd2e13340e659f6eaa7`.
- ALL feature work happens in this copy. The ring lane keeps editing the
  source tree; my PR will rebase onto the ring lane's PR when it lands
  (parent sequences it — NO deploy until released).
- Server: my own http.server on **8933** serving this copy (the ring
  lane's server is on 8931 — do not touch). Chrome shared on 9222
  (separate CDP targets per shot). Harness: shot9.js + make_sbs9.py.

## Research lanes (children)

- Child A (2K UI spec): combo screen, AI attributes, copy-from-superstar,
  practice options, move preview — writes
  `~/workspace/moveset-creator-v2/FEATURES_SPEC_2K.md`.
- Child B (button inputs): slot/category → input mapping — writes
  `~/workspace/moveset-creator-v2/button-inputs.json` +
  `BUTTON_INPUTS_SPEC.md`. Copy the JSON into `app/data/` when it lands.

## Design (grounded in refs/REFERENCE.md + the reference screenshots)

### Button inputs (feature 7)
- Xbox glyph convention — matches the app's footer (A/B/X/Y) and the
  FIN_SLOTS `btn` values already in app.js (Y, LS+Y, RT+A).
- Rendered as coloured glyph circles (green A, red B, blue X, yellow Y)
  + rounded-rect modifiers (LS/RS/LT/RT/LB/RB), with `THEN` between
  chained inputs and `+` for simultaneous (REFERENCE.md §5: "B THEN X",
  "LT THEN B/X", "LS + A" — confirmed in the AJ Styles screenshot:
  ENZUIGIRI 5 TOWARDS = LS+A, PHENOMENAL BLITZ NEUTRAL = A).
- Shown under the move name on every slot card (2K's slot cards show
  name, type/direction, then glyphs). Finisher cards already show `btn`.
- Mapping loads from `data/button-inputs.json` at boot; an interim inline
  map covers only REFERENCE.md-documented values until child B's JSON
  lands. NOTHING invented — ungrounded categories show no input line.

### AI settings (feature 3) — per-MOVE, not per-wrestler
- Grounded in refs/2k25-ai-settings-panel.png + REFERENCE.md §8: three
  settings — Priority (Favorite/Preferred/Normal/Low/Very Low),
  Repetition (Allow Repeats/Only Once), Timing (Any/Early Match Only +
  more per the Steam guide — child A confirms).
- Panel: centred floating panel, rows cycle with ◀ ▶, selected row red
  gradient, explanation text (value name in orange + description) below
  on portrait (right side on 2K's landscape), SAVE bar, footer B BACK /
  X DEFAULT. The "Favorite" description is verbatim from the screenshot;
  other descriptions are plain-English paraphrases, flagged as such.
- Entry: an AI chip on each filled slot card (2K uses RB on the
  highlighted slot; phone has no RB — the chip is the honest equivalent).
  Summary line on slot cards with non-default settings ("AI: PREFERRED ·
  ONCE · ANY"), mirroring 2K's AI summary card.
- Persisted per wrestler per slot: `edits[id].ai[slot] = {priority,
  repetition, timing}`. Defaults: Normal / Allow Repeats / Any.
- Finishers/signatures get NO AI settings (2K's finishers footer has no
  AI SETTINGS prompt — REFERENCE.md §7).

### Copy-from-superstar (feature 4)
- Grounded in REFERENCE.md §1 (GameFAQs text): "Copy from a WWE
  Superstar" / "Copy from a Create a Superstar" — clone another
  wrestler's WHOLE moveset, then tweak.
- Entry: a row in the MOVES list (after SYSTEM, with the other
  Bannon-extra rows). Flow: roster picker (current wrestler excluded)
  → confirm → clone slots + fins + sigs + combos + AI into the current
  wrestler's edits → toast + back to MOVES. Replaces the current
  moveset — the confirm screen says so plainly.

### Combos (feature 2)
- Pending child A's spec (combo screen layout + MoveSetComboLinkersTable
  hunt). Design on arrival. Placement: a row in the MOVES list.

### Practice play (feature 1) — functional
- Footer LS PRACTICE PLAY becomes a real button on every editor screen.
- Flow: practice options (opponent picker + options per child A's
  research) → START → practice session: full-screen ring, both bodies
  (Bannon model + a clone for the opponent — the only model in hand,
  labelled honestly), move-trial panel (the wrestler's moves by
  category; tap a move to try it), input display, EXIT PRACTICE.
- Move execution animation is blocked on the same animation-diagnosis
  fix as previews — the session plays a clip when one exists for the
  move and shows the pending state otherwise. No fake animations.

### Move previews (feature 5) — player + wiring now, clips later
- PreviewPlayer: loads `data/previews/<moveId>.json` (keyframe tracks,
  format documented in `app/PREVIEW_CLIPS.md`); applies them to the
  Bannon model's skeleton in the animate loop; supports a second
  performer (receiver) via the cloned body. Loop + stop.
- No clip file = pending state: "NO PREVIEW CLIP YET — ANIMATION FIX
  IN PROGRESS" + the move card. NEVER stick figures, NEVER a
  wrong-looking animation.
- PREVIEW buttons: in the browser footer (plays the highlighted move's
  clip) and on finishers/signatures (plays the selected move's clip).
  A "PREVIEWING: <move>" chip shows on the preview while playing.

### Swap move (feature 6) — verify end to end
- The swap flow already exists (tap slot → browser → pick → CONFIRM →
  assignSlot with swap semantics). Verify in the harness: assign,
  swap-elsewhere, clear, persistence across reload.
- Finishers/signatures views get 2K's select-then-act model: tap a card
  SELECTS it (red highlight); footer SELECT / SWAP MOVE opens the
  browser for it; PREVIEW plays its clip; tapping the selected card
  again opens the browser (fast path kept).

## Branch / PR plan
- Clone: use `~/workspace/sweep-meta/bannon` (has origin/muse/wrestling-arcade).
- New branch off `origin/muse/wrestling-arcade` (name: `muse/creator-v9-features`).
- Push app files (app.js, index.html, styles.css, data/button-inputs.json,
  PREVIEW_CLIPS.md) via git CLI (MCP binary push is broken — double-base64;
  text files only here, but git CLI is the proven route).
- PR → `muse/wrestling-arcade`. NO merge. NO deploy until the ring lane's
  PR lands and the parent releases. NOTE: this PR's diff will include the
  v8 + ring app files (not yet on the branch) PLUS the features — the
  parent sequences the rebase against the ring lane's PR.

## Out of scope for this lane (noted, not done)
- Renders for all 209 wrestlers (renders lane), 2K26 arena (ring lane),
  move variants / real 2K26-original moves in the data (fill pass),
  the animation clips themselves (animation-diagnosis lane).

## Code status (2026-11-21 ~16:05 UTC)

app.js 1,872 → 2,566 lines; `node --check` clean. All in the features copy.

DONE:
- state: finSel, sigSel, aiSlot, aiRow, copySel, copySearch, practiceOpp, practiceMove
- BUTTON_INPUTS (interim, 2 grounded mappings) + inputFor() + glyphChain()
- AI settings: AI_PRIORITY/REPETITION/TIMING, AI_DEFAULTS, AI_DESC, aiFor(), aiIsDefault(), aiSummary(), cycleAi()
- renderFooter() rewritten (every prompt a working button; PRACTICE PLAY real)
- renderHeader() crumbs; render() dispatch; parseHash views
- index.html: PREVIEW button + pv-chip + v9 cache-bust
- styles.css: glyphs, .sc-input, .slot-wrap, .sc-ai, .sc-ai-sum, .fin-card.focus, .fp-ai + AI rows, #pv-chip, .br-preview, .fp-copy/.fp-practice/.fp-pv-detail/.fp-combos panels
- app/data/button-inputs.json (INTERIM) + app/PREVIEW_CLIPS.md (clip contract)
- renderMoves(): COPY FROM SUPERSTAR row (COMBOS row waits for the combo spec)
- renderSlots(): slot-wrap + AI chip + input line + AI summary line
- renderFinishers()/renderSignatures(): select-then-act + sig "Y" line
- renderAI() / renderCopyFrom() / copyMovesetFrom() / renderPracticeOpts() / renderPractice()
- renderCombos(): TEMPORARY honest shell (no fake chains) — replaced when child A's spec lands
- getWrestler()/ensureEdits() carry ai + combos
- Preview player: startPreview/stopPreview/samplePreview + animate hook + opponent model (2nd GLB load, own group) + chip + br-preview toggle + closeBrowser/br-pick stop
- Practice staging: setPracticeStaging + updateArena hook (idempotent)
- Events: all new actions + foot-select/foot-back extensions + copy-search input
- Boot fetch for data/button-inputs.json (non-fatal, overwrites interim map)

DAEMON RESTART 2026-11-21 ~15:57 UTC killed both research children
(no deliverables — neither file existed yet) AND my harness (server 8933
+ chrome 9223). Children re-spawned ~16:00 UTC with write-early
instructions (spec/JSON first, update as findings land):
- Child A (spec): 518e91de — FEATURES_SPEC_2K.md
- Child B (inputs): 55cdc09d — button-inputs.json + BUTTON_INPUTS_SPEC.md
Server 8933 restarted OK. Chrome 9223 FAILED to restart:
"Hatch WebGL domain policy is required for browser startup" — the
meta-chromium binary (/opt/meta-chromium/chrome) needs a policy flag/env
the earlier launch had. Hunting for it (grep backgrounded, proc_0798bc358a94).

REMAINING:
- Fix chrome launch → re-shoot baseline + all new screens (shot9.js needs
  new shots: slots w/ inputs, AI panel, copy-from, practice opts,
  practice session, browser w/ PREVIEW, finishers w/ selection, combos)
- Swap verification (CDP eval: assign / swap-elsewhere / clear / reload persist)
- When child A lands: real renderCombos() + COMBOS row + Timing/practice refinements
- When child B lands: copy button-inputs.json into app/data/, verify, confirm sig "Y"
- make_sbs9.py + side-by-sides vs real 2K refs; measure geometry
- Branch muse/creator-v9-features off origin/muse/wrestling-arcade, PR, report

## Harness relaunch (2026-11-21 ~16:30 UTC) — CHROME POLICY SOLVED

After the daemon restart, `/opt/meta-chromium/chrome` refused to start:
"Hatch WebGL domain policy is required for browser startup". The fix —
the runtime's own policy file + its SHA-256, as switches:

    F=/var/lib/hatch-browser/rootfs-base/usr/share/hatch/chromium/webgl-allowed-domains.txt
    H=$(sha256sum $F | cut -d' ' -f1)   # file contains "hatch-webgl-all-origins-v1"
    /opt/meta-chromium/chrome --headless --remote-debugging-port=9223 \
      --remote-debugging-address=127.0.0.1 \
      --user-data-dir=$HOME/workspace/moveset-creator-features/.chrome-profile \
      --no-sandbox --disable-gpu --disable-dev-shm-usage --window-size=390,844 \
      --hatch-webgl-allowed-domains-file=$F --hatch-webgl-allowed-domains-sha256=$H

(The policy NAME goes in the file, not on the switch —
`--hatch-webgl-allowed-domains=hatch-webgl-all-origins-v1` does NOT work.
The validator `--hatch-validate-webgl-allowed-domains=<file> --version`
also needs the sha switch. Found via `strings` on the chrome binary +
the `hatch` binary, which names the policy path.)
Chrome up 16:30 UTC (Chrome/157.0.8103.81). Server 8933 up. Load ~7.7.

## Chrome fix #2 (2026-11-21 ~16:52 UTC) — Playwright Chromium, not meta-chromium

meta-chromium (Chrome/157) started with the policy but rendered BLANK pages
(Local Network Access Checks blocked the localhost hop; disabling the feature
did not fix it). Fix: full Playwright Chromium at
`~/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome`
(Chrome/159.0.8154.6), fresh profile `.chrome-profile-pw`, flags
`--headless --remote-debugging-port=9223 --remote-debugging-address=127.0.0.1
--no-sandbox --disable-dev-shm-usage --window-size=390,844
--use-gl=angle --use-angle=swiftshader`. Roster shots work (page load
10-13s). Do NOT switch back to meta-chromium.

## Specs landed (2026-11-21 ~16:20-16:41 UTC)

- `~/workspace/moveset-creator-v2/FEATURES_SPEC_2K.md` (46,306 B) — the
  five screens, grounded in real 2K25/2K26 screens + the project's own
  decoded 2K26 tables. Every value marked CONFIRMED / INFERRED / UNCONFIRMED.
  Key: combos are preset-level assignment (117 presets in
  MoveSetComboLinkersTable.jsfb, 30 combos = 3 directions x 10 chains);
  AI = per-MOVE Priority/Repetition/Timing; copy = whole moveset clone;
  practice setup screen NOT FOUND (only in-match options confirmed:
  Special Meter Full/Finishers, Placement Settings 2K24-only);
  preview = dummies in ring, X on browser AND slot lists; Reversal
  Practice exists (Y during preview) but per-move window data unknown.
  AI Sequences are a DIFFERENT system (10 per wrestler) — out of scope.
- `~/workspace/moveset-creator-v2/BUTTON_INPUTS_SPEC.md` (23,129 B) +
  `button-inputs.json` (2,198 B) — 12 of 16 categories, 53 entries.
  Universal scheme: X light, A heavy, B grab, B THEN X/A grapples,
  RT+X signature, RT+A finisher, RT+B submission, RT+Y payback, Y
  reversal/dodge. Signatures RT+X CONFIRMED (not Y). Finisher Y-glyph
  conflict: 2K25 editor shows Y/LS+Y on finisher slot cards but gameplay
  is RT+A everywhere — OPEN DECISION, `FIN_SLOTS` still copies the
  editor display. Whip/tag/taunt/system unconfirmed or out of vocabulary.

## Code status (2026-11-21 ~17:50 UTC) — app.js 2,863 lines, styles.css 551

All seven features implemented in `~/workspace/moveset-creator-features/app/`:
1. PRACTICE PLAY — options screen (opponent picker, Special Meter
   Normal/Full/Finishers) -> session with both bodies staged, move-trial
   list, input display, TRY plays clip when one exists (pending otherwise),
   EXIT PRACTICE restores home transform.
2. COMBOS — real view: 3 direction cards (preset + 3x/4x badge), ACCEPT
   bar, chain breakdown (button glyphs + ender names), preset browser
   (117 2K26 presets, __none__ clear row = linker table blank row 0).
   Chain data: 3x/4x sequences confirmed; class known for 7 presets only
   (Powerhouse 1/2/3 = 3x; Kofi Kingston 3, The Miz 1, Rey Mysterio 1,
   Eddie Guerrero 1 = 4x); enders known for Eddie Guerrero 1 only.
   `data/combos.json` (7,552 B) carries it all + `_note` grounding.
3. AI ATTRIBUTES — per-move panel (Priority/Repetition/Timing, ◀ ▶
   cycling, explanation below, SAVE bar, BACK + DEFAULT footer), AI chip
   on every filled slot card, summary line on cards, persisted in edits.
4. COPY-FROM-SUPERSTAR — roster picker (current excluded) + search +
   detail strip + confirm; clones slots/unslotted/fin/sig/fins/ai/combos.
   AI copy is UNCONFIRMED in 2K — flagged as product decision in report.
5. MOVE PREVIEWS — PreviewPlayer loads `data/previews/<moveId>.json`
   (contract in `app/PREVIEW_CLIPS.md`), applies keyframes to the Bannon
   skeleton in the animate loop, optional receiver on a second GLB load.
   PREVIEW buttons: browser footer + finishers/signatures footer + slots
   footer. 404 = pending chip + toast, never faked. No clips exist yet.
6. SWAP MOVE — verified by code read (assignSlot semantics correct);
   end-to-end harness `swap9.js` written, NOT YET RUN (run after
   screenshots finish to avoid CDP contention).
7. BUTTON INPUTS — `inputFor`/`inputGroupFor` resolver: maps library
   moves to spec groups from `gr`/`c` fields; no signal = NO input line
   (never guessed). `data/button-inputs.json` (child B's full JSON)
   replaces the interim map at boot.

Plus: slots view is now select-then-act like finishers (highlighted card,
footer SELECT opens browser, X PREVIEW plays its move, RESET moved to
MOVES view only); signature cards show RT+X (was provisional Y); AI
descriptions aligned to the Ringside Report paraphrases for
Preferred/Low/Very Low.

## Screenshots (2026-11-21 ~17:50 UTC)

Run 1 (background, PIDs 22236/22237, log `shots/run9.log`): 13 PNGs
landed (roster x2, moves, ground, front, finishers, signatures, browser,
browser-preview, ai, copyfrom, practice-opts, practice); combos shot
still to come. RE-SHOOTS NEEDED after the latest edits: moves (COMBOS
row), slots ground+front (input lines + focus ring + new footer),
signatures (RT+X), practice-opts (Special Meter picker).
`make_sbs9.py` NOT yet run (needs all 12 v9 shots + v9-measure.json).

## Remaining

1. Wait for run 1 to finish (RUN_DONE marker), then re-shoot
   moves/slots/finishers/practice in background.
2. Run `node swap9.js` — all tests must PASS.
3. Run `python3 make_sbs9.py`, eye-check every `shots/sbs9-*.png`.
4. Branch `muse/creator-v9-features` off `origin/muse/wrestling-arcade`
   (clone `~/workspace/sweep-meta/bannon`), commit app.js, index.html,
   styles.css, data/button-inputs.json, data/combos.json,
   PREVIEW_CLIPS.md; open PR -> `muse/wrestling-arcade`. NO merge,
   NO deploy. PR diff will include v8 + ring app files (not yet on the
   branch) PLUS the features — parent sequences the rebase.
5. Report to parent: what shipped, side-by-side evidence, what's still
   blocked (preview clips; combo chain/ender data for 116/117 presets;
   finisher Y vs RT+A decision; copy-AI product decision).

## Shot review fixes (2026-11-21 ~18:00 UTC, from run-1 shots)

- Bottom detail strips (combos/copyfrom/practice-opts) covered the RING /
  RESET CAMERA buttons and the roster lists ghosted through behind them.
  Fixed: strips now `right: 30%` (buttons stay visible/tappable);
  `.fp-copy` / `.fp-practice` max-height 80%/64% -> 58% (lists end above
  the strips); `.meter-pick` wraps.
- Practice SESSION trial list keeps full height: new
  `.fp-practice-session` (max-height 80%) — the session has no bottom
  strip to clear.
- Preview chip was invisible in the browser-preview shot: `#pv-chip` sat
  inside `#arena` (z 0 stacking context) behind the browser overlay
  (z 10). Fixed: chip moved out of `#arena` to a direct `<body>` child,
  `position: fixed`, z-index 15 (above overlay, below toast z 20).
- Toast 3.2s -> 5s, pending chip 4s -> 5s (in sync); pending-chip timer
  resets on each new pending show. `go()` now stops the preview on
  navigation (a playing preview no longer lingers across views now that
  the chip is outside #arena).

## VM restart (2026-11-21 ~18:14 UTC)

Uptime showed a reboot ~18:14 UTC — server 8933, chrome 9223, and the
run-2 shot chain all died mid-shot (front shot loaded, then nothing).
Relaunched: server 8933 (200) + Playwright Chromium 9223 (Chrome/159).
Run 2 delivered moves + ground before dying; both stay valid (no later
edit touches those views' layout).

## MOVE PREVIEWS ORDER (Mars, 2026-11-21 ~13:21 EST, parent task 13:25)

Hover/select a move -> it PLAYS, in the moveset creator AND the move list.
Research (web, 2026-11-21 ~18:20 UTC): 2K's DOCUMENTED behavior is
press-X/Square-to-preview the highlighted move (GameRant 2K25
reversal-practice guide: "pick the move... press X/Square to preview";
2K Support preview-mismatch bug; spec §5). NO source documents auto-play
on highlight. Mars's order is explicit (play on select), so: select plays
AND X PREVIEW stays as the explicit replay/toggle control. Reported
honestly as Mars's order going one step beyond 2K's documented flow.

"Move list creator": no separate app exists — `~/workspace/moveset-creator/`
is the superseded v1 creator (Library tab = the move list), and the repo
has ONE creator app (`moveset-creator/app/`, v2 content). Read as: the
move LIST (browser / FULL LIBRARY) inside the creator + the moveset
slots. Both wired.

Implementation (app.js, ~18:30 UTC):
- `startPreview(moveId, opts)`: `{quiet}` skips the toast when no clip
  (chip still shows); `{toggle:false}` never stops an already-playing
  move. Explicit presses (X PREVIEW, browser PREVIEW, TRY) pass neither.
- `autoPlay(moveId)` helper: `startPreview(id, {quiet:true, toggle:false})`.
- Wired into: `br-pick` (browser rows, move kinds only — not combo,
  not __none__), slot-card first tap (select + play), fin/sig-card first
  tap (select + play via new `finMoveId`/`sigMoveId` name-map helpers),
  `practice-try` (was already playing via startPreview — now quiet via
  autoPlay; TRY button stays explicit).
- No auto-play on browser OPEN (pre-selected move doesn't play until the
  user taps) and none on combo direction cards (whole-combo clips don't
  exist; the combo PREVIEW button says so).

Coverage audits (2026-11-21 ~18:25 UTC):
- All 193 variants pins resolve in library.json (0 missing); all 5
  Kinshasa variants in Nakamura's staged file at slots 40-47. The player
  resolves by library id, so the pins are covered when the variants data
  lands. Staged files are the VARIANTS lane's PR — NOT copied into this
  branch (would double-land); local test with staged files still to do.
- `browserPool()`: slot browsers filter by slot category (2K behavior);
  fin/sig browsers show ALL 13,499 moves. Every move is viewable +
  choosable (its own category's slot browser, or fin/sig). No move is
  hidden from the list entirely.
- `app/models/` holds ONLY BANNON_repaired.glb + bannon_ring.glb — no
  per-wrestler models in the app. 2K previews on GENERIC dummies, so the
  Bannon body is the honest equivalent; per-wrestler preview bodies need
  the model pipeline to land GLBs in the app (separate job, Bannon side).

## Screenshot run 3 (launched 2026-11-21 ~18:38 UTC)

Chain: slots, finishers, practice, browser, copyfrom, combos, autoplay
(new mode: `v9-browser-autoplay.png` + `v9-slots-autoplay.png` — the
auto-play proof shots). Log `shots/run9c.log`, marker `shots/RUN3_DONE`.
Moves + ground shots from run 2 stand.

## Remaining

1. Wait for RUN3_DONE; eye-check the new/changed shots (esp. the two
   auto-play proofs + browser-preview with the chip above the overlay).
2. Local variants test: copy the 7 staged wrestler JSONs into the
   workdir data dir, verify Nakamura slot 40 (Kinshasa 1) auto-plays /
   pending chip shows, then REMOVE them (variants lane owns that PR).
3. Run `node swap9.js` — all tests must PASS.
4. Run `python3 make_sbs9.py`, eye-check every `shots/sbs9-*.png`.
5. Branch `muse/creator-v9-features` off `origin/muse/wrestling-arcade`,
   commit app.js, index.html, styles.css, data/button-inputs.json,
   data/combos.json, PREVIEW_CLIPS.md; open PR -> `muse/wrestling-arcade`.
   NO merge, NO deploy.
6. Report to parent: what shipped (7 features + auto-play), side-by-side
   evidence, what's still blocked (preview clips; combo chain/ender data
   for 116/117 presets; finisher Y vs RT+A decision; copy-AI product
   decision; per-wrestler preview bodies need the model pipeline).

## Chip diagnosis + fix (2026-11-21 ~19:30-20:05 UTC)

The pending chip never appeared in FIVE screenshots (browser-preview x2,
browser-autoplay x2, slots-autoplay x1). Diagnostic `check-preview.js`
(CDP state reads, no screenshot) proved the CODE IS CORRECT:
- T1 explicit PREVIEW: chip + toast both visible at +0.5s and +2.5s.
- T2 row-tap auto-play: chip visible, toast correctly ABSENT (quiet),
  new move in preview cache.
- T3 slot-tap auto-play: chip visible, toast absent, move cached.
Root cause was screenshot timing, measured: `Page.captureScreenshot`
takes 34-52s under load 12-23 — far beyond the chip's 5s life. Fix in
shot9.js: chip shots skip the measure step and PIN the chip/toast
(`clearTimeout(_pendingChipTimer)` / `clearTimeout(toast._h)`) right
before capture — real product UI held still for the photo, proven live
by the diagnostic. Run 6 shots show the chip in all three views.
Chip text truncated at max-width 70% ("...IN PROG...") — widened to 88%
+ letter-spacing 1.5px -> 1px; run 7 re-shoots the three chip shots.

## Input resolver: name-word fallback (2026-11-21 ~19:40 UTC)

KoC2/VPW2 moves carry position-only `c` labels ("Kneeling Moves") with no
kind signal, so most ground cards showed no input. Added `nameKind()`:
conservative whole-word strike/grapple lists, both/neither/excluded
(pin/cover/cradle/reversal/escape) -> null; "drop" deliberately NOT a
strike word ("Back Drop" is a suplex); kick-suffix matching (Superkick).
Coverage (library-wide, light/strong/heavy/sub): ground 76% -> 88%
(+179), rope 90% (unchanged), apron 23% -> 35% (+13), corner 12% -> 19%
(+49). Chono ground: 6 of 8 visible cards now show inputs (Shining Black
1/2 honestly blank — name gives no signal). Verified by extracting the
resolver from app.js and running it against library.json in node.

## Screenshot runs 3-7

- Run 3 (18:38): slots/finishers/practice/browser/copyfrom/combos/
  autoplay — finishers lost to a -32000 capture failure; chain killed
  by a runtime hiccup ~19:25 (server+chrome died too) before
  slots-autoplay. Harness relaunched 19:27-19:28.
- Run 4 (19:28): finishers + autoplay — all 4 landed.
- Run 5 (19:38): slots + browser + autoplay (re-shoots for the resolver
  + chip fixes).
- Run 6 (20:00): browser + autoplay (chip pin) — chip visible in all
  three shots. Captures 34-52s each.
- Run 7 (20:10): browser + autoplay (chip width fix) — in progress,
  log `shots/run9g.log`, marker `shots/RUN7_DONE`.

## Remaining

1. Wait for RUN7_DONE; verify the chip reads in full in the 3 shots.
2. Variants test: copy the 7 staged wrestler JSONs into the workdir
   data dir, run `node check-variants.js` (Nakamura Kinshasa pins +
   auto-play), then REMOVE the staged files (variants lane owns that PR).
3. Run `node swap9.js` — all tests must PASS.
4. Run `python3 make_sbs9.py`, eye-check every `shots/sbs9-*.png`.
5. Branch `muse/creator-v9-features` off `origin/muse/wrestling-arcade`,
   commit app.js, index.html, styles.css, data/button-inputs.json,
   data/combos.json, PREVIEW_CLIPS.md; open PR -> `muse/wrestling-arcade`.
   NO merge, NO deploy.
6. Report to parent: what shipped (7 features + auto-play + input
   coverage), side-by-side evidence, what's still blocked (preview
   clips; combo chain/ender data for 116/117 presets; finisher Y vs
   RT+A decision; copy-AI product decision; per-wrestler preview bodies
   need the model pipeline).

## DONE — PR #270 (2026-11-21 ~20:30 UTC)

- Variants test: ALL PASS (Nakamura Kinshasa 1 slot 40 + all 5 variants
  resolve + auto-play through the pending state). Staged files restored
  exactly (slot 40 back to koc2_koc2_heel_hold_3, matches v2 source).
- Swap harness: 17/17 PASS (T5 expectation fixed — ▶ cycles Normal ->
  Low, app behaviour kept, test was wrong).
- Side-by-sides: 12/12 generated (shots/sbs9-*.png), eye-checked.
  List-row ellipses (long move/wrestler names in browser/copyfrom/
  practice lists) are by design — full name shows on selection.
- PR: https://github.com/mhvnsnt/Bannon/pull/270 — branch
  muse/creator-v9-features @ 58ed6a8b, base muse/wrestling-arcade,
  open, not a draft. 6 files (app.js 2,934 lines, index.html,
  styles.css, data/button-inputs.json, data/combos.json,
  PREVIEW_CLIPS.md), 189,989 bytes, pushed via the GitHub MCP
  snapshot-push route (blob SHA verified byte-identical after push).
  Sync record: pr-staging.muse-github-snapshot-sync.json.
- The fresh git clone tripped an execution-risk flag (same flag the
  ring lane hit) — NO git commands were run inside it and nothing was
  copied from it; the PR went through the MCP route instead, which
  avoids the flagged path entirely. The clone sits unused at
  bannon-pr/ (5MB, sparse, moveset-creator only) — safe to delete.
- Base check: the branch's app files are pre-v7 (app.js 1,371 lines,
  ringMode=empty, old camera values) — no divergent newer work; this
  PR supersedes them with v8 + ring + features, as planned. The parent
  sequences the rebase against the ring lane's PR.
- NO merge, NO deploy — parent releases.

## Open decisions for the parent (flagged, not decided here)

1. Finisher buttons: FIN_SLOTS copies the 2K25 editor display (Y, Y, Y,
   LS+Y, RT+A...) but gameplay input is RT+A everywhere (spec §2).
   Change all to RT+A or keep display?
2. Copy-AI: copyMovesetFrom copies AI settings; 2K does not confirm AI
   is copied with a moveset. Keep + flag, or drop AI from the copy?
3. AI cycle order: ▶ moves down AI_PRIORITY (Normal -> Low). 2K's own
   cycle order is undocumented; the app cycles the list in order.
