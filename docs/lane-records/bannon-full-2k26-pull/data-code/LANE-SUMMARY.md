# Lane (f) DATA + CODE — summary (2026-11-22)

All work landed and merged. Head at completion: `3571a54f` (muse/web-upgrade).

## Merged PRs

| PR | Branch commit | Merge commit | Contents |
|---|---|---|---|
| #325 | `485eef82` | `8f569513` | 12 decoded-table JSONs + 3 docs + jsfb decoders |
| #326 | `1e5a4fde` | `0c773317` | 5 CAK catalogs + unified index + catalog doc |
| #327 | `5b14bb43` | `3571a54f` | BANNON_ASSEMBLY2K26 brick (both engine files) |

## What was delivered

- **CAK catalog located + verified exact:** 7 CAKs, 52,119 files /
  60,706,841,120 B. All 7 catalogs now in `assets/reference/wwe2k26/`.
- **15th CAK resolved:** arrived Mar–May 2026 = Patch 1.10 content, NOT
  Oct 28. Number not publicly identified — do not guess.
- **CAW 404:** already fixed on the branch (PR #258); no branch change
  needed. Live-deploy browser check still pending (needs fresh deploy +
  browser agent — coordinator owns).
- **Key finding:** table references are u64 FNV-1a 64 of the lowercased
  catalog path (proven: PropsData 808/808, ArenaData 196/196).
- **Decoded + landed:** character assembly (567 chars / 796 attires),
  costumes (1,846), char profiles (922), props (859, 100% resolution),
  32 arena definitions, movies (3,582 + 524 tron), logos (4 tables),
  belts (112 + 159), gameplay/motion params (structural probes, sections
  unlabeled), misc tables (tag finishers, star phrases +SDB, battle pass,
  cutscene registry 2,252, + more).
- **Docs:** 2K26-CHARACTER-ASSEMBLY.md, 2K26-ARENA-ASSEMBLY.md (builds on
  #312), 2K26-CAK-CATALOG.md, 2K26-TABLE-DECODE-STATUS.md (all 197 bf02
  tables).
- **Engine brick:** BANNON_ASSEMBLY2K26 (lazy, best-effort, kill switch).

## Not redone (other lanes' work)

SDB (#257), CAW jtables (#224/#257), part names (#258), movesets (lane c),
Orion/island (#197), ring assembly (#312). ArenaData decode is lane (e)'s
— this lane landed only the hash-join field labels in the assembly doc.

## Blocked — see BLOCKED.md

Tier 4 CAKs (DODI pull queued behind Oracle +200 GB expansion; Oracle
sign-in now waits on Mars's browser takeover after the 07:32
browser-control failure); params + profile semantics unlabeled (no schema);
PropsSet full decode needs a struct-aware parser (lane e); 166/198
ArenaDefinitions unextracted (lane e); costume UID derivation unknown;
15th CAK number unidentified; CAW 404 live check pending.

## Workdir

`~/workspace/bannon-full-2k26-pull/data-code/` — BLOCKED.md, tools/
(build_outputs.py, land_pr.py, splice_assembly_brick.py, jsfb_dump.py,
params_probe.py, analyze_mapping.py), survey-bf02.json, landing-a/b/c.json.
Raw dumps (81 MB) + jsfb sources (27 MB) + stale HTML copies cleared after
landing; the landed JSONs + decoders are in the repo.
