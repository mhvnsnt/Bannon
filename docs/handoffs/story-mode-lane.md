# Handoff — Story Mode lane

Owner order (2026-11-23 ~10:53 EST): get everything landed, nothing held hostage.
Plain words.
- **Story Mode** = Showcase renamed, built from the OTTR books, every match that
  actually happens in the books, Book 1 + all preface TXTs through the last book.
  Books were written by Gemini (not the smartest version) — rewrite better like a
  real writer with real wrestling research, don't change the story much, fix
  AI-sounding dialogue/settings, flag and ask the owner as we go.
- Pick-a-character: winner path follows the book; loser path goes a different way,
  objective to win either way, different objectives in between, RTR real-time-render
  cutscenes like WWE 2K Showcase. Bannon ships MP4/WebM, not BK2.
- **God Within** = its own mode; **the Island is PART of God Within**.
- **Career Mode** = renamed from 2K26 MyCareer/MyRISE, separate from Story and God
  Within. Get **100% of 2K26 MyCareer first**, then modify RTRs/cutscenes/stories
  to fit the owner's universe. Pick ANY character, MDickie style. Plan: Acts 1–6
  mapped to Books 1–6; Act 7/Book 7 deliberately NOT placed.

## What this lane did
- **Complete combat inventory** (`~/workspace/bannon-story-mode-all-combat.md`,
  1,856 lines): **238 fought matches** (Bk1 23, Bk2 16, Bk3 51, Bk4 40, Bk5 89,
  Bk6 19, Bk7 0); **A playable-now 110, B buildable 76, C not-yet 52**; non-match
  combat 82; sparring/training 11; boss encounter 1 (Bk7 Bannon vs Onyx, owner call).
  Every participant named even in group fights (40-Man Rumble all 41 entrants +
  elimination order; winner John Ford; Cody Callahan never eliminated — contested,
  owner call). 17 open owner calls listed in the inventory — none decided.
  Retired totals: do NOT quote 34, 136, 223, 227, or the 104/28 split except as history.
- Cutscene plan: 53 arc-chapters, 159 cutscenes scripted, 236 match rows, 90 GAP flags.
  **Generated chapter MP4s for scripted beats: 0** (packs READY-TO-GENERATE only; no
  GPU in sandbox; intro = Flow/Veo 3.1 Lite free credits, do NOT use Veo Fast/Quality
  — retire 2026-12-05; JANCTION credit PAUSED).
- Rendered chapters (show dir `~/workspace/bannon-story-mode-cutscenes/show/`):
  **B1-01 CDG2 proof reel (24 fps) DONE, PASS** — `b1-01-cdg-proof-reel-24fps.mp4`,
  H.264 1280×720, 173f, 7.2 s, 440,717 B (proves the engine only; scripted prologue
  beat still NOT renderable). **B1-04 Powerbomb DONE, PASS WITH CAVEATS** —
  `b1-04-powerbomb.mp4`, 155f, 6.5 s, 518,988 B; shorts flap visible in standing
  segments — converter residual, labelled not hidden. Models in CDG/PB renders are
  UNTEXTURED-STANDIN (white Finn/Cass), only ring textured; a later lane's renderer
  loads TEXTURED Finn/Cass GLBs (12 and 11 textures) — keep the two render contexts
  separate. Receiver mesh spike DIAGNOSED + FIXED for lying receiver (`vector` takes
  HIPS world orientation in that renderer). B1-02/03/05/06 and Books 2–6 NOT
  renderable yet (no 2K26 pin clip — VPW2 pin/sub clips now catalogued).
- Career brick cap mismatch: `bannon-career-mode.js` caps attributes 1–99; owner cap
  is now 150 — update still owed.

## What is landed vs what is still workspace-only
- Workspace records (staged as docs by the land-everything sweep where text):
  `bannon-story-mode.md`, `bannon-story-mode-all-combat.md`,
  `bannon-story-mode-all-matches.md`, `bannon-story-mode-cutscenes-rtr.md`,
  `bannon-story-mode-cutscene-videos.md`, `bannon-story-mode-objectives-count.md`,
  `bannon-story-mode-showcase-base.md`, `bannon-combat-bk1-2.md`,
  `bannon-combat-bk3.md`, `bannon-combat-bk4.md`, `bannon-combat-bk5-7.md`,
  `bannon-bk2-videos-voiceovers-all-modes.md`, plus the cutscene pack dirs under
  `~/workspace/bannon-story-mode-cutscenes/` and `bannon-story-mode-rtr/`,
  `bannon-story-mode-immersion/`.
- Binaries (MP4s, PNG stills, frame sequences) in
  `~/workspace/bannon-story-mode-cutscenes/show/` — route: GitHub Release / LFS
  or browser upload; they are show pieces, not engine files. Show cutscenes/RTRs
  as they are made — stills AND actual playable videos, no substituting a still
  for a video.
- Career code (`bannon-career-mode.js`, `bannon-career-rpg-lane1.js`,
  `bannon-gm-season-engine.js`, `bannon-universe-sim.js`, `bannon-godwithin-island.js`)
  is workspace-only — needs repo paths confirmed before staging (see the
  land-everything inventory NEEDS-PATH list).

## Next step
Work the inventory's 17 open owner calls; generate Book 1 cutscene MP4s + voiceovers
(show stills + videos inline as made); finish remaining move videos as render
throughput allows. Apply the Career cap 99→150 update.

## Owner rules that apply
- Story Mode is Showcase renamed — built from the books, every match that actually
  happens in the books. Do not change the story much; fix the AI-sounding writing.
- Show cutscenes as they are made — stills AND playable video.
- The owner's decisions happen in the Bannon chat. Do not re-ask answered questions.
