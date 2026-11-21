# 2K26 SCALE TABLE — measured from real WWE 2K26 data

**Date:** 2026-11-20 · **Lane:** 2K26 SCALE · **Source GLBs:** the 2K26 full-pull
conversions in `~/workspace/bannon-2k26-models/converted/` (119 GLBs: 80 character
attires + 39 arena pieces), produced by `tools/mcd2glb/mcd2glb.py`.
**Machine-readable companion:** `tools/scale/scale_table.json` (same numbers).
**Brick:** `BANNON_SCALE_2K` — applies this table in-game (see below).

## The one big finding: 2K26 stores every wrestler at the SAME height

Every one of the 57 character GLBs measures **1.95–2.04 m** tall in bind pose
(mean total height 1.982 m), no matter who it is: Alexa Bliss (billed 5'1")
measures 1.961 m; Roman Reigns (billed 6'3") measures 1.980 m; Wade Barrett
(billed 6'7") measures 1.964 m. The skeletons prove it — the rig is
**identical** for every character: `J_Hips` at y = 1.087 m and every spine /
neck / head / limb bone translation identical to 7 decimal places across
Cody Rhodes, Alexa Bliss, and Roman Reigns. 2K builds all models on one
~1.96 m normalized rig and scales each character at runtime by their height
stat. The GLB files carry NO per-character height — so Bannon must apply the
same runtime scale. That is what this table + the brick do:
`scale = billed_height / crown_height`, where crown = skull top (`M_Head`
mesh ymax, hair excluded).

## Units

- **2K26 GLB units are metres.** The converter maps MCD centimetres × 0.01.
  Cross-check: the ring mat measures 5.959 m = 19.55 ft vs a real WWE ring's
  20 ft; the apron is 1.092 m tall vs a real ~40 in (1.02 m) mat height.
  The conversion is confirmed, not assumed.
- **Bannon units are metres** (deck 0.85 m, default fighter target 1.78 m), so
  the 2K → Bannon conversion is **1:1** — the only scale is the per-character
  billed/crown factor below.

## Wrestlers — measured vs billed

| Character | GLB total (m) | Crown (m) | Billed | Billed (m) | Scale |
|---|---|---|---|---|---|
| Alexa Bliss | 1.961 | 1.939 | 5'1" | 1.55 | **0.7994** |
| Bianca Belair | 2.011 | 1.963 * | 5'7" | 1.70 | **0.8660** |
| Cm Punk | 1.976 | 1.954 | 6'2" | 1.88 | **0.9621** |
| Cody Rhodes | 1.983 | 1.961 | 6'2" | 1.88 | **0.9587** |
| Iyo Sky | 1.981 | 1.932 | 5'1" | 1.55 | **0.8023** |
| Jey Uso | 1.967 | 1.944 | 6'2" | 1.88 | **0.9671** |
| Liv Morgan | 1.977 | 1.963 * | 5'3" | 1.60 | **0.8151** |
| Nia Jax | 1.961 | 1.963 * | 6'0" | 1.83 | **0.9322** |
| Rhea Ripley | 1.960 | 1.963 * | 5'7" | 1.70 | **0.8660** |
| Roman Reigns | 1.989 | 1.966 | 6'3" | 1.91 | **0.9715** |

* Crown = shared-rig mean (1.963 m): the GLB is attire-only — no `baseModel.mcd`
was in the pull for these characters, so the GLB has no `M_Head`/`M_Body` meshes.
See Flags below.

## Announcers & staff

| Character | GLB total (m) | Crown (m) | Billed | Billed (m) | Scale |
|---|---|---|---|---|---|
| Booker T | 1.976 | 1.945 | 6'3" | 1.91 | **0.9820** |
| Corey Graves | 1.969 | 1.953 | 6'1" | 1.85 | **0.9473** |
| Michael Cole | 1.978 | 1.960 | 5'9" | 1.75 | **0.8929** |
| Mike Rome | 2.021 | 1.977 | 6'1" | 1.85 | **0.9358** |
| Ring Bell Staff | 1.970 | 1.963 | 5'11" | 1.80 | **0.9170** |
| Wade Barrett | 1.965 | 1.950 | 6'7" | 2.01 | **1.0308** |

## Referees — the scale anchor (all 41)

Only Charles Robinson has a published billed height (5'6" / 1.68 m, Wikipedia).
Every other referee uses the **generic WWE referee standard 1.80 m (5'11")** —
a chosen standard, not a measurement, flagged as such in the JSON.
Bannon's procedural referee currently stands 1.665 m (head sphere r 0.115 at
y 1.55) — the brick scales it ×1.0811 to 1.80 m.

| Referee GLB | Crown (m) | Target (m) | Scale |
|---|---|---|---|
| `referee_00_2019` | 1.971 | 1.80 | **0.9132** |
| `referee_10_2019` | 1.980 | 1.80 | **0.9091** |
| `referee_10_ecw_oldschool_2` | 1.976 | 1.80 | **0.9109** |
| `referee_20_2019` | 1.971 | 1.80 | **0.9132** |
| `referee_2_00` | 1.956 | 1.80 | **0.9202** |
| `referee_2_10` | 1.971 | 1.80 | **0.9132** |
| `referee_2_20` | 1.974 | 1.80 | **0.9119** |
| `referee_2_30` | 1.976 | 1.80 | **0.9109** |
| `referee_2_40` | 1.976 | 1.80 | **0.9109** |
| `referee_2_50` | 1.971 | 1.80 | **0.9132** |
| `referee_2_80_scratchlogo2` | 1.976 | 1.80 | **0.9109** |
| `referee_2_90_blocklogo2` | 1.974 | 1.80 | **0.9119** |
| `referee_30_2019` | 1.971 | 1.80 | **0.9132** |
| `referee_40_2019` | 1.974 | 1.80 | **0.9119** |
| `referee_50_2019` | 1.976 | 1.80 | **0.9109** |
| `referee_60_2019` | 1.976 | 1.80 | **0.9109** |
| `referee_70_2019` | 1.976 | 1.80 | **0.9109** |
| `referee_80_2019` | 1.977 | 1.80 | **0.9105** |
| `referee_90_2019` | 1.977 | 1.80 | **0.9105** |
| `referee_adrian_butler` | 1.940 | 1.80 | **0.9278** |
| `referee_aja_smith` | 1.963 * | 1.80 | **0.9170** |
| `referee_chad_patton` | 1.968 | 1.80 | **0.9146** |
| `referee_charles_robinson` | 1.968 | 1.68 | **0.8537** |
| `referee_chip_danning` | 1.963 | 1.80 | **0.9170** |
| `referee_dallas_irvin` | 1.960 | 1.80 | **0.9184** |
| `referee_dan_engler` | 1.968 | 1.80 | **0.9146** |
| `referee_danilo_anfibio` | 1.956 | 1.80 | **0.9202** |
| `referee_derek_sanders` | 1.956 | 1.80 | **0.9202** |
| `referee_eddie_orengo` | 1.962 | 1.80 | **0.9174** |
| `referee_f_10` | 1.973 | 1.80 | **0.9123** |
| `referee_felix_fernandez` | 1.966 | 1.80 | **0.9156** |
| `referee_gary_wilson` | 1.952 | 1.80 | **0.9221** |
| `referee_jason_ayers` | 1.997 | 1.80 | **0.9014** |
| `referee_jeremy_marcus` | 1.974 | 1.80 | **0.9119** |
| `referee_jessika_carr` | 1.918 | 1.80 | **0.9385** |
| `referee_joey_gonzales` | 1.964 | 1.80 | **0.9165** |
| `referee_john_cone` | 1.958 | 1.80 | **0.9193** |
| `referee_rod_zapata` | 1.949 | 1.80 | **0.9236** |
| `referee_ryan_tran` | 1.967 | 1.80 | **0.9151** |
| `referee_shawn_bennett` | 1.976 | 1.80 | **0.9109** |
| `referee_victoria_dericco` | 1.963 * | 1.80 | **0.9170** |

## Ring — 2K26 measured vs Bannon today

| Dimension | 2K26 measured | Bannon today |
|---|---|---|
| Mat (canvas) | **5.959 × 5.959 m** (19.55 ft square) | 5.4 × 4.0 m plane on a 7.0 × 5.0 m deck |
| Mat top above arena floor | **1.067 m** | 0.85 m (DECK_H) |
| Mat thickness | 0.202 m | 0.24 m deck box |
| Apron length × height | 5.77–5.86 m × **1.092 m** | 7.0 × 5.0 m box, 0.73 m tall |
| Corner posts (centres) | **±2.943 m** (5.886 m apart) | ±3.35 / ±2.35 (rectangular) |
| Post section | 0.246 × 0.246 m | Ø 0.15–0.18 m cylinder |
| Post top above mat | **1.398 m** (2.465 m above floor) | 2.20 m above deck |
| Turnbuckles | outer ±2.903, inner ±2.490 m | pads at posts |
| Rope length (span) | **4.992 m** between turnbuckles | 6.7 / 4.7 m |
| Rope diameter | 0.032 m | 0.11 m (Ø 0.055 radius cylinders — 3× too thick) |
| Rope heights above mat | **0.46 / 0.91 / 1.37 m** † | 0.65 / 1.11 / 1.57 m |
| Barricade height | 1.10 m | — |
| Floor mattress | 12.10 × 16.78 m | floor plane 26 × 20 m |

† Rope heights are **derived, not directly measured**: the rope GLB carries no
placement. Derived from real WWE 18"/36"/54" (0.46/0.91/1.37 m) above canvas,
18" spacing, cross-checked against the measured post top (1.398 m above mat —
the top rope must sit below it) and the 8 ft top-rope-from-floor figure
(2.44 m − 1.067 m mat = 1.37 m). Bannon's rope *spacing* (0.46 m) already
matches 2K; the whole set sits ~0.20 m too high and the posts are 0.80 m too tall.

How the ring was measured: AABB + bone positions of the 2K26 arena GLBs
(`ring_mat`, `apron01`, `corner_post`, `led_corner_post`, `turnbuckle`, `rope` —
all `__bakedfile01`). Post centres come from the `led_corner_post` bone
translations (±2.9425, ±2.9430); mat top from the `ring_mat` bone (y 1.0668) and
AABB top (1.067); rope length from the rope bone chain (±2.496).

## Crowd — 2K26 chairs vs Bannon fans

| Piece | 2K26 measured | Bannon today |
|---|---|---|
| Arena (folding) chair | 0.492 W × 0.883 H × 0.527 D m; seat pan ~0.45 m | — |
| Stadium chair | 0.521 W × 0.617 H × 0.536 D m | — |
| Seated fan, crown above floor | **~1.35 m** (0.45 seat + ~0.90 sitting height) | **1.25 m** mean |
| Fan scale correction | **×1.08** | applied by the brick |

Bannon's `BANNON_CROWD_2K` fan: hip at seat + 0.42·s, head centre at hip +
0.72·s, head radius 0.11·s → crown at seat + 1.25·s, s ∈ 0.92–1.08 (mean
1.25 m). The 2K chair seat (~0.45 m) + adult sitting height (~0.90 m) gives a
1.35 m seated crown, so Bannon fans read ~8% short. The brick rescales crowd
instances ×1.08 about their seat points (target 1.35 m).

## The engine bug this fixes (read before touching fitScale)

Bannon's bind path estimates a GLB's height from **bone world positions ×
1.18** (ankle→neck span, padded for feet + skull), with a mesh cross-check that
only fires when the two disagree by more than 35%. For 2K26 GLBs the skeleton
is authored in a rotated frame — the head joint sits at world y = 0.40 m and
the toe stubs at y = 2.15 m (bind-pose skinning is still exact because the
inverse bind matrices use the same frame, so the models *render* correctly).
The bone span is therefore 2.151 m and the engine estimates **2.54 m** for a
model whose visible mesh is 1.98 m. Ratio 1.28 < 1.35, so the cross-check does
not fire and the engine believes the bones: **every 2K26 fighter renders ~22%
short** (Roman Reigns at a 1.91 m target would stand 1.49 m). The scale brick
fixes this with a post-bind correction: it measures the visible mesh
(bind-pose geometry boxes, `M_Head` top for the crown) and adjusts `fitScale`
so the visible body is exactly the billed height. The models lane's
`target_height_m` (the GLB's own ~1.98 m for everyone) is overridden by the
billed heights in this table.

## Flags — GLBs that disagree with their billed height

**No bad conversions.** Every GLB disagrees with its billed height by the SAME
mechanism (the shared normalized rig) — that is 2K's design, not a conversion
error, and the scale factor corrects it exactly. The real flags are:

1. **6 attire-only GLBs (no head/body):** `bianca_belair_2019`, `liv_morgan_2019`,
   `nia_jax_2019` (both attires), `rhea_ripley_2019`, `referee_aja_smith`,
   `referee_victoria_dericco` — their index entries list only the Attire .mcd,
   no `BaseModel/baseModel.mcd`, so the GLB has no `M_Head`/`M_Body` meshes.
   Their scale factors use the shared-rig mean crown (1.963 m), marked `*`
   above. The models lane should re-pull these with their base models; until
   then they render headless in-game regardless of scale.
2. **Hair outliers (not errors):** `referee_f_10` totals 2.034 m,
   `referee_charles_robinson` and `mike_rome` 2.020 m, `referee_aja_smith`
   2.017 m — all hair/hat above the crown (crowns 1.95–1.98 m). Bianca's
   2.011 m total is her braid. Crown-based scaling ignores hair, correctly.
3. **Billed-height conflicts (sources disagree, choice documented):**
   Cody Rhodes — Wikipedia now bills 6'2" (older sources 6'1"); used 6'2".
   Mike Rome — WWE.com 6'1", Wikipedia billed 6'4"; used WWE.com 6'1".
   Rhea Ripley — billed 5'7", real height disputed ~5'9"; used billed 5'7".
   Liv Morgan — billed 5'3", Cagematch 165 cm real; used billed 5'3".
   Iyo Sky — billed 5'1", Cagematch 156 cm; used billed 5'1".
4. **Referee standard is a choice, not a measurement:** only Charles Robinson
   has a published height. The 1.80 m generic standard is ours; if WWE/2K
   publish per-ref heights, update the table.
5. **Rope heights are derived** (see † above), not measured from GLB placement.

## What the brick does (`BANNON_SCALE_2K`)

1. **Fighter scale** — merges the billed heights into `window.CHAR_TARGET_HEIGHT`
   (overriding the models lane's per-GLB ~1.98 m targets), then post-corrects
   each 2K26 fighter's `fitScale` from the measured visible mesh so the body
   is exactly its billed height. Fighters with no 2K26 entry keep the existing
   behavior (their `CHAR_TARGET_HEIGHT` entry or the 1.78 m default) — the
   brick never touches them.
2. **Referee scale** — scales the procedural `BANNON_REF` figure ×1.0811 to the
   1.80 m standard; 2K26 referee GLBs used as fighters go through the fighter
   path (Charles Robinson → 1.68 m).
3. **Crowd scale** — rescales `BANNON_CROWD_2K` fan instances ×1.08 about their
   seat points (seated crown 1.25 m → 1.35 m). No-op if the crowd brick is absent.
4. **Ring scale** — `applyRingScale()` sets the gameplay bounds to the 2K square
   (`ARENA_HALF = ARENA_HALF_Z = 2.94`) and rescales the ring visuals (posts to
   ±2.94 at 1.40 m above the mat, ropes to 0.46/0.91/1.37 m, mat/deck/apron to
   5.96 m square). Deck height stays 0.85 m in v1 (the dive/floor constant
   `FLY = -0.85` is engine-local; moving the deck needs an engine change).
   Kill switch: `BANNON_SCALE_2K.setEnabled(false)` (persisted in localStorage
   `bannon_2k_scale`) restores the pre-brick behavior; ring rescale is undone by
   reloading the page with the brick disabled.

## Billed-height sources (checked 2026-11-20)

- Wikipedia (billed height infobox): Cody Rhodes 6'2", Jey Uso 6'2", Charles
  Robinson 5'6", Mike Rome billed 6'4" (not used — see Flags).
- WWE.com: Mike Rome 6'1" (used).
- Cagematch (cagematch.net worker DB): CM Punk 183 cm real / billed 6'2", Roman
  Reigns 190 cm, Cody Rhodes 185 cm real, Corey Graves 185 cm, Michael Cole
  175 cm, Booker T 190 cm, Wade Barrett 201 cm, Nia Jax 183 cm, Bianca Belair
  170 cm, Rhea Ripley 175 cm real (billed 5'7" used), Liv Morgan 165 cm real
  (billed 5'3" used), Iyo Sky 156 cm (billed 5'1" used).
- WWE billed heights as reported by SI / Sportskeeda / wrestlerheight.com:
  Alexa Bliss 5'1", Liv Morgan 5'3", Bianca Belair 5'7", Rhea Ripley 5'7",
  Nia Jax 6'0", Roman Reigns 6'3", CM Punk 6'2", Wade Barrett 6'7",
  Booker T 6'3", Iyo Sky 5'1".

## Method note (reproduce it)

`tools/scale/measure_glb.py` parses each GLB's JSON chunk, walks the node
hierarchy applying world transforms, and unions the `POSITION` accessor
min/max boxes (per mesh for the crown table). `tools/scale/gen_scale_table.py`
joins those measurements to the verified billed heights and writes
`tools/scale/scale_table.json` + this doc. No step guesses: every number above
traces to a GLB measurement or a cited source, except the flagged standards
(generic referee 1.80 m) and derivations (rope heights).

## Proof (verified 2026-11-20, harness `tools/harness/`)

Standalone harness (real 2K26 GLBs on a real 2K26 ring, `capture_scale.cjs`):

- Roman Reigns 1.91 m / Alexa Bliss 1.55 m / Ref Charles Robinson 1.68 m —
  all **±0 cm** after scaling. Before: Alexa +38.9 cm, ref +29.2 cm,
  Roman +6.5 cm (everyone ~the same height).
- Wade Barrett 6'7" (2.01 m) vs Iyo Sky 5'1" (1.55 m) vs generic ref
  5'11" (1.80 m) — all ±0 cm.
- Bone-span bug confirmed in Three.js: engine estimate 2.538 m vs true
  mesh 1.989 m (ratio 1.276).
- Seated fan x1.00 crown 1.25 m vs x1.08 crown 1.35 m = 2K target, on the
  real 2K26 arena chair GLB.
- Proportions look-checked against a real 2K25 Roman-vs-Rey matchup shot
  (6'3" vs 5'6" reads the same way).
- Screenshots: `docs/scale/img/` (before/after trio, ringside, tall-short,
  crowd-chair, ring-top); numbers: `docs/scale/metrics.json`.

In-engine harness (`capture_engine.cjs`, real `BANNON_v150.html` + brick):

- `BANNON_SCALE_2K.status()`: enabled, 58 heights, `ringScaled: true`,
  `refScaled: true`, `crowdFansScaled: 3000`, `fightersCorrected: 0`
  (STICK_UP/GOLEM are procedural — the no-2K26-entry fallback correctly
  left them alone).
- Ring after rescale: `ARENA_HALF`/`ARENA_HALF_Z`/`__ringRX`/`__ringRZ`
  all 2.943; all 12 ropes at 0.46/0.91/1.37 m, ext 2.94; ref group scale
  1.0811. BOOT SELF-TEST OK.
- Engine log: `[SCALE_2K] crowd rescaled x1.08 (3000 fans, 16430
  instances; seated crown 1.25m -> 1.35m)` and `[SCALE_2K] ring rescaled
  to 2K26 (square +/-2.943m, ropes 0.46/0.91/1.37m, posts 1.40m above mat)`.
- Screenshot: `docs/scale/img/engine_scaled_ringside.png`.

Harness note: the engine test aborts the engine's CDN fallbacks
(jsdelivr/unpkg/cdnjs/esm.sh/raw-github) because parser-blocking CDN
script fetches hang for minutes through the sandbox proxy and stall the
parser mid-file — the engine tolerates all of them missing. The 4.3 MB
engine takes ~4 min to parse+execute here; the harness waits for the
brick itself as the parse-complete canary (a bare `gameState==='menu'`
wait fires minutes too early — `'menu'` is the initial value).

