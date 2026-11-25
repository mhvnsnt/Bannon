# MASTER HANDOFF — Bannon: land everything

Owner order (2026-11-23 ~10:53 EST): get EVERYTHING we've worked on — every single
file, everything on the computer, even the ones that are hard to find — pushed to
the repos, merged cleanly where they merge, landed in the repos, nothing held
hostage — and handoff documents for all the agents working on this stuff.

Sweep date: 2026-11-23. Coordinator: land-everything subagent.
Full inventory: [INVENTORY.md](sandbox://workspace/bannon-everything-landed/INVENTORY.md)
Lane handoffs: `~/workspace/bannon-everything-landed/handoffs/`
Work notes: `~/workspace/bannon-everything-landed/work/`

## What the sweep covered
- **127,503 files** in the workspace (excluding the browser cache dir). The 54 bulk
  dirs alone hold **93,949 files / ~74.7 GB** (see `work/bulk-data.md`).
- **1,472 Bannon repo path entries already pushed** (1,456 unique paths — 16 are
  re-pushes of the same path on a later commit) across 24 sync records and 16
  branches (see `work/pushed-paths.tsv` and `work/pushed-summary.md`): VPW2 clips
  751, batch 1–5 docs 638, push-merge-all 18, web-upgrade (Buckets A + C) 16,
  tekken-koc2 14, tier0 8, TNA 6, hidden-props 6, choosable 6, tekken-precracked 4,
  handoff-docs 3, brawl-arenas 2. 15 of 16 branch heads still match their sync
  records exactly; the one exception is `muse/push-merge-all-2026-11-22` (head
  moved to `91cc4524`, past the sync commit — ancestry unverified).
- **5,695 staged-but-never-pushed files** (see `work/never-pushed.tsv`): 5,541 VPW2
  land-staging clips (chunks 3–25, blocked on approval — v3.2 re-stage owed),
  137 precracked tekken show files, 17 content-merge d2-cas entries (15 files +
  2 path-list files — 14 of the 15 files are now staged in bucket G; the
  hair-growth doc rides in from the newer `bannon-hair-growth-bricks/` copy).

## Push order for the parent (branch muse/web-upgrade, PR #424)
Current head verified: `cc12d566` (Bucket C). Main head: `4f02c164`.
Push each bucket in its own call; verify the head before each push; write the sync
record after each confirmed push; read back pushed files to verify.

1. **Bucket B** — `push-stage-B/` + `push-B-paths.txt` — 9 merged text files,
   259,546 B. Verified: all 6 Python files compile, .cjs passes node --check,
   zero conflict markers. NOTE: `buckets/B/_merge/*/merged` intermediates still
   contain conflict markers — working files only, NEVER push them.
2. **model_sources.json** — OWN call — `buckets/B/src/data/model_sources.json`,
   1,089,120 B, sha256 `f202a1f6…`, 738 characters, 131 Tripo tags, valid JSON.
3. **Bucket D** — Tripo inventory + attire order rule (2 files, 56,817 B).
4. **Bucket E** — CANON_MODELS.md with Tripo labels (1 file, 9,196 B).
5. **FIXES bucket** — 35 files, 397,830 B (playability + performance + PWA).
6. **Bucket F** — 17 files, 160,388 B (audit fix fragments + splice + test, at
   `tools/bricks-2k26/fixes/audit/`). CHOSEN over the old AUDIT bucket (same files
   at `tools/bricks-2k26/audit/` — dropped as a duplicate, manifest deleted).
7. **PLAYTEST bucket** — 29 files, 528,757 B (fix coordinator lanes A–F; manifest ==
   disk, includes the diag script). Bucket notes: `buckets/BUCKET_F_NOTES.md`,
   `buckets/BUCKET_PLAYTEST_NOTES.md`, `buckets/BUCKET_AUDIT_NOTES.md` (superseded).
8. **Bucket G** — 317 files, 8,113,926 B (docs + code + records; includes all 124
   root records, 14 of 15 d2-cas files, the 5 audit-all top-level records, the 3
   Tekken clip JSONs, and 13 legitimate updates to already-pushed paths). 8 conflict
   files were removed from G by the coordinator (they would have overwritten Bucket
   B's merge resolutions and the FIXES/PLAYTEST repo variants) — see INVENTORY.md §(b).
9. **Buckets H–Q** — 363 clip JSONs, 110,774,960 B (`assets/moves/2k26/clips-animit/`),
   10 pushes (H 14, I 16, J 14, K 14, L 14, M 13, N 245, O 16, P 13, Q 4), each
   ≤12 MiB. All new paths (0 of 363 already in the repo). 35 further clip JSONs
   (1.5–2.96 MB each) were not staged — they ride the follow-up buckets.
10. **Follow-up buckets** (after the above, in order): VPW2 retarget + adapter +
   23 proof clips (re-stage v3.2 over stale v3.1); Lane E 32 selective decodes +
   Lane H 19 already-done clips + fixes' bricks combined splice; 544 MB port-pack
   batch (VM runner fetches the tarball from TerraBox/TorBox); join table
   (5,988 rows, regenerated after each decode batch); the 35 oversize clip JSONs;
   the 149 NEEDS-PATH files once paths are supplied;
   `bannon-cas-sdb-eng.json` (8.5 MB, merge-runner or Release).
11. **`merge-424.yml` workflow file — LAST.** Its push fires the merge job on the
    self-hosted runner. Do NOT push it until: (a) runner `oracle-bannon`
    re-confirmed online/idle (browser: repo Settings → Actions → Runners);
    (b) `optimize_gltf` confirmed on PATH as the runner user — or the workflow
    check updated to the repo script `tools/assets/optimize_gltf.cjs`;
    (c) the audit splice step folded into the workflow (fix coordinator owns it).
    Pre-flight report: `work/preflight.md` (2 PASS, 1 FAIL-as-expected, 2 OWED).

## What is NOT pushed through the connector (binary / too big)
- The 544 MB port-pack batch, the 19 GB / 15,942-clip decoded corpus, the VPW2
  6,291-clip batch (v3.2 re-stage), the 2K23 pull (94 MB), branding PNGs (310 MB),
  voices audio (871 MB), story cutscene MP4s/stills, weapon/stage GLBs, ring GLBs,
  TNA/2K26 extracted data (24 GB extract batch, 13.6 GB TNA dir), mod archives
  (9.3 GB) — routes per dir in INVENTORY.md §(d): merge-runner workflow,
  browser upload (single files <25 MB), VM copy, or GitHub Release / LFS.
- NEVER land: the two rejected referee FIXED GLBs (shas `b8268065…`,
  `298b859c…`), any `.cak` file (20 on disk, 8 unique), the 2.24 GB JCW zip /
  2.15 GB JCW zip, the TNA PS2 ISO + RAR (7.3 GB, copyrighted game image),
  SDK checkouts (reference only), venv/pip junk, `__pycache__` / `*.pyc`,
  `.wu_*` fetch dumps, proof/show renders (evidence only).

## What belongs to another repo/chat (do NOT stage for Bannon)
- Cape Jones: `~/workspace/_cape-jones-parking-lot-2d/`, `_cape-jones-parking-lot-test/`,
  CN-Leaks/Gumball browser downloads (sess-1388857538), `push-everything-2026-11-23/cape-jones/`.
- Western Heart: `~/workspace/research/wh-*/`, `research/western-heart`, `research/wh`,
  `bannon-precracked-pull-in-show/tekken` render files that are WH-teardown derived
  (the Tekken/KoC2 Bannon brick itself is Bannon's — already pushed on
  `lane/tekken-koc2-2026-11-22`).

## Lane status at a glance
| Lane | Status | Handoff |
|---|---|---|
| Decrypt-everything coordinator | DONE 2026-11-23 11:00 EST | handoffs/decrypt-coordinator.md |
| Fix coordinator | Running (record updated 15:54 EST) | handoffs/fix-coordinator.md |
| Clips coordinator | DONE 2026-11-23 09:41 EST | handoffs/clips-coordinator.md |
| Audit lane | DONE 2026-11-23 09:39 EST | handoffs/audit-and-fixes-staging-lanes.md |
| Fixes staging lane | DONE 2026-11-23 09:07 EST | handoffs/audit-and-fixes-staging-lanes.md |
| Tripo inventory/labeling/measurement | DONE (measurements B/C owed) | handoffs/tripo-lanes.md |
| Referee from-files | DONE 2026-11-23 09:00 EST (sources not in hand) | handoffs/referee-from-files-lane.md |
| 2K23 pull | DONE 2026-11-23 08:47 EST | handoffs/2k23-pull-lane.md |
| Streaming | DONE | handoffs/streaming-lane.md |
| Hosting | DONE | handoffs/hosting-lane.md |
| Main-menu | DONE (+correction 08:20 EST) | handoffs/main-menu-lane.md |
| North Star | DONE 2026-11-23 08:21 EST (fold into direction addendum owed) | handoffs/north-star-lane.md |
| Story Mode | Ongoing (inventory done; renders in progress) | handoffs/story-mode-lane.md |
| Voices + sounds | DONE 2026-11-22 23:49 ET (17 gameplay lines to resume) | handoffs/voices-lane.md |
| Cross-game pull-in | DONE 2026-11-23 08:47 EST (zero pull-ins; 39 need new models) | handoffs/cross-game-pull-in-lane.md |
| Merge-prep / bucket lane | Staged through Q (771 files); workflow last | handoffs/merge-prep-bucket-lane.md |

## Open owner questions (do not nag, do not decide for him)
- GitHub billing/spending-limit vs moving the Integrity check to the self-hosted
  runner (asked 07:44 EST 2026-11-23).
- Oracle console check (tenancy/credit/VM shape — only he can answer).
- Cloudflare account sign-up (Pages + R2 + payment-method decision).
- 2K23 real menu/Showcase files need revisiting the Steam-install question.
- Aurora B1 extraction run: execution-risk hold (fresh plain-words go-ahead) +
  source conflict (Steam install vs community already-extracted CAKs).
- TNA 3 naming; count-out spec; roster era snapshot; Edwin Kennedy's show.

## Owner rules that apply to everything
- Everything merges cleanly into main. Always. Branch → PR → merge, never push to
  main, no force, add-only.
- Done means the owner can open the live game link and SEE it.
- 2K26 first, owner's mechanics on top. Never replace the base 2K26 animation
  with a stand-in.
- Nothing is "missing" until the already-done source hunt has run. Only an exact
  concrete blocker counts (exact file, location, unlock step). No vague labels.
- Free only. No paywalls, no buying, no game piracy.
- The rejected referee FIXED GLBs never land. `.cak` files and the JCW zip never commit.
