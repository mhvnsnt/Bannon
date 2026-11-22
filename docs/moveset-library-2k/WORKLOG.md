# Moveset Library 2K — WORKLOG

Task (Mars, 2026-11-20 ~08:59 EST): WWE 2K moveset library study + movesets for the 3 Pancrase guys.
Workdir: `~/workspace/moveset-library-2k/`. Parent: arcade side chat (Bannon Arcade).
Rule: PRE-MADE PARTS FIRST (`~/workspace/custom-skills/pre_made_parts_first/SKILL.md`).
Never commit ROMs/ISOs/whole-game binaries to any repo. No pushes (parent handles them).

## Survey (2026-11-20, parent subagent, before spawning children)

### VM /data/2k (Oracle VM, 132.145.194.139; disk 14 GB free — TIGHT)
- `downloads/` 110G: `2k26/`, `2k26fg/`, `wwe2k25-fitgirl-v128/` (full game installs/repacks).
- `extracted/` 2.7G: `2k26-subsets/` — bakedfile01/02/03/50/52 catalogs (`bakedfileXX-catalog.json.gz`) + extracted trees with `Animation/`, `Arena/`, `Roster/`, `Characters/`, `CAS/`, `Gameplay/`, **`MoveData/` (in bakedfile02)**, `Sdb/`, etc. File types: 4849 `.jsfb`, 1109 `.dds`, 483 `.jmtl`, 157 `.mcd`, 155 `.adefs`, 147 `.clips`, 88 `.mtls`, 59 `.ycl`, 19 `.hkt`, 12 `.sdb`, 6 `.idx`, 6 `.bdy`, 1 `.cak`.
- `tools/` 554M: AuroraForge-NT100-2.2.19-Linux-x64.tar.gz (321 MB), cak-foundry-src.zip, cak-src/, cak-helper-bin/, SOURCE-INDEX.json, fg-setup/, wine-tools/, srep-stock/.
- No moveset/datatable-named files at depth 4 — the data lives under `extracted/2k26-subsets/bakedfile02/MoveData/` and the catalogs.

### Local Bannon lanes (~/workspace/bannon-verify-and-complete/lanes/)
- `audit-2k/AUDIT_2K.md` — 2K audit doc.
- `w4-2k19/W4_2K19.md` + `bannon-2k19-docs/` + `wh-tools-wwe/` + yanm decode tools — 2K19 work.
- `moves-k1/K1_AKI_IK.md` + build scripts — K1 move study (No Mercy 1,626 base moves; VPW2 2,543; "2K DataTable thin").
- `sourcing-2k25-2k26/` — 2K25/2K26 sourcing lane.
- `moves-m1..m5`, `naming-n1` (143 collisions fixed), `audit-arena/pr111/multisource-index.json` (mentions Fire Pro).
- No local Fire Pro extraction found; no KoC Red/Green extraction found.

### The 3 Pancrase guys — VPW2 movesets IN HAND (~/workspace/koc2-vpw2-moveside/side-by-side.json)
- Masakatsu Funaki: VPW2 slot 85, style 'shoot', 107 moves total, 40 named distinct. Special grapples: Jumping Cross Heel Hold, Spiral Bomb, Standing Achilles Hold.
- Minoru Suzuki: VPW2 slot 87, style 'shoot', 107 moves, 40 named distinct. Special grapples: Standing Achilles Hold, Takedown to Ultimate Punching.
- Yoshiki Takahashi: VPW2 slot 86, style 'shoot', 107 moves, 41 named distinct. Special grapples: Jumping Cross Heel Hold, Standing Achilles Hold.
- All three: NO KoC2 moveset (Pancrase roster cut late in KoC2's development).
- CAREFUL: Masakatsu Funaki (Pancrase) is NOT Shoichi Funaki (WWE cruiserweight).

### Naming (Mars, 2026-11-20 ~08:59)
- Collisions disambiguated by source game: "KoC2 Elbow" / "VPW2 Elbow", numbered "KoC2 Elbow 2" if needed. No two moves share a display name.
- Prior N1 rule used source game in parentheses — Mars's latest (prefix style) governs the 2K library spec; note the difference.

## Children spawned (2026-11-20)
- Child A (2K spec): hunt 2K moveset docs/tools + study /data/2k + Bannon lane 2K work → SPEC.md draft. Own log: `work/WORKLOG-2k-spec.md`.
- Child B (Pancrase): verify appearances (Fire Pro World, KoC Red Pancrase disc, others) + pull/build 3 movesets with sources. Own log: `pancrase/WORKLOG.md`.

## Status
- [x] SPEC.md (Child A) — DONE + VERIFIED 2026-11-20 ~09:31: 791 lines, 52,634 B. Headline: CAMMoveData 14,999 records × 56 fields, 8,167 move IDs; CharMoveSetDataTable 673 wrestlers × 358 slots (65.1% fill, 99.3% ID-join verified); .jsfb = Google FlatBuffers (decoded from scratch — no pre-made part covers them); 358-slot layout data-derived; naming = Mars's prefix rule (supersedes N1 parentheses for the 2K library); decision: keep Bannon's 109-slot curated view, add 358 as underlying model, do NOT renumber. Supporting data verified: work/vm-data/cam_moves.json (note: under vm-data/, not work/ root as the handoff said), work/cam_move_names.json (8,084 IDs), jsfb_walk.py + jsfb_stage2/3/4.py, moveset2k.ts, sources/2k/. 12 gaps in SPEC §5 (biggest: damage numbers un-pulled, official slot labels in un-pulled UI files, 43% of move DB unnamed/TBD, move→clip linkage needs Aurora Animation Toolchain source, 2K26 v1.20 needs browser route).
- [x] 3 Pancrase movesets in 2K-style format — DONE + VERIFIED 2026-11-20 ~09:57 (Child B, already reshaped to SPEC §4 by the child; parent verified counts/structure/M1 identity). funaki.json 51 moves (VPW2 43 / KoC Red 6 / WK2 2), suzuki.json 49 (VPW2 43 / KoC Red 4 / WK2 2), takahashi.json 50 (VPW2 44 / KoC Red 6); 38 slotted each; built_moves [] (nothing invented). M1 enrichment verified: slot 85 = toshikatsu_uraki.json = Funaki, 86 = yoshinobu_takihashi.json = Takahashi, 87 = hikaru_susaki.json = Suzuki (slots + 107-move totals match side-by-side.json exactly). KoC Red full pull BLOCKED ON DISK (5 attempts; see Flags). Fire Pro Wrestling Returns defaults: no extraction route (freem's tools read edit wrestlers from saves only).
- [x] Final report to parent — sent 2026-11-20 ~09:57.

## Flags
- VM DISK 100% FULL (1.2 GB free as of ~09:30, per Child A) — blocks all further CAK extraction (SPEC gaps G1/G2/G9). Disk warning sent to Child B: do NOT download KoC Red to the VM; download locally instead (local disk 49 GB free). Parent/coordinator disk relief needed.
- LOCAL QUOTA (new finding, Child B): local df shows 48G free, but a disk quota trips intermittently at ~0–30 MB headroom (EDQUOT after +29 MB; background downloads SIGTERM-killed at ~180s dispatch timeout; /tmp tmpfs only 512M). Other lanes' dirs dominate local disk: koc2-english 47G, unreal-engine 42G (untouched). KoC Red pull needs ~6.7 GB peak — retry recipe in pancrase/WORKLOG.md + pancrase-SOURCES.md.
- MEMORY CORRECTION (Child A, verified by find on VM): 157 .mcd files exist in the extracted subsets incl. character baseModel.mcd + Attire.mcd — the stale line "2K26: 6 of 14 CAKs done, 22 wrestlers' TEXTURES only — NO model geometry yet" is wrong.
- BANNON IS 3D (Mars ~09:14, from MEMORY.md): 2D games (Fire Pro etc.) contribute DATA (movesets, lists, logic, params), NOT animations. Frames Child B's Fire Pro work: moveset data is the deliverable, sprites don't convert.
- Bannon PR #165 landed ~09:27 (1,515 distinct moves: 560 VPW2 + 955 KoC2) — SPEC §2 notes it as a subset of the full universes, to reconcile at library build, not duplicate.
- REPO SWEEP (Mars ~09:44): everything off local disk into repos as branches + PRs. This job's outputs are staged and ready for the sweep (see final report for exact paths/sizes). No pushes made by this job.
