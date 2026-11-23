# STICK UP entrance v2: status and resume note (2026-10-14, ~6:20 PM CT)

Goal: v2 is identical to v1 (same shots, timing, cameras, arena, "Out My Body" audio). The only change is the
model, which becomes the full-quality original with fixed weights. Brutal Fist stays on the decimated models.
Display name STICK UP.

## Done
- HQ original found: Bannon commit `6559f3cbda`, `assets/models/STICKUP.glb`. 1,117,762 verts, 1,993,339 tris,
  3× 4096² JPEG textures. SHA-256 d4bc9455195c8e2852a4f3e86db82a71e3c8622d9725d5469a882124f4c8a527.
  Google Drive has no STICK UP model.
- Re-weighted onto the canonical 58-joint skeleton with `tools/rig_repair` (`transfer --limb-separate`).
  The result is `assets/models/STICKUP_HQ.glb` (PR #78, draft).
- Rig gate (rig_check, p99.9 stretch, threshold 2.5). v1 model: 16.6 to 52.9. HQ: 9.9 to 17.1. Both FAIL, and
  HQ is better on every clip. The remaining stretch is at the armpit (arm bones sit about 5 cm off the mesh), so
  a skeleton refit is the next fix.
- PR #77 adds the pipeline, the bible doc and the arena stage. PR #78 (draft) does the model swap and repoint.

## In progress (on the box)
- v2 ENG frames: `/workspace/game-kits/bannon-ottr/entrance/stick-up/build/eng_v2/full/<SHOT>/f_*.png`
  - Renderer: `build/render_v2` (a copy of v1's; only REPAIRED points at the HQ and the FIGHTER spec drops
    the armFix/webCull hacks).
  - Workers: `render_v2/run_all.sh` (forward) and `run_rev.sh` (reverse), at about 4 s/frame.
  - SU_S1A_TRON and SU_S1B_NAME have no fighter, so they're reused from v1 (`build/eng/w3a`, `w3b`).

## Next steps
1. When every shot folder is full, copy `edit.json` to `edit_v2.json` with `frame_roots = [eng_v2/full, eng/w3a,
   eng/w3b, eng/w3c, eng/w2]`, then run
   `python3 build/assemble/assemble_su.py edit_v2.json deliver/stickup_entrance_v2.mp4`.
   v1 is never overwritten.
2. Mobile copy: `ffmpeg -i v2.mp4 -c:v libx264 -profile:v baseline -level 3.1 -vf scale=-2:720 -b:v 1200k -maxrate 1400k -bufsize 2800k -c:a aac -b:a 96k -movflags +faststart stickup_entrance_v2_mobile.mp4`
   That comes to about 8 MB.
3. Proof: open the frames, write SHA256SUMS, and make a v1-vs-v2 side-by-side still at the crucifix and guns frames.
4. Upload the mobile copy to the owner's Drive, and attach both files to Bannon release `stickup-entrance-v2`.
5. AshLanev2 swap: it caps GLBs at 25 MB, so make an HQ with source = AshLanev2 `cast/STICKUP.glb` (Unused*
   bone names), then Draco/meshopt-compress it without decimating. Add `STICKUP_HQ.glb` and repoint
   `src/game3d/roster.ts`.

## UPDATE 2026-10-14 ~7:00 PM CT: v2 DELIVERED
- Drive: https://drive.google.com/file/d/1aVZeSF127v4jq3OFQfs9KJTRKICVXp6p/view
- Release: https://github.com/mhvnsnt/Bannon/releases/tag/stickup-entrance-v2
- v2 is 1920×1080 at 30 fps, 1502 frames, 50.07 s. The audio PCM hash matches v1 exactly.
  - SHA-256 f47f06c24c8c9125d3c1913a39066c2fdeacd1d7af89bc6877f642eee9f932e0
- Mobile is Constrained Baseline 720p with faststart, 7.6 MB.
  - SHA-256 fd8d0de4041d84ab5d8472c22135880447f43e0317bb966a296657c85381734b
- Side-by-side v1|v2 still: SHA-256 65fa4ef1…489551
- Owner scope change: skip the HQ swaps in the other games. PR #78 stays a draft; don't merge it.
- rig_repair should live in western-heart rather than the Bannon bible. Still to do.
