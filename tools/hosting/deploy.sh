#!/usr/bin/env bash
# tools/hosting/deploy.sh — deploy the Bannon web game to the Oracle VM.
#
#   tools/hosting/deploy.sh [--stage DIR] [--skip-build] [--skip-nginx]
#
# Target: bannon-oracle-vm (132.145.194.139), served as a PATH under the
# existing arcade nginx sites — http://132.145.194.139/bannon/ (port 80,
# primary) and https://132-145-194-139.nip.io:8443/bannon/ (arcade lane's
# Let's Encrypt TLS site, added 2026-11-19). No new port of our own.
# Deploy root on the VM is /var/www/bannon/ (separate from /var/www/arcade/;
# the arcade tree is never touched). The only arcade-lane files edited are
# /etc/nginx/sites-available/arcade and arcade-tls, and only to INSERT the
# /bannon/ location block (idempotent; a timestamped backup is kept).
#
# Steps: (1) build the deploy tree (build_deploy_tree.py); (2) rsync it to
# /var/www/bannon/ (with --chmod so nginx/www-data can read it — workspace
# files are group-only by default); (3) one SSH call that creates the dir,
# installs the nginx location if absent, runs nginx -t, reloads nginx, and
# smoke-checks the game + the arcade root.
#
# SSH goes through the sandbox HTTP CONNECT tunnel (direct SSH is blocked).
# Each SSH exec may trigger an approval card — the deploy is batched into
# one rsync + one SSH session on purpose.
set -euo pipefail

REPO="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
VM="ubuntu@132.145.194.139"
SSH_OPTS=(-o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" -o IdentitiesOnly=yes -i "$HOME/.ssh/id_ed25519" -o StrictHostKeyChecking=accept-new -o ConnectTimeout=30)
STAGE="$REPO/dist-bannon"
SKIP_BUILD=0
SKIP_NGINX=0

while [ $# -gt 0 ]; do
  case "$1" in
    --stage) STAGE="$2"; shift 2 ;;
    --skip-build) SKIP_BUILD=1; shift ;;
    --skip-nginx) SKIP_NGINX=1; shift ;;
    *) echo "unknown arg: $1" >&2; exit 2 ;;
  esac
done

if [ "$SKIP_BUILD" -eq 0 ]; then
  python3 "$REPO/tools/hosting/build_deploy_tree.py" --repo "$REPO" --out "$STAGE"
fi
[ -f "$STAGE/BANNON_v150.html" ] || { echo "no engine in $STAGE — build first" >&2; exit 1; }

echo "--- rsync to $VM:/var/www/bannon/ ---"
# Create the target dir (root-owned /var/www) before rsync runs as ubuntu.
ssh "${SSH_OPTS[@]}" "$VM" 'sudo -n mkdir -p /var/www/bannon && sudo -n chown ubuntu:ubuntu /var/www/bannon && df -h / | tail -1'
# -z: the sandbox tunnel moves ~0.7 MB/s uncompressed; the tree is mostly
# JSON clips + GLB/FBX, which compress well enough to matter. rsync resumes
# cleanly on re-run (already-sent files match on size+mtime and are skipped).
rsync -avz --chmod=Du+rwx,go+rx,Fu+rw,go+r --delete \
  -e "ssh -o ProxyCommand=\"nc -X connect -x 198.19.0.1:3128 %h %p\" -o IdentitiesOnly=yes -i $HOME/.ssh/id_ed25519 -o StrictHostKeyChecking=accept-new" \
  "$STAGE/" "$VM:/var/www/bannon/"
# --delete is safe here: /var/www/bannon is OUR dir (created by this script),
# never the arcade tree.

if [ "$SKIP_NGINX" -eq 1 ]; then
  echo "--- nginx step skipped (--skip-nginx) ---"
  exit 0
fi

echo "--- nginx install + reload + smoke check (one SSH session) ---"
ssh "${SSH_OPTS[@]}" "$VM" 'bash -s' <<'REMOTE'
set -euo pipefail
# Install the location in BOTH arcade vhosts (port 80 + TLS 8443) so the
# game is served on HTTPS too once the arcade lane's OCI 8443 ingress
# rule lands (public 8443 is blocked at the cloud security list as of
# 2026-11-19; local 8443 works). Each file holds exactly one server block.
for SITE in /etc/nginx/sites-available/arcade /etc/nginx/sites-available/arcade-tls; do
  [ -f "$SITE" ] || { echo "no $SITE — skipping"; continue; }
  if ! grep -q 'location /bannon/' "$SITE"; then
    echo "installing /bannon/ location into $SITE"
    sudo -n cp "$SITE" "$SITE.bak-$(date +%Y%m%d-%H%M%S)"
    sudo -n python3 - "$SITE" <<'PY'
import sys
path = sys.argv[1]
with open(path) as f:
    text = f.read()
# NOTE: no try_files here — try_files resolves against `root`, not `alias`,
# so inside an alias location it looks under the arcade root and 404s
# everything (found live 2026-11-19: all /bannon/ URLs 404'd until the
# try_files line was removed). alias + index serves files directly; a
# missing file 404s naturally.
block = """    location /bannon/ {
        alias /var/www/bannon/;
        index index.html;
    }
"""
# Insert before the final closing brace of the server block.
idx = text.rstrip().rfind('}')
assert idx > 0, "no closing brace in nginx site file"
text = text[:idx] + block + text[idx:]
with open(path, 'w') as f:
    f.write(text)
print("location block inserted into " + path)
PY
  else
    echo "/bannon/ location already present in $SITE — no nginx edit"
  fi
done
sudo -n nginx -t
sudo -n systemctl reload nginx
echo "--- smoke checks (local curl on the VM) ---"
for u in "http://127.0.0.1/" "http://127.0.0.1/bannon/" "http://127.0.0.1/bannon/BANNON_v150.html" "http://127.0.0.1/bannon/assets/ring/bannon_ring.glb" "http://127.0.0.1/bannon/assets/moves/moveset_sources.json" "http://127.0.0.1/bannon/src/data/model_sources.json" "https://127.0.0.1:8443/bannon/" "https://127.0.0.1:8443/bannon/BANNON_v150.html"; do
  code=$(curl -sk -o /dev/null -w '%{http_code}' --max-time 30 "$u")
  echo "$code $u"
done
REMOTE
echo "--- deploy done: http://132.145.194.139/bannon/ ---"
