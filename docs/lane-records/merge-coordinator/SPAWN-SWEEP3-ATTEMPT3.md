# SWEEP 3 — ATTEMPT 3 SPAWN BRIEF (owed; spawn blocked on DB pool timeouts ~18:26–18:28 EST)

Spawn this lane as soon as the DB pool recovers. Two spawn attempts failed
(sqlx pool timeout). Do NOT re-verify from scratch — state was verified via
the GitHub API + MERGE_LOG.md at ~18:26 EST (below).

## Verified state (~18:26 EST)
- Head is `76388e55` ("Merge PR #400: Body proportions — continuous pose
  drive (2K26-grounded fix)").
- Attempt 2 (80c1795c) DIED ~18:24 EST on a compaction timeout
  (infrastructure, not a task failure) — but it LOGGED its work (entries
  118–123): #397 (branding, 90d82615), #387 (desk fix, 0698dc42), #393
  (audio v5, 63e7c58b), #394 (docs, a3d9b36c), #395 (hidden props,
  957c28e9), #392 (Gap 5 rebrands, cd5e8fde). All endpoint merges, verified.
- #400 merged 2026-11-22T23:15:22Z (merge commit 76388e55, branch commit
  0e4c43cd, "Body proportions: continuous pose drive — parallel-transport
  aim, _cj re-apply, H_ helper exclusion", supersedes #333) — NOT in the
  log yet. Merged by attempt 2 in its last minutes or directly by another
  lane; verified merged on origin.
- Open vs muse/web-upgrade: #386, #388, #398, #382 (DRAFT), #198.
  #398 SETTLED (Lane C lane done ~18:38 EST, open + mergeable, 239/239
  blobs verified, VM copies deleted). #399 is OPEN but its base is NOT
  muse/web-upgrade (Lane C PR2, arcade-side) — out of scope.

## Jobs, in order
1. BACKFILL + VERIFY THE LOG. Check entries 116 (#391 merged) + 117 (#389
   closed unmerged) are present and correct; add the #400 entry with the
   details above; note #396 (landing lane, head 9f27395b, batch 2: 14
   female refs + Goldust/Garcia/Eddie/HBK/Kelly) as a concurrent merge if
   it isn't already logged. Verify each entry against origin (merged=True,
   branch head = merge commit, parents).
2. MERGE THE REMAINING QUEUE: #386 (Tripo #1: Kiko Tanaka default swap +
   4 library rows, branch muse/tripo-wireup-2) and #388 (Roster + movesets
   for all 591 audit people, branch muse/audit-roster-591). Endpoint merge
   first; manual merge3 fallback per the sweep-2 pattern and repo
   AGENTS.md lessons (verify by ancestry + blob presence under concurrent
   merges, never trust api_merge.py's head-equality assert; contents API
   truncates files >1MB — verify by blob SHA). Log each merge as you go.
3. #398 (Lane C VM sweep round 2, PR1, branch
   muse/lane-c-vm-sweep-2026-11-22, head 5c69420b, 239 files): MERGE —
   the Lane C lane is DONE (confirmed ~18:38 EST), PR open + mergeable,
   239/239 blob SHAs verified on origin. README FLAG: #398 creates
   docs/evidence/vm-sweep-2026-11-22-round2/README.md (3,379 B) and #399
   creates the SAME path on muse/wrestling-arcade with DIFFERENT content
   (777 B). No merge conflict on web-upgrade (different bases — #398 is
   a new file here), but NOTE the divergence in the log entry so a future
   port/sync reconciles the two versions instead of clobbering one.
4. SKIP #382 (DRAFT, TNA Impact PS2) and #198 (standing SKIP, content in
   via #220). Do NOT touch #399.
5. REPORT: final head SHA, full list of what was merged + verified, counts
   after merges (model_sources.json characters, NEW_CANON keys, library
   pairs, defaults, alts, roster entries), and #398's disposition.
   Do NOT deploy anything and do NOT touch the Oracle VM (SSH down with
   banner-exchange timeouts since ~17:30 EST).

## Workdir / auth
Workdir ~/workspace/bannon-merge-coordinator/ — APPEND to MERGE_LOG.md
(do not restart it); auth via ./gh.sh there. Rate limit was healthy
(4,947/5,000 at ~17:22); check first and stop if the secondary limit trips.
