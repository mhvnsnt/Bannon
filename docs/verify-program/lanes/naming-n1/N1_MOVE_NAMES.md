# Lane N1 — Cross-source move naming (parentheticals)

**Lane:** N1 (naming, Bannon verify-and-complete) · **Date:** 2026-11-19
**Workdir:** `~/workspace/bannon-verify-and-complete/lanes/naming-n1/`
**Rule (Mars, 2026-11-19 ~18:23):** moves pulled from other games KEEP
THEIR ORIGINAL NAMES. When the same move name exists in multiple games,
disambiguate by putting the source game in PARENTHESES next to the name
— "Chokeslam 1 (No Mercy)", "Chokeslam 1 (VPW2)", "Chokeslam 1 (2K22)".
No two moves in the library may share a display name.

**No merges** — follow-up commits on the same branches, same PRs.

## Result in brief

| | |
|---|---|
| Colliding names (same name in 2+ sources) | **143** |
| VPW2 records given `display_name` | **2,574** (126 distinct names, all 98 wrestlers) |
| 2K DataTable rows given a parenthetical | **37** |
| WMXIX records changed | **0** (0 names — nothing to rename yet) |
| Collision recount after the fix (wired + future display names) | **0** |
| Base name fields modified | **0** (`move_name`, `move`, `MoveID` all byte-identical) |

## PR heads after N1

| PR | Branch | Before | After |
|---|---|---|---|
| #126 (WMXIX) | `muse/m4-wmxix-moves` | `936abe18` | `936abe18` (no commit — 0 names; index location noted in [a comment](https://github.com/mhvnsnt/Bannon/pull/126#issuecomment-7025619490)) |
| #127 (2K DataTable) | `muse/m2-datatable-anim` | `6f693129` | `5a14ce08` (`5a14ce085810a951d4895675022fcb3150cd37be`; index noted in [a comment](https://github.com/mhvnsnt/Bannon/pull/127#issuecomment-7025619889)) |
| #128 (VPW2) | `muse/m1-vpw2-movesets` | `ff6f34b6` | `ab4ed061` (`ab4ed061b4b20d90caba3f4dce12bec62152def8`) |

## The cross-source index

`assets/moves/move_name_index.json` — new file, on `muse/m1-vpw2-movesets`
(PR #128), since VPW2 is the biggest set. 2,876 names in the universe,
143 colliding, with per-source display names, within-source flags, and
near-misses. Future lanes (M3, K1–K3) look a new name up there before
wiring it in: if its normalized form is already present with 1+ sources,
it collides and needs a parenthetical. Its location is noted in comments
on PRs #126 and #127.

Normalization: names match when equal after casefold + whitespace
collapse (strip ends, internal runs to one space). Number padding is NOT
normalized: "Stomp 1" and "Stomp 01" are different names (see
near-misses below).

## Sources indexed

| Source | Distinct names | Occurrences | Status |
|---|---|---|---|
| VPW2 (PR #128) | 933 | 10,572 named (+ 3,546 unnamed) | Wired; `display_name` added |
| 2K DataTable (PR #127) | 181 (175 moves + 6 positions) | 181 | Wired; `DisplayName` parenthetical added |
| No Mercy (western-heart `moves.json`, 1,682 entries) | 1,219 | 1,671 named | Reference only — not wired yet; still forces parentheticals |
| Tekken (sibling `moveset_sources.json`, read-only) | 675 | 913 | Reference only (sibling branch untouched) |
| Sibling No Mercy movesets (authored names) | 20 | 20 | Reference only; 0 collisions |
| Sibling Western Heart movesets (owner originals) | 7 | 7 | Reference only; 0 collisions |
| KoC2 | 0 | 0 | 271 slots, move-name location still unknown — nothing to name yet |
| WMXIX (PR #126) | 0 | 0 | 1,905 clips, `clips_assigned_move_name: 0` — rule applies when W7 assigns names |

Notes on the sources:

- **2K label is "2K", not a specific title.** Every DT row's `SourceGame`
  is `TwoKLibrary` and no 2K19/2K22/2K25 string appears anywhere in the
  file, so no specific title is recorded. If Mars confirms the library's
  title, the label updates mechanically (37 rows + the index).
- **Tekken has 379 distinct clips, not 383** (task brief said 383 —
  recount from the sibling file on `muse/web-upgrade`: 229 T3 + 54 T5DW
  + 96 T7). Most Tekken `name` values are generated labels (`KING
  <input> (T3 king rNN)`, `Kg_*` anim ids, `surge:*`), not real move
  names; only a handful are real English move names, and those are the
  ones that collide (Brain Chop, Rolling Sobat, Front Kick, Jab,
  Toe Kick). Tekken moves use a `name` field, not `move`.
- **WMXIX verified:** all 1,905 clips have `move_name: null`,
  `assignment: "unassigned"`; the file's own counts block says
  `clips_assigned_move_name: 0`. 0 names = 0 conflicts. No commit on
  PR #126; the rule applies when W7 assigns names.

## Collisions: 143 names

By source combination:

| Combination | Count |
|---|---|
| No Mercy + VPW2 | 101 |
| 2K + No Mercy | 16 |
| 2K + No Mercy + VPW2 | 14 |
| 2K + VPW2 | 7 |
| No Mercy + Tekken + VPW2 | 2 |
| Tekken + VPW2 | 2 |
| No Mercy + Tekken | 1 |

Full list (display spelling; sources in brackets):

- Abdominal Stretch [VPW2, No Mercy]
- Ankle Lock [VPW2, 2K, No Mercy]
- Atomic Drop [VPW2, No Mercy]
- Back Elbow [VPW2, No Mercy]
- Back Rake [VPW2, No Mercy]
- Backslide Pin [2K, No Mercy]
- Baseball Slide [VPW2, No Mercy]
- Bearhug [VPW2, No Mercy]
- Belly to Belly Suplex [VPW2, No Mercy]
- Big Boot [VPW2, No Mercy]
- Body Attack [VPW2, No Mercy]
- Body Splash [VPW2, No Mercy]
- Boston Crab [VPW2, 2K, No Mercy]
- Brain Chop [VPW2, Tekken]
- Brainbuster [VPW2, 2K, No Mercy]
- Bulldog [VPW2, No Mercy]
- Butterfly Lock [VPW2, No Mercy]
- Camel Clutch [VPW2, No Mercy]
- Capture Suplex [VPW2, No Mercy]
- Chokeslam [VPW2, 2K, No Mercy]
- Chop [VPW2, No Mercy]
- Club to Chest [VPW2, No Mercy]
- Club to Neck [VPW2, No Mercy]
- Cobra Clutch Suplex [VPW2, No Mercy]
- Counter Kick [VPW2, No Mercy]
- DDT [VPW2, 2K]
- Death Valley Driver [VPW2, 2K, No Mercy]
- Diamond Dust [VPW2, No Mercy]
- Diving Body Press [VPW2, No Mercy]
- Diving Headbutt [VPW2, 2K, No Mercy]
- Double Arm DDT [VPW2, No Mercy]
- Double Atomic Drop [VPW2, No Mercy]
- Double Axe Handle [VPW2, 2K, No Mercy]
- Double Suplex [VPW2, No Mercy]
- Double Underhook Suplex [VPW2, No Mercy]
- Dragon Sleeper [VPW2, No Mercy]
- Dragon Sleeper Hold [2K, No Mercy]
- Dropkick [VPW2, No Mercy]
- Elbow Drop [VPW2, No Mercy]
- Elbow to Back of Head [VPW2, No Mercy]
- Electric Chair Drop [2K, No Mercy]
- European Uppercut [VPW2, No Mercy]
- Eye Rake [VPW2, 2K, No Mercy]
- Falcon Arrow [VPW2, No Mercy]
- Fallaway Slam [VPW2, No Mercy]
- Figure 4 Leg Lock [VPW2, No Mercy]
- Fire Thunder [VPW2, No Mercy]
- Fireball [VPW2, No Mercy]
- Fisherman Suplex [VPW2, No Mercy]
- Flying Cross Chop [VPW2, No Mercy]
- Flying Lariat [VPW2, No Mercy]
- Foot Choke [VPW2, No Mercy]
- Forearm Smash [2K, No Mercy]
- Frankensteiner [VPW2, No Mercy]
- Frog Splash [VPW2, 2K, No Mercy]
- Front Dropkick [VPW2, No Mercy]
- Front Kick [VPW2, No Mercy, Tekken]
- Front Special Grapple [VPW2, No Mercy]
- Full Nelson Face Drop [2K, No Mercy]
- Full Nelson Slam [2K, No Mercy]
- German Suplex [VPW2, 2K]
- German Suplex Pin [2K, No Mercy]
- Giant Headbutt [VPW2, No Mercy]
- Goku-raku Stretch [VPW2, No Mercy]
- Guillotine Drop [2K, No Mercy]
- Half Nelson Suplex [VPW2, No Mercy]
- Headbutt to Groin [VPW2, No Mercy]
- Headlock [VPW2, No Mercy]
- Headlock Takedown [VPW2, No Mercy]
- High Kick [VPW2, No Mercy]
- Iron Claw [VPW2, No Mercy]
- Jab [VPW2, No Mercy, Tekken]
- Jawbreaker [VPW2, No Mercy]
- Jumping Axe Kick [VPW2, No Mercy]
- Jumping Heel Kick [VPW2, No Mercy]
- Jumping Karate Kick [VPW2, No Mercy]
- Jumping Knee Strike [VPW2, No Mercy]
- Kick [VPW2, No Mercy]
- Knee Drop [2K, No Mercy]
- Knee Stomp [VPW2, No Mercy]
- Leg Drop [VPW2, No Mercy]
- Low Blow [VPW2, 2K, No Mercy]
- Manhattan Drop [VPW2, No Mercy]
- Middle Kick [VPW2, No Mercy]
- Missile Dropkick [VPW2, No Mercy]
- Mongolian Chop [VPW2, No Mercy]
- Multiple German Suplex [2K, No Mercy]
- Overhand Slap [VPW2, No Mercy]
- Pedigree [VPW2, No Mercy]
- Phoenix Splash [VPW2, No Mercy]
- Piledriver [VPW2, 2K]
- Poison Mist [VPW2, No Mercy]
- Powerbomb [VPW2, 2K]
- Powerslam [VPW2, No Mercy]
- Rear Naked Choke [VPW2, No Mercy]
- Release German Suplex [VPW2, No Mercy]
- Reverse DDT [VPW2, 2K]
- Reverse DDT Drop [VPW2, No Mercy]
- Reverse Suplex [2K, No Mercy]
- Rings of Saturn [VPW2, No Mercy]
- Rolling Sobat [VPW2, Tekken]
- Rolling Wheel Kick [VPW2, No Mercy]
- Roundhouse Kick [2K, No Mercy]
- Running Knee Strike [2K, No Mercy]
- Russian Leg Sweep [VPW2, No Mercy]
- School Boy [VPW2, No Mercy]
- Senton Splash [2K, No Mercy]
- Sharpshooter [2K, No Mercy]
- Shooting Star Press [VPW2, No Mercy]
- Shoulder Tackle [VPW2, 2K]
- Shoulder Thrusts [VPW2, No Mercy]
- Sidewalk Slam [VPW2, No Mercy]
- Six Seconds Magic [VPW2, No Mercy]
- Small Package [VPW2, 2K, No Mercy]
- Snap Suplex [VPW2, No Mercy]
- Spear [VPW2, 2K, No Mercy]
- Spinning Falcon Arrow [VPW2, No Mercy]
- Spinning Toe Hold [VPW2, No Mercy]
- Spiral Bomb [VPW2, No Mercy]
- Stalling Brainbuster [VPW2, No Mercy]
- Stalling German Suplex [VPW2, No Mercy]
- Stalling Piledriver [VPW2, No Mercy]
- Standing Armbar [2K, No Mercy]
- STF [VPW2, No Mercy]
- Stomp [VPW2, No Mercy]
- Straight Punch [VPW2, No Mercy]
- Superplex [VPW2, No Mercy]
- Suplex [VPW2, 2K, No Mercy]
- Suplex to Outside [VPW2, No Mercy]
- Surfboard Stretch [VPW2, No Mercy]
- Texas Cloverleaf [VPW2, No Mercy]
- Throat Thrust [VPW2, No Mercy]
- Tiger Driver [VPW2, No Mercy]
- Tiger Suplex [VPW2, No Mercy]
- Toe Kick [No Mercy, Tekken] — no VPW2/2K record; nothing changed, recorded for when NM/Tekken wire in
- Tombstone Piledriver [VPW2, 2K, No Mercy]
- Top Rope Brainbuster [VPW2, 2K]
- Tornado DDT [VPW2, No Mercy]
- Triangle Hold [VPW2, No Mercy]
- Triple Powerbomb Pin [VPW2, No Mercy]
- Turnbuckle Powerbomb [VPW2, No Mercy]
- Ultimate Punching [VPW2, No Mercy]
- Wishbone Split [VPW2, No Mercy]

## What changed per PR

### PR #128 — VPW2 (`muse/m1-vpw2-movesets`), 1 follow-up commit

- 98 per-wrestler JSONs: `display_name` inserted right after `move_name`
  on the 2,574 records whose names collide (126 distinct names). Names
  unique to VPW2 got no field at all. Example: `"move_name": "Chokeslam"`
  followed by `"display_name": "Chokeslam (VPW2)"`.
- `moveset_sources_vpw2.json` (registry): same 2,574 `display_name`
  fields after `move`, verified multiset-identical to the per-wrestler
  files.
- `assets/moves/move_name_index.json`: new cross-source index (see above).
- `assets/moves/vpw2/README.md`: short "Display names" section documenting
  the field, the index, and the generator caveat.
- Not touched: `vpw2_slot_map.json`, `vpw2_roster.json`,
  `tools/moves/build_vpw2_movesets.py` (byte-identical).
- The generator was NOT used to regenerate: it has no collision
  knowledge, and re-running it would drop the `display_name` fields
  (plus rewrite the `generated` timestamp). Edits were made in place by
  text insertion, so every diff is purely added lines. Until the
  generator consumes the index, re-run the N1 step after any
  regeneration — noted in the README and the index.

### PR #127 — 2K DataTable (`muse/m2-datatable-anim`), 1 follow-up commit

- `unreal/Content/Bannon/Data/DT_BannonMoves_2K.json`: 37 rows' `DisplayName`
  gained " (2K)" (e.g. "Chokeslam" → "Chokeslam (2K)"). The DataTable has
  no `move_name` field: `MoveID` is the untouched identity
  (byte-identical on every row), and `DisplayName` is already the display
  field, so the parenthetical goes there — presentation, not a rename.
  All other fields on all 181 rows byte-identical.
- The 6 Position rows (Irish Whip, Strong Irish Whip, Collar-and-Elbow
  Lockup, Toss From Ring, Roll Into Ring, Apron Drag-Out) do not collide
  with any move name and stay bare.
- The 37 rows: Ankle Lock, Boston Crab, Brainbuster, Chokeslam,
  Death Valley Driver, Diving Headbutt, Double Axe Handle, Eye Rake,
  Frog Splash, Low Blow, Small Package, Spear, Suplex, Tombstone
  Piledriver (the 14 three-way names) + Backslide Pin, Dragon Sleeper
  Hold, Electric Chair Drop, Forearm Smash, Full Nelson Face Drop,
  Full Nelson Slam, German Suplex Pin, Guillotine Drop, Knee Drop,
  Multiple German Suplex, Reverse Suplex, Roundhouse Kick, Running Knee
  Strike, Senton Splash, Sharpshooter, Standing Armbar (16 with
  No Mercy) + DDT, German Suplex, Piledriver, Powerbomb, Reverse DDT,
  Shoulder Tackle, Top Rope Brainbuster (7 with VPW2).

### PR #126 — WMXIX (`muse/m4-wmxix-moves`), no commit

- Verified: 1,905 clips, 0 assigned move names (`move_name: null`,
  `assignment: "unassigned"`, counts block `clips_assigned_move_name: 0`).
  0 names = 0 conflicts. No commit; the rule applies when W7 assigns
  names. A comment on the PR notes the index location.

## Flags for Mars (no disambiguator invented)

### 1. Within-VPW2: same name, different clip — systematic, not rare

95 VPW2 names map to 2+ clips (full list in the index under
`within_source_flags.VPW2`, with clip ids and categories):

- **85 differ by category** — the same name in different positions (e.g.
  "Elbow" as a strike vs a grapple, "Armbar" in 5 clips across
  categories). The anim varies by slot; that looks like how VPW2 works,
  not a data error.
- **10 share one category AND slot**: Axe Kick, Enzuigiri, Flying Kneel
  Kick (3 clips), Jumping Kneel Kick, Rolling Wheel Kick, Running
  Shotei, Sobat, Soccer Kick, Step Jab, Vader Hammer. 8 of the 10
  partition by wrestler (per-wrestler versions — e.g. Soccer Kick:
  29 wrestlers use `VPW2_ANIM_2FA0`, Kawada alone uses `VPW2_ANIM_2FAE`).
  2 are same-wrestler same-slot: **"Step Jab" (Ogawa, 2 clips)** and
  **"Vader Hammer" (Vader, 2 clips)** — the sharpest cases.
- **394 per-wrestler cases overall** (45 distinct names): within a single
  wrestler's moveset the same name maps to multiple clips — e.g. "Step
  Kick" for 73 wrestlers, "Elbowdrop" for 51, "Stomping" for 41. Full
  list in the lane workdir (`data/vpw2_per_wrestler_multi.json`).

Question for Mars: does a display name need slot/position context within
a source, or is name + source enough (the slot identifies the context,
the name identifies the move)? No disambiguator invented here.

### 2. Within-No-Mercy: 209 names, 2+ anims

Same name in different menu categories with different anim_ids (e.g. the
same strike name in Front Grapple Weak and elsewhere). No Mercy isn't
wired yet; flagged in the index for when it lands.

### 3. VPW2 numeric "names" are taunt IDs, not names

112 numeric-only names ("006"–"226", 461 moves) are Standing/Introduction
Taunt entries whose "name" is a taunt number. They collide with nothing
and got no parenthetical. If real taunt names are ever found, these
should be renamed at the source (W2/M1), not parenthesized here.

### 4. Near-misses: Stomp 1 / Stomp 01, Stomp 2 / Stomp 02

VPW2 has "Stomp 1"/"Stomp 2"; No Mercy has "Stomp 01"/"Stomp 02" — the
same move number, different zero-padding. Display strings differ, so no
collision today and no parenthetical added. Flagged for Mars to rule
whether padding-insensitive matching should apply.

## Verification (all passed, `n1_verify.py`, 19 checks)

- All 103 edited JSON files parse (98 per-wrestler + registry + DT + index).
- Diffs are exactly the intended lines: per-wrestler +2,574 added
  `display_name` lines, 0 deletions; registry +2,574, 0 deletions;
  DT 37 lines changed, all `DisplayName` values; README additions only.
- Base fields unchanged: `move_name`/`clip`/`move_id` identical on all
  14,118 VPW2 moves; registry moves identical apart from `display_name`;
  DT rows identical apart from `DisplayName`; row keys unchanged.
- Registry ↔ per-wrestler `display_name` multisets identical.
- **Collision recount = 0** across effective display names (VPW2
  `display_name`-or-`move_name`, DT `DisplayName`, sibling file as-is,
  No Mercy future " (No Mercy)" forms).
- Downloads verified byte-identical to branch blobs (SHA check, 103/103
  VPW2 + DT + clips.json) before editing; No Mercy local copy verified
  identical to western-heart main (blob SHA match).
- Sibling branch `muse/web-upgrade` read-only (API reads only); HTML
  engine files and Grok Bot's branches untouched. No merges.
- Commits made via the Git Data API (blobs/trees/commit/ref, every blob
  SHA verified against local `git hash-object`, refs verified after
  update). A plumbing `git write-tree` + push was tried first but the
  partial clone triggered a 238MB+ promisor fetch of tree objects that
  kept growing through the saturated sandbox proxy (an 18GB UnrealEngine
  clone is running concurrently); the API path completed both commits in
  59s. No checkout was ever performed, hooks were disabled, no repo code
  was executed; the sandbox `/tmp` was full (512M tmpfs, other lanes'
  scratch), so the clone and scratch live in this lane dir.

## Lane files

- `N1_MOVE_NAMES.md` — this report
- `n1_analyze.py`, `n1_collisions.py`, `n1_apply.py`, `n1_index.py`,
  `n1_verify.py`, `n1_commit.sh` (git-plumbing attempt — superseded),
  `n1_commit_api.py` (the commit path that worked) — the lane's scripts
  (all written for this lane; no repo code was run)
- `new-heads.json` — the two new head SHAs
- `data/collisions.json` — the 143 collisions with sources
- `data/name_sets.json`, `data/rep_spellings.json` — per-source name sets
- `data/vpw2_within.json`, `data/vpw2_within_detail.json` — the 95
  within-VPW2 multi-clip names
- `data/nm_within.json` — the 209 within-No-Mercy multi-anim names
- `data/vpw2_per_wrestler_multi.json` — the 394 per-wrestler cases
- `data/edited/` — the edited file copies (pre-commit state)
- `data/` — the verified branch downloads (pre-edit state)
- `bannon-clone/` — blob:none partial clone (plumbing only, no checkout)
