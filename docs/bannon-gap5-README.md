# Gap 5 rebrands — PR pack (ready to apply / open)

Base: `muse/web-upgrade` in `mhvnsnt/Bannon` (main head `eb352e4`).
Branch for the PR: `muse/gap5-rebrands` → PR vs `muse/web-upgrade`.
Owner approval: 2026-11-22, free-only. No payment, no paid pull
(Nuketown $10/mo Patreon source NOT pulled).

## Files in this folder

- `01-ARENA_MAP_WWE.md.patch` — new "Approved rebrands — gap list item 5"
  section in `docs/ARENA_MAP_WWE.md`.
- `02-arena_reskin.ts.patch` — `netfed` / `proving` / `sandlot` targets in
  `src/data/arena_reskin.ts` + optional `tagline` / `accent` / `ringSizeFt` /
  `source` fields on `BannonArenaTarget`.
- `03-CHECKPOINT.md.patch` — one add-only CHECKPOINT.md entry (ships
  `PR #___`; fill in the real PR number once opened).
- `PR-body.md` — PR title + body to use when opening the PR.
- `README.md` — this file.

Patches verified 2026-11-22: `git apply --check` clean against
`muse/web-upgrade` head; patched files match the intended new files exactly.

PR opened 2026-11-22: **https://github.com/mhvnsnt/Bannon/pull/392**
(branch `muse/gap5-rebrands` → `muse/web-upgrade`, commits `2b7fff67` +
`f18c35e1`). Follow-up commit `f18c35e1` filled in the real PR number
(#392) in CHECKPOINT.md, replacing the `PR #___` placeholder shipped in
patch 03 — the patch files above remain the exact as-first-applied record.

## Apply on a git-authed machine

```sh
git clone git@github.com:mhvnsnt/Bannon.git && cd Bannon
git fetch origin && git checkout muse/web-upgrade
git checkout -b muse/gap5-rebrands
git apply ~/workspace/bannon-gap5/pr/01-ARENA_MAP_WWE.md.patch \
          ~/workspace/bannon-gap5/pr/02-arena_reskin.ts.patch \
          ~/workspace/bannon-gap5/pr/03-CHECKPOINT.md.patch
# After the PR is opened, replace PR #___ in CHECKPOINT.md with the real number.
git add docs/ARENA_MAP_WWE.md src/data/arena_reskin.ts CHECKPOINT.md
git commit -m "Gap 5 rebrands approved (free-only): JCW Lunacy -> NETFED, GM Construct -> PROVING GROUND, Nuketown -> SANDLOT"
git push -u origin muse/gap5-rebrands
gh pr create --base muse/web-upgrade \
  --title "Gap 5 rebrands approved (free-only): JCW Lunacy -> NETFED, GM Construct -> PROVING GROUND, Nuketown -> SANDLOT" \
  --body-file ~/workspace/bannon-gap5/pr/PR-body.md
```

Rules: branch → PR always. Do NOT push to main, no force pushes.
