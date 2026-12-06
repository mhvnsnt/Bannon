# Bannon Finish List — ranked, end to end

Mars's order, 2026-12-05 20:26: do all of it, everything on main, 100% working. This is the list, in his own finish order. Each item says what it is in plain words, what it needs, and what blocks it.

## Rank 1 — The engine (complete, compiled)

What it is: the real game engine, fully compiled — UE5 with Lyra — replacing the imperfect engine that's in main now. The defect it fixes: right now moves are invented from a frozen pose instead of playing the real clips. The German is still a straight hoist and drop with no back-bridge arc, and the belly-to-belly tangles and swaps arms frame to frame. The engine must play the real 2K26 clip as the move's shape, then steer it with the forklift, the twist, the apex, the bridge, the MOD button, and the four deliveries (throw, toss, slam, drop), plus the carry system, reversals, and the dynamic pin.

What it needs: the editor build to finish (M3a), then M3b → M4 → M5 → M6 → M6b → M7. M4 needs the submodule init first — `unreal/ThirdParty/{JoltPhysics,GGPO,llama.cpp}` are EMPTY. M6 is the in-editor video proof: German + belly-to-belly + Stomp→RKO, side by side with the source. M7 is a branch + PR, and it does NOT merge without Mars reviewing first — merging an uncompiled project into main would break the repo.

What blocks it: the build itself (it keeps dying silently and being relaunched by the hourly watchdog — last relaunched 2026-12-05 19:59, was at [135/4701]); disk room on the build box (never bypass the 45 GB floor, never launch Build.sh directly — an EDQUOT mid-build fails every write). Status: RUNNING, watchdog-guarded. Coordinate with it, do not duplicate or restart it.

## Rank 2 — Creator player fix + missing previews

What it is, two parts:

(a) The creator player fix (W5). The creator path plays 0 of 1,027 move previews — frozen and twisted. The engine path plays 865 and fails 162, but the creator path plays nothing at all. Fix the player and prove it plays.

(b) The missing previews. About 3,367 motions have no preview file at all. Plus the known-bad ones: re-ground the 26 UNDERFLOOR pair files (joints under the floor in the clip data), re-retarget the 136 flipping solos (they flip upside down), retarget/pair follow-on for the 432 newly converted Stage 1b motions, the German 5 solo variant fix (motion 50186, starts inverted; source clip is clean), and the Snap German ring placement, which is still a placeholder (solved: false — needs the placements lane).

What blocks it: the player fix comes first (previews are useless until the player plays them); the re-grounding and re-retargeting are real repair work on the clip data, not a settings change.

## Rank 3 — A verified match on his phone

What it is: a match that actually plays on Mars's phone. V3 is live, but it is not verified: the test rig hung twice at match start, the camera is still too far with truss beams across the frame, the fighters sit at the edges, the ring mat fails to load, and the ref reads as a white mannequin. A match is not done until it plays on his phone — his phone is the truth, not the test rig.

What blocks it: the v3 defects themselves, plus the deploy (Rank 6) — the fixes only reach him when the live link carries them.

## Rank 4 — Zone contact

What it is: when someone gets thrown out of the ring, they have to land on and CONTACT the actual surface of the zone they land in — the floor, the apron, the barricade, the announce table, the steel steps — with real physics contact, never floating above it or sinking through it. Right now ring-out landings put feet 0.11–0.12 m UNDER the floor and rest sitting up. Ropes are built (they catch what doesn't clear them); the landings are not.

What blocks it: the full build — collidable meshes for every zone surface per the staging registry — is inside the UE5 engine program's scope (Rank 1). The immediate step is fixing the landings in the current engine so feet stop going under the floor.

## Rank 5 — Roster + missing creators

What it is, two parts:

(a) The roster. 497 names have data but no model yet. Finish them with real models.

(b) The missing creators. The Creation Suite has 26 grouped tiles, but these creators are still missing: Show, MITB, Video, Image, Signs, Matches, and Community Creations. Build them.

Canon is RESOLVED (Mars, 2026-12-05 20:14): game canon diverges from book canon — same universe, storyline branches, the game is built off the book but the book came first and the extra stuff wasn't thought of yet. The extra characters, modes, and content STAY. They are not cut candidates. The canon audit framing must be updated to game-canon vs book-canon (the 21 Tripo non-canon + 61 claimed-canon-not-in-books + 62 real wrestlers not in books are game-canon divergences, not a cut list).

What blocks it: model pull-ins need disk room and source availability; the missing creators are new builds.

## Rank 6 — Deploy live

What it is: the live link Mars opens is still old main (c948d9ac). Everything merged since — rope, directional, engine fixes, the unlock batches — is in the repo but not on the link. Deploy per the runbook at `~/workspace/deploy-diagnosis/DEPLOY-DIAGNOSIS.md` (§5). At deploy time, mark the 60 twisted 2K26 preview pins (shape-match each one first — never blanket-mark). Verify live: `runtime-version.json` commit == deployed head, served sha256 == repo blob, three.min.js + bannon_ring.glb return 200.

What blocks it: disk room. The deploy needs ≥12 GB free; the VM has 5.4 GB. The room comes from the expansion (300→500 GB, waiting on Mars's password — the vault holds the stale Nov 29 password, the current one is his Dec 2 reset) or from the wave-1 landing cleanup (~32 GB, once wave-1 lands). The F3 guard fix (MIN_FREE_GB 12→25 in `.github/workflows/deploy-vm.yml`) is blocked from this app because workflow-file pushes are restricted — it needs a route decision, not a workaround. Do everything up to the gate and report exactly what the gate needs.

## Smaller items (same list, same order of work)

- **Blood layer.** Wire 2K26 FX_Blood into Bannon's empty `#bloodLayer`; re-extract the bf52 mat decals when possible.
- **From #595.** Live-match dock one-liner; 4022 residual 39 bad frames; announce-table/steps placement + ladder geometry + ramp slope (UNMEASURED — measure them, don't guess); 40944 Rope Walk feet-offset refinement.
- **Owner moves.** 0 of 24 converted — the source files are unreachable. Say so plainly if still blocked; don't fake it.

## Already in progress — coordinate, do not duplicate

- bf100 wave-1 git push (git protocol, resume at chunk 5, PRs after all 26 chunks land; Bannon first, then WWE-2k-repo; merge nothing).
- Editor build M3a + hourly watchdog.
- Repo-safe / stage-into-live-main coordinator (spawned 2026-12-05 20:13) — inventory, land repo-first, document, clear, stage into live main.
- bf51 watch cron (every 30 min; fires WAVE1-LANDED when both wave-1 PRs merge, or WAVE1-TIMEOUT at 2026-12-06 07:00 UTC).
- Oracle expansion browser task (paused — needs Mars's Dec 2 password once, then it's saved).
- Snap German pair: REBUILT and MERGED (WWE-2k-repo PR #114, merge `72c807c8`, 2026-12-05 20:24). The 1,027 preview set is complete (891 pairs + 136 solos). Its ring placement is still the placeholder — that's Rank 2(b).

## Still needs Mars's word (exact decisions, plain words)

- The Oracle password, once, so the expansion can run (the one from Dec 2 — the saved one is the old one).
- bf58 + the Steam DLC depots (Street Fighter stuff, retro Jeff Hardy): Steam-only, no non-Steam source known. He will not re-buy on Steam what he already owns elsewhere — so this stays missing unless he rules otherwise.
- The mirror flip ruling: when a move plays, left and right are swapped from the real game — flip it back or leave it, from the video.
- The proof sign-off: the side-by-side videos, our moves next to the real game's moves — he watches and says if they look right. Nothing new goes out until he says yes.
- The UE5 project merge (M7): he reviews first. No merge without him.
- Never call anything "perfected" — that is his call only.
