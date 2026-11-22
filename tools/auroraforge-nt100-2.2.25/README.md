# AuroraForge NT100 2-Series — Full Source v2.2.25

Free, 2K26-native CAK extractor / baker / validator. The tool the unpack lanes
use to extract `bakedfile*.cak` (bf100, fg-02's bf56/57/90, and the DODI
recovery CAKs) once disk fits. Tested by the author against all 15 CAKs from
the release + v1.14 builds, including both `bakedfile100.cak` builds.

- **Version:** 2.2.25 (released 2026-11-20). Bumps the 2.1.14 source lanes
  already hold.
- **Source:** https://github.com/davegranlet/AuroraForge-NT100-2-Series-Releases
- **License:** GPL-3.0-or-later (see `LICENSE` inside the archive).
- **Upstream site:** https://auroraforge.live · Discord: https://discord.gg/pBuHF4mugQ

## What's in this folder

| File | What it is |
|---|---|
| `AuroraForge-NT100-All-Source-2.2.25.zip.part00` … `.part03` | The full source archive, split into 4 × ~10 MB pieces (GitHub blob-size practice). Reassemble with `cat AuroraForge-NT100-All-Source-2.2.25.zip.part* > AuroraForge-NT100-All-Source-2.2.25.zip`, then verify against the `.sha256` sidecar. |
| `AuroraForge-NT100-All-Source-2.2.25.zip.sha256` | SHA-256 of the reassembled archive. |
| `SHA256SUMS-2.2.25.txt` | The publisher's own checksum file for the v2.2.25 release assets. |
| `latest.yml` | Upstream updater feed for v2.2.25. |
| `UPSTREAM-README.md` | The release repo's README (verbatim). |

**Verified hash (reassembled archive):**
`66e380d756c0790b3097372eb95c2d85c3739df3481da121f5daf317121bd9a4`
(41,599,195 bytes; matches the publisher's `SHA256SUMS-2.2.25.txt` entry.)

The archive holds 2,122 entries / 89.6 MB uncompressed, including
`all-source/cak-foundry/` (the standalone CAK Foundry v1.7.9),
`all-source/umbrella-app/` (the Electron workbench), `all-source/animation/`,
`all-source/loaders/`, `all-source/tools/`, `all-source/research/`.

## What actually runs on Linux (verified 2026-11-22, this project)

The full desktop app is an Electron build aimed at Windows (see below), but
the **CAK Foundry headless engine is pure Node.js with zero production
dependencies** — and it was run end-to-end on this project's Linux VM from
this exact source:

1. `node scripts/bake-v93-cli.js --source <folder> --output <file.cak> --game 2k26 --store-raw`
   baked a WWE 2K26 FDIR v9.9 CAK from a test folder — result
   `"verified": true, "payloadVerified": true`, profile
   `WWE 2K26 protected FDIR v9 + T_DB v6`.
2. The baked CAK was reopened with `electron/cak-reader.js` (`openArchive`):
   all entries listed, sizes correct, `extractable: true`.

So the extraction/baking core a Linux unpack lane needs works with plain
`node` (v22+; tested on Node v24.22.1) — no Electron, no .NET, no Windows.
The CAK reader (`cak-reader.js`), the v9.9 repackager
(`archive-repackager.js`), and the v9.9 key derivation (`cak-v99-key.js`) only
require Node builtins. Oodle-compressed payloads still need the game's
`oo2core_9_win64.dll` (or the Windows helper) — see the Foundry README inside
the archive for the exact boundaries (2K26 local-payload extraction + protected
baking supported; September 2026 external payload records in `bakedfile03` /
`bakedfile100` need an exact-size companion extraction).

To use just the engine: unzip the archive, `cd all-source/cak-foundry`, and
run the `scripts/` CLIs with `node` (`bake-v93-cli.js`, `verify-cak-extraction.js`,
`verify-raw-hash-roundtrip.js`, `verify-cak-v93.js`).

## Building the full app (NOT done on this VM — Windows)

The complete NT100 workbench (Electron app + loaders installer) is built on
Windows per `all-source/BUILDING-FROM-SOURCE.md` (inside the archive):
Node.js 22+ (24.x used by the releases), Python 3, LLVM-MinGW for the loader
DLL, ~10 GB free. Outline: `cd umbrella-app && npm install`, build the
loaders DLL (`loaders/Secure-DataCtrlLink-WWE2K26/build.ps1`),
`npm run dist:loaders`, then the app build (`npm ci`,
`node scripts/build-cak-helper.js`, `node scripts/build-pac19-helper.js`,
`node scripts/build-current-workbench.js`). The .NET SDK is required for the
`AuroraCakHelper` / `AuroraPac19Helper` C# projects.

This was **not** built on the project VM: the build needs ~10 GB free and a
Windows-first toolchain (NSIS, LLVM-MinGW), and the VM's workspace is over
its disk quota. The Linux-verified headless engine above is what the unpack
lanes need; use the prebuilt binaries below for the desktop app.

## Prebuilt binaries (link-only — too large to land)

| Asset | Size | SHA-256 (from `SHA256SUMS-2.2.25.txt`) |
|---|---|---|
| Linux x64 tarball | 307.36 MB | `7069E11A070F3932FA5CF366362C039FD0AC184E832B5C0795291892EB291B45` |
| Windows setup | 258.34 MB | `54D05D5E8BAAA997E2CC30B598FF17B3906222FA11484B511FF57E2B9BD6E5CB` |
| WWE2K26 Loaders setup | 1.73 MB | `4D36CA4AF4D265471C5A7EFB8AC9A2E797ED8D35F6171B0F1CD6FB1494D9B28E` |

- https://github.com/davegranlet/AuroraForge-NT100-2-Series-Releases/releases/download/v2.2.25/AuroraForge-NT100-2.2.25-Linux-x64.tar.gz
- https://github.com/davegranlet/AuroraForge-NT100-2-Series-Releases/releases/download/v2.2.25/AuroraForge-NT100-Setup-2.2.25-x64.exe
- https://github.com/davegranlet/AuroraForge-NT100-2-Series-Releases/releases/download/v2.2.25/AuroraForge-WWE2K26-Loaders-Setup-2.2.25.exe

The newer 3-Series line (v3.0.55, 2026-11-21) ships binaries only, no source:
https://github.com/davegranlet/AuroraForge-NT100-Releases

## Notes

- The original AuroraForge repo (`AuroraForge_WWE_PC-Game_Modding_Tool`,
  home of the v1.7.5 CAK Foundry) is gone (404 as of 2026-11-22). The NT100
  repos supersede it; nothing tooling-wise is missing.
- The project already holds an `AuroraCakHelper.exe` on the Oracle VM (per
  the unpack PROGRESS.md) and AuroraForge 2.1.14 source in the workspace.
  This 2.2.25 source is the version bump.
- CAK Foundry v1.7.9.b release notes, bug + fix reports are inside the
  archive under `all-source/cak-foundry/docs/`.
