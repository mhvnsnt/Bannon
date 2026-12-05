# Land expanded-moves-pull + grok-declined-items (round 2): 2,007 files

Round 2 landing, survey lane S4 (hunts + docs). Lands the expanded-moves
research pull and the grok-declined work product — 2,007 files, ~110.8 MB,
pure additions, no existing file modified. Base `muse/web-upgrade`.

- `docs/expanded-moves-pull/` (new) — 754 files: DefJam / Urban Reign / AKI /
  Backyard Wrestling decomp sources + notes, with PROVENANCE.md + SHA256SUMS.
  Contains GPL-3.0 code (`thiagordsfx/urban-reign-recomp`,
  `jcsix694/def-jam-vendetta-recomp`) alongside MIT sources; repo is private
  with no distribution — landed with LICENSE files + PROVENANCE.md intact,
  GPL parts segregated as they already are (decision item D4, land as-is).
- `docs/grok-declined-items/` (new) — 1,253 files: lane-jp-sourcing (VPWStudio
  C#, vpw2-decomp asm, menubg/vpw2romid/vpwspal tools), lane-2k staging
  (push2–6), lane-multisource indexes. The "declined" label's meaning is
  unverified (no README explains it); the content is real work product and
  Mars ordered everything landed (decision item D5, land as-is).

16 commits (expanded x6 / grok x10). Every dest was re-verified absent from
the fresh `muse/web-upgrade` tree before pushing; blob SHAs verified against
local files after push (see lane workdir
`landing-round2-2026-11-23/lane-hunts-docs/`, batches `m-*.tsv`).

**Do not merge here** — handoff to the Bannon merge coordinator (web-upgrade
merges belong to the coordinator, same as round 1).
