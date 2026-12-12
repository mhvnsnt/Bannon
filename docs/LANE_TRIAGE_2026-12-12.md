---
# Bannon lanes triage — 2026-12-12 (boss order: do all of them)
Main: 6bb9a8e7 (law pack #716 merged 2026-12-12; before it 9965b79e #714 ci-cascade).
CI/gate state: check-runs UNREADABLE via connector (403). PRs #628/#631/#634 show mergeable_state=unstable. Verify in browser Actions tab before any merge.

## Lane 1 — role-map pair #628 + #631 (ONE lane, stacked)
- #628: 918 files, ALL added, 0 deletions, under assets/moves/2k26/clips-animit-retargeted/ (+mixamo). Base Nov. Clips NOT on main. Update branch to current main, re-check 918 adds / 0 deletions before merge.
- #631: 60 files, +115,377/-66, base stale lane2 commit. Modifies BANNON_v150.html + .src.html, bricks ROLEMAP/CORNER/ANIMFIX v1.5/PAIR.
- COLLISION with merged #713: main ANIMFIX is v1.4 ACTION (native 2K26 strikes). #631 ANIMFIX v1.5.0 (roleList) does NOT contain v1.4 ACTION. Merging as-is CLOBBERS #713. Required: rebuild bricks on current main, ANIMFIX = v1.4 ACTION + roleList (v1.6.0), re-inject both HTML, injector idempotent, src-dist-sync pass.
- #631 own gate: proof video + boss eye before merge; re-shoot after rebase (knocked-down getup, corner lean, tie-up, suplex).
- Order: (1) update+merge #628, (2) retarget/rebase #631, (3) gates: node --check, PAIR self-test 11/11, bind_verify_451 missing=[], build check, fold-back, (4) proof video, boss eye, merge.

## Lane 2 — suplex grip (evidence #634)
- #634: 9 files all added, DO NOT MERGE without boss call. Recommend HOLD as evidence branch (repo over quota).
- Root cause: grip 0/2828 frames under 0.15m bar (4022 median 0.750m, 025 median 1.694m). Pair system fixes choreography; contact IK was never built (still 0.7-0.9m off mid-move).
- Fix after lane 1: contact-IK brick after PAIR, two-bone arm IK to grip targets via retarget bridge (source bone names kept), blended by grapple phase. Gate: re-render 4022/080/100/025 with grip numbers + suplex VIDEO boss watches.

## Lane 3 — 2K26 wiring (#713 step 1 done; #715 blocked)
- #713 MERGED: inventory 31,521 clips / 673 movesets, 4-step plan in docs/HANDOFF_CURRENT_WORK.md, step 1 ANIMFIX v1.4 ACTION opt-in. Steps 2-4 follow handoff; do not duplicate step 1.
- #715 BLOCKED: repo 101.58GB > GitHub 100GB quota. 87/127 files (7.22GB) already pushed; 34 files cannot push; 6 files sources gone from Oracle VM. Boss calls: (a) accept partial 87-file merge, (b) future video packs to sibling repo per #710 registry, (c) re-extract missing bf100 clips or drop. Recommend (a)+(b).

## Boss-call decisions
1. #631 proof video eye-check before merge.
2. #634 merge evidence or hold (recommend hold).
3. #715 partial-accept + sibling-repo route; missing clips re-extract or drop.
4. #628 extra: 76 nonmove motions (348 files) convertible — follow-up or not.
---
