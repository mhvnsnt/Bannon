# Era Attires on Modern Models — Pipeline

**The rule (Mars, 2026-11-22 ~07:14, generalized ~07:15):** old-era looks —
attires, hairstyles, facial hair from the older games — get applied onto the
NEWEST model as ALTERNATE attires. Every wrestler gets the most updated model
we can find, and their old-game looks come along as alternate attires on that
model. Same direction as the full-customization + full-edit orders
(hair/beard/gear swappable), with era looks as a first-class case.

**Attire ordering (Mars):** Tripo3D models Mars put in ALWAYS take the #1
front/default slot (~09:39, regardless of tri counts); everything else sorts
by MODEL QUALITY, highest first (~06:54) — the best (highest-poly) model is
the front/default attire, lower quality sits further back. KoC2 models go
ahead of 3JS procedural models; 3JS procedural stays DEAD LAST.

## The pipeline

### 1. Find the newest model (stock first, then mods, then older 2K source)
- Check 2K26 stock data first (charId in the stock audit / CharMoveSetDataTable
  decode). If the stock `.mcd` is NOT-LOCATED (Tier 4 CAKs), FLAG the gap —
  never fake a 2K26 model.
- Then mods (PWM free first; pre-made parts first). Then older 2K source
  (`.mdl`/`.pac` in the repo under `alt-sources/`).
- If a newer model lands later (stock recovery, pack landing), the era
  transfer re-applies onto it — see §6 Re-base rule. The default re-points;
  the era look follows.

### 2. Find the era look (render the source FIRST)
- KoC2 era look: `glb_fullcolor/` ONLY — `glb_tex/` is face-only textured,
  never stage from it. The full-color bank lives in the creator workdir
  (`creator-koc2-renders/glb_fullcolor/`).
- If the wrestler is NOT in KoC2, the era source is VPW2 (2000, same era) —
  check the VPW2 assembly references in the repo (`assets/reference/vpw2/`).
  Vader is VPW2-only; there is no KoC2 Vader.
- RENDER the era source and record exactly what it wears BEFORE transferring
  anything. The KoC2 model is not always the look Mars named: KoC2's Black
  Tiger is Black Tiger IV (silver mask, WHITE singlet/tights) — the red
  scorpion tights are the Black Tiger II look and came from texture work.
  Never assume; look.

### 3. Hunt check — if a mod already does the era look, wire it
- Search PWM (list endpoint with `search=`; the single-item endpoint returns
  empty) + web before building. The arcade deep-dive (2026-11-22 ~08:55,
  `koc2-newer-models/deepdive.md`) proved NO era-look mods exist for the three
  test cases — all 21 Nakamura mods are 2015+ long-hair, the only close Vader
  listing has a dead Drive source, and only a mask-only Black Tiger artifact
  exists. When the hunt comes back empty, BUILD — do not keep hunting.
- Reference: "KENTA 2003" by Dimma (2K19, PWM id 9923) is a TRUE era match —
  a KoC2-era look on a 2K19 model. Study how it was built when the transfer
  approach is unclear.

### 4. Transfer the look (rig/skeleton stays; the era look is the attire)
Proven methods (one per test case — pick the one that fits the look):

| Method | What it does | Proven on |
|---|---|---|
| **Node-hide + retexture** | Hide mask/outfit nodes, recolor textures (one image changed) | Vader VPW2 2000 (PR #331) |
| **Part graft + texture paint** | Graft a part mesh (YOBJ) onto the base, skinned to the matching joint; UV-probe + paint the attire texture | Black Tiger II (PR #339) |
| **Hair trim + recolor** | Cut hair to the era length, recolor boots/tights | Nakamura KoC2 2004 (PR #342) |

Technique notes (each cost a lane real time — do not relearn them):
- **Hair trim: cut the SCALP CAP too.** The visible side lock is the scalp
  cap, not the hair mesh — trimming only the hair mesh changes nothing
  visible. Cut both meshes to the same level, relative to the model's own
  head top (`head_top − 0.154`), ROUNDED to 3 decimals (an unrounded float
  cut drops the vertex at exactly the cut height). Reusable tool:
  `tools/customize/apply_era_look.py` — verified to reproduce the shipped
  era GLB byte-identically from the ring GLB.
- **YOBJ graft winding:** the YOBJ strip→triangle conversion flips ~49% of
  grafted tris — run a normal-agreement pass (Black Tiger: 2,733 tris fixed).
- **Texture compatibility:** textures from a mod whose `.mdl` files are
  byte-identical (sha256) to the repo source are guaranteed UV-compatible.
- **Drawn graphics must be labeled drawn.** If no source graphic exists
  (e.g. the Black Tiger scorpions), paint it — and say plainly in the PR
  body that it is drawn, never claim it as sourced.
- **Baked-in texture features can't be mesh-trimmed.** A shaved side or
  beard baked into the head texture needs a texture repaint (follow-up),
  not a mesh edit.
- **Bald under the mask:** 2K26 heads are bald under mask meshes (no hair
  mesh) — an unmasked era look loses the hair. Hair-swap follow-up via
  BANNON_CUSTOMIZE once the mask-removal / morph tools land.
- Body morphs (PR #268) ONLY if the era look genuinely needs a body change.
  Do not force them.
- Strip joint-0 `vector` skin weight and redistribute (see repo AGENTS.md).

### 5. Renders (honest renderer only, eye-checked vs the source)
- Front + idle renders, eye-checked against the era source — the era markers
  (hair, boots, pants, mask, colors) must READ.
- Use the tilt-fix lane's honest renderer (`render_bind.py` + `render_idle.py`
  + `idle_pose.json` — real 2K26 idle frame, Entrance clip 8407 f=1355).
- NEVER `render_posed.py` — its fake Euler pose tilts every render ~17°
  sideways (shoulder X +0.6, thigh X −0.5, spine Z +0.3).
- Blender: absolute path `~/workspace/bin/blender-4.0.2-linux-x64/blender`
  under `xvfb-run -a`, with the post-reboot env fixes (see repo AGENTS.md).

### 6. Re-base rule
When a newer model lands for a wrestler who already has an era attire, the
era transfer re-applies onto the new model via the reusable tool — the
default re-points to the new model, the era look follows as an alternate.
The transfer must be expressed as reusable steps (tool + parameters), not a
one-off baked GLB. Example: Nakamura's default re-points to the '15-19 pack
once Mars confirms the pack landing; `apply_era_look.py` re-applies the
young look onto it in one command.

### 7. Gates
Run the repo gate suite on every new GLB (A0–A7 as applicable). All PASS, or
waive with a WRITTEN, SPECIFIC reason in the PR body — no silent waivers.
(A4 waived for Black Tiger: hair intentionally removed, the mask replaces
it. A6 scoped for Nakamura with a written rationale.)

### 8. Wiring + landing
- New character entry in `src/data/model_sources.json` (canon name ONLY from
  `docs/model-mapping/mapping_481.json` — the JSON wins; never invent one) +
  `CHAR_MODEL_DEFAULTS` + `MODEL_LIBRARY` + `CHAR_ALT_MODELS` rows
  hand-spliced into BOTH engine files + the key in `NEW_CANON`.
- DO NOT run a full regen of the engine files — the head is NOT
  generator-clean (~260 lines of pre-existing drift); a regen clobbers
  hand-restored labels. Hand-splice (PR #318 pattern); verify the splice
  against `gen_model_wiring.py`'s emitters + `node --check` + JSON parse.
- Shared GLB paths across characters are fine — the generator keys rows by
  (charKey, URL), so the same file under two characters is a distinct pair
  per character (Vader shares the Cubist's GLB as its default).
- Re-check the head SHA right before pushing (the base moves; a stale base
  silently reverts other lanes' bricks — the #309 lesson). Verify every blob
  on origin. No merges by lanes (the coordinator merges).

## Test cases (2026-11-22)

| Case | Modern base | Era source | Method | PR | Gaps flagged |
|---|---|---|---|---|---|
| Nakamura — young short-hair KoC2 2004 (orange boots, silver pants) | 2K23 port (ScorPioNIXX, PWM 10582) | KoC2 `shinsuke-nakamura.glb` (full-color) + assembled rigged GLB | Hair trim + recolor; reusable tool | #342 | No 2K26 stock 630 in hand; shaved side/beard baked in texture (repaint follow-up); hair stays black (KoC2 is brownish); default re-points to '15-19 pack on confirmation |
| Vader — 2004 gear | Breezus 2K26 Vader RAW '12 (shared w/ THE_CUBIST) | VPW2 2000 (Vader NOT in KoC2) | Node-hide + retexture | #331 | No 2K26 stock 337 in hand; bald under mask (no hair mesh); re-base onto stock 337 when it lands |
| Black Tiger — red scorpion tights (II) + IV | 2K22 Eddie `.mdl` (Eddie was Black Tiger II) | KoC2 `black-tiger.glb` (IV) + texture work (II) | Mask graft + texture paint | #339 | No 2K26 Eddie in hand (118/957); scorpions drawn, not sourced; mask is a 2K19 part (crash warnings in 2K19; clean here) |
| Black Tiger I + III (follow-up) | Same 2K22 Eddie base | Researching (Refat Mark Rocco lead is browser-gated) | Same pipeline | (in progress) | — |

## Known follow-ups
- Re-base all three onto 2K26 stock models when FitGirl/DODI recovery lands
  them (full-pull lane owns recovery; the transfers re-apply).
- Nakamura default re-points to the '15-19 pack once Mars confirms the pack
  landing (landing lane owns the conversion).
- Vader hair follow-up when the mask-removal + body/face morph tools land
  (arcade round-2 lane hunting).
- Nakamura clean-shave head-texture repaint (shaved side + beard baked in).
- Reference image packs (gear/hair/tights/face paint/masks) being gathered
  by the arcade side — feed future era builds when handed over.

## Records
- Program status: `~/workspace/bannon-era-attires/STATUS.md`
- Vader: `~/workspace/bannon-era-attires/vader/WORKLOG.md` (PR #331)
- Black Tiger: `~/workspace/bannon-era-attires/black-tiger/WORKLOG.md` (PR #339)
- Nakamura: `~/workspace/bannon-era-attires/nakamura/WORKLOG.md` (PR #342)
  + reusable tool `tools/customize/apply_era_look.py`
- Arcade deep-dive: `~/workspace/koc2-newer-models/deepdive.md`
  + `newer_models.csv`
