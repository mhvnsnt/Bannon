#!/bin/bash
cd /home/ubuntu/sweep-c2r-bannon || exit 1
exec > /home/ubuntu/sweep-work/c1r3-verify.txt 2>&1
echo "== fetch refspec:"; git config remote.origin.fetch
git fetch --no-tags origin muse/capture-mocap-gore-retargetfix:refs/remotes/origin/muse/capture-mocap-gore-retargetfix muse/deploy-2026-11-20:refs/remotes/origin/muse/deploy-2026-11-20 muse/web-upgrade-hosting:refs/remotes/origin/muse/web-upgrade-hosting muse/vm-sweep-c2-evidence-2026-11-21:refs/remotes/origin/muse/vm-sweep-c2-evidence-2026-11-21 2>&1 | tail -2
echo "== tips:"
for b in muse/capture-mocap-gore-retargetfix muse/deploy-2026-11-20 muse/web-upgrade-hosting muse/vm-sweep-c2-evidence-2026-11-21 muse/web-upgrade muse/vm-sweep-c2-research-2026-11-21; do echo "$b $(git rev-parse origin/$b 2>&1)"; done
echo "== 64fe871e diff files:"; git diff-tree --no-commit-id --name-only -r 64fe871e
echo "== 5c224fd2 diff files:"; git diff-tree --no-commit-id --name-only -r 5c224fd2
echo "== 29331f3b:"; git cat-file -t 29331f3b; git log --oneline -1 29331f3b
echo "== kaykit:"
echo -n "29331f3b: "; git ls-tree 29331f3b -- assets/js/bannon_kaykit.js
echo -n "9cfb506e: "; git ls-tree 9cfb506e -- assets/js/bannon_kaykit.js
echo -n "web-upgrade: "; git ls-tree origin/muse/web-upgrade -- assets/js/bannon_kaykit.js
echo "== kaykit log deploy branch:"; git log --oneline origin/muse/deploy-2026-11-20 -- assets/js/bannon_kaykit.js | head
echo "== kaykit log web-upgrade:"; git log --oneline origin/muse/web-upgrade -- assets/js/bannon_kaykit.js | head -5
echo "== jgz on capture branch:"; git ls-tree -r --name-only origin/muse/capture-mocap-gore-retargetfix | grep -c '\.jgz$'
echo "== jgz on web-upgrade:"; git ls-tree -r --name-only origin/muse/web-upgrade | grep -c '\.jgz$'
echo "== jgz sample web-upgrade:"; git ls-tree -r --name-only origin/muse/web-upgrade | grep '\.jgz$' | head -5
echo "== AKI json count capture branch:"; git ls-tree -r --name-only origin/muse/capture-mocap-gore-retargetfix | grep -c 'assets/moves/clips/AKI_.*\.json$'
echo "== gore paths on evidence branch:"; git ls-tree -r --name-only origin/muse/vm-sweep-c2-evidence-2026-11-21 | grep -i 'gore' | head -20
echo "== gore_impact/probe-gore in fetched trees:"
for b in muse/capture-mocap-gore-retargetfix muse/web-upgrade muse/vm-sweep-c2-evidence-2026-11-21; do echo "-- $b:"; git ls-tree -r --name-only origin/$b | grep -iE 'gore_impact|gore_aftermath|aki_gore_gate|probe-gore|probe_gore' | head; done
echo "== live www jgz:"; ls /var/www/bannon/assets/moves/clips/ 2>/dev/null | grep -c '\.jgz$'; ls /var/www/bannon/assets/moves/clips/ 2>/dev/null | head -5
echo "== live www kaykit hash:"; git hash-object /var/www/bannon/assets/js/bannon_kaykit.js 2>/dev/null; ls -la /var/www/bannon/assets/js/bannon_kaykit.js 2>/dev/null
echo "== VM fs search lost files:"; find /home/ubuntu /var/www -xdev \( -name 'gore_impact_*.png' -o -name 'gore_aftermath.png' -o -name 'aki_gore_gate_report.json' -o -name 'probe_gore.cjs' -o -name 'run_captures.sh' \) 2>/dev/null | grep -v sweep-work | head -20; echo "(search done)"
echo "== clone status c2r-bannon:"; git status --porcelain | grep -c '^??'; git stash list | wc -l; git branch -vv
echo "== done"
