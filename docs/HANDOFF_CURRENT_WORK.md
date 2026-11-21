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

## Gates green + UE verified against real 5.8.2 headers + commercial-grade handoff (Claude, 2026-11-21)

**Read first:** `docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md` — postmortem with evidence (every agent, not just
Muse), the operating procedure, the Unreal/Lyra build order, the procedural→commercial port matrix, the KEEP
list (active ragdoll, struggle/botched lifts, the teeter) and the path to 2K26 / UVPW / Neckbreaker.

**What was done**
- Shipping gate (`build_web.cjs --check`) had been RED on main and every PR since ~2026-09-03: the dist had
  2,540 lines the src never got. `scripts/reconcile_src_dist.cjs` repaired it by three-way merge (base 58ed2fd,
  0 conflicts, 0 work lost, shipped game byte-unchanged). `build_web.cjs` now refuses to overwrite a
  hand-edited dist. (`67db387`)
- Integration gate (every PR to main) was RED three ways — fixed with adversarial tests: UE contract now
  "UE5 >= 5.3" (project is 5.8, engine fork is 5.8.2); exact merge-marker lines; locomotion authority:
  BannonReferee now moves through CharacterMovement (was gliding via SetActorLocation), dumpster no longer
  teleports a body into collision, camera director gets a reasoned AUTHORITY-OK exemption. (`b4148b1`)
- `scripts/verify_ue_includes.cjs` (new): all 1,894 `#include`s resolve against real UE 5.8.2. Three didn't —
  fixed: the ContextualAnimation grapple wrapper (called a manager that doesn't exist in 5.8.2), GodModeHUD,
  BannonMDickieParser. `verify_ue_api.sh`: 51 PASS / 0 FAIL. (`d45aac2`)

**State**
- Still UNCOMPILED: no machine here has UE. Everything above is HEADER-VERIFIED (real headers), not compiled.
- 69% of the 387 UE .cpp files are shells/stubs; 0 .uasset; Lyra wired ~0%. Phase 0 (a UE 5.8 build machine)
  is the blocker and needs the owner.

**Updating your open PRs (#144–#183) after this merges:** merge origin/main; if `BANNON_v150.src.html`
conflicts, `git checkout origin/main -- BANNON_v150.src.html`, then `node scripts/reconcile_src_dist.cjs --write`
and `node scripts/build_web.cjs --check`. Full procedure: handoff §3.7.

### Update (Claude, 2026-11-21, later) — CI is down for billing; nothing has deployed since Oct 14
- GitHub annotation on every failed job: "The job was not started because recent account payments have failed or
  your spending limit needs to be increased." No PR since ~Oct 23 was CI-verified; the Pages site is frozen at
  run #213 (2026-10-14); the APK/OTA build can't run; `dist/` (the OTA's files) has been empty since 2026-10-08.
- Owner decided 2026-11-21 to make the repo public (free GitHub-hosted runners; also makes the OTA/model raw URLs
  reachable). Agents can't flip it — the session proxy blocks repo-settings writes; the owner clicks it.
- Self-hosted runner kit for when it goes private again: `tools/ci/self-hosted-runner/` — one-command install
  (Oracle Always Free arm64 for gates/Pages; x86_64 needed for the APK — aapt2 is x86_64-only on Linux).
  Every workflow's `runs-on` now reads `vars.BANNON_RUNNER` (APK: `vars.BANNON_RUNNER_X64`); unset = GitHub-hosted.
- 19 book-manuscript files are tracked on main (CLAUDE.md said never commit them); owner OK'd them going public.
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
"I own like hundreds of games on Xbox and anytime I mention certain games you just have to go get them because I own so many games that are like on disc and on Xbox and there's no way to actually get them to you but you have to go use the games in the commercial files and the actual source anyway."
## Pre-made parts first (Mars, 2026-11-20)

Don't hand-build what already exists and works well. Before decoding/decrypting/reverse-engineering/building anything from scratch, go get the pre-made part from wherever it already exists and work FROM it.

Mars's machine metaphor: "you don't build a battery for a machine or a cog for a machine from scratch you order it online and you just replace the cog."

Spend the work on the innovative parts, not re-doing what's already well-built. Source categories: commercial games; open source; closed-source teardowns; fan translation / ROM hacking scene; modding community; fan-made tools and docs; decompilations (decomps) and recompilations (recomps); community knowledge (Xentax/ZenHAX, TCRF, wikis, FAQs, archive.org).
