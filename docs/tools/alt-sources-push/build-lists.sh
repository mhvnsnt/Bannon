#!/bin/bash
# build-lists.sh — build per-game file lists for push-alt-sources.sh.
# Runs ON the Oracle VM. For each game in /data/alt-sources, writes:
#   $HOME/alt-sources-push/<game>/file-list-small-sizes.tsv  (files ≤99 MB)
#   $HOME/alt-sources-push/<game>/MANIFEST.bigfiles.tsv      (files >99 MB, SHA-256 + pieces)
# Also runs a filename credential scan per game — any hit stops that game.
set -u
SRC_BASE="/data/alt-sources"
WORK_BASE="$HOME/alt-sources-push"
PIECE_BYTES=99000000
GAMES="wwe2k22 overgrowth firepro wwe2k19 gang-beasts trauma human-fall-flat wrestling-empire toribash red-faction-guerrilla"
for game in $GAMES; do
  src="$SRC_BASE/$game"
  work="$WORK_BASE/$game"
  mkdir -p "$work"
  if [ -f "$work/lists-built" ]; then echo "[$game] lists already built, skipping"; continue; fi
  [ -d "$src" ] || { echo "[$game] MISSING source dir $src, skipping"; continue; }
  echo "[$game] building lists from $src ..."
  ( cd "$src" && find . -type f -printf '%s\t%P\n' | sort -t'	' -k2 ) > "$work/all-files.tsv"
  : > "$work/file-list-small-sizes.tsv"
  : > "$work/MANIFEST.bigfiles.tsv"
  nsmall=0; nbig=0
  while IFS="$(printf '\t')" read -r size rel; do
    if [ "$size" -le "$PIECE_BYTES" ]; then
      printf '%s\t%s\n' "$size" "$rel" >> "$work/file-list-small-sizes.tsv"
      nsmall=$((nsmall + 1))
    else
      pieces=$(( (size + PIECE_BYTES - 1) / PIECE_BYTES ))
      sha="$(sha256sum "$src/$rel" | awk '{print $1}')"
      printf '%s\t%s\t%s\t%s\t%s\n' "$rel" "$size" "$sha" "$pieces" "$PIECE_BYTES" \
        >> "$work/MANIFEST.bigfiles.tsv"
      nbig=$((nbig + 1))
      echo "  big: $rel ($size B, $pieces pieces)"
    fi
  done < "$work/all-files.tsv"
  if [ -f "$work/credential-scan-reviewed" ]; then
    echo "[$game] credential scan previously reviewed ($work/credential-scan-reviewed), skipping"
  elif grep -iE 'passw|token|secret|cookie|credential|\.pem$|\.key$|private' "$work/all-files.tsv" \
      | grep -viE '\.(tga|png|jpg|jpeg|gif|bmp|dds|tif|webp|wav|mp3|ogg|flac|mp4|avi|mkv|mov|zip|rar|7z|gz|bz2|xz|bin|exe|dll|so|dat|pak|wad|iso|rvz|chd|nsp|xci|img|vpk|bik|usm|bk2|fmod|bnk|wem|pck|arc|cpk)$' > "$work/credential-scan-hits.txt"; then
    if [ -s "$work/credential-scan-hits.txt" ]; then
      echo "[$game] CREDENTIAL-LIKE FILENAMES FOUND — review $work/credential-scan-hits.txt; lists NOT marked built"
      cat "$work/credential-scan-hits.txt"
      continue
    fi
  fi
  echo "[$game] done: $nsmall small, $nbig big"
  touch "$work/lists-built"
done
echo "ALL LISTS DONE"
