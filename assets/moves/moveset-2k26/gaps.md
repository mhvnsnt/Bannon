# Gaps — 2K26 moveset library

Every gap, with its route. Nothing hidden, nothing invented to fill a hole.

## 1. Damage / stamina numbers (SPEC §5 G1) — disk-blocked

`MoveData/AttackData.jsfb` (473 KB) + the damage/HP presets live in
bakedfile01, catalogued but not pulled — bakedfile01.cak was deleted after
its subset pull. Re-extraction needs ~7 GB free on the Oracle VM (4.32 GB
CAK + 0.63 GB srep spill + 2 GB floor). **VM disk is the blocker** (2.2 GB
free as of 2026-11-20 ~10:17; PPP runner `_work` holds 12 GB for a running
job — do not clean while it runs). Durable fix needs Mars: Oracle volume
expansion or moving 2K sources to TeraBox (needs his Oracle sign-in +
Authenticator code).

Until then: `combat` is null on every move entry. Do not invent values.

## 2. Official slot-index → situation map (SPEC §5 G2) — same disk block

The authoritative map lives in the Create-A-Moveset UI files
(`UI/Projects/2K21_CREATE/create_moveset/*.jsfb`, bakedfile01/03) —
catalogued, not pulled. Same re-extraction as G1. This build uses the
data-derived `slot-map.json` (confidence-marked) instead.

## 3. TBD / unnamed display names (SPEC §5 G3) — needs the VM's Sdb files

5,596 "TBD" + 887 unnamed records are ID-only entries. Their display names
probably live in the `Sdb/` database files (bakedfile03, 12 files / 50 MB,
pulled on the VM but unexamined) or UI string tables. Route: examine the
Sdb files on the VM for a move-ID → string table. No VM work was done by
this lane (brief: stay local).

## 4. Move → animation clip linkage (SPEC §5 G4) — separate workstream

Which `.clips`/`.adefs` file plays for a given move ID is still open
(CAMMoveData f10/f32 sub-tables undecoded). Owned by the clip-link lane
(`~/workspace/bannon-2k26-clip-link/`). `animation.clip_ref` is null on
every entry until it lands. Moves are catalogued, not yet playable from
2K26 clips.

## 5. Vector semantics (SPEC §5 G5) — open, recorded raw

f1 (5-vector, IDs 29100–29125), f3/f6 (variable vectors), slot f1/f2/f3/f4,
CAMMoveData f2/f4/f5 + optional fields: recorded raw in the moveset files,
meanings open. Route: differential analysis (same wrestler, different year)
or the 2K26 exe's strings.

## 6. Tag finishers (SPEC §5 G10) — file not local

`TagFinisherData.jsfb` (552 B) is NOT in the local extracted subsets, so it
could not be examined by this lane. MoveSetPatch/InvalidMovesetMoves
semantics also open. 30-minute job once the file is in hand (same walker
treatment). Route: pull the file from the VM's extracted subsets
(`/data/2k/extracted/2k26-subsets/`) — a 552-byte copy, no disk impact.

## 7. Wrestler names — 647 of 673 charId-only

Only 26 wrestlers have verified names (CAK catalog character folders).
The rest need `Characters/CharacterMapping.jsfb` (bakedfile02, catalogued,
not extracted locally) or the Sdb string tables. Movesets are keyed by
charId; names fill in when the mapping lands. Do NOT guess names.

## 8. Pancrase fill — owned by the fill lane

The Pancrase 3 are 38/358 slotted. Mars ordered ALL movesets filled to the
full 358 shape from the pooled library (2026-11-20 ~10:09). The fill lane
(`~/workspace/moveset-fill/`) owns that completion; these files are the
verified base it fills from. Do not pad with filler here.

## 9. 2K26 v1.20 moves (SPEC §5 G6) — not sourced

v1.20 adds Seasons 4–6 + "100+ moves" over our v1.06. No public repack
exists; route is CS.RIN.RU (login-gated) or ElAmigos v1.14 — needs a
browser agent. When it lands, re-run the extraction and diff.

## 10. Other 2K generations (SPEC §5 G9) — follow-up

Only 2K26 (v1.06) + 2K19 docs were studied. Same walker + extraction applies
to 2K25/2K24/2K23/2K22/2K20 once sourced. 2K25 FitGirl v1.28 is queued
(paused); 2K22 Steam download exists at `/data/alt-sources` (another lane).

## 11. Unresolved move IDs — 39 IDs, 93 slots

39 move IDs referenced by moveset slots have no CAMMoveData record at all
(top: 45559 in 38 slots, 26602 in 14). They enter the library as
`name_status: "unresolved"` entries. Probably moves cut from v1.06's move
database but still referenced by movesets — or IDs from a table we haven't
pulled. No name can be attached until the source is found.

## 12. Empty movesets — CLOSED 2026-11-22

Eight charIds shipped with 0 assigned slots in 2K26's own data (audit wave
2): 249 Bobby Heenan, 273 Ring Bell Staff, 274 NON PLAYABLE CHARACTER
(dummy slot), 276 (unnamed skeleton), 374 Paul Heyman, 444 Stephanie
McMahon (manager slot), 554 Michael Cole, 663 Referee Chad Patton. All 8
now have hand-built movesets (Mars 2026-11-22 ~19:45): base = 2K26's own
shared manager template (charId 1238, 283 slots) or referee template
(charId 684, 220 slots), signature/finisher block + situation-matched slots
customized per person from public research + each character's own decoded
36-vector. Every move is a NAMED record in 2k26-moves.json — no invented
move IDs. Decoded vectors kept untouched; provenance in each file's
`built_moveset` block. Full per-person report:
~/workspace/bannon-empty-movesets/REPORT.md. The two dummy/skeleton slots
(274, 276) got the staff template with NO invented name.

## 13. Curated-109 ceiling — 91 of 109

18 Bannon slots have no 2K26 range to draw from: whips (2K26's whip slots
are unidentified — G2), match-type (ladder/cage/table/weapons/rumble),
stand/hold submissions, comeback, dirty moves, pre-attack, foot catch,
slingshot. Best observed fill is 84 (charId 369); median 75. These slots
fill from other sources (AKI catalogue, Bannon originals) or stay empty
until the whip/match-type ranges are identified.
