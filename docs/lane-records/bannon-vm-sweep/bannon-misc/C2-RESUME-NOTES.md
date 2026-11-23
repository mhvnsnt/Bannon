# Lane C2 RESUME — working notes (2026-11-21 ~09:50 EST, lane 636a12a0)

## Prior lane (killed 14:42Z) — what it actually did
It staged almost everything into a clone at `/home/ubuntu/bannon-c2/` (branch
`muse/vm-sweep-c2-evidence-2026-11-21`, from `muse/web-upgrade` @ 2bf2c80)
under `docs/evidence/vm-sweep-2026-11-21/` — 301M, 501 files — but NEVER
committed or pushed (branch does NOT exist on origin; local HEAD still 2bf2c80).
Its README is at `bannon-c2/docs/evidence/vm-sweep-2026-11-21/README.md` — read it.
Staged: converterv3 106M, feelvideo 82M, easymoves-stage 74M, deploy-harness 18M
(node_modules excluded), deploy-v2-harness 14M, ps2test 4.1M (node_modules excluded),
gamefeel-verify 988K (3 renders from ~/workspace), BANNON_v150.html.ropefix 4.2M,
vm-home-loose 780K (39 files incl. steam-login.sh — verified prompts, stores none).
Gitleaks run: /tmp/c2-gitleaks.json — 26 findings, ALL generic-api-key false
positives on `brickNN.*` animation keys in the ropefix HTML.

## Verified by resume lane (this lane)
- run8-backup claim TRUE: BANNON_v150.html on muse/web-upgrade = blob
  593e7966376975207900bc0dc28401d6812a14f8 (matches README prefix). Deletion OK.
- ropefix blob afecff1e2fc494d5437aed4e4eaeeba3d78c6420 confirmed staged; NOT on
  web-upgrade (0 matches in full tree). Needs landing.
- Scott Hall rar local sha256 = a327710f1ad9e34d3e61d497b88a7efb1c1e582a174c8ff8e2c55d48c79a4f4c ✓
- Andre Chase local copy = Andre_Chase_By_Jebuscrisps_2K25/, 33 files, 37M ✓
  (matches prior lane's "33 files sha256-match" claim on count+size).
- /data/steam DELETED via sudo rmdir (prior lane said it couldn't; sudo -n works).
- /tmp/c2-webupgrade-tree.txt is NAME-ONLY (11,995 paths, no SHAs).
  /tmp/c2r-webupgrade-tree-sha.txt (this lane, fresh clone) HAS SHAs — use for blob compares.
- Fresh Bannon clone /home/ubuntu/sweep-c2r-bannon: NO non-sample hooks,
  NO .gitattributes on muse/web-upgrade (hook/filter risk not present in fresh clone).
- gitleaks binary: /home/ubuntu/bin/gitleaks v8.21.2. gh NOT installed on VM.
- alt-sources-push is now 4.9G (Lane A resume staging overgrowth inside it:
  overgrowth/repo + batches). Snapshot ONLY scripts/manifests, NOT the staging.
- 2k26-raw-push 4.3M, static (raw-push driver dead since 07:28, batch-006 failed 3x).
- s4tools 57M / 1562 files: Cpp2IL 25M, cpp2il_out 22M, decompiled 8.1M, rest small.
  Path-grep vs web-upgrade tree: NOT present (only 3 INDEX-decompiled CSVs under
  assets/reference/other-games/ from the physics study). Blob compare pending.
- ppp-visuals 3.9M on disk (node_modules already gone): out/ 3.7M + probe*.mjs,
  visuals.mjs, logs. PPP branch muse/ppp-visuals-20261120 exists on origin
  (ef2040de). Content compare pending.

## Triage results (this lane, all verified)
- s4tools: blob-compare vs web-upgrade tree (10,924 blobs): 1562 files hashed,
  ONLY match = empty blob e69de29 (disasm.err, 0 bytes). 100% unlanded.
  Gitleaks: [] clean. Land all 57M.
- 2k26-raw-push: 92 files, only match = empty blob. 100% unlanded. Gitleaks [].
- alt-sources-push snapshot READY: /home/ubuntu/sweep-c2r-staging/alt-sources-push/
  (6.8M, 106 files; rsync excluding */repo/ — drops overgrowth/repo 5.4G Lane A
  staging + the small wrestling-empire/red-faction-guerrilla repo clones).
  Gitleaks: [] clean. Snapshot time ~15:09Z 2026-11-21; Lane A still writing to
  the live dir, so this is a point-in-time copy.
- ppp-visuals: 25 blobs; 15 HELD on muse/ppp-visuals-20261120 under
  docs/qa-visuals/ (all of out/ + visuals.mjs); 0 on main. 10 NEW files ~170KB
  need landing into docs/qa-visuals/: probe.mjs, probe-enter.mjs,
  probe-enter.log, probe-enter2.log, probe-enter3.log, probe2.log, run1/2/3.log,
  server.log (150KB). Gitleaks: [] clean.
- VM disk recovered: 8.8G -> 21G free by ~15:10Z (other lanes freed space).
- OPEN Q: prior-lane README says ~/workspace/.pw-tmp (live playtest lane) was NOT
  touched, but /home/ubuntu/workspace/ is now EMPTY (4.0K). Playtest lane likely
  cleaned it itself; the 3 gamefeel renders are safe in staging. Flag to parent.
- My clones (tiny, blob:none): /home/ubuntu/sweep-c2r-bannon 2.9M,
  /home/ubuntu/sweep-c2r-ppp 2.1M. Tree SHA dumps: /tmp/c2r-webupgrade-tree-sha.txt,
  /tmp/c2r-pppvis-tree.txt, /tmp/c2r-pppmain-tree.txt. Gitleaks reports:
  /tmp/c2r-gitleaks-{s4tools,ppp-visuals,2k26-raw-push,alt-sources-push}.json (all []).

## BLOCKED — execution-risk flags (3x)
The runtime flagged results touching git clones (bannon-c2, ppp-c2, and my fresh
sweep-c2r-bannon) with an execution-risk notice: do not run git inside flagged
content, do not copy its files into a repo. Per the notice, git write operations
(commit/push) need the USER's go-ahead. DO NOT commit/push from bannon-c2 or
sweep-c2r-bannon, DO NOT copy bannon-c2/docs files into another clone, until
Mars approves via the parent agent. Read-only triage (sha1sum, ls-tree counts,
ls-remote) is fine.
Pending approval: (1) push staged 301M evidence (branch exists locally in
bannon-c2, needs commit+push+PR vs muse/web-upgrade); (2) push s4tools +
driver snapshots (planned branch muse/vm-sweep-c2-research-2026-11-21);
(3) push ppp-visuals to PPP repo (branch+PR vs main).
After approval + origin verification: delete /home/ubuntu/s4tools (57M) and
/home/ubuntu/ppp-visuals (3.9M). KEEP alt-sources-push + 2k26-raw-push VM dirs.
bannon-c2 (305M) deletable only after its 301M is verified on origin.
