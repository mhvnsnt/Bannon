# File Hunt Log — Ultra Violence Pro Wrestling (UVPW) & Neckbreaker: Visceral Pro Wrestling

**Hunt date:** 2026-11-19 (all times EST unless noted)
**Agent:** file-hunt subagent (uvpw-reverse-engineering lane)
**Baseline:** `~/workspace/research_notes/neckbreaker-ultraviolence-deep-dive-20261119-1609/report.md` (read first, 2026-11-19)

---

## VERDICT

**No files exist anywhere public for either game.** No build, demo, alpha, beta, asset pack, source code, or leaked file for Ultra Violence Pro Wrestling or Neckbreaker: Visceral Pro Wrestling was found on any source checked — 30+ distinct sources across archives, store pages, code hosts, file-sharing/torrent indexes, modding communities, asset stores, supporter platforms, video descriptions, and lost-media trackers. Everything public for both games is still only pre-alpha **video footage** plus design descriptions.

The only known path to either game's files remains the creator handing over a private build. Mars has contacted both creators (Gackdaw, Steve Masson); **no files have been delivered yet**.

**Files downloaded:** none. `files/` is empty; `MANIFEST.md` records that explicitly.

**Do not confuse** Ultra Violence Pro Wrestling (Gackdaw, cancelled) with **Ultra Pro Wrestling** (Sam Vallely / Hyperfocus Games) — a different game with a Kickstarter, Patreon, and its own builds/footage. Several searches returned Ultra Pro Wrestling results; none of them are UVPW.

---

## Sources checked

### 1. archive.org (Internet Archive) — NOTHING
- **Method:** archive.org advancedsearch API, 5 queries, 2026-11-19 ~15:55 EST.
- Queries: `Ultra Violence Pro Wrestling` (12 hits — all unrelated: VOA radio broadcasts, Dark Side of the Ring S3, a unicode-spam text), `UltraViolence Pro Wrestling` (3 hits — deathmatch wrestling DVDs, unrelated), `Neckbreaker Visceral Pro Wrestling` (**0 hits**), `UVWPRO` (**0 hits**), `Gackdaw` (**0 hits**).
- No game, software, or text item for either game exists on archive.org.

### 2. Wayback Machine (web.archive.org) — NOTHING
- **Method:** CDX API, 2026-11-19 ~15:55–16:00 EST.
- `itch.io/*ultraviolence*` → `[]` (no captures). `itch.io/*neckbreaker*` → `[]`.
- `gamejolt.com/games/*ultraviolence*` and `gamejolt.com/games/*neckbreaker*` → empty responses (no captures).
- `x.com/UVWPRO` → exactly **1 snapshot** (2024-09-18, 4,231 bytes — a shell page). The snapshot itself could not be read: the text fetcher returned HTTP 403 (access denied) on 2026-11-19. A 4 KB X profile shell would not contain post content or download links in any case.
- `twitter.com/UVWPRO` → 1 snapshot (2024-12-20), a 301 redirect only.
- **Conclusion:** no deleted itch.io/Game Jolt page for either game was ever archived; no archived page linking a download was found.

### 3. Steam / SteamDB — Neckbreaker re-check: STILL NO BUILD
- **SteamDB depots page** — https://steamdb.info/app/3083730/depots/ — read 2026-11-19 20:53 UTC. **Still redirects to the main app page; no Depots tab exists; no depots listed.** Unchanged since the Nov 19 deep dive.
- **SteamDB history** — https://steamdb.info/app/3083730/history/ — read 2026-11-19 20:54 UTC. `last_modified` still **16 July 2024 08:26:11 UTC**; ReleaseState still `prerelease`; store release date still "To be announced". (The history *list* itself is JS-rendered and could not be read via text fetch, but the app record's unchanged last-modified timestamp plus the depots redirect confirm no build upload.)
- **Steam appdetails API** — `store.steampowered.com/api/appdetails?appids=3083730` — 2026-11-19: `coming_soon: true`, `date: "To be announced"`, `is_free: false`.
- **Steam Community discussions** — https://steamcommunity.com/app/3083730/discussions/ — read 2026-11-19 20:53 UTC. Still 18 active topics; most recent "Any updates?" (Oct 12, 2026). No developer replies visible. The "Future demo" thread (Nov 13, 2025, by williamsmaurice1998) is fans asking, not an announcement.
- **UVPW:** no Steam page exists (no app). Confirmed again by search — only Neckbreaker appears on Steam.
- **Conclusion:** no Neckbreaker build has been uploaded to Steam since Nov 19, 2026 (or ever). No UVPW Steam presence at all.

### 4. itch.io — NO PAGES
- Web search `site:itch.io "Ultra Violence" wrestling Gackdaw` (2026-11-19): results are Doom mods using "Ultra-Violence" as a difficulty name and unrelated games. No UVPW page.
- Web search `site:itch.io Neckbreaker wrestling game` (2026-11-19): the only "NeckBreaker" on itch.io is a **different game** — a Punch-Out-style jam game by UltNuggat for Micro Jam 047 (hippo boxing, https://itch.io/jam/micro-jam-047/rate/3968607). Not Masson's game. No Neckbreaker: Visceral Pro Wrestling page.
- Wayback CDX confirms no itch.io page for either game was ever archived (see §2).

### 5. Game Jolt — NO PAGES
- Web search `site:gamejolt.com "Ultra Violence" wrestling OR Neckbreaker game` (2026-11-19): only "GHOUL FRIGHT" (a horror FPS that uses "ULTRA VIOLENCE" as a feature heading) and Geometry Dash community posts about a level named "ultra violence". No UVPW or Neckbreaker page.
- Wayback CDX confirms no Game Jolt page for either game was ever archived (see §2).

### 6. GitHub — NOTHING
- **GitHub API** (api.github.com, unauthenticated search, 2026-11-19 ~16:00 EST):
  - Repo search: `Gackdaw` → 0, `UVWPRO` → 0, `StevoMasson` → 0, `Neckbreaker Visceral` → 0, `UltraViolence Wrestling` → 0.
  - User search: `Gackdaw` → 0 users, `StevoMasson` → 0 users.
- Web search `site:github.com Gackdaw OR UVWPRO OR "Ultra Violence" wrestling game` → **no results**.
- Neither developer has a discoverable GitHub account, and no fan mirror/repo exists.

### 7. GitLab — INCONCLUSIVE (API error), no web evidence
- GitLab API project search for `Gackdaw`, `UVWPRO`, `Neckbreaker` returned `{"message":"500 Internal Server Error"}` for all three queries (2026-11-19). Could not verify via API. No GitLab result appeared in any web search for either game. Treat as: no evidence of GitLab presence; API check failed, not a clean negative.

### 8. Torrent / repack / file-sharing indexes — NOTHING
- Web search `"Ultra Violence Pro Wrestling" torrent OR repack OR "mega.nz" OR "drive.google" OR download` (2026-11-19): results are unrelated wrestling DVDs on archive.org, Usenet NZB listings for wrestling TV shows, and an Ultra Pro Wrestling (different game) Patreon ad. **No torrent, repack, Mega, or Drive link for UVPW.**
- Web search `"Neckbreaker" "Visceral Pro Wrestling" torrent OR repack OR crack OR "mega.nz" download` (2026-11-19): Steam page (TBA), Facebook reaction posts, unrelated archive.org wrestling-show collections, NZB listings, one unrelated RepackLab page (Broken Provinces). **No torrent, repack, crack, Mega, or Drive link for Neckbreaker.**
- No repack site (RepackLab, FitGirl-style indexes surfaced via search) lists either game.

### 9. Modding communities — NOTHING
- **GameBanana / Nexus Mods:** web search `site:gamebanana.com OR site:nexusmods.com "Neckbreaker" OR "Ultra Violence" wrestling` → **no results**.
- **bethebooker.net:** UVPW thread not locatable (same as deep dive — board search non-functional for guests; global search behind reCAPTCHA). Only evidence remains the second-hand content-farm scrape (thingloita.weebly.com) quoting "Be the Booker will keep fans updated on Ultra Violence info as more is known" — no files, no download. Neckbreaker thread (thread/2779) is the release-date placeholder thread, no files.
- **SmackTalks community / 2K modding:** no UVPW/Neckbreaker files surfaced in any search. SmackTalks' coverage is the May 10, 2026 cancellation video only (see §11).
- **Discord (public servers only; none joined):** web search for UVPW/Neckbreaker Discord servers / Disboard returned only general wrestling Discords (ROPE BREAK/TRNBCKL.net, Voices of Wrestling, Wrestling Soup, PWI) and the SmackTalks video. **No UVPW- or Neckbreaker-specific Discord server exists in public listings.** (Ultra Pro Wrestling — the different game — has a public Discord; not relevant.)

### 10. Asset stores — NOTHING
- Web search `Gackdaw Unity Asset Store OR Fab marketplace OR ArtStation assets wrestling` (2026-11-19): only generic wrestling-asset packs by other publishers (e.g. "Ultimate Wrestling Arena Stadium" by Enviable Game Studios, $19.99) and general asset-sourcing guides. No asset by Gackdaw or Masson.
- Web search `site:assetstore.unity.com OR site:fab.com Gackdaw OR StevoMasson OR "Ultra Violence" wrestling` → **no results**.
- Neither developer sells or shares game assets on Unity Asset Store, Fab (Unreal Marketplace), or ArtStation Marketplace.

### 11. Patreon / Ko-fi / SubscribeStar — NOTHING
- Web search `Gackdaw patreon ko-fi "Ultra Violence" wrestling game` (2026-11-19): only Fightful (repeating Gackdaw's 2020 statement that he doesn't want crowdfunding) and CRITICAL! podcast pages. **No Patreon/Ko-fi/SubscribeStar for Gackdaw or UVPW.**
- Web search `"Neckbreaker" wrestling game Steve Masson patreon ko-fi` (2026-11-19): only store/aggregator listings (Nodal, TapTap, GameFAQs, IsThereAnyDeal, playze.io). **No Patreon/Ko-fi for Masson or Neckbreaker.**
- Note: the Patreon at patreon.com/ultraprowrestling belongs to **Ultra Pro Wrestling** (Sam Vallely, the different game). It is not UVPW.

### 12. YouTube video descriptions — NO DOWNLOAD LINKS (11 videos checked)
All descriptions below were read in full (via yt-dlp or text fetch), 2026-11-19 ~16:00–16:10 EST. **None contains a download link of any kind** (no Mega, Drive, itch.io, Steam, Discord file, or direct link). Links present are only socials (Twitter/X, Twitch, Discord invite for the creator's own community, merch).

**Gackdaw's official UVPW channel** — https://www.youtube.com/@ultraviolence5420 ("ULTRA VIOLENCE — I'm making an ultraviolent deathmatch game"), 5 videos:
| Video | ID | Date | Description |
|---|---|---|---|
| Ruckus Moveset Preview | hdxa5Q_b4m8 | ~2021 | "Not in game - we'll add ring motion and better cameras when it's in game…" No links. |
| UVW - Animation Development with JackCrimsonCAWS | gvRPf9RJ5Ao | 2021-04-01 | Animation-process walkthrough. No links. |
| UVW Gameplay - Ghoul Finishers | BtsiRR7ve2Q | ~2021 | "First gameplay footage of the rebooted game logic…" No links. (Age-gated; read via text fetch.) |
| GACKDAW Makes a Wrestling Game Vol 1 | Ef4rzJHgBB4 | 2021-01-15 | Mocap → iClone animation workflow. No links. |
| ULTRAVIOLENCE Then and Now | 1aa5IaI3z48 | ~2020 | Footage compilation. No links. (Age-gated; read via text fetch.) |

**Other UVPW videos:**
| Video | Channel / ID | Description |
|---|---|---|
| Ultra Violence Wrestling Game: Exclusive interview with the game developer! | Dre41Gaming / kryGR43qyoU | Channel support + social links only. No download. |
| 10 Clips You NEED To See From UltraViolence: Pro Wrestling! | The Movement / 8f51RQQjXzg | Social/merch links only. No download. |
| The Wrestling Game Fans Have Been Begging For - UltraViolence FIRST LOOK! | The Movement / WPsDvkKfCBo | Social/Discord/merch links only. No download. |
| Ultra Violence Wrestling: EXCLUSIVE Developer Interview! | The Movement / dAWE04_w4iY | Links to Gackdaw's Twitter + the other two Movement videos + socials. No download. |
| Ultra Violence Pro Wrestling......Is EXACTLY That! | Kenny Bomb / Tr9zCCd5aCs (2023-04-30) | Social links + hashtags only. No download. |
| ULTRA VIOLENCE WRESTLING GAME REVEAL TRAILER | BUTTON BASHER GAMING / ccKP7cAEIAo (2021-07-08) | Channel socials only. No download. |
| Ultra Violence Gameplay Reveal | MTG / ujdg6BJi5uM (2021-09-12) | "gameplay footage released on Twitter today" + channel promo. No download. |

**SmackTalks cancellation video** (https://www.youtube.com/watch?v=qv5Q2SjpzP4, May 10, 2026): description links only to https://x.com/UVWPRO. No download. (Per deep dive + search-result snippet; comments not readable without login — see Gaps.)

**Pro Fyter's two UVPW videos — GAP:** "New Gameplay and Development Footage of Ultra Violence Pro Wrestling" and "NEW Indy Wrestling Game | Exclusive Gameplay Footage" are listed on letsplayindex.com (Pro Fyter channel, entries #262 and #268) but **do not appear in YouTube search at all**, even by exact title (checked 2026-11-19 via YouTube search page + yt-dlp ytsearch). Their video IDs could not be determined, so their descriptions could not be checked. They were footage showcases; no source anywhere links a download from them. Most likely removed, unlisted, or privated — but unverified.

### 13. Lost-media communities — NOT TRACKED
- Web search `site:lostmediawiki.com "Ultra Violence" OR Neckbreaker wrestling game` → **no results**. Neither game has a Lost Media Wiki article.
- Web search `site:reddit.com/r/lostmedia "Ultra Violence" wrestling OR Neckbreaker game` → **no results**.
- General Reddit search (`reddit "Ultra Violence Pro Wrestling" OR "Neckbreaker" wrestling game lost media cancelled`) returned no substantive Reddit threads about either game — only Ultra Pro Wrestling (different game) coverage and unrelated cancelled-WWE-game articles.

### 14. Content-farm / SEO-spam pages — NOT FILES (warning)
Several auto-generated pages pretend to offer downloads for Neckbreaker. They are **spam, not sources**:
- games-manuals.com — "Full game download from a trusted site", "Cheats / Cheat Engine / Save Game / Mobile" pages for Neckbreaker. Generic template text; its own mobile page admits "you can't install a dedicated Android or iOS app… because it simply doesn't exist." No actual file.
- freegames.codes — "Free Neckbreaker: Visceral Pro Wrestling on Steam" — template claiming the unreleased game is free; false.
- taptap.io/app/33730472 — "Pre-register the APK" listing for a game with no APK. Template mirror of the Steam description.
- playze.io, nodal.gg, gtaku.net, pcgamebenchmark.com, isthereanydeal.com, deals.razer.com — aggregator mirrors of the Steam listing (all say TBA / not selling). No files.
- **Do not download anything from these pages.** Nothing was downloaded from any of them in this hunt.

---

## Gaps (things that could not be checked)

1. **Pro Fyter's two UVPW videos** — IDs unknown, descriptions unchecked (see §12). Low risk: footage showcases, no download ever referenced.
2. **Wayback snapshot of x.com/UVWPRO** (2024-09-18) — text fetcher returned HTTP 403; snapshot not read. It is a 4 KB shell page; unlikely to contain links.
3. **GitLab API** — returned 500 for all queries; GitLab presence unverified by API (no web evidence either).
4. **SteamDB history list** — JS-rendered, not readable via text fetch; but the unchanged `last_modified` (16 Jul 2024) and depots redirect make the no-build conclusion solid.
5. **X/Twitter thread replies** — @UVWPRO's May 8, 2026 cancellation thread replies and Jun 23, 2026 "favourite design bits" thread are behind X's login wall (same gap as the deep dive). No sign-in was attempted. These are text posts, not file links, but the design-bits content remains unknown.
6. **YouTube comments** on UVPW/Neckbreaker videos (e.g. SmackTalks) — not readable without login/API. A fan could theoretically have posted a link in comments; no search engine indexes such a link, and no secondary source mentions one.
7. **Private Discords** — not joined (per task rules). No public listing of a UVPW/Neckbreaker Discord exists, so there is no known private server to check.
8. **Gackdaw's personal website/portfolio** — no personal site for Gackdaw was found in any search; if one exists it is not indexed under his handle.

---

## What DOES exist (for the record — footage only, no files)

- Gackdaw's official UVPW YouTube channel: https://www.youtube.com/@ultraviolence5420 (5 videos, 2020–2021, pre-alpha footage).
- Neckbreaker Steam page (TBA, no build): https://store.steampowered.com/app/3083730/Neckbreaker_Visceral_Pro_Wrestling/
- Neckbreaker trailer + screenshots on Steam/SteamDB (video files on Steam's CDN are marketing assets, not game files — not downloaded).
- Dre41, The Movement, Kenny Bomb, SmackTalks, Pro Fyter, MTG, Button Basher coverage videos (footage + interviews only).
- Fightful (2020-09-20) and DailyDDT (2021-09-24) articles on UVPW.

---

## Method note

Searches run 2026-11-19 ~15:55–16:10 EST via: archive.org advancedsearch API, Wayback CDX API, GitHub API (unauthenticated), GitLab API, Steam appdetails API, SteamDB/Steam Community text fetch, web search (multiple engines' indexes), YouTube search + yt-dlp description dumps, itch.io/Game Jolt/asset-store site searches. No accounts created, nothing paid for, nobody contacted. No executables downloaded or run. No files were found to download, so no hashes exist to record.
