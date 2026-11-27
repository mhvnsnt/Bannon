# Stage 2 — Naming resolution (one authority) + provisional motion_ids + unmapped rows

Date: 2026-11-26. All resolutions computed from the files in this run; nothing
invented. Sources: `animit-clip-map.json` (11,372 rows), `animit-move-map.json`
(8,321 rows), `naming_table.csv` (89 rows), `movesets_raw.json`.

## 1. The one numbering authority

**AUTHORITY: the move-map / 2K26 library name wins.** The move-map names come
from 2K26's own `library.json` + CAMMoveData — 2K26's own numbering. The
clip-map's trailing-number differences are lane-added disambiguation suffixes
(the clip-map appended " 2"/" 3" when the same base name appeared for several
motions) or the decode bank's internal numbering, NOT 2K26's numbering. The
creator displays library entries, so the library name is what a user sees;
the clip-map name is kept as provenance only, never displayed.

Rule applied uniformly (no per-case judgment):
- display name = move-map `name` for the motion wherever a move-map row exists.
- clip-map `move_name` recorded as provenance in the attachment table.
- Where one motion serves several library entries (shared-motion reversals /
  reactions, e.g. motions 40, 130, 131, 133), each library entry displays ITS
  OWN name — the clip's internal name never displays. No conflict to resolve.

## 2. Strict numbering conflicts — 29 motions (recomputed this run)

Audit 02 quoted 44; this pass reproduces **29 strict conflicts** (same base
after stripping the `2K26 ` prefix and ALL trailing numbers, different
numbers). The audit's 44 was counted by a broader rule; the 15 extra are
shared-motion multi-name cases (§3), resolved by the same authority. All 29
resolve to the move-map name:

| motion | clip-map name (provenance) | CANONICAL (move-map) |
|---|---|---|
| 26 | Ground Attack Reversal - Lower 2 | Ground Attack Reversal - Lower |
| 30 | Ground Attack Reversal - Lower | Ground Attack Reversal - Lower 2 |
| 4684 | Reach - Chop Block 2 | Reach - Chop Block |
| 4719 | Reach - Chokeslam, Right Hand 2 | Reach - Chokeslam, Right Hand |
| 4759 | Reach - Left Arm Clothesline 2 | Reach - Left Arm Clothesline |
| 4801 | Reach - Chokeslam, Right Hand | Reach - Chokeslam, Right Hand 2 |
| 4840 | Reach - Running Grapple | Reach - Running Grapple 2 |
| 4990 | Reach - Chop Block | Reach - Chop Block 2 |
| 11700 | Running Knee Lift 1 2 | Running Knee Lift 1 |
| 11702 | Shining Wizard 4 2 | 2K26 Shining Wizard 4 |
| 11775 | Straight Jacket Neckbreaker 2 2 | Straight Jacket Neckbreaker 2 |
| 15412 | Northern Lights Suplex 5 2 | 2K26 Northern Lights Suplex 5 |
| 42572 | Running Knee Lift 3 | Running Knee Lift 6 |
| 50157 | Butterfly DDT 2 2 | Butterfly DDT 3 |
| 50223 | Wasteland 2 | Wasteland |
| 50236 | The Big Boot | The Big Boot 2 |
| 50335 | 2K26 Neck Chop | 2K26 Neck Chop 1 |
| 50451 | Seven Star Lariat 1 2 | Seven Star Lariat 2 |
| 50458 | Chokeslam 9 2 | 2K26 Chokeslam 9 |
| 50478 | RKO 3 2 | RKO 4 |
| 50491 | Northern Lights Suplex 5 | 2K26 Northern Lights Suplex 6 |
| 50569 | Chokeslam 12 3 | 2K26 Chokeslam 14 |
| 50570 | Shining Wizard 4 | 2K26 Shining Wizard 6 |
| 50581 | Single Axe Handle 1 | Single Axe Handle 2 |
| 50619 | Chokeslam 11 2 | 2K26 Chokeslam 15 |
| 50743 | Forearm Smash 5 | 2K26 Forearm Smash 12 |
| 50777 | Straight Jacket Neckbreaker 2 | Straight Jacket Neckbreaker 3 |
| 50874 | Chokeslam 10 2 | 2K26 Chokeslam 16 |
| 50894 | Bell Clap 2 2 | Bell Clap 3 |

Note the pattern in the Chokeslam rows: the clip-map numbers (9/11/12/10) are
the decode bank's internal numbering; the library numbers (9/15/14/16) are
2K26's. Same family, different numbering — library wins.

## 3. Shared-motion multi-name cases (not numbering conflicts)

95 raw name disagreements were found between clip-map and move-map; 29 are
§2. The other 66 pairs are one motion serving several DIFFERENT library names
(e.g. motion 40: five reversal names; motions 130/131/133: supine/prone/
kneeling grab + breaker variants; motions 154/155: rope climbs; motion 54:
Spear vs Apron / Running Forearm vs Apron / Basement Dropkick vs Apron).
Resolution: none needed — each library entry displays its own name; the clip
is shared. The creator binds by library id, so no display collision occurs.

## 4. Provisional motion_ids — 59 rows, UNRESOLVABLE from the files

`naming_table.csv`: 59 of 89 rows carry `provisional: yes`. Recomputed this
run against the move-map (unique confirmed/file-known row required):
- **0 resolve** to exactly one move-map row (audit 02 said 2 resolve under a
  looser rule; under the strict unique-row rule it is 0 — either way, no
  firm resolution exists in the files).
- **57 are source-folder names** — mod-pack moves (Rainmaker family, Chaotic
  Dragon Suplex, Kyle Fletcher Scoop Slam, motions 26357–26364, 40944–40959,
  54889–54890, 60213, 60217) with NO library entry at all. There is no real
  moveId to assign from the files.
- **2 are AMBIGUOUS_MAP** (motions 130, 133 — 9 and 6 candidate map rows):
  shared-motion reversals; no single library entry owns the pair.

**Decision (recorded, not invented):** keep the provisional `animit_<motion>`
ids the retargeter already emits (e.g. `animit_130`, `animit_26357`). Real
moveIds for the mod-pack moves can only come from the library owner (Mars) —
do NOT invent them. The pair files keep working under provisional ids; the
creator shows the library entry name where one exists, and the folder name
where it does not.

## 5. The 927 unmapped rows — resolved as far as the files allow

- **925 rows are sentinel motion_id 65535** — library-named rows with an
  unresolved motion. 0 in any moveset. Mapping debt, not preview debt.
  Unresolvable from the files in hand; recorded as such.
- **2 rows are real motions with library names, unlinked (no clip):**
  motion 100000 `6-7` (`2k26_6_7`, grapple_front, 1 CAM record) and motion
  68214 `Neck Crank - Escape` (`2k26_neck_crank_escape`, ground, 1 CAM
  record). Both named from the files; both have `clip_file: null`,
  0 wrestlers, 0 slots. They cannot preview (no clip exists) — the fix is
  Stage 1b conversion (their banks), not naming.

## 6. Attachment table (Stage 2 output)

`stages/stage1/worklist.json` IS the attachment table for the 4,047 fully
attached clips: clip hash → motion_id → canonical name (move-map authority)
→ slots → character count → source path. Extended in Stage 2 with the
provenance name (clip-map) and the canonical-name resolution above; the
table ships with the PR.
