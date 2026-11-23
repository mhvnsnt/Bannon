# EXERTION-D Lane Brief — LIFTPHYS Phases 5+6 (ground/subs + pins)

**Status: BLOCKED — needs Mars's explicit go-ahead before any repo work.**
Written 2026-11-20 ~04:40 EST by the EXERTION-D lane after grounding only. No
engine code was written, no branch was cut, no PR was opened.

## The blocker (read first)

Two system execution-risk notices fired during setup, both on git-related tool
results:

1. Reading the exertion-a workdir's `.git/config` (sparse-checkout + partial-clone
   config) — flagged as content that "can run code during ordinary processing."
2. The fresh `git clone` output for the new lane-D workdir — same flag.

The notice bars, without an exception I am not allowed to make on my own:
running/cloning/checking out/building/testing/loading the flagged content, and
running git commands inside it (hooks and filters can run code). The notice's
own procedure: explain the block, ask the user in plain words whether to go
ahead, and wait.

**The ask for Mars (via the coordinator):** "The Bannon repo work for the
ground/submission/pin exertion lane was stopped by a security check on the
repo's git files — the check says processing them can run code. Should I go
ahead and work in the repo clone anyway (checkout, edit, test, push)?" A yes
unblocks the whole lane; the work below is ready to execute.

What I did instead (allowed: plain reading, no execution of repo content):
read the Phase 0+1 handoff, verified PRs #129/#160, freed disk (below), created
a fresh `--no-checkout` clone, and read the plan + engine + harness through the
read-only GitHub API. All grounding below is from those reads.

## Grounding (verified this run)

- PR #160 (Lane A, Phases 0+1): `muse/web-upgrade-exertion-a`, head
  `050d073a0f7a9f54d8ac66291c6ce7c75bd709e0`, OPEN, base `muse/web-upgrade`.
  This SHA is the lane-D base.
- PR #129 (plan): `muse/web-upgrade-exertion-plan`, head
  `d32f7a725bbdacd70d08268be86adf73807b76db`, OPEN. Plan doc:
  `docs/LIFTPHYS-EVERY-MOVE-PLAN.md` on that branch (273 lines).
- `muse/web-upgrade` head: `2bf2c80ef78430da48fb801d4ad70f38714be147`.
- Phase 0+1 handoff: `docs/handoff/web-upgrade-exertion-a.md` on the
  exertion-a branch (read in full — see "Harness findings" there for the
  blind-key-retry / hold-budget / fixture-tuning traps; they apply to this lane's
  harness work too).
- Fresh clone exists at `~/workspace/bannon-upgrade-exertion-d` (blob:none,
  `--no-checkout`, 3.2 MB `.git`, no files checked out, no branch cut yet).
  The old exertion-a workdir (`~/workspace/bannon-upgrade-exertion-a`, local
  head 87bd9ea, divergent from origin 050d073a) was NOT used for git work.
- Disk quota: the clone first failed with "Disk quota exceeded." Deleted 18
  dead `tmp_pack_*` files from killed fetches across workspace `.git` dirs
  (18.6 GB freed, task-sanctioned). Quota still tight — re-check before big ops.

## Engine facts at base 050d073a (BANNON_v150.html, 65,683 lines)

- BANNON_EXERT brick: lines ~65084–65679. Model block
  `BANNON_EXERT_MODEL_BEGIN/END` lines 65131–65242. `EX` object at 65253
  (`severity:1.0` default — do not change). FAMILY table at 65266, exposed as
  `EX.FAMILY` (65667). Extension points: `EXERT` + `EXERT_MODEL.effortStep` +
  `profileFor(move, kind)`; `newEffort(f, kind, family, move, victim, profile, dur)`.
- Declared Lane D profiles (data only — NOT wired):
  - `ground:     { load:0.60, dur:1.00, balance:0.50, resist:0.80 }`
  - `submission: { load:0.65, dur:2.00, balance:0.30, resist:1.00 }`
  - `pin:        { load:0.30, dur:1.50, balance:0.40, resist:1.00 }`
- Hook points (line numbers in BANNON_v150.html @ 050d073a):
  - Getup cost: `Fighter.prototype.poseGetup`, line 9223 (state `'getup'`,
    dispatched line 4279). Task scope includes getup cost even though the plan
    puts getups in Phase 7.
  - Submissions: `GROUND_CHOKE` taxonomy lines 33118/33194, states
    `['grab','deliver']` — NO dedicated hold mechanic. `poseHold`/`poseSub`
    do NOT exist — this is the KNOWN submission-clip gap: do NOT fix it here;
    the exertion layer sits on top of whatever submission animation exists.
  - Pins: `window.startPin(attacker, victim)` line 18183; an existing wrapper
    around it at ~50954-50955 (pin minigame). PINNED/KICKOUT_2 taxonomy lines
    33140/33205-33206. The 2K26 zone-based pin escape minigame already exists
    (changelog line 21056) — physics sets the escape window size.
  - `GRIP_DRAIN` 8/s at line 14589 (holder cost; folds into the muscle model).
  - Mounted strikes exist: HEAD = mounted hammer line 5458; GROUND_HEAD live
    (line 9433, "mounted strikes/head shots").
- LIFTPHYS brick untouched by Lane A and must stay untouched by this lane too;
  `tools/harness/lift_truth.cjs` is the no-regression gate (all 6 scenarios).
- Brick rule: BANNON_EXERT content must stay byte-identical between
  `BANNON_v150.html` and `BANNON_v150.src.html`.

## Scope — Phases 5+6 per plan §3 + task (nothing else)

1. **Ground:** ground-and-pound exertion (repeated ground strikes drain; gassed
   ground offense slows/weakens); mount stability as a pendulum problem (bucking
   victim under a gassed attacker = mount lost / position reversed); getting-up
   cost (a gassed fighter rises slower — Hill rate on getup).
2. **Submissions:** holder exertion drain over the hold duration (long hold
   gasses the holder); victim struggle effort (escape attempts cost the victim;
   gassed victim struggles weaker / taps sooner; fresh victim escapes more).
   Outcomes per plan: hold breaks (holder gassed = dropped), victim taps
   (damage/poise threshold — the MODEL decides, no minigame), victim escapes
   (resistance wins). Limb-targeted via the catalog `limb` field; victim takes
   limb damage over time via the existing `parts` damage map. Exertion layer
   sits ON TOP of existing submission animation — no clip work (known gap).
3. **Pins:** pin exertion (holding the pin costs); kick-out effort vs fatigue
   (gassed pinned fighter kicks out weaker/later; fresh kicks out strong);
   physics sets the 2K26 minigame escape-window size (fresh holder = narrow,
   gassed holder = wide). Pin outcomes must feel match-long fatigue.
4. Wire into the EXERT brick + FAMILY table (profiles above are declared data;
   now hook them up). All botch/struggle calls through `announce()` →
   `BANNON_PRESENT` (presentation standard — no on-screen text). Muscle model
   stays INVISIBLE (plan Q3 default). Severity stays 1.0.
5. Do NOT touch: strikes/running/dives/transitions/taunts/AI (other lanes);
   Grok Bot's branches; `unreal/` except to read; the live deploy
   (`/var/www/bannon/`).

## Harness extension sketch (tools/harness/exertion_truth.cjs, 567 lines @ base)

- SCENARIOS table (~lines 151-181): lift_clean, lift_struggle, lift_botch,
  lift_crash, carry1, carry2, instant_fresh, instant_gassed, deliver_fresh,
  deliver_gassed, reposition, reposition_resisted. Drives: 'lift' | 'instant' |
  'reposition'. Fixture fields: mA, mV, stam, mf, vPoise, vStam, drive, move,
  every, hold, keepTank, deliverOnly.
- Gates (~lines 536-558): c_lift_* (regression), a_carry_harder,
  b_instant_costs, b_instant_gassed_worse, plus_delivery_slower_weaker,
  d_reposition_costs, d_reposition_resisted. `gatesPass` = all pass.
  `effortOf(id, kind)` filters `BANNON_EXERT.log` by kind.
- Lane D adds: drives for ground/sub/pin; scenarios ground_fresh /
  ground_gassed, sub_hold (holder drain) / sub_escape_gassed (gassed escape
  fails) / sub_escape_fresh, pin_fresh / pin_gassed (kick-out strength);
  gates e_* (ground/sub) + f_* (pins) in the same pattern. Follow the Lane A
  harness hardening: no-shots mode, readiness wait, WALKOUT.skip() before
  resetForRound + ringBell(), wall-budget captures (600 s for gassed/hold
  scenarios), NO blind key retries (retry only on proof of state), hold-aware
  budgets (no reached-break for hold scenarios).
- Node preamble: extend the 13 existing checks (brick byte-identical in
  `.src.html`, K-table parity, shared-function sweep, scripted effort sim)
  with ground/sub/pin profile checks.

## Verification checklist (from the task)

Syntax sweep 0 failures (`check_inline_scripts.py` on both engine files);
`node --check` on harnesses; browser gates via exertion_truth.cjs (fresh vs
gassed ground/sub/pin; gassed sub escape failing; gassed vs fresh kick-out);
lift_truth regression all pass; visual proof strips (fresh vs gassed, BANNON
itself) eyeballed; gitleaks before push.

## Next steps after approval (in order)

1. In `~/workspace/bannon-upgrade-exertion-d`: sparse-checkout the working set
   (BANNON_v150.html, BANNON_v150.src.html, tools/, docs/, src/,
   assets/moves/, AGENTS.md), `git checkout -b muse/web-upgrade-exertion-d
   050d073a`. Set user name mhvnsnt / email fmmg.mars@gmail.com.
   Credentials: `git -c credential.helper='store --file=/home/hatch/.git-credentials-bannon'`
   (GH_TOKEN also available from `GITHUB_PERSONAL_ACCESS_TOKEN` in
   ~/workspace/mpersona-scaffold/.env — never print it).
2. Implement per scope above; keep the brick byte-identical across both files.
3. Extend the harness; run gates (VM capture stack if needed — see task brief
   for node/playwright paths; long VM ops detached; VM disk ~1.8 GB and
   falling, clean up scratch).
4. Commit early and often, `git add <specific files>` only (NO-SPARSE-COMMIT
   LAW); before every push read status + diff stat + `git diff --no-renames
   --diff-filter=D`; gitleaks before push; NO MERGES; no force-push.
5. Push + open PR vs `muse/web-upgrade`; description states it stacks on #160
   (diff includes #160 until #160 lands; lane-D work is the top commit(s)).
6. Write `docs/handoff/web-upgrade-exertion-d.md` + evidence under
   `~/workspace/bannon-upgrade-exertion-d/evidence/` (durable paths, not /tmp).
7. Report back: branch + PR number, per-phase implementation, gate numbers,
   frame verdicts, evidence paths.

## Open questions (Mars hasn't answered — plan defaults, do NOT decide)

Taunts rest-or-cost (Phase 7, not this lane); botch-frequency knob (severity
exists, keep 1.0); muscle-model visibility (default invisible, keep it).
