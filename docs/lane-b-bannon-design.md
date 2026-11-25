# Bannon streaming architecture — the 2K26 way (Lane B design)

Date: 2026-11-23. Author: streaming lane B.
Status: design record only. No repo writes, no pushes, no merges, no redeploys.
Sources: `~/workspace/bannon-performance-fix.md` (364 lines, 2026-11-23),
`~/workspace/bannon-performance-fix/lane-a-load.md`,
`~/workspace/bannon-performance-fix/lane-b-geometry.md`,
`~/workspace/bannon-performance-fix/lane-c-runtime.md`,
`~/workspace/bannon-how-2k-builds-it.md` (2026-11-22),
`~/workspace/bannon-cak-extracted-report.md` (2026-11-22),
`~/workspace/bannon-all-animation-packs-clips-100.md` (§L2.1–L2.6),
`~/workspace/bannon-2k26-show-universe-island.md` (§5.2–5.3, §2.5).
Fixes lane: `~/workspace/bannon-fixes-2k26/` **does not exist yet** (checked
2026-11-23) — this design is written so the fixes lane can build its patch
bricks from it (§6).
Menu lane: `~/workspace/bannon-main-menu-2k.md` **does not exist yet**
(checked 2026-11-23) — this design is written to fit it (§5, §8).

Owner's words for this design: "like a cloud way or a server way where all
the files stay in the game and don't have to be pulled in or rendered all at
once. Do it just how WWE 2K does it."
Owner's standing order (2026-11-23, blunt): stop doing it the amateur way —
do it just like 2K does it, straight from their code and files. Every claim
about how 2K26 loads, renders, and stores files must come from the
decrypted / extracted / deciphered files we actually hold. Where the
evidence runs out, say so — never fill the gap with an amateur guess.
Owner addition (2026-11-23): the main menu must be like the 2K game with
John Cena on the cover — **verified: WWE 2K23, John Cena cover athlete on
every edition** (2K announcement 2026-01-23, via GameSpot / WWE.com) —
where you can play and practice from the menu itself. A live menu that
keeps the arena and fighters loaded, so entering a match doesn't mean a
fresh load.

## 0. The evidence rule — what "just like 2K" can and cannot mean here

This is the most important section, because the owner ordered honesty
about it. Two facts bound everything below:

1. **2K26 is an installed console/PC game, not a streaming web game.**
   Its depot is 142.03 GiB (15 `.cak` / 113.90 GiB + 95 `.pck` / 27.16
   GiB, SteamDB depot 3717071). On a console or PC the files sit on
   local disk after install; the game reads from disk. There is no
   "cloud/server way" inside 2K26 itself. Bannon's "server way" is
   therefore an **adaptation**, not a copy: the VM (`/var/www/bannon`)
   is Bannon's disk, and the phone's service-worker cache is Bannon's
   install. The design below maps 2K26's *file organisation* onto that
   shape — it does not pretend 2K26 streams over HTTP.
2. **No 2K26 runtime loader code is in hand.** Visual Concepts' engine
   is proprietary; there is no public SDK and no engine source in the
   files held. What is in hand is the *shipped file organisation*:
   archives, banks, tables, profiles, part files. That organisation is
   real evidence for what *can* be loaded selectively — a banked clip
   file, a profile that references parts instead of containing them —
   but it is **not** evidence for what 2K26's runtime actually loads,
   in what order, on what trigger, or with what memory budget. Any
   sentence in §1 marked **NOT EVIDENCED** is a design choice by this
   lane, labelled as such, and is a question for lane A — not a fact
   about 2K26.

Evidence labels used throughout: **[E]** = evidenced by a file or record
cited in-line; **[D]** = design decision by this lane, grounded in the
measured Bannon failure it fixes, not a claim about 2K26; **[?]** = open
question, listed in §7.

### What 2K26's files actually show about storage [E]

- **Ship format is archives, not loose files.** 15 `.cak` (113.90 GiB)
  + 95 `.pck` sound banks (27.16 GiB). `bakedfile01/02/03.cak` are the
  ones most decoded work comes from. Extraction is Aurora CAK Foundry
  v1.7.5 / BakeIT.Core — one CAK at a time, 13–22 GB free each.
  (`bannon-how-2k-builds-it.md` §1; `bannon-2k26-show-universe-island.md` §5.3.)
- **CAK contents are largely NOT in hand.** 7 CAKs still unmapped
  (bf51/56/57/60/61/80/100, 95.94 GB stored, 87.6% of CAK bytes);
  bf51/bf80 are community-identified as hi-res textures, bf61/bf100
  smaller textures, bf56/57/60 fully unknown. Separately, the 10 mod
  packs: **8 of 10 outer-extracted and catalogued**; 2 dead/blocked;
  and of the 8 `.cak` files inventoried (1,391,560,722 B), **no file
  listing can be produced on Linux** — they are `FDIR` containers with
  an obfuscated payload; only a handful of strings are readable
  (`Created Using ArenaFX addon`, Havok texture markers, one
  `LED_Arena_010_e`). Nothing about the inside of any `.cak` beyond
  headers and those strings has been verified.
  (`bannon-cak-extracted-report.md` §§1, 5.)
- **Clips are stored in banks, one clip per JSON after decode [E].**
  2K26 main banks: 4,829 clip records in 26 banks (bakedfile01 +
  bakedfile03); 169 decoded, 97 landed (26 motions, 71.1 MB),
  932 verified moves (774 named). MotionArea banks: 78 banks, 19,630
  entries. Port packs: 30 unique `.clips` banks, 1,221 entries, 1,207
  clip JSONs on disk (2.0 GB). Bank names are motion-area ranges
  (e.g. `MotionArea_26000_26500`: 769 entries). Clips are 60 fps,
  per-track translation offsets (cm) + absolute local quaternions,
  166-joint 2K26 skeleton space. **5,890 bank rows are NOT extracted**
  — they need the owner's 2K26 install + Aurora on Windows.
  (`bannon-how-2k-builds-it.md` §5; `bannon-all-animation-packs-clips-100.md` L2.1–L2.5.)
- **Arenas are data + parts, not one big mesh [E].** A `.arenaprofile`
  is a single-line CSV, 56/58 fields: part hashes, slot ids, announcer,
  logo field, show, venue size, era. **Profiles carry NO geometry and
  NO textures.** 37 real profiles in hand. Create-An-Arena categories:
  Venue shells, Crowd, Movie, Arena Lighting, Props (**128 points**,
  placeable anywhere except ramp/ring/most of ringside), Stage, Ring,
  Ring Side, Ribbons/signage, 12 menu images; 2,000 image slots.
  (`bannon-how-2k-builds-it.md` §§1, 6.)
- **One part = one file, instanced by placement [E].** Rope is one
  4,064-tri span placed ×12; turnbuckle one 842-tri part placed ×12;
  LED apron one side placed ×4. Skinned where it moves (rope 26 joints,
  apron 66, mat 19), static where it doesn't (barricade, floor,
  mattress, titantron: 0 joints). **No LODs in any ring-kit GLB parsed.**
  (`bannon-how-2k-builds-it.md` §2.)
- **Characters: one template rig, attires as separate meshes [E].**
  166-joint rest skeleton; stock attires 30,084–103,798 tris each;
  up to 16 skin influences per vertex. **2K does not ship an 18k
  wrestler** — the 18k fighter target is a Bannon phone layer.
  (`bannon-how-2k-builds-it.md` §3.)
- **Audio is banks, not loose files [E].** 90 `.pck` banks, 27.16 GB,
  catalogued not decoded; `MusicList.jsfb` missing.
  (`bannon-how-2k-builds-it.md` §§0, 6.)
- **Tables are `.jsfb`, strings are `.sdb` — and the SDB is encrypted,
  0 decoded [E].** 408 Island `.jsfb` decoded; registries 12/12.
  (`bannon-how-2k-builds-it.md` §1; `bannon-2k26-show-universe-island.md` §2.)
- **Crowd: 2K does not ship crowd people as geometry in the files
  Bannon has [E].** 2K19 PACs have only `crowdseats` textures; 2K26
  CAK crowd geometry is in the unmapped CAKs. Bannon's crowd is
  procedural fans on real 2K19 bowl profiles — a Bannon build,
  honestly labelled, not 2K crowd geometry.
  (`bannon-how-2k-builds-it.md` §6.)

The design principle that *is* evidenced, and that this whole design
is built on: **2K26 ships its game as small, separately-addressable
units (one bank, one profile, one part, one clip) referenced by
tables — never as one monolith that must all be present before play.**
Bannon today does the opposite (one 5.6 MB HTML, one 1,023.6 MB
roster queue, one 71.1 MB clip corpus warmed at the bell). The fix is
to make Bannon's units match 2K26's units, and load only the units
the current screen needs. Everything in §3–§5 is that principle
applied to the measured failures.

---

## 1. Failure → 2K26-behaviour map

For each measured failure: what Bannon does today, what the 2K26
evidence shows, and what this design does about it. "2K26 behaviour"
is stated only where a cited file shows it; otherwise it is marked
**NOT EVIDENCED — lane A question**.

### L1 — Duplicate GLB requests + stale-load guard discards the good parse

- **Bannon today (measured):** `loadFighterModel` requests the same
  URL twice at the identical millisecond; each bumps `_modelReqId`
  and the guard throws away the finished parse. First successful bind
  **62.9 s** (in-file measurement).
- **2K26 behaviour:** **NOT EVIDENCED.** No 2K26 loader code is in
  hand; nothing in the files shows how 2K26 dedupes in-flight asset
  requests or guards stale loads. (Lane A question A-1.)
- **What the files do show [E]:** a part is one file loaded once and
  instanced (rope ×12 from one GLB). A duplicate request for the same
  part file would be pointless in that organisation — but that is an
  inference from organisation, not a measured runtime behaviour.
- **Design:** single-flight loader — one in-flight request per URL
  per side, keyed on the URL; the finished parse is never discarded
  by a later request id; the resident fighter (§5) loads exactly once
  and is never re-requested. Implements P0-1. The resident layer
  makes this stricter, not looser: the menu fighter's one load is the
  load the whole session depends on.

### L2 — Roster preload: 105 GLBs / 1,023.6 MB serial-parsed on the menu

- **Bannon today (measured):** `preloadRoster()` 3 s after load queues
  all 105 `CHAR_MODEL_DEFAULTS` URLs, one at a time with 500 ms gaps,
  full download + GLTFLoader parse + clone + GPU upload on the main
  thread, while on the menu. Largest single GLB ~33 MB.
- **2K26 behaviour:** **NOT EVIDENCED as a runtime behaviour.**
  Nothing in hand shows 2K26's roster/menu loading (whether it loads
  all superstar models at menu, or per-pick). (Lane A question A-2.)
  What *is* evidenced [E] is the organisation that makes per-pick
  loading possible: one template rig, attires as separate meshes on
  the same rig, stock attires as separate files (30k–104k tris each),
  and no roster-wide bundle file in the decoded set. There is no
  "load the whole roster" file in 2K26's shipped format — but absence
  of a bundle file is not proof of the runtime order.
- **Design:** kill the preload (P0-2, unchanged). Resident set (§5)
  is the menu pair only — **the menu's resident arena + practice
  fighter, not all 105 characters.** A fighter loads on pick only,
  from the server into the SW cache, then binds from cache. The
  parse cache (the one thing already working — a cached URL binds in
  milliseconds) is kept and extended across visits by the SW (§4).

### L3 — 5.6 MB single-file HTML; DOMContentLoaded 26,435 ms vs engine ready 3,966 ms

- **Bannon today (measured):** 5,614,597 B; 4,972,821 B inline JS in
  274 blocks + 23 parser-blocking vendor scripts, no async/defer, no
  code splitting. ~22.5 s staring at nothing.
- **2K26 behaviour:** **NOT EVIDENCED as a runtime behaviour.**
  2K26 has no HTML shell. What is evidenced [E] is the *shape* of the
  opposite: 2K26's game is not one monolith — it is archives + banks
  + tables + profiles + part files, each separately addressable
  (§0). The Bannon equivalent of "not one monolith" is: a small boot
  shell + separately-addressable units (§3). That is an analogy from
  file organisation, labelled as such — not a claim that 2K26 splits
  code this way.
- **Design:** boot shell only (§3a); everything else is a unit loaded
  on demand. Implements P0-5 (in part, host side), P2-14 (phased,
  see §6 flag F-1).

### L4 — Match-start pile-up in `startFight()`: rebuild both fighters, re-request GLBs, `renderer.compile()` at the bell, 240 clip fetches / 30 s, 71.1 MB clip corpus

- **Bannon today (measured):** both fighters rebuilt from scratch,
  GLBs re-requested, compile at the bell + watchers at
  300/900/2000/4000 ms, clip warm fetches fire (240 fetches in 30 s
  of play; ~4 s per clip serial in harness).
- **2K26 behaviour:** **NOT EVIDENCED as a runtime behaviour.**
  Nothing in hand shows when 2K26 compiles shaders, warms
  animations, or loads a match (loading screen? entrance?). (Lane A
  questions A-3, A-4.) What is evidenced [E]:
  - Clips live in **banks by motion-area range**, and after decode
    are **one JSON per clip** — so warming "the clips for the two
    fighters in the match" is a real, addressable subset, not a
    whole-corpus operation. The landed set is 97 clips / 71.1 MB for
    26 motions; the per-match subset is defined by the two fighters'
    movesets, not by the corpus.
  - Arenas are **profiles referencing parts** — so a match's arena is
    a small spec + its part files, not a re-fetch of every arena.
  - **No LODs in the ring-kit files** — 2K does not solve match-start
    cost with LOD files; Bannon's LOD/impostor work is a Bannon phone
    layer, not a 2K behaviour.
- **Design:** the live menu (§5) removes the pile-up structurally.
  Match entry is a handoff, not a rebuild: the resident fighter stays
  bound; only the second fighter streams in; compile/warm move to
  menu-idle and entrance time (§3c); clips load lazily per move with
  the SW cache, warmed only for the two fighters' movesets.
  Implements P1-11. The bell does no heavy work — by the bell,
  everything in play is already bound and compiled.

### L5 — No compression: `.js`/`.json` full price, ~2.8 MB eager JSON, GLBs raw float32

- **Bannon today (measured):** HTML gzips (5.6 → 2.09 MB) but
  `.js`/`.json` do not (three.min.js 603,445 B, roster_movesets.json
  2,075,928 B either way). ~2.80 MB JSON fetched eagerly at script
  evaluation. GLBs raw float32; meshopt decoder registered but files
  not compressed (VIPER precedent 5.63 → 1.11 MB, −80%). No KTX2/Basis.
- **2K26 behaviour:** **PARTLY EVIDENCED [E].** 2K26 ships
  *compressed archives* (`.cak` containers with obfuscated/compressed
  payload; `.pck` banks) and *banked* data — the shipped form is not
  loose raw files. But no 2K26 compression codec, ratio, or
  per-asset policy is in hand, and nothing shows whether 2K26
  compresses geometry with anything like meshopt. (Lane A question
  A-5: what compression, if any, is evidenced inside the extracted
  files?) The meshopt −80% and WebP numbers are Bannon measurements,
  not 2K26 facts — labelled as such.
- **Design:** gzip/Brotli for `.js`/`.json` + long Cache-Control for
  versioned assets on nginx (P0-5, VM lane, not the merge); meshopt
  for real on character GLBs + WebP textures (P2-13); eager JSONs
  deferred to first open of the editor/browser that needs them
  (P1-11). Compression is a Bannon delivery layer on top of 2K26
  files — the files themselves stay the real 2K26 geometry.

### L6 — No PWA: no service worker (sw.js 404), manifest is a 4.48 GB deploy inventory, no Cache-Control, engine re-parsed every load

- **Bannon today (measured):** 0 SW; manifest link points at a
  deploy inventory (3,861 files, 4.48 GB) with no name/start_url/
  display — not a Web App Manifest, not installable. No Cache-Control
  headers; 5.6 MB engine revalidated + re-parsed every load. OTA
  updater only runs inside the Android app, not on web.
- **2K26 behaviour:** **NOT APPLICABLE / NOT EVIDENCED.** 2K26 is an
  installed game; it has no service worker, no web manifest, and no
  HTTP cache. The PWA layer is entirely Bannon's adaptation of
  "installed game" to the web: the SW cache *is* the install.
  (Lane A question A-6 is therefore not "how does 2K26 do PWA" but
  "is there any 2K26 evidence about install/patch layout that maps
  onto a cache-versioning scheme?" — the `.cak`/`.pck` archive split
  is the closest evidenced analogue: versioned archives, not loose
  files; see §4.)
- **Design:** real SW + real manifest (§4). Implements P2-12.
  Repeat visits skip re-download and re-parse of the shell; GLBs and
  clips are cache-first by versioned URL.

### F1 — Full per-fragment PBR on ~815 MeshStandardMaterial instances; LOW/POTATO Lambert swap refuses map-carrying materials

- **Bannon today (measured):** at POTATO still 1.4 FPS, 853 meshes,
  815 Standard materials, 8 lit lights, 176k drawn tris.
- **2K26 behaviour:** **PARTLY EVIDENCED [E] — and it cuts the other
  way.** 2K26's authored materials *are* full PBR: colour + normal +
  (LED only) emissive, metal 0 / rough 0.8 for fabric; the normal map
  is usually the biggest file in the GLB (mat normal 4.87 MB vs colour
  305 KB). 2K spends its detail in the normal map, not in geometry
  (mat is 464 tris). There is **no evidence** 2K26 swaps materials to
  Lambert on weak hardware, and no LODs in the parsed files. The
  Lambert swap is therefore a **Bannon phone layer [D]**, not "how 2K
  does it" — and it must be labelled that way in the fixes lane.
  What *is* 2K's lesson for F1: keep the normal map (it is the
  surface), drop the *extra* PBR maps (roughness/metalness/AO/env)
  first, and never drop the colour map. That is exactly what P0-3
  does (keep `map`, drop the rest) — the design follows it.
- **Design (streaming relevance):** material tier is a *render-time*
  decision, not a load-time one — but it interacts with streaming:
  the phone tier is decided at boot (§3a) and never re-decided
  mid-match, so a streamed-in second fighter or arena part arrives
  already at the phone tier (Lambert for non-fighters at LOW/POTATO),
  instead of arriving as PBR and compiling +15 new programs mid-match
  (the measured 28 → 43 program growth). Implements P0-3 (see §6
  flag F-2 on the lane-C disagreement).

### F2 — Phones start at FULL tier (pixel ratio 2.0, bloom on); only step down after seconds of bad frames

- **Bannon today (measured):** composer up to 2.5× linear = 6.25×
  screen pixels, 5 post passes, bloom = luminosity + 5 mip blurs ×2
  + composite. FULL → POTATO is 82% fewer post-process pixels and
  6.7× frame rate.
- **2K26 behaviour:** **NOT EVIDENCED.** No 2K26 quality-tier,
  resolution-scaling, or dynamic-resolution behaviour is in the files
  in hand. (Lane A question A-7.) Any claim that 2K26 starts low and
  climbs, or scales resolution dynamically, would be invented.
- **Design:** phones start at LOW (P0-4), tier decided at boot before
  the resident set binds, composer ratio settled at 1.0 and verified
  (`window.__composer.__pr`). This is a Bannon phone rule [D],
  justified by the measured 6.7×, not by a 2K26 fact. The streaming
  consequence: the resident set is built at the phone tier from the
  start, so match entry never triggers a tier change + recompile.

### F3 — 16 lights + 2048² PCFSoft shadow over ~449 casters; `frustumCulled=false` on loaded meshes

- **Bannon today (measured):** 16 forward lights, every light
  evaluated for every fragment; `castShadow=true` set on every mesh
  of every loaded GLB by six loader bricks; several bricks also set
  `frustumCulled=false` (drawn even off-screen).
- **2K26 behaviour:** **PARTLY EVIDENCED [E] — for the asset side
  only.** 2K26 parts are *separate files placed from a spec*, and
  static parts are static (barricade/floor/tron 0 joints). That
  organisation is what makes per-part culling and per-part shadow
  flags possible. But **no 2K26 lighting rig, shadow policy, or
  culling behaviour is in hand** — no evidence for how many lights
  2K26 uses in a match, whether it shadows the crowd, or how it
  culls. (Lane A question A-8.) Do not claim "2K26 shadows fighters
  only" — that is Bannon's P1-10 rule, not a 2K26 fact.
- **Design (streaming relevance — "what is never RENDERED", §3e):**
  restore frustum culling on every streamed-in mesh (P1-10); shadow
  casters fighters + ring only; shadow 1024² plain PCF or off on
  phones. A streamed-in arena part that is behind the camera is
  never drawn and never shadow-cast — the streaming budget counts
  *drawn* tris (§3e), not census tris.

### F4 — Crowd 203,355 tris (33% of census) + full instance-buffer re-upload every frame (~570 KB/frame)

- **Bannon today (measured):** touch-low 1,500 fans at ~136 tris/fan;
  `update()` rewrites bob for all fans and sets `needsUpdate` on
  every visible InstancedMesh every frame.
- **2K26 behaviour:** **NOT EVIDENCED — explicitly absent [E].**
  2K does not ship crowd people as geometry in the files Bannon has;
  2K26 CAK crowd geometry is in the unmapped CAKs (bf51/56/57/60/61/
  80/100). Bannon's crowd is procedural on real 2K19 bowl profiles.
  Any claim about how 2K26 renders or streams its crowd would be
  invented. (Lane A question A-9: does crowd geometry exist in any
  extracted file at all?)
- **Design:** far-fan impostors (P1-6) + bob throttle — a Bannon
  build [D], kept honest by that label. Streaming relevance: the
  crowd is part of the *resident* arena (§5) — it loads once with the
  menu arena, at low quality, and is never reloaded per match; far
  bands are impostors from the start, so the resident set's crowd
  cost is ~56,550 tris, not 203,355.

### F5 — Raw arena 233,531 tris (38% of census), 291 meshes, 23 visible skinned

- **Bannon today (measured):** shell 162,604 + floor 78,380 − 7,453
  hidden fixtures; every mesh carries its own Standard material.
- **2K26 behaviour:** **PARTLY EVIDENCED [E].** The 2K26 way is
  *not* one big arena mesh: arenas are profiles + parts, and the
  2K26 ring kit is 17 separate part files. The 233k-tri shell is a
  **2K19** arena (`arstadium00029` + `arfloor00062`), geometry-only,
  57–216 material *slots* with no textures (colour lives in DDS /
  TextureLibrary, not in the GLB) — which is why it renders grey.
  The 2K26-evidenced direction is: arena = spec + parts; the 2K19
  shell is a stopgap that must be textured from its DDS mapping
  before it is shown, not streamed as-is. (Lane A question A-10:
  is the DDS→slot mapping for these two shells in hand?)
- **Design:** arena shell + floor simplify to ~30k, 0 skinned
  (P1-8); the arena is a *resident* spec (§5) — its part files load
  once with the menu, and a match only streams the *dressing* that
  differs (show preset images, tron content, match-type props).

### F6 — Ring kit 119,360 tris / 52 skeletons; ropes 48,768 + barricade 48,448 = 81.5%

- **Bannon today (measured):** 52 separate skeletons updated per
  frame; 12 rope spans × 25 bones re-posed per frame.
- **2K26 behaviour:** **EVIDENCED [E] — this is the cleanest 2K26
  match in the whole map.** One part = one GLB, instanced (rope ×12,
  turnbuckle ×12, apron ×4); skinned only where it deforms (rope 26
  joints, apron 66, mat 19); barricade/floor/tron static, 0 joints.
  Bannon already loads the real 2K26 kit this way — the failure is
  not the organisation, it is that every *clone* gets its own
  skeleton (52 skeletons) and the parts are undecimated for phone.
  2K26's organisation says: instance the part, don't re-skin it per
  copy. (Lane A question A-11: is there any evidence in the extracted
  files for how 2K26 instances a skinned part — shared skeleton or
  per-instance?)
- **Design:** ring kit simplify to ~40k (P1-7: barricade 48,448 →
  ~8,000; rope 4,064 → ~1,000/span); ring is *resident* (§5) — it
  loads once with the menu arena and is never reloaded or rebuilt
  per match. Skeleton sharing is a fixes-lane question, flagged in
  §7 — the design does not assume an answer.

### F7 — Fighters: Locomotive 61,277 tris / 20 meshes vs KOBRA 18,000 / 1 mesh

- **Bannon today (measured):** M_Teeth 7,898 + M_Head 7,652 = 15,550
  tris in two small parts; Locomotive 20 skinned part meshes.
- **2K26 behaviour:** **EVIDENCED [E] — and it sets the limit of
  what "just like 2K" can mean.** 2K26 stock attires are 30,084–
  103,798 tris, on one 166-joint template rig, attires as separate
  meshes on the same rig, up to 16 skin influences. **2K does not
  ship an 18k wrestler.** Decimating to 18k is a Bannon phone layer
  [D], not a 2K behaviour — the design says so plainly so the fixes
  lane doesn't claim otherwise. What *is* 2K's: one rig, separate
  attire meshes (never merge attire into the body — removable attire
  is a Bannon requirement), all influences kept.
- **Design:** fighters decimate to 18k each (P1-9); fighters +
  ref ≤ 54k. Streaming relevance: a fighter is one unit (one GLB +
  its attire meshes + its moveset's clip list). The resident fighter
  is one unit; the second fighter is one unit streamed in at match
  entry (§5). Nothing else about a fighter ever loads.

### F8 — Per-frame CPU multipliers (substeps, Rapier 1/120 s, SIM_PACE 1.8)

- Not a loading/storage failure. Not designed here. Recorded only so
  the fixes lane doesn't mistake it for one: fixing FPS makes these
  feel less dead, but the grapple-delivery bug, the missing
  `touchcancel`, and `SIM_PACE = 1.8` are fight-system bugs owned by
  the playability lane (performance record §2, cross-references).
  Streaming does not touch them, and this design must not break the
  anim-live path (27 mod moves, CDG2) or replace any base 2K26
  animation with a stand-in — owner rule, 2K26 first.

---

## 2. The shape of the answer — resident layer + stream-ins

Bannon today has two bad shapes at once: it loads *everything*
(1,023.6 MB roster, 71.1 MB clip corpus) and it loads it *at the
worst moment* (at the bell, after rebuilding what it already had).
The 2K26-evidenced shape is the opposite: small separately-addressable
units, loaded when the screen that needs them appears.

With the owner's live-menu addition, that shape has three layers, not
two:

```
┌─────────────────────────────────────────────────────────────┐
│  SERVER (VM /var/www/bannon) — the disk. Everything lives   │
│  here: the whole 4.48 GB deploy, all 105 fighters, all      │
│  arenas, all clips. Nothing is ever deleted to make the     │
│  phone fast — the phone just doesn't fetch most of it.      │
│  Repo = source of truth; VM = deployed copy.                │
└─────────────────────────────────────────────────────────────┘
        │  only what the current screen needs, by versioned URL
        ▼
┌─────────────────────────────────────────────────────────────┐
│  PHONE CACHE (service worker) — the install. Precached      │
│  shell + vendor; cache-first GLBs/clips by versioned URL;   │
│  evicted only by version change, never by a match ending.   │
└─────────────────────────────────────────────────────────────┘
        │  bound into the live scene, once
        ▼
┌─────────────────────────────────────────────────────────────┐
│  RESIDENT LAYER (live menu) — loaded once per session,      │
│  never rebuilt per match: boot shell, menu arena (ring kit  │
│  + shell + crowd), ONE practice fighter, menu UI, idle/     │
│  stance + basic clips. The owner can play and practice      │
│  from the menu itself, in the arena, with the fighter.      │
└─────────────────────────────────────────────────────────────┘
        │  match entry: handoff, not rebuild
        ▼
┌─────────────────────────────────────────────────────────────┐
│  PER-MATCH STREAM-INS — only what this match adds: the      │
│  SECOND fighter (+ ref if modelled), the two fighters'      │
│  moveset clips, match dressing (preset images, tron,        │
│  match-type props). Loaded during select/entrance, never    │
│  at the bell. Unloaded (evicted from memory, NOT from the   │
│  SW cache) when the match ends — the resident layer stays.  │
└─────────────────────────────────────────────────────────────┘
```

The key change from the pre-menu brief: **match start is no longer a
load event.** The arena, the ring, the crowd, and one fighter are
already there, already compiled, already at the phone tier. Entering
a match streams in *one fighter and the match's clips* — the smallest
possible delta. Exiting a match returns to the resident layer with
nothing to reload.

---

## 3. The streaming design

### 3a. What lives where

**Server — VM `/var/www/bannon` (the disk).**

- Everything deployed stays deployed: the full 4.48 GB tree (GLB
  2,330.9 MB / 327 files; FBX 1,670.8 MB / 202 files; JSON 379.5 MB /
  1,606 files; `.jgz` 28.2 MB / 1,446 files; PNG 20.0 MB; audio
  35.7 MB — lane-A manifest counts). The server is never trimmed to
  make the phone fast; the phone's *fetch list* is trimmed.
- The repo is the source of truth; the VM is the deployed copy.
  Engine fixes land as patch files / fix bricks that the merge job
  (PR #424, runner `oracle-bannon` on the VM) applies before
  rebuilding the engine; binaries go by browser upload or the merge
  job running tools on the VM, **never through the connector**.
  nginx gzip/cache is a VM config change, not a merge (§7).
- Live build today: `http://132.145.194.139/bannon/BANNON_v150.html`
  (5,614,597 B, stale 2026-11-22). Verification bar: fresh
  `phone_play` census on the VM + owner's phone `?boottime` /
  `?perf` reports + live look-checks (performance record §3).

**Phone cache — service worker (the install).**

| Class | Cache rule | Contents |
|---|---|---|
| **Precached** (SW install, cache-first, versioned) | Downloaded once per version; repeat visits skip re-download *and* re-parse of the shell | Boot shell HTML + vendor scripts (three.min.js 603,445 B, GLTFLoader, SkeletonUtils, kaykit, meshopt, fflate, FBX/BVH, post-processing) + real Web App Manifest + icons (already exist, return 200) |
| **Cached on first use** (runtime cache, cache-first, versioned URL) | First fetch goes to network, then serves from cache until the version changes; eviction only by version change or explicit cache-name bump | Every fighter GLB (on pick), every arena part GLB (on first arena load), every clip JSON (on first use), preset images, audio (on first play) |
| **Never cached** (network-only, or memory-only) | Fetched fresh or held only in memory; never written to the SW cache | Match state / save snapshots (localStorage today — keep as-is, do not grow), per-match transient data, the deploy-inventory `manifest.json` (3,861 files / 4.48 GB — it must stop being linked as the Web App Manifest; it stays on the server as a deploy inventory only), any 404ing dead references (2 arena FBXs, `buc/titantron.jpg`, `BANNON_mocap_full_data.json`, `dbz.m4a` — fix or remove the references, do not cache the 404s) |

**Phone memory — the resident layer (§5) + one match's stream-ins.**
Memory is the scarce resource, not the cache: a cached GLB that is
not bound costs disk, not frames. Eviction from *memory* on match
exit is mandatory (second fighter, match clips, match dressing);
eviction from the *SW cache* on match exit is forbidden — the next
match with the same fighter must bind from cache in milliseconds
(the parse cache behaviour that already works, extended across
visits).

### 3b. What loads when

**Phase 0 — Boot: shell only. Target: first paint fast, menu interactive well inside the <30 s first-input target.**

Loads, in order: real Web App Manifest → boot shell HTML (gzipped;
target ≤ ~2.1 MB on the wire, the measured gzip size of today's
5.6 MB file — the shell gets *smaller* as P2-14 defers non-boot
blocks, never bigger) → vendor scripts (async/defer where the engine
allows; the 23 parser-blocking tags are part of L3) → renderer at
phone tier (LOW, pixel ratio 1.0, bloom off, shadows off — P0-4, tier
decided *before* anything binds) → boot screen paints.
Does NOT load in Phase 0: any fighter GLB, any arena part GLB, any
clip, any eager JSON (roster_movesets 2.08 MB, `mdickie_*` /
`move_*` ~0.7 MB — deferred to first open of the editor/browser
that needs them, P1-11), the roster preload (killed, P0-2).
Target sizes: shell + vendor ≤ ~3 MB on the wire first visit
(2.09 MB gzipped HTML + ~0.9 MB vendor, both gzip/Brotli-served
after P0-5); **0 bytes from the SW cache on repeat visits** for the
shell (precache hit) — repeat-visit boot is parse-only, and parse is
what P2-14 then shrinks.

**Phase 1 — Menu: the resident set binds once. This is the live menu.**

Loads: menu arena spec (one `.arenaprofile`-style spec — small CSV/
JSON, no geometry in it [E]) → its part files (ring kit + Raw shell
+ floor, simplified per P1-7/P1-8) → crowd at touch-low with far-fan
impostors (P1-6) → **ONE practice fighter** (the selected / default
fighter — today the menu pair is BANNON + VIPER, 5.1 MB; the resident
set keeps *one* of them as the practice fighter and the other only if
the menu lane's design needs a visible second body — see §8, meeting
point M-1) → idle/stance clip (frame 0 of the chop today; the real
idle/walk/run clips as the decode lane lands them) + the practice
fighter's basic strike clips, lazily per move.
During menu idle (not at any bell): `renderer.compile()` for the
resident scene, program warm for the resident materials, and —
only if the player has picked the next match's fighters — the second
fighter's GLB prefetched into the SW cache (not bound, not parsed:
fetch only, so the match-entry bind is a cache hit). This is the
*only* preload that survives P0-2, and it is one fighter, not 105.
The owner can **play and practice from the menu itself** in this
phase: movement, strikes, and (per the playability lane) grapple
delivery work against the practice fighter / a dummy in the resident
arena. Practice clips load the same lazy way match clips do (§3c) —
a practice move that has never been thrown fetches its clip once,
then it is cached for the match too.

**Phase 2 — Match entry: handoff, not rebuild. Target: bell-to-first-input measured in seconds, with zero heavy work at the bell.**

The player picks the match (fighters, arena/show, match type) and
taps FIGHT. What happens, in order:
1. **Nothing is rebuilt.** The resident fighter stays bound, in
   place, at the phone tier. The resident arena stays. The camera
   transitions (broadcast hard-cam, already the match camera) instead
   of the scene re-initialising. `startFight()` must stop rebuilding
   both fighters from scratch — that rebuild *is* L4.
2. **Stream in the delta only:** the second fighter's GLB (from SW
   cache if prefetched in Phase 1, else network → cache → bind;
   single-flight, P0-1 — never requested twice) + the ref body if a
   ref model exists (today: no ref model URL was found in the live
   engine — lane-B geometry §1c — so the ref streams in only when
   the model exists; do not invent one) + the two fighters' moveset
   clips (warm set only, §3c) + match dressing (show preset images
   for the picked show, tron content, match-type props: announce
   table, weapons, cage — each a separate part file, placed from the
   match spec, per the 2K26 parts model [E]).
3. **Compile/warm during the entrance, not the bell.** The entrance
   *is* the loading screen: `renderer.compile()` for the second
   fighter + dressing runs while the entrance plays; clip warm runs
   concurrently, capped (concurrency 4, as `BANNON_WARM` already
   does — but only for the warm set). The bell rings only after the
   warm set is bound and compiled, or the bell waits on a short
   explicit gate with a visible loading state — never a silent
   multi-second freeze at the bell.
4. **First input** is the moment the bell rings and the player can
   move — target <30 s from cold start (performance record §3), and
   a few seconds from the menu on a warm visit (resident set already
   bound; only the delta streams in).

**Phase 3 — Mid-match: lazy per move, nothing else.**

- A move's clip fetches **when the move is first thrown** (cache-first:
  SW cache hit → bind in milliseconds; miss → fetch one clip JSON,
  61 KB–145 KB in the manifest sample, median ~103 KB — then cache
  it). No clip is fetched because it *might* be thrown. The 240
  fetches / 30 s of play (L4) goes to the warm set + lazy misses
  only — target <40 fetches in the first 30 s of play (P1-11).
- Arena pieces load on demand only: a weapon picked up, a table
  set up, a cage for a cage match — each is one part file, fetched
  when the match type or the player's action needs it, never at
  match start "just in case".
- Nothing else loads mid-match: no roster GLB, no unpicked arena,
  no editor JSON, no menu-system code. If a fetch is needed
  mid-match, it is one clip or one part — never a batch.
- Match exit: evict the stream-ins from *memory* (second fighter,
  match clips' bound poses, dressing). The resident layer stays
  bound. The SW cache keeps everything — the next match with the
  same fighters binds from cache.

**Phase 4 — Repeat visit: the install pays off.**

- Shell + vendor from SW precache (0 bytes network, no re-parse
  beyond the shell itself). Resident arena + practice fighter GLBs
  from runtime cache (cache-first, versioned). Only genuinely new
  or changed units fetch. Target: repeat-visit time to interactive
  menu is dominated by shell parse (P2-14's job to shrink), not by
  download.

### 3c. The clip rule (the 71.1 MB corpus, tamed)

2K26's evidenced unit is the bank, and after decode, one JSON per
clip [E]. Bannon's landed set is 97 clips / 71.1 MB for 26 motions;
the full bank is 4,829 records, 5,890 rows unextracted. The rule:

- **Warm set = the clips referenced by the two fighters' movesets,
  for this match only.** Defined by `clips-manifest.json` (35,662 B)
  + the moveset linkage — not by the corpus. Warmed during the
  entrance (Phase 2), concurrency 4.
- **Lazy set = every other clip.** Fetched per move on first use,
  cache-first, one JSON at a time. A clip that is never thrown is
  never fetched — including in practice mode (§5).
- **Never warmed:** the whole corpus, any bank in full, any clip for
  a fighter not in this match, any entrance/victory clip for a
  fighter not in this match. (Entrance clips for the *two* fighters
  in the match are in the warm set — they play during Phase 2, when
  warming happens anyway.)
- **Anim-live path preserved:** the 27 mod moves + CDG2 go through
  the same rule — their clips are units in the same manifest, warmed
  if the moveset references them, lazy otherwise. Nothing in this
  design replaces a base 2K26 animation with a stand-in, and nothing
  re-routes the anim-live seam (`toBannonClip()` / `ANIM_LIB`).
  Owner rule: 2K26 animation is the base layer; Bannon physics /
  mechanics layer on top.

### 3d. What is NEVER loaded

- The whole roster (105 GLBs / 1,023.6 MB) — P0-2. Only the
  resident practice fighter + the picked second fighter, per
  session/match.
- Unpicked arenas. Only the resident arena's spec + parts, plus
  match dressing for the picked show/match type.
- Unused clips. Only the warm set + lazy per-move fetches (§3c).
- Unused characters, including every attire variant of a fighter
  that isn't picked (attires are separate meshes on one rig [E] —
  load the picked attire only).
- The eager JSONs (`roster_movesets.json` 2.08 MB, `mdickie_*` /
  `move_*` ~0.7 MB, `move-clip-linkage.json` 3.5 MB,
  `clips/core.json` 1.28 MB) until the screen that needs them opens.
  (Fetch timing of `move-clip-linkage.json` / `clips/core.json` /
  `moveset_sources.json` was not confirmed in lane A — verify before
  assuming they are eager; if they are already lazy, leave them.)
- The dead references: 2 arena FBXs (not on the server, 404),
  `buc/titantron.jpg`, `BANNON_mocap_full_data.json`, `dbz.m4a`.
  Remove or fix the references; never fetch a known 404.
- The deploy-inventory `manifest.json` as a Web App Manifest. It
  stays a server-side inventory; the phone never fetches it as a
  manifest.
- **What is NOT on this list (changed by the live-menu addition):**
  the menu's resident arena and practice fighter. An earlier draft
  of this design listed "the menu arena" under never-loaded; that
  was wrong once the menu became resident. The resident set is the
  exception that makes match entry cheap — see §5.

### 3e. What is never RENDERED

(Census tris ≠ drawn tris. The frame follows the drawn number —
176k drawn at POTATO vs 617k census — plus per-fragment work.
Targets below are drawn-budget reasoning, verified by the census +
`?perf`, not by the census alone.)

- **Off-screen meshes.** Remove `frustumCulled=false` from the GLB
  loader traverses (P1-10). Every streamed-in mesh is frustum-
  culled by default; sector-split crowd banks already cull per bank
  (keep that). Meshes behind the broadcast camera — the far side of
  the bowl, the stage back, the truss top — are never drawn.
- **Far crowd bands as impostors, never as full fans.** Far fans
  (r > 16 m) are 2-tri billboards (P1-6): resident crowd goes
  203,355 → ~56,550 tris at touch-low. Near fans stay articulated
  (arms, signs, phones) + the 32 KayKit front-row. Impostors must
  not read as flat cards on the wide shot — look-check, not census.
  Fallback if still slow (lane-C §5): drop the two far bands on
  phones — but only as a fallback, because it visibly empties the
  bowl (see §6 flag F-3).
- **Unpicked fighters.** Only the resident fighter + the match's
  second fighter (+ ref if modelled) are ever in the scene. A
  fighter that is cached is not rendered.
- **Unbuilt / hidden arena parts.** The loader already strips
  GI/low meshes at load (ring kit 119,360 rendered, not 323k file
  total) — keep that strip, and keep the collapsed-fixture hiding
  (23 visible skinned arena pieces, not 50). A part file that is
  cached but not placed in this arena's spec is never bound.
- **Shadow casters: fighters + ring only (P1-10).** The 2048²
  PCFSoft pass over ~449 casters becomes 1024² plain PCF or off on
  phones. The arena shell, crowd, and dressing never cast.
- **Post-processing on phones: grade pass only.** Bloom off,
  shadows off (P2-15, P0-4). The broadcast-grade pass is the one
  fullscreen shader kept — it *is* the WWE look, and it is cheap.
- **Drawn-tris budget (resident + match, drawn — not census):**
  fighters + ref ≤ 54k (P1-9) + ring ≤ 40k (P1-7) + arena ≤ 30k
  (P1-8) + crowd ~30k with impostors (P1-6) ≈ **154k census**,
  with drawn tris lower still (the POTATO measurement was 176k
  drawn *before* any of these cuts, at 1.4 FPS — the FPS fix is
  P0-3 + pixels first, tris last; do not promise FPS from tris
  alone).

---

## 4. Cache / versioning rules

So repeat visits skip re-download *and* re-parse. (The "re-parse"
half needs P2-14 as well — a precached 5.6 MB shell still parses
every load; the SW only removes the download. Say so honestly.)

1. **Real Web App Manifest** (replaces the deploy-inventory link):
   `name`, `short_name`, `start_url`, `display`, `icons` — the icon
   files already exist and return 200 (`icon-192.png`, `icon-512.png`,
   `apple-touch-icon.png`). Without this there is no Android install
   prompt and no PWA at all. (P2-12.)
2. **SW precache list (versioned by engine version):** shell HTML +
   vendor scripts + manifest + icons. Cache name includes the engine
   version/sha (today's engine sha256 `cb20104b…` / the live
   `engine_sha256` in the deploy inventory is the model — a version
   string the SW can compare). On a new engine version: install the
   new precache, then delete the old cache name. Never serve a stale
   shell after a deploy.
3. **Versioned asset URLs:** every GLB / clip JSON / preset image
   served under a versioned URL (content hash or version segment),
   with `Cache-Control: immutable` (or long `max-age`) from nginx.
   The SW serves these cache-first. A changed asset gets a new URL —
   the old cached copy is never revalidated, just orphaned and
   evicted on version bump.
4. **ETag revalidation for the engine only:** the shell is
   precached, so revalidation is the fallback path (SW update check),
   not the hot path. `ETag` / `Last-Modified` already exist on the
   host; keep them, add `Cache-Control` (P0-5).
5. **Runtime cache (cache-first, versioned cache name):** fighter
   GLBs, arena part GLBs, clip JSONs, preset images, audio. First
   use → network → cache. Later use → cache, no network. Cache name
   bumped only when the asset set versions — never per match.
6. **Never cache:** match state, save snapshots beyond today's
   localStorage behaviour, the deploy inventory, 404s (§3a).
7. **Size honesty:** the runtime cache will grow — one fighter GLB
   is up to ~33 MB, the roster is 1,023.6 MB total. The SW must have
   an eviction policy for *cached* units (least-recently-used, with
   the resident fighter + resident arena pinned — never evict the
   resident set). The exact quota is a fixes-lane / VM decision, not
   set here; what this design requires is only that eviction never
   touches the resident set and never happens mid-match. [D]
8. **Offline:** the shell loads offline (precache). A match does not
   start offline unless its fighters + arena + warm set are already
   cached — the menu must say so plainly instead of hanging. [D]

---

## 5. The resident layer — the live menu (reconciled with the menu lane)

**Menu lane status: `~/workspace/bannon-main-menu-2k.md` does NOT exist
yet (checked 2026-11-23).** This section is therefore this lane's
specification of what the menu lane must meet, and §8 lists the exact
meeting points. Do not design the menu itself here — layout, tiles,
screens, and the 2K23 menu structure are the menu lane's job, built
from that game's actual code/files + 2K26 code + Bannon's menus.

**Verified context for the menu lane (not designed here):** John Cena
is the WWE 2K23 cover athlete on every edition (2K announcement
2023-01-23; GameSpot / WWE.com). **But the 2K23 files are NOT in hand:**
per the 2K23 teardown status (2026-11-23 08:10 EST), we do NOT have
2K23 torn down in the repos — only scattered mentions in records + one
2K23 attire (Hawk). 2K22–25 Showcase files NOT in hand; UI screen-file
extraction 1/83 parsed. What IS torn down: 2K26 (52,119 files mapped,
≤1.8% extracted, ~0.2% decoded) + 2K19 (973 clips). No public
ready-made fully-decrypted 2K23 dump exists — the community route is
SmackTalks.org (PAC injection, ARC Tool, pofo files, individual mods),
not a full teardown. Deep 2K23 files come from the owner's own install
+ the same CAK tooling as 2K26 (Aurora, Windows machine). So the menu
lane's "from that game's actual code/files" is thin until the owner's
2K23 install is torn down the same way — see §8 M-6, corrected.

### 5a. Resident set — what the live menu holds in memory

| Resident unit | Contents | Size / budget (measured where known) | Notes |
|---|---|---|---|
| Boot shell + vendor | Engine HTML + 23 vendor scripts, at phone tier | ~3 MB wire first visit; 0 bytes repeat (precache) | P2-14 shrinks parse later; shell is resident from Phase 0 |
| Menu arena (spec + parts) | Ring kit (simplified, P1-7, ≤40k) + Raw shell + floor (simplified, P1-8, ≤30k, 0 skinned) + crowd touch-low with far impostors (P1-6, ~56,550) + stage/trons (tron faces as separate meshes so show images swap — the 2K26 LED pattern [E]) | Census ≈ 127k for arena + ring + crowd; drawn lower | This is the *same* arena the match plays in. No second arena loads for the match — only dressing changes |
| Practice fighter | ONE fighter GLB (picked attire only) + its rig | ≤18k tris (P1-9); GLB size varies (KOBRA 926,340 B; Locomotive 3,567,656 B; largest roster GLBs ~33 MB — the resident fighter should be a decimated ≤18k body, not a 33 MB raw file) | Loads once (P0-1 single-flight). Never re-requested, never rebuilt at match entry. Which fighter is the default practice fighter is the menu lane's call — see §8 M-1 |
| Practice clips | Idle/stance + walk/run + basic strikes for the practice fighter, lazy per move | One clip JSON 61–145 KB (manifest sample); warm set is idle/stance only | Practice is the warm-up for the match's lazy loading: a clip thrown in practice is cached for the match |
| Menu UI + systems | Menu management, select, HUD, input (bound early — input is already bound in `init()`, before the menu fighters) | Menu management block is 340,265 B inline today (P2-14 defers non-boot systems — menu UI itself is boot) | Match-only systems (AI 133 KB, God Within 174 KB, creation suite, director, anim browser) are code in the shell; they must not *execute* / fetch in the menu phase |

**Resident total (memory, census):** arena + ring + crowd ≈ 127k +
practice fighter ≤ 18k ≈ **145k tris** before the second fighter —
inside the ~154k census budget with the second fighter still to come
only if the census counted both at once, which it should not: the
census that matters for the menu is the resident set alone, and the
census that matters for the match is resident + stream-ins. The
~154k budget (fighters+ref 54k + ring 40k + arena 30k + crowd 30k)
is the *match* budget. The menu budget is the same minus the second
fighter and ref: ≈ 100k–127k. Both are verified by the fresh
`phone_play` census (§9).

### 5b. Match-entry handoff (resident → match)

1. Player picks match (fighters, show, match type) on the live menu.
   The resident fighter is already in the ring, already compiled.
2. If the picked player-fighter differs from the practice fighter,
   that fighter streams in as the "second fighter" and the practice
   fighter is evicted from memory (not from cache) — the handoff is
   still one fighter in, never two rebuilt. If the picked fighter
   *is* the practice fighter, zero fighter fetches happen at entry.
3. Opponent streams in (single-flight, cache-first). Dressing
   streams in (preset images, tron, match props — one file per part).
   Warm set compiles during the entrance.
4. Bell. No rebuild, no re-request, no compile at the bell.
5. Match exit: stream-ins evicted from memory; resident layer
   (arena + practice fighter) is already there — the menu is live
   again with nothing to reload. If the player picks "rematch", the
   stream-ins are still in the SW cache and rebind in milliseconds.

### 5c. Practice-mode clip loading

- Practice uses the **same lazy rule** as matches (§3c): a move's
  clip fetches on first throw, cache-first, one JSON at a time.
- The only clips pre-bound in the menu are idle/stance (frame 0 of
  the chop today; real idle/walk/run as decoded) — everything else
  is lazy, including grapples and finishers. A finisher practised in
  the menu is cached for the match; a finisher never practised is
  fetched on first throw in the match, once.
- Practice must not warm the corpus: no "practice mode preloads all
  moves" — that would be L2 in a different costume. The practice
  fighter's full moveset is a *list* (small JSON), not a *load*.
- The playability lane owns whether grapple delivery works in
  practice; this design only guarantees the clip for the delivery
  move is fetchable lazily and cached once fetched.

### 5d. What the resident layer changes vs the pre-menu design

- **L4 is solved structurally, not just moved.** Before the menu
  addition, the design moved compile/warm "to the loading screen /
  entrance". Now there is no loading screen between menu and match
  to move work to — the work is *already done*, because the menu
  *is* the loaded game. The entrance only warms the delta.
- **"Never loaded" (§3d) now excludes the resident set.** The
  resident arena + practice fighter are always loaded. Everything
  else on the never-loaded list stands.
- **P0-2 is unchanged and sharper:** resident means the menu pair
  (one practice fighter, §5a), not all 105 characters. Any menu-lane
  proposal to preload "a few likely fighters" beyond the practice
  fighter + the picked next-match opponent must be rejected here —
  it reintroduces L2 by degrees. One prefetched opponent (fetch
  only, not bound) is the maximum, and only after the player has
  picked the match.
- **P0-1 is unchanged and stricter:** the resident fighter loads
  once, not twice. A duplicate request for the resident fighter
  would break the whole session's first impression — the dedupe
  must be proven on the resident load first (`BANNON_LOAD_GATE.stats()`,
  first bind <10 s on the VM harness, then `?boottime` on the phone).

---

## 6. P-fix mapping — every design decision to its P-number

| Design decision | P-fix | Status |
|---|---|---|
| Single-flight GLB loader; finished parse never discarded; resident fighter loads once | P0-1 | Implements as specified. Stricter under resident layer (§5d). |
| Kill roster preload; resident = menu pair only; on-pick loading; one prefetched opponent max (fetch only) | P0-2 | Implements as specified. No change. |
| Lambert swap extended to map-carrying non-fighter materials (keep `map`, drop normal/rough/metal/AO/env); fighters stay PBR; streamed-in units arrive at phone tier so no +15 programs mid-match | P0-3 | Implements as specified. **Flag F-2:** lane-C §5 says "do not extend it to mapped materials" — this design follows the main record's P0-3, not lane C's conservative note, because the main record's measurement (POTATO 1.4 FPS at 176k tris, 815 Standard materials) proves the swap as written cannot reach the materials that matter. The fixes lane must implement P0-3 and measure; if the look-check fails on a specific mapped material, that material is exempted individually with a named reason — not by reverting the whole swap. |
| Phones start at LOW (pixel ratio ≤1.25, bloom off, cheapMaterials on); climb only after FPS holds >48 for 6 windows; composer ratio verified settled at 1.0 | P0-4 | Implements as specified. Tier decided at boot, before resident bind, never re-decided mid-match. |
| gzip/Brotli for `.js`/`.json` + Cache-Control for versioned assets + ETag revalidation for the engine | P0-5 | Implements as specified. **VM lane, not the merge job.** This design adds the versioned-URL / `immutable` rule (§4) on top of P0-5 — that is an addition, not a change: P0-5 says "long Cache-Control for versioned assets"; §4 defines what "versioned" means. |
| Far-fan impostors + crowd bob throttle (only `needsUpdate` when bob changed, or 30 Hz) | P1-6 | Implements as specified. Crowd is resident (§5a), so impostors are built once at menu bind, never per match. |
| Barricade + ropes simplify (ring → ~40k) | P1-7 | Implements as specified. Ring is resident. |
| Arena shell + floor simplify (~30k, 0 skinned) | P1-8 | Implements as specified. Arena is resident. |
| Fighters decimate (Locomotive 61,277 → 18,000; fighters+ref ≤54k) | P1-9 | Implements as specified. **Honesty note (§1 F7):** 18k is a Bannon phone target, not a 2K26 fact — 2K26 ships 30k–104k attires. The fixes lane must not claim otherwise. |
| Shadow + caster cleanup (casters fighters + ring only; 2048² PCFSoft → 1024² PCF or off; remove `frustumCulled=false`) | P1-10 | Implements as specified. The culling half is load-bearing for §3e (never rendered). |
| Move compile + clip warm off the bell; warm only the two fighters' clips; defer eager JSONs | P1-11 | Implements as specified, **extended** by the resident layer: compile/warm move to menu-idle + entrance, and the warm set is defined as the two fighters' moveset clips (§3c). The extension is structural (there is no loading screen anymore — the menu is the loaded game), not a change of intent. Target <40 fetches in first 30 s of play stands. |
| Real PWA: SW + real manifest | P2-12 | Implements as specified. §4 is the full version of it (precache list, versioned cache names, runtime cache-first, resident-set pinning, offline rule). |
| Texture + GLB compression (WebP ≤1024, meshopt for real) | P2-13 | Implements as specified. No change. KTX2 is NOT wired — do not promise it (needs KTX2Loader + Basis transcoder vendored). |
| Split / defer non-boot JS | P2-14 | **Flag F-1 — phased, not as specified in one go.** The main record schedules P2-14 "after P0–P1 land". This design needs *part* of it earlier: the boot shell target (§3b Phase 0, ≤ ~3 MB wire, menu interactive well inside <30 s) cannot be met while 4.97 MB of inline JS parses before the menu paints (DOMContentLoaded 26,435 ms). Minimum viable split for this design: defer the named non-boot blocks (menu management 340 KB is boot; AI 133 KB, God Within 174 KB, creation suite, director, anim browser are not) so the shell parses before the resident set binds. The full restructure stays after P0–P1, as the record says — but the fixes lane must not treat P2-14 as entirely deferrable, or Phase 0 has no size target it can meet. |
| Camera: broadcast look, cheapest settings (pr 1.0, shadows off, bloom off, grade pass kept, far 100 → 40) | P2-15 | Implements as specified. **Flag F-3 — one disagreement, resolved in favour of P1-6:** lane-C §5 recommends dropping the two far crowd bands on phones "if still slow". This design keeps the far bands as impostors (P1-6) and treats dropping them as a *fallback* only, because dropping them visibly empties the bowl and the owner has rejected empty-looking arenas before (never grey/untextured, show the whole stadium). If the phone still sits under ~15 FPS at settled POTATO after P0-3 + P1-6 + P1-10, the fallback is: drop far bands, then re-measure — with a look-check, not silently. |

**No P-fix is replaced by this design.** Two are extended (P1-11,
P2-12), one is phased earlier in part (P2-14, flag F-1), two have
flagged disagreements resolved with reasons (P0-3 vs lane C, flag
F-2; P2-15 far bands, flag F-3). Everything else implements as
specified.

**Fixes-lane note:** `~/workspace/bannon-fixes-2k26/` does not exist
yet. When it does, its patch bricks should be authored against this
design's phase split: (a) loader bricks (P0-1, P0-2, P1-11 warm set,
§3c clip rule, §5b handoff — engine file, merge-job route);
(b) resident-set bricks (arena/ring/crowd bind-once, P1-6/P1-7/P1-8);
(c) SW + manifest (P2-12, connector-pushable text files + engine
registration patch); (d) binary GLBs (P1-7/P1-8/P1-9/P2-13 — browser
upload or merge job runs the tool on the VM, never the connector);
(e) nginx config (P0-5 — VM lane, not the merge job).

---

## 7. What this design does NOT solve — open questions

### 7a. CAK-locked details (list as open questions, not assumptions)

These are blocked on extraction/decryption, not on design. No design
decision above depends on any of them — if any answer changes the
design, the change is recorded then, not assumed now.

- **C-1. The 7 unmapped CAKs** (bf51/56/57/60/61/80/100, 95.94 GB,
  87.6% of CAK bytes). Contents unknown. Community identification
  only: bf51/bf80 hi-res textures, bf61/bf100 smaller textures,
  bf56/57/60 fully unknown. Until Aurora CAK Foundry runs on Windows
  against the owner's 2K26 install, nothing about them is known.
- **C-2. The 8-of-10 mod packs' `.cak` internals.** 8 packs
  outer-extracted and catalogued; the `.cak` files inside are `FDIR`
  containers whose directory is not readable on Linux. Contents are
  what the pack README/profile proves, not a listing.
- **C-3. SDB encryption — 0 decoded.** The 12 main `.sdb` string
  databases are encrypted (whole-file outer layer). Blocks all names
  and Island dialogue. No name, string, or dialogue claim in this
  design depends on SDB contents.
- **C-4. 5,890 bank-not-extracted clip rows.** 2K26 main banks:
  4,829 records, 169 decoded, 97 landed; 5,890 rows in
  `animit-coverage.json` are blocked on the owner's 2K26 install +
  Aurora on Windows. The warm set (§3c) can only reference landed
  clips until those rows extract — the design's clip rule handles
  that (lazy per move, cache-first), but the *coverage* of the warm
  set is capped by it.
- **C-5. Crowd geometry.** No crowd people geometry exists in any
  extracted file. 2K26 CAK crowd geometry, if it exists, is in the
  unmapped CAKs (C-1). Bannon's crowd stays procedural + impostors
  until/unless that extraction lands.
- **C-6. `MusicList.jsfb` missing; 90 `.pck` audio banks catalogued,
  not decoded (27.16 GB).** Audio streaming (what loads when, per
  match vs per menu) is not designed here — the jukebox track list
  doesn't exist yet. Audio files (15 files, 35.7 MB on the server)
  are "cached on first use" (§3a) as a placeholder rule, not a
  designed audio system.
- **C-7. 2K19 arena DDS → material-slot mapping.** The Raw shell's
  57–216 `yPBR` material slots have no textures in the GLB; colour
  lives in DDS/TextureLibrary indexed in `arena-index.json`. Until
  that mapping is proven, the simplified shell (P1-8) must not be
  shown grey — owner bar: never grey/untextured.
- **C-8. 2K19 PAC unpacker missing.** `tools/wwe/pac_unpack.py` is
  missing from every mhvnsnt repo. Blocks any further 2K19 PAC work.

### 7b. Lane A questions — 2K26 runtime behaviour NOT evidenced in the records

Each of these is a question for lane A (the load/startup research
lane), not a design assumption. If lane A answers one from the
files, the corresponding §1 row is updated — the design does not
change until then.

- **A-1.** How does 2K26 dedupe in-flight asset requests / guard
  stale loads? (L1.)
- **A-2.** Does 2K26 load all superstar models at menu, per pick,
  or something else? What is the evidenced menu-load unit? (L2.)
- **A-3.** When does 2K26 compile shaders — load, entrance, first
  draw? Is there any evidenced compile/warm step in the files? (L4.)
- **A-4.** When does 2K26 load a match's animations — all at match
  start, per move, per bank? Is the bank the load unit at runtime,
  or only at rest? (L4, §3c.)
- **A-5.** What compression, if any, is evidenced inside the
  extracted 2K26 files (archive payload, geometry, textures)? (L5.)
- **A-6.** Is there any 2K26 evidence about install/patch layout
  (archive split, versioning) that maps onto a cache-versioning
  scheme — or is the `.cak`/`.pck` split only an install artefact?
  (L6, §4.)
- **A-7.** Any 2K26 quality-tier, resolution-scaling, or dynamic-
  resolution behaviour in the files in hand? (F2.)
- **A-8.** Any 2K26 lighting rig, shadow policy, or culling
  behaviour in the files in hand? (F3.)
- **A-9.** Does crowd geometry exist in any extracted file at all?
  (F4, C-5.)
- **A-10.** Is the DDS→slot mapping for `arstadium00029` /
  `arfloor00062` in hand? (F5, C-7.)
- **A-11.** Is there any evidence for how 2K26 instances a skinned
  part — shared skeleton or per-instance? (F6.)
- **A-12.** What is the evidenced per-match load list in 2K26 — is
  there any file (profile, table, manifest) that enumerates what a
  match loads? The `.arenaprofile` (spec, no geometry) and the
  Moveset/PropConfig tables are candidates; whether any of them is
  a *load list* rather than a *definition list* is unproven.

### 7c. Things that need the VM / nginx or the merge job, not a design doc

- **nginx gzip/Brotli + Cache-Control (P0-5):** VM config change.
  Deploy/VM lane. Not a repo merge, not a design decision — the
  design only states the required headers (§4).
- **Merge job (PR #424, runner `oracle-bannon`):** engine-embedded
  fixes (P0-1, P0-2, P0-3, P0-4, P1-10, P1-11, P2-15) must be
  authored as patch files / fix bricks the merge job applies before
  rebuilding the engine. The engine file (5.6–8.6 MB) cannot go
  through the connector. The merge itself is still blocked (25
  conflicting files; engine differs on both sides — merged engine
  must be rebuilt, not picked; billing/spending-limit block on the
  github-hosted Integrity check, run #6353 — see MEMORY.md). None
  of that is solved by this design.
- **Binary GLBs (P1-7/P1-8/P1-9/P2-13):** browser upload (25 MB/file
  limit, proven) or the merge job running the tools on the VM. Never
  the connector (~2 MB/call cap).
- **SW registration + manifest swap:** SW file is connector-pushable,
  but registration needs the engine patch route and a live-host
  check (SW only works over the live origin).
- **Fresh `phone_play` census + owner phone reports:** cannot run
  from a sandbox (no checkout, no Playwright/Chromium against the
  live host, no phone). The verification in §9 needs the VM + the
  owner's phone.
- **Fight/playability bugs:** grapple watchdog placement, missing
  `touchcancel`, `SIM_PACE = 1.8`, movement gated on the bell —
  playability lane's job. Streaming makes the buttons *feel* less
  dead (frames arrive faster); it does not fix delivery.

---

## 8. Meeting points with the menu lane (record does not exist yet)

`~/workspace/bannon-main-menu-2k.md` does not exist yet (checked
2026-11-23). When it lands, the two designs must be reconciled on
exactly these points. Neither lane should decide these unilaterally.

- **M-1. Resident set contents.** This design says: one practice
  fighter + the menu arena (ring + shell + crowd) + idle/stance.
  The menu lane must confirm or correct: is the practice fighter
  one body or the current menu pair (BANNON + VIPER, 5.1 MB)? If
  two bodies are resident, the resident budget (§5a) grows by one
  fighter (~18k tris, ~0.9–4.2 MB GLB) and the "one fighter" rule
  in §5b changes to "the pair, minus the picked opponent if
  different". The menu lane decides the *experience*; this lane
  records the *cost* of the decision. Either way, P0-2 still stands:
  resident is the menu pair at most — never the roster.
- **M-2. Match-entry handoff.** The exact handoff contract: what
  state the menu hands the match (fighter binding, camera, tier,
  compiled programs, warm-set status) and what the match hands back
  on exit. This design's contract is §5b (nothing rebuilt, delta
  only, compile during entrance). The menu lane must implement the
  menu side of it — in particular, the menu must not tear down the
  resident scene on FIGHT, and must not re-run `init()` / `buildArena()`.
- **M-3. Practice-mode clip loading.** This design's rule is §5c
  (lazy per move, idle/stance pre-bound, no corpus warm). The menu
  lane must confirm practice uses the same clip path as matches
  (`ANIM_LIB` / `toBannonClip()`, same manifest) — not a separate
  practice clip loader that could diverge or double-fetch.
- **M-4. The picked-fighter question.** If the player picks a
  fighter in the menu who is not the practice fighter, when does
  that fighter load — on pick (into cache, bind on FIGHT), or on
  FIGHT (bind during entrance)? This design allows on-pick fetch
  into the SW cache (§3b Phase 1) but forbids binding a second
  fighter in the menu before the match is confirmed. The menu lane
  must pick one and state the fetch timing.
- **M-5. Arena/show switching from the menu.** Picking a different
  show/arena in the menu: does the resident arena swap (new spec +
  parts stream in, old parts evicted from memory), or does the menu
  keep one arena and the match plays in the picked one? This design
  assumes the resident arena *is* the match arena (dressing-only
  delta, §5a) — if the menu lane wants arena switching in the menu,
  the swap rule (evict old parts from memory, keep in SW cache) must
  be written down, and the resident budget re-measured per arena.
- **M-6. 2K23 evidence — CORRECTED, thin.** The menu lane builds from
  2K23's actual code/files + 2K26 code + Bannon's menus — but per the
  2K23 teardown status (2026-11-23 08:10 EST), **2K23 is NOT torn down
  in the repos**: only scattered mentions + one 2K23 attire (Hawk);
  2K22–25 Showcase files NOT in hand; UI extraction 1/83 parsed. Deep
  2K23 files come from the owner's own install + the same CAK tooling
  as 2K26 (Aurora, Windows machine). Until that teardown happens, the
  menu lane's 2K23 evidence is the cover/layout knowledge (public)
  plus whatever it can extract from the install — and it must cite
  file paths for anything it claims is "from 2K23's code/files", not
  just the game. If 2K23's files evidence anything about menu loading
  (what the 2K23 menu holds resident, how it enters a match), that
  evidence belongs in §1 as an evidenced row — this lane's
  "NOT EVIDENCED" marks for L2/L4 are about the 2K26 files in hand,
  and 2K23 evidence *from the install* could change them. Until then,
  the resident-layer design (§5) rests on Bannon's own measured code
  (the menu pair already loads at boot; the arena already builds at
  boot) + the 2K26 file organisation — not on any 2K23 runtime fact.
- **M-7. Cover / branding.** John Cena on the 2K23 cover is verified
  (§5, header). Whether Bannon's menu uses Cena imagery, Bannon
  imagery, or something else is the menu lane's + owner's call —
  not this lane's. This design takes no position on it.

---

## 9. Phone proof table — what proves each part, and the target

Verification bar (performance record §3): fresh `phone_play` census
on the VM + owner's phone `?boottime` / `?perf` reports + live
look-checks. Nothing is "done" without these.

| # | Design part | Proof (tool / report) | Target |
|---|---|---|---|
| V-1 | Boot shell only (Phase 0) | `?boottime` → `BANNON_BOOT.report()`: `DOMContentLoaded`, engine-ready time | `DOMContentLoaded` well under today's 26,435 ms (harness); first input <30 s from cold start (owner target, from ~5 min) |
| V-2 | Resident fighter loads once (P0-1) | `?boottime` → `BANNON_LOAD_GATE.stats()`: first bind time, duplicate-request count | First bind <10 s on VM harness, then on phone; **0 duplicate GLB requests** for the resident fighter; finished parse never discarded |
| V-3 | Roster preload killed; resident = menu pair only (P0-2) | Network log, 60 s on the menu: GLB fetches before a pick | **0 roster GLBs fetched before a pick**; menu stays responsive; only resident fighter (+1 prefetched opponent, fetch-only, after pick) |
| V-4 | Phones start at LOW, composer settles at 1.0 (P0-4) | `?perf` HUD + `BANNON_PERF.report()`: tier, `window.__composer.__pr`, FPS in first 30 s | **No FULL-tier frames on touch**; composer ratio settles at 1.0; tier LOW at first frame |
| V-5 | Lambert swap reaches map-carrying materials (P0-3) | `?perf` → `BANNON_PERF.report()` at settled POTATO/LOW: non-fighter Standard material count, FPS before/after | Non-fighter Standard materials → ~0 at LOW/POTATO; FPS at POTATO before/after (today: 1.4 FPS at 176k drawn tris) |
| V-6 | Match entry is a handoff, not a rebuild (L4, §5b) | `?boottime` + network log, menu → FIGHT → bell: GLB re-requests, `renderer.compile()` calls at the bell, fetches in first 30 s of play | **0 GLB re-requests** for the resident fighter; **0 `renderer.compile()` at the bell** (compile during entrance); fetches in first 30 s of play **<40** (from 240) |
| V-7 | Warm set only; clips lazy per move (§3c) | `?perf` → `BANNON_PREWARM.stats()`: programs/textures over 30 s of play; network log: clip fetches | Programs 28 → 43 today; target **<60 total, no +15 mid-match growth**; clip fetches <40 in first 30 s; no clip fetched for a fighter not in the match |
| V-8 | Resident + match census (P1-6/7/8/9) | Fresh `phone_play` census `report.json`: total tris, skinned count, `census.groups` (top 25), `census.heaviest` (top 20, with names), `census.fighters` | **Match census ≈154k** (fighters+ref ≤54k + ring ≤40k + arena ≤30k + crowd ≤30k with impostors); **menu census ≈100–127k** (resident set alone); skinned = wrestlers + ref (+ ring/apron skinned parts as today); settles the 60,939-tri / 2-skinned remainder |
| V-9 | Never rendered (§3e) | `?perf` → `BANNON_PERF.report()` (caster count, shadow pass time) + `renderer.info.render.triangles` / `calls` at the fight camera (drawn, after culling) vs census | Casters = fighters + ring only; shadow pass time down from the 2048² PCFSoft baseline; drawn tris at the fight camera well under the census total; off-screen meshes not drawn |
| V-10 | Compression + cache headers (P0-5) | `curl` with `Accept-Encoding: gzip` on `.js`/`.json`; repeat-visit load | `.js`/`.json` return compressed (three.min.js 603,445 B and roster_movesets.json 2,075,928 B no longer full price); versioned assets carry long `Cache-Control`; engine revalidates by ETag |
| V-11 | Real PWA (P2-12, §4) | Repeat-visit load time before/after; "Add to Home Screen" install prompt on Android; offline shell load | Repeat visit skips re-download of the shell (precache hit); manifest parses as a Web App Manifest (name/start_url/display/icons present); shell loads offline |
| V-12 | Sustained FPS (the whole point) | `?perf` → `BANNON_PERF.report()`: fpsNow / fpsMedian / fpsWorst / tier / hardStalls / worstFrameMs, at settled LOW/POTATO on the owner's phone | **Sustained ≥30 FPS at LOW/POTATO** (from <1–2 FPS, hitting 0); programs <60 |
| V-13 | Look-checks (no census passes these) | Live phone, after every cut: wide shot (impostor flatness, bowl fullness), fight camera (decimated barricade/arena shell, LED apron/mat after rope decimation), attacks reading on decimated bodies, palette surviving (grade + folded ambient) | Owner-visible quality holds: no grey/untextured surfaces, no empty bowl, no flat-card crowd, attacks read correctly |
| V-14 | Anim-live path intact (owner rule) | 27 mod moves choosable; CDG2 Finn→Cass attacker+receiver plays in the anim-live build; no base 2K26 animation replaced by a stand-in | All 27 still work after the streaming changes; CDG2 still plays; stance still frame 0 of the chop until the real idle lands |

---

## 10. Build order — the first thing to build

1. **First: P0-1 + P0-2 + the resident-set rule, as one loader brick.**
   Single-flight GLB loading, no roster preload, resident fighter
   loads once and is never rebuilt at match entry. This is the
   smallest change that removes the most minutes (62.9 s first bind
   → seconds; 1,023.6 MB background parse → 0), and everything else
   in this design hangs off the loader it creates. Prove it with
   V-2 + V-3 before building anything else.
2. **Second: P0-4 + P0-3** (start LOW, Lambert swap that reaches
   mapped materials) — the FPS fix, proven by V-4 + V-5.
3. **Third: P2-12 + P0-5** (real SW + manifest, gzip/cache headers)
   — the repeat-visit fix, proven by V-10 + V-11.
4. **Then:** P1-11 (warm set + lazy clips + entrance compile),
   P1-6/7/8/9 (geometry), P1-10 (culling/shadows), P2-13
   (compression), P2-14 in part (flag F-1).
5. **Throughout:** the menu lane reconciles on §8 (M-1–M-7) as its
   record lands; the fixes lane builds from §6; lane A answers §7b.

## Sources (all workspace records unless noted)

- `~/workspace/bannon-performance-fix.md` — measured failures L1–L6,
  F1–F8, fix list P0–P2, targets, verification bar.
- `~/workspace/bannon-performance-fix/lane-a-load.md` — boot sequence,
  fetch inventory (394 paths, 293 `.glb` strings, 2,236.9 MB), eager
  JSONs (~2.80 MB), clip corpus (97 clips, 71,066,320 B), roster
  queue (105 URLs, 1,023.6 MB).
- `~/workspace/bannon-performance-fix/lane-b-geometry.md` — rendered
  ring 119,360 / 52 skinned; Raw arena 233,531 / 23 skinned; crowd
  203,355 at ~136/fan; fighters (Locomotive 61,277/20, KOBRA
  18,000/1); 60,939-tri remainder; program inventory (~75 hosted).
- `~/workspace/bannon-performance-fix/lane-c-runtime.md` — 16 lights,
  2048² PCFSoft, 449 casters, 5 post passes, tier table, SW/manifest
  audit (sw.js 404, manifest is a deploy inventory), OTA Android-only.
- `~/workspace/bannon-how-2k-builds-it.md` — 2K26 file organisation:
  `.cak`/`.pck`, `.jsfb`/`.sdb`, `.clips` banks, `.arenaprofile`,
  one-part-per-file ring kit, 166-joint rig, 16 influences, no LODs,
  no crowd geometry in hand, PBR colour+normal+GI.
- `~/workspace/bannon-cak-extracted-report.md` — 8 of 10 packs
  extracted; `.cak` internals not listable on Linux (FDIR).
- `~/workspace/bannon-all-animation-packs-clips-100.md` — bank counts
  (26 main banks / 4,829 records; 78 MotionArea banks / 19,630
  entries; 30 port-pack banks / 1,221 entries); 5,890 rows
  bank-not-extracted.
- `~/workspace/bannon-2k26-show-universe-island.md` — 7 unmapped CAKs,
  SDB encrypted, `.showprofile` is Bannon-defined.
- John Cena / WWE 2K23 cover: 2K announcement 2023-01-23, via
  GameSpot and WWE.com (web search, 2026-11-23). **Verified.**
- 2K23 teardown status (2026-11-23 08:10 EST, MEMORY.md): 2K23 NOT
  torn down in the repos — scattered mentions + one Hawk attire only;
  2K22–25 Showcase files NOT in hand; UI extraction 1/83 parsed.
  2K26 (52,119 files mapped, ≤1.8% extracted, ~0.2% decoded) + 2K19
  (973 clips) are what is torn down. Deep 2K23 files come from the
  owner's own install + Aurora/Windows.
- Fixes lane `~/workspace/bannon-fixes-2k26/` — does not exist yet
  (checked 2026-11-23). Menu lane `~/workspace/bannon-main-menu-2k.md`
  — does not exist yet (checked 2026-11-23).
