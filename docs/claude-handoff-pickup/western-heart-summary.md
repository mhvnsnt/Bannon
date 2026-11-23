# Western-heart handoff inventory — `mhvnsnt/western-heart`, main

Read 2026-11-22 by the claude-handoff-pickup lane (10 files from disk; no API
re-download except `docs/agent-handoff/PRODUCERBOT_WORKFLOW.md`, fetched once).
All dates America/New_York unless noted.

**Headline counts**
- Files read: 10 of 10 (HANDOFF.md, CLAUDE.md, HANDOFF-CAPE-JONES-X-WESTERN-HEART.md,
  HOW-TO-CONTINUE.md, PR-STATUS.md, CRITICAL-PATH-STATUS.md,
  WH-100-GAP-INVENTORY-2026-10-30.md, WORKLOG.md, BUILD-LOG.md,
  docs/agent-handoff/PRODUCERBOT_WORKFLOW.md).
- Unfinished items found: ~40 distinct (WH game work dominates).
- Arcade-side: 1 group (7 open PRs that feed the arcade — all awaiting
  merge/review, not work to do). Bannon-side / main-chat (western-heart game):
  everything else.

**Important framing:** western-heart is the MAIN CHAT's home repo (the
chimera fighting game: Tekken 7 base + Tekken 3 legacy + Eastern Mind soul +
wrestling systems). Almost everything in its handoff docs is WH-game work, not
arcade work. The arcade-relevant slice is only the open PRs landing raw
game-file extractions that the arcade consumes (KoC2, Toukon, No Mercy, WMXIX).

## Per-file inventory

### 1. `HANDOFF.md` (updated 2026-11-22 — the current pickup doc)
- **Covers:** what WH is, done / in-progress / blocked, goal, standing rules,
  key paths, open owner decisions, how to pick up.
- **DONE (claimed):** P1B fix merged (9 files, byte-verified, live build
  updated); canon sync #1830 merged 2026-11-22 (Bake folds into Kevin);
  DOA6 animation bank #1831 merged 2026-11-22 (GTAV06 .ifp bank,
  `tools/anim/doa6-ifp-multi.py`); Pantera Tekken 7 clips 185/643 pulled;
  Baek's missing hit found + wired (12 working moves vs old baseline 10, one
  test still red); move-library fix done, all 14 checks green (merge held
  until the page re-reads clean); mocap viewer fix in (live page check still
  pending); releases `doa6-gtainside-ifp-20261122`, `vf5-dural-xps-v1`.
- **IN PROGRESS / UNFINISHED:**
  1. Moveset audit + scramble fix (owner order 2026-11-20, running): 102 of
     645 files scrambled, 94 of them Tekken 7, zero T7 motion files ever
     checked against a solved decode. Fix: check whether all 102 follow the
     same pattern; use already-unscrambled material to unscramble the rest.
     NO FIXES LANDED YET.
  2. Pantera throw regression (owner report 2026-11-19, still open): bent
     backwards, back to opponent, knees bending backwards. Victim now gets
     thrown on camera in the new build, but the real paired throw still never
     plays: throw connects at 1.45 m while the file caps at 1.27. The fix
     that trusts the grab changes throw selection for EVERY fighter — OWNER'S
     CALL. T7 pair disputed (clips may be only the 40-frame grab; throw in
     throw data) — hunt runs, Tekken 3 stays the default. Shoulder/arm
     mapping still needs fixing.
  3. Demonio fix (amended): human form is the Tripo model he uploaded (not
     old T3 Jin); default is unwinged demon, winged Devil only on transform
     with full meter; all 80 Devil moves kept in Devil form, but only 60 of
     80 inputs actually play a Devil move — 20 inputs have no move wired yet.
     The 18 displaced-key T7 Devil records and the transformation GLB
     inventory are still open.
  4. Move-editor orders (2026-11-20, standing): every move gets its real
     animation; hover preview works like WWE 2K26 pulled from the actual
     commercial source; VF and DOA move lists are custom-fighter starting
     points in the game's own inputs; renaming/copying a saved move list
     never overwrites the original.
  5. Live-build sync (standing): every push must update live + testable +
     deployable builds, automatically.
  6. Pantera T7 clips: 458 of 643 rows left for a follow-up lane.
  7. Baek: one test still red (being confirmed from the test log).
  8. Mocap viewer: live page check still pending — "not handed back until it
     is seen playing in a real browser."
  9. Move-library fix: merge held until the page can be re-read clean.
- **BLOCKED:** Pantera paired throw (owner's call); Roster-100 Wave 2
  portrait freshness gate fails CI on placeholder cards and false manifest
  claims — cards must be real, manifests must be true.
- **OPEN OWNER DECISIONS (§6):** Pantera throw-range fix trade-off; canon
  questions (Zen's pronoun; whether Gyou's Paul is permanent; the canon
  doc's contradictory Jin Kazama section — retire or fix; whether Demonio's
  human form plays its own moves or keeps the base kit; whether Bloodline
  Ember is an outfit or a fourth form); PR reviews #1817, #1818, #1820,
  #1814 and #1792 merge (put to him once, plainly); VF/DOA slashed inputs +
  the old move-list screen.
- **Stale note (verified by this lane):** #1792 MERGED 2026-11-22 15:30 UTC —
  the §6 "#1792 merge" item is already resolved.

### 2. `CLAUDE.md` (4.8KB — standing instructions, not a handoff)
- Pipeline law (2026-11-05): OpenKumite v0.1.2 + FE public rules, WWE-style
  moveset templates, first-play camera/debris, Pantera = exact King T7. FE
  embargo until 2026-12-25. Do not touch Muse #1096 / `tools/auto_rig`
  unless Muse asks. Claim work on #866 with MoneyManBusch: prefix.
- Never strand work on local disk (owner rule 2026-10-23): push early and
  often; commit the tool, not just the output; open the PR as soon as the
  first commit exists; merge rules (clean + green checks via Actions API +
  no deletions + nothing frozen; no batch merges).
- Autosave safety net (`.claude/settings.json` → `tools/agent/autosave.sh`)
  and checkpoints (`tools/agent/checkpoint.sh` + `restore.sh`) — session
  survival machinery, no unfinished items.
- Complete Wiring Law (owner 2026-10-23); main protection law (2026-10-23,
  after PR #498); handoff playbook points at
  `docs/handoff/HOW-TO-WORK-LIKE-GROK.md` and `docs/handoff/HANDOFF-2026-10-23.md`
  (NOT downloaded by this lane — note for a follow-up read if needed).
- **Unfinished items: none named** (rules only).

### 3. `docs/HANDOFF-CAPE-JONES-X-WESTERN-HEART.md` (Grok Bot, 2026-10-23)
- **Covers:** tying the Cape Jones 3D show and western-heart together (Cape's
  house = WH stage + show setting; every rigged WH fighter joins the show as
  cast with show animations, WITHOUT touching fight movesets; show anims feed
  WH cutscenes/story/pre-fight).
- **DONE:** cast.json built (34 entries); proof renders of Pantera in Cape's
  living room (rest pose only); TV-PORTAL docs; animation gate
  (`game/js/anim-gate.js`, contexts FIGHT/INTRO_OUTRO/CUTSCENE/SHOW, CI test
  `test/anim-gate.test.mjs`).
- **UNFINISHED (next steps, in order):**
  1. Retarget CMU slots (`anims/show/INDEX.json`) onto the 52-bone WH rig →
     `anims/show/<char>/<slot>.glb` + SOURCES.md; render a moving proof clip
     in cape-jones and view it.
  2. Export the living room to `stages/cape-house/living-room.glb` and add a
     stage-select entry (separate claimed PR; `game/` files are other agents').
  3. Bedroom / exterior / street: no 3D yet — fill from teardown stage kits
     or existing repo assets (owner rule: no hand-tooling).
  4. Bake portal scenes `portal_01..03` and wire into WH story mode.
- **OWNER DECISIONS NEEDED:** which fighter greets Cape first (proof uses
  Pantera); is Cape playable in WH? OK to place characters in the canon
  living room (SCENE-CANON: recliner stays empty until the light-flicker gag)?
- All WH/cape-jones game work — Bannon-side relay.

### 4. `docs/HOW-TO-CONTINUE.md` (2026-10-23 — old, Godot lab-game era)
- **Covers:** how to continue WH work; next steps in order; no-data-loss
  rules; owner laws (Oct 23); teardown-integration lane status; input
  resolver V2; disk offload + merge rule.
- **UNFINISHED (next steps, in order — Godot `lab/game` work):**
  1. Bug 1 grab row + throw state; Bug 2 startup mapping (check King T3 row
     for jab, should be i10).
  2. Input buffer + string windows (Bug 3), then f,f dash / b,b backdash
     (Bug 4).
  3. Launcher → juggle state (Bug 5).
  4. Visual: King KMD seams/head (Bug 6), stage pano (Bug 8), separation
     (Bug 7).
  5. Harness scenarios for crouch/sidestep when implemented; extend
     comparison table.
  6. Teardown inspirations: browser builds / chimera emulator hub are a
     separate track (PS2 titles barely run in browser).
- **BLOCKER (teardown lane):** neither repo has T5/T7/T8/TTT2 menu/UI or move
  extractions (T6 UI is 2 PSP icons, T6 moves still being decrypted, no ISOs
  on the box). Next: extract them (e.g. tekken5/tools/vendor/tim2dump), cite
  in ui_sources.json, rebuild screens keeping old ones as Legacy.
- **Input resolver V2 next:** 107 long-string cases, 34 duplicate-spelling
  conflicts, hold-button (`*`) input, DOA 2/4 slots from the DOA4 decode,
  port to AshLane + Brutal Fist.
- All WH-game work — Bannon-side relay. Dated Oct 23; likely partly
  superseded by a month of work (verify against current WH main before
  acting).

### 5. `docs/PR-STATUS.md` (generated 2026-11-03 — STALE)
- Snapshot: 20 open PRs, 0 ready to merge, 6 failing, 13 conflicted, 7
  drafts. Required checks on main: clobber-guard, deletion-guard, guard,
  instruction-gate.
- Conflicted (13): #1517, #1090 (HELD FOR APPROVAL — DO NOT MERGE), #1073,
  #1072, #1057, #970, #911, #908, #875, #826, #714, #706, #182 (RESEARCH, do
  not merge). Failing (6): #1544, #1527, #1526, #1525, #713, #377 (DO NOT
  MERGE — tool fails rig). Draft clean: #863 (T7 Steam extraction #1).
- **Stale:** current open count is 43 (verified by this lane 2026-11-22).
  #1544, #1517, #863 are NOT in the current open list and NOT in the newest
  100 closed — state unverified (closed earlier, exact disposition not
  checked). The conflicted set (#1090, #1073, #1072, #1057, #970, #911, #908,
  #875, #826, #714, #706, #377, #182) is still open — conflicts presumably
  still standing (mergeability not re-verified by this lane).

### 6. `docs/CRITICAL-PATH-STATUS.md` (worker 52/54, 2026-10-22 — old)
- **Covers:** WH playable-loop audit (menu → select → stage → fight →
  result). P0-1: `show()` throws TypeError on every navigation (duplicate
  `screen-stage` id in `game/index.html`, main @ 2af4328) — 1-line fix
  shipped as worker-52 PR (status of that PR not stated in the doc).
  P0-2 (mainmenu.css unlinked): FIXED by PR #677.
- Worker 54 fight-loop repair: F1 (`hitfx.js` deleted by stale-base clobber
  — restored), F2 (`integration.js` never loaded — script tag added), F3
  (`startMatch` outside try/catch — wrapped). PR open, NOT merged — merge
  freeze in effect (Oct 22).
- P1/yellow: stage-select preview pane absent; versus REMATCH routes through
  stage select; PR #676 conflicts (superseded by worker-52 fix); DOUBLE K.O.
  edge (rules call needed).
- **Disposition:** Oct 22 status; the Nov 22 HANDOFF.md does not mention
  these P0s, suggesting resolved or moot — verify against current WH main
  before acting. All WH-game work — Bannon-side relay.

### 7. `docs/WH-100-GAP-INVENTORY-2026-10-30.md` (Oct 30–31 — WH-100 burn-down)
- Owner order 2026-10-30: get Western Heart working 100% — real fights
  between ALL fighters with working movesets/animations + working in-game
  customization suite. 56,527 moves re-parsed (129 moves-bearing files).
- **FIGHT gaps (open):** F1 — 256 of 781 T7-join moves still unmapped
  (81 T8-only candidates, 90 ambiguous-held, 10 requirement-held, ~78
  other-held); F2 — 31 moves' clips in un-located bank-0x0000 (hunt
  COMPLETE: bank NOT in GRE; prime suspect `pakchunk1_P-WindowsNoEditor.pak`
  18.2 GB, never extracted) — BLOCKED on vault/Steam-Guard step; F3 —
  12,684 of 30,291 `anim_t3` mappings guess-grade (shrinking per provenance
  PR; condition-code decode is un-owned research); F4 — 439 class-3 layer
  rows await Phase 2 replacement (of 7,032 marked); F5 — 453 moves with no
  anim mapping (triage landed PR #1316, zero fills — remainder stands,
  1-S/source-gated); F7 — 13 No Mercy-sourced rows SUSPECT (wrong FileTable
  window; true-window re-extraction owed; ryuji-rock seven gated on owner's
  Dolphin Route 3 call); F8 — 4 orphan strings (chatur ×2 need branch-walk
  proof machinery; pond/ryusan source-pending); F9 — Pantera step-plan REVIEW
  candidates (57) not promoted + 41 step occurrences UNMAPPED; F11 — T7
  format-100 (0x64) clip bodies not convertible (450 byte-exact-located
  clips can't play until rotation convention solved; 0xC8 bodies decoded);
  F12 — hit-reaction coverage 36.5% (17,500 of 47,987 strikes pick their own
  T3 reaction; proven-grade wiring DONE 2026-10-31, 65 PRs #1380–#1456).
- **FIGHT gaps (closed):** F6 throw-identity mismatches SETTLED 2026-10-31
  (84 corrected / 46 consistent / 37 held / 17 owner-gated); F10 TTT2
  integration DONE 2026-10-31 (PR #1317).
- **CUSTOMIZATION gaps:** C1 — anatomy-layer data exists for 1 of 73
  fighters; C2 — parts catalog holes (Def Jam preview-only, T7 skull mask
  only, DOA parts not in catalogs, WWE 2K parts not held); C3 — suite flow
  unfinished (Mixamo Soldier still in flow; PR #1057 open); C4 —
  customized-fighter-in-fight not re-verified on current build; C5 — eye
  library thin (5 files).
- **CORE LOOP gaps:** L1 — load time ~126 s (Oct-25 run); L2 — FREE CAMERA
  overlay overlaps top-right meter; L3 — 2 of 4 Oct-25 missing assets
  resolved, 1 stale (closed), 1 open (= C1); L4 — deployable build currency
  FIXED 2026-10-30.
- **CONTENT gaps (TTT2):** T1 — data001 NTXR per-texture extraction; T2 —
  data028 NUS3BANK per-clip audio; T3 — BXML node-tree decode, data004 MOTA
  full parse, data000 PCTB/MCAM gap + menu-script region, per-character
  model/anim container mapping.
- **Rig audit:** 66 of 247 GLBs audited (1 clean PASS, 3 PASS-after-fix, 39
  FAIL, 19 AUDIT-ERROR, 20 deferred-for-size, 165 not-yet); Baek fix landed
  (PR #1313); next target demonio bloodline-ember (37.875% contamination);
  meshopt decode stage is the named blocker for 17 AUDIT-ERROR rigs.
- **Owner Decision List gates:** star, byou, jin_soul, demonio-winged,
  gyou-spirit-body, charger ×2, street-reign, cainelias, Echo, koreshi
  Phase 2 — untouched until the owner rules.
- All WH-game work — Bannon-side relay.

### 8. `docs/WORKLOG.md` (through 2026-10-24)
- Chronological work log (Oct 19–24): Stream 4 modes & menus, Heart and Mind
  mode, Character Episodes, roster brace-bug fix, teardown integration audit,
  T3 bank generator (+5,879 moves/strings), 17 No Mercy arenas wired as
  stages, attire picker UI, select polish (3D preview restore), customization
  wiring, retarget validator (`tools/auto_rig/anim_check.py`), moveset
  coverage (85 files, 7,294 base moves), worker-49 Bannon universe canon
  package + teardown fighter inventory (T3/T7/T6/TTT2/T8/VF5/DOA4/DOA6/SC2/
  SC6/SF EX2+/SF EX+α/Urban Reign/No Mercy/WMXIX/WWE 2K/Def Jam/Bloody Roar),
  input resolver V2, menu-touch fix, teardown coverage audit (51,234 files:
  27.2% integrated, 31.7% docs-only, 41.0% unreferenced), moveset pattern
  audit (58 rostered: PURE 6, MIX 6, ADDITIVE 41, BUILT 5).
- **Unfinished items named:** attire picker UI follow-ups; Heart/Mind phase-2
  multi-enemy (on T5 teardown); NEEDS-DATA: Birodo (Feng Wei set + file +
  pattern decision), Jotei (jotei.json build + pattern decision), Zen
  (Twelve/Dural/X.COPY), Menajerii/Megami/Pond/Ryusan animation refs +
  slots, Gyou canonical-base decision, Byou/Rave Lei ownership decision,
  Cainelias Kluger decision, Koreshi design-vs-file conflict, Kevin
  disappearance; worker-49 gaps: Bannon kits beyond defaultMoveSet
  unauthored, Buffalo Bill/wizard gang unlocated (owner to say),
  SOMBRA_NEGRA has no roster profile, Bloody Roar not landed,
  DOA4/SF EX2+/Urban Reign/WMXIX identities unmapped; worker-49 PR creation
  deferred on GitHub API rate limit (branch `worker-49/bannon-teardown-inventory`
  + PR body staged locally in `~/workspace/w49-round/` — LOCAL-ONLY,
  verify whether it ever landed).
- All WH-game work — Bannon-side relay. Dated Oct 19–24.

### 9. `docs/BUILD-LOG.md` (through 2026-10-29)
- T7 animation decode work: `tools/anim/t7_anim64.py` (MOTA decode, 1,031
  0x64 clips + 123 0xC8 clips, 150,531 frames, 0 decode errors); bank
  coverage (0x0000 decodable, 0x4000 decodable, 0x8000 GAP — not in tkdata);
  T7 clip-map for King/Pantera (467 of 552 attacks resolve to real clips,
  85%); 0xC8 vs 0x64 pose finding (0x64 clips come out crumpled — per-bone
  reference frame unsolved; ~54° mean error best fit).
- **Unfinished:** T7 23-bone → WH rig bone map, then bake to `wh-anim/1`
  (quaternion + spike filter); wire baked clips into `_attackClipPlan` for
  core-8 fighters; pipeline script (decode → bake → skin-deformation check);
  find the community-documented 0x64 joint frame (TKMovesets /
  BlenderTekkenDirect / modding notes) — no guessed rotations ship; 0x8000
  bank gap (best community-extracted alternative, then T3/VF5 fill).
- All WH-game work — Bannon-side relay.

### 10. `docs/agent-handoff/PRODUCERBOT_WORKFLOW.md` (2026-10-14 — method doc)
- How Producerbot/Grok Bot works: claim first (agent-ops CLAIMS.md), clones
  + disk rules, git/PR/merge rules (PRs via gh CLI; merge only if clean +
  green + deletes nothing), media proof standard, WH UI screen construction,
  roster cards + kitbash. No unfinished work items named — method only.

## Consolidated unfinished work

### (a) ARCADE-SIDE — open PRs that feed the arcade (awaiting merge/review)
These are NOT work to do — they are finished landings waiting on merge or on
Mars's review (per WH HANDOFF §6, reviews of #1817, #1818, #1820, #1814 are
his call):
1. WH #1814 — Land KoC2 raw files (ISOs, extracts, kactusken v0.2),
   `muse/koc2-raw` → main. 89 commits, 81,672 files. OPEN.
2. WH #1770 — Land KoC2 teardown: full extraction (49,214 files),
   `muse/koc2` → main. OPEN.
3. WH #1783 — Toukon Retsuden English: partial patch tools + docs (lane 1),
   `muse/toukon-english` → main. OPEN.
4. WH #1798 — Sweep: No Mercy re-extract leftovers (mat-kings DB, AKI bake,
   full-ROM pass), `muse/sweep-nomercy-uvpw` → main. OPEN.
5. WH #1817 — VM sweep: WWE WrestleMania XIX (disc, extraction, w7, tools),
   `muse/vm-sweep-wmxix-2026-11-21` → main. OPEN.
6. WH #1818 — VM sweep: TNA Impact PS2 (3.5GB rar, split),
   `muse/vm-sweep-tna-2026-11-21` → main. OPEN.
7. WH #1772 / #1773 / #1775 / #1777 / #1778 — WMXIX CAW meshes (1,141 OBJs),
   WMXIX textures (9,410 PNGs), YANM keyframe decode + YOBJ v2 bind pose,
   W7 WMXIX follow-up (99 specials), J_Hips Part B root-motion decode.
   OPEN (5 PRs).
- Note: the merge sweep (Bannon side, ordered 2026-11-22 ~10:05) covers
  Bannon PRs; whether it covers western-heart PRs is NOT stated — the
  parent should confirm with the Bannon side / main chat.

### (b) BANNON-SIDE / MAIN-CHAT — western-heart game work
Everything in §1–§9 above except (a): the scramble fix (102 files, 0 landed),
Pantera throw regression + owner's throw-range call, Demonio fix (20 Devil
inputs unwired + 18 displaced-key records + GLB inventory), Pantera T7 clips
458/643 remaining, move-editor orders, live-build sync, Wave 2 portrait gate,
Cape Jones show-animation next steps (4) + owner decisions (2), HOW-TO-CONTINUE
bug queue (Bugs 1–8) + T5/T7/T8/TTT2 extraction blocker + input-resolver V2
follow-ups, WH-100 gaps (F1–F5, F7–F9, F11, F12 partial; C1–C5; L1–L2; T1–T3;
rig audit 165 GLBs unaudited), WORKLOG needs-data list, BUILD-LOG 0x64 joint
frame + bake pipeline + 0x8000 gap, and the 13 conflicted + 6 failing WH PRs
in PR-STATUS.md (state as of Nov 3 — re-verify before acting).

## Contradictions / stale notes
- WH HANDOFF.md §6 lists "#1792 merge" as an open owner item, but #1792
  MERGED 2026-11-22 15:30 UTC (verified by this lane via the closed-PR list).
- PR-STATUS.md (Nov 3) says 20 open PRs; the live count is 43.
- CRITICAL-PATH-STATUS.md (Oct 22) P0-1/P0-2 and worker-54 F1–F3: the Nov 22
  HANDOFF.md does not mention them — likely resolved or moot; verify against
  current WH main before acting.
- HOW-TO-CONTINUE.md and WORKLOG.md are Oct 19–24 era; the WH-100 inventory
  is Oct 30–31. All predate a month of WH work — treat their next-steps as
  leads to verify, not current truth.
