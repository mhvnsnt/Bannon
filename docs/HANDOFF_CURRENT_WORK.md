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

## Muse owner-source integration: Grok Bot's declined items + VPW2/KoC2 (2026-11-19)

**What was done**
- Landed Grok Bot's three declined items (from `HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md`, PR #97) plus Mars's sourcing expansion (VPW2 + KoC2 as top priorities, all Japanese games): PRs #103 (MDickie world + Fire Pro CPU logic), #104 (KoC2 grappling + crowd specs), #106 (2K→Unreal: controls, reversals, camera + entrances, move maps), #107 (northstars: Shot Caller, Flow, turnbuckle, crowd, ragdoll). Lane D's VPW2 wiring docs (`docs/jp-sourcing/`) merged on `muse/owner-source-integration` (this branch).
- VPW2 fully extracted (28,302 files, 194 MB, 13,090/13,090 verified) and KoC2 fully extracted (49,214 files decoded, Spike LZSS cracked) into western-heart (`muse/jp-sourcing`, `muse/koc2`); VPW2 binaries (23,306 files) pushed via git+PAT.
- Companion handoff: `HANDOFF_MUSE_OWNER_SOURCE_INTEGRATION_PROGRESS.md` (root) — per-lane commits, Steam-gated items, shared decisions, what needs Mars's call.
- Canonization list started (481 entries: Hidden 25 + VPW2 + KoC2) in the coordinator workdir; Lane F's per-wrestler multi-source index is live on `muse/owner-multisource` (`5060d58c` — 25 wrestlers x 22 games, 141 appearances, models + movesets + parts). Lane G's 2K arena/ring creation-suite research + scaffold is live on `muse/owner-arena-suite` (`af11ffb2`); the 2K arena files themselves are Steam-gated on the 2K downloads.

**State**
- UE work across these lanes is STRUCTURALLY_VERIFIED only (no UE toolchain in the sandbox) — first real UE compile is still the shared next proof.
- KoC2 binaries (~2.7 GB) still need a home decision (git-lfs, a release, or the Oracle VM). KoC2 movesets are a gap (binary file 02010 record layout still open RE).
- Steam-gated: 2K25/2K26, newer Wrestling Empire, Fire Pro (downloads need Mars's Steam login; the full-pull program is driving them). Mars owns 2K26 on Xbox only, not Steam.

**Next**
1. PR `muse/owner-source-integration` (Lane D docs + this log entry + the companion handoff).
2. First real UE compile of the merged lanes.
3. Agree the shared crowd-state accumulator (Lane C P8 `crowdFavor` ↔ KoC2 crowd psychology) before either lane writes implementation.
4. Lane F multi-source index → canonization naming walks the list with Mars.
