# HANDOFF — Land-Everything Rounds 2 + 3, Arcade Half (coordinator checkpoint)

Rewritten 2026-11-24 ~17:10 EST. The running record is `LANDING-LOG.md` (append-only; re-read its tail before trusting this file).

## Status: ROUND-3 GITHUB LANDINGS COMPLETE — ALL-UP SIGNAL SENT

All round-3 PRs are up. The all-up signal (which gates the Bannon sweep's final web-upgrade→main merge) was sent to the parent with the #574 merge entry. Remaining open items do NOT gate the signal: #166 merge (awaiting parent go-ahead), #544 port question (unanswered), Drive uploads (blocked — Mars decision).

## Repo heads (last observed 2026-11-24 ~17:10 EST — re-check at push time)
- Bannon `muse/wrestling-arcade`: `d9814567ede0` (after #574 merge)
- Bannon `muse/web-upgrade`: `d572784cff` (unchanged through the fight/move + handoff-docs lanes)
- Bannon main: `9ebfa7b3c5` (last observed ~13:22 EST — the sweep merges actively; re-check)
- western-heart main: `9872b4715a` (after #1858 merge)
- Rate: 4,197 remaining at ~17:10 EST 2026-11-24

## Round 2 — COMPLETE
All lanes landed + merged. Arcade merges (coordinator): #496, #499, #500, #503, #508, #520 (4,831 clips), #525 (9,933 VPW2). Web-upgrade merges (sweep): #490, #491, #493, #495, #507, #509, #515. WH merges (coordinator): #1854, #1814 (44,191 files, KoC2 raw archive). Drive-completion lane: 2K26-source transfer verified (9,319 objects / 326,721,001,798 B).

## Round 3 — COMPLETE (GitHub)
### Merged to arcade (coordinator)
- #526 fight/move v13 → `2ab266b4662f` · #527 fight/move v14 → `14f9b18a7e75`
- #532 VM remainder (158 files) → `5a614e0df5e4`
- #533 hidden H1 (30 files) → `d9a4359c23e4`
- #538 images-arcade (70) → `cced49ccbe` · #541 spaces (325) → `d2f127dca6`
- #544 PC-4 preview-clips tools (380) → `4c182554f5`
- #556 PS2-REC (5 files) → `ba29a16a30`
- #574 handoff docs (34 files) → `d9814567ede0`

### Merged to western-heart main (coordinator)
- #1855 urban-reign (1,695) → `a130bdf460` · #1857 converted/ (19,999) → `a1f53dc625` · #1858 aki-n64 (27,174) → `9872b4715a`

### With the Bannon sweep — 10 open web-upgrade PRs (all open + mergeable at last check ~22:0x EST 2026-11-24)
- #528 mechanics spec (1) · #529 retarget-4022 (4) · #535 arena rebrand (53) · #539 images-webup (35) · #545 fight-move evidence (39) · #553 port images (70) · #555 port spaces (325) · #567 brand-kit round-2 delta (31) · #571 Lane A conversion (7,461) · #573 B2 retarget batch (645)

### Handoff docs (landed, `docs/handoffs/round2-round3/` on arcade)
`ROUND-3-INDEX.md` (30 groups, 129,640 files program total), `HELD-ITEMS.md`, `DECISIONS.md`, `DRIVE-STATE.md`, `OPEN-QUESTIONS.md`, `PR-INVENTORY.md`, plus `drive-manifests/` (U2/U4/U5/U6/U7) and `drive-evidence/` (23 files). Workdir copies: `lane-handoffs-round3/`.

## Still open
1. **#166** (wrestling-arcade→main) — scoped (`lane-scope-166/SCOPE-166.md`): 20,571 files / 2,380 MB vs true merge-base, 99.9% arcade-only, ONE conflict (README union). Recommended plan (reported to parent, awaiting go-ahead): manual Data-API merge commit, merge LAST — handoff docs (#574) now ride along with it. Do NOT act without parent go-ahead.
2. **#544 port question** — should PC-4 (tools/preview-clips/) be ported to web-upgrade like #538/#541? Asked, unanswered.
3. **Drive uploads — BLOCKED.** Two attempts (2026-11-24) both stopped on the shared rclone OAuth client's per-minute quota, which FLAPS (a passing gate flipped within 2 min). Do NOT re-attempt on the shared client. Realistic path: dedicated OAuth client (needs Mars's sign-in — a Mars decision). Resume kit ready in `lane-drive-round3/` (idempotent driver, 7 jobs U1–U7, ~13.86 GiB). Never delete sources until verified on Drive AND Mars says so.
4. **Other Mars/parent decisions** (see `docs/handoffs/round2-round3/OPEN-QUESTIONS.md`): 94 GB FitGirl zeros, 12,561 post-transfer files, mirror-flip ruling, Morpheme (Bannon half), Toukon ROMs (Bannon half).

## Hard rules (standing)
- Data API only (`~/workspace/disk-clear/api_push.py` + PAT from `~/workspace/mpersona-scaffold/.env`, never printed). Never the MCP connector; no approval cards. Pushes SEQUENTIAL. Check `/rate_limit` DIRECTLY before big runs; keep a 700-call floor. Batch ≤ ~3 MB escaped. Resume with `--blob-state` + `--resume`. Exec sessions SIGTERM at ~5 min — resumable runs only.
- A 429 / rate-limit 403 is a HARD STOP for that provider in this attempt: no retry, no sleep-and-retry, no alternate endpoint, no subagent re-run.
- New branches only; no force-push/rebase/deletions; no touching other agents' branches. Re-check base heads at push time. Verify every file on origin by blob SHA (subtree method for big PRs — PR files endpoint caps at 3,000). A timed-out/failed call SOMETIMES RAN ANYWAY — verify state before any retry.
- Arcade PRs: verify + merge after the coverage rule (failing checks a subset of 695868bd7f's 9). Web-upgrade PRs: open, verify, HAND to the sweep — never self-merge. Never merge a DRAFT or SKIP/HOLD PR. WH main PRs need the instruction-gate body (6 sections; simulate with the repo's `instruction_gate.py` first).
- SECRETS NEVER LAND: no `.env`, keys/tokens/PATs, `~/.ssh`, credentials, `.git` metadata. A share URL with a key fragment counts as access-credential-equivalent (mega-breezus.log — HOLD-SECRET).
- Arcade half only. Do NOT touch `~/workspace/bannon-*` workdirs or re-land Bannon-side work.

## Tools / scripts
- `gh_check.py` (rate/heads/PRs), `pr_check.py <owner/repo> <num>` (PR state + checks — latest run per name governs), `merge_pr2.py <n>` (Bannon merges), `merge_pr.py <repo> <n>` (any-repo merges), `~/workspace/disk-clear/api_push.py` (the Data API pusher; carries the PC-3/PC-1/PC-2 settle+retry patches — do NOT re-patch).
- Lane workdirs: `lane-*` (see LANDING-LOG.md); surveys: `survey/` + `survey/round3/`; incoming handoffs: `handoffs/`.
