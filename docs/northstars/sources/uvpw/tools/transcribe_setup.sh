#!/bin/bash
set -x
cd ~/workspace/uvpw-reverse-engineering/work
# 1. venv + faster-whisper
if [ ! -x venv/bin/python ]; then
  python3 -m venv venv 2>&1 | tail -2 || pip3 install --user --break-system-packages faster-whisper
fi
if [ -x venv/bin/python ]; then
  venv/bin/pip install --quiet faster-whisper 2>&1 | tail -2
  PY=venv/bin/python
else
  PY=python3
fi
$PY -c "import faster_whisper; print('FW OK')"
# 2. download CRITICAL Ep100 Gackdaw segment (byte range, padded)
curl -sk -m 900 -r 514421000-682393000 "https://d3ctxlq1ktw2nl.cloudfront.net/staging/2025-11-21/1615b9a1-c07e-3b49-8d98-64f960cb17f9.mp3" -o crit100_seg.mp3
ls -la crit100_seg.mp3
ffprobe -v error -show_entries format=duration -of csv=p=0 crit100_seg.mp3
# 3. convert to wav 16k mono
ffmpeg -v error -y -i crit100_seg.mp3 -ac 1 -ar 16000 -c:a pcm_s16le crit100_seg.wav
ls -la crit100_seg.wav
# 4. MDK Club interview audio
./yt-dlp --no-warnings --no-check-certificate --extractor-args "youtube:player_client=android" -x --audio-format mp3 --audio-quality 128K -o "mdk_gackdaw.%(ext)s" "https://www.youtube.com/watch?v=IOGEdwWTIDg" 2>&1 | tail -2
ls -la mdk_gackdaw.mp3 2>/dev/null
