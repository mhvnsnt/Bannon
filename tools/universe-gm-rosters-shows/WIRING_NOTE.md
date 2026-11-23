# Lane 2 — Bannon Universe / GM / Rosters wiring note

- Date: 2026-11-22. Lane: 2 (Show/Universe/GM wiring bricks, Bannon-first).
- Status: **DRAFT — workspace bricks only. Not merged, not appended to `BANNON_v150.html`, not proven on the hosted build.** No repo branch, no PR, no force-push, nothing deleted.
- Rule followed throughout: **Bannon stuff at the forefront, WWE logos/files/code kept as extra options, NEVER deleted.** Every brick and the registry carry `bannonFirst: true, wweExtras: true`, and `listShows()` returns Bannon shows first with WWE extras last.
- Refusing, never inventing: sims without a roster, budgets with no values, rivalries with unknown actions, roster assignments with no book authority, and drafts past 8 all return `{ok:false, reason}` instead of fake data.

## Lane 1 correction — applied after the first pass (rosters-from-books.md landed 00:15, during this lane)

Lane 1's TXT grep (17 TXTs / 41,404 lines, every fact cited file + line) corrected this lane's first pass in four material ways, and the registry + bricks + tests were re-built to it (`apply_lane1.py`, re-runnable):

1. **9 weekly shows, not 7.** UNLOCKED (Bk4, The Core, Wednesday premiere) and CIPHER (Bk4, JPCW, Fridays) join the 7 Book-5 shows. Full book names are used ("FRIDAY NIGHT: JPCW SHOGUNATE", "SUNDAY NIGHT: CORE UNLOCKED (PIRATE FEED)"); the 7-show list's short forms are kept in `shortName`.
2. **Only TWO people are ever called GM in all 17 TXTs: Cody "Corduroy Kid" Callahan (UNLOCKED/Core) and Hall Nighter (Island booking, no weekly show).** The first pass's "10 GM candidates" (brand owners as GMs) was WRONG and is removed. The five Book-5 Act I shows have Managers (Show Runners) + Executive Liaisons — a different job; the bricks now refuse any Manager = GM mapping, and `pickGM` refuses moving Cody to another show or using Hall Nighter as a weekly GM.
3. **Partial, era-pinned rosters exist for 9 of 18 brands** (0 fully named); 7 brands have zero book presence (Sandlot/NetFed: zero hits of any kind). 86 book-named people (56 + 30 new from Lane 1). A Universe roster must pick an era snapshot (Bk3 / Bk4 / Bk5-Act-I / Bk5-post-Crash / Bk5-pt2).
4. **12 championships are named in the books** (AWE 2, JPCW 7, Unified, Pure, Bannon's Crown) + Level 99 title (unnamed) + Mayan Belt (explicitly not a title). Book 7 EXISTS (259 lines, The God Within Act 3.5) but names no shows/GMs/rosters/champions.

## Files built (all in `~/workspace/bannon-universe-gm-rosters-shows/`)

| File | What it is |
|---|---|
| `BANNON_SHOWS_WIRING.json` (68 KB) | Valid JSON registry — single source of truth. 9 weeklies, 10 TBD slots, 21 book event shows, 18 brands, 2 confirmed GMs, 7 managers, 86 book-named people, 12 named championships, MyGM 30 tables, UNI_Action registry, WWE extras, 21 gaps. |
| `BANNON_UNIVERSE.html` (78 KB) | `window.BANNON_UNIVERSE` — weekly shows, 19-field show profiles, Universe booking (bookMatch, rivalries via UNI_Action, draft max 8, simShow refuses while roster is TBD), renders a table into `#bannon-universe` when a DOM exists. |
| `BANNON_GM_MODE.html` (78 KB) | `window.BANNON_GM_MODE` — GM mode on the MyGM 30-table structure, 50-week season, confirmed GMs + managers, budget (refuses), draft, startSeason (refuses with blockers), renders into `#bannon-gm-mode`. |
| `BANNON_ROSTERS.html` (74 KB) | `window.BANNON_ROSTERS` — roster data model per brand/show, 86 book-named people, era-pinned partial rosters, `assignPerson` refuses (no book authority for a single-show assignment without an era snapshot), renders into `#bannon-rosters`. |
| `build_bricks.py` | Generator — rebuilds all three HTML bricks from the JSON registry. Re-run after any registry edit so bricks can't drift. |
| `apply_lane1.py` | Patch script that applied Lane 1's findings to the registry (idempotent; safe to re-run). |
| `test_bricks.cjs` | Headless tests. Run: `node test_bricks.cjs`. |
| `WIRING_NOTE.md` | This file. |

Lane 3's files in the same directory (`build_show_images.py`, `images/`, `verify.py`, `verify2.py`) are **not** this lane's — untouched.

## Test results

- `node test_bricks.cjs`: **50 passed, 0 failed.**
- `node --check` on each brick's extracted `<script>`: clean for all three (the harness also runs this per brick).
- Verified behaviours: Bannon-first ordering (9 weeklies, then 21 events, then 5 WWE-extra rows); 19-field show profiles; rivalry accepts the 5 named UNI_Actions and refuses anything else citing the 162 unnamed; draft allows exactly 8 then refuses the 9th; sim refuses while roster is TBD; GM budget refuses and stays null; season refuses with a blocker list; `pickGM` assigns Cody only to UNLOCKED and refuses Hall Nighter as a weekly GM; roster assignment refuses; registry counts cross-checked against the bricks.

## How many shows wired

- **9 weekly shows wired with full details** (name, day, brand, arena, slogan/colours where the books give them, GM/Manager per the books): UNLOCKED (Bk4, The Core, Wednesday premiere, GM Cody Callahan — the only weekly with a named GM), CIPHER (Bk4, JPCW, Fridays, owner Kenji Saito, GM GAP), MONDAY NIGHT: THE NWC (New World Covenant), WEDNESDAY NIGHT: THE SLAUGHTERHOUSE, FRIDAY NIGHT: JPCW SHOGUNATE, SATURDAY NIGHT: LEVEL 99 (THE PEAKS), SUNDAY NIGHT: CORE UNLOCKED (PIRATE FEED), MONDAY NIGHT IRON, WEDNESDAY NIGHT VOGUE. The two Mondays + two Wednesdays are Act I vs post-Crash lineups (Iron replaces NWC's Monday slot, Vogue replaces Slaughterhouse's Wednesday slot).
- **10 brand slots TBD** under the repo mapping (9 if BANNON takes UNLOCKED — owner call, §5.2): AWE, BANNON, LUCHA, RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING. AWE has a weekly broadcast with NO name (Bk2:283). RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING have zero book presence at all.
- **21 book event shows named** (Books 1–6, from `bannon-story-mode.md`): Life in Limbo, Purity of Pain, AWE WHC Triple Threat, Ascension Tournament, Crane match, Tower of Babel, TLC Scaffold, Corporate Elite Six-Man, Tag Match of Isolation, Archives Annihilation, Final Test of Loyalty, Architect vs. Nihilist, Labyrinth gatekeepers, War Games Turmoil (50-person), THE CRASH, King of the Pit, Battle of the Banyan, Last Bell & Kayfabe Protocol, Temple tag, Banyan Ring main event, Elias Brothers chokeslams. All carry their TBD/rules gaps, not invented rules.
- **40 show entries total** in the registry. WWE extras: 29 decoded 2K26 Universe shows, only **4 names in hand** (Custom PLE, NXT New Year's Evil, SNME 38, Royal Rumble); the other 25 names live in `assets/modes/wwe2k26-universe-data.json` in the repo — read them from there, do not guess. Weekly templates RAW / SmackDown / NXT / WCW Nitro / ECW / Custom kept as extras.

## GMs / rosters wired vs TBD

- **GMs: 2 confirmed, 0 candidates, 8 of 9 weeklies still need one.** Confirmed (the only two people ever called GM in all 17 TXTs): Cody "Corduroy Kid" Callahan (UNLOCKED / The Core, Bk4; underground sector, Bk5; still GM in Bk6) and Hall Nighter (Island booking, Bk5-pt2 — no weekly show). The 7 Book-5 shows have Managers + Executive Liaisons, not GMs: The Vandal / Kray-Z (NWC), Stick-Up / Ronye (Slaughterhouse), Masato Iida / Combs & Saito (JPCW Shogunate), Shinobi / Kennedy (Level 99), Maime / Cody (Core Unlocked), Kennedy (Iron, host), Jean + Pablo (Vogue, hosts). Kennedy offered to be GM and was refused on the spot (Bk4-pt2:1692); Book 1's AWE GM is never named. TBD brands (no head named): RISING, IRONDOJO, OCTAGON, MAPLE, SANDLOT, LEGACY, NETFED, PROVING.
- **Rosters: 0 fully wired, 9 partial (era-pinned), 1 groups-only, 7 zero-presence.** Partial member counts: AWE 13 (Bk3 audit), JPCW 16 (Bk3 audit), NWC 10 (Act I + Pt 2), STICKUP 5, BUC 4, LUCHA 7, IRONDOJO 7 (Ch.45), HOLLYWOOD 5 (Ch.46), PIT 3. BANNON (UNLOCKED): 0 members — roster never enumerated; support staff only (Tyneshia Hall, Cain Elias). SHINOBI: groups only ("Buffed" Elite, Superstars). Zero presence: RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING. 86 book-named people in the registry; every one has `rosterAssignment: "TBD"` as a single-show assignment — multi-roster people are era moves (Finxsse, Chainmail, Machine Tiger, etc.), and a Universe roster must pick an era snapshot (Bk3 / Bk4 / Bk5-Act-I / Bk5-post-Crash / Bk5-pt2).
- **Championships: 12 named in the books.** AWE World Heavyweight (Bannon → Zenith → Cain Elias/The Executioner → Bannon, TLC Scaffold) + AWE Tag (Marquis + The Guardian/Solari — one person or two is an open flag); JPCW 7 (World Cain Elias, IC Great White North, Openweight Iida → Machine Tiger Ch.4, TV Captain Unity, Cruiserweight Arashi → Finn Mac Ch.4, Tag Shaolin Shadow & Ghost of Lahore, Women's Astrid); Unified Title (Emperor Saito, Bk5); Pure Championship (Iida vs Silver Blade); Bannon's Crown. Level 99 title is unnamed (Shinobi); Mayan Title Belt is explicitly NOT a title (it's a Key); Pure Wrestling Cup is a trophy, unconfirmed. No titles named for NWC, Slaughterhouse, Core, Iron, Vogue/Gallery, Hollywood, Lucha (defended), or the 7 zero-presence brands. No MITB/divisions/power rankings in the books.
- **MyGM structure:** 30 tables, **20 named** (Brands, Booking, Dramas, PowerCards, Perks, SuperstarPerkLibrary, ShakeUps, Scouting, Trades, HallOfFame, Logistics, Managers, CommissionerGoalData, DCGs, stars, AI, AIModelData, BeltsData, Params, RootTable), **10 unnamed/TBD**. Season: 50 weeks. Stars: 479 decoded, 63 star phrases, **0 star names in hand**. Power Cards: toggleable, 0 wired. Dramas table (358 KB) inventoried, values not decoded in hand. Budget: null — refused, never invented.
- **UNI_Action:** 167 total, **5 names in hand** (Disrespect, Ambush, Attack, Brawl, Reversal), **162 TBD**.
- **Teams/stables:** 40 decoded (Tier 0), **0 names in hand** — structure only.
- **Championships:** up to 8 titles + 2 MITB briefcases per show (structure only — no titles named in hand).

## What is blocked and why

1. **Rosters (the big one): 0 fully named.** Lane 1 gave era-pinned partials for 9 brands, but no brand has a complete weekly-show participant list. A Universe roster must pick an era snapshot first (Bk3 / Bk4 / Bk5-Act-I / Bk5-post-Crash / Bk5-pt2); `simShow` and `startSeason` refuse until rosters exist.
2. **GM confirmations: 8 of 9 weeklies still need one** — only UNLOCKED has a named GM (Cody). Managers/Show Runners are not GMs and must not be mapped as such.
3. **Weekly show names for 10 brands under the repo mapping (9 if BANNON takes UNLOCKED)** — owner call on the BUC-vs-BANNON Sunday mapping (§5.2). AWE's weekly is unnamed in the books.
4. **162 UNI_Action names, 25 Universe show names, 10 MyGM table names, 40 team names, 479 star names** — all decoded and sitting in repo JSONs (`assets/modes/wwe2k26-universe-data.json`, `assets/modes/wwe2k26-modes-registry.json`, `assets/modes/wwe2k26-mygm-stars.json`, `assets/creation/wwe2k26-tier0-teams.json`). This lane did not re-read those JSONs (no repo checkout in this workspace); read the names from there, do not guess them.
5. **Tier 0 wiring gap (repo-wide):** `BANNON_2K26_TIER0` is in NONE of the three append scripts and Tier 0 JSON dirs are in neither deploy list — running the append as written still would not append TIER0. See `bannon-missing-tier0-sdb.md` §4/§6. Fix the append list first, then append, then deploy.
6. **Merge gap (repo-wide):** nothing from the 2K26 pull is merged into `muse/web-upgrade`; PRs #169/#170/#174/#178/#188/#196/#186 open at last check. These bricks are workspace drafts, not PRs.
7. **Live play is 1v1 only** — multi-man chapters (Triple Threat, War Games, gauntlets) are sim-first until the live multi-man engine lands.
8. **Two show creators unmerged** — React `ShowCreator.tsx` (6 sections) vs in-engine `BANNON_CREATE_SHOW_2K26` (9 sections). The 19-field `.showprofile` schema order is still unverified against the repo parser.
9. **Owner questions from Story Mode** (rules for Life in Limbo / Tag Match of Isolation; Zero Point's death; 4-vs-7 gatekeepers; Tower identity; War Games split/win condition) — flagged in the registry, not answered here.
10. **The 6 canon companies' names/palettes** still pending — no show can be branded for them. Book 7 exists (259 lines) but names nothing show/GM/roster/champion-related.
11. **Deploy rule for the repo PR:** new brick/JSON paths go in BOTH `build_deploy_tree.py` (WHOLE_DIRS / literal-path scan) and `scripts/bundle_apk_assets.cjs` in the same PR, or they 404 on phone/APK. Suggested paths are in the registry's `deploy` block.

## Sources read first

`bannon-2k26-show-universe-island.md`, `bannon-missing-tier0-sdb.md`, `bannon-gap5-rebrands.md`, `bannon-story-mode.md`, `bannon-ottr-promotions-arenas.md`, `bannon-created-arenas-shows-wiring.md`, plus `~/MEMORY.md` Bannon notes (injected context), and `rosters-from-books.md` (Lane 1 TXT grep, landed during this lane — applied via `apply_lane1.py`). No 2K values were taken from anywhere else; anything not in those sources is marked TBD.
