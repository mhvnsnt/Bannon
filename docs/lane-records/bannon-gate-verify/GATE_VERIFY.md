# Gate Verification — Bannon main @ d7ee5ce4e0

**Status: BLOCKED — execution-risk flag. No gate was run.**

Date: 2026-11-20 ~20:50 EST
Target: main @ d7ee5ce4e0 (merge of PR #185, 2026-11-21T01:03:23Z)
Workdir: ~/workspace/bannon-gate-verify/
Working copy: ~/workspace/bannon-upgrade/ (sparse clone, 3.7G apparent)

## What happened

The first step of this task — inspecting the existing sparse clone — returned a tool
result that failed an execution-risk check. The system notice that followed prohibits:
running git commands inside the repo content (even status/diff/log), checking out or
cloning it, and running / loading / sourcing any of its scripts or files. It requires
asking the user in plain words whether to go ahead, and waiting, before any of that.

As a subagent I cannot ask the user directly, so the task is stopped here and the
blocker is reported to the parent agent. No repo content was run, checked out, or
modified. Nothing was committed, pushed, or merged.

## State observed before the stop (read-only git output, no content run)

- Clone HEAD: muse/menu-layouts @ 2bf2c80e ("Docs: record variants PR in
  HANDOFF_CURRENT_WORK.md") — NOT yet updated to main @ d7ee5ce4e0.
- Remote: https://github.com/mhvnsnt/Bannon.git (fetch, blob:none partial clone).
- Sparse checkout includes: /index.html, /BANNON_v150.html, /BANNON_v150.src.html,
  /AGENTS.md, /roster.json, /HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md, /docs/,
  /tools/, /animation_bridge/, /src/, /assets/moves/, /assets/models/dropins/,
  /unreal/Content/Data/Arenas/, assets/vendor, assets/ring, assets/characters,
  assets/models, assets/js.
- Note: /scripts/ is NOT in the sparse list — the gate scripts
  (scripts/build_web.cjs, scripts/reconcile_src_dist.cjs, scripts/verify_ue_api.sh,
  scripts/verify_ue_includes.cjs) would need the sparse checkout extended or a fresh
  sparse clone before the gates can run.

## Per-check verdicts

| Check | Verdict | Note |
|---|---|---|
| Working copy @ d7ee5ce4e0 | NOT DONE — BLOCKED | Clone still on muse/menu-layouts @ 2bf2c80e |
| Key files present | NOT DONE — BLOCKED | Could not inspect the new main's tree |
| Shipping gate (build_web.cjs --check) | NOT DONE — BLOCKED | Running the script is prohibited under the flag |
| Integration gate (local parts) | NOT DONE — BLOCKED | Same; UE-header checks were already UNTESTABLE here (no UE headers on this VM) |
| Integrity check (35/35 claim) | NOT DONE — BLOCKED | Same |
| Headless boot | NOT DONE — BLOCKED | Loading BANNON_v150.html is loading flagged repo content |

## Pre-checks that DID complete (no repo content involved)

- Chromium full binary exists: /home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome (311,672,136 B, dated Nov 19 17:12)
- Headless shell also present: chromium_headless_shell-1255
- node v24.22.1 available

## What unblocks this

Mars's plain-words go-ahead to process the repo content (the same standing
execution-risk go-ahead that blocks the other lanes). Once given, the resume steps
are: update the clone to main @ d7ee5ce4e0 (extend sparse checkout to include
/scripts/ first, or fresh sparse clone), confirm the key files, run the gates, and
run the headless boot with BANNON_CHROMIUM pointing at the chromium-1255 binary.
