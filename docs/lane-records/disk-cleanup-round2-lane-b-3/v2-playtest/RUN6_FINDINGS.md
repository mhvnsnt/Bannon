# Run 6 findings + follow-up #4 (2026-11-21 ~18:00 UTC)

## Run 6 (menu 61.4s, select 68.8s, fight 84.2s, fps 0.73, 0 page errors)

### VERIFIED
- **Downed-fighter safety WORKS (3x).** P1 injected 'down'/ragdoll=false/hp>0: got up at ~14s
  (downT 3.5 -> 7.2 -> getup). Also fired twice more during the watchdog wait
  (downT 2.3 -> 4.3 -> 6.4 -> getup). Wall-clock accumulator confirmed.
- **Attack path WORKS.** startAttack called with the right moves (FIRE JAB, LEO CROSS);
  refused only because P1 was in 'getup' (a legitimate guard). A completed attack +
  hit is still unproven — P1 was never standing when a tap landed.
- **Fight view holds.** Camera high/clear, bloom fixed, no giant text, no procedural
  in all 6 fight screenshots read (atk-light/heavy-mid, watchdog-end, stuckdown-end,
  fight-end). P1's health bar correctly tracks the damage.
- **Getup completes** (P1 reached 'idle' at watchdog-wait-16s) — just slow at 1fps
  (~40-60 real seconds; the dt clamp stretches the ~2s game-time getup).

### NEW DEFECT (h): THE CPU ROLLS P1 UP FOR MERELY STANDING NEAR IT — SOLVED
P1 took ~8500 damage 3x in run 6, each time crashing to exactly hp=112.5, with an
EMPTY applyDamage log. Root cause, fully traced:
1. `BANNON_PINS` runs its own `setInterval` (33ms, real time) — OUTSIDE updateAI, so
   the run-6 AI disable (P2.updateAI = no-op) did not stop it.
2. Its `VULNERABLE` regex included `idle` and `walk`. Whenever the CPU was within
   ROLLUP_REACH (1.30) of a standing idle player, the roll-up fired within seconds
   (chance 0.10 x dt x 6 per 33ms tick).
3. The roll-up sets the victim 'down' and starts a pin. The pin's 3-count sets
   `victim.hp = 0` DIRECTLY (line ~19728) — bypassing applyDamage (hence the empty
   DMGLOG) and bypassing the KO check (no per-frame KO check exists), so the match
   NEVER ENDED. P1 just lay at 0hp and regenerated (REGEN_RATE 0.045 x MAX_HP,
   +112.5/probe, capped at 55%).
4. The cycle repeated: get up -> rolled up again -> hp=0 -> regen -> get up.

### FOLLOW-UP #4 (commit 09350f8aaeac, PR #241)
- VULNERABLE: `idle`/`walk`/`running`/`rebound` REMOVED. Roll-ups now need a genuinely
  hurt opponent (stagger/stun/groggy/dazed/winded only).
- Pin 3-count now declares the winner on the same 1600ms delayed path every other KO
  uses (`if (!victim._koTriggered){ victim._koTriggered=true; setTimeout(...declareWinner(attacker),1600); }`).
- Blob SHAs verified byte-identical (49a110d22cc0, de9c325141e2). Deployed to
  /var/www/bannon-v2/ (VULN fix + pin-KO fix + watchdog brick all present live).
- NOTE: the commit message is wrong (landing script reused follow-up #3's message).
  Code is correct; clarified in PR comment
  https://github.com/mhvnsnt/Bannon/pull/241#issuecomment-7067183046. Not amended
  per repo law (no amend of pushed work).
- OUT OF SCOPE (same bug class, not touched): the SUBMISSION tapout also sets hp=0
  without declaring a winner (line ~19564). Follow-up for a later commit.

### STILL OPEN (run 7 will settle)
- Completed attack + hit (P1 standing, LIGHT/HEAVY -> registerHit -> P2 hp drops).
- Watchdog firing on a real hold (_gwT climbs to 6, hold breaks).
- Rollup regression: P1 idle next to the CPU for 20s, no rollup, hp stays 10000.
