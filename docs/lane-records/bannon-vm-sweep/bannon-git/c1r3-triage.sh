#!/bin/bash
# Step 2 re-triage: re-compare easymoves/gamefeel/playtest vs CURRENT origin blob set.
exec > /home/ubuntu/sweep-work/c1r3-triage.txt 2>&1
cd /home/ubuntu/sweep-c2r-bannon || exit 1
echo "== disk:"; df -h / | tail -1
echo "== build fresh blob set from fetched refs:"
git rev-list --objects origin/muse/web-upgrade origin/muse/deploy-2026-11-20 origin/muse/web-upgrade-hosting origin/muse/capture-mocap-gore-retargetfix origin/muse/vm-sweep-c2-evidence-2026-11-21 origin/muse/vm-sweep-c2-research-2026-11-21 2>/dev/null | awk '{print $1}' | sort -u > /tmp/fresh-blobs.txt
wc -l < /tmp/fresh-blobs.txt
sort -u /home/ubuntu/sweep-work/all-blobs.txt /tmp/fresh-blobs.txt > /tmp/union-blobs.txt
echo "union blobs: $(wc -l < /tmp/union-blobs.txt)"
echo "== dir mtimes (changed since 14:20?):"
find /home/ubuntu/bannon-easymoves /home/ubuntu/gamefeel /home/ubuntu/bannon-playtest -newer /home/ubuntu/sweep-work/all-blobs.txt -type f 2>/dev/null | head -20; echo "(newer-than-1419 files above, if any)"
echo "== sizes:"
du -sh /home/ubuntu/bannon-easymoves /home/ubuntu/gamefeel /home/ubuntu/bannon-playtest
du -sh /home/ubuntu/bannon-playtest/* 2>/dev/null
du -sh /home/ubuntu/bannon-easymoves/* /home/ubuntu/gamefeel/* 2>/dev/null
# fast compare function: hash all files under a dir, comm vs union set
compare() {
  label="$1"; dir="$2"; excl="$3"
  if [ -n "$excl" ]; then find "$dir" -type f | grep -v -E "$excl" > /tmp/$label.files; else find "$dir" -type f > /tmp/$label.files; fi
  : > /tmp/$label.hashes
  while IFS= read -r f; do h=$(git hash-object "$f" 2>/dev/null); echo "$h $f" >> /tmp/$label.hashes; done < /tmp/$label.files
  awk '{print $1}' /tmp/$label.hashes | sort > /tmp/$label.hashonly
  comm -23 /tmp/$label.hashonly /tmp/union-blobs.txt > /tmp/$label.unique-hashes
  : > /home/ubuntu/sweep-work/c1r3-$label.unique
  while IFS= read -r h; do grep "^$h " /tmp/$label.hashes | cut -d' ' -f2- >> /home/ubuntu/sweep-work/c1r3-$label.unique; done < /tmp/$label.unique-hashes
  echo "== $label: total=$(wc -l < /tmp/$label.files) unique=$(wc -l < /home/ubuntu/sweep-work/c1r3-$label.unique) unique_bytes=$(du -cb $(cat /home/ubuntu/sweep-work/c1r3-$label.unique 2>/dev/null) 2>/dev/null | tail -1 | cut -f1)"
}
compare easymoves /home/ubuntu/bannon-easymoves 'node_modules|__pycache__|\.pyc$'
compare gamefeel /home/ubuntu/gamefeel 'node_modules|dist/'
compare gamefeel-dist /home/ubuntu/gamefeel/dist ''
compare playtest-nodist /home/ubuntu/bannon-playtest 'node_modules|/dist/'
compare playtest-dist /home/ubuntu/bannon-playtest/dist ''
echo "== c1r3-easymoves.unique:"; cat /home/ubuntu/sweep-work/c1r3-easymoves.unique
echo "== c1r3-gamefeel.unique:"; cat /home/ubuntu/sweep-work/c1r3-gamefeel.unique
echo "== c1r3-gamefeel-dist.unique:"; cat /home/ubuntu/sweep-work/c1r3-gamefeel-dist.unique
echo "== c1r3-playtest-nodist.unique count:"; wc -l < /home/ubuntu/sweep-work/c1r3-playtest-nodist.unique
echo "== c1r3-playtest-dist.unique count + breakdown:"
wc -l < /home/ubuntu/sweep-work/c1r3-playtest-dist.unique
grep -E '\.(png|jpg|json)$' /home/ubuntu/sweep-work/c1r3-playtest-dist.unique | head -40
echo "== playtest dist top-level:"; ls /home/ubuntu/bannon-playtest/dist/ | head -30
echo "== playtest dist evidence-ish files (reports/pngs anywhere in dist):"
find /home/ubuntu/bannon-playtest/dist -type f \( -name '*report*.json' -o -name '*.png' \) | head -30
echo "== done"
