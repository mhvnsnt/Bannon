# CHECKPOINT — land-all

Branch: muse/land-all-bannon-docs-bricks -> muse/web-upgrade. Add-only. No force.
Updated: 2026-11-22 — pack is now 160 files, 5.6 MB: 129 docs + 18 bricks +
8 registries + APPEND_FIX.patch + APPEND_FIX_TEST.py + this checkpoint + INDEX.md.

Append marker bug: fix is WRITTEN and TESTED (APPEND_FIX.patch + APPEND_FIX_TEST.py,
all checks PASS, exit 0) but NOT yet applied — it must be applied in the repo checkout.
Do NOT run append_bricks.py unpatched: its filename-derived marker matches nothing in
the live engine and would double-append the 5 bricks already live on main @ eb352e4.
VM lane: check the real @@ line numbers first (grep -n BRICKS / def marker / WHOLE_DIRS),
apply the patch, copy the 16 pack bricks into tools/bricks-2k26/ (only the
tools/diving-finishers/ BANNON_DIVING_FINISHERS.html copy — never both variants),
then run the three append scripts in order. Modes x4 + creation x1 are already listed
in append_bricks_modes.py / append_bricks_creation.py — run them, do not re-add them
to append_bricks.py. Both deploy lists must be updated (WHOLE_DIRS hunk is in the patch;
bundle_apk_assets.cjs needs the same dirs added by hand).

Live verification: fresh phone_play census + live build check required before claiming
merged/playable. Correction to older checkpoint text: "appended/live 0%" is STALE —
the A0 append (5 bricks + Create-Show + Create-Arena + Shows + Island + Sdb) IS live
on main @ eb352e4. What is still 0: modes x4, creation x1, TIER0, all 16 pack bricks,
and all 28 systems at score 2 (structure 12/28 ≈ 43%).

First batch after the append: Tier 0 + Sdb + Universe + MatchCreator + Island-enable —
see docs/bannon-show-mode-systems-100.md §2 for the per-item brick, node --check status,
and exit test. Clips: 135 decoded mod-pack clips verified (135 passed, 0 failed) at
~/workspace/bannon-modded-move-packs/decoded/raw/ — NOT in this pack (213 MB); land via
branch muse/all-animations-mod-moves -> muse/web-upgrade.

## Batch 1 execution — 2026-11-22 (this push)
- Branch: muse/big-batch-1-2k26-land-2026-11-22, from main @ eb352e4bf6ed2a54fb6beaeb56d4e56e12c571b1. PR to main, merge, no force, no direct push to main.
- Pack grown from 160 files / 5.6 MB to 422 files / ~8.5 MB: +4 docs (percent-to-100 audit, career/GM/Universe, universe/GM rosters/shows, arenas lighting), +4 JS mode bricks in tools/modes/ (career, GM season, GodWithin Island, Universe sim — all node --check PASS), +6 show-mode bricks in tools/show-mode/ (GM/Rosters/Universe HTML + shows wiring JSON), +84 created-arenas files in tools/created-arenas/ (16 arena JSONs, 11 .showprofile shows, 53 propsets, 2 picker/lighting HTMLs, 2 map JSONs), +164 branding text files in assets/branding/ (INDEX.md + 163 per-image JSON manifests).
- Verified before push: every .json parses, every file UTF-8, 4 JS bricks node --check PASS, 25 HTML <script> blocks node --check PASS, 0 symlinks.
- NOT in this push (connector cannot carry them — push_files is UTF-8 text only, 16 MiB cap): 189 branding PNGs (322 MB), 76 Universe/GM show images (3.6 MB PNG), 135 decoded mod clips (213 MB JSON), 15 six-sided/TNA ring GLBs (14 MB), weapon/prop GLBs. Those need git LFS / Releases / VM push.
- Already on main, NOT re-pushed: Tier 0 (teams 40, match-creator 156 configs, universe-data 29 shows, mygm-stars 479), Sdb ENG.strings.json (8,548,195 B) — all blob SHAs re-verified live against main before this push.
- Story-mode matches list: no standalone bannon-story-mode-all-matches.md exists in workspace; the 136-match count (Bk1 14, Bk2 15, Bk3 31, Bk4 34, Bk5 21, Bk6 21, Bk7 0) is in docs/bannon-2k26-percent-to-100.md §6 and the story-mode design docs in this pack.
