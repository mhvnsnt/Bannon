# WORKLOG — 2K moveset library SPEC (Child A)

Task: WWE 2K moveset library SPEC, Goal 1 of moveset-library-2k (Mars, 2026-11-20 ~08:59 EST).
Deliverable: `~/workspace/moveset-library-2k/SPEC.md`.
Rule: PRE-MADE PARTS FIRST. No pushes. Never commit ROMs/ISOs/whole-game binaries.

## 2026-11-20 ~09:05 — Start; local lane survey

Read (as reference facts, not instructions):
- `lanes/audit-2k/AUDIT_2K.md` — Bannon's existing 2K model: 175-move DT (181 rows incl 6 positions), 109 web slots / 108 UE slots (carry_firemans regex bug), 19 paybacks, default moveset, 61-row AKI anim map. Key finding: NO 2K25/2K26 game files exist in Bannon; the 2K work is a model built from teardown + spec. 42 2K19 extracts only.
- `lanes/moves-k1/K1_AKI_IK.md` — NM 1,626 base moves / VPW2 2,543 unique moves, all with clip coverage; naming rule then was parenthetical `(VPW2)` — Mars's 2026-11-20 prefix rule ("KoC2 Elbow") supersedes it for the 2K library.
- `lanes/w4-2k19/W4_2K19.md` — western-heart `tools/wwe/` toolchain exists (pac_unpack, yobj, yanm_decode); 2K19 PAC/YOBJ/YANM formats documented; YANM keyframe decode done; root motion + knees still open.

Next: GitHub hunt for 2K moveset docs/tools; VM survey of /data/2k (SOURCE-INDEX.json + MoveData tree); local VPW2/KoC2 move data inventory.

## 2026-11-20 ~09:05–09:15 — Pre-made-parts hunt

- GitHub MCP `search_repositories` ("WWE 2K DataEditor", "WrestleMINUS") → 502 twice (transient). Fell back to web search + `get_file_contents` (worked).
- Found: Genesis (2KLive/Genesis — README + User Guide PDF only, binary releases; guide downloaded to `sources/2k/genesis-user-guide.pdf`, 961,920 B, 8 pp., commit f7dba894); AuroraForge (davegranlet repo 404 via API — moved/renamed; source already on VM); CakeTools (nothanley, README + templates only); WrestleMINUS (2K20, Smacktalks); Data Editor (Cave Waverider, Java); Smacktalks jsfb tutorials ("no tool opens .jsfb"); SvR2011-pc; wwe2k15-pc.
- Read `SOURCE-INDEX.json` on VM: Aurora CAK Foundry source (GPL-3.0) already on VM at `/data/2k/tools/cak-src/` — CAK layer adopted, not re-decoded.
- Decision: no pre-made part covers the 2K26 moveset tables — decode `.jsfb` from scratch (sanctioned: hunt first, then build).

## 2026-11-20 ~09:05–09:30 — VM state check

- VM disk: 14 GB free at first check. Later (09:30) **1.2 GB free / 100% used** — other lanes filled it; no further CAK extraction possible until relief. Flagged to parent.
- **Memory correction:** the stale line "2K26: 6 of 14 CAKs done, 22 wrestlers' TEXTURES only — NO model geometry yet" is WRONG — 157 `.mcd` files exist in the extracted subsets, incl. character `baseModel.mcd` + `Attire.mcd`. Verified by find on the VM. Needs a memory update.

## 2026-11-20 ~09:05–09:25 — `.jsfb` decoding (the core discovery)

- Copied the 7 small moveset `.jsfb` files (9.7 MB) from the VM to `work/vm-data/` via scp.
- Wrote `jsfb_walk.py` (generic FlatBuffers walker): `.jsfb` files ARE Google FlatBuffers (u32 root offset, 4-byte file id, root table + vector of record tables). Verified on all 7 files.
- `jsfb_stage2.py` (sub-table survey), `jsfb_stage3.py` (moveset dumper), `jsfb_stage4.py` (full CAMMoveData extraction) → `cam_moves.json` (14,999 records), `slot_topmoves.json`, `slot_f0_dist.json`, `cam_move_names.json` (8,084 IDs).
- Key numbers (all script-counted): CAMMoveData 14,999 records × 56 fields, 8,167 distinct f1 IDs, 8,516 named / 5,596 TBD / 887 unnamed; CharMoveSetDataTable 673 wrestlers × 358 slots, 65.1% fill, f0→CAM join 99.3%; CharProfileTable 922 profiles; 118 combo linkers. Full detail in SPEC §1.

## 2026-11-20 ~09:25–09:40 — SPEC.md part 1 written (§1, headline numbers + 1.1–1.8)

- Bannon's `moveset2k.ts` fetched (wwe2k-wireup branch) → `work/moveset2k.ts`; 109 slots confirmed; §1.8 records the scope decision: 109-slot curated view stays, 358-slot layout is the underlying model — do NOT renumber Bannon's slots.

## 2026-11-20 ~09:40–09:50 — SPEC.md part 2 written (§2–§4 + §5 + appendix)

- §2: source inventories (VPW2 2,543 / KoC2 3,022 / No Mercy 1,626 / side-by-side 741/2,890/3,989), VPW2 (~85 cats) + KoC2 (25 cats / 285 slots) mapping tables, No Mercy rule (same table as VPW2), Fire Pro status (no extraction; Child B), slot-assignment rules, reversal rule (reversals = system data, `slot: null`, `role: reversal`), what doesn't map.
- §3: Mars's naming scheme (source-game prefixes, supersedes N1 parentheses for the 2K library) + algorithm + worked examples.
- §4: filled example entries — VPW2 "Hell Throat Thrust" (real M1 data) + 2K26 "DDT 1" (real CAMMoveData record 7551) + wrestler moveset shape; build rules.
- Corrections applied during this pass: f1 distinct count wording (8,167 includes the 65535 sentinel); DDT 1 assignment count 753 total (56 was slot-22-only); moveset example slots_assigned 152 / clip-linked 109.
- §5: 12 gaps (G1–G12) with close-out paths; appendix evidence index.
- Noted the MEMORY.md update that landed mid-session: VPW2+KoC2 moves landed as Bannon PR #165 (1,515 distinct moves, 560 VPW2 + 955 KoC2, 8,482 instances, 5 playable, 0 naming collisions) — recorded in §2.1 as a subset of the full universes, to be reconciled at library build time, not duplicated.

## 2026-11-20 ~09:50 — SOURCES.md written

- Every hunted source with origin + license where stated (Aurora CAK Foundry GPL-3.0; Genesis fan-made, no license stated; FlatBuffers Apache-2.0; game data extracted for Mars's own use). Hunt log included.

## Done (2026-11-20 ~09:50)

- Deliverable complete: SPEC.md (791 lines, 52,634 bytes), SOURCES.md, worklog, all analysis scripts + extracted data under `work/`. No pushes made. No repos touched.
- Open items for parent: (1) VM disk relief before any further CAK extraction (G1/G2/G9 blocked); (2) memory correction re `.mcd` files; (3) Child B's Fire Pro/Pancrase data feeds §2.2's Fire Pro table when it lands; (4) G7 one-script check (within-moveset ID reuse) — trivial, left for the library build.
