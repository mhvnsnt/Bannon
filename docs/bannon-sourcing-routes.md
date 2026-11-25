# Bannon audit — sourcing routes addendum (C7, C10, B6)

Date: 2026-11-23. Sourcing lane for the three OPEN hunts in
`~/workspace/bannon-audit-all-broken.md` §9. Owner redirect 2026-11-23 09:21 EST:
already-done first, free only, no paywalls, no piracy, no buying; decode/build
from scratch only when no already-done source exists. No clips hunted (Lane H /
clips coordinator own that). No fixes authored. No live browser used — web
search + page-text fetch only.

## C7 — 2K26 count-out rules / timing / behaviour

**Route: ALREADY-DONE DOCUMENTATION FOUND (behaviour spec) + BUILD FROM
SCRATCH for the implementation (no already-done code exists).**

### In hand — checked first

- **Live engine** (`~/workspace/bannon-audit-live/BANNON_v150.live.html`):
  `BANNON_RULES.MATCH_TYPES` claims `countout: true` for `standard` and
  `submission` (L45177–45179), and the DQ/interference fallback returns
  `{ dq:true, countout:true, ropeBreak:true, ... }` (L50470). A comment
  (L50424–50427) admits the table "described DQ/countout/rope-break rules
  that no code consulted". No countdown timer, no outside-the-ring clock, no
  `declareWinner` path for count-out exists anywhere in the file (audit C7).
  The MATCHRULES comment (L60864) says "Falls, submissions and count-outs
  finish matches — not the meter", i.e. a count-out win bypasses the KO
  intercept the same way a pin/sub would. AI return-to-ring logic already
  exists (`updateAI`, L13437–13480).
- **Decoded MatchCreatorTables — IN HAND, but carries no usable values.**
  `~/workspace/bannon-tier0-landing-pack/data/wwe2k26-match-creator-tables.json`
  (6,803 B, decoded 2026-11-20 from bf02 `MatchCreator/MatchCreatorTables.jsfb`,
  73,280 B, via the generic FlatBuffers walker). Correction to the audit §9
  framing: the file is decoded, not missing. What it encodes is per-config
  ENABLED SETS — bitmasks `[winMask15, ruleMask16, envMask5]` over 156 configs —
  not scalar values: every present value is 0. Rule-definition names are
  unresolved hashes (not FNV-1a-32 of any known setting name, 0/36 tested;
  Sdb strings are file-level encrypted), and the config-index → match-type
  mapping needs `GameTypeData.jsfb` (bf01, not extracted). So no count-out
  timing, count length, or per-type value can be read out of it.
- **Repo docs:** `assets/matchtypes/wwe2k26-match-types.json` is a 33-type
  registry only; per-type rule values were already recorded as missing.
- **In-hand pattern (NOT the exhibition implementation):** the God Within roam
  mode has its own 10-count down-counter (live file ~L46900–46924: one count
  per second, 2 ticks, `COUNT_TICKS`, "is down... N!" feed, "COUNTED OUT!" at
  10). It is a separate mode's down-count, not a match count-out — usable as
  a timing/announce pattern reference only, not a lift.

### Already-done found — documentation (behaviour spec)

1. **SmackDown Hotel, "WWE 2K26 Match Types"** —
   https://www.thesmackdownhotel.com/wwe2k26/match-types/ — Match Rules list:
   **Ring Out (10 Count; 20 Count; No Count; No Ring Out)**. This is the
   authoritative option set: the default count is 10, configurable to 20,
   and it can be disabled entirely. (Page read in full 2026-11-23.)
2. **TheGamer, "A Guide To Every Match Type In WWE 2K26"** —
   https://www.thegamer.com/wwe-2k26-all-match-types-explained/ — count-out is a
   win condition in Normal 1v1 ("Pinfall or Submission … you can also win by
   DQ or Count Out"), Tag Team (same, except disabled in Tornado Tag),
   Submission ("Submission, DQ, or Count Out"), and Gauntlet Turmoil. NO
   count-out in: Extreme Rules, Bloodline Rules, Hell In A Cell, Table,
   Ladder, TLC, Ambulance, Casket, Falls Count Anywhere, Brawl (KO),
   Underground (KO/sub), Last Man Standing (10-count to stay down instead),
   I Quit, Inferno, Dumpster. Special Guest Referee: the player-ref can "do
   count-outs". (Page read in full 2026-11-23.)
3. **Gameplay evidence of the live behaviour:** an Instagram clip of WWE 2K26
   (Ilja Dragunov vs AJ Styles, posted 2026-07-06) shows a referee 10-count
   running while both men are outside the ring, with a count-out win awarded
   — https://www.instagram.com/reel/DadKvkBisGH/ (search-result summary, not
   watched in a browser).

### Not found — no already-done code implementation

Searched and found nothing liftable: web searches for "WWE 2K26 count out
rules / double count out / ring out count", SmackTalks activity/forums,
Pro Wrestling Mods, Nexus Mods, GitHub ("WWE 2K count out" code). No
mod, tool, wiki page, or repo publishes a 2K26 count-out implementation,
timer, or internal timing values. The double-count-out outcome (both men
still out at 10 — draw vs no-contest) was **not established by any source
read**; do not guess it — the fix lane should treat it as an owner call
alongside the already-open one (10-count wanted, or MDickie-style
no-count-out?).

### Spec to hand the fix lane

- Default: 10-count; options 10 / 20 / No Count / No Ring Out (SmackDown
  Hotel). Count runs while a wrestler is outside the ring; returns to the
  ring reset/beat it; at 10 with one man still out, the other wins by
  count-out via `declareWinner` (bypassing the KO intercept, per the
  in-file MATCHRULES comment). Applies to standard/submission/tag
  (non-Tornado); off for hardcore/no-DQ/Falls Count Anywhere and the
  no-count-out stipulations above. AI return logic already exists.
- **Owner call still open:** is a 10-count wanted at all, or is
  "no count-out" the intended behaviour? (Audit §2 open question.)

## C10 — Referee (already-converted, correct, textured 2K26 referee GLB)

**Route: NO ALREADY-DONE SOURCE EXISTS. VM fetch remains the fallback.**

### In hand — checked first

- Referee-from-files lane DONE 2026-11-23 09:00 EST (records:
  `~/workspace/bannon-424-merge-prep/referee-check/referee-texture-from-files.md`
  + `uv-diagnosis.md` in that folder): **sources NOT in hand**.
  `model_sources.json` names only finished GLBs for referees
  (`assets/models/2k26/referee_f_10/base.glb`, 177-joint rig, 2.037 m;
  `assets/models/2k26/referee_2_20/base.glb`, 175-joint rig, 1.976 m).
  The repo index names the sources
  (`bakedfile03/Characters/260_Referee_F_10/BaseModel/baseModel.mcd` +
  `259_Referee_2_20`) but those folders hold only `base.glb`. The 83 .mcd
  on disk are all community mods. Causes measured: (1) brown leg is source
  geometry (left-leg UVs genuinely differ from right's); (2) dotted stipple
  is the source texture as decoded (1-bit alpha, vertical 4-pixel stripes
  every 8 px; converter's MASK turns it into dots); (3) grey chest is a
  missing `u_acce_color` texture + a mesh sitting ~1.5 mm inside the body.
  Body renders OPAQUE in 2K26. The hand-patched fix was REJECTED by the
  owner 2026-11-23 08:41 EST and must not land.
- **Fallback (unchanged):** read-only fetch from the Oracle VM at
  `/data/2k/extracted/2k26-subsets/bakedfile03/` (two referee folders +
  `Characters/_Shared/Textures/`) or re-extract `bakedfile03.cak`; path NOT
  verified live, needs a VM-side check.

### Community search — no candidate found

Searched: Nexus Mods, Pro Wrestling Mods, SmackTalks, GitHub, general web
("WWE 2K26 referee model GLB download free mod", "github WWE 2K26 referee
model extracted mcd", "SmackTalks WWE 2K26 referee mod", "Pro Wrestling
Mods WWE 2K26 referee Charles Robinson"). Results:

- **Nexus Mods: no WWE 2K26 game page exists at all** (only WWE 2K23 and
  2K16 pages surfaced). Nothing to download there.
- **Pro Wrestling Mods:** mods themselves are free, but the installers they
  require (CakeView / Tribute) are Patreon-paywalled (per Operation Sports,
  https://www.operationsports.com/how-to-download-mods-in-wwe-2k26/), and no
  referee GLB/mod surfaced in search. PWM is login-gated; not browsed
  further, nothing downloaded.
- **SmackTalks:** no referee-model thread found. The only referee hit is a
  user asking how to replace Mike Chioda as the default referee — a
  question, not a file.
- **GitHub:** no extracted referee `.mcd` or GLB found.
- No free, already-converted, correct, textured 2K26 referee GLB exists in
  any source checked. Nothing downloaded (nothing paywalled or login-gated
  was touched).

### Near-misses — NOT usable candidates (recorded so nobody re-hunts them)

- **@whatsthestatus Steam Community Creations pack** (tag `PMGWTS26
  WHATSTHESTATUS#47828`, Steam PC) — in-game created manager/referee
  models, listed at https://www.instagram.com/p/DWcmPapAGX0/. These are
  in-game Community Creations, not a GLB file; cannot shortcut the
  texturing work.
- **HADY Modder "WWE 2K26 v1"** (YouTube,
  https://www.youtube.com/watch?v=9NZymFC4q1E) — a PSP/PPSSPP mod with
  "4 New Referees". Wrong platform, wrong format, download via pinned
  comment; not a PC 2K26 GLB.
- **2K26 stock roster itself** lists named referees (Charles Robinson,
  Jessika Carr, Chad Patton, John Cone, Eddie Orengo, Dan Engler, etc.) —
  in-game only, no extractable file offered anywhere.

## B6 — No crowd visible in the browser playtest

**Route: PENDING TRACE — in-hand inventory below; community sources to
check IF the fix-lane trace says assets are the gap. Do not hunt blindly;
the cause is unverified.**

### In hand — inventory

- **Live engine crowd path:** `BANNON_CROWD_2K` brick, live file
  L71085–72110, v1.1.0-2kcrowd, "the 2K crowd is the DEFAULT in every
  arena". `enabled = true` unless `localStorage bannon_crowd_2k === '0'`;
  kill switch `BANNON_CROWD_2K.setEnabled(false)` restores the old crowd;
  mode `window.BANNON_CROWD_MODE` `'2k'` (default) / `'kaykit'` (opt-in);
  `BANNON_CROWD_2K.status()` / `_debug.getFans()` / `_debug.getGroup()`
  are the live state reads the fix lane should sample, with a screenshot.
- **Quality / counts:** `QUALITY = { low: { cell: 1.20, cap: 1500 },
  medium: { cell: 0.70, cap: 3000 }, high: { cell: 0.45, cap: 9000 } }`.
  Touch phones default to `low` (1,500 fans); desktop defaults to
  `medium`. Near fans (world r ≤ 16 m) are fully articulated (arms, shins,
  signs, phones); far fans are torso+head+hair+thighs.
- **Performance record** (`~/workspace/bannon-performance-fix.md`):
  touch-default crowd is **203,355 tris** (~136 tris/fan, not 110), 32 draw
  calls; P1-6 (far-fan impostors + bob throttle, 203,355 → ~56,550) is
  authored. The record states the touch-default crowd renders — so the
  desktop browser seeing a dark arena with no crowd is a render/visibility
  question, not a missing-asset question, until the trace says otherwise.
- **Seats:** generated from MEASURED 2K19 bowl profiles
  (`BOWL_PROFILES`: `arstadium00029` RAW/SmackDown indoor, `arstadium00022`
  alias, `arstadium00011` WrestleMania outdoor), bowl scale 0.65 (0.50 for
  Mania), stage gap facing −Z. Fans are procedural (KayKit-style instanced
  parts, shirt/skin/hair/pants palettes, sign texts) — there is no real
  2K crowd geometry in the build.
- **2K19 PAC crowdseats textures:** in hand per the 2026-11-22 record
  (owner-approved fan plan, `~/workspace/bannon-fans-implementation-plan.md`):
  **2K19 PACs have only crowdseats textures, no crowd people.** Real 2K26
  crowd geometry cannot be executed literally today (2K26 CAKs need 8–25 GB
  each to extract; VM disk-blocked).

### Community sources to check IF the trace says assets are the gap

(Check-targets only — no crowd GLB was verified to exist; do not treat
these as findings.)

1. **2KLive Genesis** (GitHub, https://github.com/2KLive/Genesis) — 2K19
   modding suite; arena editor in beta; Mod Package Manager installs
   Modding Militia arenas. Check whether its arena tooling exposes crowd
   geometry/people or only arena shells + GFX.
2. **Pro Wrestling Mods wiki, WWE 2K19 arena modding** —
   https://www.prowrestlingmods.io/wiki/wwe-2k19 — arena modding docs and
   Prop/GFX references; check whether any documented route yields crowd
   people (vs textures only).
3. **Modding Militia free arena packs** (https://moddingmilitia.com — e.g.
   the free RAW/SmackDown '24 arena pack) — arenas ship with "updated
   crowd attire"; check whether any pack ships crowd geometry or only
   attire textures.
4. **SmackTalks arena conversion mods** (e.g. "Get The F Back In 2K19!"
   full arena conversion,
   https://smacktalks.org/forums/topic/70699-… ) — ported arena geometry;
   check whether crowd bowl/people come with the ports.
5. **Nexus Mods WWE 2K23 page** (https://www.nexusmods.com/wwe2k23) — no
   2K26 page exists; check for crowd/arena mods that could port.
6. **Free low-poly crowd packs (general web / KayKit)** — procedural
   fallback only if real 2K geometry is confirmed to be the gap and no
   community 2K crowd exists.

### What the trace should settle first (for the fix lane, not this lane)

Screenshot + `BANNON_CROWD_2K.status()` / `_debug.getFans()` /
`_debug.getGroup()` on the live build: is the crowd group built and
visible, or never built / hidden / unlit at the desktop camera? The
audit's candidate causes (crowd unlit/dark, hidden by a quality path,
arena rendered without its crowd group) are unverified — do not guess.
