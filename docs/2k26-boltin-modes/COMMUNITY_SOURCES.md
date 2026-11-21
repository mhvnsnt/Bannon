# COMMUNITY SOURCES — 2K26 bolt-in, stream 5 (modes/menus)

Per Mars's standing rule (2026-11-20 ~22:13): pull fully already-decoded
community work first, always; only hand-decode what truly has no
community-decoded equivalent, and say plainly what that is.

**Evidence labels** (repo AGENTS.md): FETCH-VERIFIED = bytes were fetched in
this run (size + sha256 recorded); SEARCH-VERIFIED = page text was seen, no
artifact bytes pulled; UNVERIFIED = fetch failed, exact error recorded;
BROWSER-GATED = needs a live-browser check.

## The headline finding

**No community-decoded .jsfb mode data exists publicly.** The search below
covered GitHub repos + code directly, Pro Wrestling Mods, SmackTalks, and the
2K modding scene. Nobody has published a .jsfb parser, a UniverseData /
MyGM Dramas / ShowcaseMaster / MyRISE chapter decode, or a 2K26 save/data
editor. The modding scene works on models, textures, arenas and music — not
mode data tables. So the mode DATA in this PR is catalog-derived from CAK
file paths (already inventoried by PR #174), not binary-decoded — and no
.jsfb file was hand-decoded for this stream. The .jsfb CONTENTS (UniverseData
values, Dramas text, chapter scripts, ShowcaseMaster objectives) remain
pending extraction + future decode, and every pending item in the PR names
the exact file.

## Sources actually used

### 1. PR #174's everything sweep — the mode registries (FETCH-VERIFIED)
- **What:** `wwe2k26-modes-registry.json` (16,405 B,
  sha256 `b84f68492b581c2d…`) + `wwe2k26-creation-suite-extended.json`
  (7,722 B, sha256 `fcb05a4fe12a67a2…`), fetched via `gh api` from the
  `muse/2k26-everything-sweep` branch.
- **Provided:** the 167 Universe story actions, 30 MyGM tables, 13
  Performance Center drills, 7 promo types, 17 CAS-adjacent systems — the
  data backbone this stream's screens read (via the `BANNON_2K26_MODES`
  brick when present, with embedded fallbacks).
- **Note:** PR #174 is our own lane's work, not outside community work —
  but it is the pre-made part this stream builds on instead of redoing.

### 2. Published 2K26 settings/sliders guides — the full spec (SEARCH-VERIFIED)
Four independent guides agree on the setting/slider names; the brick's
spec is built from them. Page text was read in full (GameRant) or via
search results (the rest); no artifact bytes were pulled, so these are
SEARCH-VERIFIED, not FETCH-VERIFIED.
- **GameRant** — "The Best WWE 2K26 Sliders for Realistic Gameplay"
  (fetched in full): Balancing 38 sliders + Advanced Mini-Game 12 +
  Advanced Timed Pin 9 + Advanced Submission 10.
- **UMA Technology / Operation Sports / RealSport101** — the 26 Gameplay
  toggles (Difficulty, Weight Detection, Stamina Mode, Submission/Pin
  Mini-Game, Trading Blows, Chain Wrestling, Rope Break, run-ins, Blood,
  Stun, Danger, Subtitles, …).
- **NoobFeed** — camera/controls/accessibility (Targeting, Auto Reversal
  Prompt, Camera Cut/Shake, Dynamic Camera, Entrance Camera, Replay
  Frequency, Controller Vibration, Target Switching, Button Mash
  Accessibility, Input Buffer).
- **Caveat, recorded in the registry:** guide values are RECOMMENDATIONS,
  not 2K defaults. 2K's own defaults live in the unextracted
  `MSC/Global/DefaultOptions.jsfb` (380 B) and are marked UNKNOWN.

### 3. 2K26 UI catalog — HUD layout names (FETCH-VERIFIED)
- **What:** `wwe2k26_ui_catalog.json` (17,439 B) from the UI lane — 8,073
  UI paths, 83 screens, 69 ingame HUD layouts + 37 2k22 HUD layouts.
- **Provided:** every HUD layout name in `BANNON_2K26_HUDS` and
  `assets/modes/wwe2k26-hud-variants.json` (generated from the catalog by
  script, not hand-typed; cross-checked — 106/106 names match).

### 4. Official 2K Ringside Reports — feature lists (SEARCH-VERIFIED)
- **What:** 2k.com Ringside Reports for Universe, MyGM, Showcase, Island,
  MyRISE ("The Comeback"), MyFACTION.
- **Provided:** feature lists only (Draft, Creation Wizard, Watch Show,
  Promo types, MITB cash-ins; 50-week MyGM seasons; 2 division-based
  MyRISE storylines with heel/babyface decisions). No data.

### 5. Fan-made Universe tools — checked, not usable as data (FETCH-VERIFIED)
- **elkhoainor-byte/Universe-Tracker** — single 285,489 B `index.html`
  (sha256 `bcd056fde3035e8c…`): roster/brand tracker, no mode data.
- **costaskk/WWE-2k26-universe-planner** — `src/data.js` (11,081 B,
  sha256 `5a0a13628a30f43b…`) + README (1,374 B, sha256
  `34d2f89cc7d4270b…`): SVG placeholder art only, no game data.
- **Whylo-Ctrl/wwe2k26-league** — fan league manager
  (storylines/draft/standings/titles): fan-made structure, UI-pattern
  reference only, not game data.
- **Kid-klever/WWE-2k26-Universe-Mode-Control-Center**,
  **Powderfufilter/WWE-2K26-Workbench** (3 KB, empty),
  **creeeper11111/gorilla-wwe-2k26-mod-manager** — checked; no mode data.

### 6. 2K modding tools — checked, not mode data (SEARCH-VERIFIED)
- **Pro Wrestling Mods (prowrestlingmods.io)** — central hub. CakeView
  (CAK/baked-file tool + Material Editor, Patreon-gated installer; mods
  free), TRIBUTE 26 (character wizard), SoundFactory + Wwise (audio),
  Gorilla Model Formatter (free 2K25→2K26 model converter),
  CakeTools/CakeHook (inject.pac via `_mods` folder; Denuvo blocks
  exe-level mods, file-based mods still work). Scene focuses on
  models/textures/arenas/music, NOT mode data tables.
- **Carldvaz** tools (AudienceLab, BoothLab, AltBelts, PropIDGuide),
  **MonsieurHidan/WWE-2K-Sender** (mod deploy tool),
  **wwemods/wwemods.github.io** (placeholder, "Coming Soon", no content).
- **Keshire/WWE2K15-Tools** — PACTool (.pac parser) + `.hsl` structure
  docs for 2K15 (older gen; not applicable to 2K26 .jsfb/bakedfile).
- **Recomp projects (old games only):** PromethenDev/wwe2k14-recomp
  (★111), Jarrodfeng/wwe2k14-recomp (★53), itsbybanshee/wwe2k16-pc /
  wwe2k14-pc, iMrBurn/wwe2k15-pc / wwe2k17-pc (Xbox 360 static
  recompilations). Not 2K26, not mode data.

### 7. 2K26 lockdown grounding — for the creation unlock (SEARCH-VERIFIED)
- **Facebook thread** (Oba Femi hair, 2026-02-26): base-game superstar
  models cannot have hairstyles edited, only created characters via mods
  or CC.
- **PC trainer** (codesprince.com, 2026-03-19): exists precisely because
  the game locks height/gender/NPCs/attributes — community confirmation
  of what's locked.
- **2K26 patch 1.07 notes:** CAS Face/Body menus, layers, personas exist
  for CAWs.

## Searches that found nothing (recorded so nobody re-runs them)

- `gh search repos "jsfb"` — only Java Server Faces false positives.
- `gh search repos "x-packer OR xpacker wwe"` — none.
- `gh search repos "wwe 2k editor tool"` — none.
- `gh search repos "brienj"` — no tool repos.
- `gh search repos "2k25 modding"` / `"wwe 2k24 tool"` — none.
- `gh search repos "wwe 2k save editor"` — none.
- `gh search repos "bakedfile OR cak extractor wwe"` — none.
- `gh search repos "CakeView"` — only pie-chart libraries (PWM's
  CakeView is NOT on GitHub — Patreon-distributed).
- `gh search code "UNI_Action"` — only uni-app false positives.
- `gh search code "MyGMDramas"` — zero.
- `gh search code "ShowcaseMaster"` — only GS2 false positives.
- `gh search code "UniverseData.jsfb"` — zero.
- `gh search code "bakedfile"` — false positives only.

## BROWSER-GATED

- **SmackTalks** — Cloudflare-blocked (confirmed blocked twice by other
  lanes too). Indexed content is feature videos + Universe series, not
  data dumps. Goes on the browser queue if a live-browser check is ever
  needed; not a source for this stream.

## What was hand-derived (no community equivalent exists)

- The mode DATA lists (Universe action list, MyGM table list, MyRISE /
  Showcase / Island file counts, PC drill list) — catalog-derived from
  CAK file paths by PR #174, not binary-decoded.
- The rename table — Bannon's own naming, Mars's call.
- The engine-hook mapping (which Bannon function each 2K system maps
  to) — verified against `BANNON_v150.src.html` by grep.

Local copies of the fetched community files:
`~/workspace/bannon-2k26-boltin/modes-menus/community/`
