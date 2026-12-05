# UE5 Editor Build (M3a) — Report

**Date:** 2026-12-04 (UTC times). **Lane:** editor-build monitor (M3a).
**Outcome: STOPPED CLEANLY — disk gate re-closed mid-build. Not a build failure, not complete. Resumable.**

## Outcome in one paragraph

The gate was open at launch (headroom 45,142,940 KB). The build launched, hit a wrong-target bug in the first two attempts (fixed — see below), then compiled steadily to **339/5718 actions**. A **VM reboot (~22:48–22:56 UTC) killed the loop, the watchdog, and UBT**. On relaunch the gate was **closed**: the build had consumed ~3.26 GB, headroom was **41,878,323 KB**, shortfall **3,121,677 KB (~3.12 GB)** vs the 45 GB floor. Per the task instructions the loop was **not forced** and nothing was cleared. The build stopped cleanly with all progress preserved (Intermediate 2,585,480 KB on disk; UBT is incremental, resumes ~339/5718). The watchdog is still running and will auto-relaunch the loop the moment headroom reaches 45 GB.

## Timeline (UTC)

| Time | Event |
|---|---|
| 22:31 | Gate re-verified by this lane: `du -s --apparent-size ~/workspace` = 97,857,060 KB → headroom **45,142,940 KB** (margin ~143 MB). Loop launched (setsid nohup ./run-build-editor.sh; PIDs 47075/47101). |
| 22:31–22:32 | Attempt 1 exited 8 in 4.67 s; attempt 2 exited 8 in 2.95 s. `Result: Failed (RulesError)` — "Couldn't find target rules file for target 'UE5Editor'". |
| 22:32–22:33 | **Root cause found + fixed** (see below). Loop killed, script corrected, loop relaunched. |
| 22:33 | New attempt 1 (correct target) starts. Headroom 45,142,860 KB. |
| 22:39 | Check: **[7/5718]**, loop + watchdog alive, load ~2. |
| 22:48 | Check: **[267/5718]**, headroom **41,939,186 KB** (used 101,060,814 KB) — build had consumed ~3.2 GB in ~15 min. |
| ~22:48–22:56 | **VM reboot.** Monitoring exec died mid-sleep; runtime restart noticed. Uptime 0 min at 22:56:46. Loop, watchdog, UBT all dead. Attempt-1 log ends at **[339/5718] Compile Module.Core.13.cpp**. |
| 22:56–22:58 | Recovery: attempt-1 log preserved as `logs/build-editor-attempt-1-pre-reboot-2233.log`; PROGRESS.md entry appended; relaunch helper run — **refused: gate closed** (headroom 41,878,323 KB < 45,000,000 KB). Watchdog relaunched (PID 2354). |
| ~23:00 | Fresh verification: headroom still **41,878,323 KB**, shortfall **3,121,677 KB**. Loop dead, watchdog alive, binary not built. **Stop cleanly, report.** |

## The wrong-target bug (fixed)

The build command in `run-build-editor.sh` used target **`UE5Editor`**, which does not exist in UE 5.8 — the editor target is **`UnrealEditor`** (`Engine/Source/UnrealEditor.Target.cs` present; GPF Makefile target is `UnrealEditor-Linux-Development`; the script's own success check already looked for `Engine/Binaries/Linux/UnrealEditor`). The wrong name was baked in since Nov 21 (script + PROGRESS.md + INTEGRATION.md + the coordinator brief) and never hit before because M3 never ran — it was always disk-gated. **Fix applied:** `run-build-editor.sh` lines 2/58/59 corrected `UE5Editor` → `UnrealEditor`; `INTEGRATION.md:402` corrected the same way. PROGRESS.md history entries left as-is; the correction is recorded in the M3a entries. Failed attempt logs kept: `logs/build-editor-attempt-1.log` (old, overwritten by the relaunch — full contents in the lane's context + PROGRESS.md) and `logs/build-editor-attempt-2.log` (same RulesError).

## Disk numbers (all `du --apparent-size`, KB logical; quota 143,000,000 KB)

| Moment | Used | Headroom | Note |
|---|---|---|---|
| 22:31 launch | 97,857,060 | 45,142,940 | Gate open, margin 142,940 KB |
| 22:33 attempt-1 restart | — | 45,142,860 | |
| 22:48 check | 101,060,814 | 41,939,186 | Build consumed ~3.20 GB in ~15 min (~188 MB/min, PCH-heavy early phase) |
| 22:58 relaunch attempt | 101,121,677 | 41,878,323 | **Gate closed** |
| ~23:00 final verify | 101,121,677 | 41,878,323 | Stable — no other lane growing the workspace right now |

- **Shortfall vs the 45 GB floor: 3,121,677 KB (~3.12 GB).**
- **Intermediate on disk: 2,585,480 KB** (~2.6 GB) — the compiled objects, preserved.
- **Progress: 339/5718 actions (5.9%).**
- Forward estimate: the early ~188 MB/min rate is PCH-inflated (the first actions include the huge PCH objects); remaining ~5,379 actions will need roughly tens of GB more. Freeing only the 3.12 GB shortfall reopens the gate but leaves almost no margin — **recommend the disk-clear lane free 5–10 GB** so the build has real room.

## What unblocks the build

A disk-clear lane frees ≥3.12 GB logical (5–10 GB recommended). Then either:
- the **watchdog auto-resumes** (see below), or
- run `./logs/relaunch-build-loop.sh` from `~/workspace/unreal-engine/` — it re-checks the 45 GB gate itself (refuses if closed), then launches the loop, which runs `Build.sh UnrealEditor Linux Development -MaxParallelActions=2`. UBT resumes incrementally from ~339/5718.

Do **not** bypass the gate by editing the floor or launching Build.sh directly — that is forcing it, and an EDQUOT mid-build fails all writes on /home/hatch and breaks every other lane.

## Watchdog (left running)

- `logs/build-watchdog.sh` (PID 2354, relaunched 22:58 UTC) checks every 5 min: if the loop is dead and M3 is not complete, it calls `logs/relaunch-build-loop.sh`, which enforces the same 45 GB gate and a mkdir lock so two loops never run at once. It exits when `MILESTONE 3 COMPLETE` appears in the loop log. Heartbeat with headroom every ~30 min in `logs/build-watchdog.log`.
- **To stop it:** `pkill -f 'build-watchdog'` (bracket trick: `pkill -f 'build-watchdo[g]'`). The build loop itself is already dead; nothing else needs stopping.

## Files / resume state

- Workdir: `~/workspace/unreal-engine/`
- Loop: `run-build-editor.sh` (fixed target); helper: `logs/relaunch-build-loop.sh`; watchdog: `logs/build-watchdog.sh`
- Logs: `logs/build-editor-loop.log` (attempt history), `logs/build-editor-attempt-1.log` (current invocation's attempt 1, overwritten on relaunch), `logs/build-editor-attempt-1-pre-reboot-2233.log` (preserved 339/5718 log), `logs/build-editor-attempt-2.log` (RulesError evidence), `logs/build-watchdog.log`
- Progress: `PROGRESS.md` (M3a launch + wrong-target fix + reboot entries appended 2026-12-04)
- Success criteria (unchanged): `Engine/Binaries/Linux/UnrealEditor` exists and `--help` runs — **not built yet**.

## What this lane did not do

- Did not force the gate, did not clear anything, did not merge/push/deploy, did not touch anything outside `~/workspace/unreal-engine/` (except reading the disk-clear report path named in the brief — not needed; the gate numbers speak for themselves).
