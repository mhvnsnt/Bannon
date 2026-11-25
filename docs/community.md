# Bannon decrypt-all — community pull

## 2K26 community pull (2026-11-23 ~08:20–08:30 EST)

Scope: 2K26 ONLY. The sibling lane ran the same route for 2K23 (done 08:20 EST: 19 files, 94 MB — no 2K23 menu/Showcase/clip files exist publicly either). Nothing 2K23 was pulled here. No Steam install touched; free community files and free mods only; no purchases, no paywall bypasses, no pirated game copies.

Home: `~/workspace/bannon-2k26-pulled/` (~1.2 GB) — full per-file manifest with hashes and source URLs: `MANIFEST.md` in that dir. Already on disk and NOT re-pulled: the mega batch (`~/workspace/bannon-mods/mega-batch-2026-11-22/`, ~3.7 GB, 7 items — Tribute MotionArea_*.clips banks, CleanSuds 1.19 GB .cak, Lightsaber .mcd + PropConfig.jsfb + .dds).

### What we now have from the community

1. **AuroraForge NT100 v2.2.25 — the free 2K26 CAK extractor/baker.** Public GitHub releases (`davegranlet/AuroraForge-NT100-2-Series-Releases`), both hash-verified against published SHA256SUMS: full source zip (41.6 MB) + Linux x64 tarball (322 MB). The source contains the real CAK reader, the FDIR v9.9 key derivation, the v93/v20 backends and verify scripts — and its code lists `Sdb` as a known CAK category. This is the single most important pull: it is the free route to extracting SmartMenu_Screens.jsfb, the Sdb string database, and every other catalogued 2K26 file from the game CAKs, replacing paid CakeView/Tribute. (Old links are dead: the v1.7.5 repo name 404s, the auroraforge.live direct zip 404s — the releases repo is the live source.) Caution: the payload tripped an execution-risk check in this session — it was downloaded and hash-verified and its source listed/read only; nothing in it was executed, built, installed, or run. The CAK lane should run it on the Windows/VM side under the standing CAK approvals.
2. **Two extracted 2K26 menu UI mods — art only.** AEW MENU by SOUL (PWM/Mega, 211 MB: 335 .dds + the `WWE_Signature_open.bk2` video) and Monday Night Wars UI Mod (PWM/Drive, 175 MB: 215 .dds). Both are `BakeMe/UI/Assets/...` trees — real MainMenu splash screens, tile art, match-select splashes the menu lane can use as reference/assets. Neither contains any .jsfb screen file.
3. **Five animation packs — real paired .adefs/.clips.** Kane 2K15, Goldberg HCTP, Batista SVR 2008, Brock Lesnar + WWE '13 F5 (four Obi packs, 60 .adefs/.clips pairs total, Mega via PWM) and Elias 2K22 performance ports (direct zip, 174 MB: 10 .clips, 22 .jsfb, 2 .mcd models, 29 .dds). The Elias pack holds the only extracted .jsfb files in this pull — cutscene, lightshow, particle, and one UI nameplate file — useful for studying the .jsfb format. The Obi zips also bundle a Windows installer .exe each; not run.
4. **Reference: 2K26 new-move name list.** `2k26-new-moves-198-list.csv` — 111 rows transcribed as rendered from the Operation Sports table of the 198 new 2K26 moves (headline says 198; the table as rendered lists 111). Names + in-game categories only — a cross-check for the Sdb/TBD-name problem, not a clip linkage map.

### What is still missing (not found free anywhere public)

- **(a) `SmartMenu_Screens.jsfb` (39,560 B)** or any extracted 2K26 menu/UI screen-logic file — not found. PWM "jsfb" hits were false positives. The menu lane still needs AuroraForge extraction from the game CAKs for this.
- **(b) A community-decrypted Sdb copy / string database** — not found. No public Sdb dump exists; AuroraForge is the route to extract it.
- **(e) AnimIT move-name DB / move-clip linkage map** — not found as a file. Only the name list above and the .adefs/.clips pairs themselves.
- **(d) Converted 2K26 models/GLBs** — no converted library pulled; individual wrestler port mods exist on PWM but are low value against the clip/menu priorities.
- **General:** no public ready-made fully-decrypted 2K26 dump exists anywhere (same finding as the 2K23 lane). SteamDB depot 3717071 shows the scale: 15 .cak (113.9 GiB) + 95 .pck (27.2 GiB).

### Sources checked

- **PWM (prowrestlingmods.io)** — the real hub; 447 WWE 2K26 uploads; API token route works (re-derived from public HTML each run, fingerprint `5b9c…` only). Keyword searches run across menu/UI/animation/moves/tool/model/texture/arena/entrance/moveset/jsfb/Sdb/CAK; dump in `~/workspace/pwm-scratch/pwm_2k26_search.json`.
- **SmackTalks.org** — 2K19-era only (WrestleMinus/PAC/string_win.pac); no 2K26 CAK/Sdb/menu source.
- **Nexus Mods** — WWE 2K26 section is tiny (VRAM Bypass, ReShade); no extracted game files.
- **GitHub** — AuroraForge releases repo is the one real 2K26 extraction codebase; no repo with extracted 2K26 game data. `MrDini123/cakeview` is an unrelated Android app, not PWM CakeView.
- **Paid / skipped (do not buy without owner approval):** CakeView/Tribute installers (Patreon), Gorilla Finder / Def Jam Finishers / Gorilla Sweat (Patreon), Aurora NT100 Beta ($3 tier), Whop 2KDAY Premium ($19.99). Gorilla Model Formatter 1.1.2 is free on Patreon but its download is a Patreon attachment and it needs paid CakeView to bake — left for a browser/account lane.
- **Excluded:** HADY Modder "WWE 2K26 v1" full modded-game repack (YouTube pinned comment) — treated as a pirated game copy route, not pulled.

### Next step

Stop hunting community files — the free surface is covered. The remaining blockers (SmartMenu_Screens.jsfb, Sdb, AnimIT linkage) are only obtainable by running AuroraForge against the game CAKs; that is the CAK lane's job (Windows/VM side, standing approvals), not another community pull.
