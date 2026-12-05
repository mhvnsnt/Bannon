# STEER — PR #387 MERGED: probe the merged head, not the PR branch (coordinator ~18:05 EST)

PR #387 ("Commentary desk: normalize JSON seat fields so desk GLBs load (i4g)")
MERGED 2026-11-22T23:03:51Z (merge commit 0698dc421da1bb10ee996eb21944bd05a2270f0d).
The desk fix is LIVE in the branch now — head 63e7c58b (23:04 UTC, after #397
Bannon branding + #393 Audio v5 also merged).

CHANGE OF TARGET: probe the MERGED head (63e7c58b — re-verify live before
cutting), NOT the PR branch. The PR branch is now equivalent to head for the
desk module, but the probe-site assets must come from the CURRENT head (not
3e65f2ab — the head has moved 3× since the PR base: #390, #396, #397/#387/#393).

YOUR JOB (unchanged otherwise): (1) re-verify the desk module + JSON seats in
the current head (Cole/Callahan/Graves normalize correctly; note any
interaction with #390's Callahan changes or #396's HTML changes); (2) populate
the probe-site assets from the current head per (i4h)'s plan (read-only git
archive — vendor assets + show assets included, the farm-gap lesson);
(3) run probe_desk.cjs; (4) get desk-visible-in-a-match + suit-switch
screenshots (Callahan's two suit GLBs flip per match + via
window.BANNON_DESK.switchSuit()); (5) report to the coordinator with proof.
Do NOT push anything — the fix is merged; this lane is probe + report only.
