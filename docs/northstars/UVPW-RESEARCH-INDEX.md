# UVPW + Neckbreaker — Research Index

**Date:** 2026-11-19 (research) / 2026-11-20 (swept into Bannon)
**Lane:** UVPW reverse-engineering + repo sweep. All findings are from **public
sources only**, every claim sourced + dated in the reports below.

This is the evidence base behind Bannon's two indie north stars
(`../NORTH_STARS.md`). Start here, then read the reports, then the design doc.

## Headline findings

### Ultra Violence Pro Wrestling (UVPW) — dev "Adam" / @Gackdaw / @UVWPRO

- **CANCELLED May 8, 2026** (Gackdaw). No public build, demo, or game files
  exist anywhere — 30+ sources checked (`FILE_HUNT_LOG.md`). A **private**
  Steam page + a Steam Deck-tested build do exist (Gackdaw, Dec 25, 2025);
  nothing public ever shipped.
- **Shot Caller IS a documented mechanic** — pre-match spot calling with a
  shared three-slot bar, promoter bonus for pulling spots off (Apr 2021
  interview, Apr 2022 tweet, Jun 2026 thread). The earlier deep-dive said
  it wasn't documented; this research overturns that.
- **Stamina system documented** (blue stamina bar in the Sep 2021 gameplay
  reveal), **tournament modes planned** (incl. a historic-tournament tape
  library), **crowd reaction** (crowd turns on whiffed grapples), **local
  2-player + online planned** from the ground up.
- **Ghoul system:** meter fed by deathmatch spots / weapon use, ghoul
  finishers (wrestler-specific signature spots), feed mechanic (head-lock
  steering into hazards), cinematic body-horror cameras.
- Do not confuse with **Ultra Pro Wrestling** (Sam Vallely / Hyperfocus
  Games) — a different, still-active game.

### Neckbreaker: Visceral Pro Wrestling — Steve Masson (@StevoMasson), on Steam

- **"Spike" identified:** the spiky board is Cope's spiked wooden plank
  from AEW; the Mar 22, 2025 clip demonstrates an **impalement mechanic**
  (spiked objects lodge in a wrestler's back). No released wrestling game
  is documented to have a weapon-lodges-in-body mechanic.
- **PAC tribute:** the Oct 10, 2026 "regular updates are returning" post
  followed wrestler PAC's death (Sep 27, 2026) by 13 days. **No Masson
  post since Oct 10, 2026** anywhere (six weeks of silence as of Nov 19).
- In public development since **~2020–2022**, not just since the Jul 2024
  Steam page. **Engine still UNCONFIRMED** (Unity best inference;
  Unreal effectively ruled out by min specs). SteamDB re-verified Nov 19:
  nothing changed (no depots/build, news hub empty, 18 topics, no dev
  replies).

## File map

| File | What it is |
|---|---|
| `UVPW_RESEARCH.md` (90 KB) | UVPW findings beyond the deep-dive + 4 overturned claims |
| `NECKBREAKER_RESEARCH.md` (31 KB) | Neckbreaker findings beyond the deep-dive (round 2) |
| `FILE_HUNT_LOG.md` (17 KB) | Source-by-source log of the hunt for game files for both games |
| `UVPW-FILES-MANIFEST.md` | File manifest — intentionally empty: no game files exist publicly |
| `sources/` (59 files, ~5 MB) | Raw evidence — see `sources/README.md` |
| `UVPW_DESIGN.md` | **Not in this PR** — lives in PR #123 (see below) |

## How it connects

- **Design doc + code:** PR #123 (`muse/owner-uvpw-reverse` → `main`, open)
  holds `docs/northstars/UVPW_DESIGN.md` (27 sections, the design distilled
  from this research), 9 native laws (`native/include/bannon_*.h`) and 3
  tests (`native/tests/test_uvpw_*.cpp`). The design doc's §25.1 records
  the wire-up status.
- **Deep dives:** `ULTRAVIOLENCE_DEEP_DIVE.md` and
  `NECKBREAKER_DEEP_DIVE.md` in this directory are the earlier reports
  these research docs build on and correct. PR #123 also carries
  corrections to both deep dives.
- **Overview:** `../NORTH_STARS.md` is the standing north-stars doc; its
  "Research base" section links here.

## Verification flags (used throughout the reports)

- `verified live` — seen in a page/file fetched on 2026-11-19.
- `index` — found via a web-index/search result.
- `archive` — recovered from a Wayback Machine capture fetched on 2026-11-19.
- `transcript` — from a video/podcast transcript (auto-captions or Whisper
  transcription done for this research).

## What is NOT here

- **No game files.** Neither game has any public build, demo, alpha, asset
  pack, or source anywhere (see `FILE_HUNT_LOG.md`). If files are obtained
  later (e.g. a creator hands over a private build), they go through
  `UVPW-FILES-MANIFEST.md` first (SHA-256 + size + description per file).
- **The base deep-dive report** (`research_notes/neckbreaker-ultraviolence-
  deep-dive-20261119-1609/report.md`) lives in the local research notes,
  another sweep lane's scope — these reports build on it and correct it.
- **Working scratch stays local:** Wayback HTML dumps, audio/video
  downloads, Whisper models, Python venv, pip cache (~2 GB in the
  research workdir's `work/`). The curated evidence is all in `sources/`.
