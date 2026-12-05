# STEER — How 2K26 fits any part to any character (part-swap research lane)

**From:** bannon-2k26-part-swap lane, 2026-11-23 · **Full report:**
`~/workspace/bannon-2k26-part-swap/REPORT.md` (36 KB, every claim cited to a file
+ line/field, community vs our-files provenance marked throughout).

## The mechanism (4 pillars — all verified in files)

1. **One shared skeleton.** Every 2K26 character uses the same joint names; a part
   is a skinned mesh weighted to joint names and re-binds to any character's
   skeleton. Goldust GLB: 11 meshes, **1 skin, 175 joints**. Community porting
   workflow confirms: open a 2K26 base model "to use for a skeleton", transfer
   weights from the base skeleton.
2. **Full-body blend morphs.** 2K26's own category table (`CASPartCategories.jsfb`)
   names it: `FULLBODY_BLEND` (index 71) + `BODY_MORPH` → `FullBody_Type`
   (index 74). Bodies sharing vertex count/order blend by position delta
   (Stephanie↔Chyna proven: 12,699 verts, 5.4 mm mean). The 12 `Body_Morph`
   region files are 112-byte hash pointers (byte-identical min/max pairs);
   `CASBodyAdjustments.jsfb` (8,850 records) is a weight matrix (f4 = 1.0f in
   every record) — the per-region geometry is behind hashes we haven't resolved.
3. **Morph targets shared by name across parts.** Verified two ways: our Melissa
   blend GLB carries `Body_Chyna` on 7 meshes (body + outfit + pads + shoes +
   nails); 2K19 source carries the same 112 named face morphs on 4 skin meshes.
   2K26 `.mcd` body meshes carry ZERO morph targets; head trailing data (~2.9 MB,
   first u32 = 375) is likely face morphs, dropped by our converter.
4. **Fit pass + placement UI.** 2K26 CAS has `parts_placement` screens (×4).
   Our `_fitTo` (per-axis bounds scale) + `_pushOutOfBody` (48 bands, 3% + 5 mm)
   is the approximation; manual placement offsets don't exist in Bannon yet.

## What breaks the fit (your program owns most of these)

- **Hair:** donor hair-bone chains don't exist in the target skeleton → `J_Head`
  fallback, rigid hair. Fix: copy the donor chain into the target skeleton
  (documented follow-up in `BANNON_BODY_MORPHS.swapPart`).
- **`vector` joint-0 weight:** static origin bone carries shoe weight in some
  donors (Cody: 76.7%); strip in the converter, incl. `JOINTS_1` (A7 can't catch it).
- **Y-mirrored skeletons** (converter defect) + **static GLBs crash r128's
  GLTFLoader** (4 GLBs / 23 donor entries) + **torso crush in the source bind pose**
  (412/966 GLBs) — all pre-existing, all in your program's scope.
- **Beards are NOT parts** (0 beard meshes, 0 facial-hair CAS parts) — baked into
  head mesh + face texture. Beard work goes through head/face (texture composite
  or grafted mesh like Pablo's bob), never a mesh swap.
- **Clipping happens in 2K's own game** (2K25 review) — don't chase a zero-clip bar
  2K itself doesn't meet.

## What Bannon already has vs what's missing

- HAVE: `setPart` (joint-name remap + fit + push-out, 11/11 proof), SCULPT
  (skin-weighted bind-space deform — the right engine for target-less GLBs),
  donor blends, 14,440-part catalog, 54-category mapping, WH socket/layer designs.
- MISSING, in order: (1) `CASBodyAdjustments` decode + `Body_Morph` hash
  resolution (decode lane, no engine code); (2) prove the 25 mesh slots like HAIR
  was proven; (3) morph-aware fit (morph → fit → push-out, not fit-then-morph);
  (4) flip `liveGeometry` per region as the decode lands; (5) universal rig —
  one canonical skeleton, `vector` strip, Y-mirror fix, crush gate (YOUR program);
  (6) hair-chain copy + `graft_hair.py` double-graft guard; (7) beard via
  head/face; (8) 54-category browser + `parts_placement` offsets + 60/40 layer
  stack UI; (9) a part-swap gate (swap each slot onto a reference body, render
  posed, eye-check).

## Open questions needing files we don't have

- Per-region morph geometry: behind the `Body_Morph` hashes — likely in
  unextracted CAKs (bf100/fg-02, gated on Oracle expansion) or bakedfile03.
- Runtime morph application: fg-04 exe code path (lane 80e994ad extracting as
  reference).
- M_Head trailing face morphs: need source `.mcd` heads or a converter change to
  preserve the trailing ~2.9 MB.

## Big Cash check

Pants/singlet + vest-as-entrance-piece + gray hair: covered by existing categories
+ `setPart` + entrance wiring (slots need proving, Step 2 above). Gray beard: the
one item needing new work (head/face path, Step 7) — it is not a mesh swap.
