#!/bin/bash
# Lane i4j dip-watcher: poll 1-min load every 60s; launch run 7 the moment it drops < 10.
# Detached (setsid nohup) so daemon restarts can't kill the wait. 8h cap.
cd /home/hatch/workspace/bannon-working-game/audit-commentary
LOG=/home/hatch/workspace/bannon-working-game/audit-commentary/watch_i4i7.log
DEADLINE=$(( $(date +%s) + 8*3600 ))
echo "$(date -u +%FT%TZ) watcher started pid $$" >> "$LOG"
while [ "$(date +%s)" -lt "$DEADLINE" ]; do
  LOAD1=$(awk '{print $1}' /proc/loadavg)
  FREE_MB=$(free -m | awk '/^Mem:/ {print $7}')
  echo "$(date -u +%FT%TZ) load1=$LOAD1 free=${FREE_MB}MB" >> "$LOG"
  if awk -v l="$LOAD1" 'BEGIN { exit !(l < 10) }'; then
    echo "$(date -u +%FT%TZ) DIP: load1=$LOAD1 < 10 — launching run 7" >> "$LOG"
    # server check: restart detached if down
    if ! curl -s -o /dev/null --max-time 5 http://127.0.0.1:8126/; then
      echo "$(date -u +%FT%TZ) server down — restarting" >> "$LOG"
      cd /home/hatch/workspace/bannon-working-game/audit-commentary/probe-site
      setsid nohup python3 -m http.server 8126 >> /home/hatch/workspace/bannon-working-game/audit-commentary/probe-server-i4i.log 2>&1 < /dev/null &
      sleep 3
      cd /home/hatch/workspace/bannon-working-game/audit-commentary
    fi
    setsid nohup ./run_probe7.sh >> probe_i4i7.log 2>&1 < /dev/null &
    echo "$(date -u +%FT%TZ) run 7 launched pid $!" >> "$LOG"
    exit 0
  fi
  sleep 60
done
echo "$(date -u +%FT%TZ) watcher timed out after 8h without a dip" >> "$LOG"
exit 1
