# Lane C2 (player _staging support) — log
Started: 2026-11-23 ~21:17 EST. Workdir: ~/workspace/arcade-fight-move-2k26/lane-proof-v14/
Task: add `_staging` support to the moveset creator's practice player (lane C's v13 base), so retargeted two-performer pairs play at true move spacing. Mars's order 2026-11-23 ~19:35, arcade fight/move program. No GitHub push — landing via the round-2 coordinator.

## Base verification
- v13 base verified: ~/workspace/arcade-fight-move-2k26/lane-proof/deploy/app.js, 178,525 B, md5 bb0f0bf68b2b38629cd6ec1a92be0797 (matches lane C's handoff + live VM md5).
- Read lane C's HANDOFF.md + LOG.md, lane B's HANDOFF.md, verify-v13.js (reused as the harness base).
- Paired move file: ~/workspace/arcade-fight-move-2k26/lane-retargeter/moves/2k26_2k26_suplex_8.json (627,850 B). `_staging.receiver`: position [+0.3639, 0, −1.2176], yaw_deg −0.0 (move space, 2K26 rig scale). 2 performers × 70 tracks; no `_root`/`_hipsLocal` tracks (creator path only); J_* tracks harmlessly skipped by the player.
- Lane B's staged renders (pair_4022_staged_f*.png) eye-checked as the reference: f0000 face-off 1.27 m, f0150 grip, f0300 receiver inverted over the shoulder, f0450 landing, f0600 receiver flat on back, attacker standing.
- Expected numbers computed from the clip data (scale s≈1.23): receiver world pos (0.948, −0.498), spacing 1.563 m; receiver Hips p.y peaks +0.909 at 5.15 s (overhead), ends −0.946 (flat); attacker Hips p ends (+1.385, −0.099, −0.660) standing.

## Implementation (v13 → v14, one hunk in startPreview's receiver callback)
- When the clip carries `_staging.receiver.position`: place the receiver at attackerPos + RotY(attackerYaw) × (offset × bodyScale), yaw = attackerYaw + staging yaw. Body scale read live off `bannonModel.scale.x` (fitObject scale, ~1.23x) — not hardcoded. position[1] ignored (move-space ground plane; the model is already mat-seated).
- When no `_staging`: the exact v13 hardcoded spot ((-0.5,-1.0) + faceTarget) — the 4,831-clip bank is untouched.
- ALSO (same callback): re-assert the attacker at clip home (0.5,1.0) rot 0 in practice before placing the receiver. Found by code-read: the v13 race guard only covers a preview that has STARTED, but for a two-performer clip begin() runs inside this callback, AFTER the opponent GLB loads — so setPracticeStaging's load callback can re-face the attacker toward the practice spot before begin(), rotating the clip's root travel. The re-stage closes that two-performer variant; no-op when the GLB was already loaded. The v13 setPracticeStaging guard itself is untouched.
- Known limitation (documented in code + PREVIEW_CLIPS.md): the receiver's Hips-p is a WORLD offset applied in the model's local frame — correct while the staging yaw is 0 (Suplex 8). A future clip with nonzero staging yaw needs its Hips-p rotated by −yaw before sampling (player follow-up, not built).
- v14: 181,165 B, md5 d359a7df206b101935045390c49c9340. Syntax-checked (node --check). Diff: 57 lines (app), 10 (index), 27 (PREVIEW_CLIPS.md).
- index.html bumped app.js?v=13 → ?v=14. PREVIEW_CLIPS.md gained a short `_staging` section.

## Deploy (2026-11-24 ~02:3x UTC)
- VM disk CRITICAL before deploy: 48 MB free (100% used), down from lane C's 291 MB. /tmp/mega-misc (40M) + /tmp/mf-magdalena (35M) hold other lanes' mod files — NOT touched. Lane C's /tmp artifacts already cleaned; no Chrome running. Proceeded: deploy net +2.6 KB, harness footprint ~10 MB max.
- rsync deploy to /var/www/arcade/moveset/ (app.js, index.html, PREVIEW_CLIPS.md) + harness + pair JSON to /tmp/. Served-bytes md5 check + verify-v14.js run in progress.

## Verify run 1 (2026-11-24 ~02:28 UTC) — WEDGED, no result
- v14 confirmed live first: md5 d359a7df206b101935045390c49c9340 on disk AND in served bytes, index ?v=14.
- Harness hung with zero output past "chrome up": the page loaded (title set) but Runtime.evaluate never returned — a fresh CDP probe also timed out (15 s). Renderer processes idle (0.0% CPU, not a JS loop). Root cause: the 37 MB Chrome profile filled the disk (47 MB → 3.9 MB free) mid-load and wedged the renderer.
- Cleanup: pkill -f "verify-v14" self-matched the remote shell (exit 255) — killed by PID instead (node 1522084 dead; Chrome 1522092 killed via process group). Profile removed → 47 MB free.
- Harness hardened: profile + shots moved to /dev/shm (5.9 GB free, RAM-backed), --disk-cache-size=1 MB, 30 s CDP send timeout so a wedged renderer fails loudly. Node output redirected to a file (not tee) so the log flushes live.

## Verify run 2 (2026-11-24 ~02:38 UTC) — 37 PASS, 4 FAIL, race FATAL (all harness artifacts)
- Pair staging EXACT: receiver [0.945, -0.49] vs expected [0.945, -0.489] (live scale 1.223), yaw 0, NOT the hardcoded spot. Face-off spacing 1.554 m. Fallback (Vader Bomb), colon-form, UI tap, phone: all PASS. 0 exceptions in sections 1-7.
- The 4 FAILs were wall-clock sleep drift (~4 s over the 10 s clip: waitFor polls every 2 s + probe latency), so the "5 s" probe landed at elapsed 9.12. The elapsed-5.22 sample (mislabeled t25) actually caught the inverted pose: receiver hips y 3.27 (rest+0.85), hipsDistXZ 0.42 — and its shot shows the receiver inverted over the shoulder with contact. The player was right; the harness clock was wrong.
- Race section FATAL'd immediately ("CDP socket closed") on the first new-target connect — no retry in the harness.
- Eye-checks (run 2 shots): t25 = receiver inverted over the shoulder, contact reads; t0 = face-off approach, both upright, receiver faces the attacker (no 180° problem); Vader mid = fallback intact. The t5 shot (elapsed 9.12) showed only the standing attacker — the flat receiver was below the low zoomed camera's frame.
- Fixes for run 3: elapsed-driven probes (waitElapsed, poll the clip clock), spacing from MODEL positions (time-independent), mat-cam (elevation 0.5, lookY 1.4) for landing/final shots, race setup retry (3 attempts) + degrade-to-FAIL instead of FATAL.

## Verify run 3 (2026-11-24 ~02:47 UTC) — 46 PASS, 3 FAIL, 0 exceptions
- Race section FULLY PASSED (all 6 checks): fresh target, GLB arrives mid-preview, attacker yaw stays [0,0,0,1], receiver lands at _staging (0.945,-0.49) yaw 0, root travel +x (hips x 1.95 at 7.7 s), spots restored. The two-performer re-stage fix works.
- All v13 regressions re-passed (German Suplex, face-off, Vader fallback, colon, tap, phone).
- The 3 FAILs were again harness timing, proven by a fine-curve fit on the clip data: the "~5 s" probe (elapsed 6.11) caught pose t=5.70 (receiver, 19 mm fit) / t=5.75 (attacker, 15 mm fit) — both performers in lockstep, lag 0.4 s. The receiver's overhead peak is NARROW (p.y 0.909 at 5.15 s, 0.101 at 5.8 s) and the single probe overshot it by 0.5 s. The final probe waited for elapsed 9.5 and the clip ended (10.0167) between the wait and the probe → restored face-off.
- Fixes for run 4: dense peak sampling (every ~150 ms across elapsed 4.2-6.8, keep max hips y / min gap, shoot when the pose goes overhead), final probe at elapsed 9.0 (pose ~8.6, receiver already flat).
- Disk during runs: drops 47 MB → 9-21 MB transiently, recovers to 47 MB between runs (other lanes' temp activity). My footprint is ~0 on disk (profile + shots on /dev/shm).

## Verify run 4 (2026-11-24 ~02:55 UTC) — 49 PASS, 0 FAIL, 0 JS exceptions
- Full log: verify-v14.log. Pair 4022 (injected via previewCache): receiver lands at [0.945, -0.489] vs expected [0.945, -0.489] (live scale 1.223); yaw 0; face-off spacing 1.554 m (1.27 m × 1.223); both grounded at t0.
- Peak (dense sampling): receiver hips y 3.45 (rest 2.42, +1.03 overhead), min horizontal hips gap 0.67 m, at elapsed 5.73.
- Final pose (elapsed 9.0 probe): receiver hips y 1.25 vs matY 1.07 (flat by POSITION), attacker hips 2.30 (standing); clip ends itself (loop:false); practice spots restored.
- Fallback (Vader Bomb, no _staging): identical to v13 — clip home (-0.5,-1), yaw -1.107, advances, grounded, restores.
- v13 regressions re-passed, 0 regressions: German Suplex 7 contact 0.7 m + grounded; face-off both bodies (±1,0); colon-form clip; UI tap on 2k26_2k26_elbow_smash_7; phone 390×844.
- Race (pair variant): fresh renderer, cache disabled, 200 KB/s throttle — attacker quaternion stays [0,0,0,1]; receiver at staging yaw 0; root travel +x (hips x 1.97 at 7.78 s); spots restored.
- Lockstep proof (run-3 fine-curve fit on clip data): both performers' poses match the same clip time to 15–19 mm (attacker t=5.75, receiver t=5.70 at probe elapsed 6.11); pose lag ~0.4 s (headless render lag).
- Eye-checked shots (real rigged bodies): grip v14-pair-t25.png (attacker has receiver bent over, hands on him — matches lane B staged f0150); landing v14-pair-t75.png (receiver curled on mat, attacker standing — matches lane B f0450); Vader fallback mid correct. The run-4 t5 shot caught the follow-through instead of the inversion (see photo run for the inversion).

## Photo run (2026-11-24 ~03:00 UTC) — burst drift, one clear inversion shot
- verify-v14-photos.js: burst triggers at elapsed 4.9/5.4/5.9 returned at 6.41/7.97/9.57 (each screenshot ~1.5 s) — the clip ended before the final shots, so final-a/b/c + peak-d are all the restored face-off (useless).
- peak-a (shots-photos/v14-peak-a.png) captured the inversion CLEARLY: receiver inverted over the shoulder, contact reads — matches lane B staged f0300. Shots in shots-photos/ (7 PNGs).

## Final-shot run (2026-11-24 ~03:03 UTC) — the sitting question opens
- verify-v14-finalshot.js: single shot at elapsed 8.70, fixed mat-cam (r=8.5, lookX=-0.5, lookY=1.4, elevation=0.5). Probe after: elapsed 10.26, attHips [2.22, 2.30, 0.19], oppHips [0.69, 1.26, 0.20].
- shots-v14/v14-final-flat.png shows the receiver apparently SITTING UP on the mat (upright torso, head near rope height, back to camera) at the end pose, NOT flat on his back as lane B's staged f0600 shows — even though the numeric probe says his hips are at mat level (y 1.26 vs matY 1.07). The attacker is only a sliver at the right edge. The same sitting/kneeling read appears in run-3 and run-4 t75 shots (poses ~8.0–8.5). Three shots agree; hips height does not distinguish sitting from lying (hips are on the mat either way).
- VM cleanup after: all /tmp + /dev/shm lane artifacts removed; no Chrome running; disk 56 MB free; v14 still live (md5 confirmed).

## Sitting-vs-flat investigation (2026-11-24 ~03:05–03:25 UTC) — RESOLVED: data defect, not player
- Clip-data analysis (paired file moves/2k26_2k26_suplex_8.json): receiver Hips q-angles t=0: 46.9°, t=5.0: 135.0°, t=10: 91.1°. Spine/Spine1/Spine2 at t=10: 2.6°/3.9°/3.9° (spine nearly straight relative to pelvis — torso follows the pelvis). Hips q axes: t=0 ≈ +X (pitch — bent-over face-off), t=5.0 ≈ (-0.25, 0.86, 0.45), t=7.5 ≈ (-0.87, 0.33, 0.37) (mostly X), t=10 ≈ (0.02, 0.99, 0.12) (pure Y).
- First hypothesis (missing root pitch) KILLED: the paired file DOES carry performer-level _root (I first looked in tracks — wrong place; it is performers[i]._root). All _root rotations are pure YAW: receiver 0°→46.6°, attacker 180°→90°. No pitch anywhere. _root p.xz == Hips track p.xz exactly (root translation already baked into the Hips world offset).
- Rest frames in hand: universal J_Hips rest rotation = 90° about Z ([0,0,0.7071,0.7071], code/universal_175_rest.json); Mixamo mixamorig:Hips rest = IDENTITY (no rotation on node 27 of models/BANNON_repaired.glb, read off the live VM). render_verify.py applies track quats directly to pose bones (pb.rotation_quaternion = q) — same as the creator — so the ONLY difference between the exact path and the creator path is the skeleton rest frames (+ the dropped yaw-only _root).
- Decisive measurement — torso probe (verify-v14-torso.js, log verify-v14-torso.log): sampled receiver Hips+Head world positions ~2.5x/s through the whole clip. Head–hips vector (dy = vertical, hz = horizontal, len ~0.63 m throughout):
  - Landing: elapsed 7.52 → dy 0.02, hz 0.62 (FLAT); 7.93 → dy 0.12, hz 0.62 (flat). MATCHES lane B f0450.
  - End: elapsed 8.70 → dy 0.62, hz 0.10 (UPRIGHT, sitting); 9.47 → dy 0.61; 10.25 (clip t≈9.85, last sample) → dy 0.62, hz 0.13, hips y 1.26, head y 1.88. SITTING at the final pose. Attacker upright throughout (dy 0.58–0.63).
  - So the receiver goes flat at the landing and then SITS UP for the final ~2 s — the transition tracks the Hips q axis swinging from mostly-X (t=7.5, pitch in the Mixamo frame → flat) to pure-Y (t=10, twist in the Mixamo frame → upright). In the universal frame the same pure-Y q is a roll → flat (f0600).
- The torso-final screenshot (shots-v14/v14-torso-final.png, triggered elapsed 9.9) lagged past the clip restore and shows the face-off — useless as final-pose evidence (same burst-drift lesson as the photo run). The NUMERIC curve is the final-pose evidence; v14-final-flat.png is the visual sitting read at clip t≈8.3–8.6.
- CONCLUSION: the task criterion "receiver flat on the mat at 10 s" is NOT met in the creator — NOT because of the v14 player code (staging/timing/lockstep verified 49/49) but because the clip's Hips quats are 175-bind-relative and the Mixamo-rigged creator model reads the pure-Y end-pose rotation as a twist (upright) instead of a roll (flat). This is lane B's flagged §4 gap ("the creator app's Mixamo-rigged model needs a Mixamo-rest variant of these clips") — now PROVEN empirically with the mechanism and numbers.
- Fix (lane B / follow-up lane, NOT this lane — the player cannot compute it: the clip file carries no source rest frames, and a naive constant conjugation breaks t=0, where the unconjugated 47° X-pitch is CORRECT): emit a Mixamo-rest variant — the creator-path Hips track q should be the pelvis WORLD orientation expressed in the creator (Mixamo) frame, not the universal-local q. Computable in retarget_animit.py from the existing FK (rootQ × rest chain × local q) minus the universal→Mixamo frame offset. Hips p is already world-frame, no change. Verify: receiver flat (head–hips dy ≈ 0) at t=10, attacker unchanged, mid-clip poses unchanged.
- Harness notes: the first torso-run SSH call was interrupted (no durable result — nothing had run: no log, no shots, no Chrome). A follow-up SSH failed with "Host key verification failed" (known_hosts wiped again — VM replacement); re-added with StrictHostKeyChecking=accept-new after verifying the VM by state (hostname bannon-oracle-vm, /data/2k + alt-sources). Reran detached via nohup (PID 1525929) + log polling — the robust pattern for long VM runs.
- Final VM cleanup (~03:25 UTC): /tmp/verify-v14-torso.js, /tmp/pair_4022.json, /tmp/torso.log, /dev/shm/lane-c2-shots, /dev/shm/chrome-lane-c2 all removed; no Chrome/node running; v14 still live (md5 d359a7df206b101935045390c49c9340, index ?v=14); disk 47 MB free. /tmp leftovers are other lanes' files — untouched.
