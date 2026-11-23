# Bannon Big Batch 100% — consolidated record
Date: 2026-11-22. Owner order: more of the game done at a time — more 2K26 files in, decode/decrypt, more of the game built, 100%.
Method: GitHub connector already connected as mhvnsnt (NOT the PAT, NOT git clone). Bundled into few large pushes. Each GitHub write still asks for approval when it runs (preapproval NOT supported for push_files/create_branch/create_pull_request/merge_pull_request) — batching is how the card count was cut.

## Batch 1 — Land decoded 2K26 content (DONE, MERGED)
- Branch: muse/big-batch-1-2k26-land-2026-11-22, from main eb352e4. PR #402. Merged to main, merge commit fc6d6b56. New main head verified live after merge; tools/modes/bannon-career-mode.js re-fetched from main.
- Landed: 422 files, 8,934,674 bytes, 5 commits, add-only, no force, never pushed to main directly. CHECKPOINT.md went first (it did not exist at repo root on main before this batch), with a Batch 1 execution note appended.
- Docs, 133 files: 2K26-to-100% audit, show-mode systems 28-system table, career/GM/Universe record, universe/GM rosters/shows, arenas lighting, story-mode design docs (136 book matches: Bk1 14, Bk2 15, Bk3 31, Bk4 34, Bk5 21, Bk6 21, Bk7 0), hidden props/arenas/systems catalogues, Tier 0 and Sdb records, ring-kit and rebrand records.
- Tools bricks and registries, 37 files: 18 HTML bricks (weapons/cages/MITB, diving finishers, comebacks/multiman, fill-gaps including OMG MatchCreator, hidden assets, moveset creator, ring N-sided), 9 JSON registries (819 hidden props, hidden-props wired, props set, 35 moveset-creator moves, 137 mod-move clips, 40 community features, removed match types, 91 precracked sources, free tools), 4 JS mode bricks in tools/modes (Universe sim, GM season engine, Career mode, GodWithin Island), 6 show-mode files in tools/show-mode (GM/Rosters/Universe HTML plus shows wiring JSON).
- Created arenas/shows, 84 files in tools/created-arenas: 16 arena JSONs, 11 show profiles, 53 propsets, picker and lighting HTMLs, arenas map and creator picker data.
- Branding text, 164 files in assets/branding: INDEX.md plus 163 per-image JSON manifests.
- Root, 4 files: CHECKPOINT.md, INDEX.md, APPEND_FIX.patch, APPEND_FIX_TEST.py.
- Verified before push: every JSON parses, every file UTF-8, 0 symlinks, 4 JS bricks node --check PASS, 25 HTML script blocks node --check PASS, 6 files re-fetched from the branch by blob SHA after push. No grey/untextured renders pushed as finished.
- Already on main, verified live, NOT re-pushed: Tier 0 teams (40 teams), MatchCreatorTables (156 configs), UniverseData (29 shows), MyGM stars (479), Sdb ENG.strings.json (8,548,195 bytes) — all blob SHAs matched the records.
- Manifest: ~/workspace/bannon-big-batch-1-manifest.md. Staging: ~/workspace/bannon-batch1-staging.

### Batch 1 blocked (exact)
- 135 decoded mod-pack clips (213 MB JSON): GitHub connector only carries UTF-8 text and rejects large request bodies — full 8.9 MB snapshot got HTTP 413, so 213 MB cannot go through it. Needs git LFS, a GitHub Release, or a VM push from a git-authed machine. The 137-clip registry JSON did land as a pointer.
- 189 branding PNGs (322 MB) and 76 Universe/GM show images (3.6 MB PNG): binary files cannot go through the connector's text-only push. JSON manifests did land. Count correction: INDEX header says 97 of 340, audit recount is 137 on disk, 203 still missing.
- Ring, weapon and prop GLBs (incl. 15 six-sided/TNA/LUCHA ring GLBs): binary, same reason. Ring N-sided wiring brick did land.
- Story-mode matches list as standalone file: no bannon-story-mode-all-matches.md exists anywhere in the workspace, so there was nothing to land; the 136-match count landed inside the percent-to-100 audit doc instead.
- Nothing in this batch is appended to the engine or live yet: APPEND_FIX.patch must be applied in a repo checkout first (append_bricks.py would otherwise double-append the 5 live bricks), then append scripts run, then redeploy and fresh phone census. Landing is not wiring.

## Batch 2 — Decode next big batch (DONE, workspace only)
First attempt errored on a runtime restart drain (no result produced); retry completed. Record: ~/workspace/bannon-big-batch-decode.md.

### Decoded this batch
- Stock 2K26 MotionArea (big new find — two banks check-verified but never decoded before): 974 entries decoded with approved K26Decode (sha256 re-verified 08ed1272…47dda2), 0 skipped. 960 unique clip files: 769 from MotionArea_26000_26500 plus 205 from MotionArea_40900_41000, 382,477 frames (106 minutes at 60 fps), 196 unique motion IDs. No move names attached — stock motion IDs have no name join in hand, none invented.
- VPW2 full bank: 6,291 clips total. First attempt had converted 2,662 but never wrote a manifest, so those 2,662 were verified read-only (no re-decode) and the remaining 3,629 converted in priority order: P1 strike library 392, P2 slam/grapple/dives 591, P3 rest 2,646. Locomotion (idle/walk/run) lives in VPW2 system clips — all 1,478 already converted and verified here, including stance clip 1A92. The 15 prior-lane VPW2 clips reproduce exactly (max pose difference 0.0 on all 15).
- Port packs (first attempt, not re-decoded): 214 unique clips, already decoded. Mod-pack 135 clips not re-decoded.

### Verification
- MotionArea quaternions + finite: 960/960 unique files PASS, 0 failed. Worst |q|−1 = 3.331e-16. Every t/q finite, every q unit-norm, frames/tracks match bank manifests.
- VPW2 finite + bone rigidity + floor + rotation unwrap: 6,291/6,291 PASS, 0 failed. Note: VPW2 clip JSONs carry joint positions, not quaternions, source is int16 rotation channels, so no quaternion to verify for VPW2 — finite values, bone rigidity (max deviation 0.001 m), foot floor, unwrap continuity are the equivalent checks, all passed.
- Port packs quaternions + finite: 214/214 PASS (first attempt's report, worst |q|−1 3.331e-16).
- FK checks: port packs 214/214 run — 54 PASS, 0 FAIL, 160 N/A (partial/camera segments, 2–28 tracks, zero skeleton tracks, FK cannot apply; passing clips max rigid-bone spread 0.0003 cm). MotionArea FK sampled: 150/755 checked, 150 PASS, 0 fail, max rigid spread 0.0 cm; root single-frame steps up to 136.54 cm recorded as source splices, not decode errors. Full MotionArea FK still running in background at close, as is rounded landing (395/959 files done); verified raw decodes plus manifest already landed, nothing blocked on it.

### Wired into moveset library
- moveset-library.json built: 7,472 entries, 7,464 decoded (port packs 214 + VPW2 6,291 + MotionArea 959 unique hashes), 8 entries marked needs decode. Every decoded entry's clip path verified to resolve on disk (0 missing).
- applyDecoded() harness: 9/9 PASS — decoded portpack and VPW2 clips assign; wrong-path, unknown-id, all undecoded categories refuse with 'needs decode'. No move faked, no bind pose presented as a move. Nothing merged to repo, nothing live in a match — no Bannon checkout or git auth in this sandbox; still only 1 clip (chop, 4662) plays live.

### Batch 2 blocked (exact)
- Named 2K26 idle/walk/run loops: the two MotionArea banks in hand contain no identifiable idle/walk/run loops (motion IDs have no name join), remaining stock banks are not in this workspace — they live on the VM or in unextracted CAKs. Run the AnimIT pull on the VM first.
- Rest of stock 2K26 strike/slam library: same blocker — only the 974 stock entries decoded here are in hand beyond the 97 landed plus 72 decoded-but-unlanded AnimIT clips in the repo, which are not in this workspace to re-decode.
- 2K19 clips: 0 decoded here. Correction — PAC unpacker and YANM keyframe decoder DO exist in this workspace, but no 2K19 .pac file is anywhere in it, and assets/2k19-packs/ does not exist on Bannon main. Packs location must be re-confirmed before anything can be unpacked. The 973 clips already in Bannon format live in the repo engine bank, not here.
- Tekken 383: 0 decoded here. Clip JSONs live in the repo, not this workspace, and all 383 are PARTIAL (attacker only, no receiver, root x/z dropped). Full decode needs a two-performer source or per-fighter .tkmvst extractions; King .tkmvst is only a GitHub Actions artifact (expires 2027-02-19), downloading it needs GitHub auth this workspace does not have.
- KoC2 MVS motions (16,660 files): 0 decoded. MVS bitstream uncracked — no joint data, keyframe layout, or quantization scheme known. Next step: disassemble the KoC2 ELF MotionBase loader. No KoC2 decode claimed.
- TNA ANIM WADs (5 files): 0 decoded. No WAD/animation decoder exists; format must be reverse-engineered from TNAPOV.ELF first.
- Def Jam .orl motions (450): 0 decoded. No .orl-to-Bannon decoder exists; EAGL spec in hand but bone-track decode not built.
- Mod-pack defs-only moves (8): no .clip files shipped, nothing to decode; they reuse stock 2K26 clip IDs.
- Environment: /tmp (512 MB tmpfs) 100% full with old lanes' scratch — new scratch kept in workspace. VM heavily shared (other lanes running TTS, Chromium, TNA builds, another decode_banks.py), which is why supplementary FK sampling and rounded landing are slow and still running in background; decodes, verification, library, tests above are all complete.

## Batch 3 — Build more of the game at a time (DONE, workspace drafts only)
Record: ~/workspace/bannon-big-batch-build.md. Nothing merged, nothing live.

### Marker bugs — fixed and re-proved
Both original bugs reproduced on the originals (5/5 live bricks would double-append; Creation would skip forever) and proven fixed in patched scripts. Two more found: ring brick's marker was a placeholder not present in the real brick file (would have aborted every run — fixed with verified line-2 title string), and tests still asserted an old "ENTRANCE v2" marker while the script correctly uses the bare prefix — verified fresh that "v2" occurs 0 times in the live build, tests now prove the fix against real live headers. Prior lane's /tmp/bsmw test fixtures were wiped by the service restart; all 7 rebuilt from real headers plus a durable copy the test falls back to. All four suites green on final re-run: 32/32, 25/25, 17/17, 119/119.

### Append + deploy
Append order set across 4 scripts: Tier 0 first, then modes x4, Creation, then show-mode wiring + hidden assets + ring + moveset-creator + play brick. Both deploy lists updated with the moveset-creator JSON (the only gap found; every other dir was already listed). New bricks: BANNON_BIG_BATCH_PLAY.html (play wiring) and BANNON_MOVESET_CREATOR.html (fragment, 35 moves / 27 decoded / 137 clips).

### Systems wired to play (headless harness, 25/25 — startFight is stubbed, so live phone play still needs phone_play after deploy)
- Universe week: 7 shows x 5 + THE CRASH x 3 = 38/38 matches, week 1 to 2, next card 8 matches. RUN SHOW live path reaches startFight with exact setup (Monday Night NWC, VIPER vs KAGE).
- GM season: 4 weeks x 5 = 20 matches, standings sum to 20, THE CRASH booked as PLE, Ronye signed. Runs on labelled harness test inputs (Cody Callahan as GM, Bk5 Act I era, 10-person roster, test ratings) — NOT book-accurate values. Power Cards, Dramas, Commissioner Goals refuse MISSING, as designed.
- Career pick-any-character: Bannon (Marquis) face, 4 weeks, 3-1, level 2, xp 125 — and Maime, a manager, heel, also 3-1, level 2, proving pick-any works for any character. Separate from Story Mode and God Within. MyRISE chapters refuse MISSING.
- God Within / Island: entered, Island enabled (was inert), Locker Room to My Booth in 6 steps, rewards, factions, island GM. Standalone Island entry refused; quest start refuses MISSING (no Story files exist anywhere).
- Refusals all correct: John Cena refused, Hall Nighter refused as weekly GM, GM without a budget refused, unknown show refused.

### Match demo — Finn Bálor 2019 Coup De Grace 2 on Big Cass (1280x720, textured, 72 bones applied on each model, eye-checked)
- Pass: f000 (both standing, textured), f086 (Cass down), f150 (Finn at ropes), f213 wide/close/side — impact reads clearly as a double foot stomp onto the downed Cass, feet on chest. Same decoded receiver clip on Elias also passes — move retargets onto every model.
- Fail: f230, f240, f260, f280, f300 — Finn invisible or half-buried. Measured cause, not a render bug: decoded attacker clip's root motion dives 1.35 m up at the apex, lands at f220, then plunges 1.33 m below the mat and stays there (hips Y -0.33, head Y -0.05 to +0.35, confirmed by bone probe). Cass's clip is floor-valid throughout. Move plays perfectly through impact; raw tail (f220–f345) is not floor-valid and must never play raw in-game — move ends/blends at impact, or tail's root track needs repair. A root-Y clamp is NOT the fix (it would float the body ~1 m). f345 end pose reads fine (Finn prone on the mat).

### Batch 3 blocked (exact)
- Nothing merged or live. No local Bannon checkout in this sandbox and gh is not logged in, so no one here can clone the private repo, run the append, or deploy. A VM/git-authed lane must do it — record has a full RUN_SHEET addendum for that lane.
- No fresh phone_play census: rendered live play on a phone is unproven for every system until after deploy.
- GM season needs owner calls to be real: era snapshot, GMs for 8 of 9 weeklies, a real budget. Until then it plays on labelled test inputs.
- Island quests cannot complete: the 16 Story files have no source anywhere; ranks, TowerMode, events likewise.
- Coup De Grace 2 tail sinks the attacker below the mat (source-clip root motion) — moveset-lane call needed.
- Finn/Cass GLB repo home is unknown from any workspace record, so they are in neither deploy list — VM lane must confirm it.
- /tmp is 97% full (another lane's 428 MB scratch, not deleted); local render server wedges under load and was restarted twice — renders were retried clean.

## Consolidated bottom line
- Merged to main: Batch 1 only — PR #402, merge fc6d6b56, 422 files, 8,934,674 bytes. Everything else is workspace drafts / decoded files in workspace, NOT in the repo, NOT live.
- Playable now, live: still only the ring kit + the one chop clip (4662). Headless-proven: Universe week 38/38, GM season 20 matches, Career pick-any, God Within/Island entry, Coup De Grace 2 through impact.
- Single next unblocker: a VM/git-authed lane must apply APPEND_FIX.patch in a repo checkout, run the 4 append scripts in order, redeploy, and run a fresh phone census — plus a binary route (git LFS / GitHub Release / VM push) for the 135 decoded clips (213 MB), 189 branding PNGs (322 MB), 76 show images, and all GLBs, which the text-only GitHub connector cannot carry.
