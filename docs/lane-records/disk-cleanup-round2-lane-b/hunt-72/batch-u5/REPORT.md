# Hunt-72 Unblocked-5 — REPORT

**Lane:** hunt-72 batch-u5 · **Date:** 2026-11-21–22 · **Branch:** `muse/hunt72-unblocked5`
**Base:** `muse/web-upgrade` @ `fb3fc0d7` (merge of PR #292, Aerialist split)
**Task:** HUNT + PULL + CONVERT + WIRE real models for the 5 characters Mars
unblocked 2026-11-21 ~20:09 under the INDIE STAND-IN RULE (closest people —
closest indie wrestlers OR models of the actual people they're based on from
other games). **Nobody stays procedural.**

## Result

All 5 characters have real models wired as MAIN defaults (GRAVE pattern:
model_sources entry under the character's own canon key). 6 GLBs, 12 renders,
all gates PASS, all renders look-checked. `model_sources.json` 98 → 103.

| Character | Model attached | GLB | Joints | Verts | Size |
|---|---|---|---|---|---|
| THE_VANDAL | Hollywood Hogan Halloween Havoc '98 (pudabrown 2K26) | `assets/models/2k26/the_vandal/the_vandal_hollywood_hogan_98.glb` | 233 | 54,874 | 4,863,052 B |
| THE_CUBIST | Vader RAW '12 (Breezus 2K26) | `assets/models/2k26/the_cubist/the_cubist_vader_raw_12.glb` | 175 | 37,534 | 3,952,380 B |
| KID_GLIDE | Adrian Neville NXT (JOEMASHUPS 2K26) | `assets/models/2k26/kid_glide/kid_glide_neville_nxt.glb` | 287 | 38,875 | 4,725,772 B |
| IRON_TUSK | Road Warrior Hawk NWA, ring (Maze/matt2282p 2K19 .pac) | `assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa.glb` | 433 | — | 11,409,868 B |
| IRON_TUSK | Road Warrior Hawk NWA, entrance (same) | `assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa_entrance.glb` | 433 | — | 9,938,612 B |
| AIR_JORDAN | El Grande Americano, dark-steel recolor (JOEMASHUPS 2K26) | `assets/models/2k26/air_jordan/air_jordan_americano_dark.glb` | 175 | 38,902 | 6,975,188 B |

GLB SHA-256 (final, post-repair):

```
3293a042110806b7f1244504a42e04de5d90a493837c8c7f17b6545005de9569  air_jordan_americano_dark.glb
5b974312a06c2563b7a5ae9ebe66a08d1407a7181db4edfc93396629ca98391c  iron_tusk_hawk_nwa.glb
ce20b1fce5197983b50d906e55786341bc869ac424de95fabc2f47164b462ee5  iron_tusk_hawk_nwa_entrance.glb
78ec18f4df090395d64e1b77a6c0c73600c754442f15a4a672951a69ed507109  kid_glide_neville_nxt.glb
eb220864f7c9da9255cd66858d0b98b72af84c556c0065630a047df10f57714c  the_cubist_vader_raw_12.glb
9b435a01cedef1e32ee7dc16e7890b53eb24dce3cd66ea00d8b6b4b43ac4c3a2  the_vandal_hollywood_hogan_98.glb
```

## Per-character

### THE_VANDAL — Hollywood Hogan '98

**Book basis:** NWC (New Way Crew) leader, "a man built like a truck with a
chaotic, charismatic snarl"; street-slang register; Book 6 Hogan echo
("sounds like Hollywood Hogan in 1998"). 727 book hits, Books 3–6.

**Source (on disk, verified):**
`~/workspace/joemashups-pull/sources/pwm-free/HOLLYWOOD_HOGAN_HALLOWEEN_HAVOC_98_by_pudabrown_2K26.zip`
— 28,832,903 B, SHA-256
`819cb430f761db214205260bae997244d35c5d3cefd5ea9ee527da632d31a57b`.
Slot 958. The spotted arcade-side mod, located in the pull dir.

**Source defect FIXED:** Hogan's base.mcd carries TWO models named M_Head
sharing string-table index 178 — model 4 is the real head (4,035 verts)
and model 7 is the FULL BODY (12,755 verts) mislabeled M_Head. The
converter's last-wins override kept the body as M_Head and dropped the real
head (first conversion had no M_Body at all). Fix: `tools/mcd2glb/convert_hogan.py`
parses with the canonical MCD class, asserts model 7 is body-sized, renames
it to M_Body in memory, then calls canonical `build_glb` — canonical
converter untouched, source-side fix only. Hogan's own body + head + gear;
no donor needed. Render confirms: nWo bandana, white mustache, sunglasses,
white feather boa vest, HOLLYWOOD boots.

**Texturing note:** the mod ships NO `eye_color.dds` (only `eye_l_color.dds`);
the `eye → eye_l` alias added to `texture_glbs.py` (only fires when
`eye_color.dds` is absent). Hair color (0.85, 0.80, 0.65) white-blond.

**Skin repair:** 8,481 verts carried 'vector' joint-0 weight (hair 4,474 +
gloves ~2,885 + belt 1,088). Pre-fix posed render showed meter-long black
glove blades on both arms and a detached hair clump. Fixed via
`repair_skin.py`; re-rendered clean.

**Gate:** 8/8 PASS (A5 99.72%, A2 face 99%, A3 diffs 1.6/1.4).

### THE_CUBIST — Vader RAW '12

**Book basis:** "a new, blocky monster made of sewn-together jobbers"; "a
wrestler wearing boxy, concrete armor"; member of The Minotaur's
Masterpiece 2.0 faction. No person basis — the closest fitting mod is a
monster, and Vader is the book's own comparison point for the faction's
leader (the Minotaur moves "with the terrifying, lumbering grace of
Vader"). Note: the engine's `_addChar` archetype for THE_CUBIST is
technician with a lean proc body, but the book says monster — the book wins
for the visual; the archetype is kept as-is (not this lane's call).

**Source (on disk, verified):**
`~/workspace/joemashups-pull/sources/pwm-free/VADER_RAW_12_by_Breezus_2K26.zip`
— 60,413,482 B, SHA-256
`786621496089d1b34163453720da89a4e105ef14b8ef614cba536311bf0fd038`.
Slot 337. Vader is not claimed by any other character.

**Skin repair:** M_R_A_Acce 1,195/1,227 verts vector-weighted (max 1.00).
Pre-fix posed render showed the raised arm's wrist tape as long black
blades. 1,202 verts fixed via `repair_skin.py`; re-rendered clean.

**Gate:** 8/8 PASS (A5 99.69%, A2 73/100/100/100).

### KID_GLIDE — Adrian Neville NXT

**Book basis:** Book 4 only (6 hits): "a young wrestler named 'Kid Glide'" —
Stick-Up orders him to run to a crate through mines as a human shield; he
dies. No physical description, no real-person basis. Neville is "The Man
That Gravity Forgot" (Dragon Gate/PWG indie background) — the glide fits.
NEVILLE is not a union key; no claim conflict.

**Source (on disk, verified):**
`~/workspace/joemashups-pull/sources/pwm-free/Adrian_Neville_NXT_By_JOEMASHUPS.rar`
— 32,268,738 B, SHA-256
`a87bc3c3d9272d0a4d66de606cc4340e8882d8e94ccad5007e011812c9a7a12f`.
Slot 957.

**Skin repair:** M_L/R_Wrist ~50% vector-weighted (max 0.90) + M_Underwear
1,007 verts (max 1.00). Pre-fix posed render showed both wrist tapes as
flying white ribbons. 1,223 verts fixed via `repair_skin.py`; re-rendered
clean.

**Gate:** 8/8 PASS (A5 99.68%, A2 face 99%).

### IRON_TUSK — Road Warrior Hawk NWA (ring + entrance)

**Book basis:** Book 4: "a massive, steroid-heavy brute named 'Iron Tusk.'
He was a throwback to the 80s—muscles on muscles, wearing spiked,
black-and-silver shoulder pads (Legion of Doom style) and heavy combat
boots." Explicit LoD/Hawk echo.

**CONFLICT (reported, not resolved by this lane):**
`~/workspace/bannon-roster-completeness/docs/mapping_481.json` #140 links
"Iron Tusk" as a book-match to identity "Iron Blaster" / canon_name "Ike
Cannon" (tier UNDECODABLE). That 481 link is a proposed r1 book-match, not
Mars-confirmed; the book's own description points at Road Warrior Hawk.
Hawk is the attach; Iron Blaster/Ike Cannon stays a separate canon
character. Mars's call if he disagrees.

**Sources (downloaded, verified on disk):**

- Ring: `ch78102_hawk_ring.pac` — 46,299,136 B, SHA-256
  `c3c497616e6334629c040db591b818b0576b78b137f1942c24c293cf3f1f6c32`,
  EPK8 magic. Source: https://www.mediafire.com/file/e0kgzelt4hnoq8m/ch78102.pac/file
  (found via Smacktalks leaderboard snippet for "Maze's mods… Animal &
  Hawk", attires by matt2282p).
- Entrance: `ch78104_hawk_entrance.pac` — 17,381,376 B, SHA-256
  `6631ec1c5e890de984720a32ec333ebf0d78f2853007e5116acf963d9c721d69`.
  Source: https://www.mediafire.com/file/3ouz1vyudiv94pg/ch78104.pac/file.
  The first download was TRUNCATED (17,170,432 B; the PACH table proved
  parts 5606/5610/5611 overran EOF); resumed with `curl -C -` to the full
  size (server Content-Length 17,381,376). Direct URL saved in
  `downloads/entrance_direct_url.txt`.
- Also found but NOT downloaded: Hawk.pofo
  (https://www.mediafire.com/file/gmipdtyejxumr08/Hawk_781.pofo/file) and
  Hawk_781.moveset
  (https://www.mediafire.com/file/vra0ia47ab9shut/Hawk_781.moveset/file) —
  the moveset lane's concern, not this task.

Hawk is in the 2K25 stock roster ("The Road Warriors") and has 2K26 CAWs
(HonchosLegends, 22,800 downloads) — but CAWs are in-game Community
Creations, not extractable files, and stock .mcd was not located.

**Pipeline:** JBOY (`batch_pac_hawk.py`, adapted from wave3h):
unpack → yobj_to_gltf → decode_map → texture_jboy_edge → jboy_merge_part
→ repair_skin.py → converted-textured/.

**Texture overrides (proven by binding dump):** all gear yobjs bind their
`*_mr` maps as "diffuse" (using them as base color would render
pads/tights dark grey) — overridden to color maps: 2717→u_acce,
5606→tights (both variants), 5610/5611→l_wrist; ring 0000 sub17
(mohawk-base strip) binds "combinations" which is NOT in the .pac →
overridden to hair. Overrides are per-(variant, yid, sub) in
`batch_pac_hawk.py` OVERRIDES, consulted before diffuse resolution.

**Gear repair ATTEMPTED and REVERTED (ring only):** the mod's elbowpads
(sub18/19) and kneepads (sub23/24) are INVISIBLE in renders — numerically
buried inside the body (elbow: pad radius mean 0.049 m vs arm-skin 0.066 m;
knee: kneepad 0.049–0.051 m vs tights 0.080 m). The defect is in the RAW
0000.yobj conversion (not the merge): matt2282p's pads were built for a
thinner body. Precedent: Prince Albert TNA (wave3h, renders fine) has pad
radius 0.066 vs skin 0.063 — pads sit ~3 mm PROUD. Two inflation repairs
were attempted (`tools/yobj2glb/inflate_hawk_gear.py`): a per-station
offset version (stair-stepped the surface, rendered ragged) and a uniform
radial scale version (elbows 1.33–1.38×, knees 1.52–1.74× — still rendered
torn, with holes and floating fragments). Root cause, proven by component
analysis: the pad meshes are OPEN SHELLS (C-shaped, not closed tubes) with
DETACHED trim bits (sub18/19: 3 components — main 463 verts + 23 + 20 at
the ends; sub23/24: 6 components). Inflating an open shell + loose bits
just makes the shredding visible. **Decision: REVERTED to the pre-inflation
state.** The shipped ring GLB has the pads buried (invisible, 17 mm inside
the skin — no z-fighting, occluded by depth test in any renderer) and
renders clean bare-armed; the gate passes 7/7. The inflation script is
landed as the record of the attempt — a future lane would need to close
the shells / remove the trim bits before any re-inflation, or source
replacement pads. Arm accessories (sub20/21) were already proud (0.058 vs
0.050) and were left alone. The entrance variant needed no repair.

**Honest limit — the shoulder pads:** the .pac's u_acce (2717, 2 subs) is
the spiked COLLAR (neck-height meshes, Y 1.64–1.76, X ±0.12), NOT shoulder
pads. Neither .pac contains a shoulder-pad mesh. The entrance attire has
the spiked collar + studded wristbands; the ring attire has tights + boots
(the elbow/kneepads are buried inside the body, invisible — see the gear
section above). The book's signature spiked LoD shoulder pads are NOT on the
model — a future lane would need pads from another source (e.g. the CAW
part catalog) or a build. The small black speck on Hawk's chest is IN the
skin texture (only skin meshes have verts there) — a mole/texture detail,
left as-is. The entrance variant has no eyelash yobj (eyelash.dds exists
but no yobj binds it) — the entrance render lacks eyelashes; minor.

**Gate (JBOY):** 7/7 PASS both variants (A1, A5 100.00%, A6 99.0%, A7 all
skinned, A2 thigh/chest/shin 100% + face 81%, A3 diffs 0.0–1.5, A4 all
parts present). Only sub14/sub15 (mouth) are flat in both — intentional.
The .mcd gate FAILs the two iron_tusk entries (A2 "no M_Body", A4 "source
file missing") — wrong gate for .pac sources; the JBOY gate is the
applicable one.

### AIR_JORDAN — El Grande Americano, dark-steel recolor

**Book basis:** AIR JORDAN = Shackle III ("Air" Jordan) — CONFIRMED same
character (the engine `_addChar` label is also `"Air" Jordan · Shackle III`).
Book 4 Ch. 69 "The Conditioning": Shackle III climbs a boulder, screams
"FOR THE MARTYR!", launches a Flying Headbutt; brain swollen, fear erased,
giggles. Wears a chainmail hood / shackle mask; scrambles up walls like a
spider; fearless lobotomized cult weapon, high-flyer. The name is a pun,
NOT Michael Jordan the person — a Jordan-person model is a poor fit; a
masked/hooded indie high-flyer fits.

**Hunt — EXHAUSTED (genuinely not found):**

- Bandido 2K26 by Banbantam EXISTS but is Patreon "Early Access Tier"
  (paywalled): https://www.patreon.com/banbantam2k/posts/bandido-uploaded-165187687
  — no download link visible, cannot buy.
- Bandido 2K19 by FKR (Smacktalks topic 72904): thread 404s (deleted).
- "No Ones Mods" G1 Supercard pack (Rush, Dragon Lee, Bandido, Flip Gordon
  2K19): archives password-protected, "DM FOR PASSWORD" — dead end.
- "MODS REUPLOADED TO FRONT PAGE - DRAGON LEE - RUSH - TORO BLANCO -
  BANDIDO" thread (Oct 21, 2022): no URL/links found.
- Komander/Vikingo 2K25/26 mods: no direct download found.
- Rey Fenix, Puma King, Dralistico 2K19: no mods found.
- prowrestlingmods.io / 2kmodz.com: no Bandido/Dragon Lee entries surfaced.
- GitHub search: nothing (only recomp projects + the Banbantam Patreon link).
- Pastebin 2K19 mod list (https://pastebin.com/w2UK3qNf): its only Bandido
  link is the dead FKR thread.
- Michael Jordan GTA ped: NO Jordan-person ped found (only Air Jordan shoes
  on gta5-mods). Michael Jordan 3D models: Sketchfab `vrc_1991_jordan_191_a`
  by Dave Love — FREE, CC-BY, 132.2k tris
  (https://sketchfab.com/3d-models/vrc-1991-jordan-191-a-09b29f942fda43c7904745203ee77717)
  — but a Bulls-uniform basketball player, poor fit for a hooded cult
  high-flyer, would need a full re-rig. CGTrader rigged Jordans $19–$49
  (no buying). Cults3D cartoon figures are unrigged 3D-print statues.
- El Hijo del Vikingo IS in 2K26 stock (Ringside Pass Season 1 DLC) and
  Dragon Lee is in 2K26 stock — but stock .mcd is not located, so a stock
  pull is unavailable.
- Pentagon Jr (masked indie high-flyer, on disk) was REJECTED: Pentagon Jr
  IS Penta, already used for The Matador (PR #259) — reusing it duplicates
  a face/mask.

**Fallback (donor-blend rule):** El Grande Americano is the only masked
luchador on disk with a SEPARATE mask mesh (M_Mask, 2,731 verts) + dedicated
`mask_Color.DDS` texture.

**Frame blend ATTEMPTED and REFUSED:** `blend_bodies.py` requires shared
vertex order (mean dist < 100 mm). Americano M_Body (12,699 verts) vs
Neville M_Body (12,699 verts): mean 309.3 mm — REFUSED. Vs Finn Balor
M_Body (12,699 verts): mean 960.0 mm — REFUSED. Male 2K26 M_Body meshes do
NOT share vertex order across base models (the 12,699 count is a
tessellation coincidence; Stephanie/Chyna corresponded at 5.4 mm because
those two specific female models shared a base template).

**Recolor instead** (`tools/mcd2glb/recolor_air_jordan.py`): steel-ify the
embedded gear images (mask, outfit, jacket, wrists, kneepads, shoes):
desaturate to 12% chroma, darken to 72% brightness, blue-steel tint
(R×0.90, G×0.97, B×1.10), preserving luminance structure and alpha;
skin/head/eyes untouched; no geometry invented, no texture detail painted.
The eagle emblem remains as a dark steel emblem. The render reads as a
dark hooded cult luchador, NOT El Grande Americano (no red/white/blue).
EL_GRANDE_AMERICANO stays its own roster character with its own default;
KAGE already has a real model — neither was reused as-is.

**Source (on disk, verified):**
`~/workspace/joemashups-pull/sources/pwm-free/El_Grande_Americano_By_JOEMASHUPS.rar`
— 43,053,184 B compressed (87,049,924 B extracted), SHA-256
`cb9f02e04083d286853e5f56a819b48edfa7e3bcbe1134ecaea2fe67668922c6`.
Slot 1393.

**Gate:** 8/8 PASS (A5 99.69%, A2 face 99%, A3 diffs 1.2/1.4 — A3 only
checks body/head, which the recolor doesn't touch). No vector weights
(clean from the start).

## Converter

**Fixed converter ONLY, union build.** The skinning-fix `mcd.py` (PR #264
branch) does NOT contain the wave-3h BONE-variant fix, and the wave3h copy
does NOT contain the skinning fixes. This lane built the UNION in the
working copy: the exact wave-3h 33B-detection block applied into
`_parse_bones` of the skinning-fix `mcd.py` (plus its header comment).
Verified: the union differs from the wave3h copy ONLY by the pal>512 guard
fix + one comment wording (20 diff lines). The union is the canonical merge
of two canonical sources, not a fork. Landed as `tools/mcd2glb/mcd.py`.

`verify_gate.py` from skinning-fix is the SUPERSET (A5/A6/A7 + UV-wrap)
and was used as-is (already in the repo via #264 — not re-landed).
`texture_glbs.py`: landed version is the NEW-HEAD file + ONLY the u5
additions (3 hair colors + the `eye → eye_l` alias). Wave3h's additions
(locomotive hair, `object1 → attire`, flat colors) are wave3h's to land.

## Skin repair — the 'vector' joint-0 defect (GATE GAP)

The fixed converter leaves 'vector' (joint 0, the root) weights on some
meshes. Joint 0 never moves with a limb, so in any pose those verts stay
at the bind pose while the rest of the mesh follows the arm — meter-long
blades/ribbons in renders. **A7 as written cannot catch weight on joint 0**
(the gate PASSED the defective GLBs — Batch A hit the same defect on Vince
'98+suit, 66–77% vector weight). Toolchain owner should extend A7 (or add
A8) to fail any weight > 0 on a joint named 'vector' / joint index 0.

Survey (pre-fix) and repair via `tools/yobj2glb/repair_skin.py`
(wave-3h's tool, landed here because the shipped GLBs depend on it and it
wasn't in the repo; rule 2 drops bone-0 weights and redistributes
proportionally, or reassigns to the nearest skeleton joint):

| GLB | Vector-weighted verts (pre-fix) | Fixed |
|---|---|---|
| the_vandal | 8,481 (hair 4,474, gloves ~2,885, belt 1,088) | 8,481 |
| the_cubist | 1,202 (M_R_A_Acce 1,195) | 1,202 |
| kid_glide | 1,223 (wrists 216, underwear 1,007) | 1,223 |
| air_jordan | 0 | — |
| iron_tusk (both) | 0 (JBOY pipeline ran repair_skin.py already) | — |

Post-fix survey: **0 vector-weighted verts in all 6 GLBs** (both JOINTS_0
and JOINTS_1 checked). All posed renders re-rendered + re-checked after
the fix.

## Gates

- `.mcd` gate (`verify_gate.py`): **4 PASS, 2 FAIL** — the 2 FAILs are
  ONLY the iron_tusk entries, which fail the wrong gate for .pac sources
  (A2 "no M_Body mesh", A4 "source file missing: downloads/*.pac"). All 4
  MCD characters PASS 8/8.
- JBOY gate (`gate_u5_jboy.py`, adapted from wave3h + A7): **2 PASS,
  0 FAIL** (both Hawk variants 7/7).
- Gate `--render` (B1) run after renders exist.
- Gitleaks before push: PASS (zero findings in new content).

## Renders

12 renders in `docs/lane-records/hunt72-unblocked5/renders/` (front +
posed per GLB), all look-checked by eye:

- Vandal front/posed: Hogan '98 confirmed — nWo bandana, mustache, boa
  vest, HOLLYWOOD boots; gloves follow the arms after the skin repair.
- Cubist front/posed: Vader mask, "VADER TIME" singlet, red boots; wrist
  tape follows after the repair.
- Kid Glide front/posed: Neville NXT, Union Jack trunks; wrist tape
  follows after the repair.
- Hawk ring front/posed: clean bare-armed render (the elbow/kneepads are
  buried in the source mod — see the gear-repair section; two inflation
  attempts rendered ragged and were reverted); entrance front/posed:
  spiked collar + studded wristbands, no tears under pose (JBOY skin
  holds — no both-sets repair needed).
- Air Jordan front/posed: dark-steel mask/cape/singlet, no Americano
  colors; cape flows under pose, no tears.

## Wiring

- Pattern: GRAVE (canon key == model key). Each character's model_sources
  entry sits under its OWN canon key (status canon, canon_name the book
  name), so the generator emits defaults + library + alt rows directly.
  No alias rows needed.
- `model_sources.json` 98 → 103 characters. NEW_CANON += 5 keys.
- **Melissa Kennedy preservation (#268):** the new head merged #268
  (Melissa/Chyna blend) with her defaults row + comment hand-placed
  OUTSIDE the generated section and her library rows hand-labeled
  "MELISSA KENNEDY". The generator would (a) duplicate her defaults row
  if she were added to NEW_CANON (her hand row survives the strip, the
  generator adds a second one with the donor-name label — caught and
  reverted during this lane's re-generation), and (b) rename her library
  rows to "STEPHANIE MCMAHON (CHYNA BUILD)" (from the JSON `name` field).
  This lane does NEITHER: Melissa stays out of NEW_CANON (her hand row
  survives untouched), and her 3 library labels were restored to #268's
  after generation. The generator DID add her 2 alt rows from the JSON
  (Chyna Hair as entrance1, Blend as ring2) — #268 hadn't wired alts, so
  this is new wiring from the JSON, not a revert. The BODY_MORPHS brick
  is outside the generated sections and is untouched. Toolchain note:
  library labels probably want a display-name rule (canon_name for canon
  characters?) instead of the raw JSON `name`.
- Generator: the new head's `gen_model_wiring.py` + the #264 bonemap
  guard (same guard as PR #302 — the Spine2 row already carries 'Chest'
  AND 'J_Chest' after #264; the unguarded assert fails). The guard rides
  in #302 too; the merge coordinator reconciles.
- Generator output note: regenerating on the new head re-sorts 24 EDGE +
  1 SHANE_MCMAHON + 4 OSPREAY library rows and the BRET_HART/GOLDBERG/
  OSPREAY defaults rows into canonical JSON order (content identical,
  position only) — the wave3f/#292 merges had appended them at the end
  of the sections. Noted here so the diff's 85 lines (vs ~16 of new
  content) aren't a surprise.
- The generator re-adds 6 original-cast defaults rows (KAGE, ZEPHYR,
  MORTUS, GOLEM, RONIN, ATLAS_VANCE) and removes a stale THEORY-no-default
  comment on every run — pre-existing generator behavior, not this lane's
  characters (net-zero on the old base; on the new head the rows were
  already present).
- Wiring was generated on head `fb3fc0d7` and the head was re-checked at
  push time (per the #309 lesson: the base moves every ~20 min). NOTE:
  the compare API truncates at 300 files — the 5d7cd5e4→bdbb03a2 compare
  HID the model_sources.json change (97 chars, +MELISSA_KENNEDY); this
  lane caught it by fetching the file directly. Any lane rebasing across
  a >300-file merge must verify its files' SHAs directly, not trust the
  compare list.

## Files in this PR

- 6 GLBs (see table above)
- `src/data/model_sources.json`, `BANNON_v150.html`,
  `BANNON_v150.src.html`, `tools/models/gen_model_wiring.py`
- `tools/mcd2glb/mcd.py` (union), `tools/mcd2glb/texture_glbs.py`
  (new-head + u5 additions)
- `tools/mcd2glb/convert_hogan.py`, `tools/mcd2glb/recolor_air_jordan.py`,
  `tools/yobj2glb/inflate_hawk_gear.py`, `tools/yobj2glb/repair_skin.py`
- `docs/lane-records/hunt72-unblocked5/REPORT.md` (this file),
  `index.json`, `renders/` (12 PNGs)

## Owed / follow-ups

- In-game verification inside `BANNON_v150.html` after the v3 deploy
  (roster select + fight on phone conditions).
- Iron Tusk's book shoulder pads: no pad mesh exists in either Hawk .pac;
  a future lane needs another source or a build.
- Hawk ring elbow/kneepads: buried in the source mod (open shells +
  detached trim); a future lane would need to close the shells / remove
  the trim bits before re-inflating, or source replacement pads.
- A7 gate gap: extend the gate to fail 'vector' / joint-0 weights
  (toolchain owner).
- Bandido 2K26 (Banbantam Patreon) would be the ideal Air Jordan base if
  it ever becomes freely available — re-check before any rework.
- Hawk .pofo + .moveset files found (MediaFire links above) — moveset
  lane's concern.
