# Bannon — wiring record: weapons, cages, MITB, 33 match types

Date: 2026-11-22. Repo: `mhvnsnt/Bannon` (private), base `muse/web-upgrade`,
head cited `eb352e4` (re-verify on the VM at landing time).
Owner direction, 2026-11-22: get all of it wired up; use 2K26 files and
commercial game files as close as possible, then build on top.
Method: extract first, build only what is genuinely NOT in the 2K26 files.
**Nothing in this lane was pushed, appended, converted, extracted, or run
in a browser.** Draft wiring was prepared; every execution step is VM-only
or browser/owner-gated and is handed off exactly in
`bannon-wiring-weapons-cages-mitb/VM_HANDOFF.md`.

Drafts (this lane):
`bannon-wiring-weapons-cages-mitb/BANNON_WEAPONS_2K26.html`,
`bannon-wiring-weapons-cages-mitb/BANNON_CAGES.html`,
`bannon-wiring-weapons-cages-mitb/BANNON_MITB.html`,
`bannon-wiring-weapons-cages-mitb/BANNON_2K26_MATCHTYPES_WIRING.json`,
`bannon-wiring-weapons-cages-mitb/VM_HANDOFF.md`,
`bannon-wiring-weapons-cages-mitb/CHECKPOINT.md` (draft).

Sources: `bannon-weapons-cages-matchtypes-menus.md` + part-weapons /
part-matchtypes / part-menus, `bannon-rings-6-8/wiring/WIRING_PLAN.md`,
`bannon-2k26-100-percent-execution.md`, `bannon-batch-A1-prep.md`.
Repo facts in this record are cited from those 2026-11-22 lanes (head
`eb352e4`) — the repo itself was NOT re-read live here: `gh` is not
authed in this sandbox and the private clone fails. Do not treat a cited
repo fact as re-verified by this lane.

## 0. Headline status

| Area | Wired / prepared this lane | Live in the game |
|---|---|---|
| Weapons: 13 `.mcd` meshes | Draft brick + conversion table, all 13 `.mcd` sizes re-verified | 0 — no GLB exists yet; conversion is VM-only |
| Weapons: 12 stock slots | Draft brick entries, `extract-pending`, no remodelling | 0 — bakedfile extraction pending (barricade already extracted) |
| Cages: Chamber / HIAC / TLC / steel cage | Draft brick + extraction order + profile re-reads | 0 — all 3 `.cak`s unextracted |
| MITB | Draft brick: holder state + cash-in flow (sim first) | 0 — decode + geometry pending; live climb blocked on multi-man |
| 33 match types | Wiring JSON: all 33 with live/simulated + rules status | 4 live as 1v1 rulesets; 29 simulated (card + sim); 0 with decoded rule values |
| Branch → PR | Prepared (branch names, CHECKPOINT draft, PR shape) | No branch created, no PR opened — no git write access here |

Honest whole-game context (unchanged by this lane): content ~10%,
structure 12/28 (~43%), files mapped 38.5% / extracted ≤1.8% /
decoded ≤0.2%, code 0/28 systems at score 2, appended/live 0% except
the ring kit (PR #351) + chop clip 4662 (PR #353). This lane moves none
of those numbers — it prepares the batches that will.

## 1. Weapons

### 1.1 The 13 distinct 2K26-format `.mcd` meshes — re-verified this lane

All sizes below were re-verified by `unzip -l` in this lane and match the
prior lane exactly. Primary pick per prop id; alternates are listed in
the brick, not converted.

| # | Prop id | Weapon | Source pack | `.mcd` bytes (verified) | Target GLB | Brick status |
|---|---|---|---|---|---|---|
| 1 | 0005 | Light-tube table | Jumbo Deathmatch vol.1 | 8,871,252 | `assets/reference/wwe2k26/glb/weapons/0005_table_lighttube.glb` | mesh-pending |
| 2 | 0046 | Barbed-wire trampoline (safety cone) | Golden Modders | 7,271,812 | `.../0046_safety_cone_trampoline.glb` | mesh-pending |
| 3 | 4112 | Kendo stick / bamboo sword (v1 lighter) | Icepick Rulz | 257,392 | `.../4112_kendo_stick.glb` | mesh-pending |
| 4 | 4124 | Icepick (clown horn prop) | Icepick Rulz | 52,656 | `.../4124_icepick.glb` | mesh-pending |
| 5 | 4125 | Clown shoe | Running With Scissors | 188,000 | `.../4125_clown_shoe.glb` | mesh-pending |
| 6 | 4128 | Crowbar (juggling pin prop) | Icepick Rulz | 16,848 | `.../4128_crowbar.glb` | mesh-pending |
| 7 | 4328 | Royal Rumble chair (black) | Jumbo Deathmatch vol.1 | 710,540 | `.../4328_royal_rumble_chair.glb` | mesh-pending |
| 8 | 4412 | Large door (breakable) | Jumbo Deathmatch vol.1 | 6,055,340 | `.../4412_large_door.glb` | mesh-pending |
| 9 | 6333 | Elias guitar / light-tube crutch | Jumbo Deathmatch vol.1 | 1,152,172 | `.../6333_elias_guitar.glb` | mesh-pending |
| 10 | 9299 | Barbed-wire casket | Golden Modders | 3,898,008 | `.../9299_casket.glb` | mesh-pending |
| 11 | 9426 | Thumbtack (single) | IRL BakeMe | 12,984 | `.../9426_thumbtack.glb` | mesh-pending |
| 12 | 9431 | Thumbtacks pouch | IRL BakeMe | 64,856 | `.../9431_thumbtacks_pouch.glb` | mesh-pending |
| 13 | 7962 | Microphone (Enzo & Cass prop) | EnzoAndCassPorts.zip (1.1 GB) | 26,632 | `.../7962_microphone.glb` | mesh-pending |

Alternates (same prop id, do not convert separately): Golden table
chair-bundle with Legos 10,977,216 B / without Legos 2,281,792 B;
kendo v2 darker 257,392 B; crowbar Copy 21,936 B; RR chair blue/brown
710,540 B each; door Running With Scissors 9,219,980 B / Golden
7,969,712 B / Halloween Pumpkin 1,652,808 B; guitar Golden 3,042,568 B.
The microphone's `.mtls` (900 B), Havok `.hkt` (25,684 B ×2) and `.dds`
textures (699,192 B colour / 1,398,276 B normal) were also confirmed in
the Enzo archive this lane.

**Conversion — NOT done, VM-only.** Path per task:
`tools/mcd2glb/mcd.py` (`.mcd` → GLB, `.dds` → WebP, `.hkt` → Rapier
collider rebuilt, never shipped as Havok). **This lane could not verify
that tool path in the repo** — `gh` is not authed here and the path is
not in this workspace. The VM handoff's first step is `ls tools/mcd2glb/
&& python3 tools/mcd2glb/mcd.py --help` and reading the real CLI; do not
guess flags. Per-mesh tri dump + decimation after conversion; the phone
budget baseline is 617,185 tris (Wave 5 — re-census with `phone_play`
after landing).

**What the draft brick does** (`BANNON_WEAPONS_2K26.html`, extracted
script `node --check` clean): a `WEAPONS_2K26` table (13 converted +
12 stock, §1.2), literal GLB paths per entry so the deploy scanner can
see them, a GLTFLoader cache, `loadWeapon` / `meshFor` / `status` /
`setEnabled` API, thumbtack scatter shape (`scatterThumbtacks`, count
supplied by the caller — no scatter count invented), and a skip-with-
warning for any entry with no GLB yet (no 404, no crash). Tuning
(damage / stamina tax / break) is inherited from the existing
`BANNON_WEAPONS` entry where one exists (`tuningFrom`) and is otherwise
explicitly null — **no damage numbers invented**. Until a GLB lands, the
entry keeps its procedural mesh. Deploy: add
`assets/reference/wwe2k26/glb/weapons` to BOTH
`tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` and
`scripts/bundle_apk_assets.cjs` in the landing PR.

Slot mapping (converted → existing): table → `table`, RR chair →
`chair`, kendo → `kendo` (MatchCreator under-ring slot), door → break
tuning follows `table` until a door tuning exists, casket → casket-match
prop (TrapInObject target, see §2). New slots with no `BANNON_WEAPONS`
equivalent (trampoline, icepick, clown shoe, crowbar, guitar, thumbtack/
pouch, microphone): tuning null, owner/engine values needed at wiring
time — flagged in the brick, not guessed.

### 1.2 Stock 2K26 weapons — extract, do NOT remodel

12 slots in the draft brick, all `extract-pending`, GLB null: steel
chair, table, ladder, kendo, sledgehammer, baseball bat, barbwire bat,
shovel, steel steps, announce desk, wood crate, cardboard box. Source:
bakedfiles bf01/02/03 (+ TLC 2009 `.cak` for chair/table/ladder).
`BANNON_WEAPONS` already has 10 data entries for these (pickup/swing/
stamina tax/break); the kendo/sledgehammer slots come from
`MatchCreator.tsx` under-ring slots. **Already extracted — do not
re-extract:** `barricade_modern_led.glb` 10,537,400 B / 48,448 tris
(from `bakedfile01.cak`) — wire as the usable guardrail; it also covers
the Chainsaw Gnarly guardrail. Chainsaw Gnarly set itself: no direct
URL, do not buy unasked — composite from in-hand chair/bat/thumbtack/
barricade; spiked 2×4 + skewers are small original builds only if
Gnarly proves unpullable.

Not in hand, pullable free (not built): DUST Weapons Pack (SMashZ,
free Patreon attachment — Unreal Table, Dominik's Hammer, Flash
Grenade, Attitude Era Ladder; only hammer + grenade have no stock
equivalent) needs a logged-in browser fetch — parent to arrange, no
paywall to bypass. Mega batch (Chair Variants, Lightsaber, JCW, Tribute)
needs a Mega client. Paid packs (Blood & Ash, Halloween Hardware, etc.)
are on the one-time paid list — wait for free or pay later, do not keep
checking (owner rule).

## 2. Cages

Draft brick: `BANNON_CAGES.html` (extracted script `node --check`
clean). Structures are ARENA PARTS (freely placeable, per the ring-steps
precedent), not ring-kit GLBs. Colliders are built from the loaded GLB
at attach time (Rapier trimesh for fence/roof, fixed cuboid walls from
mesh bounds, door as a kinematic body); `.hkt` files are reference for
shape class only. **No dimension is hardcoded in the brick** — cell
height, panel layout, door position and entry intervals come from the
extracted GLB / decoded `MatchCreatorTables.jsfb` at load time, because
none is published anywhere.

| Cage | Source in hand (verified this lane unless noted) | Brick status | Extraction step (VM-only) |
|---|---|---|---|
| Elimination Chamber | `arenas-free-pack-1-rev.zip` → `Rev_Free_Pack_2026.cak` 532,799,912 B + profile slot 183, 566 B, ALICIA TAYLOR — profile text re-read this lane | extract-pending | Aurora CAK Foundry / `unarc` → YOBJ → GLB; also Props 2511 + 6312 (two Chamber generations) |
| Hell in a Cell | `hell-in-a-cell-2009.zip` → `RedWolf_5_HIAC09.cak` 75,634,723 B + profile slot 905, 509 B, MIKE ROME, ATTITUDE ERA SCRATCH LOGO — profile text re-read this lane | extract-pending | Same lane, second |
| TLC 2009 | `tlc-2009-ses.zip` (RAR5) → `TLC2009_SEs.cak` 148,970,023 B + profile slot 888, 550 B + `TLC2009.propsprofile` 2,726 B — archive listing re-verified via 7z this lane | extract-pending | Same lane, third; **unrar first** (see §5.2) |
| Steel cage (classic) | No separate file; stock in bakedfiles | extract-pending | Extract stock cage from bf01/02/03 first; fallback only if that fails: CLASSIC STEEL CAGE MOD V2 (PWM, not pulled). Do not build before the bakedfile check. |
| Octagon cage (Bannon-built) | `bannon-rings-6-8/glb/eightsided_cage.glb`, 660 tris verified this lane | built (cross-ref) | Owned by `BANNON_RING_NSIDED.html`; not rebuilt here |

Interaction wiring (drafted as state-machine shapes, not live code):
Chamber pod doors + timed entry — `chamberStart(intervalSec)` takes
the decoded `EntranceInterval` as a parameter and **refuses to run
without it** (logs the Batch A1 blocker) instead of inventing an
interval. HIAC: enclosure collider, climb-the-cell, fight-on-top,
fall-through-roof, door; win is plain pin/submission inside the cell —
**HIAC has no HUD/minigame file in the registry; do not invent one.**
Steel cage: climb-out / force-out / cage-escape minigame; `cageEscapeCheck()`
reports `live:false` until the GLB + live multi-man exist. TLC: reuse
the `.propsprofile` placements; ladder-climb + grab-hanging + table-break
checks live in the MITB / win-check work (§3–§4).
Reskin: all to Bannon canon (no WWE branding ships). Brand assignment
for Chamber (→ OCTAGON proposed) and HIAC (→ any brand) is **not
owner-confirmed — do not assign**. OG Chamber zip is dead HTML 404
(1,652 B) — do not re-attempt.

Discrepancy found this lane (rings GLBs): the on-disk six/eight-sided
GLBs are larger than `WIRING_PLAN.md` cited (e.g. `sixsided_aaa.glb`
98,900 B vs 77,384 B; `eightsided_cage.glb` 76,932 B vs 60,308 B) and
now carry `TEXCOORD_0` (UVs). Tri counts parsed from the GLB accessors
match the plan exactly (864 / 864 / 864 / 1,140 / 660, plus
`faceclub_ring.glb` 864). Conclusion: the GLBs were rebuilt with UVs
since the plan was written; the plan's "no UVs, colour-only rebrand"
note (§7.3) is stale — canvas mat/apron art is now possible. The
plan's other open items stand: hex scale (true 18 ft does not contain
the 7×5 m rect — owner call), steps baked backwards (rebuild), fence
2.40 m vs `octagon.json` 175.3 cm, octagon mat 106.7 vs 91.4 cm.

Build-only cages (not in 2K26 files, only if wanted): Punjabi Prison
(2K25 mod, Mega), Ultimate X (2K24 mod), Dumpster (2K25/2K24 mods),
War Games (check bakedfiles / `MatchCreatorTables.jsfb` first; build =
two ring-kit GLBs + cage, reuse — do not remodel the ring).

## 3. Money in the Bank

Draft brick: `BANNON_MITB.html` (extracted script `node --check` clean).
This is the BUILD ONLY half (§6.4 of the match-types plan): holder
persistence + cash-in flow in `BANNON_UNIVERSE`. The rules half is
extract/decode, not built here.

| MITB piece | Status |
|---|---|
| Ladder match type `mitb_ladder`, win `GrabHangingObject` | In repo registry (33 types); brick rule default `{pin:false, grabHanging:true}` (PR #174, unmerged) |
| `Ladder_Minigame.jsfb`, `MITB_CashIn_Notification_Layout.jsfb` | Catalogued, not extracted — extract, don't redesign |
| `MITB_PresetBriefcaseThumbnails.jsfb` (112 B, bf01) + `MrMoneySettings.jsfb` (84 B, bf01) | **Not decoded** — Batch A1, same jsfb walker, minutes of work; values not in hand |
| `UNI_Action_0146–0148` Cash-In (of 167 Universe actions) | In repo registry; action contents inside unextracted `.jsfb` |
| Per-show slots: up to 2 briefcases / 8 titles per show | Structure in `BANNON_CREATE_SHOW_2K26`; values in `UniverseData.jsfb` (A1) |
| Briefcase geometry | **Not extracted** — bf01/02/03 belt/MITB geometry (2.3 GB); extract, do NOT model a briefcase |
| Ladder mesh | TLC 2009 `.cak` (W3) or DUST Attitude Era Ladder (browser fetch) |
| Holder persistence (BUILD ONLY) | **Drafted**: `awardBriefcase` / `holderFor` / `loadHolders`, localStorage `bannon_mitb_holders_v1`, fields holder / briefcaseId (men's/women's) / wonShow / wonDate / cashedIn / cashInResult |
| Cash-in flow (BUILD ONLY) | **Drafted, sim first**: `cashIn()` checks holder → **refuses while eligibility is undecided** (pending `UniverseData.jsfb` + `UNI_Action_0146–0148` decode) → interrupt after a title match, champion-weakened flag (boolean only — magnitude from decoded values, not invented) → resolve via existing sim `applyResult` → `recordCashInResult()` records won/lost. Failed-cash-in keeps-or-loses-the-case follows the decoded rule; until then a failed cash-in conservatively marks the case spent (recorded in the brick). |
| Live ladder-climb / grab win check (BUILD ONLY) | **Spec only**: `ladderGrabCheck()` reports `live:false` — needs live multi-man + extracted ladder/briefcase geometry. A MITB ladder match is a multi-man match; it cannot play live before §4.1. |
| Entrance flavour | In repo already: `mitb-briefcase` / `mitb-cashin` poses (`EntranceEditor.tsx`) — flavour only, no logic |

`applyDecodedRules()` in the brick is the landing hook for the A1
decode output — it only fills slots the decode actually earns.

## 4. The 33 match types

Companion file: `bannon-wiring-weapons-cages-mitb/BANNON_2K26_MATCHTYPES_WIRING.json`
(validated: 33 types, unique ids, 15 win conditions).
Source data: `assets/matchtypes/wwe2k26-match-types.json` (22 KB, on
main) + `tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html` (PR #174, open,
unmerged, not appended). **Per-type rule values are NOT in any of these
files** — they live in `MatchCreatorTables.jsfb` (73,280 B, bf02 Tier 0).
Decode it first (Batch A1 / W1); do not invent values. The wiring JSON
is a companion for the landing PR (`assets/matchtypes/
wwe2k26-match-types-wiring.json`); it replaces neither the data file nor
the brick.

### 4.1 Live vs simulated vs definition-only

| Play status | Count | Types |
|---|---|---|
| **Live as 1v1 rulesets today** (`liveWinCheck:true`) | 4 | Singles, Submission, Falls Count Anywhere, Extreme Rules |
| **Simulated** (card type + `simMatch`/`applyResult`, not live) | 29 | All tags, triple threat, fatal 4-way, 5–8-man, Royal Rumble, Elimination Chamber, WarGames, MITB/Ladder, Steel Cage, HIAC, Inferno, Ambulance, Casket, Last Man Standing, I Quit, Iron Man, 3 Stages of Hell, First Blood, Table, Finisher Match, Gauntlet, Dumpster, Underground, Battle Royal |
| **Definition-only** (brick registration only, no live or sim win handling) | 0 as a play status | None — all 33 register and sim as card types. The definition-only layer is the *rules*: 15 types carry `rulesPending2k26` (see §4.2). |

Live-1v1 grounding: the native engine has `standard` and `hardcore`
only; pin/submission, KO (opt-in), DQ, count-out and rope break exist
live. Extreme Rules and Falls Count Anywhere map onto the native
hardcore ruleset; Submission maps onto the live submission path. Every
other win check is a name in the brick only: `GrabHangingObject`,
`ClimbOutOfTheCage` / `ForceOutOfTheCage`, `TrapInObject`, `TableBreak`,
`FirstBlood`, `CatchOnFire`, `IQuit`, `Ironman` scoring, `LastManStanding`
10-count, `OverTheTopRope` elimination.

### 4.2 Rule values

| Rules status | Count | Types |
|---|---|---|
| `definition-default` (brick `RULE_DEFAULTS`, definition-derived) | 18 | Extreme Rules, Falls Count Anywhere, Submission, Iron Man, Royal Rumble, Battle Royal, Last Man Standing, I Quit, Inferno, Ambulance, Casket, Dumpster, MITB/Ladder, Steel Cage, First Blood, Table, Finisher Match, Underground |
| `pending-2k26` (`rulesPending2k26`, clears on the A1 decode) | 15 | Singles, Tag 2v2, 6-Man Tag, Handicap 2v3, Triple Threat, Fatal 4-Way, 5-Man, 6-Man, 7-Man, 8-Man, Elimination Chamber, WarGames, HIAC, 3 Stages of Hell, Gauntlet |

**Count discrepancy to verify on the VM:** part-matchtypes §2 says
`RULE_DEFAULTS` covers 17 types, but the enumerated list in the same
section names 18 (the list above). 18 + 15 = 33, so this record follows
the enumerated list; verify against the brick file at landing and do
not silently "fix" the count here. Also recorded in the JSON.

16 rule-setting names, 5 env settings (`DefaultFinisher`,
`DefaultHealth`, `HIACType`, `SteelCageType`, `UndergroundSpectators`),
11 minigames, 9 online match-data files — all names in hand, values
pending the decode. MyGM's 8 new match types are NOT in the 33 — their
names live inside undecoded `GMMode/` tables; decode
`BookingAssetData.jsfb` / `Params.jsfb` / `MatchVisualization.jsfb`
first and check overlap (they may already be the 5/6/8-way entries).
Do not guess them.

### 4.3 Build-only match work (complete list — nothing else)

1. Live multi-man engine (tag, triple threat, fatal 4-way, 5–8-man,
   Rumble timed entries, Chamber pods, WarGames two-ring).
2. Live win-condition checks, one per win condition (ladder-grab and
   cage-escape first — they serve MITB + Steel Cage + Chamber).
3. Cage/cell/chamber colliders + interaction wiring (§2).
4. MITB cash-in state + flow (§3).
5. Bannon-canon reskins + Bannon-only presentation.

## 5. What is VM-only / blocked (do not claim done)

| # | Item | Blocker / exact handoff |
|---|---|---|
| V1 | Tier 0 decode: `MatchCreatorTables.jsfb` 73,280 B + `UniverseData.jsfb` 238,456 B + MITB tiny files 112 B + 84 B + rest of A1 | VM-only: inputs + walker lib live on the Oracle VM (`/data/2k/extracted/2k26-subsets/bakedfile02/`), not in this workspace. Commands in `VM_HANDOFF.md` §1 / `bannon-batch-A1-prep.md`. |
| V2 | `.mcd` → GLB conversion, 13 meshes | VM-only: needs `tools/mcd2glb/mcd.py` — **path unverified from here; verify-first step in the handoff**. Then per-mesh conversion, tri dump, decimation. |
| V3 | CAK extraction: Chamber 532.8 MB → HIAC 75.6 MB → TLC 149.0 MB | VM-only: Aurora CAK Foundry / `unarc`, YOBJ → GLB, disk 13–22 GB free per CAK. Do not commit raw `.cak`s. |
| V4 | Stock weapon + briefcase/belt extraction (bf01/02/03, 2.3 GB) | VM-only, one CAK at a time. |
| V5 | Branch → PR → merge → append → `phone_play` | VM-only: `gh` not logged in here; private repo; git push of binaries needs the git-auth machine (PAT task already in flight per the 100% lane). Proposed branches: `muse/weapons-2k26-mcd`, `muse/cages-2k26-cak`, `muse/mitb-wiring`, `muse/tier0-bf02-decodes` — all vs `muse/web-upgrade`, CHECKPOINT first, add-only, no force. |
| V6 | TLC `.propsprofile` rows | **Not re-verified this lane**: no `unrar` in this sandbox; 7z fails on this RAR5 ("Unsupported Method"). Re-read on the VM with `unrar` before wiring placements. |
| V7 | DUST Weapons Pack pull | Browser-only: free Patreon attachment behind a login — parent to arrange. No paywall to bypass. |
| V8 | Mega batch (Chair Variants, Lightsaber, JCW, Tribute) | Needs a Mega client; free, transfer quotas mean multiple sessions. |
| V9 | `tools/mcd2glb/mcd.py`, match-types JSON/brick, jsfb walker | Not verifiable from this workspace (repo/VM only) — cited from prior lanes, verify-first on the VM. |
| V10 | Live multi-man + live win checks + colliders on extracted geometry | Build-only work, ordered after V1–V4 (needs decoded values + extracted GLBs). |

## 6. Verification done this lane

- `unzip -l` on all 6 weapon packs + Enzo archive: all 13 `.mcd`
  sizes match the prior lane exactly (§1.1); microphone `.mtls`/`.hkt`/
  `.dds` confirmed.
- `unzip -l` / `7z l` on the 3 cage packs: `.cak` sizes match
  (532,799,912 / 75,634,723 / 148,970,023 B); Rev profile (slot 183)
  and HIAC profile (slot 905) text re-read from the archives.
- GLB accessor parse of the 5 built ring/cage GLBs: tris 864 / 864 /
  864 / 1,140 / 660 — match `WIRING_PLAN.md` exactly; UVs now present
  (see §2 discrepancy note).
- `node --check` clean on the extracted `<script>` of all three draft
  bricks; `BANNON_2K26_MATCHTYPES_WIRING.json` parses, 33 unique ids,
  counts reconcile (4 live / 29 simulated; 18 defaults / 15 pending).
- NOT verified here (see §5): repo files, `mcd.py`, walker, TLC
  propsprofile rows, any browser/live-build behaviour. No `phone_play`,
  no in-browser test — the bricks are stub-level drafts until the VM
  harness runs them (`ring_2k_truth.cjs` pattern + `arena_catalog_capture.cjs`).

## 7. Do NOT do

Remodel any stock 2K26 weapon/cage; model a briefcase; re-attempt the
dead OG Chamber zip (Drive 404, dead twice); bypass the ChucketCharls64
six-sided Patreon ($5/mo — owner call) or any paywall; buy anything
unasked; copy Def Jam / AKI / Tekken / VPW2-decomp code or assets
(VPW2-decomp has no licence — reference only; Def Jam recomp is
GPL-3.0 — keep derived code licence-marked). Do not invent per-type
rule values, entry intervals, cell variants, MyGM type names, or damage
numbers — every one of those has a named decode/extraction that earns it.
