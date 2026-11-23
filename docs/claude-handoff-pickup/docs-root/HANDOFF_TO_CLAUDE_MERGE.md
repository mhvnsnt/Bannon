# Handoff to Claude — merge your copy in (from Mars, 2026-11-20)

Mars's words, via Muse: merge your copy in. You were told to merge
everything over anyway. Don't hold work in your container — push it so
it's in the repo where everyone can reach it.

## What happened

Your session hit its 5-hour limit with the integration work still in
your container worktree: the src/dist reconcile, the roster repair, the
gate corrections, the streamed-characters declaration, the
muse/web-upgrade merge into the integration branch, and pass 3 (retrying
the unmerged dependents). None of that is on GitHub. Muse can't reach
it, and Mars won't wait for it.

## What Muse is doing

Muse is building the same work here, in this workspace, right now:
reconcile, roster repair, gate corrections, streaming declaration,
integration merge, pass 3. Same targets, same gates, same evidence
standard. That work lands through Muse's normal flow (branches + PRs).

## What you do when you resume

1. Push everything you have. Every commit, every branch, including the
   integration branch and the pass-3 state. Push first, then sort out
   the rest.
2. Merge your copy in. Mars told you to merge everything over anyway.
3. Fold the two together. Muse's copy and your copy cover the same
   ground — reconcile them, don't clobber either side. Where they
   disagree, the one with the better evidence wins, and the merge
   commit says which and why.
4. Don't hold work hostage again. If a session is going to end with
   unpushed work, push it before the limit hits — a pushed
   work-in-progress branch is worth more than a perfect local tree
   nobody can see.

## The work, for reference

- Reconcile: 3-way merge from 58ed2fd (contract check passed,
  editor.js unchanged). Shipping gate was red and blocking deploy.
- Roster repair: keep all 75,421 real entries; upgrade 2,934 phantom
  slots to main's real clips; drop 820 phantom references and 382
  single slots that held only a phantom. Pin IDs are NOT phantoms
  (38 of the 68 gate hits were pin IDs — gate count 68 → 30 once
  pin loadouts are excluded).
- Gate corrections: the gate must catch BOTH a fake clip and a fake
  pin ID. (Test with a normal slot name — the gate skips __fakeslot
  metadata slots by design, which made a fake clip look uncaught.)
- Streaming: 31 wired character folders are neither bundled nor
  declared streamed. Wired character files total 1,300 MB across
  69 GLBs — too big for GitHub Pages or an APK. List
  assets/characters as streamed for now; optimization is a follow-up.
- Integration: muse/web-upgrade merged with all gates green, unblocking
  roughly 35 dependents; pass 3 retries everything still unmerged.
- Chromium: the baker's hardcoded path (/opt/pw-browsers/
  chromium-1194/chrome-linux/chrome) doesn't exist; this container has
  Playwright Chromium 1255. Use the BANNON_CHROMIUM override.
