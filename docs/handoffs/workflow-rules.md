# Workflow rules — how work lands in Bannon

Plain-words version of the landing rules. The binding detail lives in the
repo-root `AGENTS.md` (anti-clobber laws, no-sparse-commit law,
merge-it-yourself law, gates-mean-something law). This file is the
step-by-step for any agent cutting work.

## The shape of every change

1. **Branch off main.** A side branch is only a workbench; main is the real
   game. Cut the branch from a fresh `main`, never from another agent's
   workbench branch.
2. **Work on the branch.** Add-only: add or edit what your task asked for,
   nothing else. Never touch another agent's work.
3. **Open a PR into main.** The PR description says what the work is, in plain
   words, and what was searched before anything was hand-built.
4. **Merge it yourself — the owner does not click merge.** When the PR is
   clean, MERGE IT. A PR that satisfies all merge conditions (mergeable, no
   conflicts, checks green where they run, deletion list clean, gitleaks
   clean) gets merged by the agent, never left open for the owner.
5. **Never merge a draft PR**, and never merge a PR the owner explicitly
   excluded.

## Hard stops

- **Never push to main.** No direct pushes, no force-push, no rebase/amend of
  pushed work, no history rewrite.
- **Never commit or push from a sparse or partial checkout.** A partial tree
  is missing files, and committing from it silently DELETES everything it
  cannot see — that is how cape-jones #219 wiped main. Verify the working
  tree against the branch's real tree before any commit.
- **Deletion check before every commit.** Read the diff stat. Every deleted
  file must be something your task intended to delete. A big deletion count
  outside your task's scope is a hard stop: do not commit, report what you
  found. The commit message names every deletion.
- **A red, conflicting, or lossy PR stays open** with a comment naming the
  blocker. "CI is green" does not excuse a deletion list the task never asked
  for.
- **Merge commits, never rebase/squash/force-push.** Resolve conflicts by
  keeping both sides' work — nothing lost, nothing clobbered.
- **No merge over red.** If a gate is wrong, fix the gate in the same PR with
  an adversarial test proving it still catches what it exists for.
- **Gitleaks before every push.** No secrets or personal info.

## Build contract

Edit `BANNON_v150.src.html` / `src/modules/*.js`, then
`node scripts/build_web.cjs`. If `--check` is red:
`node scripts/reconcile_src_dist.cjs` (lossless three-way merge, or it refuses
and says why). Never "just rebuild". Never edit the build output
`BANNON_v150.html` directly.

Fetch main every turn (`git fetch origin main && git merge --no-edit
origin/main`), re-run the gates, then commit and push. Never commit on a stale
base; never overwrite another agent's work.

## Verify with a read-back

After every merge, verify the merged result on main: read the merged files
back from main and confirm the content landed, and confirm the merge commit
exists in the commit list. A merge is not done until the read-back says it is.
Verify the merged result still builds and passes tests before calling it done.

## A note on CI

Since ~2026-10-23 every GitHub-hosted job has failed before its first step
with a billing/spending-limit error (runner_id 0, empty logs) — a 2-second
failure is not your code. Read the check-run annotations before diagnosing
any CI failure. Fixes and the self-hosted runner kit:
`tools/ci/self-hosted-runner/README.md`. Do not treat a billing-blocked check
as a green light or as proof your change broke something; say which it is.
