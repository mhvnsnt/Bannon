# Rig repair pipeline: fix weight painting on any model

The owner's complaints this fixes: skin detaching where it should stay attached, holes, and floating chunks.
Any agent can run it on any skinned GLB. The tools are in `tools/rig_repair/`.

## Rules
- Never edit the original file. Write a new versioned file, then repoint the game to it.
- Brutal Fist is the only game that uses decimated models. Everything else gets the full-quality original.
- Display name STICK UP. The real name is never shown.

## 1. Find the true original
Decimated copies spread across repos, so the file sitting in a game is often not the source. Check git history
for the first commit that added the model:
```
gh api "repos/mhvnsnt/<repo>/commits?path=assets/models/<NAME>.glb&per_page=100" -q '.[]|.sha+" "+.commit.message'
```
Fetch the blob from the oldest commit. Compare vertex and triangle counts and texture resolution. The original
has the most of each.

## 2. Detect
```
python3 tools/rig_repair/rig_repair.py detect MODEL.glb --json before.json
```
Reports zero-weight verts, weight-sum error, NaN, boundary edges (holes), non-manifold edges, islands,
floating parts and seam tears.

## 3. Re-transfer and repair
```
python3 tools/rig_repair/rig_repair.py transfer --limb-separate \
  --target ORIGINAL_HQ.glb --source CANON_58JOINT_RIG.glb --out assets/models/<NAME>_HQ.glb --report transfer.json
```
The source is any model already on the canonical 58-joint `mixamorig:` skeleton in the same bind space. Check
that the bounding boxes and Tripo material ids match. The output keeps the source skeleton and inverse bind
matrices, so every existing clip and move set still plays. It gets the original's full mesh and 4K textures.

## 4. Gate
```
python3 tools/rig_repair/rigcheck/rig_check.py OUT.glb --clips <clips/standard> --facing +X --sheet gate.png --json gate.json
```
Static checks run first: the skin, the skeleton, normalized weights, at most 4 influences, and no NaN. Then six
standard clips are measured for stretch, ground contact and hinge flips. Report the numbers, and never call
UNKNOWN a pass.

## 5. Prove it
Render the same frames before and after at the stress poses: arms raised, crucifix, finger guns, and walking.
Make side-by-side stills, open them yourself, and record SHA-256 sums (media proof standard).

## Worked example: STICK UP (2026-10-14)
- Original: Bannon commit `6559f3cbda` ("Bank 6 owner-made character models"). 1,117,762 verts, 1,993,339 tris,
  three 4096² textures, SHA-256 `d4bc9455…a4c8a527`. It was decimated in `315babcfeb` (115k verts) and then
  again to the 12,633-vert / 18,000-tri file every game shipped.
- v1 defects: the auto-skin glued the hands and forearms to the hips, which left ghost hands at the hips when
  the arms moved. The torso-side skin was weighted to the arm, which made wings. The v1 render hid this by
  culling stretched triangles every frame, and that culling made the holes.
- Fix: `transfer --limb-separate` found the arm cut at 0.383 m and moved 105,861 verts onto the arm and finger
  chains. The result has 0 zero-weight verts, 1 island, 0 floating parts and 0 seam tears. Render-time culling
  is off.
- Known residual: the 58-joint skeleton's arm bones sit about 5 cm outside the mesh's real shoulder and elbow,
  so a little skin still stretches at the armpit when the arms go fully overhead. The full fix is a skeleton
  refit, the next step for this pipeline.
