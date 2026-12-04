# WORK QUEUE — what gets done next in Bannon, in order

**Repo:** `mhvnsnt/Bannon` (private) · **Purpose:** the ordered queue. Stabilization first, new features after. Take the top unblocked item. · **Set up:** 2026-12-04

Every item says **why**, the **proof** that counts as done, and its **status**. An item is done only when its proof exists and was checked. Proof-on-screen standard: for anything that plays, a screenshot/video of it working in game is the proof — code and reports alone do not count.

---

## 1. Free the Oracle VM disk and get a deploy green

- **Why:** Deploy run #122 (2026-12-04) FAILED — the self-hosted runner on the Oracle VM crashed writing its own log: "No space left on device." The merged, un-weaved build is landed on `main` (`6dc12de`, `e1de52e`) but is not deployed until a run succeeds. Issue #248 (2026-11-21) records the same failure class and the cleanup command class that fixed it then (remove the runner's leftover checkout/temp; `/var/www/bannon` untouched). The VM disk is a 200 GB Always Free boot volume, full allowance used; the boss's standing decision is to stay at 200 GB unless growing is absolutely needed.
- **Proof:** A `deploy-vm` workflow run on current `main` (head `e1de52e` or newer) green, and the playable link serving the new build. Disk headroom on the VM reported in the closing note.
- **Status:** Blocked on the VM cleanup/deploy run. This is the tracked disk goal; it stays open until a deploy succeeds.

## 2. Clear the 3 shipping-gate content items

- **Why:** The shipping gate is red on three content items found 2026-12-04: (1) the shipped file does not end in `</html>` — verified pre-existing (HEAD's shipped file ends identically), so it is a real defect to fix deliberately, not merge damage; (2) 132 phantom clip names are referenced with no file behind them — likely what the parked role-map branches #628/#631 carry; (3) `assets/js/bannon_kaykit.js` and `assets/js/bannon_teams.js` are referenced but not in the repo.
- **Proof:** Shipping gate green, or each item closed with a named reason (file added, reference removed through a normal PR, or boss-ruled intentional) — with the src↔dist sync check still green after any fix (LOOK-AT-THE-OTHER-END).
- **Status:** Not started. Item (2) is tied to queue item #4.

## 3. Prove `src-dist-sync` green on current `main`

- **Why:** The sync check workflow landed 2026-12-04 (commit `ab5f9bb`) and the merged build reconciled IN SYNC at landing, verified by fold-back byte-for-byte. What has not been recorded is the CI check itself running green on head `e1de52e` — the deploy failure (item #1) hit the same runner family, so CI state on this head is honestly **unknown**, not green.
- **Proof:** A `src-dist-sync` run on `e1de52e` or newer seen green and linked here / in the closing PR — or the exact failure named with its unblock step.
- **Status:** Not started; may be blocked by the same VM disk problem as item #1.

## 4. Triage the role-map pair: PR #628 + PR #631

- **Why:** #628 (convert all 451 role-map clips + 8 convertible taunts) and #631 (runtime role-map load + bind all 451, corner/apron/knocked-down, pair system — its own title cites AUDIT §6 P0) are two halves of one job, open since 2026-11-28. They likely carry the files behind the 132 phantom clip names (item #2). Parked branches drift; these are the oldest active-code risk in the repo.
- **Proof:** Each PR checked against current `main` (conflicts, deletions, what it actually changes) with a recorded verdict — merge, rework with the named fix, or close with a reason. Merge-vs-close where the audit makes it the boss's call stays the boss's call; the triage itself is agent work and comes first.
- **Status:** Not started. A full branch sweep was ordered by the boss on 2026-12-04; at last record it was waiting on his GitHub Mobile push approval — confirm its state before starting duplicate branch work.

## 5. Decide the remaining open PRs: #634, #625, #382

- **Why:** #634 is an evidence PR (real 2K26 suplex renders; grip never closes — evidence, possibly to close once its report is absorbed). #625 is the full 2K26 gap-audit docs PR. #596 (hybrid wiring) was merged into `main` on 2026-12-04 (`aadd8c01`) while this set was being written, so it is no longer in this item. #382 is a DRAFT VM-sweep PR whose pieces are pending a VM git push. Open PRs that nobody decides become invisible work.
- **Proof:** A recorded verdict per PR, same standard as item #4, deletion list clean on any merge.
- **Status:** Not started.

## 6. Finish the open-issue inventory and triage

- **Why:** This inventory verified open issues #248 (VM disk), #47 (Muse agent handoff — GLB/video pipeline) and #46 (game-footage video package, canon-only cuts) but hit the connector rate limit before a full count. Nobody should plan from a partial list presented as complete.
- **Proof:** A full open-issue list pulled in one pass, each issue marked keep / close-with-reason / convert-to-queue-item, recorded in this file or `WORK_BOARD.md`.
- **Status:** Partially inventoried (2026-12-04).

## 7. Committed checksum manifest for big binaries

- **Why:** The boss's rule: big binaries are tracked by checksum manifest. Today the repo has `.sync_hash_BANNON` / `.sync_hash_CODEDUMMY` covering the sync discipline, and large files in the root (e.g. `Action Adventure Pack.zip`, ~3.1 MB; the book text, ~272 KB) — but no full-repo SHA-256 manifest was found in this inventory.
- **Proof:** A committed manifest listing the repo's large binaries with SHA-256 + size, generated from the actual files, plus a note in `PIPELINES.md` on how it is regenerated.
- **Status:** Not started.

## 8. Land this workshop set

- **Why:** These 7 docs only help if they are in the repo where agents read.
- **Proof:** `WORKSHOP.md`, `BOARD.md`, `WORK_QUEUE.md`, `PIPELINES.md`, `TOOLCHAIN.md`, `AGENT_WORKFLOW.md`, `INDUSTRY_STANDARD.md` at repo root on `main`, via branch → PR → merge, add-only, no deletions. `BOARD.md` points to `WORK_BOARD.md` — it does not duplicate it.
- **Status:** In progress (branch `docs/workshop-studio-system`, 2026-12-04).
