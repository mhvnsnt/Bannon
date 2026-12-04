# Staging manifest — JCW show + guest-star brick (repo mhvnsnt/Bannon)

Workspace-ready only. Nothing here has been pushed, merged, or deployed.
Branch plan: `jcw-show-guest-stars` from `main`, PR to `main`. See
`../wiring-landing-prep.md` for the full plan.

## Files in this staging dir (repo-relative paths)

| Staging path | Repo target | Kind |
|---|---|---|
| `src/data/jcw_show_guest_stars.json` | `src/data/jcw_show_guest_stars.json` (or `tools/bricks-2k26/` — see note) | TEXT |
| `src/data/jcw_lunacy_show.json` | `src/data/jcw_lunacy_show.json` (Gatherer 1 show brick) | TEXT |
| `src/data/referee-resolution.js` | `src/data/referee-resolution.js` (Gatherer 1 resolver brick) | TEXT |
| `src/data/guest_arenas/jcw_guest_arenas.json` | `src/data/guest_arenas/jcw_guest_arenas.json` | TEXT |
| `src/data/guest_stars/tarzanian_devil_guest.json` | `src/data/guest_stars/tarzanian_devil_guest.json` | TEXT |
| `shows/jcw_lunacy.showprofile` | repo location TBD — verify against the `BANNON_CREATE_SHOW_2K26` parser before export (see note in the file) | TEXT |
| `test-jcw-show-guest-stars.cjs` | alongside the brick, or `tools/harness/` — test runner location is the landing agent's call | TEXT |
| `test-jeff-ref-show.cjs` | alongside the brick (Gatherer 1 tests) | TEXT |
| `jeff-ref-show.md` | record (Gatherer 1) | TEXT |
| `guest-stars-search.md` | record (Gatherer 2) | TEXT |

Note: the source record (`JCW_GUEST_ARENAS.json`) names the repo targets as
"`tools/bricks-2k26/` or `src/data/` — guest-arena registry + Tarzanian Devil
guest record". `src/data/` is used here as the primary target; if the landing
agent finds the guest-arena registry lives under `tools/bricks-2k26/`, move
the two registry JSONs there and update this manifest.

## NOT in staging — binaries (need git-authed machine / VM / LFS)

These are NOT text and are NOT staged here. Exact per-file status is in
`JCW_SHOW_GUEST_STARS.json` (`showAssets`, `refereeOverride.asset`,
`landing.binariesNeedingGitAuthedMachineOrVM`) and in
`../wiring-landing-prep.md`.

- `9501_Faygo_Cola_Can.propmaps` (168 B) — EXTRACTED, on disk at
  `pwm-scratch/inventory/extracted2/.../Arena Props/`
- `ICP_Juggalo_Hatchet.propmaps` (168 B) — EXTRACTED, same path
- `Violent J - Fight Club - cut intro.wem` (4,694,950 B) — loose entry inside
  the zip; extract with 7z first
- Show graphics: Location / Nameplate / Universe BG / Matchup / Replay /
  Results — INSIDE the .cak, extract first (Aurora CAK Foundry, Windows host)
- Intro cut replacing `cav_207.bk2` — INSIDE the .cak, extract + convert first
- Jeff the Ref referee texture — INSIDE the .cak, extract first
- JCW arena geometry GLB — does not exist yet (converted from CAK extraction)
- `T-MAX_ARENAS_JCW_and_KAOS.cak` (2,235,624,485 B) — NEVER commit raw
- Source zip (2,154,564,170 B) — NEVER commit

## Verification

- `node --check test-jcw-show-guest-stars.cjs` — clean
- `node test-jcw-show-guest-stars.cjs` — 95 passed, 0 failed
- `node test-jeff-ref-show.cjs` — 35 passed, 0 failed (Gatherer 1)
- `node ../../bannon-tarzanian-devil/test-guest.cjs` — 21 passed, 0 failed
- All staged JSONs parse as valid JSON.
