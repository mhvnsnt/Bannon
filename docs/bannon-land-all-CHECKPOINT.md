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
