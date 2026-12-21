# Bannon Wiring Map — every packed retail set -> a live Bannon system

Date: 2026-12-14. Worker 2.
Sources read: `REPO_UNPACKED_AUDIT.md`, `GAMEPLAY_MODELS_PLAN.md`,
`GAMEPLAY_AUDIT.md`, `MODELS_SKELETONS_AUDIT.md` (+ `UNPACKED_RETAIL_QUEUE.md`,
`WEAPONS_INVENTORY.md` in same folder for exact pile sizes).

**Boss rules applied (2026-12-14):**
- **Overgrowth -> modes, physics, God Within, combat, and its physics folded
  into the WWE 2K systems** (grapple, ragdoll, hit reaction, weapons).
- **MDickie Wrestling Empire -> exploration + physics** (roam/backstage/career
  exploration, carry/grapple physics), plus its roster/moves.
- **Every extracted set is wired somewhere. 100% unpacked / extracted /
  decoded — no set left as "study-only" / "reference-only."** If a set cannot
  ship as a literal asset (e.g. a retail `.exe`), its *contents* (tables,
  timings, parameters, data) are decoded and wired into the system named
  below; the binary itself is inventoried, never run as part of the game.
- Priority order: **moves / entrances first**, then models/skeletons, then
  physics/combat/exploration systems, then audio/creation/arenas.

**Honesty labels:** sizes/counts are from the audits (lower bounds — GitHub
1,000-entry listing caps, unexpanded dirs). "Expected inside" = what that
retail set is known to contain by format; it is **UNVERIFIED until the
inventory step in its conversion list runs**. Nothing below is on-screen
proof yet — the "Proof shot" column is the shot that *will* prove it.
A named path in `BANNON_v150.html` is not proof it plays (audits: 1,157
unique asset refs; `alt-sources`, `2k19-packs`, `retargeted-2k26rig`,
`2k26-raw`, `imports` = **0 refs today**).

---

## 0. The Bannon systems everything wires into (from the audits)

| # | Bannon system | State today (audit evidence) | What it can consume |
|---|---|---|---|
| S1 | Moves / clips + retarget bridge | `BANNON_K26` binds 2K clips by FNV-1a-64 joint-name hash, native only on `rig2k` bodies (ATLAS_VANCE 175-joint alone in pack); `toBannonClip()` = `retarget-pending` — 2K motion never reaches 58/22-joint roster except via puppet bridge (`BONE_MAP_EXACT` 19 rows + normaliser). ANIMFIX v1.4 in file (opt-in), v1.5/roleList collision unresolved. Pack ships **zero** clips — puppet motion only. | Decoded clip JSON (`.json`/`.json.jgz`), pair files with `_staging` + `J_Opponent`/`J_Dock`, role-map entries, moveset tables |
| S2 | Grapple / pair staging / grip / contact IK | Lockup->lift->carry->deliver built; PAIR staging placement-only, live `dockReceiver` ignores `off.angle`; finger curl poses hidden puppet only (**grip 0/2,828**), dead state names `grapple`/`clinch`; **contact IK not built** | Pair offsets, grip points per grapple position, hand-target data, grab/climb physics params |
| S3 | Entrances / tron / victory | `BANNON_WALKOUT` + `BANNON_ENTRANCE_SEQ` (duplicated bricks), sequential walkouts, skip chip, pyro; long silent-failure history — needs screen proof | Entrance motion clips, `.bk2` tron video, entrance music `.wem`, pyro/lighting timing, ramp/stage props |
| S4 | Models / skeletons / roster / attires | 92 top GLBs: family A Mixamo-58 (69, full fingers + 6 unnamed `bone_10..19`), family B plain-22 (9, **no fingers**), 8 unrigged, ATLAS_VANCE 175-joint 2K26 rig. 639 referenced models not packed. | GLB bodies/attires on any skeleton family (bridge by name), creation parts, belts/props |
| S5 | Physics / ragdoll / ropes / breakables | Verlet ropes + Rapier rope chains, rebound/springboard, strain-break grapples, torque-model submissions, env contact damage; SIM_PACE=1.8 tuning question | Active-ragdoll params, joint limits/torque, soft-body grab, destruction/breakable rules, cloth/hair chains |
| S6 | Combat / AI / match rules | Strikes, HP/body-part damage, momentum/finisher economy, pin + submission minigames built; **AI never pins/submits/finishes**, HP 100-vs-10,000 scale bugs, no count-out/DQ, 13/21 match types "live" (several are labels) | Move damage/timing tables, AI logic/tendencies, match-type rules, reversal/counter windows |
| S7 | Modes | 1v1 core, multi-man KO-elimination, rounds/Iron Man; Tag/Ladder/Gauntlet/I Quit/Casket/Inferno/Stretcher not live; no Rumble timed entrants / over-the-top | Mode rulesets, challenge ladders, arena/stage sets, objective logic |
| S8 | God Within | Named mode/layer in game data (`data/godwithin`, godwithin attires); needs its own combat/physics identity | Overgrowth combat/physics (boss mapping), arenas, weapons, characters |
| S9 | Exploration / roam / career | Zone follow/return, outside-ring fighting, roam flee check exist; no backstage/town exploration or career loop wired | Level geometry, NPC/roster data, career/booking tables, interactive props |
| S10 | Weapons | 60 real 2K26 weapon GLBs in repo (27.3 MB) referenced in HTML, **none packed**; weapon-grip lerp exists, no under-ring pull flow | Weapon GLBs + grip offsets + breakable/damage data |
| S11 | Arenas / environment | 2K26 arena 46 GLB/132.79 MB + reference arena GLBs partly referenced; 33 arena-def `.jsfb` 0 refs; defjam six-sided ring | Arena GLB, arena-def tables, stage/ramp/barricade, lighting |
| S12 | Audio | `assets/audio` ~412 MB + 123 themes 70.7 MB vs **4 refs** | Entrance themes, crowd/impact SFX, commentary/voice lines |
| S13 | Creation suite | `assets/creation` 736 GLB parts / 2,122 files vs 38 refs (dynamic-load undercount possible) | Body/attire/hair parts, moveset/entrance creation tables |
| S14 | Camera / presentation | Broadcast hard-cam frames fighters[0]+[1] only; entrance shot override | Entrance camera cuts, replay angles, `J_Cam_Offset` data |

**Universal conversion pipeline** (every set below runs these steps; only the
decoder in step 3 changes):
1. **Reassemble** chunk parts (`*.partNNN`, 99,000,000-byte pieces) and verify
   SHA-256 against `MANIFEST.tsv` / chunk manifest. A set that fails hash is
   not decoded — it is re-pulled.
2. **Inventory**: full file census past the 1,000-entry cap (tree walk /
   manifest), written as a JSON index next to the set. This turns "expected
   inside" into counted fact.
3. **Decode** retail container -> game-native form: motion -> clip JSON
   (`.json.jgz` for pack), mesh/skeleton -> GLB (source bone names kept —
   bridge rule), video -> WebM/MP4 tron clip, audio -> OGG/WAV, tables ->
   JSON data. No bone/key/chain is dropped in decode (source-floor rule);
   unnamed chains get names, never deletion.
4. **Register**: manifest + role-map / moveset / roster entry so the loader
   finds it dynamically (path-grep alone undercounts; registration is the
   wiring).
5. **Bridge**: name-normaliser mapping row if a new skeleton convention
   appears; retarget clip to family A (58) + family B (22) + `rig2k` (175),
   or flag native-only with the reason named.
6. **Pack the wired slice** for phone play (full set stays in repo; pack gets
   what a match actually loads — clips first, per GAMEPLAY_MODELS_PLAN P1#7).
7. **Proof shot** (per set below) captured in the live game. No proof shot =
   not wired, whatever the manifest says.

---

## 1. Explicit system mapping per source game (boss mapping table)

Every source maps to named live systems. No "study-only" row exists.

| Source set | -> Bannon system(s) | What actually lands in game |
|---|---|---|
| **Overgrowth** (8,148.6 MB zip, 83 parts) | **S7 Modes + S5 Physics + S8 God Within + S6 Combat, physics folded into S1/S2/S5 WWE 2K systems** | Active-ragdoll combat (momentum strikes, counters, throws, weapon disarms) as God Within's fight identity + a parkour/arena mode; its character physics (joint torque, balance, hit reaction, ragdoll recovery) tuned into grapple strain-break, reversal, bump/ragdoll and rope physics; its levels as God Within / backstage-brawl exploration arenas; its weapons into S10; its animations decoded to clips for S1 |
| **MDickie Wrestling Empire** (Unity, 253.9 MB top + roster data) | **S9 Exploration + S5 Physics** (+ S4 roster, S6 career/booking) | Free-roam exploration structure (locker room -> backstage -> arena -> town), career/booking loop data, carry/grapple/throw physics feel, roster/attire/moves data into S4/S1 |
| **Human Fall Flat** (2,279.6 MB rar, 24 parts) | S5 Physics + S2 Grapple/grip + S9 Exploration + S7 Modes | Soft-body grab/climb/carry physics -> grip closure, ladder/cage climb, carry-and-aim, flop ragdoll; level props as interactive backstage/exploration physics toys; co-op grab puzzles -> tag-team / double-team grapple logic |
| **TRAUMA Pro Wrestling** (1,192.9 MB; Unity `sharedassets` chunks 827.1 MB) | S1 Moves + S3 Entrances + S4 Models + S11 Arenas | Wrestling-native moves, entrance motions, wrestler bodies/attires, arena/stage geometry — decoded from Unity assets to GLB/clip JSON |
| **Gang Beasts** (Unity dlls/data ~130.2 MB top, 1.3 GB total) | S5 Physics + S2 Grapple + S7 Modes | Jelly-body grab/headbutt/climb-out physics -> multi-man grapple, Rumble over-the-top elimination struggle, apron/rope hang; party-mode rules -> multi-man match variants |
| **Toribash** (15.7 MB listed, 395 MB total) | S5 Physics + S6 Combat (submission/limb damage) | Joint-by-joint torque model -> submission crank/resist tuning, limb-targeting damage, strain-break thresholds |
| **Fire Pro Wrestling World** (exe+cdx 36.7 MB listed; Unity data 3,736.7 MB top, 5.1 GB total) | S6 AI/logic + S1 Movesets + S13 Creation + S12 Audio | CPU logic/tendencies -> AI behavior tree (incl. the missing pin/submit/finisher decisions), moveset/timing tables, creation parts, theme/voice audio, referee logic |
| **WWE 2K19 packs** (entrance/move, see §3) | S3 Entrances + S1 Moves + S4 Models + S11 Arenas | Entrance motions/props, move clips, bodies/attires, arena graphics |
| **WWE 2K22 alt-source** (bf00–bf02 tree, 5.7 GB README) | S1 Moves + S4 Models + S10 Weapons/props + S11 Arenas + S6 MoveData | Animation, Characters, Belts, Props, Arena, Havok physics data, MoveData/Roster tables |
| **WWE 2K26 exe parts + raw** (719.9 MB packed; arena-defs 33 `.jsfb`) | S6 Data tables + S11 Arena-defs + S1 MoveData + S13 Creation tables | Decoded data only: moveset/creation/arena definition tables wired into data layer (binary inventoried, not run) |
| **2K28 moves zip** (76.3 MB) | S1 Moves (first) | New move clips -> clip library + movesets |
| **1,100+ `.pac`** (entrance 185 + entrance-full 919 + moves 13+) | S3 Entrances + S1 Moves + S10 Props | Entrance motion/props, move motion — decoded to clip JSON/GLB |
| **`.bk2` entrance videos + `.wem`** | S3 Tron/entrances + S12 Audio | Titantron video per wrestler + entrance music/SFX |
| **retargeted-2k26rig** (204 parts, 401.0 MB) | S4 Models/skeletons + S1 native clips | Reassembled GLBs as `rig2k` bodies that bind 2K clips natively |
| **Def Jam / AKI N64 five / No Mercy / VPW2 / Urban Reign** (moves data dirs) | S1 Moves + S6 Combat/AI + S7 Modes | Move libraries, damage/reversal data, grapple-system rules (AKI strong/weak grapple), six-sided ring arena |
| **Red Faction Guerrilla** (extracted 192.8 MB) | S5 Physics (destruction) + S10 Weapons + S11 Arenas | Breakable-environment rules -> table/barricade/cage destruction, weapon damage feel |
| **mdickie_extracted catalogs** (3 JSON, 8.6 KB) | S9 Exploration + S4 Roster (index layer) | Catalog -> extraction checklist for Wrestling Empire / Hard Time / Infinite Lives content into exploration + roster |

---

## 2. PRIORITY 1 — Moves

### 2.1 `imports/incoming/2k moves 2k28.zip` — 76.3 MB, packed, untouched, 0 refs
- **Expected inside:** a move-clip pack (clip JSON/FBX-style motion + possibly
  a moveset index). UNVERIFIED until unzipped and censused.
- **Consumes:** S1 Moves/clips + moveset library (673 movesets cited in
  audits); S6 finisher/signature assignment per character.
- **Conversion:** pipeline steps 1–7; unzip -> census -> decode each clip to
  `.json.jgz` in `assets/moves/clips/` naming -> role-map/moveset registration
  -> retarget check on family A + `rig2k` (bridge row if new bone names) ->
  pack wired slice. Dedupe against existing `clips/` + `clips-animit/` by
  hash so the pack does not double-ship a move.
- **Proof shot:** one named 2K28-only move delivered in a live match on a
  family-A body (not puppet), attacker + receiver both posed by the clip,
  HUD showing the move name. Video, not still — motion is the claim.

### 2.2 2K19 moves pack — `wwe2k19-moves-pack.tar.gz` ~123 MB packed + `2k19-packs/moves/` 20.9 MB+ (13 `.pac`, motion dir unlisted)
- **Expected inside:** 2K19 move motion (`.pac` containers), possibly paired
  attacker/receiver tracks.
- **Consumes:** S1 Moves, S2 pair staging (receiver dock + `off.angle` fix is
  the prerequisite for behind/left receiver placement), S6 damage/timing.
- **Conversion:** diff packed archive vs existing `moves/moves-extracted/`
  first (audits flag possible duplicate — unpack only the gap) -> decode
  `.pac` motion to clip JSON keeping source bone names -> pair files with
  `_staging` where receiver track exists -> moveset registration -> retarget
  to A/B/`rig2k`.
- **Proof shot:** a paired 2K19 grapple (e.g. suplex family) in live match
  with receiver docked at the staged angle (not just attacker+facing×0.62 m)
  and fingers closed on the grip — proves moves + pair + grip together.

### 2.3 clips already extracted but unwired (context rows — same S1 wiring)
- `clips-animit-retargeted/` ≥1,000 JSON / ≥155.1 MB, **0 refs**: already
  retargeted — pure registration (manifest + role-map like `clips-animit`),
  no decode. Proof: ANIMFIX REACT/getup clip playing on a family-A body.
- `clips-animit/` ≥1,000 / ≥684.15 MB + `clips/` ≥1,000 / ≥187.53 MB (150
  `.jgz` game-ready): census past the 1,000 cap, gzip tail to `.jgz`, pack
  the wired slice (today pack = 0 clips). Proof: match start with clip
  counter >0 resident and no puppet-only motion.
- AKI five / No Mercy / VPW2 / Def Jam / Urban Reign move data: index-first
  registration into moveset + damage/reversal tables (S1/S6). Proof: AKI
  strong-grapple move selectable in moveset and delivered in match.

---

## 3. PRIORITY 2 — Entrances (1,100 `.pac` + 2K19 packs + `.bk2`/`.wem`)

### 3.1 The 1,100+ `.pac` set — entrance 185 (226.7 MB) + entrance-full 919 (743.1 MB) + moves 13+ (20.9 MB+)
- **Expected inside:** per-wrestler entrance motion, stage/ramp props,
  pyro/lighting cues, possibly tron references; moves `.pac` = §2.2.
  Extracted from archives, **never decoded**; HTML refs to `2k19-packs`: 0.
- **Consumes:** S3 Entrances (walkout motion, ramp walk, in-ring pose),
  S10 props, S11 stage geometry, S14 entrance camera cuts.
- **Conversion:** census all 1,104+ `.pac` by wrestler/entrance id -> decode
  motion to clip JSON + props to GLB -> entrance-kit registration (motion +
  music + tron + pyro timing as one entrance record per wrestler) ->
  retarget walk/pose clips to A/B/`rig2k` -> dedupe entrance vs
  entrance-full (full = superset? verify by hash, keep the larger).
- **Proof shot:** full entrance video: challenger walkout on ramp with decoded
  2K19 motion (not generic walk), stage prop present, camera cut on cue,
  skip chip working, bell only after both entrances. This is the system with
  the longest silent-failure history — video or it did not happen.

### 3.2 2K19 entrance archives — `entrance-orig.zip` 567.3 MB (23 parts) + `wwe2k19-entrance-pack.tar.gz` 175.1 MB (8 parts)
- **Expected inside:** same entrance content as §3.1 in archive form;
  extracted copies already exist in `entrance/` (UNVERIFIED complete).
- **Consumes:** S3 — as the **gap-fill source** for §3.1, not a second copy.
- **Conversion:** hash-diff archive contents vs extracted tree; decode only
  files missing from §3.1 census; then archive is retired to repo-only
  backup (not packed, not deleted until diff is proven empty).
- **Proof shot:** census report line "archive-only files: 0" + one entrance
  that only existed in the archive playing in game (or the zero line alone
  if truly duplicate).

### 3.3 `.bk2` entrance videos + `.wem` audio — in `models/2k26` + `2k20` (e.g. 57.8 MB, 51.5 MB singles), 0 HTML refs
- **Expected inside:** Bink titantron/entrance video per wrestler; Wwise
  `.wem` entrance themes/SFX. Also `bf56/bf57/bf90-videos/Movies/`
  (Arena/Entrance/MyCareer/titantron — contents UNVERIFIED, not walked).
- **Consumes:** S3 tron screen + entrance presentation, S12 audio (themes),
  S11 arena tron surfaces.
- **Conversion:** census every `.bk2`/`.wem` by wrestler id -> transcode
  video to WebM (tron resolution, loop-trimmed) + audio to OGG -> attach to
  the §3.1 entrance record (motion+tron+music one unit) -> pack only the
  roster's trons/themes for phone (video is the pack-size risk; stream/lazy
  load per match card).
- **Proof shot:** entrance frame with the wrestler's own tron video playing
  on the arena screen, name graphic up, theme audible (video capture with
  audio), walkout motion synced to the same entrance record.

---

## 4. PRIORITY 3 — Models / skeletons

### 4.1 `assets/retargeted-2k26rig/` — 204 chunk parts, 401.0 MB, never reassembled, 0 refs
- **Expected inside:** chunked GLBs already retargeted onto the 2K26 rig
  (`J_`/`H_` bones, ATLAS_VANCE family) + `renders/`.
- **Consumes:** S4 roster as native `rig2k` bodies; S1 — these are the bodies
  `BANNON_K26` clips bind to **without** retarget, widening native-clip
  coverage past ATLAS_VANCE alone.
- **Conversion:** reassemble parts -> hash-verify -> skeleton census per GLB
  (joint count/names vs ATLAS 175) -> flag `rig2k` at bind -> roster/attire
  picker registration -> pack wired slice. Any GLB that is actually family A
  gets relabeled honestly, not forced into `rig2k`.
- **Proof shot:** a retargeted-rig wrestler in match playing a native 2K26
  clip (ANIMFIX ACTION on) with no puppet overlay — side-by-side frame vs
  same clip on ATLAS_VANCE.

### 4.2 Model libraries already extracted (wiring sweep, same S4)
- `models/2k26` 238 dirs / 2,530.4 MB / 423 refs; `models/2k19` 44 dirs /
  1,244.6 MB / 111 refs; `characters` 140 files / 2,033.7 MB / 89 refs
  (incl. chunked GLBs kiko_tanaka/theory 165.6 MB to reassemble);
  2k20/22/23/24/25, wk1/wk2/koc2/vpw2 small sets. Attire-level census ->
  picker registration -> pack slice. Flags from skeleton audit ride along:
  MAIME 0-joint mislabeled "rigready", 8 unrigged, SOMBRA_NEGRA/STICKUP_HQ
  bloat, 15 dead twins, family-B no-fingers, `bone_10..19` naming.
- **Proof shot:** attire picker showing a previously unreferenced attire,
  then that attire in-ring posed by a clip (fingers visible on family A).

### 4.3 `2k26-raw` exe parts — `WWE2K26_x64.exe` 29 parts + rar, 719.9 MB packed; `arena-defs` 33 `.jsfb`
- **Expected inside:** the retail binary (inventory only) + extracted data
  beside it: arena definitions, baked files (`bakedfile02/50.cak`).
- **Consumes:** S11 arena-defs -> arena select/lighting/stage layout;
  S6/S13/S1 data tables already decoded in `assets/reference/wwe2k26`
  (create-moveset jsfb dumps, 10 `.json.gz` catalogs, 562 unexpanded dirs)
  and `wwe2k22` reference (492 dirs) -> moveset/creation/roster data layer.
- **Conversion:** census + decode `.jsfb`/catalog tables to JSON -> register
  in data layer -> arena-def wiring. The exe parts themselves are
  hash-inventoried and stay packed in repo; **the wired product is the
  decoded data**, which is what 100%-decoded means for a binary.
- **Proof shot:** arena select loading an arena from a decoded arena-def
  (stage, tron, lighting as defined) + moveset screen populated from a
  decoded create-moveset table.

---

## 5. PRIORITY 4 — Alt-source wrestling games (each fully wired, none study-only)

### 5.1 TRAUMA Pro Wrestling — 1,192.9 MB, Unity `sharedassets*.part` 827.1 MB (11 files)
- **Expected inside:** Unity scenes/assets: wrestler meshes+rigs, move/
  entrance animations, arena/stage, UI, audio.
- **Consumes:** S1 moves, S3 entrances, S4 models, S11 arenas, S12 audio.
- **Conversion:** reassemble chunks -> Unity asset extraction -> mesh/rig to
  GLB (source names kept), animation to clip JSON, audio to OGG -> register
  in roster/moveset/entrance records -> retarget clips A/B/`rig2k`.
- **Proof shot:** TRAUMA wrestler entrance + one signature move in a Bannon
  match, in a TRAUMA arena.

### 5.2 Fire Pro Wrestling World — 5.1 GB total (Unity data 3,736.7 MB top; dlc: firepromoter, njpw_story1, theme_music, voices)
- **Expected inside:** 2D sprite wrestlers/parts, move + logic data,
  creation parts, themes/voices, promoter-mode tables.
- **Consumes:** S6 AI logic (tendencies, pin/submit/finisher decisions — the
  #1 gameplay gap), S1 moveset/timing tables, S13 creation parts (as
  reference decals/parts where 2D), S12 themes/voices, S7 promoter mode ->
  booking/GM mode data.
- **Conversion:** Unity extraction -> logic/timing tables to JSON behavior-
  tree parameters (per-fighter DNA ranges) -> moveset registration ->
  audio decode -> promoter tables to mode data.
- **Proof shot:** AI-vs-AI match where the Fire-Pro-logic AI attempts a pin
  after a finisher and a submission on a worked limb (the exact nodes
  missing today), logic values visible in debug overlay.

### 5.3 MDickie Wrestling Empire — 253.9 MB top (Unity), 410 MB total; `mdickie_extracted` = 3 catalog JSONs only
- **Boss mapping: S9 Exploration + S5 Physics** (+ S4 roster/moves, S6 career).
- **Expected inside:** Unity wrestler bodies/attires, move animations,
  backstage/arena/town environments, career/booking data, physics-driven
  grapple/carry behaviour.
- **Conversion:** catalog JSONs become the extraction checklist -> Unity
  extraction -> environments to GLB exploration zones (locker/backstage/
  arena/town connected, walkable) -> bodies/attires to roster GLB, moves to
  clip JSON -> carry/grapple physics parameters (grip strain, throw impulse,
  ragdoll recovery) into S2/S5 tuning tables -> career tables to S9 loop.
- **Proof shot:** player walks locker room -> backstage -> ramp in
  exploration, bumps an NPC wrestler, grapple-carries them through a doorway
  with physics strain visible — exploration + physics in one clip.

### 5.4 WWE 2K22 alt-source — bf00–bf02 tree, 5.7 GB README, 492 unexpanded dirs
- **Expected inside:** Animation / Arena / Belts / Characters / Havok /
  MoveData / Props / Roster (bf00), Belts/Characters (bf01/02).
- **Consumes:** S1 animation, S4 characters/belts, S10 props, S11 arena,
  S5 Havok physics data -> ragdoll/cloth params, S6 MoveData/Roster tables.
- **Conversion:** census bf00/Characters first -> decode to GLB/clip JSON/
  data JSON -> register vs existing `models/2k22` (9 refs) gap only.
- **Proof shot:** a 2K22-only character + belt + prop in match, Havok-tuned
  ragdoll bump on the receiving end.

### 5.5 WWE 2K19 essential alt-source — 2.7 GB README (`movies/`, `pac/`, arena-graphics mods)
- **Consumes:** S3 movies -> tron (§3.3 pipeline), S11 arena graphics,
  S1/S4 gap-fill vs §3.1 census. Proof: arena with 2K19 graphics pack +
  tron movie playing.

### 5.6 Gang Beasts — 1.3 GB total (Unity data 130.2 MB top)
- **Expected inside:** soft-body character rigs, grab/climb/headbutt
  animation+physics, party arenas.
- **Consumes:** S5 jelly-grab physics -> multi-man grapple + Rumble
  elimination struggle (hang/climb-back), S2 grip, S7 multi-man mode rules,
  S11 party arenas as hardcore/backstage zones.
- **Conversion:** Unity extraction -> physics parameters (grab strength,
  limb floppiness, headbutt impulse) to S5 tuning; arenas to GLB zones;
  mode rules to S7 data.
- **Proof shot:** 4-man match, one wrestler hanging from top rope by grip
  strength, climbing back in; another eliminated over the top — Rumble rule
  that does not exist today.

### 5.7 Toribash — 395 MB total
- **Expected inside:** joint-torque fight data, move/replay library.
- **Consumes:** S6 submission torque model + limb damage + strain-break
  thresholds (S5). Conversion: parameter/table decode to JSON tuning;
  replay moves registered as submission variants. Proof: submission crank
  with per-joint torque readout, tap at constraint failure.

---

## 6. PRIORITY 5 — Overgrowth + Human Fall Flat + Red Faction (physics/combat/modes)

### 6.1 Overgrowth v1.4.0 — 8,148.6 MB, one zip in 83 parts, 0 refs — **boss mapping**
**Overgrowth -> S7 Modes, S5 Physics, S8 God Within, S6 Combat; its physics
folded into the WWE 2K systems (S1 clips, S2 grapple, S5 ragdoll/ropes, S6
hit reaction/reversals).**
- **Expected inside:** character models+rigs (rabbit/wolf/etc.), animation
  set (strikes, kicks, throws, counters, parkour locomotion, weapon moves),
  levels/arenas, weapons, audio, and the active-ragdoll combat parameters
  (momentum, balance, joint torque, hit reaction, recovery).
- **Conversion:**
  1. Reassemble 83 parts, hash-verify, census (models / anims / levels /
     weapons / audio / data).
  2. Animations -> clip JSON, registered as God Within combat moves +
     parkour locomotion set; retarget to family A + `rig2k` (bridge rows
     for its bone names).
  3. Characters -> GLB roster entries for God Within mode; weapons -> S10
     GLB + grip offsets.
  4. Levels -> GLB exploration/combat arenas for God Within + backstage-
     brawl zones (S8/S9/S11).
  5. Physics parameters -> tuning tables consumed by S5/S2/S6: active-
     ragdoll blend (animation <-> ragdoll on bump), momentum-scaled strike
     damage/knockback, counter/reversal windows, balance/recovery after
     throws, weapon disarm — applied inside the normal WWE 2K match engine,
     not a separate demo.
  6. Mode rules -> S7: arena/parkour combat mode + God Within progression
     structure.
- **Proof shots (all four required — one per boss-mapped system):**
  1. *God Within/combat:* God Within match, Overgrowth counter-throw clip
     delivered on a Bannon body.
  2. *Physics into 2K:* normal 2K-rules match, bump blending into active
     ragdoll and recovering to feet (no canned getup), momentum knockback
     visible.
  3. *Modes:* mode-select screen with Overgrowth arena mode playable start
     to finish.
  4. *Exploration/arena:* player parkour-traverses an Overgrowth level
     geometry in-game.

### 6.2 Human Fall Flat — 2,279.6 MB, one rar in 24 parts (+ `partial/`), 0 refs
- **Expected inside:** soft-body character rig, grab/climb/carry animation+
  physics, physics-puzzle levels/props, audio.
- **Consumes:** S5 soft-body grab/climb/carry -> S2 grip closure + ladder/
  cage climb + carry-and-aim feel; flop ragdoll -> bump selling; level
  props -> S9 exploration interactive physics; co-op grab -> S7 tag/double-
  team grapple logic.
- **Conversion:** reassemble + census -> rig/animation decode to clip JSON
  (climb/carry/grab cycles) -> physics parameters (grip force, arm stretch,
  climb pull) to S2/S5 tuning, including the GLB finger-bone grip pose fix
  (family A 30 finger bones driven from grab state) -> props/levels to GLB
  exploration zones.
- **Proof shot:** wrestler climbs a ladder hand-over-hand with grip physics,
  grabs the belt, gets pulled down into a flop ragdoll; close-up frame of
  fingers closed on the rung (grip proof).

### 6.3 Red Faction Guerrilla — extracted 192.8 MB (anims, cloth_sim, chunks)
- **Expected inside:** destruction/chunk data, cloth sim, animations.
- **Consumes:** S5 breakable-environment rules -> tables/barricades/cage
  destruction stages, S10 weapon damage, cloth params -> attire/rope cloth.
- **Conversion:** census -> destruction-stage tables + cloth parameters to
  JSON tuning; chunk meshes to breakable prop GLBs. Proof: table breaks in
  stages under a slam, barricade dents then gives — not one-piece swap.

---

## 7. PRIORITY 6 — Audio / creation / arenas / leftovers (still 100% wired)

| Set | Size / refs | Wires into | Conversion | Proof shot |
|---|---|---|---|---|
| `assets/audio` + `audio/2k26` themes | ~412 MB + 123 files 70.7 MB / 4 refs | S12 + S3 entrance records | Census by wrestler/event -> OGG -> entrance/SFX registration; pack roster slice | Entrance with theme + crowd swell + impact SFX in one capture |
| `assets/creation` | 736 GLB / 2,122 files / 38 refs | S13 creation suite | Manifest census -> part registration by slot; verify dynamic load in game first (undercount possible) | Create-a-wrestler built from previously unreferenced parts, then in match |
| Arena sets (2K26 46 GLB, reference arena 59+8 GLB, defjam six-sided) | 132.79 + 61.43 + 39.52 MB | S11 arena select | Attire-style census -> arena registration + §4.3 arena-defs | Arena select -> match in six-sided ring |
| Weapons 2K26 (60 GLB) + props weapons | 27.3 MB / referenced, unpacked | S10 + under-ring pull flow (to build) | Pack wired 16 first, then 44; grip offsets per weapon | Kendo stick pulled from under ring, grip close-up, breakable use |
| Reference decodes (wwe2k26 562 dirs, wwe2k22 492 dirs, vpw2 3,711 files) | 365.7 MB counted, PARTIAL | S1/S6/S13 data layer | Census -> table decode -> registration | Moveset/creation screens populated from decoded tables |
| Root/import tool zips (13 + modly etc.) | 59.7 + 24.5 MB | Build pipeline (not gameplay) | Dedupe vs extracted twins after hash verify; tools registered in pipeline, not packed | Census line: twin-verified, zero unique files lost |
| drive-archive video | 143.7 MB | S3 tron/evidence library | Census -> transcode -> tron registration | Archived clip playing on tron |

---

## 8. Order of work (one line each, moves/entrances first)

1. 2K28 moves zip (§2.1) + clips-animit-retargeted registration (§2.3) — moves on screen fastest.
2. 1,100 `.pac` decode + `.bk2`/`.wem` transcode as single entrance records (§3) — entrances whole.
3. 2K19 moves pack gap + pair/grip/contact-IK prerequisites (§2.2, S2) — suplex proof.
4. retargeted-2k26rig reassembly (§4.1) + model/attire sweep (§4.2) — native-clip bodies.
5. TRAUMA + Fire Pro logic + Wrestling Empire exploration/physics (§5.1–5.3).
6. 2K22/2K19 alt-source gap-fill, Gang Beasts, Toribash (§5.4–5.7).
7. Overgrowth four-system wiring (§6.1), Human Fall Flat grip/climb (§6.2), Red Faction destruction (§6.3).
8. Audio/creation/arena/weapons sweeps + reference-table decode (§7, §4.3).

**Blockers named, not buried:** ANIMFIX v1.4-vs-v1.5 collision must resolve
before role-map wiring lands (S1); AI pin/submit/finisher nodes + HP scale
fix (GAMEPLAY_AUDIT B1–B3) gate the value of every new move/finisher clip;
pack currently ships zero clips, so step 1 includes packing the wired clip
slice; every "expected inside" above stays UNVERIFIED until its census step
runs. Repo total 150–160 GB remains boss figure, unverified by connector.
