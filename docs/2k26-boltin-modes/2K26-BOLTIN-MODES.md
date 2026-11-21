# 2K26 bolt-in — stream 5: modes / menus / settings / HUDs

**Branch:** `muse/2k26-boltin-modes` → PR vs `muse/web-upgrade`. **Status:**
open PR, nothing merged. **Base:** `muse/web-upgrade` @ `2bf2c80`.

Every 2K26 mode, menu, setting, slider and HUD variant, wired into Bannon's
engine where the hook exists — with modes renamed to fit Bannon's universe
(proposals for Mars, see [RENAMES.md](RENAMES.md)) and every pending item
named with its exact unextracted file. Nothing is faked: a control that
can't be wired yet is shown disabled with the reason, never as a working
control.

## What landed

| File | What it is |
|---|---|
| `tools/bricks-2k26/BANNON_2K26_RENAMES.html` | The single rename table (18 rows) — the only place renames live. |
| `tools/bricks-2k26/BANNON_2K26_MODE_SCREENS.html` | Modes hub + one real screen per mode (12 screens). |
| `tools/bricks-2k26/BANNON_2K26_SETTINGS.html` | The full 2K26 Options panel (28 settings, 6 groups). |
| `tools/bricks-2k26/BANNON_2K26_HUDS.html` | All 106 HUD layouts, registered + switchable. |
| `tools/bricks-2k26/append_bricks_modes.py` | Appends this stream's 4 bricks to both engine files (idempotent; uses the bricks' real markers — see the note inside about PR #174's marker bug). |
| `assets/modes/bannon-mode-renames.json` | The rename table as data. |
| `assets/modes/wwe2k26-mode-screens.json` | Per-mode screen spec: engine hooks, 2K source files, status. |
| `assets/modes/wwe2k26-settings-sliders.json` | Every setting/slider + the unwired fine-grained rates, listed not faked. |
| `assets/modes/wwe2k26-hud-variants.json` | 69 + 37 HUD layouts + match-type mapping (generated from the UI catalog by script). |
| `tools/2k26-boltin-modes/test_bricks.cjs` | Node VM tests — every brick loads and its API works against stubbed engine surfaces. |
| `tools/2k26-boltin-modes/harness.html` | Standalone harness page loading all 4 bricks + PR #174's MODES brick + a stub engine; buttons open every screen. |
| `docs/2k26-boltin-modes/RENAMES.md` | The full rename list (old → new → why). |
| `docs/2k26-boltin-modes/COMMUNITY_SOURCES.md` | Every community source used, with evidence labels. |
| `docs/2k26-boltin-modes/img/*.png` | Proof screenshots (phone viewport 412×915). |

## Wired vs pending

### Modes — wired (the screen opens and its actions call real engine functions)

- **Universe** — week card, sim/play per match, sim whole week, Watch
  Show, re-book, titles, news, story actions (167 via PR #174's brick,
  verb families as fallback), draft/sign/demands/negotiate.
- **Promoter (MyGM)** — 50-week season counter, gate via show economics,
  5 power cards with real engine effects, free agents, 30-table backbone.
- **Life in Limbo (MyRISE)** — pick your wrestler, career sheet
  (age/peak/condition/morale/injuries/record), chapters, quests, Hall of
  Fame, play next match.
- **Tournament** — promo + size picker (4/8/16), bracket, sim to the end,
  play rounds.
- **The Training Ground (Performance Center)** — 13 drills; 5 map onto
  the 4 training minigames, the rest open TRAINING with a focus note.
- **Promo** — speaker + target + type (7 types), cut a promo, promo
  battle.
- **Stables** — teams list, form a team.
- **God Within (The Island)** — the fold explained, Enter God Within /
  Free roam doors, quest list. The deep fold (per-person stories,
  Bethesda saves, WE v1.8.0, Devil Within) is the God Within expansion
  lane's work; this screen is the door, not a duplicate.

### Modes — partial / refs-only / not-in-Bannon

- **History (Showcase)** — partial. Chapter frames + play-a-moment work;
  objectives pending `ShowcaseMaster.jsfb`; Bannon canon chapter picks
  are Mars's call.
- **Jukebox** — refs-only. Track list pending `MusicList.jsfb`; the
  screen points at the audio controls.
- **MyStats** — partial. Standings from universe records; per-move
  lifetime stats pending the MyStats DB.
- **MyFACTION** — not in Bannon. Honest panel explaining why (no card
  collector, no live-service shop).

### Settings — 18 WIRED, 1 STORED, 9 PENDING (of 28 in the panel)

WIRED: difficulty, damage scale, reversal window, AI aggression, AI
defense, hardcore rules, DQ, rope break, blood, stamina mode
(Normal/Infinite), entrance/mid/post run-ins, graphics quality (live via
`BANNON_GFX.set` — converts PR #170's stored-only row), lower-third,
subtitles, music volume, match music. STORED: camera shake. PENDING
(disabled, with reasons): Stamina Cost / Stamina Recovery (needs an
engine refactor — costs are scattered literals), pin kickout difficulty
×2 (pin minigame has no exposed params), camera cut (no camera API),
weight detection (no engine hook), allow held input / button-mash
accessibility (no minigame input API), auto-reversal prompt (not a
settable option yet). The 38 fine-grained Balancing rates + 31 advanced
minigame params fold into the 5 live AI/damage/reversal sliders and are
listed in the registry, not shown as dead controls.

### HUDs — 106 layouts registered

69 ingame + 37 2k22. The switcher picks the base layout from fighter
count + managers and overlays from match type (Royal Rumble, Elimination
Chamber, Iron Man, Inferno, Gauntlet, WarGames, Casket, Ambulance,
Dumpster, Underground, Ladder, Last Man Standing, I Quit, Steel Cage,
3 Stages of Hell). 8 live toggles (stamina meter, reversal-prompt size,
FX blood/danger, kick-out meter, submission meters, bottom icons,
overhead stacks). Per-layout pixel positions pending the .jsfb decode.

## Renames (proposals — see RENAMES.md for the full table)

MyGM → **Promoter** · MyRISE → **Life in Limbo** · Showcase →
**History** · The Island → **God Within** (folded, not separate) ·
Performance Center → **The Training Ground** · Superstar → **Wrestler**
· Create-A-Superstar → **Create-A-Wrestler** · WWE → **Bannon** · Raw /
SmackDown / NXT → **AWE / JPCW / NWC**. Kept: Universe, Tournament,
Hall of Fame, Cash-In. Not in Bannon: MyFACTION, Ringside Pass.

## How it composes

- **PR #174** (everything sweep, open): this stream's screens read
  `BANNON_2K26_MODES` when present (167 actions, 30 tables, drills,
  promos) and fall back to embedded lists when absent. Nothing is
  duplicated.
- **PR #170** (UI/settings, open): the settings brick delegates to
  `BANNON_2K26_UI.set` for its keys and handles the rest itself, so both
  panels write the same engine state. The mode screens delegate to
  `BANNON_2K26_UI.openMode` when present, else click the play-menu tiles
  directly. Graphics quality becomes live through `BANNON_GFX.set`.
- **PR #188** (arena + show creator, open): the creation stream
  (`muse/2k26-boltin-creation`) folds those creators in; this PR does not
  touch them.
- **God Within expansion lane**: owns the deep Island fold; this PR's
  God Within screen is the door only.

## Community-first verdict

No community-decoded .jsfb mode data exists publicly (GitHub, PWM,
SmackTalks, the 2K scene all checked — see COMMUNITY_SOURCES.md). The
mode data here is catalog-derived from CAK file paths (PR #174), not
binary-decoded, and no .jsfb file was hand-decoded for this stream. The
full settings spec comes from published community guides; the HUD names
come from the UI catalog.

## Notes found along the way

- **PR #174's append script has a marker bug**: it builds markers from
  filenames (`2K26_MODES`, underscore) but its bricks' comments use
  spaces (`2K26 MODES`), so its idempotency check never matches and
  re-running it would double-append. This stream's
  `append_bricks_modes.py` uses the bricks' real markers. The
  append-prove lane should fix #174's script the same way before it runs.
- **2K defaults are UNKNOWN**: they live in the unextracted
  `MSC/Global/DefaultOptions.jsfb`. Guide values are recommendations,
  not defaults, and are not recorded as defaults anywhere in this PR.
- **The deploy question**: these bricks land as files under
  `tools/bricks-2k26/` (the PR #174 pattern). The append-prove lane owns
  appending them to `BANNON_v150.html` + in-game proof; the deploy
  coordinator rebuilds after merge.

## Proof

Screenshots at phone viewport 412×915, look-checked by the lane. Two kinds:

- **Harness** (`tools/2k26-boltin-modes/harness.html`, built by
  `build_harness.py` from the 4 bricks + a stub engine + the REAL PR #174
  MODES brick): the modes hub + one screen per mode + settings + HUDs.
- **Real engine** (`realengine-*.png`): a local copy of
  `BANNON_v150.src.html` with the 4 bricks appended via
  `append_bricks_modes.py` (workdir only, not committed), loaded in
  Playwright. The Universe screen reads LIVE universe data (Week 1, real
  roster, real titles) — this is in-engine proof, not harness-only. The
  engine's own THREE.js load fails in a `file://` context (expected;
  pre-existing, unrelated to these bricks), so the 3D scene is absent in
  these shots — the panels and their data are what they prove.

- `img/modes-hub.png` — modes hub
- `img/mode-universe.png` — Universe
- `img/mode-promoter.png` — Promoter (MyGM)
- `img/mode-rise.png` — Life in Limbo (MyRISE)
- `img/mode-history.png` — History (Showcase)
- `img/mode-tournament.png` — Tournament
- `img/mode-training.png` — The Training Ground
- `img/mode-promo.png` — Promo
- `img/mode-stables.png` — Stables
- `img/mode-godwithin.png` — God Within (Island fold)
- `img/mode-settings.png` — Settings (top: Gameplay)
- `img/mode-settings-2.png` — Settings, scrolled (Balancing + Presentation)
- `img/mode-huds.png` — HUD variants
- `img/realengine-modes-hub.png` — modes hub, real engine
- `img/realengine-mode-universe.png` — Universe, real engine (live data)
- `img/realengine-mode-settings.png` — Settings, real engine
