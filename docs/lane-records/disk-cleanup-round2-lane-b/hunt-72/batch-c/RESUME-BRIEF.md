# RESUME BRIEF — Batch C, roster originals (10)

**Checkpoint (verbatim next step):** "All 10 builds + wiring + renders + PR —
blocked on the execution-risk flag (repo access). Needs the parent/user
decision the flag notice calls for, then a cleared successor lane."
(From `REPORT.md`, § Still owed, item 1.)

## Disk state (counted by this lane, 2026-11-21 ~19:46 EST)

- This workdir (`~/workspace/bannon-hunt-72/batch-c/`): 2 files — `REPORT.md`
  + this brief. No downloads, no GLBs, no renders. Nothing to clean up.
- KoC2 bank `~/workspace/creator-koc2-renders/glb/`: 155 GLBs, **no
  nakota.glb** (re-checked twice).
- Batch A `~/workspace/bannon-pull-batch-a/glb/`: 2 GLBs
  (`agent_canuck_gedo_koc2.glb`, `cold_frost_hase_koc2.glb`), **no
  nakota.glb**.
- Prior Batch C attempt left nothing (workdir was empty at session start).

## DONE — forbidden to redo

1. Book research for all 10 (full text of Books 1–7 + cast file + manifest +
   canon docs). Verdicts in `REPORT.md`: Cierra / Nexus Prime / Brisk CJ /
   Blue P6 have ZERO book presence; Cassian has role material but NO physical
   description (only attire note: white suit, Book 5:566); Marquis / Karma /
   Solaris / Red Cloud / MDickie entries documented with verbatim quotes.
   Do NOT re-search the books; do NOT invent descriptions.
2. Nakota exact KoC2 entry (romanized roster index 14; name table @ 324;
   teamdata.csv:376; not in the 155 manifest or the 209 moveset roster).
3. Web-upgrade head check via GitHub API: `2765971d` at ~19:44 EST — but the
   base is moving, so RE-CHECK at branch time.
4. PR #268 technique + converter recipe locations identified (see below).

## Next steps (in order)

1. **Get the flag cleared first.** The 19:19 execution-risk flag blocks all
   repo work (`~/workspace/bannon-upgrade` clone). Do not branch, commit,
   load donor GLBs, or run the converter until the parent/user clears it.
   If it cannot be cleared, the builds cannot proceed from this VM.
2. **Re-check the web-upgrade head via API**, then cut `muse/hunt72-originals`
   from the CURRENT head.
3. **Hand Nakota to the KoC2 lane** (or run it yourself if you own the
   pipeline): rosterdb lookup for face_id/body_file/costume_file via
   `tools/rosterdb.py` + ELF tables, then `download_mdl.py` +
   `assemble_all.py` in `~/workspace/creator-koc2-renders/`. CAUTION: the
   rosterdb id is NOT the name-table index (324) and NOT the romanized-list
   index (14). Verify proportions on wiring (KoC2 head fix is in).
4. **Build the 9 donor/palette/blend models** (fixed converter only — repo
   `tools/` + PR #264; recipes `~/workspace/joemashups-convert-wave3h/REPORT.md`;
   PR #268 blend technique in `~/workspace/bannon-body-morphs/`):
   MARQUIS←BANNON · KARMA←QUEEN_TYNESHIA · SOLARIS_JUSTICE←BANNON palette ·
   MDICKIE_LEGEND←MDICKIE · CIERRA←QUEEN_TYNESHIA/KELLY_KELLY ·
   NEXUS_PRIME←STONE_CORE · BRISK_CJ←RICOCHET · BLUE_P6←STICK_UP ·
   CASSIAN_THORNE←AJ_STYLES/RICOCHET. Label the 5 no-description builds
   best-guess pending Mars's look direction. Do NOT assume Tripo3D.
5. **Gates incl. A7 (skin-complete); posed renders for every model,
   look-checked before landing.** No renders exist yet.
6. **Gitleaks before push. NO-SPARSE-COMMIT** (verify tree vs branch tree
   SHA; never `git add -A`). No force-push/rebase of pushed work. Verify
   every blob on origin. PR vs `muse/web-upgrade`.

## Open questions for Mars (unchanged)

- Look direction for Cierra, Nexus Prime, Brisk CJ, Blue P6 (+ final Cassian).
- Marquis ideal version: Tripo3D from his own likeness (his call; access pending).
- 481 names all confirmed ~19:19 — the Nakota→Red Cloud link is canon now.
