# WAVE-3e CONVERSION — Jeff Hardy / Lita / Road Dogg / Stephanie McMahon / Triple H

Conversion batch 2026-11-21 (Hunt B remainder): 5 mods, 6 attires, 6/6
gated PASS (both gates: A0–A4 + A7-skinning + B1/B2 + A5/A6), 6/6 front
renders + 6/6 posed renders look-checked against the mods' own
previews, pose tests 6/6 PASS (626/626 verts moved >1 cm each). Pipeline: the CANONICAL mcd2glb converter
from PR #221 (raw UVs, no flip; .mdl skeletons rigged) + the pal>512
skinning fix (see Fix 5 — Jeff Hardy + Lita re-converted after it; the
other four GLBs re-converted byte-identical) + texture_glbs.py +
verify_gate.py (PR #222's copy + the .mdl-names merge, see Fix 4) +
verify_gate_jboy.py (A5/A6) + render_fixed.py (Blender Cycles CPU, 32
samples, 768×1024, 3/4 front) + posed renders (wave-3g method, see
Fix 3) + pose_test.py numeric checks.

## What converted

| Model | Source | Meshes | Verts | Tris | Joints | Gate |
|---|---|---|---|---|---|---|
| jeff_hardy/default | Smokey 2K26 RAW '02 | 21 | 60,830 | 87,734 | 538 | PASS |
| lita/default | legitboss11221 2K25 Jun 2 2001 | 19 | 94,835 | 152,245 | 597 | PASS |
| road_dogg/default | pudabrown 2K23 DX '99 (.mdl) | 18 | 34,190 | 60,186 | 181 | PASS |
| stephanie_mcmahon/raw_2002 | legitboss11221 2K25 Mar 25 2002 | 15 | 44,990 | 72,413 | 398 | PASS |
| stephanie_mcmahon/wm16_2018 | AlcLegacy 2K24 WM16 (.mdl) | 16 | 32,893 | 56,948 | 502 | PASS |
| triple_h/noc_2008 | AlcLegacy 2K24 WM16 (.mdl) | 19 | 36,601 | 60,249 | 272 | PASS |

Look-checks (all 12 Cycles renders, front + posed, eyes-on vs the mod's
own previews): Jeff Hardy matches Smokey's Preview1/2/3 — purple hair
with dark roots, blue face paint, blue painted left arm with the white
armband, white slashed right sleeve, white tank top, black baggy pants,
leopard-print belt. Lita: bright red hair, pink top, black baggy cargo
pants with pink thong straps. Road Dogg: black DX shirt and pants, the
green/white DX logos reading right-side up (not mirrored), black hat.
Stephanie 2002: black top, arm bands, knee pads, boots. Stephanie 2018:
maroon halter top, black flared pants, white wristbands. Triple H: bare
chest, black trunks with the silver HHH logo reading correctly, elbow
pads, white wrist tape. All parts attached, all textured, no grey clay,
no flipped textures. Posed renders prove the rigs drive the meshes (see
Fix 3 for the method — the first posed set was discarded, not landed).

Gate detail (A2 UV orientation — thigh/chest/shin/face): Jeff Hardy
74/87/100/100, Lita 100/100/100/96, Road Dogg 73/100/100/99,
Stephanie 2002 100/100/100/84, Stephanie 2018 100/96/100/89, Triple H
68/100/100/98 (the 68–74% thigh readings on the taller male bodies are
a height/region-band effect — they pass the 55% minimum comfortably,
same as wave 3g's Titus 71%). A3 body/head texture diffs: Jeff 2.1/—,
Lita 1.4/1.7, Road Dogg 1.4/1.8, Stephanie 2002 1.7/0.9, Stephanie
2018 1.7/1.1, Triple H 1.4/1.8. A5 normals/winding agreement: Jeff
99.75%, Lita 99.80%, Road Dogg 99.64%, Stephanie 2002 99.65%,
Stephanie 2018 99.63%, Triple H 99.67% (the few flipped triangles are
teeth — tiny interior faces, same as the wave-2/3c/3g models). A6
skipped (no separate torso mesh — expected for .mcd/.mdl; per
check_normals_winding's own docstring, A6 is JBOY-only). B1 render
sanity: central-band black 2.3% (Jeff), 0.7% (Lita), 2.4% (Road Dogg),
3.1% (Stephanie 2002), 0.7% (Stephanie 2018), 1.0% (Triple H) — max
12%. B2 reference: no mod ships Screenshot*.png, so B2 reports "no
reference" — the preview comparison was done by eye (see above; Jeff
Hardy ships Preview1/2/3.png).
Pose tests (pose_test.py, same picks as the auto-rig lane): 6/6 PASS
— 626/626 sampled verts moved >1 cm on every model (100%), mean
move 0.29–0.30 m. Jeff 0.2962 m mean / 0.3041 m max, Lita 0.2884 /
0.2973, Road Dogg 0.2935 / 0.3014, Stephanie 2002 0.2927 / 0.3003,
Stephanie 2018 0.2927 / 0.3001, Triple H 0.3017 / 0.3096.

## Fix 1: body poke-through (fix_pokethrough.py)

2K hides the body mesh under attire parts; our converter exports the
FULL body, so where the body surface sits a hair outside the clothing
(tight pants at the thighs, a snug outfit at the hip) skin-coloured
patches show through the clothing in renders. The gate does not catch
this (A5 checks normals/winding, not occlusion) — it is the class of
defect Mars flagged 2026-11-21 ~07:19 (bind-pose renders + gates
missing visible defects). **Fix:** for each M_Body vertex, cast a ray
INWARD along the vertex normal. If the ray hits a clothing triangle
within 10 mm, the cloth is INSIDE the body there — the vertex pokes
through — so pull the vertex to 1 mm behind the cloth surface along
the ray. No triangles are deleted, no vertex indices change,
skinning/UVs/normals are untouched. Bare skin NEXT TO a garment is
never touched (its inward ray goes into the body and never hits cloth);
vertices near a garment opening are protected twice over (the hit
triangle must be INTERIOR, no boundary edge). Applied to 5 of the 6
GLBs (Triple H had zero poke-through verts — no .bak file, mtime
unchanged); pre-fix backups kept as .bak in the workdir.
Poke-through counts (dry-run on the .bak files — the verts the fix
moved, max move in mm): Jeff Hardy 161 (9.7 mm; shoes2 72, bottoms 56,
tops 30, shoes 2, arm accessory 1), Lita 50 (9.9 mm; thong 31, socks
12, bottoms 4, shoes 3), Road Dogg 9 (7.0 mm; tights 6, tops 3),
Stephanie 2002 65 (10.0 mm; nails 39, outfit 20, shoes 6), Stephanie
2018 158 (10.1 mm; shoes), Triple H 0. Total 443 verts pulled, no
triangle deleted, no index changed. Note: the first lane's Stephanie
2018 .bak was ALREADY FIXED (158 verts moved vs the raw GLB) — the
fix was run twice on her, and the fix is NOT idempotent (a moved
vertex's inward ray still hits cloth at ~1 mm, so a second run
ratchets it deeper — the old final had 2 verts pushed ~2.2 mm past
the single-fix state). The landed GLBs are the clean single-fix
state, verified position-identical to the first lane's finals for
the other five models and 2 verts shallower on Stephanie 2018.

## Fix 2: texturer fixes for the 2K23–2K25 sources

Four fixes in texture_glbs.py (root copy, landed here):

1. **`:skinned` qualifier strip.** 2K25 chunk names carry a ":skinned"
   qualifier (Stephanie 2002's meshes are literally "nails:skinned" /
   "outfit:skinned") — strip any ":xxx" suffix so the part matches its
   texture (nails_color / outfit_color). Without this the whole outfit
   rendered flat grey.
2. **head2_color caruncle fallback.** Jeff Hardy's head texture is
   head2_color (no head_color in his Textures/) — the caruncle fell
   through to grey. Fixed.
3. **Double-dot DDS names.** WM16 files ship "h_other_color..DDS"
   (double dot) — rsplit leaves a trailing dot on the key
   ("h_other_color.") and the direct match never fires. The key is now
   rstripped of trailing dots.
4. **combinations takes hair colour.** The facial-hair mesh
   (beard/mustache shell) now takes the wrestler's HAIR_COLOR like
   every other hair part, instead of flat grey. HAIR_COLOR entries
   added for all five: jeff_hardy purple (0.38, 0.18, 0.55 — verified
   from Preview1.png), lita bright red (0.42, 0.09, 0.05), road_dogg
   medium brown, stephanie_mcmahon dark brown (both attires), triple_h
   medium brown.

## Fix 3: posed renders re-done with the wave-3g method

The first posed set used the Sting auto-rig lane's naive FK pose
(J_Elbow_L 90deg + J_Knee_L 90deg about local X). Every one of the six
renders came back with the left arm stretched into a long thin spike
across the body and a foot poking out between the legs — the Y-down 2K
frame makes naive 90deg elbow/knee rotations explode (the Sting lane
had already recorded that naive FK "looks wrong on every file,
including the known-good Cody donor"). Those six renders were
DISCARDED (kept in the workdir under renders/naive-pose-bad/ as the
record of what not to do) and the posed set was re-rendered with wave
3g's render_posed.py: gentle rotations on the big proximal joints
(shoulder/upper-arm 0.6 rad X, thigh/upper-leg −0.5 rad X, spine/chest
0.3 rad Z — the auto-rig lane's pose_test.py picks). The re-rendered
posed set shows the rigs driving the meshes with no stretching or
tearing. Lesson: never pose 2K rigs with naive 90deg joint rotations —
use the 3g method (or the FK bake once it lands).

## Fix 4: the gate used is the newest of each lineage — plus a merge

No single gate yet has A0 + A5/A6 + painted-face + .mdl names (the gate
merge is still owed). Wave 3e runs the newest of each: the main gate is
PR #222's verify_gate.py (A0–A4 + painted-face 75% face-region rule)
with the .mdl mesh-name lookup merged in from PR #221's gate
("body"/"head" as well as M_Body/M_Head) — this is the FIRST gate copy
to carry both the 75% rule and the .mdl names (wave 3g's doc claimed
#222's copy had both; it did not — the landed 3g gate has the 75%
rule only). A5/A6 runs through verify_gate_jboy.py (PR #216's
check_normals_winding). Both gates PASS 6/6 on the final GLBs,
re-run from scratch by the resume lane (gate1-rerun.log,
gate2-rerun.log in the workdir).

## Fix 5: the pal>512 skinning bug — attire froze while the body moved

This is the defect the posed-render rule exists to catch, and the
reason Jeff Hardy + Lita were re-converted. The 3g-method posed
renders of the FIRST conversion looked wrong in a new way: Jeff's
left pants leg stayed at bind pose (bare leg and bare foot forward,
pants leg behind) and his tank top rode up; Lita's hair floated at
bind position (head bald), her top half-detached, her left pants leg
stayed behind, wristbands floated at bind. Measurement: in the
first GLBs, Lita had 11 of 19 meshes with NO JOINTS_0/WEIGHTS_0
(M_Hair, M_Bottoms, M_Jewellery, M_Pendant, M_Shoes, M_Socks,
M_Brassiere, M_Thong, M_Vest, M_R_Elbowpad, M_R_Wrist) and Jeff had
5 of 21 (M_Bottoms, M_Buckle, M_Tops, M_Shoes, M_Shoes2). A mesh
node with a skin reference but no joint weights is NOT deformed by
the skin — Blender and THREE.js leave it static at bind pose. In
game, those clothes/hair/shoes would have stayed frozen while the
wrestler animated. The first GLBs passed both gates 6/6 — NO gate
check looked at skinning presence (A1 counts meshes/joints, A5
checks normals). That blind spot is why the defect shipped to the
render stage.

Root cause (proven from the source files, not guessed): mcd.py's
_parse_skin validates the skin-block header with
`pal > 512 → drop the skin`. That cap was written when skeletons
were <=512 bones. 2K25/2K26 files carry 538–597-bone skeletons and
the palette EQUALS the bone count on full-body meshes: Lita's
attire file has 587 bones and every mesh reads pal=587, n=8; Jeff's
has 538 bones, pal=538/532/522, n=8. The skin blocks are REAL —
trailing length minus computed skin size leaves only a 20–108 byte
footer, the same as accepted meshes — the parser just threw them
away. Road Dogg (.mdl, 130/148 bones), Stephanie 2002 (.mcd,
211/398), Stephanie 2018 (.mdl, 211/502) and Triple H (.mdl,
199/272) never tripped the cap, which is why only Jeff + Lita were
affected.

Fix (in mcd.py, landed in tools/mcd2glb/ with the converter):
the cap is now `pal > len(self.bones)` — a palette can never
legitimately exceed the file's bone count — plus a guard that drops
the skin if the computed skin block overruns the model block
(negative remainder = mis-parse, never valid). Both copies in the
workdir (root + tools/) carry the fix, byte-identical.

Gate (new check A7-skinning, in BOTH gates): every mesh primitive
must carry JOINTS_0 + WEIGHTS_0. Negative control: the new gate
FAILS the first Jeff (5/21 unskinned) and Lita (11/19) GLBs and
passes the other four — the check catches exactly this bug.

Re-conversion proof: the full batch was re-run after the fix.
Road Dogg, Stephanie 2002, Stephanie 2018 and Triple H came out
BYTE-IDENTICAL (sha256) — the fix changes nothing for files under
the old cap. Jeff + Lita changed (skin data added) and now pass
A7 with all primitives skinned. The posed renders for Jeff + Lita
were re-rendered from the fixed GLBs; the other four posed renders
stand (their GLBs never changed).

Waves 2/3a/3c/3d/3f/3g may share this defect — they never ran posed
renders or an A7 check, and any of their sources with a >512-bone
skeleton would have lost the same skinning silently. Flagged to the
parent lane; this PR fixes the converter + gate so the next
re-conversion of those waves catches it.

## Wiring note: CHAR_MODEL_DEFAULTS is the only default path

Same as waves 2/3a/3c/3g: the engine's in-ring default resolves ONLY
through CHAR_MODEL_DEFAULTS. This PR adds all five keys to NEW_CANON
(JEFF_HARDY, LITA, ROAD_DOGG, STEPHANIE_MCMAHON, TRIPLE_H), runs merge
+ gen_model_wiring, and VERIFIES the rows exist in both HTML files
before committing (defaults 52→57, library URLs 149→155, exactly the
6 new GLBs, 0 removed; CHAR_ALT_MODELS gains STEPHANIE_MCMAHON's
entrance1 row for the 2018 attire). Note: the base muse/web-upgrade
generator is the OLD skipping version (PR #198's bug) — this PR
carries the fixed refreshing version from PR #221, so the generated
sections are rebuilt from the current model_sources.json. The
generator's NEW_CANON on this branch is the UNION of wave 2 + wave 3c
+ wave 3e keys (the generator skips keys with no model_sources entry
on the branch, so no spurious rows are emitted).
KNOWN PRE-EXISTING CONDITION (not caused by this PR): the committed
src is ~2,920 lines behind the dist on muse/web-upgrade (the
reconcile lane owns it); this PR adds the same wiring to both files
and does not worsen the drift.

## Merge-time rules (when the other waves merge)

- **Triple H default: his existing default WINS.** NOC 2008 is the
  default on this branch only because Triple H has no model_sources
  entry on the web-upgrade base. His existing default lives on another
  unmerged branch; at merge time it stays and NOC 2008 becomes an
  additional attire. The merge never demotes his existing default.
- **Stephanie default STAYS raw_2002** (oldest Stephanie in hand)
  unless the 1999–2001 look lands, in which case that becomes the
  default for Melissa.
- **NEW_CANON must be the UNION** when this merges with PR #215 (wave
  2), PR #221 (wave 3c), PR #222 (wave 3a), PR #239 (GTA) and PR #246
  (wave 3g) — this branch already carries the wave-2 + wave-3c keys.

## Source notes

- **No entrance media in this batch.** None of the five mods ships
  .bk2/.wem entrance media, movesets, or mod-metadata JSON — models
  only. The WM16 pack is BaseModel + attire dirs only.
- **Jeff Hardy's test slot.** The Smokey mod ships as
  XXX_Jeff_Hardy_Test with no numbered slot (confirmed in the archive:
  no slot dir, no slot number in the file names). Slot mapping was
  checked — there is no slot to map; the model is wired by name.
- **Lita's slot is 707** (707_Default_Attire) — the same slot number
  the stock audit flagged as Akira Tozawa's charId 707. Slot reuse by
  the mod author; the wiring is by model key, not slot, so there is no
  collision in the game.
- **.mdl models rigged.** Road Dogg, Stephanie 2018 and Triple H are
  2K23/2K24 .mdl sources — their skeletons come through PR #221's
  .mdl rig fix (181/502/272 joints respectively). The posed renders
  prove the .mdl rigs drive the meshes.
