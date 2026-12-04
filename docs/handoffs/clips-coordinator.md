# Handoff — Clips coordinator (done)

Owner order (2026-11-23 ~10:53 EST): get everything landed, nothing held hostage.
Plain words. Status: DONE 2026-11-23 09:41 EST. Record:
`~/workspace/bannon-clips-all.md` + lane records in `~/workspace/bannon-clips-all/`.

## What this lane did
- Decoded 2K26 stock unique hashes **5,472 → 15,984** (MotionArea 78/78 banks +
  227 loose moves finished, 25,454/25,454 entries, 15,179 new clips, 0 failures).
  NOTE: the decrypt lane's final disk re-verification says 15,942 unique valid
  clips — a 42-clip discrepancy vs this lane's 15,984, unresolved; disk is the
  truth per the decrypt lane, do not quote either as settled until reconciled.
- Converted 1,897 → **~2,916** (+996 port packs through toBannonClip, 14/14 checks;
  +23 VPW2 retargeted). Wired headless: 27 mod moves + 7 VPW2 (walk, idle, run,
  jump, Superplex, Powerbomb Pin, Cross Armbar — chain test 53/53). Wireable now: 2,519.
- **Spinebuster FOUND: Motion 50179, Spinebuster 4 — attacker + receiver, 313
  frames, FK-verified (receiver 1.02 m → flat 0.12 m).** Alongside: Chokeslam 1/2/4,
  Powerbomb 3/9 (attacker + victim variants, corroborated not proven — seam refuses
  them until a render eye-check), plain strikes Quick Jab, Right Cross, Boxing Hook 1,
  European Uppercut 6, Roundhouse Kick 12, Repeating Low Kick.
- **19 more clips found already done** — sitting in the repo since PR #231, never in
  the sandbox: all 8 stock strike clips, Double Chokeslam 2, Powerbomb 16, plus 4
  VPW2 locomotion clips. The owner's already-done redirect worked — most of the
  "missing" list was never missing. CORRECTION (decrypt lane, 2026-11-23 11:00 EST):
  PR #231 landed 169 decoded / 97 landed, not 19 — the 19 above are the ones this
  lane surfaced, not the PR's full count.
- **Name join cracked halfway:** the AnimIT linkage file was never missing — it is
  on main, 8,167 move IDs, 4,829 clip records; hash matching exact, motion-ID route
  397/397 with zero false positives; together they name **2,923 of 5,988 decoded
  clips (48.8%)**, 2,519 with one clean name, wireable now; 3,065 stay unnamed,
  nothing guessed; applied join table (5,988 rows) built with a regeneration script.
- **VPW2 retarget works:** walk travels 0.83 m and loops cleanly; pin and armbar make
  real contact (5 cm, 18 cm); aerials play in place — the retarget refuses to invent
  air travel.
- **2K23: zero clips, honestly** — the only PAC in hand is a character pack (model +
  textures, no animation data); the 2K19 Python unpacker opens 2K23 PACs perfectly;
  the staged CakeTools is a 2021 build, not a verified 2K23 tool; motion PACs have
  no public source.
- **Live still 1 (chop)** — everything gates on the merge + the match-start fix.
- Corrections recorded: VPW2 was never 6,291 converted (only 15 in Bannon format at
  inventory time); the fixes' 8 strike clips are wired-in-code only (0/8 in-sandbox),
  not wired; the 137 mod clips 404 because the repo holds 2-byte placeholders;
  CakeTools v0.977a is a 2021 build, not a verified 2K23 tool; SDB strings are
  commentary prose, not a name table; 0x1F79 is not a walk; the bank manifest's 49
  "failed" are historical pseudo-failures (this run: 0); port-pack refusals are 211,
  not 404.

## What is landed vs what is still workspace-only
- **Landing queue (merge route, in order):**
  1. Follow-up bucket after Bucket B — VPW2 retarget + adapter + 23 proof clips.
     Re-stage the v3.2 batch over stale v3.1 staging (chunks 1–2 were pushed from
     v3.1, must be re-pushed). Staging dir: `~/workspace/bannon-vpw2-land-staging/`
     (751 paths already pushed on branch `muse/vpw2-clips-land-2026-11-22`, 2 commits
     — the v3.1 content is what is stale, not the paths).
  2. Staging lane's follow-up bucket + combined splice: fixes' bricks + Lane E's 32
     selective decodes (`~/workspace/bannon-clips-all/decoded-select/`, 32 landed +
     12 raw, 71 MB) + Lane H's 19 already-done clips
     (`~/workspace/bannon-clips-all/already-done/`, 19 JSONs, 13 MB, manifest + SHA256SUMS).
  3. Follow-up bucket after Bucket D, before the workflow file — the **544 MB
     port-pack batch** (VM runner fetches the tarball from TerraBox/TorBox, unpacks
     into the clips folder, manifest refresh, merge, rebuild, deploy, live-check) —
     this also lands the real files for the 137 mod clips (repo holds 2-byte
     placeholders — that is why they 404), verified with post-deploy live fetches.
  4. Join table (5,988 rows) through the merge route, regenerated after each decode
     batch; seam move entries for port-pack clips still owed by the merge lane.
- **Top 3 blockers:** (1) nothing is live and the live match never starts — phone
  checks for all clips wait on the audit lane's match-start fix, not just the merge;
  (2) walk/run/idle + the 9 plainest strikes have no named source anywhere — no
  named 2K26 walk/run/idle exists in the 8,167-motion join; the 9 plainest strikes'
  banks (40129, 40200, 41000, 34100) are in no hand anywhere — cheapest unlocks:
  eye-check the 9 unnamed walk/run candidates, resolve the join for the 26000/40900
  banks, get the 60560 bank file, then get the four strike banks via CAK extraction
  or a community pack + one-motion selective decode; (3) name join half-cracked
  (3,065/5,988 unnamed; 404 need variant disambiguation; four big AnimIT maps need
  a VM repo checkout to read); TNA (no PHA decoder exists anywhere), Def Jam (no
  decoder), KoC2 (no motion decoder — needs disassembly), 2K23 (no public clips;
  YANM converter doesn't exist; install route refused by owner) all at zero
  playable clips — each needs its own decoder build or unlock decision.
- Mod clips: 135 unique decoded clip JSONs (137 manifest rows, 2 hashes listed twice
  on purpose). PR #409 merged to web-upgrade; 24 of 135 landed on main in Batch 4
  (PR #410). "41 clips" is retired.
- VPW2: 6,291/6,291 converted + verified, 0 failures (converter v3.2; v3.1 was WRONG
  for flip moves), 153,300 frames, ~109 MB. Pin clips: 12 file IDs; submission-hold
  clips: 55 file IDs in `vpw2-pin-submission.json`. Do not re-run the conversion.
- 2K26 stock MotionArea decode: COMPLETE 2026-11-23 — 78/78 banks, 25,454/25,454
  entries, 15,984 unique decoded hashes. Do not re-run.

## Next step
Work the landing queue above in order. Then the unlocks for blockers (2) and (3)
via the decrypt coordinator.

## Owner rules that apply
- Real clips or refuse — never fake a move, never invent a receiver.
- The already-done rule worked: hunt the repo/community first. Record which route
  each item took.
- Powerbomb 3/9 stay refused until the render eye-check passes.
- Do not re-run finished decodes.
