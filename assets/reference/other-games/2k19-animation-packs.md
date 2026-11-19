# WWE 2K19 Animation Packs — NOT downloaded, on GitHub Release

**Status: secured, not staged.** The two packs live as release assets on the
private `mhvnsnt/wrestling-game` repo (285 MB combined). They were NOT copied
into staging because they are raw Yukes PAC containers that need the PAC
unpack toolchain — and that toolchain (`tools/wwe/pac_unpack.py`, referenced
in `wwe2k19/PULL.md`) is **missing from every mhvnsnt repo** (verified
2026-11-19 via code search: zero hits for `pac_unpack`, `yuke_bpe`, `HSPC`).
Until the unpacker is re-ported from WrestleMINUS or recovered, these packs
are opaque. The wiring lane should NOT try to wire them before the tooling
lane lands the unpacker + YANM decode.

## Release

https://github.com/mhvnsnt/wrestling-game/releases/tag/wwe2k19-animation-packs-v1

| Asset | Size | Contents |
|---|---|---|
| `wwe2k19-moves-pack.tar.gz` | 117.6 MB (123,317,410 bytes) | Ported Moves & Animations (2K15–2K20): 34 motion PACs (`_mpc.pac` + `_param.pac` pairs, numbered 16, 33, 34, 37, 40, 42, 45, 50–60…), `pac/ingame/` patches, `pac/root/` createmode PACs, `pac/audio/attr/` entrance themes. 66 files. |
| `wwe2k19-entrance-pack.tar.gz` | 167.0 MB (175,112,192 bytes) | Ported Entrance & Victory Motions (2K20+): **445 wrestler-named entrance motion PACs** (Undertaker, Stone Cold Steve Austin, The Rock, Triple H, Brock Lesnar, John Cena, AJ Styles, Daniel Bryan, Kane, Jeff Hardy, Ultimate Warrior, Ken Shamrock, …), 54 gimmick PACs, entrance props, `mods/SuperString/` string_win.pac (~140 more entrance names). 924 files. |

Catalog doc (staged): `notes/wwe-2k/` has the acquisition docs; the pack
catalog is `wrestling-game/teardown/wwe-2k19-animation-packs/ANIMATION-CATALOG.md`.

## Sources (Archive.org, verified 2026-10-13/14)

- `wwe-2k19-ported-moves-animations-pack` — `Ported moves mod pack from 2k15-2k20.zip`
- `wwe-2k19-ported-entrance-victory-motions-pack` — `Ported entrance and victory motions from 2k20 and previous games.zip`

## Also on wrestling-game releases (same repo)

| Release | Asset | Size | Note |
|---|---|---|---|
| `wwe2k14-dlcs-v1` | `WWE.2K14.DLCS.zip` | 42.6 MB | 12 PS3 DLC unlock PKGs + RAPs (3.7 MB each — unlock stubs, NOT full character data; the wrestlers shipped on the 2K14 disc). Needs the full 2K14 game + PS3 toolchain to use. Catalog staged at `notes/wwe-2k/WWE2K14-DLC-CATALOG.md`. |
| `wrestling-moves-local-20261023` | `wrestling-moves-local-20261023.tar.gz` | 26.2 MB | Local wrestling-moves bundle (2026-10-23). Likely overlaps `wrestling-moves-fbx/` (the 6 FBX moves staged here); verify before downloading — do not pull twice. |

## What wires when the tooling exists

- 34 motion PACs → YANM decode → Bannon `assets/moves/clips/*.json`
  (same clip-JSON format as the existing 973 clips) + entries in
  `assets/moves/bannon_move_library.json`.
- 445 entrance PACs → entrance/victory motion library (Bannon has no
  entrance-motion system yet — new system, needs a design decision).
- `pac/root/` createmode PACs → CAW part data (same family as the staged
  CNPC/CNCT files).

## Full games (NOT pulled — too big for this VM, TeraBox lane owns them)

See `notes/wwe-2k/WWE2K15-23-ACQUISITION.md`: 2K19 CSF 51 GB (priority 1),
2K15 CSF 33 GB, 2K23 84 GB, 2K18/17/16/20 — ~412 GB total. Owner owns every
2K game incl. 2K25/2K26 (authorization in `WWE2K-PULL-STATUS.md`), but
2K24–2K26 have no archival copies. Do NOT attempt full-game downloads on
this VM.
