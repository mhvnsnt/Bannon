# Wiring Audit — newly-modeled characters (waves 2/3a/3c + PR #198/215/216)

**Date:** 2026-11-21 (snapshot ~09:05 EST) · **Rule audited against:** Mars's NEW-MODEL COMPLETE WIRING (2026-11-21 ~07:33) — every character that gets a real model must be FULLY in: in the repo + in the game, real model as default/first, procedural moved to the back as legacy (never shown by default), rigged, with a moveset, editable, and verified showing/fighting/playing in the game.

**Snapshots:** PR #198 `5a4c89fe` · PR #215 `4e0a5ff6` · PR #216 `8aab82c9` · PR #221 `1f72319f` for AJ Styles / Karl Anderson / Ric Flair + `391d1a26` for The Miz / Donny Jr. (Miz re-wire, 2026-11-21 ~08:44 — the re-wire changed model_sources only; the HTML wiring for The Miz is unchanged) · PR #222 `a2414301` (Sting rigged, 2026-11-21 ~08:53 — the other 3a characters were audited at `6de75a66` and are unchanged by the rig commit). Every check below was verified IN THE BRANCH (dist == src on every branch audited).

## Verdict up front

**Repo-side wiring is strong; the canon connection is broken.** All 34 characters have a real model as their default, a full library row set, a model_sources entry, a rigged GLB (175–715 joints), the procedural model last in the attire list, and universal editability. **But only ONE character — Grave — is fully wired end to end.** The other 33 are wired under their MODEL keys (SCOTT_HALL, RANDY_ORTON, CM_PUNK…), while the canon characters the player picks (Vato, Drake Vane, The Saint…) have no link to those models and still show procedural. The select screen lists BOTH — Vato (procedural) and Scott Hall (real model) as two separate entries. See Finding 1.

| Check | Pass | Notes |
|---|---:|---|
| Defaults row (real model default) | 34/34 | Sting gained his at `a2414301` (havoc89 default, 2026-11-21 ~08:53). |
| Library rows (all GLBs listed) | 34/34 | Added-vs-base URL diffs match the wave reports exactly; 0 URLs removed. |
| model_sources entry | 34/34 | Including Sting (4 attires since the rig commit). |
| GLB rigged (joints > 0, re-derived from the branch GLBs) | 34/34 | 175–715 joints; all 7 Sting GLBs re-derived at 175 joints after the rig commit (were 0). |
| Moveset (canon-name key in the 127-set registry) | 10/34 | +1 partial (Donny Jr. under RONALD_SLUMP_JR). 23 have no moveset. |
| Procedural last (attire-list mechanism) | 34/34 | `altsFor` returns Default GLB → GLB alts → MDickie base → Procedural last, on every branch. BUT see Finding 10: the live build renders the procedural ON TOP of the real model (Mars's 08:30 playtest) — a render bug, separate from the list order. |
| Editable (creation system covers the model) | 34/34 | Mechanism is universal: CAW + moveset studio list all ROSTER_ALL characters; the model picker iterates MODEL_LIBRARY; `assignCharModel` binds any model to any character key. |
| Canon character resolves to the model in-game | 1/34 | Only Grave (canon key == model key). See Finding 1. |
| In-game verified (shows/fights/plays) | 0/34 | QUEUED — see "In-game follow-up" below. Blocked on the playtest-and-fix lane + a v3 deploy. |

## Per-character table

Joints = `skins[].joints` counted from the default GLB's JSON chunk on the branch (Range fetch, not the full file). Moveset = registry key in `roster_movesets.json`. Proc-last / Editable are mechanism checks (same mechanism for all — see the findings).

| Model key | PR | Canon name | Default | Lib rows | MS attires | Rigged | Moveset | Proc-last | Editable | Verdict |
|---|---|---|---|---|---|---|---|---|---|---|
| AUSTIN_THEORY | #198 | The Algorithm | YES | 1 | 1 | 175 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| BIG_E | #198 | Goliath | YES | 2 | 2 | 175 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| BRON_BREAKKER | #198 | Breaker (proposal) | YES | 2 | 2 | 175 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| CM_PUNK | #198 | The Saint | YES | 2 | 2 | 273 joints | YES (THE_SAINT) | PASS | PASS | MODEL-KEY PASS / CANON FAIL (Finding 1) |
| EDGE | #198 | Razor | YES | 1 | 1 | 344 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| EL_GRANDE_AMERICANO | #198 | El Dorado (proposal) | YES | 1 | 1 | 175 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| FINN_BALOR | #198 | Finn Mac | YES | 1 | 1 | 177 joints | YES (FINN_MAC) | PASS | PASS | MODEL-KEY PASS / CANON FAIL (Finding 1) |
| ISHOWSPEED | #198 | Speed (proposal) | YES | 1 | 1 | 306 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| JOHN_CENA | #198 | The Marine | YES | 1 | 1 | 175 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| KELLY_KELLY | #198 | Blondie (proposal) | YES | 1 | 1 | 509 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| KENDAL_GREY | #198 | Grey (proposal) | YES | 2 | 2 | 330 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| LOGAN_PAUL | #198 | The Algorithm | YES | 1 | 1 | 315 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| NIC_NEMETH | #198 | Showoff (proposal) | YES | 1 | 1 | 302 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| PAC | #198 | The Bastard | YES | 3 | 3 | 287 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| RANDY_ORTON | #198 | Drake Vane | YES | 5 | 4 | 209 joints | YES (DRAKE_VANE) | PASS | PASS | MODEL-KEY PASS / CANON FAIL (Finding 1) |
| ROMAN_REIGNS | #198 | High Chief (proposal) | YES | 2 | 2 | 363 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| RUSEV | #198 | Bulgar (proposal) | YES | 1 | 1 | 175 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| TEST | #198 | The Exam | YES | 1 | 1 | 261 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| TORRIE_WILSON | #198 | Dawn (proposal) | YES | 1 | 1 | 715 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| BOOGEYMAN | #215 | Papa Bones | YES | 1 | 1 | 291 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| RICOCHET | #215 | The Aerialist (Ricochet half) | YES | 1 | 1 | 209 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| SCOTT_HALL | #215 | Vato | YES | 7 | 4 | 335 joints | YES (VATO) | PASS | PASS | MODEL-KEY PASS / CANON FAIL (Finding 1) |
| GRAVE | #216 | Grave | YES | 2 | 2 | 591 joints | YES (GRAVE) | PASS | PASS | FULL PASS (only one) |
| AJ_STYLES | #221 | The Phenom | YES | 1 | 1 | 525 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| KARL_ANDERSON | #221 | Gunner | YES | 1 | 1 | 199 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| RIC_FLAIR | #221 | Donny Jr. | YES | 3 | 3 | 219 joints | PARTIAL (RONALD_SLUMP_JR key) | PASS | PASS | MODEL-KEY PASS / CANON FAIL (Finding 1) |
| THE_MIZ | #221 | Donny Jr. (Miz half — RE-WIRE PENDING) | YES | 1 | 1 | 226 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| CACTUS_JACK | #222 | Jack Slade | YES | 2 | 2 | 570 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |
| CHRIS_JERICHO | #222 | Judas Messiah | YES | 1 | 1 | 209 joints | YES (JUDAS_MESSIAH) | PASS | PASS | MODEL-KEY PASS / CANON FAIL (Finding 1) |
| KEVIN_NASH | #222 | Big Cash | YES | 1 | 1 | 355 joints | YES (BIG_CASH) | PASS | PASS | MODEL-KEY PASS / CANON FAIL (Finding 1) |
| SCOTT_STEINER | #222 | Aaron Reiner | YES | 1 | 1 | 210 joints | YES (AARON_REINER) | PASS | PASS | MODEL-KEY PASS / CANON FAIL (Finding 1) |
| STING | #222 | Toxin (RIGGED 2026-11-21 ~08:53, commit a2414301) | YES | 7 | 4 | 175 joints | YES (TOXIN) | PASS | PASS | MODEL-KEY PASS / CANON FAIL (Finding 1) |
| THE_ROCK | #222 | The Boulder | YES | 1 | 1 | 231 joints | YES (THE_BOULDER) | PASS | PASS | MODEL-KEY PASS / CANON FAIL (Finding 1) |
| TITUS_ONEIL | #222 | "Big Dawg" Titus | YES | 1 | 1 | 199 joints | NO | PASS | PASS | MODEL-KEY PASS, NO MOVESET / CANON FAIL |

## Findings

### 1. THE CANON/MODEL KEY SPLIT — the canon characters do not get their models (CRITICAL)

The engine has two key spaces that never meet:

- **Model keys** (`SCOTT_HALL`, `RANDY_ORTON`, `CM_PUNK`…) own everything model-side: `CHAR_MODEL_DEFAULTS`, `CHAR_ALT_MODELS`, `MODEL_LIBRARY`, and `model_sources.json` are all keyed by model key.
- **Canon keys** (`VATO`, `DRAKE_VANE`, `THE_SAINT`…) own everything character-side: the moveset registry, `CHAR_META` (procedural params), factions, and the `_addChar` roster entries are all keyed by canon key.
- The model lookup is `charModelFor(ck)` (integration.html ~18184): it looks up `CHAR_MODEL_DEFAULTS[ck]` where `ck` comes from the fighter's name (`charModelKey` uppercases `f.opts.name`). A fighter named Vato looks up `VATO` — no row. A fighter named Scott Hall looks up `SCOTT_HALL` — hit.
- **No canon→model mapping exists anywhere** in the HTML, model_sources, or the registries (verified: 0 of the 20 canon keys checked appear in `CHAR_MODEL_DEFAULTS`; only GRAVE appears, because its canon key IS its model key).
- Worse, the model_sources backfill (integration.html ~66900) adds every model key as its OWN roster entry — so the select screen lists both Vato (procedural) and Scott Hall (real model) as separate playable characters. The player picks Vato and gets procedural; the real model sits under a different name.
- **Fix:** a canon→model alias (e.g. `CHAR_MODEL_DEFAULTS[VATO] = CHAR_MODEL_DEFAULTS[SCOTT_HALL]`, or a `CANON_MODEL_ALIAS` table consulted by `charModelFor` + `altsFor`), plus a select-screen dedup so the canon entry is the one the player picks. This is the single highest-value fix in this audit — without it, none of the 33 wave models reach the characters Mars named.

### 2. v2 does NOT include waves 3a/3c (integration predates them)

The integration branch (`d47ebc26`, built ~03:27 EST) contains PR #198 + #215 + #216 but NOT PR #221/#222 — none of the 3a/3c keys (AJ Styles, Karl Anderson, Ric Flair, The Miz, Cactus Jack, Jericho, Nash, Steiner, Sting, Rock, Titus) are in its defaults, library, or model_sources. The live v2 deploy therefore lacks 11 of the 34 audited characters. In-game verification of 3a/3c needs a v3 deploy or an integration refresh. (Integration also has 4 duplicate library URLs — BANNON/VIPER/BRUTUS under two names each — pre-existing merge duplication, not wave-caused.)

### 3. Moveset gap: 23 of 34 have no moveset

Only 10 have a moveset under their canon-name key (The Saint, Finn Mac, Drake Vane, Vato, Grave, Judas Messiah, Big Cash, Aaron Reiner, Toxin, The Boulder). Donny Jr. has one under the mismatched key RONALD_SLUMP_JR. The other 23 — including John Cena, Roman Reigns, Edge, AJ Styles, Ric Flair (under DONNY_JR), Karl Anderson, Cactus Jack, and Titus — have none. Nuance: a character without a registry set still fights with 4 generic archetype moves (the `_addChar` / backfill fallback), so they are playable, not moveless — but they do not fight like themselves. The 209-moveset program (arcade side) is the source for new sets; 8 in-flight characters are not in the 127 at all.

### 4. The 4-slot cap vs "every version is an attire"

model_sources attires are capped at 4 slots (ring1/ring2/entrance1/entrance2). Randy Orton has 5 GLBs, Scott Hall 7, Sting 7 — the extras live in MODEL_LIBRARY only, not as attires. Mars's rule is that EVERY version stays as a different attire. Whether library-only counts as an attire is a design decision for Mars/parent — the audit records the cap, it does not rule on it.

### 5. GRAVE naming inconsistency

The only fully-wired character's default is named "GANGREL · Default" and its GLBs live under `assets/models/2k20/gangrel/` — the character is Grave. Cosmetic, but the name the player sees should be Grave.

### 6. Nine unapproved proposal names (PR #198)

El Dorado, Blondie, Breaker, Dawn, Showoff, High Chief, Grey, Bulgar, Speed are proposals in model_sources, not Mars-approved canon names. They are wired as model keys (which is fine) but their canon names need Mars's word before they are presented as book characters. (The Miz's new character is a tenth TBD name — canon null since the 08:44 re-wire.)

### 7. Donny Jr. has three names and none of them line up

Model canon_name: "Donny Jr." (key DONNY_JR). Moveset key: RONALD_SLUMP_JR. Mars's ruling (2026-11-21 ~07:20): full name Donald Slump Junior (key DONALD_SLUMP_JR — exists nowhere). The Flair/Miz models, the moveset, and Mars's name are on three different keys. Needs a rename/alias decision, not a hunt.

### 8. Sting was static at the first snapshot — rigged during this audit (verified by re-derivation)

At the first snapshot (PR #222 `6de75a66`) all 7 Sting GLBs were 0 joints / 0 skins / 16 nodes, with no defaults row. The auto-rig lane finished during this audit (commit `a2414301`, 2026-11-21 ~08:53): all 7 attires now ride the 2K26 universal 175-joint rig (Tier-2 transfer from Cody), wired as MAIN attire with havoc89 as the default, 4 attires in model_sources (3 library-only — see Finding 4). This audit re-derived the joint counts from the branch files at the new head: 175 joints / 1 skin / 191 nodes on all 7. Caveats from the rig lane: naive posing looks wrong on both files (Y-down frame artifact — needs the FK bake; do not present posed renders as correct).

### 9. Static MOVESET_DB is 20 fighters, not 6

Correction to an earlier reading: the inline MOVESET_DB has 20 unique keys (6 original + 14 via an immediate `Object.assign`), and the runtime roster grows to ~121 via `_addChar` (canon cast) + the model_sources backfill (model keys) + forged characters. The 127-set JSON is a move-lookup service (`BANNON_ROSTER_MOVESETS.slot/pick`), not a roster merge — it does not extend MOVESET_DB.

### 10. The live build renders the procedural ON TOP of the real model (Mars's playtest, 2026-11-21 ~08:30)

Mars played v2 on his phone: the procedural 3JS model renders on top of the real model, in the fight AND in the select ring preview. The attire-LIST order audited here (procedural last) is correct — this is a separate RENDER-layer bug: both bodies are drawn at once. Repo-side PASS does not mean in-game visible. The playtest-and-fix lane (`muse/v2-playtest-fixes`, spawned ~08:31) owns it, along with the rest of his verdict (no readable attack feedback, character won't move, slow load, giant mid-screen text). No in-game verification in this audit can pass until that lane's fix lands and a fresh deploy goes up. The harness-passing "verified playable" claim was wrong; his phone is the truth.

## In-game follow-up (QUEUED — exact steps)

Repo-side audit is done. In-game verification runs when ALL THREE are true: (a) the playtest-and-fix lane has landed the procedural-on-top fix, (b) a fresh deploy includes waves 3a/3c (v3 or an integration refresh — v2 lacks them), (c) the select restyle lane's menu is either landed or its state is known (the select chrome is changing; the steps below assume the current select screen).

Harness: `~/workspace/bannon-deploy-v2/select_probe.cjs` — wait for `#bootScreen` REMOVAL, not offsetParent (the old check is broken for position:fixed #bootScreen). Phone viewport (412px). Per character (all 34 now have defaults, including Sting since the rig commit):

**Deploy note:** VM disk recovered to 20G free ~08:58 (was 39M) — the v3 deploy is unblocked for now, but the PPP listener is still alive and can refill the disk. Confirm disk headroom before starting a deploy run.

1. Open the deploy URL, wait for boot (note the boot time — ~83s throttled is a known flaw).
2. On the select screen, find the character TWICE: under its canon name (Vato) and under its model name (Scott Hall). Record which entry shows the real model in the ring preview and which shows procedural. (Before the Finding-1 fix: expect model-name = real, canon-name = procedural. After the fix: canon-name = real, model-name entry deduped or aliased.)
3. Pick the real-model entry, start a fight. Verify: the real model is visible at the bell, the procedural body is NOT drawn on top of it, the model animates (idle + walk + at least one strike/grapple), and the character's own moves fire (for the 10 with movesets, check a signature; for the 23 without, confirm the 4 generic moves fire and note "generic").
4. Open the attire picker for that character. Verify: the real GLB attires come first, the procedural is LAST and labelled legacy, and picking an attire swaps the model.
5. Open the creation suite (CREATE tile → CREATE A WRESTLER), find the character, confirm it is editable (body/attire/paint screens open without error).
6. Screenshot every step (Mars's visual-proof rule). One row per character: shows / fights / plays / attires / editable, PASS/FAIL with the screenshot path.

Order: Grave first (the only fully-wired character — the control case), then the 8 other moveset-holding characters, then the 23 without movesets, then Sting (display-only check).

---
_Evidence: branch HTMLs (dist + src, verified equal on all sections audited) + model_sources.json at the SHAs above; GLB joint counts re-derived from the branch files via Range fetch of the JSON chunk (see `parsed/glb_joints.json` in the workdir); moveset registry `assets/moves/roster_movesets.json` (127 sets); engine trace: `charModelFor`/`charModelKey` (~18184), `altsFor`, model_sources backfill (~66900), `_addChar` (~16740), `assignCharModel` (18379), CAW front (~47529), model picker (`MODEL_LIBRARY.forEach`, ~18935)._
