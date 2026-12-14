# RESEARCH EVERY BLOCKER, THEN APPLY IT — boss law 2026-12-14

Applies to: **every agent, every repo, every game** — Muse (main chat,
side chats, subagents, crons), Claude Duet / Savi, and any other agent
working the boss's projects. Companion rules: `LOOK_FIX_PROVE_RULE.md`
(look, fix, prove on screen), do-it-right-first-time, no footnote
confessions, no sitting notes, no taps, no nerd questions.

## The rule (boss's order, plain words)

> **Every issue, blocker, or shortfall gets researched, the top
> industry-standard free 2026 way to beat it gets found, and that way
> gets applied automatically — in the same motion. Stop repeating the
> same blocker back to the boss.**

A blocker is not a report. A blocker is a work order the agent gives
itself. "Blocked / can't / waiting / honest note / not done yet" is
never the end of a message; it is the start of the research-and-apply
loop below. The boss hears about a blocker only in one of these forms:

1. **Solved:** "Hit X, researched it, applied Y, here is the proof."
2. **Being worked:** "Hit X, researching/applying Y now, proof next" —
   said once, with work already moving, not repeated turn after turn.
3. **Needs a boss-only call** (the only true escalations): it costs
   real money, it needs a tap/passkey/code from him, it is
   irreversible (e.g. rewriting repo history), or it is a real game
   decision (what leads, what it looks/plays like, characters, modes,
   money). Even then: state it once, plainly, with the researched
   options and a recommendation — never as a bare "can't."

Everything else — missing tool, missing decoder, machine too small,
repo too big, format unknown, library missing, service limit, build
failing — is agent work, not a boss question. Industry-standard
practice already answers almost all of it; find that answer and do it.

## The workflow (every blocker, every time)

1. **Name it exactly.** One line: what fails, evidence (error text,
   file/count/size, screenshot), what it stops. Vague blockers ("RAM
   issues", "tool missing") are not named yet — pin the number/name.
2. **Search our own house first.** The repos, handoffs, audits, and
   docs already hold tools, chunk sets, and prior fixes (e.g. 60 real
   2K weapons sat unpacked while a placeholder shipped). Check there
   before the open internet; never re-buy or re-build what we own.
3. **Research the free 2026 way.** Live research, not memory: official
   docs, the tool's own repo/releases/issues, current free-tier terms
   with dates. Prefer, in order: (a) the proven industry-standard tool
   the pros use for this exact job, free/open-source; (b) a free tier
   of the standard service, verified on its own page today; (c) a
   maintained community tool with recent releases. A candidate named
   from memory is **unverified** until its source, license, last
   release, and fit for our exact format/platform are checked.
4. **Shortlist 2–3, compare on paper.** Cost ($0 required — anything
   with a real price stops and goes to the boss), license, maintained
   in 2026 or not, headless/CLI/automatable, runs where we run
   (Actions / VM / browser lane), size/RAM/disk limits, exact-format
   fit. Pick the top one; keep the runner-up named for step 7.
5. **Smoke-test the smallest unit.** One file, one model, one clip,
   one batch — never the whole pile first. Verify output counts/hashes
   against the source (source-floor rule: counts in == counts out).
6. **Apply automatically, same motion.** Wire the winner into the
   pipeline (workflow, script, handoff step) so it runs without the
   boss and without a tap. Pin version + hash of any vendored tool.
   No approval-seeking for free, reversible, in-scope steps.
7. **If it fails, loop — don't report-and-stop.** Failure of candidate
   #1 automatically starts candidate #2, then a fresh research pass
   with what was learned. Each loop must change something real (new
   tool, new route, new evidence); re-running the same failing step
   and re-reporting it is banned.
8. **Prove it.** Per look-fix-prove: screenshot for state, video for
   motion, counts/hashes/logs for pipelines. "Tool installed" and
   "script ran" are pre-proof, labeled as such.
9. **Record it so it is never repeated.** Log in the handoff/ledger:
   blocker → researched options → chosen way → proof → date. The next
   agent reads the log instead of re-discovering or re-reporting it.
   A blocker may be mentioned again only with a new fact, a new
   attempt, or its proof — never as the same note twice.

### Handoff / report format for any blocker

```
BLOCKER: <one line, with evidence/numbers>
RESEARCHED: <2–3 free 2026 options, source + date checked, why each fits/fails>
APPLIED: <the chosen way, already running/wired, or boss-only call needed + options>
PROOF: <screenshot/video/counts/hash, or exact proof step in flight>
NEXT IF IT FAILS: <named runner-up route, starts automatically>
```

A report that says "blocked" without RESEARCHED + APPLIED lines is
unfinished work, not a status update — finish the loop before sending.

### Banned patterns

- Repeating the same blocker/shortfall across turns, chats, or agents
  without new research or a new attempt between mentions.
- "Honest note / honest limit / not done yet" left sitting (boss law
  2026-12-14): identified = worked, automatically, same motion.
- Naming a tool/service from memory as the answer without verifying
  it exists, is free, is maintained, and fits the exact job.
- Paid route presented as the only route when a free standard route
  was never researched. Paid anything = boss call, with the free
  options shown beside it.
- Asking the boss plumbing questions (hosting, runners, formats,
  tools) that industry standard already answers. Decide, apply, report
  the playable/visible result in plain words.
- Substituting a placeholder/homebrew workaround while the real
  standard tool sits unresearched. Substitutes are labeled SUBSTITUTE
  in the headline and still get the research loop.

## Worked example 1 — the .pac decoder (Bannon entrances/moves)

**Blocker (named exactly):** ~1,100 `.pac` entrance/move files cannot
be decoded; no decoder is vendored in the repo, so
`workflows/pac-decode.yml` fails loud by design
(`EXTRACTION_WIRING_PLAN.md` P2). Candidates on file — CakeTools,
rePac, PacEditor — are **unverified**: nobody has checked source,
license, maintenance, or whether they decode this exact `.pac`
variant.

**Research (the loop, not a note):**
1. Our house first: search Bannon/Bannon-play/XXXSL/Western Heart for
   any already-vendored decoder, prior decode output, or format notes.
2. Verify each candidate on its own source: official repo/page,
   license, last release/commit date, CLI/headless mode, Linux/Actions
   support, which games/`.pac` variants it actually opens.
3. Widen the search if all three fail verification: current 2026
   community tooling for WWE 2K `.pac` (modding forums/repos), generic
   archive/container tools if the format is a known container, and
   format-spec write-ups that would let a small decoder be built on a
   proven base instead of from scratch.
4. Compare 2–3 verified options on the step-4 table; $0 and
   automatable in Actions win.

**Apply:** smoke-test ONE `.pac` (one entrance): decode, check output
counts/files against the archive listing, wire the winner pinned by
version+hash into `pac-decode.yml`, then run the pile in batches with
`.bk2`/`.wem` transcode attached to the same record. Proof = decoded
entrance playing in game (video), not a green workflow alone.

**If it fails:** next candidate starts automatically; the failure
evidence (exact error, format variant bytes/header) goes in the log
and sharpens the next research pass. The boss is not re-told "no
decoder" — he is told "entrances decoded, here is one playing," or
given a boss-only call only if every free route is proven exhausted
with the research log attached.

## Worked example 2 — the big machine (disk / RAM / runner limits)

**Blocker (named exactly, three faces of one blocker):** Overgrowth
extraction needs ~16 GB disk vs ~14 GB standard runner
(`EXTRACTION_WIRING_PLAN.md` P4); Bannon is ~101.58 GB verified, too
big for smooth pushes (LOOK_FIX_PROVE P2); model exports stall when
VM RAM is low (XXXSL export queue). "Machine too small" repeated as a
status is banned — it is a routing problem with standard free answers.

**Research (verify each live, prices/terms change):**
1. **Shrink the job to fit the free machine:** streaming extraction
   (list first, pull only needed sets), split/chunk pattern already
   proven in XXXSL (`source_chunks/` + MANIFEST + byte-verify),
   batching clips/models, slim/sibling-repo plan for Bannon
   (`SLIM_BANNON_PLAN.md`, no history rewrite without boss yes).
2. **Free bigger machines, checked on the provider's own page today:**
   GitHub Actions on public repos (boss authorized public 2026-12-14
   for Actions smoothness), self-hosted runner on hardware we already
   have, Oracle Always Free Ampere A1 class instance (the free
   equal-or-better route already on file), other always-free tiers —
   each verified for current CPU/RAM/disk, $0 terms, and no-tap setup
   before being claimed as the route.
3. **Schedule around the limit:** RAM-window pattern already proven
   (cron that runs one unit when free RAM clears a threshold, silent
   otherwise) — generalize it instead of waiting and re-reporting.

**Apply:** pick per job — census/extract in Actions, chunk-and-verify
for bulk, RAM-window cron for exports, sibling repos for the playable
pack — wire it, run the smallest unit, prove with counts/hashes and
the playable result. **If it fails:** next route automatically (e.g.
streaming list → chunked batches → self-hosted), logged each time.
Paid bigger machine = boss call only after the free routes are
researched, tried, and shown with numbers.

## Where this rule must land (landing checklist)

Local master: `~/workspace/bannon-pack/RESEARCH_EVERY_BLOCKER_RULE.md`
(this file). Landing = the rule text (or a short form + link to the
full file) present in each repo's `AGENTS.md` **and** its current
handoff doc, verified by reading it back from the repo after landing.
Repo writes go through the already-signed-in browser route (no taps,
no connector tap-spam); verify each target path exists first — if a
repo has no `AGENTS.md`/handoff yet, create it with this rule at the
top rather than skipping the repo. Local copies are deleted only
after the repo copy verifies (disk-sweep law).

| # | Repo | Land in | Also | Done when |
|---|---|---|---|---|
| 1 | `mhvnsnt/Bannon` | `AGENTS.md` (root; create if absent) | current handoff doc + `RESEARCH_EVERY_BLOCKER_RULE.md` full copy beside `LOOK_FIX_PROVE_RULE.md` landing | read back from repo; handoff names the rule |
| 2 | `mhvnsnt/Bannon-play` | `AGENTS.md` (root; create if absent) | `README.md` rules section + full copy of this file | read back; live site still loads (no pack breakage) |
| 3 | `mhvnsnt/XXXSL` | `AGENTS.md` (root; create if absent) | `AGENT_COMMS.md` (multi-agent log) + current handoff; full copy in repo docs | read back; next agent handoff cites it |
| 4 | `mhvnsnt/Breakbones-hall-of-meat` | `AGENTS.md` (root; create if absent) | `HANDOFF` doc (refresh owed) + full copy in repo docs | read back; phone build still live |
| 5 | Western Heart repo *(slug to confirm in signed-in browser/connector before landing — do not guess it)* | `AGENTS.md` (root; create if absent) | living handoff `docs/handoffs/WH-STATE-2026-12-04.md` (or its successor) + full copy in `docs/` | read back; enforcement/law pack untouched except additions |
| 6 | Workspace (all Muse agents) | `~/AGENTS.md` — short-form section under Working relationship | this master file stays in `~/workspace/bannon-pack/` until repo copies verify | parent lane lands it; every new agent reads it on start |
| 7 | Claude Duet / Savi | `HANDOFF_CLAUDE_DUET_20261214.md` (appended 2026-12-14, this lane) | same handoff re-landed in Bannon + Bannon-play with the rule section intact | Duet/Savi handoff read-back shows the section |

Landing order: 6 + 7 first (agents obey it immediately, before any
repo write), then 1–5 in one browser batch per repo. Each landing is
add-only: no deletions, no history rewrite, named read-back after
commit. Until a repo landing verifies, agents working that repo
follow this local master copy — the rule is in force now, not when
the paperwork finishes.
