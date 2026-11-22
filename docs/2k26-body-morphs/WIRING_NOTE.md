# WIRING NOTE — Melissa Kennedy's Chyna build → PR #262 follow-up

**Status: PENDING — apply after PR #262 (muse/wave3e-huntb) and PR #268
(muse/body-morph-unlock) have BOTH merged.** This note lives on #268;
do NOT apply it to #262's branch while either PR is still open (the
merge coordinator owns the sequencing).

## The change

On PR #262's branch, `STEPHANIE_MCMAHON`'s `default_model` in
`src/data/model_sources.json` should point at the new morphed GLB:

```
default_model:
  FROM  assets/models/2k26/.../stephanie_mcmahon_raw_2002.glb
        (whatever path #262 lands for the RAW 2002 model)
  TO    assets/models/2k26/melissa_kennedy/melissa_kennedy_chyna_build.glb
```

That GLB is Melissa Kennedy's new default: Stephanie McMahon RAW 2002
body-morphed 70% toward Chyna's build (`Body_Chyna` @ 0.7, face/hair/
outfit/height stay Stephanie's). It lands on #268 with the brick preset
`melissa_kennedy_chyna_build` → `Body_Chyna` @ 0.7, so the engine
drives the morph automatically once the model URL is the default.

## Already wired on #268 (do not duplicate)

- `MELISSA_KENNEDY`'s `default_model` in `src/data/model_sources.json`
  → the chyna-build GLB (this PR).
- `MELISSA_KENNEDY` in `CHAR_MODEL_DEFAULTS`
  (`BANNON_v150.html` / `BANNON_v150.src.html`) → the chyna-build GLB
  (this PR).
- Attires on #268: ring1 = Chyna Build (new default), ring2 = the
  50/50 blend (kept as an option), entrance1 = hairswap (unchanged).

## FLAG — confirm before applying to STEPHANIE_MCMAHON

Mars's ruling (2026-11-21 ~19:01) is that **Melissa** carries the
Chyna build while Stephanie and Chyna stay their own characters. If
`STEPHANIE_MCMAHON` on #262 is Stephanie-as-herself (a separate roster
entry from `MELISSA_KENNEDY`), pointing her default at the morphed GLB
would give Stephanie-as-herself a Chyna build — which contradicts the
ruling. In that case do NOT apply this change to her: her default stays
the unmorphed RAW 2002 model, and `MELISSA_KENNEDY` (already wired on
#268) is the entry that carries the build.

Apply the change to `STEPHANIE_MCMAHON` ONLY if the coordinator
confirms that entry IS the Melissa slot filed under Stephanie's real
name (i.e. the two entries are the same roster character and #262's
key is the one that survives the merge). When in doubt, ask Mars —
naming/wiring of his characters is his call.

## Verification after applying

- The model loads with `Body_Chyna` at 0.7 (brick preset fires on the
  `melissa_kennedy_chyna_build` URL substring).
- The 50/50 blend GLB (`melissa_kennedy_blend.glb`) remains available
  as an attire option; nothing in this change deletes or overwrites it.
