# Devil Within — Full Content Reference (for God Within)

Tekken 5's Devil Within, as a design reference for Bannon's God Within roam mode.
Synthesized 2026-11-20 from: CJ800's GameFAQs FAQ v2.30a (13 Oct 2006 — moves list,
damage data, mob list, walkthroughs), Tekken Wiki / Tekkenpedia, and the MrPrinceYL
static recompilation docs (DevilWithin.md, coop.md — engine internals, file inventory,
debug menus, cut content). The FAQ's room-by-room walkthroughs (sections 08–12) are
NOT reproduced here — consult the live FAQ for those; this doc covers systems, combat,
stages, enemies, bosses, progression, story and data tables.

Live sources:
- FAQ: https://gamefaqs.gamespot.com/ps2/920588-tekken-5/faqs/35670
- Tekken Wiki: https://tekken.fandom.com/wiki/Devil_Within_(Mode)
- Tekkenpedia: https://eng.tekkenpedia.com/ (Devil Within)
- Recomp: https://github.com/MrPrinceYL/tekken5-recomp and
  https://github.com/MrPrinceYL/devilwithin-coop (cloned under ../MrPrinceYL_*/)

## 1. What it is

A 3D action-adventure beat-'em-up bundled with Tekken 5 (PS2, 2005), starring Jin
Kazama. Five stages, all indoors: multi-tiered hallways and interconnected passages,
with platforming, puzzles, breakable objects, and a boss at the end of each stage.
4–6 hours for a full clear, 2–3 hours rushing. Story follows Jin after Tekken 4,
hunting for his mother and a cure for the Devil Gene; he is ambushed by JACKs, wakes
in a G Corporation lab, fights through labs into Aztec-style ruins, and faces Ogre
and True Ogre again. The mode is a direct ancestor of Tekken 6's Scenario Campaign.

God Within takeaway: this is the combat-and-exploration template for the roam mode —
room-to-room brawling with platforming and puzzles, a transform meter (Devil gauge)
that maps to the daemon core, and a rank/reward loop per stage.

## 2. Controls (PS2)

| Input | Action |
|---|---|
| Left stick | Move |
| Right stick | Move camera |
| Square | Punch |
| X | Kick |
| Triangle | Guard |
| Circle | Jump (press twice = double jump) |
| L1 | Special moves (modifier) |
| L2 / R2 | Change lock-on target |
| R1 | Lock on |
| R3 | Reset camera |
| Select | 2D map on/off |
| Start | Pause |

D-pad does nothing in-game. Movement extras: couch dash (tilt up + release quickly),
sidesteps (tilt left/right + release), evade back, rolling (Circle while locked on),
back flip (hold Circle + tilt back + release), quick recovery (hold guard as you hit
the floor), mid-air jump (press Circle while falling off a ledge).

## 3. Combat system — Jin's moves + damage

P = Punch (Square), K = Kick (X). `#` = move stick down/left/right. `*` = works
while holding lock-on (R1). Damage values are the FAQ's measured numbers.

### Jin Kazama

| Move | Command | Damage |
|---|---|---|
| Punch combos | PP / PPP / PPPP / PPPPP | 2 / 4 / 6 / 10 |
| Punch-kick combos | PK / PPK | 4 / 6 |
| Punch-throw combos | PP#+P / PPP#+P / PPPP#+P | 4 / 6 / 8 |
| Kick combos | KK / KKK / KKKK | 4 / 7 / 13 |
| Demon's Paw | While running, P | 6 |
| Spinning Flare Kick | While running or dropping mid-air, K | 7 |
| Electric Wind Godfist | While couch dash, P | 7 |
| L.L.R.K. | While couch dash, K (K again = Spinning Flare Kick) | 5 (+7) |
| Thunder God Fist | While sidestep, P or Circle+P (K = extra hit) | 8 (+3) |
| Double Lift Kick | While sidestep, K or Circle+K | 7 |
| Mid air punch | While jumping, P | 7 |
| Mid air kick | While jumping, K | 4 |
| Stomp kick | After double jump / mid-air jump, Circle again | 3 |
| Stomp punch | After double jump, P | 8 |
| Kazama Fury + left hook | Hold L1 + P | 15 |
| Hopping Roundhouse Kick | Hold L1 + K (first hit 3, second 5) | 8 |
| Throw | Near a mob, P+K | 3 |
| Throw 2 | Behind a mob, P+K | 5 |
| Transform into Devil Jin | Devil gauge full: hold L1 + Triangle | 0 |

### Devil Jin (transformed)

Same skeleton, 1.5x damage, plus laser specials. Differences:

| Move | Command | Damage |
|---|---|---|
| Punch combos | PP / PPP / PPPP / PPPPP | 3 / 6 / 9 / 15 |
| Punch-kick combos | PK / PPK | 6 / 9 |
| Punch-throw combos | PP#+P / PPP#+P / PPPP#+P | 6 / 9 / 12 |
| Kick combos | KK / KKK / KKKK | 6 / 10 / 20 |
| Demon's Paw | While running, P | 9 |
| Roundhouse to Triple Spin Kick | While running, K | 14 |
| Rising Uppercut | While couch dash, P | 10 |
| Roundhouse Kick | While couch dash, K (K again = extra hit) | 9 (+7) |
| Thunder God Fist | While sidestep, P or Circle+P (K = extra hit) | 10 (+5) |
| Demon's Hoof | While sidestep, K or Circle+K | 10 |
| Mid air Uppercut | While jumping, P | 8 |
| Mid air Double Lift Kick | While jumping, K | 6 |
| Spinning Flare Kick | While dropping mid-air, K | 10 |
| Stomp kick | After double jump / mid-air jump, Circle again | 3 |
| Stomp punch | After double jump, P | 10 |
| Hellfire Blast | Hold L1 + P | 10 |
| Roundhouse Hellfire Blast | Hold L1 + K (damage by distance) | 5–10 |
| Infernal Destruction | P+K while jumping / mid-air (damage by distance) | 10–17 |
| Throw / Throw 2 | P+K near / behind a mob | 5 / 7 |
| Change back to Normal Jin | Hold L1 + Triangle | 0 |

### Other damage types

| Type | Notes | Damage |
|---|---|---|
| Wall hit | Mob knocked into a solid wall (breakables don't count) | 1 |
| Knocked by other mobs | Launched mob bowls into a nearby mob | 0–2 |
| Knocked by objects | Hover cart / pendulum pushed into a mob (random; can crush to death vs a wall) | ? |
| Falling off cliffs | Instant death; no energy drops; mob never respawns | ! |
| Attack on downed mob | Same as 5th punch-combo hit; mobs quick-recover so nearly unusable | 4 |
| Attack on downed mob 2 (Devil Jin) | Hellfire blast on a downed mob | ? |

### Devil gauge (the transform meter)

- Under the health bar. Fills by fighting mobs and by taking injury.
- Full gauge: hold L1 + Triangle to transform into Devil Jin. Transforming pushes
  surrounding mobs away — an escape tool.
- Devil Jin: 1.5x damage, 2x Force points from kills. BUT health AND devil gauge
  drain slowly while transformed; Hellfire Blast drains the gauge faster.
- Gauge empty = revert to normal Jin. Can revert any time with L1 + Triangle.
- Gauge does NOT carry between stages — it empties after each stage, so burn it on
  the boss.
- Health drain while transformed counts toward the stage's Total Damage rank.

God Within mapping: the Devil gauge IS the daemon-core template — a meter that
fills from fighting/taking hits, unlocks a stronger form with a cost, and resets
per run. The transform-as-escape (pushback on transform) is a mechanic worth
stealing directly.

### Combo bonus (Force points)

Combos chain across mobs if you are quick. Bonus paid when the combo ends:

| Hits | Bonus Force |
|---|---|
| 5–8 | 10 |
| 9–19 | 50 |
| 20–29 | 150 |
| 30–39 | 300 |
| 40–49 | 600 |
| 50–59 | 800 |
| 60–69 | 1,000 |
| 70–79 | 1,200 |
| 80–89 | 1,400 |
| 90–99 | 1,600 |
| 100+ | 1,800 |

## 4. Stages

Five areas, each 4 sub-areas + boss room + save room (old warp list: exactly 6 rooms
per area — 1–4, 5 boss, 6 save; later versions added rooms 7–9). Internal names from
the recomp (TK5DATA2 area/ + mpl.txt): `lab_A`, `lab_B`, `egy_A`, `blu_A`, `blu_B`.

| Stage | Area | Theme | Boss | Boss (internal) |
|---|---|---|---|---|
| 1 | lab_A — Laboratory A | G Corp lab | Modified Gun Jack | boss1 (`kmb1`: machine gun, shotgun, jump shot) |
| 2 | lab_B — Laboratory B | G Corp lab (child's room) | Clone-Heihachi (Heihachi clones) | boss2 (Heihachi/Kazuya movesets; variants A–D) |
| 3 | egy_A — Egypt A | Aztec temple ruins | Ogre (True Ogre per wiki; recomp: boss3 = Ogre) | boss3 (soundset `c_03_ogre`) |
| 4 | blu_A — Blue Ruins A | Mystical grey/green ruins (alien-ship feel) | Soul Sphere (arena boss: core, crystals, satellites, barrier + monster waves) | `BossStage04` (arena object, NOT a character — this is why there is no boss4) |
| 5 | blu_B — Blue Ruins B | Same theme, harder | Ogre then True Ogre / Monstrous Ogre | boss3 then boss5 (True Ogre; `METAMO` = transformation) |

Notes:
- Stage 2's boss arena is a child's room — the Heihachi clones tie to Kazuya's
  childhood trauma (per Tekken Wiki). Story layer, not just a fight.
- Stage 4's "boss" is an arena object with a core, crystals, satellites and a
  barrier, plus monster waves — confirmed by the recomp (blu_A_005.pak contains
  `obj_bg_blu_BossStage04_C_00`, Core/Cry/Sat/Barrier, hit zone
  `hitBossStage04_A`). The missing boss4 number is explained: boss 4 IS the arena.
- StarBlade (the spaceship item that unlocks StarBlade in Arcade History) is hidden
  in Stage 4-2, room 1: breakable wall under a high ledge (blast it as Devil Jin
  with L1+Square), jump the tiles, collect the ship in the next room, then beat
  Stage 4. The recomp confirms the item object
  `obj_obj_item_starblade_p00_d00` in `blu_A_002.pak`.
- The old warp list (`area/mpl`, no extension) has coordinates per room; the final
  `area/mpl.txt` has 81 entries (5 areas + test maps). Room numbering in the FAQ
  (e.g. "3-3, Room #23") is the FAQ's own numbering, not the game's.

### Objects and puzzle elements (FAQ section 05)

- **Access control** — breakable; unlocks doors; appears after clearing a room's
  mobs; can be a stepping-stone.
- **High-level access control** — unlocks heavily locked doors.
- **Cracks** — wall/floor cracks (cardboard-box walls, glass floor panels in
  Stages 1–2); breakable; hide items or passages.
- **Crate / Crate tower** — treasure-chest type; contains blue/red energy (or
  nothing); usable as stepping-stones / platforms.
- **Door** — open by punching/kicking. Mini-map colours: yellow = locked, red =
  heavily locked, blue = leads to another area.
- **Energy** — blue = Force points; red = health. Hidden ones (from crates/mobs)
  disappear after a while; placed ones stay forever.
- **Evil Symbol** — collectible, looks like the tattoo on Jin's left arm; only
  appears on the 2nd playthrough onward; 8 per stage, 40 total; exchanged for
  expensive Tekken 5 customization items after beating a stage (see §7).
- **Floor switch** — puzzles; place objects (e.g. hover cart) on them.
- **Hover cart** — unbreakable; push by punching/kicking; puzzle + platform +
  weapon (push it into mobs); respawns at its original spot after a while.
- **Pendulum** — swing the platform by attacking it (combos = more momentum);
  platform as transport and as a hammer vs mobs; can hit you too.
- **Stone tile** — collapsible platform; reappears after collapsing.

### Saving / checkpoints

- Save rooms (walk to the circle device) — disabled in Stage Select mode.
- Can also save after beating a stage. Checkpoints per room (retry restarts at the
  checkpoint room). If you quit to the main game / turn off, Continue is disabled
  but progress is intact — use Load Data.

## 5. Enemies (mob list — FAQ section 13, HP/FP data)

The FAQ author invented the mob names (no official names exist — the recomp
confirms: `common/char_prof.bin` holds only internal IDs like `chr_…`, and the
game's text is all font graphics). Internal IDs from the recomp are given where
known. Four groups: Droids, JACKs, Super Soldiers, Ancients. HP = hit points,
FP = Force points awarded. Levels change colour/markings and raise HP.

### Droids (`tk_*` standard/speed/tricky/power — Stages 1–3)

Male droids fight like Bruce/Bryan; female like Hwoarang/Christie.

| Name | Lv | HP | FP | Appearance |
|---|---|---|---|---|
| Adam & Eve | 1 | 10 | 150 | White body |
| Adam & Eve | 2 | 12 | 200 | Gray body |
| Adam & Eve | 3 | 14 | 300 | Black body, red head markings |
| Adam & Eve | 4 | 16 | 300 | Gray body, yellow head marking |

### JACKs (`tk_*` — Stages 1–3; JILLs fight like Nina/Xiaoyu, faster than JACKs)

| Name | Lv | HP | FP | Appearance |
|---|---|---|---|---|
| JACK | 1 | 14 | 150 | Black body, pink linings |
| JACK | 2 | 17 | 200 | Dark body, orange mohawk + linings |
| JACK | 3 | 20 | 300 | Black body, purple markings |
| JACK | 4 | 23 | 300 | Pale golden body |
| JILL | 1 | 10 | 200 | Black + silver body |
| JILL | 2 | 12 | 300 | Crimson body, red markings |
| JILL | 3 | 13 | 300 | Pale golden body |

### Super Soldiers (Tekken Force members, experimented on — plugs all over their bodies)

Normal size (Duke): elbow blades, fight like Lei/Julia/Raven. Large (Regal):
bare hands, fight like Steve/Marduk.

| Name | Lv | HP | FP | Appearance |
|---|---|---|---|---|
| Duke | 1 | 15 | 200 | Normal size, red eye shield |
| Duke | 2 | 17 | 300 | Normal size, darker skin, blue eye shield |
| Regal | 1 | 20 | 200 | Large size, blindfolded |
| Regal | 2 | 23 | 200 | Same, darker, red pants |

### Ancients (`mon_*` — mutated human prisoners guarding the ruins; chest scar from mutation)

Appear from Stage 3-3 onward. Bald/Spike Punks fight like the male/female droids;
Brawler Punks like Regal; Karura like normal super soldiers; Higer like JILLs;
El Diablo like JACKs.

| Name | Lv | HP | FP | Appearance |
|---|---|---|---|---|
| Bald Punk | 1 | 11 | 400 | White skull, grayish skin, orange chest scar |
| Bald Punk | 2 | 14 | 400 | Black skull, blue-gray skin, red scar |
| Bald Punk | 3 | 16 | 500 | Same, light gray skull |
| Spike Punk | 1 | 11 | 400 | Spiky mohawk, leg spikes, glowing purple scar |
| Spike Punk | 2 | 14 | 400 | Same, light blue-gray skin |
| Spike Punk | 3 | 16 | 500 | Same, darker skin, pale golden mohawk |
| Brawler Punk | 1 | 17 | 400 | Large, red chest scar |
| Brawler Punk | 2 | 21 | 400 | Blue skin, red scar |
| Brawler Punk | 3 | 24 | 500 | Dark skin, red scar |
| Higer | 1 | 11 | 400 | Alien head, single eye, tall + slim, red scar |
| Higer | 2 | 13 | 500 | Same, darker skin, orange bits + scar |
| Karura | 1 | 17 | 400 | Bird beak, blades on both hands, red scar |
| Karura | 2 | 20 | 500 | Same, darker skin, orange bits + scar |
| El Diablo | 1 | 21 | 500 | Grayish skin, head horns, red scar |
| El Diablo | 2 | 24 | 500 | Same, darker skin, orange bits on arms/legs |

### Enemy system facts (from the recomp)

- 60 character profiles in `char_prof.bin` (Jin 0, Devil Jin 7, boss2 variants 1–4,
  testchr 5/6/57, boss1 56, boss3 58, boss5 59). Enemy types `tk_*` (standard1/2,
  speed1, tricky1, power1/2) and `mon_*` (same variants), each in levels lv1–lv4.
  Level variants share a model but draw with a texture group offset
  (e.g. `chr_mon_standard1_lv1` model names GIDX 0x8B4–0x8BB, group −32 → drawn
  with 0x894–0x89B; soldiers lv2–4 +32/+64/+96; boss 2 B–D +32…+96).
- Enemies use the SAME input path as the player: an input record (0x15C6A0) whose
  controller field is 0 = Pad 1, < 0 = AI buffer. The AI writes its decisions into
  the same buffer the pad would fill. (This is how the co-op mod drives player 2
  and how "take over enemy" works.)
- Teams: figure data +0x300A; only figures of different teams can hit each other
  (checked at 0x16F930). Player team 0.
- Enemy AI: per-figure AI record (index at figure +0x148); +0 bit 4 = AI halted.
  AI scripts are `bhb_ai_*` (e.g. `bhb_ai_boss5_lv1`); boss5's lv2 AI is MISSING
  from the disc (only lv1 shipped).
- Health/devil-gauge manager at figure data +0x3004: HP +0x301C / max +0x3020,
  team +0x300A, devil gauge +0x3024 / max +0x3028. Position matrix +0x70, yaw
  +0x110. Target = figure data +0x3030 (serial number, −1 = none; +0x302C mode),
  set by room scripts.
- Loot on kill: gold + life items spawn like defeated-enemy drops (0x148F20);
  gold amount scales with enemy level. Item types: 0x873 gold, 0x876/0x877 life
  S/M, 0x878 life L (exists in the table but never chosen as loot and never
  placed in any room — effectively unused).
- Scale: areas sit at ~120000 units; a figure is ~200 units wide.
- Camera: follows the player figure (ManMgr entry +0); camera data +0x10 distance
  (Lab A: 4500), +0x0C/+0x20 height (1000). Profile +0x20 = body size (100 Jin
  and soldiers, boss1 300, boss2 A/3/5 400, boss2 D 500) — camera distance/height
  scale with it.

## 6. Progression / ranking / rewards

### Result screen (after each stage)

7 aspects, each ranked, feeding an overall rank: clear time, Force points, combo
max, K.O. rate, total damage, boss battle, retry. Overall rank multiplies Force
into Tekken 5 gold. Clear bonus: +5,000 Force per stage cleared.

Formula: (Force collected + 5,000) × rank multiplier = gold.

| Overall rank | Easy | Medium | Hard | Very Hard |
|---|---|---|---|---|
| S | 2.4 | 3.4 | 4.0 | 4.6 |
| A | 1.9 | 2.6 | 3.1 | 3.6 |
| B | 1.5 | 2.0 | 2.4 | 2.8 |
| C | 1.2 | 1.5 | 1.8 | 2.1 |
| D | 1.0 | 1.2 | 1.4 | 1.6 |

- Clear time: faster = better; skipping fights lowers K.O. rate; S time + 100% KO
  is possible. Each stage has its own S standard.
- Force points: kill in Devil form for 2x Force. Each stage has its own S standard.
- Combo max: use big groups; Hellfire Blast spam on stage 1/2/3/5 bosses builds
  cheap combos.
- K.O. rate: kill ALL mobs in the stage for 100% (don't skip optional fights).
- Total damage: less damage taken = better; Devil-form health drain counts.
- Boss battle: beat the boss fast with minimum moves.
- Retry: each retry drops one rank; S needs a deathless clear.

### Difficulties

Four: Easy, Medium, Hard, Very Hard (stage select: level 0–3 in the debug menus).
Clearing on Medium unlocks the permanent-Devil-Jin trick (see §7).

## 7. Unlockables and secrets

### Clear-game rewards (beat Devil Within, any difficulty)

- Play as Devil Jin in Tekken 5
- Fight in Cathedral (Tekken 5 stage)
- Fight in Final Stage (Tekken 5 stage)
- Fight in Final Stage 2 (Tekken 5 stage)
- 1,000,000 Gold for Tekken 5
- Stage Select feature for Devil Within

### Start the game as Devil Jin (permanent)

Beat Devil Within on Medium. Then on New Game or Stage Select: choose difficulty,
hold L2 + Select + R3, press X to start. You play as Devil Jin with NO health or
gauge drain, 1.5x damage — but you must fill the gauge to use Hellfire Blast /
Roundhouse Hellfire Blast, you do NOT get 2x Force, and you can't turn back into
normal Jin. (Discovered by Jayson619.)

### Evil Symbols → 40 expensive customization items

8 per stage, 40 total, only on 2nd+ playthroughs. Each exchanges for one expensive
Tekken 5 customization item for the 20 non-time-release characters. Locations
(stage-area, FAQ room #):

| Character | Item | Costume | Location |
|---|---|---|---|
| Jin | Wings | P1, Upper body | 1-1, Room #2 |
| Feng Wei | Claws | P2, Upper body | 1-2, Room #8 |
| Law | Black Mask | P2, Face | 1-2, Room #12 |
| Christie | Cleopatra Headdress | P1, Head | 1-2, Room #13 |
| King | Armor King Mask | P2, Head | 1-3, Room #14 |
| Asuka | Kneepads | P2, Lower body | 1-3, Room #16 |
| Marduk | Shirtless | P2, Upper body | 1-4, Room #19 |
| Lee | Electric Guitar | P1, Upper body | 1-4, Room #20 |
| Raven | Demon's Horns | P2, Head | 2-1, Room #5 |
| Paul | Skyscraper | P1, Head | 2-2, Room #9 |
| Hwoarang | Playboy Hairstyle | P2, Head | 2-2, Room #11 |
| Steve | Chaps | P2, Lower body | 2-2, Room #12 |
| Julia | Headdress | P1, Head | 2-3, Room #17 |
| Jack-5 | Missile Pod | P1, Lower body | 2-3, Room #19 |
| Lei | Chinese Wizard Hat | P1, Head | 2-4, Room #26 |
| Xiaoyu | Wings | P1, Upper body | 2-4, Room #27 |
| Steve | Champion Belt | P1, Lower body | 3-1, Room #4 |
| Feng Wei | Chinese Armor | P1, Upper body | 3-1, Room #12 |
| Christie | Carnival Headdress | P2, Head | 3-2, Room #16 |
| Kazuya | Devil Wings | P2, Upper body | 3-3, Room #23 |
| Law | Chest Plate | P1, Upper body | 3-4, Room #27 |
| Yoshimitsu | Propeller | P1, Head | 3-4, Room #31 |
| Nina | Giant Syringe | P2, Upper body | 3-3, Room #18 |
| Bryan | Shaggy Hair | P2, Head | 3-3, Room #18 |
| Raven | No Sunglasses | P1, Face | 4-2, Room #5 |
| Julia | Short Hair | P2, Head | 4-2, Room #10 |
| King | Cartoon Mask | P1, Head | 4-3, Room #14 |
| Lei | Hat | P2, Head | 4-3, Room #21 |
| Lee | Jetpack | P2, Upper body | 4-3, Room #23 |
| Hwoarang | Unkempt Hair | P1, Head | 4-2, Room #11 |
| Asuka | Feather Accessory | P1, Head | 4-3, Room #26 |
| Marduk | Armet | P1, Head | 4-4, Room #35 |
| Nina | Cat Mask | P1, Face | 5-1, Room #7 |
| Yoshimitsu | Bandit Hood | P2, Face | 5-1, Room #9 |
| Jack-5 | Exhaust Pipes | P2, Lower body | 5-2, Room #11 |
| Paul | Spiked Shoulder Pads | P2, Upper body | 5-2, Room #19 |
| Jin | Demon Mask | P2, Face | 5-2, Room #22 |
| Kazuya | Windswept Hair | P1, Head | 5-3, Room #25 |
| Xiaoyu | Ponytail | P2, Head | 5-3, Room #23 |
| Bryan | Ski Mask | P1, Head | 5-2, Room #33 |

### Other secrets

- StarBlade in Arcade History: see §4 (Stage 4-2 hidden room).
- Debug/cheat functions found in the code (matty debug menu): Restore 30% health
  (works), Set/Clear COLLECT flags (all Evil Symbols as found — saved with the
  save file), Gold Passport (emptied in release), auto-attack, impact STR hack.
  No hidden button combos exist in normal play (recomp checked every pad query).

## 8. Story structure

Story is told in text interludes (typewriter display over the Mishima crest image
`nut_hy_makuma`, 640×480) — opening, one after each boss, ending, credits. The
recomp decoded the full text from `cap_teg_msg_font_account` in base.pak (messages
63–270; no unused story text on the disc; only the US text ships on the US disc).

- **Prologue:** Just as Heihachi was attacked, someone raided a Mishima Zaibatsu
  lab. After the tournament, Jin searched for a way to rid himself of the Devil
  Gene, then heard his mother was alive. He headed for a foreign laboratory; the
  closer he got, the harder the Devil was to control. Ambushed by JACKs, he passed
  out — and the black wings came out.
- **Interlude 1 (after boss 1):** Jin sees the G Corporation logo. Was G Corp
  behind the raid? The enemies fought like the Tekken Army. He finds an
  underground passage, an eerie voice, and failed experiments in countless tanks.
  He senses something underground — something he knows very well.
- **Interlude 2 (after boss 2):** The Heihachi clone. Monitors switch on showing
  ruins. Documents tell him more.
- **Interludes 3–4 + Ending:** Jin confronts Ogre in the ruins, defeats him, then
  faces True Ogre / Monstrous Ogre. Afterward, surrounded by hundreds of JACKs as
  he leaves the crumbling ruins, he stretches his black wings wide and flies into
  the night sky. (Full text: FAQ section 14, or the recomp's `devTextEtc/story.txt`
  once generated from the disc.)

## 9. Engine / file facts (from the recomp — for the build lane)

- **Devil Within is a separate program on the disc:** TK5DATA3.BIN entry 4
  (`devil.elf`, build stamp `Feb 6 2005 16:12:50`, dev path
  `sim:/home/teg/work/data/_master/`). It boots directly via `kernel::BOOT_PACKED`
  with no Tekken 5 menus. Main game = TK5DATA3 entries 5+6; Arcade History =
  entries 0–3; loader = TK5DATA4.BIN.
- **Devil Within's data archive is TK5DATA2.BIN** (LBA 2059640, 244,426,640 bytes,
  last file on the disc): UNENCRYPTED and UNCOMPRESSED. Built-in directory: 326
  entries × 16 bytes at 0x362900 {name checksum, name offset in 0x363D60, offset,
  size}. Folders: area 196, list 62, common 40, stream 13, test 11, script 3.
  Extract with the recomp's `tools/dw_extract.py <iso> <extracted>` (needs the ISO).
- **Package format BDPK:** 0x80-byte header (+4 count), then 0x80-byte entries
  {`BD`, type u16, u32, size, ?, offset, name[0x6C]} — names without `.dat`.
  1,022 package entries inventoried.
- **Textures are TIM2** with a `GIDX` marker. Texture-index counter allows 256
  textures. Models are NUDP (see Tekken5_Tools ModelMagic: nudp2obj.py).
- **Music** (`stream/`): BGM_etc01/02, gameover, interlude, labo01, menu, monu,
  ogre02, rate, robo, site01, staffroll (+ stream.list).
- **Six languages in code** (ENGLISH, DEUTSCH, FRANCAIS, ESPANOL, ITALIANO,
  BRITISH) and boot packages boot_jp/us/du/fr/es/it/uk/ko; the US disc carries
  only `boot_us`.
- **Cut content (verified against the disc):** no boss4 (arena boss instead);
  ogre2/ogre3/ogre5 model files are leftovers (code loads only ogre3.shd +
  ogre5.shd); cut Ogre attacks (`gym_Jb2_horn00`, `Jb2_tail01`, `Mb2_kamae`,
  `Pb2_snep2`, `Pb2_wpat`, `Yb2_FIRE2` — horn, tail, fire); missing boss5 lv2 AI;
  missing script `bhb_mo_multi_start` (multiplayer start?) + 2P voice setting
  (`2PVoice固定`) hinting at a cut 2-player mode — the co-op mod rebuilds this
  from scratch; test maps bgtest (incl. a FOREST area that doesn't exist in the
  game), effect, kondoh, matty, mine, szk — no files on disc; Makino's test room
  (`area/makino/`, 8 files) is complete and playable via the debug MAP VIEWER;
  test characters testchr1–3 have move lists but no models; life-L item and all
  "luminous" item variants exist as models but are never placed; key/seal doors,
  fences, stakes, pendulums in test lists only.
- **Debug menus present in release** (code present, text output stripped): dev
  menu (SELECT held + START) with MAKINO MENU, MODEL VIEW, STREAM TEST, GAME LOAD
  START, TITLE(Debug/Release), BASE_PAK RELOAD, MPL RELOAD, GAME MODE; debug
  title menu (NEW GAME, NEW GAME(DEVIL), CONTINUE, LOAD GAME, STAGE SELECT,
  SELECT DEVIL, EXTRA-DEBUG); tools (MAP VIEWER, SOUND TEST, SOUND 3D TEST,
  TEXTURE VIEWER, OPTION TEST, CHAR PROFILE LIST, PAD VIBRATION TEST,
  RANK SETTING). Some entries are emptied (`jr ra; nop`): SHUJI TEST, KONDOH
  TEST, CHARA VIEW, PAD VIBRATION TEST, RANK SETTING.
- **Co-op mod (devilwithin-coop):** local 2-player co-op built on the recomp —
  player 2 joins with START on pad 2 as a second Jin; friendly fire toggle; split
  screen (alternating cameras, 30 fps per view); the engine natively supports up
  to 4 views (count at [0x2ACD38]) — a possible path to real split-screen.
- **Asset tools (smb123w64gb/Tekken5_Tools):** NUDP model format (ModelMagic:
  nudp2obj.py, model_nudp.py, fileRW.py, vifMaker.py; NUDP.hexpat for ImHex),
  TK5AssetRipPS2.py / TK5AssetInjectPS2.py (rip/inject assets from the PS2 ISO),
  FileTableGetPS2.py (file table), decNLZ1.py (NLZ decompression), tk5psp_*
  (PSP crypt/decrypt). These are the tools for pulling Devil Within MODELS and
  textures once a Tekken 5 ISO is in hand.

## 10. What the build lane still needs (gaps)

1. **No Tekken 5 ISO in hand.** Everything above is docs + code + tools. Running
   the recomp pipeline (extract → Ghidra → sheets → Rust) or ripping models
   needs the user's own Tekken 5 (USA, SLUS-21059) ISO. The ISO is NOT on Steam;
   sourcing is the parent's call.
2. **TK5DATA0.BIN assets unopened.** The recomp covers CODE (TK5DATA3) and Devil
   Within data (TK5DATA2). TK5DATA0 (the ~2 GB main asset archive) is not
   documented by the recomp; Tekken5_Tools reads TK5DATA1/TK5DATA3. Devil Within
   models live in TK5DATA2 (via NUDP in the BDPK packages) — reachable once the
   ISO exists.
3. **Room-by-room walkthroughs** live only in the live FAQ (sections 08–12) —
   not copied here (copyrighted FAQ text; link kept instead). The recomp's
   warp-list + room files give the structure; the FAQ gives the play order.
4. **Move animations** (`gym_*` motion files in the BDPK packages) are named in
   the lists but no public tool converts them to a modern format yet — the
   NUDP work covers models; motion conversion is build-lane work.
