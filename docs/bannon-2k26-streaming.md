# Bannon — how WWE 2K26 loads, renders, and stores files, and Bannon's streaming design the same way

Date: 2026-11-23. Synthesised from lane A (`lane-a-2k26-how.md`, 218 lines — how 2K26 does it, measured) and lane B (`lane-b-bannon-design.md`, 1,187 lines — Bannon's design). Both records live in `~/workspace/bannon-2k26-streaming/`.

Owner's words (2026-11-23): "like a cloud way or a server way where all the files stay in the game and don't have to be pulled in or rendered all at once. Do it just how WWE 2K does it."
Owner's standing order (2026-11-23, blunt): stop doing it the amateur way — do it just like 2K does it, straight from their code and files. Every claim about how 2K26 loads, renders, and stores files must come from the decrypted/extracted/deciphered files we actually hold. Where the evidence runs out, say so — never fill the gap with an amateur guess.

## 0. The two honesty corrections (read these first — they bound everything below)

**Correction 1 — "we have it all decrypted" is not true.** Measured state (`docs/2K26-COVERAGE.md` v1.06, 2026-11-20): **52,119 files / 60.71 GB mapped = 38.5% of the game (upper bound)**; **7,100 files / 2.90 GB extracted (≤1.8%)**; **~0.36 GB decoded + verified (≤0.2%)**. The 7 unknown CAKs hold **95.94 GB stored, 87.6% of all CAK bytes**, and are not even catalogued. Realistic expanded total is ~320–415 GB. Every claim in §1 comes only from files actually held; everything that needs inside-CAK data is listed in §4 as blocked, with the exact file/table named.

**Correction 2 — 2K26 is an installed disk game, not a cloud streamer.** Its depot is ~138 GB on local disk after install; the game reads from disk. There is no "cloud/server way" inside 2K26 itself. Bannon's "server way" is an **adaptation**, not a copy: the VM (`/var/www/bannon`) is Bannon's disk, and the phone's service-worker cache is Bannon's install. This design maps 2K26's *file organisation* onto that shape — it does not pretend 2K26 streams over HTTP.

**2K23 note (menu lane context):** John Cena on the WWE 2K23 cover is **verified** (2K announcement 2023-01-23, via GameSpot / WWE.com). But 2K23 is **NOT torn down** in the repos — only scattered mentions + one 2K23 attire (Hawk); 2K22–25 Showcase files not in hand; UI screen-file extraction 1/83 parsed. Deep 2K23 files come from the owner's own install + the same CAK tooling as 2K26 (Aurora, Windows machine).

## 1. How 2K26 loads, renders, and stores files — as measured (lane A)

### 1a. Storage: small separately-addressable units across many archives, never one monolith

- **14 CAK packs, 137.81 GB installed** (14 CAKs 109.57 GB + 90 loose `.pck` sound banks 27.36 GB + exe/DLLs 886 MB). Known (7 CAKs): 52,119 files / 60.71 GB expanded. Unknown (7 CAKs: bf51/56/57/60/61/80/100): ≥95.94 GB, no file list at all. A 15th Steam CAK (~12 GB, post-v1.06 patch, SteamDB depot 3717071) exists; number and contents not public.
- **What lives where (from the 41-area catalogue):** characters_models 5,194 files / 7.8 GB; animation 697 files / 3.0 GB (799 `.clips` banks / 3.17 GB); arena_stadium 3,198 files / 187.1 MB (89% `.jsfb` tables — the arena's *definition* is tables, geometry is props); audience_crowd 828 files / 3.6 GB (695 textures — crowd cost is textures, not geometry); audio_commentary 187 files / 24.9 GB; championship_belts 8,508 files; entrance_cae 9,149 files / 100 MB (8,864 small `.jsfb` tables + 106 clips); sdb_database 12 files / 90.4 MB (714,104 strings); movies_titantron 482 files (`.bk2` video in bf90, 5.45 GB, catalogued, never extracted).
- **Compression is Oodle** (Aurora CAK Foundry v1.7.5 notes: "Real stored and Oodle-compressed extraction passed" on all 15 CAKs; the user's own 2K26 install supplies Oodle — no Oodle DLL is included with the tool). Exact variant/level per CAK is not measured. Container magic: `FDIR` + `09 09 00 81`, payload entropy ≈ 7.95 bits/byte; 7z cannot open them.
- **Overlay rule (measured):** higher-numbered CAK wins for the same path ("03 updates 01, 100 updates 61"). 5,976 paths appear in more than one CAK; unique known content is 56.78 GB, not 60.71 GB. Expansion ratios 2.68×–3.68×.
- **One character spans at least three archives:** model (`.mcd`) in bf01, low/mid textures in bf52, hi-res textures in bf51/bf80, smaller textures in bf61/bf100. No single CAK contains a whole character. Only **71 character BaseModel folders** are in the known catalogues vs a 400+ roster — most character models live in the unmapped CAKs.
- **One animation = one `.adef` file + one entry inside one range bank** (banks chunked by motion-id range, e.g. `MotionArea_26000_26500.clips`). 78 distinct banks, 676,505,032 B, 25,454 entries, 7,735,414 samples; `--clipbankcheck` 78/78 ok. `.adefs` 155/157 extracted (98.7%). One landed clip JSON is ~0.5–1 MB (97 landed = 71,130,093 B).
- **One arena = a profile (a ~500 B single-line CSV: part hashes, slot ids, announcer, logo, show, venue size) + its part files.** Profiles carry NO geometry and NO textures. 37 real profiles in hand. Game arena geometry is 0 decoded.
- **Audio is loose, not packed:** 90 `.pck` sound banks (27.36 GB) sit as loose files outside every CAK — audio does not need a CAK opened to be read. When a given bank loads is unmeasured.

### 1b. Loading — what the files prove, and what they do not

Proven from file layout (not from observed runtime opens):
- The install itself is labelled a **streaming install** (`bakedfile00` = one file, `streaming_install.pck`, 590,559,426 B). What streams, in what order, and what is playable first is **not** in any file held — the `.pck` was never extracted.
- The **mode/rules layer is ~1 MB of tables** (Tier 0 bf02, fully extracted): `UniverseData.jsfb` 238,456 B, `MatchCreatorTables.jsfb` 73,280 B, `TeamsTable.jsfb` 14,608 B, `EntranceListData.jsfb` 375,016 B, `VictoryListData.jsfb` 30,736 B, `GMMode/stars.jsfb` 59 KB — all decoded (40 teams, 156 match-creator configs, 29 shows, 479 MyGM stars, 631 entrance sets). Small, cheap, separable from the multi-GB layers.
- Strings are a separate small layer: Sdb 714,104 strings (ENG 112,310 keys, 8,548,195 B), decoded PR #227.
- The storage layout is **on-demand-shaped**: small tables, per-range clip banks, per-character folders, loose audio banks, per-arena profiles. Nothing in the layout requires opening a whole CAK, a whole roster, or a whole clip corpus to get one thing.

**Not proven by any file held — do not claim these:** what loads at boot and in what order (exe/DLLs undecoded); what the main menu holds resident (the real menu file `SmartMenu_Screens.jsfb`, 39,560 B, is catalogued but **unparsed**; 82/83 UI screens unparsed); whether character select loads only picked fighters or preloads the roster; what loads at match start vs earlier; when a clip bank opens (match start, moveset load, or move input); when shaders compile; when audio banks load. The load order, preload list, and residency set are all §4 questions.

### 1c. Rendering / culling / LOD — as measured

- **LODs are in the files; Bannon throws them away.** Every `.mcd` carries a `LODs` chunk (`lodCount=4` per character model); crowd files hold 6 sections (6 LOD levels). `S_*` models are separate low-poly shadow/LOD proxies. The converter exports LOD0 only — the trailing levels are unparsed and never land in any GLB. Every stock GLB in the repo is highest-detail only. **LOD switch distances are not in any file held.**
- **Textures are mipmapped DDS** (measured on 308 `.dds` files): 1024×1024 carries a full 11-level mip chain, 512×512 carries 10. **Bannon converts DDS → WebP, which has no mip chain** — the format that would carry mip streaming is gone before the game loads. Whether the engine streams mips on demand is unproven (runtime behaviour; hi-res textures live in unknown bf51/bf80). One file (`design_color.dds`, 1254×1254, non-power-of-two) ships with no mips — mip chains are per-texture, not universal.
- **Culling exists by name and size only:** `HideCtrlData`, 6.8 MB, catalogued, not extracted (inside locked bf01). Camera: `director2_wwe.iff`, 1.78 MB, missing. No frustum test, LOD distance, hide rule, or draw-call budget is in any decoded file.
- **Per-part visibility is structural:** characters are 10–20 separate meshes per file; arenas place props per-arena via PropsSets (88 decoded). The mechanism exists; the rules live in HideCtrlData.

### 1d. What 2K26 does NOT do that Bannon currently does (measured on both sides)

1. 2K26 never ships content as one monolithic file; Bannon's engine is one 5,614,597 B HTML file the phone must fetch whole.
2. 2K26 ships 4 LODs per character and 6 for crowd; Bannon ships LOD0 only and has no LOD switching.
3. 2K26 textures are mipmapped DDS (11 levels at 1024²); Bannon's WebP has no mip chain.
4. 2K26 clips live in per-range banks inside CAKs; Bannon landed 97 clips as individual JSONs (71.1 MB) and fetches them by hash — similar in shape, but only 1 (chop 4662) is wired to play.
5. 2K26 audio is 27.36 GB of loose `.pck` banks; Bannon has 0 decoded audio and a jukebox with no track list (`MusicList.jsfb` missing).
6. 2K26's mode/rules layer is ~1 MB of tables; Bannon's Tier 0 bricks are decoded but unappended (0 hits in the live build).
7. 2K26's ring is 17 real GLBs from bf01; Bannon's ring kit is live but places no steps (PR #369 open).

**Cannot be claimed as contrasts:** whether 2K26 preloads a whole roster, compiles all shaders at the bell, or fetches a whole clip corpus at match start. No file held proves any of those either way.

## 2. Bannon's failures mapped to 2K26 behaviour (lane B)

Evidence labels: **[E]** = evidenced by a cited file; **[D]** = design decision by lane B, grounded in the measured Bannon failure, not a claim about 2K26; **[?]** = open question (§4). Full per-failure detail is in lane B §1.

| Failure (measured) | 2K26 behaviour | Design answer |
|---|---|---|
| L1 duplicate GLB requests, first bind 62.9 s | NOT EVIDENCED (no loader code in hand). [E] adjacent: a part is one file loaded once and instanced | Single-flight loader; finished parse never discarded; resident fighter loads once (P0-1) |
| L2 roster preload 105 GLBs / 1,023.6 MB serial on the menu | NOT EVIDENCED as runtime behaviour. [E] organisation makes per-pick loading possible (one rig, attires as separate files, no roster-wide bundle file) | Kill the preload; resident = menu pair only; load on pick (P0-2) |
| L3 5.6 MB single-file HTML, DOMContentLoaded 26,435 ms vs engine ready 3,966 ms | NOT EVIDENCED (2K26 has no HTML shell). [E] shape: 2K26 is not one monolith — archives + banks + tables + profiles | Boot shell only; everything else a unit loaded on demand (P2-14 phased) |
| L4 match-start pile-up: rebuild both fighters, `renderer.compile()` at the bell, 240 clip fetches / 30 s, 71.1 MB corpus | NOT EVIDENCED (when 2K26 compiles/warms/loads a match). [E]: clips are banked per range, one JSON per clip after decode; arenas are profiles referencing parts | Live menu removes the pile-up structurally: match entry is a handoff, compile/warm during entrance, clips lazy per move (P1-11) |
| L5 no compression on `.js`/`.json`, ~2.8 MB eager JSON, GLBs raw float32 | PARTLY [E]: 2K26 ships compressed archives (`.cak`/`.pck`) and banked data — but no codec, ratio, or per-asset policy is in hand. Meshopt −80% / WebP numbers are Bannon measurements, not 2K26 facts | gzip/Brotli + Cache-Control on nginx (P0-5, VM lane); meshopt + WebP for real (P2-13); eager JSONs deferred (P1-11) |
| L6 no PWA: no service worker, manifest is a 4.48 GB deploy inventory, no cache headers | NOT APPLICABLE: 2K26 is installed; no SW/manifest/HTTP cache. The SW cache *is* the install in Bannon's adaptation | Real SW + real manifest (P2-12); versioned cache (§3) |
| F1 full PBR on ~815 materials; LOW/POTATO Lambert swap refuses map-carrying materials (POTATO still 1.4 FPS) | PARTLY [E] — cuts the other way: 2K26's materials *are* full PBR (colour + normal + LED emissive; normal map usually the biggest file). No evidence 2K26 swaps to Lambert on weak hardware. The Lambert swap is a **Bannon phone layer [D]**, not "how 2K does it". 2K's lesson: keep the normal map (it is the surface), drop the extra PBR maps first, never drop the colour map — exactly what P0-3 does | Extend the swap to map-carrying non-fighter materials (keep `map`, drop normal/rough/metal/AO/env); fighters stay PBR; streamed-in units arrive at phone tier (P0-3) |
| F2 phones start at FULL tier (pr 2.0, bloom on) | NOT EVIDENCED — no 2K26 quality-tier / dynamic-resolution behaviour in hand | Phones start at LOW (P0-4) [D], justified by the measured 6.7×, not by a 2K26 fact |
| F3 16 lights + 2048² PCFSoft shadow over ~449 casters; `frustumCulled=false` | PARTLY [E] asset-side only: parts are separate files, static parts static. No 2K26 lighting/shadow/culling behaviour in hand — do NOT claim "2K26 shadows fighters only" | Restore culling; casters fighters + ring only; 1024² PCF or off on phones (P1-10) |
| F4 crowd 203,355 tris + full buffer re-upload every frame | NOT EVIDENCED — explicitly absent [E]: no crowd-people geometry exists in any extracted file; 2K26 CAK crowd geometry is in the unmapped CAKs | Far-fan impostors + bob throttle (P1-6) [D], honestly labelled a Bannon build |
| F5 Raw arena 233,531 tris, 291 meshes, 23 visible skinned | PARTLY [E]: 2K26 arenas are profiles + parts, not one big mesh. The 233k shell is a **2K19** arena, geometry-only, 57–216 material slots with no textures | Simplify shell + floor to ~30k, 0 skinned (P1-8); arena is a resident spec |
| F6 ring kit 119,360 tris / 52 skeletons; ropes + barricade 81.5% | EVIDENCED [E] — cleanest 2K26 match: one part = one GLB, instanced (rope ×12, turnbuckle ×12, apron ×4); skinned only where it deforms; barricade/floor/tron static 0 joints. Bannon's failure is per-clone skeletons + undecimated parts, not the organisation | Simplify to ~40k (P1-7); ring is resident; skeleton sharing is a fixes-lane question |
| F7 fighters: Locomotive 61,277 tris / 20 meshes vs KOBRA 18,000 / 1 | EVIDENCED [E] — and it sets the limit: 2K26 stock attires are 30,084–103,798 tris on one 166-joint template rig, attires as separate meshes, up to 16 influences. **2K does not ship an 18k wrestler.** 18k is a Bannon phone target [D] | Decimate to 18k each, fighters + ref ≤ 54k (P1-9); keep attire meshes separate, keep all influences |

## 3. The streaming design for Bannon (lane B)

### 3a. The shape: resident layer + stream-ins (not two loads — one resident game, one delta per match)

```
SERVER (VM /var/www/bannon) — the disk. Everything lives here: the whole
4.48 GB deploy, all 105 fighters, all arenas, all clips. Nothing is ever
deleted to make the phone fast — the phone just doesn't fetch most of it.
Repo = source of truth; VM = deployed copy.
        │ only what the current screen needs, by versioned URL
        ▼
PHONE CACHE (service worker) — the install. Precached shell + vendor;
cache-first GLBs/clips by versioned URL; evicted only by version change,
never by a match ending.
        │ bound into the live scene, once
        ▼
RESIDENT LAYER (live menu) — loaded once per session, never rebuilt per
match: boot shell, menu arena (ring kit + shell + crowd), ONE practice
fighter, menu UI, idle/stance + basic clips. The owner can play and
practice from the menu itself, in the arena, with the fighter.
        │ match entry: handoff, not rebuild
        ▼
PER-MATCH STREAM-INS — only what this match adds: the SECOND fighter
(+ ref if modelled), the two fighters' moveset clips, match dressing
(preset images, tron, match-type props). Loaded during select/entrance,
never at the bell. Evicted from memory (NOT from the SW cache) when the
match ends — the resident layer stays.
```

**Match start is no longer a load event.** The arena, ring, crowd, and one fighter are already there, already compiled, already at the phone tier. Entering a match streams in one fighter and the match's clips — the smallest possible delta. Exiting returns to the resident layer with nothing to reload.

### 3b. What lives where

- **Server (VM `/var/www/bannon`):** everything deployed stays deployed — full 4.48 GB tree (GLB 2,330.9 MB / 327 files; FBX 1,670.8 MB / 202 files; JSON 379.5 MB / 1,606 files; `.jgz` 28.2 MB / 1,446 files; PNG 20.0 MB; audio 35.7 MB). The server is never trimmed; the phone's *fetch list* is trimmed. Engine fixes land as patch bricks the merge job (PR #424, runner `oracle-bannon`) applies before rebuilding; binaries by browser upload or merge-job tools on the VM, never through the connector; nginx gzip/cache is a VM config change.
- **Phone cache (SW = the install):** precached (SW install, cache-first, versioned) — boot shell HTML + vendor scripts + real manifest + icons (already exist, return 200). Cached on first use (runtime cache, cache-first, versioned URL) — every fighter GLB (on pick), arena part GLB (on first arena load), clip JSON (on first use), preset images, audio (on first play). Never cached — match state / save snapshots (localStorage as-is), per-match transient data, the deploy-inventory `manifest.json` (stays server-side inventory only; must stop being linked as the Web App Manifest), any 404ing dead references (2 arena FBXs, `buc/titantron.jpg`, `BANNON_mocap_full_data.json`, `dbz.m4a` — fix or remove the references, do not cache the 404s).
- **Phone memory:** resident layer + one match's stream-ins. Memory is the scarce resource, not cache: a cached GLB not bound costs disk, not frames. Eviction from *memory* on match exit is mandatory (second fighter, match clips, dressing); eviction from the *SW cache* on match exit is forbidden — the next match with the same fighter binds from cache in milliseconds.

### 3c. What loads when

- **Phase 0 — Boot: shell only.** Manifest → boot shell HTML (gzipped, target ≤ ~2.1 MB wire) → vendor scripts (async/defer where allowed) → renderer at phone tier (LOW, pr 1.0, bloom off, shadows off — decided *before* anything binds) → boot screen paints. Does NOT load: any fighter GLB, arena part, clip, eager JSON, or the roster preload. Target: shell + vendor ≤ ~3 MB wire first visit; 0 bytes from the SW cache on repeat visits for the shell.
- **Phase 1 — Menu: the resident set binds once (the live menu).** Arena spec (small, no geometry in it [E]) → part files (ring + shell + floor, simplified) → crowd at touch-low with far-fan impostors → **ONE practice fighter** (today the menu pair is BANNON + VIPER, 5.1 MB; resident keeps *one* as practice fighter — the menu lane decides, §5 M-1) → idle/stance clip + basic strikes, lazily per move. During menu idle: `renderer.compile()` for the resident scene, program warm for resident materials, and — only if the player has picked the next match's fighters — the second fighter's GLB prefetched into the SW cache (fetch only, not bound, not parsed). This is the *only* preload that survives P0-2: one fighter, not 105. The owner can play and practice from the menu itself in this phase; practice clips load the same lazy way match clips do.
- **Phase 2 — Match entry: handoff, not rebuild.** (1) Nothing is rebuilt — resident fighter stays bound, resident arena stays, camera transitions instead of the scene re-initialising. `startFight()` must stop rebuilding both fighters from scratch — that rebuild *is* L4. (2) Stream in the delta only: second fighter's GLB (SW cache if prefetched, else network → cache → bind; single-flight, never twice) + ref body if a ref model exists (today: no ref model URL was found in the live engine — do not invent one) + the two fighters' moveset clips (warm set only) + match dressing (one file per part, placed from the match spec). (3) Compile/warm during the entrance, not the bell — the entrance *is* the loading screen; the bell rings only after the warm set is bound and compiled, or waits on a short explicit gate with a visible loading state — never a silent freeze. (4) First input = the bell, target <30 s from cold start, a few seconds from the menu on a warm visit.
- **Phase 3 — Mid-match: lazy per move, nothing else.** A move's clip fetches when first thrown (cache-first; one JSON, 61–145 KB, median ~103 KB). No clip is fetched because it *might* be thrown — target <40 fetches in the first 30 s of play (from 240). Arena pieces load on demand only (weapon picked up, table set up, cage for a cage match — one part file each). Nothing else loads mid-match. Match exit evicts stream-ins from memory; resident layer stays; SW cache keeps everything.
- **Phase 4 — Repeat visit: the install pays off.** Shell + vendor from SW precache (0 bytes network); resident arena + practice fighter GLBs from runtime cache. Only genuinely new or changed units fetch. Repeat-visit time to interactive menu is dominated by shell parse (P2-14's job to shrink), not download.

### 3d. The clip rule (the 71.1 MB corpus, tamed)

2K26's evidenced unit is the bank; after decode, one JSON per clip [E]. Bannon's landed set is 97 clips / 71.1 MB for 26 motions; the full bank is 4,829 records, 5,890 rows unextracted. **Warm set = the clips referenced by the two fighters' movesets, for this match only** (defined by `clips-manifest.json` 35,662 B + moveset linkage, not by the corpus), warmed during the entrance, concurrency 4. **Lazy set = every other clip**, fetched per move on first use, cache-first, one JSON at a time. **Never warmed:** the whole corpus, any bank in full, any clip for a fighter not in this match, any entrance/victory clip for a fighter not in this match. (Entrance clips for the *two* fighters in the match are in the warm set — they play during Phase 2.) Anim-live path preserved: the 27 mod moves + CDG2 go through the same rule; nothing replaces a base 2K26 animation with a stand-in; nothing re-routes the anim-live seam. Owner rule: 2K26 animation is the base layer; Bannon physics/mechanics layer on top.

### 3e. What is NEVER loaded / NEVER rendered

**Never loaded:** the whole roster (105 GLBs / 1,023.6 MB) — only the resident practice fighter + the picked second fighter. Unpicked arenas — only the resident arena's spec + parts, plus match dressing for the picked show/match type. Unused clips — warm set + lazy per-move only. Unused characters, including every unpicked attire variant (attires are separate meshes on one rig [E] — load the picked attire only). Eager JSONs (`roster_movesets.json` 2.08 MB, `mdickie_*` / `move_*` ~0.7 MB, `move-clip-linkage.json` 3.5 MB, `clips/core.json` 1.28 MB) until the screen that needs them opens. The dead references (above). The deploy-inventory `manifest.json` as a Web App Manifest. **Changed by the live-menu addition:** the menu's resident arena and practice fighter are the exception — always loaded; everything else on the list stands.

**Never rendered** (census tris ≠ drawn tris; the frame follows the drawn number): off-screen meshes — remove `frustumCulled=false` from the GLB loader traverses (P1-10). Far crowd bands as 2-tri impostors, never full fans (P1-6: resident crowd 203,355 → ~56,550 tris at touch-low; near fans stay articulated + 32 KayKit front-row; impostors must not read as flat cards — look-check). Unpicked fighters — only the resident fighter + the match's second fighter (+ ref if modelled) are ever in the scene. Unbuilt/hidden arena parts — keep the loader's GI/low-mesh strip and collapsed-fixture hiding. Shadow casters: fighters + ring only (P1-10); 2048² PCFSoft → 1024² plain PCF or off on phones. Post on phones: grade pass only; bloom off, shadows off (P2-15/P0-4); the broadcast-grade pass is the one fullscreen shader kept — it *is* the WWE look, and it is cheap.
**Drawn-tris budget (resident + match):** fighters + ref ≤ 54k (P1-9) + ring ≤ 40k (P1-7) + arena ≤ 30k (P1-8) + crowd ~30k with impostors (P1-6) ≈ **154k census**, drawn lower still. (The POTATO measurement was 176k drawn *before* any of these cuts at 1.4 FPS — the FPS fix is P0-3 + pixels first, tris last; do not promise FPS from tris alone.)

### 3f. Cache / versioning rules

1. **Real Web App Manifest** (replaces the deploy-inventory link): `name`, `short_name`, `start_url`, `display`, `icons` — icon files already exist and return 200. Without this there is no Android install prompt and no PWA at all. (P2-12.)
2. **SW precache list, versioned by engine version:** shell HTML + vendor + manifest + icons. Cache name includes the engine version/sha. On a new engine version: install the new precache, delete the old cache name. Never serve a stale shell after a deploy.
3. **Versioned asset URLs:** every GLB / clip JSON / preset image under a versioned URL (content hash or version segment), `Cache-Control: immutable` (or long `max-age`) from nginx. The SW serves these cache-first. A changed asset gets a new URL — the old cached copy is never revalidated, just orphaned and evicted on version bump.
4. **ETag revalidation for the engine only** (fallback path, not the hot path; ETag/Last-Modified already exist on the host; add Cache-Control, P0-5).
5. **Runtime cache (cache-first, versioned cache name):** fighter GLBs, arena part GLBs, clip JSONs, preset images, audio. First use → network → cache. Later use → cache, no network. Cache name bumped only when the asset set versions — never per match.
6. **Never cache:** match state, save snapshots beyond today's localStorage behaviour, the deploy inventory, 404s.
7. **Size honesty:** the runtime cache will grow — one fighter GLB is up to ~33 MB, the roster is 1,023.6 MB total. The SW needs an LRU eviction policy for *cached* units, with the resident fighter + resident arena pinned — never evict the resident set, never evict mid-match. Exact quota is a fixes-lane / VM decision, not set here.
8. **Offline:** the shell loads offline (precache). A match does not start offline unless its fighters + arena + warm set are already cached — the menu must say so plainly instead of hanging.

### 3g. The resident layer — the live menu (reconciled with the menu lane)

Menu lane status: `~/workspace/bannon-main-menu-2k.md` **exists** (landed 2026-11-23 08:12 EST, after lane B ran). Reconciliation is in §5 below — the menu lane's record was read in full for this synthesis, and the meeting points M-1–M-7 are resolved against it there.

Resident set (memory, census): boot shell + vendor (~3 MB wire first visit; 0 bytes repeat) + menu arena — ring kit simplified ≤40k + Raw shell + floor simplified ≤30k, 0 skinned + crowd touch-low with far impostors ~56,550 — + ONE practice fighter ≤18k tris (GLB size varies: KOBRA 926,340 B; Locomotive 3,567,656 B; largest roster GLBs ~33 MB — the resident fighter should be a decimated ≤18k body, not a 33 MB raw file) + practice clips (idle/stance pre-bound; walk/run + basic strikes lazy per move) + menu UI + systems (menu management 340,265 B inline today is boot; AI 133 KB, God Within 174 KB, creation suite, director, anim browser must not *execute*/fetch in the menu phase). **Resident total ≈ 145k tris** before the second fighter; the menu budget is the same ~154k match budget minus the second fighter and ref: ≈ 100k–127k. Both verified by the fresh `phone_play` census.

Match-entry handoff: (1) player picks match on the live menu — resident fighter already in the ring, already compiled; (2) if the picked player-fighter differs from the practice fighter, that fighter streams in as the "second fighter" and the practice fighter is evicted from memory (not from cache) — still one fighter in, never two rebuilt; if the picked fighter *is* the practice fighter, zero fighter fetches at entry; (3) opponent + dressing stream in, warm set compiles during the entrance; (4) bell — no rebuild, no re-request, no compile at the bell; (5) match exit: stream-ins evicted from memory, resident layer already there — the menu is live again with nothing to reload; "rematch" rebinds from SW cache in milliseconds.

Practice-mode clip loading: same lazy rule as matches — a move's clip fetches on first throw, cache-first, one JSON at a time. Only idle/stance pre-bound (frame 0 of the chop today; real idle/walk/run as decoded). No "practice mode preloads all moves" — that would be L2 in a different costume. A finisher practised in the menu is cached for the match. The playability lane owns whether grapple delivery works in practice; this design only guarantees the delivery clip is fetchable lazily and cached once fetched.

What the resident layer changes vs the pre-menu design: L4 is solved structurally, not just moved (there is no loading screen between menu and match anymore — the menu *is* the loaded game; the entrance only warms the delta). "Never loaded" now excludes the resident set. P0-2 is unchanged and sharper (resident = the menu pair at most, never the roster — any menu-lane proposal to preload "a few likely fighters" beyond the practice fighter + the picked next-match opponent must be rejected; one prefetched opponent, fetch only, is the maximum, and only after the player has picked the match). P0-1 is unchanged and stricter (the resident fighter loads once, not twice — proven on the resident load first).

### 3h. P-fix mapping (every design decision to its P-number)

No P-fix is replaced. Two are extended (P1-11, P2-12), one is phased earlier in part (P2-14, flag F-1), two have flagged disagreements resolved with reasons (P0-3 vs lane C, flag F-2; P2-15 far bands, flag F-3). Full table in lane B §6; the points that matter:

- **F-1 (P2-14, phased):** the main record schedules "split/defer non-boot JS" after P0–P1. This design needs *part* of it earlier: the Phase 0 boot target (≤ ~3 MB wire, menu interactive well inside <30 s) cannot be met while 4.97 MB of inline JS parses before the menu paints (DOMContentLoaded 26,435 ms). Minimum viable split: defer the named non-boot blocks (AI 133 KB, God Within 174 KB, creation suite, director, anim browser — menu management 340 KB is boot). The full restructure stays after P0–P1.
- **F-2 (P0-3 vs lane C):** lane-C §5 says "do not extend it to mapped materials". This design follows the main record's P0-3, not lane C's conservative note, because the measurement (POTATO 1.4 FPS at 176k tris, 815 Standard materials) proves the swap as written cannot reach the materials that matter. The fixes lane must implement P0-3 and measure; if the look-check fails on a specific mapped material, that material is exempted individually with a named reason — not by reverting the whole swap.
- **F-3 (P2-15 far bands):** lane-C §5 recommends dropping the two far crowd bands on phones "if still slow". This design keeps the far bands as impostors (P1-6) and treats dropping them as a *fallback* only, because dropping them visibly empties the bowl and the owner has rejected empty-looking arenas before. If the phone still sits under ~15 FPS at settled POTATO after P0-3 + P1-6 + P1-10, the fallback is: drop far bands, then re-measure — with a look-check, not silently.

Fixes-lane note: `~/workspace/bannon-fixes-2k26/` does not exist yet. When it does, its patch bricks should be authored against this design's phase split: (a) loader bricks (P0-1, P0-2, P1-11 warm set, §3d clip rule, §3g handoff — engine file, merge-job route); (b) resident-set bricks (arena/ring/crowd bind-once, P1-6/P1-7/P1-8); (c) SW + manifest (P2-12, connector-pushable text files + engine registration patch); (d) binary GLBs (P1-7/P1-8/P1-9/P2-13 — browser upload or merge job runs the tool on the VM, never the connector); (e) nginx config (P0-5 — VM lane, not the merge job).

### 3i. Build order — the first thing to build

1. **First: P0-1 + P0-2 + the resident-set rule, as one loader brick.** Single-flight GLB loading, no roster preload, resident fighter loads once and is never rebuilt at match entry. Smallest change that removes the most minutes (62.9 s first bind → seconds; 1,023.6 MB background parse → 0). Prove it with V-2 + V-3 before building anything else.
2. **Second: P0-4 + P0-3** (start LOW, Lambert swap that reaches mapped materials) — the FPS fix, proven by V-4 + V-5.
3. **Third: P2-12 + P0-5** (real SW + manifest, gzip/cache headers) — the repeat-visit fix, proven by V-10 + V-11.
4. **Then:** P1-11 (warm set + lazy clips + entrance compile), P1-6/7/8/9 (geometry), P1-10 (culling/shadows), P2-13 (compression), P2-14 in part (flag F-1).
5. **Throughout:** the menu lane reconciles on §5 as its record lands; the fixes lane builds from §3h; lane A answers §4.

### 3j. Phone proof table (targets — nothing is "done" without these)

| # | Design part | Proof | Target |
|---|---|---|---|
| V-1 | Boot shell only (Phase 0) | `?boottime` → `BANNON_BOOT.report()`: DOMContentLoaded, engine-ready | DOMContentLoaded well under today's 26,435 ms; first input <30 s from cold start (from ~5 min) |
| V-2 | Resident fighter loads once (P0-1) | `?boottime` → `BANNON_LOAD_GATE.stats()`: first bind, duplicate-request count | First bind <10 s on VM harness, then on phone; **0 duplicate GLB requests**; finished parse never discarded |
| V-3 | Roster preload killed (P0-2) | Network log, 60 s on the menu | **0 roster GLBs fetched before a pick**; menu stays responsive |
| V-4 | Phones start at LOW, composer settles at 1.0 (P0-4) | `?perf` HUD + `BANNON_PERF.report()`: tier, `window.__composer.__pr`, FPS in first 30 s | **No FULL-tier frames on touch**; composer ratio settles at 1.0 |
| V-5 | Lambert swap reaches mapped materials (P0-3) | `?perf` at settled POTATO/LOW: non-fighter Standard material count, FPS before/after | Non-fighter Standard materials → ~0; FPS at POTATO before/after (today: 1.4 FPS at 176k drawn tris) |
| V-6 | Match entry is a handoff (L4) | `?boottime` + network log, menu → FIGHT → bell | **0 GLB re-requests** for the resident fighter; **0 `renderer.compile()` at the bell**; fetches in first 30 s of play **<40** (from 240) |
| V-7 | Warm set only; clips lazy per move | `?perf` → `BANNON_PREWARM.stats()`; network log | Programs **<60 total, no +15 mid-match growth**; clip fetches <40 in first 30 s; no clip for a fighter not in the match |
| V-8 | Resident + match census (P1-6/7/8/9) | Fresh `phone_play` census `report.json` | **Match census ≈154k**; **menu census ≈100–127k**; settles the 60,939-tri / 2-skinned remainder |
| V-9 | Never rendered (§3e) | `?perf` (caster count, shadow pass time) + `renderer.info.render` at the fight camera | Casters = fighters + ring only; drawn tris well under census; off-screen meshes not drawn |
| V-10 | Compression + cache headers (P0-5) | `curl` with `Accept-Encoding: gzip` on `.js`/`.json`; repeat-visit load | `.js`/`.json` return compressed; versioned assets carry long `Cache-Control`; engine revalidates by ETag |
| V-11 | Real PWA (P2-12) | Repeat-visit load time; "Add to Home Screen" prompt; offline shell load | Repeat visit skips re-download of the shell; manifest parses as a Web App Manifest; shell loads offline |
| V-12 | Sustained FPS (the whole point) | `?perf`: fpsNow / fpsMedian / fpsWorst / tier / hardStalls / worstFrameMs at settled LOW/POTATO | **Sustained ≥30 FPS at LOW/POTATO** (from <1–2 FPS, hitting 0); programs <60 |
| V-13 | Look-checks | Live phone after every cut: wide shot, fight camera, attacks on decimated bodies, palette | No grey/untextured surfaces, no empty bowl, no flat-card crowd, attacks read correctly |
| V-14 | Anim-live path intact (owner rule) | 27 mod moves choosable; CDG2 Finn→Cass plays | All 27 still work after streaming changes; CDG2 still plays; stance still frame 0 of the chop until the real idle lands |

## 4. What stays unverified pending the CAK unlock (and the route to unlock it)

No design decision in §3 depends on any item below — if an answer changes the design, the change is recorded then, not assumed now.

### 4a. The unlock route — OWNER CORRECTION (2026-11-23 08:13 EST)

Do **NOT** get the files from the owner's Steam install — that would mean starting over. Get the **already-decrypted / already-extracted files from community sources** (repos / mod sites), quicker because they are already decrypted and extracted. Free only, no paywalls, no game piracy. His Steam ownership is logged in the repos. A lane is running (08:13 EST) to find + pull already-extracted 2K23 files (menu files first) from community sources. This supersedes the "owner's 2K26 install + Aurora on Windows" route stated in the older records and in lane A's table below — the *questions* are unchanged, the *source* of the answers changes.

### 4b. Blocked questions — every question the locked CAKs still block (lane A §5)

Each entry names the exact file/table that would answer it.

| # | Question | Exact file/table that would answer it | Where it lives / blocker |
|---|---|---|---|
| Q1 | What loads at boot, and in what order? | The game executable + DLLs (`WWE2K26.exe` + 11 others, 886,473,868 B total) — needs decompilation/disassembly or a runtime trace on a Windows install. No data file describes boot order. | Exe/DLLs undecoded; runtime observation needs a Windows host with the game installed. |
| Q2 | Does character select load only the picked fighters, or preload the roster? What does one fighter's load cost? | `CharProfileTable.jsfb` (bf02, 14,999 records — extracted, on the VM workdir, deliberately not re-decoded) + `Characters/<id>/` BaseModel folders + the bf51/bf80/bf61/bf100 texture catalogues. | CharProfileTable needs a VM decode run; texture CAKs are 4 of the 7 unknown CAKs. |
| Q3 | What loads at match start vs earlier (arena, fighters, referee, commentary, rules)? | `Arena/` files (3,198 files, bf01/bf03, 0 decoded) + `MatchCreatorTables.jsfb` (decoded — rules known, load timing not) + runtime observation. | Arena `.jsfb` tables need extraction + decode; load timing needs a runtime trace. |
| Q4 | Live menu: what stays resident in the menu scene (arena? fighters? which ones?), what loads on entering a match vs what is already there? (2K23 + 2K26) | `SmartMenu_Screens.jsfb` (39,560 B, bf01 — catalogued, unparsed) + 2K23's equivalent menu files (menu lane owns this research). | SmartMenu needs a decode run; 2K23 files are the menu lane's scope (see §5 M-6 and the §4a route correction). |
| Q5 | What are the hide/culling rules — what gets hidden, when, per match type / camera? | `HideCtrlData` (6.8 MB, bf01 — catalogued, not extracted). | Inside locked bf01; needs Aurora extraction on Windows + decode — or the already-extracted equivalent from a community source (§4a). |
| Q6 | Camera / frustum culling — what is drawn vs culled per camera? | `director2_wwe.iff` (1.78 MB — catalogued, not extracted). | Inside locked bf01 (per the 28-system table); needs extraction + decode. |
| Q7 | Does the engine stream texture mips on demand, and what are the mip-switch distances? | The hi-res texture CAKs (bf51/bf80) + the texture streaming tables — file format proves mips exist (11 levels at 1024², measured), runtime behaviour unproven. | bf51/bf80 are unknown CAKs; behaviour needs a runtime trace. |
| Q8 | When are shaders compiled — at boot, at match load, or on first use? | No shader files are identified in any known catalogue; the answer lives in the exe/DLLs or in a shader cache format not yet catalogued. | Needs exe analysis or a runtime trace; no file in hand even names the shader system. |
| Q9 | What are the LOD switch distances for characters, crowd, and arenas? | The LOD levels exist in `.mcd` files (lodCount=4 characters, 6 crowd sections — measured in `mcd.py`), but the distance/threshold table is not decoded; likely in `audience_crowd` `.jsfb` (111 files, undecoded) or engine code. | Needs the crowd/arena `.jsfb` decode +/− exe analysis. |
| Q10 | When is a clip bank opened — at match start, at moveset load, or at move input? | The `.clips` bank files themselves are in hand (78 banks decoded, 25,454 entries) and the move→bank map is `animit-coverage.json` (11,372 rows) — but the *trigger* is runtime behaviour, not file data. | Needs a runtime trace on a Windows install; no file in hand records load triggers. |
| Q11 | When does audio stream — which `.pck` bank loads for entrances, commentary, crowd, match? | `MusicList.jsfb` (64,392 B, bf01 — missing) + the 90 loose `.pck` banks (27.36 GB, catalogued, 0 samples decoded). | MusicList needs extraction + decode; `.pck` contents need a decoder. |
| Q12 | What does one full-quality character cost, and which CAKs does it span? | The bf51/56/57/60/61/80/100 catalogues — the texture tiers (bf51/bf80 hi-res, bf61/bf100 smaller) are community-identified only. | 7 unknown CAKs; needs one-at-a-time extract → TOC-read (`tools/2k26-coverage/catcak.js`), 13–22 GB free each, VM disk relief first — or already-extracted equivalents (§4a). |
| Q13 | When do entrance staging, titantron videos, and victory scenes load? | `EntranceListData.jsfb` / `SuperStarTronSetup.jsfb` / `VictoryListData.jsfb` (decoded — assignments known, timing not) + bf90 `.bk2` videos (219 files, 5.45 GB, catalogued, 0 extracted). | `.bk2` extraction + transcode + runtime observation. |
| Q14 | What is in the 15th Steam CAK (~12 GB, post-v1.06)? | Unknown — number and contents not public (SteamDB depot 3717071). | Needs a current Steam install or a published manifest; no file in hand names it. |
| Q15 | What is `streaming_install.pck` (bf00, 590,559,426 B) — what streams, in what order, what is playable first? | The `.pck` itself (external payload, never extracted) + the installer's manifest. | Needs extraction of the bf00 payload; the name is the only evidence in hand. |
| Q16 | How are the 3,198 `Arena/` files used at load — which tables drive arena geometry vs props vs lighting? | `Arena/` `.jsfb` tables (2,842 files, bf01/bf03, 0 decoded) + `Props/` `.mcd` geometry (4,992-file listing in hand, `.mcd` files themselves inside bf01). | Needs bf01 extraction + `.jsfb` decode + `.mcd`→GLB conversion. |

### 4c. Extraction blockers (lane B §7a) — what the CAK lock blocks beyond the questions

- **C-1. The 7 unmapped CAKs** (bf51/56/57/60/61/80/100, 95.94 GB, 87.6% of CAK bytes). Contents unknown. Community identification only: bf51/bf80 hi-res textures, bf61/bf100 smaller textures, bf56/57/60 fully unknown.
- **C-2. The 8-of-10 mod packs' `.cak` internals.** 8 packs outer-extracted and catalogued; the `.cak` files inside are `FDIR` containers whose directory is not readable on Linux. Contents are what the pack README/profile proves, not a listing.
- **C-3. SDB encryption — 0 decoded.** The 12 main `.sdb` string databases are encrypted (whole-file outer layer). Blocks all names and Island dialogue. No name, string, or dialogue claim in this design depends on SDB contents.
- **C-4. 5,890 bank-not-extracted clip rows.** 2K26 main banks: 4,829 records, 169 decoded, 97 landed; 5,890 rows in `animit-coverage.json` are blocked. The warm set (§3d) can only reference landed clips until those rows extract — the clip rule handles that (lazy per move, cache-first), but the *coverage* of the warm set is capped by it.
- **C-5. Crowd geometry.** No crowd-people geometry exists in any extracted file. 2K26 CAK crowd geometry, if it exists, is in the unmapped CAKs (C-1). Bannon's crowd stays procedural + impostors until/unless that extraction lands.
- **C-6. `MusicList.jsfb` missing; 90 `.pck` audio banks catalogued, not decoded (27.16 GB).** Audio streaming is not designed here — the jukebox track list doesn't exist yet. Audio files on the server (15 files, 35.7 MB) are "cached on first use" as a placeholder rule, not a designed audio system.
- **C-7. 2K19 arena DDS → material-slot mapping.** The Raw shell's 57–216 `yPBR` material slots have no textures in the GLB; colour lives in DDS/TextureLibrary indexed in `arena-index.json`. Until that mapping is proven, the simplified shell (P1-8) must not be shown grey — owner bar: never grey/untextured.
- **C-8. 2K19 PAC unpacker missing.** `tools/wwe/pac_unpack.py` is missing from every mhvnsnt repo. Blocks any further 2K19 PAC work.

### 4d. Lane B's runtime-behaviour questions (lane B §7b) — the same ground as §4b, in design terms

A-1 dedupe/stale-load guard (L1) · A-2 menu roster loading (L2) · A-3 shader compile timing (L4) · A-4 clip-bank open trigger (L4, §3d) · A-5 compression evidenced inside extracted files (L5) · A-6 install/patch layout → cache versioning (L6, §3f) · A-7 quality-tier / dynamic-resolution behaviour (F2) · A-8 lighting rig / shadow policy / culling behaviour (F3) · A-9 crowd geometry in any extracted file (F4, C-5) · A-10 DDS→slot mapping for `arstadium00029` / `arfloor00062` (F5, C-7) · A-11 skinned-part instancing, shared skeleton or per-instance (F6) · A-12 per-match load list — is any profile/table/manifest a *load list* rather than a *definition list*? (`.arenaprofile`, Moveset/PropConfig tables are candidates; unproven). If lane A answers one from the files, the corresponding §2 row is updated — the design does not change until then.

### 4e. Things that need the VM / nginx or the merge job, not a design doc

- **nginx gzip/Brotli + Cache-Control (P0-5):** VM config change. Deploy/VM lane. Not a repo merge.
- **Merge job (PR #424, runner `oracle-bannon`):** engine-embedded fixes (P0-1, P0-2, P0-3, P0-4, P1-10, P1-11, P2-15) must be authored as patch files / fix bricks the merge job applies before rebuilding the engine. The engine file (5.6–8.6 MB) cannot go through the connector. Status at synthesis time: Bucket A pushed 2026-11-23 ~08:12 EST (new head commit `20ded942`); Bucket C, then Bucket B files incl. `model_sources.json` in its own call, then the workflow file LAST. The github-hosted Integrity check is blocked on the billing/spending-limit block (run #6353) — owner decision pending: fix billing or move the check to the runner.
- **Binary GLBs (P1-7/P1-8/P1-9/P2-13):** browser upload (25 MB/file limit, proven) or the merge job running the tools on the VM. Never the connector (~2 MB/call cap).
- **SW registration + manifest swap:** SW file is connector-pushable, but registration needs the engine patch route and a live-host check (SW only works over the live origin).
- **Fresh `phone_play` census + owner phone reports:** cannot run from a sandbox. The verification in §3j needs the VM + the owner's phone.
- **Fight/playability bugs:** grapple watchdog placement, missing `touchcancel`, `SIM_PACE = 1.8`, movement gated on the bell — playability lane's job. Streaming makes the buttons *feel* less dead (frames arrive faster); it does not fix delivery.

## 5. Reconciliation with the menu lane (record landed 2026-11-23 08:12 EST)

Menu lane record: `~/workspace/bannon-main-menu-2k.md` (synthesis of `identify-game.md`, `load-benefit.md`, `menu-design.md`). The streaming lane checked its design against it — the menu lane's own note said the streaming record did not exist when its load-benefit lane ran, so this section is that check, done now.

### 5a. What the menu lane found (read in full)

- **The game is WWE 2K23** — John Cena cover star on all three editions ("Even Stronger", released March 17, 2023). The owner's other guesses are ruled out: 2K20 is Roman Reigns and Becky Lynch, 2K22 is Rey Mysterio, 2K24 is Cody Rhodes.
- **Honest correction: NO live match plays behind the menu in 2K23 or any of them.** What 2K23 really does: a tile home — six mode tiles (Play, Showcase, Universe, MyGM, MyFACTION, MyRISE) — with wrestlers' entrance videos playing in the background instead of a still image; still a brief black load before match setup — but 2K23 loads far faster than 2K22, and you can be in a match a couple of seconds from the menu; practice is a separate Performance Center tutorial mode, not inside the menu. The owner is most likely remembering 2K23's *feel* — moving video-backed menu, fast entry into Play — and the build target is that feel, made real: **tile home over a live arena backdrop, Play and Practice one tap away with the match already loaded behind it.** Bannon goes one step further than 2K23 itself: the backdrop is not a video, it is the actual live arena with two wrestlers in it, and the player can move and practice while the menu is up.
- **Menu design:** the 2K26 48-tile grid, exactly as catalogued — four groups in 2K26's order (HOME 7 tiles, CREATE 11, EXTRAS 12, ONLINE 4) — every tile opening Bannon's own thing, the whole grid over a live arena. 34 tiles named, **14 slots held as reserved and unnamed**, to be filled only by extracting the real menu file (`SmartMenu_Screens.jsfb`, 39,560 B, bf01 — catalogued only, never extracted; VM-only). Most likely missing tile: **Universe**.
- **Live-menu behaviour:** default pair **Toxin vs Locomotive** (the animation lanes' probe match). While browsing you can idle, walk the ring, throw the chop, and carry your opponent with the forklift stick. A **FIGHT NOW** button in the bottom bar starts a match with whoever is already in the ring. On a phone the grid is two columns with big tiles, group tabs across the top, and the menu is a panel over the arena rather than a full-screen block, so the fight controls are never covered. Screens beyond the grid (match setup, character select, pause, winner) are all entered from the live menu state and return to it, so the resident set is never torn down.
- **Menu resident cost:** arena (simplified) ~30,000 + ring kit (decimated) ~40,000 + two wrestlers (18k each) ~36,000 + crowd as flat billboards (2 tris each) ~3,000 = **~109,000 tris** — under the phone budget (~154k census target, <60 programs), leaving room for the referee and the real crowd when the match starts. Two honest catches: that 109k only works **after** the geometry fixes land — today's un-fixed set would be ~635k tris; and the live menu does **not** fix the cold boot by itself — boot still needs the P0 fixes.
- **Menu targets:** match entry from the menu **<5 s** when the two fighters on screen are the match pair; **<10 s** if he picks a different opponent (one wrestler streams in); cold boot to first input **<30 s**. Measured as: tap on FIGHT → first input accepted in the ring, backed by a fresh phone census confirming the tri/program budgets.
- **First screen to build:** the HOME tile grid over the live menu arena with Play working end to end — grid, live Toxin vs Locomotive practice arena, FIGHT NOW, then Play through match setup and character select into a match started from the resident set, proven on the phone.
- **2K23 files:** nothing as files — not torn down; only scattered mentions + one 2K23 attire (Hawk); 2K22–25 Showcase files NOT in hand; UI extraction 1/83 parsed; no public ready-made fully-decrypted 2K23 dump exists (community route SmackTalks.org — PAC injection, ARC Tool, pofo files, individual mods, not a full teardown). Deep 2K23 files were stated in the menu record as coming from the owner's own install + the same CAK tooling as 2K26 — **superseded by the owner's §4a correction (08:13 EST): do NOT use his Steam install; get already-decrypted/extracted files from community sources, free only, no paywalls, no piracy.** A lane is running (08:13 EST) to find + pull already-extracted 2K23 files (menu files first).

### 5b. Meeting points M-1–M-7 — resolved

- **M-1. Resident set contents — RESOLVED, changed from lane B's draft.** Lane B said one practice fighter; the menu lane says **two wrestlers in the arena (Toxin vs Locomotive)**. The resident set is the pair: +18k tris and +0.9–4.2 MB GLB vs lane B's one-fighter set. P0-2 still stands: resident is the menu pair at most — never the roster.
- **M-1b. Crowd treatment differs between menu and match — RECONCILED, new rule.** The menu lane costs the menu crowd as flat billboards (~3,000 tris); lane B costs the resident crowd as far-fan impostors (~56,550 tris). Both are right for their screen: the menu is a backdrop, so its crowd is billboards; the match needs near fans articulated, so its crowd is impostors + articulated near fans + 32 KayKit front-row. **Reconciled rule:** the menu binds the billboard crowd; on match entry the crowd swaps to the impostor/articulated set as part of the stream-in delta (the billboard set is evicted from memory, kept in cache). The fixes lane must define that swap — it is not defined in either record yet. Budget consequence: menu resident ≈ 109k (menu lane's count, billboard crowd, two fighters); match ≈ 154k (lane B's count, impostor crowd, fighters + ref). Lane B's §3g "resident total ≈ 145k" is superseded by the menu lane's 109k for the menu screen — the 145k figure counted one fighter + impostor crowd, which is neither the menu nor the match.
- **M-2. Match-entry handoff — CONFIRMED, no change.** The menu lane's design enters every screen from the live menu state and returns to it; the resident set is never torn down between menu and match. That is lane B §3g/§5b exactly. The menu must not tear down the resident scene on FIGHT, and must not re-run `init()` / `buildArena()`.
- **M-3. Practice-mode clip loading — CONFIRMED, no change.** Menu lane: idle, walk, chop, forklift carry work while browsing. Lane B §5c: lazy per move, idle/stance pre-bound, no corpus warm, same clip path as matches (`ANIM_LIB` / `toBannonClip()`, same manifest) — not a separate practice clip loader.
- **M-4. The picked-fighter question — RESOLVED.** The menu's FIGHT NOW uses whoever is already in the ring (the resident pair), so the common case is zero fighter fetches at entry (<5 s target). A different opponent streams in at entry (<10 s target) — on-pick fetch into the SW cache is allowed, binding a second fighter in the menu before the match is confirmed is not.
- **M-5. Arena/show switching from the menu — STILL OPEN.** Lane B assumed the resident arena *is* the match arena (dressing-only delta). The menu lane's design does not specify arena switching in the menu. If the menu lane wants arena switching in the menu, the swap rule must be written down (evict old parts from memory, keep in SW cache) and the resident budget re-measured per arena. Until then, the resident arena is the match arena.
- **M-6. 2K23 evidence — CORRECTED, thin, route changed.** The menu lane builds from 2K23's actual code/files + 2K26 code + Bannon's menus — but 2K23 is NOT torn down in the repos (see §5a). Until the §4a community pull lands already-extracted 2K23 files (menu files first), the menu lane's 2K23 evidence is the cover/layout knowledge (public) plus whatever it can extract — and it must cite file paths for anything it claims is "from 2K23's code/files", not just the game. If 2K23's files evidence anything about menu loading (what the 2K23 menu holds resident, how it enters a match), that evidence belongs in §2 as an evidenced row — lane B's "NOT EVIDENCED" marks for L2/L4 are about the 2K26 files in hand, and 2K23 evidence *from already-extracted files* could change them. Until then, the resident-layer design rests on Bannon's own measured code (the menu pair already loads at boot; the arena already builds at boot) + the 2K26 file organisation — not on any 2K23 runtime fact. Note also the menu lane's own correction: the owner's memory of "playing from the menu" is 2K23's *feel*, not a 2K23 fact — Bannon's live menu goes one step further than 2K23 itself.
- **M-7. Cover / branding — OPEN, owner's call.** Whether Bannon's menu uses Cena imagery, Bannon imagery, or something else is the menu lane's + owner's call — not this lane's. This design takes no position on it.

### 5c. What the reconciliation changes in this design

1. Resident set = the pair (Toxin vs Locomotive), not one fighter (M-1).
2. Menu crowd = billboards (~3k); match crowd = impostors + articulated near fans; the swap on match entry must be defined by the fixes lane (M-1b).
3. Menu resident budget = ~109k tris (menu lane's count, after geometry fixes); match budget = ~154k. Lane B's §3g "≈145k" figure is superseded for the menu screen.
4. Match-entry targets are now the menu lane's: <5 s with the on-screen pair, <10 s with a swapped opponent, cold boot to first input <30 s — to be added to the §3j proof table as V-6's timing (V-6's targets already match: 0 re-requests, 0 compile at the bell, <40 fetches in 30 s).
5. The 2K23 evidence route is the §4a community pull, not the owner's Steam install (M-6).
6. Nothing else in §3 changes. The phase split, the clip rule, the cache rules, the P-fix mapping, and the build order all stand.

## Sources

- Lane A: `~/workspace/bannon-2k26-streaming/lane-a-2k26-how.md` (218 lines, 2026-11-23).
- Lane B: `~/workspace/bannon-2k26-streaming/lane-b-bannon-design.md` (1,187 lines, 2026-11-23).
- Menu lane: `~/workspace/bannon-main-menu-2k.md` (2026-11-23 08:12 EST) + `~/workspace/bannon-main-menu-2k/` (`identify-game.md`, `load-benefit.md`, `menu-design.md`).
- Performance record: `~/workspace/bannon-performance-fix.md` (364 lines, 2026-11-23).
- `~/workspace/bannon-how-2k-builds-it.md` (2026-11-22) — 2K26 file organisation.
- `~/workspace/bannon-2k26-model-spec-measured.md` (2026-11-23) — measured GLB spec.
- `~/workspace/bannon-cak-extracted-report.md` + `~/workspace/bannon-cak-extracted/registry.json` — mod `.cak`s, FDIR, entropy, sha256.
- `~/workspace/bannon-unblock-vm-prep.md` — Aurora CAK Foundry v1.7.5, Oodle supplied by the game install, SHA `9616EFF6…`.
- `~/workspace/bannon-2k26-extract-batch.md` — 78 clip banks (25,454 entries), motionarea manifests.
- `~/workspace/bannon-2k26-percent-to-100.md` — Sdb 714,104 strings, Tier 0 decodes, UI screens (SmartMenu 39,560 B, 82/83 unparsed), PropsSets, live-build census.
- `~/workspace/bannon-all-clips-100.md` — clip inventory (11,372 rows, 5,277 parsed, 5,890 bank-not-extracted, 97 landed, 1 live).
- `~/workspace/bannon-2k26-100-percent-execution.md` — Tier 0 file list + sizes, 28-system table (HideCtrlData, director2, MusicList).
- `docs/2K26-COVERAGE.md` v1.06 (2026-11-20) — CAK table, denominator math, per-category table (repo `mhvnsnt/Bannon`, branch `muse/web-upgrade`).
- `assets/reference/wwe2k26/catalog-area-summary.json` — 41 areas from the 7 known catalogues.
- MEMORY.md 2026-11-23: owner orders (2K26-first architecture; blunt "just like 2K" order; cloud/server streaming; live menu; §4a Steam-install correction); 2K23 teardown status; Bucket A pushed 2026-11-23 ~08:12 EST (commit `20ded942`).
