# Bannon Extended Slot Model

**Status:** DESIGN COMPLETE 2026-11-20. Structure only — no moves, animations,
or numbers invented here; every count was measured by script from the real
files this session and is cited to its source.
**Order:** Mars, 2026-11-20 ~10:09 — Bannon gives MORE freedom/variations than
2K26, probably more moves than a 2K26 moveset allows.
**Builds on:** `~/workspace/moveset-library-2k/SPEC.md` (the 2K26 file truth)
and the fill job running in this workdir (`~/workspace/moveset-fill/`), which
fills movesets to the 358 shape from the pooled library. This design sits ON
the 358 — it does not replace it.
**No pushes.** Read-only on other lanes' workdirs (nothing written outside
`~/workspace/moveset-fill/`).

## The model in one paragraph

A Bannon moveset has three layers. **Layer 0 — the 358 compatibility base:**
2K26's slots 0–357 exactly as SPEC §1.4, filled by the fill job. **Layer 1 —
16 variation banks:** per-situation extension slots, 164 sized positions in a
reserved address block (1000–1511), each bank keyed to the 2K26 slot range it
extends (or flagged Bannon-only where 2K26 has no such slots). Total slottable
positions per wrestler: **522**. **Layer 2 — the 109 curated view:** Bannon's
existing `moveset2k.ts` slots, unchanged IDs, now a *projection* over layers 0
+ 1: each curated slot shows its primary move plus a "+N variations" badge for
its bank siblings. Finishers/signatures extend as a **pool of up to 36** (the
2K26 f2-vector size) with an active **5+5+1 loadout** and per-variant loadouts.
Combo linkers are move *references*, not slots, so they extend automatically.

---

## 1. Variation capacity — measured from the pooled data

### 1.1 2K26: variation is already the norm, and the 358 can't hold it

Source: `moveset-library-2k/work/vm-data/cam_moves.json` (14,999 records),
`work/cam_move_names.json`, `work/vm-data/slot_topmoves.json`.

| Measure | Value |
|---|---|
| Distinct move names | 8,166 |
| Distinct base names (trailing number stripped) | 5,351 |
| Variants per base name: mean / median / max | 1.53 / 1 / 40 ("Wake Up") |
| Base names with >1 variant | 1,108 of 5,351 (20.7%) |
| Base names with ≥5 / ≥10 variants | 210 / 40 |
| Records per move ID (animation variants sharing one ID): mean / median / max | 1.64 / 1 / 35 |
| Move IDs with >1 record | 2,429 of 8,166 (29.7%); 300 with ≥5, 72 with ≥10 |
| Named moves NEVER assigned to any moveset slot | **3,461 of 8,166 (42.4%)** |

Most-variant combat bases: Clothesline 24, Spinebuster 21, Powerbomb 18,
Spear 17, Dropkick 16, DDT 15, Superkick 14, Big Boot 14, Elbow Drop 13,
Chokeslam 13, Neckbreaker 12, German Suplex 10, Suplex 10, Enzuigiri 6,
STF 5, Armbar 4.

**2K26 spreads one family's variants across slots by situation, not by move.**
Clothesline's 24 variants appear in 13 slots (standing 3–7, ground 87–88,
running 99/103–105, chain 189–190); DDT's 15 in 21 slots; Spear's 17 in 13;
Spinebuster's 21 in 22. The variation axis in 2K26 is *situation*.

**2K26's own library overflows its own slots.** 42.4% of its named moves sit
in no wrestler's moveset at all. (Caveat: up to 939 further IDs may appear via
the f2 36-vector, which `slot_topmoves.json` doesn't cover — the 42.4% is
slot-assignment only. Even so, the 358 leaves thousands of 2K26's own moves
homeless.)

Slot fill by block (recomputed from `slot_topmoves.json`): 0–149: 72.6%;
150–174: 35.2%; 175–299: 85.3%; 300–324: 34.8%; 325–349: 0.02% (4 assignments,
slots 339–342 — see Appendix B); 350–357: 0.9%. **41 slots have zero
assignments across all 673 wrestlers:** 56, 129, 154, 155, 161, 162, 231, 233,
235, 236, 314–323, 325–338, 343–347, 349, 350.

### 1.2 VPW2: same name, different clip, different situation

Source: `bannon-verify-and-complete/lanes/moves-m1/build/assets/moves/vpw2/`
(101 files, 14,118 entries, 10,572 named).

| Measure | Value |
|---|---|
| Distinct names / distinct (name, category) / distinct (name, anim) / distinct anim IDs | 934 / 1,039 / 1,087 / 1,101 |
| Distinct anims per name (global): mean / median / max | 1.16 / 1 / 11 ("Two-handed grapple attempt"; Low Kick 10, Middle Kick 8) |
| Names with >1 distinct anim globally | 95 of 934 (10.2%); 8 with ≥5 |
| Per-wrestler name instances with 2+ different clips | **394** (same name, different categories — i.e. different situations) |
| Same name + SAME category + different anim (per wrestler) | **3 in the whole dataset** (Takama "High Kick", Vader "Vader Hammer", Ogawa "Step Jab") |
| Distinct (name, anim) per wrestler: mean / median / max | 90.2 / 100 / 120 |

The 394-vs-3 split is the key datum: when VPW2 gives one wrestler the same
name with different clips, it is **almost always a situation difference**
(394 instances across categories) and **almost never** two clips for one
situation (3 instances). Variation in VPW2 is situational — same conclusion
as 2K26.

Per-situation depth per wrestler vs the 2K26 range it maps to (SPEC §2.2):

| Situation | VPW2 per wrestler (mean / max) | 2K26 range (slots) | Overflow at max |
|---|---|---|---|
| Standing strikes | 8.9 / 14 | 0–7 (8) | +6 |
| Running strikes | 6.2 / 9 | 8–11 (4, shared w/ running grapples) | +5 |
| Running grapples | 1.4 / 2 | 8–11 (4, shared) | — |
| Front grapples | 14.1 / 19 | 12–22 (11) | +8 |
| Rear grapples | 6.8 / 9 | 23–32 (10) | fits |
| Corner grapples | 5.0 / 8 | 33–34 (2, shared w/ corner strikes) | +6 |
| Corner strikes | 2.8 / 4 | 33–34 (2, shared) | +2 |
| Ground strikes | 4.3 / 6 | 60–69 (10) | fits |
| Ground submissions | 6.3 / 8 | 80–89 (10) | fits |
| Dives | 5.3 / 12 | ~156–165 (10) | +2 |
| Springboard | 0.3 / 3 | ~156–165 (10, shared) | — |
| Apron grapples | 2.5 / 4 | ~132–141 (10) | fits |
| Double team | 2.8 / 5 | ~180–189 (10) | fits |
| Reversals | 10.0 / 13 | none (system) | +13 |
| Taunts | 8.6 / 11 | ~276–285 (10) | +1 |
| Special + Maximum grapples | 1.0 / 3 | — (sig/fin tier) | — |

### 1.3 KoC2: the biggest per-situation depth, and variant movesets

Source: `koc2-vpw2-moveside/work/koc2-rosterdb.json` (155 wrestlers,
441 variants/costumes, 285 slots each, 3,022 move IDs). All counts below
exclude the **81 move IDs named "Do Nothing"** — per-category-block empty
markers, not moves (IDs 0, 156, 262, 368, … — one per block).

| Measure | Value |
|---|---|
| Move IDs / distinct EN names | 3,022 / 1,794 |
| IDs per EN name: mean / median / max (excl. "Do Nothing" 81) | 1.68 / 1 / 13 ("Low Dropkick", "Break & Toe Kick"; "Low Kick" 10, "Stomping" 9, "Elbow Drop" 9) |
| EN names shared by >1 ID | 554 of 1,794 (30.9%) |
| Distinct real moves per wrestler, variant 0: mean / median / max | 154.7 / 155 / 192 |
| Distinct real moves per wrestler, union across ALL variants: mean / median / max | 160.9 / 158 / 231 |
| Wrestlers with >1 variant | 132 of 155 |
| Wrestlers with a variant whose moveset differs from variant 0 | **48 of 155** (of the 44 side-by-side wrestlers: **26** — see Appendix B) |
| Variant-only move instances / distinct IDs | 1,363 / 495 |
| Variant-only moves per differing wrestler: mean / median / max | 20.0 / 17 / 63 |
| Max slot-level diffs (of 285) per differing wrestler: mean / median / max | 50.2 / 39.5 / 156 |
| Specials per wrestler per variant | exactly 5 (1 finisher + 4 signatures), all 155 |
| Distinct special moves per wrestler, union across variants: mean / median / max | 5.6 / 5 / 10 |
| Wrestlers reusing a move ID within one moveset (variant 0) | **155 of 155**; repeat-slots per wrestler mean 54.5, max 94 |

Per-category distinct moves per wrestler (variant 0, max is what sizes banks):

| KoC2 category | Slots | Mean | Max | Maps to 2K26 |
|---|---|---|---|---|
| Front Clutch Moves | 42 | 21.8 | **29** | 12–22 (11) — overflow +18 |
| Rear Clutch Moves | 42 | 11.3 | **23** | 23–32 (10) — overflow +13 |
| Face-up | 12 | 9.9 | 12 | 60–69 + 80–89 (mixed) |
| Face-down | 12 | 9.5 | 11 | 60–69 + 80–89 (mixed) |
| Corner Moves | 12 | 6.3 | 11 | 33–34 (2) — overflow +9 |
| Dash Moves | 12 | 8.3 | 11 | 8–11 (4) — overflow +7 |
| Hidden Moves | 28 | 17.5 | **21** | none (Bannon-only) |
| Ground Clutch Reversal | 12 | 10.0 | 12 | none (system) |
| Catch | 9 | 6.3 | 8 | none (Bannon-only) |
| Strikes | 8 | 7.1 | 8 | 0–7 (8) — fits |
| Top Rope / Outside / Apron Dives | 8 each | 2.8 / 1.6 / 2.3 | 6 / 6 / 5 | ~156–165 + ~132 |
| Over-Rope Grapples | 10 | 4.0 | 6 | ~132–141 |
| Clutch Pick-up | 5 | 3.8 | 5 | ~80–89 (deadlift) |
| Sitting / Kneeling / All-Fours | 4 / 8 / 12 | 2.7 / 2.1 / 2.3 | 4 / 6 / 6 | ground ranges (finer split) |
| Counter Moves | 4 | 3.0 | 4 | none (system) |
| German Clutch Reversal | 3 | 2.6 | 3 | none (system) |
| Double Team | 3 | 3.0 | 3 | ~180–189 |
| Taunt / Intros / Post-Match | 4 / 6 / 1 | 2.8 / 4.9 / 1.0 | 4 / 6 / 1 | ~276–285 + ~300–324 |
| Clutch Settings | 12 | 7.7 | 11 | none — setup params, not moves |

Two structural facts matter for the design:

1. **KoC2 reuses move IDs inside one moveset as a matter of course**
   (155/155 wrestlers, mean 54.5 repeat-slots). KoC2 is button-based: the same
   move sits on several buttons of one category. SPEC §2.3 rule 3 ("one move,
   one slot per wrestler") is contradicted by KoC2's own data — see decision
   D5 (§6, Appendix A).
2. **KoC2 variants swap finishers.** Chono's variant 0 finisher is STF (move
   860); variants 2/3 make Original STF (861) the finisher and put a different
   STF (1025) in slot 158. Variant movesets are *loadouts*, not new wrestlers
   — the model must hold several loadouts per wrestler (§4).

### 1.4 Pooled: the total fits in 358 — the per-situation ranges don't

Source: `koc2-vpw2-moveside/side-by-side.json` (44 compared wrestlers).

| Measure | Value |
|---|---|
| Pooled distinct moves per wrestler (VPW2 + KoC2): mean / median / min / max | 173.2 / 174 / 116 / 197 (Koji Kanemoto) |
| Wrestlers over 233 (2K26 avg fill) / over 358 | 0 / 0 |

A wrestler's *own* two-game move pool fits inside 358 — the overflow is
**per-situation, not total**. Front grapple is the worst pinch: one wrestler
can hold 29 front-clutch moves (KoC2 max) against 11 front-grapple slots.
The template already proves it: `pancrase/funaki.json` (51 distinct moves,
38 slotted) lists Kneel Kick as unslotted — *"2K26 range 0-7 full at build"* —
and Kick — *"2K26 range 0-11 full at build"*. Overflow happens with just 51
moves, because the ranges are narrow. Adding No Mercy (1,626 base moves),
Fire Pro, KoC Red/Green, WK2, and 2K26's own moves for the same wrestler, plus
the fill job's pooled fill from other wrestlers, pushes totals up from here —
the fill job measures that; this design sizes for it (§2.3).

**What the numbers imply, in one line:** variation in every source game is
*the same move family in different situations*, and the binding constraint is
*slots per situation*, not slots per wrestler. So the extension is
**per-situation banks**, not per-move variant lists.

---

## 2. The extended model

### 2.1 Three layers

```
Layer 2 — CURATED VIEW (109 slots, moveset2k.ts IDs, unchanged)
    │  projection: each curated slot → primary base slot + "+N" bank badge
    ▼
Layer 1 — VARIATION BANKS (16 banks, 164 sized positions, addresses 1000–1511)
    │  each bank keyed to a 2K26 range (or flagged Bannon-only)
    ▼
Layer 0 — COMPATIBILITY BASE (358 slots, 2K26 positions 0–357, SPEC §1.4)
    │  filled by the fill job; every slot resolves to a 2K26 slot by construction
```

**Layer 0** is exactly SPEC §1.4/§4.2: slots 0–357, the f2-style
`assigned_moves_36`, `combo_linkers`, `paybacks`, `unslotted`. Nothing about
it changes. The fill job owns it.

**Layer 1** is new. A bank is an ordered list of extension slots for one
situation. A bank entry is a normal library move (own `library_id`, own
display name, own combat/animation data) — the *only* thing that makes it a
"variation slot" is its address: it sits in a bank instead of the base layer.
Banks are **lists with soft caps**: the sized capacity is a measurement-based
planning number, not a hard limit — exceeding it warns, never blocks (D4).

**Layer 2** is the existing 109-slot view, unchanged as IDs, redefined as a
*projection*: it never stores moves itself. See §5.

### 2.2 Bank table — 16 banks, 164 sized positions

Sizing rule (D3): `bank = max(measured per-wrestler demand for the situation)
− base slots in the resolved 2K26 range`, rounded up to a multiple of 4,
minimum 4. Where a demand figure sums two per-category maxima it is an upper
bound (the maxima may come from different wrestlers) — banks are soft-capped,
so an over-estimate costs nothing. Addresses are flat numerics in blocks of 32
starting at 1000 (D2): the block is the address reservation, the sized number
is the planning capacity.

| # | Bank | Addresses | Sized | Situation | Resolves to 2K26 | Demand basis (max per wrestler) |
|---|---|---|---|---|---|---|
| 1 | STRIKE_STAND | 1000–1031 | 8 | Standing strikes | 0–7 (8) | VPW2 14 → overflow 6 → 8 |
| 2 | STRIKE_RUN | 1032–1063 | 8 | Running attacks | 8–11 (4) | VPW2 strikes 9 + grapples 2 = 11; KoC2 Dash 11 → overflow 7 → 8 |
| 3 | GRAPPLE_FRONT | 1064–1095 | 20 | Front grapples | 12–22 (11) | KoC2 front clutch 29 → overflow 18 → 20 |
| 4 | GRAPPLE_REAR | 1096–1127 | 16 | Rear grapples | 23–32 (10) | KoC2 rear clutch 23 → overflow 13 → 16 |
| 5 | CORNER | 1128–1159 | 12 | Corner grapples + strikes | 33–34 (2) | VPW2 8 + 4 = 12; KoC2 Corner 11 → overflow 10 → 12 |
| 6 | TOPROPE | 1160–1191 | 4 | Top-rope grapples | 35–36 (2) | No source max measured; minimum 4 |
| 7 | GROUND_STRIKE | 1192–1223 | 4 | Ground / seated strikes | 60–69 (10) | VPW2 6 (fits base); minimum 4 |
| 8 | GROUND_GRAPPLE | 1224–1255 | 8 | Ground grapples / subs | 80–89 (10) | VPW2 subs 8; KoC2 Face-up 12 / Face-down 11 (mixed counts, exceed base by 2) → 8 |
| 9 | GROUND_FINE | 1256–1287 | 12 | Kneeling / all-fours | 60–69 + 80–89 (shared) | KoC2 Kneeling 6 + All-Fours 6 = 12 (no 2K26 split, no 109 slot) |
| 10 | APRON | 1288–1319 | 4 | Apron | ~132–141 (10) | VPW2 4; KoC2 Over-Rope 6 + Apron Dives 5 (fits base); minimum 4 |
| 11 | DIVE | 1320–1351 | 8 | Dives / springboard | ~156–165 (10) | VPW2 12 + 3 = 15; KoC2 6 + 6 + 5 = 17 → overflow 7 → 8 |
| 12 | TAG | 1352–1383 | 4 | Tag-team | ~180–189 (10) | VPW2 5; KoC2 3 (fits base); minimum 4 |
| 13 | TAUNT | 1384–1415 | 4 | Taunts / intros / victory | ~276–285 + ~300–324 | VPW2 11; KoC2 4 + 6 + 1 = 11 (fits base); minimum 4 |
| 14 | REVERSAL | 1416–1447 | 20 | Reversals (system) | **none — Bannon-only** | KoC2 Counter 4 + German Rev 3 + Ground Rev 12 = 19; VPW2 13 → 20 |
| 15 | CATCH | 1448–1479 | 8 | Catch moves | **none — Bannon-only** | KoC2 Catch 8 → 8 |
| 16 | HIDDEN | 1480–1511 | 24 | Hidden / unlockable | **none — Bannon-only** | KoC2 Hidden 21 → 24 |
| | **TOTAL** | **1000–1511** | **164** | | | |

**Total slottable positions per wrestler: 358 + 164 = 522.**

Bank entries carry a human ID as well as the numeric address:
`bank:<name>:<index>` (1-based within the bank), e.g.
`bank:grapple_front:07` = address 1070. The JSON records both (numeric for
the engine, human for the editor).

### 2.3 Why 522 is the right size — and why it can grow

Measured maxima per wrestler: pooled VPW2+KoC2 named distinct max 197;
KoC2 union-across-variants max 231; VPW2 distinct (name, anim) max 120.
522 covers the largest measured per-wrestler pool (231) with 2.3× headroom,
leaving room for No Mercy, Fire Pro, KoC Red/Green, WK2, Def Jam, Backyard
Wrestling, and 2K26's own moves for the same wrestler, plus pooled fill.
If a future source pushes a situation past its bank's sized capacity, the bank
grows: the address block (32) absorbs growth to 32 per bank without
renumbering, and beyond that the build extends the block — banks are lists,
not fixed arrays. Re-measure bank sizes at each library build from the then
current pooled data (the sizing rule in §2.2 is the procedure).

### 2.4 What does NOT get a bank

- **KoC2 Clutch Settings** (12 slots, mean 7.7 distinct per wrestler): setup
  parameters, not moves (SPEC §2.2 stands). Recorded in the moveset as a
  `setup` block, never slotted (D13).
- **Test of Strength** (VPW2): nearest fit only (SPEC §2.2) — goes to
  GRAPPLE_FRONT bank with `source_note`, not its own bank.
- **Stances / waiting / idle** (VPW2 Waiting Stance and similar idle stances):
  recorded under a `stances` block in the moveset, Bannon-only, not slotted
  (see §5.2). KoC2 Intros entries ("Enter Ring", "Stand Tall",
  "Walk Wrist Check") are entrance poses, not stances — they go to the TAUNT
  bank (§7.1).
- **2K26-only systems** (SPEC §2.4: Trench/WarGames, Ambulance/Casket/Inferno,
  Announce Table, Barricade, Shopping Cart, Car, weapon moves, Chain
  Wrestling, Trading Blows, Payback moves, "Giant Override", "Reach"): they
  stay 2K26 library entries in their own base slots; no Bannon bank is created
  for a situation no pulled game has.

### 2.5 Compatibility flags — every position resolves or is flagged

Every base slot and every bank entry carries `compat`:

| Flag | Meaning | Examples |
|---|---|---|
| `2k26` | A 2K26 wrestler uses this slot for this situation | Base slots 0–324, 350–357 in their normal ranges |
| `2k26_unused` | Inside the 0–357 address space, but no 2K26 wrestler uses it | The 41 zero-fill slots (§1.1), incl. 325–349, when Bannon puts a move there |
| `bannon_only` | No 2K26 slot exists for this | All bank addresses ≥1000 in REVERSAL / CATCH / HIDDEN / GROUND_FINE; bank entries generally are Bannon-only as *positions* (the move itself may still be a 2K26 move) |

Rule: **every Bannon position resolves to a 2K26 slot/range or is flagged
Bannon-only — there is no unclassified position.** Bank entries that extend a
2K26 range record `resolves_to_2k26: [lo, hi]`; banks with no 2K26 equivalent
record `resolves_to_2k26: null` and `compat: bannon_only`.

**Export rule (D18):** a Bannon moveset exports to 2K26 shape as base layer +
first 36 sig/fin pool entries. Bank entries and `2k26_unused` slots drop, and
the export writes a report listing every dropped move — never silently.

---

## 3. Fill order — how the fill job uses the banks

The fill job fills Layer 0 first (its current work, unchanged), then Layer 1:

1. **Own game's moves in their real slots first** (standing rule): a move goes
   to the base slot of its situation; within a range, SPEC §2.3 strength order
   (weak < strong < special < finisher).
2. **Overflow goes to the situation's bank, same order.** The bank is a
   continuation of the range, not a junk drawer: bank position 1 is "the 12th
   front grapple", not "misc".
3. **Bank overflow beyond the sized capacity warns** (recorded in the fill
   report with the count) and continues — the bank grows (D4).
4. **Reversals, catch, hidden** go straight to their banks (they have no base
   slots); they never appear in `unslotted` for lack of a slot again.
5. **The `unslotted` list keeps its meaning** from `funaki.json`: moves with
   no home even in the extended model (currently: nothing expected — every
   role has a bank or a block; if a move lands there, the report must say why).

---

## 4. Finishers, signatures, and combo linkers

### 4.1 Signatures / finishers — pool + loadouts

The measured demand does not call for *more* finisher slots — it calls for
*loadouts*:

- Bannon base: 5 signatures + 5 finishers + 1 super finisher = 11 positions
  (`moveset2k.ts`: `sig_1`–`sig_5`, `fin_1`–`fin_5`, `super_finisher`).
- 2K26: f2 36-vector of assigned move IDs (939 distinct values across
  wrestlers; SPEC §1.4) — the per-character assigned-moves vector.
- KoC2: 5 specials per variant (1 finisher + 4 signatures); union across a
  wrestler's variants: mean 5.6, **max 10** distinct special moves.
- VPW2: special + maximum grapples per wrestler: mean 1.0, **max 3**.
- Funaki template: 8 entries in `assigned_moves_36` (3 finishers, 5 signatures).

Max measured special-tier pool per wrestler is 10 — inside Bannon's 11. So:

- **`sigfin_pool`: up to 36 moves** (the 2K26 f2 size — the cap is 2K26's own
  number, not an invention). Every finisher/signature-tier move the wrestler
  owns goes in the pool, each tagged `kind: finisher | signature` (a move may
  be both across loadouts — Chono's STF is a finisher in v0/v1 and a signature
  in v2/v3; the *kind tag lives on the loadout entry, not the pool entry*).
- **Active loadout: 5 + 5 + 1**, picked from the pool — the Bannon base,
  unchanged.
- **Variant loadouts:** one loadout per source variant that changes the picks
  (KoC2 variants; VPW2 has no variant movesets). Chono: loadout `default`
  (finisher STF) and loadout `koc2_variant_2` (finisher Original STF).
  Loadouts are cheap: they reference pool entries by `library_id`.
- The pool's first 36 entries export to 2K26's f2 vector in pool order
  (finishers first, then signatures, source order inside each kind).

### 4.2 Combo linkers — references, not slots

- 2K26: 118 combo linker sets (`MoveSetComboLinkersTable.jsfb`), names like
  "Vader 1", "Striker 10", "Technician 7" — per-archetype sets; linkage to
  movesets still open (SPEC §1.3).
- Bannon: 30-combo system + Moveset DNA (`moveset2k.ts` `combos` category,
  Bannon extra).
- VPW2: Combo Strike / Combo Stance categories feed chains (Funaki: 5 combo
  strikes → `combo_linkers` in the template).

Design (D11): **a combo chain step references a library move by
`library_id` — it never occupies a slot.** Chains therefore extend
automatically with the banks: any bank move can be a chain step. The 118
2K26 linker sets become 118 preset chain *templates* in the library (named,
archetype-tagged); a wrestler's chains start from the template matching their
style and are editable. Base chain count stays 30 (Bannon's number); chains
are a list, addable without a model change. No new slot type is created for
combos, and combo strikes never take base slots (SPEC §2.2 stands).

---

## 5. The 109-slot curated view

### 5.1 The curated view is a projection

`moveset2k.ts` (verified: 109 slot IDs, 17 categories — 14 2K-style + 3
Bannon extras: `combos`, `paybacks`, `taunts`) is unchanged: **no slot is
renumbered, renamed, or removed** (SPEC §1.8 decision stands). What changes is
its *meaning*: each curated slot is now a window onto Layer 0 + Layer 1:

- A curated slot resolves to a base slot or base range (the SPEC §2.2 bridge)
  **plus** its bank. Example: `grapple_front_heavy` → base range 12–22
  (heavy end) + GRAPPLE_FRONT bank.
- The curated slot displays its **primary** move (first filled base slot in
  its range, by strength order) and a **"+N variations"** badge counting the
  bank siblings in that situation. Expanding the badge shows the bank rows.
- Curated slots with no bank behind them (e.g. `foot_catch`, `leverage_pin_*`)
  behave exactly as today.
- `sig_*` / `fin_*` / `super_finisher` display the active loadout's picks;
  the pool is one tap away (see §7.3).
- The standing slots already model "one situation, several moves" by splitting
  into directional slots (`stand_light_neutral/up/down/left/right` —
  `moveset2k.ts` lines 121–123). That pattern stays; the banks are for the
  overflow *within* one direction/weight, not a replacement for directions.

### 5.2 Reconciling the template's extended vocabulary (measured gap)

`pancrase/funaki.json` uses **21 `bannon_slot` values that are not in the
109** — 36 of its 51 moves. The extended model reconciles them (no new
curated slots are added in this design — D16):

| Template value (count) | Maps to (109 slot / bank / role) | Note |
|---|---|---|
| `ground_sub_head_up` (1), `ground_sub_legs_up` (2) | `ground_up_submission` + GROUND_GRAPPLE bank | Head/leg split kept in entry `target` field, not the slot |
| `ground_sub_head_down` (4), `ground_sub_legs_down` (2) | `ground_down_submission` + GROUND_GRAPPLE bank | Same |
| `ground_sitting_strike` (1) | `ground_seated_strike` | |
| `ground_strike` (2) | `ground_up_strike` / `ground_down_strike` by source situation | Resolve from the move's face-up/face-down situation at build |
| `grapple_front_weak` (2) | `grapple_front_light` | |
| `grapple_front_special` (4) | `grapple_front_heavy` + SIGFIN pool candidacy | Special = character-specific; also a signature candidate |
| `duck_strike` (1) | `stand_light_*` (directional) | Ducking is a stance modifier: record `stance: ducking` on the entry |
| `cut_strike` (1), `run_cut_strike` (1) | `run_strike` + STRIKE_RUN bank | Cut = running cut-off attack (SPEC §2.2: 0–11) |
| `combo_strike` (5) | role `combo` → `combo_chains` | No slot (SPEC §2.2; template already does this) |
| `counter_kick` (2), `counter_kick_special` (1) | role `reversal` → REVERSAL bank | |
| `grapple_back_reversal` (1), `corner_reversal_stop` (1), `whip_counter` (1) | role `reversal` → REVERSAL bank | |
| `stance_waiting` (1) | `stances` block (Bannon-only) | Not a move — idle/waiting stance, no slot |
| `taunt_corner` (1), `taunt_post` (1), `apron_taunt` (1) | `taunt_crowd` / `taunt_opponent` / `taunt_favorite` by context + TAUNT bank | Situation kept in the entry |

The fill job and the library build must apply this table (or its successor if
the library lane revises it) — `bannon_slot` values outside the 109 are a
build error after this design lands, with the table as the fix.

---

## 6. Rules

### 6.1 Variation naming (SPEC §3 extended)

SPEC §3 stands in full (source-game prefix on collisions, numbering within a
game in source order, no two display names alike, "TBD" never a display
name). Extensions:

1. **Numbering order is source move-ID order** within a game (D17). VPW2's
   four Middle Kicks (move IDs 174, 176, 178, 218) number in that order.
2. **The situation is shown as an editor badge, never baked into the display
   name.** "KoC2 STF" vs "KoC2 STF 2" are told apart in the UI by their
   situation badges (Face-up / Face-down), not by renaming. (Mars's rule keeps
   original names; the UI carries the disambiguation.)
3. **Variant-moveset moves get no variant suffix.** Chono's v2-only
   "Powerbomb" is Chono's Powerbomb; the entry records
   `variant_source: "KoC2 variant 2"` as provenance, not as a name (D9).
4. **Bank positions never affect names.** A move's display name is stable
   wherever it sits.

### 6.2 What counts as a variation vs a distinct move (D6)

| Case | Treatment | Basis |
|---|---|---|
| Own move ID in the source game | **Distinct move** — own library entry, own display name, own slot/bank position | 2K26: 8,166 distinct IDs are 8,166 distinct names; KoC2: 3,022 IDs incl. same-name pairs (860/1025 "STF") |
| Same name, different situation, different source move ID | **Distinct move** (numbered per §6.1) | VPW2: 394 per-wrestler instances; KoC2: 554 names on >1 ID |
| Same name, same situation, different clip, different source move ID | **Distinct move** (numbered) | VPW2: only 3 instances in the whole dataset — rare enough to name, not bundle |
| Unnamed animation records sharing a named move's ID | **Animation variant** — listed in the move entry's `animation_variants`, no separate name/slot | 2K26: 2,429 IDs with >1 record; the extra records are mostly TBD-named (e.g. ID 58350: "STF 1" + TBD records). The moveset references the ID; the game picks the variant |
| Same name + same category + same anim, repeated entries | **One move** — duplicate entries collapse (D7) | VPW2 Middle Kick move IDs 176/177 (same clip, Corner Striking) and 178/179 (same clip, Tree of Woe) |
| Same move ID repeated within one KoC2 moveset | **One move per situation** — collapse repeats inside one situation, keep `source_positions` provenance; keep separate positions across situations (D5) | KoC2: 155/155 wrestlers repeat IDs (mean 54.5 repeat-slots) — button repeats, not distinct moves |

### 6.3 Limits

- **No hard cap on moves per wrestler.** The 522 total is sized capacity, not
  a limit. Mars wants more freedom than 2K26; the model grows instead of
  refusing.
- **One move, one position per situation per wrestler** (D5 — refines SPEC
  §2.3 rule 3). A move MAY appear in several situations (Middle Kick × 4) and
  MAY additionally be referenced by the sig/fin pool and by combo chains
  (references, not positions — the template already does this with finishers
  in both slots and `assigned_moves_36`).
- **Sig/fin pool cap is 36** (2K26's f2 size). If a wrestler ever exceeds it,
  the pool keeps the 36 highest-priority (finisher-kind first, then source
  order) and the rest stay ordinary bank moves — flagged in the fill report.
- **Banks warn past sized capacity, never block** (D4). The warning names the
  bank, the sized capacity, and the actual count, so the next library build
  can re-size.
- **2K26-compat is preserved by construction, not by restriction:** the base
  layer is always a valid 2K26-shaped moveset; everything beyond it is
  flagged, and export drops it with a report (§2.5).

---

## 7. Worked examples

### 7.1 Chono's STF — KoC2 variant movesets, same-name collisions, loadouts

Source: `koc2-rosterdb.json` — Masahiro Chono, 4 variants. KoC2 STF family
(7 move IDs): 860 "STF", 861 "Original STF", 862 "Giant STF", 1025 "STF",
1026 "Reverse STF", 1045 "Crossed STF", 2527 "Powerbomb > STF". Note 860 and
1025 share the English name "STF" (face-up vs face-down). 2K26 has no bare
"STF" (only "STF 1"–"STF 5" + "STF Camel Clutch 1–2"); VPW2 has a move named
"STF" — so the bare name collides KoC2 × VPW2 and takes prefixes (checked
against all three name lists this session).

**Chono variant 0** (default): STF moves at KoC2 slots 145 (860, Face-up),
146 (861 Original STF, Face-up), 157 (1025, Face-down), 158 (1045 Crossed
STF, Face-down). Specials: finisher STF 860 @145; sig1 Crossed STF 1045 @158;
sig2 Kenka Kick 319 @14; sig3 Final Kenka Kick 367 @15; sig4 Butterfly Lock
705 @137.

| Move | KoC2 ID / slot | Display name (SPEC §3) | Bannon placement |
|---|---|---|---|
| STF (face-up) | 860 / KoC2 145 | **KoC2 STF** | Base slot **80** (ground grapple 80–89) + SIGFIN pool, finisher in loadout `default` |
| Original STF | 861 / KoC2 146 | **Original STF** (KoC2-only name) | Base slot **81** + SIGFIN pool, finisher in loadout `koc2_variant_2` |
| STF (face-down) | 1025 / KoC2 157 | **KoC2 STF 2** (2nd KoC2 "STF" in ID order) | Base slot **82** + SIGFIN pool, signature in loadout `koc2_variant_2` |
| Crossed STF | 1045 / KoC2 158 | **Crossed STF** (KoC2-only name) | Base slot **83** + SIGFIN pool, signature in loadout `default` |

Base slots 80–83 follow the funaki.json precedent (ground subs at 80–85) and
SPEC §2.3 strength order; the fill job owns exact base-slot numbers — the
model fixes the *range* (80–89) and the *loadout structure*, not the final
digit. (2K26's own STF 1–5 sit at slots 34/39/41/42/172/174/220 per
`slot_topmoves.json` — the 80–89 ground range is the situation-correct home
for a ground submission, and the `twok26_equivalent` field on each entry
records the nearest 2K26 move ID: STF 1 = 58350, STF 2 = 58364, STF 3 = 58539,
STF 4 = 58367, STF 5 = 58251.)

**Chono variants 2/3** differ from v0 in **47 slots** and add **24
variant-only moves** (variant 1 is identical to v0 — 0 variant-only moves).
Variant 2's finisher swap (Original STF becomes finisher; slot 158 holds 1025
instead of 1045) is a second loadout, not new moves. The 24 variant-only
moves land in the banks (KoC2 source slot → Bannon bank; display names per
§6.1, global collision check at library build — "KoC2 Brainbuster" is
prefixed because VPW2 also has "Brainbuster"; "Ground Cobra Twist" × 2 IDs
and "Wrist Check" × 2 IDs number within KoC2):

| Variant-only move | KoC2 slot (v2) | Bannon placement |
|---|---|---|
| Standing Sleeper Hold | 21 Counter | REVERSAL bank 1416 |
| Ground Cobra Twist (×2 IDs) | 23 Counter; 74/75 Front Clutch | REVERSAL bank 1417 + GRAPPLE_FRONT bank 1064 |
| Retake the Back | 133/134 German Clutch Rev | REVERSAL bank 1418 |
| Sleeper Hold | 137 Face-up | GROUND_GRAPPLE bank 1224 |
| All-Out Leg Hook Pin | 142 Face-up | GROUND_GRAPPLE bank 1225 |
| Psychic | 143/144 Face-up | GROUND_GRAPPLE bank 1226 |
| Flip & Two-Hand Pin | 154 Face-down | GROUND_GRAPPLE bank 1227 |
| Brainbuster | 159 Clutch Pick-up | GROUND_GRAPPLE bank 1228 (pick-up/deadlift) |
| Stand-Up Knee Drop | 165 Sitting | GROUND_FINE bank 1256 |
| Guard Rib Punch | 223 Hidden | HIDDEN bank 1480 |
| Face Punch | 245 Hidden | HIDDEN bank 1481 |
| Parry | 263 Catch | CATCH bank 1448 |
| Wrist Check (×2 IDs: 1539, 1786) | 275/277 Taunt (1539); 282 Intros (1786) | TAUNT bank 1384, 1385 |
| Arch Back Fist Pump | 274/276 Taunt | TAUNT bank 1386 |
| Walk Wrist Check | 280 Intros | TAUNT bank 1387 |
| Enter Ring | 281 Intros | TAUNT bank 1388 |
| Stand Tall | 283 Intros | TAUNT bank 1389 |
| Hammer Blow | 56 Front Clutch | GRAPPLE_FRONT bank 1065 |
| Headbutt | 57 Front Clutch | GRAPPLE_FRONT bank 1066 |
| Powerbomb | 67 Front Clutch | GRAPPLE_FRONT bank 1067 |
| Snapmare | 70 Front Clutch | GRAPPLE_FRONT bank 1068 |
| Octopus Hold | 72 Front / 107 Rear Clutch | GRAPPLE_FRONT bank 1069 (front instance; rear instance is the same move in a second situation — one more bank position if the fill keeps both) |
Result for Chono: 4 STF moves in base slots, 2 loadouts, 24 variant-only
moves in banks — nothing unslotted, nothing renamed beyond Mars's scheme.
(Count check: the table above places all 24 distinct variant-only IDs —
22 rows, with Ground Cobra Twist and Wrist Check each covering 2 IDs.)

### 7.2 Funaki's Middle Kick — one VPW2 name, four distinct moves

Source: `moves-m1/.../vpw2/toshikatsu_uraki.json` (VPW2 slot 85, Masakatsu
Funaki). "Middle Kick" appears 6 times: move IDs 174 (Weak Leg Striking, anim
22, 11f), 176 + 177 (Corner Striking, anim 36, 11f — same clip twice), 178 +
179 (Tree of Woe Striking, anim 48, 11f — same clip twice), 218 (Apron Strike
to Ring, anim 4216, 12f). **6 entries → 4 distinct moves** (D7 collapses the
two same-clip pairs). Name check: "Middle Kick" also exists in KoC2 (6 IDs:
63, 66, 1119, 1139, 2148, 2151) and 2K26 has "Middle Kick 2" — so VPW2's take
the prefix + numbers.

| Move (VPW2 entries) | Anim | Display name | Bannon placement |
|---|---|---|---|
| Weak Leg Striking (174) | 22 | **VPW2 Middle Kick** | Base slot **1** (standing strikes 0–7) |
| Corner Striking (176 + 177, same clip) | 36 | **VPW2 Middle Kick 2** | Base slot **33** (corner 33–34) or CORNER bank 1128 if 33–34 full |
| Tree of Woe Striking (178 + 179, same clip) | 48 | **VPW2 Middle Kick 3** | CORNER bank **1129** (curated `corner_tree_of_woe`; 2K26 has no tree-of-woe slot — resolves to 33–34) |
| Apron Strike to Ring (218) | 4216 | **VPW2 Middle Kick 4** | Base slot **132** (apron 132–141) |

The combo variant "Middle Kick (Left)" (anim 323, Combo Strike) is a
different name already and goes to `combo_chains` (role `combo`), as the
template does. **This supersedes the template's treatment** (D8): funaki.json
collapses all six entries into one entry (`vpw2_middle_kick`, anim 22) slotted
at 132 — losing three distinct animations. The extended model splits them;
the fill job should re-split collapsed multi-entry moves of this shape (the
template's `vpw2_entries` / `vpw2_move_ids` fields already record the raw
material: Funaki has 4 multi-anim names — Body Blow 2 anims, Middle Kick 4,
Stomping 2, Mount Choke Sleeper 2).

### 7.3 2K26 Clothesline — 24 variants across 13 slots, and what banks add

Source: `cam_moves.json` + `slot_topmoves.json`. 24 numbered variants, each
its own move ID and name (already Mars-compliant): e.g. Clothesline 8 = 56047,
Clothesline 11 = 42095, Clothesline 14 = 42556, Clothesline 19 = 60151,
Clothesline 25 = 39957, Clothesline 28 = 59021, Clothesline 29 = 42585.
Distribution across slots: standing 3–7 (Clothesline 6/11/14/21/26/28/29),
ground 87–88 (11/14/27), running 99/103–105 (Clothesline 8 ×67 at slot 99),
chain 189–190 (Clothesline 19 ×169 + ×143 — near-universal).

In Bannon, a wrestler's clotheslines slot by situation in the base layer; the
banks take the overflow *within* a situation. Example — a wrestler holding
five standing clotheslines (11, 14, 3, 21, 26) with two free standing-strike
base slots:

| Move | Placement |
|---|---|
| Clothesline 11 | Base slot 6 (standing strikes) |
| Clothesline 14 | Base slot 7 (standing strikes) |
| Clothesline 3 | STRIKE_STAND bank 1000 |
| Clothesline 21 | STRIKE_STAND bank 1001 |
| Clothesline 26 | STRIKE_STAND bank 1002 |
| Clothesline 8 (running) | Base slot 99 |
| Clothesline 19 (running/chain) | Base slot 189 |

The curated view shows `stand_light_*` / `stand_heavy_*` with a "+3
variations" badge; expanding it shows bank rows 1000–1002. And the 3,461
2K26 named moves that sit in *no* moveset (§1.1) get homes the same way: a
2K26 move with no base slot for its situation goes to that situation's bank
instead of being left out of the library.

---

## 8. JSON shape (extends the funaki.json template)

Extends SPEC §4.2 / `pancrase/funaki.json` `moveset_2k26_shape`. Only the new
/ changed keys are shown; everything else in the template is unchanged.

```json
{
  "moveset_2k26_shape": {
    "slots_total": 358,
    "slots_assigned": 152,
    "slots_clip_linked": 109,
    "slots": [ { "slot": 12, "move_id": "...", "source_category": "...",
                 "bannon_slot": "grapple_front_light", "compat": "2k26" } ],
    "assigned_moves_36": [],
    "combo_linkers": [],
    "paybacks": [],
    "unslotted": []
  },
  "moveset_extended": {
    "format": "bannon-extended-slots v1 (BANNON-EXTENDED-SLOTS.md)",
    "positions_total": 522,
    "positions_assigned": 187,
    "variation_banks": {
      "grapple_front": {
        "addresses": [1064, 1095], "sized_capacity": 20,
        "resolves_to_2k26": [12, 22], "compat": "bannon_only",
        "entries": [
          { "address": 1064, "bank_id": "bank:grapple_front:01",
            "move_id": "koc2_ground_cobra_twist", "source_category": "Front Clutch Moves",
            "bannon_slot": "grapple_front_heavy",
            "variant_source": "KoC2 variant 2" }
        ]
      }
    },
    "sigfin_pool": [
      { "move_id": "koc2_stf", "display_name": "KoC2 STF" }
    ],
    "loadouts": [
      { "loadout_id": "default", "source": "KoC2 variant 0",
        "finishers": ["koc2_stf"],
        "signatures": ["koc2_crossed_stf", "..."],
        "super_finisher": null },
      { "loadout_id": "koc2_variant_2", "source": "KoC2 variant 2",
        "finishers": ["koc2_original_stf"],
        "signatures": ["koc2_stf_2", "..."],
        "super_finisher": null }
    ],
    "combo_chains": [
      { "chain_id": "chain_01", "template": "2K26 linker set: Striker 10",
        "steps": ["vpw2_backhand_blow", "vpw2_hook_palm_strike_left"] }
    ],
    "stances": [
      { "move_id": "vpw2_waiting_stance", "display_name": "Waiting Stance",
        "kind": "idle", "compat": "bannon_only" }
    ],
    "setup": {
      "note": "KoC2 Clutch Settings and other non-move setup params live here, never slotted (SPEC §2.2)"
    }
  }
}
```

Build asserts (extend SPEC §4.3): no two display names alike; every bank
entry's address is inside its bank's block; every entry resolves to a 2K26
range or carries `compat: bannon_only`; every `bannon_slot` is one of the 109
(§5.2 table applied); every loadout pick is in the pool; every chain step
resolves to a library move; one move per (situation, wrestler) position (D5).

---

## 9. What the other lanes need from this design

### 9.1 The fill job (this workdir)

- Fill Layer 0 first (current work, unchanged), then Layer 1 per §3.
- Re-split collapsed multi-entry moves (funaki.json `vpw2_entries` > 1 with
  distinct anims — §7.2, D8).
- Apply the §5.2 `bannon_slot` reconciliation table.
- Record bank-overflow warnings in FILL-REPORT.md (bank, sized capacity,
  actual count).
- Measure at the end of phase 1: per-wrestler totals in the extended model
  (base + banks) — the first real test of the 522 sizing.

### 9.2 The moveset creator viewer (`~/workspace/moveset-creator/`)

Note: that workdir does not exist yet as of this writing (checked 2026-11-20)
— the viewer is planned, not started. What it needs from this design, when it
is built:

1. **The JSON shape in §8** as its input contract (it reads
   `moveset_2k26_shape` + `moveset_extended` from the moveset files).
2. **Three views:** Curated (109, default) / Full 358 / Extended (358 +
   banks). The curated view shows "+N variations" badges; expanding a badge
   shows that situation's bank rows.
3. **Per-position display:** display name + situation badge + source-game tag
   + compat badge (`2K26` / `2K26-unused` / `Bannon-only`). The situation
   badge is what tells "KoC2 STF" from "KoC2 STF 2" (§6.1).
4. **Loadout switcher** for wrestlers with variant loadouts (Chono: default /
   koc2_variant_2) — switching swaps the sig/fin picks and highlights the
   variant-only bank entries.
5. **Overflow warning display:** when a bank exceeds its sized capacity, show
   the warning (bank, sized, actual) — never block the edit.
6. **Export preview:** a "2K26 shape" toggle that greys out everything the
   export would drop (banks + `2k26_unused` slots) and lists the dropped
   moves — the §2.5 export rule made visible.

### 9.3 The library build (SPEC §4.3)

- Apply §6.1 naming globally (prefix + numbering in source move-ID order);
  the collision check must run across ALL sources at once (the "Middle Kick"
  case spans VPW2 × KoC2 × 2K26).
- Apply the §6.2 distinct-vs-variant rules, including the 2K26 TBD-records
  bundling and the VPW2 same-clip collapse.
- Re-run the §2.2 bank sizing at each build from the current pooled data.

---

## 10. Limits (summary)

- No hard cap on moves per wrestler; 522 is sized capacity, banks grow.
- One move, one position per situation per wrestler (D5).
- Sig/fin pool cap 36 (2K26's f2 size); overflow stays an ordinary bank move.
- Banks warn past sized capacity, never block.
- 2K26-compat preserved by construction (base layer) + flags + export report.
- Nothing in this design invents a move, an animation, or a combat value. The
  only numbers it introduces are addresses (1000–1511) and sized capacities —
  both derived from the measurements in §1 by the stated rules.

---

## Appendix A — Design notes / decisions

Every judgment call in this design, with its basis. "D" numbers are cited
from the body.

| # | Decision | Basis |
|---|---|---|
| D1 | Banks keyed by **situation**, not by move (no per-move variant lists) | Variation is situational in all three sources: 2K26 spreads families across slots by situation (§1.1); VPW2 same-name multi-anim is 394 cross-category vs 3 same-category (§1.2); KoC2 same-name multi-ID is across category blocks (§1.3). A per-move variant list would fight the data. |
| D2 | Bank addresses are flat numerics **1000+ in blocks of 32** | Avoids collision with 2K26's 0–357 and with any future 2K slot count; the 1000 boundary is a visible compat marker (address < 1000 ⇒ 2K26-shaped, ≥ 1000 ⇒ Bannon-only). Blocks of 32 absorb growth past sized capacity without renumbering. |
| D3 | Bank size = measured max demand − base slots, rounded up to a multiple of 4, minimum 4 | Every bank size traces to a §1 measurement (table in §2.2). Rounding to 4 keeps addresses tidy; the minimum 4 gives every situation *some* extension room (Mars wants more freedom than 2K26 everywhere, not only where overflow is already measured). |
| D4 | Banks are lists with **soft caps**: overflow warns, never blocks | Mars's order is *more* freedom than 2K26. A hard cap would recreate the problem this design solves (funaki.json's "range full at build" unslotteds). Warnings keep the sizing honest for the next build. |
| D5 | **One move, one position per situation per wrestler** (refines SPEC §2.3 rule 3) | SPEC rule 3 ("one move, one slot per wrestler") is contradicted by KoC2: 155/155 wrestlers repeat move IDs within one moveset (mean 54.5 repeat-slots). But those repeats are button repeats *inside one situation* (KoC2 is button-based). The refinement keeps the spirit (no pointless duplication) while matching both games: collapse inside a situation (keep `source_positions`), allow across situations. 2K26 within-moveset reuse is still unverified (SPEC G7) — if G7 finds 2K26 reuses IDs within a moveset, this rule already matches. |
| D6 | **Own source move ID ⇒ distinct move; unnamed records sharing a named move's ID ⇒ animation variant** | Draws the line where the sources draw it: 2K26 numbers every distinct move (8,166 IDs = 8,166 names) and bundles only TBD/unnamed records under an ID (2,429 multi-record IDs). VPW2's same-name/same-situation/different-clip case is 3 instances in 101 wrestlers — rare enough to name as distinct moves rather than bundle. If Mars later wants every clip variant named, the library build can split `animation_variants` into numbered names; the model supports both. |
| D7 | Same name + same category + same anim = **one move** (duplicate entries collapse) | VPW2 menu duplication, not variation: Middle Kick 176/177 and 178/179 are identical entries (same name, category, clip). Treating them as two moves would double-count one animation. |
| D8 | **Supersede funaki.json's single-entry collapse** of multi-entry moves (split into distinct moves per §6.2) | The template collapses Funaki's 6 Middle Kick entries into one entry (anim 22) — losing anims 36, 48, 4216. Mars's rule (every variation a distinct move) + the distinct anims require the split. The template's `vpw2_entries`/`vpw2_move_ids` fields already preserve the raw material, so the split is mechanical. |
| D9 | Variant-only moves enter as the wrestler's moves with **variant provenance, no name suffix**; finisher swaps become **loadouts** | KoC2 variants are costumes/versions of one wrestler (441 variants over 155 wrestlers), not new wrestlers. A name suffix ("STF (Variant 2)") would violate Mars's original-names rule and clutter the library. Loadouts model exactly what varies (the picks), which is what the data shows varying (Chono's finisher swap). |
| D10 | Sig/fin: **pool ≤ 36 + active loadout 5+5+1 + variant loadouts** | Pool cap 36 is 2K26's f2-vector size (not invented); loadout 5+5+1 is Bannon's existing base; max measured special-tier pool is 10 (KoC2 union), so no count extension was needed — only the loadout structure. |
| D11 | Combo linkers are **move references, not slots** | 2K26's 118 linker sets are archetype templates, not per-wrestler slots; Bannon's chains are already reference-based (Moveset DNA). Making them slots would invent a slot type no source game has. References extend automatically with the banks. |
| D12 | Reversals get a **bank (REVERSAL, 20)** instead of staying unslotted | SPEC §2.2 correctly keeps reversals out of 2K26 slots — but "library-only with no address" left them as leftovers (funaki.json `unslotted`). A Bannon-only bank gives them addresses the engine can use as system reactions, without touching the 2K26 shape. Sized from KoC2 (19) / VPW2 (13). |
| D13 | KoC2 Clutch Settings stay **non-slottable setup data** | They are grapple-setup parameters (SPEC §2.2), not moves. No bank; a `setup` block in the moveset. |
| D14 | 2K26-unused slots (41 zero-fill, incl. 325–349) are **usable by Bannon with `compat: 2k26_unused`** | They are inside the 358 address space and empty in v1.06 — free real estate that keeps Bannon's base layer 2K26-shaped. The flag (not the address) carries the compat truth, and export drops them with a report. |
| D15 | The 109 curated view is a **projection, never storage** | SPEC §1.8 keeps the 109 as the playable editor and the 358 as the underlying model. Making the curated view a projection (primary + badge) keeps one source of truth (layers 0+1) and avoids a third copy of every assignment drifting out of sync. |
| D16 | The 21 outside-vocabulary `bannon_slot` values in funaki.json **map to the 109 + banks/roles; no new curated slots** | Adding curated slots for every source-game distinction (ground_sub_head_up vs _legs_up, duck_strike, cut_strike…) would re-create the 358 inside the 109 and defeat the curated view's purpose. The distinctions live in entry fields (`target`, `stance`, `source_category`) and banks. |
| D17 | Numbering order is **source move-ID order** within a game | Deterministic, reproducible at every build, and matches the source game's own ordering (KoC2 860 before 1025; VPW2 174 before 176). |
| D18 | **Export drops banks with a written report, never silently** | Silent drops are exactly the "lost detail" Mars's anti-default principle forbids (MEMORY.md: no lost detail, no silent resets). The report is part of the export. |
| D19 | TBD / unnamed rules stand (SPEC §1.5, §3 step 6) | 5,596 TBD + 887 unnamed 2K26 records enter as ID-only entries; VPW2's 193 unnamed-but-real moves (14 distinct anims) stay out until named from clip inspection (funaki.json precedent: `vpw2_unnamed_slots`). No "TBD" display names, no invented names. |
| D20 | Discrepancies found this session are **flagged in Appendix B, not silently resolved** | The design must not paper over conflicting counts — the next lane to touch each number needs to see the conflict. |

## Appendix B — Discrepancies found (flagged, not resolved)

1. **Differing-variant wrestlers, 24 vs 26.** SPEC §2.1 says "24 of 44 compared
   wrestlers have alternate versions with different movesets". Both
   `side-by-side.json` (`variants_with_different_moveset`, nonzero for 26 of
   44) and a direct recount from `koc2-rosterdb.json` (26 of 44, excluding all
   81 Do-Nothing IDs) say **26**. This design uses 26 (two independent counts
   agree). The SPEC's 24 may come from an earlier build or a different
   exclusion (e.g. variants differing only in taunt/intro slots).
2. **VPW2 "2,543 unique moves" not reproduced.** SPEC §2.1 (K1 lane) says
   2,543 unique VPW2 moves. From the M1 files this session: 934 distinct
   names, 1,039 distinct (name, category), 1,087 distinct (name, anim), 1,101
   distinct anim IDs, 1,617 distinct clip file IDs (attacker + receiver).
   None is 2,543. K1's count may come from the W2 decode (a different source
   than the M1 files) or a different keying. This design uses only its own
   verified counts; the library lane should reconcile 2,543 before citing it
   further.
3. **2K26 base names: 5,352 (SPEC) vs 5,351 (this session).** One-name
   difference, likely a trailing-number regex edge (e.g. a name whose number
   is part of the name). Immaterial to the design; noted for the record.
4. **Slots 325–349 are not literally 0%.** SPEC §1.4 says 0.0% fill;
   `slot_topmoves.json` shows 4 assignments (slot 339: TBD ×1; 340: European
   Uppercut 6 ×1; 341: Arm Wrench Finger Snap 2 ×1; 342: Airplane Spin 3 ×1)
   = 0.02%. "Effectively unused" is the accurate statement; slot 348 is
   present in the file with an empty table.
5. **KoC2 front-clutch mean 26.7 was inflated.** An early pass in this session
   (excluding only move ID 0) gave front-clutch mean 26.7 / max 34. The
   corrected count (excluding all 81 "Do Nothing" IDs, one per category block)
   is mean **21.8** / max **29**; rear clutch corrected from 13.5/24 to
   **11.3/23**; variant-0 distinct moves corrected from 188.2 to **154.7**.
   All figures in §1.3/§2.2 use the corrected counts. Any lane citing the
   uncorrected numbers should re-check.

## Appendix C — Evidence index

Analysis scripts (scratch, `/tmp` — rerun to reproduce every number above):
`analyze_variations.py`, `analyze_part2.py`, plus inline `python3 -c` passes
for the KoC2 Do-Nothing correction, the VPW2 per-situation counts, the
funaki.json vocabulary check, and the cross-game name-collision checks.

| File | What was counted from it |
|---|---|
| `moveset-library-2k/SPEC.md` (§1.4, §1.8, §2, §4) | 358-slot layout, 109-slot comparison, category maps, entry format |
| `moveset-library-2k/pancrase/funaki.json` | Template shape; 51 moves / 38 slotted; `unslotted` overflow evidence; 21 outside-vocabulary `bannon_slot` values |
| `moveset-library-2k/work/vm-data/cam_moves.json` | 14,999 records: variant bases, records per ID, f5 families |
| `moveset-library-2k/work/cam_move_names.json` | ID → names (STF/Clothesline IDs in §7) |
| `moveset-library-2k/work/vm-data/slot_topmoves.json` | Per-slot fill; family spread across slots; 41 zero-fill slots; 3,461 never-assigned names |
| `moveset-library-2k/work/moveset2k.ts` | 109 slot IDs (count verified), 17 categories, 5+5+1 sig/fin, 30-combo system |
| `koc2-vpw2-moveside/side-by-side.json` | 741 / 2,890 / 3,989 summary; pooled per-wrestler counts (mean 173.2, max 197); 26 differing variants |
| `koc2-vpw2-moveside/work/koc2-rosterdb.json` | 155 wrestlers / 441 variants; variant-only moves (1,363 / 495); per-category maxima; Chono STF data; specials (5/variant, union max 10) |
| `bannon-verify-and-complete/lanes/moves-m1/build/assets/moves/vpw2/*.json` (101 files) | 14,118 entries; 394 cross-category multi-anim instances vs 3 same-category; per-situation maxima; Funaki Middle Kick (6 entries, 4 anims) |
