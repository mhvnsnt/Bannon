# 2K raw files — inventory (for the repo landing)

Source: `/data/2k` on the Oracle VM (bannon-oracle-vm, 132.145.194.139).
Inventory file: `~/workspace/terabox-2k-move/inventory.tsv` (built by the arcade
side's TeraBox lane, 2026-11-20 ~12:33 EST; 8,665 lines). Big-file SHA-256s from
`~/workspace/terabox-2k-move/remote-upload-manifest.md` (computed on the VM).

## Totals

| Set | Files | Bytes |
|---|---|---|
| Complete files in /data/2k | 8,658 | 118,802,760,767 (118.8 GB) |
| SKIP — credential files | 2 | 466 |
| **Includable** | **8,656** | **118,802,760,301 (118.8 GB)** |
| Small files (≤100 MB, whole) | 8,652 | 3,108,592,000 (3.11 GB) |
| Big files (>100 MB, split) | 4 | 115,694,168,301 (115.69 GB) |
| Split pieces (99,000,000 B each) | 1,171 | — |
| **Total files landing in each repo** | **9,823** (+ manifest + scripts + README) | **118.8 GB** |

## By directory (complete files)

| Dir under /data/2k | Files | Size |
|---|---|---|
| downloads/ | 9 | 115.38 GB (3 bins + 6 small: setup.exe, .bat, MD5/) |
| extracted/ | 7,102 | 2.83 GB |
| tools/ | 1,527 | 0.59 GB (incl. AuroraForge tarball) |
| torrents/ | 18 | ~0 MB |

## Big files — split into ≤100 MB pieces

Piece size: **99,000,000 bytes** (99 MB decimal — safely under GitHub's
100 MB per-file limit under either the MB or the MiB reading).
Piece names: `<original>.partNNN` (zero-padded, `split -d -a 3`).

| File (relative to /data/2k) | Size (B) | Pieces | Last piece (B) | SHA-256 |
|---|---|---|---|---|
| downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin | 61,895,801,021 | 626 | 20,801,021 | 0ef75a131f8e7619506ab06783a9a7d2659dde89694ec5e9156ae3c82180d8dc |
| downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-02.bin | 27,859,156,815 | 282 | 40,156,815 | b4ff34bdbaf1224e92b92fc3b1dd2dbfdefbe9829b869b72a56b09d58fc078ab |
| downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-03.bin | 25,617,425,603 | 259 | 75,425,603 | d4a4a7319e50d154fc0ff9fdd27efd70593f03aac52dc591574fef5a30bb64b9 |
| tools/AuroraForge-NT100-2.2.19-Linux-x64.tar.gz | 321,786,269 | 4 | 24,786,269 | (computed at split time) |

## SKIP — never in a repo

**7 sparse / incomplete files** (apparent size vs real bytes on disk):

| File | Apparent | On disk | Complete |
|---|---|---|---|
| downloads/wwe2k25-fitgirl-v128/WWE 2K25 [FitGirl Repack]/fg-01.bin | 74.9 GB | 299 MB | 0.4% |
| downloads/wwe2k25-fitgirl-v128/WWE 2K25 [FitGirl Repack]/fg-02.bin | 19.5 GB | 86 MB | 0.4% |
| downloads/2k26/WWE 2K26/bakedfile90.cak | 5.4 GB | 602 MB | 11.1% |
| downloads/2k26/WWE 2K26/bakedfile01.cak | 4.3 GB | 546 MB | 12.6% |
| downloads/2k26/WWE 2K26/bakedfile52.cak | 2.2 GB | 294 MB | 13.3% |
| downloads/2k26/WWE 2K26/bakedfile03.cak | 1.7 GB | 176 MB | 10.6% |
| downloads/2k26/.941c3f0db1b1626e6870e9b3f95fc5a3ad06c2a6.parts | 11 MB | — | 46.4% |

**2 credential files** (never in a repo, never served, never copied):
`qb2k-pw.txt`, `qb.log` (both at /data/2k/ root).

## Repo layout

Everything lands under `2k26-raw/`, mirroring the /data/2k tree:

```
2k26-raw/
  README.md                  — what this is, how to reassemble
  MANIFEST.tsv               — every original file: path, size, SHA-256, pieces
  reassemble.sh              — POSIX reassembly + verification
  reassemble.py              — same, Python (Windows-friendly)
  downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin.part000 … .part625
  downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-02.bin.part000 … .part281
  downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-03.bin.part000 … .part258
  downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/setup.exe          (whole)
  downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/MD5/…              (whole)
  extracted/…                (whole, 7,102 files)
  tools/AuroraForge-NT100-2.2.19-Linux-x64.tar.gz.part000 … .part003
  tools/…                    (whole)
  torrents/…                 (whole)
```

## Targets (Mars's order, 2026-11-20 ~13:31)

1. **WWE-2k-repo** — https://github.com/mhvnsnt/WWE-2k-repo (private, empty).
   First commit to `main` = README + MANIFEST + scripts only (the one
   direct-to-main exception — an empty repo has no base to PR against).
   All file batches go to branch `muse/2k26-raw` → PR vs `main`.
2. **Bannon** — https://github.com/mhvnsnt/Bannon.
   All batches go to branch `muse/2k26-raw` → PR vs `muse/web-upgrade`.
   No merges without Mars's visual check (standing rule).

## Risks (read before running)

- **GitHub's 100 GB per-repo hard limit.** Each repo receives ~118.8 GB.
  GitHub documents a hard 100 GB cap per repository; pushes may start
  failing past ~100 GB. The driver stops cleanly on push failure with a
  resumable state file. If the cap bites, the remaining ~19 GB needs a
  second repo or a decision from Mars. Do NOT work around a GitHub
  rejection.
- **Push size.** Batches are capped at 2 GB per push (configurable).
  Larger pushes get flaky; smaller batches are slower but resumable.
- **Disk.** The VM had 11 GB free at 13:36 EST 2026-11-20 (PPP job
  finished, _work empty). Peak driver usage is ~2× batch size
  (staged pieces + git objects). The driver checks free space before
  every batch and stops if it drops under the floor (3 GB).
- **Never clear under a running job.** The driver checks for a running
  Runner.Worker before every batch and aborts if one starts.
- **Never touch /data/2k originals.** The driver reads them only.
