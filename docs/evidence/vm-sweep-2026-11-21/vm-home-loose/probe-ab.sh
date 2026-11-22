#!/bin/bash
cd /home/ubuntu/bannon-playtest
rm -f probe-rapier-stack2.log probe-rapier-stack-nopreload.log
/home/ubuntu/node20/bin/node tools/harness/probe_rapier_stack.cjs < /dev/null > probe-rapier-stack2.log 2>&1
echo "=== RUN A DONE ===" >> probe-rapier-stack2.log
/home/ubuntu/node20/bin/node tools/harness/probe_rapier_stack_nopreload.cjs < /dev/null > probe-rapier-stack-nopreload.log 2>&1
echo "=== RUN B DONE ===" >> probe-rapier-stack-nopreload.log
echo ALL-DONE
