#!/bin/bash
exec > /home/ubuntu/sweep-work/c1r3-triage3.txt 2>&1
cd /home/ubuntu/sweep-c2r-bannon || exit 1
echo "== disk:"; df -h / | tail -1
echo "== playtest-dist.unique sizes (total + by type):"
du -cb $(cat /home/ubuntu/sweep-work/playtest-dist.unique) 2>/dev/null | tail -1
echo "-- png count/size:"; grep '\.png$' /home/ubuntu/sweep-work/playtest-dist.unique | wc -l; du -cb $(grep '\.png$' /home/ubuntu/sweep-work/playtest-dist.unique) 2>/dev/null | tail -1
echo "-- json count/size:"; grep '\.json$' /home/ubuntu/sweep-work/playtest-dist.unique | wc -l; du -cb $(grep '\.json$' /home/ubuntu/sweep-work/playtest-dist.unique) 2>/dev/null | tail -1
echo "-- other files:"; grep -v -E '\.(png|json)$' /home/ubuntu/sweep-work/playtest-dist.unique
echo "== batch-check playtest-dist.unique blobs on origin:"
: > /tmp/pd.hashes
while IFS= read -r f; do if [ -f "$f" ]; then h=$(git hash-object "$f" 2>/dev/null); echo "$h $f" >> /tmp/pd.hashes; else echo "MISSING-DISK: $f"; fi; done < /home/ubuntu/sweep-work/playtest-dist.unique
awk '{print $1}' /tmp/pd.hashes | git cat-file --batch-check > /tmp/pd.check 2>/tmp/pd.check.err
: > /home/ubuntu/sweep-work/c1r3-playtest-dist.landed; : > /home/ubuntu/sweep-work/c1r3-playtest-dist.unlanded
while IFS= read -r line; do
  h=$(echo "$line" | awk '{print $1}'); st=$(echo "$line" | awk '{print $2}')
  f=$(grep "^$h " /tmp/pd.hashes | cut -d' ' -f2-)
  if [ "$st" = "missing" ]; then echo "$f" >> /home/ubuntu/sweep-work/c1r3-playtest-dist.unlanded; else echo "$f" >> /home/ubuntu/sweep-work/c1r3-playtest-dist.landed; fi
done < /tmp/pd.check
sort -u -o /home/ubuntu/sweep-work/c1r3-playtest-dist.unlanded /home/ubuntu/sweep-work/c1r3-playtest-dist.unlanded
sort -u -o /home/ubuntu/sweep-work/c1r3-playtest-dist.landed /home/ubuntu/sweep-work/c1r3-playtest-dist.landed
echo "LANDED=$(wc -l < /home/ubuntu/sweep-work/c1r3-playtest-dist.landed) UNLANDED=$(wc -l < /home/ubuntu/sweep-work/c1r3-playtest-dist.unlanded)"
echo "-- unlanded bytes: $(du -cb $(cat /home/ubuntu/sweep-work/c1r3-playtest-dist.unlanded) 2>/dev/null | tail -1 | cut -f1)"
echo "-- unlanded list:"; cat /home/ubuntu/sweep-work/c1r3-playtest-dist.unlanded
echo "== gamefeel package.json:"; cat /home/ubuntu/gamefeel/package.json
echo "== docs/handoff/web-upgrade-easymoves.md on web-upgrade?:"; git ls-tree origin/muse/web-upgrade -- docs/handoff/web-upgrade-easymoves.md || echo "(not on web-upgrade)"
echo "== gitleaks on VM:"; find /home/ubuntu /usr/local/bin /opt -maxdepth 4 -name 'gitleaks*' 2>/dev/null | head; ls /home/ubuntu/bin 2>/dev/null | head
echo "== PPP clone verification:"
cd /home/ubuntu/sweep-c2r-ppp && git fetch --no-tags origin muse/ppp-visuals-probes-20261121:refs/remotes/origin/muse/ppp-visuals-probes-20261121 main:refs/remotes/origin/main 2>&1 | tail -2
echo "-- ppp tip: local 2b28570b vs origin probe branch: $(git rev-parse origin/muse/ppp-visuals-probes-20261121 2>&1)"
echo "-- ppp local branches:"; git branch -vv
echo "-- ppp untracked count: $(git status --porcelain | grep -c '^??')"; echo "-- ppp stash: $(git stash list | wc -l)"
echo "-- ppp status sample:"; git status --porcelain | head -3; git status --porcelain | wc -l
cd /home/ubuntu/ppp-c2 && git fetch --no-tags origin main:refs/remotes/origin/main 2>&1 | tail -1
echo "-- ppp-c2 main: local $(git rev-parse HEAD) vs origin $(git rev-parse origin/main)"
echo "-- ppp-c2 branches:"; git branch -vv; echo "-- ppp-c2 untracked: $(git status --porcelain | grep -c '^??') stash: $(git stash list | wc -l)"
echo "== done"
