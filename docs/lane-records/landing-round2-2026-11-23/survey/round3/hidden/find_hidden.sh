#!/bin/bash
# Find all dotfiles/dotdirs under ~/workspace.
# Prunes: bannon-* workdirs (listed separately, top-level only), .git/node_modules/venvs
# (presence noted, never descended), .ssh/.gnupg/.aws (secrets — never listed).
find /home/hatch/workspace \
  \( -path '/home/hatch/workspace/bannon-*' -prune \) -o \
  \( -name .git -o -name node_modules -o -name .venv -o -name venv -o -name __pycache__ -o -name .ssh -o -name .gnupg -o -name .aws \) -prune -o \
  -name '.*' -printf '%y %s %p\n' 2>/dev/null | sort -k3 > hidden_all_raw.txt
wc -l hidden_all_raw.txt
