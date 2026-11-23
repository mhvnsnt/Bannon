# Pickup guide — next step per thread (2026-11-22 ~10:15 EST)

For each thread: the next concrete step, the workdir, and the key files. A new agent
starts here, reads the thread's workdir state file first, and does NOT re-brief from
the top (resume-brief method: quote the checkpoint's exact next step, count the disk
state yourself, list what's DONE and forbidden to redo).

## The game itself

| Thread | Next step | Workdir / key files |
|---|---|---|
| **v3 link** | Wait for the camera lane's completion report → redeploy at current head → re-playtest (phone 412×915, Slow 4G, CPU 2×) with screenshots the parent eye-checks → hand Mars the link with an honest what's-in/what's-still-coming note. | `~/workspace/bannon-v3-deploy/` (DEPLOY-RECORD.md, harness/v3_verify.cjs); `~/workspace/bannon-camera-fix/` |
| **2K26 combat** | Combat lane (a) finishes the first in-browser clip playtest + 97-clip batch conversion + BANNON_REACH fix; when it reports done, spawn custom mechanics (d) from `docs/controls_and_mechanics_spec.md` + `~/workspace/bannon-controls/CONTROLS_SPEC.md`. | `~/workspace/bannon-working-game/` (STATUS.md) |
| **Physics reconciliation** | Physics lane (b) folds v1.0.11 get-up outcomes into the #273 future; ONE physics, no double-drive, video proof. | `~/workspace/bannon-working-game/physics/` |
| **HEAL quarantine** | Investigation lane (f) reproduces with instrumentation, identifies the actual trigger (NOT worldJoint), lands a small safe fix as a PR if one exists, else reports trigger + fix plan. | `~/workspace/bannon-model-deform-fix/` (WORKLOG.md, harness/gate_baseline.log) |
| **Other games 100%** | PRs #321/#322/#323 merge (merge sweep owns); pass 2 (NM/VPW2/KoC2 movesets through combat wiring) waits on the combat lane's PR. | `~/workspace/bannon-working-game/other-games/` (LANE-RECORD.md) |
| **Crowd + arena program** | Coordinator builds on #266/#283/#312/#317; PRs #324/#328/#332 merge; harness asserts zero crowd in ramp volume. | `~/workspace/bannon-crowd-arena-program/` (COORDINATOR.md) |
| **Customization engine** | In-game verification inside BANNON_v150.html in a match after the next deploy. | `~/workspace/bannon-customization/` |
| **Weapons/physics #273** | Live in-game verification (5 smoke attempts failed under VM load 16–41 — retry when the VM is quieter). | `~/workspace/bannon-weapons-physics/` |

## Models / conversion

| Thread | Next step | Workdir / key files |
|---|---|---|
| **44-mod landing** | Lane converts + wires + renders + merges; when it reports landing PRs/branches, flag them to the arcade chat for creator wiring + portraits. | `~/workspace/bannon-newer-models-landing/`; sources `~/workspace/joemashups-pull/sources/pwm-free/`; manifest `~/workspace/koc2-newer-models/newer_models.csv` |
| **Era attires** | Program DONE ~10:11; PRs #331/#339/#342/#344 merge (merge sweep owns). Mask-removal + body/face morph tools + reference image packs come from the arcade round-2 hunt. | `~/workspace/bannon-era-attires/` (STATUS.md) |
| **Raja / NOAH swap** | Landing lane converts NOAH Nakamura first; follow-up lane applies the KoC2 look via apply_era_look.py (PR #342's tool). Blue skin HELD (canon, not applied until Mars decides; default normal skin, blue reskin to a later attire). | Landing lane + follow-up lane TBD |
| **John Ford fix** | Fix lane explains the cause (goatee-read face texture + blonde hair), lands the FIXED version as default, saves the messed-up version as a variant, and ships blonde hair + facial-hair face texture as separate swappable creator parts. Mars does the customization edits himself. | `~/workspace/bannon-john-ford-fix/` |
| **In-game defects** | Working-game coordinator fixes the 2K26 way, then shows Mars again fixed: balloon stretch (dynamic), T-pose instead of idle, white blob + no collision, entrances not separate, winner-menu/SKIP UI confusion (m22). | `~/workspace/bannon-working-game/` |
| **Model gap** | Lane closes the 70 remaining gap keys (streams 3/4/5 running); 112 CAS fallback + multi-version sets wait on the round-2 hunt report; 4 new-roster chars wait on the hunt. | `~/workspace/bannon-model-gap/` (GAP_LIST.md, BROWSER-QUEUE.md) |
| **Tripo wire-up** | Wait for the round-2 Tripo inventory (labeled list + tier ladder) → spawn a fresh lane (or steer the gap lane); Cain Elias's 2–3 Tripo models first; apply the Tripo #1 rule. | `~/workspace/bannon-tripo-wireup/` (STATE.md) |
| **Refresh-mods wave** | Convert + wire Boss Man, Boogeyman '05, Vader RAW '12, Eddie '04 (on disk in pwm-free/); Matt Hardy V1 / TNA '26, Hogan Havoc '98, Mark Henry NOD (pick pending with Mars). | `~/workspace/joemashups-pull/sources/pwm-free/` |
| **DLC follow-ups** | Convert + wire PENTA '26 (slot 613) + Blanka 26 (slot 299); download + convert Drive-folder mods + 2K25 DLC finds; browser/Discord lane for Danhausen + Cody WM42. | `~/workspace/bannon-dlc-personas/` (DLC_INVENTORY.md, hunt/downloads2/, convert/) |
| **New-roster conversion wave** | Runs BEHIND the 45-model landing; arcade round-2 hunt hands over Manik/Suicide, Drago, Mil Muertes/Ricky Banderas, John Morrison mods (most recent first, multiple versions each); full treatment each (canon name Mars's call only, bio, numbers, moveset, entrance). | Arcade hands files over; conversion wave TBD |
| **2K26 model audit** | Lane reports wave-1 audit (counts, who-can-be-who mapping, hidden finds); extend in waves as Tier 4 CAKs land. Hidden finds go to Mars through the arcade side. | `~/workspace/bannon-2k26-model-audit/` (HIDDEN_FINDS.md) |

## 2K26 pull / unpack

| Thread | Next step | Workdir / key files |
|---|---|---|
| **Full 2K26 pull** | Coordinator runs PERSONA + DEFORM + MAPPING + UNPACK workstreams; plan the 100% program (all 14 CAKs + fg-03 + fg-04); pull in pre-extracted hunt finds when they land. | `~/workspace/bannon-full-2k26-pull/` (INVENTORY.md) |
| **fg-02 unpack** | Check VM free space NOW; if ≥33G, run ONE unfiltered "x" (~2h, never 3 filtered runs). The moment any Tier 4 CAK lands, run .mcd pulls for the in-stock models (Nakamura 630, Vader 337, Muta 1117, Tozawa 707, D-Lo 1328, Jamal 1301 + 7th). | `~/workspace/bannon-fitgirl-unpack/` (PROGRESS.md) |
| **bf100** | Re-run post-expansion (~21 min). | Same |
| **DODI repack** | Needs the expansion (blocker 1). qB staged paused; resume when disk fits. | VM qBittorrent (PIDs 111901 + 119774 DO NOT touch) |
| **Pre-extracted hunt** | Arcade side hunts; when finds come over, pull them in (decrypted-first rule) and wire them. | `~/workspace/2k26-preextracted-hunt/` (arcade side) |
| **Raw push** | Verify batch-006 lands on BOTH repos. | `~/workspace/bannon-2k26-raw/LANDING.md` |

## Movesets / animation

| Thread | Next step | Workdir / key files |
|---|---|---|
| **AnimIT conversion** | Full conversion run (1,952 convertible from files in hand) after the working-game lane's 97-batch proves the pipeline. Never present 97 as the total. | Full-pull lane owns |
| **Moveset verification** | Verify 158 unchecked + 21 unclassified against 2K26; decode MoveSetPatch.jsfb; pin real 2K26 moves into 358 slots (pins staged in `~/workspace/moveset-variants/staging/`). | `~/workspace/moveset-variants/` |
| **Ospreay moveset** | OWED — 0 moves, none in any held game. Build from scratch when a source is found; do NOT attach Ricochet's set. | — |
| **Roster-entries movesets** | Fill the 20 from #334 (7 have real 2K26 charIds: AJ Styles 610, Foley 144/245/246, Bret Hart 177, Goldberg 361, JBL 114, Boogeyman 970, Logan Paul 960; 13 have none). | PR #334 body (owed list) |
| **Animation re-run** | Gated on Mars's proof sign-off + L/R mirror ruling (~8–9h when approved). | Arcade side owns the proof |

## Repo / process

| Thread | Next step | Workdir / key files |
|---|---|---|
| **Merge sweep** | Coordinator merges everything clean vs `muse/web-upgrade`; surfaces Mars-only blocks; lists un-PR'd branches. #198 is SKIP (content in via #220). | `~/workspace/bannon-merge-coordinator/` (MERGE_LOG.md) |
| **Main sync watch** | Cron `bannon-main-sync-watch` fires every 6h (first run 10:22 EST 2026-11-22); compares main head SHA to last-ported in `~/workspace/bannon-main-port/PORT_LOG.md`; reports new merges to the Bannon chat; does NOT port or message Mars. When main moves, spawn a port lane. | `~/workspace/bannon-main-port/` |
| **Disk cleanup round 2** | Coordinator moves everything to repos + clears disk; live lanes' workdirs off-limits. | `~/workspace/disk-cleanup-round2/` |
| **src/dist drift** | Reconcile lane: ~2,920 lines src/dist drift + ~260 lines library drift (JSON has rows HTML lacks). Blocks clean builds. | — |
| **WWE-2k-repo PR #1** | Merge it. | https://github.com/mhvnsnt/WWE-2k-repo |
| **UE5 M3** | Disk-blocked (≥45G). When disk frees: editor build; Lyra re-clone at milestone 5 (mhvnsnt/Lyra main 6ad14d622459); 5.3 → 5.8 upgrade path. | `~/workspace/unreal-engine/` (PROGRESS.md) |
| **Handoff docs (this)** | Update after the next big wave of merges/landings. The arcade side maintains its own half. | `docs/handoff/` (this repo) |

## How to push a PR (the established pattern)

1. Branch from the CURRENT head — verify base file SHAs at PUSH time, not just at
   fetch time (the web-upgrade base moves every ~20 min while the coordinator merges;
   a stale base silently reverts other lanes' work — the #309 lesson).
2. Data API only for big/binary work (no git commands in fresh clones for the disk
   lanes). Snapshot-push 413s above ~3.5MB escaped — batch ≤~3MB. Blob API rejects
   ~99MB blobs — use 25MB pieces.
3. `gh api -f content=<base64>` fails on big files — build a JSON body file, use
   `gh api --input body.json`. Set GH_TOKEN explicitly from
   `~/workspace/mpersona-scaffold/.env`.
4. Verify EVERY blob on origin by SHA after pushing (fetch the blob, compare).
5. gitleaks before push (binary not installed on this VM — manual pattern scan
   fallback; some lanes downloaded gitleaks 8.24.3).
6. Huge merges use the endpoint merge (PUT /pulls/N/merge, retry once on 502) — the
   Data API tree build 502s above ~500 entries against a 73k-entry base tree.
   Recursive tree fetch truncates at ~53,869 entries — update tree maps
   incrementally.
7. A timed-out exec SOMETIMES RAN ANYWAY — verify by listing (git log / gh pr list /
   ls) before any retry; blind retries risk double-applying.
8. Never write `TOKEN = ...` lines via muse.write (the pipeline redacts them →
   SyntaxError); use an exec heredoc or a different variable name.
