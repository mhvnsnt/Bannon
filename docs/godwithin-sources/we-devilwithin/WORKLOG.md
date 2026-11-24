# Worklog — God Within Sourcing Phase 2

Task: most recent Wrestling Empire + full Tekken 5 Devil Within. Sourcing only.
Workdir: `~/workspace/godwithin-we-devilwithin/`. Lane: subagent ce717ead.

## 2026-11-20 ~17:50–18:05 EST (pre-compaction)

- Read the task + phase 1 inventory; mapped the six GOD_WITHIN build-plan steps.
- Found the WE decompile in game-reverse-engineering `teardown/wrestling-empire/`.
  `git clone` failed twice on auth (credential helper works for ls-remote but not
  clone); fetched all 93 files via GitHub API raw (8.7 MB). The two Modding Guide
  PDFs failed first (spaces/parens in URL), succeeded on retry URL-encoded.
- Proved the decompile is v1.8.0 (`Characters.cs: latestVersion = 1.8f`), NOT
  v1.77 as PR #140's body says. Confirmed Steam's current version is v1.8.0
  (19 Oct 2026 announcement).
- Ran the string-literal/method scan over all 86 .cs files; identified all 43
  obfuscated classes (saved `notes-we-class-scan.json`). Key find: GIMNNPMAKNJ
  = free-roam world builder (the step-1 file).
- Extracted Manual + Modding Guides to text with pdftotext.
- GitHub search: 26 WE modding repos; cloned SWEAR + CLWEAR; read Patcher.cs +
  Program.cs in full (mappings via Google Apps Script endpoint).
- Overturned the Oct 2026 "no T5 tools exist" conclusion: found MrPrinceYL's
  Tekken 5 recomp (published 2026-10-27) + devilwithin-coop; cloned both.
  Found smb123w64gb/Tekken5_Tools.
- Read DevilWithin.md lines 1–120; read SWEAR Patcher.cs.
- **Execution-risk flag fired twice** (on a clone exec result + a follow-up ls):
  do NOT run/clone/extract/build/import the cloned-repo content; muse.read only
  for the cloned repos; no exec against them. Sourcing (reading docs) is
  unaffected. No prohibited action was needed for this task.

## 2026-11-20 ~18:05–18:30 EST (post-compaction)

- Read DevilWithin.md lines 121–652 (rest): debug menus, mod menu, character
  system (60 profiles), teams, camera, boss fights, items/objects, stage
  select + unused stages, TK5DATA2 file inventory (326 entries), boss/Ogre
  mapping, cut content, CAP story-text format, Easter eggs, mod text injection.
- Read CLWEAR Program.cs (same Apps Script endpoint; columns B dev / A prod + C).
- Tried fetching the SWEAR rename mappings via curl (plain + -L): Google's JS
  interstitial blocks both. Saved nothing (deleted the HTML junk). Flagged as a
  browser-task gap in INVENTORY.md §5.
- Read coop.md (local 2-player co-op + split screen) and tekken5-recomp
  README.md (full pipeline) + plan.md (GPU rasterizer, done 14 Oct) in full.
- Listed Tekken5_Tools tree via GitHub API (no clone); fetched 21 files
  (112 KB) via API raw — NUDP model tools, asset rip/inject, file-table tools.
  Skipped the pine_c.dll binary.
- Searched + read Devil Within wiki material (Tekken Wiki, Tekkenpedia).
- Opened CJ800's GameFAQs FAQ (5,506 lines) via browser.open; read §§01–07
  (gameplay, Devil gauge, combo bonus, objects, result screen, FULL move lists
  + damage for Jin and Devil Jin), §13 (full mob list with HP/FP), §§14–15
  (story text, unlockables, all 40 Evil Symbol rewards). Did NOT read the
  room-by-room walkthroughs §§08–12 (~3,200 lines) — link kept instead.
  Tried curl for the FAQ: direct = 403, Wayback snapshot = stub page without
  the FAQ body. Browser.open was the working route.
- Opened the Steam Community news page (app 1620340): full v1.8.0 changelog +
  changelogs back to Nov 2024.
- Wrote `sources/devilwithin/DEVIL_WITHIN_CONTENT.md` (27 KB synthesized doc),
  `sources/we-decompile/v1.8.0-changelog.md`, `INVENTORY.md`, `PROVENANCE.md`,
  this worklog, and `SHA256SUMS`.

## Notes for the next lane

- The WE decompile is v1.8.0 — PR #140's "v1.77" is stale; correct it when
  touching that PR.
- The build lane's first reads: GIMNNPMAKNJ.cs (world builder), NEGAFEHECNL.cs
  (dialogue), HJMNFNHBABO.cs (contracts), LIPNHOMGGHF.cs (screen flow),
  BLNKDHIGFAN.cs (camera), DEVIL_WITHIN_CONTENT.md (all of it).
- The SWEAR mappings cross-check needs a browser task (public Apps Script URL,
  columns A/B/C) — see INVENTORY.md §5 gap 4.
- A Tekken 5 (USA, SLUS-21059) ISO is the gating item for running the recomp
  pipeline or ripping Devil Within models. Not on Steam; parent's call.
- Execution-risk flag: do not run/build/import anything under
  sources/MrPrinceYL_*/ or sources/IngoHHacks_*/. Reading is fine.
