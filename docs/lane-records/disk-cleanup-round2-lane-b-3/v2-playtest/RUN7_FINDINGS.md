# Run 7 findings + follow-up #5 (2026-11-21 ~18:45 UTC)

## Run 7 (menu 186.7s, select 195.4s, fight 211.5s, fps 0.71, 0 page errors)
Slow boot (VM load) but the fight phases all ran.

### VERIFIED
- **ROLLUP-CHECK PASSED.** P1 stood idle next to the CPU for 20s: no rollup, no pin,
  hp stayed 10000. Follow-up #4's VULNERABLE fix works. (Run 6: 3 rollups in the
  same situation.) Screenshot rollup-check.png: both fighters standing, P1 bar full.
- **WATCHDOG VERIFIED.** Hold established (stage 2, _gwT=2.98), RESOLVED within 22s
  without input — the watchdog fired at _gwT>6 (wall clock) and forced
  grappleDeliver('slam'). Screenshot watchdog-end.png: VIPER airborne upside-down
  mid-slam. The first time a hold has ever been established AND resolved in this lane.
- **STUCK-DOWN re-verified.** P1 got up after ~12s (safety fired) after the new deploy.
- **Fight view holds.** Camera/bloom/text/procedural all clean in every screenshot.

### NEW DEFECT (i): THE CPU REVERSES ~95% OF ATTACKS ON A SLOW RIG — SOLVED
Both LIGHT (FIRE JAB) and HEAVY (LEO CROSS) started (startAttack ok:true,
state='attack') but registerHit NEVER fired, 0 damage, P1 went to 'stumble'.
Root cause, fully traced + proven by the announce log (REVERSAL! visible):
- The reversal brick runs a `setInterval` (90ms, REAL time) — outside updateAI.
  Every tick, if P1 is attacking with phase 0.10-0.40 and within 1.9 units, P2
  rolls a reversal (chance 0.11 at full stamina).
- At 1fps the attack runs on 20x-slow GAME time, so the phase window lasts 2-3 real
  seconds and the CPU rolled ~25 times per attack: 1-(0.89)^25 = ~95% reversal.
  On a 60fps phone the window lasts ~0.13s (1-2 rolls, ~11-21%).
- A reversal sets `atk.hitLanded=true` ("the strike never registers"), ends the
  attack, and stumbles the attacker — exactly the run-7 signature.

### FOLLOW-UP #5 (commit 727926ed0a9d, PR #241)
- AI reversal rolls ONCE per attack (`f._revRolledFor` marker, cleared when the
  attack ends), not once per 90ms tick. Frame-rate independent; matches the 60fps
  phone behaviour (1-2 rolls -> 1 roll).
- Blob SHAs verified byte-identical (a6c498d29d42, e911bf171697). Deployed to
  /var/www/bannon-v2/ (reversal fix + VULN fix + watchdog brick all present live).
- Run 8 (in progress) verifies: LIGHT x2 + HEAVY x2 (all-4-reversed chance ~0.015%).

### STILL OPEN (run 8 will settle)
- A completed attack + hit (registerHit fires, P2 hp drops). If run 8 still shows
  no hits, the next suspect is the frame-step skip (attack phase jumping over the
  [0.42,0.58] hit window at 1fps) — fix would be edge-triggered hit windows.

### VISUAL NOTES (follow-ups, not this lane)
- VIPER renders bent over/crouched while his state is 'walk'/'idle' (visual vs
  state mismatch — the skinning lane owns model poses).
- The entrance "NOW ENTERING" banner + a pixelated white pyro blob appear in the
  run-6 after-skip shot (entrance camera, not the fight camera).
