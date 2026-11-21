#!/bin/bash
cd /home/ubuntu/bannon-capture
export BANNON_CHROMIUM=$(ls /home/ubuntu/.cache/ms-playwright/chromium-*/chrome-linux64/chrome 2>/dev/null | head -1)
if [ -z "$BANNON_CHROMIUM" ]; then echo "FATAL: no chromium binary in playwright cache"; exit 1; fi
echo "using chromium: $BANNON_CHROMIUM"
export NODE_PATH=/home/ubuntu/bannon-capture/node_modules
export BANNON_REPO=/home/ubuntu/bannon-capture/repo
export BANNON_NO_VIDEO=1 BANNON_SKIP_SELECT=1
mkdir -p visuals/gore
echo "=== BEFORE/AFTER $(date) ==="
BANNON_OUT=/home/ubuntu/bannon-capture/visuals /home/ubuntu/node20/bin/node capture_before_after.cjs
echo "before_after exit=$?"
echo "=== GORE $(date) ==="
BANNON_OUT=/home/ubuntu/bannon-capture/visuals/gore /home/ubuntu/node20/bin/node capture_gore.cjs
echo "gore exit=$?"
echo "ALLDONE $(date)"
