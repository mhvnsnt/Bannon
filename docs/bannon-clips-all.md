# Bannon — ALL animations and clips: decoded, working, on the server, in the game

Living record. Coordinator synthesis of 8 lanes, 2026-11-23. Lane records alongside it in
`~/workspace/bannon-clips-all/` (inventory.md, motionarea-loose.md, portpack.md,
vpw2-ik.md, priority-2k26.md, name-join.md, 2k23-pacs.md, already-done-sourcing.md).

Owner's order (2026-11-23): get all the animations and clips decoded and working and onto
the server and in the game. Owner redirect (2026-11-23 09:21 EST): if a clip doesn't exist
in hand, get it somewhere it's already done — community sources, mods, repos, anywhere
already finished. Free only, no paywalls, no piracy, no buying. Decode from scratch only
when no already-done source exists, and record which route each clip took.

Rules that govern this whole push (owner, never break them):
- Defs-only refused, never faked. No stand-in presented as the real move.
- No automatic delivery, EVER (owner 2026-11-23 08:28 EST). The forklift hold lasts until
  the PLAYER delivers via ZONE or the opponent struggles out. The grapple-deliver brick's
  3-second auto-deliver + player auto-advance must be STRIPPED before landing; the 2.5 s
  input-gate ceiling stays (it only makes the button pressable). A struggle-out brick
  (held fighter hits/kicks the carrier; carrier's hands are occupied — free-hand principle)
  lands WITH the grapple brick, not before it.
- Do not redo work someone already did. (Owner redirect 09:21 EST.)

## 1. Totals — before vs now

Strict buckets: DECODED = clip data extracted; CONVERTED = in Bannon format / through
toBannonClip / retargeted; WIRED = registered in ANIM_LIB, headless-proven; LIVE = in the
playable build at http://132.145.194.139/bannon/BANNON_v150.html.

| Bucket | Before this push (inventory snapshot 13:29 UTC) | Now (14:40 UTC) | What changed |
|---|---|---|---|
| Decoded (all sources, unique) | 8,663 | ~19,000 (derived, see note) | 2K26 stock corpus finished: 5,472 → **15,984 unique hashes** |
| Decoded (2K26 stock only) | 5,472 unique hashes | **15,984 unique hashes** | MotionArea 78/78 banks + 227 loose moves finished |
| Converted | 1,897 | **~2,916** | +996 port packs through toBannonClip, +23 VPW2 retargeted |
| Wired | 27 mod-move primaries | **27 + 7 VPW2** (headless) | VPW2 walk/idle/run/jump/Superplex/Powerbomb Pin/Cross Armbar register in ANIM_LIB |
| Wireable now (named, not yet wired) | 0 | **2,519** | Name join cracked halfway — 2,519 stock clips have one clean name |
| Live | 1 (chop, motion 4662) | **1 (chop)** | Nothing is live yet — everything gates on the merge + the match-start fix |

Note on the all-source decoded total: the inventory's 8,663 was a 13:29 UTC snapshot taken
while the MotionArea folder was still growing. The 2K26 stock figure (15,984 unique hashes)
is counted from the finished decode. The ~19,000 all-source figure is arithmetic
(8,663 − 5,472 + 15,984), not a fresh recount — a fresh all-source recount is owed once
the corpus stops moving. The 2K26 stock number is exact.

## 2. What finished this push

### MotionArea banks + loose clips — DONE (Lane B, motionarea-loose.md)
- **78/78 banks done.** 25,454/25,454 entries, 15,179 new clips landed, 9,087 already-done
  dups skipped, 0 failures in this run. The original bank process was killed ~14:09 UTC
  mid-bank (no traceback, killer unidentified); relaunched within a minute as PID 2211
  and finished all 78 banks at 14:31 UTC. Loose-clip run finished first (~13:59 UTC).
- **227/227 loose-clip moves done** (1,232 files, 1,175 unique clips, 0 failed — every
  landed file verified parse-clean).
- Combined corpus: **15,984 unique clip hashes**; only 42 exclusive to the loose run.
- Flags: the 49 "failed" clips in the bank manifest are historical pseudo-failures from
  an older script version (this run: 0 failures). The bank output dir holds 15,942 files
  vs 15,179 counted as new — a 763-file surplus, all valid decoder-output clips, no other
  writer found, no impact on completeness. Recorded so the next lane doesn't re-discover it.
- Route tables (owner redirect): one row per bank (78) and per loose-clip move (227).
  Nothing was "not in hand" — all bank files and loose clips were already local in the
  community mod packs — so no already-done pulls were made and Lane H's work wasn't duplicated.

### Port packs through toBannonClip — DONE (Lane C, portpack.md)
- **996 of 1,207 converted, 211 refused, 14/14 verification checks passed.** The two
  golden MotionArea banks converted 960/960. All 211 refusals are one reason only —
  no-mappable-joints, all motion 65535 entrance/camera clips — the fix working as designed.
- The 14-entry gap is explained: the golden 26000 bank's manifest lists 769 clips but
  only 755 unique hashes (12 duplicated hashes, 14 extra rows). Every other bank matches.
- Converted batch is **544 MB** — too big for the connector (~2 MB/call). Landing: new
  follow-up bucket after Bucket D, before the workflow file; the VM runner fetches it as
  a tarball from a file host (TerraBox/TorBox), unpacks into the clips folder with a
  manifest refresh, then merge, rebuild, deploy, live-check.
- **Why the 137 mod clips 404:** the repo holds only 2-byte placeholder files where the
  manifest promises real clips. The merge job must land real files AND verify post-deploy
  with live fetches, not just copy the engine HTML.
- No seam move entries exist for port-pack clips yet — none is choosable in the moveset
  creator until the name join lands (owed work for the merge lane).

### VPW2 IK retarget — DONE (Lane D, vpw2-ik.md)
- Chain test **53/53**. Playing through the retarget: **walk, idle, run, jump, Superplex
  + receiver, Powerbomb Pin + receiver, Cross Armbar + receiver** — all seven register in
  ANIM_LIB and fire attacker + receiver headless. Walk travels 0.83 m and loops cleanly;
  pin and armbar make real contact (5 cm and 18 cm at closest).
- Aerials (Moonsault, Shooting Star Press, Frog Splash) play only in place — the retarget
  refuses to invent air travel it can't see. Run plays at a cautious jog (0.90 m/s) — the
  engine must drive it at run speed while looping. **23/23 retargeted, zero refusals.**
- Correction to the brief: the batch directory already holds a complete v3.2 run over all
  6,291 clips (manifest 6,291 passed, 0 failed, flip test positive) while the staging dir
  is v3.1 — so the "6,276 left to convert" may be a verify-and-re-stage job, not a
  re-conversion. Verify the batch dir first. Landing: follow-up push after Bucket B +
  re-stage the v3.2 batch over the stale v3.1 staging (chunks 1–2 were pushed from v3.1
  and must be re-pushed).
- Story Mode pins/subs unblocked at the retarget layer, but only 2 of 67 catalogued pairs
  are contact-verified so far; the rest need the same per-pair check.

### Real 2K26 priority clips — DONE (Lane E, priority-2k26.md + decoded-select/)
- **Spinebuster FOUND and paired: motion 50179, Spinebuster 4**, from the 50000 bank.
  Attacker 5A7CD27FB559D1AE + receiver A552E676C224761D, both 313 frames at 60, 73 tracks,
  FK-verified with the same test that proved Coup De Grace 2 (it reproduced those known
  numbers exactly): receiver starts standing at 1.02 m, ends flat at 0.12 m, hips below
  30 cm for 59% of frames, spine near-horizontal 62%, impact frame 126, slot solved at
  +0.184, +0.279 m. First real 2K26 spinebuster in hand.
- **Chokeslam 1, 2, 4 and Powerbomb 3, 9** decoded, attacker + victim variant each.
  Honest limit: victim variants do NOT pass the strict CDG2 receiver rule (only 11–37%
  of frames below 30 cm, victim held up through the lift) — corroborated pairings, not
  proven receivers; the seam should refuse them on the receiver check until a render
  eye-check confirms them. Powerbomb H-Bomb 1 re-verified independently: root travel
  0.3787 m, exactly as the fixes record claimed.
- **Plain strikes decoded:** Quick Jab (63 frames, 1.05 s, the only short one), Right
  Cross, Boxing Hook 1, European Uppercut 6, Roundhouse Kick 12, Repeating Low Kick. All
  real 2K26 motions, all verified. Caveat: cross/hook/uppercut/kicks are 3–6.6 s full
  sequences — wiring must pick the contact window, not play the whole clip per button
  press. Low kick and Chokeslam 1 are 26-track only — the build must confirm 26-track
  clips play.
- 32 decoded clips landed in decoded-select/ (raw + landed copies + manifest). Every
  decode was a single-motion selective pull (1,287–2,212 other entries skipped per bank).
  No bulk decode run, no repo writes.

### Name join — CRACKED, halfway (Lane F, name-join.md + name-join-table.json)
- **move-clip-linkage.json was never missing**: already on main at
  assets/moves/2k26/move-clip-linkage.json, byte-identical to the workspace copy. 8,167
  move IDs, 6,792 with real names, 4,829 clip records across 932 verified moves in 26 banks.
- Hash route exact: 504 of 5,988 decoded stock clips match by hash, 502 agree on frames
  and tracks. Motion-ID route: right 397/397, zero false positives.
- Together they name **2,923 of 5,988 decoded clips (48.8%)**; **2,519 have one clean name
  and can be wired right now**; 404 have 2+ candidate names and need variant disambiguation;
  3,065 (51.2%) stay unnamed — nothing guessed. Proof sample (26 clips): 15 fully verified,
  2 partial (Dragon Screw, 64 vs 26 tracks), 3 variant-ambiguous, 1 motion-ID only, 3
  correctly unresolvable, 2 pack-named. Zero wrong.
- What grows it: decoding the other 25 verified banks — one bank decoding jumped hash hits
  from 109 to 504 (~400 per verified bank). Ceiling is the linkage's 4,829 clip records.
- Still missing: names for 1,375 TBD linkage entries; the 926-name motion-65535 catch-all
  (those clips stay unnamed); variant roles (attacker vs receiver); four big AnimIT maps
  only on muse/web-upgrade (4–4.8 MB each, unreadable from here — MCP size limit — need a
  repo checkout on the VM; they may widen the join). SDB strings (112,310 keys) are
  commentary prose, not a name table — zero of 17 sample names appear in them.
- Pins/subs check out: Deadeye 2 pin motion 65232 (12 clips), Bulldog Choke 1 submission
  motion 65214 (12 clips), verified on disk in the indiv2 batch, named from the pack table
  — neither wired yet.
- Landing: linkage file needs no landing (already on main). The applied join table (5,988
  rows) goes up through the merge route, regenerated after each decode batch
  (regenerate-join.py left beside it).

### 2K23 clips from PACs — DONE, zero clips (Lane G, 2k23-pacs.md)
- **Zero 2K23 clips decoded — a real finding, not a decoder failure.** The only 2K23 PAC
  in the workspace, ch10002.pac, unpacked cleanly (38 files, 8 model meshes, 25 texture
  sheets, 5 morph/param files) but a character PAC holds model and textures only. A
  byte-scan of all 38 files found zero animation data, zero YANM clips. Clips live in
  separate motion PACs, and none exist anywhere in hand (mega batch is all 2K26).
- Wins: the 2K19 Python unpacker already in the workspace unpacks 2K23 PACs perfectly
  (38/38, no errors); CakeTools v0.977a is a February 2021 build with 2K20-era scripts,
  not a verified 2K23 tool; both staged tools are Windows-only and cannot run here.
  Wrestler identity of ch10002.pac stays unverified (no name string in any file; ID 10002
  not in the pofo table — no name attached).
- Blockers in order: (1) motion PACs have no public source — only from a 2K23 install
  with CakeTools v1.03 (Patreon login-gated) or login-gated community downloads (PWM,
  Nexus, DeviantArt) — all need a browser step; (2) even with a motion PAC, the 2K23 YANM
  format is untested against the 2K19 decoder, and the YANM-to-Bannon converter does not
  exist yet; (3) menu/Showcase files need a 2K23 install + CakeTools, owner said no Steam.

### Already-done sourcing — DONE (Lane H, already-done-sourcing.md + already-done/)
- **19 clips found already done, all staged and verified.** Most of the "missing" 2K26
  clips were never missing — in the Bannon repo since PR #231, just never in the sandbox.
  Pulled all 15 from the owner's live game server (plain HTTP, byte sizes match the repo
  listing exactly, every file matches its manifest row, quaternions clean, all finite):
  all **8 stock strike clips** (chop, three clotheslines, running forearm, two corner
  elbows, grounded kick), **Double Chokeslam 2** (attacker + two receiver variants), and
  **Powerbomb 16** (four variants). FK-checked: attackers verified, receivers corroborated
  not proven (same honest caveat as Lane E's chokeslams — eye-check owed before the seam);
  Powerbomb clips are 26-track only, wiring question stands.
- Plus **4 VPW2 locomotion clips** (idle, walk, run, jump) Lane D already retargeted and
  headless-proved — already done, just never connected to the missing list.
- The 8 stock strike clips are wired-in-code only (0/8 registered in-sandbox — their clip
  files aren't in the sandbox and fetch from the live server at runtime). They count as
  wired only once the live fetch proves 8/8 registered on the live build.
- Note: Lane H's record says the refused port-pack count is 211, not 404 — the 404 figure
  is the wider motion-65535 count across the corpus, not the port-pack refusals. Reconcile
  on the next recount; do not quote 404 as the port-pack refusal count.

## 3. Still missing — per clip, with its route

| Clip / group | Status | Route (owner redirect: already-done first) |
|---|---|---|
| Real 2K26 spinebuster | FOUND (motion 50179, Spinebuster 4, paired, FK-verified) | Decoded selective (Lane E) — needs wiring + seam + live proof |
| Chokeslam 1/2/4, Powerbomb 3/9 | Decoded, attacker + victim variant (corroborated, not proven receivers) | Needs render eye-check, then wiring |
| Double Chokeslam 2, Powerbomb 16 | FOUND already done (repo since PR #231, pulled from live server) | Needs eye-check (receivers corroborated), then wiring |
| Quick Jab, Right Cross, Boxing Hook 1, European Uppercut 6, Roundhouse Kick 12, Repeating Low Kick | Decoded, verified | Needs contact-window wiring (3–6.6 s sequences) |
| 8 stock strike clips (chop, 3 clotheslines, forearm, 2 elbows, grounded kick) | FOUND already done (repo PR #231) — wired-in-code only, 0/8 in-sandbox | Needs live fetch proving 8/8 registered on the live build |
| 9 plainest strikes (plain Jab, L/R Jab 1, L/R Hook 1, Uppercut 4, both Front Kicks, Low Kick 1) | NOT FOUND anywhere | Decode from scratch — banks 40129, 40200, 41000, 34100 in no hand anywhere (not workspace, mega batch, public repo, mod pack, or store). Unlock: get the bank file (CAK extraction or community pack), then one-motion selective decode |
| 2K26 walk / run / idle | NO named motion anywhere in the 8,167-motion join | No decoding needed for the cheap unlocks: 9 unnamed walk/run-shaped candidates already decoded in hand — render + eye-check them; resolve the join for the 26000/40900 banks; or get the 60560 bank file for Cell Corner Looping Idle (corner idle, not neutral). VPW2 fallback staged (walk/idle/run retargeted + headless-proved) |
| 2,519 stock clips with one clean name | Named, wireable now | Wire through the anim-live seam; 404 more need variant disambiguation first |
| 3,065 stock clips (51.2%) | Decoded, unnamed | Grow the join: decode the other 25 verified banks (ceiling 4,829 records); read the four AnimIT maps on the VM |
| VPW2 remaining conversions | Batch dir already holds a complete v3.2 run (6,291 passed, 0 failed) — verify, then re-stage over v3.1 | Verify batch dir first; re-stage, don't re-convert blind |
| VPW2 pins/subs (67 pairs) | Retarget unblocked; only 2/67 contact-verified | Per-pair contact checks; identify hold loops (e.g. 12-frame armbar loop) |
| TNA (850 names, 0 clips play) | No PHA decoder exists anywhere; only a code-only recomp project | Decode from scratch — needs a PHA decoder built; no already-done source exists |
| Def Jam (306 motion files) | No decoder; code-only recomp projects only; one paid Patreon finishers pack recorded, NOT touched | Decode from scratch — needs a decoder; do not buy the Patreon pack |
| KoC2 (16,660 motion files) | Archive format documented, no motion decoder | Decode from scratch — needs the disassembly work |
| 2K23 clips | No public clips exist | Motion PACs need an install (owner said no Steam) or login-gated downloads (browser step); then YANM format test + YANM-to-Bannon converter build |
| Motion 65535 entrance/camera clips | Decoded in hand, refused (no body joints) | Low value — skipped |

## 4. Landing queue — through the merge route, nothing stays in the workspace

1. **Follow-up bucket after Bucket B:** VPW2 retarget script + adapter + 23 proof clips;
   re-stage the 6,291 v3.2 batch files over the stale v3.1 staging dir (chunks 1–2 were
   pushed from v3.1 and must be re-pushed).
2. **Follow-up bucket (staging lane's) + combined splice (not yet run):** the fixes' 5
   playability bricks + 9 performance patches (with the grapple-deliver auto-deliver
   STRIPPED per the owner ruling, struggle-out brick landing WITH it) + Lane E's 32
   selective decodes + Lane H's 19 already-done clips. The workflow file must include the
   fixes' splice step.
3. **Follow-up bucket after Bucket D, before the workflow file:** the 544 MB port-pack
   converted batch — VM runner fetches the tarball from a file host (TerraBox/TorBox),
   unpacks into the clips folder with a manifest refresh; then merge, rebuild, deploy,
   live-check. Also lands the real files for the 137 mod clips (currently 2-byte
   placeholders in the repo) with post-deploy live-fetch verification.
4. **Join table (5,988 rows)** through the merge route, regenerated after each decode batch.
5. **Seam move entries for port-pack clips** — owed work for the merge lane; none choosable
   in the moveset creator until the name join lands.
6. **Nothing is live yet.** The anim-live kit is pushed (Bucket C, head cc12d566) but the
   live build is stale (5,614,597 B, 2026-11-22 16:49:46 GMT). The 27 mod moves are
   headless-proven only. Live proof = CDG2 Finn→Cass firing in a real match on the phone build.

## 5. Top 3 blockers

1. **Nothing is live, and the live match never starts.** The live build is stale; only the
   chop is live. Browser playtest 08:32–08:43 EST (tapping only, no console): menus /
   character select / pause / exit all work, but the match does not — wrestlers float in
   frozen mid-air poses, never land, never make contact, timer stuck "ROUND 1 0:0 ∞" for
   5+ min. Phone checks for ALL these clips wait on the audit lane's match-start fix, not
   just the merge. (Worse than the owner's playtest — he could at least start a grapple.)
2. **Walk/run/idle + the 9 plainest strikes have no named source anywhere.** No named
   2K26 walk/run/idle exists in the 8,167-motion join; the 9 plainest strikes' banks
   (40129, 40200, 41000, 34100) are in no hand anywhere. Unlocks: eye-check the 9 unnamed
   candidates (cheapest), resolve the join for the 26000/40900 banks, get the 60560 bank
   file — and get the four strike banks via CAK extraction or a community pack, then
   one-motion selective decode. These gate the playability fixes' locomotion and
   plain-strike halves.
3. **The name join is only half cracked, and three whole games sit at zero playable clips.**
   3,065/5,988 stock clips (51.2%) are still unnamed; 404 need variant disambiguation;
   the four big AnimIT maps need a VM repo checkout to read. TNA (no PHA decoder),
   Def Jam (no decoder), KoC2 (no motion decoder — needs disassembly), 2K23 (no public
   clips; YANM converter doesn't exist; install route refused by the owner) all sit at
   zero playable clips. Each needs its own decoder build or unlock decision — none of
   them is a bulk-decode job.

## 6. Corrections recorded this push (do not re-derive the old numbers)

- VPW2 is NOT 6,291 converted — 6,291 is the total clip bank; only 15 were in Bannon
  format at inventory time (now: batch dir holds a complete v3.2 run — verify first).
- The fixes lane's 8 stock strike clips are wired-in-code only (0/8 registered in-sandbox),
  not wired. They count as wired only after the live fetch proves 8/8.
- "41 clips" and "102/645" style counts are retired; use the table in §1.
- The 137 mod clip files 404 because the repo holds 2-byte placeholders, not real clips.
- CakeTools v0.977a is a February 2021 build (2K20-era), not a verified 2K23 tool.
- SDB strings are commentary prose, not a name table — they cannot verify or supply names.
- Flagged 0x1F79 is NOT a walk (2K26: 5 s sequence with huge travel; VPW2: 16-frame fragment).
- MotionArea "49 failed" in the bank manifest are historical pseudo-failures (this run: 0).
- Port-pack refusals are 211, not 404 (404 is the wider motion-65535 count — reconcile on
  the next recount).
