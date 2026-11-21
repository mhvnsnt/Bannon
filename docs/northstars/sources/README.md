# Research sources — UVPW + Neckbreaker (2026-11-19)

Raw evidence behind `../UVPW_RESEARCH.md`, `../NECKBREAKER_RESEARCH.md`,
and `../FILE_HUNT_LOG.md`. Public sources only, collected 2026-11-19.
59 files, ~5 MB. Nothing here is a game file — no builds, demos, or
assets exist publicly for either game.

## Layout

| Dir | Files | What it is |
|---|---|---|
| `uvpw/transcripts/` | 21 | Video/podcast transcripts: YouTube auto-captions (`.en.vtt`) + cleaned `.txt` transcripts (incl. Whisper transcriptions of CRITICAL! Ep 100, the MDK Club interview, and the Crit 114 tail) |
| `uvpw/tweets/` | 3 | Full tweet dumps for @UVWPRO + @Gackdaw (`.json`) + Gackdaw timeline (`.txt`) |
| `uvpw/video-metadata/` | 28 | yt-dlp metadata JSONs for the researched videos + Wayback CDX indexes of the @UVWPRO / @Gackdaw timelines + Odysee metadata |
| `uvpw/critical_rss.xml` | 1 | CRITICAL! podcast RSS feed (source of the Ep 100 / Ep 114 interviews) |
| `neckbreaker/` | 6 | Short source notes: PAC tribute, Steam threads, Spike/Moxley spot, CPW shoutout, SteamDB re-verify, coverage index |

## Notes

- Filenames with a video ID match the video cited in the reports
  (e.g. `2IBF7UaeLCQ` = the SmackTalks / Kenny Bomb reaction video).
- Tweet IDs in the reports (e.g. `1515976064329261057`) resolve against
  the tweet JSONs and the CDX indexes here.
- The research workdir's `work/` (Wayback HTML dumps, audio/video
  downloads, Whisper models, venv, pip cache) is scratch and stays
  local — the curated evidence is this directory.
