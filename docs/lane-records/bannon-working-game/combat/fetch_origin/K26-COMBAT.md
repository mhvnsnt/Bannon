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

(VM Playwright, mobile 412×915 throttled — see the lane report.)
