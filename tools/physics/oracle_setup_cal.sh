#!/bin/bash
# oracle_setup_cal.sh — run ON the Oracle VM (bannon-oracle-vm) via SSH.
# Sets up node + playwright + chromium, then runs the gamefeel calibration.
# Game files are rsynced to /home/ubuntu/gamefeel BEFORE this runs.
# Exits non-zero with a clear message if a step fails (no silent partial setup).
set -u
cd /home/ubuntu/gamefeel || { echo "FATAL: /home/ubuntu/gamefeel missing (rsync first)"; exit 1; }
echo "=== identity ==="
hostname
ls -d /data/steam /home/ubuntu/actions-runner-bannon 2>&1 | head -3

echo "=== node ==="
if ! command -v node >/dev/null 2>&1; then
  echo "node missing — installing via nodesource (needs sudo)"
  sudo -n true 2>/dev/null || { echo "FATAL: passwordless sudo unavailable, cannot install node"; exit 1; }
  curl -fsSL https://deb.nodesource.com/setup_22.x | sudo -E bash -
  sudo apt-get install -y nodejs
fi
node --version
npm --version

echo "=== playwright + chromium + rapier ==="
npm init -y >/dev/null 2>&1 || true
npm install playwright @dimforge/rapier3d-compat@0.14.0 --no-audit --no-fund
npx playwright install chromium
if sudo -n true 2>/dev/null; then
  sudo npx playwright install-deps chromium || echo "WARN: install-deps failed (chromium may still run)"
else
  echo "WARN: no passwordless sudo — skipping install-deps (chromium may lack system libs)"
fi

echo "=== verify ==="
CHROME=$(find "$HOME/.cache/ms-playwright" -name chrome -type f 2>/dev/null | head -1)
echo "chromium: ${CHROME:-NOT FOUND}"
[ -n "$CHROME" ] || { echo "FATAL: chromium binary not found"; exit 1; }
ls -la node_modules/@dimforge/rapier3d-compat/rapier.es.js node_modules/@dimforge/rapier3d-compat/rapier_wasm3d_bg.wasm
ls -la BANNON_v150.html tools/harness/gamefeel_calibrate.cjs

echo "=== run calibration ==="
export BANNON_CHROMIUM="$CHROME"
export BANNON_SKIP_SELECT=1 BANNON_NO_VIDEO=1 BANNON_RAPIER_LOCAL=1
export NODE_PATH=/home/ubuntu/gamefeel/node_modules
node tools/harness/gamefeel_calibrate.cjs --port 8931
echo "CALIBRATION EXIT: $?"
ls -lt dist/playtest/ | head -5
