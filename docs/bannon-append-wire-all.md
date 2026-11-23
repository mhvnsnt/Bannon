# Bannon — Append + Wire All: record

Date: 2026-11-23 (work 01:19–02:15 UTC). Lane: append-wire-all (subagent).
Repo: mhvnsnt/Bannon. PR: **#417** — OPEN, NOT merged.
Branch: `muse/append-wire-all` (from `muse/web-upgrade`, commit
`ea900cc01d8c6db767c7fab8666d2bf7f86f7cb4`), base `muse/web-upgrade`,
never main. Files: 4, +725 −2.
PR URL: https://github.com/mhvnsnt/Bannon/pull/417

## 1. Bricks verified on muse/web-upgrade (connector reads)

All paths below were read from `muse/web-upgrade` via the GitHub connector
(`get_file_contents` with `ref=muse/web-upgrade`); search results were NOT
trusted for this branch (search indexes the default branch).

| Brick | Path | Size / SHA | Live in deployed engine? |
|---|---|---|---|
| Tier 0 | tools/bricks-2k26/BANNON_2K26_TIER0.html | 146,246 B, b3912ad9 | NO (0 hits) |
| SDB | tools/bricks-2k26/BANNON_SDB2K26.html | 9,484 B | YES x1, byte-identical to repo |
| Entrance | tools/bricks-2k26/BANNON_2K26_ENTRANCE.html | 88,627 B | YES x1 |
| Championships | tools/bricks-2k26/BANNON_2K26_CHAMPIONSHIPS.html | 12,334 B | YES x1 |
| Match types | tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html | 9,608 B | YES x1 |
| Creation Ext | tools/bricks-2k26/BANNON_2K26_CREATION_EXT.html | 9,021 B | YES x1 (line 79297) |
| Modes | tools/bricks-2k26/BANNON_2K26_MODES.html | 13,605 B | YES x1 |
| Renames | tools/bricks-2k26/BANNON_2K26_RENAMES.html | 7,984 B | NO |
| Mode screens | tools/bricks-2k26/BANNON_2K26_MODE_SCREENS.html | 47,111 B | NO |
| Settings | tools/bricks-2k26/BANNON_2K26_SETTINGS.html | 21,657 B | NO |
| HUDs | tools/bricks-2k26/BANNON_2K26_HUDS.html | 13,224 B | NO |
| Victory | tools/bricks-2k26/BANNON_2K26_VICTORY.html | 38,962 B | NO |
| Creation | tools/bricks-2k26/BANNON_2K26_CREATION.html | 45,834 B | NO (`window.BANNON_2K26_CREATION =` 0 hits) |
| Show-mode wiring | tools/show-mode-wiring/BANNON_SHOW_MODE_WIRING.html | 42,566 B, 28898323 | NO |
| Created arenas/shows picker | tools/show-mode-wiring/BANNON_CREATED_ARENAS_SHOWS_PICKER.html | 25,904 B | NO |
| Island content | tools/bricks-2k26/BANNON_ISLAND_CONTENT.html | 9,608 B | YES x1, byte-identical |
| CAW parts | tools/bricks-2k26/BANNON_CAW2K26_PARTS.html | 7,696 B | YES x1, byte-identical |
| Brawl arenas | tools/brawl-arenas/BANNON_BRAWL_ARENAS.js | 31,457 B, PR #408 merged | NO |
| Choosable 2K26 | tools/bricks-2k26/BANNON_CHOOSABLE_2K26.html | 43,619 B, PR #411 merged | NO |
| Choosable Creation | tools/bricks-2k26/BANNON_CHOOSABLE_CREATION.html | 23,093 B | NO |
| Choosable Catalogs | tools/bricks-2k26/BANNON_CHOOSABLE_CATALOGS.html | 19,146 B | NO |
| Clips | tools/bricks-2k26/BANNON_CLIPS2K26.html | 9,323 B | YES x1 — but v1.0.0, repo is v1.1.0 |
| CAW infinite | src/data/caw-infinite.js | 16,886 B, PR #412 merged | NO |

Exact markers (first lines) verified for every brick; see
`tools/bricks-2k26/append_all.py` EXACT_MARKERS and
`tools/bricks-2k26/APPEND_WIRE_ALL_PLAN.md` §1.

Live ground truth: deployed build fetched 2026-11-23 01:30 UTC,
http://132.145.194.139/bannon/BANNON_v150.html — 5,614,597 B, sha256
`cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c`,
Last-Modified 2026-11-22 16:49:46 GMT, 83,978 lines, `</html>` near the end.
Stale — pre-dates PRs #408/#409/#411/#412. Copy kept at
`~/workspace/bannon-append-wire/live-engine.html` (do not treat as current
after the VM lane redeploys).

PRs verified merged to muse/web-upgrade: #408 brawl (2026-11-23T01:12:43Z),
#411 choosable (01:15:15Z), #412 CAW infinite (01:15:58Z), #409 135 mod
clips (01:20:25Z — merged by the parent WHILE this lane was working; the
task's "parent is merging it" is now done). #409 on web-upgrade:
`assets/moves/2k26/clips-animit/` = 234 files (232 clip JSONs +
clips-manifest.json + decode-report.json), 217,688,545 B; manifest says
234 rows / 232 unique files / 217,554,436 B — matches the v1.1.0 header.
Choosable manifest sums to exactly 1,877 `choosableNow` across 28 systems.

Corrections to the task brief / prior lanes, all verified live:
- Tier 0 is NOT the only thing missing, and the "5 live bricks" are actually
  9 live bricks: SDB, Island Content, CAW Parts and Clips v1.0.0 are ALSO
  live x1 each. SDB/Island/CAW-Parts repo files are byte-identical to live.
- "Universe / MatchCreator / Island-enable" are NOT separate brick files —
  no such files exist on web-upgrade. They ship inside the show-mode wiring
  brick (Universe, MatchCreator tables, Island wiring) + the Island content
  brick. Show-mode wiring lives at `tools/show-mode-wiring/`, NOT
  `tools/show-mode/` or `tools/bricks-2k26/` (both do not exist).
- The known marker bug is confirmed live (underscore forms 0 hits,
  space forms x1 each). The Creation prefix collision is confirmed live
  (bare `<!-- BANNON · 2K26 CREATION` count 1 = the EXT header prefix).
- ENTRANCE drift (flagged, not blocking): repo first line says "ENTRANCE
  v2", live header has no "v2". Script marker (no "v2") is a substring of
  both, so it skips correctly; which revision is newer is owed.
- The deploy lists had ALREADY been updated for clips-animit by another
  lane between this lane's first and second fetch (build_deploy_tree.py SHA
  0166ba2f→8e6ebfdf, bundle_apk_assets.cjs f15bc1de→abeaa5fc): WHOLE_DIRS
  gained `assets/moves/2k26/clips-animit` and bundle_apk gained a full
  clips-animit gzip section (gz2 counters). This PR does NOT duplicate those
  edits; it adds only the remaining items (§3).

## 2. Append order (in append_all.py)

TIER0 → SDB → ENTRANCE → CHAMPIONSHIPS → MATCHTYPES → CREATION_EXT →
MODES → RENAMES → MODE_SCREENS → SETTINGS → HUDS → VICTORY → CREATION →
SHOW MODE WIRING → CREATED ARENAS SHOWS PICKER → ISLAND CONTENT →
CAW PARTS → BRAWL ARENAS (generated fragment) → CHOOSABLE x3 →
CLIPS v1.1.0 (REPLACE) → CAW INFINITE (generated fragment).
Optional, skipped loudly (not on web-upgrade): MOVESET CREATOR (also a
standalone doc — script refuses to append it as-is), HIDDEN ASSETS,
RING NSIDED.

Key mechanics (full text in append_all.py header + plan §3):
- Exact-marker table only; guard aborts if a marker is not inside its own
  brick file; pre-flight aborts if any marker occurs >1× in an engine.
- Creation marker ends with an em-dash (`<!-- BANNON · 2K26 CREATION —`).
- Insertion is before the last `</html>` (PR #196 pattern), not EOF — all 9
  live bricks sit inside the document. The choosable script's EOF append
  diverged from that.
- Clips is a REPLACE: live v1.0.0 block (marker → `// ===
  BANNON_CLIPS2K26 — END ===` + `</script>`) swapped for v1.1.0, gated on
  clips-manifest.json + ≥200 *.json in clips-animit (232 after #409).
  Guard fails → clips stays v1.0.0 with a loud warning, rest still lands.
- JS wraps: brawl + CAW infinite are bare Node modules (no `window.*`,
  trailing bare `module.exports` throws in a browser). The script
  brace-matches the trailing export and replaces it with a guarded export
  + `window.BANNON_BRAWL_ARENAS` / `window.BANNON_CAW_INFINITE`. Verified
  headless in Node vm: both globals are set after running the fragments.

## 3. What PR #417 changes (4 files, +725 −2)

- `tools/bricks-2k26/append_all.py` (new, 464 lines) — the unified script.
- `tools/bricks-2k26/APPEND_WIRE_ALL_PLAN.md` (new, 227 lines) — the plan
  + VM instructions.
- `tools/hosting/build_deploy_tree.py` (+26 −2) — WHOLE_DIRS gains
  `assets/modes`, `assets/matchtypes`, `assets/creation` (mirror
  bundle_apk, ~11 MB together); EXTRA_FILES gains
  `assets/data/wwe2k26-tier23-tables.json`,
  `assets/moves/2k26/clip-joint-hashes.json`,
  `assets/moves/2k26/move-clip-linkage.json`,
  `assets/moves/2k26/nonmove-motion-clips.json`,
  `assets/images/bannon_show_images.json`. All five are also literals in
  the appended bricks (REF_RE picks them up post-append); the listing makes
  the deploy correct even if the tree is built before the append.
  `assets/props/2k26` is deliberately NOT a whole dir here (size
  unverified; the 19 named prop GLBs are literals, so REF_RE covers them
  post-append).
- `scripts/bundle_apk_assets.cjs` (+8) — adds `assets/props/2k26` to the
  whole-dir list, with a measure-first comment (VM lane: `du -sh
  assets/props/2k26`; if far bigger than the 19 named props, ship only
  those 19). `assets/modes`/`assets/matchtypes`/`assets/creation` and the
  clips-animit gzip section were already in this file.

## 4. Simulation result (headless, real live engine + real bricks)

Simulation dir: `~/workspace/bannon-append-wire/sim/` (fake checkout =
real live engine as BANNON_v150.html + .src.html, real verified bricks,
232 stand-in clip JSONs + real clips-manifest.json so the guard passes).

- `--check`: 14 would append, 1 would replace, 8 already present, per engine.
- Run 1: appended 14, replaced 1, skipped 8, per engine; engine
  5,614,597 → 6,139,515 B; sha256 `8405236a…`.
- Runs 2 and 3: "no changes (23 already present)", sha256 unchanged
  `8405236a…` — append-once proven.
- After run 1 every marker counts exactly x1 (CLIPS v1.1.0 x1, v1.0.0 x0);
  no bare `module.exports = {` remains; nothing after `</html>`; order
  TIER0 < SHOWMODE < BRAWL < CHOOSABLE < CAW INFINITE < `</html>` holds.
- `node --check` clean on both generated fragments + both JS sources;
  Node vm run sets `window.BANNON_BRAWL_ARENAS` and
  `window.BANNON_CAW_INFINITE`.
- Guard-fail simulation (clips dir = manifest + 2 JSONs): clips stays
  v1.0.0 with "CLIPS UPGRADE OWED", everything else still appends
  (14 appended, 0 replaced, 9 skipped).
- Simulation caught a real bug: the first clips-replace draft grew the file
  by one newline per rerun. Fixed (skip when the block is already v1.1.0;
  byte-preserving splice) and re-proven by the 3-run test above.

## 5. Exact VM / checkout lane instructions (copy-paste ready)

Prerequisites: a real checkout of `muse/web-upgrade` at or after the #409
merge (2026-11-23T01:20:25Z), and PR #417 merged into it first. Do NOT
re-research — the script, the order and the guards are the plan.

```bash
cd <Bannon checkout>            # branch muse/web-upgrade, PR #417 merged in
git pull origin muse/web-upgrade
git status --short              # must be clean; BANNON_v150.html present
ls assets/moves/2k26/clips-animit/*.json | wc -l   # expect 232 clip JSONs + manifest
python3 tools/bricks-2k26/append_all.py --check
# expect, per engine: 14 would append, 1 would replace, 8 present
# (MOVESET/HIDDEN/RING print SKIP, not landed — that is correct)
python3 tools/bricks-2k26/append_all.py
# expect, per engine: appended 14, replaced 1, skipped 8
python3 tools/bricks-2k26/append_all.py
# expect, per engine: no changes (23 already present) — if it changes
# anything, STOP, do not redeploy, report the diff
git diff --stat                 # BANNON_v150.html + BANNON_v150.src.html only
# verify markers (every line must print 1):
for m in "BANNON_2K26_TIER0" "BANNON · SHOW MODE WIRING" "BANNON · BRAWL ARENAS" \
         "BANNON · CHOOSABLE 2K26" "BANNON · CHOOSABLE CREATION" "BANNON · CHOOSABLE CATALOGS" \
         "BANNON · 2K26 CLIPS" "BANNON · CAW INFINITE" "BANNON · 2K26 CREATION —"; do
  echo -n "$m: "; grep -c -- "$m" BANNON_v150.html
done
grep -c "BANNON_CLIPS2K26 v1.1.0" BANNON_v150.html   # expect 1
grep -c "BANNON_CLIPS2K26 v1.0.0" BANNON_v150.html   # expect 0
grep -c "module.exports = {" BANNON_v150.html        # expect 0
# node --check the two generated fragments (extract each <script> body):
python3 - <<'EOF'
t = open('BANNON_v150.html', encoding='utf-8', errors='replace').read()
for name, marker in [('brawl', '<!-- BANNON · BRAWL ARENAS'), ('caw', '<!-- BANNON · CAW INFINITE')]:
    a = t.find(marker); b = t.find('</script>', a)
    open(f'/tmp/{name}-fragment.js', 'w').write(t[t.find('<script>', a) + 8:b])
EOF
node --check /tmp/brawl-fragment.js && node --check /tmp/caw-fragment.js
```

Commit (one commit, on muse/web-upgrade or a short-lived branch off it —
owner decides; do NOT commit to main):

```bash
git add BANNON_v150.html BANNON_v150.src.html
git commit -m "Append + wire all: Tier 0, show-mode, brawl, choosable, clips v1.1.0, CAW infinite (append_all.py)"
git push origin muse/web-upgrade   # or the branch, then PR — owner call
```

Redeploy + verify (deploy lists already include the new data dirs):

```bash
python3 tools/hosting/build_deploy_tree.py --repo . --out dist-bannon
# check dist-bannon/manifest.json lists the new bricks' data files, then
# deploy dist-bannon to 132.145.194.139 (existing deploy path — rsync/scp
# as the VM lane normally does; no new mechanism in this PR)
curl -s -o /tmp/BANNON_v150.new.html -w "%{http_code} %{size_download}\n" \
  http://132.145.194.139/bannon/BANNON_v150.html
# expect 200 and a size near 6,139,515 B, NOT 5,614,597 B
grep -c "BANNON_2K26_TIER0" /tmp/BANNON_v150.new.html   # expect 1
```

Then re-run the phone census (same harness as before — boot, match,
show-mode pickers) and confirm: Tier 0 lookups resolve (no more
tier0-teams.json 404s), show-mode pickers list Universe/MatchCreator/Island
options, the brawl picker lists 48 arenas, choosable pickers list 1,877
options, clips v1.1.0 reports 234 rows, CAW infinite accepts slot 1,001.

## 6. Still blocked, in plain words

- **No live run yet.** This lane could not check out the repo, could not
  SSH to the VM, and the 8 MB engine is too large to push through the
  connector — so the real append, the real redeploy and the phone census
  are all owed to the VM/checkout lane (§5). The live build is still the
  stale 2026-11-22 16:49:46 GMT one (5,614,597 B). PR #417 is open and
  unmerged; do not merge it from this lane.
- **Entrance version drift**: repo brick says "v2", live header has no
  "v2" — diff the repo Entrance brick against the live block and say which
  is newer.
- **assets/props/2k26 size unverified.** Only the 19 prop GLBs named in
  the choosable catalogs brick are known-needed; the whole dir is added to
  bundle_apk with a measure-first note.
- **Moveset creator / hidden assets / N-sided ring bricks are not in the
  repo** (not on web-upgrade at all). The moveset creator is a standalone
  document and needs a fragment conversion first.
- **No UI yet for the new pickers** (brawl picker, choosable pickers, CAW
  infinite slots UI) and no render proof for the brawl stand-in stages
  (all 48 are procedural stand-ins by design).
- **BANNON_v150.src.html desync (pre-existing).** Do NOT run a plain
  `node scripts/build_web.cjs` after the append expecting a clean check
  (committed dist vs fresh build already disagree).
- Workspace files: `~/workspace/bannon-append-wire/` (append_all.py, plan,
  gh.py fetcher, verified/ copies of every brick read, live-engine.html,
  sim/ + sim-noclips/ simulation checkouts, clips-animit-listing.json).
  The `live-engine.html` copy is stale the moment the VM lane redeploys.
