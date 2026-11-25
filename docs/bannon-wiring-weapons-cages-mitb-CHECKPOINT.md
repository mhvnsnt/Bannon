# CHECKPOINT — weapons / cages / MITB / match types wiring (DRAFT)

Date: 2026-11-22. Repo: `mhvnsnt/Bannon` (private). Base: `muse/web-upgrade`.
Head cited at draft time: `eb352e4` (re-verify on the VM before landing).
Branch (proposed): `muse/weapons-cages-mitb-wiring` vs `muse/web-upgrade`.
Status: **DRAFT PREPARATION ONLY — nothing pushed, nothing appended,
nothing run in a browser, no GLB converted, no .cak extracted.**

## What this lane did (2026-11-22, this workspace)

- Re-verified all 13 distinct 2K26-format `.mcd` meshes on disk by
  `unzip -l` (sizes match the prior lane exactly — see wiring record §1).
- Re-verified the 3 cage `.cak` packs on disk (Rev 532,799,912 B,
  HIAC 75,634,723 B, TLC 148,970,023 B) and re-read the Rev Chamber
  profile (slot 183, ALICIA TAYLOR) and HIAC profile (slot 905,
  MIKE ROME) from the archives.
- Re-verified the built six/eight-sided GLBs by parsing: tris 864 /
  864 / 864 / 1,140 / 660 — match the wiring plan exactly. File sizes
  are larger than the plan cited (e.g. sixsided_aaa 98,900 B vs 77,384 B)
  and TEXCOORD_0 is now present — the GLBs were rebuilt with UVs since
  the plan; the plan's "no UVs" note is stale (good for rebranding).
- Could NOT re-read the TLC `.propsprofile` rows here: no `unrar` in
  this sandbox and 7z cannot extract this RAR5 (Unsupported Method).
  Prior lane's rows are cited, not re-verified — re-read on the VM.
- Could NOT verify `tools/mcd2glb/mcd.py` in the repo (`gh` not authed
  here; path not in this workspace) or the match-types JSON / brick /
  jsfb walker (repo/VM only). VM handoff says verify-first.
- Drafted, in `~/workspace/bannon-wiring-weapons-cages-mitb/`:
  `BANNON_WEAPONS_2K26.html`, `BANNON_CAGES.html`, `BANNON_MITB.html`,
  `BANNON_2K26_MATCHTYPES_WIRING.json`, `VM_HANDOFF.md`, this file.
  Full record: `~/workspace/bannon-wiring-weapons-cages-mitb.md`.

## Update — finishing lane, 2026-11-22 (owner go-ahead to finish it all)

- **DONE here:** 13/13 weapon GLBs re-verified (24,107,724 B / 470,729
  tris — INVENTORY.md total corrected, see the lane record §7);
  64 DDS → WebP in `bannon-weapons-glb/webp/` (manifest.json,
  deduped 24,524,658 B); per-GLB AABBs measured; PropConfig decoded
  `.json` found for 5 props, `.jsfb`-only for 5, none for 3;
  `BANNON_WEAPONS_2K26.html` flipped to `mesh-ready` × 13;
  new `BANNON_MATCH_ENGINES.html` (multi-man, entry-queue,
  object-win core, win-checks — `node --check` clean + headless
  smoke test passed). Full record:
  `~/workspace/bannon-wired-weapons-cages-mitb.md`.
- **Still VM-only:** W1 Tier 0 decode (incl. tiny MITB files),
  W3 CAK extraction (Rev → HIAC → TLC; VM needs `unrar`),
  W4 briefcase geometry, W5 append + `phone_play` census.
- **Still blocked, exact reason:** no `gh` auth / no clone / no
  `/data/2k` / no `.jsfb` in this workspace; no browser for DUST /
  Mega / Sketchfab pulls (parent to arrange).

## What is NOT done (VM / browser / owner-gated)

- [ ] W1 Tier 0 decode (MatchCreatorTables 73,280 B + UniverseData +
      MITB tiny files 112 B + 84 B) — VM-only.
- [ ] W2 .mcd → GLB conversion (13 meshes) — VM-only.
- [ ] W3 CAK extraction (Chamber → HIAC → TLC) — VM-only.
- [ ] W4 MITB landing (briefcase geometry bf01/02/03) — VM-only.
- [ ] W5 Merge PR #174 + append + phone_play census — VM-only.
- [ ] DUST pull (free Patreon attachment, logged-in browser) — parent.
- [ ] Mega batch (Mega client) — parent/VM.
- [ ] Owner calls: hex scale (§7.1 rings plan), LUCHA rebrand +
      roped-octagon brand, fence 240 vs 175.3 cm, octagon mat 106.7 vs
      91.4 cm, one vs two staircases, Chamber/HIAC brand assignment,
      MyGM 8 new type names (after decode — do not guess).

## Rules carried forward

- Extract first, build only what is genuinely NOT in the 2K26 files.
- Do not remodel any stock 2K26 weapon/cage. Do not model a briefcase.
- No invented rule values — `rulesPending2k26` stays until the decode.
- Do not commit raw `.cak`s. GLB + JSON only. Add-only landings.
- Do not bypass paywalls; do not buy anything unasked; do not copy
  Def Jam / AKI / Tekken / VPW2-decomp code or assets.
- A batch counts as done only when merged AND appended AND phone-verified.
