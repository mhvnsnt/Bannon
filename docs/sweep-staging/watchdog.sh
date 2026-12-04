#!/bin/bash
# Watchdog: keep the sweep driver alive across silent deaths.
# Relaunches driver.py whenever it exits without DRIVER COMPLETE.
# Stops after 40 restarts or when the driver completes.
S="$HOME/workspace/.sweep-staging"
cd "$S" || exit 1
restarts=0
while [ "$restarts" -lt 40 ]; do
  if grep -q "DRIVER COMPLETE" progress.log 2>/dev/null; then
    echo "$(date +%H:%M:%S) watchdog: driver complete, exiting" >> watchdog.log
    exit 0
  fi
  if ! pgrep -f "python3 driver.py" >/dev/null; then
    echo "$(date +%H:%M:%S) watchdog: driver not running, (re)launch #$restarts" >> watchdog.log
    setsid nohup python3 driver.py >> driver-watchdog.log 2>&1 < /dev/null &
    restarts=$((restarts + 1))
  fi
  sleep 60
done
echo "$(date +%H:%M:%S) watchdog: restart budget exhausted" >> watchdog.log
