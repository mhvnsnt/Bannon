# D-Lo Brown in WrestleMania XIX — LEAD CLOSED (no slot)

Date: 2026-11-23. Checked by the WMXIX slot-map lane (text-only; nothing downloaded, nothing converted).

## Verdict, plainly

**No slot in the 126 WrestleMania XIX wrestler files is D-Lo Brown — because D-Lo Brown is not in WrestleMania XIX at all.** The lead is closed. D-Lo Brown joins the other 38 missing Bannon characters: he needs a NEW model (Tripo first, per the attire order rule), not a pull-in.

## Why this is settled, not a guess

1. **The official roster says so.** THQ's official playable roster, announced 2003-04-21 (GameSpot): Triple H, The Rock, Stone Cold, Brock Lesnar, Undertaker, Kurt Angle, Hulk Hogan, Rob Van Dam, Chris Jericho, Booker T, Goldust, Rey Mysterio, Edge, Kane, Chris Benoit, Shawn Michaels, Big Show, Scott Steiner, Bubba Ray Dudley, D-Von Dudley, Stacy Keibler, Trish Stratus, Victoria, Eddie Guerrero, Ric Flair, Matt Hardy, Jeff Hardy, Lita, Christian, Torrie Wilson, Batista, John Cena, Hurricane, Randy Orton, Chris Nowinski, Vince McMahon, Stephanie McMahon, Test, Chavo Guerrero, Dawn Marie, Tajiri, Al Snow, Rikishi, William Regal, Lance Storm, Goldberg. Non-playable: Jim Ross, Jerry Lawler, Earl Hebner, Nick Patrick. **D'Lo Brown is on neither list.** GiantBomb's full roster list agrees — no D'Lo Brown. He left WWE in June 2003, before the game's September 2003 release.
2. **The remaining ~24 named characters are fictional.** The game has ~45 playable + ~20 Revenge Mode bosses + 4 NPCs = ~69 named characters. The Revenge bosses are made-up characters (Agent 001, Agent 002, Agent 999, Al Kidou, Bacchus, …), not real wrestlers. No real wrestler outside the official roster hides in them.
3. **No slot→name map exists anywhere to contradict this.** The Western Heart teardown docs are explicit:
   - `western-heart/teardown/wwe-wrestlemania-xix/WRESTLER-IDENTITY-MAP.md` — "Individual slot→wrestler identity needs owner visual ID. Do NOT invent identities." Only slot 000 is confirmed anywhere (Triple H, from `hhh_` textures). Every other slot is PENDING.
   - `western-heart/teardown/wmxix/CANON-CONVERSION.md` §4 — "Only slot 000 carries a confirmed source identity in-repo."
   - `western-heart/teardown/wmxix/wrestlers/EXTRACTION-MANIFEST.txt` — slot numbers and tri counts only, no names.
   - `western-heart/teardown/wmxix/WMXIX-WPRM-DECODE.json` — wrestler-parameter tables; the `name` fields are packed 4-byte codes, not readable names. No D'Lo in it.
   - `western-heart/teardown/wmxix/WIRING-INVENTORY.md` (5,246 lines) — the word "Brown" appears nowhere in it.
   - Code search of the sibling repos `mhvnsnt/wrestling-game` and `mhvnsnt/wrestlemania-xix-mod` — zero hits for an identity map or D'Lo.

## What the 126 files actually are (for the record)

- `wwe-wrestler-models/wmxix/wrestlers/` is an exact mirror of `western-heart/teardown/wmxix/wrestlers/`: same 78 slot folders (000–059 except 021, 081–085, 090–097, 099–102, 110) and the same `EXTRACTION-MANIFEST.txt` (11,583 B in both). 126 OBJs, 62,034 verts, 44,233 tris across those 78 slots.
- 111 slots exist in the game (000–110); 34 slots have no mesh at all (021, 060–080, 086–089, 098, 103–109 — textures only).
- Slots 047–059 are byte-identical copies of slot 000 (Triple H) — duplicates, not distinct wrestlers.
- The only confirmed identity in the whole set is slot 000 = Triple H.

## Consequence

- D-Lo Brown (Bannon canon "Low Rider") stays on the missing list: 39 characters with no model anywhere (34 procedural-only roster + 5 canon, D-Lo among the 5).
- Do NOT re-open this lead. The only way a WMXIX slot could ever be D'Lo Brown is if the official roster record itself were wrong — it is not, and two independent roster sources agree.
- Next step for D'Lo Brown: new model, Tripo first (attire order rule: Tripo → 2K26/2K mods → lesser quality). No WMXIX file to pull.
