# 2K26 Tier 4 Plan — Bulk Art/Media + Uncatalogued CAKs

**Lane:** bannon-2k26-boltin/pull-tiers · **Date:** 2026-11-20 · **Status: PLAN ONLY — nothing extracted.**

This plan covers the Tier 4 work from PR #174's sweep: the bulk art/media files
plus the 7 still-uncatalogued CAKs. It is sequenced **behind** the raw 2K push
finishing and the Oracle VM disk recovering. Do not start extraction while the VM
is at 100% disk.

## Current state (2026-11-20)

- **VM disk: 100% FULL** (3.3–4.2 MB free across three independent checks).
  The raw push driver (`/home/ubuntu/2k26-raw-push/push-2k26-raw.sh`) is **dead**
  — no process running; done/ markers show batch-003 in both repos + batch-004 in
  WWE-2k-repo only. It died partway through batch-004's Bannon push, almost
  certainly on the disk floor (driver log: `FATAL: free disk 3989504B < floor
  3221225472B — stopping`). A disk follow-up lane (workdir `~/workspace/disk-clear/`)
  owns verification + clearing + restart. **The raw push is parent-owned; this
  lane does not touch it.**
- **Coverage stream (PR #194)** catalogued bakedfile90 + bakedfile00, leaving
  **7 unknown CAKs: 51, 56, 57, 60, 61, 80, 100**. Numbers below come from its
  `docs/2K26-COVERAGE.md`.

## The 7 unknown CAKs

| CAK | Stored bytes | Known content |
|---|---|---|
| bakedfile51.cak | 12,886,159,034 | High-res textures (PortIT) |
| bakedfile56.cak | 12,882,660,157 | Unidentified |
| bakedfile57.cak | 12,851,758,188 | Unidentified |
| bakedfile60.cak | 12,886,739,214 | Unidentified |
| bakedfile61.cak | 12,991,547,947 | Smaller textures (PortIT); bf100 updates bf61 |
| bakedfile80.cak | 9,752,997,791 | High-res textures (PortIT) |
| bakedfile100.cak | 21,687,134,664 | Smaller textures (PortIT); updates bf61 |
| **Total** | **95,938,996,995 (95.94 GB)** | **87.6% of all CAK stored bytes** |

- Copies exist **ONLY inside the FitGirl bins** (fg-01/02/03.bin, 115.4 GB) —
  no copies on the VM. There is no published file list for any of the seven.
- Installed total 137.81 GB; expanded floor ≥157.53 GB (likely ~320–415 GB at
  2.68–3.68× ratios). A 15th Steam CAK (~12 GB, post-v1.06 patch) exists per
  SteamDB depot 3717071 — number/contents unknown; all percentages are v1.06.
- Already catalogued: bf90 (219 `.bk2` files — 169 Movies/ + 50 UI/, 5.45 GB),
  bf00 (1 file, `streaming_install.pck` external payload, 0.59 GB), and the known
  7 CAKs (13,627,983,403 B stored, 52,119 files, 60.71 GB expanded).

## Extraction method (proven)

The kinshasa lane proved the path on 2026-11-20: `unarc` pulled bakedfile03.cak
(2.04 GB) out of fg-01 in 17 minutes, then TOC-read. Per CAK, the job is:

1. `unarc` the CAK out of the FitGirl bin (**13–22 GB free needed, one CAK at a
   time** — `unarc` is not on PATH at present; locate/reinstall first).
2. TOC-read with `tools/2k26-coverage/catcak.js` + the CAK-foundry readers
   (Aurora `cak-reader.js` / `cak-v99-key.js` — bf03 key `0xff049eb2` verified).
3. Record the catalog (file list + sizes + hashes), delete the CAK, move to the
   next.

**Do not extract a CAK while the VM is at 100% disk.** The gate is: raw push
finished + `/data/2k` cleared per Mars's orders + ≥25 GB free verified on the VM.

## Suggested order

1. **bf80** (9.75 GB, smallest) — prove the pipeline end-to-end cheaply.
2. **bf51** (12.89 GB, high-res textures) — textures are the biggest visible win.
3. **bf61** (12.99 GB) then **bf100** (21.69 GB, largest) — the texture pair;
   bf100 updates bf61, so catalog both before deciding what to pull.
4. **bf56, bf57, bf60** (12.85–12.89 GB each, unidentified) — catalog first,
   then decide by contents.

## Bulk art/media (from the sweep doc §5, after cataloguing)

| Content | Size | Notes |
|---|---|---|
| Belts `.mcd`/`.dds` | 2.3 GB | |
| Movies/SS `.bk2` titantron videos + bumpers | — | bf90 has 219 `.bk2` (5.45 GB) already catalogued |
| LightShow/Chases contents | — | |
| Animation 691 `.clip` | 3.0 GB | |
| Props | 3.09 GB | |
| Audience | 3.8 GB | |
| Characters | 7.8 GB | |
| bf50 `sound/*.pck` (89 banks) | ~24.9 GB | |

Pull order within bulk media: belts + titantrons first (visible in menus/entrances),
then Characters, then Animation/Props/Audience, then sound banks last (largest,
least visible per byte). Land decoded/wired parts in Bannon + raw pieces in both
repos per Mars's two-repo order (split ≤100 MB, branch + PR, no merges).

## 8 unextracted CAKs (from the original brief)

The brief listed 8 (51, 56, 57, 60, 61, 80, 90, 100). bf90 is now catalogued
(coverage stream, PR #194), leaving the 7 above. bf90's 219 `.bk2` files still
need pulling + wiring (titantron videos feed the Tier 0 tron registry in this PR).

## Blockers (exact)

- **VM disk 100% full** — extraction needs 13–22 GB free per CAK. Blocked until
  the disk follow-up lane clears staging + PPP residue and the raw push restarts
  and finishes, and `/data/2k` is cleared after verification (Mars's delete word).
- **Raw push dead** — parent-owned; do not restart it from this lane.
- **`unarc` not on PATH** — locate or reinstall before the first extraction.
- **No published file lists** for the 7 CAKs — the first pass is catalog-only;
  content decisions come after the TOC read.
