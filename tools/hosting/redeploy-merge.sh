#!/bin/bash
# Redeploy lane: local-only merge of PRs #150-153 onto muse/web-upgrade @ c84407a0.
# NEVER PUSHED. Runs on the Oracle VM (direct internet).
set -u
cd /home/ubuntu
rm -rf bannon-redeploy
echo "=== CLONE (blob:none, no-checkout) ==="
git clone --filter=blob:none --no-checkout https://github.com/mhvnsnt/Bannon.git bannon-redeploy || exit 1
cd bannon-redeploy
echo "=== TRUST CHECK: hooks + attributes (plain reads) ==="
ls .git/hooks/
if [ -f .gitattributes ]; then echo "--- .gitattributes:"; cat .gitattributes; else echo "no .gitattributes at root"; fi
git config core.hooksPath /dev/null
echo "=== FETCH branches ==="
git fetch origin muse/web-upgrade muse/web-upgrade-theory-model muse/web-upgrade-physicspull muse/web-upgrade-retargetfix muse/web-upgrade-loadorder muse/web-upgrade-hosting || exit 1
git rev-parse c84407a0 6eec7cde || exit 1
echo "=== SPARSE CHECKOUT ==="
git sparse-checkout init --no-cone
git sparse-checkout set BANNON_v150.html BANNON_v150.src.html 'src/' 'assets/vendor/' 'tools/loadorder/' 'tools/harness/' 'tools/hosting/' 'assets/models/' 'roster.json' 'manifest.json' 'index.html' || exit 1
echo "=== CHECKOUT c84407a0 on local-only branch ==="
git checkout -b muse/web-upgrade-redeploy-local c84407a0 || exit 1
git log --oneline -3
for b in muse/web-upgrade-theory-model muse/web-upgrade-physicspull muse/web-upgrade-retargetfix muse/web-upgrade-loadorder; do
  echo "=== MERGING origin/$b ==="
  git merge --no-ff "origin/$b" -m "redeploy-local: merge $b" || {
    echo "!!! CONFLICT in $b"
    git status --short | head -40
    echo "STOPPING for manual resolution"
    exit 2
  }
  echo "--- merged $b clean"
done
echo "=== ALL MERGES CLEAN ==="
git log --oneline -10
echo "=== DIFF vs 6eec7cde (deployed base) ==="
git diff --stat 6eec7cde | tail -5
git diff --name-only 6eec7cde > /home/ubuntu/redeploy-diff.txt
wc -l /home/ubuntu/redeploy-diff.txt
cat /home/ubuntu/redeploy-diff.txt
echo "=== DISK ==="
df -h / | tail -1
du -sh /home/ubuntu/bannon-redeploy
echo "=== DONE ==="
