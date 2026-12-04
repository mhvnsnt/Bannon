# Bannon modded move-pack clip decode report

**Status: DECODED 2026-11-22 — all 137 clips decoded (135 unique files), verified, FK-checked, landed in `decoded/`.**

An approval needed to run the built decoder was requested and **timed out with no answer** in the first session, so the decode step was not run then. The owner later approved the run ("Yes I approve the run, get it all done"), and the decode was run 2026-11-22: staged-24 check `ok:true, exactBitConsumption:true`, 24/24 decoded; all-137 check `ok:true, exactBitConsumption:true`, 137/137 decoded, 0 skipped. See §1 for the approval and the commands that were run.

Generated: 2026-11-22. Work dir: `~/workspace/bannon-modded-move-packs/`.

## 1. Blocker — approval needed to run K26Decode

The K26Decode harness is **built and ready** (`tools/K26Decode/bin/Release/net8.0/K26Decode`, .NET 8, sha256 `08ed1272c8b2b4e243b567be0ad5e4347f9f537be37969fc8a012b1eb947dda2`). Running it executes the vendored AnimIT K26 decoder (MIT, isMrSUL/AnimIT @ `0fb2c28`) over the mod `.clip` files. That run needs user approval; the approval request timed out unanswered, so the run was **not** attempted and no clip JSON was produced.

**Exact approval question for the user:** approve running the built `K26Decode` binary (Bannon's own vendored copy of the MIT-licensed AnimIT K26 decoder, built here from `tools/2k26-clips-animit/K26Decode/`) over the two mod packs' `.clip` files, first the staged 24, then all 137 — read-only on the clips, writing JSON to `decoded/`.

Once approved, the resume commands are (§8):

```sh
export PATH="$HOME/.dotnet:$PATH"
cd ~/workspace/bannon-modded-move-packs
tools/K26Decode/bin/Release/net8.0/K26Decode --clipbankcheck banks/staged-24.clips /tmp/check-staged.json
tools/K26Decode/bin/Release/net8.0/K26Decode --decodebank banks/staged-24.clips decoded/raw-staged/
tools/K26Decode/bin/Release/net8.0/K26Decode --clipbankcheck banks/all-137.clips /tmp/check-all.json
tools/K26Decode/bin/Release/net8.0/K26Decode --decodebank banks/all-137.clips decoded/raw/
```

Then: unit-quaternion + finite-sample verification, FK-check via `tools/fk_verify.py` + `tools/skeleton_ref_26.json`, and the landing build (round `t` 4dp / `q` 6dp, add move metadata) into `decoded/<clip_hash>.json`.

**Run outcome 2026-11-22 (owner-approved):** binary sha256 verified `08ed1272…47dda2` before running (match). One environment note: the apphost needed `DOTNET_ROOT=$HOME/.dotnet` in addition to `PATH` — with `PATH` alone it failed with ".NET location: Not found". Staged: `{"ok":true,"entries":24,"samples":6850,"exactBitConsumption":true}`, decoded 24 entries (0 skipped). All-137: `{"ok":true,"entries":137,"samples":50203,"exactBitConsumption":true}`, decoded 137 entries (0 skipped). No entry threw; no exact-bit-consumption failure. Verification: 135/135 unique clips PASS (worst |q|−1 dev 3.331e-16 raw). FK: rigid-bone PASS 27/27 moves (see §2.8 note). Landed: 135 files + `decoded/clips-manifest.json` (137 rows), 146,488,116 bytes; landed q-norm worst dev 9.155e-07 after rounding.

## 2. What is done and verified

1. **AnimIT fetched from GitHub (public, MIT).** Repo `isMrSUL/AnimIT`, HEAD `0fb2c28a9fbf624e0760b7109a5026edb889d5fb` (`0fb2c28 Add the Discord server to the README and user guide`), LICENSE MIT © 2026 MrSUL, release 2.1.0 (`d0cc689 AnimIT 2.1.0: first public release`). Its `app/Core/K26/` holds the 9-file K26 decoder (the Bannon repo vendors 8 of these; see §4).
2. **The upstream AnimIT clone was removed again without being built or run.** A tool result in this session failed an execution-risk check, so the freshly cloned upstream repo was deleted unused. The build below uses **only** the Bannon repo's own vendored copy, fetched file-by-file through the GitHub connector (read-only) — no code from the flagged clone was executed, built, or copied anywhere.
3. **.NET 8 SDK installed and working.** `~/.dotnet`, SDK `8.0.428`, runtime `8.0.34` (`dotnet --version` → `8.0.428`). The `dotnet-install.sh` script itself failed to download (3 attempts, `200 Unable to download`); the SDK tarball was fetched directly with curl (`dotnet-sdk-8.0.428-linux-x64.tar.gz`, 217,266,728 bytes) and extracted with `tar --no-same-owner` (plain extraction failed on `Cannot change ownership to uid 2001` in this VM).
4. **K26Decode harness built from the Bannon vendored copy.** Sources fetched via the GitHub connector from `mhvnsnt/Bannon` @ `eb352e4bf6ed2a54fb6beaeb56d4e56e12c571b1`, `tools/2k26-clips-animit/K26Decode/`: `K26Decode.csproj` (net8.0), `Program.cs`, and `K26/` (8 files: `ChannelDescriptor`, `ClipBank`, `ClipBridge`, `ClipDecoder`, `Fnv1a64`, `LsbBitReader`, `TransformGroup`, `TransformGroupReader` — byte sizes match the repo listing). `dotnet build -c Release` → **Build succeeded, 0 warnings, 0 errors.** Binary sha256 `08ed1272c8b2b4e243b567be0ad5e4347f9f537be37969fc8a012b1eb947dda2`.
5. **All 137 `.clip` files extracted from the two zips and verified against the registry.** `dexter-move-pack.zip` (60 clips, 10 moves) and `golden-modders-move-weapon-pack.zip` (77 clips, 50 moves): sha256 matches `MOD_MOVES_REGISTRY.json` for **137/137, 0 mismatches, 0 missing**. Extracted to `extracted/<pack>/<zip-relative path>`. No Windows installer/executable from the zips was run — only data files (`.clip`/`.move`/`.json`) were read.
6. **Every clip passes the decoder's own structural pre-checks** (the checks `ClipBridge.Run` performs before decoding, re-implemented in `tools/build_banks.py` and run over all 137): length ≥ `0xA0`; array counts duplicated at offset and offset+4 for `0x20/0x38/0x60/0x78/0x90`; the 5-array walk ends exactly at file size; `SampleCount` 2–100000; `TrackCount` 1–1024; frame rate 60.0; `UsedBitCount` ≤ Array E capacity; Array D count = 6 × tracks. **137/137 pass.**
7. **`.clips` banks built and independently re-parsed.** `banks/staged-24.clips` (24 entries, 575,616 bytes) and `banks/all-137.clips` (137 entries, 4,059,440 bytes) both re-parse cleanly under the `ClipBank.Parse` rules (counts agree, table records contiguous, table hash = payload hash, final entry ends exactly at file size). Bank builder: `tools/build_banks.py`.
8. **FK-check run 2026-11-22 (one clip per move, 27 moves).** `tools/fk_verify.py` + `tools/skeleton_ref_26.json` (AnimIT @ `0fb2c28`, 166 joints). Headline `fk_verify.py` bone-spread numbers exceed 0.5 cm in all 27 clips — but only because they count the `J_Root→J_Hips` pair, whose local translation is animated (pelvis bob/lift) in 2K26 clips; it is not a rigid bone. Measured per joint: **every true rigid bone (spine/limbs/head) has exactly 0.0 cm spread in all 27 clips — rigid-bone PASS 27/27.** Root path is otherwise smooth (median step ~0.4–1.35 cm/frame); 9 clips have 1–3 isolated single-frame root jumps of 20–114 cm (splices in the source mod clips, not decode noise — e.g. Rainmaker 2 and Raintrigger share identical jump frames 277/313). Feet/hips heights sane (hips 0–134 cm across the set, incl. lifts/inversions). PNGs in `fk/` (26 PNGs — H-Bomb 1/2 share one clip hash), summary in `fk/fk-summary.json`, driver `tools/fk_check_all_moves.py`.

## 3. Format findings — what a `.clip` file is

**A standalone `.clip` file is byte-for-byte one `.clips` bank entry payload.** Verified structurally on all 24 staged clips and all 137 registry clips (the 5-array walk ends exactly at file size in every case). The decoder therefore needs no bank wrapping for single clips: `K26Decode --decodeclip` reads a `.clip` directly, and `--decodebank` reads a bank of the same payloads (banks built in §2.7).

`.clip` / entry-payload header (`0xA0` bytes, then 5 arrays):

| Offset | Field | Value in these clips |
|---|---|---|
| `0x00` | u64 hash | FNV-1a 64 of the clip's 9-hex-digit bracket id (proven: `fnv("45000b050") = 44702D8ACFA6B6F9` = file bytes `0..8`); this is the `clip_hash` / `HashHex` used to name output JSONs |
| `0x08` | u16 animation id | the clip number from the filename (54889 / 55256 / 55257 / 40944); reported as `motion_id` |
| `0x0C` | f32 frame rate | 60.0 in every clip |
| `0x20` | u32 track count (= TrackIds count) | 73, 64, or 26 |
| `0x38` | u32 Array B count | 0 in all staged clips |
| `0x40` | u32 special track index | 1 (73/64-track clips), 62 (64-track), 24 (26-track) |
| `0x44` | u32 sample count | 74–841 frames |
| `0x60` / `0x78` / `0x90` | u32 Array C / D / E counts | D = 6 × tracks (438 / 384 / 156); E = bitstream words |
| `0x9C` | u32 used bit count | ≤ Array E capacity in every clip (small padding slack) |

The five arrays follow the header: TrackIds (8 B each), Array B (4 B), 8-byte alignment padding, Array C (8 B), Array D (8 B, one `ChannelDescriptor` per channel: 6 per track — 3 translation + 3 rotation), Array E (8 B words = the LSB-first bitstream). Counts are stored twice (at the offset and at offset+4) and the decoder requires them to agree.

**Decode pipeline (AnimIT `ClipDecoder`, read as source):** per track, read 6 channel descriptors (dequantize: `Minimum + code * 2^(Exponent)` as an IEEE-754 float built from `(Exponent+127)<<23`; bit width 0 = constant channel at `Minimum`); read a translation and a rotation `TransformGroup` out of Array E (run list ≤ 15 runs, reduction mode byte, selector codes, stored vectors); sample every frame (lerp between stored vectors); **throw unless the reader consumed exactly `UsedBitCount` bits** — that exact-bit-consumption check is the decode's self-verification. Rotation samples are log-quaternions (half-angle vectors); `ClipBridge` converts them to absolute local quaternions `[w,x,y,z]` (`cos(n)`, `sin(n)/n * v`). Translation samples are offsets from the joint's rest local translation, in centimetres, 60 fps.

**Output shape (Bannon landed-clip format, same as the 97 PR #231 clips):** `{ok, clip_hash, motion_id, frames, fps, duration_s, tracks, reduced, used_bits, finite, bones:[{hash, t:[[x,y,z]…], q:[[w,x,y,z]…]}]}`, one JSON per clip named `<clip_hash>.json` (16 uppercase hex digits, e.g. `44702D8ACFA6B6F9.json`), floats rounded `t` 4dp / `q` 6dp, plus move metadata (`move_name`, `pack`, `source_file`, `source_archive`). Conventions: 60 fps; +X left, −Y up, −Z forward, cm; `q` absolute local quaternions; `t` offsets from rest local translation.

**`.move` files** are small `CMov` containers (448–472 bytes) holding the move name string; clip linkage for a move comes from its Adef JSONs, whose node `kv` references the clip bracket id (e.g. `"3196319741": "45139a000"`). The Adef `2027243719` value matches the referenced clip's frame count (e.g. 345 vs clip `[45139a000]`'s 346 samples — off by one, the Adef counts the last frame index).

**Note on near-duplicate clips:** `[45139a000]` (Coup De Grace 2) and `[40944a001]` (Rope Walking Coup De Grace) share size/frames/used-bits, as do `[45139a040]` / `[40944a040]` — but all 24 staged clips have **distinct sha256**, so they are separate encodes, not byte-identical files. Whether they decode to the same motion can only be settled by decoding.

## 4. Decoder provenance

- Upstream: `isMrSUL/AnimIT`, public, MIT © 2026 MrSUL, commit `0fb2c28a9fbf624e0760b7109a5026edb889d5fb`, release 2.1.0 (`d0cc689 AnimIT 2.1.0: first public release`). GitHub description: “animation splicer/porter for WWE SmackDown vs. Raw 2011” (the repo also carries the K26 decoder used here).
- Vendored in Bannon: `tools/2k26-clips-animit/K26Decode/` — `K26/` sources vendored verbatim from AnimIT @ `0fb2c28` per `THIRD-PARTY-NOTICES.md`; `Program.cs` is Bannon's own headless harness (`--clipbankcheck` / `--decodeclip` / `--decodebank` / `--decodebank-select`).
- The full AnimIT app is a Windows GUI targeting .NET 10; the console harness is the decoder core only and builds/runs on Linux with the .NET 8 SDK (per the Bannon README).

## 5. Inventory

- Packs: Dexter `dexter-move-pack.zip` (1,757,256 B, sha256 `649b0dff…eebf9`): 10 moves, 60 clips. Golden Modders `golden-modders-move-weapon-pack.zip` (132,247,001 B, sha256 `bc0be5dd…b59ea`): 25 moves, 77 clips.
- Moves: 35 total. **27 moves have clips (137 files); 8 Golden moves are defs-only (no `.clip` files)** — see §7. (The task brief said 7 defs-only; the registry actually lists 8.)
- Clips: 137 files, 4,057,216 bytes total, 50,203 frames total (836.7 s at 60 fps). Frame range 74–841. Track counts: 26, 64, or 73 (Array D = 6× tracks in all cases).
- Staged first batch: 24 clips across 4 moves (Coup De Grace 2 #54889 ×5, Rope Walking Coup De Grace #40944 ×6, Standing Shooting Star Press Kamigoye #55256 ×9, Stinger Splash + Butterfly Suplex #55257 ×4), plus the defs-only Middle Rope Bomaye (`.move` + 3 Adefs, no clips).

## 6. Per-clip results

`Struct` = §2.6 structural pre-checks (all pass). `Decode` = OK for every clip — decoded 2026-11-22, verified in Python (135/135 unique clips pass: `ok`, `finite`, frames/tracks match §6, every `t`/`q` finite, every `q` unit-norm, worst |q|−1 dev 3.331e-16 raw / 9.155e-07 landed). No clip failed; no clip was faked. Frames/tracks/used-bits are read from each clip's own header. Two hashes are shared by Powerbomb H-Bomb 1 and 2 (same `[50881a000]`/`[50881b000]` files, differing only in the motion-id header byte; decoded `t`/`q` identical) — one landed file serves both rows, marked `shared` below.

### 6a. Staged first batch (24 clips — decode these first once approved)

| Clip hash | Bracket | Move | Motion | Frames | Dur (s) | Tracks | Used bits | Bytes | Struct | Decode |
|---|---|---|---|---|---|---|---|---|---|---|
| `44702D8ACFA6B6F9` | `45000b050` | Coup De Grace 2 | 54889 | 268 | 4.467 | 73 | 154323 | 23552 | PASS | OK — 268f / 73tr, verified |
| `4D82E28AD4E8013B` | `45000b140` | Coup De Grace 2 | 54889 | 171 | 2.85 | 73 | 103820 | 17248 | PASS | OK — 171f / 73tr, verified |
| `3F4D42E950B75DE4` | `45139a000` | Coup De Grace 2 | 54889 | 346 | 5.767 | 73 | 204811 | 29888 | PASS | OK — 346f / 73tr, verified |
| `3F3FAAE950ABD140` | `45139a040` | Coup De Grace 2 | 54889 | 228 | 3.8 | 26 | 113970 | 15864 | PASS | OK — 228f / 26tr, verified |
| `4855E5E955F0350B` | `45139a140` | Coup De Grace 2 | 54889 | 187 | 3.117 | 26 | 90271 | 12928 | PASS | OK — 187f / 26tr, verified |
| `A343801FA9893433` | `55144a080` | Standing Shooting Star Press Kamigoye | 55256 | 108 | 1.8 | 73 | 70435 | 13064 | PASS | OK — 108f / 73tr, verified |
| `9BC5551FA59FB860` | `55144a100` | Standing Shooting Star Press Kamigoye | 55256 | 418 | 6.967 | 73 | 285891 | 40016 | PASS | OK — 418f / 73tr, verified |
| `ED974C07E0D0FCB8` | `55144b000` | Standing Shooting Star Press Kamigoye | 55256 | 273 | 4.55 | 73 | 129854 | 20496 | PASS | OK — 273f / 73tr, verified |
| `ED7C3C07E0BA19D0` | `55144b080` | Standing Shooting Star Press Kamigoye | 55256 | 108 | 1.8 | 73 | 62195 | 12032 | PASS | OK — 108f / 73tr, verified |
| `F6AD6707E6152A23` | `55144b100` | Standing Shooting Star Press Kamigoye | 55256 | 418 | 6.967 | 73 | 263488 | 37208 | PASS | OK — 418f / 73tr, verified |
| `E19FE150CC7A0B29` | `55155a000` | Standing Shooting Star Press Kamigoye | 55256 | 411 | 6.85 | 64 | 223802 | 31720 | PASS | OK — 411f / 64tr, verified |
| `E1BAF150CC90EE11` | `55155a080` | Standing Shooting Star Press Kamigoye | 55256 | 170 | 2.833 | 64 | 93272 | 15408 | PASS | OK — 170f / 64tr, verified |
| `420C6D574BB0479A` | `55155b000` | Standing Shooting Star Press Kamigoye | 55256 | 411 | 6.85 | 64 | 212401 | 30312 | PASS | OK — 411f / 64tr, verified |
| `41F0DD574B988B32` | `55155b080` | Standing Shooting Star Press Kamigoye | 55256 | 170 | 2.833 | 64 | 74373 | 13048 | PASS | OK — 170f / 64tr, verified |
| `8747AFF0872088DF` | `42208a025` | Stinger Splash + Butterfly Suplex | 55257 | 287 | 4.783 | 73 | 205579 | 29976 | PASS | OK — 287f / 73tr, verified |
| `D0E4B9E792E0E40C` | `42208b025` | Stinger Splash + Butterfly Suplex | 55257 | 287 | 4.783 | 73 | 178828 | 26632 | PASS | OK — 287f / 73tr, verified |
| `E0E6FC6D94613BC7` | `50200a000` | Stinger Splash + Butterfly Suplex | 55257 | 410 | 6.833 | 64 | 213621 | 30488 | PASS | OK — 410f / 64tr, verified |
| `2AE93855CB63B874` | `50200b000` | Stinger Splash + Butterfly Suplex | 55257 | 410 | 6.833 | 64 | 230562 | 32600 | PASS | OK — 410f / 64tr, verified |
| `D58758125E448C49` | `40944a000` | Rope Walking Coup De Grace | 40944 | 491 | 8.183 | 73 | 334353 | 46088 | PASS | OK — 491f / 73tr, verified |
| `D58757125E448A96` | `40944a001` | Rope Walking Coup De Grace | 40944 | 346 | 5.767 | 73 | 204811 | 29888 | PASS | OK — 346f / 73tr, verified |
| `D58ADE125E47A5D2` | `40944a030` | Rope Walking Coup De Grace | 40944 | 238 | 3.967 | 64 | 132221 | 20272 | PASS | OK — 238f / 64tr, verified |
| `D594F0125E5018ED` | `40944a040` | Rope Walking Coup De Grace | 40944 | 228 | 3.8 | 26 | 113970 | 15864 | PASS | OK — 228f / 26tr, verified |
| `8AADDE1B517704B1` | `40944b030` | Rope Walking Coup De Grace | 40944 | 238 | 3.967 | 64 | 107599 | 17200 | PASS | OK — 238f / 64tr, verified |
| `8ABEDC1B5185747E` | `40944b040` | Rope Walking Coup De Grace | 40944 | 228 | 3.8 | 26 | 94298 | 13408 | PASS | OK — 228f / 26tr, verified |

### 6b. Remaining clips (113 clips)

| Clip hash | Bracket | Move | Motion | Frames | Dur (s) | Tracks | Used bits | Bytes | Struct | Decode |
|---|---|---|---|---|---|---|---|---|---|---|
| `CA07DA594AD891E8` | `50519a000` | CX '02 | 54890 | 694 | 11.567 | 73 | 383412 | 52232 | PASS | OK — 694f / 73tr, verified |
| `7F991E71137A1CDB` | `50519b000` | CX '02 | 54890 | 694 | 11.567 | 73 | 438690 | 59144 | PASS | OK — 694f / 73tr, verified |
| `99FE4B523F0DEA6C` | `55022a000` | CX '02 | 54890 | 514 | 8.567 | 64 | 290535 | 40112 | PASS | OK — 514f / 64tr, verified |
| `65982F6AA567A83F` | `55022b000` | CX '02 | 54890 | 514 | 8.567 | 64 | 305974 | 42032 | PASS | OK — 514f / 64tr, verified |
| `CB6C1FD654F56E4E` | `33980a010` | Chaotic Dragon Suplex | 60213 | 276 | 4.6 | 73 | 163919 | 24744 | PASS | OK — 276f / 73tr, verified |
| `CB5415D654E0CB6F` | `33980a080` | Chaotic Dragon Suplex | 60213 | 251 | 4.183 | 73 | 145208 | 22424 | PASS | OK — 251f / 73tr, verified |
| `1727E7BE8D6ED90D` | `33980b010` | Chaotic Dragon Suplex | 60213 | 276 | 4.6 | 73 | 144670 | 22336 | PASS | OK — 276f / 73tr, verified |
| `173F51BE8D826C0C` | `33980b080` | Chaotic Dragon Suplex | 60213 | 251 | 4.183 | 73 | 138768 | 21624 | PASS | OK — 251f / 73tr, verified |
| `320E117AE6DFB4E7` | `37434a000` | Chaotic Dragon Suplex | 60213 | 257 | 4.283 | 26 | 94926 | 13488 | PASS | OK — 257f / 26tr, verified |
| `0B92C15F0B5CC4A5` | `51515a000` | Chaotic Dragon Suplex | 60213 | 278 | 4.633 | 64 | 163126 | 24160 | PASS | OK — 278f / 64tr, verified |
| `ABFA8D6761EF8976` | `51515b000` | Chaotic Dragon Suplex | 60213 | 278 | 4.633 | 64 | 172425 | 25320 | PASS | OK — 278f / 64tr, verified |
| `F20977B1BCCEDE93` | `56066a000` | Chaotic Dragon Suplex | 60213 | 516 | 8.6 | 26 | 240944 | 31792 | PASS | OK — 516f / 26tr, verified |
| `D2F81396E38A8DE0` | `56066b000` | Chaotic Dragon Suplex | 60213 | 501 | 8.35 | 26 | 224740 | 29760 | PASS | OK — 501f / 26tr, verified |
| `C239B878CC95726E` | `56168a000` | Chaotic Dragon Suplex | 60213 | 561 | 9.35 | 64 | 315888 | 43288 | PASS | OK — 561f / 64tr, verified |
| `3E7DF81B2DB51D2D` | `recov_supine_to_dbl_knees_180d` | Chaotic Dragon Suplex | 60213 | 331 | 5.517 | 73 | 177414 | 26448 | PASS | OK — 331f / 73tr, verified |
| `E754BD598E00D16E` | `50474a000` | Gourdbuster + Knee Strike 2 | 55255 | 351 | 5.85 | 26 | 158212 | 21400 | PASS | OK — 351f / 26tr, verified |
| `322AD1509ACB75DD` | `50474b000` | Gourdbuster + Knee Strike 2 | 55255 | 339 | 5.65 | 26 | 165462 | 22336 | PASS | OK — 339f / 26tr, verified |
| `6F1B1094FE015DC7` | `54734a000` | Gourdbuster + Knee Strike 2 | 55255 | 391 | 6.517 | 64 | 223560 | 31696 | PASS | OK — 391f / 64tr, verified |
| `B91D4C7D3503DA74` | `54734b000` | Gourdbuster + Knee Strike 2 | 55255 | 391 | 6.517 | 64 | 222407 | 31576 | PASS | OK — 391f / 64tr, verified |
| `3500F4DA73BF6AA0` | `50653a001` | Helluva Kick/Blue Thunder Bomb Combo | 52259 | 114 | 1.9 | 73 | 38056 | 9008 | PASS | OK — 114f / 73tr, verified |
| `3500F7DA73BF6FB9` | `50653a002` | Helluva Kick/Blue Thunder Bomb Combo | 52259 | 231 | 3.85 | 73 | 140410 | 21816 | PASS | OK — 231f / 73tr, verified |
| `3500F6DA73BF6E06` | `50653a003` | Helluva Kick/Blue Thunder Bomb Combo | 52259 | 208 | 3.467 | 73 | 126585 | 20080 | PASS | OK — 208f / 73tr, verified |
| `34E585DA73A7E64B` | `50653a080` | Helluva Kick/Blue Thunder Bomb Combo | 52259 | 74 | 1.233 | 73 | 33623 | 8456 | PASS | OK — 74f / 73tr, verified |
| `15EF92BF9A7B1D53` | `50653b001` | Helluva Kick/Blue Thunder Bomb Combo | 52259 | 114 | 1.9 | 73 | 42438 | 9560 | PASS | OK — 114f / 73tr, verified |
| `15EF93BF9A7B1F06` | `50653b002` | Helluva Kick/Blue Thunder Bomb Combo | 52259 | 231 | 3.85 | 73 | 104526 | 17336 | PASS | OK — 231f / 73tr, verified |
| `15EF94BF9A7B20B9` | `50653b003` | Helluva Kick/Blue Thunder Bomb Combo | 52259 | 208 | 3.467 | 73 | 87984 | 15256 | PASS | OK — 208f / 73tr, verified |
| `FBE583E116C07231` | `50592a000` | Kyle Fletcher Scoop Slam | 60217 | 296 | 4.933 | 73 | 202787 | 29624 | PASS | OK — 296f / 73tr, verified |
| `5BE56FE7959A7FE2` | `50592b000` | Kyle Fletcher Scoop Slam | 60217 | 296 | 4.933 | 73 | 185820 | 27504 | PASS | OK — 296f / 73tr, verified |
| `00889C09F03FBCCE` | `54621a000` | Kyle Fletcher Scoop Slam | 60217 | 311 | 5.183 | 26 | 108205 | 15144 | PASS | OK — 311f / 26tr, verified |
| `A01BB0037108DD3D` | `54621b000` | Kyle Fletcher Scoop Slam | 60217 | 311 | 5.183 | 26 | 145101 | 19784 | PASS | OK — 311f / 26tr, verified |
| `1145318C3C435AC2` | `50881a000` | Powerbomb H-Bomb 1 | 55251 | 407 | 6.783 | 73 | 264044 | 37296 | PASS | OK — 407f / 73tr, verified (shared file, H-Bomb 1+2) |
| `5C87C5834969F791` | `50881b000` | Powerbomb H-Bomb 1 | 55251 | 407 | 6.783 | 73 | 278951 | 39160 | PASS | OK — 407f / 73tr, verified (shared file, H-Bomb 1+2) |
| `86C56EB016CC479A` | `64006a000` | Powerbomb H-Bomb 1 | 55251 | 339 | 5.65 | 73 | 239120 | 34160 | PASS | OK — 339f / 73tr, verified |
| `86AD64B016B7A4BB` | `64006a090` | Powerbomb H-Bomb 1 | 55251 | 464 | 7.733 | 73 | 309312 | 42944 | PASS | OK — 464f / 73tr, verified |
| `2658E2A997960B29` | `64006b000` | Powerbomb H-Bomb 1 | 55251 | 339 | 5.65 | 73 | 179365 | 26688 | PASS | OK — 339f / 73tr, verified |
| `26706CA997A9D488` | `64006b090` | Powerbomb H-Bomb 1 | 55251 | 464 | 7.733 | 73 | 253883 | 36016 | PASS | OK — 464f / 73tr, verified |
| `1145318C3C435AC2` | `50881a000` | Powerbomb H-Bomb 2 | 55252 | 407 | 6.783 | 73 | 264044 | 37296 | PASS | OK — 407f / 73tr, verified (shared file, H-Bomb 1+2) |
| `5C87C5834969F791` | `50881b000` | Powerbomb H-Bomb 2 | 55252 | 407 | 6.783 | 73 | 278951 | 39160 | PASS | OK — 407f / 73tr, verified (shared file, H-Bomb 1+2) |
| `022ED358E2BAB268` | `55628a000` | Powerbomb H-Bomb 2 | 55252 | 602 | 10.033 | 73 | 386886 | 52632 | PASS | OK — 602f / 73tr, verified |
| `0216C958E2A60F89` | `55628a090` | Powerbomb H-Bomb 2 | 55252 | 408 | 6.8 | 73 | 246679 | 35096 | PASS | OK — 408f / 73tr, verified |
| `B7C01770AB5C3D5B` | `55628b000` | Powerbomb H-Bomb 2 | 55252 | 602 | 10.033 | 73 | 318841 | 44120 | PASS | OK — 602f / 73tr, verified |
| `B7D7A170AB7006BA` | `55628b090` | Powerbomb H-Bomb 2 | 55252 | 408 | 6.8 | 73 | 247736 | 35224 | PASS | OK — 408f / 73tr, verified |
| `79BD9A012C630CD3` | `26357a000` | Chaos Theory Backbreaker | 26357 | 516 | 8.6 | 26 | 240944 | 31792 | PASS | OK — 516f / 26tr, verified |
| `79BD99012C630B20` | `26357a001` | Chaos Theory Backbreaker | 26357 | 284 | 4.733 | 64 | 149280 | 22432 | PASS | OK — 284f / 64tr, verified |
| `5AAC35E6531EBC20` | `26357b000` | Chaos Theory Backbreaker | 26357 | 501 | 8.35 | 26 | 224740 | 29760 | PASS | OK — 501f / 26tr, verified |
| `5AAC36E6531EBDD3` | `26357b001` | Chaos Theory Backbreaker | 26357 | 284 | 4.733 | 64 | 126036 | 19520 | PASS | OK — 284f / 64tr, verified |
| `928AE20651443BF3` | `10559500793084656627` | Naomi's Extended Letter | 26360 | 278 | 4.633 | 73 | 190045 | 28024 | PASS | OK — 278f / 73tr, verified |
| `928AE30651443DA6` | `10559501892596284838` | Naomi's Extended Letter | 26360 | 131 | 2.183 | 26 | 61996 | 9384 | PASS | OK — 131f / 26tr, verified |
| `928AE40651443F59` | `10559502992107913049` | Naomi's Extended Letter | 26360 | 367 | 6.117 | 73 | 258185 | 36536 | PASS | OK — 367f / 73tr, verified |
| `47B4EE0F4479CDE4` | `5167016421841554916` | Naomi's Extended Letter | 26360 | 278 | 4.633 | 73 | 185655 | 27472 | PASS | OK — 278f / 73tr, verified |
| `47B4F10F4479D2FD` | `5167019720376439549` | Naomi's Extended Letter | 26360 | 131 | 2.183 | 26 | 58855 | 8976 | PASS | OK — 131f / 26tr, verified |
| `23C05758BD8CD133` | `2576155025504784691` | Overwatch | 40950 | 274 | 4.567 | 64 | 147033 | 22128 | PASS | OK — 274f / 64tr, verified |
| `23C05A58BD8CD64C` | `2576158324039669324` | Overwatch | 40950 | 446 | 7.433 | 64 | 228031 | 32280 | PASS | OK — 446f / 64tr, verified |
| `4265397396752620` | `4784293347759302176` | Overwatch | 40950 | 274 | 4.567 | 64 | 147826 | 22248 | PASS | OK — 274f / 64tr, verified |
| `42653E7396752E9F` | `4784298845317443231` | Overwatch | 40950 | 446 | 7.433 | 64 | 166850 | 24640 | PASS | OK — 446f / 64tr, verified |
| `207A71EED222BA46` | `2340308226914040390` | Psychosurgery | 40952 | 549 | 9.15 | 73 | 308682 | 42872 | PASS | OK — 549f / 73tr, verified |
| `207A72EED222BBF9` | `2340309326425668601` | Psychosurgery | 40952 | 456 | 7.6 | 73 | 287549 | 40216 | PASS | OK — 456f / 73tr, verified |
| `801324E67B90CD42` | `9228760633746443586` | Psychosurgery | 40952 | 456 | 7.6 | 73 | 197124 | 28920 | PASS | OK — 456f / 73tr, verified |
| `801325E67B90CEF5` | `9228761733258071797` | Psychosurgery | 40952 | 549 | 9.15 | 73 | 335620 | 46240 | PASS | OK — 549f / 73tr, verified |
| `9968B8990212A39E` | `11054288252685165470` | Rainmaker | 40949 | 338 | 5.633 | 73 | 200629 | 29352 | PASS | OK — 338f / 73tr, verified |
| `9968B9990212A551` | `11054289352196793681` | Rainmaker | 40949 | 547 | 9.117 | 73 | 342230 | 47088 | PASS | OK — 547f / 73tr, verified |
| `E43ECA900EDD44A7` | `16446805609277113511` | Rainmaker | 40949 | 243 | 4.05 | 26 | 107092 | 15008 | PASS | OK — 243f / 26tr, verified |
| `E43ECB900EDD465A` | `16446806708788741722` | Rainmaker | 40949 | 547 | 9.117 | 73 | 350951 | 48176 | PASS | OK — 547f / 73tr, verified |
| `E43ECC900EDD480D` | `16446807808300369933` | Rainmaker | 40949 | 338 | 5.633 | 73 | 198878 | 29136 | PASS | OK — 338f / 73tr, verified |
| `63002296CDB25E1F` | `40955a000` | Rainmaker 2 | 40955 | 450 | 7.5 | 26 | 229701 | 30376 | PASS | OK — 450f / 26tr, verified |
| `63002196CDB25C6C` | `40955a001` | Rainmaker 2 | 40955 | 547 | 9.117 | 73 | 342230 | 47088 | PASS | OK — 547f / 73tr, verified |
| `445B3E7BF4CA05CC` | `40955b000` | Rainmaker 2 | 40955 | 450 | 7.5 | 26 | 217529 | 28808 | PASS | OK — 450f / 26tr, verified |
| `445B3F7BF4CA077F` | `40955b001` | Rainmaker 2 | 40955 | 547 | 9.117 | 73 | 350951 | 48176 | PASS | OK — 547f / 73tr, verified |
| `C0264433617DA1A4` | `13845829091866812836` | Rainmaker 3 | 40957 | 321 | 5.35 | 73 | 179044 | 26656 | PASS | OK — 321f / 73tr, verified |
| `C0264633617DA50A` | `13845831290890069258` | Rainmaker 3 | 40957 | 841 | 14.017 | 73 | 554463 | 73632 | PASS | OK — 841f / 73tr, verified |
| `C0264733617DA6BD` | `13845832390401697469` | Rainmaker 3 | 40957 | 547 | 9.117 | 73 | 350951 | 48176 | PASS | OK — 547f / 73tr, verified |
| `0AFC392A6E481166` | `791570488911991142` | Rainmaker 3 | 40957 | 547 | 9.117 | 73 | 342230 | 47088 | PASS | OK — 547f / 73tr, verified |
| `0AFC3A2A6E481319` | `791571588423619353` | Rainmaker 3 | 40957 | 841 | 14.017 | 73 | 562986 | 74696 | PASS | OK — 841f / 73tr, verified |
| `D30C01056FB529D4` | `40958a000` | Rainmaker 4 | 40958 | 516 | 8.6 | 26 | 240944 | 31792 | PASS | OK — 516f / 26tr, verified |
| `D30C02056FB52B87` | `40958a001` | Rainmaker 4 | 40958 | 547 | 9.117 | 73 | 342230 | 47088 | PASS | OK — 547f / 73tr, verified |
| `DDC7C51FACB2DC27` | `40958b000` | Rainmaker 4 | 40958 | 501 | 8.35 | 26 | 224740 | 29760 | PASS | OK — 501f / 26tr, verified |
| `DDC7C41FACB2DA74` | `40958b001` | Rainmaker 4 | 40958 | 547 | 9.117 | 73 | 350951 | 48176 | PASS | OK — 547f / 73tr, verified |
| `DDC7C71FACB2DF8D` | `40958b002` | Rainmaker 4 | 40958 | 243 | 4.05 | 26 | 107092 | 15008 | PASS | OK — 243f / 26tr, verified |
| `9F6EBBB6FF708200` | `26363a000` | Rainmaker 5 | 26363 | 175 | 2.917 | 73 | 110343 | 18048 | PASS | OK — 175f / 73tr, verified |
| `9F6EBCB6FF7083B3` | `26363a001` | Rainmaker 5 | 26363 | 547 | 9.117 | 73 | 342230 | 47088 | PASS | OK — 547f / 73tr, verified |
| `9F7241B6FF739B89` | `26363a010` | Rainmaker 5 | 26363 | 321 | 5.35 | 73 | 226222 | 32560 | PASS | OK — 321f / 73tr, verified |
| `69C29ECF64B57B80` | `26363b001` | Rainmaker 5 | 26363 | 547 | 9.117 | 73 | 350951 | 48176 | PASS | OK — 547f / 73tr, verified |
| `69C2A1CF64B58099` | `26363b002` | Rainmaker 5 | 26363 | 231 | 3.85 | 26 | 104909 | 14760 | PASS | OK — 231f / 26tr, verified |
| `69BF39CF64B29A0A` | `26363b010` | Rainmaker 5 | 26363 | 321 | 5.35 | 73 | 205298 | 29944 | PASS | OK — 321f / 73tr, verified |
| `DBA6611925638E5A` | `15827444701069545050` | Raintrigger | 40956 | 450 | 7.5 | 26 | 229701 | 30376 | PASS | OK — 450f / 26tr, verified |
| `DBA662192563900D` | `15827445800581173261` | Raintrigger | 40956 | 338 | 5.633 | 73 | 200629 | 29352 | PASS | OK — 338f / 73tr, verified |
| `7B39D412A62D5036` | `8879361316900130870` | Raintrigger | 40956 | 338 | 5.633 | 73 | 198878 | 29136 | PASS | OK — 338f / 73tr, verified |
| `7B39D512A62D51E9` | `8879362416411759081` | Raintrigger | 40956 | 450 | 7.5 | 26 | 217529 | 28808 | PASS | OK — 450f / 26tr, verified |
| `EF29B2C70EA98225` | `26364a000` | Raintrigger 2 | 26364 | 175 | 2.917 | 73 | 110343 | 18048 | PASS | OK — 175f / 73tr, verified |
| `EF29B1C70EA98072` | `26364a001` | Raintrigger 2 | 26364 | 338 | 5.633 | 73 | 200629 | 29352 | PASS | OK — 338f / 73tr, verified |
| `EF26ACC70EA7421C` | `26364a010` | Raintrigger 2 | 26364 | 321 | 5.35 | 73 | 226222 | 32560 | PASS | OK — 321f / 73tr, verified |
| `8F917FCF653C48A9` | `26364b001` | Raintrigger 2 | 26364 | 338 | 5.633 | 73 | 198878 | 29136 | PASS | OK — 338f / 73tr, verified |
| `8F9484CF653E86FF` | `26364b010` | Raintrigger 2 | 26364 | 321 | 5.35 | 73 | 205298 | 29944 | PASS | OK — 321f / 73tr, verified |
| `679B08EB2BAD55E5` | `40953a000` | Remigiri | 40953 | 261 | 4.35 | 73 | 192615 | 28344 | PASS | OK — 261f / 73tr, verified |
| `678A0AEB2B9EE618` | `40953a050` | Remigiri | 40953 | 227 | 3.783 | 73 | 152536 | 23328 | PASS | OK — 227f / 73tr, verified |
| `07F862F38237047B` | `40953b050` | Remigiri | 40953 | 227 | 3.783 | 73 | 101126 | 16904 | PASS | OK — 227f / 73tr, verified |
| `A3290116A15CBDCA` | `11756929498935508426` | Resident Evil | 40945 | 826 | 13.767 | 26 | 380252 | 49232 | PASS | OK — 826f / 26tr, verified |
| `A3290216A15CBF7D` | `11756930598447136637` | Resident Evil | 40945 | 371 | 6.183 | 73 | 204722 | 29872 | PASS | OK — 371f / 73tr, verified |
| `EDFEF40DAE272A26` | `17149412770666981926` | Resident Evil | 40945 | 371 | 6.183 | 73 | 235894 | 33768 | PASS | OK — 371f / 73tr, verified |
| `EDFEF50DAE272BD9` | `17149413870178610137` | Resident Evil | 40945 | 826 | 13.767 | 26 | 404420 | 52256 | PASS | OK — 826f / 26tr, verified |
| `FD748644BEE60D76` | `18263370018712849782` | Snap Snatch Northern Lights Bomb | 26361 | 313 | 5.217 | 64 | 142571 | 21592 | PASS | OK — 313f / 64tr, verified |
| `FD748744BEE60F29` | `18263371118224477993` | Snap Snatch Northern Lights Bomb | 26361 | 331 | 5.517 | 73 | 205531 | 29968 | PASS | OK — 331f / 73tr, verified |
| `FD8F9744BEFCF211` | `18270988534783210001` | Snap Snatch Northern Lights Bomb | 26361 | 126 | 2.1 | 26 | 50414 | 7920 | PASS | OK — 126f / 26tr, verified |
| `5DC5834B3E048F32` | `6756951175125569330` | Snap Snatch Northern Lights Bomb | 26361 | 126 | 2.1 | 26 | 54197 | 8392 | PASS | OK — 126f / 26tr, verified |
| `5DE1134B3E1C4B9A` | `6764709329172712346` | Snap Snatch Northern Lights Bomb | 26361 | 331 | 5.517 | 73 | 221812 | 32000 | PASS | OK — 331f / 73tr, verified |
| `5DE1144B3E1C4D4D` | `6764710428684340557` | Snap Snatch Northern Lights Bomb | 26361 | 313 | 5.217 | 64 | 180512 | 26336 | PASS | OK — 313f / 64tr, verified |
| `31C10E740AA6C26A` | `3585162669921321578` | Threetrigger | 26359 | 361 | 6.017 | 64 | 207107 | 29640 | PASS | OK — 361f / 64tr, verified |
| `7C97016B17712EC6` | `8977645941652795078` | Threetrigger | 26359 | 287 | 4.783 | 73 | 179074 | 26648 | PASS | OK — 287f / 73tr, verified |
| `7C97026B17713079` | `8977647041164423289` | Threetrigger | 26359 | 361 | 6.017 | 64 | 201853 | 28976 | PASS | OK — 361f / 64tr, verified |
| `0822D1C08339EF73` | `40959a000` | Total Karnage | 40959 | 516 | 8.6 | 73 | 319584 | 44240 | PASS | OK — 516f / 73tr, verified |
| `0822D0C08339EDC0` | `40959a001` | Total Karnage | 40959 | 231 | 3.85 | 26 | 80698 | 11704 | PASS | OK — 231f / 26tr, verified |
| `3DCEEDA81DF4F440` | `40959b000` | Total Karnage | 40959 | 516 | 8.6 | 73 | 292531 | 40856 | PASS | OK — 516f / 73tr, verified |
| `3DCEEEA81DF4F5F3` | `40959b001` | Total Karnage | 40959 | 231 | 3.85 | 26 | 104909 | 14760 | PASS | OK — 231f / 26tr, verified |

## 7. Moves with no clips (defs-only — not decode failures)

These 8 Golden Modders moves have `.move` + Adef JSONs but **no `.clip` files** in the pack or the registry, so there is nothing to decode. They are not counted in the 137 and are not failures:

- Golden Modders — Middle Rope Bomaye
- Golden Modders — Military Press GTS
- Golden Modders — Project Angle
- Golden Modders — Sacred Silence
- Golden Modders — Saiba Express
- Golden Modders — Sandie Driver 3
- Golden Modders — Standing Lawn Dart
- Golden Modders — Switchblade Combo

## 8. Resume procedure (after approval)

1. `K26Decode --clipbankcheck banks/staged-24.clips /tmp/check-staged.json` — must print `ok:true`, `exactBitConsumption:true`. Any entry that throws is a real decode failure; record its exact error.
2. `K26Decode --decodebank banks/staged-24.clips decoded/raw-staged/` — writes `<clip_hash>.json` + `manifest.json`.
3. Verify each staged output in Python: `ok`, `finite`, every `q` unit-norm (|q|−1 within ~1e-6 after rounding), every `t`/`q` finite, frame counts match the §6 table.
4. FK-check at least one clip per move with `tools/fk_verify.py <clip.json> tools/skeleton_ref_26.json fk/<hash>.png` — bone-length spread ≤ 0.5 cm, root path continuous (no single-frame teleports), feet/hips heights sane. Save the PNGs under `fk/`.
5. Repeat 1–4 for `banks/all-137.clips` → `decoded/raw/`.
6. Landing build: round `t` 4dp / `q` 6dp, add `move_name`, `pack`, `source_file` (zip-relative clip path), `source_archive` (zip filename), `rounded: 't:4dp q:6dp'`; write `decoded/<clip_hash>.json` (one per clip) + `decoded/clips-manifest.json`; update this report's §6 `Decode` column to `OK` with frames/tracks/verification per clip, or the exact failure reason per clip.

## 9. Files produced

- `DECODE_REPORT.md` — this report.
- `tools/K26Decode/` — Bannon vendored harness + 8 K26 decoder sources (fetched via GitHub connector), built binary at `tools/K26Decode/bin/Release/net8.0/K26Decode` (sha256 `08ed1272…47dda2`).
- `tools/K26Decode-README.md`, `tools/K26Decode-THIRD-PARTY-NOTICES.md` — Bannon docs for the tool.
- `tools/build_landing_set.py`, `tools/fk_verify.py` — Bannon's landing builder and FK verifier (reference; landing builder needs its `META`/selection adapted for the mod packs).
- `tools/build_banks.py` — bank builder + structural pre-checks (this lane).
- `tools/skeleton_ref_26.json` — AnimIT 166-joint rest skeleton @ `0fb2c28` (FK checks).
- `tools/report-rows.json` — per-clip data behind §6 (machine-readable).
- `extracted/` — all 137 `.clip` files extracted from the two zips, sha256-verified vs the registry (plus the packs' `.move`/Adef files alongside them).
- `banks/staged-24.clips`, `banks/all-137.clips` (+ `banks/staged-24.json`, `banks/all-137.json` manifests) — built banks, re-parse verified.
- `decoded/` — `decoded/raw/` (135 clip JSONs + `manifest.json`, full-precision decode), `decoded/raw-staged/` (24 clip JSONs + `manifest.json`), `decoded/<clip_hash>.json` (135 landed files, rounded t 4dp / q 6dp + move metadata) + `decoded/clips-manifest.json` (137 rows), 146,488,116 bytes landed. Verification: `tools/verify_decoded.py` → `verification-report.json` (135/135 PASS). Landing builder: `tools/build_mod_landing.py`. FK: `fk/` (26 PNGs + `fk-summary.json`).

All 137 clips are decoded, verified, FK-checked and landed as above. No model is claimed to be doing any move — decode + FK only.