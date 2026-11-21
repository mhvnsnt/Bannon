# Entrance + Victory proof harness

Reproduces the proof screenshots in `docs/2k26-entrance-victory/img/`
(entrance walkout / ring-in / pose, victory start / mid, both editors)
at phone viewport 412x915, Playwright + full Chrome.

Run (from this repo checkout):

```bash
python3 ../build_bricks.py          # rebuild bricks from brick_tpl/ + composer-core.js
python3 build_harness.py            # builds harness.html from the bricks
NODE_PATH=/home/hatch/workspace/bannon-2k-wireup/harness/node_modules \
BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
node shoot.cjs                      # plays entrance + victory, saves screenshots
node shoot_pose.cjs                 # pose frame only (polls for the pose beat)
```

Notes:
- Use full Chrome (`chromium-1255/chrome-linux64/chrome`) — headless shell
  crashes on this VM.
- Under load each screenshot costs ~2-4 s of wall clock; the shoot reads
  player state BEFORE screenshotting, and shoot_pose.cjs polls for the
  pose beat instead of sleeping a fixed time.
- `harness.html` is generated — do not commit it; rebuild with build_harness.py.
