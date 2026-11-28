# BLOCKED.md — lane (a) BONE TWIST FIX

**Status: COMPLETE — PR #330 merged 2026-11-22 13:39:32Z (merge commit 4e346de3). No blockers.**

## Landed (PR #330, branch muse/bone-twist-fix, 3 commits, 49 files)
- `4aab9c52` — converter/gate/flip tools + docs + index JSONs + Kray-Z README
- `a39fc0fc` — wave 3d re-conversion (32 GLBs)
- `64d49e28` — wave 3e re-conversion (6 GLBs) + Kray-Z re-graft

## Verification (all green)
- Gates: verify_gate.py 33/33 + 6/6; verify_gate_jboy.py 33/33 + 6/6
- Flip symptoms: ALL CLEAN on all 40 files; vector weight 0.0% everywhere
- Pose tests (Benoit/Miz/Kray-Z): pass; clip playback (Reach-Chop): pass on all three
- Idle renders: 16 characters × 2 views, 16/16 fronts + 3/16 threeqs eye-checked, all PASS

## Follow-ups for the coordinator (not this lane)
- Waves 3a/3b/3c/3f/3g/3h GLBs were also converted pre-#264 and are presumably inverted too — same re-conversion treatment needed. (Titus suit body was re-converted here ONLY as a Kray-Z graft input and is NOT landed.)
- The 2007base Benoit variant was converted but NOT landed (pixel-identical duplicate, same as the original lane).
- Idle lane overlap: none — if the idle lane later retargets any of these 39, its retargets supersede these re-conversions (different mechanism).
- Oracle/DODI/Tier-4 blockers do not touch this lane (all 39 sources are local JOEMASHUPS mods).
