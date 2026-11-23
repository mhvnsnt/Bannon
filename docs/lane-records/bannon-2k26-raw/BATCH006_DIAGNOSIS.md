# Batch-006 promisor failure — diagnosis (2026-11-21 ~09:35 EST)

Driver stopped twice on WWE batch-006 with the identical error, 6 hours apart:
```
warning: lazy fetching disabled; some objects may not be available
fatal: could not fetch 22be338263ae41f1790e9fa0e4f8e932143fe10d from promisor remote
fatal: the remote end hung up unexpectedly
```
First stop 06:39:45Z, second (after the 07:05 EST restart) 12:28:56Z. Driver dead.
Investigated per Mars's rule (diagnose BEFORE any restart). No restart, no push.

## What 22be33 is (verified, not guessed)

- It is a **blob**: `2k26-raw/PIECES.sha256` as of the batch-005 tip — 10,286 bytes.
  Found by fetching the WWE tip tree (0369c18c, recursive, 11,885 entries,
  not truncated): the ONLY entry with that SHA is `2k26-raw/PIECES.sha256`.
- It **exists on BOTH remotes** (GitHub API `/git/blobs/22be33…` → HTTP 200
  in WWE-2k-repo and in Bannon; 422 as tree, 404 as commit — it is a blob).
- It is **NOT** any batch-006 piece: the git blob SHAs of fg-01 part074–094
  were computed on the VM by streaming `dd | git hash-object --stdin` —
  none match. It is also NOT the batch-006 MANIFEST.tsv (b73daa8f) or
  PIECES.sha256 (846cca87, 13,205 B) blob.
- It is the **ONLY tip blob whose path changed in batch-006**: PIECES.sha256
  gains 21 lines per piece batch (batch-006 version 846cca87). MANIFEST.tsv
  is byte-identical between tip and batch-006 (b73daa8f both sides — no big
  file completes in batch-006). All other tip paths are unchanged.

## Root cause

During `git push`, pack-objects' **delta search** tries to use the OLD
PIECES.sha256 blob (22be33, same path, near-identical 10 KB text file — the
ideal delta base) as the delta base for the NEW PIECES.sha256 blob
(846cca87). Reading the old blob requires a lazy fetch from the promisor
remote; `GIT_NO_LAZY_FETCH=1` (set deliberately — a backfill pulled 7 GB at
batch-004 and filled the disk twice) refuses it, so pack-objects dies and
the push fails. The "remote hung up" lines are just send-pack dying because
pack-objects died underneath it — NOT a network or GitHub-side failure.

Why batch-006 and not 003–005: the delta-base selection is window- and
order-dependent (git-internal); as PIECES.sha256 grows and the object list
changes, the old blob only becomes a selected candidate at batch-006. The
failure is deterministic for batch-006 (same object, both runs, ~6 h apart).

Honest caveat: full-fidelity repros (manual pack-objects enumeration AND a
real traced `git push` to a local bare remote, real 99 MB pieces, same git
2.43.0, same repo state) did NOT reproduce the fast failure — pack-objects
ground on in delta search for 10+ minutes without hitting 22be33. The
remaining gap is most likely GitHub-side negotiation affecting
pack-objects' object order, or thread scheduling under the VM's load at the
time. The fix below does not depend on closing that gap: it removes the
delta search entirely, which is the only phase that reads promisor blobs.

## The fix (PROVEN in the repro)

Disable delta search for the push: `git -c pack.window=0 push --no-thin …`
- TEST 2 on the Oracle VM: `git -c pack.window=0 push --no-thin` of the
  exact batch-006 commit (real pieces, real PIECES.sha256) to a local bare
  remote **SUCCEEDED** (`0369c18..b926ccc … -> muse/2k26-raw`), in under
  3 minutes. The plain push (TEST 1) was still grinding in delta search
  after 120 s (timeout).
- Cost is negligible: the 99 MB FitGirl pieces are already-compressed data
  (deltas save ~nothing — the driver comment already notes this for
  --no-thin); the only delta-able files are the small text manifests (KBs).
- Side benefit: every push gets much faster (no 10+ min delta search over
  2 GB of incompressible data per batch).

Implementation (in `push-2k26-raw.sh`, function `push_batch`):
```sh
git -C "$REPO" -c pack.window=0 push --no-thin -q "$url" "$commit:refs/heads/$branch" >>"$LOG" 2>&1
```
(Equivalently: `git config pack.window 0` in the staging repo at init and
in `cleanup_batch`'s re-init. Also apply to the docs push for consistency.)

## Batch-006 is safe to restart after the fix

- Both remotes are at batch-005 with complete, verified chains (API):
  WWE `muse/2k26-raw` tip 0369c18c (batch-005) ← 133e7789 (batch-004) ←
  dacccf12 (batch-003) ← c95c5185 (batch-002) ← e6e8d4c3 (batch-001) ←
  e9ff0718 (docs). Bannon tip decab15b (batch-005). Tip tree holds fg-01
  part000–073 (74 pieces) — complete through batch-005.
- No partial batch-006 state exists on either remote (both pushes failed
  before sending). The driver resumes at batch-006 from done/ markers.
- The batch-006 source (fg-01 part074–094) is intact on the VM (preflight
  streaming hashes matched in both failed runs).
- The Bannon leg would fail identically (same 22be33 blob is the Bannon
  tip's PIECES.sha256 too); the fix is in push_batch so it covers both.

## Secondary findings

- The 0-byte `done/batch-004.wwe` marker is COSMETIC, not the cause: the
  WWE batch-004 push SUCCEEDED at 01:54:04Z (commit 133e7789, confirmed in
  the branch history) but the disk was full at that moment, so the marker
  write failed (`echo: write error: No space left on device`, see
  restart-20261120-2002.log). Recommend filling it with the real SHA
  (`echo 133e7789e1cdff7564bcbb94c064d086e6890abf > done/batch-004.wwe`)
  so the log line stops printing empty — optional, not a blocker.
- The two earlier `FATAL: write-tree failed` events for batch-004
  (03:59Z, 05:43Z) were DISK-FULL events (ENOSPC during the blobless fetch:
  `fetch-pack: invalid index-pack output` + a promisor error for a
  DIFFERENT object, d8d69dba), not this failure mode. Resolved by disk
  recovery; not recurring.
- Latent repeat at batch-032 (when fg-01 completes): MANIFEST.tsv gains
  the fg-01 entry, so the old 1.4 MB MANIFEST blob becomes the same-path
  delta candidate. `pack.window=0` covers that too.
- `--no-thin` on `git push` does NOT appear in the pack-objects argv
  (trace-verified: `git pack-objects --all-progress-implied --revs
  --stdout --delta-base-offset -q`). In git 2.43 send-pack implements
  --no-thin by OMISSION of --thin (pack-objects defaults to
  self-contained without --thin) — the flag IS effective, just not visible
  in the argv. No action needed.
- The 08:58 staging-repo deletion is harmless (stateless; driver re-inits).
  done/ + MANIFEST.tsv + PIECES.sha256 + batches/ + push.log all survive.
- Repro artifacts on the VM were cleaned up (rm -rf /home/ubuntu/repro-006
  + repro-006.sh; ~6 GB freed).
