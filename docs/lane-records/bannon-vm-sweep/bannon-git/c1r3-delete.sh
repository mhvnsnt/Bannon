#!/bin/bash
# Sample blob verification (pushed branch vs on-disk sources), then delete verified dirs.
exec > /home/ubuntu/sweep-work/c1r3-delete.txt 2>&1
cd /home/ubuntu/sweep-c2r-bannon || exit 1
BRANCH=muse/vm-sweep-c1-evidence-2026-11-21
echo "== disk before:"; df -h / | tail -1
echo "== sample blob verification (on-disk hash vs pushed-branch blob):"
check() {
  src="$1"; rp="$2"
  a=$(git hash-object "$src" 2>/dev/null)
  b=$(git ls-tree origin/$BRANCH -- "$rp" | awk '{print $3}')
  if [ "$a" = "$b" ] && [ -n "$a" ]; then echo "MATCH $rp $a"; else echo "MISMATCH $rp disk=$a pushed=$b"; fi
}
check /home/ubuntu/bannon-easymoves/docs/handoff/web-upgrade-easymoves.md docs/handoff/web-upgrade-easymoves.md
check /home/ubuntu/gamefeel/dist/playtest/gamefeel_gate_1795142759179/heavy-strike-impact.png docs/evidence/vm-sweep-c1-2026-11-21/gamefeel/gamefeel_gate_1795142759179/heavy-strike-impact.png
check /home/ubuntu/gamefeel/dist/playtest/gamefeel_gate_1795142759179/gamefeel_gate_report.json docs/evidence/vm-sweep-c1-2026-11-21/gamefeel/gamefeel_gate_1795142759179/gamefeel_gate_report.json
check /home/ubuntu/bannon-playtest/probe-rope-stress-m2c.json docs/evidence/vm-sweep-c1-2026-11-21/playtest-ropefix/logs/probe-rope-stress-m2c.json
check /home/ubuntu/bannon-playtest/tools/harness/probe_rope_settle.cjs tools/harness/probe_rope_settle.cjs
check /home/ubuntu/bannon-playtest/dist/playtest/hosting_1795164022432/14-pantera-procedural.png docs/evidence/vm-sweep-c1-2026-11-21/playtest-hosting/hosting_1795164022432/14-pantera-procedural.png
check /home/ubuntu/bannon-playtest/dist/playtest/hosting_1795164022432/hosting_playtest.json docs/evidence/vm-sweep-c1-2026-11-21/playtest-hosting/hosting_1795164022432/hosting_playtest.json
echo "== sizes before delete:"
du -sh /home/ubuntu/sweep-c2r-ppp /home/ubuntu/ppp-c2 /home/ubuntu/bannon-easymoves /home/ubuntu/gamefeel /home/ubuntu/bannon-playtest /home/ubuntu/c1r3-stage
echo "== deleting..."
rm -rf /home/ubuntu/sweep-c2r-ppp /home/ubuntu/ppp-c2 /home/ubuntu/bannon-easymoves /home/ubuntu/gamefeel /home/ubuntu/bannon-playtest /home/ubuntu/c1r3-stage
rm -f /tmp/c1r3-index /tmp/c1r3-verify.sh /tmp/c1r3-verify2.sh /tmp/c1r3-verify3.sh /tmp/c1r3-verify4.sh /tmp/c1r3-triage.sh /tmp/c1r3-triage2.sh /tmp/c1r3-triage3.sh /tmp/c1r3-stage.sh /tmp/c1r3-push.sh /tmp/frames-blobs.txt /tmp/allblobs-sorted.txt /tmp/fresh-blobs.txt /tmp/union-blobs.txt /tmp/capvis.txt /tmp/frames.txt /tmp/*.hashes /tmp/*.check /tmp/*.check.err /tmp/*.files /tmp/*.hashonly /tmp/*.unique-hashes
echo "== confirm gone:"
for d in sweep-c2r-ppp ppp-c2 bannon-easymoves gamefeel bannon-playtest c1r3-stage; do [ -e /home/ubuntu/$d ] && echo "STILL EXISTS $d" || echo "GONE $d"; done
echo "== disk after:"; df -h / | tail -1
echo "== sweep-c2r-bannon still present (deleted last, after PR):"; du -sh /home/ubuntu/sweep-c2r-bannon
echo "== done"
