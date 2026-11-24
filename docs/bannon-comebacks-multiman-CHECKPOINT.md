# CHECKPOINT — comebacks + multi-man wiring (DRAFT)

Date: 2026-11-22. Repo: `mhvnsnt/Bannon` (private). Base: `muse/web-upgrade`.
Head cited at draft time: `eb352e4` (re-verify on the VM before landing).
Branch (proposed): `muse/comebacks-multiman-wiring` vs `muse/web-upgrade`.
Status: **DRAFT PREPARATION ONLY — nothing pushed, nothing appended,
nothing run in a browser, no clip extracted.**

## What this lane did (2026-11-22, this workspace)

- Web research: 2K Comeback / Payback history (2K14–2K26), fan
  complaints, multi-man rules (Triple Threat → WarGames). Sources in
  the lane record §1.
- Drafted, in `~/workspace/bannon-comebacks-multiman/`:
  `BANNON_COMEBACKS_MULTIMAN.html`, `comebacks-multiman-lane.md`,
  this file.
- Verified: `node --check` clean on both bricks' extracted scripts;
  headless self-test **27/27 PASS**. One real bug found and fixed by
  the harness (`comebackStart` stale `beatStartedAt`).

## What is NOT done (VM / browser / owner-gated)

- [ ] Tier 0 decode (MatchCreatorTables 73,280 B — EntranceInterval,
      TeamAdvantage, LMS count, time limits) — VM-only, Batch A1.
- [ ] Land `BANNON_COMEBACKS_MULTIMAN.html` to
      `tools/bricks-2k26/` in PR `muse/comebacks-multiman-wiring` —
      same PR as or after `BANNON_MATCH_ENGINES.html` (it requires it).
- [ ] Live playMatch tick hook (multi-man) — the brick is SIM-only
      until the hook lands.
- [ ] Clip gaps C-1…C-6 (comeback sequences, Rumble eliminations,
      Chamber/WarGames entries, J_Opponent paired double-teams,
      run-in clips, payoff presentation) — no clip landed yet.
- [ ] Comeback HUD (meter, READY prompt, beat prompts, interrupt
      credit) — separate build, not in this brick.
- [ ] Live proof: Fatal 4-Way → 8-way → 30-man Rumble on the hosted
      build, then `phone_play` census + `report.json`.
- [ ] Reconcile clip counts: task brief says 99 landed, memory says
      97 landed (26 motions, 71.1 MB) — confirm on the VM before
      citing either in a PR.

## Rules carried forward

- Extract first, build only what is genuinely NOT in the 2K26 files.
- No invented rule values — refusals stay until the decode.
- BANNON DESIGN values are Bannon's own tuning, labelled as such.
- Do not copy Def Jam / AKI / Tekken / VPW2-decomp code or assets.
- A batch counts as done only when merged AND appended AND phone-verified.
