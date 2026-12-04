#!/bin/bash
# Redeploy lane proof captures (sequential — one Chromium at a time).
# All against the mirror: byte-identical engine + live deployed assets.
set -u
M=/home/ubuntu/bannon-redeploy-mirror
export BANNON_CHROMIUM=/home/ubuntu/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome
export NODE_PATH=/home/ubuntu/bannon-capture/node_modules
export BANNON_NO_VIDEO=1
export PATH=/home/ubuntu/node20/bin:$PATH
cd $M
echo "=== [1/3] loadorder_verify --tag redeploy ==="
node tools/harness/loadorder_verify.cjs --tag redeploy --port 8933 < /dev/null > /home/ubuntu/cap-loadorder.log 2>&1
echo "loadorder exit: $?"
ls -la $M/visuals/ | grep -i redeploy
echo "=== [2/3] capture_spawn THEORY (phone size) ==="
node tools/harness/capture_spawn.cjs --key THEORY --out $M/visuals --tag redeploy --port 8934 --vw 390 --vh 844 --wait 12 < /dev/null > /home/ubuntu/cap-spawn.log 2>&1
echo "spawn exit: $?"
ls -la $M/visuals/ | grep -i "redeploy_THEORY\|THEORY"
echo "=== [3/3] capture_gore_retargetfix (phase-posed) ==="
export BANNON_REPO=$M
export BANNON_OUT=$M/visuals/gore-redeploy
mkdir -p $BANNON_OUT
node tools/harness/capture_gore_retargetfix.cjs < /dev/null > /home/ubuntu/cap-gore.log 2>&1
echo "gore exit: $?"
ls -la $BANNON_OUT/ | head -20
echo "=== CAPTURES DONE ==="
df -h / | tail -1
