# Gap list item 5 — approved rebrands (free-only)

Owner approval 2026-11-22: the three community-mod parallels are approved
as Bannon canon rebrands.

| Branded source | → Bannon canon brand | Ring | Accent / tagline |
|---|---|---|---|
| JCW Lunacy (T-MAX community 2K26 mod pack) | **NETFED** | 18 ft | `#2980f0` — GONE VIRAL |
| GM Construct (community 2K26 mod pack) | **PROVING GROUND** | 20 ft | `#7f8c8d` — PROVE IT |
| Nuketown (Prince, Call of Duty map) | **SANDLOT** | 16 ft | `#b8862f` — BACKYARD WARFARE |

## Free-only — do not pay for anything

None of the three sources is WWE and none is from the books. JCW Lunacy
and GM Construct are community 2K26 mod packs. Nuketown is a paid community
arena ($10/mo Patreon, Prince) — **its paid source was NOT pulled**.
Sandlot is a free-only Bannon-original equivalent.

## Changes

- `docs/ARENA_MAP_WWE.md` — new section "Approved rebrands — gap list
  item 5 (APPROVED 2026-11-22, free-only)" with the three mappings,
  sources, ring sizes, palettes and taglines.
- `src/data/arena_reskin.ts` — `BANNON_ARENA_TARGETS` gains `netfed`,
  `proving`, `sandlot` (6 → 9 targets). `BannonArenaTarget` gains optional
  `tagline`, `accent`, `ringSizeFt`, `source` fields; existing six targets
  untouched. No behaviour change — `createReskinPlan` /
  `applyReskinPlan` work as before.
- `CHECKPOINT.md` — one add-only entry recording the approval and this PR
  (fill in the PR number on open; the patch ships `PR #___`).

## Verification

- Patches in this PR's companion folder apply cleanly against
  `muse/web-upgrade` head (`git apply --check` passed; patched files match
  the intended new files exactly).
- `arena_reskin.ts` brace/paren/bracket balance checked; new entries carry
  all specified values (palettes, sizes, taglines, sources).

## Out of scope

- No asset downloads, no paid pulls, no logo art, no arena geometry.
- The other gap-list items (§7.1–7.4, 7.6–7.10 in the rebrand notes) are
  untouched and still await owner calls.
