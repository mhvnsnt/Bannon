# CHECKPOINT — intergender + blood + Create-A-Story wiring (DRAFT)

Date: 2026-11-22. Repo: `mhvnsnt/Bannon` (private). Base: `muse/web-upgrade`.
Head cited at draft time: `eb352e4` (re-verify on the VM before landing).
Branch (proposed): `muse/fill-gaps-intergender` vs `muse/web-upgrade`.
Status: **DRAFT PREPARATION ONLY — nothing pushed, nothing appended,
nothing run in a browser, no clip extracted, no value decoded.**

## What this lane did (2026-11-22, this workspace)

- Research: intergender return (2K25) + blood gating (2K25/2K26),
  K26_SETTINGS_SCHEMA blood row (stored-only, PR #170), Create-A-Story /
  Story Designer (2K14, 16 scene kinds), 167 UNI_Action registry
  (count verified, only 5 names in hand). Sources in the lane record §1–§2.
- Drafted, in `~/workspace/bannon-fill-gaps/intergender-blood-story/`:
  `BANNON_INTERGENDER_BLOOD.html`, `BANNON_CREATE_A_STORY.html`,
  `harness.js`, this file.
- Verified: `node --check` clean on both bricks' extracted scripts;
  headless self-test **53/53 PASS** (`node harness.js`).

## What is NOT done (VM / browser / owner-gated)

- [ ] Tier 0 decode — UniverseData.jsfb (238,456 B, bf02, MISSING) for
      the 162 unverified UNI_Action names; MatchCreatorTables.jsfb
      (73,280 B) for any 2K26 rule values this lane refused to invent.
      VM-only, Batch A1.
- [ ] K26 blood-row mapping — the adapter refuses unknown stored values
      by design; the VM landing agent must map the real stored enum to
      Bannon 'on'/'off' through resolveBloodSetting() and re-run the
      harness. Do NOT hard-code a guessed enum.
- [ ] Land both bricks to `tools/bricks-2k26/` in PR
      `muse/fill-gaps-intergender` — same PR as or after
      `BANNON_MATCH_ENGINES.html` (blood First Blood win delegates to
      it) and `BANNON_GAMEPLAY_SYSTEMS.html` (intergender lifting
      delegates to its canLift; without it every lift check refuses)
      and `BANNON_MATCHTYPES_MODES.html` (Create-A-Story requires it;
      without it every story function refuses).
- [ ] Live playMatch tick hook — both bricks are SIM-only until the
      hook lands: blood events must be fed from the engine's
      __spawnBlood attribution; story scenes need a cutscene/calendar
      presenter. No blood renderer exists yet.
- [ ] Clip gaps: intergender paired-move coverage (clip-name search in
      the 2K26 banks, 4,829 clips); story scene staging clips. No clip
      landed yet.
- [ ] Owner decision owed: First Blood severity threshold (brick
      defaults to 'laceration', Bannon default — see lane record §7).
- [ ] Live proof: intergender match with blood on (mixed singles, then
      mixed tag) + a First Blood intergender match + a 3-scene story
      played end-to-end on the hosted build, then `phone_play` census
      + `report.json`.

## Landing commands (VM; CHECKPOINT.md first, no force, no direct main pushes, add-only)

```bash
git checkout muse/web-upgrade && git pull --ff-only
git checkout -b muse/fill-gaps-intergender muse/web-upgrade
# CHECKPOINT.md first (update in the same PR when state changes).
# Copy this lane's bricks to tools/bricks-2k26/ (new files, add-only):
#   BANNON_INTERGENDER_BLOOD.html, BANNON_CREATE_A_STORY.html
# They MUST land in the same PR as (or after) BANNON_MATCH_ENGINES.html,
# BANNON_GAMEPLAY_SYSTEMS.html and BANNON_MATCHTYPES_MODES.html — each
# brick refuses without its dependency (see "What is NOT done" above).
# No GLBs in this lane, so no deploy-tree dir additions are needed for
# the bricks themselves. IF clip GLBs / paired-move data land with them,
# add their dirs to BOTH deploy lists in the same PR:
#   tools/hosting/build_deploy_tree.py WHOLE_DIRS += <dir>
#   scripts/bundle_apk_assets.cjs whole-dir list += <dir>
# Append (Batch A3 pattern): tools/bricks-2k26/append_bricks.py +
# append_bricks_modes.py + append_bricks_creation.py, deploy-tree check
# in BOTH lists, fresh phone_play census, save report.json.
git add <bricks> <CHECKPOINT.md>
git commit -m "fill-gaps: intergender parity + ungated blood consumer + Create-A-Story on UNI_Action"
git push origin muse/fill-gaps-intergender   # then open PR vs muse/web-upgrade
```

## Verification gates (a batch is done only when merged AND appended AND phone-verified)

1. Brick proof: `node --check` on both extracted scripts; self-test
   53/53 green (`node harness.js` in this folder).
2. Live-match proof: hosted build http://132.145.194.139/bannon/BANNON_v150.html
   — mixed-gender singles with blood on, mixed tag, First Blood
   intergender match (scrape must NOT win; laceration must), then a
   3-scene story (promo → match → post-match) played end-to-end.
3. `phone_play` census + `report.json` (baseline 617,185 tris /
   77 skinned / 75 shader programs, Wave 5 — re-census after landing).

## Rules carried forward

- Extract first, build only what is genuinely NOT in the 2K26 files.
- No invented rule values — refusals stay until the decode.
- BANNON DEFAULT values are Bannon's own tuning, labelled as such.
- Do not copy Def Jam / AKI / Tekken / VPW2-decomp code or assets.
- A batch counts as done only when merged AND appended AND phone-verified.
