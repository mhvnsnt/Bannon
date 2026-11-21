# Neckbreaker: Visceral Pro Wrestling — Deep-Research Findings (Round 2)

**Research date:** 2026-11-19. **Researcher:** Neckbreaker deep-research agent (round 2).
**Builds on:** `~/workspace/research_notes/neckbreaker-ultraviolence-deep-dive-20261119-1609/report.md` (the deep-dive). This report contains ONLY new findings beyond that report, plus corrections to it. Facts already in the deep-dive are not repeated except where corrected or reframed.
**Method:** `browser.search`, `browser.open` (text fetch only — no live browser, no sign-ins), `social.search` (Facebook/Instagram/Threads). Every fact carries a source URL + date + `verified live` (fetched as live text on 2026-11-19) or `index` (search-engine index / cached copy) flag.
**Access limits hit:** x.com and linktr.ee are blocked for the text fetcher; web.archive.org returned 403; bethebooker.net live pages returned 403 (stale cached copies and a mirror were used instead); SteamDB history table and Bluesky profile are JS-rendered and did not yield content via text fetch. See §(e) Gaps.

---

## Headline findings

1. **The "spiky board" is IDENTIFIED: it is "Spike" — Cope's spiked wooden plank from AEW — and the Mar 22, 2025 clip demonstrates a new impalement mechanic: spiked objects can get stuck/lodged in a wrestler's back.** (High confidence; see §(a)1.)
2. **The Oct 10, 2026 post was a tribute: wrestler PAC (Benjamin Satterley) died Sep 27, 2026**, 13 days before Masson's "Regular updates are returning / here's a glimpse at just how much Pac influenced my game" post. (See §(b)2.)
3. **No Masson post since Oct 10, 2026 has been found anywhere** — six weeks of silence since the "regular updates" promise, as of Nov 19, 2026. (See §(b)3.)
4. **Neckbreaker has been in public development since ~2020–2022, not just since the July 2024 Steam page.** A fellow dev (Casual Pro Wrestling) wrote in Sep 2024 that Masson's X dev posts dated "several years back"; a Steam user asserts a 2020 start. (See §(b)4.)
5. **Steam Community thread bodies recovered for the first time** (4 opening posts, via search index) — including the "since 2020" claim and the exact wording of the scepticism. (See §(d)1.)
6. **Engine: still UNCONFIRMED.** No source anywhere names it. Unity is the best inference (low–medium confidence) on min-spec and base-rate grounds; Unreal is effectively ruled out by the listed minimum specs. (See §(c).)
7. **SteamDB re-verified Nov 19, 2026: nothing has changed.** Page last modified 16 Jul 2024; still no depots/build; news hub still empty; still 18 discussion topics, no dev replies. (See §(b)7.)
8. **bethebooker's fake release date was bumped:** it read "2026-05-29" in a Jul 2025 crawl and "2026-12-27" by Nov 2026 — a rolling admin placeholder, confirmed. (See §(b)6.)

---

## (a) New mechanics / systems found

### 1. Spiked-plank weapon + impalement (stuck-object) mechanic — THE SPIKY BOARD, IDENTIFIED
- **What it is:** The dark spiky board-like object in the Mar 22, 2025 clip thumbnail is a recreation of **"Spike"** — the weapon used by Adam "Cope" Copeland in AEW: a black wooden board/plank with nails sticking out of it.
- **The mechanic:** spiked objects can get **stuck/lodged in a wrestler's back** on certain moves. Per an AI summary of SmackTalks' April 2025 news video (see source note below): Masson "incorporated a new feature that mimics a John Moxley spot from AEW, where a wooden spike gets stuck in a player's back upon certain moves."
- **The real-world spot it recreates:** AEW Dynamite, **Mar 19, 2025** (street fight, Cope vs Jon Moxley for the AEW World Championship): Cope pulled out Spike, struck Moxley with it, then **suplexed Moxley onto the nails, leaving them lodged in his back**; the board had to be pulled off him. Widely reported at the time (ScreenRant, Mar 21, 2025: "Cope went to ringside and pulled out a black wooden board with nails sticking out… suplexing Moxley onto the nails, leaving them lodged in his back").
- **Why the identification is strong:** (i) timing — Masson's clip ("I was expecting this to be harder to implement") was posted **Mar 22, 2025, three days after the Dynamite spot**; (ii) the thumbnail object matches Spike's description (dark wooden board with spikes, lying on the mat); (iii) the SmackTalks/gist.ly summary explicitly ties Masson's new feature to the Moxley spot; (iv) Masson's established pattern is recreating real spots in-engine (cf. §(a)2, the PAC clip).
- **Design significance for the reverse-engineering effort:** this is a **persistent embedded-object / impalement system** — a weapon that attaches to a wrestler's body and stays there. No released wrestling game is documented to have a weapon-lodges-in-body mechanic. It is distinct from UVPW's weapon systems (UVPW has modular weapon crafting, not impalement).
- **Caveat:** the "gets stuck in a player's back" detail rests on a **gist.ly AI-generated summary of the SmackTalks video** (second-hand; the video itself was not transcribed). The video description confirms Neckbreaker footage was covered. Confidence in the identification of the object: **high**. Confidence in the exact mechanic wording: **medium-high**.
- Sources:
  - SmackTalks video, "WWE 2K25: New Content Teased!, Nintendo Switch 2, Patch News, New Legends, Arianna Grace & More!" — https://www.youtube.com/watch?v=9pX1wLQBi_E (`verified live`, 2026-11-19; description confirms "new footage of Neckbreaker: Visceral Pro Wrestling" covered; published early Apr 2025, dated by content: after the Apr 2, 2025 Nintendo Direct, before the Apr 5 FanFest it previews)
  - gist.ly AI summary of that video — https://gist.ly/youtube-summarizer/exciting-updates-wwe-2k-returns-to-nintendo-switch-2-new-content-revealed (`verified live`, 2026-11-19)
  - ScreenRant, "Jon Moxley Just Delivered The Craziest AEW Moment…" (Mar 21, 2025) — https://screenrant.com/aew-jon-moxley-spikes-aew-dynamite-title-champion-op-ed/ (`index`)
  - CAGEMATCH fan ratings for Cope vs Jon Moxley — https://www.cagematch.net/en?id=111&nr=111669&page=98 (`index`; multiple fans describe "Moxley getting Spike stuck in his back after being Suplexed onto it")

### 2. Sep 23, 2025 clip — likely recreation of the Hangman Page Avalanche Deadeye (All Out 2025)
- Masson's Sep 23, 2025 post: "Here's a little recreation of a crazy spot from this past weekend" + 5-sec video. "This past weekend" = Sep 20–21, 2025; **AEW All Out 2025 was Sep 20, 2025** (Toronto).
- **Leading hypothesis (UNCONFIRMED):** the spot is Hangman Page's **Avalanche Deadeye** (top-rope Deadeye) on Kyle Fletcher in the All Out main event — the show's viral spot, described by fans as "insane" and "the best move of the night," widely debated for its danger. It is the most recreatable-in-a-physics-engine candidate and the most talked-about spot of that weekend.
- **Other candidates from the same show:** Darby Allin setting Jon Moxley on fire backstage (post-match angle, not an in-ring spot — unlikely); MJF slamming Mark Briscoe into thumbtacks; PAC throwing Darby Allin over the top rope to the floor.
- **Status:** hypothesis only — the 5-second clip itself was not viewable in this research (X blocked for text fetch). Do not treat the Avalanche Deadeye identification as confirmed.
- Sources:
  - AEW All Out 2025 report — https://wrestlingheadlines.com/shocking-footage-of-darby-allin-lighting-jon-moxley-on-fire-after-aew-all-out-2025-loss-mercedes-mone-hangman-page-others-retain-trailer-park-boys-appear-at-all-out-2025/ (`index`, published Sep 21, 2025; confirms Page retained vs Fletcher with the Avalanche Deadeye)
  - AEW Facebook clip of the Avalanche Deadeye — https://www.facebook.com/AEW/videos/1498820801249533/ (`index`, posted Sep 20, 2025; 10K likes, 660 comments)

### 3. Still NOT documented (no change)
- Reversal system, combo/scoring system, create-a-weapon, create-a-ring, "Shot Caller"/live spot-calling, stamina meter UI, online multiplayer, roster — **no new evidence for any of these** in any source checked this round. The gaps listed in the deep-dive remain gaps.

---

## (b) New creator statements / timeline

### 1. Masson's other socials — Bluesky confirmed, everything else absent
- **Bluesky: @stevemasson.bsky.social exists.** Name "Steve", bio "Making a game about wrestling. https://linktr.ee/SteveMasson". Confirmed via the bsky.app profile fetch and multiple starterpacks.net follow-lists. **Activity unknown** — the profile page is JS-rendered (no posts in text fetch) and no posts by the account appear in search indexes. Whether he has ever posted there, or cross-posted the Oct 10 clip, could not be determined.
  - Source: https://bsky.app/profile/stevemasson.bsky.social (`verified live`, 2026-11-19); https://www.starterpacks.net/profile/trainerhol.bsky.social/follows (`index`)
- **No YouTube channel, Instagram, TikTok, or Discord for Masson or Neckbreaker was found** in any search. No GitHub account for StevoMasson found. **Linktree (linktr.ee/SteveMasson) could not be read** — the domain is blocked for the text fetcher — so the full list of his links remains unknown.
- **barter.vg confirms Neckbreaker is his only Steam title** (1 item as developer, 1 as publisher). Source: https://barter.vg/e/108797/ (`index`)

### 2. Oct 10, 2026 post REFRAMED — it was a tribute to PAC, who died Sep 27, 2026
- **PAC (Benjamin Satterley, formerly Neville in WWE) died on Sunday, Sep 27, 2026, aged 40**, of bronchial asthma (ruled natural by the Cook County Medical Examiner, confirmed Oct 16, 2026), one day after wrestling his final match at AEW All Out (Sep 26, 2026, vs Andrade El Ídolo). AEW announced his death Sep 27; tributes followed across the wrestling world (WWE tribute video Oct 7, 2026; Dragongate 10-bell salute Oct 2, 2026).
- Masson's Oct 10, 2026 post — "Regular updates are returning. For now, here's a glimpse at just how much Pac influenced my game." + 9-sec aerial clip — was posted **13 days after PAC's death**. It reads as a tribute post first and a development update second: the clip showcases PAC's high-flying influence (upside-down mid-air hold) on the game.
- This reframes the deep-dive's reading of the post: the "regular updates are returning" line arrived attached to a memorial, which may partly explain why no follow-up updates came — the post's occasion was grief, not a development milestone.
- Sources (all `index`):
  - LADbible, Oct 17, 2026 — https://www.ladbible.com/news/sport/wwe-benjamin-satterley-cause-of-death-bronchial-asthma-276033-20261017
  - Great Park Gazette, Oct 17, 2026 — https://www.greatparkgazette.co.uk/news/newcastle-wrestler-pac-cause-of-death-bronchial-asthma
  - Athlon Sports, Oct 17, 2026 — https://athlonsports.com/wrestling/aew-star-pacs-cause-of-death-revealed-by-medical-examiner
  - Men's Journal, Oct 16, 2026 — https://www.mensjournal.com/news/aew-wrestler-pac-official-cause-of-death-revealed-benjamin-satterley-oct-2026
  - F4WOnline, Oct 8, 2026 (Oct 5 Observer Newsletter: "PAC passes away") — https://www.f4wonline.com/news/daily-updates/daily-update-gcw-joey-janela-more-pay-tribute-to-jeff-cannonball/

### 3. No Masson posts since Oct 10, 2026 found — "regular updates" have not resumed
- As of Nov 19, 2026 (**six weeks** after the Oct 10 post), **no post by @StevoMasson newer than Oct 10, 2026 was found** in any searched source: X-indexed content, YouTube wrestling-news coverage, social platforms, forums, or news search.
- The Oct 10 post was retweeted by others (e.g. @JackCrimsonCAWs, visible via an Instalker mirror page), but no follow-up post, reply, or quote from Masson himself surfaced.
- **Caveat:** X itself is blocked for direct text fetch, so this is a search-index-absence finding, not a direct timeline read. The deep-dive's live-browser read (Nov 19, 2026) also showed Oct 10 as the most recent post; nothing found since contradicts that.

### 4. Project history extends back to ~2020–2022 (NEW — predates the Steam page by years)
- **Casual Pro Wrestling dev shout-out, "Delays Announcement," Sep 8, 2024** (Steam community announcement, read via GitHyp mirror): the CPW developer wrote that Masson's **"Twitter/X development posts dating several years back really encouraged me to go for more ragdolling in CPW than was originally planned. Kudos and good luck to Steve for that project!"** — and recommended Neckbreaker as physics-based wrestling "with what looks like way more realism."
  - Implication: by Sep 2024, Masson had already been posting Neckbreaker development clips on X for "several years" — i.e. since **~2021–2022 at the latest**.
  - This is also the strongest peer recognition found: a fellow solo dev who actually shipped a physics wrestling game credits Masson's clips with changing CPW's direction.
  - Source: https://www.githyp.com/casual-pro-wrestling-237525/?tab=news (`verified live`, 2026-11-19; page crawled Apr 20, 2026; shout-out in the Sep 8, 2024 announcement)
- **Steam user claim of a 2020 start:** "this game is never gonna release." thread (Mar 3, 2026, user ☠ Skull ☠): "this guy has been 'Working' on this game since 2020, the only thing he has shown over that span of time is small [truncated]". **Fan claim, unverified** — but consistent with (i) Masson joining X in July 2020, and (ii) the CPW dev's "several years back" (Sep 2024).
  - Source: Steam Community hub snippet via search index — https://steamcommunity.com/app/3083730 (`index`, crawled ~Sep 12, 2026)
- **Revised timeline:** Neckbreaker has been in public development for roughly **5–6 years (2020/21 → 2026)**, with only short clips ever shown and no build uploaded. The July 2024 Steam page was a mid-development milestone, not the project's start.

### 5. Coverage found: CRITICAL! podcast Ep 52 + SmackTalks Apr 2025 video
- **CRITICAL! (The History of Wrestling Video Games podcast), Episode 52: "Simple Series 1500 The Pro-Wrestling 1 & 2"** — description: "We also talk Steve Masson's Neckbreaker game, Fight Forever and pre-Comic Con figure reveals."
  - **Date ≈ late July 2024 (estimated):** Ep 54 is dated Aug 11, 2024 and Ep 56 Aug 25, 2024 (Spotify), with a weekly cadence then — placing Ep 52 ≈ **Jul 28, 2024**, about two weeks after the Steam page launched (Jul 16, 2024). Flagged as estimated, not directly verified.
  - **Content unknown:** the episode is audio-only with no transcript; what the hosts actually said about Neckbreaker could not be recovered.
  - Sources: http://getpodcast.com/podcast/critical-the-history-of-wrestling-video-games/episode-52-simple-series-1500-the-pro-wrestling-1-and2_021d081856 (`verified live`, 2026-11-19); Spotify Ep 54 — https://creators.spotify.com/pod/profile/critical1/episodes/Episode-54-WWE-SmackDown--Shut-Your-Mouth-e2n2prj (`index`, Aug 11, 2024); Spotify Ep 56 — https://creators.spotify.com/pod/profile/critical1/episodes/Episode-56-WWE-SmackDown--Vs-RAW-e2njf8d (`index`, Aug 25, 2024)
- **SmackTalks YouTube news video, early Apr 2025** (see §(a)1): covered "new footage of Neckbreaker: Visceral Pro Wrestling" in its indie round-up and linked @StevoMasson in the description. This is the only YouTube news coverage of Neckbreaker found. No SmackTalks or other YouTube coverage of the Oct 10, 2026 PAC clip was found.
- **No interview with Steve Masson exists in any public source found.** Searches for interviews, Q&As, podcasts with Masson as guest, and devlogs returned nothing. The CRITICAL! mention is commentary about the game, not an interview.

### 6. bethebooker: fake date bumped; separate news item found
- **The placeholder release date was bumped forward over time:** a Jul 31, 2025 crawl of the Neckbreaker thread shows the title as "Neckbreaker Visceral Pro Wrestling - Release Date **2026-05-29**"; the deep-dive (Nov 19, 2026) saw "**2026-12-27**". The admin edits the fake date forward as it passes — further proof it is a rolling placeholder, not a real date.
  - Source: https://bethebooker.net/thread/2779/neckbreaker-visceral-wrestling-release-date (`index`, cached copy crawled 2025-07-31)
- **Separate bethebooker news item:** the homepage headline list includes **"New clip of Steve Masson's Upcoming Wrestling Game"** (in addition to the Jul 26, 2025 forum thread). Date and body unknown — it appears only as a headline in a mirror snapshot; the live site 403s the fetcher.
  - Source: https://bethebooker-net.votted.net/ (`verified live`, 2026-11-19; votted.net mirror of bethebooker.net homepage)
- **No newer Neckbreaker threads on bethebooker were found** via search. The WRESTLING GAMES board's current state could not be read live (403).

### 7. Steam / SteamDB re-verification (Nov 19, 2026)
- **SteamDB app page** (https://steamdb.info/app/3083730/, `verified live`, crawled <1 min before read): **unchanged** — last_modified 16 July 2024 08:26:11 UTC; ReleaseState prerelease; Store Release Date "To be announced"; first seen 29 June 2024; excluded from Family Sharing (unreleased); single trailer (Gameplay Teaser Trailer, trailer_id 721535, Jul 16, 2024).
- **Depots page still redirects to the app page** (https://steamdb.info/app/3083730/depots/, `verified live`): **still no depots, still no build uploaded.** No change since the deep-dive.
- **SteamDB history page** (https://steamdb.info/app/3083730/history/, `verified live`): the history table is JS-rendered ("Crunching history, just for you…") and did not load via text fetch, so the full changelist could not be re-read this round. However, the app page's `last_modified` (16 Jul 2024) is unchanged, which rules out any developer edit to the store page.
- **Steam news hub still empty** (https://store.steampowered.com/news/app/3083730, `verified live`): no announcements ever.
- **Steam Community still 18 topics** (https://steamcommunity.com/app/3083730/discussions/, `verified live`): same list as the deep-dive; no new topics; no developer replies; most recent activity Oct 12, 2026.
- **Wikipedia listing (new citation):** Neckbreaker appears in Wikipedia's "List of professional wrestling video games" under Upcoming games: "Neckbreaker: Visceral Pro Wrestling [upcoming] (PC)". Source: https://en.wikipedia.org/wiki/List_of_professional_wrestling_video_games (`index`)

---

## (c) Engine identification + evidence

**Verdict: UNCONFIRMED. No public source names the engine.**

- Exhaustive searches ("Neckbreaker" + Unity / Unreal / Godot / "engine" / "made with"; "StevoMasson" + Unity / Unreal; Masson's background; IGDB/MobyGames/Giant Bomb listings) returned **no engine information at all**. There is no IGDB, MobyGames, or Giant Bomb page for the game. No interview, post, or store listing mentions an engine. Masson has never stated it publicly as far as any indexed source shows.
- **Best inference: Unity (LOW–MEDIUM confidence).** Reasoning:
  1. **Base rate:** the overwhelming majority of solo-UK-indie 3D physics games of this kind are Unity; Unity is the default choice for a solo dev doing active-ragdoll work (PhysX + the well-known active-ragdoll tutorials/patterns are Unity-centric).
  2. **Minimum specs are extremely low:** Steam lists CPU Intel Core 2 Duo E8400 (2008), GPU NVIDIA GeForce 510 (2011, 1 GB VRAM), 8 GB RAM (via pcgamebenchmark/Razer mirrors of the Steam specs). Unreal Engine 5 effectively requires DirectX 12 / Shader Model 6 GPUs (GTX 10-series or newer); UE4 minimums are also far above a GeForce 510. Such low minimums are characteristic of Unity builds (or a custom lightweight engine). **This is the strongest single piece of evidence, and it argues against Unreal rather than for Unity specifically.**
  3. **Windows-only, English-only, full controller support** — consistent with any engine; no signal.
- **What is NOT supported:** there is no positive evidence for Unity (no "Made with Unity" splash visible in any footage description, no asset-store fingerprints, no dev statement). Godot cannot be ruled out; a custom engine cannot be ruled out.
- **Honest statement for the reverse-engineering effort:** the engine is unknown. Plan as if Unity (most likely), but do not build on the assumption. The one thing that can be said with moderate confidence is **probably not Unreal Engine 5** (min specs).
- Sources for min specs: https://www.pcgamebenchmark.com/neckbreaker-visceral-pro-wrestling-system-requirements (`index`); https://deals.razer.com/games/neckbreaker-visceral-pro-wrestling (`index`)

---

## (d) Community sentiment

### 1. Steam Community threads — opening posts recovered (first time read)
Via the search index (the individual thread pages themselves are not reachable by text fetch — see §(e)). All `index`, from the Steam Community hub snippet crawled ~Sep 12, 2026, plus the Indonesian discussions listing crawled ~Sep 17, 2026:

| Thread | Author / date | Opening post (verbatim, as indexed) |
|---|---|---|
| **"Any updates?"** (11 replies; last activity Oct 12, 2026) | R4veZer0; created on/before Aug 22, 2026 | "I've not seen any updates for this at all. Did the developer say anything at all? Feel like it had some hype and then nothing at all. Is this still being worked on at all?" |
| **"Vaperware?"** | STL_Louligans; Feb 26, 2025 | "this vaperware?" |
| **"is this game still happening?"** | MikeCDAMMIT1990; Jul 18, 2026 | "just any news what so ever really, not even announced and its on my wish list, and i put money on it that there a lot of people who like wrestling games with this on their wish list, can developers even see statistics like that that can show you a percentage of steam accounts that have a game on their wish list, be useful capitalist tool to have on steam..." |
| **"this game is never gonna release."** | ☠ Skull ☠; Mar 3, 2026 | "I'll keep it added to my wish list in case I'm proven wrong, but this guy has been 'Working' on this game since 2020, the only thing he has shown over that span of time is small [TRUNCATED in index]" |

- **Correction to the deep-dive:** "Any updates?" was **not** created Oct 12, 2026 — Oct 12 is the **last-reply** date. The thread already existed by Aug 22, 2026 (per the Sep 17, 2026 crawl of the discussions listing, which showed Aug 22 as its last-activity date). The 11 replies span Aug 22 → Oct 12, 2026. The Oct 12 activity — two days after Masson's Oct 10 post — is very likely fans reacting to his return post (inference; the reply texts were not recovered).
- **Still unread:** "Future demo" (Nov 13, 2025), "I have ideas to make this a lot more fun than WWE games" (Jan 16, 2025), ""Co-Op" Mode?" (Jan 16, 2025), "When is the early access?" (Feb 26, 2025), "Please give us any updates, even a small one!" (Jul 31, 2026), "When are we going to get a updated date on the game" (Mar 11, 2026) — bodies not in the search index and thread URLs not exposed by text fetch.
- **No developer replies in any thread.** No new topics since the Oct 12, 2026 activity.
- Sources: https://steamcommunity.com/app/3083730 (`index`); https://steamcommunity.com/app/3083730/discussions/?l=indonesian (`index`); live listing https://steamcommunity.com/app/3083730/discussions/ (`verified live`, 2026-11-19)

### 2. Facebook — Lucha Joe (new detail)
- The two known Lucha Joe posts (Sep 11 and Oct 14, 2026) share Neckbreaker footage as reaction content. **New detail:** the Oct 14 post's screenshot shows a wrestler in cow-print trunks against a wrestler in **green boots** — the green-boots wrestler matches the Mar 22, 2025 Spike clip, so the Oct post reuses March footage; it is not new footage.
- Sources: Sep 11 post — https://www.facebook.com/permalink.php?story_fbid=pfbid0X7n3XW9yTRX3QAV9WCq9rquY1bM9DwUhLdfk5nqWKjyTgsPnTSbv3gxCaKapZJmJl&id=61572795496263 (`index`); Oct 14 post — https://www.facebook.com/permalink.php?story_fbid=pfbid0QjnrrjymQS3Kuqsh1YfRbvNyetDkSgqUdDUELwvBbdUURh9HeW2XKES9pgVkaQVkl&id=61572795496263 (`index`)

### 3. Reddit, Instagram, Threads, TikTok, Discord — nothing
- **Reddit:** no substantive threads found (re-confirmed this round).
- **social.search across Facebook/Instagram/Threads** (queries: "Neckbreaker Visceral Pro Wrestling game", "Steve Masson Neckbreaker wrestling game", "Neckbreaker indie wrestling game footage", 2026-11-19): the only relevant result was the Lucha Joe Sep 11 Facebook post. All other results were noise — real-wrestling neckbreaker-move clips, bands named Neckbreaker/Neckbreakker, WWE 2K clips.
- **Discord:** no Neckbreaker server, invite, or mention found. No evidence a community Discord exists.
- **YouTube:** no coverage beyond the single SmackTalks Apr 2025 video (§(b)5). No dedicated Neckbreaker videos, no trailer re-uploads with commentary found.

### 4. Peer recognition — the CPW shout-out (see §(b)4)
- The Casual Pro Wrestling developer's Sep 8, 2024 shout-out remains the most substantive third-party validation of the project: a shipped physics-wrestling dev publicly crediting Masson's clips with pushing CPW toward more ragdolling. Sentiment among fellow devs is respectful; sentiment among waiting fans on Steam is sceptical-to-resigned ("Vaperware?", "this game is never gonna release") with wishlist-hope intact ("I'll keep it added to my wish list in case I'm proven wrong").

---

## (e) Gaps that remain

1. **X/Twitter direct access blocked.** x.com is blocked for the text fetcher, so Masson's full timeline (362 posts, Jul 2020–present) could not be read directly. The logged-out gate (~5 visible posts) plus the fetch block means: most 2020–2024 dev posts are unread; replies to the Oct 10, 2026 post are unread; a post after Oct 10 cannot be 100% ruled out (only search-index absence argues against it). A live-browser read is the only way to close this.
2. **Individual Steam thread bodies mostly unread.** Thread URLs are not exposed by the text fetch of the discussions listing; web.archive.org returned 403; only 4 opening posts were recovered via the search index. Reply contents (including the 11 replies on "Any updates?") are unknown. Needs a live browser.
3. **Bluesky activity unknown.** @stevemasson.bsky.social exists but its posts could not be read (JS-rendered profile; nothing indexed).
4. **Linktree contents unknown** (linktr.ee blocked for the fetcher). Masson's full link list — including any YouTube, Discord, or other channels — is unverified.
5. **bethebooker live state unknown.** Live pages 403 the fetcher; the board's current threads and the "New clip of Steve Masson's Upcoming Wrestling Game" news item (undated) could not be read in full. Needs a live browser.
6. **Sep 23, 2025 clip's spot unconfirmed.** Avalanche Deadeye (All Out 2025) is the leading hypothesis only; the clip itself was not viewable.
7. **Spike mechanic detail is second-hand.** It rests on a gist.ly AI summary of the SmackTalks video; the video's own narration was not transcribed. A transcript of https://www.youtube.com/watch?v=9pX1wLQBi_E would firm this up.
8. **Engine unconfirmed.** No source names it; Unity is inference only.
9. **No interview with Masson found.** Whether one exists (podcast guest spot, written Q&A) could not be established; searches found none.
10. **CRITICAL! Ep 52's Neckbreaker discussion content unknown** (audio only, no transcript); episode date is estimated (~Jul 28, 2024), not directly verified.

---

## Corrections to the deep-dive

1. **"Any updates?" thread date:** the deep-dive lists it as "Oct 12, 2026 (most recent, 11 replies)". Oct 12 is the last-*reply* date; the thread was created on/before Aug 22, 2026.
2. **Oct 10, 2026 post context:** the deep-dive treats it as a development update; it is also (and perhaps primarily) a tribute to PAC, who died Sep 27, 2026.
3. **Project start:** the deep-dive's timeline effectively starts with the Jul 2024 Steam page. Public development traces back to ~2020–2022 (CPW dev's Sep 2024 "several years back" + fan "since 2020" claim).
4. **bethebooker placeholder date:** the deep-dive records Dec 27, 2026; the date was previously May 29, 2026 (Jul 2025 crawl) — it is a *rolling* placeholder that the admin bumps forward.
5. **Spiky-board object:** identified (was "unidentified" in the deep-dive) — see §(a)1.

---

## Source files saved

- `sources/neckbreaker-spike-moxley.md` — Spike identification evidence (SmackTalks/gist.ly, Dynamite Mar 19, 2025 spot)
- `sources/neckbreaker-pac-tribute.md` — PAC death (Sep 27, 2026) and the Oct 10, 2026 tribute post
- `sources/neckbreaker-steam-threads.md` — recovered Steam thread opening posts + listing-date correction
- `sources/neckbreaker-cpw-shoutout.md` — Casual Pro Wrestling dev shout-out (Sep 8, 2024) + project-history evidence
- `sources/neckbreaker-steamdb-reverify.md` — SteamDB/Steam re-verification, Nov 19, 2026
- `sources/neckbreaker-coverage-index.md` — CRITICAL! Ep 52, SmackTalks video, bethebooker items, Wikipedia, Bluesky, social sweep

## Full source list (new sources only; deep-dive sources not repeated)

- https://gist.ly/youtube-summarizer/exciting-updates-wwe-2k-returns-to-nintendo-switch-2-new-content-revealed
- https://www.youtube.com/watch?v=9pX1wLQBi_E
- https://screenrant.com/aew-jon-moxley-spikes-aew-dynamite-title-champion-op-ed/
- https://www.cagematch.net/en?id=111&nr=111669&page=98
- https://www.githyp.com/casual-pro-wrestling-237525/?tab=news
- https://bsky.app/profile/stevemasson.bsky.social
- https://www.starterpacks.net/profile/trainerhol.bsky.social/follows
- https://barter.vg/e/108797/
- https://www.ladbible.com/news/sport/wwe-benjamin-satterley-cause-of-death-bronchial-asthma-276033-20261017
- https://www.greatparkgazette.co.uk/news/newcastle-wrestler-pac-cause-of-death-bronchial-asthma
- https://athlonsports.com/wrestling/aew-star-pacs-cause-of-death-revealed-by-medical-examiner
- https://www.mensjournal.com/news/aew-wrestler-pac-official-cause-of-death-revealed-benjamin-satterley-oct-2026
- https://www.f4wonline.com/news/daily-updates/daily-update-gcw-joey-janela-more-pay-tribute-to-jeff-cannonball/
- http://getpodcast.com/podcast/critical-the-history-of-wrestling-video-games/episode-52-simple-series-1500-the-pro-wrestling-1-and2_021d081856
- https://creators.spotify.com/pod/profile/critical1/episodes/Episode-54-WWE-SmackDown--Shut-Your-Mouth-e2n2prj
- https://creators.spotify.com/pod/profile/critical1/episodes/Episode-56-WWE-SmackDown--Vs-RAW-e2njf8d
- https://creators.spotify.com/pod/profile/critical1/
- https://bethebooker-net.votted.net/
- https://en.wikipedia.org/wiki/List_of_professional_wrestling_video_games
- https://steamcommunity.com/app/3083730
- https://steamcommunity.com/app/3083730/discussions/?l=indonesian
- https://www.facebook.com/permalink.php?story_fbid=pfbid0QjnrrjymQS3Kuqsh1YfRbvNyetDkSgqUdDUELwvBbdUURh9HeW2XKES9pgVkaQVkl&id=61572795496263
- https://wrestlingheadlines.com/shocking-footage-of-darby-allin-lighting-jon-moxley-on-fire-after-aew-all-out-2025-loss-mercedes-mone-hangman-page-others-retain-trailer-park-boys-appear-at-all-out-2025/
- https://www.facebook.com/AEW/videos/1498820801249533/
- https://www.pcgamebenchmark.com/neckbreaker-visceral-pro-wrestling-system-requirements
- https://deals.razer.com/games/neckbreaker-visceral-pro-wrestling
- https://store.steampowered.com/news/app/3083730
- https://steamdb.info/app/3083730/ (+ /history/ and /depots/)
