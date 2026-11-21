# Bannon Move Review — Side by Side

A standalone review tool: **every Bannon move, one by one, on real rigged bodies — the source-game clip on the left, Bannon's current clip on the right** — so each move can be watched and confirmed (or flagged) before it ships.

No sticks. Mars rejected the stick-figure version: a 7-joint figure can't lie flat or bridge, so it doesn't read as a wrestling move. This viewer plays the clips on the rigged WILDEBEEST model using the game engine's own retarget math.

## Open it

Open `index.html` in a browser. That's it — single file, no build step, no server needed. (Three.js, the model, and all 175 moves' data are embedded.)

- Pick a move from the list, or jump straight to one: `index.html?move=gore&pct=12&view=34`
- Scrub with the slider, press play, or use the arrow keys. Camera views: ¾ / front / side / top.
- **Looks right** / **Needs work** + a note saves your review in the browser (localStorage); export it as JSON from the list panel.
- **Gore / Spear** get a phases panel with jump-to-phase buttons (the full 270-frame study).

## The two panels

| Panel | What's playing |
|---|---|
| **WWE 2K19 — source clip** (left) | The real 2K19 motion from K2's study (FK keyframes, 22-bone skeleton — the fullest the YANM clip data supports). Gore/Spear play all 270 frames; other moves play the sampled keyframes (0/25/50/75/100% + fall-onset + max-inclination). |
| **Bannon — current clip** (right) | Bannon's wired AKI clip for the move, if one exists. Only **5 moves** have a renderable Bannon skeleton today (ankle_lock, core_stunner, frog_splash, gore, multiple_german_suplex). Mapped moves show their hint + score — never presented as wired. Moves with no clip say so clearly. |

Orange = attacker, blue = receiver. The receiver's reaction clip is always paired with the deliverer's (except true solo moves like taunts).

## Footage drop-in

Drop a video file onto either panel (or use the file picker) to play real game footage next to the 3D render, with synced scrub/play. When served over http, the viewer also tries to auto-load `footage/<move>_2k19.mp4` and `footage/<move>_bannon.mp4` next to the HTML file.

Footage still needs capturing — see the lane report's capture spec (`SIDE_BY_SIDE_VIEWER.md` §7, in the verify-and-complete workdir). **The Gore is the priority capture.**

## Read the labels — what the viewer does NOT claim

- **Both sides animate in place.** Root motion (how the wrestlers travel across the ring) is not decoded yet — the J_Hips lane is working on J_Hips Part B. The bodies stay centered; judge the shapes and timing, not the spacing. The two bodies never touch in the viewer because their relative positions don't exist in the data yet.
- **2K19 knees read almost straight** (knee data undecoded).
- **Bannon-side clips are short P1 phase fragments** from No Mercy, not full moves. The Gore's Bannon clip is 0.43 s (impact only) vs 4.5 s for the full 2K19 move. Durations are shown honestly; playback is %-synced.
- **Timing is per-source, not assumed:** 2K19 at 60 Hz (duration = ticks/60); AKI at the N64 display rate (60 fps).

## Files

| File | What it is |
|---|---|
| `index.html` | The viewer (built by `build_viewer2.py`). |
| `viewer_data.json` | 175 move records + Gore full study + AKI clips + Gore vocabulary. |
| `gore_frames_2k19.json` | Full Gore study, 2K19: all 270 frames × 22 joints, both performers. |
| `gore_frames_aki.json` | Full Gore study, AKI: all frames, all 26 channels. |
| `gore_vocab.json` | Gore vocabulary: phases, contact, grips, sell. |
| `wildebeest_rigged.glb` | The rigged model (same model the game engine uses). |
| `build_viewer_data.py` | Builds `viewer_data.json` from K2's per-move JSONs + the sibling's AKI clips. |
| `fetch_aki_clips.py` | Fetches the AKI clips (read-only) from branch `muse/web-upgrade`. |
| `gore_study.py` | The frame-by-frame Gore study (imports K2's `fk_extract.py` math). |
| `build_viewer2.py` | Assembles `index.html` from the template + data + model. |
| `family_map.json` | The easy-family map (62 moves in 11 families) + per-family coverage/Bannon status. |
| `build_family_map.py` | Builds `family_map.json` from K2's per-move JSONs. |

## Rebuilding

```bash
python3 build_viewer_data.py   # needs K2's per-move JSONs + gore study outputs
python3 build_viewer2.py       # assembles index.html
```

## Data sources

- K2 2K move study: `assets/moves/ik/2k/*.json` on branch `muse/k2-2k-move-study` (PR #142). This viewer branch is based on the K2 branch so those files are present.
- Bannon-side AKI clips: `assets/moves/clips/*.json` on branch `muse/web-upgrade` (sibling registry, read-only).
- Rigged model: `assets/models/WILDEBEEST_rigged.glb` (branch `muse/web-upgrade`).
- Retarget math: the sibling engine `BANNON_v150.html` (`_aimLocal`, `BONE_MAP`) — read-only, reused, not modified.

## Status

- Gore (method proof): full study + vocabulary + rigged playback judged by eye — **passes** on the 2K19 side. Bannon side is an impact fragment only (see the lane report).
- Easy families (62 moves): mapped and ordered; studies not started except the Gore.
- Blocked/pending: footage capture (needs a browser agent), root motion (J_Hips lane), K1 wiring (format incompatible — follow-up), german_suplex clip=null (sibling registry), Spear's wrong map hint ("Drop Kick").
