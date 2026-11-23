# Removed WWE 2K features — ladder / cage / high spots

Date: 2026-11-22 · Lane: ladder/cage/high-spot features ONLY · Owner question: what was the last 2K game where you could do finishers off ladders and off the cage and all the extra things everyone complains they took out — research it all, pull it from those games and wire it up.

## Headline answer (read this first)

The owner's premise is **partly wrong, and the distinction matters for what Bannon has to build**:

1. **The "OMG Moments" *system* died with WWE 2K20 (Oct 2019).** OMG Moments were introduced in WWE 2K15, expanded every year, 37 of them in 2K20. In WWE 2K22 the label, the Skills/Abilities assignment screen and the finisher-cost gate were removed. The SmackDown Hotel's 2K22 guide puts it plainly: "the absence of Abilities, Skills & OMG Moments… Have they been removed from WWE 2K22? Yes, but actually no. The majority of them are now either available for all Superstars to use, or they can still be performed in other ways. However, some of them have actually been removed."
2. **Most ladder/cage spots survived 2K22–2K23 as ordinary moves.** Paired ladder finishers, ladder-bridge powerbombs, HIAC wall breaks, throwing opponents off the cell, Ring Breaker, Pod People, Outside/Apron Superplex — all verified present in 2K23, most in 2K22 too.
3. **The genuinely removed-then-returned one is the *diving* finisher off a ladder** — leaping off the top of a ladder with your finisher (Frog Splash / Swanton / Super Stomp / RKO off the ladder, especially through a table below). That was in 2K15–2K20, **absent in 2K22–2K24**, and **returned in WWE 2K25** (marketed as a returning feature). Multiple 2K25 sources confirm the return; a 2K23 guide states explicitly that in 2K23 "you can't do anything that requires you to jump from the top of the ladder, like a Frog Splash or Swanton Bomb."
4. **The genuinely removed-and-never-returned one (as a finisher) is the Break-Out Finisher** — throwing your opponent through the steel-cage wall with a finisher for an instant cage-match win. Last in **WWE 2K20**. Cage walls can still break in 2K25, but by accumulated damage/slams, not by a finisher instant-win.
5. **Finishers off the top of the cage were never removed.** HIAC top-rope/cell-top finishers and throwing opponents off the cell are verified in 2K22, 2K23, 2K24 and 2K25. If the owner remembers losing them, what they lost was the OMG prompt/cost, not the spot.

So: **last game with the full OMG system = WWE 2K20 (2019). Last game with diving ladder finishers before the gap = 2K20; they are back in 2K25. Cage-top finishers never left.**

## How to read the "last game" column

- **Last as OMG** = last game where it existed under the OMG Moments system with a stored-finisher cost (2K20 unless stated).
- **Last verified present** = last game a named source confirms the move itself (under any name/system).
- **Returned** = verified present again in a later game after a gap.
- **Unverified beyond X** = no source found in this lane confirming it past X. That is *not* proof of removal — do not present it as removed.

Controls are PS first, Xbox second, as the sources give them. Finisher cost is the 2K19/2K20 OMG cost; 2K22+ mostly dropped the cost.

---

## A. Ladder features

### A1. Ladder Finisher — paired finisher on the ladder (both wrestlers on the ladder)
- **What it is:** Your finisher, performed from the top of the ladder against an opponent on the opposite side of the same ladder. Assignable variants in 2K23: Attitude Adjustment 5, Double Knee Facebreaker 2, Neckbreaker 11, RKO 3, Rock Bottom 3, Suplex 12, Twist of Fate 3, White Noise 1.
- **Last as OMG:** WWE 2K20 (2019) — 1 finisher stored, Triangle+O / Y+B, assignable in Create-A-Moveset.
- **Last verified present:** **WWE 2K25 (2025)** — GameRant ladder guide: "If you have a finisher stored at the top of the ladder, press RT/R2 + A/X." Also verified in 2K22 ("do finishers and signatures off of the top of the ladder") and 2K23 (RT+A / R2+X, opponent on the opposite side, finisher must be assigned in Create-A-Moveset).
- **How it worked:** Climb ladder (R1/RB), wait for opponent to climb the other side, press finisher buttons (2K22+: RT+A / R2+X) when prompted. 1 finisher stored.
- **Verdict: NOT removed.** Survived the OMG cull as a regular assignable move. 2K24 status not separately verified in this lane — continuity 2K23 → 2K25 makes presence likely, but do not claim it.
- **Source in hand / closest source:** NOT in hand. No ladder-finisher clip identified in the 2K26 banks yet (see §E). Closest: 2K26 `mitb_ladder` registry + `Ladder_Minigame.jsfb` (minigame only, no finisher clip); TLC 2009 `.cak` in workspace, unextracted (ladder geometry, not moves).

### A2. Diving finisher OFF the top of a ladder (Frog Splash / Swanton / Super Stomp / RKO off ladder, incl. through a table below)
- **What it is:** Stand atop the ladder and leap off *with your finisher* onto an opponent below — the signature "finisher off a ladder through a table" clip. Different from A1 (paired grapple on the ladder) and from A3 (non-finisher dive).
- **Last as OMG / last full version:** **WWE 2K20 (2019).** 2K15 guide: "Climb to the top of a ladder with a high flyer and a few finishers stored… hit the finisher button and your man will take off"; "Finishing Move From Top Of A Ladder & Through Table — lay [opponent] out on a table placed next to a ladder." 2K19/20: Ladder Finisher + Ladder Daredevil.
- **Gap:** Absent in 2K22–2K24 as a finisher. 2K23 guide (Magic Game World): "For right now, you can't do anything that requires you to jump from the top of the ladder, like a Frog Splash or Swanton Bomb."
- **Returned:** **WWE 2K25 (2025)** — Bleacher Report: "thanks to the return of finishers from the top of ladders. A staple of older games, it returns in 2025, giving those Superstars with aerial-based finishers the opportunity to inflict maximum damage from the top of a ladder in both standard and Money in the Bank matches." Press-Start: "the ability to do contextually-appropriate finishers off the top of ladders (think frog splashes and swanton bombs)… hitting a frog splash from atop a giant ladder onto an opponent laid out on a table below." GameScreed: "Players' ability to perform finishing moves from the top of ladders has returned." Social clips show Seth Rollins Super Stomp off a ladder and Orton RKO off a ladder through a table in 2K25.
- **How it worked (2K25):** Climb (RB/R1), press RB/R1 again to stand atop, finisher stored, press RT/R2 + A/X (same prompt as A1 — the game picks the aerial variant when the opponent is below rather than on the ladder). In 2K15–2K20: OMG prompt, Triangle+O / Y+B, 1 finisher.
- **Verdict: REMOVED then RETURNED. This is the #1 item on the owner's list, and it is back in 2K25 — Bannon should wire the 2K25 form, not just the 2K20 OMG form.**
- **Conflict flagged:** A 2025 social post captioned "2k20 was the last game to have this" (Swanton through a table) drew many replies disputing it, saying Swanton/diving finishers through tables still worked in 2K22/23/24/25. The dispute is about *basic dives* (A3) vs *finisher-gated* dives (this item) — the sources above support the finisher version being gone in 2K23 and back in 2K25; the basic-dive version was never clearly gone. Do not collapse the two.
- **Source in hand / closest source:** NOT in hand. No 2K20 or 2K25 clip in hand. 2K26 banks are the place to look first (clip-name search, §E) — if 2K26 kept the 2K25 return, the clips are there, undecoded.

### A3. Ladder Daredevil — diving attacks (non-finisher) from the top of the ladder
- **What it is:** Ordinary diving attacks from atop the ladder onto standing or downed opponents. Requires Top Rope Diver skill in 2K19/20.
- **Last as OMG-era skill:** 2K20. **Last verified present:** 2K25 — GameRant: "If you want to perform a diving attack, press RB/R1 again when the wrestler stops climbing to stand atop the ladder. You can perform diving attacks on standing and downed opponents from this position." Also listed as available-to-all in 2K22.
- **Verdict: NOT removed.**
- **Source in hand:** NOT in hand as a clip. Same 2K26-bank search as A2.

### A4. Ladder Jumper — run up a ladder leaned on the ropes, dive to ringside
- **What it is:** Lean a ladder against the ropes, run up it, dive onto an opponent at ringside.
- **Last as skill:** 2K20. **Last verified present:** 2K25 — GameRant "Running Dive Attacks With The Ladder": pick up ladder (LB/L1), carry to ropes, A/X to lean it on the top rope, Irish Whip opponent outside, run toward ladder with LT/L2 + X/Square to run up and dive. Listed available-to-all in 2K22; present in 2K23 guides.
- **Verdict: NOT removed.**
- **Source in hand:** NOT in hand as a clip.

### A5. Ladder bridge — set up a bridge apron → barricade / announce desk
- **What it is:** Pull out a long ladder and bridge it between the ring apron and the barricade (2K23) or the announcer's desk / guard rail (2K25).
- **Last verified present:** **2K25** — GameRant: go outside opposite the announcer's table, near the apron press RT+LB / R2+L1 to create the bridge. Same input in 2K20 (Hold R2+L1 / RT+LB near apron), 2K22, 2K23.
- **Verdict: NOT removed.**
- **Source in hand:** NOT in hand as a clip. Ladder prop mesh itself: stock in 2K26 bakedfiles, extraction pending (per `bannon-gap-2k26.md`); TLC 2009 `.cak` in workspace unextracted.

### A6. Ladder Bridge Powerbomb — powerbomb opponent through the bridged ladder
- **What it is:** Carry opponent in powerbomb position to the bridged ladder and powerbomb them through it.
- **Last as OMG:** 2K20 — 1 finisher stored. Achievement in 2K17. **Last verified present:** 2K23 — SmackDown Hotel: set up bridge (R2+L1 / RT+LB near apron, in a ladder match), grab opponent, carry in powerbomb position, near the bridge press Square / X to put them through it. Listed available-to-all in 2K22. 2K25 guide lists "Diving Ladder Bridge Attacks" and bridge grapples (Irish Whip opponent into the bridge; drag them against it) but does not name the Powerbomb variant separately — **unverified by name beyond 2K23**.
- **Verdict: NOT removed through 2K23; 2K24/2K25 status by name unverified — do not claim removed.**
- **Source in hand:** NOT in hand as a clip.

### A7. Ladder as weapon / slam opponent onto a ladder / push ladder over
- **What it is:** Carry ladder (L1/LB), strike with it (X/Square), slam/grapple opponent onto a prone ladder, push a climbed ladder over (rapid O/B at its side).
- **Last verified present:** 2K25 (GameRant: all of the above, plus "cannot use the ladder to attack grounded opponents").
- **Verdict: NOT removed.**
- **Source in hand:** Ladder prop mesh pending extraction (see A5).

### A8. Pushing opponent off the ladder / ladder-top struggle (incl. through a table below)
- **What it is:** Shove / strike an opponent on the ladder so they fall — 2K15: "Stop him from claiming the belt by pushing him from the ladder. If you have a table correctly positioned he should go through that too!"
- **Last verified present:** 2K25 — GameRant: "When your opponent starts climbing, press B/Circle at the side of the ladder to push it over"; climb the opposite side and strike/grab them at the top; push the ladder out from under an opponent hanging from the briefcase/belt, then grab them from the hanging position and powerbomb them down.
- **Verdict: NOT removed.**
- **Source in hand:** NOT in hand as a clip.

---

## B. Cage / Hell in a Cell features

### B1. Break-Out Finisher — throw opponent through the steel-cage wall, instant cage win
- **What it is:** Finisher that throws the opponent through the wall of the Steel Cage; winning a Steel Cage match outright.
- **History:** Replaced the older "Steel Cage Superplex" in 2K19 (new, 2 finishers stored). Present in 2K20 (2 finishers).
- **Last game: WWE 2K20 (2019). REMOVED in 2K22** — SmackDown Hotel 2K22 removed-OMG list names it explicitly; same list in the 2K23 guide ("moves removed from the game: … 15. Break-Out Finisher"). No source in this lane shows it returning in 2K23/24/25.
- **What replaced it:** Damage-based wall breaks. 2K25 clips show a wrestler slammed into the cage wall until it shatters ("WALL SHATTERED!") and the opponent is thrown through — but that is accumulated damage, not a finisher instant-win. GameRant 2K25 barricade guide: "Previous WWE games featured 'OMG' moments that displayed cinematic actions like breaking the cage wall… The OMG sequences are no longer available."
- **Verdict: REMOVED, last 2K20, never returned as a finisher. This is the #2 genuine removal on the owner's list.**
- **Source in hand / closest source:** NOT in hand. No 2K19/2K20 clip in hand. 2K26 banks are the first place to check whether a cage-wall finisher clip exists there (unlikely — 2K26 follows 2K25 mechanics — but the wall-break *reaction/damage* clips will be there). Steel-cage mesh: stock in 2K26 bakedfiles, extraction pending; 2K26 registry has `steel_cage` with win conditions ClimbOutOfTheCage / ForceOutOfTheCage / PinSubmission and `cage_escape_meter.jsfb` — no Break-Out win condition.

### B2. Escape Artist — slam opponent through the Hell in a Cell wall (finisher)
- **What it is:** Finisher that slams the opponent through a HIAC wall panel.
- **Last as OMG:** 2K20 — 1 finisher, assignable. **Last verified present:** 2K24 — Dexerto/CharlieIntel 2K24 guides: damage a corner by Irish Whip / ringside attacks until it breaks; "If you have a finisher stacked, you can also use it to break open the cell whenever you're near the corners" / "some wrestlers even have a special finisher… to break the cage wall down." 2K23: two methods — Irish Whip panels a couple of times, or finisher on a stunned opponent near a panel; only the four corner panels break, gate can't break. 2K25 clips show cage-wall smashes. Note 2K19 removed the older "Cell Breaker" OMG and replaced it with damage-based wall breaking.
- **Verdict: NOT removed — de-labelled, still finisher-triggerable.**
- **Source in hand:** NOT in hand as a clip. HIAC mesh: `hell-in-a-cell-2009.zip` in `~/workspace/bannon-mods/` (71.3 MB, RedWolf HIAC 09 `.cak` + `.arenaprofile`), **unextracted**; 2K26 registry has `hiac` with `HIACType.jsfb` only and notes "No HIAC HUD/minigame file exists in the registry."

### B3. Finisher / throw off the top of the Hell in a Cell (incl. through the announce table)
- **What it is:** On the cell roof, at the edge, hit your finisher to throw the opponent off the cell to the floor — classically onto/through the announce table. Also the "Ledge Finisher" variant (2K23): throw opponent from the top of the cell or the stage to the floor.
- **Last verified present:** **2K25** — social clips show a finisher prompt on the cage top, a slam sending the opponent off the cell onto a table at ringside, and a dive carrying the opponent off the cage through the announce table. 2K24: Dexerto — "Irish Whip them to the edge… ensure you have a finisher stocked… Trigger the finisher from the top of the cage"; GameRant 2K24 best finishers: Undertaker chokeslam from the top of the cell through the announcer's desk, Cena AA from the top of the cell, 1 finisher each. 2K23: Ledge Finisher, 1 finisher, "you can even put your opponent through the announcers' table by performing the ledge finisher from the top of the cell towards the table." 2K22: Cell Finisher R2+X / RT+A near a cell corner or on top of the cell.
- **How it worked:** Break out of the cell (damage a corner panel / cell finisher), climb outside with R1/RB, fight on the roof, Irish Whip/drag opponent to the edge (grab B/Circle + L1/LB to drag), finisher stocked, press finisher (R2+X / RT+A, or X/A in the 2K24 GameRant variant) at the edge. Or just push them off (B/Circle) without a finisher.
- **Verdict: NOT removed — present in every game 2K19–2K25 checked. This directly answers the owner's "finishers off the cage" question: they never left.**
- **Source in hand:** NOT in hand as a clip. HIAC mesh unextracted (B2). 2K26 banks: search for cell-top finisher clips.

### B4. Diving off the top of the cell / cage (Nosebleed Daredevil)
- **What it is:** Dive attacks from the top of the chamber pod, steel cage, semi-trailer, or cell. In 2K19 this one skill combined the previous separate cage/chamber/cell diving skills; requires Top Rope Diver.
- **Last as skill:** 2K20. **Last verified present:** 2K25 — clips show wrestlers diving off the cell roof onto downed opponents; 2K22 lists Nosebleed Daredevil as available-to-all; 2K22 HIAC guide: halfway up the cell "launch yourself off for an attack"; 2K24 guides: "you can slowly climb down… or jump off for some style points."
- **Verdict: NOT removed.**
- **Source in hand:** NOT in hand as a clip.

### B5. Put opponent through the roof of the Hell in a Cell
- **What it is:** Finisher/grapple on the cell roof centre panels; the panel gives way and the opponent falls through into the ring.
- **Last verified present:** 2K22 — Outsider Gaming: "use your finisher on the center panels of the roof. The roof panel should give way." 2K24: "The roof of the cell will also break if you slam opponents enough times." **2K23/2K25 status by name unverified in this lane** — do not claim removed; the damage-based roof break is the same family as B2.
- **Verdict: Present through 2K22 verified, 2K24 damage variant verified; later status unverified.**
- **Source in hand:** NOT in hand.

### B6. Steel cage: climb, fight on top, dive off, push opponent off the top
- **What it is:** Climb the cage (R1/RB, with a climb minigame in 2K19), strike while sitting on the cage wall, attack an opponent mid-climb / dive on them mid-ascent, straddle the top, dive off, push an opponent off the top.
- **Last verified present:** 2K23 for climb/dive generally (WarGames cage, §B8, and steel-cage climb in 2K22 guides); **cage-top push-off as a named feat: 2K20** — achievement "Cage Top Drop: Steel Cage: Push off an opponent from atop the Cage." 2K19 revamp notes: "You can attack your opponent while climbing the cage or dive on them mid-ascent… striking while sitting on the cage wall has been added."
- **Verdict: Climb/dive present through 2K23 verified. A dedicated steel-cage-top *finisher* throw (as opposed to HIAC/WarGames) is unverified beyond 2K20 — flag as a gap, not a removal.** The 2K22 "Cell Finisher" input is HIAC-specific.
- **Source in hand:** NOT in hand as a clip. Cage mesh pending extraction from 2K26 bakedfiles; six/eight-sided cage GLBs built in workspace (`bannon-rings-6-8/glb/eightsided_cage.glb`, 660 tris) are Bannon-built, not 2K clips.

### B7. Steel cage escape — door minigame / climb out / escape finisher
- **What it is:** Win by escaping: climb out over the top, or exit through the door.
- **History / last verified:** 2K19: door exit triggers a ref minigame (ref opens the door; fail and the opponent drags you back) — replaced the old "corner superplex to force the door open." 2K20 achievement "Never look back: Steel Cage: Escape through the door." 2K22: after a panel breaks, press R1/RB near the hole to exit; climb-out still a win condition. 2K26 registry: `steel_cage` win conditions ClimbOutOfTheCage / ForceOutOfTheCage / PinSubmission, `cage_escape_meter.jsfb` present.
- **Verdict: NOT removed.** What changed in 2K19 was the *method* (minigame instead of superplex-forced door).
- **Source in hand:** Registry data only (2K26 match-type JSON in repo). No live win check built yet in Bannon (per `bannon-gap-2k26.md`).

### B8. WarGames — dive off the double cage / throw opponent off the cage to win
- **What it is:** WarGames (debut 2K23): two rings, double steel cage, 3v3/4v4. Climb the cage, straddle the top, dive off; or throw an opponent off the top to win by forfeit/throw-out.
- **Last verified present:** **2K23 (debut)** — GameRant: climb R1/RB, halfway press R1/RB again to straddle, R1/RB to stand, X/A to dive off; throw-off: both seated at the top on the left side, opponent stunned, finisher stored, R2/RT + X/A. Outsider Gaming confirms RT+A / R2+X throw-off, finisher needed. 2K official Ringside Report: "Players can steadily make their way up the cage wall, eventually sitting atop the cage before getting to their feet… a long way down… a massive splash!"
- **Verdict: NOT removed — it never existed before 2K23, so there is nothing to restore; it is a *new* cage high-spot to wire, not a removed one. 2K24/2K25 status unverified in this lane (no removal reported).**
- **Source in hand:** NOT in hand. 2K26 registry has `wargames` (WarGames_count.jsfb, UI/Projects/2K23_WarGames) — simulated only, needs two-ring + cage and multi-man engine.

---

## C. Table / superplex spots (ladder- and cage-adjacent)

### C1. Through the Table — put opponent through the announce table with a finisher
- **What it is:** Finisher that puts the opponent through the announce (commentary) table. Assignable in Create-A-Moveset.
- **Last as OMG:** 2K20 — 1 finisher. **Last verified present:** 2K23 — lean opponent on the table, press finisher buttons when prompted, 1 finisher stored. 2K22: same, available as a regular move. **2K24/2K25 by name unverified**; announce-table breaks generally still occur in 2K24/25 clips (B3, C2).
- **Verdict: NOT removed through 2K23.**
- **Source in hand:** Announce table *mesh* paths known from 2K26 (`Props/0006_Announcer_Table/0006_Announcer_Table.mcd` 534,088 B; `0007_Announcer_Table_Cover.mcd`; `4400_Announcer_Table_19.mcd`) — **the .mcd files themselves are NOT in the repo, only the listing** (`extract_props.txt`, 4,992 files). No table-finisher clip in hand. Table prop GLB `0005_table.glb` IS in hand (`~/workspace/bannon-weapons-glb/glb/`).

### C2. Outside Superplex / Apron Superplex — superplex to ringside / from the apron, through a table if placed
- **What it is:** Superplex the opponent from the top rope / apron out to ringside; if a table is placed in range, both crash through it (2K15 guide: "Throw your opponent over the top rope so he is on the apron… Hit the finisher button… Have a table placed in range and the pair should go crashing through it").
- **Last as OMG:** 2K20 — Outside Superplex 1 finisher; Apron Superplex 1 finisher. **Last verified present:** 2K23 — both present as assignable moves (Outside Superplex "like Dana Brooke and Andre Chase"; Apron Superplex, Cesaro's, not pre-assigned to anyone in 2K23, must be assigned). **2K24/2K25 by name unverified.**
- **Verdict: NOT removed through 2K23.**
- **Source in hand:** NOT in hand as a clip. Note Bannon already has a live superplex lineage: wh-mocap-viewer has King 1+3 Winding Nut / 2+4 Suplex clips; the Bannon owner is separately working on a deadlift alley-oop — do not confuse with this OMG superplex.

### C3. Ring Breaker — super-heavyweight superplex breaks the ring, KO win
- **What it is:** Massive superplex that collapses the ring; match ends by KO. Super Heavyweights only in 2K19/20; 3 finishers stored.
- **Last as OMG:** 2K20 — 3 finishers. **Last verified present:** 2K23 — "a Heavyweight wrestler and a Super Heavyweight, or two Super Heavyweights… perform a normal superplex from the corner on the super-heavyweight wrestler." **2K22 method changed:** no finisher needed — damage a body part red, throw opponent into the turnbuckle, lift onto the top turnbuckle facing the middle, hold B/Circle + superplex; only Super Heavyweights can do it (CharlieIntel).
- **Verdict: NOT removed — de-OMG'd and de-gated (no finisher cost in 2K22+). 2K24/2K25 unverified by name.**
- **Source in hand:** NOT in hand as a clip. Ring-collapse is a ring/arena event, not a weapon mesh — needs ring-kit + break animation; 2K26 ring-kit GLBs are in hand (`bannon-actual-arenas/glb/`).

### C4. Table Finisher — put opponent through a (regular) table with a finisher
- **What it is:** Attack that puts the opponent through a table; assignable in Create-A-Moveset; 1 finisher stored (2K19/20).
- **Last verified present:** 2K23 as a regular move (SmackDown Hotel 2K22 list: "Table Finisher: Perform an attack that puts your opponent through a table (can be assigned in Custom Move-Set)"). **2K24/2K25 by name unverified.** Flaming-table variant (ignite table, 1 finisher, then a move through it) was a 2K15–2K20 OMG-era mechanic; its 2K22+ status is unverified in this lane.
- **Verdict: NOT removed through 2K23; flaming-table finisher status unverified — flag, do not claim.**
- **Source in hand:** Table GLB `0005_table.glb` in hand; no finisher clip in hand.

### C5. Pod People — spear opponent through the Elimination Chamber pod
- **What it is:** Spear the opponent through the glass of an Elimination Chamber pod. 1 finisher stored.
- **Last as OMG:** 2K20. **Last verified present:** 2K23 — heavyweight/super-heavyweight only, lean opponent on the pod glass, press finisher buttons. 2K24: a social post notes Chamber pods can be broken "if their body is red and damaged" — the break mechanic persists in some form, but the named finisher is unverified beyond 2K23.
- **Verdict: NOT removed through 2K23; 2K24/2K25 by-name status unverified.**
- **Source in hand:** NOT in hand. Chamber mesh: **og-elimination-chamber-fixed.zip in `~/workspace/bannon-mods/` is a 1.7 KB HTML document, not a zip — nothing usable.** The Rev Free Pack Chamber `.cak` is next in the CAK extraction lane per `bannon-gap-2k26.md`, not yet pulled. 2K26 registry references `Props/2511_Elimination_Chamber` and `Props/6312_Elimination_Chamber2017` (paths only).

### C6. Coast to Coast — Shane McMahon Tree-of-Woe dropkick across the ring
- **What it is:** Opponent in Tree of Woe in the corner; attacker runs/coast-to-coasts across the ring and dropkicks them.
- **Last as OMG:** 2K20 (new in 2K19). **Last verified present:** 2K23 — assignable, not pre-assigned to Shane in 2K23. **2K24/2K25 unverified.**
- **Verdict: NOT removed through 2K23.** Ladder/cage-adjacent high spot, included because it is a signature "extra" fans cite.
- **Source in hand:** NOT in hand as a clip.

### C7. Catching Finisher — catch a diving opponent mid-air with your finisher ("RKO outta nowhere")
- **What it is:** Interrupt an opponent's diving attack by catching them mid-air with a finisher. Directly relevant to ladder/cage dives (catch someone diving off a ladder/cell).
- **Last as OMG:** 2K20 — 1 finisher. **Last verified present:** 2K23 — assignable; "use L1/LB to throw a running opponent in the air, then press the finisher buttons quickly" — explicitly cited for "RKOs Outta Nowhere." **2K24/2K25 unverified.**
- **Verdict: NOT removed through 2K23.**
- **Source in hand:** NOT in hand as a clip. Note Bannon's only live 2K26 animation is the chop (clip 4662) — catching-finisher clips would come from the 2K26 bank decode (§E).

---

## D. What was actually removed (summary of genuine removals in this lane)

| # | Feature | Last game | Notes |
|---|---------|-----------|-------|
| 1 | **OMG Moments as a system** (label, Skills/Abilities assignment, finisher-cost gate) | **WWE 2K20 (2019)** | 37 OMGs in 2K20; label dropped in 2K22, most moves kept as regular/all-superstar moves |
| 2 | **Diving finisher off a ladder** (Frog Splash / Swanton / Super Stomp / RKO off ladder, incl. through a table) | **WWE 2K20 (2019)** — **returned in WWE 2K25 (2025)** | Gap 2K22–2K24; the single biggest "they took it out" item, now back |
| 3 | **Break-Out Finisher** (cage-wall throw = instant steel-cage win) | **WWE 2K20 (2019)** | Never returned as a finisher; wall break is now damage-based |
| 4 | Steel Cage Superplex (the pre-2K19 cage finisher) | **WWE 2K18 (2017)** | Replaced by Break-Out Finisher in 2K19, which was itself removed in 2K22 |
| 5 | "Cell Breaker" OMG (HIAC wall break as a named OMG) | **WWE 2K18 (2017)** | Removed in 2K19, replaced by damage-based wall breaking + Escape Artist |

Everything else in §§A–C survived the OMG cull in some form through at least 2K23, and the cage-top finishers (B3) and ladder finishers (A1) are verified in 2K25.

### Also removed in 2K22 but OUT of this lane (noted so the parent lane doesn't double-count)
All backstage OMG Moments (Locker Powerbomb, Locker Superkick Combo, Office Table Powerbomb/DDT, Breaker Box Spear, TV Monitor Spear, Car Finisher, Kendo-Assisted Yes! Lock, Triple Powerbomb 1 & 2, Skull Crushing Big Boot, King of Swing, Powerbomb into Boston Crab, Unicorn Stampede) — removed in 2K22 per SmackDown Hotel, mostly because the backstage area was rebuilt and/or the wrestlers left WWE. Only "Through the Car Window" / "Throw into the Spotlight" survived in 2K23's new backstage.

---

## E. Where the files / clips would live — closest source in hand

**Bottom line: no ladder/cage finisher clip is in hand yet. The work is (1) a clip-name search in the 2K26 banks, (2) extraction of the HIAC/TLC/Chamber `.cak`s already in the workspace, (3) 2K19/2K20 game files if the owner wants the exact OMG-era clips (not in hand).**

| Need | Closest source in hand | Status |
|------|------------------------|--------|
| Ladder/cage/cell/chamber finisher & dive clips | WWE 2K26 animation banks — 4,829 clips in 26 banks, 97 landed (26 motions), 169 decoded, 932 verified moves (per MEMORY.md 2026-11-22) | **Not yet searched for ladder/cage names.** Next step: clip-name search for `Ladder*`, `Cage*`, `Cell*`, `Chamber*`, `OMG*`, `Dive*`, `Superplex*`, `Bridge*` in the bank manifests; decode hits. If 2K26 kept the 2K25 ladder-finisher return, A1/A2 clips should be there |
| Ladder finisher / dive clips, OMG-era exact (2K19/2K20) | None | **Not in hand.** No 2K19/2K20 game files, clips or moveset data in the workspace found in this lane. Would need a 2K19/2K20 pull (same route as the 2K26 bakedfiles pull) |
| Ladder-finisher return, 2K25-era exact | None | **Not in hand.** No 2K25 files in the workspace found in this lane |
| HIAC structure mesh | `~/workspace/bannon-mods/hell-in-a-cell-2009.zip` (71.3 MB, RedWolf HIAC 09 `.cak` + `.arenaprofile`) | **In hand, unextracted.** CAK → GLB lane (Aurora CAK Foundry / `unarc`, YOBJ→GLB) |
| TLC / ladder-match structure + ladder mesh | `~/workspace/bannon-mods/tlc-2009-ses.zip` (121 MB RAR5 → `TLC2009_SEs.cak` 148,970,023 B + `.arenaprofile` + `.propsprofile` 2,726 B) | **In hand, unextracted.** `.propsprofile` placement rows already readable |
| Elimination Chamber mesh | `og-elimination-chamber-fixed.zip` (1.7 KB HTML, not a zip) | **NOT in hand — broken file.** Rev Free Pack Chamber `.cak` is next in the CAK lane, not yet pulled. 2K26 registry paths only: `Props/2511_Elimination_Chamber`, `Props/6312_Elimination_Chamber2017` |
| Steel cage mesh | 2K26 bakedfiles (stock) | Extraction pending; no separate cage file. 2K26 registry: `steel_cage`, `cage_escape_meter.jsfb` |
| Announce table mesh | 2K26 `Props/0006_Announcer_Table/0006_Announcer_Table.mcd` (534,088 B), `0007_Announcer_Table_Cover.mcd`, `4400_Announcer_Table_19.mcd` | **Paths only — .mcd files NOT in repo, only the listing** (`extract_props.txt`). Table prop GLB `0005_table.glb` IS in hand (`~/workspace/bannon-weapons-glb/glb/`) |
| Ladder prop mesh | 2K26 bakedfiles (stock) | Extraction pending; ladder is currently a procedural weapon entry in Bannon with no climb/grab check |
| Ring kit (for Ring Breaker) | 2K26 ring-kit GLBs | In hand (`~/workspace/bannon-actual-arenas/glb/`) |
| Six/eight-sided cage GLBs | `~/workspace/bannon-rings-6-8/glb/` (incl. `eightsided_cage.glb`, 660 tris) | Built in workspace, **not in repo, not wired** — Bannon-built, not 2K clips |
| 2K19 textures | `~/workspace/bannon-2k19-texture-hunt.md` | Textures only; no 2K19 animation clips verified in this lane |
| TNA Impact PS2 (3.5 GB rar, teardown in workspace) | `~/workspace/bannon-tna-impact-ps2/` | **Not searched for ladder/cage clips in this lane.** TNA has Six Sides of Steel / Ultimate X — a possible non-2K source, but no clip identified; do not claim |
| Move-pack mods in workspace | `~/workspace/bannon-mods/dexter-move-pack.zip`, `golden-modders-move-weapon-pack.zip` | **Not inspected in this lane** — contents unchecked; possible move-clip source, do not claim |
| 2K26 match-type wiring (already in repo/workspace) | `assets/matchtypes/wwe2k26-match-types.json` + `~/workspace/bannon-wiring-weapons-cages-mitb/BANNON_2K26_MATCHTYPES_WIRING.json` | `mitb_ladder` (GrabHangingObject, `Ladder_Minigame.jsfb`), `steel_cage` (ClimbOutOfTheCage / ForceOutOfTheCage), `hiac` (HIACType only, no HIAC HUD/minigame), `elimination_chamber`, `wargames` — all simulated, none live. Ladder climb+grab win check and cage-escape win checks **not built** |

### Wiring order (suggested, for the parent to approve)
1. Clip-name search in the 2K26 banks for A1/A2/B1/B3/C5 names; decode any hits (they are the cheapest source — already in hand in bank form).
2. Extract HIAC 2009 + TLC 2009 `.cak`s (already in hand) for structure meshes; Chamber `.cak` pull (not in hand).
3. Build the two genuine removals first: diving ladder finisher (A2, 2K25 form) and Break-Out Finisher (B1, 2K20 form, 2-finisher cost, instant cage win).
4. Then wire the survivors that Bannon still lacks live: ladder climb+grab win check, cage-escape win checks, cell-top finisher/throw (B3), ladder-bridge powerbomb (A6), Pod People (C5).
5. Only if the owner wants the *exact* OMG-era clips: pull 2K19/2K20 game files — not in hand, separate acquisition.

---

## Sources

- SmackDown Hotel — WWE 2K19 All Skills & OMG Moments: https://www.thesmackdownhotel.com/news/wwe2k19/wwe-2k19-all-skills-omg-moments-full-list-details
- SmackDown Hotel — WWE 2K20 All Skills & OMG Moments: https://www.thesmackdownhotel.com/news/wwe2k20/wwe-2k20-all-skills-omg-moments-full-list-and-how-to-perform-them
- SmackDown Hotel — WWE 2K22: What Happened to Abilities, Skills & OMG Moments: https://www.thesmackdownhotel.com/news/wwe2k22/wwe-2k22-what-happened-to-abilities-skills-omg-moments
- SmackDown Hotel — WWE 2K23: All OMG Moments & How To Perform Them: https://www.thesmackdownhotel.com/news/wwe2k23/wwe-2k23-all-omg-moments-how-to-perform-them
- TheGamer — WWE 2K20: How To Perform Special Actions And OMG! Moments: https://www.thegamer.com/wwe-2k20-how-to-perform-special-actions-omg-moments/
- GamesHedge — WWE 2K20 OMG Moments Guide: https://www.gameshedge.com/wwe-2k20-omg-moments-guide/
- WhatCulture — WWE 2K15: How To Perform The Most Extreme Moments: https://whatculture.com/gaming/wwe-2k15-how-to-perform-the-most-extreme-moments/page/2
- Magic Game World — WWE 2K23: How to Climb a Ladder in Ladder Matches: https://www.magicgameworld.com/wwe-2k23-how-to-climb-a-ladder-in-ladder-matches/
- GameRant — How To Win A Ladder Match In WWE 2K25: https://gamerant.com/wwe-2k25-how-win-ladder-match/
- GameRant — How To Break The Barricade In WWE 2K25: https://gamerant.com/wwe-2k25-how-break-the-barricade/
- Bleacher Report — WWE 2K25: Top Gameplay Videos and Comments from WWE Superstars: https://bleacherreport.com/articles/25167727-wwe-2k25-top-gameplay-videos-and-comments-wwe-superstars
- GameScreed — WWE 2K25 Review: https://www.gamescreed.com/reviews/wwe-2k25-review
- Press-Start — WWE 2K25 Review – We The Ones: https://press-start.com.au/reviews/ps5-reviews/2025/03/14/wwe-2k25-review-we-the-ones/amp/
- BloodySlam — Fans slam WWE 2K25 over 'new features': https://www.bloodyslam.com/news/hate-this-company-fans-slam-wwe-2k25-over-new-features-added-ahead-of-its-release/
- Dexerto — WWE 2K24: How to escape Hell in a Cell cage, climb, & throw opponent off: https://www.dexerto.com/gaming/wwe-2k24-how-to-escape-hell-in-a-cell-cage-climb-throw-opponent-off-2575568/
- CharlieIntel — WWE 2K24 Hell in a Cell: How to escape, climb & throw opponents from cage: https://www.charlieintel.com/wwe-2k/wwe-2k24-hell-in-a-cell-how-to-escape-climb-throw-opponents-from-cage-309530/
- Outsider Gaming — WWE 2K22: Complete Hell in a Cell Match Controls and Tips: https://outsidergaming.com/wwe-2k22-complete-hell-in-a-cell-match-controls-and-tips/
- RealSport101 — How to throw your opponent off hell in a cell in WWE 2K23: https://realsport101.com/article/how-to-throw-off-hell-in-a-cell-in-wwe-2k23
- GameRant — The Best Finishers in WWE 2K24 (& How To Perform Them): https://gamerant.com/wwe-2k24-best-finishers-how-to-perform/
- GameRant — WWE 2K23: Wargames Guide & How To Win: https://gamerant.com/wwe-2k23-wargames-guide-how-win/
- Outsider Gaming — WWE 2K23 WarGames Controls Guide: https://outsidergaming.com/wwe-2k23-wargames-controls-guide-how-to-get-weapons-and-dive-off-the-cage/
- 2K Newsroom — WWE 2K23 Ringside Report #1 Showcases WarGames: https://newsroom-anz.2k.com/news/wwe-2k23-ringside-report-1-showcases-wargames
- The Outerhaven — WWE 2K19 Features Roundup Part One (HIAC & Steel Cage improvements): https://www.theouterhaven.net/2018/09/wwe-2k19-features-roundup-part-one/
- CharlieIntel — How to break the ring in WWE 2K22: https://www.charlieintel.com/games/how-to-break-the-ring-in-wwe-2k22-165737/
- SuperCheats — What are the Skills in WWE 2K19?: https://www.supercheats.com/wwe2k19-cheats-tips-strategy/walkthrough/what-are-the-skills-in-wwe-2k19
- Attack of the Fanboy — WWE 2K22 – How To Use Ladders: https://attackofthefanboy.com/guides/wwe-2k22-how-to-use-ladders/
- 18183 — Ladder Match Guide In WWE 2K23: https://en.18183.com/4405465.html
- TrueAchievements — WWE 2K20 Achievements (Cage Top Drop, By Gawd!): https://www.trueachievements.com/game/WWE-2K20/achievements?gamerid=382656
- Workspace: `~/workspace/bannon-gap-2k26.md`, `~/workspace/bannon-predecoded-inventory.md`, `~/workspace/bannon-wiring-weapons-cages-mitb/BANNON_2K26_MATCHTYPES_WIRING.json`, `~/workspace/bannon-2k26-announce-table/announce-table-measurements.md`, `~/workspace/bannon-mods/` listing.

## Caveats / conflicts recorded
- **Ladder-finisher vs diving-ladder-finisher:** sources use "ladder finisher" for both the paired on-ladder grapple (present 2K22–2K25) and the diving finisher off the ladder (gone 2K22–2K24, back 2K25). This report keeps them separate (A1 vs A2); collapsing them is how the "removed / not removed" argument online goes in circles.
- **Swanton-through-table dispute:** a 2025 post claiming 2K20 was the last game for it was heavily disputed in comments, with users saying basic dives through tables still worked in 2K22–2K25. Best-supported reading: basic dive yes, finisher-gated dive no (until 2K25). Flagged, not settled by a single authoritative source.
- **2K24 status by name** is unverified for: paired Ladder Finisher, Table Finisher, Through the Table, Outside/Apron Superplex, Ring Breaker, Pod People, Coast to Coast, Catching Finisher. No removal was reported for any of them; do not present unverified as removed.
- **2K26 (the game) status** was not researched via the web in this lane; all 2K26 statements here are about the files/banks in the Bannon workspace, per MEMORY.md and workspace files.
