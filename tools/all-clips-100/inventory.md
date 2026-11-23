# Bannon — Full clip inventory, all sources (lane 2 of 4, all-clips-100% push)

- Date: 2026-11-22 (EST, evening). Inventory only — nothing decoded in this lane.
- Method: counts taken from files, not guesses. Workspace files counted directly
  (`zipfile` listings, `ls`/`du`, JSON parses). Repo counts verified live in this
  lane via the GitHub connector (account `mhvnsnt`, connected) against
  `mhvnsnt/Bannon` branch `muse/web-upgrade` (directory listings parsed to
  counts + byte sums; small JSONs fetched whole and parsed), plus `main` spot
  checks. Where a count could NOT be verified live, the source doc is named and
  the count is marked **per prior doc**.
- Definitions used throughout (do not mix them):
  - **Clip record / clip file** = one animation clip (one `.clip` file, one
    Bannon JSON clip, one parsed clip-map row, one NPY/VPW2 clip, one YANM
    motion, one `.ord` motion file — unit stated per row).
  - **Decoded (AnimIT-full)** = a 2K26 clip fully decoded to a per-clip JSON
    by the AnimIT K26 decoder (the PR #231 sense: 169).
  - **Decoded/parsed (coverage sense)** = a clip-map row whose bank was parsed
    (`animit-coverage.json`: 5,277). NOT the same as AnimIT-full.
  - **Landed** = a per-clip JSON sitting in `assets/moves/2k26/clips-animit/`.
  - **Live in a match** = actually plays in a live Bannon match (only the chop).
  - **Move** ≠ clip: one move maps to MANY clip records (variants,
    attacker/receiver). Never add a move count to a clip total.

## 0. Headline

- **Grand total, six counted clip banks: 19,655 clip records.**
  2K26 parsed rows 11,372 + mod packs 137 + 2K19 973 + VPW2 6,291 +
  No Mercy 499 + Tekken 383 = **19,655**.
- **All-source motion records (adds the four smaller indexed sources):
  21,473.** + Def Jam 306 `.ord` motion files + Urban Reign 1,151 +
  WMXIX 170 + MDickie 191 anim sequences = +1,818.
- **Excluded from both totals (not countable as clips):** TNA ANIM WADs
  (5 files, unparsed — no per-clip count exists), KoC2 MVS files (16,660
  files, bitstream uncracked — 0 decoded), King `.tkmvst` (2,787 *moves*,
  not clips, artifact-only), 2K26 full-bank *estimate* (73,986–84,138,
  bytes-scaled, not a count), 2K26 port-pack `.clips` *bank* files (28 banks,
  clip records inside uncounted).
- **Live in a match today: 1 clip** — 2K26 motion 4662 'Reach - Chop'.
  Everything else is data, decoded, or undecoded — not playable.
- **Status changes found live in this lane (docs were stale):**
  PR #128 (VPW2) is **closed, merged True** (was "open" in the plan docs);
  PR #352 (150 baked 2K26 clips) is **closed, merged True** (was "open").
  VPW2 data is on `main` too (102 entries, same 20,852,218 B).

## 1. Per-source tables

### 1a. WWE 2K26 bank — the big one

| Item | Count | Source file (exact) |
|---|---|---|
| Clip-map rows (current census) | **11,372** | `assets/moves/2k26/animit-coverage.json` (3,813 B, `muse/web-upgrade`, fetched whole + parsed this lane; SHA `5d892c3f…`) — MotionArea 8,312 / CaeAdvanced 707 / reversals 2,353 |
| Convertible yes / no / partial | 5,263 / 6,100 / 9 | same file (`by_convertible`) |
| By class: skeleton / unknown-skeleton-likely / facial / unknown / camera / non-skeleton | 5,263 / 3,151 / 131 / 2,734 / 79 / 5 | same file (`by_class`) |
| Decoded / parsed ("in_hand", "decoded") | **5,277** | same file (`clip_map.in_hand`, `decoded`) — parsed records, NOT landed JSONs |
| Landed as AnimIT JSONs | **97** | same file (`clip_map.landed`); confirmed by `k26-clip-roles.json` (97 clips, fetched whole this lane) |
| Bank not extracted (VM pull needed) | **5,890** | same file (`by_block_reason`) |
| Non-convertible detail | facial 131 / camera 79 / skeleton-unlikely 3,151 / unknown 2,734 / non-skeleton 5 | same file |
| Full-bank total | **73,986–84,138 ESTIMATE only** | same file (`full_bank_estimate`) — bytes-scaled, "ESTIMATE, not a count" |
| CAM records / distinct move IDs | 14,999 / 8,167 | `assets/moves/2k26/linkage-index.json` (2,049 B, fetched whole + parsed this lane) |
| Clip records parsed (linkage) | 11,343 | same file (`clip_records_parsed`) — see conflict C3 |
| Clip files parsed | 151 | same file |
| Verified moves | **932** | same file (`verified_moves`); also PR #128-style selection docs |
| File-known moves | 7,224 | same file |
| Unlinked moves | 3 (65535, 68214, 100000) | same file |
| Library moves / distinct motion IDs | 8,321 / 6,792 | `animit-coverage.json` (`bank_reconciliation`) |
| Landed clip JSONs in repo (dir entries) | **99 entries, 71,130,093 B, all `.json`** | `assets/moves/2k26/clips-animit/` listing, `muse/web-upgrade`, counted live this lane — **97 real clips + `clips-manifest.json` + `decode-report.json`** (names checked). Same 99 entries / 71,130,093 B on `main` (checked live this lane) |
| Motions in landed set | 26 | per prior doc (`docs/2K26-CLIPS-ANIMIT.md`, PR #231) |
| AnimIT-full decoded | **169** | per prior doc (PR #231, merged) — 97 landed + 72 decoded-but-unlanded (lane workdir, re-decodable; not found in repo listing) |
| Live in a match | **1** — chop 4662, 138f, 73 tracks; stance = frame 0 of chop | per prior doc (BANNON_K26, PR #353 merged) |
| Baked STUDIO clips (PR #352) | 150 (97 full + 48 grapple LIFT/DLV segments + 5 windowed strikes), `.jgz` 9.20 MB | PR #352 body, verified live this lane: **closed, merged True** |
| In-hand banks | 13 `.clips` files | `animit-coverage.json` (`in_hand_banks`) |
| CAK census | 799 `.clips` entries bf01+bf03; 514 distinct clip files; 393 MotionArea + 80 Cae + 41 other animbank files; 1,616,186,952 B distinct clips bytes | same file (`cak_census`) |
| Workspace copy | **NONE** — no 2K26 clip manifest, no `.clips` bank, no landed clip JSON exists in `~/workspace` (filename search clean, confirmed by prior lanes and re-checked here: no `selection-all-verified.json`, `clip-catalog.json`, `animit-*.json`, `move-clip-linkage.json`, `k26-clip-roles.json` under `~/workspace`) | — |
| Blocked | 5,890 rows' banks not extracted (VM pull, disk-gated); 6,100 non-convertible; name search never run (manifests repo-only) | `decode-gaps.md` §3.5–3.6 |

### 1b. Mod packs (Dexter + Golden Modders) — workspace, verified fresh

| Item | Count | Source file (exact) |
|---|---|---|
| Dexter "Debut Pack - South and Dex" | **10 moves, 60 `.clip` files, 1,671,752 clip B**; zip 1,757,256 B, 163 entries, 10 `.move` | `~/workspace/bannon-mods/dexter-move-pack.zip` — counted by `zipfile` this lane; registry sha256 `649b0dff…` |
| Golden Modders (@ARMITAGETHREE) | **25 moves, 77 `.clip` files, 2,385,464 clip B**; zip 132,247,001 B, 533 entries, 50 `.move`, 4 `.clips` banks | `~/workspace/bannon-mods/golden-modders-move-weapon-pack.zip` — counted by `zipfile` this lane; registry sha256 `bc0be5dd…` |
| **Total mod moves / clips** | **35 moves / 137 clips, 4,057,216 clip B** | `~/workspace/bannon-all-animations-clips-sources/MOD_MOVES_REGISTRY.json` (35 moves; `clip_count` sum re-added this lane = 137) |
| With clips / defs-only | 27 with clips / **8 defs-only (0 clips — do NOT count)**: Middle Rope Bomaye, Military Press GTS, Project Angle, Sacred Silence, Saiba Express, Sandie Driver 3, Standing Lawn Dart, Switchblade Combo | same registry (re-counted this lane) |
| Decoded / landed / live | **0 / 0 / 0** — all 35 `decoded: false` in registry | same registry |
| Staged for decode batch | 24 real clips (Coup De Grace 2: 5, Rope Walk Coup De Grace: 6, Standing Shooting Star Kamigoye: 9, Stinger Splash: 4) + 1 defs-only entry, 54 files | `~/workspace/bannon-all-animations-clips-sources/staging/` — counted this lane (24 `.clip`, 54 files total) |
| Blocked | AnimIT K26 decoder is repo/VM-only (`tools/2k26-clips-animit/`); no decode possible in workspace | `bannon-all-animations-clips-sources.md` §3 |

### 1c. 2K26 port packs (`.clips` BANK files inside other mod zips — banks, not clips)

| Pack zip (workspace) | `.clips` bank files | `.adefs` | Zip size |
|---|---|---|---|
| `~/workspace/bannon-mods/EnzoAndCassPorts.zip` | 12 | 12 | 1,087,078,576 B |
| `~/workspace/bannon-mods/EliasPorts.zip` | 10 | 10 | 174,441,842 B |
| `~/workspace/bannon-mods/FinnBalorEntrancePort.zip` | 5 | 5 | 86,993,417 B |
| `~/workspace/bannon-mods/too-cool-victory.zip` | 1 | 1 | 3,482,332 B |
| **Total** | **28 bank files** | 28 | — |

- Counted by `zipfile` this lane. These are whole `.clips` banks (each holds
  many clip records); the clip records inside were NOT counted — do not add
  28 to any clip total. 0 decoded, 0 landed, 0 live.

### 1d. WWE 2K19

| Item | Count | Source file (exact) |
|---|---|---|
| Clips in Bannon format (pose-key JSON) | **973** | per prior doc (`bannon-animations-plan.md` §1/§3; `assets/moves/clips/*.json` in repo). **NOT re-counted this lane**: live dir listing of `assets/moves/clips/` was refused (result too large — API listing caps at 1,000 entries; predecoded inventory records ≥1,000 entries, ≥196,642,217 B in the first 1,000 listed). Treat 973 as the documented bank size, not a fresh count |
| YANM clips | **279** (hinge tracks on ycg rig) | per prior doc, same sources |
| Move study | 175 moves: FULL 3 / PARTIAL 138 / GAP 34 | per prior doc (PR #147/#148) |
| YANM motion manifest (repo) | **1,000 motions: 873 non-empty, 127 empty, 22,444,704 B**; status `yanm-keyframes-pending` — keyframe VALUES NOT decoded (structure only) | `assets/moves/2k19/motion-manifest.json` (582,063 B), fetched whole + parsed this lane |
| Animation packs (repo, split archives) | 285 MB: 34 motion PACs + 445 entrance PACs; `assets/2k19-packs/` top-level 865,752,997 B, 45 entries | per prior doc (`bannon-predecoded-inventory.md` §11, verified-live there) |
| PAC unpacker | **MISSING from every repo** (`tools/wwe/pac_unpack.py`) | per prior doc |
| Wired | Partial — 973-clip bank sampled by engine (`loadClipFor`, `samplePose`/`sampleBones`); YANM→Bannon retarget is the gap; PR #148 (root motion) open, PR #147 (viewer) open | per prior doc |
| Workspace copy | **NONE** — no 2K19 clip JSON in `~/workspace` | — |

### 1e. VPW2 / AKI (Virtual Pro Wrestling 2)

| Item | Count | Source file (exact) |
|---|---|---|
| Clips total | **6,291 (4,813 move + 1,478 system)** | PR #128 body (verified live this lane) |
| Moves total / linked / unlinked | 14,118 / 10,765 / 3,353 | same |
| With verified receiver (P2) clip | 5,291 | same |
| Clips used by the 98 movesets / unused | 1,101 / 5,190 (3,712 move + 1,478 system) | same |
| Wrestlers | **98** (moveset JSONs) | same; repo dir has 101 JSONs = 98 wrestler + `moveset_sources_vpw2.json` + `vpw2_roster.json` + `vpw2_slot_map.json` (names checked live this lane) |
| Repo location | `assets/moves/vpw2/` — **102 entries (101 JSON + README.md), 20,852,218 B**, on `muse/web-upgrade` AND on `main` (both counted live this lane) | dir listings |
| PR status | **#128 closed, merged True** (verified live this lane — was "open" in plan docs) | `pull_request_read` get |
| Converted to Bannon clips / landed / live | **0 / 0 / 0** — data landed as moveset JSON, not as playable Bannon clips; NPY → Bannon conversion + VPW2 skeleton retarget both owed | per prior doc |
| Workspace copy | **NO NPY clips, NO moveset JSONs in `~/workspace`** — only the decomp table `~/workspace/bannon-sdks/aki/vpw2-decomp/asm/data_000/editmoveid.s` (2,622 lines, move-name → anim-ID; dive IDs e.g. Frog Splash 0x2FED, Shooting Star 0x2FE3, Moonsault 0x2FDE, Superplex 0x2C25) + recomps (`VPW2Recomp`/`WWFNoMercyRecomp` v0.3.2 GPL-3.0, `VPWStudio` MIT) | counted/read this lane |
| Blocked | NPY→Bannon conversion + retarget (VM-only); Mars review gate is now passed (merged) | — |

### 1f. WWF No Mercy (AKI family, separate from VPW2)

| Item | Count | Source file (exact) |
|---|---|---|
| Clips (Bannon JSON) | **499 JSON files, 12,081,265 B** | `assets/moves/no-mercy/clips/` listing, `muse/web-upgrade`, counted live this lane |
| Manifests | `assets/moves/nm/` — 7 entries, 7,254,230 B incl `clips-manifest.json` (3,159,450 B), `moves-enriched.json`, `move-damage.json`, `moves.json` | per prior doc (`bannon-predecoded-inventory.md` §13, verified-live there) |
| Wired | Unknown — `assets/moves/no-mercy/already-wired.json` (14,518 B) exists; contents NOT read in any pass; do not quote a wired count from its name | same |
| Overlap note | No Mercy is the AKI family; its 499 are counted separately from VPW2's 6,291. Whether any NM clip duplicates a VPW2 clip ID is **unverified** — flag, do not merge the counts silently | — |

### 1g. King of Colosseum II (KoC2)

| Item | Count | Source file (exact) |
|---|---|---|
| Decoded clips | **0** | `assets/moves/ik/koc2/` = README.md (2,149 B) + `manifest.json` (3,602 B) only — listing counted live this lane |
| MVS files | **16,660 files, 8,205 distinct contents** | per prior doc (`bannon-gap-other-games.md` §9) |
| Moveset slots | 271, no move table | same |
| Raw files (Western Heart) | PR #1814 open, not merged, 81,672 files; 4 ISOs in 47×99 MB pieces each | verified live this lane (PR state open) |
| Bannon follow-up data | `assets/moves/koc2-moveset-slots.json`, `koc2-roster.json` (24,723 B), `koc2-systems.json`, `koc2-text-data.json`; `assets/moves/vpw2-koc2/move_library.json` (1,764,807 B) | per prior doc (`bannon-predecoded-inventory.md` §15) |
| Blocked | MVS bitstream uncracked (ELF MotionBase loader xref 0x1189B8, or known-plaintext — no candidate plaintext); then file 01999 (2,285-byte records) to map slots → MVS → names. Longest pole | per prior doc |
| Workspace copy | Spec notes only: `~/workspace/bannon-predecoded/koc2-000-001-spec-notes.md` (XentaxWiki format notes; "No KoC2 data or tool was downloaded here"); KoC2 claimed 2,800+ motion-captured moves per TechPlay/IGDB summary — **that is a marketing count, not an extracted count; do not use it as a clip total** | read this lane |

### 1h. Tekken (T3 / T7 / Devil Within / MADE)

| Item | Count | Source file (exact) |
|---|---|---|
| Clip JSONs in repo | **383 clips + `manifest.json` = 384 JSON files + README.md = 385 entries, 6,319,875 B** | `assets/moves/ik/tekken/` listing, `muse/web-upgrade`, counted + prefix-bucketed live this lane: T3 230 / T7 96 / T5DW 54 / MADE 3 / manifest 1 |
| Status | **PARTIAL for all 383** — IK + solo positioning; single-fighter only; receiver positioning/reaction absent; root x/z dropped in converter v1 | per prior doc (`assets/moves/ik/tekken/README.md` via plan docs) |
| Mapped to a named Bannon library move | **0** — registry moves wire Tekken clips to Tekken registry moves only (Pantera + Yukihyo) | per prior doc |
| King `.tkmvst` (separate, NOT part of the 383) | **1 file, T7_King.tkmvst, 15,773,258 B, TKM21.0, 2,787 moves**, CRC32 ok; 4/10 throw clips PASS | per MEMORY + `~/workspace/research/wh-scramble/scramble-pattern-check-report.md` (PR #1803 merged 2026-11-22 11:58am ET by mhvnsnt — verified live this lane: WH PR #1803 closed, merged True) |
| King `.tkmvst` location | **GitHub Actions artifact ONLY** (run 44858568891, artifact `king-tkmvst` 13.7 MB, sha256 `613826d7…`) — NOT in the repo on main, NOT in a release; **expires ~2027-02-19** (90-day default, no retention-days set); durable home undecided | per MEMORY / scramble report |
| Other fighters' `.tkmvst` | **0** — Bryan next (expected code `bry`, unverified), then Heihachi, Jin, Yoshimitsu | same |
| Workspace copy | **NO `.tkmvst`, NO 383 clip JSONs in `~/workspace`** — only recomps (`Tekken3Recompiled` v0.1.4 PolyForm-NC, `tkdr-recomp` MIT, `Tekken3Remake`, `tekken6-recomp`) in `~/workspace/bannon-sdks/tekken/` + docs in `~/workspace/bannon-predecoded/tekkendocs/` (5.8 MB) | checked this lane |
| Blocked | Pairing (receiver) for all 383; root x/z restore from western-heart source pack; per-fighter `.tkmvst` extraction (needs `--compression none`, durable-home step, PR-event trigger — `workflow_dispatch` returns 403) | per prior doc |

### 1i. Wrestling Empire (MDickie)

| Item | Count | Source file (exact) |
|---|---|---|
| Clip bank | **0 — none found** | per prior doc (PR #140, engine logic only) |
| Engine logic (decompiled C#) | `DFOGOCNBECG` 92,013 lines / 379 methods; `NEGAFEHECNL` 35,595 lines; `FFCEGMEAIBP` match rules; `MBLIOKEDHHB` move DB 2,240 lines; AI strikes 1000–1017 / kicks 1021–1025 | per prior doc (`docs/WE_MATCH_ENGINE.md` via plan docs) |
| PR status | **#140 open, stacked on #120, Mars reviews first** (verified live this lane) | `pull_request_read` get |
| Workspace copy | `~/workspace/bannon-predecoded/WECCL/` (3.7 MB) — Wrestling Empire Custom Content Loader source incl `Animation/` parser code (`AnimationParser.cs`, `AnimationTimeline.cs`, etc.); Steam Workshop rules, NOT a clip bank | listed this lane |
| Blocked | Unity Animator → Bannon clip JSON pipeline does not exist; inventory + build is its own lane | per prior doc |

### 1j. TNA iMPACT! (PS2)

| Item | Count | Source file (exact) |
|---|---|---|
| Decoded clips | **0** | — |
| Archive (workspace, verified) | `tna-impact-ps2.rar` **3,516,743,481 B**, SHA-256 `edc27224…`, **36 pieces** (part000–part035), 36/36 hashes OK | `~/workspace/bannon-tna-impact-ps2/` (`MANIFEST.tsv`, `PIECES.sha256`); staging 14 GB on disk |
| Extracted ISO | 3,780,509,696 B; **981 files**; `DATA/` 51 entries | `~/workspace/bannon-tna-impact-ps2/staging/teardown/tna-impact/extracted/iso/` — counted this lane |
| ANIM WADs (the animation bank, unparsed) | **5 files, 12,080,320 B total**: `BASEANIM.WAD` 7,485,760 / `SPOOLED.WAD` 3,581,648 / `BRAWANIM.WAD` 404,384 / `ACROANIM.WAD` 346,544 / `GRAPANIM.WAD` 261,984 | same dir — `ls -l` this lane. **No per-clip count exists** — WAD internals unparsed |
| `ANIMATIO.WAD` | **0 bytes** (empty placeholder) | same |
| CHARS WADs | 30 files, ~21 MB (per-character WADs, ~670–725 KB each) | same dir — counted this lane |
| PHM geometry | 14 raw PHM binaries, 10 MB (7 arena + 7 turnbuckle); vertex/index encoding NOT decoded | per prior doc |
| Bannon landing | PR #382 **open, DRAFT** (verified live this lane) — text files only; 36 binary pieces NOT in Bannon yet | `pull_request_read` get |
| Western Heart landing | PR #1818 **open** (verified live this lane) | same |
| Blocked | WAD animation parsing (no parser); PHM decode (Ghidra on `TNAPOV.ELF`); VM git push of 36 pieces | per prior doc |

### 1k. Def Jam (Vendetta / Fight for NY)

| Item | Count | Source file (exact) |
|---|---|---|
| Bannon-format clips | **0** | — |
| FFNY motion bank (from disc, per findings doc) | `MOTION/WRES_ALL.VIV`, 64 MB; animation sets **`wres001`–`wres141` (141 sets)**; move DB `MOTION/MAIN_ALL.DAT` magic `WAZA`, **676 named moves** | `assets/moves/def-jam/ANIMATION-FINDINGS.md` (fetched whole this lane, §1) |
| Bannon motion index | `assets/moves/def-jam/INDEX-motion.csv` — **759 rows: 306 `.ord` + 306 `.orl` + 143 `.mnl` + 2 `.DAT` + 1 `.XML` + 1 `.txt`** | fetched whole + counted this lane (SHA `cb2f13c5…`) |
| Bannon def-jam dir | `EAGL-FORMAT-SPEC.md` (41,542 B), `INDEX-models.csv` (367,404 B), `TEARDOWN.md`, `motion/` subdirs; `assets/moves/def-jam-waza-index.json` (85,768 B) | per prior doc |
| Workspace copy | Recomp code only, no retail game, no motion bank: `~/workspace/bannon-mods/def-jam-vendetta-recomp-main.zip` (48.9 MB, 459 entries) + extracted `def-jam-vendetta-recomp-master/` (3.2 MB); FFNY HCTP recomp v0.3.7 GPL-3.0 in `~/workspace/bannon-sdks/defjam-hctp/`; `~/workspace/bannon-predecoded/defjam_recomp/` (8.4 MB) | per prior doc + listed this lane |
| Counting rule | Grand total (B) uses the **306 `.ord` motion files** as the Def Jam motion count. The 141 sets / 676 WAZA moves are NOT added (different units, same underlying content — adding all three would triple-count) | this lane |
| Blocked | No Def Jam → Bannon clip pipeline; build needs owner's own SLUS-20639 disc | per prior doc |

### 1l. WMXIX (WWE WrestleMania XIX, GameCube)

| Item | Count | Source file (exact) |
|---|---|---|
| YANM ringmotion clips decoded (Bannon index) | **170 clips** | `assets/moves/wmxix-clip-index.json` (78,176 B) — fetched whole + parsed this lane (`_meta.source`: "170 YANM ringmotion clips decoded in teardown/wmxix/animations/"; `clips` list length 170) |
| Other Bannon indexes | `wmxix-wprm-decode.json` (430,220 B), `wmxix-atr-events.json` (242,384 B), `wmxix-mpc-index.json`, `wmxix-specials-99.json`, `wmxix-samples/` (7 JSONs, 1,017,770 B) | per prior doc |
| Western Heart source | **1,905 clips** claimed in western-heart (NOT re-verified here — do not use as the Bannon count); WH PR #1817 **open** (verified live this lane); 1,495 extracted disc files in that PR | per prior doc + PR state check |
| Retarget build | **Does not exist** — YANM → ycg FK → Bannon Mixamo rig → Bannon clip JSON owed | per prior doc |
| Wired / live | 0 / 0 — reference-only in Bannon | per prior doc |

### 1m. Other games (survey: `bannon-other-wrestling-games-survey.md`)

| Game / source | Clip count | Status / source file (exact) |
|---|---|---|
| Urban Reign (PS2) | **1,151 clips (484 named + 667 unnamed), 31 per-fighter banks** | `assets/moves/urban-reign-named-moves.json` — fetched whole this lane (`_counts: total 1151, named 484, unnamed 667, fighters 31`); recomp v1.4.1 GPL-3.0 in `~/workspace/bannon-sdks/tekken/urban-reign-recomp/` (30 MB) |
| MDickie / Fire Pro (moves vocabulary) | **191 anim sequences** in source catalog; `mdickie_moves.json` carries **75 moves** | `assets/moves/mdickie_moves.json` — fetched whole this lane (`_source: moves_catalog.json (191 anim sequences)`; `moves` list length 75). Grand total (B) uses 191 sequences |
| Fire Pro Wrestling (game) | **No clip count found** — specs + CPU logic only; no Fire Pro decomp found | per prior doc |
| 2K14 / 2K16 / HCTP / SvR / SmackDown 2 | **No clip counts** — recomps/specs only, no clip banks in hand | per prior doc |
| Street Fighter EX2 Plus, Soulcalibur II, Dead or Alive 4, Virtua Fighter 5, Tekken Tag Tournament 2, Toukon Retsuden, Fire Pro (GBA), Giant Gram 2000, Tekken 6 | **No clip counts — inventory owed** (12 arcade games with no Bannon pipeline) | `bannon-universal-animations-plan.md` §2a / survey §16 |
| Indie / unreleased (Casual Pro Wrestling $14.99, Neckbreaker, Ultra Violence, Ultra Pro Wrestling, The Wrestling Code, AEW Fight Forever, RetroMania, Action Arcade Wrestling, WrestleQuest, Backyard Wrestling 1/2) | **No clip counts, no builds in hand** — design study only (UPW assets off-limits: provenance contested) | survey §§12–14 |
| Bannon Arcade (30 games) | ROMs played in emulator, not Bannon clips — animations are native to the ROMs | `arcade/games.json` per prior doc |

## 2. Grand totals

| Total | Clips / records | Composition |
|---|---|---|
| **A — six counted clip banks** | **19,655** | 2K26 parsed rows 11,372 + mod packs 137 + 2K19 973 + VPW2 6,291 + No Mercy 499 + Tekken 383 |
| **B — all-source motion records** | **21,473** | A + Def Jam 306 `.ord` + Urban Reign 1,151 + WMXIX 170 + MDickie 191 sequences |
| Decoded (AnimIT-full, 2K26 only) | 169 | 97 landed + 72 decoded-but-unlanded |
| Decoded/parsed (coverage sense, 2K26) | 5,277 | of 11,372 rows |
| Landed (2K26 AnimIT JSONs) | 97 | of 99 dir entries (2 are manifest/report JSONs) |
| Baked (PR #352, merged) | 150 | 97 full + 48 segments + 5 windows |
| Live in a match | **1** | chop 4662 only |
| Not decoded / not extracted / not converted (headline gaps) | 2K26: 5,890 bank-not-extracted + 6,100 non-convertible (of 11,372); mods 137 undecoded; VPW2 6,291 unconverted; Tekken 383 PARTIAL (no receiver); KoC2 0/16,660 MVS; TNA WADs unparsed; 2K19 YANM keyframes pending | — |

- Do NOT add: King `.tkmvst` 2,787 (moves, not clips); 2K26 full-bank
  estimate 73,986–84,138 (estimate, not count); 28 port-pack `.clips` banks
  (banks, not clips); KoC2 2,800+ "motion-captured moves" (marketing count);
  Def Jam 141 sets / 676 WAZA moves (same content as the 306 `.ord`, counted once).

## 3. Conflicts — every one found, and which number is current

| # | Conflict | Resolution (current) |
|---|---|---|
| C1 | **4,829 vs 11,372 (2K26 total).** Old docs: "932 verified moves, 4,829 clip records in 26 banks, 4,779 not yet decoded" (`selection-all-verified.json`). New census: 11,372 clip-map rows. | **11,372 is current.** The 4,829 file (`selection-all-verified.json`) **does not exist in the repo**: absent from `tools/2k26-clips-animit/` (8 entries, listed live this lane — no such file) and GitHub code search returns only 2 doc mentions (`HANDOFF.md`, `docs/HANDOFF_CURRENT_WORK.md`), no file hit. 4,829 was the 26-MotionArea-bank selection; 11,372 is the full clip-map census (MotionArea 8,312 + CaeAdvanced 707 + reversals 2,353). Do not quote 4,829/4,779 as current. |
| C2 | **97 vs 99 landed clips.** Docs say 97 landed; dir lists 99 entries. | **Both true, different units: 97 real clips + 2 non-clip JSONs** (`clips-manifest.json`, `decode-report.json`) = 99 entries, 71,130,093 B. Verified live this lane on both `muse/web-upgrade` and `main`. The predecoded inventory's "99 files / 67.8 MiB, not 97" is the entry count, not a 99-clip count. |
| C3 | **11,343 vs 11,372 parsed clip records.** `linkage-index.json`: `clip_records_parsed` 11,343. `animit-coverage.json`: clip-map rows 11,372. | **29-record gap, unresolved.** Both files fetched whole + parsed live this lane. Likely scope difference (linkage counts parsed files; coverage counts map rows incl. reversals/Cae). Quote each with its file; do not silently pick one. |
| C4 | **932 vs 838 verified moves.** `linkage-index.json`: `verified_moves` 932. `animit-coverage.json` `move_map.by_clip_status.verified`: 838. | **Unresolved.** Both fetched live this lane. 932 is the long-quoted selection figure; 838 is the coverage file's move-map count. Different definitions/scopes suspected (motion vs move). Quote with file. |
| C5 | **169 decoded vs 5,277 decoded (2K26).** PR #231/docs: 169 decoded. Coverage file: decoded 5,277. | **Both true, different definitions.** 169 = AnimIT-full decodes to per-clip JSON. 5,277 = parsed clip records in hand (`in_hand`/`decoded` in coverage file). Never quote "5,277 decoded" without "parsed records, not landed JSONs" — landed is 97 either way. |
| C6 | **VPW2 wrestlers 98 vs 101 JSONs.** Docs: 98 wrestlers. Repo dir: 101 JSONs. | **Reconciled: 98 wrestler JSONs + 3 index JSONs** (`moveset_sources_vpw2.json`, `vpw2_roster.json`, `vpw2_slot_map.json`) + README = 102 entries. Verified live this lane. |
| C7 | **Tekken 383 vs 384/385.** Docs: 383 clips. Repo dir: 385 entries. | **Reconciled: 383 clip JSONs + `manifest.json` + README.md = 385 entries.** Prefix buckets live this lane: T3 230 + T7 96 + T5DW 54 + MADE 3 = 383. |
| C8 | **PR #128 open vs merged; PR #352 open vs merged.** Plan docs (written at `eb352e4`) list both open. | **Both merged now** (verified live this lane via `pull_request_read`: #128 closed/merged True; #352 closed/merged True). VPW2 data is on `main` (102 entries, same bytes). The "open" labels are stale. |
| C9 | **2K19: 973 clips vs 1,000 motions.** Docs: 973 Bannon-format clips. Manifest: 1,000 motions (873 non-empty). | **Different artifacts, both kept.** 973 = pose-key JSON bank in `assets/moves/clips/` (not re-counted — listing too large). 1,000 = YANM motion manifest entries, keyframes NOT decoded. Do not add them (overlap unknown). |
| C10 | **WMXIX: 1,905 clips vs 170 clips.** Survey/universal plan: 1,905 clips in western-heart. Bannon index: 170. | **170 is the Bannon count** (`wmxix-clip-index.json`, parsed live). 1,905 is a western-heart source count, not re-verified here; it is not the Bannon clip count. |
| C11 | **Def Jam zip 49 MB vs 51 MB / 459 files.** Two workspace docs differ. | **Both carried, unresolved.** Zip on disk is 48.9 MB (`def-jam-vendetta-recomp-main.zip`, 459 entries per zip listing in predecoded inventory). Not a clip count — no action. |
| C12 | **KoC2 PR #1814 commits 89 vs 103; files 81,672.** PR body says 89 commits. | **103 per live head check in prior doc; 81,672 files.** PR body count is stale. PR is open (verified live this lane). |
| C13 | **2K26 "8,321 mapped, 1,952 convertible" (PR #352 scope note) vs coverage file.** PR #352 body: "real bank is 8,321 mapped, 1,952 convertible from files in hand, 169 decoded, 97 landed." | **Superseded by the coverage file.** 8,321 is the *library move* count, not a clip count (coverage file says so explicitly); 1,952 is moves with a VPW2/KoC2 preview equivalent. The clip census is 11,372 rows / 5,263 convertible / 5,277 parsed. |

## 4. What is in `~/workspace` vs repo-only (location map)

| Source | In `~/workspace` (counted this lane) | Repo-only (verified live this lane) |
|---|---|---|
| 2K26 bank + manifests + landed clips | NOTHING — no manifest, no bank, no clip JSON | `assets/moves/2k26/` (15 entries, 22,709,923 B) + `clips-animit/` (99 entries) |
| Mod packs | Dexter + Golden zips + registry + staging (137 clips) | Nothing (not in repo) |
| Port packs (`.clips` banks) | 28 bank files inside 4 zips | Nothing |
| 2K19 | NOTHING | 973-clip bank + 1,000-motion manifest + 865 MB packs |
| VPW2 | Decomp table + recomps only (no clips) | `assets/moves/vpw2/` (102 entries, merged) |
| No Mercy | NOTHING (recomps in `bannon-sdks/aki/`) | `assets/moves/no-mercy/clips/` (499 JSONs) |
| KoC2 | Spec notes only | `assets/moves/ik/koc2/` (2 files) + WH PR #1814 raw files |
| Tekken | Recomps + docs only (no clips, no `.tkmvst`) | `assets/moves/ik/tekken/` (385 entries); King `.tkmvst` = Actions artifact only |
| Wrestling Empire | WECCL source (no clips) | Decompiled C# (PR #140 open) |
| TNA | Full archive + extracted ISO + ANIM/CHARS WADs (14 GB staging) | PR #382 DRAFT, text only |
| Def Jam | Recomp zips/code only (no game, no motion bank) | `assets/moves/def-jam/` indexes + findings |
| WMXIX | Static recomp + docs | `wmxix-clip-index.json` (170 clips) + other indexes |
| Urban Reign / MDickie | Recomp (Urban Reign 30 MB) | Named-moves JSON (1,151) / mdickie JSON (75 moves, 191 sequences) |

## 5. Blockers (inventory view — what stops each count from growing)

- 2K26: 5,890 rows need VM bank pull (disk-gated); 6,100 non-convertible
  (facial/camera/unknown-skeleton); AnimIT decode run on VM (`pull-animit-*.sh`).
- Mods: decode batch staged (24 clips) but decoder is repo/VM-only.
- 2K19: PAC unpacker missing; YANM keyframe decode pending (manifest is
  structure-only).
- VPW2: NPY → Bannon conversion + retarget (merge gate now passed).
- Tekken: receiver pairing for all 383; per-fighter `.tkmvst` extraction;
  King artifact expires ~2027-02-19 — durable home undecided.
- KoC2: MVS bitstream crack (longest pole).
- TNA: WAD animation parser + PHM decode; PR #382 pieces need VM git push.
- Def Jam / WE / Fire Pro: no → Bannon clip pipeline exists.
- Arcade 12: inventory owed before any count (SF EX2 Plus, Soulcalibur II,
  DOA4, VF5, TTT2, Toukon, SmackDown 2, Fire Pro GBA, Giant Gram, Tekken 6,
  TNA animation, +1 — see survey).

## 6. Sources

- Workspace, counted/read this lane: `bannon-all-animations-clips-sources.md`,
  `bannon-all-animations-clips-sources/MOD_MOVES_REGISTRY.json`,
  `bannon-all-animations-clips-sources/staging/`,
  `bannon-mods/dexter-move-pack.zip`, `bannon-mods/golden-modders-move-weapon-pack.zip`,
  `bannon-mods/EnzoAndCassPorts.zip`, `bannon-mods/EliasPorts.zip`,
  `bannon-mods/FinnBalorEntrancePort.zip`, `bannon-mods/too-cool-victory.zip`,
  `bannon-tna-impact-ps2/` (+ `staging/teardown/tna-impact/extracted/iso/DATA/`),
  `bannon-tna-impact-ps2.md`, `bannon-sdks/aki/vpw2-decomp/asm/data_000/editmoveid.s`,
  `bannon-predecoded/koc2-000-001-spec-notes.md`,
  `bannon-predecoded/WECCL/`, `bannon-predecoded/tekkendocs/`,
  `research/wh-scramble/scramble-pattern-check-report.md`,
  `bannon-other-wrestling-games-survey.md`, `bannon-gap-other-games.md`.
- Prior docs quoted (not re-audited unless noted): `bannon-animations-plan.md`,
  `bannon-universal-animations-plan.md`, `bannon-diving-finishers-clips.md`,
  `bannon-fill-gaps/decode-gaps.md`, `bannon-predecoded-inventory.md`,
  `bannon-predecoded-everything.md`.
- Repo, verified live this lane (GitHub connector, account `mhvnsnt`,
  `muse/web-upgrade` unless noted): `assets/moves/2k26/animit-coverage.json`
  (SHA `5d892c3f…`), `assets/moves/2k26/linkage-index.json` (SHA `7e957daf…`),
  `assets/moves/2k26/k26-clip-roles.json` (97 clips),
  `assets/moves/2k26/clips-animit/` (99 entries, 71,130,093 B; same on `main`),
  `assets/moves/2k26/` (15 entries, 22,709,923 B),
  `assets/moves/vpw2/` (102 entries, 20,852,218 B; same on `main`),
  `assets/moves/ik/tekken/` (385 entries, 6,319,875 B),
  `assets/moves/ik/koc2/` (2 entries),
  `assets/moves/no-mercy/clips/` (499 entries, 12,081,265 B),
  `assets/moves/2k19/motion-manifest.json` (1,000 motions),
  `assets/moves/def-jam/INDEX-motion.csv` (759 rows),
  `assets/moves/def-jam/ANIMATION-FINDINGS.md` (141 sets, 676 WAZA moves),
  `assets/moves/wmxix-clip-index.json` (170 clips),
  `assets/moves/mdickie_moves.json` (75 moves, 191 sequences),
  `assets/moves/urban-reign-named-moves.json` (1,151),
  `tools/2k26-clips-animit/` (8 entries — no `selection-all-verified.json`),
  PRs: Bannon #128 merged, #352 merged, #140 open, #382 open (DRAFT);
  western-heart #1803 merged, #1814/#1817/#1818 open.
  Code search `selection-all-verified`: 2 hits, both doc mentions, no file.
