#!/bin/bash
# (d8) v6 progress poller: every 10 min try SSH once, log run-v6/run-v6b/watch tails + out6 status.
SSH_OPTS=(-o ConnectTimeout=25 -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" -o IdentitiesOnly=yes -i /home/hatch/.ssh/id_ed25519)
HOST="ubuntu@132.145.194.139"
LOG=/home/hatch/workspace/bannon-full-2k26-pull/audio-3/v6-progress-d8.txt
for i in $(seq 1 18); do
  echo "===== poll $i $(date -u +%H:%M:%S) =====" >> "$LOG"
  ssh "${SSH_OPTS[@]}" "$HOST" '
    date -u
    echo "--- run-v6.log tail"; tail -6 ~/audio2/run-v6.log 2>/dev/null || echo NO-LOG
    echo "--- run-v6b.log tail"; tail -6 ~/audio2/run-v6b.log 2>/dev/null || echo NO-LOGB
    echo "--- watch-v6.log tail"; tail -3 ~/audio2/watch-v6.log 2>/dev/null || echo NO-LOGW
    echo "--- out6"; ls ~/audio2/out6/ 2>/dev/null | head -40; du -sh ~/audio2/out6/ 2>/dev/null || echo NO-OUT6
    echo "--- unarc?"; pgrep -af "unarc_cmd.ex[e]" | head -1 || echo NO-UNARC
    echo "--- disk"; df -BG / | tail -1
  ' >> "$LOG" 2>&1
  echo "poll $i exit=$? $(date -u +%H:%M:%S)" >> "$LOG"
  grep -q "run_v6b DONE\|run_v6 DONE" "$LOG" && { echo "V6 COMPLETE $(date -u)" >> "$LOG"; break; }
  sleep 600
done
echo "POLLER DONE $(date -u)" >> "$LOG"
