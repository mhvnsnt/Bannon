# Bannon — Modded move packs wired into the moveset creator (best-rig demo)

- Date: 2026-11-22
- Owner ask: go get modded move packs (free only), wire them into the moveset / move list so they can be chosen in the moveset creator, and show them with the best rig/skeleton/model doing the moves on a different character with the next-best skeleton/rig/model.
- Headline, honest first: **the wiring is built and verified, the decoder is built and ready, but ZERO clips are decoded and NOTHING is playable yet — no model has been shown doing any of these moves.** The decode run itself is blocked on a user approval that timed out unanswered. `decoded/` is empty. Nothing in this file is a decode or a render of a move.

## 1. Packs gotten (free only, verified from the zips)

| Pack | File | Size | Moves | `.clip` files |
|---|---|---|---|---|
| Dexter | `bannon-mods/dexter-move-pack.zip` | 1,757,256 B | 10 | 60 |
| Golden Modders | `bannon-mods/golden-modders-move-weapon-pack.zip` | 132,247,001 B | 25 | 77 |
| **Total** | | | **35** | **137** |

- Full per-clip inventory (sha256 per file): `bannon-all-animations-clips-sources/MOD_MOVES_REGISTRY.json`.
- **Correction: defs-only is 8, not 7.** Golden has 17 moves with clips + **8 defs-only** moves (`.move` + Adefs, no `.clip` shipped): Middle Rope Bomaye, Military Press GTS, Project Angle, Sacred Silence, Saiba Express, Sandie Driver 3, Standing Lawn Dart, Switchblade Combo. They reuse stock 2K26 clips by ID and are NOT counted in the 137.
- All 137 `.clip` files extracted and sha256-verified against the registry: **137/137, 0 mismatches, 0 missing** (`bannon-modded-move-packs/extracted/`).
- Total clip length: **50,203 frames (836.7 s)**, 74–841 frames per clip, all 60 fps.

### Other free packs — searched, not fetched

- **GENESIS (Born For Gamers):** a PSP/SvR mod (ISO + PSP folder), not PC 2K26 — its "hacked moves" (RKO, Curb Stomp, Cody Cutter, Mexican Destroyer, etc.) are not 2K26 `.clip`/`.move` files and cannot be wired into the 2K26 moveset creator as clips. Not pulled.
- **HCTP Finishers pack (GORILLA Modding):** Patreon $6 tier, Discord-gated — **paid, not gotten** (free-only rule).
- **HADY Modder v1** (45 hacked moves + 100 port moves): YouTube pinned-comment download only, no verified direct link — not fetched.
- **MrCreeperHD Def Jam Blazin Moves (8 finishers):** YouTube showcase only, no direct download found.
- Pro Wrestling Mods files are free to download but need a Steam login + a paid installer (Tribute/CakeView) to install in-game; the `.clip`/`.move` data Bannon needs is already in hand for Dexter/Golden.

### The 35 moves (status: 0 decoded)

Dexter (10, all with clips): CX '02 (#54890, 4 clips), Chaotic Dragon Suplex (#60213, 11), Coup De Grace 2 (#54889, 5), Gourdbuster + Knee Strike 2 (#55255, 4), Helluva Kick / Blue Thunder Bomb Combo (#52259, 7), Kyle Fletcher Scoop Slam (#60217, 4), Powerbomb H-Bomb 1 (#55251, 6), Powerbomb H-Bomb 2 (#55252, 6), Standing Shooting Star Press Kamigoye (#55256, 9), Stinger Splash + Butterfly Suplex (#55257, 4).

Golden (17 with clips): Chaos Theory Backbreaker (#26357, 4), Naomi's Extended Letter (#26360, 5), Overwatch (#40950, 4), Psychosurgery (#40952, 4), Rainmaker (#40949, 5), Rainmaker 2 (#40955, 4), Rainmaker 3 (#40957, 5), Rainmaker 4 (#40958, 5), Rainmaker 5 (#26363, 6), Raintrigger (#40956, 4), Raintrigger 2 (#26364, 5), Remigiri (#40953, 3), Resident Evil (#40945, 4), Rope Walking Coup De Grace (#40944, 6), Snap Snatch Northern Lights Bomb (#26361, 6), Threetrigger (#26359, 3), Total Karnage (#40959, 4).

Golden defs-only (8, no clips): listed above.

Where the named moves come from (owner asked): **all of these are modders' moves, not WWE 2K26 game files** — Dexter (Debut Pack – South and Dex) and Golden Modders / ADEF RIDERS (Armitage x WildJumbo2k). Coup De Grace 2 = Finn Bálor's top-rope double foot stomp, Rope Walk Coup De Grace = the rope-walk variant, Standing Shooting Star Kamigoye = a standing-launch Shooting Star Press variant, Stinger Splash + Butterfly Suplex = a corner running splash + suplex. No Swanton / RKO clip exists in any searched source; no ladder-launched finisher clip exists anywhere searched.

## 2. Decode — built and ready, NOT run (approval timed out)

- **AnimIT fetched, provenance recorded:** isMrSUL/AnimIT, public, MIT © 2026 MrSUL, HEAD `0fb2c28a9fbf624e0760b7109a5026edb889d5fb`, release 2.1.0. The freshly cloned upstream repo was deleted unused after a tool result failed an execution-risk check; the build uses only the Bannon repo's own vendored copy, fetched file-by-file through the GitHub connector.
- **.NET 8 working:** SDK 8.0.428 installed at `~/.dotnet`. `K26Decode` built from the Bannon vendored harness — **0 warnings, 0 errors**; binary sha256 `08ed1272c8b2b4e243b567be0ad5e4347f9f537be37969fc8a012b1eb947dda2`.
- **`.clip` ↔ `.clips` bank relationship proven:** a standalone `.clip` file is byte-for-byte one bank entry payload (`0xA0` header + 5 arrays). Header map: bytes `0..8` = FNV-1a 64 of the clip's bracket id (proven: `fnv("45000b050") = 44702D8ACFA6B6F9`); `0x08` u16 animation id = clip number; `0x0C` f32 = 60.0 fps; `0x20` track count (26/64/73); `0x44` sample count; `0x9C` used bit count. `K26Decode --decodeclip` reads a `.clip` directly; `--decodebank` reads a bank of the same payloads.
- **All 137 pass the decoder's own structural pre-checks** (duplicated array counts agree, 5-array walk ends exactly at file size, fps 60, used bits ≤ Array E capacity, Array D = 6×tracks).
- **Banks built and re-parsed clean:** `banks/staged-24.clips` (575,616 B) and `banks/all-137.clips` (4,059,440 B), plus `.json` manifests.
- **FK prerequisites ready:** `tools/skeleton_ref_26.json` (166 joints, AnimIT @ `0fb2c28`), Bannon's `fk_verify.py`, numpy/matplotlib present. No FK check run yet — nothing decoded to check.
- **BLOCKER — needs user approval:** running the built `K26Decode` binary requires approval; the approval request timed out with no answer, so the lane did not run it and **no clip JSON was produced — `decoded/` is empty**. Resume is four commands (full procedure in `DECODE_REPORT.md` §8): `--clipbankcheck` then `--decodebank` on `banks/staged-24.clips`, then the same on `banks/all-137.clips`, followed by quaternion/finite verification, FK checks, and landing into `decoded/<clip_hash>.json`. Do not retry until the user approves. Suggested wording for the parent to put to the user: "Approve running the built K26Decode binary (Bannon's own vendored copy of the MIT-licensed AnimIT K26 decoder, built here from tools/2k26-clips-animit/K26Decode/) over the two mod packs' .clip files — first the staged 24, then all 137 — read-only on the clips, writing JSON to decoded/?"
- No Windows installer/executable from the mod zips was run (only data files read).

## 3. Moveset creator wiring — built and verified (does not depend on decoded clips)

- [MOVESET_CREATOR_MOVES.json](sandbox://workspace/bannon-modded-move-packs/MOVESET_CREATOR_MOVES.json) — registry for all 35 moves (pack, clip IDs, full clip-file list with bytes/sha256 copied programmatically from the registry, launch spot, category, target state, status). Built by `build_moveset_creator_moves.py` (saved alongside, so the decode lane can re-run it with `--decoded=<id>=<path>`).
- [BANNON_MOVESET_CREATOR.html](sandbox://workspace/bannon-modded-move-packs/BANNON_MOVESET_CREATOR.html) — working creator brick, `node --check` clean, logic exercised headlessly. 1 finisher + 2 signature + 4 regular slots; lists moves by category then launch spot; finisher slot starts EMPTY and is never defaulted to a generic (there is no generic move in the data); `assignMove` refuses undecoded moves with "needs decode" and leaves the slot untouched; `resolveFinisher` mirrors the diving-finishers brick (`fallback:'none'`); `applyDecoded()` is the decode-lane intake.
- Statuses in the registry: 4 staged-undecoded (the 24-clip first batch), 23 in-hand-undecoded, 8 defs-only. **0 of 35 decoded.**
- **Honesty flag:** category / launch spot / target state are **inferred from move names only** (flagged per-move with confidence; 11 finisher / 14 signature / 10 regular) — the `.move` bytes and hashed-key adef JSONs don't encode them. Owner confirmation is owed, especially for the low-confidence names.

## 4. Rig ranking — measured from the GLB JSON chunks (best → next-best)

| Rank | Model | Skin joints | Nodes | Tris | Notes |
|---|---|---|---|---|---|
| **1 — best** | **Finn Bálor 2019** (`bannon-list3-work/glb/finn_balor_2019.glb`, 3,551,084 B) | **177** | 195 | 71,927 (lowest) | Confirms the prior 177-joint note from the file itself; no hair rig |
| **2 — next-best** | **Big Cass** (`big_cass.glb`) | **175** | — | 90,344 (heaviest) | Same core skeleton (100 `J_` + 74 `H_`); no hair rig |
| 3 | Elias (`elias.glb`) | 310 | — | — | Core + 132-joint hair rig, really weighted (250 distinct indices used) |
| 4 | Enzo Amore (`enzo_amore.glb`) | 462 | — | — | Core + 285-joint hair rig, 409 distinct weighted indices |

- All four carry only `JOINTS_0`/`WEIGHTS_0` (VEC4 = max 4 influences/vertex) — **none is 16-influence**, consistent with the note that only Cody/Punk/AJ/Flair were re-converted to 16-influence (PR #264), but that claim could not be verified from files in hand (no such GLB in the folder). All four have 0 embedded animations and a `J_Opponent` node.
- **Demo pairing: Finn Bálor 2019 (attacker, best rig) vs Big Cass (receiver, next-best rig).**

## 5. Demo — built, bind pose only, NOT a move

- [demo.html](sandbox://workspace/bannon-modded-move-packs/demo.html) — demo viewer, `node --check` clean. Finn (attacker) + Big Cass (receiver) via `THREE.GLTFLoader` r128, same host-supplied pattern as `BANNON_RING_2K.html`. Joint-name-mapped clip playback; clip JSON format documented in the page; Play buttons stay disabled until a `decoded/<clipId>.json` actually exists.
- **The demo shows bind pose only and says so in its banner — it is not a Coup De Grace.** The chop (4662, PR #353) is **not** played either: its frame data is not a JSON file anywhere in this workspace (only `pr-pack/*.md` mentions it), so there is nothing to load — the page refuses to fake it and says why. When the decode lane drops `decoded/<clipId>.json`, that move's Play button enables.
- The demo has not had a live-browser visual pass (no browser access in the rig lane); GLB paths are relative and the script is syntax-clean, but rendering is unverified.
- The wh-mocap-viewer is a GitHub repo, not a file in this workspace, so its playback code was reconstructed from its described approach (two figures, joint-name-mapped clip), not copied.

## 6. What is NOT done / next steps

1. **User approval to run `K26Decode`** (see §2) — the single blocker. Then decode staged 24 → verify → FK-check → land JSONs → `applyDecoded()` enables the moves in the creator → render Finn doing Coup De Grace 2 on Big Cass and eye-check before calling it done.
2. **Owner confirmation of inferred categories** (11 finisher / 14 signature / 10 regular), especially low-confidence names.
3. **Live-browser visual pass** on `demo.html` once a clip is decoded.
4. **Repo landing (VM job):** branch `muse/all-animations-mod-moves` → `muse/web-upgrade`, CHECKPOINT first, land decoded JSONs in `assets/moves/2k26/clips-animit/` + refresh `clips-manifest.json`, wire one decoded clip through the move-execution seam (PR #130, open) as the first real top-rope finisher, append brick, BOTH deploy lists, fresh `phone_play` census. Existing PR pack at `bannon-all-animations-clips-sources/pr-pack/` (CHECKPOINT_ENTRY.md + PR_BODY.md).
5. **VPW2 dives second:** Frog Splash 0x2FED, Shooting Star 0x2FE3, Moonsault 0x2FDE, Superplex 0x2C25, springboard 0x30D9–0x30E2 — PR #128 is now MERGED to `main`, so NPY → Bannon clip conversion + VPW2 skeleton → Bannon rig retarget are the next unlocks after the mod packs.
6. **Note:** a `tools/animit/` directory (with a `.git` dir and a `dotnet-install.sh`) appeared inside `bannon-modded-move-packs/` during the run — the rig lane did not create it, did not touch it, and a system check flagged its contents as execution-risk, so it was left entirely alone. Confirm whose it is before anyone runs anything in it.

## 7. Files produced (all under `~/workspace/bannon-modded-move-packs/`)

- `MOVESET_CREATOR_MOVES.json`, `build_moveset_creator_moves.py`, `BANNON_MOVESET_CREATOR.html`, `demo.html`, `RIGS_AND_MOVESET.md`
- `DECODE_REPORT.md` (full decode report: blocker, format findings, provenance, per-clip tables for all 137, defs-only list, resume procedure)
- `banks/staged-24.clips` + `banks/all-137.clips` (+ `.json` manifests), `extracted/` (all 137 verified `.clip` files), `decoded/` (created, **empty** — blocked on approval)
- `tools/K26Decode/` (vendored harness + built binary), `tools/build_banks.py`, `tools/build_landing_set.py`, `tools/skeleton_ref_26.json`, `tools/fk_verify.py`, `tools/report-rows.json`
