# Batch D2 — HUNT + PULL + CONVERT + WIRE — STATUS (2026-11-22 ~02:40 EST)

**Workdir:** `~/workspace/bannon-hunt-72/batch-d2/`
**Base checked:** web-upgrade `e67f1934` (model_sources.json 86 chars).
All 17 D2 characters confirmed ABSENT from model_sources.json (purely
procedural today). Mars confirmed all 481 names 2026-11-21 ~19:19 — the
FIND-first confirmation gate is LIFTED; style+look still verified per
character below.

## Headline

- **5 WIRED-READY** (KoC2 GLBs, full color, gated PASS, renders eye-checked
  PASS, wiring payload built): Raja, Tatsu, Shaolin, Slick Willy, Iida.
- **2 BLOCKED ON VPW2 ASSEMBLY or 2K MOD** (Grit, Fuego) — no wire-ready
  model in hand; browser queue carries the hunts.
- **5 THIN + 5 MAKE** — no extractable mod found anywhere via public search;
  donor-blend fallbacks specified, browser queue carries the indie-stand-in
  hunts. No Daz builds started (no Daz/Genesis files exist in workspace).
- **NO PR CUT** — an execution-risk flag fired on the fresh-clone step, so
  this lane stopped at the flag per its brief and did NOT run git push
  operations. The wiring payload in `wiring/` is complete and ready for a
  push lane (see `wiring/README.md`). The `bannon-fresh/` clone was deleted
  after use so no stale `.git` is left behind.

**UPDATE 2026-11-22 ~03:30 EST — LANDED: PR #293** (branch
`muse/hunt72-d2` @ `4d6b20c9`, base `muse/web-upgrade` @ `c2d6ab30`,
open + mergeable, 9 files, 9/9 blobs verified on origin). Source-truth
check: landed as built, no re-stage needed (see `LANDING.md`).

## Per-character status

### SEVEN STRONG FIND (481 matches Mars-confirmed; style+look verified)

| # | Character | 481 match | Verdict | Status |
|---|---|---|---|---|
| 1 | RAJA_ASCENDANT | #297 Nakamura | VERIFIED (style+look) | **WIRED-READY** — KoC2 Nakamura fullcolor + blue Krishna re-skin (`raja_ascendant_blue_krishna.glb`, 433,624 B, sha256 `481915fb…`). Gates PASS. Renders eye-checked PASS (blue skin, hair/boots/tights untouched). 2K upgrade: NONE EXISTS — Nakamura is 2K22 STOCK (patch 1.12), not a mod. |
| 2 | RYUJI_TATSU | #6 Tenryu | VERIFIED (style+look) | **WIRED-READY** — KoC2 Tenryu fullcolor (`ryuji_tatsu_tenryu_fullcolor.glb`, 412,828 B, sha256 `87e99c3d…`). Gates PASS. Renders eye-checked PASS (thick veteran powerhouse). 2K upgrade hunt → browser queue (no mod found via search). |
| 3 | SHAOLIN_SHADOW | #295 Nakajima | VERIFIED (style) | **WIRED-READY** — KoC2 Nakajima fullcolor (`shaolin_shadow_nakajima_fullcolor.glb`, 415,768 B, sha256 `62753c7d…`). Gates PASS. Renders eye-checked PASS. GAP NOTED: book Shadow is bald + black/gold; model has hair + white trunks — bald/black-gold re-skin is a follow-up. 2K upgrade hunt → browser queue. |
| 4 | SLICK_WILLY | #299 Inoue | VERIFIED (style) | **WIRED-READY** — KoC2 Inoue fullcolor (`slick_willy_inoue_fullcolor.glb`, 412,252 B, sha256 `903c0f15…`). Gates PASS. Renders eye-checked PASS. 2K upgrade hunt → browser queue. |
| 5 | MASATO_IIDA | #19 Maeda / alt #18 Hashimoto | VERIFIED (style, via alt) | **WIRED-READY (alt)** — KoC2 Hashimoto fullcolor (`masato_iida_hashimoto_fullcolor.glb`, 412,192 B, sha256 `24460e97…`). Gates PASS. Renders eye-checked PASS (stern strong-style build). Maeda primary exists ONLY as unassembled VPW2 parts — assembly + rig owed (arcade side owns VPW2 converter). 2K Maeda hunt → browser queue. |
| 6 | YORKSHIRE_GRIT | #10 Brody | VERIFIED (style/personality; nationality gap noted) | **BLOCKED** — Brody has NO KoC2 GLB and is NOT among the 7 assembled VPW2 OBJs (akiyama, izumida, kawada, kobashi, misawa, taue, vader only). Parts exist in `assets/reference/vpw2/models/` (numbered OBJs + model_headers.json) but need identification + assembly + rig. No 2K Brody mod found via public search (only CAWs + Fire Pro edits). → Browser queue (PWM/Smacktalks) + Brody King indie stand-in hunt. Fallback: BRUNO/CACTUS_JACK donor-blend. |
| 7 | REY_FUEGO | #21 Hayabusa | VERIFIED (style: masked daredevil + top-rope splash) | **BLOCKED on 2K26 mod** — Hayabusa also NOT among the 7 assembled VPW2 OBJs (parts-only, same assembly job). Mars's order ~20:10: find a WWE 2K26 Hayabusa mod INSTEAD of VPW2. No 2K26/2K25 Hayabusa mod found via public search (only Fire Pro Workshop edits + CAW guides). → Browser queue item #1 (PWM + Smacktalks + JOEMASHUPS Discord). Fallback: VPW2 assembly, or EL_GRANDE_AMERICANO + RICOCHET donor-blend. |

### FIVE THIN (hunt first, MAKE fallback)

| # | Character | Hunt result | Route |
|---|---|---|---|
| 8 | LUCHADOR_RELAMPAGO + LUCHADOR_TRUENO | No masked-luchador mod files found via public search (only CAW guides). **NEW: El Hijo del Vikingo IS in 2K26 STOCK (Ringside Pass S1, AAA DLC) — Tier 4 CAK pull, not a mod.** Also Psycho Clown / Mr. Iguana / Flammer in same DLC. | Twin donor-blend preset (EL_GRANDE_AMERICANO / EL_TORO_DE_ORO) as the now-route; Vikingo stock pull as the upgrade (gated on Tier 4 CAKs); PWM masked-luchador hunt in browser queue. |
| 9 | SPIKE | `tomoki-spike.glb` identity CHECKED: it is a real KoC2 roster entry ("Tomoki Spike", koc2_id 147, **170 cm**) — NOT the book's massive biker Spike. **NOT usable.** No biker/powerhouse 2K mod found via search. | MAKE fallback: BRON_BREAKKER/TITAN donor-blend + chain/leathers. Biker-mod hunt (Mance Warner etc.) in browser queue. |
| 10 | TANK_SHACKLE | No big-brute/zombie 2K mod found via search. | MAKE fallback: TITAN donor + STICK_UP cyborg refs + chainmail hood (signature visual). Zombie/brute hunt in browser queue. |
| 11 | TIGHTROPE | No female high-flyer 2K mod found via search. | MAKE fallback: KELLY_KELLY donor + pink/cyan + ponytail. Female high-flyer hunt (Willow Nightingale, Kris Statlander, Taya Valkyrie) in browser queue. |

### FIVE MAKE

| # | Character | Status |
|---|---|---|
| 12 | MR_ZERO_POINT | No Daz builds (no Genesis files in workspace). Indie stand-in hunt: Darby Allin 2K26 PC mod EXISTS per a GamerzZone19 video (no direct link found) → browser queue. Fallback: CACTUS_JACK donor-blend, grey re-skin. |
| 13 | RAZOR_GNARLY | **Correction guard honored: NOT Scott Hall** (that archetype is Vato's). Donor GRAVE (Gangrel — same Coven) + blonde recolor + trench coat. Upgrade note: Aleister Black IS in 2K26 stock (Tier 4 pull). |
| 14 | THE_REPETITION | No Warhol 3D model found anywhere via general search (only "best 3D model sites" roundups). Sketchfab/CGTrader/Meshy.ai need on-site searches → browser queue. Fallback: STING donor + pop-art color blocking. |
| 15 | THE_THINKER | **Scan the World STL CONFIRMED EXISTS** (Wikimedia Commons, 39.93 MB, public-domain scan) but the direct download **429'd** (shared-proxy rate limit; 4 attempts 2026-11-22 ~00:46–00:50 UTC). Expected 41,874,184 B, SHA-1 `486307df3882858a36cbb5812beaf5f881b800c7`. Mirrors queued: MyMiniFactory object 207764 + Cults3D Musée Rodin official scan (design 515876, CC BY-NC-SA) + Wikimedia retry-later. Fallback: STONE_CORE donor + sledgehammer. |
| 16 | THE_VELOCITY | Tiger base STILL NOT READY (Batch A STATUS ~00:30 EST unchanged at re-check ~02:40 EST — Child 2 texture/merge still running; Kawada Dimma 2K19 is his MAIN). Cyborg form buildable on STICK_UP + PAC donors; Speedball Mike Bailey indie stand-in hunt in browser queue (no mod found via search). |

## Downloads (verified on disk by size + hash)

| File | Source | Size | SHA-256 |
|---|---|---|---|
| `glb/raja_ascendant_blue_krishna.glb` | Built here (KoC2 fullcolor Nakamura + `reskin_raja.py`) | 433,624 | `481915fbeba1e0a9e5d73aa112b0847f000e6fe0d1485bb761c338f37c4cd725` |
| `glb/ryuji_tatsu_tenryu_fullcolor.glb` | Built here (KoC2 fullcolor pipeline) | 412,828 | `87e99c3d9ed2e9a5ebd63188c47c3fe258e5ccc5e3e5998bdd98b360ac1eb2f6` |
| `glb/shaolin_shadow_nakajima_fullcolor.glb` | Built here (KoC2 fullcolor pipeline) | 415,768 | `62753c7d8c9169585919edf6ed03c3085b0ed8522ea779836454a1303de3a01d` |
| `glb/slick_willy_inoue_fullcolor.glb` | Built here (KoC2 fullcolor pipeline) | 412,252 | `903c0f150e3f8e04b7f4d766ac9edb4ee0097f1df1571a5347dac78b59125c17` |
| `glb/masato_iida_hashimoto_fullcolor.glb` | Built here (KoC2 fullcolor pipeline) | 412,192 | `24460e97f8ffc93c4b0bb44a7ba6c6cbc7bea4f69d21d26f905209efcb83f700` |
| `glb/raja_ascendant_nakamura_fullcolor.glb` | KoC2 fullcolor (un-reskinned source, kept for reference) | 407,600 | `fc860ba7e39e6e532c93124b39885e984d7f352c5d3b74c3f51e39245d82774c` |
| `glb/raja_ascendant_nakamura_tex.glb` | KoC2 glb_tex (face-only texture; SUPERSEDED by fullcolor) | 314,272 | `1001b17469dd9bf929301e60ebef00957dca0f93629a03c235b8504131a1da6e` |
| `glb/ryuji_tatsu_tenryu_tex.glb` | KoC2 glb_tex (face-only texture; SUPERSEDED by fullcolor) | 316,488 | `dc474d1c69edb95ff2dff1c3db4cd50646bdb95f239eaa1eff70b9d3d638487a` |

No purchases. No 2K mod files downloaded (none surfaced). Thinker STL NOT
downloaded (429 — see BROWSER-QUEUE item 7).

## Gates (all staged GLBs — `gate_koc2.py`, adapted from verify_gate.py)

A0 indices, A1 structure, A5 normals/winding (≥99%), A7 skin-complete,
height 1.60–2.10 m: **6/6 staged GLBs PASS, 0 failures** (run
2026-11-22 ~02:20 EST; tenryu fullcolor + blue Raja re-gated after build).
All 55 joints, all prims skinned. Fullcolor = 19/19 textured mats;
glb_tex = 3 textured + 1 flat body mat (white mannequin body — the reason
the tex variants were superseded).

## Renders (all eye-checked by this lane)

In `renders/` — posed arms-down + headshots from the KoC2 fullcolor build
(450×600 / 450×450), plus Cycles front T-pose renders (768×1024) for the
blue Raja + Tenryu:
- Raja Nakamura fullcolor full + head: PASS (recognizable Nakamura, proportions fixed)
- Blue Krishna Raja front: PASS (blue skin incl. face, hair/boots/tights untouched)
- Tenryu fullcolor full + head + front: PASS (thick veteran powerhouse)
- Nakajima fullcolor full + head: PASS (lean strong-style striker)
- Inoue fullcolor full + head: PASS (white/blue-crackle tights)
- Hashimoto fullcolor full + head: PASS (stocky, stern, black/red gear)
- Tenryu glb_tex color render: FAIL (white untextured body) — superseded by fullcolor.

## Key findings (for the parent/coordinator)

1. **glb_tex ≠ textured.** The `glb_tex/` KoC2 GLBs carry ONLY face
   textures; the body is a flat white `koc2mat` (proven by the Tenryu
   color render). Only `glb_fullcolor/` is fully textured. Batch A's
   "textured" Hase/Gedo are glb_tex — face-only. Any lane wiring glb_tex
   GLBs ships white mannequins.
2. **VPW2 "in repo" ≠ usable.** Only 7 VPW2 OBJs are assembled (akiyama,
   izumida, kawada, kobashi, misawa, taue, vader). Maeda/Brody/Hayabusa/
   Tenryu are parts-only; assembly + rig + GLB conversion is owed and
   arcade-side owned.
3. **Public search cannot find 2K mod files.** 12 searches: only CAWs,
   Fire Pro edits, roster lists, guides. PWM (.io, account-gated,
   unindexed) + Smacktalks + Discord are the only routes — see
   `BROWSER-QUEUE.md`.
4. **2K26 stock covers some indie needs:** Vikingo (RS1 AAA DLC),
   Aleister Black (stock) — Tier 4 CAK pulls, not mods.
5. **KoC2 fullcolor batch vs this lane:** this lane built 4 fullcolor GLBs
   itself (nakajima, inoue, hashimoto, tenryu) with the creator lane's own
   script. The nakajima GLB vanished once between build and copy (unknown
   deleter — possibly the fullcolor batch's own cleanup of old-scale
   outputs or a disk sweep); rebuilt and immediately staged. The
   source-truth proportion lane may supersede these GLBs — re-stage if so.
6. **Disk:** workspace ~117G logical apparent-size at ~00:45 EST (quota
   ~143G). This lane added ~2.5 MB staged GLBs + ~4 MB renders; the
   bannon-fresh clone (~500 MB index) was deleted after use.

## Files in this workdir

- `glb/` — 8 staged GLBs (5 wire-ready + 3 reference/superseded)
- `renders/` — 13 eye-checked PNGs
- `wiring/` — `model_sources_new_entries.json`, `file_manifest.json`,
  `NEW_CANON_additions.txt`, `README.md` (landing instructions)
- `BROWSER-QUEUE.md` — 7 browser-task items (PWM, Smacktalks, Discord,
  MMF, Cults3D, Sketchfab/CGTrader/Meshy, Wikimedia retry-later)
- `gate_koc2.py` — Stage A gate for KoC2 GLBs
- `reskin_raja.py` — blue Krishna re-skin (luminance-preserving)
- `build_wiring_payload.py` — wiring payload generator
- `notes/` — Blender logs, re-skin texture extracts
- `downloads/` — empty (failed Thinker STL attempts were 3.4 KB Wikimedia
  error pages; deleted after the 429 was recorded in BROWSER-QUEUE.md)
- `STATUS.md` — this file
