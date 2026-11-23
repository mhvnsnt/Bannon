# Bannon — put together like 2K26? Audit: weapons / cages / physics / camera / deploy

Date: 2026-11-22. Repo: `mhvnsnt/Bannon` (private), head cited `eb352e4` (PR #357 merged 2026-11-22 16:45 UTC).
Method: read-only audit of the workspace lanes. No repo clone here (`gh` not authed in this
sandbox), no `/data/2k`, no live browser, no `phone_play` run — so nothing below was fixed
in the repo. What *was* done here: re-verified the weapon GLBs on disk (totals recomputed),
and produced a ready-to-apply deploy patch (§9) plus per-weapon phone targets (§1.5).
Every number is labelled **measured** (a file/census in hand), **stated** (prose in a handoff
doc, no file behind it), or **arithmetic** (my calculation — not a measurement).
Anything not in the files is labelled UNKNOWN, not invented.

Owner question, 2026-11-22: *what else about the game needs to be fully put together just
like the WWE 2K26 code?* Answer in one line: **almost everything in scope.**
The only parts already put together like 2K26 are the 2K26 ring-kit geometry itself
(17 GLBs, real textures/scale/skinning) and one live clip (the chop, motion 4662).
Everything else in this report — weapons, cages, physics/colliders, camera, crowd,
deploy/phone — is data-only, definition-only, draft-brick-only, extract-pending, or
unverified in the live build.

## 0. Scoreboard

| Area | 2K26 bar | Bannon now | Verdict |
|---|---|---|---|
| Weapons — 13 mod `.mcd` meshes | Real mesh + `.dds` textures + `.hkt` collision + PropConfig, wired to pickup/swing/break | 13 GLBs converted in workspace (470,729 tris, 24,107,724 B), WebPs done (64/64), **not in repo, not wired, not decimated** | NOT put together |
| Weapons — stock 2K26 (12 slots) | Stock chair/table/ladder/kendo/sledge/bat/barbwire bat/shovel/steps/announce desk/crate/box in bf01/02/03 | Data entries only (`BANNON_WEAPONS`, 10 entries, procedural meshes) | NOT put together |
| Cages — Chamber / HIAC / TLC / steel cage | Real structure geometry + rule values from `MatchCreatorTables.jsfb` | `.cak` packs on disk, **0 GLBs extracted**; rules pending A1 decode | NOT put together |
| Cages — hex / octagon (build-only) | n/a (not in 2K26) — must match real TNA / UFC spec | GLBs built, 0 textures, 0 joints, wrong scale/centre, fence height open | NOT put together |
| Physics — ring colliders | Havok `.hkt` per part; rope = simulated, barricade = breakable wall | Rapier 0.14.0 pinned; trimesh baked from every mesh ignoring visibility; rope chains only; barricade break animation invisible | PARTLY — see §3 |
| Physics — weapons | Loose weapons are physics bodies: pick up / throw / place / break, debris persists | No Rapier weapon bodies; only per-GLB AABBs measured; throw/place/break verbs are draft-brick logic only | NOT put together |
| Camera | `director2_wwe.iff` (1.78 MB) + GhostWriter `CameraPresets` | Director file missing (score 0); live presets unverified; hex/oct scale factors are arithmetic only | NOT put together |
| Crowd | Thousands of fans, near articulated / far cheap | Procedural instanced fans; FIX 3 unverified; no impostors; 198k unreconciled | NOT put together |
| Deploy / phone / PWA | — | `WHOLE_DIRS` still just `["assets/moves/clips","assets/mocap"]` at `eb352e4`; kit/weapons/cages dirs missing; fresh `phone_play` census blocked; CI/Pages frozen | NOT put together |
| Combat / animations (context) | Full moveset-driven combat, timing from clip impact frame | 1v1 only; ONE clip live (chop 4662); 97/4,829 clips landed | NOT put together |

Standing rules carried through (do not re-litigate in a fix PR): extract first, build only
what is genuinely NOT in the 2K26 files; do not remodel stock 2K26 weapons/cages; do not
model a briefcase; do not commit raw `.cak`s (GLB + JSON only); do not bypass paywalls
(ChucketCharls64 six-sided $5/mo, DUST is free but login-gated — fetch, don't bypass);
do not buy anything unasked; do not copy Def Jam / AKI / Tekken / VPW2-decomp code or assets;
branch → PR, CHECKPOINT first, add-only, no force pushes; a batch counts as done only when
merged AND appended AND phone-verified (`phone_play` census + `report.json` + textured
look-check). "Cracked" means already cracked/decoded/extracted — NOT leaked SDKs.

---

## 1. Weapons

### 1.1 What is broken

**The 13 converted meshes exist only in this workspace — not in the repo, not wired, not
phone-safe.** Re-verified on disk this lane (`~/workspace/bannon-weapons-glb/glb/`):
13/13 GLBs parse (glTF magic + declared length == actual length), **24,107,724 B total,
470,729 tris** — confirming the wired record's corrected total. Note: `INVENTORY.md` in
the same directory still says "20,543,216 B total" — that total is wrong by 3,564,508 B;
the per-file rows (which sum to 24,107,724 B) are correct. Fix the INVENTORY total in the
landing PR; do not re-derive it.

| Prop | GLB | Bytes | Tris | Meshes | Notes |
|---|---|---|---|---|---|
| 0005 table | `0005_table.glb` | 2,167,232 | 40,989 | 3 | Chair-bundle **without** Legos variant converted; with-Legos variant NOT converted |
| 0046 safety cone / barbed-wire trampoline | `0046_safety_cone.glb` | 6,874,460 | **142,433** | 1 | 30% of the whole weapon set; ~23% of the 617k live-build tri budget alone |
| 4112 kendo stick | `4112_kendo_stick.glb` | 263,172 | 3,728 | 3 | Lighter variation converted; darker variation 2 NOT converted |
| 4124 icepick (clown horn) | `4124_icepick.glb` | 50,920 | 1,312 | 1 | `Clown_Horn_nrm.dds` decodes 262×265 (non-power-of-two) — flag in landing PR |
| 4125 clown shoe | `4125_clown_shoe.glb` | 200,364 | 4,126 | 1 | — |
| 4128 crowbar (juggling pin) | `4128_crowbar.glb` | 17,236 | 272 | 1 | PropConfig type name is `Wrench`, not Crowbar — the 2K type drives break behaviour, not the mesh name |
| 4328 Royal Rumble chair | `4328_rr_chair.glb` | 726,144 | 13,922 | 3 | Black colourway converted; blue/brown NOT converted |
| 4412 large door | `4412_large_door.glb` | 6,854,496 | **146,073** | 3 | 31% of the weapon set; ~24% of the 617k budget alone |
| 6333 guitar (Elias) | `6333_guitar.glb` | 3,223,056 | 70,703 | 3 | PropConfig type name is `Chair`; light-tube crutch variant NOT converted |
| 9299 casket | `9299_casket.glb` | 3,652,492 | 46,054 | 12 | 10 of the 12 meshes are `*_Col` collision boxes; render meshes are `Casket_b` + `Casket_b_dup2` only. Stock repo tool silently dropped the 45,024-tri main mesh (same-name dedup last-win) — local `mcd2glb_dup.py` fix kept it. Upstream gap to file against the repo tool; do NOT re-run the stock tool on the casket |
| 9426 thumbtack | `9426_thumbtack.glb` | 9,228 | 109 | 1 | AABB Y extent measures **0.000** in file frame (flat) — verify orientation at load, do not assume up-axis |
| 9431 thumbtacks pouch | `9431_thumbtacks_pouch.glb` | 42,336 | 596 | 2 | — |
| 7962 microphone | `7962_microphone.glb` | 26,588 | 412 | 1 | **SKINNED** (1 joint) — loader must carry JOINTS_0/WEIGHTS_0 through, as with the ring kit |
| **Total** | | **24,107,724** | **470,729** | | 0046 + 4412 = 288,506 tris, **61% of the set** |

What *is* done (workspace only): textures — 64/64 DDS → WebP, 0 failed
(151,271,892 B DDS → 35,655,744 B WebP, colour q90 / normal lossless; 47 unique of 64,
15 duplicate groups, deduped 24,524,658 B — loader/deploy must dedupe by md5, do not ship
17 copies of the same texture). Largest normals are 4096² (0046 `legs_nrm`/`mat_nrm`
4,721,198 B each, identical content — one file after dedupe; phone pass downscales 4096²
normals to 1024 max). Colliders — per-GLB AABBs measured into `BANNON_WEAPONS_2K26.html`
(MEASURED_2K26); **AABB is not a collider** (see §3.3). Brick — all 13 `mesh-ready` in
`BANNON_WEAPONS_2K26.html` (`node --check` clean), but `status()` still reports meshReady 0
until a GLB actually loads at runtime (it counts the load cache, not the table) — existing
design, not a regression. All 13 GLBs carry **0 embedded images** — textures are sidecar
WebPs; a grey weapon render is below the bar (owner correction) — embed or reference them
at landing, do not show untextured.

What is NOT done: the GLBs are not in the repo (`assets/reference/wwe2k26/glb/weapons/`
does not exist on main at `eb352e4`); the WebPs are not in the repo; the dir is in
**neither** deploy list (§6); no Rapier collider per weapon (§3.3); no decimation
(§1.5); no live pickup/swing/break wiring — `BANNON_WEAPONS` is 10 data entries
(procedural meshes) and the draft brick is not appended to `BANNON_v150.html`.

### 1.2 What 2K26 does

One prop = `.mcd` mesh + `.mtls` material + `.dds` textures + `.hkt` Havok collision +
PropConfig `.jsfb` (placement/config: `state_definitions`, `anim_definitions`,
`interaction_definitions`, `dimensions`, `sfx/vfx_definitions`, `bone_rotation`).
Breakable props are multi-mesh by design (table 3, door 3, casket 12, guitar 3) — separate
pieces with a break plane, not one solid mesh. The 2K prop-type name drives break behaviour,
not the mesh name (a door IS a `Table`-type prop; a guitar IS a `Chair`-type prop).
PropConfig decoded `.json` exists in hand for **5 props** (0005, 0046, 6333, 4412, 4128);
`.jsfb`-only (undecoded, 580–3,376 B each) for **5 more** (4112, 4124, 4328, 4125, 9299);
**none for 3** (9426, 9431, 7962). `dimensions {x:80, y:71, z:240}` for table AND door —
units unstated in the file, plausibly cm, NOT converted (GLB table AABB is 2.13 m long vs
240 file units — do not assert cm). State IDs 15150–15157 recur across all five decoded
props (a shared state enum).

### 1.3 Stock 2K26 weapons — extract-pending (do NOT build)

12 slots, in bf01/02/03, not extracted: steel chair, table, ladder, kendo stick,
sledgehammer, baseball bat, barbwire bat, shovel, steel steps, announce desk, wood crate,
cardboard box. Plus MITB briefcase + belt geometry (2.3 GB in bf01/02/03, not extracted).
Barricade/guardrail is the one stock prop already extracted (10,537,400 B / 48,448 tris).
Announce table: `Props/0006_Announcer_Table/0006_Announcer_Table.mcd` (534,088 B) +
PropConfig.jsfb (1,120 B); cover is a **separate mesh** `0007_Announcer_Table_Cover.mcd`
(112,928 B). Variants `4400_Announcer_Table_19`, `4407_AT_22` + `4408_AT_Cover_22` +
`4409_AT_Monitor_22`. Bannon UE slot default is 240×75×76 cm — quote it as "Bannon UE slot
default", never as "2K26 mesh measured", until the `.mcd` is measured.

### 1.4 Not in hand — pull first, build only as fallback

- **DUST Weapons Pack** (SMashZ, free Patreon post, attachment behind a login — NO paywall
  to bypass): Unreal Table, Dominik's Hammer, Flash Grenade, Attitude Era Ladder. **Only the
  hammer + flash grenade have no stock 2K26 equivalent** — DUST is their only source.
  Needs a logged-in browser fetch (parent to arrange; subagent cannot do browser sign-in).
  Fallbacks if the fetch fails: hammer = reskin of the stock sledgehammer mesh; grenade =
  small original build. Table/ladder are stock — extract anyway.
- **Mega batch** (free, Mega-blocked — no client set up): Chair Variants (42 files / 35 MB,
  `.dds` + PNGs + `.mtls`, Mega `XrARhAhL`), Lightsaber Pack (`QfVQmYqb`, novelty, lowest
  priority), T-MAX_X-H JCW Arena + Weapons (`kgthxKSD`), Tribute move packs (426 MB /
  317.5 MB). Needs `megatools`/`mega-cmd` or a browser agent with a free Mega account;
  free-tier transfer quotas mean multiple sessions.
- **Chainsaw Gnarly set** (thumbtack chair, spiked 2×4, thumbtack bat, loose thumbtacks,
  wooden skewers, usable guardrail): direct URL not found, price/link not verified — do NOT
  buy unasked. Do not build from scratch: loose thumbtacks are in hand (§1.1), guardrail is
  extracted, thumbtack chair/bat = in-hand chair (4328) + stock bat + thumbtack mesh (9426)
  composited. Spiked 2×4 + wooden skewers = small original builds ONLY if Gnarly cannot be pulled.
- **Paid-list-only, do NOT keep checking** (owner rule): JustSMash Blood & Ash, Halloween
  Hardware, Street Fight Arsenal, Ringside Weapons Pack, Steel Steps Pack, Glass Weapons,
  Custom Weapons V1, Barbed Wire Mayhem; Prince bracelet tacks ($10/mo — thumbtacks already
  in hand; a variant is a re-skin, not a new build). Wait for free or pay later.

### 1.5 The fix — weapons

**Fixable here: NO repo fix was possible** (no clone, no `gh` auth, no `/data/2k`).
What this lane did fix here: re-verified totals (§1.1) and set the phone targets below.
**Exact VM step** (branch `muse/weapons-2k26-mcd` vs `muse/web-upgrade`, CHECKPOINT first):
1. Copy the 13 GLBs to `assets/reference/wwe2k26/glb/weapons/` + WebPs to
   `.../weapons/webp/` by VM git push (binaries, 24.1 MB + 24.5 MB deduped — text push
   cannot carry them). Copy `BANNON_WEAPONS_2K26.html` to `tools/bricks-2k26/`.
2. Add the dir to BOTH deploy lists (§9 patch — weapons lines included).
3. Decimate BEFORE wiring to phone, or gate 0046/4412 out of the phone build. Proposed
   phone targets (targets, NOT measured — run `optimize_gltf --mode=simplify` trials on
   copies first, exactly as the rope/barricade trials in §4h of the quality doc; the tool's
   error-0.001 floor stopped rope at 980/span and barricade at 35,551, so these targets
   may need looser error / per-mesh simplify / procedural rebuild — do not claim them
   until a trial lands them):

| Prop | Now (tris) | Phone target | Tool / note |
|---|---|---|---|
| 0046 safety cone | 142,433 | ~15,000 | `optimize_gltf --mode=simplify --tris=15000 --min=0`; 1 mesh, 0 skins — static, `--mode=full` also allowed |
| 4412 large door | 146,073 | ~15,000 | Same; breakable = 3 meshes, keep piece split (do not `join()` across pieces) |
| 6333 guitar | 70,703 | ~12,000 | Simplify; keep 3-mesh split |
| 9299 casket | 46,054 | ~15,000 | Simplify render meshes only; `*_Col` boxes are colliders, not render geometry — loader must skip them for rendering |
| 0005 table | 40,989 | ~12,000 | Simplify; keep 3-mesh split |
| 4328 RR chair | 13,922 | ~8,000 | Simplify |
| 4112 kendo / 4124 icepick / 4125 shoe / 4128 crowbar / 9426 tack / 9431 pouch / 7962 mic | 3,728 / 1,312 / 4,126 / 272 / 109 / 596 / 412 | keep | Already small; mic is skinned — simplify only with fingerprint verify (joints/prims unchanged) |
| **Set total** | **470,729** | **~88,000** | Still ~59% of the whole ~150k phone budget if all carried at once — **do not load all 13 in a match**; load per-match weapon set only (under-ring slots + placed props), same as 2K26 |

4. Decode the 5 `.jsfb`-only PropConfigs with the A1 walker (small files, no VM extraction
   needed to fetch them — they sit beside the `.mcd` in the same zips); confirm whether
   9426/9431/7962 have configs under another name. Feed `dimensions` + prop-type names
   into the brick (do not assert the units).
5. Map onto the 10 `BANNON_WEAPONS` entries + `MatchCreator.tsx` under-ring slots
   (chair / table / kendo / sledgehammer / bat). Wire the CPW verbs (§3.3) after the
   colliders land. Fresh `phone_play` census + `report.json` + textured look-check.
   Correct `bannon-weapons-glb/INVENTORY.md` total 20,543,216 → **24,107,724** in the same PR.
6. Stock extraction (separate lane, one CAK at a time, 13–22 GB free each): bf01/02/03
   chair/table/ladder/sledge/bat/barbwire/shovel/steps/desk/crate/box + briefcase/belts,
   `.mcd` → GLB (with the casket dup fix if a stock mesh hits the same defect),
   `.dds` → WebP by the §1.1 method, `.hkt` → Rapier rebuilt (never shipped).

---

## 2. Cages

### 2.1 What is broken — 0 cage GLBs exist

| Cage | Source in hand (re-verified sizes) | Status |
|---|---|---|
| Elimination Chamber | `arenas-free-pack-1-rev.zip` → `Rev_Free_Pack_2026.cak` **532,799,912 B**; profile 566 B, slot 183, announcer ALICIA TAYLOR; props 2511 + 6312 | **extract-pending** — 0 GLB |
| Hell in a Cell | `hell-in-a-cell-2009.zip` → `RedWolf_5_HIAC09.cak` **75,634,723 B**; profile 509 B, slot 905, announcer MIKE ROME | **extract-pending** — 0 GLB |
| TLC | `tlc-2009-ses.zip` (RAR5 despite `.zip` name) → `TLC2009_SEs.cak` **148,970,023 B**; profile 550 B, slot 888; `TLC2009.propsprofile` 2,726 B | **extract-pending** — 0 GLB. VM must have `unrar`: this sandbox has none and 7z cannot extract RAR5 (Unsupported Method). Prior lane's `.propsprofile` rows are cited, NOT re-verified |
| Steel cage (classic) | No separate file; stock in bakedfiles | **extract-pending** — no file in hand |
| UFC octagon cage | Built GLB `bannon-rings-6-8/glb/eightsided_cage.glb`, 660 tris verified | Built, NOT wired (see §2.3) |
| OG Chamber zip | `og-elimination-chamber-fixed.zip` — dead HTML 1,652 B, Drive 404 | **Dead, confirmed twice. Do not re-attempt. Do not build a Chamber because this link is dead** — Chamber is in hand via the Rev pack |

Draft brick `BANNON_CAGES.html` exists in workspace (`node --check` clean). Colliders /
interactions are specified as GLB-derived at load; `chamberStart()` refuses without a
decoded `EntranceInterval` rather than inventing one; no HIAC minigame invented (none
exists in the registry — win is plain pin/sub inside the cell). The brick is NOT in the
repo and NOT appended — it cannot run until the geometry exists.

### 2.2 What 2K26 does

Chamber = structure + pods + entrance queue with a decoded `EntranceInterval`;
HIAC = roofed cell with climb / fight-on-top / fall-through-roof / door; TLC = tables +
ladders + chairs as stock props with `TableBreak` / `GrabHangingObject` win verbs;
steel cage = climb-out / force-out / pin-sub. Rule VALUES (DQ, count-out, rope break,
time limit, entrance interval, `HIACType` / `SteelCageType` variants) live ONLY in
`MatchCreatorTables.jsfb` (73,280 B, bf02 Tier 0, Batch A1) — **do not invent them**.
15 of the 33 match types are `rulesPending2k26` until that decode. MITB tiny files
(`MITB_PresetBriefcaseThumbnails.jsfb` 112 B + `MrMoneySettings.jsfb` 84 B, bf01) and
`UniverseData.jsfb` (238,456 B, cash-in eligibility `UNI_Action_0146–0148`) are likewise
VM-only; cash-in stays refused-by-design until decoded.

### 2.3 Build-only cages/rings — built, but below the bar and unwired

| GLB | Tris | What's wrong vs the real spec |
|---|---|---|
| `sixsided_aaa` / `sixsided_impact` / `sixsided_bannon` | 864 each | **0 textures, 0 joints**; ~0.9 m too wide (6.369 m vs TNA 18 ft / 5.486 m corner-to-corner); off-centre +0.09 m; rope heights are TNA (0.508/0.965/1.422 m) not 2K (0.46/0.91/1.37 m); whole ring baked into 6 meshes — no separate turnbuckle/apron/barricade pieces to swap/LOD |
| `eightsided_ring` (roped octagon) | 1,140 | **0 textures, 0 joints**; 10.034 m wide vs UFC 9.144 m; off-centre +0.23 m; no real source anywhere found — Bannon-original, labelled |
| `eightsided_cage` (octagon cage) | 660 | **0 textures, 0 joints**; fence **2.40 m** in GLB vs spec **1.753 m** (`octagon.json`) — open owner call: rebuild GLB at 1.753 m or re-spec to 240 cm; off-centre +0.23 m; `octagon_roped.json` matHeightCm 91.4 → **106.7** (matches the GLB — fix on landing) |
| `faceclub_ring` / `faceclub_arena` (Def Jam) | 864 / 7,719 | Real geometry, **0 mapped textures**; `@22BE.png` (512², SOUTH mat logo) + `@23F7.png` (768², tiled floor) exist but are unmapped — GS-slot match from `faceclub_batches.pkl` owed. Authentic scale kept (side 4.041 m, corner-to-corner 8.083 m, mat 1.05 m) — do NOT rescale real geometry; gameplay adaptation is DJV_SCALE ×1.20, labelled |
| `bannon_ring.glb` | 11,610 | **0 textures**, 60 meshes, bbox 7.1×6.7×5.1 m (6.7 m tall in its own frame — wrong frame); re-frame to 2K origin or retire in favour of the 2K26 kit |

Wiring owed for all of them (PR #389, open, awaiting Mars review): brick
`tools/ring/BANNON_RING_NSIDED.html`, creator picker, N-gon `BuildRing` in UE,
both deploy lists add `assets/reference/modhunt/glb/rings`, steps fix,
`octagon.json` props, LUCHA six-sided + roped-octagon arena specs. The 7 GLBs (~1.2 MB)
are NOT in PR #389 — text push cannot carry binaries; VM git-push follow-up owed.
Hex rope physics + Rapier collision + 6 corners + camera are not wired; port
`vendetta_ring.cpp` angle math (`360/sides`).

### 2.4 The fix — cages

**Exact VM step** (branch `muse/cages-2k26-cak` vs `muse/web-upgrade`, CHECKPOINT first):
1. Aurora CAK Foundry v1.7.5 (free; owner's install supplies Oodle; never edits an
   original `.cak`) — note: Aurora is **not available in this workspace**
   (`bannon-sdks/modding-tools/aurora-cak-foundry/` is an empty directory), and an
   earlier lane stopped on an execution-risk hold; the parent needs a direct user
   confirmation through the approval channel (or a VM run with that confirmation)
   before extraction proceeds. Do not re-run expecting a different result without it.
2. Extract in cage order: Rev Chamber → HIAC → TLC → WM42/20/30 → Colosseum → ERAS
   resume (`curl -C -`, ~1.06 GB left; do NOT re-download from scratch). ERAS RAR is
   suspect-truncated (`7z l`: "Unexpected end of archive") — `7z t` on the VM first.
3. YOBJ → GLB; per-mesh tri dump, then decimation targets (ring-kit plan method);
   re-skin to Bannon canon (no WWE/AAA/IMPACT branding ships). Land GLB + arena JSON
   only to `assets/reference/wwe2k26/glb/cages/`; add dir to BOTH deploy lists (§9).
   Roofed-cell Rapier collider + climb / fight-on-top / fall-through-roof / door on the
   extracted HIAC geometry; `HIACType` variants from the A1 decode, not assumed.
   Chamber pod doors + colliders; TLC placements from the re-read `.propsprofile`.
4. Steel cage: extract stock cage from bf01/02/03 FIRST. Fallback ONLY if that fails:
   CLASSIC STEEL CAGE MOD V2 (PWM, not pulled). Do NOT build a cage before the
   bakedfile check.
5. Build-only cages: wire PR #389's N-sided work; fix fence 1.753 m and mat 106.7 cm
   on landing; texture six/eight-sided from real sources only (TNA TIM PNGs for six-sided,
   2K26 rope/apron/mat textures for eight-sided, 2K26 LED/barricade textures for cage
   panels) + 26-joint rope spans + centre + rescale (5.486 m hex / 9.144 m oct).
   Replace six-sided with the real TNA ring (PHM decode, Ghidra on the VM — 160 TIM
   textures already decoded as real PNGs) or the ChucketCharls64 mod (owner call, $5/mo
   — do not bypass) when either lands; replace the octagon cage with the real Sketchfab
   MMA Octagon (wesamtufail, CC-BY, 3.7k tris — free Sketchfab login, browser task).
   **Do not show untextured renders again** (owner correction).
6. Owner calls still open (do not present as canon): Chamber → OCTAGON / HIAC → brand
   assignments (proposed only); six-sided brands beyond LUCHA (only LUCHA is
   owner-confirmed); roped-octagon brand (RISING vs IRONDOJO).
7. Other structures — check bakedfiles / `MatchCreatorTables.jsfb` BEFORE any build:
   War Games (not confirmed in 2K26; build = 2× ring-kit GLBs + cage, reuse, do not
   remodel the ring); Punjabi Prison (2K25 bamboo-cage mod on Mega, not pulled);
   Ultimate X (TNA 2K24 mod, not pulled — X-structure above the six-sided ring);
   Dumpster match (2K25/2K24 mods, not pulled). Casket match = rules + the casket prop
   (§1.1), not a new structure. Light-tube ropes / barbed-wire ropes / ring destruction
   (mat tear → boards → barbed-wire netting) are Bannon-original Ultra Violence systems
   (PR #118), not 2K26 features — build-only, design doc first.

---

## 3. Physics / colliders

### 3.1 What is broken

**Rapier is pinned at 0.14.0 (DI-04) — do NOT bump** (npm latest is 0.21.0 as of
2026-09-25). The pin is deliberate; what is missing is *use* of the pinned version's
features, not the version. Rapier features Bannon does not yet use: soft bodies
(ropes/cloth/deformable solids), snapshotting, cross-platform determinism, joint
constraints for ragdolls. Do not add Jolt / MuJoCo / Bullet to the web build (Jolt is
native/UE lane only; MuJoCo was rejected — a second engine serves no moves-standard need).

**`BPHYS.buildRingModel` bakes trimesh colliders from EVERY mesh in `arenaGroup` and does
NOT check visibility.** That is why the ring brick *removes* the procedural ring, stage,
truss, hung tron, barricades and floor plane in 2K mode instead of hiding them — a hidden
procedural ring would leave phantom colliders. It **skips InstancedMesh** (no per-instance
world transform — the old code baked a phantom unit-geometry copy at the ring centre) and
meshes named **`rope_*`** (2 added lines, identical in both HTML files — the only edit to
existing engine code in the ropes workstream). Consequences:
- Any decimated GLB is re-baked automatically (`BPHYS.rebuildRing()` runs after kit attach
  and after every apron/barricade/posts variant change) — no code change needed to re-bake,
  but the bake must still be re-verified: a decimated barricade/turnbuckle/post/apron/mat
  is a coarser wall/floor, and a heavily simplified panel can tunnel or clip at speed.
  **Do not decimate the mat (464 tris) or the floor (1,197 tris)** — fighters stand on them.
- A removed mesh removes its collider (a hole a body can fall / be thrown through); a
  renamed mesh can fall out of (or into) the `^rope` skip. The brick's `dress()` already
  removes GI / `_low` meshes — any decimation that adds/splits/renames a mesh must be
  checked against the `dress()` predicates and the `^rope` skip before it ships.
  `optimize_gltf --mode=full` must NOT be used on any ring file: `join()` merges
  primitives and changes the mesh count the collider bake and the `dress()` shadow rules see.
- Rope collision is NOT the visual mesh — it is the Rapier chains (`BANNON_ROPES_RAPIER`:
  12 chains, 7 dynamic ball nodes + 2 fixed turnbuckle anchors each, mass-spring rope law;
  `ropeHit()` / `pokeRopes()` for the kinematic fighter; headless `rope_rapier_truth.cjs`
  10/10 PASS). The visual rope is a 25-bone skinned span posed from the chains each frame
  (bone-u mapping 0.076 / 0.5 / 0.924, clamped; `ring_2k_truth.cjs` 68/68 — pure math, no
  DOM/THREE/GLB: it passes on a decimated rope even if the rope mesh is visibly broken,
  as long as the brick constants are unchanged; it is a placement gate, not a decimation gate).
  If simplification moves bone rest positions, changes the rest span, or flattens the tube,
  the mesh bows from the wrong rest shape or detaches from the turnbuckles; if `_root`
  stops being identity, the brick leaves the rope static (`pose = false`) while the chains
  still move — a frozen rope over live physics. The six/eight-sided stand-in ropes are
  rigid tubes (0 joints) — they cannot bow/whip/be posed from the chains at all.
- **Barricade break/tilt is broken in 2K mode and decimation does not fix it:** the triggers
  are safe (they read the `__barricades` records' x/z, remapped to the 2K line 6.2 / 8.6 /
  −8.5 m), but the break/tilt **animation still plays on the removed procedural geometry
  and is invisible**. "Full 2K barricade break physics belongs to the weapons/physics lane"
  — this lane. It is still owed: break the real 48,448-tri barricade GLB (or its decimated
  form) as Rapier bodies, not the deleted procedural one.

### 3.2 What 2K26 does

Havok `.hkt` collision per part (`.hkt` = reference only — **rebuild the collider in
Rapier, do not ship Havok data**). 2K26's own rope/barricade/cloth behaviour comes from its
proprietary engine (NBA 2K lineage), not from a public SDK — Bannon's Unreal lane is
Bannon's own choice, not 2K's stack. What Bannon must copy is the *contract*: one collider
per real part, at real scale, in the real place; deforming parts simulated, static parts
static; breakables as separate pieces.

### 3.3 Weapons physics — not built

- No Rapier body per weapon. Only AABBs (§1.1). The casket's 10 `*_Col` boxes are a
  starting point, not a collider set. The `.hkt` files sit beside the `.mcd` in the packs —
  rebuild from them, never ship them.
- CPW verbs not wired: **throw** a weapon (opponent can catch), **place / arrange furniture**
  (set up a table to lay an opponent on, set a chair so a suplex seats the opponent
  upside-down on it), **break** with thresholds (brooms < tables < chairs), **debris persists
  to end of match**. Bannon PR #118 covers light tubes, tables, Create-A-Weapon, overexertion,
  dive tiers, crowd throws — open. The draft `BANNON_MATCH_ENGINES.html` has the *logic*
  (`grabAttempt` / `trapAttempt` / `breakAttempt`, headless smoke test passed) — sim-mode
  only until the live `playMatch` tick hook lands; prove 4 live first (AKI cap), then 8,
  then 30 (50-person WarGames Tournament Turmoil exceeds every commercial reference: AKI 40,
  WE 30 — prove 30 live before promising 50).
- Loose weapons as Rapier bodies (ragdoll-on-throw interacting with them) is the CPW /
  Neckbreaker behaviour to copy; it is not in Bannon today.
- **Active ragdoll — open conflict, owner decision needed, do NOT silently reverse:**
  `docs/physics-pullin/README.md` records full active ragdoll as REJECTED for Bannon per
  the CPW study ("controls extremely clunky"); Bannon's validated model is classical
  animation + ragdoll at incapacitation. CPW and Neckbreaker both use ragdoll as the core
  feel, and the owner direction is euphoria-style active ragdoll on the 2K26 base, layered
  on top (LAYER, DON'T REPLACE — `docs/rig-mechanics/EUPHORIA_ENDORPHIN_RESEARCH.md`
  Phase 4). Owed: twin-body Rapier motors + SIMBICON balance, locomotion first; ragdoll
  dial A vs B and escape system (pick exactly one: button-mash vs timed-press vs reversal
  meter) are owner calls. Endorphin itself is closed/unbuyable (licensing ceased 2017,
  discontinued 2014) — the replacement is NOT built.
- Game-feel laws already pulled in — do NOT re-pull: trauma camera shake (Eiserloh,
  trauma 0..1, decay 1.2/s, shake = trauma², 33× smoother than old white noise),
  hit-stop `min(12, 2 + damage×slope + finisher?4 + ko?3)` frames, one impact router
  `routeImpact()`, DI-06 victim resistance (fresh 0.70× slam arc, gassed 1.0×), slow-mo
  finisher-KO (timeScale 0.08), `BPHYS.linkGrab` / `stepGrapple` / `launchSlam`,
  `physStrike`, two-bone IK + vendored `CCDIKSolver` (MIT) + `BANNON_GRIPIK`, exhaustion
  motors, `BIOMECH_LIMITS` v72, Tekken-style juggle, `BANNON_CLOTH` / `BANNON_ROPES`,
  5-stage getup + 0.55 s invuln, `crowdReaction`, `traumaBuffer`.

### 3.4 The fix — physics

**Exact VM steps** (no repo fix possible from this lane):
1. Per-weapon Rapier colliders: cuboid/ball-trimesh rebuilt from each GLB's POSITION
   data (casket: use the `*_Col` boxes as the collider set, exclude them from rendering).
   Thumbtack: verify orientation first (Y extent 0.000). Mic: keep skinning through.
   Land with the W2 weapons PR (§1.5).
2. Barricade break: replace the invisible procedural break animation with Rapier bodies
   for the real barricade segments (split the 24-mesh GLB into breakable segments or
   drive segment transforms from the existing break/tilt triggers at the 2K line).
   Playtest: a body thrown into the decimated barricade collides with the visual (no
   tunnelling, no phantom edge) — a playtest, not a code check.
3. Rope visual↔physics agreement gate on every rope change: `optimize_gltf` fingerprint
   (joints 26, skins 1, prims 2, `_root` identity, bone rest positions within tolerance)
   + `ring_2k_truth.cjs` 68/68 + `rope_2k_truth.cjs` + look-check of the bow at full whip.
   Fallback if simplify breaks the skin: procedural 8-sided rebuild, 25 rings, same bones
   (~400 tris/span by construction).
4. Loose-weapon bodies + CPW verbs (PR #118 order): throw / place / break thresholds /
   debris-persists. One PR per verb, proved on phone.
5. Euphoria layer: web Layer A+B twin-body Rapier motors + SIMBICON balance, locomotion
   first — only after the owner resolves the ragdoll-dial / escape-system calls (§3.3).
   Do NOT replace the classical-animation core.
6. Ring-kit decimation (measured trials already run — see §5): rope + barricade are the
   two hogs; re-run `ring_2k_truth.cjs` + `rope_2k_truth.cjs` + live fight check after
   every decimation, because the collider follows the decimated geometry.

---

## 4. Camera

### 4.1 What is broken

- **Live match camera presets are NOT verified.** `BANNON_v150.html` / `.src.html` are
  5.6 MB — `get_file_contents` refuses them and GitHub code search does not index them
  (same limit as the crowd brick and `buildRingModel`). The gap doc's verdict: "Not
  verified — preset scale factors are arithmetic only (oct ×1.178, hex ×0.744,
  hex×1.75 ×1.301)". The what-else lane recomputes the hex×1.75 camera factor as
  **×1.302** — the 1.301 vs 1.302 difference is rounding, but it proves neither number
  was read off a live camera: both are arithmetic. **A browser-capable agent must read
  the live camera update before trusting any framing number.** This subagent cannot do
  that — flag for the parent, do not claim a website visit.
- **2K26's own camera is missing entirely (score 0):** `director2_wwe.iff` (1.78 MB)
  catalogued, not extracted. GhostWriter story system (22 files, score 0) is missing
  entirely — its documented table structure includes `CameraPresets`, `Locations`,
  `MatchIDs`, `StorySystemAnimations`; extract + decode first (22 files, small), rebuild
  a Bannon equivalent on the documented structure ONLY if extraction fails.
- **Framing is wrong in the live frame today:** Wave 5 (2026-11-22, after PR #354's
  camera-side wedge fix) still reports the *far* crowd too close. Floor seats start at
  r 5.0 m — **inside** the barricade line (6.2 m sides / 8.5–8.6 m front/back), so the
  crowd sits between the ring and the barricade; the hard camera stands at z ≈ 10.3 m,
  inside the floor rows. PR #354 dropped floor seats in a ±50° wedge on the camera side
  (+Z) — that fixed the near side, not the far side.
- **Stage-axis conflict (unresolved, blocks any placement/camera change):** the crowd
  brick assumes stage/ramp at **−Z** (`buildArenaStage: stageZ = -(HZ + 8.5)`, bowl rotY
  −90°); the commercial-grade handoff says with the 2K bowl attached the stage axis is
  **−X** (bowl attached at rotation 0, opening at −X). The camera-side wedge was cut on
  +Z on the −X reading. Any crowd/barricade/steps re-placement must pick one axis and
  verify it in the live frame, not in the harness alone — the v1.1.0 scale bug (stageDir
  tilted 13–22° off −Z and the ramp check passed anyway) is the cautionary example.
- **Hex/oct camera factors are arithmetic, not measured:** oct ×1.178, hex ×0.744,
  hex×1.75 ×1.301/1.302 (see §4.1 first bullet). Hex scale itself is a blocking owner
  decision: true 18 ft hex does NOT contain the 7×5 m gameplay rect (rect corner 4.30 m
  vs hex apothem 2.376 m). Checked options (recomputed): **×1.75 works** (short by
  0.123 m, inside the 0.42 m rope-catch inset; costs: 31.5 ft ring, validator cap lift,
  camera ×1.302); **×1.20 FAILS on the TNA hex** (short by 1.436 m — it only works on
  the Face Club ring, short by 0.081 m); **shrink rect** gives 5.486×4.752 m (−25.5%
  area). Owner picks — do not ship a silent compromise (earlier recommendation: ship
  two variants, true-scale authentic + ×1.75 playable).
- Options/settings camera rows are stored-only, not wired: `cameraShake` is stored but
  not consumed (alongside blood, hardcore, graphicsQuality). Weight detection, stamina,
  minigames, trading blows, chain wrestling, rope break, balancing sliders, targeting,
  vibration are NOT in Bannon at all.

### 4.2 What 2K26 does

Director-driven cameras (`director2_wwe.iff`): per-match-type, per-moment presets
(entrance / match / finisher / replay / cutscene) with trauma/shake, hit-stop and
slow-mo wired to the impact router — not a single fixed broadcast camera. GhostWriter
`CameraPresets` drive story/cutscene cameras from the same table family. 2K26 arena
rules that bound the camera: barricade ≥ 6 ft from ring, ≥ 4 ft from first row,
≥ 42 in high; ring 14–20 ft validated range.

### 4.3 The fix — camera

**Exact steps** (VM + browser-capable agent; nothing fixable from this lane):
1. VM: extract + decode `director2_wwe.iff` (1.78 MB) and the 22 GhostWriter files;
   land `CameraPresets` as data, wire presets per match type/moment.
2. Browser-capable agent: read the live camera update in a real match on the hosted
   build; record the actual preset values + scale factors for 4-sided, hex (×1.0 / ×1.75 /
   shrink-rect) and octagon; replace the arithmetic factors with measured ones.
3. Resolve the −Z vs −X stage axis in the live frame first, then re-place: floor seats
   out from r 5.0 m to at least the barricade line (or move the barricade in front of the
   floor seats) and re-check the far frame. Wire stored-only `cameraShake` (and blood /
   hardcore / graphicsQuality) to real consumers.
4. Owner call: hex scale (×1.75 vs ×1.20 vs shrink-rect) — camera factor follows the pick.

---

## 5. Crowd, ring, arena — the tri budget (context for §3/§4/§6)

Wave 5 census (stated-only, no `report.json` in repo): **617,185 tris / 77 skinned** on
phone (412×915), budget **~150k tris, skinned = wrestlers + ref, <60 shader programs**
(hosted census: 75 programs — already over). Need to cut ~467k (~76%). The stated split
**323k + 233k + 198k = 754k does NOT add up to 617k** (137k / 22% over) — do not allocate
targets from 754k. Re-run `phone_play.cjs` first and read `census.groups` + `census.heaviest`.

- **Ring kit:** placed ring, measured reference set: **121,076 tris file-placed /
  119,360 rendered** (after `dress()` removals; the ring-kit plan's 120,080 was borrowed
  from the re-converted index set — 996 tris light). Rope 48,768 + barricade 48,448 =
  97,216 (81%). Per-mesh dump is DONE: `_rope_low` is 81 tris, not the driver; barricade
  has no single driver (top mesh `polySurface52` 5,698). **Optimizer trials measured on
  copies (not shipped):** rope simplify `--tris=1000` → **980/span** (rendered rope
  48,768 → 11,760), 26 joints preserved — PASS; barricade `--tris=12000` → **35,551**
  (−27% geometry; most of the byte win is WebP textures) — PARTIAL. **The 400/span rope
  and 8,000 barricade targets were NOT reached at error 0.001** — the error bound, not
  the ratio, is the limiter. Next: looser error (0.01), per-mesh simplify, or an
  instanced-segment / procedural rebuild. Rope + barricade at measured floors take the
  rendered ring 119,360 → **69,455** — not ~36k. The whole ≤40k ring budget hinges on
  the unproven barricade ~12k. Turnbuckles 842→300, covers 346→150, LED posts 3,852→2,000
  are headroom (targets, NOT run). Do NOT decimate mat/floor/LED apron (§3.1). Mesh count
  does not fall with simplify (primitive count preserved) — ring stays ~135 meshes.
  Tool defects found in the trials: titantron texture pass **silently drops the screen
  texture — DO NOT SHIP**; LED corner post texture pass rejected by the tool's own verify
  (prims 4→3); RAW shell simplify rejected (nodes 216→201 — `prune()` drops nodes).
  Per-material texture-slot diff before shipping any optimised GLB.
- **Raw arena:** 2K19 shell `arstadium00029.glb` 162,604 tris / 216 meshes + floor
  `arfloor00062.glb` 78,380 / 75 = **240,984** (≈ the stated 233k). **0 embedded textures
  in every 2K19 shell — they render grey; do not show again until textured** from the real
  2K19 PAC textures (or 2K26 equivalents). 11–31 skins per shell — bake the 23 skinned
  pieces to static (skinned 77 → ~54); ceiling light alone is 116,237 tris. Target:
  arena ≤30k tris, 0 skinned. `optimize_gltf` cannot simplify the shells as-is (see tool
  defect above) — bake skins first, fix `prune()`, or decimate per-part.
- **Crowd:** FIX 3 (~110 tris/fan, touch default low 1,500 fans) is **UNVERIFIED in the
  live brick** — the brick lives only embedded in the 5.6 MB game HTML, which read tools
  cannot return and search does not index; the FIX 3 strings appear in the repo only in
  docs. Measured v1.1.0: low 1,500 fans = 340,294 tris; medium 3,000 (default) = 679,662;
  high 9,000 = 1,988,958 (~227 tris/fan). Wave 5's stated 198k matches NO measured crowd
  (198k ≈ 1,800 fans ×110, or 872 ×227 — neither is a named quality cap). The "fixed
  build" census 88,510 tris is unreconciled (it cannot contain a live 1,500-fan crowd at
  either rate). **No impostor / billboard code exists** (0 code hits for "impostor";
  "billboard" hits are all arena ad boards). Target crowd ≤30k is NOT achievable by
  far-fan impostors alone while keeping the current near set (medium near set alone is
  63,910 tris at 110/fan). Order: fresh census → land FIX 3 if absent → medium→low →
  far-fan impostors (fan atlas + 1–4 sector impostor InstancedMeshes, split at r ≤ 16 m,
  bob/wave preserved) → re-place far crowd (§4.3) → re-census. Steps: **no live asset to
  place** — the 2K26 kit lists 17 GLBs, none is steps; only coordinates in the repo are
  a generative prototype (`arena_generator.py`: `RingSteps_1` (1.2×0.35×0.9) at
  (1.8, 0.175, 4.6), `RingSteps_2` at (1.8, 0.35, 5.3), south side). Chairs ship but are
  NOT placed by the ring brick (placement belongs to the crowd layout, jsfb-driven).
  The arena-profile file cannot place anything: `arenaprofiles-2k26.json` (37 profiles)
  has ZERO occurrences of crowd/barricade/ring/steps/distance/radius/seat/floor — it
  yields venue size + template only. Placement must come from the ring-kit constants +
  2K19 bowl profiles, or from resolving profile `part_hashes` to GLBs (no repo code does).
- **Fighters/ref:** stock attires 30,084–103,798 tris each (iyo_sky 103,798; total for
  all 80 attires 4,403,020). Target `decimate_rigs.cjs --target 18000` (fighters+ref
  ≤54k), skinqa + validate + Toxin-vs-Locomotive probe. **Owner call owed:** if
  "skinned = wrestlers + ref" is strict, the 12 skinned ropes must become segmented rigid
  meshes driven by the live chain transforms (separate, larger change). Characters are
  also 4-influence skinned (2K uses up to 16; Bannon's old converter kept 4 of up to 16 —
  body mean 2.3% lost, jacket mean 7.7%, max 34%); only Cody, Punk, AJ, Flair
  re-converted. Twist/helper joints (`H_Elbow_L_tw01/tw02`, `H_Bicep`, …) are left at
  rest in Bannon — 2K drives them. Owed: 16-influence re-conversion wave + twist driver.
- **Textures (phone cost nobody budgeted):** ~30 MB embedded images in the 17 kit GLBs,
  mostly normal-map PNGs (mat normal 4.87 MB, barricade straight normal 5.67 MB).
  `optimize_gltf --mode=texture --max=1024` (WebP) is the tool that exists; **KTX2 is not
  wired** (WebP only) — accept WebP or add a KTX2 pass as a separate item. Normals to
  1024 max on phone, 2048 desktop/Unreal. GI proxies removed by `dress()` already — do
  not ship them to the phone. Shader programs 75 → <60: the 2K19 shells' 148–216
  materials each are a program problem — merge materials when the shells are textured.
- **Proposed allocation (to be reset from the fresh census):** fighters+ref ≤54k + ring
  ≤36k + arena ≤25k (stretch) / ≤30k (accept) + crowd ≤25k + UI/props/slack 10k =
  **150k stretch / 155k accept — over by 5k at the accept target, take it from the crowd
  or the arena, not the ring.** No saving above is a measured phone saving: no fresh
  `phone_play` census was run in any lane cited here.

---

## 6. Deploy / phone / PWA — the list that breaks everything else

### 6.1 What is broken

- **`WHOLE_DIRS` at head `eb352e4` is still just `["assets/moves/clips", "assets/mocap"]`** —
  neither the 2K26 kit dir nor any rings dir is listed, despite HANDOFF/CLAUDE.md claiming
  "all six dirs" were added. The deploy tree only ships literally-named / listed folders,
  and the last two regressions were deploy-only (404s). **Every new GLB dir must be added
  to BOTH `tools/hosting/build_deploy_tree.py` WHOLE_DIRS and
  `scripts/bundle_apk_assets.cjs` in the same PR, or it 404s on phone/APK while working
  locally.** Ship phone GLBs as a **separate, decimated set** (e.g.
  `assets/models/2k26/phone/`), never as an overwrite of the full-quality reference set.
- PR #389 (N-sided rings, open, awaiting Mars review) adds only
  `assets/reference/modhunt/glb/rings` to both lists — and its 7 GLBs are NOT in the PR
  (binaries cannot go through text push). The 2K26 kit dir gap is flagged in prior lanes,
  not fixed. Weapons (§1) and cages (§2) dirs are in neither list and have no patch at all
  until §9 of this report.
- **Fresh `phone_play` census is blocked:** re-running `tools/harness/phone_play.cjs`
  needs a VM checkout + Playwright; no Wave 5 `report.json` exists in the repo; the
  617k/77 baseline is stated-only. Main/web-upgrade divergence (~20 merges) must be
  synced before the A3 append. `gh` is not authed in this sandbox and shell clone fails
  on auth; the PAT browser task ended without creating a token.
- **CI / Pages are down:** CI down for billing; Pages frozen at run #213 (2026-10-14);
  `dist/` empty since 2026-10-08. Merging to main does not currently update the Pages
  PWA. Testable surface is the hosted VM build `http://132.145.194.139/bannon/BANNON_v150.html`.
  Owner-gated fix: make the repo public (free runners) or set up a self-hosted runner.
  Not re-verified in this lane.
- **Merged ≠ live (the deploy gap behind every other gap):** PRs #169/#170/#174/#178/
  #186/#188/#196 are merged but their bricks live only under `tools/` + docs, not in the
  engine — `BANNON_CREATE_SHOW_2K26`, `BANNON_2K26_MODES`, `BANNON_GODWITHIN_ISLAND`,
  match-types brick (PR #174 merged 2026-11-21, never appended) exist as files but the
  build the owner plays has none of them. Show/Universe/Island: 12/28 systems at score 1,
  **0/28 at score 2**, 16/28 at 0. Only ring kit (PR #351) + chop clip 4662 (PR #353)
  are live. Whole game mapped 38.5%, extracted ≤1.8%, decoded ≤0.2%.

### 6.2 What 2K26 does

2K26 ships as one coherent build: content + structure + code all in the same artefact.
There is no 2K equivalent of "merged but not appended" — Bannon's append step
(`append_bricks.py` + deploy-tree check in BOTH lists + fresh `phone_play` census +
`report.json`) is the Bannon layer that makes a merged brick live, and it is the step
that keeps not happening.

### 6.3 The fix — deploy

**Exact VM steps** (branch `muse/matchtypes-append` / the A3 batch, after the A1 decode lands):
1. Sync web-upgrade → main first (~20 merges divergence), then run `append_bricks.py` +
   modes + creation, deploy-tree check in BOTH lists, fresh `phone_play` census +
   `report.json` on the hosted build (412×915). This moves live % off 0% for the first
   time for the merged-but-not-appended bricks.
2. Apply the §9 patch (or PR #389's deploy lines where they overlap — do not double-add
   the rings dir; verify against the PR before landing).
3. Owner-gated: CI/Pages fix (repo public or self-hosted runner).
4. Do not merge on a local census alone — deploy-only 404s are the last two regressions.

---

## 7. What else — beyond weapons/cages/physics/camera/deploy

The owner asked what *else* needs to be fully put together just like the 2K26 code.
These are the further gaps found while auditing the lanes above. Each is stated with its
2K26 bar, current state, and fix; none was fixed in this lane.

1. **Match-type rule values (A1 decode — the cheapest unlock, VM-only).**
   `MatchCreatorTables.jsfb` 73,280 B, bf02 Tier 0 (~1.1 MB batch, already extracted on
   the Oracle VM at `/data/2k/extracted/2k26-subsets/bakedfile02/`). Unlocks all 33 types'
   rule values + MyGM's 8 new type names (UNNAMED until decoded — do not guess).
   Command: `node tools/2k26-pull-tiers/jsfb-walk.js <bf02>/MatchCreator/MatchCreatorTables.jsfb <out>/MatchCreatorTables.json`
   then `summarize.js` + `analyze-tier0.js`; same run: `UniverseData.jsfb`,
   `EntranceListData.jsfb`, `SuperStarTronSetup.jsfb`, `VictoryListData.jsfb`,
   `TeamsTable.jsfb`, `GMMode/stars.jsfb` + the 2 tiny MITB files. Land compact JSONs
   (not raw walker output) next to `assets/data/godwithin/island/`; feed values into
   the 33-type brick's `RULE_DEFAULTS`, clear `rulesPending2k26` per type. Branch
   `muse/tier0-bf02-decodes`. Check VM disk first (it was at 100% / 3.6 MB free on
   2026-11-20). Sdb is encrypted (0 decoded) — blocks all names (5,596 TBD move names +
   887 unnamed, belt display names, all UI strings, entrance motion names, Island
   dialogue); check the sibling SDB lane first.
2. **Combat / animations.** Live play is 1v1 only; ONE clip live (chop 4662, 138f, 73
   tracks; stance = frame 0 of the chop). 97 clips landed (26 motions, 71.1 MB), 169
   decoded, 932 verified moves, 4,829 clips in 26 banks, 4,779 not yet decoded. Owed:
   (a) more decoded clips — idle/walk/run loops + strike/slam library; (b) paired moves
   via `J_Opponent` (J_Dock / J_anim_origin contract); (c) engine attack timing driven
   by the clip's impact frame. Dive-clip gap (poseDive procedural, Frog Splash data-only);
   submission-clip gap (no poseHold/poseSub). One move, one proof, one PR
   (probe → play-truth → live match → phone census). Owner direction: engine works more
   like the 2K26 engine with all Bannon stuff built in — 2K26 clips as base layer, Bannon
   active ragdoll on top, Rapier as physics world. Animation seam: #148 → #130 → #147
   (all open, review-gated); #352's 150 baked clips are merged data-only, engine half is #130.
3. **Characters.** 2K26 model audit open (936 charIds, PRs #358–367); texturing 80 stock
   character GLBs open; 2K26 extraction tooling open. No character-count census in this
   lane — do not claim a number. Fixes owed: §5 (16-influence wave + twist driver).
4. **Arenas / textures.** 2K19 shells grey (§5); Face Club GS mapping (§2.3); 24 actual-arena
   PNGs (1280×720) exist but are untextured renders — do not show again until textured.
   2K26 Create-An-Arena: Venue shells, Crowd, Movie, Arena Lighting + Visual Condition,
   Props (**128 points**, placeable anywhere except ramp/ring/most of ringside), Stage,
   Ring, Ring Side, Ribbons/signage, 12 menu images; 200 CAS slots; **2,000 image slots**
   (5-digit IDs: 200xx logo, 201xx apron, 202xx titantron, 203xx floor, 204xx wall); ring
   14–20 ft; barricade ≥ 6 ft from ring, ≥ 4 ft from first row, ≥ 42 in high. Bannon's web
   creator today: 11 tabs, stage parts capped at **20** (not 128), logos capped at **20**
   (not 2,000), one rope colour, no size/shape/type picker, one 7.0×5.0 m ring for every
   arena. Missing arenas: start with Dynasty's Labyrinth, make ALL missing arenas, use
   2K26 create-an-arena/create-a-show, pull in extra/hidden assets 2K26 doesn't expose
   in the creator as props/decoration.
5. **UI / systems.** 2K26: 8,073 UI paths, 83 screens, 96 projects, 29 state-machine flows;
   main menu is 48 tiles (`MM_Tile_*`). Only one UI `.jsfb` ever extracted + parsed:
   `CAS_Screens.jsfb` (159,872 B). Rest catalogued, not extracted (VM disk-blocked).
   Post effects / palettes (bf01: 8Bit, 16Bit, BadVHS, Sepia, Vignette, CrossLensFilter…)
   missing; HideCtrlData 6.8 MB missing; Tutorials / FTUE (`TutorialModes.jsfb` +
   subtitles) missing; Jukebox track list missing (`MusicList.jsfb` 64 KB — `BANNON_JUKEBOX`
   exists without a track list); audio: 90 `.pck` banks, 27.16 GB, catalogued not decoded.
6. **Show / Universe / Island / Story.** See §6.1 (0/28 at score 2). Story Mode is renamed
   Showcase, built from the OTTR books (rewrite better than the books like a real writer;
   do not change the story too much; flag AI-sounding dialogue/settings and ask the owner).
   GhostWriter (§4.1) is the highest-value missing piece for God Within story work.
   Weekly show names / 6 canon companies are in the books — do not ask the owner, search
   the book/TXT files. Level 99 Arena: its own show, its own arena, a choosable arena, a
   place in the Island, a place in the story — all of that, per the books.
7. **Match types beyond the 33 (65 total).** 33 2K26 + 30 additional + 12 Bannon-only + 10
   adoption candidates (buckets overlap in the source file — its headline is 65 distinct
   entries, 63 of 65 not fully built; flagged, not re-counted). All map onto the §3.3
   shared engines (multi-man, entry-queue, object-win core, win-checks) — the *stipulation*
   is the Bannon layer, no new engine. Order after the core lands: TLC first, then
   Ultimate X / Punjabi Prison, Showcase Gauntlet, MyTAG / Quick Swap, Tornado Tag /
   Time Bomb / Deathmatch on owner call. Bannon-only types need owner rules calls where
   flagged (Life in Limbo, Tag Match of Isolation) — do not invent.
8. **Other games' systems (design-only, no code to pull).** Neckbreaker (unreleased, Steam
   3083730, no update since Jul 2024) + Casual Pro Wrestling ($14.99 Steam, v0.19.3 — the
   "free download" claim came from a piracy site; no legitimate copy in hand) + Ultra
   Violence (Gackdaw, unreleased, no update since 2020–2021) + Ultra Pro Wrestling (AKI
   successor, Early Access targeted Nov 2026–Jan 2027, not a date). Pullable: the *design
   laws* only — crowd momentum meter (crowd pop feeds momentum; momentum gates finishers /
   kickout strength), botched-lift rule (weight + skill + stamina check on lifts),
   ring destruction (mat tear → boards → barbed-wire netting, Create-A-Ring option),
   Create-A-Weapon / per-side rope choice (barbed wire / no ropes / light tubes).
   Do NOT lift UPW's extracted AKI animations (reported extraction of 5,787 animations
   from old games for a commercial product — do-not-copy flag). Do NOT copy Neckbreaker /
   CPW / Ultra Violence code — none of it is open source.
9. **Branding.** Get ALL branded rings and change ALL branding images/logos to Bannon
   canon — no WWE/AAA/IMPACT branding stays on a ring in Bannon. Progress: 97/340 images
   done, no brand complete (rate limit HTTP 429); STICKUP only 1/20, its logo missing.
   Measurements: apron canvas 1024×256 (not 1024×128); 26 of the 97 keep, 71 re-make;
   announce-table real-world size still unknown.
10. **Extraction coverage.** Whole game: mapped 38.5%, extracted ≤1.8%, decoded ≤0.2%.
    7 CAKs still unmapped (bf51/56/57/60/61/80/100, 95.94 GB stored, 87.6% of CAK bytes).
    `.cak` extraction order after cages: WM42/20/30 → Colosseum → ERAS resume.
    Belt/MITB geometry 2.3 GB in bf01/02/03 (see §1.3). TNA Impact! PS2 (3.5 GB RAR,
    36 pieces, SHA-256 `edc27224…`, PR #382 DRAFT) — archive format not decoded yet;
    TNA ring + weapon set are inside it. No per-weapon list can be honestly given until
    extraction lands.

---

## 8. Priority order (batches, in order)

| # | Batch | Branch | Blocks |
|---|---|---|---|
| W0 | Fresh `phone_play` census on main at head + per-group breakdown (`report.json`) | — | Every budget claim (§5, §6.1). Do this FIRST — it decides FIX 3, the 198k, the 88,510 total, and the ring baseline |
| W1 | Tier 0 decode (A1: `MatchCreatorTables.jsfb` + Universe/Entrance/Tron/Victory/Teams + MITB tiny files) | `muse/tier0-bf02-decodes` | All cage/match rule values (§2.2, §7.1) |
| W2 | Weapons landing (13 GLBs + WebPs, decimate 0046/4412 first or gate them from phone) | `muse/weapons-2k26-mcd` | §1.5 |
| W3 | Cages (Rev Chamber → HIAC → TLC) + steel-cage bakedfile check | `muse/cages-2k26-cak` | §2.4 |
| W4 | MITB landing (briefcase geometry + cash-in flow) | `muse/mitb-wiring` | After W1 |
| W5 | Match-types append + shared engines live wiring | `muse/matchtypes-append` | After W1; prove 4 live, then 8, then 30 |
| W6 | Ring-kit decimation to measured floors (rope 980/span proven; barricade 12k unproven) + arena bake/decimate + crowd FIX 3 / impostors | (tris plan) | After W0 |
| W7 | Camera: Director + GhostWriter extract, live-preset read, stage-axis resolution, hex-scale owner call | — | §4.3 |
| W8 | Below-2K register: TNA PHM decode (Ghidra, VM), Face Club GS mapping, 2K19 PAC texture re-attach, Sketchfab pulls (browser, free logins), PropConfig `.jsfb` decodes (5 files), stock weapon extraction, character audit follow-through | — | §7 |

A batch counts as done only when merged AND appended AND phone-verified.

---

## 9. Deploy patch — ready to apply on the VM (fixed here as far as possible without repo access)

No repo checkout exists in this sandbox, so this patch could not be applied or tested
here. It is written against the stated head state (`WHOLE_DIRS = ["assets/moves/clips",
"assets/mocap"]` at `eb352e4`) and against PR #389's rings line — **verify against the PR
before landing; if PR #389 has already landed the rings line, drop that line from this
patch (do not double-add it).** Apply to BOTH files in the same PR, or the phone/APK
still 404s.

```diff
# tools/hosting/build_deploy_tree.py
- WHOLE_DIRS = ["assets/moves/clips", "assets/mocap"]
+ WHOLE_DIRS = [
+     "assets/moves/clips",
+     "assets/mocap",
+     "assets/reference/wwe2k26/glb/arena",      # 2K26 ring kit (17 GLBs) — live since PR #351, never listed
+     "assets/reference/wwe2k26/glb/weapons",    # 13 converted weapon GLBs + webp/ (§1)
+     "assets/reference/wwe2k26/glb/cages",      # Chamber / HIAC / TLC GLBs (§2)
+     "assets/reference/modhunt/glb/rings",     # six/eight-sided + Face Club GLBs — PR #389 line; drop if #389 landed it
+     "assets/models/2k26/phone",               # decimated phone set — create when W6 lands; do not list before the dir exists
+ ]

# scripts/bundle_apk_assets.cjs — add the same five/six dirs to its asset list
# (same paths, same PR; verify the file's list syntax on the VM — it is not
#  the WHOLE_DIRS literal, it is the APK bundler's own list)
```

After applying: run the deploy-tree check in both lists, then a fresh `phone_play`
census — a dir that is listed but has no files yet will not 404, but a dir with files
that is NOT listed will. The `assets/models/2k26/phone` line must wait until the
decimated set exists; listing it early is harmless but do not claim the phone set
ships until it does.

---

## 10. What this lane could NOT do (so the parent can route it)

- No repo fix, no PR, no push: no `gh` auth, no clone, no `/data/2k` in this sandbox.
- No `phone_play` census: needs a VM checkout + Playwright on the hosted build.
- No live-camera read: needs a browser-capable agent; this subagent cannot operate a
  live browser. Do not claim a website visit — only web search / page-text fetch was used.
- No CAK extraction: Aurora CAK Foundry absent here (empty dir) + an earlier lane's
  execution-risk hold stands until the user confirms through the approval channel.
- No DUST / Mega / Sketchfab pulls: DUST needs a logged-in browser fetch (parent to
  arrange); Mega needs a client; Sketchfab needs a free login + browser task.
- No TNA PHM decode: Ghidra on the VM.
- Owner calls still open (do not decide for the owner): hex scale (§4.1); rope-skinned
  question (§5); fence 240 vs 175.3 cm + octagon mat 106.7 vs 91.4 cm (§2.3); Chamber/HIAC
  brand assignments + six-sided brands beyond LUCHA + roped-octagon brand (§2.4);
  ragdoll dial A/B + escape system (§3.3); ChucketCharls64 Patreon $5/mo (§2.4);
  CI/Pages fix (§6.1); Life in Limbo / Tag Match of Isolation rules (§7.7).

## Sources (all `~/workspace/`, read 2026-11-22)

- `bannon-617k-tris-plan.md` — Wave 5 census, budget, tools, per-group plan
- `bannon-crowd-plan.md` — FIX 3 unverified, impostors (none), placement, stage-axis conflict
- `bannon-ring-kit-plan.md` — placed ring 120,080 (index-borrowed), rope/barricade targets, Rapier bake rules
- `bannon-how-2k-builds-it.md` — 2K26 build recipe (one part = one GLB, PBR colour+normal, skinning, 1:1 m)
- `bannon-2k-quality-phone-pwa.md` — measured reference ring 121,076/119,360, per-mesh dump, optimizer trials (§4h), deploy gap
- `bannon-weapons-cages-matchtypes-menus-part-weapons.md` — 13 `.mcd` meshes, cage `.cak` packs, build-only list
- `bannon-wired-weapons-cages-mitb.md` — 13 GLBs re-verified (24,107,724 B / 470,729 tris), WebPs 64/64, PropConfig, draft bricks, VM batches W1–W7
- `bannon-weapons-glb/INVENTORY.md` + `glb/` + `webp/manifest.json` — re-verified on disk this lane (totals recomputed: 24,107,724 B; INVENTORY total 20,543,216 B is wrong)
- `bannon-cak-mcd-extraction.md` — CAK inventory, Aurora absent, execution-risk hold
- `bannon-systems-physics-mechanics.md` — Rapier 0.14.0 pin, game-feel laws, euphoria layer, CPW/Neckbreaker/UV design-only
- `bannon-gap-2k26.md` — 28-system gap table (Director score 0, GhostWriter score 0, deploy lists, live camera unverified)
- `bannon-what-else-to-do.md` — hex-scale recomputation, blockers (VM-only, divergence, `gh` auth, CI/Pages frozen)
- `bannon-wired-shows-branding-phone.md` — WHOLE_DIRS at `eb352e4`, PR #389 N-sided wiring
- `bannon-wiring-weapons-cages-mitb/CHECKPOINT.md` + `VM_HANDOFF.md` — draft status, VM-only items
