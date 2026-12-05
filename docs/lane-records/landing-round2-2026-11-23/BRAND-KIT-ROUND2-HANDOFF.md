# Brand Kit Round 2 — HANDOFF to the round-2 landing coordinator

**Date:** 2026-11-24 ~00:55 EST
**From:** brand-ads round-2 lane (`~/workspace/bannon-brand-ads-2/`)
**To:** land-everything round-2/round-3 coordinator

## The kit grew — land the EXTENDED kit

Mars ordered 7 more brands advertised (2026-11-24 ~00:05). The brand kit
at `~/workspace/bannon-2k26-arena-rebrand/brand-kit/` was extended in
place and its `INDEX.md` updated. **The kit had not landed yet when
round 2 finished — land the extended kit as one; do not land the old
9-ad version.**

## What is in the kit now (60 files, ~32 MB)

- `generated/ads-1024x256/` — 15 ads (9 round-1 + 6 new)
- `generated/ads-512x128/` — same 15 ads, half size
- `generated/signs-1024x1024/` — **NEW dir**, 7 square sign plates
- `pulled/logos/` — 11 files (5 round-1 + 6 new)
- `pulled/arenas/` — 5 files (unchanged)
- `pulled/shows/` — **NEW dir**, 3 files
- `pulled/games/` — 3 files (1 round-1 + 2 new)

## New files (30)

Ads (both sizes): `ad_dreamgirl`, `ad_cape_jones`, `ad_god_molecule`,
`ad_trippedd`, `ad_wizard_gang`, `ad_mochiichao`.
Signs: `sign_dreamgirl`, `sign_cape_jones`, `sign_god_molecule`,
`sign_trippedd`, `sign_wizard_gang`, `sign_mochiichao`,
`sign_western_heart` (Western Heart gets a sign only — its ad exists).
Pulled: `pulled/logos/dreamgirl-logo-pink.png`,
`dreamgirl-logo-black.png`, `dreamgirl-masthead.png`,
`dreamgirl-mark-a-ring.png`, `dreamgirl-mark-a.png`,
`mochiichao-leaf-32.png`; `pulled/shows/dreamgirl-cover-ep1.png`,
`capejones-title-card.png`, `capejones-chest-logo-contact.png`;
`pulled/games/western-heart-title-screen.jpg`,
`mochiichao-yogiferno-title.png`.

## Verification

- Every round-2 piece was eye-checked by the lane (text, spelling,
  logos, no mirrored text). Fixes applied and re-checked: Wizard Gang
  subline clipping, mochiichao stray-flame crop, Western Heart sign
  katakana + sun-disc seam. All 6 ads (1024) + all 7 signs PASS; 2×
  512 spot-checks PASS.
- Nothing was pushed to any repo by this lane. The kit lands through
  you, as before (same destination as the round-1 kit landing).

## Notes for the landing

- The round-1 INDEX note "Western Heart: no repo art exists" is
  corrected in the updated INDEX — real WH title art was found in the
  western-heart repo and pulled. The generated `ad_western_heart` is
  kept as-is; only the sign uses the real art.
- Round-2 builder: `~/workspace/bannon-2k26-arena-rebrand/tools/
  build_ads2.py` (also in the lane workdir). It is a tool, not kit
  content — land it with the rebrand tools if those are landing,
  otherwise leave it in the workdir.
- Full per-brand sourcing + search record: lane
  `HANDOFF.md` in `~/workspace/bannon-brand-ads-2/` (+
  `repo-logo-search.log`, `pulled-manifest.txt`).
