# Repo-everything Lane 2 (EARLY-SPACE-A) — bannon-movement

**Landed:** 2026-12-04/05, batch `lb-bannon-movement-neither-a`, repo `Bannon`, branch `muse/repo-everything-lb-bannon-movement-neither-a` (git-push route).

**Source:** local workdir(s) under `~/workspace/` (see batch list). Files verified by git-blob SHA-1 against current origin main before landing; blobs already present on origin (shared tooling/textures) are identical by SHA and deduped by git.

**Contents:** 314 files, 307894369 bytes, landed whole. `MANIFEST-lb-bannon-movement-neither-a.sha256` lists SHA-256 per file (repo paths).

**Notes:** symlinks land as git symlinks (mode 120000) with their original (absolute `/home/hatch/...`) target strings preserved as history; the linked content lands in the same batch under its own path. Path components named `.git` are stored as `_git` (GitHub rejects `.git` components); components with trailing spaces (e.g. 2K19 `EMD ` dirs) are stored stripped.
