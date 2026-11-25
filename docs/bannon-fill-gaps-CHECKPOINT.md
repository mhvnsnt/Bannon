# CHECKPOINT — fill gaps: clips + live wiring (DRAFT)

Date: 2026-11-22. Repo: `mhvnsnt/Bannon` (private). Base: `muse/web-upgrade`.
Head cited at draft time: `eb352e4` (re-verify on the VM before landing).
Branch (proposed): `muse/fill-gaps-clips-live-wiring` vs `muse/web-upgrade`.
Status: **DRAFT PREPARATION ONLY — nothing decoded, nothing pushed,
nothing appended, nothing run in a browser, nothing live.**

## What this lane did (2026-11-22, this workspace)

- Staged the 4 mod-pack moves verbatim (24 `.clip`, 4 `.move`, 22 Adef
  JSONs = 50 files, 1.9 MB) in `~/workspace/bannon-fill-gaps/clips/`
  with `CLIP_MAP.json` (per-file bytes, sha256, header track counts,
  Adef frame values, payload-identity groups, missing-clip notes).
- Drafted `~/workspace/bannon-fill-gaps/BANNON_FILL_GAPS_WIRING.html`:
  clip resolver (refuses until decode + FK role), `playMatch` tick
  hook (comebacks `matchTick` + finisher triggers + pin breakups +
  run-in checks), one wired move (Coup De Grace, super_stomp,
  top_rope/turnbuckle, gated on decode), 8-family gap registry.
- Verified: `node --check` clean; headless harness **19/19 PASS**
  (`_harness/fillgaps_harness.js`). Harness caught and fixed one real
  bug (decode state mutated the shared registry; now per-resolver).
- Wrote the lane record `clips-live-wiring.md` (this directory).

## What is NOT done (VM / browser / owner-gated)

- [ ] **Decode the 24 staged `.clip` files** — VM-only. Decoder
      (AnimIT K26) is vendored in the repo only
      (`tools/2k26-clips-animit/`, .NET harness); not in this workspace
      and no .NET runtime exists in this sandbox. A fetch of the
      upstream AnimIT repo failed an execution-risk check in this
      sandbox and was removed, not used. Run the repo's decoder on the
      VM over `bannon-fill-gaps/clips/`, land per-clip JSON as
      `<clip_hash>.json` in `assets/moves/2k26/clips-animit/` alongside
      the 97 landed clips, refresh `clips-manifest.json`.
- [ ] FK role assignment (attacker/receiver) per decoded clip — by FK
      (receiver hips lifted/inverted), never by the a/b variant name.
      Then `registerDecoded()` accepts the clip into the resolver.
- [ ] Recover the 2 missing Adef clips (55144a000, 42208a000) from the
      2K26 banks via the clip-name search (see lane record §4).
- [ ] Run the 2K26 bank clip-name search where the manifests live
      (repo/VM, 4,829 records) — ladder/cage/cell/chamber/OMG/dive/
      superplex/Rumble/ref/chain/hold/sub/pin/crawl/carry/weapon
      patterns; decode hits.
- [ ] Merge PR #130 (move-execution seam, open, stacked on #117, Mars
      reviews) — decoded clips can play, not fight, until it lands.
- [ ] Merge PR #128 (VPW2, open, Mars reviews) before any VPW2 dive
      conversion.
- [ ] Decode `MatchCreatorTables.jsfb` (73,280 B, Tier 0, Batch A1) —
      entry intervals, table-break threshold, pin window.
- [ ] Land `BANNON_FILL_GAPS_WIRING.html` to `tools/bricks-2k26/` in
      PR `muse/fill-gaps-clips-live-wiring` — same PR as or after
      `BANNON_DIVING_FINISHERS.html` + `BANNON_COMEBACKS_MULTIMAN.html`
      (it requires both at load; landing it alone leaves every call
      refusing). Then the live `playMatch` tick hook wiring in the
      engine (this file IS the hook draft; the engine call site is a
      VM step).
- [ ] Live proof: hosted build — Coup De Grace off the top rope in a
      live Toxin-vs-Locomotive match (or equivalent), then Fatal 4-Way
      with comeback + pin breakup, then 8-way, then 30-man Rumble.
- [ ] `phone_play` census + `report.json` after landing.
- [ ] Reconcile clip counts: task brief says "97/99 clips", memory
      says 97 landed (26 motions, 71.1 MB, 169 decoded). Confirm on
      the VM before citing either in a PR.

## Landing pattern (same V5/A3 flow as the weapons/cages/MITB bricks)

```bash
git checkout muse/web-upgrade && git pull --ff-only
git checkout -b muse/fill-gaps-clips-live-wiring muse/web-upgrade
# CHECKPOINT.md first (update in the same PR when state changes).
# Copy BANNON_FILL_GAPS_WIRING.html to tools/bricks-2k26/ (new file, add-only).
# Land the decoded clip JSONs under assets/moves/2k26/clips-animit/ (add-only)
#   + refresh clips-manifest.json in the same PR.
# Deploy-tree check in BOTH lists (brick 404s on phone/APK if missed):
#   tools/hosting/build_deploy_tree.py WHOLE_DIRS += "assets/moves/2k26/clips-animit"
#     (verify it is already there — the 97 landed clips use it; confirm, do not assume)
#   scripts/bundle_apk_assets.cjs whole-dir list += same dir
# Append: tools/bricks-2k26/append_bricks.py (+ append_bricks_modes.py
#   + append_bricks_creation.py as applicable), deploy-tree check in
#   BOTH lists, fresh phone_play census, save report.json.
git add <brick> <clips> <CHECKPOINT.md>
git commit -m "fill-gaps: Coup De Grace clips decoded + tick hook + clip resolver (first top-rope finisher)"
git push origin muse/fill-gaps-clips-live-wiring   # then open PR vs muse/web-upgrade
```

## Rules carried forward

- Extract first, build only what is genuinely NOT in the 2K26 files.
- No invented rule values — refusals stay until the decode.
- Never default to a generic move when a finisher is triggered.
- A batch counts as done only when merged AND appended AND phone-verified.
- Do NOT claim anything is live on the playable build unless verified
  there. Nothing in this lane is.
