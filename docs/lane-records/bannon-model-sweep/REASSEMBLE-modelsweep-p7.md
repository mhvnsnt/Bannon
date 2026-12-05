# Reassembly — bannon-model-sweep (full-sweep Lane 4, batch `modelsweep-p7`)

Files over 2000000 bytes were split into 2000000-byte pieces named `<original>.partNNN` (zero-padded, `part000` first), following the WWE-2k-repo split convention. Concatenating the pieces in numeric order reproduces the original byte-for-byte.

```sh
cat <name>.part* > <name>   # then verify against MANIFEST-modelsweep-p7.tsv
sha256sum -c <(awk -F'\t' 'NR>1 {print $3"  "substr($1,19)}' MANIFEST-modelsweep-p7.tsv)
```

Files with `parts` = 1 in MANIFEST-modelsweep-p7.tsv were landed whole. Piece SHA-256s are in PIECES-modelsweep-p7.sha256. Original SHA-256s in MANIFEST-modelsweep-p7.tsv.
Note: a `.git` path component inside a nested repo is renamed to `_git` in the repo path (GitHub rejects `.git` components); the file content is unchanged.
