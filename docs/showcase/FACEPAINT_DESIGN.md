# Face-Paint Wear-Off — Design + Integration Notes

**Status: UNTESTED.** Design-only phase, written 2026-11-21. The brick
(`facepaint.js`) has had a parse-only syntax check and nothing else: no build,
no test run, no in-game verification. Integrate + test only after Mars gives
the go-ahead.

**v2.0.0 rework (2026-11-21 ~19:10):** Mars's ruling (~18:59) — "paint wears
off based on CONTACT TO THE FACE/HEAD — however it works in WWE 2K is how it
should work, then build on top." The wear model is now CONTACT-DRIVEN: discrete
head/face contact events are the primary driver; fatigue/sweat + match time
are small capped secondaries. v1 (time-weighted formula) is preserved as
`facepaint.v1-time-based.js` (747 lines, sha256
`95a4afc248d9b16962712d4b048e236768854f623bbbf878bfb9236e9d087a9e`).
Everything else — mask, palette separation, canvas composite, deadband,
throttling, kill switches, `registerPaintLayer()`, public API — is unchanged.

**Owner order (Mars, 2026-11-21 ~17:05):** face paint must wear off during a
match like WWE 2K26 does. Toxin (Sting, white/black paint) is the proof case;
the system must work for ALL characters with paint. Models stay as they are —
this changes paint wear at runtime, never the models.

**Files in this directory**

| File | What it is |
|---|---|
| `facepaint.js` (895 lines, v2.0.0) | The brick — a complete fresh `src/modules/*.js` file, ready to drop into `src/modules/` + list in `manifest.json`. |
| `facepaint.v1-time-based.js` (747 lines) | v1 backup — the original time-weighted formula, kept for reference/rollback. |
| `FACEPAINT_DESIGN.md` (this file) | The 2K behaviour model + sources, the design, engine hooks, verification plan. |
| `MANIFEST_ENTRY.md` | The exact `manifest.json` entry + position. |

---

## 1. The 2K behaviour model

### What 2K does (verified sources)

- **2K24 introduced it.** The SmackDown Hotel's 2K24 gameplay-upgrades list:
  "**Face paint** gradually fades during the match."
  — https://www.thesmackdownhotel.com/wwe2k24/
- NamuWiki's 2K24 changelog, same feature: "Changes in paint and makeup status
  depending on the game time. As time passes, the player's paint and makeup are
  removed." — https://en.namu.wiki/w/WWE%202K24
- Titanquisitor's 2K24 review: "better blood and face paint that wears off
  during the course of a match."
  — https://titanquisitor.com/2024/03/15/wwe-2k24-review/
- **2K25 kept it** ("face paint damage isn't new to WWE 2K25… Superstars like
  The Great Muta, The Warrior, and the newly added Umaga display realistic
  damage effects to their face paint over the course of a match").
  — https://gist.ly/youtube-summarizer/unveiling-hidden-features-and-tips-in-wwe-2k25-secrets-revealed
- **2K26 Patch 1.14 (July 22, 2026)** gave Jeff Hardy an "updated face paint
  damage system" (per the 2K Eater showcase summary of the patch) plus an alt
  attire with no face paint (official patch notes).
  — https://support.wwe2k.com/hc/en-us/articles/53680315543827-WWE-2K26-Patch-Notes-1-14
  — https://www.thesmackdownhotel.com/news/wwe2k26/wwe-2k26-update-1-14-patch-notes-for-playstation-xbox-and-pc

### What actually drives the wear (v2.0.0 research, 2026-11-21)

The v1 design knew the drivers in broad strokes (damage, fatigue, time). The
v2 research went after the *mechanism* — what the wear responds to, hit by
hit. Findings, strongest first:

1. **Damage taken is the primary driver — and it chips, hit by hit.**
   Visual Concepts creative director Lynell Jinks, in the 2K24 preview
   interview: the effects include "chipping away at the face paint of
   performers like The Ultimate Warrior as he takes damage over the course of
   a match." "Chipping away ... as he takes damage" is a per-hit, contact
   read, not a clock.
   — https://www.dualshockers.com/wwe-2k24-preview-interview-with-lynell-jinks/
2. **The face being pummeled is named explicitly, alongside sweat.**
   GamingBolt's 2K26 review (MyRise character in gothic facepaint): "with his
   facepaint peeling off in the ring through sweat and having his face
   pummeled, he must have reapplied his makeup before speaking to
   journalists." Two drivers, in one sentence: sweat AND face contact — and
   the joke only works because the paint does NOT recover mid-match; it has
   to be reapplied between segments.
   — https://gamingbolt.com/wwe-2k26-review-slapstick-emphasis-on-the-slap
3. **Damage taken, patchy reveal.** The Smack Network 2K26 guide (Mr. Iguana):
   his paint will "gradually wear off as he takes damage during a match,
   revealing his underlying facial features" — the before/after shows worn,
   patchy paint after taking damage.
   — https://www.facebook.com/reel/1561159065445966/
4. **Fatigue + length are secondary factors.** SportsGamersOnline's 2K24
   review: "CAS face paint appears to degrade over time based on several
   match factors like fatigue and length."
   — https://www.sportsgamersonline.com/games/wrestling/wwe-2k24-pc-review-a-showcase-of-the-immortals-on-the-grandest-stage/
5. **End state: mostly — not fully — gone.** CGMag's 2K24 review: Warrior
   "can have that make-up mostly smeared off by the end of a match." VGC:
   "the Ultimate Warrior's facepaint running off by the end of his match
   with Hogan." WhatCulture's 2K26 review: paint "starts to wear off a
   little as an intense match goes on" (Asuka) — note "intense": a one-sided
   squash doesn't strip it the way a war does.
   — https://www.cgmagonline.com/review/game/wwe-2k24-xbox-series-x-review/
   — https://www.videogameschronicle.com/review/wwe-2k24/
   — https://podscan.fm/podcasts/whatculture-wrestling/episodes/wwe-2k26-review
6. **Longer match = more wear; blood mixes in.** TheKoalition's 2K24 review:
   "The longer the match, the more wear will be displayed on the face paint,
   and the blood will mix in to produce a gory image."
   — https://thekoalition.com/2024/wwe-2k24-xbox-series-x-review
7. **Real-world basis (why the model is physical, not a timer).** The
   Ultimate Warrior himself, in a 1998 interview: his paint is water-based
   acrylic and "typically comes off by the end of a match" — sweat + contact
   wash it off in real life too, which is what 2K is simulating.
   — https://www.facebook.com/reel/1117293734174136/

### Behaviour rules extracted (what Bannon must reproduce)

1. **Gradual, never binary.** Paint fades over the course of a match; there is
   no moment where it swaps off.
2. **Contact-driven, severity-scaled.** Head/face contact is the primary
   driver — each hit chips paint, harder hits chip more (rules from sources
   1–3 above). Body damage does not strip face paint: the driver is the face
   being hit, not HP lost. This is Mars's ruling, and it matches 2K.
3. **Sweat + time are secondary, never sufficient alone.** Fatigue/sweat and
   match length contribute (sources 4, 6), but on their own they only smudge
   the paint — they cannot strip it. A fighter who is never touched in the
   head keeps (visually) full paint.
4. **Patchy, revealing the bare face.** Paint peels/smears unevenly; the base
   face shows through in patches, not as a uniform fade.
5. **Never fully clean mid-match, never recovers mid-match.** Remnants hang on
   in crevices (around the eyes, hairline). A no-paint look exists in 2K only
   as a separate attire (Jeff Hardy 1.14, Ultimate Warrior No Paint in 2K25),
   not as the end state of wear — and worn paint stays worn until reapplied
   between segments (source 2).
6. **Applies to in-game and created characters alike** — so the system must be
   generic (any character whose head carries paint), not a Toxin special-case.

### What 2K does NOT publish (honest gaps)

2K has never published the exact formula (damage thresholds, time curves, or
per-hit numbers), and no community source (Reddit r/WWEgames, Steam forums,
2K forums) has reverse-engineered one — a targeted search on 2026-11-21
found no thread with per-hit numbers. Nobody has published whether body
damage contributes at all (the evidence points to head/face contact only,
but 2K has never said so explicitly). The per-hit increments in §2.1 are
therefore **chosen from the observed behaviour + Bannon's own damage/power
numbers**, exposed as live tunables (`BANNON_FACEPAINT.tune`), and must be
calibrated against real match pacing in verification (§5) — the design
names the pacing targets so calibration is a measurement, not a guess.

---

## 2. The design

### 2.1 Wear value (v2.0.0 — contact-driven)

Per fighter, `wear ∈ [0, 1]`, **monotonic within a match** (paint never
regrows). Reset to 0 at match start (fresh `Fighter` objects every
`startFight()` + an explicit reset hook — see §3).

```
wear = contactWear + fatigueCap * (fatigueExposure / fatigueFull)
                   + timeCap    * (matchT / timeFull)          [clamped 0..1]

contactWear = SUM over head hits of (hitBase + hitSev * severity) * zoneMul [* finisherMul]
  severity  = clamp(move.power / sevPowerRef, 0, 1)   [fallback: clamp(rawDmg / sevDmgRef, 0, 1)]
```

| Knob | Default | What it does |
|---|---|---|
| `hitBase` | 0.03 | Base wear per head/face contact — every head hit chips at least this much. |
| `hitSev` | 0.05 | Extra wear at full severity — a heavy head shot adds up to `hitBase + hitSev`. |
| `sevPowerRef` | 100 | `move.power` that counts as full severity. Power is the severity signal because it is the move's intrinsic stat — it doesn't move when the player retunes `DMG_SCALE` or `FIGHT_LEN`, while raw damage does. |
| `sevDmgRef` | 200 | Fallback severity ref when a move has no `power` (raw damage as the wrap sees it, pre-`FIGHT_LEN`). |
| `highMul` | 1.0 | Standing HIGH head shots. |
| `groundHeadMul` | 0.8 | GROUND hits with `_groundZone === 'HEAD'` (stomps on a downed head). |
| `headbuttMul` | 1.1 | `HEADBUTT`-limb hits — direct face-to-face contact. |
| `finisherMul` | 1.5 | Finisher moves (via `BANNON_GAMEFEEL.isFinisherMove`, guarded). |
| `fatigueCap` | 0.10 | Max wear from sweat/fatigue, ever. |
| `fatigueFull` | 240 s | Fatigue-exposure seconds for the cap (4 min spent fully gassed). |
| `timeCap` | 0.05 | Max wear from match time alone, ever. |
| `timeFull` | 900 s | Official match seconds (15 min) for the cap. |

**What counts as head contact** (in the `applyDamage` wrap): `move.height ===
'HIGH'`, OR `move.height === 'GROUND'` with `move._groundZone === 'HEAD'`, OR
a `move.limb` containing `'HEAD'` (headbutts arrive with NO height at all —
engine line 55357 — so the limb check is what catches them). Body damage
contributes **nothing**. Two guards mirror the core: hits the core ignores
for invulnerability (`opp.invuln > 0`, not down, not forced down — engine
~12428) chip no paint, and contact only counts in the fight state
(`gameState === 'fight'`; deliberately NOT bell-gated — a head shot that
lands in the ring is contact, bell or no bell; the time/fatigue secondaries
keep the full bell gate).

**Pacing at defaults** (verified in a node harness against the real code,
2026-11-21 — see §5 step 0): one normal head strike (power ~55) adds 0.0575
wear; the first chips show after the **2nd** head shot (deadband 0.08); 10
clean head shots ≈ 0.58; a ground head stomp adds ~0.046; a power-120
headbutt adds ~0.088; a head finisher adds ~0.12. A 10-minute competitive
match with a worked head lands wear ≈ 0.5–0.8; a squash with little head
damage lands ≈ 0.2–0.3; a 20-minute war with heavy head work approaches 0.9+.
A fighter who is never touched in the head tops out at **0.15** wear
(`fatigueCap + timeCap`) — a faint sweat smudge past the deadband, never a
strip.

**Why not reuse `parts.head`?** The core `applyDamage` already accumulates
head damage into `opp.parts.head` (0–100) — but it saturates after ~6 head
shots (each adds `dmg*0.8*1.1`), far too fast for paint pacing, and it misses
GROUND head-zone hits entirely (the core only routes HIGH/MID/LOW). The brick
counts CONTACTS, not damage points, through its own `applyDamage` wrap.

**Why not v1's cumulative-damage formula?** v1's `headDmgFull = 150` was
miscalibrated: the wrap sees RAW damage (pre-`FIGHT_LEN` division), and one
clean head strike is ~160–230 raw at `DMG_SCALE` 8 — so 150 raw was ONE head
shot, not 8–12, and the head term would have saturated on the first head
shot. The per-hit model has no such trap, and it matches Mars's ruling and
2K's "chipping away" behaviour directly. `cumHeadDmg` is kept in the state
as a calibration record only; it no longer drives wear.

### 2.2 Wear → visuals (patchy mask)

- **Deadband:** wear < 0.08 shows nothing (no visible pop from the first jab).
  Visual wear `vWear = (wear − 0.08) / 0.92`, clamped 0–1.
- **Mask:** a per-fighter seeded value-noise mask (128×64, seed = hash of the
  look key, so every character wears differently) plus a zone bias:
  - wears FIRST: forehead, cheekbones (high friction, most sweat);
  - wears LAST: eye sockets (paint pools in crevices), hairline, jawline edges.
- **Composite (per redraw):** `BASE` face underneath + `PAINT` layer on top,
  masked so paint survives only where `mask.keep > threshold(vWear)`, with a
  soft ±0.06 edge for ragged peel lines — plus a faint downward smear pass
  (paint streaks with sweat as it wears).
- **Smudge floor:** the threshold is remapped to `[0, 0.96]`, so the top 4% of
  mask values always survive — at full wear the face is bare except paint
  traces in the deepest crevices (rule 4 above).

### 2.3 The two paths (the engine has two bodies)

Discovery runs lazily on the update tick (GLB binds are async) and tries the
GLB path first whenever a model is bound — the procedural body is hidden under
a bound GLB, so the GLB head is the one the player sees. The procedural path
applies only while no model is bound. If the model binds/unbinds mid-session,
discovery re-runs and switches paths (tearing the old pipeline down first).

**Path A — procedural (Maime + alts).** `dressFighter()` gives
`CHAR_FACEGEAR` `facepaint:1` looks a head shell whose material is
`f._paintMat` (already a per-fighter clone) mapped with
`window.__maimePaintTex()` — a **shared cached canvas texture**. The brick
draws FROM that texture into a per-fighter canvas and swaps `f._paintMat.map`
to its own worn `CanvasTexture`. It never writes into the shared texture.
`dressFighter` re-runs on attire changes and resets the map, so the tick
re-asserts the worn texture by cheap reference check.

**Path B — GLB real models (Toxin/Sting — the proof case).** The paint is
**baked into the head mesh's map**; there is no separate paint layer in the
file. The brick:

1. discovers the head mesh (name match `head|face|skull`, else nearest the
   head bone; must score ≥ 8 — a lone whole-body mesh must NOT qualify, or
   wear would smear the entire body texture);
2. detects paint by palette: fraction of paint-like pixels (near-white or
   near-black, low saturation) inside the face zone (u 0.28–0.72, same
   convention as the Maime mapping). Threshold 0.15. Toxin/Sting (white face,
   black sockets/mouth) scores high; a bare skin face scores near zero
   (skin is saturated, R ≫ B). A `PAINTED` registry (`TOXIN`, `MAIME` + alts)
   forces detection for known-painted characters;
3. recovers the bare face by **palette separation**: paint-like pixels in the
   face zone are replaced with skin tone sampled (median) from the texture's
   unpainted margins (neck/sides/back of head), with slight per-pixel
   variation so the skin doesn't read flat. Eyes, brows, lips, shading,
   ears and neck are copied untouched;
4. **clones the head material** and swaps the clone's map to the worn
   `CanvasTexture`. It never mutates the shared original: `_bindFighterGltf`
   banks a pristine clone in the parse cache, and SkeletonUtils clones share
   materials — mutating the original would poison every future bind.

**Palette separation is the fallback, not the end state.** The customization
engine (2K26 CAS paint layer) can register a true separate paint layer per
character via `BANNON_FACEPAINT.registerPaintLayer(key, paint, base)`, which
replaces palette separation for that character. The brick's API is the seam;
the customization lane owns the layer data.

### 2.4 Kill switch + safety

- `window.BANNON_FACEPAINT.enabled = false` → full paint restored, hooks idle
  (while disabled NOTHING accumulates — contact, time, and fatigue all pause —
  so re-enabling mid-match resumes from the wear at the moment it was switched
  off). Same shape as `BANNON_LIFTPHYS.enabled`.
- `window.BANNON_FACEPAINT_OFF = true` (set before load) → module no-ops
  entirely (the `BANNON_SELECT_OPT_OFF` pattern).
- Every hook is guarded (`try/catch`, existence checks, idempotency flags in
  the brick-118 style). A missing engine piece degrades to "paint doesn't
  wear" — never to a thrown error in the fight loop.
- **No `announce()`, no DOM, no on-screen text.** Visual only, per the
  presentation standard.

### 2.5 Performance

- Redraw at most every 250 ms per fighter, and only when wear moved ≥ 0.01.
- Mask threshold loop is 8,192 px; canvases capped at 512 px wide.
- **No `material.needsUpdate` ever** — the brick-118 lesson (version bumps
  stall the GPU driver via `getProgramInfoLog`; measured 918 ms / 14% of frame
  time). The worn texture replaces the original map 1:1 (same `USE_MAP`
  state), so only `texture.needsUpdate` fires — a texture upload, not a
  program recompile.
- The worn texture copies the original map's `flipY` / `encoding` / wrap /
  filters. This matters: glTF textures ship `flipY=false` while
  `CanvasTexture` defaults to `flipY=true` — getting it wrong flips the face.
- Non-painted fighters cost one flag check per tick after discovery caches
  the negative result per model bind. Discovery runs once per bind.

### 2.6 Known limits (stated plainly)

1. **Single-mesh whole-body GLBs can't wear paint** (no isolable head mesh /
   head texture). The brick detects this and leaves the fighter alone. Those
   models need a separate head material (customization-engine work) before
   wear can apply. Toxin's Sting model is expected to have a separate head
   mesh (2K standard) — verification step 1 checks this.
2. **Tainted (CORS-blocked) head textures can't be read.** `getImageData`
   throws; the brick treats that as "cannot wear this head" and leaves the
   fighter alone. Same-origin + `raw.githubusercontent.com` (CORS `*`,
   `GLTFLoader` uses anonymous cross-origin loads) should be fine; verify on
   the real hosting path.
3. **Palette separation is approximate.** It works best for high-contrast
   paint (Sting white/black, Muta, Warrior). A skin-tone paint job would
   defeat the palette test — those characters need a registered paint layer.
4. **The per-hit increments are estimates** from the engine's power/damage
   scale, not measurements (2K publishes no numbers). Calibration is
   verification step 4 — retune `tune.hitBase` / `tune.hitSev` /
   `tune.finisherMul` if a real match strips paint too fast or too slow.
   (v1's `headDmgFull = 150` normalizer was miscalibrated — see §2.1 — and is
   gone; the per-hit model has no equivalent trap.)

---

## 3. Engine hooks found (read-only)

Source: `~/workspace/bannon-v2-playtest-fixes/repo_BANNON_v150.src.html`
(5.4 MB, 80,993 lines; web-upgrade as of 2026-11-21 ~15:18). All line numbers
below are in that file. Nothing was modified.

| Hook | Location | What the brick uses |
|---|---|---|
| `class Fighter` | line 4125 | Constructor: `hp/maxHp`, `stamina/maxStamina` (`profile.stamina * 2`), `parts = { head:0, … }` (line ~4152), `poise`. |
| `let fighters = []` | line 3523 | Top-level; modules share lexical scope, so the brick sees it. |
| `applyDamage(opp, dmg, attacker, move, forceDown)` | line 12420 | Core damage path. `move.height` HIGH/MID/LOW/GROUND; `move.limb`; HIGH hits accumulate `opp.parts.head += dmg*0.8*1.1` (lines ~12437–12441). The brick wraps `window.applyDamage` (brick-118 pattern): each HEAD contact adds a per-hit wear increment via `_applyContact` — severity from `move.power` (fallback: raw `dmg`, which the wrap sees pre-`FIGHT_LEN` division), zone multipliers for HIGH / GROUND-`_groundZone==='HEAD'` / `HEADBUTT`-limb, finisher bonus via `BANNON_GAMEFEEL.isFinisherMove` (defined ~line 67672). The wrap mirrors the core's invulnerability early-return (~line 12428) so ignored hits chip no paint. |
| `BANNON_GAMEFEEL.isFinisherMove(move)` | lines 67672, 67803, 67814 | Finisher detection, used by the core's own hit-stop calls (lines 12285, 12497, 12657). The brick calls it (guarded) for the `finisherMul` bonus. |
| Blood system (precedent) | lines 12488–12497 (core) + 38537–38560 (brick 118 wrap) | Same wrap shape + guard flag (`window.applyDamage._brick118`); head-trauma threshold `parts.head > 60`. The brick's guard flag is `_facepaint`. |
| `Fighter.prototype.update(dt)` | line 5044 | Per-frame tick. Stamina regen here (line 5059: `+18–30/s`). The brick wraps it (precedent: bricks at ~22302, ~24420, ~24516, ~24551) for the time + fatigue drivers. Called from `loop()` line 16356 as `f.update(sdt)` — dt is the combat clock (`sdt = dt * SIM_PACE`). |
| `loop(now)` | line 16238 | Sets `window.__matchLive`, `window.__combatLive`, `window.__officialMatch` every frame. The brick's time driver requires `gameState==='fight'` AND `__officialMatch !== false` (bell-gated, same rule the round clock uses). |
| `startFight()` | line 17254 | Rebuilds fighters (`fighters = [p1, p2]`, lines ~17296), calls `applyCharModels`, `dressFighter`. The brick wraps it (precedent: bricks at ~49591, ~49763) as the reset point. |
| `startRound()` / `roundTimer` | lines 16511, 3525 | Time limit defaults to INFINITE — `roundTimer` is a countdown, not elapsed time, so the brick keeps its own `matchT` accumulator. |
| `buildMesh()` head | lines ~4330–4345 | Procedural head: `seg.head` sphere (r 0.125) sharing `skinMat` (`this.skinMat`, roughness 0.42). |
| `__maimePaintTex()` | lines 7275–7305 | Canvas-painted Maime face texture (512×256, cached singleton `window.__maimeTex`, face centre u=0.5, painted zone u 0.28–0.72). The precedent for canvas face textures + the face-zone convention. |
| `dressFighter(f)` | line 16631; paint shell lines 16680–16698 | `fg = CHAR_FACEGEAR[key]`; if `fg.facepaint`, `seg.head` gets `f._paintMat` (clone of head material) with the Maime texture, `color 0xffffff`, `roughness 0.85`; nose/mouth/jaw/ears hidden. |
| `CHAR_FACEGEAR` | lines 16702–16712 | `facepaint:1` only for `MAIME`, `MAIME_JACKET`, `MAIME_CASUAL`, `MAIME_TATTERED`. **Toxin has no entry** — his paint comes from his GLB, not the procedural path. |
| `TOXIN` roster entry | line 16986 | `Toxin · NWC`, skin `0x8a6a4a`, striker. No Sting/face-paint wiring in the .src.html — the Sting model is bound through the model system (`f.modelUrl`, `_bindFighterGltf`). |
| Sweat system (precedent) | lines 8974–8999 (`applyMesh`) | Skin roughness 0.42→0.18 + metalness 0→0.35 by `(100-stamina)/100`. Note: that `/100` hardcode ignores `maxStamina` (which is `profile.stamina * 2`); the brick uses `maxStamina` properly. |
| `_bindFighterGltf(side, url, name, gltf, reqFighter, reqId)` | line 18392 | Binds the GLB: `f.model = container` (THREE.Group), `f.modelUrl = url`; parse cache banks a pristine clone BEFORE mutation (line ~18395); `container.userData.boneByName` (lowercased bone names), `boneNorm`, `mapped`. The brick reads `f.model` + `boneByName` for head discovery. |
| `updateFighterModel(f)` | line 18675 | Drives the bound model per frame (called from `applyMesh` line 8971). The brick doesn't touch it. |
| `BANNON_LIFTPHYS` kill switch | line 49280 | `window.BANNON_LIFTPHYS = { enabled:true, … }` — the shape the brick copies. |
| Hard-off precedent | lines 1415, 1450 | `window.BANNON_SELECT_OPT_OFF = true` disables the select-opt brick. |
| `announce(text, sub, opts)` | line 16506 | The only on-screen-call route. The brick doesn't use it (visual only). |
| Module marker | line 44755 | `<!--@BANNON_MODULES@-->` — modules inline here, AFTER all core definitions above, so the brick can wrap `applyDamage` / `Fighter.prototype.update` / `startFight` at install. Bricks defined after the marker wrap on top of the brick's hooks; the chain is preserved (every wrap in the file chains via a saved original). |
| THREE version | lines 461–465 | three r128, vendored + CDN fallback. `THREE.CanvasTexture` used in-engine (e.g. line 7305). |

**Manifest (verified via GitHub API 2026-11-21):** `src/modules/manifest.json`
on `main` (the repo's default branch) lists exactly ONE module: `editor.js`
(`BANNON_EDITOR`). There is **no `web-upgrade` branch** on the repo (API 404
"No commit found for the ref web-upgrade") — the parent must confirm the
integration target branch; see `MANIFEST_ENTRY.md`.

---

## 4. How the brick is structured

`facepaint.js` (895 lines, v2.0.0, one IIFE, no dependencies beyond the engine +
three r128):

1. Header contract + `TUNE` (all weights/normalizers/thresholds live-tunable
   via `window.BANNON_FACEPAINT.tune`).
2. `PAINTED` registry (verified keys only: `TOXIN`, `MAIME` + alts) +
   `PAINT_LAYERS` (true separate layers, registered by the customization
   engine).
3. Per-fighter state in a `WeakMap` (dies with the fighter objects each
   `startFight()`), mirrored on `f._facepaint` for debugging.
4. Seeded noise mask + zone bias; thresholding with a soft ragged edge.
5. Palette detection, skin sampling, base-face recovery.
6. Canvas setup (capped 512 px; worn texture copies the original map's
   `flipY`/`encoding`/wrap/filters), the composite (base + masked paint +
   sweat-run smear), restore/teardown.
7. Discovery: procedural path (`f._paintMat`) then GLB path
   (`_findHeadMesh` scoring), once per model bind, negatives cached.
8. Wear model (v2.0.0): per-hit contact increments (`_contactIncrement` /
   `_applyContact`, severity from `move.power`, zone + finisher multipliers)
   + capped fatigue/time secondaries, monotonic wear, throttled redraw, map
   re-assertion.
9. Hooks: `applyDamage` wrap, `Fighter.prototype.update` wrap,
   `startFight` wrap — all with brick-style guard flags.
10. Public API: `window.BANNON_FACEPAINT` — `enabled`, `tune`, `wearOf(f)`,
    `setWear(f, v)` (debug hold for posed renders), `simulateHit(f, dmg, move)`
    (debug: one head contact, no hp loss — same increment math as a real hit),
    `resetFighter(f)`, `restore(f)`, `registerPainted(key)`,
    `registerPaintLayer(key, …)`, `stateOf(f)`, `rediscover(f)`.

---

## 5. Verification plan (once the go-ahead lands)

Do these in order. Nothing here has been run yet.

### Step 0 — Integration checks (before any render)
- [ ] Confirm the integration branch (there is no `web-upgrade` branch on the
      repo as of 2026-11-21 — see `MANIFEST_ENTRY.md`).
- [ ] Drop `facepaint.js` into `src/modules/`, append the manifest entry,
      build with `node scripts/build_web.cjs`, and confirm the built file
      contains `BANNON_FACEPAINT` exactly once and the build's own
      verification passes.
- [ ] Load the built file; console shows the `[BANNON · FACEPAINT v2]` boot
      line and no errors. `window.BANNON_FACEPAINT.enabled === true`.
- [x] **Wear math verified in a node harness (2026-11-21, real code loaded
      with stubs):** 1 head shot (power 55) → wear 0.0575 (below the 0.08
      deadband); 2 shots → 0.1150 (first chips); 10 shots → 0.5750; ground
      HEAD stomp +0.048; power-120 headbutt +0.088; head finisher (×1.5)
      +0.12; maxed-out secondaries with zero head contact → 0.15 cap;
      `resetFighter` zeroes everything; `setWear` hold is monotonic. This
      verifies the MATH only — the visuals, discovery, and in-match wiring
      are still untested (steps 1–6 below).

### Console test commands (in a live match, Toxin = `fighters[1]`)

```js
var FP = window.BANNON_FACEPAINT, f = fighters[1];   // Toxin (painted)
FP.debug = true;                  // logs every head contact + increment
FP.wearOf(f);                     // current wear 0..1
FP.stateOf(f);                    // full state: wear, contactWear, headHits, cumHeadDmg, ...

// Simulate head hits WITHOUT damaging the fighter (same increment math):
FP.simulateHit(f, 180, { power:55, height:'HIGH', limb:'RIGHT CROSS' });
FP.simulateHit(f, 120, { power:60, height:'GROUND', _groundZone:'HEAD', limb:'RIGHT KICK' });
FP.simulateHit(f, 140, { power:120, limb:'HEADBUTT', cat:'STRIKE' });

// Fire a REAL hit through the wrapped applyDamage (damages hp, as in a match):
applyDamage(f, 180, fighters[0], { power:55, height:'HIGH', limb:'RIGHT CROSS', cat:'STRIKE' }, false);
// A body shot must NOT move wear at all:
applyDamage(f, 180, fighters[0], { power:55, height:'MID', limb:'RIGHT CROSS', cat:'STRIKE' }, false);
FP.wearOf(f);                     // unchanged by the body shot

// Posed renders: pin wear, screenshot, release:
FP.setWear(f, 0.5);  FP.setWear(f, 1);  FP.setWear(f, null);

// Live-retune the contact knobs (no reload):
FP.tune.hitBase = 0.04; FP.tune.hitSev = 0.06; FP.tune.finisherMul = 2.0;
FP.tune.fatigueCap = 0.10; FP.tune.timeCap = 0.05;
FP.resetFighter(f);               // fresh paint, zeroed counters
```

### Step 1 — Toxin head discovery (the proof case's riskiest assumption)
- [ ] Start a match as/with Toxin (Sting model bound). In the console:
      `BANNON_FACEPAINT.debug = true`, then inspect
      `BANNON_FACEPAINT.stateOf(fighters[1])`.
- [ ] Expect: `kind === 'glb'`, `hasPaint === true`, `headMesh` named like a
      head, `paintFrac` well above 0.15 (Sting is mostly white/black in the
      face zone). If `hasPaint === false`, check: single-mesh model (§2.6.1)
      or tainted texture (§2.6.2) — the console + `stateOf` will say which.
- [ ] Confirm the bound model looks IDENTICAL at wear 0 (worn texture at
      threshold 0 must reproduce the original paint — screenshot before/after
      enabling the brick and diff by eye).

### Step 2 — Posed renders at wear 0 / 50 / 100% (Toxin)
- [ ] In a paused/posed match, run `BANNON_FACEPAINT.setWear(f, 0)`,
      `setWear(f, 0.5)`, `setWear(f, 1)` and screenshot the face close-up
      each time (same camera, same lighting).
- [ ] 0%: full Sting paint, indistinguishable from the unmodded model.
- [ ] 50%: patchy loss — forehead/cheeks showing skin, sockets/hairline
      holding paint, visible peel edges, faint downward smear. Must read as
      *worn paint*, not a uniform fade and not a clean face.
- [ ] 100%: mostly bare skin in Sting's skin tone, paint traces only in
      crevices (sockets, hairline). Eyes/brows/lips intact (palette
      separation must not have eaten them).
- [ ] Release with `setWear(f, null)` and confirm live wear resumes.
- [ ] Repeat on Maime (procedural path) at the same three stops.

### Step 3 — In-match check
- [ ] Play/simulate a full match (Toxin vs Locomotive — the showcase match).
      Confirm: paint visibly degrades over the match; head-heavy offence
      strips it fast; **body-only offence leaves it (visually) untouched**;
      a fighter who never gets touched in the head keeps full paint no matter
      how long the match runs (secondaries alone max out at 0.15 wear — a
      faint smudge); it never pops or flickers; no on-screen text from this
      system; no console errors.
- [ ] Confirm the first chips appear after the first couple of head shots
      (not after the first jab — deadband 0.08) and that a head finisher
      visibly strips a chunk in one shot.
- [ ] Confirm a bare-faced fighter in the same match is pixel-identical with
      the brick on vs off (no-op path).
- [ ] Confirm a second match starts with full paint (reset works) and that
      switching attires mid-session re-discovers correctly.

### Step 4 — Calibration (measure, then retune if needed)
- [ ] Log `headHits`, `contactWear`, and `wear` at the end of a real match
      (`BANNON_FACEPAINT.stateOf(f)`). If a normal competitive match ends
      below wear 0.4 or above 0.9, retune `tune.hitBase` / `tune.hitSev` /
      `tune.finisherMul` (contact pacing) or `tune.fatigueCap` /
      `tune.timeCap` (secondary pacing) to hit the §2.1 pacing targets.
- [ ] Check the deadband: the first minute of a match with no head contact
      should show no visible paint change; the first head shot alone should
      show nothing (0.0575 < 0.08).

### Step 5 — Performance (phone conditions — the phone is the truth)
- [ ] Profile a match with two painted fighters: frame time vs the brick off.
      Budget: no measurable frame-time regression outside redraw frames;
      redraw frames (≤ 4/s per fighter) must not spike visibly.
- [ ] Confirm no `material.needsUpdate` storms: `renderer.info.programs`
      count must not grow during the match (program recompiles would show
      here).
- [ ] Confirm the kill switch: `BANNON_FACEPAINT.enabled = false` mid-match
      restores full paint within one redraw (≤ 250 ms) with no errors; `true`
      resumes correct wear.

### Step 6 — Edge cases
- [ ] Kill switch before load: `BANNON_FACEPAINT_OFF = true` → module no-ops,
      game plays normally.
- [ ] Model load failure / procedural fallback (`_forceProc`): no errors, no
      paint system activity on a model-less fighter.
- [ ] Multi-round match (BO3): wear persists across rounds within the match
      (same fighters), resets on a new match.
- [ ] Attire swap to a no-paint look mid-session: rediscovery leaves the
      fighter unpainted (no stale worn texture).

---

## 6. Open questions for the parent / Mars

1. **Integration branch:** there is no `web-upgrade` branch on
   `mhvnsnt/Bannon` (404 as of 2026-11-21). Which branch does this land on,
   and is `src/modules/manifest.json` on that branch the same single-entry
   (`editor.js`) manifest verified on `main`?
2. **Toxin's Sting model:** which GLB is the bound Toxin model, and does it
   have a separate head mesh + head texture? (Decides whether Path B works
   as designed or needs the customization engine's paint layer first.)
3. **Calibration authority:** are the §2.1 pacing targets (10-min match →
   wear 0.5–0.8; first chips after the 2nd head shot; a head finisher strips
   ~0.12 in one shot) right, or should paint wear faster/slower? Mars's call.
   All knobs are live-tunable (`BANNON_FACEPAINT.tune.*`) — no code change
   needed to retune.
4. **Customization-engine seam:** the `registerPaintLayer()` hook is ready;
   does the customization lane plan to ship true separate paint layers, and
   on what timeline? (That retires palette separation.)
