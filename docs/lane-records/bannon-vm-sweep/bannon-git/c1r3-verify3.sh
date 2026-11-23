#!/bin/bash
exec > /home/ubuntu/sweep-work/c1r3-verify3.txt 2>&1
cd /home/ubuntu/sweep-c2r-bannon || exit 1
echo "== 2733023a diff files (count + non-frames):"
git diff-tree --no-commit-id --name-only -r 2733023a | wc -l
git diff-tree --no-commit-id --name-only -r 2733023a | grep -v 'frames/' ; echo "(non-frames above)"
echo "== filename diff: cap-visuals.files vs frames/ tree:"
sed 's|/home/ubuntu/bannon-capture/visuals/||' /home/ubuntu/sweep-work/cap-visuals.files | sort > /tmp/capvis.txt
git ls-tree -r --name-only origin/muse/capture-mocap-gore-retargetfix -- docs/evidence/gore_capture_retargetfix_2026-11-20/frames/ | sed 's|docs/evidence/gore_capture_retargetfix_2026-11-20/frames/||' | sort > /tmp/frames.txt
echo "capvis count: $(wc -l < /tmp/capvis.txt), frames count: $(wc -l < /tmp/frames.txt)"
echo "-- in VM visuals but NOT in repo frames:"; comm -23 /tmp/capvis.txt /tmp/frames.txt
echo "-- in repo frames but NOT in VM visuals:"; comm -13 /tmp/capvis.txt /tmp/frames.txt
echo "== 14 frames blobs NOT in all-blobs.txt (which files?):"
git ls-tree -r origin/muse/capture-mocap-gore-retargetfix -- docs/evidence/gore_capture_retargetfix_2026-11-20/frames/ | while read mode type hash path; do grep -q "^$hash$" /home/ubuntu/sweep-work/all-blobs.txt || echo "$path"; done
echo "== live www: all 46 A/B clip names present as .jgz?"
missing=0
for f in $(sed 's|/home/ubuntu/bannon-ab-old/assets/moves/clips/||' /home/ubuntu/sweep-work/ab-old.unique); do [ -f "/var/www/bannon/assets/moves/clips/$f" ] || { echo "MISSING live: $f"; missing=$((missing+1)); }; done
echo "missing count: $missing"
echo "== gunzip-compare all 46 live .jgz vs landed JSONs in 64fe871e:"
match=0; differ=0
for f in $(sed 's|/home/ubuntu/bannon-ab-old/assets/moves/clips/||' /home/ubuntu/sweep-work/ab-old.unique); do
  j="${f%.jgz}"
  gz=$(zcat /var/www/bannon/assets/moves/clips/$f 2>/dev/null | git hash-object --stdin 2>/dev/null)
  landed=$(git ls-tree 64fe871e -- assets/moves/clips/$j | awk '{print $3}')
  if [ "$gz" = "$landed" ]; then match=$((match+1)); else differ=$((differ+1)); echo "CONTENT-DIFFER: $f gz=$gz landed=$landed"; fi
done
echo "content match: $match, differ: $differ"
echo "== live .jgz blobs in all-blobs.txt?"
inblobs=0; notin=0
for f in $(sed 's|/home/ubuntu/bannon-ab-old/assets/moves/clips/||' /home/ubuntu/sweep-work/ab-old.unique); do
  h=$(git hash-object /var/www/bannon/assets/moves/clips/$f 2>/dev/null)
  if grep -q "^$h$" /home/ubuntu/sweep-work/all-blobs.txt; then inblobs=$((inblobs+1)); else notin=$((notin+1)); fi
done
echo "live jgz blobs in 14:19 all-blobs: $inblobs, not in: $notin"
echo "== package.json/lock in repo trees:"
for b in muse/capture-mocap-gore-retargetfix muse/web-upgrade; do echo "-- $b:"; git ls-tree -r --name-only origin/$b | grep -E '^package' | head -3; done
echo "== git credential helper:"; git config --global --get credential.helper; git config --get credential.helper; ls ~/.git-credentials 2>/dev/null && echo HAS_GIT_CREDENTIALS_FILE || echo NO_GIT_CREDENTIALS_FILE
echo "== done"
