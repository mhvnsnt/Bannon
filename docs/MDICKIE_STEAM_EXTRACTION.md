# MDickie Steam Extraction — Wrestling Empire (1620340)

**Date:** 2026-11-19 · **Lane:** B · **Branch:** `muse/owner-mdickie`

WE-specific extraction checklist. This is a **fold-in addendum** to the Steam
runbook (`docs/STEAM-DOWNLOAD-RUNBOOK.md` on branch `wwe2k-wireup`, staged at
`~/workspace/wrestling-full-pull/steam-runbook/`) — it does not edit the
runbook. The runbook's §4.1 (Wrestling Empire, Unity/AssetRipper headless)
is the procedure; this doc is the WE shopping list and the verification gates.

**Gate:** the download needs the Oracle VM + Mars's Steam login
(DepotDownloader, app 1620340). The Oracle VM exists now (`bannon-oracle-vm`,
132.145.194.139, created 2026-11-19) — infra is no longer the blocker; the
download itself is. The WE demo is a separate app (1646420) — do not pull
that instead. Do not run Steam downloads on the sandbox VM (steamcmd
segfaults; DepotDownloader cannot complete the Steam handshake through the
sandbox proxy — see `AGENTS.md`).

---

## 1. What to pull

| Target | Where it lives in the install | Why |
|---|---|---|
| Base-body meshes (9 + REFEREE) | `Wrestling Empire_Data/` — `SkinnedMeshRenderer` meshes, per `docs/MDICKIE_BASES.md` | The UE attire-base layer (`UBannonMDickieBaseLibrary`) loads these; until they land, every base falls back to its fallback GLB or the procedural body |
| Costume texture atlas | `Wrestling Empire_Data/` — texture assets | Costume regions (34 body regions in the decompile's `Costume.cs`) |
| Roster / save data | `Wrestling Empire_Data/` + save dir | Roster, stats, relationships, contracts — the world data behind `BannonPromotionManager` |
| Animation clips | `Wrestling Empire_Data/` — animation assets | Move / taunt / entrance clips; cross-check against the move library |
| Audio | `Wrestling Empire_Data/` — audio assets | Entrance themes, crowd, SFX |

## 2. Procedure (runbook §4.1)

1. DepotDownloader on the Oracle VM: `-app 1620340` with Mars's Steam login.
   Expected size ~200 MB (Unity pair first — WE before Fire Pro).
2. AssetRipper headless over `Wrestling Empire_Data/`; class targets:
   `SkinnedMeshRenderer` (meshes), `Texture2D` (atlas), `AnimationClip`
   (clips), `AudioClip` (audio).
3. Decompile refresh via ilspycmd (same as the Oct 2026 pull that produced
   the 43 files in `mhvnsnt/game-reverse-engineering`
   `teardown/wrestling-empire/decompiled/Assembly-CSharp/`). The two biggest
   files were not in that pull — `DFOGOCNBECG.cs` (2.6 MB) and
   `NEGAFEHECNL.cs` (1.17 MB), likely the match engine — pull them this time.
4. Export the meshes to GLB, one per base, into
   `assets/models/mdickie_bases/` (see §4 for the naming + catalog).

## 3. BepInEx / WECCL / saves

- Steam Workshop mods (app 1620340), BepInEx plugins, WECCL — per the
  official Modding Guide (User), FETCH-VERIFIED 2026-11-19 (3 pp, PDF 1.4).
- Save location: `%USERPROFILE%\AppData\LocalLow\MDickie\Wrestling
  Empire\Save.bytes`; from v1.7 a modded save splits to `ModdedSave.bytes`.
- Custom content (costumes / themes / characters) via the Creator Guide
  "Content Mods". The Creator Guide PDF was NOT fetched this run (GitHub
  rate limit) — fetch it with the re-pull.

## 4. Where outputs land in Bannon

| Output | Lands at |
|---|---|
| Base GLBs (10) | `assets/models/mdickie_bases/<BASE>.glb` — catalogued in `assets/models/mdickie_bases/MDICKIE_BASES.json` |
| UE skeletal meshes | `/Game/MDICKIE/Bases/SKM_<Base>` (importer confirms the real names) |
| Costume atlas | `assets/models/mdickie_bases/` (alongside the GLBs) |
| Roster/save data | `assets/data/mdickie/` (new dir; do not mix with the web build's data) |
| Decompile refresh | `mhvnsnt/game-reverse-engineering` (same path as the Oct 2026 pull), not in Bannon |

**Binary rule:** GLBs and other binaries do not go through the text-only
`push-files` flow — flag them to the coordinator instead of pushing them
yourself.

## 5. Verification gates (before the meshes are called "in")

1. All 10 base GLBs present and valid (open in a GLB viewer; check the
   skeleton is skinned, not static).
2. Each GLB matches its catalog entry (key, archetype, expected UE path).
3. `UBannonMDickieBaseLibrary::IsBaseMeshAvailable` returns true for each
   base after import (checked in-editor, not in the sandbox).
4. The fallback chain still works: remove one mesh, confirm the fallback
   GLB / procedural body is used, no crash.
5. MONSTER has no fallback file — it is the one base that must have its
   Steam mesh before it is presentable.
6. No real-wrestler names anywhere in the imported data — parody/archetype
   mapping per `docs/MDICKIE_ATTIRE_MAP.md`; anything unmapped stays
   unmapped until Mars decides.
