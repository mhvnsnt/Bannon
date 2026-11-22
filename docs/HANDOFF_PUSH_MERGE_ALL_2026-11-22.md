# Bannon — Push / merge-all handoff, 2026-11-22

Owner direction: push everything to the repo, get it in the handoff documents,
get it all merged clean to the deployable testable playable build, and keep
working on everything we've been working on.

- Repo: `mhvnsnt/Bannon` (private). Base branch for this work: `muse/web-upgrade`.
- Web-upgrade head at push time: `2ce41ce0` (PR #390 merged 2026-11-22 21:52 UTC).
  Main head is still `eb352e4` (PR #357) — **main is ~20+ merges behind
  web-upgrade. Nothing below is live on main or on the hosted build until
  web-upgrade syncs to main and the A3 append + phone census run.**
- This PR is text-only (docs + draft bricks). No GLBs, no binaries, no force,
  no push to main. Branch → PR → Mars review → merge, per standing rule.

## What this PR lands

| File in this PR | Source lane (workspace) |
|---|---|
| `docs/HIDDEN_ASSETS_2026-11-22.md` | `bannon-hidden-assets-unhidden.md` — master record |
| `docs/hidden-assets/HIDDEN_PROPS_CATALOGUE.md` | 819 props, full parse of `extract_props.txt` |
| `docs/hidden-assets/HIDDEN_SYSTEMS_CATALOGUE.md` | 172 rows: jsfb / UI / clips / modes / music / belts |
| `docs/hidden-assets/HIDDEN_ARENAS_CATALOGUE.md` | profiles, PropsSets, textures, `.cak` packs |
| `docs/STORY_MODE_PLAN_2026-11-22.md` | Story Mode = Showcase renamed, from the OTTR books |
| `docs/STORY_MODE_OBJECTIVES_COUNT.md` | Pick-a-character objectives; books ≥34 named matches vs 2K26 Showcase 21 |
| `docs/STORY_MODE_SHOWCASE_BASE.md` | All Showcase modes (2K22–2K26, 85 core matches) as the base, reskinned |
| `docs/MISSING_ARENAS_2026-11-22.md` | 13 missing arenas, Dynasty's Labyrinth first |
| `docs/DYNASTY_LABYRINTH_SPEC.md` | Labyrinth spec (7 layers, 4 named Masterpiece — 4-vs-7 gap) |
| `docs/FACECLUB_SHINOBI_ISLAND.md` | Face Club → Shinobi Island reskin (owner yes) |
| `docs/GM_JCW_NUKETOWN_SOURCE.md` | GM Construct / JCW / Nuketown source trace |
| `tools/hidden-assets/BANNON_HIDDEN_ASSETS.json` | Draft registry: 20 top picks + hidden profiles/systems |
| `tools/hidden-assets/BANNON_HIDDEN_ASSETS.html` | Draft brick (loader skeleton, skip-missing-never-404) |
| `tools/weapons-cages-mitb/BANNON_WEAPONS_2K26.html` | 13 weapon GLBs wired (workspace-verified) |
| `tools/weapons-cages-mitb/BANNON_CAGES.html` | Cage wiring draft |
| `tools/weapons-cages-mitb/BANNON_MITB.html` | MITB wiring draft |
| `tools/weapons-cages-mitb/BANNON_MATCH_ENGINES.html` | Shared match engines (multi-man, entry queue, object-win) |
| `docs/HANDOFF_PUSH_MERGE_ALL_2026-11-22.md` | This file |

## Hidden assets — headline (full detail in the catalogues)

- **819 real props** in bakedfile01 `Props/` (809 with `.mcd`, 422.96 MB;
  533 with Havok `.hkt`, 2,221 `.dds`). By category: entrance/costume 242,
  backstage dressing 151, weapon 149, arena furniture 88, vehicle 59,
  food/drink/misc 38, cage/structure 32, crowd/signage 19, ring piece 14,
  unknown 27. Hidden-flag is provisional: 800/819 not in any creator list in
  hand, 19 creator-known; confirm against the 88 PropsSets decoded to prop ids.
- Top finds: `6058_Arena_Seats` 45.59 MB (whole seating bowl, never placed),
  `6312_Elimination_Chamber2017` 12.38 MB, `2067_Hell_in_the_Cell_Rust` 9.23 MB,
  `2754_Goldberg_Backstage` 7.70 MB (whole backstage room), `9361_Truck_316`
  24.21 MB, `2080_Wargames_Cage` 3.08 MB (Tower-roof finale — do not build
  from scratch), `2511_Elimination_Chamber`, `2064_Real_size_Steel_Cage`,
  `9437_Time_Bomb`, `9350_Arcade_Machine`, `9271_Light_Rig`, `9108_Pyro_Cannon`.
- **5 hidden arena profiles** beyond the 37 in the picker: HIAC 2009 slot 905,
  TLC 2009 slot 888, WM20 (slot unknown until `unrar`), Colosseum (most
  buildable — true ZIP + README, sand floor, travertine stands, torches,
  emperor's box), WM30 (no `.arenaprofile` at all). 103/222 part slots empty
  across the 37 profiles — free attachment points for hidden props.
- **Systems:** 28 systems, 16 at score 0, 12 at score 1, 0 at score 2.
  Biggest unlocks: Tier 0 bf02 decodes (~1.1 MB, +5 systems), the A0–A3
  append (merged ≠ live is the biggest blocker), GhostWriter (22 files),
  Sdb (5,596 TBD names + 887 unnamed move records; PR #385 "247 slots
  unmasked" is a name-join, NOT "Sdb decoded").
- **Clips:** 4,779/4,829 undecoded (932 verified moves); 99 landed, 1 live
  (chop 4662). **UI:** 8,073 paths, 83 screens, 1/83 parsed. **Belts:**
  99 belts, 2.3 GB unextracted. **Videos:** 219 `.bk2` (5.45 GB).
  **`.cak` packs:** 8 arena `.cak`s unextracted (~3.36 GB); 7 unknown CAKs
  (95.94 GB) + 15th Steam CAK (~12 GB).
- Wiring route (draft, not yet run): extract `.cak` (Aurora, VM; `unrar`
  first for RARv5) → `.mcd`→GLB (`tools/mcd2glb/mcd.py`) → measure +
  decimate → `.dds`→WebP (1024 phone / 2048 desktop) → `.hkt`→Rapier
  collider (never ship Havok) → register in `BANNON_HIDDEN_ASSETS.json` →
  picker entry in `arena_parts_2k.ts` / `ArenaCustomizer.tsx` (raise cap
  20 → 128 prop points, 2K26 parity) → add GLB dir to **BOTH** deploy lists
  or it 404s on phone/APK → branch → PR, CHECKPOINT first → `phone_play`
  census. Never extract a `.cak` into `/tmp` (512 MB tmpfs filled twice).
  Never show a grey/untextured render as finished.

## Already open / merged (do not re-open)

- **PR #391 rings wiring — OPEN** (`muse/rings-wiring-2k` → `muse/web-upgrade`,
  6 commits, 12 files). Creator picker, N-sided brick, UE `BuildRing`,
  deploy lists, hex scale ×1.0. Needs Mars review. 7 ring GLBs still need a
  VM git push (binaries, text-only push cannot carry them).
- **Batch A2 DONE** — #369, #352, #356, #358, #371, #372, #374, #375, #376,
  #385 merged into `muse/web-upgrade`. None in main, appended, or phone-proven.
- **PR #390 Cody Callahan wiring — MERGED** 2026-11-22 21:52 UTC (head `2ce41ce0`).
- Merge queue next: #387 (desk seat fix — #371 merged broken) → #389 (rings
  wiring, GLBs pending VM push) → #388 → #198 → seam #148 → #130 → #147.

## Owner decisions applied in this run (2026-11-22, in MEMORY.md)

- Story Mode: Showcase renamed, built from the OTTR books, every match that
  actually happens in the books, Book 1 + preface TXTs through the last book.
  Rewrite better than the books like a real writer (books were Gemini, not
  the smartest version); do not change the story much; fix dialogue/settings
  that sound too AI-made; flag and ask as we go. Pick-a-character objectives:
  winner path = book path, loser path = alternate path to a win, RTR
  cutscenes like WWE. Base = all Showcase modes pulled exactly (2K22–2K26,
  85 core matches), then people / RTRs / movies / menu images replaced.
- Weekly show names + 6 canon companies: in the books — search, do not ask.
- Cage matches do NOT belong to a brand's arena (any brand, any arena, random
  or PPVs; UFC-type show always in the octagon; Pride-style fights like Pride).
- Level 99 Arena: its own show/arena, choosable, in the Island and the story.
- Missing arenas Q7: start with Dynasty's Labyrinth, make ALL missing arenas.
- Face Club → Shinobi Island: YES. Reskin to Level 99 / Saturday Night
  Level 99, books for the look, scaled like 2K26, full physics, usable like
  2K26 arenas/rings. Whole stadium must be fully textured — no grey anywhere.
- Gap list item 5 APPROVED: JCW Lunacy → NETFED, GM Construct → PROVING
  GROUND, Nuketown → SANDLOT — free-only, NOT paying (Nuketown $10/mo Patreon).
  Sources: GM Construct + JCW Lunacy are community 2K26 mod packs (not WWE,
  not books); Nuketown is a paid community mod arena; NetFed + Sandlot are
  Bannon's own brands; the arrows were Bannon's own parallel-mapping table
  (`bannon-branded-rings-rebrand.md` §4.2), not a WWE/book file.
- Q2 ring types: correct to BANNON six-sided / OCTAGON eight-sided; LUCHA
  six-sided owner-confirmed; BUC keeps a square ring. Six-sided total:
  LUCHA, BANNON, SHINOBI.
- Hex scale: ×1.0 true scale, shrink gameplay rect to hex bbox (5.486 × 4.752 m).
- Repo CI: whatever gets us going — public or private, whatever keeps
  CI/runners running.
- Turnbuckles: fixed — 3 pads + 3 covers per post at rope heights, verified
  by eye on fresh textured renders; live `BANNON_RING_2K.html` was already
  correct, the bug was in the render harness / built-ring builders.

## Still VM-only — exact commands for the VM run

All of these need a git-authed machine / the VM. Do not claim them as done.

```bash
# 1. On a muse/web-upgrade checkout (NOT main):
git checkout muse/web-upgrade && git pull
# 2. Batch A1 Tier 0 bf02 decodes (8 files, ~1.1 MB) — branch muse/tier0-bf02-decodes
#    run sheet in bannon-batch-A1-prep.md / bannon-wired-append-a1.md
# 3. A3 append — branch muse/append-2k26-bricks, CHECKPOINT first, 3 scripts in order,
#    then grep-count verification + harness gates, PR vs web-upgrade
# 4. Fresh phone_play census:
node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html
#    baseline: 617,185 tris / 77 skinned / 75 shader programs — report.json must show the new census
# 5. GLB/binary pushes (text-only push cannot carry these):
#    - 7 ring GLBs (PR #389) — commands in PR #389 body + bannon-finish-here.md §6.2
#    - 13 weapon GLBs + 64 WebPs (deduped 24.5 MB) — bannon-wired-weapons-cages-mitb.md W2
#    - Face Club textured GLBs: cp bannon-rings-6-8/glb/faceclub_arena.textured.glb
#      over faceclub_arena.glb (parallel lane overwrote the untextured file 21:43)
#    - TNA PR #382 pieces: ~/workspace/bannon-tna-impact-ps2/staging/ push-batches.sh (18 batched commits)
# 6. .cak extraction: Aurora CAK Foundry (Windows/VM), order Rev → HIAC → TLC → WM42/20/30 → Colosseum;
#    unrar first (RARv5 packs unreadable by 7z 23.01); ERAS resume ~1.06 GB with curl -C - first.
#    OG Chamber zip is dead HTML — do not re-attempt.
# 7. Stages texturing embed: resume PNG download (66 left, retry fleet_roof1_n.png),
#    embed per texmap into the 7 grey 2K19 GLBs + Face Club / rings, re-render 1280x720, verify none grey.
#    Owner go-ahead given 2026-11-22 16:52 ET.
# 8. Sync web-upgrade → main (after append + census pass), so the hosted build gets it.
```

## What is NOT in this PR / still open

- Deployable testable playable build: **not yet updated** — append + census +
  web-upgrade→main sync are VM-only (above). The hosted build
  `http://132.145.194.139/bannon/BANNON_v150.html` still runs the old engine.
- Story Mode chapters: plan only; first build step is the TXT grep/inventory
  from a checkout/Drive copy (no OTTR `.txt` on disk here; repo private 404
  unauthenticated). Books ≥34 named matches; true total unknown until the grep.
- Shinobi reskin GLBs/renders: spec only; reskin lane was blocked on a fresh
  execution-risk go-ahead (owner gave it 2026-11-22 ~17:02 ET — run it).
- Branding: 8/71 re-makes done; 63 re-makes + 243 new images to go, batches of 4.
- Owner questions still open: Life in Limbo / Tag Match of Isolation rules;
  Zero Point death (real/worked/kayfabe); 4-vs-7 gatekeepers; Tower vs Tower
  of Babel; War Games team split/entry/win + 50 live-vs-sim; Book 7 existence;
  Story Mode loser-path rejoin canon vs alternate-timeline branch.
