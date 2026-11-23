# ALL CLIPS FROM ALL WWE 2K26 GAME FILES/CODE + ALL MOVES FROM ALL GAMES — consolidated record

Owner order 2026-11-22, repeated, frustrated — do it 100%.
Coordinator: ea6b4a62-ec4b-41c8-87f2-a2c073016941
Date: 2026-11-23 (lanes completed 03:14–04:53 UTC)

## Headline — honest, in plain words

- Decoded a LOT. Playing in a real match: still almost only the chop.
- Only live in a real match in the deployed game before this task: the 2K26 chop, clip 4662, PR #353.
- New proof in a real rendered match scene (proof renderer, NOT the deployed game): 2K26 in-game motion 40001 partial proof (30/31 frames), Def Jam/WE retargets 8/8 moves, VPW2/2K19 21/21 moves.
- Tekken: 0 moves play. KoC2: 0 moves play, 0 decoded.
- Nothing in this task was appended to the live engine or redeployed. Nothing is live in the playable build beyond the chop.

## Lane 1/4 — WWE 2K26 in-game clips

Record: ~/workspace/bannon-all-2k26-in-game-moves.md
Proof: ~/workspace/bannon-all-moves-all-games-show/2k26/

Counts decoded per bank:
- Shared MotionArea mega decode (sibling K26Decode, still running): 49 of 78 banks, 3,360 new clips landed, 896 dups, 49 failed — all 49 failures are the per-bank manifest.json pseudo-file failing the clip check; zero real clip failures, worst |q|−1 3.33e-16. Biggest banks remain (50375_50990 with 2,214 entries, 15037_15340, 50000_50369, 63101_64199, 62300_63101, 51000_51300).
- Final workspace union scan, ~03:40 UTC (still growing): 4,281 clip hashes / 1,103 distinct motions — mega 2,979, raw-26000 755, raw-40900 205, rounded 959, mod 135, indiv2 362, ma-landed 76, indiv 15.
- Sibling named-move batch (GOO'S + PORTS packs): 59 named moves, 360 clips passed / 0 failed, 342 landed hashes / 57 motions. One move incomplete: Dirty Deeds 1 (motion 64131), started, 0 passed.
- Selection bank (owner scope): 932 verified moves, 774 named, 4,829 clip records in 26 banks, 4,779 not yet landed. Only 2 of the 26 banks exist in the sandbox as .clips files (MotionArea_42550_42850 and MotionArea_50375_50990). Only 2 decoded motions sit inside the selection ranges (50478, 50983).
- Repo live: manifest 234 rows / 232 files / 217,554,436 B — 97 stock (PR #231) + 137 mod rows (PR #409, merged 2026-11-23 01:20 UTC). Zero of the 97 stock hashes are in the workspace; they live only in the repo. 150 baked clips (PR #352) merged. PR #130 (move-execution seam) still open, base muse/w5-northstars-wiring, not web-upgrade.
- Nonmove/locomotion index: 292 motions / 1,748 clip hashes, no names; 0 decoded in the workspace.

What wired:
- toBannonClip retarget patch written and ready to land as text (branch muse/2k26-ingame-retarget → muse/web-upgrade): verified retarget math (0.000 m vs independent Python FK), rotation (q.x, −q.y, −q.z, q.w), translation rest + (t.x, −t.y, −t.z)/100 m, null translations forward-filled, marker/camera/IK joints skipped, root re-basing flagged as teleports not smoothed. PR pack complete: patch, PR body, deploy notes, library-index generator (build-library-index.py), CHECKPOINT.md entry. No branch or PR opened from this sandbox — pack prepared, not landed. No clip JSONs in it.
- FK-verified 5 in-game clips (rigid bones 0.000 cm except animated J_Root→J_Hips): motion 50478 (306f, aerial tumble, teleports f28/f58), 50983 (365f, standing kick), 20000 (358f, big aerial), 40001 (183f, standing grapple/strike), 16700 (241f, down-state/lying clip — first "idle candidate" label was wrong, corrected).

What plays in a real match now:
- Still only the chop (motion 4662, PR #353) from before, plus NEW partial proof: in-game motion 40001 plays on Finn Bálor 2019 vs Big Cass in the real match scene — 30 of 31 frames captured, rebuilt as a 3.0 s MP4 at 10 fps plus 3 stills, with a partial bout record. Eye-checked: Finn closes from the ropes and ends chest-to-chest in a clinch with Cass at f0090 and f0174, matching the FK profile; ring, ropes, turnbuckles and both rigs textured, no grey geometry, no explosions. Page loads READY in 34–50 s with 72/72 named tracks covered on both rigs, 0 missing. Caveats: final frame f0180 missing, no contact-probe verdict asserted — run killed before bout closed. Receiver holds bind pose; single-figure proof by design, not a paired move.
- Other 3 proof moves (16700, 50478, 50983) NOT done. Full chain relaunched 03:49 UTC (Python PID 2850, ports 8913/8914, logs in proof dir under logs/, restart-safe), re-capturing move 1 fully then continuing — about 4 hours at ~85 s per frame. Keeps running after this lane ends.

Corrections:
- Pin + submission clips FOUND as pack moves, not stock bank clips. Deadeye 2 (pin), motion 65232, 12 clips; Bulldog Choke 1 (submission hold), motion 65214, 12 clips — both 2K26-format, verified, in indiv2 batch. Stock-bank pin/sub gap stands, but practical "find a pin clip + submission-hold clip" is answered by these two. Neither wired into a match yet. Batch also decoded named dives (Black Arrow 20 clips, Apron Diving Thrust Kick, Avalanche Tombstone, Avalanche Dragon Suplex 1/2, Avalanche Death Rider, Avalanche OWA/Croyt's Wrath) — pack moves, none wired yet.

Still blocked:
1. 24 of 26 selection banks: .clips files live inside .cak archives (bakedfile01/bakedfile03). Extracting a .cak needs Aurora on Windows with owner's WWE 2K26 install. Linux sandbox has neither.
2. Motion-to-name join: names live in move-clip-linkage.json (3.5 MB, repo main), too large for GitHub connector to inline and no local copy exists. Decoded motions stay labelled "motion <id>" until a lane pulls it and joins on motion_id.
3. J_Opponent pairing / adef slot transforms: a/b bracket letter lost when decode names files by content hash, in-game adefs never shipped with any in-hand source. Paired clips do not coincide in space (Finn ends 4.2 m away in −Z and 133 cm below mat in raw CDG2). Routes: bank-index adjacency or adef decoding; neither done.
4. toBannonClip: no technical blocker left — needs git-authed machine to open branch/PR and merge (text only).
5. Idle/walk/run loops: locomotion banks unextracted (blocker 1) and nonmove index has no names (blocker 2).
6. Append/redeploy/phone census: needs VM lane. Prepped in PR pack deploy notes. Not faked.

## Lane 2/4 — VPW2 + 2K19 + TNA

Record: ~/workspace/bannon-all-moves-vpw2-2k19-tna.md
Proof: ~/workspace/bannon-all-moves-all-games-show/vpw2-2k19-tna/

Counts:
- VPW2: 6,291 / 6,291 converted + verified under converter v3.2. 153,300 frames at 60 fps = 42.58 min, 109 MB, 0 failures (worst bone deviation 0.000156 m). Split: Batch 1 used = 1,101 clips (33,554 frames, 961 named); Batch 2 unused = 5,190 clips (119,746 frames). Files carry 18 joints, not 19. Lane RE-DECODED whole batch (v3.1 output proven wrong for flip moves — see below); v3.1 manifest kept as vpw2-manifest-v31.json.
- WWE 2K19: 973 pose clips in repo (prior count, not recounted — API caps at 1,000 entries); 279 YANM clips (prior count); 175-move study recounted: FULL 141 / PARTIAL 0 / GAP 34. Study README's "FULL 3 / PARTIAL 138 / GAP 34" is stale — GAP 34 is right, FULL/PARTIAL are wrong (mechanical recount via code search, arithmetic closes 141+0+34=175). Sampled live: ankle_lock, big_boot_toll, backslide_pin all FULL with positioning decoded via yanm_root.py v1.
- TNA iMPACT!: 0 decoded, 0 converted, 0 wired. In hand: 3.5 GB archive (SHA-verified), 5 ANIM WADs (12 MB), 160 decoded textures, 14 raw PHM binaries. No already-decoded TNA motion exists anywhere free (web + GitHub searched). Nothing faked.

v3.2 fix (lane's main finding):
- v3.1 frog-splash render was faithful to its clip JSON and wrong as a move: Finn rode an upright jump arc and landed standing on the victim. Clip data showed spine vector constant through all 15 frames — moonsault and shooting star likewise never rotated. Root cause: converter v1–v3.1 read only rotation channel 1 of AKI NPYs. Channel 2 (FORMAT.md's "pivot_z") carries whole-body pitch: flat (±6°) on ground moves, sweeping 99–326° on aerial moves — moonsault pelvis +214° / LowerAb +258° / UpperBody +296°, shooting star +235°/+286°/+326°, superplex +99°, springboard dropkick pelvis +183°. v3.2 reads ch2 (unwrap modulo 1024, despike, Z pitch hinge: pelvis absolute, spine relativized, branch fix for stance sitting at ±180° wrap boundary). Validated numerically (spine angle: moonsault +48° → −175° inverted → +130°; uppercut control unchanged) and visually. Re-batch: 6,291/6,291 pass. Caveat: moonsault and shooting star clips END mid-flip, inverted, ~1.6–1.8 m up — landing is not in the clip; game must transition to a landing pose.

What wired:
- wiring.js: landable brick, node --check clean, headless tests pass (21 proof moves, pair holds, relative-clip detection). Carries VPW2 registry, 2K19 study (recount 141/0/34, 3 sampled moves), TNA gap record, validate/sample/pair-sync functions.
- Proof renderer (vpw2-proof.html + resumable runner): direction-based position→rig retarget onto textured Finn/Cass/Elias/Enzo GLBs in textured ring; lazy rig loading (max 2 resident, fixed OOM); frame-synced pairs (shorter clip holds last frame); contact metric.
- Landing payload ready: README-landing.md (v3.2 + recount numbers current). Batch manifests for 1,101 / 5,190 split.

What plays in a real match now — all 21 proven, stills + MP4s, eye-checked:
Proof run finished 2026-11-23 04:40 UTC: 21 videos (960,867 B total), 61 stills, 1,535.9 s render. Every move eye-checked against source clip data (pelvis arc, spine angle, limbs, contact, floor, L/R) and probe-verified via page's debugRigs (attacker plays clip, receiver in bind pose — a T-pose, which reads as "reaching" from camera — or its paired clip; travel lands at centre).
- Frog Splash (Finn vs Cass, 15f): v3.2 arch, +68° peak; f0 on turnbuckle, f8 diving head-first, f14 lands at centre upright, legs kicked up.
- Shooting Star Press (Finn vs Elias, 13f): backflip, horizontal at f8, ends inverted mid-flip.
- Moonsault (Enzo vs Cass, 14f): backflip, inverted at f8 and f13, feet 2.57 m at end.
- Superplex pair (Finn vs Cass, 45f, minContact 0.705 m): pair goes over together, both down on victim at f44.
- Springboard Dropkick (Cass vs Elias, 46f): inverted dropkick at f20 (video), down at f24, kip-up after. Missile Dropkick (Elias vs Enzo, 35f): feet-first in flight at f20. Kneel Kick (Enzo vs Finn, 36f): kneel in flight at f20. Shoulder Attack (Finn vs Cass, 22f): shoulder tackle in flight at f12. Sky High (Cass vs Enzo, 37f): missile dropkick off ropes at f20. Tope Atomico (Elias vs Finn, 24f): inverted flip dive at f12 (spine +136°, feet 2.90 m). Leg Drop (Enzo vs Elias, 37f): leg drop in flight at f12, landed at f20. Rope Rebound Moonsault (Finn vs Cass, 21f): inverted moonsault off rebound at f12. Note: for dropkick and leg drop, middle-frame "impact" still is post-impact; kick/drop visible in video.
- Uppercut (Cass vs Elias, 10f), Tsuppari (Elias vs Enzo, 12f), Left Elbow (Enzo vs Finn, 9f), Drop Toe Hold (Finn vs Cass, 11f): all proven, attacker plays clip, receiver in T-pose bind.
- Headlock (Cass vs Finn, 12f): proven — flip-over headlock takedown (attacker inverts, spine +144°, feet 1.83 m); "Headlock" name undersells it.
- Stepping taunt (Elias solo, 13f): proven.
- 2K19 Ankle Lock pair (Elias vs Enzo, 27f, minContact 0.706 m): proven — attacker seated leaning back, receiver flat on mat (pelvis 0.19 m), hands at ankle.
- 2K19 Diving Headbutt Gable (Finn vs Cass, 118f): proven with caveat — 2K19-bank format renders (sparse keys + staged pelvis arc); f60 still catches perch on turnbuckle, dive itself later in clip and visible in video.
- Cross-check No Mercy Frog Splash pair (Cass vs Finn, 15f, minContact 0.761 m): proven — same dive shape as VPW2 (pelvis arcs 0.97→2.64 m vs 0.97→2.62 m), different clip; attacker lands standing, receiver crouches (pelvis 0.41 m held).

Still blocked:
1. Branch/PR not created — needs user's approval re-presented. create_branch for muse/vpw2-2k19-tna-moves from muse/web-upgrade attempted 2026-11-23 and egress-approval card timed out after ~30 min (approval_expired, approval_id connector-attempt-ba467a340e9114172c2d6c303a2cbdcce9e6e9c107c8de81ad409b8b83bc3870). Action NOT performed. Per instruction did not retry. When approved: create branch → create/update assets/moves/vpw2-2k19-tna/wiring.js + README.md → open PR "VPW2 + 2K19 + TNA moves: wiring + proof (Lane 2/4)", base muse/web-upgrade → merge if clean, no force.
2. Binaries not in any repo. 6,291 VPW2 clip JSONs (109 MB, now v3.2) sit only in workspace bannon-vpw2-batch/clips/. Connector is text-only and gh unauthenticated in this VM. Needs git-authed machine; exact push prep in record §7b.
3. No in-engine wiring. Clips + brick + renderer exist; nothing wires them into Bannon engine, moveset creator, or Arcade. Downstream: PR #130 (move-execution seam) + PR #147 (viewer proof). Proof page is standalone three.js viewer, not engine. Nothing appended to live build or deployed — no live state claimed.
4. TNA decoder. No WAD/anim decoder exists; unblock = reverse-engineer ANIM WAD format from BASEANIM.WAD / TNAPOV.ELF and build WAD→Bannon-clip decoder.
5. Root travel. OM-x/z horizontal travel still dropped in converter (dive travel corner→centre is staging, labelled as such); full root-motion restore is converter v2 / seam work. J_Hips Part B decoded for sampled 2K19 moves only.
6. 2K19 arena textures (out of scope for moves, assessed only). 5 of 8 arena GLBs untextured anywhere; 3 have textured local copies but not in repo. Embed prep in record §7c.
7. PR #148 (2K19 root motion) status needs re-confirming — unlock it names already decoded in sampled files.
8. King .tkmvst (Tekken, out of scope, time-critical): still artifact-only, expires 2027-02-19; needs GitHub-auth download. Not touched here.

## Lane 3/4 — Tekken + KoC2

Record: ~/workspace/bannon-all-moves-tekken-koc2.md
Proof/show: ~/workspace/bannon-all-moves-all-games-show/tekken-koc2/

Headline: 0 Tekken moves and 0 KoC2 moves play in a real match. 0 stills, 0 MP4s. Nothing faked: no stills or videos produced because no clip passes match seam gates, and rendering one would have been inventing a match.

Counts (re-verified live against Bannon main):
- Tekken 3: 230 clips, PARTIAL, 0 FULL, 0 wired, 0 playing.
- Tekken 7: 96 clips, PARTIAL, 0 FULL, 0 wired, 0 playing.
- Tekken 5 Devil Within: 54 clips, PARTIAL, 0 FULL, 0 wired, 0 playing.
- Western Heart MADE: 3 adaptations (not decoded motion), 0 wired, 0 playing.
- Tekken total: 383 clips, PARTIAL, 0 FULL. Mapped named Bannon library moves: 0. Registry moves in scope 1,002 (916 with clip, 86 without: 82 Tekken 8 data-only, 4 Western Heart originals unauthored).
- KoC2: 0 decoded. 16,660 MVS files, 8,205 distinct contents, 271 moveset slots with no move table. 0 wired, 0 playing.

What wired:
- Refusal wiring brick, not playable wiring: tekken-wiring-brick.js in show directory, headless test 14/14 PASS, exit 0. lookupTekkenClip returns all 383 rows; isPlayableTekkenClip returns false for every clip with failing gates; lookupKoC2Motion returns MISSING for every id. DRAFT, not appended to engine.
- Per-clip pairing audit of all 383 (pairing-audit.json, built from repo manifest, nothing invented): 361 BLOCKED_NO_RECEIVER, 14 BLOCKED_TRUNCATED (end before first active frame, no contact keyframe; R127 and R148 also named throw clips), 5 NOT_A_MOVE (beam effects), 3 ADAPTATION (MADE).
- Sampled IK ground truth, one per bank, all same shape (receiver null, reaction null, root travel null, library move null, coverage partial): T3_KING_R127 (0.3167 s, 19 keys, 4 registry moves, damage 21, active frame 26 vs clip end 0.3 s — ends 0.133 s before hit lands; pelvis x/z exactly 0.0 throughout); T7_KING_mokg_tkr_DVD (0.9 s, 54 keys, 2 registry moves); T5DW_PANTERA_ikdv_36_nage_y (2.1167 s, 127 keys, 1 registry move).
- Headless seam-gate check (gate-check.json): 0/383 playable. Every clip fails G2 no receiver, G3 no root travel, G4 no library mapping, G6 renderer cannot play position-pose JSON. G5 contact keyframe known-fail 68 (14 truncated + 54 DW no-active-frames-by-design), 315 unassessed per clip.
- KoC2 Route A, new disassembly (ELF SLPM_656.02 sha re-verified, venv Capstone 5.0.7 working, precracked brick test re-run 10/10 PASS): 0x2894c0 chunk-name lookup (calls 0x30cf80 next), 0x28b178 chunk loader (calls 0x28a6e8 / 0x28b0a0 / 0x28b0b8 next), 0x28b108 range helper. New finding: allocator stamps nodes with KOC2 magic 0x4b4f4332. Logs and next-steps note in show directory prep folder.

What plays in a real match now:
- Nothing from Tekken or KoC2. 0 moves played, 0 stills, 0 MP4s. Stills and video folders hold NOT-PROOF-YET notes instead of files, on purpose.
- Why no browser bout was run: match-run.py needs Playwright/Chromium, which this subagent cannot operate, and every Tekken/KoC2 clip would be refused by gates before any frame renders. Finn / Big Cass / Elias / Enzo port zips are present in workspace but unopened here — they are 2K26 .clips banks, not Tekken/KoC2 clips. Only move live in a Bannon match today remains the 2K26 chop (clip 4662), not a Tekken or KoC2 move, and it was not re-proven in this lane.

Still blocked:
- Tekken pairing: every clip is solo-only attacker motion; no receiver exists in batch or registry. Needs AKI P1/P2 pairs, WMXIX clips once identified, or authored reactions. Only lead: King .tkmvst receiver move 554 for both King throws.
- Root travel: converter v1 drops root x/z. Restore from western-heart source pack root track (converter v2 job; exact source pack paths in lane record).
- King .tkmvst: only real T7 fighter extraction (2,787 moves, 4/10 throw clips PASS). Lives ONLY as GitHub Actions artifact 14688676730, 14,386,774 B, expires 2027-02-19, anonymous download re-tested 401. Needs GitHub-authed download before that date plus owner decision on durable home (new release vs alongside tekken7-gamefiles-v1). Then re-extract with --compression none (extracted file is LZ4 type 1, converter refuses it), then Bryan, Heihachi, Jin, Yoshimitsu. WH PR 1803 is MERGED (2026-11-22 16:58:20 UTC) — scramble report line saying open is stale.
- Renderer: match.html plays 2K26 quaternion clips only. Tekken clips are position-pose JSON; needs position-to-rig retarget build (same build VPW2 needs).
- KoC2: MVS bitstream uncracked — no motion can be read at all. Corrections: 0x1189B8 is a CODE address, not a data address (real MotionBase string at 0x3a8be0, init function 0x118970, evaluator 0x2fe7d0); byte 1 of an MVS file is probably NOT a frame count (four files share byte 1 = 218 at sizes 535–3,082 B). Next: disassemble 0x30cf80, 0x28a6e8, 0x28aea0, 0x28b0a0, 0x28b0b8; then file 01999. Fresh web searches found no already-decoded KoC2 motion anywhere free, confirming prior lane.
- T3 divmot decode is solved and DW keyframe curves are decoded (220 clips, 214 decoded, 6 missing) — verified, NOT re-decoded. DW still owes watched-render verification (152 pack moves verified false).
- WH PR 1814 (KoC2 raw files) still open/blocked, 103 commits; WH PR 1770 (KoC2 teardown) still open/blocked.

Landing:
- Branch lane/tekken-koc2-2026-11-22 created from main 158a088f; snapshot push succeeded, commit 91d84366, 14 text-only files under docs/lane-records/tekken-koc2-2026-11-22, sync record saved; Bannon PR 426 created and verified open with 1 commit, mergeable state unstable (checks pending, not a conflict).
- Follow-up push that writes PR number into landed record's landing section was NOT performed: its approval timed out. Branch copy of record still says see final report; workspace copy already has PR 426. That correction push still needs approval.
- Merge was NOT attempted after that timeout. PR 426 is open and unmerged. To finish: approve record-correction push, then approve merge. Do not retry either until user asks.

## Lane 4/4 — Def Jam + Wrestling Empire + other games

Record: ~/workspace/bannon-all-moves-defjam-we-other.md (24,656 B)
Proof/work: ~/workspace/bannon-all-moves-all-games-show/defjam-we-other/

Landing blocked on approval — read first:
- At ~03:05 UTC 2026-11-23 GitHub create_branch call for muse/defjam-we-retargets-2026-11-23 (from Bannon main head 158a088f, PR #413 merge, 2026-11-23 01:20 UTC) had its egress approval TIME OUT unanswered. Approval id: connector-attempt-7430a55b9ed64dfdc340bf857b162d62a044c66f49fcdd7049b6ec8958c1abb9. Action NOT performed — no branch exists, nothing pushed, no PR exists. Did NOT retry, per standing instruction not to retry an unapproved part unless user asks. Card may remain available for future work. Once user/parent approves: create branch from main head 158a088f (re-verify head has not moved — sibling lanes landing concurrently), push 4 staged text files (~72 KB, under 16 MiB snapshot limit), open PR, merge if clean/mergeable per owner landing call. No force-push, no direct push to main.

Per game — clip bank yes/no:
- Def Jam Vendetta — NO clip bank. Recomp v0.7.3 GPL-3.0 in hand (49 MB zip, 459 files, SHA-256 7bbf8ad2…); Face Club six-sided arena real geometry 7,719 tris, 85.0% textured (6,563/7,719, 32 PNGs); Shinobi 99 reskin done. Build needs owner's own SLUS-20639 disc.
- Def Jam: Fight for NY — NO clip bank. comoria08 recomp v1.2.0 MIT in hand (69 files, 8.4 MB, code only); HCTP mod recomp v0.3.7 GPL-3.0 (6.2 MB). Build needs owner's own USA disc (EU refused by installer) and SLUS-20787 for HCTP.
- Wrestling Empire / MDickie — NO clip bank. Engine logic decompiled C# in repo (92,013 lines in-ring engine, 2,240-line move database); WECCL free MIT BepInEx loader in hand (133 files, 3.7 MB). Unity Animator → Bannon clip pipeline does not exist. Game $19.99 Steam, NOT bought — owner purchase decision; did not buy it.
- WMXIX — motion exists in Western Heart only (1,905 YANM clips; 1,495 extracted files in WH PR #1817, open, instruction-gate blocked). No Bannon retarget build, nothing plays.
- Fire Pro — no save, no decomp, save-tool manual notes only (2,040 B). Game $29.99, not bought.
- TNA 360 recomp — code only (83 files), needs owner's 360 copy. TekkenDocs is frame data only, not clips. Urban Reign is named-moves index only, not clips; recomp needs owner's SLUS-21209 disc.
- CPW / Neckbreaker / Ultra Violence / UPW / The Wrestling Code — design-only. CPW $14.99 not bought; Neckbreaker/UV/UPW unreleased; UPW animations off-limits on provenance.
- VPW2 / Tekken / KoC2 / 2K19 / 2K26 are other coordinator lanes — not re-done here.
- No Def Jam, WE, WMXIX, or Fire Pro clip was invented anywhere in this lane. Every invented-clip id is refused by brick's guards.

What wired:
- Retarget brick BANNON_DEFJAM_WE_RETARGETS.js (23,389 B) + moveset library defjam-we-moveset-library.json (13,123 B), generated from brick so tables identical. 4 fighters, 8 retargets, all real 2K26 clips (135-clip base, 27 moves decoded; 8 defs-only moves have no clips and are refused, not played). Refuse guards: defJamClip → MISSING, wrestlingEmpireClip → BLOCKED, otherGameClip returns each game's own status; environment/crowd as weapons is TEMPLATE_ONLY. newMatchState for two alternative resolver overlays.
- FFNY 5-style system as rules on 2K26 clip base: each fighter picks 1–3 of 5 styles (validated) — Finn Martial Arts/Submissions/Wrestling, Blazin' fill 1.0; Big Cass Wrestling/Streetfighting, 0.9; Elias Streetfighting/Kickboxing/Wrestling, 1.0; Enzo Wrestling/Streetfighting, 1.25 (highest Charisma, BANNON_TUNING). Two-layer health (wellness/consciousness 100/100 baseline, BANNON_TUNING — FFNY gives no numbers). Momentum/Charisma/Blazin' meter per brick. Per-move damage null for all 8 — tuning owed, never invented. Finn's Submissions style has NO retargeted clip (no submission clip among 135) — rules-only, recorded, not faked.
- WE resolver rules as toggles: 10,000 HP, pain 0–10, limb damage, adrenaline (full = +10% stronger + finisher available, cannot be countered), DQ only if ref sees it, referee bias, pin/count ticks, 12-move grapple grammar (G + A/G/P × 4 directions). WE grapple slots on retargets are BANNON-ASSIGNED (grammar says 12 moves exist; which 2K26 clip fills which slot is Bannon's assignment, not WE-decoded fact). Dives and corner moves have null WE slots by definition.
- Existing bricks read, not modified: BANNON_DEFJAM_BRAWL.js, BANNON_WRESTLING_EMPIRE_RESOLVER.js, BANNON_DEFJAM_FACECLUB.js, BANNON_INDIE_DEATHMATCH.js (prior test run 55 passed, 0 failed).
- Tests test_retargets.cjs: 53 passed, 0 failed (2026-11-23). Two bugs found and fixed: exact-frame pair count is 7 (not 6), and otherGameClip must return game's own status instead of blanket BLOCKED.
- Known discrepancy in source data: MOVESET_CREATOR_MOVES.json primary_clip for powerbomb-h-bomb-1 is 1145318C3C435AC2, which is H-Bomb 2's attacker clip in clips.json (motion 55252, 407f). Brick uses correct clips.json H-Bomb 1 attacker 86AD64B016B7A4BB (motion 55251, 464f). Tests assert both halves.
- Owner decisions applied from MEMORY.md (2026-11-22, not re-decided): class system is MIX of all systems on top of 2K26 way, no hard style lock (SvR 8 + Def Jam 5 pick 1–3 + TNA 3 as labels; any wrestler can learn any move; class is label, not lock); attributes must NOT gate any specific move (low speed = slower, low aerial = shorter range / not jump far); cap raised 100 → 150, nobody put to 150 now, roster stays at/below 100; combo system is 2K26 strings (1–2–3–4–5 hits) breaking 2K26 limits with 2K25/2K24 code (Giants/Powerhouses CAN do combos, up to 5 hits or old-game top limit, whichever highest, mix-and-match strikes freely); escape system however 2K26 does it; ragdoll is mix of Ultraviolence + Neckbreaker Visceral + Euphoria + Endorphin + 2K26 ragdoll. Consequence flagged, not silently changed: Indie Deathmatch brick's escape gate (UNSET) and ragdoll dial (A) predate these calls and need follow-up update as separate small PR.

What plays in a real match now — proven each:
All 8 retargets played in real rendered match (Playwright + swiftshader, match.html + __match driver, textured rigs in bannon_ring.glb, 0 page errors in all 4 bouts, joint coverage 72/72 on Finn/Cass, 63/63 on Elias/Enzo). Proof: 8 per-move MP4s + 4 full-bout MP4s (all ffprobe-verified, 640×360, 4 fps true-speed — each frame a real rendered frame shown for its real duration; 4 fps is VM capture artefact, not move's quality) and 24 stills (f0 / impact / last per move), all eye-checked by hand against 2K26 clip itself (there is no Def Jam/WE source clip to check against). Foot→torso contact probe under-measures holds/lifts/body presses, so 4 moves read NEAR while stills plainly show contact — eye-check, not probe, is verdict on those. 7 of 8 pairs are exact-frame matches; only Coup de Grace 2 is FK-evidenced, other 7 pairs are longest-attacker/longest-receiver heuristic (provisional, NOT FK-verified).
1. Coup De Grace 2 — Finn vs Cass — 346f/268f, top_rope/grounded_down, Martial Arts SIGNATURE_FINISHER (Finn Blazin grab). MP4 24f, 6.0 s. PASS: f0 Finn perched on top turnbuckle, Cass down centre; f225 Finn mid-air feet-first onto Cass's chest (visual contact); f345 Finn standing beside Cass, Cass still down. Measured contact number lost to VM reboot mid-run (reconstructed result JSON says so); minor f0 receiver-legs folded quirk (clip pose, not a tear).
2. Standing Shooting Star Press Kamigoye — Finn vs Cass — 418f/418f, top_rope/grounded_down, Martial Arts AERIAL. MP4 29f, 7.25 s. PASS with caveats: f0 Finn inverted on top rope, Cass down (correct SSP setup); f90 landing tangle at corner; f105 follow-up flip/knee (Kamigoye part); f135+ recovery; f417 both standing at corner (clip's own recovery). Dive bracketed by f0/f90 at 4 fps, not caught mid-air. Foot-probe f90 min 0.608 m NEAR (body press, not feet).
3. Powerbomb H-Bomb 1 — Cass vs Finn — 464f/464f, standing/grappled, Wrestling SIGNATURE_FINISHER (Cass Blazin grab), WE slot down-P. MP4 32f, 8.0 s. PASS with caveats: f45 Cass holding Finn up in lift (contact via hands/shoulders, foot-probe cannot see); f225 Finn flat on back post-slam; f300 Finn getting up; f463 both standing (clip's own recovery). Foot-probe f45 min 0.656 m NEAR.
4. Total Karnage — Cass vs Finn — 516f/516f, standing/grappled, Wrestling+Streetfighting POWER, WE slot up-G. MP4 36f, 9.0 s. PASS: f0 clinch/lockup centre-ring; f240 Finn draped across Cass in body hold; f515 Finn down, Cass standing. Foot-probe f240 min 0.442 m NEAR (body hold).
5. Helluva Kick/Blue Thunder Bomb Combo — Elias vs Enzo — 231f/231f, corner/corner, Kickboxing+Wrestling COMBO, WE corner move. MP4 17f, 4.25 s. PASS: clip starts mid-grapple on mat (f0/f15 both already engaged, Elias on top of Enzo); f230 Elias standing over Enzo down. Staged centre-ring, not corner visual — clip's own staging. Foot-probe f15 min 0.521 m NEAR.
6. Gourdbuster + Knee Strike 2 — Elias vs Enzo — 391f/391f, standing/grappled, Streetfighting STRIKE, WE slot right-A. MP4 27f, 6.75 s. PASS, clean: f0 shows only receiver (attacker out of frame at clip start); f330 Elias standing over Enzo flat on back; f390 same, Enzo still down. Foot-probe f330 min 0.151 m CONTACT.
7. Kyle Fletcher Scoop Slam — Enzo vs Elias — 311f/311f, standing/grappled, Wrestling POWER, WE slot left-G. MP4 22f, 5.5 s. PASS, clean: f0 shows only receiver (attacker out of frame at clip start); f90 Enzo standing over Elias down (slam landed, Enzo celebrating); f310 Enzo standing, Elias still down. Foot-probe f90 min 0.197 m CONTACT.
8. Stinger Splash + Butterfly Suplex — Enzo vs Elias — 410f/410f, corner/corner, Streetfighting+Wrestling COMBO, WE corner move. MP4 29f, 7.25 s. PASS, clean: f0 clinch centre-ring; f300 Enzo holding Elias in butterfly hold; f409 Enzo standing, Elias down at feet. Foot-probe f300 min 0.135 m CONTACT.
Refusal probes: 6 per bout × 4 bouts = 24 refusals, all in bout logs, 0 played — Military Press GTS (defs-only, no clips), Raintrigger from top rope (wrong-spot gate), invented Def Jam clip id, invented WE clip id, invented WMXIX clip id, invented Fire Pro clip id. Every one refused with right reason.
Capture history: first attempt captured 12 frames of CDG2 in ~11 min then killed (screenshot readback 23–42 s per shot under VM load ~30 from sibling lanes; renderFrame itself 0.1–1.1 s — cost is CDP readback, not pixels; 320×180 costs same as 640×360, JPEG same as PNG). Rerun SIGTERM'd by full VM reboot ~03:47 UTC 2026-11-23 mid–Shooting Star Press; lean rerun (every 15th frame, one browser session, resume + per-move result JSONs written immediately) finished in ~20 min capture after reboot. CDG2 survived reboot complete and was skipped on resume.

Still blocked:
1. Repo landing — blocked on timed-out approval above (no branch, no PR). Needs user/parent to approve retry. Do not retry without that approval.
2. Live-match playability (append + redeploy) — needs VM / git-auth machine. Landing brick in repo is NOT wiring into playable engine. Exact prep in record §8 (apply APPEND_FIX.patch first in real checkout, run three append scripts, update BOTH deploy lists — tools/hosting/build_deploy_tree.py WHOLE_DIRS and scripts/bundle_apk_assets.cjs — redeploy, fresh phone census). Not faked live. Until then retargets play in proof renderer only, not deployed game.
3. Binaries — need git-auth machine / VM push. Proof stills + MP4s + frame sequences, Face Club / Shinobi GLBs, 16 clip JSONs are workspace-only. GitHub connector carries UTF-8 text only; prior lane's 8.9 MB push attempt failed HTTP 413, working limit ~2 MB per call.
4. Def Jam recomp builds — need owner's own discs (Vendetta SLUS-20639, FFNY USA disc, HCTP SLUS-20787) + build machine. Code only in hand.
5. Face Club in playable build — GLBs sit in workspace only; needs VM push, then creator/collision/camera wiring + deploy-tree registration. Ring PRs #391 (fresher) vs #389 (duplicate, stale base) — one must close.
6. Wrestling Empire purchase — $19.99 Steam, not bought; owner decision. WECCL needs BepInEx 5.4.21 + owner's WE copy; breaks per game update.
7. WE Animator → Bannon clip pipeline — does not exist; its own lane, VM-only. Until it exists, no WE move plays in Bannon.
8. WMXIX retarget build — YANM → ycg FK → Mixamo → Bannon clip JSON does not exist. WH PR #1817 blocked on instruction-gate wording.
9. PR #140 (WE rules) / PR #130 (move-execution seam) — #140 open stacked on #120, Mars reviews first; #130 open stacked on #117. Until #130 merges, new clips can be played but not fought with. This lane does not merge them.
10. Per-move damage tuning — null for all 8; no verified damage numbers exist.
11. Finn Submissions style — no submission clip among 135; rules-only until one is decoded.
12. CI/deploy — CI down for billing; nothing deployed since Oct 14; Pages frozen at run #213 (2026-10-14). Owner decided 2026-11-21 to make repo public (free runners) — agents cannot flip it, owner clicks it.
13. Videos are renderer proof in bannon_ring.glb, not Face Club — Face Club is not wired into renderer.

Files: record ~/workspace/bannon-all-moves-defjam-we-other.md (24,656 B); work dir ~/workspace/bannon-all-moves-all-games-show/defjam-we-other/ with brick, library, test_retargets.cjs (53/0), run-all.log, bouts/<tag>/{seq,stills,video}/ (12 MP4s, 24 stills, 4 bout logs, 8 per-move result JSONs), repo-staging/tools/bannon-defjam-we/ (3 files) + repo-staging/docs/bannon-all-moves-defjam-we-other.md — 4 staged text files, ~72 KB total, ready to push moment approval lands.

## Consolidated totals — what is decoded vs what plays

Decoded / converted (workspace + repo, verified):
- 2K26 in-game mega decode: 3,360 new clips (49/78 banks), union 4,281 hashes / 1,103 distinct motions; named-move batch 360 clips / 57 motions; mod clips 135; stock 97 in repo; baked 150 in repo.
- VPW2: 6,291 / 6,291 converted v3.2, 153,300 frames, 109 MB, 0 failures.
- 2K19: 973 pose clips, 279 YANM, study 141 FULL / 0 PARTIAL / 34 GAP of 175.
- Tekken: 383 clips, all PARTIAL, 0 FULL.
- KoC2: 0 decoded. TNA: 0 decoded. Def Jam: 0 clip bank. WE: 0 clip bank. WMXIX: 1,905 YANM clips in Western Heart only, no Bannon retarget. Fire Pro: 0.

Plays in a real rendered match scene (proof renderer, NOT deployed game):
- Chop 4662 (pre-existing, deployed game only).
- 2K26 motion 40001 — partial proof, 30/31 frames, single-figure, receiver bind pose.
- Def Jam/WE retargets: 8/8 moves, 8 per-move MP4s + 4 full-bout MP4s, 24 stills.
- VPW2/2K19: 21/21 moves, 21 videos, 61 stills.
- Tekken/KoC2: 0/0.

Plays in the deployed playable build: chop only. Nothing in this task was appended, redeployed, or made live there.

## Still blocked — consolidated, exact blockers in plain words

1. .cak extraction: 24 of 26 2K26 selection banks live inside bakedfile01/bakedfile03 .caks. Needs Aurora on Windows with owner's WWE 2K26 install. Linux sandbox has neither.
2. GitHub landing approvals: three lanes timed out on approval — Tekken/KoC2 PR 426 is OPEN and unmerged (correction push still needs approval); Def Jam/WE branch never created (approval timed out, do NOT retry until asked); VPW2 branch never created (approval expired, do NOT retry until asked). 2K26 retarget PR pack prepared, not opened.
3. Binaries cannot go through connector: VPW2 109 MB, Def Jam/WE proof MP4s/stills, Face Club GLBs, clip JSONs — need git-authed machine / VM / LFS / Release. Connector is text-only, ~2 MB per call, prior 8.9 MB push failed HTTP 413.
4. Move-execution seam PR #130 still open — new clips can be played but not fought with. PR #140 (WE rules) open stacked on #120. PR #147 viewer, PR #148 root motion also open.
5. Pairing / root travel: Tekken 361/383 no receiver, converter v1 drops root x/z; VPW2 root travel still dropped (converter v2 job); 2K26 adef / J_Opponent pairing not decoded; CDG2 raw ends 4.2 m away / 133 cm below mat.
6. KoC2 MVS bitstream uncracked — no motion can be read at all. Next disassembly targets: 0x30cf80, 0x28a6e8, 0x28aea0, 0x28b0a0, 0x28b0b8; then file 01999. No already-decoded KoC2 motion anywhere free.
7. TNA decoder does not exist — reverse-engineer ANIM WAD format from BASEANIM.WAD / TNAPOV.ELF.
8. King .tkmvst artifact-only, expires 2027-02-19, anonymous download 401 — needs GitHub-authed download + owner decision on durable home, then re-extract --compression none, then Bryan/Heihachi/Jin/Yoshimitsu.
9. Append / redeploy / phone census: needs VM / git-auth machine + deploy + phone. Prepped in PR packs, not faked. CI down for billing, nothing deployed since Oct 14.
10. Owner discs / purchases: Def Jam SLUS-20639, FFNY USA disc, HCTP SLUS-20787, TNA 360 copy, Urban Reign SLUS-21209; WE $19.99, CPW $14.99, Fire Pro $29.99 — none bought, owner decisions.
11. Motion-to-name join: move-clip-linkage.json 3.5 MB in repo main, too large for connector, no local copy — decoded 2K26 motions stay labelled "motion <id>".
12. Idle/walk/run loops: locomotion banks unextracted, nonmove index has no names.
13. Per-move damage tuning null for Def Jam/WE 8 retargets; Finn Submissions has no clip; moonsault/shooting star clips end mid-flip inverted ~1.6–1.8 m up — game must transition to landing pose.
