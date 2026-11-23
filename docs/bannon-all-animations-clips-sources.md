# Bannon — All animations & clips wired up + where the named moves come from

- Date: 2026-11-22
- Owner question, 2026-11-22: "You need to get all the animations and clips and everything wired up. You need to get everything wired up, like literally everything. And you said there's a rope walk coup de grace. Like where is that from? Show me that shit. Show me whatever the best model is doing that animation, the model that can do it, that has the best… what is all these moves the stinger splash butterfly suplex the standing shooting star where are you getting all this shit from what is all that shit like coup de grace too top rope double foot stomp like what is these from the WWE 2k26 game or mods like what is you talking about"

## 0. Plain-words answer first

**They are MODS, not the WWE 2K26 game itself.** All four moves come from community mod packs that live in `~/workspace/bannon-mods/` as zip files. The modders took 2K26-format animation data — the same `.clip` / `.move` file format the real game uses — and packaged it as installable moves. So the *format* is 2K26, and the *moves themselves* are the real wrestlers' real finishers (Finn Bálor's Coup De Grace, Sting's Stinger Splash, Kota Ibushi's Kamigoye), but the *files in hand* were made and named by modders, not pulled out of a stock 2K26 install by us.

- **Rope Walk Coup De Grace** = Golden Modders pack, by **@ARMITAGETHREE**, Clip #40944, 6 `.clip` files.
- **Coup De Grace 2** (top-rope double foot stomp) = Dexter pack, "Debut Pack - South and Dex", Clip #54889, 5 `.clip` files.
- **Standing Shooting Star Kamigoye** = Dexter pack, Clip #55256, 9 `.clip` files.
- **Stinger Splash – Butterfly Suplex** = Dexter pack, Clip #55257, 4 `.clip` files.

**None of them is decoded yet. None of them is playable yet. No model can be shown doing any of them yet — and I am not going to fake that.** The `.clip` files are still encoded animation data (binary, unreadable without the decoder). The `.move` files are tiny (448–472 bytes) and contain **no wrestler name and no model name** — only the move name and clip references. I opened all four `.move` files and read them byte by byte to check this: the only readable strings in them are `CMov` and the move name itself (e.g. `Rope Walking Coup De Grace`). There is no "Finn Bálor model" written in any of them.

**Best model for Coup De Grace:** Finn Bálor's 2019 model does exist in this workspace — `bannon-list3-work/glb/finn_balor_2019.glb` (3,551,084 B, 17 meshes, 177-joint skin, from `bannon-mods/FinnBalorEntrancePort.zip`, character `576_Finn_Balor_2019`). That is the model that *should* do it — Coup De Grace is Finn Bálor's finisher. But honest limits: that GLB has **0 animations and 0 embedded images** in it. It is a body with a rig, not a performance. Until Clip #54889 or #40944 is decoded with the AnimIT K26 decoder and retargeted onto that 177-joint rig, there is no video, no render, and no frame of Finn doing a Coup De Grace to show you. Showing a still of him standing there would be pretending — I am not doing that.

**No model exists here for the other three:** no Sting model, no Kota Ibushi model, no Big E model was found anywhere in the workspace (filename search). Stinger Splash is Sting's corner splash, Kamigoye is Kota Ibushi's finisher, Bomaye is Big E's — those are the real-world wrestlers the moves belong to, but Bannon has no model of any of them in hand.

## 1. Each named move — exact source, verified from the files

### 1a. Rope Walk Coup De Grace — Clip #40944 (MOD — Golden Modders, @ARMITAGETHREE)

- **What it is:** top-rope walk along the rope, then a double foot stomp down onto a downed opponent. Finn Bálor's Coup De Grace, with a rope-walk entry.
- **Source zip:** `~/workspace/bannon-mods/golden-modders-move-weapon-pack.zip`
- **Path inside the zip:** `GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/`
- **Files (verified by reading the zip directly):**
  - `Clip #40944 [40944a000].clip` 46,088 B, sha256 `…` (see registry)
  - `Clip #40944 [40944a001].clip` 29,888 B
  - `Clip #40944 [40944a030].clip` 20,272 B
  - `Clip #40944 [40944a040].clip` 15,864 B
  - `Clip #40944 [40944b030].clip` 17,200 B
  - `Clip #40944 [40944b040].clip` 13,408 B
  - `Rope_Walking_Coup_De_Grace.move` 472 B — readable strings: `CMov`, `Rope Walking Coup De Grace`. No wrestler, no model.
  - 6 Adefs: `40944_0_0_0.json`, `40944_1_0_0.json`, `40944_30_0_0.json`, `40944_30_1_0.json`, `40944_40_0_0.json`, `40944_40_1_0.json`
- **Status: IN HAND, UNDECODED.** 2K26-format `.clip`, AnimIT-decodable (decoder vendored in the repo, `tools/2k26-clips-animit/`, not in this workspace).
- **Launch:** top rope. **Not** a ladder launch. **Not** stock 2K26 — a mod.

### 1b. Coup De Grace 2 — Clip #54889 (MOD — Dexter, "Debut Pack - South and Dex")

- **What it is:** top-rope double foot stomp finisher. Finn Bálor's Coup De Grace.
- **Source zip:** `~/workspace/bannon-mods/dexter-move-pack.zip`
- **Path inside the zip:** `Debut Pack - South and Dex/Coup De Grace 2/Coup De Grace 2/`
- **Files (verified by reading the zip directly):**
  - `Clip #54889 [45000b050].clip` 23,552 B, sha256 prefix `b5fa598f90bb`
  - `Clip #54889 [45000b140].clip` 17,248 B, `786774953b48`
  - `Clip #54889 [45139a000].clip` 29,888 B, `71c500494916`
  - `Clip #54889 [45139a040].clip` 15,864 B, `519830ad4156`
  - `Clip #54889 [45139a140].clip` 12,928 B, `613c40c74875`
  - `Coup_de_Grâce_2.move` 464 B — readable strings: `CMov`, `Coup de Grâce 2`. No wrestler, no model.
  - 5 Adefs: `54889_0_0_0.json`, `54889_50_0_0.json`, `54889_50_1_0.json`, `54889_140_0_0.json`, `54889_140_1_0.json`
- **Status: IN HAND, UNDECODED.** Top-rope launch, not ladder.
- **Best model:** Finn Bálor 2019 GLB (see §0) — 177 joints, 0 animations, 0 images. Cannot be shown doing it yet.

### 1c. Standing Shooting Star Kamigoye — Clip #55256 (MOD — Dexter)

- **What it is:** a Shooting Star Press (backflip) variant, launched **from standing**, not from the top rope, chained into the Kamigoye (Kota Ibushi's finisher — a knee strike; here the pack names the whole combo after it).
- **Source zip:** `~/workspace/bannon-mods/dexter-move-pack.zip`
- **Path inside the zip:** `Debut Pack - South and Dex/Standing Shooting Star Kamigoye/`
- **Files:** 9 `.clip` files (`[55144a080]`, `[55144a100]`, `[55144b000]`, `[55144b080]`, `[55144b100]`, `[55155a000]`, `[55155a080]`, `[55155b000]`, `[55155b080]`) + `Standing_Shooting_Star_Press_Kamigoye.move` 464 B (readable strings: `CMov`, `Standing Shooting Star Press Kamigoye` — no wrestler, no model) + Adefs.
- **Status: IN HAND, UNDECODED.** Standing launch — does NOT prove a top-rope or ladder launch.
- **Best model:** none in hand. No Kota Ibushi model exists in the workspace.

### 1d. Stinger Splash – Butterfly Suplex — Clip #55257 (MOD — Dexter)

- **What it is:** two moves in one pack entry — a corner running splash (Sting's Stinger Splash: run into the turnbuckle where the opponent is slumped) followed by a Butterfly Suplex.
- **Source zip:** `~/workspace/bannon-mods/dexter-move-pack.zip`
- **Path inside the zip:** `Debut Pack - South and Dex/Stinger Splash - Butterfly Suplex/`
- **Files:** 4 `.clip` files (`[42208a025]`, `[42208b025]`, `[50200a000]`, `[50200b000]`) + `Stinger_Splash_+_Butterfly_Suplex.move` 464 B (readable strings: `CMov`, `Stinger Splash + Butterfly Suplex` — no wrestler, no model) + 5 Adefs.
- **Status: IN HAND, UNDECODED.** Turnbuckle/corner splash, not a top-rope dive.
- **Best model:** none in hand. No Sting model exists in the workspace.

### 1e. Middle Rope Bomaye — Clip #40960 (MOD — Golden Modders, DEFS-ONLY, do not count it)

- **What it is:** Big E's middle-rope dive finisher (Bomaye).
- **Source zip:** Golden Modders pack, `Manual Install/Middle Rope Bomaye/`
- **Files:** `Middle_Rope_Bomaye.move` 448 B + 3 Adefs (`40960_0_0_0.json`, `40960_0_1_0.json`, `40960_1_0_0.json`) — **zero `.clip` files.** The Adefs point at stock 2K26 clip IDs; the animation itself was never shipped in the pack.
- **Status: NOT in hand as a clip.** Do not count it, do not promise it. Same trap applies to 7 other Golden moves (§2).

## 2. The full mod-pack inventory — what "literally everything" actually is

Verified fresh from the zips in this run (not copied from an old report):

| Pack | Zip | Moves (distinct) | `.clip` files | Clip bytes |
|---|---|---|---|---|
| Dexter — "Debut Pack - South and Dex" | `dexter-move-pack.zip` | 10 | 60 | 1,671,752 B |
| Golden Modders — @ARMITAGETHREE | `golden-modders-move-weapon-pack.zip` | 25 | 77 | 2,385,464 B |
| **Total** | | **35** | **137** | **4,057,216 B** |

Full per-move inventory with sha256 per clip file: [bannon-all-animations-clips-sources/MOD_MOVES_REGISTRY.json](sandbox://workspace/bannon-all-animations-clips-sources/MOD_MOVES_REGISTRY.json) (69 KB, 35 moves).

**Dexter (10, all with clips):** CX '02 (#54890, 4), Chaotic Dragon Suplex (#60213, 11 — note: 10 in the old report, 11 verified here), Coup De Grace 2 (#54889, 5), Gourdbuster + Knee Strike 2 (#55255, 4), Helluva Kick / Blue Thunder Bomb Combo (#52259, 7), Kyle Fletcher Scoop Slam (#60217, 4), Powerbomb H-Bomb 1 (#55251, 6), Powerbomb H-Bomb 2 (#55252, 6), Standing Shooting Star Kamigoye (#55256, 9), Stinger Splash + Butterfly Suplex (#55257, 4).

**Golden Modders (25 distinct; 17 with clips, 8 defs-only):** Chaos Theory Backbreaker (#26357, 4), Naomi's Extended Letter (#26360, 5), Overwatch (#40950, 4), Psychosurgery (#40952, 4), Rainmaker ×5 (#40949/40955/40957/40958/26363, 4–6 each), Raintrigger ×2 (#40956, #26364), Remigiri (#40953, 3), Resident Evil (#40945, 4), Rope Walk Coup De Grace (#40944, 6), Snap Snatch Northern Lights Bomb (#26361, 6), Threetrigger (#26359, 3), Total Karnage (#40959, 4). **Defs-only (no `.clip` shipped — reuse stock 2K26 clips by ID):** Middle Rope Bomaye, Military Press GTS, Project Angle, Sacred Silence, Saiba Express, Sandie Driver 3, Standing Lawn Dart, Switchblade Combo.

**Staged for the decode batch** (extracted from the zips, with `.move` + Adefs, in [bannon-all-animations-clips-sources/staging/](sandbox://workspace/bannon-all-animations-clips-sources/staging/)): Coup De Grace 2 (5 clips), Rope Walk Coup De Grace (6), Standing Shooting Star Kamigoye (9), Stinger Splash (4), Middle Rope Bomaye (defs only, staged so the gap is visible, not hidden) — **24 real clips + 1 defs-only entry.**

## 3. All animations — the whole board, and what "wired up" means for each

| Bank / source | Size | Decoded | Landed in repo | Live in a match | Wiring step |
|---|---|---|---|---|---|
| **2K26 AnimIT bank** (`selection-all-verified.json`, repo `tools/2k26-clips-animit/`) | 932 moves / 4,829 clips | 169 decoded | 97 clips, 26 motions, 71.1 MB (PR #231) | **Only chop 4662** (PR #353) + stance = frame 0 of chop | Run `pull-animit-*.sh` on VM; idle/walk/run first, then strikes/grapples/slams; land per-clip JSON in `assets/moves/2k26/clips-animit/`; refresh manifest; wire through move-execution seam (PR #130, open) |
| **Mod packs (Dexter + Golden)** | 35 moves / 137 clips | **0** | 0 | 0 | First batch = the 24 staged clips (§2), AnimIT K26 decoder, same pipeline as the 97; then the other 113 clips; defs-only 8 need their stock clip IDs resolved against the 2K26 bank, not decoded |
| **2K19 bank** (repo `assets/moves/clips/*.json`) | 973 clips, YANM 279 | 973 in Bannon format | In repo | 0 (root motion #148 open) | #148 + #147, then PAC unpacker re-port (missing from every repo) for the 285 MB motion/entrance PACs |
| **VPW2 / AKI** (repo, PR #128 open, unmerged) | 6,291 clips, 98 wrestlers, 14,118 moves | Names + IDs in hand (`editmoveid.s`); clips as NPY in repo pipeline | 0 | 0 | Merge PR #128 first; convert NPY → Bannon clips; retarget VPW2 skeleton → Bannon rig. Dives: Frog Splash 0x2FED, Shooting Star 0x2FE3, Moonsault 0x2FDE, Superplex 0x2C25 + 20 top-rope variants, springboard 0x30D9–0x30E2 |
| **2K26 landed 97** (partial list quoted in workspace docs) | powerbombs 50005/50079/11753, suplexes 4022/11752/15409, clotheslines 11704/11706/18152, chokeslams 1294/50378/50552/50199, ground reversals 23–27, breakers 130/132/133, kick reversal 825, entrance 8407 | decoded | 97 | chop only | Bake like PR #352 (150 baked clips, data half, open); engine half owed |
| **TNA / 2K19 / 2K20 / 2K25 game files** | — | — | — | — | Not in hand. No Swanton clip, no RKO clip, no ladder-launched finisher clip exists in any searched source. 2K25 ladder-finisher return + 2K19/2K20 OMG clips need acquisition (owner's own copies) |

**What was actually done in this run (not claimed as live):**
1. All four named moves traced to exact zip paths, file lists, byte sizes, and `.move` contents — read from the zips, not copied from a report. The "ce 2" mangled name in the old registry was the UTF-8 `Coup de Grâce 2` — fixed.
2. Full 35-move / 137-clip registry generated with per-file sha256: `MOD_MOVES_REGISTRY.json`.
3. First decode batch staged (24 clips + defs): `staging/`.
4. PR pack drafted (not opened — no repo checkout / `gh` login in this sandbox): [pr-pack/PR_BODY.md](sandbox://workspace/bannon-all-animations-clips-sources/pr-pack/PR_BODY.md) + [pr-pack/CHECKPOINT_ENTRY.md](sandbox://workspace/bannon-all-animations-clips-sources/pr-pack/CHECKPOINT_ENTRY.md). Branch `muse/all-animations-mod-moves` → `muse/web-upgrade`, CHECKPOINT first.
5. Wiring route for the first live diving finisher: decode Coup De Grace 2 (#54889) → land `<clip_hash>.json` in `assets/moves/2k26/clips-animit/` → wire through `BANNON_DIVING_FINISHERS.resolveFinisher()` (never generic; refuses with no finisher slot / stock / decoded clip) → render Finn Balor 2019 GLB doing it, eye-check before calling it done.

**What is NOT done / NOT live — plain:**
- **Live in Bannon today: still only ring kit (PR #351) + chop 4662 (PR #353).** Zero diving finishers, zero mod moves playable.
- The AnimIT K26 decoder is vendored in the repo only (`tools/2k26-clips-animit/K26Decode/K26/`, 8 `.cs` files + .NET 8 harness) — it is **not in this workspace**, so no clip could be decoded here. Decoding is a VM/repo job.
- No branch/PR was opened here (`gh` not logged in, private repo not clonable from this sandbox). The PR pack is ready to run on a git-authed machine.
- The 2K26 bank clip-name search (4,829 clips) has still never been run — the manifests live in the repo only. That search is the only route to ladder/cage/cell/Chamber-launch clips.
- No Swanton, no RKO, no ladder-launched finisher, no 450 Splash in any in-hand source. Anyone claiming otherwise is inventing it.

## 4. Sources used (no invented files)

- `~/workspace/bannon-mods/dexter-move-pack.zip` + `golden-modders-move-weapon-pack.zip` — read directly with Python `zipfile` in this run (file lists, sizes, `.move` bytes, clip headers).
- `~/workspace/bannon-mods/listings/dexter-move-pack.txt`, `golden-modders-move-weapon-pack.txt`
- `~/workspace/bannon-mods/FinnBalorEntrancePort.zip` + listing; `~/workspace/bannon-list3-work/glb/finn_balor_2019.glb` (parsed: 17 meshes, 195 nodes, 1 skin / 177 joints, 0 animations, 0 images, 3,551,084 B)
- `~/workspace/bannon-diving-finishers-clips.md`, `~/workspace/bannon-diving-finishers.md`, `~/workspace/bannon-animations-plan.md` (AnimIT decoder location, 97/169 counts, PR #231/#352/#353/#130/#128)
- Filename searches for Sting / Ibushi / Big E models: none found in the workspace.
- Wrestler↔move identity (Coup De Grace = Finn Bálor, Stinger Splash = Sting, Kamigoye = Kota Ibushi, Bomaye = Big E) is real-world wrestling knowledge, not something written in the mod files — the files themselves name no wrestler and no model.
