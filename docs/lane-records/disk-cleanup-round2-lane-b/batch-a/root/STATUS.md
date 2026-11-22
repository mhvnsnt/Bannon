# Batch A pull/convert — STATUS (DONE 2026-11-22 ~05:00 UTC)

## PR: #308 — https://github.com/mhvnsnt/Bannon/pull/308

Branch `muse/wave3j-batch-a` @ 80095408, base `muse/web-upgrade` @
b740b8b4 (post-#296, wave 3i merged). Open + mergeable (state
"unstable" = the chronic repo-wide check failures, not this PR).
29 files, +6,611/−4,025. **29/29 blobs verified on origin, 0 mismatch.**
Gitleaks clean (scoped scan of new files + diffs).

## Downloads: DONE (10/11 targets in hand)

See DOWNLOAD_MANIFEST.md for sizes/hashes. 398,340,101 bytes of
archives + 25 X PAC 2022 loose files, all verified on disk.
- FAILED: Hakushi (Grixf) — Mega EBLOCKED from 2 IPs, 3 routes tried.
  VPW2 assembly is the backup (arcade side).
- NOT ATTEMPTED (per brief): Fenix (Discord/Linktree),
  Chainmail (VPW2 assembly), Nakota (KoC2 build job).

## Conversions: DONE — 12 converted + 2 KoC2 wired (14 GLBs, 77.5 MB)

- Child 1 (.mcd/.mdl): 8/8 ship after parent fix-up — Crux (28B patch),
  Vince '98 + suit (vector-joint repair), announcer (A2 waived),
  D'Lo x3, Syxx 2K25.
- Child 2 (.pac + X PAC): 4/4 PASS 10/10 — Kawada (tights hemmed),
  Gedo, Billy Gunn, X PAC 2022 (attire-only .mdl on Syxx base).
- KoC2: Hase (Cold Frost MAIN) + Gedo alt, textured, heights verified.
- Kawada KoC2 textured: still NOT in glb_tex/ at wiring time (69 files,
  no kawada) — not wired (never grey clay); Dimma 2K19 is his MAIN.
- All posed renders look-checked by the parent (fix-up + .pac renders).

## Wiring: DONE

- model_sources.json 94 → 102 characters (exactly the 8 added, 0
  removed, 0 field changes to existing entries).
- 8 new CHAR_MODEL_DEFAULTS rows (1 each, both HTMLs); 14 new
  MODEL_LIBRARY rows (211 → 225); 4 new CHAR_ALT_MODELS rows; brick
  regenerated (102 chars, 40 candidates + 5 Numbered).
- VINCE_M: status candidate, null canon_name (game-only manager, ZERO
  book hits); NOT in NEW_CANON (candidate branch covers him).
- Generator re-run byte-identical; generated JS sections parse clean.

## Converter notes

- This lane's union converter (PR #264 base + 3h 33B + Batch A 28B)
  did the conversions. The REPO now carries wave 3i's MORE complete
  BONE-variant detection (PR #296, merged — 28B+33B+2K23+X+2K24x,
  plausibility guard + fail-loud), which supersedes this lane's splice
  (verified: Attire_f3 → 223 bones, Christian → 130 bones, 0 missing).
  The 3f n≤10000 guard + fail-loud follow-up is therefore DONE by 3i.
- gen_model_wiring.py apply_bonemap guard (post-#264 J_Chest row) also
  rides in PR #302 (Locomotive lane) — same fix class; coordinator
  reconciles at merge.

## Follow-ups owed (not this lane)

- Gate check for weight on joint 0 / a joint named "vector" (toolchain
  owner) — A7 as written cannot catch the Vince defect class.
- X PAC Attire_f1 remains unidentified (not needed for the conversion).
- Kawada full-length tights = a 26mm+ push-out or body-morph question,
  if Mars wants them later.
- Full report: convert-mcd/REPORT.md, convert-pac/REPORT.md,
  docs/WAVE3J_CANON.md + docs/WAVE3J_CONVERSION.md (in the PR).
