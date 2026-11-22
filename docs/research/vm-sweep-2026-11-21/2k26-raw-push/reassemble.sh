#!/bin/sh
# reassemble.sh — rebuild the original 2K files from the ≤100 MB pieces in this repo.
#
# Usage:
#   cd 2k26-raw && ./reassemble.sh [MANIFEST.tsv] [DESTDIR]
#
# MANIFEST.tsv defaults to ./MANIFEST.tsv; DESTDIR defaults to ./reassembled.
# Every rebuilt file is verified against its SHA-256 in the manifest.
# Whole (unsplit) files are copied and verified too, so DESTDIR ends up with the
# complete original tree.
#
# Requires: cat, mkdir, sha256sum (or shasum -a 256 on macOS).
set -eu

MANIFEST="${1:-MANIFEST.tsv}"
DEST="${2:-reassembled}"
HERE="$(cd "$(dirname "$0")" && pwd)"

if [ ! -f "$MANIFEST" ]; then
  echo "manifest not found: $MANIFEST" >&2
  exit 1
fi

# Pick a SHA-256 tool.
if command -v sha256sum >/dev/null 2>&1; then
  SHA256="sha256sum"
elif command -v shasum >/dev/null 2>&1; then
  SHA256="shasum -a 256"
else
  echo "need sha256sum or shasum" >&2
  exit 1
fi

ok=0
fail=0
skipped=0

# Manifest columns (tab-separated):
#   relative_path | size_bytes | sha256 | piece_count | piece_size_bytes
# Lines starting with '#' and blank lines are ignored.
while IFS="$(printf '\t')" read -r path size sha pieces _piecesize || [ -n "$path" ]; do
  case "$path" in
    ''|'#'*) continue ;;
  esac
  out="$DEST/$path"
  mkdir -p "$(dirname "$out")"
  if [ "$pieces" -gt 1 ]; then
    # Split file: concatenate pieces .part000 … in numeric order.
    i=0
    missing=0
    : > "$out.tmp"
    while [ "$i" -lt "$pieces" ]; do
      part="$(printf '%s.part%03d' "$path" "$i")"
      if [ ! -f "$HERE/$part" ]; then
        echo "MISSING piece: $part (skipping $path)" >&2
        missing=1
        break
      fi
      cat "$HERE/$part" >> "$out.tmp"
      i=$((i + 1))
    done
    if [ "$missing" -eq 1 ]; then
      rm -f "$out.tmp"
      skipped=$((skipped + 1))
      continue
    fi
    mv "$out.tmp" "$out"
  else
    # Whole file: copy from the repo tree.
    if [ ! -f "$HERE/$path" ]; then
      echo "MISSING file: $path" >&2
      skipped=$((skipped + 1))
      continue
    fi
    cp "$HERE/$path" "$out"
  fi
  got="$($SHA256 "$out" | awk '{print $1}')"
  if [ "$got" = "$sha" ]; then
    ok=$((ok + 1))
  else
    echo "HASH MISMATCH: $path (want $sha, got $got)" >&2
    fail=$((fail + 1))
  fi
done < "$MANIFEST"

echo "reassembled OK: $ok, failed: $fail, skipped (missing pieces): $skipped"
[ "$fail" -eq 0 ] && [ "$skipped" -eq 0 ]
