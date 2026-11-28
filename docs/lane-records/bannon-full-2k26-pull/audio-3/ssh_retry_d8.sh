#!/bin/bash
# (d8) SSH retry loop: 12 tries x 5 min. On success: probe VM state, clean batchE .wem, log everything.
SSH="ssh -o ConnectTimeout=30 -o ProxyCommand=\"nc -X connect -x 198.19.0.1:3128 %h %p\" -o IdentitiesOnly=yes -i /home/hatch/.ssh/id_ed25519 ubuntu@132.145.194.139"
LOG=/home/hatch/workspace/bannon-full-2k26-pull/audio-3/vm-state-d8.txt
: > "$LOG"
for i in $(seq 1 12); do
  echo "=== try $i $(date -u +%H:%M:%S) ===" >> "$LOG"
  ssh -o ConnectTimeout=30 -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" -o IdentitiesOnly=yes -i /home/hatch/.ssh/id_ed25519 ubuntu@132.145.194.139 '
    date -u
    echo "--- disk"; df -h /data / | tail -2; df -BG /data | tail -1
    echo "--- load"; uptime
    echo "--- unarc"; pgrep -af unarc || echo NO-UNARC
    echo "--- tmux"; tmux ls 2>/dev/null || echo NO-TMUX
    echo "--- work3 before"; du -sh ~/audio2/work3/ 2>/dev/null; ls ~/audio2/work3/ | head -20
    echo "--- staged sound count"; ls /data/2k/extracted/2k26/sound/ | wc -l
    echo "--- audio-staged tail"; tail -5 /data/2k/extracted/audio-staged.log 2>/dev/null || tail -5 ~/audio2/audio-staged.log 2>/dev/null || echo NO-LOG
    echo "--- CLEAN batchE .wem (v5 merged+verified, outputs safe in repo)"
    find ~/audio2/work3/ -name "*.wem" -delete
    echo "--- work3 after"; du -sh ~/audio2/work3/ 2>/dev/null; ls ~/audio2/work3/
    echo "--- out5"; ls ~/audio2/out5/ 2>/dev/null | head; du -sh ~/audio2/out5/ 2>/dev/null
    echo "--- stream-pck2 batchG present"; grep -n "batchG\|music_7" /data/2k/extracted/stream-pck2.sh | head
  ' >> "$LOG" 2>&1
  if [ $? -eq 0 ]; then echo "SUCCESS try $i $(date -u)" >> "$LOG"; break; fi
  echo "try $i failed $(date -u +%H:%M:%S)" >> "$LOG"
  sleep 300
done
echo "LOOP DONE $(date -u)" >> "$LOG"
