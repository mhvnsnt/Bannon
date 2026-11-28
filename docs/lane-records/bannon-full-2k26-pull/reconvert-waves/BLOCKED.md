# BLOCKED.md — reconvert-waves lane

## Status: COMPLETE — nothing blocked

**PR #362 MERGED** 2026-11-22 ~12:20 EST (merge `b09741fd74811538a89d5c6c97b94473eed7a193`).
Branch: `muse/reconvert-waves-3a-3h` (4 commits: 24f1aff8, 288e219b, 051b96b7, 49bfaee4).
51 files: 44 GLBs (32 re-converted + 12 stripped) + 5 wave index JSONs +
`docs/2k-skinning/RECONVERT_WAVES_AUDIT.md` + `tools/mcd2glb/strip_vector_weights_8inf.py`.

## Resolved blockers (for the record)

- **GitHub secondary rate limit (shared PAT)** — the first two push attempts
  403'd; the pusher's retry logic misclassified the flapping secondary limit
  as a primary limit and slept until the hourly reset. Fixed in the lane's
  copy (`tools/api_push.py`): trust `X-RateLimit-Remaining` — sleep-until-
  reset ONLY when remaining is 0, otherwise 60s backoff. The bone-twist
  original is unpatched; other lanes hitting the same 403 should use this
  copy or the same patch.
- **Runtime session-metadata timeouts** — several exec launches failed with
  "timed out after 15s registering session metadata" (DB pool pressure).
  Foreground commands still RAN (verify effects before retrying); one
  backgrounded push was SIGTERM'd mid-upload (5/15 blobs survived in
  blob-state; the retry resumed them).

## Handoff items for the coordinator (pre-existing defects, NOT fixed here)

- Edge coats explode under the 2K26 idle clip (tree version identical;
  clean at bind). Needs a re-rig, not a strip.
- titus_oneil_suit: left toes poke through the shoe under pose (shoes 88%
  H_Foot/H_Toe-weighted vs J-weighted body; unique to this GLB).
- Both documented in `docs/2k-skinning/RECONVERT_WAVES_AUDIT.md` with
  comparison renders in `renders_compare/` + `renders_bind/`.
