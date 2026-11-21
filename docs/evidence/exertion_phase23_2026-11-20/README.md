# LIFTPHYS Phases 2+3 — visual proof (2026-11-20)

All frames are BANNON itself (STICK_UP in yellow vs GOLEM, real GLB models, live
match), captured by `tools/harness/exertion_truth.cjs` (visual run
`dist/playtest/exertion_truth_b_visual/`). Each strip is 8 frames, left to right,
top to bottom, with the effort state per frame (`p` = progress, `L` = load,
`teeter` = balance). Gate numbers are from the `--no-shots` batches; the visual
run re-confirmed the Gore gate (t 0.258 → 0.433, hpDelta 599 → 203).

## Strikes — fresh vs gassed cross

- `strike_fresh_strip.png` — LEO CROSS, fresh: clean, t 0.35 s, maxL 0.34, forceF 1.00.
- `strike_gassed_strip.png` — same cross, gassed (MF 0.50): struggle, t 0.70 s (2.0×),
  maxL 0.77, forceF 0.50, hpDelta 221 → 55.

Frame verdict: both crosses land and drop GOLEM — the move reads correctly in both.
The fresh-vs-gassed difference is timing + load (labels + JSON), not the stills: at
this scale a 0.35 s cross and a 0.70 s cross look alike frame by frame. The numbers
carry the story here, per the honest caveat.

## The whiffed spinning kick — the body tells it

- `strike_whiff_strip.png` — gassed Spinning Heel Kick (MF 0.40) vs a victim out of
  reach: the spin plays (p 0.27 → 0.53 → 0.79, teeter climbing 0.00 → 0.16), the kick
  misses clean (GOLEM standing untouched), the teeter keeps building in recovery
  (0.80 at p 1.00), and frame #13 is labeled `stumble` — STICK_UP visibly off-balance,
  leaning hard after the miss, before recovering to idle. Outcome struggle,
  maxTeeter 0.63 (batch 3), stumble confirmed in the series.

Frame verdict: GOOD — the whiff-stumble reads in the bodies, not just the labels.
(The fresh whiff holds: maxTeeter 0.287, no stumble — batch 3 numbers.)

## The Gore — fresh vs gassed

- `gore_fresh_strip.png` — GORE (AKI_SPEAR_P1 clip), fresh: clean, t 0.26 s, maxL 0.51,
  forceF 1.00, hpDelta 599. STICK_UP drives in low and GOLEM ragdolls.
- `gore_gassed_strip.png` — same Gore, gassed (MF 0.30, run-up 0.40 s attached):
  struggle, t 0.43 s (1.7×), maxL 0.71, forceF 0.69, hpDelta 203.

Frame verdict: GOOD — the Gore reads as a spear in both (low drive, victim down).
No retarget flag: the AKI clip plays on the real rigged body and the move connects.
The gassed drive is slower and weaker in the numbers; the stills show the same
move landing with less behind it.

## Gate summary (all 9 Lane B gates PASS)

Strikes (batch 3): costs dMF 0.006; gassed slower+weaker (t 2.0×, forceF 0.50);
big-swing botch = stall (maxL 1.29, hpDelta 0); whiff-stumble (fresh holds 0.29,
gassed stumbles 0.63). Runs (batch 4): drain dMF 0.021 over 1.23 s / 3.37 m;
gassed run speed 1.52 vs 2.73 m/s (ratio 0.56). Running moves (batch 5c): run-up
costs (runT 0.35 s, runDist 0.97 m, mf0 0.006); gassed runmove slower+weaker
(t 2.92×, forceF 0.69); Gore as above. lift_truth regression 6/6, no regression.
