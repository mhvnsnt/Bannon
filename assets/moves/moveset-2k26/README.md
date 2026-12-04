# 2K26 full movesets for everybody

The full WWE 2K26 moveset library, decoded from 2K26 v1.06's real files and
wired into Bannon. Every wrestler in 2K26 gets their FULL moveset — 358 slots
each — and Bannon's 109-slot curated editor view is derived from it.

**Do not renumber.** Bannon's 109-slot curated view (`src/data/moveset2k.ts`)
is unchanged. The 358-slot model is the full data layer underneath; the 109
is the playable view on top. The bridge is `src/data/moveset2k26.ts`.

## What's here

| File | What it is |
|---|---|
| `2k26-moves.json` | 14,999 move entries (SPEC §4.1, compact): every CAMMoveData record — name, move ID, record + family hashes, assignment stats. TBD/unnamed records are ID-only entries (never "TBD" as a name). |
| `slot-map.json` | The 358-slot situation + Bannon-109 bridge table, derived from the actual assignments across all 673 wrestlers. Confidence-marked (spec-1.4 / derived). |
| `roster-2k26.json` | 673 wrestlers: charId, verified name (26) or null (647), slots assigned, curated-109 fill, moveset file. |
| `movesets/2k26/*.json` | 673 wrestler movesets (SPEC §4.2): assigned slots with move names, the 36-vector, combo linkers, paybacks, raw f3/f6, and the derived `curated_109` map. |
| `movesets/pancrase/*.json` | Masakatsu Funaki (51 moves), Minoru Suzuki (49), Yoshiki Takahashi (50) — hand-built from VPW2 + KoC Red FAQ + Wrestle Kingdom 2 guide. No KoC2 moveset exists for them (Pancrase roster cut). Masakatsu Funaki ≠ Shoichi Funaki (WWE). |
| `index.json` | Build report: counts, naming report, G7 verdict, gaps, plug-in points. |
| `gaps.md` | Every gap with its route. Nothing hidden. |

## Counts (all counted by script, not eyeballed)

- **14,999** 2K26 move records / **8,167** distinct move IDs / **8,516** distinct display names
- **673** wrestlers × **358** slots = 240,934 slots; **158,917 assigned (66.0%)**, ~236 per wrestler
- **30** wrestlers with verified names (26 from CAK catalog character folders + 4 from the model audit wave 2); **643** charId-only until the name mapping lands
- **8 hand-built movesets** (2026-11-22): the charIds 2K26 ships with 0 slots (Heenan, Heyman, Cole, Stephanie-manager, Patton, Ring Bell Staff, NPC dummy, skeleton) now have real movesets built from the game's shared manager/referee templates + research — see `index.json` → `hand_built_fills` and each file's `built_moveset` block. Zero empty movesets remain.
- **5,596** TBD + **887** unnamed records (ID-only until names resolve)
- Curated 109 fill: median **75**, max **84** (ceiling is 91 — 18 Bannon slots have no 2K26 range: whips, match-type, stand/hold subs, comeback, dirty, pre-attack, foot catch, slingshot)
- Pancrase 3: **150** moves, **114** slotted (38 each — the fill lane completes them to 358)

## Naming (SPEC §3, Mars's scheme)

Source-game prefix on cross-game collisions ("VPW2 Elbow" / "KoC2 Elbow"),
numbering in source order within one game, no two display names alike.
This build: 352 within-2K26 records numbered, 47 2K26 records prefixed
"2K26 …", 27 Pancrase move names prefixed with their source game.
Full report in `index.json` → `naming`.

## G7 — closed by this build (and it corrects the spec)

SPEC §2.3 rule 3 said "one move, one slot per wrestler". The real data says
otherwise: **663 of 673 wrestlers reuse at least one move ID within their
own moveset** (median 24 reused IDs; 16,408 pairs; 1,829 distinct IDs ever
reused). Reuse concentrates in taunt/pose/system slots but includes combat
moves (Oklahoma Slam 2, Diving Double Axe Handle 4, Chin Lock 1). The
library records assignments as they are and does not assert one-move-one-slot.

## Slot map — corrections to SPEC §1.4 from this pass

Derived from per-slot fill + top moves across all 673 wrestlers:

- Slots **314–338 are ALL empty** (not just 325–349); slots 339–342 have exactly 1 fill each; 343–350 empty; 351–357 nearly empty (3–10 fills).
- Slots **38–47 are the signature/finisher block** (DDT 1 ×153 at slots 38/39/45/46, Rock Bottom 1 ×149 at 47).
- Slots **90–91 are evasion** (Drop Down / Leapfrog); **177–178 are pins** (Small Package / School Boy); **196–204 are ring entry/exit + rope climb** (system).
- The official slot-index → situation map still lives in the un-pulled Create-A-Moveset UI files (SPEC §5 G2) — this table is data-derived until then.

## How Bannon uses it

- `src/data/moveset2k26.ts` — types, roster + slot map (bundled JSON), lazy
  per-wrestler loading via `import.meta.glob` (one file at a time, never the
  whole library in the bundle), `deriveCuratedMoveset()` (first-fit, same
  rule as the build), display helpers.
- `src/components/MovesetBrowser.tsx` — "2K26 full movesets" panel: pick any
  of the 673 wrestlers, see the full 358-slot moveset grouped by situation,
  copy the derived curated 109 into the editor where the move exists in
  Bannon's library.
- The 2K26 move library (`2k26-moves.json`, 15 MB) is data, not bundle: it
  loads on demand. Moveset files already carry display names per slot, so
  the browser doesn't need it for display.

## Plug-in points (other lanes)

- **Fill lane** (`~/workspace/moveset-fill/`): fills sparse movesets (Pancrase
  3 first) to the full 358 shape from this pooled library. It reads these JSONs.
- **Viewer**: the arcade side owns the moveset creator viewer — they read
  these JSONs; this directory is DATA + Bannon wiring only.
- **AKI catalogue** (`~/workspace/expanded-moves-pull/`): when per-game
  movesets land (N64 AKI family, Def Jam), they slot into `movesets/<game>/`
  in the same §4.2 shape. VPW2/KoC2 library entries already live in Bannon
  PR #165 (`assets/moves/vpw2-koc2/`) — not duplicated here.
- **Beyond 358**: Mars ordered Bannon past 358 (more freedom/variations than
  2K26 allows, every variation a distinct move with a distinct name). The
  extended slot model (358 base + Bannon variation slots) is designed
  separately; these files are the 358 base it extends.

## Sources

- `bakedfile02/MoveData/CAMMoveData.jsfb` (md5 `48f7dabbae7574b91b63f8d0be2bcddc`)
- `bakedfile02/Roster/CharMoveSetDataTable.jsfb` (md5 `1ae7c446bde8dad2c29c9d5f4508377b`)
- `bakedfile02/Roster/CharProfileTable.jsfb` (md5 `e68db534839ad9d37f4f5bfc1693e9be`)
- CAK catalogs `bakedfile01/03-catalog.json.gz` (42 verified character names)
- `~/workspace/moveset-library-2k/pancrase/` (Pancrase 3 source files)
- Spec: `~/workspace/moveset-library-2k/SPEC.md`
- Build scripts: `~/workspace/bannon-2k26-movesets/scripts/` (`extract_movesets.py`, `build_library.py`)

## MoveSetPatch.jsfb (folded in 2026-11-22, lane (c))

The game's `MoveSetPatch.jsfb` (536 bytes, 9 records) is a conditional
patch: for (char, slot), if the current move equals the record's
expected move, it is replaced by the record's new move. Applied here:
38 slot changes across 38 files (see `moveset-patch.json` for the
full decode + per-slot record). Records whose condition failed
(the three slot-34 records) were left unchanged, as the game would.
