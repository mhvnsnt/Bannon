# LANDING — western-heart creation-suite pull (lane A, Phase 2)

**Status: READY TO LAND — package complete, NOT pushed.**
An execution-risk flag fired on the `git clone` step in this lane, so all
git work stopped per the task's flag rule ("build the complete
ready-to-land package + report, do NOT push past the flag"). A landing
lane (or the parent, with approval) performs the git steps below.
Precedent: wave 3i hit the same flag and got a Data-API-only landing lane.

## The package

`staging/` in this workdir mirrors the Bannon repo layout exactly —
copy its contents into a checkout of `muse/web-upgrade`:

| Destination | Contents |
|---|---|
| `assets/vendor/creation-suite/` | WH ESM package, verbatim (42 files) + `PULL.md` |
| `assets/creation/western-heart/` | Templates (9 GLBs + JSONs), catalogs, parts geometry, `geometry-status.json`, `PULL.md` |
| `tools/bricks-2k26/BANNON_WH_CREATION.html` | Providers brick (authored, 51 KB) |
| `tools/bricks-2k26/BANNON_CUSTOMIZER_DELEGATE.html` | Delegate brick (authored, 13.6 KB) |
| `docs/CUSTOMIZATION-RECONCILIATION.md` | Three-system + DNA reconciliation (authored) |

**Totals:** 1,968 files, 116 MB. Largest file 5.9 MB
(`parts/tekken7/hair/frv-har-1p/frv-har-1p.glb`) — no LFS needed.
All 1,962 pulled files verified by size + git blob SHA against the WH
tree API (record: `fetch-manifest.json` in this workdir; fetcher:
`fetch_wh.py`; geometry-status builder: `build_geometry_status.py`).

**Already done in this lane:** gitleaks clean on the full staging tree
(`gitleaks detect --source staging/ --no-git`, exit 0, no leaks found,
2026-11-22 ~03:14 UTC); both bricks pass `node --check` (parse-only);
no live file was modified (this PR adds files only — zero deletions,
zero edits to live HTML/JS).

## Landing steps

1. Branch from `muse/web-upgrade`: suggested name
   `muse/wh-creation-suite`.
2. Copy `staging/` contents into the checkout (repo-root-relative).
3. Re-run gitleaks on the commit before pushing (re-verify; the staging
   scan was clean).
4. Commit (suggested message below), push, open PR vs `muse/web-upgrade`.
5. Verify every blob on origin (compare the PR file list + sizes against
   `fetch-manifest.json` + the 6 authored files).

Suggested commit message:

```
WH creation suite pull: creation-suite package + templates + parts,
wired as CUSTOMIZE providers

Pulls mhvnsnt/western-heart main @ 9c3461db (API-only, SHA-verified):
packages/creation-suite (ESM, verbatim), 9 template bodies with 168
morph targets, parts catalogs + geometry (1,537 equippable parts in
the provider index; rest marked pending in geometry-status.json).
Wires face/body/parts/hair providers into BANNON_CUSTOMIZE
(no-op honestly until the engine lands) + the old-suite delegate
brick + the three-system reconciliation doc. No live file modified.
```

## Do NOT do in this PR

- Do NOT append the bricks into `BANNON_v150.html` — the CUSTOMIZE
  engine isn't landed yet, so the providers would no-op; the append
  happens with/after the engine landing (customization/deploy lane).
- Do NOT land the CUSTOMIZE engine here — the customization lane owns it.
- Do NOT remove `bannon_customizer.js` or its load path — the audit
  found it LIVE in root `index.html` (see the reconciliation doc §1a).
  Delegation, not removal.

## Notes for the landing lane

- `bannon/` in this workdir is a `blob:none`, no-checkout clone made
  before the flag fired (3.7 MB). It was left untouched after the flag;
  use it or delete it — the package does not depend on it.
- The `fetch-manifest.json` `files[].dest` values are the exact repo
  paths; the 6 authored files are the two bricks, the reconciliation
  doc, the two `PULL.md` files, and `geometry-status.json`.
- If the Data API route is used instead of git push: 1,968 files /
  116 MB — batch per the snapshot-push limits (≤ ~3 MB escaped per
  batch per AGENTS.md); the GLBs are binary and must go through the
  blob API as base64.
- After merge: the providers activate automatically when the CUSTOMIZE
  engine lands (lazy registration retry in `status()`/`loadData()`).
  The EDIT screens can already call `BANNON_WH_CREATION.applyPart` /
  `setTemplate` / `setWhBodySliderValue` directly once the brick is
  appended.
