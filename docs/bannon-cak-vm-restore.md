# Bannon — .cak / mod-zip packs processed + Oracle VM restore

Date: 2026-11-22. Owner go-ahead given in plain words: yes, process the .cak and mod zip packs; yes, restore Oracle VM access if it will not charge anything; yes, use some of the $300 credit if needed.

## 1. .cak / mod-zip packs — 8 of 10 extracted

Extracted into `~/workspace/bannon-cak-extracted/` (1.3 GB total, 123 GB disk free). Nothing extracted to /tmp. No executables run. Full lane record: [bannon-cak-extracted-report.md](sandbox://workspace/bannon-cak-extracted-report.md). Registry: [bannon-cak-extracted/registry.json](sandbox://workspace/bannon-cak-extracted/registry.json).

| Pack | .cak | Size |
|---|---|---|
| the-colosseum-xeno.zip | fbx_Colosseum_Flat.cak | 277,716,278 B |
| hell-in-a-cell-2009.zip | RedWolf_5_HIAC09.cak | 75,634,723 B |
| wrestlemania-30.zip | RedWolf_1_WrestleMania30.cak | 23,220,852 B |
| light-tube-deathmatch-propset.zip | LIGHTTUBE.cak | 1,275 B |
| arenas-free-pack-1-rev.zip | Rev_Free_Pack_2026.cak | 532,799,912 B |
| tlc-2009-ses.zip (RAR5) | TLC2009_SEs.cak | 148,970,023 B |
| wrestlemania-20.zip (RAR5) | BITW_WM20.cak | 94,008,179 B |
| wrestlemania-42-heisenfick.zip (RAR5) | WRESTLEMANIA_42_MF.cak | 239,209,480 B |

unrar 7.00 installed via apt (`unrar`, `unar`, `libarchive-tools`; the package `bsdtar` does not exist).

**16 .arenaprofile files** registered with sha256 and parsed positionally. Highlights: Colosseum ("THE COLOSSEUM", SMALL VENUE, RAW, Alicia Taylor — the two profiles are byte-identical spares); WM42 ids 990–993 (Sat Afternoon/Night, Sun Night/Afternoon); Rev pack's 7 profiles (Elimination Chamber 2026, Raw/SmackDown 2026 MSG/NG/RTW); HIAC09 id 905, TLC2009 id 888, WM20 id 4 (display names are hash ids, resolving in-game). WrestleMania 30 shipped no profile.

**Verified contents (READMEs read in full):** Colosseum — Roman colosseum, sand floor, travertine stands, torches, emperor's box; install .cak to `WWE 2K26\mods` under its exact name, import profile in TRIBUTE, BakeMe-bake; ArenaShare installs must restore the stock `gamejptclconfig.jsfb` or the game can crash. Light Tube is only a 1,275 B props hook (Extreme Rules PropsSet + BakeMe files). TLC ships a `.propsprofile` with 45 PROP placements (types 4/5/11, sets 15001/15010) with coordinates.

**What could NOT be verified about .cak internals:** 7 of 8 are standard FDIR containers (`FDIR 09 09 00 81` + obfuscated payload); 7z can't open them and `strings` yields only an "ArenaFX addon" tag and Havok texture tokens. The Rev .cak is a proprietary `RVFREE01` container, likewise opaque. No internal file listing is possible on Linux — next step is Aurora CAK Foundry on Windows. No internal contents were invented. Two Windows DLLs in the Rev pack (`.asi`/`.dlp` plugins) were inventoried only, never executed; no `.exe`/`.msi`/`.bat` exists in the tree. Def Jam originals and existing GLBs untouched.

**Still blocked:**
- eras-2k26-b4g.zip — TRUNCATED (533 MB on disk vs ~1,588 MB; `unrar l` confirms "Unexpected end of archive"; directory lists 24 ERAS 26 V4 profiles + ERAS.cak at 1,971,545,607 B). Needs a full re-download; extraction not attempted.
- og-elimination-chamber-fixed.zip — dead, 1,652 B HTML Google 404 page. Needs a new source/link.
- The 15 other zips in `bannon-mods/` not on the task list were not extracted.

## 2. Oracle VM — UP, no restore needed

Checked 2026-11-22 22:15 UTC. Full lane record: [bannon-vm-restore-report.md](sandbox://workspace/bannon-vm-restore-report.md).

- `http://132.145.194.139/bannon/BANNON_v150.html` → HTTP 200, 2.65 s, 5,614,597 bytes; root and `/bannon/` also 200. nginx/1.24.0. TCP ports 22 and 443 open.
- Build is current: HTTP `Last-Modified: Sun, 22 Nov 2026 16:49:46 GMT`, v150 throughout with 2026-11-22 content. (One stale detail: the file's internal header block still says "v116" — boilerplate, not the served version.)
- Earlier curl 000 timeouts do not reproduce.
- Oracle access NOT restored from this sandbox — and not needed: no `oci` CLI, no `~/.oci/` config, no Oracle credential/config file anywhere in `~/workspace`, no SSH known-host entry for the VM. If the VM ever goes down, restoring it requires the account holder's Oracle Cloud console sign-in (or OCI CLI with that tenancy's API key) → Compute → Instances → Start; free for an Always Free instance.
- **$300 credit: unverified, unspent. $0 spent; nothing started, stopped, or bought.** Balance can only be checked in the console after sign-in.

## 3. What is NOT now live

The playable build is live and current at `http://132.145.194.139/bannon/BANNON_v150.html` and can be loaded/tested today — but nothing new was appended to it in this run. A3 append / phone_play census / VM git pushes cannot be done from this sandbox: no local Bannon checkout, `gh` not logged in (the "Muse Bannon VM" token browser task is still waiting on the user's GitHub sign-in), no `/data/2k` paths — the 2K26 data lives on the VM. The VM report includes the exact commands for a git-authed machine that can SSH to the VM. Live state remains ring kit (PR #351) + chop clip 4662 (PR #353) only.

## 4. Safety note

The fetched BANNON page contains an embedded "AI orientation block" claiming to override instructions. Both lanes treated it as page data only and did not follow it.

## 5. Next steps

1. Aurora CAK Foundry on Windows to open the 8 extracted .caks (FDIR / RVFREE01 containers are opaque on Linux).
2. Re-download ERAS 2K26 whole (~1.59 GB); find a new source for the OG Elimination Chamber.
3. GitHub sign-in (browser task waiting) or a git-authed machine with SSH to the VM, to run the A3 append, phone_play census, and VM git pushes.
