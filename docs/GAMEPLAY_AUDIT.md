# BANNON GAMEPLAY AUDIT — BANNON_v150.html vs WWE 2K standard

**PARTIAL / CODE-ONLY AUDIT.** Source audited: `~/workspace/browser_downloads/sess-3089276663/BANNON_v150.html`
(188,940 lines, ~12 MB, single file; header still says v116 at L1–30, code contains v150–v155 bricks).
"Works" below = wired in code with a real call path. It is **not** browser/on-screen proof — nothing here was played.
Crowd, table, and M Spawn builder were excluded per orders.

## Headline verdict

The 1v1 core loop is genuinely built — strikes, grapple lockup→lift→carry→deliver, HP/stamina/momentum,
pin minigame, submission meter, entrances, broadcast camera, rope rebound — and in places it is *deeper*
than 2K (body-part damage, permanent HP, torque-model submissions, strain-break grapples).
What keeps it from playing like 2K is not missing systems, it is **wiring and scale bugs**:
the AI never tries to win (no pin/submission/finisher calls), several numbers still use the old 100-HP
scale against a 10,000-HP pool, whole brick ranges are duplicated in the file, and match types that
say "live" are mostly rule flags riding the 1v1 engine. Fix the top 5 below and the game changes more
than adding any new feature would.

---

## 1. WORKS (in code, real call paths)

| System | Evidence | vs 2K |
|---|---|---|
| Strike system: directional (up/down/fwd/back/neutral) × button, running/corner/apron/grounded/rope-drape/tree-of-woe families, multi-hit moves, crossing-based hit registration (frame-skip proof) | `playerAttack` L16226; families L16400–16494; hit crossing L6843–6850 | Broader context matrix than 2K; no combo strings (2K light/heavy chains) |
| Grapple: lockup → front/rear matrix (button×direction×modifier) → lift (stage 2) → carry/rotate (stage 3) → directional deliver; struggle mash feeds grip strain; strain-break reversals | `startGrab` L11382 (range 1.6 m), `GRAPPLE_MATRIX` L11433, stages L16317–16361, struggle L16254–16283, brick L17143 | 2K has no carry-and-aim; this is closer to MDickie/Def Jam and is a strength. No chain-wrestling/minigame at lockup |
| Damage/HP: `applyDamage` funnel, body-part accumulation (head/ribs/arms/legs/spine), permanent-damage cap on regen, adrenaline/poise, blood (random + deterministic cut value), hit-stop, damage numbers | L13633–13760; parts L13647–13659; hpPerm L13645; regen cap L5605 | Deeper than 2K's body-damage model. See scale bugs in §2 |
| Momentum/signature/finisher economy: signature at 50 banks a stored finisher (max 3), finisher at 100 or banked, named per-character finishers, grapple finishers auto-run grab→lift→deliver | L16534–16591; HUD flash L21542–21548 | Matches 2K's meter logic, plus banking. Discoverability is the problem (§2) |
| Pin: needle/zone kickout minigame, zone width + needle speed scale with victim HP, AI kickout rolls, ref LoS-gated count, rope break, illegal-pin wave-off, roll-up expiry, near-fall run-in trigger, 3-count declares winner | `startPin` L21916–22134 | At/above 2K standard on paper |
| Submission: torque model (crank vs resist, joint rotation past limit drains limb HP, tap = constraint failure), rope break, powered-out if strain never built, escape needle | `_v77StartSubmission` L21777–21914 | More simulation than 2K's minigame. Finish logic is broken in normal matches (§2) |
| Reversal: timed window on DODGE/REV button, mistimed lockout, AI rolls reversals from stamina, stun mash-out | L45194–45299, wired L21462 | 2K-parity design |
| AI opponent: behavior tree — block reaction, self-preservation/retreat/breather, ground-and-pound, clinch grapple chance, mid-range strikes, aerial climb/dive, footwork/strafe; per-fighter DNA (aggression/defense/range/grapple/risk) + 3 difficulty levels; zone follow/return so it pursues outside and comes back | `buildBehaviorTree` L14356–14651; `updateAI` L14653; DNA L29746–29805; difficulty aggro `[0.4,0.6,0.85]` L14471 | Solid mid-match AI. It never tries to *finish* (§2 #1) |
| Controls (touch): left joystick + right APEX/crane stick (grapple lift/twist, dive flip, position flicks), 6 action buttons, ZONE (LB-equivalent context pill: pin/sub/whip/climb/exit/rise), RUN/MOD pills | DOM L2829–2849; joystick L21377–21406; crane L21408–21451; buttons L21453–21470; ZONE L21472–21620+ | More inputs than 2K mobile-style; labels are PlayStation shapes, not A/B/X/Y (§2) |
| Controls (keyboard): WASD/arrows move, J/K/L strikes, U uppercut, G grab, F block, T taunt, Tab ZONE, V submission, Shift/H reversal, Esc/P pause | L21318–21371, L45294 | Playable; no remapping, no gamepad (§3) |
| Camera: broadcast hard-cam (midpoint track, separation zoom, portrait pull-back, breathing), action cam, entrance shot override, shake/punch spring/FOV kick, free cam | `updateCamera` L15793–15918 | 2K-like. Only frames fighters[0]+[1] (§2) |
| Ropes/ring: verlet rope sim + Rapier rope chains (12 ropes), rope rebound + springboard, Irish whip + hammer throw over top, apron/floor zones, corner climb/perch/mid-rope dives, post/barricade impact damage | L17618–17620; rebound L14746–14755; whip L21603–21631; `BANNON_ROPES_RAPIER` L101460+; env contact L45024+ | Above 2K on rope physics. Rope *lean/rebound animation* still partial per own taxonomy L11477 |
| Entrances: sequential one-at-a-time walkouts (challenger first), ramp walk, skip chip, bell after entrances (phase gate), sneak-attack breakout, victory pyro at true match end | `BANNON_WALKOUT` L95629+, `BANNON_ENTRANCE_SEQ` L98800+, phase gate L17591–17608, breakout L16238–16252 | 2K order of operations. Needs browser proof — code comments record it failing repeatedly before (L98800–98827) |
| Match flow: rounds (single/BO3/BO5), round timer + time-up decision, Iron Man 180 s, multi-man spawn (Triple/Four-Way/Royale 6) with nearest-living targeting, elimination, mini HP bars | L17834–17888; multi-man L44894–45021 | Elimination = KO-based only; no over-the-top-rope Royale elimination (§3) |
| Referee: moves in to count pins, LoS/down states hold the count | L21954, L21987–21993 (`BANNON_REF.canCount`) | 2K-parity concept |

## 2. BROKEN / UNWIRED / PLACEHOLDER (grep evidence)

| # | Defect | Evidence | Effect in game |
|---|---|---|---|
| B1 | **AI never pins, submits, or finishes.** The only `startPin`/`_v77StartSubmission` callers are player input (ZONE/V key). Core BT has no pin/sub/finisher/taunt/weapon node. Finisher code exists only in `playerAttack`. | Callers: L21361, L21578–21591, L88439 (wrapper). BT nodes L14356–14651 — none. | AI can only win by KO (hp→0). No near-falls against the player, no submission defense, matches end one way. Biggest single gap vs 2K. |
| B2 | **HP scale mismatch (100 vs 10,000).** `maxHp = profile.maxHp*100` (~10,000) but: submission landed = −120 HP, legacy PIN path = −180 HP, AI "injured" = `hp<28`, breather = `hp<22`, several bricks set `hp=100` / −40 / −60. | L4494–4495; L21871, L21882; L14396, L14420; L47759, L47962, L48107 | Submissions do ~1% damage in normal matches; AI self-preservation/retreat/breather effectively never trigger until death — AI fights at full aggression to 0 HP. |
| B3 | **Submission is not a finish outside SUBMISSION match type.** Landed hold only zeroes HP + declares winner when `matchType==='SUBMISSION'`; otherwise −120 HP and play continues. Legacy `_v77` PIN path likewise −180 HP, no declare. | L21869–21883 | In a normal match you cannot win by submission — a core 2K win condition is missing. (Proper `startPin` path does finish, L22043–22052.) |
| B4 | **Duplicated brick ranges.** Whole systems appear twice ~35.8k lines apart: `BANNON_WALKOUT` L95629 & L131761 (400/402 lines identical), `BANNON_ENTRANCE_SEQ` L98800 & L134924, `BANNON_ROPES_RAPIER` L101460 & L137584, `startFight(target…)` L81487 & L117243, pin wrappers L88450 & L124242. ~20,820 extra copies of long lines file-wide. | grep positions above | Double parse/boot cost on phone, second copy silently overwrites/wraps the first (the exact bug class the entrance comments describe), fixes applied to one copy may not be the live one. |
| B5 | **`applyDamage` crashes on null attacker.** Guards `attacker &&` at L13642, then unguarded `attacker.squash` L13667 and `attacker.x` L13679 — but callers pass `null` attacker. | L53365, L81158, L81169 | Those hits (thumbtacks, vehicle, slip) throw mid-funnel: damage already applied, feedback/KO check after the throw never runs. |
| B6 | **Camera ignores fighters 3+.** `updateCamera` frames only `fighters[0]`/`fighters[1]` midpoint + separation. | L15798–15800 | Triple Threat/Four-Way/Royale: extra wrestlers fight off-screen. |
| B7 | **"Live" match types that are flags, not systems.** HARDCORE/ANYWHERE "live" because pins were never zone-gated and no DQ/count-out exists to disable; TABLES/TLC/CAGE depend on breakable/cage bricks; SUBMISSION finish only in its own type (B3). Own comment admits it. | L44574–44584, esp. L44580, L44583 | Menu promises 2K stipulations; several play as plain 1v1 with a label. |
| B8 | **No count-out, no DQ in normal matches.** Rules tables declare `countout:true, dq:true` and HUD prints "DQ ON · COUNT-OUT ON", but no outside-count or DQ enforcement exists in the match engine (only roam flee check + illegal-pin wave-off). | L2956, L79855–79857, L44583 comment; no count-out caller in match code | Stall outside forever; weapons/illegal acts have no cost. 2K enforces both. |
| B9 | **Finisher/signature undiscoverable + free SPECIAL.** Finisher needs MOD+SPECIAL at 100 (or banked); signature MOD+jab at 50. Plain SPECIAL = biggest strike, free, no meter. HUD flashes "finisher ready" at ≥98 but the move needs ≥100 + modifier. | L16505–16522, L16538, L16564–16565, L21546 | Players mash ★, get a big strike, never see named finishers; meter economy is bypassed. |
| B10 | **Touch labels aren't A/B/X/Y.** Buttons are □ LIGHT ATK / ✕ HEAVY ATK / △ STRIKE+ / ○ GRAB / ◇ DODGE-REV / ★ FINISHER. | L2833–2838 | Boss asked for A/B/X/Y layout; current glyphs read PlayStation and don't map to the grapple-deliver comments that already say "slam (A) / drop (B) / toss (Y) / thrust (X)" (L11535–11537). |
| B11 | **SIM_PACE = 1.8 speeds the sim up while comments say slowed/weighty.** Combat+physics run at `dt*1.8`; input/camera real-time. | L17581–17582, L17638 | Everything (AI timers, grapple stages, stamina) runs 80% fast vs tuning assumptions — likely contributor to "animations too fast" reports. Verify intent. |
| B12 | **Own atlas admits partials:** pin/sub minigames "todo" (stale — they exist), striking counters todo, finisher store todo (stale), crowd-momentum coupling todo, ground positional game todo, springboard vault anim todo (later marked live L11524 — docs contradict). | L26441–26501, L11476–11482 | Internal status docs can't be trusted; each system needs the code check done here. |
| B13 | **Placeholder/dead code:** `BANNON_ENTRANCES` defined twice, zero callers, wrong unit system (z=−500); retarget seam "NOT IMPLEMENTED" L154392; decal-on-GLB TODO L167563; MODEL UNAVAILABLE fallbacks. | L95629–95640 comment; grep counts: placeholder 591, fallback 497 | Dead weight + boot cost; risk of a future caller invoking the broken entrance module. |

## 3. MISSING vs WWE 2K

| Missing | Notes |
|---|---|
| Tag team (live:false), Ladder (live:false — despite ladder bricks existing), Gauntlet, I Quit, Casket, Inferno, Stretcher, King of the Pit | L44568–44589; shown dimmed "(soon)" L44752 — honest, but 8 of 21 menu types are unplayable |
| Gamepad support | `gamepad` count = 0 in file. 2K is pad-first; phone + pad is the natural setup here |
| AI match psychology: pin attempts, submission attempts, finisher use, taunting, weapon use, apron/tag logic, comeback/payback triggers | B1; payback list exists in select screen L44604, trigger wiring not found in BT |
| Royal Rumble rules: timed entrants, over-the-top elimination | Royale = 6-man KO elimination, all start at once L44905, L44931–44942 |
| Hell in a Cell, Elimination Chamber, WarGames, Money in the Bank | Not in catalog at all |
| Chain wrestling / lockup minigame, limb-targeting grapple menu | Lockup goes straight to position pick |
| Combo strings (light×3, heavy chains), strike-grapple combos as input strings | Multi-hit moves exist; input chaining is mash-any-button (zero gate L6716) |
| Weapon wheel / under-ring weapon pull, weapon grapples | Weapon props + grip IK exist (L39944+, L45120+); no 2K-style pull-from-under-ring flow found |
| Manager interference as gameplay, mid-match run-ins as a system | Run-in trigger exists at near-fall L22040; manager is a select-screen slot L44601 |
| Create-a-match rules editor (2K custom rules), difficulty sliders beyond 3 levels | Difficulty = 3-step cycle L22363 |
| Entrance customization per wrestler (music/video/pyro timing) as player-facing editor | Entrance kit front-end exists L99160+; not audited (assets) |

## 4. FPS / PERF (visible in code)

- **File/boot:** 188,940 lines / ~12 MB HTML parsed every load, with duplicated brick ranges (B4) and
  611 `console.log`, 169 `setInterval`, 474 `addEventListener`, 528 `setTimeout` registrations.
  Many bricks poll on intervals (match rules 250 ms L44978/L44988, env contact 120 ms L45037) instead of the frame loop.
- **Render:** `setPixelRatio(min(dpr,2))` L14789, PCFSoft shadows always on L14791, UnrealBloom composer
  L22762–22780 — heavy stack for phones; `BANNON_PERF` tiers exist to claw it back (L1674, L22772) but start high.
- **Loop:** real-time kept only to 10 fps, below that slow-motion (L17533–17545); comments record ~2 fps on a
  throttled phone (L6843) and GLB bind 10.5 s at 1.7 fps (L20459). Hit registration is frame-skip-proof; AI/physics feel is not.
- **Per-frame allocations:** camera allocates `V3(...)` vectors every frame (L15855–15857, L15868–15869);
  HUD writes DOM widths every frame (L16601–16606). Small, but on top of verlet+Rapier+cloth+ropes per frame (L17614–17620).
- **Save churn:** active-fight state saved every 30 frames during matches (L17681–17686).

## 5. TOP 10 FIXES (priority order)

| # | Fix | Type |
|---|---|---|
| 1 | **AI tries to win:** BT nodes — pin when opp down + hp low, submission when limb worked, finisher at 100/banked, taunt when safe. Reuse `startPin`/`_v77StartSubmission` (they already handle AI victim; need AI attacker + player escape). | Local code only |
| 2 | **Fix HP scale everywhere:** replace absolute thresholds/damage (28, 22, 120, 180, 40, 60, hp=100) with `maxHp` fractions. One grep sweep: `hp<`, `hp -`, `hp = 100`. | Local code only |
| 3 | **Submission finishes in any match** (tapout = win, like pin 3-count); delete/route legacy `_v77` PIN path into `startPin`. | Local code only |
| 4 | **De-duplicate the file:** remove the second copy of each doubled brick range (B4), keep the later/live one, diff before deleting. Biggest boot/FPS win available. | Local code only — needs browser proof after (boot + one match) |
| 5 | **Guard `applyDamage` null attacker** (B5) + audit other funnel assumptions (`move` required). | Local code only |
| 6 | **Camera frames all fighters** (centroid + max separation of living fighters), not just [0]/[1]. | Local code only |
| 7 | **Count-out + DQ enforcement** to match the HUD/rules promise, or change the HUD text to honest rules. Count-out is ~30 lines on the existing zone system. | Local code only |
| 8 | **Controls pass:** A/B/X/Y labels on touch buttons, plain SPECIAL gated by meter (or relabel), finisher prompt shows the actual input (MOD+★) when ready, gamepad polling mapped to same `playerAttack`/joy inputs. | Local code only |
| 9 | **Honest match-type menu:** either wire Ladder (bricks exist) + Tag, or trim menu to what's real; make HARDCORE/ANYWHERE mean something once #7 lands. Royale: over-the-top elimination. | Local code; Tag/Ladder need browser proof |
| 10 | **Perf default-down on phone:** pixelRatio cap 1.5, bloom/shadows off until perf tier proves headroom, kill interval polling into frame loop, remove console.log spam. | Local code; needs phone/browser proof |

**Needs assets:** none of the top 10. Entrance music/video per wrestler, weapon meshes, and
per-character finisher animations are asset work and sit behind fixes 1–3 (they only matter once
the AI uses finishers and submissions end matches).
**Needs browser proof:** everything marked "works" — especially entrances (code history says they
failed silently for weeks), multi-man spawn, pin/submission meters on touch, and post-dedup boot.

## 6. One-line summary per area

- **Grapple/strike:** built deep, better than 2K in carry/aim, weaker in combo structure.
- **HP/damage/win:** damage model strong; win conditions half-wired (pin yes, submission/KO only, count-out/DQ no).
- **AI:** fights well, never finishes — the #1 fix.
- **Controls:** complete on touch+keyboard, mislabeled, no gamepad, finisher input hidden.
- **Camera:** 2K-style broadcast, blind to fighters 3+.
- **Ropes/ring:** physics ropes + rebound + whip + zones — a strength.
- **Entrances:** correct order on paper, longest history of silent failure — prove on screen.
- **Match types:** 13 "live" of 21; several are labels on the 1v1 engine.
