#!/usr/bin/env python3
"""Push the staged Tier 0 payload to mhvnsnt/Bannon via the Git Data API.
Branch: muse/2k26-boltin-tier0 vs muse/web-upgrade. No merges, no force-push.
Reads the PAT via tools/ghapi.py (never prints it). Idempotent-ish: if the
branch already exists at the same commit, it stops before creating a duplicate.
"""
import base64, hashlib, json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ghapi import call

REPO = 'mhvnsnt/Bannon'
BRANCH = 'muse/2k26-boltin-tier0'
BASE = 'muse/web-upgrade'
STAGE = os.path.expanduser('~/workspace/bannon-2k26-boltin/pull-tiers/stage')

def main():
    # 1. base head
    ref = call('GET', f'/repos/{REPO}/git/ref/heads/{BASE}')
    base_sha = ref['object']['sha']
    base_commit = call('GET', f'/repos/{REPO}/git/commits/{base_sha}')
    base_tree = base_commit['tree']['sha']
    print(f'base {BASE} = {base_sha[:12]} tree {base_tree[:12]}')

    # 2. check branch doesn't already exist
    try:
        existing = call('GET', f'/repos/{REPO}/git/ref/heads/{BRANCH}')
        print(f'BRANCH ALREADY EXISTS at {existing["object"]["sha"][:12]} — aborting, inspect first')
        return 1
    except SystemExit:
        print('branch does not exist yet — good')

    # 3. blobs
    files = []
    for root, _dirs, names in os.walk(STAGE):
        for n in sorted(names):
            p = os.path.join(root, n)
            files.append(os.path.relpath(p, STAGE))
    print(f'{len(files)} files to push')
    entries = []
    blob_shas = {}
    for rel in sorted(files):
        with open(os.path.join(STAGE, rel), 'rb') as f:
            raw = f.read()
        # verify local git blob sha (what GitHub will return)
        local_sha = hashlib.sha1(b'blob %d\x00' % len(raw) + raw).hexdigest()
        blob = call('POST', f'/repos/{REPO}/git/blobs', {
            'content': base64.b64encode(raw).decode(), 'encoding': 'base64'})
        assert blob['sha'] == local_sha, f'sha mismatch {rel}: api {blob["sha"]} local {local_sha}'
        blob_shas[rel] = blob['sha']
        entries.append({'path': rel, 'mode': '100644', 'type': 'blob', 'sha': blob['sha']})
        print(f'  blob {rel} {len(raw)}B {blob["sha"][:12]} OK')
    with open(os.path.expanduser('~/workspace/bannon-2k26-boltin/pull-tiers/push-blob-shas.json'), 'w') as f:
        json.dump(blob_shas, f, indent=1)

    # 4. tree + commit + ref
    tree = call('POST', f'/repos/{REPO}/git/trees', {'base_tree': base_tree, 'tree': entries})
    print(f'tree {tree["sha"][:12]}')
    commit = call('POST', f'/repos/{REPO}/git/commits', {
        'message': ('2K26 pull tiers: Tier 0 decoded tables + Tier 2-3 tables + Tier 4 plan\n\n'
            'Entrance assignments (631 sets + 606 victory + 2,080 hash registry + 302 trons),\n'
            'tag teams (40), match creator tables (156 configs), Universe data (36 sections,\n'
            '29 named shows), MyGM stars (479, all named) + star phrases (63), tag finishers\n'
            '(31), referees, weight classes, locations (800), GameplayGroup + MotionParameterGroup\n'
            'summaries, BANNON_2K26_TIER0 brick, decoder tooling, decode report, Tier 4 plan,\n'
            'community sources. Sdb strings BLOCKED (2K26 .sdb files are file-level encrypted);\n'
            '13 Tier 2-3 files BLOCKED (not in any extracted subset, need CAK extraction).\n'
            'Harness-verified brick; gitleaks clean.'),
        'tree': tree['sha'], 'parents': [base_sha]})
    print(f'commit {commit["sha"]}')
    call('POST', f'/repos/{REPO}/git/refs', {'ref': f'refs/heads/{BRANCH}', 'sha': commit['sha']})
    print(f'branch {BRANCH} created')

    # 5. PR
    pr_body = """## 2K26 pull tiers — Tier 0 decoded + Tier 2–3 tables + Tier 4 plan

Pull + decode + wire of the remaining tiers from PR #174's sweep. **No merges** — open PR vs `muse/web-upgrade` for review.

### What landed

**Tier 0** (bf02 tables, already extracted on the VM — no CAK work):
- Entrance assignments: 631 entrance sets + 606 victory rows + 2,080-row hash registry + 304 motion-table rows + 302 titantron setups (`assets/creation/wwe2k26-tier0-entrance-assignments.json`)
- Tag teams: 40, members verified as charIds (Usos, New Day, Kabuki Warriors spot-checked) (`assets/creation/wwe2k26-tier0-teams.json`)
- Match creator: 156 configs as enable-masks + definitions (`assets/matchtypes/wwe2k26-match-creator-tables.json`) — encoding is presence, not value (present slots are always 0); config→match-type mapping needs GameTypeData (blocked)
- Universe: 36 sections, 29 shows ALL NAMED ("Custom PLE", "NXT New Year's Evil", "SNME 38"), 358 charId stat rows, 391 charId↔charId pairs (`assets/modes/wwe2k26-universe-data.json`)
- MyGM stars: 479, ALL NAMED — the Sdb-free naming source (names match titantron slugs 194/201) + 63 star phrases (`assets/modes/wwe2k26-mygm-stars.json`)

**Tiers 2–3** (already extracted only): tag finishers (31), referees (61), weight classes (4+4), locations (800), string DBs (6), GameplayGroup (74 sections) + MotionParameterGroup (11 sections) structural summaries (`assets/data/wwe2k26-tier23-tables.json`)

**Brick:** `tools/bricks-2k26/BANNON_2K26_TIER0.html` — `window.BANNON_2K26_TIER0` (entranceFor/victoryFor/tronFor/teamFor/matchConfig/universeShows/mygmStar…), detects + extends the PR #174 sweep bricks at runtime, works standalone when they're absent. Kill switch: `localStorage bannon_2k26_tier0 = "off"`. Harness-verified (Node, fake DOM).

**Docs + tools:** `docs/2K26-PULL-TIERS.md` (per-file decode notes + join hit rates), `docs/2K26-TIER4-PLAN.md`, `docs/2K26-PULL-TIERS-COMMUNITY-SOURCES.md`, decoder tooling under `tools/2k26-pull-tiers/` (generic FlatBuffers walker built on AuroraForge's jsfb-append-lib).

### Verified joins (hit rates in the decode doc)
- Victory.f9 == Entrance.f8 for 522/598 shared row keys; 598/606 keys overlap
- TronSetup f1 = charId (171/171); movie = `ent_<charId>_0_0` (170/171)
- Teams members = charIds (112/112); stars f0 = charId (479/479), names match slugs (194/201)
- Universe f6 charIds (358/358), f5 pairs both sides (391/391), tag finishers both charIds (31/31)

### BLOCKED (exact blockers, nothing forced)
- **Tier 1 Sdb strings:** all 12 2K26 `.sdb` files are high-entropy throughout with no readable header — a whole-file outer encryption layer. Every available community decoder tested and failed (Aurora sdb-2k26, legacy rolling-XOR, CAK decodePairs with bf03 key `0xff049eb2`, AuroraCakHelper RecoverPayload, repeating-XOR, 4 KB header scan). Lead for a future lane: ENG.sdb and GER.sdb share the ciphertext fragment `J@_(ek8$C` (stream-cipher keystream reuse). Tools that can read 2K26 .sdb (Tribute 26, FTribTool) are closed/Patreon.
- **Tier 2–3 missing files** (not in any extracted subset, need CAK extraction): AttackData, GameTypeData, TagRuleData, GameplayData, MatchTableData, BeltPlateModifyData, MusicList, AudioMoveData, CAM MoveData/PreviewData, CAAParameters, all 4 Subtitles, PyroSFXData, GhostWriter.
- **Tier 4:** plan only. 7 unknown CAKs (51/56/57/60/61/80/100), 95.94 GB stored, copies only inside FitGirl bins; needs 13–22 GB free per CAK, one at a time, after the raw push finishes and the VM disk recovers (VM is 100% full; raw push driver dead — parent-owned, disk follow-up lane on it).

### Caveats
- Brick proof is harness-only, NOT in-game. Sweep bricks live on PR #174's branch, not on `muse/web-upgrade` yet.
- GameplayGroup / MotionParameterGroup are structural summaries, not full record dumps (7.1 MB + 32 MB decoded JSON in the lane workdir).
- CharProfileTable + CharMoveSetDataTable NOT re-decoded — hashes match the movesets lane's copies exactly; referenced for joins.
- Gitleaks clean. All 16 blob SHAs verified against local git hashes.
"""
    pr = call('POST', f'/repos/{REPO}/pulls', {
        'title': '2K26 pull tiers: Tier 0 decoded tables + Tier 2-3 tables + Tier 4 plan',
        'head': BRANCH, 'base': BASE, 'body': pr_body})
    print(f'PR #{pr["number"]}: {pr["html_url"]} mergeable={pr.get("mergeable")}')
    with open(os.path.expanduser('~/workspace/bannon-2k26-boltin/pull-tiers/push-result.json'), 'w') as f:
        json.dump({'branch': BRANCH, 'head_sha': commit['sha'], 'pr': pr['number'],
                   'pr_url': pr['html_url'], 'base': base_sha}, f, indent=1)
    return 0

if __name__ == '__main__':
    sys.exit(main())
