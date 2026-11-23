# Bannon landing — staged push plan (connector push_files)

Generated: 2026-11-22 ~19:35 EST, read-only inventory of `~/workspace`. No GitHub access used, nothing pushed.
Connector limits assumed (per task): at most 2,000 files, 16 MiB total UTF-8 content per snapshot, NO binary files, NO deletions.
16 MiB = 16,777,216 B. Clip batches use a 15 MiB (15,728,640 B) safety cap because greedy packing to 16,777,214 B leaves 2 B of headroom.
Suggested repo target for text batches: `docs/` for records, `tools/` for bricks/registries (per `bannon-land-all/INDEX.md` and `CHECKPOINT.md`); branch per batch, PR vs `muse/web-upgrade`, never main directly, no force — per the pack CHECKPOINTs.
WARNING: the workspace is live — `bannon-career-gm-universe-100.md` grew 82,739 → 92,395 B during this inventory. Re-run `du`/size checks on each batch immediately before pushing; do not trust these byte totals blindly.

## Summary

| Batch | Contents | Files | Bytes |
|---|---|---|---|
| B1 | land-all pack as-is | 160 | 5,503,889 B (5.25 MiB) |
| B2 | new/updated records | 25 | 645,777 B (0.62 MiB) |
| B3 | universe text | 15 | 472,823 B (0.45 MiB) |
| B4 | created arenas | 88 | 2,738,560 B (2.61 MiB) |
| B5 | show-mode wiring | 55 | 1,090,487 B (1.04 MiB) |
| B6 | fill-gaps unique + models | 48 | 1,593,086 B (1.52 MiB) |
| B7 | move-packs text | 16 | 624,839 B (0.60 MiB) |
| B8 | rings/arenas/stages text | 48 | 890,832 B (0.85 MiB) |
| B9 | branding metadata | 164 | 128,827 B (0.12 MiB) |
| B10 | all-clips-100 text | 24 | 1,215,683 B (1.16 MiB) |
| C1 | decoded clips (canonical reduced set), greedy 15 MiB pack 1/10 | 7 | 15,728,571 B (15.00 MiB) |
| C2 | decoded clips (canonical reduced set), greedy 15 MiB pack 2/10 | 9 | 15,726,740 B (15.00 MiB) |
| C3 | decoded clips (canonical reduced set), greedy 15 MiB pack 3/10 | 9 | 15,727,619 B (15.00 MiB) |
| C4 | decoded clips (canonical reduced set), greedy 15 MiB pack 4/10 | 11 | 15,713,291 B (14.99 MiB) |
| C5 | decoded clips (canonical reduced set), greedy 15 MiB pack 5/10 | 12 | 15,720,220 B (14.99 MiB) |
| C6 | decoded clips (canonical reduced set), greedy 15 MiB pack 6/10 | 14 | 15,690,809 B (14.96 MiB) |
| C7 | decoded clips (canonical reduced set), greedy 15 MiB pack 7/10 | 15 | 15,727,630 B (15.00 MiB) |
| C8 | decoded clips (canonical reduced set), greedy 15 MiB pack 8/10 | 17 | 15,701,756 B (14.97 MiB) |
| C9 | decoded clips (canonical reduced set), greedy 15 MiB pack 9/10 | 25 | 15,678,160 B (14.95 MiB) |
| C10 | decoded clips (canonical reduced set), greedy 15 MiB pack 10/10 | 16 | 5,073,320 B (4.84 MiB) |

Text batches B1–B10 total: 643 files, 14,904,803 B (14.21 MiB). Clip batches C1–C10 total: 135 files, 146,488,116 B (139.70 MiB).
Every text batch is individually far under both limits (largest is B1 at 5.50 MB / 160 files).

## Already pushed via the connector (do NOT re-push blindly)

- `bannon-push-staging` → branch `muse/push-merge-all-2026-11-22`, commit `7d9c34435f368d3ea4decaf7e223bea5353307c5`, 17 paths (docs + hidden-assets/weapons bricks). Sync file: `bannon-push-staging.muse-github-snapshot-sync.json`.
- `bannon-registry-push` → branch `muse/hidden-props-registry-wired`, commit `13f4a8e07486f9a47b3acd51442e013202dd9782`, 6 paths (CHECKPOINT + hidden-props registry/picker). Sync file: `bannon-registry-push.muse-github-snapshot-sync.json`.
- `bannon-tna-impact-push` → branch `muse/tna-impact-ps2`, commit `0949107f8551ef5c93b3941f624ff3a5e584b6ae`, 6 text paths only (README/MANIFEST/PIECES.sha256/reassemble.sh/push-batches.sh + CHECKPOINT). The 36 binary pieces are NOT in the repo. Sync file: `bannon-tna-impact-push.muse-github-snapshot-sync.json`.
- Several B1 files overlap those already-pushed paths (e.g. hidden-assets bricks/registries). Verify on the branch whether the workspace copy is newer before pushing B1 over them.

## B1 — land-all pack as-is (branch `muse/land-all-bannon-docs-bricks`) — 160 files, 5,503,889 B (5.25 MiB)

- The staged pack: 129 docs + 18 HTML bricks + 8 JSON registries + APPEND_FIX.patch + APPEND_FIX_TEST.py + CHECKPOINT.md + INDEX.md = 160 files.
- 18 bricks in tools/ all node --check PASS (this run: 183/183 candidate files PASS, 0 FAIL — see Inventory headline counts at the end of this plan).
- APPEND_FIX.patch must be applied in the repo checkout BEFORE running any append script (filename-derived marker bug — see pack CHECKPOINT.md).
- 129th doc is bannon-show-mode-systems-100.md at its older 21,993 B pack version; B2 carries the newer 22,518 B top-level version — push B2 after B1 so the newer version wins.
- Source dir: `bannon-land-all/`. Suggested repo paths: `docs/` for docs/, `tools/` for tools/ (per pack INDEX.md).

- `bannon-land-all/APPEND_FIX.patch` — 12,016 B
- `bannon-land-all/APPEND_FIX_TEST.py` — 8,902 B
- `bannon-land-all/CHECKPOINT.md` — 2,000 B
- `bannon-land-all/INDEX.md` — 4,940 B
- `bannon-land-all/docs/bannon-100-a1-sdb-textures.md` — 12,453 B
- `bannon-land-all/docs/bannon-100-cak-route.md` — 11,092 B
- `bannon-land-all/docs/bannon-100-github-route.md` — 11,336 B
- `bannon-land-all/docs/bannon-100-mcd-props.md` — 16,295 B
- `bannon-land-all/docs/bannon-2k-art-replacement-map.md` — 46,401 B
- `bannon-land-all/docs/bannon-2k-quality-phone-pwa.md` — 44,051 B
- `bannon-land-all/docs/bannon-2k19-texture-hunt.md` — 16,028 B
- `bannon-land-all/docs/bannon-2k26-100-percent-execution.md` — 27,991 B
- `bannon-land-all/docs/bannon-2k26-data-live-wiring.md` — 41,792 B
- `bannon-land-all/docs/bannon-2k26-mods-pull-in.md` — 34,331 B
- `bannon-land-all/docs/bannon-2k26-show-universe-island.md` — 58,650 B
- `bannon-land-all/docs/bannon-2k26-to-100-percent.md` — 34,273 B
- `bannon-land-all/docs/bannon-617k-tris-plan.md` — 16,229 B
- `bannon-land-all/docs/bannon-HANDOFF-2K26-100-percent.md` — 31,189 B
- `bannon-land-all/docs/bannon-actual-versions-done.md` — 17,100 B
- `bannon-land-all/docs/bannon-all-animations-clips-sources.md` — 15,831 B
- `bannon-land-all/docs/bannon-all-textured-retextured.md` — 9,318 B
- `bannon-land-all/docs/bannon-animations-plan.md` — 42,784 B
- `bannon-land-all/docs/bannon-batch-A1-prep.md` — 4,497 B
- `bannon-land-all/docs/bannon-bk2-videos-voiceovers-all-modes.md` — 51,957 B
- `bannon-land-all/docs/bannon-branded-rings-rebrand.md` — 35,255 B
- `bannon-land-all/docs/bannon-branding-measurements.md` — 37,093 B
- `bannon-land-all/docs/bannon-cak-extracted-report.md` — 13,700 B
- `bannon-land-all/docs/bannon-cak-mcd-extraction.md` — 17,311 B
- `bannon-land-all/docs/bannon-cak-vm-restore.md` — 5,712 B
- `bannon-land-all/docs/bannon-closed-source-closest-equivalents.md` — 44,366 B
- `bannon-land-all/docs/bannon-comebacks-multiman-caveats.md` — 21,326 B
- `bannon-land-all/docs/bannon-creator-freedom.md` — 48,495 B
- `bannon-land-all/docs/bannon-crowd-plan.md` — 26,074 B
- `bannon-land-all/docs/bannon-decisions-answered-from-code.md` — 31,282 B
- `bannon-land-all/docs/bannon-decisions-clarified.md` — 27,674 B
- `bannon-land-all/docs/bannon-deep-study-all-systems.md` — 48,508 B
- `bannon-land-all/docs/bannon-diving-finishers-caveats.md` — 36,598 B
- `bannon-land-all/docs/bannon-diving-finishers-clips.md` — 23,356 B
- `bannon-land-all/docs/bannon-diving-finishers.md` — 28,103 B
- `bannon-land-all/docs/bannon-dynasty-labyrinth-spec.md` — 18,602 B
- `bannon-land-all/docs/bannon-euphoria-endorphin-legit.md` — 35,173 B
- `bannon-land-all/docs/bannon-everything-wired-100.md` — 12,130 B
- `bannon-land-all/docs/bannon-everything-wired-done.md` — 23,076 B
- `bannon-land-all/docs/bannon-faceclub-shinobi-island.md` — 22,910 B
- `bannon-land-all/docs/bannon-fans-implementation-plan.md` — 39,428 B
- `bannon-land-all/docs/bannon-fill-all-gaps-live.md` — 21,969 B
- `bannon-land-all/docs/bannon-finish-here.md` — 20,023 B
- `bannon-land-all/docs/bannon-free-stuff-wired-art.md` — 26,459 B
- `bannon-land-all/docs/bannon-gap-2k26.md` — 58,472 B
- `bannon-land-all/docs/bannon-gap-other-games.md` — 64,433 B
- `bannon-land-all/docs/bannon-gap5-rebrands.md` — 7,058 B
- `bannon-land-all/docs/bannon-gm-jcw-nuketown-source.md` — 10,639 B
- `bannon-land-all/docs/bannon-hidden-arenas-catalogue.md` — 45,072 B
- `bannon-land-all/docs/bannon-hidden-assets-unhidden.md` — 22,573 B
- `bannon-land-all/docs/bannon-hidden-props-catalogue.md` — 135,381 B
- `bannon-land-all/docs/bannon-hidden-systems-catalogue.md` — 88,203 B
- `bannon-land-all/docs/bannon-how-2k-builds-it.md` — 30,830 B
- `bannon-land-all/docs/bannon-list-1-to-6-done.md` — 23,869 B
- `bannon-land-all/docs/bannon-list1-faceclub-done.md` — 8,322 B
- `bannon-land-all/docs/bannon-list2-tna-rebrand-done.md` — 18,249 B
- `bannon-land-all/docs/bannon-list3-cak-done.md` — 18,764 B
- `bannon-land-all/docs/bannon-list4-mcd-tier0-done.md` — 14,881 B
- `bannon-land-all/docs/bannon-list5-optimizer-2k19-done.md` — 16,474 B
- `bannon-land-all/docs/bannon-list6-sketchfab-eras-chamber-done.md` — 25,723 B
- `bannon-land-all/docs/bannon-matchtypes-bannon-inventory.md` — 44,836 B
- `bannon-land-all/docs/bannon-matchtypes-expanded-wiring.md` — 25,561 B
- `bannon-land-all/docs/bannon-matchtypes-other-games-setup.md` — 56,275 B
- `bannon-land-all/docs/bannon-missing-append-merge.md` — 25,585 B
- `bannon-land-all/docs/bannon-missing-arenas.md` — 34,114 B
- `bannon-land-all/docs/bannon-missing-art-assets.md` — 19,713 B
- `bannon-land-all/docs/bannon-missing-cak-announce.md` — 22,149 B
- `bannon-land-all/docs/bannon-missing-list-done.md` — 32,040 B
- `bannon-land-all/docs/bannon-missing-tier0-sdb.md` — 19,004 B
- `bannon-land-all/docs/bannon-missing-txt-showcase.md` — 46,893 B
- `bannon-land-all/docs/bannon-missing-ui-bk2.md` — 22,339 B
- `bannon-land-all/docs/bannon-missing-voice-music.md` — 35,555 B
- `bannon-land-all/docs/bannon-modded-move-packs-moveset.md` — 13,077 B
- `bannon-land-all/docs/bannon-other-wrestling-games-survey.md` — 61,699 B
- `bannon-land-all/docs/bannon-ottr-promotions-arenas.md` — 26,391 B
- `bannon-land-all/docs/bannon-paid-mods-watchlist.md` — 11,490 B
- `bannon-land-all/docs/bannon-predecoded-decode.md` — 18,632 B
- `bannon-land-all/docs/bannon-predecoded-everything.md` — 14,754 B
- `bannon-land-all/docs/bannon-predecoded-inventory.md` — 26,849 B
- `bannon-land-all/docs/bannon-predecoded-pullin.md` — 23,798 B
- `bannon-land-all/docs/bannon-push-merge-all.md` — 3,667 B
- `bannon-land-all/docs/bannon-put-together-fighters-animations.md` — 48,008 B
- `bannon-land-all/docs/bannon-put-together-like-2k26.md` — 18,073 B
- `bannon-land-all/docs/bannon-put-together-matches-modes.md` — 97,095 B
- `bannon-land-all/docs/bannon-put-together-physics-deploy.md` — 61,031 B
- `bannon-land-all/docs/bannon-put-together-ring-arena.md` — 31,713 B
- `bannon-land-all/docs/bannon-registry-wired-merge.md` — 6,263 B
- `bannon-land-all/docs/bannon-remaining-textures.md` — 15,053 B
- `bannon-land-all/docs/bannon-removed-features-gameplay.md` — 40,771 B
- `bannon-land-all/docs/bannon-removed-features-ladder-cage.md` — 39,169 B
- `bannon-land-all/docs/bannon-removed-features-modes.md` — 57,053 B
- `bannon-land-all/docs/bannon-removed-features.md` — 24,799 B
- `bannon-land-all/docs/bannon-retexture-bannon-canon.md` — 10,586 B
- `bannon-land-all/docs/bannon-ring-kit-plan.md` — 37,814 B
- `bannon-land-all/docs/bannon-ring-types-assignments.md` — 16,812 B
- `bannon-land-all/docs/bannon-ringkit-turnbuckle-fix.md` — 11,377 B
- `bannon-land-all/docs/bannon-sdks-decomp-recomp.md` — 46,778 B
- `bannon-land-all/docs/bannon-sdks-free-log.md` — 20,320 B
- `bannon-land-all/docs/bannon-sdks-pull-in-log.md` — 11,400 B
- `bannon-land-all/docs/bannon-shinobi-lighting-crowd.md` — 13,537 B
- `bannon-land-all/docs/bannon-show-mode-systems-100.md` — 21,993 B
- `bannon-land-all/docs/bannon-springboard-announce-table-finishers.md` — 30,263 B
- `bannon-land-all/docs/bannon-stages-textured-complete.md` — 10,080 B
- `bannon-land-all/docs/bannon-steps-placement.md` — 25,803 B
- `bannon-land-all/docs/bannon-story-mode-cutscene-videos.md` — 14,928 B
- `bannon-land-all/docs/bannon-story-mode-objectives-count.md` — 18,649 B
- `bannon-land-all/docs/bannon-story-mode-showcase-base.md` — 46,980 B
- `bannon-land-all/docs/bannon-story-mode.md` — 29,210 B
- `bannon-land-all/docs/bannon-study-unreleased-games.md` — 36,052 B
- `bannon-land-all/docs/bannon-systems-physics-mechanics.md` — 21,527 B
- `bannon-land-all/docs/bannon-tna-impact-ps2.md` — 4,011 B
- `bannon-land-all/docs/bannon-tris-file-table.md` — 19,089 B
- `bannon-land-all/docs/bannon-unblock-cluster-a-access-repo.md` — 27,962 B
- `bannon-land-all/docs/bannon-unblock-cluster-b-extraction.md` — 30,103 B
- `bannon-land-all/docs/bannon-unblock-cluster-c-content.md` — 21,189 B
- `bannon-land-all/docs/bannon-unblock-everything.md` — 19,872 B
- `bannon-land-all/docs/bannon-universal-animations-plan.md` — 43,195 B
- `bannon-land-all/docs/bannon-visual-check-wh-prs.md` — 19,254 B
- `bannon-land-all/docs/bannon-vm-restore-report.md` — 7,290 B
- `bannon-land-all/docs/bannon-weapons-cages-matchtypes-menus-part-matchtypes.md` — 41,214 B
- `bannon-land-all/docs/bannon-weapons-cages-matchtypes-menus-part-menus.md` — 74,401 B
- `bannon-land-all/docs/bannon-weapons-cages-matchtypes-menus-part-weapons.md` — 50,422 B
- `bannon-land-all/docs/bannon-weapons-cages-matchtypes-menus.md` — 21,537 B
- `bannon-land-all/docs/bannon-what-else-to-do.md` — 22,912 B
- `bannon-land-all/docs/bannon-wired-append-a1.md` — 45,209 B
- `bannon-land-all/docs/bannon-wired-rings.md` — 29,530 B
- `bannon-land-all/docs/bannon-wired-shows-branding-phone.md` — 73,450 B
- `bannon-land-all/docs/bannon-wired-weapons-cages-mitb.md` — 42,186 B
- `bannon-land-all/docs/bannon-wiring-weapons-cages-mitb.md` — 22,700 B
- `bannon-land-all/tools/FREE_TOOLS_REGISTRY.json` — 17,159 B
- `bannon-land-all/tools/comebacks-multiman/BANNON_COMEBACKS_MULTIMAN.html` — 53,037 B
- `bannon-land-all/tools/comebacks-multiman/BANNON_COMMUNITY_FEATURES.json` — 57,430 B
- `bannon-land-all/tools/comebacks-multiman/BANNON_GAMEPLAY_SYSTEMS.html` — 54,690 B
- `bannon-land-all/tools/comebacks-multiman/BANNON_MATCHTYPES_MODES.html` — 48,241 B
- `bannon-land-all/tools/comebacks-multiman/BANNON_REMOVED_MATCHTYPES.json` — 36,180 B
- `bannon-land-all/tools/diving-finishers/BANNON_DIVING_FINISHERS.html` — 49,426 B
- `bannon-land-all/tools/fill-gaps/BANNON_CREATE_A_STORY.html` — 15,772 B
- `bannon-land-all/tools/fill-gaps/BANNON_DIVING_FINISHERS.html` — 25,882 B
- `bannon-land-all/tools/fill-gaps/BANNON_FILL_GAPS_WIRING.html` — 32,031 B
- `bannon-land-all/tools/fill-gaps/BANNON_INTERGENDER_BLOOD.html` — 18,394 B
- `bannon-land-all/tools/fill-gaps/BANNON_OMG_MATCHCREATOR.html` — 24,766 B
- `bannon-land-all/tools/fill-gaps/BANNON_PRECRACKED_SOURCES.json` — 70,377 B
- `bannon-land-all/tools/hidden-assets/BANNON_HIDDEN_ASSETS.html` — 1,614 B
- `bannon-land-all/tools/hidden-assets/BANNON_HIDDEN_PROPS_PICKER.html` — 3,758 B
- `bannon-land-all/tools/hidden-assets/BANNON_HIDDEN_PROPS_REGISTRY.json` — 399,048 B
- `bannon-land-all/tools/hidden-assets/BANNON_HIDDEN_PROPS_WIRED.json` — 324,282 B
- `bannon-land-all/tools/hidden-assets/BANNON_PROPS_SET.json` — 26,538 B
- `bannon-land-all/tools/moveset-creator/BANNON_MOVESET_CREATOR.html` — 91,710 B
- `bannon-land-all/tools/moveset-creator/MOD_MOVES_REGISTRY.json` — 71,741 B
- `bannon-land-all/tools/moveset-creator/MOVESET_CREATOR_MOVES.json` — 92,839 B
- `bannon-land-all/tools/moveset-creator/demo.html` — 14,201 B
- `bannon-land-all/tools/rings/BANNON_RING_NSIDED.html` — 36,086 B
- `bannon-land-all/tools/weapons-cages-mitb/BANNON_CAGES.html` — 8,836 B
- `bannon-land-all/tools/weapons-cages-mitb/BANNON_MATCH_ENGINES.html` — 15,931 B
- `bannon-land-all/tools/weapons-cages-mitb/BANNON_MITB.html` — 6,201 B
- `bannon-land-all/tools/weapons-cages-mitb/BANNON_WEAPONS_2K26.html` — 19,613 B

## B2 — records written/updated after the land-all pack — 25 files, 645,777 B (0.62 MiB)

- 23 top-level `bannon-*.md` records NOT in the pack (620,175 B at plan-write time — up from 610,519 B during this run because bannon-career-gm-universe-100.md grew 82,739 → 92,395 B) + updated `bannon-show-mode-systems-100.md` (22,518 B) + `bannon-handoff-push/CHECKPOINT.md` (3,084 B) = 645,777 B total.
- `bannon-handoff-push/docs/HANDOFF_2K26_100_PERCENT.md` is byte-identical to top-level `bannon-HANDOFF-2K26-100-percent.md` (already in B1) — excluded, do not push twice.
- Includes the new headline records: bannon-career-gm-universe-100.md, bannon-real-2k26-files-only.md, bannon-real-2k26-locked-budget.md, bannon-show-mode-audit-28.md, bannon-arenas-audit.md, bannon-arenas-lighting-build.md, bannon-shinobi-vs-2k26-audit.md.

- `bannon-2k26-percent-to-100.md` — 34,899 B
- `bannon-all-md-landed.md` — 20,368 B
- `bannon-arenas-audit.md` — 36,356 B
- `bannon-arenas-lighting-build.md` — 23,835 B
- `bannon-arenas-show-worthy-lighting.md` — 22,124 B
- `bannon-audit-lane-c-animations-audio-ui-island-story-mygm-universe.md` — 57,289 B
- `bannon-career-gm-universe-100.md` — 92,395 B
- `bannon-created-arenas-shows-wiring.md` — 19,719 B
- `bannon-decode-verify.md` — 6,612 B
- `bannon-live-check-2026-11-22.md` — 4,017 B
- `bannon-models-fighting-wiring.md` — 38,451 B
- `bannon-models-inventory.md` — 11,676 B
- `bannon-real-2k26-audit-standins.md` — 20,531 B
- `bannon-real-2k26-files-only.md` — 27,811 B
- `bannon-real-2k26-locked-budget.md` — 50,855 B
- `bannon-real-2k26-replacements.md` — 26,935 B
- `bannon-shinobi-upgrades-built.md` — 8,368 B
- `bannon-shinobi-vs-2k26-arena.md` — 9,344 B
- `bannon-shinobi-vs-2k26-audit.md` — 33,156 B
- `bannon-show-mode-audit-28.md` — 43,824 B
- `bannon-show-mode-play.md` — 14,501 B
- `bannon-show-mode-wiring.md` — 4,917 B
- `bannon-universe-gm-rosters-shows.md` — 12,192 B
- `bannon-show-mode-systems-100.md` — 22,518 B
- `bannon-handoff-push/CHECKPOINT.md` — 3,084 B

## B3 — Universe / GM / Rosters / Shows — text only — 15 files, 472,823 B (0.45 MiB)

- 3 HTML bricks (BANNON_UNIVERSE.html, BANNON_GM_MODE.html, BANNON_ROSTERS.html) + BANNON_SHOWS_WIRING.json + WIRING_NOTE.md + rosters-from-books.md + build/verify scripts + images/INDEX.md. All syntax PASS.
- The 72 show images are BINARY and are NOT in this batch — see §Cannot-push (72 PNGs, 1,804,361 B + 3 contact sheets 1,808,259 B).

- `bannon-universe-gm-rosters-shows/BANNON_GM_MODE.html` — 78,096 B
- `bannon-universe-gm-rosters-shows/BANNON_ROSTERS.html` — 74,862 B
- `bannon-universe-gm-rosters-shows/BANNON_SHOWS_WIRING.json` — 88,805 B
- `bannon-universe-gm-rosters-shows/BANNON_UNIVERSE.html` — 78,842 B
- `bannon-universe-gm-rosters-shows/WIRING_NOTE.md` — 13,086 B
- `bannon-universe-gm-rosters-shows/apply_lane1.py` — 32,881 B
- `bannon-universe-gm-rosters-shows/build_bricks.py` — 18,308 B
- `bannon-universe-gm-rosters-shows/build_show_images.py` — 11,897 B
- `bannon-universe-gm-rosters-shows/images/INDEX.md` — 11,940 B
- `bannon-universe-gm-rosters-shows/make_index.py` — 11,241 B
- `bannon-universe-gm-rosters-shows/rosters-from-books.md` — 37,826 B
- `bannon-universe-gm-rosters-shows/sheets.py` — 1,288 B
- `bannon-universe-gm-rosters-shows/test_bricks.cjs` — 10,213 B
- `bannon-universe-gm-rosters-shows/verify.py` — 1,352 B
- `bannon-universe-gm-rosters-shows/verify2.py` — 2,186 B

## B4 — Created arenas / shows wiring — 88 files, 2,738,560 B (2.61 MiB)

- 16 arena JSONs (~73–77 KB each, incl. shinobi_island, lucha_eternal, level99_arena, dynasty_labyrinth) + 51 propset JSONs (~26 KB each) + arenas_37_map.json + creator_picker_data.json + deploy_additions.json + 2 HTML (arena lighting, created-arenas/shows picker) + build_wiring.py + pr/PR_BODY.md + pr/PR_PACK.txt. All 88 JSONs parse, both HTML pass node --check.

- `bannon-created-arenas-shows/BANNON_ARENA_LIGHTING.html` — 1,982 B
- `bannon-created-arenas-shows/BANNON_CREATED_ARENAS_SHOWS_PICKER.html` — 25,904 B
- `bannon-created-arenas-shows/arenas/administration.json` — 73,876 B
- `bannon-created-arenas-shows/arenas/citadel.json` — 73,825 B
- `bannon-created-arenas-shows/arenas/colosseum.json` — 73,890 B
- `bannon-created-arenas-shows/arenas/dynasty_labyrinth.json` — 76,882 B
- `bannon-created-arenas-shows/arenas/gallery.json` — 73,708 B
- `bannon-created-arenas-shows/arenas/heaven.json` — 73,834 B
- `bannon-created-arenas-shows/arenas/hiac2009.json` — 73,711 B
- `bannon-created-arenas-shows/arenas/level99_arena.json` — 73,750 B
- `bannon-created-arenas-shows/arenas/lucha_eternal.json` — 73,365 B
- `bannon-created-arenas-shows/arenas/noise.json` — 73,689 B
- `bannon-created-arenas-shows/arenas/sanctuary.json` — 73,781 B
- `bannon-created-arenas-shows/arenas/shinobi_island.json` — 73,770 B
- `bannon-created-arenas-shows/arenas/temple.json` — 73,746 B
- `bannon-created-arenas-shows/arenas/tlc2009.json` — 73,496 B
- `bannon-created-arenas-shows/arenas/wm20.json` — 73,241 B
- `bannon-created-arenas-shows/arenas/wm30.json` — 73,259 B
- `bannon-created-arenas-shows/arenas_37_map.json` — 32,748 B
- `bannon-created-arenas-shows/build_wiring.py` — 56,519 B
- `bannon-created-arenas-shows/creator_picker_data.json` — 25,551 B
- `bannon-created-arenas-shows/deploy_additions.json` — 3,227 B
- `bannon-created-arenas-shows/pr/PR_BODY.md` — 877 B
- `bannon-created-arenas-shows/pr/PR_PACK.txt` — 1,702 B
- `bannon-created-arenas-shows/propsets/administration.propset.json` — 26,384 B
- `bannon-created-arenas-shows/propsets/boston_garden_88.propset.json` — 26,388 B
- `bannon-created-arenas-shows/propsets/citadel.propset.json` — 26,370 B
- `bannon-created-arenas-shows/propsets/collision_in_korea_95.propset.json` — 26,398 B
- `bannon-created-arenas-shows/propsets/colosseum.propset.json` — 26,140 B
- `bannon-created-arenas-shows/propsets/dynasty_labyrinth.propset.json` — 26,176 B
- `bannon-created-arenas-shows/propsets/elimination_chamber_2026.propset.json` — 26,199 B
- `bannon-created-arenas-shows/propsets/gallery.propset.json` — 26,370 B
- `bannon-created-arenas-shows/propsets/gm_construct.propset.json` — 26,380 B
- `bannon-created-arenas-shows/propsets/heaven.propset.json` — 26,368 B
- `bannon-created-arenas-shows/propsets/hiac2009.propset.json` — 26,162 B
- `bannon-created-arenas-shows/propsets/jcw_lunacy.propset.json` — 26,376 B
- `bannon-created-arenas-shows/propsets/level99_arena.propset.json` — 26,382 B
- `bannon-created-arenas-shows/propsets/lucha_eternal.propset.json` — 26,382 B
- `bannon-created-arenas-shows/propsets/noise.propset.json` — 26,366 B
- `bannon-created-arenas-shows/propsets/nwa_on_tbs.propset.json` — 26,376 B
- `bannon-created-arenas-shows/propsets/raw_2026_msg.propset.json` — 26,380 B
- `bannon-created-arenas-shows/propsets/raw_2026_ng.propset.json` — 26,378 B
- `bannon-created-arenas-shows/propsets/raw_2026_rtw.propset.json` — 26,380 B
- `bannon-created-arenas-shows/propsets/raw_93.propset.json` — 26,368 B
- `bannon-created-arenas-shows/propsets/sanctuary.propset.json` — 26,374 B
- `bannon-created-arenas-shows/propsets/shinobi_island.propset.json` — 26,384 B
- `bannon-created-arenas-shows/propsets/smackdown_2026_msg.propset.json` — 26,392 B
- `bannon-created-arenas-shows/propsets/smackdown_2026_ng.propset.json` — 26,390 B
- `bannon-created-arenas-shows/propsets/smackdown_2026_rtw.propset.json` — 26,392 B
- `bannon-created-arenas-shows/propsets/temple.propset.json` — 26,368 B
- `bannon-created-arenas-shows/propsets/tlc2009.propset.json` — 26,136 B
- `bannon-created-arenas-shows/propsets/wcw_bash_at_the_beach_95.propset.json` — 26,404 B
- `bannon-created-arenas-shows/propsets/wcw_halloween_havoc_98.propset.json` — 26,400 B
- `bannon-created-arenas-shows/propsets/wcw_halloween_havoc_99.propset.json` — 26,400 B
- `bannon-created-arenas-shows/propsets/wcw_mgm.propset.json` — 26,370 B
- `bannon-created-arenas-shows/propsets/wcw_saturday_night_94.propset.json` — 26,398 B
- `bannon-created-arenas-shows/propsets/wcw_saturday_night_95.propset.json` — 26,398 B
- `bannon-created-arenas-shows/propsets/wcw_starrcade_93.propset.json` — 26,388 B
- `bannon-created-arenas-shows/propsets/wcw_world_war_3.propset.json` — 26,386 B
- `bannon-created-arenas-shows/propsets/wm20.propset.json` — 26,364 B
- `bannon-created-arenas-shows/propsets/wm30.propset.json` — 26,364 B
- `bannon-created-arenas-shows/propsets/wrestlemania_1.propset.json` — 26,384 B
- `bannon-created-arenas-shows/propsets/wrestlemania_10.propset.json` — 26,386 B
- `bannon-created-arenas-shows/propsets/wrestlemania_11.propset.json` — 26,386 B
- `bannon-created-arenas-shows/propsets/wrestlemania_12.propset.json` — 26,386 B
- `bannon-created-arenas-shows/propsets/wrestlemania_2.propset.json` — 26,384 B
- `bannon-created-arenas-shows/propsets/wrestlemania_3.propset.json` — 26,384 B
- `bannon-created-arenas-shows/propsets/wrestlemania_4.propset.json` — 26,384 B
- `bannon-created-arenas-shows/propsets/wrestlemania_42_saturday_afternoon.propset.json` — 26,424 B
- `bannon-created-arenas-shows/propsets/wrestlemania_42_saturday_night.propset.json` — 26,416 B
- `bannon-created-arenas-shows/propsets/wrestlemania_42_sunday_afternoon.propset.json` — 26,420 B
- `bannon-created-arenas-shows/propsets/wrestlemania_42_sunday_night.propset.json` — 26,412 B
- `bannon-created-arenas-shows/propsets/wrestlemania_5.propset.json` — 26,384 B
- `bannon-created-arenas-shows/propsets/wrestlemania_6.propset.json` — 26,384 B
- `bannon-created-arenas-shows/propsets/wrestlemania_7.propset.json` — 26,384 B
- `bannon-created-arenas-shows/propsets/wrestlemania_8.propset.json` — 26,384 B
- `bannon-created-arenas-shows/propsets/wrestlemania_9.propset.json` — 26,384 B
- `bannon-created-arenas-shows/shows/friday_night_jpcw.showprofile` — 978 B
- `bannon-created-arenas-shows/shows/monday_night_iron.showprofile` — 976 B
- `bannon-created-arenas-shows/shows/monday_night_nwc.showprofile` — 946 B
- `bannon-created-arenas-shows/shows/netfed.showprofile` — 993 B
- `bannon-created-arenas-shows/shows/proving_ground.showprofile` — 1,025 B
- `bannon-created-arenas-shows/shows/sandlot.showprofile` — 1,025 B
- `bannon-created-arenas-shows/shows/saturday_night_level_99.showprofile` — 957 B
- `bannon-created-arenas-shows/shows/sunday_night_core_unlocked.showprofile` — 947 B
- `bannon-created-arenas-shows/shows/war_games_tournament_turmoil.showprofile` — 1,168 B
- `bannon-created-arenas-shows/shows/wednesday_night_slaughterhouse.showprofile` — 933 B
- `bannon-created-arenas-shows/shows/wednesday_night_vogue.showprofile` — 962 B

## B5 — Show-mode wiring + extracted live bricks — 55 files, 1,090,487 B (1.04 MiB)

- bannon-show-mode-wiring/ (30 files: BANNON_SHOW_MODE_WIRING.html, BANNON_HIDDEN_ASSETS.html, bundle_apk_assets.cjs + orig/, 8 wwe2k26 fixture JSONs, append_bricks*.py, build_deploy_tree.py, tests) + bannon-show-mode-play/bricks/ (23 extracted .js bricks, 473,159 B) + bricks_manifest.json + extract_bricks.cjs.
- CAUTION: the 23 .js bricks were EXTRACTED FROM the live build (BANNON_v150.live.html, 5,614,597 B) — the census says Create-Show/Create-Arena/Shows/Island/Sdb bricks are already live on main. Pushing them as standalone files is a repo-structuring decision, not new content; confirm with the parent before pushing them as new files.
- EXCLUDED from this batch (snapshots/reference only, do not push): BANNON_v150.live.html (5,614,597 B), ENG.strings.json (8,548,195 B), harness.cjs run logs/results.json.

- `bannon-show-mode-play/bricks/036_fighter_moveset_roster.js` — 60,184 B
- `bannon-show-mode-play/bricks/132_jukebox.js` — 21,189 B
- `bannon-show-mode-play/bricks/133_universe.js` — 22,524 B
- `bannon-show-mode-play/bricks/135_story.js` — 14,206 B
- `bannon-show-mode-play/bricks/136_career.js` — 8,925 B
- `bannon-show-mode-play/bricks/147_godwithin.js` — 6,041 B
- `bannon-show-mode-play/bricks/148_promotions.js` — 5,769 B
- `bannon-show-mode-play/bricks/151_environments.js` — 12,486 B
- `bannon-show-mode-play/bricks/154_training_minigames.js` — 3,744 B
- `bannon-show-mode-play/bricks/169_cards_myfaction.js` — 10,146 B
- `bannon-show-mode-play/bricks/189_life.js` — 56,578 B
- `bannon-show-mode-play/bricks/256_create_show_2k26.js` — 50,732 B
- `bannon-show-mode-play/bricks/259_k26_entrance_data.js` — 18,531 B
- `bannon-show-mode-play/bricks/260_k26_championships.js` — 11,524 B
- `bannon-show-mode-play/bricks/261_k26_matchtypes.js` — 8,613 B
- `bannon-show-mode-play/bricks/262_k26_systems_data.js` — 8,050 B
- `bannon-show-mode-play/bricks/263_k26_modes_and_godwithin_island.js` — 81,131 B
- `bannon-show-mode-play/bricks/265_create_arena_2k26.js` — 16,608 B
- `bannon-show-mode-play/bricks/266_shows_7_weekly.js` — 19,708 B
- `bannon-show-mode-play/bricks/268_sdb2k26.js` — 9,599 B
- `bannon-show-mode-play/bricks/269_caw2k26_parts.js` — 7,827 B
- `bannon-show-mode-play/bricks/270_clips2k26.js` — 9,301 B
- `bannon-show-mode-play/bricks/271_island_content.js` — 9,743 B
- `bannon-show-mode-play/bricks_manifest.json` — 2,573 B
- `bannon-show-mode-play/extract_bricks.cjs` — 2,561 B
- `bannon-show-mode-wiring/BANNON_HIDDEN_ASSETS.html` — 2,214 B
- `bannon-show-mode-wiring/BANNON_SHOW_MODE_WIRING.html` — 42,566 B
- `bannon-show-mode-wiring/DIFF_SUMMARY.md` — 11,028 B
- `bannon-show-mode-wiring/README.md` — 3,724 B
- `bannon-show-mode-wiring/RUN_SHEET.md` — 11,160 B
- `bannon-show-mode-wiring/append_bricks.py` — 5,462 B
- `bannon-show-mode-wiring/append_bricks_creation.py` — 4,263 B
- `bannon-show-mode-wiring/append_bricks_modes.py` — 2,664 B
- `bannon-show-mode-wiring/append_bricks_showmode.py` — 7,130 B
- `bannon-show-mode-wiring/build_deploy_tree.py` — 12,850 B
- `bannon-show-mode-wiring/bundle_apk_assets.cjs` — 13,746 B
- `bannon-show-mode-wiring/fixtures/wwe2k26-championship-registry.json` — 20,460 B
- `bannon-show-mode-wiring/fixtures/wwe2k26-match-creator-tables.json` — 6,803 B
- `bannon-show-mode-wiring/fixtures/wwe2k26-match-types.json` — 22,541 B
- `bannon-show-mode-wiring/fixtures/wwe2k26-modes-registry.json` — 16,405 B
- `bannon-show-mode-wiring/fixtures/wwe2k26-mygm-stars.json` — 45,868 B
- `bannon-show-mode-wiring/fixtures/wwe2k26-tier0-teams.json` — 9,341 B
- `bannon-show-mode-wiring/fixtures/wwe2k26-tier23-tables.json` — 81,570 B
- `bannon-show-mode-wiring/fixtures/wwe2k26-universe-data.json` — 216,319 B
- `bannon-show-mode-wiring/orig/append_bricks.py` — 1,912 B
- `bannon-show-mode-wiring/orig/append_bricks_creation.py` — 2,259 B
- `bannon-show-mode-wiring/orig/append_bricks_modes.py` — 2,664 B
- `bannon-show-mode-wiring/orig/build_deploy_tree.py` — 10,230 B
- `bannon-show-mode-wiring/orig/bundle_apk_assets.cjs` — 12,701 B
- `bannon-show-mode-wiring/patches/append_bricks.py.patch` — 6,033 B
- `bannon-show-mode-wiring/patches/append_bricks_creation.py.patch` — 3,930 B
- `bannon-show-mode-wiring/patches/build_deploy_tree.py.patch` — 4,051 B
- `bannon-show-mode-wiring/patches/bundle_apk_assets.cjs.patch` — 2,862 B
- `bannon-show-mode-wiring/test_append_simulation.py` — 8,782 B
- `bannon-show-mode-wiring/test_show_mode_wiring.cjs` — 20,656 B

## B6 — Fill-gaps unique files + models-perfected — 48 files, 1,593,086 B (1.52 MiB)

- fill-gaps unique text (36 files, 1,376,197 B): 23 clip JSONs in clips/ (4 moves, 1,192,261 B) + CLIP_MAP.json + harness + intergender/blood/story + precracked-removed docs. The 6 fill-gaps files byte-identical to B1 land-all/tools copies are EXCLUDED here (BANNON_FILL_GAPS_WIRING.html, BANNON_CREATE_A_STORY.html, BANNON_INTERGENDER_BLOOD.html, BANNON_DIVING_FINISHERS.html, BANNON_OMG_MATCHCREATOR.html, BANNON_PRECRACKED_SOURCES.json).
- models-perfected (12 files, 216,889 B): twist-driver/clip-resolver/move-execution-seam .mjs + harness + resolver-data + joint_mapping.json. All syntax PASS.
- NOTE: bannon-fill-gaps also holds a SECOND BANNON_DIVING_FINISHERS.html variant (diving-finishers lane, 49,426 B) — it is NOT in B1 (B1 has only the fill-gaps 25,882 B copy) and NOT in this batch's unique list because its filename collides; the parent must decide which variant lands and under which path. See pack INDEX.md (1 known 2-variant exception).

- `bannon-fill-gaps/CHECKPOINT.md` — 5,401 B
- `bannon-fill-gaps/_harness/fillgaps_harness.js` — 7,883 B
- `bannon-fill-gaps/_harness/fillgaps_wiring.js` — 27,379 B
- `bannon-fill-gaps/clips-live-wiring.md` — 20,441 B
- `bannon-fill-gaps/clips/CLIP_MAP.json` — 35,197 B
- `bannon-fill-gaps/clips/coup-de-grace-2-dexter-54889/54889_0_0_0.json` — 64,527 B
- `bannon-fill-gaps/clips/coup-de-grace-2-dexter-54889/54889_140_0_0.json` — 29,270 B
- `bannon-fill-gaps/clips/coup-de-grace-2-dexter-54889/54889_140_1_0.json` — 9,010 B
- `bannon-fill-gaps/clips/coup-de-grace-2-dexter-54889/54889_50_0_0.json` — 41,103 B
- `bannon-fill-gaps/clips/coup-de-grace-2-dexter-54889/54889_50_1_0.json` — 44,159 B
- `bannon-fill-gaps/clips/coup-de-grace-2-dexter-54889/Coup_de_GrÃ¢ce_2.move` — 464 B
- `bannon-fill-gaps/clips/rope-walk-coup-de-grace-golden-40944/40944_0_0_0.json` — 63,227 B
- `bannon-fill-gaps/clips/rope-walk-coup-de-grace-golden-40944/40944_1_0_0.json` — 58,746 B
- `bannon-fill-gaps/clips/rope-walk-coup-de-grace-golden-40944/40944_30_0_0.json` — 41,721 B
- `bannon-fill-gaps/clips/rope-walk-coup-de-grace-golden-40944/40944_30_1_0.json` — 35,149 B
- `bannon-fill-gaps/clips/rope-walk-coup-de-grace-golden-40944/40944_40_0_0.json` — 39,709 B
- `bannon-fill-gaps/clips/rope-walk-coup-de-grace-golden-40944/40944_40_1_0.json` — 35,153 B
- `bannon-fill-gaps/clips/rope-walk-coup-de-grace-golden-40944/Rope_Walking_Coup_De_Grace.move` — 472 B
- `bannon-fill-gaps/clips/standing-shooting-star-kamigoye-dexter-55256/55256_0_0_0.json` — 57,025 B
- `bannon-fill-gaps/clips/standing-shooting-star-kamigoye-dexter-55256/55256_0_1_0.json` — 33,521 B
- `bannon-fill-gaps/clips/standing-shooting-star-kamigoye-dexter-55256/55256_1_0_0.json` — 75,109 B
- `bannon-fill-gaps/clips/standing-shooting-star-kamigoye-dexter-55256/55256_1_1_0.json` — 34,805 B
- `bannon-fill-gaps/clips/standing-shooting-star-kamigoye-dexter-55256/55256_80_0_0.json` — 52,196 B
- `bannon-fill-gaps/clips/standing-shooting-star-kamigoye-dexter-55256/55256_80_1_0.json` — 13,552 B
- `bannon-fill-gaps/clips/standing-shooting-star-kamigoye-dexter-55256/Standing_Shooting_Star_Press_Kamigoye.move` — 464 B
- `bannon-fill-gaps/clips/stinger-splash-butterfly-suplex-dexter-55257/55257_0_0_0.json` — 74,512 B
- `bannon-fill-gaps/clips/stinger-splash-butterfly-suplex-dexter-55257/55257_1_0_0.json` — 135,387 B
- `bannon-fill-gaps/clips/stinger-splash-butterfly-suplex-dexter-55257/55257_1_1_0.json` — 116,504 B
- `bannon-fill-gaps/clips/stinger-splash-butterfly-suplex-dexter-55257/55257_25_0_0.json` — 36,880 B
- `bannon-fill-gaps/clips/stinger-splash-butterfly-suplex-dexter-55257/55257_25_1_0.json` — 65,799 B
- `bannon-fill-gaps/clips/stinger-splash-butterfly-suplex-dexter-55257/Stinger_Splash_+_Butterfly_Suplex.move` — 464 B
- `bannon-fill-gaps/decode-gaps.md` — 37,671 B
- `bannon-fill-gaps/intergender-blood-story.md` — 17,458 B
- `bannon-fill-gaps/intergender-blood-story/CHECKPOINT.md` — 5,174 B
- `bannon-fill-gaps/intergender-blood-story/harness.js` — 10,234 B
- `bannon-fill-gaps/precracked-removed.md` — 50,431 B
- `bannon-models-perfected/joint_mapping.json` — 20,491 B
- `bannon-models-perfected/rest_fixture_finn.json` — 2,657 B
- `bannon-models-perfected/rig-audit.md` — 25,472 B
- `bannon-models-perfected/test-twist-driver.mjs` — 4,619 B
- `bannon-models-perfected/twist-driver.mjs` — 6,638 B
- `bannon-models-perfected/wiring/WIRING_LOG.md` — 13,408 B
- `bannon-models-perfected/wiring/clip-resolver.mjs` — 26,341 B
- `bannon-models-perfected/wiring/harness.html` — 5,615 B
- `bannon-models-perfected/wiring/move-execution-seam.mjs` — 18,515 B
- `bannon-models-perfected/wiring/resolver-data.json` — 35,776 B
- `bannon-models-perfected/wiring/resolver-data.mjs` — 35,947 B
- `bannon-models-perfected/wiring/test-headless.mjs` — 21,410 B

## B7 — Modded move packs — top-level text only — 16 files, 624,839 B (0.60 MiB)

- 16 files: MOVESET_CREATOR_MOVES.json, adef-clip-map.json, 4 verification-report*.json, DECODE_REPORT.md, RIGS_AND_MOVESET.md, build/render scripts, demo.html + demo.html.new.
- CAUTION: BANNON_MOVESET_CREATOR.html, MOVESET_CREATOR_MOVES.json and demo.html here DIFFER from the B1 pack copies (newer/different versions). Parent must decide overwrite vs keep-pack-version; do not push blindly over B1.
- Decoded clips, extracted .clip sources, banks, landing/, renders/, vendor/, fk/, tools/ are NOT in this batch (see C-batches and §Cannot-push).

- `bannon-modded-move-packs/BANNON_MOVESET_CREATOR.html` — 134,474 B
- `bannon-modded-move-packs/DECODE_REPORT.md` — 37,109 B
- `bannon-modded-move-packs/MOVESET_CREATOR_MOVES.json` — 118,124 B
- `bannon-modded-move-packs/RIGS_AND_MOVESET.md` — 11,831 B
- `bannon-modded-move-packs/adef-clip-map.json` — 35,222 B
- `bannon-modded-move-packs/build_moveset_creator_moves.py` — 15,747 B
- `bannon-modded-move-packs/demo.html` — 36,587 B
- `bannon-modded-move-packs/demo.html.new` — 23,210 B
- `bannon-modded-move-packs/render-coup-de-grace.html` — 14,272 B
- `bannon-modded-move-packs/render-smoke.html` — 1,464 B
- `bannon-modded-move-packs/render_shots.py` — 1,763 B
- `bannon-modded-move-packs/shot.py` — 1,534 B
- `bannon-modded-move-packs/verification-report-landed.json` — 52,273 B
- `bannon-modded-move-packs/verification-report-lane1-landed.json` — 37,351 B
- `bannon-modded-move-packs/verification-report-lane1.json` — 58,287 B
- `bannon-modded-move-packs/verification-report.json` — 45,591 B

## B8 — Rings / actual arenas / stages / models-fighting / real-replacements — text only — 48 files, 890,832 B (0.85 MiB)

- Curated text only: rings-6-8 top-level docs + build_rings.py + wiring/ (BANNON_RING_NSIDED.html, WIRING_PLAN.md, arena JSONs, patches) + actual-arenas HTML/JSON/scripts + stages-textured records/scripts/texmap + models-fighting clips.json/skeleton_ref_26.json/demo + real-replacements work/*.py.
- EXCLUDED: all GLBs, renders, .venv, vendor/, work/ binaries, source/, tim/, phm/ — see §Cannot-push.

- `bannon-actual-arenas/BANNON_RING_2K.html` — 45,487 B
- `bannon-actual-arenas/INVENTORY.md` — 8,378 B
- `bannon-actual-arenas/arenaprofiles-2k26.json` — 94,566 B
- `bannon-actual-arenas/cdn_test.html` — 210 B
- `bannon-actual-arenas/dl.sh` — 1,053 B
- `bannon-actual-arenas/download.py` — 1,513 B
- `bannon-actual-arenas/faceclub-arena.json` — 334 B
- `bannon-actual-arenas/remote-urls.json` — 7,530 B
- `bannon-actual-arenas/render.html` — 10,201 B
- `bannon-actual-arenas/shoot.py` — 1,612 B
- `bannon-actual-arenas/shoot_cdp.mjs` — 3,177 B
- `bannon-actual-arenas/upload.py` — 812 B
- `bannon-models-fighting/DEMO.md` — 12,262 B
- `bannon-models-fighting/clips.json` — 49,197 B
- `bannon-models-fighting/demo.html` — 26,434 B
- `bannon-models-fighting/shoot.py` — 4,073 B
- `bannon-models-fighting/skeleton_ref_26.json` — 42,066 B
- `bannon-real-2k26-replacements/work/build_bannon_kit.py` — 4,028 B
- `bannon-real-2k26-replacements/work/shoot_replacements.py` — 1,959 B
- `bannon-rings-6-8/ADAPTED.md` — 23,640 B
- `bannon-rings-6-8/INVENTORY.md` — 7,912 B
- `bannon-rings-6-8/REAL_SOURCES.md` — 24,457 B
- `bannon-rings-6-8/TEXTURED_FACECLUB.md` — 6,402 B
- `bannon-rings-6-8/TNA_EXTRACTION.md` — 12,765 B
- `bannon-rings-6-8/TNA_PHM_DECODED.md` — 17,515 B
- `bannon-rings-6-8/artifact-handoff-actual-arenas.md` — 5,409 B
- `bannon-rings-6-8/build_rings.py` — 14,899 B
- `bannon-rings-6-8/ringkit_permesh_dump.txt` — 184,670 B
- `bannon-rings-6-8/shoot.py` — 1,493 B
- `bannon-rings-6-8/shoot_lit.py` — 2,141 B
- `bannon-rings-6-8/wiring/BANNON_RING_NSIDED.html` — 36,086 B
- `bannon-rings-6-8/wiring/WIRING_PLAN.md` — 36,572 B
- `bannon-rings-6-8/wiring/arenas/lucha_six_sided.json` — 16,725 B
- `bannon-rings-6-8/wiring/arenas/octagon_roped.json` — 9,947 B
- `bannon-rings-6-8/wiring/patches/arena-customizer.patch` — 9,137 B
- `bannon-rings-6-8/wiring/patches/arena_parts_2k.patch` — 2,381 B
- `bannon-rings-6-8/wiring/patches/arena_spec_bridge.patch` — 2,795 B
- `bannon-rings-6-8/wiring/patches/build_sixsided_ring-steps.patch` — 965 B
- `bannon-rings-6-8/wiring/patches/deploy.patch` — 3,481 B
- `bannon-rings-6-8/wiring/patches/octagon-json.patch` — 585 B
- `bannon-rings-6-8/wiring/patches/unreal-builder.patch` — 7,348 B
- `bannon-stages-textured/embed-record.md` — 11,291 B
- `bannon-stages-textured/embed-rings.py` — 10,008 B
- `bannon-stages-textured/embed_texmap_2k19.py` — 6,927 B
- `bannon-stages-textured/shoot-2k19.py` — 2,033 B
- `bannon-stages-textured/shoot-textured.py` — 2,075 B
- `bannon-stages-textured/texmap-full.json` — 62,060 B
- `bannon-stages-textured/texture-catalogue.md` — 54,221 B

## B9 — Branding metadata (JSON only) — 164 files, 128,827 B (0.12 MiB)

- 163 branding JSONs (102,834 B) + INDEX.md — per-brand/per-show metadata. The 189 branding PNGs (~322 MB) are BINARY and NOT in this batch.

- `bannon-branding/INDEX.md` — 25,993 B
- `bannon-branding/awe/media-generation-01-logo-primary-1795372195.json` — 630 B
- `bannon-branding/awe/media-generation-02-wordmark-lockup-1795372190.json` — 631 B
- `bannon-branding/awe/media-generation-02-wordmark-lockup-1795386054.json` — 631 B
- `bannon-branding/awe/media-generation-03-mat-centre-1795372190.json` — 630 B
- `bannon-branding/awe/media-generation-04-apron-front-1795372199.json` — 630 B
- `bannon-branding/bannon/media-generation-01-logo-primary-1795372197.json` — 631 B
- `bannon-branding/bannon/media-generation-02-wordmark-lockup-1795372188.json` — 631 B
- `bannon-branding/bannon/media-generation-02-wordmark-lockup-1795386054.json` — 631 B
- `bannon-branding/bannon/media-generation-03-mat-centre-1795372192.json` — 631 B
- `bannon-branding/bannon/media-generation-04-apron-front-1795372189.json` — 631 B
- `bannon-branding/bannon/media-generation-05-apron-side-1795372222.json` — 631 B
- `bannon-branding/bannon/media-generation-06-apron-back-1795372213.json` — 631 B
- `bannon-branding/bannon/media-generation-07-turnbuckle-pads-1795372224.json` — 631 B
- `bannon-branding/bannon/media-generation-08-announce-table-front-1795372226.json` — 631 B
- `bannon-branding/buc/media-generation-01-logo-primary-1795372192.json` — 631 B
- `bannon-branding/buc/media-generation-02-wordmark-lockup-1795372189.json` — 631 B
- `bannon-branding/buc/media-generation-03-mat-centre-1795372186.json` — 631 B
- `bannon-branding/buc/media-generation-03-mat-centre-1795383577.json` — 631 B
- `bannon-branding/buc/media-generation-04-apron-front-1795372192.json` — 631 B
- `bannon-branding/buc/media-generation-05-apron-side-1795372218.json` — 631 B
- `bannon-branding/buc/media-generation-06-apron-back-1795372218.json` — 631 B
- `bannon-branding/buc/media-generation-07-turnbuckle-pads-1795372217.json` — 631 B
- `bannon-branding/buc/media-generation-08-announce-table-front-1795372210.json` — 631 B
- `bannon-branding/buc/media-generation-media-generation-02-wordmark-lockup-0-1795383789.json` — 631 B
- `bannon-branding/hollywood/media-generation-01-logo-primary-1795372189.json` — 631 B
- `bannon-branding/hollywood/media-generation-02-wordmark-lockup-1795372187.json` — 631 B
- `bannon-branding/hollywood/media-generation-02-wordmark-lockup-1795386059.json` — 631 B
- `bannon-branding/hollywood/media-generation-03-mat-centre-1795372197.json` — 632 B
- `bannon-branding/hollywood/media-generation-04-apron-front-1795372191.json` — 631 B
- `bannon-branding/irondojo/media-generation-01-logo-primary-1795372189.json` — 630 B
- `bannon-branding/irondojo/media-generation-02-wordmark-lockup-1795372198.json` — 631 B
- `bannon-branding/irondojo/media-generation-02-wordmark-lockup-1795386060.json` — 631 B
- `bannon-branding/irondojo/media-generation-03-mat-centre-1795372198.json` — 631 B
- `bannon-branding/irondojo/media-generation-04-apron-front-1795372190.json` — 631 B
- `bannon-branding/jpcw/media-generation-01-logo-primary-1795372186.json` — 631 B
- `bannon-branding/jpcw/media-generation-02-wordmark-lockup-1795372192.json` — 631 B
- `bannon-branding/jpcw/media-generation-03-mat-centre-1795372190.json` — 631 B
- `bannon-branding/jpcw/media-generation-04-apron-front-1795372190.json` — 631 B
- `bannon-branding/jpcw/media-generation-05-apron-side-1795372209.json` — 631 B
- `bannon-branding/jpcw/media-generation-06-apron-back-1795372215.json` — 631 B
- `bannon-branding/jpcw/media-generation-07-turnbuckle-pads-1795372215.json` — 630 B
- `bannon-branding/jpcw/media-generation-08-announce-table-front-1795372209.json` — 631 B
- `bannon-branding/legacy/media-generation-01-logo-primary-1795372194.json` — 631 B
- `bannon-branding/legacy/media-generation-02-wordmark-lockup-1795372193.json` — 630 B
- `bannon-branding/legacy/media-generation-03-mat-centre-1795372188.json` — 630 B
- `bannon-branding/legacy/media-generation-04-apron-front-1795372186.json` — 631 B
- `bannon-branding/legacy/media-generation-05-apron-side-1795372212.json` — 631 B
- `bannon-branding/legacy/media-generation-06-apron-back-1795372218.json` — 631 B
- `bannon-branding/legacy/media-generation-07-turnbuckle-pads-1795372217.json` — 631 B
- `bannon-branding/legacy/media-generation-08-announce-table-front-1795372211.json` — 630 B
- `bannon-branding/lucha/media-generation-01-logo-primary-1795372189.json` — 631 B
- `bannon-branding/lucha/media-generation-02-wordmark-lockup-1795372200.json` — 631 B
- `bannon-branding/lucha/media-generation-03-mat-centre-1795372199.json` — 631 B
- `bannon-branding/lucha/media-generation-04-apron-front-1795372198.json` — 630 B
- `bannon-branding/maple/media-generation-01-logo-primary-1795372191.json` — 631 B
- `bannon-branding/maple/media-generation-02-wordmark-lockup-1795372190.json` — 630 B
- `bannon-branding/maple/media-generation-03-mat-centre-1795372198.json` — 631 B
- `bannon-branding/maple/media-generation-03-mat-centre-1795383571.json` — 631 B
- `bannon-branding/maple/media-generation-04-apron-front-1795372197.json` — 631 B
- `bannon-branding/netfed/media-generation-01-logo-primary-1795372192.json` — 631 B
- `bannon-branding/netfed/media-generation-02-wordmark-lockup-1795372198.json` — 631 B
- `bannon-branding/netfed/media-generation-02-wordmark-lockup-1795385590.json` — 630 B
- `bannon-branding/netfed/media-generation-03-mat-centre-1795372197.json` — 631 B
- `bannon-branding/netfed/media-generation-04-apron-front-1795372194.json` — 631 B
- `bannon-branding/netfed/media-generation-04-apron-front-1795385587.json` — 630 B
- `bannon-branding/netfed/media-generation-05-apron-side-1795372212.json` — 631 B
- `bannon-branding/netfed/media-generation-05-apron-side-1795385632.json` — 631 B
- `bannon-branding/netfed/media-generation-06-apron-back-1795372219.json` — 631 B
- `bannon-branding/netfed/media-generation-06-apron-back-1795385632.json` — 631 B
- `bannon-branding/netfed/media-generation-07-turnbuckle-pads-1795372225.json` — 632 B
- `bannon-branding/netfed/media-generation-07-turnbuckle-pads-1795385654.json` — 631 B
- `bannon-branding/netfed/media-generation-08-announce-table-front-1795372211.json` — 631 B
- `bannon-branding/netfed/media-generation-08-announce-table-front-1795385668.json` — 631 B
- `bannon-branding/netfed/media-generation-09-announce-table-side-1795385308.json` — 631 B
- `bannon-branding/netfed/media-generation-10-floor-1795385203.json` — 631 B
- `bannon-branding/netfed/media-generation-11-titantron-1795385196.json` — 631 B
- `bannon-branding/netfed/media-generation-12-led-apron-1795385310.json` — 629 B
- `bannon-branding/netfed/media-generation-13-stage-ramp-1795385272.json` — 631 B
- `bannon-branding/netfed/media-generation-14-barricade-1795385236.json` — 631 B
- `bannon-branding/netfed/media-generation-15-banner-arena-1795385339.json` — 631 B
- `bannon-branding/netfed/media-generation-16-banner-light-rig-1795385407.json` — 631 B
- `bannon-branding/netfed/media-generation-17-poster-promo-1-1795385449.json` — 631 B
- `bannon-branding/netfed/media-generation-18-poster-promo-2-1795385488.json` — 630 B
- `bannon-branding/netfed/media-generation-19-crowd-sign-1-1795385444.json` — 631 B
- `bannon-branding/netfed/media-generation-20-crowd-sign-2-1795385525.json` — 631 B
- `bannon-branding/netfed/media-generation-media-generation-03-mat-centre-0-1795383796.json` — 631 B
- `bannon-branding/nwc/media-generation-01-logo-primary-1795372189.json` — 631 B
- `bannon-branding/nwc/media-generation-02-wordmark-lockup-1795372195.json` — 631 B
- `bannon-branding/nwc/media-generation-03-mat-centre-1795372198.json` — 631 B
- `bannon-branding/nwc/media-generation-04-apron-front-1795372203.json` — 631 B
- `bannon-branding/octagon/media-generation-01-logo-primary-1795372192.json` — 632 B
- `bannon-branding/octagon/media-generation-02-wordmark-lockup-1795372190.json` — 631 B
- `bannon-branding/octagon/media-generation-03-mat-centre-1795372191.json` — 630 B
- `bannon-branding/octagon/media-generation-04-apron-front-1795372191.json` — 630 B
- `bannon-branding/octagon/media-generation-05-apron-side-1795372209.json` — 630 B
- `bannon-branding/octagon/media-generation-06-apron-back-1795372208.json` — 632 B
- `bannon-branding/octagon/media-generation-07-turnbuckle-pads-1795372208.json` — 631 B
- `bannon-branding/octagon/media-generation-08-announce-table-front-1795372216.json` — 631 B
- `bannon-branding/proving/media-generation-01-logo-primary-1795372196.json` — 631 B
- `bannon-branding/proving/media-generation-02-wordmark-lockup-1795372196.json` — 631 B
- `bannon-branding/proving/media-generation-02-wordmark-lockup-1795385591.json` — 631 B
- `bannon-branding/proving/media-generation-03-mat-centre-1795372189.json` — 631 B
- `bannon-branding/proving/media-generation-04-apron-front-1795372189.json` — 631 B
- `bannon-branding/proving/media-generation-04-apron-front-1795385593.json` — 631 B
- `bannon-branding/proving/media-generation-05-apron-side-1795372212.json` — 631 B
- `bannon-branding/proving/media-generation-05-apron-side-1795385623.json` — 631 B
- `bannon-branding/proving/media-generation-06-apron-back-1795372212.json` — 631 B
- `bannon-branding/proving/media-generation-06-apron-back-1795385617.json` — 631 B
- `bannon-branding/proving/media-generation-07-turnbuckle-pads-1795372221.json` — 630 B
- `bannon-branding/proving/media-generation-07-turnbuckle-pads-1795385662.json` — 631 B
- `bannon-branding/proving/media-generation-08-announce-table-front-1795372214.json` — 631 B
- `bannon-branding/proving/media-generation-08-announce-table-front-1795385655.json` — 631 B
- `bannon-branding/proving/media-generation-09-announce-table-side-1795385338.json` — 631 B
- `bannon-branding/proving/media-generation-10-floor-1795385237.json` — 631 B
- `bannon-branding/proving/media-generation-11-titantron-1795385196.json` — 630 B
- `bannon-branding/proving/media-generation-12-led-apron-1795385317.json` — 630 B
- `bannon-branding/proving/media-generation-13-stage-ramp-1795385273.json` — 631 B
- `bannon-branding/proving/media-generation-14-barricade-1795385236.json` — 631 B
- `bannon-branding/proving/media-generation-15-banner-arena-1795385347.json` — 631 B
- `bannon-branding/proving/media-generation-16-banner-light-rig-1795385408.json` — 631 B
- `bannon-branding/proving/media-generation-17-poster-promo-1-1795385441.json` — 631 B
- `bannon-branding/proving/media-generation-18-poster-promo-2-1795385493.json` — 631 B
- `bannon-branding/proving/media-generation-19-crowd-sign-1-1795385483.json` — 631 B
- `bannon-branding/proving/media-generation-20-crowd-sign-2-1795385529.json` — 631 B
- `bannon-branding/rising/media-generation-01-logo-primary-1795372188.json` — 630 B
- `bannon-branding/rising/media-generation-01-logo-primary-1795383566.json` — 631 B
- `bannon-branding/rising/media-generation-02-wordmark-lockup-1795372190.json` — 631 B
- `bannon-branding/rising/media-generation-03-mat-centre-1795372197.json` — 632 B
- `bannon-branding/rising/media-generation-04-apron-front-1795372190.json` — 630 B
- `bannon-branding/rising/media-generation-05-apron-side-1795372213.json` — 631 B
- `bannon-branding/rising/media-generation-06-apron-back-1795372218.json` — 631 B
- `bannon-branding/rising/media-generation-07-turnbuckle-pads-1795372213.json` — 631 B
- `bannon-branding/rising/media-generation-08-announce-table-front-1795372217.json` — 631 B
- `bannon-branding/sandlot/media-generation-01-logo-primary-1795372188.json` — 631 B
- `bannon-branding/sandlot/media-generation-02-wordmark-lockup-1795372187.json` — 631 B
- `bannon-branding/sandlot/media-generation-02-wordmark-lockup-1795385691.json` — 631 B
- `bannon-branding/sandlot/media-generation-03-mat-centre-1795372195.json` — 631 B
- `bannon-branding/sandlot/media-generation-04-apron-front-1795372187.json` — 631 B
- `bannon-branding/sandlot/media-generation-04-apron-front-1795385691.json` — 631 B
- `bannon-branding/sandlot/media-generation-05-apron-side-1795385373.json` — 631 B
- `bannon-branding/sandlot/media-generation-06-apron-back-1795385372.json` — 631 B
- `bannon-branding/sandlot/media-generation-07-turnbuckle-pads-1795385372.json` — 631 B
- `bannon-branding/sandlot/media-generation-08-announce-table-front-1795385374.json` — 631 B
- `bannon-branding/sandlot/media-generation-09-announce-table-side-1795385340.json` — 631 B
- `bannon-branding/sandlot/media-generation-10-floor-1795385285.json` — 631 B
- `bannon-branding/sandlot/media-generation-11-titantron-1795385196.json` — 631 B
- `bannon-branding/sandlot/media-generation-12-led-apron-1795385316.json` — 631 B
- `bannon-branding/sandlot/media-generation-13-stage-ramp-1795385280.json` — 631 B
- `bannon-branding/sandlot/media-generation-14-barricade-1795385230.json` — 631 B
- `bannon-branding/sandlot/media-generation-15-banner-arena-1795385417.json` — 631 B
- `bannon-branding/sandlot/media-generation-16-banner-light-rig-1795385408.json` — 631 B
- `bannon-branding/sandlot/media-generation-17-poster-promo-1-1795385441.json` — 631 B
- `bannon-branding/sandlot/media-generation-18-poster-promo-2-1795385477.json` — 631 B
- `bannon-branding/sandlot/media-generation-19-crowd-sign-1-1795385524.json` — 631 B
- `bannon-branding/sandlot/media-generation-20-crowd-sign-2-1795385525.json` — 631 B
- `bannon-branding/sandlot/media-generation-media-generation-03-mat-centre-0-1795383795.json` — 631 B
- `bannon-branding/shinobi/media-generation-01-logo-primary-1795372197.json` — 631 B
- `bannon-branding/shinobi/media-generation-02-wordmark-lockup-1795372195.json` — 631 B
- `bannon-branding/shinobi/media-generation-03-mat-centre-1795372201.json` — 630 B
- `bannon-branding/shinobi/media-generation-04-apron-front-1795372198.json` — 631 B
- `bannon-branding/shinobi/media-generation-media-generation-03-mat-centre-0-1795383789.json` — 631 B
- `bannon-branding/stickup/media-generation-05-apron-side-1795372208.json` — 631 B
- `bannon-branding/stickup/media-generation-05-apron-side-1795383563.json` — 631 B

## B10 — All-clips-100 — text only — 24 files, 1,215,683 B (1.16 MiB)

- 24 text files (1,215,683 B): 15 JSONs + 3 md + 2 py + 2 html + 2 js. The 22 PNGs in the same dir are NOT in this batch.

- `bannon-all-clips-100/BANNON_MOVE_EXECUTION_SEAM.html` — 40,096 B
- `bannon-all-clips-100/inventory.md` — 33,547 B
- `bannon-all-clips-100/mod-verify-land.md` — 11,976 B
- `bannon-all-clips-100/other-banks.md` — 26,382 B
- `bannon-all-clips-100/render-proof.html` — 12,145 B
- `bannon-all-clips-100/render-shots.py` — 2,558 B
- `bannon-all-clips-100/vendor/GLTFLoader.js` — 96,550 B
- `bannon-all-clips-100/vendor/three.min.js` — 603,445 B
- `bannon-all-clips-100/vpw2-clips/VPW2_2C25.json` — 25,857 B
- `bannon-all-clips-100/vpw2-clips/VPW2_2C26_RECV.json` — 28,986 B
- `bannon-all-clips-100/vpw2-clips/VPW2_2FDE.json` — 9,321 B
- `bannon-all-clips-100/vpw2-clips/VPW2_2FE3.json` — 8,704 B
- `bannon-all-clips-100/vpw2-clips/VPW2_2FED.json` — 9,972 B
- `bannon-all-clips-100/vpw2-clips/VPW2_30D9.json` — 29,611 B
- `bannon-all-clips-100/vpw2-clips/VPW2_30DA.json` — 22,631 B
- `bannon-all-clips-100/vpw2-clips/VPW2_30DB.json` — 23,166 B
- `bannon-all-clips-100/vpw2-clips/VPW2_30DC.json` — 14,383 B
- `bannon-all-clips-100/vpw2-clips/VPW2_30DD.json` — 23,934 B
- `bannon-all-clips-100/vpw2-clips/VPW2_30DE.json` — 15,642 B
- `bannon-all-clips-100/vpw2-clips/VPW2_30DF.json` — 74,137 B
- `bannon-all-clips-100/vpw2-clips/VPW2_30E0.json` — 23,835 B
- `bannon-all-clips-100/vpw2-clips/VPW2_30E1.json` — 13,764 B
- `bannon-all-clips-100/vpw2-clips/VPW2_30E2.json` — 14,395 B
- `bannon-all-clips-100/vpw2_to_bannon.py` — 50,646 B

## C1–C10 — Decoded mod clips, canonical reduced set (135 files, 146,488,116 B)

- Canonical set = `bannon-modded-move-packs/decoded/*.json` (135 clip JSONs) + `decoded/clips-manifest.json` (70,662 B, include in C10 — it has room at 5,073,320 B; C1–C9 are packed to the 15 MiB cap). Manifest-verified: 137 rows, 135 unique files, total_bytes 146,488,116 matches the on-disk sum exactly; all 137 entry byte counts match. 2 clip hashes are shared by Powerbomb H-Bomb 1/2 (motion 55251/55252) — one file serves both rows.
- Packing: greedy largest-first into a 15 MiB cap (15,728,640 B). 10 batches. Suggested repo path: `assets/moves/2k26/clips-animit/` + manifest refresh, branch `muse/all-animations-mod-moves` (per pack INDEX.md).
- Do NOT push `decoded/raw/` instead: same 135 clip names but UNREDUCED (222,865,594 B, 136 files incl. its own manifest.json) — 14 greedy 16 MiB batches, and it is the pre-reduction source, not the landed form. `decoded/raw-staged/` (25 files, 31,877,974 B) is a subset of raw — also do not push.
- Per-move grouping was NOT used: clips are keyed by hash, not move name; the manifest maps hash → move/pack. Greedy packing is by file size only.

### C1 — 7 files, 15,728,571 B (15.00 MiB)

Target dir: `assets/moves/2k26/clips-animit/`

- `bannon-modded-move-packs/decoded/C0264633617DA50A.json` — 2,959,781 B
- `bannon-modded-move-packs/decoded/0AFC3A2A6E481319.json` — 2,952,067 B
- `bannon-modded-move-packs/decoded/7F991E71137A1CDB.json` — 2,432,776 B
- `bannon-modded-move-packs/decoded/CA07DA594AD891E8.json` — 2,418,284 B
- `bannon-modded-move-packs/decoded/022ED358E2BAB268.json` — 2,105,370 B
- `bannon-modded-move-packs/decoded/B7C01770AB5C3D5B.json` — 2,096,701 B
- `bannon-modded-move-packs/decoded/D58ADE125E47A5D2.json` — 763,592 B

### C2 — 9 files, 15,726,740 B (15.00 MiB)

Target dir: `assets/moves/2k26/clips-animit/`

- `bannon-modded-move-packs/decoded/0AFC392A6E481166.json` — 1,922,543 B
- `bannon-modded-move-packs/decoded/9968B9990212A551.json` — 1,922,529 B
- `bannon-modded-move-packs/decoded/D30C02056FB52B87.json` — 1,922,524 B
- `bannon-modded-move-packs/decoded/63002196CDB25C6C.json` — 1,922,520 B
- `bannon-modded-move-packs/decoded/9F6EBCB6FF7083B3.json` — 1,922,519 B
- `bannon-modded-move-packs/decoded/C0264733617DA6BD.json` — 1,910,007 B
- `bannon-modded-move-packs/decoded/E43ECB900EDD465A.json` — 1,909,991 B
- `bannon-modded-move-packs/decoded/DDC7C41FACB2DA74.json` — 1,909,986 B
- `bannon-modded-move-packs/decoded/A343801FA9893433.json` — 384,121 B

### C3 — 9 files, 15,727,619 B (15.00 MiB)

Target dir: `assets/moves/2k26/clips-animit/`

- `bannon-modded-move-packs/decoded/445B3F7BF4CA077F.json` — 1,909,982 B
- `bannon-modded-move-packs/decoded/69C29ECF64B57B80.json` — 1,909,981 B
- `bannon-modded-move-packs/decoded/207A71EED222BA46.json` — 1,907,985 B
- `bannon-modded-move-packs/decoded/801325E67B90CEF5.json` — 1,903,489 B
- `bannon-modded-move-packs/decoded/3DCEEDA81DF4F440.json` — 1,821,692 B
- `bannon-modded-move-packs/decoded/0822D1C08339EF73.json` — 1,816,924 B
- `bannon-modded-move-packs/decoded/C239B878CC95726E.json` — 1,803,856 B
- `bannon-modded-move-packs/decoded/D58758125E448C49.json` — 1,729,700 B
- `bannon-modded-move-packs/decoded/679B08EB2BAD55E5.json` — 924,010 B

### C4 — 11 files, 15,713,291 B (14.99 MiB)

Target dir: `assets/moves/2k26/clips-animit/`

- `bannon-modded-move-packs/decoded/65982F6AA567A83F.json` — 1,635,737 B
- `bannon-modded-move-packs/decoded/99FE4B523F0DEA6C.json` — 1,633,688 B
- `bannon-modded-move-packs/decoded/26706CA997A9D488.json` — 1,631,857 B
- `bannon-modded-move-packs/decoded/86AD64B016B7A4BB.json` — 1,624,067 B
- `bannon-modded-move-packs/decoded/207A72EED222BBF9.json` — 1,594,281 B
- `bannon-modded-move-packs/decoded/801324E67B90CD42.json` — 1,589,067 B
- `bannon-modded-move-packs/decoded/F6AD6707E6152A23.json` — 1,478,077 B
- `bannon-modded-move-packs/decoded/9BC5551FA59FB860.json` — 1,475,589 B
- `bannon-modded-move-packs/decoded/42653E7396752E9F.json` — 1,440,629 B
- `bannon-modded-move-packs/decoded/1145318C3C435AC2.json` — 1,439,463 B
- `bannon-modded-move-packs/decoded/928AE30651443DA6.json` — 170,836 B

### C5 — 12 files, 15,720,220 B (14.99 MiB)

Target dir: `assets/moves/2k26/clips-animit/`

- `bannon-modded-move-packs/decoded/0216C958E2A60F89.json` — 1,434,612 B
- `bannon-modded-move-packs/decoded/5C87C5834969F791.json` — 1,434,595 B
- `bannon-modded-move-packs/decoded/23C05A58BD8CD64C.json` — 1,433,975 B
- `bannon-modded-move-packs/decoded/B7D7A170AB7006BA.json` — 1,426,483 B
- `bannon-modded-move-packs/decoded/420C6D574BB0479A.json` — 1,319,172 B
- `bannon-modded-move-packs/decoded/A3290216A15CBF7D.json` — 1,298,274 B
- `bannon-modded-move-packs/decoded/E19FE150CC7A0B29.json` — 1,296,607 B
- `bannon-modded-move-packs/decoded/EDFEF40DAE272A26.json` — 1,294,533 B
- `bannon-modded-move-packs/decoded/928AE40651443F59.json` — 1,292,926 B
- `bannon-modded-move-packs/decoded/6F1B1094FE015DC7.json` — 1,257,173 B
- `bannon-modded-move-packs/decoded/B91D4C7D3503DA74.json` — 1,252,023 B
- `bannon-modded-move-packs/decoded/928AE20651443BF3.json` — 979,847 B

### C6 — 14 files, 15,690,809 B (14.96 MiB)

Target dir: `assets/moves/2k26/clips-animit/`

- `bannon-modded-move-packs/decoded/D58757125E448A96.json` — 1,216,189 B
- `bannon-modded-move-packs/decoded/3F4D42E950B75DE4.json` — 1,216,131 B
- `bannon-modded-move-packs/decoded/E0E6FC6D94613BC7.json` — 1,202,118 B
- `bannon-modded-move-packs/decoded/E43ECC900EDD480D.json` — 1,192,967 B
- `bannon-modded-move-packs/decoded/7B39D412A62D5036.json` — 1,192,963 B
- `bannon-modded-move-packs/decoded/8F917FCF653C48A9.json` — 1,192,963 B
- `bannon-modded-move-packs/decoded/9968B8990212A39E.json` — 1,192,066 B
- `bannon-modded-move-packs/decoded/DBA662192563900D.json` — 1,192,063 B
- `bannon-modded-move-packs/decoded/EF29B1C70EA98072.json` — 1,192,062 B
- `bannon-modded-move-packs/decoded/2AE93855CB63B874.json` — 1,191,583 B
- `bannon-modded-move-packs/decoded/2658E2A997960B29.json` — 1,190,514 B
- `bannon-modded-move-packs/decoded/86C56EB016CC479A.json` — 1,188,242 B
- `bannon-modded-move-packs/decoded/31C10E740AA6C26A.json` — 1,162,080 B
- `bannon-modded-move-packs/decoded/47B4F10F4479D2FD.json` — 168,868 B

### C7 — 15 files, 15,727,630 B (15.00 MiB)

Target dir: `assets/moves/2k26/clips-animit/`

- `bannon-modded-move-packs/decoded/FD748744BEE60F29.json` — 1,154,807 B
- `bannon-modded-move-packs/decoded/7C97026B17713079.json` — 1,153,729 B
- `bannon-modded-move-packs/decoded/3E7DF81B2DB51D2D.json` — 1,149,842 B
- `bannon-modded-move-packs/decoded/5DE1134B3E1C4B9A.json` — 1,144,374 B
- `bannon-modded-move-packs/decoded/8F9484CF653E86FF.json` — 1,127,351 B
- `bannon-modded-move-packs/decoded/69BF39CF64B29A0A.json` — 1,127,345 B
- `bannon-modded-move-packs/decoded/EF26ACC70EA7421C.json` — 1,125,410 B
- `bannon-modded-move-packs/decoded/9F7241B6FF739B89.json` — 1,125,404 B
- `bannon-modded-move-packs/decoded/C0264433617DA1A4.json` — 1,121,490 B
- `bannon-modded-move-packs/decoded/A3290116A15CBDCA.json` — 1,063,213 B
- `bannon-modded-move-packs/decoded/EDFEF50DAE272BD9.json` — 1,058,557 B
- `bannon-modded-move-packs/decoded/5BE56FE7959A7FE2.json` — 1,038,644 B
- `bannon-modded-move-packs/decoded/FBE583E116C07231.json` — 1,025,419 B
- `bannon-modded-move-packs/decoded/8747AFF0872088DF.json` — 1,014,529 B
- `bannon-modded-move-packs/decoded/0822D0C08339EDC0.json` — 297,516 B

### C8 — 17 files, 15,701,756 B (14.97 MiB)

Target dir: `assets/moves/2k26/clips-animit/`

- `bannon-modded-move-packs/decoded/7C97016B17712EC6.json` — 1,010,358 B
- `bannon-modded-move-packs/decoded/D0E4B9E792E0E40C.json` — 1,009,369 B
- `bannon-modded-move-packs/decoded/5DE1144B3E1C4D4D.json` — 1,008,264 B
- `bannon-modded-move-packs/decoded/FD748644BEE60D76.json` — 1,004,530 B
- `bannon-modded-move-packs/decoded/47B4EE0F4479CDE4.json` — 976,258 B
- `bannon-modded-move-packs/decoded/CB6C1FD654F56E4E.json` — 962,704 B
- `bannon-modded-move-packs/decoded/1727E7BE8D6ED90D.json` — 962,069 B
- `bannon-modded-move-packs/decoded/ED974C07E0D0FCB8.json` — 959,872 B
- `bannon-modded-move-packs/decoded/44702D8ACFA6B6F9.json` — 938,456 B
- `bannon-modded-move-packs/decoded/ABFA8D6761EF8976.json` — 892,319 B
- `bannon-modded-move-packs/decoded/0B92C15F0B5CC4A5.json` — 888,858 B
- `bannon-modded-move-packs/decoded/173F51BE8D826C0C.json` — 878,509 B
- `bannon-modded-move-packs/decoded/4265397396752620.json` — 877,473 B
- `bannon-modded-move-packs/decoded/CB5415D654E0CB6F.json` — 874,182 B
- `bannon-modded-move-packs/decoded/23C05758BD8CD133.json` — 872,568 B
- `bannon-modded-move-packs/decoded/79BD99012C630B20.json` — 855,950 B
- `bannon-modded-move-packs/decoded/15EF94BF9A7B20B9.json` — 730,017 B

### C9 — 25 files, 15,678,160 B (14.95 MiB)

Target dir: `assets/moves/2k26/clips-animit/`

- `bannon-modded-move-packs/decoded/5AAC36E6531EBDD3.json` — 827,859 B
- `bannon-modded-move-packs/decoded/15EF93BF9A7B1F06.json` — 815,646 B
- `bannon-modded-move-packs/decoded/3500F7DA73BF6FB9.json` — 814,758 B
- `bannon-modded-move-packs/decoded/678A0AEB2B9EE618.json` — 796,952 B
- `bannon-modded-move-packs/decoded/07F862F38237047B.json` — 794,171 B
- `bannon-modded-move-packs/decoded/3500F6DA73BF6E06.json` — 729,858 B
- `bannon-modded-move-packs/decoded/8AADDE1B517704B1.json` — 677,674 B
- `bannon-modded-move-packs/decoded/D30C01056FB529D4.json` — 663,171 B
- `bannon-modded-move-packs/decoded/79BD9A012C630CD3.json` — 663,165 B
- `bannon-modded-move-packs/decoded/F20977B1BCCEDE93.json` — 663,104 B
- `bannon-modded-move-packs/decoded/DDC7C51FACB2DC27.json` — 636,392 B
- `bannon-modded-move-packs/decoded/5AAC35E6531EBC20.json` — 636,386 B
- `bannon-modded-move-packs/decoded/D2F81396E38A8DE0.json` — 636,325 B
- `bannon-modded-move-packs/decoded/EF29B2C70EA98225.json` — 620,461 B
- `bannon-modded-move-packs/decoded/9F6EBBB6FF708200.json` — 620,455 B
- `bannon-modded-move-packs/decoded/4D82E28AD4E8013B.json` — 594,863 B
- `bannon-modded-move-packs/decoded/DBA6611925638E5A.json` — 587,410 B
- `bannon-modded-move-packs/decoded/63002296CDB25E1F.json` — 587,404 B
- `bannon-modded-move-packs/decoded/7B39D512A62D51E9.json` — 580,205 B
- `bannon-modded-move-packs/decoded/445B3E7BF4CA05CC.json` — 580,200 B
- `bannon-modded-move-packs/decoded/E1BAF150CC90EE11.json` — 548,954 B
- `bannon-modded-move-packs/decoded/41F0DD574B988B32.json` — 545,883 B
- `bannon-modded-move-packs/decoded/E754BD598E00D16E.json` — 458,184 B
- `bannon-modded-move-packs/decoded/322AD1509ACB75DD.json` — 434,349 B
- `bannon-modded-move-packs/decoded/5DC5834B3E048F32.json` — 164,331 B

### C10 — 16 files, 5,073,320 B (4.84 MiB) — plus `decoded/clips-manifest.json` (70,662 B) in this snapshot, total 5,143,982 B

Target dir: `assets/moves/2k26/clips-animit/`

- `bannon-modded-move-packs/decoded/3500F4DA73BF6AA0.json` — 405,487 B
- `bannon-modded-move-packs/decoded/00889C09F03FBCCE.json` — 400,744 B
- `bannon-modded-move-packs/decoded/15EF92BF9A7B1D53.json` — 396,667 B
- `bannon-modded-move-packs/decoded/A01BB0037108DD3D.json` — 395,297 B
- `bannon-modded-move-packs/decoded/ED7C3C07E0BA19D0.json` — 380,271 B
- `bannon-modded-move-packs/decoded/320E117AE6DFB4E7.json` — 322,842 B
- `bannon-modded-move-packs/decoded/E43ECA900EDD44A7.json` — 312,061 B
- `bannon-modded-move-packs/decoded/DDC7C71FACB2DF8D.json` — 312,056 B
- `bannon-modded-move-packs/decoded/D594F0125E5018ED.json` — 298,982 B
- `bannon-modded-move-packs/decoded/3F3FAAE950ABD140.json` — 298,924 B
- `bannon-modded-move-packs/decoded/69C2A1CF64B58099.json` — 296,875 B
- `bannon-modded-move-packs/decoded/3DCEEEA81DF4F5F3.json` — 296,852 B
- `bannon-modded-move-packs/decoded/8ABEDC1B5185747E.json` — 289,779 B
- `bannon-modded-move-packs/decoded/34E585DA73A7E64B.json` — 261,991 B
- `bannon-modded-move-packs/decoded/4855E5E955F0350B.json` — 242,157 B
- `bannon-modded-move-packs/decoded/FD8F9744BEFCF211.json` — 162,335 B

## Cannot be pushed via the connector (binary / oversize) — alternative routes

Connector push_files takes text only, ≤2,000 files, ≤16 MiB per snapshot, no binaries, no deletions. Everything below fails at least one of those and must go by git from an authed machine (VM/owner machine), Git LFS, or GitHub Release — per `bannon-unblock-cluster-a-access-repo.md` §B5 and `bannon-all-md-landed.md`:

- Bannon has NO LFS configured (`.gitattributes` has only a `merge=union` rule). Binaries to date went in as plain git blobs. Plain git blocks any file >100 MB (warns >50 MB); browser upload caps at 25 MB; LFS allows 2 GB/file on Free/Pro (free quota 10 GiB storage + 10 GiB bandwidth/month); Release assets up to 2 GB/file with no total release-size limit; repo should stay ideally <1 GB, strongly <5 GB.
- TNA precedent: text-only PR #382 (draft, commit 0949107f…) is in; its 36 binary pieces (~3.5 GB) are staged in `bannon-tna-impact-ps2/staging/` with `push-batches.sh` (18 batched commits) — the unblock doc says re-examine before use: pushing 3.5 GB through git history is the wrong shape; industry route is GitHub Release with split <2 GB assets (`split -b 1900M`) or keep on the VM and serve via the existing nginx host. Owner decision needed (Release vs VM-hosted).
- Prior GLB practice: small ring GLBs went in as plain git (e.g. 7 ring GLBs ~1.2 MB total, re-targeted to a fresh branch from web-upgrade head).

### Binary inventory (bannon-related paths only, excluding .venv/__pycache__/node_modules)

- ALL bannon binaries: 2,151 files, 9,599,800,752 B (~8.94 GiB): PNG 1,547 / GLB 235 / JPG 79 / WEBP 75 / ZIP 27 / CLIP 185 / CLIPS 2 / RAR 1. MP4/WEBM/MOV: 0 files found under bannon-* paths.
- By extension: ZIP 4,723.4 MB (mostly bannon-mods), RAR 3,516.7 MB (TNA Impact PS2, 1 file), GLB 677.5 MB (235 files), PNG 612.4 MB (1,547), WEBP 46.1 MB, JPG 13.9 MB, CLIP 5.2 MB (185 extracted .clip sources), CLIPS 4.6 MB (banks all-137.clips + staged-24.clips).
- Largest holders: bannon-mods 28 files / 4,594.3 MB (zips), bannon-tna-impact-ps2 1 file / 3,516.7 MB, bannon-branding 189 PNGs / ~322 MB, bannon-sdks 352 files / 205.5 MB, bannon-rings-6-8 374 files / 201.2 MB, bannon-stages-textured 247 files / 176.3 MB, bannon-list5-opt 47 / 145.0 MB, bannon-list3-work 50 / 112.0 MB, bannon-actual-arenas 60 / 82.1 MB, bannon-weapons-glb 79 / 63.6 MB.
- GLB detail: 235 files, 677,450,208 B. Key landing sets: rings-6-8/glb 15 files / 13,697,188 B (sixsided_aaa/impact/bannon, eightsided ring+cage, faceclub ring+arena × plain/textured/untextured, shinobi island ring+arena, tna_sixsided_ring + tna_sixsided_ring_lucha); actual-arenas/glb 26 / 73,915,224 B; real-2k26-replacements/glb 4 / 9,961,472 B (apron 2,707,792; ring mat 6,051,160; rope 537,444; turnbuckle cover 665,076); weapons-glb 15 GLBs / 27,960,480 B; stages-textured glb-bannon 6 / 24,285,136 B, glb-textured 10 / 12,960,796 B, glb-arena-textured 8 / 55,734,468 B.
- Show images (72): `bannon-universe-gm-rosters-shows/images/` — 17 brands × 3 (logo 512×512, show-image 1024×512, wordmark 2048×512) = 51 files / 1,152,910 B, + 7 weekly shows × 3 = 21 files / 651,451 B, = 72 files / 1,804,361 B. Plus 3 contact sheets (1,808,259 B) — total dir 75 PNGs / 3,612,620 B. Binary → VM git push (small enough for plain git), NOT push_files.
- Real-2K26 replacement renders: 11 PNGs / 4,337,111 B in bannon-real-2k26-replacements/renders/ (incl. tna_lucha_close/top/wide). Binary → VM git.
- Decoded clips raw source: `decoded/raw/` 136 files / 222,865,594 B — text JSON but 14× the snapshot cap; do not push (see C-batches note). `decoded/raw-staged/` 25 / 31,877,974 B — same, do not push.
- Extracted .clip sources: `bannon-modded-move-packs/extracted/` 137 files / 4,057,216 B — binary sources for the 135 decoded clips; keep in workspace / VM, not push_files.
- Branding PNGs: `bannon-branding/` 189 PNGs / ~322 MB (163 JSON metadata files ARE in B9).

## Inventory — headline counts (this run)

- Records: top-level `bannon-*.md` = 152 files, 4,471,292 B at first count (grew during the run — see warning above). All `bannon-*.md` at any depth = 281 files, 8,331,540 B. The '128 records' claim was the 2026-11-22 pack snapshot (128 docs, 3,838,255 B in bannon-all-md-landed.md); the pack now holds 129 docs and the workspace has 23 newer records on top.
- Bricks — '18 verified': the 18 HTML bricks in `bannon-land-all/tools/` (7 lane dirs) + 8 JSON registries, all PASS. Broader candidate check this run: 183 files (31 HTML, 117 JSON, 26 JS, 6 MJS, 3 CJS) across land-all/tools, show-mode-play/bricks (23 JS), universe, fill-gaps, created-arenas-shows, show-mode-wiring, models-perfected — 183 PASS, 0 FAIL, 7,192,277 B total. Syntax = node --check for JS/CJS/MJS and extracted inline <script> blocks in HTML; python json.load for JSON. Syntax pass is not a runtime/wiring pass.
- Decoded clips: canonical reduced set 135 files / 146,488,116 B (decoded/*.json + manifest, manifest-verified); raw unreduced source 136 files / 222,865,594 B; raw-staged 25 / 31,877,974 B; whole decoded/ tree 297 JSONs / 401,302,346 B; whole bannon-modded-move-packs/ 692 files / 565,002,969 B (incl. banks, landing/, extracted, renders, vendor).
- Binaries: 2,151 bannon files / 9,599,800,752 B (see above). GLBs 235 / 677,450,208 B. Images (PNG/JPG/WEBP, bannon paths) 1,701 / 672,402,276 B. MP4s: 0.
- Show images: 72 PNGs / 1,804,361 B (51 brand + 21 show), + 3 contact sheets.
- Landing pack: `bannon-land-all/` 160 files / 5,503,889 B.
- Duplicates found (sha256): land-all/tools copies are byte-identical to the source-lane copies for fill-gaps (6 files), comebacks-multiman (5), weapons-cages-mitb (4), registry-wired (3), wiring-hidden-assets (2), modded-move-packs MOD_MOVES_REGISTRY.json (1). Two known DIFFs: BANNON_DIVING_FINISHERS.html has a second variant in bannon-wiring-diving-finishers/ (49,426 B vs 25,882 B pack copy); BANNON_MOVESET_CREATOR.html / MOVESET_CREATOR_MOVES.json / demo.html in bannon-modded-move-packs/ differ from the pack copies.

## Suggested push order

1. B1 (pack as-is, branch muse/land-all-bannon-docs-bricks) → 2. B2 (newer records overwrite the stale pack copy) → 3. B3 (Universe/GM/Rosters text) → 4. B4 (created arenas/shows) → 5. B5 (show-mode wiring; decide the 23 extracted live bricks first) → 6. B6 → 7. B7 (decide the 3 differing moveset-creator files first) → 8. B8 → 9. B9 → 10. B10 → 11. C1–C10 (clips, branch muse/all-animations-mod-moves) → 12. Binaries by VM git / LFS / Release (72 show images + ring/actual-arena/replacement GLBs first — smallest, highest value; TNA 3.5 GB last, owner decision on Release vs VM-hosted).
Each batch = one push_files snapshot on its own branch/PR vs muse/web-upgrade. After each: run the pack's append/verify steps in the repo checkout (APPEND_FIX.patch first), fresh phone_play census before claiming anything live.
