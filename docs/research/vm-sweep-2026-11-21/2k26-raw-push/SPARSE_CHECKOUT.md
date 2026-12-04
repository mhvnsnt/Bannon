# Sparse checkout / partial clone — read this before cloning

The `2k26-raw/` directory holds ~119 GB of raw 2K26/2K25 files in ≤100 MB
pieces. A plain `git clone` of a repo containing it downloads all 119 GB.
Use a partial clone + sparse checkout so you only fetch what you need.

## Clone Bannon WITHOUT the raw files (the normal case)

```sh
git clone --filter=blob:none --sparse https://github.com/mhvnsnt/Bannon.git
cd Bannon
git sparse-checkout set --cone --skip-checks
# Cone mode with no patterns = everything EXCEPT nothing; instead exclude
# the raw dir explicitly with non-cone mode:
git sparse-checkout set --no-cone '/*' '!2k26-raw/'
git checkout muse/web-upgrade   # or main
```

That fetches commits + trees only, and checks out everything except
`2k26-raw/`. The working tree stays small; blobs download on demand if a
tool asks for them.

## An existing clone — drop the raw files from the checkout

```sh
cd Bannon
git sparse-checkout set --no-cone '/*' '!2k26-raw/'
git read-tree -mu HEAD
git reflog expire --expire=now --all
git gc --prune=now
```

## CI — GitHub Actions checkout (self-hosted runners)

Every Bannon workflow that checks out the repo must exclude `2k26-raw/`,
or the runner's `_work` dir fills the VM disk on the next job. Add to each
`actions/checkout` step (v4):

```yaml
- uses: actions/checkout@v4
  with:
    fetch-depth: 1
    fetch-tags: false
    sparse-checkout: |
      /*
      !2k26-raw
    sparse-checkout-cone-mode: false
```

Apply to ALL Bannon workflows (including the light workflows on the
self-hosted runner) before the `muse/2k26-raw` branch merges. The workflows
that only need docs/scripts can narrow the patterns further.

## WWE-2k-repo — the whole repo IS the raw files

```sh
# Metadata only (no file contents):
git clone --filter=blob:none https://github.com/mhvnsnt/WWE-2k-repo.git
cd WWE-2k-repo
# Then fetch just what you need, e.g. one game's bins:
git sparse-checkout set --no-cone '2k26-raw/downloads/2k26fg/*'
git checkout main
```

Or download individual pieces from the GitHub web UI / API without cloning
at all. Reassemble with `2k26-raw/reassemble.sh` (or `reassemble.py`).

## When you DO need the raw files

```sh
git clone https://github.com/mhvnsnt/WWE-2k-repo.git   # full 119 GB download
cd WWE-2k-repo/2k26-raw
./reassemble.sh        # rebuilds originals into ./reassembled, SHA-256 verified
```

## Rules for lanes and automation

- Never run a full (unfiltered) clone of Bannon or WWE-2k-repo on the
  Oracle VM — the disk cannot hold it.
- Never `git add -A` / `git commit -a` in a tree containing `2k26-raw/`
  unless the task is the raw-files landing itself.
- Never check out `2k26-raw/` on a runner. If a job needs a raw file, fetch
  that one path with a blobless partial clone + sparse checkout.
