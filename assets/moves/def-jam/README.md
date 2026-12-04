# Def Jam: Fight for NY — reference data (not wired into the game yet)

Staged 2026-11-19 by the wrestling full-pull wiring lane. Decoded Def Jam
(Fight for NY, PS2 — AKI engine lineage) data from western-heart's teardown:
the grappling vocabulary, the design docs, the XML databases, and the motion
files. Reference for Bannon's grappling system, not playable content yet.

## What's here

| Path | What it is |
|---|---|
| `ANIMATION-FINDINGS.md` | The teardown's findings: one grappling core + 5 style skins, momentum → BLAZIN' → finisher loop, motion architecture, WAZA vocabulary, §6 design spec (adapted for Bannon in `docs/GRAPPLING-SYSTEM.md`). |
| `TEARDOWN.md`, `EAGL-FORMAT-*.md`, `ISO-MANIFEST.md` | Teardown + EA EAGL format docs + ISO manifest. |
| `motion/waza_names.txt` | 676 WAZA tokens (one per line — real names span tokens; see the index). |
| `motion/wres/` (282), `motion/blazin/` (165), `motion/base00/` (3) | `.orl` bone-track files + `.mnl` move headers + `.ord` payloads. **HOLD FOR RE — see below.** |
| `surgical/xml/` (10 XMLs) | FIGHTER (142 fighters / 5 styles), VENUE (48), COMBS, ENTITY, GAMEDATA, GCONFIG, AKI_CFG, CHARS, TAUNT. |
| `surgical/motion/` | MAIN_ALL.DAT (283 KB WAZA database) + CAMERA.XML. |
| `surgical/audio/` | ANIMTAGS.DAT (475 KB, 1,919 anim tags) + TV.TXT. |
| `surgical/chars-sample/` | Sample character object files (`.o`, `.ssh`). |
| `sample-renders/` | Point-cloud renders + one FAILED strip render (evidence the mesh decode is open work). |
| `rigging-reference/def-jam-hand-arm.md` | Hand/arm rigging notes. |
| `wrestling-game/` | W5B extraction manifests/plans + tools from the wrestling-game repo's Def Jam work. |
| `tools/` | Extraction + analysis tools (`bigf_extract.py`, `eabig_extract.py`, `iso_tree.py`, …). |
| `INDEX-models.csv` (9,952 rows), `INDEX-motion.csv` (759 rows) | Model + motion indexes. |

The derived token index lives one level up:
`assets/moves/def-jam-waza-index.json` (676 tokens with a library
cross-check — 2 exact matches, 80 with a relation).

## HOLD — the motion files are not decoded

The `.orl` files hold per-bone animation tracks (uniformly-sampled,
quantized bone-rotation keyframes, `11 07 VV` triplets), but the **bone
map and time base are undecoded**, and the `.mnl` bytecode semantics are
unconfirmed. The SHPS mesh decode and EAGL object decode are open RE jobs.
Do NOT convert `.orl` files into Bannon clips until the bone map exists —
same rule as the Urban Reign banks: no guessed bone maps.

The Def Jam ISO itself is NOT available (TeraBox PLANNED-only; the partial
download is gone), so no further extraction is possible from this payload
alone.

## Design decision (Mars's call — D7)

`docs/GRAPPLING-SYSTEM.md` adapts the Def Jam design for Bannon: one
grappling state machine + N style skins, two-gate finishers, finishers as
a separate bank, tag indirection, combos as data, environmental grapples,
analog-pressure grapples. Whether to build the data-driven combo system
now (COMBS.XML pattern) or backlog it is D7.
