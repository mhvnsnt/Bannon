# Bannon mod-move packs — decoded, wired, rendered, landed (PR #409)

**Owner approval:** "Yes I approve the run, get it all done" — plain-words approval in main chat 2026-11-22. No re-ask.

## Headline — honest first

**Decoded: ALL 137 clips (135 unique files). Wired into the moveset creator: 27/27 moves with clips assignable. Rendered + eye-checked: all 27 moves, 108 renders, 1280×720. Landed in repo: PR #409 (open, branch `muse/all-animations-mod-moves` → `muse/web-upgrade`).**

**NOT playable on the live build yet.** Only the chop (4662) is live in a match. No clip plays in a match: `toBannonClip()` still returns `retarget-pending`; the move-execution seam (PR #130) has no code on the branch; `BANNON_DIVING_FINISHERS`/`resolveFinisher` exist only in workspace files (0 hits in repo code); the brick was NOT spliced into `BANNON_v150.html` (8,038,516 B, too large for the connector; needs a real-checkout/VM lane); hosted build was unreachable from sandbox at landing time (HTTP 000, 30 s timeout), so no fresh `phone_play` census. Do not claim a move works in the game until a VM lane splices the brick, deploys, and verifies it live.

## 1. Decode — 137/137, zero failures

- Binary hash verified before running: `08ed1272c8b2b4e243b567be0ad5e4347f9f537be37969fc8a012b1eb947dda2` ✓
- Env note: `PATH="$HOME/.dotnet:$PATH"` alone was not enough — apphost failed ".NET location: Not found". Adding `DOTNET_ROOT="$HOME/.dotnet"` fixed it.
- Staged-24: `{"ok":true,"entries":24,"samples":6850,"exactBitConsumption":true}` → 24 decoded, 0 skipped.
- All-137: `{"ok":true,"entries":137,"samples":50203,"exactBitConsumption":true}` → 137 decoded, 0 skipped.
- No entry threw; no exact-bit-consumption failure. Read-only on clips.
- Python verification (`tools/verify_decoded.py` → `verification-report.json`): 135/135 unique clips PASS — every clip `ok`, `finite`, frames/tracks/motion/used-bits match DECODE_REPORT §6, every `t`/`q` finite, every `q` unit-norm, worst |q|−1 deviation **3.331e-16** (raw).
- Shared-hash nuance (not a failure): 2 hashes (`1145318C3C435AC2`, `5C87C5834969F791`) shared by Powerbomb H-Bomb 1 (motion 55251) and H-Bomb 2 (55252). Paired files differ only at byte 9 (motion-id header); H-Bomb 1 copies decoded separately with `--decodeclip` confirmed decoded `t`/`q` identical to bank output. One landed file serves both rows; manifest and §6 note this.
- FK checks (`tools/fk_check_all_moves.py` → `fk/fk-summary.json`, 26 PNGs under `fk/`): 27/27 moves rigid-bone PASS. Headline `fk_verify.py` spread exceeds 0.5 cm in all 27 clips, but only on `J_Root→J_Hips` — that pair's local translation is animated (pelvis bob/lift) in 2K26 clips, not a rigid bone. Every true rigid bone (spine/limbs/head) has exactly **0.0 cm** spread in all 27 clips. Root path otherwise smooth (median step ~0.4–1.35 cm/frame). 9 clips have 1–3 isolated single-frame root jumps of 20–114 cm — splices in the source mod clips, not decode noise (Rainmaker 2 and Raintrigger share identical jump frames 277/313). Feet/hips heights sane (hips 0–134 cm incl. lifts/inversions).
- Landing: `tools/build_mod_landing.py` (adapted; `build_landing_set.py` META/selection didn't fit). `decoded/` holds **135 `<clip_hash>.json`** (t 4dp / q 6dp, `move_name`, `pack`, `source_file`, `source_archive`, `rounded: 't:4dp q:6dp'`) + `decoded/clips-manifest.json` (137 rows), **146,488,116 B**. Re-verified landed files: metadata/frames/tracks correct, sizes match manifest, worst |q|−1 after rounding **9.155e-07**. 8 defs-only moves got no invented clips.
- DECODE_REPORT.md §6 Decode column now `OK` for all 137 rows, 0 "NOT RUN" remain.
- On-disk: `decoded/raw/` 136 files (135 clips + manifest), `decoded/raw-staged/` 25 files (24 + manifest), `decoded/` 136 files (135 landed + manifest).

## 2. Moveset creator wiring — 27 decoded assignable, 8 defs-only refused, 41/41 headless

- `MOVESET_CREATOR_MOVES.json`: 35 moves — **27 decoded / assignable** (11 finisher, 11 signature, 5 regular), 0 staged-undecoded, 0 in-hand-undecoded, **8 defs-only**. Decoded launch spots: standing 22, top_rope 3, corner 2. Verified vs manifest + disk, 0 errors: every decoded move's hash list matches manifest exactly, every primary clip exists, 137 rows accounted for, 135 unique files.
- Builder adapted, not just run: a dry run as-is would have regressed decoded count to 1 and silently dropped 5 enriched fields per move. New `--decoded-manifest=decoded/clips-manifest.json` mode populates full hash list/count/primary, failing closed if any hash file missing. Re-runs reproduce the file identically (verified by diff).
- `BANNON_MOVESET_CREATOR.html`: `assignMove` now checks decoded first — any undecoded move refused with "needs decode" whatever slot tried. `applyDecoded()` only accepts `decoded/<16-hex-hash>.json` paths, validates optional `hashes` list, refuses defs-only on bare path, records hashes/count/primary, recomputes COUNTS, re-renders. Finisher slot still starts EMPTY (null), `resolveFinisher` on empty refuses `fallback:'none'`, never a generic.
- Headless test `tools/moveset_creator_headless_test.js`: **41/41 pass, exit 0**, `node --check` clean. Assign decoded finisher Coup De Grace 2 → ok (`decoded/3F4D42E950B75DE4.json`); `resolveFinisher` at `top_rope` → ok, at `corner` → refuses. Refusals: Middle Rope Bomaye, Project Angle, Military Press GTS all "needs decode", slots unchanged.
- Defs-only (explicitly undecoded, no fake clips): Middle Rope Bomaye, Military Press GTS, Project Angle, Sacred Silence, Saiba Express, Sandie Driver 3, Standing Lawn Dart, Switchblade Combo.
- Owner flags (low-confidence, name-only inferences): low confidence (9) — CX '02, Naomi's Extended Letter, Overwatch, Remigiri, Resident Evil, Threetrigger (decoded) + Project Angle, Sacred Silence, Saiba Express (defs-only). Medium (12) incl. Sandie Driver 3 "Owner to confirm finisher vs regular." Standing Shooting Star Press Kamigoye: name says "Standing" but launch recorded `top_rope` (attacker starts standing, press launches off top rope) — worth an owner eyeball.

## 3. Demo / playable proof — all 27 moves rendered + eye-checked, with limits

- Full write-up: `bannon-modded-move-packs/RENDER_REPORT.md` (336 lines, §§0–7).
- Renders: `bannon-modded-move-packs/renders/` — **108 PNGs, 1280×720**, plus 29 contact sheets (27 one-per-move + 2 CDG2 hero sheets).
- **All 27 moves eye-checked PASS** (no pretzel/explosion in any frame; every move has at least one clean frame with both figures visible and sane).
- Interactive demo: banner "27/27 moves decoded and playable (135 clip files in decoded/)", 27 move rows, **27/27 Play buttons enabled, 0 disabled**. Clicking Play (CX '02) updates banner to exact playing clip + receiver. Caveat: headless screenshots of interactive page timed out twice (continuous rAF loop under SwiftShader); DOM state is the proof. No live-browser click-through was done.
- Clip-identity correction (task brief was wrong): brief's "45139a000, 345f, hash 3F3FAAE950ABD140" mixes two clips. Rendered attacker is bracket `45139a000`, hash **`3F4D42E950B75DE4`, 346f, 73 tracks**; brief's hash is the 26-track `[45139a040]` variant (228f). Receiver: `44702D8ACFA6B6F9` `[45000b050]`, 268f.
- **Coup De Grace 2 proven as crouch → top-rope climb → mid-air diving-stomp shape on Finn Bálor 2019 with Big Cass falling and lying flat — but the stomp does NOT land on Cass**, because spliced mod clips never coincide in space. CDG2 root jumps 69 cm @f174 and 95 cm @f224, ends 4.2 m away in −Z and 133 cm below the mat. No faithful render can show the stomp landing from raw clips alone — adef slot transforms are the missing piece.
- Other measured findings: Helluva Kick decoded attacker clip is ground-only all 114 frames (FK hips 0.12–0.17 m) — kick/bomb impact not in that clip; renders faithful to file. ~10 frames across 7 moves have a figure partly/fully out of frame (spliced root travel). Powerbomb H-Bomb 1/2 share one clip hash (identical renders). 9 moves have no paired receiver clip and Cass correctly holds labelled bind pose. Models untextured white in all renders (GLBs carry 0 textures — the files, not the renderer).
- Shared-file collision — reconciliation owed: a sibling render lane overwrote demo.html v2 with v3 at 2026-11-23 00:42:13 UTC mid-batch. v3 is built on v2 (same retarget, pairing, banner honesty) and improves: pelvis-delta `vector` fix making Cass's pants render correctly (supersedes hide fallback — eye-checked, no fin) and matched a/b pairs for Kamigoye/Stinger. 108 renders are a mixed set — **75 under v2 (pants hidden), 33 under v3 (pants shown)**; per-file version in RENDER_REPORT §6. v3 retarget re-verified: Finn f207 bone positions match independent Python FK to **0.000 m on all 11 joints**. A third lane ("bannon-big-batch", server :8931) also appeared at 01:05 UTC. Sibling's :8765 server dead ~01:05 UTC; :8791 was returning 200 at last check.
- Open: paired placement (adef slot transforms); textures; durable Cass pants re-skin (runtime fix works); 8 defs-only moves cannot be rendered.

## 4. Repo landing — PR #409, open

- **PR #409** — https://github.com/mhvnsnt/Bannon/pull/409 — "Land all mod-pack decoded clips — 135 AnimIT K26 JSONs (Coup De Grace 2 resolvable)", open, not a draft. Branch `muse/all-animations-mod-moves` → base `muse/web-upgrade`, head `bcec45338a4815f4d44556309e7ecc1fb2887216`. Verified by read-back.
- 41 commits, no force, no main push. CHECKPOINT first (`d104d034`), clips in small snapshots, then registry + deploy lists + brick.
- Files landed (verified on branch by read-back):
  - 135 decoded clip JSONs in `assets/moves/2k26/clips-animit/` (0 missing; dir = 234 entries = 97 stock + 135 new + manifest + pre-existing `decode-report.json`). Blob-SHA checked byte-for-byte for Coup De Grace 2 `3F4D42E950B75DE4.json` and manifest.
  - Merged `clips-manifest.json`: 234 rows / 232 files / 207.5 MiB (97 stock + 137 mod rows; zero hash overlap with stock).
  - `tools/2k26-clips-animit/MOD_MOVES_REGISTRY.json` (35 moves / 137 clips).
  - **Both deploy lists:** `assets/moves/2k26/clips-animit` added to `WHOLE_DIRS` in `tools/hosting/build_deploy_tree.py`, and a gzipped (`.jgz`) block in `scripts/bundle_apk_assets.cjs` (dry-run: 135 new files 139.7 MB → 20.9 MB, 15%). Dir was in-repo but in neither deploy list before this PR.
  - Clips brick `tools/bricks-2k26/BANNON_CLIPS2K26.html` v1.0.0 → v1.1.0 (header only: 97 → 234 rows).
  - Coup De Grace 2: `45139a000` is the source `.clip` filename suffix, not a landed file — decoded file is `3F4D42E950B75DE4.json` (motion 54889, 346f / 73 tracks / 5.767 s). All 5 CDG2 clips landed; resolvable via `clipsForMotion(54889)` / `clipByHash(...)` once manifest ships.
- Auth/route: `gh auth status` → not logged in; `git ls-remote` → fatal no username; SSH → connection reset via proxy. No gh config, no local checkout in sandbox. Landing went through GitHub MCP connector (as `mhvnsnt`), each write approved. MCP endpoint rejects bodies above ~5 MB (HTTP 413) despite documented 16 MiB — 4.33 MiB raw succeeded, 5.64 MiB failed, so 135 clips went up in 37 snapshots ≤4.3 MiB.
- Premise corrections: `muse/web-upgrade` head is `6acbbaa1` (merge #398), not `39413de` (merge #391, now an ancestor); PR #130 open, "M5: move-execution seam", stacked on #117; branch did not exist before this lane.
- Workspace artifacts: `bannon-modded-move-packs/landing/` — `stage/`, `PR_BODY_FINAL.md`, `push-log.txt` (37 land SHAs), etc.

## 5. What is still NOT playable, and what unblocks it

1. **Seam + retarget:** PR #130 code / `BANNON_DIVING_FINISHERS` must land before Coup De Grace 2 can be wired as a playable top-rope finisher; retarget (FK + rotation-frame) is the blocker for any clip playing in a match. `toBannonClip()` still returns `retarget-pending`.
2. **Brick splice + deploy:** VM lane with a real checkout must splice `BANNON_CLIPS2K26` v1.1.0 into `BANNON_v150.html` (append-bricks path — `append_bricks.py` doesn't exist under that name; family is `tools/bricks-2k26/append_bricks_*.py`) and verify the deployed build serves the new manifest + `3F4D42E950B75DE4.json`; re-run `phone_play` census against the reachable host. Hosted build was HTTP 000 from sandbox at landing time.
3. **Paired placement:** adef slot transforms needed for attacker/receiver to coincide in space (CDG2 stomp landing, etc.).
4. **Merge:** PR #409 is open, not merged — owner merge decision under standing instruction (already-approved work, no re-review needed) applies, but merge itself has not happened.

## Files

- `bannon-modded-move-packs/DECODE_REPORT.md` — §6 all OK
- `bannon-modded-move-packs/decoded/` — 135 landed clips + `clips-manifest.json`
- `bannon-modded-move-packs/decoded/raw/` + `decoded/raw-staged/` — raw decoder output
- `bannon-modded-move-packs/verification-report.json`, `tools/verify_decoded.py`, `tools/build_mod_landing.py`, `tools/fk_check_all_moves.py`, `fk/` (26 PNGs + summary)
- `bannon-modded-move-packs/MOVESET_CREATOR_MOVES.json`, `BANNON_MOVESET_CREATOR.html`, `build_moveset_creator_moves.py`, `tools/moveset_creator_headless_test.js` (41/41)
- `bannon-modded-move-packs/demo.html` (v3), `renders/` (108 PNGs), `renders/sheets/` (29), `RENDER_REPORT.md`
- `bannon-modded-move-packs/landing/` — PR #409 staging, PR body, push log
- This record: `bannon-modded-move-packs-decoded.md`
