#!/bin/bash
# Step 2 re-triage v2: check prior .unique files against CURRENT origin via promisor batch-check.
exec > /home/ubuntu/sweep-work/c1r3-triage2.txt 2>&1
cd /home/ubuntu/sweep-c2r-bannon || exit 1
echo "== disk:"; df -h / | tail -1
echo "== sizes:"; du -sh /home/ubuntu/bannon-easymoves /home/ubuntu/gamefeel /home/ubuntu/bannon-playtest
du -sh /home/ubuntu/bannon-playtest/* 2>/dev/null
du -sh /home/ubuntu/bannon-easymoves/* /home/ubuntu/gamefeel/* 2>/dev/null
echo "== files added to the 3 dirs since 14:19 (newer than all-blobs.txt):"
find /home/ubuntu/bannon-easymoves /home/ubuntu/gamefeel /home/ubuntu/bannon-playtest -newer /home/ubuntu/sweep-work/all-blobs.txt -type f 2>/dev/null | grep -v -E 'node_modules|__pycache__' | head -30
echo "== promisor sanity: known-origin blob + bogus blob:"
git ls-tree origin/muse/capture-mocap-gore-retargetfix -- docs/evidence/gore_capture_retargetfix_2026-11-20/frames/gore-gate/gore_impact_1.png | awk '{print $3}' | git cat-file --batch-check
echo "0000000000000000000000000000000000000001" | git cat-file --batch-check
# check one unique-list: hash each file, batch-check, split landed vs unlanded
check_list() {
  label="$1"; list="$2"
  : > /tmp/$label.hashes; : > /tmp/$label.missing-disk
  while IFS= read -r f; do
    if [ -f "$f" ]; then h=$(git hash-object "$f" 2>/dev/null); echo "$h $f" >> /tmp/$label.hashes; else echo "$f" >> /tmp/$label.missing-disk; fi
  done < "$list"
  awk '{print $1}' /tmp/$label.hashes | git cat-file --batch-check > /tmp/$label.check 2>/tmp/$label.check.err
  : > /home/ubuntu/sweep-work/c1r3-$label.landed; : > /home/ubuntu/sweep-work/c1r3-$label.unlanded
  while IFS= read -r line; do
    h=$(echo "$line" | awk '{print $1}'); st=$(echo "$line" | awk '{print $2}')
    f=$(grep "^$h " /tmp/$label.hashes | cut -d' ' -f2-)
    if [ "$st" = "missing" ]; then echo "$f" >> /home/ubuntu/sweep-work/c1r3-$label.unlanded; else echo "$f" >> /home/ubuntu/sweep-work/c1r3-$label.landed; fi
  done < /tmp/$label.check
  echo "== $label: total=$(wc -l < "$list") on-disk=$(wc -l < /tmp/$label.hashes) missing-disk=$(wc -l < /tmp/$label.missing-disk) LANDED=$(wc -l < /home/ubuntu/sweep-work/c1r3-$label.landed) UNLANDED=$(wc -l < /home/ubuntu/sweep-work/c1r3-$label.unlanded)"
  echo "-- unlanded bytes: $(du -cb $(cat /home/ubuntu/sweep-work/c1r3-$label.unlanded 2>/dev/null) 2>/dev/null | tail -1 | cut -f1)"
  echo "-- check errors:"; head -3 /tmp/$label.check.err
}
check_list easymoves /home/ubuntu/sweep-work/easymoves.unique
check_list gamefeel /home/ubuntu/sweep-work/gamefeel.unique
check_list gamefeel-dist /home/ubuntu/sweep-work/gamefeel-dist.unique
check_list playtest-logs /home/ubuntu/sweep-work/playtest-logs.unique
echo "== UNLANDED easymoves:"; cat /home/ubuntu/sweep-work/c1r3-easymoves.unlanded
echo "== UNLANDED gamefeel:"; cat /home/ubuntu/sweep-work/c1r3-gamefeel.unlanded
echo "== UNLANDED gamefeel-dist:"; cat /home/ubuntu/sweep-work/c1r3-gamefeel-dist.unlanded
echo "== UNLANDED playtest-logs:"; cat /home/ubuntu/sweep-work/c1r3-playtest-logs.unlanded
echo "== LANDED (now on origin) easymoves:"; cat /home/ubuntu/sweep-work/c1r3-easymoves.landed
echo "== LANDED gamefeel:"; cat /home/ubuntu/sweep-work/c1r3-gamefeel.landed
echo "== LANDED gamefeel-dist:"; cat /home/ubuntu/sweep-work/c1r3-gamefeel-dist.landed
echo "== LANDED playtest-logs count:"; wc -l < /home/ubuntu/sweep-work/c1r3-playtest-logs.landed
echo "== playtest dist structure:"; ls /home/ubuntu/bannon-playtest/dist/ | head -30; echo "-- dist subdir sizes:"; du -sh /home/ubuntu/bannon-playtest/dist/* 2>/dev/null | head -20
echo "== playtest-dist.unique evidence-ish (reports/pngs/json-reports):"
grep -E 'report|gate|\.png$' /home/ubuntu/sweep-work/playtest-dist.unique | head -40
echo "== playtest-dist.unique total + size estimate:"; wc -l < /home/ubuntu/sweep-work/playtest-dist.unique
echo "== done"
