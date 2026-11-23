# Bannon — Append + Wire ALL: Tier 0, show-mode, brawl, choosable, clips, CAW infinite

One run lands everything decoded-but-not-live into the engine. The runner is
`tools/bricks-2k26/append_all.py` — read its header first; this plan is the
human-readable record of what was verified, in what order, and what the
VM/checkout lane still has to do by hand.

Status 2026-11-23: script + plan written and headless-proven in simulation
against the real live engine. NOTHING has been appended to the real engine
yet, nothing redeployed. The VM/checkout lane owns the real run (§5).

## 1. What was verified on muse/web-upgrade (connector reads, 2026-11-23)

| Brick / file | Path on web-upgrade | First line / marker | Live? |
|---|---|---|---|
| Tier 0 | tools/bricks-2k26/BANNON_2K26_TIER0.html (146,246 B, SHA b3912ad9) | `<!-- BANNON_2K26_TIER0 v1.0.0` | NO (0 hits) |
| SDB | tools/bricks-2k26/BANNON_SDB2K26.html (9,484 B) | `<!-- BANNON · 2K26 SDB STRINGS` | YES x1, byte-identical to repo |
| Entrance | tools/bricks-2k26/BANNON_2K26_ENTRANCE.html | `<!-- BANNON · 2K26 ENTRANCE v2` (repo) / live header has no "v2" — see note | YES x1 |
| Championships | tools/bricks-2k26/BANNON_2K26_CHAMPIONSHIPS.html | `<!-- BANNON · 2K26 CHAMPIONSHIPS` | YES x1 |
| Match types | tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html | `<!-- BANNON · 2K26 MATCH TYPES` | YES x1 |
| Creation Ext | tools/bricks-2k26/BANNON_2K26_CREATION_EXT.html | `<!-- BANNON · 2K26 CREATION SUITE EXTENDED` | YES x1 (line 79297) |
| Modes | tools/bricks-2k26/BANNON_2K26_MODES.html | `<!-- BANNON · 2K26 MODES` | YES x1 |
| Renames | tools/bricks-2k26/BANNON_2K26_RENAMES.html | `<!-- BANNON · 2K26 RENAMES` | NO |
| Mode screens | tools/bricks-2k26/BANNON_2K26_MODE_SCREENS.html | `<!-- BANNON · 2K26 MODE SCREENS` | NO |
| Settings | tools/bricks-2k26/BANNON_2K26_SETTINGS.html | `<!-- BANNON · 2K26 SETTINGS` | NO |
| HUDs | tools/bricks-2k26/BANNON_2K26_HUDS.html | `<!-- BANNON · 2K26 HUDS` | NO |
| Victory | tools/bricks-2k26/BANNON_2K26_VICTORY.html | `<!-- BANNON · 2K26 VICTORY` | NO |
| Creation | tools/bricks-2k26/BANNON_2K26_CREATION.html | `<!-- BANNON · 2K26 CREATION —` (em-dash) | NO (`window.BANNON_2K26_CREATION =` 0 hits) |
| Show-mode wiring | tools/show-mode-wiring/BANNON_SHOW_MODE_WIRING.html (42,566 B, SHA 28898323) | `<!-- BANNON · SHOW MODE WIRING` | NO |
| Created arenas/shows picker | tools/show-mode-wiring/BANNON_CREATED_ARENAS_SHOWS_PICKER.html (25,904 B) | `<!-- BANNON_CREATED_ARENAS_SHOWS_PICKER.html` | NO |
| Island content | tools/bricks-2k26/BANNON_ISLAND_CONTENT.html | `<!-- BANNON · 2K26 ISLAND CONTENT` | YES x1, byte-identical |
| CAW parts | tools/bricks-2k26/BANNON_CAW2K26_PARTS.html | `<!-- BANNON · 2K26 CAW PARTS` | YES x1, byte-identical |
| Brawl arenas | tools/brawl-arenas/BANNON_BRAWL_ARENAS.js (31,457 B, PR #408 merged) | `BANNON_BRAWL_ARENAS`, 48 arenas, VERSION 1.0.0 | NO |
| Choosable 2K26 | tools/bricks-2k26/BANNON_CHOOSABLE_2K26.html (43,619 B, PR #411 merged) | `<!-- BANNON · CHOOSABLE 2K26` | NO |
| Choosable Creation | tools/bricks-2k26/BANNON_CHOOSABLE_CREATION.html (23,093 B) | `<!-- BANNON · CHOOSABLE CREATION` | NO |
| Choosable Catalogs | tools/bricks-2k26/BANNON_CHOOSABLE_CATALOGS.html (19,146 B) | `<!-- BANNON · CHOOSABLE CATALOGS` | NO |
| Clips | tools/bricks-2k26/BANNON_CLIPS2K26.html (9,323 B) | `<!-- BANNON · 2K26 CLIPS`, `BANNON_CLIPS2K26 v1.1.0` | YES x1 — but v1.0.0 (see §3) |
| CAW infinite | src/data/caw-infinite.js (16,886 B, PR #412 merged) | `// Bannon INFINITE Create-A-Wrestler` | NO |

Live ground truth: deployed build fetched 2026-11-23 01:30 UTC,
5,614,597 B, sha256 `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c`,
Last-Modified 2026-11-22 16:49:46 GMT — stale, pre-dates PRs #408/#409/#411/#412.

Notes:
- ENTRANCE drift (flagged, not blocking): the repo brick's first line says
  "ENTRANCE v2" but the live header has no "v2". The script's marker
  (`<!-- BANNON · 2K26 ENTRANCE`, no "v2") is a substring of both, so it
  skips correctly; whether live Entrance is an older revision than the repo
  file is a separate version check, owed.
- Choosable count verified: `choosable_manifest.json` sums to exactly 1,877
  `choosableNow` across 28 systems.
- PRs verified merged to muse/web-upgrade: #408 (brawl, 2026-11-23T01:12:43Z),
  #411 (choosable, 01:15:15Z), #412 (CAW infinite, 01:15:58Z),
  #409 (135 mod clips, 01:20:25Z). #409's files are on web-upgrade:
  `assets/moves/2k26/clips-animit/` holds 234 files (232 clip JSONs +
  clips-manifest.json + decode-report.json), 217,688,545 B; the manifest
  says 234 rows / 232 unique files / 217,554,436 B — matches the v1.1.0 header.
- "Universe / MatchCreator / Island-enable" are NOT separate brick files —
  no such files exist on web-upgrade. They ship inside the show-mode wiring
  brick (Universe, MatchCreator tables, Island wiring) and the Island
  content brick. The show-mode wiring brick lives at
  `tools/show-mode-wiring/` — NOT `tools/show-mode/` or
  `tools/bricks-2k26/` (both paths do not exist).
- NOT on web-upgrade, script skips them loudly: BANNON_MOVESET_CREATOR.html,
  BANNON_HIDDEN_ASSETS.html, BANNON_RING_NSIDED.html.

## 2. Append order (data before its consumers)

TIER0 → SDB → ENTRANCE → CHAMPIONSHIPS → MATCHTYPES → CREATION_EXT →
MODES → RENAMES → MODE_SCREENS → SETTINGS → HUDS → VICTORY → CREATION →
SHOW MODE WIRING → CREATED ARENAS SHOWS PICKER → ISLAND CONTENT →
CAW PARTS → BRAWL ARENAS (generated fragment) → CHOOSABLE x3 →
CLIPS v1.1.0 (REPLACE, §3) → CAW INFINITE (generated fragment).

## 3. The three non-obvious mechanics (all caught/confirmed by this lane)

1. **Marker bug.** The original `append_bricks.py` derived markers from
   filenames with underscores; real headers use spaces. Re-running it
   double-appends the five live bricks. `append_all.py` uses an exact-marker
   table only, plus a guard that aborts if a marker is not inside its own
   brick file, plus a pre-flight that aborts if any marker already occurs
   more than once in an engine.
2. **Creation prefix collision.** `<!-- BANNON · 2K26 CREATION` is a prefix
   of the live CREATION_EXT header, so the old check would skip the real
   CREATION brick forever. Fixed marker: `<!-- BANNON · 2K26 CREATION —`
   (trailing em-dash).
3. **Clips is a REPLACE, not an append.** Live has CLIPS v1.0.0 (97 clips);
   the repo brick is v1.1.0 (234 rows, incl. the 135 PR #409 mod clips).
   Append-once would skip v1.1.0 forever. The script swaps the exact live
   v1.0.0 block (marker line through `// === BANNON_CLIPS2K26 — END ===` +
   `</script>`) for the v1.1.0 file — but ONLY if the clips guard passes
   (clips-manifest.json exists AND ≥ 200 *.json in
   `assets/moves/2k26/clips-animit/`). Guard fails → clips stays v1.0.0
   with a loud warning and everything else still lands.
4. **JS wraps.** The brawl and CAW-infinite sources are bare Node modules:
   no `window.*` assignment, trailing bare `module.exports = {...};` — in a
   browser that throws and exposes nothing. The script generates the
   fragments: brace-matched replacement with a guarded export +
   `window.BANNON_BRAWL_ARENAS` / `window.BANNON_CAW_INFINITE`.
   Verified headless in Node vm: both globals are set after running the
   generated fragments.
5. **Insertion point.** Before the last `</html>` (PR #196 pattern), not
   end-of-file — all 9 live bricks sit inside the document before
   `</html>`. The choosable script's EOF append diverged from that.

## 4. Simulation proof (headless, real live engine + real bricks)

Simulation dir (workspace, not in the repo): `~/workspace/bannon-append-wire/sim/`.
Fake checkout = the real live engine (5,614,597 B) as BANNON_v150.html +
BANNON_v150.src.html, the real verified brick files, and 232 stand-in clip
JSONs + the real clips-manifest.json (so the clips guard passes).

- `--check`: 14 would append, 1 would replace, 8 already present, per engine.
- Run 1: appended 14, replaced 1, skipped 8, per engine; sha256 `8405236a…`.
- Runs 2 and 3: "no changes (23 already present)", sha256 unchanged
  `8405236a…` — append-once proven. (An earlier draft grew the file by one
  newline per rerun through the clips replace; the fix — skip when the block
  is already v1.1.0, exact byte-preserving splice — was caught by this
  simulation, not by review.)
- After run 1, every marker counts exactly x1 in the engine, including
  CLIPS v1.1.0 x1 and v1.0.0 x0; no `module.exports = {` remains bare;
  nothing is appended after `</html>`; order TIER0 < SHOWMODE < BRAWL <
  CHOOSABLE < CAW INFINITE < `</html>` holds. Final engine 6,139,515 B.
- `node --check` clean on both generated fragments and both JS sources.
- Guard-fail simulation (clips dir with only manifest + 2 JSONs): clips
  stays v1.0.0 with "CLIPS UPGRADE OWED", everything else still appends
  (14 appended, 0 replaced, 9 skipped).

## 5. VM / checkout lane instructions (the real run)

Do NOT re-research — the script, the order and the guards are the plan.
Prerequisites: a real checkout of `muse/web-upgrade` at or after the #409
merge (2026-11-23T01:20:25Z), and this PR merged into it first.

```bash
cd <Bannon checkout>            # branch muse/web-upgrade, PR merged in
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

Redeploy + verify (the deploy scripts already include the new data dirs —
`assets/moves/2k26/clips-animit` was added to both deploy lists by the #409
lane; this PR adds `assets/modes`, `assets/matchtypes`, `assets/creation`
and the five single JSONs to `build_deploy_tree.py`, and
`assets/props/2k26` to `bundle_apk_assets.cjs`):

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

## 6. Still blocked / owed (plain words)

- **No live run yet.** This lane could not check out the repo, could not
  SSH to the VM, and the 8 MB engine is too large to push through the
  connector — so the real append, the real redeploy and the phone census
  are all owed to the VM/checkout lane (§5). The live build is still the
  stale 2026-11-22 16:49:46 GMT one.
- **Entrance version drift** (§1 note): repo brick says "v2", live header
  has no "v2" — someone should diff the repo Entrance brick against the
  live block and say which is newer.
- **assets/props/2k26 size unverified.** Only the 19 prop GLBs named in the
  choosable catalogs brick are known-needed; the whole dir is added to
  `bundle_apk_assets.cjs` with a measure-first note. VM lane: `du -sh
  assets/props/2k26` — if it is far bigger than the 19 props, ship only
  the 19 named files.
- **Moveset creator / hidden assets / N-sided ring bricks are not in the
  repo** (not on web-upgrade at all) — append is owed by whichever lane
  lands them; the script will pick them up (optional entries) when they
  exist. The moveset creator is a standalone document and will need a
  fragment conversion first (the script refuses to append it as-is).
- **No UI yet for the new pickers** (brawl picker, choosable pickers, CAW
  infinite slots UI) — the data/APIs land with this append; exposing them
  in menus is a separate UI lane. No render proof for the brawl stand-in
  stages either (all 48 are procedural stand-ins by design).
- **BANNON_v150.src.html desync (pre-existing).** The decrypted-wiring
  append script notes the committed dist vs fresh build already disagree
  (65,083 vs 62,448 lines, first diff line 466) — do NOT run a plain
  `node scripts/build_web.cjs` after the append expecting a clean check.
