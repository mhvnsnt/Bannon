# Run 8 findings — ATTACKS VERIFIED (2026-11-21 ~19:10 UTC)

## Run 8 (menu 47.3s, select 53.6s, fight 68.7s, fps 0.86, 0 page errors)
Short run: boot -> fight -> rollup re-check -> LIGHT x2 + HEAVY x2 -> forensics.

### ATTACKS LAND (follow-up #5 verified)
| Attack | startAttack | registerHit | Damage | P2 hp | P2 state |
|---|---|---|---|---|---|
| LIGHT (FIRE JAB) | ok:true | — (reversed, 11% roll) | 0 | 9000->9000 | walk |
| LIGHT2 (FIRE JAB) | ok:true | YES (dist 1.00, dot 1.00) | 148.4 | 9000->8929 | stumble |
| HEAVY (LEO CROSS) | ok:true | YES (dist 0.77, dot 1.00) | 300 | 8929->8785 | stumble |
| HEAVY2 (LEO CROSS) | ok:true | — (reversed, 11% roll) | 0 | 8785->8785 | idle |

2 of 4 landed. The two reversals are the single intended 11% roll each (2/4 is
unlucky variance, p~5%, not a block — the marker clears between attacks, proven
by heavy2 being reversed after heavy landed with the same move object).
Screenshots atk-light2-mid.png (jab arm extended) + atk-heavy-mid.png (cross
connecting on VIPER's head) show the attacks playing + connecting.

### Also in run 8
- ROLLUP-CHECK PASSED again (P1 idle 20s, hp 10000) — follow-up #4 holds after #5.
- FORENSICS: 2 live fighters, 2 roots in scene, 0 procedural meshes (bmesh 0/0),
  center-top element is the game canvas, giantText hits are the known false
  positives (announce lower-third "REVERSAL!", menu logo, menu icons — all hidden
  or small during the fight).

## LANE COMPLETE — all defects fixed, deployed, verified (runs 2-8)
PR #241, branch muse/v2-playtest-fixes, head 727926ed0a9d (5 commits: base +
4 follow-ups). Deployed live at /var/www/bannon-v2/ (all fixes present).
Evidence: vm-run1/ … vm-run8/evidence/ (screenshots + video + reports).
