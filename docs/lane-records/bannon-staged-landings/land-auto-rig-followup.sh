#!/bin/bash
# land-auto-rig-followup.sh — follow-up commit onto muse/auto-rig-cain-vain.
cd ~/workspace/bannon-staged-landings/ || exit 1
export GH_TOKEN=$(grep -m1 '^GITHUB_PERSONAL_ACCESS_TOKEN=' ~/workspace/mpersona-scaffold/.env | cut -d= -f2- | tr -d '"'\''[:space:]')
node land_followup.cjs config-auto-rig-followup.json > land-auto-rig-followup.log 2>&1
echo "LANDING-EXIT=$?" >> land-auto-rig-followup.log
