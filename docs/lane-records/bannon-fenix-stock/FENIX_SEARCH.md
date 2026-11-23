# Rey Fenix (char 1453) — 2K26 stock search record

Lane: bannon-fenix-stock, 2026-11-21 ~08:20–08:45 EST. Branch muse/fenix-stock-2k26 (NOT created — nothing to land).

## Verdict
Fenix's character model (.mcd) is NOT recoverable from any 2K26 file currently
accessible on the Oracle VM. Searched: 5 full CAK catalogs + 1 live CAK probe +
all 4 extracted subsets. The model lives in either the full bakedfile02.cak or
a Tier 4 CAK (51/56/57/60/61/80/100) — both only inside the FitGirl bins on the
VM, blocked on VM disk (100% full, 11M free at ~08:40) + unpacker + a missing bin.

## Book mapping (confirmed before the search)
Rey Fenix → **The Phoenix** (HUNT_LIST.md #31). Faction: The Temple (Lucha
Brothers with The Matador). Book 6 Pt 2 line 803: "The Phoenix (Fenix Type):
Masked, agile, balancing on the edge of the cliff." Line 895: "The Phoenix
(Fenix Type): Walking the tightrope of the rafters." Era: 2010s Lucha
Underground Fénix = default; 2019+ AEW later. The 2K26 stock model, when
recovered, is a later-era attire (placeholder default until an LU-era model lands).

## What was searched (all negative for the character .mcd)
| Source | Method | Result |
|---|---|---|
| bf01 catalog (23.5 MB, full) | python scan for fenix/1453 | Pyro prop .mcd + entrance .mfc + titantron thumb + roster portrait + nameplate. NO character .mcd. |
| bf02 catalog (106 KB, 197-entry SAMPLE — not a full listing) | python scan | No matches. 2 Characters entries only. |
| bf03 catalog (4.5 MB, full) | python scan | Entrance .mfc + nameplate only. NO character .mcd. |
| bf50 catalog (43 KB) | python scan | No matches. |
| bf52 catalog (1.7 MB, full) | python scan | No matches. |
| bf90.cak (5.4 GB, live probe via cak-reader.js) | probe-bf90.js, all 219 files | 1 hit: Movies/SS/1453_REY_FENIX_2026/Stage.bk2 (10,011,800 B, entrance video). 0 Characters/1453 files. Movies+UI only. |
| bf00.cak | ls | 249-byte stub. Nothing in it. |
| Extracted subsets (bf01/02/03/52 Characters/) | ls + grep 1453/fenix | bf01: 8 chars, bf02: 2 chars, bf03: 75 chars, bf52: 13 chars — no Fenix in any. |
| /data/2k/extracted find *fenix* / *1453* | find maxdepth 6 | Nothing. |

## Fenix files that DO exist in the accessible CAKs (extractable once disk recovers)
- bf01: Props/9462_Rey_Fenix_Pyro_Stand/9462_Rey_Fenix_Pyro_Stand.mcd (id 35712, stored 173,632, expanded 568,800) + .mtls + havok + 2 textures
- bf01: Movies/SS/1453_REY_FENIX_2026/Stage.mfc (id 30483) + Titantron_Thumbnail.tex (id 30484)
- bf01: UI/Assets/Roster/TypeA/145300_REY_FENIX.tex (id 37771, roster portrait)
- bf01: UI/Projects/ShowAssets/superstar_nameplates/nameplate_11453_REY_FENIX.jsfb (id 39969)
- bf03: Movies/SS/1453_REY_FENIX_2026/Stage.mfc (id 5929) + nameplate (id 7387)
- bf90: Movies/SS/1453_REY_FENIX_2026/Stage.bk2 (id 146, 10,011,800 B, entrance video)
Extraction route (established): cak-extract-plan.js + AuroraCakHelper.exe under
Wine. DO NOT run until VM free space is back above ~4G.

## Recovery path for the .mcd
The missing CAKs (full bf02 + Tier 4 51/56/57/60/61/80/100) exist ONLY inside
the FitGirl bins on the VM: /data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/
- fg-01.bin 61,895,801,021 B, fg-02.bin 27,859,156,815 B, fg-03.bin 25,617,425,603 B
- fg-04.bin (321,982,431 B per the .torrent) is MISSING from the VM dir.
Blockers: (1) VM disk 100% full (11M free) — need ~10–40G headroom to stage an
extracted CAK + Fenix files; (2) no `unarc` on VM PATH — unpacker unconfirmed
(fg-setup/ has app/ + tmp/; setup.exe under Wine is the fallback); (3) fg-04.bin
missing — may or may not block the unpack.
Other routes: DepotDownloader from Mars's Steam (needs his Steam auth — the
extraction lane asked 08:31; Mars's standing rule says 2K26 NOT from Steam —
parent must rule); GameDrive torrent re-completion (swarm verified dead for
piece 3088, 0 peers in 45 min — extraction lane, 2026-11-21 ~08:30).

## VM disk emergency (flagged to parent)
VM / was 3.9G free at ~08:25, 11M free (100%) at ~08:40 — filled by other lanes'
activity, NOT this lane (this lane wrote 1.4 KB to the VM: probe-bf90.js, left
in /home/ubuntu/ for the next stock-extraction lane). /data/2k/downloads is
~110G (FitGirl bins ~115G + CAKs ~13.6G). The raw-push driver will stop at its
3 GiB floor; every VM-dependent lane is about to fail until disk is recovered.

## Tools left in the workdir
- search_catalogs.py — stream-searches catalog .gz files for fenix/1453 (fast;
  replaces the 283s zgrep).
- probe-bf90.js — opens any CAK with cak20/cak reader, prints fenix/1453 hits +
  prefix counts (also copied to /home/ubuntu/probe-bf90.js on the VM).
- bakedfile52-catalog.json.gz, bakedfile50-catalog.json.gz, wwe2k26-fitgirl.torrent
