# 2K26 Tooling Handoff — landed 2026-11-22

The complete WWE 2K26 extraction tooling set, located by the pre-extracted
hunt (2026-11-22) and landed here in both repos (Bannon + WWE-2k-repo) by
the tooling-landing lane. Every file is SHA-256 verified against the hunt
manifests (or, for CakeView, against archive.org item metadata). Nothing
here was claimed working without being run — see the per-tool verification
notes.

**Layout:** each tool lives under `tools/<name>/` with its own README
(what it does, version, source URL, verified hash, how to build/use).
Large files are split into ~10 MB `.partNN` pieces; reassemble with
`cat <file>.part* > <file>` and check the `.sha256` sidecar.

## Tool → lane map

| Tool | Folder | Owning lane / next step |
|---|---|---|
| **StringDB_Cryptor** (SDB encrypt/decrypt, 2K26 format) | `tools/stringdb-cryptor/` | **Animap / SDB decode follow-up (lane h).** 1,375 TBD motions + 2,211 reversals are blocked on SDB outer-encryption — this tool may unblock them. A **Linux binary is landed and verified** (mangle→demangle round-trip byte-identical on a synthetic SDB). First job: run it against a real 2K26 game `.sdb` and confirm the 2026 demangle reads real strings. |
| **AuroraForge NT100 2-Series source v2.2.25** (CAK extractor/baker) | `tools/auroraforge-nt100-2.2.25/` | **Unpack executor lane (k) + DODI path.** Extract bf100 + fg-02 (bf56/57/90) post-expansion, and the DODI CAKs (bf51/52/60/61/80). The **headless JS engine runs on Linux with plain node** (verified: baked + reopened a 2K26 v9.9 CAK). Full desktop app needs Windows (build steps + binary links in the tool README). |
| **PortIT source** (reads `bakedfile*.cak` directly + `.mcd` reader) | `tools/portit/` | **Unpack executor lane (k)** — second, independent CAK + `.mcd` reader alongside AuroraForge. NEW to the project. C# app needs .NET SDK / Windows; Python engine syntax-verified on Linux. |
| **AnimIT source** (animation splicer/porter, reads 2K26 CAKs) | `tools/animit/` | **Animation / clips lanes** (already in use — `clips-animit/`, AnimIT maps). Landed for version pinning. Same build story as PortIT. |
| **WWE2K Backporter** (2K26→2K25 converter + generic 2K25 `baseModel.mcd`) | `tools/backporter/` | **Models lane (b).** Converter pipeline + the only real `.mcd` on GitHub (generic 2K25 format reference — NOT a 2K26 stock wrestler). Needs Blender + WWE2K_MDL addon on Windows. |
| **VCModel** (C++ `.mdl`/`.mcd` library; format table) | `tools/vcmodel/` | **Models lane (b).** `meshtags.h` is the magic/version reference (2K26 = MDL v2.15/0x2F). Key files only; full tree + prebuilt libs are link-only (see tool README). |
| **CakeView v1.0.0.52224** (CAK browser/baker + Material Editor) | `tools/cakeview/` | **Models lane (b)** for `.mtls` work + **Backporter finishing steps** (MaterialEditor.exe). Windows-only; hash + contents verified, not executed. |
| **WWE 2K26 Sound Editor** (smacktalks community release) | — not landed — | **Audio lane (d2).** Free, but distributed as a smacktalks.org forum attachment — **needs a browser visit to capture the download link** (flagged, not chased by this lane). Browse/export/replace 2K26 Wwise `.pck` archives; ships `data.xml` (~376 tracks + 28,000+ announcer entries). Needs FFmpeg separately. Forum: https://smacktalks.org/forums/ — thread title "WWE 2K26 Sound Editor — Temporary Community Release". |

## What was built and run on Linux (this lane, 2026-11-22)

1. **AuroraForge CAK Foundry headless engine** — baked a WWE 2K26 FDIR v9.9
   CAK from a test folder with plain `node` (`verified: true,
   payloadVerified: true`), reopened it with `cak-reader.js`, all entries
   correct. Zero dependencies. This is the extraction core lane (k) needs.
2. **StringDB_Cryptor Linux binary** — built from the landed source with
   `g++` + 3 shim headers (no source changes); usage + exit code confirmed;
   synthetic-SDB mangle→demangle round-trip **byte-identical**. Binary +
   shims + build doc all landed in `tools/stringdb-cryptor/`.
3. **Syntax checks** — all 93 PortIT + AnimIT Python files pass
   `python3 -m compileall`; all 3 Backporter `.py` files pass
   `python3 -m py_compile`; VCModel `meshtags.h` passes `g++ -fsyntax-only`.
4. **Header checks** — `baseModel.mcd` re-verified (`MCD!` / `MDL!` /
   v2.9); both Windows exes confirmed PE32+ (format only).

## What was NOT built / NOT run (honest gaps)

- **AuroraForge full desktop app (Electron)** — not built here: needs
  ~10 GB free + a Windows-first toolchain (NSIS, LLVM-MinGW, .NET SDK);
  the VM's workspace is over its disk quota. Build steps + prebuilt binary
  links are in the tool README. The Linux-verified headless engine above
  covers the unpack need.
- **AuroraCakHelper (C#)** — not built: needs the .NET SDK, and its
  Oodle P/Invoke targets the Windows DLL, so a Linux build would only
  handle uncompressed entries. The JS engine + the existing
  `AuroraCakHelper.exe` on the Oracle VM cover the need.
- **PortIT / AnimIT C# apps** — not built (no .NET SDK on the VM).
  Windows release binaries are link-only in their READMEs.
- **Windows exes** (`WWE2K_Backporter.exe`, `StringDB_Cryptor-1.01.exe`,
  `CakeView.exe`) — hash + format verified only, never executed (no Wine
  on the VM). Run on Windows before trusting for real work.
- **StringDB_Cryptor vs a real 2K26 `.sdb`** — the round-trip used a
  synthetic SDB. Real-game confirmation is the animap lane's first job.
- **VCModel `main.cpp`** — does not build standalone (needs the full tree);
  landed as a usage reference only.

## Link-only items (deliberately not downloaded)

| Item | Size | Why link-only | Link |
|---|---|---|---|
| AuroraForge NT100 2.2.25 Linux x64 | 307 MB | Disk quota (workspace over ~143G) | `tools/auroraforge-nt100-2.2.25/README.md` |
| AuroraForge NT100 2.2.25 Windows setup | 258 MB | Same | Same |
| AuroraForge NT100 3.0.55 (3-Series, binaries only) | ~566 MB/release | Same; no source in this line | Same |
| CakeView v1.14.1 bundle | 255.6 MB | Disk; v1.0.0.52224 landed instead | `tools/cakeview/README.md` |
| Gorilla Model Formatter 1.1.2 | — | Patreon attachment; needs a browser visit | `tools/cakeview/README.md` |
| WWE 2K26 Sound Editor | — | smacktalks forum attachment; needs a browser visit | §Tool → lane map above |
| PortIT 1.4.1 / AnimIT 2.1.0 Windows binaries | 45 / 75 MB | Disk; sources landed instead | Tool READMEs |
| VCModel prebuilt libs | 98 MB | Disk; key headers landed instead | `tools/vcmodel/README.md` |

## Provenance

- Hunt report: `2k26-preextracted-hunt/REPORT.md` (§Find 3), manifests
  `HUNT-GITHUB-2026-11-22.sha256` (25/25 OK), `HUNT-MODDING-2026-11-22.sha256`
  (2/2 OK), `HUNT-WEB-2026-11-22.sha256` (2/2 OK) — all re-verified by this
  lane before landing.
- Landing lane workdir: `~/workspace/bannon-full-2k26-pull/tooling-landing/`
  (push kit + this doc's workdir copy).
- Landed as PRs vs `muse/web-upgrade` (Bannon) and `main` (WWE-2k-repo);
  PR numbers + merge SHAs are recorded in the lane's report to the
  coordinator (this doc is written before the PRs open — update it with
  the numbers once merged).
