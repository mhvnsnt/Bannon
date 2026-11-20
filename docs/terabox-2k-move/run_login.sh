#!/usr/bin/env bash
# One-step TeraBox password login on the Oracle VM.
#
# Prepares everything (venv + aioterabox + rclone re-stage if a reboot
# wiped /dev/shm), logs in with the TeraBox password, writes
# /dev/shm/tbtools/rclone.conf, and verifies the session with rclone.
# Run it AFTER the password arrives via the Secure Vault — see
# PASSWORD-LOGIN-PLAN.md §8 for the exact invocation. The password is
# fed on stdin (or via TB_PASSWORD); it NEVER appears in the command
# line, in a file, or in any log.
#
# Usage (from the parent agent, once the password is in hand):
#   scp tb_login.py run_login.sh to /dev/shm/tbtools/ on the VM, then:
#   ssh <vm> 'TB_EMAIL=fmmg.mars@gmail.com /dev/shm/tbtools/run_login.sh'
#   ...with the password on the SSH command's stdin.
set -euo pipefail

TBTOOLS="${TBTOOLS_DIR:-/dev/shm/tbtools}"
RCLONE_ZIP_SHA="8bf3fe3bb46f55252f4a6585a67e3ebd5c255673e57834e3bf618619318d80a0"
AIOTERABOX_VERSION="0.3.0"   # pinned: the version whose source was reviewed

mkdir -p "$TBTOOLS"
cd "$TBTOOLS"

# --- 1. Python 3.10+ -------------------------------------------------------
if ! python3 -c 'import sys; sys.exit(0 if sys.version_info >= (3, 10) else 1)'; then
  echo "ERROR: python3 >= 3.10 required (aioterabox needs 3.10+)" >&2
  exit 5
fi

# --- 2. Install aioterabox (venv preferred; --target fallback) ------------
if [ -x "$TBTOOLS/venv/bin/python" ]; then
  PY="$TBTOOLS/venv/bin/python"
else
  if python3 -m venv "$TBTOOLS/venv" 2>/dev/null; then
    PY="$TBTOOLS/venv/bin/python"
  else
    # python3-venv not installed (common on minimal Ubuntu) — fall back
    # to a --target install, which needs no venv and dodges PEP 668.
    echo "venv unavailable; installing with pip --target"
    export PYTHONPATH="$TBTOOLS/site-packages${PYTHONPATH:+:$PYTHONPATH}"
    python3 -m pip install --quiet --target "$TBTOOLS/site-packages" \
      "aioterabox==$AIOTERABOX_VERSION"
    PY="python3"
  fi
fi
if [ "$PY" != "python3" ]; then
  "$PY" -m pip install --quiet "aioterabox==$AIOTERABOX_VERSION"
fi
"$PY" -c "import aioterabox; print('aioterabox', aioterabox.__file__)"

# --- 3. Re-stage rclone-extra if a reboot wiped /dev/shm ------------------
if [ ! -x "$TBTOOLS/rclone" ]; then
  echo "rclone missing (reboot wiped /dev/shm?) — re-staging"
  curl -sL -o rclone.zip \
    "https://github.com/gulp79/rclone-extra/releases/download/v1.72.0-extra/rclone-linux-amd64.zip"
  echo "$RCLONE_ZIP_SHA  rclone.zip" | sha256sum -c -
  python3 -c "import zipfile; zipfile.ZipFile('rclone.zip').extractall('.')"
  chmod +x rclone
  rm -f rclone.zip
fi

# --- 4. Log in (password on stdin or TB_PASSWORD env) ----------------------
# tb_login.py reads TB_EMAIL from env and the password from TB_PASSWORD
# or stdin. Its own stdin here is this script's stdin (the SSH feed).
"$PY" "$TBTOOLS/tb_login.py"

# --- 5. Verify the session with rclone -------------------------------------
echo "--- verifying session with rclone ---"
# `about` may not be implemented for the terabox backend — non-fatal.
"$TBTOOLS/rclone" about terabox: --config "$TBTOOLS/rclone.conf" \
  || echo "(rclone about not supported by this backend — continuing)"
# `ls` is the hard check: it proves the ndus cookie works.
"$TBTOOLS/rclone" ls terabox: --config "$TBTOOLS/rclone.conf" --max-depth 1
echo "LOGIN + VERIFY OK — rclone can see the account."
echo "Next: nohup ./run_all.sh > run.log 2>&1 &   (from the tbtools dir"
echo "with phase1_copy.sh / split_upload.sh / run_all.sh copied in)"
