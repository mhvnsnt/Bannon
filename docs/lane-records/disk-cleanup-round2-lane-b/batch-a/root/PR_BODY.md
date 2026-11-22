# Batch A: 8 procedural-only characters get real models (14 GLBs)

Batch A of the model-count hunt — Crux, Vince M, Captain Unity, X-Kid,
Agent Canuck, Machine Tiger, Ass-Man Billy, Cold Frost. All 8 were
purely procedural; all 8 now have real models wired as MAIN defaults.

## Models (14 GLBs, 77.5 MB)

| Character | Default | Alt attires |
|---|---|---|
| CRUX (Christian Cage) | Christian 2K22 (JOEMASHUPS) | — |
| VINCE_M (Vince McMahon) | 1998 tank top (Jeb 2K26) | 1998 Suit, 1980s Announcer |
| CAPTAIN_UNITY (D'Lo Brown) | Fully Loaded '98 | Judgement Day '98, No Way Out '98 |
| X_KID (X-Pac) | Syxx 2K25 | X PAC 2022 (2K22 attire on the Syxx base) |
| AGENT_CANUCK (Gedo) | Gedo (Dimma 2K19 .pac) | Gedo KoC2 (textured) |
| MACHINE_TIGER (Kawada) | Kawada (Dimma 2K19 .pac) | — |
| ASS_MAN_BILLY (Billy Gunn) | AEW (Grix 2K19 .pac) | — |
| COLD_FROST (Hase) | Hase KoC2 (textured) | — |

Wiring: model_sources.json 94 → 102 characters; 8 new CHAR_MODEL_DEFAULTS
rows (exactly 1 each, both HTMLs); 14 new MODEL_LIBRARY rows (211 → 225);
4 new CHAR_ALT_MODELS rows; brick regenerated (102 chars, 40 candidates +
5 Numbered). Generator re-run is byte-identical (idempotent); the
generated JS sections parse clean in both files. Based on b740b8b4
(post-#296, wave 3i merged).

VINCE_M is status candidate, null canon_name — game-only manager, ZERO
book hits (Edwin Kennedy is the book's Vince, per ROSTER_GAP_LIST.md).
He was not in the engine at all; the brick registers him. He is
deliberately NOT in NEW_CANON (candidate branch covers him — adding him
would emit his row twice, the THE_MIZ precedent).

## Gates + renders

- .mcd/.mdl 8/8 ship: 7 PASS, 1 waived (announcer A2 — the source
  M_Body is a torso-only slab, so there are no thigh/shin verts to
  sample; chest 100%, face 99%, renders correct).
- .pac 4/4 PASS 10/10 (X PAC's A3 head check differs by design — the
  attire ships its own bearded head texture; the check against it
  passes at diff 1.6).
- KoC2 heights verified against the real wrestlers (Gedo 1.805 m vs
  1.80 m; Hase 1.881 m vs 1.87 m).
- Front + posed renders for all 12 converted models, look-checked
  (fix-up renders re-checked after the repairs below).

## Defects fixed in this PR

- **Crux OOM**: the 2K22 28B BONE layout read a 4.29-billion bone count
  and OOM-killed twice. Fixed by the 28B detection in mcd.py (this PR).
- **Vince '98 + suit "vector" joint**: gloves/shoes bound to a bogus
  joint-0 `vector` (66–77%); repaired via repair_skin.py (joint-0
  share now 0.0%, re-posed renders clean). The gate cannot catch this
  class — a joint-0 gate check is owed to the toolchain owner.
- **Kawada tights**: source body stockier than the tights were fitted
  to; hemmed to clean shorts at y=0.95 (tools/yobj2glb/cut_kawada_tights.py
  reproduces the cut). Full-length tights would need a 26 mm+ push-out
  or a body morph.
- **X PAC 2022**: attire-only .mdl provably pairs with the Syxx 2K25
  base (105 shared bones, 0.00 cm rest diffs). Ships no shoe/wrist
  textures (plain dark boots, documented).

## Converter fixes (permanent, in the repo)

- `tools/mcd2glb/mcd.py`: NOT changed — wave 3i's BONE-variant detection
  (PR #296, merged) supersedes this lane's 28B+33B splice (it covers the
  same layouts plus 2K23+X/2K24x, with a plausibility guard + fail-loud).
  Verified against this lane's files: Attire_f3 → 223 bones, Christian
  → 130 bones, 0 missing.
- `tools/mcd2glb/texture_glbs.py`: Batch A hair colours.
- `tools/yobj2glb/`: jboy_merge_part.py, repair_skin.py,
  texture_jboy_edge.py (wave-3h tools, byte-identical to the 3h branch),
  batch_pac_batcha.py, cut_kawada_tights.py.
- `tools/models/gen_model_wiring.py`: NEW_CANON += 7 Batch A keys;
  apply_bonemap recognizes #264's post-merge bone-map shape.
- `tools/models/merge_wave3j_models.py` (new) + `wave3j-index.json` +
  `roster-meta-wave3j.json`. Note: merge_wave3j fixes a wave-3g bug —
  derive_meta dropped attire_order, so the explicit order never applied.

`mcd2glb.py` is NOT changed: the union's in-attribute fallback there is
subsumed by the repo's post-#264 `skin_data` fallback.

## Failed (honest)

- **Hakushi (Grixf/Shinzaki)**: Mega BLOCKED (API -16 / EBLOCKED from
  two IPs). Not a dead link — Mega-side block. VPW2 assembly is the
  backup (arcade side).
- **Fenix / Chainmail / Nakota**: separate routes, not attempted here
  (Discord lane / VPW2 assembly / KoC2 lane). See docs/WAVE3J_CANON.md.

## Docs

docs/WAVE3J_CANON.md, docs/WAVE3J_CONVERSION.md (full conversion notes,
gates, defects, sources).

## Verification

- Every GLB URL in the HTMLs exists on disk (14/14).
- model_sources.json: exactly the 8 new characters added, 0 removed,
  0 field changes to existing characters (the large diff is the
  (status, key) re-sort the merge script applies).
- Gitleaks clean before push.
