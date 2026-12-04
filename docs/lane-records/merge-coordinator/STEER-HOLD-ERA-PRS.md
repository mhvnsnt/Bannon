# STEER — HOLD the era PRs until the fix amendments land (2026-11-22 ~12:06)

Dropped as a file because subagent.send is down (backend DB pool timeouts).
Parent will also retry the send when the pool recovers.

HOLD #331 (Vader), #339 (Black Tiger), #342 (Nakamura) until the era-fix
lane's amendments land. Mars ~12:00 flagged defects in all 5 era renders
(torsos crushed, Black Tiger attires inaccurate, flat-image clothing) — the
fix lane (~/workspace/bannon-era-fix/) is correcting the GLBs and will push
amendments to the era branches (muse/era-attires-nakamura,
muse/era-attires-vader, muse/era-attires-black-tiger). Merge the FIXED
versions, not the current ones.

Sequencing:
1. Fix-lane amendments land on the era branches first.
2. The Black Tiger I+III push re-bases onto the AMENDED #339 branch (its
   script aborts if #339 moved from 5f1e3c94d69c — expect that, re-base per
   STEER-BLACK-TIGER-I-III.md).
3. Then merge #331/#339/#342 + the I+III PR in the sweep.

The other merges (#328, #332, #341, #322, audit PR, #345) are unaffected —
proceed with those.
