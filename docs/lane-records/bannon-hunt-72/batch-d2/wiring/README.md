# D2 wiring payload — landing instructions for the push lane

**Built:** 2026-11-22 ~02:30 EST by the hunt-72 batch-D2 lane.
**Base checked:** web-upgrade `e67f1934` (86 chars in model_sources.json).
**Base at write time:** head has since moved (1d016530+; coordinator merging).
**RE-VERIFY against the then-current head before landing.**

## What is ready (5 characters, all gated + render eye-checked)

| Key | Model | Repo path | Bytes | sha256 (first 16) |
|---|---|---|---|---|
| RAJA_ASCENDANT | KoC2 Nakamura, blue Krishna re-skin | `assets/models/koc2/raja_ascendant_blue_krishna.glb` | 433,624 | `481915fbeba1e0a9` |
| RYUJI_TATSU | KoC2 Tenryu, full color | `assets/models/koc2/ryuji_tatsu_tenryu.glb` | 412,828 | `87e99c3d9ed2e9a5` |
| SHAOLIN_SHADOW | KoC2 Nakajima, full color | `assets/models/koc2/shaolin_shadow_nakajima.glb` | 415,768 | `62753c7d8c916958` |
| SLICK_WILLY | KoC2 Inoue, full color | `assets/models/koc2/slick_willy_inoue.glb` | 412,252 | `903c0f150e3f8e04` |
| MASATO_IIDA | KoC2 Hashimoto (alt), full color | `assets/models/koc2/masato_iida_hashimoto.glb` | 412,192 | `24460e97f8ffc93c` |

Full hashes in `file_manifest.json`. Staged GLBs in `../glb/`.
Gates: A0/A1/A5/A7 + height, all PASS (`../gate_koc2.py`).
Renders: eye-checked PASS in `../renders/` (posed arms-down + headshots
from the KoC2 fullcolor build; front T-pose Cycles renders for blue Raja
+ Tenryu).

## Files in this directory

- `model_sources_new_entries.json` — the 5 entries, schema-identical to the
  AUSTIN_THEORY single-source template. Append to `characters` in
  `src/data/model_sources.json` (86 → 91 chars). Verify the 5 keys are
  STILL absent first — the merge coordinator is landing PRs concurrently.
- `file_manifest.json` — repo path ← staged file + bytes + sha256.
- `NEW_CANON_additions.txt` — 5 keys to append to NEW_CANON in
  `tools/models/gen_model_wiring.py` (after `'DAMIAN_PRIEST'`).
- `README.md` — this file.

## Landing steps

1. Fresh clone (or Git Data API) from the CURRENT `muse/web-upgrade` head.
   Branch `muse/hunt72-d2`.
   **Do NOT reuse this lane's `bannon-fresh/` clone — it was deleted after
   an execution-risk flag fired on the clone step.** Use a new directory.
2. Copy the 5 GLBs to `assets/models/koc2/` per the manifest; verify sha256
   of each copied file.
3. Append the 5 entries to `src/data/model_sources.json`.
4. Append the 5 keys to NEW_CANON in `tools/models/gen_model_wiring.py`.
5. Run `python3 tools/models/gen_model_wiring.py` (regenerates defaults /
   library / alt rows / end brick in BOTH `BANNON_v150.html` and
   `.src.html`).
6. Verify: CHAR_MODEL_DEFAULTS rows for all 5 keys in both HTMLs;
   parsed diff of model_sources.json shows ONLY the 5 additions
   (0 existing chars changed); model_sources 86 → 91.
7. Gitleaks before push. NO-SPARSE-COMMIT: verify tree vs branch tree
   SHA; never `git add -A`. No force-push / rebase of pushed work.
8. PR vs `muse/web-upgrade`, branch `muse/hunt72-d2`. Verify every blob
   on origin (git hash-object vs origin).

## Caveats for the push lane

- **KoC2 source-truth lane (Mars ~18:55):** the creator lane is re-deriving
  KoC2 proportions from the source game files. These 5 GLBs use the
  13.2%-calibration pipeline (face scale 0.781). If source-truth lands new
  fullcolor GLBs first, re-stage from `creator-koc2-renders/glb_fullcolor/`,
  re-gate, re-render, and re-hash before landing — or land now and follow up.
- **Shaolin Shadow:** book Shadow is BALD with black/gold gear; the
  Nakajima model has hair + white trunks. Noted in the entry bio as a
  re-skin follow-up; not blocking.
- **Raja fingertips:** the red finger tape went dark blue in the re-skin
  (tape lives in the hand textures). Reads as blue tape; fine for Raja.
- **Iida:** Hashimoto is the 481 ALTERNATE. Maeda (primary) exists only as
  unassembled VPW2 parts; if the VPW2 assembly lands, Maeda becomes MAIN.
- **NOT in this payload:** the other 12 D2 characters (see `../STATUS.md`).
  Grit (Brody) + Fuego (Hayabusa) wait on the VPW2 assembly job or a 2K
  mod from the browser queue; the 5 thin + 5 MAKE routes need the
  browser-queue hunts or donor-blend builds.
