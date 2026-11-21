# Modding Communities + Fan-Made UI — Inventory

**Program:** Bannon UI pull — wire every game's UI/HUD/menus into Bannon as swappable themes, including the best fan-made and modded UI.
**Date:** 2026-11-20
**Scope:** INVENTORY ONLY. No downloads, no engine code, no git. Researched with web search + text fetch only (no live browser), so anything behind a login, a Patreon paywall, a Discord, or a link-shortener is flagged for a browser-task agent.
**JOEMASHUPS note:** his character mods are already pulled — this file is UI-only.

## How to read this file

- **VERIFIED** = the page/result was seen in search/fetch output during this pass.
- **UNVERIFIED** = claimed by a secondary source, or the exact download link / current status could not be confirmed without a live browser. Do not treat as confirmed.
- **Pull difficulty:**
  - `DIRECT` — public download link, no login observed.
  - `LOGIN` — free account needed (Steam/Nexus/PWM login).
  - `PAYWALL` — Patreon/paid tier needed.
  - `BROWSER` — needs a live-browser agent (link shorteners, Discord-gated, JS-heavy page, pinned-comment links).
  - `GAME` — needs the game installed (Steam Workshop subscribe, in-game mod loader).
- **Scope:** `FULL THEME` = whole menu/HUD overhaul; `ELEMENT` = single screen or HUD piece; `TOOL` = extraction/install tooling; `DOC` = format documentation.

---

## 1. Pro Wrestling Mods (prowrestlingmods.io)

The main hub for WWE 2K PC mods. All mods on the site are free; downloads go through a big red download button that leads to a Google Drive file. **An account is required to download** (Steam login supported). Mods install as `.cak` files into the game's `mods` folder via **Cakehook** (free, from the Pro Wrestling Mods Patreon page) or the **TRIBUTE** installer. Some installers/tools historically required Patreon support — see §4.
Site hub: https://www.prowrestlingmods.io/ (VERIFIED — live, arena category page fetched 2026-11-20 showing 469 arena mods; UI/GFX category listing itself NOT fetched — see flag below.)

### 1.1 UI mods found on PWM

| # | Mod | Game | Cost | Scope | Pull | URL | Status |
|---|-----|------|------|-------|------|-----|--------|
| 1 | **Attitude Edition UI Menu Pack** — full main-menu redesign in Attitude Era / old THQ style; author offers the PSD project files on request; images user-replaceable | WWE 2K26 | Free | FULL THEME | LOGIN (PWM account → Google Drive) | https://prowrestlingmods.io/file/20260519203740390 | VERIFIED (listing text seen) |
| 2 | **GFX Converter Tools [2K25]** — converts 2K22/23/24 Stage GFX into 2K25 layout; includes bk2Conversion (mp4→.bk2) and GFX Reformatter; README tutorial | WWE 2K25 | Free | TOOL (UI/GFX pipeline) | LOGIN | https://prowrestlingmods.io/file/aebfd67688de24d7ebe18835fdb25a71 | VERIFIED |
| 3 | **GFX packs (entrance graphics / Titantron)** — many individual GFX files by MirrorballGFX, iTwistedSpartan, MJey, BIGSTUTTER etc., linked from YouTube showcases (e.g. Kai Cenat '26 GFX by MJey; The Rock 1999 GFX by MirrorballGFX; Mercedes Moné GFX by iTwistedSpartan) | WWE 2K26 | Free | ELEMENT (entrance/UI graphics) | LOGIN | Hub: https://www.prowrestlingmods.io/ — individual file URLs are truncated in search results, need browser enumeration | PARTIAL — creators + existence VERIFIED; individual file URLs UNVERIFIED |

### 1.2 PWM gaps / flags for a browser-task agent

- **PWM's UI/GFX category page was NOT enumerated in this pass** (only the arena category was fetched). A browser agent should open the mods index, filter the UI / GFX / menu categories, and list every UI file with download counts. This is the single biggest enumeration gap in this inventory.
- PWM download counts are visible on listing cards (views/downloads shown) — a browser agent can rank UI mods by downloads properly.
- PWM wiki Tools & Scripts page (see §4) is the authoritative tool list.

### 1.3 Big UI-adjacent names on PWM (VERIFIED via listings/showcases)

- **PYRAMID_MODS** — the leading 2K menu-UI modder (see §1.4; distributes via Patreon, not PWM).
- **MirrorballGFX, iTwistedSpartan, MJey, BIGSTUTTER** — GFX/Titantron makers whose work appears in most 2K26 showcases.
- **TheRedWolf, QUQuietTry, CleanSuds** — top arena modders by download count (arena UI-adjacent: stages, Titantrons, LED boards). Not UI proper, listed for the arena/UI boundary.
- **Prince** — arena modder (Nuketown, Rust, 2002 Raw/SD); Patreon $10/mo tier for arenas. UI-adjacent only.

### 1.4 PYRAMID_MODS (Patreon) — the #1 2K menu-UI modder

Full menu/UI overhauls for WWE 2K25, distributed as `.cak` files (drop into `mods` folder). All posts sit behind Patreon membership — **PAYWALL / BROWSER** (need a browser-task agent + a Patreon decision; tier price not confirmed in this pass — UNVERIFIED).

| Mod | Game | What changes | URL | Status |
|-----|------|--------------|-----|--------|
| **WWE 2K26 MENU UI** | 2K25 (styled after real 2K26 menu) | Custom start screen, loading screen/transition, menu UI backgrounds + tiles, legal screen, "don't try this" screen, Community Creations panels, superstar selection screen | https://www.patreon.com/PYRAMID_MODS/posts/wwe-2k26-menu-ui-152432058 | VERIFIED |
| **WWE '13 INSPIRED MENU (V1)** | 2K25 | Full menu UI overhaul incl. start screen, loading screens, superstar select; everything changed except creation-suite BGs, GM mode and Universe BGs (promised for v2) | https://www.patreon.com/PYRAMID_MODS/posts/wwe-13-inspired-144189979 | VERIFIED |
| **WWE 2K25 AEW MENU MOD (FULL UI OVERHAUL) V1** | 2K25 | Logos, start screen, loading screens, AEW intro video, superstar selection — "basically everything in the UI is changed"; needs a v1 fix .cak as well | https://www.patreon.com/PYRAMID_MODS/posts/wwe-2k25-aew-mod-144874192 | VERIFIED |
| **WWE 2K25 AJ LEE START SCREEN + LOADING SCREEN** | 2K25 | Free start-screen mod featuring AJ Lee; author takes commissions for superstar start screens / menu mods / renders | https://www.patreon.com/PYRAMID_MODS/posts/wwe-2k25-aj-lee-141620635 | VERIFIED (post text says "FREE" — whether the file itself is public or member-gated is UNVERIFIED) |

### 1.5 Other 2K26 UI-adjacent finds

| Item | Game | Cost | Scope | Pull | URL | Status |
|------|------|------|-------|------|-----|--------|
| **wr3d_network 2K26 menu mod** — SmackDown vs. Raw-style dynamic menu (HOME/PLAY/MyRISE/SHOWCASE/THE ISLAND/MYFACTION/UNIVERSE/MyGM/RINGSIDE PASS + CREATIONS/ONLINE/OPTIONS), wrestler artwork backgrounds; showcased by letsgojasko 2026-10-27 ("absolutely incredible", "reminds him of SvR"); a second showcase 2026-11-03 shows 3D wrestlers walking the menu stage in a loop | WWE 2K26 | Unknown | FULL THEME | BROWSER — no download link found in this pass; source is likely Patreon/Discord | Showcase: https://www.facebook.com/reel/1650051823201807/ and https://www.instagram.com/reel/DfA4VXshMkx/ | Showcase VERIFIED; download source UNVERIFIED |
| **5 Stars UI Removal** by BANTAM/banbantam — removes the 5-star UI + text in the top-left corner | WWE 2K26 | Patreon (tier unknown) | ELEMENT | PAYWALL/BROWSER | https://www.patreon.com/banbantam2k/posts/5-stars-ui-174101909 | VERIFIED |
| **2KDAY WWE 2K26 Mods: Premium Access** (Whop) — full pre-built modded 2K26: "custom themes, audio, entrances, movesets, GFX, and quality-of-life updates", tools/plugins, drag-and-drop; Premium $19.99, Standard gets same releases 28 days later | WWE 2K26 | $19.99 | FULL THEME (whole modded game) | PAYWALL/BROWSER | https://whop.com/2kday-mods/wwe-mods-premium-access/ | VERIFIED |
| **WWE 2K26 v1 by HADY Modder** — 200+ superstars, 95 arenas, **4 new menus**, 2K26-style theme, hacked entrances; download in pinned YouTube comment | WWE 2K26 | Free (per video) | FULL THEME (total conversion) | BROWSER (pinned-comment link) | https://www.youtube.com/watch?v=9NZymFC4q1E | VERIFIED (video description); download link UNVERIFIED |
| **How To Download Mods In WWE 2K26** (Operation Sports guide) — confirms PWM flow: free account, Steam login, download button → Google Drive; installers (Tribute/CakeView) may need Patreon | WWE 2K26 | — | DOC | DIRECT | https://www.operationsports.com/how-to-download-mods-in-wwe-2k26/ | VERIFIED |
| **WWE 2K26 FULL MODDING GUIDE** (Clipzag/YouTube) — TRIBUTE, Cakeview, SoundFactory, Wwise; belts, GFX, Titantrons, arenas, music, announcers | WWE 2K26 | — | DOC | DIRECT | https://clipzag.com/watch?v=MLbu0S2AbSE | VERIFIED |

---

## 2. SmackTalks (smacktalks.org)

The old-guard WWE 2K modding forum. Still active for 2K25 (Modding forum shows 2K25 threads: cheats/scripts, ERAS for 2K25, custom call names, match-rule modifiers). UI work here skews older (2K19-era megamods) but the **tutorials and conversion mods are the deepest UI-format documentation in the scene**. Forum is publicly readable; downloads are usually direct file links in threads (MediaFire/Google Drive) — some threads may need a free forum account to see attachments (UNVERIFIED).
Modding forum: https://smacktalks.org/forums/forum/390-modding/ (VERIFIED)
Older modding forum link also seen: https://smacktalks.org/forums/forum/331-modding/ (VERIFIED, cited in podcast show notes)

### 2.1 UI/menu mods

| Mod | Game | Cost | Scope | Pull | URL / thread | Status |
|-----|------|------|-------|------|--------------|--------|
| **"Get The F Back In 2K19!"** (TheVisitorX) — full 1998–2003 conversion: every arena replaced + **match-up screens, nameplates, locators, Show Videos, Show Themes, Universe logos**; 65+ updated movesets/entrances; install = drag .rar into game dir + Custom Character Tools 2019 | WWE 2K19 | Free | FULL THEME (era conversion incl. UI) | DIRECT/BROWSER (download link inside thread) | Via leaderboard: https://smacktalks.org/forums/leaderboard/?custom_date_start=1545652799&custom_date_end=1545652799 — direct thread URL not captured | Thread content VERIFIED; direct thread URL UNVERIFIED |
| **Golden Era Arena/Universe Mod V1.0** (TheVisitorX) — replaces every arena, **most menu screens**, many Create-a-Show/Universe logos | WWE 2K19 | Free | FULL THEME | DIRECT/BROWSER | Same leaderboard page as above | VERIFIED (description); direct URL UNVERIFIED |
| **Through the ages '91–'02 MEGAMOD v1.0 + POFO & MOVESET Library** — main-menu rework (stock renders replaced, top-right lines faded), superstar select screen (stars background), loading screen, menu GFX; all-in-one installer by TheVisitorX | WWE 2K19 | Free | FULL THEME | DIRECT/BROWSER | Via leaderboard: https://smacktalks.org/forums/leaderboard/?custom_date_start=1563278399&custom_date_end=1563278399 | VERIFIED (description); direct URL UNVERIFIED |
| **ERAS for 2K25** — thread title seen in current Modding forum index; era conversion for 2K25 (contents not inspected) | WWE 2K25 | Unknown | FULL THEME (presumed) | BROWSER | https://smacktalks.org/forums/forum/390-modding/ | Thread title VERIFIED; contents UNVERIFIED |
| **TUTORIAL: Editing the assetconv.pac file to assign titantrons in 2k19** | WWE 2K19 | Free | DOC (UI/GFX pipeline) | DIRECT | Via leaderboard page above | VERIFIED (title); direct URL UNVERIFIED |
| **Basic Texture Modding Tutorial for PC version** (WWE 2K15) — pac/pach structure, X-Packer extract/inject, texture files 0000/000C/000A; foundational doc, see §4 | WWE 2K15 (applies to 2K15–2K19 lineage) | Free | DOC | DIRECT | https://smacktalks.org/forums/topic/56165-basic-texture-modding-tutorial-for-pc-version/ | VERIFIED |

### 2.2 SmackTalks notes

- No 2K26-specific menu mod thread surfaced in this pass; the 2K26 scene has largely moved to PWM + Patreon + Discord. SmackTalks' value for the UI pull is (a) the 2K19 era-conversion UI packs and (b) the tutorial/format documentation.
- **TheVisitorX** is the key SmackTalks UI/era modder (also author of Custom Character Tools). **Smissi** and **Maze** have active 2K25 mod threads (contents not inspected — UNVERIFIED for UI relevance).

---

## 3. Nexus Mods + GameBanana (+ TekkenMods, DeviantArt)

### 3.1 Tekken 7 — TekkenMods.com is the hub (not Nexus/GameBanana)

Tekken 7's UI modding lives on **TekkenMods.com** (dedicated UI/HUD category) and **DeviantArt** (showcase + download links pointing to TekkenMods). Install = drop `.pak` into `TEKKEN 7\TekkenGame\Content\Paks\~mods`. All free. TekkenMods downloads are public (account status for downloads UNVERIFIED — treat as DIRECT, confirm with browser agent).
UI/HUD category: https://tekkenmods.com/search?category=3&sort=3 (VERIFIED)

| Mod | Creator | Game | Cost | Scope | Pull | URL | Status |
|-----|---------|------|------|-------|------|-----|--------|
| **Tekken 4 Reborn HUD [1.1 UPDATE]** — full T4 HUD recreation (lifebar, portraits, round counter, timer); 30K views / 9.1K downloads on TekkenMods; the most popular Reborn HUD | TheI3arracuda | Tekken 7 | Free | FULL THEME (HUD) | DIRECT | https://tekkenmods.com/mod/27/tekken-4… (truncated in source) / DeviantArt: https://www.deviantart.com/thei3arracuda/art/Tekken-4-Reborn-HUD-1-1-UPDATE-837196390 | VERIFIED (counts + description); full TekkenMods URL UNVERIFIED — use DeviantArt link |
| **Tekken Tag Tournament 2 Reborn HUD** — TTT2 HUD recreated with high-res textures; 16K views / 3.4K downloads | TheI3arracuda | Tekken 7 | Free | FULL THEME (HUD) | DIRECT | https://www.deviantart.com/thei3arracuda/art/Tekken-Tag-Tournament-2-Reborn-HUD-852693373 | VERIFIED |
| **Tekken Tag Tournament 2 Prologue Reborn HUD** | TheI3arracuda | Tekken 7 | Free | FULL THEME (HUD) | DIRECT | Via https://tekkenmods.com/search?keyword=tekken tag tournament 2 | VERIFIED (listing); direct mod URL UNVERIFIED |
| **Tekken 7 Reborn HUD** — 9,355 views / 2,120 downloads | TheI3arracuda | Tekken 7 | Free | FULL THEME (HUD) | DIRECT | https://tekkenmods.com/mod/526/tekken-7-reborn-hud | VERIFIED |
| **Tekken 5 Dark Resurrection Reborn HUD -UPDATE-** | TheI3arracuda | Tekken 7 | Free | FULL THEME (HUD) | DIRECT | Via UI/HUD category page | VERIFIED (listing); direct URL UNVERIFIED |
| **V a p o r w a v e H U D** — lifebar, damage indicator, frames, round counter, timer, win counter, signal bars, player/title card, healthbar lightning; 112.4K DeviantArt views; 17K views / 3.5K downloads on TekkenMods | TheI3arracuda | Tekken 7 | Free | FULL THEME (HUD) | DIRECT | https://www.deviantart.com/thei3arracuda/art/V-a-p-o-r-w-a-v-e-H-U-D-840110959 | VERIFIED |
| **Tekken 7 (PC) SPL/IT and SPL/IT 2.0 Lifebar Mod** | TheI3arracuda | Tekken 7 | Free | ELEMENT (lifebar) | DIRECT | Via UI/HUD category page | VERIFIED (listing); direct URL UNVERIFIED |
| **Tekken Reborn series (overview)** — per-game full-presentation overhauls: scoreboards, music, character select screen, outfits, announcer voice; mods exist for every previous Tekken game; Tekken 4 Reborn is the most popular | TheI3arracuda | Tekken 7 | Free | FULL THEME (presentation) | DIRECT | Overview: https://esports.gg/news/tekken-7/best-tekken-7-mods/ | VERIFIED |
| **Tekken 8 Inspired Main Menu Background Mod with/without BGM** | (not captured) | Tekken 7 | Free | ELEMENT (main menu) | DIRECT | Via UI/HUD category page | VERIFIED (listing); creator + URL UNVERIFIED |
| **TTT2 Character Panels** — 20K views / 2.1K downloads | TheRedSpider | Tekken 7 | Free | ELEMENT (character panels) | DIRECT | Via UI/HUD category page | VERIFIED (listing); direct URL UNVERIFIED |
| **HUD with SS and Command throw breaks** | (not captured) | Tekken 7 | Free | ELEMENT (HUD info) | DIRECT | Via UI/HUD category page | VERIFIED (listing); creator + URL UNVERIFIED |
| **Tekken 7 Tomio Fujisawa Character Select and Battle Icon** — char-select screen with Fujisawa's iconic franchise art | (not captured) | Tekken 7 | Free | ELEMENT (char select) | DIRECT | Overview: https://www.gamepur.com/guides/the-best-mods-for-tekken-7 | VERIFIED (description); direct URL UNVERIFIED |
| **[TK7] Hud - FULL Pink Health Bar** (Chloe-themed full HUD recolor) | SlawPro | Tekken 7 | Free | ELEMENT (HUD recolor) | DIRECT | https://www.deviantart.com/slawpro/art/TK7-Hud-FULL-Pink-Health-Bar-763502432 | VERIFIED |
| **E3 Main Menu Mod** (Tekken 7 main menu restyle; includes optional Online menu USM) | Embedded Arts (showcase) | Tekken 7 | Unknown | ELEMENT (main menu) | BROWSER | Showcase: https://www.facebook.com/permalink.php?story_fbid=pfbid0NZmFyLJ3k6GQCyStTV6DayoFrtPf3gBNn2g31va8vBPN3P691MvFSwiFmuysJuqSl&id=100082837300537 | Showcase VERIFIED; download UNVERIFIED |
| **Halo 3 HUD, Azure HUD, Tekken Mobile Lifebar, Season 2/3 Lifebar Redone, Segmented Lifebar, Transparent Health And Rounds, No Character Portraits, Japanese Ranks** — further TheI3arracuda HUD variants on DeviantArt | TheI3arracuda | Tekken 7 | Free | ELEMENT–FULL THEME (HUD) | DIRECT | DeviantArt gallery (links seen in search output, e.g. Halo 3 HUD: https://www.deviantart.com/thei3arracuda/art/Halo-3-HUD-886777081) | VERIFIED (titles + some URLs) |

**Key Tekken 7 UI modder: TheI3arracuda** — the dominant HUD modder; his Reborn series alone is a full library of swappable HUD themes (T4, T5:DR, TTT2, TTT2 Prologue, T7, Vaporwave, Halo 3, Azure, mobile). DeviantArt gallery is the reliable index; TekkenMods hosts the files.

**Tekken 7 install guides (DOC):** https://dashfight.com/news/7-great-tekken-7-mods-how-to-install-182 and https://esports.gg/news/tekken-7/best-tekken-7-mods/ (VERIFIED).

### 3.2 Tekken 8 — Nexus Mods

Tekken 8 mods are UE4 `.pak`/`.ucas`/`.utoc` files dropped into `TEKKEN 8\Polaris\Content\Paks\Mods`, or UE4SS Lua scripts in `Polaris\Binaries\Win64`. Nexus Mods downloads need a free account (LOGIN; premium = faster, optional). 850 Tekken 8 mods on Nexus.
Nexus Tekken 8 hub: https://www.nexusmods.com/tekken8/mods/top (VERIFIED)

| Mod | Creator | Game | Cost | Scope | Pull | URL | Status |
|-----|---------|------|------|-------|------|-----|--------|
| **UI – Sidestep and Throw Break HUD** — recommended sidestep + throw breaks on every character panel; #8 most-endorsed Tekken 8 file in a recent 2-week window; files from Mar 2024 (pre-DLC characters may be missing) | hnzwayora | Tekken 8 | Free | ELEMENT (HUD info) | LOGIN (Nexus) | https://www.nexusmods.com/tekken8/mods/130/ | VERIFIED |
| **Tranquility – The No Stress HUD Modifier** — UE4SS 3.0.1 Lua script: hides player data/loading-screen info, rank progress bar, promotion text, ranks, player plates, Tekken Power; streamer mode swaps player names for character names; config.lua options | (TekkenCore team) | Tekken 8 | Free | ELEMENT (HUD toggles) | LOGIN (Nexus) | https://www.nexusmods.com/tekken8/mods/177 | VERIFIED |
| **Tekken Hud Disabler** — UE4SS Lua: hides whole gameplay HUD, battle messages, or guide text; for clean screenshots/replays | Koenji | Tekken 8 | Free | ELEMENT (HUD toggles) | LOGIN (Nexus) | Via roundup: https://howtovideogame.com/tekken-8-best-mods/ | VERIFIED (description); direct Nexus URL UNVERIFIED |
| **No HUD Version Number** — hides version number above round timer everywhere (game option only works in Practice); 21 downloads, Oct 2026 | deluxillo | Tekken 8 | Free | ELEMENT | LOGIN (Nexus) | https://www.nexusmods.com/tekken8/mods/1258?tab=description | VERIFIED |
| **No-Splash** — removes startup splash screen (v0.2, Mar 2026) | (not captured) | Tekken 8 | Free | ELEMENT | LOGIN (Nexus) | Via roundup: https://howtovideogame.com/tekken-8-best-mods/ | VERIFIED (description); direct URL UNVERIFIED |
| **Devil Jin HUD icon (Chapter 13 version)** — single HUD icon swap | (not captured) | Tekken 8 | Free | ELEMENT | LOGIN (Nexus) | Via https://www.nexusmods.com/tekken8/mods/?tags_yes%5B0%5D=1031 | VERIFIED (listing); creator + URL UNVERIFIED |
| **Tekken 7 Style Notations for Tekken 8** (PS/Xbox/1234 button notation) | (not captured) | Tekken 8 | Free | ELEMENT (UI notation) | DIRECT/LOGIN | Via TekkenMods UI/HUD category | VERIFIED (listing); URL UNVERIFIED |
| **Enhanced Tekken 8 Visuals** — most-endorsed Tekken 8 mod; post-processing cleanup (not UI proper, but affects UI legibility/brightness) | (not captured) | Tekken 8 | Free | TOOL/visual | LOGIN (Nexus) | Via https://www.nexusmods.com/tekken8/mods/top | VERIFIED |

**Tekken 8 roundups (DOC):** https://howtovideogame.com/tekken-8-best-mods/ (50 mods, Nov 2026) and https://bandurart.com/the-ultimate-guide-to-tekken-8-mods/ (VERIFIED).

### 3.3 Yakuza / Like a Dragon — Nexus Mods

Dragon Engine games pack UI into `.par` archives (notably `ui.yazawa.<lang>.par` per language). Mods install via **Shin Ryu Mod Manager (RMM)** — drag the mod into the `mods` folder — or by direct `.par` replacement. Nexus LOGIN required. The Yakuza modding Discord (https://discord.gg/nJgNaXu, cited in the Steam Yakuza 0 modding guide) is the live community hub — BROWSER/Discord-gated.

| Mod | Game | Cost | Scope | Pull | URL | Status |
|-----|------|------|-------|------|-----|--------|
| **Infinite Wealth-styled HUD** — "Makes the HUD and UI more akin to Infinite Wealth"; 5.8 MB; updated Jan/Apr 2026 | Yakuza: Like a Dragon (Y7) | Free | FULL THEME (HUD/UI) | LOGIN (Nexus) | Listing: https://www.nexusmods.com/games/yakuzalikeadragon/mods?categoryName=Miscellaneous | VERIFIED (listing); direct mod URL UNVERIFIED |
| **Infinite Wealth-styled HUD** by Scorpivan — battle HUD restyled to Infinite Wealth; Azure Dragon compatible; 521 downloads; 521 KB; Mar 2026 | Yakuza Kiwami 3 & Dark Ties | Free | FULL THEME (battle HUD) | DIRECT (1Mod mirror) / LOGIN (Nexus original) | Mirror: https://www.1mod.com/en/mods/infinite-wealth-styled-hud | VERIFIED |
| **4K UI** — vanilla UI is mostly 900p; forces UI to 4K standards; all languages; 3.3 GB; 3.7k downloads; Dec 2025 mod-of-the-month | Like a Dragon: Pirate Yakuza in Hawaii | Free | FULL THEME (UI upscale) | LOGIN (Nexus) | Listing: https://www.nexusmods.com/likeadragonpirateyakuzainhawaii/mods/motm | VERIFIED (listing); direct mod URL UNVERIFIED |
| **Proper Ultrawide (for all Languages)** by SnowiestAngeman — per-language `ui.yazawa.<lang>.par` UI files; shows exactly where the UI lives per language | Yakuza: Like a Dragon | Free | ELEMENT (UI layout) + DOC | LOGIN (Nexus) | https://www.nexusmods.com/yakuzalikeadragon/mods/30?tab=files | VERIFIED |
| **Title screen logo + assets HD recreation** (AI upscaling) | Yakuza: Like a Dragon | Free | ELEMENT (title screen) | LOGIN (Nexus) | Listing: https://www.nexusmods.com/games/yakuzalikeadragon/mods?categoryName=Miscellaneous | VERIFIED (listing); direct URL UNVERIFIED |
| **ShaderToggler HUD & Effects toggles** (multiple Dragon Engine titles) | Y6 / Y7 / Pirate Yakuza | Free | ELEMENT (HUD toggles) | LOGIN (Nexus) | Listings above | VERIFIED (listing); direct URLs UNVERIFIED |
| **Removes various advertisements from the in-game UI** | Like a Dragon: Pirate Yakuza in Hawaii | Free | ELEMENT | LOGIN (Nexus) | https://www.nexusmods.com/games/likeadragonpirateyakuzainhawaii/mods?tags_yes%5B%5D=1079&tag=User%20Interface | VERIFIED (listing); direct URL UNVERIFIED |
| **Full Thai translation** (menus, jobs, item/skill names — full UI text replacement; drag-and-drop, no installer) | Yakuza: Like a Dragon | Free | FULL THEME (UI text) | LOGIN (Nexus) | Listing above | VERIFIED (listing); direct URL UNVERIFIED |

**Yakuza UI Nexus tag pages (for browser enumeration):** User Interface tag — https://www.nexusmods.com/games/likeadragonpirateyakuzainhawaii/mods?tags_yes%5B%5D=1079&tag=User%20Interface (VERIFIED).

### 3.4 WWE 2K25 — Nexus Mods (small but real UI presence)

| Mod | Game | Cost | Scope | Pull | URL | Status |
|-----|------|------|-------|------|-----|--------|
| **WWE 2K25 WYATT SICKS EDITION** — custom boot + main menu; install = drop to bake data folder, bake | WWE 2K25 | Free | FULL THEME (boot + menu) | LOGIN (Nexus) | https://www.nexusmods.com/wwe2k25/mods/7/ | VERIFIED |
| **WWF Microphones** — Attitude Era mics; also changes the UI in weapon selection and match cards | WWE 2K25 | Free | ELEMENT (UI text/icons) | LOGIN (Nexus) | Via https://www.nexusmods.com/wwe2k25/mods/top | VERIFIED (listing); direct URL UNVERIFIED |
| **WWE Production Reshade / wwe 2k25 beatle's reshade** — top-endorsed visual mods (presentation, not UI) | WWE 2K25 | Free | TOOL/visual | LOGIN (Nexus) | https://www.nexusmods.com/wwe2k25/mods/top | VERIFIED |

Note: Nexus 2K25 mod pages confirm the install path — **Cakehook (free, from Pro Wrestling Mods Patreon)**, `.cak` files into `WWE 2K25\mods` (VERIFIED from mod descriptions).

### 3.5 GameBanana — mostly NOT the place for these games

- **No Tekken 7, Yakuza, WWE 2K, Def Jam, or Urban Reign UI mods surfaced on GameBanana in this pass.** GameBanana's fighting-game UI work is concentrated in **Super Smash Bros. Ultimate** mods, where UI is bundled with character/stage mods (e.g. Heihachi Mishima T7 Gi for SSBU incl. UI; Brimstone and Fire Tekken 7 stage for SSBU incl. UI; Rainbow Hair Kazuya incl. UI). GameBanana downloads require login ("Login or Sign up to access this!").
- SSBU examples (UI-inclusive, for reference only — Smash UI, not a target game): https://gamebanana.com/mods/464201, https://gamebanana.com/mods/347777, https://gamebanana.com/mods/386697 (VERIFIED).
- **Verdict:** GameBanana is low priority for the Bannon UI pull. Absence of a Tekken/Yakuza section is UNVERIFIED (not exhaustively checked) — a browser agent could confirm in one pass.

### 3.6 Fire Pro Wrestling World — Steam Workshop + PWGR/Carlzilla (PC)

Fire Pro's UI modding is **framework-level, not theme packs**: there is no known library of full menu/HUD reskins. The value is the mod framework + arena/texture databases.

| Item | Game | Cost | Scope | Pull | URL | Status |
|------|------|------|-------|------|-----|--------|
| **PWGR (Pro Wrestling Game Revolution)** by Mike DG — modding framework/patcher: modular UI control-panel framework for organizing mod interfaces, QoL (faster wrestler select, transfer-list improvements, demo control, green-screen mode, WWE-style submission system); C#/.NET assembly patching | Fire Pro Wrestling World | Free | TOOL (UI framework) | DIRECT (project page; download via Discord/Steam guide links) | https://www.mikedg.com/projects/pwgr/ | VERIFIED |
| **Carlzilla's Mod Suite / ModPack** — Blood Mod, Tag Team Name Mod, More Match Options (pop-up options window), Referee Blood Fix, Weapon Count/Choice, **Ring Mat Database** (swap ring textures without texture replacement), Theme Music Database, Camera AI, Booking Mod, Multi-Moveset Editor | Fire Pro Wrestling World | Free | TOOL + ELEMENT (UI windows, ring textures) | BROWSER — distributed via Carlzilla Discord `#release-version-download-links` (invite https://discord.gg/f3VKXDP per Steam guide — may be expired, UNVERIFIED) | Install guide: https://steamcommunity.com/sharedfiles/filedetails/?id=2535904170 ; suite description: https://www.ewbattleground.com/topic/98041-fire-pro-wrestling-world/page/21/ and https://www.scflfirepro.com/fire-pro-wrestlling-world-mods-carlzilla-suite/ | VERIFIED (guide + descriptions); Discord invite UNVERIFIED |
| **Parts Craft DLC** (official) — export wrestler part data, edit images, share on Steam Workshop as custom parts; layout templates on the official homepage | Fire Pro Wrestling World | Paid DLC | TOOL (official part/UI editing) | GAME (Steam) | https://store.steampowered.com/app/1120550 | VERIFIED |
| **Steam Workshop** — edit wrestlers, rings, belts, custom parts; UI-adjacent via custom ring-mat logos and referee/belt art; no standalone UI-theme category found | Fire Pro Wrestling World | Free (needs game) | ELEMENT | GAME (subscribe) | https://store.steampowered.com/app/564230/Fire_Pro_Wrestling_World/ | VERIFIED (game page); no UI-theme category = UNVERIFIED absence |

### 3.7 Def Jam: Fight for NY — Thunderstore (recomp mod scene)

A native PC recomp exists and ships a curated mod catalogue. **This is the single richest Def Jam UI source: a complete HD menu/UI texture pack, 1,787 PNGs, freely downloadable.**

| Item | Game | Cost | Scope | Pull | URL | Status |
|------|------|------|-------|------|-----|--------|
| **HD Menus and UI** by Vlad Yanhursky / vyanhursky — restored menus, UI text, fighter name banners, loading backgrounds, HUD, widescreen backgrounds; 4:3–32:9; **1,787 PNG files, 1,565 native texture mappings, 80 widescreen registrations**; 616 MB; v1.7.3; AI-assisted restoration (OpenAI ImageGen) + manual review; original contributions CC BY-NC 4.0; requires Def Jam Recompiled 0.12.1+ | Def Jam: Fight for NY (Recompiled) | Free | FULL THEME (menus + HUD) | DIRECT (Thunderstore page; manual download = extract `menu-ui-hd-wide-v1-7-1` into `mods` folder) — login requirement UNVERIFIED | https://thunderstore.io/c/def-jam-fight-for-ny-recompiled/p/DefJamRecompiled/HD_Menus_and_UI/ | VERIFIED |
| **Def Jam: Fight for NY — Recompiled** (vyanhursky) — native Windows/macOS/Linux port (Xbox recomp); v1.2.0 adds Fighter Mod Support, Thunderstore mods in-launcher; HD Fighters + HD Fighter Portraits packs also in catalogue; needs own USA Xbox dump | Def Jam: Fight for NY | Free (needs own game dump) | TOOL (platform) | DIRECT (GitHub releases) | https://github.com/vyanhursky/DefJamFFNY-recomp and https://vyanhursky.github.io/DefJamFFNY-recomp/ | VERIFIED |
| **Fighter Workshop 0.3.0** — make custom fighter packs (selector art, names, loading/results screens, team portraits) | Def Jam: Fight for NY (Recompiled) | Free | TOOL (UI-adjacent creation) | DIRECT (GitHub) | Via https://github.com/vyanhursky/DefJamFFNY-recomp/releases | VERIFIED (mentioned in release notes); direct URL UNVERIFIED |

### 3.8 Urban Reign — recomp + Redux mod (no Nexus/GameBanana presence found)

| Item | Game | Cost | Scope | Pull | URL | Status |
|------|------|------|-------|------|-----|--------|
| **Urban Reign — PC Port (urban-reign-recomp)** by thiagordsfx — PS2 static recomp: 60 FPS, 16:9, 1x–8x res, **HD texture packs (PCSX2 format)** in `game\textures\SLUS-21209\replacements`, DLL mods + `.pnach`, mod SDK (`modsdk`), CoopTool; v1.4.1; needs own US PS2 ISO (SLUS-21209) | Urban Reign (PS2) | Free (needs own ISO) | TOOL (platform + texture-pack pipeline) | DIRECT (GitHub) | https://github.com/thiagordsfx/urban-reign-recomp | VERIFIED |
| **Urban Reign Enhanced HD Textures Pack** — PCSX2-format replacement textures (includes UI/HUD textures if dumped — contents UNVERIFIED) | Urban Reign | Free | ELEMENT–FULL THEME (textures) | DIRECT (linked from recomp README) | Via recomp repo above | Existence VERIFIED; contents + direct URL UNVERIFIED |
| **Urban Reign Redux** by Jasonafex — "all new urban expansion": **updated HUD**, better camera, improved animations, expanded roster (Tekken characters in Urban Reign), story stages playable in multiplayer; showcased Oct 2026 (190 likes, jaromatrix presents website) | Urban Reign (PS2) | Unknown | FULL THEME (HUD + roster) | BROWSER — download via the mod's website; no direct link captured | Showcase: https://www.facebook.com/Avin96meitei/posts/pfbid0LMSWsVZZPXVi3KiSsh5jySNqtsuAdenRMMEHMcPchnccn9nbXKKX6Gahug4gcMwSl and https://www.facebook.com/reel/1449218100473276/ | Showcase VERIFIED; download source UNVERIFIED |

---

## 4. Xentax / ZenHAX + TCRF — file formats & extraction ("how to pull it")

### 4.1 WWE 2K formats & tools (the UI lives in `.pac`/`.pach` + `.jsfb` + `.cak`)

| Resource | What it documents / does | URL | Status |
|----------|--------------------------|-----|--------|
| **PWM Wiki — Tools & Scripts** (the master list) | **ARC Tool (Grix)** — recursive archive I/O for WWE games: supports all known PAC versions, inject/extract (OODLE/ZLIB), create SHDC/EPK8/texture archives, mass-extract whole directories, 0014 texture extraction with auto-naming. **CakeTools (HanleysFramer)** — view/import/extract 2K22–23 files (required for any file changes). **Data Editor (Caveman)** — POFO/MOVESET/TEAM_INFO/ATTIRE_NAMES. **Custom Character Tools / CCT (TheVisitorX)** — install characters, titantrons, renders. **WrestleMINUS (Pozzum)** — PAC/SHDC/BIN, 2K19–20, OODLE decompression. **X-Packer / X-Rey (Tekken57)** — commercial; PAC/PACH/HSPC/SDHC extract/inject, ZLIB/OODLE; X-Rey injects facial anims, manipulates shaders. **YOBJ 3ds Max Importer (Xentax, Tekken57)** — YOBJ/JBOY models with bone weights. | https://wiki.prowrestlingmods.io/books/tools-scripts/export/html | VERIFIED |
| **SmackTalks Basic Texture Modding Tutorial** | pac = cupboard, pach = drawers; wrestler pacs in `pac\ch`; ring attire ends "2", entrance "4"; remove/rename `plistWin32.arc` first; X-Packer open pac → extract pach → files: 0000 = model, 000C/000A = textures | https://smacktalks.org/forums/topic/56165-basic-texture-modding-tutorial-for-pc-version/ | VERIFIED |
| **TRIBUTE** (free tool, 2K24→2K26) | Automates getting modded content into the game; character wizard, alt-attire slots, renders/profile data, no Cheat Engine; v1.010 Google Drive link in SmackTalks leaderboard post; updates on X @Tribute2K; PWMods Discord for help | SmackTalks leaderboard (link inside): https://smacktalks.org/forums/leaderboard/?custom_date_start=1718452799&custom_date_end=1718452799 | VERIFIED (description + Drive link seen); current version UNVERIFIED |
| **Cakehook** | Free loader for 2K25 `.cak` mods; from Pro Wrestling Mods Patreon; `.cak` files go in `WWE 2K25\mods` | Referenced on Nexus 2K25 mod pages, e.g. https://www.nexusmods.com/wwe2k25/mods/16/ | VERIFIED (referenced); direct download URL UNVERIFIED |
| **Cakeview / SoundFactory / Wwise** | 2K26 modding toolchain (GFX, sound); per the 2K26 full modding guide | https://clipzag.com/watch?v=MLbu0S2AbSE | VERIFIED |
| **MusicListEditor / ARC--Multipurpose-I-O-Tool** (GitHub, via awesome-game-file-format-reversing) | MusicList.jsfb editor (2K23/2K24); recursive archive I/O tool (PAC/texture/muscle/mask) with one-click injection | https://velocityra.github.io/awesome-game-file-format-reversing/games/0-9-a/ | VERIFIED (index listing); repo URLs UNVERIFIED |
| **fileinfo.com .PAC entry** | PAC = Yuke's WWE 2K archive (audio, animations, textures, models); open with PAC Editor or rePac | https://fileinfo.com/extension/pac | VERIFIED |
| **Xentax/ZenHAX WWE 2K threads** | No single canonical WWE 2K thread surfaced in this pass; Xentax is credited on the YOBJ importer and the community points to "WWE 2K__ games (though that one you need to pay for apparently)" — i.e. X-Packer/X-Rey are the paid route. ZenHAX search for WWE 2K scripts is a browser-agent task. | — | UNVERIFIED (no direct thread URL captured) |

**Where the 2K UI lives (best current understanding, from the sources above + the Bannon program's own notes):** menu/HUD textures are inside `.pac`/`.pach` archives (texture file IDs like 000C/000A in older games; 0014 texture extraction in ARC Tool); 2K22+ UI is increasingly `.jsfb`-driven (e.g. `CAS_Screens.jsfb`, `charactermapping.jsfb`, `facetextures.jsfb`, `charprofiletable.roster.jsfb`); 2K25/2K26 mods ship as `.cak` files loaded by Cakehook. Exact UI archive paths per game are a browser-agent / extraction-lane task — mark UNVERIFIED beyond this.

### 4.2 Tekken 7/8 formats & tools

| Resource | What it documents / does | URL | Status |
|----------|--------------------------|-----|--------|
| UE4 `.pak` modding (T7) | Drop `.pak` in `TekkenGame\Content\Paks\~mods`; HUD textures are cooked UE4 assets — extract/repack with standard UE4 tooling (umodel/FModel). No Tekken-specific format doc needed beyond UE4. | Guides: https://dashfight.com/news/7-great-tekken-7-mods-how-to-install-182 | VERIFIED |
| UE4 `.pak`/`.ucas`/`.utoc` + UE4SS Lua (T8) | `.pak` trio in `Polaris\Content\Paks\Mods`; Lua HUD scripts via UE4SS 3.0.1 in `Polaris\Binaries\Win64` + `mods.txt` entry | https://www.nexusmods.com/tekken8/mods/177 | VERIFIED |
| ZenHAX QuickBMS | General archive extraction; QuickBMS + game scripts is the standard first step for any packed format (cited across ZenHAX Yakuza threads) | https://zenhax.com/viewtopic.php@t=11423.html (Yakuza Kiwami 2 QuickBMS example) | VERIFIED |

### 4.3 Yakuza / Dragon Engine formats & tools

| Resource | What it documents / does | URL | Status |
|----------|--------------------------|-----|--------|
| **Gibbed.Yakuza0** | Unpack/pack `.par` archives: `Gibbed.Yakuza0.Unpack.exe <file.PAR>`; drag unpacked folder onto Pack.exe to repack | https://github.com/gibbed/Gibbed.Yakuza0 (cited in Steam guide + ZenHAX) | VERIFIED (cited); repo live status UNVERIFIED |
| **ParManager / pxdArchiverCE / Sakazuki / LibARMP / reARMP** | PAR archive tools, PXD archives, Kiwami 2 files, ARMP `.bin` import/export | Index: https://velocityra.github.io/awesome-game-file-format-reversing/games/s/ | VERIFIED (index); repo URLs UNVERIFIED |
| **Yakuza 0 modding info-dump (Steam guide)** | `.par` unpack (QuickBMS PARC plugin or Gibbed), `.cpk` audio (CriPakTools), `.usm` video, text in `boot.par` (`explanation_main_scenario.bin_c`), movesets in `fighter_command.cfc`; Discord https://discord.gg/nJgNaXu | https://steamcommunity.com/sharedfiles/filedetails/?l=japanese&id=1464174627 | VERIFIED |
| **ZenHAX Yakuza 0 PC Text Tools thread** | Kaplas translation app: extracts `.par`, edits text + images (DDS), rebuilds `.par`; gamepad-warning screen at `media\data\pausepar_e\pause.par\picture\firstload\2d_gamepad_warning.dds` — i.e. **pause/menu UI art lives in `pause.par`**; font in `font.par` | https://zenhax.com/viewtopic.php@t=9324&start=20.html | VERIFIED |
| **ZenHAX Yakuza Kiwami 2 QuickBMS .dds thread** | `.dds` textures are DX10-compressed; Intel Texture Works Plugin for Photoshop / Paint.NET DDS plugin to view/edit | https://zenhax.com/viewtopic.php@t=11423.html | VERIFIED |
| **Shin Ryu Mod Manager (RMM)** | The Yakuza mod manager: drop mod into `mods` folder; MS Store/Game Pass workaround installer exists for Pirate Yakuza/Kiwami 2 | Referenced on Nexus listings, e.g. https://www.nexusmods.com/likeadragonpirateyakuzainhawaii/mods/motm | VERIFIED (referenced); direct URL UNVERIFIED |
| **UI file layout (Dragon Engine)** | Per-language UI: `ui.yazawa.<lang>.par` (Y7); pause UI: `pause.par`; fonts: `font.par`; title/logo assets inside the UI pars | Nexus mod pages + ZenHAX threads above | VERIFIED |

### 4.4 TCRF (The Cutting Room Floor)

- **TCRF was taken offline in August 2026 following a denial-of-service attack** (per Wikipedia, checked this pass). Its 23,100-article archive of unused content — including unused menu/HUD graphics per game — may be back up or mirrored, but **live status is UNVERIFIED as of 2026-11-20**. A browser agent should check https://tcrf.net/ directly and, if live, pull the WWE 2K / Tekken / Yakuza / Def Jam / Urban Reign pages for unused UI art.
- Related: Data Crystal (datacrystal.tcrf.net) hosts per-game notes pages with menu/text research (example seen: Body Harvest notes). Same availability caveat.
- VGC's 2K22 cut-content report (WhatsTheStatus findings: cut Showcase menu image Rey vs. Liger, Firefly Funhouse arena, MyFaction card art) shows the class of unused UI art TCRF-style research surfaces: https://www.videogameschronicle.com/news/cut-wwe-2k22-content-reveals-bray-wyatt-outdated-attires-an-extra-showcase-match-and-more/ (VERIFIED).

### 4.5 Other format/tool indexes

| Resource | What it is | URL | Status |
|----------|-----------|-----|--------|
| **awesome-game-file-format-reversing** (velocityra) | Curated per-game index of extractors/repackers/editors — WWE 2K section (0-9/A page) + Sega/RGG section (S page) are the two relevant pages | https://velocityra.github.io/awesome-game-file-format-reversing/games/0-9-a/ and https://velocityra.github.io/awesome-game-file-format-reversing/games/s/ | VERIFIED |
| **VG Resource forums** | General model/texture ripping guidance; points to xentax/zenhax/vg-resource per game; umodel for UE games | https://archive.vg-resource.com/showthread.php?tid=30237&pid=627077&mode=threaded | VERIFIED |

---

## 5. Fan-made UI — brief catalog

### 5.1 MUGEN / Ikemen GO screenpacks (itch.io + web)

MUGEN's whole UI is a swappable **screenpack** (title, select, versus, lifebar, fonts — all plain-text `.def` + sprite files). This is the closest existing model to Bannon's "swappable UI themes" idea, and the cheapest UI art to study/imitate: everything is open, documented, and free.

| Item | What it is | Cost | Scope | Pull | URL | Status |
|------|-----------|------|-------|------|-----|--------|
| **Energy WebMUGEN 2.0** by energyjp — full MUGEN in the browser (Ikemen GO); drop in characters, stages, music, **whole screenpacks (themes)**; Mod Studio; online netplay | MUGEN engine + screenpack system | Free | TOOL + FULL THEME (screenpacks) | DIRECT (itch.io, play in browser) | https://energyjp.itch.io/energy-webmugen | VERIFIED |
| **EvE -Infinity- MUGEN** by ShaxerTakkuY — total reconstruction on the LEGACY 1.1 screenpack; 1,200+ chars, 366+ stages; freely moddable, "use as start for custom fighting games" | MUGEN screenpack/game | Free | FULL THEME | DIRECT (itch.io) | https://shaxertakkuy.itch.io/mugen-infinity | VERIFIED |
| **MUGEN Hyper Edition v1.4** by hyperk2 — 147 chars, 275 stages; custom screenpack | MUGEN game | Free | FULL THEME | DIRECT (itch.io) | https://hyperk2.itch.io/mugenhyperedition | VERIFIED |
| **BROK MUGEN** by Slashter — MvC-style fan fighter; includes John Cena as a hyena wrestler guest; Fighter Factory 3 bundled | MUGEN game | Free | FULL THEME | DIRECT (itch.io) | https://slashter.itch.io/brok-mugen | VERIFIED |
| **itch.io MUGEN tag** — dozens of screenpacks + fan fighters (One Piece, JoJo, JJK, Sonic, etc.); "basic Screen pack that you can change" entries exist | Screenpack index | Free | FULL THEME | DIRECT (itch.io) | https://itch.io/games/new-and-popular/tag-mugen | VERIFIED |
| **Ikemen GO** (open-source MUGEN-compatible engine) — the engine behind WebMUGEN/BROK; screenpack format is the reference implementation for swappable fighting-game UI | Engine | Free / open source | TOOL | DIRECT (GitHub) | https://github.com/ikemen-engine/Ikemen-GO/releases/ (cited on BROK page) | VERIFIED (cited); repo URL as cited |

### 5.2 Wrestling Revolution 3D (MDickie) total-conversion mods — WR3D "2K26" mods

A huge, fast-moving scene reskins MDickie's Wrestling Revolution 3D with 2K-style menus, loading screens, rosters, and arenas. UI value: complete phone-first wrestling-game menu/loading-screen sets, built for mobile. Downloads run through **link shorteners (arolinks, shrinkme) → MediaFire** — browser-agent territory, and shortener links rot fast.

| Item | What it is | Cost | Scope | Pull | URL | Status |
|------|-----------|------|-------|------|-----|--------|
| **WR3D 2K26 LAST WISH MOD** (455 MB) — updated 2K26 roster, realistic textures, **brand new loading screen & main menu**; mod base @3D LEAD | WR3D total conversion | Free | FULL THEME | BROWSER (shortener → MediaFire) | https://www.youtube.com/watch?v=UjVrA04d8PQ | VERIFIED (video); download links UNVERIFIED (shorteners) |
| **WR3D 2K26 RD LAST TIME** (320 MB) — same feature set; mod base @ReshaiylDanger | WR3D total conversion | Free | FULL THEME | BROWSER (shortener → MediaFire) | https://www.youtube.com/watch?v=_gKSmvePkF4 | VERIFIED (video); links UNVERIFIED |
| **WR3D 2K26 V4 BY LEAD** — Android 16 special; MediaFire via blogspot | WR3D total conversion | Free | FULL THEME | BROWSER | https://www.youtube.com/watch?v=lS8vKUqRX5Y ; blog: https://wr3dleadmods.blogspot.com/ | VERIFIED (video); links UNVERIFIED |
| **WR3D 2K26 V.2 BY LGWR3D / WrestleMania Vegas** — main menu (PLAY/UNIVERSE/OPTIONS), match setup screen, roster select across promotions (SD, RAW, TNA, NJPW, AEW, NXT, UFC, ROH) | WR3D total conversion | Free | FULL THEME | BROWSER | Showcase: https://www.facebook.com/eagle.thunda/posts/pfbid05MNsRbhRn4NLXe1c5ZfGPsCF1d66TKu2Kz3KT2kDSHxTjFw7GiRn6N4dUhctf8Npl | VERIFIED (showcase); download UNVERIFIED |
| **WR3D WWE 2K26 (WR3D YEET)** — loading screen, menu, textures, rosters, arenas, moves, taunts, match types | WR3D total conversion | Free | FULL THEME | BROWSER | https://www.facebook.com/permalink.php?story_fbid=pfbid02jYvXDc2RhQuWwajuXEogVoB532vxwGeFT37twMEv3wGXP1SAN4Wi28DShL78CnUfl&id=61577599263804 | VERIFIED (promo); download UNVERIFIED |

### 5.3 PSP-era fan remakes / total conversions

| Item | What it is | Cost | Scope | Pull | URL | Status |
|------|-----------|------|-------|------|-----|--------|
| **WWE 2K25 – GENESIS V-0.5** by Born For Gamers — PSP ISO mod: **2K25 hacked menu mod with Titantron transition effects**, new hacked moves, arenas with live fans, on-screen texts changed | PSP mod (PPSSPP) | Free | FULL THEME | BROWSER (MediaFire/DLUpload links on blogspot) | http://bornforgamer.blogspot.com/2025/04/WWE-2K25-GENESIS-V05-ISO-PSP-FOLDER.html | VERIFIED (blog text); links UNVERIFIED |
| **WWE 2K14 PC Recomp** by itsbybanshee (GitHub) — native PC recomp of 2K14 with launcher: **mods (wrestlers, arenas, menus, videos, sounds) with per-mod on/off switch**, mouse support in menus, custom logos/music; needs own X360 files | Recomp + launcher UI | Free (needs own game) | TOOL + FULL THEME (menu mod support) | DIRECT (GitHub) | https://github.com/itsbybanshee/wwe2k14-pc | VERIFIED |
| **WWE 2K15 PC** by iMrBurn (GitHub, GPL-3.0) — unofficial PC port, native Vulkan renderer, launcher, **mods work from ISO**; docs/MODS.md | Recomp + launcher UI | Free (needs own game) | TOOL | DIRECT (GitHub) | https://github.com/iMrBurn/wwe2k15-pc/releases | VERIFIED |

### 5.4 Fan-made UI — gaps

- **No dedicated itch.io wrestling-game UI pack** (e.g. a standalone wrestling HUD/menu asset pack) surfaced in this pass. itch.io's wrestling content is mostly full MUGEN games and WR3D-adjacent mobile mods. A browser agent could search itch.io tags `wrestling` + `game-assets`/`gui` to confirm — marked as a follow-up, not a finding.
- **Fan remakes of classic wrestling UIs** (No Mercy, SvR, Here Comes the Pain menu recreations as standalone web/Unity projects) did not surface in this pass — UNVERIFIED absence; worth one targeted search by the follow-up agent.

---

## 6. YouTube mod showcases (watch first, then pull)

| Showcase | What it shows | URL | Status |
|----------|--------------|-----|--------|
| letsgojasko — wr3d_network 2K26 menu mod (Oct 27 + Nov 3, 2026) | Full 2K26 menu walkthrough, SvR-style | https://www.facebook.com/reel/1650051823201807/ (FB mirror; IG: https://www.instagram.com/reel/DfA4VXshMkx/) | VERIFIED |
| HADY Modder — WWE 2K26 v1 global release | 4 new menus, 2K26-style theme | https://www.youtube.com/watch?v=9NZymFC4q1E | VERIFIED |
| PYRAMID_MODS menu previews (linked from Patreon posts) | WWE '13 / AEW / 2K26 menu overhauls in motion | Via Patreon posts in §1.4 | VERIFIED (posts reference video previews); video URLs UNVERIFIED |
| WR3D 2K26 mod showcases (LAST WISH / RD LAST TIME / V4 BY LEAD) | Mobile menu + loading-screen sets | §5.2 URLs | VERIFIED |
| The Tim Zabriskie Show — modded 2K25 chaos / 2K24 TIMMYMANIA | Modded 2K gameplay incl. PWMods arenas; links SmackTalks + PWM in show notes | https://creators.spotify.com/pod/profile/timzshow/episodes/OK-FINE-I-SPLURGED--WWE-2k22-Gameplay-e1fi8no | VERIFIED |
| GamerzZone19 — 3MB Full Tag Entrance w/ Graphics & Theme (2K26) | Custom match graphics / GFX in action | https://cyberspaceandtime.com/WWE-2K26-3MB-FULL-TAG-ENTRANCE-VICTORY-MOTION-W-GRAPHICS-THEME-SONG-PC-MOD-sBMvlUl2qWhabzu9dWxPkg-LrEuvfDdww.htm | VERIFIED |

---

## 7. Top 10 most valuable UI mods/packs to pull

Ranked by (a) completeness as a swappable theme, (b) pullability, (c) uniqueness for Bannon.

| Rank | Item | Game | Why it matters | Cost / Pull | URL |
|------|------|------|---------------|-------------|-----|
| 1 | **HD Menus and UI** (vyanhursky) | Def Jam: FFNY (Recompiled) | The only complete, freely downloadable, fully enumerated menu+HUD texture set in this inventory: 1,787 PNGs, 1,565 mappings, 4:3–32:9, CC BY-NC 4.0 on the new work. A ready-made Def Jam UI theme. | Free / DIRECT (Thunderstore) | https://thunderstore.io/c/def-jam-fight-for-ny-recompiled/p/DefJamRecompiled/HD_Menus_and_UI/ |
| 2 | **PYRAMID_MODS WWE 2K26 MENU UI** (for 2K25) | WWE 2K25 | The most complete modern 2K menu overhaul: start, loading, menu BGs/tiles, legal, CC panels, superstar select — all in one `.cak`. The reference 2K26-style theme. | Patreon / PAYWALL+BROWSER | https://www.patreon.com/PYRAMID_MODS/posts/wwe-2k26-menu-ui-152432058 |
| 3 | **PYRAMID_MODS WWE '13 INSPIRED MENU V1** | WWE 2K25 | Same author, full overhaul in the WWE '13 style — a second, visually distinct 2K theme from one source. | Patreon / PAYWALL+BROWSER | https://www.patreon.com/PYRAMID_MODS/posts/wwe-13-inspired-144189979 |
| 4 | **PYRAMID_MODS AEW MENU MOD V1 (FULL UI OVERHAUL)** | WWE 2K25 | Full AEW-branded UI: logos, start, loading, intro video, superstar select. The only complete non-WWE promotion theme found. | Patreon / PAYWALL+BROWSER | https://www.patreon.com/PYRAMID_MODS/posts/wwe-2k25-aew-mod-144874192 |
| 5 | **Tekken Reborn HUD series** (TheI3arracuda) — T4, T5:DR, TTT2, TTT2 Prologue, T7 | Tekken 7 | Five complete era HUD themes from one author, free, direct download, huge download counts (T4: 9.1K). The template for "one HUD, many eras" in Bannon. | Free / DIRECT | Start: https://www.deviantart.com/thei3arracuda/art/Tekken-4-Reborn-HUD-1-1-UPDATE-837196390 ; hub: https://tekkenmods.com/search?category=3&sort=3 |
| 6 | **Attitude Edition UI Menu Pack** | WWE 2K26 | The only free, directly-listed full menu theme for 2K26 itself, on PWM; author offers PSD sources. Attitude Era / THQ styling. | Free / LOGIN (PWM) | https://prowrestlingmods.io/file/20260519203740390 |
| 7 | **wr3d_network 2K26 menu mod** | WWE 2K26 | The most talked-about 2K26 menu mod (Oct–Nov 2026 showcases); SvR-style dynamic menus + animated 3D wrestler menu stage. Highest buzz, but download source not yet found. | Unknown / BROWSER | Showcase: https://www.instagram.com/reel/DfA4VXshMkx/ |
| 8 | **"Get The F Back In 2K19!" + Golden Era** (TheVisitorX) | WWE 2K19 | Complete era UI: match-up screens, nameplates, locators, show themes, Universe logos, menu screens. The deepest Attitude/Golden Era UI set in the scene. | Free / DIRECT-or-BROWSER (thread links) | Via https://smacktalks.org/forums/leaderboard/?custom_date_start=1545652799&custom_date_end=1545652799 |
| 9 | **Infinite Wealth-styled HUD** (Scorpivan) + **4K UI** (Pirate Yakuza) | Yakuza Kiwami 3 / Pirate Yakuza | Best Yakuza HUD/UI theme + a full 4K UI upscale (3.3 GB, 3.7K downloads). Proves the Dragon Engine UI pipeline (`ui.yazawa.*.par`) is fully moddable. | Free / LOGIN (Nexus) | https://www.1mod.com/en/mods/infinite-wealth-styled-hud ; https://www.nexusmods.com/likeadragonpirateyakuzainhawaii/mods/motm |
| 10 | **WR3D 2K26 LAST WISH MOD** (455 MB) | Wrestling Revolution 3D | Best phone-first wrestling UI set: brand-new loading screen + main menu for a mobile wrestling game — directly relevant to Bannon's phone-first target. | Free / BROWSER (shortener→MediaFire) | https://www.youtube.com/watch?v=UjVrA04d8PQ |

**Honorable mentions:** V a p o r w a v e H U D (Tekken 7, free/direct); UI – Sidestep and Throw Break HUD (Tekken 8, Nexus); WWE 2K25 WYATT SICKS EDITION (Nexus, free boot+menu); HADY Modder 2K26 v1 (4 new menus, pinned-comment link); Urban Reign Redux (updated HUD, source TBD); Energy WebMUGEN (screenpack system as the swappable-theme reference implementation).

---

## 8. Browser-task agent queue (things this pass could NOT do)

1. **Enumerate PWM's UI/GFX/menu categories** — list every UI file with download counts; capture full file URLs (several were truncated in search results). Start: https://www.prowrestlingmods.io/
2. **PYRAMID_MODS Patreon** — confirm tier price + whether files are public or member-gated; pull the three menu `.cak` files if authorized. Start: https://www.patreon.com/PYRAMID_MODS/posts/wwe-2k26-menu-ui-152432058
3. **Find the wr3d_network 2K26 menu mod download** — likely Patreon/Discord; trace from the letsgojasko showcases.
4. **HADY Modder 2K26 v1 pinned-comment download** — open https://www.youtube.com/watch?v=9NZymFC4q1E and follow the pinned link.
5. **SmackTalks direct thread URLs** — resolve the "Get The F Back" / Golden Era / Through-the-Ages threads and confirm download links still live; inspect "ERAS for 2K25" contents.
6. **TekkenMods UI/HUD category** — capture full mod URLs + download counts for the Reborn series and remaining HUD mods. Start: https://tekkenmods.com/search?category=3&sort=3
7. **Nexus direct mod URLs** — resolve the Yakuza Infinite Wealth HUD (Y7), 4K UI (Pirate Yakuza), Tekken 8 Hud Disabler, No-Splash, and WWF Microphones (2K25) pages; confirm free-account download works.
8. **Urban Reign Redux download** — trace from the Facebook showcases to the mod's website (jaromatrix presents).
9. **WR3D 2K26 shortener links** — resolve arolinks/shrinkme → MediaFire for LAST WISH / RD LAST TIME / V4 BY LEAD; links rot fast, pull soon.
10. **TCRF live check** — open https://tcrf.net/ (reported offline Aug 2026 after DDoS); if live, pull WWE 2K / Tekken / Yakuza / Def Jam / Urban Reign unused-UI pages.
11. **Carlzilla Discord invite** — verify https://discord.gg/f3VKXDP is still valid; pull ModPack.rar + PWGR Patcher from `#release-version-download-links`.
12. **Thunderstore login check** — confirm the Def Jam HD Menus and UI pack downloads without an account.
13. **itch.io wrestling GUI/asset search** — tags `wrestling` + `game-assets`/`gui`; confirm whether any standalone wrestling UI asset pack exists.
14. **ZenHAX WWE 2K script search** — find any QuickBMS scripts / threads for 2K `.pac`/`.jsfb`/`.cak` extraction.

---

## 9. Pull-method summary (for the pull lanes)

| Source | Access | Install format | Notes |
|--------|--------|---------------|-------|
| Pro Wrestling Mods | Free account (Steam login) → Google Drive | `.cak` → `mods` folder via Cakehook; older: direct file replace + CCT/TRIBUTE | Biggest 2K UI source; UI category still needs enumeration |
| Patreon (PYRAMID_MODS, BANTAM, Prince) | Paid membership | `.cak` → `mods` folder | Best 2K menu themes live here |
| SmackTalks | Public read; thread links (Drive/MediaFire) | Drag-and-drop replace + CCT | Best 2K19-era UI + tutorials |
| TekkenMods / DeviantArt | Public (account UNVERIFIED) | `.pak` → `Paks\~mods` | Best HUD-theme library (Tekken 7) |
| Nexus Mods | Free account | `.pak`/`.ucas`/`.utoc` (T8), `.par` replace / RMM (Yakuza), `.cak` (2K25) | Tekken 8, Yakuza, 2K25 UI |
| Thunderstore | Public (login UNVERIFIED) | Folder → `mods` in recomp launcher | Def Jam HD UI pack |
| Steam Workshop | Needs game | Subscribe | Fire Pro parts/rings only; no UI themes |
| Discord (Carlzilla, Yakuza modding, PWMods) | Invite + join | Various | Fire Pro suite, Yakuza help, 2K help |
| YouTube pinned comments / link shorteners | Public but rots | MediaFire zips | WR3D mods, HADY 2K26 |
| GitHub | Public | Repos / releases | Recomps (Def Jam, Urban Reign, 2K14, 2K15), format tools, Ikemen GO |

---

*End of inventory. Compiled 2026-11-20 by the modding-communities inventory lane (search + text fetch only; no downloads performed).*
