# INDUSTRY STANDARD — 2026 commercial-studio practice vs Bannon's real state

**Repo:** `mhvnsnt/Bannon` (private) · **Purpose:** an honest map. Each row takes one practice a commercial studio would expect in 2026 and labels this repo **Verified present**, **Partial**, **Missing**, or **Unknown** — based only on what was actually read in the repo on 2026-12-04. · **Set up:** 2026-12-04

---

| # | Studio practice (2026) | Bannon state | Evidence |
|---|---|---|---|
| 1 | Trunk-based git: short-lived branches, everything lands through PRs to one main line | **Partial** | Recent history follows it (guardrail commits and the merged build landed through ordered commits on `main`, 2026-12-04; PR #640 merged 2026-12-02). But 6 PRs are open, the oldest (#382) since 2026-11-22 and the role-map pair since 2026-11-28 — not all branches here have been short-lived |
| 2 | CI checks on every push and PR | **Partial** | 24 workflow files exist, including `src-dist-sync.yml`, `shipping.yml`, `build.yml`, `integrity.yml`, `integration-gate.yml`, `instruction-gate.yml`, `guard.yml`, `pr-clean-merge.yml`. Breadth is real; whether each runs on push/PR and is green on current `main` was not verified per-workflow in this inventory |
| 3 | Source↔artifact sync check (built output matches source) | **Verified present** | `.github/workflows/src-dist-sync.yml` landed 2026-12-04 (commit `ab5f9bb`), backed by the fold-back/reconcile discipline that verified the 2026-12-04 landing byte-for-byte (reconcile IN SYNC). This is ahead of most repos of any size. Its green state on head `e1de52e` is a queue item (#3), which is why row 4 is not Verified |
| 4 | Green-build discipline: main is known-good / deployable | **Missing** (right now) | Deploy run #122 on the current line FAILED — "No space left on device" on the Oracle VM runner (2026-12-04). Issue #248 records the same class from 2026-11-21. Until a deploy succeeds on current `main`, main is landed-but-not-deployed |
| 5 | Deletion / data-loss guard in CI | **Verified present** | Two guard workflows exist: `deletion-guard.yml` and `no-deletion-guard.yml`, plus the add-only discipline in `AGENTS.md` and the keep-both-sides merge record (378 blocks, zero unexplained deletions, 2026-12-04) |
| 6 | Automated verification: tests, type check, lint | **Unknown** | No `package.json` exists (verified by code search), so there is no npm test/typecheck/lint suite to cite. Individual test-named files exist at root (e.g. `APPEND_FIX_TEST.py`). Whether any workflow runs a test suite was not verified per-workflow in this inventory — this row is honestly Unknown, not Missing |
| 7 | Build/release pipeline: versioned, repeatable releases | **Partial** | The deploy pipeline exists (`deploy-vm.yml` → Oracle VM, playable link). The game carries version stamps (the merge kept 1.2.0 / 1.0.18). But the deploy is currently broken (row 4), and no tagging/release convention was verified |
| 8 | Architecture decision records (ADRs) | **Partial** | No `docs/adr/` was verified. Decision records exist in law/doc form instead: `AAA_ARCHITECTURE_TARGET.md`, `BANNONENGINE_MODULE_DECISION.md`, `BANNON_FULL_SYSTEM_REALITY_MATRIX.md`, and the dated laws in `AGENTS.md`. Studios would either adopt numbered ADRs for new decisions or formally name this law-file system as the equivalent |
| 9 | Asset provenance by checksum manifest | **Partial** | The sync pair is hash-tracked (`.sync_hash_BANNON`, `.sync_hash_CODEDUMMY`) and the shipped file's fold-back SHA was verified at landing. But no full-repo SHA-256 manifest for large binaries (e.g. `Action Adventure Pack.zip`, ~3.1 MB) was found — fix path is `WORK_QUEUE.md` #7 |
| 10 | Performance budgets (build size, frame time, asset caps, enforced in CI) | **Missing** | Nothing in the inventoried files states a budget or a CI check that fails on one. The VM's disk (200 GB) acts as a hard operational limit, but that is an infrastructure ceiling, not a game performance budget |
| 11 | Secret scanning | **Partial** | `.gitleaksignore` exists at root and only `.env.example` (placeholders) is committed — the hygiene intent is real. Whether a gitleaks/secret-scanning workflow runs in CI was not verified among the 24 workflows in this pass |
| 12 | Branch protection on main | **Unknown** | Nothing inside the repo states whether GitHub enforces PR reviews / status checks / no direct pushes on `main`. The rules say PR-first; enforcement lives in GitHub Settings, outside the repo's files |
| 13 | Dependency management | **Unknown / not applicable as usual** | No `package.json` and no lockfile were found — this game does not take npm dependencies the usual way. External material enters as study/source files (e.g. `2k26-raw/`) under the repo's own sourcing laws in `AGENTS.md`, not as package dependencies |
| 14 | Handoff / pickup documentation | **Verified present** | `WORK_BOARD.md` (claim board, 2026-12-04), `BANNON_CONTEXT.md`, `000_BANNON_PRIME_DIRECTIVE.md`, issue #47 (agent handoff), and dated handoff docs from 2026-12-02 on `main`. This workshop set adds the control-room layer on top |
| 15 | Issue tracking with concrete incident records | **Partial** | Issue #248 is a model incident record (cause, fix, exact unblock command class). #47/#46 carry concrete deliverables. But the full open-issue list was not completed in this inventory (connector rate limit) — tracked as `WORK_QUEUE.md` #6 |

## How to read this table

- **Verified present** means it was read in the repo during the 2026-12-04 inventory — a file, a workflow, a commit.
- **Partial** means the pieces exist but a link is missing (exists, but not proven green; or the rule is written, the backlog says otherwise).
- **Missing** means the inventory looked where it would live and did not find it.
- **Unknown** means the fact lives outside what this pass could read (per-workflow run state, GitHub branch settings, a rate-limited list). Unknowns are queue items, not embarrassments.

## The short version for the boss

What is genuinely strong here: the source↔shipped sync check and fold-back proof (rare anywhere), the deletion guards, the claim board, and the handoff docs. What a studio would fix first, in order: get the VM disk freed and a deploy green, clear the 3 shipping-gate items, prove the sync check green on the current head, and triage the parked role-map PRs. That is exactly the order `WORK_QUEUE.md` is written in.
