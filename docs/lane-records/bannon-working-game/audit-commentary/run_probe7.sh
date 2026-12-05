#!/bin/bash
cd /home/hatch/workspace/bannon-working-game/audit-commentary
export BANNON_URL=http://127.0.0.1:8126/desk/BANNON_v150.html
export BANNON_OUT=/home/hatch/workspace/bannon-working-game/audit-commentary/evidence-i4i7
export BANNON_CHROMIUM=/home/hatch/.cache/ms-playwright/chromium_headless_shell-1187/chrome-linux/headless_shell
export NODE_PATH=/home/hatch/workspace/.pw-tmp/node_modules
exec node probe_desk5.cjs
