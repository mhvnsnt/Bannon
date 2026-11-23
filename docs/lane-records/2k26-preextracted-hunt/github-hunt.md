# GitHub Hunt — Pre-extracted WWE 2K26 Files

**Date:** 2026-11-22 · **Front:** GitHub only (repos, releases, gists, code search)
**Hunter:** GitHub-front subagent · **Raw search/API dumps:** `raw/` (in this folder; `pwm_*` files there belong to another front — untouched)
**Downloads:** `downloads/github/` (25 files, 50 MB total) · **Manifest:** `HUNT-GITHUB-2026-11-22.sha256`

## Bottom line

**No extracted Tier 4 CAK content exists on GitHub.** No repo holds extracted
bf51/52/56/57/60/61/80/90/100 contents, no stock 2K26 `.mcd` character models,
no decrypted `.jsfb` tables, no `.tex` sets, no sound `.pck` sets, and no
complete or partial extracted 2K26 dump — across 32 repo searches, 9 code
searches, 24 repos tree/release-inspected via the API, and web cross-checks
(including gists: zero hits).

What GitHub *does* have, and what this hunt verified and pulled down:

1. **One genuine `.mcd` file** — a generic WWE 2K25 base model (6.31 MB) in the
   Backporter repo, header-verified (`MCD!` + `MDL!` v2.9). Not a 2K26 stock
   wrestler, but a real, valid `.mcd` + `.mtls` + `.hpl` reference set.
2. **Working 2K26 CAK extraction tooling** — AuroraForge NT100 (free 2-Series,
   incl. Linux x64 build + full source), PortIT + AnimIT (BakeIT.Core CAK
   reader + `.mcd` reader), VCModel (C++ `.mdl`/`.mcd` library with 2K26
   format support). These unblock *our own* extraction of bf100 + fg-02 CAKs
   once disk space exists — they do not substitute for the missing files.
3. **2K26 string-database crypto** — StringDB_Cryptor (SDB encrypt/decrypt,
   transitioned to the 2K26 format) + SDB-Editor.

## Coverage map — what this unblocks (blocked CAKs)

| Blocked CAK | Contents (per our Tier-4 plan) | GitHub helps? |
|---|---|---|
| bf51 (12.89 GB) | stock models — **CORRUPT in FitGirl as authored** | **No.** No extracted copy on GitHub; no tool repairs as-authored corruption. Needs DODI repack or another front's find. |
| bf52 (~2.1 GB) | stock models | **Indirect only.** Our own lane already extracted bf52 from fg-01 (per Bannon `SOURCING_2K25_2K26.md`). Nothing new on GitHub. |
| bf56 / bf57 (12 GB each) | stock models | **Tools only.** AuroraForge NT100 / PortIT can extract them from our own CAKs once the disk expansion lands. No pre-extracted copies on GitHub. |
| bf60 / bf61 (~13 GB each) | textures + models | **Tools only.** Same as above. |
| bf80 (9.75 GB) | high-res textures | **Tools only.** Same as above. |
| bf90 (5.45 GB) | catalogued already (219 entries) | N/A — TOC already read by our lane. |
| bf100 (22.26 GB) | stock models + updates | **Tools only.** AuroraForge is the one tool verified against *both* the release and v1.14 `bakedfile100.cak` (substantially different builds). Its Linux x64 build + source are now in hand (source downloaded + hash-verified; 307 MB Linux binary reported as link only). |

**The 43 stock `.mcds` (Foley 144, Cactus 245, Mankind 246, Dude Love 247,
Angle 105, Austin 101, RVD 116, Abyss 1347, New Jack 1349, Khali 419,
Muta 1117, Boogeyman 970, Lita 124, Rey Fenix 1453, Elias brothers, …):**
none found on GitHub in any form. Code search for `baseModel.mcd` returned
all 23 hits across GitHub: only our own Bannon repo, PortIT, and VCModel
mention the filename — and none of them hosts a stock character `.mcd`.

## What was downloaded + verified

All in `downloads/github/` (SHA-256 manifest: `HUNT-GITHUB-2026-11-22.sha256`).
Total 50 MB — no EDQUOT hit; disk was at 148 GB logical vs ~143 GB quota, so
everything over ~100 MB was link-only by design.

### 1. The `.mcd` find — `backporter/` (10 files, 7.1 MB)
Source: https://github.com/detourneme/WWE2k26-Backporter
- `templates/generic_2k25_basemodel/baseModel.mcd` — **6,614,636 bytes, exact
  byte-count match with the repo tree.** Header verified by parsing:
  `MCD!` magic at offset 0, `MDL!` at offset 12, **version byte 0x29 = MDL
  v2.9 = WWE 2K25** (per VCModel's `meshtags.h`), `BONE` chunk at offset
  25,112, payload size field 6,614,608 = file size − 28 header bytes. ✓
  A genuine, structurally valid 2K25-format generic base model — the only
  real `.mcd` on GitHub found by this hunt. (2K25, not 2K26, and generic,
  not a named wrestler.)
- `templates/generic_2k25_basemodel/baseModel.mtls` (11,432 B) — header
  `MTLs` + material names (`body`, `eye_caruncle`, …). ✓
- `templates/default_attire.hpl` (32,276 B) — header `HPL!LOD!…DATA…MESH…
  M_NU…`. ✓
- `templates/generic_2k25_attire_defaults/gear_default.mtl_chunk` (996 B),
  `hair_default.mtl_chunk` (2,032 B).
- `converter.py` (182,217 B), `mcd_fix.py` (5,770 B),
  `blender_headless_convert.py` (161,454 B), both READMEs.
  The README documents the 2K26→2K25 skeleton rebind problem, the `CTG!`
  chunk layout on newer BaseModels, and the `WWE2K_MDL` Blender addon
  dependency (that addon itself is **not** on GitHub — searched).

### 2. PortIT source — `portit/PortIT-main.tar.gz` (1,547,259 B)
Source: https://github.com/isMrSUL/PortIT (main, pushed 2026-11-19)
Tarball lists 234 entries (tree: 201 files + dirs ✓). Spot-checked inside:
`app/Engine/portit/source_2k.py`, `app/Core/CakeSource.cs`,
`app/EngineNet/Readers/Mcd.cs`, `app/Engine/cake/BakeIT.Core.dll`,
`app/Engine/k26/rock_fbx.py`, `docs/USER_GUIDE.md` all present.
**This is new to the project** — no PortIT copy exists anywhere in
`~/workspace` (checked to depth 5). Reads `bakedfile*.cak` directly
(BakeIT.Core), lists 2K26 wrestlers/attires as `.mcd` paths, ports to SvR 2011.

### 3. AnimIT source — `animit/AnimIT-main.tar.gz` (1,171,568 B)
Source: https://github.com/isMrSUL/AnimIT (main, pushed 2026-11-14)
138 entries (tree: 116 files + dirs ✓). Contains `app/Core/K26/CakeBridge.cs`,
`docs/PORTING_GUIDE.md`, `app/Porter/cake/BakeIT.Core.dll`. Animation
splicer/porter that reads 2K26 CAKs. **Already used by Bannon lanes**
(`bannon-decrypted/clips-animit/`, animit maps) — downloaded for completeness
and version pinning, not a new discovery.

### 4. AuroraForge NT100 2-Series — `auroraforge-nt100-2series/` (4 files, 41.6 MB)
Source: https://github.com/davegranlet/AuroraForge-NT100-2-Series-Releases
- `AuroraForge-NT100-All-Source-2.2.25.zip` — 41,599,195 bytes.
  **SHA-256 verified against the publisher's own SHA256SUMS file:**
  `66e380d7…bd9a4` ✓. Zip contains 2,122 entries / 89.6 MB uncompressed,
  including `all-source/cak-foundry/` (235 CAK/Foundry paths) — the full
  2K26 CAK extractor/baker source, tested by the author against all 15 CAKs
  from the release + v1.14 builds.
- `SHA256SUMS-2.2.25.txt`, `latest.yml` (hash-verified `83274d67…e59c` ✓),
  `README.md`.
- **Note:** Bannon lanes already hold AuroraForge NT100 **2.1.14** source zips
  (`bannon-2k26-clip-link/`); 2.2.25 (2026-11-20) is a version bump, not a new
  tool. The 307 MB Linux x64 build and 258 MB Windows setup were **not**
  downloaded (link-only, see below).

### 5. VCModel key files — `vcmodel/` (3 files, ~6 KB)
Source: https://github.com/PWMods/VCModel (branch `Experimental`)
- `meshtags.h` — the magic/version table: `MCD_MAGIC 0x2144434D`,
  `MDL_MAGIC`, `CTG_MAGIC`, `MDL_VERSION_2_15 = 0x2F` (2K26),
  `MDL_VERSION_2_9 = 0x29` (2K25), down to 2K20. Used to verify the
  Backporter `.mcd` above. `main.cpp`, `VCModel.sln` alongside.
  (Full tree is 99.92 MB — 97.6 MB of it two prebuilt `.lib` files — so only
  the key headers were pulled; see link-only section.)

### 6. StringDB_Cryptor — `stringdb_cryptor/` (6 files, ~66 KB)
Source: https://github.com/PWMods/StringDB_Cryptor
- `StringDB_Cryptor-1.01.exe` (47,616 B, verified PE32+ x86-64) — 2K26 SDB
  encryptor/decryptor release binary.
- Full source: `src/main.cpp`, `src/stringdatabase.cpp/.h`,
  `include/BinaryIO.cpp/.h`.

## Large finds — link only, NOT downloaded (disk)

| Item | Size | URL |
|---|---|---|
| AuroraForge NT100 2.2.25 Linux x64 | 307.36 MB | https://github.com/davegranlet/AuroraForge-NT100-2-Series-Releases/releases/download/v2.2.25/AuroraForge-NT100-2.2.25-Linux-x64.tar.gz |
| AuroraForge NT100 2.2.25 Windows setup | 258.34 MB | https://github.com/davegranlet/AuroraForge-NT100-2-Series-Releases/releases/download/v2.2.25/AuroraForge-NT100-Setup-2.2.25-x64.exe |
| AuroraForge NT100 3.0.55 Linux x64 (latest 3-Series) | 307.70 MB | https://github.com/davegranlet/AuroraForge-NT100-Releases/releases/download/v3.0.55/AuroraForge-NT100-3.0.55-Linux-x64.tar.gz |
| AuroraForge NT100 3.0.55 Windows setup | 258.60 MB | https://github.com/davegranlet/AuroraForge-NT100-Releases/releases/download/v3.0.55/AuroraForge-NT100-Setup-3.0.55-x64.exe |
| AuroraForge WWE2K26 Loaders setup 2.2.25 | 1.73 MB | https://github.com/davegranlet/AuroraForge-NT100-2-Series-Releases/releases/download/v2.2.25/AuroraForge-WWE2K26-Loaders-Setup-2.2.25.exe |
| PortIT 1.4.1 win-x64 | 45.40 MB | https://github.com/isMrSUL/PortIT/releases/download/v1.4.1/PortIT-1.4.1-win-x64.zip |
| AnimIT 2.1.0 win-x64 | 74.90 MB | https://github.com/isMrSUL/AnimIT/releases/download/v2.1.0/AnimIT-2.1.0-win-x64.zip |
| VCModel prebuilt libs (`VCModel.lib` + `VCModel-d.lib`) | 62.78 + 34.82 MB | in-repo `LIBRARY_BUILDS_OUT/` on branch `Experimental` |
| WWE2K26 Backporter exe (`latest`) | 15.46 MB | https://github.com/detourneme/WWE2k26-Backporter/releases/download/latest/WWE2K_Backporter.exe |

SHA-256 for the 2.2.25 assets is in the downloaded `SHA256SUMS-2.2.25.txt`
(e.g. Linux tarball `7069E11A…B291B45`).

## Every repo/release checked

### A. 2K26-relevant tooling (the real finds)

| Repo | What it is | 2K26-relevant? | Verdict |
|---|---|---|---|
| https://github.com/davegranlet/AuroraForge-NT100-2-Series-Releases | **Free** NT100 2-Series releases + updater feed + source archives. 20 releases; latest v2.2.25 (2026-11-20). Repo tree is README-only; all value is in release assets. | **Yes — CAK extractor/baker**, tested on all 15 CAKs, release + v1.14 builds incl. bf100 | **Downloaded source (verified). Linux/Win binaries link-only.** |
| https://github.com/davegranlet/AuroraForge-NT100-Releases | NT100 3-Series releases. 20 releases; latest v3.0.55 (2026-11-21). No source zip in this line. | **Yes** — same tool, newer line | Link-only (binaries ~566 MB/release). |
| https://github.com/davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool | Original AuroraForge repo; home of the v1.7.5 CAK Foundry + Forge releases linked from Patreon. | Was — **now 404** (deleted, renamed, or made private; user `davegranlet` still exists with only the two NT100 repos + profile repo) | **Gone.** v1.7.5 standalone CAK Foundry is unreachable via GitHub; NT100 repos supersede it. |
| https://github.com/isMrSUL/PortIT | Character porter (SvR 2011 target) that reads 2K26 `bakedfile*.cak` via BakeIT.Core + `.mcd` reader (C# + Python). 201 files / 3.84 MB. 14 releases; latest v1.4.1 (2026-11-19). | **Yes — CAK + `.mcd`** | **Source tarball downloaded (verified). New to the project.** Win binary link-only. |
| https://github.com/isMrSUL/AnimIT | Animation splicer/porter; reads 2K26 CAKs (CakeBridge.cs). 116 files / 2.40 MB. 1 release v2.1.0 (2026-11-06), 74.9 MB. | **Yes — CAK + animation** | Source tarball downloaded. Already used by Bannon lanes. |
| https://github.com/PWMods/VCModel | C++ library for `.mdl`/`.mcd` containers, legacy + modern; 2K26 MDL v2.9/2.15 in `meshtags.h`. 491 files / 99.92 MB (97.6 MB prebuilt `.lib`s). No releases. Branch: `Experimental`. | **Yes — `.mcd`/`.mdl` parsing** | Key headers downloaded. Libs link-only. |
| https://github.com/PWMods/StringDB_Cryptor | String-database encryptor/decryptor, **transitioned to 2K26 SDB format**. 11 files / 0.04 MB. Releases 1.0, 1.01 (2026-03-14). | **Yes — decrypted string DBs** | Exe + full source downloaded. |
| https://github.com/PWMods/SDB-Editor | WWE 2K String Editor (C#). 28 files / 1.37 MB. No releases. | Yes — string DBs (2K26 support not stated) | Not downloaded (source small; link in this table). |
| https://github.com/PWMods/NBA_Model_SCNE | NBA 2K26 model/scene tool (same Visual Concepts engine family). 212 files / 44.68 MB (36.6 MB is DirectXTex.lib). No releases. | Adjacent — NBA 2K26, not WWE | Not downloaded. |
| https://github.com/detourneme/WWE2k26-Backporter | 2K26→2K25 custom-character backporter (Blender headless rebind). 16 files / 7.57 MB. 1 release (`latest`, 15.46 MB exe). **Contains the only real `.mcd` on GitHub found: generic 2K25 `baseModel.mcd`.** | **Yes — real `.mcd` + `.mtls` + `.hpl` + converter code** | **Downloaded + header-verified (see above).** |

### B. 2K26 modding tools — no game files, noted for completeness

| Repo | What it is | Verdict |
|---|---|---|
| https://github.com/Carldvaz/AudienceLab | Crowd designer; README-only repo, release v1.1.0 (79.6 MB exe). | Tool; no game files. |
| https://github.com/Carldvaz/BoothLab | Commentary-table placer; README-only, releases ~14 MB. | Tool; no game files. |
| https://github.com/Carldvaz/AltBelts | Alternate belts; README-only, releases ~70.7 MB. | Tool; no game files. |
| https://github.com/Carldvaz/PropIDGuide | Prop-ID range guide (3 files: README + `prop-ids.json`). | Docs only. |
| https://github.com/MonsieurHidan/WWE-2K-Sender | Mod deploy tool; release v1.0.0 (28 MB zip). | Tool; no game files. |
| https://github.com/creeeper11111/gorilla-wwe-2k26-mod-manager | Mod manager; releases to v2.0.18 (43.4 MB). | Tool; no game files. |
| https://github.com/robzilla79/wwe2k26-texture-builder | Women's gear texture builder — single HTML page (0.04 MB). | Web toy; no game files. |
| https://github.com/justinyar3-gif/WWE-Pac-Editor- | Android `.pac` editor (9 files, 0.12 MB). `.pac` = pre-2K20 format. | Wrong era; no 2K26 files. |
| https://github.com/GronedWaffel/Snipers-WWE-2K26 | PS5 ELF mod menu (PPSA34299); release 0.2 MB. | PS5, not PC files. |
| https://github.com/ave52town/WWE-2K26-Trainer | Trainer (web cache shows README); **repo now returns empty via API — gone/private.** | Gone; trainer, not files. |

### C. Checked, not 2K26 game files

| Repo | What it actually is |
|---|---|
| https://github.com/Powderfufilter/WWE-2K26-Workbench | README only + release with 0 assets. Empty. |
| https://github.com/wwemods/wwemods.github.io | Mods-hub landing page — a **template with placeholder links** (`YOUR-GITHUB-USERNAME`); no real links or files. |
| https://github.com/claire20020128-hash/wwe2k26_wiki | 3,000 files / 50 MB — article/wiki generator (anime guides etc.). Name is misleading; no game files. |
| https://github.com/kamlesh694/Wwe2k26 | Fan website (67 files, images). |
| Trackers/planners (triaged by description, no dumps): `elkhoainor-byte/Universe-Tracker`, `wincemoblie4/wwe-tracker`, `costaskk/WWE-2K26-universe-planner`, `Whylo-Ctrl/wwe2k26-league`, `Kid-klever/WWE-2k26-Universe-Mode-Control-Center`, `rinkv11-oss/Render-Maker.wwe.dev`, `tru3man-commits/WWE2K26_AutoY`, `WilliM233/kayflux`, `Riando18/wwe2k26-caw-guide`, `ledgerwallet707/wwe-2k26-fps-boost`, `akashpatil7832-web/Wwe-2k26-`, `twitchtvkennysignguy9009/wwe2k26-book`, `dionisiusyose/personal-potfolio`, `Rivanoplaybox/Rivano-playbox-` | Universe trackers, league managers, planners, render/fps helpers, fan pages. None hosts game files. |
| Recomp projects (other games, bring-your-own-files): `PromethenDev/wwe2k14-recomp`, `itsbybanshee/wwe2k16-pc`, `itsbybanshee/wwe2k14-pc`, `Jarrodfeng/wwe2k14-recomp`, `iMrBurn/wwe2k15-pc`, `iMrBurn/wwe2k17-pc`, `mikeflare007/wwe2k14-recomp`, `shaneomac1337/WWE-AllStars-Recomp`, `nefariousjosiah/WWE-SVR2010-RECOMP`, `PromethenDev/wwe13-recomp`, `Keshire/WWE2K15-Tools` (2015) | Native PC recomps of 2K13–2K17 / All Stars / SvR 2010. Explicitly ship **no game files**. Not 2K26. |
| 2K25 trainer/cheat spam (43 hits for "wwe 2k25", e.g. `gamerasd2344/WWE-2K25-Trainer-Companion-Forge`, `m04692994-del/WWE-2K25-Trainer-Hub`, assorted "unlocker"/"cheat" repos) | SEO/landing-page repos; no game files, wrong game. |
| `x-packer` (157 hits), `cak editor` (52), `BakeIT` (114), `AnimIT` (183) repo searches | All noise: HashiCorp Packer, CakePHP, bakeries, anime apps. The WWE-relevant hits are the ones in section A. |

### D. Known tools checked and NOT on GitHub

| Tool | Status |
|---|---|
| **X-Packer** (Tekken57) | Paid tool for `.pac`/archives; distributed via forums/DM. No GitHub repo (repo search = HashiCorp noise; web search confirms forum distribution). Gated (paid) anyway. |
| **CakeView** (free CAK baker, per AuroraForge's Patreon post) | No WWE CakeView on GitHub (11 repo hits, all pie-chart/bakery apps). Distributed elsewhere. |
| **Tribute** (mod installer, Patreon-gated per Operation Sports) | 0 repo hits. Not on GitHub. |
| **WWE2K_MDL** Blender addon (referenced by Backporter README + VCModel `.vcxproj`) | No standalone repo; only mention is inside VCModel. Not on GitHub as its own project. |
| **WWE 2K Sound Editor / sound tools** | Repo searches "wwe sound editor", "wwe 2k sound" = 0. No `.pck` sound tools or sound sets on GitHub. |
| **Gists** | Web searches for gist + `wwe 2k26` / `bakedfile` / `cak extractor` returned **zero** gist results. |

## Searches run (for audit)

**Repo searches (GitHub API, authenticated, 32 queries):** `wwe 2k26` (21),
`bakedfile` (0), `wwe2k26` (8), `2k26 cak` (0), `cak extractor wwe` (0),
`x-packer` (157, noise), `wwe 2k mcd` (0), `WWE 2K26 dump` (0),
`2k26 extracted` (1, unrelated), `wwe 2k26 mods` (4), `2k26 decrypted` (0),
`PortIT` (62), `AnimIT` (183), `BakeIT` (114, noise), `AuroraForge` (8),
`VCModel` (6), `wwe 2k25` (43), `wwe2k` (66), `2k26 modding` (1),
`wwe sound editor` (0), `cak editor` (52, noise), `wwe 2k26 files` (1),
`2k26 roster` (2, NBA), `wwe2k26 files` (1), `wwe 2k26 data` (0),
`CakeView` (11, no WWE one), `Tribute wwe 2k` (0), `wwe 2k sound` (0),
`pac editor wwe` (1), `WWE 2K Data Editor` (0), `2k26 loader` (2, unrelated),
`WWE2K_MDL` (1, VCModel only).

**Code searches (9 queries):** `bakedfile` (1,184, generic-identifier noise),
`bakedfile100` (6 — **all our own `mhvnsnt/Bannon` docs**),
`WWE 2K26 CAK` (9,936 — PortIT + AnimIT only),
`.mcd WWE` (30,144 — PortIT only), `2k26 mcd` (12,672 — PortIT + VCModel),
`jsfb` (195,328 — bank/file-browser noise, **zero 2K `.jsfb`**),
`oo2core_9_win64` (1,236 — generic Oodle usage),
`baseModel.mcd` (23 — **all returned; only Bannon, PortIT, VCModel**),
`WWE2K_MDL` (1 — VCModel `.vcxproj`).
Per the standing note, file existence was verified via the contents/tree API,
never code search alone (all section-A repos were tree-inspected).

**Web cross-checks (4 queries):** `github WWE 2K26 extracted files bakedfile
mcd` (surfaced AuroraForge via Patreon), `site:github.com WWE 2K26 CAK
extractor mcd` (recomps + trainer), `X-Packer WWE 2K github CAK tool`
(X-Packer is paid/forum-distributed), `gist wwe 2k26 bakedfile cak extractor`
(no gists). Also noted en passant: SteamDB depot 3717071 = 15 CAKs / 113.90
GiB + 95 `.pck` / 27.16 GiB (scale confirmation, not a GitHub find).

## Honest gaps

1. **No pre-extracted Tier 4 content on GitHub, full stop.** The prize (43
   stock 2K26 `.mcds`, extracted bf51/52/56/57/60/61/80/90/100) is not here.
   GitHub's 100 MB file cap and DMCA exposure make it a poor host for game
   dumps; the community keeps extracted content on Drive/MEGA/Discord, not
   GitHub. The other fronts (modding sites, archive.org, general web) are
   the ones that can find actual files.
2. **bf51 has no GitHub path.** It is corrupt in the FitGirl repack as
   authored; no extracted copy and no repair tool exist on GitHub. DODI
   repack (or another front) remains the only route.
3. **Code search is capped at 30 returned items per query** and sorts by
   "best match" — a small repo with no stars could theoretically hide below
   the cutoff on the huge queries (`jsfb` 195k, `.mcd WWE` 30k). Mitigated
   by: the `baseModel.mcd` query returned *all* 23 hits (complete), repo
   searches cover names/descriptions/READMEs, and every plausible repo was
   tree-inspected. Residual risk is low but nonzero.
4. **Private/deleted repos are invisible.** The original AuroraForge repo
   (v1.7.5) and the WWE-2K26-Trainer repo both vanished during this window;
   other deleted repos may have held files. Nothing to do about that from
   the API.
5. **AuroraForge v3 line has no published source** (only the 2-Series ships
   source zips). If v3-only CAK features matter, the 307 MB Linux binary is
   the route (link in this report).
6. **The Backporter `.mcd` is 2K25-format and generic** — useful as a format
   reference and converter test input, not as a roster model. Do not present
   it as a 2K26 stock find.
7. **Already-in-hand overlaps:** AuroraForge 2.1.14 source + AnimIT were
   already in the workspace; this hunt's genuinely new pickups are the
   **PortIT source**, the **Backporter `.mcd` + converter code**,
   **VCModel's format table**, **StringDB_Cryptor**, and the **AuroraForge
   2.2.25 source bump**.
