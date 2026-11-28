Hunt-72 batch D1: 18 book-original moveset characters get real models as MAIN defaults.

## Characters (18)

| Character | Source | Rig | Height |
|---|---|---|---|
| JOHN_FORD | Cena SNME 2K26 (JOEMASHUPS), reworked: cap/towel removed, grown-out crew cut, stubble painted on head texture | 175-joint 2K26 | 1.977 m |
| AKON_WARRIOR | Jamal as Umaga, 2K23 | 276-joint 2K23 | 1.963 m |
| KENJI_SAITO | Kazuo Yamazaki, real VPW2 model, assembled + rigged to 175-joint 2K26 universal rig | 175-joint 2K26 universal | 1.983 m |
| HIKARU_ARASHI | Shinjiro Otani, real VPW2 model, assembled + rigged to 175-joint 2K26 universal rig | 175-joint 2K26 universal | 1.983 m |
| HEATH_BROKER | Johnny Smith, real VPW2 model, assembled + rigged to 175-joint 2K26 universal rig | 175-joint 2K26 universal | 1.983 m |
| GHOST_OF_LAHORE | Hashif Khan, King of Colosseum II (full-color) | 55-joint KoC2 | 1.922 m |
| GREAT_WHITE_NORTH | Manabu Nakanishi, King of Colosseum II (full-color) | 55-joint KoC2 | 1.922 m |
| HARDCORE_HARRY | Yoshihito Sasaki, King of Colosseum II (full-color) | 55-joint KoC2 | 1.846 m |
| FINANCE_DEMON | Masahiro Chono, 2K23 | 130-joint 2K23 | 1.976 m |
| ASTRID | Maryse, 2K26 | 344-joint 2K26 | 1.932 m |
| AUDITOR_PRIME | Vince McMahon '98 suit, 2K23 | 235-joint 2K23 | 2.005 m |
| AUDITOR_SECOND | Vince '98 suit + El Grande mask, Miz '26 body blend (matched set with Prime) | 235-joint 2K23 | 2.018 m |
| CELTIC_FURY | Drew McIntyre Kilt '20, 2K19 via JBOY pipeline | 809-joint 2K19 | 1.979 m |
| CHIP | The Miz, 2K26 | 193-joint 2K26 | 1.964 m |
| DICE | The Miz, 2K26 | 193-joint 2K26 | 2.032 m |
| GENERAL_VANCE | General Rection, 2K22 | 296-joint 2K22 | 2.013 m |
| LADY_RHIANNON | Paige port on Mia Yim, 2K22 | 337-joint 2K22 | 1.971 m |
| LION_OF_PUNJAB | Jinder Mahal '21, 2K21 via JBOY pipeline | 433-joint 2K21 | 1.932 m |

All 18 are status `canon`, in `NEW_CANON`, with `CHAR_MODEL_DEFAULTS` rows, `MODEL_LIBRARY` rows, and brick entries. `model_sources.json`: 99 → 117 characters. Factions left null (none in any source in hand); numerology not computed. Base: `28b8d64a` (merge of #269).

## Gates — all pass

- A7 skin-complete + VEC (no joint-0/`vector` weight) + row sums + joints-in-range + height: **18/18 PASS**
- Full `.mcd` gate (A0–A4): **9/9 PASS** (the 9 fixed-converter characters)
- A5 normals/winding + A6 torso-outward: **18/18 PASS**
- JBOY gate (Lion): PASS (A1/A5/A6/A2/A3/A4)
- KoC2 gate (A0/A1/A5/A7/TX/H): PASS on KoC2 trio + VPW2 trio + Ford + Second

## Fixes applied during this lane

- **Celtic Fury rebuilt from Drew McIntyre Kilt '20 (2K19, JBOY pipeline).** The hunt's "Joe Hendry 2K26" source (`1500_Joe_Hendry`) turned out to be **Xia Brookside** — a winged woman, not Hendry (the slot number 1500 misled the hunt; the content is Xia). Drew was the hunt's named alternate. The kilt mesh lives only in `ch27804`'s 5611 yobj (ch27802 has no kilt); ch27804's hair yobj has zeroed params, so the hair comes from ch27802's 2715. Body + hair + beard + arm accessory + kilt, merged + skin-repaired (809 joints).
- **KoC2 trio switched to full-color textured builds.** The plain `glb/` versions are untextured grey clay (single flat material, zero textures) — not shippable. Ghost used the existing `glb_fullcolor/hashif-khan.glb`; Nakanishi + Sasaki were built with the KoC2 fullcolor pipeline (`build_pose_render_tex.py`). Heights re-measured (hair adds ~4 cm vs the plain builds).
- **VPW2 trio weights rigid-assigned (one-hot dominant joint).** The nearest-surface transfer + smoothing left weights too diffuse at the joints — under the standard pose the parts lagged and separated. VPW2 models are segmented parts, so rigid assignment is the correct treatment; each part now follows its bone as a unit.
- **John Ford cap/towel/hair variants actually removed.** The build orphaned their nodes, but Blender's glTF importer imports orphaned skinned meshes anyway — the cap rendered. The mesh references were stripped from the 4 nodes (verified: they now import as Empty objects).

- **Lady Rhiannon was unskinned** (all 19 prims, A7 fail): the Paige-port `.mdl` stores skin as `BLENDINDICES`/`BLENDWEIGHTS` vertex attributes, which the fixed converter doesn't read (it reads only the trailing skin block). Skin injected post-conversion from the real attributes, remapped through bone names to the 337-joint unified skeleton. No converter fork.
- **Stray `vector` (joint 0) weights** stripped + renormalized + nearest-valid fill on Auditor Prime/Second (`M_Shoes`, up to 100%) and Chip/Dice (`M_L_Kneepad`) — same defect class Batch A fixed on Vince '98. A7 as written cannot catch this; the VEC check in this lane's gate does.
- **VPW2 trio**: Blender's glTF exporter leaves a +90° X rotation on the mesh node; prep now removes it (was double-applying the orientation fix and tearing the pose). Universal-transfer `vector` weights stripped the same way.

## VPW2 trio — real models, known limits

Yamazaki / Otani / Johnny Smith are the real VPW2 models, assembled from parts (only 12 VPW2 OBJs are assembled in the repo; Ohtani/Smith were assembled locally from the parts set) and rigged by nearest-surface transfer to Cody's 175-joint 2K26 rig (transfer gates pass: median ~38–42 mm, p90 ~140–156 mm, with warnings). Two post-transfer fixes: weights rigid-assigned (one-hot dominant joint — the transfer + smoothing left them too diffuse and parts lagged under pose), and upper-arm/forearm parts shifted ~55–62 mm inward so their inner ends coincide with the shoulder/elbow pivots (they sat outboard of the pivots and swung open gaps on rotation). Known remaining limits: inter-part gaps (fingers↔hand up to 56 mm, foot↔shin 38 mm) are in the source assembly; flat-cut N64 parts still show ~3–4 cm wedge gaps at shoulder/elbow under large rotations (the parts are flat-cut, not ball-and-socket). Rest pose is clean; the gaps show under extreme poses. Accepted — the alternative (donor-blend stand-ins) loses the real models, and Saito has no viable donor.

## Wiring notes (for the merge coordinator)

- The base HTMLs are **not generator-canonical**: a full regen would reorder the EDGE library rows + BRET_HART/GOLDBERG default rows, and rename MELISSA_KENNEDY's 3 library rows from her canon name to the working label `STEPHANIE MCMAHON (CHYNA BUILD)` (the #268 lane hand-wrote those rows; the generator derives display names from `name`). This PR splices **only** the 18 D1 rows (generator output for the new rows) + the brick into the pristine base — every existing row is byte-identical, Melissa's rows included. Verified: library 300 → 318 (+18, 0 removed), defaults 116 → 134 (+18, 0 removed), brick 99 → 117 characters, target heights unchanged.
- `gen_model_wiring.py` differs from base **only** by the 18 NEW_CANON keys. (The bonemap guard this lane carried is already in the base generator as of #269, so no guard hunk rides here.)
- New model dirs: `assets/models/koc2/` and `assets/models/vpw2/` (no KoC2/VPW2 models were in the repo before this PR).

## Renders

18 front + 18 posed renders (Blender Cycles, 32 samples), **all look-checked**:
- 15 posed renders clean PASS (skin deforms coherently, no tearing/detachment).
- Ford: PASS with a minor note — the T-shirt sleeve folds inside-out at the left armpit under the extreme test pose (34° shoulder rotation + spine twist), showing the shirt interior (red graphic). Source-mesh weight quirk, not a detachment. Stubble reads correctly on the jaw; no bleed onto the caruncle visible.
- KoC2 trio: PASS — the standard pose barely moves the 55-joint KoC2 rig (bone-name mismatch with the 2K pose picks), so the pose proof for these three is the KoC2 pipeline's own arms-down renders, which show the skin working.
- VPW2 trio: PASS with the documented joint-gap limitation (see above).
- Rhiannon's posed render validates the injected skin (all 19 meshes deform coherently).

## Owed after merge

- In-game verification inside `BANNON_v150.html` after the v3 deploy (all 18).
- The Melissa display-name drift (generator `name` vs canon name) belongs to the #268 lane / coordinator, not this PR.
