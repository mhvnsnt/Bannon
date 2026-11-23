# Gap list item 5 — Bannon rebrands, APPROVED, free-only

Owner approval 2026-11-22: "yes those Bannon rebrands, gap list item five yes yes you can do those but I'm not paying for those."

## Approved mappings

| Source | → Bannon brand | Status |
|---|---|---|
| JCW Lunacy (T-MAX, community 2K26 mod pack) | **NETFED** — "GONE VIRAL", #2980f0, Warehouse, FourSided 18 ft | APPROVED 2026-11-22 |
| GM Construct (community 2K26 arena profile, variant of slot 670) | **PROVING GROUND** — "PROVE IT", #7f8c8d, Gym, FourSided 20 ft | APPROVED 2026-11-22 |
| Nuketown (Prince, paid $10/mo Patreon mod) | **SANDLOT** — "BACKYARD WARFARE", #b8862f, Backyard, FourSided 16 ft | APPROVED 2026-11-22, free-only |

Free-only honored: nothing paid for. Nuketown was NOT bought and NOT pulled — Sandlot is a Bannon-original backyard build, zero Call of Duty / Nuketown branding, files, or geometry. JCW Lunacy and GM Construct are community free packs; no geometry file for either is in hand (profile data only), so both specs are profile-data + 2K26 ring-kit builds.

Source trace (bannon-gm-jcw-nuketown-source.md): none of the five names came from the owner's books. GM Construct + JCW Lunacy are community 2K26 mod names; NetFed + Sandlot are Bannon's own brands; the arrows were Bannon's own parallel-mapping table (bannon-branded-rings-rebrand.md §4.2), not a WWE/book file.

## PR — mapping

**PR #392** — https://github.com/mhvnsnt/Bannon/pull/392
"Gap 5 rebrands approved (free-only): JCW Lunacy -> NETFED, GM Construct -> PROVING GROUND, Nuketown -> SANDLOT"
Branch `muse/gap5-rebrands` (from `muse/web-upgrade`) → base `muse/web-upgrade`. Two commits: `2b7fff67` + `f18c35e1` (CHECKPOINT PR number). Nothing pushed to main, no force.

- `docs/ARENA_MAP_WWE.md` — new section "Approved rebrands — gap list item 5 (APPROVED 2026-11-22, free-only)".
- `src/data/arena_reskin.ts` — `BANNON_ARENA_TARGETS` 6 → 9 (netfed / proving / sandlot, tagline/accent/ringSizeFt/source fields; existing six untouched; no behaviour change to createReskinPlan/applyReskinPlan).
- `CHECKPOINT.md` — one add-only entry, PR #392.
- PR pack (patches as first applied, PR body, README): `~/workspace/bannon-gap5/pr/`

Workspace file updated in place: `bannon-branded-rings-rebrand.md` §4.2 rows 222–224 and §7.5 — "Proposal — owner call" → "APPROVED 2026-11-22, free-only" with source notes.

## Arena specs (free-only builds)

All in `~/workspace/bannon-gap5/arenas/`, each `FBannonArenaSpec`-shaped, 128 props, valid JSON. Builder: `~/workspace/bannon-gap5/build_specs.py`.

- [netfed.json](sandbox://workspace/bannon-gap5/arenas/netfed.json) — NETFED, mat 5.363 m, posts ±2.649 m. Source: `JCW LUNACY` profile from local 37-profile copy — SMALL VENUE, NORMAL, menu 12, announcer DISABLED (kept — fits a streamed indie show), logo already NONE, show MAIN EVENT, 58 fields, part hashes verbatim, not decoded. No JCW geometry in hand (arenas-free-pack zip on disk is a failed Drive warning page). No JCW/Juggalo branding anywhere.
- [proving_ground.json](sandbox://workspace/bannon-gap5/arenas/proving_ground.json) — PROVING GROUND, mat 5.959 m, posts ±2.943 m (measured 2K26 ring). Source: `GM CONSTRUCT` profile — SMALL VENUE, NORMAL, menu 12, announcer MIKE ROME, variant of slot 670, logo CURRENT WWE LOGO → rewritten to NONE on export (the one WWE-logo value in this item). No geometry in hand.
- [sandlot.json](sandbox://workspace/bannon-gap5/arenas/sandlot.json) — SANDLOT, mat 4.767 m, posts ±2.354 m. No source profile, no files, nothing bought. Bannon-original backyard arena (fence, truck, tables, trash can, 2×4, crowbar, chairs) from the 2K26 ring kit + in-hand weapon GLBs (table 0005, crowbar 4128, kendo 4112, chair 4328) + street/backyard dressing. Fresh Bannon custom on SMALL VENUE / NORMAL template; no part hashes claimed.

Each spec: source-profile clone block, venue/stage/titantron/ramp/ring/ringside/lighting/crowd/signage, 128 props (2K26 ring-kit GLBs, ~38 barricade segments, owner-confirmed steps at (+3.044, 0, ±3.044) m yaw 45°/135°, 2 announce tables, chair banks, per-arena dressing, rest unassigned free slots), reskin plan, show profile, per-surface branding status. Scale ×1.0 true scale like 2K26 (ropes 0.46/0.91/1.37 m).

Show profiles: `~/workspace/bannon-gap5/shows/{netfed,proving_ground,sandlot}.showprofile` — `ShowProfileStart` header, 9 Create-A-Show sections. Weekly show names are GAP (no book weekly exists for any of the three) — flagged TBD, not invented.

Reskin plans: `~/workspace/bannon-gap5/RESKIN_PLANS.md` — LogoSwap mat/apron/tron/barricade/stage + NameSwap + TrimSwap per arena, profile logo field NONE.

## Images

54 generated this run, all PIL-verified at exact target px, no rate limit hit. 40 new surfaces (09–20 for all three brands, plus sandlot 05–08) + 14 re-makes of old wrong-size 01–08 files; old files moved (not deleted) to each brand's `superseded-wrong-aspect/`. All three brands now **20/20 at target size** (counting 4 mechanically-resized keepers in `resized/`). `bannon-branding/INDEX.md` updated: three brand rows/sections 20/20, global total 137/340 files on disk, 62 at target size in brand dirs (+26 keeper copies in `resized/`).

Measured canvases used: apron 1024×256, titantron 1024×512, mat centre 1024×1024, logo 512×512, wordmark 2048×512, turnbuckle pads 512×512, announce table 1024×256, floor 1024×1024, barricade 1024×768, arena banner 1024×512, posters 1024×1536.

## Still missing / not done

- **JCW and GM geometry:** no `.cak`/`.mcd` geometry file for either pack in hand — both specs are profile-data + ring-kit builds. The 9 failed Drive downloads (incl. Arenas Free Pack) still need the browser confirm-flow re-download; a generic subagent cannot do that.
- **Props/meshes not extracted:** all dressing props citing `Props/<id>` (stairs 0032, announce tables 0006/0007, cameras, ladders, etc.) are placement specs only — extraction is VM-only (`mcd2glb` + `measure_glb.py` + `.dds`→WebP + `.hkt`→Rapier rebuild). In-hand weapon GLBs also still need `.dds`→WebP and collider rebuilds before shipping.
- **Capacities are design placeholders** (NetFed 2,500 / Proving 800 / Sandlot 600) — no book capacity exists for any of the three.
- **`.showprofile` 19-field order/schema** must be verified against the repo parser (`BANNON_CREATE_SHOW_2K26`) before export; GM/announcer and roster/GM fields are TBD (owner).
- **Not wired or proven:** specs have no branch/PR of their own, no CHECKPOINT, no `RUN SHOW`/`SIM SHOW`, no before/after screenshots, no grep-check on a built arena — that needs the specs wired into the creator + hosted build.
- **Provenance labels only:** "JCW"/"WWE"/"Nuketown" strings still appear in the spec JSONs solely as source traceability (profile filenames, pack names, `assets/reference/wwe2k26/` ring-kit paths) and in "NOT used / stripped" notes — no shipped surface carries that branding.
- Gap-list items §7.1–7.4, 7.6–7.10 still await owner calls.
