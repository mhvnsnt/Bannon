# CONVERSION QUEUE

**Added:** 2026-11-20 ~19:56 EST (parent handoff, canon sweep PR #187).
**Rule:** the 31 JOEMASHUPS re-renders + verification finish FIRST — do not
interrupt that work. Gangrel next, then the No Mercy targets + Terry Funk.
Everything through the FIXED pipeline only (canonical converter + gate);
render textured + verify vs source before Mars sees anything.

## 1. Gangrel (NEXT — in hand, highest priority)

Book character: **Grave → Gangrel** (canon hunt phase 1 #1, Mars's named
example). Two archives, both verified on disk:

| Archive | Size | SHA-256 prefix | Location |
|---|---|---|---|
| `Gangrel_By_JOEMASHUPS.rar` | 21,569,068 B | `15a1d463…` | `~/workspace/joemashups-pull/sources/pwm-free/` |
| `GANGREL.zip` | 102,781,020 B | `af2acf18…` | `~/workspace/joemashups-pull/sources/pwm-free/` |

Steps: extract both → inspect contents (which game? which attires? do they
overlap or complement?) → convert through the fixed mcd2glb pipeline →
texture → gate (`verify_gate.py`) → render (Cycles) → eyes-on verify vs
the mod's own textures/screenshots → update CANON_MAPPING.md (Grave →
Gangrel) → land with the 31-batch PR or a follow-up PR per LANDING.md.

Note: the restarted Gangrel browser hunt was told NOT to re-download
these — it hunts for OTHER Gangrel mods (other eras/attires). If more
land later, they queue behind the No Mercy work unless Mars says otherwise.

## 2. No Mercy — 11 targets (after Gangrel; LOW-tier = LEGACY ATTIRES)

Source: WWF No Mercy (N64, 2000), full-ROM extraction —
`~/workspace/no-mercy-reextract/full-rom/extracted/models/` (3,586
AkiModels, `.obj` parts under `body_parts/` + `face/` + `attire_parts/`).
Roster from the ROM-verified wrestler ID table (`0x168D930`,
`wh_CHARACTER-DATA.md` — 42 entries).

| Book character → wrestler | No Mercy ID | Note |
|---|---|---|
| The Boulder → The Rock | 29 ROCK | |
| Judas Messiah → Chris Jericho | 22 JERICHO | |
| Jett Gnarly → Jeff Hardy | 18 HARDY BOYZ | Tag entry — both brothers |
| Mokk Gnarly → Matt Hardy | 18 HARDY BOYZ | Tag entry — both brothers |
| Jack Slade → Cactus Jack | 9 CACTUS | + ID 24 MANKIND (same performer, alternate gimmick) |
| Melissa Kennedy → Chyna | 10 CHYNA | Chyna half only — Stephanie is NOT in No Mercy |
| Jack Crippler → Chris Benoit | 39 BENOIT | |
| X-Kid → X-Pac | 36 X-PAC | |
| "Ass-Man" Billy → Billy Gunn | 26 MR. ASS | |
| The Dogg → Road Dogg | 27 N.A.O. | Tag entry + ROAD DOGG in the CAW preset table (§3) |
| Gorgon → Viscera | 35 VISCERA | Viscera era only — Mabel + Big Daddy V still need hunts |

**Path:** OBJ→GLB + rigging is PROVEN — the four (Angle/Austin/RVD/Rhino)
already have No Mercy GLBs via a Blender rigid-part rig (22-joint
Mixamo-style). **Known gap:** per-wrestler face OBJ unmapped (generic
"[Face] Male N") — the face→wrestler mapping needs WrestlerDefs parsing
(`0x465B8`) before these assemble correctly. Solve that first, then
assemble all 11.

**Quality rule (Mars ~18:36):** LOW-tier sources are LEGACY ATTIRES under
the keep-every-version rule — they do NOT close a hunt. A character with
only a LOW source still needs its 2K mod hunt for its default. These
land as later attires, never the default.

## 3. VPW2 — Terry Funk (after No Mercy; LOW-tier = legacy attire)

Book character: **Mangle → Terry Funk** (481 #72 → Victor Fang).
Same AKI part family as No Mercy — the same OBJ→GLB path applies.
Source: Virtual Pro Wrestling 2, `in_repo`.

## Side find (NOT queued — no book character)

Andre Chase, complete 2K25 mod, extracted at
`~/workspace/joemashups-pull/sources/pwm-free/Andre_Chase_By_Jebuscrisps_2K25/`
(37 MB, `1054_Default_Attire/` + full textures). Matches NO book
character. Convert through the fixed pipeline ONLY if a use is ever
found. Do NOT hunt for more Andre Chase.

## Source

`~/workspace/bannon-canon-sweep/SWEEP_FINDINGS.md` (canon sweep, PR #187).
