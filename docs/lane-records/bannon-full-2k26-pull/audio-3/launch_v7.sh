#!/bin/bash
# (d8) v7 launch retry loop: 12 tries x 5 min. Idempotent: uploads
# run_v7.sh + stream-pck2.sh (3 GB gate), launches run_v7.sh under a
# flock guard (a second launch exits at once if one is already running).
SSH_OPTS=(-o ConnectTimeout=25 -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" -o IdentitiesOnly=yes -i /home/hatch/.ssh/id_ed25519)
HOST="ubuntu@132.145.194.139"
WD=/home/hatch/workspace/bannon-full-2k26-pull/audio-3
LOG=$WD/v7-launch-d8.txt
for i in $(seq 1 12); do
  echo "=== try $i $(date -u +%H:%M:%S) ===" >> "$LOG"
  scp "${SSH_OPTS[@]}" "$WD/run_v7.sh" "$HOST:~/audio2/" >> "$LOG" 2>&1 \
    && scp "${SSH_OPTS[@]}" "$WD/stream-pck2.sh" "$HOST:/data/2k/extracted/stream-pck2.sh" >> "$LOG" 2>&1 \
    && ssh "${SSH_OPTS[@]}" "$HOST" '
    chmod +x ~/audio2/run_v7.sh
    grep -n "NEED=" /data/2k/extracted/stream-pck2.sh | head -2
    date -u; df -BG / | tail -1
    cd ~/audio2 && setsid nohup flock -n ~/audio2/run-v7.lock ./run_v7.sh >/dev/null 2>&1 < /dev/null &
    sleep 4; tail -6 ~/audio2/run-v7.log 2>/dev/null || echo "no run-v7.log yet"
  ' >> "$LOG" 2>&1
  if [ $? -eq 0 ]; then echo "SUCCESS try $i $(date -u)" >> "$LOG"; break; fi
  echo "try $i failed $(date -u +%H:%M:%S)" >> "$LOG"
  sleep 300
done
echo "LOOP DONE $(date -u)" >> "$LOG"
