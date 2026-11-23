# Customization engine — push record

- **PR #306** — https://github.com/mhvnsnt/Bannon/pull/306
- Title: "Full character customization engine (v1.1.0)"
- Branch: `muse/customize-engine` @ `833cac63c82e6b477b9daddfa41dc58d28a5a5b8`
- Base: `muse/web-upgrade` @ `b740b8b46efdb1f2914d2aeb47769cbcdb80be89` (wave 3i merged)
- State at push (2026-11-22 ~04:40 UTC): open, mergeable: true, mergeable_state: unstable,
  66 files changed, +23,499 / −0, 1 commit.
- Blobs verified on origin: 66/66 MATCH (35 core files + 31 face-paint PNGs).
- Secret scan (manual patterns; gitleaks not installed on this VM): clean.
- Harness: 129/129 checks passing (`tools/customize/harness.cjs`).
- Proof: 11/11 stages passed, headless Chromium, re-run 3 (2026-11-22 ~04:20 UTC);
  16 renders in `docs/2k26-customize/renders/` (+ posetest-one-pose.png).

## Merge order
Merge AFTER #268 (body-morph unlock), #255 (creation parts named), #257
(decrypted wiring). The engine degrades gracefully without them (all hooks
optional, kill switch `BANNON_CUSTOMIZE.enabled`).

## Owed after merge / v3 deploy
- In-game verification inside `BANNON_v150.html` in a match (proof is headless
  browser + real GLBs, not a live match).
- Parts/hair provider fall-through is harness-verified only (9 checks) — the
  first live provider is the pull-in lane's to prove in the browser.
- Known limits (in PR body + docs): donor singlet chest panel can sit inside a
  much larger target's chest (push-out stops below the shoulders); briefs peek
  ~1cm above the tights waistband; thigh-top gaps remain on broad targets;
  sculpt has no morph targets on 2K26 models; face paint sits under beard mesh.
