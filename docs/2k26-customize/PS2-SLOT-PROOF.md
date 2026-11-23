# PS-2 Slot Proof — 24 Mesh Slots, Swap → Render (Bind + Posed) → Eye-Check

Part-swap program, lane PS-2 (2026-11-23). The proof HAIR got in PR #268,
run for every other mesh slot in the 2K26 CAS slot map.

## Method

Headless Chromium (Playwright + SwiftShader), the real bricks
(`BANNON_CUSTOMIZE` v1.2.0 + `BANNON_BODY_MORPHS` v1.1.0, re-extracted from
the workdir HTMLs on every run) + real GLBs. Per slot: `reset` →
`setPart(slot, donorGlb)` → render bind (full + close-up for face/small
slots) → apply the proof pose (head turn, arms raised, elbows bent, knees
bent, slight spine lean) → render posed → unpose. The pose proves the
swapped part follows the target skeleton.

Targets (canonical skeletons, verified upright — J_Head y=1.776):
- **Locomotive Albert 1999** (rigged, 175 joints) — 23 slots.
- **Astrid** (tilt-fix, 344 joints) — BRASSIERE (female target).
- **Kelly Kelly** (509 joints) — the Uint16 case, bind only (her skeleton
  is a mirrored converted skeleton, so posing is meaningless there).

Posed renders work here because the targets are canonical-skeleton GLBs —
the PR #306 proof rendered bind-only because its target was a Y-mirrored
converted GLB.

Donors: one verified + skinned donor per slot from the donor index
(`assets/creation/wwe2k26-part-donors.json`), preferring male donors on
Albert and pair-carrying donors for L/R slots. The 4 static GLBs are
excluded (they crash three r128's GLTFLoader; W7 owns the fix).

## Per-slot verdicts

22 of 24 proven; 2 unprovable with a stated reason (both need PS-3's
limb-aware fit). "Mechanism" means the swap itself (attach, fit,
remap, hide-own) worked — every slot's mechanism is proven; the two
failures are visual, in the fit.

| Slot | Verdict | Donor → target | Evidence |
|---|---|---|---|
| ARM_ACCESSORY | proven | CM Punk (aj_lee_husband) → Albert | ps2-arm-accessory-*.png — white sleeve on the forearm, L+R |
| BELT | proven | Kelly Kelly → Astrid | ps2-belt-astrid-*.png — black belt + buckle on the waist. On Albert the belt is buried under his singlet (ps2-belt-*.png) |
| BOTTOMS | proven | Cody Rhodes (suit) → Albert | ps2-bottoms-*.png — white suit pants; Albert's kneepads poke through at the knees |
| BRASSIERE | proven | Alexa Bliss 2019 → Astrid | ps2-brassiere-*.png — white top fitted |
| CAP_HATS | proven | John Cena (SNME) → Albert | ps2-cap-hats-*.png — 'U Can't C Me' cap, logo readable |
| COMBINATION | proven | CM Punk (aj_lee_husband) → Albert | ps2-combination-*.png — the donor's M_Combinations is a neck/choker piece, not a full-body suit; visual difference is subtle |
| ELBOW_PADS | **unprovable** | IShowSpeed (WM42) L+R + CM Punk WM42 (capital-P M_R_ElbowPad) → Albert | ps2-elbow-pads-*.png — the per-axis fit centres on the body, so the pads sit ~2cm too far back and bury inside the arm; only their edges peek out. Bind bounds are in the right region. Needs PS-3's limb-aware fit |
| EYE | proven | CM Punk (aj_lee_husband) → Albert | ps2-eye-*.png — eyes in the sockets (needed the v1.2.0 push-out skip) |
| EYELASHE | proven | CM Punk (aj_lee_husband) → Albert | ps2-eyelashe-*.png — lashes on the lids (needed the push-out skip) |
| GLASSES | proven | Jey Uso 2019 → Albert | ps2-glasses-*.png — positioned correctly (bounds-verified); renders as an opaque white visor — the lens transparency doesn't show in the proof renderer |
| JACKETS | proven | Bron Breakker (Backlash) → Albert, singlet hidden | ps2-jackets-bron-*.png — spiked leather jacket fully visible. The CM Punk donor's chest panels sink into Albert's chest (ps2-jackets-*.png) |
| KNEE_PADS | **unprovable** | CM Punk (aj_lee_husband) → Albert | ps2-knee-pads-*.png — same burial as the elbow pads (the chain sub-mesh renders correctly). Needs PS-3's limb-aware fit |
| MAKE_UP | proven | Ric Flair (Starrcade '87) → Albert | ps2-make-up-*.png — eyeshadow on the lids, subtle (needed the push-out skip) |
| MASK | proven | El Grande Americano → Albert | ps2-mask-*.png — gold mask, eyes/nose/mouth aligned. Only one donor exists anywhere |
| OUTFITS | proven | Big E (NXT) → Albert | ps2-outfits-*.png — outfit + straps-down variant replace the singlet |
| PIERCE | proven | Jey Uso 2019 → Albert | ps2-pierce-*.png — 1cm stud on the right cheek (bounds x 0.076–0.086, y 1.765–1.779), subtle at proof resolution |
| SHOES | proven | Big E (NXT) → Albert | ps2-shoes-bige-*.png — tall black boots; small ankle/toe poke-through. The CM Punk donor's boots tear badly on Albert (ps2-shoes-*.png) |
| SOCKS | proven | John Cena (SNME) → Astrid, shoes hidden | ps2-socks-astrid-*.png — blue 'U C ME' socks; minor toe poke-through. On Albert the socks hide inside his boots |
| TEETH | proven | CM Punk (aj_lee_husband) → Albert | ps2-teeth-*.png — bounds-verified inside the mouth; invisible with a closed mouth (needed the push-out skip) |
| TIGHTS | proven | Cody Rhodes (default) → Albert | ps2-tights-*.png — white/black tights, follow the pose |
| TOPS | proven | John Cena (SNME) → Astrid, jacket hidden | ps2-tops-astrid-*.png — blue 'U C ME' tee reads fully; Astrid's brassiere pokes through the chest. On Albert even Cena's top sinks into his broad chest (the fit scales by arm span, not chest width) |
| UNDERWEAR | proven | CM Punk (aj_lee_husband) → Albert, singlet hidden | ps2-underwear-bare-*.png — white briefs fitted |
| UPPER_ACCESSORY | proven | Boogeyman → Albert | ps2-upper-accessory-*.png — small right-neck piece placed exactly as in the donor (fitted bounds identical to the donor's); the forward jut is the source shape |
| WRIST | proven | Austin Theory (Vision) → Albert | ps2-wrist-*.png — black wristbands, L+R |

Extras (all in the renders set):

- **HAIR regression** (both paths): `setPart('HAIR', Bret '97)` and
  `BANNON_BODY_MORPHS.swapHair(Bret '97)` on Albert, bind + posed —
  PASS, no regression from v1.2.0 (ps2-hair-*.png).
- **ELBOW_PADS capital-P variant**: `M_R_ElbowPad` (CM Punk WM42, the
  only donor carrying the capital-P spelling), bind — swaps OK, same
  burial as the lowercase pads (ps2-elbow-pads-capitalp-*.png).
- **Uint16 case**: Animal's hair (Uint8 JOINTS_0, 706 entries weighted
  to joints that sit at Kelly Kelly indices ≥ 256) swapped onto Kelly
  Kelly via both `swapHair` and `setPart('HAIR')` — both report
  `Uint16Array`, `maxIndex` 323, `countGe256` 706, no wrap
  (ps2-uint16-swapHair-bind-head.png shows Animal's mohawk on Kelly;
  her M_Hair2 stays visible under `swapHair`, which hides only the
  same-named mesh — `setPart` hides both). Deterministic harness
  coverage in `tools/body-morphs/test_uint16.cjs` (10/10) and the
  CUSTOMIZE harness PS-2 section (12 checks).

## Honest limits

- Proof is headless Chromium + real bricks + real GLBs, not inside
  `BANNON_v150.html` in a match (same standing caveat as PR #306).
- The fit is the PR #306 fit (per-axis + band push-out): thigh-top gaps
  on broad targets and the singlet-chest-panel limit still apply; PS-3
  (morph-aware fit) re-proves the limits on morphed targets.
- BELT has exactly one skinned donor (Kelly Kelly — Torrie Wilson's file
  is static); MASK has exactly one donor (El Grande Americano).
- `M_Kneepads` (single-mesh variant, Melissa only) and `M_Teef` (Kray-Z
  custom teeth), `M_Vest` (Lita), `M_Ula_Fala` (Samoan necklace),
  `M_L_Wrists`/`M_R_Wrists` (Farooq plural), `M_L_wrist`/`M_R_wrist`
  (lowercase), `M_tops`/`M_Tops1`, `M_U_acce`, `M_transB_eyesha`,
  `outfit:skinned` (2K19 form) are covered by the slot map's mesh lists
  and resolve through the same `setPart` path; the proof swaps the
  primary mesh(es) per slot (see the verdicts table for which variants
  each donor carried).
