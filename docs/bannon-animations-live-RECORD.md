# Bannon — animations into live matches: the wire is built, headless-proven, NOT live yet
Date: 2026-11-23 ~05:45 EST. Owner order: animations only, until they play in a real match.
Record dir: ~/workspace/bannon-animations-live/

## What was actually wrong (found by reading the real engine, not guessing)
The clips were decoded and the data brick was in the engine, but NOTHING connected
a decoded clip to a match:
- The clips brick v1.1.0 (in the appended engine) loads clips, but its
  toBannonClip() still returns {ok:false, reason:'retarget-pending'} — it never plays.
- The seam brick (PR #130 draft) can resolve a move to a clip hash, but nothing
  in the engine ever calls it. No ExecuteWiredMove exists in the engine.
- The engine CAN play a clip: Fighter.playAnimClip(categoryKey) plays a
  THREE.AnimationClip from window.ANIM_LIB, and startAttack already fires
  playAnimClip for moves with source:'FBX' + animKey. The chop works that way.
- The moveset-creator STANDALONE doc cannot be spliced: its load-time
  getElementById('packFilter').onchange throws in the engine (no such elements).
  The fragment version (bannon-2k26-choosable-bricks, UI removed) is the safe one.
  The headless test caught this — the first splice used the standalone doc and
  the test failed on 'document is not defined'.

## What was built (workspace only, NOT deployed, NOT in the repo)
- BANNON_ANIM_LIVE.html — the shim: turns each decoded mod clip into a real
  THREE.AnimationClip (demo's own convertQ/convertT math), registers it in
  ANIM_LIB under 'MOD_<move-id>', patches startAttack so a mod move goes
  through the seam (resolve -> same-slot paired receiver -> play both).
  Rules kept: 'vector' never posed (tear fix), J_Root position never posed
  (root motion = group), same-slot pairing only, 8 defs-only moves refused.
  VECTOR_MODE 'root' (open conflict with the cutscene lane's 'hips' noted in status()).
- splice_anim_live.py — splices 8 bricks into the append_all sim engine, before
  </html>, markers x1, node --check clean on every fragment, rerun is a no-op.
  Order: MATCH_ENGINES, COMEBACKS_MULTIMAN, DIVING_FINISHERS, MOVESET_CREATOR
  (fragment), TOBANNONCLIP_FIX, PAIRED_PLAY_FIX, MOVE_EXECUTION_SEAM, ANIM_LIVE.
- Output: BANNON_v150.animlive.html, 6,447,335 B, sha256
  ea566b3e51216daf8e83d1589ba622efd353688da8f48ec3685274c44a3593bf
  (base was the append_all sim engine 6,139,515 B, sha 8405236a; clips v1.1.0 x1).
- test_anim_live_chain.cjs — headless chain test, ALL CHECKS PASSED:
  all 8 bricks + clips brick load; seam.resolve CDG2 ok (clip 3F4D42E950B75DE4,
  receiver 44702D8ACFA6B6F9); registerAll 27/27 decoded, 27 MOD_ entries in
  ANIM_LIB; fire('coup-de-grace-2', Finn, Cass) played attacker AND receiver
  via playAnimClip('MOD_coup-de-grace-2'); defs-only Middle Rope Bomaye refused;
  status live:false (honest). Test bugs found and fixed along the way: seam
  resolve only attaches a receiver with needReceiver:true; the test's fetch
  stub was not on the vm global; the shim's fire() crashed on a failed build
  instead of refusing.

## What is STILL not done — the exact blocker
LIVE proof. The spliced engine sits in the workspace only. The live build at
http://132.145.194.139/bannon/BANNON_v150.html is STILL 5,614,597 B,
Last-Modified 2026-11-22 16:49:46 GMT (checked 05:42 EST) — stale, chop only.
To make it live, one file copy has to happen, and every route from this sandbox
is closed:
- SSH/scp to the VM: connection reset by the egress proxy (198.19.0.1:3128).
  Tried 2026-11-23 05:37 EST, same failure as all evening.
- GitHub connector: text-only, ~2 MB/call — a 6.4 MB engine cannot go through it.
- gh CLI: not logged in. No git checkout of Bannon exists in this sandbox, and
  no git auth is available here (PAT value is not stored anywhere accessible).
- PR #424 (web-upgrade -> main) is still OPEN and DIRTY (mergeable_state dirty,
  head 09eb8c99, base main 158a088f) — a separate lane is reconciling its conflicts.
What clears it, exactly: a git-authenticated machine (or the VM itself, or the
owner in the main chat) takes BANNON_v150.animlive.html + the clips-animit JSONs
and the Tier 0 JSONs, puts the engine at /bannon/BANNON_v150.html on
132.145.194.139, and runs the phone check. That is a copy + a check, not more code.
The file is ready and verified; nothing else in the chain is missing for the
27 mod moves. Next batches after this lands: VPW2 (6,291 clips converted, same
pattern) and the remaining 2K26 banks (29 of 78).
