# Agent checklist — the short working list (Bannon)

Run through this before you say anything is done. The full rules are in
`AGENTS.md` and `docs/handoffs/agent-rules.md`; this is the pocket version.

- [ ] **Verify before you claim.** Before saying something isn't there /
  doesn't exist / is missing / is blocked, run the search yourself
  (`find`/`grep` on the workspace, and the VM record where it applies). A lane
  report is a lead, not proof. If you didn't run the search, say "I haven't
  checked" — never "it isn't there."
- [ ] **Go get it.** Hunt already-done sources first — community mods and
  extracted files, free asset libraries, other games' real geometry — and come
  back with FILES, not a report about why they can't be had. A blocker is
  named only after the hunt fails, with the exact file, where it lives, what
  opens it, the exact unlock step.
- [ ] **Show the work.** Renders, video, the playable link
  (http://132.145.194.139/bannon/BANNON_v150.html). Done means the owner can
  open the link and SEE it and play it. Never report workspace-only work as
  done.
- [ ] **Prove small first.** Fix what is actually broken, keep what is already
  right, never send a broken cut. Side-by-side vs the concept (same pose, same
  framing) + movement test + scene test, own-eyes, for every rig.
- [ ] **Never show a stand-in as finished.** A placeholder is labelled a
  placeholder. If the real thing isn't in hand, the job is to go get the real
  thing, not to hand-tool a cheap copy. The 2K26 bar is the floor, not the
  ceiling.
- [ ] **Never redo work from scratch.** Small correction, not a rebuild. Keep
  the already-fixed hands. Never delete, revert, or rebuild when a fix fixes
  it.
- [ ] **2K26 first.** The real 2K26 animation for the move comes first, the
  industry-standard way 2K26 does it. Only then do the owner's
  physics/mechanics layer on top.
- [ ] **Merge little and often.** Branch → PR → merge into main, never push to
  main, no force, add-only. Verify the merge with a read-back. See
  `docs/handoffs/workflow-rules.md`.
- [ ] **Talk like the show is made.** Animation + director/production talk
  mixed with wrestling + theater talk. Code talk is the minority, in plain
  words. Never ask the owner to decide something he cannot see or has no
  words for — show him the thing.
- [ ] **No faked progress.** No "done / PASS / verified" without proof: a PR
  link, test output, frames you actually viewed.
