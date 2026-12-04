# PIPELINES — how Bannon builds, checks, and ships

**Repo:** `mhvnsnt/Bannon` (private) · **Purpose:** the build/check/ship pipeline **as it actually is** today. Anything proposed but not real is labelled **PROPOSED**. · **Set up:** 2026-12-04

---

## 1. The build: source → shipped file

Bannon has no `package.json` (verified by code search, 2026-12-04) and no npm build. The "build" is the repo's own source↔shipped discipline:

- **Source end:** `BANNON_v150.src.html` + modules under `src/modules/`.
- **Shipped end:** `BANNON_v150.html` — the single-file game that gets deployed.
- **The law:** LOOK-AT-THE-OTHER-END (in `AGENTS.md`, landed 2026-12-04). Change one end, check the other end in the same job. Never land one without the other.
- **The proof standard:** fold-back — rebuilding the shipped file from source reproduces it byte-for-byte — plus the reconcile check reporting IN SYNC. The 2026-12-04 merge/un-weave landing met this standard (fold-back SHA verified, reconcile IN SYNC, exit 0).
- **Sync hashes:** `.sync_hash_BANNON` and `.sync_hash_CODEDUMMY` at repo root record the sync state for this discipline.

## 2. CI (GitHub Actions — what exists today)

24 workflow files in `.github/workflows/`, verified by directory listing 2026-12-04:

`android.yml`, `autonomous_build.yml`, `build.yml`, `character-video-queue.yml`, `character-videos.yml`, `deletion-guard.yml`, `deploy-vm.yml`, `deploy.yml`, `drive-sync.yml`, `eas_build_deploy.yml`, `game-emulator-ci.yml`, `guard.yml`, `instruction-gate.yml`, `integration-gate.yml`, `integrity.yml`, `keepalive.yml`, `merge-424.yml`, `model-repair-candidates.yml`, `no-deletion-guard.yml`, `pages.yml`, `pr-clean-merge.yml`, `render-video.yml`, `shipping.yml`, `src-dist-sync.yml`, `vm-belt-recon.yml`

The ones that define the ship path:

### `src-dist-sync.yml` — source↔shipped sync check
- Landed 2026-12-04 (commit `ab5f9bbd8e9fca59a664c947c4bb8c75c7e02c85`, owner order).
- Checks that the shipped HTML file matches the built source files, preventing drift between them.
- Whether it has run green on current `main` head `e1de52e` is **not yet recorded** — see `WORK_QUEUE.md` item #3.

### `deploy-vm.yml` — deploy playable build to the Oracle VM
- Deploys to the boss's Oracle Cloud VM (`bannon-oracle-vm`, US East Ashburn) via the self-hosted runner `oracle-bannon`.
- **Current state, honestly:** deploy run #122 (2026-12-04) FAILED with "No space left on device" — the runner crashed writing its own log because the VM disk is full. Issue #248 records the earlier (2026-11-21) incident of the same class and its fix pattern (the workflow now wipes leftovers first, requires 12 GB free, and deletes its checkout at the end with `if: always()`).
- Until a run succeeds on current `main`, the deployed game is an older build, not `e1de52e`.

### `shipping.yml` — shipping gate
- The gate that is currently red on 3 content items (see `WORK_QUEUE.md` item #2): shipped file not ending in `</html>` (pre-existing), 132 phantom clip names with no file, and `assets/js/bannon_kaykit.js` + `bannon_teams.js` referenced but missing.

### Deletion guards
- `deletion-guard.yml` and `no-deletion-guard.yml` both exist — the machine form of the add-only / no-silent-deletion rule. Read the deletion list before every merge regardless.

### The rest
The remaining workflows (build, android, eas, pages, emulator CI, character videos, render-video, drive-sync, keepalive, guards and gates, vm-belt-recon, merge-424, model-repair-candidates, autonomous_build) exist as files; their individual trigger/run state was **not** each verified in this inventory. Do not claim any of them green without seeing a run.

## 3. Release / deploy pipeline

- Ship path today: merge to `main` → `src-dist-sync` check → `deploy-vm` to the Oracle VM → playable link serves from the VM.
- The playable link still served (HTTP 200) during the 2026-11-21 incident per issue #248 — the site stays up on the old build when deploys fail. "Site is up" is therefore **not** proof the new build deployed; the deploy run result is.
- No tagging/release convention was verified in this inventory. `package.json` does not exist, so there is no package version number to cite.

## 4. PROPOSED additions (not real yet — do not cite as gates)

1. **PROPOSED — disk-headroom pre-flight in deploy.** Fail the deploy job early with a clear "VM disk full" message (and the cleanup step) instead of crashing mid-log. The 12 GB-free requirement from the #247-era fix is the starting point; verify it is actually in the current workflow before claiming it.
2. **PROPOSED — checksum manifest check.** After `WORK_QUEUE.md` item #7 lands a committed SHA-256 manifest for large binaries, add a CI step that regenerates and diffs it, like `src-dist-sync` does for the game file.
3. **PROPOSED — workflow inventory pass.** One pass that records, per workflow file in §2: trigger, runner, last run result. 24 workflows with unverified state is how dead gates hide.

Each proposal needs its own PR. Until merged, they are plans, not pipeline.
