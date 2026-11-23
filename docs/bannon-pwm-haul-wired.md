# Bannon PWM haul — wired (coordinator lane B, 2026-11-22)

Owner: mhvnsnt · Repo: mhvnsnt/Bannon · Target: `muse/web-upgrade` (never main).
Lane dir: `~/workspace/bannon-pwm-haul/` · Brick + harness: 270/270 green.

## 1. Inventory — verified on disk this lane

Dir `~/workspace/bannon-mods/mega-batch-2026-11-22/`, total 3,965,507,711 B
(~3.97 GB). All six archive sha256 recomputed this lane; all match MANIFEST.md.

| PWM id | File | Bytes | sha256 | Verified contents |
|---|---|---|---|---|
| 14415 | `T-MAX_X-H - JCW_Lunacy_2K26_arena_ShowAssets_and_weapons.zip` | 2,154,564,170 | f40bfaaf1260… | `JCW LUNACY_.arenaprofile` (536 B), `T-MAX_ARENAS_JCW_and_KAOS.cak` (2,235,624,485 B, FDIR), 2 .propmaps (9501 Faygo Cola Can, ICP Juggalo Hatchet, 168 B each), Violent J .wem (4,694,950 B), ReadMe + install instructions + modder note |
| 14295 | `gm_construct_2k26.zip` | 23,974,377 | 595a90a74a42… | `GM_CONSTRUCT.arenaprofile` (430 B), `gm_construct.cak` (24,461,278 B, FDIR), readifyouwant.txt |
| 14484 | `A Pimp Named Moves Pack - 10-28 update compatible.rar` | 446,645,910 | 6addd11297fc… | 112 .clips entries, **60 unique** MotionArea ranges, BakeMe/Animation/Acts/Basic |
| 14402 | `` `GOO'S PATCH - PWM Site Release.rar `` | 332,893,187 | d3a0ac71f75d… | 56 .clips entries, **42 unique** ranges — all a subset of the Pimp 60 |
| 14528 | `CleanSuds - 7.rar` | 958,059,739 | 2ecc47c47601… | `CleanSuds.cak` (1,191,773,228 B in archive), 7 Stardom .arenaprofile files (names only — see §5), 4 .propmaps (9700–9703, 136 B each, extracted) |
| 14055 | `Logo/` (extracted) | 35,416,348 | — | 42 files: 12 .mtls + 24 .dds + 5 .png + README.txt; W004 dentable chair, 4 colourways × 3 variants |
| 14019 | `2K26 Lightsaber Pack.rar` | 13,953,980 | 29c2a4818c2d… | 3 props (0095 Kylo, 3010 Maul, 4133 single), each .mcd + .mtls + PropConfig.jsfb/.json + .hkt; 43 .dds; 5 alt colours for 4133 |

API (from MANIFEST.md + re-verified fingerprint only): `GET
api.prowrestlingmods.io/api/data/2km_uploads` → 200, 9,363 total uploads,
447 for WWE 2K26. Token fingerprint: first 4 `5b9c`, length 64. Full token
never reproduced, never stored in any file.

`.arenaprofile` contents (both read in full this lane, CSV-like text):
- JCW LUNACY: SMALL VENUE, NORMAL, menuImage 12, announcer DISABLED, show
  MAIN EVENT, era NONE, logo NONE, logoPosition NONE, variantOfSlot 0, 58 fields, 7 part hashes.
- GM CONSTRUCT: SMALL VENUE, NORMAL, menuImage 12, announcer MIKE ROME,
  logo CURRENT WWE LOGO (→ NONE on export), logoPosition TOP RIGHT,
  variantOfSlot 670, 58 fields, 7 part hashes.

## 2. Rebrand — owner-approved, free-only

- JCW Lunacy → **NETFED** ("GONE VIRAL", #2980f0, Warehouse, FourSided 18 ft).
  Spec `bannon-gap5/arenas/netfed.json` already existed; this lane added a
  `pwmHaul` block and fixed its stale "no JCW geometry file in hand" comment.
- GM Construct → **PROVING GROUND** ("PROVE IT", #7f8c8d, Gym, FourSided 20 ft).
  Spec `bannon-gap5/arenas/proving_ground.json` likewise updated.
- No WWE branding stays on a ring in Bannon: source names (JCW LUNACY,
  GM CONSTRUCT, CURRENT WWE LOGO) live only in `source` fields. WWE 2K26
  content stays as extras, never deleted. Both shows already existed in the
  choosable fixtures (`netfed` / `proving_ground`); this lane wired the
  verified source data behind them instead of duplicating them.
- Nothing bought, no paywall bypassed. JCW author note: free from the
  get-go, report anyone charging. Nuketown / Patreon items were NOT bought
  (owner rule).

## 3. Weapons — 13/13 ship textured

Source GLBs `~/workspace/bannon-weapons-glb/glb/` (prior lanes: mcd2glb
conversion + decimation + texture embed). This lane verified every shipped
GLB from its own header (glTF magic, declared length == actual, tris from
index accessors, embedded images, materials wired baseColor + normal) and
built the missing combination:

- **New this lane:** `0046_safety_cone_dec_tex.glb` (7,900,944 B, 109,739 tris)
  and `4412_large_door_dec_tex.glb` (5,465,556 B, 29,751 tris), built by
  `build_dec_tex.py` — texture mapping (images, materials, samplers)
  transplanted verbatim from the `*_tex.glb` files onto the `*_dec.glb`
  geometry. Image bytes verified identical, tris verified unchanged.
  No data invented.
- Shipped set: 11 `*_tex.glb` + 2 `*_dec_tex.glb` = 37,217,968 B,
  **470,729 → 321,713 tris**. Cone 142,433 → 109,739 (topology floor:
  5,897 disconnected components; aggressive pass broke the silhouette and
  was rejected). Door 146,073 → 29,751.
- Textures: 64 WebP on disk (35,671,808 B; manifest total 35,655,744 B is
  16,064 B stale — on-disk authoritative). .mtls counted: 26 across the 7
  weapon source-pack listings + 3 lightsaber = **29 in the haul; the brief
  said 30 — 1 unaccounted, flagged, not invented**. Chair variants add 12
  more .mtls in Logo/.
- Tex-GLB quirks (in registry, flagged not fixed): 6333 guitar embeds
  jumbochair DDS names (author reuse in the Golden pack); 4328 chair embeds
  the same image 3×; 0005 table embeds green+red only (blue+yellow WebP on
  disk, not embedded); 4412 door M_Table_03 stays untextured (matches the
  tex lane verbatim).
- Not yet GLBs: 3 lightsabers (.mcd/.mtls/.hkt/.dds in hand), JCW weapons
  + CleanSuds props (propmaps only — meshes inside .caks). No .hkt →
  Rapier colliders in this lane.

## 4. Wiring — brick + harness (headless only)

- `~/workspace/bannon-pwm-haul/BANNON_PWM_HAUL.html` — fragment brick with
  the registry embedded; accessors `getArena / getWeapon / getClipRange /
  getCakGeometry / getStardomProfile`; everything not in hand returns
  `{ status: 'MISSING', … }`.
- `test_pwm_haul.cjs` — **270/270 passed** (`node test_pwm_haul.cjs`):
  node --check clean; counts (2 arenas, 13 weapons, 321,713 tris, 60 clip
  ranges, 0 decoded); rebrand fields; every shipped GLB re-parsed from disk;
  refuse-accessor checks; fragment shape; append simulation (marker x1,
  second run appends nothing).
- `append_pwm_haul.py` — idempotent append (`--check` / `--run`), marker
  `<!-- BANNON · PWM HAUL —`.
- Clips wired as 60 UNDECODED range-file entries in the moveset creator
  path — no move names invented from the .clips bundles.

## 5. Blocked — exact blockers in plain words

1. **JCW + GM .cak geometry:** both .caks are FDIR magic, verified
   firsthand this lane (headers read after extraction). FDIR is opaque on
   Linux. Extraction needs Aurora CAK Foundry v1.7.5, which is Windows-only,
   and Oodle, which comes from the owner's 2K26 install. No extraction
   claimed.
2. **CleanSuds.cak + 7 Stardom .arenaprofile files:** the .rar uses a
   compression method 7-Zip 23.01 and bsdtar on Linux cannot decode (RAR5
   "Unsupported Method"). The .rar copies fine; its big contents cannot be
   read here. Needs WinRAR/UnRAR on Windows or a newer RAR5 decoder.
   Profiles are known by filename only (339–349).
3. **Lightsaber GLBs:** no mcd2glb run on 0095/3010/4133 in this lane.
4. **JCW + CleanSuds weapon/prop GLBs:** meshes live inside the .caks in
   (1) and (2); only .propmaps are readable.
5. **Decoded Tribute moves:** .clips files are range bundles, not decoded
   moves. 0 decoded.
6. **Binary landing:** the GitHub connector is text-only. The binary batch
   is **~6.26 GB measured** (archives 3.97 GB + extracted .caks 2.26 GB +
   shipped GLBs 37 MB; 6.30 GB incl. WebP) — the brief's "9.6 GB" is not
   reproduced by these files, so use 6.26 GB. Full list with sha256 in
   `~/workspace/bannon-pwm-haul/BINARY_BATCH.md`. Needs a git-authed
   machine/VM lane.

## 6. Landing (text via GitHub connector)

- Branch: `muse/pwm-haul-wired` (from `muse/web-upgrade` at 2cd0353e) → PR
  **#420** (https://github.com/mhvnsnt/Bannon/pull/420) → **MERGED into
  `muse/web-upgrade`** 2026-11-22, merge commit
  5107af23a353da7e86205dc48ba97e66fce18b07 (merge method: merge). First merge
  attempt failed 405 "Base branch was modified" (another lane landed in
  parallel); retry succeeded. Verified on `muse/web-upgrade` after merge:
  all 10 files present in `tools/bricks-pwm-haul/`.
- Pushed paths (text only): `tools/bricks-pwm-haul/` ← `BANNON_PWM_HAUL.html`,
  `pwm_haul_registry.json`, `test_pwm_haul.cjs`, `append_pwm_haul.py`,
  `build_pwm_haul_brick.py`, `build_registry.py`, `build_dec_tex.py`,
  `README.md`, `BINARY_BATCH.md`, `BANNON_PWM_HAUL.template.html`.
  Push commit fe981cae30820dc16001706085e664f353078ee7.
- Gap-5 arena specs were NOT pushed (their repo home is undecided);
  their workspace updates are §2 above.

## 8. Owner calls received after the brick was built (2026-11-22, recorded, NOT in PR #420)

These arrived in memory while the PR was landing. They are in the workspace
registry (`ownerCalls2026-11-22`) and the landing-stage copies, harness
still 270/270 green — but the merged commit predates them. A follow-up
micro-PR (same branch pattern, same 2 files) is ready to go if the parent
wants it; it was NOT opened unprompted.

- **KAOS arena:** ship as a SEPARATE arena, do not drop it. Blocked: KAOS
  geometry is inside the FDIR JCW .cak — needs the Windows extraction lane.
- **Jeff the Ref REPLACES Standard Referee 3** (approved); use ALL JCW
  ShowAssets; JCW Lunacy gets its own show, MAIN EVENT. Blocked: referee
  texture + ShowAssets live inside the FDIR .cak.
- **NetFed weekly:** owner says pick a name/day, use an empty slot; multiple
  shows can share a day in Universe mode. Open decision — no pick made in
  this lane.
- **Cone weapon:** retopologize to work on mobile/PWA. Open work — 109,739
  tris is the topology floor, not a phone-ready number.

## 7. What is playable now vs headless only

- **Playable now: nothing new.** No live match change in this lane — the
  brick is a workspace draft + headless harness, and the arenas still use
  the 2K26 ring kit + profile data (no .cak geometry). The only 2K26
  animation working in a live match remains the chop (clip 4662); that is
  unchanged by this lane.
- **Headless only (proven here):** arena picker entries with verified
  source data, 13-weapon registry with verified textured GLBs at 321,713
  tris, 60 Tribute clip-range entries, MISSING refusals for everything
  blocked.
- **Next:** VM lane copies the binary batch (§6 of BINARY_BATCH.md),
  appends the brick, runs repo gates + fresh `phone_play` census; Windows
  lane extracts the .caks and converts the lightsabers.
