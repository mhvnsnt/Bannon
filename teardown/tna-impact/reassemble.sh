#!/bin/sh
# reassemble.sh — rebuild tna-impact-ps2.rar from the ≤100 MB pieces in this repo.
#
# Usage:
#   cd teardown/tna-impact && ./reassemble.sh [MANIFEST.tsv] [DESTDIR]
#
# MANIFEST.tsv defaults to ./MANIFEST.tsv; DESTDIR defaults to ./reassembled.
# The rebuilt file is verified against its SHA-256 in the manifest.
# Requires: cat, mkdir, sha256sum (or shasum -a 256 on macOS).
set -eu

MANIFEST="${1:-MANIFEST.tsv}"
DEST="${2:-reassembled}"

if [ ! -f "$MANIFEST" ]; then
  echo "manifest not found: $MANIFEST" >&2
  exit 1
fi

if command -v sha256sum >/dev/null 2>&1; then
  SHA256="sha256sum"
elif command -v shasum >/dev/null 2>&1; then
  SHA256="shasum -a 256"
else
  echo "need sha256sum or shasum" >&2
  exit 1
fi

mkdir -p "$DEST"

# Manifest columns (tab-separated):
#   relative_path | size_bytes | sha256 | piece_count | piece_size_bytes
# Lines starting with '#' and blank lines are ignored.
ok=0
fail=0
while IFS="$(printf '\t')" read -r rel size sha pieces _psz || [ -n "$rel" ]; do
  case "$rel" in ''|\#*) continue;; esac
  base=$(basename "$rel")
  out="$DEST/$base"
  # Pieces live alongside this script: <file>.part000 .. <file>.partNNN
  n=0
  : > "$out"
  while [ "$n" -lt "$pieces" ]; do
    part=$(printf "%s.part%03d" "$base" "$n")
    if [ ! -f "$part" ]; then
      echo "MISSING piece: $part — skipping $base" >&2
      rm -f "$out"
      fail=$((fail + 1))
      n="$pieces"
      continue
    fi
    cat "$part" >> "$out"
    n=$((n + 1))
  done
  [ -f "$out" ] || continue
  got=$($SHA256 "$out" | awk '{print $1}')
  if [ "$got" = "$sha" ]; then
    echo "OK   $base ($size B)"
    ok=$((ok + 1))
  else
    echo "FAIL $base: got $got want $sha" >&2
    fail=$((fail + 1))
  fi
done < "$MANIFEST"

echo "reassembled: $ok ok, $fail failed"
[ "$fail" -eq 0 ]
