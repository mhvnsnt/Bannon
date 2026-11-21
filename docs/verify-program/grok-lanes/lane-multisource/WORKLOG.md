# Lane F — Multi-source models + movesets per wrestler (hidden 25 first)

Worklog. Lane spawned 2026-11-19 11:18 EST. Coordinator note read first
(`~/workspace/grok-declined-items/COORDINATOR.md`).

## What was done

1. **Audit first (per Mars's rule).** Checked what already exists before
   pulling anything:
   - No Mercy movesets+params: all 25 present in
     `wrestler-movesets-params.json` (western-heart main) — movesets fids
     0x2a6–0x2be, params 0x28d–0x2a5. Verified by reading the file.
   - VPW2: 23/25 mapped (hidden25.json) with head models verified on disk,
     costume slots, masks; moveset/params fids from the manifest. Verified
     live on western-heart `muse/jp-sourcing` (head dbde5c4c): the text
     pushes LANDED (moveset JSONs live). Two findings: `raw/` (raw
     moveset/params .bin) does NOT exist on the branch yet, and
     `toki1.json` (5.0 MB) is NOT in the live moveset dir — both pending
     the git+PAT binary push.
   - 2K: NO per-wrestler 2K moveset exists for any of the 25. The 2K work
     is generic: 139-move library + slots on `wwe2k-wireup`, 175-move UE
     DataTable + 108 slots on `muse/owner-2k-unreal` (Lane A staging
     grepped — zero hits for any of the 25 names). Mars's hunch was half
     right (VPW2 gives more movesets), half wrong (no 2K ones yet).
   - 2K19: batch 1 = CAW parts + motion + 2 unidentified ch dirs only
     (PULL.md read). No per-wrestler models/movesets.
   - KoC2: 14/25 in the roster (Japanese-name match against
     koc2-roster.json, 363 distinct wrestlers). Models+movesets+parts all
     gaps (TEARDOWN.md §9: file 02010 + .mdl open).
   - Fire Pro: decompile IS in game-reverse-engineering (1,000 files in
     Assembly-CSharp/). EditWrestlerData.cs fetched — per-wrestler
     moveset/edit data IS extractable in format terms (WrestlerParam +
     appearanceData); the DATA lives in Workshop edit files (not pulled).
   - WMXIX: 127 OBJs in repo but slot identity unmapped; .mpc decoded but
     wrestler→motion assignment NOT found (MPC decode doc read).
2. **Roster research (web) for 10 more games**, full rosters fetched
   where possible: Wrestle Kingdom 1 (Fandom full roster) + 2 (Fandom
   full roster), Toukon Retsuden 4 (Giant Bomb full roster), All Star Pro
   Wrestling 1 (Jerrold Ng movelist FAQ, fetched), ASPW II/III (partial),
   Giant Gram 2000 (roster + FAQ), 2K19/2K20/2K25/2K26 (roster lists),
   WMXIX (official THQ roster), AEW Fight Forever (roster guides),
   Rumble Roses (all-female cast — none of the 25), Raven extras
   (Revenge, ECW Hardcore Revolution, Just Bring It, Road to
   WrestleMania; TNA iMPACT! checked — Raven NOT in it).
3. **Steam app IDs verified via the Steam API**: 2K25 2878960 ($59.99),
   2K20 1015500 (no price in response — possibly delisted), Fire Pro
   Wrestling World 564230 ($29.99, Workshop confirmed). 2K19 817130 from
   PULL.md; AEW FF 1913210 from Lane D.
4. **Canon-program redirect folded in**: PARTS added as a third pillar
   per wrestler per game; canon fields left blank in the index (naming is
   Mars's call; coordinator owns CANONIZATION_LIST.md).
5. **Built the deliverables** with `work/build_index.py` (reads the live
   source JSONs, so fids/paths are copied, not typed):
   - `assets/multisource/multisource-index.json` (344 KB) — 25 wrestlers
     × 22 games, 141 confirmed appearances.
   - `assets/multisource/no-mercy-hidden25-movesets.json` (53 KB) — pull.
   - `assets/multisource/vpw2-hidden25-models.json` (84 KB) — pull.
   - `docs/multisource/MULTISOURCE-INDEX.md` — summary + coverage table.
   - `docs/multisource/GAPS.md` — gaps with routes + blockers.
6. **Pushed** to Bannon `muse/owner-multisource` via push-files (see
   below). Verified live via list_commits.

## Sources (evidence labels)

- FETCH-VERIFIED: No Mercy movesets/params JSON (local copy of
  western-heart main); VPW2 hidden25.json + manifest + live branch
  listing (western-heart muse/jp-sourcing head dbde5c4c; Bannon
  muse/owner-jp-sourcing head 75d3260f); KoC2 roster JSON + TEARDOWN.md
  §9; Fire Pro EditWrestlerData.cs (game-reverse-engineering main);
  WMXIX identity map + MPC decode doc + WIRING-INVENTORY.md; 2K19 PULL.md;
  Wrestle Kingdom 1 + 2 full rosters (prowrestling.fandom.com, fetched);
  Toukon Retsuden 4 full roster (giantbomb.com, fetched); ASPW1 movelist
  (cheatcodes.com, fetched); Steam API appdetails for 2878960, 1015500,
  564230.
- SEARCH-VERIFIED: 2K19/2K20/2K25/2K26 rosters (WWE.com, SI,
  GamesRadar, thesmackdownhotel, multiple outlets); WMXIX official roster
  (GameSpot); AEW Fight Forever roster + Paul Wight unlock (GamesRadar);
  Rumble Roses all-female cast (Fandom); Raven game appearances
  (WhatCulture, ECW character guide); Giant Gram 2000 roster/FAQ;
  ASPW II NOAH roster (Giant Bomb).
- UNVERIFIED: ASPW II/III per-wrestler presence (most); Giant Gram
  Izumida/Tenryu; Vader in 2K20; Big Show/Vader in Revenge; Big Show in
  Just Bring It / Road to WrestleMania; Hayabusa in ECW Hardcore
  Revolution; 2K14–2K18 rosters; Toukon Retsuden 2/3 full rosters.

## Push

- Branch: Bannon `muse/owner-multisource` (created via push-files).
- Files: 5 (3 JSON + 2 MD), ~480 KB total — under the 5 MB / 2,000-file
  limits, single push.
- Gitleaks run on the staging dir before pushing (see verification).
- Commit SHA: 5060d58cfd14bd2cf87c901c6e7d08fa0c10cebf (verified live via
  list_commits 2026-11-19 16:38 UTC; parent is main @ 55758c12, PR #107).
  All 3 JSONs confirmed live in assets/multisource/ with exact byte sizes
  (344363 / 53037 / 84032). Approval card approved by Mars; no timeout,
  no retry needed.

## Follow-ups

- VPW2 raw .bin + toki1.json git+PAT push (coordinator integration step).
- Bit-packed AKI moveset parser (VPW2 + No Mercy decoded move lists).
- VPW2 body-part selection table RE (full-body models).
- KoC2 file 02010 + .mdl RE (14 wrestlers).
- 2K19 PAC batch 2+ (Big Show + Vader models/movesets).
- WMXIX slot ID needs Mars's eye (Big Show's OBJ is in the repo).
- ASPW II/III + Giant Gram full roster checks; the other UNVERIFIED cells.
- Steam-gated items need Mars's word before any purchase (2K25, 2K26,
  FPWW) and his Steam login for downloads (AEW FF).
- KoC2 binaries (~2.7 GB) home decision (git-lfs / release / Oracle VM).
- Extend the index beyond the hidden 25 (VPW2 roster, then KoC2) — the
  generator script is built to extend: add wrestlers + games to
  `work/build_index.py`.
