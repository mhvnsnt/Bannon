# CROWD SOURCES — 2K26 crowd bodies + textures in the modding community

**Researched:** 2026-11-21 ~00:46–01:10 EST (research only — web search + GitHub API + PWM page fetches; nothing downloaded beyond page text).
**Workdir:** `~/workspace/bannon-crowd-sources/`
**Sources:** `~/workspace/bannon-real-crowd-arena/CROWD_SYSTEM.md` + `COMMUNITY_HUNT_LIST.md` (both read first).

## TL;DR — the honest headline

**No public source for the 13 missing body `.mcd` files was found anywhere** — not on GitHub, not on Pro Wrestling Mods, not in the SmackTalks index, not in web search, not on Reddit. **No public source for the full 652 `.dds` texture set either.**

What the community DOES share, publicly and free:
- **The AudienceLab tool** (the crowd editor itself — GitHub + PWM).
- **Shirt texture replacement packs** for 2K22–2K25 (6 packs, Jebuscrisps) — a PARTIAL texture source: shirt/body-colour maps only, older games, 2K26 compatibility UNPROVEN.
- **Crowd sign texture packs** for 2K23 (2 packs) — the board-prop textures, plus replacement instructions.
- **One single-texture fun mod** (2K25 Green Shirt Guys).

**Why the bodies aren't out there (structural finding):** the community shares *tools + crowd definitions + replacement textures*, not extracted game files. The bodies and textures live inside each user's own game install, extracted with CakeView — which is Patreon-gated (like Tribute). Nobody publishes a raw `Audience/` dump. So the live community route for the 13 bodies is an **ASK, not a download**: someone with 2K26 + CakeView extracts `Audience/` and shares it. The places to ask are in §2. That ask is the parent's call — it is not a purchase, but it is a person-to-person request, not a link to fetch.

## What we need (recap from CROWD_SYSTEM.md)

| Item | Count | Status |
|---|---|---|
| Body models M_00–M_06, F_00–F_03, C_01, C_02 (each `.mcd` + `.mtls`) | 13 | **NONE found in the community** |
| Textures (`.dds`, names like `m_00_b0_color`, `c_00_h0_color`, `FoamHand_%02i_color`) | 652 (3.4 GB) | **Partial only** — shirt packs below (2K22–2K25, count unknown until downloaded) |
| Props (board, Camera, CameraFlash ×2, FoamHand ×3, Mobile) | 8 | **Sign textures only** (board) — no prop models found |
| In hand already | C_00 body (converted clean) + all defs/params | — |

**Verification rules for anything downloaded** (from COMMUNITY_HUNT_LIST.md — the next lane applies these): a delivered `.mcd` must parse with the FIXED converter (`tools/mcd.py` in bannon-real-crowd-arena, section-aware `_parse_lods`) and produce models ALL with indices + render clean. A delivered `.dds` must open (not a stub) and its name must match a texture the `.mtls` files reference. Reject stubs. Any "Audience pack" under ~10 MB claiming bodies is suspect (one body `.mcd` is ~400 KB–1 MB, textures are MBs each).

---

## 1. DOWNLOADABLE SOURCES FOUND

### 1.1 AudienceLab — the crowd editor TOOL (not bodies/textures)

| Field | Value |
|---|---|
| What it is | AudienceLab for WWE 2K26: add, create and design crowds. Works off `Audience\AudienceDefs.jsfb`. Ships "the game's plain shirts" with the app. **Contains NO body `.mcd` files and NO game textures** — it edits the user's own extracted `Audience/` folder. |
| Author | ChucketCharls64 (PWM) = **Carldvaz** (GitHub) — identity CONFIRMED via GitHub profile display name "Carldvaz (ChucketCharls)". Also on X as @ChucketCharls64, Patreon patreon.com/ChucketCharls. |
| GitHub | https://github.com/Carldvaz/AudienceLab — created 2026-10-29, pushed 2026-10-30, 0 stars, 0 forks. Tree is ONLY README.md (3,156 B) — no source, no sample files, no Discord link. |
| GitHub release | v1.1.0 (2026-10-30): `AudienceLab.exe` 41,903,879 B + `AudienceLab.exe.sha256` + `AudienceLab_1.1.0.zip` 41,588,031 B. Direct release page: https://github.com/Carldvaz/AudienceLab/releases/tag/v1.1.0 |
| PWM listing | https://prowrestlingmods.io/file/20261029235308379958 — 803 views / 135 downloads, posted ~3w ago. Description confirms: "Early access on Discord since October 28, 2026. New mods land there first for Patreon members." Also mentions sibling tool **ArenaLab** ("pick it for your arena in ArenaLab"). |
| Host | GitHub Releases (direct) / PWM (needs Steam session for download link) |
| Size | ~42 MB (exe) / ~41.6 MB (zip) |
| Free/public | YES — free, public. (Patreon gets early access to his NEW mods; AudienceLab itself is free.) |
| Use to us | The tool that READS the Audience files — useful once we have bodies/textures (validates defs, designs shirts). Does NOT supply the missing files. The README's "plain shirts come with the app" means the app bundles default shirt templates — worth one look by the next lane (small fetch), but these are templates, not the 652 game textures. |

**Carldvaz's other repos** (same author, same pattern — tools/guides, no game files; all updated Nov 2026):
- **BoothLab** — https://github.com/Carldvaz/BoothLab — "Choose who sits at the commentary table in each WWE 2K26 arena, and where." Updated Nov 19, 2026.
- **AltBelts** — https://github.com/Carldvaz/AltBelts — alternate championship belts for 2K26. Updated Nov 19, 2026.
- **ArenaLab-releases** — https://github.com/Carldvaz/ArenaLab-releases — ArenaLab download packages only ("el codigo no vive aqui" — the code doesn't live here). Updated Nov 17, 2026.
- **PropIDGuide** — https://github.com/Carldvaz/PropIDGuide — prop number ranges guide for 2K26 creators. Updated Nov 16, 2026.

### 1.2 PWM crowd SHIRT texture packs — PARTIAL texture source (2K22–2K25)

All by **Jebuscrisps** (PWM user_76561198024907739), all free on PWM. These packs replace crowd shirt textures per show (RAW / SmackDown / NXT / PLEs). They ship `.dds` shirt textures that get baked with CakeView — i.e. they ARE a subset of the crowd texture family, but for OLDER games, and only the shirt/body-colour maps (no faces, no hair, no bodies).

**Compatibility warning (unproven):** these are 2K22–2K25 textures. Whether their names/UV layout match 2K26's `.mtls` references is UNKNOWN until the next lane downloads one and compares names against the 2K26 `.mtls` files. Do NOT count them as 2K26 textures until verified.

| Pack | Game | PWM file URL | Posted | Views / Downloads | Notes |
|---|---|---|---|---|---|
| Crowd Shirts May 25 | 2K25 | https://prowrestlingmods.io/file/f8d3977053f94269c954e676ce6ec4b4 | May 10, 2025 | 2,022 / 553 | "Crowd shirts update may 2025" |
| Crowd Shirts Sept 24 | 2K24 | https://prowrestlingmods.io/file/3d4b8101bb0112087bb03e70c8b0ba87 | Sep 18, 2024 | 1,074 / 368 | "Crowd shirts for Raw, Smackdown, NXT and PLEs. **Some of the arms don't match the faces for whatever reason**" — includes arm textures; known quirk, verify before use |
| Crowd Shirts May 24 | 2K24 | https://prowrestlingmods.io/file/51694a5a95053e92140acddbe6fc01bc | May 19, 2024 | 1,941 / 636 | "Crowd Shirts updated for Raw, Smackdown, NXT and PLEs" |
| Crowd Shirts Dec '23 | 2K23 | https://prowrestlingmods.io/file/e5105531e7ce1a20b74643ca8fceb5cd | Dec 13, 2023 | 1,869 / 771 | "Crowd Shirts for Smackdown, Raw, Nxt and PPVs" |
| RAW and SD Crowd Shirts | 2K22 | https://prowrestlingmods.io/file/9768304b8b9f4735c3ffc489375333c7 | Sep 27, 2022 | 1,212 / 344 | "Raw and Smackdown crowd shirts that work with REV's Modded arenas. Selection of other shirts that can be swapped in **from mex and jap folders** if wanted." — confirms the packs follow Audience's regional (Mexican/Japanese) folder structure |
| NXT crowd T Shirts | 2K22 | https://prowrestlingmods.io/file/0df9819fbd60d74077d0921318fce6f6 | Sep 27, 2022 | 1,101 / 367 | "NXT crowd Update. Random selection of shirts" |

- **Host:** PWM (download links behind the red download button; PWM account + Steam login needed to reveal the Drive/MediaFire/Mega link — the direct-download lane's established route).
- **Size:** unknown for all six (PWM doesn't show file size in page text). Shirt-texture packs of this kind are typically a few MB to a few tens of MB — the next lane verifies on fetch.
- **Free/public:** YES — all PWM mods are free.
- **Priority if downloading:** the 2K25 May 25 pack first (newest game, closest to 2K26), then 2K24 Sept 24. The 2K22/2K23 packs are fallbacks only.

### 1.3 PWM crowd SIGN texture packs — board-prop textures (2K23)

| Pack | Game | PWM file URL | Posted | Views / Downloads | Notes |
|---|---|---|---|---|---|
| Funny Crowd Signs | 2K23 | https://prowrestlingmods.io/file/dce55eddbf0427fcbabef48fc92107e0 | Jan 11, 2024 | 1,212 / 116 | By GhostHimeno. Sign textures. |
| Funny Crowd Signs Mini-Pack | 2K23 | https://prowrestlingmods.io/file/0e2b0c41cd20f7ef2df74142624738c4 | Jan 8, 2024 | 1,661 / 142 | By Austonishing1. "Most are WCW related... **Also includes instructions on how to replace signs other than the ones I replaced.**" — the instructions document how sign textures map, useful beyond the textures themselves. |

- **Host:** PWM (same Steam-session route). **Size:** unknown (small — sign textures). **Free/public:** YES.
- **Use to us:** the "board" prop's textures. No prop MODELS here — signs only. 2K23 vintage; same compatibility caveat as §1.2.

### 1.4 PWM single-texture fun mod (2K25)

| Item | Value |
|---|---|
| Mod | **Green Shirt Guys** by Shiryo — https://prowrestlingmods.io/file/7448495bb164c1202c6a8deddf88e3a4 |
| Posted | Sep 24, 2025 — 1,155 views / 94 downloads |
| Contents | **ONE modified texture** in the PLE category (the green shirt). Author's own words: "I modified a single texture in the PLE category, so you'll see people wearing this shirt popping up when you select an arena from modern PLEs." Needs baking. |
| Use to us | Minimal — a single shirt texture. Listed for completeness; proves single crowd textures circulate as mods. Free/public, PWM host, size unknown (tiny). |

---

## 2. COMMUNITY LEADS — no direct download; need Discord / browser / an ask

These are the places where the 13 bodies COULD come from via a community ask (someone with 2K26 + CakeView extracting `Audience/`). Discord cannot be text-fetched — all of these need a browser task or a Discord-aware route, and the parent's decision on whether to ask.

| Community | What it is | Invite / link | Notes |
|---|---|---|---|
| **TRIBUTE Discord** | Official community for the TRIBUTE modding tools (WWE 2K series). "Exclusive Mods Only Released in the Server!" | Server ID 1255082425600442438 — https://discord.com/servers/1255082425600442438 (listing page; invite not in fetched text) | **26,545 members, 3,028 online** — the biggest 2K modding Discord. THE place to ask for an Audience extraction. Note: Tribute itself is Patreon-gated (Operation Sports confirms most 2K26 installers/packages are Patreon-locked), but the server is the community hub. |
| **GORILLA Modding Discord** | WWE 2K26 mod manager + tool community | discord.gg/nAjKwVzRn and discord.gg/e9r6WPMsSF (both from public GORILLA posts) | Downloads "for Patreon members only" per GORILLA's Patreon post — the Discord may still be askable. |
| **ChucketCharls64's Discord** | AudienceLab author's server — "Early access on Discord since October 28, 2026" | Invite NOT exposed in any fetched text (not on his PWM page, not on his Patreon page fetch, not in search results). Reach via his Patreon (https://www.patreon.com/ChucketCharls) or X @ChucketCharls64. | The AudienceLab community lives here. His `.audiencelab` defs and any crowd mods land here first for Patreon members. |
| **Official WWE 2K Discord** | 2K's official server | https://discord.gg/wwe2k (from 2K support) | 80,641 members — general community, NOT modding-focused. Low value for an extraction ask; listed for completeness. |
| **SmackTalks forums** | The other big 2K modding forum | https://smacktalks.org/forums/ | Cloudflare-blocked for browsers (all parent lanes hit it). Indexed pages searched — nothing crowd-specific (see §3). A live forum search needs a healthy browser + Cloudflare pass. |
| **r/WWEGames** | Reddit community | https://www.reddit.com/r/WWEGames/ | Searched for AudienceLab/crowd threads — nothing found (see §3). A post asking for an Audience extraction is possible; parent's call. |
| **vynx.dev** | 2K modding tools hub (Arena Builder, Quick Port Blender plugin for 2K26 porting, CC Platform Switcher, 2K25 Moveset Downloader) | https://vynx.dev/programs | Tools only — NO crowd files. Quick Port (Blender plugin for 2K26 porting) may help the broader program. Not a crowd source. |

---

## 3. VERIFIED NEGATIVES — checked, came up empty

| Check | Method | Result |
|---|---|---|
| GitHub: any repo sharing 2K crowd bodies/textures | Repo search "AudienceLab" (20 total), "CakeTools", "BoothLab", "CakeView" (11 total); code search "AudienceDefs" (19), "Crowd00" (336), "AudienceTextureParameters" (0) | **Nothing.** Only real hit is Carldvaz/AudienceLab (the tool, §1.1). Code-search hits are all false positives (unrelated CRM/TS code, War Thunder datamine). "CakeView" repos are all pie-chart libraries / a Kodi helper — no CakeView tool repo on GitHub. |
| GitHub: ChucketCharls64 user | User search | **No such user.** He is Carldvaz on GitHub (profile display name confirms it). |
| GitHub: adamsas1208-create/audiencelab | Repo + tree inspection | **False positive** — a React/Vite marketing web app (Audience.jsx, LeadMagnetStudio), NOT the WWE tool. |
| GitHub: San847/CakeTools-AlphaPreview | Repo + tree inspection | Tree is ONLY README.md (170 B) + bakedfile06/07/08/09.cak — the known **41,527 B stubs**. No files, no community links, no releases with content. Forks: nothanley (same stubs), bulixin-bot/CakeTools-Reconstructed (partial GPL rebuild of the TOOL, no game files). |
| PWM: "audience" search | Direct PWM search fetch | **Complete: 7 mods** — AudienceLab + 2 shirt packs + 2 sound mods + 1 character mod + 1 theme. No body dumps, no texture dumps, no `.audiencelab` def mods. |
| PWM: "crowd" search | Direct PWM search fetch | **84 mods; first 24 reviewed** — 6 crowd-content (tool, shirt packs, signs, Green Shirt Guys), rest theme songs / GFX / characters mentioning "crowd". No body dumps in the reviewed 24. (Remaining 60 unreviewed — see §4.) |
| Web search (many queries) | browser.search | Overwhelmingly noise: PPSSPP mobile "WWE 2K26" fan games, reels, Community Creations videos. No crowd-body/texture source surfaced. `site:prowrestlingmods.io crowd` returned NO results (search engine doesn't index PWM file pages). |
| Reddit r/WWEGames | Search "reddit WWEGames AudienceLab crowd editor 2K26" | No AudienceLab threads. Only context: Operation Sports article confirming 2K26 mod installers (Tribute etc.) are Patreon-gated and the community is frustrated about paid mods. |
| SmackTalks index | Search "smacktalks WWE 2K crowd audience mod download" + `site:smacktalks.org crowd audience` | Only old threads (WWE '13 era, 2K17 patch notes, CAW formulas, a pofo-data tutorial mentioning crowd-sign IDs). No crowd-body/texture mods. |
| GameBanana | Established by parent lanes | **No WWE 2K games hosted.** Not a source. |
| 2K19 crowd people | Real-crowd-arena lane (prior work) | Verified EMPTY: 637 DDS in extracted PACs, 0 crowd entries. Skip 2K19 PACs. (2K19's separate `Audience/` files, if they exist, were not checked — see §4.) |
| Local workspace: Audience dirs + crowd `.mcd` files | `find ~/workspace` (excluding bannon-real-crowd-arena) — completed | **ZERO.** No `*audience*` directories and no M_00–M_06 / F_00–F_03 / C_01–C_02 `.mcd` files anywhere in the workspace outside the crowd lane's own dir. No older-2K Audience extraction is sitting on local disk. |
| AudienceLab tutorial video | Search "AudienceLab WWE 2K26 tutorial crowd editor youtube" | None found. (Tool is 3 weeks old.) |

## 4. GAPS — what could NOT be checked

1. **PWM "crowd" search, results 25–84.** The fetch only returns the first 24 (PWM uses infinite scroll; `?page=2` returns page 1 again). The tighter "audience" query IS complete (7 mods) and caught everything audience-specific, so the remaining 60 are very likely more theme songs/GFX — but they were not individually reviewed. A healthy browser could scroll the full list.
2. **PWM "audiencelab" search.** The fetch failed with "page had no extractable content" — consistent with zero results, but NOT proven (could be a transient fetch failure). Per instruction this request was NOT retried. Unknown whether any mod shipping a `.audiencelab` def exists on PWM.
3. **Discord contents.** TRIBUTE, GORILLA, ChucketCharls's server — none browseable by text fetch. Whether anyone has already shared an Audience extraction in those servers is unknown. Needs a Discord route.
4. **SmackTalks live forum search.** Cloudflare-blocked; only the search-engine index was checked (§3).
5. **VM `/data/alt-sources` + `/data`.** NOT checked — this lane did no SSH (each exec risks a 1 AM approval card for Mars; the brief was web + GitHub research). The VM holds 22 GB of alt-sources (10 games) and the 2K download dirs; whether any older-2K Audience data sits there is unknown. **Fold this check into an existing VM touch** (the raw-push lane is already SSHing) — one command: `find /data -maxdepth 4 -iname '*audience*'`.
6. **Local texture find.** The third local `find` (m_00_*/f_00_*/c_01_* textures) was killed at ~20 min without completing (VM saturation). Marginal value ~zero: the first two finds already prove no crowd extraction exists in the workspace, and crowd textures would only exist alongside one.
7. **PWM file sizes.** Unknown for all §1.2–1.4 mods (PWM doesn't show sizes in page text). The next lane verifies byte counts on fetch.
8. **2K26 `.audiencelab` def mods.** If any mod "brings its own crowd" (per the AudienceLab README), its def file references bodies/textures but doesn't contain them — still worth knowing about, but none was found (see gap 2).

## 5. RECOMMENDATION — for the parent

1. **Hand the §1.2 shirt packs to the direct-download lane** (2K25 May 25 first, then 2K24 Sept 24) — they're the only downloadable crowd textures anywhere, free, and even if 2K26-incompatible they tell us the shirt-texture naming/UV conventions across versions. PWM file URLs are in the table; the lane's established PWM route (Steam session → Drive/MediaFire/Mega link) applies. Also hand over the §1.3 sign packs (board textures + replacement instructions).
2. **Do NOT expect the community to yield the 13 bodies as downloads.** The structural finding (§TL;DR) says nobody publishes raw Audience dumps. The realistic community path is an ASK in the TRIBUTE Discord (26.5K members) or ChucketCharls's Discord — "does anyone with 2K26 + CakeView have an Audience/ extraction to share?" — parent's call on whether to ask, and it needs a Discord-capable route (not this lane).
3. **The bodies still depend on the non-community routes:** re-completing the GameDrive torrent (bakedfile01/03/52/90 stalled at ~11–13%), or the FitGirl unpack once disk allows (~115 GB), or the VM `/data` check (gap 5) in case an older-2K Audience set is already sitting there.
4. **2K26 compatibility of older shirt textures is the first thing to verify** once §1.2 downloads land: compare texture names against the 2K26 `.mtls` refs. If 2K25 shirt names match 2K26's, the older packs become a real partial-texture source; if not, they're reference only.
5. **AudienceLab itself is worth one small fetch** (GitHub release zip, ~41.6 MB) by the next lane — not for bodies, but because it bundles the game's plain shirt templates and validates Audience defs; it's the reference implementation of the crowd system.

---

## APPENDIX — direct-download-lane handoff (PWM file URLs)

Copy-paste list. All free, all PWM (Steam session needed to reveal the download link, per the lane's established route).

```
# Crowd shirt texture packs (Jebuscrisps) — 2K25 first, then 2K24, then older
https://prowrestlingmods.io/file/f8d3977053f94269c954e676ce6ec4b4  # Crowd Shirts May 25 — 2K25
https://prowrestlingmods.io/file/3d4b8101bb0112087bb03e70c8b0ba87  # Crowd Shirts Sept 24 — 2K24 (note: arms/faces mismatch quirk)
https://prowrestlingmods.io/file/51694a5a95053e92140acddbe6fc01bc  # Crowd Shirts May 24 — 2K24
https://prowrestlingmods.io/file/e5105531e7ce1a20b74643ca8fceb5cd  # Crowd Shirts Dec '23 — 2K23
https://prowrestlingmods.io/file/9768304b8b9f4735c3ffc489375333c7  # RAW and SD Crowd Shirts — 2K22 (mex/jap folders)
https://prowrestlingmods.io/file/0df9819fbd60d74077d0921318fce6f6  # NXT crowd T Shirts — 2K22
# Crowd sign texture packs — 2K23
https://prowrestlingmods.io/file/dce55eddbf0427fcbabef48fc92107e0  # Funny Crowd Signs — GhostHimeno
https://prowrestlingmods.io/file/0e2b0c41cd20f7ef2df74142624738c4  # Funny Crowd Signs Mini-Pack — Austonishing1 (includes replacement instructions)
# Single texture — low priority
https://prowrestlingmods.io/file/7448495bb164c1202c6a8deddf88e3a4  # Green Shirt Guys — 2K25, Shiryo (ONE texture)
# Tool (GitHub direct — no PWM session needed)
https://github.com/Carldvaz/AudienceLab/releases/tag/v1.1.0        # AudienceLab v1.1.0 — exe 41,903,879 B / zip 41,588,031 B
```

**Verify on fetch (per COMMUNITY_HUNT_LIST.md):** `.dds` must open (not a stub) + name must match a texture the 2K26 `.mtls` files reference. Report back which names match — that settles the 2K22–2K25 → 2K26 compatibility question.
