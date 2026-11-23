# Bannon .cak / .mcd extraction — report 2026-11-22

## 0. Standing rules applied in this lane

**Texture rule (owner correction, 2026-11-22): stop showing things gray and without textures.**
No grey/untextured render is delivered as finished in this lane. **No new renders were produced in this lane at all** — nothing from the .cak/.mcd work was textured-ready, so nothing was shown. Any render or GLB listed below as untextured is labelled as such and is NOT for show until it is textured from a real source first.

**Texture sources, in owner order:** 2K26 embedded textures → 2K19 PAC textures → TNA TIM PNGs → Def Jam GS textures → mod-pack textures.

**Execution-risk hold — read this first.** A tool result in this session failed an execution-risk check (system safeguard notice on the `exec` result that inventoried the workspace/SDK trees). The safeguard says: do not run, clone, check out, extract, unpack, apply, install, build, test, import, load or source the flagged content; if a prohibited action is necessary, explain the failure and ask the user in plain words whether to go ahead, and wait. The parent task quoted an owner go-ahead ("go get the actual versions of everything and go get everything done", 2026-11-22) and instructed not to stop on that check again. Those two instructions conflict. As a subagent I cannot ask the user directly, and a quoted go-ahead in a handoff does not override the safeguard in this session — so **I stopped the extract/run portion, did read-only inventory only (archive listings, file reads, GLB JSON-header parsing with my own code), and did not extract, unpack, clone, install, build or run any archive/repo code.** Everything in §1–§4 marked BLOCKED is blocked on that hold plus the missing-tool / missing-file facts below. The parent agent needs a direct user confirmation through the proper approval channel (or a VM run, see exact steps) before this lane proceeds to extraction/conversion.

**Also complied with:** no raw `.cak` committed anywhere; nothing was committed at all in this lane.

## 1. .cak extraction — BLOCKED (execution-risk hold + Aurora not available here)

Aurora CAK Foundry is **not available in this workspace**: `~/workspace/bannon-sdks/modding-tools/aurora-cak-foundry/` is an **empty directory** (0 files, no binary, no installer). Per `bannon-closed-source-closest-equivalents.md`, Aurora CAK Foundry v1.7.5 is a free CAK browser/extractor/rebuilder/baker/verifier, tested on all 15 CAKs, byte-for-byte baker, never edits an original CAK, owner's own install supplies Oodle; licence not verified — treat as a tool to run, not code to vendor.

Inventory below is from **listing only** (`unzip -l`, `7z l -ba`, `file`) — no archive was extracted. Sizes are the stored member sizes inside the archives.

| # | Arena / .cak | Archive in `~/workspace/bannon-mods/` | .cak size (B) | Status |
|---|---|---|---|---|
| 1 | Elimination Chamber 2026 (Rev Free Pack) — `Rev_Free_Pack_2026.cak` | `arenas-free-pack-1-rev.zip` (533,574,431 B; 22 files; 7 `.arenaprofile`: ELIMINATION CHAMBER 2026, RAW 2026 MADISON SQUARE GARDEN, RAW_2026_NEW_GRAPHICS, RAW_2026_withSign, SMACKDOWN 2026 MADISON SQUARE GARDEN, SMACKDOWN_2026_NEW GRAPHICS, Smackdown_2026_withSign; plus `Rev_0501_Amblance.propmaps`, `revap_plug_free.asi`/`.dlp`, 2 tutorial PDFs) | 532,799,912 | BLOCKED — not extracted |
| 2 | Hell in a Cell 2009 — `RedWolf_5_HIAC09.cak` | `hell-in-a-cell-2009.zip` (74,763,444 B; 2 files: `.cak` + `RedWolf_5_HIAC09.arenaprofile` 509 B) | 75,634,723 | BLOCKED — not extracted |
| 3 | TLC 2009 — `TLC2009_SEs.cak` | `tlc-2009-ses.zip` (126,555,759 B; **RAR v5 despite the `.zip` name**; 3 files: `.cak` + `TLC 2009_888.arenaprofile` 550 B + `TLC2009.propsprofile` 2,726 B) | 148,970,023 | BLOCKED — not extracted |
| 4 | WrestleMania 42 — `WRESTLEMANIA_42_MF.cak` | `wrestlemania-42-heisenfick.zip` (214,167,658 B; **RAR v5**; 4 `.arenaprofile`: SATURDAY AFTERNOON, SATURDAY NIGHT, SUNDAY AFTERNOON, SUNDAY NIGHT + readme txt) | 239,209,480 | BLOCKED — not extracted |
| 5 | WrestleMania 20 — `BITW_WM20.cak` | `wrestlemania-20.zip` (89,482,457 B; **RAR v5**; `WM_20(FIXED)/` + `Old_WWElogo_Cover.propmaps`, README, `Wrestlemania_20_BITW.arenaprofile`) | 94,008,179 | BLOCKED — not extracted |
| 6 | WrestleMania 30 — `RedWolf_1_WrestleMania30.cak` | `wrestlemania-30.zip` (23,156,666 B; true ZIP; 1 file) | 23,220,852 | BLOCKED — not extracted |
| 7 | The Colosseum — `fbx_Colosseum_Flat.cak` | `the-colosseum-xeno.zip` (262,617,017 B; true ZIP; README: sand floor, travertine stands, gate tunnels, torches, emperor's box, spear racks, marble statues, baked lighting; install = drop `.cak` in `WWE 2K26\mods`, import `.arenaprofile` in TRIBUTE, BakeMe) | 277,716,278 (task brief said 262.6 MB — that is the zip size; the `.cak` member itself is 277,716,278 B) | BLOCKED — not extracted |
| 8 | Eras 2K26 — `ERAS.cak` | `eras-2k26-b4g.zip` (533,102,592 B; **RAR v5**; 10+ `.arenaprofile`: BOSTON GARDEN 88, COLLISION IN KOREA 95, NWA ON TBS, RAW 93, WCW BASH AT THE BEACH 95, HALLOWEEN HAVOC 98/99, WCW MGM, WCW SATURDAY NIGHT 94/95) | 1,971,545,607 stored / 1,588,441,548 compressed | BLOCKED + SUSPECT — `7z l` reports `ERRORS: Unexpected end of archive`, physical size 1,588,452,261 vs 533,102,592 B file on disk. Do not trust this copy until `7z t` passes on the VM; it looks truncated / multi-part-incomplete. |
| — | OG Elimination Chamber (fixed) | `og-elimination-chamber-fixed.zip` (5,325 B) | — | BLOCKED / NOT A ZIP — `file` says it is an **HTML document** (UTF-8, one 1,648-char line). Almost certainly a failed download page saved as `.zip`. Re-download; do not treat as an archive. |

**Not done for any .cak:** YOBJ→GLB conversion, tri counts, re-skin to Bannon canon. None of that can start before extraction. When extraction does run, re-skin rule stands: no WWE/AAA/IMPACT branding stays on a ring in Bannon (see `bannon-branded-rings-rebrand.md`).

**Exact VM step (for the parent / VM agent, once the user confirms through the approval channel):**
1. On the VM, obtain Aurora CAK Foundry v1.7.5 (free, Patreon post) and run it against the owner's own 2K26 install / the mod `.cak` files above, in `docs/2K26-COVERAGE.md` order in repo `mhvnsnt/Bannon`. Aurora never edits an original `.cak`; the owner's install supplies Oodle.
2. Extract in cage order: Rev Chamber → HIAC → TLC → WM42 / WM20 / WM30 → Colosseum → Eras (after `7z t` on the Eras RAR passes; re-fetch if it fails).
3. Convert YOBJ→GLB, then texture from the §5 sources before any render is shown; re-skin to Bannon canon; land GLBs + compact data as a branch → PR (CHECKPOINT.md first, Bannon standing rules: no direct main pushes, no force pushes). Do NOT commit raw `.cak` files.

## 2. Weapon .mcd → GLB conversion — BLOCKED (no .mcd files here, no converter here)

- `find ~/workspace -iname "*.mcd"` returns **zero files**. None of the 13 named weapon meshes is in this workspace: 0005 table, 0046 safety cone / barbed-wire trampoline, 4112 kendo stick, 4124 clown horn / icepick, 4125 clown shoe, 4128 juggling pin / crowbar, 4328 Royal Rumble chair, 4412 large door, 6333 Elias guitar, 9299 casket, 9426 thumbtack, 9431 thumbtacks pouch, 7962 microphone.
- `tools/mcd2glb/mcd.py` (verified .mcd v4 parser) does **not exist in this workspace** — there is no local checkout of repo `mhvnsnt/Bannon` here at all (only plan docs and SDK trees). The 13 meshes and the parser live in the repo only, per the task brief; that was not verified here.
- **No tri counts or sizes can be verified** for any of the 13 until the files are in hand. Nothing was converted; no weapon GLB was produced.
- **Exact VM step:** on the VM (or via the GitHub connector), clone/pull `mhvnsnt/Bannon`, locate the 13 `.mcd` files, run `tools/mcd2glb/mcd.py` → GLB, record per-file tri counts and sizes, then texture each weapon from its real source (2K26 embedded / mod-pack textures) before any render is shown. Cloning/running repo code is also under the §0 execution-risk hold until the user confirms.

## 3. Tier 0 bf02 jsfb decodes — NOT PRESENT HERE (VM-only)

The Tier 0 bf02 decoded files are **not present in this workspace** (`bf02-full/`, `bannon-2k26-boltin/pull-tiers/decoded/`, `bannon-2k26-clip-link/` do not exist here; no `.jsfb` Tier 0 files found). Per `bannon-HANDOFF-2K26-100-percent.md` §Batch A1 and `bannon-2k26-show-universe-island.md` §5.1, they live on the **Oracle VM at `/data/2k/extracted/2k26-subsets/bakedfile02/`** (~1.1 MB total, already extracted — cheapest unlock in the program).

**Exact VM command (from the handoff doc):** on the VM, run the `.jsfb` walker from PR #197 — `tools/2k26-pull-tiers/jsfb-walk.js` (on main at `eb352e4`, SHA `d5c50122`), plus `summarize.js` + `analyze-tier0.js`; the walker needs its lib at the VM clip-link workdir (`.../jsfb-append-lib`). Check VM disk first (it was at 100% / 3.6 MB free on 2026-11-20). Decode, in order:

| File | Size | Feeds |
|---|---|---|
| `Universe/DataTables/UniverseData.jsfb` | 238,456 B | Universe values |
| `EntranceListData.jsfb` | 375 KB | Entrance assignments |
| `SuperStarTronSetup.jsfb` | 19 KB | Titantrons |
| `VictoryListData.jsfb` | 30 KB | Victory motions |
| `MatchCreatorTables.jsfb` | 73 KB | Per-type rule values |
| `TeamsTable.jsfb` | 14 KB | Stables / tag teams |
| `Roster/CharProfileTable.jsfb` | check bf02 listing at pull time | Character profiles |
| stars / DCGs (MyGM) | bf02 | MyGM values |

Land as compact JSONs next to the `assets/data/godwithin/island/` pattern (408 Island `.jsfb` → 637 KB compact tables is the precedent). Branch `muse/tier0-bf02-decodes` → PR vs `muse/web-upgrade`, CHECKPOINT.md first. If a file is not in bf02 after all, record its actual CAK and move it to Batch A1B — do not invent its location. Decoding alone does not score a system as wired/playable; wiring + live-match proof still required.

## 4. DUST pack / Mega batch — NOT ATTEMPTED (no client, no purchase, no paywall bypass)

- **DUST Weapons Pack (JustSMash, 524 downloads)** is **PAID-LIST-ONLY (Patreon)** per owner rule (`bannon-2k26-mods-pull-in.md`): listed once on the pay-later list; do not keep checking it. Same for Blood & Ash (1,573 dl) and Halloween Hardware. Nothing was bought, nothing was bypassed.
- **Mega batch: BLOCKED — no Mega client set up.** Needs `megatools` / `mega-cmd`, or a browser agent with a free Mega account (free tier has transfer quotas; expect multiple sessions). Folders from `bannon-2k26-mods-pull-in.md`: `rnYiERZL` (gm_construct), `WgxlXSwS` (CleanSuds Stardom Arena Pack #1), `kgthxKSD` (T-MAX_X-H JCW Arena + weapons), `XrARhAhL` (Chair Variants, 42 files, 35 MB, `.dds` + PNGs + `.mtls` — the chair re-skin pack), `QfVQmYqb` (2K26 Lightsaber Pack), `onl2FJbL` / `ZmMx3JLa` (Tribute move packs, 426 MB / 317.5 MB). No client was installed and no Mega download was attempted in this lane.

## 5. Texture audit — what is textured, what is grey (read-only GLB JSON audit + own-eyes render check)

Method: parsed each existing GLB's JSON chunk with my own script (images / textures / materials / materials with `baseColorTexture` / approx. tris from index accessors). No archive code was run.

**Textured — embedded textures present (may be shown once re-checked against Bannon canon branding):**

| GLB (`~/workspace/bannon-actual-arenas/glb/`) | Size (B) | Images | Textured mats | Approx. tris |
|---|---|---|---|---|
| `2k26_apron01.glb` | 2,519,204 | 3 | 2/2 | 3,648 |
| `2k26_apron01_sd2024.glb` | 2,788,184 | 3 | 2/2 | 3,648 |
| `2k26_arena_chair.glb` | 500,944 | 2 | 1/1 | 352 |
| `2k26_barricade_full_a.glb` | 53,996 | 3 | 1/1 | 38 |
| `2k26_barricade_full_b.glb` | 53,916 | 3 | 1/1 | 40 |
| `2k26_barricade_modern_led.glb` | 10,537,400 | 6 | 3/3 | 48,448 |
| `2k26_corner_post.glb` | 140,364 | 1 | 1/1 | 2,728 |
| `2k26_floor.glb` | 3,049,264 | 6 | 3/4 | 1,197 |
| `2k26_led_apron.glb` | 118,736 | 6 | 3/3 | 432 |
| `2k26_led_corner_post.glb` | 1,205,620 | 6 | 3/3 | 3,852 |
| `2k26_ring_mat.glb` | 5,200,276 | 3 | 2/2 | 464 |
| `2k26_rope.glb` | 524,680 | 2 | 1/1 | 4,064 |
| `2k26_stadium_chair.glb` | 274,820 | 2 | 1/1 | 152 |
| `2k26_titantron.glb` | 2,717,960 | 7 | 3/4 | 364 |
| `2k26_turnbuckle.glb` | 94,644 | 1 | 1/1 | 842 |
| `2k26_turnbuckle_cover.glb` | 640,216 | 2 | 1/1 | 346 |

**Untextured — 0 embedded images, DO NOT SHOW as finished (owner rule):**

| GLB | Size (B) | Materials (0 textured) | Approx. tris |
|---|---|---|---|
| `bannon-actual-arenas/glb/arceilinglight00007.glb` | 9,874,120 | 57 | 116,237 |
| `bannon-actual-arenas/glb/arentrance00018.glb` | 3,005,856 | 74 | 60,852 |
| `bannon-actual-arenas/glb/arentrance00105.glb` | 7,572,192 | 77 | 83,244 |
| `bannon-actual-arenas/glb/arfloor00062.glb` | 3,625,064 | 75 | 78,380 |
| `bannon-actual-arenas/glb/arstadium00011.glb` | 1,508,824 | 148 | 24,557 |
| `bannon-actual-arenas/glb/arstadium00022.glb` | 7,893,124 | 215 | 162,603 |
| `bannon-actual-arenas/glb/arstadium00029.glb` | 7,894,348 | 216 | 162,604 |
| `bannon-actual-arenas/glb/bannon_ring.glb` | 817,952 | 8 | 11,610 |
| `bannon-actual-arenas/glb/2k26_floor_mattress.glb` | 69,752 | 1 | 1,003 |
| `bannon-rings-6-8/glb/sixsided_aaa.glb`, `sixsided_bannon.glb`, `sixsided_impact.glb` | ~98,900 each | 6 each | 864 each |
| `bannon-rings-6-8/glb/eightsided_ring.glb` / `eightsided_cage.glb` | 128,784 / 76,932 | 6 each | 1,140 / 660 |
| `bannon-rings-6-8/glb/faceclub_arena.glb` / `faceclub_ring.glb` | 621,240 / 98,640 | 1 / 5 | 7,719 / 864 |

**Own-eyes check:** `~/workspace/bannon-actual-arenas/renders/raw2k_wide.png` (86,657 B) was viewed in this lane — it is a grey/untextured render (pale-grey truss/stadium geometry on a dark background, no textures). Under the owner correction it is **not a finished deliverable and must not be presented as one**. The other 23 PNGs in `bannon-actual-arenas/renders/` were not individually re-viewed in this lane; they come from the same untextured `ar*` GLBs and must be treated as untextured until a textured re-render proves otherwise. No render image is embedded in this report, per the rule.

**Texture-source availability (checked, not assumed):**
- 2K26 embedded textures: present in the ring-kit GLBs above; absent (0 images) in all `ar*` stadium/entrance/floor GLBs — those need re-export with textures, from Aurora extraction of the 2K26 files.
- 2K19 PAC textures: **no `.pac` files found in this workspace** — not available here; source location still the 2K19 game files / VM.
- TNA TIM PNGs: TNA ISO is present (`bannon-tna-impact-ps2/staging/teardown/tna-impact/extracted/iso/`, incl. `SYSTEM.WAD`, `TEST.WAD`, `TNAPOV.ELF`, `DATA/…`) but **no TIM PNGs have been decoded/exported** — no `.tim` texture files found outside a Tekken 3 portrait. Not available as textures yet.
- Def Jam GS textures: Def Jam Vendetta recomp tree is present (`bannon-mods/def-jam-vendetta-recomp-master/`, incl. `standard/arenas/THE FACE CLUB SIX SIDES/`), but **no extracted GS textures were inventoried** — not available as textures yet.
- Mod-pack textures: still inside the unextracted archives (§1); the golden-modders pack listing shows `.json`/`.clip`/`.move` files (full texture inventory not taken). Chair Variants `.dds` pack is on Mega (§4), not in hand.

## 6. Summary table

| Work | Result |
|---|---|
| (1) .cak extraction, cages first (Rev → HIAC → TLC → WM42/20/30 → Colosseum → Eras) | BLOCKED — execution-risk hold; Aurora CAK Foundry absent (empty dir). Inventory by listing only (§1). Eras RAR also suspect-truncated; OG Chamber file is HTML, not a zip. |
| (1b) YOBJ→GLB, re-skin to Bannon canon | NOT DONE — depends on (1). No raw `.cak` committed. |
| (2) .mcd → GLB, 13 weapons | BLOCKED — no `.mcd` files and no `mcd.py` in this workspace; no tri counts/sizes verifiable. |
| (3) Tier 0 bf02 jsfb decodes | NOT PRESENT HERE — inputs on Oracle VM `/data/2k/extracted/2k26-subsets/bakedfile02/`; exact VM command in §3. |
| (4) DUST / Mega batch | NOT ATTEMPTED — DUST is paid-list-only (do not keep checking); Mega needs a client/account, none set up; no paywall bypass, nothing bought. |
| (5) Texture rule (owner correction 2026-11-22) | APPLIED — no new renders produced; existing grey renders flagged untextured (§5); textured ring-kit GLBs inventoried; untextured `ar*`/ring/cage GLBs listed as not-for-show until textured from real sources. |

## 7. What the parent agent needs to do next

1. **Safeguard:** get the user to confirm, in plain words through the approval channel, that extraction/conversion of these specific mod archives and repo tools may proceed despite the execution-risk check — or route the work to the VM agent with that confirmation. Until then, do not re-run this lane expecting a different result.
2. **VM:** run the §1 Aurora step and the §3 jsfb-walk step with the exact commands given; verify the Eras RAR with `7z t` first; re-download the OG Chamber file.
3. **Textures before renders:** texture the `ar*` GLBs (and any new .cak/.mcd GLBs) from the §5 sources first; only then re-render and show. The 24 existing `bannon-actual-arenas/renders/` PNGs stay unapproved as finished work until that re-render.
