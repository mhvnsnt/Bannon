#!/bin/bash
# Pass 3 gate check. Run from the worktree. Prints verdict lines.
# Exit 0 if build --check GREEN and DOCUMENT + NATIVE BRIDGE + PHANTOM CLIPS ok.
# NOTE: capture PIPESTATUS — $? after a pipe is tail's exit, not node's.
cd /home/hatch/workspace/bannon-claude-pickup/worktree || exit 2
echo "== build --check =="
node scripts/build_web.cjs --check 2>&1 | tail -5
echo "build exit: ${PIPESTATUS[0]}"
echo "== verify_shipping =="
node scripts/verify_shipping.cjs 2>&1 | grep -E "^(ok|FAIL|SKIP)" || node scripts/verify_shipping.cjs 2>&1 | tail -20
