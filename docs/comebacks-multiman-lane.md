# Comebacks + Multi-Man — lane report (Bannon)

Date: 2026-11-22. Repo: `mhvnsnt/Bannon` (private). Base: `muse/web-upgrade`.
Head cited at draft time: `eb352e4` (re-verify on the VM before landing).
Branch (proposed): `muse/comebacks-multiman-wiring` vs `muse/web-upgrade`.
Status: **DRAFT PREPARATION ONLY — nothing pushed, nothing appended,
nothing run in a browser, no clip extracted, no GLB converted.**

## What this lane did (2026-11-22, this workspace)

- Web research: WWE 2K Comeback / Payback history (2K14–2K26), fan
  complaints, and multi-man match rules (Triple Threat → WarGames).
  Sources in §1, all URLs verbatim from search results.
- Read `~/workspace/bannon-wiring-weapons-cages-mitb/BANNON_MATCH_ENGINES.html`
  first and **extended it instead of duplicating it**: the new brick
  takes `BANNON_MATCH_ENGINES` as a dependency-injected handle and
  REFUSES when it is absent, rather than re-implementing roster /
  entry-queue / object-win logic.
- Drafted, in `~/workspace/bannon-comebacks-multiman/`:
  `BANNON_COMEBACKS_MULTIMAN.html` (comeback state machine, momentum,
  live multi-man runner, AI targeting, camera director, interference /
  run-ins, free-form double-teams + team OMGs), this file, `CHECKPOINT.md`.
- Verified: `node --check` clean on the extracted script of both
  bricks; headless self-test **27/27 PASS** (harness in §6). One real
  bug found and fixed by the harness: `comebackStart` did not reset
  `beatStartedAt`, so a re-earned comeback's first beat false-failed
  on the stale timestamp.

## 1. Research — what 2K did, with sources

### 1a. Comeback: from skill to Payback slot

| Era | System | How it worked |
|---|---|---|
| 2K14 | OMG Moments debut | Scenario finishers; Comeback not yet a named system |
| 2K15–2K20 | Comeback **Skill** | When severely damaged (red health) a prompt flashes; press Square+X (PS) / X+A (Xbox) in 2K20, grapple to start, then a 2–3 button-prompt mini-game. Fan Favorite ability stretched the window: LVL 1 = 16 s, LVL 2 = 20 s, LVL 3 = 25 s |
| 2K19–2K20 | **Payback** introduced | Meter fills as you take damage; Level 1 minor + Level 2 major, one of each assigned; activate R2+Triangle / RT+Y |
| 2K22 | Payback cut down | **ONE Payback slot**, single level, smaller list, **once per match**, costs 2 bars of Special meter. Abilities / Skills / OMG Moments removed as assignable systems |
| 2K24 | Payback partly restored | **Two Paybacks equipped**, switch with D-pad down; some need a Finisher stock. **Run-In and Blackout still gated to 1v1 matches only.** Comeback survives only as one Payback among ~15, competing for the slot |

Sources (verbatim):
- https://www.thegamer.com/wwe-2k20-how-to-perform-special-actions-omg-moments/
- https://www.thesmackdownhotel.com/news/wwe2k20/wwe-2k20-all-skills-omg-moments-full-list-and-how-to-perform-them
- https://www.thesmackdownhotel.com/news/wwe2k20/wwe-2k20-abilities-payback-guide-full-list-and-how-to-perform-them
- https://www.gameshedge.com/wwe-2k20-abilities-guide/
- https://frondtech.com/how-to-perform-paybacks-in-wwe-2k22/
- https://progameguides.com/wwe/best-paybacks-and-how-to-use-them-in-wwe-2k24/
- https://www.thesmackdownhotel.com/news/wwe2k22/wwe-2k22-what-happened-to-abilities-skills-omg-moments
- https://www.thesmackdownhotel.com/news/wwe2k23/wwe-2k23-all-omg-moments-how-to-perform-them
- https://gamefaqs.gamespot.com/boards/222741-wwe-2k18/75963472 (red-health trigger, Triangle prompt, timed window)

### 1b. What fans complain about

- The 1-slot / once-per-match Payback (2K22) is the core complaint:
  a comeback mechanic you can only equip one of and only use once is
  not a comeback system, it is a consumable.
- 2K20's new Paybacks were called "cartoonishly ridiculous" (liquid-
  metal Austin, ghoul hands from the floor) — fans wanted realistic
  comeback techniques, not supernatural gimmicks.
  Source: https://www.svg.com/172489/the-real-reasons-wwe-2k20-bombed/
- OMG Moments / team OMGs removed as a named system in 2K22; most
  survived only as regular moves or for all superstars. Backstage
  OMGs were cut outright. Fans keep asking for OMGs back.
  Source: https://www.thesmackdownhotel.com/news/wwe2k22/wwe-2k22-what-happened-to-abilities-skills-omg-moments
- 2K24's Run-In Payback is still 1v1-only, and Blackout too — the
  exact 1v1-gating this lane removes in Bannon.
  Source: https://progameguides.com/wwe/best-paybacks-and-how-to-use-them-in-wwe-2k24/
- Wider sentiment (Universe-mode thread, 2K24): years of copy-paste
  updates since 2K22, "lack of innovation since THQ-era SmackDown vs
  Raw" — the bar Bannon has to clear is the THQ era, not 2K22.
  Source: https://www.instagram.com/p/DDxH079OTog/ (comment summary)

### 1c. Multi-man match rules (televised + 2K)

| Match | Roster / live | Win | Entry / elimination rules |
|---|---|---|---|
| Triple Threat | 3 / 3 | First fall, pin/sub | FFA, no tags; anyone can break up a pin |
| Fatal 4-Way | 4 / 4 | First fall, pin/sub | FFA |
| 5-Way / 6-Way / 8-Way | 5–8 / all | First fall, pin/sub | FFA (2K26 lists all three) |
| Battle Royal | 4–8 / all | Last standing | Over-the-top only, both feet on floor; apron save |
| Royal Rumble | 10 / 20 / 30 | Last standing | 2 start, new entrant every 90 s (2K22–24 default); over-the-top; apron save; elimination mini-game (button-mash → one-button prompt; up to 3 can gang-eliminate; corner hoist eliminations) |
| Elimination Chamber | 6 (7-man: 3 start) | Elimination, pin/sub | 2 start, 4 in pods, released at 5-min intervals (TV; 3–4 min variants used); pin/sub in-ring only since 2010/2012; no DQ, no count-out; last remaining wins |
| WarGames | 3v3 / 4v4 (2 rings) | First fall, pin/sub — only after ALL entered ("Match Beyond") | 1v1 start 5 min, advantage team enters at 5:00 → 2v1, then alternating every 2–3 min; 2K23 default interval 90 s, customizable 30 s–5 min in 30 s steps; team advantage randomizable or assigned; escape = team DQ; 2K23 also allows throwing an opponent off the cage |
| Gauntlet (2K24 new) | 4–30 | Elimination variants | Persistent fighter, damage carry-over; Gauntlet / Eliminator / Turmoil variants |
| Tornado Tag | 2v2 / 3v3 / 3-way / 4-way | First fall, pin/sub | ALL members legal at once, no tags; count-out disabled |
| Handicap | 1v2 / 1v3 / 2v3 (+ Tornado) | First fall, pin/sub | One side outnumbered; tag or tornado |
| Tag (2v2 / 3v3 / 4v4) | 2–8 / 1 legal per team | First fall, pin/sub | Tags; DQ / count-out in two-team contests |

Sources (verbatim):
- https://www.thegamer.com/wwe-2k26-all-match-types-explained/
- https://www.thesmackdownhotel.com/wwe2k23/match-types/
- https://www.thesmackdownhotel.com/news/wwe2k24/wwe-2k24-match-types-list-weapons-custom-rules?page_comment=2
- https://en.wikipedia.org/wiki/Elimination_Chamber
- http://www.wwe.com/shows/eliminationchamber/2010/exclusives/chamberrules
- https://newsroom-anz.2k.com/news/wwe-2k23-ringside-report-1-showcases-wargames
- https://www.si.com/wrestling/2019/11/23/wwe-nxt-takeover-wargames-match-card-rules-start-time
- https://en.wikipedia.org/wiki/NXT_WarGames
- https://www.dazn.com/en-US/news/wrestling/the-wargames-match-what-are-the-rules-match-history-past-winners-use-in-wwe-wcw-nwa-tna-aew/1ngeni1u2kl3g1qsb11pq3e7xk
- https://wwe2k.fandom.com/wiki/Royal_Rumble_(match_type)
- https://downloaderbaba.com/blog/how-to-eliminate-someone-in-wwe-2k23-royal-rumble-and-secure-your-spot&/

### 1d. Tag double-teams + team OMGs (2K20 → 2K23)

- Teamwork ability (2K20): double-team moves + tag finishers deal
  +12% / +17% / +26% damage (LVL 1/2/3).
- Double Finisher: finish two people at once; 2K20 required 2
  finishers stored, 2K23 requires 1.
- Triple Powerbomb 1/2 (The Shield): powerbomb with the help of two
  allies, incl. a top-rope variant.
- Unicorn Stampede (New Day): continuously stomp a cornered opponent
  in a tag match.
- Kendo-Assisted Yes! Lock, Multiple Attitude Adjustments, and other
  named OMGs survived 2K22 as regular moves.
- Source: https://www.thesmackdownhotel.com/news/wwe2k23/wwe-2k23-all-omg-moments-how-to-perform-them
  and https://www.gameshedge.com/wwe-2k20-abilities-guide/

## 2. Design — Bannon versions

### 2a. Comeback as a full system, not a 1-slot Payback

| Decision | Bannon rule | Why (vs 2K) |
|---|---|---|
| Equip | No slot. Every fighter has a comeback meter, always | 2K22's 1-slot is the complaint |
| Earn | Meter fills from damage TAKEN (0.55/pt, BANNON DESIGN) | Same trigger feel as 2K's red-health prompt, but visible and fair |
| Arm | Meter full AND health ≤ 40% (BANNON DESIGN) | No cheap comeback while still healthy |
| Sequence | 3 prompt beats, 1.6 s window each (BANNON DESIGN); prompts come from the fighter's authored comeback sequence in their moveset | 2K20 used 2–3 prompts; Bannon fixes 3 and makes the sequence per-fighter |
| Fail | Wrong prompt / expired window → meter drops to 25, 12 s cooldown | Failure costs, but does not end the mechanic for the match |
| Interrupt | Any ACTIVE fighter except the comeback fighter can interrupt by striking them mid-sequence; the sequence target can also reverse on beat 2+ | The multi-man rule 2K never had to write (its Comeback lived in 1v1) |
| Interrupt cost | Meter wiped to 0, 20 s cooldown; interrupter is recorded | Hard counter, credited on HUD/commentary |
| Payoff | +25% damage for 12 s, stamina refilled, +1 finisher stock | The momentum swing, not a cartoon superpower |
| Re-earn | After cooldown, the meter can fill again — NO once-per-match cap | The anti-2K point, tested in the harness |
| Hot tag | Partner tagged in with a full meter is instantly READY for 8 s, no health gate | The classic hot-tag pop |
| Rumble/Chamber/WarGames | Comebacks allowed in ALL types; a comeback does NOT block over-the-top elimination | No match-type lock-outs (a Payback-slot behaviour) |

Momentum is a SEPARATE meter: earned by DEALING damage (0.35/pt)
+ crowd pops (+10), decays 1.5/s idle; ≥ 80 = "on fire" (+10%
damage). Comeback payoff spikes momentum to 100. Comeback = earned
by taking damage; momentum = earned by dealing it. They must never
be conflated in the HUD.

### 2b. Multi-man engine

| Area | Bannon rule |
|---|---|
| Roster/live cap | Prove 4 live first (AKI cap, per engines brick), then 8, then 30 (Rumble). Config table `MATCH_CONFIGS` in the brick: 16 presets |
| Entry queue | Reuses `engines.createEntryQueue` — Rumble (timed), Chamber (pods), WarGames (alternating teams, TeamAdvantage decides first entry), Gauntlet (persistent fighter, damage carry-over). `intervalSec` is REQUIRED; refused when null (2K26 EntranceInterval, pending decode) |
| Pin/sub in multi-man | Pin attempt → 3-count ticks; ANY active fighter except attacker/victim can break it up. Sub attempt → escape meter; third-party strike breaks the hold. First-fall ends the match; elimination mode removes the victim and continues |
| Elimination order | ONE path (`recordElimination`): order log first, then `engines.eliminate`. The log is the source of truth for who eliminated whom, in what order, how, and when |
| Legal man | FFA: all legal. Tag: one legal per team (`engines.tagIn`). Tornado: all legal, no tags. Handicap: tag or tornado per config |
| AI targeting | Weighted pick — nearest (30), weakest (25), aggressor (20), grudge (25), legal-man bonus (15), anti-pile-on penalty (−20 per extra attacker already on them), long-down penalty (−10). Own team NEVER targeted. No hard-coded "attack the player" — the player is one weight among others |
| Camera | Pure-logic focus director: CUT on pin count 2+, finisher, comeback payoff, elimination, entrant arrival (3 s hold), run-in. Otherwise frame the latest action (victim + aggressor) |
| Simultaneous pins | First pin to reach 3 wins; a second pin in progress is abandoned when the match ends. If two pins hit 3 on the same tick, the earlier `atSec` wins (caller passes tick order) |
| LMS multi-man | `multi-man-lms` config exists but REFUSES until `lmsCountTo` is decoded — no invented 10-count |

### 2c. Interference / run-ins

| Decision | Bannon rule | Vs 2K |
|---|---|---|
| Gating | Run-ins work in ANY match size | 2K Run-In Payback is 1v1-only |
| Trigger | Ally at ≤ 25% health, or grudge / title-match trigger | — |
| Status | Interferer is NON-LEGAL: can attack, cannot win, cannot be pinned | — |
| Counter | Ref ejection only once SPOTTED; unspotted ejection fails | Keep-the-ref-busy is the counter-play |
| Manager | Distraction = ref-blind window (6 s BANNON DESIGN): DQ-risk moves (low blow, weapon, outside attack) do not fire while blind; recorded as "unseen". Does NOT stop pin breakups | — |
| DQ | `dqEnabled` config flag, default OFF for multi-man (2K multi-man runs no-DQ by default) | — |

### 2d. Double-teams + team OMGs

| Move | Participants | Victim state | Cost (finisher stock each) |
|---|---|---|---|
| Free-form double-team | 2 allies | any (both adjacent, ≤ 2.0 m BANNON DESIGN) | 0 — it is a SYSTEM, not a fixed move list |
| Double Finisher | 2 | standing-or-down | 1 |
| Triple Powerbomb | 3 | standing | 1 |
| Corner Stampede | 2 | cornered | 0, 6 s duration |
| Double-team suplex | 2 | standing | 0 — needs J_Opponent paired clip (gap C-4) |

Alliance = same team, or a declared temporary alliance in FFA
(`match.tempAlliances`). The brick validates counts, alliance, and
stock, and returns the cost — the live engine deducts it.

## 3. Files written

`~/workspace/bannon-comebacks-multiman/`:
- `BANNON_COMEBACKS_MULTIMAN.html` — the brick (see header comment
  for the full contract). Exposes `window.BANNON_COMEBACKS_MULTIMAN`.
- `comebacks-multiman-lane.md` — this file.
- `CHECKPOINT.md` — VM landing checklist.

The brick depends on `BANNON_MATCH_ENGINES.html` (weapons/cages/MITB
lane) and does not re-implement it. Live-match proof still needs the
playMatch tick hook (fighters `{id, team, health, down}`, positions
`{x, z, zone}`, pin/sub resolver, per-tick calls) — until then SIM
mode only, same as the engines brick.

## 4. Gaps — clip gaps, decode gaps, wiring gaps

### Clip gaps (need 2K26 clips / J_Opponent paired moves)

| ID | Gap | What is needed |
|---|---|---|
| C-1 | Authored comeback sequences | Per-fighter comeback sequence (2–3 beats) from 2K26 moveset data. Brick flags `genericSequence:true` when none is supplied — the gap is visible, not hidden |
| C-2 | Rumble elimination clips | Over-top-rope throw, apron-save catch, corner-hoist elimination, gang-elimination (up to 3 attackers) |
| C-3 | Chamber / WarGames entry clips | Pod-door release + enter; WarGames cage-door entry; shark-cage release (3-team variant) |
| C-4 | Paired double-team clips | J_Opponent paired moves: Double Finisher, Triple Powerbomb (incl. top-rope variant), Corner Stampede, double-team suplex. Owner direction stands: paired moves via J_Opponent; dive-clip gap (poseDive procedural, Frog Splash data-only) and submission-clip gap (no poseHold/poseSub) are still open and also block full double-team coverage |
| C-5 | Run-in / interference clips | Run-in entrance sprint, ref-ejection walk-off, manager-distraction animation |
| C-6 | Comeback payoff presentation | Crowd-pop / momentum-surge reaction clip; hot-tag tag-in burst |

Clip inventory context (from the task + memory): 99 clips landed /
4,829 in banks per this task's brief; memory records 97 clips landed
(26 motions, 71.1 MB) and 169 decoded from an earlier lane — **the
97-vs-99 counts disagree; reconcile on the VM** before citing either
in a PR. 932 verified moves. Only the chop (clip 4662, 'Reach -
Chop') is live in a match. No comeback, Rumble-elimination,
double-team, or run-in clip is landed yet — all of C-1…C-6 are open.

### Decode gaps (2K26 values — refused, not invented)

| Value | Where it blocks | Source file |
|---|---|---|
| EntranceInterval (Rumble / Chamber / WarGames) | `createLiveMatch` refuses queue skins when null | MatchCreatorTables.jsfb (73,280 B, bf02, Tier 0, Batch A1) |
| TeamAdvantage (WarGames first entry) | WarGames queue refuses when null | Same |
| LMS count (10-count value) | `multi-man-lms` config refuses when null | Same |
| Time limits / count-out values | Match configs carry them as null until decoded | Same |
| Stable/TeamsTable (tag-team definitions) | AI grudge weights + temp-alliance defaults want real team data | Stable/TeamsTable.jsfb (Batch A1) |

### Wiring gaps

- Live playMatch tick hook does not exist yet (1v1 only, ring kit +
  chop clip 4662). The brick is SIM-only until the hook lands.
- No live multi-man cap proven yet: 4 → 8 → 30 staging is the plan,
  none of it is live.
- Comeback HUD (meter, READY prompt, beat prompts, interrupt credit)
  is not designed — the brick returns state; the UI is a separate
  build.
- Owner calls still open from prior lanes that touch this one: which
  PropsSet corner is 'stage side' (arena work, not this lane); the
  2K26 EntranceInterval default the owner wants if the decode slips
  (do NOT guess — ask, or ship with the refuse).

## 5. Wiring steps (VM / browser / owner-gated)

Branch → PR → merge, CHECKPOINT.md first, no force, no direct main
pushes, add-only. Base `muse/web-upgrade`, head `eb352e4` (re-verify).

```bash
git checkout muse/web-upgrade && git pull --ff-only
git checkout -b muse/comebacks-multiman-wiring muse/web-upgrade
# CHECKPOINT.md first (update in the same PR when state changes).
# Copy this lane's BANNON_COMEBACKS_MULTIMAN.html to
# tools/bricks-2k26/BANNON_COMEBACKS_MULTIMAN.html (new file, add-only).
# It MUST land in the same PR as (or after) BANNON_MATCH_ENGINES.html —
# it requires window.BANNON_MATCH_ENGINES at load; landing it alone
# leaves every constructor refusing.
# No GLBs in this lane, so no deploy-tree dir additions are needed for
# the brick itself. IF clip GLBs / paired-move data land with it, add
# their dirs to BOTH deploy lists in the same PR:
#   tools/hosting/build_deploy_tree.py WHOLE_DIRS += <dir>
#   scripts/bundle_apk_assets.cjs whole-dir list += <dir>
# Append (Batch A3 pattern): tools/bricks-2k26/append_bricks.py +
# append_bricks_modes.py + append_bricks_creation.py, deploy-tree check
# in BOTH lists, fresh phone_play census, save report.json.
git add <brick> <CHECKPOINT.md>
git commit -m "comebacks+multiman: comeback state machine + live multi-man runner on BANNON_MATCH_ENGINES"
git push origin muse/comebacks-multiman-wiring   # then open PR vs muse/web-upgrade
```

Verification gates (a batch is done only when merged AND appended
AND phone-verified):
1. Brick proof: `node --check` on the extracted script; self-test
   27/27 green (harness in §6).
2. Live-match proof: hosted build http://132.145.194.139/bannon/BANNON_v150.html
   — first a 4-way (Fatal 4-Way) with a comeback + a pin breakup,
   then an 8-way, then a 30-man Rumble.
3. `phone_play` census + `report.json` (baseline 617,185 tris /
   77 skinned / 75 shader programs, Wave 5 — re-census after landing).

VM-only / blocked here (same as the prior lane): no `gh` auth, no
clone of the private repo, no `/data/2k`, no `.jsfb` in this workspace;
no browser for any logged-in pull. Do NOT claim merged/live.

## 6. Verification — how the 27/27 was run

```bash
python3 - <<'EOF'
import re
for src, out in [
  ('/home/hatch/workspace/bannon-wiring-weapons-cages-mitb/BANNON_MATCH_ENGINES.html','/tmp/engines.js'),
  ('/home/hatch/workspace/bannon-comebacks-multiman/BANNON_COMEBACKS_MULTIMAN.html','/tmp/comebacks.js'),
]:
    s=open(src).read()
    open(out,'w').write(re.search(r'<script>(.*?)</script>', s, re.S).group(1))
EOF
node --check /tmp/engines.js && node --check /tmp/comebacks.js
cat > /tmp/harness.js <<'EOF'
const fs=require('fs');
global.window={};
eval(fs.readFileSync('/tmp/engines.js','utf8'));
eval(fs.readFileSync('/tmp/comebacks.js','utf8'));
const r=global.window.BANNON_COMEBACKS_MULTIMAN.selfTest();
console.log(r.lines.join('\n'));
console.log('PASS '+r.pass+' FAIL '+r.fail);
process.exit(r.fail?1:0);
EOF
node /tmp/harness.js   # PASS 27 FAIL 0
```

What the harness covers: 4-way creation + FFA legality; meter fill
from damage; ready at ≤ 40% health; generic-sequence flagging; beat
advance; third-party interrupt + interrupter credit + meter wipe;
cooldown expiry → re-earn (the anti-2K check); full 3-beat sequence
→ payoff (+1 finisher stock); pin breakup by a third party; broken
pin not resolving; first-fall pin win; Chamber creation with a
decoded interval; elimination-order logging; Rumble refusing without
EntranceInterval; AI target pick (nearest + weakest, never own team);
free-form double-team; Double Finisher cost (1 stock each) and
refusal without stock; run-in firing in a TAG match (not 1v1-gated);
ref ejection failing unspotted and succeeding spotted; camera cut on
elimination.

Bug found by the harness and fixed in the brick: `comebackStart`
did not reset `beatStartedAt`, so a re-earned comeback's first beat
false-failed against the stale timestamp from the prior sequence.

## 7. Rules carried forward

- Extract first, build only what is genuinely NOT in the 2K26 files.
- No invented rule values — `need()` refusals stay until the decode.
- BANNON DESIGN values are Bannon's own tuning, labelled as such,
  never presented as 2K values.
- Do not copy Def Jam / AKI / Tekken / VPW2-decomp code or assets.
- A batch counts as done only when merged AND appended AND phone-verified.
