# Gaps — AKI N64 Five

Everything not done in this batch, with the route for each.

## Undecoded movesets

- **WM2000: 5 files (182 bytes each)** — "Ali Singh?", "Gillberg?", and
  three unnamed. They do not match any shipped movegroup table
  (wrestling needs 179–180 B, combo 178–179 B, shoot 117–118 B);
  force-decoding as wrestling gives 4–7 invalid indices plus nonzero
  trailing bits. Likely cut wrestlers from an earlier revision's table.
  Route: find the earlier revision's movegroup tables (or the V1.0/V1.1
  ROM) and decode against those.
- **No Mercy: 3 "old" files (178 bytes)** — "(old 0607?)", "(old 0802?)",
  "(old 0903?)". Real data, but 178 B matches no shipped No Mercy style
  (wrestling 184 B, combo 185 B). Leftover from an earlier build.
  Route: same as above — the earlier build's tables.
- **No Mercy: 3 "(Empty?)" files (177 bytes)** — only 2 nonzero bytes
  each. Effectively empty slots; nothing to decode.
- **No Mercy: 3 "[VPW2 leftover]" edit movesets** — byte-identical to
  VPW2's three edit-mode movesets (verified by hex). Already covered by
  the VPW2 extraction; not No Mercy data.

## Unnamed moves (4,790 distinct)

- **World Tour: 1,524 / VPW64: 2,482 / Revenge: 637** moveset-played
  animations have no byte-identical named twin in No Mercy or WM2000.
  The clip (ROM anim file + frames + hash) is recorded; the name is not
  guessed. Route: motion-similarity matching (Marty Monero's "likely"
  tier — compare poses with position/facing removed, other hand
  mirrored, time stretched; 87.2% accurate on his test set). That is a
  follow-up lane, not this batch.
- **"Rolling Hangover" (71 Revenge anims):** the VPWStudio label
  "[Flying Attack to Laying Opponent] Rolling Hangover" is applied to
  71 distinct diving-attack anims. They are numbered per the naming
  scheme, but the label is generic — those 71 anims are not all one
  move. Same pattern for "Taunt 076" (54) and other label families.
  Route: motion-similarity matching or hand review against footage.
- **"Unused Move" labels:** demoted to unnamed (the label is a
  placeholder for unused master-move slots, not a name).

## Clips not banked (8,758 gap)

World Tour, VPW64, Revenge, and WM2000 have no NPY animation bank yet.
Route: run the AKI animation reader (4 B header + 98 B frames, same as
No Mercy — see `no-mercy-reextract/full-rom/tools/anim_extract.py`) over
each ROM's animation files and bank the NPYs under
`teardown/<game>/animations/clips/`. The anim file IDs, frame counts,
and bone-stream hashes are all in `source_clip_map.json`.

## No finishers / signatures mapped

`finisher_of`, `signature_of`, and `special_grapple_of` are empty for
every move in this batch. In VPW2 the finishers live in params fields
f37–f40 (unmapped); the equivalent params fields for these five games
were not decoded here. Route: decode the params files (30 B for
WM2000/VPW2-style, 32 B for No Mercy, 32/40/64 B for the early games)
and map the finisher/signature slots.

## Revenge ROM is the "Unlocked" build

The local Revenge ROM hashes to `fd9996c7…` (Unlocked), not the clean
retail `66c137d3…`. Its file table, animations, and movesets all parse
per the documented format (Kidman check passes), and the unlocked build
differs from retail mainly in wrestler availability — but the movesets
have not been diffed against a clean ROM. Route: source the clean
Revenge ROM and re-run the extraction; diff the moveset files.

## WM2000 categories: item 17 has no name

The WM2000 category table (AkiText 0x99) has an empty string at index
17. Moves in menu item 17 get category "Unknown". Route: check the
V1.0/V1.1 ROMs or the Japanese WM2000 (0x99 equivalent) for the missing
label.

## WM2000 damage: only 3 fields decoded

WM2000 damage records (32 B) share VPW2's layout for damage (byte 6),
spirit gain (byte 7), and spirit drain (byte 8) — verified against
VPW2's decoded values and the Stunner (damage 40). The remaining fields
(attack/defense params, body-part damage) were not mapped. Route: derive
them from VPW2's full decode the same way (compare decoded values
against raw record bytes).

## Early-game slot → category map is twin-derived

For World Tour / VPW64 / Revenge, categories come from the twin's
category (No Mercy menu label, WM2000 0x99, or FileTableDB label), not
from the early games' own menu layout — the early games have no
in-game category lists. Unnamed moves have no category. Route: derive
the early-game menu layout from the slot array structure (blocks of
slots that vary together across wrestlers) and map blocks to the AKI
menu order.
