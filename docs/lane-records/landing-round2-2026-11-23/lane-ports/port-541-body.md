Port of Bannon #541 (round-3 spaces, arcade) to muse/web-upgrade so the content reaches main via the sweep's final web-upgrade→main merge. #541 merged into muse/wrestling-arcade only; this PR applies JUST its changes onto the web-upgrade head — NOT a full arcade merge.

Contents (325 files, all additions, 0 modified, 0 deleted — byte-identical to #541, verified by the coordinator: local bytes match the arcade branch blobs 325/325 before pushing):
- ts-spaces/ (197 non-hidden files + 45 .harness JSONs): the 9 Muse spaces (25-44-market-research, complete-3d-characters, digital-humans-and-avatars, forge3d-vs-tripo3d, neckbreaker-and-ultra-violence-deep-dive, oracle-300-credits, top-10-learning-and-growing-ai-systems, top-10-money-making-software-ideas, what-people-really-want) — built interactive web apps + definitions + per-build QA audits (audits/ is 55.3 MB of the 61.2 MB).
- space-versions/ (80 files): the Muse-platform version history (v1/v2/v3/live + digests.json ×9 spaces); git has no other copy.
- voices/ (3 files, 1,412 B): Mars's voice picks incl. the avatar voice update (voice IDs + descriptions + sha256 hashes only, no secrets).

Excluded per coordinator decision D8 (regenerable previews, not work product): space_data/*/.previews/ + avatars/.frames/.thumbnails/ — NOT in this PR.

All dest dirs were verified absent on web-upgrade before pushing. Base: muse/web-upgrade.
