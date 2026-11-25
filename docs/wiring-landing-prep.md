# JCW show + guest stars — wiring + landing prep

Date: 2026-11-22. Repo: **mhvnsnt/Bannon**. Status: **WORKSPACE-READY ONLY —
nothing pushed, merged, or deployed.** No live build status is claimed here;
nothing in this brick has been run in the engine.

**Owner has authorized landing** (2026-11-22, MEMORY.md): start landing ALL
of it, merged cleanly, actually in the playable game; as long as it merges
cleanly, land it, do not hold it back for owner re-review. This subagent
still cannot push/merge itself (no GitHub write approval in a subagent
turn) — the landing lane proceeds when it has write approval.

## What this is

A unified brick that wires the JCW show and its guest stars into Bannon,
built from the two verified source records in
`~/workspace/bannon-tarzanian-devil/`:

- `TARZANIAN_DEVIL_GUEST.json` — Tarzanian Devil guest-star record
- `JCW_GUEST_ARENAS.json` — both arenas, distinct ids
- `test-guest.cjs` — source tests, 21/21 pass

Plus the parallel gatherers' files, which landed in this same directory
after the brick was first built and were then reconciled against it
(see "Reconciliation with the parallel gatherers"):

- `jeff-ref-show.md` + `jcw_lunacy_show.json` + `referee-resolution.js` +
  `test-jeff-ref-show.cjs` (Gatherer 1 — Jeff the Ref + show build)
- `guest-stars-search.md` (Gatherer 2 — JCW guest-star search, PWM sweep)

Files in `~/workspace/bannon-jcw-show-guest-stars/`:

| File | What it is |
|---|---|
| `JCW_SHOW_GUEST_STARS.json` | The unified brick (show, referee override, guest stars, arenas, ShowAssets, landing lists) |
| `jcw_lunacy.showprofile` | `.showprofile` for the JCW show, same format as `bannon-gap5/shows/netfed.showprofile` |
| `jcw_lunacy_show.json` | Gatherer 1 show brick (same show id/arena id, same approvals) |
| `referee-resolution.js` | Gatherer 1 resolver brick: `resolveReferee(showId)` / `isJeffShow` |
| `test-jcw-show-guest-stars.cjs` | Headless tests for the unified brick — **95 passed, 0 failed**; `node --check` clean |
| `test-jeff-ref-show.cjs` | Gatherer 1 tests — **35 passed, 0 failed** |
| `jeff-ref-show.md` | Gatherer 1 record |
| `guest-stars-search.md` | Gatherer 2 record (PWM sweep: no second guest star) |
| `staging/` | Landing staging dir, repo-relative paths + `MANIFEST.md` |

## Owner approvals — DECIDED, not open

All 2026-11-22, recorded in the brick (`ownerApprovals2026-11-22`):

1. **Jeff the Ref replaces Standard Referee 3 — DECIDED/APPROVED.** Do not
   list as open. Scope: show-scoped to the JCW show (`jcw_main_event`) only.
2. **Using ALL ShowAssets — DECIDED/APPROVED.** Violent J Fight Club
   cut-intro, Faygo/Hatchet props, Location/Nameplate/Universe BG/Matchup/
   Replay/Results graphics (plus transition), JCW Lunacy as its own show.
   Do not list as open.
3. **JCW Lunacy is its own show (MAIN EVENT) — DECIDED/APPROVED.**
4. **Keep BOTH arenas — DECIDED/APPROVED (earlier 2026-11-22).** Original JCW
   Lunacy as a guest arena AND the NETFED rebrand as a second arena; the
   rebrand does NOT replace the original.
5. **KAOS arena — DECIDED/APPROVED.** Owner is INDIFFERENT: include it, do
   not drop it, ship as a SEPARATE arena. Content still unexamined;
   examination + separate-arena build is remaining work. NOT covered by the
   ShowAssets approval.

Resolves `bannon-tarzanian-devil-jcw.md` §10 gap 9 (Jeff the Ref texture +
ShowAssets: carry into Bannon or drop) — **RESOLVED: carry, all of it.**

## Owner directions applied to the Tarzanian Devil gaps (2026-11-22, MEMORY.md)

These were open owner calls in the guest record; the owner has now decided
them. They are recorded in the brick (`guestStars[0].gapsOwnerCalls`) as
tasks, not calls:

- **Second attire:** owner says he has TWO attires, Attire 1 and Attire 2 —
  one red, one with a green mask — **FIND BOTH in the repo**. Repo
  currently holds ONE GLB (attire01, Attire 2). The find is the task.
- **Stats:** use what sounds correct for him, 2K26-style, based off his
  real research; do NOT use raw real-research numbers as-is.
- **Missing moves (WILD SWANTON, MISDIRECTION RANA):** use closest WWE
  2K26 moves as substitutes where no clip exists; capture/find clips where
  possible.
- **JUNGLE_JUICE__RECV low coverage 18/66:** re-capture better if possible,
  using source tape / Facebook / TikTok research via browser.
- **TZ_SCOOP_SLAM / TZ_TILT_WHIRL_SLAM attacker halves:** make them work
  with 2K26 moves if possible, else re-cut.
- **Written consent: CLOSED.** Do NOT ask owner for it — he said Tarzanian
  wanted to be in the game, use whatever footage owner wants to use.
- **Re-rig:** re-rig Tarzanian to the universal 2K26 rig used for all
  models so all animations work. (Replaces the old skinqa re-rig question;
  skinqa p95 0.1089 WEAK stands as the reason.)
- **NetFed weekly:** owner says PICK a name/day, use an empty slot;
  multiple shows can share a day in Universe mode. Delegated pick, not an
  owner call.

Engine-wide owner decisions recorded the same day (class system: MIX of all
systems on top of 2K26, class is a label not a lock; combo system: 2K26
strings up to 5 hits, Giants/Powerhouses can combo) are NOT JCW-gated and
change nothing in this brick — but the Tarzanian 2K26-substitute moveset
work should follow them when that lane runs.

## The brick, in brief

- **Show** `jcw_main_event` — "JCW LUNACY — MAIN EVENT", arena `jcw_lunacy`,
  announcer DISABLED, template SMALL VENUE, venue NORMAL, menu image 12,
  logo NONE, era NONE, slot EMPTY/unslotted, promotion JCW (real-world
  Juggalo Championship Wrestling — NOT a Bannon book promotion). Day / GM /
  participants / match table / championships / divisions / power rankings
  are all TBD, not invented.
- **Referee override** — inside show `jcw_main_event`, the referee renders
  as **Jeff the Ref** instead of **Standard Referee 3**. Show-scoped: it
  must NOT leak to other shows or arenas. Resolver brick
  `referee-resolution.js` accepts `jcw_main_event` (canonical) and the
  arena-id alias `jcw_lunacy`; everything else (incl. `netfed`,
  `exhibition`, null, unknown) returns `standard_referee_3`. The 2K26
  source does it globally (a texture bake-over inside the CAK); Bannon
  must NOT copy that — no global replacement, base asset never modified.
  Referee follows the SHOW, not the wrestler: Tarzanian Devil guesting in
  `netfed`/exhibition does NOT carry Jeff with him. Source wording (from
  the pack's INSTALLATION INSTRUCTIONS.md): "The included CAK also contains
  a Referee texture replacement for 'Standard Referee 3' to change him to
  JCW Referee 'Jeff the Ref.' Make sure for Create-a-Show to select
  'Standard Referee 3' in the referee section when creating the JCW LUNACY
  show." Source discrepancy recorded: that section's heading says
  "Bake-over default Ref 44" while the body says "Standard Referee 3" —
  base id is `standard_referee_3` per the body and the owner's instruction.
- **Guest stars — exactly 1 verified: Tarzanian Devil** (`tarzanian_devil`).
  Wired like the Tarzanian Devil guest record: home promotion JCW, home
  arena `jcw_lunacy`, may appear in `jcw_lunacy`, `netfed`, `exhibition`,
  `story_mode_guest_spot`. He is NOT a NETFED roster member. Finisher
  JUNGLE JUICE (clip in hand), signature TIGER FEINT KICK (score 100);
  WILD SWANTON and MISDIRECTION RANA have null clips — documented names
  only, nothing invented. Model GLB already in repo, no new binary needed
  for the wrestler himself. Real name: canonical value stays **Tarzan
  Duran** (owner/CLAUDE.md identification); Gatherer 2 found a Wikipedia
  row listing "Tarzan Duran/Ugh | Randall Michael Christie" — recorded in
  the brick as new secondary evidence, not a re-confirmation ask.
- **Guest-star search result (Gatherer 2, PWM sweep 2026-11-22):** no
  second JCW guest star exists. Only Tarzanian Devil has any want-in
  evidence; no free 2K26 character mod exists on PWM for any other current
  JCW roster member (45-name sweep; closest usable material is 2K25:
  Nic Nemeth #13229, ICP #13206, ICP GFX #13255 — all need porting, none
  downloaded, none consented). Violent J is commissioner, not a wrestler
  guest star. **Do not invent more guest stars.**
- **Arenas — two entries, distinct ids** (fixes the old `profile_None`
  collision where JCW Lunacy and GM Construct shared one id):
  - `jcw_lunacy` — guest arena, ALL JCW/Juggalo branding kept, guest star
    Tarzanian Devil, Jeff the Ref, MAIN EVENT show.
  - `netfed` — rebrand arena, ZERO JCW branding, source `jcw_lunacy`,
    standard referees, **not yet selectable** (honest).
  - Picker rule: two separate picker entries, never one overwriting the
    other.
- **ShowAssets — 11 items**, all owner-approved (see § "Asset status").
  Graphics slots: intro, transition, location, nameplate, universe
  background, matchup, replay, results.

## Asset status — verified on disk 2026-11-22

The source zip is in hand and partly extracted. Do not repeat the old
"nothing in hand" line — it is wrong for the propmaps and the profile.

- Zip: `bannon-mods/mega-batch-2026-11-22/T-MAX_X-H - JCW_Lunacy_2K26_arena_ShowAssets_and_weapons.zip`
  (2,154,564,170 B, sha256
  `f40bfaaf12606c62febd0d775b48154f7bffe1563e415d2cb0f4de5c09253796`
  — re-computed by Gatherer 1, matches prior record; 11 entries = 8 files
  + 3 folders, 2,240,327,780 B uncompressed, verified from the 7z listing).
- **Extracted to disk** (`pwm-scratch/inventory/extracted2/T-MAX_X-H - JCW_Lunacy_2K26_arena_ShowAssets_and_weapons/`):
  `JCW LUNACY_.arenaprofile` (536 B), `9501_Faygo_Cola_Can.propmaps`
  (168 B), `ICP_Juggalo_Hatchet.propmaps` (168 B) — sizes verified by stat.
- **`.wem` is a loose zip entry** (`Violent J - Fight Club - cut intro.wem`,
  4,694,950 B) — extractable from the zip with 7z, no CAK tooling needed.
  NOT yet extracted to disk (no `.wem` found on disk). Bannon jukebox
  wiring (transcode + `BANNON_JUKEBOX` entry) still owed.
- **`.cak` is on disk** (`pwm-scratch/inventory/caks/.../T-MAX_ARENAS_JCW_and_KAOS.cak`,
  2,235,624,485 B) but FDIR-opaque on Linux.
- **Inside the .cak (extraction pending):** all eight show-graphics slots
  (intro, transition, Location, Nameplate, Universe BG, Matchup, Replay,
  Results), the intro cut replacing `cav_207.bk2`, and the Jeff the Ref
  referee texture. Exact filenames/sizes TBD on extraction — do not invent.
  Extraction needs Aurora CAK Foundry on a Windows host with the owner's
  2K26 install (Oodle), plus VM disk relief (13–22 GB free per CAK, one at
  a time). Propmap → Bannon weapon wiring still owed.
- **No JCW geometry GLB exists yet.** Both arenas render as procedural
  stand-ins until the .cak is extracted. Arena Havok features from the
  ReadMe (climbable stage, merch table, elevated hardcam-side floor, bar
  area, ladder to a second floor, climbable minitron entrance, rebuilt
  exterior Stadium area) are spec'd, NOT implemented.
- **KAOS geometry** is inside the same .cak, unexamined; the decision to
  include it as a separate arena is made, the build is owed.

## Reconciliation with the parallel gatherers

- **Gatherer 1** (`jeff-ref-show.md`, `jcw_lunacy_show.json`,
  `referee-resolution.js`): fully aligned — same show id
  `jcw_main_event`, same arena id `jcw_lunacy`, same show-scoped referee,
  same DECIDED approvals, same KAOS include-as-separate decision, same zip
  sha256. Their suite cross-checks the unified brick and vice versa.
  Their record notes the unified `.showprofile` adds `show=MAIN EVENT` /
  `announcer` / `refereeOverride` fields beyond the 19-field format used
  by `netfed`/`monday_night_iron` — schema verification against the repo
  parser (`BANNON_CREATE_SHOW_2K26`) is still owed before export.
- **Gatherer 2** (`guest-stars-search.md`): confirms exactly one guest
  star; adds the Wikipedia real-name row (recorded, not adopted), the
  full 36-person current JCW roster list (Wikipedia, crawled 2026-11-13),
  and the PWM sweep (9,363 uploads total, 447 2K26; JCW content = #14415
  only). Raw search JSONs: `~/workspace/pwm-scratch/jcw_search_all.json`,
  `~/workspace/pwm-scratch/jcw_roster_pwm.json`.
- **Correction noted:** Gatherer 2's record says the zip has "9 entries";
  the 7z listing's own summary line says "8 files, 3 folders" = 11
  entries total. 11 is correct; the brick records "11 entries (8 files +
  3 folders)".
- **Count note:** Gatherer 1's record claims the unified-brick suite ran
  "81/81 pass". Measured in this lane: 95/95 (after the agreement tests
  were added; 68/68 before them). The 81 figure does not match any version
  of the file measured here; use the measured numbers in § "Tests".

## Landing prep

### Staging dir

`~/workspace/bannon-jcw-show-guest-stars/staging/` — repo-relative paths,
see `staging/MANIFEST.md`:

- `src/data/jcw_show_guest_stars.json` (the unified brick)
- `src/data/jcw_lunacy_show.json` (Gatherer 1 show brick)
- `src/data/referee-resolution.js` (Gatherer 1 resolver brick)
- `src/data/guest_arenas/jcw_guest_arenas.json`
- `src/data/guest_stars/tarzanian_devil_guest.json`
- `shows/jcw_lunacy.showprofile` (repo location TBD — verify against the
  `BANNON_CREATE_SHOW_2K26` parser before export)
- `test-jcw-show-guest-stars.cjs`, `test-jeff-ref-show.cjs`
- `jeff-ref-show.md`, `guest-stars-search.md`

Repo-target note: the source record names the targets as "`tools/bricks-2k26/`
or `src/data/`". `src/data/` is used as primary; if the landing agent finds
the guest-arena registry under `tools/bricks-2k26/`, move the two registry
JSONs there and update the manifest.

### Branch / PR plan (NOT executed — no GitHub write approval in a subagent turn)

- Repo: `mhvnsnt/Bannon`. Branch: `jcw-show-guest-stars`, from `main`.
  PR to `main`. No force push, no direct main push.
- PR contents (text only): the unified brick, the Gatherer 1 show +
  resolver bricks, the two source-record JSONs, `jcw_lunacy.showprofile`,
  both test files, the three records.
- Suggested PR title: `JCW Lunacy show + guest stars: Jeff the Ref, Tarzanian Devil, ShowAssets wiring`
- Suggested PR body: owner approvals 2026-11-22 (Jeff the Ref DECIDED,
  ALL ShowAssets DECIDED, JCW Lunacy its own show DECIDED, KAOS include
  as separate DECIDED, landing authorized); 95/95 + 35/35 + 21/21 tests
  pass; binaries are NOT in this PR (see below).
- Separate, already-merged item: PR #392 (netfed `arena_reskin.ts` mapping)
  lives on `muse/web-upgrade`, needs main sync — that sync is owed
  independently of this PR.

### Text files vs binaries — exact lists

**TEXT — ready to land in the PR:**

- `JCW_SHOW_GUEST_STARS.json` (unified brick)
- `jcw_lunacy.showprofile`
- `jcw_lunacy_show.json` (Gatherer 1 show brick)
- `referee-resolution.js` (Gatherer 1 resolver brick)
- `test-jcw-show-guest-stars.cjs`, `test-jeff-ref-show.cjs`
- `TARZANIAN_DEVIL_GUEST.json` (source record)
- `JCW_GUEST_ARENAS.json` (source record)
- `wiring-landing-prep.md` (this record), `jeff-ref-show.md`,
  `guest-stars-search.md`

**BINARIES — need a git-authed machine / VM / LFS; NOT in this PR:**

- `9501_Faygo_Cola_Can.propmaps` (168 B) — extracted, on disk
- `ICP_Juggalo_Hatchet.propmaps` (168 B) — extracted, on disk
- `Violent J - Fight Club - cut intro.wem` (4,694,950 B) — in the zip, extract with 7z
- Show graphics ×8 slots (intro, transition, Location, Nameplate,
  Universe BG, Matchup, Replay, Results) — inside the .cak
- Intro cut replacing `cav_207.bk2` — inside the .cak, convert bk2 before landing
- Jeff the Ref referee texture — inside the .cak
- JCW arena geometry GLB — does not exist yet
- KAOS arena geometry — does not exist yet (inside the same .cak)
- `T-MAX_ARENAS_JCW_and_KAOS.cak` (2,235,624,485 B) — **NEVER commit raw**
- Source zip (2,154,564,170 B) — **NEVER commit**

**Already in repo (no binary work needed):** Tarzanian Devil attire01 GLB
(`assets/characters/tarzanian_devil/tarzanian_devil_attire01.glb`).

### After merge (not done here)

- Engine append + redeploy + phone census (PR #411 follow-up pattern):
  choosable bricks land as files only, not live, until the append runs.
  Neither arena is live in the playable build until then.
- `.showprofile` schema: verify the 19-field order against the repo parser
  (`BANNON_CREATE_SHOW_2K26`) before export — flagged in the file itself.
- CAK extraction (Windows host + Aurora CAK Foundry + owner 2K26 install)
  for the graphics, bk2 intro, Jeff texture, and real JCW + KAOS geometry.
- `.wem` → Bannon jukebox transcode; propmaps → Bannon weapon wiring.
- Tarzanian follow-ups per the owner directions above: find both attires,
  derive 2K26-style stats, map 2K26 substitute moves for the missing
  signatures, re-capture the Jungle Juice receiver, re-rig to the
  universal 2K26 rig.

## Tests

- `node --check test-jcw-show-guest-stars.cjs` — clean.
- `node test-jcw-show-guest-stars.cjs` — **95 passed, 0 failed.**
- `node test-jeff-ref-show.cjs` — **35 passed, 0 failed** (Gatherer 1).
- `node ../bannon-tarzanian-devil/test-guest.cjs` — **21 passed, 0 failed.**
- `node --check referee-resolution.js` — clean.
- All staged JSONs parse as valid JSON; staging copies verified identical
  to the working files by diff.
- No live build status is claimed: tests are headless data checks only.
  Engine wiring, append, deploy, and phone census are all still owed.

## Blockers

1. **No GitHub write in a subagent turn.** Branch/PR/merge needs the user
   present with write approval. Nothing was pushed. (Owner has authorized
   landing — see top — so no re-review is needed once write approval is
   available.)
2. **CAK extraction is Windows-only.** Graphics, bk2 intro, Jeff texture,
   and real JCW + KAOS geometry are locked inside the FDIR-opaque .cak
   until Aurora CAK Foundry runs on a Windows host with the owner's 2K26
   install; VM needs 13–22 GB free per CAK.
3. **`.showprofile` repo location/schema unverified.** The 19-field order
   must be checked against the repo parser before export.
4. **NETFED not yet selectable.** `netfed.json` + `netfed.showprofile`
   are workspace drafts only (`bannon-gap5/`); PR #392 mapping needs a
   web-upgrade → main sync; catalog-harness verification still pending.

## Remaining owner calls

- **None for the JCW show / Jeff / ShowAssets / KAOS decisions** — all
  DECIDED 2026-11-22 (see top).
- **Tarzanian Devil follow-up tasks** (owner-directed, not calls): find
  both attires in the repo (one red, one green mask); derive 2K26-style
  stats; 2K26 substitute moves for WILD SWANTON + MISDIRECTION RANA
  (capture clips where possible); re-capture JUNGLE_JUICE receiver;
  TZ attacker halves via 2K26 moves or re-cut; re-rig to the universal
  2K26 rig.
- **NetFed weekly** — delegated pick (name/day, empty slot); the pick
  itself is still owed.
- **KAOS build** — decision made; examination + separate-arena build owed.
- **No second JCW guest star** — adding anyone else needs the owner
  naming them or direct outreach; no consent on file for anyone except
  Tarzanian Devil (whose consent question is closed by owner direction).
