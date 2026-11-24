# Handoff — Decrypt-everything coordinator

Owner order (2026-11-23 ~10:53 EST): get everything landed, nothing held hostage.
Plain words. Status: DONE 2026-11-23 11:00 EST (record updated). Owner callout 2026-11-23 09:43 EST: "a lot of stuff you're just being
lazy on. Nothing's missing. Everything should be decrypted. Everything should be
decoded. Everything should be working. You're just bullshitting." — and he was
right about the pattern (see below). New rule: nothing gets labeled
missing/gated/blocked without first hunting the already-done source (community,
mods, repos, VM, TerraBox, TorBox — free only). For anything still not in hand,
only an EXACT concrete blocker counts: exact file name, where it lives, what opens
it, the exact unlock step — no vague labels.

## What this lane did
- Owns the full decryption pipeline end to end: inventory
  (decrypted/extracted/decoded/wired per system) → community already-extracted
  route first (free only) → finish in-sandbox decodes → CAK unlock via
  Windows+Aurora within standing approvals (VM restore if free, some credit if
  needed; do NOT add a payment method or buy anything; report spend blockers with
  exact numbers) → wire every finished batch through the merge route.
- Record: `~/workspace/bannon-decrypt-all.md` (+ working dir
  `~/workspace/bannon-decrypt-all/` — inventory, gap-hunt, local-decodes,
  cak-unlock, community docs, port-pack conversion).
- The hunt PROVED the owner's callout: the lanes' "missing" list shrank because the
  things were in hand — spinebuster clips (4 verified on disk, 196 hits in repo,
  37 spinebuster-named moves), the linkage file (on main, PR #231 v3 set, 8,167 move
  IDs, 83% named; 99 clip files on main today; PR #231 landed 169 decoded / 97
  landed, not 19), Sdb already decoded (PR #227, 714,104 strings on main), the join
  banks 26000/40900 (960 clips converted), the TNA decoder (exists, curves not
  decoded), all 78 MotionArea banks (finished this run), all 227 loose-clip moves
  (finished this run: 1,232 files, 1,175 unique named-move clips), 996 port-pack
  Bannon clips (converted this run, 211 correctly refused), VPW2 IK retarget build
  already done by a sibling lane (23 clips, 0 refused).
- **Final verified count: 15,942 unique valid clips on disk, 19 GB, re-verified
  15,942/15,942 zero failures** (the decode manifest's 15,179 counter is 763 low —
  disk is the truth). Baseline was 169 clips / ~0.36 GB; now 15,942 clips / 19 GB.
  NOTE: the clips coordinator reported 15,984 — a 42-clip discrepancy vs this
  lane's 15,942, unresolved; do not quote either as settled until reconciled.
  Mapped 38.5% and extracted ≤1.8% unchanged (carried, not re-audited).
- **WIRED is still the weak side: 0 of 28 systems fully wired/playable, only the
  chop proven in a real match** — decoded is not wired, not live.
- Community haul: AuroraForge NT100 v2.2.25 source + Linux build (checksums
  matched), two menu makeover packs, five animation packs, 111 new move names —
  all free via PWM and GitHub releases.
- One wiring fix named: **TIER0 brick is in none of the three append scripts** —
  add it to append_bricks.py, then append, deploy, phone check.
- What is genuinely still not in hand is now listed in the record §5 with exact
  files, locations, and unlock steps. The single unlock that closes the most items
  is **B1 (one Aurora extraction run closes the gait banks, the 4 strike banks,
  the 60560 bank, and the referee sources)**. The two longest poles are B6 (Def
  Jam/KoC2 decoders, written from scratch) and B8 (2K26 gameplay code, runtime
  trace/disassembly).
- The two gates on B1 are the execution-risk hold (owner's fresh plain-words
  go-ahead in the Bannon chat) and the source conflict (Steam install vs community
  already-extracted CAKs). Both need the owner. The run costs about $0.11 of
  compute (48-h ceiling $2.38 + disk) — money is not the blocker; the approvals are.
- **TOP 3 BLOCKERS (exact file/location/unlock):** (1) ONE Aurora extraction run —
  37 low gait banks, 4 strike banks (40129_40200, 40200_40300, 41000_41050,
  34100_34400), 60560_61000 bank, referee .mcd/.tex sources, all inside
  bakedfile01.cak / bakedfile03.cak (40200 and 41000 bf01-only); unlock AuroraForge
  NT100 on Windows host + K26 decoder in hand; cost ~$0.11 compute. TWO GATES:
  execution-risk hold still in force AND source conflict (owner said don't pull
  from his Steam install; runbook still says Steam install). (2) Def Jam + KoC2
  decoders don't exist — write both from scratch (spec + ELF disassembly); longest
  pole. (3) 2K26 gameplay code — zero hits anywhere; WWE2K26.exe + 11 DLLs, 886 MB,
  Steam install only; downloading the exe would be piracy.
- TerraBox listing still owed (browser check for the five bank filenames, low banks,
  referee .mcd, 2K23 PAC, exe) — TorBox checked via connector record (one torrent,
  Cartoon Network docs, nothing Bannon).
- **2K26 percent — keep measures separate, never invent one number:** whole-game
  mapped 38.5% (52,119 files / 60.71 GB, v1.06, 2026-11-20). Extracted ≤1.8% /
  decoded ≤0.2% are STALE/understated. Content-surface ~10%.
- **2K23: zero clips, honestly** — the only PAC in hand is a character pack (model
  + textures, no animation data); the 2K19 Python unpacker opens 2K23 PACs
  perfectly; the staged CakeTools is a 2021 build, not a verified 2K23 tool;
  motion PACs have no public source.
- TNA: 7 venues + 45-wrestler bind-pose GLBs decoded, 850 PHA names / 230 paired /
  128 finishers — keyframe curves NOT decoded, 0 TNA clips play. Def Jam: no clip
  bank exists. KoC2: 0 clips, crack prep done, needs a fresh plain-words owner
  go-ahead to run scripts again.
- ERAS integrity RESOLVED COMPLETE: 1,588,452,459 B, sha256 `b7117bcf…`, exact match.
  Exists only as a verified RAR member (1,971,545,607 B uncompressed, not yet
  extracted); p7zip reports Unsupported Method on RAR5 — decompression proof still
  owed on VM with unrar/7zz.

## What is landed vs what is still workspace-only
- Workspace records: `~/workspace/bannon-decrypt-all.md` +
  `~/workspace/bannon-decrypt-all/` (inventory.md, gap-hunt.md, local-decodes.md,
  cak-unlock.md, community.md, portpack-convert-manifest.json) — staged as docs by
  the land-everything sweep. The port-pack converted clips (996 Bannon clips) land
  via the 544 MB port-pack batch (see the clips coordinator handoff).
- Decoded data itself lives in the bulk dirs (extract-batch 24 GB, big-batch,
  decode-next-batch-scratch, clips-all) — binary/data, routes in the master
  inventory. Nothing decoded goes through the text connector.
- `.cak` files and the 2.24 GB JCW zip NEVER commit to the repo.

## Next step
B1 Aurora run (needs the owner's go-ahead + the source decision). Then B6/B8
decoder work. Keep the record's §5 exact-blocker list current — no vague labels.

## Owner rules that apply
- Free only. No paywalls, no buying, no game piracy. Do NOT add a payment method.
- No Steam-install route unless the owner says so (that means starting over).
- Nothing is "missing" until the already-done source hunt has run — community,
  mods, repos, VM, TerraBox (signed in as fmmg.mars@gmail.com, Premium+),
  TorBox. Record which route each item took.
- "Cracked" means the files have ALREADY been cracked/decoded/extracted so we
  don't do it from scratch — NOT leaked SDKs.
