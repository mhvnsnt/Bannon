# Push resume — move variants pinning pass (2026-11-21)

## Status: WORK COMPLETE, PUSH BLOCKED ON APPROVAL

All analysis, pinning, verification, and staging are done. The only remaining
steps are the GitHub push + PR, which need Mars's approval on the cards.

## What happened

- `create_branch` (muse/move-variants-pin from muse/wrestling-arcade) was
  called 2026-11-21 ~12:0x. The approval card sat unanswered for ~30 min and
  timed out: `approval_expired`, approval_id
  `connector-attempt-7770205c9f0f08a39e17e62a70aa9a8c7e8117fafea48e1830a03f8eaaa20a63`.
  The error said "The action was not performed."
- **Branch existence is UNVERIFIED.** The MCP read tools do not reliably
  honor the branch parameter — control test proved it: `list_commits` and
  `get_file_contents` on a definitely-nonexistent branch
  (`muse/definitely-not-a-branch-xyz`) returned the same results as on a
  real branch (head a27baf73, roster SHA 96a294b4). Do NOT assume the branch
  exists; the retry below settles it (create fails cleanly if it exists).

## Staged files (ready to push, 11 files, 204 KB)

- Source dir: `~/workspace/moveset-variants/staging/` (repo-relative layout)
- Manifest: `~/workspace/moveset-variants/push-manifest.txt`
  (NUL-delimited, 11 paths)
- Files: 7 pinned wrestler JSONs + roster.json under
  `moveset-creator/app/data/`; `2k26-mapping.json`, `pin-plan.json`,
  `VARIANTS-REPORT.md` under `docs/moveset-fill/`.

## Pre-push verification already done

- muse/wrestling-arcade head at check time: `a27baf730d32aa13b48df114813553b59b06b286`
  (PR #249 merge, 2026-11-21T15:55:00Z).
- All 8 existing files' remote blob SHAs matched the local run #4 files
  exactly (akira b9bb7242, d-lo-brown d5c58e76, great-muta fb358fb2, jamal
  8b41c2e3, keiji-mutoh b9d302e0, shinsuke-nakamura 757348d0, vader c9739bf5,
  roster.json 96a294b4). No divergence.
- The 3 new paths (2k26-mapping.json, pin-plan.json, VARIANTS-REPORT.md)
  confirmed absent on the branch.
- NOTE the MCP branch-parameter quirk above: re-verify the head SHA before
  pushing (the snapshot-push procedure requires it anyway).

## Resume steps (run when Mars is watching to approve the cards)

1. **Create the branch** (approval card #1):
   ```
   /opt/hatch/bin/github call-tool --name create_branch --arguments-json '{"owner":"mhvnsnt","repo":"Bannon","branch":"muse/move-variants-pin","from_branch":"muse/wrestling-arcade"}'
   ```
   If it fails "already exists", the timed-out call DID create it — proceed.

2. **Re-verify the head** (read-only): `list_commits` on the new branch
   should show head a27baf73 (or newer if the base moved — if it moved,
   re-check the 8 file SHAs before pushing).

3. **Push the snapshot** (approval card #2):
   ```
   /opt/hatch/bin/github push-files --owner mhvnsnt --repo Bannon --branch muse/move-variants-pin --message "Move variants: pin 193 real 2K26 moves into 7 wrestlers (Nakamura Kinshasa, Muta Shining Wizard, Vader Bomb, Lo Down, Samoan Splash...)" --source-dir ~/workspace/moveset-variants/staging --paths-file ~/workspace/moveset-variants/push-manifest.txt
   ```

4. **Verify**: list_commits on muse/move-variants-pin shows the new commit;
   get_file_contents SHAs for the 7 wrestler files differ from the old ones
   (they should — content changed).

5. **Open the PR** (approval card #3):
   ```
   /opt/hatch/bin/github call-tool --name create_pull_request --arguments-json '{"owner":"mhvnsnt","repo":"Bannon","title":"Move variants: pin 193 real 2K26 moves into 7 wrestlers","head":"muse/move-variants-pin","base":"muse/wrestling-arcade","body":"..."}'
   ```
   PR body: 193 real 2K26 moves pinned (28 empty slots, 41 finisher blocks,
   124 generic-fill replacements); library additions 0 (all variants already
   present — see VARIANTS-REPORT.md); fill 55,410 -> 55,438 slots; gates all
   pass (pins B 0, dives C 0, strikes C 8, flyer 5.3, taunt 48.1); dives A
   0 -> 8, all real 2K26 finisher/apron placements. No merge without Mars's
   visual confirmation.

6. **Write the sync record** at
   `~/workspace/moveset-variants/staging.muse-github-snapshot-sync.json`
   (adjacent to the source dir, per the snapshot-push guide) with the
   confirmed commit SHA + the 11 paths. Only after confirmed success.

## Workdir contents

- `pin_preview.py` / `pin_preview.json` / `pin_preview.out` — the pin plan
- `apply_pins.py` / `apply_log.json` — applied 193 pins to creator-v5/
- `audit_compact.py` / `audit_baseline.json` / `audit_v5.json` — gate audit
- `creator-v5/` — updated wrestler files + roster.json + wrestlers-all/
- `2k26-mapping.json`, `pin-plan.json`, `VARIANTS-REPORT.md` — the PR docs
- `diff1.py` / `diff1.json` / `diff1.out` — the 2K26 diff
- `fill_movesets.py`, `verify_vs_2k26.py`, `audit_mismatches.py`,
  `real2k26_movesets.json` — pipeline + verification sources (from repo)
