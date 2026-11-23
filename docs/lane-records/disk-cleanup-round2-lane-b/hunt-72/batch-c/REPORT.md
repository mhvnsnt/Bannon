# Batch C — roster originals (10): REPORT

**Lane:** bannon-hunt-72/batch-c · **Session:** b0a954a3 · **Date:** 2026-11-21 ~19:17–19:50 EST
**Task:** HUNT + BUILD + WIRE real models for the 10 missing roster originals.
**Branch (planned, NOT cut):** `muse/hunt72-originals` vs `muse/web-upgrade`. **No PR.**

## HEADLINE — build work STOPPED at an execution-risk flag

An execution-risk flag hit at ~19:19 on the exec call that ran `git` commands
inside `~/workspace/bannon-upgrade` (the only Bannon repo clone on this VM;
`~/workspace/bannon-work` and `~/workspace/bannon-merge-coordinator` have no
`.git`). Per the task instruction ("if a step hits an execution-risk flag, stop
at the flag and report what is built and ready, do not push past it") I stopped
all repo-touching work: **no branch cut, no commits, no PR, no donor-GLB
loading, no converter runs, no renders.** The flag's notice says the content
failed an execution-risk check and processing it can run code (repo hooks /
filters); the notice says to ask the user in plain words whether to go ahead —
as a subagent I cannot ask, so the parent must relay that decision.

**What IS done:** the full book research (below), the Nakota KoC2 exact-entry
handoff, the PR #268 technique summary, and the web-upgrade head check. All
research is on disk in this workdir; a cleared successor lane can start
building immediately from `RESUME-BRIEF.md`.

**Prior attempt:** the first Batch C lane (errored on a runtime restart) left
NOTHING — the workdir was empty when this session started at 19:17. Nothing
was redone; nothing was downloaded by this session.

## Web-upgrade head (FETCH-VERIFIED via GitHub API, ~19:44 EST)

- HEAD: `2765971dbea443633e41e8c840f1419d5aa281f4` — "Merge PR #260 (2K26 ring
  kit — BANNON_RING_2K)…" 2026-11-22T00:07:41Z.
- Prior: `e8e42a7a` (Merge PR #258, 23:57Z), `25eb65fb` (Merge PR #239, 23:13Z).
- The merge coordinator is actively merging — **re-check the head at branch
  time; do not trust this SHA after this report.**

## Per-character status — ALL 10 NOT BUILT / NOT WIRED / NO RENDERS

| # | Character | Donor / route | Status |
|---|---|---|---|
| 1 | MARQUIS | BANNON model (same person family) | NOT BUILT — blocked on flag |
| 2 | KARMA | QUEEN_TYNESHIA (`TYNESHIA_repaired.glb`, same person) | NOT BUILT — blocked on flag |
| 3 | SOLARIS_JUSTICE | BANNON palette/attire build (gold/solar) | NOT BUILT — blocked on flag |
| 4 | MDICKIE_LEGEND | MDICKIE model (same style family) | NOT BUILT — blocked on flag |
| 5 | RED_CLOUD | KoC2 Eiji Nakota GLB build (see handoff below) | NOT BUILT — no GLB exists anywhere yet; KoC2 lane job |
| 6 | CIERRA | QUEEN_TYNESHIA / KELLY_KELLY donor-blend (PR #268) | NOT BUILT — blocked on flag; best-guess look, Mars's direction pending |
| 7 | NEXUS_PRIME | STONE_CORE donor-blend | NOT BUILT — blocked on flag; best-guess look, Mars's direction pending |
| 8 | BRISK_CJ | RICOCHET donor-blend | NOT BUILT — blocked on flag; best-guess look, Mars's direction pending |
| 9 | BLUE_P6 | STICK_UP donor-blend | NOT BUILT — blocked on flag; best-guess look, Mars's direction pending |
| 10 | CASSIAN_THORNE | AJ_STYLES / RICOCHET donor-blend | NOT BUILT — blocked on flag; best-guess look, Mars's direction pending |

Nothing was downloaded. Nothing was bought. No Tripo3D assumed (access still
pending). No model invented.

## What the books ACTUALLY say (full-text search, this session)

Searched: all 7 book `.txt` files + `Off The Top Rope cast and characters .txt`
+ `BannonFullRosterManifest.cpp` (copy at
`~/workspace/bannon-verify-and-complete/lanes/bookchar-numbers/`) + canon docs
in `~/workspace/bannon-verify-and-complete/lanes/bookchar-numbers/canon/`
(only 3 files; no hits for any of the 5). Case-insensitive, incl. spelling
variants (Sierra/Ciera, "nexus" alone, "P6", "brisk" as a word).

### The 5 no-description originals — verdict: 4 have NO book presence at all

- **CIERRA — zero mentions anywhere.** Not in any book, not in the cast file,
  not in the manifest. Game-only character. No description exists to build
  from. Female name only.
- **NEXUS_PRIME — zero mentions as a character.** "Nexus" appears ONLY as the
  Nexus build system/backend (the "Book help idea… from claude.txt" feedback
  file). Game-only character. No description exists.
- **BRISK_CJ — zero mentions.** Not even the word "brisk" appears in any book
  text. Game-only character. No description exists.
- **BLUE_P6 — zero mentions.** "P6" has zero hits anywhere. Game-only
  character. No description exists.
- **CASSIAN_THORNE — rich role material, NO physical description.** What the
  books do say (all quotes verbatim, with sources):
  - "The Golden Ratio" — cast file line 230: `Cassian "The Golden Ratio"
    Thorne | LP 1, SU 4, Sun in Leo | The System's Perfect Weapon/Temptation.
    Represents the flawless, solitary power Marquis abandoned.`
  - "The Ultimate Lure / Temptation" — Book 3 (NWC; Agents of Temptation);
    cast line 35: style `Flawless/Regal/Technical. (Flawless Execution)`.
  - "The Solitary Ascetic: Lives a minimalist life focused on perfect physical
    and mental conditioning. He genuinely believes external relationships
    dilute power." (cast line 179)
  - "Smooth, calculated voice" (Book 3:1167); "A slight, cold smile" (Book
    3:1624); "cool, calculating monotone" (Book 3:1655).
  - "Cassian Thorne is the lure of solitary perfection — the temptation to go
    lone wolf… Cassian fights flawlessly and alone… his fighting style should
    feel seductive and clean." (Claude feedback file, lines 55–57, 109)
  - Only attire note in all 7 books — Book 5:566: "wearing a pristine, albeit
    dirty, white suit. He was inspecting a diamond necklace through a
    jeweler's loupe." (acting as a fence for stolen goods)
  - Moves seen: Kryptonite Krunch (Rolling Death Valley Driver), Backstabber,
    Boston Crab (Book 3). "His LP 1 power is in manipulation, not fighting"
    (Book 3:1292).
  - **No hair, skin, height, build, or race description anywhere.** The
    "ideal proportions" brief comes from the "Golden Ratio" title + "perfect
    physical conditioning" line only.

**Why 4 of the 5 are absent:** Mars himself noted it in the Claude feedback
file (line 128): "the game has new characters they were not in the books…
Look at the code you'll see new characters not mentioned in the books." The
4 are game-only originals; their looks are Mars's call, and any build is a
best-guess pending his look direction — label it so.

### The other 5 — what the books say

- **MARQUIS** — Manifest line 8: `Marquis Whitacre | Bannon / Maime / Solaris
  Justice | The Broken Architect | The Alliance | LP 3, Exp 5, SU 2`. Cast:
  full name Marquis Deshaun Whitacre (LP 3, Exp 5, SU 11/2; Scorpio Sun, Leo
  Rising, Mars in Virgo); "The Driven Artist: Quiet, intensely focused on
  philosophy and numerology. Seeks authentic emotional connection (SU 2) and
  hates pretense." Style Agile/Technical/High-Risk. **No physical
  description.** Build from BANNON stands (same person family).
- **KARMA** — Manifest line 9: `Tyneshia Hall | Karma | The Anchor /
  Structural Builder | The Alliance | LP 4, Exp 7`. Book 5 (1):3604:
  `TYNESHIA: "I am the Queen of Clubs. I am Karma. And I am joining the
  roster."` "10 of Clubs" mental speed; "She pulled her hair back" (only
  physical-adjacent detail). Tyneshia is "the quiet structural force…
  presence and stability… the only person who sees both Marquis AND Bannon
  AND Maime clearly and stays anyway" (Claude feedback). **No physical
  description.**
  - ⚠️ MISATTRIBUTION WARNING: Book 4 (1):730 — "The God of Restriction
    (Karma). Tall, gaunt, methodical." — is **SATURN (The Timekeeper)**, a
    Dynasty enforcer; "Karma" there is the archetype label, NOT the
    character Karma. Do NOT use "tall, gaunt" for her.
- **SOLARIS_JUSTICE** — Book 1 Ch 1 is "The Fall of Solaris Justice":
  "the charismatic performer", "The Idealist" / "The Technician" / "The
  Performer"; Marquis's pre-Bannon identity, "officially dead" after the GSW
  expulsion; Ch 6 "The Disintegration: Solaris Justice → Bannon". Same
  person as Bannon/Marquis. **No physical description; the gold/solar
  palette is the hunt's brief, not a book quote.**
- **RED_CLOUD** — Manifest line 14: `Chief Red Cloud | Moral Core | The
  Alliance | LP 9, Exp 6`. Cast: "Native American (Ally)", "Moral Core /
  Wisdom", Grounding Technician/Submissions, finisher The Ancestor's Lock
  (Texas Cloverleaf). 481 #147 Eiji Nakota — and **Mars confirmed ALL 481
  canon names ~19:19 on 2026-11-21**, so the Nakota link is now
  canon-confirmed, not merely proposed.
- **MDICKIE_LEGEND** — no book presence found (not in manifest, no hits in
  any book text). MDickie-style tribute, game-only. Donor MDICKIE already
  wired in the game.

## RED CLOUD / Nakota — exact KoC2 handoff (for the KoC2 lane)

- **Confirmed NOT built:** no `nakota.glb` in `~/workspace/creator-koc2-renders/glb/`
  (155 GLBs, re-checked 19:17 + 19:46) and none in the Batch A pull lane
  (`~/workspace/bannon-pull-batch-a/glb/` holds only
  `agent_canuck_gedo_koc2.glb` + `cold_frost_hase_koc2.glb` as of 19:46).
- **Roster entry (exact):** `~/workspace/koc2-english/data/koc2-roster-romanized.json`,
  **index 14** of 363: `{"name_ja": "エイジ・ナコタ", "name_romaji": "Eiji Nakota"}`.
- **Name table:** kactusken `translation/text/wrestlers.txt` **@ 324**
  (KC2FIRE.000 entry 2010). Also `translation/text/teamdata.csv` line 376
  (shop entry).
- **Why never built:** he is NOT in the 209 moveset roster the 155-GLB lane
  worked from (per hunt-A).
- **Still owed — the rosterdb lookup:** the build needs Nakota's rosterdb
  entry (face_id / body_file / costume_file) via `tools/rosterdb.py` + the
  ELF tables, then the same `download_mdl.py` + `assemble_all.py` path the
  155 used (`~/workspace/creator-koc2-renders/`; pipeline doc PART-A.md).
  **Do NOT conflate the three indices** (verified this session): name-table
  index 324 ≠ romanized-list index 14 ≠ rosterdb id (`koc2_id`) — e.g.
  name-table @152 is Nobutaka Araya while `koc2_id` 152 is #2 Trainee in
  `manifest.json`. The rosterdb id must come from the rosterdb lookup.
- **2K mod:** none (PWM 0 hits, per hunt-A). Fallback if the KoC2 build
  stalls: Daz Genesis build.
- **Proportion note:** the KoC2 head fix is in (face scale now measures to
  the neck joint); still verify proportions on wiring per the task.

## Build technique notes (for the successor lane)

- **PR #268 donor-blend technique** (for Cierra / Nexus Prime / Brisk CJ /
  Blue P6 / Cassian Thorne): donor-body morph targets baked onto real 2K
  models as glTF blendshapes, driven through the engine's existing
  `applyShapeMorphs` path. Scripts + docs in `~/workspace/bannon-body-morphs/`
  (`blend_bodies.py`, `swap_part.py`, `verify_topology.py`,
  `2K26-BODY-MORPHS.md`, `PR_BODY.md`). Proven on Melissa Kennedy
  (Stephanie→Chyna blend). Key lessons: outfit transfer + smoothing + 4mm
  clearance or the body tears through the outfit above weight 0; preserve
  the `Body_*` authored defaults (per-frame apply wipes the GLB 0.5 default
  to 0 otherwise); hair is swappable (separate `M_Hair` mesh, joint remap by
  name); beards are baked into heads — no separate beard mesh exists in
  2K26's files (verified 0 across all converted GLBs + 0 in the 14,440-part
  CAS catalog). 2K26 models share body topology — verify with
  `verify_topology.py` before blending.
- **Converter (fixed, do not fork):** canonical in the repo `tools/` +
  PR #264 fixes (Euler ZYX + pal>512 guard + top-4 weight fix + wave 3h
  BONE-variant detection). Recipes: `~/workspace/joemashups-convert-wave3h/REPORT.md`
  (read this session: gates A0–A6 + B1 + pose tests, NO-SPARSE-COMMIT
  verification pattern, gitleaks-before-push).
- **Gates incl. A7 (skin-complete). Posed renders for every model,
  look-checked before landing.** No renders exist yet for any of the 10.
- **Disk:** ~21.8G logical headroom (coordinator's figure; this session
  downloaded nothing). A full-workspace `du --apparent-size` timed out at
  180s — measure per-directory, not whole-workspace.

## Still owed (with exact reason)

1. **All 10 builds + wiring + renders + PR** — blocked on the execution-risk
   flag (repo access). Needs the parent/user decision the flag notice calls
   for, then a cleared successor lane.
2. **Nakota KoC2 GLB build** — owed to the KoC2 lane (rosterdb lookup +
   pipeline run); exact entry above. Batch A has not built it either.
3. **Look direction for Cierra / Nexus Prime / Brisk CJ / Blue P6** (and the
   final Cassian look) — Mars's call; the books contain nothing. Builds must
   be labeled best-guess pending his direction.
4. **Marquis ideal version** (Tripo3D from Mars's own likeness) — his call;
   Tripo3D access still pending. The BANNON-based version is the build-now
   route.
5. **Web-upgrade head re-check** at branch time (base is moving; PR #260
   merged 19:07 EST, minutes before this session's check).

## Files

- `REPORT.md` — this file.
- `RESUME-BRIEF.md` — exact next steps for the successor lane.
