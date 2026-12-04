# Round-3 Index — Land-Everything, Arcade Half (rounds 2 + 3)

**Written:** 2026-11-24 ~17:00 EST (fresh — supersedes the 13 Nov-22 handoff docs +
INDEX, which were never pushed and are stale; do not land those).
**Program:** Mars's land-everything order, 2026-11-23 ~10:57 EST (round 2) +
2026-11-23 ~22:08 EST (round 3: all images, all work, everything on the computer,
even hidden files; all branches merged cleanly into main).
**Coordinator workdir:** `~/workspace/landing-round2-2026-11-23/` (the dir name is
historical — round-3 work continued here). Running record: `LANDING-LOG.md`.
**Scope:** ARCADE half only. Bannon side owns `~/workspace/bannon-*` workdirs +
web-upgrade→main sweeps — see `OPEN-QUESTIONS.md` § Boundary.

## How to read this

Every group below names its **repo path(s), PR number, branch, head SHA, merge
commit (or open state), and what it is**. All file counts are blob-SHA-verified
on origin (PR files endpoint for ≤3,000-file PRs, branch destination subtrees
above that — the PR files endpoint caps at 3,000). "Merged by sweep" = the
Bannon merge coordinator merged it into `muse/web-upgrade`; "merged by
coordinator" = the landing coordinator merged it (arcade-base or western-heart
PRs only, after verification).

## Totals

| Bucket | Files |
|---|---:|
| Bannon `muse/wrestling-arcade` — merged (17 PRs) | 19,531 |
| Bannon `muse/web-upgrade` — merged by sweep (7 PRs) | 7,606 |
| Bannon `muse/web-upgrade` — open + mergeable, handed to sweep (10 PRs) | 8,664 |
| western-heart `main` — merged (5 PRs) | 93,839 |
| **Total landed (merged + open), rounds 2 + 3** | **129,640** |
| This handoff-docs PR (6 docs + 5 Drive manifests + 23 Drive-evidence files) | 34 |

Google Drive (separate from the GitHub count): `Bannon/2K26-source/` verified
intact at 9,319 objects / 326,721,001,798 B (304.283 GiB); 7 upload jobs
(U1–U7, 16,293 files / 14,851,184,167 B ≈ 13.83 GiB) still pending, blocked on
the shared-client quota — see `DRIVE-STATE.md`.

## 1. Creator app (round 2, S1 G1)

| Item | Detail |
|---|---|
| PR | Bannon **#499** — MERGED 2026-11-23T19:29:30Z → `64286ab0d9` |
| Branch / head | `muse/landing-r2-creator-app` / `fb09f4f864f0` |
| Base | `muse/wrestling-arcade` @ `91df67d142` |
| Files | 342 / 111.0 MB, +36,564/−0, 8 commits, 342/342 blob SHAs |
| Repo paths | `moveset-creator/app/` (code 57 + sources 14), `moveset-creator/` arena set (6 GLBs incl. 13.42 MB `arena2k26.glb` + 42 textures), `moveset-creator/shots/` (72+111), refs 23, `moveset-creator/archive/` 17 |
| What it is | The moveset-creator app itself (live code + sources + arena binaries + shots + refs). Variant app code archived; live app untouched. Arena binaries landed once from v2. |
| Excluded | 8 pre-pin data files — SKIP, field-diffed (`lane-creator/data8_diff.md`): repo strictly newer (post-pin #433); landing them would REGRESS #433. sbs8 files SKIP (already on head via merged #229). |

## 2. Variants / run4 (round 2, S1 G2)

| Item | Detail |
|---|---|
| PR | Bannon **#500** — MERGED 2026-11-23T19:30:32Z → `c84ae2063c` |
| Branch / head | `muse/landing-r2-variants` / `fc0edb7840af` |
| Base | `muse/wrestling-arcade` @ `91df67d142` |
| Files | 465 / 111.0 MB, +4,318,160/−0, 7 commits, 465/465 blob SHAs |
| Repo paths | `moveset-creator/variants/` (209 run4 JSONs, 108.2 MB) + staging 11 + v5 150+67 + work 28 |
| What it is | Moveset variants + the run4 moveset JSON set (209 files). |

## 3. KoC2 renders (round 2, S1 G3)

| Item | Detail |
|---|---|
| PR | Bannon **#503** — MERGED 2026-11-23T19:32:35Z → `695868bd7f` |
| Branch / head | `muse/landing-r2-koc2` / `f00061b694d9` |
| Base | `muse/wrestling-arcade` @ `91df67d142` |
| Files | 2,946 / 153.8 MB, +26,119/−0, 27 commits, 2,946/2,946 blob SHAs |
| Repo paths | `moveset-creator/koc2-renders/` (glb 107+48, glb_fullcolor 75+67, glb_tex 67, mdl 150+88, headshots 150+5, headshots_color 150+5, portraits 150+5, portraits_color 150+5, tex 150×10+131, misc 93) + generated `DRIVE-MANIFEST.tsv` (973 G5 files, 290.5 MB — the Drive UPLOAD itself is job U3, still pending) |
| What it is | King of Colosseum 2 rendered models: GLBs, MDL sources, headshots/portraits (plain + color), textures. |
| Notes | `koc2_mdl_parse.py` NOT duplicated — it lives on PR #491's branch (`docs/evidence/nakamura-sbs/work/koc2-model/`); G3's PR body notes the dependency on #491 merging (done). Survey collision fixed: v91's `pr-paths.txt` rerouted to `moveset-creator/archive/v91/`. |

## 4. VPW2 renders (round 2, S1 G4 — the last round-2 landing lane)

| Item | Detail |
|---|---|
| PR | Bannon **#525** — MERGED 2026-11-24T04:03:13Z → `d7c859c657` |
| Branch / head | `muse/landing-r2-vpw2` / `167f9d262fd5` |
| Base | `muse/wrestling-arcade` @ `03343de2e1` (unchanged through b01–b24) |
| Files | 9,933 / 92.0 MB, +589,385/−0, 24 commits, 9,933/9,933 blob SHAs (subtree verify) |
| Repo paths | `moveset-creator/vpw2-renders/` (new dir; 10,126 tree entries incl. 193 subdirs) |
| What it is | Virtual Pro Wrestling 2 rendered models (renders + textures). The original G4 lane was killed by a runtime restart at b18 (8,616 files); a finisher lane resumed with `--resume` and pushed b19–b24 (1,317 files, 0 blobs re-uploaded). |

## 5. Preview clips bank (round 2)

| Item | Detail |
|---|---|
| PR | Bannon **#520** — MERGED 2026-11-24T01:13:32Z → `03343de2e1` |
| Branch / head | `muse/preview-clips-bank` / `78a9880e152d` |
| Base | `muse/wrestling-arcade` @ `177078e1b8` (unchanged during the ~2.5 h push) |
| Files | 4,831 / 1.43 GB, +4,831/−0, 13 commits, 4,831/4,831 blob SHAs (subtree verify) |
| Repo paths | `arcade/moveset/data/previews/` (mirrors the VM deploy path per DEPLOY-FULL-BANK.md; 4,831 live files; `nm-deploy/` subdir holds the flat `nm_*.json` set) |
| What it is | The full preview-clips bank (per-clip JSONs). Base overridden from the kit's hardcoded `muse/web-upgrade` to `muse/wrestling-arcade` (arcade deploy content; keeps the 4,831-file PR off sweep-5 sequencing). Three runtime restarts mid-batch, all resumed clean via `--resume`. Kit `run.sh` batch-13 bug (unquoted `$PRFLAGS` splits the quoted PR title) fixed in the lane's copy only — the kit itself was NOT modified. |

## 6. Gallery + animation evidence (round 2, L1)

| Item | Detail |
|---|---|
| PRs | Bannon **#490** (gallery) — MERGED by sweep 2026-11-23T20:28:34Z → `c4020d5484`; Bannon **#491** (animation) — MERGED by sweep 20:29:15Z → `076c06d2ce` |
| Branches / heads | `muse/land-gallery-round2-2026-11-23` / `67073e994814`; `muse/land-anim-round2-2026-11-23` / `9471140904aa` |
| Base | `muse/web-upgrade` (@ `b7b60a185c59` / `c6a95cf24c7c` — head moved between the two PRs, sweep 5) |
| Files | #490: 150 (renders-src 63 / previews 71 / rest 16), 3 commits, 150/150 blob SHAs. #491: 793 (videos+checks 39 / Ronye GLBs 2 / rigs-rest 8 / retarget 139 / evidence 144 / nakamura 154+154+153), 8 commits, 793/793 blob SHAs. Both +only, 0 deletions. |
| Repo paths | #490: `docs/gallery/` (`renders-src/`, `previews/`). #491: `docs/evidence/anim-proof/` (evidence + checks), `docs/evidence/nakamura-sbs/` (clips + work incl. `work/koc2-model/koc2_mdl_parse.py`), `tools/animation/anim-retarget/` |
| What it is | Version-gallery renders + animation proof evidence (retarget checks, Nakamura side-by-side work, Ronye GLBs). |
| Not landed | Drive-bound set (3,697 files — job U2, pending), `ppp-visuals/` (PPP HOLD), 57 dup-local files (skipped). |

## 7. Hunts + reports + handoff records (round 2, L2)

| Item | Detail |
|---|---|
| PRs | Bannon **#493** (hunts) — MERGED by sweep 2026-11-23T20:29:56Z → `5e0cf42604`; Bannon **#495** (reports) — MERGED by sweep 20:30:36Z → `da51ad1e80`; Bannon **#496** (handoff records) — MERGED by coordinator 17:53:05Z → `91df67d142` |
| Branches / heads | `muse/land-hunts-r2` / `085f39e3d37e`; `muse/land-reports-r2` / `24f25914aaee`; `muse/land-handoffs-r2` / `0aa7faf418a8` |
| Bases | #493/#495: `muse/web-upgrade` @ `1b3f85107f34`. #496: `muse/wrestling-arcade` @ `5be20e52c6d9`. |
| Files | #493: 316 (hall-nash 63 / keychain 8 / joemashups+manifests 17 / newer-models 66+66+1+95), 7 commits, 316/316. #495: 360 (pickup 109 / predecoded 131 / research 78 / rest 42), 4 commits, 360/360. #496: 12, 1 commit, 12/12. All +only. |
| Repo paths | #493: `docs/hunts/` (hall-nash, newer-models-round2), `docs/joemashups-pull/pwm-free-manifest.tsv` (615 Drive files, sha256) + `docs/gta-mods-manifest.tsv` (2 RARs). #495: `docs/predecoded-rule-rollout/`, `docs/claude-handoff-pickup/`, research docs. #496: `docs/handoffs/push-record-359/` (12 push-record files). |
| What it is | Hunt reports + research reports + the PR #359 push record. The 10.37 GiB pwm-free Drive UPLOAD itself is job U1 (pending) — only the manifests landed here. |
| Not landed | 418 raw JPGs (S1 proof — repo holds better copies; round 3 proved them DUPE 418/418), 14 stale handoff docs (this phase writes fresh ones instead), 8 media-generation `.json` sidecars, MPersona scaffold + concretedragon (HOLD). `repo_styles.css` NOT landed: byte-identical to `moveset-creator/app/styles.css` on the repo. |

## 8. Moves-grok (round 2)

| Item | Detail |
|---|---|
| PR | Bannon **#507** — MERGED by sweep 2026-11-23T21:41:35Z → `dae9692e0c` |
| Branch / head | `muse/land-moves-grok-r2` / `1c3b334db538` |
| Base | `muse/web-upgrade` @ `8b6a6d7e3965` (base moved to `37b41ee993` during the push; PR stayed mergeable) |
| Files | 2,007 / 110.8 MiB, +1,857,918/−0, 16 commits, 2,007/2,007 blob SHAs |
| Repo paths | `docs/expanded-moves-pull/` (754 files: DefJam / Urban Reign / AKI / …) + `docs/grok-declined-items/` (1,253 files: lane-jp-sourcing VPWStudio / vpw2-decomp / …) |
| What it is | The expanded-moves pull + grok-declined items (JP sourcing pulls, decomp work, Urban Reign recomp sources). GPL-3.0 code landed as-is per decision D4 (private repo, LICENSE + PROVENANCE intact). Largest single blob: 29.5 MB OpenTK.xml (canary, no 413). |

## 9. Games A–D (round 2, L4)

| Branch | PR | Files | Base / branch / head | Merge | Repo paths / what it is |
|---|---|---|---|---|---|
| A — moveside + godwithin | Bannon **#515** | 3,700 / 2,181,623 lines | web-upgrade @ `92c598262e` / `muse/land-games-a-r2` / `e7e649dd740e` | Sweep 2026-11-24T03:15:27Z → `f2d424fdaf` | `assets/moves/vpw2-koc2/` (2,948 anim-side-by-side) + godwithin sources + `2k26-newer-models/` + vm-sweep + northstars + pac-toolchain + godwithin-we-dw. 3,699 added + 1 modified: `nav2-B-circle.png` (repo blob was the empty blob `e69de29b…`; local has the real image — the fix). Verified 3,700/3,700 via subtree method (PR files endpoint caps at 3,000). |
| B — KoC2 english (WH) | western-heart **#1854** | 780 / +852,962/−6 | WH main @ `38b0b4de68` / `muse/land-games-b-r2` / `92a31a72712c` | Coordinator 2026-11-23T22:41:26Z → `ebfd81e13f` (instruction-gate body fix first) | `teardown/king-of-colosseum-2/` (701) + VPW2 english-complete work (50) + No Mercy tools/misc (19) + Toukon nav5 shots (10). 777 added + 3 modified (No Mercy tool updates: one-line ROM-path change to a `NOMERCY_ROM` env var each, diff-verified). |
| C — 2K26 | Bannon **#509** | 280 | web-upgrade @ `37b41ee993` / `muse/land-games-c-r2` / `fd3fd5b5c684` | Sweep 2026-11-23T21:42:13Z → `e0a0b69df7` | `docs/2k26-preextracted-hunt/` (228) + `2k26-raw/extracted/2k26/arena-defs/` + `docs/2k26-arena-extraction/` (52). |
| D — PS2 player | Bannon **#508** | 2 | arcade @ `695868bd7f` / `muse/land-games-d-r2` / `0544518953d5` | Coordinator 2026-11-23T22:38:43Z → `177078e1b8` | `arcade/research/ps2/play-ps2-orig.html` (new) + `arcade/emulatorjs/VERSION.md` (4.3.0-pre record: 272,494,929 B, SHA-256 `0949d75f…d3effd` — the blob itself stays off GitHub per policy). |

Branch A was REDIRECTED from main to `muse/web-upgrade` (web-upgrade holds the
fullest `assets/moves/`; a 3,700-file direct-to-main PR would have collided
with sweep-5's main sequencing). Not landed: 7,520 dangling symlinks (no
content), 197 Bannon-side files (3.06 GB), 13 Drive-bound files (718 MB — job
U4, pending). Toukon `games.json` flip still BLOCKED on the live PCSX ReARMed
browser test.

## 10. Pre-existing PRs merged by the coordinator (round 2)

| PR | What | Merge |
|---|---|---|
| Bannon **#399** | Lane C VM-sweep evidence, 20 files → `docs/evidence/vm-sweep-2026-11-22-round2/` | 2026-11-23T16:13:08Z → `9dbca781b1` |
| Bannon **#229** | Creator v8 layout, 6 files (WORKLOG +358, make_sbs8.py, shot8.js, shots/v8-measure.json; 2 MEASURED_GEOMETRY docs were no-ops — SHAs identical to head) | 16:15:03Z → `5be20e52c6` |
| money-machine-hq **#36** | Top-10 money-software guide + README (not arcade-landing scope; merged during the program) | 16:45:19Z → `d1f73668c2` |

## 11. Western-heart KoC2 raw (round 2)

| Item | Detail |
|---|---|
| PR | western-heart **#1814** — MERGED 2026-11-23T17:08:18Z → `46794ba994` |
| Branch / head | `muse/koc2-raw` / `95bce452` (empty commit re-triggering the gate; same tree as `22bbad2c`) |
| Base | WH main |
| Files | 44,191 → `raw/king-of-colosseum-2/` (incl. the 16,665 v11_mvs `.bin` files — WH main is now their home; an inventory lane's "only on open PR #1814" reading was WRONG and was corrected in the log) |
| What it is | The KoC2 raw archive. Blocked twice by the instruction-gate (PR body lacked the 6 required sections; then the Proof path couldn't resolve in CI's sparse checkout) — both fixed by body rewrites; see `DECISIONS.md` § Instruction-gate. The merge call returned HTTP 502 but the merge RAN ANYWAY (verified before any retry). |

## 12. Hidden files — H1 sweep-staging (round 3, S1)

| Item | Detail |
|---|---|
| PR | Bannon **#533** — MERGED 2026-11-24T04:40:25Z → `d9a4359c23` |
| Branch / head | `muse/land-hidden-sweep-r3` / `778cb366a6` |
| Base | `muse/wrestling-arcade` @ `5a614e0df5` |
| Files | 30 / ~385 KB, 30/30 blob SHAs |
| Repo paths | `docs/sweep-staging/` (new dir) |
| What it is | `.sweep-staging` + MEGA evidence: compare/ WORKLOGs, snapshot-push driver tooling, delete-manifests, sync-state JSONs, `dl_mega_file.py` + 2 logs. All secret-screened. H2 (45 `.harness` JSONs + 3 voices) landed with the spaces PR #541 (§15). |
| Survey | S1 inventoried exactly 725 hidden entries (175 dirs, 549 files, 1 symlink) + 38 meta dirs. LAND 149 files; LANDED-already 67; HOLD-SECRET 1 (`mpersona-scaffold/.env`); HOLD-OTHER 12; SKIP 35. Plan at `survey/round3/hidden/`. |

## 13. Images (round 3, S2 — coordinator rulings F1–F5 applied)

| PR | Files | Base / branch / head | Merge | Repo paths / what it is |
|---|---|---|---|---|
| Bannon **#538** (arcade) | 70 / 15.5 MB | arcade @ `d9a4359c23` / `muse/land-images-round3-arcade` / `a97c5061e1` | Coordinator 2026-11-24T05:22:42Z → `cced49ccbe` | `moveset-creator/shots/fight-move/` (43 proof shots) + `moveset-creator/shots/preview-clips/` (15) + `moveset-creator/archive/features/app/portraits/` (12 third-encode portraits — the ONLY headshot/portrait JPGs not already in the repo). |
| Bannon **#539** (web-upgrade) | 35 / 6.4 MB | web-upgrade @ `8671d18a9c` / `muse/land-images-round3-webup` / `9b0ac4cb7a` | OPEN + mergeable — handed to sweep | `docs/evidence/universal-console/` (9 console evidence shots) + `docs/jp-sourcing/vpw2-hidden25/photos/` (25 real-life reference photos + `photos.json`, paths rewritten to repo-relative). |

S2's headline: the round-3 418-JPG reversal is MOOT — all 418 v2 JPGs are
ALREADY in the repo as plain JPGs (196 byte-identical to G4's
`vpw2-renders/renders/*-head.jpg`; 222 byte-identical to G3's
`koc2-renders/headshots|portraits/*.jpg`). DUPE 418/418, LAND 0. F1 dropped 10
in-repo preview-clips shots (byte-identical dupes); F3 dropped 5 v12 shots
(superseded); F4 HELD 200 retargeter renders (B2's handoff owns them); F5 HELD
2 FK screenshots (Lane A's handoff owns them); F2 sent the 9 Urban Reign shots
to WH with PC-3 (§17).

## 14. VM remainder (round 3, S4)

| Item | Detail |
|---|---|
| PR | Bannon **#532** — MERGED 2026-11-24T04:36:43Z → `5a614e0df5` |
| Branch / head | `muse/land-vm-remainder-r3` / `8e865f3d11` |
| Base | `muse/wrestling-arcade` @ `14f9b18a7e` |
| Files | 158 / 64.2 MB, 158/158 blob SHAs (157 added, 1 modified — `games.json`) |
| Repo paths | `moveset-creator/app/models/koc2/` (155 GLBs — only 13 are new blobs; 142 already in repo at `koc2-renders/glb_fullcolor/`, landed anyway, dupes cost ~0 bytes) + `arcade/play-ps2-repo.html` + `arcade/play-ps2-vmfile.html` + `games.json` (live NEWER: +toukon-hybrid, toukon → playable) |
| What it is | The entire remaining GitHub-bound VM set — far smaller than S5 scoped, because most was already landed by other round-2 lanes. Verified DONE/SKIP: previews/ 4,831/4,831 match #520; arena/ 49/49 match #499; roster.json/README/VERSION.md repo NEWER (live needs a redeploy, not a landing); styles.css already in repo at 3 paths; EmulatorJS delta NO-LAND (re-pullable upstream). |
| Flag | Live `games.json` claims toukon is playable but its ROM is GONE from the VM (76 files NOWHERE, 1.07 GB) — rebuild from western-heart `muse/toukon-english` is a Bannon-side decision. |

## 15. Spaces (round 3, SP-1 + H2)

| Item | Detail |
|---|---|
| PR | Bannon **#541** — MERGED 2026-11-24T05:24:47Z → `d2f127dca6` |
| Branch / head | `muse/land-spaces-r3` / `f342356afb` |
| Base | `muse/wrestling-arcade` @ `d9a4359c23` |
| Files | 325 / 61.2 MB, 325/325 blob SHAs |
| Repo paths | `ts-spaces/<name>/` (242: 9 spaces incl. audits/ 160 files / 55.3 MB — 98% of the spaces' bytes) + `space-versions/<name>/` (80) + `voices/` (3 files, 1,412 B — Mars's voice picks, ids + hashes only, no secrets) |
| What it is | Muse spaces (non-hidden content, SP-1: 277 files) + the hidden H2 set (45 `.harness` JSONs + 3 voices = 48 files). Home verdict (coordinator D1/D2, confirmed by S3): Bannon `muse/wrestling-arcade`, mirrored layout — the 45 `.harness` JSONs are meaningless unless adjacent to the spaces they describe. |
| Not landed | `.previews/` (57) + avatars frames/thumbs (14) — SKIP per D8 (generated/cache previews, regenerable). |

## 16. Preview-clips tooling + pins — PC-4 (round 3)

| Item | Detail |
|---|---|
| PR | Bannon **#544** — MERGED 2026-11-24T05:37:57Z → `4c182554f5` |
| Branch / head | `muse/land-preview-clips-tools-r3` / `6aa5396364` |
| Base | `muse/wrestling-arcade` @ `d2f127dca6` |
| Files | 380 / 49.9 MB, 380/380 blob SHAs |
| Repo paths | `tools/preview-clips/` (jobs/scripts 60, maps 19, manifests 3, export 11, expanded-survey 2, shots 15, pins 285 — pins/ FINISHED Nov 21 23:45, 79 pins, 0 blocked) |
| What it is | Preview-clips tooling + the finished pins pipeline. 395 − 15 shots (those went via the images PR #538 — deconfliction: one file lands in exactly one PR). The first L1 lane was killed by a restart drain mid-PR-4 (200/380 blobs uploaded, branch not created); the finisher resumed from blob-state (265 valid lines) and pushed the remaining 115. |
| Open question | #544 was NOT ported to web-upgrade (the parent named only #538 + #541 for ports) — see `OPEN-QUESTIONS.md`. |

## 17. PC-3 Urban Reign (round 3, L2 → western-heart)

| Item | Detail |
|---|---|
| PR | western-heart **#1855** — MERGED 2026-11-24T06:05:12Z → `a130bdf460` |
| Branch / head | `muse/land-urban-reign-r3` / `290628bda9b8` |
| Base | WH main @ `ebfd81e13f` |
| Files | 1,695 / 148.9 MB, 1,695/1,695 blob SHAs (verified twice: branch subtree + PR files endpoint) |
| Repo paths | `teardown/urban-reign/preview-clips/` (new dir: clips/ 834, previews/ 832, shots/ 9 per F2, top-level work product 19 incl. `ur_to_bannon.py`, `intermediates-manifest.tsv` 1) |
| What it is | Urban Reign preview-clips work product. The intermediates manifest is byte-identical to the Drive lane's U7 manifest — the Drive job verifies against the landed copy directly. The 832 intermediates files themselves are NOT in the PR (Drive-bound, job U7). `wh/` (119 files, stale clone snapshot) excluded — 3 root docs would REGRESS WH main. |
| Notes | Instruction-gate PASS (6-section body, simulated locally first). Found + fixed a new failure mode: GitHub replication lag 422s ("not a valid blob/tree") — `api_push.py` `create_tree()` now retries 422s with backoff (10/30/60/120 s). |

## 18. PC-1 converted/ master bank (round 3, L3 → western-heart)

| Item | Detail |
|---|---|
| PR | western-heart **#1857** — MERGED 2026-11-24T11:19:06Z → `a1f53dc625` |
| Branch / head | `muse/land-converted-r3` / `a0099f0865eb` |
| Base | WH main @ `a130bdf460` (WH main moved to `3e28df3d95` via the #1856 canon-sync merge during the lane; branch unaffected, no rebase) |
| Files | 19,999 / 4,118,853,770 B (4.12 GB), 15 commits, 19,999/19,999 blob SHAs (subtree verify per subgroup — the first attempt 500'd on the 21.9k-entry recursive fetch) |
| Repo paths | `teardown/king-of-colosseum-2/preview-clips/converted/` (koc2 5,090 + koc2-chained 5,090 + koc2-phases 8,797) + `teardown/virtual-pro-wrestling-2/preview-clips/converted/vpw2/` (1,022) |
| What it is | The `preview-clips/converted/` master bank. Survey correction stands: `converted/` has NO 2K26 content at all (all KoC2/VPW2 → WH); nothing went to Bannon. D2 ruling: the 34 vpw2 byte-dupes vs arcade pins/ copies landed anyway at the canonical WH dest. |
| Cost | ~23,100 API calls across 6 rate windows (vs ~20,150 planned — the 2,927 koc2-phases leaf-tree POSTs were uncounted). 700-call floor held throughout. 5 more `api_push.py` patches (ref/commit retries, blob/tree settles, HTTP 400 retry). One orphan commit `f805bb5c` (s02 attempt 1; unreferenced, harmless). |

## 19. PC-2 aki-n64 (round 3, L4 → western-heart)

| Item | Detail |
|---|---|
| PR | western-heart **#1858** — MERGED 2026-11-24T18:22:25Z → `9872b4715a` (current WH main head) |
| Branch / head | `muse/land-aki-n64-r3` / `0ffd4476270b` |
| Base | WH main @ `a1f53dc625` (post-PC-1 head; `teardown/aki-n64/` confirmed absent on main) |
| Files | 27,174 / 763,380,227 B (763.4 MB), 29 commits, 27,174/27,174 blob SHAs (subtree verify per subgroup) |
| Repo paths | `teardown/aki-n64/` (new dir: banks 5,755, maps 11, top-level 18 + `intermediates-manifest.tsv` 1, clips 12,411, previews 8,978) |
| What it is | AKI N64 preview-clips work product (COMPLETE — Phase 5 done, 10,153/10,153, 0 violations — not WIP as first assumed). Banks/previews neither-lists re-verified against FRESH WH trees at push time: 0 drops. |
| Excluded | 15,753 bank anims already in WH (AKI anims shared across games under different IDs); 1,175 nomercy previews already in Bannon (the #520 nm-deploy set). Intermediates/ files NOT landed (Drive job U6) — repo gets the manifest only, byte-identical to the Drive lane's U6 manifest. |
| Cost | ~29,800 API calls across 8 windows (vs ~27,600 planned — excess is 4 killed/failed slice attempts; all blobs resumed, none re-uploaded). 2 more `api_push.py` patches (guard `e.read()` in the error handler; retry transient HTTP 401). POST-path `X-RateLimit-Remaining` is the binding gauge under burst load (`/rate_limit` lags true consumption by ~1,000–3,000 calls). |

## 20. Fight/move — creator practice play v13 + v14 (round 3)

| Item | v13 | v14 |
|---|---|---|
| PR | Bannon **#526** — MERGED 2026-11-24T04:06:04Z → `2ab266b466` | Bannon **#527** — MERGED 04:08:18Z → `14f9b18a7e` |
| Branch / head | `muse/land-fightmove-v13-r3` / `b1b729d23f` | `muse/land-fightmove-v14-r3` / `97a510a218` |
| Base | arcade @ `d7c859c657` (base app.js confirmed v10 blob `698a13cdc294` before pushing) | arcade @ `2ab266b466` — v13 merged FIRST per sequencing (base app.js confirmed `77aac37b2d`/178,525 B) |
| Files | 3, 3/3 blob SHAs | 3, 3/3 blob SHAs |
| Repo paths | `moveset-creator/app/app.js` (v10→v13, 178,525 B, md5 `bb0f0bf68b2b38629cd6ec1a92be0797`), `index.html` (`?v=10`→`?v=13`), `PREVIEW_CLIPS.md` | `moveset-creator/app/app.js` (v13→v14, 181,165 B, md5 `d359a7df206b101935045390c49c9340`), `index.html` (`?v=14`), `PREVIEW_CLIPS.md` (+ `_staging` contract) |
| What it is | Practice play in the moveset creator plays retargeted 2K26 clips on real rigged bodies with correct contact (track-name sanitize, practice clip-home staging, constants restore, base-pose + flag-order fixes, v13 late-load race guard). Live-verified 27/27. | `_staging` support: the player reads a clip's `_staging` block and stages the receiver at the move's TRUE offset (4022 Suplex 8: 1.27 m / yaw 0). Two-performer late-load re-stage. Live-verified 49/49. |
| Notes | v11/v12 SUPERSEDED — never land. | KNOWN GAP (disclosed, fixed by B2's Mixamo variant in #573): the receiver sat up for the final ~2 s (Hips quats 175-bind-relative vs Mixamo frame) — not a player defect; v14 player code is correct as landed. |

## 21. Fight/move — mechanics spec (round 3)

| Item | Detail |
|---|---|
| PR | Bannon **#528** — OPEN + mergeable, handed to sweep |
| Branch / head | `muse/land-mechanics-spec-r3` / `23628e8472` |
| Base | `muse/web-upgrade` @ `c5b5d1ab63` |
| Files | 1, 1/1 blob SHA (`91344a00ca`) |
| Repo paths | `docs/2k26-mechanics/2k26-mechanics-data-spec.md` (NEW home, Bannon-confirmed 2026-11-23 ~19:43; 841 lines, ~8,300 words) |
| What it is | SPEC DOC, not engine code: what the decoded WWE 2K26 files say about combat mechanics — source inventory (17 sources), grapple positions (full 358-slot situation map), timing windows (60 fps), move sequencing, weight/damage audit (headline: **no damage, weight, momentum, or stamina values exist in any decoded file**), gaps G1–G20, discrepancies D1–D8, evidence index. Every claim labeled FILE / INFERENCE / BANNON-ALREADY. |
| Notes | Lane H2: `moveset-library-2k/SPEC.md` is unrecoverable from the repo (absent locally, branch doesn't exist, path 404s on all 3 branches); its slot table survives in `fill_movesets.py` and is quoted in the spec. If any lane holds a copy, it lands under `docs/2k26-mechanics/` with this spec. |

## 22. Fight/move — retarget delivery #1, motion 4022 (round 3)

| Item | Detail |
|---|---|
| PR | Bannon **#529** — OPEN + mergeable, handed to sweep |
| Branch / head | `muse/land-retarget-4022-r3` / `f1c46493d6` |
| Base | `muse/web-upgrade` @ `c5b5d1ab63` |
| Files | 4, 4/4 blob SHAs |
| Repo paths | `assets/moves/2k26/clips-animit-retargeted/` — `5C4DB7777A3038D2.json` (attacker, 312,000 B) + `A7904B6E8756D5A1.json` (receiver, 316,058 B) + `moves/2k26_2k26_suplex_8.json` (paired move, 627,850 B, both performers + `_staging`) + `moveid-map.json` (53-motion library map) |
| What it is | Motion 4022 "Suplex 8" retargeted from AnimIT's 166-joint skeleton onto the universal 175-joint rig (conjugation per joint; quats bind-relative XYZW; NO L/R flip — mirror ruling pending). Receiver placement from the attacker's `J_Opponent` locator: (+0.3639, 0, −1.2176), yaw 0°, exact to max 2.1 mm / 0.13°. 5/5 staged Blender renders eye-checked PASS on real rigged bodies. |
| Superseded | Delivery #1 is SUPERSEDED by the B2 batch (#573), which includes the identical 4022 pair (byte-identical, pre-verified) + the final `moveid-map.json`. #529's 4 files are a subset of #573's 645; merging both is harmless. The index extension was deliberately NOT done in this delivery (it comes once, with the full batch). |

## 23. Fight/move — Lane A conversion, 7,458 clips (round 3)

| Item | Detail |
|---|---|
| PR | Bannon **#571** — OPEN + mergeable, handed to sweep. **Merge FIRST** of the fight/move pair (B2 follows). |
| Branch / head | `muse/land-conversion-7458-r3` / `60a29423997b` |
| Base | `muse/web-upgrade` @ `d572784cff` (never moved during the lane) |
| Files | 7,461 / ~4.7 GB, 15 commits, 7,461/7,461 blob SHAs (subtree verify; the PR's `changed_files` reads 0 — GitHub quirk on very large PRs, subtree verify is authoritative) |
| Repo paths | `assets/moves/2k26/clips-animit/` — 7,458 NEW per-clip JSONs + `clips-manifest.json` refresh (7,692 rows / 7,690 unique files / 5.24 GB) + `decode-report.json` refresh (decoded 7,559, landed 7,555) + `tools/2k26-clips-animit/selection-all-verified.json` extended (`clips_not_yet_landed` 4,779 → **0**, `converted_clips` 7,458, NO retarget key) |
| What it is | All 7,458 converted 2K26 AnimIT clips: Phase 1 mapped set 5,149/5,149 verified + Phase 2 selection completion 2,309/2,309 verified, 0 failures, worst quat-norm drift 9.63e-07. 33 banks decoded, all `--clipbankcheck` ok. 0 hash overlap with the 234 already-landed clips. Decoder: the repo's own `tools/2k26-clips-animit/K26Decode/` (vendored MIT) — no decoder was built. |
| Corrections | The brief's "1,952 mapped-not-converted" was wrong — that was the count of moves with a VPW2/KoC2 preview equivalent, not AnimIT clips. The true convertible set was 7,458. |
| Exclusions | 20 decoded-but-non-skeleton clips (14 low-track + 6 zero-joint, a different rig) — staged files deleted, hashes in `lane-conversion/logs/phase2-excluded.json`. 4 old motion-65535 clips still unlanded (correctly — entrance non-skeleton/partial tracks). |
| FK findings (for the retargeter / Bannon wiring) | Receiver root snaps (~1 m vertical root-Y snap in ONE frame, faithful source data — blend or re-stage the root; do NOT treat as corrupt); below-mat clips (motion 1200 feet −111 cm, 158 −126 cm; motion 1672 is a ~6 m continuous fall — stage by clip, do not assume mat-top origin). Root→hips WARN on nearly every clip = known 2K26 root convention, not a defect. |
| Follow-ups | Stale clip-map flag (all 2,329 Phase-2 rows say `convertible=no` — a Nov 22 availability flag, not a content verdict; a clip-map refresh should flip them). Retargeting the 7,458 onto the universal 175-joint rig is the next retarget pass. See `OPEN-QUESTIONS.md`. |

## 24. Fight/move — B2 retarget batch, 232 clips + Mixamo variant (round 3)

| Item | Detail |
|---|---|
| PR | Bannon **#573** — OPEN + mergeable, handed to sweep. **Merge AFTER #571**; on a selection-file conflict, take THIS version. |
| Branch / head | `muse/land-retarget-batch-r3` / `c053073a8472` |
| Base | `muse/web-upgrade` @ `d572784cff` |
| Files | 645, 2 commits, 645/645 blob SHAs |
| Repo paths | `assets/moves/2k26/clips-animit-retargeted/` — 232 universal clips (42,616,506 B) + `clips-manifest.json` (232 entries, verify 135/97/0, 89 paired moves, mixamo complete) + `moves/<moveId>.json` (89 paired moves) + `moveid-map.json` (53 motions: 20 unique, 5 ambiguous, 28 unmapped) + `mixamo/` (232 Mixamo-rest variant clips) + `mixamo/moves/` (89 Mixamo variant pairs) + `tools/2k26-clips-animit/selection-all-verified.json` (MERGED version — see below) |
| What it is | Decoded AnimIT clips retargeted onto the universal 175-joint rig by conjugation per joint (`C_j = R_t^-1 G R_s`); quats bind-relative XYZW; `mixamorig:*` track names; NO L/R flip (Mars's mirror ruling pending). Universal variants are canonical for in-engine use; Mixamo variants are creator-path only. Verification: 135/232 numeric PASS (0 errors; the 97 fails are V2b-max/V2c only, mechanisms documented); pairs 89/89 visual PASS; solos 51/54 PASS, 3 FLAG; failed controls 4/4 CONFIRMED-REJECT. |
| Selection-file merge | Verified key-by-key BEFORE pushing: merged file = Lane A's 12 keys ∪ B2's 9 keys = 13 keys exactly; only shared-key difference was `clips_not_yet_landed` (A 0 vs B2 4779 — merged takes 0); every merged value equals its source; `retarget` key byte-equal to B2's. |
| Mixamo variant | FIXES the v14 receiver-sits-up defect (formula `q_mixamo = W_rel @ R_u`; only the Hips track q differs). 4022 pair proven LIVE on the VM (receiver dy −0.05 at t=9.93 vs +0.61 universal — FLAT). |
| Disclosed defects (follow-up, not this lane) | 1) TELEPORT on the 3 root-Y-flipped clips (`A343801F`, `9BC5551F`, `8747AFF0` — retargeted Hips teleports +109/+172/+221 cm in ONE frame at f16/f13/f20; renders pass because the sampled frames straddle it; live 60 fps playback would show a 1-frame jump at 0.22–0.33 s). 2) 3 traverse solos stay FLAG (`3F4D42E9`, `D5875712`, `D5875812` — end rest −0.34/−0.36 matches no level in the batch). 3) MoveId gaps — 5 ambiguous (40, 54, 130, 133, 65535) + 28 unmapped; provisional `animit_<motion>` used throughout; library owner's call, NOT invented. See `OPEN-QUESTIONS.md`. |
| Not landed | Retargeter `renders/` (452 files — verification evidence only; F4 HOLD stands), `clips/retargeted-pre-flip/` (3 old sunk clips, evidence only), `_retarget-log.json` files, `verify/` reports (the manifest carries the summary), `logs/`, `code/` scripts. |

## 25. Fight/move evidence — FM-1 + MS-1 (round 3)

| Item | Detail |
|---|---|
| PR | Bannon **#545** — OPEN + mergeable, handed to sweep |
| Branch / head | `muse/land-fightmove-evidence-r3` / `82adc7970baa` (2 commits — the second is a fix-up) |
| Base | `muse/web-upgrade` @ `8671d18a9c` |
| Files | 39 / 0.3 MB, 39/39 blob SHAs |
| Repo paths | `docs/evidence/fight-move-proof/{v13,v14}/` + `docs/2k26-mechanics/` (top-level snapshot docs) + `assets/moves/vpw2-koc2/source/sources/` (`SOURCES.md` ×2, MS-1) |
| What it is | Fight-move proof evidence (v13/v14 shots + logs, de-duped against S2's manifest) + the moveside `SOURCES.md` pair. Mid-push race: the live fight/move program edited the two top-level snapshot docs DURING the push (Lane A completion, 7,458 clips DONE); the finisher confirmed the landed blobs were the coherent pre-edit snapshot (no torn read), then pushed a fix-up commit refreshing both files to current bytes. These two docs are live program docs — they may drift again before the sweep merges; the PR body says the final version lands at completion. |

## 26. Arena rebrand + brand kit (round 3)

| Item | Detail |
|---|---|
| PR | Bannon **#535** — OPEN + mergeable, handed to sweep |
| Branch / head | `muse/land-arena-rebrand-r3` / `6a81e563ab` |
| Base | `muse/web-upgrade` @ `c5b5d1ab63` at push (base has since moved to `4620264f71` → `d572784c`; PR still mergeable) |
| Files | 53 / 112.5 MB, 53/53 blob SHAs (22 GLBs modified, 30 brand-kit files + 1 handoff doc added, 0 deleted). Largest blob 31.6 MB, no 413. |
| Repo paths | `assets/models/2k26/arena/` (22 rebranded GLBs, same filenames) + `assets/branding/kit/` (30-file brand kit, new dir — coordinator's call per handoff) + `docs/handoffs/arena-rebrand-2026-11-24.md` |
| What it is | Mars's re-brand order (2026-11-23 ~22:31): ALL corporate/WWE branding OUT of the 2K26 arena, replaced with his own brands/universe/games/shows art. 20 GLBs byte-identical pass-through (no branding found); 2 re-skinned: `fleetcenter_ads` (5 ad materials: BANNON / MPersona / JPCW / NWC / AWE replacing Visual Concepts / WWE safety message / Snickers / Minute Maid / WWE logo; 206,124 → 962,788 B) and `wmmr26_sign_01` (BANNON marquee — gold-gradient BANNON + orange triangle + "OFF THE TOP ROPE" subline; 2,785,768 → 1,476,004 B). The sign's 3D WWE "W" relief (87 verts) was flattened to the surface plane + re-UV'd — the ONE geometry repair; everything else is texture-only. All renders eye-checked PASS. |
| Supersedes | The textures lane's corporate-branded `textured/` set was NEVER landed (HOLD ~22:31, then superseded). See `HELD-ITEMS.md` — it must NEVER land. |
| Flags | FleetCenter shells still need decimation before slotting in (true LOD0 ~302k/324k tris each, 2× the 150k budget per shell — the wiring lane decimates). Ring pieces (13 + 4 overlaps) are the Bannon ring re-brand lane's scope, not this set. Stage_Tron screens are blank/off (available surfaces for future show content). |
| Brand kit (round 1, 30 files) | 9 brand ads in both sizes (BANNON, NWC, AWE, JPCW, MPersona, Western Heart, Concrete Dragon, Off the Top Rope books, Shinobi 99) + pulled logos (Bannon key art, AWE/JPCW/NWC) + pulled arenas (incl. the LOCKED NWC boombox arena) + Concrete Dragon screenshot. The ring lane uses repo-pulled art ONLY and generates NOTHING. |

## 27. Brand kit round 2 (round 3)

| Item | Detail |
|---|---|
| PR | Bannon **#567** — OPEN + mergeable, handed to sweep. **Merge AFTER #535**; on an `INDEX.md` conflict, take THIS version (round-2 INDEX is a superset + corrects the WH note). |
| Branch / head | `muse/land-brandkit-round2-r3` / `211b0fb357` |
| Base | `muse/web-upgrade` @ `d572784c` |
| Files | 31 (30 new + `INDEX.md` modified), 31/31 blob SHAs |
| Repo paths | `assets/branding/kit/` (extends the #535 kit: local kit 60 files = 30 new + INDEX modified + 29 byte-identical to #535, verified vs #535 branch blobs) |
| What it is | Mars ordered 7 more brands advertised (2026-11-24 ~00:05): 6 new ads in both sizes (Dreamgirl, Cape Jones, God Molecule, Trippedd, Wizard Gang, mochiichao) + 7 new square sign plates (the 6 + Western Heart) + pulled logos (Dreamgirl ×5, mochiichao leaf) + pulled shows (Dreamgirl cover, Cape Jones title card + chest logo) + pulled games (Western Heart title screen, mochiichao Yogiferno title). Every round-2 piece eye-checked PASS (Wizard Gang subline clipping, mochiichao stray-flame crop, Western Heart sign katakana + sun-disc seam all fixed + re-checked). |
| Notes | Round-2 builder `build_ads2.py` is a tool, not kit content — left in the workdir. The round-1 INDEX note "Western Heart: no repo art exists" is corrected — real WH title art was found in the western-heart repo and pulled. |

## 28. Ports — #538 + #541 to web-upgrade (round 3, sweep-6 steer)

| Item | Detail |
|---|---|
| PRs | Bannon **#553** (port #538 images) — OPEN + mergeable, handed to sweep; Bannon **#555** (port #541 spaces) — OPEN + mergeable, handed to sweep |
| Branches / heads | `muse/port-538-images-webup` / `8abeec53d4`; `muse/port-541-spaces-webup` / `22cfeb0387` |
| Base | `muse/web-upgrade` @ `d572784c` |
| Files | #553: 70, 70/70 blob SHAs. #555: 325, 325/325 blob SHAs. |
| Repo paths | Same paths as #538/#541 (§13, §15), on web-upgrade instead of arcade. |
| What it is | Ported JUST the #538 + #541 changes to web-upgrade as new PRs (NOT a full arcade merge). Pre-push verification: all 395 local files match the arcade branch blobs exactly (0 mismatches); all 6 dest dirs absent on web-upgrade. |
| Not ported | #544 (PC-4 tools) — the parent named only #538 + #541. Flagged as a question — see `OPEN-QUESTIONS.md`. |

## 29. PS2-REC (round 3, inventory reconciliation — the only genuinely new GitHub landing in 106,350 files)

| Item | Detail |
|---|---|
| PR | Bannon **#556** — MERGED 2026-11-24T07:50:41Z → `ba29a16a30` (current arcade head) |
| Branch / head | `muse/land-ps2rec-r3` / `c66a74fc19` |
| Base | `muse/wrestling-arcade` @ `4c182554f5` |
| Files | 5 / 6,248 B, 5/5 blob SHAs |
| Repo paths | `docs/handoffs/ps2-player-push/` (push-record-359 precedent; coordinator ruling D1) |
| What it is | PS2-player HTTPS-stopgap program records: `ps2-https-stopgap/` paths-batch1/2.txt, site snapshot-sync JSON, `verify-render.js` + `ps2-player-push-paths.txt`. |
| Survey | The round-3 inventory reconciliation (106,350 rows blob-hashed vs fresh trees, 0 anomalies, 85/85 spot-checks pass) found only these 5 new GitHub files: ALREADY-IN-REPO 47,691; PLANNED-PC2 27,173; IN-FLIGHT-PC1 19,965; LAND-DRIVE 10,985; SKIP 514; HOLD 15; IN-FLIGHT-OPEN-PR 2. Plan + per-group lists at `survey/round3/inventory/`. |

## 30. This handoff-docs PR (round 3)

| Item | Detail |
|---|---|
| PR | Bannon **#574** — OPEN, base `muse/wrestling-arcade` (created 2026-11-24 ~17:15 EST; head at creation `eaf4cfa71acdb7`; this section filled in by the fix-up commit below it). **Do NOT merge — the coordinator merges arcade PRs after verifying.** |
| Branch | `muse/land-handoffs-round3` (new branch off arcade head `ba29a16a30`, re-checked at push time) |
| Files | 34: 6 fresh docs + 5 Drive manifests + 23 Drive-evidence files |
| Repo paths | `docs/handoffs/round2-round3/` — `ROUND-3-INDEX.md` (this file), `HELD-ITEMS.md`, `DECISIONS.md`, `DRIVE-STATE.md`, `OPEN-QUESTIONS.md`, `PR-INVENTORY.md`; `drive-manifests/` (U2/U4/U5/U6/U7); `drive-evidence/` (the 2K26-source transfer evidence from `lane-drive-complete/evidence/`, incl. `logs/`) |
| What it is | The fresh round-2 + round-3 handoff documentation + the Drive manifests and transfer evidence. Identical copies kept in the workdir at `lane-handoffs-round3/`. |

## Where the surveys live (workdir — not pushed)

| Survey | Workdir | What |
|---|---|---|
| Round 2 S1 creator | `survey/creator/` | 13,693 files / 468 MB GitHub-bound (G1–G4) |
| Round 2 S2 gallery-anim | `survey/gallery-anim/` | 943 GitHub / 3,697 Drive |
| Round 2 S3 games | `survey/games/` | 4,761 GitHub / 13 Drive |
| Round 2 S4 hunts-docs | `survey/hunts-docs/` | 3,125 GitHub (4 PRs) |
| Round 2 S5 vm-cleanup | `survey/vm-cleanup/` | VM + disk-cleanup held items + Drive transfer status |
| Round 3 S1 hidden | `survey/round3/hidden/` | 725 hidden entries; LAND 149 |
| Round 3 S2 images | `survey/round3/images/` | 2,234-row manifest; 418 DUPE |
| Round 3 S3 remainder | `survey/round3/remainder/` | 49,620 GitHub / 10,985 Drive / 5,561 HOLD / 36,773 SKIP |
| Round 3 S4 VM+Drive | `survey/round3/vm-drive/` | VM remainder 158 files; Drive backlog ~13.30 GiB |
| Round 3 inventory reconciliation | `survey/round3/inventory/` | 106,350 rows; only 5 new files (PS2-REC) |
| #166 scope | `lane-scope-166/` | `SCOPE-166.md` + 20,571-row manifest |
