# LANDING PLAN — 2K raw files into WWE-2k-repo + Bannon

**Status (2026-11-20 ~13:45 EST): STAGED, NOT PUSHED — blocked on VM git auth.**
Everything below is built, tested where testable without the VM files, and
ready to run the moment auth is arranged. Nothing has been pushed anywhere.

## The blocker — VM has no git auth (verified 2026-11-20 ~13:36 EST)

Checked on the Oracle VM (bannon-oracle-vm) in one SSH call:
- `git config --global --get credential.helper` → (not set)
- No `~/.git-credentials` file.
- `GIT_TERMINAL_PROMPT=0 git ls-remote https://github.com/mhvnsnt/Bannon.git HEAD`
  → `fatal: could not read Username` (same for WWE-2k-repo).
- `~/.ssh/` holds only `authorized_keys` — no GitHub key; SSH to
  git@github.com fails host-key verification.
- The 4 existing clones on the VM (bannon-push-vm, bannon-redeploy,
  bannon-capture/repo, ppp-visuals/repo) all use plain HTTPS remotes with
  no embedded credentials.

Per the brief, I did NOT improvise credential handling (no copying the PAT
to the VM, no runner-token reuse). **To unblock, the parent / Mars must
arrange ONE of:**
1. A GitHub PAT on the VM (Mars provides it via the Secure Vault; someone
   with VM access runs `git config --global credential.helper store` and
   stores it in `~/.git-credentials` — or sets it as the `GITHUB_TOKEN`
   env for the driver run). The PAT needs `repo` scope on both repos.
2. A GitHub SSH deploy key on the VM (keypair + public key added to both
   repos), with the driver URLs switched to `git@github.com:mhvnsnt/….git`.

Re-run the auth check after arranging it:
`GIT_TERMINAL_PROMPT=0 git ls-remote https://github.com/mhvnsnt/WWE-2k-repo.git HEAD`
must print a SHA (or, for the empty repo, exit 0 with no output — an empty
repo has no HEAD; use `git ls-remote <url>` and expect exit 0).

## What's ready (workdir ~/workspace/bannon-2k26-raw/)

| File | What it is |
|---|---|
| `push-2k26-raw.sh` | The driver. Runs on the VM. Batches, splits, hashes, commits (plumbing, blobless), pushes by SHA to both repos, prunes. Resumable. `bash -n` clean. |
| `reassemble.sh` / `reassemble.py` | Rebuild originals from pieces + SHA-256 verify. **Tested** on a synthetic fixture (both scripts, incl. missing-piece failure → exit 1). |
| `INVENTORY.md` | Full inventory: 8,656 includable files, 118.8 GB; 7 skipped sparse files; 2 skipped credential files. |
| `MANIFEST.bigfiles.tsv` | The 4 big files with known SHA-256s (3 verified; tarball computed at pre-flight). |
| `file-list-small.txt` | 8,652 small files (relative paths). |
| `file-list-small-sizes.tsv` | Same + sizes (driver input). |
| `file-list-big.txt` | The 4 big files + sizes. |
| `README.md` | WWE-2k-repo root README (also copied to `2k26-raw/README.md`). |
| `SPARSE_CHECKOUT.md` | Partial-clone / sparse-checkout guidance + CI checkout snippet. |
| `LANDING.md` | This file. |

**Verified without the VM files:**
- Batch packing: 58 batches, ≤2 GiB each; totals exact — 118,802,760,301 B,
  9,823 items (8,652 small + 1,171 pieces). Max batch 2,144,470,335 B.
- Reassembly scripts: byte-identical rebuild + hash verify; missing piece
  → clean skip + exit 1 (both scripts).
- Piece counts: fg-01 626, fg-02 282, fg-03 259, tarball 4 (99,000,000 B).

## Deploy + run (after auth is arranged)

```sh
# 1. Copy the workdir to the VM (from the Muse VM; absolute key path —
#    ~ inside rsync -e expands to /root):
rsync -a --chmod=Du+rwx,go+rx,Fu+rw,go+r -e "ssh -o ProxyCommand=\"nc -X connect -x 198.19.0.1:3128 %h %p\" -o IdentitiesOnly=yes -i /home/hatch/.ssh/id_ed25519" \
  ~/workspace/bannon-2k26-raw/ ubuntu@132.145.194.139:/home/ubuntu/2k26-raw-push/

# 2. Dry run first (builds + commits everything, pushes nothing):
cd /home/ubuntu/2k26-raw-push && DRY_RUN=1 ./push-2k26-raw.sh

# 3. Real run, detached (survives SSH disconnect; ~2–5 hours):
cd /home/ubuntu/2k26-raw-push && nohup ./push-2k26-raw.sh > driver.out 2>&1 &
# Follow it: tail -f /home/ubuntu/2k26-raw-push/push.log
```

## What the driver does

1. **Preflight**: disk + running-job gate; auth check (both repos);
   streaming SHA-256 of the 4 big files, verifying the 3 known hashes.
2. **Batch list**: 58 deterministic batches (2 GiB cap) from the file lists.
3. **WWE docs commit**: README + manifest + scripts directly to `main`
   (the one direct-to-main exception — the repo is empty).
4. **Per batch**: gate check → stage (hardlinks for small files, `dd`
   slices for pieces) → hash → cumulative MANIFEST.tsv + PIECES.sha256 →
   commit on WWE `muse/2k26-raw` (parent = remote tip, fetched blobless) →
   push by SHA → same for Bannon `muse/2k26-raw` (parent =
   `muse/web-upgrade` tip; batch 1 also carries the docs) → verify remote
   tips → delete stage → `git gc --prune=now`.
5. **Resume**: `done/batch-NNN.<repo>` markers; re-running skips finished
   batches. An idempotency guard checks the remote tip tree first.

## After the push — PRs (create these; the driver does not)

**WWE-2k-repo** — branch `muse/2k26-raw` → `main`:
> 2K26/2K25 raw files in ≤100 MB pieces — 9,823 files, 118.8 GB.
> Reassemble with 2k26-raw/reassemble.sh (SHA-256 verified via MANIFEST.tsv).
> Skipped: 7 sparse/incomplete files + 2 credential files (see INVENTORY.md).

**Bannon** — branch `muse/2k26-raw` → `muse/web-upgrade`:
> 2K26/2K25 raw files in ≤100 MB pieces under 2k26-raw/ — 9,823 files,
> 118.8 GB. Same content as WWE-2k-repo. Reassemble with
> 2k26-raw/reassemble.sh. Includes SPARSE_CHECKOUT.md — apply its
> actions/checkout snippet to the workflows before merge so runners don't
> pull 119 GB.

**No merges** without Mars's visual check (standing rule).

## Follow-ups after landing

1. **Bannon workflows**: add the `sparse-checkout` exclusion from
   SPARSE_CHECKOUT.md to every workflow's `actions/checkout` step BEFORE
   the raw branch merges. (The bannon-ci-switch clone is gone — swept —
   so re-list workflows from the repo at that point.)
2. **Verify the landing**: clone WWE-2k-repo blobless, sparse-checkout a
   sample (e.g. one bin's pieces), run `reassemble.sh`, confirm hashes.
3. **TeraBox**: separate lane (QR/rclone route) — do not duplicate here.
   Note: the TeraBox Remote Upload route is DEAD (feature removed Oct 2023).

## Risks

- **GitHub 100 GB per-repo hard limit.** Each repo receives ~118.8 GB.
  Pushes may start failing past ~100 GB. The driver stops cleanly after
  3 retries with a resumable state file. If the cap bites, the remaining
  ~19 GB needs a second repo or a decision from Mars. Do NOT work around
  a GitHub rejection.
- **Push flakiness at 2 GB.** Batches are capped at 2 GiB per push; lower
  `BATCH_BYTES` (env) if pushes fail repeatedly.
- **Disk.** VM had 11 GB free at 13:36 EST (PPP job finished, _work empty).
  Peak driver usage ≈ 2× batch size. The driver stops if free disk drops
  under 3 GiB. Never clear anything under a running job.
- **Execution-risk flag.** If it fires at the git/push step, STOP, keep
  the state file + log, and report — do not route around it.

## VM state at last check (2026-11-20 ~13:36 EST)

- Disk: 193 G total, 183 G used, **11 G free** (95%).
- PPP job: **none running**; both runner `_work` dirs 4.0 K (empty).
- git 2.43.0, split, sha256sum, git-lfs all present.
- git identity on VM: `muse-redeploy <redeploy@local>` (global; the driver
  sets its own repo-local identity and does not touch global config).
- Bins confirmed on disk with inventory sizes (fg-01/02/03 + setup.exe).
