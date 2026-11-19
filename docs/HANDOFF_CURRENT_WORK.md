# Handoff: current work

Running log so other agents can pick up. Append your own section; do not rewrite other sections.

## Arena creator: all custom arenas preserved for Unreal (2026-11-19)

**What was done**
- Catalogued every arena and venue in the repo with screenshots from the current web build: `docs/arenas/ARENA_CATALOG.md`, images in `docs/arenas/img/`, taken by `tools/harness/arena_catalog_capture.cjs`. The set covers 17 promotion presets, 3 base ring themes, 5 environments, 6 economy venues and the canon venues from the books.
- Researched how the 2K23–2K26 arena creator is organised, plus real-world ring, barricade, stage and cage dimensions, with cited URLs: `docs/arenas/ARENA_CREATOR_DESIGN.md`.
- Wrote the Unreal arena creator in `unreal/Source/BannonEngine/{Public,Private}/Arena/`:
  - `UBannonArenaDefinition` (UPrimaryDataAsset, type `BannonArena`) with 2K-style category slots;
  - `UBannonArenaJsonLibrary` for JSON load and save;
  - `ABannonArenaBuilder`, which builds a venue at real scale in cm, with placeholders until art fills the slots.
- Preserved every arena as JSON: `unreal/Content/Data/Arenas/*.json` holds 26 arenas, including the canon-only `canon_the_pit.json`, and `venues/` holds 6 shells. They are generated from `BANNON_v150.html` by `tools/arenas/export_web_arenas.cjs` and checked by `tools/arenas/validate_arena_json.cjs`.
- Legacy web arenas are untouched. An open item for the owner-requested 2K arena-creator source/assets was added to `HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md`.

**State**
- UE is not installed on the box. None of the C++ has been compiled; only the structural gate (`scripts/verify_unreal_modules.cjs`) and the JSON schema validator ran.
- The web build has no embedded ring or octagon GLB (`RING_GLB_B64` / `OCTAGON_GLB_B64` are undefined), so every web arena uses the procedural ring.

**Next (once UE 5.8 is installed)**: full list in `docs/arenas/ARENA_CREATOR_DESIGN.md` §6.
1. Compile and fix `BannonEngine/Arena`.
2. Register the `BannonArena` primary asset type in DefaultGame.ini, and import the JSON into definition assets.
3. Test map with `ABannonArenaBuilder` (`ArenaJson="buc.json"`); screenshot all 26 arenas from the same cameras as `docs/arenas/img` for before/after.
4. Replace placeholders with production kits (ring, stage per shell, trons, barricades, announce tables, crowd, ribbons) and render the `gen:` textures.
5. Wire the post-process/fog, the entrance director (`GetStageFrontCm` / `GetRampEndCm`) and rope physics (`ApplyToArenaActor`).
6. Build an in-game creator UI on the same spec.

## Web-game upgrade program (2026-11-19, coordinator: Muse)

**What was done**
- Integration branch `muse/web-upgrade` (head 4404c360): main (81435eae7) + wwe2k-wireup (aead3fd1) merged with ZERO conflicts. Verified: 22 wwe2k components, AKI retarget plan, characters dir, 33 arena JSONs, 12 FBX clips; BANNON_v150.html carries both sides (presentation standard + FBX moves).
- KEY FINDING: BANNON_v150.html (4.16 MB) is the live engine — all recent engine fixes went there; index.html is stale v116 (3.86 MB). The AKI retarget plan's claim that index.html is the working engine is wrong per git history; anchors must be verified against BANNON_v150.html.
- Fanned out three workstreams (branches off muse/web-upgrade): MODELS (muse/web-upgrade-models), ROPES + RING (muse/web-upgrade-ropes), PHYSICS MOVES (muse/web-upgrade-physics). FRONTEND + HOSTING follow after 1–3 land and merge.

**Mars's rules folded in (2026-11-19)**
- Multi-source roster: per wrestler, multiple models (one per source game) + multiple movesets (one per source game), mix and match freely; roster/creation frontend picks model and moveset separately.
- Canon program: pulled-in wrestlers get custom canon names (Numbered/On-Engine), bio, numerology + astrology; creation suite supports parts-mixing across games + whole model as attire; character data model carries canon identity fields (canon_name null until Mars approves; real name is the working label — do NOT invent canon names).
- Arena directive: 2K ring/arena pieces + full creation suite wired like the K2 menus; arena creator follows 2K categories (venue, stage, titantron, ramp, ring, ringside, lighting, crowd, signage, props); Bannon's own versions built from 2K pieces when the full-pull lane delivers them.
- Design rule: innovative systems done the commercial way — no big flashing score, no obstructive HUD; quiet, immersive presentation.
- Standing: no merge to main before Mars's visual confirmation (the playable link IS the check); legacy procedural = selectable options, never deleted; arena mapping UNCONFIRMED; 53 move renames pending (do NOT invent names).

**State**
- Workstream agents write status to their own docs/handoff/web-upgrade-<stream>.md (not this file — avoids merge conflicts); coordinator consolidates here at integration.
- Do not touch: Grok Bot's branches; unreal/ (read-only for this program); the declined-items coordinator's 2K/VPW2/KoC2/Steam sourcing; the PAC lane; the VPW2 hidden-25 render lane; the arcade chat's live site.

**Next**
1. Merge the three workstream branches into muse/web-upgrade when they report.
2. Spawn FRONTEND (HUD2K wiring, upgraded-defaults UI, legacy options, performance pass), then HOSTING (Oracle VM deploy + phone-sized play test).
3. Deliver the playable link to Mars; main merge follows his confirmation.

## Web-game upgrade: ropes + ring merged (2026-11-19)

- Merged `muse/web-upgrade-ropes` into `muse/web-upgrade` (eacd062c → e7a728f3, 7 files, +1649, 0 deletions, gitleaks clean).
- Ropes are real Rapier physics objects now (brick `BANNON_ROPES_RAPIER` in both engine files, 12 ropes / 108 bodies, 10/10 headless tests in `tools/harness/rope_rapier_truth.cjs`). Real ring GLB `assets/ring/bannon_ring.glb` is the default; procedural ring is a selectable option ("Classic procedural ring"). Arena creator gained a Ring Model row, a real-rope-physics toggle, and Ring Parts drop-in slots. Detail: `docs/handoff/web-upgrade-ropes.md`.
- NOT yet browser-verified: live check must assert `BANNON_RING_GLB.info().status === 'glb'` and `BANNON_ROPES_RAPIER.status().built === true` after the bell.
- Open: no baked BANNON logo on the mat; no octagon GLB yet; 2K ring/arena pieces pending the full-pull lane (slots ready). Models + physics-moves workstreams still running; frontend + hosting follow.

## Web-game upgrade: physics moves merged (2026-11-19)

- Merged `muse/web-upgrade-physics` into `muse/web-upgrade` (68fb9ceb → 63c8d7de, 458 files, +27,401/−65, 0 file deletions vs each parent). Merge conflicts were the two engine files' end-of-file bricks only — resolved keeping BOTH sides' bricks (ropes, then AKI); post-merge syntax verified (220 + 212 inline script blocks, 0 failures via node --check).
- AKI retarget is in: converters `tools/aki/aki_to_bannon.py` + `tools/tekken/whanim_to_bannon.py`; 429 clips (46 AKI + 383 Tekken, manifest 985→1,414); per-game moveset registry `assets/moves/moveset_sources.json`; roster 121→127; bricks `BANNON_AKI_MOVES` + `BANNON_MOVESET_SOURCES` in both engine files; CAPTURES +25, PAIRS +20. Detail: `docs/handoff/web-upgrade-physics.md`.
- Gates: G1–G5, T1–T5, G6, G7, G8, G10 PASS (G7 caveat: damage=0 by the hp measure; G5 handedness UNVERIFIED). **G9 NOT DONE — needs Mars's eyes on the live game** (headless harness runs ~1fps under SwiftShader and cannot catch the spear mid-flight).
- Open: dive-clip gap (poseDive fully procedural — Frog Splash data-only); submission-clip gap (no poseHold/poseSub); the four + Pantera/Yukihyō not in the HTML engine's spawnable roster (frontend's job); King voice/sfx + pantera_leoman_t3real.glb not fetched; pre-existing .src.html drift (missing full-pull FBX CAPTURES/PAIRS — frontend should sync); 82 pre-existing gitleaks findings (not this program's).
- Models workstream still running; frontend + hosting follow.

## Web-game upgrade: models merged (2026-11-19)

- Merged `muse/web-upgrade-models` into `muse/web-upgrade` (376a34c3 → f9a486ab, 16 files, +8,255/−102, 0 file deletions vs each parent, gitleaks clean). Merge conflicts: `BANNON_v150.src.html` end-of-file bricks only (resolved keeping BOTH sides' bricks — AKI, then models — mirroring the clean auto-merge of `BANNON_v150.html`, brick order ropes → AKI → MOVESET_SOURCES → MODEL_SOURCES in both files) + one `tools/harness/harness_lib.cjs` formatting conflict (kept the HEAD side; semantically identical). Post-merge syntax verified (221 + 213 inline script blocks, 0 failures via node --check); model data byte-identical between the two engine files.
- Imported GLBs are the default roster now: canonical data `src/data/model_sources.json` (+ `.ts`) — 34 characters, 76 model sources (55 rigged, 21 static), 33 defaults; per wrestler N models keyed by source game, 4 attire slots, parts API, canon identity fields (`canon_name` null until Mars approves — nothing invented; 18 candidates are PROPOSALS ONLY). Engine: 24 new + 9 changed `CHAR_MODEL_DEFAULTS`, 76 `MODEL_LIBRARY` rows, rigged alts by 2K slot, 9 legacy defaults kept as `*_legacy` (never deleted), `Chest` added to `BONE_MAP_EXACT`, per-character bind-height hook, `BANNON_MODEL_SOURCES` end brick registering the 22 new characters. Roster JSONs 32 → 59 entries. The four Numbered CPU auto-rigged in Blender (rigid part assignment; 22 Mixamo joints each; skinqa 4/4 PASS) — usable in-ring with a rigid-segment look; UniRig remains the documented GPU upgrade path. Detail: `docs/handoff/web-upgrade-models.md`.
- Verification: harness 4/5 PASS — Cain 2.129 m, Titan 2.00 m exact, Theory 1.70 m exact (static, as expected), Perk 1.803 m; **Pantera FAILs height only (2.174 m vs 1.93 m target), cause PROVEN: `BANNON_SCULPT` stretches the mesh at bind (engine-assigned DNA shape), not the bind scale** — fix belongs in the sculpt/DNA lane (normalize morphed mesh to pre-sculpt height, make `size` girth-only, or measure height post-sculpt). Second real engine issue found: the sculpt recomputes bounding boxes on meshopt-quantized meshes and poisons them (±32767 raw int16 reads) — it needs a denormalization-aware vertex path. Both flagged for the frontend lane; tolerance was NOT widened to hide either.
- Caveats: Theory gets no default (all 4 attires are unrigged statics); physics skeleton stays fixed scale (taller/shorter visuals may show slight grip-position mismatch — pre-existing). Creds file `~/.git-credentials-bannon` vanished mid-lane and was rebuilt from the PAT in the local .env (something is deleting dotfiles in $HOME — same class of loss as the earlier /tmp wipe).
- All three first-wave workstreams are now merged. FRONTEND spawns next, then HOSTING + the phone-sized play test.
