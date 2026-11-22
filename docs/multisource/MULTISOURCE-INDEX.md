# Multi-source models + movesets + parts — Hidden 25

**The map for Mars's rule (2026-11-19):** for each wrestler, pull MODELS,
MOVESETS and PARTS from EVERY game they appear in. Multiple models per guy
(one per source game), multiple movesets per guy (one per source game), mix
and match freely — a model from one game + a moveset from another is fine.

**The machine-readable index is the source of truth:**
`assets/multisource/multisource-index.json` (25 wrestlers × 22 games, with
repo paths or gap + route for every model, moveset and parts entry).
This doc is the human-readable summary. The coordinator's
`CANONIZATION_LIST.md` reads its "what we got" columns from the index.

**Canon note:** pulled-in wrestlers do NOT keep their real names in Bannon —
they get custom canon names, bios, numerology + astrology. The canon fields
in the index are blank by design. Naming is Mars's call, list by list.

## What we already had vs. what this lane found

Mars's hunch was half right. We DID already have more movesets than No Mercy
alone — VPW2 carries raw movesets for 23 of the 25. But **no per-wrestler 2K
moveset exists yet for any of the 25**: the 2K work in the repos is a generic
move library + editor slots, not filled-in movesets for these guys. The
newest per-wrestler movesets available anywhere are 2K19 / 2K25 / 2K26 for
Big Show and Vader only — 2K19 is owned on Steam (app 817130); 2K25/2K26
are NOT to be bought on Steam, source the installs from anywhere.

Counts (25 wrestlers, 22 games tracked, 141 confirmed appearances):

| What | Count |
|---|---|
| No Mercy movesets (moveset + params, in repo) | 25/25 |
| VPW2 models (head triple verified on disk, in repo) | 23/25 |
| VPW2 movesets (raw bit-packed files; manifest + raw .bin files in repo, no parser yet) | 23/25 |
| VPW2 parts (4 costume slots each + ring attire + masks, in repo) | 23/25 |
| KoC2 roster presence (models + movesets + parts ALL gaps — .mdl + file 02010 RE open) | 14/25 |
| Per-wrestler 2K movesets | 0/25 |
| Wrestlers with a model in a repo today | 23/25 (Raven + Big Show have none yet) |
| Wrestlers with at least one moveset in a repo today | 25/25 |

Raven and Big Show are the two with no model anywhere in the repos yet:
neither is in VPW2. Raven's best model route is WCW/nWo Revenge (AKI N64 —
the same engine family as No Mercy/VPW2, so the extraction pipeline
transfers). Big Show's best model route is 2K19 (PAC toolchain already
merged) or WrestleMania XIX (127 OBJs in the repo, but his slot is
unidentified — needs Mars's eye).

## Coverage table

Columns are games (see key below). A cell names what is IN A REPO for that
wrestler from that game: `model`, `moveset`, `parts` (or combinations).
`GAP` = the wrestler is in the game but nothing is extracted yet.
`?` = presence unverified. `-` = not in the game.

| Wrestler | NM | VPW2 | KoC2 | WK1 | WK2 | TR4 | ASPW1 | ASPW2 | ASPW3 | GG2K | 2K19 | 2K20 | 2K25 | 2K26 | XIX | AEW | Rev | ECW | JBI | GBA | FPW | RR | Games |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Jun Izumida | moveset | model+moveset+parts | GAP | - | - | - | - | ? | ? | ? | - | - | - | - | - | - | - | - | - | - | GAP | - | 4 |
| Raven | moveset | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | GAP | GAP | GAP | GAP | GAP | - | 6 |
| Atsushi Onita | moveset | model+moveset+parts | - | - | GAP | GAP | - | ? | ? | - | - | - | - | - | - | - | - | - | - | - | GAP | - | 5 |
| Jinsei Shinzaki | moveset | model+moveset+parts | - | - | - | - | - | ? | ? | - | - | - | - | - | - | - | - | - | - | - | GAP | - | 3 |
| Hiroyoshi Tenzan | moveset | model+moveset+parts | GAP | GAP | GAP | GAP | GAP | ? | ? | - | - | - | - | - | - | - | - | - | - | - | GAP | - | 8 |
| Genichiro Tenryu | moveset | model+moveset+parts | GAP | GAP | GAP | GAP | - | ? | ? | ? | - | - | - | - | - | - | - | - | - | - | GAP | - | 7 |
| Big Show | moveset | - | - | - | - | - | - | - | - | - | parts | GAP | - | - | model+parts | GAP | ? | - | ? | ? | GAP | - | 6 |
| Jun Akiyama | moveset | model+moveset+parts | GAP | GAP | - | - | - | ? | ? | GAP | - | - | - | - | - | - | - | - | - | - | GAP | - | 6 |
| Akira Taue | moveset | model+moveset+parts | GAP | GAP | - | - | - | ? | ? | GAP | - | - | - | - | - | - | - | - | - | - | GAP | - | 6 |
| Bruiser Brody | moveset | model+moveset+parts | - | - | - | - | - | ? | - | - | - | - | - | - | - | - | - | - | - | - | GAP | - | 3 |
| Vader | moveset | model+moveset+parts | - | - | GAP | - | - | ? | ? | GAP | parts | ? | GAP | GAP | - | - | ? | - | - | - | GAP | - | 8 |
| Kenta Kobashi | moveset | model+moveset+parts | GAP | GAP | - | - | - | GAP | ? | GAP | - | - | - | - | - | - | - | - | - | - | GAP | - | 7 |
| Mitsuharu Misawa | moveset | model+moveset+parts | GAP | GAP | - | - | - | GAP | ? | GAP | - | - | - | - | - | - | - | - | - | - | GAP | - | 7 |
| Satoshi Kojima | moveset | model+moveset+parts | GAP | GAP | GAP | GAP | GAP | ? | ? | - | - | - | - | - | - | - | - | - | - | - | GAP | - | 8 |
| Kendo Ka Shin | moveset | model+moveset+parts | GAP | - | - | GAP | GAP | ? | ? | - | - | - | - | - | - | - | - | - | - | - | GAP | - | 6 |
| Kazuo Yamazaki | moveset | model+moveset+parts | GAP | - | - | - | GAP | ? | ? | - | - | - | - | - | - | - | - | - | - | - | GAP | - | 5 |
| Masahiro Chono | moveset | model+moveset+parts | GAP | - | GAP | GAP | GAP | ? | ? | - | - | - | - | - | - | - | - | - | - | - | GAP | - | 7 |
| Shinya Hashimoto | moveset | model+moveset+parts | GAP | GAP | GAP | GAP | GAP | ? | ? | - | - | - | - | - | - | - | - | - | - | - | GAP | - | 8 |
| Akira Maeda | moveset | model+moveset+parts | - | - | GAP | - | - | ? | ? | - | - | - | - | - | - | - | - | - | - | - | GAP | - | 4 |
| Toshiaki Kawada | moveset | model+moveset+parts | GAP | GAP | GAP | - | - | ? | ? | GAP | - | - | - | - | - | - | - | - | - | - | GAP | - | 7 |
| Hayabusa | moveset | model+moveset+parts | - | - | GAP | - | - | ? | ? | - | - | - | - | - | - | - | - | ? | - | - | GAP | - | 4 |
| Mil Mascaras | moveset | model+moveset+parts | - | - | - | - | - | ? | - | - | - | - | - | - | - | - | - | - | - | - | GAP | - | 3 |
| Great Sasuke | moveset | model+moveset+parts | - | - | - | GAP | - | ? | ? | - | - | - | - | - | - | - | - | - | - | - | GAP | - | 4 |
| Shinjiro Ohtani | moveset | model+moveset+parts | GAP | - | - | GAP | GAP | ? | ? | - | - | - | - | - | - | - | - | - | - | - | GAP | - | 6 |
| CIMA | moveset | model+moveset+parts | - | - | - | - | - | ? | - | - | - | - | - | - | - | - | - | - | - | - | GAP | - | 3 |

Key: NM = WWF No Mercy (N64 2000) · VPW2 = Virtual Pro Wrestling 2 (N64
2000) · KoC2 = King of Colosseum 2 (PS2 2004) · WK1/WK2 = Wrestle Kingdom
1/2 (2005/2007) · TR4 = Toukon Retsuden 4 (PS/DC 1999) · ASPW1/2/3 = All
Star Pro Wrestling I/II/III (PS2 2000/2001/2003) · GG2K = Giant Gram 2000
(DC 2000) · 2K19/2K20/2K25/2K26 = WWE 2K · XIX = WrestleMania XIX (GC 2003)
· AEW = AEW Fight Forever (2023) · Rev = WCW/nWo Revenge (N64 1998) ·
ECW = ECW Hardcore Revolution (2000) · JBI = WWF SmackDown! Just Bring It
(PS2 2001) · GBA = WWF Road to WrestleMania (GBA 2001) · FPW = Fire Pro
Wrestling World Workshop edits (PC) · RR = Rumble Roses (PS2 2004).

Notes on the table:
- Big Show 2K19 / Vader 2K19 show `parts` only: the generic 2K19 CAW part
  library is in the repos, but their per-wrestler models + movesets are
  still gaps (more PAC batches needed).
- Big Show XIX shows `model+parts`: 127 wrestler OBJs + the CAW catalog
  are in the repo, but Big Show's slot is unidentified — the model is
  there, we just don't know which one it is yet.
- FPW shows `GAP` for everyone: Fire Pro has no licensed real wrestlers;
  the 25 exist only as fan-made Workshop edits. The edit format is decoded
  (decompile in game-reverse-engineering), the edit files are not pulled.
- The `Games` count includes Fire Pro (Workshop) as a game.

## Per-game summary (what is in the repos, what is not)

| Game | Of the 25 | In the repos | Gap / route |
|---|---|---|---|
| No Mercy | 25 | Moveset + params for all 25 (western-heart main) | No model/parts exist in the game for them |
| VPW2 | 23 | Head models (OBJ), costumes, masks; moveset manifest + JSONs + raw .bin files + toki1.json (all live in-repo) | No bit-packed parser (decoded move lists); body-part selection table undocumented |
| KoC2 | 14 | Roster + slots + systems JSONs | .mdl geometry open; file 02010 moveset records open; binaries in lane workdir only |
| Wrestle Kingdom 1 | 9 | Nothing | PS2 ISO + Yuke's teardown (new) |
| Wrestle Kingdom 2 | 10 | Nothing | PS2 ISO + Yuke's teardown (new) |
| Toukon Retsuden 4 | 9 | Nothing | PS1/DC disc + Yuke's PS1 teardown (new) |
| All Star Pro Wrestling 1 | 7 | Nothing (movelists exist as public FAQ text) | PS2 ISO + Square teardown (new) |
| All Star Pro Wrestling II | 2 confirmed | Nothing | Same; full roster check pending |
| All Star Pro Wrestling III | 0 confirmed | Nothing | Same; full roster check pending |
| Giant Gram 2000 | 6 confirmed | Nothing | Dreamcast disc + Sega teardown (new) |
| WWE 2K19 | 2 (Big Show, Vader) | CAW parts batch 1 + motion + PAC toolchain | More PAC batches (Steam 817130, owner license) |
| WWE 2K20 | 1 (Big Show) | Nothing | Steam 1015500; may be delisted (no price in API) — source from anywhere, do not buy |
| WWE 2K25 | 1 (Vader) | Nothing | Steam 2878960, $59.99 — do NOT buy on Steam; source the install from anywhere |
| WWE 2K26 | 1 (Vader) | Nothing | Steam 3717070, $69.99; Mars owns Xbox only — do NOT buy on Steam; source the install from anywhere |
| WrestleMania XIX | 1 (Big Show) | 127 OBJs + CAW catalog + 169-move library + .mpc index | Slot identity unmapped (needs Mars's eye); wrestler→motion assignment table not found |
| AEW Fight Forever | 1 (Big Show) | Nothing | Steam 1913210 — do NOT buy on Steam; source the install from anywhere |
| WCW/nWo Revenge | 1 (Raven) | Nothing | N64 ROM; AKI pipeline transfers |
| ECW Hardcore Revolution | 1 (Raven) | Nothing | N64/PS/DC; Acclaim engine (new RE) |
| SmackDown! Just Bring It | 1 (Raven) | Nothing | PS2 ISO; Yuke's engine (WMXIX knowledge may transfer) |
| Road to WrestleMania | 1 (Raven) | Nothing | GBA ROM; 2D sprites only |
| Fire Pro Wrestling World | 25 (Workshop) | Edit-data format (decompile) | Workshop edit files not pulled (Mars owns FPWW on Steam, app 564230) |
| Rumble Roses | 0 | — | All-female fictional cast; none of the 25 appear |

## Shared pools (not per-wrestler, usable by anyone)

- **2K moveset system** (Bannon `wwe2k-wireup` + `muse/owner-2k-unreal`):
  139-move library, 175-move UE DataTable, 108 slots, combos, paybacks, AI
  settings. The editor exists; per-wrestler 2K movesets are the gap.
- **VPW2 animation bank + feel data** (western-heart `muse/jp-sourcing`):
  6,291 clips, move→anim map (4,813 move anims), move damage (2,302
  records), reversals. Toki1 timing (5.0 MB) is live in-repo.
- **2K19 CAW parts** (western-heart main + Lane A DataTable): 1,673 files,
  45 entries — generic pool, not decoded to meshes yet.
- **WMXIX CAW parts + move library**: catalog + 169 moves + 170 clips.
- **No Mercy animation bank**: 5,787 clips + 58-row move→AnimID map.

## What this lane pulled (new files in this branch)

- `assets/multisource/multisource-index.json` — the index (this doc's
  machine-readable twin).
- `assets/multisource/no-mercy-hidden25-movesets.json` — the 25 hidden
  movesets + params as a wiring-ready subset (derived from the 99-entry
  file on western-heart main; nothing re-pulled, just the 25 extracted).
- `assets/multisource/vpw2-hidden25-models.json` — compact per-wrestler
  VPW2 model + parts manifest (head OBJ paths, mask fids, costume slots,
  moveset fids), derived from `hidden25.json` + the moveset manifest.
- `docs/multisource/GAPS.md` — every gap with its route and blocker.

Nothing was re-pulled that already exists in a repo — the index links to
it instead. The VPW2 raw moveset/params binaries and toki1.json landed
via the git+PAT binary push (western-heart `muse/jp-sourcing`
`9a653e5b`, 23,306 files); the remaining blocker is the bit-packed
parser, which still does not exist.

## Evidence labels

- **FETCH-VERIFIED** — checked live against a repo file, a fetched page,
  or the Steam API in this run.
- **SEARCH-VERIFIED** — confirmed via web search results (roster lists,
  guides) in this run.
- **UNVERIFIED** — not confirmed in this run; needs a roster/file check.
  The unverified cells are: ASPW II/III presence for most Japanese
  wrestlers, Giant Gram for Izumida/Tenryu, Vader in 2K20, Big Show and
  Vader in Revenge, Big Show in Just Bring It / Road to WrestleMania,
  Hayabusa in ECW Hardcore Revolution.

## References (present-references rule)

- western-heart main `teardown/wwf-no-mercy/misc/wrestler-movesets-params.json`
  — No Mercy movesets + params (99 + 99).
- western-heart `muse/jp-sourcing`
  `teardown/virtual-pro-wrestling-2/roster/hidden25.json` — VPW2 mapping,
  head models, costumes, masks.
- western-heart `muse/jp-sourcing`
  `teardown/virtual-pro-wrestling-2/moveset/params_moveset_manifest.json`
  — VPW2 per-wrestler moveset/params fids.
- Bannon `muse/owner-jp-sourcing` `docs/jp-sourcing/HIDDEN-25.md` +
  `VPW2-MOVESET-LAYER.md` — the Hidden 25 record + moveset-layer spec.
- Bannon `muse/owner-koc2` `assets/moves/koc2-roster.json` — KoC2 roster
  (363 distinct wrestlers).
- western-heart `muse/koc2` `teardown/king-of-colosseum-2/TEARDOWN.md`
  §9 — KoC2 open RE items (file 02010, .mdl).
- western-heart main `teardown/wwe2k19/PULL.md` + `tools/wwe/` — 2K19
  batch 1 + PAC toolchain (PR #1763).
- western-heart main `teardown/wmxix/` + `teardown/wwe-wrestlemania-xix/`
  — WMXIX teardown, identity map, MPC decode.
- game-reverse-engineering main
  `teardown/firepro/decompiled/Assembly-CSharp/EditWrestlerData.cs` —
  Fire Pro edit-data format.
- Bannon `wwe2k-wireup` + `muse/owner-2k-unreal` — 2K moveset system
  (generic library + slots, no per-wrestler movesets).
