# Bannon — All animation packs / clips to 100%: Lane 3 record — ALL MATCHES ON ALL MODELS, RENDER PROOF

**Lane:** 3 (render proof: every decoded move plays in a REAL match, on every model, stills + MP4 video).
**Date:** 2026-11-23. **Owner order:** 2026-11-22 — prove every decoded move plays in a real match, not a demo.
**Work dir:** `~/workspace/bannon-all-clips-working-show/` — `match.html` (bout driver + textured rigs),
`match-run.py` (headless bout runner), `seq/` (per-move frame sequences), `stills/`, `video/`, `matrix/`,
`bout-finn-vs-cass.json` (bout log), `coverage.json` (joint coverage).
**Companion record:** `~/workspace/bannon-all-clips-100.md` (§3 there is the decode lane's "Other banks" —
this file is the match-proof lane; it does not overwrite that section).

## 1. What "real match" means here (and what it does not)

- A worked bout driven by the in-page `__match` driver in `match.html`, using the seam rules from
  `bannon-all-clips-100/BANNON_MOVE_EXECUTION_SEAM.html`: each move fires only if its clip is in the
  verified decoded set (135 hashes), only from its own launch spot, and only onto the target state the
  move requires. Anything else is REFUSED and logged (never faked, never a generic fallback).
- Between moves the bout logs a CUT (repositioning / lockup / reset — no clip covers the climb, the
  corner walk, the grapple setup, or a neutral stance; no 2K26 stance clip is in hand in this VM).
  Cuts are logged as cuts, never presented as motion.
- Contact is MEASURED, not asserted: every sampled frame probes attacker feet → receiver torso
  (chest/hips) in world space. `CONTACT` = min distance < 0.35 m; `NEAR` = 0.35–0.80 m;
  `NO CONTACT` = > 0.80 m. Impact frame = frame of minimum distance.
- NOT decided here (no data to decide it): damage numbers, impact-frame damage, pin counts, winners,
  table-breaks. `MatchCreatorTables` is undecoded; none of that is invented. The bout log records
  receiver end-state (measured hips height) and stops there.
- NOT a demo: the demo (`bannon-models-fighting/demo.html`) plays one clip on demand. This bout plays
  the whole card in one continuous bout log with a running match clock.

## 2. Models in hand — verified on disk (not from memory)

| Model | GLB (textured, used) | Joints | Tris | Textures | Notes |
|---|---|---|---|---|---|
| Finn Bálor 2019 | `bannon-list3-work/glb-textured/finn_balor_2019.glb` | 177 | 71,927 | 12 images / 17 materials | Best rig. Attacker in the main bout. |
| Big Cass | `bannon-list3-work/glb-textured/big_cass.glb` | 175 | 90,344 | 11 images / 14 materials | Receiver in the main bout. |
| Elias | `bannon-list3-work/glb-textured/elias.glb` | 310 | 72,333 | 12 images / 19 materials | Hair chains driven (procedural lag, no clip hair tracks). |
| Enzo Amore | `bannon-list3-work/glb-textured/enzo_amore.glb` | 462 | 72,224 | 16 images / 20 materials | Hair chains driven (procedural lag, no clip hair tracks). |

- The untextured `glb/` versions (0 images, 1 white material) were NOT used: owner rule is never to
  show grey/untextured renders as finished. The textured versions carry the same joints/tris.
- Joint coverage (measured in Python from clip JSONs + GLB node names, saved as `coverage.json`):
  **100% on all four rigs for all 27 primaries** — every named clip joint (72, 63 or 25 per clip)
  exists in every rig; all four rigs contain all 166 skeleton joints. The only unmapped track in any
  clip is the no-op marker bone (`9A7CE19BAA54C278`, all-zero translation, identity rotation).
  Retarget is by joint name, so coverage does not vary by model. Elias (310) and Enzo (462) carry
  extra joints (hair etc.) beyond the 166.
- Render pipeline: three.js r160 (vendored), D-conjugation `q → (x,−y,−z,w)`, `t → (x,−y,−z)/100`,
  root motion on the fighter group, receiver `vector`-bone fix (Lane 2, in `demo.html` and copied
  into `match.html`): `vector` translation never posed, rotation = hips world orientation
  (`J_Root * J_Hips`); receiver `J_Root` translation stripped, group placed at the `J_Opponent`
  anchor + constant f0 root offset (CDS 67 cm, Stinger 1 cm, CDG 0); staging `centreBase` fix so
  wide root travel stays inside the ring posts instead of walking through the far ropes.
- Render throughput (measured, this VM, this day): headless Chromium + SwiftShader, no GPU.
  The VM was I/O-bound and dying through the night (load 22–67, 68 processes blocked on disk
  reads, 55–129k blocks/s in, free RAM ~140–190 MB); a page load that took 43 s at 03:08 UTC
  timed out at 300 s at 03:30 UTC, and the renderer crashed twice after loading (probe2c,
  render3). The VM REBOOTED at ~03:47 UTC (uptime reset, load 0.45) — after the reboot, loads
  run 11–38 s and `canvas.toDataURL` captures run ~8 s/frame at 640×360, and the full render
  job completed in one browser session without a single crash: 81 stills + 322 video frames in
  ~40 min. Per captured frame: `page.screenshot` ≈ 25 s steady-state at 640×360 (and one hung
  a full 300 s timeout, killing a run after 12 frames); `toDataURL` 81 s/frame at 1280×720,
  ~19 s/frame at 640×360 under load, ~8 s/frame after the reboot (scales with pixels).
  `MediaRecorder` + `canvas.captureStream` records ZERO frames in this headless shell
  (110-byte webm, header only), shot and non-shot mode. Full-card video (3,227 frames at every
  4th decoded frame) would take ≈ 21 h at screenshot rate — see §3 for what was actually
  completed and what is still blocked by throughput. Flag variants (`--disable-gpu-compositing`,
  `--use-gl=angle --use-angle=swiftshader-webgl`) were NOT successfully tested (the test runs
  died on port collisions with sibling lanes' servers).

## 3. MATCH RESULTS

### 3.1 Main bout — Finn Bálor 2019 (attacker) vs Big Cass (receiver), textured, `bannon_ring.glb`

Contact probe (`probe.json`, in-page `__match.probeClip()`, every decoded frame, no raster):
metric = min distance, attacker FEET → receiver torso (chest/hips). `CONTACT` < 0.35 m,
`NEAR` 0.35–0.80 m, `NO CONTACT` > 0.80 m. Feet understate strike/grapple contact (a lariat
connects with the arm, a powerbomb with the hands) — the full-limb probe (wrists/knees/elbows)
was attempted twice and both runs died to the VM (page-load timeout, then renderer crash under
load 22–63); it is NOT in hand, so strike/grapple verdicts below rest on feet + eye-check stills.
Moves with NO receiver clip show the bind-pose placeholder at the ring-centre base (end-hips
1.097 m = standing rest height) — their "min" is distance to the placeholder, NOT contact proof.

| Move | Primary clip (frames) | Feet min @ frame | Verdict | Receiver clip | Receiver ends (hips) |
|---|---|---|---|---|---|
| CX '02 | `CA07DA594AD891E8` 694f | 0.790 m @f137 | NEAR (feet; strike — arm not measured) | `7F991E71137A1CDB` | 0.131 m — down |
| Chaotic Dragon Suplex | `F20977B1BCCEDE93` 516f | 0.083 m @f445 | CONTACT | `D2F81396E38A8DE0` | 0.167 m — down |
| Coup De Grace 2 | `3F4D42E950B75DE4` 346f | 0.052 m @f223 | CONTACT | `44702D8ACFA6B6F9` (FK-evidenced) | 0.134 m — down |
| Gourdbuster + Knee Strike 2 | `E754BD598E00D16E` 351f | 0.068 m @f295 | CONTACT | `B91D4C7D3503DA74` | 0.155 m — down |
| Helluva Kick/Blue Thunder Bomb Combo | `3500F4DA73BF6AA0` 114f | 0.347 m @f85 | CONTACT (see §3.2 — primary is a VICTIM clip) | `15EF93BF9A7B1F06` | 0.169 m — down |
| Kyle Fletcher Scoop Slam | `FBE583E116C07231` 296f | 0.335 m @f140 | CONTACT | `A01BB0037108DD3D` | 0.147 m — down |
| Powerbomb H-Bomb 1 | `1145318C3C435AC2` 407f | 0.590 m @f194 | NEAR (feet; powerbomb carries with hands — not measured) | `B7C01770AB5C3D5B` | 0.124 m — down |
| Powerbomb H-Bomb 2 | `1145318C3C435AC2` 407f (shared clip) | 0.590 m @f194 | NEAR (same clip as H-Bomb 1) | `B7C01770AB5C3D5B` | 0.124 m — down |
| Standing Shooting Star Press Kamigoye | `ED974C07E0D0FCB8` 273f | 0.716 m @f110 | NEAR (see §3.2 — primary is a VICTIM clip; receiver ends standing) | `9BC5551FA59FB860` | 0.923 m — STANDING |
| Stinger Splash + Butterfly Suplex | `E0E6FC6D94613BC7` 410f | 0.134 m @f302 | CONTACT | `2AE93855CB63B874` | 0.150 m — down |
| Chaos Theory Backbreaker | `79BD9A012C630CD3` 516f | 0.083 m @f445 | CONTACT | `5AAC35E6531EBC20` | 0.167 m — down |
| Naomi's Extended Letter | `928AE40651443F59` 367f | 1.557 m @f73 | SOLO — no receiver clip | none (placeholder) | n/a |
| Overwatch | `23C05A58BD8CD64C` 446f | 0.844 m @f225 | SOLO — no receiver clip | none (placeholder) | n/a |
| Psychosurgery | `207A71EED222BA46` 549f | 1.000 m @f204 | SOLO — no receiver clip | none (placeholder) | n/a |
| Rainmaker 4 | `D30C01056FB529D4` 516f | 0.108 m @f164 | CONTACT | `DDC7C41FACB2DA74` | 0.146 m — down |
| Rainmaker 5 | `9F6EBBB6FF708200` 175f | 0.311 m @f98 | CONTACT | `69C29ECF64B57B80` | 0.269 m — down |
| Rainmaker 2 | `63002296CDB25E1F` 450f | 0.087 m @f107 | CONTACT | `445B3F7BF4CA077F` | 0.175 m — down |
| Rainmaker 3 | `0AFC3A2A6E481319` 841f | 0.358 m @f505 | SOLO — no receiver clip | none (placeholder) | n/a |
| Rainmaker | `9968B8990212A39E` 338f | 0.387 m @f143 | SOLO — no receiver clip | none (placeholder) | n/a |
| Raintrigger 2 | `EF29B2C70EA98225` 175f | 0.545 m @f68 | NEAR | `8F917FCF653C48A9` | 0.339 m — crouched |
| Raintrigger | `DBA6611925638E5A` 450f | 0.837 m @f348 | SOLO — no receiver clip | none (placeholder) | n/a |
| Remigiri | `679B08EB2BAD55E5` 261f | 1.303 m @f71 | NO CONTACT (feet) — receiver ends hips 1.617 m, i.e. HIGH, not down; pairing suspect, needs eye-check | `07F862F38237047B` | 1.617 m — HIGH |
| Resident Evil | `A3290116A15CBDCA` 826f | 0.153 m @f597 | SOLO — no receiver clip | none (placeholder) | n/a |
| Rope Walking Coup De Grace | `D58757125E448A96` 346f | 0.026 m @f223 | CONTACT (clip is payload-identical to CDG2 — not a distinct proof) | `8AADDE1B517704B1` | 0.155 m — down |
| Snap Snatch Northern Lights Bomb | `5DE1134B3E1C4B9A` 331f | 1.086 m @f90 | SOLO — no receiver clip (bomb carries with hands — not measured) | none (placeholder) | n/a |
| Threetrigger | `7C97026B17713079` 361f | 0.785 m @f193 | SOLO — no receiver clip | none (placeholder) | n/a |
| Total Karnage | `0822D1C08339EF73` 516f | 0.382 m @f244 | NEAR | `3DCEEDA81DF4F440` | 0.131 m — down |

Counts (feet metric, paired moves only, 18 moves): CONTACT 11, NEAR 6, NO CONTACT 1 (Remigiri).
9 moves have no receiver clip — solo attacker segments, contact not measurable until FK
receiver roles exist for them (seam refuses paired play for those 26/27 moves except CDG2).
Stills for all 27 (start / impact / end) are in `stills/`; videos for the three flagged moves
are in `video/` — see `stills-video-manifest.json`.

### 3.2 The three flagged defects — re-rendered after the Lane 2 receiver fix

- **Coup De Grace 2 — STOMP LANDS. The brief's premise ("stomp does NOT land on Cass in a
  faithful render") does NOT hold in the current fixed renderer.** Measured: attacker feet
  0.052 m from receiver torso centre at f223 (0.071 m from hips centre at f224 in the earlier
  fix-run probes). Eye-check of the re-rendered `cdg2_f224.png` (current `demo.html`,
  2026-11-23 01:37 run): Finn standing ON Cass's torso/hips, knees bent, feet planted — and
  the white ribbon that hung from Finn's waist in the older render is GONE. The prior lane's
  video `bannon-models-fighting/renders/cdg2-coup-de-grace.mp4` (1280×720, 87f @15fps, verified
  by extracting frames 10/43/60) shows the same dive, but it is PRE-fix: its frame 43 shows the
  tall white M_Bottoms spike rising from Cass. The textured post-fix video `video/coup-de-grace-2.mp4` (640×360, 88f @15fps, 5.87 s, H.264)
  is the proof — its frame 56 (≈ decoded f224) was extracted and eye-checked: Finn descending
  feet-first onto the downed Cass, no ribbon.
- **Chaotic Dragon Suplex — receiver no longer tears across the ring, but a residual flap
  remains.** Textured still `stills/chaotic-dragon-suplex_f445.png`: Finn draped over the downed
  Cass at centre, feet 0.083 m from torso @f445, no flap visible in that frame. The `centreBase`
  staging fix (in current `match.html`) ends the old walk-out-through-the-ropes (fix-cds group z
  reached 3.77 m, off the mat). The older post-fix `fix-cds` f420 still showed a white
  rectangular M_Bottoms flap sticking up from Cass's lower body — the fix killed the
  metres-long ribbon / stranded shorts; it did NOT eliminate the flap (converter limitation:
  shorts leg tubes rigid to the pelvis, max 4 influences). Post-fix video `video/chaotic-dragon-suplex.mp4` (640×360, 130f @15fps, 8.67 s, H.264) —
  frames 111 (≈ f444, impact) and 129 (end) extracted and eye-checked: Finn draped over the
  downed Cass, then standing over him, Cass flat on his back — the move completes cleanly, no
  tear, no flap visible at impact/end.
- **Stinger Splash + Butterfly Suplex — same story as CDS, flap CONFIRMED in the new textured
  render.** Textured still `stills/stinger-splash-butterfly-suplex_f302.png` (impact frame):
  Finn bent over the downed Cass, in contact (feet 0.134 m @f302) — but a white triangular
  M_Bottoms fin clearly sticks up from the pile at centre. Smaller than the old ribbon, still
  visible at the impact frame. Residual flap, not a tear. Post-fix video `video/stinger-splash-butterfly-suplex.mp4`
  (640×360, 104f @15fps, 6.93 s, H.264) — frame 76 (≈ f304, impact) extracted and eye-checked:
  Finn bent over the downed Cass, in contact, and the white fin IS visible sticking up from
  the pile at the impact frame, in the video as well as the still. Full-bout reel
  `video/full-bout-finn-vs-cass.mp4` concatenates the three videos (322f, 21.47 s).
- **Helluva / SSP primaries are VICTIM clips (lane 4 FK evidence):**
  - SSP primary `ED974C07E0D0FCB8` — CONFIRMED visually. Stills: f0 has Finn already DOWN on
    the mat (dark attire, centre-left) and Cass down too; f110 catches Finn mid-flip above the
    camera frame with Cass down; f272 has Finn DOWN at the right edge (dark+blue) while Cass
    (bare-chested) STANDS over him. The paired receiver ends STANDING (hips 0.923 m) — exactly
    as the probe said. Finn is the man TAKING the move, not doing it. This pairing does NOT
    play as a real-match SSP. Needs the missing flight segment `55144a000` and the true
    attacker clip.
  - Helluva primary `3500F4DA73BF6AA0` — MIXED. The render reads coherent on screen: f0 and
    f113 both show Finn kneeling over the downed Cass (legs up), contact 0.347 m @f85, receiver
    ends down (hips 0.169 m). But lane 4's FK evidence says the clip is the victim's track, so
    it is NOT accepted here as attacker proof. Needs the missing slot-0 segment `42215a000`.
- **Remigiri — FAILS as a complete move in this pairing.** Feet min 1.303 m (NO CONTACT);
  stills: f71 has Finn inverted mid-flip high above the mat while Cass stands on the top
  turnbuckle; f260 (end) has Finn STANDING upright at the corner and Cass still perched on the
  turnbuckle (receiver ends hips 1.617 m — up on the ropes, not down). The receiver clip is not
  the victim of this segment; the impact lives in the missing slot-0 segment `39963b010`.

### 3.3 Model matrix — Elias, Enzo, Cass as attacker / receiver

Joint coverage is 100% on all four rigs for all 27 primaries (`coverage.json` — every named
clip joint exists in every rig; all four rigs contain all 166 skeleton joints). Rendered
matrix stills (impact frame, textured) in `matrix/` — see `matrix-run.py` log
`_profile/matrix.log`:
- CDG2 @f223: Elias-vs-Cass, Enzo-vs-Cass, Cass-vs-Finn, Finn-vs-Elias, Finn-vs-Enzo
- Rainmaker @f143: Elias-vs-Cass, Enzo-vs-Cass, Cass-vs-Finn
All 8 rendered, 0 page errors, 72/1 tracks mapped in every combo (same clip, same mapping).
Eye-checked: Elias dives feet-first onto the downed Cass (long hair, red top — the 310-joint
rig plays it clean); Cass dives onto the downed Finn (the big man as attacker works); Enzo's
Rainmaker lariat connects into Cass's face (the 462-joint rig plays it clean). One matrix
defect caught and fixed during the run: the first matrix pass used the long rig names
(`big_cass`, `finn_balor_2019`) in the URL, which `match.html` silently ignores (it only
accepts `finn`/`cass`/`elias`/`enzo`) — the Cass-vs-Finn combo rendered as a byte-identical
Finn-vs-Cass duplicate (same sha256). That file was deleted and the combo re-rendered with the
correct short names; the other four first-pass files were verified byte-identical to their
correct re-renders and the misnamed duplicates removed.

### 3.4 Refusals (the bout refusing is itself proof)

All 11 refusal triggers fired through `__match.trigger()` in the bout (recorded in
`stills-video-manifest.json` → `refusals`, and in `_profile/render5.log`):
- 8 defs-only — Middle Rope Bomaye, Military Press GTS, Project Angle, Sacred Silence,
  Saiba Express, Sandie Driver 3, Standing Lawn Dart, Switchblade Combo: "needs decode — no
  clips exist for this move in either pack; refused, never faked".
- Wrong-spot — Raintrigger (from top rope): "launch-spot gate: launches from top_rope but
  bout spot is standing; refused, no fallback".
- Not in hand — Reach - Chop (clip 4662): "clip 4662 JSON is not on disk in this VM
  (repo-only, PR #353) — cannot re-render here". Its live-in-a-match status stands on the
  prior record only, not on this run.
- Not in hand — VPW2 Frog Splash 0x2FED: "VPW2 clips are position-pose JSON, not 2K26 quat
  clips — needs a VPW2 position->rig IK retarget build".
The bout log `bout-finn-vs-cass.json` holds the 27 fired decoded triggers (all `ok: true`,
gate `fired`) plus 17 cut entries (lockups, corner climbs, resets — logged as cuts, never
presented as motion). Note: refusal records are in the manifest, not in the bout log's
`entries` array — the harness returns them without appending; the manifest is the record.

### 3.5 NOT in hand — cannot be tested in this VM (do not invent)

- **80 stock GLBs / 936 charIds:** repo-only (PR #358–367 stream). No Bannon repo checkout on disk
  in this VM; no stock-character GLB directory exists here. `bannon-2k26-extract-batch/glb/` holds
  26 files (attire pieces + the same 4 fighters), not the 80 stock characters. 0 of 80 testable here.
- **Tarzanian Devil (Tarzan Duran, 5'9" / 196 lb, JCW):** NOT in hand in this VM — no GLB, no
  rig, no clip on disk here, so nothing of his was rendered, substituted, or faked. What IS verified
  (2026-11-22 lane, `~/memory/people/tarzanian-devil.md`): he IS canon roster in Bannon
  (id `tarzanian_devil`, Agents of Chaos, selectable since 2026-08-01, roster 120→121, in
  `roster_movesets.json`'s 121 characters) and NOT in Western Heart; source is the user's private
  repo `mhvnsnt/AshLanev2`. Only one model file is in hand in the repo:
  `tarzanian_devil_attire01.glb` ("Attire 2", 9.6 MB, **52-joint Mixamo-style rig, no embedded
  animations**) — Attire 1 (red) is NOT found. His rig is NOT the universal 2K26 rig (166 joints),
  so the 2K26 clips in this lane cannot play on him until the owner-ordered re-rig is done. His
  finisher Jungle Juice + signature Tiger Feint Kick are wired as live button-press moves
  (Jungle Juice receiver only 18/66 coverage); Wild Swanton + Misdirection Rana are names only —
  no clips; TZ Scoop Slam / TZ Tilt Whirl Slam attacker halves are a buggy 17-second reel needing
  re-cut. His guest-star wiring is workspace-only, NOT landed / merged / deployed. His lane has
  NOT landed him in any shippable way — and in this VM he cannot be tested at all.
- **Chop (clip 4662, 'Reach - Chop'):** the only clip live in a real match per the prior record —
  but its JSON is NOT on disk in this VM (repo-only, PR #353). It was trigger-attempted in the bout
  and refused ("not in hand"); its live status stands on the prior record, not on this run.
- **15 VPW2 clips:** decoded + verified (lane 3 decodes) but NOT playable in this renderer: VPW2
  JSON is position-pose (`{dur, keys[].pose}` of joint positions), not 2K26 quaternion clips.
  Playing them needs a VPW2 position→rig IK retarget build, which does not exist. Trigger-attempted
  (Frog Splash 0x2FED) and refused with that reason.
- **97 landed 2K26 clips / 150 baked clips (PR #352):** repo-only, not on disk here; not rendered.
- **8 defs-only moves:** no clips exist in either pack; trigger-attempted, refused, never faked.

---

# Lane 2 record — EXTRACT ALL ANIMATION PACKS/CLIPS 100% + FIX PAIRING (appended 2026-11-23)

**Lane:** 2. **Owner order:** 2026-11-22 — get every animation clip extracted and working, not just the chop (clip 4662, the only live move); every animation from every game, working perfectly on all rigs/models universally, wired up, merged to main, on the deployable testable build.
**Note on this file:** the parent task named this file for Lane 2 section 2, but Lane 3 created it first for the match-proof record (§1–3.5 above). This Lane 2 record is appended below without touching Lane 3's sections. Lane 2's working directory is `~/workspace/bannon-all-clips-100/` (bricks, tests, audits, manifests). Prior consolidated record: `~/workspace/bannon-all-clips-100.md` + `~/workspace/bannon-all-clips-100/inventory.md`, `other-banks.md`, `mod-verify-land.md`, `wiring-proof.md`.

## L2.1 Counts per bank

| Bank | Extracted / verified | Total in bank | Status |
|---|---|---|---|
| VPW2 | **6,291 / 6,291** converted + verified (0 failed) | 6,291 | DONE — incl. all 1,101 moveset-used |
| Mod packs (Dexter + Golden Modders) | **135 unique clips** verified present + finite (137 registry rows, 2 shared hashes) | 137 rows | VERIFIED — not re-decoded |
| 2K26 port packs (.clips in bannon-mods zips) | **30 unique banks decoded — 1,221 entries, 0 skipped, 1,207 clip JSONs on disk (1,173 unique hashes), 2.0 GB** | 1,221 entries | DECODED 2026-11-23 (see L2.4) |
| 2K26 main banks | 97 clips landed (26 motions, 71.1 MB); 932 verified moves (see discrepancy note) | 4,829 clip records in 26 banks; 5,890 bank rows never extracted | BLOCKED — needs owner 2K26 install + Aurora CAK Foundry v1.7.5 (Windows) |
| 2K26 baked clips | 150 baked clips | 150 | In hand (prior lanes) |
| 2K19 | 973 clips already in Bannon format (prior measured, not re-counted) | 973 | In hand; PAC unpacker missing for the 285 MB packs |
| TNA iMPACT! (PS2) | 0 decoded | 5 ANIM WADs in hand | BLOCKED — no WAD/anim decoder exists |
| Def Jam FFNY | 0 decoded | 450 `.orl` motion files in repo + EAGL spec | BLOCKED — no `.orl`→Bannon decoder ("HOLD FOR RE") |
| KoC2 | 0 | MVS bitstream | BLOCKED — MVS uncracked |
| Wrestling Empire | 0 | — | BLOCKED — no WE clip bank exists anywhere; Unity Animator→Bannon pipeline not built |
| Tekken King | 0 re-extracted | 1 `.tkmvst`, 15.7 MB, 2,787 moves | BLOCKED — artifact download needs GitHub auth (401 anonymous); then re-extract `--compression none` |
| Tekken Bryan/Heihachi/Jin/Yoshimitsu | 0 | — | BLOCKED — behind King |

**2K26 verified-moves discrepancy (unresolved, quote with file):** `linkage-index.json` says 932 verified moves; `assets/moves/2k26/animit-coverage.json` on `muse/web-upgrade` says 838 verified moves (move_map) and 11,372 clip_map rows vs 11,343 parsed elsewhere. The two files disagree — do not quote a single number without naming the file.

**2K26 motionarea (sibling lane, verified):** 78 banks, 19,630 entries, 5,815,426 samples (`bannon-2k26-extract-batch/motionarea-mega/bank-checks.json`); 382,477 total frames verified = 106.24 min @60fps, 12 dup hashes (`motionarea/verification-report-motionarea.json`).

## L2.2 VPW2 — complete

- **6,291/6,291** in `~/workspace/bannon-big-batch/vpw2/clips/` + `vpw2-manifest.json` (3,629 converted + 2,662 verified-existing). Two sibling batch runs raced into the same directory; the one "fail" in the other run's manifest (VPW2_2BCB) was a torn read during a concurrent write — this lane independently re-verified 2BCB in both batch dirs: PASS (88f, max bone dev 0.000119 m, min foot 0.0879 m, 0 nonfinite), poses identical across runs. Verdict stands: 6,291/6,291. **Do not re-run the conversion** — a third writer would race again. The race also corrupted the checkpoint `vpw2-manifest-partial.json` (truncated mid-write at char 319,655); it is quarantined at `bannon-all-clips-100/vpw2-manifest-partial-CORRUPT-2026-11-23.json` as evidence. `/tmp` was 100% full during this work — do not use it for anything durable.
- **Moveset-used union = 1,101 exactly** (union of attacker `file_id` across all 98 wrestlers in western-heart `decoded_movesets.json`, 14,118 total moves, 10,765 linked). Saved to `vpw2-moveset-used-attacker.json`. All 1,101 are in the converted+verified set. Per-wrestler used: min 52, max 122, sum 9,299 rows.
- **Receiver rule PROVEN:** `recv_file_id == file_id + 1` for 58/58 recv moves in Bannon `assets/moves/vpw2/dr_jr.json` (clips_used 106, moves_linked 119, moves_total 152, moves_with_recv 58). Receiver clips are UNNAMED in `editmoveid.s` (verified: 2C26, 22ED, 2FEE, 2D71, 2F57 all name None). Full 98-wrestler receiver union still needs the 98 enriched Bannon moveset files (not fetched — 98 MCP calls too slow; next step).
- **Pin clips FOUND (VPW2)** — 12 distinct file_ids across 107 move rows: 2D5C Undertaker Pin, 24FC Roll Forward Pin, 30B6 Sunset Flip Pin, 2E1C La Magistral, 245A Powerbomb Pin, 2844 Ground Abdominal Stretch Pin, 3109 Roll Backward Pin, 2506 Roll Backward Pin, 2810 Forward Rolling Pin, 2B13 La Magistral (counter), 2D66 La Magistral (downed-head). **Submission-hold clips FOUND** — 55 distinct attacker file_ids across 6 categories (649 move rows): Downed Legs Submission Face Down 8, Face Up 15, Downed Head Face Up 15, Sitting Head Face Down 3, Downed Head Face Down 7, Sitting Head Face Up 7. Examples: Camel Clutch 2D70, Boston Crab 2F56, Ankle Lock 2F8C, Figure 4 Leg Lock 2F12. Both saved in `vpw2-pin-submission.json`. These are the top unlocks for Story Mode (pin + submission hold now exist as real clips).
- **Locomotion scan** (`vpw2_locomotion_scan.py`, `vpw2-locomotion.json`, all 1,478 system NPYs, read-only): 140 idle-candidates, 374 walk, 763 run (raw speed classes over-count — most "run" are short impacts/falls, not loops). Refined loop filter (frames ≥24, OM-y 30–55, path ≥100, net/path ≥0.8): **20 run-loop candidates**; strongest loop closure: **0x2011–0x2018 family (24f, speed 19.13/f, closure mean 3.7 u10 ≈ 1.3°, max 19.0)** and 0x2015/0x2016 (closure 11.7/35). **Tight idle set: 38 clips** (frames ≥10, pelvis rotvar ≤1.0), incl. 0x1A90–0x1A9E family and 1A92 stance. **NO walk loop found**: relaxed walk filter returned 0; only 5 walk-speed straight-travel clips exist (best 0x1F79, 16f, OM-y 41–44, speed 7.33, straight 0.95 — needs eye-check, not proven). Waiting Stance fids: 3124–3128 (5); Combo Stance: 2BF7, 2BFD, 2C03, 2C0F, 2C15; Run Evasion: 2ADD (1). **Stance correction: 1A92 is 10 frames, not 13** (NPY shape (10,26,3); the prior lane's "13f" was wrong; manifest also says 10).
- **Strike/slam library counts** from moveset categories (top): Front Strong Grapple 557, Front Weak Grapple B 534, Standing Taunt 489, Weak Running Strike 438, Back Corner Grapple 410, Back Weak Grapple 397, Running Downed Strike 392, Back Strong Grapple 364, Front Weak Grapple A 321, Irish Whip Grapple 321, Strong Striking 313.

## L2.3 Mod packs — verified, not re-decoded

- `~/workspace/bannon-modded-move-packs/decoded/`: **136 JSON files = 135 unique clip JSONs + `clips-manifest.json`**. `decoded/raw/` holds the same 135 clips (the one extra entry there is its own `manifest.json`, not a clip). Spot-checked 3 files (first/middle/last): 0 non-finite values; frames 311 and 456 on the two clip files. `DECODE_REPORT.md`: "all 137 clips decoded (135 unique files), verified, FK-checked, landed in `decoded/`" — 137/137 decoded, 0 skipped, exactBitConsumption true, via Bannon's vendored K26Decode (MIT-licensed AnimIT K26 decoder) with owner approval 2026-11-22. **Do not re-decode.**
- Key clip hashes: CDG2 attacker 3F4D42E950B75DE4 (346f, 73 tracks) / receiver 44702D8ACFA6B6F9 (268f); CDS slot 3 attacker C239B878CC95726E (561f) / slot 0 attacker F20977B1BCCEDE93 (516f) / receiver D2F81396E38A8DE0 (501f) / slot 1 attacker 0B92C15F0B5CC4A5 / receiver ABFA8D6761EF8976; Stinger slot 1 attacker E0E6FC6D94613BC7 (410f) / receiver 2AE93855CB63B874 / slot 25 attacker 8747AFF0872088DF (287f) / receiver D0E4B9E792E0E40C (287f).

## L2.4 2K26 port packs (.clips in bannon-mods zips) — counted for the first time

- **30 unique `.clips` banks** (32 zip entries — the golden-modders weapon pack lists the same 2 banks twice, Manual Install + Slightly Easier Install, identical sizes, so 2 are exact duplicates). The 5 misnamed `.zip` files that are actually RAR v5 (eras-2k26-b4g, og-elimination-chamber-fixed, tlc-2009-ses, wrestlemania-20, wrestlemania-42-heisenfick) contain **0** `.clips` entries. Prior lane's figure was 28 banks — the +2 is the golden-modders move-weapon pack, newly counted.
- All 30 banks pass `K26Decode --clipbankcheck`: **ok:true, exactBitConsumption:true** — **1,221 entries, 749,840 samples** total. Per pack: EliasPorts 10 banks / 75 entries; EnzoAndCassPorts 12 / 113; FinnBalorEntrancePort 5 / 37; golden-modders-move-weapon-pack 2 / 974 (MotionArea_26000_26500: 769 entries / 303,580 samples; MotionArea_40900_41000: 205 / 82,242); too-cool-victory 1 / 16. Banks extracted to `portpack-banks/`, check JSONs in `portpack-checks/`, manifest in `portpack-banks-manifest.json`.
- **Decode to JSON: DONE 2026-11-23 02:56:35 UTC.** All 30 banks decoded with the vendored K26Decode binary (`portpack-decode-all.sh`, log `portpack-decode.log`): **1,221 entries, 0 skipped**, into `portpack-decoded/` (2.0 GB). On-disk result: **1,207 clip JSON files + 30 `manifest.json` files**. All 1,207 clip JSONs parse and have integer frames + non-empty bones (0 malformed); 5/5 random finite spot-checks pass (0 non-finite). Reconciliation: 1,207 files vs 1,221 entries because **14 entries in the golden MotionArea_26000_26500 bank share a hash with another entry in the same bank** (769 entries → 755 files there; every other bank is files == entries exactly), and **34 clip hashes appear in 2 bank dirs** (same clip ported in two packs) — **1,173 unique clip hashes** overall. These are decoded 2K26 quaternion clips, ready to run through the `toBannonClip` brick (L2.8) to become Bannon clips; that conversion is the next step, not yet run.
- Note: these port packs are a separate reservoir from the 137 decoded mod-pack clips (L2.3), which came from `banks/all-137.clips` (Dexter + Golden Modders move packs).

## L2.5 2K26 main banks — still the big gap

- `assets/moves/2k26/animit-coverage.json` on `muse/web-upgrade`: clip_map rows 11,372; convertible yes 5,263 / no 6,100 / partial 9; by_block_reason **bank-not-extracted 5,890**; library moves 8,321; verified moves 838 (move_map). The 5,890 unextracted rows are the block: they need the `.cak` files opened, which needs **Aurora CAK Foundry v1.7.5 on Windows + the owner's 2K26 install**. No fake extraction was done.
- What IS live: ring kit (PR #351) and the chop clip (PR #353) on main; 97 clips landed (26 motions, 71.1 MB) via `tools/show-mode-play/bricks/270_clips2k26.js` (v1.0.0, 166 joints, tracks keyed by FNV-1a-64 hash).
- The "zero 2K26 data live" line is retired (owner direction) — do not repeat it.

## L2.6 Other banks — blockers confirmed live 2026-11-23

- **2K19:** 973 clips already in Bannon format (prior measured, not re-counted). Blocker: PAC unpacker is only a `.pyc` on another machine; the 285 MB packs are not decodable here. PR #148 root motion still open.
- **TNA iMPACT! (PS2):** 5 ANIM WADs confirmed on disk at `bannon-tna-impact-ps2/staging/teardown/tna-impact/extracted/iso/DATA/ANIM/`: ACROANIM.WAD (346,544 B), BASEANIM.WAD (7,485,760 B), BRAWANIM.WAD (404,384 B), GRAPANIM.WAD, SPOOLED.WAD. Blocker: no WAD/anim decoder exists. (The 3.5 GB PS2 rar is PR #1818; owner order: get it onto GitHub in 100 MB pieces — VM-hosted / Release-split, owner does not care which.)
- **Def Jam FFNY:** 450 `.orl` motion files in repo + EAGL spec in hand. Blocker: no `.orl`→Bannon decoder exists ("HOLD FOR RE"). Local workspace holds only the Def Jam Vendetta recomp source (0 `.orl` files locally).
- **KoC2:** MVS bitstream uncracked — 0 clips. Exact blocker + 3 routes are in `other-banks.md` §4.
- **Wrestling Empire:** no WE clip bank exists anywhere; Unity Animator→Bannon pipeline not built. 0 clips.
- **Tekken King:** PR #1803 **MERGED** — re-verified live 2026-11-23: state closed, merged true, merged_at 2026-11-22T16:58:20Z (11:58am ET, by mhvnsnt), checks success. The King `.tkmvst` (15.7 MB, 2,787 moves, TKM21.0, CRC32 ok, sha256 613826d7…) lives ONLY as a GitHub Actions artifact (run 44858568891, artifact `king-tkmvst` 13.7 MB), NOT in the repo and NOT in a release. Blocker: anonymous download returns **401** — needs GitHub auth; no artifact-download tool in the MCP connector. Artifact expires ~2027-02-19 (90-day default, no retention-days set) — durable home still undecided. After download, re-extract with `--compression none` (the extracted `.tkmvst` is LZ4 type 1 and `tkmvst_to_wh.py` refuses it). Bryan is next (expected code `bry`, unverified), then Heihachi, Jin, Yoshimitsu. Generalisation also needs a durable-home step before running Bryan and a PR-event trigger (`workflow_dispatch` returns 403).

## L2.7 Pairing — fixed with real 2K26 data (brick tested 20/20)

The brief's diagnosis was partly wrong; the fixes below are what the data actually proves. Full audit: `pairing_fk_audit.py` + `pairing-fk-audit.json` (numpy FK replicating `bannon-models-fighting/demo.html` semantics exactly; validated against the live demo's own probes to 0.001 m). Deliverable: `BANNON_PAIRED_PLAY_FIX.js` (pure JS, no DOM/three), test `test-paired-play-fix.js` — **20/20 PASS**.

- **Cross-slot pairing was wrong (the 4.2 m bug).** The demo paired slot-3 attacker (56168a000, 561f) with slot-0 receiver (56066b000). Clip-space root distance: mean **4.71 m**, max 8.15 m, f_last 6.80 m — reproduces the brief's "4.2 m away". Fix: **same-slot only**. Correct pairs: CDS slot 0 = 56066a000 (516f) + 56066b000 (501f); slot 1 = 51515a000 (278f) + 51515b000 (278f). Same-slot pairs stay in grapple range: CDS slot 0 mean 1.04 m (max 2.55), slot 1 mean 1.13 m (max 1.94), Stinger slot 25 mean 1.70 m (max 1.98), Stinger slot 1 mean 1.74 m. **CDS slot 3 has NO receiver in the pack** — no `60213_3_1_0` adef, no `56168b000` clip file (adefs read from the dexter zip: slots 0,1,2,3,4,80; receiver adefs exist for 0,1,2,4,80 but not 3). `resolvePair()` returns `{ok:false, reason:'no-receiver-in-pack'}` for it — refuse, do not fake a receiver.
- **Stinger needs two slots chained.** Slot 25 is the splash approach (matY 150.6 cm, attacker 8747AFF0872088DF 287f + receiver D0E4B9E792E0E40C 287f) chaining to slot 1 (the suplex, 50200a/b000, 410f). The demo plays only slot 1, so there is no run-up.
- **Receiver root-Y fix (the "133 cm below mat" bug).** The demo strips receiver J_Root translation entirely. CDS receiver f289: root Y −112.0 cm vs f0 → feet **−0.89 m under mat** (20 frames, worst f289, hips y 0.01). Stinger f210: root Y −131.6 cm vs f0 → feet −0.74 m. Fix: strip X/Z, **KEEP Y relative to f0** — CDS worst foot becomes **+0.23 m**, Stinger **+0.57 m** (asserted in the node test).
- **Teleports are almost purely VERTICAL (Y).** CDS f338 Δ[−0.3, −110.0, +6.1], f402 Δ[+1.1, +68.6, −2.3]; Stinger f210 ΔY −32.7, f211 ΔY −53.2; CDG2 f175 Δ[−0.2, −66.7, −16.3], f225 Δ[+0.5, +94.7, −0.4]. XZ ≤16.3 cm. Re-basing X/Z does nothing; the fix is a ±2-frame cosine blend of the GROUP path across cuts (presentation smoothing only; authored heights kept). Test: CDS max 1-frame group step 1.10 m → 0.28 m; CDG2 0.95 → 0.29; Stinger 0.53 → 0.34.
- **'Vector' was ALREADY skipped — the brief's stated cause is stale.** Current `bannon-models-fighting/demo.html` `applyPose` `continue`s on 'vector' (and `bannon-modded-move-packs/demo.html` SKIP_JOINTS includes 'vector'). Measured: CDG2 attacker vector max 1-frame jump 99.8 cm, max deviation 270.5 cm; rotation differs from J_Root by up to ~179 deg. The live CDS/Stinger failures are the items above, not vector. The rule is recorded in the brick (`vectorRule()`) so it never regresses.
- **J_Opponent presence map (proven per clip):** exists ONLY in CDG2 (45139a000 + 45000b050, 346/346 and 268/268 non-null t), Stinger slot 25 (42208a025/b025, 287/287), CDS slots 4/80 (33980a010/a080). ABSENT in CDS slots 0/1/2/3 and Stinger slot 1 — where absent, the demo's anchor silently falls back to the attacker root (rest identity under J_Root). The brick's `PAIRING_TABLE` records the anchor mode per move/slot so the fallback is explicit, not silent.
- **Adefs contain NO spatial slot transform.** `groups: []` in all adefs read. Usable adef data = clip bracket, frame count, start offset, speed, events. Spatial pairing authority = J_Opponent track + receiver f0 root offset, NOT adef. (CDG2 adef receiver events at f223–226 corroborate the impact frame below.)
- **CDG2 in the CURRENT demo is clean.** f345 attacker group (0.976, 0.01, −0.178), 1.35 m from receiver, at mat level — NOT 4.2 m / 133 cm below mat. The brief's CDG2 numbers describe the OLD demo (pre-matY). Tail f225+ is playable recovery, not broken. Spawn offsets: CDG2 [0,0,0]; CDS [−6.31, 0, 66.98] cm (root distance constant 0.673 m); Stinger [−0.02, 0, −1.05] cm (root distance constant 0.011 m). J_Opponent f0: CDG2 [7.65, 133, −302.91] cm (3.03 m); Stinger slot 25 ±150.55 cm y mirrored attacker/receiver.
- **CDS out-of-ring (current staging):** 25 attacker frames (f271–285, f372–381), 49 receiver frames; probe f280 attacker group z 2.41 (an earlier probe said 3.77 — staging already improved it). Ring clamp (±3.35/±2.35) bounds it to 0.
- **Clip-driven impact timing:** CDG2 impact = **f223** (feet-to-torso first <0.15 m at f223, min 0.141 m at f226; series f205–230 falls monotonically 2.226 → 0.146; adef receiver events at f223–226 AGREE). The sfx event at f274 is 51 frames / 0.85 s late (feet-to-torso at f274 = 0.989 m) — never use it for damage. Feet cross mat level f213–214 (separate fact, not impact). CDS throw impact: receiver hips y <0.25 m first at f402 (at the cut — flagged, re-derive after blending); pre-tail min feet-to-torso f236 (0.526 m, not contact — it's a suplex). Stinger splash contact f210 (0.273 m, pre-tail min).
- **Brick API** (`BANNON_PAIRED_PLAY_FIX.js`): `PAIRING_TABLE` (per move/slot: attacker/receiver hashes, anchor mode, spawn offset, teleports, impactFrame, lastGoodFrame, matY), `resolvePair()`, `receiverGroupY()` (keep-Y rule), `blendAcrossCuts()` (±2f cosine ease, bit-exact outside windows), `maxStep()`, `impactFrameFromFK()`, `ringClamp()`, `vectorRule()`. Landing target: the paired-play consumer in the demo / engine — do NOT edit `bannon-models-fighting/demo.html` (a sibling receiver-tear-fix lane owns it and is actively rendering there).

## L2.8 toBannonClip retarget — fixed (brick tested 12/12)

The stub in `tools/show-mode-play/bricks/270_clips2k26.js` (and the copy in `tools/bricks-2k26/BANNON_CLIPS2K26.html`) returns `{ok:false, reason:'retarget-pending'}`. The replacement is `BANNON_TOBANNONCLIP_FIX.js`, test `test-tobannonclip-fix.js` — **12/12 PASS** against the real CDG2 clip (3F4D42E950B75DE4), `skeleton_ref_26.json`, and the demo's own probe.

- **Method (demo-faithful FK):** rest pose from `skeleton_ref_26.json` (166 joints, parent + transform [tx,ty,tz,rx,ry,rz], cm + radians); translation EXACT vs Finn/Cass GLB rest under D=diag(1,−1,−1) (J_Hips [0,−108.703,0] cm == GLB 1.087 m); Euler order ZYX (q=qz*qy*qx), error 0.0 on J_Hips, J_Leg_L, J_Shoulder_L vs GLB rest quats. Clip t = offset from rest (cm), q = absolute local [w,x,y,z]. Sparse tracks densified the demo's way (hold last non-null, never snap to rest). Skips vector/J_Dock/J_Opponent/J_Cam*/J_anim_origin.
- **Output:** Bannon clip `{dur, keys:[{t, pose:{18 joints}}]}` (AKI schema), root-relative, metres, Bannon space (forward +X, up +Y, left +Z) via skeleton→three (x,−y,−z)/100 → Bannon (z,y,−x); rootMotion returned separately (relative to f0); matY derived the demo's way (mode of root Y over last 25%: CDG2 1.3332 m).
- **Test results:** 346 keys, dur 346/60; 0 non-finite; bone rigidity max dev **5.33e-16 m** (every true parent-child bone exactly rigid; J_Root→J_Hips is excluded by design — it is the authored pelvis translation, dev 1.087 m = exactly the rest length, i.e. the pelvis sits AT the root f175–224 during the dive); matY 1.3332; **FK reconstructs the demo's probe group positions to worst error 0.0002 m** at f207 over 7 probe frames (f60/f175/f190/f207/f224/f250/f345); landing feet world height 0.093 m at f224 (matches the audit); empty clip fails closed.
- **Corrections found by the test:** the Bannon joint count is **18, not 19** (the "19" in the AKI docs is a miscount: pelvis/spineLow/spineMid/chest/neck/head/shL/shR/elL/elR/haL/haR/hipL/hipR/knL/knR/ftL/ftR = 18). The dive segment legitimately puts the pelvis AT the root (pelvis y 0.0, f175–224 — the 2K26 root rides at the pelvis during a dive) and the feet up to 0.95 m below the root while the root is 1.35 m up (world feet stay above the mat). Test bounds are the dive-aware ones.
- **One flagged uncertainty:** three→Bannon rotation is a rigid −90° about Y (preserves all distances); its FACING is unverified pending an engine render check — the probe cross-check validates positions, not facing.
- **Landing target:** `tools/show-mode-play/bricks/270_clips2k26.js` (main) + `tools/bricks-2k26/BANNON_CLIPS2K26.html`. No repo write made from this lane (no git auth in sandbox for git; bricks are workspace drop-ins with exact landing paths). Owner instruction 2026-11-22 (MEMORY.md): start landing ALL of it, merged cleanly, actually in the playable game; as long as it merges cleanly, land it, do not hold it back for owner re-review.

## L2.9 Move-execution seam — PR #130 (still open, not landable from this lane)

PR #130 (Bannon) — **OPEN, not merged**, head `muse/m5-physics-seam`, base `muse/w5-northstars-wiring`, updated 2026-11-19T23:26:05Z. Title "M5: move-execution seam — wired moves play with Bannon physics". Stacked on #117; body says no merge until Mars reviews; UE compile + native ctest still blocked. The seam is a UE/C++ PR — it cannot be landed from this lane. The JS pairing (§L2.7) and retarget (§L2.8) bricks are the landable side. (The seam rules are already being consumed by Lane 3's bout driver in `bannon-all-clips-100/BANNON_MOVE_EXECUTION_SEAM.html`.)

## L2.10 What plays now

- **Paired moves fixed in the brick (not yet landed in the demo/engine):** Coup De Grace 2 (impact f223, clean in current demo), Chaotic Dragon Suplex slots 0 and 1 (slot 3 refused — no receiver in pack), Stinger Splash + Butterfly Suplex (slot 25 approach → slot 1 suplex chain). What still tears the receiver in the LIVE demo is the demo's own code, not the brick — the brick is the fix, awaiting landing.
- **Locomotion:** 38 tight idle clips + 20 run-loop candidates identified from VPW2 (best: 0x2011–0x2018 family); no walk loop proven yet (best candidate 0x1F79 needs eye-check). VPW2 clips are position-pose JSON, not 2K26 quaternion clips — playing them needs a VPW2 position→rig IK retarget build, which does not exist yet (Lane 3 confirmed: Frog Splash 0x2FED trigger-attempted and refused for exactly this reason).
- **Strike/slam library:** VPW2 moveset categories counted (§L2.2); the clips themselves are in the 6,291 converted set.
- **Pin + submission (Story Mode top unlocks):** 12 pin clips + 55 submission-hold clips found in VPW2 (§L2.2). No 2K26 pin/submission clip was found in this lane — the VPW2 ones are the unlock.
- **Dive + submission gaps:** dive clips exist in the mod packs (CDG2 is a top-rope dive); the submission-clip gap is closed for VPW2 (55 clips) and still open for 2K26 (no poseHold/poseSub clip in the decoded set).

## L2.11 Blockers — in plain words

1. **2K26 main bank (5,890 rows):** need the owner's WWE 2K26 install on a Windows machine, plus Aurora CAK Foundry v1.7.5, to open the `.cak` files. Without that, those rows cannot be extracted. No workaround was faked.
2. **Tekken King artifact:** need a GitHub login (or a token with artifact-download scope) to download the `king-tkmvst` artifact from run 44858568891 — anonymous download returns 401. Then re-extract with `--compression none`. Expires ~2027-02-19.
3. **TNA:** need someone to write a PS2 ANIM WAD decoder (5 WADs in hand, 7.5 MB BASEANIM etc.). No decoder exists.
4. **Def Jam:** need someone to write a `.orl`→Bannon decoder (450 files in repo + EAGL spec in hand). Marked "HOLD FOR RE".
5. **KoC2:** need the MVS bitstream cracked first. No decoder exists.
6. **Wrestling Empire:** no clip bank exists anywhere — need a Unity Animator→Bannon pipeline built from scratch, or a bank to be produced first.
7. **2K19 packs:** need the PAC unpacker — it exists only as a `.pyc` on another machine. The 285 MB packs cannot be opened here.
8. **PR #130 (move-execution seam):** need Mars's review + a working UE compile + native ctest before it merges. It is a C++ PR, not a JS fix.
9. **VPW2 playback:** need a VPW2 position-pose → rig IK retarget build before the 6,291 VPW2 clips can play on a rig (they are verified JSON, not playable clips yet).
10. **Walk loop:** no proven VPW2 walk loop found — needs an eye-check of 0x1F79 or a walk clip from another bank.

## L2.12 Deliverables (lane dir `~/workspace/bannon-all-clips-100/`)

- `BANNON_PAIRED_PLAY_FIX.js` + `test-paired-play-fix.js` (20/20 PASS) — pairing fix brick.
- `BANNON_TOBANNONCLIP_FIX.js` + `test-tobannonclip-fix.js` (12/12 PASS) — retarget fix brick.
- `pairing_fk_audit.py` + `pairing-fk-audit.json` — FK audit that produced the pairing numbers.
- `vpw2_locomotion_scan.py` + `vpw2-locomotion.json` + `vpw2-locomotion-loops.json` — locomotion scan.
- `vpw2-moveset-used-attacker.json` (1,101) + `vpw2-pin-submission.json` (12 pin / 55 submission file_ids).
- `portpack-banks/` (30 extracted banks) + `portpack-checks/` (30 check JSONs) + `portpack-banks-manifest.json` (1,221 entries, 749,840 samples) + `portpack-decode-all.sh` + `portpack-decode.log` + `portpack-decoded/` (decode output).
- `270_clips2k26.js` (fetched brick, for reference) + `dr_jr.json` + `gh-270-clips2k26-raw.json` + `gh-dr-jr-raw.json`.
- `vpw2-manifest-partial-CORRUPT-2026-11-23.json` (quarantined corrupt checkpoint — evidence of the sibling race).
- `wh-vpw2-sparse/` — sparse checkout of western-heart (moveset dir only), READ-ONLY, no git commands inside it, no code imported from it (JSON parsed as data only).

## L2.13 Corrections to the brief (recorded with numbers)

- "Demo applies 'vector' helper bone motion to receiver body + positions receiver twice" — **stale**: both demos already skip vector. Live failures are cross-slot pairing, missing J_Opponent fallback, stripped receiver root Y, and vertical teleport pops.
- "Coup De Grace 2 stomp lands 4.2 m away, 133 cm below mat, root jumps 69 cm @f174 and 95 cm @f224" — **old demo numbers**: in the current demo CDG2 is clean (f345: 1.35 m from receiver, at mat level). The teleports are real but vertical-only and blended in the brick.
- "Chaotic Dragon Suplex FAIL 2/6 and Stinger Splash + Butterfly Suplex FAIL 3/6" — traced to the pairing/Y/teleport causes above, not to vector.
- "19 Bannon joints" — **18** (doc miscount).
- "Stance 1A92 is 13 frames" — **10 frames**.
- "28 .clips banks in bannon-mods zips" — **30 unique banks** (32 entries, 2 duplicates); 1,221 entries counted for the first time.
- "932 verified moves" — file-dependent: 932 in `linkage-index.json`, 838 in `animit-coverage.json` (move_map). Unresolved.

## L2.14 Next steps (in order)

1. Finish the port-pack decode (running in `portpack-decoded/`), verify counts, then run the 1,221 decoded JSONs through the `toBannonClip` brick to make Bannon clips.
2. Land the two bricks (`BANNON_PAIRED_PLAY_FIX.js`, `BANNON_TOBANNONCLIP_FIX.js`) into the demo/engine at their landing paths — owner says land what merges cleanly, do not hold for re-review.
3. Fetch the 98 enriched Bannon VPW2 moveset files to complete the receiver union (98-wrestler `recv_file_id` set).
4. Build the VPW2 position→rig IK retarget so the 6,291 VPW2 clips can play (unblocks Lane 3's VPW2 refusals).
5. Eye-check walk candidate 0x1F79; eye-check the 20 run-loop candidates, starting with the 0x2011–0x2018 family.
6. Unblock the §L2.11 items in owner order: GitHub auth for the King artifact (expiry ~2027-02-19), then the 2K26 `.cak` extraction (owner install + CAK Foundry), then TNA/Def Jam/KoC2 decoders.
