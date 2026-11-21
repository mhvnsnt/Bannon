# VPW2 + KoC2 moves in Bannon

Every move from Virtual Pro Wrestling 2 (N64, 2000) and King of Colosseum II
(PS2, 2004) for the 47 wrestlers who appear in both games — shared AND unique
to each game — wired into Bannon's move library. Built 2026-11-20 from the
move-by-move side-by-side (`koc2-vpw2-moveside/side-by-side.json`).

## Counts

| | |
|---|---|
| Wrestlers | 47 (44 with movesets in both games, 3 VPW2-only) |
| Move instances (per wrestler) | 8,482 (3,752 VPW2 + 4,730 KoC2) |
| Distinct moves in the library | **1,515** (560 VPW2 + 955 KoC2) |
| Names in both games | 160 |
| Display names prefixed | 344 (320 cross-game + 24 vs existing Bannon names) |
| Display-name collisions | **0** |
| Clip-linked | 560 (every VPW2 move) |
| Clip gaps | 955 (every KoC2 move — MVS motion undecodable yet, see gaps.md) |
| Playable in Bannon right now | 5 (same-named exact AKI clip already banked) |
| Shared-move links | 297 entries (101 exact pairs + 47 family pairs) |

## Naming (Mars, 2026-11-20)

Collisions are disambiguated by source game, prefixed: **"VPW2 Elbow"** /
**"KoC2 Elbow"**, numbered ("KoC2 Elbow 2") only if the prefixed form still
collides (0 needed in this batch). A name is prefixed when:

1. the same move name (ignoring spacing/punctuation — the two translations
   differ: "Bodyslam" vs "Body Slam") exists in both games, or
2. the plain name collides with an existing Bannon library / clip-map /
   variant name, or with a 2K DataTable / XIX specials display name.

Same-move spellings inside one game ("Elbow Drop" vs "Elbowdrop") are merged
into one entry; the alternate spelling is kept in `name_variants`.

NOTE: this prefix form governs THIS batch. The earlier parenthetical scheme
("Chokeslam 1 (No Mercy)") is NOT rewritten here — Mars rules on unifying
the two schemes later.

## Files

| File | What it is |
|---|---|
| `move_library.json` | The library: 1,515 entries, one per (game, move). Each entry carries display name, source name, source categories, the 2K-style row/kind (heuristic — see below), the wrestlers who use it, finisher/signature flags, the shared-move counterpart in the other game, and the clip link or gap. |
| `source_clip_map.json` | Display name → SOURCE-game clip. VPW2 clips are western-heart NPY files (`teardown/virtual-pro-wrestling-2/animations/clips/anim_XXXX.npy`); KoC2 entries record the gap. This is NOT the runtime move_clip_map — source clips need AKI→Bannon conversion before they play in-engine. |
| `move_clip_map_additions.json` | 5 entries to merge into `assets/moves/move_clip_map.json` — new display names whose same-named exact AKI clip is already banked in Bannon, so they play NOW. |
| `crossref.json` | Per-wrestler comparison: shared (exact + family), VPW2-only, KoC2-only move lists for all 47. |
| `koc2/<slug>.json` | 44 per-wrestler KoC2 movesets (variant 0, 285 slots): every move with its KoC2 move IDs, slot numbers, slot names, categories, and 2K row. Finisher + signatures with display names. |
| `gaps.md` | Everything NOT wired yet, with the route for each gap. |

## Clip links

- **VPW2 (560/560 linked):** each move links its real VPW2 animation from
  the W2 ROM-verified decode (`decoded_movesets.json`), joined with PR #128's
  clip data (`moveset_sources_vpw2.json`) by file ID for the clip name,
  receiver clip, and frame count. All 560 primary clips and all 351 receiver
  clips were verified to exist as NPY files in western-heart. Irish Whip
  Grapple moves are labeled "X attempt" in the decode — the `decode_label`
  field records that; the clip is the move's animation. Where a move uses
  different animations for different wrestlers, the most common one is
  primary and the rest are in `clip_alternates`.
- **KoC2 (0/955 linked):** the motion data exists (16,660 MVS files in
  `kc2firemvs/`) but the bitstream format has no public doc. Every KoC2
  entry records the gap + the route (see gaps.md). Nothing was silently
  dropped.
- **Playable now (5):** VPW2 Ankle Lock, VPW2 Frog Splash, VPW2 Piledriver,
  VPW2 Spear, VPW2 Spinebuster — their same-named exact AKI clips are already
  banked in Bannon (No Mercy animations, same move family). These are
  fallbacks, not the VPW2 clips; the real VPW2 clip is linked alongside.

## 2K-style rows

Every entry carries `bannon_2k_row` + `bannon_2k_kind`, mapping the source
game's category onto Bannon's 2K-style moveset rows (STANDING, GROUND,
CORNER, ROPE, IRISH_WHIP, APRON, DIVING, SPRINGBOARD, SUBMISSIONS, TAG,
DEFENCE, OTHER — see `docs/MOVESET_2K.md` and `moveset_schema.json`). This
mapping is **heuristic v1**, derived from category names; the raw source
categories are always kept alongside, so a wrong guess is a data fix, not a
re-ingest. The per-wrestler KoC2 files use the same rows.

## Relationship to other PRs

- **PR #128 (VPW2 movesets, 98 wrestlers):** the full per-wrestler VPW2
  files live there — NOT duplicated here. This batch's VPW2 side is the
  library + clip links for the 47 shared wrestlers; PR #128 remains the
  home for VPW2 per-wrestler moveset files.
- **PR #139 (K1 AKI move study):** per-move IK/positioning/reaction study
  data. Library entries here follow the K1 field shape where it fits
  (`move_id`, `name`, `categories`, `source`, attacker/receiver clip
  blocks); IK study numbers come from K1 where a move overlaps — this batch
  does not re-derive them.
- **KoC2 motion:** the VPW2-vs-KoC2 animation side-by-side lane
  (`koc2-vpw2-moveside/anim-side-by-side/`) owns the motion comparison;
  when MVS decoding lands, KoC2 entries get clips the same way VPW2's did.

## Sources

- `koc2-vpw2-moveside/side-by-side.json` — the 47-wrestler comparison
  (VPW2 via the W2 lane's ROM-verified bitstream decode, re-labeled by slot
  from ROM file 0x006C; KoC2 via kactusken's `rosterdb.py`, MIT).
- `bannon-verify-and-complete/lanes/w2-jp-re/work/decoded_movesets.json` —
  VPW2 per-slot animation linkage.
- PR #128 `moveset_sources_vpw2.json` — VPW2 clip names, receiver clips,
  frame counts.
- kactusken `King-of-Colosseum-II-English` `generated/rosterdb-movesets.json`
  (MIT) — KoC2 slot numbers, move IDs, specials.
- M3 lane `collisions/source_name_sets.json` — the existing name universe
  used for the collision check.

## Regenerating

The ingest script lives in the lane workdir (`~/workspace/bannon-allmoves/
ingest.py`, not in the repo — it reads lane workdirs that aren't in git).
Re-run it after any source change; it asserts zero display-name collisions
and re-verifies every VPW2 clip link.
