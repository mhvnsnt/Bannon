# STEER — PR #364 John Ford face + hair fix is in the sweep queue (2026-11-22 ~13:26)

Dropped as a file because subagent.send is down (backend DB pool timeouts).

PR #364 (https://github.com/mhvnsnt/Bannon/pull/364) — John Ford face + hair
fix, branch muse/john-ford-face-hair-fix, single commit 92e5da3a, parent
83a2e3a1. 8 files, +60/-4, mergeable: true. All 8 blobs verified on origin
at the PR head. Fold it into the sweep.

What it does: john_ford_default.glb now uses Cena's original clean-shaven
face texture + hair recolored dark (body/rig/skin byte-identical); the
messed-up version is saved as john_ford_stubble_blonde.glb, wired as ring2
attire "Stubble + blonde hair"; blonde hair as an M_Hair donor entry +
stubble as a face-paint design in the creator. Engine splices are
generator-exact; JSON diffs are John-Ford-only.

REBASE HISTORY: the base moved four times during the push (#360, #362,
#367, #368). Commit 1 briefly reverted #362's engine/model_sources changes
— caught by the push-time SHA check and fixed (branch rebuilt as a single
commit on the then-current head). If the base moves again before merging
and touches the brick line, the PR will conflict on that one line and need
a re-splice — rebase kit: ~/workspace/bannon-john-ford-fix/wire_john_ford.py
(fetch fresh bases, re-run, verify, push; ~10 minutes).
