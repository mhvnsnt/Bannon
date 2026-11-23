# AKI N64 Five — Move Library

Every moveset from the five AKI N64 wrestling games besides VPW2:
**WCW vs. nWo: World Tour, Virtual Pro Wrestling 64, WCW/nWo Revenge,
WWF WrestleMania 2000, WWF No Mercy** — extracted from the ROMs with the
same format VPW2 uses, in the same shape as `assets/moves/vpw2-koc2/`
(Bannon PR #165).

## Counts

| | |
|---|---|
| Wrestlers | 422 (World Tour 99, VPW64 99, Revenge 76, WM2000 58, No Mercy 90) |
| Move instances | 135,088 |
| Distinct moves | 9,890 |
| Named | 5,100 |
| Unnamed (clip only, never guessed) | 4,790 |
| Clip-linked (No Mercy NPY bank) | 1,132 |
| Clip gap (no NPY bank yet) | 8,758 |
| Playable in Bannon NOW (banked AKI clip) | 16 |
| Display-name collisions | **0** |

## Files

- `move_library.json` — the pooled library, one entry per distinct move.
- `source_clip_map.json` — per-move clip info (NPY path where banked,
  ROM anim file + frames + hash where not).
- `move_clip_map_additions.json` — 16 entries to merge into
  `assets/moves/move_clip_map.json`; each is verified by animation
  (same No Mercy anim file, or a byte-identical twin of a banked clip).
- `crossref.json` — per-wrestler index (422 wrestlers).
- `worldtour/`, `vpw64/`, `revenge/`, `wm2k/`, `nomercy/` — one JSON
  file per wrestler's moveset (distinct moves, slots listed).
- `gaps.md` — everything not done, with routes.

## How the moves were extracted

**No Mercy + WrestleMania 2000 — bit-packed movesets.** The moveset file
is an MSB-first bitstream decoded with the per-game tables in the ROM
(main bit-width table, wrestling/combo/shoot movegroup tables, master
move-mods). The decoder (`bitpack_decode.py`, written fresh for this
batch) was validated against VPW2 first: it reproduces the W2 lane's
decoded VPW2 movesets exactly — 14,118 moves × 6 fields, **0 mismatches**,
101/101 movesets, 0 invalid indices. Then it decoded WM2000 (58/63) and
No Mercy (90/99); the undecodable files are listed in `gaps.md`.

**World Tour + VPW64 + Revenge — plain movesets.** The early three games
do not use the bit-packed format: each moveset file is a plain array of
u16 animation offsets (610 slots for World Tour/VPW64, 763 for Revenge).
Animation file = first-move-anim-id + slot value. Verified against Marty
Monero's documented example: Kidman's Revenge moveset, slots 397 and 402,
both hold 2756, and 0x110B + 2756 = 0x1BCF (Shooting Star Press).

**Names.** No Mercy names come from the in-game menu files
(`moves-enriched.json`: 10,984/10,984 decoded moves join by damage index,
100%). WM2000 names come from the in-game AkiText files 0x95 (indices
0–1023) + 0x96 (1024–1701), indexed by damage index — verified on Stone
Cold Steve Austin's moveset (Stone Cold Stunner, Lou Thesz Press,
Austin Elbow Drop, Angry Stomp all present). The early three games carry
no move names in-game, so their moves are named by **byte-identical
twins**: an early-game animation whose bone stream (bytes 4+) is
byte-identical to a named No Mercy / WM2000 animation inherits that name.
Where no in-game twin exists, the VPWStudio community label on the twin
is used instead (marked as such; labels agree with in-game names 97.5%
where both exist). Anything with no named twin stays unnamed-with-clip —
the ROM anim file, frames, and hash are recorded, and no name is guessed.

**P1/P2 pairs.** A move has two halves — the attacker's clip (P1) and the
receiver's clip (P2). Where both halves were found for one move (same
name, same frame count), they are one library entry with `clip` + `recv`.
620 pairs merged.

## Naming

Mars's prefix scheme: a name is prefixed with its game
("No Mercy Elbow") when it appears in two or more of the five games, or
collides with the PR #165 (VPW2/KoC2) or Bannon name universes. Numbered
("No Mercy Elbow 2") only when the prefixed form still collides — that
happens when one game has two different animations under one name (e.g.
Revenge has 12 different anims labeled "Frog Splash"; only one is the
banked clip's twin). Recount: **0 collisions**.

## ROM sources (hashes verified)

| Game | ROM | SHA-256 |
|---|---|---|
| World Tour | WCW vs. nWo - World Tour (USA) (Rev-A).z64 | `3711c883…325d4d` |
| VPW64 | Virtual Pro Wrestling 64 (Japan).z64 | `8b7191ae…9fb88921` |
| Revenge | WCW-nWo Revenge (Unlocked).z64 | `fd9996c7…bf1fb` (see note) |
| WM2000 | WWF WrestleMania 2000 (U) (V1.2).z64 | `4dc9e536…676bc` |
| No Mercy | WWF No Mercy (USA) (Rev-A).z64 | `fc561fce…096cb` |
| VPW2 (reference) | Virtual Pro Wrestling 2 - Oudou Keishou (Japan).z64 | `358e9a34…87e52` |

Full hashes are in the extraction workdir
(`bannon-tier0-moves/aki-n64-five/`). Note: the Revenge ROM is the
"Unlocked" build, not the clean retail hash — its file table and
animations parse identically, and the movesets match the documented
format (Kidman check passes), but a clean-ROM re-verification is owed
(see `gaps.md`). The WM2000 ROM is V1.2; the format constants match it
(file table parses clean, 58/58 decoded movesets clean).

## Clip status

- **No Mercy (1,132 linked):** clips exist as NPYs in the western-heart
  bank (`teardown/wwf-no-mercy/animations/clips/anim_XXXX.npy`, 5,787
  files). Convert with `tools/aki/aki_to_bannon.py` to play in-engine.
- **The other four games (8,758 gap):** the clip data exists in the ROM
  (anim file + frames + hash recorded here) but has no NPY bank yet.
  Route: run the AKI animation reader over the ROM (same 4 B header +
  98 B frames format as No Mercy) and bank the NPYs the same way.

## Tools (extraction workdir, not in this PR)

`bannon-tier0-moves/aki-n64-five/`: `aki_extract.py` (file-table reader
+ LZSS + animation manifests), `bitpack_decode.py` (bit-packed moveset
decoder), `akitext_decode.py` (AkiText strings), `twin_match.py`
(byte-identical twin naming), `assemble_library.py` +
`pool_library.py` + `phase3_outputs.py` (this library). All written
fresh for this batch from the documented formats; VPWStudio was
read-only reference (file tables + table offsets), never run.
