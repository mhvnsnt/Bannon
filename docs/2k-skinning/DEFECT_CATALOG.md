# DEFECT CATALOG — Bannon 2K skinning, eyes-on play session

**Date:** 2026-11-21 · **Player:** Playwright harness on the Oracle VM (bannon-oracle-vm),
phone conditions 412×915, Slow 4G, CPU 2× · **Harness:**
`~/workspace/bannon-2k-skinning/play_skinning.cjs` (adapted from the deploy lane's
`deploy_verify_oracle.cjs`)

**Builds played:**
- **LIVE** — `/var/www/bannon` (http://132.145.194.139/bannon/), two matches:
  `live-m1` Bannon vs Viper (75 s fight), `live-m2` Bannon vs Kage (60 s fight,
  different-pairing attempt — worked).
- **V2** — `/var/www/bannon-v2` (http://132.145.194.139/bannon-v2/), one match:
  `v2-m1` Bannon vs Viper (75 s fight). v2 exists and was played.

**Coverage:** 64 screenshots viewed with my own eyes, plus 16 zoomed crops (3–4×)
of the clearest frames and 5 extra frames pulled from the v2 video between the
5 s screenshot grid. 3 full-match videos recorded. Every screenshot is listed
below — if a shot shows nothing wrong, it says so.

## Verdict up front

**No gross wrestler skinning defect was visible in any shot.** Across all three
matches, in varied poses (idle, walk, attack, stumble, grab, grabbed, pin,
pinCover, dive, high kick, Irish whip, turnbuckle perch, rope drape, prone), I
saw **no skin stretch, no weight pulling, no triangle glitch/explosion, no
wrestler-mesh clipping, and no broken or detached joint** on Bannon, Viper, or
Kage.

**But that is NOT a clean bill of health — read the caveat before using this
catalog for diagnosis:**

1. **Closest usable view is ~100–150 px tall.** Even the best v2 frames show
   each wrestler at roughly 100–130 px tall in a 412 px-wide shot (3× crops
   upscale from that). Fine defects of the kind Mars flagged — subtle weight
   pulling at a shoulder/elbow, a small triangle glitch, slight skin stretch —
   would be **invisible at this resolution**. In-game footage at phone size
   rules out gross defects only.
2. **The LIVE build's fight camera blocks the view in most shots.** In live-m1,
   8 of 16 fight shots show no wrestler at all (camera buried inside crowd
   members); in live-m2, Kage is never clearly visible in any shot. The v2
   build's ringside camera fixes this — all 16 v2 fight shots show both
   wrestlers. **Use the v2 footage for diagnosis, not the live footage.**
3. **There is no close-up model view anywhere in the game.** The select screen
   has NO 3D model preview — only small portrait images (~60 px) plus the live
   arena behind the UI, where wrestlers appear small at distance. So in-game
   eyes-on inspection of fine skinning detail is impossible at phone
   resolution. The fine-defect hunt needs the posed close-up renders the lane
   already plans (per the standing verification change: posed renders +
   in-game motion checks required; bind-pose front/back alone is not enough).
4. **Kage got almost no visual coverage.** His model bound fine (probe data
   below) but the live camera hid him in every live-m2 shot. His model is also
   structurally different — **22 skinned meshes vs 1 for Bannon/Viper** — so it
   has far more seams/joints to check; it needs its own close-up pass.

## Addendum — Mars's phone playtest disagrees on one point (2026-11-21 ~08:30)

After this session ran, Mars played v2 on his phone and reported it NOT
playable in any real sense — including: **"the procedural 3JS model renders ON
TOP of the real model (in fight AND in the select ring preview)"**. That
directly conflicts with what this harness session saw: in all 22 v2 screenshots
+ 5 video frames, Bannon and Viper each read as a single coherent model, and
the probes showed no procedural fallback visible (`procVisible` null,
no `_modelFailed`, no `_forceProc`).

Possible reconciliations (not verified — for the diagnosis lane):
- **Timing/race:** the procedural overlay may show only in a window this
  session didn't sample (e.g. before the real model binds, or after a
  rematch), or only at real-phone frame rates (the harness ran at ~2 fps under
  CPU 2× throttling).
- **Different entry path:** Mars may have used QUICK FIGHT from the menu; this
  harness used PLAY → select → FIGHT. The two paths may bind models
  differently.
- **Probe blind spot:** the probe reads procedural visibility from `f.seg`,
  which was null/undefined in these runs — so the probe could not have
  detected a procedural overlay even if one rendered. The screenshots are the
  only evidence here, and at ~100 px tall a thin overlay could hide.

**His phone is the truth.** This catalog stands as what the harness saw, but
the "no defects" verdict must not be used to dismiss his procedural-overlay
report — the diagnosis lane should reproduce his exact path (v2 on a real
phone, Quick Fight if that's what he tapped) and check for the overlay
directly. Same caveat for his other phone findings (attacks with no readable
feedback, character won't move) — inputs DID register in the harness (probes
showed attack/stumble/grab/dive states), so touch controls may behave
differently from the keyboard dispatch used here.

## Model binding (probe data, all runs)

| Run | P1 | P1 model | Skinned meshes | Mapped bones | P2 | P2 model | Skinned meshes | Mapped bones |
|---|---|---|---|---|---|---|---|---|
| live-m1 | BANNON | BANNON_rigged.glb | 1 | 19 | VIPER | VIPER.glb | 1 | 19 |
| live-m2 | BANNON | BANNON_rigged.glb | 1 | 19 | KAGE | KAGE_rigged.glb | 22 | 19 |
| v2-m1 | BANNON | BANNON_rigged.glb | 1 | 19 | VIPER | VIPER.glb | 1 | 19 |

All models bound, visible, and animated in every match. No procedural fallback
showed for any fighter (no `procVisible`, no `_modelFailed`). 0 page errors in
all runs; ~36–41 failed requests per run, all 404s for missing move clips
(`.jgz`/`.json` under `assets/moves/clips/`), `/health`, and
`clips_available.json` — moves fall back to procedural animation when a clip is
missing, but no pose in the footage looked broken because of it.

One timing note: in live-m2 and v2-m1, Bannon's model was **not yet visible at
fight-0s** (`modelVisible: false`, Viper/Kage already visible) and popped in by
fight+10s. In live-m1 he was visible at fight-0s. Inconsistent first-seconds
pop-in, not a skinning defect.

## Per-shot catalog

Legend: **VIS** = wrestlers visible and assessable · **PART** = partly visible /
too small to judge detail · **BLOCKED** = camera blocked, no wrestler visible ·
**N/A** = no wrestler in frame by design (boot/menu/load screens).

### live-m1 — LIVE, Bannon vs Viper, 75 s (fight 67.3 s, fps 3.57)

| Shot | What it shows | Wrestler defects? |
|---|---|---|
| boot-00.png | (missing — first screenshot raced page load and failed) | N/A |
| menu.png | Boot screen still up ("building the engine 15%") — harness menu check fired early (see Notes) | N/A |
| select-00.png | Boot screen ("finishing up 82%") — select never opened in this run | N/A |
| select-05s.png | Boot screen ("loading wrestlers 97%") | N/A |
| select-10s.png | Boot screen ("loading wrestlers 97%") | N/A |
| load-screen.png | Loading screen: "BANNON — LOADING… / VIPER — READY" | N/A |
| fight-00.png | Entrance ("NOW ENTERING"), ring far away, wrestlers tiny | PART — too far to judge; nothing visibly wrong |
| fight-05s.png | Camera behind a giant crowd member's head/back — fills frame | BLOCKED |
| fight-10s.png | Camera among crowd backs; ring barely visible behind | BLOCKED |
| fight-15s.png | Camera INSIDE a crowd member — giant pale-green body fills screen | BLOCKED |
| fight-20s.png | Camera inside crowd bodies — giant white/pink shapes | BLOCKED |
| fight-25s.png | Red-haired wrestler visible small mid-ring (Spinebuster prompt) | PART — small/far, looks intact at this size; nothing visibly wrong |
| fight-30s.png | Two wrestlers at distance: one on the ropes, one crouched below | PART — small/far; nothing visibly wrong (see crop) |
| fight-35s.png | One wrestler airborne (jump/dive), one on the mat | PART — small/far; airborne body looks intact; nothing visibly wrong (see crop) |
| fight-40s.png | Red-haired wrestler small at left (roll-up/pin prompt) | PART — too small to judge; nothing visibly wrong |
| fight-45s.png | Camera inside crowd — giant pink/white shapes | BLOCKED |
| fight-50s.png | Red wrestler small at left behind crowd | PART — too small to judge; nothing visibly wrong |
| fight-55s.png | Wrestlers barely visible far left behind crowd | PART — too small to judge; nothing visibly wrong |
| fight-60s.png | Red wrestler visible small mid-ring | PART — too small to judge; nothing visibly wrong |
| fight-65s.png | Camera inside crowd — giant white/yellow shapes | BLOCKED |
| fight-70s.png | Camera inside crowd bodies — giant pale shapes | BLOCKED |
| fight-75s.png | Camera among crowd backs; ring not visible | BLOCKED |

live-m1 tally: **8 BLOCKED, 8 PART, 0 VIS.** The camera blocked the view in
half the shots; in the other half the wrestlers were ~60–120 px tall and partly
occluded. No defect visible in any shot — but no shot was close enough to show
a fine defect if one existed.

### live-m2 — LIVE, Bannon vs Kage (different pairing), 60 s (fight 110.7 s, fps 2.38)

Select screen opened properly this run (menu 70.3 s, select 75 s). Roster clicks
worked: Golem clicked first (P2 → GOLEM, "LOADING MODEL…"), then Kage clicked
(P2 → KAGE). Final pairing Bannon vs Kage, confirmed by probes.

| Shot | What it shows | Wrestler defects? |
|---|---|---|
| boot-00.png | Black — page hadn't painted yet at 2 s | N/A |
| menu.png | Real menu: PLAY / QUICK FIGHT / ARENA: FIRE PIT / DIFFICULTY: VETERAN / OPPONENT: VIPER, Creation Suite grid, "2 FPS POTATO" | N/A |
| select-00.png | Select UI: BANNON vs VIPER panels, roster row (BANNON/VIPER/KAGE/BRUTUS…), arena behind UI, big white crowd shape | PART — portraits only (~60 px); 3D background shows arena, no close-up model |
| select-05s.png | Same select UI; tiny wrestler figure at bottom-left of arena view | PART — figure too small to judge |
| select-10s.png | Same select UI (pre-pick); wrestler figure at left edge of arena view | PART — figure small, partly cut off; nothing visibly wrong |
| select-pick1.png | P2 → GOLEM ("GOLEM — LOADING MODEL…"), model line "No Mercy + CAW parts-mix, CPU-rigged" | N/A (portrait only) |
| select-pick2.png | P2 → KAGE ("KAGE — LOADING MODEL…") | N/A (portrait only) |
| select-15s.png | Select UI, P2 = KAGE; giant white crowd shape in arena view | N/A (portrait only) |
| fight-00.png | KAGE entrance ("KAGE NOW ENTERING", SKIP ENTRANCES); camera between two giant white crowd shapes; tiny wrestler at bottom-left | PART — too small/far to judge |
| fight-05s.png | Camera behind giant crowd member (head + yellow shirt fill frame) | BLOCKED |
| fight-10s.png | Crowd backs fill frame | BLOCKED |
| fight-15s.png | Giant brown arm/shape across frame (camera against a crowd member) | BLOCKED |
| fight-20s.png | Bannon visible small far-left in ring; Kage not visible | PART — Bannon looks intact at this size; Kage not assessable |
| fight-25s.png | Bannon small far-left; Kage not visible | PART — same as above |
| fight-30s.png | Bannon small far-left; Kage not visible | PART — same as above |
| fight-35s.png | Bannon small far-left; Kage not visible | PART — same as above |
| fight-40s.png | Bannon small far-left (grapple); Kage not visible | PART — see crop; nothing visibly wrong |
| fight-45s.png | Bannon small far-left; Kage not visible | PART — too small to judge |
| fight-50s.png | Bannon small far-left; Kage not visible | PART — too small to judge |
| fight-55s.png | Bannon small far-left, arm raised (attack pose) | PART — see crop; nothing visibly wrong |
| fight-60s.png | Bannon barely visible behind crowd heads; Kage not visible | PART — too small to judge |

live-m2 tally: **3 BLOCKED, 10 PART, 0 VIS. Kage never clearly visible in any
shot** — his 22-mesh model got no visual coverage at all this run. Bannon
looked intact in every small view; no defect visible.

### v2-m1 — V2, Bannon vs Viper, 75 s (fight 102 s, fps 2.17)

The v2 ringside camera shows the whole ring. **All 16 fight shots show both
wrestlers.** This is the only footage in the session where the models can be
assessed at all — and still only at ~100–130 px tall.

| Shot | What it shows | Wrestler defects? |
|---|---|---|
| boot-00.png | Black — page hadn't painted yet at 2 s | N/A |
| menu.png | Real menu: ARENA: ARENA: RAW_2K (doubled label), "1 FPS POTATO", CREATE-A-SHOW / CREATE-A-ARENA buttons | N/A |
| select-00.png | Select UI, BANNON vs VIPER; both wrestlers visible small mid-arena; BRUTUS portrait blank/gold (not yet loaded) | PART — wrestlers small at distance; nothing visibly wrong (see crop) |
| select-05s.png | Select UI; Bannon figure at bottom-left of arena view; BRUTUS portrait now loaded | PART — figure small; nothing visibly wrong |
| select-10s.png | Select UI; Bannon at left edge of arena view | PART — figure small; nothing visibly wrong |
| select-15s.png | Select UI; BOTH wrestlers standing in arena (Bannon left, Viper right) | PART — best select view; see crops; nothing visibly wrong |
| fight-00.png | VIPER entrance, ring visible, referee at right; white pixelated block at ramp (see Obs. 2) | PART — wrestlers entering, small; nothing visibly wrong |
| fight-05s.png | Bannon at left in ring (orange); Viper not yet in frame | PART — Bannon small; nothing visibly wrong |
| fight-10s.png | BOTH visible: Bannon left on ropes (arms up), Viper right standing, ref between | VIS — both intact, proportioned; no stretch/clip/glitch visible |
| fight-15s.png | BOTH visible: Bannon left on ropes, Viper right in stance | VIS — both intact; nothing visibly wrong |
| fight-20s.png | Bannon leaning on ropes left, Viper mid-ring right | VIS — both intact; nothing visibly wrong |
| fight-25s.png | BOTH mid-ring: Bannon walking (back view), Viper standing | VIS — both intact; see crop; no defect visible |
| fight-30s.png | Contact: Viper mid high-kick at Bannon's head, hit sparks | VIS — kicking leg straight/proportioned, no hip/knee break; see crop; no defect visible |
| fight-35s.png | Irish-whip pose: Bannon wide lunge, Viper arm raised holding him | VIS — wide-stance leg shows no hip stretch; see crop; no defect visible |
| fight-40s.png | Clinch at left corner, both locked up | VIS — both intact; nothing visibly wrong |
| fight-45s.png | Clinch continues at corner, Bannon bent over Viper | VIS — both intact; nothing visibly wrong |
| fight-50s.png | DIVE: Viper horizontal mid-air toward Bannon on the ropes | VIS — diving body coherent, no detached limb/stretch; see crop; no defect visible |
| fight-55s.png | Bannon standing on turnbuckle, Viper down on mat | VIS — both intact; nothing visibly wrong (see crop) |
| fight-60s.png | Bannon draped over ropes, Viper prone on mat | VIS — drape fold looks natural, prone body intact; see crop; no defect visible |
| fight-65s.png | Bannon draped on ropes (legs up), Viper still down | VIS — both intact; nothing visibly wrong |
| fight-70s.png | Bannon hanging on ropes left, Viper down | VIS — both intact; nothing visibly wrong |
| fight-75s.png | Bannon crouched on turnbuckle, Viper down | VIS — both intact; nothing visibly wrong |

v2-m1 tally: **0 BLOCKED, 6 PART, 14 VIS.** The only run where the models could
be assessed — and at this resolution they look intact in every pose.

## Zoomed crops (all viewed)

| Crop | Source | What it shows | Defects? |
|---|---|---|---|
| live-m1/crops/fight-25s-crop.png | live-m1 fight-25s, 3× | Red-haired wrestler bent over (Spinebuster) | None visible; lower body occluded by ropes/crowd |
| live-m1/crops/fight-30s-crop.png | live-m1 fight-30s, 3× | Wrestler standing on ropes, one crouched below | None visible; standing figure intact, legs slightly muddled by rope overlap — not callable as a defect |
| live-m1/crops/fight-35s-crop.png | live-m1 fight-35s, 3× | Wrestler airborne, arms raised; other on mat | None visible; airborne body intact and proportioned |
| live-m1/crops/fight-40s-crop.png | live-m1 fight-40s, 3× | Red-haired wrestler at distance (roll-up) | Too small to judge; nothing visibly wrong |
| live-m2/crops/fight-20s-crop.png | live-m2 fight-20s, 4× | Bannon small far-left | Too small to judge; nothing visibly wrong |
| live-m2/crops/fight-40s-crop.png | live-m2 fight-40s, 4× | Bannon bent over in grapple, orange tiger attire | None visible; back/shoulders/arms coherent |
| live-m2/crops/fight-55s-crop.png | live-m2 fight-55s, 4× | Bannon attack pose, fist raised, torso twisted | None visible — clearest live Bannon view; shoulder/elbow look natural |
| v2-m1/crops/select-00-arena.png | v2-m1 select-00, 4× | Bannon + Viper mid-arena at distance | None visible; both intact at this size |
| v2-m1/crops/select-15s-bannon.png | v2-m1 select-15s, 4× | Bannon standing, side/back view, blond braids | None visible; torso/arms/head proportioned |
| v2-m1/crops/select-15s-viper.png | v2-m1 select-15s, 4× | Viper standing, side view, white trunks | None visible; body intact; white wrist tape reads as tape, not a defect |
| v2-m1/crops/fight-25s-crop.png | v2-m1 fight-25s, 3× | Both mid-ring, Bannon walking, Viper standing | None visible — cleanest full-body view of both |
| v2-m1/crops/fight-30s-crop.png | v2-m1 fight-30s, 3× | Viper high kick at Bannon | None visible; extended leg straight, no joint break |
| v2-m1/crops/fight-35s-crop.png | v2-m1 fight-35s, 3× | Irish whip, Bannon wide lunge | None visible; no hip stretch at full leg extension |
| v2-m1/crops/fight-50s-crop.png | v2-m1 fight-50s, 3× | Viper diving horizontal, Bannon on ropes | None visible; diving body coherent |
| v2-m1/crops/fight-55s-crop.png | v2-m1 fight-55s, 3× | Bannon on turnbuckle, Viper at corner | None visible; both intact |
| v2-m1/crops/fight-60s-crop.png | v2-m1 fight-60s, 3× | Bannon draped over ropes, Viper prone | None visible; drape fold natural, prone body intact |

## Video frames (v2 video, between the 5 s grid — transient-glitch check)

| Frame | Video time | What it shows | Defects? |
|---|---|---|---|
| v2-m1/vidframes/vf-112-crop.png | 112 s | Bannon on ropes (legs kicked out), Viper mid-ring; referee face-down on mat | None on wrestlers; ref prone (see Obs. 3) |
| v2-m1/vidframes/vf-127-crop.png | 127 s | Viper mid-kick at crouched Bannon, hit sparks | None visible |
| v2-m1/vidframes/vf-142-crop.png | 142 s | Clinch — Viper behind bent-over Bannon | None visible |
| v2-m1/vidframes/vf-157-crop.png | 157 s | Bannon draped over ropes, Viper down on mat | None visible |
| v2-m1/vidframes/vf-172-crop.png | 172 s | Bannon draped over ropes (head hanging), Viper curled on mat; ref down on apron | None on wrestlers; ref down again (see Obs. 3) |

No transient single-frame glitch (triangle explosion, one-frame stretch) appeared
in any sampled video frame.

## Non-skinning observations (NOT wrestler defects — context for the lane)

1. **LIVE fight camera is buried in the crowd.** The known flaw, confirmed: in
   live-m1 half the fight shots show no wrestler at all; the camera routinely
   clips through crowd members so giant flat body parts fill the screen. v2's
   ringside camera fixes it. This is a camera defect, not a skinning defect —
   but it is the reason live footage can't be used for diagnosis.
2. **v2 white pixelated block at the entrance ramp.** A blocky voxel-like white
   cube cluster sits at the ramp in EVERY v2 fight and select shot (e.g.
   `v2-m1/crops/fight-25s-crop.png`, top right). Looks like a broken smoke/pyro
   effect or a placeholder mesh. Environment/effect artifact, not wrestler
   skinning — but it is a visible glitch in every v2 frame.
3. **Referee spends long stretches face-down on the mat in v2** (vf-112,
   fight-55s crop, vf-172 — ref prone on the mat/apron). Either the ref gets
   knocked down and never gets up, or the ref pose is broken. The ref is a
   simple kit figure (plain white-sphere head visible in vf-142), not a rigged
   GLB wrestler.
4. **No close-up model view exists in the game.** Select screen = small portrait
   images + live arena behind the UI (the live ring preview Mars likes). No
   3D model preview, no zoom. Fine skinning inspection in-game is impossible
   at phone resolution — diagnosis must use posed close-up renders.
5. **v2 "RAW 2K" branding** on titantron/apron and "ARENA: ARENA: RAW_2K" menu
   text appears in all v2 shots. Mars already flagged this separately (no fake
   2K branding — must come off); noted here only so the catalog doesn't
   re-report it as a new find.
6. **Kage's model is structurally different:** 22 skinned meshes vs 1 for
   Bannon/Viper (same 19 mapped bones). Multi-part model — more seams to check
   in diagnosis, and it got zero visual coverage this session.
7. **Missing move clips:** ~36–41 HTTP 404s per run for `assets/moves/clips/*.jgz`
   / `*.json` (e.g. WRESTLING_CHOKESLAM_2–6, AKI_* strikes), plus `/health` and
   `clips_available.json`. Moves fall back to procedural animation when clips
   are missing.

## Harness notes (for the next play session)

- **Run 1 select failure was a harness bug, not the game:** the deploy
  harness's menu check used `bootScreen.offsetParent`, which is always null
  for `position:fixed` elements — so it declared "menu" while the boot screen
  was still at 15%, and the btnFight tap was swallowed. Fixed in
  `play_skinning.cjs` (computed-style + bounding-rect menu/select checks, with
  an `openSelect()` fallback and a real Playwright tap fallback). Runs 2–3
  opened select on the first tap. The deploy lane's `select_probe.cjs`
  independently documents the same fix.
- **v2 first attempt crashed on EADDRINUSE:** port 8937 is held by another
  lane's python server on the VM (pid 229986, not ours — left alone). Reran v2
  on port 8941.
- **SSH to the VM hangs intermittently** (tunnel stalls; commands complete
  remotely but the local client waits minutes). Launches used
  `nohup … < /dev/null > run.log 2>&1 & disown` so a hung client never kills
  the run; status was checked with fresh short SSH calls.
- VM disk fell from 9.2 G to 4.0 G free during this session (other lanes);
  this lane's VM footprint was ~95 MB. VM evidence copies were removed after
  the rsync was verified — the local copies below are the deliverable.

## What this means for diagnosis (step 2)

- In-game footage **rules out gross skinning failures** on Bannon and Viper
  (no explosions, no spaghetti limbs, no detached parts in any of 45 fight
  shots + video frames across varied poses). It **cannot rule out the fine
  defects Mars described** — those need posed close-up renders at much higher
  effective resolution than a 412 px phone frame gives.
- **Diagnose against the v2 footage**, not live: v2 is the only build where
  the models are actually visible in motion. Best single frames for
  side-by-side comparison: `v2-m1/crops/fight-25s-crop.png` (both standing),
  `v2-m1/crops/fight-30s-crop.png` (high kick), `v2-m1/crops/fight-35s-crop.png`
  (wide lunge — hip/leg extension), `v2-m1/crops/fight-50s-crop.png` (dive),
  `v2-m1/crops/select-15s-bannon.png` and `select-15s-viper.png` (standing).
- **Kage needs his own close-up pass** — zero visual coverage this session,
  and his 22-mesh structure is the most seam-heavy of the three.
- If the fine defects Mars saw don't reproduce in-game at all, check whether
  they show in the converter/rigging stage (bind-pose renders, weight maps)
  rather than in motion — the in-game evidence says the runtime skinning
  holds up at the poses sampled.

## Converter defects found by diagnosis (posed renders + FK, 2026-11-21)

The play session above rules out gross skinning failures on the DEPLOYED
fighters (BANNON/VIPER, Mixamo rigs). The defects Mars described live in
the 2K conversion pipeline — invisible at bind pose, visible in motion.
Full write-up: [DIAGNOSIS.md](sandbox://workspace/bannon-2k-skinning/DIAGNOSIS.md).

### D1 — Euler order XYZ instead of ZYX: EVERY 2K skeleton upside-down

- **What:** the converter read bone rest Eulers as XYZ (R = Rx·Ry·Rz).
  The `.mcd` rest Eulers are ZYX (R = Rz·Ry·Rx). Every 2K GLB's skeleton
  built upside-down: head joint at 0.40 m, feet at −2.07 m (FK from the
  raw `.mcd`, all six orders tested; ZYX puts the head at 1.78 m and the
  wrist within 2.3 cm of the mesh wrist, XYZ is the only order that
  inverts the spine).
- **Why nothing caught it:** the IBMs use the same wrong matrices, so
  bind skinning is identity — every bind-pose render is pixel-correct.
- **What it broke:** Blender posing (elbow flex swung the forearm
  sideways), the engine's `_aimLocal` retarget aims, the engine's height
  estimate (2.54 m for a 1.98 m mesh — PR #178's bone-span bug is this
  bug), and the Sting lane's "naive posing looks wrong" finding.
- **Fix:** `euler_zyx_to_quat` in `mcd2glb.py`. All four re-converted
  GLBs now read J_Head (0, 1.78, 0.02), J_Foot (0.19, 0.10, 0).
- **Blast radius:** EVERY 2K GLB in every repo needs re-conversion to
  pose correctly (bind renders unaffected). The four in this PR are
  done; the rest are a re-conversion wave.

### D2 — `pal > 512` guard dropped entire skins (AJ Styles)

- **What:** `mcd.py` `_parse_skin` rejected skins with a palette over
  512 bones. AJ's `610_Attire.mcd` has 525 bones and a VALID skin —
  12 of the 19 meshes in the shipped AJ GLB had NO skinning at all
  (gloves, jacket, hood, tights, kneepads, elbow pad, shoes, hair,
  combinations).
- **What it looked like:** `renders/ovn2_aj_styles_elbow90_old_full.png`
  — the gloves float detached ~0.3 m from the hands, the jacket hangs
  rigid, while the skinned body moves. The new render (same pose, same
  script) shows the gloves attached and the forearms flexed forward 90°.
- **Fix:** guard is now `pal > len(self.bones)`; new gate check A7
  (skin-complete) — the old AJ GLB fails A7 on 12/19 meshes, the new
  one passes 19/19. Blast radius: only AJ's file locally (Miz +
  Anderson verified skinned OK).

### D3 — Top-4 truncation dropped weight (all 2K GLBs)

- **What:** 2K stores up to 16 influences/vertex; the converter kept 4
  and discarded the rest (body mean 2.3%, jacket mean 7.7%, max 34%
  on single verts), deleting helper-bone influence disproportionately.
- **Fix:** parent-redistribution (dropped weight flows to the nearest
  kept ancestor). All new weight sums exactly 1.0000. Sub-visual at a
  single elbow flex; exact in the numbers.

### D4 — Engine: 2K models matched ZERO bones

- **What:** `BONE_MAP_EXACT` had no `J_` entries — a 2K model in-game
  held its T-pose bind while the procedural skeleton moved. 0 hits for
  `J_Shoulder_L`/`J_Clavicle_L` in both deployed builds.
- **Fix:** 2K candidate lists added (both HTMLs) + two bind bugs fixed
  (clavicle alias theft of `J_Shoulder`, pass-2 `neck` matching H_
  helpers). Replica bind test: 19/19 on Cody/AJ/Flair. In-game
  verification still owed (needs the VM route + a v3 deploy).

### D5 — Hair colours missing from the table (found by look-check)

- **What:** `texture_glbs.py`'s `HAIR_COLOR` had no wave-3c entries —
  re-texturing fell back to near-black and Flair came out dark-haired.
  Added ric_flair (blond), aj_styles / the_miz (dark brown),
  karl_anderson (dark brown), matching the shipped wave-3c GLBs.

## Scale — Mars's order (2026-11-21 ~09:13), verified live 2026-11-21

Ring and model scale straight from WWE 2K's code. The scale brick
(PR #178, `BANNON_SCALE_2K`) was verified in the LIVE game on both
deploys (VM Playwright probes, `scale/probe-v2/` + `scale/probe-live/`).

### What the live probe confirms (v2 + live, both `brick=true`)

| Item | 2K value | Live measurement | Verdict |
|------|----------|------------------|---------|
| Ring half (bounds) | ±2.943 m | ARENA_HALF 2.943 / ARENA_HALF_Z 2.943 | ✓ square ring |
| Deck | 5.959 × 5.959 m | 5.959 × 0.24 × 5.959 (scale 0.851/1.192) | ✓ rescaled |
| Mat | 5.959 × 5.959 m | 5.959 × 5.959 | ✓ |
| Posts | ±2.943 m, top 1.398 m above mat | (±2.943, 0.699, ±2.943), height 1.398 | ✓ moved + shortened |
| Ropes | 0.46 / 0.91 / 1.37 m, span ±2.943 | 12 runs, all at 2K heights/extents | ✓ |
| Referee | 1.80 m generic | scale ×1.0811, height 1.778 m (posed) | ✓ |
| Crowd | ×1.08 | 3000 fans, flag set, sample scales 1.02–1.07 | ✓ |
| Fighters corrected | — | **0** (BANNON/VIPER are Mixamo rigs, not 2K) | ✓ correct — nothing to correct |

Brick status live: enabled, 58 heights, ringScaled true, crowdFansScaled
3000, refScaled true (in fight). Boot is slow: brick appears at 76 s (v2)
after goto; fight at 181 s (v2) / 93 s (live).

### Mis-scaled things found live (catalog entries)

- **S1 — Cap balls float at the OLD corners (CONFIRMED LIVE).** The 4
  chrome post caps are SPHERES at (±3.35, 2.21, ±2.35) — the brick's cap
  rule only matches CylinderGeometry, so the caps stayed while the posts
  moved to ±2.943 / 1.398 m. The caps float ~0.4 m outside the posts and
  ~0.8 m above the post tops. Fix: match SphereGeometry caps too (brick
  follow-up, not this PR).
- **S2 — Ring skirt unscaled (CONFIRMED LIVE).** The skirt is still
  7.1 × 0.5 × 5.1 m at scale (1,1,1) — it overhangs the 5.96 m-square
  deck by ~0.57 m on X and sits ~0.43 m inside on Z. Fix: rescale the
  skirt with the deck (brick follow-up).
- **S3 — Post cross-section not rescaled (known brick limitation).**
  Posts are 1.398 m tall (correct) but 0.175–0.18 m in section vs 2K's
  0.246 m square. Height scaled, cross-section not.
- **S4 — Deck height / rope diameter / apron height (known brick
  limitations, documented in PR #178).** Deck top stays 0.85 m vs 2K
  1.067 m (whole ring 0.217 m too low); rope diameter stays Ø0.11 vs
  2K 0.032 (brick never sets radius); apron height stays 0.73 m vs 2K
  1.092 m.
- **S5 — Possible duplicate unscaled ring geometry.** The probe also
  found BufferGeometry deck/apron/skirt pieces at the ORIGINAL 7×5 m
  size alongside the rescaled BoxGeometry ones. Unresolved what they
  are (outline helpers? a second ring instance? physics meshes?) —
  needs a scene-graph look by the brick/arena owner. Flagged, not
  diagnosed.
- **S6 — Engine height estimate still wrong after the Euler fix.**
  With correct skeletons the bone span is 1.957 m (was 2.151 m), so
  the engine estimates 2.31 m (was 2.54 m) for a 1.98 m mesh — the
  ×1.18 padding overshoots because the 2K bone span already covers
  the full body. A 2K fighter still renders ~14% short (was 22%)
  without the brick. The brick's mesh-based correction remains
  necessary and remains correct.
- **S7 — Crowd scale right, crowd models still procedural.** The ×1.08
  rescale is live, but the fans are still low-poly capsule figures,
  not textured 2K audience models — a sourcing gap (the 13 real 2K
  crowd bodies have no public source), not a scale gap.

### Scale facts verified from the files (not the probe)

- PR #178's arena measurements ALL reproduce exactly from the 39 arena
  GLBs on disk (ring_mat 5.959×5.959×0.202, top 1.067; apron
  5.774×1.092; corner_post 0.246 section, centre ±2.943, top 2.465;
  turnbuckle outer ±2.903/inner ±2.490; rope span 4.992, Ø0.032).
- Character crowns match PR #178 within 2–4 mm (Cody 1.983/1.965, Punk
  1.976/1.952, AJ 1.988/1.972, Flair 1.976/1.969). Old vs new GLB
  heights IDENTICAL (the skin fixes don't move bind geometry).
- The normalized-rig finding holds for mods too (AJ/Flair also ~1.98 m).
  AJ/Flair billed heights used (5'11"/6'1") need source verification
  against roster data — flagged, not asserted.

## Evidence index

All under `~/workspace/bannon-2k-skinning/play/`:

- [live-m1/](sandbox://workspace/bannon-2k-skinning/play/live-m1/) — LIVE,
  Bannon vs Viper, 75 s fight: 21 screenshots, `live-m1.webm` (20 MB),
  `skin_report.json`, `run.log`, `crops/` (4 zoomed crops).
- [live-m2/](sandbox://workspace/bannon-2k-skinning/play/live-m2/) — LIVE,
  Bannon vs Kage, 60 s fight: 21 screenshots (incl. select-pick1/2),
  `live-m2.webm`, `skin_report.json`, `run.log`, `crops/` (3 zoomed crops).
- [v2-m1/](sandbox://workspace/bannon-2k-skinning/play/v2-m1/) — V2, Bannon vs
  Viper, 75 s fight: 22 screenshots, `v2-m1.webm`, `skin_report.json`,
  `run.log`, `crops/` (9 zoomed crops), `vidframes/` (5 video frames + crops).
- [play_skinning.cjs](sandbox://workspace/bannon-2k-skinning/play_skinning.cjs)
  — the harness (adapted from the deploy lane's `deploy_verify_oracle.cjs`,
  with the fixed menu/select waits).
- Total: 64 screenshots + 16 crops + 10 video-frame files + 3 videos + 3
  reports, ~107 MB.

### Diagnosis + scale evidence (added 2026-11-21)

- [DIAGNOSIS.md](sandbox://workspace/bannon-2k-skinning/DIAGNOSIS.md) —
  the three converter defects + the engine mapping fix, with proofs.
- [renders/ovn2_*](sandbox://workspace/bannon-2k-skinning/renders/) —
  12 posed renders (Cycles, 640×853): elbow90 full+close, twist90
  close, old vs new, same pose. AJ old shows the floating gloves;
  AJ new shows the correct flex + attached gloves.
- [scale/probe-v2/](sandbox://workspace/bannon-2k-skinning/scale/probe-v2/)
  — live v2 scale probe: `scale_report.json` (brick status, ring
  visuals, ref/crowd/fighter measurements), `select.png`,
  `fight-00/15s/30s.png`.
- [scale/probe-live/](sandbox://workspace/bannon-2k-skinning/scale/probe-live/)
  — same probe on the live build.
- [scale_probe.cjs](sandbox://workspace/bannon-2k-skinning/scale_probe.cjs)
  + [scale_probe_vm.cjs](sandbox://workspace/bannon-2k-skinning/scale_probe_vm.cjs)
  — the probe (local version blocked: the sandbox proxy returns
  ERR_BLOCKED_BY_CLIENT for ALL Chromium traffic; the VM variant ran).
- [bind_replica.cjs](sandbox://workspace/bannon-2k-skinning/bind_replica.cjs)
  — replica of the engine's bind (19/19 on Cody/AJ/Flair).
- [pose_deform.py](sandbox://workspace/bannon-2k-skinning/pose_deform.py)
  — LBS deform tool (superseded by the Euler fix for posing, kept as
  the FK reference implementation).
