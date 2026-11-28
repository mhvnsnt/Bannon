# Tooling Landing — Report (lane m, 2026-11-22)

Landed the complete WWE 2K26 extraction tooling set into BOTH repos,
verified, documented, handed off. Workdir:
`~/workspace/bannon-full-2k26-pull/tooling-landing/`.

## What landed

Identical 55-file sets in both repos, all under `tools/`, branch
`muse/tooling-2k26-landing` in each.

| Repo | PR | Commit | Base (verified at push time) | Status |
|---|---|---|---|---|
| mhvnsnt/Bannon | [#365](https://github.com/mhvnsnt/Bannon/pull/365) | `f29704ce59ced00b7417e5b6d1d3875c7f51d957` | `muse/web-upgrade` @ `01a1b60ff01e` | Open, mergeable: True (state: unstable — CI on base, no conflicts; all files new) |
| mhvnsnt/WWE-2k-repo | [#4](https://github.com/mhvnsnt/WWE-2k-repo/pull/4) | `d0b8c78077b6b06cecce679bd733aa8b3a55a74c` | `main` @ `079a1cc6c06d` | Open, mergeable: True (state: clean) |

Verification per repo: tree walk 55/55 blobs present on origin with
matching git-blob SHAs + contents-API byte-compare 43/43 small files
identical. Merge sequencing is the merge coordinator's call — this lane
does not merge.

### Per tool

| Tool | Landed as | Verified hash |
|---|---|---|
| AuroraForge NT100 2-Series source v2.2.25 | `tools/auroraforge-nt100-2.2.25/` — zip split 4 × ~10 MB + SHA256SUMS + latest.yml + upstream README + README | `66e380d7…bd9a4` (matches publisher SHA256SUMS) |
| PortIT source (NEW to project) | `tools/portit/` — tarball + CONTENTS + README | `55df6fdf…ca03` |
| AnimIT source | `tools/animit/` — tarball + CONTENTS + README | `e48b7b0f…1492` |
| WWE2K Backporter | `tools/backporter/` — exe split 2 parts + converter.py + mcd_fix.py + blender_headless_convert.py + templates (incl. generic 2K25 baseModel.mcd) + READMEs | exe `951eba77…b80e`, baseModel.mcd `b8ce513a…c252` |
| VCModel key files | `tools/vcmodel/` — meshtags.h + main.cpp + VCModel.sln + README | per hunt manifest |
| StringDB_Cryptor | `tools/stringdb-cryptor/` — Win exe + full source + **Linux binary (built + verified)** + Linux build shims + build doc + README | Win exe `581cace6…451`, Linux bin `6c768a56…c9d` |
| CakeView v1.0.0.52224 | `tools/cakeview/` — zip split 3 parts + CONTENTS + README | SHA-256 `ea28fc43…f0a`, MD5 `11336d03…24c5` (matches archive.org metadata) |
| Handoff doc | `tools/HANDOFF-2K26-TOOLING.md` (+ workdir copy) | — |

Pre-landing verification: all 29 hunt files re-verified OK against the
hunt manifests (25/25 GitHub, 2/2 modding, 2/2 web); CakeView MD5 + size
verified against archive.org item metadata.

## What built / ran on Linux (this VM, 2026-11-22)

1. **AuroraForge CAK Foundry headless engine (pure Node.js, zero deps):**
   baked a WWE 2K26 FDIR v9.9 CAK from a test folder
   (`verified: true, payloadVerified: true`, profile `WWE 2K26 protected
   FDIR v9 + T_DB v6`), reopened it with `cak-reader.js` — all entries
   correct, `extractable: true`. This is the extraction core lane (k)
   needs on Linux.
2. **StringDB_Cryptor Linux binary:** built from the landed source with
   `g++` + 3 shim headers (zero source changes); usage + exit code
   confirmed; synthetic-SDB mangle→demangle round-trip **byte-identical**.
   Binary + shims + build doc all landed.
3. **Syntax checks:** all 93 PortIT+AnimIT Python files pass compileall;
   all 3 Backporter `.py` files pass py_compile; `meshtags.h` passes
   `g++ -fsyntax-only`.
4. **Header checks:** `baseModel.mcd` re-verified (`MCD!`/`MDL!`/v2.9);
   both Windows exes confirmed PE32+.

## What did NOT build (honest)

- **AuroraForge full Electron app:** not built — needs ~10 GB free +
  Windows-first toolchain (NSIS, LLVM-MinGW, .NET SDK); workspace is over
  its disk quota (148G logical vs ~143G). Build steps + binary links in
  the tool README. The Linux-verified headless engine covers the unpack
  need.
- **AuroraCakHelper (C#):** not built — needs .NET SDK, and its Oodle
  P/Invoke targets the Windows DLL (a Linux build would only handle
  uncompressed entries).
- **PortIT / AnimIT C# apps:** not built (no .NET SDK on the VM).
- **Windows exes:** hash + format verified only, never executed (no Wine).
- **StringDB vs a real 2K26 `.sdb`:** round-trip used a synthetic SDB.
  Real-game confirmation is the animap/SDB lane's first job. (Note: Mars
  ordered audit wave 2 on 2026-11-22 ~12:39 with SDB decrypt in its job —
  the wave-2 lane is the first consumer.)

## Link-only + why

- AuroraForge NT100 2.2.25 Linux x64 (307 MB) + Windows setup (258 MB) +
  3-Series v3.0.55 (~566 MB/release): disk quota. Hashes + URLs in the
  tool README.
- CakeView v1.14.1 bundle (255.6 MB): disk; v1.0.0.52224 landed instead.
- Gorilla Model Formatter 1.1.2: Patreon attachment, needs a browser
  visit. URL in the CakeView README.
- **WWE 2K26 Sound Editor: FLAGGED, not chased** — smacktalks.org forum
  attachment; needs a browser visit to capture the download link. Audio
  lane (d2) item. Forum: https://smacktalks.org/forums/, thread
  "WWE 2K26 Sound Editor — Temporary Community Release".
- PortIT 1.4.1 / AnimIT 2.1.0 Windows binaries (45 / 75 MB): disk;
  sources landed instead.
- VCModel prebuilt libs (98 MB): disk; key headers landed instead.

## Handoff

`tools/HANDOFF-2K26-TOOLING.md` (in both repos + workdir copy
`HANDOFF-2K26-TOOLING.md`) maps each tool to its owning lane:
StringDB_Cryptor → animap/SDB decode (lane h / audit wave 2);
AuroraForge + PortIT → unpack executor lane (k) + DODI path;
Backporter + VCModel → models lane (b); Sound Editor → audio lane (d2)
when its link is captured; AnimIT → animation/clips lanes; CakeView →
models lane (b) `.mtls` work + Backporter finishing steps.

## Process notes

- GitHub secondary rate limit (403s ~11:20 EST) had CLEARED by push time:
  core 4,561/5,000 at start, 2,856/5,000 at end; zero 403s across both
  pushes (~230 API calls, sequential, 0.5 s spacing).
- Disk: workdir footprint 685 KB logical. All heavy staging (AuroraForge
  extract, CakeView download, SDB build) ran in /tmp and was cleared on
  landing. No workspace quota impact beyond the kit.
- One script bug caught + fixed mid-push: the resume logic reset stage
  to "blobs" after PR creation, creating one orphan duplicate commit
  (`ab6e0330…`, same tree, no ref — harmless, unreachable). State was
  repaired from GitHub ground truth; PR #365 was never at risk.
- The first Bannon push call timed out at dispatch but ran anyway through
  PR creation (AGENTS.md lesson held); verification completed on resume.
- Push tooling (reusable): `push_tooling.py` (resumable Data API push,
  10 MB chunks, local git-blob SHA check vs GitHub, origin verification),
  `push_state.json`, `push_bannon.log` / `push_wwe2k.log`, `kit/` (the
  exact landed tree minus the large binaries, which are read from the
  hunt downloads at push time).
