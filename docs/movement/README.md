# Bannon movement fix — research

Mars (2026-11-20 ~13:20, replying to the playability screenshot): the fighters
move like "limp rag dolls or puppets on a little rope band flopped around" and
"don't really move like real people or wrestlers." He ordered the fix built
from WWE 2K files mixed with Gang Beasts and Human Fall Flat.

## The research (this directory)

| File | What it is |
|---|---|
| `DIAGNOSIS.md` | The flop, measured live in the real engine at phone viewport (412×915, 668 telemetry records, 13 ranked causes with code locations). Verdict: architectural, not a tuning bug — the body is held up by nothing but velocity servos chasing laggy targets, no joint stiffness, no balance controller, no root motion, and the state-based stiffness system is dead code. |
| `STUDY_2K.md` | How WWE 2K26 makes characters move: animation-driven (60 fps mocap + baked root motion; Havok only does props/cloth). Decoded real 2K26 clips with Aurora's codec; track IDs are FNV-1a-64 of bone names; only J_Hips/J_Root/J_anim_origin carry position. 9-item wiring list in §6. |
| `STUDY_GANGBEASTS.md` | From actual Gang Beasts code (0.0.3 byte-exact reconstruction + modern binary port). No joint motors anywhere; balance = Straighten pairs + AlignToVector torque with prediction; master gain `applyedForce` is the intentional-vs-limp dial. Prioritized wiring list in §9. |
| `STUDY_HFF.md` | From decompiled Human Fall Flat code (Assembly-CSharp.dll, 1,595 files). Portable balance controller `TorsoMuscles.StabilizeHorizontal`, graded spine stiffness, ~80% anti-gravity lift, hand solver `ConstantAccelerationControl`. 20 ranked wiring items in 3 tiers. |
| `SOURCES.md` | Where the reference sources came from (public repos, tarball SHAs). The decompiled trees are NOT vendored — they are re-fetchable from the public sources listed there; the hash manifests in `sources/` pin the exact bytes. |
| `sources/` | `gangbeasts-KEY_FILES.sha256` (20 movement-critical files) + `hff-KEY_FILES.sha256` (17 files). |
| `evidence/` | Diagnosis evidence: `capture.webm` (710 s full session), `run1/` (first run, killed by a harness bug), `frames/` (22 key frames), `telemetry.jsonl`, `analysis.json`, phase screenshots. |

## The fix

The fix itself lives on branch `muse/web-upgrade-movement` (brick
`BANNON_MOVEMENT` + before/after video) — see its PR, not this directory.
The diagnosis harness lives in `tools/harness/movement_capture.cjs` +
`movement_analyze.cjs`; the 2K26 root-motion decoders live in
`tools/moves/2k26/`.

## What this is NOT

The twist fix (pole-aware retarget, `~/workspace/bannon-rigfix/`) is a
separate, already-designed fix waiting on Mars's go-ahead. The flop diagnosed
here is a different problem: the twist is a roll defect in the retarget; the
flop is the physics holding the body up.
