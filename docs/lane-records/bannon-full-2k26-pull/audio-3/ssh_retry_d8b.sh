#!/bin/bash
# (d8) SSH retry loop v2: 12 tries x 5 min. On first success:
#  (1) upload run_v6.sh + pipeline3.py + stream-pck2.sh to the VM
#  (2) probe VM state, clean batchE/F .wem (v5 merged+verified)
#  (3) launch run_v6.sh detached (setsid+nohup) — G+H+I -> out6
SSH_OPTS=(-o ConnectTimeout=30 -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" -o IdentitiesOnly=yes -i /home/hatch/.ssh/id_ed25519)
HOST="ubuntu@132.145.194.139"
WD=/home/hatch/workspace/bannon-full-2k26-pull/audio-3
LOG=$WD/vm-state-d8.txt
for i in $(seq 1 12); do
  echo "=== try $i $(date -u +%H:%M:%S) ===" >> "$LOG"
  scp "${SSH_OPTS[@]}" "$WD/run_v6.sh" "$WD/pipeline3.py" "$HOST:~/audio2/" >> "$LOG" 2>&1 \
    && scp "${SSH_OPTS[@]}" "$WD/stream-pck2.sh" "$HOST:/data/2k/extracted/stream-pck2.sh" >> "$LOG" 2>&1 \
    && ssh "${SSH_OPTS[@]}" "$HOST" '
    date -u
    echo "--- disk"; df -h /data / | tail -2
    echo "--- load"; uptime
    echo "--- unarc"; pgrep -af unarc || echo NO-UNARC
    echo "--- tmux"; tmux ls 2>/dev/null || echo NO-TMUX
    echo "--- work3 before"; du -sh ~/audio2/work3/ 2>/dev/null
    echo "--- staged sound count"; ls /data/2k/extracted/2k26/sound/ | wc -l
    echo "--- CLEAN batchE/F .wem (v5 merged+verified, outputs safe in repo)"
    find ~/audio2/work3/ -name "*.wem" -delete
    echo "--- work3 after"; du -sh ~/audio2/work3/ 2>/dev/null; ls ~/audio2/work3/
    echo "--- launch run_v6 detached"
    chmod +x ~/audio2/run_v6.sh
    cd ~/audio2 && setsid nohup ./run_v6.sh >/dev/null 2>&1 < /dev/null &
    sleep 2; pgrep -af run_v6 || echo "LAUNCH-CHECK: no run_v6 process yet (check run-v6.log)"
    tail -5 ~/audio2/run-v6.log 2>/dev/null || echo "no run-v6.log yet"
  ' >> "$LOG" 2>&1
  if [ $? -eq 0 ]; then echo "SUCCESS try $i $(date -u)" >> "$LOG"; break; fi
  echo "try $i failed $(date -u +%H:%M:%S)" >> "$LOG"
  sleep 300
done
echo "LOOP DONE $(date -u)" >> "$LOG"
