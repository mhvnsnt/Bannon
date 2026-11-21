#!/usr/bin/env bash
# Bannon self-hosted GitHub Actions runner — one command on a fresh Ubuntu 22.04 / 24.04 VM (x86_64 or arm64).
#
#   RUNNER_TOKEN=<token> bash install.sh
#
# The token comes from GitHub: repo Settings -> Actions -> Runners -> "New self-hosted runner" (it is shown in
# the ./config.sh line on that page and expires after 1 hour). It is read from the environment, used once by
# config.sh, and never written to this repo. Run as a normal sudo-capable user (e.g. `ubuntu` on Oracle Cloud):
# the runner refuses to run as root.
#
# WHY THIS EXISTS — measured 2026-11-21: every GitHub-hosted job on this repo fails before its first step with
# GitHub's annotation "The job was not started because recent account payments have failed or your spending
# limit needs to be increased" (runner_id 0, empty log archive). GitHub's docs say self-hosted runners are free
# and do not use the paid minutes. Community reports conflict on whether a FAILED-PAYMENT lock also gates
# self-hosted jobs — so fixing billing remains the guaranteed fix; this is the durable, free path for a private
# repo. Full write-up: tools/ci/self-hosted-runner/README.md.
#
# ARCHITECTURE: arm64 (e.g. Oracle Cloud Always-Free Ampere A1) runs every gate, the native tests and the Pages
# deploy. The ANDROID APK build needs x86_64 — Google ships aapt2 for Linux x86_64 only — so register an x86_64
# runner for that job (see README) or leave it on GitHub-hosted.
set -euo pipefail

REPO_URL="${REPO_URL:-https://github.com/mhvnsnt/Bannon}"
RUNNER_DIR="${RUNNER_DIR:-$HOME/actions-runner}"
RUNNER_NAME="${RUNNER_NAME:-$(hostname)-bannon}"
: "${RUNNER_TOKEN:?set RUNNER_TOKEN (repo Settings -> Actions -> Runners -> New self-hosted runner; valid 1 hour)}"

if [ "$(id -u)" -eq 0 ]; then
  echo "Run this as a normal sudo-capable user, not root (the Actions runner refuses to run as root)." >&2
  exit 1
fi

case "$(uname -m)" in
  x86_64)        ARCH=x64;   DEFAULT_LABELS="bannon,bannon-x64" ;;
  aarch64|arm64) ARCH=arm64; DEFAULT_LABELS="bannon" ;;
  *) echo "Unsupported CPU architecture: $(uname -m)" >&2; exit 1 ;;
esac
RUNNER_LABELS="${RUNNER_LABELS:-$DEFAULT_LABELS}"
echo "== Bannon runner: arch=$ARCH labels=$RUNNER_LABELS name=$RUNNER_NAME dir=$RUNNER_DIR"

# ---- 1. what Bannon's workflows need on the machine -----------------------------------------------------------
sudo apt-get update -y
sudo DEBIAN_FRONTEND=noninteractive apt-get install -y \
  git curl wget jq unzip ca-certificates gnupg python3 python3-yaml build-essential cmake

# Node 20 (NodeSource). Workflows that use actions/setup-node fetch their own Node; scripts run outside it need this.
if ! command -v node >/dev/null 2>&1 || [ "$(node -p 'process.versions.node.split(".")[0]')" -lt 20 ]; then
  curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
  sudo apt-get install -y nodejs
fi

# GitHub CLI from GitHub's official apt repository (pr-clean-merge's automerge job drives `gh pr merge`).
if ! command -v gh >/dev/null 2>&1; then
  sudo mkdir -p -m 755 /etc/apt/keyrings
  wget -qO- https://cli.github.com/packages/githubcli-archive-keyring.gpg \
    | sudo tee /etc/apt/keyrings/githubcli-archive-keyring.gpg >/dev/null
  sudo chmod go+r /etc/apt/keyrings/githubcli-archive-keyring.gpg
  echo "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/githubcli-archive-keyring.gpg] https://cli.github.com/packages stable main" \
    | sudo tee /etc/apt/sources.list.d/github-cli.list >/dev/null
  sudo apt-get update -y && sudo apt-get install -y gh
fi

# ---- 2. the runner — the REAL latest release, resolved on this machine, checksum-verified ---------------------
# Nothing here is a hard-coded version or URL: the asset is chosen from the release's own asset list.
REL_JSON="$(curl -fsSL https://api.github.com/repos/actions/runner/releases/latest)"
ASSET_URL="$(printf '%s' "$REL_JSON" | jq -r --arg p "actions-runner-linux-$ARCH-" \
  '.assets[] | select((.name|startswith($p)) and (.name|endswith(".tar.gz"))) | .browser_download_url' | head -n1)"
if [ -z "$ASSET_URL" ] || [ "$ASSET_URL" = "null" ]; then
  echo "Could not find a linux-$ARCH runner asset in the latest actions/runner release." >&2
  exit 1
fi
ASSET_DIGEST="$(printf '%s' "$REL_JSON" | jq -r --arg u "$ASSET_URL" \
  '.assets[] | select(.browser_download_url==$u) | (.digest // "")')"
echo "== runner release: $(printf '%s' "$REL_JSON" | jq -r .tag_name)  asset: $(basename "$ASSET_URL")"

mkdir -p "$RUNNER_DIR"
cd "$RUNNER_DIR"
if [ ! -x ./config.sh ]; then
  curl -fsSL -o runner.tar.gz "$ASSET_URL"
  if [ -n "$ASSET_DIGEST" ]; then
    echo "${ASSET_DIGEST#sha256:}  runner.tar.gz" | sha256sum -c -
  else
    echo "WARNING: the release API returned no digest for this asset — compare runner.tar.gz against the SHA-256" \
         "printed in the release notes before trusting it."
  fi
  tar xzf runner.tar.gz
  rm -f runner.tar.gz
fi
sudo ./bin/installdependencies.sh

# ---- 3. register + run as a systemd service (GitHub's documented method) ----------------------------------------
./config.sh --unattended --replace \
  --url "$REPO_URL" --token "$RUNNER_TOKEN" \
  --name "$RUNNER_NAME" --labels "$RUNNER_LABELS"
sudo ./svc.sh install
sudo ./svc.sh start
sudo ./svc.sh status | head -n 5 || true

cat <<EOF

== DONE. The runner "$RUNNER_NAME" is registered with labels: $RUNNER_LABELS
Route the repo's workflows to it with ONE repository variable (Settings -> Secrets and variables -> Actions
-> Variables):
    BANNON_RUNNER      = bannon        (every gate, native test, Pages deploy, automerge ...)
    BANNON_RUNNER_X64  = bannon-x64    (the Android APK build — only on an x86_64 runner)
Unset a variable to go back to GitHub-hosted runners. Nothing in the workflows has to be edited.
EOF
