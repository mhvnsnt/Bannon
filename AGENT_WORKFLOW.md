# AGENT WORKFLOW — how agents work in Bannon

**Repo:** `mhvnsnt/Bannon` (private) · **Purpose:** the working method for any agent doing a job in this repo. It pulls the repo's own laws together — it does not replace them. The binding text is `AGENTS.md` (including the LOOK-AT-THE-OTHER-END LAW), plus `WORK_BOARD.md` for claims. · **Set up:** 2026-12-04

---

## 1. Before you touch anything

1. Read `AGENTS.md` first — the law. Then `000_BANNON_PRIME_DIRECTIVE.md` and `BANNON_CONTEXT.md`.
2. Read `WORKSHOP.md`, then **claim your work in `WORK_BOARD.md`** — the live claim board (landed 2026-12-04). `BOARD.md` in this workshop set only points there; do not claim in `BOARD.md`.
3. Take the job from `WORK_QUEUE.md` (top unblocked item) or the job the boss named. Resume from the stated next step — never restart finished work.
4. Check the tree you are standing on: recent commits on your area, open PRs that touch it (open at this writing: #634, #631, #628, #625, #382 — #596 merged 2026-12-04).

## 2. The shape of every job

**Feature branch + PR for everything.** Never push work-in-progress to `main`.

1. **Branch** from current `main` (`e1de52e` at this writing). Name it for the job.
2. **LOOK AT THE OTHER END.** If your job touches the shipped file, check the source; if it touches source, check the shipped file. Land both ends together or explain, in the PR, why only one end moves.
3. **Run the checks for your lane** (see `PIPELINES.md`): the `src-dist-sync` check for anything touching the game file or `src/`; the shipping gate for anything touching content the gate reads; the deletion list for everything.
4. **Open the PR** with: what changed, gate results, and proof. For anything that plays, proof means a screenshot/video of it working in game that you actually looked at — the boss's proof-on-screen standard. Reports and passing tests alone do not prove a game system.
5. **Merge it yourself when — and only when — all of these are true:** GitHub says the PR merges cleanly, CI is green, the deletion list is empty (or the boss approved the deletions), and the sync check passes. A red, conflicting, or lossy PR stays open with a comment naming the blocker. The boss decides merge-vs-close calls that the audits reserve for him.
6. **After merge:** close your claim in `WORK_BOARD.md` with the state you left behind.

## 3. Secrets and safety checks before every push

- **Credentials never get committed.** Only `.env.example` (placeholders) belongs in the repo. A `.gitleaksignore` exists at root — secret scanning is part of this repo's hygiene; if you run gitleaks locally, say so in the PR; if you cannot, say that instead of claiming it.
- **Deletion check before every commit and every merge.** Every deleted file must be one your task meant to delete. An unexplained deletion is a hard stop. `deletion-guard.yml` and `no-deletion-guard.yml` enforce this on PRs.
- **No sparse or partial checkouts for commits.** A commit made from a tree that cannot see the whole repo silently deletes what it cannot see. Verify your tree matches the branch before you commit.
- **Big binaries:** do not commit large binaries raw on faith — they belong in the checksum-manifest discipline (see `WORK_QUEUE.md` #7). The `.sync_hash_*` files are the existing pattern for the game file pair.

## 4. Conflicts: keep both sides

This repo's 2026-12-04 merge resolved 378 conflict blocks by keeping both sides' work — most blocks were different modules sharing a slot, not true either/ors (only 2 real either/ors in 378). That is the standing pattern: integrate, do not pick a winner silently. If keeping both sides is impossible, stop and name the exact conflict for the boss.

## 5. How to report to the boss

- **Plain, simple words.** Lead with what he can see: what changed in the game, what to open, what happens next.
- **Proof, not process.** "Done" means evidence: a PR link, a green run, a screenshot actually viewed. Never claim a visual result you did not look at.
- **Deploy honesty.** The game is "deployed" only when a `deploy-vm` run succeeded on the current `main`. A live playable link serving an old build is not a deployment of your work (see `WORKSHOP.md` §5).
- **Failures first and honestly.** Name the exact blocker, the exact error, and the one step that unblocks it.
- **Stabilization before new features.** If the queue's top item is a blocker and the boss's ask is a feature, say so plainly once and do the work he directs.
