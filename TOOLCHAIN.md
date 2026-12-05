# TOOLCHAIN — the tools Bannon is built with

**Repo:** `mhvnsnt/Bannon` (private) · **Purpose:** every tool in the chain, stated only as far as the repo itself was actually read on 2026-12-04. Where a version or tool was not verified, this file says **Unknown** instead of guessing. · **Set up:** 2026-12-04

---

## 1. The game itself

| Piece | What it is |
|---|---|
| Shipped game | `BANNON_v150.html` — a single-file HTML game. It runs in a browser; no installer, no package manager |
| Source | `BANNON_v150.src.html` + `src/modules/` — the modular source the shipped file is folded from |
| Sync tooling | The repo's fold-back / reconcile discipline: rebuild the shipped file from source and compare byte-for-byte; `.sync_hash_BANNON` and `.sync_hash_CODEDUMMY` at root record sync hashes. The exact script names/locations for fold-back in-repo were **not** verified in this inventory — the 2026-12-04 landing was verified with tooling recorded in the merge work log |
| Language | HTML / JavaScript (the game file and `src/modules/`; TypeScript files also exist at root, e.g. `AudioSynth.ts` — how much of the game is TS vs JS is **Unknown** from this inventory) |

There is **no `package.json`** (code search, `incomplete_results: false`, 2026-12-04), no `node_modules` workflow, and no npm scripts to run. Any doc or agent that gives you an `npm run …` command for this repo is inventing it.

## 2. Hosting / deploy chain

| Tool | Role |
|---|---|
| Oracle Cloud VM `bannon-oracle-vm` | The server. Region US East (Ashburn), tenancy on the boss's account. 200 GB boot volume — the full Always Free storage allowance (200 used, 0 free at the allowance level; the boss's decision is to stay at 200 GB unless growth is absolutely needed) |
| GitHub Actions self-hosted runner `oracle-bannon` | Runs `deploy-vm.yml` on the VM itself. This is why a full VM disk breaks CI: the runner needs disk to write its own logs (deploy run #122, 2026-12-04) |
| GitHub Actions (hosted) | The other workflows in `.github/workflows/` (24 files — see `PIPELINES.md`). Which of them run on hosted vs the self-hosted runner, per workflow, was not fully verified in this inventory |

## 3. Repo hygiene tooling (verified present at root)

| File | What it does |
|---|---|
| `.env.example` | The only committed env template — placeholders only. Real credentials never go in the repo |
| `.gitleaksignore` | Gitleaks ignore list exists at root (1,462 bytes) — secret-scanning is part of this repo's hygiene. Whether a gitleaks workflow runs in CI was not verified in this inventory |
| `.gitignore` / `.gitattributes` | Standard repo hygiene (2,491 / 255 bytes) |
| `.gitmodules` | Submodules are declared (498 bytes). Which submodules and their state: **not inventoried** in this pass — read `.gitmodules` before relying on any submodule path |
| `.claude/` | Agent configuration directory exists at root |

## 4. Content / source material in the repo

| Piece | Note |
|---|---|
| Book text | `(no preface) Off The Top Rope_ Life In Limbo Book 1 (book only no preface).txt` (~272 KB) at root — the boss's book, the game's source story |
| `2k26-raw/` + `2K26_STOCK_COVERAGE.md` | WWE 2K26 study material — the reference library the gap audit (PR #625) and role-map lanes (#628/#631) work from |
| `Action Adventure Pack.zip` | ~3.1 MB binary at root — an example of the large binaries the checksum-manifest queue item (`WORK_QUEUE.md` #7) covers |
| Root docs | `000_BANNON_PRIME_DIRECTIVE.md`, `BANNON_CONTEXT.md`, `BANNON_FULL_SYSTEM_REALITY_MATRIX.md`, `BANNONENGINE_MODULE_DECISION.md`, `AAA_ARCHITECTURE_TARGET.md`, `AGENTS.md` (32 KB, the law) and many more — the root is this repo's docs shelf as well as its code shelf |

## 5. What is NOT in the toolchain (verified absences / honest unknowns)

- **No package manager / lockfile verified.** No `package.json` found. Do not run or cite npm/bun/yarn commands for this repo.
- **No test framework verified.** Test-named files exist at root (e.g. `APPEND_FIX_TEST.py`, `APPEND_FIX.patch`) but no repo-wide test runner was verified in this inventory — **Unknown**, queue-worthy if the boss wants it settled.
- **Blender / GLB tooling:** the GLB/video pipeline is referenced by issue #47 (`MUSE_AGENT_HANDOFF.md`) — the exact tools and versions live in that handoff, not verified in this pass.
- **Version numbers:** the game version lives in the shipped file's name (`v150`) and its internal stamps — the 2026-12-04 merge kept the source's newer stamps (1.2.0 / 1.0.18) as one of only two true either/or calls. There is no single version file to cite.
