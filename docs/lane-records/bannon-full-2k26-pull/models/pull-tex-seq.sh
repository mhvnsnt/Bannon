#!/bin/bash
# pull-tex-seq.sh — run the bf01 then bf03 texture pulls back to back.
# Lane (b) MODELS. Run in tmux; log to /data/2k/extracted/texmodels-pull.log.
set -u
D="$(cd "$(dirname "$0")" && pwd)"
echo "[$(date -u +%H:%M:%S)] TEXMODELS SEQUENCE START (bf01 -> bf03)"
bash "$D/pull-tex.sh" 01 || { echo "[$(date -u +%H:%M:%S)] bf01 FAILED — stopping (bf03 not attempted)"; exit 1; }
echo "[$(date -u +%H:%M:%S)] bf01 DONE — starting bf03"
bash "$D/pull-tex.sh" 03 || { echo "[$(date -u +%H:%M:%S)] bf03 FAILED"; exit 1; }
echo "[$(date -u +%H:%M:%S)] TEXMODELS SEQUENCE DONE (bf01 + bf03)"
