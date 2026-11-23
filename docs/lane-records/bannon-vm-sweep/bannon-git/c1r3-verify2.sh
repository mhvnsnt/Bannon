#!/bin/bash
cd /home/ubuntu/sweep-c2r-bannon || exit 1
exec > /home/ubuntu/sweep-work/c1r3-verify2.txt 2>&1
echo "== capture branch log:"; git log --oneline origin/muse/capture-mocap-gore-retargetfix | head -8
echo "== parent of 64fe871e:"; git log --oneline -1 64fe871e^
echo "== when frames/ added (diff-filter=A):"; git log --diff-filter=A --oneline --format='%h %ad %s' --date=iso origin/muse/capture-mocap-gore-retargetfix -- 'docs/evidence/gore_capture_retargetfix_2026-11-20/frames/' | head
echo "== frames/ file count on capture branch:"; git ls-tree -r --name-only origin/muse/capture-mocap-gore-retargetfix -- docs/evidence/gore_capture_retargetfix_2026-11-20/frames/ | wc -l
echo "== frames/ subdirs:"; git ls-tree -r --name-only origin/muse/capture-mocap-gore-retargetfix -- docs/evidence/gore_capture_retargetfix_2026-11-20/frames/ | cut -d/ -f3 | sort | uniq -c
echo "== gore-gate/playtest_report.json present?:"; git ls-tree -r --name-only origin/muse/capture-mocap-gore-retargetfix -- docs/evidence/gore_capture_retargetfix_2026-11-20/frames/gore-gate/
echo "== frames blobs in 14:19 all-blobs.txt?:"; git ls-tree -r origin/muse/capture-mocap-gore-retargetfix -- docs/evidence/gore_capture_retargetfix_2026-11-20/frames/ | awk '{print $3}' | sort > /tmp/frames-blobs.txt; wc -l < /tmp/frames-blobs.txt; sort /home/ubuntu/sweep-work/all-blobs.txt > /tmp/allblobs-sorted.txt; comm -12 /tmp/frames-blobs.txt /tmp/allblobs-sorted.txt | wc -l
echo "== fetch 29331f3b:"; git fetch --no-tags origin 29331f3b 2>&1 | tail -1; git cat-file -t 29331f3b 2>&1; git log --oneline -1 29331f3b 2>&1
echo -n "== kaykit at 29331f3b: "; git ls-tree 29331f3b -- assets/js/bannon_kaykit.js 2>&1
echo "== is 29331f3b ancestor of 9cfb506e?:"; git merge-base --is-ancestor 29331f3b 9cfb506e && echo YES || echo NO
echo "== 7f5c83f7 parents:"; git log --format='%H parents:%P %s' -1 7f5c83f7 2>&1
echo "== jgz on deploy branch:"; git ls-tree -r --name-only origin/muse/deploy-2026-11-20 | grep -c '\.jgz$'
echo "== AKI jgz on deploy branch:"; git ls-tree -r --name-only origin/muse/deploy-2026-11-20 -- assets/moves/clips/ | grep -c 'AKI_.*\.jgz$'
echo "== live www AKI jgz count:"; ls /var/www/bannon/assets/moves/clips/ | grep -c 'AKI_.*\.jgz$'
echo "== live jgz hash vs deploy blob (sample 5):"
for f in AKI_SPEAR_P1.json.jgz AKI_STANCE.json.jgz AKI_GERMAN_SUPLEX_PIN_P1.json.jgz AKI_ANGLE_SLAM_P1.json.jgz AKI_FROG_SPLASH_P1__RECV.json.jgz; do
  live=$(git hash-object /var/www/bannon/assets/moves/clips/$f 2>/dev/null)
  dep=$(git ls-tree origin/muse/deploy-2026-11-20 -- assets/moves/clips/$f | awk '{print $3}')
  if [ "$live" = "$dep" ]; then echo "$f MATCH $live"; else echo "$f DIFFER live=$live deploy=$dep"; fi
done
echo "== gunzip check: live AKI_SPEAR_P1.jgz content vs landed JSON blob:"
zcat /var/www/bannon/assets/moves/clips/AKI_SPEAR_P1.json.jgz 2>/dev/null | git hash-object --stdin
git ls-tree 64fe871e -- assets/moves/clips/AKI_SPEAR_P1.json | awk '{print $3}'
echo "== probe_gore.cjs / run_captures.sh in repo trees:"
for b in muse/capture-mocap-gore-retargetfix muse/web-upgrade muse/deploy-2026-11-20; do echo "-- $b:"; git ls-tree -r --name-only origin/$b | grep -E 'probe_gore|run_captures' | head; done
echo "== BANNON_v150.html blobs:"; for r in origin/muse/web-upgrade origin/muse/deploy-2026-11-20 origin/muse/capture-mocap-gore-retargetfix; do echo -n "$r: "; git ls-tree $r -- BANNON_v150.html | awk '{print $3}'; done
echo "== /var/www/bannon deploy marker:"; ls -a /var/www/bannon/ | head -20; cat /var/www/bannon/.deploy* 2>/dev/null | head; ls /var/www/bannon/*.md 2>/dev/null | head
echo "== live www BANNON_v150.html hash:"; git hash-object /var/www/bannon/BANNON_v150.html 2>/dev/null
echo "== done"
