# Bannon — Comebacks, multi-man matches, and ALL the caveats people want back

- Date: 2026-11-22
- Owner: "like comebacks and multi-man matches and all those other caveats you mentioned yeah find ways to do them and wire them up like all those things people were like hey man let's be able to do it or they need to put these back in the game or they should have made this a feature a long time ago we're going to do it all in our game so go do more research on that stuff and make it all possible."
- Source base: `bannon-removed-features.md` (~69 features, last-game verified) + 4 parallel research/wiring lanes run 2026-11-22.
- **Honest status: RESEARCHED + DRAFT BRICKS WRITTEN. Nothing merged, nothing live.** All bricks are pure-logic draft files in `~/workspace/bannon-comebacks-multiman/`; they extend the existing `bannon-wiring-weapons-cages-mitb/BANNON_MATCH_ENGINES.html` and have NOT been appended to `BANNON_v150.html`, NOT branched/PR'd, NOT merged. Live play today is still 1v1 only, ring kit + chop clip 4662. Blockers are listed in §6 — do not present this as done in the game.

## 0. The point, in plain words

2K kept cutting things and then selling the return as a feature. Bannon does all of it, at once, and does it better than 2K did:
- **Comeback is a system, not a slot.** 2K22 cut it to one Payback, once per match. Bannon: a meter, re-earnable, works in multi-man, and anyone can interrupt it.
- **Multi-man is a real engine, not a bigger 1v1.** 16 match configs, pin breakups by any third party, elimination-order log, AI that doesn't pile on, run-ins in any match size.
- **Every removed thing comes back as an option next to the 2K26 form** — never a replacement. If 2K26 does it better, Bannon wires the 2K26 form; if the old form was better, Bannon offers both and lets the player pick.
- **The "should have been a feature long ago" list gets built too** — intergender parity, ref-bump depth, Rumble booking control, MITB cash-in anytime, dynamic crowd, sliders that actually work.

## 1. What was built (files in `~/workspace/bannon-comebacks-multiman/`)

| File | What it is | Size / check |
|---|---|---|
| `BANNON_COMEBACKS_MULTIMAN.html` | Comeback state machine + multi-man match engine; extends `BANNON_MATCH_ENGINES.html` via dependency injection, refuses without it | 948 lines, `node --check` clean, headless self-test **27/27 PASS** |
| `BANNON_GAMEPLAY_SYSTEMS.html` | All removed gameplay systems as opt-in options (reversal stocks, chain grapple, limb targeting, buffs, body HUD data, crawl-to-ropes, minigames, dirty pins, weight, carry/drag, interference, blood, injury) | 932 lines, `node --check` clean, 30-assertion smoke harness passing |
| `BANNON_MATCHTYPES_MODES.html` | Removed match types + modes (Buried Alive, Scramble, First Blood, Lumberjack, Slobber Knocker, RTWM, Story Designer, Create-A-Finisher, GM, MyCareer, Towers, Universe depth, Titantron, music, commentary, Match Creator, Highlight Reel, Community Creations) | 863 lines, 68 exports, `node --check` OK, headless harness passed every section |
| `BANNON_REMOVED_MATCHTYPES.json` | 5 match types + 14 modes: rules, win-checks, engine hooks, status, last game, sources | Valid JSON (36,180 B) |
| `BANNON_COMMUNITY_FEATURES.json` | 40-entry community wishlist registry (id, rank, source+URL, 2K26 status, verified flag, Bannon design, engine hook, clip/asset gap) | Valid JSON, 40 entries, ranks 1–40, **33 build-now / 7 build-later / 0 out-of-scope** |
| `comebacks-multiman-lane.md` | Lane 1 report: sources, rules tables, gaps C-1…C-6, wiring steps | 330 lines |
| `gameplay-systems-lane.md` | Lane 2 report: per-system last-game, exact rules, sources, gaps | 567 lines |
| `matchtypes-modes-lane.md` | Lane 3 report: per-item rules, verbatim source URLs, gaps | 804 lines |
| `community-wishlist-lane.md` | Lane 4 report: ranked table, top-10 design notes, 2K26 baseline, unverified list | 188 lines |
| `CHECKPOINT.md` | VM landing checklist for the comebacks/multi-man brick | 47 lines |

## 2. Comebacks — researched and designed

**History (verified):** 2K14 debuted OMG Moments; 2K15–2K20 Comeback was a Skill — prompt at red health, Square+X, grapple to start, 2–3 button-prompt mini-game, Fan Favorite stretched the window to 16/20/25s. Payback arrived in 2K19 (damage-filled meter, Level 1 minor + Level 2 major). **2K22 cut it to ONE Payback slot, single level, once per match, costing 2 Special bars** — and 2K24 restored two equipped Paybacks but **Run-In and Blackout are still 1v1-only**. Fans call 2K20's Paybacks "cartoonishly ridiculous" and keep asking for OMGs back; the bar to clear is the THQ era, not 2K22. Comeback in multi-man in 2K26: **unverified** — was the 2K22 gap fixed? Unknown.

**Bannon version (better than 2K, not a copy):**
- Every fighter has a meter filling from damage taken; arms at full meter + ≤40% health.
- 3-beat sequence from the fighter's authored moveset; fail → meter 25 + 12s cooldown; **re-earnable after cooldown — no once-per-match cap** (the anti-2K point).
- Payoff: +25% damage/12s, stamina refill, +1 finisher stock; hot-tag instant-ready.
- **Multi-man interrupt rule 2K never had:** any active fighter except the comeback fighter can interrupt mid-sequence (target can also reverse on beat 2+); interrupt wipes the meter and credits the interrupter.
- Brick flags `genericSequence:true` where no authored per-fighter sequence exists yet — the gap is visible, not hidden. (Harness caught and fixed a real bug: `comebackStart` didn't reset `beatStartedAt`, so a re-earned comeback's first beat false-failed on a stale timestamp.)

## 3. Multi-man matches — researched and designed

**2K26 rules (verified):** Triple Threat / Fatal 4-Way / 5/6/8-Way (first fall), Battle Royal, Rumble 10/20/30 (2 start, 90s interval, over-the-top, apron save, elimination mini-game), Chamber 6 (2 start, 4 pods, 5-min intervals, pin/sub in-ring only, last remaining), WarGames 3v3/4v4 (1v1 start 5 min, advantage team at 5:00, alternating every 2–3 min, win only after ALL entered, escape = team DQ), Gauntlet 4–30, Tornado Tag (all legal), Handicap. Tag double-teams: Teamwork +12/17/26%, Double Finisher, Triple Powerbomb, Unicorn Stampede.

**Bannon engine (16 match configs):**
- Pin/sub with breakups by any active third party; first-fall vs elimination resolution; single elimination-order log.
- AI targeting weighted (nearest / weakest / aggressor / grudge / legal-man, anti-pile-on, never own team, no hard-coded "attack the player").
- Camera focus director (cuts on pin-2+, finisher, comeback payoff, elimination, entrant).
- Run-ins in **any** match size (not 1v1-gated), non-legal interferer, ref ejection only once spotted, manager ref-blind window.
- Free-form double-teams (system, not a list) + named team OMGs (Double Finisher, Triple Powerbomb, Corner Stampede) with finisher-stock costs.
- 2K26 values (EntranceInterval, TeamAdvantage, LMS count) are required params that **refuse when null** — never invented; pending Batch A1 Tier 0 decode.

## 4. Removed gameplay systems — all wired as options

Everything is an option alongside the 2K26 default, never a replacement. `createGameplayOptions()` defaults are always the 2K26 form; legacy forms are opt-in. Bannon-default numbers are labelled as such, never presented as 2K values.

| System | Last game | Bannon form |
|---|---|---|
| Chain wrestling / chain grappling | **2K25 RETURNED** (1v1 only, no Giants, max twice/match, Wrench/Switch/Attack/Drive + hotspot race — Jinks/Operation Sports) | Wire the 2K25 form; Bannon lifts the 1v1-only and twice-per-match caps as options |
| Reversal stocks + Major Reversal | **2K20** (Minor 1, Major 2 + weakens opponent) | Option alongside timed reversals; stock count/regen are params (Bannon defaults 3, 0.15/s — unverified in 2K20) |
| Limb targeting | **2K20** as dedicated input; survival in 2K22+ unconfirmed | Aimed grapples: head/arms/legs; facelock direction→limb mapping is a Bannon choice |
| Buff Abilities (Speed / Adrenaline / Tank) | **2K20** | Taunt-to-buff returns; **Adrenaline first — it gates lifting** (deadlift alley-oop work) |
| Body-part damage HUD | **SvR 2009** (4 parts, white/yellow/orange/red) | Rebuild as UI + per-limb damage accumulators |
| Crawl-to-ropes | **2K14** functional; crawl-pin animations last 2K20 | Push toward ropes, prompt initiates rope break |
| Chase submission + timed pin as defaults | **2K20** as defaults; options since 2K22 (chase = red vs blue bars, timed pin = 3 attempts, shrinking/jumping wedge — 2K16 forms) | Offer both minigames as selectable defaults |
| Weapon grapples / weapon finishers | UNVERIFIED last game (absent 2K23, present SvR 2011-era) | Chair-on-head grapples, Conchairto — flagged unverified |
| Dirty pins / ref-vision rope breaks | **2K16**; persistence past 2K16 unverified | Ref sight cone; ref may not see rope breaks / dirty pins |
| Stamina (strict meter) | **2K20**; 2K26 has winded stamina (yellow bar, purple blown-up, no reverse/run) | Both forms offered; working holds regen stamina |
| Working holds | 2K16 | Hold to regen, breakable |
| Carry (4 positions) + dragging | **2K26** still in | Cradle / Powerbomb / Fireman's / On-The-Shoulder; drag to corner |
| Crowd / backstage brawling | **2K26** still in | Depth: crowd as weapon (Def Jam reference), environment finishers |
| Interference / run-ins | **2K26** (Run-In Payback; Bloodline Rules 6 run-ins in 2K25) | Interference budget (Bloodline Rules 6/3); ungated in Bannon |
| Blood | **2K26** (women bleed first in 2K25) | Full parity, incl. intergender (see §6) |
| Weight detection | **2K26** as Sim/Arcade setting; sig/finisher bypass bug | Enforced — **fix the bypass**: signatures/finishers obey weight gates |
| Injury depth | **Never existed in 2K — build it** | Wrestling Empire model: 2 levels, chance scales with single-strike HP loss, post-match DoT, paralysis; no death/dismemberment scope |

## 5. Removed match types + modes — researched and designed

| Item | Last game | Bannon design (key call) |
|---|---|---|
| Buried Alive | SvR 2008 full; Showcase-only 2K16 | Drag to gravesite at ramp top, button-mash throw-in, lid-close with defender timing block, stored-finisher + full-momentum bypass, shovel weapon |
| Championship Scramble | WWE '13 | 5 wrestlers, 20 min, 2 start +1 every 5 min, pin/sub makes scorer interim champion; winner = **last** fall scorer (not most falls) |
| First Blood | 2K14 via Match Creator | No-DQ, first bleed wins; a scrape doesn't count — "a good laceration" required; severity threshold is an owner decision (see §7) |
| Lumberjack | SvR 2011 verified (Cena RTWM Triple Threat Lumberjack), SvR 2010; exact last game unpinned | Face/heel sides, no DQ for ringside lumberjack contact, ring entry risks DQ |
| Slobber Knocker | 2K14 | One health bar, no reset, endless queue to max 100, score = defeated; **NOT gated** behind the 21-win unlock (lane default — owner call, §7). Gauntlet (restored 2K24) is NOT the same thing |
| Road To WrestleMania | WWE '12 (18 months / 3 acts; classic SvR 2009–11 per-superstar 3-month arcs) | Fold into Bannon Story Mode as per-superstar branching arcs, not a separate mode |
| Showcase older formats | Attitude Era ('13, 8 superstars), 30 Years of WM (2K14, 46 matches, 5 eras), Defeat/Defend The Streak (2K14) | Formats as Story Mode chapter packs |
| Create-A-Story / Story Designer | 2K14 (16 verified scene kinds, calendar + branching on winner, 15-CAW share cap) | Build on the 167 `UNI_Action` registry; same build powers Story Mode tooling |
| Create-A-Finisher | 2K14 (up to 10 of ~500 animations; TheGamer's 2K20 claim re-confirmed as error) | Chain up to 10 clips; damage from **final clip only** (owner call, §7) |
| Original GM Mode depth | SvR 2008 ($10M start, contracts 5wk/3/6/9mo/1yr, champion +5 major / +3 other popularity, alternating draft) | MyGM 2K26 verified (7 brands, 50 weeks, $3M–$7M); GM ratings formula labelled Bannon-original |
| MyCareer depth | 2K18 (free-roam hub, Company Man vs Fan Favorite paths, 2K15 face/heel meter, own name — 2K19/20 forced fixed names, 15-year sim) | Free-roam hub + morality + own-name career |
| 2K Towers | 2K20 (Gauntlet one session loss resets to zero / Steps / Central / MyPLAYER Daily-Weekly-PPV; Roman's Reign 16 matches) | Gauntlet reset rule kept; Steps/Central as Bannon-original formats |
| Universe depth | Intros absent 2K24–25, draft cut 2K18, interference-to-start-rivalry cut 2K15, momentum choice cut 2K22; promos restored 2K25 | Show intros + draft + interference-to-start-rivalry + momentum choice, all rebuilt Bannon-original (no 2K26 file exists for intros/draft) |
| Create-A-Titantron | WWE '13 (AVI 320×320 `.enc` historical model; choosing movies in 2K24+ ≠ creating) | Full creator on the branding pipeline |
| Custom music / soundtracks | 2K14 (PC `.pck`/`.wem` swap is the working model) | Bannon ships its own music import |
| Commentary depth | 2K16 (3-man Cole/Lawler/JBL, JR/Lawler Showcase-only, Joey Styles ECW) | Mode-scoped commentary; **refuses without a line bank — no lines invented** |
| Match Creator | 2K14 3-step builder verbatim (Environment / Win Conditions / Rules, cage/table scoping rules) | Full builder; cage-scoping refuse rules kept |
| Create-A-Video / Highlight Reel | Full reel last in WWE '13 (best-supported, not pinned); 2K14 kept only basic Replay | Highlight Reel rebuild |
| Community Creations (offline equivalent) | Servers dead (2K24 sunset 31 Mar 2026) — cannot be pulled | Offline equivalent: local share/import, no live service |

**Two new findings needing repo checks before claiming anything:** (1) a Feb 2026 social video claims 2K26 Universe restored the draft + show intros in spectator mode — single social source, **unverified**; (2) Create-A-Match (custom rules, saveable) **returned in 2K18** — the "Match Creator removed" claim applies to the 2K14 builder and 2K15–17, not every later year; exact scope vs the 2K14 builder is unverified.

## 6. Community wishlist — "should have been a feature long ago"

40 items researched (13 web searches + 1 page fetch: GameDaily, Reddit, Operation Sports, SmackDown Hotel, GameFAQs, GamesRadar, TheGamer, Windows Central, 2K press). **31 verified, 9 flagged unverified.** Full registry: `BANNON_COMMUNITY_FEATURES.json`.

**Headline correction:** several top asks are NOT missing from 2K26 — intergender returned in 2K25, Universe Draft returned in 2K26, double-title matches returned in 2K24, Ref Bump is brand-new in 2K26, 2K26 ships an extensive slider set. The 2026 complaint is **gating, shallowness, or usability**: blood off in intergender, MITB cash-in "complex and frustrating" (GameRant), a crowd with dynamic signs that reviews still call "lifeless", a Universe AI booker that ignores its own settings. Bannon's edge is shipping these ungated, wired, and obeyed from day one.

**Top 10 to build first:**
1. **C01 Intergender, full parity (blood on)** — 2K25 gates blood in intergender; Bannon deletes the gate. Cheapest win on the list.
2. **C02 Referee KO / ref bump depth** — Ref Bump is brand-new in 2K26; Bannon builds the full ref state machine (down/groggy/intimidated/biased) on Wrestling Empire's bias stat. C22/C23/C39 depend on it — build first.
3. **C11 Create-A-Story** — #2 most-requested; tooling already in-repo (167 UNI_Actions); same build powers Bannon Story Mode.
4. **C03 Per-system sliders, wired** — Bannon already has the `K26_SETTINGS_SCHEMA` rows stored-only with no consumer; 2K26's slider list is the template.
5. **C07 Dynamic crowd** — signs/chants/reactions on the momentum meter; #1 presentation complaint in 2K26 reviews.
6. **C06 Rumble booking control** — entry numbers + elimination order sheet; 2K only allows indirect influence.
7. **C04 MITB cash-in anytime, simple** — one button, three choices, no mode-switching dance.
8. **C08 Backstage → parking lot → crowd fighting chain** — one continuous space; 2K26 has transitions but crowd fighting is still "lame".
9. **C10 Injury/suspension/morale engine, Universe-wide** — MyGM-only in 2K26; Wrestling Empire pain model is the reference.
10. **C09 Tag/faction chemistry + faction wars** — creation exists; chemistry is MyFACTION-only in 2K26.

**9 unverified entries (flagged in the brick, do not present as sourced asks):** title unification, count-out/DQ depth, ladder climb speed/stamina link, dive variety, weapon durability, bar brawl (Scrapyard half verified), women's tag depth, multi-man chain wrestling, faction wars as a named ask. Crowd chants specifically still lack a dedicated source.

## 7. Owner decisions owed (do not guess these)

1. First Blood blood-win in Bannon canon (blood-win at all? severity threshold?).
2. Slobber Knocker re-gating — lane defaults to NOT gated behind the 21-win unlock; owner to confirm.
3. Create-A-Finisher final-clip-only damage — lane default; owner to confirm.
4. GM ratings formula values (formula structure is Bannon-original; numbers need owner sign-off).
5. First Blood severity threshold value.

## 8. What is NOT done / gaps (do not claim these)

- **Nothing merged or live.** Draft SIM bricks only; needs the live `playMatch` tick hook + clip resolver before any of it runs in a real match. Wiring steps are in `comebacks-multiman-lane.md` §7: branch `muse/comebacks-multiman-wiring` vs `muse/web-upgrade`, CHECKPOINT first, both deploy lists, append pattern, `phone_play` census.
- **Clip gaps:** authored per-fighter comeback sequences; Rumble elimination clips; Chamber/WarGames entry clips; J_Opponent paired double-team clips (Double Finisher, Triple Powerbomb, Corner Stampede); run-in/ref-ejection clips; chain/lockup, working-hold, submission-hold, pin-cover, crawl, carry, chair/weapon-grapple clips. Cheapest source: clip-name search in the 2K26 banks (4,829 clips) for `Ladder*`, `Cage*`, `Cell*`, `Chamber*`, `OMG*`, `Dive*`, `Ref*`, `Rumble*`, `Manager*`, `RunIn*`, `DoubleTeam*`, `Backstage*`, `Superplex*`, `Bridge*`. Dive-clip gap (poseDive procedural, Frog Splash data-only) and submission-clip gap (no poseHold/poseSub) still block full paired-move coverage.
- **Decode gaps:** `MatchCreatorTables.jsfb` (73,280 B, Tier 0, Batch A1) blocks rule values — bricks refuse rather than invent. `UniverseData.jsfb` is **MISSING** (not just undecoded). EntranceInterval, TeamAdvantage, LMS count refused, not invented.
- **Unverified, needs 2K19 acquisition (owner's own copy, single highest-value pull) and/or live checks:** 2K20 stock count + regen rate; dirty-pin persistence past 2K16; limb-target input in 2K26; Comeback in multi-man in 2K26; weapon-grapple last game; Lumberjack exact last game (≥2011 verified); Highlight Reel exact last year; First Blood standalone vs Match-Creator-only in 2K14; remaining SvR-vs-MyGM gaps.
- **Live multi-man cap unproven:** stage 4 → 8 → 30; comeback HUD not designed yet.
- **Clip-count discrepancy to reconcile on the VM:** task brief says 99 clips landed, memory says 97 (26 motions, 71.1 MB).
- **Highest-leverage wiring jobs:** connect `K26_SETTINGS_SCHEMA` to real consumers (C03 sliders), and build the ref state machine first (C02) since C22/C23/C39 depend on it.

## 9. Build order (recommended)

1. Clip-name search in the 2K26 banks (cheapest source, already in hand in bank form).
2. Decode `MatchCreatorTables.jsfb` (Batch A1) — unlocks rule values for ~10 features at once.
3. Ref state machine (C02) → sliders wired (C03) → Comeback system live → multi-man engine staged 4→8→30.
4. Intergender parity (C01, cheapest win) + MITB cash-in anytime (C04) + Rumble booking control (C06).
5. Removed gameplay systems, in this order: reversal stocks, chain grapple, buff Abilities (Adrenaline first), crawl-to-ropes, chase/timed minigames, dirty pins, body HUD, injury model.
6. Removed match types: Buried Alive (reuse Casket win-check skeleton) → Scramble + Slobber Knocker → First Blood → Lumberjack.
7. Create-A-Story (powers Story Mode tooling) → Create-A-Finisher (on decoded-clip library) → Match Creator → Titantron → custom music → commentary line bank.
8. Universe depth (intros + draft) → GM/MyCareer depth → 2K Towers → offline Community Creations.
9. Dynamic crowd + backstage→parking-lot→crowd chain + faction chemistry/wars.
10. Acquire 2K19 (owner's own copy) — covers most remaining removed systems in one pull.

## 10. Sources

Lane reports carry full URL lists. Headline sources: 2K20 official manual (limb target, buffs, submission/pin options); 2K16 feature summary (chase sub, timed pin, working holds, dirty pins); 2K14 manual (crawl-to-ropes, chain grappling); SvR 2009 manual (body HUD); Operation Sports / Jinks interview (chain wrestling returns 2K25); VGC (reversal stocks 2K20, stamina-tied reversals 2K26); SmackDown Hotel (OMG/Skills lists, 2K26 match types); GameRant (MITB cash-in, ladder guides); GameDaily most-requested 2K26 list; Reddit r/WWE2K sentiment; Wrestling Empire decompiled C# (repo, PR #140 open — injury/pain model, referee bias); VPW2/AKI recomps (grapple engine, rule matrix); Def Jam FFNY recomp (crowd/environment as weapons); Urban Reign recomp (partner commands + double-team grapples).
