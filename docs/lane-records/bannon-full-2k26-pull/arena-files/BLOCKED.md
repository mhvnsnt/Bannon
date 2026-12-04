# Lane (e2) arena-files — BLOCKED.md

Live list, 2026-11-22. The coordinator aggregates these.

## Resolved during this lane

- **bf01 ArenaDefs + PostProcess extraction** — RESOLVED 2026-11-22 ~10:1x EST.
  The GameDrive `bakedfile01.cak` does NOT work with the CAK pipeline
  (`keyRecovered: false`; the game decompressor returns 0 bytes for every
  protected file — verified live, all 189 defs failed). The fg-01
  re-extract via unarc/Wine (`pull-arena-bf01.sh`, adapted from the models
  lane's proven `pull-weapons-bf01.sh`) produces a working CAK. 189 defs +
  183 PostProcess pulled + `cak-verify.js` clean. CAK deleted after
  (streaming pattern).
- **bf03 PostProcess** — already extracted on the VM (116 files); pulled
  via rsync. Note: rsync `-a` fails chown as non-root here — use
  `-rlt --no-owner --no-group`.
- **SSH to the Oracle VM** — recovered ~10:56 EST 2026-11-22 on its own
  (load dropped); healthy since (last check ~12:20 EST).
- **Full 197 ArenaDefinitions (raw + resolved) + 199 PostProcess** —
  LANDED, PR #360 (merged ee4dbca1).
- **bf03 PropsSets (14) + Inferno match def** — LANDED, PR #361
  (merged 68c0802c). PropsSets now 102.

- **bf01 Environment remainder (PR #2c-2)** — LANDED 2026-11-22 ~13:35 EST,
  PR #373 (merged 26ecb51b). PropsSets 102 -> 143, CAA templates (15),
  GameAreaCollisions (21), EnvironmentSetup (2), ParticleSet (2),
  Arena_Common + ColorOverrides, Inferno bf01 comparison (differs).
  Pull reused lane (k)'s already-extracted CAK in a shared window
  (cak-verify 149/149 in 10 s, no second unarc, CAK left for lane (k)).
  The bf01 `Environment/` pull is now COMPLETE (521 files).

## Still blocked

1. **Tier 4 CAKs (bf51/52/56/57/60/61/80/90/100)** — unreachable until the
   DODI 2K26 download lands (blocked on the locked Oracle account + the
   +200 GB disk expansion; main chat owns). What this gates for THIS lane:
   - The 103/167 `_jap`/`_mex` crowd head TEXTURES (the defs point at
     them; the other 13 bodies' heads exist in hand as raw `.dds`).
   - Most Arena part MODELS/textures the resolved defs point at
     (`Arena/Commonness/...`, `Arena/Stadium/...` — the `.jsfb` part
     files are in bf01/bf03, the `.mcd`/`.dds` are Tier 4).
   - Any ArenaDefinition numbers beyond the bf01+bf03 union (197) —
     none are expected (ArenaData has 198 ids; 92/93 have no def
     anywhere in the catalogs).
2. **bf51 genuinely corrupt as authored** (FitGirl md5 matches) — SETTLED,
   do not re-verify. bf52/60/61/80 sit behind it in fg-01's solid block.
3. **CreateShow `*Data.jsfb` companions** (CommentaryData, EtcDesignData,
   MatchUpScreenAsset, NameplateData, ReplayData, ShowLoadData,
   CopyrightData, NameplateAnimeData) live in bf03 and are NOT extracted.
   Small files; a bf03 `cak-extract-plan.js` pull (GameDrive bf03 CAK
   WORKS — the animit precedent) would get them. Not done this lane:
   the menu tables (the creator-consumable part) are landed; the
   `*Data.jsfb` files are lower value. Follow-up, not blocked.
4. **PostProcess field semantics** — no schema ships; only the RGB
   triples are verified. The sibling arena program maps the rest
   experimentally. Not a pull blocker.
5. **Local disk quota** — workspace measured 144.3 GiB logical (ABOVE the
   ~143 GiB line) at ~09:34. This lane's staging is tiny (~35 MB) and is
   cleared after landing (decoded/raw* walker JSONs are reproducible from
   bf02-full + the walker + the `.jsfb` sources). Do NOT stage big
   extracts locally.

## Not blocked (done or owned elsewhere)

- ArenaData decode, PropsSets, crowd defs, texture params, colors, act
  lookup, texture refs, CreateShow menus, entrance/victory lists, CAS
  screens — LANDED, PR #343 (merged b91f33bf).
- Full 197 ArenaDefinitions (raw + resolved) + 199 PostProcess —
  LANDED, PR #360 (merged ee4dbca1).
- PropsSets 102 + Inferno match def — LANDED, PR #361 (merged 68c0802c).
- Ring part data — #312 (done). Creation-suite parts — #304 + #224/#257/#258
  (done). Movies/tron packages — #325 (done). Tron setup, lightshow
  chases, pyro, titantrons — creator lane (c) stages them.
- In-game build (crowd placement, arena systems, creator UI, book shows)
  — the crowd/arena program, NOT this lane.
