# tools/other-games — VPW2 / KoC2 registry tooling

Lane (c2) pass 2. No Mercy lives in `assets/moves/no-mercy/` (M3 lane) and its
registry rows are merged by `other-games/pass2/build_pr1.py`; this directory
holds the reusable tool for the other two games.

## build_vpw2_koc2_registry.py

Builds a `moveset_sources.json` overlay for Virtual Pro Wrestling 2 and King
of Colosseum II wrestlers, in the SAME registry schema as the sibling 2k26
data-only rows (e.g. chyna's 2k26 moveset: curated signature/finisher rows
with `clip: null` + a `clip_status` explaining the gap). When clips convert,
re-run the generator and merge the clip values in; the registry, picker,
pools and swap guard need no further change.

```
python3 tools/other-games/build_vpw2_koc2_registry.py [--mode curated|full]
    [--game vpw2|koc2|both] [--out FILE] [--repo-root PATH]
```

* **curated (default)** — KoC2 finisher + signatures only: 44 wrestlers,
  208 rows (44 finishers + 164 signatures). This is what PR-1 merges into
  the runtime registry. VPW2 contributes nothing in curated mode: the VPW2
  data has no finisher/signature signal (0 instances in
  `assets/moves/vpw2-koc2/move_library.json`), so there is nothing to
  curate. VPW2's five AKI fallbacks live in `assets/moves/move_clip_map.json`
  instead (library layer, not registry).
* **full** — every linked named VPW2 move (deduped per wrestler by move
  name) + every KoC2 move: 142 wrestlers, 12,980 rows. For the follow-up
  that merges rows AFTER clip conversion / MVS decoding. Do NOT merge
  full-mode output into the runtime registry today: ~13k null-clip rows
  would bloat the fetched registry with zero runtime effect (`poolFor`
  skips null-clip moves; `vpw2_`/`koc2_` wrestler keys are dormant until a
  roster mapping lands — Mars's call).

Output is deterministic (wrestlers sorted by key, moves in source order), so
re-runs reproduce the merged rows byte-identically.

## Slot mapping (documented heuristics)

VPW2 `bannon_slot` and KoC2 (`bannon_2k_row`, `bannon_2k_kind`) map onto the
registry's COARSE slot vocabulary
(`tools/aki/bricks/BANNON_MOVESET_SOURCES.js`). Slots with no COARSE
equivalent get `slot: null` and the source slot is preserved on the row
(`bannon_slot` / `bannon_2k_row` + `bannon_2k_kind`) so a future COARSE
extension can map them. Never force a wrong mapping.

* VPW2: weak/heavy/special grapples map to the matching light/heavy COARSE
  slot; all dives (springboard, plancha, apron, tope) map to the single
  COARSE dive slot `dive_top_grounded`; taunts use the M3 `taunt` slot
  (inert until the brick maps it). Unmapped: counters, reversals, tags,
  stances, whip counters, evasions.
* KoC2: standing grapples map to front light, refined to back light when a
  slot name is `Rear Grapple` / `Back Mount` / `German Rev.`; standing
  strikes to light neutral; corner/apron grapples to front light; dives to
  `dive_top_grounded`. Unmapped: ground grapples (no COARSE ground-grapple
  slot — pins are not subs), specials, defence (reversals/catches), tags.

## Clips

`clip` is null for every row EXCEPT the five VPW2 moves with a verified AKI
fallback (full mode only): Ankle Lock, Frog Splash, Piledriver, Spear,
Spinebuster — same mapping as
`assets/moves/vpw2-koc2/move_clip_map_additions.json`. `source_clip`
preserves the source reference (`VPW2_ANIM_XXXX` + `clip_file`); KoC2 rows
carry `koc2_move_ids` + `koc2_slots` instead.

## Honest gaps (do not re-litigate)

* **VPW2 clips**: 560 moves clip-linked to western-heart NPY files, 0
  converted to Bannon JSON. Conversion (~911 clips) is a follow-up
  conversion lane's job, not this pass.
* **KoC2 clips**: 0. The MVS motion format has no public decoder (16,660
  MVS files exist; bitstream undecodable). See
  `assets/moves/vpw2-koc2/gaps.md`.
* **Numbered VPW2 names** (`006`, `007`, ...) are placeholders for unnamed
  anims and are excluded from full mode (the library's
  `display_names_numbered: 0` confirms they are excluded upstream).
* **Duplicate signatures**: 5 KoC2 wrestlers list their finisher in their
  signatures list too, and 6 list the same signature twice (the move sits
  in two slots). The generator dedupes by name, finisher wins. (This is
  why the library counts 169 signature instances while the curated output
  has 164 signature rows — the library double-counts the 5
  finisher-signatures.)
* **Roster mapping**: `vpw2_<slug>` / `koc2_<slug>` keys are dormant until
  real wrestlers are mapped to book characters. That mapping is Mars's
  call; this tool does not invent it.
