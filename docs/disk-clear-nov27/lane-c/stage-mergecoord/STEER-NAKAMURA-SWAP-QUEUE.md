# STEER — QUEUED PUSH: Nakamura/RAJA NOAH swap (2026-11-22 ~12:50)

Dropped as a file because subagent.send is down (backend DB pool timeouts).
Parent will also retry the send when the pool recovers.

Swap lane d12987a2 DONE ~12:48. Build v4 shipped + verified (gate 12/12):
~/workspace/bannon-nakamura-noah-swap/era/raja_ascendant_era_koc2.glb (6.2 MB).
Push kit ready: splice_swap.py + verify_swap.py + PR_BODY.md in
~/workspace/bannon-nakamura-noah-swap/.

It CANNOT push yet — it edits the entry #342 creates, so it bases on the head
AFTER #342 merges, AND it needs the landing lane's NOAH PR
(raja_ascendant_default.glb) in the repo first.

When both land: re-fetch at the post-#342 head, run splice_swap.py +
verify_swap.py, push the era GLB via blob API (6.2 MB raw, ~8.3 MB escaped —
over the ~3.5 MB snapshot limit; follow the era lane's push_blobs.jsonl
pattern), snapshot-push the rest, create the PR vs muse/web-upgrade with
PR_BODY.md.

Notes:
- Swap lane checked ~12:45: GitHub secondary rate limit CLEARED (core
  3,837/5,000). Head has moved to 7ff916fd.
- Disclosed finding: gen.alt_entries only iterates ring1/entrance1/ring2/
  entrance2, so ring3 attires (RAJA's KoC2 2004, NAKAMURA's KoC2 Era 2004)
  won't appear in CHAR_ALT_MODELS (quick alts switcher) — they ARE in
  model_sources + library + customize. Generator extension is a toolchain
  follow-up, not part of this push.
