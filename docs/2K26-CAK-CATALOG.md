# WWE 2K26 CAK Catalog

The definitive map of WWE 2K26's archive files (CAKs), verified 2026-11-22
by the data-code lane. v1.06 (FitGirl) ships **14 CAKs**; the Steam depot
now has **15** — the 15th is resolved below.

## The 7 catalogued CAKs (52,119 files / 60.71 GB — verified exact)

| CAK | Files | Expanded | Stored | Contents |
|---|---|---|---|---|
| bakedfile00 | 1 | 590,559,426 | 249 B | streaming_install.pck external payload |
| bakedfile01 | 41,298 | 15,901,019,272 | ~4.0 GB | UI, CAS, arena/prop/belt `.mcd`s (1,237), tables |
| bakedfile02 | 197 | 27,436,104 | ~5.1 MB | data tables only (`.jsfb`) |
| bakedfile03 | 7,800 | 4,442,313,816 | ~1.9 GB | clips, SDB, Island/Features, ArenaDefs |
| bakedfile50 | 89 | 26,767,011,578 | 6,408 B | sound manifest (89 `.pck` references) |
| bakedfile52 | 2,515 | 7,533,405,096 | ~2.1 GB | pure textures (2,514 `.tex` + 1 `.tdb`) |
| bakedfile90 | 219 | 5,445,095,828 | ~5.1 GB | video only (219 `.bk2`: 169 Movies/ + 50 UI/) |
| **Total** | **52,119** | **60,706,841,120** | | |

Catalog files land in `assets/reference/wwe2k26/bakedfile{NN}-catalog.json.gz`
(bf00 + bf90 were already in the tree from the coverage lane; bf01/02/03/50/52
land with this program). Machine-readable summary:
`assets/reference/wwe2k26/cak-catalog-unified.json`.

Catalog sources (workspace): bf00 + bf90 from
`bannon-2k26-boltin/coverage/`; bf01/02/50 from
`bannon-fitgirl-unpack/catalogs/` (FitGirl re-extract 2026-11-21); bf03/52
from `bannon-verify-and-complete/lanes/sourcing-2k25-2k26/`.

## The 7 unmapped CAKs (95.94 GB stored)

| CAK | Stored | Status |
|---|---|---|
| bakedfile51 | 12,886,159,034 | **Corrupt in FitGirl as authored** (md5-verified) — high-res textures |
| bakedfile56 | 12,882,660,157 | fg-02, clean, queued post-expansion |
| bakedfile57 | 12,851,758,188 | fg-02, clean, queued post-expansion |
| bakedfile60 | 12,886,739,214 | fg-01, behind the bf51 corruption |
| bakedfile61 | 12,991,547,947 | fg-01, behind bf51; bf100 updates bf61 (PortIT) |
| bakedfile80 | 9,752,997,791 | fg-01, behind bf51 — high-res textures |
| bakedfile100 | 22,262,508,919 | fg-01, clean, extraction aborted on disk |

These are the Tier 4 CAKs: they hold the stock-wrestler `.mcd`s, most
textures, and most `.bk2` video. Every unresolved hash in the decoded tables
points here. The DODI 2K26 download (clean bf51) is queued behind the +200 GB
Oracle expansion, which is blocked on the locked Oracle account (needs
Mars's password-reset approval — main chat owns it).

## CAK overlay rule

CAKs overlay: **the higher-numbered CAK wins for the same path** (PortIT
`CakeSource.cs` — "03 updates 01, 100 updates 61"). Measured across the 7
known catalogs: 5,976 paths appear in more than one CAK; unique known
content is 56.78 GB.

## The 15th CAK — RESOLVED (Oct 28 hypothesis REFUTED)

**The 15th CAK appeared between 26 Mar 2026 and 15 May 2026 — NOT Oct 28.**

SteamDB depot 3717071 manifests:

| Date | Build | CAKs | Size | `.pck` count |
|---|---|---|---|---|
| 26 Mar 2026 | 22507719 | 14 | 103.41 GiB | 90 |
| 15 May 2026 | 23260913 | 15 | 107.40 GiB | 92 |
| 25 Aug 2026 | 26478166 | 15 | 113.90 GiB | 95 |

Patch 1.10 released **14 May 2026** — the day before the first 15-CAK
manifest. The 15th CAK is Patch 1.10 content. Size ≈ +3.99 GiB (Mar→May
CAK total delta; some may be growth in existing CAKs). Likely contents:
Patch 1.10 additions — new Island shop items/bundles, Tiffany Stratton's
new entrance, Demolition entrance updates, creation-suite data — plus 2 new
`.pck` sound banks.

**The 15th CAK's NUMBER is not publicly identified.** No GitHub or
community source names it; SteamDB file lists are JS-rendered and the
manifest history needs a Steam sign-in; Aurora CAK Foundry v1.7.5 notes say
"all 15 CAKs from both the original WWE 2K26 release and v1.14" but do not
number it (and that phrasing conflicts with SteamDB's March 14-CAK manifest
— SteamDB is primary). Do NOT guess the number.

Caveat: SteamDB has not processed a file list newer than the 25 Aug 2026
manifest; the current build (18 Nov 2026) file list is unprocessed, so a
further CAK after Aug 2026 cannot be ruled out from SteamDB alone.

## Path hashes

Table references to CAK content are u64 **FNV-1a 64 of the lowercased
catalog path**. The join is proven (PropsData 808/808, ArenaData 196/196)
and is the mechanism by which every decoded table resolves its file
references. See `docs/2K26-CHARACTER-ASSEMBLY.md`.
