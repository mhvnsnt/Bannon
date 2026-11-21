# Converter sync — joemashups-wireup ← PR #213

**Date:** 2026-11-21 ~06:30 EST
**Source:** PR #213 `muse/converter-section-lods @ 7c94600740` (converter-fix
fold-in: section-aware `_parse_lods` + gate check A0)
**Trigger:** the JBOY lane finished (PR #216 landed), lifting the read-only
restriction on this workdir. The converter-fix lane had left this workdir's
copies OLD by rule; this sync brings them to the fixed versions.
**Scope:** workdir-only. No repo branch touched, no PR opened (repo copies
land via PR #213 + PR #216). No shipped GLB re-converted.

## 1. Converter files (mcd.py / mcd2glb.py)

Fixed files fetched from PR #213's branch via the GitHub API and hash-verified
against the PR #213 record (~/workspace/bannon-converter-fix/PROGRESS.md +
local_blobs.txt) BEFORE replacement. API-fetched bytes matched the record
exactly.

Inventory: only ONE converter copy existed in this workdir —
`payload/tools/mcd2glb/` (confirmed by filename search + a `_parse_lods`
grep across the whole tree). There were NO root copies of mcd.py/mcd2glb.py
(the "payload + root" phrasing in the brief covered the gate's root copy).

| File | Before (old) | After (fixed, PR #213) |
|---|---|---|
| `payload/tools/mcd2glb/mcd.py` | `4723db8c95c2abec76cf3eddc244e33766c687576bd82404bfa50376df45c967` | `2b8d3b2b583b1f25ac5d4f7bdd4ae81413d6de240b9d71da692eead7a7620583` |
| `payload/tools/mcd2glb/mcd2glb.py` | `acf373281e667e61c86eb4673877311fafabb95591d855df33e4789b3f30fc22` | `35550df205607275bb43b2ecc72f0ffc13d0b3e07d53e6610f9c0f664ff773c6` |

Both compile clean (`python -m py_compile`). Pre-fix copies kept in
`pre213-backup/` (mcd.py, mcd2glb.py, verify_gate.py, verify_gate_payload.py).

## 2. Gate merge (verify_gate.py)

The JBOY gate was NOT overwritten with PR #213's gate (that would have lost
A5/A6). A0 was merged INTO the JBOY variant, and the wave-2 BC7 change was
merged in as well. All merged blocks were spliced byte-exact from the source
files by `verify-sync/merge_gate.py` (never retyped); every anchor asserted
unique before writing.

Three gate copies existed in this workdir:

| Copy | Before | After | Contents |
|---|---|---|---|
| `./verify_gate.py` (root, live JBOY gate) | `40eff8c0e079…` (607 lines) | `d9380c874ad5dd25c7ce3f39444281f581950abaa55b03f0f1a9b4a0cf6ef942` (651 lines) | A0 + A1–A4 + A5 + A6 + BC7 + UV-wrap fix |
| `payload-jboy/tools/mcd2glb/verify_gate.py` | `40eff8c0e079…` (identical to root) | `d9380c874ad5…` (same merged file) | same as root |
| `payload/tools/mcd2glb/verify_gate.py` (PR #198 variant) | `e8e77b5d8605…` (520 lines) | `dbb28cf4a0450965ed7b6e064a9c3eb89c1fedf23b51d69e65eab154f1a43cf6` (564 lines) | A0 + A1–A4 + BC7 |

**Cross-checks proving the merge:**
- The merged payload gate is BYTE-IDENTICAL to the converter-fix lane's
  independently merged wave-2 gate (`dbb28cf4…`) — A0 + BC7, no more, no less.
- Diff of the merged root gate vs the canonical PR #213 gate shows ONLY the
  expected JBOY additions (UV-wrap fix, `check_normals_winding` + wiring)
  and the BC7 hunk — zero A0 mentions remain in the diff (A0 fully merged).
- All three copies compile clean.

**What was preserved:** A0 (every mesh indexed) + A5 (normal/winding
agreement) + A6 (torso-outward, JBOY-only) + the BC7 `dds_load.py` fallback
in A3 (Pillow-only DDS read replaced by `load_dds_image`, same as wave 2) +
all of PR #198's original checks (A1–A4) + the JBOY UV-wrap fix.

**dds_load.py added** (the BC7 fallback module — it did NOT exist in this
workdir; the JBOY gate read DDS via Pillow only): copied from
`~/workspace/joemashups-convert-wave2/dds_load.py` to the workdir root,
`payload/tools/mcd2glb/`, and `payload-jboy/tools/mcd2glb/` — all three hash
`f7d958d217c75d77d175c8618f42caba9fad70392a1dbc49f28ad1d85c1ea7ef`,
matching the wave-2 source. It must sit next to each gate copy (the gate
imports it as a sibling module).

## 3. Verification

All run with the SYNCED converter/gate in this workdir.
Re-runnable: `python3 verify-sync/verify_sync_gate.py` (exit 0 = all pass).
Fresh conversions kept in `verify-sync/` (C_00_sync.glb, C_00_sync_lod0.glb,
gable_base_sync.glb, gable_sync.glb).

### (a) C_00 crowd body — section-aware parse
Parse probe (`probe_parse.py` against the synced mcd.py), all 12 models
indexed, counts EXACTLY the CONVERTER_FIX_REPORT.md numbers:
4572/4665/2694/2046/1554/924/834/396/318/180/192/102. No lod_error.

Full conversion: 12 meshes, 4,693 verts, 6,159 tris, 381,932 B —
BYTE-IDENTICAL to the converter-fix lane's output and to the PR #213
fixture `tests/C_00_fixed.glb` (`53eaab2bae16…`).
`--lod0` conversion: 2 meshes, 181,688 B — BYTE-IDENTICAL to the crowd
lane's `C_00_fixed.glb` (`cc37bc518aae…`).

### (b) Chad Gable regression — character files unaffected
Parse: 7 models, 1752/23694/1839/69498/3312/1752/24942 — exactly the
pre-fix baseline.

| Conversion | Sync output hash | Pre-fix output hash | Result |
|---|---|---|---|
| baseModel alone | `8143fdaa66d2…` | `8143fdaa66d2…` | BYTE-IDENTICAL |
| baseModel + Attire | `2031886bbd86…` | `2031886bbd86…` | BYTE-IDENTICAL |

### (c) Merged gate
- **Negative control:** pre-fix `C_00.glb` FAILS A0 on exactly 11 of 12
  meshes (head: 953 verts, triangle soup by construction) — both the
  crowd-arena copy and the PR #213 fixture `C_00_prefixed.glb`.
  `C_00_LOD0.glb` (head unindexed) also FAILS as expected.
- **Fixed conversions PASS A0:** my sync C_00 full 12/12, C_00 lod0 2/2,
  Gable base+attire 19/19, Gable base-only 7/7; lane + fixture files pass.
- **Regression:** 31/31 render-fixed GLBs PASS A0 in `converted-textured/`
  AND 31/31 in `converted/`.
- **Full-check smoke (all 7 checks):** cm_punk_joemashups — all ok
  (A5 99.74%, A6 skipped as designed for .mcd models). Gangrel gear full —
  A0 24/24, A1 ok, A5 100.00% (121,304/121,304), A6 98.8% outward
  (n=1,735, torso mesh `sub01_yCS_skin`); gangrel_default — A0 19/19,
  A5 100.00% (43,670/43,670), A6 98.8%.
- **BC7 through the gate:** Pillow alone fails on Scott Hall's
  `body_color.dds` ("Unimplemented DXGI format 72", BC7); through the
  merged gate's A3 the same file pixel-matches (body diff 1.5, head
  diff 1.3) — the FFmpeg fallback works via the gate code path.

### Note: A2 on JBOY models (pre-existing, not a merge defect)
A2 (UV orientation) requires an `M_Body` mesh, which JBOY GLBs don't have —
it reports "no M_Body mesh" on Gangrel. Verified identical on the PRE-MERGE
gate from `pre213-backup/`, so the merge changed nothing here; the stored
verification script marks A2 SKIP for JBOY models. A6's torso mesh in the
final Gangrel GLBs is named `sub01_yCS_skin` (not bare `sub01` as the gate
docstring shorthand says).

## Files changed
- `payload/tools/mcd2glb/mcd.py`, `payload/tools/mcd2glb/mcd2glb.py` — replaced with PR #213 fixed versions.
- `verify_gate.py`, `payload-jboy/tools/mcd2glb/verify_gate.py` — merged gate (A0+A5/A6+BC7).
- `payload/tools/mcd2glb/verify_gate.py` — merged gate (A0+BC7; now identical to the wave-2 merged gate).
- `dds_load.py` (new, 3 locations) — BC7 fallback module.
- `pre213-backup/` (new) — pre-sync copies of all replaced files.
- `verify-sync/` (new) — `verify_sync_gate.py` (re-runnable verification),
  `merge_gate.py` (the merge procedure), 4 fresh conversion GLBs.
- `CONVERTER_SYNC.md` (this file).
