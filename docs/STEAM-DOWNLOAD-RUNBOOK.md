# Steam Download Runbook — Wrestling Games on the Oracle VM

**Status:** Ready to run the moment the Oracle VM exists.
**Written:** 2026-11-19 · **Author:** Muse (steam lane) · **Owner approval:** Mars ordered these Steam downloads directly.
**Destination:** drop into Bannon `docs/` on branch `wwe2k-wireup` (the wiring lane commits it).

This runbook is written for an agent with **no prior context**. Follow it top to bottom.
Do not skip the pre-flight. Do not download anything from the Muse sandbox VM — Steam
downloads provably cannot run there (the sandbox proxy blocks the Steam protocol, and
steamcmd segfaults on Ubuntu 24.04). Everything here runs on the **Oracle VM** (direct
internet, 200 GB disk).

---

## 0. The verdict up front (read this first)

**SEQUENTIAL, one 2K game at a time. All three games do NOT fit at once.**

| Game | Steam app | Installed size | Download size |
|---|---|---|---|
| Wrestling Empire | 1620340 | ~200 MB | ~200 MB |
| Fire Pro Wrestling World | 564230 | ~4 GB | ~4 GB |
| WWE 2K25 | 2878960 | **102.5 GB** | 99.3 GB |
| WWE 2K26 | 3717070 | **144.2 GB** | 139.7 GB |
| WWE 2K24 | 2315690 | ~90 GB | ~85 GB (est.) |

Sizes for 2K25/2K26 are SteamDB depot figures, verified 2026-11-19 (single content depot
each — see §3). 2K25 + 2K26 together = **247 GB**, already over the 200 GB disk before any
extraction workspace. Even 2K25 + 2K24 (~193 GB) leaves no working room.

**The loop, per 2K game:** download → extract what we need → push the pieces to the repos
→ **delete the game from the VM** → verify free disk → next game. The two Unity games are
tiny (4.2 GB combined) and can ride along with anything — do them first to prove the
pipeline end to end before touching a 100 GB download.

**Order of work:**
1. Wrestling Empire + Fire Pro (prove the pipeline, ~30 min total).
2. WWE 2K25 (the main target — movesets, CAW, models).
3. WWE 2K26 (newest systems; biggest download — 140 GB).
4. Any other WWE 2K game Mars owns (library list first — §2), only as the parent directs,
   and only after the live archive.org re-check (§1.4) — most older 2K games are already
   on archive.org, so Steam may not be needed for them at all.

**What "done" means per game:** the download verified (§3.5), the extraction verified
(§6), the pieces pushed to the repos (§5), the VM disk cleaned (§5.4), and a pull-log
entry written (§5.5). A game is not done when the download finishes — it is done when the
pieces are in the repos and the disk is clean.

---

## 1. Pre-flight (do all of this before any download)

### 1.1 VM specs — what the machine must be

- **OS:** Ubuntu 24.04 x86_64 preferred. If the VM is Oracle Linux 8/9, the `apt` commands
  below become `dnf` — the tool steps are otherwise the same.
- **Architecture check FIRST** (Oracle's free Ampere A1 shape is ARM, and the saved
  DepotDownloader binary is x86-64):
  ```bash
  uname -m            # x86_64 -> use the saved binary; aarch64 -> see the ARM note in §1.2
  df -h /             # must show ~200 GB total; need >= 150 GB free before 2K26
  free -h             # 12 GB RAM (A1) is fine; 1 GB micro shapes are NOT - use the A1
  nproc
  ```
- **Disk layout** (create once):
  ```bash
  sudo mkdir -p /data/steam /data/extract /data/tools /data/stage
  sudo chown -R $USER:$USER /data
  ```
  - `/data/steam/<game>/` — raw DepotDownloader output (deleted after each game).
  - `/data/extract/<game>/` — extraction workspace (deleted after each game).
  - `/data/tools/` — DepotDownloader, AssetRipper, 2K tools (kept).
  - `/data/stage/` — pieces staged for git push (deleted after each push).
- **Network:** the VM must reach the open internet directly (no proxy). Test:
  ```bash
  curl -sI https://store.steampowered.com | head -1
  curl -sI https://github.com | head -1
  curl -sI https://archive.org | head -1
  ```
  All three must answer. If any fails, stop — the VM is not ready.
- **Long sessions:** downloads run for hours (2K26 is ~140 GB). Run everything inside
  `tmux` so a dropped SSH connection does not kill a download:
  ```bash
  sudo apt update && sudo apt install -y tmux p7zip-full unzip curl jq git python3-pip file
  tmux new -s steam
  ```

### 1.2 DepotDownloader — copy the saved binary (no dotnet install needed)

The binary is already saved on the Muse VM at `~/workspace/depotdownloader/DepotDownloader`.

**Verified facts (2026-11-19):** it is DepotDownloader **v3.4.0** (latest release,
2025-05-09), a **self-contained** single-file Linux x86-64 build bundling the .NET 9.0.0
runtime (79 MB). It runs with only system libraries (`libc`, `libstdc++`, `libgcc`) —
**no `dotnet` install is needed on the Oracle VM.** `--version` output confirmed:
`DepotDownloader v3.4.0+c553ef4d... / Runtime: .NET 9.0.0 on Ubuntu 24.04.5 LTS`.

```bash
# From the Muse VM (or wherever the saved copy lives) - copy to the Oracle VM:
scp ~/workspace/depotdownloader/DepotDownloader oracle:/data/tools/
scp ~/workspace/depotdownloader/dd.zip oracle:/data/tools/   # backup zip, same build
ssh oracle 'chmod +x /data/tools/DepotDownloader && /data/tools/DepotDownloader --version'
```

Expected output: `DepotDownloader v3.4.0...` — if you see that, the tool works. If it
errors about a missing shared library, install it (`sudo apt install -y libstdc++6`
covers the usual case) and retry.

**ARM note:** if `uname -m` says `aarch64`, the saved x86-64 binary will NOT run. Download
the ARM64 build of the same release instead (verified URL pattern from the GitHub API,
2026-11-19):

```bash
curl -fsSL -o /data/tools/dd-arm64.zip \
  https://github.com/SteamRE/DepotDownloader/releases/download/DepotDownloader_3.4.0/DepotDownloader-linux-arm64.zip
unzip -o /data/tools/dd-arm64.zip -d /data/tools/ && chmod +x /data/tools/DepotDownloader
```

**Fallback if the copy is unavailable:** the x86-64 zip is at
`https://github.com/SteamRE/DepotDownloader/releases/download/DepotDownloader_3.4.0/DepotDownloader-linux-x64.zip`
(release page: https://github.com/SteamRE/DepotDownloader/releases — verified live 2026-11-19).

**Do NOT use steamcmd on this job.** It is not needed (DepotDownloader replaces it) and
the old 32-bit steamcmd binary segfaults on Ubuntu 24.04.

### 1.3 Other tools to install on the VM

| Tool | What for | Install | Status 2026-11-19 |
|---|---|---|---|
| **AssetRipper 2.0.0** (linux_x64) | Unity extraction (Wrestling Empire, Fire Pro) — **primary** | See §1.3a | ✅ Release verified via GitHub API (2026-08-24) |
| **AssetStudio v0.16.47** | Unity extraction fallback | GitHub release zip | ⚠️ Windows GUI build; not the Linux primary |
| **Aurora Forge / CAK Foundry** | 2K25/2K26 `.cak` extraction — **primary for 2K25/2K26** | https://auroraforge.live | ⚠️ See §1.3b — direct links dead, site is live |
| **ARC Tool** (Grix) | `.pac` extraction (2K19 and older) | Pro Wrestling Mods | ⚠️ No direct download URL verified — see §1.3c |
| **CakeTools / Cake View / Cake Hook** | 2K22–2K25 `.cak` work | Pro Wrestling Mods / Discord | ⚠️ Same as ARC Tool |
| **Data Editor** (Caveman) | Read `.pofo` / `.moveset` / `.team_info` / `.attire_names` | Pro Wrestling Mods | ⚠️ Same as ARC Tool |
| **CCT** (TheVisitorX) | Install POFO/MOVESET/PAC by slot | Pro Wrestling Mods | ⚠️ Same as ARC Tool |
| **X-Packer** (Tekken57) | PAC/PACH/HSPC/SDHC extraction | Commercial (paid) | ❌ **Do NOT buy** — standing rule: nothing is spent until Mars says go |
| **GENESIS** (2KLive) | All-in-one 2K19 suite (POFO, moveset, GFX) | https://github.com/2KLive/Genesis | ✅ Repo verified live; Windows-only |
| **Wine 64-bit** | Run the Windows-only 2K tools on Linux | `apt install wine64` | Fallback path — see §1.3c |
| **UnityPy** (Python) | Texture/audio fallback for Unity games | `pip install UnityPy` | Fallback only (no full model export) |
| **7-Zip / unzip** | Archives | `apt install p7zip-full unzip` | ✅ |

#### 1.3a AssetRipper (Unity primary)

```bash
cd /data/tools
curl -fsSL -o assetripper.tar.xz \
  https://github.com/AssetRipper/AssetRipper/releases/download/2.0.0/AssetRipper_linux_x64.tar.xz
mkdir -p assetripper && tar -xJf assetripper.tar.xz -C assetripper
ls assetripper   # expect the AssetRipper executable
```

**Important — AssetRipper is NOT a one-shot CLI.** The Free build is a web-server GUI.
There is no `AssetRipper <input> -o <output>` mode (that invocation silently does nothing
on current builds). The scripted path is **headless mode + HTTP calls** (routes read from
the AssetRipper.GUI.Web source; verify live with `--help` on the VM, since v2.0.0 is newer
than the published route notes):

```bash
cd /data/tools/assetripper
./AssetRipper --help            # confirm --headless and --port exist in this build
```

Full headless drive commands are in §4.1. If `--headless` is gone in v2.0.0, fall back to
running the GUI over X11 forwarding / VNC, or to UnityPy for textures + audio (models
then need the GUI path — do not fake it).

#### 1.3b Aurora Forge / CAK Foundry (2K25/2K26 `.cak` primary)

Aurora Forge v1.7.5a (Sept 2026) is the free tool that browses, extracts, rebuilds, and
verifies 2K26 `.cak` archives (tested against all 15 CAKs from the original 2K26 release
and v1.14/v1.16, including `bakedfile100.cak`). The newer NT100 line (v2.0) has a Linux
x64 build.

**Link status, verified 2026-11-19 — read carefully:**
- The GitHub repo linked from the Sept 2026 Patreon posts
  (`github.com/davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool`) now returns **404**
  (renamed, moved, or made private). Do not trust that URL.
- The direct Linux download URL from the Patreon post
  (`auroraforge.live/downloads/AuroraForge-NT100-2.0-Linux-x64.tar.gz`) returns **404**.
- The site itself, **https://auroraforge.live**, is live (install page crawled 2026-11-19)
  and says the free Stable line needs no Patreon or Discord. **Get the current download
  from the site's Downloads page at run time and record the working URL in the pull log.**

Aurora Forge does not ship an Oodle DLL — the game's own `oo2core_*.dll` (inside the
downloaded game folder) supplies decompression. Never delete the game folder before
extraction finishes.

#### 1.3c The Windows-only tools problem (ARC Tool, CakeTools, Data Editor, CCT)

These are the classic 2K modding tools and they are all **Windows .NET GUI apps**. There
is no verified direct download URL for any of them — the Pro Wrestling Mods wiki
(https://wiki.prowrestlingmods.io/books/tools-scripts/export/html — page verified live
2026-11-19, but its download buttons are JS-driven and yield no direct links) lists them
without fetchable URLs. They are distributed through **prowrestlingmods.io** (Steam login)
and the **Pro Wrestling Mods Discord**.

Plan for the Oracle VM:
1. **First choice — Aurora Forge (Linux build) for 2K25/2K26.** It covers CAK extraction,
   which is what 2K25/2K26 need. ARC Tool / CakeTools are only needed for older PAC-era
   games (2K19 and earlier) or for `.pofo`/`.moveset` reading (Data Editor).
2. **Second choice — Wine.** Install Wine and try the tools under it:
   ```bash
   sudo apt install -y wine64 winetricks
   winetricks dotnet48   # most of these tools are .NET Framework apps; needs a 64-bit prefix
   wine /data/tools/arctool/ARCTool.exe   # smoke-test with --help or a tiny PAC if the tool has one
   ```
   Wine + .NET Framework is flaky. If a tool crashes under Wine, record the exact error
   and move to step 3 — do not burn more than ~30 minutes fighting Wine per tool.
3. **Fallback — a Windows machine.** The tools run natively on Mars's PC (where his Steam
   games are installed) or on a Windows VM. If the Linux path fails, the parent re-routes
   the extraction step — the downloads themselves are still done and still valid.
4. **Repo tooling first for Yukes PAC (2K19 and older):** western-heart's wrestling-game
   lane already has PAC tooling that applies to the Yukes PAC family (see
   `teardown/wwe-2k/WWE2K15-23-ACQUISITION.md`, "Extraction notes"). Use the repo's own
   tools before reaching for a Windows binary.

### 1.4 The archive.org-first check (REQUIRED — repo law, before every Steam download)

Western-heart repo law (`teardown/TEARDOWN-SOURCES.md`, "ARCHIVE-ORG-FIRST LAW", owner
2026-11-06): **for ANY game acquisition, archive.org is checked FIRST** — live, via its
search/metadata API, with the item's actual files inspected (names, sizes, formats).
Only when archive.org verifiably does NOT have the game do we move to another source.
A stale "not on archive.org" note is NOT a check. Every acquisition brief names the
archive.org check and its date.

Steam remains the authorized route for these games per Mars's direct order — but the
check still happens, is still recorded, and its result still decides whether Steam is
*needed* (e.g. for older 2K games already on archive.org, prefer the archive copy and
skip the Steam download).

**Exact calls (run on the Oracle VM, or anywhere with internet):**

```bash
# Step 1 - search by title (replace the title per game):
curl -s "https://archive.org/advancedsearch.php?q=title%3A%28WWE+2K25%29&fl%5B%5D=identifier&fl%5B%5D=title&fl%5B%5D=downloads&rows=20&output=json" | python3 -m json.tool

# Step 2 - for each plausible hit, inspect its actual files:
curl -s "https://archive.org/metadata/<IDENTIFIER>" | python3 -c "
import json,sys
d=json.load(sys.stdin)
print('title:', d.get('metadata',{}).get('title'), '| mediatype:', d.get('metadata',{}).get('mediatype'))
for f in d.get('files',[]):
    print(f\"{int(f.get('size',0))/1e9:8.2f} GB  {f.get('name')}\")"
```

**How to judge the result:**
- **Counts as "archive.org HAS the game"** only if the item hosts actual game data files:
  a multi-GB archive/installer (`.7z`, `.zip`, `.rar`, `.iso`) whose name matches the game.
- **Does NOT count:** a `.torrent` pointer file alone, a JPG cover image alone, videos /
  streams / reviews, a wiki dump, a mobile APK, or a mod of a different game.
- Record per game: date, identifiers found, file names + sizes, verdict. Put it in the
  pull log (§5.5) and in the runbook's check table below.

**Pre-check already done (2026-11-19, live API calls — re-verify at run time, catalogs change):**

| Game | archive.org result (2026-11-19) | Verdict |
|---|---|---|
| Wrestling Empire | Item `dl-wrestling-empire-p-eng-2021-fighting-1.66-portable-rutracker-6235638` exists but holds **only a .torrent pointer** (no hosted game files). Also an Android APK mod (not the PC game). | NOT hosted → **Steam justified** |
| Fire Pro Wrestling World | Item `fire-pro-wrestling-world` hosts a real file: `Fire.Pro.Wrestling.World.v2.15.2.rar` (**2.87 GB**). | **HAS it** (older repack, v2.15.2) → Steam still the authorized route per Mars's order (current build + his DLC); the IA copy is the recorded fallback |
| WWE 2K25 | 8 hits, all videos/streams — no game item. | NOT on archive.org → **Steam justified** |
| WWE 2K26 | Item `download-wwe-2-k-26-v-1.06-6-dlcs-for-pc-full-version` holds **only a JPG** — no game files. | NOT on archive.org → **Steam justified** |
| WWE 2K15–2K23 | On archive.org per the Oct 2026 live check (see table below). | **Re-check live before any Steam download** — prefer the archive copy |

Known archive.org identifiers for the older 2K games (verified live 2026-10-14, in
western-heart `teardown/wwe-2k/WWE2K15-23-ACQUISITION.md` — **re-verify each at run time**):

| Game | Identifier | File | Size |
|---|---|---|---|
| WWE 2K19 (Clean Steam Files) | `WWE_2K19_CSF` | `WWE 2K19 [Build 3467910].7z` | 50.96 GB |
| WWE 2K15 (Clean Steam Files) | `WWE_2K15_CSF` | `WWE_2K15_CSF.7z` | 33.13 GB |
| WWE 2K23 | `wwe-2k23` | `WWE 2K23/WWE 2K23.7z` | 84.48 GB |
| WWE 2K18 | `wwe-2k18` | `WWE 2K18/WWE 2K18.7z` | 45.11 GB |
| WWE 2K17 | `wwe-2k17` | `WWE 2K17/WWE 2K17.7z` | 50.28 GB |
| WWE 2K16 | `wwe-2k16` | `WWE 2K16.7z` | 44.20 GB |
| WWE 2K19 (repack) | `wwe-2k19` | `WWE 2K19/WWE 2K19.7z` | 49.51 GB |
| WWE 2K20 (Clean Steam Files) | `WWE_2K20_CSF` | `WWE_2K20_CSF.7z` | 53.62 GB |

Do NOT pull `wwe-2-k-14` / `wwe-2-k-14_202111` (mislabeled — actually SvR2011 PSP) or
`wwe-2-k-14_202407` (PSP mod, not the real 2K14). The true 2K14 full game was not found
on archive.org as of Oct 2026.

### 1.5 Mars's Steam login + Steam Guard

DepotDownloader needs Mars's Steam account (these are paid games; anonymous login cannot
download them). You need from Mars, at the moment of the first download:

1. **Steam username** (not the display name — the login name).
2. **Steam password** — typed interactively, never pasted into chat logs or shell history.
   Run DepotDownloader **without** `-password` and let it prompt.
3. **Steam Guard approval** — one of:
   - **Mobile app approval** (default): Mars taps "Approve" in the Steam mobile app when
     prompted. Easiest if his phone is in hand.
   - **Steam Guard code** (5-character code from the app or email): pass `-no-mobile` to
     prefer code entry instead of the app prompt.
   - **QR code**: pass `-qr` and Mars scans the code with the Steam mobile app.

**Do the login once, then persist it.** The first command uses `-remember-password`, which
saves the session key so later downloads do not ask for Guard again. Run all later
commands from the same working directory and with the same `-username`:

```bash
cd /data/tools
# First login - prompts for password, then Guard approval. Mars must be present.
./DepotDownloader -app 1620340 -os windows -osarch 64 -username '<MARS_STEAM_USER>' \
  -remember-password -dir /data/steam/wrestling-empire
```

(Downloading Wrestling Empire *is* the login test — it is 200 MB, so a failed login costs
nothing. Do not test the login against a 100 GB game.)

**Rules:**
- Never write the password to a file, a script, or a log. If you must script the login,
  read the password from stdin at run time.
- If Mars is not available when the VM is ready, do everything else in this runbook
  (pre-flight, archive.org checks, tool installs, library listing via API key if one
  already exists) and wait for him for the first login. Do not guess credentials.
- If a login fails with "InvalidPassword" or a rate-limit error, wait 30 minutes before
  retrying. Repeated failed logins can lock the account.
- DepotDownloader and the Steam client can conflict if they share a LoginID. If Mars is
  logged into Steam on his PC at the same time, add `-loginid <some-number>` (any unique
  32-bit integer, e.g. `123456`) to the DepotDownloader commands.

---
## 2. List Mars's owned games first (which 2K games he actually has)

Mars says he owns every WWE 2K game (western-heart `teardown/wwe-2k/WWE2K-PULL-STATUS.md`,
2026-10-23, his words: "I goddamn own every fucking WWE 2K game"). Verify the claim
against his real library before downloading — the library list is the source of truth,
not the claim.

### 2.1 Steam Web API method (primary)

Needs a Steam Web API key (Mars generates it once, logged in, at
https://steamcommunity.com/dev/apikey) and his 64-bit SteamID (find it at
https://steamid.io by pasting his profile URL, or from his profile page).

```bash
STEAM_API_KEY='<key>'      # from Mars; treat like a password, do not log it
STEAMID64='<64-bit id>'

curl -s "https://api.steampowered.com/IPlayerService/GetOwnedGames/v1/?key=$STEAM_API_KEY&steamid=$STEAMID64&include_appinfo=true&format=json" \
  | python3 -c "
import json,sys
d=json.load(sys.stdin)['response']
games=d.get('games',[])
print('total owned:', d.get('game_count'))
for g in sorted(games, key=lambda x: x['name']):
    if 'wwe' in g['name'].lower() or 'wrestling' in g['name'].lower() or 'fire pro' in g['name'].lower():
        print(f\"{g['appid']:>8}  {g['name']}  ({g.get('playtime_forever',0)//60}h played)\")"
```

### 2.2 Public-profile fallback (no API key)

If Mars's Steam profile is public (or he makes it public briefly):

```bash
curl -s "https://steamcommunity.com/id/<VANITY>/games/?tab=all&xml=1" | grep -i -E "wwe|wrestling|fire pro"
```

Replace `<VANITY>` with his custom profile name. If the profile is private this returns
nothing — use method 2.1.

### 2.3 App ID table — verified 2026-11-19 (use these, not memory)

All IDs below were verified against the Steam store API and/or SteamDB on 2026-11-19.
**Corrections found during verification — the western-heart 2K19 README is wrong:**
`teardown/wwe2k19/README.md` says 2K19 is app **846350** — that ID is actually "The Path
of Motus Soundtrack". The real 2K19 app is **817130**. (Flagged for the wiring lane to fix
in the repo.) Similarly 2K23 is **1942660** (not 1985510, which is "Ukraine War Stories"),
2K16 is **385730** (not 385760, which is NBA 2K17), 2K18 is **664430** (not 537800, which
is Bomber Crew).

| Game | App ID | Status on Steam | Depot (content) | Installed |
|---|---|---|---|---|
| Wrestling Empire | 1620340 | On sale | — | ~200 MB |
| Wrestling Empire Demo | 1646420 | On sale | — | ~200 MB |
| Fire Pro Wrestling World | 564230 | On sale | — | ~4 GB |
| WWE 2K15 | 240460 | Delisted | — | ~33 GB |
| WWE 2K16 | 385730 | Delisted | — | ~44 GB |
| WWE 2K17 | 510510 | Delisted | — | ~50 GB |
| WWE 2K18 | 664430 | Delisted | — | ~45 GB |
| WWE 2K19 | **817130** | Delisted | — | ~51 GB |
| WWE 2K20 | 1015500 | Delisted | — | ~54 GB |
| WWE 2K22 | 1255630 | Delisted | — | ~60 GB (est.) |
| WWE 2K23 | **1942660** | Delisted | — | ~84 GB |
| WWE 2K24 | 2315690 | On sale | — | ~90 GB |
| WWE 2K25 | 2878960 | On sale | **2878961** | **102.5 GB** |
| WWE 2K26 | 3717070 | On sale | **3717071** | **144.2 GB** |
| WWE 2K Battlegrounds | 1142100 | On sale | — | ~15 GB (est.) |

**Delisted ≠ undownloadable.** DepotDownloader downloads delisted games fine as long as
the account owns them — delisting only removes the store page. The 2K19/2K20/2K22
READMEs in western-heart already note this ("Delisted — needs Steam auth").

**DLC:** each DLC pack is its own app with its own depot(s) (e.g. 2K25's DLC packs).
The base-game download does NOT include DLC content. If the library list shows DLC packs
Mars owns, download each DLC app the same way (`-app <dlc-appid>`) into the same game
folder — DepotDownloader merges them. DLC is lower priority than the base game; do it
only if the parent asks for specific DLC wrestlers/arenas.

**Save files / Community Creations are NOT in the depots.** Mars's created wrestlers,
arenas, and other creations live in his Steam Cloud saves
(`userdata/<steamid3>/<appid>/remote/`), which DepotDownloader cannot download. Getting
his creations is a separate step: copy them from his PC's Steam folder later. Do not
claim the creations came down with the game.

---

## 3. DepotDownloader commands (the downloads)

### 3.1 Rules for every command

- **Always pass `-os windows -osarch 64`.** The VM is Linux, and DepotDownloader defaults
  to the host OS — without these flags it downloads the Linux depots (which do not exist
  for these games) and you get nothing.
- **Always pass `-username '<user>'`** (and `-remember-password` on the first run).
- **Always pass `-dir`** with the layout from §1.1.
- **Run inside tmux** (§1.1). A 100 GB download takes hours.
- **One game at a time.** Never run two DepotDownloader instances against the same
  account without different `-loginid` values — and even then, prefer sequential: two
  big downloads share the same network and the same disk.
- **Resume is free.** If a download is interrupted, re-running the same command resumes
  (DepotDownloader skips chunks already on disk). Use `-validate` on the resume pass to
  checksum what is already there.

### 3.2 The commands

```bash
cd /data/tools
U='<MARS_STEAM_USER>'   # set once per session; never echo it into a log

# --- 1. Wrestling Empire (200 MB - also the login test, see §1.5) ---
./DepotDownloader -app 1620340 -os windows -osarch 64 -username "$U" \
  -remember-password -dir /data/steam/wrestling-empire

# --- 2. Fire Pro Wrestling World (~4 GB) ---
./DepotDownloader -app 564230 -os windows -osarch 64 -username "$U" \
  -dir /data/steam/fire-pro

# --- 3. WWE 2K25 (~103 GB - depot 2878961, public branch, build 20915020) ---
./DepotDownloader -app 2878960 -os windows -osarch 64 -username "$U" \
  -dir /data/steam/wwe2k25

# --- 4. WWE 2K26 (~144 GB - depot 3717071, public branch, build 26478166) ---
./DepotDownloader -app 3717070 -os windows -osarch 64 -username "$U" \
  -dir /data/steam/wwe2k26

# --- 5. Any other owned 2K game (from the §2 list), same pattern ---
./DepotDownloader -app <APPID> -os windows -osarch 64 -username "$U" \
  -dir /data/steam/wwe2k<YY>
```

**Demo note:** the Wrestling Empire Demo (1646420) is a separate app. Download it only
if the parent asks — the full game supersedes it.

**Branch flags:** none needed. All of these download from the default `public` branch.
Only add `-branch <name> -branchpassword <pass>` if the parent explicitly names a beta
branch (e.g. for an older build) — and note that Steam lets publishers block old-manifest
downloads, so an old build may 401 even with the right credentials.

### 3.3 Selective download — how to shrink a 2K game

**Depot-level selection does NOT work for 2K25/2K26.** Each has exactly **one** content
depot (2K25: 2878961; 2K26: 3717071 — SteamDB, verified 2026-11-19). There are no separate
language depots or DLC depots to skip; the only other depot is the small VC++
redistributable (tens of MB — irrelevant to the disk budget either way). So "download only the needed depots"
is a dead end for these two games.

**File-level selection DOES work, via `-filelist`.** This is the tool for the job when
the full game does not fit or when only part of it is needed:

```bash
# Step 1 - download just the manifest (a human-readable file list, no game data):
./DepotDownloader -app 2878960 -depot 2878961 -manifest-only -username "$U" \
  -dir /data/steam/manifests-2k25

# Step 2 - look at the manifest, find the paths you want, write a filelist.
# One path per line; prefix with "regex:" for pattern matching.
cat > /data/steam/filelists/2k25-creation.txt <<'EOF'
regex:.*\.cak$
regex:.*\.pac$
regex:pac/edit/.*
regex:.*\.pofo$
regex:.*\.moveset$
regex:.*\.team_info$
regex:.*\.attire_names$
EOF

# Step 3 - download only the listed files:
./DepotDownloader -app 2878960 -depot 2878961 -filelist /data/steam/filelists/2k25-creation.txt \
  -os windows -osarch 64 -username "$U" -dir /data/steam/wwe2k25
```

**Honest limits of the filelist trick for 2K25/2K26:** most of the game's content lives
inside a few giant baked `.cak` files (2K26 has 15 CAKs; `bakedfile100.cak` is the biggest
single file). A filelist can skip the videos and audio, but it cannot reach *inside* a
`.cak` — if you need the CAW parts, you download the whole CAK that holds them. In
practice the filelist saves roughly the video/audio share (~15–25 GB); the CAKs are still
most of the download. **Default to the full download for 2K25** (it fits: 103 GB + room).
Use the filelist path for 2K26 if disk is tight, or if the parent only wants specific
CAKs — and always record which files were skipped in the pull log.

For the older PAC-era games (2K19 and earlier), the filelist trick works much better:
the content is thousands of small `.pac` files, so you can pull just `pac/edit/` (creation
suite), `pac/ingame/motion/` (animations), and the `ch*.pac` character files and skip the
rest. The western-heart selective-extraction doc
(`teardown/wwe-2k/WWE2K-SELECTIVE-EXTRACTION.md`) estimates creation-suite-only at 2–5 GB
vs 50–60 GB for the full game. Target paths for PAC-era games:

```
pac/edit/bbtemplate.pac   pac/edit/default.pac   pac/edit/edit.pac
pac/edit/sample.pac       pac/edit/ch/           pac/edit/body/
pac/profile/profile_dat.pac
pac/ingame/motion/        ch*.pac (character models)
```

### 3.4 Download path layout (what lands where)

```
/data/steam/
├── wrestling-empire/     # -app 1620340
├── fire-pro/             # -app 564230
├── wwe2k25/              # -app 2878960  (contains WWE2K25.exe, *.cak, etc.)
├── wwe2k26/              # -app 3717070
├── wwe2k24/              # -app 2315690 (if pulled)
├── manifests-2k25/       # -manifest-only output (small text files, keep)
└── filelists/            # -filelist inputs (small text files, keep)
```

### 3.5 Verify each download before moving on

```bash
# Size check - compare against the SteamDB figures in §2.3:
du -sh /data/steam/wwe2k25        # expect ~103 GB (102.47 GiB)
find /data/steam/wwe2k25 -type f | wc -l   # record the file count

# Spot-check the load-bearing files exist:
ls -la /data/steam/wwe2k25/*.exe /data/steam/wwe2k25/*.cak 2>/dev/null | head
ls /data/steam/wrestling-empire/ | head      # expect the game exe + *_Data folder
ls /data/steam/fire-pro/ | head              # expect the game exe + *_Data folder

# Checksum pass - re-run with -validate; it verifies every file and re-downloads
# anything corrupt or missing. Do this once per game before extraction:
./DepotDownloader -app 2878960 -os windows -osarch 64 -username "$U" \
  -dir /data/steam/wwe2k25 -validate
```

**Pass criteria:** total size within ~2% of the SteamDB figure (or, for a `-filelist`
download, every listed file present), the game `.exe` present, and the `-validate` pass
reporting no errors. If the size is far off, the download is incomplete — re-run the same
command (it resumes) and check disk space (`df -h`) before assuming a Steam problem.

---
## 4. Per-game extraction

General rule: **extract into `/data/extract/<game>/`, never into the game folder.**
The game folder is the pristine download — extraction output goes elsewhere so a failed
extract never corrupts the source. Keep the game folder until the pieces are pushed
(§5); Aurora Forge needs the game's own Oodle DLL during extraction.

### 4.1 Wrestling Empire (Unity) — AssetRipper headless

**What the game is:** a Unity 3D game (low-poly). The download contains the game exe plus
a `Wrestling Empire_Data/` folder holding `resources.assets`, `sharedassets*.assets`,
level files, and AssetBundles. Expected outputs: **3D models** (wrestlers, arenas, props),
**textures**, **audio** (themes, SFX, crowd), **animation clips** (moves, entrances).

**Steps:**

```bash
# 1. Look at what came down:
find /data/steam/wrestling-empire -maxdepth 2 | head -40
du -sh /data/steam/wrestling-empire/*_Data 2>/dev/null

# 2. Start AssetRipper headless (verify --headless/--port with --help first - §1.3a):
cd /data/tools/assetripper
nohup ./AssetRipper --headless --port 44399 > /data/extract/assetripper.log 2>&1 &
sleep 10; curl -s -o /dev/null -w "%{http_code}\n" http://localhost:44399/   # expect 200

# 3. Load the game folder, then export a Unity project:
curl -s -X POST http://localhost:44399/LoadFolder -F "Path=/data/steam/wrestling-empire"
curl -s -X POST http://localhost:44399/Export/UnityProject \
  -F "Path=/data/extract/wrestling-empire" -F "CreateSubfolder=true"
# Both calls can take minutes for a big game - give them long timeouts (curl --max-time 3600).

# 4. Reset and stop the server when done:
curl -s -X POST http://localhost:44399/Reset
pkill -f AssetRipper
```

**What a good export looks like** (under `/data/extract/wrestling-empire/`):
`ExportedProject/Assets/` with `Texture2D/` (PNGs), `Mesh/` (OBJ/FBX), `AudioClip/`
(WAVs), `AnimationClip/` (`.anim` files), `MonoBehaviour/`/`TextAsset/` (game data and
text). Count each type and record the counts in the pull log.

**Fallbacks (in order):**
1. If the HTTP routes 404 in v2.0.0, check `http://localhost:44399/swagger/index.html`
   for the served API and adapt the calls; record the working routes.
2. If headless does not work at all, run the AssetRipper GUI over X11 forwarding or a
   VNC session on the VM and export by hand (Load Folder → Export → Unity Project).
3. Textures + audio only: `pip install UnityPy` and extract `Texture2D`/`AudioClip`
   from the `.assets` files with a short script. Models and animation clips need
   AssetRipper — UnityPy does not export rigged models usefully.

### 4.2 Fire Pro Wrestling World (Unity) — same treatment, different content

Same AssetRipper headless flow as §4.1, pointed at `/data/steam/fire-pro`, exporting to
`/data/extract/fire-pro`.

**Know what you are getting:** Fire Pro is a **2D sprite game**. There are no 3D wrestler
models to pull — the value is **sprite sheets** (wrestler sprites, pixel by pixel),
**portraits**, **audio** (entrance themes, SFX), **move/animation data**, and **text data**
(wrestler stats, move names). Do not report "no models found" as a failure — sprites are
the expected output. Look for the sprite atlases under the exported `Texture2D/` folder
and the move data under `TextAsset/` / `MonoBehaviour/`.

Also pull the game's **edit/wrestler data files** if they exist as loose files in the
download (Fire Pro stores created-wrestler data in its save dir, not the install — see
the save-file note in §2.3).

### 4.3 WWE 2K25 (+ 2K26 and other owned 2K games)

#### 4.3a What the files are (the file map)

| File / container | What's inside it |
|---|---|
| `.cak` archives (2K22 and up) | The big baked archives. 2K26 has 15 CAKs; `bakedfile100.cak` is the largest. Character models, textures, arenas, CAW parts, moveset data — almost everything. Compressed with Oodle (or ZLIB). |
| `.pac` archives (2K19–2K23 era) | The game's packed files. Same contents as CAKs, older format. |
| `chXXXXX.pac` | One wrestler's model. Two versions per wrestler: entrance and ring (e.g. `ch15202.pac` and `ch15204.pac`). |
| `.pofo` | Wrestler info: name, height, weight, attributes, all character data. |
| `.moveset` | The full moveset: finishers, signatures, grapples, taunts, combos. |
| `.team_info` | Tag team data. |
| `.attire_names` | The names of a wrestler's attires. |
| `.match` | Match rules data. |
| `pac/ingame/motion/` | Animation clips (`_mpc.pac` + `_param.pac` pairs). |
| `pac/edit/` | Creation suite: body templates, default/sample parts, character parts, body meshes. |
| Save files (Steam userdata) | Created wrestlers/arenas — NOT in the download (§2.3). |

Source: the moveset/UI teardown report
(`~/workspace/research_notes/wwe2k-moveset-ui-teardown-2026-11-18/report.md`, §4) and the
western-heart 2K docs. The 2K19 extraction already in the repo
(`teardown/wwe2k19/extracted/` with `ch/`, `edit/`, `ingame/`) is the layout precedent —
mirror it for 2K25/2K26.

#### 4.3b 2K25 / 2K26 — CAK extraction with Aurora Forge (primary)

```bash
# 1. Inventory the archives first:
ls -la /data/steam/wwe2k25/*.cak
du -sh /data/steam/wwe2k25/*.cak | sort -h

# 2. Extract ONE CAK at a time (disk is tight - never extract all 15 at once).
#    Aurora Forge CAK Foundry: open the CAK, extract to a folder, verify.
#    GUI or CLI per the build you installed from auroraforge.live (§1.3b).
#    Target order (most valuable first):
#      a. The CAK holding pac/edit + CAW parts (creation suite)
#      b. The CAK holding ch*.pac character models
#      c. The CAK holding .pofo / .moveset data
#      d. The CAK holding arenas
#      e. Motion/animation CAKs
#    If the CAK->content mapping is not obvious, extract the file LIST of each CAK
#    first (Foundry can list without extracting) and map them before extracting.
```

**Per-CAK loop (the disk discipline that makes 2K26 fit):**
extract one CAK → pick the pieces Bannon needs → stage them (§5) → push (§5.3) →
delete the extracted CAK contents → next CAK. Never hold two extracted CAKs at once on
the 200 GB disk.

#### 4.3c 2K25 / 2K26 — CakeTools / Cake View (alternate)

If Aurora Forge cannot be obtained or fails on a CAK, CakeTools (2K22–2K23 era, may work
on 2K25) and Cake View (2K25-era, bakes mod folders into `.cak`) are the alternates —
Windows-only, so they run under Wine (§1.3c) or on a Windows machine. Cake Hook is a
runtime mod loader (loads mods *into the running game*) — it is **not** an extraction
tool and is not needed for this job; do not chase it.

#### 4.3d Older 2K games (2K19 and earlier — PAC era)

Use **ARC Tool** (Grix) — mass-extract whole folders, handles Oodle and ZLIB, auto-names
textures. Windows-only; Wine or a Windows machine (§1.3c). The western-heart 2K19
extraction is the worked example: ARC Tool (or equivalent) mass-extract produced
`teardown/wwe2k19/extracted/` with `ch/`, `edit/`, `ingame/motion/body/…` (thousands of
`.bin` motion files). Follow that layout.

Repo-first alternative: western-heart's wrestling-game lane has its own Yukes PAC
tooling — check it before reaching for ARC Tool under Wine.

**2K19 note:** the full 2K19 game is already on archive.org (CSF, 51 GB — §1.4), and its
animation packs are already secured in the wrestling-game repo release
`wwe2k19-animation-packs-v1` (445 entrance motions + 54 gimmicks + 34 move PACs). Do not
re-pull 2K19 from Steam unless the parent names something specific that the archive copy
lacks.

#### 4.3e Reading the data files (all 2K games)

- **`.pofo` / `.moveset` / `.team_info` / `.attire_names`** — open with **Data Editor**
  (Caveman). It is the only friendly reader for these formats. Windows-only; Wine or a
  Windows machine. If Data Editor cannot run, the files are still worth pushing raw —
  the wiring lane can parse them later (their formats are documented on the Pro
  Wrestling Mods wiki, "Introduction to File Types").
- **Character models** — 2K19 and earlier use `.yobj` (Yuke's 3D Object, compressed and
  encrypted payload; needs the YOBJ 3ds Max importer, X-Rey, or reShape — all Windows).
  2K22+ use `.mdl` (Blender IO scripts exist: "WWE 2K22 & 2K23 MDL Model Scripts" by
  HanleysFramer, on the PWM wiki). **Do not try to convert models on the Oracle VM
  unless the tool runs there** — push the extracted model files raw and let the
  conversion happen where the tools run. Record which converter each model set needs.
- **Textures** — mostly DDS. Aurora Forge includes a DDS→PNG converter; otherwise
  `pip install pillow` + a DDS reader, or ImageMagick (`convert file.dds file.png`).
  Convert a sample and eyeball it before batch-converting.
- **Oodle note:** if any tool complains about a missing Oodle DLL, point it at the
  game's own `oo2core_*.dll` in the download folder (2K25/2K26 ship it). Do not download
  an Oodle DLL from a random site.

#### 4.3f What to pull from each 2K game (priority order)

1. **Moveset data** (`.moveset` files + the move catalogue) — feeds Bannon's MOVESET_DB.
2. **CAW / creation-suite parts** (`pac/edit/`, body templates, hair, attire parts,
   tattoos) — feeds the Creation Suite catalog.
3. **Character models** (`ch*.pac` / CAK character entries) — feeds wwe-wrestler-models.
4. **Arenas** (venue PACs / CAK arena entries).
5. **Motion/animation** (`pac/ingame/motion/`) — only what is not already secured (the
   2K19 packs are already in the wrestling-game repo; do not re-pull).
6. **POFO / attributes** — wrestler stats and info.
7. **Audio / video** — skip unless the parent asks. It is the bulk of the disk and the
   least useful for Bannon.

---

## 5. Where the outputs go (routing, push plan, cleanup)

### 5.1 Routing table

| Output | Destination repo + path | Notes |
|---|---|---|
| This runbook | **Bannon** `docs/STEAM-DOWNLOAD-RUNBOOK.md`, branch `wwe2k-wireup` | The wiring lane commits it — this lane only stages it |
| Wired moveset data (converted to Bannon's MOVESET_DB format) | **Bannon**, branch `wwe2k-wireup`, alongside the existing moveset library | Converted data only, not raw `.moveset` files |
| Wired CAW catalog entries | **Bannon**, branch `wwe2k-wireup`, Creation Suite catalog | Catalog entries + converted parts (GLB) |
| Raw 2K extractions (PAC/CAK contents, POFO/MOVESET files, raw models) | **western-heart** `teardown/wwe2k25/`, `teardown/wwe2k26/`, etc., mirroring the `teardown/wwe2k19/` layout (`extracted/ch/`, `extracted/edit/`, `extracted/ingame/`, `animations/`, `caw-parts/`, `research/`) | See the private-repo flag in §5.2 |
| Raw Unity extractions (Wrestling Empire, Fire Pro) | **western-heart** `teardown/wrestling-empire/`, `teardown/fire-pro/` (same layout pattern) | Sprites/textures/audio/models |
| Wrestler models (converted to GLB, or raw + converter note) | **wwe-wrestler-models** | Models only — the repo already holds 126 WrestleMania XIX OBJs + 2,700 No Mercy meshes |
| Big packs that do not fit in git (>100 MB files) | **GitHub Releases** on the receiving repo (precedent: wrestling-game release `wwe2k19-animation-packs-v1`) | Never force-push a >100 MB file into git history |
| Pull logs | **western-heart** `teardown/<game>/PULL-LOG.md` + a copy in Bannon `docs/` | See §5.5 |

### 5.2 The private-repo flag (resolve with the parent before pushing raw files)

The 2K19/2K20/2K22 READMEs in western-heart say: **"Raw game files → PRIVATE repo.
Proprietary wiring/derivatives → public."** But `teardown/wwe2k19/extracted/` (raw
extracted game files, thousands of them) is already in western-heart's `main` branch.
These two facts conflict. The routing table above follows this runbook's tasking
(western-heart `teardown/` for raw extractions), but **before the first raw push, the
parent must confirm which repo gets raw game files** — western-heart, or a private repo
(mars's `muse-backup` pattern, or a new private repo). Do not let this block the
downloads or the extractions; it only gates the push. Converted/wired content (Bannon)
and documentation are unaffected.

### 5.3 The split-into-pieces push plan (Mars: "get them into the repo in pieces")

The machine does not hold whole games, and git does not take whole games either.
Rules:

1. **No single file over 100 MB goes into git.** GitHub hard-blocks pushes containing
   a file over 100 MB. Check before every push:
   ```bash
   find /data/stage -type f -size +100M   # must print nothing
   ```
2. **Chunk big extractions into tarballs of ≤90 MB**, named so they sort and resume:
   ```
   wwe2k25-caw-parts-01.tar.gz  wwe2k25-caw-parts-02.tar.gz  ...
   wwe2k25-ch-models-01.tar.gz  ...
   ```
   ```bash
   cd /data/extract/wwe2k25 && tar -czf - <dir> | split -b 90M - /data/stage/wwe2k25-<name>-part-
   ```
   Or split by subdirectory (one tarball per subfolder) — prefer whole subdirectories
   over byte-splitting when the sizes allow, since a split tarball is useless until all
   parts land.
3. **Push in small batches, one batch per commit**, with a message naming the game, the
   content, and the batch number: `wwe2k25: CAW parts batch 1/6 (pac/edit/body)`.
   Push after each batch — do not accumulate unpushed work on the VM.
4. **Big packs (>100 MB even chunked sensibly, or whole-directory archives)** go to a
   **GitHub Release** on the receiving repo instead of git, with the release notes
   listing contents + SHA-256. Precedent: `wwe2k19-entrance-pack.tar.gz` (167 MB) and
   `wwe2k19-moves-pack.tar.gz` (118 MB) on the wrestling-game repo.
5. **`.gitignore` hygiene:** never commit the raw game install, the DepotDownloader
   cache, or any file with Mars's Steam credentials. The repos already gitignore `.env`;
   keep it that way.
6. **Verify the push landed** before deleting anything from the VM: `git ls-remote` /
   GitHub web UI file listing, or a fresh `git clone --depth 1` of the pushed path and a
   file-count comparison. Deleting VM copies of unpushed work is the one unrecoverable
   mistake in this whole job.

### 5.4 Cleanup after each game (non-negotiable)

```bash
# Only after the push is VERIFIED (§5.3 step 6):
rm -rf /data/steam/<game> /data/extract/<game> /data/stage/*
df -h /    # confirm >= 150 GB free before starting the next 2K game
```

Keep: `/data/tools/`, `/data/steam/manifests-*/`, `/data/steam/filelists/`, the pull logs.
Delete: the game install, the extraction workspace, the staging area. If `df` shows less
than 150 GB free before a 2K download, find what is still on disk before starting —
do not start a 100 GB download into 120 GB of free space.

### 5.5 Pull log (write one per game)

Create `teardown/<game>/PULL-LOG.md` in western-heart (and keep a copy on the VM until
pushed) recording:

- Date, game, app ID, depot ID, branch, build ID (from the SteamDB page or the
  DepotDownloader output).
- Archive.org check: date, identifiers found, files inspected, verdict (§1.4).
- Download: size on disk, file count, `-validate` result.
- Extraction: tool + version, what was extracted, file counts by type, what was skipped
  and why.
- Push: repo, branch, commit SHAs / release URLs, batch list.
- Anything that failed and how it was worked around.

---

## 6. Verification checklist (per game — all boxes before the game counts as done)

### Download
- [ ] Size on disk within ~2% of the SteamDB figure (§2.3), or all `-filelist` files present.
- [ ] Game `.exe` present in the download folder.
- [ ] `-validate` re-run clean (no corrupt or missing files).
- [ ] File count recorded in the pull log.

### Extraction — Unity games (Wrestling Empire, Fire Pro)
- [ ] AssetRipper export completed without a fatal error (check the log tail).
- [ ] `Texture2D/` non-empty (sprites/textures present) — open 2–3 images and confirm they
      are real game art, not placeholders.
- [ ] `AudioClip/` non-empty (WAVs present) — spot-check one file plays / has a sane size.
- [ ] Wrestling Empire only: `Mesh/` non-empty (FBX/OBJ models present).
- [ ] Fire Pro only: sprite sheets identified (not "missing models" — see §4.2).
- [ ] `AnimationClip/` present where the game has one (Wrestling Empire yes; Fire Pro —
      animation data may live in `TextAsset/` instead — record which).

### Extraction — 2K games
- [ ] At least one CAK/PAC extracted and its contents listed (file count + total size).
- [ ] CAW/creation-suite files identified (`pac/edit/` or the CAK equivalent).
- [ ] `.pofo` / `.moveset` files found (count recorded) — readable in Data Editor, or
      pushed raw with a note.
- [ ] Character model files found (`ch*.pac` or CAK character entries, count recorded).
- [ ] One texture converted to PNG and eyeballed (proves the DDS/Oodle path works).
- [ ] One model opened in its converter (or the converter need recorded — §4.3e).

### Push + cleanup
- [ ] Every staged file under 100 MB (`find -size +100M` empty) or routed to a Release.
- [ ] Push verified from the remote side (fresh clone or web listing).
- [ ] Pull log written and pushed.
- [ ] Game install + extraction workspace deleted; `df -h` shows room for the next game.

---

## 7. Failure fallbacks

| Failure | What to do |
|---|---|
| **DepotDownloader cannot connect / "InitializeSteam failed"** | You are on the wrong machine. This is the sandbox-proxy failure mode. Stop and confirm you are on the Oracle VM with direct internet (§1.1). Do not retry from the Muse VM. |
| **Login fails / Guard never arrives** | Check the username (login name, not display name). Try `-qr` instead of the app prompt, or `-no-mobile` for code entry. Wait 30 min between retries (rate limits). If Mars's phone is the problem, he can approve from the Steam desktop client instead. |
| **A depot fails mid-download / chunks time out** | Re-run the same command (it resumes). Add `-max-downloads 16` to saturate the connection, or lower it to `4` if the VM's network is flaky. Add `-cellid` only if SteamDB shows a better content server — usually unnecessary. |
| **2K25/2K26 does not fit on disk** | Switch to the `-filelist` path (§3.3): manifest-only first, then download only the CAKs/PACs + data files needed. If even that does not fit, extract-and-push **per CAK**: download one CAK via filelist, extract it, push it, delete it, repeat. As a last resort, attach a second Oracle block volume (200 GB free tier includes 200 GB total — check what is already allocated before assuming more is free). |
| **Disk fills mid-download** | DepotDownloader will error, not corrupt. Free space (delete a finished game's install per §5.4), then re-run — it resumes. |
| **AssetRipper headless routes 404** | Check `/swagger/index.html` for the served API (§4.1 fallback 1). If headless is unusable, GUI over VNC/X11, or UnityPy for textures + audio. |
| **AssetRipper export is empty / errors on a bundle** | Note the exact bundle + error in the pull log. Try AssetStudio (Windows, under Wine) on that bundle, or UnityPy. Do not silently ship an empty export — an empty folder is a failed extraction, not a small game. |
| **ARC Tool / CakeTools / Data Editor will not run under Wine** | Record the exact error + Wine version. Re-route that extraction to a Windows machine (Mars's PC or a Windows VM) — the downloads are still valid. Do not spend more than ~30 min per tool fighting Wine. |
| **Aurora Forge cannot be downloaded** | The site is the source of truth (§1.3b). If auroraforge.live is down, use CakeTools/Cake View under Wine, or re-route to Windows. If no CAK tool runs anywhere, push the raw `.cak` files to a GitHub Release and let the conversion happen later — the download is still the win. |
| **A `.cak` fails to extract (bad Oodle, unknown version)** | Try a different tool (Aurora Forge ↔ CakeTools). Record the CAK name + version + error. Newer game patches can change the CAK format — check whether a newer tool build exists. |
| **Data Editor cannot read a `.moveset`** | Push the raw file with a note. The format is documented on the PWM wiki; parsing can happen later. Do not hand-edit binary files to "fix" them. |
| **GitHub blocks a push (file >100 MB)** | Nothing is lost — the push is rejected, not half-applied. Find the file (`find -size +100M`), chunk it (§5.3) or move it to a Release, and re-push. |
| **The VM dies / is reclaimed mid-job** | Everything pushed to a repo survives. Everything only on the VM does not. This is why the push happens per batch (§5.3), not at the end. If the VM is gone, re-run from the pull log: the log says exactly what was already pushed. |
| **Mars's library does not include a game this runbook names** | Trust the library list (§2), not this runbook. Skip that game, record it in the pull log, and move on. The archive.org check (§1.4) may still cover it. |

---

## Appendix A. Sources for the numbers in this runbook

All verified 2026-11-19 unless noted:

- **DepotDownloader v3.4.0** — `~/workspace/depotdownloader/DepotDownloader --version`;
  release page https://github.com/SteamRE/DepotDownloader/releases (latest tag
  `DepotDownloader_3.4.0`, 2025-05-09). Self-contained .NET 9.0.0 confirmed by bundled
  runtime strings + `ldd` (system libs only). Flags from the project README.
- **App IDs + storage requirements** — Steam store API (`appdetails`, `storesearch`) and
  SteamDB search. 2K26 app 3717070 confirmed via store search.
- **2K25 depot 2878961: 102.47 GiB disk / 99.28 GiB download; public build 20915020** —
  https://steamdb.info/app/2878960/depots/
- **2K26 depot 3717071: 144.20 GiB disk / 139.71 GiB download; public build 26478166;
  Denuvo DRM (exe only)** — https://steamdb.info/app/3717070/depots/
- **Archive.org checks** — live `advancedsearch.php` + `metadata` API calls, 2026-11-19
  (§1.4 table). Older-2K identifiers from western-heart
  `teardown/wwe-2k/WWE2K15-23-ACQUISITION.md` (verified live 2026-10-14 — re-verify).
- **AssetRipper 2.0.0 linux_x64** — GitHub API, release 2026-08-24. Headless HTTP routes
  from the REToolkit plan doc (routes read from AssetRipper.GUI.Web source) and the
  AssetRipper CLI discussion (#1483); the "no one-shot CLI" warning from the clone-app
  Unity tooling spec (2026-07-04). **Re-verify the flags live** — v2.0.0 postdates those
  notes.
- **AssetStudio v0.16.47** — GitHub API, release 2022-06-16 (project archived).
- **Aurora Forge** — Patreon posts (Sept 2026) + https://auroraforge.live (live
  2026-11-19). GitHub repo + direct Linux URL both 404 as of 2026-11-19 (§1.3b).
- **ARC Tool / CakeTools / Data Editor / CCT / X-Packer / WrestleMINUS** — Pro Wrestling
  Mods wiki Tools & Scripts page (verified live 2026-11-19; download links not directly
  fetchable) + the moveset/UI teardown report (§4).
- **2K file map + moveset/CAW systems** — `~/workspace/research_notes/wwe2k-moveset-ui-teardown-2026-11-18/report.md`.
- **2K19 extraction precedent + selective-extraction method** — western-heart
  `teardown/wwe-2k/WWE2K-PULL-STATUS.md`, `WWE2K-SELECTIVE-EXTRACTION.md`,
  `WWE2K-TERABOX-SPEC.md`, `WWE2K15-23-ACQUISITION.md`, `teardown/wwe2k19/README.md`.
- **Archive.org-first law** — western-heart `teardown/TEARDOWN-SOURCES.md` (owner 2026-11-06).
- **Steam-cannot-run-on-the-Muse-VM** — proven 2026-11-18 (steamcmd segfault,
  DepotDownloader handshake blocked by the sandbox proxy); recorded in `~/AGENTS.md`.

## Appendix B. What this runbook could NOT verify (flagged, not hidden)

1. **Aurora Forge download links** — GitHub repo 404, direct Linux URL 404 (§1.3b).
   The site is live; the agent must get the current link from auroraforge.live at run time.
2. **ARC Tool / CakeTools / Data Editor / CCT download URLs** — no direct links exist in
   any fetchable source; they come from prowrestlingmods.io (Steam login) or Discord.
3. **AssetRipper v2.0.0 headless flags/routes** — the `--headless` + HTTP-route method is
   documented for the 1.x line; v2.0.0 (Aug 2026) must be verified with `--help` on the VM.
4. **Whether the Windows 2K tools run under Wine** — untested; Wine is a fallback, not a
   promise (§1.3c, §7).
5. **2K24's exact depot size** — quoted from Steam's 90 GB requirement, not a SteamDB
   depot read. Check https://steamdb.info/app/2315690/depots/ before downloading.
6. **The private-repo question for raw files** (§5.2) — needs the parent's call.
7. **Which 2K games Mars owns** — the library list (§2) is the only source of truth;
   this runbook assumes the claim ("owns every 2K game") until the list says otherwise.
8. **The Oracle VM's OS and architecture** — unknown until it exists; §1.1/§1.2 branch on
   both. If it is ARM (Ampere A1), the x86-64 DepotDownloader binary and all Wine-based
   tool plans change — see the ARM note in §1.2.
