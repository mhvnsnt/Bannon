#!/usr/bin/env python3
"""Generate SWEEP-PLAN.md + machine-readable lists for the verify+canon sweep.
Reads work/missing.txt + work/already.txt (regenerated 2026-11-20 ~10:15).
Classifies every not-in-repo file into: push / wh / curation / stays / never.
"""
import os

WORK = os.path.expanduser('~/workspace/sweep-verify-canon/work')
OUTDIR = os.path.expanduser('~/workspace/sweep-verify-canon')
WS = os.path.expanduser('~/workspace')
STAGING = os.path.expanduser('~/workspace/.sweep-staging/verify-canon')

def load_list(name):
    out = []
    for line in open(os.path.join(WORK, name)):
        s, p = line.rstrip('\n').split(' ', 1)
        out.append((int(s), p))
    return out

missing = load_list('missing.txt')
already = load_list('already.txt')
# Post-deletion state: drop files that no longer exist on disk (deleted 2026-11-20
# after hash verification — see §9). The plan covers only what is still local.
missing = [(s, p) for s, p in missing if os.path.exists(os.path.join(WS, p))]
already = [(s, p) for s, p in already if os.path.exists(os.path.join(WS, p))]

# ---------------- classification ----------------
# returns (bucket, reason)
def classify(p):
    # NEVER in git
    if p.endswith('lanes/w6-wmxix/w6_push.sh'):
        return ('never', 'embedded live GitHub token in PUSH_URL (line 8) — exclude; rotate the token')
    if p.endswith('model-upgrade-sourcing/downloads/mf_cookies.txt'):
        return ('never', 'session cookies — credential material, never in git')
    if p.startswith('grok-declined-items/lane-jp-sourcing/vpw2-rom/'):
        return ('never', 'VPW2 ROM (.z64) + zip — game binary, never in git')
    if p.endswith('lanes/naming-n1/askpass.py'):
        return ('never', 'credential helper — prints the PAT from local .env; footgun in a repo, exclude')
    # WESTERN-HEART follow-up (different repo)
    if p.startswith('grok-declined-items/lane-jp-sourcing/vpw2/'):
        return ('wh', 'VPW2 teardown content — belongs in western-heart teardown/virtual-pro-wrestling-2/')
    if p.startswith('grok-declined-items/lane-jp-sourcing/stage-wh/'):
        return ('wh', 'VPW2 teardown staged for western-heart (teardown/ layout)')
    if p.startswith('grok-declined-items/lane-koc2/stage-wh/'):
        return ('wh', 'KoC2 teardown staged for western-heart (teardown/ layout)')
    if p.startswith('grok-declined-items/lane-arena-suite/audit/wh/'):
        return ('wh', 'western-heart audit snapshot — belongs with the WH sweep')
    if p in ('grok-declined-items/vm-clone-wh.sh', 'grok-declined-items/vm-commit-push-wh.sh',
             'grok-declined-items/wh-add-list.txt'):
        return ('wh', 'western-heart push tooling/list')
    if '/jhips-root-motion/wh-patch/' in p or '/jhips-root-motion/wh-pr-spec' in p:
        return ('wh', 'western-heart patch/spec for the yanm tools')
    if '/w4-2k19/wh-tools-wwe/' in p:
        return ('wh', 'western-heart copy of the WWE tools')
    if '/audit-koc2/wh-live/' in p:
        return ('wh', 'live western-heart teardown copy')
    # CURATION follow-up (Bannon, needs a lane to decide — big/ambiguous)
    if p.startswith('bannon-verify-and-complete/lanes/library-picks/bf0'):
        return ('curation', '2K22 .cak archive index (11-13 MB each, 36 MB total) — compress/summarize or drop')
    if p.startswith('bannon-verify-and-complete/lanes/naming-n1/data/') and p.endswith('.json'):
        return ('curation', 'naming working data (9 MB) — decide if final or intermediate')
    if p.startswith('bannon-verify-and-complete/lanes/audit-koc2/') and '/' not in p[len('bannon-verify-and-complete/lanes/audit-koc2/'):] and p.endswith('.json'):
        return ('curation', 'audit snapshot JSON (21 MB) — decide if evidence worth keeping')
    if '/model-upgrade-sourcing/k19_' in p and p.endswith('.json'):
        return ('curation', 'per-wrestler 2K19 edit dumps (50 files) — merge into one manifest or drop')
    if '/moves-m3/work/' in p and p.endswith('.sibling.json'):
        return ('curation', 'sibling-handoff JSONs (21 files, 8.4 MB) — check if already consumed by side-by-side lane')
    if '/moves-k2/work/' in p and p.endswith('.json'):
        return ('curation', 'K2 intermediate inventories (3 versions of clip inventory, ~16 MB) — keep deduped one or drop')
    # STAYS LOCAL
    if p == 'bannon-verify-and-complete/STEAM_LIBRARY.md':
        return ('stays', 'already in mhvnsnt/steam-games-list (verified via API) — do not duplicate')
    if '/w3-mdickie/gre/' in p:
        return ('stays', 'raw Fire Pro extraction dumps (868 MonoBehaviour stubs + CSVs) — regenerable, uncurated')
    if '/study-s1/work/debug_dec/' in p or '/study-s1/work/frames_dec/' in p or '/study-s1/work/frames_trailer/' in p or '/study-s1/work/frames_spike/' in p:
        return ('stays', 'extracted video frames (trailer/spike/dec) — intermediate working material for the deep-dive study; curated evidence is the report + screenshots + contact sheets')
    if '/mod-content-hunt/api/' in p:
        return ('stays', 'raw mod-site API dumps — regenerable source data behind the catalog (PR #146 landed the catalog)')
    if '/mod-content-hunt/downloads/' in p:
        return ('stays', 'downloaded mod files/covers/logs — third-party mod binaries + covers')
    if '/industry-pull/vendor_src/' in p or '/industry-pull/work/' in p:
        return ('stays', 'vendored Jolt upstream + build outputs — PR #149 landed the curated pull')
    if p.endswith('/moves-m2/work/DT_BannonMoves_2K.new.json'):
        return ('stays', 'superseded working copy — PR #127 landed the real DataTable')
    if p.endswith('/w2-jp-re/work/rsync-koc2.log'):
        return ('stays', 'file-transfer log, not evidence')
    if p.endswith('.log') and ('/lanes/' in p or '/lane-' in p):
        return ('stays', 'lane working log — scratch, not a record')
    if '/audit-mdickie/api-fetch/' in p:
        return ('stays', 'fetched copies of repo files (renamed) — duplicates of content already in the repo')
    if '/bios-normalize/snapshots/' in p:
        return ('stays', 'snapshots of repo state — duplicates of content already in the repo')
    if p.endswith('/side-by-side-viewer/work/_dbg.html'):
        return ('stays', 'debug scratch page')
    if p.startswith('grok-declined-items/lane-jp-sourcing/pulls/'):
        return ('stays', 'third-party project clones (VPWStudio, vpw2-decomp) — reference by URL, do not vendor')
    if p.startswith('grok-declined-items/lane-koc2/extract/'):
        return ('stays', 'KoC2 ISO extraction (12 GB) — game binaries; arcade sweep owns the extraction remainder')
    if p.startswith('grok-declined-items/lane-koc2/iso/'):
        return ('stays', 'KoC2 game ISO — game binary, never in git')
    if '/native-test/build/' in p:
        return ('stays', 'CMake build artifacts')
    if p.startswith('pac-toolchain/packs/'):
        return ('stays', '2K19 PAC packs (2.0 GB) — game binaries')
    if p.startswith('pac-toolchain/unpack-entrance/') or p.startswith('pac-toolchain/unpack-moves/'):
        return ('stays', 'unpacked 2K19 game data (2.5 GB) — game binaries')
    if p.startswith('pac-toolchain/test-out/') or p.startswith('pac-toolchain/test-flat') or p.startswith('pac-toolchain/test-full/'):
        return ('stays', 'unpacked test outputs — game data')
    if p.startswith('pac-toolchain/ooz/') and p not in ('pac-toolchain/ooz/README.md', 'pac-toolchain/ooz/scripts/decompress.py'):
        return ('stays', 'vendored Oodle/simde upstream (90 MB) — reference upstream, do not vendor')
    if p.startswith('pac-toolchain/wrestleminus/'):
        return ('stays', 'third-party WrestleMINUS project — reference by URL, do not vendor')
    return ('push', '')

def dest(p):
    """Repo destination path for a push file."""
    if p.startswith('bannon-verify-and-complete/visuals/'):
        return 'docs/verify-program/visuals/' + p[len('bannon-verify-and-complete/visuals/'):]
    if p.startswith('bannon-verify-and-complete/lanes/'):
        return 'docs/verify-program/lanes/' + p[len('bannon-verify-and-complete/lanes/'):]
    if p.startswith('bannon-verify-and-complete/'):
        return 'docs/verify-program/coordinator/' + p[len('bannon-verify-and-complete/'):]
    if p == 'grok-declined-items/CANONIZATION_LIST.md':
        return 'docs/verify-program/canon/CANONIZATION_LIST.md'
    if p == 'bannon-canon-draft/new-characters-2026-11-18.md':
        return 'docs/verify-program/canon/new-characters-2026-11-18.md'
    if p.startswith('grok-declined-items/lane-'):
        return 'docs/verify-program/grok-lanes/' + p[len('grok-declined-items/'):]
    if p.startswith('grok-declined-items/'):
        return 'docs/verify-program/grok/' + p[len('grok-declined-items/'):]
    if p.startswith('pac-toolchain/'):
        return 'tools/2k19-pac/' + p[len('pac-toolchain/'):]
    return 'docs/verify-program/' + p

buckets = {'push': [], 'wh': [], 'curation': [], 'stays': [], 'never': []}
reasons = {}
for s, p in missing:
    b, r = classify(p)
    buckets[b].append((s, p))
    if r:
        reasons.setdefault((b, r), []).append(p)

# ---------------- push batches (<=3 MB each; MCP 413s above ~3.5 MB) ----------------
BATCH_MAX = 3 * 1024 * 1024
push_sorted = sorted(buckets['push'], key=lambda x: (dest(x[1]), x[1]))
batches = []
cur, cur_bytes = [], 0
for s, p in push_sorted:
    if s > BATCH_MAX:
        if cur:
            batches.append((cur, cur_bytes, False)); cur, cur_bytes = [], 0
        batches.append(([(s, p)], s, True))
    elif cur_bytes + s > BATCH_MAX:
        batches.append((cur, cur_bytes, False)); cur, cur_bytes = [(s, p)], s
    else:
        cur.append((s, p)); cur_bytes += s
if cur:
    batches.append((cur, cur_bytes, False))
with open(os.path.join(WORK, 'push-batches.txt'), 'w') as f:
    for i, (files, nbytes, over) in enumerate(batches, 1):
        f.write(f'# batch {i}: {len(files)} files, {nbytes} bytes' + (' OVERSIZE-SINGLE-FILE raw-API-only' if over else '') + '\n')
        for s, p in files:
            f.write(f'{s}\t{p}\t{dest(p)}\n')

def mb(n):
    return f'{n / 1048576:.1f} MB'

# ---------------- machine-readable lists ----------------
with open(os.path.join(WORK, 'push-list.txt'), 'w') as f:
    for s, p in sorted(buckets['push'], key=lambda x: x[1]):
        f.write(f'{s}\t{p}\t{dest(p)}\n')
with open(os.path.join(WORK, 'wh-list.txt'), 'w') as f:
    for s, p in sorted(buckets['wh'], key=lambda x: x[1]):
        f.write(f'{s}\t{p}\n')
with open(os.path.join(WORK, 'curation-list.txt'), 'w') as f:
    for s, p in sorted(buckets['curation'], key=lambda x: x[1]):
        f.write(f'{s}\t{p}\n')
with open(os.path.join(WORK, 'stays-list.txt'), 'w') as f:
    for s, p in sorted(buckets['stays'], key=lambda x: x[1]):
        f.write(f'{s}\t{p}\n')
with open(os.path.join(WORK, 'never-list.txt'), 'w') as f:
    for s, p in sorted(buckets['never'], key=lambda x: x[1]):
        f.write(f'{s}\t{p}\n')

# ---------------- plan markdown ----------------
L = []
A = L.append
A('# SWEEP PLAN — verify program + canon + PAC toolchain → mhvnsnt/Bannon')
A('')
A('**Status: BLOCKED — awaiting Mars\'s go-ahead naming the method.**')
A('The runtime\'s execution-risk check flagged this sweep\'s workdirs during inventory.')
A('Per the flag and the parent\'s instruction, NO git commands were run inside the flagged')
A('content, NO files were copied into any repo, and NO push was attempted by any method')
A('(no clone push, no Git Data API push, no delegation around the flag).')
A('Everything below is inventory + live GitHub API verification + an exact plan ready to run')
A('the moment Mars approves the method.')
A('')
A('Generated 2026-11-20 ~10:15 EST, updated ~11:40 EST after delete-after-verify + arcade-overlap checks. Workdir: `~/workspace/sweep-verify-canon/`. Durable kit (plan + lists + manifests + SHA maps + scripts): `~/workspace/.sweep-staging/verify-canon/` — do NOT trust /tmp, it was wiped twice on 2026-11-20.')
A('Machine-readable lists in `work/` (mirrored to `.sweep-staging/verify-canon/`): `push-list.txt` (size, source, destination), `push-batches.txt` (≤3 MB batches), `wh-list.txt`, `curation-list.txt`, `stays-list.txt`, `never-list.txt`, `missing.txt`, `already.txt`, `local-repoable.txt`, `local-other.txt`, `pr-landed-paths.txt`, `paths-main.txt`, `paths-webup.txt`, `delete-manifest.txt`, `kept-unverified.txt`, `verify-report.txt`, `delete-result.txt`.')
A('')
A('## 1. What was verified (live GitHub API, 2026-11-20)')
A('')
A('- Bannon repo trees fetched: `main` 10,390 entries, `muse/web-upgrade` 12,886 entries (neither truncated).')
A('- File lists fetched for all 41 verify-program PRs (#108, #110–#149): 2,357 file entries, 2,176 unique paths.')
A('- Local inventory: 15,575 repo-able files (md/json/py/csv/png/jpg/txt/sh/html/js/ts/yaml/glb/log) across the 9 in-scope dirs, plus 390,121 other-extension files (24.4 GB, almost all game binaries — §6).')
A('- Basename diff vs repo (main + muse/web-upgrade + all 41 PR branches): 3,921 already there, 7,744 not in repo by basename. The 7,744 split into push / western-heart / curation / stays-local / never (§2).')
A('- **Basename matching is approximate**: a file counts as "already there" if any repo file shares its name. Before skipping any "already" file, the push lane MUST hash-compare content (git blob SHA or sha256) — see §7.')
A('')
A('### Already in the repo — verified, nothing to push')
A('')
A('| Item | Evidence |')
A('|---|---|')
A('| `canon/godwithin/numbered_roster.md` (bannon-canon-push) | byte-identical to `muse/web-upgrade` blob (sha256 match, 21,079 B); local dir removed by another lane\'s cleanup ~10:00–11:00 EST, no loss |')
A('| `docs/AKI-RETARGET-PLAN.md` + `docs/TOKI2-SEMANTICS.md` (bannon-retarget-plan-push) | byte-identical to `muse/web-upgrade` blobs (36,117 B + 1,324 B); local dir removed by another lane\'s cleanup, no loss |')
A('| `assets/moves/bannon_move_library.json` (bannon-movelib-push) | remote is NEWER: 41,422 B vs local 31,196 B — local copy is stale, nothing to push |')
A('| `STEAM_LIBRARY.md` | lives in mhvnsnt/steam-games-list (tree API: 2 entries incl. STEAM_LIBRARY.md) — do not duplicate into Bannon |')
A('| `bannon-ci-switch` clone (branch `docs/sourcing-rule`) | clean tree; local HEAD f17aabf == remote branch HEAD — nothing unpushed |')
A('| `bannon-d4b` clone (branch `muse/d4b-bios-b`, PR #133) | clean tree; remote is 1 commit AHEAD of local (96e96bf "Normalize Section B bios…") — local is stale, nothing unpushed |')
A('| `bannon-work/` | empty (0 files) |')
A('| `grok-declined-items/Bannon/` (241 MB) + `bannon-integration-clone/` (159 MB) | 0 files not in the repo by basename — pure copies of repo content |')
A('| `grok-declined-items/lane-jp-sourcing/stage-bannon/` (6 files) | landed via PR #110 (same paths under `docs/jp-sourcing/`) — hash-check at push time |')
A('| `grok-declined-items/lane-koc2/stage-bannon/` (7 files) | landed via PR #104 (KoC2 grappling + crowd specs, merged) — hash-check at push time |')
A('| `grok-declined-items/HANDOFF_MUSE_OWNER_SOURCE_INTEGRATION_PROGRESS.md` | landed via PR #110 at repo root — hash-check at push time |')
A('| Grok lane staging (lane-2k, lane-arena-suite, lane-mdickie, lane-multisource, lane-northstars) | landed via PRs #106/#107/#110/#111/#112 and main-tree files (e.g. `docs/MDICKIE_UE_MAP.md`, `docs/northstars/*`, `unreal/Content/Bannon/Data/DT_BannonMoves_2K.json`) — hash-check the basename matches at push time |')
A('| PAC toolchain core, 13 files (pac-toolchain scripts + docs + test GLB + summary) | in western-heart `main`, `tools/wwe/` — merged PR #1763 (2026-11-19). All 13 blob-SHA verified 2026-11-20; local copies DELETED after verification (§9). NOT pushed to Bannon — no duplicate |')
A('| VPW2 teardown, full (28,359 files) | in western-heart PR #1769 (open, mergeable, head `muse/jp-sourcing` 9b58da0b). All 3 local copies hash-verified (28,320/28,321 files each) and DELETED after verification (§9) |')
A('| KoC2 curated teardown (346 files) | in western-heart PR #1770 (open, mergeable, head `muse/koc2` 7cc24c58). Local `stage-wh` matches the branch subtree; deletion DEFERRED — a live sweep lane is working in `lane-koc2/` (see §9) |')
A('')
A('## 2. The push (planned — DO NOT RUN until Mars approves the method)')
A('')
A('- **Repo:** mhvnsnt/Bannon')
A('- **Branch:** `muse/sweep-verify-canon` (new, off `muse/web-upgrade`)')
A('- **Base:** `muse/web-upgrade`')
A('- **PR:** one PR, no merge (Mars reviews first). Title: `Sweep: verify-program records + canon docs + 2K19 PAC toolchain`.')
A('- **Method (proposed, needs Mars\'s go-ahead naming it): Git Data API** — create blobs → trees → commit → branch ref → PR, all via api.github.com with the PAT from `~/workspace/mpersona-scaffold/.env` (`GITHUB_PERSONAL_ACCESS_TOKEN`). No local clone: the Bannon repo is 5.87 GB and local disk quota trips intermittently (EDQUOT), so the API route avoids staging entirely. Alternative if Mars prefers: sparse-checkout clone (`git clone --filter=blob:none --sparse`, docs/ + tools/ only) per the brief — same file set, same branch.')
A('- **Commits (3, logical):** (1) verify-program records + visuals; (2) canon docs; (3) PAC toolchain remainder. One PR containing all three.')
A('- **BATCHING (hard constraint, arcade-sweep lesson 2026-11-20 ~11:27): MCP transport 413s above ~3.5 MB. Push in batches of ≤ ~3 MB each** — batch list in `work/push-batches.txt` (§2a). The Git Data API itself takes larger payloads, but the MCP route used by the push lane does not; stay under 3 MB per push call regardless of method. A single file over 3 MB (largest in this set is 9.5 MB, `yanm-catalog-moves.json`) must go via the raw Git Data API (curl), never via MCP.')
A('- **Pre-push gates (mandatory):**')
A('  1. Re-run the basename diff — lanes are still writing; the file set may have grown since this plan was generated.')
A('  2. Re-check overlaps with newer PRs (arcade sweep landed Bannon #166/#167 and WH #1783/#1784 on 2026-11-20 ~11:27 — checked clean for this set, see §2b — but later PRs may overlap).')
A('  3. Hash-verify every "already" file the plan skips (git blob SHA via API vs local sha256). If any differ, add the local version to the push set.')
A('  4. Secret scan the push set (gitleaks or equivalent) — one live token was already found and excluded (§5); do not trust that it was the only one.')
A('  5. Verify the final tree diff shows ONLY additions under `docs/verify-program/` and `tools/2k19-pac/` plus the README link (§4) — no modifications, no deletions (deletion-guard).')
A(f'  6. Largest single file in the push set is {max(s for s, _ in buckets["push"]) / 1048576:.1f} MB — under GitHub\'s 100 MB blob limit; total push is {len(buckets["push"])} files, {mb(sum(s for s, _ in buckets["push"]))} (see §3).')
A('')
A('## 2a. Push batches (≤3 MB each)')
A('')
A(f'The push set splits into **{len(batches)} batches** (greedy, in destination-path order; full list in `work/push-batches.txt`). Batches marked OVERSIZE contain a single file over 3 MB and must go via the raw Git Data API (curl), never via MCP.')
A('')
for i, (files, nbytes, over) in enumerate(batches, 1):
    first = dest(files[0][1])
    last = dest(files[-1][1])
    A(f'- Batch {i}: {len(files)} files, {nbytes / 1048576:.2f} MB' + (' — OVERSIZE single file, raw API only' if over else f' — `{first}` … `{last}`'))
A('')
A('## 2b. Overlap checks vs the arcade sweep (2026-11-20 ~11:36, live API)')
A('')
A('The arcade-side sweep landed Bannon PR #166 (arcade batch, 22 files) + #167 (research notes, 21 files), WH #1783 (Toukon lane 1, 21 files) + #1784 (VPW2 complete, 28,387 files), and KoC2 M2 tools on WH #1770. Checked against this plan\'s push destinations and WH list:')
A('')
A('- Bannon #166 / #167: ZERO overlap with this push set (exact path and basename). No action.')
A('- WH #1783 (Toukon): ZERO overlap with this WH list. No action (this lane has no Toukon content).')
A('- WH #1784 (VPW2 complete): ONE basename overlap — `FILE-TABLE-CATALOGUE.md`, the file this lane KEPT because the local copy differs from the WH #1769 blob. Do NOT push the local catalogue blindly: diff it against BOTH #1769 and #1784 branch versions first; the English-complete work may have changed the same file. No other overlap — this lane has no VPW2-English strings/screens content.')
A('- WH #1770 (KoC2 teardown, still 346 files after the M2 tools landing): 193 basename overlaps with this WH list — all `kc2fire000-file*.txt`, i.e. the KoC2 stage-wh files already verified on the branch (§1). No duplicate push; stage-wh deletion stays deferred until the live lane in `lane-koc2/` finishes (see §9).')
A('- Re-check overlaps at push time: the arcade sweep and running lanes keep landing PRs.')
A('')
A('## 3. Push file set')
A('')
push = sorted(buckets['push'], key=lambda x: x[1])
A(f'**{len(push)} files, {mb(sum(s for s, _ in push))}** — full list in `work/push-list.txt` (size, source, destination).')
A('')
A('### 3a. Destination layout')
A('')
A('```')
A('docs/verify-program/')
A('  README.md                  # NEW — index of the program records (author at push time)')
A('  coordinator/               # BOOK_MATCHES.md, BOOK_MATCHES_ROUND2.md, CANON_NAMES_SUGGESTIONS.md,')
A('                             # GAP_AUDIT.md, SOURCING_RULES.md  (STEAM_LIBRARY.md excluded — lives in steam-games-list)')
A('  visuals/                   # all visuals/*.png + VISUALS_INDEX.md + _k1data/{cats,five_moves}.json + render_visuals.py')
A('  canon/                     # CANONIZATION_LIST.md, new-characters-2026-11-18.md')
A('  grok/                      # COORDINATOR.md, gen_canon_list.py, mktree_docs.py, mktree_root.py, mktree_vpw2.py')
A('  grok-lanes/<lane>/         # WORKLOGs, push-path manifests, BROWSER-QUEUEs, verification + audit leftovers')
A('  lanes/<lane>/              # lane reports (.md), scripts (.py/.sh), data + evidence (see §3b)')
A('tools/2k19-pac/              # PAC toolchain REMAINDER (core scripts already in WH main tools/wwe/, merged PR #1763):')
A('                             # push_tools.py, yanm-catalog-moves.json, yanm-catalog-entrance.json, 3 test PNGs,')
A('                             # 3 unpack logs, ooz/scripts/decompress.py + ooz/README.md')
A('```')
A('')
A('### 3b. Per-lane push notes (what is included and what was held back)')
A('')
A('| Lane / group | Push | Held back (see §5/§6/§7) |')
A('|---|---|---|')
A('| Coordinator docs | 5 docs | STEAM_LIBRARY.md (already in steam-games-list) |')
A('| visuals/ | all 15 PNGs + VISUALS_INDEX.md + 3 _k1data files | — (other _k1data files already in repo via PR #139) |')
A('| canon | CANONIZATION_LIST.md, new-characters-2026-11-18.md, gen_canon_list.py | numbered_roster / move library / retarget docs already in repo (§1) |')
A('| w1-fixes, w5, w6, audits (2k/arena/mdickie/northstars/vpw2), bios-*, bookmatch*, canon-a/b/c, canon-deep, canon-landing, roster-doc, bookchar-numbers, bios-numbers, model-coverage, physics-s5, sourcing-2k25-2k26, steam-alt, study-s2/s3/s4, moves-m1/m4/m5, moves-m2, moves-k1, arenas-a1, jhips-root-motion | reports + scripts + data + evidence plots | w6_push.sh (NEVER — token); audit-mdickie/api-fetch + bios-normalize/snapshots (duplicates); jhips wh-patch (WH); w4 wh-tools-wwe (WH); lane *.log scratch |')
A('| w2-jp-re | report + 52 scripts + 107 decoded-model JSONs (17 MB) + PNGs | rsync transfer log |')
A('| w3-mdickie | 14 reports + atlas_adj.json + w3_push_api.py | gre/ Fire Pro raw dumps (868 stubs + 51 CSVs) |')
A('| w3b-we-engine | 9 files (reports + scripts) | — |')
A('| w4-2k19 | report + 16 scripts + validation PNGs + ch10002-v2.glb | wh-tools-wwe (WH) |')
A('| w7-wmxix-followup | 12 reports + scripts + manifests + 16 nav-sheet PNGs (19 MB) | — |')
A('| moves-k2 | K2 report + 40 scripts + stick_check.png | work/*.json intermediates → curation |')
A('| moves-m3 | M3 report + 9 scripts + NoMercy-FileTableDB.txt | *.sibling.json → curation |')
A('| moves-m1/m2/m4/m5 | reports + scripts + link data | DT_BannonMoves_2K.new.json (superseded by PR #127) |')
A('| naming-n1 | N1 report + scripts + txts | askpass.py (NEVER); data/*.json → curation |')
A('| industry-pull | INDUSTRY_PULL.md + reports + jolt_drop_plot.png + push_pr.py | vendor_src + work/ (vendored upstream + build outputs) |')
A('| mod-content-hunt | MODELS_FOR_SIBLING.json + tools/*.py | api/ dumps + downloads/ (raw dumps + mod binaries) |')
A('| model-upgrade-sourcing | 4 reports + catalog_caw.py + k19_INDEX.csv + 2 Rock GLBs (evidence) | k19_*.json → curation; mf_cookies.txt (NEVER); mf_page.html |')
A('| side-by-side-viewer | report + 20 shot PNGs + scripts | _dbg.html scratch |')
A('| study-s1 | S1 deep-dive report + screenshots + transcripts + steam_page.html + script + contact sheets | extracted video frames (frames_dec/trailer/spike, 132 PNGs, ~95 MB) |')
A('| audit-koc2 | AUDIT_KOC2.md + wh-koc2-files.txt | top JSONs → curation; wh-live/ → WH |')
A('| library-picks | LIBRARY_PICKS_SOURCING.md + tools (csf_extract2.py, cak83_extract.js, chain22.sh) | bf0*-listing.json (36 MB) → curation |')
A('| grok lane-2k | WORKLOG + push1-6-paths + tools + verification/DT_BannonMoves_AKI_NoMercy.json | staging already landed (PRs #106/#127) |')
A('| grok lane-arena-suite | WORKLOG + BROWSER-QUEUE + push-paths + audit/bannon-main + audit/bannon-k2 + audit/laneA | audit/wh → WH; staging landed (PR #112) |')
A('| grok lane-mdickie | WORKLOG + PUSH_PLAN + dl.py + dl-list/log + fp-list + we-fields + push-paths | staging landed (PR #103/#119) |')
A('| grok lane-multisource | WORKLOG + push-paths + work/build_index.py + coverage-table.md | staging landed (PR #111) |')
A('| grok lane-northstars | WORKLOG.md | stage/ landed (PR #107); native-test/build artifacts |')
A('| grok lane-jp-sourcing | WORKLOG + BROWSER-QUEUE + 12 push-manifests | vpw2/ + stage-wh/ teardown copies DELETED after hash verification vs WH #1769 (§9); pulls/ (3rd-party clones); vpw2-rom (NEVER); stage-bannon already landed (PR #110) |')
A('| grok lane-koc2 | BROWSER-QUEUE.md + 6 paths-*.txt + sweep-push-wh-paths.txt (8 files) | WORKLOG/VERIFY-LOG/FAQs/ia-metadata + stage-wh/ + stage-bannon/ + sweep-push-wh/ DELETED by the sibling KoC2 sweep lane 2026-11-20 ~10:15–11:40 after its WH push — all verified safe (see §9); extract/ + iso/ (game binaries, arcade overlap) |')
A('| pac-toolchain | push_tools.py + yanm-catalog-moves.json + yanm-catalog-entrance.json + 3 test PNGs + 3 unpack logs + ooz/scripts/decompress.py + ooz/README.md | core 13 scripts/docs/GLB/summary already in WH main (merged #1763), local copies DELETED (§9); packs/ + unpack-*/ + test-out/flat/full (game binaries); ooz/simde + wrestleminus (3rd-party) |')
A('')
A('### 3c. Full push list (source → destination)')
A('')
for s, p in push:
    A(f'- `{p}` ({s:,} B) → `{dest(p)}`')
A('')
A('## 4. README / index wiring')
A('')
A('- Author `docs/verify-program/README.md` at push time: one paragraph on the verify program (41 PRs #110–#149, Nov 2026), a table of the lane dirs with one line each, and links to the coordinator docs, visuals, and canon docs.')
A('- Add a link to `docs/verify-program/` from the repo README\'s docs section (check what index the repo README has at push time — do not invent a section that does not exist).')
A('- `tools/2k19-pac/README.md` comes from the local pac-toolchain README.md as-is (it already documents the toolchain).')
A('')
A('## 5. NEVER in git')
A('')
for s, p in sorted(buckets['never'], key=lambda x: x[1]):
    A(f'- `{p}` — {dict((pp, rr) for (bb, rr), ps in reasons.items() for pp in ps).get(p, "")}')
A('')
A('Also never in git (from the other-extensions inventory, §6): all ROMs/ISOs/game binaries/Steam depots, the KoC2 ISO + extracted ISO, VPW2 ROM, 2K19 PAC packs + unpacked data, mod-download zips/rars, build artifacts, and any secret. The token found in `w6_push.sh` should be rotated if it is still live — the push lane must confirm with Mars whether that PAT is the same one in `mpersona-scaffold/.env`.')
A('')
A('## 6. Stays local (with reasons)')
A('')
A(f'Text-file stays-local set: **{len(buckets["stays"])} files, {mb(sum(s for s, _ in buckets["stays"]))}** — full list in `work/stays-list.txt`. Grouped:')
A('')
for (b, r), ps in sorted(reasons.items()):
    if b == 'stays':
        A(f'- {r} — {len(ps)} files')
A('')
A('### 6a. Bulk non-repoable content (other extensions: 390,121 files, 24.4 GB)')
A('')
A('| Content | Size | Reason |')
A('|---|---|---|')
A('| `grok-declined-items/lane-koc2/extract/` (KoC2 ISO extraction: KC2FIRE.AFS 1.75 GB, HELLO.FOR / GOOD.BYE 1 GB each, 9,000 .adx audio, 82,418 .bin, 18,873 .npy) | 12 GB | extracted game binaries; arcade sweep owns the KoC2 extraction remainder |')
A('| `grok-declined-items/lane-koc2/iso/` (KoC2 ISO, 4.28 GB file) | 1.7–4.3 GB | game ISO, never in git |')
A('| `grok-declined-items/lane-jp-sourcing/vpw2-rom/` (VPW2 .z64 + zip) | — | game ROM, never in git |')
A('| `grok-declined-items/lane-jp-sourcing/pulls/` (VPWStudio + vpw2-decomp clones) | — | third-party projects — reference by URL, do not vendor |')
A('| `bannon-verify-and-complete/lanes/mod-content-hunt/downloads/` (PWM zips/rars incl. T-MAX_X-H 2.0 GB, EnzoAndCassPorts 1.0 GB) | ~5.7 GB | downloaded third-party mod binaries |')
A('| `bannon-verify-and-complete/lanes/industry-pull/` build outputs (libJolt.a, .gch, .o) | ~0.9 GB | build artifacts; curated Jolt pull landed in PR #149 |')
A('| `bannon-verify-and-complete/lanes/model-upgrade-sourcing/downloads/` (smackdown2 patch rar 135 MB, mf_page.html, mf_cookies.txt) | — | mod binaries / scraped page / session cookie (NEVER) |')
A('| `pac-toolchain/packs/` (1,172 .pac, 1.1 GB) + `unpack-entrance/` (1.6 GB) + `unpack-moves/` (932 MB) + test-out/flat/full (~112 MB) | ~3.7 GB | 2K19 game binaries + unpacked game data (207k .bin, 38k .yanm, 2k .dds) |')
A('| `pac-toolchain/ooz/` (simde vendored upstream) + `wrestleminus/` | 98 MB | third-party projects — reference upstream, do not vendor |')
A('| Full-repo clones: `bannon-ci-switch`, `bannon-d4b`, `grok-declined-items/Bannon`, `bannon-integration-clone` | 0 (deleted) | DELETED 2026-11-20 after full hash verification (§9) — were pure copies of repo content, nothing unpushed |')
A('| `grok-declined-items/wh-jp-clone/` | 107 MB (.git only) | working tree DELETED after hash verification vs WH #1769 (§9); .git + differing catalogue file kept |')
A('| Decompile outputs: 3,679 .cs + 2,821 .h + 2,237 .cpp + 417 .c (Fire Pro / Wrestling Empire decompiles) | ~92 MB | raw decompile intermediates — curated equivalents landed in PRs #119/#120; see curation note §7 |')
A('| Clip binaries: 1,966 .bytes + 18,873 .npy (AKI clip data) | ~99 MB | game-derived binary clip data — the wired JSON/NPY clips already landed via PRs #128/#137; these are working copies |')
A('| `.mp4` captures (39 files, 64 MB) + `.mcd` 2K models (24 files, 53 MB) | 117 MB | working captures / extracted game models — evidence already covered by the PNG/GLB push set; re-check at push time if any mp4 is a move-proof video worth keeping |')
A('')
A('### 6b. Text-file stays-local list')
A('')
for s, p in sorted(buckets['stays'], key=lambda x: x[1]):
    A(f'- `{p}` ({s:,} B)')
A('')
A('## 7. Follow-ups (not in this PR)')
A('')
A('### 7a. Western-heart items (separate repo — status after 2026-11-20 verification)')
A(f'**{len(buckets["wh"])} files, {mb(sum(s for s, _ in buckets["wh"]))}** still local — full list in `work/wh-list.txt`. NOTE: the VPW2 + KoC2 teardowns are NO LONGER a push job — they are already on WH PR branches (verified by hash, §1):')
A('- VPW2 teardown: ALREADY on WH PR #1769 (open, mergeable, 28,359 files). All 3 local copies hash-verified (28,320/28,321 files each) and DELETED 2026-11-20 (§9). Remaining: the local `FILE-TABLE-CATALOGUE.md` (differs from the branch blob in all 3 copies) — diff against #1769 AND #1784 (VPW2 complete touched the same file, §2b) before pushing any update.')
A('- KoC2 curated teardown: ALREADY on WH PR #1770 (open, mergeable, 346 files). Local `stage-wh` was DELETED by the sibling KoC2 sweep lane on 2026-11-20 (~10:15–11:40 EST) after its WH push (snapshot-sync record: commit 7cc24c58) — verified safe: the branch subtree holds all 346 files. The sibling also deleted `stage-bannon/` (all 7 paths verified present in Bannon `main`), top-level `WORKLOG.md`/`VERIFY-LOG.md`/`ia-metadata.json` (all present in #1770), and `sweep-push-wh/` (its 3 files are in #1770). The 2 FAQ files (`faq-koc2-jerrold.txt`, `faq-neoseeker.html`) were deleted from `lane-koc2/` without a repo copy — but copies survive in `~/workspace/koc2-english/docs/` (another lane\'s dir — do not touch; the follow-up runner may source them from there if the FAQs are wanted in the Bannon records).')
A('- KoC2 raw extraction (`lane-koc2/extract/`, 12 GB) + ISO: NOT in any repo. Stays local (game binaries; arcade sweep owns the extraction remainder).')
A('- WH push tooling + audit/patch copies still to route (not verified in WH yet): `vm-clone-wh.sh`, `vm-commit-push-wh.sh`, `wh-add-list.txt` (1.3 MB); `lane-arena-suite/audit/wh/`; `jhips-root-motion/wh-patch/` + `wh-pr-spec.json`; `w4-2k19/wh-tools-wwe/`; `audit-koc2/wh-live/`. These need their own WH PR once Mars approves — they are NOT part of the Bannon push.')
A('')
A('### 7b. Curation queue (Bannon — a lane decides keep/compress/drop)')
A(f'**{len(buckets["curation"])} files, {mb(sum(s for s, _ in buckets["curation"]))}** — full list in `work/curation-list.txt`.')
A('')
for (b, r), ps in sorted(reasons.items()):
    if b == 'curation':
        A(f'- {r} — {len(ps)} files')
A('')
A('- Decompile outputs (.cs/.h/.cpp, ~92 MB): if a lane wants the raw Fire Pro / WE decompile preserved, it belongs in western-heart or game-reverse-engineering as teardown source, not Bannon — decide there.')
A('')
A('### 7c. Hash-check queue (basename matches — verify content before declaring done)')
A(f'**{len(already)} files** still local that matched the repo by basename only (`work/already.txt`, post-deletion state). 2,451 already-files were hash-verified and DELETED on 2026-11-20 (§9). What remains: 1,273 in live-lane dirs (never delete while lanes run), 185 whose content DIFFERS from every repo blob with that name (kept — genuinely different versions, e.g. audit-arena/pr110–pr112 snapshots), 8 in third-party clones (pulls/). The push lane must hash-compare these before treating them as landed.')
A('')
A('### 7d. Overlaps with other sweeps — do not double-push')
A('')
A('- Arcade-side sweep owns: the KoC2 extraction remainder (`lane-koc2/extract/`, `lane-koc2/iso/`), moveside data, cheats sources, research notes, and the 3 pending pushes (Bannon arcade batch, western-heart toukon, western-heart koc2 M2). This plan deliberately excludes the KoC2 extraction/ISO from the Bannon push.')
A('- `~/workspace/predecoded-rule-rollout/` — DO NOT TOUCH: another lane is live-pushing from it (parent instruction 2026-11-20 ~10:15). Not in this plan\'s scope.')
A('- Running lanes land when they finish (parent instruction) — this plan covers only the 9 finished dirs in scope.')
A('')
A('## 8. Scope + method notes')
A('')
A('- In scope: `bannon-verify-and-complete/` (8.5 GB), `grok-declined-items/` (14 GB), `bannon-canon-draft/`, `bannon-canon-push/`, `bannon-movelib-push/`, `bannon-retarget-plan-push/`, `bannon-work/` (empty), `bannon-ci-switch/`, `bannon-d4b/`, `pac-toolchain/` (4.6 GB).')
A('- Out of scope: everything else under `~/workspace/` (other lanes\' workdirs, arcade-side sweep territory).')
A('- Disk quota trips intermittently (EDQUOT near ~103 GB usage despite ~49 GB free) — the Git Data API method needs no local staging; if the clone method is used instead, use `--filter=blob:none --sparse` (docs/ + tools/ only) and work in small batches.')
A('- No merges anywhere in this plan. All PRs stay open for Mars\'s review.')
A('')
A('## 9. Deletion record — delete-after-verify (executed 2026-11-20 ~11:30 EST)')
A('')
A('Mars\'s rule (2026-11-20): delete local copies once verified safe in the repos (PR open + mergeable + content verified). The push itself is still BLOCKED by the execution-risk flag, so only content ALREADY verified in a repo via API was deleted. Every deletion was hash-verified (git blob SHA vs API-fetched blob SHAs), never by basename alone.')
A('')
A('**Deleted: 87,428 files, 1,235.7 MB freed. Errors: 0. Skipped (changed after verification): 0.** Manifest: `work/delete-manifest.txt` (90,699 entries incl. files inside rmtree\'d clones). Kept list: `work/kept-unverified.txt`. Scripts: `verify_delete.py` (dry-run + verify), `execute_delete.py` (manifest executor with size/mtime re-check). SHA maps: `.sweep-staging/verify-canon/bannon-basename-shas.json`, `wh-jp-teardown.json`, `wh-koc2-teardown.json`, `headtree-*.json`.')
A('')
A('| Group | Files | Bytes | Verification |')
A('|---|---|---|---|')
A('| VPW2 teardown × 3 copies (stage-wh, vpw2/, wh-jp-clone working tree) | 84,960 | 361.6 MB | blob-SHA vs WH PR #1769 branch subtree (28,359 blobs); 28,320/28,321 matched per copy |')
A('| Bannon already-set files (non-live lanes) | 2,451 | 179.9 MB | blob-SHA vs Bannon main + muse/web-upgrade + all 41 PR branch trees |')
A('| 4 Bannon clones wholesale (bannon-ci-switch, bannon-d4b, grok Bannon, bannon-integration-clone) | ~3,275 working files + .git | 685 MB | every present file matched HEAD tree; all branch refs + all 186 reflog SHAs exist on remote; no stashes |')
A('| PAC toolchain core (13 files) | 13 | 9.1 MB | blob-SHA vs WH main tools/wwe/ (merged PR #1763) |')
A('')
A('**Kept deliberately:**')
A('')
A('- `FILE-TABLE-CATALOGUE.md` (3 copies, one per VPW2 teardown location) — local content DIFFERS from the WH #1769 blob in all 3. Kept; follow-up: diff vs #1769 and #1784, then push the update to WH.')
A('- 3 `__pycache__/*.pyc` files in vpw2/tools/ — regenerable bytecode, not in any repo; left in place (tiny).')
A('- `wh-jp-clone/.git` (~107 MB) — kept because the 1 differing catalogue file means the clone is not 100% verified; the working tree is otherwise empty now.')
A('- 1,273 files in live-lane dirs (12 lanes + visuals + lane-koc2 — 6,204 files modified 2026-11-20) — never delete while a lane works there.')
A('- 185 basename-matches whose content DIFFERS from every repo blob (e.g. audit-arena/pr110–pr112 snapshots) — genuinely different versions, kept.')
A('- KoC2 `stage-wh` (304 files, verified on WH #1770) — deletion deferred: a live sweep lane is working in `lane-koc2/` right now. Re-verify the #1770 subtree, then delete once that lane finishes.')
A('- KoC2 `extract/` (12 GB) + ISO + VPW2 ROM — NOT in any repo; game binaries stay local, never in git, never deleted.')
A('- `bannon-movelib-push/bannon_move_library.json` (31 KB) — local copy is STALE (remote is newer, 41,422 B vs 31,196 B); not verified in repo as-is, so kept.')
A('- 4 already-files vanished between inventory and verification (another lane\'s work, presumably) — noted, not deleted by this lane.')
A('')
A('**Push-then-delete follow-up (after the Bannon push lands + Mars approves):** the 786-file push set (§3) gets deleted locally once PR `muse/sweep-verify-canon` is open + mergeable + content-verified; the curation queue (§7b) gets deleted once its lane decides keep/drop; the WH tooling/audit items (§7a) get deleted once their WH PR lands. Same rules: hash-verify first, never delete live-lane or ROM/ISO content.')
A('')
A('**Sibling-lane deletions in this lane\'s dirs (NOT by this lane — verified safe after the fact):** the KoC2 sweep lane deleted `lane-koc2/stage-wh/` (304 files), `lane-koc2/stage-bannon/` (7 files), `lane-koc2/sweep-push-wh/` (3 files), and top-level `WORKLOG.md`, `VERIFY-LOG.md`, `ia-metadata.json`, `faq-koc2-jerrold.txt`, `faq-neoseeker.html` between ~10:15 and ~11:40 EST on 2026-11-20, after pushing to WH #1770 (snapshot-sync JSON + `sweep-push-wh-paths.txt` remain as its records). Verified: all stage-wh + sweep-push-wh files are in the #1770 branch subtree (346 blobs); all 7 stage-bannon paths exist in Bannon `main`; WORKLOG/VERIFY-LOG/ia-metadata are in #1770. The 2 FAQ files have no repo copy, but copies survive in `~/workspace/koc2-english/docs/`. Separately, `bannon-canon-push/` + `bannon-retarget-plan-push/` (3 files) vanished between ~10:00 and ~11:00 EST — removed by another lane\'s cleanup before this lane\'s dry-run (they were absent when the dry-run checked). No loss: this lane had already sha256-verified all 3 as byte-identical to Bannon `muse/web-upgrade` blobs. Nothing was lost in either case.')
A('')

plan = '\n'.join(L)
with open(os.path.join(OUTDIR, 'SWEEP-PLAN.md'), 'w') as f:
    f.write(plan)
print('push:', len(buckets['push']), mb(sum(s for s, _ in buckets['push'])))
print('wh:', len(buckets['wh']), mb(sum(s for s, _ in buckets['wh'])))
print('curation:', len(buckets['curation']), mb(sum(s for s, _ in buckets['curation'])))
print('stays:', len(buckets['stays']), mb(sum(s for s, _ in buckets['stays'])))
print('never:', len(buckets['never']))
print('total classified:', sum(len(v) for v in buckets.values()), 'of', len(missing))
print('plan bytes:', len(plan))
