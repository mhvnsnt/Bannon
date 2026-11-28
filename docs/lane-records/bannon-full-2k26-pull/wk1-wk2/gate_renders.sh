#!/bin/bash
cd ~/workspace/bannon-full-2k26-pull/wk1-wk2
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
export WK_SAMPLES=16
BL="$HOME/workspace/bin/blender-4.0.2-linux-x64/blender"
run() {
  xvfb-run -a "$BL" -b --python render_gate.py -- "$@" >> render_gate_l2.log 2>&1
  echo "RUN DONE: $* exit=$?" >> render_gate_l2.log
}
# wk1: fronts (Misawa, Arashi) + flip-flagged alt 088 — full 4 views
run wk1_rigged renders_gate wk1_005_all_b_rigged wk1_005_all_rigged wk1_002_088_rigged
# wk1: alts bind-only
run wk1_rigged renders_gate wk1_003_all_rigged wk1_006_094_rigged --bind-only
# wk2: fronts (9 incl. Tanaka) + flip-flagged alt 032 — full 4 views
run wk2_rigged renders_gate wk2_003_rigged wk2_016_rigged wk2_031_c_rigged wk2_022_rigged wk2_037_rigged wk2_029_rigged wk2_062_rigged wk2_052_rigged wk2_015_rigged wk2_032_rigged
# wk2: alts bind-only
run wk2_rigged renders_gate wk2_402_rigged wk2_058_rigged wk2_058_c_rigged wk2_022_c_rigged wk2_038_rigged wk2_029_c_rigged wk2_059_rigged wk2_059_c_rigged wk2_062_c_rigged wk2_052_c_rigged wk2_015_c_rigged --bind-only
echo "ALL GATE RENDERS DONE" >> render_gate_l2.log
