# 8-file field-diff — local v2 (pre-pin) vs repo @ 91df67d142 (post-pin #433)

Verdict: SKIP all 8 — local has NO field the repo lacks in any file;
the repo is strictly newer (built 2026-11-21 vs local 2026-11-20, more slots,
post-pin re-fill values). Landing them would REGRESS PR #433.

## moveset-creator/app/data/roster.json
only_in_repo=0 only_in_local=0 changed=20
  CHANGED: $.meta.built '2026-11-20' vs '2026-11-21'
  CHANGED: $.meta.counts.clip_linked_slots 34929 vs 34924
  CHANGED: $.meta.counts.moves_in_movesets 68113 vs 68306
  CHANGED: $.meta.counts.slots_filled 55410 vs 55438
  CHANGED: $.meta.counts.slots_max 276 vs 279
  CHANGED: $.meta.source 'moveset-fill (fill_movesets.py) run #4: phase 1 slot-correctness fix + phase 2 system slots, 209 wrestlers at 249-276/3

## moveset-creator/app/data/wrestlers/akira.json
only_in_repo=5 only_in_local=0 changed=24
  REPO-ONLY: $.slots.150
  REPO-ONLY: $.slots.151
  REPO-ONLY: $.slots.292
  REPO-ONLY: $.slots.293
  REPO-ONLY: $.slots.294
  CHANGED: $.slots.112 '2k26_2k26_foot_choke_1' vs '2k26_drifter_stomps'
  CHANGED: $.slots.113 '2k26_alley_oop_bomb' vs '2k26_alley_oop_2'
  CHANGED: $.slots.116 '2k26_2k26_superplex_1' vs '2k26_avalanche_hurricanrana_1'
  CHANGED: $.slots.119 '2k26_avalanche_side_slam' vs '2k26_avalanche_german_suplex_1'
  CHANGED: $.slots.122 '2k26_head_punch_1' vs '2k26_right_kick_to_leg'
  CHANGED: $.slots.123 '2k26_2k26_axe_bomber' vs '2k26_rope_assisted_stomp'

## moveset-creator/app/data/wrestlers/d-lo-brown.json
only_in_repo=3 only_in_local=0 changed=26
  REPO-ONLY: $.slots.292
  REPO-ONLY: $.slots.293
  REPO-ONLY: $.slots.294
  CHANGED: $.slots.110 '2k26_rebound_suplex' vs '2k26_2k26_eye_rake_6'
  CHANGED: $.slots.113 '2k26_alley_oop_bomb' vs '2k26_corner_choke_1'
  CHANGED: $.slots.117 '2k26_2k26_superplex_2' vs '2k26_avalanche_back_body_drop'
  CHANGED: $.slots.118 '2k26_2k26_tornado_bomb' vs '2k26_back_superplex_2'
  CHANGED: $.slots.123 '2k26_2k26_axe_bomber' vs '2k26_psych_out_rebound_lariat'
  CHANGED: $.slots.124 '2k26_running_high_knee_2' vs '2k26_rope_clothesline'

## moveset-creator/app/data/wrestlers/great-muta.json
only_in_repo=3 only_in_local=0 changed=22
  REPO-ONLY: $.slots.292
  REPO-ONLY: $.slots.293
  REPO-ONLY: $.slots.294
  CHANGED: $.slots.110 '2k26_rebound_suplex' vs '2k26_2k26_eye_rake_6'
  CHANGED: $.slots.113 '2k26_alley_oop_bomb' vs '2k26_corner_choke_1'
  CHANGED: $.slots.116 '2k26_2k26_superplex_1' vs '2k26_avalanche_hurricanrana_1'
  CHANGED: $.slots.119 '2k26_avalanche_side_slam' vs '2k26_back_superplex_2'
  CHANGED: $.slots.122 '2k26_head_punch_1' vs '2k26_right_kick_to_leg'
  CHANGED: $.slots.123 '2k26_2k26_axe_bomber' vs '2k26_psych_out_rebound_lariat'

## moveset-creator/app/data/wrestlers/jamal.json
only_in_repo=4 only_in_local=0 changed=25
  REPO-ONLY: $.slots.292
  REPO-ONLY: $.slots.293
  REPO-ONLY: $.slots.294
  REPO-ONLY: $.slots.42
  CHANGED: $.slots.111 '2k26_2k26_tornado_ddt_2' vs '2k26_2k26_eye_rake_6'
  CHANGED: $.slots.113 '2k26_alley_oop_bomb' vs '2k26_alley_oop_2'
  CHANGED: $.slots.116 '2k26_2k26_superplex_1' vs '2k26_avalanche_shove'
  CHANGED: $.slots.118 '2k26_2k26_tornado_bomb' vs '2k26_avalanche_german_suplex_1'
  CHANGED: $.slots.120 '2k26_2k26_foot_choke_2' vs '2k26_rapid_knee_lifts'
  CHANGED: $.slots.123 '2k26_2k26_axe_bomber' vs '2k26_rope_assisted_stomp'

## moveset-creator/app/data/wrestlers/keiji-mutoh.json
only_in_repo=3 only_in_local=0 changed=21
  REPO-ONLY: $.slots.292
  REPO-ONLY: $.slots.293
  REPO-ONLY: $.slots.294
  CHANGED: $.slots.110 '2k26_rebound_suplex' vs '2k26_2k26_eye_rake_6'
  CHANGED: $.slots.113 '2k26_alley_oop_bomb' vs '2k26_corner_choke_1'
  CHANGED: $.slots.116 '2k26_2k26_superplex_1' vs '2k26_avalanche_hurricanrana_1'
  CHANGED: $.slots.119 '2k26_avalanche_side_slam' vs '2k26_back_superplex_2'
  CHANGED: $.slots.122 '2k26_head_punch_1' vs '2k26_right_kick_to_leg'
  CHANGED: $.slots.123 '2k26_2k26_axe_bomber' vs '2k26_psych_out_rebound_lariat'

## moveset-creator/app/data/wrestlers/shinsuke-nakamura.json
only_in_repo=6 only_in_local=0 changed=25
  REPO-ONLY: $.slots.292
  REPO-ONLY: $.slots.293
  REPO-ONLY: $.slots.294
  REPO-ONLY: $.slots.42
  REPO-ONLY: $.slots.43
  REPO-ONLY: $.slots.44
  CHANGED: $.slots.110 '2k26_rebound_suplex' vs '2k26_2k26_eye_rake_6'
  CHANGED: $.slots.112 '2k26_2k26_foot_choke_1' vs '2k26_strong_style_stomp'
  CHANGED: $.slots.113 '2k26_alley_oop_bomb' vs '2k26_corner_choke_1'
  CHANGED: $.slots.116 '2k26_2k26_superplex_1' vs '2k26_top_rope_snapmare'
  CHANGED: $.slots.118 '2k26_2k26_tornado_bomb' vs '2k26_avalanche_german_suplex_1'
  CHANGED: $.slots.119 '2k26_avalanche_side_slam' vs '2k26_avalanche_half_half_suplex'

## moveset-creator/app/data/wrestlers/vader.json
only_in_repo=4 only_in_local=0 changed=29
  REPO-ONLY: $.slots.292
  REPO-ONLY: $.slots.293
  REPO-ONLY: $.slots.294
  REPO-ONLY: $.slots.42
  CHANGED: $.slots.111 '2k26_2k26_tornado_ddt_2' vs '2k26_2k26_snake_eyes_2'
  CHANGED: $.slots.113 '2k26_alley_oop_bomb' vs '2k26_alley_oop_2'
  CHANGED: $.slots.117 '2k26_2k26_superplex_2' vs '2k26_avalanche_samoan_drop_1'
  CHANGED: $.slots.120 '2k26_2k26_foot_choke_2' vs '2k26_rapid_knee_lifts'
  CHANGED: $.slots.124 '2k26_running_high_knee_2' vs '2k26_rope_clothesline'
  CHANGED: $.slots.125 '2k26_rope_hung_suplex' vs '2k26_2k26_apron_powerbomb'
