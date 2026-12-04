# Jeff the Ref + JCW Lunacy show build — Gatherer 1

Owner-approved 2026-11-22, recorded here as **DECIDED/APPROVED, not open calls**:
1. **Jeff the Ref replacing Standard Referee 3 — DECIDED/APPROVED.**
2. **Using ALL ShowAssets — DECIDED/APPROVED** (Violent J "Fight Club" cut-intro, Faygo Cola Can + Juggalo Hatchet props, Location / Nameplate / Universe Mode Background / Matchup / Replay / Results graphics, JCW Lunacy as its own show).
3. **JCW Lunacy as its own show (MAIN EVENT) — DECIDED/APPROVED**, separate from the NETFED rebrand.

## 1. What the source actually says about the referee

There is **no Standard Referee 3 definition** anywhere in the workspace records searched — no stats, no model, no texture path. A scoped search of `bannon-created-arenas-shows/`, `bannon-gap5/`, `bannon-2k26-show-universe-island.md` and the Tarzanian Devil records found zero referee hits, and a full search of `bannon-mods/` + `pwm-scratch/` for "Standard Referee" returned exactly one file: the pack's own `INSTALLATION INSTRUCTIONS.md`. That is the sole record, quoted verbatim:

> "The included CAK also contains a Referee texture replacement for 'Standard Referee 3' to change him to JCW Referee 'Jeff the Ref.' Make sure for Create-a-Show to select 'Standard Referee 3' in the referee section when creating the JCW LUNACY show."

Two things to note, neither resolved by inventing anything:
- The section heading says **"Bake-over default Ref 44"** while the body says **"Standard Referee 3"**. Both are recorded in the brick (`jcw_lunacy_show.json`, `referee.sourceDiscrepancy`); the Bannon base id is `standard_referee_3` per the body text and the owner's instruction.
- In 2K26 the mechanism is a **global texture bake-over inside the CAK** — it replaces Standard Referee 3 everywhere. Bannon must NOT copy that.

No referee stats, moves, or model are invented here. Jeff the Ref is a referee skin/identity only.

## 2. Jeff scope: show-scoped, by design

| Show | Referee |
|---|---|
| JCW Lunacy (`jcw_main_event`, arena `jcw_lunacy`) | **Jeff the Ref** (`jeff_the_ref`, base `standard_referee_3`) |
| NETFED rebrand (`netfed`) | Standard Referee 3 — Jeff does NOT carry over (NETFED strips JCW branding; Jeff is JCW branding) |
| Every other show / exhibition / null / unknown | Standard Referee 3, unchanged |

Rules enforced by `referee-resolution.js` (`resolveReferee(showId)`):
- `resolveReferee('jcw_main_event')` → Jeff (canonical show id, per the unified brick).
- `resolveReferee('jcw_lunacy')` → Jeff — arena-id alias for the same show, because picker data keys shows by arena id (`creator_picker_data.json` used arenaId `profile_None` for it).
- Anything else → `standard_referee_3`. The base asset is never modified; there is no global texture replacement and no CAK bake-over in Bannon.
- Referee follows the **show, not the wrestler**: Tarzanian Devil guesting in `netfed` / `exhibition` does NOT carry Jeff with him.

## 3. The show

- **Show id** `jcw_main_event`, **arena id** `jcw_lunacy`, display **JCW LUNACY**, show **MAIN EVENT**, announcer **DISABLED**, template **SMALL VENUE**, venue **NORMAL**, logo **NONE**, menu image **12**, era **NONE**, slot **EMPTY/unslotted**.
- Source profile, read this turn: `JCW LUNACY_.arenaprofile`, 536 B — `ProfileStart,,SMALL VENUE,JCW LUNACY,…,12,DISABLED,…,NONE,MAIN EVENT,NORMAL,NONE,…`.
- Real venue model: Harpos Concert Theater, Detroit, Michigan — a retexture of the in-game Los Angeles Wrestling `LA_Hall` arena.
- **Day / GM / participants / match counts: TBD, not invented.** JCW is a real-world indie (Juggalo Championship Wrestling), not a Bannon book promotion, so no book weekly exists.
- **Branding: keep ALL JCW / Juggalo branding as-is.** The stripping happens only in the separate `netfed` rebrand arena/show.
- **Roster:** Tarzanian Devil (canon roster, Agents of Chaos; guest record `../bannon-tarzanian-devil/TARZANIAN_DEVIL_GUEST.json`; home promotion JCW, home arena `jcw_lunacy`; may also appear in `netfed`, `exhibition`, story-mode guest spot; **NOT** a NETFED roster member) + open guest-star slots, TBD — no names invented. His moveset is NOT re-done here: finisher JUNGLE JUICE and signature TIGER FEINT KICK (both score 100, clips in hand); WILD SWANTON + MISDIRECTION RANA still missing (null clips, not invented).
- **Geometry: STAND-IN ONLY.** No JCW GLB in hand. The 2.24 GB `.cak` is FDIR-opaque on Linux; extraction needs Aurora CAK Foundry on a Windows host with the owner's 2K26 install (Oodle) + VM disk relief. Do NOT commit the raw `.cak`. Propset `propsets/jcw_lunacy.propset.json` (128 points, 0–19 Bannon generic defaults) does NOT contain the two JCW propmaps.

## 4. Show contents — all verified against the zip on disk

Zip: `bannon-mods/mega-batch-2026-11-22/T-MAX_X-H - JCW_Lunacy_2K26_arena_ShowAssets_and_weapons.zip`, **2,154,564,170 B**, sha256 `f40bfaaf12606c62febd0d775b48154f7bffe1563e415d2cb0f4de5c09253796` — **re-computed this turn, matches the prior record**. 11 entries, 2,240,327,780 B uncompressed.

| Item | Size | Status in Bannon |
|---|---|---|
| `Violent J - Fight Club - cut intro.wem` | 4,694,950 B | Source file only — `.wem` is a 2K format; Bannon jukebox transcode + `BANNON_JUKEBOX` entry owed |
| `9501_Faygo_Cola_Can.propmaps` | 168 B | Propmap extracted to disk (`pwm-scratch/inventory/extracted2/…`); Bannon weapon wiring owed. 2K26 Beer Can retextured |
| `ICP_Juggalo_Hatchet.propmaps` | 168 B | Same. Free CGTrader model + bloodstains |
| Show graphics: Location, Nameplate, Universe BG, Matchup, Replay, Results + intro/transition | sizes TBD (inside `.cak`) | Approved for use; extraction from the `.cak` owed, not claimed done. Intro replaces `cav_207.bk2` inside the CAK |
| `T-MAX_ARENAS_JCW_and_KAOS.cak` | 2,235,624,485 B | Contains a second arena, **KAOS — owner 2026-11-22: indifferent, INCLUDE it, do not drop it, ship as a SEPARATE arena** (decision made; content still unexamined, separate-arena build owed). NOT covered by the JCW ShowAssets approval |
| ReadMe / Install instructions / Note for modders | 3,604 / 2,717 / 1,152 B | Read this turn; facts above come from them |

Arena features from the ReadMe (custom Havok in the CAK — **spec'd, NOT implemented** in the procedural stand-in): climbable stage, merch table, elevated hardcam-side floor, bar area, ladder to a second floor, climbable minitron entrance, rebuilt exterior Stadium area from primitive shapes; best in single-player NoDQ matches with third-person camera.

## 5. Files built (this directory, `~/workspace/bannon-jcw-show-guest-stars/`)

- `jeff-ref-show.md` — this record.
- `jcw_lunacy_show.json` — show definition brick (show, referee, theme, props, graphics, roster, arenas separation, gaps).
- `referee-resolution.js` — show-scoped referee resolver brick (`resolveReferee` / `isJeffShow`).
- `test-jeff-ref-show.cjs` — headless tests for this brick + agreement checks against the unified brick.
- `jcw_lunacy.showprofile` — **already existed** (parallel lane's unified brick); left untouched, not duplicated. It carries `refereeOverride=Jeff the Ref (replaces Standard Referee 3, show-scoped to this show only)` and both approval lines. Note: it adds `show=MAIN EVENT` / `announcer` / `refereeOverride` fields beyond the 19-field `.showprofile` format used by `netfed`/`monday_night_iron` — schema verification against the repo parser (`BANNON_CREATE_SHOW_2K26`) is still owed before export, as its own comment says. My brick deliberately does NOT add a second `.showprofile`.

A parallel lane built the unified brick `JCW_SHOW_GUEST_STARS.json` + `test-jcw-show-guest-stars.cjs` in this same directory while this lane ran. This brick is aligned with it (same show id `jcw_main_event`, same arena id `jcw_lunacy`, same show-scoped referee, same DECIDED approvals) and my tests cross-check that agreement. No files of theirs were edited.

## 6. Tests

- `node --check referee-resolution.js` — pass.
- `node test-jeff-ref-show.cjs` — **35/35 pass** (show identity, zip bytes + re-computed sha256, Jeff scope incl. netfed/exhibition/null → standard, no invented referee stats, all ShowAssets sizes, guest-star + netfed separation, KAOS still open, agreement with the unified brick).
- `node test-jcw-show-guest-stars.cjs` (parallel lane's unified-brick tests) — **68/68 pass**, re-run to confirm nothing here broke it.
- `node ../bannon-tarzanian-devil/test-guest.cjs` — **21/21 pass** (source guest record untouched).

## 7. Blockers / still owed (not blockers for this record)

1. **Nothing is landed or live.** Workspace-ready only — no branch/PR/merge, no engine append, no deploy. Needs a GitHub write approval with the user present.
2. **Real JCW geometry + ShowAssets graphics + Jeff texture + intro `.bk2`** all live inside the 2.24 GB `.cak`, unextracted (Aurora CAK Foundry, Windows host + owner's 2K26 install, VM disk relief 13–22 GB free per CAK).
3. **`.wem` → Bannon jukebox transcode** owed; **propmaps → Bannon weapon wiring** owed; **climbable Havok features** owed with geometry.
4. **KAOS**: decision MADE (owner 2026-11-22, via MEMORY.md: indifferent — include, ship as separate arena); content examination + separate-arena build still owed. Note: the parallel lane's unified brick `JCW_SHOW_GUEST_STARS.json` still records KAOS as "UNEXAMINED — owner decision owed" and its test asserts that — it is now stale on the decision and needs a follow-up update (not edited here, to avoid breaking its passing tests).
5. **NetFed weekly name/day, GM, participants, match table, divisions, power rankings** — no book weekly exists; `.showprofile` schema check against the repo parser still owed (see §5).
6. Tarzanian Devil gaps carried over from his guest record: second attire, final stats, WILD SWANTON + MISDIRECTION RANA clips, JUNGLE_JUICE__RECV low coverage, TZ_SCOOP_SLAM / TZ_TILT_WHIRL_SLAM attacker halves, TikTok/Facebook URLs, written consent note. **UPDATE from owner 2026-11-22 (MEMORY.md, landed while this lane ran): he has TWO attires, Attire 1 (red) and Attire 2 (green mask) — find both in the repo; stats use 2K26-style numbers based off his real research (not raw research numbers as-is); missing moves use closest WWE 2K26 moves as substitutes where no clip exists, capture/find clips for Wild Swanton + Misdirection Rana where possible; Jungle Juice receiver re-capture if possible; TZ attacker halves make work with 2K26 moves if possible else re-cut; written consent: do NOT ask owner for it — Tarzanian wanted to be in the game. The guest-record files themselves are another lane's — flagged here, not rewritten.** Also: NetFed weekly name/day — owner says pick a name/day, use an empty slot (multiple shows can share a day in Universe mode); and JCW guest stars who want in — get them via free mods already available (open follow-up, no names invented here).
