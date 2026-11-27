#!/usr/bin/env bash
# make_evidence.sh RUN_DIR OUT_DIR LABEL — mp4 of the whole run (frames are every 3rd 30 fps frame -> 10 fps = real pace)
# plus one contact sheet per scenario mark (6 frames each), brightened for the dark arena.
set -euo pipefail
RUN=$1; OUT=$2; L=$3; mkdir -p "$OUT"
ffmpeg -loglevel error -y -framerate 10 -pattern_type glob -i "$RUN/frames/*.jpg" -vf "eq=gamma=1.35,format=yuv420p" -c:v libx264 -crf 30 -preset veryfast "$OUT/${L}.mp4"
python3 - "$RUN" "$OUT" "$L" <<'PY'
import json, sys, os, subprocess
run, out, L = sys.argv[1:4]; D = json.load(open(run + '/samples.json')); M = D['marks']
fr = sorted(int(f[:-4]) for f in os.listdir(run + '/frames'))
for i, m in enumerate(M):
    a = m['fr'] or 0; b = M[i + 1]['fr'] if i + 1 < len(M) and M[i + 1]['fr'] else a + 60
    sel = [f for f in fr if a <= f < b]
    if len(sel) < 2: continue
    pick = [sel[int(k * (len(sel) - 1) / 5)] for k in range(6)]
    ins = sum([['-i', '%s/frames/%05d.jpg' % (run, p)] for p in pick], [])
    subprocess.run(['ffmpeg', '-loglevel', 'error', '-y'] + ins + ['-filter_complex', '[0]crop=400:300:120:20[a];[1]crop=400:300:120:20[b];[2]crop=400:300:120:20[c];[3]crop=400:300:120:20[d];[4]crop=400:300:120:20[e];[5]crop=400:300:120:20[f];[a][b][c][d][e][f]xstack=inputs=6:layout=0_0|w0_0|w0+w1_0|0_h0|w0_h0|w0+w1_h0,eq=gamma=1.35', '%s/%s_sheet_%02d_%s.jpg' % (out, L, i, m['name'])], check=True)
PY
ls -la "$OUT" | tail -n +2 | wc -l
