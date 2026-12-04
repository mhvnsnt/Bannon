# Bannon — Diving finishers from everywhere, wired like the old games

- Date: 2026-11-22
- Owner, 2026-11-22: "I want to be able to swanton off of a ladder and swanton someone through a table or swanton off of the turnbuckle or off the middle rope, do a dive off the top or the middle rope as a finisher or do a dive through a springboard. Pretty much I don't want it to default me to a default thing when I'm trying to do a finisher to somebody through a table or off a ladder through a table or to somebody off a ladder or off the elimination chamber or off the top of a cage you know what I mean so all of that stuff you need to be able to do your finisher from it into people just like how the old games used to and anything else I didn't name also and all of the caveats that people want back in like all that shit needs to get in."
- Rule throughout: **never default to a generic move when a finisher is triggered.** If there is no finisher slot, no finisher stock, or no decoded clip for that spot, the trigger refuses — hold / prompt / cancel — and never plays a generic dive.
- Sources: [bannon-removed-features.md](sandbox://workspace/bannon-removed-features.md) (master, ~69 features), [bannon-removed-features-ladder-cage.md](sandbox://workspace/bannon-removed-features-ladder-cage.md), [bannon-weapons-cages-matchtypes-menus.md](sandbox://workspace/bannon-weapons-cages-matchtypes-menus.md), [bannon-matchtypes-expanded-wiring.md](sandbox://workspace/bannon-matchtypes-expanded-wiring.md), plus three lanes run for this task:
  - Clips: [bannon-diving-finishers-clips.md](sandbox://workspace/bannon-diving-finishers-clips.md)
  - Engine brick: [bannon-wiring-diving-finishers/BANNON_DIVING_FINISHERS.html](sandbox://workspace/bannon-wiring-diving-finishers/BANNON_DIVING_FINISHERS.html) + [BANNON_DIVING_FINISHERS_SPEC.md](sandbox://workspace/bannon-wiring-diving-finishers/BANNON_DIVING_FINISHERS_SPEC.md)
  - Caveats: [bannon-diving-finishers-caveats.md](sandbox://workspace/bannon-diving-finishers-caveats.md)

## 0a. CORRECTION 2026-11-22 (owner) — cage-top / Chamber-pod finishers are NOT freely selectable in 2K

Owner, 2026-11-22: "Oh, really? You can still do any finisher off the cage? I don't believe that.
I feel like you can I think they only let you do I don't think they let you swanton off the cage
anymore, bro. Like I'm talking about like in a steel cage match or and even in a Hell in a Cell
you can only press the attack button and jump and it'll make you do a splash most of the time if
you do it off of the Hell in a Cell it'll be whatever move you selected as that button but if you
do it off the cage it makes you do a fucking body splash just like if you do it off the
elimination chamber pod it makes you do a body splash so we need the freedom to be able to do
the finisher if you want."

The owner is right, and the earlier record in this file and in `bannon-removed-features.md`
("finishers off the cage were NEVER removed") was wrong as stated. Corrected:

- **Steel cage top:** 2K forces a generic body splash on the attack button. You do NOT get to
  pick your finisher, you do NOT get a Swanton. (2K17 skill "Steel Cage Daredevil" is a diving
  attack gated by Top Rope Diver skill, not a finisher slot; 2K19 controls list no finisher
  button for a cage-top dive.)
- **Elimination Chamber pod / chamber top:** same — a generic body splash / diving attack on
  the attack button (2K19 controls: "Dive From Chamber" and "Dive From Pod" are X / Square, the
  attack button, not R2+X; 2K17 "Elimination Chamber Daredevil" is a diving attack, not a
  finisher). No Swanton by choice.
- **HIAC cell top:** whatever move is on that attack button (2K19 controls: "Dive From Cell"
  is X / A, the attack button). The Ledge Finisher is a narrow per-wrestler R2+X prompt at the
  edge (certain wrestlers only, 2K24) — it is NOT free choice of your finisher.
- **What survived in 2K is the SPOT, not the freedom.** A dive / a finisher move can happen off
  the cell; a body splash can happen off the cage and the pod. What 2K does NOT give you is
  YOUR finisher, by choice, from those spots. That freedom is exactly what Bannon must wire —
  it is the point of this brick, not something 2K already gives you.

The brick, the spec, and `bannon-springboard-announce-table-finishers.md` now carry this
correction. Do not re-cite the old headline.

## 0. Headline — what is done, what is not live

- **Built (draft, not live):** the diving-finisher engine brick — 547 lines, `node --check` clean, headless harness passed — plus a 282-line wiring spec, a full clip search, and a 32-row caveats wiring table.
- **Live in Bannon today: 0 diving finishers.** Only the 2K26 ring kit (PR #351) and the chop clip 4662 (PR #353) are live. No diving-finisher clip is decoded yet, and no diving finisher is wired into a live match. Do not present any of this as playable.
- **The one real clip find:** two top-rope Coup De Grace (double foot stomp) clip sets are in hand, undecoded, inside mod-pack zips — the cheapest next decode (§3).
- **The biggest open search:** the 2K26 bank clip-name search (4,829 clips) has never actually been run — the manifests live in the repo only, not in the workspace. That search is the only route to ladder / cage / cell / Chamber-launch clips.

## 1. The core guarantee — never generic

`resolveFinisher()` in the brick routes to the attacker's **own finisher slot + decoded clip** for the launch spot. It refuses (`fallback:'none'`) in exactly three cases, and in all three the caller must hold / prompt / cancel — never play a generic dive:

1. Attacker has no finisher slot for this spot.
2. Attacker has no finisher stock left (when the engine supplies stocks).
3. No decoded clip ID for this finisher from this spot (`finisherClipId` null).

`genericDive()` is a separate, explicitly-called path for **non-finisher** dives (Ladder Daredevil, L4) and is never called from a finisher trigger. An archetype label (e.g. `swanton`) is not a clip. A null clip is a refusal, not a stand-in animation.

Catch-all ("anything else I didn't name also"): `resolveFinisher()` accepts an unregistered spot id anyway and routes it to the finisher, flagging `unregisteredSpot:true`, so the geometry/climb gap is visible. `registerLaunchSpot()` adds it properly. A finisher from an unregistered spot is never silently mapped onto the nearest named spot.

## 2. Launch spots — from where, into whom

12 spots in the brick registry. Geometry status per spot is recorded, not assumed:

| Spot | Geometry today | Climb | Through-table? |
|---|---|---|---|
| `ladder` | Extract-pending — ladder stock in bakedfiles bf01/02/03; TLC 2009 `.cak` | Ladder-climb (`BANNON_CAGES` tlc / `BANNON_MITB` shape; live climb blocked on multi-man) | Yes |
| `turnbuckle` | Live — ring kit (PR #351) | Turnbuckle-climb (engine; pending playMatch tick hook) | No |
| `top_rope` | Live — ring kit | Rope-climb | Yes — only when target is on/over a table at ringside |
| `middle_rope` | Live — ring kit | Rope-climb | Yes — same rule as top rope |
| `springboard` | Live — ring kit ropes; springboard state is engine-side | Springboard (run-up, no climb) | Yes — when target/table line up; gating pending `MatchCreatorTables` decode |
| `chamber_pod_top` | Extract-pending — Chamber `.cak` (Rev Free Pack, 532,799,912 B, profile slot 183) | Chamber-climb via `BANNON_CAGES.chamberPodOpen` | No |
| `chamber_top` | Extract-pending — same Chamber `.cak` | Chamber-climb (needs extracted Chamber GLB) | No |
| `cage_top` | Extract-pending — steel cage stock in bakedfiles, no file in hand | Cage-climb (fight-on-top; blocked on geometry + multi-man) | Yes — target on a table below (announce-table line, L8 family) |
| `cell_top` | Extract-pending — HIAC 2009 `.cak` (75,634,723 B, profile slot 905) | Cell-climb (fight-on-top; needs extracted cell GLB) | Yes — incl. through announce table (Ledge Finisher, L8) |
| `apron` | Live — ring kit apron | Apron-climb (superplex family, L14) | Yes — through a table if one is placed at ringside |
| `barricade` | Extracted — `barricade_modern_led.glb`, 10,537,400 B / 48,448 tris | Barricade-climb (engine; pending tick hook) | Yes — when a table is set between barricade and target |
| `ladder_bridge` | Extract-pending — ladder + ring geometry | Ladder-climb (bridge placement via ladder weapon entry) | No |

Heights are `null` on every spot — derived from the extracted GLB / live ring at load via `applyDecodedHeights()`, never hardcoded.

**Into whom:** `selectTarget()` picks the nearest grounded/down opponent first (horizontal distance only — vertical check is pending-decode); airborne only for catch-type archetypes (RKO, L17). No target = refuse, never dive into empty space.

**Through what:** `tableBreakCheck()` is a through-table **flag** only; the break threshold is pending-decode (`MatchCreatorTables.jsfb`). The table mesh in hand is `0005_table` (8,871,252 B `.mcd`, GLB verified). Announce-table dives use the announce-desk stock slot, still extract-pending.

**Phases:** `launch → airborne → impact → landing → pinPrompt`. Damage, self-damage, fall duration, impact frame, height, and pin window are all `null` — pending decode, not invented.

**Win hooks** (`afterDiveWinCheck` / `pinAfterDive`):
- Table match + through-table → **Win, `TableBreak`**, via `BANNON_MATCH_ENGINES.breakAttempt`.
- Finisher Match → counts via `finisherGate` (this dive *was* a finisher by construction).
- Any PinSubmission type (Singles, Chamber, HIAC, Cage, …) → pin prompt. A diving finisher earns a pin attempt; it does not itself end the match.
- LMS / KO / cage-escape / Chamber elimination → delegated to their own checks in `BANNON_MATCH_ENGINES`.

**Do not conflate:** diving finisher off the ladder (L2 — gone 2K22–24, **back in 2K25**, wire the 2K25 form) ≠ paired Ladder Finisher on the ladder (L3 — present 2K25, still in) ≠ non-finisher Ladder Daredevil dives (L4 — present 2K25, still in) ≠ ladder-climb/grab win (MITB briefcase — a different verb; grab wins the briefcase, the dive is the finisher). Break-Out Finisher (L6 — throw through the cage wall = instant cage win, last 2K20, never returned) is a **throw, different brick**, not wired in the diving brick.

## 3. Clips — what was found, what is missing

### 3.1 Hits (real clip names, verified in workspace files — nothing invented)

| Clip / move | Clip files | Source | Status |
|---|---|---|---|
| **Coup De Grace 2** — top-rope double foot stomp finisher | Clip #54889, 5 `.clip` files + `.move` + 5 Adefs | `bannon-mods/dexter-move-pack.zip` → `Debut Pack - South and Dex/Coup De Grace 2/` | **In hand, undecoded.** 2K26 `.clip`, AnimIT-decodable. Top-rope launch, not ladder. |
| **Rope Walk Coup De Grace** — top-rope walk + double foot stomp finisher | Clip #40944, 6 `.clip` files + `.move` + 6 defs | `bannon-mods/golden-modders-move-weapon-pack.zip` → `GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/` | **In hand, undecoded.** Top-rope launch, not ladder. |
| **Standing Shooting Star Kamigoye** — Shooting Star Press variant | Clip #55256, 9 `.clip` files + `.move` | Dexter pack → `Standing Shooting Star Kamigoye/` | **In hand, undecoded.** Standing launch, not top-rope. |
| **Stinger Splash – Butterfly Suplex** — corner running splash + suplex | Clip #55257, 4 `.clip` files + `.move` | Dexter pack → `Stinger Splash - Butterfly Suplex/` | **In hand, undecoded.** Turnbuckle/corner splash, not a top-rope dive. |
| **Middle Rope Bomaye** — middle-rope dive finisher | **No `.clip` files.** Only `.move` + defs | Golden pack → `Manual Install/Middle Rope Bomaye/` | **NOT in hand as a clip.** Defs only — do not count it. |
| VPW2 / AKI dive names + IDs | Frog Splash 0x2FED, Shooting Star Press 0x2FE3, Moonsault Press 0x2FDE, Superplex 0x2C25 + 20 top-rope grapple variants, full springboard set 0x30D9–0x30E2 | `bannon-sdks/aki/vpw2-decomp/asm/data_000/editmoveid.s` (2,622 lines) | Names + IDs in hand; clips exist only as NPY in the repo pipeline (PR #128 open, unmerged; conversion + retarget owed). |

### 3.2 Missing — launch spot × finisher (no clip in hand for each)

- **Ladder top:** Frog Splash, Swanton Bomb, Super Stomp (as a ladder launch — Coup De Grace clips exist but are top-rope launches), RKO, Shooting Star / Moonsault / 450, any finisher through a table below — **all MISSING**. No "Swanton" clip/name in any searched source. No RKO clip/name anywhere.
- **Turnbuckle / top rope:** Swanton Bomb **MISSING**; RKO **MISSING**; Frog Splash **PARTIAL (repo pipeline only, VPW2 0x2FED)**; Super Stomp **IN HAND, undecoded** (Coup De Grace #54889 + #40944 — the closest thing to a finished diving finisher in the workspace); Shooting Star **PARTIAL** (standing #55256 in hand undecoded; VPW2 0x2FE3 repo pipeline); Moonsault / 450 **PARTIAL (repo pipeline only)** — no 450 Splash anywhere, no 2K26 clip in hand; Superplex incl. apron/outside superplex through a table **PARTIAL (repo pipeline only, VPW2 0x2C25 + 20 variants)** — landed 97 include regular suplexes (4022/11752/15409), not superplex.
- **Middle rope:** Bomaye / any middle-rope finisher — **MISSING as a clip** (defs-only).
- **Springboard:** any finisher — **MISSING in 2K26/mod packs** (VPW2 springboard IDs only, repo pipeline).
- **Cage top / steel cage:** finisher throw / dive / push-off — **MISSING**. Cage-top finisher throw is unverified beyond 2K20 (L10) — a flagged gap, not a proven removal.
- **HIAC cell roof:** finisher / throw off cell incl. through announce table — **MISSING** (no cell-top clip; HIAC `.cak` unextracted, geometry only, no moves).
- **HIAC cell wall:** Break-Out / Escape Artist (throw through wall = win) — **MISSING** (no 2K19/2K20 files in hand).
- **Elimination Chamber:** Pod People (spear through pod) / dive off pod — **MISSING** (no pod clip; Chamber `.cak` unextracted, OG zip dead HTML).
- **WarGames cage:** dive / throw-off to win — **MISSING** (registry only).
- **Into people (ringside):** top-rope plancha / tope / dive to floor — **PARTIAL (repo pipeline only, VPW2 0x308A/0x309D/0x3090/0x3094…)**; no 2K26 ringside-dive clip in hand.
- **Through table:** any diving finisher through announce/regular table — **MISSING** (no paired dive + table-break clip; table GLB in hand only).

The 97 landed 2K26 clips contain no dive / ladder / cage clip by name/number in the partial list quoted in workspace docs (chop 4662 is the only live clip; powerbombs / suplexes / clotheslines / chokeslams only). Caveat: the full 26-motion list lives in the repo, not the workspace — a partial-list check, not proof zero dive clips sit among the 97.

**The 2K26 bank search could not be run from this workspace.** The manifests (`selection-all-verified.json`, `clip-catalog.json`, `animit-clip-map.json`, `animit-move-map.json`, `move-clip-linkage.json`, `k26-clip-roles.json`, etc.) live in the Bannon repo under `assets/moves/2k26/` only; a workspace-wide filename search found no local copy, and no `.clip`/`.move` file exists in the workspace outside `bannon-mods/`. The 4,829-clip bank (4,779 undecoded) remains unsearched for these names; that search must run on the repo/VM.

### 3.3 Cheapest next decode step

1. **Decode the two Coup De Grace `.clip` sets first** — Dexter #54889 (5 clips) + Golden #40944 (6 clips), 11 files total, 2K26-format, with the already-vendored AnimIT K26 decoder (`tools/2k26-clips-animit/`, same pipeline as the 97 landed clips). No new tooling, no purchase, no acquisition, files are tens of KB. Land as `<clip_hash>.json` in `assets/moves/2k26/clips-animit/` alongside the 97, then wire ONE through `BANNON_K26` / the move-execution seam (PR #130, open) as the first real top-rope finisher — this is what turns procedural `poseDive` into a real clip and proves the dive-finisher path end to end. Then, same batch: Standing Shooting Star #55256 (9 clips) + Stinger Splash #55257 (4 clips).
2. **Run the actual bank name search where the manifests live** (repo/VM): grep `selection-all-verified.json` (+ `clip-catalog.json` / `animit-clip-map.json`) for `Ladder*`, `Cage*`, `Cell*`, `Chamber*`, `OMG*`, `Dive*`, `Superplex*`, `Bridge*`, `Swanton*`, `Frog*`, `Springboard*`, `Turnbuckle*`, `TopRope*`, `RKO*`, `Splash*`, `Stomp*` across all 4,829 records; decode hits with `pull-animit-*.sh`. Only route to ladder/cage/cell/chamber-launch clips.
3. **VPW2 dives second, not first.** After PR #128 merges (Mars review), convert the NPY clips for Frog Splash 0x2FED, Shooting Star Press 0x2FE3, Moonsault Press 0x2FDE, Superplex 0x2C25 + top-rope grapple variants, and the springboard set 0x30D9–0x30E2, retarget VPW2 skeleton → Bannon rig, use the already-verified receiver (P2) clips. Do not start the conversion before the merge lands.
4. **Do NOT do:** buy/acquire 2K19/2K20/2K25 files yet (owner's own copies only, separate acquisition); re-attempt the dead OG Chamber zip; treat Middle Rope Bomaye as in hand (defs-only); treat registry entries (`mitb_ladder`, `steel_cage`, `hiac`) as clips — they are simulated match-type rows with no animation behind them.

## 4. Caveats — all the stuff people want back (32 items)

Full wiring table: [bannon-diving-finishers-caveats.md](sandbox://workspace/bannon-diving-finishers-caveats.md). Each row: last game, status, source in hand or not, exact next wiring step, engine/brick it hooks into. No last-game dates or file paths invented; unverified items flagged.

**Counts: 32 items planned, 0 live; 11 blocked primarily on clips/decodes/acquisition; 21 build-only.**

| # | Item | Last game | Status | Blocker |
|---|---|---|---|---|
| 1 | Diving finisher off a ladder, 2K25 form (Frog Splash / Swanton / Super Stomp / RKO off ladder, incl. through a table) | 2K20, gap 2K22–24, **RETURNED 2K25** | RETURNED | **Clips/decodes** |
| 2 | Break-Out Finisher (throw opp. through steel-cage wall = instant cage win, 2 finishers) | 2K20 | REMOVED, never returned as a finisher | **Clips/decodes** |
| 3 | OMG Moments system (label, Skills/Abilities assignment, finisher-cost gate; 37 OMGs in 2K20) | 2K20 | REMOVED as system | Build-only (gating layer rebuild) |
| 4 | Backstage OMG Moments (Locker Powerbomb, Office Table Powerbomb/DDT, Breaker Box Spear, TV Monitor Spear, Car Finisher, Triple Powerbomb, King of Swing…) | 2K20 | REMOVED | Build-only (rebuild on 2K22+ backstage) |
| 5 | Steel Cage Superplex / "Cell Breaker" OMG | 2K18 | REMOVED | Build-only |
| 6 | Reversal stocks (+ Major Reversal costs 2) | 2K20 | REMOVED | Build-only (2K16 recomp, as an option) |
| 7 | Limb targeting (aimed grapples: head/arms/legs) | 2K20 as dedicated input | REDUCED / probably removed — survival in 2K22+ **UNVERIFIED** | Build-only (live check first) |
| 8 | Buff Abilities — Speed / Adrenaline / Tank | 2K20 | REMOVED (buffs only; taunts still in) | Build-only — **Adrenaline first, it gates lifting / deadlift alley-oop** |
| 9 | Body-part damage HUD (coloured body diagram) | SvR 2009 | REMOVED | Build-only (rebuild, no source) |
| 10 | Crawl-to-ropes in submissions | 2K14 functional; crawl-pin anims last 2K20 | Depth REMOVED | Build-only (2K14 recomp) |
| 11 | Chase submission + timed pin minigames **as defaults** | 2K20 as defaults (both survive as options) | REDUCED to option | Build-only (2K16 recomp, offer both as defaults) |
| 12 | Free-form double-teams + team OMGs (Unicorn Stampede, Shield Triple Powerbomb) | 2K20 | REDUCED | **Clips/decodes** |
| 13 | Weapon grapples / weapon finishers (chair-on-head grapples, Conchairto) | **UNVERIFIED — do not pin a year** | REMOVED, last game unknown | **Clips/decodes** |
| 14 | Buried Alive | SvR 2008 full; Showcase-only 2K16 | STILL REMOVED | **Source acquisition** |
| 15 | Championship Scramble | WWE '13 | STILL REMOVED | **Source acquisition** |
| 16 | First Blood | 2K14 via Match Creator | STILL REMOVED | Build-only (blood attribution → win check) |
| 17 | Lumberjack | SvR era; absent since ≥2K16 | STILL REMOVED (exact last year **UNVERIFIED**) | **Source acquisition** |
| 18 | Slobber Knocker (survival, one health bar) | 2K14 | STILL REMOVED | Build-only (2K14 recomp + Gauntlet entry-queue) |
| 19 | Road To WrestleMania structure → fold into Story Mode | WWE '12 | STILL REMOVED as separate mode | Build-only |
| 20 | Showcase older formats (Attitude Era / 30 Years / Defeat The Streak) | WWE '13 / 2K14 | Formats STILL REMOVED | **Source acquisition** |
| 21 | Create-A-Story / Story Designer | 2K14 | STILL REMOVED | Build-only (167 `UNI_Action` registry) |
| 22 | Create-A-Finisher | 2K14 (best-supported; one source says 2K20 — do not cite 2K20) | STILL REMOVED | Build-only (clip-library dependent) |
| 23 | Original GM Mode depth | SvR 2008 | PARTIAL — MyGM present, depth STILL REMOVED | **Decodes** (`GMMode/` tables) |
| 24 | MyCareer depth (free-roam hub, morality, own-name, 15-year sim) | 2K18 | STILL REMOVED | **Source / verification** |
| 25 | 2K Towers | 2K20 | STILL REMOVED | Build-only (MyFaction Towers format) |
| 26 | Universe depth (show intros, draft, match interference, momentum choice) | Intros absent 2K24–25; draft cut 2K18; interference cut 2K15 | PARTIAL | Build-only (Bannon-original rebuild) |
| 27 | Create-A-Titantron | WWE '13 | STILL REMOVED as creator | Build-only |
| 28 | Custom music / custom soundtracks | 2K14 | STILL REMOVED officially (PC `.pck`/`.wem` swap only) | Build-only (own music import) |
| 29 | Commentary depth (era teams, 3-man booth, JR/Lawler) | 2K16 | STILL REMOVED | Build-only (audio-bank inventory first) |
| 30 | Match Creator (full custom-rules builder) | 2K14 | STILL REMOVED as builder | **Decodes** (`MatchCreatorTables.jsfb`, 73,280 B, Tier 0 — single highest-leverage decode) |
| 31 | Create-A-Video / Highlight Reel | Absent since ≥2K16; exact last year **UNVERIFIED** | STILL REMOVED | Build-only |
| 32 | Offline Community Creations | Servers sunset per game (2K22 Jan 2024 … 2K25 31 Mar 2027) | LIVE-SERVICE — cannot be pulled | Build-only (local/offline system) |

Headline corrections carried forward (do not re-litigate): the big cut line is **2K22 (2022), not 2K20**; **finishers off the cage were NEVER removed** (HIAC cell-top finishers + throws off the cell verified 2K22–2K25 — only the OMG prompt/cost was lost); most of the modes complaint list is no longer removed as of 2K26 (Casket, Ambulance, Special Referee, Gauntlet restored 2K24; Universe Promos 2K25; I Quit, Inferno, 3 Stages of Hell 2K26 — wire the 2K26 files in hand, not old discs); several systems were never removed (carry, dragging, crowd/backstage brawling, interference, blood, weight detection, taunts — depth/gating, not absence); no deep injury system ever existed in 2K — build it (Wrestling Empire model, in hand).

## 5. Wiring order (re-anchored on the diving-finisher brick)

1. **Clip-name search in the 2K26 banks** (`Ladder*`, `Cage*`, `Cell*`, `Chamber*`, `OMG*`, `Dive*`, `Superplex*`, `Bridge*`); decode hits — cheapest source, already in hand in bank form. Unblocks #1, #2 (likely no hit), #12, #13.
2. **Decode `MatchCreatorTables.jsfb`** (73,280 B, Tier 0, Batch A1) — unlocks rule values for every restored match type + the Match Creator builder (#30). One job, ~10 features.
3. **Build the two genuine ladder/cage removals first:** diving ladder finisher (#1, 2K25 form) and Break-Out Finisher (#2, 2K20 form, 2-finisher cost, instant cage win) — on the new diving-finisher brick, with the ladder climb+grab and cage-escape win checks built first (they are the ground the dives stand on).
4. **Wire from the 2K16 recomp now:** reversal stocks + Major Reversal (#6, as an option), working holds / stamina regen, chase sub + timed pin (#11, as options), Comeback ability, dirty pins / ref-vision rope breaks (#10), buff Abilities (#8, Adrenaline first — gates lifting).
5. **Wire the stored-only 2K26 Options rows to real consumers:** blood, weight detection, stamina mode, pin/submission minigames, chain wrestling, rope break (PR #170 schema).
6. **Buried Alive (#14)** — reuse the 2K26 Casket win-check skeleton + gravesite/backhoe dressing.
7. **Create-A-Story (#21) on the 167-action Universe registry** — also powers Bannon Story Mode tooling (#19).
8. **Create-A-Finisher (#22) on the decoded-clip library** — chains 10 animations; cheap once clips are wired.
9. **Championship Scramble (#15) + Slobber Knocker (#18)** — timer/survival formats, no new geometry; need old-game rules (#15) / 2K14 recomp (#18, in hand).
10. **Universe show intros + draft (#26)** — Bannon-original rebuild (no 2K26 file exists for either).
11. **Road To WrestleMania structure (#19)** — fold into Bannon Story Mode as per-superstar branching arcs.
12. **Acquire 2K19** (owner's own copy) — covers most of the remaining removed systems in one pull. Highest-value acquisition; plus 2K20/2K25 for the exact OMG-era and ladder-finisher-return clips (#1, #2).
13. **Build, don't recover:** body-part damage HUD (#9), injury depth (never existed in 2K), weight-detection enforcement, offline Community Creations (#32).

## 6. Landing — what still needs to happen before any of this is live

- **Brick landing is VM-only:** no branch/PR was created in this lane (`gh` not logged in here, private repo cannot be cloned from this sandbox). Landing follows the weapons/cages/MITB V5/A3 flow: branch → append via `append_bricks.py` → deploy-tree check in **BOTH** lists (`tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` + `scripts/bundle_apk_assets.cjs`) → fresh `phone_play` census.
- **Phone/PWA:** the brick itself adds 0 tris (pure logic). Its dependencies do — barricade alone is 48,448 tris against the 617k budget; Chamber / cell / cage GLBs must be decimated before phone wiring, like weapons 0046 (142,433 tris) and 4412 (146,073 tris). Do not mark phone-ready until the census passes with the geometry loaded.
- **Blockers, in order:** (a) no diving-finisher clip decoded yet; (b) `MatchCreatorTables.jsfb` decode (heights, damage, table-break threshold, pin window, springboard/Chamber-pod gating); (c) cage/Chamber/cell geometry extract-pending (CAK lane, cages first: Rev → HIAC → TLC); (d) live multi-man engine not live (prove 4, then 8, then 30); (e) live playMatch tick hook not landed; (f) brick not appended / not merged.
- **Rapier 0.14.0 pinned** (do not bump). Fall/impact colliders are built from the loaded GLB at attach time per the cages brick; this brick supplies only the phase record for the engine to drive HUD/camera/pin prompt off. Never ship Havok (`.hkt` files are reference only).

## 7. Unverified — do not present as fact

- Weapon grapples/finishers: exact last 2K title unverified (absent 2K23, present SvR 2011-era). Candidates 2K19/2K20 are **not verified**.
- Limb-target input survival in 2K22+ unconfirmed — needs a live 2K26 controls check.
- Dirty pins / ref-vision persistence past 2K16 unverified.
- Lumberjack, Highlight Reel / Create-A-Video: no source pins a last game. Do not claim one.
- First Blood in 2K14: standalone vs Match-Creator-only — not pinned.
- Create-A-Finisher removal year: TheGamer says 2K20; weight of sources says 2K15, last in 2K14. Best-supported: 2K14.
- 2K24 status by name unverified for: paired Ladder Finisher, Table Finisher, Through the Table, Outside/Apron Superplex, Ring Breaker, Pod People, Coast to Coast, Catching Finisher. No removal reported for any — do not present as removed.
- MyGM remaining gaps vs SvR GM Mode: comparison table not read line-by-line; only verified gaps claimed.
- 2K26 commentary booth lineup / belt count / MyRise file inventory: not verified — check the repo before citing.
- Swanton-through-table dispute: best-supported reading is basic dive survived, finisher-gated dive did not until 2K25.
- Cage-top finisher throw: unverified beyond 2K20 (L10) — a flagged gap, not a proven removal.
