# Bannon — Tier 0 append pack (landing record, coordinator lane D, 2026-11-23)

Owner: mhvnsnt. Repo: mhvnsnt/Bannon. Base: `muse/web-upgrade`
(head at branch time: `81593c0f14bd9b86a99fe057887f95b3d240f705`,
merge PR #409, 2026-11-23T01:20:24Z). Never main directly.

## What this PR lands (7 files)

| Repo path | Source | Bytes | Change |
|---|---|---|---|
| `tools/bricks-2k26/append_bricks.py` | Tier 0 pack `scripts/append_bricks.py` | 6,021 | REPLACE the original (SHA `c85dbac5…`) — fixed markers |
| `tools/bricks-2k26/append_bricks_FIXED.py` | Tier 0 pack `scripts/append_bricks_FIXED.py` | 12,483 | ADD — unified 16-brick run, RECOMMENDED single script |
| `tools/bricks-2k26/append_bricks_creation.py` | Tier 0 pack `scripts/append_bricks_creation.py` | 4,263 | REPLACE the original (SHA `b8868ad7…`) — em-dash marker + `--check` |
| `tools/bricks-2k26/append_bricks_showmode.py` | Tier 0 pack `scripts/append_bricks_showmode.py` | 8,614 | ADD — was absent from web-upgrade |
| `tools/bricks-2k26/BANNON_SHOW_MODE_WIRING.html` | Tier 0 pack `bricks/` | 42,566 | ADD — was absent from web-upgrade |
| `tools/bricks-2k26/BANNON_HIDDEN_ASSETS.html` | Tier 0 pack `bricks/` | 2,214 | ADD — was absent from web-upgrade |
| `tools/bricks-2k26/BANNON_RING_NSIDED.html` | Tier 0 pack `bricks/` | 36,086 | ADD — was absent from web-upgrade |
| `docs/bannon-tier0-append-pack.md` | this file | — | ADD — this record |

NOT in this PR (deliberately):
- `append_bricks_modes.py` — web-upgrade copy is already byte-identical
  to the pack's fixed version (SHA `1f9ab027…` both sides). No-op.
- Tier 0 data JSONs — authoritative files are already in the repo on
  web-upgrade (verified: `assets/creation/wwe2k26-tier0-teams.json`
  SHA `1fc851b9…` matches the pack manifest; TIER0 brick
  `tools/bricks-2k26/BANNON_2K26_TIER0.html` SHA `b3912ad9…` matches).
  No duplicates landed.
- Deploy-list files (`tools/hosting/build_deploy_tree.py`,
  `scripts/bundle_apk_assets.cjs`) — NOT overwritten via the connector.
  The connector's read of web-upgrade's `build_deploy_tree.py` came back
  truncated (10,257 chars vs 14,159 B workspace copy), so in-repo parity
  could not be verified from here. The VM lane must diff/apply the
  workspace patched copies against the real repo file. See
  `~/workspace/bannon-content-merge-pack.md` for the full lists.

## The three bugs this fixes (all proven against the REAL live engine)

1. **Underscore-vs-spaces double-append.** Old `marker()` derived the
   idempotency marker from the filename (`<!-- BANNON · 2K26_MODES`),
   but the bricks' real headers use spaces
   (`<!-- BANNON · 2K26 MODES`). Old marker matched NOTHING live, so a
   re-run double-appended all 5 live bricks. Fixed: exact-marker table.
2. **Creation prefix skip-forever.** Old marker
   `<!-- BANNON · 2K26 CREATION` is a prefix of the already-appended
   CREATION_EXT header, so the CREATION brick would be skipped forever
   (live: `window.BANNON_2K26_CREATION =` 0 hits). Fixed: marker is now
   `<!-- BANNON · 2K26 CREATION —` (trailing em-dash, from the brick's
   own first line — verified present on web-upgrade, SHA `fb3f6f52…`).
3. **ENTRANCE "v2" bug (found 2026-11-23).** The repo brick file's first
   line is `<!-- BANNON · 2K26 ENTRANCE v2 — …` but the LIVE engine's
   header has NO "v2" (live line 78794, `ENTRANCE v2` 0 hits). A "v2"
   marker would have DOUBLE-APPENDED ENTRANCE. Fixed: bare prefix
   `<!-- BANNON · 2K26 ENTRANCE`, a substring of BOTH headers, so the
   guard passes either way. Consequence to note: the append run will
   SKIP ENTRANCE (already present live), so the repo v2 brick's content
   delta vs the live no-v2 copy is NOT deployed by this run — a
   deliberate re-append (remove old block first) is a separate decision
   for the main-sync lane, not taken here.

Fixed scripts also add: a guard that aborts if any marker is not a
substring of its own brick file, a fragment-shape guard that refuses
standalone documents (the moveset creator stays unappended by design),
and `--check` dry runs.

## Proof — simulation re-run by this lane, 2026-11-23

`~/workspace/bannon-tier0-landing-pack/simulation/sim_real_engine.py`
against a copy of the fresh live engine (5,614,597 B, sha256
`cb20104b…`, Last-Modified 2026-11-22 16:49:46 GMT):
**58 passed, 0 failed** (re-run this lane; same result as the pack).

- ORIGINAL script (control): appends 5 bricks, MODES + ENTRANCE x1 → x2.
- PATCHED `append_bricks.py`: `--check` already-has x6 (5 live + SDB),
  WOULD append ONLY TIER0; real run appends TIER0 x1, every live marker
  stays x1; second run appends nothing.
- PATCHED creation script: appends CREATION x1
  (`window.BANNON_2K26_CREATION =` x1), second run appends nothing.
- Modes script: appends its 4 bricks x1 each
  (RENAMES / MODE_SCREENS / SETTINGS / HUDS — all three files verified
  present on web-upgrade).
- Unified FIXED script: `--check` already-has x6, WOULD append 9,
  moveset-creator refused as standalone; real run appends 9 x1; second
  run appends nothing.

Required bricks for the FIXED run are all present on web-upgrade
(verified by read this lane): TIER0, SDB2K26, ENTRANCE, CHAMPIONSHIPS,
MATCHTYPES, CREATION_EXT, MODES, RENAMES, MODE_SCREENS, SETTINGS,
HUDS, CREATION. Conditional bricks land in this PR (wiring, hidden,
ring) or are refused by design (moveset creator — standalone doc,
convert to a fragment first).

## Append run (VM / git-authed lane — NOT done by this PR)

The connector is text-only; the append run needs a repo checkout and
cannot run through it. After this PR merges to web-upgrade:

1. Check out `muse/web-upgrade` at the new head.
2. `python3 tools/bricks-2k26/append_bricks_FIXED.py --check` — expect
   already-has x6, WOULD append 9, moveset-creator refused.
3. Run it for real, then grep every marker exactly x1 in BOTH
   `BANNON_v150.html` and `BANNON_v150.src.html`; run the harness gates.
4. Redeploy, fresh `phone_play` census.

Open items carried over (not guessed here):
- Tier 0 JSON deploy path: repo path is
  `assets/creation/wwe2k26-tier0-teams.json`, but the live probe
  `assets/data/wwe2k26-tier0/wwe2k26-tier0-teams.json` 404s. Confirm
  which URL path the deployed build must serve the Tier 0 JSONs at
  (the Tier 0 brick embeds data inline, so the 404 may be a different
  consumer's path).
- `BANNON_v150.src.html` 404s live (only `BANNON_v150.html` is served);
  the append still updates both files in the repo.
- TIER0 header decision is settled as-is: marker
  `<!-- BANNON_2K26_TIER0` matches the brick's current first line. Do
  NOT also apply the land-all hunk C rewrite (which would change the
  header to `<!-- BANNON · 2K26_TIER0`) — pick one, not both.
