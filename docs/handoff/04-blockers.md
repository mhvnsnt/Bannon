# Blockers (2026-11-22 ~10:15 EST)

Each blocker: what it gates, what unblocks it, who owns the unblock.

## 1. Oracle sign-in — PARKED per Mars (main chat owns)

- **Gates:** the +200GB boot-volume expansion (AUTHORIZED, trial credits) → fg-02
  extraction (bf56/57/90, ~2h once space is there) + bf100 re-run + the DODI 2K26
  download (~100GB) → the Tier 4 stock models. Also gates the TCP 8443 ingress rule
  (VCN 10.0.0.0/16) — needed for HTTPS threaded emulator mode (PS2/PSP/Dreamcast/
  GameCube in-browser).
- **State:** account LOCKED 2026-11-22 05:43 (too many 2SV attempts), lock LIFTED
  ~07:04 (temporary ~1.5h — Mars was right, no reset needed, none started). Retry
  07:19–07:32 FAILED on browser-control failure (login agent couldn't type anything;
  sign-in never passed the password form; NO push sent that round; Mars's code
  expired unused; nothing submitted, no new lock). Pushes worked Nov 18, stopped
  landing Nov 19+ (app-update theory RULED OUT Nov 20; likely phone-side causes —
  background restriction, notification permission, stale registration — exact cause
  unknown). Code relay through chat has failed 3× (30s window too slow).
- **Unblock:** Mars takes over the live browser himself to sign in + type the 6-digit
  code, then hands back for resize + 8443. **Tell him BEFORE firing any Oracle
  authenticator push** (his rule, 2026-11-22). The browser window is parked at the
  blank Oracle sign-in form. Mars told the Bannon side ~07:59 to stop talking about
  it and just keep working — do not re-open until he gives the word.
- **After the console resize:** arcade side runs growpart + resize2fs. Watch item:
  after the trial ends Dec 17 the $8.50/mo becomes a real charge. PAYG upgrade NOT
  authorized.

## 2. Disk — local workspace ZERO headroom

- **Gates:** UE5 M3 (needs ≥45G), big local downloads, the 50G target (short ~42G).
- **State:** workspace ~145G logical vs ~143G quota at ~09:50 (measure
  `du --apparent-size`, never df — the quota counts LOGICAL bytes). Inflow ~1+ GB/hr.
  VM disk ~23G free.
- **Unblock:** disk cleanup round 2 is running (Mars ~10:03 — move everything to
  repos + clear disk, live lanes' workdirs off-limits). The 50G target question (pause
  downloads or lower target) is still open with Mars. Lanes briefed: one download at
  a time, convert, delete archive + staging immediately.

## 3. bf51 corrupt as authored — DODI repack (or the pre-extracted hunt)

- **Gates:** bf51 (12.89GB) + bf52/60/61/80 (~37.84GB) — the bulk of the Tier 4 stock
  models.
- **State:** bf51 is genuinely CORRUPT in the FitGirl repack as authored (md5 matches
  — re-downloading won't help; corruption ≈20% in, not trailing). bf52/60/61/80 sit
  behind it in fg-01's solid block, unreachable via "x" while bf51's block is corrupt.
  GameDrive CANNOT supply them (its set is bf00/01/03/52/90 only, ~12% sparse).
- **Unblock (two paths):** (a) DODI 2K26 v1.06 repack (10–13 peers, staged paused in
  qB, ~100+GB — needs the expansion, blocker 1); (b) the pre-extracted 2K26 hunt
  (arcade side, spawned ~10:06 — GitHub repos + releases first, modding communities,
  archive.org, file hosts, mapped against the blocked Tier 4 CAKs). If it finds the
  stock .mcds already extracted, that unblocks the models without waiting on the
  expansion/DODI. Steam conflicts with Mars's "2K26 NOT from Steam, do NOT buy" —
  needs his ruling if ever proposed.

## 4. v3 link — camera verification + redeploy + re-playtest

- **Gates:** handing Mars the v3 link.
- **State:** v3 live at `d82585d2` (deform + roster + camera). Camera lane still
  verifying (ring_mat fail, ref mannequin, apron object, menu nits). Head has moved
  to `b91f33bf` since the deploy.
- **Unblock:** camera lane completes → redeploy at current head → re-playtest with
  screenshots the parent eye-checks → link to Mars with an honest what's-in/what's-
  still-coming note.

## 5. Tripo wire-up — no live owner, waits on inventory

- **Gates:** Tripo3D models in the #1 front/default slots (Tripo #1 rule).
- **State:** original lane b472e927 is gone from the agent list (verified ~09:47).
- **Unblock:** arcade round-2 lane's Tripo inventory (labeled list + tier ladder);
  when it lands, spawn a fresh Tripo wire-up lane (or steer the gap lane).

## 6. Mars-only decisions (see `02-workstreams.md` for the full list)

- **Canon names:** wave 3i (8), Chyna, Austin Theory, Ricochet, Miz, Abyss, Great
  Khali, new-roster four. Real names are working labels until he approves.
- **Animation:** L/R mirror ruling + verdict on German Suplex proof videos + 4
  perfected videos before the full re-run (~8–9h).
- **50G disk target:** pause downloads or lower target?
- **Bannon default model:** BANNON_rigged.glb → BANNON_repaired.glb?
- **Book-count flags, Ronin collision, Iron Tusk mapping conflict, and the older open
  calls** listed in `02-workstreams.md`.

## 7. Browser / Discord-only items

Generic subagents cannot do these; they need the live browser or Mars's call:

- **Mega-blocked downloads:** Danhausen 2K26, Suzuki retry (MEGA EBLOCKED), Hakushi
  (Grixf) Mega retry FAILED again ~09:47 (EBLOCKED) — browser hand-back.
- **Discord-distributed mods:** Fenix (JOEMASHUPS + Dabas 2K25 via Linktree),
  Hayabusa 2K26 mod (PWM + Smacktalks + JOEMASHUPS Discord), chunkyyaboi's Rocky ped
  (Mars's call), crowd bodies ask (TRIBUTE server — Mars's call).
- **Browser-gated hunts:** Trump pack (gta5-mods file 74203), Rihanna (Sketchfab free
  account), Meshy Young Thug ×2, gtaall Young Thug SA skin, Travis Scott GTA retry
  (needs Mars's approval to retry).
- **Fortnite extraction for Rocky:** FModel ~30GB+, NOT on the local VM.

## 8. UE5 M3 disk-blocked

- **Gates:** the UE5 editor build + Lyra milestone 3.
- **State:** needs ≥45G; workspace has zero headroom. Milestone 2 DONE
  (GenerateProjectFiles finished, UBT built).
- **Unblock:** disk cleanup (blocker 2) or Mars's call on the 50G target.

## 9. KoC2 phone black screen — retest pending

- **State:** KoC2 on Mars's phone was a black screen at 0 fps. A fix with download
  timeouts, retries, and an on-screen diagnostics box is deployed.
- **Unblock:** Mars's retest (arcade side owns).

## 10. Emulator gaps — no browser emulator for some systems

- **State:** PS2 WORKS in the browser (Play! WASM, live KoC2 match tested — but slow
  on the VM rig, ~28% in a match, 17fps avg; phone speed unknown until Mars tests).
  PSP BLOCKED (Tekken 6 traps the PPSSPP core after 19 frames). Dreamcast core
  verified ready (needs BIOS + Giant Gram image). GameCube: wasm-dolphin EXISTS
  (prebuilt core) — build plan ready. Switch/Xbox/360/PS3: no browser emulator —
  streaming only (RomM streaming is the pre-made piece). All of PS2/PSP/Dreamcast/
  GameCube in-browser need HTTPS (OCI 8443 rule — blocker 1).
- **Unblock:** 8443 rule (blocker 1) + the arcade-side emulator lane.

## 11. Known gate/toolchain gaps (toolchain owner)

- **A7 cannot catch joint-0/`vector` weight** — the gate PASSED the defective Vince
  GLBs. Fold the vector-strip into the canonical converter.
- **Converter doesn't read BLENDINDICES/BLENDWEIGHTS** skin attributes (Rhiannon
  arrived unskinned; inject_paige_skin.py is the workaround).
- **TWO lanes added an "A7"** — renumber into ONE unified gate (A0 + A5/A6 +
  painted-face 75% + .mdl names + A7).
- **A3 head-in-body check, A1 passes 0-joint GLBs, converter same-name dedup drops
  Chris Bey vest body + earring, A4 misses it.**
- **Generator bonemap drift** (Spine2 assert vs J_Chest — guard in PR #302; DLC lane
  patched local copy only).
- **api_push.py** crashes with TypeError at PR-print (treats POST /pulls response as
  a list) — PR creates fine; needs a defensive fix.
- **Timestep mismatch** (Rapier 1/60 vs BPHYS 1/120); world rebuild on persistent
  throws (~60 consecutive); Rapier upgrade from 0.14.0 (long-term).
- **gitleaks binary NOT installed on this VM** — manual pattern scan fallback (some
  lanes downloaded gitleaks 8.24.3).

## 12. Standing external constraints

- **GitHub free Actions minutes ran out ~Nov 5, 2026.** CI fails on billing before
  the first step (runner_id 0, empty logs) — a 2-second CI failure is NOT your code.
  Self-hosted runners: oracle-bannon + oracle-ppp v2.338.2 systemd.
- **Steam downloads do not work on this VM** (steamcmd 2018 32-bit binary segfaults
  on Ubuntu 24.04/glibc 2.39; DepotDownloader cannot complete the Steam handshake —
  the sandbox proxy blocks the Steam protocol). Run Steam downloads on the Oracle VM
  (direct internet). DepotDownloader binary saved at
  `~/workspace/depotdownloader/DepotDownloader`.
- **TeraBox Premium+ ends Dec 18, 2026**, auto-renew OFF. Only server-side automated
  access failed — Mars can use it from his phone.
- **Twilio trial expires early Dec 2026.** **Oracle trial: $300 credits Nov 18–Dec
  17, 2026 — USE them.**
- **JOEMASHUPS free-release watch:** Saturdays ~10:12 EST (first run Nov 28, 2026) —
  WAIT for free Saturn 2K26 release, do NOT buy $10/mo Patreon.
