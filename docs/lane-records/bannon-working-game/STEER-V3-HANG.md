# STEER-V3-HANG.md — post-sweep v3 playtest hung at match start (2026-11-23 ~07:16 EST)

## What happened
Post-sweep deploy is DONE and verified: 328 files @ pinned head 09eb8c99 live at
http://132.145.194.139/bannon-v3/ (deployed 06:20 EST). The playtest (chromium-1200,
412x915, isMobile + touch, Slow 4G, CPU 2x, SwiftShader) hung deterministically at
match start — TWICE, same point both runs.

## The hang (signature)
- After the presence flush, `play({demo:true})` never returns. Run 1 silent 16 min,
  run 2 silent 11+ min. No log lines, no report flush, no new video frames.
- Page renderer at 0.0% CPU (idle); SwiftShader GPU process spinning ~200-278%.
- No Chrome crash dumps. `harness_fatal.json` in each evidence dir is a KILL artifact
  (screenshot threw "Target closed" as the browser died), not diagnostic.
- KEY CONTRAST: the v1 build completed the same phase on the SAME browser — so this
  is a build regression or a scale threshold crossed by sweep-4 content (crowd
  upgrade, arena systems, added bricks), not a harness/browser issue.

## What passed (both runs)
- Menu boots and renders (286s run 1 / 311s run 2 — MUCH slower than v1's 46s;
  worth investigating as part of the scale question).
- Preflight passes with no injection (TOXIN + LOCOMOTIVE resolve natively).
- Roster spot-checks 10/10 (CODY_RHODES, RHEA_RIPLEY, IRON_TUSK/Hawk NWA, JOHN_FORD,
  TOXIN, LOCOMOTIVE, THE_ANIMAL, PABLO/Golden Bull, RAJA_ASCENDANT/KoC2 Era 2004,
  HAMMER — all 206 range-fetches).
- Presence all present (CUSTOMIZE v1.1.0, MOVEMENT v1.2.0, ACTIVERAGDOLL v1.0.17,
  ARENA_SYSTEMS, RING2K, RING_ASSEMBLY, WEAPONS, K26, SCULPT, TEAMS v1).
  freezeFixMarker true. RING null as in v1.
- ARENA_SYS_STATUS live: ceiling rig ready + attached (19,440 tris), fixtures ready
  count 4, both loadError null — ceiling/fixtures confirmed loading live.
- Same 412px menu nits as v1: left-edge icons half-clipped, bottom row cut off.

## What's owed (blocked by the hang — none of this evidence exists)
Freeze verdict (UNMEASURED, not passed), live tri census, fight screenshots/video,
bell/entrance phases, ring_mat error count, perf probes.

## Suggested isolations
1. chromium-1255 run (different ANGLE/SwiftShader) to rule out a 1200-specific issue.
2. `play()` with crowd/arena disabled to isolate the trigger.
3. Prime suspect: the first heavy WebGL render of the full arena+crowd+fighters
   scene. The live tri census was designed to measure exactly this and is still owed.

## Evidence
- ~/workspace/bannon-v3-deploy-2/DEPLOY-RECORD.md (deploy + verification + both runs)
- ~/workspace/bannon-v3-deploy-2/evidence/v3_verify_report_run2.json
- ~/workspace/bannon-v3-deploy-2/evidence/01_menu_run2.png (run-1 files alongside)
- Full evidence incl. ~12 MB videos on the VM at
  /home/ubuntu/bannon-v3-deploy-2/harness/evidence_run1/ and evidence_run2/
  (videos deliberately NOT pulled — local workspace is over quota).

## Note on Mars's phone test
Mars has the link and is testing on his phone. His phone test is the DECIDING
evidence — SwiftShader is far weaker than a real phone GPU. Do NOT treat the
SwiftShader hang as proof the game freezes on a phone.

## Update 2026-11-23 ~18:13 EST (roster-proof lane)
- Select screen opened in 1.5s — no hang. `spawnPreview()` → `startFight()`
  built the full scene fine. The v3 `play()` hang is narrowed to the
  match/entrance path, NOT the scene build.
- Roster spot-checks 6/6 PASS on the live link (GLB fetches 206):
  IRON_TUSK (Hawk NWA), THE_ANIMAL, PABLO (Golden Bull), RAJA_ASCENDANT
  (KoC2 Era 2004), CODY_RHODES, RHEA_RIPLEY.
- Proof shots in `~/workspace/bannon-roster-proof/` (02 = real models on
  the plates + cards; 03 = PABLO mid-load, egg-head placeholder +
  "LOADING MODEL…" banner). Portraits take ~50s to visibly render under
  the rig's throttling — `url()` presence in the style is NOT a valid
  proxy for a painted portrait.
