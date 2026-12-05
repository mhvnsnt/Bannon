# STEER V2 — Kishin transform: ALWAYS available + start-as-Kishin (Mars ~16:33–16:35, coordinator ~16:44 EST)

EXTENDS the v1 steer (STEER-KISHIN-TRANSFORM.md). Mars's full design:

1. **ALWAYS AVAILABLE from ANY Jushin attire** — Kishin is always underneath, to be torn from underneath. The character-specific action (2K26 system; input to be verified from the 2K26 files, Mars recalls LT + down — do NOT take his recall as the spec) triggers the transform from ANY Jushin attire, not just a specific one.
2. **TEAR-OFF ANIMATION** — the gap lane builds the transformation animation (ripping/tearing the clothes off to reveal Kishin) for all his attires; YOU wire it into the transform: play the animation, THEN swap model + moveset to the brutal/brawler variant.
3. **START-AS-KISHIN** — the player can also choose to START the match as Kishin directly (enter-as-Kishin = an attire choice at select).
4. **Presentation follows real wrestling per appearance:** mid-match tear-off where that's what happened ('96 vs Muta, '12 vs TAICHI); enter-as-Kishin where that's what happened ('06 vs Hido announced in advance, '19 vs Suzuki).

Four Kishin attires total (gap lane builds): '96 (all-white entrance attire, long hair, tribal chest paint, green mist + spike), '06 (blood-tears face), '19 (BALD, red/white tights + white boots, spike, white fur collar), '12 (silver full-body suit + demon mask, silver/red trim, black bat chest emblem).

References: ~/workspace/kishin-references/REFERENCES.md.

The v1 requirements still stand: verify the exact input from the 2K26 files; build the action system as a GENERAL system (other characters get their own actions through it later); coordinate with lane (a) (state machine + movesets — read its workdir first, don't fork it); checkpoint as you go (daemon restarts every ~25 min today).
