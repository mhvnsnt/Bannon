# Where the models live — other-games inventory for Bannon attire pull-in

Date: 2026-11-23. Method: GitHub connector (read-only). Branch checked: `main`
in every repo unless noted. The connector withholds binaries, so every entry
below is **existence + path + manifest-stated facts only — nothing has been
pulled into Bannon**. A browser download is still needed to fetch any file.

Scope rule: Bannon's own 135 Tripo GLBs in `assets/models/` are NOT listed
here — those are Bannon's own models, not pull-in sources.

## Headline counts

| Source repo | What it holds | Count |
|---|---|---|
| mhvnsnt/western-heart | GLB files named in `roster/TRIPO-REGISTRY.md` + `ROSTER.md` (Tripo originals + Tekken in-game legacy bases + reskins) | **105 GLB files across 38 named characters** (6 of them byte-identical duplicate copies of the same pull, so ~99 unique pulls) |
| mhvnsnt/AshLanev2 | Character GLBs in `public/models/cast/` (Ash Lane cast — Bannon-universe wrestlers) | **30 GLBs** |
| mhvnsnt/wwe-wrestler-models | WMXIX wrestler OBJs + No Mercy meshes | **126 WMXIX OBJs + 2,700 No Mercy meshes = 2,826 files** |
| mhvnsnt/wrestling-game | Migration target only — no models on disk per its README | 0 confirmed |
| mhvnsnt/doa4 | Carved DOA4 vertex-buffer GLBs in `carved_models/` | count + character mapping not established (see §5) |
| mhvnsnt/cape-jones | No character GLB found in-repo; its 3D model lives in Western Heart | 0 in-repo (see §6) |
| mhvnsnt/drive-storage | No manifest; Bannon's `model_sources.json` cites it for 1 character | at least 2 files, un-inventoried |
| mhvnsnt/WWE-2k-repo | Raw 2K26/2K25 source files (~119 GB in pieces), not per-character GLBs | 7,102 extracted 2K26 files |
| mhvnsnt/ConcreteDragon2 | No models on disk yet | 0 |
| mhvnsnt/teardown-fire-pro | Docs only, no models | 0 |

**Grand total of individually named pull-in models: ~2,960 files**
(105 WH + 30 AshLane + 2,826 wwe-wrestler-models; DOA4 carved GLBs and
drive-storage on top, uncounted).

Quality headline: nearly all Western Heart Tripo models are **unrigged
statics** (registry marks them 🎨 — needs generative-AI transform + auto-rig
before live use). AshLanev2 cast GLBs are **skinned/rigged** (Tarzan verified
82,306 tris, skinned, with a 1.26 MB optimized `.game.glb`). WMXIX/No Mercy
models are **raw teardown OBJs** (low-poly: ~150–490 tris per WMXIX variant),
not game-ready GLBs.

---

## 1. Western Heart — mhvnsnt/western-heart (public, branch `main`)

Source of truth: `roster/TRIPO-REGISTRY.md` (canonical living registry,
owner law 2026-10-18: Tripo = default attire, teardown/in-game models ladder
behind as later slots) + `ROSTER.md` (Nine Souls + owner-designed characters).
`asset-manifest.md` as cited by ROSTER.md was **not found** at repo root or
under `docs/` — legacy GLBs below are named in the registry/ROSTER instead.

### 1a. Tripo originals + legacy bases (GLB, per character)

| Character | Files in western-heart (branch `main`) | Format / size if stated | Quality note (as the manifest states it) |
|---|---|---|---|
| PANTERA | `roster/pantera/attires/leomon/model.glb` (A1 Leo man, owner Drive file); `roster/pantera/attires/leopard-king/model.glb` (A2, 23.3 MB); `roster/pantera/attires/leopard-king/model-rigged.glb` | GLB | A2 rigged 2026-10-20, re-rigged PR #493; A3+ are T7 King reskins (snow leopard, Crimson Rage, T7 P2) |
| ZUI (Steve Fox base) | `roster/zui/attires/attire1/model.glb` (Drunken Monk, 20.7 MB); `roster/zui/attires/attire2/model.glb` (rework v2) | GLB | A1 render own-eyes verified; needs AI transform |
| ZEN | `roster/zen/attires/attire1/model.glb` (57.4 MB); `roster/zen/spirit/model.glb` (54.4 MB); legacy `game/assets/models/zen-body.glb` (T7 Julia, Attire 2 only) | GLB | Unrigged statics; Tripo 8c46e379 + spirit 803f4cf1; Tentacle Mode (Tripo 9460095d) + Oversoul (Tripo 2bbc8e88) are Tripo IDs with no on-disk path confirmed |
| THOR | `game/assets/models/thor.glb`; `roster/thor/attires/attire1/model.glb` (same pull, byte-identical 21,459,020 B); `roster/thor/attires/attire2/model.glb` (oni-mask mimic) | GLB | Unrigged static; auto-rig before wiring |
| AWA POP (Nina base) | `roster/awa-pop/awa-pop-attire-1.glb`; `roster/awa-pop/attires/attire2/model.glb` | GLB | Owner-confirmed Tripo pulls (PR #215) |
| WATERFALL | `game/assets/models/waterfall.glb`; `roster/waterfall/attires/attire1/model.glb` (byte-identical 18,028,208 B) | GLB | Unrigged static |
| SAKU RA | `game/assets/models/saku-ra-main.glb`; `roster/sakura/attires/attire1/model.glb` (byte-identical 19,347,460 B); `game/assets/models/saku-ra.glb` (legacy) | GLB | Unrigged static |
| PURPLE RAIN | `game/assets/models/purple-rain-main.glb`; `roster/purplerain/attires/attire1/model.glb` (byte-identical 18,982,308 B); `game/assets/models/purple-rain.glb` (legacy) | GLB | Unrigged static |
| RAVE / KIKO TANAKA (Lei base) | `game/assets/models/kiko-tanaka.glb` (A1 hooded); `game/assets/models/kiko-tanaka_alt1.glb` (A2 unrobed "ghost Tanaka"); `game/assets/models/rave.glb` (Lei in-game base, ladders back) | GLB | Unrigged statics |
| CAPE JONES / CYBORG X | `game/assets/models/cape-jones.glb` | GLB | Unrigged static; = Cyborg X Attire 1 per canon |
| SKULL (Bryan base) | `roster/skull/attires/attire1/model.glb`; `game/assets/models/skull.glb` (Bryan base, ladders back) | GLB | Unrigged static; auto-rig before live swap |
| ZAFINA (reskin, no Tripo) | `roster/zafina/attires/golden-pharaoh/zafina-golden-pharaoh.glb` (WH reskin of T7 Zafina P1, wired 2026-10-22) | GLB | Ladders into Mariposa's attires; Zafina is never a separate fighter |
| MARIPOSA | `game/assets/models/mariposa.glb`; `roster/mariposa/attires/slot2/model.glb` (same pull, byte-identical 21,221,888 B); `game/assets/models/zafina.glb` (T7 base, ladders back) | GLB | A1 is a Tekken-wire build, A2 is the Tripo butterfly |
| BAEK / KEVIN | `roster/baek/attires/attire1/model.glb` (Kevin Tripo); `game/assets/models/baek.glb` (original Baek, A2) | GLB | Unrigged static |
| KING TYRANT | `roster/king-tyrant/attires/attire1/model.glb` (White Tyrant); `attire2/model.glb` (Tyrant King); `attire3/model.glb` (Black Snow); `attire4/model.glb` (Fight Gear) | GLB | Unrigged statics; A2 cape + A3 robe are cloth-rig follow-ups |
| STAR (Christie base) | `roster/star/attires/attire1/model.glb` (Red Latex); `attire2/model.glb` (After Dark); `attire3/model.glb` (Capoeira Gold); `attire5/model-improved.glb` (rated-M lane); `attire5/model.glb` (superseded, kept); `game/assets/models/star-house49.glb` (classic, ladders back) | GLB | Unrigged statics |
| SILVERTONGUE (Lili base; "never use the old name") | `roster/silvertongue/attires/attire1/model.glb` (23.87 MB); `roster/silvertongue/attires/spy-debut/` (A2); `roster/silvertongue/attires/attire2/model.glb` (A3 rated-M; `model-improved.glb` beside it unwired); `roster/lili/attires/noir-gala/` (A4); `game/assets/models/lili.glb` (base) | GLB | A1 static, needs auto-rig; A3 already rigged (22-bone) |
| MICHIKO (Katarina base) | `roster/michiko/attires/attire1/model-rigged.glb` (Bone Goddess); `roster/michiko/attires/attire2/model-rigged.glb` (Biker Chick); `game/assets/models/michiko.glb` (fallback base) | GLB | **Auto-rigged** (rare in this repo); raw pulls in release `michiko-a1-tripo-20261021` |
| DXMMII | `roster/dxmmii/attires/attire1/model.glb` (60 MB decoded); blob-identical `tools/limb-system/dxmmii/viz/dxmmii_plain.glb` | GLB | Meshopt; replaced wooden dummy 2026-10-19 |
| PHANTOM (Yoshimitsu base) | `roster/phantom/attires/attire1/model.glb` (21.96 MB, 1,053,849 verts); `game/assets/models/phantom.glb` (base, ladders back) | GLB | Unrigged static, 1 mesh / 0 skins |
| NIGHTWOLF | `roster/nightwolf/attires/attire1/model.glb` (21.87 MB, 1,015,766 verts); `game/assets/models/nightwolf.glb` (base, ladders back) | GLB | Unrigged static |
| JIN KAZAMA (Bloodline Ember reskin) | `roster/jin/attires/bloodline-ember/jin-bloodline-ember.glb` (built from untouched `game/assets/models/jin.glb`) | GLB | Outfit/attire, NOT a form; ladders into Phantom's attires |
| SAM-UR-A1 | `roster/sam-ur-a1/attires/attire1/model.glb` (22.8 MB meshopt) | GLB | Owner Tripo link, pulled 2026-10-19 |
| DOC FRANK | `roster/doc-frank/attires/attire1/post-transform/model.glb` (20.6 MB); `attire2/base\|transformed/model.glb`; `attire3/base\|transformed/model.glb`; `attire4/base/model.glb` (19.8 MB) + `attire4/transformed/model.glb` (21.2 MB) | GLB | All four attires are two-form (base + transformed); unrigged statics |
| CAIN ELIAS | `roster/cain-elias/attires/attire1/model.glb` (biker, 21.7 MB); `roster/cain-elias/attires/attire2/model.glb` (fight gear, 21.9 MB) | GLB | Unrigged statics; renders own-eyes verified |
| VAIN ABEL | `roster/vainabel/attires/attire2/model.glb` (19.8 MB); `attire3/model.glb` (19.6 MB); `attire4/model.glb` (20.3 MB) | GLB | Unrigged statics; **Attire 1 Tripo (f7e90de8) is NOT on disk (missing)** |
| BURGER | `roster/burger/attires/attire1/model.glb` (20.7 MB) through `attire7/model.glb` (22.0 MB) — 7 attires (Demon Mode, Cursed Human, Feral Hunger, Getting Hungry, Mini Tank, Speed Demon, The Mouth) | GLB | Unrigged statics; A8+ Big Bob / Slim Bob planned, not on disk |
| GYOU | `roster/gyou/attires/spirit-form/model.glb` (17.0 MB meshopt, Fiery Face) | GLB | Spirit form only; unrigged static |
| KRONOS | `roster/kronos/attires/attire1/model.glb` (19.1 MB); `attire2/model.glb` (20.4 MB Timberwolf); `attire3/model.glb` (21.5 MB, fully suited, Wolverine claws) | GLB | Unrigged statics |
| DIABLO (Heihachi base) | `roster/diablo/attires/attire1/model.glb` (22.8 MB); `attire2/model.glb` (22.5 MB, Devil God); `game/assets/models/diablo.glb` (Heihachi conversion, ladders back) | GLB | Unrigged statics |
| SLICE (Dragunov base) | `roster/slice/attires/attire1/model.glb` (raw pull 18,884,292 B, release `slice-tripo-pulls-20261021`); `roster/slice/attires/attire2/model.glb` (T7 Dragunov build, PR #433) | GLB | Unrigged static |
| KORESHI | `roster/koreshi/attires/attire1/model.glb` (25.4 MB meshopt) | GLB | Unrigged static |
| KINPO (Asuka base) | `roster/kinpo/attires/attire1/model.glb` (20.3 MB); `attire2/model.glb` (18.4 MB, Goth Sport); `game/assets/models/kinpo.glb` (Asuka base, ladders back); `game/assets/models/kinpo-t8.glb`; `game/assets/models/kinpo_alt1.glb` | GLB | Unrigged statics; originals in release `kinpo-tripo-pulls-20261020` |
| DEMONIO (RIN's vessel) | `roster/demonio/attires/attire1/model.glb` (per ROSTER.md — RIN fights in Demonio's body) | GLB | Path from ROSTER.md; no size stated |
| TOU (Paul base) | `game/assets/models/tou-soul-tex.glb` (own Eastern Mind body, 2026-11-10); `game/assets/models/tou-body.glb` (assembled Paul body, legacy) | GLB | Paul is his fighting base / held kit, not his body |
| KAI (Eddy base) | `game/assets/models/kai-soul-tex.glb` (own Eastern Mind body); `game/assets/models/kai-body.glb` (T7 Eddy shell, legacy) | GLB | — |
| SHA / SAKU RA legacy | `game/assets/models/sha-body.glb` (T7 Xiaoyu GLB, legacy) | GLB | Ling Xiaoyu TMD also last-attire only |
| RIN (retired stand-in) | `game/assets/models/rin-body.glb` — Steve Fox stand-in, **retired** per owner 2026-10-15 (Steve body belongs to Zui) | GLB | Do not use as RIN |

### 1b. Western Heart — fighters with NO model on disk (owner queue, 2026-10-22)

Do not invent models for these; the registry says they still need one:
DIO (legacy `game/assets/models/dio.glb` exists but owner says model still
needed), PANDA, KUMA, JIN (Eastern Mind version — NOT Jin Kazama), BRUNO
(legacy `bruno.glb` exists, still needed), SCIMITAR (legacy
`scimitar-rigged.glb` exists, still needed), NEGATIVO / N3G4TIV0 (legacy
`n3g4tiv0.glb` exists, still needed), YUKIHYO (legacy `yukihyo.glb` exists,
still needed), CHORDZ, OGRE, LAW, GON (approved design only, no model).

Note: BRUNO, YUKIHYO, SCIMITAR and N3G4TIV0 legacy GLBs above ARE on disk as
legacy files even though the owner still wants proper models for them —
they are counted in §1a's legacy rows (dio/bruno/scimitar/n3g4tiv0/yukihyo
= 5 files).

---

## 2. AshLanev2 — mhvnsnt/AshLanev2 (private, branch `main`)

The Ash Lane game. Its cast GLBs are rendered and documented in
`docs/art-refs/glb-renders/README.md` (real three.js renders of every
character GLB in `public/models/cast/`, captured 2026-10-05, 30 models).
Paths below are `public/models/cast/<NAME>.glb` — filenames inferred from the
render-table names; a browser tree check should confirm them byte-for-byte,
because the connector withholds binaries and code search returned nothing
for this repo. The pipeline doc (`docs/asset-pipeline/README.md`) says the
shipped form is `<name>.game.glb` (meshopt + WebP) in `public/models/`,
verified on Tarzan: source `TARZANIAN_DEVIL_dec_repaired.glb` 5.86 MB /
82,306 tris / skinned → `.game.glb` 1.26 MB (−78%), skinning intact.

| Character (as named in the render table) | Path | Height | Quality note (render README, 2026-10-05) |
|---|---|---|---|
| AARON_RUBEN | `public/models/cast/AARON_RUBEN.glb` | 1.83 m | OK |
| BANNON_muscular_skinned | `public/models/cast/BANNON_muscular_skinned.glb` | 1.85 m | **WHITE — texture load failure** |
| BRUTUS | `public/models/cast/BRUTUS.glb` | 1.85 m | OK |
| CAIN_ELIAS_gear | `public/models/cast/CAIN_ELIAS_gear.glb` | 1.85 m | OK (dual-figure render — check model; may contain a duplicate mesh) |
| CAIN_ELIAS_snakeskin | `public/models/cast/CAIN_ELIAS_snakeskin.glb` | 1.85 m | OK |
| CIPHER_rigged | `public/models/cast/CIPHER_rigged.glb` | 1.85 m | OK |
| CODY_gear_skinned | `public/models/cast/CODY_gear_skinned.glb` | 1.90 m | **WHITE — texture load failure** |
| CODY_sober | `public/models/cast/CODY_sober.glb` | 1.85 m | OK |
| CODY_stressed | `public/models/cast/CODY_stressed.glb` | 1.84 m | OK |
| ECHO | `public/models/cast/ECHO.glb` | 1.85 m | OK (green hair) |
| EDWIN_KENNEDY | `public/models/cast/EDWIN_KENNEDY.glb` | 1.88 m | OK |
| EL_TORO_DE_ORO | `public/models/cast/EL_TORO_DE_ORO.glb` | 1.90 m | OK |
| HALL_NIGHTER | `public/models/cast/HALL_NIGHTER.glb` | 1.85 m | OK |
| HOLLOW | `public/models/cast/HOLLOW.glb` | 1.78 m | OK |
| JAGER | `public/models/cast/JAGER.glb` | 1.90 m | Washed out — check textures |
| KOBRA | `public/models/cast/KOBRA.glb` | 1.82 m | OK |
| MAIME_skinned | `public/models/cast/MAIME_skinned.glb` | 1.88 m, 15 meshes | **WHITE — texture load failure** |
| MAIME_tattered_skinned | `public/models/cast/MAIME_tattered_skinned.glb` | 1.80 m, 14 meshes | **Partial — broken/artifacted** |
| MASTER_SENSEI | `public/models/cast/MASTER_SENSEI.glb` | 1.74 m | OK |
| NPC_FINXSSE | `public/models/cast/NPC_FINXSSE.glb` | 1.80 m | OK |
| ONYX_corset_skinned | `public/models/cast/ONYX_corset_skinned.glb` | 1.85 m | **WHITE — texture load failure** |
| ONYX_skinned | `public/models/cast/ONYX_skinned.glb` | 1.85 m | OK |
| ONYX_straightjacket | `public/models/cast/ONYX_straightjacket.glb` | 1.72 m | OK |
| ONYX_street | `public/models/cast/ONYX_street.glb` | 1.85 m | OK |
| PABLO | `public/models/cast/PABLO.glb` | 1.95 m | OK |
| SOMBRA_NEGRA_rigged | `public/models/cast/SOMBRA_NEGRA_rigged.glb` | 1.61 m*, 17 meshes | **BROKEN — skinning collapses in three.js** (renders as black blob; 58-joint rig needs repair) |
| STAN_COMBS_gear | `public/models/cast/STAN_COMBS_gear.glb` | 1.85 m | OK |
| STATIC | `public/models/cast/STATIC.glb` | 1.80 m | OK |
| STICKUP | `public/models/cast/STICKUP.glb` | 1.84 m | OK (pink pants) |
| TARZANIAN_DEVIL_skinned | `public/models/cast/TARZANIAN_DEVIL_skinned.glb` | 1.90 m | OK; source `TARZANIAN_DEVIL_dec_repaired.glb` 5.86 MB, 82,306 tris, skinned; shipped `.game.glb` 1.26 MB |

*SOMBRA_NEGRA height is bones-only bbox; bind-pose geometry bbox collapses.
No root README.md exists in AshLanev2 (only `docs/` READMEs). No other model
directory was found by this lane.

---

## 3. wwe-wrestler-models — mhvnsnt/wwe-wrestler-models (private, branch `main`)

Wrestler models reverse-engineered from two classic wrestling games, for the
Western Heart chimera build. README is the source of truth here.

| Source game | Models | Format | Location |
|---|---|---|---|
| WWE WrestleMania XIX (GameCube, 2003) | **126 wrestler OBJs** from all 111 character slots (78 populated slots, some with variants) | Wavefront OBJ, from YOBJ containers (v0x00040001, s16 verts ÷64) | `wmxix/wrestlers/` — directories `000`–`077` map to the game's wrestler slot IDs |
| WWF No Mercy (N64, 2000) | **2,700 meshes** | Wavefront OBJ (+ vertex colors, `.vc` sidecars) | `no-mercy/models/` — `unlabeled/` 2,431 attire meshes; `body_parts/` 220 CAW parts; `face/` 48 face/hair meshes; `attire_parts/` 1 mesh |

WMXIX detail (`wmxix/EXTRACTION-MANIFEST.txt`, read 2026-11-23): per-slot
variant counts and tri counts only — **no wrestler names**. Slots 000–059
have var0/var1 meshes (~127–485 tris each); slots 081–085, 090–097, 099–102,
110 are small (~131–485 tris); slots 060–080 are empty (NO YMG FILES);
several slots are DUMY placeholders (003, 005, 011, 014, 023, 024, 027, 029,
032). Slot→wrestler-name mapping was NOT established by this lane — it lives
in Western Heart teardown docs (`western-heart/teardown/wmxix/`) or in the
No Mercy/WMXIX game data, not in this repo's manifest. 70-bone skeleton
decoded separately (see Western Heart teardown).
No Mercy detail: `no-mercy/models/manifest.json` maps each mesh to its file
ID and human-readable label — that file was NOT read (large); per-wrestler
mapping for Bannon's No Mercy characters (Perk Spangled, Stone Core,
O. Godd Damme, Wildebeest, Kage, Zephyr, Mortus, Golem, Ronin, Atlas Vance
per Bannon's `model_sources.json`) should be resolved from that manifest.
Extraction scripts: `tools/wmxix/extract_wrestlers.py`,
`tools/no-mercy/` (LZSS, FileTable parsers).

---

## 4. wrestling-game — mhvnsnt/wrestling-game (private, branch `main`)

Standalone wrestling game, separated from Western Heart per owner directive
2026-10-13 ("wrestlers live here, Western Heart keeps everything else").
README says the roster sources are No Mercy (~2,700) and WMXIX (126) **in
`mhvnsnt/wwe-wrestler-models` — migrating here**, plus Def Jam: Fight for NY
(TBD, pull in progress) and community models (TBD, ongoing). Planned tree:
`wrestlers/no-mercy/`, `wrestlers/wmxix/`, `wrestlers/def-jam-ffny/`,
`animations/`, `arenas/`, `docs/`. **No model files were confirmed on disk
here by this lane** — the README describes a migration, not a completed one,
and the connector cannot list trees. Treat as 0 confirmed until a browser
tree check confirms whether `wrestlers/` has landed anything.

---

## 5. doa4 — mhvnsnt/doa4 (private, branch `main`)

Dead or Alive 4 (Xbox 360) teardown working dir. `carved_models/` holds
**carved vertex-buffer GLBs** (`chrone` / `chrthree` / `chrtwo` / `mot` /
`stg`). No per-character names or counts were established by this lane —
that mapping lives in `MODELS-ANIMATIONS.md` / `EXTRACTION-REPORT.md`,
which were not read. Big archives ship as tar-split release assets
(release `doa4-workdir-v1`: `doa4-extracted.tar.part-*`,
`doa4-extracted_afs.tar.part-*`, `doa4-rebuild_tmp.tar.part-*` with
`SHA256SUMS-doa4.txt`). Curated outputs also live in
`western-heart/teardown/dead-or-alive-4/`.

---

## 6. cape-jones — mhvnsnt/cape-jones (public, branch `main`)

Show repo for the Cape Jones series. README lists `animation-study/`
(model sheets, rigs), `docs/` (show bible/canon), `production/` (episode
files). **No character GLB inventory was found in this repo** — the 3D
model of Cape Jones himself lives in Western Heart
(`western-heart/game/assets/models/cape-jones.glb`, §1a), and the repo's 3D
work is the 2D Blender puppet/rig pipeline (PURPLE LOT V2), not GLB
characters. Caveat: the connector's code search returned nothing for this
repo and no tree listing was possible, so a browser tree check is the only
way to fully rule out stray GLBs here.

---

## 7. Other repos checked

| Repo | Finding |
|---|---|
| mhvnsnt/drive-storage (private) | README is a stub ("Permanent home for assets moved off Google Drive"). No manifest, no inventory possible via connector. But Bannon's `model_sources.json` cites `drive-storage` as the source for **Cyborg Stick-Up (2 attires)**, so it holds at least those models. Needs a browser tree check. |
| mhvnsnt/WWE-2k-repo (private) | Raw WWE 2K26/2K25 source files — ~119 GB in ≤100 MB pieces. `2k26-raw/extracted/` = 7,102 extracted 2K26 files; `2k26-raw/MANIFEST.tsv` + `INVENTORY.md` + CAK toolchain (AuroraForge). **Not per-character GLBs** — this is the raw material Bannon's 2K26 extraction lane works from. Same content also on Bannon branch `muse/2k26-raw`. |
| mhvnsnt/ConcreteDragon2 (private) | No models on disk. README: fighters are original Concrete Dragon characters "produced with the owner's existing humanoid rig pipeline (the Western Heart tooling), not source-game material"; cast = CD1 roster names redesigned as realistic people. Nothing to pull yet. |
| mhvnsnt/Brutal-Fist (private) | No root README found (only `tools/psx/README.md`, `tools/weight-paint-pwa/README.md` matched). 3D PS1-style fighter/wrestling game per its description. Not inventoried — needs a browser tree check. |
| mhvnsnt/teardown-fire-pro (private) | Docs only (grade: DOCS). No Fire Pro binary, save, or extracted data was read; game is on the owner's PC only. No models. |
| mhvnsnt/game-reverse-engineering, mhvnsnt/teardown-tekken7, mhvnsnt/dream-girl, mhvnsnt/ragdoll-wrestler, mhvnsnt/Infinity-Fighter, mhvnsnt/Wrestli6game-3, mhvnsnt/Breakbones-hall-of-meat, mhvnsnt/ConcreteDragon, mhvnsnt/M-Hero-Simulator-, mhvnsnt/def-jam-fight-for-ny, mhvnsnt/wrestlemania-xix-mod | Not read by this lane (172 repos total; time/rate-limit budget went to the repos with known model holdings). `def-jam-fight-for-ny` is described as "Def Jam: Fight for NY ISO" (likely an ISO, not models). These are the next candidates if synthesis needs more. |

---

## 8. Cross-check: what Bannon already maps (from Bannon's own file)

Read from `mhvnsnt/Bannon` branch `main`, `src/data/model_sources.json`
(87 characters, 176,759 chars — NOTE: the web-branch version downloaded
2026-11-23 is 1,081,003 bytes, much larger; synthesis should re-check it,
it may map more). Model-source entries by origin game:

- western-heart: **50 entries** (Cain Elias, Vain Abel, Buffalo Bill, Pantera, Yukihyō, King Tyrant, Star, Kronos, Theory, Awa Pop, Kinpo, Michiko, Bruno, Doc Frank, Kevin, Cornerstone, Purple Rain, Scimitar, Silvertongue, Skull, Zui, Kiko Tanaka, + others)
- AshLanev2: **17 entries** (Cain Elias ×3, Edwin J. Kennedy ×2, Jager ×3, Master Sensei ×1, Pablo ×2, Tarzanian Devil ×1, Titan ×2, Wreck Patterson ×3)
- No Mercy: **14 entries** (Perk Spangled, Stone Core, O. Godd Damme, Wildebeest, Kage, Zephyr, Mortus, Golem, Ronin, Atlas Vance)
- drive-storage: **2 entries** (Cyborg Stick-Up ×2)
- Bannon itself: 13 entries; WWE 2K26/2K25/2K24/2K23/2K22/2K20/2K19 mods: the rest; GTA V: 1 (Ronye)

Those Bannon-side paths are copies already in Bannon (`assets/characters/...`,
`assets/models/...`) — the source-repo originals are the tables in §1–§3
above. AshLanev2 names in Bannon's mapping that are NOT in the 30-model
render table: **Titan, Wreck Patterson** (their AshLanev2 source files were
not in the render README's 30 — verify their paths separately), and
**Cody** (Bannon has no Cody mapping yet, though AshLanev2 holds 3 Cody
GLBs). AshLanev2 names NOT yet mapped into Bannon at all: Aaron Ruben,
Brutus, Cipher, Echo, El Toro de Oro, Hall Nighter, Hollow, Kobra, Maime
(×2), NPC Finxsse, Onyx (×4), Sombra Negra, Stan Combs, Static, Stickup —
prime pull-in candidates for synthesis, subject to the quality notes in §2.

---

## 9. Repos / items this lane could NOT read

- **Any repo tree listing / binary GLB**: the GitHub connector withholds binaries and has no tree-list tool; all paths above come from text manifests and READMEs, not from listing directories. A browser tree check is needed to confirm exact filenames (especially AshLanev2 `public/models/cast/` filenames and whether `wrestling-game/wrestlers/` has landed anything).
- **WMXIX slot→wrestler names**: not in `wwe-wrestler-models`; needs WH teardown docs or the game data.
- **No Mercy per-mesh labels**: in `wwe-wrestler-models/no-mercy/models/manifest.json`, not read (large file).
- **DOA4 carved-model character mapping**: in `doa4/MODELS-ANIMATIONS.md`, not read.
- **drive-storage contents**: no manifest; needs a tree check.
- **Brutal-Fist, dream-girl, ConcreteDragon, ragdoll-wrestler, game-reverse-engineering, teardown-tekken7, Infinity-Fighter, Wrestli6game-3, Breakbones-hall-of-meat, M-Hero-Simulator-, wrestlemania-xix-mod, def-jam-fight-for-ny**: not read (see §7).
- **Rate limit**: one GitHub 429 hit mid-lane; calls were spaced after that. No data was lost — the affected read (WH TRIPO-REGISTRY) was retried and saved whole (50,510 chars).
- **Bannon web-branch `model_sources.json`** (1,081,003 B): not re-read; main-branch version used for §8.

## Sources (all read 2026-11-23 via the GitHub connector, branch `main`)

- `western-heart`: `roster/TRIPO-REGISTRY.md`, `ROSTER.md`
- `AshLanev2`: `docs/art-refs/glb-renders/README.md`, `docs/asset-pipeline/README.md`
- `wwe-wrestler-models`: `README.md`, `wmxix/EXTRACTION-MANIFEST.txt`
- `wrestling-game`: `README.md`
- `doa4`: `README.md`
- `cape-jones`: `README.md`
- `drive-storage`: `README.md`
- `WWE-2k-repo`: `README.md`
- `ConcreteDragon2`: `README.md`
- `teardown-fire-pro`: `README.md`
- `Bannon`: `src/data/model_sources.json` (main branch; cross-check only)
- Repo list: `search_repositories user:mhvnsnt` (172 repos total, 2 pages)
