# W1 Fixes — Bannon verify-and-complete, phase 2 lane W1

**Date:** 2026-11-19 · **Lane:** W1 (fixes + PRs) · **Status:** all 11 tasks complete
**Rule followed throughout:** branches + PRs only, **no merges to main** (Mars reviews first).
No UE compilation (no toolchain in the sandbox). No Grok Bot branches touched.

## PR summary (all mergeable: true, verified live 2026-11-19)

| PR | Repo | Branch | Base | Head | Change |
|----|------|--------|------|------|--------|
| [#110](https://github.com/mhvnsnt/Bannon/pull/110) | Bannon | `muse/owner-source-integration` | main | `e94c98b5` | Rebase + fixes, 8 files, +5,450/−0 |
| [#111](https://github.com/mhvnsnt/Bannon/pull/111) | Bannon | `muse/owner-multisource` | main | `9030aeff` | Multisource index fixes, 5 files, +18,316/−0 |
| [#112](https://github.com/mhvnsnt/Bannon/pull/112) | Bannon | `muse/owner-arena-suite` | main | `0fc956b4` | Arena suite fixes, 7 files, +3,088/−0 |
| [#114](https://github.com/mhvnsnt/Bannon/pull/114) | Bannon | `muse/w1-mdickie-doc-fixes` | main | `edd796b2` | MDickie doc fixes, 2 files, +26/−22 |
| [#115](https://github.com/mhvnsnt/Bannon/pull/115) | Bannon | `muse/w1-carry-firemans-slot` | main | `ac307b4f` | carry_firemans slot bug, 2 files, +29/−5 |
| [#116](https://github.com/mhvnsnt/Bannon/pull/116) | Bannon | `muse/w1-wireup-count-fixes` | `wwe2k-wireup` | `6c8ed302` | 2K19 app ID + clip-map count, 3 files, +4/−4 |
| [#1769](https://github.com/mhvnsnt/western-heart/pull/1769) | western-heart | `muse/jp-sourcing` | main | `362766a0` | VPW2 teardown, 28,326 files, +1,457,965/−0 |
| [#1770](https://github.com/mhvnsnt/western-heart/pull/1770) | western-heart | `muse/koc2` | main | `629f9551` | KoC2 teardown (rebased), 306 files, +199,655/−0 |

`mergeable_state` is `unstable` (Bannon) / `blocked` (western-heart) on all of them — that is
CI/branch-protection status, not a conflict. `mergeable` is `true` on every PR.

---

## Task 1 — Rebase PR #110, resolve the HANDOFF conflict

**Branch:** `muse/owner-source-integration` · **PR:** [#110](https://github.com/mhvnsnt/Bannon/pull/110)
**Commits:** `bf50581a` → `4d359055` → `e94c98b5` (force-pushed `0df8e2b` → `e94c98b`)

- Original structure: base `55758c12` → `75d3260` (Lane D, 6 jp-sourcing docs) → `a989110`
  (merge) → `0df8e2b5` (handoff + log entry). Rebased flat onto current main `e3f2d4b0`
  (merge commit dropped, standard rebase outcome).
- `docs/HANDOFF_CURRENT_WORK.md` resolved by keeping **both** appended sections: main's
  30 lines (incl. the sourcing-rule section) + the branch's 19-line append = 49 lines
  (resolved blob `69653d95`). Verified main's file is base + 3-line sourcing-rule section
  and the branch's is base + 19-line log entry.
- C3 (`e94c98b5`) also carries W1 fixes on the rebased branch (see tasks 4, 6, 7).
- **Verification:** diff main..C2 = 8 files, +5,434/−0, identical to the original PR diff.
  PR now `mergeable: true`. The resolved file on the branch was fetched live and contains
  both sections (sourcing rule at line 28, integration log at line 32).
- **Method note:** `git merge-tree --write-tree --merge-base <commit>` in git 2.43 returned
  a WRONG tree (branch side's tree + one file change, missing all main content). Plain
  `git merge-tree --write-tree <branch1> <branch2>` returned the correct merge. Always
  diff-verify merge-tree output before committing.

## Task 2 — 2K19 Steam app ID 846350 → 817130

**Two places, two PRs:**

1. `docs/arenas/ARENA_SUITE_GAP_MAP.md` §4.1 + G5 — commit `0fc956b4` on
   `muse/owner-arena-suite`, **PR [#112](https://github.com/mhvnsnt/Bannon/pull/112)**.
2. `assets/reference/wwe2k19/README.md` — commit `6c8ed302` on new branch
   `muse/w1-wireup-count-fixes`, **PR [#116](https://github.com/mhvnsnt/Bannon/pull/116)**
   (base `wwe2k-wireup`, where the file lives).

**Verification:** the Steam API says 846350 is *The Path of Motus Soundtrack*; 817130 is
WWE 2K19 (depot 817131). The same branch's own `PULL.md` and `WWE2K19-BLOCKED.md` already
say 817130, so the README was the only wrong file in that directory (checked all 7 docs
in `assets/reference/wwe2k19/`).

## Task 3 — WMXIX shared-pool paths — NO FIX NEEDED

**Audit claim did not match the live file.** The index at PR #111 head already cites the
correct repo-root paths at line 553: `moveset-library/movesets/WMXIX-MOVES.json` and
`moveset-library/animations/WMXIX-CLIP-INDEX.json`. Both were verified to exist on
western-heart main (blobs `1ba3ac6d`, `f6987e77`). The only `teardown/wmxix/` paths in the
index are `caw-parts` (2×) and `wrestlers` (1×), both correct. The string
`teardown/wmxix/moveset-library` appears nowhere. No fix was fabricated.

## Task 4 — "101 pairs" → 98 per-wrestler pairs + 3 edit-mode pairs

**Two places:**

1. `VPW2-MOVESET-LAYER.md` in PR #110's docs — commit `e94c98b5`,
   **PR [#110](https://github.com/mhvnsnt/Bannon/pull/110)**.
2. `teardown/virtual-pro-wrestling-2/FILE-TABLE-CATALOGUE.md` line 189 (western-heart,
   `muse/jp-sourcing`) — commit `4a044370`, **PR [#1769](https://github.com/mhvnsnt/western-heart/pull/1769)**.
   New wording: "98 per-wrestler params/moveset file pairs (0x0281+) + 3 edit-mode pairs
   (Wrestling/Combo/Shoot, fids 0x0345–0x034A), 98/130 wrestlers linked by ID4".

**Verification:** the manifest itself lists 98 pairs; fids 0x0345–0x034A are the three
edit-mode pairs.

## Task 5 — MDickie docs: Fire Pro path + stale unity_extract.py warning

**Branch:** `muse/w1-mdickie-doc-fixes` @ `edd796b2` (off main `e3f2d4b0`) ·
**PR:** [#114](https://github.com/mhvnsnt/Bannon/pull/114)

- `docs/MDICKIE_UE_MAP.md` §6.3: `teardown/fire-pro-wrestling-world/` →
  `teardown/firepro/` (the old path 404s; the correct path lists files including
  `Cpu_Fight.cs`, `Dialog_CpuLogic.cs`, `AIOpt_*` — verified live).
- `docs/MDICKIE_UE_MAP.md` §6.4 rewritten (restore NOT needed) and
  `docs/MDICKIE_QUEUE.md` corrected in three places (⚠ NOTE lines 26–28, step line 41,
  Lane B queued section lines 93–96).
- **Verification of the tool:** `unity_extract.py` on live main is 503 lines, 26,375
  bytes, a UnityPy-based GLB exporter with `--go` (line 447) and `--roots` (line 449);
  restored 2026-07-20 in `1d9ad69` ("restore real unity_extract.py (was clobbered by
  AI-Studio mock)"), `--roots` added the same day (`e31c2f20`), last touched 2026-10-14
  (PR #63 mass restore, `77c82ed`). It has been real on main since July 2026.

## Task 6 — "1,678" → 1,673

- `docs/arenas/ARENA_SUITE_GAP_MAP.md` §1 + §2.4 — commit `0fc956b4`, **PR #112**.
- `assets/multisource/multisource-index.json` (3 occurrences) + `MULTISOURCE-INDEX.md`
  shared pools — commit `9030aeff`, **PR #111**.
- PR #110 handoff — commit `e94c98b5`, **PR #110**.

**Why the confusion existed:** western-heart `teardown/wwe2k19/` totals 1,678 files, but
that includes 5 root files (FILES-SHA256.txt, PULL.md, README.md, SOURCE-SHA256.txt,
batch1.txt); `extracted/` itself is 1,673 (1,000 ingame/motion + 641 edit + 32 ch).

## Task 7 — Stale "pending" statements

**PR #111** (commit `9030aeff`, `assets/multisource/multisource-index.json` v1.0 → v1.1
+ corrections note, `MULTISOURCE-INDEX.md`, `GAPS.md`, `vpw2-hidden25-models.json`):
VPW2 raw `.bin` + toki1.json marked LANDED (23 per-wrestler notes, coverage summary);
Fire Pro marked owned on Steam; 2K25/2K26/AEW/2K20 routes reframed to do-NOT-buy /
source-anywhere; 2K26 app ID 3717070 filled in. JSON valid; recomputed still exactly
141 appearances with per-game counts matching `coverage_summary` — prose only, no data
changed. Final grep across all PR #111 files clean: zero "pending git+PAT", "1,678",
"STEAM-GATED", "Steam-gated" remaining.

**PR #110** (commit `e94c98b5`): dated corrections note at the top of the handoff
(VPW2 binaries + toki1.json landed; do-NOT-buy rule supersedes Steam-gated framing;
corrected counts: VPW2 28,321 files / 126.4 MB, PR #106 45 files, PR #103 30 files,
PR #104 8 files).

**PR #112** (commit `0fc956b4`): gap map §2.5 VPW2 arenas now PUSHED (western-heart
`muse/jp-sourcing` `9a653e5b`), 28,302 → 28,321 files; sourcing reframed (2K25/2K26
do NOT buy, source anywhere; only 2K19 needs Steam login); §4 title changed to
"game-file pulls"; Aurora Forge route → auroraforge.live (GitHub repo 404s; current
free release is NT100 Stable line with Linux x64 build; SHA-256 kept with re-verify
instruction). Also fixed inventory miscounts verified via ls-tree at both `6ca9494`
and current main (identical, so miscounts not drift): `docs/arenas/img/` 49 → 47 files,
KayKit arena props 24 → 23 GLBs, crowd figures 11 → 9 GLBs. `ARENA_SUITE_WIRING.md`
§5 branch base `6ca9494` → `55758c12` (verified merge-base).

## Task 8 — VPW2 FILES-SHA256.txt (was claimed, didn't exist)

**Branch:** `muse/jp-sourcing` (western-heart) · **PR:** [#1769](https://github.com/mhvnsnt/western-heart/pull/1769)
**Commits:** `4a044370` (manifest + catalogue fix) → `32276447` (extend for decoder
files) → `362766a0` (restore path sort)

- Commit `9a653e5b`'s message claims "All files SHA256-hashed in FILES-SHA256.txt
  (pushed in the text batch)" — the file did not exist anywhere in the repo.
- Generated `teardown/virtual-pro-wrestling-2/FILES-SHA256.txt`: 28,325 lines,
  sha256sum format (same as the KoC2 + 2K19 manifests), paths relative to the VPW2
  tree root, path-sorted.
- **Verification (three ways):**
  1. The staging tree (`~/workspace/grok-declined-items/lane-jp-sourcing/stage-wh/`)
     was verified byte-identical to the branch before hashing: **28,321/28,321 git
     blob SHAs match**, 0 missing, 0 extra, 0 mismatched
     (`gen_vpw2_manifest.py` in this workdir).
  2. `sha256sum -c`: 28,320 OK + exactly 1 expected failure — the catalogue line,
     which hashes the FIXED catalogue (committed in the same commit).
  3. Cross-check vs the independent per-file SHA256s in
     `moveset/params_moveset_manifest.json`: **196/196 match**.
- **Follow-up commits:** a sibling lane pushed `91e7c08f` ("VPW2: crack bit-packed
  moveset format, decode all 98 movesets", 4 files) onto `muse/jp-sourcing` 31 seconds
  after the manifest landed. `32276447` extended the manifest to cover those 4 files
  (hashes computed from the blobs on the branch itself). `32276447` also introduced a
  sort-key slip (re-sorted by hash instead of by path); `362766a0` restored path order
  — diff vs the original manifest is exactly the 4 added lines. The PR body was
  updated to record the decoder landing.

## Task 9 — western-heart PRs

**PR [#1769](https://github.com/mhvnsnt/western-heart/pull/1769)** — `muse/jp-sourcing` →
main. VPW2 teardown, 28,326 files, +1,457,965/−0, mergeable: true. Head `362766a0`
(includes my manifest commits + the sibling lane's moveset-decoder commit `91e7c08f`).

**PR [#1770](https://github.com/mhvnsnt/western-heart/pull/1770)** — `muse/koc2` → main.
KoC2 teardown, 306 files, +199,655/−0, mergeable: true.

- `muse/koc2` was 3 ahead / 9 behind main (diverged). Rebasing was safe because all
  three commits are pure additions under a directory that does not exist on main:
  `3d5fa7fd` (+300) → `bce9c516`, `bc2230be` (+5) → `339603cc`,
  `2dc2f314` (+1) → `629f9551`, replayed with `mktree_replace.py` + `commit-tree`
  (`rebase_koc2.py` in this workdir). Authors, author dates, and full messages
  preserved. Force-pushed `2dc2f314` → `629f9551`; branch is now 3 ahead / 0 behind.
- **Verification:** diff main..`629f9551` is byte-identical to the original diff
  (306 files, pure additions, same blobs).

## Task 10 — carry_firemans slot bug

**Branch:** `muse/w1-carry-firemans-slot` @ `ac307b4f` ·
**PR:** [#115](https://github.com/mhvnsnt/Bannon/pull/115)

- **Root cause:** the converter's SLOT_RE (`unreal/Tools/convert_moveset_to_ue.py`
  lines 306–308) required single-quoted labels, but `carry_firemans` at
  `src/data/moveset2k.ts:147` uses double quotes (`label: "Carry — Fireman's Carry"`)
  because the label contains an apostrophe. It is the only double-quoted label in the
  file. Web source has 109 slots; the UE table shipped 108. The default moveset
  includes `carry_firemans: shoulder_reckoning`, so it failed `ValidateMoveset`.
- **Fix:** SLOT_RE now accepts single- OR double-quoted labels; docstring +
  expected-count assert updated 108 → 109.
- **Verification:** re-ran the converter in `convrun/` with wireup sources
  (`moveset2k.ts` + the 39,467-byte `bannon_move_library.json` — main's copy is an
  old 7,902-byte / 74-entry version, so the converter cannot re-run from main alone):
  109 slots, 19 paybacks, 98 filled slots, "OK — all expected counts match."
  Regenerated `DT_BannonMovesetSlots_2K.json` is exactly +1 row (`carry_firemans`:
  STANDING / CARRY), 0 removed, 0 changed. The same re-run reproduces
  `DT_BannonPaybacks_2K.json` and `DefaultMoveset_2K.json` byte-identically.
  `validate_moveset.py` (workdir root, replicates
  `UBannonMovesetDataLibrary::ValidateMoveset` + loader semantics): BEFORE the fix
  exactly 1 issue — "Unknown slot in the moveset: carry_firemans." AFTER: PASS, zero
  issues. No UE compile run (no toolchain).
- **Not committed:** the regenerated moves table differs by 81 bytes because the
  re-run lacked `--anim-map` (the 10 AnimId links) — left out deliberately.

## Task 11 — move_clip_map.json count + dive placeholder audit

**Branch:** `muse/w1-wireup-count-fixes` @ `6c8ed302` (off `wwe2k-wireup` `aead3fd1`) ·
**PR:** [#116](https://github.com/mhvnsnt/Bannon/pull/116) (base `wwe2k-wireup`)

- `assets/moves/move_clip_map.json`: count **249 → 235**, the number of entries the
  map actually holds.
- **Root cause (verified, not inferred):** `tools/mocap/auto_map_moves.cjs` counted
  assignments (`hit`), and 14 move names appear in more than one of the 4 source
  libraries, so 249 assignments collapse to 235 unique map entries. The generator now
  writes `count` as `Object.keys(out).length` and logs the unique count, so the next
  re-run (after the AKI retarget) stays consistent.
- **Verification:** re-ran the generator against the branch's own inputs
  (`fbx_move_map.json`, all 4 move libraries, 20 `__RECV.json` clip names from
  ls-tree) in `maprun/`. Unmodified generator reproduced the shipped file exactly
  (map identical, count 249, same date) — confirming the mechanism. Fixed generator
  produces count 235 with a byte-identical map (only the count line differs).
- **42 dive/rope moves still on the `'Climbing A Rope'` placeholder clip** (all engine
  ROPE, score 12 except Meteor Stomp and Middle Rope Stomp at 15) — unchanged here;
  real clips come from the AKI retarget (upgrade coordinator's lane):
  Avalanche Verdict, Big Boot Toll, Broken Halo, Comet Rana, Corkscrew Splash,
  Cranial Superplex, Diving Crossbody, Diving Elbow Drop, Diving Headbutt, Diving
  Ten-Bell Splash, Falling Leg Drop, Frog Splash, Full Rotation, Gravity's Debt,
  Guillotine Drop, Lariat Takedown, Leap of Faith, Leaping Comet, Meteor Stomp,
  Middle Rope Stomp, Moonsault Verdict, Phoenix Comet, Rear Avalanche, Rebound
  Powerbomb, Rebound Spinebuster, Running Big Boot, Running Knee Strike, Running
  Powerslam, Scorpio Lariat, Scorpio Spear, Self-Destruct Headbutt, Shooting Star
  Splash, Sky Skyfall, Sliding Dropkick, Solar Flare, Spiral Verdict, Starfall Press,
  Super Frankensteiner, Top Rope Brainbuster, Toss From Ring, Turnbuckle Smash,
  Turnbuckle Verdict. Also noted: 39 moves score ≤5, 23 map to the SELL engine.

---

## Checked and deliberately left alone

- `docs/jp-sourcing/JAPANESE-GAMES-RESEARCH.md` line 94 `fire-pro-wrestling-world`: an
  archive.org item identifier, not the game-reverse-engineering path — correct as
  written.
- `docs/jp-sourcing/STEAM-RUNBOOK-ADDENDUM.md` line 28 "not 846350, that's a
  soundtrack": already correct.
- Gap map line 68 "2K19 reference (small) 49 files": CORRECT (audit-verified exactly
  49 files on `wwe2k-wireup`).
- The running-log entry in `docs/HANDOFF_CURRENT_WORK.md` ("VPW2 fully extracted
  (28,302 files, 194 MB)", Steam-gated framing): a point-in-time record, left as
  written; the dated corrections note in the same file covers the corrections.
- `assets/reference/wwe2k19/README.md` "Batch 1 landed (1,677 files)": a merge-time
  record (2026-11-01), left as written.
- PR #111 "Roster presence not verified … full roster check pending" occurrences:
  genuinely pending checks, left alone.
- Remaining "846350" mentions in the PR #110 handoff are now correct identifications
  ("846350 is The Path of Motus Soundtrack"); remaining "1,678" is only inside the
  corrections note as "(not 1,678)".
- The 42 placeholder dives (task 11) stay on the placeholder — retargeting is the
  upgrade coordinator's lane, not W1.

## Method / notes for the next lane

- PAT at `~/workspace/mpersona-scaffold/.env` (`GITHUB_PERSONAL_ACCESS_TOKEN`); git +
  PAT for all pushes (push-files cannot write to Bannon, 403, and rejects binaries).
  Blob:none partial clones + `mktree_replace.py` / `commit-tree` for all commits
  (the sandbox proxy cannot sustain big git transfers).
- Workdir helpers: `mktree_replace.py` (tree building), `validate_moveset.py`
  (ValidateMoveset replica), `gen_vpw2_manifest.py` (VPW2 manifest + tree
  verification), `rebase_koc2.py` (koc2 rebase replay). Evidence fetches in
  `evidence/{pr110,pr111,pr112,main,wireup,wh}/`; converter re-run in `convrun/`;
  clip-map re-run in `maprun/`.
- App IDs used: 2K19 **817130** (depot 817131), 2K25 2878960, 2K26 3717070, 2K20
  1015500, AEW Fight Forever 1913210, Fire Pro 564230, Wrestling Empire 1620340.
- VPW2 true counts: 28,321 files (28,326 with manifest + decoder), 126.4 MB true
  bytes (the "194 MB" was `du` block-rounding); 13,090 raw files; 6,291 anims;
  toki1.json 5,038,210 bytes, 6,291 entries.
