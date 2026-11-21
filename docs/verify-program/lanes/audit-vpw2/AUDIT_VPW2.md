# AUDIT: Virtual Pro Wrestling 2 (Lane D) — western-heart + Bannon

**Auditor:** verify-and-complete audit agent (read-only; no commits, no pushes, no repo modifications)
**Date:** 2026-11-19 ~15:00–15:20 EST
**Method:** Live GitHub API checks (branch heads, commit lists, contents metadata + raw reads, PR state), blob:none partial clone of western-heart (`git ls-tree -r` file census), local recomputation from the lane workdir staging trees (proven identical to in-repo content — see §7), SHA1 recomputation of the workdir ROM, JSON re-counts with Python, spot-checks loading NPY/OBJ/WAV files.

**Verdict in one line:** The VPW2 extraction is real and essentially as claimed — 28,321 files live in `western-heart` branch `muse/jp-sourcing` at head `9a653e5b`, counts check out on recount, `toki1.json` IS in the repo, and the Bannon docs are substantive. The headline gaps are honest ones the lane itself recorded (bit-packed movesets, body-part table, 734 unlabeled anims). Real discrepancies found: the claimed `FILES-SHA256.txt` does not exist anywhere; Bannon PR #110 is conflicted (`mergeable_state: dirty`); the "28,302 files / 194 MB" headline numbers are slightly off (28,321 files, 126.4 MB true bytes); and nothing is merged to either repo's `main` — there is no WH PR at all.

---

## 1. Western-heart: `muse/jp-sourcing` @ `9a653e5b` — VERIFIED

Branch exists; head `9a653e5b019cb054ab7af533ced9e24d0db60f17`, commit 2026-11-19 19:50:56Z (14:50:56 EST), "VPW2 teardown: binaries + Toki1 timing data (23,306 files)". Nine VPW2 commits on the branch (all additions, 0 deletions):

| Commit | Time (EST) | Content |
|---|---|---|
| `ee1b253a` | 11:05 | Text 1/3b: catalogue, roster, moveset data |
| `582a96a6` | 11:05 | Text 1/3c: moveset data, text, fonts |
| `c6423285` | 11:06 | Text 1/3d: tools, manifests, remaining text |
| `426af339` | 11:07 | Text 2/3a: models part 1 of 4 (OBJ+VC) |
| `c8b0679b` | 11:08 | Text 2/3b: models part 2 of 4 |
| `faf1efd3` | 11:09 | Text 2/3c: models part 3 of 4 |
| `384f2ed0` | 11:09 | Text 2/3d: models part 4 of 4 |
| `dbde5c4c` | 11:10 | Text 3/3: 9 arena OBJs |
| `9a653e5b` | 14:50 | Binaries + Toki1 (23,306 files) |

Note: the lane WORKLOG's "PUSH 1 ATTEMPTED ~14:53 EST: approval card TIMED OUT… NOTHING was pushed" is **stale/wrong**. The text pushes landed 11:05–11:10 EST and the binary push landed 14:50 EST; the timeout was a later re-attempt. Live repo state is authoritative and complete.

**NOT on western-heart `main`** — `teardown/virtual-pro-wrestling-2/` returns 404 on `main`. **No PR exists** from `muse/jp-sourcing` to `main` (0 PRs, any state). The teardown is branch-only.

### 1.1 File census (from `git ls-tree -r` on the live branch)

**Total: 28,321 files** under `teardown/virtual-pro-wrestling-2/` (claim was 28,302 — actual is 19 *more*). True content size **126,410,865 bytes = 126.4 MB** (120.6 MiB). The claimed "194 MB" is a `du` figure inflated by 4K-block rounding over 28k mostly-small files (`du -sh` on the identical staging tree reads 196M). True bytes are 126.4 MB.

| Directory | Files | Bytes | Claim | Verdict |
|---|---|---|---|---|
| `raw/` | 13,090 | 21,895,527 | 13,090/13,090 verified | ✓ exact |
| `animations/` | 6,292 (6,291 .npy + manifest.json) | 25,648,194 | 6,291 anims | ✓ |
| `models/` | 4,941 (2,470 .obj + 2,470 .vc + manifest.json) | 4,429,032 | 2,470 models | ✓ |
| `textures/` | 2,147 (2,146 .png + manifest) | 2,177,188 | 2,146 textures | ✓ |
| `archives/` | 948 (947 entries + manifest.json) | 718,237 | 56 archives / 947 entries | ✓ |
| `sound/` | 559 | 57,503,683 | 516 sounds | ✓ (516 WAV + 19 .sng + 24 blobs/manifest) |
| `arena-textures/` | 230 | 259,858 | 230 arena textures | ✓ |
| `arenas/` | 18 (9 .obj + 9 .vc) | 266,574 | 9 arenas | ✓ |
| `moveset/` | 17 | 9,702,018 | Toki1 + damage | ✓ |
| `roster/` | 9 | 1,002,169 | 130-wrestler roster | ✓ |
| `text/` | 38 (19 .json + 19 .txt) | 332,935 | 5,848 strings | ✓ (recounted exactly) |
| `fonts/` | 5 | 811,779 | 3,260/3,264 glyphs | ✓ |
| `menubg/` | 8 | 135,414 | 8 PNGs | ✓ |
| `tools/` | 16 .py | 122,847 | extraction tools | ✓ |
| root files | 3 (`file-table.csv`, `census.json`, `FILE-TABLE-CATALOGUE.md`) | — | — | ✓ |

By extension: 14,067 .bin, 6,291 .npy, 2,479 .obj, 2,479 .vc, 2,390 .png, 516 .wav, 42 .json, 19 .txt, 19 .sng, 16 .py, 2 .csv, 1 .md. (.obj/.vc totals of 2,479 = 2,470 models + 9 arenas. .png total 2,390 = 2,146 textures + 230 arena-textures + 8 menubg + 4 blood + 2 font atlases.)

### 1.2 ROM provenance — VERIFIED

`vpw2-rom/Virtual Pro Wrestling 2 - Oudou Keishou (Japan).z64` (33,554,432 bytes) in the workdir: **SHA1 recomputed locally = `82dd25a044689eab57ab362fe10c0da6388c217a` — exact match** to the claimed hash. Zip `vpw2-clean.zip` is 25,952,680 bytes, matching the research doc. Source recorded as archive.org item `virtual-pro-wrestling-2-freem-edition-20210128`. **The ROM itself is correctly NOT in any repo** (workdir-only).

### 1.3 Census / verification claim — VERIFIED by recomputation

`census.json` (2,462 bytes): `nfiles: 13090`, `verified: {yes: 13090, no: 0}`, `total_decoded_bytes: 21895527`, file table @ `0x1310F40`, data base `0x152DF0`. I re-summed its `by_type` table: counts sum to 13,090, verified sums to 13,090, failed sums to 0, decoded bytes sum to 21,895,527 — internally consistent. `file-table.csv` has 13,091 lines (header + 13,090), columns `fid,fid_hex,rom_offset,length,encoded,decoded_len,db_type,db_label,magic8,verified,verify_note`, every sampled row `verified=yes`.

### 1.4 Animations — VERIFIED, content spot-checked

- `animations/manifest.json` (928,146 bytes): format `npy int16, shape (nframes, 26, 3)`, full 26-joint list (Pelvis, OverallMovement, LowerAb, …). ROM SHA1 recorded in the manifest.
- `animations/clips/anim_1A90.npy` … `anim_3322.npy`: 6,291 files. **Loaded `anim_1A90.npy` with numpy: shape `(13, 26, 3)`, dtype int16** — real animation data, not placeholders.
- `moveset/move_anim_map.json` (2,727,196 bytes, 6,291 entries): recount gives **kind=move 4,813, kind=system 1,478, move anims with a name 4,079 → 734 unlabeled move anims — exactly as claimed**. 102 categories; AnimID = file_id − 0x2056 (sample: file `2056` = AnimID 0, "Horizontal Chop", with joined Toki1 windows). Also `move_anim_map.csv` (307,091 bytes).
- Minor definitional nit: the map's `counts.unlabeled` says 1,976, but recounting entries with empty `move_name` gives 1,980 — 4 entries have a `label` but no `move_name`. The 1,976 counts entries with no `label`. Trivial; the 734 move-anim figure is exact either way.

### 1.5 Models — VERIFIED

- 2,470 .obj + 2,470 .vc sidecars + `models/manifest.json` (per-model entries: file_id, label, nverts, nfaces, scale, offset). OBJ spot-check: real vertex data with a `# Virtual Pro Wrestling 2 AkiModel exported by extract_all_models.py` header.
- Breakdown by subdir: `unlabeled` 1,624, `neck`/`head`/`face` 120 each, arena pieces (Budokan 86, Kawasaki 69, AKI Hall 61, Dome 48, shared 30, Dome Road 25…), `mask_sides` 41, hands 28/26, `mask_face` 24, `ring_attire` 12, `mask_neck` 12, `weapon` 8, `ring_post`/`prop` 1 each.
- The "1,589 unlabeled body-part models" figure is **exact**: 1,589 of the 1,624 `unlabeled/` models have an empty label; the other 35 carry labels (17 ring/arena/prop-ish: turnbuckle links/pads, guardrails, ring mats).

### 1.6 Textures, arenas, sound, text, fonts — VERIFIED

- Textures: 2,146 PNGs in named subdirs (`upper_attire`, `weapon`, `wristband`, …).
- Arenas (9 OBJ + 9 VC): AKI Hall, Budokan, Checks and Trophy, Dome Road Stage, Game Intro Locker Room, Game Intro VPW2 Stage, Match Intro Locker Room, Stadium, Tokyo Dome.
- Sound: 516 WAVs across 8 banks (bank counts 46/119/10/92/87/36/63/63). **WAV spot-check: `sound/bank1/bank1_000.wav`, 1 channel, 22050 Hz, 21,472 frames.** Total WAV bytes 44,482,960; **total duration recomputed from `sound.json` = 1,008.2 s — exactly as claimed.** Plus 19 `.sng` sequences, 8 `sndtbl_ptr.bin`, 7 `sndtbl_tbl.bin` (table 8 has none — recorded), 8 `sndtbl_wbk.bin`, `sound.json`.
- Text: 19 AkiText files, JSON + Shift_JIS .txt each; **5,848 strings recounted exactly**.
- Fonts: `large_font_headers.json` count 3,260; `small_font_headers.json` 3,264; `font_characters.json` 3,254 — all as claimed, plus 2 atlas PNGs.
- Menus: 8 PNGs 320×240 (`main_menu`, `options`, `edit_mode`, `pre_match`, `post_match`, `event`, `royal_road`, `secondary_blue`).
- Archives: 56 AkiArchives, 947 entries, `archives/manifest.json` with per-archive labels/slots/kinds (lightning, referee frames, arena models/textures, pyro).

### 1.7 Toki1 — PRESENT (the 413 issue is resolved)

`moveset/toki1.json` **is in the repo** at `teardown/virtual-pro-wrestling-2/moveset/toki1.json`, 5,038,210 bytes, git blob SHA `25cd2c11c79a` (matches the staging copy exactly). Content: `entries` list of **6,291** entries, 36 bytes per animation, entry i = anim file 0x1A90+i, fields include damage_frame_start/end, first_vulnerable_frame, reversal_frame, breakaway_frame, reversal_only_start_frame, motion/camera effects, mist/fire, replay frame, effects 1–8. It rode with the git+PAT binary push (`9a653e5b`) as planned.

### 1.8 Move damage / roster / moveset data — VERIFIED by recount

| File | Size | Recount | Claim |
|---|---|---|---|
| `moveset/move_damage.json` | 1,048,837 B | 2,302 records (32 B, file 0x0277) | 2,302 ✓ |
| `moveset/weapon_damage.json` | 45,490 B | 100 records (file 0x0276) | 100 ✓ |
| `moveset/edit_move_damage.json` | 460,209 B | 1,010 records (file 0x0062) | 1,010 ✓ |
| `moveset/edit_mode_moves.json` | 16,000 B | header 133 + 2,014 values | as recorded ✓ |
| `moveset/reversals.json` | 14,241 B | 6 tables (0x027A–0x027F, 576 B each), raw u16 dump | raw only ✓ (see gaps) |
| `moveset/params_moveset_manifest.json` | 34,398 B | 196 entries = 98 params + 98 moveset, 98 distinct wrestlers, `roster_linked: 98/130` | see note below |
| `moveset/code_tables.json` + 7 `.bin` | 1,212 B + blobs | BitPacking tables + MasterMoveMods, ROM offsets + per-blob SHA256 | ✓ |
| `roster/roster.json` | 48,234 B | **130 wrestlers**, all named; fields: slot, id4/id2, JP name + short name, profile_index, theme, height/weight, voice, moveset/params file indices | 130 ✓ |
| `roster/stables.json` | 12,300 B | **17 stables**, members as 1-based slot numbers | 17 ✓ |
| `roster/costumes.json` | 861,039 B | **396 costumes**, 49 fields each, option names resolved | 396 ✓ |
| `roster/hidden25.json` | 78,947 B | 25 entries, `mapped: "23/25"` | 23/25 ✓ (see §3) |
| `roster/blood.json` + 4 PNGs | 810 B + tiny PNGs | 4 blood masks (256 B each, decoded as 64×32 — dimensions inferred) | ✓ |

**"101 pairs" note (resolved, not a data gap):** the catalogue and the Bannon moveset-layer doc say "101 params/moveset file pairs", while the manifest lists 98. Both are right under different definitions: `file-table.csv` has 101 "Wrestler Moveset" labels and 101 "Wrestler Params" labels, but 3 of each are the **edit-mode pairs** — `Edit Wrestler Moveset/Params (Wrestling)`, `(Combo)`, `(Shoot)` (fids 0x0345–0x034A). The manifest covers the 98 per-wrestler pairs (all 98 ID4s verified present in the roster, and manifest/file-table ID sets are identical). The edit pairs live in `raw/` and the file table but are not in the manifest. Doc wording should say "98 per-wrestler pairs + 3 edit-mode pairs".

### 1.9 Catalogue + tools — real, substantive, honest about gaps

- `FILE-TABLE-CATALOGUE.md` (12,574 bytes, ~250 lines): source ROM, ROM layout cross-checked 3 ways, census, one section per data type with measured numbers and method notes, a 6-row **Gaps table** (see §5), and references (VPWStudio `a6452ff3`, vpw2 decomp `bc8d5795`, No Mercy re-extraction, 2000 FAQ). No TODO/STUB/PLACEHOLDER markers anywhere in the tools or catalogue.
- `tools/` (16 .py, 122,847 bytes): `vpw2_census.py`, `vpw2_verify.py`, `extract_all_anims.py`, `extract_all_models.py`, `extract_textures.py`, `vpw2_sound.py`, `vpw2_roster.py`, `vpw2_movemap.py`, `vpw2_hidden25.py`, `vpw2_archives.py`, `vpw2_fonts.py`, `lzss.py`, `caw_parse.py`, `anim_extract.py`, `analyze_nomercy.py`, `extract_all_anims_w3c.py`. These are the actual extraction/verification scripts, not stubs.

### 1.10 DISCREPANCY: `FILES-SHA256.txt` does not exist

Commit `9a653e5b`'s message states: *"All files SHA256-hashed in FILES-SHA256.txt (pushed in the text batch)."* **No such file exists** — not in the VPW2 tree, not anywhere in the western-heart repo at this head (repo-wide search finds only `teardown/wwe2k19/FILES-SHA256.txt`), and not in the lane workdir or any push manifest. Partial mitigation: `params_moveset_manifest.json` (196 entries) and `code_tables.json` carry per-file SHA256, and `file-table.csv` carries offsets/lengths/magic bytes — but there is no whole-tree hash manifest. **Action: generate `FILES-SHA256.txt` for the VPW2 tree and push it.**

---

## 2. Bannon side: docs are real, branch-only, PR #110 is conflicted

### 2.1 `docs/jp-sourcing/` is NOT on Bannon `main`

`GET /repos/mhvnsnt/Bannon/contents/docs/jp-sourcing?ref=main` → **404** at main head `e3f2d4b0` (confirmed live). The docs exist only on branches.

### 2.2 `muse/owner-jp-sourcing` @ `75d3260f` — VERIFIED

Branch exists at the claimed head (`75d3260fd34d3bac7d8f051e9769a330dbb555b1`, 2026-11-19 16:11:28Z, "Lane D: VPW2 moveset-layer specs, feel target, Hidden 25, Japanese-games research, Steam addendum"). Six files, sizes identical to the staging copies:

| File | Bytes | Lines | Content read (live) |
|---|---|---|---|
| `VPW2-MOVESET-LAYER.md` | 6,341 | 127 | Real wiring spec: animation bank, Toki1 field→Bannon mapping table, move-damage layout, spirit system, reversals (honestly: "format not yet decoded"), roster/costumes, the moveset/params gap, prioritized wire-up order, references. No C++ — spec only, by design (Lane A owns UE wiring). |
| `VPW2-FEEL-TARGET.md` | 3,530 | 70 | Real design doc: the 3-layer stack (VPW2 systems → UV/Neckbreaker mechanics → Bannon physics), six concrete "feels like VPW2" behaviors (windows not buttons, spirit builds, weight matters, reversals as skill, specific damage, masks/blood), non-goals, and a playtester verification criterion. |
| `HIDDEN-25.md` | 3,188 | 62 | Real mapping record: 23-row table (real name, VPW2 slot, JP name, how mapped), the 2 unmapped with reasons, what Bannon gets per wrestler, the body-part gap. |
| `JAPANESE-GAMES-RESEARCH.md` | 10,528 | 211 | Real research: ranked list of 13 JP games, per-game what/why/where-obtained/pulled/wired with evidence labels, modding-community notes, obtainable-vs-Steam-gated-vs-unobtainable inventory. |
| `STEAM-RUNBOOK-ADDENDUM.md` | 2,796 | 51 | Real addendum: 8 new Steam targets with app IDs verified via store API (AEW 1913210, Neckbreaker 3083730, RetroMania 1252300, Action Arcade 1072100, WrestleQuest 1867510, Pro Wrestling X 297310, TEW 2013 529700, 2K Battlegrounds 1142100), 2K19 app-ID correction (817130, not 846350), Fire Pro DLC IDs, not-on-Steam list, download order. |
| `vpw2-moveset-summary.json` | 102,312 | 4,603 | Real data: counts block (6,291 total / 4,813 move / 1,478 system / 1,976 unlabeled / 102 categories), top categories, **326 signature moves (178 distinct names), every one with AnimID, file_id, category, move name, and joined Toki1 windows**. |

No TODO / STUB / PLACEHOLDER / TBD / FIXME markers in any of the six files. The docs are specs and research, not code — that is what they claim to be ("No C++ here — Lane A owns UE wiring; this is data + specs + docs"), so this is **spec, honestly labeled as spec**, not a stub pretending to be wiring. Nothing from VPW2 is wired into Bannon's game code yet.

### 2.3 PR #110 — OPEN but CONFLICTED

PR #110, "Land Muse: owner-source-integration (VPW2 wiring docs + source-integration handoff)", head `muse/owner-source-integration` @ `0df8e2b5` → base `main`, created 2026-11-19 19:53:37Z. 8 files, +5,434 / −0: the 6 jp-sourcing docs (byte-identical blob SHAs to `muse/owner-jp-sourcing` — verified) + `HANDOFF_MUSE_OWNER_SOURCE_INTEGRATION_PROGRESS.md` (290 lines) + a 19-line append to `docs/HANDOFF_CURRENT_WORK.md`.

**`mergeable: false`, `mergeable_state: dirty` — the PR CONFLICTS.** Cause verified by diffing the file on both sides: main's `docs/HANDOFF_CURRENT_WORK.md` (30 lines) gained the sourcing-rule section at its tail via PR #109, and the branch (46 lines) appended its integration log entry at the same tail. Classic append/append conflict on that one file; the 6 jp-sourcing docs are pure additions and do not conflict. **Fix: rebase `muse/owner-source-integration` onto current main and keep both appended sections.** No PR exists from `muse/owner-jp-sourcing` itself — PR #110 is the only vehicle to main.

---

## 3. Hidden 25 — VERIFIED (23/25 mapped, Raven + Big Show unmapped)

Mapping file: western-heart `teardown/virtual-pro-wrestling-2/roster/hidden25.json` (78,947 bytes): `mapped: "23/25"`, 25 wrestler entries, `unmapped_note: "Raven and Big Show are not in VPW2."` Recount: 23 entries have a non-null `vpw2_slot`, 2 are null (Raven, Big Show). Slots match the Bannon `HIDDEN-25.md` table exactly (Misawa 0, Kawada 2, Taue 3, Kobashi 4, Akiyama 5, Vader 14, Izumida 18, Brody 21, Hashimoto 26, Yamazaki 29, Tenryu 30, Chono 39, Tenzan 40, Kojima 42, Ka Shin 48, Ohtani 49, CIMA 54, Hayabusa 56, Onita 64, Sasuke 66, Shinzaki 67, Mascaras 71, Maeda 77).

Method as recorded: 7 direct real-name matches, 16 via stable order + 2000 FAQ columns, corroborated by pun fake-names ("King Kong Freddy" ~ Brody, "Hayate" ~ Hayabusa, "El Mascaredo" ~ Mascaras). Each mapped entry carries No Mercy moveset fid, VPW2 slot/ID4/JP name, height/weight, appearance index, costume slots, and costume data. The doc states head models (face/neck/head triples) were matched by DB label and verified on disk for all 23, with mask files listed for the 4 masked wrestlers — the JSON structure supports this (per-wrestler model references present; I spot-checked entries, did not re-verify all 23 triples file-by-file). The `model_gap` field honestly records the body-part selection gap. Raven/Big Show entries carry explicit "NOT IN VPW2" evidence notes and a "do not force a match" instruction. **Nothing here is faked or forced.**

---

## 4. What is workdir-only vs in-repo

| Location | Status |
|---|---|
| Lane workdir `vpw2/` (28,324 files) | Identical to the in-repo tree once the `extracted/` prefix is stripped, **except 3 junk `.pyc` files** in `tools/__pycache__/` (workdir-only, correctly excluded). `vpw2/work/` is empty. |
| `stage-wh/` / `stage-bannon/` | Byte-identical staging copies of what is in the repos (file-set diff: identical; 6 spot-checked files' git blob SHAs match live: `toki1.json`, `census.json`, `hidden25.json`, `FILE-TABLE-CATALOGUE.md`, `animations/manifest.json`, `move_anim_map.json`). |
| `vpw2-rom/` (ROM .z64 32 MB + zip 25.9 MB) | Workdir-only — **correctly never committed**. |
| `pulls/` (VPWStudio, vpw2-decomp, menubg, vpw2romid, vpwspal clones) | Workdir-only upstream repos — correctly not in-repo. |
| `push-manifests/`, `WORKLOG.md`, `BROWSER-QUEUE.md` | Workdir-only lane process docs. Note: WORKLOG's push-timeout entry is stale (see §1). |
| `COORDINA
...[truncated 10445 chars]