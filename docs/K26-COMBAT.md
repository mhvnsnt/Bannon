# K26 COMBAT — 2K26 combat wiring (2026-11-22, working-game program lane (a))

Combat plays like WWE 2K26: the 97 AnimIT 2K26 clips landed so far (PR #231)
are baked to STUDIO clips and wired into strikes, grapples, reversals and
hurt reactions, and the four known blockers that made real-rules
strikes/grapples fail are fixed.

**Scope note (Mars, 2026-11-22 ~08:50): 97 is the landed-so-far count, NOT
the total.** The real bank is 8,321 mapped, 1,952 convertible from files in
hand, 169 decoded, 97 landed. This lane converts the 97 first to prove they
play in-browser; the full conversion run is owed by the full-pull lane. Never
present 97 as the total.

## What shipped

### The clips (data PR)

- **150 baked clips** under `assets/moves/clips/` (`.jgz` only — the JSON is
  59.95 MB, the `.jgz` 9.20 MB; the engine tries `.jgz` first):
  - 97 full clips, `K26_<MOTION>_<ROLE>_<HASH8>`
  - 48 grapple segments, `K26_<MOTION>_<ROLE>_LIFT|DLV_<HASH8>` — each paired
    grapple split at the receiver's apex frame (FK max hips height). The
    segment suffix goes BEFORE the hash.
  - 5 windowed strikes, `K26_<MOTION>_<ROLE>_<HASH8>_WIN` — the strike is a
    ~1 s window inside a longer capture; the full clip would play at 3-7x
    over the attack window.
- **Roles** (`assets/moves/2k26/k26-clip-roles.json`): per-clip motion_id,
  role (ATK/VIC/REV/ENT), use, FK hips metrics, pair links, recovered FNV
  clip names, strike windows/contacts. Roles from world-space FK; the
  recovered clip name's side (a=attacker, b=receiver) is authoritative where
  they conflict (11752 b091, 11704 b091 — both B-sides that stay upright).
- **Baker** (`tools/retarget/bake_k26_direct.cjs`) + **direct converter**
  (`tools/retarget/k26-direct.js` v1.1.0) + **verifiers**
  (`verify_k26_direct.cjs`, `verify_k26_direct.py`) + **skeleton**
  (`tools/retarget/skeleton_ref_26.json`, 166 joints).
- **Manifest** (`assets/moves/2k26/k26-baked-manifest.json`) — the source of
  truth for clip names. `clips_available.json` + `clip_conventions.json`
  merged (1,464 → 1,614 names; 685 → 835 decided conventions, all ABSOLUTE).

### Verification (before any browser test)

- Node FK verifier: **150/150 PASS, worst key error 0.06 cm** (body +
  markers), worst mid-key interpolation deviation 20.97 cm (1 clip above
  20 cm, 116/145 ≤ 10 cm at bake 5; bake 6 same worst).
- Independent Python cross-check (numpy matrix FK): **25/25 PASS** (all 5
  _WIN strikes, the paired kick reversal + victim, powerbomb native phases,
  10 LIFT/DLV segments, the entrance, the kneeling clothesline) — worst
  0.06 cm.

### The engine (engine PR)

`tools/retarget/bricks/BANNON_K26_COMBAT.js` (canonical source) +
`tools/retarget/inject_k26_combat.py` (injects into BOTH engine files, 12
anchor-count-guarded edits + the watchdog brick at EOF):

- **10 grapple positions**: POWERBOMB (the game's own native phase clips:
  a080 lift / a001 carry / a002 deliver), CHOKESLAM (50199), VERTICAL_SUPLEX
  (4022), BACK_SUPLEX (15409) re-bound to the 2K26 clips; POWERBOMB_3 (50005),
  POWERBOMB_16 (11753a000), CHOKESLAM_2 (50378), CHOKESLAM_4 (50552),
  SUPLEX_11 (11752a000), DOUBLE_CHOKESLAM (1294, 1v1 binding — the second
  victim clip needs a 2-victim system). 2K26 is the base: a K26 binding
  overrides any mocap a brick put on a position (the generic
  WRESTLING_CHOKESLAM, an AKI substitute) — but never the player's own saved
  equip in localStorage BANNON_GRAPPLES. SNATCH stays procedural.
- **5 strike pins** (the eye-checked strikes only), by NAME and by
  LIMB+TRAJECTORY — because the clip IS the motion: any move with the same
  limb + trajectory gets the same 2K26 clip. (LEFT HOOK, HOOK) → the
  left-hook clip for SCORPIO HOOK, BODY HOOK, GAZELLE HOOK, CHECK HOOK and
  LIVER SHOT alike; (RIGHT CROSS, OVERHAND) → the overhand for OVERHAND
  BOMB and HAMMERFIST (ground moves excluded); (ELBOW, HOOK) → the back
  elbow for LEAD ELBOW. The chop stays name-only ('Knife-Edge Chop' —
  there is no CHOP limb, and it is right-handed, so a limb match would
  steal LEAD BACKFIST); the sliding clothesline pins to the derived
  running name 'RUNNING SCORPIO LARIAT' (+ 'RUNNING LARIAT', the
  RUN_RENAME target). Pinned in the resolver AND in
  `combat_clip_map.json` (score 99, exact — 15 entries, 133 total), with
  exact contact phases set in `__authoredHits` at resolve time, keyed by
  the move's actual name (0.5667 / 0.5667 / 0.5 / 0.5 / 0.1778). The 6
  CUT strikes (mid kick, left straight, uppercut, running forearm, right
  elbow, kick to supine head) have NO binding.
- **Reversals**: motion-40 (punch) + motion-825 (kick) REV clips play on the
  defender when `__tryReversal` succeeds; the paired 825 victim clip plays
  on the attacker. Ground reversals (23-27) are baked but unbound.
- **Hurt reactions**: clothesline victims only (5 paired VIC clips), armed
  from the per-frame ticker when a K26 clothesline lands. Other K26 strikes
  have no paired receivers — procedural `poseHurt` stands.
- **`wireClips2K26()` is finally called** — the retarget brick filled the
  seam but nothing ever called it, so `toBannonClip` still returned
  `{ok:false, reason:'retarget-pending'}` at runtime. The call goes through
  `BANNON_RETARGET.wireClips2K26` (the retarget brick is an IIFE, so the
  function is not on `window` — the bare call silently misses).
- **BANNON_WARM** prefetches the 150-clip K26 pool at match start.

### The four blockers (all base-engine bugs, fixed)

1. **BANNON_REACH shoulder regex** (one line): the pattern required names to
   end in shoulder/arm + L/R with no underscore, so `J_Shoulder_L/R` never
   matched — punch scale clamped to the 0.78 floor on EVERY 2K26 character.
   Now allows an optional `[_- ]` before the side.
2. **VULNERABLE + pin 3-count** (follow-up #4, ported from the
   v2-playtest-fixes lane, PR #241): VULNERABLE drops idle/walk (the CPU
   rolled up a man just standing there); a pin 3-count declares the winner
   via the guarded 1600 ms delayed path.
3. **Submission tapout declares the winner** (same guarded pattern — a
   tapout zeroed hp without ending the match).
4. **AI reversal roll once per attack** (follow-up #5, ported): the 90 ms
   real-time interval rolled ~25x per attack at 1fps (~95% reversal).
5. **Crossing-based hit registration**: the `p in [0.42,0.58]` window was
   skipped outright at ~2fps. Hits now fire when the phase interval
   [prevP, p] crosses the contact (multi-hit contacts too).
6. **Victim LIFT sync**: the victim's LIFT phase came from `grabTimer`
   (includes the ~0.5 s stage-1 hold) — now from the attacker's `stateTime`,
   which resets on the stage transition. The two halves of a paired capture
   are time-aligned.
7. **Grapple watchdog + downed-fighter safety** (ported from PR #241):
   6 s wall-clock per grapple stage (auto-deliver / break apart), 8 s
   wall-clock in non-ragdoll `down` with hp left → getup. KO'd stay down.
8. **Limb/traj default for library moves** (run 4b): the JSON library's
   moves carry no limb/traj, and `startAttack` crashed on
   `move.limb.includes('KICK')` AFTER setting the attack state — so
   `poseAttack` then threw every frame until HEAL quarantined
   `updateProcedural`, poisoning the finisher + pin. `startAttack` now
   defaults the fields on the move object itself (covers `poseAttack` +
   `registerHit`, which read the same object); `poseAttack` gets a
   belt-and-braces local guard.

## Deliberately NOT in v1

- No `BANNON_MOCAP` registration for K26 clips (the victim-pitch path
  `sampleUpY(clip, 0.40+0.60*ph)` assumes a full capture with apex at ~40%;
  segments would pitch wrong). The procedural victim pitch stands.
- No root-motion-to-physics (hips translation is baked; the engine still owns
  fighter position).
- No ground reversals (need a ground-attack hook — `__tryReversal` refuses
  downed defenders).
- No 2K26 get-up clips (none clean in the set).
- No 'CLOTHESLINE' (standing) pin — the 11706 kneeling clothesline is
  unverified as a strike vs a standing opponent; 'RUNNING LARIAT' is the
  derived running move.
- 1294's second victim, the 11753a091/b091 + 11752a091/b091 pairs (baked,
  unbound — the a091/b091 set-down variant keeps the receiver on his feet).

## Playtest evidence

VM Playwright, mobile 412×915, 2x CPU throttle, 375 KB/s, 100 ms latency —
LOCOMOTIVE (P1) vs BANNON (P2), both real 2K26 GLBs. STING is not on the
roster, so it is not the test pair.

- **Run 2 (2026-11-22 ~14:5x EST, 843 s, ff2adb6a-based build, revision-1
  brick):** EYE-CHECK PASS — all 8 clips (5 strikes, powerbomb lift +
  deliver, kick reversal) played on the real Locomotive GLB; the
  left-hook frame shows the correct arm extended toward the opponent, no
  explosion, no T-pose (the AnimIT axis-remap eye-check). POOL 150/150
  resident. GRAPPLE_TABLE all 10 positions K26. Natural grab connects.
  Button strikes landed (FIRE JAB 91 dmg, LEO CROSS 188 dmg). Finisher
  fired (THE DERAILMENT, grapple path, 245.5 dmg). **Pin 3-count declared
  the winner** ("referee: THREE!!! PINNED!" + `declareWinner(BANNON)`).
  0 pageErrors, 0 throws. The 5 pinned strikes did NOT fire — their v1
  pins targeted move names that don't exist anywhere (see below).
- **Run 3 (2026-11-22 ~16:0x EST, killed at 647 s, e1bf3fac-based build,
  revision-2 brick):** EYE-CHECK PASS again, POOL 147/150 at the probe,
  forced POWERBOMB reached stage 1. Then the page crashed at 647 s.
  **All strikes whiffed — cause: `Fighter.prototype.update` got
  HEAL-quarantined** (the SELF-HEAL banner is visible in the run-3 eye
  screenshots; run 2 has no banner). HEAL quarantines a hot-path method
  after 8 throws in 2 s and the wrapper then returns immediately, so the
  fighters freeze mid-attack and no hit phase is ever reached. This is the
  latent intermittent Rapier defect the freeze-fix lane documented (it
  fired in 3 earlier runs at ~78–125 s with ZERO worldJoint calls — the
  worldJoint hypothesis is dead), NOT a K26 defect: the brick never
  touches Rapier or `Fighter.update`, and run 2 stayed clean for 843 s.
  The harness now probes `HEAL.status()`/`HEAL.events` before the strike
  and finisher phases and restores `update` once if it fired.
  Run 3 also found: the forced grab only HOLDS (stage 1 never
  auto-delivers — the deliver needs `execGrappleMove`, which drives
  LIFT → CARRY → `grappleDeliver` on real-time setTimeouts); the library
  moves are reachable only via `window.BANNON_MOVE_LIBRARY`
  (`allMoves()` is IIFE-private, `window.DATA` is a later data dump).
- **Run 4 (2026-11-22 ~17:1x EST, killed at ~450 s):** aborted — the VM
  ran out of RAM (397 MB available, load 43: another lane's browser
  session + the FitGirl unpack running concurrently). Screenshots timed
  out. No verdict; re-run when the VM is quiet.
- **Run 4b (2026-11-22 ~17:3x EST, 1002 s, e1bf3fac-based build,
  revision-2 brick):** GRAPPLE_K26 PASS — the forced POWERBOMB delivered
  (P1 `deliver`, P2 `grabbed`) via `execGrappleMove`, the first K26
  grapple deliver verified in-browser. STRIKES 2/5 with K26 clips:
  SCORPIO HOOK 181.5 dmg (`K26_40_ATK_5D92D846_WIN`), LEAD ELBOW 184.6
  dmg (`K26_133_ATK_A4ABFD99_WIN`) — the limb/traj pins work. OVERHAND
  BOMB whiffed (no registerHit; under diagnosis — post-strike
  diagnostics added to the harness). Knife-Edge Chop + RUNNING SCORPIO
  LARIAT crashed `startAttack` (library moves have no `limb` — see
  blocker 8) and quarantined `updateProcedural`, which then broke the
  finisher (grapple started, never delivered) and the pin (cover never
  held). HEAL clean before the strikes (fps 1.2). The pin failure is
  NOT the watchdog — the downed-safety only fires on state `down`, and
  P1 was `pinnedDown`.
- **Run 5 (2026-11-22 ~18:0x EST, 1067 s, e1bf3fac-based build,
  revision-2 brick + limb fix):** STRIKES 3/5 with K26 clips: SCORPIO
  HOOK 141.5 dmg, OVERHAND BOMB 221.7 dmg, LEAD ELBOW 173.7 dmg.
  FINISHER PASS (THE DERAILMENT, grapple path, 218.3 dmg, P2 falling).
  HEAL clean throughout (no quarantine — the limb fix prevented the
  run-4b poison chain). The chop fired cleanly from the library and its
  pin resolved correctly (`K26_4662` in the post-strike diag) but
  whiffed — its fist only reaches 42.3 cm at contact vs the 0.46 gap
  (range, not wiring). The lariat whiffed at 0.75 with no root motion
  in v1 (the sliding clip plays in place). The overhand + lariat showed
  a STALE `_k26LastClip` (previous strike's clip) — the pin's
  `_hasManualEquip` gate, a grapple-position check misapplied to
  strikes, skipped the pin (the combat-map pin still played the right
  clip, so the strikes landed). Fixed in brick revision 3: the gate is
  removed from `pinResolver` (the grapple bindings carry their own
  manual-equip exception; a strike equip is a capture choice and the
  2K26 capture is the base). GRAPPLE_K26 failed on a harness flake (the
  grab tap missed outright — retry added). PIN failed on harness
  sequencing (P1 recovered from stagger before P2, still stumbling from
  the finisher, could roll him up — re-assert loop added).
- **Run 6 (2026-11-22 ~18:58–20:33 EST, e1bf3fac-based build,
  revision-3 brick + per-move gaps):** EYE PASS (all 8 clips, 4th run
  running), GRAPPLE POWERBOMB deliver PASS (2nd confirmation),
  STRIKES 3/5 (hook 182.6, overhand 241.9, elbow 175.6 dmg), HEAL clean
  pre-strikes (fps 0.8). The overhand STILL showed a stale
  `_k26LastClip` (hook clip) with the rev-3 gate removed — the pin
  question is now a run-7 probe item (brick rev 4 + direct-resolver
  probe), not a rev-3 regression. The chop whiffed AGAIN — its 0.40
  per-move gap never took effect: `closeRange` caps at 20 touchDrag
  iterations, and under the VM's load (62 at the time) each iteration
  took ~22 s, so after 447 s the gap had GREW to 0.74 (fist reach
  42.3 cm). Fix: tight gaps now use direct `x`/`z` placement
  (`placeAtGap`, proven by the grapple reposition). The run DIED at
  4971 s: the lariat's closeRange crawled 57 minutes, then the page
  crashed (OOM under load 62, 11 other users) — finisher + pin never
  ran. Environmental, not a K26 defect. **Do not launch a run under
  load > 5.**
- **Run 7 (2026-11-22 ~20:45–21:00 EST, 876 s, e1bf3fac-based build,
  revision-4 brick + pin probe + direct placement):** EYE PASS (all 8
  clips, 5th run), GRAPPLE POWERBOMB deliver PASS (3rd confirmation),
  FINISHER PASS (THE DERAILMENT, grapple, 228.6 dmg), **PIN DECLARE
  PASS** (winner declared), HEAL clean throughout, fps 2.15,
  pageErrors 0, throws 0. **PIN-PROBE: 5/5** — direct
  `__resolveMoveClip` calls return the correct K26 clip for every
  pinned move, flags all true (rev-4 propagation works; the re-wrap
  theory is DEAD). STRIKES 2/5 landed: elbow 185.4 dmg (K26 clip,
  moveClip correct); hook WHIFFED on a REVERSAL (Bannon reversed it —
  `reversalsPlayed: 1`, the REV clip played); chop WHIFFED at 0.44
  (fist reaches 0.423 — placement landed 0.04 long; pin fired,
  moveClip K26_4662 correct); overhand LANDED 230.2 dmg but
  `_k26LastClip` STILL stale + moveClip null (the pin never ran during
  its attack — see blocker 10); lariat WHIFFED at 0.42 (physics
  stand-off — bodies can't hold a 0.30 gap; moveClip "Climbing A
  Rope", pinsFired frozen — its attack never reaches the resolver).
- **Tapout:** pattern-verified, trigger-unverified — the declare path is
  the identical guarded path the pin proves in-browser, and the branch is
  confirmed present in the served page, but the submission minigame could
  not be driven end-to-end (no exposed submission starter).
- **No real WWE 2K26 gameplay footage exists in the workspace** — the
  video proof compares the in-browser clips against the Toxin lane's
  Blender renders of the same source clips (engine fidelity), and says so
  plainly where no real-footage comparison exists.
