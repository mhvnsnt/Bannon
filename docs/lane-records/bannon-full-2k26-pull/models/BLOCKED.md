# Lane (b) MODELS — live blockers (2026-11-22 ~10:35 EST)

## BLOCKER 1 — 894 Tier 4 stock wrestler .mcds unreachable (HONEST, do not work around)
- All stock wrestler .mcds (894) live in Tier 4 CAKs bf51/52/56/57/60/61/80/90/100.
- bf51 is GENUINELY CORRUPT in the FitGirl repack as authored (fg-01.bin md5
  matches fitgirl-bins.md5 exactly — SETTLED, do not re-verify). bf52/60/61/80
  sit downstream of bf51 in the same solid block — unreachable via "x".
- bf56/57/90 (fg-02) test CLEAN but need a ~2h all-3-in-one "x" (31 GB out,
  needs ~33G free) — post-expansion.
- bf100 (22.26 GB) extraction aborted on disk 2026-11-21; re-queued post-expansion.
- UNBLOCKS: the DODI 2K26 v1.06 download (10–13 peers, staged paused) for
  bf51/52/60/61/80; the +200GB Oracle expansion for bf56/57/90/100 extracts.
- The DODI download is queued behind the expansion; the expansion is BLOCKED on
  the Oracle account sign-in (main chat owns it). UPDATE 2026-11-22 ~07:04:
  the LOCK LIFTED on its own (~1.5h, temporary — no password reset needed);
  saved login accepted, but the MFA push STILL doesn't land. Retry running
  ~07:18 with Mars watching to approve the push, else he types the 6-digit
  code himself in the browser. Expansion + DODI still pending as of ~07:20.
- NEW UNBLOCK PATH (coordinator steer 2026-11-22 ~10:32 EST): the arcade side
  is hunting PRE-EXTRACTED 2K26 content (GitHub repos + releases first,
  modding communities, archive.org, file hosts) mapped against the blocked
  Tier 4 CAKs. Lane (b) is the RECEIVER: when the coordinator forwards
  finds, pull them in FIRST (decrypted-first rule) and convert + wire them
  — pre-extracted stock .mcds unblock Tier 4 without the expansion/DODI.
  Lane (b) does NOT duplicate the hunt (arcade side owns finding).
  HARDY NOTE (lane (i)): Matt + Jeff Hardy have NO charId in v1.06 at all
  (Ringside Pass Season 4 DLC, post-v1.06) — any Hardy find comes from
  post-v1.06 sources; treat as a bonus, not an expected Tier 4 recovery.
  HUNT DONE 2026-11-22 ~11:40 (~/workspace/2k26-preextracted-hunt/REPORT.md):
  NO bulk pre-extracted Tier 4 dump exists anywhere public; none of the 14
  priority stock charIds has a pre-extracted file. WINS: ~78 extracted 2K26
  .mcds located (7 in hand, 2 converted: Eddie SS2005, Goldust);
  archive.org holds 24 mod packs (~69 .mcds: ~20 stock base models + ~45
  era/alt attires) — ~25 wrestlers' stock base models no longer need the
  unpack. NO FINDS FORWARDED TO LANE (b) YET as of ~11:45 EST — awaiting
  the coordinator's forward; do not pull unprompted.
- GATED charIds: every stock wrestler NOT in the bf01/bf03 set — i.e. all of
  the 936-charId stock audit (PR #234) except the 10 wrestlers + officials in
  hand. Includes all four Foley personas (144/245/246/247), Angle 105,
  Austin 101, RVD 116, both Elias brothers, Abyss 1347, New Jack 1349,
  Great Khali 419, Great Muta 1117, Boogeyman 970, Lita 124 (per the
  fitgirl-unpack PROGRESS.md stock-audit note).

## BLOCKER 2 — unarc slot held by lane (d) audio (RESOLVED ~11:30 UTC 2026-11-22)
- VM tmux audio-fg03 finished; slot free. Texture pulls ran 11:34–12:07 UTC:
  bf01 1314/1314 verified, bf03 346/346 verified (phase-6 count "failure" was
  14 pre-existing .dds + 45 pre-existing .jmtl from other lanes' pulls, 0
  missing from my selection). Both CAKs deleted; VM disk 24G free. All 1,660
  texture files downloaded locally (models/tex/, 1.2G, sizes verified vs
  catalogs, 0 bad).

## NOT blockers
- bf01 .tex extraction: bf01.cak is STAGED on the VM — no unarc needed,
  only the CAK reader. Can start any time.
- Wiring the 47: GLBs already in repo; pure JSON/HTML splice work.
- Local disk: workspace 149G logical as of ~10:35 EST (past the old ~143G
  EDQUOT point, but writes still succeed — quota appears raised; df shows
  60G free physical). Staging must still be cleared after landing
  (tex 1.1G + repo-glb 203M + textured-glb 362M + renders).
- VM disk: 25G free as of ~11:10 UTC (was 5.6G) — bf03 re-extract fits.

## LANE (b)4 STATUS (2026-11-22 ~15:35 EST, 2a99aef9)
- PR #366 MERGED 18:01:19Z (1c111083) — 80 textured GLBs in. DO NOT redo.
- NEW BATCH (19 models) converted + textured + gated 19/19 PASS (run 2,
  re-run after the Goldust swap — verify-gate-new-report.json).
- GOLDUST: wired GLB is the SHOW-ME lane's verified file
  (md5 d70377a1, 3,694,620 B) — the (b)2 conversion (md5 218c48b0) differs
  in node rest rotations (J_Hips differs by ~180 deg about a different
  axis) + float-level vertex diffs; b2's file backed up at
  compare/goldust_prex_b2.glb. Show-me GLB measures 1.965m / 175 joints
  (same as b2's) and passed gate run 2.
- 18-vs-19 RECONCILED: 18 NEW characters (14 refs + Goldust, Garcia,
  Eddie, HBK) + Kelly Kelly's 2k26_stock as ring2 on the EXISTING
  KELLY_KELLY entry (JOEMASHUPS mod stays default, 336,932 vs 73,139 tris).
- BIND renders: 25/25 done (14 refs front + 5 prex front+3/4 + Kelly mod
  comparison), eye-checked PASS. STALE-INDEX check: PR #366 DID fix the
  cody/punk entries (live blobs match index bytes/md5 exactly) — no fix
  needed in this PR.
- FEMALE-REF LOOK (settled): the striped shirt + brown-checkered arms +
  one-striped-leg/one-tan-leg + grey chest patch is the SOURCE npc-atlas
  look, NOT a defect — the landed referee_f_10 (PR #366) renders
  IDENTICALLY (renders-new/referee_f_10__base_bind_front.png). The
  separate ref tops/bottoms/shoes attire meshes are a follow-up.
- RETARGET: conjugation retarget verified numerically 19/19 PASS (max
  0.040 deg / 0.0000 m, verify-retarget-batch.json) BEFORE posed renders.
  The old "male idle explodes female rigs" claim is DEAD — it was the
  mirror; the retargeted idle on referee_f_00 is a clean standing pose.
- POSED renders: 14/14 REFS DONE (renders-posed-b4.log) — all clean
  standing idle poses via the retarget (eye-checked f_00, f_50, f_2_40,
  f_90; f_90 wears the white-shirt npc variant). 5 PREX (10 renders:
  front+3/4 at 64 samples) RUNNING (renders-posed-b4b.log) after a
  runtime restart killed the first posed session (~21:1x UTC) just as
  the last ref finished — render_posed.py skips existing, so the
  relaunch continues cleanly. render_new.py's idle jobs were DIRECT-pose
  and are NEVER to run (render_new_bind.py is the bind-only variant).
- NODE-CHECK of out3 HTML running in background (nodecheck-out3.log).
- WIRING rebuilt on head3 be1fd178 (out3/): JSON 222->240, lib 473->492,
  defs 234->252, alts 67->68, index 57->71. Push kit ready:
  push-new-manifest.tsv (23 files, 71.3 MB) + push_new.py (base-SHA check
  + api_push.py + merge + verify + branch delete) + pr-new-body.md.
  DO NOT push until posed renders are done + eye-checked.
- PR #396 MERGED 2026-11-22T22:42:05Z (merge 9f27395b, commit 0105fd7e):
  19 GLBs + 4 wiring files (23 files, 19 added, 4 modified, 0 deleted).
  First push attempt aborted cleanly on the push-time base check (3 files
  moved) — wiring REBUILT on head4 2ce41ce0 (out4/): JSON 223->241, lib
  474->493, defs 234->252, alts 68->69. head4's model_sources.json ends
  with a trailing newline (Cody lane) — build_wiring2_b4b.py preserves
  it; pure-append verified (only KELLY_KELLY changed among the first
  223). Node check 576/576 PASS on out4 (per-block, parallel; the
  concatenated-check FAIL was a false failure — top-level await in a
  <script type="module"> block, pre-existing in head3+head4). All 23
  blobs verified on origin after merge; branch deleted. pr-new.json.
- PACKS: pull running (pull_packs.py) — 22 remaining archive.org packs,
  JOEMASHUPS + era first. Disk b4b measurement 124.35 GiB (18.6 GiB
  headroom) permits it; fresh du (disk-check-b4c.txt) running for the
  Rey/Fiend re-check gate.
- DISK (b4 measurement, du --apparent-size, 19:31-19:47 UTC): workspace
  136,476,665 KB = 130.2 GiB logical -> ~12.8 GiB headroom vs the ~143
  GiB quota. Packs (~1.5 GB) PERMITTED once the batch PR lands — but
  RE-MEASURE right before downloading (many lanes writing concurrently).
- (b)4 was ALSO hit by a runtime restart (~20:0x UTC, mid-wiring-build):
  the bind renders survived (resumable script) and the wiring build was
  re-run cleanly. Checkpoint files are in the workdir.
- Repo-gate RGB-order bug (tools/mcd2glb/verify_gate.py): STILL OWED —
  (b)4 did not touch the repo gate. Lane (a) is complete; needs an owner.

## LANE (b)5 STATUS (2026-11-22 ~18:05 EST, fcf376e1)
- RESUME: (b)4's pull_packs.py was DEAD on arrival — a VM restart at
  23:02 UTC (systemd start) killed it mid-pack-[6] (Cody partial:
  49,442,816 / 69,831,205 B). packs-manifest.json checkpoint survived:
  pack04 Jericho OK, pack19 Liv Morgan OK (size+sha+integrity, but the
  RAR lister returned 0 entries — see below).
- RELAUNCHED 23:06 UTC (setsid+nohup, PID 4662, pull-packs.log):
  pull_packs.py skips manifest-OK packs + curl -C - resumes partials
  (verified by reading the script BEFORE relaunching). Pack06 Cody
  completed 23:06 (69,831,205 B exact, 49 entries, 2 .mcds,
  sha256 d44d887b…). Now on pack07 Taker. DO NOT relaunch while alive.
- CRASH 23:08 — `unrar` NOT INSTALLED post-restart (apt installs were
  wiped by the 23:02 VM restart; only `unzip` survives). Pack07 Taker
  completed OK first (72,851,182 B, 56 entries, 2 .mcds, sha256
  4fcd2244…). Pack15 Punk RAR downloaded FULLY (53,081,093 B = metadata
  size) then the script died in test_archive (FileNotFoundError:
  'unrar') — NOT checkpointed; relaunch skips its download (exact
  size) and re-verifies. 4/22 OK at the crash (04, 19, 06, 07).
- PATCHED pull_packs.py 23:1x (syntax-checked): RAR test/list now
  prefer `7z` (handles RAR4+RAR5; `7z l -slt` parses reliably — the
  old unrar parser returned 0 entries for pack19), unrar as fallback,
  missing-tool = per-pack FAIL record instead of a whole-run crash;
  main loop catches per-pack exceptions and continues; pack22 inner
  extract uses 7z x when unrar is absent. (Python already-loaded
  note: the patch only affects NEW launches.)
- APT LOCKED by the restart replay (PID 792's os-intent replay,
  installing packages) — `apt-get install p7zip-full unrar` blocked
  at 23:09. RELAUNCHED the pull anyway 23:1x: ZIP packs proceed, RAR
  packs fail-soft (INTEGRITY-FAIL, retried on next launch) until 7z
  lands; shutil.which is checked per-pack at runtime, so a mid-run
  install fixes later RAR packs. INSTALL 7z+unrar the moment the
  lock frees, then relaunch once more to sweep any RAR fails.
- PULL PASS 1 DONE ~23:4x: 11/22 OK (10 ZIPs + pack19). 10 RARs
  INTEGRITY-FAIL (no RAR tool — all fully downloaded, exact sizes).
  Pack22 DOWNLOAD-FAILED: 404 — the real filename has TWO spaces:
  `Grix - All In '18  (+More).rar` (221,852,490 B per metadata API;
  inner RAR single-spaced, 221,850,693 B + All_IN_18.json). FIXED in
  pull_packs.py 23:5x. Retry loop installer (/tmp/apt-install-b5b.sh,
  60 attempts) running: attempt 1 RC=100 (lock timeout), attempt 2
  started 23:47. RELAUNCH pull_packs.py once 7z exists — it skips the
  11 OK packs, re-verifies the 10 RARs from disk (no re-download),
  and downloads pack22 with the fixed name.
- TOOLING SAGA (00:0x): apt NEVER freed up (attempts 1–2 RC=100 on
  the frontend lock; attempt 3 killed with my own pkill self-match
  — the pkill pattern matched my own shell, AGENTS.md trap; the
  retry loop is DEAD, do not restart it). 7-zip.org tarballs 404
  (22.01 + 24.09). GOT 7z 16.02 from the Ubuntu .deb via dpkg-deb -x
  (no lock needed): binary + 7z.so + 7zCon.sfx + 7za copied to
  /usr/local/bin + wrapper script (p7zip 16.02 loads 7z.so from
  argv[0]'s dir — a bare PATH `7z` looks in ./ and fails; the
  wrapper execs /usr/local/bin/7z.real). Source copy persists at
  ~/workspace/bin/p7zip/deb-root/. 7z LISTS RAR5 fine (Liv: 87
  entries + 129_Attire/baseModel .mcds, matches hunt) BUT `7z t`
  FAILS RAR5 with "Unsupported Method" — tool limitation, NOT file
  corruption. REAL unrar 7.00 turned up installed (os-intent replay
  restored it from (b)4's intent): `unrar t` on the Liv RAR = All OK.
  pull_packs.py + list_rar_postpass.py now test RARs with unrar
  FIRST, list with 7z -slt (archive-header block skipped so counts
  match the hunt). PASS 2 RELAUNCHED 00:1x (setsid+nohup): re-verifies
  the 10 RARs from disk + downloads pack22 (fixed name).
- PACKS: 22/22 OK (pass 2 done ~00:39 UTC). RAR entry counts in the
  manifest are +1 vs the hunt (the header-block skip compared
  basename only; 7z is passed the absolute path — fixed in both
  scripts AFTER pass 2 launched, so the running pass still has +1;
  the post-pass re-lists all RARs and corrects it). .mcd counts are
  exact (header block is never a .mcd).
- PACK22 FINDING: the inner RAR holds ONE file, grix_ring_of_honor.cak
  (227,671,157 B uncompressed) — NO .mcds. Pack22 contributes NO
  character models; it's a .cak for the arena/unpack lanes, not the
  landing lane. (Manifest inner_entries=2 is the +1 header artifact;
  real count is 1 — correct it with the post-pass.)
- POST-PASS RUNNING (list_rar_postpass.py, postpass-b5.log): re-verifies
  all 22 (size+sha256+integrity) + re-lists all RARs. Post-packs du
  also running (disk-check-b5b.txt) for the Rey/Fiend gate.
- POST-PASS DONE ~01:0x UTC: VERIFIED 22/22 (size+sha256+integrity
  all True; RAR re-lists now match the hunt exactly — 23: 240,
  24: 291, 19: 87). Record: packs/packs-verified.json. Pack22
  inner_entries corrected 2→1 (single file grix_ring_of_honor.cak).
  TOTALS: 26 stock base .mcds + 39 attire .mcds, 2,097,561,502 B
  (~2.0 GB — the hunt's "~1.5 GB" was a rough estimate).
- HANDOFFS WRITTEN (build_pack_handoffs.py): handoffs/landing/
  packNN-*.md ×22 (one per pack, stock bases → LANDING lane queue
  BEHIND its 45+27) + handoffs/era/ERA-ATTIRES-HANDOFF.md (all 39
  attire .mcds; the 8 named priority groups flagged) +
  handoffs/README.md index. Pack24 is era-only (no base); pack22
  has no .mcds (the .cak → coordinator/arena-unpack lanes).
- DISK POST-PACKS (disk-check-b5b.txt, 00:41–00:54 UTC): 130G
  logical → ~13 GiB headroom. Rey+Fiend gate PASSES (need ≥5 GiB).
  REY+FIEND DOWNLOADING (launched ~01:0x, /tmp/rey-fiend-b5.log):
  Rey `rey99 ported to 2k25.rar` 79,822,172 B + Fiend `The Fiend
  2K26 Port.rar` 333,169,532 B (exact sizes from Drive HEAD) →
  staged in 2k26-preextracted-hunt/downloads/modding/ alongside the
  other backports. VERIFY (size + unrar t + .mcd list) when they
  land; do NOT report as downloaded until verified.
- VM RESTART #2 at 01:03 UTC (systemd start; uptime 9 min at 01:12)
  wiped /usr/local/bin (7z) + apt-installed unrar AGAIN. Recovered
  from persisted copies: 7z re-copied from
  ~/workspace/bin/p7zip/deb-root/ (+wrapper); unrar 7.23 from
  RARLab rarlinux-x64-723.tar.gz (rarlab.com/rar/rarlinux-x64-723.tar.gz;
  extract with tar --no-same-owner — plain tar fails on chown).
  Persisted copies: ~/workspace/bin/p7zip/ + ~/workspace/bin/unrar/
  (rarlinux.tar.gz + rar/). The Ubuntu pool unrar .deb 404'd at the
  7.0.7-1build1 filename — use RARLab, not the pool.
- REY + FIEND VERIFIED (01:1x–01:2x UTC): both exact size vs Drive
  HEAD + sha256 recorded + `unrar t` All OK. Rey: 76 entries,
  reyfa.mcd + baseModel.mcd + full textures — READY TO CONVERT.
  Fiend: 10 entries, 6× EPK8 `.pac` files (2020 ×2, Burnt, WM37,
  Final ×2) + 3 previews, NO raw .mcds — needs an EPK8-capable
  .pac extractor BEFORE conversion (not in the in-hand tool set;
  flagged in the handoff). Handoff:
  handoffs/landing/BACKPORTS-REY-FIEND.md.
- (b)5 DONE ~01:25 UTC: 22/22 packs verified + 22 landing handoffs
  + era handoff + Rey/Fiend verified. Nothing left held. Repo-gate
  RGB-order bug STILL OWED (separate owner; not this lane).
- NEXT: post-pass → fix pack22 inner_entries 2→1 → build handoffs
  (build_pack_handoffs.py: per-pack landing handoffs + era handoff)
  → Rey/Fiend decision from disk-check-b5b.txt (need ≥5 GiB free
  logical AFTER packs; pre-packs reading was 127G → ~16 GiB
  headroom, packs add ~1.5 GB).
- DISK (b5, du --apparent-size, 23:06–23:11 UTC): workspace 127G
  logical → ~16 GiB headroom BEFORE most packs landed (copied to
  models/disk-check-b5.txt). Packs add ~1.5 GB → ~14.5 GiB after.
  Rey (76 MB) + Fiend (318 MB) = ~394 MB — FITS on this number, but
  the task requires a FRESH du AFTER the packs land before
  downloading them; re-measure then.
- RAR-LISTER GAP: pull_packs.py's unrar parser returns 0 entries for
  RAR packs (pack19: hunt listed 87 entries / 2 .mcds, archive lists 0
  — the file itself is verified OK by size+sha+unrar t). Post-pass
  needed: list RAR packs with the hunt's rarwalk.py (or 7z l) and
  fill in real .mcd inventories before writing handoffs.
- DISK: disk-check-b4c.txt NEVER landed (timestamp only — killed by
  the 23:02 restart). Fresh backgrounded du launched 23:06 (PID 4664)
  — NOTE it wrote to ~/disk-check-b5.txt (cwd /home/hatch), NOT the
  workdir; copy it into models/ when it completes. Rey/Fiend gate
  (≥5 GiB free logical AFTER packs) still pending on this number.
- NEXT: monitor pull to 22/22 → verify every pack (size+sha vs
  manifest) → RAR post-pass → per-pack landing-lane handoffs +
  era-program handoff → Rey/Fiend decision from the du number.
