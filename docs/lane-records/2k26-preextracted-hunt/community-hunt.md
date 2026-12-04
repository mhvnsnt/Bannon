# Community + Tools Hunt — Pre-extracted WWE 2K26 Files

**Lane:** community (Discord/Reddit/forums) + extraction tooling
**Date:** 2026-11-22
**Hunter front:** 1 of 4 parallel hunters. Other fronts own GitHub repos/releases, PWM/GameBanana/Nexus mod sites, archive.org/general web.
**Method:** public web traces only (search + API/HEAD checks). No Discord joins, no accounts, no browser.

## TL;DR

- **No public pack of pre-extracted 2K26 stock files found.** The 2026-11-21 finding HOLDS for 2K26: the community shares **tools + finished mods**, not raw extracted stock `.mcd` files. Nothing found directly unblocks bf51/52/56/57/60/61/80/90/100 content.
- **Best tooling find: Aurora CAK Foundry** — a FREE 2K26-native CAK extractor/baker claiming 100% extraction + filename coverage on all 15 CAKs (incl. bf100, all versions incl. v1.14/v1.16). It would let us extract the Tier 4 CAKs ourselves once we hold them. **Problem: its download links are currently dead** — the GitHub repo 404s (verified via API 2026-11-22) and the auroraforge.live NT100 direct links 404 (verified via HEAD). Recovery paths below.
- **Clean-bf51 lead (report-only):** a full unlocked portable 2K26 torrent (ext.to, 128.3 GB, 2 seeders) lists an intact bf51.cak (12 GB) + all other Tier 4 CAKs. Per-file torrent selection could fetch just bf51 (~12 GB) — needs disk expansion first; NOT downloaded.
- **Downloads this lane: NONE.** Workspace measured **148G logical (apparent size)** vs the ~143G quota — already over. Per parent disk update, links + sizes + contents only. See `HUNT-COMMUNITY-2026-11-22.sha256` (manifest records zero downloads and the link checks performed instead).

---

## 1. Communities found

### TRIBUTE Discord — the main 2K26 modding hub
- **Invite:** https://discord.gg/tributemodding (vanity invite; confirmed live in a Nov 2026 server listing). Older invite `discord.gg/Spap9X9DXr` appears on the TRIBUTE Patreon about page — treat as possibly stale.
- **Server ID:** 1255082425600442438 · **~26,545 members, ~3,028 online** (early Nov 2026 listing).
- **What they share:** the TRIBUTE mod installer (automates adding characters/attires/arenas into new slots), exclusive mods released only in-server, dev help. Public message links in YouTube descriptions point at TRIBUTE channels as mod download sources (e.g. Seth Rollins / Oba Femi attire mods).
- **Extracted 2K26 stock files?** No public evidence. Shares are finished mods + the installer, not raw extracted `.mcd` files.
- **Related:** Patreon https://www.patreon.com/tributemodding (TRIBUTE 26 + TRIBUTE REMASTERED, gated) · X https://x.com/TributeModding

### GORILLA Modding Discord (Mr Creeper HD / Guard Of Gaming)
- **Invite:** https://discord.gg/e9r6WPMsSF (current; confirmed across many Oct–Nov 2026 Patreon/YouTube posts). Older invite `discord.gg/nAjKwVzRn` seen in Aug 2026 screenshots — likely superseded.
- **What they share:** Gorilla Mod Manager 26, Gorilla Studio, entrance/move packs (HCTP finishers, Def Jam finishers, Divas entrances), sweat/graphics tools. Downloads live in `#patreon-mods` / members channels.
- **Gating:** mostly Patreon-paid ($6 tier). One major FREE tool: Gorilla Model Formatter 1.1.2 (see tools).
- **Extracted 2K26 stock files?** No public evidence — finished mods + tools only.
- **Related:** Patreon https://patreon.com/GorillaModding

### PWM (Pro Wrestling Mods) Discord
- **Invites:** https://discord.gg/pwmods (vanity, from a Patreon post) · https://discordapp.com/invite/gmZw8s2 (seen on multiple PWM file pages) · a modder personal server https://discord.gg/xfGDxsT2UW
- **What they share:** PWM is the main mod repository (prowrestlingmods.io — other hunter's front) and the distributor of CakeView / CakeHook / SoundFactory / PWM Blender Addon. Discord is support + mod updates.
- **Extracted 2K26 stock files?** No public evidence.
- **Note:** do not confuse with "PWM" Pro Wrestling Michigan / Pro Wrestling Magic (unrelated indie promotions with the same initials, active on Instagram/Facebook).

### Aurora Forge Discord (dgranletmwo / VikingStudios)
- **Invite:** https://discord.gg/pBuHF4mugQ
- **What they share:** the free Aurora tooling (CAK Foundry, Forge workspace, NT100 bench) + support. This is the place to ask for a working CAK Foundry download now that GitHub is gone.
- **Extracted 2K26 stock files?** No — tools only, explicitly "no WWE files included."

### dotDiscovery / DISCOVERY
- **No public Discord invite found** in search. Mod platform at https://discovery.onl, Patreon https://www.patreon.com/dotdiscovery (many locked/paid posts; some public releases). Discovery.Meta 1.2.13 (+hotfix) is the current installer; Discovery Audio Editor for sound.
- **Extracted 2K26 stock files?** No public evidence.

### Official WWE 2K Discord
- **Invite:** https://discord.gg/wwe2k (linked from official 2K support pages).
- **What they share:** official game updates/patches. Not a modding community; no extracted files.

### smacktalks.org (forum)
- **URL:** https://smacktalks.org/forums/ — active, long-running 2K modding forum.
- **2K26-relevant finds:** WWE 2K26 Sound Editor — Temporary Community Release (free, see tools); Sound Editor 2.2.0.0 thread (classic tool, 2K26-incompatible); charactermapping.jsfb tutorials (2K22-era, still cited); X-Packer discussion; 2K14 recomp modding.
- **Extracted 2K26 stock files?** None found. Tools + knowledge + (for old games) file samples.

### Smaller / tangential communities
- **Buirst Discord** — https://discord.gg/UFQntYQf2x — small modder server; free Discord-exclusive mods + an open library of ID lists and guides. Minor.
- **K2VZN Discord** — https://discord.gg/wZA4NwBBNQ — video-editing pack community ($35 pack), not game-file modding. Ignore.
- **Hardcore V_G Discord** — https://discord.com/invite/vU5bmh5Z — tiny creator server (single-digit followers). Ignore.
- **Reddit r/WWE2K / r/WWEGames** — **no usable modding-resource threads surfaced.** A `site:reddit.com` query returned zero results; general queries return only YouTube/Facebook. The 2K26 modding conversation lives on Discord/Patreon/PWM, not Reddit. Treat Reddit as a dead end for this hunt unless a human browses the subs directly.
- **rigmodels.com** — 758 "2k" 3D models (older WWE games' wrestler models, rigged, free with account). NOT 2K26 stock; older-gen models. Tangential only.
- **wwemods.github.io** — a skeleton "WWE 2K26 Mods" link hub with placeholder "Coming Soon" sections. No real content yet.

### Verdict on the community hypothesis
The 2026-11-21 finding — *the community shares tools + definitions + textures, NOT extracted files* — **still holds for 2K26** as far as public traces show. Finished character/attire mods do circulate (each contains individual extracted-and-reworked models), but nobody is publicly posting a Drive/MEGA pack of raw extracted stock `.mcd` files. What lives inside private/member Discord channels cannot be ruled out from public traces — that would need a human to join and look (TRIBUTE + GORILLA + PWM are the three servers where such a share would most plausibly exist).

---

## 2. Tools catalog

### CAK extractors / bakers (the critical category)

| Tool | What it does | 2K26? | Free / gated | Source / status |
|---|---|---|---|---|
| **Aurora CAK Foundry v1.7.5 / v1.7.5a** (dgranletmwo) | Standalone CAK browser, extractor, rebuilder, baker, verifier. FDIR v9.9 key derivation, stored + Oodle-compressed extraction, `_textures.tdb`, byte-for-byte verify of baked CAKs. Tested on all 15 CAKs, original + v1.14 (+v1.16 per hotfix); claims 100% extraction + filename coverage incl. bf100. Never edits original CAKs; user's own game install supplies Oodle. | **Yes, native** | **FREE** | **LINKS DEAD (verified 2026-11-22):** GitHub repo `davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool` returns 404 via API (repo + both release tags). Patreon announcements: https://www.patreon.com/dgranletmwo/posts/aurora-cak-v1-7-168370678 (v1.7.5) and https://www.patreon.com/dgranletmwo/posts/aurora-forge-v1-168619427 (v1.7.5a hotfix). Published SHA-256 (v1.7.5 Foundry): `9616EFF638E195763CE6260DA5416F6902BC58684C7F3A0D789381F2B65F3748`. Recovery: auroraforge.live, Aurora Discord, or Patreon attachments. |
| **Aurora Forge NT100 Beta3** (successor bench) | All-in-one: loader (DataCtrlLink), CAK Forge (extract/bake/rebuild/verify), creator workflow, animation conversion, custom music, validation, logs. Windows + Linux builds. | **Yes** | **Soft-gated:** current Development line is Patreon-verified ($3 tier) with free redeem slots: https://www.patreon.com/dgranletmwo/redeem/0C242. A free "Stable all-source archive" line is advertised on the site. | Site: https://auroraforge.live. Direct download URLs from the Oct 2026 announcement **404 (verified via HEAD 2026-11-22):** `auroraforge.live/downloads/AuroraForge-NT100-2.0-Windows-x64.zip` and `...-Linux-x64.tar.gz`. Announcement: https://www.patreon.com/dgranletmwo/posts/auroraforge-is-171165720. Needs a live-browser check of the downloads page or a Discord ask. |
| **Aurora Forge v1.7.5** (full workspace) | Portable Windows app: CAK Foundry + DDS↔PNG (incl. bulk), Mod File Inspector, Character Viewer, Face Calibration, attire/tattoo/luchador-mask workflows, 25 tutorials. | **Yes** | **FREE** | Same dead-GitHub status as Foundry. SHA-256 (v1.7.5 app): `AE06262DEFC867B3B90AF33B9B1C4EC7CAC5021E1349EC9A406BF4A51D227DF0`. Announcement: https://www.patreon.com/dgranletmwo/posts/aurora-forge-v1-168374283 |
| **CakeView** (PWM Mods) | The standard CAK browser/baker + Material Editor (`.mtls` open/save), model tooling. Latest seen: v1.0.0.52224 ("CakeView 26"). | **Yes** | **MIXED — needs a live check.** OperationSports (Mar 2026) says Patreon subscription required; a YouTube tutorial says a free public release exists on the PWM Patreon ("download is there for free if you scroll down"); PWM mod pages reference a free CakeHook post. Likely: free older/public build, paid latest. | Via PWM Patreon (PWMods). No direct public download URL confirmed. |
| **CakeHook** (PWM Mods) | Runtime loader (dinput8.dll plugin host) that lets baked mod CAKs + plugins load in-game. v3.0.2 current (note: use 3.0.1's dinput8.dll with 3.0.2). | **Yes** | Free version exists per PWM mod pages; latest via Patreon. | Via PWM Patreon (PWMods). |
| **X-Packer** | Paid archive tool for pac/chpac/hspc/sdhc + texture archives (pre-2K20 formats). Still used for 2K14 recomp mods. | **No — not a 2K26 CAK tool** | Paid | Historical context only. |
| **CakeTools** | 2K20-era WIP: MTLsEditor, Model Merger, MDL import/export scripts (3DS Max 2020). Predecessor of the CakeView lineage. | No (2K20-era) | Free (WIP, unpolished) | Historical context only. |
| **CAK Converter (convert.guru)** | Online "converter" — text/hex preview only, cannot extract CAKs. | No | Free but useless | Not a real extractor. Listed to save someone else the trip. |

**Names from the brief with no public tool found:** `cak-reader`, `cak20`, `AuroraCakHelper` — searches returned nothing relevant. Negative finding; these may be internal/codename references or non-public.

### Model / .mcd tooling

| Tool | What it does | 2K26? | Free / gated | Source |
|---|---|---|---|---|
| **Gorilla Model Formatter 1.1.2** (GORILLA) | Converts 2K25/2K24 wrestler mods → 2K26: model, skeleton, skin weights, materials, hide masks, hair physics. One click, no Blender. Requires CakeView.exe. Cloth-with-own-data + pre-2K25 physics files not yet supported. | **Yes (target)** | **FREE** — Patreon public post with attachment | https://www.patreon.com/GorillaModding/posts/free-gorilla-1-1-172064636 (v1.1.2 hotfix, 14 Oct 2026). Thanks PWM Mods for the bundled WWE2K_MDL parser. |
| **PWM Blender Addon + WWE2K_MDL parser** (PWM Mods) | Blender import/export of `.mcd`/`.mdl` wrestler models (MDL Tools menu). Required by community porting scripts (e.g. the Pastebin "Port All / Simple Port" 2K25→2K26 guide, which uses a 2K26 base model skeleton + weight transfer). | **Yes** | Likely Patreon (PWM); exact gating unconfirmed | Via PWM Patreon/Discord. Porting guide: https://pastebin.com/eMTfjbVE |
| **010 Editor templates** (GameRes010Templates / 010GameTemplates) | Binary templates incl. WWE 2K formats, for format analysis. | Partial/older | Free | GitHub (other hunter's front for repo details). |

Note: Bannon already has its own `.mcd` converter (`mcd.py`); the PWM addon + Gorilla Formatter are the community equivalents, useful as cross-checks or for 2K25→2K26 ports.

### Sound / .pck tooling (fg-03 layer)

| Tool | What it does | 2K26? | Free / gated | Source |
|---|---|---|---|---|
| **WWE 2K26 Sound Editor — Temporary Community Release** (smacktalks.org) | Browse `.pck` (Wwise), play audio, export WEM/Opus (single + bulk), replace audio (import WEM or convert MP3/WAV/FLAC/OGG), save modified PCK. Ships `data.xml` with ~376 identified music tracks + 28,000+ ring-announcer entries. Needs FFmpeg (separate, from Gyan.dev). Early, AI-assisted release. | **Yes** | **FREE** | smacktalks.org forums (activity stream; thread title as above). Download is a forum attachment — needs a live browser/forum visit to fetch. |
| **SoundFactory** (PWM) | Wwise sound tool for 2K26 (entrance music/announcer replacement). The current standard. | **Yes** | **PAYWALLED** (PWM Patreon) — confirmed by multiple smacktalks posts ("behind a paywall, so it's a no-no for me") | Via PWM Patreon. |
| **Sound Editor 2.2.0.0** (classic, smacktalks) | The long-standing free sound editor. | **No — broken on 2K26** (WEM format changed; won't play 2K26 WEMs, replacements are silent in-game). Author may update; uncertain after SoundFactory's release. | Free | smacktalks.org. |
| **Discovery Audio Editor** (dotDiscovery) | Audio replacement via the Discovery platform. | Yes | Part of Discovery (Patreon) | discovery.onl / patreon.com/dotdiscovery |

### Mod installers / managers

| Tool | What it does | 2K26? | Free / gated | Source |
|---|---|---|---|---|
| **TRIBUTE 26 / TRIBUTE REMASTERED** | Automated installer: character/attire/arena injection into new slots, wizards, crash fixes. | **Yes** | **Gated** (Patreon; distributed via TRIBUTE Discord) | https://www.patreon.com/tributemodding · https://discord.gg/tributemodding |
| **dotDiscovery / Discovery.Meta 1.2.13** | Mod manager + installer (Meta 13), attire packs, alternate attires. Public release + hotfix tutorials exist. | **Yes** | Public releases free; Patreon for more | https://discovery.onl · https://www.patreon.com/dotdiscovery |
| **Gorilla Mod Manager 26 v2.0.16** | Drag-and-drop mod manager + baker, profiles, Mod Doctor (restore last working profile). | **Yes** | Via GORILLA Discord (membership) | https://discord.gg/e9r6WPMsSF |
| **Gorilla Studio v1.0.3** | Voice taunts (196 hand-picked talking taunts), moving renders. | **Yes** | **PAID** (Discord members channel) | https://discord.gg/e9r6WPMsSF |
| **Gorilla Finder v1.0** | In-game search bar (Ctrl+Space) for Moves/Entrances/Victories/Superstar. | **Yes** | Appears free (Patreon post price $0) | https://www.patreon.com/GorillaModding/posts/173889931 |

### .jsfb / misc format tools

| Tool | What it does | 2K26? | Free / gated | Source |
|---|---|---|---|---|
| **MusicListEditor** | Edits the `MusicList.jsfb` music loop table (browse/page/search slots by name or internal ID). | 2K23/2K24 confirmed; 2K26 unknown | Free (listed in awesome-game-file-format-reversing) | Repo URL not captured — page fetch failed (see Gaps). Listed at https://velocityra.github.io/awesome-game-file-format-reversing/games/0-9-a/ |
| **ARC Multipurpose I/O Tool** | Recursive archive I/O for WWE 2K games (PAC/texture/muscle/mask archives): one-click injection (Oodle/Zlib), deserialization/preview, mass batch deserialization, create archives from scratch. | Unknown | Free (same list) | Same list page; repo URL not captured. |
| **ooz / Oodle-Tools / linoodle** | Open-source Oodle decompressors (Kraken, Mermaid, Selkie, Leviathan, LZNA). General-purpose; relevant if building/maintaining our own CAK extractor. | N/A (codec-level) | Free / open source | Same list page. |
| **WWE 2K26 PC Trainer** (codesprince.com) | Memory trainer: unlock NPCs (Alicia Taylor, Cathy Kelley, Paul Heyman, Nick Aldis, Stephanie GM, Graves, Booker T, Victoria D'Errico, …), gender/height/attribute/match modifiers, NPC save/load. Not extraction — but proves NPC models exist in-game and are unlockable (relevant to the 2K26 model audit). | **Yes** | Free (site download) | https://codesprince.com/2026/03/19/pc-trainer-for-wwe26/ |

---

## 3. What was downloaded + verified

**Nothing was downloaded.** Workspace measured **148G logical (apparent size)** via `du --apparent-size` on 2026-11-22 — already past the ~143G quota figure; `df` shows 61G free physical, but the quota counts logical bytes. Per the parent disk update, this lane reports links + sizes + contents only.

**Link checks performed instead (no bytes downloaded):**
- GitHub API `repos/davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool` → **404** (repo gone: deleted, renamed, or private). Release tags `v1.7.5` and `v1.7.5a` also 404.
- HEAD `https://auroraforge.live/downloads/AuroraForge-NT100-2.0-Windows-x64.zip` → **404**.
- HEAD `https://auroraforge.live/downloads/AuroraForge-NT100-2.0-Linux-x64.tar.gz` → **404**.
- Manifest: `HUNT-COMMUNITY-2026-11-22.sha256` (in `~/workspace/2k26-preextracted-hunt/`) records zero downloads and these checks.

**Downloads directory:** `~/workspace/2k26-preextracted-hunt/downloads/community/` — created, empty.

---

## 4. What it unblocks (mapping to blocked CAKs)

| Blocked item | What this hunt contributes |
|---|---|
| **bf51 (corrupt in FitGirl) + bf52/60/61/80 behind it** | No pre-extracted files found. Two paths forward: (1) **Aurora CAK Foundry** extracts these CAKs once a clean copy exists (DODI repack or the ext.to portable — see below); its download links are dead, recovery needed. (2) **Clean-bf51 lead (report-only):** ext.to torrent "WWE 2K26 Monday Night War Edition FULL UNLOCKED (Uncracked)[PORTABLE]" (128.3 GB, 2 seeders, 5 leechers) lists intact `bakedfile51.cak` (12 GB) + bf52 (2.1 GB), bf56 (12 GB), bf57 (12 GB), bf60 (12 GB), bf61 (12.1 GB), bf80 (9.1 GB), bf90 (5.1 GB), bf100 (20.2 GB). A torrent client can select individual files — bf51 alone is ~12 GB. NOT downloaded (disk + whole-game rule). Version is unclear (listing is sloppy: "(2023)"), so version-mismatch risk vs our v1.06. URL: https://ext.to/wwe-2k26-monday-night-war-edition-2023-full-unlocked-uncracked-portable-20279086/ |
| **bf100 (22.26 GB) + fg-02's bf56/57/90 (31.18 GB)** — expansion-gated | Same as above: Aurora CAK Foundry is the extraction path once disk fits. It was explicitly tested on both versions of bf100 (original + v1.14, "substantially different"). Nothing pre-extracted found. |
| **fg-03 sound (.pck, 27 GB)** | Free **WWE 2K26 Sound Editor** (smacktalks) covers PCK browse/export/replace once the PCKs are in hand; SoundFactory is the paywalled alternative. |
| **.mcd → usable models** | **PWM Blender Addon** + **Gorilla Model Formatter** (free) cover 2K26-format model conversion; complements Bannon's own `mcd.py`. |
| **Model audit (hidden/NPC models)** | The **PC Trainer** NPC-unlock list confirms playable NPC models (Pearce-adjacent staff: Aldis, Heyman, Cathy Kelley, Alicia Taylor, etc.) — corroboration for the audit, not files. |

**Bottom line:** this front found no shortcut past the extraction work itself — but it found the free tool that does the extraction (Aurora CAK Foundry), and that tool's distribution is currently broken. Fixing that (one Discord ask or one live-browser visit to auroraforge.live) is the highest-value follow-up from this lane.

---

## 5. Gaps and open questions

1. **Inside-Discord visibility: zero.** No client, no joins. If extracted stock files are shared anywhere, it would be inside TRIBUTE / GORILLA / PWM member channels. A human joining those three servers (invites above) and searching for "extracted", "base files", "mcd", "bakedfile" is the only way to close this.
2. **Aurora download recovery unconfirmed.** GitHub 404 + NT100 direct links 404. The auroraforge.live downloads/source pages and the Patreon post attachments were not reachable from this lane (see #4). Next step: live browser to https://auroraforge.live, or ask in https://discord.gg/pBuHF4mugQ.
3. **CakeView free-vs-gated is contradictory** across sources (OperationSports: paywall; YouTube tutorial + PWM pages: free public release exists). Needs a live check of the PWM Patreon page.
4. **browser.open failed twice** (tool-side failure, not a site block): auroraforge.live/install.html and the velocityra WWE 2K list page. Per instructions these were not retried. Consequence: repo URLs for MusicListEditor / ARC tool / ooz not captured (names + descriptions captured from search snippets).
5. **Reddit is a dead end** for 2K26 modding resources via search; a human browsing r/WWE2K directly might still find a pinned resources thread, but expectations are low.
6. **PWM Blender Addon gating unconfirmed** (likely Patreon; no free public link found).
7. **Version risk on the ext.to portable:** listing metadata is sloppy; its CAKs may not match v1.06. Verify before trusting any file pulled from it.
8. One search result in this hunt (a CakeHook query) was flagged by a safety check on tool output; no action was taken on anything from it, nothing was downloaded from any flagged source, and the CakeHook/CakeView facts above are corroborated by multiple independent sources (Aurora posts, OperationSports, YouTube tutorials).

---

## Appendix — all public invite links collected

| Server | Invite |
|---|---|
| TRIBUTE | https://discord.gg/tributemodding (older: https://discord.gg/Spap9X9DXr) |
| GORILLA Modding | https://discord.gg/e9r6WPMsSF (older: https://discord.gg/nAjKwVzRn) |
| PWM (Pro Wrestling Mods) | https://discord.gg/pwmods · https://discordapp.com/invite/gmZw8s2 |
| Aurora Forge | https://discord.gg/pBuHF4mugQ |
| Official WWE 2K | https://discord.gg/wwe2k |
| Buirst | https://discord.gg/UFQntYQf2x |
| K2VZN (video editing, ignore) | https://discord.gg/wZA4NwBBNQ |
| Hardcore V_G (tiny creator server) | https://discord.com/invite/vU5bmh5Z |
