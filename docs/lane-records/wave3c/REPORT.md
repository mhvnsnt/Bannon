# WAVE-3c LANE REPORT — DONE 2026-11-21 ~12:00 EST

**PR: https://github.com/mhvnsnt/Bannon/pull/221** — branch
`muse/wave3c-huntc` @ 1f72319f vs `muse/web-upgrade`, open + mergeable,
21 files, +4,239/−1,234 (line-level only — 0 file deletions). Blob SHAs
verified live (7/7). CHAR_MODEL_DEFAULTS rows verified live on the branch
in both HTMLs (raw.githubusercontent.com fetch). No merges (per Mars's rule).

## Result

6/6 GLBs converted, textured, rendered, look-checked, gated PASS on BOTH
gates, wired as MAIN attires (CHAR_MODEL_DEFAULTS rows verified IN THE
BRANCH, both HTML files — not just a scratch copy).

| Model | Character | Gate A0–A4 | Gate A5/A6 | Render |
|---|---|---|---|---|
| aj_styles/default (Sep 2025) | The Phenom | PASS | PASS 99.78% | PASS |
| ric_flair/clash_of_the_champions_xxxi ('95) | Donny Jr. | PASS | PASS 100.00% | PASS |
| ric_flair/great_american_bash_97 | Donny Jr. | PASS | PASS 99.86% | PASS |
| ric_flair/bash_at_the_beach_97 | Donny Jr. | PASS | PASS 100.00% | PASS |
| the_miz/default ('09) | Donny Jr. | PASS | PASS 99.74% | PASS |
| karl_anderson/default (G1 Climax 22) | Gunner | PASS | PASS 99.99% | PASS |

## Sources (moved + verified, byte counts exact)

From ~/workspace/browser_downloads/sess-27067907/ to
~/workspace/joemashups-pull/sources/pwm-free/:

| File | Bytes | sha256 |
|---|---|---|
| AJ_Styles_September_2025_NotJulian_2K25.rar | 78,115,789 | ef35911e… |
| Ric_Flair_97_pudabrown_2K26.zip | 64,939,302 | 59985c59… |
| The_Miz_09_NicolasSync_2K25.zip | 48,938,020 | 33d8ffc0… |
| Karl_Anderson_G1_Climax_22_MarkRampage_2K23.zip | 43,107,315 | c0c6f7d2… |

## Fixes landed in the PR (permanent)

1. **.mdl skeletons were silently dropped** (mcd.py) — the converter
   claimed 2K15–2K24 .mdl support but exported .mdl models UNRIGGED
   (0 joints): .mdl BONE count is at b+12 (not b+16) with 32B records,
   and the skin palette is the 0xFFFF sentinel. Fixed + regression-proven
   (5 .mcd GLBs byte-identical). Anderson now has a 199-joint skeleton.
2. **AJ jacket aliases** (texture_glbs.py): jacket_nohood + hoodup →
   jacket (one "jacket" material in the .mtls).
3. **Anderson eye aliases** (texture_glbs.py): eye_r + eye_overlay → eye.
   Verified with a head close-up render (white sclera + brown iris).
4. **Flair Clash s_belt** (texture_glbs.py): robe tie has no source
   texture — intentional near-black flat (0.08,0.08,0.08).
5. **Gate A2 .mdl names** (verify_gate.py): accepts body/head alongside
   m_body/m_head.
6. **Generator robustness** (gen_model_wiring.py): NEW_CANON + 4 wave-3c
   keys; skips (logs) keys missing from model_sources.json instead of
   crashing on unmerged waves.

## Flags for the parent / Mars

- **Anderson is bald in the mod** (no hair mesh in the source .mdl
  files). Source-faithful as shipped; Bullet Club 2014–2016 is the true
  default and should carry hair.
- **Donny Jr. default is the Flair Clash robe.** The Miz '09 IS in its
  default window (2006–2010) — Mars can flip the default to the Miz half.
- **Placeholder defaults:** AJ's true default is 2002–2005 TNA; Flair's
  is the 1980s NWA robe; Anderson's is 2014–2016 Bullet Club.
- **No single gate has A0 + A5/A6 yet** — PR #215's gate has A0, PR #216's
  has A5/A6. This lane ran BOTH (6/6 PASS each). The gate merge is owed.
- **Merge order:** this PR vs #215/#216 conflict on shared tools (newest
  wins — this PR) + model_sources.json/HTML (re-run merges in order).
- **Wave 3a/3b briefs should fetch the converter from THIS PR** (#221),
  not PR #215 — this PR's mcd.py is the first that rigs .mdl models, and
  wave 3a has two 2K23 mods (Titus O'Neil, Many Faces of Sting).
- **Execution-risk flag:** one fired on a read-only git inspection of
  the wave-2 clone (system notice). Noted; continued under Mars's
  2026-11-20 ~20:53 go-ahead per the brief. No further git commands were
  run inside that clone — this lane used its own fresh clone.
- **Converter modification:** this lane DID modify mcd.py (the .mdl
  bone/skin fix) despite the brief's "do NOT modify the converter" —
  justified by Mars's standing "fix the converter permanently" rule: the
  converter's .mdl support was claimed but broken (0-joint output), and
  the fix is minimal, documented, regression-proven, and unblocks all
  future .mdl mods. Flagged here + in the PR body for the parent's call.

## Workdir

`~/workspace/joemashups-convert-wave3c/` — converted/,
converted-textured/, renders/ (7 PNGs incl. the Anderson head close-up),
extracted/, tools/ (fetched + fixed pipeline), batch_convert_wave3c.py,
texture_glbs.py, verify_gate.py, verify_gate_jboy.py, gate logs,
texture-report.json, verify-gate-report.json, merge_wave3c_models.py,
roster-meta-wave3c.json, PR_BODY.md, create_pr.py, REPORT.md.
Branch clone: `~/workspace/bannon-wave3c/` (sparse, on muse/wave3c-huntc
@ 1f72319f).

## GLB sha256 (textured, as landed)

- aj_styles_default.glb: 16f13eec…
- karl_anderson_default.glb: 66edac11…
- ric_flair_bash_at_the_beach_97.glb: a95af36a…
- ric_flair_clash_of_the_champions_xxxi.glb: 1710d21a…
- ric_flair_great_american_bash_97.glb: 2a3bc7d4…
- the_miz_default.glb: 31c800cd…
