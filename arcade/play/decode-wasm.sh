#!/bin/bash
# decode-wasm.sh — Render build step for the PS2 player static site.
#
# Play.wasm is a binary, and the GitHub connector can't push binary files,
# so it lives in the repo as three base64 text chunks (Play.wasm.b64.00/01/02).
# This script rebuilds the binary at build time. Run as the static site's
# buildCommand with the working directory set to the site root (arcade/):
#   bash play/decode-wasm.sh
#
# The SHA-256 check fails the build loudly if the chunks are ever corrupt
# or out of sync with the Play.js in this directory.
set -euo pipefail
cd "$(dirname "$0")/.."
cat play/Play.wasm.b64.* | base64 -d > play/Play.wasm
echo "fb6788e6baa1a7e7af90cb2b8395d91d34d0f2d38d1887610c45fc6e2b149edd  play/Play.wasm" | sha256sum -c -
ls -la play/Play.wasm
