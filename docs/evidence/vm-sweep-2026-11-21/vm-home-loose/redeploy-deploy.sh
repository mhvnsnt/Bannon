#!/bin/bash
# Redeploy lane step 2-3: incremental deploy of the 4 merged PRs + .jgz twins + manifest.
# Runs ON the Oracle VM. Deploys ONLY runtime files; never touches nginx or the arcade.
set -u
REPO=/home/ubuntu/bannon-redeploy
DEPLOY=/var/www/bannon
cd $REPO
echo "=== 1. runtime file list (from diff vs 6eec7cde) ==="
grep -E '^(BANNON_v150\.html|roster\.json|src/data/model_sources\.json|assets/characters/theory/theory_attire01_rigged\.glb|assets/vendor/SkeletonUtils\.js|assets/moves/clips/.*\.json)$' /home/ubuntu/redeploy-diff.txt > /home/ubuntu/redeploy-files.txt
wc -l /home/ubuntu/redeploy-files.txt
cat /home/ubuntu/redeploy-files.txt | grep -v 'assets/moves/clips/'
echo "clips: $(grep -c 'assets/moves/clips/' /home/ubuntu/redeploy-files.txt)"
echo "=== 2. backup live engine (quick rollback) ==="
cp $DEPLOY/BANNON_v150.html /home/ubuntu/BANNON_v150.html.run8-backup
ls -la /home/ubuntu/BANNON_v150.html.run8-backup
echo "=== 3. rsync runtime files ==="
rsync -v --files-from=/home/ubuntu/redeploy-files.txt --chmod=Du+rwx,go+rx,Fu+rw,go+r $REPO/ $DEPLOY/
echo "=== 4. regenerate .jgz twins (deterministic gzip, mtime=0 — same as builder) ==="
python3 - <<'EOF'
import gzip, os
clips = [l.strip() for l in open('/home/ubuntu/redeploy-files.txt') if l.strip().startswith('assets/moves/clips/')]
n = 0; tot = 0
for rel in clips:
    src = os.path.join('/home/ubuntu/bannon-redeploy', rel)
    dst = os.path.join('/var/www/bannon', rel + '.jgz')
    with open(src, 'rb') as f:
        data = f.read()
    with open(dst, 'wb') as out_f:
        with gzip.GzipFile(filename='', mode='wb', fileobj=out_f, mtime=0) as g:
            g.write(data)
    os.chmod(dst, 0o644)
    n += 1; tot += os.path.getsize(dst)
print(f"twins regenerated: {n}, {tot/1048576:.2f} MB")
EOF
echo "=== 5. manifest update ==="
python3 - <<'EOF'
import json, hashlib, os
mp = '/var/www/bannon/manifest.json'
m = json.load(open(mp))
files = [l.strip() for l in open('/home/ubuntu/redeploy-files.txt')]
files += [f + '.jgz' for f in files if f.startswith('assets/moves/clips/')]
entries = {e['path']: e for e in m['entries']}
old_total = m['total_bytes']; delta = 0; added = 0
for rel in files:
    p = os.path.join('/var/www/bannon', rel)
    sz = os.path.getsize(p)
    if rel in entries:
        delta += sz - entries[rel]['bytes']
        entries[rel]['bytes'] = sz
    else:
        e = {'path': rel, 'bytes': sz}
        if rel.endswith('.jgz'):
            e['generated'] = 'gzip'
        m['entries'].append(e); entries[rel] = e
        delta += sz; added += 1
m['entries'].sort(key=lambda e: e['path'])
m['files'] = len(m['entries'])
m['total_bytes'] = old_total + delta
eng = open('/var/www/bannon/BANNON_v150.html', 'rb').read()
m['engine_sha256'] = hashlib.sha256(eng).hexdigest()
m['engine_bytes'] = len(eng)
json.dump(m, open(mp, 'w'), indent=1)
print(f"manifest: files={m['files']} (+{added}), total_bytes={m['total_bytes']} (delta {delta:+d})")
print(f"engine: {m['engine_bytes']} bytes sha256={m['engine_sha256'][:16]}...")
EOF
echo "=== 6. verify served content ==="
sha256sum $REPO/BANNON_v150.html $DEPLOY/BANNON_v150.html
echo "LOAD_GATE hits in served engine: $(curl -s http://127.0.0.1/bannon/BANNON_v150.html | grep -c BANNON_LOAD_GATE)"
echo "GAMEFEEL hits in served engine: $(curl -s http://127.0.0.1/bannon/BANNON_v150.html | grep -c BANNON_GAMEFEEL)"
curl -s -o /dev/null -w "clip jgz HTTP %{http_code} %{size_download}B\n" http://127.0.0.1/bannon/assets/moves/clips/AKI_SPEAR_P1.json.jgz
echo "served twin decompressed:"; curl -s http://127.0.0.1/bannon/assets/moves/clips/AKI_SPEAR_P1.json.jgz | zcat | sha256sum
echo "repo clip:              "; sha256sum $REPO/assets/moves/clips/AKI_SPEAR_P1.json
curl -s -o /dev/null -w "theory rigged HTTP %{http_code} %{size_download}B\n" http://127.0.0.1/bannon/assets/characters/theory/theory_attire01_rigged.glb
curl -s -o /dev/null -w "skeletonutils HTTP %{http_code} %{size_download}B\n" http://127.0.0.1/bannon/assets/vendor/SkeletonUtils.js
curl -s -o /dev/null -w "roster HTTP %{http_code}\n" http://127.0.0.1/bannon/roster.json
curl -s -o /dev/null -w "model_sources HTTP %{http_code}\n" http://127.0.0.1/bannon/src/data/model_sources.json
curl -s -o /dev/null -w "landing HTTP %{http_code}\n" http://127.0.0.1/bannon/
curl -s -o /dev/null -w "arcade root HTTP %{http_code}\n" http://127.0.0.1/
df -h / | tail -1
echo "=== DEPLOY DONE ==="
