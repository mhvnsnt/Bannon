# PR: Wire up all mod-pack moves — first decode batch (Coup De Grace x2, Shooting Star, Stinger Splash)

Branch: `muse/all-animations-mod-moves` -> base `muse/web-upgrade`
CHECKPOINT.md first (add-only entry, this PR).

## What this PR does (text half — decodes land on the VM run, same PR)
- Adds `tools/2k26-clips-animit/MOD_MOVES_REGISTRY.json` — full inventory of both
  mod packs, verified from the zips: 35 distinct moves, 137 `.clip` files
  (Dexter 10 moves / 60 clips; Golden Modders 25 moves / 77 clips).
  8 Golden moves are DEFS-ONLY (`.move` + Adefs, no `.clip` shipped) — they
  reuse stock 2K26 clips by ID and must NOT be counted as clips in hand.
- Adds `assets/moves/2k26/clips-animit/` decode targets for the first batch:
  Clip #54889 Coup De Grace 2 (5 clips), Clip #40944 Rope Walk Coup De Grace
  (6 clips), Clip #55256 Standing Shooting Star Kamigoye (9 clips),
  Clip #55257 Stinger Splash - Butterfly Suplex (4 clips) = 24 clips.
  Decode with the vendored AnimIT K26 decoder (`tools/2k26-clips-animit/`,
  same pipeline as the 97 landed clips, PR #231). Land as `<clip_hash>.json`
  alongside the 97, refresh `clips-manifest.json`.
- Wires ONE decoded clip through the move-execution seam (PR #130, open) as
  the first real top-rope finisher — Coup De Grace 2 via
  `BANNON_DIVING_FINISHERS.resolveFinisher()` (never generic; refuses when
  no finisher slot / stock / decoded clip).

## What is NOT in this PR / NOT claimed
- Nothing is playable yet. Only the chop (4662, PR #353) is live in a match.
  All 24 batch clips are UNDECODED at PR open; no model is shown doing any
  of these moves until a clip is decoded + retargeted + rendered.
- No Swanton / RKO clip exists anywhere searched. No ladder-launched
  finisher clip exists anywhere searched. Do not claim otherwise.
- The 2K26 bank search (4,829 clips, 4,779 undecoded) still needs to run on
  the repo/VM where `selection-all-verified.json` lives.
- VPW2 dives (Frog Splash 0x2FED, Shooting Star 0x2FE3, Moonsault 0x2FDE,
  Superplex 0x2C25, springboard 0x30D9-0x30E2) wait on PR #128 merge.

## VM run sheet (exact)
1. `gh` auth / checkout `muse/web-upgrade`; create branch above.
2. Extract staging: `~/workspace/bannon-all-animations-clips-sources/staging/`
   (24 clips + .move + Adefs, sha256 in MOD_MOVES_REGISTRY.json).
3. Run AnimIT K26 decoder on the 24 clips; verify exact bit consumption
   (same self-check as the 97 landed clips).
4. Land JSONs, refresh manifest, append brick via `append_bricks.py`,
   BOTH deploy lists, fresh `phone_play` census.
5. Render Finn Balor 2019 GLB doing Coup De Grace 2 (177-joint rig,
   `bannon-list3-work/glb/finn_balor_2019.glb`) — eye-check before calling it done.
