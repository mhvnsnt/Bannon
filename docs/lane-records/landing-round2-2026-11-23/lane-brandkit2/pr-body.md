Brand-kit round 2 DELTA (31 files) — the 7 new brands (Dream Girl, Cape Jones, God Molecule, TRIPPEDD, Wizard Gang, Mochiichao + Western Heart sign) added to the kit after #535 opened.

This PR contains ONLY the delta vs #535 (30 new files + the updated INDEX.md); the 29 unchanged round-1 kit files are NOT re-pushed (verified by the coordinator: local kit 60 files = 30 new + 1 modified INDEX.md + 29 byte-identical to #535).

Contents:
- generated/ads-1024x256/ + generated/ads-512x128/: 6 new ads ×2 sizes (ad_dreamgirl, ad_cape_jones, ad_god_molecule, ad_trippedd, ad_wizard_gang, ad_mochiichao) — kit now 15 ads per size.
- generated/signs-1024x1024/ (NEW dir): 7 square sign plates (6 new brands + Western Heart, which gets a sign only — its ad exists from round 1).
- pulled/logos/: 6 new (dreamgirl ×5 variants + mochiichao leaf).
- pulled/shows/ (NEW dir): 3 files (dreamgirl cover, cape jones title card + chest logo).
- pulled/games/: 2 new (western-heart title screen, mochiichao yogiferno title).
- INDEX.md: updated (15 ads + 7 signs; corrects the round-1 note "Western Heart: no repo art exists" — real WH title art was found in the western-heart repo and pulled; the generated ad_western_heart is kept as-is, only the sign uses the real art).

MERGE NOTE FOR THE SWEEP: merge AFTER #535. This PR's INDEX.md will conflict with #535's INDEX.md at merge time (both add the same path) — take THIS version (round-2 INDEX: superset of round-1 entries + the corrected WH note). All other files are clean additions with no overlap. Base: muse/web-upgrade.
