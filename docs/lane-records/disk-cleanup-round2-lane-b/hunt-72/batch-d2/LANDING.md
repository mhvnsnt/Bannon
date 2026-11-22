# Batch D2 — LANDING REPORT (2026-11-22 ~03:30 EST)

## PR

- **PR #293** — https://github.com/mhvnsnt/Bannon/pull/293
- Branch `muse/hunt72-d2` @ `4d6b20c9d7ae5587699ece41d07790a1d8ae3bf7`
- Base `muse/web-upgrade` @ `c2d6ab306da3` (parent commit)
- State: open, **mergeable=True**
- Files: 9 total — 5 added, 4 modified, 0 deleted

## Blobs verified on origin: 9/9

Git blob SHA (computed in Python, no git commands) matches origin for all
9 files; the 5 GLBs also re-downloaded from origin and sha256-verified:

| File | Bytes | sha256 (first 16) |
|---|---|---|
| assets/models/koc2/raja_ascendant_blue_krishna.glb | 433,624 | 481915fbeba1e0a9 |
| assets/models/koc2/ryuji_tatsu_tenryu.glb | 412,828 | 87e99c3d9ed2e9a5 |
| assets/models/koc2/shaolin_shadow_nakajima.glb | 415,768 | 62753c7d8c916958 |
| assets/models/koc2/slick_willy_inoue.glb | 412,252 | 903c0f150e3f8e04 |
| assets/models/koc2/masato_iida_hashimoto.glb | 412,192 | 24460e97f8ffc93c |
| src/data/model_sources.json (86 → 91 chars, append-only) | 180,723 | — |
| tools/models/gen_model_wiring.py (NEW_CANON +5) | 30,086 | — |
| BANNON_v150.html | 5,638,751 | — |
| BANNON_v150.src.html | 5,627,566 | — |

## Source-truth-lane check: LANDED AS BUILT (no re-stage needed)

- The source-truth lane's findings (`creator-koc2-renders/SOURCE_PROPORTIONS.md`):
  head 13.2% rule MATCHES the game (no change); shoulder fix is
  render-pose-only ("Bind-pose mesh untouched; only the pivot moves").
- The on-disk `glb_fullcolor/` sources hash IDENTICALLY to the 5 staged
  GLBs (tenryu 87e99c3d…, nakajima 62753c7d…, wataru-inoue 903c0f15…,
  hashimoto 24460e97…, nakamura fc860ba7… = Raja's re-skin source).
  No corrected sources exist that differ from what D2 staged.
- The source-truth work lives in creator-koc2-renders (renders deploy),
  not the Bannon repo — nothing to re-stage from.

## Process notes

- NO git commands used anywhere (per brief — Data API only, via
  `api_push.py`, a copy of batch-b2's proven pusher with a defensive
  fix for the known PR-create print TypeError).
- Base moved twice during the landing (17715d71 → d19aa157 → c2d6ab30).
  The d19aa157 move touched BOTH HTMLs (arenas merge #218 + ports), so
  the HTMLs were re-fetched and the generator re-run on the new base;
  model_sources.json + gen script blobs were unchanged across the move.
  The c2d6ab30 move touched none of the 4 text files — push proceeded.
- Generator idempotency check: base generator on base files is NOT
  byte-identical (head HTMLs are stale vs the JSON) — the run carries
  3 stale-head corrections, documented in the PR body: MODEL_LIBRARY
  reorder into JSON order, 4 RICOCHET rows WILL OSPREAY → RICOCHET
  (JSON name is Ricochet), brick count comment 23/19/4 → 36/31/5.
  Defaults: exactly +5 rows, 0 removed. Alts: unchanged. Nothing
  outside generated sections touched (masked-diff verified).
- Gitleaks before push: 0 NEW findings. 64 total, all pre-existing
  `generic-api-key` false positives on engine `brickNN.*` identifiers
  and `K26_*` arena constants already on the base.

## Flag for the merge coordinator

- PR #292 (canon splits, OPEN) moves RICOCHET's 2K19 Ospreay GLBs to
  The Aerialist. This PR relabels those same 4 library rows
  WILL OSPREAY → RICOCHET (generator-correct on the current base).
  If #292 merges first, expect a reconcile on those rows +
  model_sources.json. Coordinator owns merge order.

## Files in this workdir (landing artifacts)

- `landing/model_sources_new.json`, `landing/gen_model_wiring_new.py` — the
  edited text files as pushed
- `landing/repo2/` — the full regenerated tree as pushed (HTMLs + JSON + script)
- `landing/manifest.tsv`, `landing/pr_body.md`, `landing/push_state.txt`,
  `landing/blob_state.jsonl` — push records
- `landing/scan_report.json`, `landing/scan_report2.json` — gitleaks reports
- `d2_api.py`, `api_push.py` — the Data API tooling used
