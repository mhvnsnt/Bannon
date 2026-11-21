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

**EXTRACTION DONE 2026-11-21 ~02:00 UTC — with a format surprise:**
- `GANGREL.zip` = entrance media ONLY (6 files, `extracted/Gangrel_Entrance/GANGREL/`):
  Apron/Banner/Barricade/Stage/Titantron `.bk2` (Bink video) + `Gangrel.aep`.
  No character model. Keep for Gangrel's entrance in Bannon.
- `Gangrel_By_JOEMASHUPS.rar` = ONE file: `ch70602.pac` (22,958,080 B,
  dated 2021-10-06 — pre-2K22, so a **2K20-era mod**, NOT 2K26).
  Extracted with a local 7zip build (`~/workspace/bin/7zip-local/`,
  .deb-extracted because apt was lock-contended; the `7zip-rar` codec
  package was needed — stock Ubuntu 7zip lists RAR5 but can't extract it).
- **The .pac is EPK8/PACH, zlib-compressed — decoded locally:**
  EPK8 header (offset 0) → EMD `00070602` (0x800) → PACH directory
  (0x4000, 14 entries) → one big ZLIB stream (0x40c0–0x11f69a0,
  decompresses to 20,572,120 B) + 12 small tail entries (carved to
  `extracted/Gangrel/pac_entries/`).
- **FORMAT SURPRISE — the model is JBOY, not .mcd/.mdl.** The ZLIB blob
  decompresses to a `JBOY` container (Yuke's 3D Object variant — the
  2K19/2K20 model format; mesh payload compressed + encrypted). A second,
  smaller JBOY sits in tail entry 10005 (466,104 B). NO `.mcd`/`.mdl`/
  `.dds` magics anywhere in the .pac — the textures are inside the JBOY
  containers (or in an unidentified tail entry).
- **So Gangrel needs a NEW converter (JBOY → GLB), not the fixed mcd2glb
  pipeline.** Pre-made parts FOUND (2026-11-21 ~03:50 UTC — do NOT
  hand-decode from scratch):
  - **RRXX Tools** (Blender 2.79 YOBJ import/export script, blenderartists
    thread 1466265, by a loverslab member from mariokart64n's Max script):
    a full Python JBOY parser — magic `JBOY`, BIG-ENDIAN u32 header
    (pof0Ofs + 8, meshCount/meshOfs, boneCount, texCount, boneOfs,
    texNameOfs, objGroupNameOfs/Count), meshes + bones + weights + UVs.
    The parser portion is pure `struct` unpacking — portable to a
    JBOY→GLB converter without the Blender-2.79 UI parts. NOTE: RRXX is
    Rumble Roses XX (360) — the 2K20 JBOY header layout differs in detail
    (Gangrel's header: pof0Ofs 0x0139DE98+8 = near-EOF ✓, but the
    mesh/bone/tex fields don't line up with RRXX's order — verify against
    the 2K-specific spec).
  - **l1145a1 on GitHub**: public Python YOBJ tools (POF0_YOBJ_Generator,
    YOBJ_Batch_Import_Export_PSP) — PSP-era, same format family.
  - **YOBJ 3ds Max Importer** (Xentax/Tekken57, via the PWM wiki) — the
    2K-specific format spec (MaxScript, readable; needs 3ds Max to run,
    but the parsing logic ports to Python).
  - X-Rey is COMMERCIAL ($15) — do NOT buy without Mars's word.
  **Mars's COMMUNITY-CRACKED RULE (~22:13 EST 2026-11-20, STANDING):
  never hand-decode from scratch what the modding community has already
  cracked — pull in the community's already-decomped/decrypted/extracted
  work first.** The ARC Tool (dotGrx/ARC, MIT) is Windows-GUI only — not
  usable here; the VM has no 2K tools (Wine prefix is repack tools only;
  cak-foundry is 2K26 CAKs, rejects .pac). The VM disk was 100% full
  (156K free) at check time — no VM work until space frees.
- Inventory: `extracted/Gangrel/ch70602.pac` (original),
  `extracted/Gangrel/gangrel_payload.bin` (20,572,120 B JBOY),
  `extracted/Gangrel/pac_entries/entry_*.bin` (12 tail entries).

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
