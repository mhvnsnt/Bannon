Port of Bannon #538 (round-3 images, arcade) to muse/web-upgrade so the content reaches main via the sweep's final web-upgrade→main merge. #538 merged into muse/wrestling-arcade only; this PR applies JUST its changes onto the web-upgrade head — NOT a full arcade merge.

Contents (70 files, all additions, 0 modified, 0 deleted — byte-identical to #538, verified by the coordinator: local bytes match the arcade branch blobs 70/70 before pushing):
- moveset-creator/shots/fight-move/ (43 files): proof shots for creator practice play v13/v14 + baseline + animit4022 (v12 shots excluded as superseded).
- moveset-creator/shots/preview-clips/ (15 files): VM verification screenshots for the preview-clips bank (#520).
- moveset-creator/archive/features/app/portraits/ (12 files): third-encode portraits (Misawa/Kobashi/Kawada…), variant-archive routing per G1 precedent.

All six dest dirs were verified absent on web-upgrade before pushing. Base: muse/web-upgrade.
