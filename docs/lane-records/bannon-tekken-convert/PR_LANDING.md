# Trap Shinobi PR — Landing Record (2026-11-21 ~06:10 EST)

## Result

**Bannon PR #219** — https://github.com/mhvnsnt/Bannon/pull/219
- Branch `muse/trap-shinobi-tekken8` @ `3a12191d642decfebb995b19b469f318b07e4c3f`
- Base `muse/web-upgrade` @ `2bf2c80e`
- Open, mergeable (`mergeable: true`, `mergeable_state: unstable` — same systemic CI pattern as the other open PRs; failing checks on the base, not a conflict from this PR)
- 6 files, +213/−0, 0 deletions. No merges.

## What landed

- `assets/characters/trap_shinobi/trap_shinobi.glb` (73,825,892 B, sha256 `31881e293da0e3b9202b1546eba336078d7bec354cc6a31551dbcacdf5df68f2`, blob `57b37d4a…`)
- `assets/characters/trap_shinobi/README.md` (blob `b56c20d2…`)
- `assets/characters/trap_shinobi/TEKKEN_PIPELINE.md` (blob `a98d2731…`)
- `assets/characters/trap_shinobi/renders/{front,back,final_verify}.png` (blobs `5f0b7b03…`, `c8586c71…`, `c1982491…`)

## Verification (all live)

- GLB sha256 matches the conversion lane's record exactly (73,825,892 bytes).
- Branch head local == remote (`3a12191d…`).
- Blob SHAs via Git Data API tree: 6/6 match local `git hash-object`.
- Tree diff vs base: exactly the 6 additions, 0 deletions, 0 modifications (tree 11,995 → 12,001 paths). NO-SPARSE-COMMIT check passed.
- Gitleaks: 0 findings on the new files.
- Verification comment posted on the PR: https://github.com/mhvnsnt/Bannon/pull/219#issuecomment-7061685622

## Notes / deviations from the resume path

1. **Sparse-checkout deviation (deliberate):** the resume path said `git sparse-checkout set assets/characters docs`. I set `assets/characters/trap_shinobi` only. Checking out all of `assets/characters` would have downloaded ~1.3 GB of GLBs for no benefit (the target directory didn't exist on the branch yet, so nothing needed downloading). The index still holds all entries; the commit's tree was verified complete (base tree + exactly the 6 new files). All docs went under `assets/characters/trap_shinobi/` alongside the GLB, so `docs/` was never needed.
2. **No execution-risk flag fired** during this lane (the flag the previous lane hit on its clone did not recur). Mars's 2026-11-20 ~20:53 go-ahead was in the brief and would have covered it.
3. **Push config:** `http.postBuffer 1G` + `http.version HTTP/1.1` set preemptively (the render-fix lane's 408 lesson). Push took ~51s, no retry needed. GitHub returned the advisory GH001 large-file warning only.
4. **Credential helper:** set persistently in the clone (`store --file /home/hatch/.git-credentials-bannon`) — the previous lane's one-shot `-c` flag issue did not recur.
5. **No re-conversion done.** The ESNOL "Ninja For Everyone" mod remains a recorded dead end (redirect files only, no model data).

## Scripts (in this workdir)

- `open_pr.py` — opened PR #219 via the API (reads PAT from mpersona-scaffold .env at runtime; no secrets in the file).
- `verify_pr.py` — branch-head + blob-SHA + mergeable-state verification.
- `post_verify_comment.py` — posted the verification comment.
