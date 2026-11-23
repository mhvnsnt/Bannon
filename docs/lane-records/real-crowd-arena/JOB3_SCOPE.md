# JOB 3 — 2K26 ARENAS — scope (start after the Job 2 capture lands)

**Status:** scoped 2026-11-21 ~01:25 EST. First target IN HAND.

## First target: gm_construct (24 MB)

- `~/workspace/bannon-verify-and-complete/lanes/mod-content-hunt/downloads/pwm_arenas/gm_construct_2k26.zip`
  (23,974,377 B) contains `gm_construct.cak` (24,461,278 B) +
  `GM_CONSTRUCT.arenaprofile` (430 B: SMALL VENUE, MIKE ROME announcer) +
  `readifyouwant.txt`.
- It is a MOD arena (not in the stock CAK known-paths map) — no sparse-hole
  problem: the CAK is complete as downloaded.
- The 2K26-arenas lane already decoded the `.arenaprofile` format and has
  37 profiles + the BANNON_CREATE_ARENA_2K26 brick staged (payload complete
  + landing-ready, blocked on go-ahead). DO NOT redo their work — Job 3
  builds on it: extract gm_construct.cak's actual arena files (models,
  textures) and wire them into Bannon as a 2K26 arena preset.

## Steps

1. Extract gm_construct.cak with the VM CAK tooling (`/data/2k/tools/`:
   cak-list.js → cak-extract-plan.js → Wine AuroraCakHelper). scp the 24 MB
   CAK to the VM first (VM disk 11G free — fine). Extract to /dev/shm,
   scp the output back, clean up.
2. Inventory the extracted arena files (arena geometry .mcd? textures?
   .jsfb scene configs?) — same pattern as the 2K19 arena work.
3. Convert arena geometry to GLB via the fixed converter; textures via
   the tex pipeline; wire as a BANNON_ARENA_2K26 preset (or extend
   BANNON_ARENA_2K with 2K26 presets).
4. Capture in Bannon + look-check vs the real gm_construct arena
   (Garry's Mod construct map look — the mod's reference).
5. Land via the API route (branch + PR, no merges).

## Other 2K26 mod arenas in hand (same dir)

- arenas-free-pack-1-2k26.zip (120 MB), eras-2k26.zip (127 MB),
  the-colosseum-2k26.zip (54 MB), wrestlemania-20-2k26.zip (55 MB),
  wrestlemania-42-2k26.zip (42 MB), T-MAX_X-H JCW_Lunacy_2K26 (2.15 GB —
  arena + ShowAssets + weapons). ERAS/WM20/WM42 are RAR v5 despite the
  .zip name — use 7z. After gm_construct, work through these smallest
  first. NO public 2K26 six-sided ring mod exists (do not re-hunt).
