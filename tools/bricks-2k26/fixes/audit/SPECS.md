# Bannon audit fixes — SPECS (spec-only / traced-not-settled items)

These items were NOT authored as bricks. Each entry says what the trace found,
what a live check must confirm, and what the fix looks like once the owner
call / sourcing lane lands. Nothing here is a guess presented as a fix.

Scope: audit items only (M0/C/F/B/R per §6 of
`~/workspace/bannon-audit-all-broken.md`). Playability/performance fixes
staging is owned by the fix coordinator lane — not touched here. Clip
sourcing is owned by Lane H / the clips coordinator — not hunted here.
Routes per §9 of the synthesis record.

---

## C7 — count-out (SPEC ONLY — owner call + sourcing-lane hunt)

**Trace (code, in hand).** The rules tables claim a count-out exists
(`countout:true`, L45177–45179; fallback L50470), but NO countdown and NO
`declareWinner` path exists anywhere in the engine. There is nothing to
fix — the feature is a claim with no code behind it.

**Owner call (flagged, not decided):** 10-count wanted, or MDickie-style
no-count-out? Do not author until the owner answers.

**If 10-count is wanted (spec for the authoring lane):**
- Outside-ring clock: when both fighters are outside the ring, the ref
  counts to 10 (1 s per count, HUD count display + announce per count).
- At 10, `declareWinner` for the fighter who is inside (or the one who
  left last, per 2K26's rule — see sourcing note below).
- AI return logic already exists (`Fighter.prototype.updateAI`,
  L13437–13480, has zone-follow / deliberate-return logic) — wire the
  count to it so the AI comes back in before 10.
- The fall-finish path from A2 (`__bannonFallFinish`) is the finish
  mechanism; a count-out finish goes through the same `declareWinner`
  guard (A4) so quitting mid-count cannot resurrect the winner screen.

**If no-count-out (MDickie-style):** delete the `countout:true` claims
from the rules tables (L45177–45179, L50470) so the game stops claiming a
rule it does not enforce.

**Route (§9):** OPEN HUNT — sourcing lane (spawned 2026-11-23 ~09:22 EST):
first check the in-hand decoded tables (`MatchCreatorTables.jsfb`,
`MATCH_TYPES` tables, repo 2K26 rules docs), then community sources
(free only) for an already-done 2K26 count-out implementation or
documentation. The audit does not duplicate that hunt.

---

## F3 — dead SHOWTIME banners (SPEC REMOVAL)

**Trace (code, in hand).** `BANNON_SHOWTIME.entrance` (L56280) and
`.victory` (L56309) have ZERO callers. The live paths are the SEQ ramp
walk + TAP TO SKIP (entrance) and `endMatch` → `winnerMenu` (victory).
The banners are a second, dead entrance/victory path.

**Spec:** delete the two functions (`BANNON_SHOWTIME.entrance`,
`BANNON_SHOWTIME.victory`) and their banner HTML/elements. Removal is
safer than wiring a second entrance path — wiring it would create two
competing entrances. No behaviour change: nothing calls them today.

**Route (§9):** IN HAND (dead code, no sourcing needed). Specced rather
than authored only because §6 marked it SPEC — the deletion itself is
mechanical and can be folded into the merge job's dead-code pass.

---

## B1 — TLS (SPEC — VM work, no code fix)

**Trace (playtest + code, in hand).** The game is served over plain HTTP
(port 80). Chrome upgrades to HTTPS → `ERR_SSL_PROTOCOL_ERROR`
interstitial on open. The service worker cannot register on plain HTTP,
so the PWA install path is also blocked.

**Spec:** VM nginx + certificate (hosting lane's Oracle + Cloudflare
steps). No engine change. This is not a bell cause and not a gameplay
fix — it is a hosting step.

**Route (§9):** VM WORK.

---

## B5 — RAW 2K branding (SPEC — branding lane)

**Trace (playtest, cause in code not yet traced).** The default arena's
apron and background screens say "RAW 2K" — Bannon's own branding
should be there.

**Spec:** re-texture the default arena's apron canvas (1024×256) and
titantron (1024×512) with Bannon branding. Same texture-swap route as
the branding work already in progress.

**Route (§9):** IN-HOUSE GENERATION — branding lane generates them
(141/340 textures on disk). The audit does not generate textures.

---

## C10 — real referee in the ring (GATED — spec wiring only)

**Trace (code, in hand).** `BANNON_REF` behaviour is real and wired:
LoS-gated counts, avoidance, bumps (update loop, 33 ms interval,
L42155–42273). Only the BODY is a placeholder — `BANNON_REF.build`
(L42155–42185) builds a procedural figure (canvas zebra shirt,
`CylinderGeometry` torso/legs/arms, `SphereGeometry` head). A textured
referee GLB is never loaded into a match.

**Gated on:** a real, textured 2K26 referee GLB.
- Referee-from-files lane DONE 2026-11-23 09:00 EST: sources NOT in
  hand (`model_sources.json` names only finished GLBs; repo index names
  `bakedfile03/Characters/260_Referee_F_10/BaseModel/baseModel.mcd` +
  `259_Referee_2_20` but the folders hold only `base.glb`; the 83 `.mcd`
  on disk are community mods).
- Next step is a read-only VM fetch at
  `/data/2k/extracted/2k26-subsets/bakedfile03/` (path NOT verified live)
  or re-extracting `bakedfile03.cak`.
- The hand-patched texture fix was REJECTED by the owner 2026-11-23
  08:41 EST. Do NOT author a texture fix.

**Wiring spec (for when the GLB lands):** load the textured referee GLB
into `BANNON_REF.build` in place of the procedural body, keeping the
behaviour/update loop untouched (the loop reads the ref's position and
state, not its mesh). The ref's `R.g` group is the mount point.

**Route (§9):** OPEN HUNT — sourcing lane: search community for an
already-converted, correct, textured 2K26 referee GLB (free only); the
VM fetch of the `.mcd`/`.tex` sources remains the fallback. The audit
does not duplicate that hunt.

---

## B4 — foreground props in a plain singles match (TRACE DONE, NOT SETTLED)

**Trace (code, in hand).** No match-path dresser puts weapons in a plain
singles match:
- `BANNON_STIP.arm()` (L58754) dresses only for STIPS types; ONE_ON_ONE
  has NO STIPS entry, so no dressing in plain singles.
- `dressWeapons` (L58591) places 5 props (pool: chair, table, ladder,
  bat, crate, pipe, trash) at radius `HX()+2.3`, called only from `arm()`
  for BACKSTAGE / ANYWHERE / HARDCORE / FIRSTBLOOD / LMS.
- The other `spawnWeapon` callers are roam/shop only: MDickie
  environment dressing `hookEnvironments` (L48482, roam locations) and
  shop `buy()` (L52713, Universe).
- `BANNON_PROPS` (L41450) registry has no ambient match placement.

**Not excluded:** props baked into the arena GLB, or KayKit arena props.
The cause is NOT settled from code alone.

**Live check the merge job / a browser lane must run (discriminators):**
1. At the screenshot moment, list `arenaGroup` / `scene` children whose
   names match `/table|chair|ladder|bat/i` — if the props are children of
   the arena GLB, they are baked in, not spawned.
2. Read `BANNON_PROPS` registry contents at that moment.
3. Read `BANNON_STIP` armed state + `ST.built` at that moment.
4. If the props are GLB-baked: the fix is an arena-asset change (remove
   or reposition the baked props), not engine code. If they are spawned:
   the spawner is named by check 1–3 and the fix is to gate it out of
   plain singles.

**Route (§9):** was PENDING TRACE; the trace is done and the cause is
NOT settled — no asset is sourced until the live check names the path.

---

## B6 — no crowd (TRACE DONE, code fix authored, deeper cause = sourcing hunt)

**Trace (code, in hand).** Two crowd systems exist:
- Old instanced crowd, built in `buildArena` (L13849 `_cSpec`,
  `__crowdIMs`, `MeshBasicMaterial` unlit) — gated on `!voidd`
  (L13747, L13840), where `voidd = theme===2` (VOID DOJO has no old
  crowd; the default arena is FIRE PIT, so this does not explain the
  default run).
- `BANNON_CROWD_2K` (L71095+) — `enabled=true` by default
  (localStorage `bannon_crowd_2k==='0'` disables), `modeIs2K()` true
  unless `crowdMode==='kaykit'`; `onArenaBuilt` calls
  `setOldCrowdVisible(false)` then `build()` → `group.visible=true`;
  all mats `MeshBasicMaterial` (unlit, cannot be dark from lighting).
  `build()` returns false only if there is no parent
  (`arenaGroup`/`scene` null).

**What the code fix covers (authored, A6/B6 edit in the splice):**
`onArenaBuilt` hid the old crowd BEFORE `build()` ran, so a failed 2K
build left NO crowd at all. The reorder (hide the old crowd only after
a successful build; restore it on failure) guarantees a crowd is always
visible either way. That fix is in-hand and headless-proven.

**What is NOT settled (sourcing hunt):** whether `build()` failed,
returned false, the seats are empty, the bowl transform is wrong, or
the group is invisible. The live check must read:
1. `BANNON_CROWD_2K` group `.visible` + fan count + `ims` count.
2. `window.__crowdIMs` visibility flags (old crowd).
3. `localStorage bannon_crowd_2k` + crowd mode + arena theme.
4. Whether `build()` returned true or false at the last arena build.

**Route (§9):** OPEN HUNT — sourcing lane: inventory what's in hand
first (2K19 PAC crowdseats textures, live engine crowd path); community
sources to check IF the fix-lane trace says assets are the gap. The
audit does not duplicate that hunt.

---

## B7 — HUD overlap (PARTLY AUTHORED, partly spec)

**Traced and authored (in the splice):**
- `#cawBtn` (⛹ CREATE) is `position:fixed;bottom:12px;left:12px`
  (L8411) and `#ap-chip` (AUTOPILOT) was
  `position:fixed;left:12px;bottom:calc(12px + safe-area)` (L27384) —
  the same bottom-left corner, so they overlapped. The chip is moved to
  top-right below the ver-badge.
- The in-match HUD (`#hud`, `#mobileControls`, `#topRightBtns`,
  `#kb-hints`) is never hidden when returning to the menu: `setHud` is
  select-screen-local (L41014, L80534) and `show('mainMenu')` never hid
  it. Fixed in `show()` (hide on `mainMenu`/`winnerMenu`) with restore
  in `startFight` (preview-guarded).

**Still spec (needs a live screenshot to identify):** the small "T" /
"LB" labels floating over the controls. They are not identifiable from
code alone (candidates: the LB tag button's label, the weapon-chip key
hint, the `kb-hints` bar). Live check: screenshot the control cluster,
read the floating labels' element ids, then anchor them to their buttons.

**Ref appearing/disappearing — traced, BY DESIGN, no fix:**
`BANNON_REF.update` (33 ms interval, L42155–42273) sets
`R.g.visible=false` when there are fewer than 2 fighters or
`gameState` is not `'fight'`/`'fighting'`, and `build()` is lazy — only
called when in a fight. The ref hides in menus/pause/round-end by
design. Its BODY is C10 (gated above).

---

## Owner questions (flagged, NOT decided)

These ride with the fix lane's record. Do not re-ask casually.

1. **Pin/sub finish route** — authored per the in-file MATCHRULES
   comment ("Falls, submissions and count-outs finish matches — not the
   meter"), flagged for owner confirmation. The alternative (meter/KO
   decides) is not implemented.
2. **Count-out** — 10-count wanted, or MDickie-style no-count-out?
   (C7 above.)
3. **Hide/disable the eight `live:false` types vs keep "(soon)"?** —
   authored default: LADDER/CASKET/INFERNO flipped live (they are
   STIPS-armed); the other five (TAG, GAUNTLET, IQUIT, STRETCHER, KOTP)
   are refused at `csStart` with a clear message and stay labelled
   "(soon)". Hiding/disabling them instead is the owner's call.
4. **F4 entrance-movement intent** — authored default: the stick moves
   the fighter during the walk; strikes still need the breakout.
   Open sub-question: does stick input fight the walkout path (which
   also drives the fighter's position), or does the walkout yield? The
   live check must watch a stick-driven entrance for path conflicts.
