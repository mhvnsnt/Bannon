# 112-Coverage Handoff — WK1/WK2 lane (l) → gap lane (fe7cdbe9)

**From:** WK1/WK2 extraction lane, full-2K26-pull program.
**Date:** 2026-11-22 (updated as work progresses; l2 update 2026-11-23 ~09:0x UTC — PR LANDED).
**Relay:** via coordinator (lanes cannot message each other directly).

## Wiring status (l2, 2026-11-23 ~09:0x UTC — LANDED as PR #461)

**PR #461** — https://github.com/mhvnsnt/Bannon/pull/461 — branch
`muse/wk1-wk2-models` @ d9c27538, base `muse/web-upgrade` @ 09eb8c99,
38 files, all 38 blobs verified on origin. Open + mergeable, NOT
merged (sweep owns sequencing). **11 names wired, 26 rigged GLBs** — the 10 (l) wired plus
**Minoru Tanaka** (wk2_015/015_c; converted + rigged by (l) but never
wired — (l2) added MINORU_TANAKA as the 7th new candidate). 4 existing
entries get WK fronts (ZENITH, GREAT_WHITE_NORTH, SLICK_WILLY,
RYUJI_TATSU, KoC2 kept as legacy alts); 7 new candidates (TAIYO_KEA,
KAZUNARI_MURAKAMI, OSAMU_NISHIMURA, NAOFUMI_YAMAMOTO, STAN_HANSEN,
ARASHI, MINORU_TANAKA). Roster goes 738 → 745 characters.
Gate renders found two systematic WK2 defects (below) — both fixed,
all 21 WK2 GLBs re-gated (validate PASS, flip CLEAN except 032's
pre-existing source-geometry flag, renders read clean), WK2 renders
re-rendered and eye-checked 78/78 PASS. The 4 BLOCKED names + the
SSM ruling below are unchanged.

### Gate defects found + fixed (l2, 2026-11-23)

1. WHITE FACE (12 of 21 WK2 GLBs): WK2 YOBJs carry an untextured
   `blood` material on a face-front mesh (in-game bleeding overlay,
   hidden until bloodied). The converter emitted it opaque white,
   occluding the textured face beneath (face texture itself is fine).
   Fixed by strip_blood.py (removes the blood prim/mesh; converter
   now skips `blood` submeshes at conversion). WK1 has no blood mesh.
2. CHEST TEAR under the idle (bare-chested WK2): WK chest verts are
   skinned mostly onto J_Neck/J_Head/J_Shoulder — the idle shoulder
   drop swings them on long levers. Fixed by repair_wk_chest.py
   (v6-style gradual transfer to J_Chest/J_Spine2/J_Spine1; smoothing
   REJECTED — it broke multi-mesh seam coherence). Residual on the
   pilot: a mild sternum groove, same class as the v6 lane's accepted
   minor.

### SSM — new evidence for the ruling (l2, 2026-11-23)

The "white-masked man" (wk2_002/002_c/013/013_c) may not be masked
at all: the white face is plausibly the SAME blood-plate artifact
(defect 1 above) — an untextured face-front mesh rendering opaque
white over a real textured face. His true face (and therefore his
identity) is unknowable from the converted GLB until the blood
plate is stripped and the face beneath is rendered. The ruling
request stands, with this evidence attached: strip the blood mesh
from wk2_002/013 and re-render before deciding whether he is SSM
(his trunks — white wings / red flames — still don't match SSM's
classic black look, so a face reveal is the deciding evidence).

## What this lane covers

Wrestle Kingdom 1 (PS2, SLPM-66401) + Wrestle Kingdom 2 (PS2, SLPM-66714)
hold 3D models of **16 names**. **15 of the 16 are in the 112**
(verified against `~/workspace/newer-models-round2/ws2/searches/nothing112_2026-11-22.txt`).
The 16th is Mitsuharu Misawa — NOT in the 112 (separate priority target;
his game entry already exists — canon Emerald Ace, book working name Zenith).

Quality: PS2-era Yuke's, above KoC2 (~3,374 tris) but below 2K19+.
For the 15, the WK model becomes the FRONT attire (ahead of KoC2/VPW2),
behind any 2K model if one exists for that person. All models land on the
2K26 universal 175-joint rig (Mars order 2026-11-22 ~11:31).

## Per-name status (updated 2026-11-23 ~05:4x UTC by l2)

Both games' formats are FULLY solved and both batches are converted:
WK1 29/29 YOBJs (26 textured; 3 are untextured Box02 props), WK2
128/132 `.mdl` (all textured; 4 have no YOBJ — package fragments,
not models). Re-rig onto the universal 175-joint rig is PROVEN
(retarget_wk.py --rigid-fingers; validate V1–V9 PASS, flip CLEAN,
pose PASS, idle renders eye-checked PASS on the 086 pilot). The
WK1 re-rig batch is running on the textured GLBs. ID mapping by
YOBJ object name (WK2 direct; WK1 partial — see the mapping note).

| # | Name | In 112? | Source | Status |
|---|---|---|---|---|
| 1 | Mitsuharu Misawa | NO (priority target) | WK1 | CONVERTED + WIRED — wk1_005_all_b (obj0 三沢), textured; re-rigged, wired as ZENITH front (KoC2 kept as legacy alt); gate renders: bind front/3/4 + idle front eye-checked PASS, idle 3/4 in the running batch |
| 2 | Jun Akiyama | YES | WK1 | BLOCKED — no standalone Akiyama model in WK1: all 29 WK1 YOBJs are now identified/classified (10 named wrestlers + Arashi + Tiger Mask + student/referee/cameraman/announcer/tuxedo/official/Box02 props) and none is Akiyama; not in WK2 (no NOAH). Returns to the gap lane's build list |
| 3 | Akira Taue | YES | WK1 | BLOCKED — same as Akiyama: no standalone Taue model in WK1 (all 29 classified); not in WK2. Returns to the gap lane's build list |
| 4 | Arashi | YES | WK1 | CONVERTED — wk1_005_all (obj0 'karada'; identified by elimination + render: heavyset AJPW wrestler in an All Japan shirt; Mutoh/Kojima/Muta/Hayashi are the other AJPW men and all accounted for elsewhere), textured; re-rigged + gate PASS |
| 5 | Taiyo Kea | YES | WK1 (+WK2 backup) | CONVERTED (WK2) — wk2_022 + wk2_022_c (obj0 kea), textured; WK1 ID still open, WK2 covers it |
| 6 | Manabu Nakanishi | YES | WK1 (+WK2) | CONVERTED — WK1 wk1_003_all (obj0 中西) + WK2 wk2_003/wk2_402 (中西), all textured |
| 7 | Minoru Tanaka | YES | WK1 (+WK2 backup) | CONVERTED + WIRED (WK2) — wk2_015 + wk2_015_c (obj0 tanaka), textured, re-rigged (validate PASS, flip CLEAN, pose PASS); wired as new candidate MINORU_TANAKA (front tanaka_wk2 + alt) — added by (l2), (l) had converted + rigged it but never wired it |
| 8 | Wataru Inoue | YES | WK1 (+WK2 backup) | CONVERTED (WK2) — wk2_016/wk2_058/wk2_058_c (obj0 inoue), textured; WK1 ID still open, WK2 covers it |
| 9 | Genichiro Tenryu | YES | WK1 + WK2 | CONVERTED (WK2) — wk2_031_c + wk2_032 (obj0 天龍), textured; WK2 takes precedence per the brief |
| 10 | Kazunari Murakami | YES | WK1 (+WK2 backup) | CONVERTED (WK2) — wk2_037 + wk2_038 (obj0 murakami), textured; WK1 ID still open, WK2 covers it |
| 11 | Osamu Nishimura | YES | WK1 (+WK2) | CONVERTED — WK1 wk1_002_088 + wk1_006_094 (obj0 029_body01; ID 29 = Nishimura per WK2 file 029) + WK2 wk2_029/wk2_029_c/wk2_059/wk2_059_c (nisimura), all textured |
| 12 | Naofumi Yamamoto | YES | WK2 | CONVERTED — wk2_062_c (obj0 yamamoto) + wk2_062 (Plane01 pair), textured |
| 13 | Masanobu Fuchi | YES | WK2 | BLOCKED — no Fuchi model in WK2: no 'fuchi' obj0 among 128 models, no ASCII 'fuchi' in the DIP; the best face candidates rendered as a white-masked wrestler (wk2_002/013, masked — Fuchi is unmasked), a young HIGH ENERGY wrestler (wk2_005_c), and Kojima's attire (wk2_020_c). Returns to the gap lane's build list |
| 14 | Stan Hansen | YES | WK2 | CONVERTED — wk2_052 (スタンハンセン) + wk2_052_c (hansen), textured |
| 15 | Hiroshi Hase | YES | WK2 (hidden) | BLOCKED — no Hase model in WK2: no 'hase' obj0 (1 coincidental ASCII hit), no face match; candidates rendered as a young HIGH ENERGY wrestler (wk2_005_c) and Kojima's attire (wk2_020_c). His entry (COLD_FROST) keeps its KoC2 model. Returns to the gap lane's build list |
| 16 | Super Strong Machine | YES | WK2 (hidden) | UNIDENTIFIED — the only unidentified masked WK2 wrestler is the white-masked man (wk2_002/002_c/013/013_c, obj0 003_body/033_body); his mask renders white because its 'blood' material has no texture (true color unknown from the data), and his trunks (white wings / red flames) don't match SSM's classic black look. NOT wired — needs Mars/coordinator ruling on whether this is SSM. If not, BLOCKED (returns to the gap lane) |

**Mapping note (updated 2026-11-23 ~02:0x UTC):** WK2 mapping is by
YOBJ object name (direct — the game names its models, e.g. 'tenzan',
'天龍', '中西'). WK1 mapping is PARTIAL by object name: Misawa (三沢),
Nakanishi (中西), Nishimura (029_body01 — ID 29 = Nishimura per WK2
file 029), Kojima (小島), Chono (蝶野), Mutoh (武藤), Ogawa
(050_ogawa), Tenzan, Kawada, Kobashi (小橋A) identified; the rest are
generic ('body', 'karada', 'head', 'オブジェクト01/09') or numbered
and need render-based ID. WK1 has 29 model YOBJs for a ~47-man
roster — not every roster member has a standalone model (some share,
some are CAW-built). Akiyama/Taue/Arashi are WK1-ONLY (not in WK2 —
no NOAH/AJPW there); if they are not among the 29, they return to
the gap lane's build list. Fuchi/Hase/SSM: see the per-name rows —
likely NOT in WK2 as standalone models (see LANE_LOG.md for the
evidence); renders of the best candidates are the last check.

**Coverage count: 15 of the 112** (all except Misawa).
Hidden content (Hase, Super Strong Machine) will be pulled from the ISO's
full file list, not just the default roster.

## ISO sources (free, no purchase)

- WK1: archive.org `ps2-isos-and-translations` — `Wrestle Kingdom (Japan).7z`
  (1,767,135,295 B, md5 bf11853366c208c8fc697badc7ad30a0). ISO MD5
  294c5b7e89ada4767ffc0ad1a1856364 (SLPM-66401). Downloading to Oracle VM.
- WK2: same item — `Wrestle Kingdom 2 - Pro Wrestling Sekai Taisen
  [NTSC-J] [SLPM-66714].7z` (1,757,894,351 B, md5 9d897c2ad62db0200017435b5af797ac).
  ISO MD5 247c80fd05d398e2bfc4899760e20ead. Downloading to Oracle VM.
- Note: `ps2japanredump5` also holds WK1 but is access-restricted (401 without
  archive.org login); the unrestricted item above is the source used.

## Converter

No existing Wrestle Kingdom extractor on GitHub (searched 2026-11-22).
Format is PS2-era YOBJ (xMcacutt/Yukes-YOBJ-Format-Documentation);
repo `tools/yobj2glb/` covers the 2K19 (newer-gen) YOBJ variant — a PS2-YOBJ
adaptor/parser will be built on it and landed in the repo under `tools/`.

## For the gap lane

- Do NOT build/commission models for these 15 names from other sources while
  this lane is in flight — WK is their upgrade path. If any name's WK
  extraction fails, this handoff will be updated with the specific blocker
  and the name returns to the gap lane's build list.
- Misawa is NOT gap-lane scope (separate priority target); his WK1 model
  wires onto his existing game entry as an attire.
- Tenryu appears in BOTH games — WK2's model is the newer one and takes
  precedence if both extract cleanly.
