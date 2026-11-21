#!/bin/bash
# A/B: rope probe against the OLD (run-8) engine + OLD clips, served locally.
set -u
M=/home/ubuntu/bannon-ab-old
rm -rf $M
mkdir -p $M/src/data $M/assets/moves
cp /home/ubuntu/BANNON_v150.html.run8-backup $M/BANNON_v150.html
cp -r /home/ubuntu/bannon-redeploy/src/* $M/src/ 2>/dev/null
cd /home/ubuntu/bannon-redeploy
git show 6eec7cde:roster.json > $M/roster.json
git show 6eec7cde:src/data/model_sources.json > $M/src/data/model_sources.json
# assets: symlink everything live EXCEPT moves/clips (which gets old 46 + live rest)
cd /var/www/bannon/assets
for e in *; do [ "$e" != "moves" ] && ln -s /var/www/bannon/assets/$e $M/assets/$e; done
cd /var/www/bannon/assets/moves
for e in *; do [ "$e" != "clips" ] && ln -s /var/www/bannon/assets/moves/$e $M/assets/moves/$e; done
mkdir -p $M/assets/moves/clips
cd /home/ubuntu/bannon-redeploy
grep "assets/moves/clips/" /home/ubuntu/redeploy-files.txt | sed "s|assets/moves/clips/||" > /tmp/old46.txt
cd /var/www/bannon/assets/moves/clips
for f in *; do
  base="${f%.jgz}"
  if grep -qx "$base" /tmp/old46.txt || grep -qx "$f" /tmp/old46.txt; then continue; fi
  ln -s /var/www/bannon/assets/moves/clips/$f $M/assets/moves/clips/$f
done
cd /home/ubuntu/bannon-redeploy
while read -r f; do
  git show 6eec7cde:assets/moves/clips/$f > $M/assets/moves/clips/$f
done < /tmp/old46.txt
python3 - << "PYEOF"
import gzip, os
for f in open("/tmp/old46.txt"):
    f = f.strip()
    src = os.path.join("/home/ubuntu/bannon-ab-old/assets/moves/clips", f)
    dst = src + ".jgz"
    with open(src, "rb") as fh: data = fh.read()
    with open(dst, "wb") as out:
        with gzip.GzipFile(filename="", mode="wb", fileobj=out, mtime=0) as g:
            g.write(data)
print("old twins regenerated")
PYEOF
echo "mirror2 ready:"; ls $M; echo "clips: $(ls $M/assets/moves/clips | wc -l) (expect 2828)"
echo "engine sha (should match run-8 manifest d50844dc...):"; sha256sum $M/BANNON_v150.html | cut -c1-16
cd $M && setsid python3 -m http.server 8931 --bind 127.0.0.1 < /dev/null > /home/ubuntu/ab-old-server.log 2>&1 &
sleep 2
curl -s -o /dev/null -w "old engine HTTP %{http_code}\n" http://127.0.0.1:8931/BANNON_v150.html
curl -s http://127.0.0.1:8931/BANNON_v150.html | grep -c BANNON_LOAD_GATE || echo "LOAD_GATE hits: 0 (expected for old engine)"
cd /home/ubuntu/bannon-playtest
BANNON_DEPLOY_URL=http://127.0.0.1:8931/BANNON_v150.html BANNON_CHROMIUM=/home/ubuntu/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome /home/ubuntu/node20/bin/node tools/harness/probe_rope_settle.cjs < /dev/null > probe-rope-settle-old.log 2>&1
echo "=== OLD-ENGINE ROPE PROBE DONE ==="
pkill -f "http.server 8931" || true
