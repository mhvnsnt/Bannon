# Provenance & Licence Notes — God Within Sourcing Phase 2

Sourced 2026-11-20. These are FACTS about where things came from and what licence
(if any) they carry. Nothing here is a rule about what Bannon may do — Mars decides
that. The standing method (agreed 2026-11-17): combine open-source parts with
legal no-signup teardowns of closed competitors from public sources only; repackage
piece by piece; MDickie source is study/modding only — Bannon builds original
equivalents. Mars explicitly authorized decoding/decrypting game files for the
Bannon full pull (2026-11-19).

## Wrestling Empire v1.8.0 decompile

- **Source:** game-reverse-engineering repo, `teardown/wrestling-empire/`
  (PULL.md: Steam app 1620340, depot 1620341, pulled 2026-10-23, full depot
  517 MB, decompiled with ilspycmd 8.2). Fetched here via GitHub API raw.
- **What it is:** decompiled C# of a commercial game (MDickie / Wrestling Empire).
  No licence — commercial game code. Study/teardown only; Bannon builds original
  equivalents (same rule as phase 1's MDickie Blitz3D source).
- **Manual + Modding Guides:** shipped with the game (Manual.pdf header:
  "Wrestling Empire v1.8.0 Instruction Manual"). Same treatment as the code.
- **v1.8.0-changelog.md:** MDickie's own Steam announcement text, transcribed
  from the public Steam Community news page (app 1620340). Public announcement.

## Tekken 5 recomp (MrPrinceYL)

- **Repos:** https://github.com/MrPrinceYL/tekken5-recomp and
  https://github.com/MrPrinceYL/devilwithin-coop — both public, both created +
  pushed 2026-10-27, 2 stars each.
- **Licence: NONE.** Neither repo has a licence file (GitHub reports "None").
  Reference only — same treatment as the BAE extractor in phase 1. The repos
  contain no game files (their READMEs state this explicitly); the game's code
  and data are generated locally from the user's own disc image.
- **DevilWithin.md / coop.md / plan.md / bugs.md:** the author's own technical
  documentation (German-language), read and summarized here. Facts extracted
  into DEVIL_WITHIN_CONTENT.md; the docs themselves are kept as cloned.
- **Note:** the recomp pipeline needs Ghidra 12.1.4 + ghidra-cli + a Rust
  toolchain + the user's own Tekken 5 (USA, SLUS-21059) ISO. No ISO is in hand.

## Tekken5_Tools (smb123w64gb)

- **Repo:** https://github.com/smb123w64gb/Tekken5_Tools — public, created
  2026-09-13, pushed 2026-10-07, 2 stars. No README at root; no licence file
  found in the tree. 21 files fetched via GitHub API raw; the
  `LutWatch/pine_c.dll` binary (152 KB) was NOT fetched.
- **Treatment:** reference/tooling; no licence stated, so treat as
  all-rights-reserved reference unless the author adds one.

## SWEAR / CLWEAR (IngoHHacks)

- **Repos:** https://github.com/IngoHHacks/SWEAR and
  https://github.com/IngoHHacks/CLWEAR — public clones.
- **SWEAR has a LICENSE file** (kept in the clone; read it before reuse).
  CLWEAR's licence status: check the clone root (no LICENSE file was listed at
  the top level — CLWEAR.sln + global.json + CLWEAR/ only).
- **Mappings endpoint:** the rename mappings live in a Google Sheet behind a
  public Google Apps Script URL (hardcoded in both tools' source). Not fetched
  (Google JS interstitial blocks curl; needs a browser). The endpoint is public
  and unauthenticated — the tools call it directly.

## Devil Within FAQ + wikis

- **CJ800's Devil Within FAQ v2.30a** (GameFAQs, 13 Oct 2006): copyrighted by
  its author (Kelvin Tan); the FAQ's own terms forbid reproduction except
  personal private use. It is NOT copied into this workdir. Facts (move names,
  damage numbers, HP/FP tables, stage/boss structure, unlockable lists) are
  summarized in `sources/devilwithin/DEVIL_WITHIN_CONTENT.md` with the live URL
  recorded. The room-by-room walkthroughs are not reproduced.
- **Tekken Wiki (Fandom) / Tekkenpedia:** consulted for stage/boss/enemy
  summaries; facts summarized, no text copied.

## What this phase wrote

- `INVENTORY.md`, `PROVENANCE.md` (this file), `WORKLOG.md`,
  `notes-we-class-scan.json`, `sources/devilwithin/DEVIL_WITHIN_CONTENT.md`,
  `sources/we-decompile/v1.8.0-changelog.md` — original writing by this lane
  (facts + synthesis). No licence claimed; they live in Mars's workspace.
- `SHA256SUMS` — hashes of the files in this workdir (manifest, phase 1 pattern).
