# Disk-clear Lane A — bannon-full-2k26-pull

**Landed:** 2026-11-27, lane A (2K raw/mod files), batch `batch4`, repo `WWE-2k-repo`, branch `muse/disk-clear-a-batch4`.

**Source:** local workdir `~/workspace/bannon-full-2k26-pull/` (Mars's 2K26 mod/pull hunt work). Files verified NOT on origin by git-blob SHA-1 against current main before landing; this batch is one size band of the lane; other size bands land as separate batches via the same API path (see lane log).

**Contents:** 13180 files, 4317107818 bytes. `MANIFEST-batch4.sha256` lists SHA-256 per file (paths are repo paths). Reassembly: none needed — files landed whole.

**Excluded from this batch:** `__pycache__`/`.pyc` (regenerable), `.cookies` files (session data, never in a repo), files already on origin (verified by blob SHA).
Note: a `.git` path component inside a nested repo is renamed to `_git` in the repo path (GitHub rejects `.git` components); file content is unchanged.
Other batches from the same workdir have their own `MANIFEST-<batch>.sha256` files; this batch's manifest does not replace them.