# S1 — Neckbreaker + Ultra Violence Pro Wrestling: DEEP STUDY

**Lane:** study-s1 · **Program:** Bannon verify-and-complete
**Author:** S1 deep-study lane · **Date:** 2026-11-19
**Status:** Research + wire-up spec only. No code written, no PR opened.
**Mandate (Mars, 2026-11-19 ~18:06):** "you really got to go study those even more deeply
not just those systems that you already name but other things from them and other physics
and other types of things."

---

## 0. How to read this document

### 0.1 Evidence labels

Every finding carries one label. Do not upgrade a label without new evidence.

- **OBSERVED** — seen with my own eyes in footage or a screenshot I downloaded and viewed.
- **STATED** — the developer said it (interview, tweet/post, article quoting the dev), with
  source + date + quote.
- **INFERRED** — my read of the evidence. Marked as such; the wire-up lane should treat
  these as hypotheses to confirm, not facts.

### 0.2 What this lane did that the baseline did not

The sibling lane (`~/workspace/uvpw-reverse-engineering/`) already did deep research.
This lane built ON it — it did not redo it. New primary work this lane:

| # | Work | Result |
|---|------|--------|
| 1 | Re-mined all 13 sibling-lane transcripts + both tweet JSONs (284 tweets) with fresh eyes | 27 UVPW items below the baseline's pass (§4) |
| 2 | Masson's Bluesky via public API (`stevemasson.bsky.social`, DID `did:plc:xcebhhprk7zh5xifxzw45vb7`) | Engine confirmed Unity; 2 videos downloaded + frame-analyzed |
| 3 | Neckbreaker Steam trailer via Steam HLS CDN (app 3083730, 44.9 s) + all 9 Steam screenshots | Full frame analysis (§3) — previously unviewed by any lane |
| 4 | The Movement "EXCLUSIVE Developer Interview" (Jan 2022, `dAWE04_w4iY`) — never transcribed by any lane | Captions fetched, read in full (U25) |
| 5 | CRITICAL! Ep 52 (Jul 21, 2024, Neckbreaker discussion) | Audio recovered via direct CloudFront URL; transcribed with faster-whisper tiny (§3.12) |
| 6 | DailyDDT (Sep 24, 2021) + Fightful (Sep 20, 2020) re-read | Per-side rope config + layered floor stripping (U26), light-tube ropes (U27) |
| 7 | Status checks | `ultraviolence.info` = 404 (dead); `SteveMasson.co.uk` redirects to google.com (dead); Masson's Linktree enumerated |
| 8 | Bannon grounding | W5 report re-checked for class names; Bannon checkout at `~/workspace/bannon-glb-copy/Bannon/` (head `13350fe`) confirmed as the web/TS side — the UE project with the W5 classes is NOT in that checkout |

### 0.3 Baseline read (file dates recorded)

- `~/workspace/uvpw-reverse-engineering/UVPW_RESEARCH.md` (89 KB, Nov 19 22:17)
- `~/workspace/uvpw-reverse-engineering/UVPW_DESIGN.md` (61 KB, Nov 19 22:21)
- `~/workspace/uvpw-reverse-engineering/NECKBREAKER_RESEARCH.md` (31 KB, Nov 19 20:57)
- `~/workspace/uvpw-reverse-engineering/FILE_HUNT_LOG.md` (Nov 19 20:59)
- `~/workspace/bannon-verify-and-complete/lanes/w5-northstars/W5_NORTHSTARS.md` (Nov 19 20:46)
- `~/workspace/research_notes/neckbreaker-ultraviolence-deep-dive-20261119-1609/report.md` (262 lines)

### 0.4 Do NOT re-propose (already in Bannon)

Per the task + W5 report, these are wired and are NOT in the findings below except as
connection points: Shot Caller **live** form, Flow chain scoring, turnbuckle API
(`climbTurnbuckle`, corner 0..3), ragdoll blend, crowd coupling, P5–P9 (light-tube shatter,
CAW builder, dive tiers, rope tangle, pin fatigue, submission struggle states). Also not
re-proposed: the 16 items in UVPW_DESIGN.md §25 already identified for Bannon (Shot Caller
source spec, Ghoul system pointer, stat effects/context tags, reversal meter, Tom and Jerry /
Gorlando contraptions, impalement, Create-A-Deathmatch presets, Tournament + Tapes modes,
down states, helping-hand aim assist, stalling grapples + catch counters, portals,
surface-aware damage + persistent debris, FBX/GLTF import, doc corrections). Where this
report covers the same territory (Ghoul, impalement, pre-match Shot Caller), it adds NEW
primary-source detail the baseline did not have — the must-covers are specified here in full
because Mars ordered them specified, with the new verbatim evidence.

### 0.5 Bannon connection points (grounding for the wire-up specs)

From the W5 report (class names as written there) + the repo verification of 2026-11-19
~18:21 (another lane): the UE project lives at `Bannon/unreal/` in the mhvnsnt/Bannon
repo, with `Source/BannonCore/`, `Source/BannonEngine/`, `Source/BannonRules/` — the W5
classes below live in those modules. (The local checkout at
`~/workspace/bannon-glb-copy/Bannon/` is an older snapshot without `unreal/`; the wire-up
lane should use a fresh checkout.)

- **Resolver hub:** `UBannonCombatResolver` (BannonCore, on the match manager)
- **Shot Caller:** `UBannonShotCaller` + GAS ability `UBannonShotCallerAbility`
  (AbilityTag `Bannon.ShotCaller.SpotCompleted`; holds loose tag `Bannon.SpotBonus` for 10 s;
  x1.10 damage window)
- **Flow:** `UBannonFlowScorer` per fighter
- **Crowd:** `UBannonCrowd` + `UBannonCrowdCoupling`; `crowdFavor` is the shared live
  currency; `ReportMove` is the reporting call
- **Stamina:** fighter Tick calls `RegenStamina`; damage reads `GetOutgoingDamageMult`
- **Turnbuckle/corner:** `UBannonTurnbuckleDeformationPhysics` (arena),
  `UBannonCornerTrappedStateMachine` (per fighter), `climbTurnbuckle` in
  `UBannonALSMovementComponent`
- **Weapons:** `UBannonCreateAWeaponLibrary` (BannonEngine)
- **Moves data:** `assets/moves/clips/*.json` (973 banked clips); mocap pipeline
  `docs/MOCAP_PIPELINE.md` + `tools/mocap/ingest.cjs` (drop .fbx/.bvh/.glb in
  `assets/mocap/`); 58-bone skeleton
- **Physics:** BANNON_LIFTPHYS lift/struggle/exertion physics — Mars's rule (2026-11-19
  ~18:02): it must apply to EVERY move, not just lifts/suplexes

### 0.6 Mars's rules that shape these specs

- **Shot Caller in BOTH forms** — pre-match planned spots AND live impromptu calls (§1).
- **Ghoul system — he likes it** (§2).
- **No big flashing score / obstructive HUD** — nothing that breaks immersion, physics, or
  the simulation. Every meter/bar in these specs must be presented diegetically or subtly
  (crowd noise, commentary, body language, a small unobtrusive indicator) — never a giant
  arcade scoreboard.
- **Move variations + naming** (2026-11-19 ~18:15, ~18:23): every new animation and every
  tweak/edit is saved as a NEW MOVE with a NEW NAME (like Chokeslam 1–13). Pulled moves
  KEEP their original names; when the same name exists in multiple games, disambiguate
  with the source game in PARENTHESES — "Chokeslam 1 (No Mercy)", "Chokeslam 1 (VPW2)".
  No two moves may share a display name. New moves from this spec follow that.
- **Side-by-side review** (2026-11-19 ~18:13): every move animation gets a Bannon-vs-source
  side-by-side shown to Mars for confirmation.

### 0.7 Honest scoping

Neither game ever released a playable build. Neckbreaker is TBA on Steam with no depots;
UVPW was cancelled (May 8, 2026) with no build. Everything here comes from public video,
posts, interviews, and articles. There is no hands-on verification possible, and some
systems below were described by the devs but never seen running. The labels in §0.1 are
the whole point — read them before building.

---

## 1. MUST-COVER A — UVPW's PRE-MATCH spot calling (Shot Caller, form 1 of 2)

**Status in Bannon:** Bannon has ONLY the live form (call a spot impromptu during the
match). Mars ruled 2026-11-19 ~18:06: Bannon gets BOTH forms. This section is the full
spec for the missing pre-match form, from three primary sources.

### 1.1 How it works in UVPW (STATED, three sources)

**Source 1 — Dre41 interview, Apr 10, 2021 (~25:00–26:00).** Gackdaw, verbatim (from
sibling-lane transcript `dre41_2_transcript.txt`):

> "before a match the two players jointly 'call out like three spots' — 'three's just a
> magic number'... 'you'll be able to assign three spots the two of you will be able to
> decide here's the three we're gonna use... everybody gets a bonus if they actually pull
> them off almost like a promoter bonus'... 'during that match according to some rules I
> haven't made up yet... you'll be able to load those in and place them where either you
> pre-defined where it's going to be or maybe you place [them] in game but that might
> slide... it might just be a predefined spot and then... the signal is then fired that
> when you've actually smashed that whatever you need to do that's when you get the spot
> caller bonus'... 'there'll only be three of those accessible throughout the match shared
> between both players... you'll have like a bar at the top it's just got these three slots
> and as they go through you know you might miss one and then it's just gone.'"

**Source 2 — @UVWPRO "favourite design bits" thread, Jun 23, 2026 (verbatim from
`all_uvwpro_tweets.json`).** Item 3:

> "spot caller / For each match before load out youd have an opportunity to 'call out'
> (from a menu) various premade spots. If you had a scaffold in your match you might want
> to call out 4 stacked tables with stuff on top."
>
> "During a match, both you and your opp would need to build towards match points to allow
> these spots to be used. Once you reach the threshold, you'd be able to dynamically load
> in and place these spots around the world."
>
> "The concept was that you'd be able to replicate the idea of calling spots before a
> match and hit them as a joint effort, and also eliminate some of the frustrations from 3d
> wrestling games where building these, particularly with an AI, is cumbersome."
>
> "Originally I'd hoped to also have a level editor akin to THPS and you build them there,
> and can then load them in."

Item 4 of the same thread:

> "match/combo points / I think ppl have seen the combo stuff by now. It was a shared
> bucket for both fighters to build up match points and unlock the spots you called
> earlier."

**Source 3 — design rationale, Dre41 Apr 2021.** Stacking a three-table pyramid mid-match
with an AI running around is too fiddly; Gackdaw is "not naive enough to believe that I
can do the physics any better" — fiddly setups are made offline and "called to the back...
bring this in", with no animations of people carrying gear in.

### 1.2 The mechanic, distilled

1. **Pre-match call-out (before loadout):** both players jointly pick **3 premade spots**
   from a menu. The spots are pre-built set-pieces (e.g. "4 stacked tables with stuff on
   top", scaffold setups). Three is a hard number — "three's just a magic number."
2. **Shared match-points bucket:** during the match, BOTH fighters contribute to ONE
   shared pool of match/combo points (the same pool that feeds the combo scoring — see
   §4.9). This is cooperative, not competitive: you build the bucket together.
3. **Threshold unlock:** when the shared bucket reaches the threshold, the called spots
   become usable.
4. **Dynamic load-in + placement:** the spot is spawned into the world at that point —
   either at a pre-defined location (chosen at call-out time) or placed in-game by the
   player (Gackdaw was undecided in 2021: "maybe you place [them] in game but that might
   slide"). The 2026 thread says "dynamically load in and place these spots around the
   world" — placement is part of the design.
5. **Shared bar, three slots:** a bar (top of screen in UVPW's design) shows the three
   called spots. Each spot can be hit once. **If you miss one, it's gone** — the slot
   empties and the spot is lost for that match.
6. **Bonus:** hitting a called spot pays a bonus to EVERYBODY ("almost like a promoter
   bonus") — both players benefit, because the spot was a joint call.
7. **THPS editor origin:** the spots were originally meant to be built in a Tony Hawk's
   Pro Skater-style level editor and loaded in. The menu of premade spots is the fallback
   for that editor.

### 1.3 Wire-up spec for Bannon

**New component: `UBannonPreMatchSpotCaller`** (BannonCore, on the match manager,
alongside `UBannonShotCaller`).

| Piece | What to build | Connects to |
|---|---|---|
| Pre-match call-out screen | After roster pick, before loadout: a menu of premade spot set-pieces. Both players (or player + AI agree) pick 3. Store as `CalledSpots[3]` on the match manager. Spots are data: a set-piece prefab + a default placement + a trigger condition (what counts as "hit"). | Match flow / loadout screen; set-piece prefabs (reuse table/scaffold/weapon prefabs) |
| Shared match-points pool | One `MatchPoints` float on the match manager, fed by BOTH fighters' scoring events (Flow chain completions, big bumps, weapon spots). Threshold per spot (tunable; start with one global threshold for all three). | `UBannonFlowScorer` (both fighters), `ReportMove`, crowd events |
| Unlock + load-in | On threshold reached: the next un-hit called spot becomes "armed." Spawn its set-piece prefab at its placement (pre-defined location from call-out; v1 = pre-defined only, placement-in-game is v2 per Gackdaw's own indecision). Spawn must be clean — no pop-in in the camera's view; spawn during a camera cut or off-screen (same trick as §2.5). | Arena spawn system, camera director |
| Three-slot tracker | Match state holds 3 slots: `Pending → Armed → Hit | Missed`. A slot flips to Missed if its set-piece is destroyed/used without the trigger condition firing (e.g. the tables break from a normal bump, not the called spot). Missed = gone for the match. | Match manager, damage/break events on set-piece actors |
| Promoter bonus | On a called spot's trigger firing: pay the bonus to BOTH fighters — `crowdFavor` bump for both, Flow chain bonus for both, and the existing `Bannon.SpotBonus` 10 s window (reuse the live form's GAS path: fire `Bannon.ShotCaller.SpotCompleted` with a `PreMatch` flag so the ability can distinguish the source). | `UBannonCrowd`, `UBannonFlowScorer`, `UBannonShotCallerAbility` |
| Presentation | NO big flashing scoreboard (Mars's rule). The three slots show as three small unobtrusive pips (or as a pre-match "card" the commentary/announcer references). The crowd reaction + commentary line carries the moment. | UI (minimal), commentary (§4.1), crowd audio |

**What it reuses vs what is new:** reuses the live Shot Caller's bonus path (GAS ability +
`Bannon.SpotBonus`) and the Flow scorer's event feed. New: the pre-match menu, the shared
pool, the set-piece spawn/placement system, and the three-slot state machine.

**Tuning notes (INFERRED — Gackdaw never gave numbers):** threshold should be reachable
roughly once per 3–5 minutes of active match so all three spots are in play in a normal
match; if the bucket fills too fast the spots feel free, too slow and they never fire.
Start with threshold = ~3 Flow-chain completions or equivalent, then tune by playtest.

---

## 2. MUST-COVER B — The GHOUL SYSTEM (UVPW)

**Status in Bannon:** not present. Mars likes it ("sounds pretty cool", 2026-11-19 ~18:06).
Specified here in full from two primary sources.

### 2.1 What it is (STATED)

**Source 1 — @UVWPRO thread, Jun 23, 2026 (verbatim from `all_uvwpro_tweets.json`):**

> "1/ghoul meter / As well as normal finisher slots you had a 'ghoul meter' which increased
> depending on the more deathmatch centric spots you pulled off, how much weapon stuff you
> did etc. Once full you could do a signature ghoul spot - weed whacker, kenzans, needles
> etc"
>
> "The camera would pull in close for these for some body horror work."
>
> "2/ ghoul feed / In a lock up (hold Circle ofc) you cna change between lockup, rear hold
> and head lock. The latter was exclusively a feed mechanic where you could move your opp
> around the env and various ghoulish spots would be opened up."
>
> "Barbed wire ropes? You'd then be able to feed them in to the ropes to wash their heads
> along the wire etc. This was a good way to build up the meter."

**Source 2 — Dre41 interview, Apr 10, 2021 (~11:00–16:00).** Full detail from the
sibling-lane transcript:

- **Two finisher buckets, three slots each** — normal finishers AND ghoul finishers,
  hard-coded but expandable. Three slots per bucket.
- **Meter fill:** the ghoul meter fills "in accordance to how many sort of weapon related
  things that you've done in that match" — weapon spots, deathmatch spots.
- **Wrestler-specific calling cards:** ghoul finishers are chosen by the wrestlers
  themselves — each wrestler's signature horror spot. Example: G-Raver, tattoo needles
  driven into the opponent's head.
- **NOT match-enders:** the victim is left "in a pretty bad condition and probably put on
  the back foot" but the match does NOT auto-close. Ghoul finishers are damage + status,
  not a win condition.
- **Pose-reading gate:** the finisher system "reads off the poses of that victim" to
  decide whether a finisher can be pulled off given the meter — the victim's current pose
  (down? seated? strung up?) determines which ghoul finishers are available.
- **Cinematic cameras with a technical purpose:** cameras pull in tight for ghoul spots,
  focus "mostly the player receiving it," AND serve a technical purpose — off-screen prop
  spawning and swapping in proper gameplay objects while the camera isn't looking ("your
  hand might be off screen and [something] spawns again... when they wrap up I can then
  swap it to the proper gameplay objects").
- **Button-mash sections considered, not implemented:** looping a section while hammering
  buttons (e.g. hammering needles in). Design idea only.
- **Lingering status effect:** ghoul finishers apply a status effect — the victim "will
  be in a pretty bad condition" afterwards (a damage-over-time / weakened state).
- **Third finisher set considered — "historic finishers":** e.g. Mondo's weed-whacker spot
  from Tournament of Death. Organic recreation preferred over 2K-style scripted objectives
  ("you just happened to be in this venue where that happened... the option [is there]").
- **Manipulate button:** a contextual button to move opponents / switch stances — e.g. an
  opponent strung up on ropes can be run around and thrown down on the ropes as finisher
  setup.

### 2.2 The mechanic, distilled

1. **Ghoul meter** — a second finisher meter alongside the normal finisher meter. Fills
   from deathmatch-centric play: weapon use, weapon spots, environmental horror spots.
2. **Ghoul feed** — a dedicated grapple mode: in a lockup (hold Circle), cycle between
   lockup / rear hold / headlock. The HEADLOCK is exclusively a feed mechanic: you walk
   the opponent around the environment, and context-sensitive ghoul spots open up based
   on what's nearby (barbed-wire ropes → wash their head along the wire; light tubes →
   grind them through; etc.). Feeding is a primary meter builder.
3. **Ghoul finishers** — 3 slots, wrestler-specific signature horror spots (weed whacker,
   kenzans, needles, etc.). Available when the meter is full AND the victim's pose allows
   it. Cinematic close camera ("body horror work"). Applies a lingering status effect.
   Does not end the match.
4. **Historic finishers (idea)** — a third bucket of recreations of famous real deathmatch
   spots, unlocked organically by being in the right venue with the right setup.

### 2.3 Wire-up spec for Bannon

**New components: `UBannonGhoulMeter` (per fighter) + `UBannonGhoulFeed`
(grapple-mode extension) + ghoul finisher entries in the move library.**

| Piece | What to build | Connects to |
|---|---|---|
| Ghoul meter | Per-fighter float 0–100. Gain events: weapon hit (+X), weapon spot / environmental deathmatch spot (+larger X), ghoul feed tick (+small X per second while feeding). Decay: none within a match (UVPW never mentioned decay — INFERRED: no decay, it's a match-long build). Full = ghoul finishers unlocked. | `UBannonFlowScorer` event feed, weapon hit events, `UBannonGhoulFeed` |
| Ghoul feed (headlock walk) | Extend the grapple state machine: in a lockup, a hold input cycles lockup → rear hold → headlock. Headlock = "feed mode": attacker can walk while holding the opponent; the resolver checks nearby environment features (rope type, nearby weapons, scaffold, turnbuckle) and offers context ghoul spots as available actions. Each feed action pays meter + small damage. | `UBannonCombatResolver` (new context tags: `Bannon.Ghoul.Feed`, `Bannon.Env.BarbedWireRopes`, etc.), grapple state machine, arena feature query |
| Ghoul finishers (3 slots) | Per-wrestler data: 3 ghoul finisher entries (move-library entries with `Ghoul: true`, a required victim pose tag, a meter cost of 100 = full meter). On activation: pose check via the existing pose/context system → cinematic camera pull-in → finisher animation → lingering status effect on the victim (damage-over-time + weakened tag, duration ~10–30 s tunable) → meter resets to 0. | Move library (`assets/moves/clips/*.json`, new entries per Mars's variation rule — each ghoul finisher is its own named move), camera director, status-effect system, `UBannonCombatResolver` pose tags |
| Cinematic camera + prop swap | When a ghoul finisher fires: camera cuts to a tight shot on the VICTIM (not the attacker). During the close-up, the game may spawn/swap props off-screen (the weapon appearing in the attacker's hand, the needles appearing) and swap them to real gameplay objects when the camera pulls back. This is a general-purpose trick — implement it as a camera-director service any finisher can use, not ghoul-only. | Camera director, prop spawn system |
| Historic finishers (v2) | Data-only v2: a third finisher bucket keyed to venue + setup (e.g. "weed whacker spot available in Tournament of Death venue when a weed whacker prop is present"). No scripted objectives — availability is purely contextual. | Venue data, move library |
| Presentation | NO big flashing meter (Mars's rule). The ghoul meter reads through the wrestler: blood, breathing, crowd chanting, commentary line ("he's got that look..."). A small meter is acceptable only if unobtrusive. The feed mode needs a subtle prompt (the available feed spot shown as a world-space hint, not a HUD popup). | UI (minimal), commentary, crowd |

**Balance note (INFERRED):** ghoul finishers must be strong but not match-ending — the
lingering status is the real payoff (the victim is weakened for the rest of the match,
which sets up the actual finish). If ghoul finishers also did finisher-level burst damage
they would dominate; tune burst moderate, status strong.

---

## 3. NECKBREAKER — new findings (frame analysis + Bluesky + Steam)

### 3.1 Engine CONFIRMED: Unity + UMA [STATED + OBSERVED]

**Source:** Masson's Bluesky post, Dec 8, 2024 (via public API,
`at://did:plc:xcebhhprk7zh5xifxzw45vb7/app.bsky.feed.post/3lcqylkkvqc2t`):
"Hey I'm Steve and I'm making a physics-y pro wrestling game. #ScreenshotSaturday
#indiedev **#madewithunity**" — 24 likes, 6 reposts, 4 replies. This CONFIRMS Unity; the
sibling lane had it as an unconfirmed low–medium confidence inference.

**Debug overlay (OBSERVED, Dec 2024 clip):** the top-left debug text reads
`UMA_Wrestler(Clone) Root - <StateName> | <animator param>`. UMA = Unity Multipurpose
Avatar — a parametric character-creation framework. So Neckbreaker's wrestlers are UMA
avatars: the CAW system is UMA's parametric morphing, not bespoke meshes.

**Wire-up relevance for Bannon:** none directly (Bannon is UE5) — but the DESIGN lesson
transfers: a parametric avatar system (morph targets + slot-based attire) is how a solo
dev ships a CAW with realistic bodies. Bannon's CAW builder (P6, wired) should be checked
against the UMA approach: parametric body morphs + attachable attire pieces, not
per-wrestler sculpts. **Spec:** no new build — a design-check note for the CAW lane.

### 3.2 State machine REVEALED via debug overlay [OBSERVED]

**Source:** Dec 8, 2024 Bluesky clip (3.98 s, 118 frames, `masson_bsky_20241208.mp4`),
top-left debug text, read frame by frame (frames at 3 fps, `frames_dec/f001–f012`).

Full 4-second trace:

| Time | Attacker | Victim | What's happening |
|---|---|---|---|
| 0–1.67 s | `GrappleAttackState \| grapplingAttack` | `GrappleReactState \| grapplingReact` | Lift/carry phase (fireman's carry) |
| ~2.0 s | `FallingState \| falling` | `FallingState \| falling` | Both airborne |
| ~2.33 s | `GroundedSellState \| groundedUp` | `GroundedSellState \| groundedUp` | Both on ground, face-up selling |
| ~2.67–3.33 s | `GroundedSellState \| groundedUp` | `GroundedSellState \| groundedDown` | One face-up, one face-down |
| ~3.67 s | `GroundedSellState \| groundedUp` | `GroundedSellState \| groundedUp` | Victim rolled face-down → face-up while selling |

States found: `GrappleAttackState`, `GrappleReactState` (attacker/reactor split),
`FallingState`, `GroundedSellState` with sub-states `groundedUp` / `groundedDown`.

**Three design facts:**

1. **Attacker/reactor split is first-class.** The grapple is two states, not one — the
   attacker runs the attack state, the victim runs the react state. They can desync
   (see the "ghost problem", §4.18).
2. **"Sell" is a first-class state.** The down state is literally called
   `GroundedSellState` — selling is a state with its own logic, not an animation tag.
3. **Face-up/face-down transitions happen INSIDE the sell state.** The victim rolled from
   `groundedDown` to `groundedUp` while selling (f009–f012) — orientation is a sub-state,
   not a new state. No get-up was shown within the 4 s clip (both still selling at end).

**Wire-up spec for Bannon:** Bannon's down-state handling should be audited against this
shape. **Spec:** in the fighter state machine, ensure (a) grapple attack and grapple
react are separate states that can desync cleanly (with a defined break behavior, not a
freeze); (b) the down state is a `Sell` state with `FaceUp`/`FaceDown` sub-states and
transitions between them driven by physics (rolling) and by input (the player can roll);
(c) sell duration scales with damage/stamina (Neckbreaker shows a long sell after a big
spot — both men still down at 4 s). Connects to: fighter state machine, stamina
(`RegenStamina` runs during sell), `UBannonCombatResolver` (grapple resolution must
address both states).

### 3.3 Impalement CONFIRMED VISUALLY [OBSERVED]

**Source:** Mar 22, 2025 "Spike" clip (`masson_bsky_20250322_spike.mp4`, 9.96 s, 297
frames), frames at 3 fps (`frames_spike/f001–f030`). This upgrades the sibling lane's
medium-high confidence AI-summary finding to OBSERVED.

- f001 (~0 s): Spike lying on the mat — a long dark wooden plank with a dense cluster of
  many thin nails/spikes sticking up (bed-of-nails appearance). Green-trunks wrestler
  holds red-trunks wrestler in a vertical suplex setup.
- f004 (~1.0 s): vertical suplex at full extension — victim fully inverted, legs straight
  up, arms loose/dangling (ragdoll looseness during the hold).
- f006 (~1.67 s): red-trunks victim sits up with the spiked board clearly STUCK TO HIS
  BACK, sticking up behind him — impalement persists through posture change.
- f028 (~9.0 s): green-trunks wrestler airborne, horizontal, with the board protruding
  from his lower back, sticking out behind him as he flies — the impaled object travels
  WITH the body through the air.
- f030 (~9.67 s): both down; board lying across/near the red wrestler's back on the mat —
  ambiguous whether still attached or came loose on impact (flagged ambiguous).
- f021 (~6.67 s): red wrestler on his back near the ropes with the board under/behind his
  upper back; green wrestler face-down with legs kicked up (ragdoll settle).

**Mechanics observed:** the impaled object attaches to the body at the impact point,
persists through posture changes (sit-up), and travels with the body through the air
(attached during a launch). It is a physics attachment, not a visual decal.

**Wire-up spec for Bannon:** the sibling lane already identified impalement for Bannon
(UVPW_DESIGN.md §25) — this finding CONFIRMS the mechanic is real and shippable in a
physics game, and adds the attachment rules. **Spec:** an `ImpaledObject` attachment:
on a weapon/body impact above a force threshold with a spiked/sharp weapon, attach the
weapon actor to the hit bone with a fixed joint; it persists through state changes
(sell, get-up, grapple) and through launches; it detaches on a second hard impact or by
a self-clean animation (cf. UVPW's needle self-clean, §4.21). Damage: continuous small
damage + movement penalty while attached (INFERRED — Neckbreaker shows no damage numbers).
Connects to: physics attachment system, weapon system, status effects, `UBannonGhoulMeter`
(impalement is a deathmatch spot — it should feed the ghoul meter, §2).

### 3.4 Ragdoll flight + asymmetric settle [OBSERVED]

**Sources:** both Bluesky clips + Steam trailer + screenshots.

- Bodies go FULLY LOOSE in flight — limbs dangle, no tucked pose (Spike f004, f015:
  red wrestler airborne, horizontal, high above the mat, limbs loose, shadow visible on
  the mat below; trailer frames throughout).
- Landings produce asymmetric sprawls; bodies settle into varied poses (legs up, twisted)
  — ragdoll settle, not canned down poses (Spike f021; Dec clip frames 7–9).
- Dec 2024 clip: fireman's carry lift → attacker carries victim a few steps → both go
  over; victim lands on/through the folding chair, chair collapses/folds under him.
- ss06 (Steam screenshot): BOTH wrestlers airborne, horizontal, flying toward each other
  — a mid-air collision: one diving forward (superman-punch pose), the other flying
  backward, body arched, legs kicked up. Bodies as projectiles with momentum, meeting in
  the air.

**Wire-up spec for Bannon:** Bannon HAS ragdoll blend (Northstar) — this is a
quality-bar note, not a new system. **Spec:** audit the ragdoll blend against these
reference frames: (a) in-flight looseness must be total (no residual pose holding);
(b) landing settle must be physics-driven with varied outcomes (no two identical down
poses); (c) mid-air body-vs-body collision must transfer momentum (both bodies react).
Use the Spike clip f015 and ss06 as the side-by-side reference (Mars's side-by-side rule,
§0.6). Connects to: ragdoll blend, physics laws, `FallingState` equivalent.

### 3.5 Rope drape / tangle — two bodies hung up at once [OBSERVED]

**Source:** Steam screenshot ss02 (Jul 2024, full-res viewed). The green wrestler is bent
backward over the MIDDLE rope, back arched across it, legs planted on the mat, head hanging
down toward the mat on the far side — a bridge drape. Simultaneously, the red-trunks
wrestler is upside down in the corner, legs up in the air, tangled between the top and
middle ropes near the turnbuckle, one hand gripping a rope. Two bodies hung up in the
ropes at once, in different poses.

**Mechanics observed:** the rope holds the body's weight at the contact point; the body
folds over it under gravity (bridge drape) or hangs inverted from it (corner tangle).
This is the Steam page's "tangled up in the ring ropes" feature, visualized.

**Wire-up spec for Bannon:** Bannon HAS rope tangle (P8) — this is a quality-bar +
extension note. **Spec:** (a) verify the rope-tangle system supports MULTIPLE simultaneous
tangles with different poses (bridge-drape vs inverted-hang); (b) the drape pose must be
physics-driven (body weight folding over the rope line), not a canned animation — the
rope is a physics constraint the body rests on; (c) a tangled wrestler's escape should be
a struggle (mash / stamina drain), consistent with BANNON_LIFTPHYS applying to every
move. Connects to: rope physics, `UBannonCornerTrappedStateMachine`, stamina.

### 3.6 Ladder as a leaning prop + body-on-ladder [OBSERVED]

**Sources:** Steam screenshot ss03 + Steam trailer (~16–17 s). A ladder propped
diagonally (leaning against the ropes/turnbuckle), with the green wrestler LYING ON it,
body draped along the ladder's length. The trailer shows the sequence: attacker lifts the
victim near the ladder → victim ends up lying on the ladder.

**Wire-up spec for Bannon:** **Spec:** ladders as physics props with a "lean" placement
state: a ladder can be placed leaning (against ropes, turnbuckle, or another surface) and
becomes a surface bodies can lie on / be slammed onto. A body on a leaning ladder is a
supported ragdoll (the ladder holds the weight; the body conforms to the angle). Damage
from a slam onto a leaning ladder > damage from a mat slam (surface-aware damage — already
identified in UVPW_DESIGN.md §25; this adds the ladder-lean case). Connects to: prop
physics, surface-aware damage, `UBannonCombatResolver` (context tag for "opponent on
ladder" enabling ladder-specific moves).

### 3.7 Leaning/angled tables + body wedged between two tables [OBSERVED]

**Source:** Steam trailer frame f074 (~37 s, full-res viewed). TWO wooden tables set up
leaning at an angle (a V / lean-to), and the green wrestler has been slammed down BETWEEN
them — body wedged between the two angled table surfaces, legs up in the air, back on the
table surface. The attacker stands over him.

**Wire-up spec for Bannon:** **Spec:** tables support a "leaning" placement (propped at
an angle, not just flat). A body slammed into a leaning-table arrangement can become
WEDGED — a new down sub-state: the body is constrained by two surfaces, escape requires
a struggle (stamina + mash), and the wedged body takes extra damage from follow-up strikes
(can't roll away). This is distinct from a flat table break (the tables do NOT break here
— they hold). Connects to: prop physics, down-state machine (`GroundedSellState`
equivalent + `Wedged` sub-state), surface-aware damage, stamina.

### 3.8 Pin cover observed — jackknife-style, legs hooked [OBSERVED]

**Source:** Steam trailer frame f058 (~29 s, full-res viewed). The attacker (red-haired,
red trunks) kneels over the victim, holding BOTH of the victim's legs up in a pinning
combination — victim on his back, legs held up, shoulders down. A jackknife-style pin
with the legs hooked. No referee visible in frame.

**Wire-up spec for Bannon:** Bannon HAS pin fatigue (P9) — this adds the pin VARIATION
system. **Spec:** pin covers are not one animation — they're a family: standard cover,
legs-hooked (jackknife), bridge, etc., each its own named move (Mars's variation rule).
The legs-hooked variant: attacker holds both legs up, victim's shoulders pinned by the
leverage; kickout requires a bigger struggle (higher stamina cost / longer mash) than a
standard cover. Connects to: pin system (P9), stamina, move library (new named entries).

### 3.9 Top-rope dives + outside-ring fighting + ringside table spots [OBSERVED]

**Source:** Steam trailer (44.9 s, frames at 2 fps, `frames_trailer/f001–f090`).

- **Top-rope dives:** trailer ~22–24 s (f045): wrestler airborne high above the ring,
  diving onto the opponent below, body fully extended; ~24–25 s: diver upside down
  mid-air (a flip dive); ~27 s: wide-shot dive from the top rope.
- **Outside the ring:** ~28 s: wrestler lying on the ringside floor/mat outside the ring.
- **Ringside table/structure spots:** ~29–30 s (f059–f060): a dark blocky structure at
  ringside (announce table or ringside steps), wrestlers fighting on/around it, a
  wrestler slammed onto it.
- **Turnbuckle poses:** entrance/taunt poses on the turnbuckle, arms raised (multiple
  wrestlers, multiple frames).
- **Rope flip/springboard (?):** ~20 s: wrestler upside down over the ropes — possibly a
  springboard or a rope flip. Uncertain — flagged, not asserted.

**Wire-up spec for Bannon:** Bannon HAS dive tiers (P7) — the dive observations are a
quality-bar note. The NEW piece is the **outside-ring + ringside-structure combat**:
**Spec:** the ringside area is a combat zone, not a boundary: floor bumps, the announce
table / ringside steps as slam surfaces (surface-aware damage — concrete/wood/metal),
and a return-to-ring rule (count-out or free, per match rules — Bannon's flexible match
rules already cover this; the spec is that the ringside props must be physics-active
slam targets, not decoration). Connects to: arena layout, surface-aware damage, match
rules, camera (outside cut — see §4.2).

### 3.10 Entrances: ramp, stage, turnbuckle poses [OBSERVED]

**Sources:** Steam trailer (0–10 s) + screenshots ss04, ss05, ss07, ss09. Wrestlers walk
a ramp (low camera, boots close-up), pose on the stage (arms out, arm raised), climb the
turnbuckle and pose with arms raised (two different wrestlers, one under red lighting).
The arena is a brick hall with an arched ceiling, truss lighting, and crowd silhouettes.

**Wire-up spec for Bannon:** entrances are presentation, not mechanics — but the
turnbuckle pose is a reusable piece. **Spec:** a `TurnbucklePose` taunt: from the
turnbuckle climb (already wired via `climbTurnbuckle`), a pose input raises the arms;
it pays a small `crowdFavor` bump (crowd coupling) and is interruptible (a dive or a
strike cancels it). The entrance walk itself is a presentation item for the match-flow
lane, not this spec. Connects to: `climbTurnbuckle`, `UBannonCrowdCoupling`, taunt system.

### 3.11 The Dec 2024 move is a Crossroads [STATED — by a replier, not the dev]

**Source:** Bluesky reply by `xyberknight.bsky.social` (Dec 8, 2024) to Masson's post:
"That poor chair got in the path of that crossroads." The fireman's-carry-into-facebuster
in the Dec clip is a Crossroads (Cody Rhodes' finisher). Attribution: a viewer's read,
not Masson's word — but the move shape matches (carry → flip forward into a facebuster
onto the chair).

**Wire-up relevance:** none directly — recorded for the move library (a Crossroads
variant with a chair landing is a named move candidate under Mars's variation rule).

### 3.12 CRITICAL! Ep 52 — Neckbreaker discussion (Jul 21, 2024) [STATED by hosts]

**Source:** CRITICAL! Episode 52: "Simple Series 1500 The Pro-Wrestling 1 & 2" (Jul 21,
2024, 49.4 min). Audio recovered via direct CloudFront URL and transcribed by this lane
(faster-whisper tiny, `work/crit52_transcript.txt`, 711 lines). The Neckbreaker segment
runs ~19:45–21:40 (transcript lines ~1185–1299). The hosts are talking about Masson's
posts and the Steam trailer — NOT Masson himself. The trailer had just dropped (Jul 16,
2024) and the Steam page was live for wishlisting.

What the hosts said (transcript, Whisper-garbled in places — quotes cleaned only where
the meaning is unambiguous):

- "Oh, there was a Steve [Masson]... the name of his game. It's called neck breakers.
  It's the physics based wrestling and we've talked about a few times on the pod just
  looks really fucking cool."
- "It's up on [Steam] wishlist right now... wishlisting that game actually does help...
  the more people that wishlist it the greater likelihood somebody that doesn't know it
  exists will see it."
- "The full title is neckbreaker visceral pro wrestling which I kind of like that the
  characters in this trailer one of them clearly kind of looks like Will Ospreay... Lot
  a lot of really impressive like flippy type moves in the trailer to show off like the
  physics... The Ospreay looking guy also does the Hidden Blade in the trailer so yeah
  there you go."
- "The move animations look really cool I know that by virtue of this being like a
  physics-based game some of the animations have to be a little bit slower otherwise they
  would look fucking insane."
- "even the arena that it's in it looks like a small like independent venue which I
  thought looked really cool too like this is this cool shed."
- "I think looking at the game I think it runs on unity as well so it should be [Steam]
  Deck [compatible]... unity games seem to run well on it."
- "hopefully there's like not too long for like a demo or something."

**New details from this segment:**

1. **The Hidden Blade is in the trailer.** The red-haired wrestler (the Ospreay
   lookalike) does a Hidden Blade (Ospreay's running elbow finisher). A specific move
   identification for the move library — and a cross-check for the trailer frame
   analysis (§3.9: the running-strike frames are likely the Hidden Blade).
2. **Physics-animation timing insight:** in a physics-based game, animations HAVE to be
   a little slower "otherwise they would look fucking insane." This corroborates the
   weight rule (§4.18) from the other direction: slow animation is not just a style
   choice, it's a physics-readability requirement. Bannon's move timing should be
   tuned with this in mind — if a move looks insane at full speed, slow the animation,
   don't fight the physics.
3. **Unity — guessed by the hosts in Jul 2024, confirmed by this lane in Nov 2026**
   (§3.1). The hosts read it off the game's look ("I think it runs on unity as well").
4. **The arena reads as an indie shed venue** — the brick-hall presentation lands as a
   small independent venue, which the hosts loved. A presentation note for Bannon's
   venue design: the small-hall feel is a feature, not a limitation.
5. **They'd discussed Neckbreaker "a few times on the pod" before Ep 52** — earlier
   episodes contain more discussion. The RSS descriptions mention Neckbreaker/Masson in
   only one other episode: **Ep 1 (Oct 27, 2022, "Fire Pro Wrestling")**, whose show
   links include "Steve Masson" and which discusses upcoming wrestling games including
   Casual Pro Wrestling and UVPW. Ep 1 is untranscribed — a follow-up item (§6).

### 3.13 Version watermark 0.14.9 unchanged Dec 2024 → Mar 2025 [OBSERVED]

Both Bluesky clips carry the watermark "PRE-ALPHA GAMEPLAY FOOTAGE / VERSION 0.14.9" —
the version number did not change across 3+ months. Either the watermark is stale or
versioning is slow. No wire-up relevance; recorded as a scoping note (the footage may
all be from one build era).

### 3.14 Steam Workshop asked, unanswered [STATED — question only]

Bluesky reply by `oreothestreamer.bsky.social` (Dec 31, 2024): "Any idea on how long
before its in early access? And will there be workshop compatibility planned?" No reply
from Masson in the thread. Recorded as an open question about Neckbreaker, not a feature.
For Bannon: Steam Workshop mod support is a platform decision, not a mechanics spec —
noted for the platform lane.

### 3.15 Masson's other work (context, not mechanics)

- **Wrestdle** (`wrestdle.com`) — "Daily wrestling challenge: Guess the Wrestler."
  Masson's side project. Possibly related to his Feb 9, 2025 Bluesky post about a city
  coordinates API ("could not find 'Tala' so went for the closest match, 'Tallya'") —
  possibly wrestler-hometown data for Wrestdle, or a different project entirely.
  UNCERTAIN — flagged, not asserted.
- **SteveMasson.co.uk** redirects to google.com (checked 2026-11-19) — his personal
  domain is effectively dead.
- **Linktree** (`linktr.ee/SteveMasson`): Steam page, Bluesky, X (@StevoMasson),
  YouTube (`youtube.com/user/Masson100` — UNMINED, see §6), Spotify artist page
  (he is also a musician; second X account @AllOfThisPunk), Wrestdle.
- **Bluesky follows** (24): mostly personal — AEW official + AEW on TV, WhatCulture's
  Andy H. Murray, tech artist Freya Holmér, Technology Connections, Mark Hamill. No
  other indie wrestling devs followed there.

---

## 4. UVPW — new findings from re-mining + new sources

### 4.1 AI voice-cloned commentary [STATED]

**Source:** MDK Club interview, Jan 28, 2020 (~55:12–56:26). Asked about color
commentators, Gackdaw said:

> "I think we're about five years away from having [it] available to indie developers...
> I haven't heard commentary done well in [a wrestling] game... I think we're about five
> years away, also from like artificial intelligence in your networks, being able to do
> like stuff for people, because there's some really good text to speech now that [can]
> clone people's voices... if you could have that and you could clone... a commentator's
> voice, and then all I would need to do is tie-up like the commentary lines. I think
> that'd be fantastic, but we're not quite there with technology."

Kevin Gill was suggested by the host as commentator. Note: his "five years away" from
Jan 2020 = ~2025 — i.e. NOW feasible. NEW — not in any sibling report.

**Wire-up spec for Bannon:** **Spec:** a commentary system driven by cloned/licensed
voice models: (a) a commentary event bus — every scoring event, spot, near-fall, ghoul
finisher, and pre-match call fires a structured commentary event (actor, action, target,
magnitude, context); (b) a line-selection layer that picks/composes the line from the
event (template + slot filling, NOT free generation at runtime — deterministic, tunable);
(c) a TTS voice layer (cloned voice, properly licensed — voice cloning needs the
commentator's consent + license; do NOT clone a real person's voice without it). This is
the presentation backbone for everything else in this spec — the ghoul meter, the
pre-match spots, and the combo scoring all read through commentary instead of HUD
(Mars's no-flashing-score rule). Connects to: every event source in this document
(Flow, ghoul, pre-match caller, crowd), audio system. **This is the highest-leverage
infrastructure item in this report** — it makes all the other systems legible without HUD.

### 4.2 Camera system rules [STATED + OBSERVED]

**Sources:**

- Gackdaw tweet (Jan–Jun 2025 window, `all_gackdaw_tweets.json`): "@MstrD444rk the camera
  can be pretty tricky right? seems straightforward but actually has a lot to it / I've
  noticed in older games it transitions to a different shot once at least one person is
  outside" — **the camera cuts to a different shot when a fighter goes outside.**
- Dre41 "Let's Talk" (Sep 12, 2021): "I like how the camera... isn't just static in one
  little spot and it moves uh just ever so slightly" — **subtle camera drift**; and "it
  has camera angles for the irish whip" — **dedicated camera angles for the Irish whip.**
- MDK interview (~42:37): camera "just traction [tracking] and follow you in the
  scaffolds" — **camera auto-tracks up scaffolds** without manual placement.

**Wire-up spec for Bannon:** **Spec:** a camera-director ruleset (not a single camera):
(a) **outside cut** — when any fighter leaves the ring, cut to a ringside shot that
frames both the outside action and the ring; cut back when all fighters return;
(b) **drift** — the hard cam is never perfectly static; a slow, subtle drift (position +
focal length) so the frame feels alive; (c) **move-specific angles** — the resolver tags
certain moves (Irish whip, dives, ghoul finishers) with a preferred camera angle, and
the director cuts to it for the move's duration; (d) **vertical tracking** — the camera
follows climbers up scaffolds/ladders/turnbuckles automatically (no manual placement).
Connects to: camera director, `UBannonCombatResolver` (move tags), arena geometry
(scaffold/ladder positions), §2.5 (ghoul close-ups), §1.3 (spawn hiding).

### 4.3 No-ring venues as a deliberate direction [STATED]

**Source:** CRITICAL! Ep 100, Dec 25, 2025 (~65:00–67:00 of segment). Gackdaw's 2025 plan
was to show arenas that "wouldn't be in a 2k game" — a **skate park venue** (FDR Underpass
skate bowl, crowd all around, "gonna look fantastic") and a **bar room venue** — "really
leaning into sort of no ring side of things." Rationale: the ring balloons the work
(grapple slots for ropes, turnbuckle contextual manipulation moves, in/out of ring). He
also said "I really want to focus on the no rings stuff." Backstage/back rooms in the
Shut Your Mouth / Here Comes the Pain style with environmental stuff were also discussed.
Related: ring regret — "the smart move... would be to deprioritize the ring... then worry
about all the other scrapping and then add the ring on after the fact." Electrified
barbed-wire match without a ring discussed (platform/ground setting) but not thought
through; rope types are all-or-nothing ("incredibly cheap to have one type of ropes but
not all"). NEW venue specifics (skate bowl + bar room) not in sibling reports.

**Wire-up spec for Bannon:** **Spec:** venue archetypes beyond the ring: (a) a **skate
bowl** arena — a concrete bowl with the crowd ringing the rim; the bowl's curved surfaces
are physics terrain (bodies roll/slide down the transitions; slams on concrete hurt more
than mat slams — surface-aware damage); (b) a **bar room** — a small enclosed room with
breakable furniture (tables, chairs, bottles as weapons), walls as slam surfaces, no
ropes, no turnbuckles; (c) the resolver must work WITHOUT ring context tags — every
move's context requirements must degrade gracefully (no ropes → no rope moves offered;
the graph must not break). Connects to: arena system, surface-aware damage, prop system,
`UBannonCombatResolver` (context tags must be optional, not required).

### 4.4 Perch system — facing direction matters [STATED]

**Source:** CRITICAL! Ep 100, Dec 25, 2025. The "ledge dive" functional chain:
knockdown → down state (stamina/health duration) → "concept of climbable" → "enter a
sort of perch" → hit reactions while perched ("what happens if I [take a] strong hit when
I'm up there, what happens if I'm facing away from you, facing forward") → dive input →
dive + dive reactions. **Facing direction while perched matters** — the new detail vs
the baseline. Partially covered in the reports; the facing-away/forward distinction is
new.

**Wire-up spec for Bannon:** Bannon HAS dive tiers — this adds the perch-state detail.
**Spec:** the perch state (on turnbuckle, scaffold, ladder, ledge) tracks facing:
facing-toward-opponent vs facing-away. (a) Facing away: dive input is a backflip /
reverse dive (different move, different name per Mars's variation rule); (b) hit
reactions differ by facing — a strong hit from behind while facing away knocks the
perched wrestler off balance differently than a hit from the front (fall direction +
damage differ); (c) the perch state itself has a balance/stamina cost (holding a perch
drains stamina slowly — INFERRED, consistent with the down-state stamina duration in the
same chain). Connects to: `climbTurnbuckle` / perch state, dive tiers, stamina, move
library (reverse-dive variants).

### 4.5 Grab options UI — button prompts on grab [OBSERVED]

**Source:** Kenny Bomb, Apr 30, 2023, reacting to old footage: "he grabbed him and that
meter popped or the um options popped up... he got like a little like the button prompts"
— on grab, a meter/options popup with button prompts appears. NEW — not in sibling reports.

**Wire-up spec for Bannon:** **Spec:** on a successful grab, show a minimal contextual
prompt: the available grapple options for this context (e.g. the 2–4 moves the resolver
offers from this grab, each with its input). Presentation must be minimal (Mars's rule):
small button glyphs near the wrestlers, fading fast — NOT a menu. This is the
discoverability layer for the resolver: the player sees what the graph offers without
opening a menu. Connects to: `UBannonCombatResolver` (it already computes the options —
this just displays them), input system, UI (minimal).

### 4.6 Rope-hang scoring bonus + facial reactions [OBSERVED/STATED]

**Source:** The Dad Panther, Feb 26, 2021: "you'll see that there's bonus points for like
hanging him up on the rope or doing the finishing move" — bonus points for hanging the
opponent up on the rope. Same video: "you can see the facial reaction in the characters"
— facial reactions in gameplay. NEW.

**Wire-up spec for Bannon:** **Spec:** (a) a `RopeHang` scoring event: hanging the
opponent on the ropes (via the rope-tangle system) pays Flow points + `crowdFavor` —
it's a scored spot, not just a position. (b) Facial reactions: the face rig drives
expression from game state (pain on damage, exertion on struggle, taunt on momentum).
This is a presentation system: blendshape weights driven by damage/stamina/momentum
values, updated per tick. Connects to: Flow scorer, crowd, face rig / animation.

### 4.7 Needles persist + follow-up moves drive them deeper; wire in rubble; ceiling light tubes [OBSERVED]

**Source:** Kenny Bomb, Apr 30, 2023, reacting to footage:

- "he banged them in his head they were stuck he hit him with a DDT jab him in there even
  more" — **embedded needles persist, and a subsequent DDT drives them in further.**
- "look how he's falling through layers of tables... look how the Rope is actually hanging
  from the rubble that fell down from the tables... that's barbwire hanging from it" —
  **rope/barbed wire hanging from table rubble** (debris that stays dangerous).
- "light tubes hanging from the ring... light tube on a pole match" — light tubes as
  hanging fixtures + a light-tube-on-a-pole match type.
- "light tube stacked up and they're falling from the ceiling" — **ceiling-dropped light
  tubes as a trap/spot.**

**Wire-up spec for Bannon:** **Spec:** (a) **embedded-object depth:** impaled/embedded
objects (§3.3) have a DEPTH value; follow-up strikes to the same body region increase the
depth (more damage, worse status). A DDT onto embedded head needles drives them deeper —
the damage model must account for the embedded object at the impact site, not just the
move. (b) **hazardous debris:** broken-table rubble can carry barbed wire / sharp debris
— the rubble is itself a damage surface (bumping onto it hurts; dragging through it hurts
more — cf. §4.22). (c) **ceiling traps:** a match/venue feature where light tubes (or
other objects) drop from above on a trigger (crowd-meter threshold, timer, or a called
spot) — a falling-object hazard with a telegraphed drop zone. (d) **light-tube-on-a-pole
match:** a match type where a light tube hangs on a pole; climbing to retrieve it is the
objective (perch + retrieve + use). Connects to: impalement (§3.3), surface-aware damage,
persistent debris (§4.22), perch system (§4.4), match types.

### 4.8 Hand a weapon to a crowd member [STATED]

**Source:** The Movement "FIRST LOOK", Sep 13, 2021: "take that weapon and give it to a
crowd member to throw into the ring" — the player hands a custom weapon to a crowd member
who throws it in. Beyond the known "crowd-thrown weapons" (crowd throwing weapons
unprompted). Also from the same video, Gackdaw's blurb: "playing like a faster paced
arcade wrestling game with modern touches and all gameplay has been designed specifically
for death matches"; create suite includes "create a wrestler and move list" (move-list
editing as a named feature); weapons include bowling balls.

**Wire-up spec for Bannon:** **Spec:** a crowd-interaction action: near the ringside
barrier, the player can hand a held weapon to a crowd member (context action). The crowd
member throws it back into the ring after a short delay — the weapon lands in the ring as
a usable pickup. The throw is aimed loosely at the ring (not at a wrestler — it's a
delivery, not an attack). Costs nothing; the point is flavor + a way to get a ringside
weapon back into play without walking it in. Connects to: crowd system (`UBannonCrowd`),
weapon system, context actions. **Also:** move-list editing as a named create-suite
feature — Bannon's CAW should include per-wrestler move-list editing (which moves the
wrestler uses), not just appearance. Connects to: CAW builder, move library.

### 4.9 Combo scoring mechanics — detail [STATED]

**Source:** SmackTalks Sep 2021 reveal (via Kenny Bomb transcript) + Dre41 Sep 12, 2021.

- Multiplier grows per action in the chain (x2, x3... x5 shown; a combo of 7,537 XP
  multiplied by five).
- "Additional points depending on the situation" — situational bonuses.
- XP store unlocks content "similar how you can unlock content in the SmackDown Mall."
- The three center bars = "super secret feature" — Kenny Bomb guessed "OMG moment";
  Dre41 also described "special moves where you add weapons to these... 'OMG type
  moments'" and an "avalanche falcon arrow" seen in footage. **The OMG-moment link to
  the three bars is SPECULATION** (commentators' guesses, not Gackdaw's words) — recorded
  as such.
- Taunts link into combos (DailyDDT: "link moves and taunts").

**Wire-up spec for Bannon:** Bannon HAS Flow chain scoring — this adds the detail.
**Spec:** (a) the Flow multiplier grows per chained action (x2, x3, x4, x5... — cap
tunable; UVPW showed x5); (b) situational bonuses stack on top of the chain (rope hang
§4.6, weapon spot, height, crowd heat); (c) taunts are chain links (a taunt mid-chain
extends the chain instead of breaking it — a risk/reward: the taunt takes time and leaves
you open); (d) an XP/store layer (v2): match XP unlocks content in a store (attire,
moves, venues) — SmackDown Mall-style progression. Presentation: NO big flashing
multiplier (Mars's rule) — the chain reads through crowd volume + commentary + the
wrestler's momentum. Connects to: `UBannonFlowScorer`, `UBannonCrowd`, taunt system,
progression/store (v2).

### 4.10 Scaffold height clamp [STATED]

**Source:** MDK interview, Jan 2020 (~42:50). Scaffold "of any height that you want" in
the test video, but "the final thing got clamped that height so you can't go like that
high because that would be ridiculous."

**Wire-up spec for Bannon:** **Spec:** a max scaffold height constant (tunable; the
exact number is a design call — INFERRED: the clamp exists because dive damage and
camera framing break past a certain height). The scaffold builder / venue editor enforces
it. Connects to: scaffold/venue system, dive damage (height-scaled), camera (§4.2).

### 4.11 Multi-object animation displacement [STATED]

**Source:** Gackdaw tweet, Feb 10, 2025: "I will code multi-object animation displacement
one more time and one more time only." — moving multiple objects with ONE animation
(e.g. wrestler + table + weapon displaced by one move). Technical note, also in the
@UVWPRO timeline.

**Wire-up spec for Bannon:** **Spec:** the animation/move system must support moves that
displace multiple actors with one animation track: the move's animation data includes
tracks for the attacker, the victim, AND any attached/carried objects (table, weapon,
chair). When a move plays, all tracked objects move together (the table the victim is
lying on moves WITH the suplex, the weapon in the hand follows the swing). This is an
animation-system capability, not a single move. Connects to: animation system, move
library (move data format must allow N-object tracks), prop physics (objects under
animation control vs physics control must hand off cleanly).

### 4.12 Combat graph / context chooser — fuller detail [STATED]

**Source:** Gackdaw tweets, Jun 8, 2025 (verbatim from `all_gackdaw_tweets.json`):

> "One of the things that pretty much super charged my game development was using a graph
> as a context based chooser for actions. Action logic went from multiple different, hugely
> complex resolve functions, to a content driven graph object which powers 90% of logic"
>
> "It's similar to the new chooser table, but homegrown (and predates it). I've been
> coupling it closer with gameplayeventdata recently so it works nicely with GAS"
>
> "It's great because adding new features is no longer an uphill battle, and pretty much
> now 'how do I do this using the combat graph'"
>
> "Every state in the game is described by a context tag, which acts as a graph entry
> point. Once you pass through your intent tag, instigator state, and the target state,
> it's pretty trivial. It has access to gameplay attributes for stamina based stuff for
> example."

The three-input signature (intent tag + instigator state + target state) and the "how do
I do this using the combat graph" workflow are new detail vs the baseline reports.
**Directly relevant:** Bannon's resolver is currently "multiple different resolve
functions" — this is the evolution path.

**Wire-up spec for Bannon:** **Spec:** evolve `UBannonCombatResolver` from resolve
functions to a content-driven combat graph: (a) every game state described by a context
tag (entry point); (b) resolution = graph traversal with three inputs (intent tag +
instigator state + target state); (c) the graph is DATA (a graph asset designers edit),
not code — adding a feature = adding graph nodes, not writing a new resolve function;
(d) GAS-coupled (gameplay event data in, gameplay attributes like stamina readable by
graph conditions). This is the single biggest architecture recommendation in this report.
It is also the enabler for nearly every other spec here (ghoul feed contexts, perch
facing, pre-match spot triggers, embedded-object depth all become graph conditions).
Connects to: `UBannonCombatResolver` (the thing being evolved), GAS, stamina, all
context-tagged systems. **Priority: do this first, before the other specs, or the other
specs each become another resolve function.**

### 4.13 Triple Dome of Terror research — fireman's pole [STATED]

**Source:** Gackdaw tweet, Jan–Feb 2025: "The first ever triple cage match I can find
took place in Texas. / WCCW's 'Triple Dome Of Terror' / 17 man brawl, even had a
fireman's pole in the middle you could climb or slide down. / Oddly enough the cages
were stacked inside the ring, instead of around it." Also: "Triple cages were always the
holy grail of hacks imo way back."

**Wire-up spec for Bannon:** **Spec:** a cage-match variant with a climbable/slidable
fireman's pole at center: the pole is a climbable (perch system) that also allows a fast
slide-down (a quick descent move — INFERRED: the slide is a traversal option, not an
attack). Cages stacked INSIDE the ring (not around it) is a venue-layout variant.
Connects to: cage match type, perch/climb system, venue layouts. (Multi-man brawl rules
— 17-man — are out of scope for the 1v1-first design; the pole is the takeaway.)

### 4.14 Throws rework (Feb 2025) [STATED]

**Source:** Gackdaw tweet, Feb 2025: "@thismeanshope thanks dude! You're going to love
it, doing some crazy updates for throws right now 👀" — throws being reworked early 2025.
Vague but a signal: throws (launching the opponent through the air) were getting dedicated
work late in UVPW's life.

**Wire-up spec for Bannon:** no specific build — a quality-bar note: throws (as distinct
from slams — the opponent leaves the attacker's hands and becomes a projectile) deserve
their own tuning pass (launch velocity, spin, landing damage by surface). Connects to:
throw moves, physics laws, surface-aware damage.

### 4.15 Blender model import script [STATED]

**Source:** Gackdaw tweet, Jan 2025: "I've been working on a model import script for
Blender with the help of GrokAI. I've managed to get the UVs working as they should. /
The Ring Mat shown is the same model, but 2 different sized textures." Ties to the Dec
2025 import-instead-of-CAW plan.

**Wire-up spec for Bannon:** Bannon HAS a Blender rig (`bannon_blender_rig.py`,
`tools/blender/`, blender-mcp-main MCP server) — this is a process note: the
import-instead-of-CAW direction (import a model, fix UVs, use it) is validated by
Gackdaw's own pivot. No new build; the existing Blender tooling covers it.

### 4.16 Selling as a variable outcome [STATED]

**Source:** Dre41 interview, Apr 2021 (~10:38): "I would punch him against the ropes...
depending on how he sold that he would get strung up on the ropes" — being strung up on
the ropes depends on HOW the opponent sells the punch.

**Wire-up spec for Bannon:** **Spec:** sell outcomes are variable, not fixed: the same
strike can produce different results (stagger, rope-strung, knockdown) based on the
victim's sell — which is driven by stamina, damage, and a random/variance component.
The resolver's outcome table for strikes must include sell-variance (a probability
distribution over outcomes, weighted by victim state), not a single deterministic result.
This is what makes the game feel unscripted. Connects to: `UBannonCombatResolver`
(outcome tables), stamina, rope-tangle system, the combat graph (§4.12 — sell-variance
is a graph condition).

### 4.17 BYW environment interaction explicitly NOT in UVPW [STATED — scoping note]

**Source:** @UVWPRO, Jul 2024: "we're more of a standard arcade wrestling game than the
BYW games... the environment interaction in BYW is a large part of what makes that game,
what it is. And we don't do that."

**Wire-up relevance:** scoping clarity — UVPW is NOT the source for deep environment
interaction; Bannon's environment interaction should be sourced from BYW (Backyard
Wrestling) and Casual Pro Wrestling, not UVPW. No build from this item.

### 4.18 Jack Crimson animation weight rule + ghost problem + alignment [STATED]

**Source:** "Jack Crimson" animation dev video, Apr 1, 2021 (transcript
`gv_transcript.txt`, read in full).

- **Weight rule:** "weight does not actually exist per se in animation... I control
  weight using relative speed and distance... baseline speed of about 15 frames per
  section... steps usually take about 15 frames... if the character moves a longer
  distance across that 15-frame section... faster animation... feel lighter... move less
  distance... weightier/heavier... same distance but 20 frames instead... heavier."
  **The rule: weight = distance / time. Same distance over more frames = heavier. Same
  frames over less distance = heavier.**
- **Vertebreaker as the alignment test case:** multi-character move alignment — the
  distance between characters must be defined in-game (the move only works if the
  spacing is right).
- **The "ghost problem":** when a synced two-man move is interrupted, the uninterrupted
  character "is just kind of going through the animation with a ghost" — the partner is
  gone but the animation plays on.
- **360° readability:** gameplay animations must read from all angles.
- **Reference:** Crimson got into animation via Endorphin ragdoll wrestling videos
  (NaturalMotion); moves recreated from specific real indie matches (crucifix knee
  strike / GTS from Acid Cup, KTB vs Cole Radrick).
- **Move timing:** ~2 hours per move (some 30 min, some 4 hours); 15–25 min to put into
  engine.

**Wire-up spec for Bannon:** **Spec:** (a) an animation weight guideline for the move
library: every move's timing is tuned by the distance/time rule — heavy moves take more
frames for the same distance (target: a suplex lift reads heavy at ~20+ frames for the
lift section; a strike reads light at ~10–15 frames). Bake this into the move-review
checklist (Mars's side-by-side review). (b) **Ghost-problem fix:** every synced two-man
move defines an INTERRUPT behavior — if the partner leaves the sync (reversal, outside
interference, physics break), the remaining character transitions to a defined recovery
(a stumble, a whiff) within N frames, never plays the partner's half of the animation
alone. This is a hard requirement on the move format. (c) **Alignment data:** every
two-man move stores its required inter-character distance + facing; the resolver checks
alignment before the move fires (out-of-alignment = the move doesn't fire, or fires a
whiff variant). Connects to: move library (format + review checklist), animation system,
`UBannonCombatResolver` (alignment check), the mocap pipeline (retargeted clips must
preserve the weight timing).

### 4.19 Whiff fail animation ~100 frames [STATED/OBSERVED]

**Source:** dev diary Vol 1, Jan 15, 2021 (transcript `ef4_transcript.txt`). Gackdaw sets
project frames to ~100 for the whiff fail sequence — ~1.7 s of vulnerability at 60 fps.
Grapple is "press button to grapple" with visible red-line targeting; whiff = fail
animation + "vulnerable for quite some frames" + "maybe the crowd will turn against you."

**Wire-up spec for Bannon:** **Spec:** a whiffed grapple costs ~100 frames (~1.7 s) of
vulnerability: the attacker plays a fail animation (stumble/reach) during which they can
be struck or grappled freely. The crowd reacts (small `crowdFavor` loss — the crowd
"turns against you" for whiffing). The grapple targeting shows a subtle indicator (UVPW
used a visible red line in dev — Bannon should use a subtle world-space hint, not a red
line, per Mars's immersion rule). Connects to: grapple system, stamina (whiff costs
stamina too — INFERRED, consistent with the exertion model), crowd, UI (minimal).

### 4.20 Venues list + release shape [STATED]

**Source:** MDK interview, Jan 2020: "12 different levels in my head" — ECW-style
arenas, XPW ring, Japanese venues, Delaware venues; release in "smaller packs" (DLC-like,
but he avoids the word DLC).

**Wire-up relevance:** venue roster + release-shape note for the venue lane. No build
from this item.

### 4.21 Stat effects — verbatim numbers [STATED]

**Source:** Dre41 interview, Apr 2021 (~42:24–48:00). Confirmed in the baseline reports;
this lane recovered the exact quotes + numbers:

- **Head needles:** 2–3× head damage, health drain "a little bit every frame", duration
  "five seconds... or permanent" (tunable); self-clean animation (needles fall to the
  ground, head hitbox returns to normal).
- **Taipei Deathmatch gloves:** double damage + glass damage type + blood damage/tearing,
  permanent as a match rule; removes hand attire to avoid clipping.
- **Flaming elbow:** ~2.5 s+ (fire damage on elbow moves).
- **Barefoot:** feet take extra damage, weaker kicks; foot-hitbox modifier tags interact
  with ground damage types.
- **Stacking:** effects stack concurrently (barefoot + barbed-wire-wrapped body parts →
  wire damage). Blood effects (deep gash spurting blood) handled by the same system.

**Wire-up spec for Bannon:** the stat-effects system is already identified (UVPW_DESIGN.md
§25) — this adds the NUMBERS. **Spec:** implement the effect system with these starting
values: embedded head objects = 2–3× damage to that region + small per-frame drain,
duration 5 s or permanent (per effect definition); damage-type modifiers (glass, fire,
wire) multiply base damage and add a damage type tag the surface system reads; body-part
hitbox modifiers (barefoot = feet take +X% damage, kicks deal −Y%); effects stack (each
active effect applies independently). Self-clean: a dedicated animation removes embedded
objects (needles fall, hitbox resets) — interruptible, costs time. Connects to: status
effects, hitbox/damage system, surface-aware damage, §3.3 (impalement), §4.7 (depth).

### 4.22 Persistent debris — verbatim [STATED]

**Source:** MDK interview, Jan 2020 (~24:40–26:30):

> "the big chunks of things won't disappear... if you go through something like a table,
> that's going to be evidence of you having gone through that for the rest of the match...
> as a player, you leave a trail of what you've done... glass left all over the surfaces
> wherever you are, and then... if you take a bump onto those shards of glass that are
> still there, you're reacting a different way, and you'll be able to drag people through
> that glass."

**Wire-up spec for Bannon:** persistent debris is already identified (UVPW_DESIGN.md
§25) — this adds the DESIGN RULE: **debris is the match's memory.** **Spec:** (a) big
debris chunks never despawn within a match (performance budget: cap the count, merge
small pieces, but never silently delete the evidence of a big spot); (b) debris is a
damage surface (glass shards = glass damage type on bump; dragging an opponent through
debris = continuous damage + a Flow event); (c) the "trail" is legible — the arena
visibly accumulates the match's history (broken tables, glass, blood), which is also the
crowd's memory of the match (crowd heat scales with accumulated destruction — INFERRED).
Connects to: debris system, surface-aware damage, crowd, Flow.

### 4.23 Trajectory-arc aiming [STATED]

**Source:** MDK interview, Jan 2020 (~17:30–18:20). Rooftop-spot footage involved
"figuring out how a body would fall and how fast and the trajectory... terminal velocity
of humans... it would put you into a state where you would then aim... you can actually
see a trajectory arc that's drawn and then a UI prompt saying press [button]... you would
be able to actually aim and see if you can hit a spot."

**Wire-up spec for Bannon:** **Spec:** an aim state for high throws/dives: when the
player initiates a throw or dive from height (rooftop, scaffold, balcony), the game
enters an aim mode — a trajectory arc is drawn (physics-predicted, using the body's
terminal velocity + launch vector) and the player adjusts aim before confirming with a
button press. The arc shows where the body will land; the player picks the landing spot
(a table, the opponent, the mat). This is the aiming layer for the high-spot system.
Connects to: dive/throw system, physics prediction, UI (the arc is a world-space
visualization, not HUD — consistent with Mars's rule), scaffold/rooftop venues.

### 4.24 HIGH DIVES details [STATED]

**Source:** CRITICAL! Ep 100, Dec 25, 2025: "over like 100 grapple moves... actually it's
two animations in between them, so... 200 animations... then you've got to make sure the
metadata is applied to them"; weak-surfaces test map ("if it's a cloud or if it's a
table"); inverted suplex through tables convinced him it "felt so right"; "something
that I'm hoping you pick up for five, ten minutes... It's basically playing [with] action
figures, but digitally."

**Wire-up relevance:** scale note for the move library (100+ grapple moves = 200+
animations with metadata) + the "action figures" design philosophy (pick up and play in
5–10 minutes — the game must be immediately fun, not a tutorial slog). The weak-surfaces
test map (cloud vs table) is a testing note: Bannon's surface system needs a test venue
with a range of surface softnesses. No direct build.

### 4.25 Move-slot architecture + Jan 2022 state [STATED]

**Source:** The Movement "EXCLUSIVE Developer Interview", Jan 2022 (`dAWE04_w4iY`,
transcribed by this lane — never transcribed before). Gackdaw, via the host reading his
written answers:

- "we spent the last half of 2021 putting in solid foundations at implementing a very
  large move list... moveslot implementations don't present great but are essential" —
  **UVPW's move system is built on MOVE SLOTS.** "You might be surprised at the depth of
  our move list."
- "we're over the halfway mark for sure and the rest of the work to do has all been
  planned and designed" (development progress, Jan 2022).
- Next two big features: **high spots and weapons** — "these have taken a step back whilst
  the foundations were going in as they're kind of guaranteed fun but now's the time to
  start working on them once again."
- "when all the weapon systems are in as well as a few secret features i think it'll
  really shine."
- Playable state in 2022: "for the developers sure" — public play uncertain.
- "it's a super small team of people making the game this isn't a aaa title or even a
  mid-sized indie."
- Host's framing: "what you see is what you get" — no in-depth character creator and no
  super flashy entrances were shown, so don't expect them. (Tension with the Sep 2021
  blurb promising create-a-wrestler — the host is managing expectations, not stating a
  design decision. Recorded as a tension, not resolved.)

**Wire-up spec for Bannon:** **Spec:** the move-slot concept maps directly onto Bannon's
move library: each wrestler's moveset is a set of SLOTS (grapple-front, grapple-back,
running, corner, top-rope, ground, weapon, finisher, ghoul...), and each slot holds a
move entry. The resolver reads the slot, not the move list — so swapping a wrestler's
moveset = swapping slot contents (this is also the per-wrestler move-list editing from
§4.8). Bannon's move library (`assets/moves/clips/*.json`) should be audited for
slot-based organization. Connects to: move library, CAW (move-list editing), resolver.

### 4.26 Create-A-Ring: per-side ropes + layered floor stripping [STATED]

**Source:** Fightful, Sep 20, 2020 (summarizing the Dre41 interview):

> "The game will rely heavily on creation mode with Create-A-Wrestler and Create-A-Ring
> set to be included. Create-A-Ring will allow fans to change the sides of the ropes with
> Gackdaw noting that one side could be barbedwire, another side could have no ropes, and
> another side could have a string of lighttubes. Gackdaw would also like to implement the
> ability to tear up the ring mat, exposing the boards and going even further than that by
> removing the boards to expose things like barbedwire netting."

**Wire-up spec for Bannon:** **Spec:** (a) **per-side rope configuration:** each of the
ring's four sides has its own rope type — standard, barbed wire, light-tube string, or
NO ROPES. The rope system must be per-side (not one rope type for the whole ring), and
the resolver's rope moves must read the side's type (a whip into barbed-wire ropes =
wire damage; a whip into the no-ropes side = the opponent flies out). (b) **Layered ring
floor:** the ring floor is three layers — mat → boards → (under the boards) barbed-wire
netting or other hazards. A "tear up the mat" action (context action, takes time,
interruptible) strips the mat and exposes the boards (harder surface, more damage);
removing boards exposes the layer beneath (barbed-wire netting = wire damage on bump).
Each layer is a surface type the damage system reads. Connects to: ring/arena system,
rope system, surface-aware damage, context actions, Create-A-Ring (Bannon's creation
suite).

### 4.27 Light-tube ropes + six-table scaffoldings + exposed ring floors [STATED]

**Source:** DailyDDT, Sep 24, 2021: UVPW will include "create-a-weapon, ropes made out
of light tubes, and six table scaffoldings"; "create ring setups with barbed wire,
exposed ring floors, and weapons that the crowds throw to you"; "link moves and taunts"
(THPS-esque scoring); "a reversal meter" in footage; Gackdaw "had been working in the
game industry for 14 years... on the development team for the Arkham games"; Gorelando
(Orland Death Squads) "helping with all the bump and spot animations"; roster waves:
G-Raver, Ruckus, Lou King Sharp, Akira the Death Samurai, John Wayne Murdoch, Reed
Bentley.

**Wire-up spec for Bannon:** covered by §4.26 (light-tube ropes as a per-side type) +
§4.10 (scaffoldings) + §4.9 (taunt links). The NEW item here is the **six-table
scaffolding** as a set-piece scale: scaffold structures can stack up to six tables.
**Spec:** the set-piece system (§1.3) must support multi-table stacks (up to 6 tables in
one structure) as a pre-match called spot ("4 stacked tables with stuff on top" is the
§1 example; six is the observed max). Connects to: set-piece prefabs, pre-match caller.

### 4.28 1v1 focus rationale + roster shape [STATED]

**Source:** Fightful, Sep 20, 2020: roster "8 to 16", "wrestlers from different eras";
"gamestyle will be based on American deathmatches and not so much Japanese deathmatches";
"initial release will be one vs. one matches... When you add a third person into the mix,
gameplay gets complicated to manage. If I start trying to do that, I'll probably never
finish." DailyDDT: "Gackdaw may not include tag teams, handicaps, or fatal four-ways so
he can focus on the complexity of a one-on-one violent brawl."

**Wire-up relevance:** scoping validation for Bannon's 1v1-first approach. No build.
(Bannon's multi-man ambitions should come AFTER the 1v1 core is solid — same reasoning.)

### 4.29 ultraviolence.info is dead [OBSERVED]

Checked 2026-11-19: `https://ultraviolence.info` returns **404**. The official UVPW
site is gone. No wire-up relevance; recorded for the source record.

### 4.30 NEGATIVE FINDING — no pin/kickout/referee discussion anywhere

Grepped all 13 transcripts + both tweet JSONs for pin/kickout/referee/count/cover — zero
hits on match-ending rules. Gackdaw NEVER publicly described how UVPW matches END
(pinfall? submission? KO?). This is a genuine gap: UVPW's win conditions are unknown.
Bannon's pin/submission systems (P9 + submission struggle states) are Bannon's own
design, not sourced from UVPW. Recorded honestly — do not attribute any pin/kickout
design to UVPW.

### 4.31 Corrections (things NOT to attribute to UVPW)

1. **Ring sizes / international crowd audio is NOT a UVPW feature.** The crit100 passage
   (~45:35: "different rings and different mash types, different sizes of the rings and
   we're going to do different crowd audio for like the international crowds") is a
   HOST's rant about indie-game scope bloat generally, not Gackdaw describing UVPW.
2. **"Jeff Jam level" is Whisper-garbled and uncertain** (Ep 100 ~78:40: "you know what's
   the cool thing about it as well it's kind of like that Jeff Jeff Jam level where the
   crowd and your weapons and such etc") — likely a Jersey J-Cup-style open venue (crowd
   all around, weapons around). Flag as garbled; do not build from it.
3. **The three center bars = "OMG moment" is commentator speculation** (§4.9), not
   Gackdaw's words.

---

## 5. Priority order for the wire-up lane

1. **Combat graph (§4.12)** — the architecture everything else plugs into. Do it first
   or every other spec becomes another resolve function.
2. **Commentary system (§4.1)** — the presentation backbone that makes all the other
   systems legible without HUD (Mars's no-flashing-score rule).
3. **Pre-match Shot Caller (§1)** — Mars-ordered must-cover; reuses the live form's
   bonus path.
4. **Ghoul system (§2)** — Mars-ordered must-cover; the meter + feed + finishers.
5. **Camera director rules (§4.2)** — outside cut, drift, move angles, vertical tracking.
6. **State-machine audit (§3.2) + ghost-problem fix (§4.18)** — attacker/reactor split,
   sell as a state, interrupt behavior on every synced move.
7. **Impalement + embedded depth (§3.3, §4.7, §4.21)** — the attachment system + the
   numbers.
8. **Per-side ropes + layered floor (§4.26)** — the ring as a configurable weapon.
9. **Perch facing + trajectory aiming (§4.4, §4.23)** — the high-spot layer.
10. **Everything else** (§3.5–§3.10, §4.5–§4.11, §4.13–§4.16, §4.19, §4.22, §4.25,
    §4.27) — quality-bar notes and smaller systems, in any order.

---

## 6. Gaps / unviewed sources / still unknown

| Gap | Why | Next step for a follow-up lane |
|---|---|---|
| SmackTalks Apr 2025 video transcript (`9pX1wLQBi_E`) — the Spike mechanic wording | YouTube subtitle fetch hit HTTP 429 (rate limit) — HARD STOP, no retry this task | Retry in a later session (fresh rate-limit window) |
| Masson's YouTube channel (`youtube.com/user/Masson100`) | Unmined — same YouTube 429 hard stop | List + transcribe in a later session |
| Neckbreaker X clips Sep 23, 2025 + Oct 10, 2026 | X-only, not downloadable by this lane's tools | Needs an X-capable lane or the parent's browser |
| Masson's X history 2020–2024 (~362 posts) | X blocked for text fetch | Same as above |
| UVPW match-ending rules (pin/kickout/referee) | Never described publicly anywhere (§4.30) | Unknowable from public sources — Bannon's own design |
| Gackdaw's Bluesky account | API search for `gackdaw` / `UVWPRO` returned zero actors (he may be under a different handle) | Search by other handles if identified |
| CRITICAL! Ep 52 transcript | DONE — transcribed by this lane, findings in §3.12 | — |
| CRITICAL! Ep 1 (Oct 27, 2022) — early Neckbreaker mention + Casual Pro Wrestling + UVPW discussion | Untranscribed; audio URL in the RSS (`anchor.fm/.../59681450/...mp3`); episode notes warn of audio issues | Transcribe in a follow-up lane (also of interest to the Casual Pro Wrestling study) |
| The Feb 9, 2025 "Tala/Tallya" city-DB post | Purpose unknown (possibly Wrestdle hometown data) | Ask nothing — record as uncertain |

**Hard stops honored this lane:** Wayback Machine (bot-blocked, per UVPW_RESEARCH.md §D.1
— not retried); YouTube (429 on subtitle fetch — no further YouTube requests this task);
no sign-ins anywhere; no X login; no Discord joins; no contact with either dev.

---

## 7. Source index (new primary sources this lane)

| Source | Location / URL | Date |
|---|---|---|
| Masson Bluesky profile + posts | `bsky.app/profile/stevemasson.bsky.social` (API) | Dec 8, 2024; Feb 9, 2025; Mar 22, 2025 |
| Dec 2024 clip (Crossroads + chair) | `work/masson_bsky_20241208.mp4` (3.98 s, 118 frames) | Dec 8, 2024 |
| Mar 2025 Spike clip | `work/masson_bsky_20250322_spike.mp4` (9.96 s, 297 frames) | Mar 22, 2025 |
| Neckbreaker Steam trailer | `work/neckbreaker_trailer.mp4` (44.9 s, HLS via Steam CDN) | Jul 2024 (uploaded) |
| Neckbreaker Steam screenshots (9) | `work/screenshots/ss01–ss09.jpg` | Jul 2024 |
| Steam appdetails | `store.steampowered.com/api/appdetails?appids=3083730` | Fetched 2026-11-19 |
| Movement exclusive interview | `work/dAWE04_interview.txt` (captions from `dAWE04_w4iY`) | Jan 2022 |
| CRITICAL! Ep 52 | `work/crit52_transcript.txt` (transcribed by this lane) | Jul 21, 2024 |
| DailyDDT preview | `dailyddt.com/2021/09/24/ultra-violence-video-game-preview/` | Sep 24, 2021 |
| Fightful update | `fightful.com/wrestling/ultra-violence-wrestling-game-developer-provides-update-game/` | Sep 20, 2020 |
| All sibling-lane transcripts + tweet JSONs | `~/workspace/uvpw-reverse-engineering/sources/` | 2020–2026 (re-mined 2026-11-19) |

**Workdir:** `~/workspace/bannon-verify-and-complete/lanes/study-s1/work/` (videos,
frames, contact sheets, debug crops, transcripts, audio).
