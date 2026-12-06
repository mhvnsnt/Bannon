# Canon Merge Audit — Titan-class mistakes

> **SCOPE NOTE — Ruling 2026-12-05 (Mars): game canon diverges from book
> canon, and the extra characters stay. That ruling does NOT change this
> document.** This audit is about a different question: two real people
> folded into ONE character (a wiring mistake), not whether a character is
> in the books. The three pending splits below (Aerialist, Algorithm,
> Melissa Kennedy) are still open for Mars's call; the Titan / Donny Jr.
> splits he already ruled stand. Nothing else in this file changed in the
> 2026-12-05 reframe — see `RULING-2026-12-05.md` and the reframed
> `SUMMARY.md`.

**Ordered by Mars, 2026-11-21 ~17:25** ("what other characters did you make a mistake like that with" — after ruling Abyss + Khali must be their own characters, not Titan attires).
**Auditor:** report-only lane. Nothing was changed. Mars rules on each suspect.
**Date:** 2026-11-21 ~18:00 EST.

## Method

Checked: the 481 canon list (`CANON_NAMES_SUGGESTIONS.md`), `BOOK_MATCHES.md`,
`HUNT_LIST.md` + `HUNT_LIST_PHASE2.md`, the roster completeness audit (PR #232),
every wave roster-meta (2, 3b, 3c, 3d, 3e, 3f, 3g, 3h, 3i), and every
`model_sources.json` copy in the workspace (9 copies, up to 77 characters).
Systematic checks run:
- duplicate `canon_name` across keys (two roster entries, one canon character);
- bio scan for "dual / shares the character / two real-person models / FLAGGED";
- GLB-stem scan per character key (two different real people's model files under
  one key);
- every "X / Y Archetype" line in the hunt lists + book matches;
- the 481 list's entry headers (no entry names two people);
- the moveset registry (`moveset_sources.json`, base + PR #275 merged).

**Definition used:** a Titan-class mistake = two real people folded into one
canon character — either as attires/models under one key (Titan's case) or as
separate roster entries sharing one `canon_name` (the Aerialist/Algorithm/
Melissa pattern). One real person split across two characters (Foley, Hawk/
Secretary of Defense) is the reverse pattern and is NOT a mistake by this
definition. A book character whose *concept* blends two archetypes but whose
*models* are all generated (Tripo/AshLanev2) is NOT a fold — there is nothing
to split.

## The pattern (why it happened)

The duals were a deliberate design, not an accident. Wave 3e's roster-meta
states it: "Stephanie McMahon + Chyna share ONE book character (Melissa
Kennedy, dual archetype) but keep separate roster entries when Chyna lands,
like Ricochet/Ospreay share The Aerialist — the dual lives in canon_name +
the bios, not in a merged entry." The book itself names dual archetypes
("X / Y Archetype") for five characters. The wave lanes knew it was
questionable — the Aerialist and Algorithm bios both carry "FLAGGED for Mars:
one canon character, two real-person models." Titan was the exception to the
pattern: 3b merged both men into ONE entry (TITAN key) instead of separate
entries sharing a canon name. Mars has now ruled on two of the five book
duals (Donny Jr. ~07:20, Titan ~17:25) — both SPLIT.

---

## CONFIRMED — wired folds, need Mars's ruling

### 1. The Aerialist — Ricochet + Will Ospreay (STRONGEST suspect, same as Titan)

- **Wired fold:** Key `RICOCHET`, canon_name "The Aerialist". Ricochet's PWG
  model (wave 2, PR #215, j_m_s 2K25 mod) + Will Ospreay ×4 models merged in
  by wave 3b (FKR 2K19 mod: default, white & purple, 2 entrance jackets).
  The 3b merge note says to re-run on the merged tree to append — the intended
  final state is ONE character with 5 models from two real men.
- **Moveset fold:** one `the_aerialist` key in the registry — Ricochet half
  only (charId 822, 221/358 slots, proven by fingerprint); Ospreay half owed
  (no moveset in any held game).
- **Book support:** YES, explicit. Book 6 Pt 2 line 1492: "'The Aerialist'
  (Will Ospreay / Ricochet Archetype)." Line 1504: "The Aerialist is
  untouchable. He uses the ladder like a trampoline."
- **Who decided it:** the hunt list (HUNT_LIST.md #32, "dual archetype") +
  wave 2 + wave 3b, following the book. Wave 2 FLAGGED it for Mars in the bio.
  Mars has NOT ruled.
- **Complication if split:** unlike Titan, The Aerialist has NO pre-existing
  own model (no AshLanev2/Tripo Aerialist). Splitting both men out leaves the
  book character model-less until one is made/found. Alternative: one half
  stays as The Aerialist's model and the other splits out (both halves claim
  default in the hunt list — Ospreay 2016–19 NJPW = DEFAULT (Ospreay half),
  Ricochet 2010s PWG = DEFAULT (Ricochet half)).
- **Recommendation:** SPLIT, same as Titan. Ricochet and Ospreay each get
  their own character (canon names TBD — Mars's call). Mars to decide what
  happens to The Aerialist itself (model-less until built, or one half stays).

### 2. The Algorithm — Logan Paul + Austin Theory

- **Wired fold:** TWO keys (`LOGAN_PAUL`, `AUSTIN_THEORY`), BOTH with
  canon_name "The Algorithm" — the only duplicate canon_name in ANY
  model_sources copy (verified across all 9 copies). One JOEMASHUPS Vision
  GLB each (2K26 mods).
- **Moveset fold:** none yet — neither man has a moveset wired (no
  algorithm/logan/theory keys in base or merged registry).
- **Book support:** MIXED — weaker than Titan. Book 6 line 535: "The
  Algorithm (Logan Paul / Austin Theory Archetype)." BUT the manifest says
  Logan Paul ONLY (HUNT_LIST.md: "Manifest says Logan Paul only; Book 6
  says..."). The dual rests on one Book 6 line against the manifest.
- **Who decided it:** lanes following the Book 6 line. The AUSTIN_THEORY bio
  carries "FLAGGED for Mars: one canon character, two real-person models."
  Mars has NOT ruled.
- **Recommendation:** SPLIT. Logan Paul stays as The Algorithm (per the
  manifest); Austin Theory gets his own character (canon name TBD — Mars's
  call). Cleanest split of the three — no movesets to untangle, manifest
  agrees.

### 3. Melissa Kennedy — Chyna + Stephanie McMahon

- **Wired fold (across two branches):** Key `CHYNA` → canon "Melissa
  Kennedy" (wave 3b branch; DivaDash 2K26 'Chyna Summerslam 2000' — "the
  Chyna half's PLACEHOLDER default"). Key `STEPHANIE_MCMAHON` → canon
  "Melissa Kennedy" (wave 3e branch; Stephanie RAW 2002 + WM16 2018).
  When both branches merge, Melissa has the same duplicate-canon situation
  as The Algorithm.
- **Moveset side ALREADY SPLIT:** the merged registry keys Chyna's moveset
  under `chyna` with the note "Chyna is her OWN character (Mars,
  2026-11-21); she is not a Melissa Kennedy attire. Melissa is the Stephanie
  + Chyna body-morph blend, a separate matter." Stephanie has NO moveset
  wired yet. So the model side contradicts the moveset side and Mars's
  Chyna ruling.
- **Book support:** YES, explicit. Manifest: "Chyna / Stephanie Archetype."
  Books 5 (Pt 1 + Pt 2), 6 Pt 2.
- **Who decided it:** the hunt list (HUNT_LIST.md #18, "dual archetype") +
  waves 3b + 3e, following the book/manifest.
- **Mars's rulings so far (in tension):** (a) Melissa IS the Stephanie+Chyna
  body-morph blend (PR #268 — blend at 0.5 is her default, 9/9 renders
  pass); (b) Chyna is her OWN character. If Chyna is separate, the blend's
  Chyna half is a donor, not a character — and Melissa's identity needs
  re-deciding.
- **Recommendation:** split Chyna's MODEL out as her own character (canon
  name TBD — Mars's call; the moveset side already did this). Mars to rule
  whether Melissa stays as Stephanie-only or as the blend (PR #268's tech).

---

## ALREADY RESOLVED — were duals, Mars ruled (no action)

### 4. Donny Jr. — Ric Flair + The Miz — SPLIT by Mars 2026-11-21 ~07:20

- Book: Book 6 Pt 2 line 424: "Donny Jr. (Ric Flair / Miz Archetype)."
- Mars ruled: "Ric Flair IS Donny Jr., full name Donald Slump Junior"
  (recorded in the 3d roster-meta + THE_MIZ bio). Wiring confirms:
  `RIC_FLAIR` → canon Donny Jr.; `THE_MIZ` standalone (canon null, name
  TBD, new character in The Saint's group). The 3c roster-meta still shows
  the old dual (ric_flair + the_miz both → Donny Jr.) — STALE, superseded
  by the Miz re-wire (commit 391d1a26). No action needed.
- (Miz default ruling 2026-11-21 ~17:20: '09 is the default, '26 a later
  attire — separate matter, already recorded.)

### 5. The Titan — Abyss + Great Khali — SPLIT by Mars 2026-11-21 ~17:25

- Book: Book 6 Pt 2 lines 2288–2289: "(He is the Abyss / Great Khali
  Archetype. A monster from the deep)." Titan IS Crevice (rebrand, line
  2251).
- Mars ruled: SPLIT — Abyss + Khali get their own characters; Titan keeps
  its pre-3b models. Split lane running (~/workspace/bannon-titan-split/).
  This is the reference case for this audit.

---

## PLANNED, NOT WIRED — no fold in the game yet (Mars's ruling pending)

### 6. Mangle / Terry Funk — Funk as a Mangle attire (PROPOSED, not done)

- BOOK_MATCHES.md correction #1: "Mangle → Terry Funk is WRONG. Mangle IS
  Jack Slade (Cactus Jack) in a mask — NOT a separate character. The Terry
  Funk hunt for Mangle as a separate character is invalid; Funk is a Mangle
  ATTIRE for Slade, Mars's call (the Funk model is still wanted — the hunt
  continues, the wiring changes)."
- The 3d lane did it RIGHT: `TERRY_FUNK` wired as his own entry (canon
  null, real name), with the bio "Funk is the proposed Mangle ATTIRE for
  Slade and Mars's ruling is PENDING — until he rules, Funk stays his own
  entry and is NOT merged into Slade." Mangle himself has no models in hand
  (Foley personas live in the missing Tier 4 CAKs), so no fold exists.
- **Recommendation:** keep Funk separate (his own character) per the Titan
  precedent — do not fold a real man in as another character's attire.
  Mars to rule.

### 7. El Toro de Oro — Batista / Beast Mortos (book dual, no Mortos model)

- Book: Book 6 Pt 2 line 418: "El Toro de Oro (Batista / Beast Mortos
  Archetype)." Book 5 Pt 2 line 1257: "(Batista/Beast Mortos style)."
- Only the Batista side has a model (Batista body + bull head GLB, "not in
  roster" — El Toro is not a roster character in any model_sources copy).
  NO Beast Mortos model exists anywhere: checked pwm-free, joemashups-pull,
  and a workspace-wide grep — "Mortos" appears ONLY in the hunt lists,
  BOOK_MATCHES, resweep notes, and the book texts themselves.
- **Recommendation:** no fold possible today. If a Beast Mortos model is
  ever found, rule BEFORE folding it in — per Titan, Mortos should be his
  own character. (Note: the phase-2 plan says "Batista mods as attires" for
  El Toro's era expansion — Batista-only, no Mortos.)

### 8. Captain Unity / Andy Warhol — Warhol as a "distinct form" of Unity

- BOOK_MATCHES re-sweep: Warhol is "a distinct FORM of Captain Unity (D-Lo
  Brown, #205), but Warhol is a new real person needing a model as a
  distinct form. Model source: Tripo3D / custom build only — no game has
  Warhol. (Blocked on Mars's Tripo3D call.)"
- No model exists, no wiring. Planned fold, blocked.
- **Recommendation:** flag for Mars — per Titan, Warhol should be his own
  character rather than a form of Unity, if/when a model is made.

### 9. Yorkshire Grit / Auguste Rodin (The Thinker) — Rodin as a "distinct form" of Grit

- BOOK_MATCHES re-sweep: "The Thinker → Auguste Rodin (artist). Book 4 (1)
  line 2526: 'New Name: The Thinker (Rodin / Brutalist Statue).' ... A
  distinct FORM of Yorkshire Grit (Bruiser Brody, #10), but Rodin is a new
  real person needing a model as a distinct form. Model source: Tripo3D /
  custom build only. (Blocked on Mars's Tripo3D call.)"
- No model exists, no wiring. Planned fold, blocked.
- **Recommendation:** flag for Mars — same as Warhol.

---

## CHECKED, NOT FOLDS

- **Cain Elias (New Jack/Undertaker hybrid).** Book 2 Ch. 28: "The
  Executioner (New Jack/Undertaker Hybrid)." Ch. 31 unmasking: "My name...
  is Cain Elias." The book itself makes him ONE person who is a hybrid.
  His models are ALL generated (western-heart Tripo attires + AshLanev2
  gear) — no Undertaker or New Jack real-person model is wired. The hybrid
  is conceptual only. No action — unless Mars wants real Undertaker/New
  Jack models for Cain, which would then raise the question.
- **Pablo / The Minotaur.** Mars's OWN author note (Book 4 (1) line 1794):
  "a mix of goldust, velveteen dream type gimmick and personality, with the
  natal chart of Pablo Picasso and Numerology of Pablo Picasso but on the
  frame of a man like Vader or abyss." Hunt list is explicit: "NOT a
  Goldust/Velveteen Dream hunt... 'maybe' draft flavor, not a basis."
  Models are AshLanev2 only. NOT a fold.
- **Hawk / Secretary of Defense.** Same person (Bradshaw = JBL) as TWO book
  characters; "One JBL mod serves both characters." Reverse pattern (one
  person → two characters), like Foley. Not a fold.
- **Foley personas.** One person → four characters (Foley, Cactus Jack →
  Jack Slade, Mankind → Mangle, Dude Love → Guy Hate). Reverse pattern.
  Not a fold.
- **The Giant (two characters).** Big Cash's descriptor "The Giant / Kevin
  Nash Archetype" vs the Andre spirit construct "The Giant (Andre
  Archetype)" — explicitly noted "so nobody merges them." Not a fold.
  (Andre's natural home is The Giant per the phase-2 re-home note.)
- **Two Saints.** "NEVER merge them" — the Shooters' Saint (CM Punk) vs the
  Archive Saint (religious gimmick, no real-person basis). Already guarded.
- **The Butcher.** Uncertain (Abdullah the Butcher vs Jack Slade himself vs
  Curtis Bowe); no wiring; Mars to rule whether it's a separate character
  at all. Not a fold.
- **The Vandal / Hogan, Celtic Fury / Sheamus, Zenith / Misawa.** Echo-only
  (sound, dialogue, finisher), uncertain, no wiring. Not folds.
- **Iron Tusk → Road Warrior Hawk.** Inferred 1:1, pending Mars's confirm.
  Animal is already The Animal. Not a fold.
- **Kiko Tanaka.** Muta mod + Tripo Kiko models — same person (Muta IS
  Kiko's basis). GLB stems kiko/muta are one person, two sources. Not a
  fold.
- **481 canon list.** 1:1 by construction — 481 unique suggested names, no
  entry names two people (verified: no " / " or " and " in any entry
  header). The "deliberate groupings" (Panther masks, Muta hood family,
  Stacys, Chaps pair, Eagle pair, Sasaki bamboo trio, Khan pair, demon set,
  version/variant pairs) are groupings, not merges — each entry is its own
  character.
- **Waves 3f / 3h / 3i.** No duals in their roster-metas. 3i's eight new
  characters have NO canon mapping yet (Mars's call only). Clean.
- **All other "X / Y Archetype" book lines** are (title / person) pairs,
  not two people: "The Bad Guy / Razor Ramon" (Scott Hall), "The Giant /
  Kevin Nash", "The Warden / Cactus Jack", "The Genetic Anomaly / Steiner",
  "The Ghost / Chris Benoit", "The Voodoo King / Boogeyman", "The
  Showstopper / HBK", "Vampire Lord / Gangrel", "The Visionary / Kanye",
  "The Dealer / Pusha T", "Legion of Doom / Road Warrior" (a team, split
  1:1 across Animal + Iron Tusk/Hawk).

## Counts

- Book-named dual archetypes (two real people): **5** — Titan, Donny Jr.,
  Aerialist, Algorithm, Melissa (+ El Toro as a 6th if Beast Mortos counts;
  + Cain as a 7th if the hybrid counts — see above).
- Mars has ruled SPLIT on **2 of 5** (Donny Jr., Titan).
- Wired folds still awaiting Mars's ruling: **3** (Aerialist, Algorithm,
  Melissa).
- Planned folds, not wired: **4** (Funk→Mangle, Mortos→El Toro,
  Warhol→Unity, Rodin→Grit).
- Total Titan-class mistakes found in wiring: **3 live** (plus Titan itself,
  already being fixed).

## What Mars needs to rule on (in order)

1. **The Aerialist** — split Ricochet + Ospreay into their own characters?
   And what happens to The Aerialist (no own model — model-less, or one
   half stays)?
2. **The Algorithm** — split Logan Paul (stays as The Algorithm per the
   manifest) + Austin Theory (own character)?
3. **Melissa Kennedy** — split Chyna's model out as her own character
   (moveset side already did)? And is Melissa Stephanie-only or still the
   blend?
4. **Terry Funk** — own character, or a Mangle attire for Slade?
5. **Warhol / Rodin** — own characters, or forms of Unity / Grit (when
   models are made)?
6. **Beast Mortos** — own character if a model is ever found (El Toro stays
   Batista-only)?

## Sources

- `~/workspace/bannon-roster-completeness/docs/CANON_NAMES_SUGGESTIONS.md`
  (481 entries, v2) + `BOOK_MATCHES.md`
- `~/workspace/bannon-canon-hunt/HUNT_LIST.md` (935 lines) +
  `~/workspace/bannon-canon-hunt2/HUNT_LIST_PHASE2.md` (804 lines)
- `~/workspace/bannon-roster-completeness/` (ROSTER_GAP_481.md,
  ROSTER_GAP_LIST.md, WIRING_AUDIT.md)
- Wave roster-metas: `joemashups-convert-wave{2,3b,3d,3e,3f,3h}/
  roster-meta-*.json`, `joemashups-convert-wave3d/roster-meta-wave3c.json`,
  `bannon-nxt-hunt/roster-meta-wave3i.json`
- `model_sources.json` copies (9): bannon-upgrade, bannon-wave3{ d,e,f,g,h},
  bannon-miz-rewire (+ gl-old/gl-new), bannon-gta-convert/tmp/repo,
  bannon-gap-audit/scratch, joemashups-convert-wave3b/repo
- `~/workspace/bannon-wave3b-characters/merged_moveset_sources.json` +
  `base_moveset_sources.json` (moveset registry)
- Book texts (wave3d/3e/3f copies): Book 5 Pt 2 line 1257, Book 6 Pt 2
  lines 418, 1492, 2251, 2288–2289; Book 6 line 535 (Algorithm)
