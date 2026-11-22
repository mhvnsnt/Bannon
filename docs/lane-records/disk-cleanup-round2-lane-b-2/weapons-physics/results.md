PASS  module loads and exposes API
PASS  playerAttack wrapped once
PASS  diveImpact wrapped once
PASS  gate: NOT_ON_LADDER on the ground
PASS  gate: NOT_ON_TOP on the rungs
PASS  gate: LADDER_LEANED
PASS  gate: NO_FINISHER without bank or momentum
PASS  gate: ON_LADDER when opp shares the ladder
PASS  gate: DIVE when opp prone in range
PASS  gate: TARGET_OUT_OF_RANGE when opp prone 5m away
PASS  gate: NO_TARGET when opp standing off-ladder
PASS  gate: ATTACKER_BUSY when ragdolled
PASS  gate: signature OK at 60 momentum
PASS  gate: NO_SIGNATURE at 40 momentum
PASS  gate: full momentum counts as a finisher
PASS  exec A: returns true
PASS  exec A: bank spent (1->0)
PASS  exec A: momentum zeroed
PASS  exec A: opp knocked OFF the ladder
PASS  exec A: opp triggerKnockdown called
PASS  exec A: finisher damage 325 (100-power + 1.25 height)
PASS  exec A: attacker stays on top
PASS  exec A: announces RKO for Drake Vane
PASS  exec B: returns true
PASS  exec B: bank spent
PASS  exec B: startDive called with SWANTON (from Swanton Bomb finisher)
PASS  exec B: attacker leaves the ladder
PASS  exec B: flag set pre-impact
PASS  exec B: impact applies dive damage + finisher top-up (2 applyDamage calls)
PASS  exec B: dive damage 280.8
PASS  exec B: top-up 140.4 (+50%)
PASS  exec B: flag consumed at impact
PASS  exec B: next normal dive has no top-up (1 call)
PASS  miss: flag set after trigger
PASS  miss: diveCrash clears the flag
PASS  miss: finisher still spent (bank 0)
PASS  sig: executes
PASS  sig: momentum 60->10
PASS  sig: banks a finisher (0->1)
PASS  sig: announces as signature
PASS  hook: MOD+special on ladder top runs ladder finisher, original NOT called
PASS  hook: MOD+special on the ground delegates to original
PASS  hook: special WITHOUT mod delegates (no ladder finisher)
PASS  hook: MOD+jab on ladder top runs ladder signature
PASS  install: second load does not re-wrap playerAttack
PASS  safety: loads without throwing in a bare context
PASS  names: Drake Vane -> RKO
PASS  names: Boulder -> ROCK BOTTOM
PASS  names: dive type SWANTON for Swanton finisher
PASS  names: default dive SPLASH, default finisher LADDER SLAM
PASS  names: assign() override works

51 passed, 0 failed
