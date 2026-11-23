#!/bin/bash
# land-auto-rig.sh — launch the auto-rig landing with the PAT from .env.
# (A file, not an inline bash -c, so the tr quoting can't mangle the token.)
cd ~/workspace/bannon-staged-landings/ || exit 1
export GH_TOKEN=$(grep -m1 '^GITHUB_PERSONAL_ACCESS_TOKEN=' ~/workspace/mpersona-scaffold/.env | cut -d= -f2- | tr -d '"'\''[:space:]')
node land_via_api.cjs config-auto-rig.json > land-auto-rig.log 2>&1
echo "LANDING-EXIT=$?" >> land-auto-rig.log
