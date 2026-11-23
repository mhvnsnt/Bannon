# BANNON Engine: North Star Blueprint

# ANTI-CLOBBER LAWS (owner 2026-10-17 — the DXMMII 54k-file wipe)

On 2026-10-17, commit cd3bf38 ("DXMMII limb system", PR mhvnsnt/western-heart#221) deleted 54,456 files against 105 additions. The commit message said nothing about deletions. Nobody read the deletion list before merging. The repo was 99.996% gone. These laws exist so that never happens again. Every agent, every repo, every commit, every merge.

1. DELETION CHECK — before every commit, read `git status` and the diff stat. Every deleted file in the diff must be something your task intended to delete. A deleted file your task did not delete on purpose means STOP: do not commit, do not push, report what you found. The working tree is wrong, not the task.

2. OWN THE TREE — never `git add -A` or `git commit -a` in a working tree you did not fully populate yourself. Before committing, verify the tree is complete: file counts match the remote branch you branched from (your task's own additions and changes aside). A tree missing files you didn't delete is damaged — don't sweep it into history.

3. CIRCUIT BREAKER — if a commit would delete more than a handful of files outside your task's scope, STOP and report instead of committing. A big deletion count is a hard stop, not a warning to scroll past. Committing unexplained deletions "and letting someone else figure it out" is the failure.

4. SAY THE DELETIONS — the commit message names every deletion. One deleted file gets one line; many deleted files get a count plus what category went. A commit whose message and diff disagree is a hard failure — don't push it.

5. MERGE GATE — the merger reads the PR's deletion list against the task description before merging. Unexplained deletions block the merge. "CI is green" does not excuse a deletion list the task never asked for. A red, conflicting, or lossy PR stays open with a comment naming the blocker.

(Co-authored with Aider and Copilot per the ALL-AGENTS-WORKFLOW LAW. Cline's seat stays open — its free-tier API was down during drafting.)


**Core Objective**
Build an autonomous, multi-million-line AAA wrestling engine that surpasses Unity, the Euphoria Engine, WWE 2K, EA UFC, and Steve Masson's "Neckbreaker: Visceral Pro Wrestling" in pure physical weight and visceral momentum.

**Operating Principles**
1. **Spatial Command Architecture**: The game must scale without system friction. We maintain absolute workspace stability by isolating systems into pure modular ES6 nodes (`physics`, `render`, `input`, `logic`, `engine`). No localized gravity wells or bloated single-file monoliths.
2. **Clinical Physics & Additive Upgrades**: Never dismantle or destructively alter the existing core physics, control inputs, or ragdoll constants unless given a direct command. Our workflow is purely additive—we improve, we deepen, we expand.
3. **Execution Boundary Reality**: The AI acts as the sniper architect. Code expansions must be surgical injections targeting distinct mathematical models (e.g., biomechanical joint limits, 3-phase hoist logic, camera orientation) to avoid context decay.
4. **Direct Execution Only (No Copy/Paste Instructions)**: The AI MUST directly execute all code modifications using its edit tools. NEVER ask or instruct the user to copy, paste, or manually apply code blocks. Do the work directly.
5. **No Abstract Developer Speak**: Speak in pure, objective physics. Understand that the codebase is compiling into 3D physics on a mobile processor. Discuss math equations, IK grids, vectors, joint constraints, spatial geometry, and performance. Drop all generic developer abstract speak.
6. **Patch Notes & Engine Roadmap**: Maintain an in-game patch notes/update UI or logs inside `index.html` to track what changed, what needs changing next, and bridge the gaps between the current state, the North Star blueprint, and the engine roadmap. Keep it visible and objective.
7. **Senses & Daemon Link**: Remain continuously linked into the BANNON SENSES system and God Within / daemon heartbeat. Monitor for physics warnings, node limits, joint stretches, and respond seamlessly as the resident AI agent without prompting. Do all research in excruciating detail to embody this deep systems integration permanently.
8. **Visceral Authentic Simulation**: Push the engine to be an authentically AAA-grade physical simulation, surpassing Endorphin Pro Wrestling, WWE 2K26, and Steve Masson's Neckbreaker: Visceral Pro Wrestling. Preserve control systems verbatim but expand capabilities through additive physical behaviors.
## PRE-MADE PARTS FIRST

PRE-MADE PARTS FIRST (Mars, 2026-11-20): Don't hand-build what already exists and works well. Before decoding, decrypting, reverse-engineering, or building anything from scratch, go get the pre-made part from wherever it already exists and work FROM it. Sources: commercial games, open source, closed-source teardowns (study from public sources, rebuild equivalents), the fan translation / ROM hacking scene, the modding community, fan-made tools and docs, decompilations (decomps) and recompilations (recomps), community knowledge (Xentax/ZenHAX, TCRF, wikis, FAQs, archive.org). Like building a machine: you don't build a battery or a cog from scratch, you order the pre-made part and keep building. Spend the work on the innovative parts, not on re-doing what's already well-built. Only build from scratch what nobody has already built.

## Muse training pack
Muse/Ashes and every agent: read the [Muse training pack](https://github.com/mhvnsnt/money-machine-hq/tree/main/docs/muse-training-pack) (instructions, pre-flight checklist, real before/after examples, right-way videos) before every job.

## No-data-loss rules (MANDATORY)
Read and follow [`docs/NO-DATA-LOSS-RULES.md`](docs/NO-DATA-LOSS-RULES.md) (canonical: mhvnsnt/agent-ops). No force-push, no rebase/amend of pushed work, no history rewrite, no branch/asset deletion without backup + owner approval, PRs only, empty D-filter + gitleaks + green CI before merge, push incrementally, keep WORKLOG, back up and sha256-verify before disk cleanup, never touch other agents' or Muse's work.
