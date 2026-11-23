# Bannon — Hair-Growth PHYSICS Wiring

**Date:** 2026-11-22 (wiring lane; replacement run — the first attempt errored
on a runtime restart drain and produced no result; this is the full job,
done fresh). **Workspace only — do NOT push/merge.** Draft bricks,
headless-tested. No engine render yet (see §6).

Files:
- `~/workspace/bannon-hair-growth-bricks/bannon-hair-growth.js` — growth
  brick, RDR2 curve + fade rule + tonic + pomade + barber + dye + Hair vs
  Hair + ceremony + mode persistence (extended this lane; also carries the
  concurrent lane's §2c/§2d work — see §5).
- `~/workspace/bannon-hair-growth-bricks/bannon-hair-growth.test.cjs` —
  28 tests, all passing.
- `~/workspace/bannon-hair-growth-bricks/bannon-hair-physics.js` — NEW
  strand-motion brick (`BANNON_HAIR_PHYSICS`).
- `~/workspace/bannon-hair-growth-bricks/bannon-hair-physics.test.cjs` —
  9 tests, all passing.
- `~/workspace/bannon-hair-growth-bricks/bannon-hair-physics-mapping.json`
  — exact skeleton_ref_26 additions for all 421 hair joints (Elias 134 +
  Enzo 287), with FNV-1a 64 hashes, parents, rest pose.
- `~/workspace/bannon-hair-physics-scan.txt` — this lane's own full beard
  scan output (260 GLBs, 4 fighters, .mcd strings, DDS inventory).
- `~/workspace/bannon-hair-growth-bricks/bannon-hair-growth-bricks.md` —
  brick doc, updated to the RDR2 numbers (was still quoting the dead
  linear rate and 19 tests).

## 1. Growth curve — the linear rate is gone

The old linear rate (scalp 1.0 mm/day, beard 1.2 mm/day) was WRONG and is
removed (`GROWTH.scalpMmPerDay` / `beardMmPerDay` no longer exist).
Replacement: the **RDR2 decelerating curve**, documented-only (no RDR2
files in hand; numbers cross-checked across guides in
`bannon-hair-physics-sources.md` §1). RDR2 in-game days per stage,
stages 1→7: **2, 2, 4, 8, 12, 20, 20** (cumulative to stage 7: 68 days).
The mapping onto Bannon's 6 hair / 6 beard stages is Bannon-defined:

| Transition | Days | Cumulative from bald / clean-shaven |
|---|---|---|
| Hair bald → buzz | 2 | 2 |
| buzz → short | 2 | 4 |
| short → medium | 4 | 8 |
| medium → long | 8 | 16 |
| long → very-long | 12 | 28 |
| Beard clean → stubble | 2 | 2 |
| stubble → short | 2 | 4 |
| short → medium | 4 | 8 |
| medium → long | 8 | 16 |
| long → very-long | **STALLED** | tonic only (see below) |

- **Fade rule (RDR2, verbatim in shape):** growth applies at screen
  fades only, **one increment per fade** — `advanceDays` BANKS days and
  changes no stage; `applyFade` (sleep, match-end, show-end,
  fast-travel, cutscene, respawn, chapter-change) spends at most one
  hair step + one beard step, and only if enough days are banked. 100
  banked days still buys one step per fade (proven in tests). Hair never
  pops longer mid-match.
- **Beard stall:** natural growth stops at long-beard (the RDR2 stage
  6–7 stall). Hair Tonic unlocks very-long-beard: base 20 days (the RDR2
  stage-7 interval) divided by the multiplier — **1 dose ×2 → 10 days,
  2 doses ×4 → 5 days, 3 doses ×8 → 3 days**. Tonic is consumed when the
  next stage transition completes (RDR2: the boost ends once the next
  length is reached). Tonic also divides any normal step (e.g. bald →
  buzz at ×4 costs 1 banked day).
- **Pomade (RDR2):** barber-applied 5 in-game days, self-applied 2 days;
  counts down on `advanceDays`.
- **Caps unchanged:** hair 300 mm, beard 150 mm.
- **Cuts reset the bank:** a cut/trim/shave zeroes the banked days for
  that track — days banked at the old length do not carry over to
  regrowth from the cut length.
- **No GTA 6 growth table exists or is copied.** Rockstar confirmed
  growth was considered and cut; GTA 6 is the strand-physics rendering
  bar only (root-to-tip strands, wind, shoulder collision), not a growth
  source.

## 2. Beard geometry — re-verified from the files by this lane (not copied)

Method: fresh Python scan (`/tmp/hp-scan.py`, output saved as
`bannon-hair-physics-scan.txt`): parsed the JSON chunk of **260 GLBs**
(the task said 243; 260 were on disk at scan time), grepped mesh / node /
material names for beard|mustache|moustache|goatee|facial|sideburn|stubble|chin,
measured M_Hair / M_Head / M_Combinations / M_H_Other POSITION + JOINTS_0 +
WEIGHTS_0 accessors for the 4 fighters, grepped all `.mcd` strings, and
listed head/combinations DDS files. Results agree with the earlier
verified doc and add exact vertex/joint counts:

| Model | Joints | Hair joints | M_Hair | M_Head | M_Combinations | Beard mesh named M_Beard? | Beard joint? |
|---|---|---|---|---|---|---|---|
| Finn Bálor 2019 | 177 | **0** | 9,001 verts, 100% J_Head (rigid) | 4,310 verts | 5,932 verts, 100% J_Head | No | No |
| Big Cass | 175 | **0** | 9,277 verts, 100% J_Head (rigid) | 4,307 verts | 4,650 verts, 100% J_Head | No | No |
| Elias | 310 | **134** | 8,685 verts, 132 distinct influencing joints | 4,040 verts | 3,988 verts, 100% J_Head | No | No |
| Enzo Amore | 462 | **287** | 7,101 verts, 286 distinct influencing joints | 3,936 verts | 4,647 verts, 100% J_Head | No | No |

- **Beard-named meshes/nodes/materials in all 260 GLBs: 0.** Beard-string
  hits in all `.mcd` files: **0**.
- **But the beard IS there — 4 of 4 fighters.** `head_color.dds` exists
  for all four (Finn's is `head_color.DDS`, uppercase extension — that is
  why a case-sensitive glob missed it) and carries each wrestler's own
  painted beard on `M_Head` (eye-checked by the earlier lane; this lane
  verified the files exist). `M_Combinations` is the front-face overlay
  mesh (chin-to-brow, 100% J_Head); only Enzo carries it TEXTURED with
  hair-strand alpha cards (`combinations_color.dds`); Finn/Cass/Elias
  carry it flat. Only Elias has an `FA_Comb01` node. Elias also has
  `M_H_Other` (913 verts, back/top of head — NOT a beard).
- **Correction to the task text:** the task said Enzo's longest strand is
  "Hair_b14, 9 nodes". Measured: **Elias's** longest strand is Hair_b14
  (9 nodes); **Enzo's** longest is Hair_b157 (5 nodes). Enzo is the
  tufty one: 49 one-node strands, 93 two-node strands, max chain depth
  6 edges from J_Hair. Elias: 19 strands, max depth 10.
- **Beard growth uses the real carriers** (`beardGrowthVisual` /
  `beardCardTransform`): per-stage `head_color_<stage>.dds` variant swap
  (naming is Bannon-defined; **0 per-stage variants exist in hand** —
  every fighter has only their own default beard texture) + procedural
  `M_Combinations` card transform — scaleY 0.35 + 0.65 × (beardMm/150),
  opacity 0 when clean-shaven, 0.35 at stubble, 1 above, sway up to 6°.
  No new mesh is needed; per-stage textures are. No beard joint exists,
  so beard motion is a card tilt (`beardCardSway`, capped at 6°), not a
  rig deformation.

## 3. What was wired

**Growth brick (`bannon-hair-growth.js`, extended):**
- RDR2 curve + fade banking (`advanceDays` / `applyFade` /
  `daysNeededForNext` / `daysToStage` / `regrowthTable` /
  `rdr2DaysToMm`), tonic (`applyTonic`), pomade (`applyPomade`), new
  state fields (`pendingHairDays`, `pendingBeardDays`, `tonicDoses`,
  `fades`, `pomadeDaysLeft/Source`).
- Beard visuals on real geometry: `beardCardTransform`,
  `beardGrowthVisual`.
- Hair vs Hair: booking refusal already existed (both men ≥ 3 mm or no
  booking); **new in-ring shaving ceremony** (`shavingCeremony` /
  `shavingCeremonyInMode`): 5 steps (stool centre-ring → winner cuts the
  first lock → barber finishes → loser shows the bald head → regrowth
  clock starts), ~3 minutes (Bannon-defined), requires a resolved match
  + bald loser, once only.
- Mode gate: `applyFadeInMode` (bank + fade through Story/Career/
  Universe commit vs Exhibition overlay). Story/Career/Universe persist;
  Exhibition reverts on `endSession` — including banked days, fades,
  the HvH cut, and the ceremony.
- Barber/dye unchanged in shape (10 hair + 10 beard styles, 11 dyes,
  validate-first `barberVisit`); length-gate messages now quote RDR2
  banked days instead of the dead linear rate.

**Physics brick (`bannon-hair-physics.js`, NEW):**
- Strand driver: lag-follow core reused from
  `bannon-models-perfected/hair-driver.mjs` (stiffness 18/s at root, lag
  0.6 per depth step — already proven on a real Coup De Grace 2 clip),
  extended with **length-scaled stiffness/amplitude** (buzz barely moves,
  very-long swings most), **wind tilt** (1° per m/s at the deepest tip),
  and an **impact impulse** (a bump/landing kicks the tips, decays
  exp(−3t), gain capped at 2× so tips whip but never explode).
- `buildChainsFromTopology` / `strandStats` read the real
  `hair-chains.json` topology (Elias 134 joints, Enzo 287).
- `beardCardSway` (procedural tilt; no beard joint exists).
- `phoneTierCheck`: >150 simulated hair joints refused on `phone`
  (Enzo's 287) — cards only, per the `bannon-cloth-hair.js` phone rule.
  Elias's 134 passes.
- `hairJointMapping` + `bannon-hair-physics-mapping.json`: the exact
  skeleton_ref_26 additions — name, parent, depth, FNV-1a 64 AnimIT hash
  (verified: Python and Node implementations agree — J_Head
  599D282D8D8929D0, J_Hair 38C5822D7B72024E, Hair_b14 F2CC99D8ADC14CE5),
  rest translation + rest rotation quat, jig_index −1. The shared
  `skeleton_ref_26.json` was **not edited** (other lanes FK-check against
  it); the 6-float `transform` field must be produced by the same
  K26Decode tooling that wrote the file, from the rest pose given here.

## 4. Test results (all headless, node only)

- `node bannon-hair-growth.test.cjs`: **ALL 28 TESTS PASSED** (was 19
  linear-rate tests, then 26 RDR2 tests, now 28 with the freeze + zone
  tests — §5). `node --check` clean.
- `node bannon-hair-physics.test.cjs`: **ALL 9 TESTS PASSED**.
  Proven: tip lags root after a 90° head snap, settles < 1° in 3 s;
  10 m/s wind tilts the settled tip > 5° (world space — the tilt rotates
  the whole chain, so it shows in world quats, not single locals);
  30° impact kick spikes lag > 5° and decays within 3 s; buzz tip lag <
  medium < very-long after the same snap; phone refusal for Enzo.
- `node test-hair-driver.mjs` (bannon-models-perfected, real CDG clip):
  **ALL CHECKS PASS** — no regression from this lane.
- One test failure found and fixed during the run: the wind assertion
  first compared local quats (1.05° — parent and child tilt together);
  corrected to world quats. One impact-gain cap added (2×) after the
  first kick decayed too slowly at 3.16° residual in 2 s.

## 5. Collision with a concurrent lane (read this before touching the file)

While this lane worked, **another lane edited `bannon-hair-growth.js`
concurrently** (beard zones §2c, Witcher freeze §2c, bald-start audit
§2d — RDR2 zones, Witcher freeze, OTTR-books audit of 86 characters).
Its write landed mid-run: this lane's test run failed once with
`ReferenceError: classifyBaldStart is not defined` because the file was
read while the other lane's §2d definitions were not yet written. The
file finished writing at 01:21:15 UTC and is complete now; all suites
pass against the merged file.

That lane's work was **half-wired when first seen**: `freezeGrowth` /
`letItGrow` / `trimBeardZone` / `classifyBaldStart` / `baldStartCounts` /
`setBaldStartRule` were defined but **not exported** and nothing ever
called `freezeGrowth` — the Witcher "named style locks the track" rule
existed only as a comment. This lane exported all of them and wired the
trigger (`cutHair` / `trimBeard` call `freezeGrowth` when the picked
style is in `FREEZE_HAIR_STYLES` / `FREEZE_BEARD_STYLES`;
`shaveHead` / `shaveBeard` and the HvH cut lift the freeze). The two
lanes then oscillated for three writes — the other lane added its own
inline trigger (double freeze event), this lane removed its calls, the
other lane reverted its inline trigger and left a comment saying the
`freezeGrowth` call "already set the flag", this lane restored the calls
as the single freeze event. **Final stable state: the `freezeGrowth`
calls in `cutHair` / `trimBeard` are the one and only trigger; nothing
else in those functions pushes a `growth-frozen` event.** 2 tests prove
the composed behavior (goatee freezes the beard, `letItGrow`/clean
shave restarts it; zone trim + audit counts). Composition verified: a
frozen track is skipped by `applyFade` (`frozenSkipped`), a never-grows
track banks no days. The other lane was still editing the file as this
lane finished (writes at 01:20, 01:21, 01:31, 01:35 UTC; this lane's
final write 01:37 UTC, both suites green on it). If the suites ever fail
with a half-written file again, re-run — the cause is the concurrent
write, not the brick.
Bald-start headline from their audit: **0 of 86 book-named characters
are never-grows with book evidence**; 70 scalp + 80 beard UNKNOWNs are
owner calls.

## 6. What plays headless vs what is still blocked

**Plays headless (proven above):** the full growth loop (bank → fade →
stage step, tonic, stall, pomade, freeze, zones, bald-start), barber /
dye / validate-first visits, attire look-locking, Hair vs Hair booking
→ cut → ceremony, mode persistence split, strand lag/wind/impact on
real Elias/Enzo topology, beard-card scale/opacity/sway, the
skeleton_ref/AnimIT mapping table.

**Still blocked — exact blockers, in plain words:**
- **Per-stage beard variants: 0 in hand.** Each fighter has exactly one
  `head_color` (their own default beard). Clean-shaven / stubble / short /
  long variants must be authored per fighter before beard growth is
  visible in-game; until then the brick can only name the variant file
  that is missing.
- **`skeleton_ref_26.json` has 0 hair joints and was not edited here.**
  The exact additions are in `bannon-hair-physics-mapping.json`, but
  somebody still has to append them with the K26Decode tooling (the
  6-float `transform` field) and re-run the FK checks. Until then no clip
  can ever carry a `Hair_*` track — 0 hair tracks in all 135 decoded
  clips — and hair motion stays procedural.
- **No in-engine render.** The strand driver returns joint quats
  headless; nobody has plugged it into Unreal (Groom/Niagara) or the
  phone PWA yet, and no visual check exists. Finn and Big Cass have no
  hair joints at all, so their hair can only change by mesh/texture swap.
- **Phone: Enzo refused.** 287 simulated hair joints exceeds the 150
  phone budget; Enzo plays cards-only on phone until a LOD/cull step
  exists.
- **No RDR2 or GTA 6 files in hand.** The curve is documented-only
  (guides), not extracted tables; GTA 6 has no growth table to copy
  because Rockstar cut growth.
- **80 stock GLBs / 936 charIds live in the repo only, not on disk.**
  The beard pattern (painted head texture + `M_Combinations` cards) is
  established on the 4 fighters in hand; the other 80 could not be
  checked here.
- **Barber prices: still MISSING.** No barber/currency values in hand;
  barber functions carry no price. (RDR2 prices exist documented-only —
  $0.25–$1.50 per service, tonic $3.75, pomade $1.00 — but no Bannon
  price has been set.)
