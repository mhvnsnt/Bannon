# Bannon — in-game model audit: defects, causes, fixes

Date: 2026-11-23. Owner's question: why are my models so broken when I play the game?
Scope: the models AS THEY APPEAR AND MOVE IN THE GAME — not in a render viewer.
Target: the live build, http://132.145.194.139/bannon/BANNON_v150.html,
5,614,597 B, Last-Modified 2026-11-22 16:49:46 GMT (page title "BANNON v151").
Match audited: BANNON vs VIPER, arena FIRE PIT (default).

Sources (read, not re-derived):
- Visual: `~/workspace/bannon-in-game-audit/visual-defects.md` + 18 frames and probe
  logs in `~/workspace/bannon-in-game-audit/frames/` (headless Chromium 159,
  SwiftShader; driven through the game's real entry points `startFight()`,
  `playerAttack()`, Tab/ZONE; live bytes served through a local reverse proxy).
- Causes: `~/workspace/bannon-in-game-audit/causes.md` (live build downloaded
  and diffed against the workspace engine copy; live clip files fetched;
  referee GLBs inspected byte by byte).
- Standing orders applied: 2K26 first, owner's mechanics on top; do it the way
  2K does it, straight from their code and files — never an amateur
  re-invention; where the evidence runs out, say so. (Owner, 2026-11-23.)
- Note on names: "Triple 3D models" in the owner's speech is Tripo models
  (speech-to-text garble, confirmed 2026-11-23). Attire order (owner): Tripo
  FIRST (default/first attire), then 2K26 and 2K mod models, then
  lesser-quality stuff last. Tripo models are NOT replaced — they are improved.

## The answer in one paragraph

The models look broken in-game because there is no animation in the game at
all. The live build contains zero animation clips and no animation mixer on
either fighter (`ANIM_LIB` length 0, `mixer: 'no'` — measured, D15). Every
pose the player sees is procedural code — a hand-written guard pose, procedural
stride math, a damped aim retarget — so bodies freeze, float, and bend double
instead of moving like wrestlers. The match logic runs on without the bodies:
it calls pins and declares winners over frames in which nobody was ever seen
down. On top of that, the retarget that is supposed to drive 2K26 skeletons
is an aim-only partial map (19 of 177 bones, pelvis never driven), the baked
clips' bone tracks resolve to nothing on 2K bodies, finished clips freeze at
their last frame, root motion is computed and then thrown away, and the
referee's texture defect is baked into the GLB data itself. And the anim-live
wire that would fix the animation layer has a second gap the headless tests
never saw: in a real page load against the live server it registers 0 of 27
moves, because every clip file it fetches 404s on the server. Landing the
engine alone will not put the moves in the game — the clip files have to ride
with it.

---

## Defect list (what the player sees) with cause (why) and fix (what changes)

Severity: BREAKS PLAY = the player cannot fight / the match does not work.
LOOKS WRONG = visible and wrong, match still functions. MINOR = noticeable, small.

### D1 — Fighters freeze in standing poses while the match logic moves on
- Severity: BREAKS PLAY. Frames: `live_07_grapple_start.png`,
  `live_08_grapple_hold.png`, `live_09_grapple_hold2.png`,
  `live_11_after_deliver.png`.
- Seen: after the grab, state reads BANNON `pinnedDown` and VIPER `pinCover`
  at the same spot — but for 10+ minutes both men stand upright ~2 m apart,
  not touching, arms at their sides. The ZONE chip offers "IRISH WHIP / TOSS"
  (the game knows a hold is on) while the bodies show no hold.
- Cause: C1 + C2 + C4. No clip ever plays (C1: idle/walk clip player gated
  behind `useAnimBridge`, off by default; C2: `toBannonClip()` stub returns
  `retarget-pending` for every 2K26 clip); and any mixer clip that does play
  freezes at its last frame because nothing stops it (C4). The bodies are
  procedural poses driven by state flags, not by animation.
- Fix: F1 + F2 + F4 (below). Proof: headless frames of the same grab showing
  a visible hold, then the live-match CDG2 proof (see "Proof bar").

### D2 — No strike is ever seen landing; a jab from range does nothing
- Severity: BREAKS PLAY. Frames: `live_05_chop_early.png`,
  `live_06_chop_late.png`.
- Seen: `playerAttack('jab')` at 3.55 m produced no strike pose in either
  frame; probe 4 minutes later still reads BANNON `idle`, `clip:null`. At
  close range both fighters entered state `attack`, but no strike pose was
  caught — the exchange resolved between screenshots into a knockdown and a
  pin. The chop — the one clip the live build is supposed to have — was never
  seen as a strike.
- Cause: C1 + C4 + C5. The chop does not play a chop clip at all: `KNIFE-EDGE
  CHOP` maps to `COMBO_PUNCH` in `combat_clip_map.json` (score 7, weak match)
  and `CHOPPING ELBOW` to `ILLEGAL_ELBOW_PUNCH`. The strike path drives the
  procedural pose with a clip that only owns ~82–88% of its frames
  (`clipFadeWeight` zeroes the clip at its first/last 12–18%) and whose bone
  tracks are dead on 2K bodies (C5).
- Fix: F1 + F2 + F5. The strike must play its real 2K26 clip (correct
  move→clip mapping, not a score-7 substitute). Proof: headless frame of a
  chop landing with contact pose, then live-match strike proof.

### D3 — The hold the owner gets stuck in has no visible hold
- Severity: BREAKS PLAY. Frames: `live_08_grapple_hold.png`,
  `live_09_grapple_hold2.png`.
- Seen: the exact stuck state the owner reported — game in a hold, ZONE
  offers Irish Whip / Toss, nobody holding anybody, no lift, no carry, no
  spine-buster shape. The forklift carry never appeared in any session.
- Cause: C1 + C2 + C6. No grapple clip exists in the live path (C2 stub), the
  grapple state machine has no delivery clip to play, and root motion is
  dropped so a carry could not travel even if it played (C6). The owner's
  forklift-stick carry mechanic itself was not observed in these sessions —
  it is a separate mechanic the playability lane owns; this audit only
  confirms the hold has no visible body.
- Fix: F1 + F2 + F6. Proof: headless frames of grapple start → lift → hold,
  then live-match spine-buster delivery proof with the forklift carry intact.

### D4 — Deliver (ZONE / Tab) changes nothing, on screen or in state
- Severity: BREAKS PLAY. Frames: `live_10_deliver_attempt.png`,
  `live_11_after_deliver.png`.
- Seen: after Tab, frame and probe unchanged — still `pinnedDown`/`pinCover`,
  same positions, ZONE still "IRISH WHIP / TOSS".
- Cause: owned by the playability lane (move-execution seam never called by
  the engine — see RECORD.md in `bannon-animations-live/`). This audit
  confirms the visual side only: there is no delivery clip to show because
  no delivery exists in the live build.
- Fix: F2 (anim-live seam + registerAll at match load). Proof: live-match
  delivery of a grapple move, attacker and receiver both visibly moving.

### D5 — VIPER's walk bends him double, head down at his knees
- Severity: LOOKS WRONG. Frames: `live_02_idle.png` (run 2),
  crop `crop_viper_hunch.png`.
- Seen: while state is `walk`, VIPER is bent ~90° at the waist, head down by
  his knees, arms hanging toward the mat. He stands upright between steps,
  so this is the walk cycle's lean, not a permanent hunch — but the lean is
  far too deep, and it is the pose the player sees most often because the
  walk is so slow (0.6 m in ~4 minutes of wall time).
- Cause: C1 + C3. There is no walk clip (C1: none in `core.json`, none wired);
  the walk is procedural stride math driving a 28-joint rig, and the GLB is
  driven by the damped aim retarget (C3: 0.4/0.3 slerp per frame, spine rows
  skipping a segment each, pelvis never driven). The lean is the aim retarget
  lagging the procedural pose.
- Fix: F1 (real walk cycle) + F3 (spine rows, pelvis drive). Proof: headless
  frames of a full walk cycle, upright, then live-match walking.

### D6 — Feet float above the mat, at unequal heights
- Severity: LOOKS WRONG. Evidence: `live_deep3.json` `f1.feet` (VIPER idle).
- Seen (measured, not guessed): VIPER standing idle — right foot 0.209 m,
  right toe 0.097 m, left foot 0.301 m, left toe 0.194 m. Lowest toe ~10 cm
  above the mat, left foot ~30 cm up, one foot visibly higher than the other,
  neither touching the canvas. This is the "marionette" float the owner
  described. Corroborated by the sibling browser playtest.
- Cause: C6. Model Y follows the pelvis only during clip-driving (120 ms),
  ragdoll, grabbed, down, getup, falling; otherwise Y = `yBase +
  TUNE.modelYOffset` plus the 2K foot-plant block, which shifts the WHOLE
  container so the lowest foot joint sits at floor + sole (0.10) — moving the
  entire body up/down instead of bending the legs. The crouched procedural
  stance (`STANCE_DROP` 0.085) with straight aim-retargeted legs gets its
  height corrected by sliding the whole model.
- Fix: F6 (apply root motion + foot-plant compensation that bends legs, not
  slides the container) + F3 (drive the pelvis so the legs can bend). Proof:
  probe numbers — both feet within ~2 cm of the mat at idle, equal heights.

### D7 — During the entrance, a wrestler lies flat while his state says "walk"
- Severity: LOOKS WRONG. Seen once, run B; frame overwritten by run C's
  same-named capture — no file survives. Re-capture did NOT reproduce it.
- Seen: VIPER "NOW ENTERING" on the tron, a wrestler lying flat on his front
  in the middle of the ring, limbs splayed, while the probe reads VIPER at
  (1.71, 0), state `walk`.
- Cause: C1 + C3 (same as D5 — the entrance/walk procedural posing puts the
  body in positions no wrestler would be in). Reported as observed once, not
  a stable state.
- Fix: F1 + F3. Proof: repeated entrance captures (3 runs) with no prone pose.

### D8 — Referee's shirt is striped on the back, plain beige with a dark chest panel on the front
- Severity: LOOKS WRONG. Evidence: crops `crop_viper_hunch.png` (back),
  `crop_trio.png` (front, in `live_r3_04_closeup_bannon.png`).
- Seen: from behind, clear black-and-white vertically striped shirt, black
  pants, bald pale head. From the front, plain beige/tan long-sleeve shirt
  with a black chest panel and no stripes — wide torso, short arms, small
  head, blocky rather than human-proportioned.
- NOT confirmed in-game: the render finding of "one leg brown vs one
  striped" and a "grey chest patch" — at match-camera distance both legs
  read black and the chest panel reads black, not grey. The front/back
  mismatch IS confirmed in-game; the brown leg is unverified in-game.
- Cause: C9 — the defect is in the GLB data, not the engine. `ref_f10_web`
  vs `ref_f10_main` are the identical mesh (10 meshes, 16,169 tris, 188
  nodes, 177 joints); main has 1 white untextured material shared by all
  meshes. The web copy's UVs map one leg onto the brown skin block of the
  `body_color` atlas and the chest-front onto fully transparent texels,
  which the MASK + alphaCutoff 0.5 discards in any spec-compliant renderer.
  Same UV layout on the sibling referee — systematic across the 2K26 referee
  GLBs. The engine loads materials verbatim (GLTFLoader + DoubleSide only).
- Fix: F9 — fix the DATA: re-map leg/chest UVs onto the stripe region of
  `body_color` (or re-bake the atlas) and re-land the main copy with its 10
  materials + 4 textures. No engine change repairs this. Note: the
  workspace hand-patched referee fix was REJECTED by the owner 2026-11-23
  (guessed pixels/UVs, "not how they are supposed to be textured from the
  files"). The correct route is re-deriving textures + UVs from the real
  source files — the texture-fix lane owns that; this audit only reports
  what the live game shows.

### D9 — Match camera too far away; entrance camera sits inside the crowd
- Severity: BREAKS PLAY (can't see the fight) / LOOKS WRONG. Evidence:
  deep probe camera pos `[0.19, 1.64, 9.16]`; all frames.
- Seen: match camera ~9 m back, 1.64 m high — wrestlers are small figures in
  the middle distance; the player cannot see limbs, faces, or whether a hold
  is on. Entrance camera sits inside/behind the crowd; giant out-of-focus
  crowd heads fill the bottom half of the screen, hiding the ring.
- Cause: engine camera defaults (not a model defect — included because it is
  what stops the player seeing whether the models are fixed). The engine's
  camera loop overrides any `camera.position.set` before a screenshot, so no
  in-game close-up was possible in this audit.
- Fix: F10 — bring the match camera to a 2K26-style distance/framing and fix
  the entrance camera so it does not sit inside the crowd. (How 2K26 frames
  a match must come from the 2K26 code/files — not yet measured; see open
  checks.) Proof: headless frames at the new camera showing full bodies
  with visible limbs.

### D10 — Crowd is flat, untextured paper-doll cutouts
- Severity: LOOKS WRONG. Frames: 02/03/04/09.
- Seen: hundreds of flat solid-colour figures (cyan, yellow, pink, green)
  with white rectangular signs, standing in rows like cardboard; in the
  upper stands, tiny figures float scattered on blackness, some tilted in
  mid-air.
- Cause: arena/crowd scope, not a fighter-model defect. The fans
  implementation plan (`~/workspace/bannon-fans-implementation-plan.md`,
  owner approved all 5 steps) owns this. Listed here because it is what the
  player sees every second of the match.
- Fix: fans plan (existing record). Not in this audit's fix list.

### D11 — Bloom blows the whole ring out to white-yellow glare in some angles
- Severity: LOOKS WRONG. Frames: `live_r3_02_jab_close.png`,
  `live_entrance_02.png`.
- Seen: the ring becomes white-yellow glare, both wrestlers reduced to
  silhouettes. The UnrealBloom pass blows out under the arena lights at this
  camera angle. Reproduces (entrance re-capture shows the same blow-out,
  ropes glowing white-yellow).
- Cause: post-processing tuning (not a model defect). Fix: F10 — retune or
  gate the bloom pass so the ring does not blow out; verify against the same
  two angles. Proof: re-capture of both frames without blow-out.

### D12 — A crumpled off-white mass hangs over the ring; nothing identifies it
- Severity: LOOKS WRONG. Evidence: `live_04_walk_end.png` + crop `crop_tron.png`.
- Seen: large off-white/beige crumpled, torn-paper-like shape in the upper
  arena next to a grey diagonal beam, with a small white ring/loop nearby
  and scattered tiny yellow squares on dark background. Reads as
  broken/untextured geometry, not as any arena object. The auditor could not
  identify what it is supposed to be and did not guess.
- Cause: unknown — arena geometry, not a fighter-model defect. Fix: identify
  the object from the arena files, then texture or remove it. Open check;
  not assigned a fix number here.

### D13 — Match clock never starts: "ROUND 1 0:0 ∞" in every frame
- Severity: BREAKS PLAY. Evidence: all frames, 20+ minutes of wall time;
  health bars stay full. Corroborated by the sibling playtest.
- Seen: timer reads `ROUND 1 0:0 ∞` from the bell to the end of the session,
  even when the logic completes a pin and VIPER wins while the clock still
  says 0:0.
- Cause: match-clock wiring (not a model defect). The playability lane owns
  match-state wiring; listed here because the player has no sense the match
  is running. Fix: wire the clock to match time. Proof: frames showing the
  clock advancing.

### D14 — A pin completes and the match ends while the bodies show nothing
- Severity: BREAKS PLAY. Frames: `live_r3_03_jab_close2.png` (pin meter),
  `live_r3_05_closeup_ref.png` ("VIPER WINS").
- Seen: after the close-range jab exchange, a "BANK PIN" meter pops up, then
  the "VIPER WINS / REMATCH / MAIN MENU" screen — VIPER pinned BANNON and
  won. But no pin was ever visible: no one seen lying down being covered, no
  3-count seen, the winner declared over a frame of both men standing.
- Cause: C1 + C2 + C4 (same root as D1 — logic without bodies).
- Fix: F1 + F2 + F4. Proof: headless frames of a visible pin (down body +
  cover + 3-count), then live-match pin proof.

### D15 — ROOT CAUSE (measured): no animation clips in the live build at all
- Severity: BREAKS PLAY (root cause of D1, D2, D5, D6, D14).
- Evidence: `live_deep3.json` — `animLibLen: 0`, `animLibKeys: []`, both
  fighters `mixer: 'no'`.
- Seen: everything above follows from this. Not the chop, not a walk, not a
  grapple — no clip to play. Every pose is procedural (LOCO / ragdoll /
  pose systems), which is why bodies freeze, float, and bend double.
- Cause: C2 (retarget stub) + the deployment gap in D15b below.
- Fix: F1 + F2. Owner's rule: the fix is the real 2K26 animation as the
  base layer — nothing here should be faked with more procedural posing.

### D15b — The anim-live wire registers 0/27 in a real page load (deployment gap)
- Severity: BREAKS PLAY (blocks the fix for D15).
- Evidence: `frames/animlive_probe.log`, `animlive_poll.log`,
  `animlive_final.log`.
- Seen: `BANNON_v150.animlive.html` loaded headless against the live server.
  The shim DID surface (t=119 s, `ready: complete`), but `ANIM_LIB` stayed
  length 0 and no `clips-manifest.json` fetch ever appeared. `status()`
  reports `movesRegistered: 0, clipsBuilt: 0, startAttackPatched: false`;
  `registerAll()` attempted 27 and registered **0** — every move refused
  with `fetch-failed`; `fire('coup-de-grace-2')` refused, "clip build failed
  for 3F4D42E950B75DE4". The clips brick fetches
  `assets/moves/2k26/clips-animit/<HASH>.json` from the live VM and every one
  404s (e.g. `DBA6611925638E5A.json`, `44702D8ACFA6B6F9.json` — the CDG2
  receiver). The manifest itself exists on the VM (200, 35,662 B) but
  `move-clip-linkage.json` 404s there.
- Cause: two gaps the headless chain test never saw (it stubbed fetch from
  the workspace): (1) `registerAll()` is never called automatically — it must
  be called at match load, and nothing in the page calls it; (2) the decoded
  clip files are not on the server. The anim-live engine is in any case not
  live, so it is not what the player sees today — but landing the engine
  alone will not put the moves in the game; the clip files have to ride with
  it.
- Fix: F2 — the anim-live kit must include the clip payload (234 clip JSONs
  + manifest + linkage) deployed to the server paths the brick fetches, AND
  `registerAll()` called at match load. Proof: real page load against the
  live server showing `movesRegistered: 27`, then the CDG2 live-match proof.

### D16 — BANNON reads as one flat, single-texture figure
- Severity: LOOKS WRONG. Evidence: `live_deep3.json` `f0`/`f1`,
  `live_r3_04_closeup_bannon.png` (crop `crop_trio.png`).
- Seen: at match distance BANNON is a flat orange/red patterned shape with
  almost no surface detail — torso long, legs short, feet hidden behind the
  ropes, head small and dark. Measured: his whole model is 1 mesh, 17,998
  tris, ONE material (`tripo_material_386f14fb-…`, white, one baked map) on
  a 58-bone Mixamo rig applied at load. VIPER is the same construction
  (1 mesh, 17,998 tris, one `tripo_mat_…` material, 58 bones).
- Cause: these are Tripo models — one baked atlas is how they arrive. The
  flat read is the in-game consequence of the single baked map, compounded
  by the 9 m camera (D9). Per the owner's attire order, Tripo stays the
  FIRST attire — this is not a reason to replace the model; it is a reason
  to give it the 2K26 treatment (separate body/hair/eye texture sets, proper
  rigging) without changing its identity. The Triple 3D models lane owns the
  build-quality plan; this audit records the in-game consequence.
- Fix: F8 — 2K26-style texture/rig treatment for Tripo models (lane-owned),
  + F10 (camera) so the detail can be seen at all. Proof: headless frames
  at match distance showing surface detail on BANNON and VIPER.

### D17 — Unprompted UI pops up mid-match and covers the fight buttons
- Severity: LOOKS WRONG. Frames: `live_r3_02_jab_close.png`
  ("CREATE-A-SHOW" panel over the buttons),
  `live_r3_05_closeup_ref.png` ("LIVE PREVIEW — EDITS SHOW ABOVE" chip).
- Seen: a "CREATE-A-SHOW" panel slides up over the fight buttons during the
  match; a "LIVE PREVIEW" chip sits at the top of the win screen. Neither
  was asked for by any input in these sessions; the trigger is unknown.
- Cause: unknown (reported as observed, not diagnosed). Fix: find the trigger
  and stop creator UI firing inside a match. Proof: a full match with no
  creator UI appearing. Open check.

### D18 — Minor: rope colour inconsistent between camera angles
- Severity: MINOR. Frames: `live_02_idle.png` / `live_03_walk_mid.png`
  (cream/yellow ropes) vs `live_04_walk_end.png` /
  `live_07_grapple_start.png` (red ropes).
- Seen: the same ring's ropes read cream in one shot and red in the next.
  May be two rope sets or lighting; from the player's seat it reads as
  inconsistency.
- Cause: unknown (arena data or lighting). Fix: pick one rope set / fix the
  lighting so the ropes read the same from every angle. Proof: frames from
  both angles showing the same rope colour.

### What the player does NOT see (checked, not found)
- No clipping of bodies through each other or the ring was visible at
  match-camera distance. Not claimed either way.
- No T-pose was seen. The failure mode is frozen standing poses and a deep
  walk lean, not a T-pose.
- No grey/untextured fighter bodies. Both fighters are fully textured
  (single baked map each). Grey shows up only in the arena/crowd, not on
  the wrestlers.

### What could NOT be captured, and why
1. A visible strike pose (the chop). Long-range jab fired nothing;
   close-range jab's `attack` states resolved between screenshots (each
   screenshot costs 40–170 s in SwiftShader; a jab is ~1 game-second).
2. A spine-buster / forklift hold. The grab produced pin states, not a lift
   or a carry, in both runs. The hold was captured only as its absence (D3).
3. A referee close-up. The engine's camera loop overrides any
   `camera.position.set`; no scene object is named for the referee, so its
   materials could not be isolated numerically. The brown leg is therefore
   unverified in-game (D8).
4. Real-time motion. Headless SwiftShader runs the game at ~0.02 fps of wall
   time. How the poses interpolate in continuous motion cannot be judged
   from stills; the sibling phone playtest (real device, <1 FPS) is the
   better witness for motion and agrees on the frozen poses.
5. The anim-live engine in-game (see D15b).

---

## Causes (engine code + model data) — the full list

Line numbers are from the workspace engine copy
`~/workspace/bannon-animations-live/BANNON_v150.animlive.html` (6,447,335 B =
base engine + 8 spliced bricks); base-engine lines are the same in live
(spot-checked: `playAnimClip` 34959, `hookFbx` 39839 identical). Live build
fetched 2026-11-23 13:05 EST, 5,614,597 B.

Joint-count map (settles the "18 joints" confusion): 2K26 skeleton 166 joints
in clip space / 177 in the referee GLB skin. Bannon retarget set 18 joints
(pelvis, spineLow, spineMid, chest, neck, head, shL/R, elL/R, haL/R, hipL/R,
knL/R, ftL/R). Bannon procedural rig 28 joints (`JOINTS`, line 3895) — the 18
above plus clavL/R, scapL/R, faTwL/R, wrL/R, ankL/R. Fighter ~1.78 m tall
(pelvis 0.90, head 1.67).

### C1 — No idle / walk / run clip is ever played; stance is a procedural guard pose
Location: `Fighter.prototype.updateProcedural` (default branch calls
`poseGuard`, ~line 5395); `poseGuard` (line 5675); state→clip bridge (lines
35003–35035); `window.ANIM_LIB` (line 34854); boot clip load
`__coreClipsReady` (~line 36220); live `assets/moves/clips/core.json` and
`assets/moves/combat_clip_map.json`.
At idle/walk the engine never plays a clip. The only idle/walk/run clip player
is the Brick-53 setState bridge (`idle→IDLE`, `walk→WALK`, `run→RUN`, looped),
gated on `fighter.useAnimBridge`, which is set only by the Brick-53 UI toggle
button (line 35192) — nothing sets it at boot, in a match, or on spawn.
Default: off, forever, in the live build. The clips exist but are unwired:
live `core.json` contains 14 baked clips including `IDLE` (dur 4 s, 24 keys,
19 pose joints, 52 Mixamo bone tracks) — but `IDLE` is mapped to NO move in
`combat_clip_map.json` (130 moves), and `studioApplyClipPose` is only called
from attack / grapple / deliver / studio paths, never from idle/walk. There is
NO WALK or RUN clip in `core.json` at all. Off-engine candidates: VPW2 batch
(6,291 clips) has a `"<Running loop>"` and walk *taunts* but no idle clip and
no plain walk-cycle clip by name; no VPW2 clip is referenced by the engine.
2K26 MotionArea walk candidate `0x1F79` NOT verified (open check).

### C2 — `toBannonClip()` is still a stub: 2K26 clips cannot retarget into the game
Location: clips brick v1.1.0, lines 82385–82387 and 82547–82551; fix brick
`BANNON_TOBANNONCLIP_FIX` (`toBannonClipFixed`, ~93522–93763); shim patch
`patchToBannonClip` (`_frag_BANNON_ANIM_LIVE.js`, ~94415 in animlive file).
`toBannonClip()` returns `{ok:false, reason:'retarget-pending'}` for every
clip. The clips brick loads, validates and names clips only; it never touches
a match. A proven FK retarget exists in the workspace (`toBannonClipFixed`:
rest pose from `skeleton_ref_26.json`, Euler ZYX, `D = diag(1,-1,-1)`
conjugation, root-relative 18-joint pose + separate `rootMotion`, verified to
<0.01 m against the demo's bone probes) — but only in the workspace animlive
copy, not live, and it needs `skeleton_ref_26.json` + joint-hashes deployed;
the shim's `patchToBannonClip` fails closed without them.

### C3 — Skeleton mismatch: the retarget is an aim-only partial map; the pelvis is never driven
Location: `_bindFighterGltf` bone binding, `BONE_MAP_EXACT` (17995–18014),
`BONE_MAP` (18016+), `updateFighterModel` aim loop (~18880–18960),
`_clampQ` / `LIM_LIMB` / `LIM_SPINE` (~18900).
A 2K26 GLB carries 177 joints; the aim retarget maps 19 bone segments. The
other ~158 joints (fingers, toes, face, twist bones, helpers) are never
written and sit in bind pose. `J_Hips` has NO entry in either map — the
pelvis bone is never rotated; only the model container's position follows the
procedural pelvis. The retarget is not a rotation copy: for each mapped bone
it points `localFwd` at the direction between two procedural joint positions,
then slerps only 0.4 (limbs) / 0.3 (spine) per frame toward that aim, clamped
to 170° (limbs) / 88° (spine) from rest. For 2K models `localFwd` is forced
to `+X` for every mapped bone. Spine rows skip a segment each:
`J_Spine1 → pelvis→spineMid` (skips `spineLow`),
`J_Spine2 → spineLow→chest` (skips `spineMid`), while `J_Chest` also targets
`chest`. The procedural body and the GLB body are two different objects: the
fighter IS a procedural segment mesh (`buildMesh`, line 4125); the GLB is an
optional display model driven once per frame. If no GLB is bound, the player
sees the procedural tube body — the "marionette puppet" look is the
procedural body itself, not a broken GLB.

### C4 — Mixer clips freeze at their final frame; imported FBX tracks bind to nothing on 2K GLBs
Location: `Fighter.prototype.playAnimClip` (34959–34993); `_b53_initMixer` /
update wrapper (34949–35001); `importFBX` / `importGLTF` track rename
(34889, 34929); `hookFbx` (39839–39841); auto-rig bone naming (18636).
`playAnimClip` plays with `LoopOnce` + `clampWhenFinished = true`, and
NOTHING ever stops or fades the action out when the state returns to idle —
the only fade-out is when a different clip plays, which requires
`useAnimBridge` (off by default, C1) or another FBX move. The update wrapper
runs the mixer AFTER the procedural update, so the mixer overwrites the
procedural retarget for every bone the clip mentions, every frame, forever;
bones the clip does not mention keep the guard pose. Result: a body half
frozen in the clip's last frame and half in guard. `importFBX` / `importGLTF`
rename every track to `rig_<bannon-joint>` — those names match NO bone in a
skinned 2K GLB (bones are `J_*`); they only match auto-rigged models. On a
2K model an imported FBX clip binds to zero bones (three r128
`PropertyBinding` silently drops unresolvable tracks). `hookFbx` fires
`playAnimClip` for moves with `source:'FBX'` + `animKey` — but at boot
`ANIM_LIB` is empty, so in the live build there is no FBX move to fire it.

### C5 — Studio clips: only named joints/bones move; Mixamo bone tracks are dead on 2K GLBs; authority lasts 120 ms
Location: `studioApplyClipPose` (~21245); `samplePose` (20946),
`sampleBones` (20959), `clipFadeWeight` (21135); clip block in
`updateFighterModel` (~19000–19060); `__boneOf` / `__buildBoneNorm` /
`_XCONV` (17940–17985); `poseAttack` clip call (~6338–6350).
`samplePose` returns positions only for joints present in the clip's pose
dict — a clip naming 19 joints leaves 9 of 28 in guard pose by design. The
direct-bone layer is dead on 2K skeletons: every baked clip in `core.json`
carries its 52 bone tracks under Mixamo names (`mixamorigLeftArm`, …);
`__boneOf` normalises both sides but a 2K GLB has no Mixamo-named bone
(`mixamorigLeftArm` → `leftarm`, while `J_Shoulder_L` → `shoulderl`) and no
alias connects them. All 52 bone tracks per key resolve to nothing and are
silently dropped; only the 19-joint pose layer reaches the body, through the
damped aim retarget (C3). Authority is time-boxed: `studioApplyClipPose`
stamps `_clipDriveAt`, and `poseGuard` resumes overwriting the joints within
120 ms of the last drive. `clipFadeWeight` is 0 at phase 0 and phase 1 (ease
in 12%, out 18%), so the first and last ~12–18% of every strike is mostly
procedural guard, not the capture.

### C6 — Root motion is dropped everywhere; no clip moves the fighter
Location: `Fighter.prototype.update` translation (5082, 5098); attack lunge
(6555); `ADVANCE` follow (6621); `updateFighterModel` positioning (~18817);
shim `buildThreeClip`; `toBannonClipFixed` rootMotion (~93700+).
NO code path writes `this.x` / `this.z` from a clip. Translation comes only
from knockback velocity, AI `move2D`, the attack lunge, and the `ADVANCE`
follow. A travelling clip plays in place while its feet cycle: feet slide.
Studio clips move `J.pelvis` targets (local, spring-damped, clamped); the
model container follows `worldJoint('pelvis')` X/Z, but the logical fighter
position never moves, so travel is absorbed by the legs. The anim-live shim
explicitly skips `J_Root` position tracks — and then never moves the group:
`rootMotion` computed by `toBannonClipFixed` is never consumed by the shim's
raw-track path. `vectorMode: 'root'` vs `'hips'` is therefore moot in the
shipped code: neither is applied. (A lying receiver's height rides on the
clip's `J_Hips` position track, which IS included, while the group stays at
spawn — so 'hips' looks better for a receiver precisely because root travel
is missing.) Floating/sinking is a patchwork: model Y follows the pelvis only
during clip-driving (120 ms), ragdoll, grabbed, down, getup, falling;
otherwise Y = `yBase + TUNE.modelYOffset` plus the 2K foot-plant block, which
shifts the whole container so the lowest foot joint sits at floor + sole
(0.10) — sliding the whole body instead of bending the legs.

### C7 — Calm-state native-pose hold leaves non-2K skinned GLBs in bind pose
Location: `updateFighterModel`, `_nativePose` computation (~18840–18860).
In a calm state (not attack/grab/hurt/ragdoll/down/getup/dive/falling, not
locomoting, not clip-driving) a skinned GLB is NOT retargeted at all — the
model keeps its authored bind pose, only position/facing follow. The 2K
exclusion exists because a 2K bind is a T/A-pose — but the same is true of
every other skinned GLB (Tripo, MDickie, owner Tripo models): calm = bind
pose, arms out, no guard, no breathing. Only the foot-grounding snap runs.

### C8 — Yaw: the +π correction for canon models is commented but never applied
Location: `updateFighterModel`, lines 18830–18833.
The comment says the canon batch authors its neutral FRONT on −X, so mapping
`f.facing` onto the model needs +π — but `yawOffset` is never assigned
anywhere in the engine (one use site, zero assignments). The code adds 0. For
any model authored front-on −X, the mesh faces 180° away from the fighter's
logical facing: the model shows its back to the opponent (and to the hard
camera for P1).

### C9 — Referee texture defect is in the GLB data, not the engine
Location (data): `ref_f10_web.glb`, `ref_f10_main.glb`, `ref_2_20_web.glb`
(`~/workspace/bannon-424-merge-prep/referee-check/`); engine:
`_bindFighterGltf` material handling (~18540, `GLB_DOUBLE_SIDE`).
Measured: web vs main are the identical mesh; main has 1 white untextured
material shared by all 10 meshes. The web copy is also wrong in the data:
one leg's UVs land in the atlas's brown skin block, the other leg's in the
stripe block; chest-front UVs sample median RGBA (0,0,0,0) — fully
transparent — and MASK + cutoff 0.5 discards those fragments in any
spec-compliant renderer. Same UV layout in `ref_2_20_web` — systematic
across the 2K26 referee GLBs. The engine loads materials verbatim; its only
material change is forcing DoubleSide (default on), which additionally lets
discarded MASK fragments reveal interior backfaces.

### C10 — Two axis conventions for clips; facing is unverified in both
Location: shim `convertQ`/`convertT` vs `toBannonClipFixed` axis chain
(~93540–93660).
The shim conjugates clip quaternions with QD = 180° about X and positions by
`(x,−y,−z)/100`. The FK fix converts skeleton→three.js the same way, then
three.js→Bannon by `[three.z, three.y, −three.x]` (−90° about Y). Two
different facing conventions for the same source data, and the fix's own stats
flag it: "FACING unverified pending an engine render check". If a clip plays
facing the wrong way (attacker facing away from the receiver, receiver rotated
90°/180°), this is the cause, and no in-engine render has settled which
convention is right.

### Leads killed (FALSE, with evidence)
- "Stance is frame 0 of the chop clip": FALSE. Idle plays no clip (C1); the
  chop plays `COMBO_PUNCH` (score 7), not a chop clip.
- "Engine material loading causes the referee defect": FALSE. GLTFLoader
  verbatim + DoubleSide only (C9). The defect is UV/atlas data, plus a
  texture-stripped main-branch copy.
- "Scale / proportions": no evidence. Fit-scale is guarded (skeleton bone
  span ×1.18, cross-checked against the mesh box, mesh wins on >35%
  disagreement, scale clamped [0.005, 200]). Limb-bending defects trace to
  C3 and C5, not scale.
- "18 joints" as the engine rig: misleading, not a cause. 18 is the retarget
  set; the engine rig is 28; the 2K26 skeleton is 166/177.

---

## Fix list (ordered — base layer first, owner's rule)

How 2K26 does each of these must come from 2K26's actual code and files
(owner's standing order). Where a fix below is inferred from the Bannon
engine rather than measured from 2K26's code, it is marked [INFERRED].
Fixes land through the merge job's engine rebuild where stated; data fixes
land as their own follow-up.

### F1 — Play real locomotion clips: IDLE looped at idle, a walk cycle at walk, a run cycle at run
- Fixes: D1, D2, D5, D6, D7, D14, D15. Causes: C1.
- What changes: turn `useAnimBridge` ON by default for match fighters (or
  route idle/walk/run through the studio path); play the baked `IDLE` clip
  from live `core.json` looped at idle; obtain a real walk cycle and run cycle
  — first from the 2K26 MotionArea banks (verify candidate `0x1F79`; if it is
  not a walk cycle, find the real one in the banks, do not substitute a
  taunt), fallback VPW2 `"<Running loop>"` for run only. No new procedural
  posing: the clips ARE the fix.
- Bucket: anim-live kit (Bucket C) — the setState bridge default-on + the
  locomotion clip payload ride with the kit; the merge job's engine rebuild
  applies them. If Bucket C is frozen by the time this is authored, it goes
  in the first follow-up bucket after #424.
- Proof: headless frames of a full idle loop (breathing, no frozen pose),
  a full walk cycle (upright, feet planting, no 90° lean), and a run cycle;
  probe numbers showing both feet within ~2 cm of the mat at idle. Then
  live-match walking on the phone build.

### F2 — Land the retarget + the clip files + auto-register at match load (the D15/D15b fix)
- Fixes: D1, D2, D3, D4, D14, D15, D15b. Causes: C2.
- What changes: (a) land `toBannonClipFixed` (FK retarget) +
  `skeleton_ref_26.json` + joint hashes on the live path so `toBannonClip()`
  returns a playable clip; (b) deploy the clip payload to the server paths
  the brick fetches — the 234 clip JSONs under
  `assets/moves/2k26/clips-animit/<HASH>.json`, the merged manifest
  (`clips-manifest-merged.json`, 234 rows, sha256 `221cfd66…b707dd`) and
  `move-clip-linkage.json` (currently 404s on the live VM) — the deploy must
  stream on demand per the owner's loading rule (only the match's fighters +
  arena + clips in play), not pull everything at once; (c) call
  `registerAll()` at match load (it is never called automatically today);
  (d) fix the move→clip mapping so the chop plays a chop clip, not
  `COMBO_PUNCH` (score 7).
- Bucket: anim-live kit (Bucket C) for (a), (c), (d); the clip payload (b)
  rides with the deploy (repo files → `deploy-vm.yml` auto-deploy on push to
  main). The merge job must verify the clip files are reachable on the
  server (HTTP 200) before it pushes — the 404s are what made the
  headless-proven wire register 0/27 in a real page load.
- Proof: real page load against the live server showing
  `movesRegistered: 27, clipsBuilt: 27, startAttackPatched: true`; then the
  standing live-match proof — CDG2 Finn→Cass firing in a real match, attacker
  AND receiver visibly moving.

### F3 — Drive the skeleton with real rotation retargeting, including the pelvis; fix the spine rows
- Fixes: D5, D6, D7. Causes: C3.
- What changes: replace the damped aim as the primary driver for 2K models
  with the FK retarget from F2 (real rotation copy for all 18 retarget
  joints, including `J_Hips`); fix the spine rows to `pelvis→spineLow`,
  `spineLow→spineMid`, `spineMid→chest`; keep the aim retarget only as a
  fallback for unmapped rigs. [INFERRED from the engine: the exact 2K26
  in-engine retarget path has not been measured from 2K26's code — the FK
  fix is proven rigid to <0.01 m against the demo's bone probes, but the
  demo is Bannon's, not 2K26's.]
- Bucket: anim-live kit (Bucket C), with the engine rebuild.
- Proof: headless frames of walk and grapple poses with the pelvis visibly
  turning with the torso (no square hips under a bent spine); probe showing
  `J_Hips` rotation tracking the clip.

### F4 — Stop / fade out finished mixer clips on state change; stop renaming tracks to `rig_*` for skinned GLBs
- Fixes: D1, D2, D14. Causes: C4.
- What changes: in `playAnimClip` / the mixer update wrapper, stop or fade
  out a finished `LoopOnce` action when the state returns to idle/walk
  (crossfade into the F1 locomotion clips); in `importFBX` / `importGLTF`,
  keep source joint names (`J_*` for 2K, Mixamo names otherwise) for skinned
  GLBs so `PropertyBinding` can resolve them — `rig_*` renaming only for
  unrigged auto-rig imports.
- Bucket: anim-live kit (Bucket C), with the engine rebuild.
- Proof: headless frames after a strike showing the body back in the idle
  loop, not half-frozen in the strike's last frame; probe showing no mixer
  action still enabled at weight 1.0 after the state change.

### F5 — Add the Mixamo↔`J_` name map; make clip authority last until the state changes
- Fixes: D2. Causes: C5.
- What changes: add the Mixamo↔`J_` alias map to `__boneOf` (reuse the
  `BONE_MAP_EXACT` table) so the 52 baked bone tracks per key resolve on 2K
  GLBs; make clip authority last until the state actually changes instead of
  a fixed 120 ms; keep the fade but do not let it zero the clip at the exact
  frames where contact happens.
- Bucket: anim-live kit (Bucket C), with the engine rebuild.
- Proof: probe showing bone tracks resolving (non-zero count) on a 2K model
  during a strike; headless frames of the strike at its contact frame
  showing the full clip pose, not guard.

### F6 — Apply root motion to the fighter; plant feet by bending legs, not sliding the container
- Fixes: D3, D6. Causes: C6.
- What changes: advance `this.x` / `this.z` + facing from the clip's
  `J_Root` travel each frame (consume the `rootMotion` array
  `toBannonClipFixed` already computes — today it is computed and thrown
  away); anchor the receiver by `J_Hips` height; replace the whole-container
  foot-plant slide with leg-bending foot-plant compensation. Decide
  root-vs-hips per role and actually apply one — today neither is applied.
  [INFERRED: how 2K26 itself applies root motion has not been measured from
  its code; the per-role root/hips choice must be settled by an in-engine
  render check, not by picking one silently.]
- Bucket: anim-live kit (Bucket C), with the engine rebuild.
- Proof: probe numbers — a travelling clip moves the fighter's logical
  position by the clip's travel distance; feet within ~2 cm of the mat
  during travel with no sliding; a lying receiver's height rides on
  `J_Hips`, not on the group.

### F7 — Never hold bind pose as stance; apply the +π yaw correction for canon models
- Fixes: D7 (and the arms-out statue look on non-2K models). Causes: C7, C8.
- What changes: always run the retarget (or play the `IDLE` clip, F1) in
  calm states for every skinned GLB, 2K or not — never hold bind pose;
  set `container.userData.yawOffset = Math.PI` at bind time for the canon
  batch (or record per-model forward axis in the model registry and apply
  it). One-line fix each; verify on a canon model in-game.
- Bucket: anim-live kit (Bucket C) if the engine rebuild can take it,
  otherwise the first follow-up bucket after #424.
- Proof: headless frames of a Tripo/canon model standing at idle — guard
  pose, arms not out, facing its opponent (not showing its back).

### F8 — Give Tripo models the 2K26 texture/rig treatment (lane-owned)
- Fixes: D16. Causes: single baked atlas (Tripo construction) + D9 camera.
- What changes: separate body/hair/eye texture sets in the 2K26 layout,
  proper rigging to the 2K26 level — WITHOUT replacing the models and
  WITHOUT changing their identity. Tripo stays the first attire (owner's
  order). Owned by the Triple 3D models lane
  (`~/workspace/bannon-models-2k26-level.md` — not yet landed at audit time).
- Bucket: follow-up landing after #424 (model files, not engine code).
- Proof: headless frames at match distance showing surface detail on BANNON
  and VIPER, side-by-side with the current flat read.

### F9 — Fix the referee data: re-derive UVs + textures from the real source files
- Fixes: D8. Causes: C9.
- What changes: re-map the leg/chest UVs onto the stripe region of
  `body_color` (or re-bake the atlas) from the real 2K26 source files, and
  re-land the main copy with its 10 materials + 4 textures instead of the
  single white `2k26_default`. No engine change repairs this. Owned by the
  texture-fix lane (running). The owner's rejection of the hand-patched fix
  stands: guessed pixels/UVs are not how they are supposed to be textured
  from the files.
- Bucket: follow-up landing after #424 (the merge keeps the big web copy
  as-is per the owner's decision; the corrected GLB lands after).
- Proof: re-rendered trio + solos, checked with own eyes — legs match,
  chest patch gone, stripes clean — then the same referee in a live match.

### F10 — Camera, bloom, and match presentation
- Fixes: D9, D11, D13, D17, D18 (D10 crowd and D12 unidentified arena object
  are owned by the fans plan / arena lanes, not here).
- What changes: bring the match camera to a 2K26-style distance/framing so
  the player can see limbs and holds; fix the entrance camera so it does not
  sit inside the crowd; retune or gate the UnrealBloom pass so the ring does
  not blow out at the two reproducing angles; wire the match clock to match
  time; stop creator UI ("CREATE-A-SHOW", "LIVE PREVIEW") firing inside a
  match; make rope colour consistent across angles. [INFERRED: 2K26's camera
  distances and bloom settings have not been measured from its code — the
  target framing must be taken from the 2K26 files, not picked by eye.]
- Bucket: first follow-up bucket after #424 (engine code, not part of the
  anim-live kit).
- Proof: headless frames at the new camera showing full bodies with visible
  limbs; re-capture of both bloom angles without blow-out; frames showing
  the clock advancing; a full match with no creator UI appearing.

## Proof bar (what "fixed" means — the owner's standard)

1. Headless first: in-engine frames + probes for each fix, against the same
   states this audit captured (idle, walk, strike, grapple start/hold,
   deliver, pin). A fix with no frame is not proven.
2. Live match on the phone build: CDG2 Finn→Cass firing in a real match,
   attacker AND receiver visibly moving — the standing proof bar. Then the
   spine buster delivering with the forklift carry intact, a strike landing,
   a walk cycle, and a visible pin.
3. The owner opens the live link and SEES it. Workspace-only proof is not
   done.

## Open checks (not verified — not claimed as causes or fixes)

1. MotionArea walk candidate `0x1F79`: banks exist decoded; no lookup
   completed. Needed by F1.
2. VPW2 locomotion: `"<Running loop>"` exists; no idle clip and no plain
   walk-cycle clip by name. Whether a usable walk cycle hides under a move
   name (e.g. in the 1,478 system clips) was not checked. Needed by F1.
3. Grapple-stage clip rate: the code comment at `__clipPhase` (~line 21150)
   states grapple stages play captures through hardcoded 0.55 s / 1.2 s /
   0.6 s windows (a 2.15 s capture at ~3.9×); whether the call sites now use
   `__clipPhase` was not verified.
4. Facing convention (C10): two axis conventions exist for the same source
   data; no in-engine render has settled which is right. Needed by F2/F6 —
   settle with one render check of a known clip (CDG2) against the demo's
   `boneWorld` probes, then delete the other convention.
5. 2K26's own camera distances, bloom settings, and root-motion application
   have not been measured from its code. F6 and F10 are marked [INFERRED]
   until they are.
6. D12's crumpled off-white arena object is unidentified; D17's creator-UI
   trigger is unknown. Both need a file-level identification before a fix.
7. The forklift-stick carry mechanic itself was not observed in these
   sessions (the grab produced pin states, not a lift). The playability lane
   owns its wiring; this audit confirms only that no hold is visible.

## Addendum — later findings (2026-11-23 09:07 EST and after; read this first)

Two things in this record are now out of date. They are corrected here rather
than rewritten, so the audit trail stays honest.

### A1 — The fixes already exist as a staged bucket; do not re-author F1–F7/F10
A fixes lane has since authored and staged a push-ready fixes bucket at
`~/workspace/bannon-424-merge-prep/buckets/FIXES/` (35 files, 397,830 B,
manifest verified; record `~/workspace/bannon-fixes-2k26/RECORD.md`, tests
111/111 playability + 45/45 performance, combined splice proven on the same
engine). It covers much of this audit's fix list: grapple-deliver (ZONE calls
real delivery, forklift carry untouched, auto-delivery STRIPPED per the
owner's correction — hold until ZONE or struggle-out), touch-deliver,
strike-window (36/75 → 75/75 land), 8 landed stock strike clips wired,
locomotion root-motion math proven on the real 2K26 powerbomb clip
(`J_Root` travels 0.3787 m, no skate; refuses gracefully with no loco clip),
performance patches, PWA, and camera (P2-15). Push order is now: Bucket B →
model_sources.json (own call, labeled) → Bucket D (Tripo inventory + attire
rule) → Bucket E (CANON_MODELS.md labeling) → fixes bucket → workflow LAST.
**Correction to this record's bucket assignments:** F1–F7 and F10 do NOT go
in Bucket C. They go in the FIXES bucket (or are already in it — reconcile
each fix against `bannon-fixes-2k26/RECORD.md` before authoring anything
new). What is still gated and NOT in the fixes bucket: a real spinebuster
clip, plain strike clips, walk/run/idle clips, and 137 mod clips that 404 —
i.e. F1's locomotion clips and F2's clip payload are still owed. The workflow
file must include the fixes' splice step, and the merge job must NOT stage
the clips corpus in /tmp (512 MB disk that filled during proof).

### A2 — The referee hand-fix was REJECTED; the brown leg is source geometry
The texture-fix lane's fixed GLBs (`ref_f10_web_FIXED.glb`,
`ref_2_20_web_FIXED.glb`) were REJECTED by the owner 2026-11-23 08:41 EST —
hand-patched guessing (invented pixels, mirrored UVs), "not how they are
supposed to be textured from the files". They are marked
`REJECTED_DO_NOT_LAND.md` and do NOT land anywhere. The referee-from-files
lane (done 09:00 EST, record `referee-texture-from-files.md` +
`uv-diagnosis.md`) found the source files are NOT in hand (model_sources.json
names only finished GLBs; repo index.json names the sources —
`bakedfile03/Characters/260_Referee_F_10/BaseModel/baseModel.mcd` +
`259_Referee_2_20` — but those folders hold only base.glb; the 83 .mcd on
disk are all community mods; the shared referee outfit atlas and stock
texturing scripts are missing). Measured cause, correcting C9's framing:
the brown-vs-striped leg is SOURCE geometry — the left leg's UVs genuinely
differ from the right's (mesh 87% mirror-symmetric, UVs neither copy nor
mirror). F9 stands as written (re-derive from the real source files), but
the source files must first be obtained; until then there is no correct fix,
only the rejected guess.

### A3 — Independent corroboration
A browser playtest (live link, tapping only, desktop viewport, 2026-11-23
08:32–08:43 EST) independently found: wrestlers floating in frozen mid-air
poses the whole match, never landing, never making contact; no strike lands,
no grapple starts, nothing lifts/delivers; timer stuck "ROUND 1 0:0 ∞" for
5+ min; health full; grapple hints on screen with no grapple. It also found
things this audit did not: a Chrome "Site is not secure" interstitial on
open (http→https upgrade), version labels disagreeing (URL v150, title v160
then v91, footer v77, build "(unstamped source) · 5 FPS POTATO"), the ref as
a crude stick figure appearing/disappearing, and a white pixelated block
behind BANNON in the entrance. The scene rendered smoothly in the desktop
browser — gameplay STATE frozen, not frame rate (does not dispute the
owner's <1 FPS on phone). Match-never-starts is top of the fix plan.

## Files

- This record: `~/workspace/bannon-in-game-model-audit.md`
- Visual evidence: `~/workspace/bannon-in-game-audit/visual-defects.md`,
  frames + logs in `~/workspace/bannon-in-game-audit/frames/`
- Causes: `~/workspace/bannon-in-game-audit/causes.md`
- Related (sibling lanes, not yet landed at audit time):
  `~/workspace/bannon-playability-fix.md`,
  `~/workspace/bannon-models-2k26-level.md`,
  `~/workspace/bannon-performance-fix.md`
