# Hunt-72 Batch C: real models + wiring for the 10 missing roster originals

All 10 missing ROSTER ORIGINAL characters get real models — nobody stays
procedural, per Mars's 2026-11-21 indie stand-in ruling.

## What lands

| Character | Model | Source |
|---|---|---|
| MARQUIS | Kushida (2K25 port from 2K22) | Rhaziel mod |
| KARMA | QUEEN_TYNESHIA street attire — no new build, existing model in a different attire | in-repo `TYNESHIA_street_repaired.glb` |
| SOLARIS_JUSTICE | Komander 2K23 | JackCrimsonCAWs mod |
| RED_CLOUD | Tatanka 2K19, 2 attires (ch22502 default, ch22504 alt with beaded chest piece) | Joe mod |
| MDICKIE_LEGEND | MDickie source model itself (static) | in-repo `MDICKIE_tinted.glb` |
| CIERRA | Kris Statlander '21, 2K24 | rahmanrefat16 mod |
| NEXUS_PRIME | Nanao Misaki (Robot Alchemic Drive), 2K25 | Crusp mod |
| BRISK_CJ | Lio Rush WK17, 2K22 | dwebb199 mod |
| BLUE_P6 | Keith Lee AEW, 2K24 | Breezus mod |
| CASSIAN_THORNE | Bryan Danielson, 2K22 | Joe mod |

- **Wiring:** `model_sources.json` 96 → 106 characters (status `canon`);
  `roster.json` wired (10 entries); both HTMLs regenerated — 10 new
  `CHAR_MODEL_DEFAULTS` rows, 11 new `MODEL_LIBRARY` rows (250 generated total), 1 new
  `CHAR_ALT_MODELS` row (RED_CLOUD ring2); brick regenerated (106 chars).
  Generator re-run is byte-identical.
- **Gates:** A0–A7 PASS on all conversions — 7/7 MCD, 2/2 JBOY (Tatanka A5
  100.00% both attires; A2 100/100/100/99; A3 all textures match source).
- **Renders:** front + posed Cycles renders for every model, look-checked —
  22 PNGs in `docs/hunt72-batch-c/renders/`.
- **Generator fix:** `apply_bonemap` crashed on the current HTMLs (PR #264's
  merged 2K bone map put `'Chest'` AND `'J_Chest'` on the Spine2 row, so
  neither exact string matched) — fixed with a `#264 form` already-applied
  check, **verbatim identical to the guard in PR #302**, which hit the same
  crash independently (whichever merges first, the other rebases clean on
  this hunk). Also appends the 10 keys to NEW_CANON.
- **Docs + tools:** `docs/HUNT72_BATCH_C.md` (per-character detail, evidence,
  still-owed list) and `tools/hunt72-batch-c/` (wiring builder, Tatanka
  driver + gate, probes, maps, gate reports).

## Evidence notes (the interesting bits)

- **Lio Rush's mod names its base meshes `ObjectN`.** Identity was proven by
  bounds + UV probing (Object9 = body, 87% skin; Object0 = head; Object16 =
  eye; Object12 = caruncle) and the four were renamed to standard 2K names
  in the GLB. M_Body is torso+arms only — the legs live in the tights mesh,
  so A2's thigh/shin regions are N/A there (chest 98% + face 94% carry it).
- **Tatanka's texture rules were derived, not copied** — the 22504 sub layout
  shifts by 2 vs 22502 (extra `u_acce` chest piece + detail mesh); the rule
  table is a union that can only fire on unbound subs. The alt render
  confirms the beaded necklace mapping.
- **Tatanka JOINTS_1 audit** (wave-3i pass-3 lesson): no Brodie-class defect
  — 0.0–0.6 moving-descendant non-J_ weight on gear (vs Brodie's 44.9). No
  pass-3 repair needed; posed renders are clean.
- **Nanao** is a 3-mesh robot (Head/Legs/Shirt, complete as authored); A2 was
  replaced by a direct UV probe (Shirt decisively Vraw) + the render.
- **MDickie** is authored in non-metre units (665.79 units tall); target
  1.80 m, scale 0.0027, bind hook scales at load. Posed == front (static).

## Still owed (not in this PR)

- **KoC2 Eiji Nakota GLB** — owed to the KoC2 lane (Red Cloud uses Tatanka
  per Mars's ruling; Nakota is the fallback). Exact entry in the lane doc.
- **Look direction** for Cierra / Nexus Prime / Brisk CJ / Blue P6 (and the
  final Cassian look) — Mars's call; books contain nothing. Builds are
  labeled best-guess in their bios.
- **Marquis ideal version** (Tripo3D from Mars's likeness) — his call;
  Tripo3D access still pending. Kushida stands in meanwhile.
- **No live in-game check** — gated + render-verified, not yet played in the
  engine. Coordinator smoke test covers it.

## Hunt notes

Trevor Lee (first Marquis pick) was taken by wave 3i — replaced by Kushida.
Dragon Lee (first Solaris pick) was textures-only — replaced by Komander.
Ospreay was not used (Ospreay IS The Aerialist). All picks collision-checked
against the model count + Batch A + D1/D2. No Daz builds (no Daz files exist
in the workspace). Nothing bought.
