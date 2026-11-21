# RESUME: menu-layouts WE follow-up (blocked on GitHub rate limit)

## Status (2026-11-21 ~01:54 UTC / 2026-11-20 ~20:54 EST)
- muse/ui-themes: LANDED + VERIFIED. New head
  5241ffcffab462f1f3c76ded83a6ef529613bd92 (parent 2395b312).
  All 12 blob SHAs match local files. PR #181 now has 3 commits.
- muse/menu-layouts: STAGED, NOT landed. The landing script hit GitHub's
  SECONDARY rate limit (HTTP 403 "API rate limit exceeded for user ID
  197314870", request ID FA6D:17F558:673090:B49DC0:6B00F9B9, 01:54:03 UTC)
  on the FIRST blob POST — nothing was written to the branch. Branch
  is still at d273a0b147aafd003fd59c6f8375a636aa9a7c3d.
  The authenticated core quota is FINE (3,600/5,000 remaining, resets
  02:17:27 UTC / 21:17:27 EST) — this was a burst/secondary limit from
  the ui-themes landing (12 large blobs in 108s) + other lanes' traffic.
  Per the rate-limit hard-stop rule, this lane did NOT retry, delegate,
  or schedule the landing. A later run may retry it.

## Retry (one command, after the burst window passes — ~10-30 min is ample)
  cd ~/workspace/bannon-we-theme
  GH_TOKEN=$(grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' ~/workspace/mpersona-scaffold/.env | cut -d= -f2-) node ~/workspace/bannon-staged-landings/land_followup.cjs config-we-menu-layouts.json

- The script re-checks expectedHead (d273a0b1) and aborts on mismatch.
- Stage dir: ~/workspace/bannon-we-theme/stage-menu/ (8 files, 9.0M).
- Config: ~/workspace/bannon-we-theme/config-we-menu-layouts.json.
- Gitleaks already run on the stage: 52 findings, all pre-existing
  generic-api-key in the two HTML files (26 each, max line 40030);
  0 in new files. No need to re-scan unless files change.
- After landing: verify with `git hash-object` on each stage-menu file
  vs the blob SHAs the script prints, then report the new head to the
  deploy coordinator (it re-merges #181/#182 with the new heads).

## Also still owed (separate, small)
- Live-fight HUD screenshot (hud-we.png is STAGED — bar widths set by
  hand, dark backdrop). Two full-engine capture attempts failed on VM
  saturation (run 2 stalled at load 58; re-attempt reached MENU at
  402.8s then the node process died silently as load climbed to ~28).
  When the VM is quiet: rebuild the test build if the brick changed,
  run `node capture_we.cjs` in test/ (background, ~15-30 min), and land
  the live hud-we.png as a small evidence follow-up on muse/ui-themes.

## Cleanup (only AFTER the menu-layouts landing verifies)
- Delete ~/workspace/bannon-we-theme/ (30M) — everything will be in the
  two PR branches by then. Do NOT delete before; the stage dirs and
  configs are the landing inputs.
