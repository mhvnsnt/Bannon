#!/bin/bash
cd ~/workspace/bannon-2k-arena-program/ring
git -c credential.helper="store --file /home/hatch/.git-credentials-bannon" clone --filter=blob:none --no-checkout --single-branch --branch muse/web-upgrade https://github.com/mhvnsnt/Bannon.git bannon-repo >> clone.log 2>&1
echo "clone exit: $?" >> clone.log
cd bannon-repo || exit 1
git config credential.helper "store --file /home/hatch/.git-credentials-bannon"
git config user.name mhvnsnt
git config user.email fmmg.mars@gmail.com
git rev-parse --short HEAD >> ../clone.log 2>&1
git sparse-checkout init --cone >> ../clone.log 2>&1
git sparse-checkout set BANNON_v150.html BANNON_v150.src.html tools docs assets >> ../clone.log 2>&1
git checkout >> ../clone.log 2>&1
echo "checkout exit: $?" >> ../clone.log
ls >> ../clone.log 2>&1
echo DONE >> ../clone.log
