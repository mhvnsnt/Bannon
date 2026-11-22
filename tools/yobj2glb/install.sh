#!/bin/sh
# Build the ooz (Oodle Kraken) helper from source.
#
# The WWE 2K .pac files compress some entries with Oodle Kraken (OODL
# chunks). ooz (github.com/zao/ooz) is a clean-room, open-source
# reimplementation of the Kraken decoder. pac_unpack.py works without it
# for everything except OODL chunks; with no ooz present those chunks are
# reported as errors instead of crashing the run.
#
# This script clones zao/ooz (with its simde submodule — the build fails
# without it: simde/x86/sse2.h not found), configures with CMake, and
# builds liblibooz.so + the `ooz` CLI into ooz/build/, where
# oodle_krk.py looks for them. Re-running is safe (idempotent).
#
# Requirements: git, cmake, a C++17 compiler. ~5 minutes on a loaded VM.
# (Written by the wave-3b lane 2026-11-21 — the JBOY README referenced
# this script but it was never landed on the branch.)
set -e
HERE=$(dirname "$0")
cd "$HERE"

if [ ! -d ooz ]; then
  git clone --depth 1 https://github.com/zao/ooz.git ooz
fi
cd ooz
# simde is a submodule; the build fails without its headers.
git submodule update --init --recursive
cmake -S . -B build -DOOZ_BUILD_BUN=OFF -DOOZ_BUILD_VALIDATE=OFF \
  -DCMAKE_BUILD_TYPE=Release
cmake --build build -j2
ls -la build/liblibooz.so build/ooz
