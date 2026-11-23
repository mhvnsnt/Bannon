# Nakamura .mcd hunt — which unextracted CAK holds Characters/630_*?

**Status 2026-11-20 ~13:30 EST: bakedfile90 RULED OUT. 7 candidates left
(51/56/57/60/61/80/100). No static map exists anywhere — the hunt proceeds
by extract → list → grep, cheapest CAK first. bf80 is runnable NOW at 14G free.**

## What was ruled out, and how

### bakedfile90 — RULED OUT (listed live 2026-11-20 ~13:26 EST)
- GameDrive partial: `/data/2k/downloads/2k26/WWE 2K26/bakedfile90.cak`,
  logical 5,445,116,260 B, real 601,755,648 B (11.05%), 58 extents.
- Offset 0 IS present (first extent [0 .. 22,708,224), 22.7 MB contiguous);
  header is `FDIR 09 09` (v9.9). `cak-list.js` with the `cak` reader
  (cak-reader.js — the v9.9 path; the script's comment claiming cak20 is
  the 2K26 path is wrong per SOURCING_2K25_2K26.md) opened it cleanly:
  **219 files, all names resolved, 0 warnings, key 4080450400 recovered.**
- Contents: **Movies 169 + UI 50. 0 .mcd files, 0 Nakamura entries,
  0 Characters/ folders.** Nakamura's .mcd is NOT in bf90.
- Trust check: the listing is only as good as the spans it reads. The file
  table + string table live in the header region (cak-reader.js reads them
  from header offsets w[15]/w[17]); all 219 names resolved with 0 warnings
  and the key recovered — the table spans are present and intact. A
  truncated/corrupt table would fail the open or leave names unresolved.
- Caveat: this is the GameDrive build, not FitGirl v1.06 (sizes differ
  slightly between builds, e.g. bf03 1.66 GB vs 2.04 GB). The file SET is
  the same game version; a Movies+UI CAK holding zero character files in
  one build will not hold Nakamura's model in the other. Treat as ruled
  out; if all 7 remaining CAKs come up empty, re-check bf90 from FitGirl.

### Already ruled out before this task (verified from local catalogs)
- bf01 (41,298 files): 1,237 .mcd files, but 0 Nakamura .mcd. The 10
  "630_" hits are UI/MyCAREER files (locator_0630, nameplate_0630, etc.),
  not the wrestler. Character .mcds in bf01 cover 8 wrestlers
  (312/333/368/629/734/753/816/1025) + referees/announcers/ring staff.
- bf03 (7,800 files): 227 .mcd, 0 Nakamura .mcd. Adds 620_Alexa_Bliss +
  814_Iyo_Sky.
- bf52 (2,515 files): **0 .mcd files at all**; 28 Nakamura entries, all
  textures (.dds). bf52 is a wrestler-texture CAK (100 Characters folders).
- bf02/bf50: 0 .mcd, 0 Nakamura.
- No Nakamura .mcd anywhere in `/data/2k/extracted/` on the VM
  (find, 2026-11-20 ~13:24 EST) — only the bf52 texture dir.

### No static map exists (checked 2026-11-20)
- SOURCING_2K25_2K26.md: full CAK table (sizes/bins) but no contents map
  for unextracted CAKs.
- bannon-2k26-models, model-coverage, model-upgrade-sourcing lanes: zero
  mentions of 51/56/57/60/61/80/100.
- library-picks 2K22 CAK listings (bf00/01/02): 2K22's layout is entirely
  different (bf00 = arenas/animation, bf01/02 = CAS-heavy, 0 .mcd files —
  2K22 uses a different model format). No transferable pattern.
- Aurora NT100 sources: no CAK-content knowledge (no bakedfile references
  in the toolchain tools).
- GameDrive partials: only 00/01/03/52/90 exist as sparse files on disk
  (torrent paused, 1 seeder). No other CAK has any bytes on disk to list.

## Hunt order (cheapest first; fg-01 fast chain before fg-02 slow chain)

Exact sizes decoded from the fg-01 `t` log (`/tmp/unarc-fg-01.log`,
mod-2^32 + compressed-MB cross-check). Threshold = CAK + 0.63 GB srep
spill + 2.0 GB floor (SOURCING doc convention).

| # | CAK | Exact size | Bin | Free needed | Status at 14G free |
|---|---|---|---|---|---|
| 1 | bakedfile80.cak | 9,752,709,705 B (9.75 GB) | fg-01 (11th) | ~12.4 GB | **RUNNABLE NOW** |
| 2 | bakedfile51.cak | 12,886,159,034 B (12.89 GB) | fg-01 (7th) | ~15.6 GB | blocked by ~1.6 GB |
| 3 | bakedfile60.cak | 12,886,739,214 B (12.89 GB) | fg-01 (9th) | ~15.6 GB | blocked by ~1.6 GB |
| 4 | bakedfile61.cak | 12,991,547,947 B (12.99 GB) | fg-01 (10th) | ~15.7 GB | blocked by ~1.7 GB |
| 5 | bakedfile56.cak | ~12.88 GB | fg-02 (1st, slow bzip3 ~1.5–2 hr/pass) | ~15.6 GB | blocked |
| 6 | bakedfile57.cak | ~12.85 GB | fg-02 (2nd, slow) | ~15.5 GB | blocked |
| 7 | bakedfile100.cak | 22,262,508,919 B (22.26 GB) | fg-01 (5th) | ~24.9 GB | blocked |

Notes:
- fg-01 extractions run ~10 min per CAK (bf52 precedent). fg-02 passes
  take ~1.5–2 hr each (single-threaded bzip3, single solid block — every
  fg-02 extraction decompresses from the start of the block).
- The 12.9 GB CAKs need only ~1.6 GB more than the current 14G free. Any
  small relief (or the TeraBox move of /data/2k, 113G) unlocks all of them.
- bf100 last: biggest, and most likely a bulk/misc CAK — but that is a
  guess, not evidence. Cost order is the only principled order.

## List-first protocol (per CAK — do NOT pull blind)

1. Extract the CAK from its bin (proven unarc template; Temp → /dev/shm;
   verify exact size + FDIR header). Gate: free disk ≥ threshold above.
2. **List FIRST, before pulling anything:**
   `node list-cak-search.js /data/2k/extracted/2k26/bakedfileXX.cak /data/2k/extracted/2k26-subsets/bakedfileXX-catalog.json.gz`
   (this script is in this dir; scp it to the VM with the pull scripts).
   It prints the .mcd count, all Nakamura/630 entries, all Characters/
   folders, and saves the catalog gzipped (sourcing-lane convention).
   Copy the catalog back to the sourcing lane workdir too.
3. If 630 .mcd found: pull ONLY Nakamura's set via cak-extract-plan.js
   (selection: `Characters/630_Shinsuke_Nakamura_2019/BaseModel/baseModel.mcd`,
   `Characters/630_Shinsuke_Nakamura_2019/630_Default_Attire/Attire.mcd`,
   plus any `.mskinfo`/`.mtls` siblings in those dirs — check the catalog
   first). Expected pull size: small (tens of MB — pulled wrestlers'
   full .mcd sets run ~10–60 MB). Then verify with cak-verify.js.
4. Delete the CAK. Move to the next CAK only if 630 was NOT found.
5. Stop the moment 630 is found. Every catalog saved stays saved — the
   hunt also answers the .mcd location for the other 11 bf52 wrestlers
   (626/911/922/981/622/714/960/923/754/947/966), whose .mcds are also
   unlocated. One listing pass per CAK covers all of them.

## Expected payload (when found)
- `Characters/630_Shinsuke_Nakamura_2019/BaseModel/baseModel.mcd`
- `Characters/630_Shinsuke_Nakamura_2019/630_Default_Attire/Attire.mcd`
- Siblings to grab in the same pull: `.mskinfo`, `.mtls` in those dirs.
  Textures are ALREADY in hand (28 files, bf52 pull, 81.6 MB).
- Then: mcd2glb → rigged GLB (models lane, proven on 57 chars), and the
  bone names from the .mcd feed the clip→rig bone map (see decode-path.md).

## Zero-disk-cost lead (keep in back pocket)
The partial-listing trick is PROVEN (bf90 above): if the GameDrive torrent
ever delivers the first ~25 MB span of another CAK, `list-cak-search.js`
lists it with zero extraction and zero disk. Currently no other CAK has
any bytes on disk; the torrent is paused per the disk order. Do NOT resume
it for this — the FitGirl path is faster and the swarm has 1 seeder.
