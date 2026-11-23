# 2K26 Hidden Finds — wired up (PR: hidden-wireup-2k26)

Mars's order (2026-11-22 ~19:46): wire up ALL hidden WWE 2K26 finds 100% —
everything named + used. Plus his ~20:47 order: ALL model_sources characters
on the roster (737 after the Raja fold PR #439 removed SHINSUKE_NAKAMURA).

## What this PR does

- **36 renames**: numbered `2k26_NNN` placeholders get their real wave-2 names
  (Byron Saxton, Paul Bearer, Jimmy Hart, Captain Lou Albano, Doink the Clown,
  Triple H '08, …) in roster.json + model_sources.json + the moveset index +
  moveset priority, in place. 16 are descriptive working labels (no personal
  name in the 2K26 files); the rest are wave-2 profile-table names.
- **BRICK LUSTER** (Mars's own canon name, 2026-11-22): replaces `2k26_264` in
  all four files. Main attire Brock '01 (charId 264, unique 254-slot moveset,
  exclusive move 54742); era attires 343 (modern) + 1423 ('13), shared with
  `finxsse` (untouched — the blend stays as the style basis).
- **TOM** (charId 822): `2K26_822` → `TOM` + new roster/index/priority `tom`.
  Wave-2 proved 822 is TOM (@CameraGuyTom), not Ricochet — the_aerialist's
  notes carry the correction; 822 stays listed there until Mars/working-game
  rules on the split.
- **Roster gap closed**: 651 → 744 roster entries (+93). Every model_sources
  character is now on the roster except RIC_FLAIR (his pickable form is the
  registry character RONALD_SLUMP_JR; renaming to Donny Jr. is Mars's call per
  the alias module) — BRADSHAW is covered by roster `secretary_of_defense`
  (alias), AKIRA_TOZAWA by roster `akira`. RAJA_ASCENDANT was already on the
  roster via the Raja fold PR #439 (which also landed the v6 era GLB as his
  default); this PR wires raja's moveset (charId 630) in the index + priority.
- **Real movesets wired where verified**: 9 new index entries + 39 new priority
  entries (incl. 30 referee model variants on their base slots 255/259/260/261).
  No invented move IDs. Shared charIds follow the charId-114 precedent.
- **New data files**: `assets/data/2k26-teams.json` (40 teams + TBD faction +
  14 faction slots), `2k26-dlc-codenames.json` (107), `2k26-referee-eras.json`
  (61 era-look records + 21 named referees), `2k26-hidden-finds.json` (finds 1–44).
- **HTML**: the 2 inline blob lines regenerated in `BANNON_v150.src.html` +
  `BANNON_v150.html` (src == dist verified byte-for-byte).

## Flags for Mars / follow-up lanes

- **665 Daphanie LaShaunn vs Aja Smith**: profile table + RefereeSelect both
  say Daphanie LaShaunn; model files say Aja Smith. Wired as Aja Smith (real
  GLB in hand); the conflict is in the 2k26_665 bio + the referee-eras file.
- **Melissa Kennedy**: wired to Stephanie's wrestler moveset (147) as the
  blend primary. Chyna 839/1399 + Stephanie 565 are available — the
  canon-matching lane owns the blend decision.
- **Black Tiger 'Onyx Stripe'**: the ms canon_name is an UNAPPROVED lane
  proposal (#234) — the roster entry stays Black Tiger with canon_name null.
- **No priority entries** for gap characters with no verified moveset anywhere
  (2K-mod-only people) — same as the 106 pre-existing roster ids without
  priority entries (incl. mammoth/the_animal). The moveset program owns those.
- **cody_callahan** has no priority entry (pre-existing gap, not this PR).
- **Doink the Clown** appears twice on the roster (978 + 983, two slots) with
  the same display name — the select screen may want a disambiguator later.
- The Brock '01 mod hunt is DONE (2026-11-22): a FREE era-accurate 2002 Brock
  Lesnar 2K19 .pac (Maze, `ch78102`, 51.8 MB, verified on disk) is downloaded
  in `~/workspace/bannon-hidden-wireup/brock-mod-hunt/` and awaits conversion
  as BRICK_LUSTER's default (report: `brock-mod-hunt/REPORT.md`).
