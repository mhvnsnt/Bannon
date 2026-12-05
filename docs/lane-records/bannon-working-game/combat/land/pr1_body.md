# 2K26 combat data: 150 baked clips from the 97 landed AnimIT clips

Working-game program, lane (a). This is the DATA half of the 2K26 combat
wiring; the engine half follows in a second PR.

**Scope note: 97 is the landed-so-far count, NOT the total.** The real bank
is 8,321 mapped, 1,952 convertible from files in hand, 169 decoded, 97
landed. This PR converts the 97 first to prove they play in-browser; the
full conversion run is owed by the full-pull lane.

## What is in here

- **150 baked STUDIO clips** under `assets/moves/clips/` (`.jgz` only,
  9.20 MB total — the JSON is 59.95 MB):
  - 97 full clips, `K26_<MOTION>_<ROLE>_<HASH8>`
  - 48 grapple segments, `K26_<MOTION>_<ROLE>_LIFT|DLV_<HASH8>` — each
    paired grapple split at the receiver's apex frame (FK max hips height)
  - 5 windowed strikes, `K26_<MOTION>_<ROLE>_<HASH8>_WIN` — the strike is
    a ~1 s window inside a longer capture (the full clip would play at
    3-7x over the attack window)
- **Roles** (`assets/moves/2k26/k26-clip-roles.json`): per-clip motion_id,
  role, use, FK hips metrics, pair links, recovered FNV clip names, strike
  windows/contacts. Roles from world-space FK; the recovered clip name's
  side (a=attacker, b=receiver) is authoritative where they conflict.
- **Manifest** (`assets/moves/2k26/k26-baked-manifest.json`) — the source
  of truth for clip names. Patch files alongside for reproducibility.
- **Merged data**: `clips_available.json` 1,464 → 1,614 names,
  `clip_conventions.json` 685 → 835 decided conventions, all ABSOLUTE.
- **Tools**: the direct converter (`tools/retarget/k26-direct.js`), the
  baker (`bake_k26_direct.cjs`), both verifiers (`verify_k26_direct.cjs`,
  `verify_k26_direct.py`), the skeleton (`skeleton_ref_26.json`, 166
  joints), the combat brick + watchdog brick canonical sources, and the
  injector (`inject_k26_combat.py`) that applies the engine half.
- **Docs**: `docs/K26-COMBAT.md`.

## Why the direct converter, not the canonical 52-bone path

The canonical path drops fingers (175 joints → 52 resolve, 123 drop).
Mars's rule is that every joint the source animation drives must move —
fingers, wrists, ankles, clavicles, every spine segment. The direct path
is a pure basis change + FK pose layer over all 72 driven bones.

## Verification (before any browser test)

- Node FK verifier: **150/150 PASS, worst key error 0.06 cm** (body +
  markers over ALL mapped joints).
- Independent Python cross-check (numpy matrix FK, no shared code with the
  converter): **25/25 PASS** (all 5 `_WIN` strikes, the paired kick
  reversal + victim, powerbomb native phases, 10 LIFT/DLV segments, the
  entrance, the kneeling clothesline) — worst 0.06 cm.

## Deliberately NOT in v1

- No `BANNON_MOCAP` registration (the victim-pitch path assumes a full
  capture with apex at ~40%; segments would pitch wrong).
- No root-motion-to-physics (hips translation is baked; the engine still
  owns fighter position).
- The 6 CUT strikes (mid kick, left straight, uppercut, running forearm,
  right elbow, kick to supine head) are baked but have NO combat binding —
  the strike lane proved they are not strikes.
- Ground reversals, 2K26 get-ups, and the 1294 second victim are baked
  but unbound (each needs a system that does not exist yet — see the doc).
