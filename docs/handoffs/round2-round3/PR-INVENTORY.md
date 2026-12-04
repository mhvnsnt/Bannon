# PR Inventory — Land-Everything, Arcade Half (rounds 2 + 3)

**Written:** 2026-11-24 ~17:00 EST. States verified via the GitHub API at
~17:00 EST Nov 24 (not from stale logs). Companion to `ROUND-3-INDEX.md`.

## Summary

| Bucket | PRs | Files |
|---|---|---:|
| Bannon, merged (arcade base — coordinator) | 17 | 19,531 |
| Bannon, merged (web-upgrade base — sweep) | 7 | 7,606 |
| Bannon, OPEN + mergeable (web-upgrade base — handed to sweep) | 10 | 8,664 |
| Bannon, OPEN, mergeable=false (#166 — decision item) | 1 | 20,571 (live diff) |
| western-heart, merged | 5 | 93,839 |
| money-machine-hq, merged (not arcade scope; merged during the program) | 1 | 2 |

Heads at verification: Bannon main `9ebfa7b3c5`, web-upgrade `d572784cff`,
arcade `ba29a16a30`; western-heart main `9872b4715a`.

## Bannon — MERGED, base `muse/wrestling-arcade` (coordinator merges)

All verified blob-SHA-complete before merging; failing checks a subset of the
base head's pre-existing failures (coverage rule — see `DECISIONS.md`).

| PR | What | Files | Branch | Head | Merged (UTC) | Merge commit |
|---|---|---:|---|---|---|---|
| #399 | Lane C VM-sweep evidence | 20 | (pre-existing) | `c469f4ea36` | 2026-11-23T16:13:08Z | `9dbca781b1` |
| #229 | Creator v8 layout | 6 | (pre-existing) | `4726ee3a64` | 2026-11-23T16:15:03Z | `5be20e52c6` |
| #496 | Handoff records (push-record-359) | 12 | `muse/land-handoffs-r2` | `0aa7faf418` | 2026-11-23T17:53:05Z | `91df67d142` |
| #499 | G1 creator app | 342 | `muse/landing-r2-creator-app` | `fb09f4f864` | 2026-11-23T19:29:30Z | `64286ab0d9` |
| #500 | G2 variants/run4 | 465 | `muse/landing-r2-variants` | `fc0edb7840` | 2026-11-23T19:30:32Z | `c84ae2063c` |
| #503 | G3 KoC2 renders | 2,946 | `muse/landing-r2-koc2` | `f00061b694` | 2026-11-23T19:32:35Z | `695868bd7f` |
| #508 | Games D (PS2 player) | 2 | `muse/land-games-d-r2` | `0544518953` | 2026-11-23T22:38:43Z | `177078e1b8` |
| #520 | Preview clips bank | 4,831 | `muse/preview-clips-bank` | `78a9880e15` | 2026-11-24T01:13:32Z | `03343de2e1` |
| #525 | G4 VPW2 renders | 9,933 | `muse/landing-r2-vpw2` | `167f9d262f` | 2026-11-24T04:03:13Z | `d7c859c657` |
| #526 | Fight/move v13 | 3 | `muse/land-fightmove-v13-r3` | `b1b729d23f` | 2026-11-24T04:06:04Z | `2ab266b466` |
| #527 | Fight/move v14 | 3 | `muse/land-fightmove-v14-r3` | `97a510a218` | 2026-11-24T04:08:18Z | `14f9b18a7e` |
| #532 | VM remainder | 158 | `muse/land-vm-remainder-r3` | `8e865f3d11` | 2026-11-24T04:36:43Z | `5a614e0df5` |
| #533 | Hidden H1 (sweep-staging) | 30 | `muse/land-hidden-sweep-r3` | `778cb366a6` | 2026-11-24T04:40:25Z | `d9a4359c23` |
| #538 | Images (arcade) | 70 | `muse/land-images-round3-arcade` | `a97c5061e1` | 2026-11-24T05:22:42Z | `cced49ccbe` |
| #541 | Spaces (SP-1 + H2) | 325 | `muse/land-spaces-r3` | `f342356afb` | 2026-11-24T05:24:47Z | `d2f127dca6` |
| #544 | PC-4 preview-clips tools | 380 | `muse/land-preview-clips-tools-r3` | `6aa5396364` | 2026-11-24T05:37:57Z | `4c182554f5` |
| #556 | PS2-REC | 5 | `muse/land-ps2rec-r3` | `c66a74fc19` | 2026-11-24T07:50:41Z | `ba29a16a30` |

## Bannon — MERGED, base `muse/web-upgrade` (sweep merges)

| PR | What | Files | Branch | Head | Merged (UTC) | Merge commit |
|---|---|---:|---|---|---|---|
| #490 | Gallery | 150 | `muse/land-gallery-round2-2026-11-23` | `67073e9948` | 2026-11-23T20:28:34Z | `c4020d5484` |
| #491 | Animation evidence | 793 | `muse/land-anim-round2-2026-11-23` | `9471140904` | 2026-11-23T20:29:15Z | `076c06d2ce` |
| #493 | Hunts | 316 | `muse/land-hunts-r2` | `085f39e3d3` | 2026-11-23T20:29:56Z | `5e0cf42604` |
| #495 | Reports | 360 | `muse/land-reports-r2` | `24f25914aa` | 2026-11-23T20:30:36Z | `da51ad1e80` |
| #507 | Moves-grok | 2,007 | `muse/land-moves-grok-r2` | `1c3b334db5` | 2026-11-23T21:41:35Z | `dae9692e0c` |
| #509 | Games C (2K26) | 280 | `muse/land-games-c-r2` | `fd3fd5b5c6` | 2026-11-23T21:42:13Z | `e0a0b69df7` |
| #515 | Games A (moveside+godwithin) | 3,700 | `muse/land-games-a-r2` | `e7e649dd74` | 2026-11-24T03:15:27Z | `f2d424fdaf` |

## Bannon — OPEN + mergeable, base `muse/web-upgrade` (handed to sweep)

All 10 verified open + mergeable + not drafts at ~17:00 EST Nov 24. The sweep
owns merging these; the arcade coordinator never self-merges web-upgrade PRs.
Merge-order notes are in the PR bodies.

| PR | What | Files | Branch | Head | Order note |
|---|---|---:|---|---|---|
| #528 | Mechanics spec | 1 | `muse/land-mechanics-spec-r3` | `23628e8472` | — |
| #529 | Retarget-4022 (delivery #1) | 4 | `muse/land-retarget-4022-r3` | `f1c46493d6` | Superseded by #573 (subset, byte-identical); merging both is harmless. |
| #535 | Arena rebrand + brand kit | 53 | `muse/land-arena-rebrand-r3` | `6a81e563ab` | Merge BEFORE #567. |
| #539 | Images (web-upgrade) | 35 | `muse/land-images-round3-webup` | `9b0ac4cb7a` | — |
| #545 | Fight-move evidence (FM-1+MS-1) | 39 | `muse/land-fightmove-evidence-r3` | `82adc7970b` | The 2 top-level snapshot docs are live program docs; the final version lands at completion. |
| #553 | Port #538 images | 70 | `muse/port-538-images-webup` | `8abeec53d4` | — |
| #555 | Port #541 spaces | 325 | `muse/port-541-spaces-webup` | `22cfeb0387` | — |
| #567 | Brand-kit round 2 | 31 | `muse/land-brandkit-round2-r3` | `211b0fb357` | Merge AFTER #535; on `INDEX.md` conflict take this version. |
| #571 | Lane A conversion (7,458 clips) | 7,461 | `muse/land-conversion-7458-r3` | `60a2942399` | Merge FIRST of the fight/move pair (B2 follows). `changed_files` reads 0 — GitHub quirk on very large PRs; subtree verify (7,461/7,461) is authoritative. |
| #573 | B2 retarget batch (232 + Mixamo) | 645 | `muse/land-retarget-batch-r3` | `c053073a84` | Merge AFTER #571; on selection-file conflict take this version. |

## Bannon — OPEN, decision item

| PR | What | State |
|---|---|---|
| #166 | `muse/wrestling-arcade` → `main` (the vehicle carrying ALL round-2/3 arcade merges to main) | OPEN, not a draft, `mergeable=false` (`dirty`). Live diff vs true merge-base `e8ba2804ca`: 20,571 files / 2,380 MB; ONE conflict (`docs/evidence/vm-sweep-2026-11-22-round2/README.md`, union resolution). **Merge LAST, awaiting parent go-ahead — DO NOT ACT.** See `OPEN-QUESTIONS.md`. Head tracks arcade (`ba29a16a30`). |

Other pre-existing PRs noted during the program (not arcade-landing scope):
#382 DRAFT (do not merge); #198 standing SKIP; #237 + #123 both MERGED by
sweep 2026-11-23 22:00/22:01 UTC; #479 merged by sweep 5 (16:17:50Z);
#428/#430/#431 merged overnight (03:57/04:03/04:05 UTC, sweep 4).

## western-heart — MERGED, base `main` (coordinator merges)

All needed the 6-section instruction-gate PR body (see `DECISIONS.md`).

| PR | What | Files | Branch | Head | Merged (UTC) | Merge commit |
|---|---|---:|---|---|---|---|
| #1814 | KoC2 raw archive | 44,191 | `muse/koc2-raw` | `95bce452` | 2026-11-23T17:08:18Z | `46794ba994` |
| #1854 | Games B (KoC2 english) | 780 | `muse/land-games-b-r2` | `92a31a7271` | 2026-11-23T22:41:26Z | `ebfd81e13f` |
| #1855 | PC-3 urban-reign | 1,695 | `muse/land-urban-reign-r3` | `290628bda9` | 2026-11-24T06:05:12Z | `a130bdf460` |
| #1857 | PC-1 converted/ master bank | 19,999 | `muse/land-converted-r3` | `a0099f0865` | 2026-11-24T11:19:06Z | `a1f53dc625` |
| #1858 | PC-2 aki-n64 | 27,174 | `muse/land-aki-n64-r3` | `0ffd447627` | 2026-11-24T18:22:25Z | `9872b4715a` |

Notes: #1814's merge call returned HTTP 502 but the merge RAN ANYWAY
(verified before any retry). #1814 + #1854 both needed the instruction-gate
body fix (PR body lacked the 6 sections; #1814's Proof path fix took a second
round). #1857/#1858 PR-create POSTs 502'd but the PRs had been created
(recovered via head query, no duplicates).

## money-machine-hq — MERGED (not arcade-landing scope)

| PR | What | Files | Merged (UTC) | Merge commit |
|---|---|---:|---|---|
| #36 | Top-10 money-software guide + README | 2 | 2026-11-23T16:45:19Z | `d1f73668c2` |

Due diligence: the 4 failing checks fail identically on ALL 10 recent mmhq
PRs incl. 7 already-merged — repo-wide breakage, not the PR. Verified on
main: guide sha `adb3e3dec4`, 22,511 B (byte-identical to local).

## This handoff-docs PR

| Item | Detail |
|---|---|
| PR | Bannon **#574** — OPEN (https://github.com/mhvnsnt/Bannon/pull/574; created 2026-11-24 ~17:15 EST) |
| Base | `muse/wrestling-arcade` |
| Branch | `muse/land-handoffs-round3` (off arcade head `ba29a16a30`) |
| Head at creation | `eaf4cfa71acdb713fb96b951f31349c37ac2b5cb` (commit 1 of 2; the fix-up commit fills in this section with the PR number) |
| Files | 34 (6 docs + 5 Drive manifests + 23 Drive-evidence files) |
| Merge | **DO NOT MERGE — the coordinator merges arcade PRs after verifying.** |
