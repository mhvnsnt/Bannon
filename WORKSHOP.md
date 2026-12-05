# WORKSHOP — the control room for Bannon

**Repo:** `mhvnsnt/Bannon` (private) · **Purpose:** the front door and control room. Every job in this repo starts here. · **Set up:** 2026-12-04

---

## 1. What this game is

Bannon is the wrestling game based on the boss's life and his book *Off The Top Rope: Life In Limbo Book 1* (the book text is in the repo root). The shipped game is a single-file HTML build — `BANNON_v150.html` — built from a source file `BANNON_v150.src.html` plus modules under `src/modules/`. Keeping the shipped file and the source in sync is this repo's central discipline (see §4).

State verified 2026-12-04 by live inventory through the GitHub connector:

- Default branch `main`, head commit `e1de52eba0de7f977ed5723acaa802a4ab9180bc` (2026-12-04, "Land the merged source modules matching the shipped build").
- The commit before that landed the merged, un-weaved game build (`6dc12de`) — the 378-block merge and un-weaving pass are done, fold-back verified byte-for-byte, source and shipped file reconciled IN SYNC at landing time.
- 6 open pull requests at inventory time: #634, #631, #628, #625, #596, #382 (see `BOARD.md`). Update later the same day: #596 was merged into `main` (`aadd8c01`), and #642 (rope physics) also merged — `main` moved past the head below while this set was being written. The docs were corrected for #596 before this set landed.
- Open issues include #248 (Oracle VM disk full — deploy incident, 2026-11-21), #47 and #46 (agent handoff / game-footage package). A full issue count was not completed in this inventory (connector rate limit hit mid-pass) — treat the issue list as **partially inventoried**, not empty.
- 24 workflow files in `.github/workflows/` (see `PIPELINES.md`).
- Code search found **no `package.json`** in this repo (`incomplete_results: false`). This is not an npm project — do not invent npm commands for it.
- Root also holds, among many files: `AGENTS.md` (32,093 bytes — the repo law), `000_BANNON_PRIME_DIRECTIVE.md`, `BANNON_CONTEXT.md`, `2K26_STOCK_COVERAGE.md`, `.env.example`, `.gitleaksignore`, `.gitmodules`, `.sync_hash_BANNON` and `.sync_hash_CODEDUMMY` (sync-hash files used by the source↔shipped discipline), and large files such as `Action Adventure Pack.zip` (~3.1 MB).

## 2. Where everything lives

| Thing | Place |
|---|---|
| Agent law (binding) | `AGENTS.md` — includes the LOOK-AT-THE-OTHER-END LAW (landed 2026-12-04, commit `2f22c71`) |
| Prime directive | `000_BANNON_PRIME_DIRECTIVE.md` |
| Context | `BANNON_CONTEXT.md` |
| Live claim board | `WORK_BOARD.md` (landed 2026-12-04, commit `7e1f7a5`) — see `BOARD.md`; claims go there, not in this workshop set |
| Shipped game | `BANNON_v150.html` |
| Game source | `BANNON_v150.src.html` + `src/modules/` |
| Sync check CI | `.github/workflows/src-dist-sync.yml` (landed 2026-12-04, commit `ab5f9bb`) |
| Deploy | `.github/workflows/deploy-vm.yml` → Oracle VM (self-hosted runner `oracle-bannon`) — see the honest deploy state in §5 |
| Workflows (all) | `.github/workflows/` — 24 files, listed in `PIPELINES.md` |
| This workshop set | `WORKSHOP.md`, `BOARD.md`, `WORK_QUEUE.md`, `PIPELINES.md`, `TOOLCHAIN.md`, `AGENT_WORKFLOW.md`, `INDUSTRY_STANDARD.md` |

## 3. Reading order for any new job

1. `AGENTS.md` — the law, including LOOK-AT-THE-OTHER-END: when you change one end (source or shipped file), check the other end in the same job.
2. `WORK_BOARD.md` — claim your work there before editing.
3. `000_BANNON_PRIME_DIRECTIVE.md` and `BANNON_CONTEXT.md`.
4. This file, then `WORK_QUEUE.md` (what is next), `PIPELINES.md` and `TOOLCHAIN.md`.

## 4. The boss's rules (apply to every job here)

- **The boss is the boss.** Direct, plain words, work and results first. Proof on screen is what counts — for game systems, a screenshot/video of it actually working in game, not a report that code exists.
- **Stabilization before new features.** The queue in `WORK_QUEUE.md` is ordered that way: deploy and shipping gate first.
- **Source and shipped file move together.** Never land one end without the other. The `src-dist-sync` CI check enforces this; the fold-back/reconcile proof is the standard.
- **Branch → PR → merge, always.** Add-only by default; read the deletion list before every commit and merge. No credentials ever, in any file, doc, or PR.
- **Big binaries tracked by checksum manifest, not committed raw by faith.** The `.sync_hash_*` files cover the sync pair; a full-repo checksum manifest does not exist yet — that is a queue item, not a claim.
- **Originals stay pristine.** Work on copies; original downloads and source material are read-only.

## 5. Deploy state — stated honestly

The Oracle VM deploy is **not currently proven working**. Deploy run #122 (2026-12-04, after the merged build landed) FAILED: the self-hosted runner crashed writing its own log — "No space left on device" — because the VM disk is full again. Issue #248 is the standing record of the same failure class from 2026-11-21. The VM (`bannon-oracle-vm`, Oracle Cloud, US East Ashburn) has a 200 GB boot volume using the full 200 GB Always Free allowance; the boss's decision (2026-12-03) is to stay at 200 GB free unless growing is absolutely needed. Until a deploy run succeeds on current `main`, do not tell the boss the game is deployed — say it is landed in the repo and blocked at the VM disk. That blocker is queue item #1.

## 6. How a job starts and ends

**Start:** read in the order above → claim on `WORK_BOARD.md` → take the top unblocked item from `WORK_QUEUE.md` (or the job the boss named) → cut a feature branch.

**End:** checks green (see `PIPELINES.md`) → PR opened with proof → merged only when it merges cleanly, CI is green, and the deletion list is empty → claim closed on `WORK_BOARD.md` with the state left behind.

If a step cannot be done, name the step, the reason, and what unblocks it.
