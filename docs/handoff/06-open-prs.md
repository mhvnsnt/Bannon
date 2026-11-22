# Open PRs vs `muse/web-upgrade` (verified 2026-11-22 ~10:15 EST)

A merge sweep is running under Mars's "don't hold any work hostage" order — it owns
the sequencing. This table is the sweep's input snapshot. Re-list before acting; the
queue moves fast.

| PR | Title | Branch | Files | Diff | Mergeable | Notes |
|---|---|---|---|---|---|---|
| #344 | Docs: era-attires-on-modern-models pipeline | muse/era-attires-pipeline-doc | 1 | +154/−0 | true | Docs only. Era-attires lane. |
| #342 | Era attires: Nakamura — 2K23 port + KoC2 Era 2004 (test case 1) | muse/era-attires-nakamura | 8 | +425/−5 | true | Era-attires lane. |
| #341 | Wire The Dogg, Jett Gnarly, Luna Gnarly + Chief Red Cloud to live models | muse/model-gap-wiring | 3 | +106/−12 | true | Model-gap lane stream 1. Base c1ad11da. |
| #339 | Black Tiger (Onyx Stripe, canon #234) — era attire on 2K22 Eddie base | muse/era-attires-black-tiger | 6 | +75/−5 | true | Era-attires lane. |
| #332 | Crowd upgrade: ALL 14 real 2K26 bodies, 2k-real is the default crowd | muse/web-upgrade-2kcrowd-all14 | 126 | +1,137/−424 | true | Crowd/arena program. Largest open PR by files. |
| #331 | Era attires: VADER (Mammoth) + VPW2 2000 attire | muse/era-attires-vader | 5 | +74/−5 | unknown | Era-attires lane. Re-check mergeable (GitHub may still be computing). |
| #328 | Crowd placement fix: audience seats only, ramp CLEAR | muse/web-upgrade-crowd-placement-fix | 5 | +1,844/−0 | true | Crowd/arena program. |
| #324 | Finished arena + show for every show in the books (7 weekly shows) | muse/book-shows-2k26 | 23 | +5,846/−0 | true | Crowd/arena program. |
| #323 | Other games 100%: vendor Jolt 1.1.1 + three-mesh-bvh 0.7.8 (C2 follow-ups) | muse/other-games-vendor-physics | 8 | +10,406/−0 | true | Working-game program (other games). |
| #322 | Other games 100%: splice the 10 PPP/M-Hero modules into the dist (#300 live) | muse/other-games-ppp-dist | 1 | +9,038/−0 | unknown | Working-game program. Re-check mergeable. |
| #321 | Other games 100%: wire the tree-only bricks live — retarget auto-wire, hair, creation | muse/other-games-wire-bricks | 3 | +20,976/−0 | true | Working-game program. Base ff2adb6a; head has moved — no rebase needed per the lane. |
| #198 | JOEMASHUPS 2K26 mods — 23 free mods wired in, fully textured, render-fixed | muse/joemashups-2k26 | 49 | +6,737/−1,309 | unknown | **SKIP — do NOT merge.** Content is in via #220. Stays open as a record only. |

## Merge rules that apply to this sweep

- **Merge-it-yourself** for clean PRs (mergeable, CI green, no-deletion guard clean,
  gitleaks clean, build passes). A red, conflicting, or lossy PR stays OPEN with a
  comment naming the blocker.
- **CI caveat:** repo-wide CI fails on billing before the first step (runner_id 0,
  empty logs) — "unstable" on these PRs is the chronic repo-wide failure, NOT the
  PR's code. Read the annotation before diagnosing any CI failure.
- **Anti-clobber:** read each PR's deletion list against its task description before
  merging. Unexplained deletions block the merge. #332 has −424 deletions — verify
  they're the intended procedural-crowd removals, not collateral.
- **Base drift:** the web-upgrade base moves every ~20 min while the coordinator
  merges. Verify base file SHAs at PUSH time. A PR whose base moved may need its
  engine files re-generated on the new head (the #309 lesson — a stale push silently
  reverted the #303 brick).
- **Generated-section rule:** when both sides regenerated the library/defaults/alts
  sections in different orders, rebuild the generated sections STRUCTURALLY (union by
  key from ours + theirs, splice the whole block) — per-conflict dispatch introduces
  duplicate rows. Splice latest-first by ACTUAL span position (the dist inlines
  modules, so sections are NOT in lib<defs<alts order). Consult the BASE: rows in
  theirs+base but not in ours were REMOVED by ours — only add theirs' rows that are
  in NEITHER ours NOR base.
- **NEW_CANON unions** insert ONLY lines introducing a NEW key, then assert no
  duplicates. Alts rows for MERGED (changed) entries must be REGENERATED from the
  merged JSON. DEF/LIB regexes must handle `\'` in names (TITUS O\'NEIL, STING \'89).
- **A "union converter" PR can be STALE** — always diff the PR's converter against the
  LIVE head (the #313 lesson: theirs carried only the wave-3h 2-layout BONE detection
  and would have regressed the head's wave-3i 3-variant detection + BLENDINDICES skin
  path + OOM cap).
- **Compare API truncates at 300 files** — verify file SHAs directly, never trust the
  compare file list for big PRs. It 422s across the #304 bulk — verify ancestry by
  commit inspection instead.
- **The merged-flag assertion can false-fail ~15–25s after the ref updates** —
  re-check before treating a merge as failed.
- **Minimal base maps cause FALSE conflicts** (a file absent from the map reads as
  base=None). Dupe checks must compare SETS, never set-built lists (nondeterministic
  order).
- **#251's Miz-default ruling** (Mars: old-school Miz '09 is the default, NOT '26) was
  the standing example of a Mars-only block — #251 itself has since MERGED. If a PR
  in this sweep is blocked on a decision only Mars can make, leave it open with a
  clear note of the decision needed and report it to the parent — do NOT stall the
  rest on it.
