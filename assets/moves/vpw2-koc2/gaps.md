# Gaps — VPW2 + KoC2 moves batch

Everything this batch does NOT wire yet, with the route for each. Nothing
here was silently dropped — every KoC2 entry in `move_library.json` carries
its gap + route inline.

## 1. KoC2 motion clips (955 moves) — the big gap

**State:** the motion data EXISTS — 16,660 MVS files in `kc2firemvs/`
(Lane-E KoC2 extraction), 8,205 distinct contents — but the bitstream format
has no public doc anywhere. The W2 lane's structural survey
(`MVS-FORMAT.md`, in `bannon-verify-and-complete/lanes/w2-jp-re/work/`)
found: byte 1 is very likely a frame/keyframe count (corr with file size
0.83); ~16 bytes/frame, far too small for dense per-frame joint data, so the
format is keyframed/sparse or delta-compressed; two header families
(0x00,0x02 dominant; 0x01,0x00 larger files); every file ends 0x00.

**Route:** disassemble the ELF `MotionBase` loader (xref at 0x1189B8), or a
known-plaintext attack on a known motion (e.g. an idle stance). Map motion
IDs to (wrestler, move) via file 01999's move-group table (255 groups x 4
motion IDs = 1,020 slots); the `MotionBase` chunk maps IDs to MVS file
indices. PRE-MADE PARTS FIRST was checked: kactusken's repo, bartlomiejduda's
KoC2 tool, Xentax, ResHax — no motion decoder exists publicly. Original RE
is the sanctioned from-scratch exception here (Mars, 2026-11-20). The
VPW2-vs-KoC2 animation side-by-side lane owns the motion comparison.

## 2. VPW2 finishers not in the movesets

Chono's STF, Misawa's Emerald Flowsion, Mutoh's Shining Wizard do not appear
as named moves in their VPW2 decoded movesets — 42 of 44 KoC2 finishers are
absent from the VPW2 named sets. The designated finisher almost certainly
lives in the per-wrestler params data (fields f37–f40 are 12-bit
move-index-like values, ranges to 2819), decoded as raw fields
(`decoded_params.json`) but not yet mapped to move names. The VPW2
"special grapple" moves in this batch are the closest available proxy
(`special_grapple_of` on library entries).

**Route:** map params f37–f40 to move names via the VPW2 decomp code, or
OSR/Impact Zone text movesets (only 5 of the 47 available so far).

## 3. The 3 Pancrase guys have no KoC2 moveset

Masakatsu Funaki, Minoru Suzuki, Yoshiki Takahashi have VPW2 movesets but NO
KoC2 moveset — the whole Pancrase roster was cut late in KoC2's development
(kactusken `HIDDEN_CONTENT.md`). Their VPW2 moves ARE in this batch; there
is nothing on the KoC2 side to wire. (CAREFUL: Masakatsu Funaki the Pancrase
fighter is NOT Shoichi Funaki the WWE wrestler.)

**Route:** research/pull their movesets from other games they're in (Fire
Pro, KoC1 Red/Green Pancrase disc) or build from the pooled move library —
a separate lane owns this (see MOVESET EDITOR note in MEMORY.md).

## 4. Real-but-unnamed VPW2 moves (193)

193 VPW2 moves are real assigned moves with animations but no name in any
label source (14 distinct anims, menu items 55/68 — strike/counter slots
between Counter Kick Special / Strong Striking and Sitting Strike / Ducking
Strike). 93 of the 193 belong to the 47 wrestlers here. They can't be
library entries without names, so they're counted, not wired. (Another 3,353
VPW2 slots are EMPTY — mod_value 0, no animation — unassigned, not missing.)

**Route:** W2 `move_anim_labels.json` (734 unlabeled anims, 208 named) +
the VPW2 decomp; name them from the animation + menu context.

## 5. KoC2 variant movesets

Only variant 0 (default) is wired. 24 of the 44 have alternate versions with
DIFFERENT movesets (e.g. Chono's Natsuotoko version, Sasaki's 4 versions).
The data is in hand (rosterdb has all variants) — comparison + wiring is a
follow-up, not new decoding. Each per-wrestler file notes how many of its
versions differ.

## 6. The other 108 KoC2 wrestlers

KoC2 has 155 wrestlers; this batch covers the 47 who also appear in VPW2.
The other 108 wrestlers' movesets are decodable from the same rosterdb
source (no new RE) — a follow-up PR using the same ingest script. The full
KoC2 move list is 3,022 moves; this batch wires the 955 distinct names the
47 use.

## 7. VPW2 per-wrestler files live in PR #128

This batch deliberately does NOT duplicate PR #128's 98 per-wrestler VPW2
moveset files. If PR #128 stalls, the VPW2 side of this batch (library +
clip links) still stands on its own; the per-wrestler VPW2 assignments can
be regenerated from `decoded_movesets.json` with the same script pattern.
