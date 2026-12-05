2K26 bakedfile90.cak — videos handoff (lane 1, unlock-2k26)

bakedfile90.cak re-extracted from fg-02.bin (WWE 2K26 [FitGirl HV Repack] v1.06)
on bannon-oracle-vm with the proven Wine+FreeArc toolchain, 2026-12-05.
CAK: 5445182640 bytes, sha256 cba0adacce29d4a2ecb1fa639731546703cf2d19d5268478daf2e26cf8e90703, FDIR header, catalog keyRecovered=true.
Catalog: 219 entries, verified complete (max(offset+storedSize) == file size).
Catalog file: bakedfile90-catalog.json.gz (13784 bytes, sha256 859722728374b5404c51edc19327af70982baad2d53be2d6135e70605f5a32d7).

Contents: VIDEO ONLY — 219 .bk2 files (Bink 2), all uncompressed,
5445162208 bytes expanded. No moves, no characters,
no DLC moves in bf90. Breakdown:
- Movies/Arena/: 12
- Movies/MyCareer/: 4
- Movies/MyGM/: 1
- Movies/Orion/: 21
- Movies/SS/: 94
- Movies/Showcase/: 29
- Movies/Transition/: 3
- Movies/fullscreen/: 3
- Movies/titantron/: 2
- UI/Assets/: 50

Catalog vs the repo's earlier sparse-copy catalog (same 219 names): the FitGirl
v1.06 copy differs in 6 Movies/Orion videos (11219, 11220, 11221, 11222, 11223,
11230.bk2), each 9–13 KB larger (+66,380 bytes total). The torrent build's Orion
videos are slightly shorter — FitGirl v1.06 is the newer build. The catalog pushed
with this PR is the verified FitGirl one (it supersedes the sparse-copy catalog).

Pull: 219/219 videos pulled + size-verified against the catalog
(2026-12-05 18:31 UTC). Verification problems: 0.
Pushed to the repos: 172 videos < 25 MB (blob-API cap) under
assets/reference/wwe2k26/bf90-videos/ + the catalog + this handoff + the manifest.
Staged on the VM only: 47 videos >= 25 MB at
/data/2k/extracted/2k26-subsets/bakedfile90/ (too big for the blob API;
same pattern as the bf03 .clips). The CAK is deleted after the push lands;
the pulled videos are the stored copy.

Staged-only videos (>= 25 MB):
- 254755836 Movies/Orion/10216.bk2
- 234504652 Movies/Orion/10116.bk2
- 232978504 Movies/Orion/10316.bk2
- 223702860 Movies/MyGM/2K26_MyGMIntro.bk2
- 159271044 Movies/Showcase/2K26/PNK210.bk2
- 126212732 Movies/Orion/TheIsland_Intro.bk2
- 119155828 Movies/Showcase/2K26/PNK000.bk2
- 108033272 Movies/Showcase/2K26/PNK_Gauntlet_Win_CMPUNK.bk2
- 105528428 Movies/Showcase/2K26/PNK080.bk2
- 102640540 Movies/Showcase/2K26/Outro.bk2
- 101930736 Movies/Showcase/2K26/PNK_Gauntlet_Intro.bk2
- 99982532 Movies/Showcase/2K26/PNK190.bk2
- 98588084 Movies/Showcase/2K26/PNK100.bk2
- 98278656 Movies/Orion/10127.bk2
- 97428192 Movies/Showcase/2K26/PNK120.bk2
- 94264212 Movies/Showcase/2K26/PNK180.bk2
- 92889988 Movies/Showcase/2K26/PNK200.bk2
- 91440916 Movies/Showcase/2K26/PNK170.bk2
- 91030380 Movies/Showcase/2K26/PNK150.bk2
- 87722568 Movies/Showcase/2K26/PNK110.bk2
- 86585564 Movies/Showcase/2K26/PNK130.bk2
- 82676284 Movies/Showcase/2K26/PNK140.bk2
- 80494012 Movies/MyCareer/MyRise_Intro.bk2
- 79308308 Movies/Showcase/2K26/PNK050.bk2
- 78313800 Movies/Orion/10327.bk2
- 76864744 Movies/Orion/10227.bk2
- 67269784 Movies/Orion/13231.bk2
- 66852712 Movies/Showcase/2K26/PNK010.bk2
- 66832588 Movies/Showcase/2K26/PNK160.bk2
- 66324712 Movies/Showcase/2K26/PNK040.bk2
- 63916536 Movies/Showcase/2K26/PNK020.bk2
- 63355124 Movies/Showcase/2K26/PNK070.bk2
- 62703612 Movies/Orion/12227.bk2
- 61661684 Movies/Orion/13201.bk2
- 59621528 Movies/Showcase/2K26/PNK090.bk2
- 56753484 Movies/Showcase/2K26/PNK030.bk2
- 50217192 Movies/fullscreen/BlakeMonroe_StarSparkles.bk2
- 49990716 Movies/Showcase/2K26/PNK060.bk2
- 47416036 Movies/Showcase/2K26/PNK_Gauntlet_Lose_3.bk2
- 45271748 Movies/Showcase/2K26/PNK_Gauntlet_Lose_4.bk2
- 42275648 Movies/MyCareer/3651_MYR_3456512_TourBus_BINK_SIBLING.bk2
- 41673888 Movies/MyCareer/3570_MYR_3336512_TourBus_BINK.bk2
- 33199400 Movies/Showcase/2K26/PNK_Gauntlet_Lose_2.bk2
- 32164432 Movies/MyCareer/3200_MYR_2333508_LivingRoom_BINK.bk2
- 30511224 Movies/Orion/11230.bk2
- 30223548 Movies/Showcase/2K26/PNK_Gauntlet_Lose_01.bk2
- 26272464 Movies/Orion/11219.bk2

Part of Mars's unlock-2K26 order (2026-12-05). Same files land in
WWE-2k-repo under the same paths (two-repo order).
