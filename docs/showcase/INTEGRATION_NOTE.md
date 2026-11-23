# INTEGRATION NOTE — BANNON_SHOWCASE_MATCH (TOXIN vs LOCOMOTIVE)

**For the parent (showcase-match lane, 04f592c9). Read this before touching
anything. Status: UNTESTED design-phase code — integrate + test only after
Mars gives the go-ahead.**

## 0. What you are integrating

| File (this workdir) | Purpose |
|---|---|
| `bannon_showcase_match.js` | The brick. 705 lines, sha256 `f567964d8f8e48ca956aa3f031e29be46c43007a1d9dc0666741254505468444`. Parses clean (`node --check` — syntax parse only, no execution). **Never run in-game.** |
| `MATCH_DESIGN.md` | The full design (fighters, engine state machine, the finish bug + fix, arena, physics, movesets, dependency map, degradation table, 12-step verification checklist). |
| `INTEGRATION_NOTE.md` | This file. |

## 1. LANDING METHOD — check first, then rebuild or hand-splice

**CORRECTED by the parent lane 2026-11-21 ~18:35 — the "2,751 lines"
claim below was WRONG.** The canon manifest note's "src 2,920 lines
behind dist / fresh build deletes 2,751 lines" is stale (or a mega-line
counting artifact). Byte-verified at HEAD `87b5a42a`: dist 5,522,150 B,
src 5,510,966 B, delta 11,184 B = modules (canon 9,338 + editor 1,871 =
11,209 B) minus the 24-byte marker — matches to within 1 byte. The dist
IS the src with the two modules inlined, nothing more.

Procedure at integration: run `node scripts/build_web.cjs --check`
FIRST. If it reports up-to-date (or the only diff is the new modules),
rebuild normally. If `--check` shows a deletion, fall back to the
PR #252 pattern: a **byte-exact hand-splice** of the module into
`BANNON_v150.html` at the marker position, verified **+N/−0**, with the
module file + manifest entry on the src side.

- `BANNON_v150.src.html` keeps the `<!--@BANNON_MODULES@-->` marker
  unexpanded (verified: the src snapshot has the marker 1× and no
  inlined modules; the dist has the marker 0× with modules inlined at
  that position, `BANNON_EDITOR` first).
- **Master manifest order for the five showcase bricks** (parent's
  decision — all five are independent IIFEs with no shared wraps, so
  order is not load-bearing): [2] `perf_boot.js`, [3] `perf_match.js`,
  [4] `perf_frame.js`, [5] `facepaint.js`, [6]
  `bannon_showcase_match.js`. This brick is modules[6].

## 2. Landing order (do these in this order)

1. **Re-check the base.** Re-read `muse/web-upgrade` HEAD + the merge
   coordinator's progress. At design start HEAD was `87b5a42a`
   (post-#222); it had ALREADY moved to `25eb65fb` (merged #239) by
   ~18:25, and it will have moved again by integration time. Re-verify
   the splice anchor (step 4) against the CURRENT head — do not splice
   blind onto a moved base.
2. **Dependency merges first (where possible).** The brick is
   dependency-tolerant (§8 of the design), but the SHOWCASE wants:
   PR #269 (Locomotive — dirty, coordinator resolving), PR #260 (ring kit),
   PR #266 (crowd), PR #273 / movement reconcile, PR #278 (moveset
   ordering data). **NONE of #269/#260/#266/#273 are on web-upgrade at
   design time — treat ring + arena geometry as not-yet-landed.** The
   first integration run will use the engine-default ring/crowd unless
   #260/#266 merge first; sequence the VIDEO CAPTURE after those merges.
   The brick lands fine without them (it degrades + records gaps), but
   `play()` REFUSES without the two model rows — so #269 (or the
   Locomotive perfection PR) is the one hard gate for a real showcase run.
3. **Sibling bricks.** Face-paint (`../facepaint/`) and perf (`../perf/`)
   are independent modules by sibling children. They land in the same
   PR in manifest order — [2] `perf_boot.js`, [3] `perf_match.js`, [4]
   `perf_frame.js`, [5] `facepaint.js` (parent's decision, §1). Splice
   each in manifest order, one at a time, verifying +N/−0 after each
   (or rebuild once with all five, if `--check` is clean).
4. **Splice this module into the DIST** (`BANNON_v150.html` on the work
   branch) — only if `--check` says not to rebuild (§1): insert the
   ENTIRE contents of `bannon_showcase_match.js` verbatim, immediately
   AFTER the inlined `BANNON_FACEPAINT` block (last of the five new
   modules, modules[6]) and BEFORE whatever follows it (at design time:
   the `BANNON_RULES` region follows the inlined modules). The inlined
   order must match manifest order: `BANNON_EDITOR` →
   `BANNON_CANON_MODEL_ALIAS` → `BANNON_PERF_BOOT` → `BANNON_PERF_MATCH`
   → `BANNON_PERF_FRAME` → `BANNON_FACEPAINT` →
   `BANNON_SHOWCASE_MATCH`.
5. **Add the src-side files** (via the Git Data API from verified tree
   SHAs — NEVER commit from the sparse clone; repo NO-SPARSE-COMMIT law):
   - `src/modules/bannon_showcase_match.js` (byte-identical to the
     spliced copy — same sha256).
   - `src/modules/manifest.json` — append the entry in §3 as modules[6]
     (after the four sibling bricks, §1).
6. **Verify the splice** (all three, before any test):
   - `diff` of `BANNON_v150.html` before/after is **+705/−0** (or +705
     plus whatever the sibling splices add — zero deletions, zero
     modifications to existing lines).
   - The spliced bytes are identical to `src/modules/
     bannon_showcase_match.js` (extract + sha256 — must equal
     `f567964d…684444`).
   - No other file in the PR changed except the intended ones
     (anti-clobber laws: read the diff stat; every deletion must be
     intended — this landing deletes NOTHING).
7. **Push branch + PR vs `muse/web-upgrade`** via the Git Data API.
   Branch + PR only, no merges. (Reminder: `gh api`'s `-f content=@file`
   does NOT expand `@file` for the blobs API — base64 the content
   explicitly and pass `"encoding": "base64"`.)

## 3. Manifest entry (modules[6] — append AFTER facepaint.js)

```json
{
  "name": "BANNON_SHOWCASE_MATCH",
  "file": "bannon_showcase_match.js",
  "originalSpan": "NEW MODULE (showcase match: TOXIN vs LOCOMOTIVE) — no pre-extraction span. Spliced at <!--@BANNON_MODULES@--> after BANNON_CANON_MODEL_ALIAS; defines window.BANNON_SHOWCASE_MATCH at load and wraps BANNON_PINS._fall / window._v77StartSubmission at play() time (both defined before/after the splice point respectively — the wraps install lazily so load order cannot break them).",
  "lines": 705,
  "dependsOn": [],
  "dependents": [],
  "extractionCommit": "n/a — new module, not an extraction",
  "states": {
    "SOURCE_SAFE": "yes — a self-contained IIFE; wraps 2 engine functions by delegation (original first) and reads gameState/fighters via the MATCHRULES new-Function pattern. No model rows moved or copied, no GLB paths, no invented move names, no on-screen text during play.",
    "DEPENDENCY_SAFE": "yes — every engine access is guarded (typeof checks, try/catch). Missing ring/crowd/moveset parts degrade to engine defaults and are reported in status(); a missing model row refuses to start (fail closed). Hooks install at play() time, not load time.",
    "BUILD_SAFE": "yes — byte-verified at HEAD 87b5a42a (dist 5,522,150 B vs src 5,510,966 B; delta 11,184 B = the two inlined modules minus the marker): the dist IS the src with the modules inlined, so a fresh build regenerates it. Run `node scripts/build_web.cjs --check` first at integration; hand-splice (+705/-0, module bytes identical to this file) is the fallback if --check shows a deletion.",
    "BEHAVIOR_VERIFIED": "no — UNTESTED. Syntax parse only (node --check). No in-game run yet — queued for the post-go-ahead integration (see the 12-step checklist in MATCH_DESIGN.md §10).",
    "DEVICE_VERIFIED": "no — needs a real device run"
  },
  "moduleSourceSha256": "f567964d8f8e48ca956aa3f031e29be46c43007a1d9dc0666741254505468444"
}
```

## 4. What to verify FIRST once the go-ahead lands

In this order (full checklist: `MATCH_DESIGN.md` §10):

1. **Splice integrity** — §2 step 6 (diff +N/−0, sha256 match). If this
   fails, stop — do not test a bad splice.
2. **Boot clean** — deploy to the v3 slot, load on phone conditions:
   no console errors from the module, main menu shows the
   `SHOWCASE · TOXIN vs LOCOMOTIVE` button, `BANNON_SHOWCASE_MATCH.
   status()` answers in the console.
3. **Preflight** — `BANNON_SHOWCASE_MATCH.preflight()` returns real rows
   for TOXIN + LOCOMOTIVE. If LOCOMOTIVE has no row, #269 (or the
   perfection PR) hasn't landed — the showcase is not ready; say so.
4. **Entrances (check #1)** — launch from the menu button. Confirm BOTH
   men walk the ramp with pyro/tron, NOTHING announces during entrances,
   and the bell rings when both men are in the ring. If Locomotive walks
   in silence, retry with `play({playP2Entrance:true})` and report which
   behavior is correct — do not bake in a guess.
5. **The pin finish (the bug being fixed)** — pin at low hp; confirm the
   3-count ENDS the match (`'X TAKES IT'` → `'X WINS'` → winner menu).
   A pin that doesn't end the match = failed integration.
6. **The submission finish** — tapout ends the match the same way, with
   `method:'SUBMISSION'` on the `'bannon:showcase-result'` event.
7. **Escapes don't declare** — kicked-out pin / escaped submission: the
   match continues, no finish recorded.
8. **Demo capture** — `?showcase=toxin-locomotive&demo=1`: AI vs AI runs
   to a REAL finish. Record the time-to-finish; if it never finishes,
   report the AI finish-attempt gap (do not script a finish).

## 5. Known risks / open items (do not silently resolve these)

- **NO SOUND — the match video will be silent.** Gap audit (~18:20):
  no audio samples are wired in the game (27.36 GB audio, 0 samples).
  Expect a silent capture. This brick builds no sound system; if the
  video needs audio, that is a parent decision (sound lane or
  post-production), not a match-brick feature.
- **2K26 moves can't play yet** (0 playable clips — AnimIT 166-vs-175
  mapping unresolved, Toxin lane owns it). PR #278 landed ordering
  data only (registry NOT edited, no slots pinned, neither fighter in
  the index/priority files). Until the mapping + registry wiring land,
  the showcase plays on the engine's current clips. Do not let a
  capture be presented as "2K26 moves" before then.

- **P2 entrance** (§3.1 of the design): `startFight()` plays P1's entrance
  only; whether the walkout covers P2 is UNVERIFIED. Observe, then decide.
- **AI submission initiation** was not verified in this read — the demo
  capture (step 8 above) is the test.
- **Ring-assembly lane may replace the ring API.** The brick calls
  `BANNON_RING_2K.setMode/setApron` only if present. If the lane lands a
  different interface, the brick needs a one-line call update — check the
  lane's interface before the video capture, don't assume.
- **Near-fall run-ins:** the engine fires `BANNON_INTERFERENCE.maybe(
  'NEAR_FALL', ...)` at the 2-count. The brick sets
  `BANNON_BROADCAST.runInChance(0)` for the match, but whether that gates
  the interference hook itself was NOT verified — watch for a run-in
  during the capture and report it if one fires.
- **The `'X — K.O.'` guard:** the brick lifts the loser to hp 1 before
  declaring so `endRound` reads `'X TAKES IT'`. If a future engine change
  makes `endRound` read the method from elsewhere, this becomes dead
  weight, not a bug — but re-check the lower-third text on every
  integration run.
- **Manifest order:** this brick is modules[2]. If the face-paint or perf
  siblings land FIRST, they take modules[2] and this brick takes modules[3]
  — the splice order in the dist MUST match the manifest order. Re-check
  at integration time; do not assume this note's numbering survived.
