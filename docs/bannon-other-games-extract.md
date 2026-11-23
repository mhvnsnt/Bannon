# Bannon — other-games extraction record (Lane 3)

- Date: 2026-11-22 (evening ET, lane run 2026-11-23 ~00:49–01:00 UTC).
- Scope: Tekken, TNA iMPACT! PS2, Def Jam, WWE 2K19, Wrestling Empire / MDickie, Casual Pro Wrestling (+ VPW2 / KoC2 / WMXIX context where they touch this lane).
- Method: read-only verification on disk in `~/workspace` + live GitHub checks (anonymous REST for public western-heart; the connected GitHub MCP for private Bannon). Nothing bought, no paywall bypassed, no downloads of game files, no repo writes, no PRs.
- Two prior-record corrections in this lane (see §§2, 4): TNA PHM is DECODED (was "blocked"), and the 2K19 PAC unpacker EXISTS in Bannon (was "missing"). Both were re-verified from primary sources this lane, not carried on trust.
- Scratch kept for audit: `~/workspace/bannon-other-games-extract-scratch/` (King artifact metadata JSON, the 401 body, Bannon PR lists, and the fetched `tools/yobj2glb/*.py` copies used for the compile/run test).

## 0. Scoreboard

| Game | Extracted / decoded in hand | Verified how (this lane) | Still blocked — exact blocker |
|---|---|---|---|
| Tekken 7 — King | 0 files on disk; 1 `.tkmvst` (2,787 moves) exists ONLY as a GitHub Actions artifact | Artifact metadata fetched live anon: id 14688676730, 14,386,774 B, sha256 `613826d7…`, expires 2027-02-19, expired=false | **GitHub auth.** Zip download returns HTTP 401 `{"message":"Requires authentication"}` (reproduced twice: curl anon + `gh` — "You are not logged into any GitHub hosts"). No `GH_TOKEN`, no authed `gh`. Needs an authed download (`gh api …/actions/artifacts/14688676730/zip` or the Actions run page) before 2027-02-19, then a durable home. |
| Tekken 7 — other fighters | 0 `.tkmvst` | No `.tkmvst` file found anywhere under `~/workspace` | Per-fighter extraction; each fighter needs its own run. Order: Bryan (code `bry`, unverified), Heihachi, Jin, Yoshimitsu. |
| Tekken 3 / 5 Devil Within | T3 divmot decode solved; DW keyframe curves decoded (220 clips, 214 decoded, 6 missing — carried) | TekkenDocs frame data re-counted on disk: 43 CSVs, 23,739 lines | 383 Bannon clips all PARTIAL (single-fighter, no receiver, root x/z dropped). DW: 152 pack moves `verified: false` — watched-render verification owed, not a re-decode. |
| TNA iMPACT! PS2 | Archive + ring BOTH decoded. Ring GLB in hand. | Re-run this lane: 36/36 piece SHAs OK; reassembled RAR SHA matches MANIFEST; ISO file count re-counted 981; GLB re-parsed from bytes (see §2) | Ring: 6 other venues not decoded; mat-height + rope-height owner calls; TNA branding rebrand; PR #382 still DRAFT, 36 pieces not in Bannon (VM git push). No animation pipeline from TNA. |
| Def Jam Vendetta | Face Club arena decoded: 7,719 tris, 6,563 textured (85.0%) | GLB re-parsed from bytes this lane; zip SHA re-verified (see §3) | Recomp build needs owner's own SLUS-20639 disc + build machine. GLBs not wired into Bannon (creator/collision/camera/deploy tree). No Def Jam clip bank exists. |
| WWE 2K19 | 973 clips banked in Bannon format (carried); **PAC unpacker EXISTS** in Bannon | Fetched `tools/yobj2glb/pac_unpack.py` via GitHub connector, `py_compile` OK, `--help` runs; format doc cites verification vs real PACs (see §4) | **No .pac file in hand in this workspace** — the 285 MB packs (34 motion + 445 entrance PACs) are secured on the `wrestling-game` release, not staged here, so no end-to-end unpack run was possible. Oodle Kraken needs libooz built or the `ooz` CLI (else OODL chunks are skipped). |
| Wrestling Empire | Engine logic decompiled (92,013 + 35,595 lines); WECCL 133 files in hand; 0 clips | `search_code` live in Bannon + on-disk file count (see §5) | No clip bank exists; no game copy ($19.99, not bought — owner purchase decision); Unity Animator → Bannon clip pipeline not built. PR #140 open, stacked on #120. |
| Casual Pro Wrestling | NOTHING in hand — study dir empty | Empty dir verified on disk (see §6) | $14.99 Steam, no legitimate free copy, not bought. Design laws only. |
| VPW2 (context) | 15 Bannon clips converted; 6,291-clip NPY bank in western-heart | 15/15 re-verified this lane: 523 frames, all finite, dur = frames/60 (see §7) | 1,086 of the 1,101 used clips still unconverted (batch run owed); landing PR + #130 seam + #147 viewer proof owed. |
| KoC2 / WMXIX (context) | KoC2: 0 decoded. WMXIX: 1,495 files in WH PR #1817 | WH PR states checked live anon (see §7) | KoC2 MVS bitstream uncracked (longest pole). WMXIX retarget build does not exist. |

## 1. Tekken (T7 / T5 Devil Within / T3)

### 1a. King `.tkmvst` — artifact rescue still owed, auth blocker reproduced

- Artifact metadata fetched live (anonymous REST, public repo — metadata is public):
  `id 14688676730`, name `king-tkmvst`, `size_in_bytes 14386774`, `digest sha256:613826d7530a513398704a68aa1922f935e221575c908ac5a328f2ada63cc8b3`,
  `created_at 2026-11-21T02:57:11Z`, `expires_at 2027-02-19T02:56:50Z`, `expired: false`,
  run `44858568891`, head branch `lane-c/t7-extract-king`, head SHA `32a5fd61…`.
- Zip download attempted twice this lane, both failed the same way:
  - `curl -L https://api.github.com/repos/mhvnsnt/western-heart/actions/artifacts/14688676730/zip` → **HTTP 401, 120 B body `{"message": "Requires authentication", …}`**.
  - `gh api repos/mhvnsnt/western-heart/actions/artifacts/14688676730/zip` → `gh` CLI: **"You are not logged into any GitHub hosts. To log in, run: gh auth login"** / "populate the `GH_TOKEN` environment variable".
- The GitHub MCP connector (connected, OAuth OK) has **no artifact-download tool** in its catalog (tools list checked: `get_file_contents`, `search_code`, `list_pull_requests`, etc. — no artifacts operation). So the connector cannot rescue the file either.
- **Exact blocker, plain words:** nobody with GitHub authentication has downloaded the file. It takes one authed download — `gh auth login` then `gh api …/artifacts/14688676730/zip`, or the Actions run page in a browser while signed in — and it must happen before **2027-02-19**, when the artifact expires. After that the only fighter extraction that exists is gone and King must be re-extracted.
- No `.tkmvst` file exists anywhere under `~/workspace` (searched by name). The prior lane's file facts are carried, not re-verified (file not in hand): `T7_King.tkmvst` 15,773,258 B, header TKM21.0, 2,787 moves matching `graph.json`, CRC32 ok, 4/10 throw clips PASS. WH PR #1803 (extraction workflow) verified live this lane: **closed, merged: true**.
- Next step after download: re-extract with `--compression none` (WH workflow generalisation: fighter code as input, LZ4 re-wrap step, PR-event trigger — `workflow_dispatch` returns 403). Then Bryan, Heihachi, Jin, Yoshimitsu, then the rest (16 extractions cover every T7 group except the unified index, which needs all 38 fighters).

### 1b. Correction — the LZ4 refusal is narrower than the old line says

- The old line: "`tkmvst_to_wh.py` refuses [the LZ4] file". That converter (`tkmvst_to_wh.py`) was **not found anywhere in `~/workspace`** — it presumably lives in western-heart, not here, so the refusal could not be re-tested.
- What IS in hand here: `~/workspace/bannon-sdks-free/tekken/Tekken-Tag-2-Ultimate-Edition/tools/characters/ttt2char/tekken7/tkmvst.py` (read in full this lane). Its `decompress()` **handles compression method 1 (LZ4)** via `decompress_block(d[start:], size)` and method 2 (LZMA); it only raises for an unknown method. So once the King file is in hand, this reader can already consume the LZ4 file — the `--compression none` re-extract is needed for the WH converter, not for every reader. Do not present "LZ4 unreadable" as a blanket fact.
- Bannon repo Tekken clips: **383 JSONs (230 T3 + 96 T7 + 54 DW + 3 MADE), PARTIAL for all 383** — carried from prior lanes, NOT re-counted this lane (no clip JSONs exist in this workspace). Limits carried: single-fighter only, no receiver, root x/z dropped in converter v1. No clip is mapped to a named Bannon library move.
- TekkenDocs frame data re-counted on disk this lane: `~/workspace/bannon-predecoded/tekkendocs/data/wavuConvertedCsv/` — **43 CSVs (one per fighter, in per-fighter subdirs), 23,739 lines total** — matches the prior count exactly. Frame data / timing only, no animation data.
- Devil Within: keyframe curves decoded (220 clips, 214 decoded, 6 missing — carried); 152 pack moves still `verified: false` in `dw.json` — watched-render verification owed, no re-decode. Tekken 3: divmot decode solved (carried).
- Scramble context (carried): the 102 do NOT follow one pattern (M1–M9); 102 = 94 T7 + 6 DW + 2 wrestling banks. Full detail in `~/workspace/research/wh-scramble/scramble-pattern-check-report.md`.

## 2. TNA iMPACT! PS2 — PHM DECODED (correction of the old "blocked" status)

The old status ("PHM vertex/index encoding NOT decoded", "no `tna_sixsided_ring.glb` was produced") is **superseded**. A later lane decoded it; this lane re-verified the artifacts from bytes.

### 2a. Archive — re-verified this lane

- Staging: `~/workspace/bannon-tna-impact-ps2/staging/teardown/tna-impact/` (3.3 GB pieces + 3.3 GB reassembled RAR + 3.6 GB ISO; tree total 14 GB).
- Pieces: **36/36 SHA-256 OK** — re-run this lane (`sha256sum -c` from the staging root; an earlier run from inside the teardown dir failed only on relative paths, not on hashes).
- Reassembled RAR: `tna-impact-ps2.rar` 3,516,743,481 B, SHA-256 **`edc27224e45e168969125c5644bfb42ef5b445cdc1294423a02644304dcdd9b7`** — matches MANIFEST exactly.
- ISO: `TNA impact - Total Nonstop Action Wrestling.iso`, 3,780,509,696 B; extracted ISO file count re-counted this lane: **981 files**. ELFs: `SLES_551.50` (3,570,576 B), `TNAPOV.ELF` (2,155,184 B). 7 level WADs: ARMORY1, ENGLAND1, FREEDOM1, JAPAN1, MEXICO1, ORLANDO1, VEGAS1.
- WAD format fully reverse-engineered (`tools/wad_parse.py`); TIM textures decoded (`tools/tim_decode.py`); TIM PNGs re-counted this lane: **168 PNGs** (prior record said 160).

### 2b. Ring geometry — decoded from the ORLANDO venue, GLB re-parsed this lane

- Source: `DATA/LEVELS/ORLANDO1.WAD` (2,469,056 B). Level PHM `phm/ORLANDO1_ORLANDO.phm` 1,507,464 B; turnbuckle PHM `phm/ORLANDO1_EG_TURN.phm` 15,192 B. 14 raw PHMs on disk (7 venues × level + turnbuckle).
- Decode (per `bannon-rings-6-8/TNA_PHM_DECODED.md`, re-verified against the GLB bytes): PHM is raw **PS2 VIF packet streams** for VU1 (not GIF; the earlier `0x200020` fixup theory was wrong — that routine belongs to PHA animation data). Packet template: UNPACK V3-32 positions (float XYZ, already world-space), UVs, V4-16 normals (÷4096), V4-16 vertex colours, ending `MSCAL 0x10`. **ORLANDO: 6,678 packets, 28,413 verts, 850 chains.** Topology is triangle strips (N values 4, 5, 7, 8, 10, 11 — not divisible by 3); winding check **469 packets agree with file normals, 0 disagree**. The VU program at MSCAL `0x10` has NOT been disassembled — strip topology rests on that empirical evidence.
- Output GLB re-parsed from bytes this lane (accessor-based count, not the doc's claim):
  `glb/tna_sixsided_ring.glb` — **1,066,044 B, 17 meshes, 1,482 tris, 2,424 verts, 17 images, 17 materials** — matches the doc exactly (1,194 PHM tris + 288 rope tris). Ring packet selection: 471 packets / 2,136 verts (MAT 8, BAND 68, SKIRT 29, POSTS 24, STRAPS 12, PADS 324, CAPS 6).
- Geometry (uniform scale ×0.5231): regular hexagon, corner-to-corner **5.486 m (18.0 ft)**, flat-to-flat 4.752 m, mat top **0.692 m**, post tops 1.430 m (0.738 m above mat), turnbuckle pad bands at 0.925 / 1.155 / 1.386 m. Ropes are procedural in-game (ELF strings `SetRopeCapsuleTop/Bottom/Radius`; `DATA/EO_ROPES.WAD` is 0 bytes) — the GLB builds them as 8-sided hexagonal prisms at the pad-band heights. Renders: `work/renders/tna_ring_aerial.png`, `tna_ring_side.png` (textured, software rasterizer).
- A second GLB exists: `glb/tna_sixsided_ring_lucha.glb` (1,117,360 B, 19 meshes, 1,490 tris) — re-parsed this lane; a reskin/variant, not the raw decode. The old procedural placeholder `sixsided_impact.glb` (138,616 B) was NOT overwritten.

### 2c. Still open on TNA (do not present the ring as finished)

- **Only ORLANDO decoded.** The other 6 venue WADs each have their own level + turnbuckle PHM; cross-venue decode not attempted (EG_TURN vs EE_TURN differ in only 22 of 15,192 bytes, so one decode likely serves all turnbuckles, but that is unproven for level geometry).
- **Owner calls (flagged in the decode doc, unresolved):** (1) mat height 0.692 m (uniform ×0.5231 from the 5.486 m hex bbox) vs the task's 1.067 m — uniform-from-height would make the ring 8.45 m / 27.7 ft corner-to-corner; (2) rope heights at the pad bands (0.233/0.463/0.694 m above mat) vs 20/38/56 in (0.508/0.965/1.422 m above mat — would float above the decoded posts); (3) branding — all TNA/IMPACT branding must be rebranded to Bannon canon before shipping; the GLB currently carries the real TNA textures.
- **Unresolved in the decode:** EG_TURN placement/orientation in the level not established (not instanced in the GLB); IDX65 post-top-cap material is a documented fallback (nearest post's material); TIM fine-detail speckle caveat (large surfaces verified smooth/correct); vertex colours skipped; VU program not disassembled.
- **Landing:** Bannon PR #382 verified live this lane — **still DRAFT, open**: "VM sweep: TNA Impact PS2 (3.5GB rar, split) — DRAFT, pieces pending VM git push". The 36 binary pieces are NOT in Bannon yet (text files only). Needs a git-auth machine (VM) batched push; do not delete the Western Heart source until #382 is merged AND verified on origin. WH PR #1818 verified live this lane: **open, merged: false, mergeable_state: unstable** (was "blocked" — now "unstable", i.e. checks not clean).
- **No TNA animation pipeline exists.** The TNA 360 recomp is a separate item: `~/workspace/bannon-predecoded/TNA-IMPACT-Recomp/` — **83 files, 8.0 MB** re-counted this lane (ReXGlue 0.10.0, v0.1.0, Oct 2026) — code only, needs the owner's own 360 copy; do not confuse with the PS2 PHM lane.

## 3. Def Jam — Face Club decode done (85.0%), wiring + build blocked

### 3a. Face Club arena — re-parsed from bytes this lane

- `bannon-rings-6-8/glb/faceclub_arena.glb` — **2,318,572 B, 36 meshes, 7,719 tris, 33 images, 35 materials**. Textured-tris recount from the GLB primitives this lane: **6,563 / 7,719 tris textured = 85.0%** — matches the prior claim exactly. 32 GS textures decoded by `work/gs/gs_decode.py` (310 GIF uploads replayed) into `work/gs/textures/` (32 files re-counted). Remaining 1,156 tris untextured by design: 556 shadow-floor (real black shadow, no texture exists) + 600 `floor_plane` translucent tint. Nothing with an available real texture is left untextured.
- `faceclub_ring.glb` — 591,072 B, 8 meshes, **1,224 tris**, 3,672 verts — re-parsed this lane. HAND-BUILT from real parameters, NOT real geometry (in Def Jam the ring is procedural code: `arena.json` + `vendetta_ring.cpp` `buildRing`). Parameters: 6 sides, rope distance 35, mat height 10.5, rope heights 24.1 / 19.3 / 14.5, apron inner 34 / line 38.5 / outer 43, ring side 41, outside wall 77 (game units, decimetres); ring side 4.041 m, corner-to-corner 8.083 m, mat 105 cm, ropes 136 / 88 / 40 cm above mat.
- Shinobi Island / Level 99 reskin — `shinobi_island_arena.glb` 2,853,124 B (36 meshes, 7,719 tris, 33 images) + `shinobi_island_ring.glb` 1,668,060 B (8 meshes, 1,224 tris) — re-parsed this lane; geometry/UVs/tri counts unchanged, textures + materials + branding only. Owner go-ahead 2026-11-22 17:02 ET: reskin ALL Def Jam stuff to Level 99, whole stadium fully textured, no grey anywhere. The stale 2-texture build (`faceclub_arena.textured.glb`, 384/7,719 = 5.0%) is superseded — do not show as current.
- Key textures: `@22BE.png` 512×512 (hexagonal mat logo, reads "Def Jam SOUTH" in the original — must be replaced by the Shinobi 99 mat logo before shipping), `@23F7.png` 768×768 (floor/shadow tile). Stored UVs read the logo upright — do NOT flip either axis.

### 3b. Recomps / code in hand (re-counted this lane)

- Def Jam Vendetta recomp v0.7.3, GPL-3.0 (`jcsix694/def-jam-vendetta-recomp`): `~/workspace/bannon-mods/def-jam-vendetta-recomp-main.zip` — **51,267,037 B (49 MB), SHA-256 `7bbf8ad2467d008e32fc9a730951a5dda2a6d8e2333fe7f8ea29ad4f9eae616c`** — re-verified this lane, matches the prior SHA exactly. Code/tools only, no game files. Six-sided Face Club is a recomp addition (original game's Face Club is four-sided).
- Def Jam: Fight for NY recomp, comoria08 v1.2.0, MIT: `~/workspace/bannon-predecoded/defjam_recomp/` — **69 files, 8.4 MB** re-counted. Static recomp of the Xbox USA version; European version refused by the installer.
- HCTP recomp v0.3.7, GPL-3.0: `~/workspace/bannon-sdks/defjam-hctp/hctp-recomp/` — 6.2 MB, HEAD `8069c4a9` (carried). Note: this is the FFNY HCTP *mod*, not the Yuke's HCTP game.
- Vendetta decomp (`Cwf1997/defjamvendetta`): in `~/workspace/bannon-sdks-free/defjam-hctp/` — licence UNVERIFIED; read before using its code, do not copy into Bannon.
- Def Jam data in Bannon (carried): `assets/moves/def-jam/` — format spec + indexes + `def-jam-waza-index.json`. **No Def Jam clip bank exists; no Def Jam clip plays in a live Bannon match.**
- GPL note (carried): if Bannon distributes code derived from the Vendetta/HCTP recomps, that code must be published under GPL-3.0 too — keep it in a clearly-marked file with the licence notice.

### 3c. Still blocked

- **Build + in-game verification:** needs the owner's own SLUS-20639 disc (Vendetta), the owner's own Xbox USA disc image (FFNY), SLUS-20787 disc (HCTP) + a build machine. No game copy in hand; none will be fetched.
- **Wiring:** PR #391 vs #389 is RESOLVED — verified live this lane: **#391 MERGED (merged: true)**, **#389 closed unmerged**. But the 7 ring GLBs (~1.2 MB) still need pushing via a git-auth machine, deploy-tree registration (`tools/hosting/build_deploy_tree.py` WHOLE_DIRS + `scripts/bundle_apk_assets.cjs`), creator shape picker + collision + camera wiring. Not in the creator, not in collision, not in camera (carried — not re-verified live in-engine this lane).
- **Grapple-timing study vs BANNON_K26:** needs the built recomp running — blocked behind the build above.

## 4. WWE 2K19 — PAC unpacker EXISTS (correction); packs not staged here

### 4a. The correction — verified live this lane

- The old line ("PAC unpacker `tools/wwe/pac_unpack.py` is missing from every mhvnsnt repo") is **stale/wrong on two counts**: the path `tools/wwe/` does not exist on Bannon main (verified: `get_file_contents` → "file does not exist"), and the unpacker DOES exist at a different path.
- Live in Bannon on main (fetched via the GitHub connector this lane, ref `fae70b2f`):
  `tools/yobj2glb/pac_unpack.py` — **21,821 B, SHA `64b32af1c0c3d4cdaf28a29c2c87aaa03d6b9581`** — re-port of the Yukes container formats as publicly documented by the WrestleMINUS project (MIT, `github.com/pozzum/WrestleMINUS`); original Python, no WrestleMINUS code copied. Supported containers: HSPC (2K17+), EPK8 (2K15/16), EPAC (older), SHDC, PACH, DUMY, TextureLibrary, YANMPack. Compression: ZLIB (stdlib), BPE (`yuke_bpe.py`, pure Python), OODL / Oodle Kraken (`oodle_krk.py`; falls back to the `ooz` CLI if the library is not built).
- Siblings in the same directory (listed live): `PAC-FORMAT.md` (5,836 B), `YOBJ-YANM.md` (16,230 B), `yuke_bpe.py` (4,983 B), `oodle_krk.py` (2,982 B), `yanm.py` (6,847 B), `yanm_decode.py` (9,467 B), `yanm_to_gltf.py`, `yobj.py`, `yobj_to_gltf.py`, `catalog_yanm.py` (1,454 B), plus jboy merge/verify tooling.
- Execution test this lane (fetched copies in `bannon-other-games-extract-scratch/`): `python3 -m py_compile pac_unpack.py yuke_bpe.py oodle_krk.py yanm.py yanm_decode.py catalog_yanm.py` → **OK**; `pac_unpack.py --help` → runs (usage: `pac_unpack.py <pac-file-or-dir>... --out <dir> [--list] [--manifest]`); `yanm_decode.py --help` → runs. `PAC-FORMAT.md` states the formats were **verified against real 2K19 PACs (the 66-PAC moves pack and the 920-PAC entrance pack)** — including the SHDC count-field and ZLIB-footer findings.
- A second copy exists at `docs/lane-records/joemashups-wireup/tools/jboy/pac_unpack.py` (found via `search_code`); the canonical one is `tools/yobj2glb/`. The Nov 19 pac-toolchain lane's `.pyc` runner (`docs/lane-records/joemashups-wireup/run_pac_unpack.py`) references a local `~/workspace/pac-toolchain/__pycache__/` that **does not exist in this workspace** — the `.py` source in the repo is the usable form, not the `.pyc` runner.
- **So the "re-port the PAC unpacker" task is already done. Do not re-port it.** The remaining 2K19 work is staging the packs and running it.

### 4b. What is still blocked on 2K19

- **No `.pac` file is in hand in this workspace.** A repo-wide search finds no `.pac` / `.dds` bytes committed (carried) and no `.pac` file on disk here. The 285 MB animation packs (34 motion PACs + 445 entrance PACs, on the `mhvnsnt/wrestling-game` release) are **secured, not staged**. No end-to-end unpack run was possible this lane — there is nothing to unpack against. Next step: stage the packs (Oracle VM / release download), then run the in-repo unpacker: 34 motion PACs → YANM → Bannon clips + `bannon_move_library.json`.
- **Oodle:** OODL chunks need libooz built or the `ooz` command-line tool; without either, OODL chunks are skipped (per the unpacker header). Verify at run time which PACs hit OODL.
- **Entrances:** the 445 entrance PACs need a new entrance-motion system (design decision first) — they are not just more motion PACs.
- 973 clips banked in Bannon format (`assets/moves/clips/*.json`, pose-key format) — **carried, not re-counted** (live dir listing was refused in a prior lane: listing caps at 1,000 entries). Move study 175 moves: FULL 3 / PARTIAL 138 / GAP 34. YANM manifest: 1,000 motions (873 non-empty), keyframes NOT decoded — a different artifact from the 973; do not add the counts (overlap unknown).
- PRs verified live this lane — both still **open**: **#148** "ik/2k: J_Hips root motion decoded — 138 PARTIAL moves to FULL", **#147** "Side-by-side move viewer (rigged bodies) + Gore method proof". Also open: #121 (2K19 converted GLBs), #116 (2K19 app ID / move_clip_map 249 → 235).
- Genesis (2K19 modding suite, 2KLIVE): `~/workspace/bannon-predecoded/Genesis/` — **43 files, 1.7 MB** re-counted (README + User Guide PDF). Its portable part is the JSON export of Pofo/Moveset builds. Windows tool — build-machine/VM only.

## 5. Wrestling Empire / MDickie — logic in hand, no clips, no game

- Engine logic verified live in Bannon this lane (`search_code`): `docs/verify-program/lanes/w3b-we-engine/WORKLOG.md` cites the decompile — **`DFOGOCNBECG.cs` 92,013 lines / 2,573,653 B** (per-wrestler in-ring engine, 379 methods), **`NEGAFEHECNL.cs` 35,595 lines / 1,170,197 B** (promo/dialogue). Full decompile 6.1 MB / 85 files, tarred 920,684 B. (The path `docs/WE_MATCH_ENGINE.md` cited in older docs does NOT exist on main — the lane dir is the real location.)
- PR verified live this lane: **#140 open** — "W3b: Wrestling Empire match engine — decompile + wiring (stacked on #120)". #120 also open. Mars reviews first.
- WECCL (Wrestling Empire Custom Content Loader, IngoH, MIT): `~/workspace/bannon-predecoded/WECCL/` — **133 files, 3.7 MB** re-counted this lane. Free, MDickie-approved BepInEx loader; needs BepInEx 5.4.21 + the owner's own Wrestling Empire copy. A loader, not a moveset dump — no decoded WE moveset dump was found.
- **Clip bank: does not exist.** WE animations are Unity Animator clips; a Unity Animator → Bannon clip JSON pipeline does not exist and is its own lane (VM-only). Do not claim WE moves play in Bannon.
- **The game itself: NOT bought, NOT in hand.** $19.99 Steam (verified list; lowest $4.99), free demo, mobile free + Pro/Pass. Purchase is an owner decision — first-buy candidate (with CPW $14.99, RetroMania $19.99, Action Arcade Wrestling $14.99).
- Rules to port first (carried): 10,000 HP damage, pain 0–10, limb damage, adrenaline meter, DQ-witness rule, referee bias, pin/count-out ticks, grapple grammar (G + A/G/P × 4 directions = 12 moves from one grapple). WECCL/Workshop rules as toggles (Ladder Match, Violent Entrances, Count Out Correctly, Increased Fall Damage, More Injuries, Hell in a Cell, More Ring Sizes 20%–165%, etc.) — C# Unity mods do not drop into Bannon's JS/UE code; port the rule, one PR per rule.
- MDickie data in repo (carried): `assets/moves/mdickie_moves.json`, `mdickie_ground_moves.json`, `mdickie_buckle_moves.json`, `mdickie_weapons.json` — data, not live-match wired.

## 6. Casual Pro Wrestling — nothing in hand, design only

- Study dir verified on disk this lane: `~/workspace/bannon-study/casual-pro-wrestling/` — **empty directory** (0 files). CPW was NOT downloaded.
- The game: Steam Early Access, $14.99, 662 MiB, Unity 6000.3.17, **v0.19.3 (8 Oct 2026)** (carried from the prior lane's verification; same-day record). No demo, no itch.io page. Reviews Very Positive (~80–86%, 63–71 reviews). Alive, not abandoned — 0.19.2 (7 Oct 2026) added ladder matches; 0.19.0 (17 May 2026) added ladders + chain-wrestling minigame.
- **There is no legitimate free download.** The "free download on the internet" is SteamUnlocked (a piracy site) — do NOT use it — or GameLoop (an emulator/deal-aggregator listing pointing back to Steam). Legitimate route is a $14.99 Steam purchase (or a Steam key from an authorised reseller) — **not bought unasked; owner purchase decision.** (Steam app ID discrepancy carried: 1521100 in one source file vs 1206470 in another; price/version agree.)
- Systems to port as design laws only ($0, on the 2K26 base — carried): physics-handled breakable weapons (strike/throw/place/stack, catch, fragments persist); botched lifts (tune Bannon's own rate, target 5–15% at even strength over 100 attempts); timed-press chain-wrestling minigame; ladder matches (briefcase on real rope physics, untie minigame); ragdoll on fall height; CAW combinatorial pattern + Workshop pattern; modular rule builder; spectator mode. Do NOT copy sluggish/unresponsive controls (top player complaint), thin move set, missing finishers/tags/entrances.
- Neckbreaker / Ultra Violence / Ultra Pro Wrestling / The Wrestling Code (carried, not re-verified this lane): all unreleased, no build in hand, design study only. UPW animations are off-limits on provenance grounds (reportedly extracted from other companies' titles) — never import UPW assets. Escape-system and active-ragdoll-dial picks remain owner decisions.

## 7. Context — VPW2, KoC2, WMXIX (touched only where they overlap this lane)

- **VPW2:** 15 converted Bannon clips re-verified this lane — `~/workspace/bannon-all-clips-100/vpw2-clips/` — **15 files, 523 frames, 0 bad** (every pose finite, dur = frames/60 within 0.01 s). Bank in western-heart: 6,291 NPY clips (4,813 move + 1,478 system); 98 movesets in Bannon, 14,118 moves / 10,765 linked / 3,353 unlinked, 5,291 with verified receiver, **1,101 clips used / 5,190 unused** (carried). Next batch: run the existing adapter (`vpw2_to_bannon.py`) over the 1,101 used clips. PR #128 is MERGED (carried from the prior lane's live check).
- **KoC2:** 0 decoded (carried). WH PR #1814 verified live this lane: **open, merged: false, mergeable_state: unstable** (81,672 files; four raw ISOs). MVS bitstream uncracked — longest pole; do not schedule clips.
- **WMXIX:** WH PR #1817 verified live this lane: **open, merged: false, mergeable_state: unstable** (1,495 extracted files). WMXIX static recomp in hand: `~/workspace/bannon-predecoded/WMXIX-Static-Recomp/` — **111 files, 1.3 MB** re-counted (GPL-3.0, GW9E78). Retarget build (YANM → ycg FK → Mixamo → Bannon clip JSON) does not exist yet.
- **Fire Pro save-tool manual notes:** `~/workspace/bannon-predecoded/firepro-save-tool-manual-notes.md` (1 file, carried) — the manual IS the pre-decoded part; no Fire Pro save file in hand.

## 8. What was NOT done in this lane

- No purchases, no paywall bypasses, no game files downloaded, no clones, no extractions, no builds, no repo writes, no PRs.
- King `.tkmvst` NOT downloaded (401 — see §1a). No re-decode of anything already decoded (T3 divmot, DW curves, VPW2 NPYs, TNA PHM, Face Club GS, 2K19 PAC format).
- The 973-clip 2K19 count, the 383-clip Tekken count, and the Def Jam / WE / CPW design-law details are carried from prior lanes' records (named in §§1–6), not re-counted — no clip JSONs or game copies exist in this workspace to recount against.
- PR states in §§2–4 were checked live via the GitHub connector / anonymous API during this run (2026-11-23 ~00:49–01:00 UTC); re-check before merging anything, repo head moves during the day.

## 9. Next actions, in order

1. **King artifact rescue (before 2027-02-19):** authed GitHub download + durable home (owner decision: new release vs alongside `tekken7-gamefiles-v1`). One download; the auth is the whole blocker.
2. **King re-extract** (`--compression none`, generalised workflow), then Bryan → Heihachi → Jin → Yoshimitsu.
3. **2K19 packs:** stage the 34 motion PACs from the `wrestling-game` release, run the in-repo `tools/yobj2glb/pac_unpack.py` (already in hand — no re-port), then YANM → Bannon clips. Check Oodle lib/`ooz` availability at run time. Merge #148 + #147 first (Mars review).
4. **TNA:** VM git push of the 36 pieces for PR #382; owner calls on mat height (0.692 vs 1.067 m) and rope heights (pad bands vs 20/38/56 in); rebrand to Bannon canon; then the other 6 venues' PHMs with the same VIF-strip decoder.
5. **Def Jam:** build-machine build from the owner's SLUS-20639 / USA discs; push + wire the Face Club / Shinobi GLBs (creator, collision, camera, deploy tree).
6. **VPW2 batch:** run `vpw2_to_bannon.py` over the 1,101 used clips; land via PR + #130 seam + #147 viewer proof.
7. **WE/CPW:** merge #140's rules lane after #120 (Mars review); CPW purchase is the owner's call ($14.99) — until then, design laws only. WE Animator-clip pipeline as its own lane after the rules land.
8. **KoC2:** MVS bitstream crack first (ELF MotionBase loader, xref 0x1189B8). Nothing else until that lands.
