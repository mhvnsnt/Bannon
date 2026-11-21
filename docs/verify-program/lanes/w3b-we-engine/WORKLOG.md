# W3b worklog (2026-11-19)

## Decompile
- DLL on the Oracle VM: `/data/alt-sources/wrestling-empire/Wrestling.Empire.v1.77/game/Wrestling Empire_Data/Managed/Assembly-CSharp.dll` (2,884,096 B, v1.7.7).
- `ilspycmd` was NOT installed: `dotnet tool install -g ilspycmd` → v8.2.0.7535. Needs .NET 6 but the VM has only .NET 8.0.34 — works with `DOTNET_ROLL_FORWARD=LatestMajor`.
- Full decompile to `/tmp/we-decompile/full` (6.1 MB, 85 files), tarred (920,684 B), scp'd back through the tunnel to `decompile/`. Tar chown errors (uid 1001, non-root) — all files extracted fine.
- Targets: `DFOGOCNBECG.cs` 92,013 lines / 2,573,653 B; `NEGAFEHECNL.cs` 35,595 lines / 1,170,197 B.
- Inventories: `decompile/dfogo_methods.txt` (379 methods), `decompile/neg_methods.txt` (63), `decompile/dfogo_logs.txt` (277 Debug.Log), `decompile/neg_logs.txt` (31).
- Move names extracted programmatically from `MBLIOKEDHHB.cs`: `we_move_names.json` (387 moves, ids 208–1366) + `we_move_ranges.json` (42 entries).

## Analysis
- Deep-read both classes + `FFCEGMEAIBP` (rules/finish), `NJBJIIIACEP` (actors), `IMNHOCBFGHJ` (news + post-show results), `MBLIOKEDHHB` (move DB), `World` (draw), `Atlas`, `Character(s)`, `NAEEIFNFBBO` (random helper).
- Corrected the brief's "match engine" label: DFOGOCNBECG = per-wrestler in-ring engine; NEGAFEHECNL = promo/meeting/dialogue engine.
- Verified the exact sim finish gates in `FFCEGMEAIBP.OLHNDCHLPMH` (pin needs fall type 1–2, sub needs ≥2 — fall type 0 rejects both; finish 4 always rejected; KO needs stoppage > 0; escape needs outside > 2; DQ needs DQ mode ≠ 0; furniture needs stoppage < 0) and the full sim order (score → length → winner/loser → finish → falls).
- Verified the normalizer (`MFIOAPKFAEF`), attendance gain (`ALHAKGBJIAA`), down-time (`ADIJDEJIPKO`), same-side (`NEMJMNEGAAH`), legal-man (`KGELHDKDHFM`), and result text (`CIIDDMMENME`) from the source.
- Headline finding: the seize rule in `IMNHOCBFGHJ.LEHPBNDOJAP` — fans ARE the record, no separate record array, no adjacency test in the seize check.

## Git setup
- Fetched `muse/w3-mdickie-ue` into `~/workspace/grok-declined-items/Bannon` (shallow + blob:none); head `af9ce75`.
- Worktree `bannon/` on new branch `muse/w3b-we-match-engine` (the `worktree add` backgrounded; the trailing sparse-checkout tail was SIGTERM'd later but the worktree was already usable and verified — all reads/builds ran from it).
- Sparse patterns show 308 files as deleted — artifacts, NOT real deletions. All commits via the Git Data API per the NO-SPARSE-COMMIT LAW.

## Code
- `native/include/bannon_we_match.h` (new) + `native/include/bannon_we_promo.h` (new) — W3's header-only + injected-RNG style, explicit rolls for testability.
- `native/include/bannon_atlas.h` — seize correction (record field removed), `atlasAiExpand`, `atlasSeizeCourtCaseDenominator`, `atlasBestAttendanceSeed`, `atlasAiInvasionRumor`.
- `native/tests/test_we_match.cpp` (new, 133 checks) + `test_atlas.cpp` rewritten seize tests + AI-expansion tests (48 checks). `native/CMakeLists.txt` 20 → 21 targets.
- `assets/data/we/moves.json` (387 moves + 42 ranges, generated from the decompile extracts).
- UE: new `UBannonWeMatchRules` (47 UFUNCTIONs, all implemented); `BannonMatchManager` owns one per match; `BannonAIBrain` +3 decisions; `BannonPromotionManager` corrected seize + invasion roll + AI expansion + best/worst attendance + court-case hook.
- Docs: `docs/WE_MATCH_ENGINE.md` (new, 13 sections); `docs/MDICKIE_UE_MAP.md` §1 + §9.

## Verification
- `ctest 21/21 pass` (cmake 3.28.3 / g++ 13.3.0, `/tmp/bannon-build`). One build fix along the way: `<cstdio>` include for `std::snprintf` in the new match header.
- UE sanity: brace/paren/bracket balance on all 8 touched UE files; all UFUNCTIONs implemented (checked by script — no UE toolchain).
- gitleaks 8.21.2 (downloaded from GitHub releases — no binary was installed): clean on the 17 changed files; 81 findings in pre-existing files (e.g. `index.html`) not touched by this lane.
- Test-expectation fixes during the write: count-out tick math, strike special 1070–1071, loser-pick momentum on eliminated actors, invasion meeting-roll fallthrough (roll 1–2 non-foreign returns 0, not 1449).

## Push + PR
- `w3b_push_api.py` (adapted from W3's script): base `muse/w3-mdickie-ue` resolved via API to `af9ce75290cddb881807efb5cc72709cfbf5abaa` (unchanged since lane start); one commit `4e62ba21b1f315f885cb03f1a9de7f9253e71296`; branch `muse/w3b-we-match-engine` created; verified by re-fetching the branch tree — all 17 files match blob SHAs (9622 → 9629 files, 799 → 800 dirs).
- PR #140 opened via API: https://github.com/mhvnsnt/Bannon/pull/140 (head `muse/w3b-we-match-engine` @ `4e62ba21`, base `muse/w3-mdickie-ue`). NOT merged.
