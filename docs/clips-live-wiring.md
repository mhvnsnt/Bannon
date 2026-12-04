# Bannon — Fill gaps: clips + live wiring (lane record)

- Date: 2026-11-22
- Owner direction (2026-11-22): get all the animations and clips wired up, literally everything, fill in all the not-live and gap stuff and get it live.
- Worked from: `~/workspace/bannon-diving-finishers.md`, `~/workspace/bannon-diving-finishers-clips.md`, `~/workspace/bannon-comebacks-multiman-caveats.md`, plus the two draft-brick dirs `~/workspace/bannon-wiring-diving-finishers/` and `~/workspace/bannon-comebacks-multiman/`.
- **Honest headline: NOTHING new is decoded, nothing is live.** What this lane did is (a) stage all 24 in-hand clips verbatim with a measured clip map, (b) write the clip resolver + `playMatch` tick hook + one wired move as a tested draft brick, and (c) record exactly what blocks decode and landing. Do not present any of this as playable.

## 0. What was delivered (files in `~/workspace/bannon-fill-gaps/`)

| File | What it is | Check |
|---|---|---|
| `clips/` (50 files, 1.9 MB) + `clips/CLIP_MAP.json` | The 4 mod-pack moves staged verbatim: 24 `.clip`, 4 `.move`, 22 Adef JSONs, per-file bytes/sha256/header track counts/Adef values/payload-identity groups | Extracted from the two zips in `~/workspace/bannon-mods/`; hashes recorded |
| `BANNON_FILL_GAPS_WIRING.html` | Draft brick: clip resolver, `playMatch` tick hook, Coup De Grace wiring, 8-family gap registry | `node --check` clean; harness 19/19 PASS |
| `_harness/fillgaps_harness.js` (+ extracted `fillgaps_wiring.js`) | Headless harness for the brick | 19/19 PASS, exit 0 |
| `CHECKPOINT.md` | VM landing checklist (branch, deploy lists, append, phone_play census) | Draft prep only |
| `clips-live-wiring.md` | This record | — |

## 1. Clips — what was found in the files (measured, not decoded)

### 1a. The 4 moves, 24 clips, 22 unique payloads

| Move | Source | `.clip` files | `.move` | Adefs | Status |
|---|---|---|---|---|---|
| Coup De Grace 2 — top-rope double foot stomp | Dexter pack, clip #54889 | 5 | `Coup_de_Grâce_2.move` (464 B) | 5 | In hand, **undecoded** |
| Rope Walk Coup De Grace — top-rope walk + stomp | Golden pack, clip #40944 | 6 | `Rope_Walking_Coup_De_Grace.move` (472 B) | 6 | In hand, **undecoded** |
| Standing Shooting Star Kamigoye — standing-launch Shooting Star Press variant | Dexter pack, clip #55256 | 9 | 464 B | 6 | In hand, **undecoded**, 1 Adef clip missing (see §1c) |
| Stinger Splash – Butterfly Suplex — corner splash + suplex | Dexter pack, clip #55257 | 4 | 464 B | 5 | In hand, **undecoded**, 1 Adef clip missing (see §1c) |

Header facts (read from the files themselves, my own parse — no decoder involved): every `.clip` has u32@8 = the move number (40944 / 54889 / 55256 / 55257), u32@12 = constant `0x42700000`, u32@32 == u32@36 = track count — 26, 64, or 73, matching the landed-clip doc (26-track core, 64-track +fingers, 73-track +9 more). Track counts per clip are in `CLIP_MAP.json`. `.move` files start with `CMov`.

Adef node values (opaque key `2027243719`, recorded as `adefFrames` — read as a frame count, **hypothesis, decode confirms it**; key `429398639` recorded as `adefValue`, meaning unknown):

| Clip hash | Adef frames | Adef value | Tracks | File |
|---|---|---|---|---|
| 45139a000 | 345 | 158.0 (Dexter) / 157.0 (Golden) | 73 | [45139a000] / [40944a001] |
| 45139a040 | 227 | 0.0 | 26 | [45139a040] / [40944a040] |
| 45139a140 | 186 | 0.0 | 26 | [45139a140] |
| 45000b050 | 267 | 5.0 | 73 | [45000b050] |
| 45000b140 | 170 | 0.0 | 73 | [45000b140] |
| 61000a000 | 200 | 35.0 | 73 | [40944a000] (by elimination, §1b) |
| 45139a030 / 45139b030 | 237 / 237 | 0.0 / 0.0 | 64 | [40944a030] / [40944b030] |
| 45139b040 | 227 | 0.0 | 26 | [40944b040] |
| 55144b000 | 272 | 0.0 | 73 | [55144b000] |
| 55155a000 / 55155b000 | 410 / 410 | 71.0 / 71.0 | 64 | [55155a000] / [55155b000] |
| 55155a080 / 55155b080 | 169 / 169 | 0.0 / 0.0 | 64 | [55155a080] / [55155b080] |
| 42208a025 / 42208b025 | 286 / 286 | 3.0 / 3.0 | 73 | [42208a025] / [42208b025] |
| 50200a000 / 50200b000 | 409 / 409 | 151.0 / 151.0 | 64 | [50200a000] / [50200b000] |

Note the warning in the `adefValue` column: the same clip 45139a000 reads 158.0 in the Dexter Adef and 157.0 in the Golden Adef, so that value is NOT a stable per-clip constant. Do not treat it as an impact frame until the decode proves what it is.

### 1b. Two proven payload identities + one deduction

Payload = file bytes from offset 16 (header carries only the move number). Comparing payload sha256:

- `[40944a001]` (Golden) **is byte-identical in payload to** `[45139a000]` (Dexter).
- `[40944a040]` (Golden) **is byte-identical in payload to** `[45139a040]` (Dexter).
- Therefore the Golden Rope Walk **reuses the Dexter Coup De Grace clips** — same animation, different move-number header. 24 files = 22 unique payloads.
- By elimination, Golden file `[40944a000]` (46,088 B, 73 tracks) is the rope-walk segment clip **61000a000** (Adef 200f): it is the only Adef clip with no same-suffix file, and the only file with no Adef clip once the two payload identities are accounted for. Recorded as a deduction in `CLIP_MAP.json` (`mappingNote`), not as a proven fact — the decode's frame count (200f expected) will confirm or refute it.

### 1c. Move-assembly completeness — two clips missing from the packs

- **Coup De Grace 2 (54889): 5/5 complete.** Every Adef clip has its file.
- **Rope Walk (40944): 6/6 complete** (via the §1b mapping).
- **Standing Shooting Star (55256): MISSING clip `55144a000`** (Adef `55256_0_0_0.json`, 272f) — no `.clip` file in the pack. It also ships **4 orphan files with no Adef** (`55144a080`, `55144a100`, `55144b080`, `55144b100`). The move cannot be fully assembled from the pack alone.
- **Stinger Splash (55257): MISSING clip `42208a000`** (Adef `55257_0_0_0.json`, 374f) — no `.clip` file in the pack. That is plausibly the Stinger Splash segment itself. Recover from the 2K26 banks (clip-name search) or the move ships without that segment.
- Roles (attacker vs receiver) are **UNVERIFIED for every clip**. The a/b variant suffix correlates with the Adef `_0`/`_1` slot, but the standing rule applies: tell them apart by FK (receiver hips lifted/inverted), never by name. The resolver requires an FK role before any clip plays.

### 1d. What was NOT decoded, and exactly why

**0 of 24 clips decoded.** The task said "decode the two Coup De Grace sets first with the already-vendored AnimIT K26 decoder if possible in workspace" — it is **not possible in this workspace**:

1. The decoder is vendored in the **repo only** (`tools/2k26-clips-animit/`, .NET harness). No copy exists anywhere in the workspace (verified by search).
2. There is **no .NET runtime in this sandbox** (`dotnet: command not found`), so the repo's harness could not run here even if the code were present.
3. A fetch of the upstream AnimIT repo (public, MIT) in this sandbox **failed an execution-risk check**; the clone was removed without being run, built, imported, or copied anywhere. No decoder code was reproduced or ported. **Do not re-attempt that fetch from this sandbox** — decode on the VM, where the vendored decoder already lives.
4. No `gh` auth and no clone of the private repo from this sandbox, so the 97 landed clip JSONs and the bank manifests could not be read here either — the 2K26 bank clip-name search could not be run from this workspace (same limitation as the prior lanes).

**Decode step (VM-only, exact):** on the VM, run the repo's `tools/2k26-clips-animit/` decoder (the `pull-animit-*.sh` path or its single-clip equivalent) over `~/workspace/bannon-fill-gaps/clips/` (staged verbatim, hashes in `CLIP_MAP.json`), with decode proof per clip (exact bit consumption, finite samples — AnimIT standard 124/124 as for the 97), then FK-assign attacker/receiver roles, then land per-clip JSON as `<clip_hash>.json` in `assets/moves/2k26/clips-animit/` alongside the 97, and refresh `clips-manifest.json`. The resolver in the new brick validates the decode at intake: frames must match the Adef value, tracks must match the header count, role must be FK-assigned, bit consumption must be exact — any mismatch refuses the clip.

## 2. What was wired (draft, tested, not live)

### 2a. New draft brick: `BANNON_FILL_GAPS_WIRING.html`

Pure logic, no DOM/THREE/Rapier, dependency-injected like the bricks it wires. `node --check` clean; headless harness **19/19 PASS** (`_harness/fillgaps_harness.js`, exit 0). The harness caught and fixed one real bug: decode state initially mutated the shared clip registry, so a "fresh" resolver saw another resolver's decode — decode state is now per-resolver, the registry holds measured facts only.

| Piece | What it does | Gate |
|---|---|---|
| `createClipResolver()` | move + spot → decoded clip JSON. `registerDecoded()` requires exact-bit-consumption proof + frame/track match vs Adef/header + FK-assigned role + JSON hash filename. `resolve()` refuses until all of that is present — never a procedural pose, never a generic dive | Decode (VM) + FK |
| `wireCoupDeGrace(resolver, diving)` | **The one wired move:** Coup De Grace, archetype `super_stomp` (the diving brick's existing slot, `clipId:null` today), spots `top_rope` + `turnbuckle`, finisher slot `coup_de_grace`, attacker clip candidate `45139a000` (345f, 73 tracks, file `[45139a000]`). Hands the decoded clip to the diving brick via `applyDecodedClips({super_stomp: <hash>})` once decoded | Decode + PR #130 |
| `createPlayMatchHook(deps)` | **The live `playMatch` tick hook (draft).** Per tick: (a) comebacks `matchTick` — clock, comeback cooldowns/payoffs, momentum decay, Rumble/Chamber/WarGames entry queue; (b) comeback beats from `ctx.comebackInputs` (no input = no beat, never auto-pass; any other active fighter may interrupt); (c) finisher triggers in the diving brick's call order — `resolveFinisher` → `selectTarget` → `tableBreakCheck` → resolver → `playClip` → `impact` → `afterDiveWinCheck`; ANY refusal holds the trigger (hold/prompt/cancel, never generic); (d) pin breakups by any third party + run-in checks routed into the comebacks brick. Any missing dep degrades to a refusal, never to silent generic play | Append + engine call site (VM) |
| `GAP_REGISTRY` (8 families) | Every remaining clip family with source + status + exact next step (§4) | — |
| `status(resolver)` | Honest counts: staged 24, decoded per-resolver (0 without a resolver), live `false`, blockers listed | — |

Harness coverage (19 checks): resolver refuses undecoded; `registerDecoded` refuses without bit proof / on frame mismatch (344 vs Adef 345) / on track mismatch (64 vs header 73) / without FK check; accepts correct proof (attacker 45139a000, 345f/73 tracks, impact 158); paired resolve refuses with no decoded receiver, passes once a receiver (45139a040, 227f/26 tracks) registers; `wireCoupDeGrace` refuses pre-decode (`gate:'decode'`) and wires draft post-decode; tick hook pre-decode plays nothing, post-decode plays once with pin prompt, and holds when the diving brick is missing; gap registry covers all 8 families; status honest.

### 2b. How the draft bricks connect now (still draft)

- Diving brick (`BANNON_DIVING_FINISHERS`): `resolveFinisher(attacker, spotId)` already takes `attacker.finisherClipId`; the new brick's `wireCoupDeGrace` fills the `super_stomp` archetype clip via `applyDecodedClips` once decoded. Its `PENDING_2K26.clipIds` is the slot the decode clears. The tick hook calls it in its documented order (`resolveFinisher → selectTarget → tableBreakCheck → impact → afterDiveWinCheck`).
- Comebacks brick (`BANNON_COMEBACKS_MULTIMAN`): the tick hook drives its `matchTick` (entry queue = Rumble/Chamber/WarGames entries), `comebackBeat`, `pinBreakup`, `runInCheck`/`createRunInPool`. It requires `BANNON_MATCH_ENGINES` at load — landing order matters (see §5).
- Gameplay-systems brick (`BANNON_GAMEPLAY_SYSTEMS`): not yet called per-tick by the hook — its state machines (chain, working hold, submission, pin, crawl, carry, drag) are pure logic with no clip behind them yet; they are consumers of the §4 clip search, not drivers of this tick. No fake wiring was added.
- Match-types brick (`BANNON_MATCHTYPES_MODES`): same — Buried Alive / Scramble / Slobber Knocker / Create-A-Finisher etc. are designed, not tick-driven, until their clips and the `MatchCreatorTables.jsfb` values land.

## 3. Live vs draft vs blocked

| Item | Status |
|---|---|
| Chop clip 4662 + stance (frame 0 of chop) via `BANNON_K26` AUTO, PR #353 merged | **LIVE** (unchanged — the only live clip) |
| 2K26 ring kit, PR #351 | **LIVE** (unchanged) |
| Other 96 landed clips (powerbombs/suplexes/clotheslines/chokeslams/reversals/breakers/entrance) | Decoded + landed in repo, **NOT LIVE** — no AUTO wiring, no move-execution wiring |
| 150 baked STUDIO clips, PR #352 | **NOT LIVE** — open PR, data half only |
| Coup De Grace 2 (54889) + Rope Walk (40944) + SSS (55256) + Stinger (55257) | Staged in workspace, **0/24 decoded**, **NOT LIVE** |
| Diving-finisher brick, comebacks/multi-man bricks, gameplay-systems brick, match-types brick | **DRAFT** in workspace, `node --check` clean, headless-tested, not appended, not merged |
| Fill-gaps wiring brick (resolver + tick hook + Coup De Grace wiring) | **DRAFT** in workspace, 19/19 harness, not appended, not merged |
| Any diving finisher, comeback, multi-man match, Rumble/Chamber/WarGames entry, paired double-team, run-in, chain/hold/sub/pin/crawl/carry/weapon-grapple clip in a live match | **NOT LIVE — none of it** |

## 4. Clip gaps — full table (what is still missing, and the next step for each)

| Gap | Source in hand? | Status | Next step |
|---|---|---|---|
| Coup De Grace sets (11 files, 2 moves) | Yes, staged | Undecoded | VM decode (§1d), then FK roles, then `wireCoupDeGrace` |
| Standing Shooting Star #55256 (9 files) | Yes, staged; missing clip 55144a000 | Undecoded + 1 clip missing | VM decode; recover 55144a000 from 2K26 banks |
| Stinger Splash #55257 (4 files) | Yes, staged; missing clip 42208a000 | Undecoded + 1 clip missing | VM decode; recover 42208a000 from 2K26 banks |
| Middle Rope Bomaye | **No `.clip` files** — `.move` + defs only (Golden pack) | Missing clip | Bank search for `Bomaye*` / `MiddleRope*`; do not count defs as a clip |
| VPW2 dives (Frog Splash 0x2FED, Shooting Star 0x2FE3, Moonsault 0x2FDE, Superplex 0x2C25 + 20 top-rope variants, springboard 0x30D9–0x30E2, plancha/tope 0x308A–0x309F) | Names + IDs only (`editmoveid.s`); clips as NPY in repo pipeline | **Blocked on PR #128** (open, Mars reviews) | After #128 merges: NPY → Bannon clip conversion (1,101 used clips), retarget VPW2 skeleton → Bannon rig, use verified receiver clips. Do not start before the merge |
| Ladder / cage-top / cell-top / Chamber-pod launch finishers (Swanton, Frog Splash, Super Stomp, RKO off ladder; through-table; Break-Out; Pod People; Coast to Coast) | None anywhere | Missing clip | Bank name search on repo/VM (4,829 records): `Ladder*`, `Cage*`, `Cell*`, `Chamber*`, `OMG*`, `Dive*`, `Superplex*`, `Bridge*`, `Swanton*`, `Frog*`, `Springboard*`, `Turnbuckle*`, `TopRope*`, `RKO*`, `Splash*`, `Stomp*`; decode hits with `pull-animit-*.sh` |
| Rumble / Chamber / WarGames entry clips (timed entries, pod doors, cage entries, over-the-top eliminations) | None; interval values refused pending decode | Missing clip + missing values | Bank search `Rumble*`, `Chamber*`, `WarGames*`, `Entry*`, `Pod*`; decode `MatchCreatorTables.jsfb` (73,280 B, Tier 0, Batch A1) for EntranceInterval / TeamAdvantage / LMS count first |
| J_Opponent paired clips (Double Finisher, Triple Powerbomb, Corner Stampede, paired Ladder Finisher, superplex pairs) | Receiver variants inside the 4,829 bank records | Missing wiring | After Coup De Grace pair decodes: FK roles, align per frame by attacker J_Opponent track (J_Dock / J_anim_origin contract), engine timing from clip impact frame; verify in side-by-side viewer (PR #147) — Bannon side must play full-length |
| Run-in / ref clips (run-in sprint, ref ejection, ref bump/down, manager distraction) | None | Missing clip | Bank search `Ref*`, `Manager*`, `RunIn*`; ref state machine (C02) is the build-first dependency |
| Chain / lockup, working-hold, submission-hold, pin-cover, crawl-to-ropes, carry (4 positions), drag, chair/weapon-grapple clips (incl. Conchairto) | None as clips; state machines exist as pure logic in the gameplay-systems brick | Missing clip | Bank search `Chain*`, `Hold*`, `Sub*`, `Pin*`, `Crawl*`, `Carry*`, `Drag*`, `Weapon*`, `Chair*`, `Grapple*`; submission gap (no `poseHold`/`poseSub`) and dive gap (`poseDive` procedural, Frog Splash data-only) still block full paired coverage |
| Idle / walk / run loops + strike/slam library (HANDOFF_CURRENT_WORK owed (a)) | In the 4,829-clip bank, undecoded | Missing clip | First decode batch after the Coup De Grace set: idle/walk/run first, then strikes |

## 5. Landing — what still needs to happen before any of this is live (VM-only)

Exact steps are in `CHECKPOINT.md` in this directory. Summary:

1. **Decode (VM):** 24 staged clips → `<clip_hash>.json` in `assets/moves/2k26/clips-animit/` + `clips-manifest.json` refresh. FK roles. Recover the 2 missing Adef clips from the banks.
2. **Bank search (VM):** run the clip-name search where the manifests live; decode hits.
3. **Seam (VM):** PR #130 must merge (stacked on #117, Mars reviews) — until then decoded clips can play, not fight. PR #128 must merge before VPW2 conversion. PR #147 viewer is the gate for paired moves.
4. **Decodes (VM):** `MatchCreatorTables.jsfb` (Batch A1, Tier 0) for entry intervals, table-break threshold, pin window.
5. **Branch + PR (VM — blocked here):** `gh` is not logged in in this sandbox and the private repo cannot be cloned from here, so no branch or PR was created in this lane. Proposed branch `muse/fill-gaps-clips-live-wiring` vs `muse/web-upgrade` (head `eb352e4` at draft time — re-verify). Add-only, no force pushes, never direct to main.
6. **Append (VM):** `tools/bricks-2k26/append_bricks.py` (+ modes/creation variants as applicable) for the fill-gaps brick, in the same PR as or after the diving-finisher + comebacks/multi-man bricks (this brick requires both at load).
7. **Deploy lists (VM):** add `assets/moves/2k26/clips-animit` to **BOTH** `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` and `scripts/bundle_apk_assets.cjs` — verify it is already there (the 97 landed clips use it); confirm, do not assume, or the clips 404 on phone/APK while passing locally.
8. **Live proof (VM/browser):** Coup De Grace off the top rope in a live match on the hosted build, then Fatal 4-Way with comeback + pin breakup, then 8-way, then 30-man Rumble. Then a fresh `phone_play` census + `report.json`.
9. **Clip-count discrepancy (unresolved, do not cite either number in a PR until confirmed on the VM):** the task brief says "97/99 clips"; memory says 97 landed (26 motions, 71.1 MB, 169 decoded). Same discrepancy was already flagged in the comebacks `CHECKPOINT.md`.

Phone/PWA notes: this brick adds 0 tris (pure logic). Its dependencies do — no new GLBs land in this lane, so no new tri budget is consumed here; Chamber/cell/cage GLBs must still be decimated before phone wiring, like weapons 0046/4412. Do not mark phone-ready until the census passes with the geometry loaded. Rapier 0.14.0 pinned (do not bump).

## 6. Unverified — do not present as fact

- Adef key `2027243719` values are frame counts (hypothesis; decode confirms).
- Adef key `429398639` values are of unknown meaning (158.0 vs 157.0 for the same clip across the two moves rules out a stable per-clip constant; not an impact frame until proven).
- Golden `[40944a000]` is clip `61000a000` (deduction by elimination; decode's frame count decides it).
- Which variant (a/b) is attacker vs receiver for any clip (FK decides after decode).
- Whether any dive/ladder/cage/cell/chamber clip sits among the 97 landed clips or the 4,829 bank records (the bank search has never been run; the workspace only quotes a partial motion list).
- PR states beyond what workspace docs record: #130 open/stacked on #117, #128 open, #147 open, #352 open (data half), #353 merged (chop), #231 merged (97 landed). Re-verify on the VM before citing in a PR — states may have moved since 2026-11-22.
