# Bannon — JCW Lunacy as its OWN SHOW + guest stars

Coordinator synthesis, 2026-11-22. All three gatherers completed. Workspace-only, nothing landed, nothing live yet.

## Owner-approved (decided 2026-11-22, MEMORY.md lines 48-51 — verified on disk)
- **Jeff the Ref replaces Standard Referee 3 — APPROVED.** Show-scoped to JCW only (see below).
- **Use ALL ShowAssets — APPROVED.** Violent J "Fight Club" cut-intro, Faygo Cola Can + Juggalo Hatchet propmaps, Location / Nameplate / Universe BG / Matchup / Replay / Results graphics, intro/transition. JCW Lunacy gets its own show (MAIN EVENT), not just an arena.
- **JCW Lunacy stays as its own show AND the NETFED rebrand stays.** Original JCW Lunacy arena kept as a guest arena; NETFED ("NetFed — Gone Viral", #2980f0, Warehouse, FourSided 18 ft) is a second, rebranded arena. Rebrand does NOT replace the original.
- **Guest stars from JCW — APPROVED.** Go get JCW people who want to be in the game; find mods of them already available (free only, no buying, no paywall bypass) and wire them in as guest stars like Tarzanian Devil.
- **KAOS arena — owner indifferent, INCLUDE it, ship as a SEPARATE arena.** Content still unexamined. (Reconciled: Gatherer 2 listed KAOS as still open; Gatherer 1 + Gatherer 3 cited the MEMORY.md update, verified on disk — KAOS is decided, include as separate arena.)
- **Tarzanian Devil — TWO attires, Attire 1 red, Attire 2 with a green mask — find both in the repo.** Stats: use what sounds correct for him, 2K26-style, based off his real research — do NOT use raw real-research numbers as-is. Missing moves: use closest WWE 2K26 moves as substitutes where no clip exists; capture/find clips for Wild Swanton + Misdirection Rana where possible. Jungle Juice receiver: re-capture better if possible, using source tape / Facebook / TikTok research via browser. TZ attacker halves: make them work with 2K26 moves if possible, else re-cut. Re-rig Tarzanian to the universal 2K26 rig used for all models so all animations work.
- **Written consent — do NOT ask owner for it.** Owner said Tarzanian wanted to be in the game; use whatever footage owner wants to use. Fact status unchanged: no written consent note is on file for Tarzanian Devil or anyone else — that is a fact, not an assumption, and it is NOT an open owner call.
- **NetFed weekly — owner says pick a name/day, use an empty slot.** Multiple shows can share a day in Universe mode.
- **Landing — owner said start landing ALL of it, merged cleanly, actually in the playable game; as long as it merges cleanly, land it, do not hold it back for owner re-review.** Approval cards come to the user in the main chat instead of dying inside a subagent lane.
- Related owner call, same MEMORY.md update: Locomotive, Gunner, Bill Dozer are bald forever — NEVER-GROWS scalp and beard. Cypher is bald right now in some attires but CAN grow hair and CAN grow a beard.

## Jeff the Ref — wired, show-scoped
- `referee-resolution.js`: `resolveReferee(showId)` returns Jeff only for `jcw_main_event` (canonical show id) and its alias `jcw_lunacy` (arena id). Everything else — `netfed`, `exhibition`, null, unknown — keeps Standard Referee 3. Netfed gets no Jeff (it strips JCW branding). Referee follows the show, not the wrestler — Tarzanian Devil guesting elsewhere does not carry Jeff.
- No Standard Referee 3 definition exists in workspace records — scoped + full search of `bannon-mods/` and `pwm-scratch/` found exactly one mention: the pack's `INSTALLATION INSTRUCTIONS.md` ("texture replacement for Standard Referee 3… select Standard Referee 3 in the referee section"). Its heading says "Bake-over default Ref 44" while the body says "Standard Referee 3" — both recorded verbatim, neither resolved by invention. No referee stats/moves invented.
- Design note: the 2K26 source does it globally — a CAK texture bake-over; Bannon must NOT copy that.
- Jeff texture itself is inside the unextracted 2.24 GB `.cak` — not yet in hand as a file.

## JCW show built
- Show `jcw_main_event`, arena `jcw_lunacy`, JCW LUNACY, MAIN EVENT, announcer DISABLED, SMALL VENUE / NORMAL, logo NONE, menu 12, slot EMPTY. Day/GM/participants/match counts TBD, not invented. Branding: all JCW/Juggalo kept; netfed is a separate rebrand arena/show.
- Zip verified this run: 2,154,564,170 B, sha256 f40bfaaf12606c…53796, re-computed and matching manifest. 11 entries (8 files + 3 folders) — correction to Gatherer 2's "9". Contents: Violent J "Fight Club" cut-intro `.wem` (4,694,950 B), Faygo Cola Can + Juggalo Hatchet `.propmaps` (168 B each, decoded names verified from file bytes), 8 graphics slots (intro/transition/Location/Nameplate/Universe BG/Matchup/Replay/Results), climbable features spec'd from ReadMe (stage, merch table, bar, ladder, minitron — NOT implemented in the stand-in). Roster: Tarzanian Devil (guest record reused, not re-done) + open guest-star slots, no names invented. Geometry STAND-IN ONLY — no JCW GLB; `.cak` unextracted.
- Files in ~/workspace/bannon-jcw-show-guest-stars/: JCW_SHOW_GUEST_STARS.json (unified brick), jcw_lunacy_show.json, referee-resolution.js, jcw_lunacy.showprofile, test-jcw-show-guest-stars.cjs, test-jeff-ref-show.cjs, jeff-ref-show.md, guest-stars-search.md, wiring-landing-prep.md, staging/MANIFEST.md.
- Tests: unified suite 95 passed, 0 failed (Gatherer 1 cross-checked an earlier 68/68 version before agreement tests were added — 95/95 is the current measured version); Jeff/ref show 35/35; source guest tests 21/21. Node --check clean on all JS/CJS files. Headless data checks only — no live build status claimed.
- Stale-test flag: the unified brick still says KAOS is "decision owed" and a test asserts that — now stale after the MEMORY.md KAOS decision; needs a follow-up update (not edited by Gatherer 1, to avoid breaking its passing tests).

## Guest stars found
- **Only one JCW wrestler is found wanting to be in Bannon: Tarzanian Devil — already in the game.** No other JCW wrestler was found expressing any wish to be in Bannon, anywhere searched (PWM, workspace, repo records, public web).
- Tarzanian Devil (JCW roster name Tarzan Duran / Ugh; real name Randall Michael Christie per Wikipedia's JCW personnel list, crawled 2026-11-13 — new evidence; the memory page had his real name as unrecorded). Billed 5'9"/196 lb, debut 2016, lucha-based deathmatch, half mask not facepaint. Already a canon Bannon roster wrestler (`tarzanian_devil`, Agents of Chaos, selectable since 2026-08-01); NOT in Western Heart. In hand: 1 GLB attire (`tarzanian_devil_attire01.glb`, "Attire 2", 9.6 MB, 164k tris); finisher Jungle Juice + signature Tiger Feint Kick wired at score 100. Not in hand: 2nd attire (now known: Attire 1 red, Attire 2 green mask — find both), Wild Swanton + Misdirection Rana clips (names only), TikTok/Facebook videos (none in repo). Consent: NONE on file — flagged, not assumed; owner instruction is do NOT ask owner for it.
- Violent J (Joseph Bruce) — JCW Commissioner, not a guest-star candidate; no want-in evidence. No character mod exists on PWM ("Violent J" = 0 hits). In hand only as audio: Fight Club cut-intro `.wem`.
- Jeff the Ref — in hand only as a Standard Referee 3 texture inside the JCW `.cak`; no separate PWM listing (0 hits).
- All other current JCW roster (30 men + 6 women, Wikipedia list — a roster list DOES exist on the public web, none in workspace/repo): 0 PWM hits each, any game, for Willie Mack, Kongo Kong, 2 Tuff Tony, Caleb Konley, Shane Mercer, Mad Man Pondo, Matt Cross, Big Vito, Mosh Pit Mike, Facade, Krule, CoKane, Dani Mo, Mickie Knuckles, J-Rod, Alice Crowley, Haley J, and the rest. Closest older-game free mods (none downloaded, none 2K26, none consented): Nic Nemeth 2K25 #13229 / 2K24 #12527 / 2K23 #11034; EC3 2K22 5-attire pack #8699 + 2K19 mods; Vampiro 2K25 AAA Superpack 2 #13785. ICP as an act: 2K25 character #13206 (652 dl, free Drive folder) + 2K25 GFX #13255 — both need porting to 2K26. "Shaggy" #1454 (2K19) is unverified as Shaggy 2 Dope — do not count it.
- The only JCW pack: PWM #14415, T-MAX_X-H's JCW Arena (and Weapons), free, 125 dl — file on disk 2,154,564,170 B, sha256 f40bfaaf12606c…53796: `JCW LUNACY_.arenaprofile` (536 B, SMALL VENUE, announcer DISABLED, show MAIN EVENT), `T-MAX_ARENAS_JCW_and_KAOS.cak` (2,235,624,485 B — holds both JCW Lunacy and KAOS arenas; KAOS has no separate PWM listing or profile), Faygo + Hatchet `.propmaps` (168 B each), Violent J Fight Club `.wem`, Jeff the Ref texture, all ShowAssets.
- PWM API note: Gatherer 2's first 403 was its own token-extraction bug (`cut -f4` returned empty; `-f2` is correct) — API is healthy: 9,363 uploads total, 447 WWE 2K26, token taken from the site's own public HTML, never stored in a repo file.

## Landing prep
- Branch/PR plan (not executed): repo mhvnsnt/Bannon, branch `jcw-show-guest-stars` from `main`, PR to `main`. Landing authorized by owner (MEMORY.md): land all of it, merged cleanly, no re-review needed; approval cards come to the user in the main chat.
- Text files ready: brick JSON, showprofile, show/resolver bricks, both test files, both source-record JSONs, three records. Staging dir with repo-relative paths + MANIFEST.md (staging copies verified identical by diff).
- Binaries needing git-authed machine/VM/LFS: 2 propmaps (extracted, on disk), Violent J `.wem` (in zip, extract with 7z), 8 graphics slots + bk2 intro + Jeff texture (inside `.cak` — Aurora CAK Foundry, Windows host + owner 2K26 install), JCW + KAOS geometry GLBs (don't exist yet). `.cak` (2.24 GB) and source zip (2.15 GB) NEVER commit.

## Still blocked, exactly
1. Nothing pushed, merged, or deployed — no GitHub write in a subagent turn; landing lane needs write approval with owner present in main chat (authorization already on file).
2. CAK extraction is Windows-only (graphics, bk2, Jeff texture, geometry locked inside; VM needs 13–22 GB free per CAK).
3. `.showprofile` repo location/schema unverified against `BANNON_CREATE_SHOW_2K26` parser.
4. NETFED not yet selectable; PR #392 needs web-upgrade → main sync.
5. Append + redeploy + phone census is the PR #411 follow-up — choosable bricks and brawl arenas are merged as files only, not live in the engine.

## Remaining tasks (not owner calls — work to do)
- Find both Tarzanian attires (Attire 1 red, Attire 2 green mask); derive 2K26-style stats from research; use closest 2K26 substitutes for missing moves; capture/find Wild Swanton + Misdirection Rana clips where possible; re-capture Jungle Juice receiver (18/66) via source tape / Facebook / TikTok research via browser; TZ attacker halves via 2K26 moves or re-cut; re-rig Tarzanian to the universal 2K26 rig.
- KAOS: build as separate arena (content still unexamined); update the unified brick's stale "decision owed" KAOS test.
- NetFed weekly: pick a name/day, use an empty slot (owner-delegated).
- No second JCW guest star exists — adding anyone else needs owner naming or direct outreach.
- `.wem` → jukebox transcode and propmap → weapon wiring owed.
