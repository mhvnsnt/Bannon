# Lane F — Branding + HUD + version labels + menu flow: record

Date: 2026-11-23. Author: lane F (one of seven parallel playtest-fix lanes).
Status: **authored + headless-proven, workspace only — NOT live, NOT in the repo.**
The live build is still stale (5,614,597 B, 2026-11-22 16:49 GMT). Done means
visible at http://132.145.194.139/bannon/BANNON_v150.html — nothing here is
done until the deploy + phone check happen.

## Reconcile first (what was already staged, built on not over)

Read before authoring: `~/workspace/bannon-fixes-2k26/RECORD.md` and the
staged FIXES bucket (`~/workspace/bannon-424-merge-prep/buckets/FIXES/`,
35 files). Base engine spliced/tested against:
`~/workspace/bannon-424-merge-prep/combined-proof/BANNON_v150.html`
(6,622,245 B, sha256 `0b8a058b…`, anim-live + playability + performance
already spliced). This lane adds ONE brick + exact-string edits on top of
that engine. Nothing in the FIXES bucket covers branding, HUD overlap,
version labels, or creator gating — no overlap, nothing re-authored.

Already in the engine, reused rather than rebuilt:
- The MENU-ONLY CREATION BUTTONS brick (2026-11-21) already hides the
  CREATE-A-ARENA / CREATE-A-SHOW floating buttons off the main menu
  (250 ms tick, `gameState === 'menu'` + mainMenu visible). This lane
  keeps it and fixes the hole *behind* it (panels left open across match
  start + unguarded openers), not the buttons themselves.
- The Creation Suite router (`BANNON_CREATION_SUITE`, one CREATE tile
  that opens a panel routing to every creator flow) already exists. This
  lane uses it as the single creator door instead of building another.
- `body.match-live` already exists (added by startFight, removed by
  show('mainMenu')). This lane uses it as the HUD gate instead of
  inventing a new match signal.
- The BANNON_SHOWS rebrand table + the repo's own show-image registry
  already hold the Bannon brands and artwork (see F1).

## Defect → cause in the code → fix

### F1 — Ring apron repeats "RAW 2K", background screens read "RAW 2K"
- Cause: the engine boots on preset `BUC`, but the 2K Arena brick's
  "procedural-last default" (Mars 2026-11-20) switches any non-2K boot
  preset to `RAW_2K` — real 2K19 MSG geometry — "so the player never
  sees a procedural arena first". `RAW_2K`'s entry in
  `window.ARENA_PRESETS` carries `label:'RAW 2K'`, and the ring skirt
  (`_makeApronCanvas(P.label, …)`) and the titantron
  (`_makeTronCanvas(P.label, …)` + `BANNON_TRON.set(P.label, …)`) paint
  that label straight onto the apron and screens. The 2K arena brick's
  own `screenTexture()` already draws `BANNON` big on the GLB screens,
  but with a `2K ARENA` subline.
- Fix (two layers):
  - Splice text edits E7–E10 rewrite the four 2K19 sets in place
    (both copies — the 2K arena brick occurs TWICE in this engine, so
    every one of its strings is edited x2): `RAW_2K` → BUC,
    `SMACKDOWN_2K` → JPCW, `WRESTLEMANIA_2K` → AWE, `NXT_2K` →
    The Proving Ground / `PROVING`, with the rebrand-table accents
    (BUC gold 0xffcf33, JPCW blue 0x33ccff, AWE gold 0xffcc33, PROVING
    grey 0x7f8c8d), promo taglines UNDERGROUND / STRONG STYLE / GLOBAL
    SPECTACLE / PROVE IT, and the GLB screen subline `2K ARENA` →
    `BANNON ARENA`.
  - Runtime brick `_frag_BANNON_BRANDING_HUD.js` relabels
    `window.ARENA_PRESETS` (the table the apron/tron canvases actually
    read) on load, after every `setArenaPreset` call (wrapped), and
    again at +2 s for lazily registered K26 profiles; it also wires the
    repo's own brand image paths onto the presets (BUC/JPCW/AWE
    logo+apron+titantron from `assets/images/shows/<brand>/`) and
    rebuilds the arena when the active preset was relabelled.
  - The preset KEYS (`RAW_2K` etc.) and the GLB geometry are unchanged,
    and the default switch still lands on the real 2K19 geometry — only
    the player-facing names change. That keeps the standing
    procedural-last rule intact.
- Route (owner redirect): ALREADY-DONE source. Brand names come from the
  BANNON_SHOWS brick's 17-brand rebrand table (`rebrandFrom` column:
  RAW set → BUC, SMACKDOWN set → JPCW, WRESTLEMANIA set → AWE, NXT set
  → PROVING). Artwork comes from the engine's own image registry
  (`BANNON_IMAGE_SLOTS`, slots 20011–20015/20111–20115/20211–20215).
  No new artwork invented. The runtime glue (relabel + wrap) is
  from-scratch Bannon-side code because no 2K26 source exists for
  Bannon's own preset table.

### F2 — HUD overlap + HUD visible behind the menu
- Cause: `#hud` (`position:absolute; inset:0`) had NO visibility rule
  at all, and neither did `#mobileControls`, `#topRightBtns`,
  `#kb-hints`, `#tauntCluster` or `#btnTag` — so ROUND 1, PAUSE,
  DODGE, LIGHT/HEAVY and the touch controls stayed visible in the page
  behind the menu. The AUTOPILOT chip (`#ap-chip`, Brick 48) is fixed
  `left:12px; bottom:12px` — exactly the bottom-left corner where the
  CREATE hub tile lands — and it stays on screen during a match. The
  taunt D-pad (centre label `T`) and the TAG button (label `LB`,
  injected by the tag-chemistry brick at `left:96px; top:80px`) float
  over the ring view at the top of the screen.
- Fix (brick CSS + small JS):
  - `body:not(.match-live) #hud, #mobileControls, #topRightBtns,
    #kb-hints, #tauntCluster, #btnTag, #craneStick, #pillBtns
    { display:none !important; }` — the match HUD exists only inside
    a match.
  - `#ap-chip` moves to top-right under the version badge
    (`right:6px; top:22px; max-width:46vw`, ellipsis) and is hidden
    during a match (`body.match-live #ap-chip { display:none }`). It is
    a dev-builder widget; the player never needs it mid-fight.
  - `#tauntCluster` and `#btnTag` dock into the bottom control row
    (`left:76px` / `left:148px`, `bottom:calc(230px + safe-bot)`,
    portrait 248px) — right of the pill buttons, clear of the joystick
    (bottom 90–218px), the action grid (bottom-right) and the crane
    stick. The TAG button is relabelled `TAG` with a small `LB` sub.
  - `#mainMenu { padding-bottom:64px }` so no tile can sit under a
    docked chip again.
- Route: from-scratch Bannon-side glue (no 2K26 source exists for
  Bannon's HUD layout). Positions are the engine's own control geometry,
  only re-docked.

### F3 — Version labels disagree everywhere
- Cause: four unconnected sources. The file is `BANNON_v150.html` but
  the static `<title>` says v151; `window.CODEX.version` is `'v91'`
  and a brick paints the title/badge from it (`'BANNON — FIGHTER v91'`
  at load +1500 ms); the menu footer is a hardcoded `v77 · WWE 2K26
  CONTROLS · VISCERAL PRO WRESTLING`; and `window.BANNON_BUILD` is the
  `__BANNON_BUILD__` placeholder, which parses to 0 because CI never
  stamps the repo source — so the build badge prints
  `BUILD — (unstamped source)`.
- Fix (one version, `v150`, from the file itself):
  - Splice E1–E4: title → `BANNON v150`; CODEX `version:'v91'` →
    `'v150'`; footer → `v150 · BANNON CONTROLS` (which also drops the
    WWE wording from the footer); `__BANNON_BUILD__` stamped to `150`
    from the engine filename, the way CI stamps `dist/BANNON.html`.
    The `(unstamped source)` literal stays in the badge code as the
    honest fallback branch for a genuinely unstamped file — what proves
    the stamp is the placeholder being gone and `var s="150"` in place.
  - Runtime brick reads `BANNON_BUILD` first (falls back to 150),
    writes `BANNON v150` into the title, the `ver-badge` and the menu
    footer, and repaints at +1700 ms / +3200 ms and on a 500 ms drift
    check (the CODEX brick repaints at +1500 ms). Exposed as
    `window.BANNON_BRANDING_HUD.versionString()`.
- Route: from-scratch stamping + paint logic; the version itself is the
  file's own name, not invented.

### F4 — Menu crowded with creator/dev buttons; creator UI fires mid-match
- Cause (menu): the hub grid shows ~18 tiles side by side — SUPERSTAR,
  MOVE FORGE, MODELS, CREATIVE CTRL, STUDIO, DIRECTOR, ARENA, UNIVERSE,
  ARENA CREATOR, ENTRANCE, ARCADE, IMAGES, FACE LAB, MOVESET, CREATE,
  MOVE SET, MOVESET STUDIO, CREATE 2K26 — most of them creator/dev
  editors, mixed in with the player path.
- Cause (mid-match pop-ups), found in code:
  - `winnerMenu` is in `PREVIEW_OVERLAYS`, so `show('winnerMenu')`
    adds the `preview-dock` class and the `● LIVE PREVIEW — EDITS
    SHOW ABOVE` chip to the WIN screen. That is the D17 LIVE PREVIEW
    chip: the win screen is classed as an editor overlay.
  - The `CREATE-A-SHOW` panel (and Create-A-Arena / Creation Suite /
    match-types panels) is a standalone fixed div, not in the `OVERLAYS`
    list `hideAll()` hides — so a panel opened on the menu survives
    match start untouched. The exact tap that opened it in the audit
    sessions is NOT proven from the files (the audit itself records the
    trigger as unknown); the hole is fixed at both ends instead of
    guessing a trigger.
  - The `m` key handler calls `openCreator()` with no gameState guard,
    and `openCreator()` itself sets `gameState='pause_creator'` when
    called mid-fight — an unguarded creator door straight into a match.
    (`movesBtn` is already hidden in a match by `body.match-live` CSS,
    so it cannot be tapped there; the `m` key and the panel APIs could.)
- Fix (brick):
  - Menu: dev tiles (MOVE FORGE, MODELS, CREATIVE CTRL, STUDIO,
    DIRECTOR, ARENA CREATOR, ENTRANCE, IMAGES, FACE LAB, MOVESET,
    MOVE SET, MOVESET STUDIO, CREATE 2K26) are hidden on the hub
    (`display:none`, kept clickable) and re-offered as a DEV TOOLS
    section inside the Creation Suite panel, which rebuilds on every
    open; a MutationObserver catches late-added tiles. The hub keeps
    SUPERSTAR, ARENA, UNIVERSE, ARCADE and the one CREATE door. The
    PLAY → mode select → character select → FIGHT tiles are untouched.
  - Match: `openCreator`, `openCreationSuite`, `BANNON_CREATE_SHOW_2K26.open`,
    `BANNON_CREATE_ARENA_2K26.open`, `BANNON_2K26_CREATION.openHub`
    are wrapped to refuse (logged in `refusals`) while in a match;
    `startFight` is wrapped to close every creator panel first;
    a 500 ms watchdog closes panels on any transition into `fight`;
    `show()` is wrapped to strip `preview-dock` from `winnerMenu`.
    Splice E5 also removes `winnerMenu` from `PREVIEW_OVERLAYS`.
- Route: from-scratch Bannon-side glue on the engine's own panels and
  APIs. No creator flow is removed — every editor is still one tap away
  on the menu, inside the Creation Suite panel.

### D18 — Rope colour inconsistent between camera angles
- NOT fixed here. Lane E owns it (staging dir `E-camera/` exists).
  This brick does not touch ropes. If lane E does not take it, it is
  still open, not silently done.

## What is still refused / gated (not faked)

1. **PROVING brand is a proposal, not owner-confirmed.** The rebrand
   table marks NXT → PROVING `proposal:true`. The label is applied
   because the task requires the 2K name out of the game, but the owner
   has not confirmed PROVING as the NXT set's brand. If he picks
   another name, it is a one-line change in `BRAND_MAP` + the four
   splice lines.
2. **PROVING has no brand images.** No logo/apron/titantron for
   PROVING exists in `BANNON_IMAGE_SLOTS`. Its preset keeps those
   fields null and the engine's own canvas fallback paints the word
   PROVING. No artwork was invented to fill the gap.
3. **The D17 CREATE-A-SHOW panel's exact historical trigger is
   unproven.** The audit records it as unknown. Fixed at both ends
   (close on fight start + refuse openers in a match), which covers
   every opener in the code — but if a new opener is added later
   without going through the guarded APIs, it will not be caught.
4. **Other `WWE 2K26` strings remain in code comments and data
   provenance** (e.g. "37 real 2K26 arenas from .arenaprofile files",
   the `BRANDS` source list in Create-A-Show, brick header comments).
   Those are honest source notes, not player-facing branding, and were
   deliberately left alone. Only player-facing strings were changed
   (footer, show-builder subtitle, preset labels, screen subline).
5. **The 2K19 arena geometry itself is 2K's.** Only names, labels,
   accents and taglines were rebranded. Replacing the geometry with
   Bannon-built arenas is a different lane's job.
6. **No live proof yet.** Headless proof only (below). Live proof
   needs the deploy + phone check: open the live link, read BANNON
   in the apron and screens, tap PLAY through to FIGHT with no HUD
   behind the menu and no creator panel mid-match, and read `v150`
   in title, badge and footer.

## Proof (headless, this lane)

- Workspace splice: `splice_branding_hud.py` on the combined-proof
  engine → `BANNON_v150.brandinghud.html`, 6,648,607 B,
  sha256 `b02bafa1087de292944768ac6f29e9d62ba16a979a1ffc5c01932a99b9e0a29d`.
  27 text edits applied with counts asserted (E1–E6 x1, E7–E10 x2 —
  the 2K arena brick occurs twice in this engine); final sweep clean
  (no `RAW 2K` / `SMACKDOWN 2K` / `WRESTLEMANIA 2K` / `NXT 2K`,
  no drawn `2K ARENA`, no v91, no v77; `BANNON_BUILD` stamped 150).
  Rerun is a no-op with identical output sha.
- Tests: `node test_branding_hud.cjs` — **102/102 PASS** (A static
  44, B geometry 37, C runtime-in-vm 21). Includes: no `RAW 2K` string
  remains in the match view; HUD elements do not overlap at 390px,
  390px portrait and 1280px (positions parsed out of the fragment's
  own CSS, not hand-copied); HUD hidden behind the menu; version
  string identical in title/footer/build line; opener refusals in a
  match; panels closed on fight start; winnerMenu preview-dock
  stripped; dev tiles hidden with player tiles kept.
- Repo variants: `make_repo_variants.py` derives
  `splice_branding_hud_repo.py` + `test_branding_hud_repo.cjs` by
  exact-string replacement (fixes-lane pattern). Verified end to end
  in a simulated repo root: the repo splice runs in place and produces
  the byte-identical engine (sha256 `b02bafa1…`), and the repo test
  passes **102/102** against it, with and without an engine-path
  argument (root finder works).

## Landing — what the merge job owes

- Files to push (see `paths.manifest`, NUL-delimited, repo-relative):
  `tools/bricks-2k26/branding-hud/` — the fragment, the repo splice,
  the repo test, this record, and `make_repo_variants.py`.
- Splice order: AFTER `splice_playability.py` and
  `splice_performance_fixes.py`. The repo splice's marker guard
  enforces it (requires anim-live + playability + performance markers,
  refuses if the branding-hud marker is already present).
- The merge job runs `splice_branding_hud_repo.py` against the merged
  engine in place (it also writes the `.src.html` twin), then
  `node test_branding_hud_repo.cjs` — both must pass before push.
- Live proof still owed (phone): BANNON on apron + screens in the
  default match; HUD absent behind the menu; CREATE tile clear of the
  AUTOPILOT chip; `v150` in title, badge and footer; a full match
  with no creator UI appearing.
