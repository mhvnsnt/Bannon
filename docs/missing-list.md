# Bannon — WHO IS MISSING: characters with no real model

Date: 2026-11-23. Lane A (read-only; no repo writes, pushes, or merges).

## Headline counts

- **39 characters supposed to be in Bannon have NO real model anywhere** — no GLB file in the repo on either branch (`main` or `muse/web-upgrade`), no MODEL_LIBRARY entry, no 2K26 stock model. They exist only as the procedural 3JS body (engine roster) or as a name + proc-body spec (canon).
  - **34** are in the engine roster (the 118 fighters the game actually loads).
  - **5** are canon in `model_sources.json` but not in the engine roster.
- **45 more roster characters HAVE a real model, but only on `muse/web-upgrade`** — not on `main`, so the live game still shows them as the procedural body. They stop being missing when PR #424 merges.
- **39 roster characters have a verified real model on `main`** (live) already.
- Roster total: 118 = 39 (main) + 45 (web-only) + 34 (missing). Canon total in `model_sources.json`: 118, of which 5 are missing (above) and 113 have a verified model on at least the web branch (113 on web, 46 on main).

## What "missing" means here

A character counts as HAVING a model only if a real `.glb` file exists in the repo (verified by listing the directory that holds it on `main` and/or `muse/web-upgrade`) for that character — via `model_sources.json`, via the engine `MODEL_LIBRARY`, or as a same-name file (`assets/models/`, `assets/characters/`, `assets/models/mdickie_char/`). A `model_sources.json` entry alone does NOT count: only 453 of its 474 referenced GLB paths resolve to a file that actually exists in the repo (264 of them on `main`); 21 do not resolve anywhere. "Procedural only" means the character has a `_addChar` engine entry and a `proc` body spec (colours / attire / hair / body params) and nothing else — in-game they render as the generated 3JS body.

## A. Missing everywhere — engine roster (34)

In the engine roster, in the game, no real model on either branch. All procedural-only.

| Key | Label | Faction (engine) | What they have |
|---|---|---|---|
| AARON_REINER | Aaron Reiner · NWC | Independent Variables | procedural 3JS body only |
| BIG_CASH | Big Cash · NWC | Independent Variables | procedural 3JS body only |
| CHAINMAIL | The Scarred Vengeance | Corporate Structure | procedural 3JS body only |
| CHIEF_RED_CLOUD | The Ancestor’s Voice | Alliance | procedural 3JS body only |
| DRAKE_VANE | Drake "The Viper" Vane · Revolution | Corporate Structure | procedural 3JS body only |
| FINN_MAC | The Priest | Corporate Structure | procedural 3JS body only |
| GRIXF | The Manic Fanatic | Corporate Structure | procedural 3JS body only |
| JETT_GNARLY | Jett Gnarly · Coven Leader | Agents of Chaos | procedural 3JS body only |
| JUDAS_MESSIAH | The Savior | Independent Variables | procedural 3JS body only |
| LUCHADOR_RELAMPAGO | Relámpago · Luchador Twin | Independent Variables | procedural 3JS body only |
| LUCHADOR_TRUENO | Trueno · Luchador Twin | Independent Variables | procedural 3JS body only |
| LUNA_GNARLY | Luna · Coven | Agents of Chaos | procedural 3JS body only |
| MOKK_GNARLY | Mokk Gnarly · Coven | Agents of Chaos | procedural 3JS body only |
| MR_ZERO_POINT | The Nihilist | Agents of Chaos | procedural 3JS body only |
| PRETTY_FLACKO | Pretty Flacko | Independent Variables | procedural 3JS body only |
| RAZOR_GNARLY | Razor · Coven | Agents of Chaos | procedural 3JS body only |
| REY_FUEGO | El Beso del Sol | Alliance | procedural 3JS body only |
| RONALD_SLUMP | The Billionaire President | Corporate Structure | procedural 3JS body only |
| RONALD_SLUMP_JR | The Wild Card | Corporate Structure | procedural 3JS body only |
| SPIKE | Spike · Bash Brother | Independent Variables | procedural 3JS body only |
| TANK_SHACKLE | Tank · Shackle IV | Independent Variables | procedural 3JS body only |
| THE_BAD_GAL | The Bad Gal | Agents of Chaos | procedural 3JS body only |
| THE_BOULDER | The Boulder · Hollywood | Independent Variables | procedural 3JS body only |
| THE_DOGG | The Dogg · Degenerate | Corporate Structure | procedural 3JS body only |
| THE_MATADOR | The Matador | Independent Variables | procedural 3JS body only |
| THE_PHOENIX | The Phoenix | Independent Variables | procedural 3JS body only |
| THE_REPETITION | The Repetition · Masterpiece | Corporate Structure | procedural 3JS body only |
| THE_SAINT | The Straight-Edge Saint | Independent Variables | procedural 3JS body only |
| THE_THINKER | The Thinker · Masterpiece | Corporate Structure | procedural 3JS body only |
| THE_VELOCITY | The Velocity | Free Agent | procedural 3JS body only |
| TIGHTROPE | Reckless Freedom Seeker | Agents of Chaos | procedural 3JS body only |
| TOXIN | Toxin · NWC | Independent Variables | procedural 3JS body only |
| VATO | Vato · NWC | Independent Variables | procedural 3JS body only |
| YORKSHIRE_GRIT | Hardcore Independent | Free Agent | procedural 3JS body only |

By faction: Agents of Chaos: 7, Alliance: 2, Corporate Structure: 9, Free Agent: 2, Independent Variables: 14.
Biggest groups: Independent Variables (14), Corporate Structure (9), Agents of Chaos (7 — four of them the Gnarly coven: Jett, Luna, Mokk, Razor).

## B. Missing everywhere — canon, not in the engine roster (5)

Status `canon` in `src/data/model_sources.json` (merged web file, 738 characters), faction WWE 2K26, but zero model references of any kind, no MODEL_LIBRARY entry, no file anywhere in the repo, and no `_addChar` engine entry — nothing at all in the game, not even a select-screen slot yet. They carry only a `proc` body spec in `model_sources.json`.

| Key | Canon name | Faction | Note |
|---|---|---|---|
| ANDRE_THE_GIANT | Behemoth | WWE 2K26 | — |
| BRICK_LUSTER | Brick Luster | WWE 2K26 | bannon_number 509 |
| DLO_BROWN | Low Rider | WWE 2K26 | — |
| DUDE_LOVE | Guy Hate | WWE 2K26 | — |
| REY_FENIX | The Phoenix | WWE 2K26 | — |

## C. Have a model — but only on `muse/web-upgrade`, NOT on `main` (45)

These 45 roster characters DO have a real GLB in the repo, but only on the web-upgrade branch (2K26/mod/KoC2/VPW2 pulls and Tripo attires landed there, plus `assets/models/koc2/` and `assets/models/vpw2/` which do not exist on main at all). On the live build they are still procedural-only. They become un-missing when PR #424 merges — no new modelling needed for them, only the merge.

- **AGENT_CANUCK** — 2 verified file(s), e.g. `assets/models/2k26/agent_canuck/agent_canuck_gedo.glb [web-only]`
- **AIR_JORDAN** — 1 verified file(s), e.g. `assets/models/2k26/air_jordan/air_jordan_americano_dark.glb [web-only]`
- **AKON_WARRIOR** — 1 verified file(s), e.g. `assets/models/2k26/akon_warrior/akon_warrior_default.glb [web-only]`
- **ASS_MAN_BILLY** — 1 verified file(s), e.g. `assets/models/2k26/ass_man_billy/billy_gunn.glb [web-only]`
- **ASTRID** — 1 verified file(s), e.g. `assets/models/2k26/astrid/astrid_default.glb [web-only]`
- **AUDITOR_PRIME** — 1 verified file(s), e.g. `assets/models/2k26/auditor_prime/auditor_prime_default.glb [web-only]`
- **AUDITOR_SECOND** — 1 verified file(s), e.g. `assets/models/2k26/auditor_second/auditor_second_default.glb [web-only]`
- **CAPTAIN_UNITY** — 3 verified file(s), e.g. `assets/models/2k26/captain_unity/captain_unity_fully_loaded.glb [web-only]`
- **CASSIAN_THORNE** — 1 verified file(s), e.g. `assets/models/2k26/cassian_thorne/cassian_thorne_danielson_2k22.glb [web-only]`
- **CELTIC_FURY** — 1 verified file(s), e.g. `assets/models/2k26/celtic_fury/celtic_fury_default.glb [web-only]`
- **CHIP** — 1 verified file(s), e.g. `assets/models/2k26/chip/chip_default.glb [web-only]`
- **CLUB_GOD** — 1 verified file(s), e.g. `assets/models/2k26/keith_lee/keith_lee_default.glb [web-only]`
- **COLD_FROST** — 1 verified file(s), e.g. `assets/models/2k26/cold_frost/cold_frost_hase_koc2.glb [web-only]`
- **CRUX** — 1 verified file(s), e.g. `assets/models/2k26/crux/crux_christian_2k22.glb [web-only]`
- **DICE** — 1 verified file(s), e.g. `assets/models/2k26/dice/dice_default.glb [web-only]`
- **FINANCE_DEMON** — 1 verified file(s), e.g. `assets/models/2k26/finance_demon/finance_demon_default.glb [web-only]`
- **GENERAL_VANCE** — 1 verified file(s), e.g. `assets/models/2k26/general_vance/general_vance_default.glb [web-only]`
- **GHOST_OF_LAHORE** — 2 verified file(s), e.g. `assets/models/2k19/pylon/pylon_default.glb [web-only]`
- **GREAT_WHITE_NORTH** — 1 verified file(s), e.g. `assets/models/koc2/great_white_north/great_white_north_default.glb [web-only]`
- **HAMMER** — 2 verified file(s), e.g. `assets/models/2k26/hammer/hammer_default.glb [web-only]`
- **HARDCORE_HARRY** — 1 verified file(s), e.g. `assets/models/koc2/hardcore_harry/hardcore_harry_default.glb [web-only]`
- **HEATH_BROKER** — 1 verified file(s), e.g. `assets/models/vpw2/heath_broker/heath_broker_default.glb [web-only]`
- **HIKARU_ARASHI** — 1 verified file(s), e.g. `assets/models/vpw2/hikaru_arashi/hikaru_arashi_default.glb [web-only]`
- **IRON_TUSK** — 3 verified file(s), e.g. `assets/models/2k19/iron_tusk/iron_tusk_hawk_nwa.glb [web-only]`
- **JOHN_FORD** — 2 verified file(s), e.g. `assets/models/2k26/john_ford/john_ford_default.glb [web-only]`
- **KENJI_SAITO** — 1 verified file(s), e.g. `assets/models/vpw2/kenji_saito/kenji_saito_default.glb [web-only]`
- **KID_GLIDE** — 1 verified file(s), e.g. `assets/models/2k26/kid_glide/kid_glide_neville_nxt.glb [web-only]`
- **KRAY_Z** — 1 verified file(s), e.g. `assets/characters/kray_z/kray_z_default.glb [web-only]`
- **KRUSHA_P** — 1 verified file(s), e.g. `assets/models/2k26/chris_bey/chris_bey_default.glb [web-only]`
- **LADY_RHIANNON** — 1 verified file(s), e.g. `assets/models/2k26/lady_rhiannon/lady_rhiannon_default.glb [web-only]`
- **LION_OF_PUNJAB** — 1 verified file(s), e.g. `assets/models/2k26/lion_of_punjab/lion_of_punjab_default.glb [web-only]`
- **MACHINE_TIGER** — 1 verified file(s), e.g. `assets/models/2k26/machine_tiger/machine_tiger_kawada.glb [web-only]`
- **MASATO_IIDA** — 1 verified file(s), e.g. `assets/models/koc2/masato_iida_hashimoto.glb [web-only]`
- **MELISSA_KENNEDY** — 3 verified file(s), e.g. `assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb [web-only]`
- **PRINCE** — 1 verified file(s), e.g. `assets/models/2k26/carmelo_hayes/carmelo_hayes_mitb.glb [web-only]`
- **RAJA_ASCENDANT** — 5 verified file(s), e.g. `assets/models/2k19/shinsuke_nakamura/shinsuke_nakamura_50602.glb [web-only]`
- **RED_CLOUD** — 2 verified file(s), e.g. `assets/models/2k26/red_cloud/red_cloud_tatanka_2k19.glb [web-only]`
- **RYUJI_TATSU** — 1 verified file(s), e.g. `assets/models/koc2/ryuji_tatsu_tenryu.glb [web-only]`
- **SHAOLIN_SHADOW** — 2 verified file(s), e.g. `assets/models/2k19/shaolin_shadow/shaolin_shadow_default.glb [web-only]`
- **SLICK_WILLY** — 1 verified file(s), e.g. `assets/models/koc2/slick_willy_inoue.glb [web-only]`
- **SLIME** — 1 verified file(s), e.g. `assets/models/2k26/trick_williams/trick_williams_rr26.glb [web-only]`
- **THE_CUBIST** — 1 verified file(s), e.g. `assets/models/2k26/the_cubist/the_cubist_vader_raw_12.glb [web-only]`
- **THE_VANDAL** — 1 verified file(s), e.g. `assets/models/2k26/the_vandal/the_vandal_hollywood_hogan_98.glb [web-only]`
- **X_KID** — 2 verified file(s), e.g. `assets/models/2k26/x_kid/x_kid_syxx_2k25.glb [web-only]`
- **ZENITH** — 1 verified file(s), e.g. `assets/models/koc2/zenith/zenith_misawa_koc2.glb [web-only]`

## D. Have a verified model on `main` (39, for reference)

`AARON_RUBEN`, `ATLAS_VANCE`, `BANNON`, `BRUTUS`, `BUFFALO_BILL`, `CAIN_ELIAS`, `CIPHER`, `CODY_CALLAHAN`, `ECHO`, `EDWIN_KENNEDY`, `EL_TORO_DE_ORO`, `FINXSSE`, `GOLEM`, `GRAVE`, `HALL_NIGHTER`, `HOLLOW`, `JAGER`, `KAGE`, `KIKO_TANAKA`, `KOBRA`, `LOCOMOTIVE`, `MAIME`, `MASTER_SENSEI`, `MDICKIE`, `MORTUS`, `ONYX`, `PABLO`, `RONIN`, `SOMBRA_NEGRA`, `STAN_COMBS`, `STATIC`, `STICK_UP`, `TARZANIAN_DEVIL`, `TITAN`, `TRIPLE_XXX`, `VAIN_ABEL`, `VIPER`, `WRECK_PATTERSON`, `ZEPHYR`

Two of these are unwired files, not MODEL_LIBRARY entries: `MDICKIE` (`assets/models/mdickie_char/MDICKIE.glb`) and `SOMBRA_NEGRA` (`assets/models/SOMBRA_NEGRA.glb` — the Tripo inventory confirms it is a real character file, just not a Tripo one). They have a real model in the repo; the game does not wire it up yet.

## UNCERTAIN — not counted as missing, needs an owner call

### 1. The 492 `candidate` characters with no model at all (in `model_sources.json`)

`model_sources.json` holds 606 characters with status `candidate` — explicitly proposals, "NOTHING here is canon until Mars approves it", bio starts with PROPOSAL. 492 of them have no model references at all (483 faction "Roster Candidate", 5 WWE 2K26 Announce, 4 WWE 2K26 Officials). They are NOT counted as missing above because candidacy is not "supposed to be in Bannon" — the owner has not approved them. If the owner promotes any candidate to canon/roster, they join list A the moment they are approved (they have nothing). The other 114 candidates DO have a model source on file, so they are not missing either way.

### 2. The 15 candidates whose referenced file could not be verified

14 female referees (`REFEREE_F_00`, `REFEREE_F_20`, `REFEREE_F_2_00`, `REFEREE_F_2_10`, `REFEREE_F_2_20`, `REFEREE_F_2_30`, `REFEREE_F_2_40`, `REFEREE_F_30`, `REFEREE_F_40`, `REFEREE_F_50`, `REFEREE_F_60`, `REFEREE_F_70`, `REFEREE_F_80`, `REFEREE_F_90` — note `REFEREE_F_10` IS verified) and `SHAWN_MICHAELS` each reference one GLB under `assets/models/2k26/` on the web branch, but the per-folder listings for those 15 folders were not fetched (GitHub listing calls slowed to a crawl partway through). They are candidates, so they would land here even if verified missing — but the file-existence question itself is still open for these 15.

### 3. The 121 vs 118 roster gap

The standing record says the roster is 121 characters (83 procedural-only / 38 with a GLB in MODEL_LIBRARY, counted 2026-11-22 from the then-current `BANNON_v150.html`). The engine copy examined here (`BANNON_v150.animlive.html`, web-upgrade based) yields 118 extractable roster keys (106 `_addChar` + 12 defined elsewhere). The 3-name gap is unresolved — possibly roster churn between copies. If 3 roster names exist that this lane did not extract, they could belong on list A; the counts above are for the 118 actually found.

### 4. `KRAY_Z` on main has parts only

On `main`, `assets/characters/kray_z/` holds only `kray_z_head.glb` + `kray_z_teef.glb` (parts, no body) — no body model. On `muse/web-upgrade` the same folder also holds `kray_z_default.glb`, so Kray-Z counts in section C (web-only), not section A. Worth knowing if anyone looks at main alone.

## Method (so this can be re-checked)

- Roster: extracted from the engine copy `~/workspace/bannon-animations-live/BANNON_v150.animlive.html` — 106 `_addChar` keys + 12 more from `MOVESET_DB`/`ROSTER` literals = 118 keys. `MODEL_LIBRARY` in the same copy: 101 charKeys, 232 asset URLs, 246 entries total.
- Canon: `~/workspace/bannon-424-merge-prep/buckets/B/_merge/src__data__model_sources.json` (1,081,003 B, merged web file) — 738 characters: 118 canon, 9 original, 5 numbered, 606 candidate; 474 distinct GLB paths referenced; 497 characters have no model references at all (492 candidate + 5 canon).
- File existence: verified with the GitHub connector (`get_file_contents` directory listings) on `main` and `muse/web-upgrade` — top-level `assets/models/` (135 GLBs, identical on both branches), `assets/models/2k26/` (99 dirs main / 183 web), `assets/characters/` (34 dirs main / 35 web — web adds `cody_callahan`), `assets/models/2k19|2k20|2k22|koc2|vpw2/`, the 2K26 wave indexes, and per-folder listings for every folder a missing character's model could live in. Final verified sets: 397 GLB paths on main, 587 on web. All 232 MODEL_LIBRARY asset URLs verified present on web; 230/232 on main (the 2 exceptions are `cactus_jack_alternate.glb` + `cactus_jack_classic.glb`, web-only — Cactus Jack still has 2 attires on main).
- Procedural record found and corrected: the "83 of 121" figure (MEMORY.md, counted 2026-11-22) was a MODEL_LIBRARY-wiring count on the old engine copy, not a repo-file count. Re-counted by actual file existence: 34 of 118 roster characters have no model anywhere (39 counting the 5 canon non-roster), and 45 more have one only on the web branch.
- Tripo inventory cross-check: the Tripo lane finished 2026-11-23 08:36 EST (`assets/models/TRIPO_INVENTORY.md`, Bucket D) — 120 files confirmed Tripo, 82 top-level files still UNKNOWN, 1 NOT Tripo (Sombra Negra). Consistent with this lane: Sombra Negra has a real file but is not a Tripo model; Pablo the Minotaur is named only in model_sources (no file).
- Not verified: no GLB was downloaded or parsed (connector withholds binaries); "file exists" is a directory-listing fact, not a parse of the mesh. Rigged/static status comes from `model_sources.json` `status` fields (`rigged` vs `static-needs-rig`), not from inspection.
