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
## Sourcing rule (Mars, 2026-11-19)

If it isn't accessible on Steam, go find it anywhere else — archive.org, modding communities, wherever it can be gotten from. Don't ask, don't wait. (Mars owns a lot of games on Xbox and there's no way to get those files off an Xbox, so alternate sourcing is the path for all of them.)

## Pre-made parts first (Mars, 2026-11-20)

Don't hand-build what already exists and works well. Before decoding/decrypting/reverse-engineering/building anything from scratch, go get the pre-made part from wherever it already exists and work FROM it.

Mars's machine metaphor: "you don't build a battery for a machine or a cog for a machine from scratch you order it online and you just replace the cog."

Spend the work on the innovative parts, not re-doing what's already well-built. Source categories: commercial games; open source; closed-source teardowns; fan translation / ROM hacking scene; modding community; fan-made tools and docs; decompilations (decomps) and recompilations (recomps); community knowledge (Xentax/ZenHAX, TCRF, wikis, FAQs, archive.org).
