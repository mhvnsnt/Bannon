# TNA Impact PS2 — landing into Bannon

Date: 2026-11-22. Owner direction: TNA Impact can be used in Western Heart, but it must be in the Bannon repo too.

## Source (Western Heart)

- PR: https://github.com/mhvnsnt/western-heart/pull/1818 — open, "VM sweep: TNA Impact PS2 (3.5GB rar, split)"
- Branch: `muse/vm-sweep-tna-2026-11-21`, tip `56c358a910aa` (18 batched commits)
- Path: `teardown/tna-impact/`

## Archive (verified)

- File: `teardown/tna-impact/tna-impact-ps2.rar`
- Size: **3,516,743,481 B**
- SHA-256: `edc27224e45e168969125c5644bfb42ef5b445cdc1294423a02644304dcdd9b7`
- Split: **36 pieces** (`part000`–`part035`), 99,000,000 B each except `part035` (51,743,481 B)
- Plus: `MANIFEST.tsv` + `PIECES.sha256` + `README.md`
- Reassembly: `cat tna-impact-ps2.rar.part* > tna-impact-ps2.rar`, verify vs MANIFEST sha256
- Verification done 2026-11-22: pieces downloaded from the public Western Heart branch
  (`raw.githubusercontent.com/mhvnsnt/western-heart/muse/vm-sweep-tna-2026-11-21/...`),
  **36/36 piece hashes OK** against `PIECES.sha256`, reassembled RAR hash matches MANIFEST
  exactly. (Note: `sha256sum -c` must run from a dir with the `teardown/tna-impact/`
  layout — the manifest lists repo-relative paths. First `/tmp` reassembly attempt
  failed on tmpfs space, not on the data; redone under `~/workspace`, passed.)

## Bannon landing — status: TEXT FILES IN, PIECES PENDING (DRAFT PR)

- **PR: https://github.com/mhvnsnt/Bannon/pull/382 (DRAFT — do not merge yet)**
- Branch: `muse/tna-impact-ps2` (from `muse/web-upgrade`, base commit `94bc8a30`)
- Text commit on origin, verified: `0949107f8551ef5c93b3941f624ff3a5e584b6ae`
  - `teardown/tna-impact/README.md`, `MANIFEST.tsv`, `PIECES.sha256`,
    `reassemble.sh` (new, single-file reassembly + verify), `push-batches.sh`
  - `CHECKPOINT.md` — TNA landing-in-progress section appended (add-only)
  - Verified on origin: MANIFEST.tsv content and CHECKPOINT.md TNA section both read back.
- **Bannon had no `teardown/tna-impact` path before this** (confirmed via get_file_contents —
  path does not exist). No LFS in Bannon (`.gitattributes` has no LFS rules); the repo's
  established large-file method is split pieces ≤100 MB pushed via git from the VM,
  same as `docs/research/vm-sweep-2026-11-21/2k26-raw-push/` (2K26 raw, ~119 GB) and
  WH PR #1818 (18 batched commits).

## Blocker — why the pieces are not in the PR yet

The 36 binary pieces (99 MB each) cannot be pushed from this sandbox:

- No git auth in shell (`gh auth status`: not logged into any hosts; `git clone` of the
  private repo fails on auth).
- The GitHub MCP `push_files` snapshot is **text-only, 16 MiB max** (per
  `references/snapshot-push.md`) — it cannot carry 99 MB binary pieces.
- `create_or_update_file` via the contents API was not attempted: 99 MB base64 per
  call through tool arguments is not feasible.

This is the same shape as WH #1818, which was pushed from the Oracle VM in batched
git commits. That is the route to finish this.

## To finish (on a machine with git auth, e.g. the Oracle VM)

1. Verified staging tree (do not re-download): `~/workspace/bannon-tna-impact-ps2/staging/`
   — repo layout `teardown/tna-impact/` with all 36 pieces + manifests + scripts (3.3 GB).
   Text-file push source: `~/workspace/bannon-tna-impact-push/` (sync record alongside it).
2. `git clone https://github.com/mhvnsnt/Bannon.git`, `git checkout -b muse/tna-impact-ps2 muse/web-upgrade`
   (or fetch the existing branch), copy the staging `teardown/` tree in.
3. Run `teardown/tna-impact/push-batches.sh` from the repo root — pushes the 36 pieces
   in 18 batched commits (2 per commit), verifying each batch on origin before the next.
4. Verify on origin (all 36 pieces present + reassembled hash vs MANIFEST), mark PR #382
   ready for review, Mars reviews, then merge.
5. **Do NOT delete the Western Heart source** (PR #1818 branch) until PR #382 is merged
   AND verified on origin. Nothing was deleted in this lane.
