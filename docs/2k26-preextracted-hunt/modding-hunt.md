# Modding-Sites Hunt — Pre-extracted WWE 2K26 Files

**Date:** 2026-11-22 · **Front:** modding sites only (PWM, GameBanana, Nexus Mods, SmackTalks, YouTube showcases)
**Disk note:** workspace measured 148G logical (apparent) at hunt start — past the ~143G quota figure. Downloads kept to **49 MB total** (2 files); everything else is link + size + contents.

## Verdict

**The prize exists but is small: exactly 5 stock-2K26-model backports are free on Pro Wrestling Mods, totalling ~507 MB.** One is verified in hand (Eddie Guerrero Summerslam 2005 — genuine stock 2K26 `baseModel.mcd` + attire `.mcd` + full textures). None of the 14 named target charIds (Foley family, Angle, Austin, RVD, Elias, Abyss, New Jack, Khali, Muta, Boogeyman, Lita, Rey Fenix) has a 2K26-source backport anywhere on the modding sites. There is **no** "2K26 extracted files" resource pack, no base-model pack, and no stock-.mcd pack on any site checked. The big port libraries (WAYS DEAD etc.) run the **wrong direction** — old-game models ported *into* 2K26, not 2K26 models ported out.

## Downloaded + verified (49 MB)

In `~/workspace/2k26-preextracted-hunt/downloads/modding/` — hashes in `HUNT-MODDING-2026-11-22.sha256`.

| File | Size | SHA-256 | Verification |
|---|---|---|---|
| `WWE2K_Backporter.exe` (PWM id 14498, "2k26 Backporter" tool, 2026-10-22, 286 dl) | 16,212,808 B (15.5 MB) | `951eba77…943d80e` | Size matches MEGA API exactly; `file` = PE32+ x86-64 Windows GUI exe |
| `Eddie_Guerrero__summerslam_2005_2k26_Backport byfoste.rar` (PWM id 14195, 2026-07-05, 141 dl) | 34,997,633 B (33.4 MB) | `4aff1026…cf3c07ee` | Size matches MEGA API exactly; `unrar t` = **All OK** |

**Eddie backport contents (verified):** slot-118 folder `118_Eddie_Guerrero_2018Eddie_Guerrero__summerslam_2005/` with `BaseModel/baseModel.mcd` + `baseModel.mtls`, `118_WM20/118_Attire.mcd` + `.mtls` + `.hpl`, and 24 `.dds` textures (body/head/hair/tights/shoes/elbowpads/accessories, color + normal). This is the stock 2K26 Eddie Guerrero Summerslam 2005 model repacked for 2K25 — the first confirmed stock-2K26 `.mcd` set recovered without unpacking. Caveat: slot 118 is the 2K25 target slot; the 2K26 stock charId for this Eddie may differ.

## Confirmed stock-2K26 backports — link-only (not downloaded, disk)

All free on PWM, all verified live (MEGA API / Drive HEAD returned real sizes 2026-11-22):

| Mod | PWM id / date | Target game | Size | Source |
|---|---|---|---|---|
| EDDIE GUERRERO SUMMERSLAM 2005 BACKPORT | 14195 / 2026-07-05 | wwe 2k25 | 33.4 MB | MEGA — **downloaded, see above** |
| KELLY KELLY WWE2K26 BACKPORT | 14197 / 2026-07-05 | wwe 2k25 | 32.3 MB | https://mega.nz/file/GyIBTb4a#mvj0S-RR3dHWxof_EuYOp0pBzYdYD7D83b9s4upBPrc |
| HBK SURVIVOR SERIES 97 BACKPORT | 14196 / 2026-07-05 | wwe 2k25 | 31.8 MB | https://mega.nz/file/vm5QxB6b#sopXsFKH0VwnxZCJYrym_T2FyBUDGxkfos_XVWHnWBw |
| Rey Mysterio 2k26 ported to 25, no mask | 14089 / 2026-06-07 | wwe 2k25 | 76.1 MB (`rey99 ported to 2k25.rar`) | https://drive.google.com/file/d/1DfeDgees-aRCmb4m4CwmSQr7H6fU7Pk0/view?usp=sharing |
| The Fiend 2K26 Backport | 14533 / 2026-11-01 | wwe 2k19 | 317.7 MB (`The Fiend 2K26 Port.rar`) | https://drive.google.com/file/d/1ov5tvr0XuVZ9Uzw6bId79vW-HXHdY6AD/view?usp=sharing |

The Kelly Kelly / HBK / Eddie trio share one author (PWM owner 76561199828638648, "foste"); his other uploads are ports *into* 2K26 (Umaga 2K22→2K26, Ashante 2K24→2K26) — no further 2K26 backports from him. The Fiend backport author (76561198816016521, 43 uploads) has no other 2K26 backports.

**The Backporter tool (PWM id 14498)** is the workflow behind these: a Windows tool that converts 2K26 models to 2K25 format. Its existence (Oct 2026, 286 downloads) means more backports may appear over time — worth a re-check in a few weeks. Related free tool found via search: **Gorilla Model Formatter 1.1.2** (Patreon, free public post, 2026-10-14) converts 2K25/2K24 wrestlers *to* 2K26 — the reverse direction, but relevant tooling: https://www.patreon.com/GorillaModding/posts/free-gorilla-1-1-172064636

## Sources checked

### Pro Wrestling Mods (prowrestlingmods.io) — PRIMARY, fully enumerated via public API
- **Full 2K26 census: 446 approved mods** (game filter, all 5 pages pulled 2026-11-22; raw JSON in `raw/pwm_all_2k26_full.json`). Categories: character 216, gfx 125, arena 36, championships 22, animation 12, weapons 11, packs 9, tool 5, sound 3, misc 2, matches 2, interface 2, moves 1.
- **60+ targeted API searches** (raw JSON in `raw/pwm_*.json`): "2K26 port", "port pack", "base model", "stock", "extracted", "backport", "2k26 backport", "ported from 2k26", "bakedfile", "CAK", "jsfb", "mcd", "dump", "ripped", "hidden", "decrypted", "model pack", "roster pack", "unlock", plus all 14 target names. "decrypted", "2K26 to 2K25", "extracted files", "2k26 files", "model dump", "2k26 source", "resource pack", "stock model", "DLC unlock", "roster unlock" all returned **0 results**.
- **Target-name result:** no 2K26 mod exists on PWM for Foley/Cactus/Mankind/Dude Love, Kurt Angle (character — only a '01 custom GFX), RVD, Abyss, New Jack, Khali, Muta, Lita, or Rey Fenix. Closest: "Stunning" Steve Austin 9 Attire Pack (id 14633, 2026-11-20, MEGA, 210.1 MB — custom WCW-era attires, not stock), Boogeyman '05 (id 14522 — already in hand in pwm-free/), Elias 2K22 stage/ring performance animation ports (id 14581), Eddie Guerrero '04 (id 14477 — already in hand).
- **WAYS DEAD 2K26 PORT LIBRARY** (id 14076, 2026-05-31, 3,735 dl — the most-downloaded 2K26 pack): Drive folder listed 2026-11-22 — **7 subfolders only**, all ports INTO 2K26: Bruno Sammartino, Fatu, George Steele, Harley Race, Jake Roberts, Ricky Steamboat, Samu (all `_PORTED`). Wrong direction for the prize; no stock 2K26 models inside. Folder: https://drive.google.com/drive/folders/1hvknuTmSsiML1LaLV7T8KUAv62rjVPXr
- **"Complete Port Pack" series** (Titus O'Neil, Ted DiBiase, Shane McMahon, John Cena, Zeus, Bad Bunny, Jerry Lawler): all 2K23/2K24 → 2K25 ports, not 2K26 source.
- **"2K26 Port" titled mods for game WWE 2K26** (Bobby Lashley, Carlito, Carmella, Elektra Lopez, Blair Davenport, Sanga, Veer, Roode ×2, Undertaker WM25, HBK WM25, Bad Bunny): all ports of older-game models INTO 2K26. Not stock 2K26.
- **Tools for 2K26 (5):** BoothLab (id 14624, Drive), AudienceLab (id 14529, Drive), AltBelts (id 14500, Drive), Arena Builder (id 14054, vynx.dev), Quick-Port Blender Plugin (id 14011, vynx.dev, 1,010 dl). No extractor/unpacker among them.
- **Sound for 2K26 (3):** Howard Finkel announcer replacement (id 14480 — Patreon link, gated), Moochoman Audio Taunts 2k26 update (id 14395, OneDrive), Konosuke Takeshita Call Names (id 14046, MediaFire). No extracted 2K26 sound set. Related: "Show Themes 1996-2006" (id 13936, packs, 299 dl) and "ERAS 2K26" arena (id 14151, 772 dl) are custom/retro audio, not 2K26 rips.
- **.jsfb / tables:** no extracted `.jsfb` table pack found. The "jsfb" search matched only descriptions (commentary/GFX mods for older games; two 2K26 arenas — Survivor Series 2009 id 14184, One Night Stand 2008 id 14153 — mention jsfb in their build, but are arena mods, not table dumps).
- **Move/animation packs of note (not the prize, but real extracted-motion content):** Tribute Move Boizzz Big Move Pack — The Ports Pack Part 1 (id 14484, 2,095 dl) and 9-9 Game Update Match (id 14402, 2,032 dl); Dexters Move Pack (id 14618); GOLDEN MODDERS Move/Weapon Pack (id 14539).
- **Already-in-hand check:** pwm-free/ now has 154 entries; the 11 2K26-tagged items there (Big Boss Man, Boogeyman '05, Bray Wyatt 2018, Eddie Guerrero '04, Extreme Invitational Pack, Hollywood Hogan '98, Kaval '10, Kobashi, Matt Hardy V1, Ric Flair '97, Vader Raw '12) were not re-downloaded. Older-game Abyss/Cactus Jack/Khali/Muta files in pwm-free/ are NOT 2K26 models.

### GameBanana — checked, effectively empty for 2K26
- A WWE 2K26 hub exists (https://gamebanana.com/games/24344) but no GameBanana-hosted 2K26 mod surfaced in any search; the 2K modding scene does not live there. (Direct page fetch failed on a browser-worker error, not a site block; characterization rests on search, which returned zero GB mod pages.) **Not 2K26-relevant as a source.**

### Nexus Mods — checked, 2 files only, neither is extracted game content
- WWE 2K26 section has a handful of files (confirmed by two independent roundups): **WWE 2K26 VRAM Bypass** (imFrankenstein — spoofs the 6GB VRAM startup check) and **WWE 2K26 TV Quality ReShade** (ChibaGamingJP — a visual preset). No models, no extracted files. **Not 2K26-relevant for the prize.**

### SmackTalks.org — checked; one strong sound find, no model files
- **WWE 2K26 Sound Editor – Temporary Community Release** (forum thread, surfaced via search snippets + activity stream): a community tool that opens/browses/exports 2K26 Wwise `.pck` archives (export WEM/Opus, bulk-export, replace audio, save modified PCK) and ships a `data.xml` sound database — **~376 identified music tracks + 28,000+ ring-announcer entries**, with sound IDs carried over from 2K25 where consistent. This is the closest thing found to a (b)-class extracted-sound resource. Direct thread URL was not captured (search only surfaced the activity stream); start at https://smacktalks.org/forums/discover/ or the related thread https://smacktalks.org/forums/topic/82999-any-news-on-sound-editor-for-2k26/
- Same forum, "Any news on Sound Editor for 2K26?" thread: the established Sound Editor dev (TheVisitorX) posted ~Nov 18 that beta-1 would publish "this weekend" — may be out now; not verified.
- Rest of recent activity is 2K19/2K14/SvR-era (Wrestling Legends 1.2, SvR Anthology, 2K19 string sheets). No 2K26 model/CAK threads found.

### YouTube mod showcases — checked via search results + page text (no video visits claimed)
- **No showcase links to extracted 2K26 game files.** What exists: PWM/Patreon/Discord showcase channels (GamerzZone19, SmackTalks, TheNinjaX21 "10 WWE 2K26 Mods That Make 2K Look BAD"), Community Creations round-ups (in-game CAWs, not files), and Patreon-gated arena/mod showcases (Prince's Nuketown arena — $10/mo tier; rev_studio MITB 2026 arena — Patreon early access).
- **HADY Modder "WWE 2K26 v1"** (youtube.com/watch?v=9NZymFC4q1E): a total-conversion patch for an older game (200+ superstars, 95 arenas) themed as 2K26 — NOT extracted 2K26 files.
- **PSP/PPSSPP "2K26" mods** (Born For Gamers GENESIS, LETSKI × HADY): patches of old PSP games, irrelevant.
- Operation Sports "How To Download Mods In WWE 2K26" confirms the landscape: PWM is the free hub; the installers (Tribute, CakeView) are Patreon-gated.

### Gated finds (noted, not chased)
- JOEMASHUPS Perry Saturn 2K26 — still Patreon early-access only (already known).
- Prince Nuketown/Rust arenas — Patreon $10/mo tier.
- Gorilla Sweat v1.0, HCTP Finishers pack — GorillaModding Patreon ($6 tier, Discord).
- PYRAMID_MODS 2K26 menu UI / start screens — Patreon.
- Banshee, JakeyMods (MJF Port, Kyle Fletcher, AJ Styles '26), KLARQUE — Patreon/Discord.
- Tribute / CakeView installers — Patreon-gated (needed to *install* PWM mods in-game, not needed to read the .mcd files).

## Coverage mapping — what this unblocks

**Blocked CAKs (bf51/52/56/57/60/61/80/90/100):** cannot be mapped at CAK granularity — backports carry no record of which CAK their model came from. What the 5 backports prove is that **stock 2K26 character models are extractable and circulating in small numbers**; each backport is one fewer model the unpack has to produce, but with no CAK attribution.

**Stock charIds (target list):**

| Target | Status on modding sites |
|---|---|
| Mick Foley 144, Cactus Jack 245, Mankind 246, Dude Love 247 | No 2K26 mod of any kind on PWM. (Older-game Cactus Jack already in pwm-free/.) |
| Kurt Angle 105 | Only a '01 custom GFX pack for 2K26 (id 14190). No model. |
| Steve Austin 101 | "Stunning" Steve Austin 9 Attire Pack (id 14633, 210 MB, link-only) — custom WCW-era attires on 2K26, not stock .mcds. |
| RVD 116 | No 2K26 mod. |
| Elias brothers | Animation-only ports from 2K22 (id 14581). No model. |
| Abyss 1347, New Jack 1349, Khali 419, Muta 1117, Lita 124, Rey Fenix 1453 | No 2K26 mod of any kind. (Older-game Abyss/Khali/Muta already in pwm-free/.) |
| Boogeyman 970 | Boogeyman '05 2K26 mod already in hand (pwm-free/, slot 970). |
| Eddie Guerrero (not on target list) | **IN HAND** — Summerslam 2005 stock 2K26 model, slot 118 (2K25), verified. |
| The Fiend, Kelly Kelly, HBK '97, Rey Mysterio (not on target list) | Backports confirmed live, link-only (see table above). |

**Sound:** the SmackTalks 2K26 Sound Editor + data.xml (376 tracks, 28k+ announcer entries) is the only extracted-2K26-audio resource found; it is a tool + ID database, not the audio files themselves. No extracted `.pck`/`.wem` set found on modding sites.

**Textures / .jsfb tables:** nothing found. No texture pack, no table dump, no "extracted files" resource pack on any modding site.

## Gaps (honest)

1. **No bulk source exists on modding sites.** The 5 backports are one-offs by 3 authors; there is no pack, no library, no dump. The other 3 hunters' fronts (GitHub, archive.org, general web/file hosts) are the remaining hope for bulk extracted content.
2. **The 4 link-only backports are unverified inside.** Sizes check out via MEGA API / Drive HEAD, but contents (slot numbers, whether baseModel.mcd is complete) are unconfirmed — the Eddie file is the only one opened. Kelly Kelly (32 MB) + HBK (32 MB) are the cheapest to verify when disk allows (~64 MB combined).
3. **The Fiend backport (318 MB)** is the largest single stock-2K26 model available free; too big for current disk headroom.
4. **SmackTalks Sound Editor direct thread URL not captured** — search only surfaced the activity stream. A browser visit to the forum (or its search) is needed to get the download link.
5. **GameBanana hub page fetch failed** (browser-worker error, not a site block) — hub characterized via search only. Low risk: no GB-hosted 2K26 mod appeared in any search.
6. **Discord is where the scene actually lives** (modder Discords, Patreon Discords, PWM Discord) and is outside this front's reach — backports may be circulating there first. The PWM listing is the public record; Discord-only drops would not appear here.
7. **PWM search is substring/token-based** (e.g. "mcd" matched "McDonagh"); the full 446-mod 2K26 census + owner-listing cross-checks are the guard against missed items, but a backport titled without "2k26"/"port"/"backport" in title or description could still hide. The census title scan found nothing else suspicious.

## Method notes (for the next hunter)
- PWM API: `GET https://api.prowrestlingmods.io/api/data/2km_uploads` with `X-API-Token` (re-fetchable from the PWM homepage Nuxt config — see `~/workspace/joemashups-pull/REFRESH-2026-11-21.md`). Useful params: `search=`, `owner=`, `game=`, `approved=1`, `per_page=`, `page=`. Game filter `game=WWE 2K26` works.
- MEGA file sizes without downloading: direct MEGA API `POST https://g.api.mega.co.nz/cs?id=0` with `[{"a":"g","p":"<handle>"}]` returns `s` (size). (mega.py in `~/.mega-venv` is currently broken by a stale `pathlib` backport shadowing stdlib on Python 3.12; `megadl` works fine.)
- Drive file sizes without downloading: `curl -I` on `drive.usercontent.google.com/download?id=<id>&export=download&confirm=t` returns `Content-Length` + filename.
- Drive folder listing without API key: `https://drive.google.com/embeddedfolderview?id=<folder>` returns server-rendered HTML with `flip-entry-title` divs.
- Raw API responses saved in `raw/` (60+ search dumps + full 2K26 census) for re-analysis without re-hitting the API.
