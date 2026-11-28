# Bind verification — 451/451 role-map clips reachable (lane B, step 1)

**Result: 451/451 universal AND 451/451 mixamo. Zero missing. `missing_list: []`.**

Machine-readable table: `bind_verify_451.json` (152,919 B; 451 entries, each with
`hash`, `role`, `mid`, `dur`, `universal_path` + `universal_present`,
`mixamo_path` + `mixamo_present`).

## What was checked

- **Role-map source:** `assets/moves/2k26/role-map.json` @ main (format
  `bannon-role-map/1`, generated 2026-11-27, blob
  `bc691cd26643abdef834d950032f5d58a483ec11`), 220,836 B, 451 clips, 18 roles.
- **Bank checked:** branch `lane2/convert-role-map-451` @
  `e7bb31f9246b9a842e6f3ac83acf53a8ea339a8a` (PR #628, OPEN, unmerged).
- **Method:** PR #628 files list (10 pages × 100, 918 files, additions only)
  cross-checked hash-by-hash against `role-map.json` roles + clips; 3 blob
  spot-checks via the contents API on the lane-2 ref.
- **Paths verified per clip:**
  - universal: `assets/moves/2k26/clips-animit-retargeted/<HASH>.json`
  - mixamo: `assets/moves/2k26/clips-animit-retargeted/mixamo/<HASH>.json`

## Counts per role (all complete, both rigs)

| Role | Total | Universal | Mixamo | Missing |
|---|---|---|---|---|
| getup | 38 | 38 | 38 | — |
| groggy_idle | 22 | 22 | 22 | — |
| hurt_back | 26 | 26 | 26 | — |
| hurt_front | 18 | 18 | 18 | — |
| hurt_left | 12 | 12 | 12 | — |
| hurt_right | 12 | 12 | 12 | — |
| knocked_down | 21 | 21 | 21 | — |
| locomotion | 13 | 13 | 13 | — |
| lying_idle | 14 | 14 | 14 | — |
| other | 109 | 109 | 109 | — |
| pin_cover | 14 | 14 | 14 | — |
| pin_kickout | 10 | 10 | 10 | — |
| rope_lean | 18 | 18 | 18 | — |
| rope_rebound | 5 | 5 | 5 | — |
| standing_other | 14 | 14 | 14 | — |
| stumble | 51 | 51 | 51 | — |
| tie_up | 51 | 51 | 51 | — |
| turnbuckle_climb | 3 | 3 | 3 | — |
| **TOTAL** | **451** | **451** | **451** | **0** |

## Extra files on the branch (not in the role map)

The PR carries 459 files per rig, not 451. The 8 extra hashes per rig are the
lane-2 batch-5 taunts, verified against
`~/workspace/_bannon-lane2-convert-20261127/batches/batch5-taunts-convertible.json`:
motions 50185 "Never Wake Up" ×4 and 50451 "Seven Star Lariat 1 2" ×4.

Extra hashes (same 8 on both rigs): `571FC8F5C8880446`, `573AD8F5C89EE72E`,
`7276F19E5FC1B30F`, `7292019E5FD895F7`, `A210ECECD5698B9D`, `A22BDCECD5803825`,
`A6C19D85F9506F34`, `A6DC8D85F9671BBC`.

## Blob spot-checks (contents API, lane-2 ref)

- knocked_down `96ACFA759C1D5ABE`: universal 27,857 B (sha `ddcb971c…`),
  mixamo 28,120 B (sha `4522799c…`).
- Extra taunt `571FC8F5C8880446`: universal 113,169 B (sha `3615667b…`).

## What "bound" means here — and what it does not

This verification proves the FILES exist on the lane-2 branch, one per
role-map clip per rig. It does not by itself prove the game loads them at
runtime. Runtime loading is child A's `BANNON_ROLEMAP` brick (role lists) +
this lane's ANIMFIX patch (Diff 1 in `ANIMFIX-PATCH.md`, which registers the
new states and the knocked-down chain). The proof lane (child D) must confirm
on screen that the clips actually play through those bindings.
