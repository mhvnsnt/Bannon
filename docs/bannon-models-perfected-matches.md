# Bannon — Models Perfected, Animations on Every Model, Real Matches

Date: 2026-11-22/23. Owner order: perfect all models — skeletons and rigs perfected, animations decoded and perfected, working on EVERY model, so real matches can be seen. Workspace-only work; nothing in this record was pushed to any repo (GitHub token storage was still pending when this was built — everything below is landing-ready).

## 0. Plain answer

One real match move is proven, on film: Finn Bálor 2019 doing the Coup De Grace 2 on Big Cass, 346 frames, eye-checked 7/7 frames, video built and verified. Two more moves render but BREAK on the receiver — the receiver's body tears into a ribbon stretched across the ring — and the cause is found in the data (see §3), with the fix named. The rigs are mapped and the twist/root-motion work is built, but no rig is fully "perfected" yet: all four are still 4-influence skinned, hair and face never move, and the twist driver / root motion / wiring bricks are built but not yet wired into the demo or engine. 27 of 35 mod moves resolve to a decoded clip; 8 refuse (defs-only, no clip exists). Only 1 of 4 staged moves has a clean impact frame.

## 1. Rig audit — per-model status (measured from the files)

243 GLBs scanned across the workspace. Only 8 contain a fighter skeleton — the same 4 fighters twice (plain + textured copies, byte-identical rigs). No Cody, Punk, AJ, or Flair GLB exists anywhere, so the PR #264 16-influence claim cannot be verified from files in hand.

| Rig | Skin joints | Tris | Mapping to skeleton_ref_26 (166 joints) | Perfected? |
|---|---|---|---|---|
| Finn Bálor 2019 | 177 | 71,927 | 166/177 = 93.79% | NO |
| Big Cass | 175 | 90,344 | 166/175 = 94.86% | NO |
| Elias | 310 (132 hair) | 72,333 | 166/310 = 53.55% | NO |
| Enzo Amore | 462 (285 hair) | 72,224 | 166/462 = 35.93% | NO |

All four contain all 166 reference joints. Body rest poses are template-identical (hips 1.087 m, head 1.776 m, bone lengths equal to 4 decimals). Rest pose vs skeleton_ref verified to 0.055 mm max error on Finn (rotation diff 0.000086), parents 0 mismatches — except one real defect: Elias's H_Ebw_Out_L / H_Ebw_Out_R rest positions are 1.047 cm off the skeleton reference.

Unmapped joints: Finn — face joints (jaw, 4 tongue, 2 teeth, 2 eyes) + YCL_AP_003/004 (dead, zero skin weight). Big Cass — the 9 face joints only. Elias/Enzo — the low percentages are the hair rigs only, not the body.

### What is perfected
- Joint-name mapping for all 4 rigs (full lists in `bannon-models-perfected/joint_mapping.json`).
- Twist-helper driver — built and headless-tested (`bannon-models-perfected/twist-driver.mjs`, `test-twist-driver.mjs`). The clip carries zero H_ tracks, so the full twist was hitting the single wrist joint (candy-wrap). Fractions measured from rest geometry: tw01 at 34.63% along elbow-to-wrist, tw02 at 68.22%, neck helper at 49.53%. Wrist rest pose is itself twisted exactly 90.00°, so the driver uses twist change-from-rest. Result on the real CDG clip: left forearm dynamic twist max 35.55° now spreads 0 → 12.31 → 24.25 → 35.55 (65.4% reduction in the worst twist step); right forearm 32.70° → max step 11.32°; neck 31.64° → max step 15.67°. Bind pose gives exactly identity helper quats, 0 bad quaternions.
- Root-motion spec (audit §7): CDG clip root path 4.53 m across the mat, 7.18 m total incl. height, ending 4.23 m from start. Two one-frame teleports must be snapped, never played: f174→175 jumps 0.687 m, f224→225 jumps 0.947 m (largest real step 0.132 m). Mat height clip-Y 133.32 cm, confirmed against clips.json. Opponent anchor is a fixed point on the mat (0.076, −1.33, 3.029) for all 346 frames.
- Retarget proof: the Coup De Grace 2 clip retargets cleanly onto all 4 rigs — bone lengths exactly rigid (0.0000 m spread over 346 frames, because only 6 of 73 clip tracks carry any translation), hips 0.80–2.76 m above the mat, feet land with soles within ~1 cm of the mat in the landing segment (worst dip ~3 cm under at impact, mostly absorbed by the demo's existing +1 cm lift). Per-rig results are identical because the driven skeletons are identical.

### What is NOT perfected
1. **16-influence skinning — blocked, not done.** Proven from the files: no JOINTS_1/2/3 accessor exists in any rig; every vertex uses JOINTS_0/WEIGHTS_0 only (VEC4, max 4 influences). 26.0% of Finn's verts, 29.4% of Elias's already fill all 4 slots, and every vertex's weights sum to exactly 1.0000 — the converter renormalised after cutting, so the dropped 5th–16th influences left no trace to reconstruct. It cannot be recovered from these GLBs. Correction to the earlier premise: the source .mcd files are NOT only on the VM — they are in this workspace under `bannon-list3-work/mcd-stage/` (Finn 576_Finn_Balor_2019 baseModel + Attire, Big Cass and Enzo Amore baseModel + Attire, Elias baseModel + Attire; 6.3–12 MB each, joint names verified inside). So the blocker is the conversion run itself: the PR #264 converter that emits JOINTS_0–3 must be run on those four .mcd pairs, and its identity/invocation was not in the files in hand — it has to come from PR #264. Exact file list + verification checklist in audit §5.
2. Twist driver and root motion are built/tested but NOT wired into the demo or engine.
3. Hair on Elias/Enzo — no clip in hand contains any hair track, so hair sits frozen in rest shape relative to the head; long hair will not swing and will clip through the body on fast moves. Finn/Cass have no hair joints (hair is 100% head-weighted, fine for short hair). Elias hair 100% undriven; Enzo hair 46.5% undriven.
4. Face — no clip carries face tracks, so jaw/eyes/tongue never move.
5. Elias's 1.05 cm elbow-helper offset.

Full audit: `bannon-models-perfected/rig-audit.md`, `joint_mapping.json`, `twist-driver.mjs`, `rest_fixture_finn.json`.

## 2. Match proof — what renders, what breaks

Demo: `bannon-models-fighting/demo.html` (existing, verified in code — not rebuilt), `clips.json` (135 clips, 27 moves, pairing computed), `shoot.py` (headless Chromium, 1280×720). Renders in `bannon-models-fighting/renders/`, log in `renders/RENDER_LOG.md`. All runs clean, zero page errors, zero failed loads.

### Coup De Grace 2 — PASS, 7/7 frames, video built
- Attacker clip 3F4D42E950B75DE4, 346 frames, motion 54889; paired receiver 44702D8ACFA6B6F9. 72 of 73 tracks mapped, 1 unmapped.
- f60 Finn crouched perched on the top rope, Cass lying mid-ring. f175 just launched, airborne. f190 dive apex, body stretched out high above the ring. f207 curled in a ball mid-air descending. f224 impact, landed feet-first standing on Cass's chest. f250 stepping off him. f345 walking away, Cass still down. Both men in the ring, ring visible throughout.
- One oddity, not a fail: Cass lies with one leg kicked straight up from f60 on — that is in the decoded receiver clip itself (it goes near-static after the opening fall), not a rig break.
- Video: `coup-de-grace-2_finn-vs-cass.mp4`, 173 frames, 1280×720, H.264, 30 fps, 5.77 s (real time for the 346-frame 60 fps clip), 285,722 bytes. ffprobe confirms 173 frames / 5.766667 s; full ffmpeg decode passes; a frame pulled at 3.2 s shows Finn at the dive apex with Cass down. Built from an every-2nd-frame sequence. Note: the 173 source frames no longer exist on disk — a parallel lane overwrote the sequence folder with its own every-4th-frame set — so any re-encode needs a fresh sequence run into a lane-private folder. The video itself is untouched and re-verified.
- Two known 1-frame pops (f174→175, f224→225) are segment cuts in the authored data, played as-is. Invisible in stills; a 1-frame pop in the video. Documented behaviour, not a render bug.

### Chaotic Dragon Suplex — FAIL, 2/6 pass
- Motion 60213, attacker C239B878CC95726E, 561 frames; receiver D2F81396E38A8DE0. 63 of 64 tracks mapped.
- f0 clinch passes. f140/f280/f420/f500/f560 fail — Big Cass's body tears into a long white ribbon stretched across the whole ring, metres long, while Finn stays intact. f500 and f560 are pixel-identical (static end hold plus clamped receiver clip), but the frame is broken regardless.

### Stinger Splash + Butterfly Suplex — FAIL, 3/6 pass
- Motion 55257, attacker E0E6FC6D94613BC7, 410 frames; receiver 2AE93855CB63B874. 63 of 64 tracks mapped.
- f100 and f200 pass (both men grappling cleanly in the corner, human-shaped). f0 unclear — only Finn distinctly visible, Cass hidden behind him. f300/f380/f409 fail with the same torn-ribbon receiver stretched across the ring; f380 and f409 are near-identical end holds.

### Why the receiver tears (traced in the data, not guessed)
Two causes, both in the demo's receiver handling:
1. The demo applies the motion of a helper bone called "vector" to Big Cass's body — but in Cass's model file, that bone is skinned to his entire shorts/legs mesh (3,846 vertices), while in Finn's file it skins nothing, which is why Finn never tears. In the two failing receiver clips that bone jumps over a metre in a single frame.
2. The demo positions the receiver twice at once: it glues him to a marker on Finn every frame AND applies his own clip's root travel on top — but in these clips that root travel is bookkeeping that cancels itself out (it reaches 5 metres alone, but only about 0.2 metres when combined with its partner track), so the body gets thrown metres away from where it should be.
- The Coup De Grace escapes both traps because its receiver barely travels (69 cm) and its "vector" track is exactly zero.
- Fix: skip the "vector" helper track when posing, and position the receiver exactly once — strip his clip's root translation and let the marker on Finn place him, or use the clip's own root motion and don't re-anchor him. Then re-render the two failing moves and eye-check them again. The CDG result is unaffected.

### Other render notes
- Both models render untextured white, like mannequins — that is how the source model files look, not a pose failure, but it is not 2K quality yet; textured models are a separate job.
- The fixed camera leaves the corner grappling small in frame and partly behind the ropes; a per-move camera would help readability.
- Bind pose run: loaded False, 177/175 bones, no errors — reference only, never a move.

## 3. Wiring — resolver, seam, impact frames

Bricks in `bannon-models-perfected/wiring/` (clip-resolver, move-execution-seam, harness, test-headless, WIRING_LOG.md, resolver-data). All four modules node --check clean. Headless test: 72 passed, 0 failed, 1 advisory. Nothing pushed, nothing re-decoded.

- **Resolver:** given a move id from MOVESET_CREATOR_MOVES.json it resolves to decoded clip JSONs by hash, with named refusals and fallback none, never a generic fallback. Checks rig mapping against the 166-joint skeleton name table (a required bone with no track refuses as rig-mapping). Mirrors the moveset creator's finisher rule (slot starts empty, refuses with no-finisher-assigned or needs-decode).
- **27 of 35 moves resolve to a decoded clip; 8 refuse**, all defs-only: Middle Rope Bomaye (stock motion 40960), Military Press GTS (40942), Project Angle (40943), Sacred Silence (40948), Saiba Express (40941), Sandie Driver 3 (40951), Standing Lawn Dart (40947), Switchblade Combo (40962). They shipped no clip files and reuse stock 2K26 clips by ID; no clip was invented for any of them. Of the 27 resolved, 18 have a paired receiver clip and 9 have none (receiver in labelled bind pose, never faked). 17 attackers carry a J_Opponent track; 10 do not (all 64-track and 26-track clips) and degrade to an assumed shared-origin join, flagged. The resolver corrects one trap: Standing Shooting Star's moveset primary is a receiver clip, so it resolves to attacker clip a100 instead.
- **Impact frames (60 fps), method:** FK world positions from the real clip data; segment cuts are 1-frame root jumps over 40 cm (root steepest descent is a cut, not impact); distance is the minimum over attacker feet, hips and chest to receiver hips and chest; contact range is under 20 cm and none of the four reaches it.
  - Coup De Grace 2 (54889): f225 (3.75 s), first foot contact with mat level in the post-cut landing segment (both feet 8.4 cm above mat at f225). FLAGGED, no clear impact frame: no slot-matched receiver exists, the cross-slot receiver's closest approach is 42.6 cm at f241, and the receiver hips-drop signal fires at f27, which is the receiver clip falling from standing, not a reaction.
  - Rope Walk CDG (40944): f225, inherited because its a001 clip decodes sample-identical to the CDG2 attacker clip. FLAGGED: the slot-0 rope-walk segment (200f) is missing and undecoded, and the only slot-matched pairs are rope-walking only (feet never below 136.5 cm above the mat).
  - Standing Shooting Star Kamigoye (55256): f124 (2.07 s), minimum over all attacker-body to receiver-body distances on the true slot-matched pair (foot to receiver hips 31.3 cm). The one clear timing, a sharp V (121 cm at f80, 32 cm at f125, 209 cm at f140), confidence medium; still not verified body contact since it never reaches contact range.
  - Stinger Splash (55257): f218 (3.63 s), chest-to-chest closest approach on the true pair. FLAGGED: the distance sits on a flat 44–51 cm plateau with no dip, the attacker clip has no J_Opponent track so the join is an assumed shared origin, and segment cuts at f209/210/249 sit inside the window, so f218 may belong to the butterfly-suplex segment.
  - The other 23 resolved moves have no measured impact frame; the seam refuses them as damaging moves until measured, and preview play applies no damage.
- **Move-execution seam (ExecuteWiredMove):** resolve clip → check finisher slot → play attacker + paired receiver frame-synced via the J_Opponent anchor → damage exactly once at the clip impact frame → move ends at clip end or a physics settle (never a fixed timer) → one writer per bone through a PoseLedger that blocks procedural aims during the clip and releases at clip end.
- **Pose-ledger test (CDG2 clip data, clip end):** feet 0.103 m (left) and 0.111 m (right), inside the 0.06–0.17 m band — pass. Regression absent (feet nowhere near 0.52–0.70 m, hips nowhere near 1.18 m) — pass. Hips 1.026 m, above the 0.91–0.96 m band — advisory, not a failure: the clip ends standing tall out of the stomp crouch (hips 0.87 m at the landing, 1.026 m at the end) and the landing-segment settled mean is 0.963 m, inside the band; the held pose equals the clip's own end pose exactly. Ledger behaviour: all 1,038 procedural aim attempts during the CDG2 clip blocked with zero writes, all driven bones released at clip end, aims allowed again after release. Damage lands once at the impact frame, move ends at clip end f345, and a physics settle at f300 ends it early instead.

## 4. Decoded-clip base (not re-done here)

135 unique decoded clip JSONs in `bannon-modded-move-packs/decoded/raw/` covering all 137 manifest rows (2 hashes appear twice), 50,203 frames total at 60 fps, tracks 26/64/73, verification 135/135 passed, 0 failed, worst quaternion-norm deviation 3.33e-16. FK passed 27/27 moves. 97 landed 2K26 clips / 169 decoded in the repo; 4,779 clips in the 2K26 bank not yet decoded — out of scope here, not re-decoded. Chop clip 4662 remains the only live animation in a match; the post-release stance blend is unmeasured (chop clip 4662 is not decoded here).

## 5. Still blocked, in plain words

- **Receiver tear fix not yet applied or re-rendered** — skip the "vector" helper track, position the receiver exactly once, then re-render Suplex and Stinger and eye-check again.
- **16-influence skinning** — needs the PR #264 converter run on the four .mcd pairs in `bannon-list3-work/mcd-stage/`; converter identity/invocation has to come from PR #264. Nothing can be recovered from the GLBs alone.
- **Twist driver, root motion, and wiring bricks are built but not wired into the demo or engine** — integration is the next step.
- **Hair and face never move** — no clip in hand carries hair or face tracks.
- **PR #130 / #117 plus Mars's review** — the wiring bricks are the draft for that PR, not merged. Root motion (PR #148, 2K19 J_Hips) is not in these bricks; the seam holds J_Root on the mat.
- **2K26 bank decode incomplete** (4,779 clips not decoded), so moves outside the 27 mod-pack moves still refuse as no-decoded-clip.
- **Paired-receiver verification is open** — the longest-to-longest pairing is not game-verified, Stinger lacks a J_Opponent track, Rope Walk's rope-walk segment is missing.
- **Side-by-side viewer (PR #147) and 150 baked clips (PR #352)** are separate open work.
- **Models render untextured white** — textured models are a separate job.
- **Nothing here is in the repo or the playable build yet** — landing still waits on the GitHub token storage; everything above is workspace-ready to land.
