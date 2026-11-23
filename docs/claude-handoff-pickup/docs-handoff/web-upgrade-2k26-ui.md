# Handoff — Web Upgrade, 2K26 UI Lane

- **Lane:** 2K26 UI/HUD/menus/settings (workstream 4 of the FULL 2K26 PULL)
- **Branch:** `muse/2k26-ui` (off `muse/web-upgrade` @ `2bf2c80e`)
- **Date:** 2026-11-20
- **Status:** work complete, verified locally (see below), awaiting Mars's review. NO merge — PR only.
- **Full inventory:** `docs/2K26_UI_PULL.md`. This doc is the run record.

## What this lane delivered

2K26's UI organization, pulled from the real 2K26 files and wired into
Bannon — menu structure, HUD, settings — with everything Bannon does not
have yet labeled honestly instead of faked.

1. **The 2K26 UI inventory, from the bakedfile catalogs.** 8,073 unique UI
   paths (bakedfile01/02/03/50/52), 83 screen files, 96 project groups,
   29 state-machine UI flows, 69 in-game HUD layouts, 48 main-menu tiles.
   Full list in `tools/frontend/data/wwe2k26_ui_paths.txt`, compact summary
   in `tools/frontend/data/wwe2k26_ui_catalog.json`
   (`tools/frontend/gen_2k26_ui_catalog.py` regenerates it). No new CAK
   extraction — the VM disk is at 11 MB free / 100% full, and the §5.3
   probe found the GameDrive CAKs themselves are gutted (~12% present;
   bakedfile02/50 deleted). See `docs/2K26_CREATE_MOVESET_PULL.md` §5.3.
2. **The one extracted UI file, parsed.** `bakedfile02/UI/Screens/CAS/
   CAS_Screens.jsfb` (159,872 B, file id `CasS`, 199 entries, 332 strings)
   via the moveset lane's `jsfb_walk.py`. Its screen vocabulary
   (`create_button_list`, `create_body_height_weight`, `create_paybacks`,
   `superstar_statistics`, …) confirms the K2 kit already mirrors 2K's real
   CAS layout system.
3. **Pre-made parts checked first.** Genesis (2KLive/Genesis) is closed
   source — README + User Guide PDF only; the guide (961,920 B, fetched)
   documents the 2K19 moveset editor and is the SPEC §5 G2 fallback
   cross-check. The 2K CakeView installer is Patreon-gated; the GitHub
   repo of that name is an unrelated Kodi app. GitHub repo search for
   `wwe 2k jsfb` / `caketools`: 0 repos. No public jsfb parser exists; the
   moveset lane's walker is the tool.
4. **GameClient main menu rebuilt as 2K26's tile menu**
   (`src/components/wwe2k/K2MainMenu.tsx`, data in
   `src/data/wwe2k26_ui.ts`). HOME / CREATE / EXTRAS / ONLINE groups from
   the real `MM_Tile_*` names; 31 tiles, each reaching a real Bannon
   destination (select screen, `/creation-suite`, Options, engine mode
   doors) or dimmed with its honest label. The old four-button menu is
   gone — its Career / Universe / God Within buttons all dumped the player
   into a bare match.
5. **Options screen** (`src/components/wwe2k/K2Options.tsx`): Gameplay /
   Presentation / Balancing / Controls / Audio tabs from
   `K26_SETTINGS_SCHEMA`. Wired rows are live controls; the rest are
   dimmed with their reason. Values persist to `bannon_2k26_settings`;
   engine-side changes post as `BANNON_SET_SETTINGS`.
6. **HUD2K 2K26 two-meter layout** (`meterModel: '2k26'`): an independent
   Signature meter bar next to the Finisher stocks, closing the header
   TODO from the wwe2k-wireup lane. The signature meter IS momentum and
   the stocks ARE the engine's `_finBank` — same data, 2K26 presentation.
   GameClient renders it in 2K26 mode, gated by the Options HUD toggle.
7. **Engine brick `BANNON_2K26_UI`** (canonical source
   `tools/frontend/bricks/BANNON_2K26_UI.js`, injected by
   `tools/frontend/inject_2k26_ui.py`, byte-identical in both engine
   files): settings over the real hooks (difficulty global + `#diffName` +
   `saveMatchState()`; music volume → `BANNON_SETTINGS.volume` +
   jukebox; match music; lowerThird/subtitles → `BANNON_PRESENT`), a
   K2-styled settings panel (9 rows) opened from the pause menu (new
   SETTINGS button) and the play menu (new SETTINGS tile), mode doors
   (`BANNON_OPEN_MODE` clicks the real `pm*` buttons, with a pending-mode
   flag across the saves brick's reload), and the `BANNON_SET_SETTINGS` /
   `BANNON_OPEN_MODE` message handlers.
8. **K2Shell `brandSuffix` prop** (default `'Creations'`; `null` hides it)
   so non-Creations screens (menu, options) don't mislabel themselves.

## What was wired — detail

### Data: `src/data/wwe2k26_ui.ts`

- `K26_MAIN_MENU` — 31 tiles, 4 groups, literal `MM_Tile_*` names, each
  with `bannonTarget` + `status` + one-line `note`.
- `K26_SCREEN_GROUPS` — the 83 screens grouped (incl. Orion / The Island).
- `K26_HUD_LAYOUTS` — 30 ingame_HUD layouts by match type.
- `K26_SETTINGS_SCHEMA` — 25 settings rows with `binding` (engine / react /
  stored-only / none) + `status`. Wired: difficulty, lowerThird,
  subtitles, hudVisible, musicVolume, matchMusic. Stored-only: blood,
  cameraShake, hardcore, graphicsQuality. The rest are 2K26-only.

### Engine brick: settings truth table

| Setting | Applied to | Before this lane |
|---|---|---|
| difficulty | engine `difficulty` + `#diffName` + `saveMatchState()` | only via the main-menu DIFFICULTY button |
| musicVolume | `BANNON_SETTINGS.volume` + `BANNON_JUKEBOX.setVolume` | stored, nothing read it |
| matchMusic | `BANNON_JUKEBOX.setMatchMusic` | already applied by the settings menu |
| lowerThird / subtitles | `BANNON_PRESENT.set` | only via console |
| blood / cameraShake / hardcore / graphicsQuality | stored only | stored only (unchanged) |

`BANNON_SETTINGS_MENU` had NO panel and NO button before this lane — the
store existed, the surface did not. This brick adds the surface and the
missing applications; it does not replace the store.

### Presentation standard

The settings panel is a menu overlay (pause/menu states only) — it never
shows during live play. No on-screen text was added during play. The only
in-match effect of any setting is the lower-third/subtitles toggles, which
go through `announce()` → `BANNON_PRESENT`. All on-screen calls still go
through `BANNON_PRESENT`.

## Verification results

### Syntax sweep — 0 failures

`node --check` over ALL inline `<script>` blocks in BOTH engine files
after injection (parallel sweep, 8 workers): **223 blocks in
`BANNON_v150.html` / 215 in `.src.html`, 0 failures.** (Frontend lane's
baseline was 222/214; +1 each is this lane's brick.) Note: a `vm.Script`
parse check flagged one block per file as a false positive ("await is
only valid…", zero `await`s in the block); `node --check` passes both —
`vm.Script` is not a substitute for `node --check` on this file.

### Brick byte-identity

The injected `BANNON_2K26_UI` block is 20,664 bytes in both files,
byte-identical, and matches the canonical brick source. The injector is
idempotent (re-run replaces in place; `--check` verified).

### Scoped TypeScript check — 0 errors

`tsc --noEmit` (jsx react-jsx, moduleResolution Bundler, strict false,
resolveJsonModule, skipLibCheck) over GameClient, HUD2K, K2MainMenu,
K2Options, wwe2k26_ui.ts, ui2k26_render.tsx (tsc follows imports
transitively): **0 errors.**

### ui2k26_verify — engine run

`tools/harness/ui2k26_verify.cjs` (Playwright, boots the real
`BANNON_v150.html`): **17/17 PASS** (2026-11-20 ~12:23, run 2). Run 1
went 5/17 — a harness-environment failure, not a lane failure:
sandboxed Chromium has no internet, so the engine's CDN three.js never
loaded and the engine's main scripts died (`THREE`/`gameState`
undefined) while the independent tail bricks passed. Fixed by serving
three.js r128 from `node_modules` (`BANNON_THREE_LOCAL=1`, added to
`harness_lib.cjs` this run — see "Notes for the coordinator"). Run 2
env: `BANNON_CHROMIUM` (Playwright Chromium 1255),
`BANNON_NO_VIDEO=1 BANNON_SKIP_SELECT=1 BANNON_RAPIER_LOCAL=1
BANNON_THREE_LOCAL=1 NODE_PATH=$HOME/workspace/.pw-tmp/node_modules`.
All 17 checks passed: live engine + THREE loaded; all six bricks
present; settings `get()` full row set; difficulty `set()` drives the
engine global + `#diffName` (LEGEND→2, back to VETERAN→1); musicVolume
reaches `BANNON_SETTINGS` + jukebox (0.42); lowerThird drives
`BANNON_PRESENT`; invalid difficulty rejected; SETTINGS button in pause
menu + SETTINGS tile in play menu; panel opens from the play menu with
all 9 rows (`menu_settings`); panel difficulty cycler changes the
setting (VETERAN→LEGEND on a real click); panel closes back to the play
menu; all six mode doors exist; match starts (Pantera vs Bannon,
`gs=fight`); pause menu shows with the SETTINGS button; panel opens
from pause (`pause_settings`) and closes back to pause; HUD bridge
still posts live state (PANTERA vs BANNON). Screenshots in the lane
workdir `~/workspace/bannon-2k26-ui/evidence/verify/`:
`settings-panel.png` (the brick's panel live in the game — 9 rows,
DIFFICULTY VETERAN, MUSIC VOLUME 80, lower-third row labeled for
finishers/signatures/result only), `pause-menu.png` (PAUSED with the
new SETTINGS button), `fight.png` (caught the entrance phase — mode
menu backdrop + SKIP ENTRANCES; the fight itself is proven by the
`gs=fight` + HUD-bridge assertions, not by that frame). Note: the
threshold fix in the verify script (parse-poll `>40` scripts, not
`>100` — the parsed page has 57 DOM script elements) landed after run
2; it only shortens a wait, the 17/17 stands. Phase B (iframe
GameClient path) is described in the script header but not implemented
in the script — the GameClient→engine message path is covered by the
brick's handlers + the React-side renders, not by an iframe run.

### Standalone renders — eyes on

`tools/harness/ui2k26_render.tsx` + `ui2k26_shot.cjs` (esbuild bundle,
real Tailwind CSS via the Tailwind CLI, headless-shell screenshots).
Re-shot 2026-11-20 ~12:06 (all four, incl. the `hud2k26-live.png`
retry); PNGs in the lane workdir `~/workspace/bannon-2k26-ui/evidence/`
(menu/options/hud2k26-live/hud2k26-sim). Eyes-on review, this run:

- **menu.png** — correct. HOME / CREATE / EXTRAS / ONLINE groups with
  the 2K26 tiles; live tiles bright with honest subtitles ("Bannon
  Career — rise as one wrestler", "Creation Suite — moveset editor
  (358-slot spec)"); dimmed tiles labeled NOT IN BANNON / COMING SOON
  with their reason. Brand line reads "BANNON / HOME" — no CREATIONS
  mislabel (the `brandSuffix` fix). Footer legend + the "dimmed tiles
  are modes Bannon does not have yet" line render.
- **options.png** — correct. Gameplay tab active; DIFFICULTY row wired
  and bright (VETERAN, with the `▸` cycler); the 2K26-only rows
  (Weight Detection, Stamina Mode, Pin/Submission mini-games, Trading
  Blows, Chain Wrestling, Rope Break) dimmed with "Not in Bannon" and
  muted ON/OFF pills — no bright red ON on a non-live row (the dimmed
  toggle fix). Stored-only rows (Blood, Hardcore Rules) dimmed with
  "Stored — not applied yet".
- **hud2k26-live.png** — correct. 2K26 two-meter layout: SIGNATURE
  READY (yellow) + FINISHER READY (red) badges; SIGNATURE METER bar at
  80 with READY; FINISHER 2 of 3 stocks filled; VITALITY 62, STAMINA
  74; PAYBACK Resiliency READY; limb-damage figure with the left arm
  red (100 damage) and the FINE/HURT/BAD/WRECKED legend. Corner
  anchored, no centre-screen text.
- **hud2k26-sim.png** — correct. Fallback state: both meters empty, 0
  finisher stocks, no badges, no payback row, vitality/stamina 100,
  all-green body figure.

Fixes from the first look: K2Shell's hardcoded "CREATIONS" brand word
mislabeled the menu/options screens (added the `brandSuffix` prop);
dimmed toggle rows showed a bright red ON (non-live toggles now render
muted — red means live-and-on).

### gitleaks + deletions

- **gitleaks** (2026-11-20 ~12:24, per-file `--no-git` scan of all 21
  changed/new files): all lane files CLEAN — no leaks in any new file,
  any modified React/TS file, the brick, the harness, or the docs.
  The two engine files each report 26 `generic-api-key` hits — all
  FALSE POSITIVES on pre-existing brick-registry entries (the
  `key` + string-literal pattern in the brick registry, e.g. the
  brick54 heavy-punch and brick53 FBX-anim entries, lines 30979–40030),
  identical in the base branch (HEAD's `BANNON_v150.html` reports the
  same 26). This lane's diff is a single +386-line hunk per engine
  file (lines 65082+ / 62394+), nowhere near the flagged lines. No
  secrets added.
- **Deletions:** `git diff --no-renames --diff-filter=D` vs base
  `2bf2c80e` is EMPTY. The diff is purely additive except for
  small in-place edits to HUD2K / K2Shell / GameClient /
  harness_lib (no file removed, no file replaced).

## What was NOT done + why

- **The create_moveset UI files are NOT pulled** (SPEC §5 G2 still open).
  `UI/Projects/2K21_CREATE/create_moveset/*.jsfb` (13 files) are in the
  bakedfile01/03 catalogs but in no extracted subset. The reader
  question is RESOLVED (bakedfile01 opens with the existing
  `cak-reader.js`; the 2.2.19 build's reader is byte-identical), but
  the probe found the CAKs themselves gutted: bakedfile01 is ~12%
  present and all 13 payload spans are holes, bakedfile03's header is
  a hole, bakedfile02/50 are deleted. The pull needs disk relief AND a
  complete CAK source (re-complete the GameDrive torrent or unpack the
  FitGirl repack) — full record in `docs/2K26_CREATE_MOVESET_PULL.md`
  §5.3, with exact sizes (13 files = 6,512,304 B; with companions
  144,259,128 B).
- **All other UI/Projects + UI/Screens files are catalogued, not
  extracted** — same disk + source block. The inventory is in the repo;
  the files land after disk relief + CAK re-completion.
- **2K26's 5+5 independent meters** need a second engine meter. The HUD
  layout is ready; the engine has one momentum number + the 3-stock bank.
- **No full GameClient-in-browser visual check** (pre-existing: the React
  app has no servable entry in this repo). The standalone renders are the
  visual evidence for the React side; the engine side is proven live by
  `ui2k26_verify`.
- **Mode entry across the saves reload is untested end-to-end in the
  harness** (the reload path needs a save in another mode; the harness
  asserts the doors exist and the pending-flag logic is in place).
  Live-check it on the deployed game (see below).

## Live-check assertions (run in the browser console on the live page)

- `!!window.BANNON_2K26_UI` and `BANNON_2K26_UI.status()` shows
  `settingsMenu/present/jukebox/saves` all true, `pauseButton` +
  `playTile` true after the menus build.
- `BANNON_2K26_UI.set('difficulty','LEGEND')` flips the engine
  `difficulty` to 2 and `#diffName` to LEGEND; set it back to VETERAN.
- Pause mid-match: the pause menu has a SETTINGS button; it opens the
  panel with 9 rows; Back returns to pause.
- Play menu: the SETTINGS tile opens the same panel; Back returns to the
  play menu.
- GameClient main menu shows the 2K26 tile groups; Play → character
  select; God Within tile → the engine opens God Within (may reload once
  into the mode's save, then enters); Options → the tabbed settings
  screen; difficulty changed there reaches the engine.

## Files changed

6 tracked files, +984/−66 (the −66 are in-place line edits inside
rewritten components, not file deletions — zero files deleted):

| File | Change |
|---|---|
| `BANNON_v150.html` | +386 — `BANNON_2K26_UI` brick injected |
| `BANNON_v150.src.html` | +386 — same brick, byte-identical |
| `src/components/wwe2k/HUD2K.tsx` | 2K26 two-meter layout (`meterModel: '2k26'`) |
| `src/components/wwe2k/K2Shell.tsx` | `brandSuffix` prop |
| `src/pages/GameClient.tsx` | 2K26 tile menu + Options + HUD wiring |
| `tools/harness/harness_lib.cjs` | +34 — `BANNON_THREE_LOCAL=1` route (this run) |

14 new files: `docs/2K26_CREATE_MOVESET_PULL.md` (384 lines),
`docs/2K26_UI_PULL.md` (224), `docs/handoff/web-upgrade-2k26-ui.md`
(this doc), `src/components/wwe2k/K2MainMenu.tsx`,
`src/components/wwe2k/K2Options.tsx`, `src/data/wwe2k26_ui.ts`,
`tools/frontend/bricks/BANNON_2K26_UI.js` (canonical brick source),
`tools/frontend/data/wwe2k26_ui_paths.txt` (8,073 paths),
`tools/frontend/data/wwe2k26_ui_catalog.json`,
`tools/frontend/gen_2k26_ui_catalog.py`,
`tools/frontend/inject_2k26_ui.py`, `tools/harness/ui2k26_render.tsx`,
`tools/harness/ui2k26_shot.cjs`, `tools/harness/ui2k26_verify.cjs`.
No file deleted. No secrets added (gitleaks § above).

## Notes for the coordinator

- **Harness: `BANNON_THREE_LOCAL=1` (added this run).** `ui2k26_verify`'s
  first run went 5/17 — not a lane failure: sandboxed Chromium has no
  internet, so the engine's CDN three.js never loaded and the engine's
  main scripts died (`THREE`/`gameState` undefined) while the
  independent tail bricks passed. `harness_lib.cjs` now serves
  three.js r128 from `node_modules` when `BANNON_THREE_LOCAL=1` is
  set (same pattern as the Rapier local route; covers cdnjs/unpkg/
  jsdelivr `three.min.js` + the whole `examples/js/` tree). Requires
  `three@0.128.0` in `node_modules` (`npm install --no-save
  three@0.128.0 @dimforge/rapier3d-compat@0.14.0 @tailwindcss/cli`
  restores the full ad-hoc set in one command — install them TOGETHER,
  because a bare `npm install` prunes the other extraneous packages;
  that prune is what removed Rapier + Tailwind from this checkout
  mid-lane, both restored). The verify script's fingerprint now polls
  for the parse to finish (first run read it at 8 script tags).
- **Polish follow-up (not blocking):** the engine settings panel's
  stored-only rows (Blood, Camera Shake) still render a bright red ON
  pill — the dimmed-toggle fix was applied to the React `K2Options`
  screen only, not to the brick's panel. The panel rows do say
  "Stored — no engine system reads it yet" under the label, so nothing
  is misrepresented in text; muting the pill in the brick would match
  the React side's "red means live-and-on" rule. Needs a brick edit +
  re-inject + verify re-run; left for a follow-up so this PR lands.
- The `BANNON_SETTINGS_MENU` store is the settings record for the
  stored-only rows (blood/cameraShake/hardcore/graphicsQuality). When an
  engine system grows to read one of them, the panel row flips from
  stored-only to wired by changing its `binding`/`status` in
  `K26_SETTINGS_SCHEMA` + the brick's `set()` — no UI rework.
- The 2K26 two-meter HUD layout is ready for a second engine meter: pass
  a real `signatureMeter` in `HudState` and the layout uses it instead of
  falling back to `specialMeter`.
- The `BANNON_OPEN_MODE` pending-flag flow depends on the saves brick's
  reload behavior (`BANNON_SAVES.enter` → `use()` reloads). If the saves
  brick changes, re-check the flag logic in `openMode` /
  `finishPendingMode`.
