# Bannon Career Mode — RPG, in Parallel with Story Mode

Owner order 2026-11-22. Workspace-only drafts — nothing merged, appended, live, or deployed.
Base: Career/GM/Universe record (`bannon-career-gm-universe-100.md`) + reconciled match file
(`bannon-story-mode-all-matches.md`): 223 fought matches — Book 1: 16, Bk2: 15, Bk3: 51,
Bk4: 48, Bk5: ~73, Bk6: 20, Bk7: 0. Class A playable-now-live / class B buildable-as-chapter /
class C not-yet. Count flag: the brief said 104 playable / 28 not-yet; the reconciled file
counts ~107 class-A / ~29 class-C (~91 B agrees). Do not quote 104/28 as verified until traced.

## 1. What was built (Lane 1 — RPG bricks)

`bannon-career-rpg-lane1.js` (43,601 B, `BANNON_CAREER_RPG`, `node --check` clean, also loads
as `window.BANNON_CAREER_RPG`), test `bannon-career-rpg-lane1.test.cjs`: **15 tests, all passing,
exit 0**. Full design in `bannon-career-rpg-lane1.md`. Built on the prior `BANNON_CAREER_MODE`
brick (creation + basic tick), not a replacement.

- Pick-any-character: all 86 book-named people + explicit custom character.
- Attributes 1–99, face/heel division.
- XP/levels + 1 skill point per level-up; skills = the 5 attributes.
- Relationships/rivalries on only the 5 named UNI_Actions (Disrespect, Ambush, Attack, Brawl,
  Reversal); 162 of 167 UNI_Action names still missing.
- Pivotal forks P1/P2/P3/P4/P6 from the modification plan §3.4, winner-path vs loser-path
  branching with branch objectives. P5 refuses BLOCKED (cut, not invented).
- Weekly calendar on the 9 verified shows, era-gated: Bk4 = UNLOCKED + CIPHER, Bk5 Act I =
  5 shows, Bk5 post-Crash = IRON + VOGUE; 21 book events listed undated (0 dates in hand).
- Training: generic training + the 13 Performance Center drills listed by name (contents missing).
- Injury countdown, owner-set-only money ledger, fame 0–100, level-gated unlock slots.
- All Bannon-defined numbers are labelled Bannon-defined, never 2K26 values.
- Every system refuses rather than invents when a value is not in hand (roster, GM, budget,
  drill contents, MyRISE chapters, subtitles, RTR, perks, injury risk).

### RPG numbers proven (4 weekly ticks each)

- Bannon (Marquis), protagonist: 105 XP, level 2 (5 XP into L2), record 3–1, fame 17,
  1 skill point (strength 70→71), 1 unlock.
- Atlas Vance, rival: 95 XP, level 1, record 3–1, fame 17, 0 skill points.
- Maime, manager/non-wrestler: 60 XP (4 promos × 15), level 1, record 0–0, fame 12.
- Finxsse, multi-roster: 95 XP, level 1, record 3–1, fame 17, assigned across 2 eras
  (Bk4 UNLOCKED → Bk5 Act I NWC).
- Test Rookie, custom: 65 XP, level 1, record 1–2, fame 9.
- Fork proof (P2, two fresh Bannon careers): low-blow → heel, branch heel-champion-hollow,
  Atlas −15, winner-path, XP 35; lose-clean → face, branch face-ally-atlas, Atlas +25,
  loser-path, XP 20; objectives differ (avoid-a-defence vs COMEBACK).
- Injury: 2 weeks out blocks matches; 2 match-free weeks clear it.
- Money: owner-set 5000 → spend 1000 → earn 500 = 4500.
- Refusals proven: unknown person (John Cena, Nobody McFake), missing GM (JPCW tick without
  an owner-appointed GM → BLOCKED; only UNLOCKED has a named GM, Cody Callahan), missing
  roster (0 of 18 brands fully named → BLOCKED), missing budget (spend with no money →
  MISSING), drill contents, MyRISE chapters, career/promo subtitles, 2K26 RTR, 2K26 perks,
  injury risk (all MISSING).

## 2. Parallel structure (Lane 2)

Saved to `bannon-career-parallel-lane2.md` (workspace-only, not merged, not live).

Story Mode and Career Mode are two different games on one shared world. Story Mode retells
the books in order with fixed outcomes — you relive each match as either participant.
Career Mode is a career through the same world as any of the 86 book-named people
(MDickie style), where heel/face decisions and pivotal choices change how you get there.
They share everything built once: the ~223 reconciled matches, the arenas (AWE, JPCW,
The Core, Labyrinth, Level 99, Pit, Temple, Banyan Ring), the 9 weekly shows, the 12 named
belts, the 33 match types, promos, drills, and cutscene pipeline. They diverge on four
things: fixed vs chosen outcome; who is playable in a given match (Story: anyone in the
book match; Career: only matches your picked character is in — the rest sims or plays in
Universe around you); what a win unlocks (next book chapter vs XP/levels/titles/alliances);
and non-match chapters (debates, promos, the handover scene) that Career must support.
Career is not a second Story Mode, and book matches are not MyRISE values.

### Act map

- Act 1 = Book 1, Face Run vs Heel Run with the betrayal as hinge (the two MyRISE division
  storylines).
- Act 2 = Book 2, champion who won't defend, Pure Rules vs Atlas, Babel crane.
- Act 3 = Book 3, JPCW title carousel, Chamber, then handing JPCW to Saito and founding
  The Core.
- Act 4 = Book 4, Labyrinth as a career ladder, one Key per layer, 50-person Turmoil finale.
- Act 5 = Book 5, THE CRASH Admin Keys, King of the Pit, deposing President Slump.
- Act 6 = Book 6, medallion hunt, Presidential Debate (promo, not a match), 40-man Rumble
  for the Throne, 60-min Iron Man.
- Act 7 / NG+ = Book 7, unplaced — boundary question (Career vs God Within).

### Per-act match mapping (Story-canon vs Career-playable vs sim-only)

From the reconciled file — Bk1 16 (A 11, B 1, C 4), Bk2 15 (A 5, B 9, C 1), Bk3 51
(A 38, B 10, C 3), Bk4 48 (A 13, B 35, C 0), Bk5 ~73 (A ~33, B ~26, C ~18), Bk6 20
(A 7, B 10, C 3), Bk7 0 matches + 1 boss encounter. Per act the lane file lists which
matches are Story chapters, which are Career-playable for each proven archetype
(protagonist Bannon, rival Atlas, journeyman Finxsse, manager Maime, queen Tyneshia —
plus custom character, D1 open), and which are sim-only until live multi-man lands
(all 91 B-class). Act 4 is the most sim-gated (35 of 48); Book 3 is the widest Career
act (JPCW, 16 named); Act 4 is Maime's biggest act (6 B-class chapters); Book 6's
Hitman has the most playable matches (3).

15 divergence-point matches flagged ★ where the loser winning changes the next chapter:
Life in Limbo, the Triple Threat title, Pure Rules, the crane, the Chamber, founding
The Core, Loser-Leaves-JPCW, War Games (both), King of the Pit final, Pink Slip wipeout,
deposing Slump, the 40-man Rumble, and the Iron Man.

### Divergence / owner calls owed (flagged, not decided)

Central one is L1 — when you win as the book loser (Story Change History) or take the
other fork (Career pivotal choice), does the game rejoin canon at the next chapter, or
branch into alternate history? That decides whether ★ matches need one chapter file or
a branching tree plus a timeline/flag system. Also carried: D1 created vs roster pick,
D2 shared match pool or separate, D3 NG+ in Career vs God Within, D4 the two storylines,
D5 M/F overrides, D6 Limbo/Isolation rules, D7 Zero Point's death, D8 handover as
Career/GM/both, D9 4-vs-7 gatekeepers, D10 Tower identity, D11 voice casting, D12 theme
briefs, D13 preface as Career opening, D14 Career calendar, D15 post-story loop, D16 LP
as stats, D17 PreviousYear. New from this lane: L2 count discrepancy, L3 combat-inventory
unit, L4 sparring tests + Book 7 boss encounter.

### Combat inventory dependency (not re-grepped)

The ~223 count is fought matches only and explicitly excludes brawls, segments,
outline-only slots, duplicates, sparring, and the boss encounter. A full combat inventory
(backstage brawls, gauntlets, Rumbles, group fights) will push the total up, grow B-class
most (per-stage/per-elimination splitting), and change the Career-playable columns more
than the Story-canon columns — but only by owner ruling for C-class promotions (unnamed
opponents, missing outcomes stay blocked), and it does not change live playability, since
everything multi-man is sim-first until the live multi-man engine lands. No file named as
a full combat inventory was found in the workspace, so its counts were not read here;
§3 tables must be re-run against its unit definitions (match vs stage vs elimination)
when it lands.

## 3. Pull-in inventory (Lane 3)

Saved to `bannon-career-pullin-lane3.md`; brick `bannon-career-pullin.js` (495 lines) +
test `bannon-career-pullin-test.cjs` — **79 passed, 0 failed**, `node --check` clean on both.
Headline: **no RPG system scores 2 — 10 score 1, money scores 0.**

### WWE 2K26 — in hand
MyRISE structure only (2,451 CurrentYear files, CareerChapters, CareerPivotalChoiceOverride
M/F, Prototype 26, PreviousYear 24, CareerHUB); Performance Center 13 drills listed; promos
11 files listed; CutsceneAssembly refs (12,728 files); Sdb 714,104 strings decoded + wired +
live (the only score 2); MyGM 479 stars + 63 phrases decoded; Island OrionRewards 861 rows
decoded; `BANNON_CAREER_MODE` brick (pick-any-character, attrs 1–99, face/heel,
Bannon-defined XP ladder, 116 tests). **Wired this lane:** nothing new from 2K26 values —
there are none to wire; the brick delegates MyRISE chapters, career subtitles, and RTR to
the Career brick's MISSING refusals. **Blocked:** chapter contents, all 13 drill contents,
Subtitle_Career 19 KB, Subtitle_Promo 329 KB, CutsceneAssembly contents, GhostWriter 22
files (score 0, ~500 KB, cheapest pull), MyStats_Database.db 139 KB, Island Story_*/Ranks/
Prestige/XP/TowerMode/Events/Badges/Subtitle_Orion (NO SOURCE anywhere) — all need VM/CAK
extraction and the VM was at 100% disk on 2026-11-20.

### Wrestling Empire / MDickie — in hand
Decompiled C# in repo (DFOGOCNBECG 92,013 lines / 379 methods, NEGAFEHECNL 35,595 lines,
move DB 2,240 lines); resolver numbers 10,000 HP, pain 0–10, adrenaline; career/booker/
roaming design (finances, health/sleep/diet, politics, retirement, Spirit meter, 5-star
formula factors); WECCL rules list. **Wired:** `mdickieHealth` / `applyDamage` / `setPain`,
Spirit 0–100 (full = finisher). **Blocked:** PR #140 open, stacked on #120, Mars reviews
first; no WE game copy (the $19.99 Steam purchase is an open owner decision, not bought);
no WE clip bank — Unity Animator pipeline not built; finances/health/sleep/diet numeric
values not decoded.

### VPW2 / AKI — in hand
98 wrestlers, 14,118 moves, 6,291 clips (1,101 used by movesets), names + IDs; 15
converted clip JSONs in workspace (523 frames); Spirit Meter rule; No Mercy branching
stories (7 belts); recomps v0.3.2 GPL-3.0 on disk, unbuilt. **Wired:** Spirit meter; VPW2
dive-clip registry listing only Frog Splash damage 25 and Superplex damage 22 as verified
— playback refuses. **Blocked:** PR #128 open/unmerged, Mars reviews first; NPY → Bannon
clip conversion + skeleton retarget don't exist (VM-only).

### Tekken — in hand
383 clips, PARTIAL for all 383 (230 T3 + 96 T7 + 54 DW + 3 MADE); King .tkmvst 15.7 MB /
2,787 moves, artifact-only. **Wired:** Rage flag only (`setRage`); bonus refuses.
**Blocked:** no receiver or root x/z for any of the 383 clips; King artifact expires
~2027-02-19 with no durable home decided; recomps unbuilt.

### WWE 2K19 — in hand
973 clips in Bannon format (FULL 3 / PARTIAL 138 / GAP 34 over 175 moves), 279 YANM clips;
Payback / Towers Gauntlet-Steps / 5-star / Buzz concepts. **Wired:** Towers Gauntlet/Steps
tracker only (steps caller-supplied). **Blocked:** PR #148 (root motion) + PR #147 (viewer)
need Mars review; PAC unpacker missing from every repo and must be re-ported before the
285 MB packs can be used; Payback/5-star/Buzz values not decoded.

### WWE 2K14 — in hand
wwe2k14-recomp v1.0.1 BSD-3-Clause on disk, unbuilt; Rivalry Manager rules + 8 PPV themes.
**Wired:** `rivalry2k14` (weeks caller-supplied, theme must be one of the 8). **Blocked:**
recomp unbuilt — needs owner's own game + Title Update 1.0.3 + build machine; no 2K14 game
files or decoded values in hand.

### Def Jam — in hand
Vendetta recomp v0.7.3 + FFNY HCTP recomp v0.3.7, both GPL-3.0, on disk, unbuilt;
5 fighting styles; money-upgrades-attributes rule; two-layer health rule. **Wired:**
`defJamStyles` (pick 1–3 of 5) and `defJamHealth` (consciousness recovers capped by
wellness; 100 caps Bannon-defined, labelled). **Blocked:** no retail copy/ISO; money
amounts and upgrade rates not in hand (money upgrade refuses); recomps need owner's
SLUS-20639 disc + build machine; GPL code must not be vendored into a closed build
without a licence decision.

### King of Colosseum II — in hand
Raw files in WH PR #1814 (81,672 files, 4 ISOs); Match Maker dual-goal design, Audience
rubric categories (9), Dojo concept — design only. **Wired:** Match Maker goal tracker,
rubric category list, Dojo slot — all caller-supplied, no values. **Blocked:** 0 decoded
— MVS bitstream uncracked (longest pole; ELF MotionBase loader xref 0x1189B8 or
known-plaintext, no candidate plaintext identified), then file 01999; do not schedule
KoC2 clips before the MVS decode lands.

### Fire Pro — in hand
Specs + CPU Logic shape only; no game, no teardown, no decomp, no clip count anywhere.
**Wired:** `fireProLogic` slot taking caller-supplied {situation: 0–100} percentages
(tables themselves MISSING). **Blocked:** inventory first (count moves with real animation
data vs logic-only); PWGR repo URL/licence unverified; Parts Craft $29.99 not bought.

### Also wired this lane
HCTP body-part damage (fresh→blue→red, head red = bleed); 2K16 personality slot +
injury-as-storyline driver flag; Performance Center drill logging for the 13 named drills
(+10 XP at the Career brick's Bannon-defined training rate); KoC2 rubric/Match Maker
trackers; full per-source/per-system registry (`inventory`/`scores`/`missing`).
**Refusals checked in tests:** money, MyStats, Def Jam money upgrade, weight check, KoC2
audience scoring, Payback, 5-star, Buzz, Rage bonus, VPW2/Tekken clip playback.

### Caveats
Money is the only 0 and has no decode path named yet — it needs either a MyGM currency
decode or an owner-set number. The second SDK batch in `bannon-sdks-free/` was stopped by
an execution-risk check and is NOT verified — nothing from it was counted. Owner decisions
D1/D3/D4/D5/D8/D14/D16 remain open and were not decided here.

## 4. Still blocked, in plain words

1. Live play is 1v1 only — all 91 B-class sim-first, no fresh phone census.
2. Rosters: 0 of 18 brands fully named — owner must pick an era snapshot (Bk3 / Bk4 /
   Bk5 Act I / Bk5 post-Crash / Bk5 Pt 2); 13 people sit on two-plus rosters across eras.
3. GMs for 8 of 9 weeklies — owner must appoint them; only UNLOCKED has a named GM
   (Cody Callahan).
4. MyRISE chapter contents — 2,451 files inventoried, words inside unextracted .jsfb
   files; needs VM extraction and decode (disk-gated).
5. All 13 Performance Center drill contents — list only, needs VM extraction.
6. Budget/currency — no values exist in any source in hand; needs decode of the currency
   tables or an owner-set number. Money is the only RPG system at score 0.
7. Perk values, 162 of 167 UNI_Action names, Career/Promo subtitles, RTR/CutsceneAssembly
   contents, GhostWriter (22 files), MyStats DB — all missing, all need the VM/.jsfb
   extraction.
8. PPV dates — 21 book events listed, 0 dates in hand; do not assign one without a source.
9. No StoryMaster/CareerMaster, chapter files, objectives engine, or subtitles exist;
   Tier 0 brick not appended (0 occurrences in the live build); Book 4/6 TXT lines not
   re-grepped; no 2K22–25 Showcase files anywhere; God Within foundation PR #186 open.
10. Count gap flagged, not resolved: 104 playable (brief) vs ~107 class-A (reconciled file).
