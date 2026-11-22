#!/bin/bash
# pull-emulatorjs.sh — fetch the official EmulatorJS release and stage it for
# the Universal Console. Run on the server (or anywhere with curl + 7z).
#
# Usage: ./pull-emulatorjs.sh [target-dir]
#   target-dir defaults to /var/www/arcade/emulatorjs (the live console path).
#   The script downloads the release .7z, verifies its SHA-256, and extracts
#   the data/ directory into <target-dir>/data/.
#
# Source: github.com/EmulatorJS/EmulatorJS, release v4.2.3 (2025-07-05).
# The binaries live on the server only — never commit them to the repo.
set -euo pipefail

VERSION="4.2.3"
URL="https://github.com/EmulatorJS/EmulatorJS/releases/download/v${VERSION}/${VERSION}.7z"
SHA256="07d451bc06fa3ad04ab30d9b94eb63ac34ad0babee52d60357b002bde8f3850b"
EXPECTED_SIZE=303554683
TARGET="${1:-/var/www/arcade/emulatorjs}"

WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

echo "Downloading EmulatorJS v${VERSION} ..."
curl -sSL -o "$WORK/emulatorjs-${VERSION}.7z" "$URL"

SIZE="$(stat -c%s "$WORK/emulatorjs-${VERSION}.7z")"
if [ "$SIZE" != "$EXPECTED_SIZE" ]; then
  echo "SIZE MISMATCH: got $SIZE, expected $EXPECTED_SIZE" >&2
  exit 1
fi
echo "$SHA256  $WORK/emulatorjs-${VERSION}.7z" | sha256sum -c -
echo "Size + SHA-256 verified."

echo "Extracting data/ to ${TARGET}/data/ ..."
mkdir -p "$TARGET"
7z x -o"$WORK/extract" "$WORK/emulatorjs-${VERSION}.7z" -y >/dev/null
rm -rf "${TARGET}/data"
cp -a "$WORK/extract/data" "$TARGET/data"
chmod -R a+rX "$TARGET/data"

echo "Done. Version: $(cat "$TARGET/data/version.json" | grep '"version"')"
echo "Cores staged: $(ls "$TARGET/data/cores" | grep -c 'wasm.data') core files."
