# Bannon — Redeploy checklist (PR #424 / append_all.py)

VM: 132.145.194.139 — live build `http://132.145.194.139/bannon/BANNON_v150.html`
Branch: `muse/web-upgrade`. Script: `tools/bricks-2k26/append_all.py` (PR #417 — the runbook).
**Run `append_all.py` ONLY. Do NOT run `append_bricks_FIXED.py` alongside it.**

Status at writing (2026-11-23 ~05:38 EST, verified in simulation + live curl):
- Live build is STILL stale: HTTP 200, 5,614,597 B, Last-Modified 2026-11-22 16:49:46 GMT,
  sha256 `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c`.
- Simulation (fresh pre-append copy, real live engine + real bricks) proves the append:
  `--check` 14 append / 1 replace / 8 present per engine; run 1 appended 14, replaced 1,
  skipped 8; runs 2 and 3 no-op; final engine 6,139,515 B,
  sha256 `8405236aa636d7d781d2f3e4586c236acc8002726a11c5e23544d30b6a27deca`.
- Full simulation record: `~/workspace/bannon-424-reconcile/append-check.md`

## 0. Blocker — read first

- [ ] **PR #424 sync is blocked (mergeable DIRTY).** Resolve the #424 sync conflict first;
      the append below lands on `muse/web-upgrade` and must not be pushed through a dirty sync.
- [ ] **This sandbox cannot do the real run, redeploy, or census.** Verified 2026-11-23:
      `which oci` → not found, `~/.oci/` does not exist, and an SSH attempt to the VM
      is reset by the egress proxy (`Connection reset by 198.19.0.1 port 3128`, exit 255).
      The real append / redeploy / phone census must run from a machine with SSH/OCI
      access to 132.145.194.139 (the VM lane). Do NOT fake any of these steps.

## 1. Checkout (VM lane / checkout machine)

- [ ] `git checkout muse/web-upgrade` (PR #417 merged in; at or after the #409 merge 2026-11-23T01:20:25Z)
- [ ] `git pull origin muse/web-upgrade`
- [ ] `git status --short` — must be clean; `BANNON_v150.html` present
- [ ] `ls assets/moves/2k26/clips-animit/*.json | wc -l` — expect 232 clip JSONs + `clips-manifest.json`
      (sim used 233 `*.json` total: 232 stand-in clips + manifest; guard needs ≥ 200)

## 2. Append — dry run first, always

- [ ] `python3 tools/bricks-2k26/append_all.py --check`
      Expect, **per engine** (`BANNON_v150.html` and `BANNON_v150.src.html`):
      `14 would append, 1 would replace, 8 present`
      (MOVESET / HIDDEN / RING print `SKIP (not landed yet)` — that is correct.)
      If the counts differ, STOP and report the diff — do not proceed.

## 3. Append — real run + idempotency proof

- [ ] `python3 tools/bricks-2k26/append_all.py`
      Expect, per engine: `appended 14, replaced 1, skipped 8, sha256=8405236aa636d7d7`
- [ ] `python3 tools/bricks-2k26/append_all.py` (second run)
      Expect, per engine: `no changes (23 already present)` and sha256 UNCHANGED.
      If it changes anything, STOP, do not redeploy, report the diff.

## 4. Verify the appended engines (before committing)

- [ ] `sha256sum BANNON_v150.html BANNON_v150.src.html`
      Expect both: `8405236aa636d7d781d2f3e4586c236acc8002726a11c5e23544d30b6a27deca`
- [ ] `stat -c '%n %s' BANNON_v150.html BANNON_v150.src.html` — expect 6,139,515 B each
- [ ] Every marker exactly x1 (each line must print `1`):
      ```bash
      for m in "BANNON_2K26_TIER0" "BANNON · SHOW MODE WIRING" "BANNON · BRAWL ARENAS" \
               "BANNON · CHOOSABLE 2K26" "BANNON · CHOOSABLE CREATION" "BANNON · CHOOSABLE CATALOGS" \
               "BANNON · 2K26 CLIPS" "BANNON · CAW INFINITE" "BANNON · 2K26 CREATION —"; do
        echo -n "$m: "; grep -c -- "$m" BANNON_v150.html
      done
      grep -c "BANNON_CLIPS2K26 v1.1.0" BANNON_v150.html   # expect 1
      grep -c "BANNON_CLIPS2K26 v1.0.0" BANNON_v150.html   # expect 0
      grep -c "module.exports = {" BANNON_v150.html        # expect 0
      ```
- [ ] `node --check` the two generated fragments (extract each `<script>` body):
      ```bash
      python3 - <<'EOF'
      t = open('BANNON_v150.html', encoding='utf-8', errors='replace').read()
      for name, marker in [('brawl', '<!-- BANNON · BRAWL ARENAS'), ('caw', '<!-- BANNON · CAW INFINITE')]:
          a = t.find(marker); b = t.find('</script>', a)
          open(f'/tmp/{name}-fragment.js', 'w').write(t[t.find('<script>', a) + 8:b])
      EOF
      node --check /tmp/brawl-fragment.js && node --check /tmp/caw-fragment.js
      ```
      (Both passed in simulation.)
- [ ] `git diff --stat` — expect `BANNON_v150.html` + `BANNON_v150.src.html` only
- [ ] Commit (one commit; branch is the owner's call — `muse/web-upgrade` or a short-lived
      branch off it; do NOT commit to main):
      ```bash
      git add BANNON_v150.html BANNON_v150.src.html
      git commit -m "Append + wire all: Tier 0, show-mode, brawl, choosable, clips v1.1.0, CAW infinite (append_all.py)"
      git push origin muse/web-upgrade   # or the branch, then PR — owner call
      ```

## 5. Deploy tree — build AFTER the append (order matters)

- [ ] `python3 tools/hosting/build_deploy_tree.py --repo . --out dist-bannon`
      (The deploy script's REF_RE scan only picks up the new bricks' literal JSON paths
      if the tree is built after the append.)
- [ ] Check `dist-bannon/manifest.json` lists the new bricks' data files, including:
      `assets/modes/`, `assets/matchtypes/`, `assets/creation/` (whole dirs),
      `assets/data/wwe2k26-tier23-tables.json`, `assets/moves/2k26/clip-joint-hashes.json`,
      `assets/moves/2k26/move-clip-linkage.json`, `assets/moves/2k26/nonmove-motion-clips.json`,
      `assets/images/bannon_show_images.json`, and `assets/moves/2k26/clips-animit/` (234 files).
- [ ] Deploy `dist-bannon` to 132.145.194.139 by the VM lane's normal path (rsync/scp as
      previously used — remote user/path not documented in this workspace; confirm on the VM,
      do not guess). No new deploy mechanism is introduced by this PR.

## 6. Verify the live build (curl — do not trust the deploy command's exit code alone)

- [ ] `curl -sI http://132.145.194.139/bannon/BANNON_v150.html`
      Expect: HTTP 200, `Content-Length: 6139515`, `Last-Modified` NEWER than
      `2026-11-22 16:49:46 GMT` (the stale build's stamp).
- [ ] `curl -s -o /tmp/BANNON_v150.new.html http://132.145.194.139/bannon/BANNON_v150.html`
      then `sha256sum /tmp/BANNON_v150.new.html`
      Expect: `8405236aa636d7d781d2f3e4586c236acc8002726a11c5e23544d30b6a27deca`
      (NOT the stale `cb20104b3f5313ac…`)
- [ ] Markers in the downloaded live file — each must be x1:
      `BANNON_2K26_TIER0`, `BANNON · SHOW MODE WIRING`, `BANNON · BRAWL ARENAS`,
      `BANNON · CHOOSABLE 2K26`, `BANNON · CHOOSABLE CREATION`, `BANNON · CHOOSABLE CATALOGS`,
      `BANNON · CAW INFINITE`, `BANNON · 2K26 CREATION —`, `BANNON_CLIPS2K26 v1.1.0` x1,
      `BANNON_CLIPS2K26 v1.0.0` x0.
- [ ] `curl -s -o /dev/null -w "%{http_code}\n" http://132.145.194.139/bannon/assets/creation/wwe2k26-tier0-teams.json`
      Expect: **200** (was 404 before redeploy).
- [ ] `curl -s http://132.145.194.139/bannon/assets/moves/2k26/clips-animit/clips-manifest.json`
      Expect: **234 rows** / 234 clips / 232 unique files (was 97 clips before redeploy).
- [ ] `curl -s -o /dev/null -w "%{http_code}\n" http://132.145.194.139/bannon/assets/moves/2k26/clips-animit/3F4D42E950B75DE4.json`
      Expect: **200** (was 404 before redeploy).
- [ ] Confirm the other Tier 0 JSONs the show-mode/choosable bricks fetch at runtime also return 200:
      `assets/modes/wwe2k26-universe-data.json`, `assets/modes/wwe2k26-mygm-stars.json`,
      `assets/matchtypes/wwe2k26-match-creator-tables.json`,
      `assets/data/wwe2k26-tier23-tables.json`,
      `assets/creation/wwe2k26-tier0-entrance-assignments.json`.

## 7. Phone census — fresh, vs baseline

Baseline (pre-redeploy phone census): **617,185 tris / 77 skinned / 75 shader programs**.

- [ ] Re-run the phone census with the same harness as before (boot, match, show-mode pickers).
- [ ] Record the fresh census (tris / skinned / shader programs) and compare against the baseline.
- [ ] Confirm in the live match: Tier 0 lookups resolve (no more `tier0-teams.json` 404s),
      show-mode pickers list Universe / MatchCreator / Island options, the brawl picker
      lists 48 arenas, choosable pickers list 1,877 options, clips v1.1.0 reports 234 rows,
      CAW infinite accepts slot 1,001.
- [ ] If the census regresses badly or any check above fails, report the numbers — do not
      re-deploy blindly or edit the live file by hand.

## Known open items (not blocking the append itself)

- Entrance version drift: repo brick says "ENTRANCE v2", live header has no "v2" — diff the
  repo Entrance brick against the live block and say which is newer.
- `BANNON_HIDDEN_PROPS_REGISTRY.json` (fetched by the choosable-catalogs brick, relative path)
  is not named in `build_deploy_tree.py` — confirm it ships or the catalogs brick degrades loudly.
- Moveset creator / hidden assets / N-sided ring bricks are not in the repo; the script will
  pick them up (optional entries) when they land. The moveset creator is a standalone document
  and needs a fragment conversion first (the script refuses to append it as-is).
- No UI yet for the new pickers (brawl picker, choosable pickers, CAW infinite slots UI) —
  data/APIs land with this append; exposing them in menus is a separate UI lane.
- `BANNON_v150.src.html` desync is pre-existing (dist vs fresh build already disagree) —
  do NOT run a plain `node scripts/build_web.cjs` after the append expecting a clean check.
