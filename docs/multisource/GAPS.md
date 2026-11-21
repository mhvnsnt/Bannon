# Multi-source gaps — every gap, its route, and what blocks it

Lane F, 2026-11-19. Companion to `MULTISOURCE-INDEX.md` and
`assets/multisource/multisource-index.json`. A gap means: the wrestler IS
in the game, but the model / moveset / parts are NOT in any repo yet.

## Priority order (most wrestlers unlocked first)

1. **VPW2 bit-packed moveset/params parser** — unlocks decoded
   moveset work for 23 wrestlers. The raw binaries + toki1.json HAVE
   landed (western-heart `muse/jp-sourcing` `9a653e5b`, 23,306 files),
   so the push is done — what does not exist yet is the parser
   (VPWStudio has the BitPacking tables; nobody has written the
   decoder). Blocked on: the parser.
2. **VPW2 body-part selection table** — unlocks full-body VPW2 models for
   23 wrestlers (heads are done). Route: game-code RE (the table lives in
   VPW2 code VPWStudio does not document). Blocked on: an RE pass.
3. **KoC2 file 02010 + .mdl** — unlocks models + movesets + parts for 14
   wrestlers. Route: RE on the 32-byte record layout (02010) and .mdl
   vertex/face/bone layout (western-heart `muse/koc2` TEARDOWN.md §9).
   Blocked on: RE work; KoC2 binaries (~2.7 GB) live in the lane workdir
   only — needs a decision on where binaries live (git-lfs, a release,
   or the Oracle VM).
4. **2K19 per-wrestler batches** — unlocks the newest in-repo-able
   model + moveset for Big Show and Vader. Route: more PAC batches via
   `tools/wwe/pac_unpack.py` (PR #1763, merged). Steam app 817130, depot
   817131 (owner license — already used for batch 1). Blocked on: a
   batch run + identifying per-wrestler ch/ files (batch 1's ch10002 /
   ch10102 are unidentified hash IDs).
5. **WMXIX slot identification** — unlocks Big Show's XIX model (already
   extracted, just unidentified). Route: Mars looks at the 127 OBJs /
   renders and names Big Show's slot (WRESTLER-IDENTITY-MAP.md says
   exactly this: "needs owner visual ID"). Blocked on: Mars's eye.
   The wrestler→motion assignment table (for XIX movesets) is a separate
   open RE item (`.mpc` decoded, assignment not found).
6. **WCW/nWo Revenge** — unlocks Raven's first real model + moveset.
   Route: N64 ROM via archive.org + the AKI pipeline (same engine family
   as No Mercy/VPW2). Blocked on: a pull + extraction run.
7. **Wrestle Kingdom 1 + 2** — unlocks 14 wrestlers' Yuke's-era models +
   movesets (9 + 10, overlapping). Route: PS2 ISO via archive.org +
   Yuke's teardown (Day of Reckoning engine family; WMXIX YOBJ/YANM
   knowledge may transfer). Blocked on: a pull + teardown run.
8. **Toukon Retsuden 4** — 9 wrestlers. Route: PS1/Dreamcast disc via
   archive.org + Yuke's PS1-era teardown (new RE). Blocked on: a pull +
   teardown run.
9. **All Star Pro Wrestling I–III** — 7 confirmed (ASPW1) + more pending
   roster checks. Route: PS2 ISO via archive.org + Square PS2 teardown
   (new RE). ASPW1 per-wrestler movelists exist as public FAQ text
   (Jerrold Ng) — a usable reference while the binary route is open.
   Blocked on: a pull + teardown run; ASPW II/III full roster checks.
10. **Giant Gram 2000** — 6 confirmed AJPW wrestlers. Route: Dreamcast
    GD-ROM via archive.org + Sega teardown (new RE). Blocked on: a pull +
    teardown run.
11. **Fire Pro Workshop edits** — movesets + appearance parts for all 25
    (fan-made, not official). Route: Steam Workshop downloads (Mars
    OWNS Fire Pro Wrestling World on Steam, app 564230, so Workshop
    downloads are available) + the decompiled edit format
    (EditWrestlerData / WrestlerParam / PadDataSerializer in
    game-reverse-engineering). Blocked on: picking which community
    edits to pull (quality varies; they are fan works, not the games'
    own data).
12. **AEW Fight Forever** — Big Show (Paul Wight). Route: source the
    install from modding communities / repacks / file-sharing, anywhere
    — do NOT buy on Steam (app 1913210, not owned). Blocked on: getting
    the install + a Yuke's-engine extraction run.
13. **ECW Hardcore Revolution / Just Bring It / Road to WrestleMania**
    — Raven's remaining games. Routes: N64/PS/DC via archive.org
    (Acclaim engine, new RE); PS2 ISO via archive.org (Yuke's engine);
    GBA ROM via archive.org (2D sprites only — moveset data, no 3D
    model). Blocked on: pull + teardown runs. Lowest priority — Raven's
    Revenge route (6) covers his model first.

## Sourcing — do NOT buy anything on Steam; source from anywhere

Mars's rule (2026-11-19): he owns hundreds of games on Xbox/disc and the
files can't come off those, so get every game's files from wherever they
can be gotten (modding communities, repacks, file-sharing, archive.org).
Never treat a game as purchase-gated.

| Game | Wrestler | Steam app | Note |
|---|---|---|---|
| WWE 2K25 | Vader | 2878960 | $59.99 on Steam — do NOT buy; source the install from anywhere. |
| WWE 2K26 | Vader | 3717070 | $69.99 on Steam — do NOT buy; source the install from anywhere. Mars owns the Xbox copy only — Xbox cannot be extracted. |
| WWE 2K20 | Big Show | 1015500 | No price in the Steam API response — may be delisted; source from anywhere, do not buy. |
| AEW Fight Forever | Big Show | 1913210 | Not owned on Steam — do NOT buy; source the install from anywhere. |
| Fire Pro Wrestling World | all 25 (Workshop) | 564230 | Mars OWNS it on Steam — Workshop downloads are available. |

## Open RE items (no route exists yet — research work)

| Item | Affects | Pointer |
|---|---|---|
| AKI bit-packed moveset/params parser | VPW2 movesets (23) + No Mercy decoded move lists (25) | VPWStudio BitPacking tables + MasterMoveMods blobs in `teardown/virtual-pro-wrestling-2/moveset/` |
| VPW2 body-part selection table | VPW2 full-body models (23) | 1,589 unlabeled body-part models extracted; selection table in game code |
| KoC2 file 02010 32-byte record layout | KoC2 movesets + params (14) | western-heart `muse/koc2` TEARDOWN.md §9 |
| KoC2 .mdl geometry | KoC2 models + parts (14) | Same TEARDOWN §5/§9; community open problem since May 2026 |
| KoC2 MVS motion layout | KoC2 animations | Same TEARDOWN §9 |
| WMXIX wrestler→motion assignment | WMXIX movesets (Big Show) | `WMXIX-MPC-ASSIGNMENT-DECODE-2026-10-21.md` — .mpc decoded, assignment not found |
| WMXIX slot→wrestler identity | WMXIX models (Big Show) | `WRESTLER-IDENTITY-MAP.md` — needs Mars's visual ID, not RE |
| 2K19 per-wrestler file identification | 2K19 models + movesets (Big Show, Vader) | ch/ hash IDs; batch 1 pulled 2 unidentified ch dirs |
| 2K19 YOBJ→glTF + YANM decode | 2K19 models + motion | `teardown/wwe2k19/PULL.md` "Next" |

## Unverified presence (roster checks still to do)

- ASPW II full roster (only Kobashi + Misawa confirmed).
- ASPW III full roster (federations confirmed: NJPW, NOAH, ZERO-ONE,
  freelancers; no per-wrestler confirmation yet).
- Giant Gram 2000 full roster (6 confirmed; Izumida + Tenryu possible).
- Vader in WWE 2K20.
- Big Show (The Giant) + Vader in WCW/nWo Revenge.
- Big Show in WWF SmackDown! Just Bring It and WWF Road to WrestleMania.
- Hayabusa in ECW Hardcore Revolution.
- Earlier 2K titles (2K14–2K18) not roster-checked for Vader / Big Show.
- Toukon Retsuden 2/3 rosters (TR2 confirmed Kojima, Ohtani, Hashimoto,
  Chono, Tenzan from the FAQ; full check not done).

## Not gaps (checked, correctly absent)

- **Rumble Roses** — all-female fictional cast; none of the 25 appear.
- **Raven / Big Show in VPW2** — not in the roster; do not force a match.
- **Big Show in 2K25 / 2K26** — left WWE for AEW in 2021.
- **Raven in TNA iMPACT! (2008)** — not on the roster (checked).
- **Raven in WrestleMania XIX** — released January 2003, before the game.
- **No Mercy models/parts for the hidden 25** — the game simply does not
  have them; that is why VPW2 is the model source.
