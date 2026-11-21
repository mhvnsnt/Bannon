# Side-by-Side Move Viewer — Lane Report

**Lane:** side-by-side-viewer (Bannon verify-and-complete program)
**Date:** 2026-11-19/20
**Branch:** `muse/side-by-side-viewer` (based on K2 branch `muse/k2-2k-move-study`, PR #142)
**Status:** viewer built + Gore method-proof DONE. Footage capture still needs a browser agent; root-motion re-verification waits on the J_Hips lane.

## Verdict in one paragraph

The viewer works: every one of the 175 moves plays on a real rigged body (WILDEBEEST_rigged.glb, 22 bones) next to Bannon's current clip, with scrub/play, camera views, and Mars's confirm/flag flow. The Gore — the method-proof move — **passes the visual gate on the 2K19 side**: the full 270-frame study plays end to end and reads as a spear at every phase (run-up, shoulder drop, impact, flip, second drive, down sell), verified by looking at the renders, not just the numbers. The Bannon side renders honestly — and the honest picture is that **Bannon's Gore is only a 0.43-second impact fragment**, not the full move. The run-up, the drive-through, and the sell are not in Bannon yet. That is the finding, not a bug: the viewer exists to show exactly this gap.

## 1. What was built

`tools/move-viewer/` in the Bannon repo (PR, branch `muse/side-by-side-viewer`):

| File | What it is |
|---|---|
| `index.html` | The viewer — single file, 2.1 MB, no build step, no server needed. Opens in any browser. Three.js + GLTFLoader + the rigged model + all 175 moves' data are embedded. |
| `viewer_data.json` | 175 compact move records (keyframes, coverage, flags, Bannon refs) + the full 270-frame Gore study + AKI clips for the 5 renderable Bannon moves + the Gore vocabulary. |
| `gore_frames_2k19.json` | Full Gore study, 2K19: all 270 frames × 22 joints, both performers. |
| `gore_frames_aki.json` | Full Gore study, AKI: all 26 frames (attacker) + 12 frames (receiver), all 26 channels. |
| `gore_vocab.json` | The Gore vocabulary (phases, contact, grips, sell — see §3). |
| `wildebeest_rigged.glb` | The rigged model the viewer plays clips on (same model the sibling engine uses). |
| `build_viewer_data.py`, `fetch_aki_clips.py`, `gore_study.py`, `build_viewer2.py` | The build scripts — re-runnable, so the viewer can be rebuilt when the data improves. |
| `README.md` | How to open it, what each panel means, what the labels mean. |

### How the viewer renders (no sticks — Mars's ruling)

- **Real rigged bodies.** Four copies of the WILDEBEEST model (2K19 attacker/receiver, Bannon attacker/receiver), tinted orange (attacker) / blue (receiver). Bones are driven by aiming each bone at the FK joint directions, using the sibling engine's own retarget math (`_aimLocal` roll-stable aim, copied verbatim from `BANNON_v150.html`, plus its `BONE_MAP`).
- **Grounding.** Without root motion the data pelvis height is meaningless (2K19: constant 1.087 m), so after posing, each figure is dropped until its lowest bone rests on the mat. Standing figures plant their feet; downed figures lie ON the mat. The first renders floated half a metre in the air — that was fixed, not shipped.
- **Facing.** 2K19 figures face −Z in data space (yaw π to face the camera); AKI figures face −X in the converted poses (yaw +π/2 — the first build had them showing their backs; fixed after looking at the renders).
- **Camera views.** ¾, front, side, top. In the side view the two figures separate along Z instead of X, so the near figure doesn't hide the far one (found by looking at the first side render).
- **Playback.** Scrub slider (0–100%), play/pause at true 2K19 duration (270f / 60 Hz = 4.5 s), stop chips at each sampled keyframe, keyboard arrows, URL params (`?move=&pct=&view=`). Gore/Spear get a phases panel with jump-to-phase buttons.
- **Footage drop-in.** Each panel accepts a dropped video file (or file picker) and plays it next to the 3D render with synced scrub/play. When served over http it also tries to auto-load `footage/<move>_2k19.mp4` / `footage/<move>_bannon.mp4`.
- **Review flow (unchanged from the brief).** Move list with search/filter, coverage badges (FULL/PARTIAL/GAP), Bannon status (wired/mapped/none), flags surfaced per move, Looks right / Needs work + note, saved in localStorage, exportable as JSON.

### Honest labels in the viewer

- "Both sides animate **in place** — root motion not decoded yet (J_Hips lane working on it). Judge the shapes and timing, not the spacing." The two bodies never touch in the viewer, because without root motion their relative positions don't exist in the data. A spear wrap reads as arms wrapping around empty air — that is the missing root motion, not a bad retarget.
- "2K19 knees read almost straight (knee data undecoded)."
- "Bannon-side clips are short P1 phase fragments from No Mercy, not full moves — durations are shown honestly."
- Playback is %-synced; each side's true duration is shown (2K19 Gore 4.5 s vs Bannon Gore 0.43 s).

## 2. How to open it

1. Check out branch `muse/side-by-side-viewer` (or download `tools/move-viewer/index.html` from the PR).
2. Open `index.html` in a browser. That's it — no server, no build.
3. Pick a move from the list (or open `index.html?move=gore&pct=12&view=34` to go straight to the Gore at impact).
4. Scrub with the slider or press play. Drop a footage file onto either panel to compare against real game footage.

## 3. Gore method-proof — the full study

The Gore is both the method proof and the first easy-list item (spear family). Method per Mars's 19:17 ruling: study every frame, capture the full vocabulary, full skeletons, playback gate.

### Sources

- **2K19:** Spear, motion 42/A448 var 10, 270 frames, 4.5 s at 60 Hz, take "Spear 1 (Sync Motion)". Attacker clip `00100000.yanm`, receiver `00100001.yanm`. Attacker flip=False, receiver flip=True (K2's flip rule); neither root-frame-ambiguous. Performers face each other throughout (facing difference ~160–175°).
- **AKI/No Mercy:** `AKI_SPEAR_P1` 0x3BBA (attacker, 26f / 0.43 s) + `AKI_SPEAR_P1__RECV` 0x3BB9 (receiver, 12f / 0.20 s). **Impact phase only — no run-up.** The run-up lives in the run/approach clips, not P1.
- **Gore = Spear, confirmed.** Both Bannon moves share the identical 2K19 motion (42/A448 var 10, 270f). One study covers both; only the Bannon side differs (Gore wired, Spear mapped to a wrong "Drop Kick" hint — see §4).

### Vocabulary

**Grapple type:** running shoulder tackle / spear — attacker runs, drops the shoulder into the receiver's midsection, drives through, both go down.

**Phases (2K19, frame ranges from the inclination/head-height curves):**

| # | Phase | Frames | Time | What happens |
|---|---|---|---|---|
| 1 | Run-up | 0–15 | 0–0.25 s | Attacker already running at clip start (inclination 25→46°, high knees, feet alternating); receiver standing, bracing (incl 14→22°). |
| 2 | Shoulder drop | 16–32 | 0.27–0.53 s | Attacker leans in (incl 46→67°, head 156→138 cm); receiver still upright (22→38°). |
| 3 | Impact | 32–33 | 0.53–0.55 s | Shared event frame 32 (0007.bin code 10 on BOTH performers) = the impact marker; receiver fall onset f33 (inclination crosses 45°). |
| 4 | Drive + flip | 33–70 | 0.55–1.17 s | Receiver launched: incl 48→120° (flips past horizontal, head 157→73 cm). Attacker drives through (incl 64→95°). **Arm wrap f42–44:** wrist spread collapses 99→25 cm, wrists pulled to chest (min wrist-to-chest 43.3 cm at f44). |
| 5 | Land | 70–90 | 1.17–1.5 s | Receiver lands and settles flat (incl 120→92°). Attacker rebounds up off the impact (incl 95→59° at f90). |
| 6 | Second drive | 90–134 | 1.5–2.23 s | Attacker drives DOWN again (incl 59→131°, head 147→67 cm) — lands on/into the downed receiver. Deepest attacker bend at f134. |
| 7 | Down sell | 134–269 | 2.23–4.48 s | Both down and selling: attacker settles ~89°, receiver flat 92°; last ~40 frames are a static hold. |

**Contact (at impact, f33):** attacker shoulder height 136 cm, head 139 cm, inclination 64°; receiver shoulder 144 cm, head 157 cm. Attacker shoulder travels 152 cm (start) → 83 cm (min, f134) → 123 cm (end).

**Grips / hand placement:** the arm wrap is the grip — both arms come around the receiver's body at f42–44 (wrist spread 99→25 cm). No hand-to-throat or waist-lock grip: the spear's "grip" is the shoulder contact + the wrap.

**Receiver's sell:** fall onset f33; launched past horizontal (max inclination 120° at f70, head drops 157→73 cm); lands flat by f90 and stays down (92°) for the remaining 179 frames. Toe test at end: supine, confident.

**AKI fragment (what Bannon actually has):** attacker pelvis dips 42→16 OM-y units at f13 (the impact dip, pelvis 0.37 m) then recovers to 44 — the crouch-drive-recover shape. Receiver pelvis falls monotonically 34→25. Top rotations (deg rel f0): attacker Pelvis +40, LowerAb +28, UpperBody +24, UpperRightArm +84, LowerRightArm −76 (the right arm is the wrap arm); receiver Head −38, UpperBody −20 (whiplash + fold). OM travel (raw units only — the x/z metre scale is UNCALIBRATED): attacker +964 units forward, path 1237 units; receiver +496 units. Per-frame OM-x steps show the attacker decelerating through impact (152 units/frame at f4 → 5–28 in the back half).

### Full skeletons (no reductions)

- **2K19:** K2's 22-bone skeleton IS the fullest the YANM data supports — proven, not assumed. The YOBJ has 421 bones, but the Gore clips carry Part A tracks for exactly the 20 named bones of K2's chain (+Spine2/Chest rest-only). The other ~400 are face/finger/helper bones with no clip tracks. No reduction.
- **AKI:** all 26 channels used in the study (19 PR rotations + OM + 6 MV). The rendered pose uses all 18 position-affecting joints; Hand/Foot/Fingers PRs are orientation-only endpoints (no downstream position joint) and MV channels are near-constant.

### Playback gate — judged by looking at the renders

Screenshots: `lanes/side-by-side-viewer/work/shots/` (gore_0/12/26/50/100_34_cv2k + _cvban, gore_12_side, gore_26_front).

| Phase | 2K19 side | Verdict |
|---|---|---|
| 0% run-up | Attacker mid-stride, leaning forward, leg driving; receiver standing, bracing. Feet planted. | Reads as a running spear setup. PASS |
| 12% impact | Attacker low, head down, driving; receiver falling backward, arm up. | Reads as impact. PASS |
| 26% flip | Attacker bent double driving through; receiver upside-down, legs in the air. | Reads as the flip. PASS |
| 50% second drive | Attacker on the mat driving down; receiver flat on his back. | Reads as the drive. PASS |
| 100% down sell | Both flat on the mat selling. (Attacker's one raised arm is the clip's end pose — the data, not a retarget error.) | Reads as the sell. PASS |
| Side + front views | Both figures visible and separated; the impact reads from the side, the flip reads head-on. | PASS |

**2K19 Gore: PASSES the playback gate.** The full study + vocabulary + rigged playback all agree, and it looks like a real spear (compare Goldberg — see §6).

**Bannon/AKI Gore: renders correctly, but it is only the impact fragment.** At 0–26% the attacker stands in a guard/wrap stance and the receiver braces; at 50% (f13) the attacker shows the tackle dip (bent ~45°, head down, arms wrapped); at 100% both are still standing — the fragment ends before anyone goes down. The viewer labels this honestly. The full Gore (run-up + drive-through + sell) is NOT in Bannon yet; the P2/fall clips for the Spear need wiring before Bannon's Gore is a complete move.

### What was fixed during the gate (not shipped broken)

1. **Floating bodies** — first renders hovered ~0.5 m above the mat (constant 2K19 pelvis height + bent legs). Fixed with post-pose grounding: each figure drops until its lowest bone rests on the mat.
2. **AKI figures showing their backs** — the yaw sign was wrong (AKI poses face −X, not +X). Fixed to +π/2 after looking at the render.
3. **Side-view occlusion** — the two figures lined up behind each other from the side camera. Fixed: figures separate along Z in side view.
4. **Camera framing** — figures were small with too much empty floor. Tightened.
5. **Model-load crash** — `restQuat` was only set on mapped bones; the reset loop covers all bones. Fixed.

### What the gate did NOT prove (honest gaps)

- **No real-footage comparison yet.** The playback gate's footage half is still open: no 2K19 or No Mercy footage of the Gore has been captured for side-by-side comparison. The renders were judged against the move's known shape + the real-match reference (Goldberg's spear), not against game footage. The footage-capture spec (§7) is the next step; until it lands, this is "reads right" not "matches the game frame by frame".
- **AKI handedness still UNVERIFIED.** The converter flags it; the Gore fragment is too symmetric (both arms wrapping) to settle whether left/right are mirrored. An asymmetric move (a suplex, a lariat) will settle it.
- **Root motion pending.** All renders are in place. When J_Hips Part B lands, the Gore must be re-verified with real travel — the attacker should close the distance and the wrap should land ON the receiver.

## 4. Pairing counts — which moves pair and which don't

From K2's 175 per-move JSONs (verified by script against the real files):

| | Count |
|---|---|
| Moves total | 175 |
| Coverage FULL / PARTIAL / GAP | 3 / 138 / 34 |
| Bannon wired / mapped (hint) / none | 6 / 143 / 26 |
| **Bannon skeletons actually renderable** | **5** (see below) |

**Wired (6):** ankle_lock, core_stunner, frog_splash, german_suplex, gore, multiple_german_suplex.
**Renderable Bannon skeletons (5):** german_suplex is "wired" but its library ref has clip=null/recv=null — only 5 of the 6 wired moves have a renderable Bannon skeleton. That is a data bug in the sibling registry, flagged here (not fixed — the sibling owns that registry).

**Flags Mars must confirm visually:**
- 36 ambiguous primaries (incl. the 26-way Wake Up tie, 9-way chokeslam).
- 77 root-frame-ambiguous performer flags (41 attacker + 36 receiver, across 68 moves).
- 10 low-confidence matches.
- Judgment calls: release-vs-bridge german, moonsault name/key conflict, pin-unconfirmed spin-out powerbomb.

**Mapped (143) is a HINT, not a pairing.** The viewer shows the mapped ref with its score and never presents it as wired. The Spear is the proof that mapped hints can be wrong: Spear's Bannon map hint is "Drop Kick" (STRIKE_KICK, score 5) — a false friend. Gore's AKI clip should serve Spear too (same motion). Recorded as a correction: **Spear's map hint is wrong; use Gore's clip.**

**The 26 with no Bannon clip** show "no Bannon clip yet" clearly in the viewer.

## 5. Easy-family map + production order

Mars's order: Gore (method proof + first easy item) → easy families, perfected one at a time → complex only after. 62 of the 175 moves fall in the easy families.

| # | Family | Moves | 2K19 coverage | Bannon | Shared-motion groups (K2) | Status |
|---|---|---|---|---|---|---|
| 1 | **Spear** | 3 (gore, spear, shoulder_tackle) | 3 partial | 1 wired (gore), 2 mapped | 1: gore+spear share one motion | **PROVEN (Gore only)** — full study + playback gate passed. Spear needs its Bannon clip fixed (false-friend hint); shoulder_tackle not studied. |
| 2 | **Powerbomb** (+ piledriver setup) | 9 | 9 partial | 9 mapped | 2: {powerbomb, broken_architect_bomb, rebound_powerbomb, sideswipe_falling_power_bomb} share one motion ("Powerbomb 2"); {crucifix_bomb, executioner_s_drop} share one | NOT STARTED. Needs: full study per group + AKI clips + footage. Note: spin-out powerbomb has pin-unconfirmed flag. |
| 2b | **Piledriver** (shared setup with powerbomb) | 2 (piledriver, tombstone_piledriver) | 1 gap (piledriver — NO 2K19 clip), 1 partial | 2 mapped | 0 | NOT STARTED. **Blocked for piledriver itself: GAP in 2K19** — needs AKI/other-game source before study. Tombstone study can proceed on 2K19. |
| 3 | **Chokeslam** | 3 (chokeslam, deadlift_chokeslam, gooseneck_hoist) | 3 partial | 3 mapped | 1: ALL THREE share one motion ("Chokeslam 1") | NOT STARTED. Needs: family study must confirm or correct K2 — is the deadlift variant really the same clip (flag: lift_phase_differs)? Chokeslam primary is a 9-way ambiguous tie — Mars must confirm. |
| 4 | **Suplex** | 11 | 11 partial | 2 wired (german_suplex — clip null! — multiple_german_suplex), 9 mapped | 2: german group of 4 shares one; vertical group of 3 (suplex, skyfall_suplex, ground_to_air_suplex) shares one | NOT STARTED. Note: release-vs-bridge german split (reverse_suplex has release_variant_override). |
| 5 | **Fallaway slam** | 1 (comet_fallaway) | 1 partial | 1 mapped | 0 | NOT STARTED. Own item per Mars; note the suplex-family tie. |
| 6 | **Clothesline / lariat** | 2 (lariat_takedown, scorpio_lariat) | 2 partial | 2 mapped | 0 | NOT STARTED. Note: the 175-move table has **no plain clothesline** — the two lariats ARE the family here. |
| 7 | **Big boot** | 2 (big_boot_toll, running_big_boot) | 2 partial | 2 mapped | 0 | NOT STARTED. |
| 8 | **Punches** (per style) | 5 (ground_pound_fists, mounted_hammer, jab_flurry, power_of_the_punch, spinning_back_fist) | 4 partial, 1 gap (jab_flurry) | 3 mapped, 2 none | 1: mounted pair shares one | NOT STARTED. Jab_flurry is a GAP (no 2K19 clip). |
| 9 | **Strikes** (per style) | 20 (kicks, chops, forearms, knees, stomps, headbutts, superkick…) | 12 partial, **8 gap** | 14 mapped, 6 none | 1: superkick pair shares one | NOT STARTED. Biggest family, most gaps (8 of the 34 GAPs live here). |
| 10 | **Elbows** | 4 (diving_elbow_drop, elbow_of_judgment, mounted_elbow_drop, roaring_elbow) | 3 partial, 1 gap (roaring_elbow) | 2 mapped, 2 none | 1: elbow-drop pair shares one | NOT STARTED. |

**Shared setups (Mars's insight, confirmed by K2's data where noted):**
- Powerbomb ↔ piledriver: same lift setup (opponent up on the shoulders, head down). Study once, verify both families. K2's shared-motion groups already collapse 4 powerbombs into 1 motion and 2 crucifix bombs into 1 — the family study must confirm those collapses are real and not K2 over-merging (rebound_powerbomb carries a rebound_setup_differs flag).
- Chokeslam: all 3 variants share one 2K19 motion — the study must check whether the deadlift and gooseneck variants genuinely differ in the lift phase.
- Suplex: german group (4) and vertical group (3) each share one motion; the bridging vs releasing german split is the judgment call.
- Spear: gore + spear confirmed identical by the full study (this lane). Shoulder tackle is the third family member — same tackle shape, different shoulder/angle; needs its own study to confirm the family tie.

**Perfection bar (per move, Mars's rule):** (a) full study + vocabulary, (b) rigged playback matches game footage side-by-side, (c) looks like the real wrestling move. No family moves to the next until the current one passes all three. Only the Gore has passed (a) + (c); (b) waits on footage for every move including the Gore.

## 6. Real-match references (researched, not guessed)

Definitive versions per family, verified via web search (rankings from The Sportster, WhatCulture, Bleacher Report, Pro Wrestling Stories):

| Family | Definitive real-match reference | Notes for the study |
|---|---|---|
| Spear | **Goldberg** — the gold standard; popularized the move. Definitive example: spear through the Elimination Chamber door on Chris Jericho, SummerSlam 2003. **Rhyno's Gore** is the direct namesake (ECW). Also: Edge (ladder spear on Jeff Hardy, WrestleMania X-Seven), Roman Reigns, Bron Breakker (WWE's "most devastating" — Royal Rumble spear on iShowSpeed). | Goldberg stays on his feet through impact (doesn't leave the ground like Reigns). The 2K19 Gore's second-drive phase matches the Goldberg drive-through. |
| Chokeslam | **Undertaker vs Kane** — the debate is between them (Sportster ranks Undertaker #1, "the perfect version"; Pro Wrestling Stories concludes "it's Kane. Definitely Kane." — early masked-era Kane launched opponents highest). Big Show's version: hangs them high, drops to his knees. Best bump-taker per Undertaker himself: Brock Lesnar. | Capture both: Undertaker's standing finish vs Kane's launch. |
| Powerbomb | **Kevin Nash's Jackknife** (#1 per Sportster), **Batista Bomb** (sit-out, #2), **Vader's release powerbomb** (incl. Cactus Jack on concrete, WCW Saturday Night Apr 24 1993), Undertaker's **Last Ride** (#1 per WhatCulture variations list), Razor Ramon's **Crucifix Powerbomb**. | The family's variants map to named versions: sit-out = Batista, release = Nash/Vader, crucifix = Razor. |
| Piledriver | **Undertaker's Tombstone** — the definitive version. | — |
| Suplex (german) | **Chris Benoit** (best germans in WWE, often in threes), **Kurt Angle**, **Brock Lesnar** ("Suplex City"), Vader's release german. | Bridging (pin) vs releasing (throw) is the split to study. |
| Fallaway slam | No single definitive user found — pull a general fallaway-slam compilation when capturing. | — |
| Lariat | **Stan Hansen's Western Lariat** — "widely considered to have the best clothesline ever" (Sportster); threw it at the last second, left arm, from a run or three-point stance. Also: JBL's Clothesline From Hell, Kenta Kobashi, Okada's Rainmaker. | Lariat vs clothesline: the lariat swings the arm like a bat; the clothesline holds it out. The study must capture which one each 2K19 clip is. |
| Big boot | **Kevin Nash** (standing big boot — foot to head height, fan consensus best), **Test** (running big boot — the best running version), Hulk Hogan (big boot → leg drop setup), Giant Baba's 16-mon kick. | — |
| Punches | **Big Show's KO Punch** (WMD) as the big-man punch reference; styles differ per move (jab flurry, mounted hammer fists, spinning backfist each need their own reference). | — |
| Strikes — chop | **Ric Flair's knife-edge chop** (#1 most iconic, "WOOO"); Kenta Kobashi (hardest — hundreds in a match; NOAH Destiny 2005 vs Sasaki); Wahoo McDaniel (originator, taught Flair); Gunther (modern best). | — |
| Strikes — superkick | **Shawn Michaels** — "may be the best wrestling move of all time" (Bleacher Report). | — |
| Elbow drop | **Randy Savage's diving elbow drop** — the definitive version (Bleacher Report's 100-moves list); Shawn Michaels second. | — |

## 7. Footage-capture spec — NEEDS BROWSER AGENT

This lane has no live browser and cannot capture footage. The spec below is written so a browser agent (or Mars) can capture exactly what's needed. **Priority order = production order: Gore first, then the easy families.**

### How to capture game footage

**No Mercy / VPW2 (AKI games) — the Universal Console:**
- Console: http://132.145.194.139/ — plays No Mercy / VPW2 / etc. in the browser via EmulatorJS.
- Setup per move: 1-vs-1 exhibition, player 1 = the wrestler with the move, player 2 = a jobber-sized opponent, no time limit if possible. Trigger the move (see per-move triggers below), record the clip (screen capture, 60 fps if possible).
- Naming: `footage/<move_id>_bannon.mp4` for the AKI/Bannon side (the viewer auto-loads this name when served over http).

**WWE 2K19 — NOT on the console.** 2K19 is a PC/console game, not an emulated N64/PS1 title. The browser agent needs a different route: (a) WWE 2K19 gameplay footage from YouTube (search "WWE 2K19 <move name>"), downloaded/clipped for reference; or (b) if Mars or the program has a 2K19 install, capture directly. This is an open item — the spec does not pretend the route is settled. Naming: `footage/<move_id>_2k19.mp4`.

**Real-match footage:** YouTube — search the definitive examples in §6 (e.g. "Goldberg spear Jericho SummerSlam 2003"). Capture or link; the viewer plays any dropped video file next to the render.

### Per-move capture list (priority order)

| # | Move | Game footage | Real-match reference |
|---|---|---|---|
| 1 | **Gore** | No Mercy on the console: wrestler **wildebeest**, moveset **no_mercy**, slot **run_strike** ("The Stampede" / Gore finisher). Run at the opponent and trigger the run-strike. ALSO 2K19 Spear (42/A448 var 10) via YouTube/install. | Goldberg spear on Jericho, SummerSlam 2003; Rhyno Gore compilation. |
| 2 | **Spear** | Same 2K19 motion as the Gore — the Gore's 2K19 capture covers it. No Mercy Spear (same AKI clip family). | Goldberg / Edge ladder spear (WM X-Seven). |
| 3 | Shoulder tackle | 2K19 Shoulder Tackle 3. | Any shoulder-block compilation. |
| 4 | Powerbomb family | 2K19 Powerbomb 2 (covers 4 moves sharing the motion) + Sit-Out Powerbomb + Spin-Out Powerbomb 2 + Sit-Out Crucifix Powerbomb. No Mercy powerbomb variants on the console. | Nash Jackknife, Batista Bomb, Vader release powerbomb. |
| 5 | Tombstone piledriver | 2K19 Tombstone Piledriver 1. Piledriver (GAP in 2K19): No Mercy piledriver on the console. | Undertaker Tombstone compilation. |
| 6 | Chokeslam family | 2K19 Chokeslam 1 (one motion covers all 3). No Mercy chokeslam on the console. | Undertaker + Kane chokeslam compilations. |
| 7 | Suplex family | 2K19 German Suplex 2 (covers the german group of 4) + Suplex 7 (covers the vertical group of 3) + T-Bone Suplex 1 + Back Suplex 3. No Mercy suplexes on the console. | Benoit german suplexes (in threes), Angle, Lesnar Suplex City. |
| 8 | Fallaway slam | 2K19 Fallaway Slam 1. | General fallaway-slam compilation. |
| 9 | Lariats | 2K19 Lariat Takedown + Lariat (2K19). | Stan Hansen Western Lariat compilation. |
| 10 | Big boots | 2K19 Big Boot 3 + Running Big Boot. | Kevin Nash big boot, Test running big boot. |
| 11 | Punches | 2K19 Mounted Punches 1 (covers the pair) + Power of the Punch + Spinning Backfist 2. Jab Flurry is a GAP — No Mercy jab flurry on the console. | Big Show KO Punch. |
| 12 | Strikes | 2K19: Superkick 9, Roundhouse Kick 1, Forearm Smash 6, Knife Edge Chop 7, Running Knee Strike 3, dropkicks, knee drops, stomps (the 8 GAP strikes need No Mercy/console sources). | Flair knife-edge chop, Kobashi chop exchange (NOAH Destiny 2005), Shawn Michaels superkick. |
| 13 | Elbows | 2K19 Diving Elbow Drop 1 + Elbow Drop 5 (covers the pair). Roaring Elbow is a GAP — console source. | Randy Savage diving elbow drop. |

**Capture notes for the browser agent:** capture each move 2–3 times (the games vary the take); keep the camera on the default side view; record at least 2 seconds before the trigger and 3 seconds after the sell; name files per the convention above so the viewer auto-loads them.

## 8. What remains

1. **Footage capture (needs browser agent)** — §7. Blocks the playback gate's footage half for every move including the Gore.
2. **Root-motion re-verification (waits on J_Hips lane)** — when J_Hips Part B lands, re-render the Gore with real travel and re-judge: the attacker must close the distance, the wrap must land on the receiver, the spacing must read. The viewer is built to take root motion when it exists (the pose pipeline is separate from placement).
3. **Easy-family studies (2–13 in §5)** — one family at a time, in order, each to the perfection bar. Piledriver/jab-flurry/8 strikes/roaring-elbow need non-2K19 sources first (they're GAPs in 2K19).
4. **K1 (AKI) wiring** — K1's format is incompatible without heroic effort (category-grouped JSONs with driving-joint stats, no per-keyframe positions; FK npz files keyed by hex clip IDs with only 7 joints). The viewer is built on K2's data + the sibling's AKI clips. Full K1 wiring is a follow-up lane, not this one.
5. **Mapped-clip rendering — deliberately NOT done.** The 143 mapped moves show their hint + score only. Rendering a mapped clip as if it were the move would misrepresent a weak match as a pairing. When a mapped move gets a real clip wired, it renders automatically.
6. **german_suplex clip=null** — the sibling registry lists german_suplex as wired but with no clip. Needs the sibling lane (or the registry owner) to fix the ref.
7. **Spear map correction** — Spear's Bannon map hint ("Drop Kick", score 5) is wrong; Gore's AKI clip should serve Spear. Needs a registry fix, not a viewer fix.
8. **AKI handedness** — still unverified; an asymmetric move study will settle it.
9. **OM-x/z metre scale** — uncalibrated; travel is reported in raw units only. Calibrating it (against known ring dimensions or the OM-y scale's derivation) is a converter-lane job.

## 9. V1 supersession note

The first version of this lane's viewer used 7-joint stick figures. Mars rejected that (2026-11-19 ~19:15): "those don't look correct at all... that's all wrong and it doesn't look right at all." He was right — a stick figure can't lie flat or bridge, so it doesn't read as a wrestling move. **The V1 stick-figure renderer and its 5 move-sequence images are superseded by this rigged-body viewer and must not ship.** V1's charts (coverage, bios, book-matches) are fine as data and are unaffected. The V1 template remains in the workdir only (`work/index.template.html`), not in the PR.

## 10. Files

- **Lane workdir:** `~/workspace/bannon-verify-and-complete/lanes/side-by-side-viewer/` (report here; `work/` holds build scripts, data, and screenshots).
- **Screenshots:** `work/shots/` — Gore 0/12/26/50/100% (both panels, ¾ view), Gore 12% side, Gore 26% front, chokeslam 50%, deadlift_german 50%.
- **PR:** branch `muse/side-by-side-viewer` → (base: `muse/k2-2k-move-study`, stacks on PR #142). No merge — Mars reviews first.
- **Sources read (not trusted from summaries):** K2 report + all 175 per-move JSONs + 141 FK JSONs; sibling `BANNON_v150.html` (read-only) + `assets/moves/clips/*.json` + `WILDEBEEST_rigged.glb` (branch `muse/web-upgrade`, read-only); YANM clips + YOBJ (2K19); AKI bank (No Mercy teardown); K2's `fk_extract.py` math (imported, not copied).
