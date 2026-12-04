# Bannon — Springboard + announce-table / ladder-surface finishers: YOUR finisher from everywhere

- Date: 2026-11-22
- Owner, 2026-11-22 (original task): "with Dive and finishers it also need to be with springboard finishers like if you want to do a springboard finisher to somebody through a table or do any of those things that's like special finishers that it defaults you in 2k26 where it makes you default to something generic like even when you lay them on the ladder outside like you should be able to do a finisher onto them like when you lay them on an announce table you should be able to do a finisher like all of that shit you should be able to do a finisher from the ring to the announce table like from the turnbuckle instead of it making you do a moonsault or making you do an elbow drop you should be able to do a swanton from the fucking ring corner post to the fucking announce table you know and all those things like that like research and look into the WWE 2k coding games and see all the different things like that that I'm talking about that we need to give you more freedom to."
- Owner correction, 2026-11-22 (see §0): off a steel-cage top and off an Elimination Chamber pod, 2K forces a body splash — you do NOT get to pick your finisher, you do NOT get a Swanton. Off HIAC it is whatever move is on that button, still not your finisher. That freedom is exactly what needs wiring.
- Brick extended: [bannon-wiring-diving-finishers/BANNON_DIVING_FINISHERS.html](sandbox://workspace/bannon-wiring-diving-finishers/BANNON_DIVING_FINISHERS.html) — `node --check` clean, headless harness passed (see §5). Spec addendum: [bannon-wiring-diving-finishers/BANNON_DIVING_FINISHERS_SPEC.md](sandbox://workspace/bannon-wiring-diving-finishers/BANNON_DIVING_FINISHERS_SPEC.md) §8. Prior record: [bannon-diving-finishers.md](sandbox://workspace/bannon-diving-finishers.md), [bannon-diving-finishers-clips.md](sandbox://workspace/bannon-diving-finishers-clips.md), [bannon-removed-features.md](sandbox://workspace/bannon-removed-features.md).

## 0. CORRECTION — cage-top / Chamber-pod finishers are NOT freely selectable in 2K

Owner, 2026-11-22, verbatim intent: "Oh, really? You can still do any finisher off the cage? I don't believe that. I feel like you can I think they only let you do I don't think they let you swanton off the cage anymore, bro. Like I'm talking about like in a steel cage match or and even in a Hell in a Cell you can only press the attack button and jump and it'll make you do a splash most of the time if you do it off of the Hell in a Cell it'll be whatever move you selected as that button but if you do it off the cage it makes you do a fucking body splash just like if you do it off the elimination chamber pod it makes you do a body splash so we need the freedom to be able to do the finisher if you want."

The owner is right. The earlier record — in `bannon-removed-features.md` headline #2 and in `bannon-diving-finishers.md` §4 ("finishers off the cage were NEVER removed") — was wrong as stated, and is corrected here, in the brick header, in the spec (§8), and in `bannon-removed-features.md` itself. Do not re-cite the old headline.

| Spot | What 2K actually gives you | What 2K does NOT give you |
|---|---|---|
| Steel cage top | A generic body splash on the **attack button**. 2K17 skill "Steel Cage Daredevil" is a diving attack gated by Top Rope Diver skill, not a finisher slot. | Your finisher, by choice. No Swanton off the cage. |
| Elimination Chamber pod / chamber top | A generic body splash / diving attack on the **attack button**. 2K19 controls: "Dive From Chamber" and "Dive From Pod" are X / Square (attack), not R2+X. 2K17 "Elimination Chamber Daredevil" is a diving attack, not a finisher. | Your finisher, by choice. No Swanton / Frog Splash off the pod by choice. |
| HIAC cell top | Whatever move is on that **attack button** (2K19 controls: "Dive From Cell" is X / A). The Ledge Finisher is a narrow per-wrestler R2+X prompt at the edge (certain wrestlers only, 2K24) — a finisher *move* happening off the cell, not free choice. | Your finisher, by choice, off the cell. |

What survived in 2K is the **spot**, not the **freedom**. A dive can happen off the cage/pod/cell; a finisher move can happen off the cell for certain wrestlers. What 2K does not give you is YOUR finisher (Swanton etc.), by choice, from those spots. That freedom is exactly what Bannon must wire — it is the point of this brick, not something 2K already gives you.

Sources for the correction (web, 2026-11-22): RealSport101 WWE 2K19 complete controls guide — Dive From Chamber / Dive From Pod / Dive From Cell are all the attack button (X / Square); SmackDown Hotel WWE 2K17 Skills & OMG Moments — Steel Cage Daredevil / Elimination Chamber Daredevil are diving attacks requiring Top Rope Diver skill; GameRant WWE 2K24 HIAC guide — finisher through the announce table is a per-wrestler R2+X prompt at the edge (Cena, Undertaker named), and the follow-up dive off the cell is "press A/X at the edge to hit a diving attack" (the attack button). No source found shows a free finisher-choice prompt off a cage top or a Chamber pod in 2K25/2K26; the burden is the other way — the old claim is withdrawn.

## 1. How 2K26 defaults you to a generic move — the mechanism, researched

A finisher in 2K is not "press finisher button anywhere and your finisher plays". It is a chain of gates, and every gate below can silently hand you a generic move instead. Bannon keeps only the gates that are physical (placement, stored finisher, target position) and drops the gates that are moveset paperwork.

### 1.1 Moveset-slot gating — the main trap

A finisher only fires from a spot if that exact move is assigned in that exact moveset slot:

- **Top Rope Dive vs. Supine** — Swanton Bomb 1 is that slot in 2K26 patch 1.14 (Jeff Hardy new moves). If your Swanton is not in that slot, R2+X off the turnbuckle gives you the move on that button — a moonsault or an elbow drop. This is the owner's exact complaint: "instead of it making you do a moonsault or making you do an elbow drop you should be able to do a swanton from the fucking ring corner post."
- **Announce Table Finisher** — 2K26 has per-move variants with that exact label: F-5 1 (Announce Table Finisher), Hammerlock Lariat 1 (Announce Table Finisher), Snap Suplex 7 (Announce Table Finisher), and others in the 2K26 new-moves list (~198 new moves). Only a move with that variant assigned can do an announce-table finisher. Any other finisher → generic.
- **Ladder Finisher / Table Finisher** — 2K20 OMG list (SmackDown Hotel): "Ladder Finisher: Perform a Finisher from the top of the Ladder (can be assigned in Custom Move-Set). Requires 1 Finisher stored." / "Table Finisher: Perform an attack that puts your opponent through a table (can be assigned in Custom Move-Set). Requires 1 Finisher stored." Same slot logic.
- **Bannon rule:** `resolveFinisher()` routes to the attacker's OWN finisher slot + decoded clip for the launch spot. No slot-variant paperwork. If there is no finisher slot, no stock, or no decoded clip, it refuses (`fallback:'none'`) — hold / prompt / cancel, never a generic dive.

### 1.2 Prompt gating — the ladder-Swanton workaround

Ladder-Swanton-through-table in 2K26 is not direct. Community workaround (Coltttv, Facebook reel, 2026-08-07): carry the opponent, powerbomb-position throw them onto the announce table, then climb the ladder TWICE until the finisher prompt appears, then execute a Swanton Bomb through the table. It works only with a top-rope finisher (shown with a Five Star Frog Splash as the second example). A modder is still fighting the restriction: GORILLA Modding Tools, Patreon, 2026 — "Working on a ladder-to-table Swanton Bomb mod… Still fighting WWE 2K26's finisher restrictions."

Bannon: direct. Climb the ladder once, finisher button, your finisher, through the table below. No climb-twice, no top-rope-finisher-only rule.

### 1.3 Table-break gating — the table can stay intact

MainEventMinute comparison (2026-07-26): "No Swanton through tables is criminal!" — SmackDown! Shut Your Mouth (PS2): Hardy climbs the entrance stage, places RVD on a table, Swanton smashes through it. WWE 2K26: Hardy climbs a ladder with RVD on a table below, jumps off, lands on the opponent, **the table remains intact**. Bannon: `tableBreakCheck()` flags through-table, and the break is resolved by the engine once the threshold decodes (`MatchCreatorTables.jsfb`) — a landed through-table finisher breaks the table; a finisher that lands on an intact table is a bug, not a feature.

### 1.4 Springboard input trap — there is no springboard-finisher button in 2K

In 2K25/2K26 a springboard is fired by **strike buttons** (X / Square / Circle) after Lean To Ropes (Tap L1 + LS). Four types (RealSport101, WWE 2K25 How to Springboard; GameRant, How To Use Springboard And Dive Attacks In WWE 2K25):

| Springboard type | 2K input |
|---|---|
| Running | Run (L2/LT) to ropes, then X / Circle / Square at the ropes |
| Standing | Stand at ropes, Tap L1/LB to grab, then X / Circle / Square |
| Corner | Near corner, Tap L1/LB, then X / Circle / Square |
| Apron | From the apron, grab rope (L1/LB), then X / Square — dive to the outside |

The finisher button (R2+X / RT+A) is never the springboard input, so there is no springboard-finisher route in 2K at all — a springboard is always a strike-button move from your springboard moveset, and the corner springboard is the least reliable (community: botches / does not fire; Steam discussion on Sol Ruca's corner springboard: "either not dependable or isn't working right"). Super heavyweights (Braun Strowman, Omos, Bronson Reed, Andre The Giant) cannot springboard at all in 2K25.

2K26 new springboard moves (all strike-button moves, none a finisher): Double Spring Moonsault 3/4, Springboard 450 2, Springboard Codebreaker, Springboard Headbutt 2, Running Springboard Headbutt 2, Running Springboard Poison 'Rana 2.

Bannon: the finisher button during any springboard (running / standing / corner / apron) routes to YOUR finisher via `resolveFinisher()` — a springboard finisher, including a springboard finisher through a table or onto the announce table. Weight-class springboard bans are not carried over; if the clip exists, the finisher fires.

### 1.5 Announce-table placement — kept as a verb, dropped as a gate

2K25's announce-table sequence is real and Bannon keeps it as the **placement verb** (TheFilibusterBlog / Newsyhub, WWE 2K25 How To Put Your Opponent Through the Announce Table):

1. Store a finisher (finisher meter full — without it, nothing fires).
2. Throw the opponent out of the ring (grapple, lift, toss out).
3. Clear the announce table (L1/LB — monitors, cover, items off).
4. Position the opponent: Irish Whip toward the table, or grab + L1/LB to walk them over; RS up to lay them flat on the table.
5. Climb on top of the table (R1/RB) for a standing table finisher — only if a table finisher is assigned — **or** climb the nearest turnbuckle and wait for a high-flying prompt.

What Bannon drops is step 5's gate: the "only if a table finisher is assigned" part. Any finisher, from any launch spot that can reach the table, onto an opponent laid on it. The placement (steps 1–4) stays — `targetOnSurface()` enforces it: the target must actually be laid on `announce_table` (or `table`, or `ladder`) before the finisher trigger resolves; if not, it refuses with "place them there first", never a generic move.

2K26 "Top Announce Table Finishers" compilations (GamifyNation, 2026-09-02 / 2026-08-27) show what the gate allows through: Pedigree/powerbomb, Swanton (Jeff Hardy on Sheamus), 619, Batista Bomb, F-5, Brogue Kick, ladder Swanton on AJ Styles, apron jump onto a prone opponent, chokeslam, powerbomb — each one is a per-move variant or a specific prompt, not free choice.

### 1.6 The 2K20 OMG baseline — what the old system gave you, per spot

From the WWE 2K20 Skills & OMG Moments full list (SmackDown Hotel, 2019-10-19; GamesHedge guide):

- **Table Finisher** — attack that puts opponent through a table, assignable, 1 finisher stored.
- **Through the Table** — put opponent through the Announce Table with a Finisher, assignable, 1 finisher.
- **Ladder Finisher** — finisher from the top of the ladder, assignable, 1 finisher.
- **Ladder Daredevil** — diving attacks from the top of the ladder (requires Top Rope Diver skill). **Ladder Jumper** — run up a ladder leaned against the ropes, diving attack to ringside.
- **Outside Superplex** — superplex opponent to ringside, 1 finisher. **Apron Superplex** — superplex an opponent on the apron, 1 finisher. **Apron DDT** — DDT onto the apron, 1 finisher. **Ring Breaker** — super-heavyweight only, massive superplex breaks the ring, KO, 3 finishers.
- **Barricade Breaker** — slam opponent through the barricade, 1 finisher. **Pod People** — spear opponent through a Chamber pod, 1 finisher. **Escape Artist** — slam opponent through the HIAC wall, 1 finisher. **Break-Out Finisher** — throw opponent through the steel-cage wall, 2 finishers. **Double Finisher** — finish two people at once, 2 finishers. **Catching Finisher** — catch a diving opponent mid-air, 1 finisher. **Suicide Dive** — assignable, 1 finisher.
- Backstage OMGs (Locker Powerbomb, Office Table Powerbomb/DDT, Breaker Box Spear, TV Monitor Spear, Car Finisher, Ladder Bridge Powerbomb, etc.) — same 1-finisher, Triangle+O / Y+B trigger.

All of those were **assigned per-superstar, per-scenario, finisher-cost-gated**. Bannon's freedom list below is that list with the assignment and cost gates removed and the launch-spot × target-surface matrix completed — every finisher, from every spot, onto every surface it can reach.

## 2. The freedom list — launch spot × target surface × finisher

Rule for every row: `resolveFinisher()` routes to the attacker's OWN finisher slot + decoded clip. Refusal (no slot / no stock / no clip) means hold / prompt / cancel — never a generic move. `genericDive()` is a separate, explicitly-called path for non-finisher dives only.

### 2.1 Launch spots — 12 → 23 (brick registry, verified)

New in this revision (11): `springboard_running`, `springboard_standing`, `springboard_corner`, `springboard_apron`, `turnbuckle_to_announce_table`, `top_rope_to_announce_table`, `ladder_to_announce_table`, `cell_top_to_announce_table`, `cage_top_to_announce_table`, `apron_to_announce_table`, `stage_top`. The old `springboard` is kept as the generic entry. Full list: ladder, turnbuckle, top_rope, middle_rope, springboard, springboard_running, springboard_standing, springboard_corner, springboard_apron, chamber_pod_top, chamber_top, cage_top, cell_top, apron, barricade, ladder_bridge, turnbuckle_to_announce_table, top_rope_to_announce_table, ladder_to_announce_table, cell_top_to_announce_table, cage_top_to_announce_table, apron_to_announce_table, stage_top.

### 2.2 Target surfaces — 13 (new `TARGET_SURFACES` registry)

| Surface | Placement verb (kept) | Breakable | Geometry / mesh |
|---|---|---|---|
| `mat` | Opponent down in the ring | No | Live ring kit |
| `table` | Set table (X), lift opponent onto it (RS up), or whip into it | Yes | `0005_table` GLB in hand |
| `announce_table` | Clear (L1/LB), carry/drag/whip to it, RS up to lay flat; climb on top (R1/RB) for a standing table finisher | Yes | `0006_Announcer_Table` + `0007_Cover` .mcd, extract-pending |
| `ladder` | Set ladder, carry/drag opponent, lay them across it — **the owner spot: finisher ONTO them while they lie on the ladder** | No | `ladder_stock`, extract-pending |
| `ladder_bridge` | Set up ladder bridge (L1+R1 in 2K25 controls) | No | Ladder + ring geometry |
| `barricade` | Whip / carry opponent to the barricade | Yes | `barricade_modern_led.glb` extracted |
| `floor` | Throw / whip opponent out of the ring | No | Arena floor |
| `steel_steps` | Opponent on / against the steps | No | Steps geometry |
| `apron` | Opponent on the apron | No | Live ring kit |
| `crowd` | Brawl to ringside (crowd brawling, 2K26) | No | Arena / crowd |
| `cell_roof` | Climb cell, opponent on the roof | Yes (roof panels) | HIAC .cak, extract-pending |
| `chamber_pod` | Pod door open, opponent in pod | Yes | Chamber .cak, extract-pending |
| `stage` | Brawl to the stage | No | Stage geometry, extract-pending |

### 2.3 The matrix — every launch spot × every target surface it can reach

`✓` = wired in the brick (routing + refusal + target-surface check). A `✓` is routing, not a live clip — clips are §4. `—` = physically cannot reach (e.g. a mat launch cannot hit the cell roof).

| Launch spot | mat | table | announce_table | ladder | barricade | floor | steel_steps | apron | crowd | cell_roof | chamber_pod | stage |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| ladder | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | — | — | — |
| turnbuckle | ✓ | ✓ | ✓ (owner spot) | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | — | — | — |
| top_rope | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | — | — | — |
| middle_rope | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | — | — | — |
| springboard (generic) | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | — | — | — |
| springboard_running | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | — | — | — |
| springboard_standing | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | — | — | — |
| springboard_corner | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | — | — | — |
| springboard_apron | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | — | — | — |
| chamber_pod_top | ✓ | — | — | — | — | ✓ | — | — | — | — | ✓ | — |
| chamber_top | ✓ | — | ✓ | — | — | ✓ | — | — | — | — | ✓ | — |
| cage_top | ✓ | ✓ | ✓ | — | ✓ | ✓ | ✓ | — | ✓ | — | — | — |
| cell_top | ✓ | ✓ | ✓ | — | ✓ | ✓ | ✓ | — | ✓ | ✓ | — | — |
| apron | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | — | — | — |
| barricade | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | — | ✓ | — | — | — |
| ladder_bridge | ✓ | ✓ | — | ✓ | ✓ | ✓ | — | ✓ | — | — | — | — |
| turnbuckle_to_announce_table | — | ✓ | ✓ | — | — | ✓ | — | — | — | — | — | — |
| top_rope_to_announce_table | — | ✓ | ✓ | — | — | ✓ | — | — | — | — | — | — |
| ladder_to_announce_table | — | ✓ | ✓ | — | — | ✓ | — | — | — | — | — | — |
| cell_top_to_announce_table | — | ✓ | ✓ | — | — | ✓ | — | — | — | — | — | — |
| cage_top_to_announce_table | — | ✓ | ✓ | — | — | ✓ | — | — | — | — | — | — |
| apron_to_announce_table | — | ✓ | ✓ | — | — | ✓ | — | — | — | — | — | — |
| stage_top | — | ✓ | ✓ | — | — | ✓ | — | — | ✓ | — | — | — |

Catch-all: any launch spot / target surface not in the table still routes through `resolveFinisher()` / `resolveFinisherToSurface()` with `unregisteredSpot:true` — "anything else not named also counts" — and is never silently mapped onto the nearest named spot.

### 2.4 The owner's exact spots, one by one

1. **Springboard finisher through a table / onto somebody** — `springboard_running / _standing / _corner / _apron` × `table / announce_table / mat / ladder`. In 2K: no finisher button for springboards at all (strike buttons only). Bannon: finisher button during the springboard routes to your finisher.
2. **Finisher onto an opponent laid on a ladder outside** — any launch spot (`turnbuckle / top_rope / apron / ladder`) × `ladder` surface. Placement: set the ladder, carry/drag the opponent, lay them across it. In 2K there is no ladder-as-target-surface finisher at all — the ladder is a climb object or a weapon, not a surface you lay someone on and finish. Bannon: it is a surface (`TARGET_SURFACES.ladder`), with `targetOnSurface()` enforcing the placement.
3. **Finisher onto an opponent laid on an announce table** — any launch spot × `announce_table`, plus standing on the table itself (climb on top, R1/RB — the 2K25 standing table finisher, with the variant gate dropped).
4. **Finisher from the ring to the announce table — Swanton from the corner post, NOT a moonsault, NOT an elbow drop** — `turnbuckle_to_announce_table`. This is the headline spot. In 2K26 the turnbuckle finisher button gives you the move in your Top Rope Dive slot (moonsault / elbow drop if that is what is assigned). Bannon: `resolveFinisher()` gives you YOUR finisher slot — Swanton if Swanton is your finisher — through the announce table.
5. **Finisher from the ring to the floor / barricade / crowd** — `turnbuckle / top_rope / springboard_apron` × `floor / barricade / crowd`. In 2K these are generic dives / Daredevil attacks. Bannon: finisher routing.
6. **Finisher off the cage top / Chamber pod / cell top — YOUR finisher** — `cage_top`, `chamber_pod_top`, `chamber_top`, `cell_top` (+ the `_to_announce_table` variants). See §0: in 2K these are forced body splashes / attack-button dives. Bannon: free choice, once the clip decodes.
7. **Stage-top Swanton through a table** — `stage_top` × `table / announce_table`. The SYM freedom 2K26 is criticised for losing (MainEventMinute, 2026-07-26).

### 2.5 New finisher archetypes (clipId null — labels, not clips)

`springboard_450`, `springboard_codebreaker`, `springboard_moonsault` (Double Spring Moonsault), `springboard_poison_rana`, `springboard_headbutt`, `springboard_cutter` — added to `FINISHER_ARCHETYPES` alongside the existing `swanton`, `frog_splash`, `super_stomp`, `rko_catch`, `elbow_drop`, `senton`, `moonsault`, `coast_to_coast`, `superplex_finisher`, `ledge_finisher`. An archetype label is not a clip; a null clipId is a refusal, not a stand-in.

## 3. What was wired in the brick (this revision)

File: `bannon-wiring-diving-finishers/BANNON_DIVING_FINISHERS.html` (was 547 lines; now ~49 KB with the new registry). Spec: `BANNON_DIVING_FINISHERS_SPEC.md` §8.

- **11 new launch spots** (§2.1) with geometry / climb / through-table status per spot. Heights stay `null` — derived from the extracted GLB / live ring at load, never hardcoded.
- **`TARGET_SURFACES` (13 surfaces)** + `listTargetSurfaces()` + `targetOnSurface(target, surfaceId)` — placement check, not a moveset gate. Wrong surface = refuse with "place them there first (carry/drag/whip/RS up)", `fallback:'none'`.
- **`resolveFinisher(attacker, spotId, {targetSurface, archetype})`** — extended with `targetSurface`; unknown surface = refuse. **`resolveFinisherToSurface(attacker, spotId, surfaceId, {target})`** — one-call launch × surface resolution, with the surface check first.
- **6 new springboard archetypes** (§2.5), all `clipId:null`.
- **6 new `PENDING_2K26` slots** (all null): `cageTopFinisher`, `chamberPodFinisher`, `cellTopFinisher`, `announceTableRules`, `ladderSurfaceRules`, `springboardFinisherRules`.
- **Correction comments** in the brick header and on `cage_top` / `chamber_pod_top` / `chamber_top` / `cell_top` — the old "finishers off the cage were never removed" wording is replaced by the §0 correction. The same correction was applied to `bannon-diving-finishers.md` (§0a, new) and `bannon-removed-features.md` (headline #2, corrected).
- **Status blockers** extended: cage-top / Chamber-pod finisher choice, and announce-table / ladder-surface / springboard finisher rules.

## 4. What still needs clips / geometry (honest status — nothing live)

**Live in Bannon today: 0 springboard / announce-table / ladder-surface finishers.** Live state remains ring kit (PR #351) + chop clip 4662 (PR #353) only. The brick is a draft — landing is VM-only (branch → append → BOTH deploy lists → fresh `phone_play` census).

### 4.1 Clips — nothing new in hand for these spots

No clip in hand for: Swanton (any launch, any source searched), RKO (any form), any springboard *finisher*, any ladder-launched finisher, any cage/Chamber-pod finisher, any finisher onto a ladder-laid opponent, any paired dive-through-table clip. See `bannon-diving-finishers-clips.md` §2 for the full missing table.

In hand, undecoded (cheapest next decode — unchanged): Coup De Grace 2 (Dexter #54889, 5 clips, top-rope double foot stomp) + Rope Walk Coup De Grace (Golden #40944, 6 clips). VPW2 springboard IDs only (0x30D9–0x30E2, repo pipeline, PR #128 open) — names, not clips. 2K26 new springboard moves (Double Spring Moonsault, Springboard 450 2, Springboard Codebreaker, etc.) are 2K26 moveset entries, not clips in hand — they need the bank search (§4.3).

### 4.2 Geometry

- Live: turnbuckle / top rope / middle rope / apron / springboard ropes (ring kit, PR #351); barricade GLB extracted.
- Extract-pending: ladder stock, announce table (`0006`/`0007` .mcd), steel cage, HIAC cell (HIAC 2009 .cak, profile slot 905), Chamber (Rev Free Pack .cak, profile slot 183), stage geometry. The `.cak` extraction lane has the packs inventoried; Aurora CAK Foundry on Windows is the next step for the FDIR/RVFREE01 containers.
- Table mesh in hand: `0005_table` GLB.

### 4.3 The searches that must run where the files live (repo / VM)

1. **2K26 bank clip-name search** (4,829 clips, 4,779 undecoded) — manifests live in the repo under `assets/moves/2k26/` only. Search for: `Springboard*`, `Announce*`, `TableFinisher*`, `Ladder*`, `Swanton*`, `Frog*`, `Cage*`, `Cell*`, `Chamber*`, `Pod*`, `Dive*`, `Superplex*`, `Bridge*`, `RKO*`, `Splash*`, `Stomp*`, `450*`, `Moonsault*`, `Codebreaker*`, `Poison*`. Decode hits with the AnimIT K26 decoder.
2. **Decode `MatchCreatorTables.jsfb`** (73,280 B, Tier 0, Batch A1) — table-break threshold, pin window, springboard / Chamber-pod / announce-table gating values. One decode, ~10 features.
3. **VPW2 springboard + top-rope dives second** — after PR #128 merges: Frog Splash 0x2FED, Shooting Star 0x2FE3, Moonsault 0x2FDE, Superplex 0x2C25 + variants, springboard set 0x30D9–0x30E2, Top Rope Plancha 0x308A/0x309D, Tope Suicida 0x3090, Tornillo 0x3094. Convert NPY → Bannon clip, retarget VPW2 skeleton → Bannon rig.

## 5. Verification performed this revision

```sh
node --check /tmp/sbf.js   # clean (script extracted from BANNON_DIVING_FINISHERS.html)
# headless harness (node, localStorage stubbed):
#  - listLaunchSpots(): 23 spots, incl. springboard_running/_standing/_corner/_apron,
#    turnbuckle_to_announce_table, ladder_to_announce_table, cage_top_to_announce_table, stage_top
#  - listTargetSurfaces(): 13 surfaces
#  - resolveFinisher({finisherSlot:'swanton', finisherClipId:null}, 'turnbuckle_to_announce_table',
#    {targetSurface:'announce_table'}) -> ok:false, fallback:'none' (refuses, never generic)
#  - same call with finisherClipId:'clip-x' -> ok:true, spot + targetSurface:'announce_table'
#  - resolveFinisher(..., 'springboard_apron', {targetSurface:'announce_table'}) with clip -> ok:true
#  - resolveFinisher(..., 'cage_top') with clip -> ok:true (free choice, once a clip exists)
#  - targetOnSurface({onSurface:'mat'}, 'announce_table') -> ok:false, 'place them there first'
#  - status().blockers: 7 (incl. cage/Chamber-pod finisher choice + announce/ladder/springboard rules)
```

No branch or PR was created in this lane (VM-only: `gh` not logged in here, private repo cannot be cloned from this sandbox). Landing follows the V5/A3 flow: branch → append via `append_bricks.py` → deploy-tree check in BOTH lists → fresh `phone_play` census.

## 6. Sources (web, 2026-11-22 — no invented claims)

- SmackDown Hotel, WWE 2K20 All Skills & OMG Moments — https://www.thesmackdownhotel.com/news/wwe2k20/wwe-2k20-all-skills-omg-moments-full-list-and-how-to-perform-them
- RealSport101, WWE 2K25 How to Springboard — https://realsport101.com/article/wwe-2k25-how-to-springboard
- GameRant, How To Use Springboard And Dive Attacks In WWE 2K25 — https://gamerant.com/wwe-2k25-how-use-springboard-attacks/
- TheFilibusterBlog, WWE 2K25 Tips: How to Put Wrestlers Through the Announce Table — https://thefilibusterblog.com/wwe-2k25-tips-how-to-put-wrestlers-through-the-announce-table/
- Newsyhub, WWE 2K25: How To Put Your Opponent Through the Announce Table — https://newsyhub.com/wwe-2k25-how-to-put-your-opponent-through-the-announce-table-esports-news/
- Destructoid, Complete WWE 2K25 controls guide — https://www.destructoid.com/complete-wwe-2k25-controls-guide/
- RealSport101, WWE 2K19 Complete controls guide (Dive From Chamber / Pod / Cell = attack button) — https://realsport101.com/article/wwe-2k19-complete-controls-guide-ladder-matches-cage-matches-hell-in-a-cell-royal-rumble-elimination-chamber-on-ps4-xbox-one
- SmackDown Hotel, WWE 2K17 All Skills & OMG Moments (Steel Cage Daredevil / Elimination Chamber Daredevil = diving attacks) — https://www.thesmackdownhotel.com/wwe2k17/guides/wwe-2k17-all-skills-omg-moments-full-list-details
- GameRant, How to Win a Hell in a Cell Match in WWE 2K24 (Ledge Finisher = per-wrestler R2+X prompt at the edge; dive off cell = attack button) — https://gamerant.com/wwe-2k24-hell-in-a-cell-guide-how-to-win/
- Coltttv, WWE 2K26 ladder finisher through table workaround (climb ladder twice, top-rope finisher only) — https://www.facebook.com/reel/4511516835791414/
- MainEventMinute, "No Swanton through tables is criminal!" (SYM vs 2K26, table stays intact) — https://www.facebook.com/reel/910897384750535/
- GORILLA Modding Tools, ladder-to-table Swanton Bomb mod, still fighting 2K26 finisher restrictions — https://www.patreon.com/GorillaModding/posts/167028557
- SmackDown Hotel, WWE 2K26 Update 1.14 Patch Notes (Swanton Bomb 1, Top Rope Dive vs. Supine) — https://www.thesmackdownhotel.com/news/wwe2k26/wwe-2k26-update-1-14-patch-notes-for-playstation-xbox-and-pc
- Workspace: `bannon-diving-finishers.md`, `bannon-diving-finishers-clips.md`, `bannon-removed-features.md` §1a L2–L20, `bannon-weapons-cages-matchtypes-menus.md`.
