# Lane W6 — WrestleMania XIX ISO sourcing + extraction

**Status: DONE except the assignment table (task 6) and 99-specials clip IDs
(task 7), which need Dolphin runtime observation — pipeline proven, full
observation scoped for a follow-up lane. All extraction + PRs landed
2026-11-19.**

## 1. ISO source (provenance)

| Field | Value |
|---|---|
| Game | WWE WrestleMania XIX (USA), GameCube, **GW9E78** |
| Source | archive.org item `GameCube-Redump-2024-Individual-Games-Part2`, file `WWE WrestleMania XIX (USA).zip` (1,147,917,244 B, SHA1 `abd3cda81d9b15b2fbf4d5a619cdaabf65dcca1c` — verified against IA metadata) |
| Form | The zip held an **RVZ**, not a raw ISO. Converted with Dolphin 2609b `dolphin-tool convert -f iso` (Wiimms `wit` does not support RVZ). |
| ISO | 1,459,978,240 B, SHA1 `4746c3b9de58f43d1a5c803ed0c3adba628ee861`, MD5 `c13c47a5ed24a675545c99a15e44529d` — matches the `gamecubecollectionbyblopez` raw-ISO metadata exactly |
| Location | `/data/wmxix/wmxix-rvz.iso` on the Oracle VM (bannon-oracle-vm, 132.145.194.139). **Never in git.** |
| FST | 4,222 files, `game_id=GW9E78`, title `WRESTLEMANIA XIX` |
| Downloaded | 2026-11-19 ~20:19 EST at ~40 MB/s |

Dead ends (recorded so nobody retries them): Myrient shut down 2026-03-31;
IA items `WWE_Wrestlemania_XIX_2003_THQ` (+`_a`) are gameplay videos only;
`redump_gcn`, `NintendoISO` have no WMXIX; `gamecube_202603` has 0 files.

## 2. What got extracted (all on the VM at `/data/wmxix/out/`, ~160 MB)

| Data | Counts | Sizes / notes |
|---|---|---|
| **CAW meshes** (1,200 `.ymg` → OBJ) | **1,141 OBJs**: 1,128 ok + 13 pool-scan (flagged); 287,044 verts, 220,321 tris | 15 MB. 59 NO-GEOMETRY, all Gears accessories — verified empty/garbage by brute-force scan (zero-filled vertex regions or scattered non-mesh data), not a decoder miss. |
| **CAW textures** (1,469 `.tex` → PNG) | **5,613 PNGs, 0 errors** | 50 MB. TPL `0x0120AF30` magic variant handled; end-of-file retry for entries that overrun their stated size. |
| **Wrestler textures** (162 `.tex` → PNG) | **3,797 PNGs, 0 errors**, 77 slots | 53 MB. Same fixes as CAW textures. |
| **Gameplay clips** (`move.mpc` → JSON) | **1,900 decoded + 5 stubs, 0 failures**, of 1,905 | 38 MB. 870 motions. The 5 stubs (`1500_00C`–`1506_00C`) are valid YANM headers too small for the 29-track directory. **Durations NOT calibrated** — `est_seconds` (median ~94 s) is wrong; use raw tick counts. |
| **Arena faces** (`bg/*.ymg` → OBJ) | 35 OBJs, **2,087 faces total** | 1.6 MB. **PARTIAL coverage (1–19%)** — see §5. |
| **Triple H re-triangulation** | 606v / 383f per attire (×2, identical geometry) | 204 KB. Positions reproduce the verified solution to 0.0002 m; bbox exact [0.77, 2.22, 1.27] m; bad faces 227 → 33; 0 cross-batch faces. |
| **Face contact sheets** | 3 sheets, 77 slots (73 with faces) + `slot-index.json` | 2.1 MB. For Mars to identify slots visually (esp. Big Show). |

Raw ISO extraction (`/data/wmxix/extracted/`, 300 MB, not in git):
`edit_data/`, `model/`, `motion/`, `bg/`, `viewer/`, `ringmotion/`,
`Entrance/`, `paint_tool/`, `menu.mpq`, `main.dol`, etc.

### Decoder findings (measured)

- **CAW YOBJ v3.0001 (754 files):** single vertex run past the skin batch
  table. The wrestler batch-table heuristic does NOT fit CAW parts; the
  pool-scan fallback is WRONG for CAW parts (proven on the elbow:
  148v/113f reproduced exactly by the run path).
- **DUMY files are NOT all empty:** 170/202 decode to real geometry
  (27,827 verts) after stripping the 0x18 wrapper. The catalog claim
  "202 DUMY placeholders (no geometry)" is wrong for 170 of them.
- **Small-batch path** (tiny Gears parts with 1–2 table records) rescued
  19 files; the remaining 59 NO-GEOMETRY are genuinely empty.
- **Triple H §5 map correction:** arm/hand batches (1, 2) go to the
  RIGHT side (nearest bones R UpperArm 19 / R Hand 22, +0.06 m in Z
  from the JSON chain), not the LEFT bones (40/43) the solution doc
  claims. Positions recovered from the verified solution points OBJ.
- **Raw strip faces are the triangulation:** the raw mesh's 383 faces
  use a non-distance split rule (splits at steps as small as 6 raw
  units); a 1300-unit distance rule gives 536 faces but adds 285
  unverified faces, so the raw faces are used directly.
- **Arena `ring.ymg` is DUMY-wrapped** (strip 0x18 to reach the YOBJ).

## 3. What got wired (branches + PRs, western-heart, NO merges)

All pushed from the Oracle VM (direct internet; PAT via stdin only,
never stored). All three PRs are **open, unmerged, awaiting Mars's
review**.

| PR | Branch | Contents | Files |
|---|---|---|---|
| **#1772** | `w6/wmxix-caw-mesh` | CAW meshes + manifests, W6 tools (`tools/w6_*.py`), `docs/W6-EXTRACTION-2026-11-19.md` | 1,158 |
| **#1773** | `w6/wmxix-textures` | CAW textures, wrestler textures (`wrestlers/<slot>/tex/<variant>/`), face contact sheets | 9,415 |
| **#1774** | `w6/wmxix-clips-arenas-hhh` | MPC clips (`animations/mpc/`), faced arenas (`arenas/faced/`), Triple H OBJs + renders + note (`wrestlers/000/`) | 1,928 |

- https://github.com/mhvnsnt/western-heart/pull/1772
- https://github.com/mhvnsnt/western-heart/pull/1773
- https://github.com/mhvnsnt/western-heart/pull/1774

Bannon-side wiring (importing into the game) is the web-game upgrade
coordinator's area (numbered-roster importer, auto-rig, AKI retarget)
— this lane delivers the data + the Triple H reference mesh, not the
game wiring.

## 4. Slot identities — texture-name hints (Mars to confirm)

Slot 000 = Triple H is the ONLY confirmed identity. The extraction
surfaced texture-name hints (the same kind of evidence as `hhh_`):
001 `rock`, 005 `kurt`, 006 `booker`, 007 `rvd`, 009 `edge`,
012 `jeri`, 015 `kan`, **019 `big` (Big Show lead — needs Mars's
eye)**, 023 `flair`, 028 `bat`, 044 `lce` (Lance), 045 `rik`/`rikisi`,
090 `rock` (alt?), 003 `hg`/`nwo`, 004 `teiker`. Slots 047–059, 002,
110 reuse `hhh_` textures (CAW templates / HHH variants?). These are
HINTS, not confirmed identities — the face contact sheets
(`wrestlers/face-contact/`, PR #1773) are the visual confirmation
tool. Do NOT guess Big Show's slot: 019 is the lead, Mars decides.

## 5. What is still missing and why

1. **Wrestler→motion assignment table (task 6) — NOT FOUND.**
   Static trail exhausted (see `WMXIX-MPC-ASSIGNMENT-DECODE-2026-10-21.md`
   + this lane's verification): `wprm` is move-keyed, not
   wrestler-keyed; `menu.mpq` profile blocks are names + slot labels
   only (verified 2026-11-19 by dumping bytes around Rock Bottom,
   People's Elbow, Stone Cold Stunner, Pedigree — no motion IDs);
   `move.mpc` has no name strings. The specified crack is Dolphin
   runtime observation (breakpoints 0x800364F0 / 0x8007609C /
   0x80075FB8; descriptor `{key, type, variant}`, record+4 = motion ID).
2. **99 specials clip IDs (task 7) — NAMES ONLY, still.** No clip is
   identified for any special; identification needs the assignment
   table (item 1).
3. **Dolphin runtime observation — PIPELINE PROVEN, full run scoped
   out.** Proven 2026-11-19 on the VM: Dolphin 2609b (flatpak) boots
   and runs WMXIX headless under Xvfb (screenshots: legal screen, WWE
   logo, Yuke's logo, intro video); single-core mode
   (`CPUThread=False`, `JIT64 SC` in title); debugger pane opens with
   `-d` (code/disassembly/breakpoint UI visible). The GDB stub is
   compiled into the flatpak binary (strings verified) but does NOT
   listen by default (ports 9090/2828/5555/1234 all closed) and its
   toggle lives in the Debug menu that Dolphin's Qt UI is missing
   (known bug #11188). What the follow-up lane needs: (a) a way to
   start the stub (config key, patched build, or GUI breakpoint use
   through the debugger pane), and (b) TAS input (`.dtm`, Dolphin
   `-m` flag) driving the game to a match and performing each special
   — menu navigation + finisher meter + 45 wrestlers' specials is the
   big work. Dolphin also supports `-s` save states (a match-start
   save state would help). The VM has `gdb-multiarch`, `xdotool`,
   `xwd` installed for this.
4. **Arena facing — PARTIAL (1–19% coverage).** Method A (20-byte index
   records) + method B (validated u16 runs) recover 2,087 faces across
   35 files; best is `f01.ymg` at 19.1%, ring at 7.0% (36 faces). The
   bulk face data is in an uncracked format (likely GX display lists
   interleaved with vertex-attribute streams). No Poisson/fabricated
   geometry was applied. Next step: GX display-list RE, or Open3D
   Poisson as an explicitly-approximate fallback.
5. **Triple H attire — mesh fixed, not wire-ready.** Still missing:
   textures/UVs (UVs never located in the YOBJ stream — open RE work;
   the `000_0.tex` PNGs are now extracted), Table1 detail verts
   (1,254: head details, fingers), skinning/rig. Blender cleanup →
   GLB → UniRig auto-rig is the wiring lane's path.
6. **MPC clip durations uncalibrated.** `sec_per_tick` differs between
   `.mpc` (0.159) and ringmotion (0.041); durations need runtime
   calibration or comparison against known move lengths.
7. **13 pool-scan CAW meshes** (flagged in the manifest) are fallback
   quality; 4 slots (095, 096, 097, 102) have no face texture.

## 6. Lane workdir + VM paths

- Lane workdir: `~/workspace/bannon-verify-and-complete/lanes/w6-wmxix/`
  (`w6_extract.py`, `w6_decode2.py`, `w6_arena.py`, `w6_hhh.py`,
  `w6_contact.py`, `w6_probe_*.py`, `w6_dolphin_*.sh`, `w6_push.sh`,
  this doc, `W6-EXTRACTION-2026-11-19.md`,
  `TRIPLE-H-RETRIANGULATION.md`).
- VM: `/data/wmxix/` — `wmxix-rvz.iso` (verified ISO), `fst.txt`,
  `tools-src/` (decoders + docs + drivers), `extracted/` (300 MB raw),
  `out/` (157 MB extraction output), `wh-push/` (western-heart clone
  used for the pushes; branches `w6/wmxix-*`).
- Tools also committed to western-heart in PR #1772 (`tools/w6_*.py`).
