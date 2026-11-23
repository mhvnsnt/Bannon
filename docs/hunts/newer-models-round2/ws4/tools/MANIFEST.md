# tools/ manifest — WS4 mask-removal + morph tools hunt

Downloaded 2026-11-22 by the round-2 WS4 lane. All files verified on disk
(size matches the source's stated size; SHA-256 computed locally after
download). Every item below is FREE — nothing here was bought, and no paid
tool was downloaded. Windows `.exe`/`.rar` items were verified as valid
archives/executables but NOT run (this VM is Linux; they are for a Windows
modding machine).

| File | Size | SHA-256 | Source |
|---|---|---|---|
| `gorilla-mod-manager-2k26-v2.0.18.zip` | 21,950,891 | `0d82d60ac244a10fcf7c1f98812adc8504ff056f3eac746b729dd1b9c608689b` | https://github.com/creeeper11111/gorilla-wwe-2k26-mod-manager/releases/download/v2.0.18/Gorilla.Mod.Manager.26.v2.0.18.zip |
| `WWE2K26-Backporter.exe` | 16,212,808 | `6e7da27b5df891fcab4f43b97826f3f3f80d7cb2689db8988777c9755d131b74` | https://github.com/detourneme/WWE2k26-Backporter/releases/download/latest/WWE2K_Backporter.exe |
| `WWE2K26-Backporter-source-main.zip` | 3,458,230 | `a655715c17566fd3385789f042836d313617cd8664ca2021e829d8c5e77d9769` | https://github.com/detourneme/WWE2k26-Backporter/archive/refs/heads/main.zip |
| `ARC-Multipurpose-IO-Tool-1.8.4.1.rar` | 4,966,932 | `be3142166586804b92ace93b152e42509a7b9a1f0ffd637cf34ae53094d3c41c` | https://github.com/dotGrx/ARC--Multipurpose-I-O-Tool/releases/download/1.8.4.1/ARC.Build.1.8.00.Ver.1.0.4.1.rar |
| `CakeTools-AlphaPreview-master.zip` | 165,763 | `a927c237d526e410b38796a3a171139ddadb41a3fa3a5f7721d3bcc42eabfe92` | https://github.com/San847/CakeTools-AlphaPreview/archive/refs/heads/master.zip |
| `wwe2k26-texture-builder-main.zip` | 13,658 | `4630d38745cea6aac0bb330723f787ec298cf68df0760d4bd9e3b45f34431401` | https://github.com/robzilla79/wwe2k26-texture-builder/archive/refs/heads/main.zip |
| `Render-Maker-wwe-dev-main.zip` | 3,828 | `c228d8cbc9cd454758c4ed3c3d831308c35d5aed92fd0cdccc5fb766a72c8453` | https://github.com/rinkv11-oss/Render-Maker.wwe.dev/archive/refs/heads/main.zip |
| `pwm-porting-script-2k25-to-2k26.txt` | 2,392 | `391cdd5557c7f0b7f9a202a9561c995d23b1e7362fc53d4ae0a018450f66ba9b` | https://pastebin.com/raw/eMTfjbVE (paste https://pastebin.com/eMTfjbVE — usage notes for the PWM Blender Tools porter, not the script itself) |

Total: 8 files, ~45 MB.

## What each file contains (verified by listing the archives)

- **gorilla-mod-manager-2k26-v2.0.18.zip** — `Gorilla Mod Manager 26.exe`
  (23,587,328 bytes) + `GorillaReader.dll` + runtimeconfig + README.txt.
- **WWE2K26-Backporter.exe** — PE32+ Windows x64 GUI executable.
- **WWE2K26-Backporter-source-main.zip** — full Python source: `app.py`
  (GUI), `converter.py`, `blender_headless_convert.py` (161 KB — the
  headless-Blender rebind/hair-graft pipeline), `blender_runner.py`,
  `mcd_fix.py`, `templates/` (generic 2K25 BaseModel + attire material
  templates + empty `.hpl` placeholder), 66 KB README in the app folder.
- **ARC-Multipurpose-IO-Tool-1.8.4.1.rar** — `ARC.exe` + `oo2core_6_win64.dll`
  (Oodle), `texconv.exe`, `IOEngine.dll`, DDS/DarkUI libs. RAR 4, listed clean
  with unrar 7.0.0.
- **CakeTools-AlphaPreview-master.zip** — README + four sample 2K20
  `bakedfile06–09.cak` files (41,527 bytes each). NOTE: this is a *preview*
  repo — it contains samples, not the full CakeTools source or binary.
- **wwe2k26-texture-builder-main.zip** — `wwe2k26_skin_builder_v5.html`
  (46 KB, single-file static web app) + README.
- **Render-Maker-wwe-dev-main.zip** — `RenderMaker6.html` (13.6 KB,
  single-file static web app).
- **pwm-porting-script-2k25-to-2k26.txt** — plain-text usage notes for the
  community 2K25→2K26 Blender porter (Port All / Simple Port). The porter
  script itself is not in the paste; the notes describe how to run it inside
  the PWM Blender Tools (MDL Tools → Porting Tools).

## NOT downloaded (and why)

- **Aurora Forge v1.7.5a / Aurora CAK Foundry** (free, the flagship 2K26
  tool): its only download link is the GitHub repo
  `davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool`, which returns **404**
  via API, git, and web fetch as of 2026-11-22 — the repo is gone or private.
  The Patreon post links only to that dead GitHub URL; there is no Patreon
  attachment. A prior lane recorded that Aurora CAK Foundry source is already
  on the Oracle VM — that copy is the recovery path. See TOOLS.md §1.
- **CakeView 26 + CakeHook** (free public tier): download is a Patreon
  attachment on a $0 post — requires a (free) Patreon login, which this lane
  has no browser to complete. Lead recorded in TOOLS.md §2.
- **Gorilla Model Formatter 1.1.2** (free): same situation — Patreon
  attachment, needs a free Patreon login. Lead in TOOLS.md §5.
- **PWM Blender Tools / WWE2K_MDL addon ("Model Format")**: distributed via
  the PWM Discord, not downloadable without Discord access. Lead in
  TOOLS.md §3.
- **codesprince WWE 2K26 PC Trainer**: PAID (~$30 reported in shop comments),
  delivered by email after purchase. Documented, not bought, per the
  free-only rule. TOOLS.md §7.
- **TRIBUTE 26, X-Rey, X-Packer, Gorilla Studio, Gorilla Sweat, 2KDAY/Whop**:
  paid. Documented only. TOOLS.md §8.
