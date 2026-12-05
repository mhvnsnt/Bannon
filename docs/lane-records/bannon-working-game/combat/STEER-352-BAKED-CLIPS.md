# STEER — #352 merged: 150 baked clips are IN the branch, do NOT re-bake (coordinator, 2026-11-22 ~16:28 EST)

Merge sweep 2 finished (head 3e65f2ab). PR #352 MERGED 2026-11-22T19:51:19Z: "2K26 combat data: 150 baked clips from the 97 landed AnimIT clips" (165 files, branch muse/k26-combat-data). Contents now in the branch:
- assets/moves/clips/K26_*.json.jgz — the 150 baked clips (ATK/VIC + DLV/LIFT variants)
- assets/moves/2k26/k26-baked-manifest.json + k26-clip-roles.json
- assets/moves/clip_conventions.json + clip_conventions.k26-patch.json

DO NOT re-bake the 97 AnimIT clips — reconcile your in-flight bake against #352's outputs instead. Check whether your bake_full outputs match/duplicate the landed baked clips; USE the landed clips. Your remaining work is unchanged otherwise: FIRST in-browser playtest of a real baked clip on a real 2K26 GLB + wire ALL combat animations + ALL reactions + the blockers (BANNON_REACH regex, fix #4 / non-ragdoll `down` exit, hit-registration window).

Also merged: #384 (bf01 create-a-moveset layouts — assets/reference/wwe2k26/create-moveset/, 13 files raw + decoded) — the moveset structure spec for your wiring. And #380 (ONE physics) merged 19:48 UTC — re-verify against the reconciled engine (see STEER-380-MERGED.md). In-game checks target head 3e65f2ab — the camera lane is re-deploying there, not cbfe3adb.
