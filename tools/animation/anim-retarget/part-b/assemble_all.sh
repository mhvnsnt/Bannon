#!/usr/bin/env bash
# assemble_all.sh — assemble the two Part B SBS videos + frame checks.
# Run AFTER renders/koc2-koc2rig reaches 163 frames.
# (Written by the coordinator after the Part B child errored; the child
# left assemble_sbs.py + verify_videos.py ready, this just drives them.)
set -u
cd ~/workspace/anim-perfect-rigs/part-b

for d in renders/vpw2-vpw2rig renders/koc2-vpw2rig renders/vpw2-koc2rig renders/koc2-koc2rig; do
  echo "$d: $(ls $d/*.jpg 2>/dev/null | wc -l) frames"
done

python3 scripts/assemble_sbs.py --left renders/vpw2-vpw2rig --right renders/koc2-vpw2rig \
  --title "Bannon German suplexes Viper (VPW2 rig)" --out videos/vpw2-rig-bannon-vs-viper
python3 scripts/assemble_sbs.py --left renders/vpw2-koc2rig --right renders/koc2-koc2rig \
  --title "Neville German suplexes Ronye (KoC2 rig)" --out videos/koc2-rig-neville-vs-ronye

python3 scripts/verify_videos.py

# Top-level deliverable: all 4 videos together in workdir/videos/
cp videos/vpw2-rig-bannon-vs-viper.mp4 videos/vpw2-rig-bannon-vs-viper.gif \
   videos/koc2-rig-neville-vs-ronye.mp4 videos/koc2-rig-neville-vs-ronye.gif \
   ../videos/
ls -la ../videos/
echo DONE
