# Reassembly — 2k26-preextracted-hunt (disk-clear Lane A, batch `batch3`)

Files over 20000000 bytes were split into 20000000-byte pieces named `<original>.partNNN` (zero-padded, `part000` first), following the WWE-2k-repo split convention. Concatenating the pieces in numeric order reproduces the original byte-for-byte.

```sh
cat <name>.part* > <name>   # then verify against MANIFEST-batch3.tsv
sha256sum -c <(awk -F'\t' 'NR>1 {print $3"  "substr($1,19)}' MANIFEST-batch3.tsv)
```

Files with `parts` = 1 in MANIFEST-batch3.tsv were landed whole. Piece SHA-256s are in PIECES-batch3.sha256. Original SHA-256s in MANIFEST-batch3.tsv.
Note: a `.git` path component inside a nested repo is renamed to `_git` in the repo path (GitHub rejects `.git` components); the file content is unchanged.
