# Hunt-72 unblocked-5: real models for Air Jordan, Iron Tusk, Kid Glide, The Cubist, The Vandal

Mars unblocked all 5 on 2026-11-21 under the **indie stand-in rule** (closest people — closest indie wrestlers OR models of the actual people they're based on from other games). **Nobody stays procedural.** All 5 wired as MAIN defaults (GRAVE pattern: model_sources entry under the character's own canon key). `model_sources.json` 98 → 103.

Full lane record: `docs/lane-records/hunt72-unblocked5/REPORT.md` (book basis, sources + hashes, defects + fixes, the exhausted Bandido hunt).

## The five

| Character | Model | Joints | Gate |
|---|---|---|---|
| **THE_VANDAL** | Hollywood Hogan Halloween Havoc '98 (pudabrown 2K26) | 233 | 8/8 PASS |
| **THE_CUBIST** | Vader RAW '12 (Breezus 2K26) | 175 | 8/8 PASS |
| **KID_GLIDE** | Adrian Neville NXT (JOEMASHUPS 2K26) | 287 | 8/8 PASS |
| **IRON_TUSK** | Road Warrior Hawk NWA, ring + entrance (Maze/matt2282p 2K19 .pac) | 433 | JBOY 7/7 PASS ×2 |
| **AIR_JORDAN** | El Grande Americano, dark-steel recolor (JOEMASHUPS 2K26) | 175 | 8/8 PASS |

- **Vandal:** the Hogan mod's base.mcd carries TWO models named M_Head (the real head + the full body mislabeled). `convert_hogan.py` renames the body-sized one to M_Body in memory; canonical converter untouched. nWo bandana, mustache, boa vest, HOLLYWOOD boots — confirmed in render.
- **Cubist:** the book's blocky monster; Vader is the book's own comparison point for the faction's leader. Note: the engine's archetype for THE_CUBIST is technician — the book says monster; the book wins for the visual, archetype kept as-is.
- **Kid Glide:** Neville, "The Man That Gravity Forgot" — the glide fits a character with no book description.
- **Iron Tusk:** book says LoD-style spiked shoulder pads + combat boots — Hawk is the explicit echo. **Conflict:** mapping_481 #140 links "Iron Tusk" to Iron Blaster / Ike Cannon (tier UNDECODABLE, a proposed r1 match, not Mars-confirmed). Hawk is the attach; Iron Blaster stays separate. Mars's call if he disagrees. **Honest limits:** the .pac's u_acce is the spiked COLLAR, not shoulder pads — no pad mesh exists in either .pac. The ring elbow/kneepads are buried inside the body in the source mod (built for a thinner body) and are invisible; two inflation repairs were attempted and REVERTED (the pads are open shells with detached trim — inflation renders them shredded; see REPORT.md). The ring render is clean bare-armed.
- **Air Jordan:** confirmed = Shackle III ("Air" Jordan), the hooded cult high-flyer — the name is a pun, NOT Michael Jordan the person. Bandido hunt EXHAUSTED (Banbantam 2K26 is Patreon-paywalled; FKR 2K19 thread 404s; No Ones Mods pack passworded; no Komander/Vikingo/Fenix/Puma/Dralistico mods found; no Jordan-person GTA ped; stock Vikingo/Dragon Lee .mcd not located). Frame blend REFUSED (mean dist 309mm Neville / 960mm Balor — 2K26 male bodies don't share vertex order). Recolor instead: dark steel, no geometry invented, skin/head untouched. Renders as a dark cult luchador, not Americano.

## Skin repair — the 'vector' joint-0 defect (GATE GAP)

The fixed converter leaves 'vector' (joint 0) weights that **A7 cannot catch** (Batch A hit the same defect on Vince). In any pose those verts stay at the bind pose while the mesh follows the arm — the pre-fix posed renders showed meter-long glove blades (Vandal, both arms) and flying wrist ribbons (Kid Glide, Cubist). Fixed via `repair_skin.py` (wave-3h's tool, landed here — it wasn't in the repo): Vandal 8,481 verts, Cubist 1,202, Kid Glide 1,223. **Post-fix: 0 vector-weighted verts in all 6 GLBs** (JOINTS_0 + JOINTS_1 checked). All posed renders re-rendered + re-checked. Toolchain owner: A7 (or a new A8) should fail any weight on joint 0 / 'vector'.

## Converter

`tools/mcd2glb/mcd.py` is the **UNION** of PR #264 (Euler ZYX + pal>512 + top-4 weights) and the wave-3h BONE-variant (33B) detection — each canonical copy lacked the other's fix. Differs from the wave3h copy ONLY by the pal>512 guard + one comment. Not a fork: the canonical merge of two canonical sources.

`tools/mcd2glb/texture_glbs.py` = new-head file + ONLY the u5 additions (3 hair colors + `eye → eye_l` alias for the Hogan mod, which ships no `eye_color.dds`). Wave3h's additions are wave3h's to land.

## Wiring notes (merge coordinator)

- Base: `fb3fc0d7` (merge of #292); head re-checked at push time.
- **Melissa Kennedy (#268) preserved:** the head merged #268 with her defaults row + comment hand-placed OUTSIDE the generated section. Adding her to NEW_CANON would DUPLICATE her defaults row (caught during re-generation — the generator adds a second row with the donor-name label while the hand row survives), so she stays out of NEW_CANON. Her 3 library labels were restored to #268's "MELISSA KENNEDY" after generation (the generator emits the JSON `name`, "STEPHANIE MCMAHON (CHYNA BUILD)"). The generator DID add her 2 alt rows from the JSON (Chyna Hair entrance1, Blend ring2) — new wiring, not a revert. The BODY_MORPHS brick is untouched.
- Generator carries the #264 bonemap guard (same guard as PR #302 — the Spine2 row already carries 'Chest' AND 'J_Chest' after #264). #302 rides the identical guard; reconcile on merge.
- Regenerating on the new head re-sorts 24 EDGE + 1 SHANE_MCMAHON + 4 OSPREAY library rows and the BRET_HART/GOLDBERG/OSPREAY defaults rows into canonical JSON order (content identical, position only) — the wave3f/#292 merges had appended them at the end of the sections. The HTML diff is 85 lines; ~16 are new content.
- The generator re-adds 6 original-cast defaults rows + removes a stale THEORY comment on every run — pre-existing behavior, not this lane's characters.

## Verification

- Gates: `.mcd` 4/4 PASS (the 2 iron_tusk "FAIL"s are the wrong gate for .pac sources — the JBOY gate is the applicable one, 2/2 PASS); JBOY 2/2 PASS 7/7.
- Gitleaks before push: PASS (zero findings in new content).
- 12/12 renders look-checked (front + posed per GLB) in `docs/lane-records/hunt72-unblocked5/renders/`.
- All blobs verified on origin after push.

## Owed

- In-game verification inside `BANNON_v150.html` after the v3 deploy (roster + fight on phone conditions).
- Iron Tusk's book shoulder pads need another source or a build (not in either .pac).
- Hawk ring elbow/kneepads: buried in the source mod (open shells + detached trim); a future lane would need to close the shells / remove the trim bits before re-inflating, or source replacement pads.
- Hawk .pofo + .moveset found (MediaFire links in REPORT.md) — moveset lane's concern.
