#!/bin/bash
# List .git / node_modules / venv dirs (presence only, never descended).
find /home/hatch/workspace \
  \( -path '/home/hatch/workspace/bannon-*/*' -prune \) -o \
  \( -type d \( -name .git -o -name node_modules -o -name .venv -o -name venv \) -printf '%f %p\n' \) 2>/dev/null | sort -k2 > meta_dirs.txt
wc -l meta_dirs.txt
