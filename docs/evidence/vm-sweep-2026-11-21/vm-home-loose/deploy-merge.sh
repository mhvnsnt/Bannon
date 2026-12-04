#!/bin/bash
# Deploy coordinator: merge 18 landed PR branches onto muse/web-upgrade @ 2bf2c80e
# into muse/deploy-2026-11-20. Runs ON the Oracle VM (direct internet).
# STOPS on first conflict (exit 2) for manual resolution. NEVER touches
# main or muse/web-upgrade. Never touches the raw push.
set -u
cd /home/ubuntu/bannon-redeploy
git config core.hooksPath /dev/null
echo "=== FETCH branches ==="
git fetch origin muse/web-upgrade \
  muse/web-upgrade-theory-model muse/web-upgrade-physicspull \
  muse/web-upgrade-retargetfix muse/web-upgrade-loadorder muse/web-upgrade-hosting \
  muse/web-upgrade-variants muse/web-upgrade-easymoves muse/web-upgrade-coverage \
  muse/web-upgrade-converterv3 muse/web-upgrade-ropefix \
  muse/web-upgrade-exertion-a muse/web-upgrade-exertion-b muse/web-upgrade-exertion-c \
  muse/web-upgrade-exertion-e muse/2k26-cliplink muse/2k26-ui \
  muse/playability-phone muse/model-mapping muse/web-upgrade-2kcrowd || exit 1
git rev-parse origin/muse/web-upgrade || exit 1
echo "=== SPARSE CHECKOUT (366 union files) ==="
git sparse-checkout set $(cat /home/ubuntu/deploy-files.txt) || exit 1
echo "=== CHECKOUT deploy branch @ origin/muse/web-upgrade ==="
git checkout -B muse/deploy-2026-11-20 origin/muse/web-upgrade || exit 1
git log --oneline -1
for b in \
  muse/web-upgrade-loadorder \
  muse/playability-phone \
  muse/web-upgrade-theory-model \
  muse/web-upgrade-physicspull \
  muse/web-upgrade-retargetfix \
  muse/web-upgrade-hosting \
  muse/web-upgrade-variants \
  muse/web-upgrade-easymoves \
  muse/web-upgrade-converterv3 \
  muse/web-upgrade-coverage \
  muse/web-upgrade-ropefix \
  muse/web-upgrade-exertion-a \
  muse/web-upgrade-exertion-b \
  muse/web-upgrade-exertion-c \
  muse/web-upgrade-exertion-e \
  muse/2k26-cliplink \
  muse/2k26-ui \
  muse/model-mapping \
  muse/web-upgrade-2kcrowd ; do
  echo "=== MERGING origin/$b ==="
  git merge --no-ff "origin/$b" -m "deploy-2026-11-20: merge $b" || {
    echo "!!! CONFLICT in $b"
    git status --short | head -40
    echo "STOPPING for manual resolution"
    exit 2
  }
  echo "--- merged $b clean"
done
echo "=== ALL MERGES CLEAN ==="
git log --oneline -12
echo "=== DISK ==="
df -h / | tail -1
du -sh /home/ubuntu/bannon-redeploy
echo "=== DONE ==="
