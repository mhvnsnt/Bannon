# The 12 Creators — WWE 2K Creation Suite in Bannon

Plain-language guide to every creator in Bannon's creation suite, what it does,
what's built, and where the game-file content drops in later.

**The look:** every creator matches 2K's screens — dark background, red highlight
on the active row, a list on the left, a live preview on the right, and button
prompts along the bottom. **The one deliberate difference:** 2K's lists have no
sorting, and players hate that. Every Bannon list gets search + sort + filter.

**How saving works:** every creator saves to the browser's localStorage under a
`bannon_<kind>_v1` key. Every saved creation has the same shape — `kind`, `id`,
`name`, `creator`, `tags`, `updatedAt` — plus its own fields. That shared shape
is what lets Community Creations list everything and lets files move between
players. Cloud saving comes later (see Community Creations).

**Shared pieces:** all creators are built on the K2 kit in
`src/components/wwe2k/` — `K2Shell` (the screen frame + prompts), `K2CategoryList`
(the left list), `K2SearchSort` (search + sort + filter), `K2Prompts`, `K2Counters`,
and `k2Theme` (the red `#e31837` and the color set). Every creator takes no
required props, holds its own state, and is a single component file.

---

## The 12 creators

### 1. Custom Superstar (Create-a-Wrestler)
**What it does:** build a wrestler from scratch — face, body, hair, attire,
tattoos, personality, entrance gear — or start from a template.
**Status:** built in a separate pass (CAW + the 60-layer attire system). The
gap doc is `docs/2K26_caw_moveset_gaps.md`.

### 2. Custom Move-Set
**What it does:** assign moves to every situation — standing, grapple, corner,
ground, top rope, running — plus 30 combos, 5 signatures + 5 finishers (2K26),
paybacks, and AI settings per move.
**Status:** built in a separate pass (the v127 MOVE LIBRARY editor + moveset
browser). See the teardown report for the full slot inventory.

### 3. Custom Entrance — `src/components/wwe2k/EntranceEditor.tsx`
**What it does:** the whole walk to the ring.
- **Motions:** entrance walk + in-ring pose, from a library with singles, tag
  team, trio, Money in the Bank, and champion/title variants.
- **Music:** a JUKEBOX track id (the music system is already wired — the
  entrance just stores which track to play). A custom track id can be typed in.
- **Movies:** what plays on every screen — Titantron, banner, stage, ramp,
  apron, ring posts, barricades. Built-in movies, your own videos (Video
  Creator), or your image groups (Image Creator).
- **Pyro:** cues with an effect, a color, when they go off, and how long they last.
- **Lighting:** two colors, brightness, and a pattern — plus screen effects
  (static, glitch, fire glow, spotlight sweep, smoke haze).
- **Camera:** the main camera angle for the entrance.
- **Templates:** one click fills a matching set — The Hero, The Monster,
  The Showman, The Champion.
**Saves to:** `bannon_entrance_v1`.
**Still to come:** the animated entrance playback in the game; uploading a
brand-new audio file into the JUKEBOX; real 2K motion/movie content from the
game files (see "Where game-file content drops in" below).

### 4. Custom Victory — `src/components/wwe2k/VictoryCreator.tsx`
**What it does:** the celebration after winning — singles, tag team, or trio
scenes; victory motions that fit the scene; victory music (JUKEBOX id); and the
crowd's reaction — cheer, boo, or mixed, with a loudness slider. Optional pyro
and title raise.
**Saves to:** `bannon_victory_v1`.

### 5. Custom Arena
**What it does:** build an arena — stage parts, ring mat/apron/posts, LED
ringposts, announcer tables, barricades, lighting rig, venue dressing, templates.
**Status:** already exists as `src/components/ArenaCustomizer.tsx` (mat, ramp,
tron scale, side trons, lighting, pyro, rope color, soundtrack). It saves one
settings object under `customArena`, and Community Creations lists it as an
arena. A full K2-kit rebuild (LED posts per post, barricade images, venue
toggles) is follow-up work.

### 6. Custom Championship — `src/components/wwe2k/ChampionshipCreator.tsx`
**What it does:** build a title belt — strap color + material, front plate shape
(round, shield, eagle, star, octagon, crown) + metal + words, side plate design
+ metal, gem color, title name, and the nameplate that carries the champion's
name. The MITB Creator reads your saved championships, so a briefcase can cash
in for one of these.
**Saves to:** `bannon_championship_v1`.

### 7. Custom Show — `src/components/wwe2k/ShowCreator.tsx`
**What it does:** plan a weekly show — name, slogan, theme music (JUKEBOX id),
the towns/arenas it tours, bumper movies between segments, and the graphics
(colors + a logo from your image groups).
**Saves to:** `bannon_show_v1`.

### 8. Custom Money In The Bank — `src/components/wwe2k/MITBCreator.tsx`
**What it does:** your own briefcase — case + trim colors, material (leather,
brushed metal, carbon fiber, gold plated, crocodile), latch style, logo from
your image groups, engraving, and which championship it cashes in for
(built-in titles or your own custom championships).
**Saves to:** `bannon_mitb_v1`.

### 9. Custom Video — `src/components/wwe2k/VideoCreator.tsx`
**What it does:** make videos for the Titantron and victory screens — a list of
clips in an order, how long each clip runs, and text overlays that pop up at a
second you pick. The Entrance Editor's movie picker reads your saved videos.
**Important:** a video is stored as a *plan* (which clips, in what order, for
how long, with what text). Nothing here encodes or renders a real video file —
the game plays the plan back by showing the clips in order. Real video
rendering/export is follow-up work.
**Saves to:** `bannon_video_v1`.

### 10. Custom Image — `src/components/wwe2k/ImageCreator.tsx`
**What it does:** the logo system the whole suite runs on. Upload images
(FileReader → data URL), group them, name the group. Attire, arena, signs,
shows, briefcases, and championships all pick a group and use its images as
logos.
**Storage note:** images live in localStorage, which holds about 5 MB total —
keep uploads small (logos and icons, not big photos). If storage fills up, the
creator warns you instead of silently losing the save. Moving images to real
file storage is follow-up work.
**Saves to:** `bannon_image_groups_v1`.

### 11. Custom Signs — `src/components/wwe2k/SignsCreator.tsx`
**What it does:** the signs the crowd holds up — words, board + letter colors,
letter style, and optionally one of your own logos (from the Image Creator's
groups). Signs are saved as a SET that shows up together in the crowd.
**Saves to:** `bannon_signs_v1`.

### 12. Custom Matches — `src/components/wwe2k/MatchCreator.tsx`
**What it does:** build a match type — rules (time limit, disqualifications,
count-out + seconds, rope breaks, falls count anywhere, elimination, knockouts),
win conditions (pinfall, submission, knockout, escape, last man standing — at
least one required), and the 6-slot weapon wheel (which weapons hide under the
ring, 2K's setup). Load a saved match type when setting up a match.
**Saves to:** `bannon_match_v1`.

---

## Sharing: Community Creations — `src/components/wwe2k/CommunityCreations.tsx`

The hub that lists everything you made, across all the creators. Search by
creator name or tag, filter by creation type, sort five ways.

- **Export (upload):** downloads a creation as a `.json` file. Send the file to
  anyone — they import it and it lands in their game.
- **Import (download):** reads a `.json` creation file, checks it has a known
  kind and a name, and adds it to the matching creator's saved list.
- **Cloud sharing:** NOT wired yet. The file has a clearly-marked Supabase
  wiring point (comment + two stub functions, `uploadCreationToCloud` and
  `fetchCloudCreations`) — the data-layer agent owns that work. This file stays
  dependency-free on purpose; the cloud buttons stay hidden until the stubs are
  replaced. Flip `CLOUD_ENABLED` to true when the data layer lands.

## The in-match HUD — `src/components/wwe2k/HUD2K.tsx`

`HUD2K({ state })` renders 2K's 10-indicator HUD — Signature/Finisher prompt,
3-stock Finisher Meter, limb damage (body diagram, green → yellow → orange →
red), Vitality, Special Meter, Payback + ready state, Stamina, Cooldown timer,
Danger warning (KO matches), and a vitality bar per manager. Dark + red,
minimal, sits over the match as an overlay.

**Not wired in this pass.** The file's top comment states the wiring point: the
GameClient match loop builds a `HudState` from live match data and renders the
HUD over the match view. When the match uses 2K26's two-meter model (5
signatures + 5 finishers on independent meters), extend `HudState` with a
signature meter — the 3-stock pips are the 2K25 meter.

---

## File map

| File | What it is |
|---|---|
| `src/components/wwe2k/EntranceEditor.tsx` | Custom Entrance |
| `src/components/wwe2k/ShowCreator.tsx` | Custom Show |
| `src/components/wwe2k/MITBCreator.tsx` | Custom Money in the Bank |
| `src/components/wwe2k/VideoCreator.tsx` | Custom Video |
| `src/components/wwe2k/ImageCreator.tsx` | Custom Image (logo system) |
| `src/components/wwe2k/SignsCreator.tsx` | Custom Signs |
| `src/components/wwe2k/MatchCreator.tsx` | Custom Matches |
| `src/components/wwe2k/VictoryCreator.tsx` | Custom Victory |
| `src/components/wwe2k/ChampionshipCreator.tsx` | Custom Championship |
| `src/components/wwe2k/CommunityCreations.tsx` | Sharing hub |
| `src/components/wwe2k/HUD2K.tsx` | In-match HUD (display only) |
| `docs/CREATORS_2K.md` | This document |
| `src/components/wwe2k/K2Shell.tsx` + `K2CategoryList.tsx` + `K2SearchSort.tsx` + `K2Prompts.tsx` + `K2Counters.tsx` + `k2Theme.ts` | The K2 kit (separate pass — these creators import it) |
| `src/components/ArenaCustomizer.tsx` | Custom Arena (already in the repo) |

## Storage keys

| Key | Holds |
|---|---|
| `bannon_entrance_v1` | Saved entrances |
| `bannon_show_v1` | Saved shows |
| `bannon_mitb_v1` | Saved briefcases |
| `bannon_video_v1` | Saved videos |
| `bannon_image_groups_v1` | Image groups (with image data) |
| `bannon_signs_v1` | Saved sign sets |
| `bannon_match_v1` | Saved match types |
| `bannon_victory_v1` | Saved victory scenes |
| `bannon_championship_v1` | Saved championships |
| `customArena` | The arena settings (single object, pre-existing) |
| `bannon_creator_name` | The creator name stamped on saves (defaults to "You") |

## Where game-file content drops in later

When the Steam downloads land on the Oracle VM and the archives are extracted
(ARC Tool / Aurora Forge for `.pac`/`.cak`, Data Editor for `.pofo`/`.moveset`),
the content slots into these creators without changing their shape:

- **Entrance motions + movies:** the `MOTIONS`, `IN_RING_MOTIONS`, and
  `BUILTIN_MOVIES` lists in `EntranceEditor.tsx` — real 2K motion names and
  tron movies replace/extend the built-in placeholders.
- **Video clips:** the `BUILTIN_CLIPS` list in `VideoCreator.tsx` — extracted
  footage/renders become clips.
- **Music:** JUKEBOX track ids — the creators already store ids, so new tracks
  just appear in the pick lists.
- **Arena parts:** the arena creator's part lists (follow-up K2 rebuild).
- **Movesets:** `MOVESET_DB` + the moveset editor (separate pass) — `.moveset`
  files are the source.

Nothing in this pass reads game files. The creators are the shelves; the
extracted content is what goes on them.
