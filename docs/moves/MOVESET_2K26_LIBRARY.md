# The full 2K26 moveset library — 673 wrestlers × 358 slots

**Plain language:** every wrestler in WWE 2K26 has a moveset — the list of
moves they can do, in 358 numbered slots (slot 0 is a standing strike, slot
38 is a signature, and so on). This landing puts ALL of them in Bannon:
673 wrestlers, 156,905 assigned moves, decoded from 2K26's real files.
Nothing is guessed: 647 wrestlers have no verified name yet, so they are
keyed by their 2K26 charId until the name tables land.

## What's in here

| Path | What |
|---|---|
| `assets/moves/moveset-2k26/2k26-moves.json` | All 14,999 2K26 move records (8,167 distinct move IDs) |
| `assets/moves/moveset-2k26/slot-map.json` | What each of the 358 slots means + the bridge to Bannon's 109 slots |
| `assets/moves/moveset-2k26/roster-2k26.json` | The 673-wrestler roster (charId, name if verified, fill) |
| `assets/moves/moveset-2k26/movesets/2k26/*.json` | One file per wrestler: the full 358-slot moveset |
| `assets/moves/moveset-2k26/movesets/pancrase/*.json` | 3 hand-built Pancrase movesets (Funaki, Suzuki, Takahashi) |
| `assets/moves/moveset-2k26/index.json` | The library index (counts, sources, gaps) |
| `assets/moves/moveset-2k26/moveset-patch.json` | The decoded MoveSetPatch + what it changed (below) |
| `assets/moves/moveset-2k26/sources/` | The pre-patch dump + the game's patch file (provenance) |
| `src/data/moveset2k26.ts` | The data layer: roster, slot map, lazy per-wrestler loading, the 358→109 bridge |
| `src/components/MovesetBrowser.tsx` | The editor gains a "2K26 full movesets" panel (read-only browse + copy-curated-109) |
| `tools/moves/decode_moveset_patch.py` | The MoveSetPatch decoder + fold-in (re-runnable, idempotent) |

## The 109-slot system is untouched

Bannon's playable editor still runs on `src/data/moveset2k.ts` (109 slots,
19 paybacks) — this file is the FULL data layer underneath it. The bridge
is `deriveCuratedMoveset()`: it folds a 358-slot moveset down onto the 109
curated slots, first-fit, by the slot map. The 358 slots are NEVER
renumbered — the same index means the same situation for every wrestler,
exactly like 2K26 itself.

## 2K26-first ordering (Mars's rule)

WWE/2K people use their 2K26 movesets at the forefront; other-games people
keep their own games' movesets. The ordering lives in
`assets/moves/moveset_priority.json` (PR #278) — this PR adds the full data
underneath it. Moveset versions are swappable at select / pre-match / in
the editor, never mid-match.

## MoveSetPatch.jsfb — decoded and folded in

The game ships a 536-byte patch file alongside the moveset table. It holds
9 conditional records: for (character, slot), **if the current move equals
the record's expected move, replace it with the record's new move**.
A record with no character ID applies to every wrestler whose slot matches.

Applied (38 slot changes across 38 files):

- Nakamura (630), slot 15 (front grapples): Arm Wrench Heel Kick →
  Knee Lift 9.
- Roman Reigns (368), slot 258 (taunts): Arms Spread 4 → Sheamus 6.
- Chars 109 / 271 / 958, slot 33 (corner): The Big Boot (50236) →
  The Big Boot 2 (40002) — the game unifying two duplicate Big Boot
  entries onto the canonical one.
- Slot 181 (announce table), 33 wrestlers: Announce Table Moonsault →
  Diving Moonsault 4.

Not applied (3 records): the three slot-34 records — their condition
failed (those slots now hold a different move, or are empty), so the game
would leave them alone too. The full decode, per-slot record, and the
evidence for the conditional reading are in `moveset-patch.json`.

Each changed moveset file notes its edits in `moveset_patch_applied`.
The stored `curated_109` maps stay valid: they point at slot indices, not
move IDs, and the one name-sensitive case (Reigns's taunt rename) does not
change any curated pick — verified, see the lane notes.

## Verification

- Data layer typecheck (`tsc` 5.5.4, strict, against the live head's
  `moveset2k.ts` / `schemas.ts` / `model_sources.ts` / `moveLibrary.ts`):
  **0 errors**.
- Patched `MovesetBrowser.tsx`: **zero new errors** vs the unpatched
  baseline (same 6 missing-module + 5 pre-existing implicit-any errors
  from the standalone harness; the one TS2345 the first run showed was a
  cascade of the missing React types and vanished once they were present).
- All 9 patch anchors in the browser patch matched exactly once.
- Slot counts asserted: 673 movesets, 156,905 assigned slots (matches the
  CharMoveSetDataTable dump exactly — the patch changes move IDs, never
  counts).
- The `moveset_patch_applied` notes + `moveset-patch.json` reproduce the
  fold-in exactly; re-running the decoder is a no-op (verified).

## What is still open (not hidden)

- 647 wrestlers are charId-only (names live in CharacterMapping.jsfb /
  the Sdb string tables — SPEC G2/G3 follow-up).
- 5,596 TBD + 887 unnamed move records are ID-only until display names
  are recovered.
- Damage/stamina numbers live in MoveData/AttackData.jsfb, not pulled yet
  (SPEC G1) — `combat` is null on every entry; no values are invented.
- TagFinisherData.jsfb (30-minute job once the 552-byte file is copied
  from the VM) is still owed (SPEC G10).
