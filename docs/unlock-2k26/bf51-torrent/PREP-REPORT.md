# bf51 torrent re-download — PREP REPORT

Date: 2026-12-05 ~18:15 CST. Mars picked the torrent route (NOT Steam).
Task: prep the bf51 re-download; start it only if ≥15 GB free on the VM.

## Verdict: READY TO GO, WAITING ON DISK — but the swarm is razor-thin

- **Download NOT started.** VM disk is 5.5 GB free (99%) — not enough for the
  12.89 GB bf51 file. Needs ≥15 GB free before starting.
- **Torrent is barely alive:** DHT found only **2 peers**, both at the same IP
  (45.120.123.192, ports 42967 and 59595), and **neither served metadata in
  90 seconds** of trying. **Live seeder count: 0 confirmed.**
  At best there are 1–2 unconfirmed peers; the download may stall or fail
  even once disk is free. This is the biggest risk to the bf51 plan.

## Torrent (verified from the .torrent file itself)

- Hash: `941c3f0db1b1626e6870e9b3f95fc5a3ad06c2a6`
- Name: `WWE 2K26` — this is the **installed-game** torrent, NOT the FitGirl
  repack. Its file list has every CAK as a standalone file.
- `bakedfile51.cak` = **12,886,159,034 bytes** (12.89 GB) — bf51-only priority
  works: set every other file to Do Not Download, download just this one.
- Also in the torrent: bf00/01/02/03/50/52/56/57/60/61/80/90/100, the exe,
  dlls, and sound .pck files. Piece length 8 MB.
- **No trackers** (announce list empty) — peer discovery is DHT-only.
  DHT was confirmed working from the VM (routing table populated, lookups
  completing), so the 2-peer result is a real measurement, not a DHT failure.

## qBittorrent status (Oracle VM)

- qBittorrent-nox **4.6.3 installed**. Two instances running:
  - PID 111901, default profile, webui 8090
  - PID 119774, profile `/home/ubuntu/.config/qBittorrent-2k`, webui 8080
- The 941c3f0d torrent is **already loaded** in the -2k instance
  (BT_backup + fastresume present, added Nov 19 23:38).
- Save path: `/data/2k/downloads/2k26` (torrent name dir `WWE 2K26/`).
- State: **PAUSED since Nov 21 15:24** (log). Total downloaded: 301,211 bytes
  (essentially nothing). It was only ever active ~11 minutes (resumed Nov 21
  15:13, paused 15:24) — that is why it never got anywhere.
- WebUI API is **auth-locked**: both ports return Forbidden; the admin
  password is the random temp password from first run and is not recorded
  anywhere found (a failed admin login was already logged Dec 5 16:54 UTC,
  not by me). Seeder data below came from an independent libtorrent DHT
  probe instead, not the WebUI.
- Log also shows the disk has been full since ~Nov 27 (hourly "No space left
  on device" errors saving resume data) and that the FitGirl repack torrent
  (c034bc2a) **completed** Nov 21 15:16 — the VM can finish torrents when
  peers are available.

## Partials / existing files

- `bakedfile51.cak`: **NOT present anywhere** (0 bytes). No existing partials
  to validate for bf51 — it is a fresh ~12.89 GB download when disk allows.
- Save dir `/data/2k/downloads/2k26/WWE 2K26/` already holds (sparse files,
  1.6 GB on disk): bakedfile00.cak (249 B, complete), bakedfile01.cak
  (4,316,569,388 B), bakedfile03.cak (1,656,355,688 B), bakedfile52.cak
  (2,204,629,526 B), bakedfile90.cak (5,445,116,260 B), plus sound/.
  These match the torrent's file sizes exactly.
- The FitGirl archive `/data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin`
  (61,895,801,021 B) is a **separate torrent** (c034bc2a, "WWE 2K26 [FitGirl HV
  Repack]", fg-01/02/03/04.bin + setup.exe). Its bf51 is corrupt as authored
  (FreeArc "archive data corrupted", twice) — that is why the 941c3f0d
  torrent's standalone bf51 is the good copy.
- Other torrents loaded in the -2k instance (for reference): 2K25 update
  (1a86551a), 2K25 Saturday Night's Main Event ISO (7ae56acc), 2K25 full game
  (fd4e3cd4), FitGirl 2K26 repack (c034bc2a).

## Disk

- `/dev/sda1`: 290G total, 285G used, **5.5G free, 99%**. Checked three times
  during this prep; unchanged.
- Needed: 12,886,159,034 bytes for bf51 + ~2 GB headroom = **≥15 GB free**.

## Exact resume steps (when disk ≥15 GB free)

1. In the qBittorrent-2k instance (webui 8080, once auth is sorted, or via
   its API): resume torrent `941c3f0d…`.
2. Set file priorities: `bakedfile51.cak` = Normal; **every other file** =
   Do Not Download.
3. Force recheck first (validates the existing sparse files; bf51 has no
   partials, so recheck is fast for it).
4. Start. Expected: 12,886,159,034 bytes to
   `/data/2k/downloads/2k26/WWE 2K26/bakedfile51.cak`.
   Integrity is verified by the torrent's own piece hashes on download.
5. After bf51 lands, Lane 1 extracts bf51 → bf60/bf61/bf80 + DLC hunt.

## Risks / flags for the parent

1. **Thin swarm (main risk).** 2 DHT peers, 1 IP, unresponsive. Even with
   disk, the download may stall. If it stalls, fallbacks in order: leave it
   running longer (DHT may find more peers over hours), or the backup
   torrent ("WWE 2K26 Monday Night War Edition FULL UNLOCKED PORTABLE",
   128.3 GB, 2 seeders / 5 leechers per the coordinator).
2. **VM firewall blocks inbound torrent traffic.** qBittorrent listens on
   TCP/UTP 34029, but the VM firewall only allows 22/80/443 inbound — so the
   VM can only connect OUTBOUND to open-port peers, and firewalled peers
   cannot reach it. Opening 34029 (iptables + netfilter-persistent save)
   would improve connectivity. Not done here — needs a call.
3. WebUI admin password is unknown; resetting it means editing the config
   and restarting the -2k qBittorrent instance (would drop its in-memory
   state; resume data has not saved cleanly since Nov 27 because the disk
   is full). The download can instead be driven by editing the fastresume /
   priorities via the API once auth is restored, or by direct config edit.

## What was NOT done

- Nothing downloaded (disk gate). Nothing deleted. The bf100 wave-1 push,
  the editor build, and the Steam login session were not touched.
- The DHT probe wrote nothing to disk (all file priorities 0, in-memory
  only; temp dir removed afterwards; disk still 5.5G after).

## Probe method (reproducible)

- Script: `~/workspace/bf51-torrent/dht_probe.py` (libtorrent 2.0.10.0,
  python3 on the VM). DHT `get_peers` for the infohash (90 s) → 2 peers;
  magnet connect with all priorities 0 → no metadata in 90 s.
- DHT bootstrap works from the VM (15 routing-table nodes after 10 s).
