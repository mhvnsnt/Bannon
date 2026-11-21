# Wave-3c conversions (Hunt C): AJ Styles, Ric Flair, Miz, Karl Anderson as main attires

4 mods, 6 attires, 6/6 gated PASS (both gates: A0–A4 + A5/A6), 6/6
look-checked, wired as MAIN attires. CHAR_MODEL_DEFAULTS rows verified
IN THIS BRANCH (both HTML files) — not just a scratch copy.

| Model | Character | Gate | Render |
|---|---|---|---|
| aj_styles/default (Sep 2025, hooded vest) | The Phenom | PASS | PASS |
| ric_flair/clash_of_the_champions_xxxi ('95 butterfly robe) | Donny Jr. (Flair half) | PASS | PASS |
| ric_flair/great_american_bash_97 (red robe) | Donny Jr. (Flair half) | PASS | PASS |
| ric_flair/bash_at_the_beach_97 (blue robe) | Donny Jr. (Flair half) | PASS | PASS |
| the_miz/default ('09, hat + Miz shorts) | Donny Jr. (Miz half) | PASS | PASS |
| karl_anderson/default (G1 Climax 22) | Gunner | PASS | PASS |

Sources (all free public PWM mods, verified byte counts + sha256 on disk):
AJ Styles September 2025 by NotJulian (2K25, basemodel by JOEMASHUPS);
Ric Flair '97 by pudabrown (2K26, 3 attires); The Miz '09 by NicolasSync
(2K25); Karl Anderson G1 Climax 22 by Mark/Rampage (2K23).

## Converter fixes landed in this PR (permanent, per Mars's rule)

1. **.mdl skeletons were silently dropped** (mcd.py). The 2K23 Anderson
   mod ships .mdl files; the converter claimed .mdl support but exported
   them UNRIGGED (0 joints). Root cause: .mdl puts the BONE count at b+12
   (not b+16) with 32B records [u16 idx][i16 parent][6f][u32 flags], and
   the skin palette field is the 0xFFFF sentinel (not a bone count).
   Fixed + regression-proven (5 .mcd GLBs byte-identical). Anderson now
   converts with a 199-joint skeleton + skin weights. Unblocks every
   future 2K15–2K24 .mdl mod (wave 3a has two 2K23 mods).
2. **AJ jacket aliases** (texture_glbs.py): jacket_nohood + hoodup →
   jacket (all three meshes share the ONE "jacket" material in the .mtls).
3. **Anderson eye aliases** (texture_glbs.py): eye_r + eye_overlay → eye
   (2K23 .mdl eye naming). Verified with a head close-up: white sclera +
   brown iris on both eyes.
4. **Flair Clash s_belt** (texture_glbs.py): the robe tie has NO texture
   in the source — intentional near-black flat (0.08,0.08,0.08), the
   robe's color.
5. **Gate A2 .mdl names** (verify_gate.py): accepts `body`/`head`
   alongside `m_body`/`m_head` (same checks, same thresholds).
6. **Generator robustness** (gen_model_wiring.py): NEW_CANON + 4 wave-3c
   keys; skips (logs) keys missing from model_sources.json instead of
   crashing when a NEW_CANON character's PR hasn't merged yet.

Full detail: docs/WAVE3C_CONVERSION.md. Canon notes: docs/WAVE3C_CANON.md.

## Flags for Mars / the parent

- **Anderson is bald in the mod** (no hair mesh in the source .mdl files);
  the real G1-2012 Anderson had short dark hair. Source-faithful as
  shipped; the Bullet Club 2014–2016 Anderson (the hunt list's true
  default) is the model that should carry hair.
- **Donny Jr. default is the Flair Clash robe** (oldest Flair in hand).
  The Miz '09 IS in its default window (2006–2010) — Mars can flip the
  default to the Miz half if he prefers it to lead.
- **Placeholder defaults:** AJ's true default is 2002–2005 TNA; Flair's
  is the 1980s NWA robe; Anderson's is 2014–2016 Bullet Club. Each
  becomes the default when it lands.
- **Merge order:** this PR vs PR #215/#216 conflict on shared tools
  (newest wins — this PR's mcd.py + verify_gate.py + texture_glbs.py +
  gen_model_wiring.py supersede them) + model_sources.json/HTML
  (re-run merges in order). Whoever merges second rebases.
- **Gate note:** no single gate version has A0 + A5/A6 yet — PR #215's
  gate has A0, PR #216's has A5/A6. This lane ran BOTH (6/6 PASS on
  each). The gate merge is still owed (a follow-up lane's job).
