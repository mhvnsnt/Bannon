# Audit: Bannon arena suite (PR #112) + multi-source index (PR #111) + integration docs (PR #110)

**Auditor:** verify-and-complete audit lane (read-only). **Date:** 2026-11-19 ~15:05 EST.
**Method:** live GitHub API (PR metadata, file lists, raw contents) + blob:none partial clones of Bannon and western-heart (tree listings only, no full clones) + content verification against live source files + independent reproduction of the bridge/validator claim under Node v24.22.1. Bannon main head at audit time: `e3f2d4b0` (Merge PR #109). All three PRs are OPEN, all against `main`, all 0 deletions.

**Verdict in one line:** the three PRs are overwhelmingly real — the index numbers check out exactly, the companion JSONs match live sources byte-for-byte, the scaffold runs and passes the real validator — but PR #112's gap map cites the WRONG Steam app ID for 2K19 (846350 is a soundtrack, not the game), the Aurora Forge download link is dead, PR #110 has a merge conflict with current main, and several "pending" claims are now stale because the VPW2 binary push landed after the lanes wrote their docs.

---

## 1. PR #110 — integration docs (`muse/owner-source-integration`, head `0df8e2b5`)

**API state:** open, head `0df8e2b59dd22804b62d2b1287d3c520cbc0e8cb`, base `main`, **5,434 additions / 0 deletions / 8 files, mergeable: FALSE** (see §1.3).

### 1.1 What is genuinely there

| File | Size | Lines | What I read |
|---|---|---|---|
| `HANDOFF_MUSE_OWNER_SOURCE_INTEGRATION_PROGRESS.md` (root) | 19,927 B | 290 | Real, detailed companion handoff: per-lane status tables (Lanes A–G with branch heads), shared decisions (crowd state, arena files, first UE compile), Steam-gated list, "what needs Mars's call". Its Lane F/G summaries match what I verified independently in PRs #111/#112. It even flags the 846350 vs 817130 app-ID discrepancy itself ("flagged, not decided"). |
| `docs/HANDOFF_CURRENT_WORK.md` (modified) | 4,927 B | 46 | +19-line append, real running-log entry: PRs #103/#104/#106/#107 landed, Lane D docs merged on this branch, VPW2/KoC2 extraction counts, state + next steps. Appends without rewriting the existing arena-creator section. |
| `docs/jp-sourcing/HIDDEN-25.md` | 3,188 B | 62 | Real mapping record: 23/25 mapped with VPW2 slot + Japanese name + method (direct vs stable-order + FAQ), Raven + Big Show recorded unmapped. Slot numbers match live `hidden25.json` (spot-checked Izumida slot 18, id4 0106). |
| `docs/jp-sourcing/JAPANESE-GAMES-RESEARCH.md` | 10,528 B | 211 | Real research: 11 games ranked with obtainability (archive.org item IDs where found, e.g. VPW2 `virtual-pro-wrestling-2-freem-edition-20210128`, WK `wrestle-kingdom-english`), modding-community section. Honest about what was NOT found (TR4, Giant Gram, Revenge ROM, KoC II not on IA). |
| `docs/jp-sourcing/STEAM-RUNBOOK-ADDENDUM.md` | 2,796 B | 51 | Real: 8 new Steam targets with app IDs verified via Steam API; correctly states 2K19 is **817130 — "not 846350, that's a soundtrack"**; Fire Pro DLC app IDs; NOT-on-Steam list. |
| `docs/jp-sourcing/VPW2-FEEL-TARGET.md` | 3,530 B | 70 | Real design spec: VPW2-as-engine stack, concrete feel definitions (windows not buttons, spirit, weight, reversals, limb damage), non-goals, verification criterion. Spec, not code — labeled as such. |
| `docs/jp-sourcing/VPW2-MOVESET-LAYER.md` | 6,341 B | 127 | Real wiring spec: anim bank, Toki1 field table, move damage, spirit, reversals, roster/costumes. Every cited live file verified to exist on western-heart `muse/jp-sourcing` (move_anim_map.json, move_damage.json, reversals.json, weapon_damage.json, edit_move_damage.json, roster.json, stables.json, animations/manifest.json, FILE-TABLE-CATALOGUE.md). |
| `docs/jp-sourcing/vpw2-moveset-summary.json` | 102,312 B | 4,603 | Real data: **326 signature moves** with anim_id, file_id, category, move_name, Toki1 windows. Counts field: total 6,291 / move 4,813 / system 1,478 / 102 categories — consistent with the live tree (6,291 `.npy` files under `teardown/virtual-pro-wrestling-2/animations/`). AnimID arithmetic verified on 50 moves: `AnimID = file_id − 0x2056`, 0 mismatches. |

**Claimed diff "7 additions + 1 modification, 0 deletions": CONFIRMED** — API shows exactly 7 `added` + 1 `modified`, 0 deletions.
**Claimed Lane D merge (`a9891100`): CONFIRMED** — commit exists, message "Merge muse/owner-jp-sourcing into muse/owner-source-integration: VPW2 wiring docs (Lane D)", parents `55758c12` (main) + `75d3260f` (Lane D commit). Head `0df8e2b5` is the handoff+log commit on top of it.
**Claimed "docs/jp-sourcing/ is new": CONFIRMED** — the directory does not exist on main; all 6 files are genuinely new content.

### 1.2 What is only spec/stub/placeholder

- The VPW2 docs are specs + data summaries, not wiring code — by design (Lane A owns UE wiring; the docs say so). No C++ in this PR.
- `VPW2-MOVESET-LAYER.md` says moveset/params are "101 file pairs" — the live manifest has **196 entries = 98 pairs** (`roster_linked: 98/130`). Off by 3 pairs. Minor.

### 1.3 What is missing / wrong / stale

- **MERGE CONFLICT — `mergeable: false`.** The branch is based on main `55758c12`; main has since merged PR #109, which appended the sourcing-rule line to the tail of `docs/HANDOFF_CURRENT_WORK.md` (main's file is now 30 lines, line 30 is the sourcing rule). The branch's +19-line append targets the same tail. The PR cannot merge as-is; it needs a rebase + conflict resolution on that one file (the 7 new files are conflict-free).
- **Stale sourcing framing (superseded by Mars's 2026-11-19 decisions):** the handoff says 2K26 needs "a PC/Steam copy ($69.99)… Buy only on his word" and lists Fire Pro as Steam-gated. Mars has since ruled: do NOT buy 2K25/2K26, get them from anywhere (modding communities, repacks, file-sharing); Fire Pro is OWNED on Steam (133.5 hrs). The handoff's "2K26 (144.2 GB)" also differs slightly from the gap map's 142.03 GiB (build/size variance, minor).
- No TODO/STUB/FIXME markers found in the PR #110 files (grep clean except prose mentions of pre-existing stubs elsewhere).

---

## 2. PR #111 — multi-source index (`muse/owner-multisource`, head `5060d58c`)

**API state:** open, head `5060d58cfd14bd2cf87c901c6e7d08fa0c10cebf`, base `main`, **18,305 additions / 0 deletions / 5 files, mergeable: true.** Total size 502,727 B (~503 KB) — matches the claim.

### 2.1 What is genuinely there

| File | Size | Lines | What I read / verified |
|---|---|---|---|
| `assets/multisource/multisource-index.json` | 344,363 B | 11,284 | The index. See §2.2 — every headline number recomputed and confirmed. |
| `assets/multisource/no-mercy-hidden25-movesets.json` | 53,037 B | 3,610 | 25 wrestlers, moveset (184 B u16 array) + params each. **Verified byte-for-byte against the live western-heart file** `teardown/wwf-no-mercy/misc/wrestler-movesets-params.json` (99 movesets + 99 params): all 25 moveset u16 arrays and all 25 params (hex + bytes) match exactly. 0 mismatches. |
| `assets/multisource/vpw2-hidden25-models.json` | 84,032 B | 3,094 | 25 wrestlers; 23 with head triples + costume slots + mask fids + moveset fids; Raven + Big Show correctly model-less. **All 69 cited model OBJs exist** in the live western-heart `muse/jp-sourcing` tree; **all moveset/params fids match the live manifest** (spot-checked Izumida 02C7/02C8, appearance_index 72, slots [72,73,74,75] — all confirmed against live `params_moveset_manifest.json`, `costumes.json`, `hidden25.json`). |
| `docs/multisource/MULTISOURCE-INDEX.md` | 13,857 B | 197 | Human summary + full 25×22 coverage table + per-game table + shared pools + references. The MD table's per-wrestler Games counts match the JSON for all 25 (verified programmatically, 0 mismatches). |
| `docs/multisource/GAPS.md` | 7,438 B | 117 | 13 prioritized gaps with routes + blockers, Steam-gated table, open-RE table, unverified-presence list, "not gaps" list. Substantive and specific. |

### 2.2 Index numbers — recomputed from the file, all confirmed

- **25 wrestlers × 22 games, 141 confirmed appearances: CONFIRMED EXACTLY.** Recomputed `present=true` count = 141; per-game counts match `coverage_summary` for all 22 games (No Mercy 25, VPW2 23, KoC2 14, WK1 9, WK2 10, TR4 9, ASPW1 7, ASPW2 2, ASPW3 0, GG2000 6, 2K19 2, 2K20 1, 2K25 1, 2K26 1, WMXIX 1, AEW 1, Revenge 1, ECW 1, JBI 1, Road to WM 1, Fire Pro 25, Rumble Roses 0).
- **Every present entry has model/moveset/parts with a repo path or a gap+route: CONFIRMED.** 0 entries missing a pillar, 0 in-repo entries without a path, 0 gaps without a route (checked all 141 × 3 pillars).
- **Per-wrestler 2K movesets 0/25: CONFIRMED.** The 5 present 2K cells (Big Show 2K19/2K20, Vader 2K19/2K25/2K26) are all moveset status `gap`; no `in_repo` 2K moveset exists for any of the 25 in any game.
- **KoC2 14/25: CONFIRMED against the live roster.** `assets/moves/koc2-roster.json` on Bannon main holds 363 distinct wrestlers (429 entries); I decoded the Shift-JIS names and all 14 claimed Japanese names match (Izumida 泉田 純, Tenzan, Tenryu, Akiyama, Taue, Kobashi, Misawa, Kojima, Ka Shin, Yamazaki, Chono, Hashimoto, Kawada, Ohtani).
- **Coverage totals: confirmed with one definitional note.** Models 24 = 23 VPW2 `in_repo` + 1 WMXIX `in_repo_unidentified` ✓. Movesets 48 = 25 No Mercy `in_repo` + 23 VPW2 `in_repo_raw` ✓. Parts 26 = 23 VPW2 `in_repo` + **3 `partial`** (2× 2K19 generic pool + 1× WMXIX) — the "26" counts partials, so only 23 are per-wrestler in-repo parts. Not an error, but the headline is slightly generous.
- **50 unverified cells properly marked UNVERIFIED** (mostly ASPW II/III) and correctly NOT counted in the 141.
- **7 distinct cited repo paths, all exist** (verified via `git ls-tree` on the cited branches): No Mercy movesets JSON (main), VPW2 models dir (4,941 files, incl. the Izumida triple `face/model_16AD.obj`, `neck/model_16AE.obj`, `head/model_16AF.obj`), VPW2 moveset manifest, VPW2 costumes.json (396 entries), WMXIX caw-parts (2 files) + wrestlers (127 OBJs ✓), 2K19 `extracted/edit/` (641 ✓). Fire Pro decompile files cited in routes (`EditWrestlerData.cs`, `WrestlerParam.cs`, `PadDataSerializer.cs`) all return HTTP 200 on game-reverse-engineering main. VPW2 anim bank: 6,291 `.npy` ✓ exact.
- **Shared pools verified** except one path error (see §2.3): 2K library/DTs exist on main now (PR #106 merged — `DT_BannonMoves_2K.json` etc. are on main, not only on `muse/owner-2k-unreal`).

### 2.3 What is wrong / stale

- **WRONG PATHS in `shared_pools` (WMXIX entry):** the index cites `teardown/wmxix/moveset-library/movesets/WMXIX-MOVES.json` and `teardown/wmxix/moveset-library/animations/WMXIX-CLIP-INDEX.json`. Both files exist, but at repo root — `moveset-library/movesets/WMXIX-MOVES.json` and `moveset-library/animations/WMXIX-CLIP-INDEX.json`. The `teardown/wmxix/` prefix is wrong. (The per-wrestler WMXIX paths `teardown/wmxix/caw-parts/` and `teardown/wmxix/wrestlers/` are correct.)
- **STALE — VPW2 raw binaries + toki1.json HAVE landed.** The index, both MD docs, and the VPW2 companion meta all say raw moveset/params `.bin` files are "pending the git+PAT binary push" and toki1.json "did NOT land". They have: western-heart `muse/jp-sourcing` head is now `9a653e5` ("VPW2 teardown: binaries + Toki1 timing data (23,306 files)"), `teardown/virtual-pro-wrestling-2/raw/` holds 13,090 files including `02C7.bin`/`02C8.bin` (Izumida's moveset/params), and `moveset/toki1.json` exists. GAPS.md priority #1 is therefore half-done: the files are in; **the bit-packed parser still does not exist** — that is now the real blocker for 23 decoded movesets.
- **STALE — index meta** says VPW2 extraction is "text live; binaries pending git+PAT" — binaries are live now.
- **STALE — Steam framing:** GAPS.md + MULTISOURCE-INDEX.md say Fire Pro needs buying ($29.99, "needs the game owned") — Mars owns it. 2K25/2K26/AEW "need Mars's word to buy" — superseded by the anywhere-sourcing rule (do NOT buy; source from modding communities, repacks, file-sharing, anywhere).
- **Softness in the 141:** 25 of the 141 appearances are Fire Pro Workshop-only entries (fan-made edits, not licensed roster presence; model `not_applicable`, moveset/parts `gap`). The index is explicit about this (`workshop_only: true`, and the doc explains it), so it is honest — but a reader should know 25/141 are "fan edits exist" rather than "the game ships this wrestler".
- **"1,678 files" for the 2K19 extraction** (shared pools + MD doc): the live count is **1,673** (1,000 ingame/motion + 641 edit + 32 ch). Off by 5. Same error appears in PR #112's gap map and PR #110's handoff.
- No TODO/STUB/FIXME markers in any PR #111 file.

---

## 3. PR #112 — arena suite (`muse/owner-arena-suite`, head `af11ffb2`)

**API state:** open, head `af11ffb2552544749956d95d2fdc24ebb39ecf7a`, base `main`, **3,082 additions / 0 deletions / 7 files, mergeable: true.** Two commits: `3584a2b0` (docs, 4 files) + `af11ffb2` (scaffold, 3 files), both based on main `55758c12`.

### 3.1 What is genuinely there

| File | Size | Lines | What I read / verified |
|---|---|---|---|
| `docs/arenas/WWE2K_ARENA_SUITE_SPEC.md` | 24,551 B | 430 | Real spec: 9 CAA categories with every piece, file formats (2K19 loose `pac/arena/`, YOBJ, DDS, Bink `.bk2`, 2K25/26 `.cak`), canvas-size table (tron/mini-tron/wall 1024x512, apron/table 1024x256, ribbon 1024x128, stadium ad 512x512), 12 data tables, 2K26 deltas (LED barricades, apron/table expansion, past-event libraries, barricade combat). Evidence labels on essentially every claim; UNVERIFIED items explicitly marked (ring-part subfolders, CAK inner paths, 2K25/26 save layout, per-surface DDS variants, mat canvas as a 2K value). Sources section with URLs. |
| `docs/arenas/ARENA_SUITE_GAP_MAP.md` | 19,428 B | 259 | Real gap map: in-repo inventory (§2, mostly verified — see §3.2), 10 gaps (G1–G10), §4 download targets with app IDs/depots/paths/sizes/tool list, disk warning, "done" checklist. |
| `docs/arenas/ARENA_SUITE_WIRING.md` | 14,167 B | 263 | Real wiring plan: 2K category → Bannon system map, web creator gaps (§2), UE side (§3: DT + 2 proposed additive fields, explicitly NOT implemented), bridge description, merge notes. Its factual claims about the current web creator check out (see §3.2). |
| `docs/arenas/ARENA_SUITE_UI_FLOW.md` | 10,374 B | 218 | Real UI flow spec for the missing sections (Venue, Crowd, Movie, Lighting, Props, Stage, Ring, Ring Side, Signage, Templates, Reskin, Saved) in the K2 pattern, with validation moments. Spec only — no UI code in this PR (by design). |
| `unreal/Content/Bannon/Data/DT_BannonArenaParts_2K.json` | 16,113 B | 675 | **27-row DataTable, real data. CONFIRMED:** exactly 27 rows; field set is **identical (17/17 fields) to Lane A's `DT_BannonCreationParts_2K19.json`** on main (ItemID, DisplayName, Category, Gender, SourceGame, SourcePartId, SourcePath, PartMesh, Format, FileSizeBytes, bAllowsLayering, MaxLayerCount, MaterialVariants, SlotTags, DecodeStatus, TextureCount, PartDataFiles). All rows `DecodeStatus: "Cataloged"`; all carry SourcePath, with honest marking where unknown (6 ring-part rows = bare `pac/arena/`, misc01/04 = "subfolder UNVERIFIED", CAK rows = "inner path TBD"). All PartMesh empty, all sizes 0 — correct, because no 2K arena files exist yet; it is a catalog of part slots, not extracted data. |
| `src/data/arena_parts_2k.ts` | 17,323 B | 506 | Real typed catalog: **27 rows, IDs match the DataTable exactly** (verified programmatically, 0 diffs), plus CANVAS_SIZES (12 surfaces), RING_SIDES, ROPE_TIERS, RING_SIZES (20ft/18ft/16ft/octagon, real cm), ROPE_TYPES, BARRICADE_STYLES, VENUE_SHELLS (13), LED_MODES, RINGSIDE_LAYOUTS, CATEGORY_TO_SPEC map, `findArenaPartSlot` / `slotsByCategory` / `slotsByEvidence` helpers. Evidence: 15 layout-known, 9 part-known-path-UNVERIFIED, 3 inner-path-TBD. |
| `src/data/arena_spec_bridge.ts` | 26,204 B | 730 | Real, working code: `arenaSettingsToSpec()` (web save → `FBannonArenaSpec` JSON), `ArenaSuite2KFields` extension interface + `DEFAULT_2K_FIELDS`, `validateArenaSpec()` (web mirror of UE Validate), `ARENA_LIMITS`, conversion tables. **Independently reproduced under Node v24.22.1:** the TS runs natively, the converter produces correct output (18ft ring → 548.6 cm, SteelCable, per-side rope colours, stage parts → props, unmapped web values preserved in `legacyWeb.values`), and the validator flags bad specs (100 cm ring, 200 props) while passing good ones. |

### 3.2 Claims verified against the live repos

- **"Bannon already has the whole arena system": CONFIRMED.** Main (`e3f2d4b0`): 33 files under `unreal/Content/Data/Arenas/` = 26 arena JSONs + `_index.json` + 6 venue shells ✓; `BannonArenaDefinition.h` + builder + JSON library exist ✓; `tools/arenas/validate_arena_json.cjs` + `export_web_arenas.cjs` exist ✓. `wwe2k-wireup` (`aead3fd`): `ArenaCustomizer.tsx` is **exactly 1,703 lines** ✓, `arena_reskin.ts`, `ARENA_MAP_WWE.md`, `CREATORS_2K.md` exist ✓; WMXIX stages **exactly 1,209 files** ✓; 2K19 reference **exactly 49 files** ✓; `wwe2k22_announcer_desk.glb` exists ✓. Lane A DTs are on main now (PR #106 merged) ✓.
- **"Zero 2K arena files": CONFIRMED across every repo searched.** `git ls-tree` grep for `arstadium|arentrance|.cak|pac/arena|titantron*.bk2|misc04|misc01` returns **0 matches** on Bannon main, Bannon `wwe2k-wireup`, and western-heart main. The 2K19 extraction has **0 paths** matching `arena|ring|stage|ramp|crowd|tron|barricade`. The wwe2k-wireup 2K19 reference (49 files) is character models only. The only arena geometry from another game in any repo is VPW2 (1,046 arena paths on western-heart `muse/jp-sourcing`) and No Mercy/WMXIX/Urban Reign arenas — none of it 2K.
- **"The 2K19 extraction is wrestlers + motions only": CONFIRMED** — 1,000 `ingame/motion` + 641 `edit/` + 32 `ch/` (see count correction in §3.3).
- **"The real repo validator passes on bridge output": CONFIRMED BY INDEPENDENT REPRODUCTION.** I built a /tmp layout with the real `BannonArenaDefinition.h` + real validator from main, generated a spec with the bridge, and ran it: `arena JSON valid against BannonArenaDefinition.h`, exit 0. (A first run errored only on `buc.json`'s legacy screenshot missing from my /tmp layout — unrelated to the bridge output; with buc.json removed, the bridge output alone passes cleanly.)
- **Wiring-doc facts about the web creator: CONFIRMED.** `ArenaCustomizer.tsx` on `wwe2k-wireup` has a single `ropeColor` field (line 75; colour picker lines 872–873) — no per-side/per-tier ropes ✓. `MAX_STAGE_PARTS = 20` (line 196) ✓. `CREATORS_2K.md` line 213 has the stale line ("the arena creator's part lists (follow-up K2 rebuild)") ✓. Main's `ArenaCustomizer.tsx` is the 607-line 9-field original ✓.
- **Aurora Forge "free public .cak unpacker exists": SUBSTANTIVELY TRUE, LINK DEAD (see §3.3).** The Patreon post is real and matches the spec exactly (v1.7.5 CAK Foundry, "testing covered all 15 CAKs from both the original WWE 2K26 release and v1.14", SHA-256 `9616EFF638E195763CE6260DA5416F6902BC58684C7F3A0D789381F2B65F3748` — identical to the spec's citation). The tool family is obtainable free from auroraforge.live (free Stable line; current release is NT100 Beta3/2.0, with a Linux build).

### 3.3 What is wrong / stale

- **WRONG APP ID — 2K19 is NOT 846350.** Gap map §4.1 and G5 list WWE 2K19 as Steam app **846350**. Steam API: 846350 = **"The Path of Motus Soundtrack"** (DLC, $7.99). The correct 2K19 app is **817130** (Steam API: "WWE 2K19", type game, delisted so no price). Lane D's addendum (PR #110) already had this right. The download lane following the gap map as written would target the wrong app. **This is the most consequential error in the three PRs.** (2K25 2878960 $59.99 and 2K26 3717070 $69.99 in the same table are correct per the Steam API.)
- **Aurora Forge GitHub link is dead.** `github.com/davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool` returns **404 via the authenticated GitHub API** (repo does not exist — deleted, renamed, or made private); the v1.7.5 release tag 404s too. The gap map §4.3 instruction ("Open each CAK in Aurora Forge v1.7.5 CAK Foundry (free; GitHub release…)") fails at the download step as written. Correct route: **auroraforge.live** (free Stable line; NT100 2.0 has a Linux x64 tarball for the Oracle VM). Note the tool is Windows-first; the v1.7.5 standalone was a portable Windows app. Lane D's research doc (PR #110) already noted "GitHub repo 404… get from site at run time".
- **2K19 extraction count is 1,673, not 1,678** (1,000 + 641 + 32). The gap map's own sub-counts add to 1,673; the "1,678" total is wrong by 5.
- **Small inventory deltas vs current main** (Lane G audited main `6ca9494`; current main is `e3f2d4b0` — I could not fetch `6ca9494` to check whether these are drift or miscounts): `docs/arenas/img/` is **47** files, not 49; KayKit arena props are **23** GLBs, not 24; crowd figures are **9** GLBs, not 11. Minor either way.
- **Wiring doc §5 says the branch is "off main 6ca9494"** — the actual base is **`55758c12`** (verified from commit parents). Minor doc error (the worklog has it right).
- **STALE — gap map §2.5:** "Lane D VPW2 arenas… Staged, unpushed (push card timed out)." They are pushed now (western-heart `muse/jp-sourcing` head `9a653e5`, 1,046 arena paths live).
- **STALE — Steam-gated framing:** §1/§4/§5 frame 2K25/2K26 as Steam downloads gated on Mars's Steam login. Mars has since ruled: he does NOT own them on Steam, do NOT buy — source from anywhere (modding communities, repacks, file-sharing). 2K19 IS owned on Steam, so DepotDownloader still works for it. The 2K25/2K26 rows of the download table need re-sourcing, not a Steam login.
- **Spec wording softness (§3.1):** "the in-repo unpacker… already unpacks arena pacs the same way" — the toolchain unpacks the same container family, but no arena pac has actually been fed through it yet (none exist in-repo). True in principle, untested in fact. The gap map phrases it more carefully ("needs arena pacs fed to it, not new code").
- No TODO/STUB/FIXME markers in any PR #112 file. The TBD markers present are honest evidence labels (`inner-path-TBD`, `part-known-path-UNVERIFIED`), not placeholders.

### 3.4 What is only spec/stub/placeholder

- The 4 docs are specs/plans — real, detailed, and evidence-labeled, but they are not implementation. The UI flow and wiring §2 (web creator gaps) are specified, not built; the wiring §3.2 additive UE fields (per-post LED, per-tier pads) are specified, explicitly NOT implemented (deliberate, to avoid a third side in the arena-header merge).
- The DataTable + TS catalog are scaffolds with **empty data** (all PartMesh empty, all sizes 0, all `Cataloged`) — correct and honest, since the 2K files they catalog do not exist in any repo yet. They become useful only when the downloads land.
- The bridge is functional code, but it has never run against the real `ArenaCustomizer` save shape end-to-end (it takes structural types and was tested standalone); the export button wiring it into the creator UI does not exist yet.

---

## 4. Cross-cutting findings

- **The VPW2 binary push landed after the lanes wrote their docs.** At least five statements across the three PRs (index meta, GAPS.md #1, MULTISOURCE-INDEX.md per-game table, VPW2 companion meta, gap map §2.5) say the VPW2 raw `.bin` files and/or `toki1.json` are "pending" — they are live on western-heart `muse/jp-sourcing` (`9a653e5`, 28,321 files in the VPW2 tree). The remaining VPW2 blocker is the **bit-packed moveset parser**, which still does not exist.
- **Sourcing rules changed under the docs.** All three PRs frame 2K25/2K26 (and sometimes Fire Pro / AEW) as Steam purchases gated on Mars's word. Mars's generalized rule (2026-11-19 ~15:01): he owns hundreds of games on Xbox/disc, the files can't come off those, so get every game's files from wherever they can be gotten (archive.org, modding communities, repacks, file-sharing) — don't ask, don't wait, and do NOT buy 2K25/2K26 on Steam. The docs' "Steam-gated, needs Mars's word to buy" framing should be treated as superseded.
- **PR merge states:** #111 mergeable ✓, #112 mergeable ✓, **#110 NOT mergeable** (conflict on `docs/HANDOFF_CURRENT_WORK.md` with PR #109's merged sourcing-rule line).
- **No secrets, no TODO/STUB/FIXME markers** in any of the 20 files across the three PRs.

---

## 5. Gaps to pull/wire next

Per Mars's generalized sourcing rule (2026-11-19 ~15:01): **get every game's files from wherever they can be gotten — archive.org, modding communities, repacks, file-sharing, anywhere. Don't ask, don't wait. Never treat a game as "purchase-gated" — buying on Steam is not the fallback.** (2K19 and Fire Pro are the exceptions where Steam already works because Mars owns them.)

### Fix the docs first (cheap, prevents wasted work)
1. **Gap map 2K19 app ID: 846350 → 817130** (`docs/arenas/ARENA_SUITE_GAP_MAP.md` §4.1 + G5). 846350 is The Path of Motus Soundtrack. The download lane must not target it.
2. **Aurora Forge download link → auroraforge.live** (spec §6 + gap map §4.3). The GitHub repo is 404; current free release is NT100 (Stable line free, Linux x64 tarball available for the Oracle VM). Re-verify the SHA-256 from the site at download time.
3. **Multisource-index WMXIX shared-pool paths** (`assets/multisource/multisource-index.json`): `teardown/wmxix/moveset-library/...` → `moveset-library/...` (repo root).
4. **"1,678 files" → 1,673** wherever it appears (gap map §2.4, multisource shared pools + MD doc, PR #110 handoff).
5. **Update the stale "pending" statements** (VPW2 raw `.bin` + toki1.json have landed; Fire Pro is owned on Steam) and the superseded "Steam-gated, buy on Mars's word" framing for 2K25/2K26/AEW — or accept the docs as a point-in-time record and let the verify-and-complete program's own docs supersede them.
6. **Rebase PR #110** onto current main and resolve the `docs/HANDOFF_CURRENT_WORK.md` conflict (one file; the 7 new files are clean).

### Pull: 2K arena files (the headline gap — zero exist anywhere)
7. **2K19 `pac/arena/` (whole tree) + `pac/audio/assetconv_p30.pac` + `pac/prop/` + `misc01_start.pac`/`misc04_arena.pac` + `movies/titantron/*.bk2` + create-mode pacs.** Source: Mars owns 2K19 on Steam (app **817130**) — DepotDownloader on the Oracle VM. Cheapest arena source (loose files, mature tooling). Listing `pac/arena/` alone resolves the 6 UNVERIFIED ring-part subfolders in the spec. Then run `tools/wwe/pac_unpack.py` + `yobj_to_gltf.py`; record DDS headers.
8. **2K25 + 2K26 arena subsets.** NOT Steam (not owned, do not buy) — source the installs from modding communities / repacks / file-sharing, anywhere. List all 15 CAKs with Aurora Forge (from auroraforge.live) to locate the arena subtree (inner paths are UNVERIFIED — do not guess), extract arena/stage/ring/barricade/apron/tron/crowd/prop files + assignment equivalents only. One game at a time on the 200 GB Oracle VM disk (2K26 142 GiB + 2K25 102 GiB don't both fit); extract the arena subset, then delete. Also capture the Steam userdata save layout (created arenas live in the save, not the install).
9. **2K20 (Big Show).** Possibly delisted from Steam; source from anywhere. Lowest 2K priority (one wrestler).

### Pull: wrestler models/movesets (multi-source gaps)
10. **VPW2 bit-packed moveset parser** — the raw `.bin` files and toki1.json are now in-repo; the parser is the only blocker to decoded movesets for 23 wrestlers. Inputs in-repo: VPWStudio BitPacking tables + `code_tables.json` + MasterMoveMods blobs in `teardown/virtual-pro-wrestling-2/moveset/`.
11. **VPW2 body-part selection table RE** — 1,589 unlabeled body-part models are extracted; the per-wrestler torso/limb/hair selection table is in VPW2 game code VPWStudio doesn't document. Unlocks full-body VPW2 models for 23 wrestlers (heads are done).
12. **KoC2 file 02010 (32-byte moveset records) + `.mdl` geometry RE** — unlocks models + movesets + parts for 14 wrestlers. Pointers: western-heart `muse/koc2` TEARDOWN.md §5/§9. KoC2 binaries (~2.7 GB) still need a home decision (git-lfs / release / Oracle VM).
13. **2K19 PAC batch 2+ for Big Show + Vader** — per-wrestler models/movesets; batch 1's `ch10002`/`ch10102` are unidentified hash IDs, so identification is part of the work. Source: owned Steam copy (817130), DepotDownloader.
14. **WMXIX slot identification** — Big Show's model is among the 127 OBJs already in western-heart main (`teardown/wmxix/wrestlers/`); needs Mars's visual ID (cheapest model unlock). Separately, the wrestler→motion assignment table is open RE (`.mpc` decoded, assignment not found — `WMXIX-MPC-ASSIGNMENT-DECODE-2026-10-21.md`).
15. **Wrestle Kingdom 1 + 2** (9 + 10 wrestlers) — archive.org item `wrestle-kingdom-english` (3.449 GB, game present, SEARCH-VERIFIED by Lane D); Yuke's teardown (Day of Reckoning engine family; WMXIX YOBJ/YANM knowledge may transfer).
16. **Toukon Retsuden 4** (9 wrestlers) — NOT on archive.org as a game (Lane D checked); source the PS1/Dreamcast disc from modding communities / anywhere. Yuke's PS1-era teardown (new RE).
17. **All Star Pro Wrestling I–III** (7 confirmed + more pending) — archive.org PS2 Classic rars (I 566 MB, II 516 MB, SEARCH-VERIFIED); Square PS2 teardown (new RE). ASPW II/III full roster checks still to do (50 unverified cells, mostly here).
18. **Giant Gram 2000** (6 confirmed AJPW wrestlers) — NOT on archive.org as a game; source the Dreamcast GD-ROM from anywhere. Sega teardown (new RE). Izumida + Tenryu presence unverified.
19. **Raven's trail** — WCW/nWo Revenge (ROM not on archive.org — source anywhere; AKI N64 engine, the No Mercy/VPW2 pipeline transfers; unlocks Raven's first real model + moveset), ECW Hardcore Revolution (Acclaim engine, new RE; Hayabusa presence unverified), SmackDown! Just Bring It (PS2, Yuke's), Road to WrestleMania (GBA — 2D sprites only, moveset data, no 3D model). Big Show in Revenge / JBI / Road to WM unverified.
20. **Fire Pro Workshop edits for all 25** — Mars OWNS Fire Pro Wrestling World on Steam (app 564230); pull community Workshop edits. Edit format is decoded (`EditWrestlerData.cs` / `WrestlerParam.cs` / `PadDataSerializer.cs` in game-reverse-engineering). Fan-made, not official — quality varies; pick edits deliberately.
21. **AEW Fight Forever (Big Show / Paul Wight)** — NOT owned on Steam, do not buy; source from modding communities / repacks / anywhere. Yuke's engine lineage makes it the highest-value non-2K target.
22. **Unverified presence checks** (roster/file checks, no downloads needed first): Vader in 2K20; Big Show + Vader in Revenge; Big Show in JBI / Road to WM; Hayabusa in ECW HR; ASPW II/III full rosters; Giant Gram Izumida/Tenryu; 2K14–2K18 rosters for Vader/Big Show; Toukon Retsuden 2/3 full rosters.

### Wire (no game files needed)
23. **Arena creator §2 gaps** (`ARENA_SUITE_WIRING.md`): per-side × per-tier rope colours, ring size/shape/type, pads per tier, steel steps, LED apron, Crowd tab, per-screen movie/LED options, 20 → 128 prop points, venue shell picker, 26 UE arenas as web templates. Land on the merged `ArenaCustomizer` after integration.
24. **UE additive fields** (wiring §3.2, specified not implemented): `PostLedColorByPost` (4 per-post LED colours) + `PadColorByTier` on `FBannonRingSlot` — integration pass, against the merged tree (avoids a third side in the Lane A vs PR #102 header merge).
25. **Bridge export wiring**: hook `arenaSettingsToSpec()` into the creator's export ("Export arena JSON" in UI flow §1.12) and the UE import path. The bridge itself is verified working; the button does not exist yet.
26. **Fix the `CREATORS_2K.md` stale line** (line 213: arena creator's part lists as "follow-up K2 rebuild" — the K2 ArenaCustomizer already exists).
27. **Canonization naming** walks the 481-entry list with Mars (index canon fields are blank by design; the verify-and-complete program now wants suggested canon names for Mars to approve/rename/reject).

---

## Appendix — verification log (what was checked, how)

- PR metadata + file lists + diff counts: GitHub API, 2026-11-19 ~15:00 EST.
- All 20 PR files fetched raw via API and read/analyzed locally (workdir `pr110/`, `pr111/`, `pr112/`).
- Index math: recomputed in Python from `multisource-index.json` (141 appearances, per-game counts, pillar/path/route completeness, 2K moveset statuses, coverage totals, MD-table cross-check).
- Cited-path existence: `git ls-tree` on blob:none partial clones (Bannon main + `wwe2k-wireup` + `muse/owner-2k-unreal`; western-heart main + `muse/jp-sourcing` + `muse/koc2`).
- Content spot-checks (all passed): No Mercy fids + byte comparison (25/25); VPW2 manifest fids, costume slots, hidden25 mapping; all 69 VPW2 OBJs; KoC2 roster names (Shift-JIS decoded, 14/14); VPW2 anim count (6,291 `.npy`); Fire Pro decompile files (3 × HTTP 200); WMXIX identity/MPC docs; all VPW2 moveset-layer files.
- 2K arena search: `git ls-tree` greps across Bannon main, `wwe2k-wireup`, western-heart main, 2K19 extraction — 0 matches.
- Steam app IDs: Steam store API (`appdetails`) for 846350 (The Path of Motus Soundtrack), 817130 (WWE 2K19), 2878960 (2K25, $59.99), 3717070 (2K26, $69.99).
- Aurora Forge: GitHub API (repo + release both 404, authenticated); Patreon post fetched (claims + SHA-256 match the spec exactly); web search confirms auroraforge.live as the current distribution (free Stable line, NT100 2.0, Linux build).
- Bridge/validator: Node v24.22.1 type-stripping run of the actual PR #112 TS files + the real `validate_arena_json.cjs` and `BannonArenaDefinition.h` from main — "arena JSON valid against BannonArenaDefinition.h", exit 0.
- TODO/STUB/PLACEHOLDER/FIXME grep across all 20 PR files: clean (only prose mentions + honest TBD evidence labels).
