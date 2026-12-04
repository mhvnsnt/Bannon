# Handoff — Cross-game pull-in lane (attires)

Owner order (2026-11-23 ~10:53 EST): get everything landed, nothing held hostage.
Plain words. Owner directive 2026-11-23 08:20 EST: check every other game for
models for the missing characters. Attire order rule (owner decision, every
character): **(1) Tripo models FIRST (forefront, default/first attire),
(2) then 2K26 and 2K mod models, (3) then all lesser-quality stuff last.**

## What this lane did
- **ZERO of the 39 missing characters has a model in any other game** — ~2,960
  files inventoried (Western Heart 105 GLBs/38 chars, AshLanev2 30, WMXIX 126,
  No Mercy 2,700 meshes) and the 39 are Bannon-originals (Gnarly coven, Corporate
  Structure, Independent Variables) — they need NEW models made, Tripo first, not
  a pull-in.
- AshLanev2 alternates (Onyx corset/straightjacket/street, Cain snakeskin, Maime
  tattered, Cody sober/stressed, Bannon muscular) are ALREADY in Bannon's models
  folder — they just need slot assignments.
- 45 web-only characters get models from the PR #424 merge.
- Still missing: 39 (34 procedural-only roster + 5 canon: Andre the Giant, Brick
  Luster, D-Lo Brown, Dude Love, Rey Fenix).
- The 39 roster names (34): Aaron Reiner, Big Cash, Chainmail, Chief Red Cloud,
  Drake Vane, Finn Mac, Grixf, Jett Gnarly, Judas Messiah, Relampago, Trueno, Luna
  Gnarly, Mokk Gnarly, Mr Zero Point, Pretty Flacko, Razor Gnarly, Rey Fuego,
  Ronald Slump, Ronald Slump Jr, Spike, Tank Shackle, The Bad Gal, The Boulder,
  The Dogg, The Matador, The Phoenix, The Repetition, The Saint, The Thinker,
  The Velocity, Tightrope, Toxin, Vato, Yorkshire Grit.
- **D-Lo Brown lead CLOSED 2026-11-23 08:50 EST: NOT in WrestleMania XIX at all**
  — THQ's official roster (45 playable + 4 NPCs, announced 2003-04-21) has no
  D'Lo; he left WWE June 2003 before the September 2003 release. No slot→name map
  exists anywhere (only slot 000 = Triple H confirmed; slots 047–059 are
  byte-identical copies of slot 000; 34 slots have no mesh at all). The
  wwe-wrestler-models folder is an exact mirror of the Western Heart teardown's
  wrestler folder. **Do NOT re-open this lead.**
- 492 `candidate` characters in model_sources.json are proposals the owner has not
  approved — NOT counted as missing.

## What is landed vs what is still workspace-only
- The attire order rule doc is staged in Bucket D
  (`assets/models/ATTIRE_ORDER_RULE.md`) — ready for the parent to push.
- Workspace records: `~/workspace/bannon-attire-pull/pull-in-manifest.md`,
  `~/workspace/bannon-attire-pull/dlo-brown-wmxix.md` — staged as docs by the
  land-everything sweep.
- Owed follow-ups: 15 AshLanev2 characters (Aaron Ruben, Brutus, Cipher, Echo,
  El Toro de Oro, Hall Nighter, Hollow, Kobra, Maime, NPC Finxsse, Onyx, Sombra
  Negra, Stan Combs, Static, Stickup) have real files in Bannon but NO entry in
  model_sources.json mapping them to AshLanev2 (mapping entries, not files);
  No Mercy `no-mercy/models/manifest.json` (2,700 meshes) was NOT read (could add
  attire-part mappings for the 14 No Mercy-mapped Bannon characters — all of whom
  already have models). DOA4 carved GLBs: character mapping not established,
  not chased.

## Next step
Push Bucket D. Then the 39 missing characters join the new-model queue (Tripo
first). Then the 15 AshLanev2 mapping entries + the No Mercy manifest read.

## Owner rules that apply
- Tripo first, then 2K26/2K mods, then lesser quality — every character, no exceptions.
- Do not re-open the D-Lo Brown / WMXIX lead. It is closed.
- Do not count unapproved `candidate` characters as missing.
