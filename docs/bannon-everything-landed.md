# Bannon — everything landed (coordinator record)

Date: 2026-11-22 / 2026-11-23 00:53 EST. Owner instruction: get everything done, get all of that stuff done. This file is the repo record, NOT a chat message. Chat delivery is inline text only.

## Headline — honest first

Batch 1 HAS landed in the repo via the system GitHub connector (not the PAT route). Nothing has merged to main yet. Nothing new is in the playable build yet. The remaining work is staged and verified in the workspace.

## What actually landed in the repo (connector route, parallel lane)

- Branch: muse/landing-everything-1, created from muse/web-upgrade at 67fd4dbbcaf827b7e9648b96c40a00f0c14b8d80 (NOT the stale 39413de — web-upgrade had advanced 16 commits past it).
- Push commit: a1e186cf47e79fa4c01a3e55bb62afebb49a2aef, 25 files, 937,544 B.
- PR: #401, "Land everything batch 1: 18 verified bricks + show-mode wiring + append marker fix", muse/landing-everything-1 → muse/web-upgrade.
- Merge: merged into muse/web-upgrade, merge commit c1fe9df86b20b3e46b9275e2699a0bcb9d2cf7c3. Verified on the branch before merging (tools/show-mode-wiring listing + commit read-back).

Files landed (25):
- tools/comebacks-multiman/: BANNON_COMEBACKS_MULTIMAN.html, BANNON_COMMUNITY_FEATURES.json, BANNON_GAMEPLAY_SYSTEMS.html, BANNON_MATCHTYPES_MODES.html, BANNON_REMOVED_MATCHTYPES.json
- tools/diving-finishers/BANNON_DIVING_FINISHERS.html (49,426 B variant)
- tools/fill-gaps/: BANNON_CREATE_A_STORY.html, BANNON_DIVING_FINISHERS.html (25,882 B variant — two variants exist, different dirs, no collision), BANNON_FILL_GAPS_WIRING.html, BANNON_INTERGENDER_BLOOD.html, BANNON_OMG_MATCHCREATOR.html, BANNON_PRECRACKED_SOURCES.json
- tools/moveset-creator/: BANNON_MOVESET_CREATOR.html (standalone DOCTYPE document — needs fragment conversion before appending), MOD_MOVES_REGISTRY.json, MOVESET_CREATOR_MOVES.json, demo.html
- tools/rings/BANNON_RING_NSIDED.html
- tools/weapons-cages-mitb/: BANNON_CAGES.html, BANNON_MATCH_ENGINES.html, BANNON_MITB.html, BANNON_WEAPONS_2K26.html
- tools/show-mode-wiring/BANNON_SHOW_MODE_WIRING.html (42,566 B: 7 shows, 17 brands, 29 PPV slots, 167 Universe actions, 33 match types, 30 MyGM tables, 99 belts) + BANNON_CREATED_ARENAS_SHOWS_PICKER.html (25,904 B)
- tools/bricks-2k26/append_bricks_FIXED.py + append_bricks.py.patch (marker fix, 28/28 tests)

## Corrections found during this landing (supersede earlier claims)

- web-upgrade head is 67fd4db (PR #386 merged 2026-11-23 00:27 UTC), not 39413de. PRs #387, #392, #393, #394, #395, #386, #396, #397, #398, #400 all merged into web-upgrade since the last checkpoint. Open PRs now: 21, including #388, #382, #198 (all dirty/conflicted), #130, #147, #148 (unstable).
- CHECKPOINT.md exists at repo root on muse/web-upgrade (83d1e0d…), absent on main. Its "main = web-upgrade at the same head" line is now stale.
- Hidden-props registry is ALREADY on web-upgrade (PR #395, 6 files) — not re-pushed.
- Tier 0 brick is ALREADY in the repo on both branches (tools/bricks-2k26/BANNON_2K26_TIER0.html) — what is missing is its append wiring, not the brick.
- Decoded mod clips are ALREADY in the repo: assets/moves/2k26/clips-animit has 99 entries on web-upgrade (97 per-clip JSONs + manifest + decode-report). Canonical decoded set in workspace is 135 JSONs, 146,488,116 B — the repo copy is the older 97, so 38 clips still need landing (10 batches C1–C10, ~15 MiB each).
- Append marker bug CONFIRMED in repo copy tools/bricks-2k26/append_bricks.py lines 19–20 (filename underscores vs brick spaces; live engine grep: underscore form 0 hits, space form 1 hit per live brick). Creation skip-forever bug also confirmed live. New catch: the earlier show-mode lane's patched script used "ENTRANCE v2" — live header has no v2, so it would double-append ENTRANCE. The fix landed here uses the exact live markers. The land-all pack's APPEND_FIX.patch was NOT pushed (superseded by the fixed script in this batch).
- Moveset creator is a standalone document and is REFUSED by the fixed append script's fragment guard (x0 in engine) — it needs fragment conversion before it can be appended.
- Live build: HTTP 200, 5,614,597 B, Last-Modified Sun, 22 Nov 2026 16:49:46 GMT. No phone census run (phone_play cannot run from this sandbox).
- PAT route note (this coordinator's lane): the fine-grained token "Bannon Muse landing" was created on GitHub, expires 2027-02-20, but it was never registered as a custom.github connector in this sandbox (scaffold: "no connector named custom.github is registered"), and `gh auth status` says not logged in. That PAT route is still blocked from this sandbox. It was NOT needed for Batch 1 — the system GitHub connector (/opt/hatch/bin/github, connected, account mhvnsnt) did the landing via API. Do not invent a token value; do not put one in chat.

## Staged push plan (full lists)

~/workspace/bannon-landing-push-plan.md — 20 batches: B1–B10 text (643 files, 14,904,803 B) + C1–C10 clips (135 files, 146,488,116 B).
B1 as originally planned (160 files) was NOT pushed as-is: docs overlap web-upgrade docs/ (235 entries) and need a per-file diff before overwriting; hidden-assets already landed; APPEND_FIX.patch superseded; pack CHECKPOINT.md would overwrite the live repo CHECKPOINT.md. Only the 25 new brick/wiring/fix files went in Batch 1.
Records count correction: top-level bannon-*.md is now 152 files (4,471,292 B), not 128 — the "128" claim is stale. All bannon-*.md at any depth: 281 files, 8,331,540 B. Bricks syntax check: 183/183 pass.

## What this coordinator's four lanes verified (workspace, 2026-11-23 00:07–00:53 EST)

### Live build — verified by own curl
- http://132.145.194.139/bannon/BANNON_v150.html — HTTP 200, nginx/1.24.0, 5,614,597 B, SHA256 cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c, Last-Modified Sun, 22 Nov 2026 16:49:46 GMT. This SHA is now the baseline.
- The 663,248 B reading in bannon-all-md-landed.md does NOT reproduce — transient/truncated fetch, not current live state.
- Markers live: BANNON_SDB2K26 8, BANNON_CREATE_SHOW_2K26 10, BANNON_2K26_MODES 4, BANNON_GODWITHIN_ISLAND 11 (loads inert, ENABLED=false). Not live: BANNON_2K26_TIER0 0, BANNON_HIDDEN_PROPS 0, BANNON_DIVING_FINISHERS 0, BANNON_MOVESET_CREATOR 0, BANNON_COMEBACKS 0.
- Record: bannon-live-check-2026-11-22.md

### Decoded clips — 135/135 verified, 0 failed
- 135 unique clips (137 registry rows, 27 moves), 136 top-level JSONs in decoded/ (135 clips + manifest), tree total 401,302,346 B.
- Every clip: ok, finite, frames/tracks/used_bits match DECODE_REPORT §6, bone count == tracks, all t/q finite, every q unit-norm within 1e-6 (worst 9.155e-07 from 6dp rounding; raw worst 3.331e-16), rounding t 4dp / q 6dp, metadata present. Total 49,389 unique frames (823.15 s); 50,203 rows (836.72 s).
- Duplicates: 2 shared hashes, Powerbomb H-Bomb 1 ↔ 2: 1145318C3C435AC2 ([50881a000]) and 5C87C5834969F791 ([50881b000]); source .clip pairs byte-identical except one byte at offset 8 (motion-id 55251 vs 55252); one landed file serves both rows. Shared files carry motion_id 55252 with move_name "Powerbomb H-Bomb 1" + shared_with_moves — manifest entries carry the correct per-row motion id; no fix applied.
- Manifest decoded/clips-manifest.json verified OK: 137 entries, 135 unique files, total_bytes 146,488,116 matches disk.
- Moveset creator: MOVESET_CREATOR_MOVES.json now 27 decoded / 8 defs-only / 0 undecoded; all 27 have decoded_clip_count == clip_count, an Adef slot-0 primary_clip, and an existing decoded_clip_json. BANNON_MOVESET_CREATOR.html re-synced, stale "0 decoded" text updated, node --check clean, 7-case headless runtime check passes.
- Enriched fields preserved: missing_segments 45 / orphan_clips 20 (Adef-vs-shipped gaps, not decode failures).
- Record: bannon-decode-verify.md; per-clip detail: bannon-modded-move-packs/verification-report-landed.json

### Finn Bálor doing Coup De Grace 2 on Big Cass — rendered, eye-checked
- demo.html updated: Play buttons enable only when decoded JSONs actually exist (checkManifest HEAD-checks each move's primary + receiver JSON in decoded/); banner reads "27/27 moves decoded and playable (135 clip files in decoded/)" — 27/27 Play buttons enabled, 0 disabled. applyDecoded intake added; Kamigoye pair → true, Coup De Grace 2 pair → true, bad hash → false, unknown move → false. node --check clean.
- Two MOVES rows corrected to Adef-confirmed pairs: Kamigoye primary 55144b000 was the receiver clip → now 55155a000 + 55155b000 (both 411f). Stinger receiver 42208b025 (287f) was a different variant from primary 50200a000 (410f) → now 50200b000 (410f).
- Big Cass pants defect fixed and verified: M_Bottoms has 3,846 verts weighted to static 'vector' joint, which never follows the pelvis — pants exploded into a ~1.2 m fin. Posing 'vector' as pelvis delta J_Root(clip) · H(hips posed) · H0(hips bind)⁻¹ works — eye-checked on Cass falling and lying flat: pants intact, no fin. Both render page and demo.html use it.
- Coup De Grace 2, 1280x720 wide cam, all eye-checked PASS: f150 launch, f178 crouch/takeoff, f200 mid-air (Finn tucked in a forward dive above Cass — note: the decoded mid-air pose is a tucked forward dive, NOT the classic upright double-foot-stomp; that is what the clip data says), f213 impact (Finn crouched over Cass, feet on torso). Attacker clip 45139a000 (3F4D42E950B75DE4, 346f, 73 tracks) + receiver 45000b050 (44702D8ACFA6B6F9, 268f). Axis conversion proven: 2K→glTF RotX(180°), p=(x,−y,−z)/100, q=(w,x,−y,−z).
- Kamigoye, 4 frames PASS: f060 crouch, f180 setup (best frame), f240 press (technically correct per clip, but clip has no airborne phase — feet never leave mat, max 0.24 m — reads as ground roll-through, not a shooting star press), f300 recover. Bonus Rope Walk f120: Finn at corner, arms spread in balance-beam pose, PASS (Finn only; no decoded receiver pair exists).
- Renders in bannon-modded-move-packs/renders/: cdg2-f150-launch.png, cdg2-f178-crouch.png, cdg2-f200-midair.png, cdg2-f213-impact.png, kamigoye-f060-crouch.png, kamigoye-f180-setup.png, kamigoye-f240-press.png, kamigoye-f300-recover.png, ropewalk-f120-walk.png.
- Broken in clip data (not rendered as the move): CDG2 frames ≥ f215 and Rope Walk frames ≥ f190 — single-frame root teleports (~95 cm / ~91 cm), then body sits ~1.2–1.3 m UNDER the mat, near-frozen, to end of clip. Kamigoye primary 55144a000 and Stinger primary 42208a000 were never shipped in the packs; Adef-paired variants used instead. Rope Walk has no decoded receiver pair. Climb/rope walk authored at mat level — Finn is not on the turnbuckle or top rope in clip data; renders show clips as decoded, not faking height. Ring is a procedural stand-in (flat blue mat, no branding), not 2K geometry.
- Flag: a sibling lane swept all 27 moves into renders/ in parallel. Two of its filenames fall inside the broken tails verified here — coup-de-grace-2-f220/f260/f311/f345.png (CDG2 under floor from f225) and rope-walking-coup-de-grace-f245/f441.png (Rope Walk under floor from f190) — and its standing-shooting-star-press-kamigoye-f027/f136/f245.png predate the Kamigoye row fix, so they likely show the old receiver-clip-as-attacker pairing. Check before presenting any of those as good frames.
- Record: bannon-finn-coup-de-grace.md

### Append fix + show/mode wiring pack — ready, files only
- Patch: bannon-land-all/APPEND_FIX.patch — marker() fix + BRICKS 5 → 22 + TIER0 header fix + WHOLE_DIRS additions. (Superseded for the fixed script by the connector lane's append_bricks_FIXED.py — see Corrections above. The pack patch remains the workspace record of the fix.)
- Test: bannon-land-all/APPEND_FIX_TEST.py — PASS, exit 0. Old marker misses 5/5 live bricks (bug reproduced); new marker finds 5/5; TIER0 old header missed by both, fixed header found; 16 new-brick markers verified; append-once / skip-on-rerun proven for all 17 newly appended bricks. Pack bricks re-verified: 18/18 HTML files node --check PASS (19 script blocks).
- Caveats: hunk B old text and all @@ line numbers are reconstructed (no repo copy here) — VM lane must grep -n real line numbers first; hunk C (TIER0 first line) will reject on the source doc's "..." ellipsis — sed fallback in preamble, proven to work.
- Show/mode systems: bannon-show-mode-systems-100.md — 28 systems: 12 at score 1, 0 at score 2, 16 at 0. Structure 12/28 ≈ 43%. First batch: Tier 0 + Sdb + Universe (29 shows / 391 pairs / 358 stat rows) + MatchCreator (bitmasks only, no invented scalar values) + Island-enable (408 .jsfb decoded; harness BFS 127/127 must stay green).
- Correction: "0% appended" is stale — the 5 A0 bricks + Create-Show + Create-Arena + Shows + Island + Sdb ARE live on main @ eb352e4 (5,614,597 B). Still not appended: modes ×4, creation ×1, TIER0, all 16 pack bricks.
- Pack totals: bannon-land-all/ now 160 files, 5.6 MB — 129 docs, 18 bricks, 8 registries, APPEND_FIX.patch, APPEND_FIX_TEST.py, updated INDEX.md and CHECKPOINT.md.

### Shinobi lighting — confirmed
- viewer/render.html (50,374 B) contains shinobiRig, SHINOBI_CFG (dark venue, green #39ff14 / cyan #00e5ff). All 5 lit renders exist, 1280x720 (inside 1280x520).
- Textured, not grey, confirmed two ways: pixel sampling close-ups 1,489–1,680 distinct colours, grey fraction 0.42–0.48; GLB shinobi_island_arena.glb (2,853,124 B) 33 embedded images, 35 materials; shinobi_island_ring.glb (1,668,060 B) 2 images, 7 materials.
- Disk: /tmp recovered — 31M used of 512M, 482M avail, 6% (was 100% earlier). Root overlay 6.9G avail (6%); /home/hatch 121G avail (20%).
- Note: MEMORY.md was updated during this run (outside this conversation): Story Mode, God Within, and Career Mode are three separate modes — Story Mode (Showcase renamed, books) is NOT Career Mode and NOT God Within; God Within is its own mode and the Island is PART of God Within; Career Mode is renamed from 2K26 MyCareer/MyRISE, get 100% of 2K26 MyCareer in first, then modify RTRs/cutscenes/stories to fit the owner's universe/books, pick ANY character MDickie style.

## NOT landed yet (still blocked / pending)

- Docs B2–B10 (129+ records, Universe/GM/Rosters, created arenas/shows, show-mode wiring docs, fill-gaps, move-packs, rings/arenas, branding metadata, all-clips text) — pending per-file diff vs web-upgrade, then one branch/PR per batch.
- Decoded clips C1–C10 (38 new clips vs repo's 97; canonical 135 total) — 10 batches, ~15 MiB each.
- Binaries: 2,151 bannon files, 9.6 GB (GLB 235 / 677.5 MB, PNG 1,547 / 612.4 MB, ZIP 27 / 4.7 GB, TNA RAR 3.5 GB). Connector is text-only — cannot push. Route: git from an authed machine/VM, LFS, or Release. No LFS configured on Bannon. TNA 3.5 GB needs an owner decision (Release split vs VM-hosted).
- Append run: the fixed script is landed but NOT applied to tools/bricks-2k26/append_bricks.py yet, and no append has been run. That needs a checkout/VM run: apply patch, run append (9 new bricks per engine), verify, redeploy, fresh phone_play census.
- Wiring to actually play: show/mode systems, decoded clips through the move-execution seam, Finn Bálor Coup De Grace 2 render — workspace bricks only, not wired into the playable build. Live playable state is unchanged: ring kit + chop clip only.
- web-upgrade → main sync: NOT done. web-upgrade is 16+ commits ahead of main (eb352e4, PR #357).
- Open PR queue: #388, #382, #198 are dirty/conflicted (need a git-authed machine to rebase); #130, #147, #148 unstable.

## What is actually playable now

- Workspace demo only: 27/27 mod moves playable in demo.html (headless-verified), Finn doing Coup De Grace 2 and Kamigoye on Big Cass, eye-checked frames listed above.
- Live playable build: unchanged — ring kit + chop clip 4662 only. No new move, system, or arena is playable live yet.
