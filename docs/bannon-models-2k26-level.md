# Bringing the owner's models to 2K26 level — Triple 3D (Tripo) audit + upgrade plan

Date: 2026-11-23. Owner's words: his Triple 3D models are "pretty much just statues"
compared to the 2K26 models — he wants them closer to 2K26 level, rigged and built
better, WITHOUT replacing them. Original attires stay his Triple 3D models unless he
edits them; LATER attires MAY be made from 2K26 Create-A-Superstar templates.

Rule for everything in this plan (owner, 2026-11-23): 2K26 stuff working FIRST, the
industry-standard way 2K26 does it, then the owner's own stuff builds ON TOP. Same here:
his characters get the 2K26 rig first, so 2K26 animations drive them, and his
physics/mechanics layer on top of that.

## (a) What "Triple 3D" models are

**"Triple 3D" is Tripo 3D — models made with Tripo AI / Tripo3D Studio.** It is the
owner's spoken rendering of "Tripo 3D". Evidence:

- The phrase "Triple 3D" appears NOWHERE in writing: 0 hits in the repo on either
  branch (main, `muse/web-upgrade`) and 0 hits in the full workspace sweep
  (`*.md`/`*.txt`/`*.json`/`*.html` + filenames). It is only ever spoken.
- The owner himself said "tripo 3d": `tools/models/tripo_session.cjs` (main) quotes
  him verbatim — *"could hook up my tripo 3d account to this through logins and not
  API keys"* — the tool logs into his own Tripo account at tripo3d.ai to pull his models.
- "Statues" matches word-for-word: `tools/statue-to-game/PIPELINE.md` opens *"You make
  'statue' models with Tripo AI — they look great standing still, but they can't move,
  fight, or play."* And `assets/models/CANON_MODELS.md` states *"Every Tripo GLB ships
  zero skinned bones."* That is exactly the defect the owner described.
- The repo has a full Tripo toolchain (187 code-search hits for "Tripo"):
  `tools/statue-to-game/` (intake → cleanup → auto-rig → skinning → verify, 7 gates),
  `tools/tripo/` (`generate.mjs`, `gen_prompts.json`, `pull_library.mjs`),
  `tools/models/tripo_session.cjs`, `tools/tripo-pull/tripo-pull.py`,
  `tools/unirig/tripo_normalize.cjs`.

**Where they live:** repo `mhvnsnt/Bannon`, `assets/models/` — identical on main and
`muse/web-upgrade`: **135 GLBs, 227,375,244 B total (~227 MB)**. Identity manifest:
`assets/models/CANON_MODELS.md` (5,841 B). These are the owner's own original/book
characters, generated in Tripo and uploaded by him (filenames were generic, so identity
was established from baked texture-atlas material UUIDs).

Named canon Tripo models (from `CANON_MODELS.md`): BANNON (`BANNON.glb`, 474,584 B;
+ `BANNON_muscular.glb`), MAIME (471,300 B; + `MAIME_tattered.glb`), ONYX (717,232 B;
+ corset, straightjacket, street attires), CAIN ELIAS (ring / snakeskin / gear /
godwithin attires), STICKUP, CIPHER (+ feral, minion), ECHO, CODY (sober/stressed/
gear), HALL NIGHTER, STATIC (+ alt), TYNESHIA (+ street), PABLO (+ blackreign,
goldenbull), EDWIN KENNEDY (+ unchained), MASTER SENSEI (+ rose), EL TORO DE ORO,
JAGER (+ beard, coat), KOBRA, HOLLOW, WRECK PATTERSON (attires 2/3, godwithin),
STAN COMBS, AARON RUBEN, TRIPLE XXX (suit/tights/trunks attires), TITAN, BRUTUS, VIPER.

**What Triple 3D is NOT:**
- Not "Triple Threat" — a match type. Not Triple XXX — a wrestler character
  (rivalry with Hall Nighter, canon/06); name coincidence only.
- Not Cape Jones "Model Jones / 3D Jones" — different project, different character
  (the 3D model of Jones in Blender). No Tripo link; Jones is not a Bannon character.
- Not the No-Mercy-donor "originals" — separate build path
  (`tools/models/build_originals.py`: No Mercy donor GLB + CAW head).
- Not the 83-of-121 procedural-only roster characters. That count is a
  MODEL_LIBRARY-wiring count (38 have a GLB listed in the engine library, 83 have
  only the procedural Three.js body), NOT a repo-file count — e.g. `SOMBRA_NEGRA.glb`
  (21,181,932 B) exists in `assets/models/` yet counted among the 83 because it
  wasn't listed in MODEL_LIBRARY in that engine copy. The Tripo models above are real
  GLBs; the 83 are characters with only a code-generated body.

**Open caveats (do not close without evidence):**
1. No source literally writes "Triple 3D" — identification rests on phonetics +
   the owner's quoted "tripo 3d account" + the statue description matching Tripo
   output exactly. A one-line owner confirmation ("yes, Tripo") closes it.
2. Per-file provenance for all 135 GLBs is not individually verified — outliers in
   the same folder may have other sources (e.g. `TARZANIAN_DEVIL_dec.glb`,
   `SOMBRA_NEGRA.glb` 21 MB, `STICKUP_HQ.glb` 83.7 MB).
3. The 8 game-only fighters (VIPER, KAGE, BRUTUS, ZEPHYR, MORTUS, RONIN, TITAN,
   GOLEM): `docs/MODEL_GEN_STATUS.md` (2026-07-13) says generation was blocked
   (Tripo 0 credits, every generate code 2010; HF image→3D one HF_TOKEN away), yet
   BRUTUS/TITAN/VIPER GLBs now exist and the other five exist only as ~190 KB
   `*_rigged.glb` files. Which path produced them is not established.
4. No Tripo GLB exists in the workspace to measure directly (see §c) — per-file
   Tripo measurements are still owed (Step 0 of the plan).

## (b) The 2K26 model spec — measured from the real files

Measured 2026-11-23 with a fresh GLB parser (JSON chunk + accessors); full table in
`~/workspace/bannon-2k26-model-spec-measured.md`. 7 files, 0 embedded animations in any.

| File | Size | Meshes | Verts | Tris | Joints | Nodes | Materials | Images |
|---|---|---|---|---|---|---|---|---|
| referee_f_10 web | 4,883,812 B | 10 | 10,198 | 16,169 | 177 | 188 | 10 | 4 |
| referee_f_10 main | 766,436 B | 10 | 10,198 | 16,169 | 177 | 188 | 1 | 0 |
| referee_2_20 web (bald man) | 1,781,928 B | 9 | 8,547 | 14,736 | 175 | 185 | 9 | 3 |
| Finn Balor 2019 textured | 4,998,484 B | 17 | 50,134 | 71,927 | 177 | 195 | 17 | 12 |
| Big Cass textured | 8,307,960 B | 14 | 57,745 | 90,344 | 175 | 190 | 14 | 11 |
| Elias textured | 6,729,820 B | 19 | 48,590 | 72,333 | 310 | 330 | 19 | 12 |
| Enzo Amore textured | 6,977,520 B | 20 | 46,280 | 72,224 | 462 | 483 | 20 | 16 |

Provenance caveat: Finn/Cass/Elias/Enzo are **2K19-era mod ports** run through the same
converter as the 2K26 referees. Their rig matches the 2K26 referees joint-for-joint, so
the rig spec carries over — but tri/texture counts are 2K19-era, not verified 2K26.
No true 2K26 wrestler GLB was measured: `assets/models/2k26/aj_styles/
aj_styles_default.glb` (6,674,324 B) exists in the repo but the connector withholds
binary fetches and anonymous raw returns 404 (private repo) — needs a signed-in
browser download.

### The rig — what makes it move instead of standing like a statue

The base rig is **identical on all 6 models**: 100 `J_` joints + 74 `H_` helpers +
`vector` = **175 joints**; haired models add `J_Hair` + `J_Hair_b` = 177. Elias (310)
and Enzo (462) add ONLY hair-chain joints (+133 / +285). Finn adds 2 `YCL_AP` jacket
nodes. All: 1 skin, skeleton root node 2.

- **Spine:** 4-link torso `Hips → Spine1 → Spine2 → Chest`, plus Neck, Head.
- **Arms:** Clavicle, Shoulder, Elbow, Wrist per side.
- **Fingers:** 19 articulating joints per hand (Index/Middle/Ring/Pinky F0–F3,
  Thumb F1–F3) + 5 tip stubs = 48 total, 38 articulating.
- **Legs:** Leg, Knee, Foot, Toe + toe stub per side, plus `J_FootIK_L/R` for
  planted feet.
- **Face:** Eye_L/R, Jaw, Tongue1–4, lower/upper Teeth (+ hair joints if haired).
- **Helpers (74, identical on every model)** — this is the weight: twist bones
  (elbow tw01/02, neck tw, bicep, delt, shoulder pad), jiggle bones
  (Lat/Pec/Gut/Quad_Jig, 9), 8 collar RBF pairs for shoulder deformation, 8
  leg-volume bones (B/S/F/C per leg), knee/hip offsets.
- **Rig/control nodes:** `J_Root, J_Dock, J_Opponent, J_Cam1/2, J_anim_origin`.
- Weight comes from the 4-link spine + full fingers/toes + FootIK + the 74 helpers
  doing secondary motion (jiggle/twist/RBF/volume), with weights summing exactly
  to 1.0 on every vertex checked. A statue lacks all of it: no joints, no skinning,
  no helpers, no IK, no facial rig.

### Skinning

- Source `.mcd` per-mesh slot count N is **1–8** (max-8 confirmed). **But the GLB
  drops influences:** the converter (`mcd2glb.py`) exports only the **top 4 by
  weight** as JOINTS_0/WEIGHTS_0 (VEC4), redistributing dropped weight to the dropped
  bone's nearest kept ancestor, renormalizing only as fallback. Converter's own
  measurement (Cody/CM Punk): body mean dropped mass 2.3% (max 34%), jacket mean
  7.7%, 84% of jacket verts affected. The "16-influence" converter name is a
  misnomer. Max influences/vertex in the GLB = **4 everywhere** (by construction).
- Influence distribution (nonzero weights/vertex), referee_f_10: 4,355×1, 1,967×2,
  630×3, 3,246×4. Finn: 25,548 / 8,368 / 3,198 / 13,020.

### Texture sets

- **All materials are baseColor only.** No normal, metallicRoughness, emissive, or
  occlusion map is referenced in any of the 7 files. Source `_nrm` normal maps exist
  but are NOT wired yet. (Honest parity note: the 2K26 GLBs are baseColor-only
  today too — the upgrade target is the baseColor layout, not a PBR set 2K26
  itself doesn't ship in GLB.)
- **Referee:** body_color PNG 2048×2048 (1,258,062 B); hair_color PNG 2048×1024,
  2,824,891 B; eye_color JPEG 64×64 (1,115 B); head_caruncle_color JPEG 512×512
  (25,047 B). `jm_body` / `jm_hair` are alphaMode MASK; mouthbag/teeth/tongue/
  u_acce/eyelash are flat (no texture).
- **body_color layout:** striped shirt laid flat across most of the sheet, skin-tone
  panels down the right side (arms/legs), dark collar/shoe regions across the top,
  WWE badge on the chest.
- **hair_color layout:** vertical hair-strand card strips across the sheet, bun
  whorls (3 circular swirls + fan shapes) down the right edge, transparent
  background, MASK alpha. Hair is strand cards + bun.
- **Wrestlers:** per-garment maps, mostly JPEG 1024–2048 (body 2048×1024, head
  2048×2048, eye 512×512, shoes/bottoms/tops/jacket/wrists/kneepads/underwear),
  hair PNG 1024×1024, combinations PNG 1024×512. 11–16 maps per wrestler.
- Wrestlers carry **4.5–5.5× the tris** of referees (72–90k vs 14.7–16.2k), all of
  it attire: body mesh identical 23,168 tris (Finn/Cass/Enzo), head ~8.3k, teeth
  7,898, hair 6.9–9.6k, Finn jacket 9,242, Cass shoes **27,760 tris — one mesh
  bigger than a whole referee**.

## (c) Gap audit — Tripo models vs the 2K26 bar

**Measurement limit, stated plainly:** no Tripo GLB exists in the workspace and the
GitHub connector withholds binary fetches, so no Tripo file was parsed with the GLB
parser in this lane. The audit below rests on the repo's own manifests
(`CANON_MODELS.md`, `tools/statue-to-game/PIPELINE.md`, `docs/MODEL_GEN_STATUS.md`)
plus the measured 2K26 spec above. Step 0 of the plan closes this by measuring real
Tripo files before any rig work starts.

| Area | 2K26 bar (measured) | Tripo model today (repo's own words) | Gap |
|---|---|---|---|
| Bones | 175 joints (100 J_ + 74 H_ helpers + vector); 177 haired; up to 462 with hair chains | **Zero skinned bones** in every raw Tripo GLB (`CANON_MODELS.md`). Best existing state: 15-part named split (`pelvis/chest/head/shL/shR/elL/elR/haL/haR/hipL/hipR/knL/knR/ftL/ftR`) driven by the engine loader, or 16-bone Mixamo skeleton via `tools/rigready/skin.cjs` v4.2 (Batches 2–4) | 0 → 175. Even the best current state (16 bones) is ~1/11 of the bar: no fingers (38 articulating in 2K26), no toes, 2 torso links vs 4-link spine, no face rig, no twist/jiggle/RBF/volume helpers, no FootIK |
| Skinning | Weights sum exactly 1.0; top-4 export; shoulder deformation via collar RBF + twist bones | Raw: none (statue). v4.2: geodesic weights + anatomical clamps, auto-skin proven on 15 owner models | Needs full skinning pass + arm probes; shoulder webbing/tearing is the known failure mode (`PIPELINE.md` stage 5) |
| Triangles | Wrestlers 72–90k tris; referees 15–16k | Tripo statues "often 500k+ triangles" (`PIPELINE.md`); HALL NIGHTER ~970k verts, decimation pass queued (`CANON_MODELS.md`) | ~5–10× overweight; decimation to the 2K26 band is mandatory, and the phone budget (~150k tris/scene) makes it load-bearing for the FPS fix |
| Textures | Per-garment maps or one body sheet 2048×2048 + hair 2048×1024 strand cards + eye 64×64 + caruncle 512×512 | Single baked texture atlas per model (identity is established from the atlas material UUID). v4.2 batches carry multi-texture PBR (normal+base+metallic) | Same pixels, wrong layout: the atlas must be re-laid-out into the 2K26 sheet layout (body/hair/eye/caruncle) so parts are swappable and hair is strand cards; identity (the atlas pixels) is preserved, not repainted |
| Movement | Full skeleton + helpers + FootIK; animations retarget onto it (anim-live seam) | 15-part split moves coarsely via the engine's REST skeleton; single-mesh files "load but stay a static prop until a rigready export" (`CANON_MODELS.md`) | Single-mesh Tripo models (BANNON_muscular, ONYX, ONYX_corset) cannot move at all today; rigready ones move like a hinged doll, not with weight |
| Attires | Per-garment meshes/textures, swappable | Original attires = the Tripo model itself; later attires may use 2K26 CAS templates (owner direction) | Attire system is the second track, not part of the rig upgrade |

**What is already built (do not redo):** the statue-to-game pipeline
(`tools/statue-to-game/`: intake `mesh_intake_check.py`, `verify_character.py`
7 gates G1–G7, `INTEGRATIONS.md`, `fetch_mocap.py`, `weight-paint-pwa/`,
`probe_shoulders.py`, runbook `AGENTS.md`); `tools/rigready/skin.cjs` v4.4
(auto-skin, A-pose rigger, proven on 15 owner models); `tools/tripo/` generation +
pull; the engine's `_bindFighterGltf` 15-part detection (works today, keep as
fallback); v4.2 auto-skin batches (Batches 2–4 in `CANON_MODELS.md`).

**The 3 biggest gaps, in plain words:**
1. **No bones at all.** A 2K26 wrestler has 175 joints; a raw Tripo model has zero.
   That is the whole statue problem — nothing inside it can bend.
2. **Way too heavy.** Tripo statues run 500k+ triangles; a 2K26 wrestler is
   72–90k. They have to be slimmed down before a phone can even hold them.
3. **One flat picture instead of a proper set.** 2K26 splits the look into
   body/hair/eye sheets; Tripo bakes everything into one atlas, so nothing is
   swappable and hair can't be strand cards.

## (d) Upgrade plan — ordered, his models stay his

**Step 0 — Measure the real thing first (before any rig work).**
Download 3 representative Tripo GLBs via the signed-in browser route (connector
withholds binaries): `BANNON.glb` (named-part rig), `ONYX.glb` (single-mesh, needs
rigready), `CAIN_ELIAS_gear.glb` (v4.2-skinned, 16-bone). Parse each with the same
GLB script used for the 2K26 spec (meshes, verts, tris, joints, skins, materials,
images + dimensions) and run `tools/statue-to-game/mesh_intake_check.py`. Proof:
a numbers table next to the 2K26 table. If the numbers contradict this audit,
the audit gets corrected, not the files.

**Step 0 status (2026-11-23): owner confirmed "Triple 3D" IS Tripo — identification
closed. Downloads are the blocker: the connector withholds binaries, so the three
files must come via the signed-in browser route. Exact download spec, parse
commands, and the empty measurement table are staged at
`~/workspace/bannon-models-2k26-level/step0/README.md`; the measure script is
staged alongside it as `measure_glb.py`. Confirmed filenames/sizes from
`assets/models/CANON_MODELS.md`: `BANNON.glb` 474,584 B (named-part rig),
`ONYX.glb` 717,232 B (single-mesh), `CAIN_ELIAS_gear.glb` (Batch 3, 16-bone
Mixamo, size not in record). No Tripo GLB has been parsed yet — the table above
is still empty until the downloads land.**

**Step 1 — Cleanup / decimate (PIPELINE stage 2, existing tool).**
Scale to real-world size (1.4–2.2 m, G6), stand on the ground, A-pose check,
decimate into the 2K26 band (wrestlers 72–90k tris; HALL NIGHTER's ~970k verts
first). Nothing about how it looks changes. Proof: intake re-run shows right
height + sane tri count. Start with BANNON (the title character), then MAIME,
then ONYX.

**Step 2 — Re-rig to the universal 2K26 rig (the core step).**
Replace the 15-part split / 16-bone Mixamo skeleton with the 2K26 base rig:
100 `J_` joints + 74 `H_` helpers + `vector` = 175 joints (177 haired, + hair
chains where the character has hair). Build on `tools/rigready/skin.cjs` v4.4
(A-pose rigger, proven on 15 owner models) with the joint map retargeted to the
2K26 `J_` names — or Rigify/Mixamo/AccuRIG per PIPELINE stage 3, then rename
joints to the 2K26 map. Keep the 15-part split working as fallback (the engine
already drives it); the 2K26 rig is the upgrade, not a replacement of the file.
The point of using the 2K26 rig itself: the same retarget + anim-live seam that
plays 2K26 animations on 2K26 models then plays them on his characters — that is
how "2K26 animation first, his physics on top" works for his own people. Proof:
`verify_character.py` G2 raised to the 2K26 bar (175 joints, fingers, 4-link
spine, FootIK present) + side-by-side render vs referee_f_10, eye-checked.

**Step 3 — Skin to 2K26 level (PIPELINE stages 4–5).**
Paint weights (Blender first pass), every vertex summing to 1.0 (G3). Arm probes
15°/30°/45°/60°/90°, worst triangle stretch < 3× (G4). Shoulder fixes in the
guided weight-paint tool ONLY on flagged spots (owner's hands, plain words).
Note on influences: the GLB converter exports top-4 only — keep VEC4 export for
parity with the 2K26 GLBs; revisit JOINTS_1/WEIGHTS_1 (5–8 influences) only if
shoulder probes fail, since the source `.mcd` max is 8. Proof: probe renders +
G3/G4 pass.

**Step 4 — Texture sets in the 2K26 layout.**
Re-lay the baked atlas into the 2K26 sheets — body 2048×2048, hair 2048×1024 as
strand cards + bun where the character has hair, eye 64×64, caruncle 512×512.
Same pixels, new layout: identity is preserved, nothing is repainted. Where v4.2
already carries multi-texture PBR (normal+base+metallic), keep it; do not chase
PBR the 2K26 GLBs don't ship (baseColor-only today, `_nrm` not wired). Proof:
eye-check of the sheets vs the 2K26 referee sheets + rendered turntable.

**Step 5 — Teach it to move (PIPELINE stage 6).**
Retarget real clips onto the new rig — 2K26 clips through the anim-live seam
first (walk/idle first: the owner complaint is no stepping, no weight), then
fight moves; Mixamo/CMU/Quaternius as the free fallback per `INTEGRATIONS.md`.
Proof: one preview video per clip (walk, idle, then a move), then in-game play —
the in-game model audit lane (running 2026-11-23 07:59 EST) is the consumer of
this proof: models must stand and look perfect IN GAME, move and locomote like
2K26, so attacks look correct when they fight.

**Step 6 — Verify + owner approval (PIPELINE stages 8–9).**
Full 7-gate suite (`verify_character.py`, G2 at the 2K26 bar) + turntable render +
one animation preview. Nothing ships without the owner's eyes. Then land via the
merge route (workspace first, buckets, engine rebuild) — no direct repo writes —
with MODEL_LIBRARY wiring so the upgraded GLB is what the game loads.

**Step 7 — Attires (separate track, owner direction).**
Original attires stay the upgraded Tripo models. LATER attires may be built from
2K26 Create-A-Superstar templates — owner picks which characters/attires, one at
a time. Do not start this until the base rig (Step 2) is proven on BANNON.

**Step 8 — The 8 game-only fighters (owner-side unblock, not engineering).**
VIPER/KAGE/BRUTUS/ZEPHYR/MORTUS/RONIN/TITAN/GOLEM need generation compute: Tripo
credit top-up (fastest) or `HF_TOKEN` for the free HF pipeline (GPU priority) or
deploy `forge_server/` to a GPU. Once a GLB exists, it enters this same pipeline
at Step 1. Do not present them as blocked on engineering — they are blocked on
an owner-side unblock.

**Order of characters:** BANNON first (title character, proves the rig), then
MAIME, then ONYX (single-mesh → rigready → full rig is the hardest path, proves
the single-mesh case), then CAIN ELIAS / STICKUP / CIPHER / ECHO, then the rest
of the canon set. One character proven end-to-end (Steps 0–6) before the next
starts — prove small first, never send a broken cut.

## Sources

- Discovery: "Triple 3D" = Tripo 3D (repo code search 0 hits for the literal
  phrase; owner quote in `tools/models/tripo_session.cjs`; `PIPELINE.md` statue
  language; `CANON_MODELS.md` "zero skinned bones"); `assets/models/` 135 GLBs,
  227,375,244 B, identical on main + `muse/web-upgrade`.
- 2K26 spec: `~/workspace/bannon-2k26-model-spec-measured.md` (7 GLBs parsed).
- Pipeline (existing, build on it): `tools/statue-to-game/PIPELINE.md` (+
  `AGENTS.md`, `mesh_intake_check.py`, `verify_character.py` G1–G7,
  `INTEGRATIONS.md`, `weight-paint-pwa/`); `tools/rigready/skin.cjs` v4.4;
  `tools/tripo/`; `assets/models/CANON_MODELS.md`; `docs/MODEL_GEN_STATUS.md`.
- Owner direction: 2026-11-23 — statues vs 2K26, bring them closer without
  replacing; later attires may use CAS templates; originals stay Tripo.

## Step 0 results — MEASURED 2026-11-23 08:18 EST (real files, not estimates)

Downloads verified: BANNON.glb 474,584 B, ONYX.glb 717,232 B, CAIN_ELIAS_gear.glb 558,992 B (browser download from muse/web-upgrade, assets/models/). Parsed with step0/measure_glb.py.

| Model | Tris | Verts | Meshes | Skins / joints | Images | Animations |
|---|---|---|---|---|---|---|
| BANNON.glb | 17,984 | 13,560 | 15 named parts (pelvis, chest, head, shL/R, elL/R, haL/R, hipL/R, knL/R, ftL/R) | 0 skins, 0 joints | 1 webp 83,058 B | 0 |
| ONYX.glb | 17,999 | 13,650 | 1 single mesh | 0 skins, 0 joints | 1 webp 170,802 B | 0 |
| CAIN_ELIAS_gear.glb | 18,000 | 11,457 | 1 mesh (body_xfer) | 1 skin, 58 joints (16-bone Mixamo + full finger chains + 15-part nodes) | 3 webp (31,650 + 118,066 + 70,018 B) | 0 |

vs 2K26 bar: 175 joints, wrestlers 72–90k tris, body 2048x2048 + hair 2048x1024 + eye 64x64 + caruncle 512x512.

### Corrections to the earlier audit
- The "500k+ tris" claim does NOT hold for these three: all three are ~18k tris — already inside (in fact below) the 2K26 wrestler band. The heavy Tripo files (e.g. HALL NIGHTER ~970k verts) are other characters; do not quote 500k+ as the Tripo norm. Step 1 (decimate) is NOT needed for these three.
- BANNON is the closest to rig-ready: already split into the 15 named parts the engine drives, light, one texture. What it lacks is bones entirely (0 skins). Step 2 (re-rig to the universal 2K26 rig) can start on BANNON directly — no decimation, no part split needed.
- ONYX is one single mesh: needs the 15-part named split first (Step 1b), then the rig.
- CAIN_ELIAS_gear is furthest along: already skinned on a 58-joint Mixamo rig (max 4 influences/vertex), 3 textures. Needs retarget of its joint map to the 175-joint 2K26 `J_` rig, not a fresh rig.
- All three: 0 animations, flat/single textures (no body/hair/eye sheet layout yet — Step 4 still owed).

### Readiness call
- BANNON: READY for Step 2 re-rig now. First rig-proof: BANNON on the 2K26 rig with a walk/idle clip, eye-checked, before the next character.
- ONYX: needs part split first, then rig.
- CAIN_ELIAS_gear: needs joint-map retarget, then clip retarget.
