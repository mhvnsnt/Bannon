## What this is

Every wrestler in WWE 2K26 has a moveset in 358 numbered slots. This lands **all of them**: 673 wrestlers, 156,905 assigned moves, decoded from the real `CharMoveSetDataTable.jsfb` + `CAMMoveData.jsfb` — with the data layer, the editor panel, and the game's own `MoveSetPatch.jsfb` decoded and folded in.

Built on the Nov 20 workstream-5 library (which never landed — its PR was blocked by an execution-risk flag); this lane verified it against the live head, decoded the patch, and landed it.

## What's in here

- `assets/moves/moveset-2k26/` — 2k26-moves.json (14,999 records), slot-map.json, roster-2k26.json, 673 moveset files + 3 Pancrase, index.json, `sources/` (pre-patch dump + MoveSetPatch.jsfb for provenance)
- `src/data/moveset2k26.ts` — roster, slot map, lazy per-wrestler loading, `deriveCuratedMoveset()` bridge (358 → 109)
- `src/components/MovesetBrowser.tsx` — "2K26 full movesets" panel (read-only browse by situation + copy-curated-109 into the editor)
- `tools/moves/decode_moveset_patch.py` — the MoveSetPatch decoder + fold-in (re-runnable, idempotent, verified no-op on re-run)
- `docs/moves/MOVESET_2K26_LIBRARY.md` — the full record

## The 109-slot system is untouched

`src/data/moveset2k.ts` (109 slots, 19 paybacks) is UNCHANGED. The 358-slot model is the full data layer underneath; the 109-slot system stays as the curated view on top. The 358 slots are never renumbered.

## MoveSetPatch.jsfb — decoded and folded in

The game ships a 536-byte patch file: 9 conditional records — for (character, slot), **if the current move equals the record's expected move, replace it with the record's new move**. A record with no character ID applies to every wrestler whose slot matches.

Applied (38 slot changes, 38 files): Nakamura slot 15 (Arm Wrench Heel Kick → Knee Lift 9), Roman Reigns slot 258 (Arms Spread 4 → Sheamus 6), Big Boot unification at slot 33 ×3 (50236 → 40002), announce-table slot 181 ×33 (Announce Table Moonsault → Diving Moonsault 4). Not applied: the three slot-34 records (condition failed — currents moved on). Full decode + evidence in `moveset-patch.json`.

## Verification

- Data-layer `tsc` 5.5.4 strict, against the live head's `moveset2k.ts` / `schemas.ts` / `model_sources.ts` / `moveLibrary.ts`: **0 errors**
- Patched `MovesetBrowser.tsx`: **zero new errors** vs the unpatched baseline (same 6 missing-module + 5 pre-existing implicit-any errors from the standalone harness)
- All 9 browser-patch anchors matched exactly once on the live head's file
- Slot counts asserted: 673 movesets, 156,905 assigned slots (matches the dump exactly)
- Stored `curated_109` maps verified still valid after the patch (slot-index-based; the one name-sensitive case changes no pick)
- Gitleaks 8.21.2: no leaks in the 73 MB payload

## Still open (not hidden)

647 wrestlers are charId-only (names in CharacterMapping.jsfb / Sdb tables); 5,596 TBD + 887 unnamed move records; damage numbers (AttackData.jsfb) not pulled; TagFinisherData.jsfb still owed. See the doc for details.
