#!/bin/bash
# Rebuild the wiring on the CURRENT muse/web-upgrade head (hunt-72 batch D1).
# Deterministic redo: fetch 4 base files -> reset wiring_root -> bonemap
# guard (identical to #302) -> payload -> full regen (row/brick source) ->
# splice D1 rows into the pristine base -> verify. Run again at push time
# if the head moved (AGENTS.md: verify base SHAs at push time).
set -e
cd ~/workspace/bannon-hunt-72/batch-d1
python3 ghfetch.py src/data/model_sources.json repo_model_sources.json tools/models/gen_model_wiring.py repo_gen_model_wiring.py BANNON_v150.html repo_BANNON_v150.html BANNON_v150.src.html repo_BANNON_v150.src.html
rm -rf wiring_root
mkdir -p wiring_root/src/data wiring_root/tools/models
cp repo_model_sources.json wiring_root/src/data/model_sources.json
cp repo_BANNON_v150.html wiring_root/BANNON_v150.html
cp repo_BANNON_v150.src.html wiring_root/BANNON_v150.src.html
cp repo_gen_model_wiring.py wiring_root/tools/models/gen_model_wiring.py
cp wiring_root/BANNON_v150.html /tmp/d1_base_v150.html
cp wiring_root/BANNON_v150.src.html /tmp/d1_base_v150.src.html
python3 - <<'EOF'
p = 'wiring_root/tools/models/gen_model_wiring.py'
gen = open(p).read()
if 'new264' in gen:
    print('bonemap guard already present in base generator')
else:
    old = """    if new in text:
        log.append('bonemap: already applied')
        return text
    assert text.count(old) == 1, 'BONE_MAP_EXACT Spine2 row count != 1 (%d)' % text.count(old)"""
    new = """    if new in text:
        log.append('bonemap: already applied')
        return text
    # #264 form: PR #264 merged the 2K bone map, so the Spine2 row
    # already carries 'Chest' AND 'J_Chest' — the Chest addition is
    # satisfied; do not re-add or assert.
    new264 = "[['mixamorigSpine2','Spine2','spine_03','Chest','J_Chest'], 'spineMid','chest'],"
    if new264 in text:
        log.append('bonemap: already applied (#264 form)')
        return text
    assert text.count(old) == 1, 'BONE_MAP_EXACT Spine2 row count != 1 (%d)' % text.count(old)"""
    assert gen.count(old) == 1, 'bonemap anchor not found (generator changed?)'
    open(p, 'w').write(gen.replace(old, new))
    print('bonemap guard applied (identical to #302)')
EOF
python3 build_wiring_payload.py
cd wiring_root && python3 tools/models/gen_model_wiring.py . > ../wiring_d1.log 2>&1
cd ..
python3 splice_wiring.py
echo "WIRING REDO DONE"
