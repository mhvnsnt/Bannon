# Bannon — Match Types Expanded + Wiring Record

Owner direction, 2026-11-22: get all of that wired up, then add even more match types; figure out how they would be set up in WWE 2K game code but based on how it's set up in other game code as well; use all the match types laid out for this game throughout all the files that haven't been fully built or completed yet; use the 2K26 files and all the commercial game files to get as close as possible to all of it, then build on top of all of that.

"All of that" = weapons, cages, HIAC, Chamber, MITB, the 33 2K26 match types, menus/systems from `bannon-weapons-cages-matchtypes-menus.md`, plus the 6/8-sided rings wiring from `bannon-rings-6-8/wiring/WIRING_PLAN.md`.

Synthesised 2026-11-22 from three lanes:
- Wiring: [bannon-wiring-weapons-cages-mitb.md](sandbox://workspace/bannon-wiring-weapons-cages-mitb.md) + drafts in [bannon-wiring-weapons-cages-mitb/](sandbox://workspace/bannon-wiring-weapons-cages-mitb/) (`BANNON_WEAPONS_2K26.html`, `BANNON_CAGES.html`, `BANNON_MITB.html`, `BANNON_2K26_MATCHTYPES_WIRING.json`, `VM_HANDOFF.md`, `CHECKPOINT.md` draft)
- Bannon inventory: [bannon-matchtypes-bannon-inventory.md](sandbox://workspace/bannon-matchtypes-bannon-inventory.md) (239 lines)
- Other-games setups: [bannon-matchtypes-other-games-setup.md](sandbox://workspace/bannon-matchtypes-other-games-setup.md) (56 KB)

Rule throughout: **extract first, build only what is genuinely NOT in the 2K26 files.** No rule values invented — per-type rule values live in undecoded `bakedfile02/MatchCreator/MatchCreatorTables.jsfb` (73,280 B, Tier 0, Batch A1). No paywalls bypassed, nothing bought, no Def Jam/AKI/Tekken/VPW2-decomp code copied.

## 0. Headline counts

| Bucket | Count |
|---|---|
| 2K26 match types (§1) | 33 |
| Live as 1v1 in Bannon today | 4 — Singles, Submission, Falls Count Anywhere, Extreme Rules (wiring lane; inventory lane counts Singles via native `standard` + `hardcore` as the 2 live native types) |
| Simulated only (card + `simMatch`) | 29 of the 33 |
| Definition-default / `rulesPending2k26` | 18 definition-default / 15 pending (wiring JSON; inventory lane says 17/15 — discrepancy flagged, verify against the brick on the VM) |
| Bannon native types | 2 — `standard`, `hardcore`, both LIVE |
| Additional types/variants outside the 33 (§3) | 30 (22 named + 8 unnamed MyGM types) — all NOT STARTED |
| Formats / book events (§4) | 6 — all NOT STARTED |
| **Total distinct type entries** | **65** |
| **Not fully built / completed** | **63 of 65** |
| Win conditions (15) with a live JS win check | ~4 partial (Pin/Submission, KO opt-in, DQ, count-out, rope break); 11 names only |
| Minigames (11) implemented | 2 partial (pin/submission meters); 9 names only |
| Bannon-only types (book-grounded, §5) | 12 |
| Other-game-only adoption candidates (§6) | 10 |

## 1. The 33 2K26 match types — status, 2K26 setup, other-game setup, next step

Source: `assets/matchtypes/wwe2k26-match-types.json` (22 KB). Brick: `tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html` — PR #174 is **closed/merged** (2026-11-21 18:24:59Z), the brick exists as a file, but **the append is the gap**: never appended to `BANNON_v150.html`, so the build the owner plays has none of it. Live play is still 1v1 only; the other 32 exist as card types and simulate via `simMatch`/`applyResult` only.

Win-condition abbreviations: PinSubmission, OverTheTopRope, GrabHangingObject, ClimbOutOfTheCage, ForceOutOfTheCage, CatchOnFire, TrapInObject, LastManStanding, IQuit, Ironman, FirstBlood, TableBreak, FinisherMatch, KO, Falls.

| # | Type | Win | Bannon status | 2K26 setup | Closest other game | Next wiring step |
|---|---|---|---|---|---|---|
| 1 | Singles | PinSubmission | LIVE (native `standard`) | Base rules, pin/sub/fall | AKI: rules toggles | — live; wire rule values from decode |
| 2 | Tag Team | PinSubmission | Definition + sim | Legal-man / tag state, `UNI` tag actions | AKI No Mercy/VPW2 — 4-in-ring cap, legal-man/tag state | Live multi-man engine, prove 4 live first |
| 3 | 6-Man Tag | PinSubmission | Definition + sim | 3v3 tag | AKI tag state | Multi-man engine |
| 4 | Handicap Tag 2v3 | PinSubmission | Definition + sim | 2v3 tag | AKI handicap toggles | Multi-man engine |
| 5 | Triple Threat | PinSubmission | Definition + sim | 3-way free-for-all | AKI free-for-all | Multi-man engine |
| 6 | Fatal 4-Way | PinSubmission | Definition + sim | 4-way | AKI free-for-all | Multi-man engine |
| 7 | 5-Man | PinSubmission, OverTheTopRope | Definition + sim | 5-way + rope elimination | AKI / Fire Pro Battle Royal variants | Multi-man engine, then 8 |
| 8 | 6-Man | PinSubmission, OverTheTopRope | Definition + sim | 6-way | AKI / FPW | Multi-man engine |
| 9 | 7-Man | PinSubmission, OverTheTopRope | Definition + sim | 7-way | AKI / FPW | Multi-man engine |
| 10 | 8-Man | PinSubmission, OverTheTopRope | Definition + sim | 8-way | AKI / FPW; Urban Reign 8-fighter 60fps proof | Multi-man engine, then 8 live |
| 11 | Royal Rumble | OverTheTopRope | Definition + sim | Timed entries, 4–40 entrants pattern, next on elimination | AKI Rumble queue (4 in ring, next on elimination); FPW Timed Battle Royal; Wrestling Empire 30-man as perf target | One entry-queue state machine (see §7) |
| 12 | Elimination Chamber | PinSubmission | Definition + sim | Pods, timed entries, Chamber geometry | No other game has a Chamber — AKI Rumble queue + FPW timed entries are closest; pods are 2K26-original | Extract Rev Free Pack `.cak` (532,799,912 B, profile slot 183), Rapier colliders + pod-door interactions |
| 13 | WarGames | PinSubmission | Definition + sim | Two rings, one cage, alternating team entries | No other game has WarGames — AKI queue + FPW timed entries closest; two-rings are 2K26-original | Entry-queue skin + two-ring colliders |
| 14 | Money in the Bank / Ladder | GrabHangingObject | Definition + sim | `mitb_ladder`, `Ladder_Minigame.jsfb`, cash-in `UNI_Action_0146–0148`, up to 2 briefcases / 8 titles per show | AKI ladder (carry→place→climb→grab); TNA Ultimate X timing-meter grab with pull-down (best grab-minigame design in hand) | Decode tiny MITB files (112 B + 84 B); extract briefcase geometry bf01/02/03; live ladder-climb/grab win check; holder persistence + cash-in flow (BUILD ONLY) |
| 15 | Steel Cage | ClimbOut/ForceOut/PinSubmission | Definition + sim | Cage geometry, escape over top or pin | AKI cage (escape over top); FPW Cage Deathmatch (escape *or* pin — matches 2K26's win set exactly) | Extract steel-cage geometry (bakedfiles); Rapier colliders + climb/fall |
| 16 | Hell in a Cell | PinSubmission | Definition + sim | Roofed cell, `HIACType` variants (names/count unknown until decode) | AKI gaps are HIAC (contemporary review) — reference is HCTP/SvR (Yuke's) roofed-cell collider | Extract `RedWolf_5_HIAC09.cak` (75,634,723 B, profile slot 905); roofed-cell colliders |
| 17 | Inferno | CatchOnFire | Definition + sim | Ring of fire, HUD/meter `.jsfb` | Def Jam Fight for NY is the *only* other game with Inferno (stay central) — 2K26 has HUD/meter, DJ has playable design | Adapt DJ fire-ring design; fire meter + central-zone win check |
| 18 | Ambulance | TrapInObject | Definition + sim | Trap opponent in ambulance | Shared `TrapInObject` core (see §7) | Object-win core: trap verb |
| 19 | Casket | TrapInObject | Definition + sim | Trap opponent in casket; casket mesh 9299 in hand (3,898,008 B .mcd) | AKI gaps are Casket too — no AKI reference; Def Jam FFNY environment finishes closest | Object-win core: trap verb; convert casket .mcd→GLB |
| 20 | Last Man Standing | LastManStanding, KO | Definition + sim | 10-count, KO | AKI LMS as rules toggle | Win-check + toggle on Singles base |
| 21 | I Quit | IQuit | Definition + sim | Mic / quit minigame | AKI I-Quit toggle | Win-check + toggle |
| 22 | Iron Man | Ironman | Definition + sim | Timed falls scoring; native `ironManFallReset()` law exists, not JS-wired | FPW win-condition + duration picker | Wire existing law to JS; scoring win check |
| 23 | 3 Stages of Hell | PinSubmission | Definition + sim | 3 falls, per-stage rules | FPW multi-fall picker | Win-check per stage |
| 24 | First Blood | FirstBlood | Definition + sim | Blood attribution live via `__spawnBlood`, win check missing | AKI First Blood as rules toggle | Wire blood attribution to win check |
| 25 | Table | TableBreak | Definition + sim | Break table to win; table mesh 0005 in hand (8,871,252 B .mcd) | Object-win core: break verb | Convert table .mcd→GLB; break win check |
| 26 | Finisher Match | FinisherMatch | Definition + sim | Finisher-only win | DJ FFNY two-bar KO + Blazin-meter finisher gating | Finisher-gating win check |
| 27 | Gauntlet | PinSubmission | Definition + sim | Persistent fighter, damage carry-over, sequential entrants | AKI Survival gauntlet of 100 | Entry-queue skin: persistent fighter |
| 28 | Dumpster | TrapInObject | Definition + sim | Trap opponent in dumpster | Shared `TrapInObject` core | Object-win core: trap verb |
| 29 | Underground | KO | Definition + sim | No ring, KO/sub-only | **Def Jam FFNY *is* Underground wholesale** (no ring, crowd as boundary, crowd shove/hold, KO/sub-only win) | Adapt DJ crowd-boundary design |
| 30 | Submission | PinSubmission | LIVE as 1v1 (wiring lane) | Sub-only win; registry lists win as `PinSubmission` — verify against decode whether pin is actually allowed | AKI Submission as rules toggle | Verify win condition on decode |
| 31 | Falls Count Anywhere | Falls, PinSubmission | LIVE as 1v1 (wiring lane) | Pin anywhere | AKI Hardcore = FCA; WE roaming brawls | — live; roaming-zone FCA on Bannon zones |
| 32 | Battle Royal | OverTheTopRope | Definition + sim | Over-rope elimination | Fire Pro 5 Battle Royal variants (Normal/First Win/Endless/Over-Rope/Timed) as creator options | Entry-queue / over-rope win check |
| 33 | Extreme Rules | PinSubmission | LIVE as 1v1 (wiring lane; native `hardcore`) | Weapons legal, no DQ | AKI Hardcore | — live |

Shared missing pieces for all 33: `MatchCreatorTables.jsfb` decode (Batch A1, Tier 0), live multi-man engine, one live win check per win condition, cage/cell/chamber colliders on extracted geometry.

## 2. Weapons wiring

Draft brick: `bannon-wiring-weapons-cages-mitb/BANNON_WEAPONS_2K26.html` (`node --check` clean). Loader skips missing GLBs with a warning, never a 404. Tuning inherited from existing `BANNON_WEAPONS` entries or explicitly null; no damage numbers invented.

### 2.1 Thirteen .mcd meshes — convert only, do not remodel
All sizes re-verified by `unzip -l` this lane, matching the prior lane exactly:

| ID | Mesh | .mcd bytes |
|---|---|---|
| 0005 | table | 8,871,252 |
| 0046 | safety cone / barbed-wire trampoline | 7,271,812 |
| 4112 | kendo stick | 257,392 |
| 4124 | clown horn / icepick | 52,656 |
| 4125 | clown shoe | 188,000 |
| 4128 | juggling pin / crowbar | 16,848 |
| 4328 | Royal Rumble chair | 710,540 |
| 4412 | large door | 6,055,340 |
| 6333 | Elias guitar | 1,152,172 |
| 9299 | casket | 3,898,008 |
| 9426 | thumbtack | 12,984 |
| 9431 | thumbtacks pouch | 64,856 |
| 7962 | microphone | 26,632 |

Status: **mesh-pending — needs VM conversion** (V2 in `VM_HANDOFF.md`: `tools/mcd2glb/mcd.py` — could not be verified from this sandbox, verify-first step on the VM, no flags guessed). Draft brick tables all 13 (primary pick + alternates) plus the 12 stock slots as `extract-pending`.

### 2.2 Stock 2K26 weapons — extract, do not remodel
Chair, table, ladder, kendo, sledgehammer, baseball bat, barbwire bat, shovel, steel steps, announce desk, crate, box — extract from bakedfiles (bf01/02/03). Barricade GLB already extracted (10,537,400 B / 48,448 tris). Other games' weapons: **none as meshes** — Def Jam / AKI / Tekken / 2K14/2K16 are code/tools only; design reference only.

Packs in hand: GOLDENMODDERS (132 MB, free Patreon post), Jumbo Deathmatch vol.1 (17 MB), Icepick Rulz (14 MB), Running With Scissors (7.3 MB), Halloween Pumpkin (2.6 MB), IRL BakeMe thumbtacks (2.6 MB), Enzo & Cass ports (1.1 GB). DUST pull (browser, Patreon login, free attachment — only hammer + grenade unavailable elsewhere) and Mega batch still need arrangement.

## 3. Cages wiring

Draft brick: `bannon-wiring-weapons-cages-mitb/BANNON_CAGES.html` (`node --check` clean). Colliders/interactions specified as GLB-derived at load.

| Cage | Source in hand | Status |
|---|---|---|
| Elimination Chamber | `arenas-free-pack-1-rev.zip` 509 MB → `Rev_Free_Pack_2026.cak` 532,799,912 B; Chamber 2026 profile 566 B (slot 183); props 2511 + 6312 | Extract-pending (V3, cages first: Rev → HIAC → TLC) |
| Hell in a Cell | `hell-in-a-cell-2009.zip` 72 MB → `RedWolf_5_HIAC09.cak` 75,634,723 B, profile slot 905 re-read | Extract-pending |
| TLC | `tlc-2009-ses.zip` 121 MB → `TLC2009_SEs.cak` 148,970,023 B + `.propsprofile` with placement rows already readable | Extract-pending; V6: `.propsprofile` rows could NOT be re-read here (no `unrar`, 7z fails on RAR5) — re-read on VM with `unrar` |
| Steel cage | Stock in bakedfiles | Extract-pending, no file in hand |
| UFC octagon cage | Built GLB `bannon-rings-6-8/glb/eightsided_cage.glb` 60,308 B / 660 tris, 914.4 cm / 30 ft | Done, cross-reference; wire creator/collision/camera |
| OG Chamber zip | Dead HTML 1,652 B, Drive 404 | **Do not re-attempt** |

`chamberStart()` refuses to run without the decoded `EntranceInterval` rather than inventing one. No HIAC minigame invented (none exists in the registry).

## 4. MITB wiring

Draft brick: `bannon-wiring-weapons-cages-mitb/BANNON_MITB.html` (`node --check` clean).

In 2K26 files: `mitb_ladder` (GrabHangingObject), `Ladder_Minigame.jsfb`, `MITB_CashIn_Notification_Layout.jsfb`, `MITB_PresetBriefcaseThumbnails.jsfb` (112 B) + `MrMoneySettings.jsfb` (84 B), `CAMITB_Screens.jsfb`, Universe `UNI_Action_0146–0148` Cash-In, up to 2 briefcases / 8 titles per show. Briefcase geometry in bf01/02/03 (2.3 GB, not extracted) — extract, do not model. In Bannon today: ladder entry + brick default + entrance poses only.

Draft: holder persistence (`bannon_mitb_holders_v1`, holder/briefcaseId/wonShow/cashedIn) and sim-first cash-in flow that **refuses while eligibility is undecided** (pending `UniverseData.jsfb` + `UNI_Action_0146–0148` decode). Live ladder-climb/grab is spec-only, blocked on multi-man.

## 5. More match types — Bannon-only (book-grounded)

From the other-games lane (§5 of its file) and the inventory lane (§3–§4). All NOT STARTED unless noted. Two need owner rules calls — flagged, not invented.

| Type | Source | Notes |
|---|---|---|
| Life in Limbo | OTTR books | Owner rules call needed |
| Purity of Pain I Quit | OTTR books | I-Quit variant |
| Tower of Babel 7-stage | OTTR Book 2 | Seven-stage tournament; TLC Scaffold Match is Book 2, Tower of Babel vs The Executioner |
| 1h45m crane match | OTTR Book 2 (Ascension Tournament environmental gauntlet) | Format/event |
| TLC Scaffold Match | OTTR Book 2 | Scaffold family; Ultra Violence six scaffoldings as reference |
| Corporate Elite Six-Man | OTTR books | 6-man variant |
| Tag Match of Isolation | OTTR books | Owner rules call needed |
| Archives Annihilation | OTTR books | |
| 50-person WarGames Tournament Turmoil | OTTR Book 4 (two rings + one cage) | Headcount exceeds every commercial reference (AKI 40, WE 30) — perf risk, flagged |
| Labyrinth gatekeepers | OTTR books (Dynasty Labyrinth) | Format/event |
| Temple tag | OTTR books (Warlord Era, The Temple) | |
| King of the Pit tournament | OTTR Book 5 | Format/event |
| THE CRASH winner-take-all WarGames | OTTR Book 5 | Format/event |
| Ascension Tournament environmental gauntlet | OTTR Book 2 | Format/event |
| Tournament (knockout/round-robin) | Bannon, 16 files | Flow/values missing |

## 6. More match types — other-game-only adoption candidates

| Candidate | Closest game | Why adopt |
|---|---|---|
| Ultimate X | TNA | Timing-meter grab with opponent pull-down — best grab-minigame design in hand; MITB ladder alternative |
| King of the Mountain | TNA | Reverse-ladder (hang first, then pin) |
| Barbed Wire / Landmine deathmatches | Fire Pro | Deathmatch family; SWA/Gruesome rules as variants |
| Survival (100-man gauntlet) | AKI | Gauntlet at maximum scale |
| Guest Referee | AKI / 2K | Referee mode, not a match type — implement as referee mode |
| Tornado Tag | Other-games study (design only) | Tag with no legal-man |
| Deathmatch (generic) | Ultra Violence logistics | Deathmatch family |
| Time Bomb | WECCL explosions preset | Timed-explosion variant |
| Handicap singles | Implied only — Book 4 scene "The Handicap Execution" | Only Handicap Tag 2v3 is defined; do not add without a source |
| Punjabi Prison | PWM mod catalogue, none pulled | Bamboo cage variant |
| Classic Steel Cage MOD V2 | PWM mod catalogue | Cage variant |
| WCW WarGames 2000 | PWM mod catalogue | WarGames variant |
| Elimination Chamber all arenas | PWM mod catalogue | Chamber variant |
| Darby Allin Casket Match | PWM mod catalogue | Casket variant |
| Dumpster Match 2K25/2K24 mods | PWM mod catalogue | Dumpster variant |
| Showcase Gauntlet | Showcase | Gauntlet variant |
| Scrapyard Brawl | Island, public-guide only, no source file | Do not build from guide alone |
| MITB Event Tower | Island, public-guide only | Do not build from guide alone |
| MyTAG (Island co-op 2v2) | Island | Bannon equivalent = local co-op tag |
| Quick Swap | MyFACTION team mode | Team-swap variant |
| Intergender matches | Rule toggle, not a type | Toggle |

MyGM's 8 new match types: **UNNAMED**, inside undecoded `GMMode/` tables — do not guess. KoC2: no KoC2 material was found in `~/workspace/bannon-sdks/` or `~/workspace/bannon-mods/` in this run — no KoC2 match setup used; follow-up lane if a source lands.

Not found (searched, do not add without a source): Street Fight; Royal Rumble variants; Chamber/HIAC variant names; any Bannon-original type beyond `standard`/`hardcore`.

## 7. Shared engines — build once, skin many times

Do not build one engine per type. The other-games lane's §6.1 mapping:

1. **One live multi-man engine** — prove 4 live first (AKI 4-in-ring cap), then 8 (Urban Reign 8-fighter 60fps proof), then 30 (Wrestling Empire Rumble perf target). Covers Tag, 6-Man Tag, Handicap, Triple Threat, Fatal 4-Way, 5–8-Man, Battle Royal.
2. **One entry-queue state machine**, skinned 4 ways — Royal Rumble (timed entries, next on elimination), Chamber (pods + timed entries), WarGames (alternating team entries, two rings), Gauntlet (persistent fighter, damage carry-over). AKI Rumble queue + FPW Timed Battle Royal are the reference.
3. **One object-win core, 3 verbs** — grab (MITB/ladder, Ultimate X timing-meter), trap (`TrapInObject` shared by Ambulance / Casket / Dumpster), break (Table). MITB cash-in state is a separate Universe build.
4. **Win-checks + toggles on the Singles base** — LMS, I Quit, Iron Man, 3 Stages, First Blood, Finisher, Submission. AKI implements First Blood/LMS/Submission as rules toggles, not engines; FPW win-condition + duration picker is the creator pattern; DJ FFNY two-bar KO + Blazin-meter is the finisher-gating pattern.
5. **No-ring / roaming** — Underground = Def Jam FFNY wholesale (crowd as boundary, crowd shove/hold, KO/sub-only); FCA = AKI backstage-sections pattern on Bannon's roaming zones; Extreme Rules already half-live as native `hardcore`.

## 8. Rings wiring (from `bannon-rings-6-8/wiring/WIRING_PLAN.md`)

Unreal side already shaped (`EBannonRingShape {FourSided, SixSided, Octagon, None}`, `FenceHeightCm`, bridge handles `ringShape`/octagon); N-sided rope chains already exist (procedural hex brick, 18 chains). Gaps: no creator picker, no web loader for the GLBs, no UE `BuildRing` branch for SixSided, octagon cage branch returns before steel steps, neither deploy list contains the rings dir.

Drafts in `bannon-rings-6-8/wiring/`: brick `BANNON_RING_NSIDED.html`, 7 patches, arena specs `arenas/lucha_six_sided.json` (Bannon GLB stand-in; `lucha.json` untouched pending owner approval) and `arenas/octagon_roped.json`. All 7 patches dry-run OK against head `eb352e4`. GLBs: six-sided ×3 (~97 KB / 864 tris each, rebuilt with UVs — `WIRING_PLAN.md` "no UVs" note is now stale), eight-sided ring 126 KB / 1,140 tris, eight-sided cage 76 KB / 660 tris, Face Club ring 97,640 B / 864 tris + arena 621,240 B / 7,719 tris. TNA six-sided ring: PHM vertex encoding still blocked (Ghidra step in `bannon-rings-6-8/TNA_EXTRACTION.md` §6); no geometry invented.

Blocking owner decision: hex scale — at true 18 ft the hexagon does not contain the 7×5 m gameplay rect (rect corner 4.30 m vs hex apothem 2.376 m). Procedural hex brick scales ×1.75 (31.5 ft); DJV ×1.20. Owner call: scale GLB ×1.75, ×1.20, or shrink the gameplay rect.

Deploy-list discrepancy: HANDOFF/CLAUDE.md claim "all six dirs" were added to `WHOLE_DIRS` is not reflected at head `eb352e4` — still just `["assets/moves/clips", "assets/mocap"]`; neither the 2K26 kit dir nor any rings dir is listed. Patch adds the rings dir to both lists; the 2K kit gap is flagged, not fixed here.

## 9. Menus / systems — wiring order (from the inventory lane)

Merged ≠ live is the biggest gap: PRs #169/#170/#174/#178/#186/#188/#196 merged into main (`eb352e4`), but `BANNON_CREATE_SHOW_2K26`, `BANNON_2K26_MODES`, `BANNON_GODWITHIN_ISLAND` only under `tools/` + docs — **not appended** to `BANNON_v150.html`. Only ring kit (PR #351) + chop clip 4662 (PR #353) are live. First work is the append, not building.

Bannon-only innovations that must NOT be sacrificed (13, all cited in the menus lane §3.4): Bannon Arcade / Universal Console (30 games, live, merged 2026-11-19); creator freedom beyond 2K26; ring size + shape picker (14–20 ft, 4/6/octagon); rope types 2K26 lacks; active ragdoll on the 2K26 base (Rapier 0.14.0 pinned); God Within (Island folds in, not a separate mode); OTTR canon (17 brands + 7 weekly shows, LUCHA six-sided owner-confirmed); ring types beyond 2K26; universal animations; menu layouts × themes mix-and-match (8 × 7); search/sort/filter on every list; props 128 drag-to-move + `.arenaprofile`/`.showprofile`; Bannon engine systems (`BANNON_UNIVERSE` / `BANNON_SEASON` / `BANNON_CAREER` / `BANNON_STORY` / `BANNON_CARDS` / `BANNON_JUKEBOX` / `BANNON_ENTRANCE` / `BANNON_TRON` / `BANNON_WARM` / `BANNON_LIFE` / `BANNON_RING_2K` / `BANNON_K26`).

## 10. Re-prioritised work order

1. Batch A1 Tier 0 decode (~1.1 MB, `jsfb-walk.js`) — `MatchCreatorTables.jsfb` (73,280 B) + `UniverseData.jsfb` + entrance files + `stars.jsfb` + tiny MITB files (112 B + 84 B). This one decode unlocks per-type rule values for all 33, MITB eligibility, and MyGM names.
2. CAK lane, cages first: Rev (Chamber) → HIAC → TLC → WM42/20/30 + Colosseum → ERAS resume (`curl -C -`, ~1.06 GB left).
3. `.mcd` → GLB conversion (13 meshes, V2).
4. Stock weapon + briefcase extraction bf01/02/03 (V4).
5. Merge PR #174 follow-through: run `append_bricks.py` + deploy-tree check in BOTH lists + fresh `phone_play` census (V5 / A3). This moves live % off 0% for the first time.
6. BUILD ONLY in order: live multi-man (prove 4, then 8, then 30) → win checks (ladder-grab, cage-escape first) → colliders → MITB cash-in state/flow → reskins → Wizard/Draft/Watch → second meter → Options mechanics → entrance playback/video → offline equivalents.
7. Then §3/§5/§6 pull-or-build in order: TLC first, then Ultimate X / Punjabi Prison, Showcase Gauntlet, MyTAG / Quick Swap, Tornado Tag / Time Bomb / Deathmatch on owner call.
8. DUST pull (browser, free attachment) and Mega batch when a Mega client is set up (V7/V8).

## 11. VM-only / blocked

- V1 Tier 0 decode, V2 `.mcd`→GLB, V3 CAK extraction, V4 stock/briefcase extraction, V5 branch→PR→append→`phone_play` — all VM-only; `gh` not logged in here, private repo can't be cloned from this sandbox, so **no branch or PR was created in this lane**. Exact commands, branch names (`muse/weapons-2k26-mcd`, `muse/cages-2k26-cak`, `muse/mitb-wiring`, `muse/tier0-bf02-decodes` vs `muse/web-upgrade`), and gates are in `bannon-wiring-weapons-cages-mitb/VM_HANDOFF.md`.
- Sdb encrypted (0 decoded — blocks all names, belt display names, Island dialogue; check sibling SDB lane first).
- ERAS `.cak` truncated; DUST / Mega packs need browser/client arrangement.
- Hex-scale owner decision (§8) blocks rings wiring merge.
- Owner decisions still open: 10 missing weekly show names, six-sided BANNON vs RISING vs SHINOBI (only LUCHA owner-confirmed), Chamber → OCTAGON and HIAC → any brand assignments (proposed only), steps label/axis, ragdoll dial A/B and escape system, Showcase subject, 6 canon companies' names/palettes, Life in Limbo / Tag Match of Isolation rules.
- Discrepancies flagged, not silently fixed: (a) on-disk ring GLBs larger than `WIRING_PLAN.md` cited and now carry `TEXCOORD_0` (rebuilt with UVs — good for rebranding); (b) part-matchtypes says `RULE_DEFAULTS` covers 17 types but its enumerated list names 18 (18+15=33) — wiring JSON follows the enumerated list, verify against the brick on the VM; (c) wiring lane counts 4 live 1v1 types vs inventory lane's 2 native live types — reconcile on the VM (Singles=`standard`, Submission/FCA/Extreme Rules as 1v1 live in the wiring JSON).
- No in-browser test, no `tsc`, no UE compile in this environment; no code pushed to the repo in this lane.
