# Neckbreaker — SteamDB depots, full history, Steam news hub

## SteamDB depots check
**URL attempted:** https://steamdb.info/app/3083730/depots/
**Read:** 2026-11-19, VERIFIED LIVE + index fetch.
- The /depots/ URL redirects to the main app page https://steamdb.info/app/3083730/ (live browser landed on the base URL).
- The app page shows NO "Depots" tab (tabs present: Store info, Charts, Mods, Metadata, Packages 3, Screenshots, Related apps, Update history).
- The index fetch of /depots/ returned only app metadata, no depot table.
- **Conclusion: SteamDB lists no depots for app 3083730 — no build has ever been uploaded to Steam as far as SteamDB records.**
- Caveat: SteamDB displays "There is only partial information available about this app as SteamDB is missing the access token." So depot data could theoretically be incomplete, but combined with the redirect and the full history (below) showing zero build-related changes, the no-build conclusion is strong.

## SteamDB full history (verified live 2026-11-19)
**URL:** https://steamdb.info/app/3083730/history/
- First seen 29 June 2024 22:13:48 UTC (changelist #24177961). App published in DB 16 July 2024 08:25:59 UTC (#24379480): name, type Game, ReleaseState prerelease, Windows only, English, categories (Multi-player, Single-player, Shared/Split Screen, Full Controller Support, Shared/Split Screen PvP, Remote Play Together, PvP, Gamepad Preferred), genres Action/Indie/Sports, primary genre Sports, dev+publisher Steve Masson, content descriptors (Frequent Violence or Gore, General Mature Content), excluded from Family Sharing (not yet released).
- 16 July 2024 08:30:04 UTC: store name, store description, release date "To be announced", 9 screenshots, trailer (movie 257035381, "Gameplay Teaser Trailer", id 721535) added. Store Asset Modification Time 2 July 2024 20:32:28 UTC; page last_modified 16 July 2024 08:26:11 UTC.
- **Every change after 16 July 2024 is Steam-side/backend noise, NOT developer activity:**
  - 28 Aug 2024: library assets added; Family Sharing flag toggles (Aug–Nov 2024, Feb 2025, Apr 2026) — Steam-side.
  - 11/13 Mar 2025: library_assets removed then re-added (changelists affecting 148k/154k items — platform-wide).
  - 6 May 2025: content descriptors added (affected 47k items — platform-wide).
  - 27 Jun 2025, 8 Oct 2025, 20 Mar 2026: trailer CDN/adaptive-format migrations (Steam video infrastructure).
  - 3 Apr 2026: header_2x asset; Family Sharing category.
  - 29 Apr / 21 Jul / 22 Jul 2026: "Shared/Split Screen" category added/removed/re-added (Steam category recalculation noise).
  - 17 Nov 2026 21:33–21:35 UTC: record update + trailer metadata re-scrape (detected outside Steam PICS); changenumber 34936487 → 41186863 with no content change. This is SteamDB re-crawling, not a dev edit.
- **Last plausibly developer-driven change: the store page creation itself, 16 July 2024.** The store page has not been substantively touched by the developer in ~2 years 4 months.
- Tags (user-applied, 16 Jul 2024): Wrestling, Physics, Sports, Action, Character Customization, 3D Fighter, Destruction, Realistic, Arcade, Martial Arts, 3D, Combat, Singleplayer, Local Multiplayer, Choices Matter; later +Indie, +Violent.
- "Packages 3" — three packages exist (standard store/dev packages); not evidence of a build.

## Steam news hub — EMPTY
**URL:** https://store.steampowered.com/news/app/3083730
**Read:** 2026-11-19, index fetch. The news hub contains NO announcements at all — Masson has never posted a Steam news/announcement for the game.
