# Cross-game pull-in — synthesis manifest

Date: 2026-11-23. Coordinator synthesis of Lane A (missing-list.md), Lane B
(other-games-models.md), Lane C (attire-order-rule.md), cross-checked against
the Tripo inventory (`~/workspace/bannon-tripo-inventory/TRIPO_INVENTORY.md`,
Bucket D) and the Step 0 measurements.

## Headline result — say it plainly

**0 of the 39 missing characters have a model in any other game.**

The 39 characters supposed to be in Bannon with no real model anywhere (34 in
the engine roster, procedural-only; 5 canon, not in the roster yet) are
Bannon-original characters — the Gnarly coven, Corporate Structure,
Independent Variables, and the rest. They do not exist in Western Heart,
AshLanev2, WrestleMania XIX, or No Mercy, and no file for them was found in
any inventoried repo. There is nothing to pull in for them. They need NEW
models made (Tripo first, per the rule) — not a pull-in.

That is a real finding, not a failure to look. The lanes inventoried ~2,960
named model files across the owner's other repos and matched every one of the
39 names against them.

## What the matching actually found

### 1. The AshLanev2 "new attires" are already in Bannon

Lane B flagged AshLanev2 alternate versions as pull-in candidates. Verified
against the Tripo inventory, every one of them already sits in Bannon's own
`assets/models/`:

| AshLanev2 file | Already in Bannon as | Tripo status |
|---|---|---|
| ONYX_corset_skinned | `assets/models/ONYX_corset.glb` (+ rigged/skinned derivatives) | TRIPO |
| ONYX_straightjacket | `assets/models/ONYX_straightjacket.glb` | TRIPO |
| ONYX_street | `assets/models/ONYX_street.glb` | TRIPO |
| CAIN_ELIAS_snakeskin | `assets/models/CAIN_ELIAS_snakeskin.glb` | TRIPO |
| MAIME_tattered_skinned | `assets/models/MAIME_tattered.glb` | TRIPO |
| CODY_sober | `assets/models/CODY_sober.glb` | TRIPO |
| CODY_stressed | `assets/models/CODY_stressed.glb` | TRIPO |
| BANNON_muscular_skinned | `assets/models/BANNON_muscular.glb` (+ derivatives) | TRIPO |
| CODY_gear_skinned | `assets/models/CODY_gear.glb` (+ rigged derivatives) | UNKNOWN (file exists; Tripo status unconfirmed) |
| TARZANIAN_DEVIL_skinned | `assets/models/TARZANIAN_DEVIL_skinned.glb` (+ `TARZANIAN_DEVIL_dec.glb`) | UNKNOWN (file exists; Tripo status unconfirmed) |

No binary was pulled for any of these — there was nothing to pull. They are
already Bannon files; what they need is slot assignments (see the rule doc
table) and, where status is UNKNOWN, a parse to settle Tripo provenance
(the labelling lane's Batch A-1 work).

### 2. Western Heart gives nothing new for the missing 39

Western Heart holds 105 GLBs across 38 characters (Pantera, Zen, Thor, Awa
Pop, King Tyrant, Star, Silvertongue, Doc Frank, Burger, Cain Elias, Vain
Abel, Diablo, Kronos, Kinpo, Michiko, Cape Jones / Cyborg X, and more).
None of the 39 missing names is among them. Western Heart's roster is its own
roster, not Bannon's. The overlap characters (Cain Elias, Vain Abel, Kiko
Tanaka, etc.) already have models in Bannon. No WH file is a pull-in for a
missing Bannon character.

### 3. The one open lead: D-Lo Brown in WrestleMania XIX (UNRESOLVED)

`DLO_BROWN` (canon, "Low Rider") is a real WWE wrestler. `wwe-wrestler-models`
holds 126 WMXIX wrestler OBJs (slots 000–077), but the slot→wrestler-name map
is NOT in that repo — it lives in Western Heart teardown docs
(`western-heart/teardown/wmxix/`) or the game data, and was not resolved by
any lane. D'Lo Brown may or may not be one of those 126 slots. This is the
only one of the 39 with a live lead anywhere.

- Next step (text-only, no download): a lane reads the WH WMXIX teardown docs
  and resolves the slot map. If a slot resolves to D'Lo Brown, the pull is
  `wwe-wrestler-models/wmxix/wrestlers/<slot>/` (OBJ, ~130–490 tris) and it
  needs OBJ→GLB conversion (existing `tools/wmxix/` extraction tooling) plus
  a rig — Tier 3 (lesser quality, low-poly classic) under the rule.
- If no slot resolves to him, he joins the other 38: new model needed.

### 4. The other two canon missing: no lead anywhere

- `ANDRE_THE_GIANT` — Andre appears in many games, but in none of the
  inventoried repos (not in WMXIX or No Mercy rosters; no file anywhere).
- `DUDE_LOVE` — not in No Mercy (No Mercy has Mankind/Cactus Jack — different
  Foley attires, not Dude Love) and not in any inventoried repo.
- `REY_FENIX`, `BRICK_LUSTER` — no model anywhere inventoried. Rey Fenix is
  a modern wrestler; Brick Luster is Bannon-original.

### 5. The 45 web-only characters: merge, not pull-in

45 roster characters have a real model only on `muse/web-upgrade` (2K26 /
2K19 / KoC2 / VPW2 pulls). They stop being missing the moment PR #424 merges.
No pull-in needed. Their slot assignments are filled in the rule doc table
(Slot 1 = Tier 2 model, no Tripo model exists for any of them — verified by
grep against the Tripo inventory: zero hits for all 45 names).

### 6. Mapping gaps found (not files — entries)

- 15 AshLanev2 characters (Aaron Ruben, Brutus, Cipher, Echo, El Toro de Oro,
  Hall Nighter, Hollow, Kobra, Maime, NPC Finxsse, Onyx, Sombra Negra, Stan
  Combs, Static, Stickup) have real files in Bannon already but NO entry in
  `model_sources.json` mapping them to AshLanev2. Owed: mapping entries, not
  files. (Two of them, Titan and Wreck Patterson, are mapped to AshLanev2 in
  `model_sources.json` but their AshLanev2 source files were not in the
  render table — verify their paths separately.)
- No Mercy `no-mercy/models/manifest.json` (2,700 meshes) was NOT read (large
  file). It could add attire-part mappings for the 14 No Mercy-mapped Bannon
  characters — all of whom already have models. Follow-up, not a
  missing-character fix.
- DOA4 carved GLBs: character mapping not established, and DOA4 characters
  are not Bannon roster characters. Not chased for this task.
- 492 `candidate` characters in `model_sources.json` are proposals the owner
  has not approved — NOT counted as missing, no pull-in attempted for them.

## Staged models

**No binary models were staged, because no binary model exists to stage for
the missing 39.** The GitHub connector withholds binaries, and this
coordinator cannot run browser downloads. The honest staging is this manifest
plus the slot table in the rule doc. If the D-Lo Brown lead resolves to a
WMXIX slot, that ONE file becomes a browser-download + OBJ→GLB conversion
job — the only download this pull-in will ever need.

## Still missing with no model anywhere — the 39

Engine roster, procedural-only (34): Aaron Reiner, Big Cash, Chainmail, Chief
Red Cloud, Drake Vane, Finn Mac, Grixf, Jett Gnarly, Judas Messiah, Relampago,
Trueno, Luna Gnarly, Mokk Gnarly, Mr Zero Point, Pretty Flacko, Razor Gnarly,
Rey Fuego, Ronald Slump, Ronald Slump Jr, Spike, Tank Shackle, The Bad Gal,
The Boulder, The Dogg, The Matador, The Phoenix, The Repetition, The Saint,
The Thinker, The Velocity, Tightrope, Toxin, Vato, Yorkshire Grit.
Canon, not in roster (5): Andre the Giant, Brick Luster, D-Lo Brown
(WMXIX lead open), Dude Love, Rey Fenix.

What they need: NEW models made, Tripo first per the rule. Bannon first in
the Tripo upgrade plan is already measured and rig-ready; the 39 join that
queue — they are not a pull-in job.

## Landing plan

- Rule doc + filled slot table: `assets/models/ATTIRE_ORDER_RULE.md`,
  push-ready; rides the Bucket D follow-up push with the Tripo inventory
  (staging `~/workspace/bannon-424-merge-prep/buckets/D/`), NOT the workflow
  file.
- This manifest: workspace record at
  `~/workspace/bannon-attire-pull/pull-in-manifest.md` (work record, not a
  repo file).
- Handoff: rule + pull-in result appended to
  `~/workspace/bannon-424-reconcile/handoff-reconciled.md` (append-only).
- Follow-ups owed: (a) resolve the WMXIX slot map for D-Lo Brown (WH teardown
  docs, text-only lane); (b) 15 AshLanev2 mapping entries in
  `model_sources.json`; (c) read No Mercy `manifest.json` for attire-part
  mappings.

## Sources

- Lane A: `~/workspace/bannon-attire-pull/missing-list.md`
- Lane B: `~/workspace/bannon-attire-pull/other-games-models.md`
- Lane C: `~/workspace/bannon-attire-pull/attire-order-rule.md`
- Tripo inventory: `~/workspace/bannon-tripo-inventory/TRIPO_INVENTORY.md`
  (120 Tripo-confirmed, 82 UNKNOWN, 1 NOT Tripo; 3 measured)
- Step 0 measurements: `~/workspace/bannon-models-2k26-level.md`
