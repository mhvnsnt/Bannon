# BOARD — pointer to the live claim board for Bannon

**Repo:** `mhvnsnt/Bannon` (private) · **Purpose:** this file does NOT replace the claim board. It points at it, explains it, and records standing ownership. · **Set up:** 2026-12-04

---

## The live board is `WORK_BOARD.md`

Bannon already has a working claim board: **`WORK_BOARD.md`**, landed 2026-12-04 (commit `7e1f7a59a2e4944c47f88e8b3257fbff4c552ec9`, "Add WORK_BOARD.md — shared claim board (owner order 2026-12-04)").

- **All claims go in `WORK_BOARD.md`.** Claim before you edit, close your claim when you stop, and say the state you left behind.
- **Do not keep a second, competing claim table in this file.** Two boards that disagree are worse than one. This `BOARD.md` exists only so the workshop set is complete and points every agent at the real board.
- If `WORK_BOARD.md` and this file ever disagree, `WORK_BOARD.md` wins.

## Why a board matters here

This repo has already lived the failure a board prevents: two lines of the same game (the shipped `BANNON_v150.html` and its source tree) drifted apart and had to be merged across 378 conflict blocks, then un-weaved, before they reconciled byte-for-byte on 2026-12-04. The `src-dist-sync` CI check (commit `ab5f9bb`) and the LOOK-AT-THE-OTHER-END LAW in `AGENTS.md` (commit `2f22c71`) are the machine and law forms of the same lesson. The claim board is the human form: one agent, one claim, one area at a time.

## Standing ownership / open work (verified 2026-12-04)

| Area | State | Note |
|---|---|---|
| Oracle VM disk / deploy | **Blocked — owner action in progress** | Deploy run #122 failed "No space left on device" (2026-12-04); issue #248 is the standing record. Queue item #1 in `WORK_QUEUE.md` |
| Shipping gate content items | Unclaimed | (1) shipped file not ending in `</html>` — pre-existing, HEAD's file ends identically; (2) 132 phantom clip names with no file — likely carried by the parked role-map branches #628/#631; (3) `assets/js/bannon_kaykit.js` + `bannon_teams.js` referenced but not in repo |
| PR #628 + #631 (role-map lanes) | Unclaimed triage | #628 converts all 451 role-map clips + 8 taunts; #631 wires runtime role-map load + bind. Both open since 2026-11-28. They are one job in two halves — triage together |
| PR #634 (evidence: 2K26 suplex renders) | Unclaimed | Open since 2026-11-28; evidence PR — grip never closes, see its report |
| PR #625 (gap audit docs) | Unclaimed | Full gap audit — everything WWE 2K26 has that Bannon is missing (2026-11-27) |
| PR #596 (hybrid wiring) | **Merged 2026-12-04** | Forklift + 2K26 carry clips merged into `main` (`aadd8c01`) while this set was being written — no longer an open decision |
| PR #382 (VM sweep: TNA Impact PS2) | Draft, pieces pending | Marked DRAFT in its own title; pieces pending a VM git push (2026-11-22) |
| This workshop set | Muse (boss's session), 2026-12-04 | Docs only: the 7 workshop files at repo root. Game files untouched; no deletions |

## Rules that live with the board

1. Look before you start: `WORK_BOARD.md`, recent commits on your area, and the open PR list.
2. Claim in `WORK_BOARD.md` before your first edit.
3. Branch → PR → merge, always (see `AGENT_WORKFLOW.md`).
4. Deletions are named, never silent. The deletion-guard workflows in `.github/workflows/` enforce this on PRs.
5. Do not touch another lane's claimed work. If it blocks you, say so on `WORK_BOARD.md` and in your report.
