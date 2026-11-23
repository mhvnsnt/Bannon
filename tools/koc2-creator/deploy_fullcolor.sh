#!/bin/bash
# Deploy the fixed full-color KoC2 renders + textured GLBs to the live creator.
# Run AFTER the batch reaches 155/155/155 and the contact sheet is eye-checked.
#   1. Convert fullcolor PNGs -> JPGs (portraits_color/ + headshots_color/).
#   2. rsync ONLY the 111 KoC2-only JPGs to the live portraits/ + headshots/
#      (the 44 VPW2-textured renders keep winning on overlaps — never touched).
#   3. rsync the 155 textured GLBs over Part B's gray ones in models/koc2/.
#   4. Verify: HTTP 200s for a sample of portraits/headshots/GLBs.
# NEVER touches arena/glb/ or data/wrestlers/. Targeted rsync only.
set -euo pipefail
WORKDIR=/home/hatch/workspace/creator-koc2-renders
cd "$WORKDIR"

echo "=== 0. batch completeness ==="
P=$(ls renders/fullcolor_png/*.png | wc -l)
H=$(ls renders/fullcolor_head/*.png | wc -l)
G=$(ls glb_fullcolor/*.glb | wc -l)
echo "fullcolor_png=$P fullcolor_head=$H glb_fullcolor=$G"
[ "$P" -eq 155 ] && [ "$H" -eq 155 ] && [ "$G" -eq 155 ] || { echo "BATCH INCOMPLETE — abort"; exit 1; }

echo "=== 1. convert PNG -> JPG ==="
python3 convert_fullcolor_jpg.py

echo "=== 2. build rsync file lists (111 KoC2-only) ==="
python3 -c "
import json
d = json.load(open('deploy_111.json'))
ids = d['koc2_only_111']
assert len(ids) == 111
open('deploy_portraits.lst','w').write(''.join(f'{i}.jpg\n' for i in ids))
open('deploy_headshots.lst','w').write(''.join(f'{i}.jpg\n' for i in ids))
print('lists written:', len(ids))
"

SSH="ssh -o ProxyCommand=\"nc -X connect -x 198.19.0.1:3128 %h %p\" -o IdentitiesOnly=yes -i /home/hatch/.ssh/id_ed25519"
RSYNC_OPTS="-a --chmod=Du+rwx,go+rx,Fu+rw,go+r --timeout=120"

echo "=== 3. rsync 111 portraits ==="
rsync $RSYNC_OPTS --files-from=deploy_portraits.lst -e "$SSH" portraits_color/ ubuntu@132.145.194.139:/var/www/arcade/moveset/portraits/
echo "=== 4. rsync 111 headshots ==="
rsync $RSYNC_OPTS --files-from=deploy_headshots.lst -e "$SSH" headshots_color/ ubuntu@132.145.194.139:/var/www/arcade/moveset/headshots/
echo "=== 5. rsync 155 textured GLBs over Part B gray ones ==="
rsync $RSYNC_OPTS -e "$SSH" glb_fullcolor/ ubuntu@132.145.194.139:/var/www/arcade/moveset/models/koc2/

echo "=== 6. verify HTTP 200s (sample) ==="
for u in portraits/shinsuke-nakamura.jpg portraits/akira-taue.jpg headshots/shinsuke-nakamura.jpg models/koc2/shinsuke-nakamura.glb models/koc2/jushin-thunder-liger.glb; do
  code=$(curl -s -o /dev/null -w "%{http_code}" "http://132.145.194.139/moveset/$u")
  echo "$code $u"
done
echo "=== DEPLOY DONE ==="
