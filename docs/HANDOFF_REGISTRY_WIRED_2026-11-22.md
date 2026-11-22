# Handoff — hidden-props registry wired into the game (2026-11-22)

Owner decisions (2026-11-22, plain words): the registry file goes into the
game — all 819 hidden props get used, none of it stays hidden. Mars review:
the owner already said yes to the rings work; he does not need to review it
again. This PR carries out both.

## Where the registry goes — how 2K does it

2K's chain, from the files in hand:
1. **Source dir** — `Props/<id>_<name>/` in bakedfile01: `<id>_<name>.mcd`
   mesh + `.mtls` materials + `PropConfig.jsfb` per-prop config (252/819
   have one) + `Textures/*.dds` + `havok/*.hkt` collision (533/819).
2. **Library** — Create-An-Arena pick list. Only props shipped as placeable
   appear on the shelf; the other 800 are in the files but not on the shelf.
   That is why they were hidden.
3. **Placement** — 128 prop placement points per arena (PropsSets, 88
   decoded; a `.propsprofile` is the placed-prop list for one arena).
4. **Profile slots** — `.arenaprofile` (58 fields) `part_slots` /
   `part_hashes`: 309 distinct hashes, 103/222 slots empty — free
   attachment points.
5. **Bannon mirror** — `src/data/arena_parts_2k.ts` (the shelf) →
   `ArenaCustomizer.tsx` picker (today 6 kinds, cap 20 — raise to 128) →
   `Props[128]` in `FBannonArenaSpec` → GLB dir in BOTH deploy lists →
   loader brick skips missing GLBs, never 404s.

## Files in this PR

- `tools/hidden-assets/BANNON_HIDDEN_PROPS_REGISTRY.json` — the list itself,
  819 props, 399 KB. This is the file the owner said goes into the game.
- `tools/hidden-assets/BANNON_HIDDEN_PROPS_WIRED.json` — per-prop use:
  picker (arena / weapon / cage / backstage / crowd / library), use text,
  GLB status. Counts: arena 114, weapon 111, cage 32, backstage 116,
  crowd 19, library-only (unknown category) 427. GLB status: 12 converted
  in the workspace, 797 need conversion, 10 no-mesh collider-only.
- `tools/hidden-assets/BANNON_HIDDEN_PROPS_PICKER.html` — the picker brick
  (real loader, `node --check` clean): reads the registry, renders the
  pick list by category + search, places props into `Props[128]`, skips
  missing GLBs with a warning, never a 404.
- `tools/hidden-assets/BANNON_PROPS_SET.json` — the 128-point default
  PropsSet: points 0–19 pre-placed with the top hidden props at documented
  defaults (steps at the measured 2K26 default +304.4, 0, ±304.4 cm),
  points 20–127 empty for the creator to fill from the registry.
- `docs/HANDOFF_REGISTRY_WIRED_2026-11-22.md` — this file.
- `CHECKPOINT.md` — add-only entry.

## What is usable now vs what still needs conversion

Usable now (GLB in the workspace, needs VM git push to land in the repo):
12 weapon GLBs — 0005 table, 0046 safety cone, 4112 kendo stick,
4124 icepick/clown horn, 4125 clown shoe, 4128 crowbar/juggling pin,
4328 Royal Rumble chair, 4412 large door, 6333 guitar, 9299 casket,
9426 thumbtack, 9431 thumbtacks pouch. (7962 microphone GLB exists but
has no `Props/` dir in this registry — wire it from the weapons lane.)

Still to do: 797 props need `.mcd` → GLB (`tools/mcd2glb/mcd.py`, VM —
no `.mcd` exists in this workspace; sources are in bakedfile01 on the
Oracle VM). 427 unknown-category props get NO use assigned until their
GLB is seen — do not guess from the name (4124 / 4128 are documented
name traps). 10 no-mesh props are collider-only (4 HIAC collision parts,
4 reskin-only variants, 0170 table dup, 2974 Naomi jacket cloth).

Deploy: GLB dir `assets/props/2k26/` must be added to BOTH deploy lists
(`build_deploy_tree.py` WHOLE_DIRS + `bundle_apk_assets.cjs`) when the
first GLBs land, or they 404 on phone/APK. That step is VM git-push
work, not in this text-only PR.

## PR #391 rings — merge status (same owner instruction)

PR #391 (rings wiring, branch `muse/rings-wiring-2k` → `muse/web-upgrade`,
12 files, +1,930/−7, head `5dcbff8`) was open with **zero reviews** and
`mergeable: null`, `mergeable_state: unstable` at last live check
(2026-11-22). No Mars review exists on it. The owner has already approved
the work and said he does not need to review it again; the merge was
attempted under that instruction — see the registry-wired record for the
outcome. PR #389 is the near-duplicate on the older base `3e65f2a`; close
it once #391 lands. The 7 ring GLBs (~1.2 MB) are still NOT in #391 —
binaries need a VM git push — and the `BANNON_RING_NSIDED.html` append
to `BANNON_v150.html` + `phone_play` census are still VM jobs.
