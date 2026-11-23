# Bannon — Removed WWE 2K Gameplay Systems (research)

- Date: 2026-11-22
- Lane: removed **gameplay systems only** — not ladder/cage spots, not modes. (Ladder/cage finishers and spots are a separate lane.)
- Owner question behind this lane: what was the last 2K game where you could do finishers off ladders / off the cage and all the extra things everyone complains they took out — research all the stuff people complain got taken out, pull it from those games and wire it up.
- Method: web search (GameRant, Operation Sports, The SmackDown Hotel, VGC, IGN-review syndication, 2K20 official manual, RealSport101 controls guides) + workspace inventory check.
- Rule followed: no last-game claim invented. Where sources conflict, the conflict is stated and the best-supported answer is given.
- Status key used below: **REMOVED** = gone from the current line (2K25/2K26) · **RETURNED** = was removed, is back in 2K25/2K26 · **STILL IN** = never removed (complaint is about depth, not absence) · **REDUCED** = present but stripped down vs its last full version.

## Headline correction

The 2K22 reboot (2022) is the big cut line, not 2K20. 2K22 removed, in one pass: the stamina meter, reversal stocks, chain-wrestling minigame, working/rest holds, the chase submission minigame (as default), the timed pin (as default), the Abilities/Skills/OMG Moments system, and backstage OMG moments. Several of those have since come back: chain wrestling returned in **2K25**, tired finishers/fatigue returned in **2K23** (patch 1.10), stamina returned in a new form in **2K26** (tied to reversals). So "last game it was in" and "last game before it was removed" are different answers for several systems — both are given per feature.

## Sources in hand (workspace, verified 2026-11-22)

| Source | Status in workspace | What it covers for this lane |
|---|---|---|
| **WWE 2K14 recomp** (`bannon-sdks/wwe2k/wwe2k14-recomp`, BSD-3-Clause per survey) | IN HAND | Chain grappling, limb targeting (R1/RB), OMG debut era, crawl-to-ropes submissions, catapult catch finishers |
| **WWE 2K16 PC recomp** (`bannon-sdks/wwe2k/wwe2k16-pc`) | IN HAND | **Best single source for the removed sim systems**: working holds, improved chain wrestling, reversal stocks, new pin + submission minigames, dirty pins / ref-may-not-see rope breaks, run-ins |
| **WWE 2K26 files** (2K26 base in Bannon) | IN HAND (partial) | Options schema `K26_SETTINGS_SCHEMA` lists weight detection, stamina mode, submission/pin minigame, trading blows, chain wrestling, rope break rows — **schema only, no engine consumer in Bannon** (PR #170). 97 clips landed, 4,829 clips in 26 banks, 4,779 not yet decoded — carry/drag/pin/sub clips, if any, live in those undecoded banks |
| **WWE 2K19** | NOT IN HAND as a game dump — only `bannon-2k19-texture-hunt.md` found; treat as not in hand pending verification | 2K19 is the last pre-reboot game and the last full version of most systems below; acquiring it (or its move/clip data) is the single highest-value pull for this lane |
| **TNA Impact PS2** (`bannon-tna-impact-ps2`, split pieces + `reassemble.sh`, 3.5 GB rar) | IN HAND | TNA's own grapple/weight/crowd systems as a secondary reference, not a 2K source |
| **VPW2 / No Mercy recomps** (`bannon-sdks/aki`, VPW2 v0.3.2 GPL-3.0; VPW2 move library 14,118 moves) | IN HAND | AKI grapple engine (weak/strong grapple, timed reversals, Spirit meter), VPW2 rule matrix (Ring Out 10/20, Rope Break, Blood/Ref Stop, Interference, TKO) — the best working rule-system reference in hand |
| **Def Jam: Fight for NY recomp** (FFNY v0.3.7 GPL-3.0) | IN HAND | Crowd-as-weapon / environment brawling, the brawl layer 2K26 lacks |
| **Wrestling Empire decompiled C#** (Bannon repo, PR #140 open) | IN HAND | Limb damage, pain 0–10, reversal-hold strength, DQ-witness rule, referee bias, pin/count-out ticks — best non-2K resolver reference |
| **KoC2** | NOT usable yet (0 decoded, MVS bitstream longest pole) | RPS clutch grapple grammar — future, not a source today |
| **Tekken (King .tkmvst only)** | IN HAND, narrow | Throw/paired-move frame data only; not a source for these systems except weight-gated throw logic as an analogy |

---

## 1. Chain wrestling / chain grappling

- **What it is:** opening lock-up minigame — collar-and-elbow tie-up, headlocks, wristlocks, body locks. Two players hunt a moving "sweet spot" (rotating stick / circles); first to find it advances to the next stage of a branching hold tree (pie-slice choice), loser can break it. Sets match pace: slow technical start instead of opening with strikes.
- **Last 2K game it was in:** **WWE 2K25 (2025) — RETURNED.** Creative Director Lynell Jinks to Operation Sports: trigger by holding grapple, 1v1 only, "little circles similar to how it was last introduced in our game, 2K19 or 2K20… it's back, and better than ever… fans have been asking for it ever since we took it out." Bleacher Report's 2K26 review confirms it carried into 2K26 ("last year added chain wrestling… fleshing out that is perhaps the biggest thing 2K26 can do now").
- **Last game before removal:** **WWE 2K19 (2018).** GameRant: "an excellent mechanic featured up to WWE 2K19 was chain wrestling… removed from WWE 2K20 onward." 2K15 introduced it (current-gen), 2K16 improved it (ties, clean break / cheap shot on tie).
- **How it worked:** 2K15–2K19: automatic at match start on current-gen (2K17 made it non-automatic — only on simultaneous grapple), rock-paper-scissors-style analog minigame; winning stages deal damage / drain stamina, ties allow a clean break or a heel cheap shot.
- **Source in hand:** 2K16 recomp (improved chain wrestling + ties) is the best in-hand build; 2K14 recomp (original chain grappling). 2K26 Options schema has a chain-wrestling row but no engine consumer in Bannon — wire from the 2K16 recomp + 2K25 design (hold-grapple trigger, 1v1-only gate).
- **Status:** RETURNED in 2K25/2K26 — Bannon's job is wiring, not recovery.

## 2. Carry system (carrying opponents, fireman's carry positions)

- **What it is:** pick a weakened opponent up and walk them around in a held position, then drop/throw them onto a chosen spot (steps, post, table, barricade, out of the ring) or convert into a move mid-carry.
- **Last 2K game it was in:** **WWE 2K26 — STILL IN, never removed.** 2K26 drag/carry guides (GamerBlurb, 2026) describe carry vs drag as a live mechanic.
- **How it worked:** limited carry existed in older games; **2K18 (2017) reworked it** into a full system — 4 base positions from the grab: Cradle (R1+down), Powerbomb (R1+up), Fireman's Carry (R1+left), On-The-Shoulder / Oklahoma (R1+right); walk with left stick, interact with landing spots, turn a qualifying move into a carry mid-move (R1). 2K22 kept it (R1/RB + direction from grab).
- **Source in hand:** 2K26 clip banks (undecoded — carry-position clips, if present, are in the 4,829); 2K16 recomp predates the 2K18 rework, so it is **not** the source for the 4-position system. No 2K18/2K19 dump in hand — that is the gap if Bannon wants the full 2K18 version rather than the 2K26 version it already has the schema for.
- **Status:** STILL IN. The complaint here is not absence; do not spend recovery effort on it — wire what 2K26 already has.

## 3. Limb targeting / body-part damage system depth

Two different things are conflated under this heading — split them:

### 3a. Limb targeting (aimed grapples)

- **What it is:** from a front facelock or grounded opponent, choose a body part (head / arms / legs) and attack it specifically, wearing it down so a matching submission finisher (armbar, Figure-Four, Yes Lock) finishes the job in one application.
- **Last 2K game it was in:** **WWE 2K20 (2019)** as a dedicated input, per the official 2K20 manual (Ground: hold RT + X standing at head/arm/legs; Front Facelock: hold + stick direction + press). 2K19 had the clean version (RB/R1 + face button: A/X legs, Y/▲ head, others arms). 2K20's remap made it awkward (analog + position-dependent) and reviewers called it the biggest casualty of the control remap. **No source found confirms the dedicated limb-target input survives in 2K22+** — limb *damage* still exists (2K23 patch 1.10: "limb damage not being accurate"), but the targeting *input* is not documented in 2K22–2K26 controls guides. Treat as removed after 2K20, flag as "not conclusively confirmed absent in 2K26 — needs a live check".
- **Source in hand:** 2K16 recomp (limb targeting era) + 2K14 recomp (R1/RB limb targeting). No 2K19/2K20 dump in hand.
- **Status:** REDUCED, probably REMOVED as an input after 2K20.

### 3b. Body-part damage HUD (coloured body diagram)

- **What it is:** HUD figure showing per-body-part damage; the part flashes as it takes damage, yellow (minimal) → orange (moderate) → red (maximum); more damage to a part = easier submission on that part.
- **Last 2K game it was in:** **WWE SmackDown vs. Raw 2009 (2008)** — Wikipedia: "taken out of WWE SmackDown vs. Raw 2010. Now the only way to tell how damaged the opponent is to watch their physical body actions." This is the oldest removal on this list and the one fans mean when they say "bring back the body damage meter."
- **Source in hand:** no SvR-era recomp in hand. Closest in-hand proxies: Wrestling Empire's limb-damage + pain model (decompiled C#), and the 2K26 Options schema (no body-diagram UI in hand). Rebuild as UI + per-limb damage accumulators, not a file pull.
- **Status:** REMOVED (2009).

## 4. Comeback / fighting spirit mechanics

- **What it is:** when significantly damaged, trigger a scripted comeback sequence — a burst of strikes (the "Hulk up" / Cena "you can't see me" sequence) that turns the match around. "Fighting spirit" is **not** a named 2K mechanic; the closest named things are Comeback (ability/payback) and Resiliency (instant kick-out). Do not go looking for a "Fighting Spirit" system in 2K files — it does not exist under that name.
- **Last 2K game it was in:** **WWE 2K26 — STILL IN as a Payback, REDUCED.** 2K22 moved Comeback from Abilities to Paybacks (one Payback slot per superstar; "perform a comeback sequence when significantly damaged", assignable in Create-A-Moveset; GamePur's 2K22 list: "inflict persistent damage with strikes for a short period"). Dexerto (patch 1.15, June 2022): "Multi-Man Matches continue to lack Comeback" — it was 1v1-gated/broken in multi-man in 2K22.
- **How it worked (full version, 2K15–2K20):** an Ability with its own meter/trigger; "Fan Favorite" ability lengthened the window to complete the comeback sequence. In 2K22+ it costs your single Payback slot, so you cannot have Comeback *and* Resiliency/Low Blow/Run-In.
- **Source in hand:** 2K16 recomp (Ability-era Comeback + Fan Favorite). 2K26 base: Payback system exists; multi-man Comeback gap is a wiring bug to fix, not a recovery.
- **Status:** REDUCED — full version last in 2K20; Payback version survives.

## 5. OMG Moments as a system

- **What it is:** a gated system of spectacle moves — Skills/Abilities/OMG Moments assigned per superstar. With a finisher stored, in a specific spot/situation, trigger a huge spot: ring-breaking superplex (match ends by KO), apron powerbomb, barricade breaker, announce-table finisher, Coast to Coast, backstage locker/office/desk spots.
- **Last 2K game it was in:** **WWE 2K20 (2019)** as a system. Introduced in WWE '13, expanded as Skills from 2K15. The SmackDown Hotel's 2K22 guide: "the term 'OMG Moments' was removed from the game series back in WWE 2K22" — most moves survived as universal abilities or regular moveset moves, but the *system* (assignment, gating, backstage set) is gone.
- **What was actually lost in 2K22:** all **backstage OMG moments** (Locker Powerbomb, Locker Superkick Combo, Office Table Powerbomb/DDT, Breaker Box Spear, TV Monitor spots) — gone because 2K22 built a new backstage area; plus as assigned moves: Unicorn Stampede, Shield Triple Powerbomb, Samoa Joe Powerbomb-into-Boston-Crab, Cesaro Swing (King of Swing) as an OMG. The ring-break superplex survives as "Ring Breaker" (Super Heavyweights only, opponent very damaged, top-rope seated).
- **Source in hand:** 2K16 recomp (Skills-era OMG system) is the in-hand source for the gating/assignment logic; the *clips* for the spots live in 2K26's undecoded banks if 2K26 still ships the moves as regular moves (most do — verify per move), and in no 2K19/2K20 dump in hand. Backstage spots need the old backstage geometry, which no in-hand source has — rebuild against 2K22+ backstage.
- **Status:** REMOVED as a system after 2K20; most individual moves survive un-gated.

## 6. Dragging opponents / dragging to corner

- **What it is:** from a grab (standing or grounded), drag the opponent's body to a chosen spot — away from the ropes before a pin/submission (avoids rope break), into a corner for a finisher, onto/against ringside objects.
- **Last 2K game it was in:** **WWE 2K26 — STILL IN.** Verified in 2K23 (TheGamer, RealSport101), 2K25 (RealSport101: "controls haven't changed"), and 2K26 (GamerBlurb: grapple, L1/LB, right stick to pull; standing and downed both work; drains stamina; opponent breaks free after a time).
- **How it worked:** 2K18's carry/drag rework introduced it in modern form; 2K22 made it a first-class control (L1/LB from grab); 2K23 made it easier than previous editions.
- **Source in hand:** 2K26 base (live mechanic — wire, don't recover). The 2K24 review complaint is worth noting for Bannon's implementation: after a finisher the body often lands near the ropes, forcing a drag to centre under reversal risk — i.e. drag speed / break-free tuning matters.
- **Status:** STILL IN.

## 7. Rope break / ring-out depth

- **What it is:** (a) rope break — pin/submission is voided if the victim touches/reaches the ropes, referee stops the count/hold; (b) ring-out / count-out — being outside the ring past the referee's count loses the match; (c) the *depth* fans miss: crawling to the ropes while trapped, dirty pins the referee may or may not see, and rope-break as a tactical choice rather than an automatic trigger.
- **Last 2K game it was in:** **core rope break STILL IN (2K26)** — dragging away from the ropes to avoid it is a documented 2K26 tactic. The *depth* layers are the removed part:
  - **Crawl to the ropes in a submission:** GameRant credits **WWE 2K14 (2013)** — "wrestlers can crawl to the ropes when trapped in a submission." No source confirms it surviving past 2K14; 2K23's tired-finisher article notes crawling-pin animations existed "till WWE 2K20" but in 2K23 "wrestlers crawl but don't go for the cover" — i.e. the crawl animation survived, the *function* (crawl-to-cover / crawl-to-ropes) is broken/vestigial. Best-supported last functional version: **2K14 for crawl-to-ropes; 2K20 for crawl-pin animations**.
  - **Dirty pins / rope breaks the referee may or may not see:** added in **WWE 2K16 (2015)** (Gaming Nexus feature summary). Whether it persisted into 2K17–2K20 or was quietly dropped is **unverified — no source found confirms either way**. Flag for a live check against 2K19/2K20.
  - **Ring-out/count-out:** still in the modern games as a match rule; VPW2's rule matrix (in hand) has the cleanest reference implementation — Ring Out 10/20, Lumberjack, No Countout — and is the recommended source for Bannon's ring-out depth.
- **Source in hand:** 2K14 recomp (crawl-to-ropes), 2K16 recomp (dirty pins/ref-vision), VPW2 recomp + rule matrix (ring-out rules). 2K26 Options schema has a rope-break row with no engine consumer in Bannon.
- **Status:** core STILL IN; depth layers REMOVED (crawl-to-ropes) / UNVERIFIED (ref-vision dirty pins).

## 8. Stamina system versions

- **What it is:** a meter that drains when running / spamming moves / reversing; low stamina = slower movement, slower/weaker moves, eventually collapsing; regained by resting, working holds, or taunting.
- **Versions:**
  - **SvR 2006 (2005):** introduced — HUD meter, drains on moves, regens idle or by holding a button; empty = fall down until it recovers. Disabled by default from **SvR 2008** until 2K16 (Wikipedia).
  - **2K15–2K20 (strict stamina):** 2K15 reintroduced the stamina meter with chain wrestling; 2K16 working holds let you regain stamina while draining the opponent's. **Last game: WWE 2K20 (2019).**
  - **2K22–2K25 (removed as a meter):** IGN's 2K22 review: "There's no more stamina meter, no more multi-tiered lifebars, no more reversal stocks…" Replaced by Vitality (health) + Special + Finisher meters. 2K23 patch 1.10 re-implemented **tired finishers and fatigued animations** "using the new Fatigue system" (SmackDown Hotel) — fatigue as *animations*, not a meter.
  - **2K26 (returned, new form):** VGC review — reversals tied to stamina: a yellow all-encompassing stamina/reversal bar; running and rapid moves drain it slowly, reversals/dodges take a big chunk; empty = purple "blown up" gauge, exhausted, cannot reverse until it ticks away.
- **Source in hand:** 2K16 recomp (strict stamina + working-hold regen — the version to pull for a sim-style Bannon); 2K26 Options schema has a stamina-mode row with no engine consumer in Bannon; 2K26's yellow/purple system is the current-gen reference (no 2K26 engine source in hand beyond the schema — the mechanic is build-only for Bannon).
- **Status:** REMOVED as a strict meter after 2K20; RETURNED in new form in 2K26.

## 9. Reversal system versions (stocks vs timed)

- **What it is:** the defensive core — how you stop an opponent's move and turn it around.
- **Versions:**
  - **Pre-2K16:** pure timed press (R2/RT at the moment of the move), unlimited, which produced endless reversal chains.
  - **2K16–2K20 (reversal stocks):** a limited stock of reversals (icons under the name); each reversal spends one, stocks regenerate slowly; a **Major Reversal costs 2 stocks** and deals more damage. Introduced 2K16, **last game: WWE 2K20 (2019)**. VGC: "In 2K20, a player had a set number of reversals… when they ran out they were essentially defenceless until they slowly recovered."
  - **2K22–2K25 (infinite timed reversals + Breakers):** stocks scrapped; unlimited reversals but a much shorter timing window; grapples/combos are countered not by reversal but by **Breakers** (press the same Light/Heavy/Grapple input as the attacker); plus Block (hold) and Dodge (R1 + direction); a **Stun Meter** — fill it with light attacks and the opponent cannot reverse for a short time. Major/mid-move reversals still exist as timed prompts.
  - **2K26 (stamina-tied reversals):** reversals cost a big chunk of the yellow stamina bar; empty = "blown up", no reversals until the purple gauge clears (VGC). First overhaul since 2K22.
- **Source in hand:** 2K16 recomp (stocks + major-reversal economy — the version fans ask to bring back, ideally as an option); 2K26 schema/options rows only. No 2K22+ engine source in hand — the Breaker grammar is design-only (survey rank #3 fold-in).
- **Status:** stocks REMOVED after 2K20 (by design — the community was split; 2K22's removal was celebrated by reviewers, but a vocal group still wants stocks back as an option). Timed reversals STILL IN.

## 10. Submission minigame versions

- **What it is:** the struggle to apply / escape a submission — a minigame layered over the hold.
- **Versions:**
  - **Breaking Point (button-mash), SvR era – 2K15:** mash the prompted button to fill your half of a circle; wrong button helps the opponent. The classic.
  - **Cat-and-mouse / chase (2K16):** rotate the right stick to move a bar around a circle and overlap the opponent's bar; attacker holds overlap to force the tap, defender escapes by breaking overlap. Modelled on THQ's UFC games; widely disliked as slippery/unresponsive.
  - **2K17 (both):** tightened the chase game **and** added an optional second mechanism restoring Breaking Point button-mash as a settings choice (PowerUp Gaming preview).
  - **2K20:** chase (slider overlap via right stick) remained default; alternate button-mash enableable in Gameplay Options (official 2K20 manual).
  - **2K22+ (simplified):** chase minigame removed as default; button-mash escape is the default, with the timed/chase variant available as an option (2K22 Ringside Report; GamePur: "timing-based kickout system scrapped in favour of button-mashing"; 2K23 settings still list a Submission Mini-Game option). **Last game with the chase game as default: 2K20.**
- **Source in hand:** 2K16 recomp (chase game implementation); 2K26 Options schema has a submission-minigame row, no engine consumer in Bannon. Breaking Point is simple to rebuild (mash-to-fill circle) — no file pull needed.
- **Status:** chase version REMOVED as default after 2K20 (kept as an option in 2K22+); button-mash version STILL IN.

## 11. Pin minigame versions

- **What it is:** how you kick out of a pin — the struggle at the 1…2…3.
- **Versions:**
  - **Button-mash (classic, pre-2K16 and 2K22 default):** mash X/A to fill a meter; less remaining health = harder to fill.
  - **Timed meter / target zone (2K16–2K20):** a needle sweeps a meter; press at the moment it lands in the target zone (red zone). 2K16 introduced "an entirely new pin mini-game" with varied pin reactions/near-fall selling.
  - **2K22:** default reverted to button-mash ("timing-based kick-out system scrapped in favour of the traditional button-mashing system"); **timed pins remain as a switchable option** ("you have the option to switch between button-mashing pinfalls and timed pinfalls like the previous games" — 2K22 Ringside Report).
  - **2K23 (new timed pin):** line up a cursor with a shifting red bar, then flick up on the right stick — timing-based, thumb-saving alternative to mashing (WhatCulture).
- **Source in hand:** 2K16 recomp (timed pin minigame); 2K26 Options schema has a pin-minigame row, no engine consumer in Bannon.
- **Status:** timed version never fully removed — it is an *option* from 2K22 on. Default-timed last in **2K20**. Bannon should offer both, as 2K22+ does.

## 12. Taunt-to-buff

- **What it is:** two linked things — (a) taunts build **momentum** (100% = Signature, 150% = Finisher); (b) **Wake Up Taunt** forces a downed opponent to their feet so you can hit a finisher/signature on them; (c) **buff Abilities** (Speed Buff, Adrenaline Buff, Tank Buff, Auto-Reverse, Earn Finisher) activated with a button hold.
- **Last 2K game it was in:** (a) and (b) **STILL IN (2K26)** — D-pad taunts (crowd / opponent / wake-up) are in every controls guide through 2K22 and the momentum gauge persists. (c) **buff Abilities REMOVED after 2K20** — the 2K20 manual lists Speed/Adrenaline/Tank buffs as Abilities; 2K22 removed the Abilities system (only one Payback slot remains) and specifically removed "Technician" (lowered stamina cost for reversals) as no longer relevant.
- **How the buffs worked (2K20 manual):** Speed Buff — speed/agility up, faster stamina + reversal regen; Adrenaline Buff — lift more weight + more momentum from lifting grapples (directly relevant to Bannon's deadlift alley-oop / weight work); Tank Buff — defence way up, mobility down. Hold + press to activate.
- **Source in hand:** 2K16 recomp (Ability-era buffs). 2K26 base has Paybacks, not Abilities — buffs would be a rebuild on the Payback/ability slot, using the 2K16 recomp as the design source. Adrenaline Buff is the highest-value one for Bannon (gates lifting).
- **Status:** taunts + Wake Up Taunt STILL IN; buff Abilities REMOVED after 2K20.

## 13. Weapon physics / interactive weapons

- **What it is:** (a) weapons as physics objects — damage states, breaking; (b) **weapon grapples** — grappling an opponent *with* a weapon (chair on the head, kendo-assisted holds); (c) **weapon finishers** — finishers delivered with a weapon (steel-chair finisher, Conchairto).
- **Last 2K game it was in:**
  - (a) **STILL IN and improved:** 2K22 overhauled physics — weapons show progressive damage states and eventually break; tables break dynamically (never the same way twice) instead of animation-driven; ladders can be placed freely (a Here Comes The Pain-era freedom returning). Still in 2K23–2K26.
  - (b) + (c) **REMOVED — last game unverified, do not pin a year.** Multiple 2K23 sources agree weapon grapples and weapon finishers (e.g. steel chair finishers) "were included in older WWE titles" and are absent from 2K23. Fan clips point to **SmackDown vs. Raw 2011** for chair-on-head/back grapple animations (Conchairto). No source found states the exact last 2K title that had them — candidates are 2K19/2K20 (the last pre-reboot games), but that is **not verified**. Needs a check against 2K19/2K20 controls/move lists before claiming either.
- **Source in hand:** 2K26 base (current weapon physics + table/chair/kendo/stop-sign damage states — wire, don't recover). For weapon grapples/finishers: no in-hand source; the closest are the 2K14/2K16 recomps (which predate the removal — check whether weapon-grapple moves exist in their move data) and the undecoded 2K26 clip banks (check for chair-finisher clips before rebuilding).
- **Status:** physics STILL IN (better than ever); weapon grapples + weapon finishers REMOVED, last game UNVERIFIED.

## 14. Crowd fighting / backstage brawling depth

- **What it is:** fighting that leaves the ring — into the crowd (using fans/barriers as weapons, fighting through the audience) and through a backstage area (locker room, office, parking lot, ledges to throw people off).
- **Last 2K game it was in:** **WWE 2K26 — STILL IN, expanded.** Timeline: backstage + in-crowd brawls **returned in 2K17** (PowerUp Gaming: "the reintroduction of the ever-popular backstage and in-crowd brawls"); 2K22 built one gigantic new backstage area (cars, high platforms, mantling/climb system, throw-off-ledges + follow-up dives) and re-added crowd fighting ("getting inside the crowd to fight and going off stage" — 2K22 user reviews); 2K25 added brawl environments (WWE Archives, NXT Parking Lot) and Underground (no ropes, NPCs around the ring).
- **What was actually lost:** the **backstage OMG moments** (see §5) — the scripted spectacle spots in the old backstage — removed in 2K22 with the old backstage. The brawling itself was not removed.
- **Source in hand:** 2K26 base (backstage area + mantling + crowd brawl — wire, don't recover); Def Jam FFNY recomp (crowd/environment as weapons — the best in-hand design reference for making crowd fighting *matter* rather than just exist); TNA Impact PS2 (its own backstage/crowd geometry as secondary reference).
- **Status:** STILL IN. The complaint is depth (no backstage OMGs, crowd as scenery not weapon) — fix with FFNY-style environment interactions, not recovery.

## 15. Double-team moves / tag team finishers

- **What it is:** two partners combining on one opponent — corner double-teams, and tag finishers (Hart Attack, Midnight Hour, 3D-style team finishers) that need a stored finisher and a whipped-into-the-team-corner opponent.
- **Last 2K game it was in:** **WWE 2K26 — STILL IN, REDUCED.** 2K22 guide (RealSport101): whip opponent into the team corner, then A/X for a double-team move or LT+A / L2+X with a stored finisher for the tag finisher. But: only **7 of 38** registered tag teams in 2K22 actually *have* a tag finisher; tag finishers were broken/un-saveable in Universe Mode at 2K22 patch 1.15; and the old method (partner grapples while you already hold someone) "we haven't been able to make that happen in WWE 2K22" — i.e. free-form double-teams outside the corner were lost.
- **What was actually lost (2K22):** as assigned OMG moves — **Unicorn Stampede** (New Day corner stomp) and **Shield Triple Powerbomb**; the **Teamwork ability** (double-team/tag-finisher damage up) removed with the Abilities system. Full free-form version last in **2K20**.
- **Source in hand:** 2K16 recomp (Ability-era tag system + Teamwork); 2K26 base (corner tag-finishers exist — wire + expand the roster of teams that have one; Urban Reign recomp in hand has partner commands + double-team grapples as a design reference for free-form double-teams).
- **Status:** REDUCED — corner version survives; free-form double-teams + team-specific OMGs last in 2K20.

## 16. Interference / run-ins

- **What it is:** a third party interfering in a match — manager distraction at ringside, a run-in from the back, an ally summoned to even the odds, a MyGM-booked interference.
- **Last 2K game it was in:** **WWE 2K26 — STILL IN, in gated forms.** Timeline: 2K16 "handles Superstar run-ins… pretty seamlessly" (short arrival animation); **Run-In survives as a Payback in 2K22** ("summon an ally to ringside… only valid in most 1 vs. 1 matches", GamePur); MyGM interference (book an interference to keep a rivalry hot) added in 2K22; **2K25 Bloodline Rules** — up to 6 run-ins, 3 per side, run-ins as a Payback. Manager-distraction / interference moments still occur in 2K25/26 gameplay clips.
- **What fans actually complain about:** interference is gated (a Payback slot, 1v1-only, or a mode-specific rule) rather than free-form — you cannot just have a manager walk down and get involved whenever, and there is no free "interfere in any match" control in exhibition. **No source found confirms a free-form interference system was removed** — the SvR-era "interfere in other shows" (GM mode) was mode-bound, not in-match. Do not claim a removal here without a live check.
- **Source in hand:** 2K16 recomp (run-in arrival handling); 2K26 base (Run-In Payback + Bloodline Rules run-ins — wire, and consider ungating); VPW2 rule matrix (Interference as a match rule, in hand).
- **Status:** STILL IN (gated). Depth ask is ungating, not recovery.

## 17. Blood / injury depth

- **What it is:** (a) blood — "busted open", blood flow increasing with damage, bruising; (b) injury — a system where damage produces lasting injuries (match-ending injury, body-part-specific injury states, injuries driving storylines).
- **Last 2K game it was in:**
  - (a) **STILL IN (2K26).** Blood is an option (off by default) in 2K22, men only; **2K25 is the first time women's matches feature blood** (women vs women only, not intergender — Fightful, Jinks interview), with bruising added ("if you're pounding somebody, you'll start to see bruises on their face or body"). Blood was never removed from the 2K line — it was *limited* (PG-era, women excluded until 2K25). The "more blood" complaint predates 2K (Sportzwiki, 2021: "Ever since WWE turned PG, blood has been very minimal").
  - (b) **No deep injury system verified in any 2K game.** The survey notes "2K16 personality sliders + injuries as storyline driver" as a fold-in, but no source found describes a mechanical injury system (broken bones, injury states, forced stoppages) in the 2K line. The closest real things: the ring-break KO (match ends by KO), and 2K15's "busted open" persistence into victory scenes (patch 1.05). **Do not claim an injury system was removed — there is no verified one to recover.** The build here is new, with Wrestling Empire's health/pain/injury model (in hand, decompiled C#) as the reference.
- **Source in hand:** 2K26 base (blood toggle + bruising — wire, including the stored-only `blood` row in the 2K26 Options schema); Wrestling Empire C# (injury/pain model); VPW2 rule matrix (Blood / Ref Stop as a rule).
- **Status:** blood STILL IN (expanded in 2K25); injury depth NEVER HAD — build, don't recover.

## 18. Weight detection (heavy vs cruiser interactions)

- **What it is:** the engine gates moves by weight class — a cruiserweight cannot bodyslam / suplex / fireman's-carry a super heavyweight; the game substitutes strikes or alternative grapples; dropkicks stagger a big man instead of flooring him.
- **Last 2K game it was in:** **WWE 2K26 — STILL IN as a setting, REDUCED/BUGGY.** Timeline: **introduced in WWE '13 (2012)** — "Better weight detection was implemented to WWE '13, so the smaller Rey Mysterio can't body slam the 500 pound Big Show" (Wikipedia); super heavyweights got different frames. It exists in 2K22 as a **Simulation vs Arcade** setting (ExpertBeacon: "one of the most substantial new features introduced in WWE 2K22" — Simulation: cruiserweight can't lift a super heavy ever; Arcade: free-for-all) and in 2K23 (GameRant realism guide: "Weight Detection: switched on… smaller wrestlers won't be throwing super heavyweights around").
- **Conflict — flag this:** sources disagree on whether it *works*. Operation Sports 2K23 thread: one side says "it worked fine in 2K22", the other shows Ricochet hurricanrana-ing Omos and throwing him out with a clothesline, and "all weight detection is removed" (Arcade) vs "Simulation is the wrestler who's smaller is limited" — i.e. the setting exists but sims/edge cases (especially signatures/finishers) ignore it. Forum consensus: "It worked fine in SVR 2007!" — the last version fans trust is **SmackDown vs. Raw 2007**, not a 2K game. Best-supported answer: present-but-weak since 2K22; the *trusted* version is pre-2K.
- **Source in hand:** 2K26 Options schema has a weight-detection row with no engine consumer in Bannon — the wiring target. Design references in hand: HCTP grapple categories + weight-gated lifting (survey rank #5, not in hand as a game — bridge via 2K14 recomp), Tekken throw gating (weight/class-gated throws as an analogy, King .tkmvst in hand), Wrestling Empire's strength-vs-weight resolver (in hand). No 2K22+ engine source in hand.
- **Status:** STILL IN (setting) but WEAK — the fix is enforcement (especially signatures/finishers bypassing it), not recovery.

---

## Summary table

| # | Feature | Last 2K game (best-supported) | Status in 2K25/2K26 | Closest source in hand |
|---|---|---|---|---|
| 1 | Chain wrestling | **2K25** (returned; also 2K26) — last before removal: 2K19 | RETURNED | 2K16 recomp; 2K26 Options row (no engine) |
| 2 | Carry system (4 positions) | **2K26** | STILL IN | 2K26 base (wire); 2K18 version NOT in hand |
| 3a | Limb targeting (input) | **2K20** (dedicated input; survival in 2K22+ unconfirmed) | REDUCED / probably removed | 2K16 + 2K14 recomps |
| 3b | Body-part damage HUD | **SvR 2009** (removed in SvR 2010) | REMOVED | None — rebuild; WE limb/pain model as ref |
| 4 | Comeback / fighting spirit | **2K26** as Payback; full Ability version last **2K20** | REDUCED (1v1-gated, 1 Payback slot) | 2K16 recomp |
| 5 | OMG Moments (system) | **2K20** as a system; most moves survive un-gated | REMOVED (system); backstage OMGs gone | 2K16 recomp (gating); clips in 2K26 banks (verify) |
| 6 | Dragging opponents | **2K26** | STILL IN | 2K26 base (wire) |
| 7 | Rope break / ring-out depth | Core **2K26**; crawl-to-ropes last **2K14**; crawl-pin last **2K20**; ref-vision dirty pins **2K16, persistence unverified** | Core in; depth REMOVED / UNVERIFIED | 2K14 + 2K16 recomps; VPW2 rule matrix |
| 8 | Stamina (strict meter) | **2K20**; returned as stamina-tied reversals in **2K26** | RETURNED (new form) | 2K16 recomp (strict version) |
| 9 | Reversal stocks | **2K20** | REMOVED (infinite timed + Breakers since 2K22; stamina-tied in 2K26) | 2K16 recomp (stocks + Major Reversal) |
| 10 | Submission minigame (chase) | **2K20** as default; button-mash default since 2K22, chase as option | REDUCED (option, not default) | 2K16 recomp (chase game) |
| 11 | Pin minigame (timed) | **2K20** as default; timed option survives in 2K22+, new timed variant in 2K23 | REDUCED to option | 2K16 recomp |
| 12 | Taunt-to-buff (buff Abilities) | **2K20** (Speed/Adrenaline/Tank buffs); taunts + Wake Up Taunt still in | Buffs REMOVED; taunts STILL IN | 2K16 recomp |
| 13a | Weapon physics | **2K26** (overhauled in 2K22) | STILL IN (better) | 2K26 base (wire) |
| 13b | Weapon grapples / finishers | **UNVERIFIED** — absent in 2K23, present in SvR 2011-era; exact last 2K title not established | REMOVED, last game unknown | Check 2K14/2K16 move data + 2K26 clip banks |
| 14 | Crowd / backstage brawling | **2K26** (returned 2K17, new area 2K22, expanded 2K25) | STILL IN | 2K26 base; Def Jam FFNY recomp (design ref) |
| 15 | Double-team / tag finishers | **2K26** corner version; free-form + team OMGs last **2K20** | REDUCED (7/38 teams have a finisher in 2K22) | 2K16 recomp; Urban Reign recomp (design ref) |
| 16 | Interference / run-ins | **2K26** (Run-In Payback; Bloodline Rules 6 run-ins in 2K25) | STILL IN (gated) | 2K16 recomp; VPW2 rule matrix |
| 17a | Blood | **2K26** (women bleed first in 2K25) | STILL IN (expanded) | 2K26 base (stored-only `blood` row — wire it) |
| 17b | Injury depth | **Never verified in any 2K game** | NEVER HAD — build | Wrestling Empire C# (ref model) |
| 18 | Weight detection | **2K26** as Simulation/Arcade setting; trusted version fans cite is **SvR 2007** | STILL IN but WEAK (sigs/finishers bypass it) | 2K26 Options row (no engine); WE resolver as ref |

## What to pull first (wiring priority for Bannon)

1. **2K19 (acquire)** — the last full version of chain wrestling, limb targeting, reversal stocks, OMG system, stamina, Comeback ability, weapon grapples/finishers. No dump in hand; this is the one acquisition that covers most of this lane.
2. **2K16 recomp (in hand)** — wire from it now: reversal stocks + Major Reversal (as an option), working holds / stamina regen, chase submission + timed pin minigames (as options), Comeback ability, dirty pins / ref-vision rope breaks, buff Abilities (Adrenaline Buff first — it gates lifting for the alley-oop work).
3. **2K26 Options rows (in hand, schema only)** — wire the stored-only rows to real consumers first: blood, weight detection, stamina mode, pin/submission minigames, chain wrestling, rope break. Per the gap audit these are build-only engine features, not file pulls.
4. **Verify, don't assume:** limb-target input in 2K26 (live check), weapon grapples/finishers last game (check 2K19/2K20 move lists), ref-vision dirty pins persistence past 2K16, Comeback in multi-man in 2K26.
5. **Build, don't recover:** body-part damage HUD (SvR 2009 — no source in hand), injury depth (never existed in 2K), weight-detection enforcement (setting exists; signatures/finishers bypass it).

## Open questions / conflicts (do not close without a check)

- Limb-target input: is it actually absent in 2K22–2K26, or just undocumented? Needs a live 2K26 controls check.
- Weapon grapples/finishers: exact last 2K title — 2K19 vs 2K20 vs earlier. Needs a move-list check.
- Dirty pins / ref-may-not-see rope breaks (2K16): did they survive into 2K17–2K20? No source found either way.
- Weight detection: community split on whether Simulation mode works in 2K22/2K23 — needs a live test (cruiserweight vs super heavyweight, signatures included).
- Comeback in multi-man matches in 2K26: was the 2K22 gap ever fixed?

## Key sources

- GameRant, "Wrestling Games With Best Gameplay Features, Ranked" (updated Feb 2024) — chain wrestling to 2K19, removed 2K20 onward; limb targeting in 2K14; crawl-to-ropes in 2K14.
- Operation Sports, "Your WWE 2K25 Questions & More Answered" — Jinks: chain wrestling returns in 2K25.
- The SmackDown Hotel, "WWE 2K22: What Happened to Abilities, Skills & OMG Moments" — full removed/kept inventory for 2K22, incl. Comeback → Payback, backstage OMGs removed, Technician/Teamwork/Fan Favorite removed.
- VGC, "WWE 2K26 review" — reversal stocks in 2K20, infinite timed in 2K22–2K25, stamina-tied reversals + blown-up gauge in 2K26.
- VGC / WhatCulture / GamePur, 2K22 Ringside Report coverage — stocks removed, timed pin scrapped as default (kept as option), button-mash pins/subs return, Breakers, Stun Meter.
- WWE 2K20 official manual (cdn.2kgames.com) — limb target, momentum/taunts, Speed/Adrenaline/Tank buffs, slider submission + button-mash alternate.
- RealSport101, WWE 2K19 / 2K20 / 2K22 / 2K23 / 2K25 controls guides — limb targeting, carry/drag, tag finishers, Wake Up Taunt.
- GameSpot, "WWE 2K18 Devs Detail…" — carry system rework, 4 positions.
- Fightful, "WWE 2K25 Will Feature Blood In Women's Matches" — first women's blood, bruising.
- ExpertBeacon / Operation Sports forums, weight detection in 2K22/2K23 — Simulation vs Arcade, community dispute on effectiveness.
- Wikipedia, "WWE 2K" — body-damage HUD removed in SvR 2010; stamina disabled from SvR 2008, revived 2K16; weight detection in WWE '13; working holds in 2K16.
- Workspace: `bannon-other-wrestling-games-survey.md`, `bannon-gap-other-games.md`, 2K26 Options schema audit (PR #170, `K26_SETTINGS_SCHEMA`).
