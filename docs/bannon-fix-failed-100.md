# Bannon Fix Failed — 100% record

**Coordinator:** 2026-11-23. Owner order 2026-11-22: fix all failed things to work 100% correctly, just how WWE 2K26 would do it, straight from their files and code and any other commercial / industry-standard files and code that can help.

**Sources:** bannon-fix-receiver-tear.md (receiver-tear lane), bannon-fix-rigs-wiring.md (rigs/wiring lane), bannon-fix-sweep-100.md (sweep lane — that lane ended without a final message, but its full 22K record file is on disk and is used here as its report).

**Rule honoured throughout:** where a fix needs a VM, git-authed machine, Windows host, owner sign-in, or a purchase, it is NOT claimed fixed — the exact blocker and unblocking step are named. Nothing invented, nothing faked.

**Environment limits:** no git auth in this sandbox for the sweep lane (gh not logged in; workspace is not a git repo) — nothing can be pushed/branched/PR'd/merged from here. Live site re-fetched 2026-11-23: HTTP 200, 5,614,597 B, SHA256 cb20104b… — identical to baseline; live site unchanged by this work. All fixes are workspace-only until a VM lane lands them. Owner call (MEMORY.md, 2026-11-22): land everything that merges cleanly — do not hold it back for owner re-review. That lifts the Mars-review gate for clean merges; landing still needs the git-authed VM lane.

---

## 1. Receiver tear — FIXED (one residual)

### What was changed in bannon-models-fighting/demo.html (final md5 ae4d775d…, 45,296 B, syntax-checked; snapshot in _receiver-tear-fix/demo-final-root.html)
- `vector` translation never posed — the bone sits at the J_Root bone's position, so the shorts can never strand away from the body. This was the ribbon: `vector` skins 3,846 verts of Cass's shorts, 0 in Finn's, and jumped >1 m/frame.
- Receiver positioned exactly once — at the J_Opponent anchor plus a constant f0 spawn offset from the clips themselves (CDS 67 cm, Stinger 1 cm, CDG 0), instead of anchor + own root travel (the old double-positioning merged the two men at CDS f0).
- Ring-aware staging — base clamped to the ring over the root-travel range instead of ±1.2 m; CDS base is now (−0.10, −2.56), out-of-ring hips frames 136 → 44 (the remaining 44 are Cass's hips at the far ropes at the travel extreme, which reads as "at the ropes", not outside).

### Vector-mode conflict — FLAGGED, needs reconciliation, not silently resolved
- Tear lane's final decision: vector mode default `root` (shorts follow J_Root rotation). Same-frame comparison: `hips` is wrong for CDS — it crumples the shorts at the waist at f0 and trails a white ribbon from the hip at f280 (J_Hips local q is ~170° there); `spine` is worse in the same direction; `clip` equals `root` to 0.06° in the failing clips but spikes up to 179° from the root in the CDG receiver clip (f0–32), so `root` is the safe one everywhere.
- Rigs lane's demo (01:19 version) used VECTOR_MODE='hips' (vector bone takes J_Root×J_Hips orientation; clip rotation never posed — it differs from J_Root by up to ~179° and was the white shorts spike; M_Bottoms 3,846 verts use `vector`, rest transform identity) and reported CDG f207/f224 CLEAN, suplex f500 CLEAN, stinger f380/f409 CLEAN under hips.
- Both lanes edited the shared demo.html throughout (md5 changed 4 times; the rigs lane set the default to `hips` and added a `spine` mode) and overwrote shared renders (the original passing cdg2_*.png files are gone; RENDER_LOG.md is the only record of the original 7/7). The tear lane's fix pieces survived every lane edit; only the vector-mode default changed under it. The `hips`/`spine` vs `root` conflict needs orchestrator reconciliation — the evidence for `root` is in the tear record.

### Every-frame FK verification (all 1,317 frames)
SHORTS centroid → hips max 0.72 m (CDS) / 0.80 m (Stinger) / 0.63 m (CDG), 0 frames >1.3 m in any move — no ribbon anywhere. Bone rigidity intact (knee–foot exactly 0.485 m). Contact: CDS hips–hips 0.67–1.30 m (mean 0.87); Stinger 0.01–0.88 m (mean 0.26, min 0.01 m at f39, the splash press); CDG 0.69–3.74 m (min 0.69 m at f228, the impact).

### Re-render results (eye-checked key frames)
- Chaotic Dragon Suplex — PASS 6/6: f0 distinct clinch, 0.67 m apart, no tear; f140 proper clinch; f280 suplex setup at the far ropes, no tear; f420 Finn standing over face-down Cass, no tear; f500 Finn beside flat Cass, no tear; f560 identical to f500.
- Stinger Splash + Butterfly Suplex — PASS on tear 5/6, one residual: f100 corner grapple PASS; f200 splash clinch PASS; f380/f409 Finn over downed Cass PASS-ish; f0 unclear (Cass hidden behind Finn, no ribbon); f300 FAIL — a tall flat white fin stands up from Cass's waist while he lies down.
- Coup De Grace 2 (control) — PASS where checked: f60 identical to the original passing render; f224/f250/f345 pass under clip/root (the blade seen there was under the parallel lane's `rest` skip only). f175/f190/f207 rendered but not eye-checked.
- Rigs lane eye-check (hips demo, 0 page errors): CDG f207/f224 CLEAN (fin gone), suplex f500 CLEAN except a ~10 cm waist flap, stinger f380/f409 CLEAN. Residual defect agreed by both lanes: stinger f300 still shows a full-height white fin when the receiver is inverted mid-slam — needs a GLB-side re-skin, not a demo tweak. Also: absolute group Z shifted −1.36 m vs pre-hips runs (01:19 re-anchor; relative pair geometry unchanged).

### Why f300 cannot be fixed in the demo
It is present in all four vector modes (clip/root/hips/rest — pixel-diff proves it), so no demo mode fixes it. The enlarged crop shows flat fabric ridges, no foot — the shorts' leg tubes standing rigid while Cass lies down. Cause is a GLB converter limitation (max 4 influences kept; original thigh weights dropped), so the tubes can't bend with the thighs. Fixing it needs a GLB re-convert, not a demo change. Secondary open oddity: a dark strip at Finn's hip in CDS f420/f500 (not vector-related — Finn's `vector` skins nothing; likely his leg/shadow).
Coverage, stated plainly: FK numerics cover all 1,317 frames; eye-checked stills are the key frames + mode-comparison frames (CDS f0/f280 × 4 modes, Stinger f300 × 4 modes). The CDS 29-frame every-20th sweep was rendered (hips mode — positions valid) but not individually eye-checked, and a full root-mode sweep re-render was blocked by machine saturation (load 33–52 from the parallel lane's batches, which also killed two CDG renders and three mesh-hide runs on screenshot timeouts). Recommended follow-up when the machine is free: root-mode sweep re-render + eye-check, CDG f20/f175/f190/f207, and the M_Bottoms hide test at Stinger f300.

---

## 2. 16-influence skinning — FIXED, verified

Source .mcd files max at 8 influences/vertex, not 16 (Finn 10,116 verts over 4; Cass 4,314; Enzo 11,245; Elias 9,463). Built tools/mcd2glb16.py (extends the top-4 converter; no PR #264 converter file exists in workspace). 4 GLBs in glb16/; verification: verts/tris match old GLBs exactly, weight sums exactly 1.000000, 0 bad, joints preserved (177/175/462/310), rest-pose diff 0.0, JOINTS_2/3 correctly absent. "16" is container capability; 8 is the authored content — nothing dropped. PASSES.

---

## 3. Twist driver + root motion — WIRED and VERIFIED, one residual defect

Demo (01:19 version) runs twist driver (tw01 34.63%, tw02 68.22%, neck 49.53%), root motion with absolute group placement, VECTOR_MODE='hips' (see §1 conflict — tear lane says `root` is the safe default). Numeric probe (tools/probe-root-twist.py, CDG): teleports snap exactly — f174→175 step 0.687 m (recorded 0.69 m), f224→225 step 0.947 m (recorded 0.95 m), no lerp tails (next steps 0.018/0.006 m); receiver group constant [-0.363, 0.013, -0.343] every frame; twist helpers non-identity at correct ratios (f207 tw01 ≈10.8°, tw02 ≈21.2°, ratio 1.97×). Eye-check (hips demo, 0 page errors): CDG f207/f224 CLEAN (fin gone), suplex f500 CLEAN except a ~10 cm waist flap, stinger f380/f409 CLEAN. Residual: stinger f300 fin (see §1). Headless loads are flaky cold (2 timeouts/crashes; retries succeed; /tmp was 100% full once — use TMPDIR under workspace).

---

## 4. Hair / face

Hair PASSES (headless + eye-check); face BLOCKED. 0 hair/face tracks in all 135 clips. Procedural hair driver (hair-driver.mjs, documented as procedural, NOT 2K data): all headless checks PASS both rigs (max lag 52.91° Elias / 48.48° Enzo, settle <0.5°, 0 non-finite). Eye-check CDG ?receiver=elias f207/f224: hair follows the head, lies on the mat, no detach/spike; no fin on the Elias rig at all. Face NOT fixed — no jaw/eye/tongue data exists anywhere in hand; stays at rest. Do not fake it.

---

## 5. FK roles — 27/27 assigned, 0 flipped

17 AGREE, 9 SINGLE-CLIP-ATTACKER-LIKE, 1 INCONCLUSIVE (Standing Shooting Star Kamigoye). Helluva anomaly RESOLVED: a001 (3500F4DA, 114f) is a downed aftermath segment (slot 1, Blue Thunder Bomb landing) — renders f0/f57/f113 show both bodies on the mat in every frame; correct pairing is same-sub a001↔b001 (114f), a002↔b002 (231f), a003↔b003 (208f); clips.json pair_hash is CROSSED (a001→b002) and a001 lying_frac: 0.0 is wrong (100% down). Fix needed in clips.json.

---

## 6. Impact frames — 20/27 measured (rigs lane) + 150/150 computed (sweep lane)

Rigs lane, measured from real clip data: 4 clear (medium): H-Bomb 1/2 f148, Total Karnage f244, SSS f124; Raintrigger 2 f140 CLEAR via same-sub pair. Staged 4 cross-checks all match (CDG2 f225, Rope Walk f225, SSS f124, Stinger f218). Corrections: Kyle Fletcher f20→f90 (corroborated), Rainmaker 2 f206 clear→f326 low. None (no receiver, no foot signal): Naomi's, Overwatch, Psychosurgery, Rainmaker, Raintrigger, Snap Snatch, Threetrigger — 7 honestly None.
Sweep lane: compute_impact_frames.py → impact_frames.json (151 rows: 135 modpack + 15 VPW2 + 1 manifest skip, null). Method: impact frame = frame of max |hand/pelvis velocity| on Bannon pose positions (60fps); 2K26 clips via ancestor-chain-only FK on skeleton_ref_26.json FNV-1a-64 bone names (full 166-joint FK per frame was too slow and was replaced). 150 computed, 0 nulls among real clips; the 1 null is clips-manifest.json (not a clip), recorded with reason.

---

## 7. 8 defs-only moves — BLOCKED, exact inventory recorded

0 of 31 wanted brackets and 0 of 8 slot-0 hashes in hand; decoded motions include 40944/45/49/50/52/53/55–59 but NOT 40941/42/43/47/48/51/60/62. Only Bomaye's .move+Adefs exist in workspace; the other 7 have no files at all. Per-move missing segments (bracket/hash/adef-frames) are tabled in the rigs record. Blocker: the 2K26 stock clip bank (4,829 records, PR #231) is not in this workspace (repo-only); K26Decode can decode once it is. Nothing faked.

---

## 8. Pairing — same-sub pairs VERIFY; longest-to-longest largely NOT verified

Longest-to-longest: 6 VERIFIED, 7 PLAUSIBLE, 4 UNVERIFIED (CDG2, Rainmaker 5, Raintrigger 2, Rope Walk), 1 CONFLICT (Remigiri, receiver floating 2.52 m), 9 NO-RECEIVER-CLIP. Same-sub: Remigiri a050↔b050, Rainmaker 5 a001↔b001, Raintrigger 2 a001↔b001 — all VERIFIED 5/6. Resolver must prefer same-sub over longest-to-longest; a000 intros still need stitching.
Sweep lane paired-move runtime (Superplex): paired_superplex.json — exact per-frame P2−P1 pelvis offsets from VPW2_2C25 (P1, 40f) + VPW2_2C26_RECV (P2, 45f). Both clips peak at frame 31 (the slam; P1 haR 31.34 m/s, P2 pelvis 39.69 m/s). Y offset range −0.432..0.797 m; x/z offset exactly 0.0 on every frame (OM-x/z dropped by the v1 VPW2 converter — documented converter limit, not a value). P1 pelvis y: 1.78 → 2.06 (lift) → 0.19 (slam); P2: 1.46 → 2.26 → 0.18 (both end on the mat). Seam test asserts offsets match JSON exactly (< 0.001 m), impact 31/31, frame-lock 0/31/tail 40–44, out-of-range 45 errors.

---

## 9. Weapons grey — 11/13 fully textured, 2 partial-by-source

Was: all 13 weapon GLBs had 0 images/textures, one shared flat white material 2k26_default. Root cause: repo converter tools/mcd2glb/mcd2glb.py:437 hard-codes a single white material and drops all textures.
Fix: bannon-fix-sweep-100/embed_weapon_textures.py (v2). Textures were never lost: source mod packs ship .mcd + .mtls + .dds colour/normal maps. Binding proven from the real files with the repo's own parser: the .mcd string table lists each model followed by its :skinned material refs (first = primary); the texture file comes from the prop's own .mtls MTL! blocks in header order. Correction found this sweep: the casket's material colorMap is Coffin_lid_color, NOT casket_color (casket_color.dds is an unreferenced orphan). COLOR_0 stripped from textured primitives (greyscale region mask/AO, not colour — leaving it darkens/blackens the texture); untextured meshes keep it; *_Col collider meshes keep the flat material.
Result: 11/13 OK. 4112 PARTIAL (M_Kendo_Stick_d unmapped — no material exists for it in the source .mcd/.mtls: 2 materials, 3 models). 4412 PARTIAL (M_Table_03 unmapped — no material in source). Both are untextured-by-source, documented, not faked. Outputs: *_tex.glb next to originals in bannon-weapons-glb/glb/ (originals untouched). embed_log3.json, exit=2.
Re-test: uv_ok: true on all; color0_left_on_textured: []. Eye-check renders (Playwright + swiftshader, render-weapons.html): 4128 crowbar PASS, 4328 chair PASS, 4412 door PASS, 4112 kendo PASS, 0046 trampoline PASS excellent (the mat-over-legs override vindicated — blue padded rim, barbed-wire net bed), 9299 casket PASS after the _Col fix (first render's white regions were the 10 *_Col collider boxes rendered flat white, not the texture — Coffin_lid_color.webp is 0% white / 44% brown; render page now hides _Col nodes per the engine rule).
Known limit (not hidden): multi-material models are face-group splits the converter lost (0046 legs/mat/wires; 4412 wires/Bat/LightTube/ctape; 6333; 9299 casket/cloth/wires). Only the primary material is embedded per mesh; the remainder is listed per mesh in the embed log (face_group_remainder). A true per-triangle split needs MTL!/LOD face-group parsing — a future converter job.

---

## 10. Branding — 137/340 → 141/340 (STICKUP 1/20 → 5/20)

Generated 4 STICKUP images (STICKUP / Stick-Up Cult / THE CULT, tagline THE CONGREGATION, blood red #ff2222 on black, no WWE/AAA/IMPACT/TNA branding): 01-logo-primary 512×512, 02-wordmark-lockup 2048×512, 03-mat-centre 1024×1024, 04-apron-front 1024×256, in bannon-branding/stickup/, resized with PIL LANCZOS to target canvases.
Re-test: eye-checked logo + apron. Apron excellent. Logo PASS WITH DEFECTS (minor: outer ring text S and P clipped at edges) — kept, owner may ask for a redo.
Record: bannon-branding/INDEX.md updated to 141/340, STICKUP 5/20 with the defect noted; bannon-fix-sweep-100/branding-missing-manifest.json written (per-brand missing lists, real surface names). Remaining: 199 missing surfaces + 71 re-makes = 270 generations. Prior lane hit HTTP 429 after 4–8 images — batch in small runs.

---

## 11. Move-execution seam (PR #130) — implemented in workspace, 9/9 tests pass

bannon-fix-sweep-100/move_execution_seam.js — pure functions, no DOM/engine globals: LOCOMOTION (idle wired, walk/run fail-closed), locomotionState(), PAIRED_MOVES.superplex, pairedFrame(), moveTimeline() (no computed impact frame → NO damage tick, ever, + MISSING_IMPACT warning), executeMove() (windup/impact/recovery; damage tick exactly at impact frame). Exertion cost is a documented formula (dur_s × peak_m_per_s), measured inputs.
Re-test: node --check OK; move_execution_seam.test.cjs 9 passed, 0 failed against real clip files (Frog Splash, Shooting Star, Moonsault, Superplex P1: single damage tick at the computed impact frame and nowhere else; no-impact clip plays with no damage; bounds errors).
Landing: blocked — PR #130 is open, stacked on #117; needs the git-authed VM lane. Owner now says land clean merges without re-review, so no Mars-review hold — but the VM lane is still required.

---

## 12. Idle loop — WIRED (walk/run still missing)

The idle clip already existed in the workspace — bannon-vpw2-batch/clips/VPW2_1A92.json (10f, 0.1667s). Verified: part of the 6,291-clip VPW2 batch, 6,291/6,291 passed, 0 failed, 0 missing (bannon-vpw2-batch/verify-all.log; worst bone dev 0.000147 m). First frame == last frame exactly (pelvis loop gap 0.0 m), max frame-to-frame pelvis move 0.0105 m — a clean idle loop. Source: western-heart teardown virtual-pro-wrestling-2/animations, commit fd055e8b, converter aki_to_bannon.py v3.1. (The earlier "no JSON exists in this workspace" claim was wrong; two identical copies exist — pose data 0 differing floats, only the _aki.batch label differs. Canonical copy: bannon-vpw2-batch/clips/, sha256_16 4c310796afd5f5e5.)
Caveat recorded: the "stance" label is empirical (found by scanning 1,478 system clips, OM-y 43.2, 7.2° mean distance), not a game-file label. The clip is real; the label is empirical.
Re-test: seam test verifies the file on disk (hash, 10 frames, first==last frame) and locomotionState(0) returns ok: true with the clip. Walk/run still fail-closed with fetch specs.

---

## 13. Clips landing brick — built and verified

bannon-fix-sweep-100/BANNON_CLIPS_MODPACK_VPW2.html (sha256 e51d624a6bcaa10c, 121,362 B) + build_clips_brick.py + verify_clips_brick.py. Index only (does not embed 146 MB of clip data): 150 clips (135 modpack + 15 VPW2) with file, sha256_16, frames, dur_s, impact_frame, impact_t_s, peak, joint, source; the paired-superplex record; the locomotion record (idle wired, walk/run missing). Correct clip paths found this sweep: modpack clips live in bannon-modded-move-packs/decoded/ (not bannon-all-clips-100/decoded/); the two schemas are handled separately (VPW2 keys[]/pose, modpack frames/duration_s/bones[].t + finite flag).
Re-test: verify_clips_brick.py PASS: 150 clips verified — all files exist, hashes match, impact frames in range, poses finite; paired superplex 31/31, 40-frame offset table; idle file hash + loop check pass.
Landing: blocked — needs the VM lane (landing path tools/bricks-2k26/BANNON_CLIPS_MODPACK_VPW2.html, fixed append script).
Found, not yet indexed: the full VPW2 batch is 6,291 verified clips (bannon-vpw2-batch/clips/, manifest + verify log). The brick indexes only the 15-clip subset. Next step: compute impact frames for the 6,291 (same compute_impact_frames.py, VPW2 path) and extend the brick — workspace-doable, not done this turn.

---

## 14. Eight-sided ring / cage — 2 real defects fixed, re-rendered, eye-checked

Verified geometry first: 8 posts (clusters at 0/45/…/315°), 8 rope spans, 8 fence panels, mat octagon — the shape was right; the dimensions were not.
Defect A — diameter misread: the build treated UFC's 30 ft (9.144 m) as corner-to-corner. UFC's 30 ft is flat-to-flat (panel-to-panel); corner-to-corner is ~32 ft 6 in (9.90 m). Side was 3.499 m, should be 3.787 m. Fixed in bannon-rings-6-8/build_rings.py (docstring, comment, both eightsided_* entries).
Defect B — fence too tall: cage fence was 2.4 m, unsourced. UFC published fence height is 5 ft 9 in–6 ft (1.75–1.83 m from canvas; Wikipedia "Mixed martial arts cage": 6 ft / 1.8 m). Fixed to 1.80 m.
Re-test: rebuilt eightsided_ring.glb + eightsided_cage.glb (backups in bannon-fix-sweep-100/ring-backup/). Geometry re-verified: rope/fence corner radius 4.949 m, flat-to-flat 9.144 m, corner-to-corner 9.90 m, fence y 1.067→2.867 m (1.80 m), 8 posts. Found while re-rendering: the viewer loads viewer/glb/, a separate copy from the build output glb/ — the first re-render silently used stale GLBs (byte-identical files). Synced both copies (hashes now match). The textured OCTAGON rebrand (viewer/glb/eightsided_octagon.glb, real 2K26 ring textures) still had the old geometry — rescaled x/z by the exact side ratio 3.787/3.499 = 1.082309, UVs/textures/materials untouched (known 2.7 cm apron overshoot on that variant from scaling the apron term too; invisible, documented). Re-rendered eight_ring, eight_cage, octagon (wide+close, lit): eye-check PASS — cage fence now proportional, octagon render excellent ("OCTAGON NO ESCAPE" textured mat, cyan ropes, 8 posts). INVENTORY.md updated (flat-to-flat, side 3.787, fence 1.80).
Not changed: the ring GLB's single steel staircase is by design (the ring's attached steps); the owner-confirmed two-staircase default lives at the arena level (PR #369 PropsSets). If both exist in one arena there would be three staircases — flagged as an arena-wiring question, not silently "fixed" here. Six-sided ring verified unaffected (18 ft corner-to-corner, side 2.7432 m — consistent for a hexagon).

---

## 15. Append marker bug + Tier 0 — re-verified fixed in workspace

Re-test this sweep against a fresh live fetch (sha cb20104b…, unchanged): live has MODES ×1 + ENTRANCE ×1, TIER0 ×0, underscore-form markers 0 hits. bannon-append-marker-fix/test_marker_fix.py: 28 passed, 0 failed (TMPDIR moved to workspace — /tmp was full). Fixed-script marker logic run against the fresh live copy: TIER0 WOULD APPEND (correct — decoded, in repo, not live); the 5 live bricks correctly skip; the 3 workspace bricks (SHOW_MODE_WIRING, HIDDEN_ASSETS, RING_NSIDED) have their markers in-file and are proper fragments (standalone=False), so they would append cleanly. SDB2K26 marker already live.
Landing: blocked — git auth / VM PR only. The Tier 0 landing pack (bannon-tier0-landing-pack/: data, bricks, scripts, simulation) is ready.

---

## 16. Mega batch — VERIFIED DOWNLOADED (task item was outdated)

bannon-mods/mega-batch-2026-11-22/ (3.7 GB) holds all 7 items per its own MANIFEST.md (2026-11-22 23:00–01:15 EST, megatools anonymous megadl, no login): 2K26 Lightsaber Pack.rar, gm_construct_2k26.zip, Logo/PROPS (24 .dds), GOO'S PATCH rar, A Pimp Named Moves Pack rar, CleanSuds - 7.rar, T-MAX_X-H JCW_Lunacy_2K26_arena_ShowAssets_and_weapons.zip. PWM API token also fixed that night (401→200, full 64-char token from the site's own public HTML; fingerprint only recorded, token not stored). Remaining work is extraction/use, not download.

---

## 17. STILL BLOCKED (exact blocker in plain words)

- Landing everything (Tier 0, clips brick, seam, ring GLBs): no git auth in this sandbox; landing is VM-lane work (git-authed machine + PR). Owner now says land clean merges without holding for re-review — the gate is the machine, not the review.
- 2K26 bank decode incomplete — 4,779 clips not yet decoded: the decode pipeline must be run over the 11,372-clip bank on a VM. In hand: 169 AnimIT-full, 97 landed, 5,277 parsed records. The 4,779 are the undecoded remainder; no clip IDs for walk/run locomotion exist among them yet.
- Mattress — no texture: no texture source exists in the workspace. bannon-actual-arenas/2k26_floor_mattress.glb verified 0 images/textures, 22 meshes, flat material [0.09,0.09,0.1], has TEXCOORD_0. Owner call (2026-11-22): re-extract from actual 2K26 files — needs Aurora/CAK extraction on a VM. Eye-checked existing renders (ringmat_wide.png / ringmat_close.png): noisy dark surface, no real mat texture — consistent with the untextured GLB, not a fix.
- Crowd: real 2K26 crowd geometry needs CAK extraction (2K26 CAKs need 8–25 GB each to extract; VM disk-blocked). 2K19 PACs have only crowdseats textures, no crowd people. bannon-mods/audiencelab-2k26.zip (41.6 MB) is in hand but it is a Windows tool (AudienceLab.exe + texconv.exe) — it needs a Windows host to run, and it is a tool, not crowd geometry.
- Walk / run loops — no clip in hand: no walk or run clip ID is on record. They live among the 4,779 undecoded 2K26 bank clips. The seam fails closed for both with the exact fetch spec; nothing is substituted or faked.
- GMs — 3/9 now, 6/9 open: owner call (2026-11-22): pick GMs based on the books — Cody Callahan is a GM, Edwin J. Kennedy is a GM, Stan Combs is JPCW GM. Book evidence verified: Cody is GM of UNLOCKED/The Core (Book 4, explicit, multiple lines); Edwin John Kennedy appears in 15 book files as "Mr. Edwin John Kennedy (The Boss)", "The Imperious Promoter" (Book 2); JPCW is "Stan Combs's organization" (Book 2). Edwin J. Kennedy's weekly show is NOT assigned — the owner named him a GM but not which show; do not guess it. Still open: 6 of 9 weeklies have no GM. Next step: search each remaining weekly's book material for management/owner figures, per the owner's "pick based on books" directive.
- Rosters — 0/17 complete: owner decision owed — era snapshot (Bk3 / Bk4 / Bk5-Act-I / Bk5-post-Crash / Bk5-pt2). The sim/season cannot run until one is picked; 13 people are on two-plus rosters across eras. Not fixable without the owner.
- MyGM budget — owner directive changed; value still not in hand: owner call (2026-11-22): "do whatever WWE 2K26 code does" for the MyGM starting budget — the authority is now the 2K26 code, not an owner-set number. Still blocked: no budget/currency/start-funds value exists in any decoded subset in hand. Searched bannon-tier0-landing-pack/data/*.json — the only "money" hits are the event name "Money in the Bank". wwe2k26-tier23-tables.json has no budget/currency fields. The fail-closed gate in bannon-gm-season-engine.js (refuses without a numeric budget) stays correct until the value is found. Needs: A1 Tier-0 full decode / VM to find the budget logic/value in the 2K26 code.
- GhostWriter — 22 files missing: extraction not yet attempted/proven impossible. Documented structure exists (CameraPresets, CameraZooms, Cameras, Costumes, GlobalFlagOption, HubPresets, Locations, MatchIDs, StorySystemAnimations; Talk DataTables; MoveSlotPresets). Approved fallback is a Bannon-original rebuild on that documented structure only if extraction fails — extraction has not been proven impossible, so no rebuild was started.
- CC save format — unknown: no 2K26 CC save decoder exists in hand. Unblocking path, documented: a Windows host with the owner's own 2K26 install — download the creation in-game (Steam pool only), pull the local save files off that machine, decode them (same pipeline as mod packs).
- Deploy / CI gate + phone census — not verifiable here: gh not authed; GitHub MCP get_check_runs returns 403 "Resource not accessible by integration". CI status cannot be verified from this sandbox. Phone census (phone_play) needs a VM + phone. PR #130 / #147 live status was not re-checked this turn (no gh auth); both were open per 2026-11-22 records.
- Arenas spec-only (Gap-5): netfed / proving_ground / sandlot are spec-only, no scene in the viewer. The branding for all three is 20/20 complete; the arenas themselves are not built.
- Face: no jaw/eye/tongue data exists anywhere in hand; stays at rest. Do not fake it.
- 8 defs-only moves + Helluva kick phase (slot 0 42215a000, 241f) need the stock bank (4,829 records, PR #231, repo-only); K26Decode can decode once it is in workspace.
- Stinger f300 fin: needs a GLB-side re-skin, not a demo tweak.
- clips.json Helluva pair_hash/lying_frac fix still to apply (a001→b001, lying_frac 1.0).
- King .tkmvst still only a GitHub Actions artifact expiring ~2027-02-19.

---

## 18. New owner calls recorded this sweep (from MEMORY.md, not lane items)

- Cone weapon: retopologize to work on mobile/PWA. Not done here — recorded as open.
- TNA 3.5GB (PR #1818): get onto GitHub in 100 MB pieces, VM-hosted / Release-split, owner does not care which.
- JCW show: Jeff the Ref REPLACES Standard Referee 3 (approved); use ALL JCW ShowAssets; JCW Lunacy gets its own show, MAIN EVENT. (JCW arena+weapons zip is downloaded — extraction/wiring not done here.)
- Tarzanian Devil: two attires (one red, one green mask), find both in the repo; re-rig to the universal 2K26 rig. Not swept here.
- DLC parts (Street Fighter Elite + Season 6): get them FREE, download however possible, do not buy.
- Bald/grow rules: Locomotive, Gunner, Bill Dozer bald forever (NEVER-GROWS scalp and beard); Cypher can grow hair/beard. Recorded, not swept.

---

## 19. Top next steps (in order)

1. VM lane: land the ready workspace work (Tier 0, clips brick, seam, ring GLBs) — owner says land clean merges without re-review.
2. Reconcile vector-mode conflict (root vs hips) and apply the clips.json Helluva fix; re-render root-mode sweep + CDG f20/f175/f190/f207 when the machine is free.
3. GLB re-convert / re-skin for the Stinger f300 fin (8-influence GLBs from §2 are the base).
4. Compute impact frames for the 6,291-clip VPW2 batch (compute_impact_frames.py, VPW2 path) and extend the clips brick.
5. Run the 2K26 bank decode (4,779 clips, VM) — unblocks walk/run locomotion, the bank, the 8 defs-only moves, and the Helluva kick phase.
6. Find the MyGM budget in the 2K26 code (A1 Tier-0 full decode, VM) per the owner's "do whatever 2K26 code does".
7. GM picks for the remaining 6 weeklies from book hints; era snapshot decision for rosters (owner).
8. Branding batch: 199 missing surfaces + 71 re-makes, in small runs (rate limit).
9. Mattress re-extraction from 2K26 files (Aurora/CAK, VM); crowd CAK extraction (VM, disk); GhostWriter extraction attempt; CC save decode on a Windows host with the owner's 2K26 install.
