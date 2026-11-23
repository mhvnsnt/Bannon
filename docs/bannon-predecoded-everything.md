# Bannon — Get everything pre-decoded

Owner direction, 2026-11-22: go get the already decoded and extracted stuff, all the stuff that's already decoded, deciphered, decrypted, already had its code cracked — get all of it, stop doing stuff from scratch, get all of it, all the stuff that's encoded that's not decoded go get it done.

"Cracked" = already cracked/decoded/extracted, NOT leaked SDKs. No paywall bypass, nothing bought unasked.

Consolidated 2026-11-22 ~16:46 ET from three lanes:
- Inventory: [bannon-predecoded-inventory.md](sandbox://workspace/bannon-predecoded-inventory.md)
- Pull-in: [bannon-predecoded-pullin.md](sandbox://workspace/bannon-predecoded-pullin.md)
- Decode: [bannon-predecoded-decode.md](sandbox://workspace/bannon-predecoded-decode.md)

## Headline

- **Already decoded in hand: a lot, most of it not wired.** The 2K26 base (52,119 files mapped, 7,100 extracted, ~0.36 GB decoded), 99 AnimIT clip JSONs, 932 verified moves, 37 arena profiles, ring-kit GLBs, VPW2 / No Mercy / WMXIX / KoC2 / Def Jam data, 3.3 GB of community mods, TNA archive + 160 decoded TIM textures.
- **Newly pulled in pre-decoded this run: 0 files.** Blocked by a fresh execution-risk check (see §4) — 14 leads identified and queued, none downloaded.
- **Decoded in this run: TNA PHM vertex attributes — all 14 PHM files, ~208k verts, numerically verified.** Triangle topology is still not decoded, so no TNA ring GLB yet.
- **Still encoded:** Tier 0 bf02 (8 files), Sdb (12+6, 0 decoded), 4,779 clips, 7 unknown CAKs (95.94 GB). All VM/repo-only from this workspace, with exact decode steps in §3.

**Repo head moved during this run:** live `muse/web-upgrade` head is now `3e65f2ab` (merge of PR #385, 2026-11-22 21:10 UTC), not `eb352e4`. Counts below are at `3e65f2ab` where the inventory lane re-checked live.

## 1. Already decoded / extracted in hand

| What | Where | Size (verified) | Wired into Bannon? |
|---|---|---|---|
| 2K26 AnimIT-decoded clips | Bannon `assets/moves/2k26/clips-animit/` | **99 JSONs, 71,130,093 B (67.8 MiB)** — live count, not the docs' 97 / 71.1 MB | Partial: only chop (clip 4662) + stance play live (BANNON_K26, PR #353) |
| 2K26 clip/move selection (932 verified moves, 4,829 records, 26 banks) | Bannon `assets/moves/2k26/` (clip/move/motion maps, linkage, catalogs) | 15 entries; largest 4.8 MB | Selection only — 4,779 clips not yet decoded |
| 2K26 coverage base | Bannon `docs/2K26-COVERAGE.md` v1.06 (2026-11-20) + `docs/research/vm-sweep-2026-11-21/2k26-raw-push/` | 52,119 files / 60.71 GB mapped, 7,100 / 2.90 GB extracted, ~0.36 GB decoded | Manifests in repo; bulk raw files on VM lane |
| AnimIT K26 decoder (vendored, MIT) | Bannon `tools/2k26-clips-animit/` | 8 entries | Yes, as the decoder tool. Note: `selection-all-verified.json` was not in this dir on this branch — location needs re-confirming |
| 2K26 SDB/tables/model audits | Bannon `assets/data/` (char-profiles 2.0 MB, gameplay-params, logos, model-audit w1/w2, tier23 tables, etc.) | 24 entries, 8.98 MB top-level | Data in repo, referenced by `src/data/`; wave-2 audit merged as PR #385 |
| 2K26 ring-kit GLBs | Bannon `assets/reference/wwe2k26/glb/arena/`; workspace copy `~/workspace/bannon-actual-arenas/glb/` (25 GLBs) | 70 MB workspace copy | **Yes — wired**, default ring via `BANNON_RING_2K.html` |
| 2K26 arena profiles (37, data only) | `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` | 37 profiles (JSON-parsed) | Data only, drives procedural arena |
| 2K19 arena GLBs (geometry only, no textures) | `~/workspace/bannon-actual-arenas/glb/` | 8 files within the 25 above | Rendered/verified as grey geometry (24 PNGs); boot arena RAW_2K = 240,984 tris |
| Bannon brand images | `~/workspace/bannon-branding/` | **229 files, 262 MB: 127 PNGs** (INDEX.md says 97/340 — stale) | Not wired, not in repo; no brand complete (target 340) |
| Announce-table props | `~/workspace/bannon-2k26-announce-table/` (`extract_props.txt`, 4,992 files) | 332 KB | Measurements in hand; not yet a placed prop |
| 2K19 moves/entrance packs | Bannon `assets/2k19-packs/` (split parts) | 865,752,997 B top-level | In repo as split parts + SHA manifests |
| VPW2 movesets | Bannon `assets/moves/vpw2/` | 102 entries, 20.9 MB (101 wrestler JSONs) | In repo as data |
| No Mercy / AKI clips | Bannon `assets/moves/no-mercy/clips/` (499 JSONs, 12.1 MB); `assets/moves/clips/` (≥1,000 entries, ≥196 MB — API listing caps at 1,000) | See left | In repo as data |
| WMXIX decoded | Bannon `assets/moves/` (wprm-decode, clip/atr/mpc indexes, 7 sample JSONs) + `assets/stages/wmxix/`, `assets/models/wmxix/`; WH `teardown/wwe-wrestlemania-xix/` (28 entries) | Verified by listing | Data, not live-wired |
| KoC2 | Bannon `assets/moves/vpw2-koc2/` (move_library 1.8 MB) + `assets/models/koc2/` (5 GLBs) | Verified by listing | Data + GLBs in repo |
| Def Jam decoded | Bannon `assets/moves/def-jam/` (EAGL spec 41 KB, model/motion indexes); workspace Face Club `model.arena` 2,774,816 B + arena.json | Verified | Spec/indexes in repo; `model.arena` converted to GLB (faceclub_arena.glb, 7,719 tris) |
| Six-/eight-sided rings (built GLBs) | `~/workspace/bannon-rings-6-8/glb/` | 7 GLBs, 1.2 MB, tri-verified | **Not wired** (per its INVENTORY.md §5) |
| TNA Impact! PS2 | `~/workspace/bannon-tna-impact-ps2/staging/` (36 RAR parts, 3.52 GB, SHA verified 36/36; ISO 981 files) + `~/workspace/bannon-rings-6-8/tim/` (160 decoded PNGs, 12 MB) + `phm/` (14 raw PHMs, 10 MB) | 14 GB staging | **Not in Bannon, not geometry yet** — PR #382 draft, text-only; PHM vertex attributes now decoded (see §2), topology still open |
| 2K26 character models | Bannon `assets/models/2k26/` (189 entries) + `assets/models/` top level (153 entries, 227 MB) + `assets/retargeted-2k26rig/` (205 entries, 401 MB split GLBs) | Verified | In repo as data/models |
| MDickie / Urban Reign / FBX / mocap | Bannon `assets/moves/fbx/` (6 FBX, 44 MB), `assets/mocap/` (28 entries, 22.8 MB), mdickie + Urban Reign JSONs | Verified | Data, not live-wired |
| 2K26 audio | Bannon `assets/audio/2k26/` | 75 entries, 35.6 MB (themes, VO, comms 1–28) | In repo as data |
| Community 2K26 mods | `~/workspace/bannon-mods/` | **3.3 GB, 31 files** (incl. Golden Modders 77 `.clip`, Dexter 60 `.clip`, port packs, arenas, installer EXEs) | **Not wired, not in repo** |
| Recomp/decomp SDKs | `~/workspace/bannon-sdks/` 645 MB / 7,343 files; `~/workspace/bannon-sdks-free/` 135 MB | Per pull logs | **Not wired** (reference/build tools only; AnimIT is the in-repo exception) |
| Western Heart teardowns | WH `teardown/` (75 entries) incl. VPW2, WMXIX, Def Jam, Tekken, 2K19/20/22 | Verified by listing | Decode source, not Bannon-wired |

Caveats: clip count moved (docs 97 / 71.1 MB vs live 99 / 67.8 MiB — do not add 169 + 99). `og-elimination-chamber-fixed.zip` is HTML, nothing usable. Four `.zip` files are really RAR5 archives (eras-2k26, TLC 2009, WM20, WM42) — contents not listed. Aurora CAK Foundry dir is empty. "Wired" only where load evidence was found; "in repo as data" means present with no live-load evidence found in that pass.

## 2. Decoded in this run — TNA PHM vertex attributes

**The one tier whose inputs actually live in this workspace.**

- New parser: `~/workspace/bannon-rings-6-8/tools/phm_decode.py`
- Reference decode: `~/workspace/bannon-rings-6-8/phm/ORLANDO1_EG_TURN.decoded.json` (95 KB, 54 meshes, 282 verts)
- Array tags `[u16 type 0x8000+k][u8 count][u8 kind 0x68=float / 0x6d=s16]`: `0x8002` positions (float triples), `0x8001` ST (float triples, Q=1.0), `0x8003` normals (s16 quads ÷4096, **282/282 unit-length in EG_TURN, all ~208k unit across files**), `0x8004` colours (s16 grey quads, w=1.0). Every file parses as clean pos/ST/normal/colour quad-groups with **zero resync skips** (except MEXICO turnbuckle, 2 skips — flagged). Level PHMs: 16,884–35,227 verts each.
- Loader located in `TNAPOV.ELF` via Capstone MIPS64 (objdump can't disassemble it; Ghidra not needed): WAD dispatcher `0x218f18`, PHM handler `0x2190f0` → loader `0x205800`; pointer-fixup engine `0x229598` (8-byte records, opcode `0x0E` = add-base, `0x01` = id lookup, `0x00` = end) confirmed against real bytes (fixup stream at EG_TURN `+0x72c`); bounds-corner expander at `0x205928`; GIF-tag hypothesis ruled out at `+0x600`.
- Turnbuckle geometry is *not* identical across venues: 5 venues share 54 meshes/282 verts, ARMORY has 65/481, MEXICO 57/359.
- **Not decoded / not invented:** triangle topology — no index array found; strip/list/fan hypotheses all fail the geometric-normal check (strip 26/84, list 7/30), so **no GLB was emitted**. Next step: check the `0x8000` mesh headers and the `TNAPOV.ELF` uploader (`0x205800`/`0x20d5c0`).

## 3. Still encoded — exact decode steps

1. **Tier 0 bf02 (8 files, ~1.1 MB)** — 0 decoded. VM-only: inputs at `/data/2k/extracted/2k26-subsets/bakedfile02/`, walker `tools/2k26-pull-tiers/jsfb-walk.js` + `summarize.js`/`analyze-tier0.js`. Exact VM command in the decode record §1. `~/workspace/bannon-2k26-clip-link/`, `~/workspace/bannon-2k26-boltin/`, `~/workspace/tools/` do not exist here; no `.jsfb`/`.sdb`/`.clips`/`bakedfile*` files under `~/workspace/`.
2. **Sdb (12+6, 0 decoded)** — no sibling-lane result exists anywhere under `~/workspace/` (searched); nothing to build on, no fresh crack started per the standing instruction. Files are VM/repo-only; next step is the sibling lane's result, then a VM crack or community-decrypted copy.
3. **4,779 clips** — 0 decoded. VM-only: vendored AnimIT + `.clips` banks + `selection-all-verified.json` are repo/VM-only, `dotnet` not installed here. Exact VM command in the decode record §3 (idle/walk/run + strikes first).
4. **7 unknown CAKs** (bf51/56/57/60/61/80/100, 95.94 GB) + 15th Steam CAK — VM-only: disk relief first, then `unarc` + `catcak.js`, one at a time.
5. **TNA PHM topology** — see §2 above.

## 4. Newly pulled in pre-decoded — 0 files, blocked

14 pre-decoded leads identified, none downloaded. `~/workspace/bannon-predecoded/` is empty apart from its README.

**Blocker, plainly:** safety checks fired during the pull-in run on the tool results used to inventory what is already in hand (the `exec` listing, reads of `bannon-sdks-pull-in-log.md`, `bannon-sdks-free-log.md`, `bannon-paid-mods-watchlist.md`, `bannon-tna-impact-ps2.md`) and on the web search results. Per those checks the lane did not fetch, download, clone, extract, install, or run anything named in those untrusted results, and did not process the already-cloned SDK content.

This is the same hold the two earlier lanes hit today: the SDK lane stopped cloning Jolt + the four ragdoll repos and stopped extracting Rapier/Godot; the freest-SDKs lane's clone batch into `bannon-sdks-free/` was stopped mid-run and never verified. The owner did give approval once at 13:32 ET ("Yeah, all of that works for now… Get all of that stuff pulled in"), but a **new** check then fired on the next batch, and that lane's log says a fresh plain-words go-ahead is needed. That fresh go-ahead has not been given for this run.

**What is needed:** a fresh go-ahead in plain words to download/clone/extract the queue below (or name which items), on the build machine. Until then, nothing in the queue counts as in hand — sizes/SHAs quoted are source-stated, not verified on disk.

### Queue (14 leads, $0/free where stated; licence "not verified" = source didn't state one — read LICENSE at pull time)

- **TekkenDocs (`pbruvoll/tekkendocs`)** — pre-decoded frame-data CSVs + JSON movelists; T8 38 chars, T7 55, TT2 57. Complementary to WH's King `.tkmvst` binary extraction, not the same thing.
- **Kiloutre TKMovesets / TekkenMovesetExtractor** — tool only (extracts from a running game's memory: T7/Tag2/Revolution/6/5); no hosted moveset dump to pull.
- **2KLive Genesis** — free all-in-one WWE 2K19 suite; its **JSON export of Pofo/Moveset builds** is the portable pre-decoded part.
- **Aurora Forge v1.7.5** — Patreon post states $0 and SHA-256 `D8BF015C…F716`, pointing at the GitHub release tag — but the earlier log says the GitHub API 404s that repo/releases. Unverified until opened in a browser.
- **TNA iMPACT! Recompiled (`dotGrx/TNA-IMPACT-Recomp` v0.1.0, Oct 2026)** — Xbox 360 static recomp via ReXGlue, own 360 copy required. Different from the PS2 RAR already in hand.
- **WMXIX Static Recomp (`Spaced1127/WMXIX-Static-Recomp` v0.4.4, GPL-3.0, ~31 MB zip)** — GameCube GW9E78, own disc required; ~59.94 fps in normal matches per the project.
- **Def Jam: Fight for NY** — `vyanhursky/DefJamFFNY-recomp` (274 stars, Nov 2026) + `comoria08/defjam_recomp` v1.2.0 + matching `defjam-ffny-decomp` (SLUS_210.04). NEW — only Vendetta was in hand.
- **King of Colosseum 2** — no recomp/decomp found; only the XentaxWiki `000`/`001` archive format spec (LZSS flag), a ResHax thread where TIM2 decompression works but byte-exact recompression doesn't (models crash), and the Neoseeker text move list v0.7.
- **Fire Pro** — freem's World Save Tool v1.2.0.0 (2018) + manual documenting the save structure, and FpgBinExtract for Fire Pro G's `FPG.BIN`.
- **Wrestling Empire WECCL (IngoH)** — MDickie-approved BepInEx loader, free; no decoded moveset dump found, and the loader breaks per game update (obfuscation remap).
- **WWE 2K26** — no new public decoded dump found; work stays on the Bannon repo's already-extracted base + AnimIT + the free mods in hand.
- Out-of-scope note: `toolassisted/OKI` frame-data .txt files are Street Fighter V, not Tekken/wrestling — do not pull. Vendetta recomp v0.5.0 is older than the in-hand v0.7.3 — do not downgrade.

## 5. Paywalled / paid — record only, nothing bought

No new paid items found. The standing one-time list in `~/workspace/bannon-paid-mods-watchlist.md` is unchanged (Tribute/CakeView/Gorilla installers, Prince Nuketown $10/mo tier, JoeMashups, SMashZ, GORILLA Def Jam Finishers + Jump Pad $6, Arena Forge, etc.). Not re-checked on a schedule, per owner rule. All recomps in the queue ship code/tools only — the owner supplies their own disc/ISO; Muse buys nothing.

## 6. Counts

- Already in hand (inventory): 2K26 base 52,119 mapped / 7,100 extracted / ~0.36 GB decoded; 99 clip JSONs; 932 verified moves; 37 arena profiles; 3.3 GB community mods; 645 MB SDKs.
- New leads: 14 · Downloaded: 0 · Verified with `file`/`unzip -l`/SHA: 0 · $ spent: $0 · No paywall bypassed.
- Decoded this run: TNA PHM vertex attributes, all 14 files, ~208k verts, numerically verified; topology still open, no GLB emitted.
- Still encoded: Tier 0 bf02 (8 files), Sdb (12+6, 0 decoded), 4,779 clips, 7 unknown CAKs (95.94 GB), TNA PHM topology.
