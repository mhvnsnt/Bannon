# Bannon — systems / physics / mechanics to pull in

- Repo: `mhvnsnt/Bannon` (private), head `eb352e4` (PR #357, 2026-11-22)
- Date: 2026-11-22
- Method: public web search + GitHub read tools only. No code changed, no downloads made, no purchases.
- Owner direction: pull in ALL the free stuff that fits Bannon, plus anything about systems / physics / mechanics that gets Bannon closer to Ultraviolence Pro Wrestling, Steve Masson's Neckbreaker: Visceral Pro Wrestling, and Casual Pro Wrestling. Paid stuff goes on a separate one-time watchlist — see `bannon-paid-mods-watchlist.md`. Do not keep checking the paid list.
- Honest status labels: **in Bannon already** / **free, pullable** / **free, design-only (no code to pull)** / **unreleased / closed — design reference only** / **not found**.

## 0. Name confusion — read this first

The owner said "Ultraviolence Pro Wrestling". That name conflates **two different games**. Do not treat them as one.

### 0A. Ultra Violence — Gackdaw (deathmatch game, unreleased)

- What it is: a wrestling game crossed with Mortal Kombat, built around American deathmatches, backyard wrestling and bloodshed. Creator @Gackdaw, 14 years in games, Arkham team.
- Sources: https://dailyddt.com/2021/09/24/ultra-violence-video-game-preview/ and https://www.fightful.com/wrestling/ultra-violence-wrestling-game-developer-provides-update-game/
- Defining systems:
  - **Create-A-Weapon** and **Create-A-Ring** — change rope sides individually: one side barbed wire, one side no ropes, one side light tubes.
  - **Ring destruction in layers** — tear up the mat to expose boards, remove boards to expose barbed-wire netting.
  - **Six table scaffoldings**, weapons crowds throw to you, exposed ring floors.
  - 1v1 only at first (tag / handicap / fatal 4-way deliberately cut to finish the game), small roster 8–16, wrestlers from different eras: G-Raver, Ruckus, Lou King Sharp, Akira the Death Samurai, John Wayne Murdoch, Reed Bentley.
  - Reversal meter, Tony Hawk-style scoring linking moves and taunts, real grapple moves (not just weapon melee).
  - No crowdfunding, no publisher, no confirmed release date (as of the 2020–2021 coverage).
- Pullable today: **nothing as code** — no released game, no open source, no mod files found. Design-only.

### 0B. Ultra Pro Wrestling (UPW) — HyperFocus Games, Sam Vallely (AKI successor, unreleased)

- What it is: a spiritual successor to the AKI N64 games (Virtual Pro Wrestling → No Mercy). Not a deathmatch game.
- Sources: https://www.kickstarter.com/projects/hyperfocusgames/ultra-pro-wrestling-video-game/description?lang=de , https://ultraprowrestling.com/faqs , https://gamefaqs.gamespot.com/boards/394592-ultra-pro-wrestling/80468131?page=2
- Defining systems:
  - **AKI grappling engine ("Ultra Wrestling Engine")** — simple direction + button controls, easy to pick up, rewards timing; **no in-match cinematics** — the player executes every move in a sequence, the game never takes over.
  - **185 moves shown** — 184 direct remakes of AKI moves + 1 new DLC-character move; 184 front-grapple moves animated in one update alone. Weight, movement, timing and impact are the stated hard part.
  - **Kickout / submission by button-mashing**, representing the struggle — not timing mini-games.
  - Multiple ring types, match types, weapons and rules; 1v1, triple-threat, tag, tornado-tag at launch; up to 10 in the ring at once.
  - Create-A-Wrestler / promotions / events / belts / stables; entrances, pyro, highlight reels; Legacy Career spanning 1980s–modern, choices and injuries affect the story; territories US / UK / Japan / Mexico / Canada.
  - Kickstarter Feb 2023: £17,000 target, finished £61,801 (~$83,000).
  - **Status: no released game, no playable demo** as of the 2026 reporting; Early Access targeted Nov 2026–Jan 2027, explicitly not an official date; Patreon still accepting subscriptions.
  - Caution, from https://insider-gaming.com/problems-behind-ultra-pro-wrestling/ : reporting that animations were extracted from old wrestling games (5,787 animations claimed, processed via emulator/memory addresses) to build a commercial product. That is a **do-not-copy** flag for Bannon: Bannon's own 2K26 decode is from files the owner holds and an MIT decoder (AnimIT); do not lift UPW's extracted AKI animations.
- Pullable today: **nothing as code** — no released game, no open source. Design-only, plus one overlap Bannon already has: AKI/VPW move work lives in western-heart (VPW2 English, 634 strings, 2026-11-22) and in Bannon's move pipeline — do not duplicate that work here.

## 1. Neckbreaker: Visceral Pro Wrestling — Steve Masson

- Steam: https://store.steampowered.com/app/3083730/Neckbreaker_Visceral_Pro_Wrestling/?snr=1_7_7_230_150_7483
- Status: **to be announced, not yet available on Steam** (GameFAQs product ID 3083730, Steam). No price found. Do not claim it is playable or free.
- Defining systems, from the Steam page:
  - **Physics-driven, active-ragdoll engine** — "the active physics system affects every grapple, slam and strike leaving no two impacts the same."
  - Smash opponents into turnbuckles, get tangled up in ring ropes, dive from a 20-foot balcony, use the environment.
  - Deep grappling & strikes; **overexertion** — power through with extra strength, or feel it as you struggle to lift an opponent.
  - **Crowd momentum** — feed off crowd energy to build momentum for the 1-2-3.
  - Career (rookie to hall-of-fame), booker mode, sandbox mode, knockout / round-robin tournaments, fully customisable match types, split-screen PvP.
  - Creation suite for fighters; **choose between a four- or six-sided ring**; personalise arena colours / decorations.
  - Weapons: smash through tables, explode a light tube, dive from a 20 ft ladder, baseball bats, folding chairs, barbed wire, household items. Blood splatter / staining.
- Pullable today: **nothing as code** — unreleased, closed commercial game. Design-only.
- What maps directly onto Bannon (all already started — see §4):
  - Active ragdoll → Bannon's euphoria-style active ragdoll, Phase 4 research (see §4).
  - Overexertion / struggle to lift → Bannon PR #118 "overexertion" item, and `calculateDynamicPhysicsState` / poise-driven motors.
  - Crowd momentum → Bannon `crowdReaction` on big impacts (extend: momentum meter fed by crowd pop).
  - 4- vs 6-sided ring choice → Bannon six-sided ring work (see mods plan; `assets/reference/modhunt/glb/rings/build_sixsided_ring.py` already exists).
  - 20 ft balcony dive / environment use → Bannon dive tiers (PR #118) and velocity-clipped dives.

## 2. Casual Pro Wrestling (CPW)

- Steam: https://store.steampowered.com/app/1521100/?snr=1_5_9__205
- Status: **Early Access, solo developer, ~6 years building from scratch**. Windows + Linux, Steam Deck. No price verified in the sources read — do not quote one.
- Defining systems, from the Steam page and dev blog https://store.steampowered.com/news/posts/?feed=steam_community_announcements&enddate=1650730359 :
  - **Ragdoll wrestlers + physics weapons.** Weapons not being carried are handled by the physics simulation — slammed / thrown ragdolls fully interact with them. Many weapons break: tables, and weaker weapons like brooms fall apart after limited punishment. At match end, broken weapon parts stick around.
  - **Weapon interaction verbs:** pick up and strike, **throw** a weapon (opponent can catch), **place / arrange furniture** — set up a table to lay an opponent on, set a chair so a suplex seats the opponent upside-down on it. Weapons found standing around the arena and under the ring. No ladders yet at the time of that dev blog.
  - **Stats and weight matter:** smaller wrestlers faster, jump further; **moves can be botched** trying to lift too heavy an opponent, or fail from lack of skill / stamina.
  - Standard actions: striking, grappling, running, climbing the ring, weaponry, stunts off places. Win conditions: pinfalls, submission, DQ, count-out, over-the-top-rope elimination. Entry modes (elimination / every X seconds).
  - **Four- and six-sided ring.** Create-A-Wrestler with combinatorial attires. Still a sandbox in Early Access — no championship / career / booking modes yet, small move set, no finishers yet (compensated, per Steam, by ragdoll physics + stat-affected execution).
- Pullable today: **nothing as code** — closed commercial game. Design-only.
- **Conflict to flag to the owner:** Bannon's `docs/physics-pullin/README.md` records that full active ragdoll was **REJECTED** for Bannon per the CPW study ("controls... extremely clunky"), and Bannon's validated model is classical animation + ragdoll at incapacitation. CPW and Neckbreaker both *use* ragdoll as the core feel. If the owner wants Bannon closer to CPW/Neckbreaker, that rejection needs revisiting as an owner decision — do not silently reverse it.
- What maps directly onto Bannon:
  - Breakable / placeable / throwable weapons → Bannon PR #118 (tables, Create-A-Weapon, light tubes) + weapon mods below.
  - Botched lifts by weight/skill/stamina → Bannon overexertion + DI-06 victim resistance.
  - Ragdoll-on-throw interacting with loose weapons → Rapier loose-weapon bodies (see §3).

## 3. Free systems / physics / mechanics that ARE pullable today

### 3A. Physics engines (free, open source)

| Engine | License (verified) | Source | Bannon status | Pull-in step |
|---|---|---|---|---|
| **Rapier** 3D, Rust + WASM/JS | Apache-2.0 | https://github.com/dimforge/rapier , https://rapier.rs/ , https://www.rapier.rs/docs/ | **Already in Bannon, pinned at 0.14.0 (DI-04).** npm latest is 0.21.0 (2026-09-25, `@dimforge/rapier3d`). | **Do NOT bump.** Physics-pullin lane explicitly: "NO version bump — DI-04 pins 0.14.0." What *is* pullable: Rapier features Bannon does not yet use — soft bodies (ropes/cloth/deformable solids), snapshotting, cross-platform determinism, joint constraints for ragdolls. File: `docs/physics-pullin/README.md`. |
| **Jolt Physics** 5.7.0 | MIT | Native lane already vendoring (325M, `bannon-verify-and-complete`, `lanes/industry-pull`) | **Native lane owns it.** Not for the web build. | Do not duplicate on web. Native/UE side only. |
| **cannon-es** | MIT | JS 3D physics, last push 2024-01-06 (per comparison table) | Not in Bannon | Not recommended — superseded by Rapier. Study only. |
| **MuJoCo** | Apache-2.0 | WASM build exists | Not pulled | Rejected in physics-pullin: second engine serves no moves-standard need. |
| **Bullet / PhysX** | Bullet zlib; PhysX BSD 3-Clause (NVIDIA, open source — not closed, per physics-pullin correction) | Teardown docs in repo (`teardown-physx-havok.md`) | Teardown only | Articulations (reduced-coordinate ragdolls) noted for native/UE side. Nothing transfers directly to Rapier (no articulations). |
| **three-mesh-bvh** | MIT | Mesh-accurate hit location | Deferred | Mobile perf risk; joint-distance hits already work. Revisit only with a phone perf budget. |

### 3B. Game-feel laws already pulled into Bannon — do NOT re-pull

From `docs/physics-pullin/README.md` (branch `muse/web-upgrade-physicspull`, 2026-11-19, `BANNON_GAMEFEEL` brick, 43-check smoke test):

- **Trauma-based camera shake (Eiserloh, GDC):** trauma 0..1, hits add, linear decay 1.2/s, visible shake = trauma², smooth-noise offsets. Measured 33× smoother than old white noise (mean frame jump 0.0126 vs 0.4189).
- **Hit-stop law:** `min(12, 2 + damage×slope + finisher?4 + ko?3)` frames (jab 2–3f, medium 4–6f, heavy 8–12f, killing blow 12–20f + slow-mo; SF6 Drive Impact 12f reference).
- **One impact router:** `routeImpact(damage, impactVelMs, finisher, koBlow)` — hit-stop + trauma + crowd pop from one event.
- **DI-06 victim resistance:** fresh victim → 0.70× slam arc, gassed → 1.0×.
- **Slow-mo finisher-KO:** timeScale 0.08 instead of hard freeze.
- Already present before that lane: `triggerHitStop`, `camShake`, squash & stretch, `poseFlinch` / `visceralImpact`, per-joint under-damped springs + `kickWobble`, Rapier grapple joints (`BPHYS.linkGrab`, `stepGrapple`, `launchSlam`), `physStrike`, two-bone analytic IK + vendored `CCDIKSolver` (MIT) + `BANNON_GRIPIK`, exhaustion motors, `BIOMECH_LIMITS` (v72), Tekken-style juggle, `BANNON_CLOTH` / `BANNON_ROPES`, 5-stage getup + 0.55s invuln, `crowdReaction`, `traumaBuffer`.

### 3C. Euphoria / Endorphin / active ragdoll — in Bannon, layer don't replace

- Doc: `docs/rig-mechanics/EUPHORIA_ENDORPHIN_RESEARCH.md` (Phase 4, 2026-11-20). Owner order: get Euphoria/Endorphin-type mechanics wired up to Bannon's hand-tooled prototypes. Correction recorded in the doc: **LAYER, DON'T REPLACE** the commercial/industry-standard layer onto Bannon's prototypes.
- Owed after wave 3 (2026-11-22): euphoria-style active ragdoll on the 2K26 base, paired moves aligned by `J_Opponent`, engine attack timing from the clip.
- Pull-in step: finish the Phase 4 layering (active ragdoll on incapacitation / throw arcs / sell), do not replace the classical-animation core unless the owner explicitly reverses the CPW-study rejection in §2.

### 3D. Wrestling Empire / MDickie systems — free, already in progress in Bannon

- **WECCL** (Wrestling Empire Custom Content Loader, IngoHHacks): https://github.com/ingohhacks/weccl/blob/HEAD/README.md — free, not officially supported by MDickie, needs BepInEx 5.4.21, Steam Workshop or manual `WECCL.dll` → `BepInEx/plugins`. MDickie donated €1,000 twice to the project.
- **Steam Workshop (free) systems worth porting as design, not code** (C# Unity mods — they do not drop into Bannon's JS/UE code; port the *rule*): https://steamcommunity.com/sharedfiles/filedetails/?id=3039296137 (collection) and https://steamcommunity.com/sharedfiles/filedetails/?id=2944824401 (modding guide)
  - Ladder Match (2–6 person, exhibition + GM + career)
  - Violent Entrances (attacks/grapples during entrances)
  - Count Out Correctly (count resets when a new wrestler leaves the ring)
  - Increased Fall Damage (height-based extra damage)
  - More Injuries (throwing someone out of the ring can injure them)
  - Hell in a Cell, More Ring Sizes (20%–165%), Time Bomb (explosions, new match preset)
  - Career/Booker Winrate Tracker, Career Match Ratings, Entrance Videos, Promo Generator (needs WECCL), Free Camera, Increased Character Limit (100 → 999)
- Bannon status: `docs/MDICKIE_BASES.md` (MDickie base bodies as an attire layer), `docs/MDICKIE_UE_MAP.md`, `docs/MDICKIE_STEAM_EXTRACTION.md`, open PR #140 (W3b Wrestling Empire match engine, decompile + wiring, stacked on #120). Do not re-do that lane's work — build on it.
- Pull-in step: port the *rules* above into Bannon's match engine as toggles (ladder match, count-out rule, fall-damage scaling, injury chance), one PR per rule, proved on phone.

### 3E. Free 2K26 mods (content, not systems) — pullable today, with gates

See also the mods plan (`bannon-2k26-mods-pull-in.md`, in progress). Verified free items:

| Item | What it is | Source | Gate / status |
|---|---|---|---|
| GOLDENMODDERS Weapons/Moves Pack | 4 new weapons + 1 casket-match replacement (chair bundle with/without Legos, chairs + boards with lighttubes, barbed-wire trampoline, barbed-wire casket) + 20 new moves (Military Press GTS, Chaos Theory Backbreaker, Saiba Express, Total Karnage, Remigiri, Rainmaker) by Armitage x WildJumbo2K | https://www.patreon.com/WildJumbo2K/posts/golden-modders-174118541 | **Free post on Patreon** (2026-11-02). Download is a Patreon attachment — account may be needed to download, no payment. |
| DUST Weapons Pack (SMashZ) | Unreal Table, Dominik's Hammer, Flash Grenade, Attitude Era Ladder | https://www.patreon.com/smashz/posts/dust-weapons-wwe-161366364 | **Free post on Patreon.** Attachment download. |
| Six-sided ring mod (AAA / IMPACT) | Fully functional six-sided ring in 2K26, shown Oct 14–15, shared on X by Titavius | No direct download URL found in search results — Facebook/Instagram reels only | **Download URL not found.** Do not claim it is downloaded. Next step: find the prowrestlingmods.io file page / Titavius Patreon link. Bannon already has its own six-sided builder: `assets/reference/modhunt/glb/rings/build_sixsided_ring.py`. |
| HADY v1 Global Release | 200+ superstars, 95 arenas, 4 menus, 4 referees, 45 hacked moves, 100+ port moves, WrestleMania 42 both nights, arenas 1998–2026 | https://www.youtube.com/watch?v=9NZymFC4q1E | Download in pinned comment — **not verified** as a direct link. YouTube-gated. |
| Chainsaw Gnarly weapons | Thumbtack chair, spiked 2×4, thumbtack bat, loose thumbtacks, wooden skewers, usable guardrail/barricade | Via creator's Twitter/Patreon (per Facebook reel https://www.facebook.com/reel/1673190140414285/) | **Direct URL not found.** Creator channel is the next step. |
| Community Creations (2K26 in-game) | Custom superstars, arenas, championships, shows — free, in-game on PC (Steam pool only) | In-game: Online → Community Creations | Free, no installer. PC only. |
| ProWrestlingMods.io mods | Most mods on the site are free | https://www.operationsports.com/how-to-download-mods-in-wwe-2k26/ | **Free files, paid installer gate:** Tribute / CakeView installers need Patreon (see paid watchlist). Account + Steam login needed. |

### 3F. Free tools / libraries already in Bannon — do not re-pull

- **AnimIT K26 decoder** (MIT, isMrSUL/AnimIT) — vendored in `tools/2k26-clips-animit/K26Decode/`; the only known full 2K26 keyframe decoder. 169 clips decoded, 97 landed.
- **CCDIKSolver** (MIT) — vendored, IK.
- **meshopt** via `tools/assets/optimize_gltf.cjs --mode=simplify` — decimation for GLBs.

## 4. What Bannon already has vs the three target games — gap map

| System | Neckbreaker | Casual Pro Wrestling | Ultra Violence / UPW | Bannon today |
|---|---|---|---|---|
| Active ragdoll | Core | Core (ragdoll wrestlers) | — / AKI animation core | Classical animation + ragdoll at incapacitation; euphoria-style layer in Phase 4 research, owed after wave 3 |
| Physics weapons, breakable | Tables, light tube, ladder dive | Breakable tables/brooms, stackable tables, throw/place | Create-A-Weapon, light-tube ropes, barbed wire | PR #118 open (light tubes, tables, Create-A-Weapon); weapon mods above not yet wired in |
| 4- vs 6-sided ring | Yes, choosable | Yes, both | Create-A-Ring (per-side ropes) | Six-sided builder exists in repo, not wired into creator; 4-sided is default |
| Overexertion / botched lift | Struggle to lift | Botched lift by weight/skill/stamina | — | PR #118 overexertion item; DI-06 victim resistance; poise motors |
| Crowd momentum | Feed off crowd | — | Crowd throws weapons (UV) | `crowdReaction` on big impacts; no momentum meter yet |
| Ring destruction | — | — | Tear mat → boards → barbed-wire netting | Not in Bannon — new system, see §5 |
| No-cinematic moves | — | — | UPW: no in-match cinematics, player executes each move | Bannon: moves play with physics (PR #130 M5 move-execution seam, open) — same principle, different engine |
| Career / booker / sandbox | All three | Sandbox only (so far) | UPW Legacy Career | Bannon: OTTR story graph (6-book), booker mode in Neckbreaker sense is an owner goal — not yet built |

## 5. Pull-in order (free first)

1. **Finish what is already open, before adding new systems:** PR #118 (light tubes, rope tangle, Create-A-Ring, crowd throws, tables, dive tiers, Create-A-Weapon, overexertion), PR #130 (M5 move-execution seam), PR #144 (S5 physics wire-up), PR #140 (Wrestling Empire match engine), PR #123 (UVPW reverse-engineering wire-up). These already cover most of the Neckbreaker/CPW/UV surface.
2. **Weapons, free packs first:** GOLDENMODDERS + DUST (free Patreon attachments) → convert to Bannon weapon GLBs / physics bodies, wire throw / place / break (CPW verbs). One PR per pack.
3. **Six-sided ring in the creator:** wire the existing `build_sixsided_ring.py` output into the arena creator as a ring-type choice (4 vs 6, per Neckbreaker/CPW), with ropes/turnbuckles/collision/camera for 6 sides. Do not wait for the 2K26 six-sided mod download — use Bannon's own builder, swap in the mod mesh if/when its download is found.
4. **Breakable / placeable weapons system:** loose weapons as Rapier bodies, break thresholds (brooms < tables < chairs), debris persists to end of match (CPW rule), furniture placement (table set-up, chair seat suplex).
5. **Ring destruction (Ultra Violence):** mat tear → boards → barbed-wire netting, as a Create-A-Ring option. New system — needs a design doc first, not a blind pull.
6. **Crowd momentum meter:** crowd pop feeds momentum; momentum gates finishers / kickout strength (Neckbreaker rule).
7. **Botched-lift rule:** weight + skill + stamina check on lifts; fail = botch animation + stamina cost (CPW rule).
8. **Euphoria layer:** finish Phase 4 layering on the 2K26 base; revisit the active-ragdoll rejection only on owner say-so (see §2 conflict).

## 6. What NOT to pull

- Do not bump Rapier off 0.14.0 (DI-04).
- Do not add Jolt / MuJoCo / Bullet to the web build.
- Do not lift UPW's extracted AKI animations (see §0B caution).
- Do not copy Neckbreaker / CPW / Ultra Violence game code — none of it is open source; only the *design laws* above are pullable.
- Do not pay for anything from this file — paid items live in `bannon-paid-mods-watchlist.md`, one-time list, no recurring checks.
