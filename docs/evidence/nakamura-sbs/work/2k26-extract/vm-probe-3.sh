#!/bin/bash
# READ-ONLY probe 3: recover the exact proven unarc + helper invocation
# patterns so the Kinshasa pull script copies them verbatim. No writes.
echo "===== A. Surviving unarc scripts ====="
ls -la /tmp/unarc* /dev/shm/unarc* /tmp/*.sh 2>/dev/null
for f in /tmp/unarc-one.sh /tmp/unarc-x01.sh /tmp/unarc-wrap.sh /tmp/unarc-mapall.sh; do
  echo "--- $f ---"
  cat "$f" 2>/dev/null || echo "(missing)"
done
echo
echo "===== B. unarc_cmd.c (argv convention) ====="
cat /data/2k/tools/unarc_cmd.c 2>&1
echo
echo "===== C. cak-extract-plan.js (rest: runner script part) ====="
sed -n '40,120p' /data/2k/tools/cak-extract-plan.js 2>&1
echo
echo "===== D. cak-verify.js (full) ====="
cat /data/2k/tools/cak-verify.js 2>&1
echo
echo "===== E. Previous request dirs + run-batches.sh format ====="
find /data/2k -name "run-batches.sh" 2>/dev/null | head -5
find /data/2k -name "req-*.json" 2>/dev/null | head -3
R=$(find /data/2k -name "run-batches.sh" 2>/dev/null | head -1)
if [ -n "$R" ]; then echo "--- $R ---"; cat "$R"; echo "--- sibling req json (first 800 chars) ---"; head -c 800 "$(dirname "$R")"/req-*.json 2>/dev/null | head -30; fi
echo
echo "===== F. Helper binary + oodle ====="
ls -la /data/2k/tools/cak-helper-bin/ /data/2k/tools/wine-tools/oo2core_9_win64.dll 2>&1
echo
echo "===== G. arc.ini bz3 line (fix still in place?) ====="
grep -B1 -A3 -i "bz3\|bzip3" ~/.wine/drive_c/arc.ini 2>&1 | head -20
grep -B1 -A3 -i "srep" ~/.wine/drive_c/arc.ini 2>&1 | head -12
echo
echo "===== H. Where did prior CAK extracts land? ====="
ls -la /data/2k/extracted/2k26/ 2>&1 | head; ls /data/2k/extracted/2k26-subsets/ 2>&1
echo "===== DONE ====="
