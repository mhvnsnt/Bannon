#!/bin/bash
# Bisect: NEW engine + OLD 46 clips — if ropes stay clean, the regenerated
# clips are the trigger; if they tangle, the engine-file changes are.
set -u
M=/home/ubuntu/bannon-ab-neweng-oldclips
rm -rf $M
mkdir -p $M/src/data $M/assets/moves
cp /var/www/bannon/BANNON_v150.html $M/BANNON_v150.html
cp /var/www/bannon/roster.json $M/roster.json
cp -r /home/ubuntu/bannon-redeploy/src/* $M/src/
cd /var/www/bannon/assets
for e in *; do [ "$e" != "moves" ] && ln -s /var/www/bannon/assets/$e $M/assets/$e; done
cd /var/www/bannon/assets/moves
for e in *; do [ "$e" != "clips" ] && ln -s /var/www/bannon/assets/moves/$e $M/assets/moves/$e; done
mkdir -p $M/assets/moves/clips
cd /var/www/bannon/assets/moves/clips
for f in *; do
  base="${f%.jgz}"
  if grep -qx "$base" /tmp/old46.txt || grep -qx "$f" /tmp/old46.txt; then continue; fi
  ln -s /var/www/bannon/assets/moves/clips/$f $M/assets/moves/clips/$f
done
while read -r f; do
  cp /home/ubuntu/bannon-ab-old/assets/moves/clips/$f $M/assets/moves/clips/$f
  cp /home/ubuntu/bannon-ab-old/assets/moves/clips/$f.jgz $M/assets/moves/clips/$f.jgz
done < /tmp/old46.txt
echo "mirror3 ready: clips $(ls $M/assets/moves/clips | wc -l)"
echo "engine GAMEFEEL hits: $(grep -c BANNON_GAMEFEEL $M/BANNON_v150.html) LOAD_GATE hits: $(grep -c BANNON_LOAD_GATE $M/BANNON_v150.html)"
cd $M && setsid python3 -m http.server 8932 --bind 127.0.0.1 < /dev/null > /home/ubuntu/ab-bisect-server.log 2>&1 &
sleep 2
curl -s -o /dev/null -w "mirror3 engine HTTP %{http_code}\n" http://127.0.0.1:8932/BANNON_v150.html
cd /home/ubuntu/bannon-playtest
BANNON_DEPLOY_URL=http://127.0.0.1:8932/BANNON_v150.html BANNON_CHROMIUM=/home/ubuntu/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome /home/ubuntu/node20/bin/node tools/harness/probe_rope_settle.cjs < /dev/null > probe-rope-settle-bisect.log 2>&1
echo "=== BISECT PROBE DONE ==="
pkill -f "http.server 8932" || true
