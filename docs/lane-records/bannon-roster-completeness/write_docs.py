#!/usr/bin/env python3
"""Generate the three roster-completeness docs from the verified gap/audit data."""
import json
from collections import Counter

W = 'parsed/'
gap59 = json.load(open(W + 'gap_59.json'))
gap127 = json.load(open(W + 'gap_127.json'))
gap481 = json.load(open(W + 'gap_481.json'))
gaphunt = json.load(open(W + 'gap_hunt.json'))
audit = json.load(open(W + 'audit.json'))
joints = json.load(open(W + 'glb_joints.json'))
branches = json.load(open(W + 'branches.json'))

STATUS_LABEL = {
    'IN_V2': 'IN V2', 'IN_REPO_PR': 'IN REPO (PR)', 'IN_REPO_UNWIRED': 'IN REPO, UNWIRED',
    'ON_DISK': 'ON DISK', 'IN_FLIGHT': 'IN FLIGHT', 'STOCK': 'STOCK (2K26)', 'STOCK_BLOCKED': 'STOCK-BLOCKED',
    'HUNTED_DEAD': 'HUNTED-DEAD', 'NEVER_HUNTED': 'NEVER HUNTED',
    'BLOCKED_MARS': 'BLOCKED (Mars)', 'NO_MODEL_NEEDED': 'NO MODEL NEEDED',
    'LOW_MODEL': 'LOW MODEL', 'UNDECODABLE': 'UNDECODABLE', 'HAS_SOURCE': 'HAS SOURCE',
    'NO_MODEL': 'NO MODEL', 'WITHDRAWN': 'WITHDRAWN',
}

def md_table(rows, headers):
    out = ['| ' + ' | '.join(headers) + ' |', '|' + '|'.join(['---'] * len(headers)) + '|']
    for r in rows:
        out.append('| ' + ' | '.join(str(c).replace('|', '/').replace('\n', ' ') for c in r) + ' |')
    return '\n'.join(out)

# =====================================================================
# DOC 1 — ROSTER GAP LIST
# =====================================================================
c59 = Counter(g['status'] for g in gap59)
c127 = Counter(g['status'] for g in gap127)
c481 = Counter(g['status'] for g in gap481)
ch = Counter(g['status'] for g in gaphunt)
need59 = [g for g in gap59 if g['status'] not in ('IN_V2', 'IN_REPO_PR', 'NO_MODEL_NEEDED')]
need127 = [g for g in gap127 if g['status'] not in ('IN_V2', 'IN_REPO_PR')]

doc1 = []
doc1.append('# Roster Gap List — who still needs a model')
doc1.append('')
doc1.append('**Date:** 2026-11-21 (snapshot ~09:05 EST) · **Branch snapshots:** web-upgrade `2bf2c80e`, PR #198 `5a4c89fe`, PR #215 `4e0a5ff6`, PR #216 `8aab82c9`, PR #221 `391d1a26` (Miz re-wire), PR #222 `a2414301` (Sting rigged), integration `d47ebc26` (live v2).')
doc1.append('')
doc1.append('Every status below was re-derived from the branches, the on-disk inventory, and the hunt lists — NOT from PR #172\'s model-mapping (stale, 2026-11-20) and NOT from the hunt lists\' 2026-11-20 "no model anywhere" claims, which predate waves 2/3a/3c. "Has a model" means a real GLB wired as the character\'s default (or on a PR branch waiting to merge). A low-poly VPW2 model or an undecodable KoC2 source does NOT count as having a model.')
doc1.append('')
doc1.append('**Mars\'s routing rules in force:** STOCK-FIRST (2026-11-21 ~08:36) — pull from the 2K26 game files first; mods only for what is genuinely not in the game. Drive is NOT a model source (same message) — it is storage, not a hunt target; the Drive pull lane is closed. The 2K26 stock audit (branch `muse/2k26-stock-audit`, nothing pushed yet as of ~08:35) will re-route many "never hunted" entries to stock pulls.')
doc1.append('')
doc1.append('## Headline counts')
doc1.append('')
doc1.append('| Population | Total | Has a real model | Still needs one |')
doc1.append('|---|---:|---:|---:|')
doc1.append(f'| 59 roster (roster.json) | 59 | {c59["IN_V2"] + c59["IN_REPO_PR"]} in the game | {len(need59)} |')
doc1.append(f'| 127 moveset keys (the playable roster) | 127 | {c127["IN_V2"] + c127["IN_REPO_PR"]} | {len(need127)} |')
doc1.append(f'| 481 canon names | 481 | 8 with a convertible source; 127 low-poly only; 344 undecodable | 471 need an upgrade or a decode; 2 have no model anywhere |')
doc1.append(f'| Hunt targets (Part A 34 + Phase 2 24 + forms 2 + pending/withdrawn) | 63 | {ch["IN_REPO_PR"]} landed on PR branches | {ch["NEVER_HUNTED"]} never hunted · {ch["IN_FLIGHT"]} converting · {ch["ON_DISK"]} on disk · {ch["STOCK"]} stock route · {ch["STOCK_BLOCKED"]} stock-blocked |')
doc1.append('')
doc1.append('**The 59 roster is nearly done: 46 of 59 have a real model in the live v2 build, and only 12 still need one** (11 originals with no real-person basis + Sombra Negra, whose GLB is in the repo but not wired). **The playable roster is the gap: 73 of 127 moveset characters have no real model** — 54 never hunted, 6 blocked on Mars\'s ruling, 5 converting, 4 on disk, 1 on the stock route, 1 stock-blocked (Fenix), 1 unwired, 1 hunted-dead (mod; stock status TBD).')
doc1.append('')
doc1.append('## Tier 1A — the 59 roster')
doc1.append('')
doc1.append('Status key: **IN V2** = wired in the live build · **IN REPO, UNWIRED** = GLB in the tree, no defaults row · **NEVER HUNTED** = no model, no hunt · **NO MODEL NEEDED** = test prop. Moveset = has an entry in `assets/moves/roster_movesets.json` (127 sets).')
doc1.append('')
rows = [[g['key'], g['name'], STATUS_LABEL[g['status']], 'Y' if g['has_moveset'] else 'N', g['note']] for g in gap59]
doc1.append(md_table(rows, ['Key', 'Name', 'Status', 'Moveset', 'Note']))
doc1.append('')
doc1.append('**The 12 still needing a model:** Cierra, Marquis, Nexus Prime, MDickie Legend, Vince M, Brisk CJ, Blue P6, Red Cloud, Cassian Thorne, Sombra Negra (GLB exists, needs wiring), Solaris Justice, Karma. All but Sombra Negra are originals — their route is Tripo3D/build, not a mod hunt. Red Cloud has a book match (481 #147 Nakota, KoC2 undecodable) — the KoC2 decoder or a Tripo3D build. Solaris Justice is a Bannon palette variant, not a new character. Training Dummy ("Crash Dummy") needs no model — procedural is its nature.')
doc1.append('')
doc1.append('## Tier 1B — the 127 moveset keys (the playable roster)')
doc1.append('')
doc1.append('The select screen lists the moveset registry, not the 59 — this is the roster the player actually sees. "Has a model" counts a model under the character\'s own key OR its mapped model key (e.g. VATO via SCOTT_HALL).')
doc1.append('')
rows = [[g['key'], STATUS_LABEL[g['status']], g['note']] for g in gap127]
doc1.append(md_table(rows, ['Key', 'Status', 'Note']))
doc1.append('')
doc1.append('**In-flight characters with NO moveset at all (not in the 127):** Gorgon, Big LG (Gallows), Jack Crippler (Benoit), The Secretary of Defense (JBL), Maroon (Farooq), La Flame (Travis Scott), Agent Smith (Will Smith), Devon Trust (Elon Musk). Their models are converting or on disk, but they have no moveset entry — when the models land, they will fight with 4 generic archetype moves unless movesets are authored. Same for the 23 audited wave characters with no moveset (see the wiring audit).')
doc1.append('')
doc1.append('## Tier 2 — the 481 canon names (summary)')
doc1.append('')
doc1.append(f'| Status | Count | What it means |')
doc1.append('|---|---:|---|')
doc1.append(f'| UNDECODABLE | {c481["UNDECODABLE"]} | KoC2 source present, not decodable yet — needs the KoC2 decoder. (The KoC2 games themselves now play via the repo player + Cloudflare tunnel; the MODELS still need the decoder.) |')
doc1.append(f'| LOW MODEL | {c481["LOW_MODEL"]} | VPW2 low-poly model in the repo — needs an upgrade to a real model. |')
doc1.append(f'| HAS SOURCE | {c481["HAS_SOURCE"]} | HIGH/MEDIUM-tier source model — convertible with the current pipeline. |')
doc1.append(f'| NO MODEL | {c481["NO_MODEL"]} | No model anywhere. |')
doc1.append('')
doc1.append('The 481\'s gap is **upgrade/decode, not absence**: only 2 of 481 have no model anywhere. 471 need an upgrade (127) or a decode (344). The full per-entry table is in [ROSTER_GAP_481.md](ROSTER_GAP_481.md). Note the 481 barely overlaps the playable roster — none of the 23 JOEMASHUPS mods and none of the hunt targets are in it (it is mostly Japanese/AKI rosters).')
doc1.append('')
doc1.append('## Tier 3 — the hunt lists')
doc1.append('')
doc1.append('Part A (34 wrestlers, 2026-11-20) + Phase 2 (21 non-wrestlers + 3 addenda) + the two Slade forms (Mars 2026-11-21 ~08:46). Status TODAY — the 2026-11-20 list said all 34 had "no model anywhere"; 14 of them have landed since.')
doc1.append('')
rows = [[g['canon'], g['real'], STATUS_LABEL[g['status']], g['note']] for g in gaphunt]
doc1.append(md_table(rows, ['Book character', 'Real person', 'Status', 'Note']))
doc1.append('')
doc1.append('## In-flight waves (nothing pushed yet — branch check 2026-11-21 ~08:35)')
doc1.append('')
doc1.append('| Wave | Contents | Branch |')
doc1.append('|---|---|---|')
doc1.append('| 3b | Hunt B/D mods (10) — manifest unpublished; on-disk orphans (Matt Hardy, Penta, Animal, Priest, Ospreay FKR, Chyna, Muta, Abyss, Khali, Shane AE, Jericho 12, Funk, Miz 09) are presumed here | _not pushed_ |')
doc1.append('| 3d | Benoit x2, Gallows, JBL, Acolytes 99 (Farooq + Bradshaw), V Pack, Viscera 1999, Funk | _not pushed_ |')
doc1.append('| 3e | Jeff Hardy, Lita, Road Dogg, Stephanie 2002, Triple H + Steph WM16 | _not pushed_ |')
doc1.append('| 3f | Lane 4: Bret WM12 + Bret 97, Goldberg 98, Edge 9-pack + Edge 00 + Edge camo, Shane KOTR 99, Gangrel GFX (entrance-only) | _not pushed_ |')
doc1.append('| 3g | Young Ric Flair Starrcade 87 (Donny Jr.\'s true default) + Titus Complete Port Pack 2K25 (2 attires) | _not pushed_ |')
doc1.append('| fenix-stock | Rey Fenix — VERIFIED NEGATIVE 2026-11-21 ~08:55: the .mcd is NOT in any accessible VM file (0 hits across bf01/bf03/bf50/bf52/bf90 + all 4 extracted subsets). RECOVERY RUNNING: FitGirl unpack lane spawned ~09:02 (streaming, missing CAKs first — full bf02 + Tier 4, the Fenix/Batista path; fg-04.bin missing, lane must determine what it holds; unarc not on VM PATH). VM disk recovered to 20G free ~08:58. The Steam route still needs Mars\'s ruling (conflicts with his standing "2K26 NOT from Steam" rule). Full record: ~/workspace/bannon-fenix-stock/FENIX_SEARCH.md | `muse/fenix-stock-2k26` _not pushed_ |')
doc1.append('| matt-bloom-hunt (Lane 6) | Tensai + Matt Bloom + A-Train + Prince Albert (all attires) + Giant Bernard — most recent mod/game version, 2K26 → 2K25 → back. Hunt C found 0 A-Train mods on PWM/GameBanana; Lane 6 covers all names + more sources + the stock audit cross-check | hunt running (~/workspace/bannon-direct-downloads/) |')
doc1.append('| 2k26-stock-audit | Full 2K26 stock roster incl. MyFACTION personas + DLC — maps who is already in the game so mod hunts stop chasing them | `muse/2k26-stock-audit` _not pushed_ |')
doc1.append('| batista-stock | Batista from the VM CAKs (El Toro de Oro attires) — via the FitGirl unpack lane (missing CAKs first, the Fenix/Batista path), NOT the PWM mod pack (route closed by Mars 08:36) | unpack running |')
doc1.append('')
doc1.append('## Hunted-dead (mod route closed)')
doc1.append('')
doc1.append('- **X-Pac** — 6-pack Mega, 37 empty folders. Stock status TBD by the 2K26 stock audit.')
doc1.append('- **Billy Gunn (mod)** — Mega shell, zero files. STOCK FALLBACK: in the 2K26 stock roster, slot 317 — stock pull, not dead.')
doc1.append('- **Rey Fenix (mod)** — Mega -16 three times. Stock route BLOCKED (see the fenix-stock row above): .mcd verified not in any accessible VM file; needs Mars\'s ruling (Steam vs FitGirl recovery) + VM headroom.')
doc1.append('- **Will Ospreay G1 Supercard** — Mega -16. Covered by the FKR alternate (on disk).')
doc1.append('- **Sting "Many Faces" 2K25 (Jeb)** — Drive 404 (deleted). Covered by the WTF 2K23 set (7 GLBs, PR #222).')
doc1.append('- **Will Ospreay 2019 attires** — MediaFire, needs Mars\'s approval to retry (card timed out). Nice-to-have; FKR covers Ospreay.')
doc1.append('- **GTA x7 (Ryu Hayabusa, Will Smith MIB / Mike Lowrey / 01, Travis Scott, Trump Pack, Musk)** — exist on gta5-mods but NOT downloaded (browser-only, approval cards timed out 3x). Download IDs known for MIB, Travis, Ryu. Needs a healthy browser session or Mars\'s approval to retry.')
doc1.append('- **Batista Pack (PWM mod)** — route CLOSED by Mars 2026-11-21 ~08:36 (stock-first; Drive is not a model source). Batista goes the stock route, queued after Fenix.')
doc1.append('')
doc1.append('## Blocked on Mars\'s ruling (do not hunt)')
doc1.append('')
doc1.append('The Vandal (Hogan echo, mixed evidence), The Butcher (may BE Jack Slade), The Drifter (Elias echo weakened, leans filler), Shackle III / Air Jordan (Jordan tag confirmed in the books — NBA 2K source if Jordan-based), The Celtic Fury (Sheamus echo), Zenith (Misawa finisher), Petrenko (Volkoff echo), The Jester (planning-passage only), Kid Glide (on-screen, no basis), The Cubist (no person basis), Finxsse (style-basis question — has a model; the question is only Lesnar + Guerrero attires), Iron Tusk → Road Warrior Hawk (pending confirmation). Full evidence in HUNT_LIST.md Part E + HUNT_LIST_PHASE2.md Part D.')
doc1.append('')
doc1.append('## Era expansion (have a model, get more — Mars ordered + standing rule)')
doc1.append('')
doc1.append('Hall Nighter (HBK), Triple X (HHH), Vain Abel Elias (Kane), Cain Elias (Undertaker), Kiko Tanaka (Muta — Muta 05 on disk), Sombra Negra (Priest 25 on disk), El Toro de Oro (Batista — stock route), The Titan (Abyss + Khali on disk), The Giant (Andre — .mdl needs the converter), Edwin J. Kennedy (Vince — low priority), Stan Combs (one good Diddy mod as 3rd/4th attire), and the JOEMASHUPS set (more eras per the standing rule; 2000s Edge hunt running for Razor\'s default — Edge 00/9-pack/camo on disk, wave 3f). **Likeness caveat:** Cain Elias, Vain Abel Elias, Kiko Tanaka, and Sombra Negra\'s game GLBs are UNVERIFIED against the real wrestlers — verify before Mars sees them.')
doc1.append('')
doc1.append('## Next steps (in order)')
doc1.append('')
doc1.append('1. **Land the in-flight waves** (3b/3d/3e/3f/3g) — 11 hunt targets + era attires are converted-or-converting with no branch pushed.')
doc1.append('2. **Wait for the 2K26 stock audit**, then re-route the 55 never-hunted moveset characters: stock pulls first, mod hunts only for what is genuinely not in the game.')
doc1.append('3. **Wire Sombra Negra** — the GLB is in the repo; it only needs a defaults row.')
doc1.append('4. **Author movesets** for the in-flight + landed characters that lack them (23 of the 34 audited wave characters; 8 in-flight characters are not in the 127 at all).')
doc1.append('5. **Fix the canon/model key split** (see the wiring audit) — the canon characters (Vato, Drake Vane, The Saint…) do not resolve to their models; only the model-key entries (Scott Hall, Randy Orton, CM Punk…) do.')
doc1.append('6. **Tripo3D/build the 11 originals** (59-roster gap) — no mod hunt can supply them.')
doc1.append('7. **Mars\'s rulings needed:** the 9 unapproved PR #198 proposal names (Breaker, El Dorado, Speed, Blondie, Grey, Showoff, High Chief, Bulgar, Dawn); the Miz new character\'s name; the 12 uncertain characters; the Donny Jr. moveset key (RONALD_SLUMP_JR vs DONNY_JR vs DONALD_SLUMP_JR); Fenix — Steam route vs FitGirl recovery; stopping the PPP listener for good (it refilled the VM disk once already).')
doc1.append('')
doc1.append('**Infrastructure notes (2026-11-21 ~08:56–09:02):** VM disk recovered to 20G free (was 39M) after clearing the PPP runner cache (16G) + raw-push staging (3.9G) — the v3 deploy and stock extractions are unblocked for now, but the PPP listener is still alive and can refill the disk. The raw-push driver (2K files → repo) is DEAD after batch-006 failed 3x — a promisor investigation is running (~09:02); do not restart blind. Until the driver runs again, stock-route material cannot flow into the repo. A VM disk-to-repo sweep is running (~09:02): everything on the VM disk into its appropriate repo, then clear disk.')
doc1.append('')
doc1.append('---')
doc1.append('_Sources: branch HTMLs + model_sources.json at the SHAs above (raw.githubusercontent.com); integration tree (25,279 paths); roster_movesets.json (127 sets); MANIFEST.md Lanes 1–5; pwm-free/ inventory (75 entries); HUNT_LIST.md + HUNT_LIST_PHASE2.md; mapping_481.json; GitHub branch API (2026-11-21 ~08:35). Re-derived 2026-11-21; PR #172\'s mapping was not used except as a stale baseline._')

open('ROSTER_GAP_LIST.md', 'w').write('\n'.join(doc1) + '\n')

# =====================================================================
# DOC 2 — 481 TABLE
# =====================================================================
doc2 = []
doc2.append('# Roster Gap — the 481 canon names (full table)')
doc2.append('')
doc2.append('**Date:** 2026-11-21 · **Source:** `mapping_481.json` (2026-11-20 tiers, re-checked against the 2026-11-21 branch coverage — the wave landings do not overlap the 481, so the tiers stand).')
doc2.append('')
doc2.append('Status key: **UNDECODABLE** = KoC2 source present, not decodable yet · **LOW MODEL** = VPW2 low-poly model in the repo, needs an upgrade · **HAS SOURCE** = HIGH/MEDIUM-tier source, convertible · **NO MODEL** = no model anywhere. `upgrade_needed` is true for 471 of 481 — the 481\'s gap is upgrade/decode, not absence.')
doc2.append('')
rows = []
for g in gap481:
    mp = '; '.join(g['models_present'] or [])
    bm = ' / '.join(x for x in [g['book_match_r1'], g['book_match_r2']] if x and x != '—') or '—'
    rows.append([g['n'], g['identity'], g['canon_name'], g['best_tier'], mp, bm, STATUS_LABEL[g['status']]])
doc2.append(md_table(rows, ['#', 'Identity', 'Canon name', 'Tier', 'Models present', 'Book match', 'Status']))
doc2.append('')
doc2.append('---')
doc2.append('_Counts: UNDECODABLE 344 · LOW MODEL 127 · HAS SOURCE 8 · NO MODEL 2. Book matches: round 1 non-blank 53, round 2 non-blank 12 (with the PR #205 corrections: 4 withdrawals, Mangle = Jack Slade in a mask, Chainmail IS Chainlink, Finn Mac spelling)._')

open('ROSTER_GAP_481.md', 'w').write('\n'.join(doc2) + '\n')

# =====================================================================
# DOC 3 — WIRING AUDIT
# =====================================================================
MOVESET_YES = {'CM_PUNK': 'THE_SAINT', 'FINN_BALOR': 'FINN_MAC', 'RANDY_ORTON': 'DRAKE_VANE',
               'SCOTT_HALL': 'VATO', 'GRAVE': 'GRAVE', 'CHRIS_JERICHO': 'JUDAS_MESSIAH',
               'KEVIN_NASH': 'BIG_CASH', 'SCOTT_STEINER': 'AARON_REINER', 'STING': 'TOXIN',
               'THE_ROCK': 'THE_BOULDER'}
ORDER = ['AUSTIN_THEORY', 'BIG_E', 'BRON_BREAKKER', 'CM_PUNK', 'EDGE', 'EL_GRANDE_AMERICANO',
         'FINN_BALOR', 'ISHOWSPEED', 'JOHN_CENA', 'KELLY_KELLY', 'KENDAL_GREY', 'LOGAN_PAUL',
         'NIC_NEMETH', 'PAC', 'RANDY_ORTON', 'ROMAN_REIGNS', 'RUSEV', 'TEST', 'TORRIE_WILSON',
         'BOOGEYMAN', 'RICOCHET', 'SCOTT_HALL', 'GRAVE', 'AJ_STYLES', 'KARL_ANDERSON',
         'RIC_FLAIR', 'THE_MIZ', 'CACTUS_JACK', 'CHRIS_JERICHO', 'KEVIN_NASH', 'SCOTT_STEINER',
         'STING', 'THE_ROCK', 'TITUS_ONEIL']
PR_OF = {'pr198': '#198', 'pr215': '#215', 'pr216': '#216', 'pr221': '#221', 'pr222': '#222'}

doc3 = []
doc3.append('# Wiring Audit — newly-modeled characters (waves 2/3a/3c + PR #198/215/216)')
doc3.append('')
doc3.append('**Date:** 2026-11-21 (snapshot ~09:05 EST) · **Rule audited against:** Mars\'s NEW-MODEL COMPLETE WIRING (2026-11-21 ~07:33) — every character that gets a real model must be FULLY in: in the repo + in the game, real model as default/first, procedural moved to the back as legacy (never shown by default), rigged, with a moveset, editable, and verified showing/fighting/playing in the game.')
doc3.append('')
doc3.append('**Snapshots:** PR #198 `5a4c89fe` · PR #215 `4e0a5ff6` · PR #216 `8aab82c9` · PR #221 `1f72319f` for AJ Styles / Karl Anderson / Ric Flair + `391d1a26` for The Miz / Donny Jr. (Miz re-wire, 2026-11-21 ~08:44 — the re-wire changed model_sources only; the HTML wiring for The Miz is unchanged) · PR #222 `a2414301` (Sting rigged, 2026-11-21 ~08:53 — the other 3a characters were audited at `6de75a66` and are unchanged by the rig commit). Every check below was verified IN THE BRANCH (dist == src on every branch audited).')
doc3.append('')
doc3.append('## Verdict up front')
doc3.append('')
doc3.append('**Repo-side wiring is strong; the canon connection is broken.** All 34 characters have a real model as their default, a full library row set, a model_sources entry, a rigged GLB (175–715 joints), the procedural model last in the attire list, and universal editability. **But only ONE character — Grave — is fully wired end to end.** The other 33 are wired under their MODEL keys (SCOTT_HALL, RANDY_ORTON, CM_PUNK…), while the canon characters the player picks (Vato, Drake Vane, The Saint…) have no link to those models and still show procedural. The select screen lists BOTH — Vato (procedural) and Scott Hall (real model) as two separate entries. See Finding 1.')
doc3.append('')
doc3.append('| Check | Pass | Notes |')
doc3.append('|---|---:|---|')
doc3.append('| Defaults row (real model default) | 34/34 | Sting gained his at `a2414301` (havoc89 default, 2026-11-21 ~08:53). |')
doc3.append('| Library rows (all GLBs listed) | 34/34 | Added-vs-base URL diffs match the wave reports exactly; 0 URLs removed. |')
doc3.append('| model_sources entry | 34/34 | Including Sting (4 attires since the rig commit). |')
doc3.append('| GLB rigged (joints > 0, re-derived from the branch GLBs) | 34/34 | 175–715 joints; all 7 Sting GLBs re-derived at 175 joints after the rig commit (were 0). |')
doc3.append('| Moveset (canon-name key in the 127-set registry) | 10/34 | +1 partial (Donny Jr. under RONALD_SLUMP_JR). 23 have no moveset. |')
doc3.append('| Procedural last (attire-list mechanism) | 34/34 | `altsFor` returns Default GLB → GLB alts → MDickie base → Procedural last, on every branch. BUT see Finding 10: the live build renders the procedural ON TOP of the real model (Mars\'s 08:30 playtest) — a render bug, separate from the list order. |')
doc3.append('| Editable (creation system covers the model) | 34/34 | Mechanism is universal: CAW + moveset studio list all ROSTER_ALL characters; the model picker iterates MODEL_LIBRARY; `assignCharModel` binds any model to any character key. |')
doc3.append('| Canon character resolves to the model in-game | 1/34 | Only Grave (canon key == model key). See Finding 1. |')
doc3.append('| In-game verified (shows/fights/plays) | 0/34 | QUEUED — see "In-game follow-up" below. Blocked on the playtest-and-fix lane + a v3 deploy. |')
doc3.append('')
doc3.append('## Per-character table')
doc3.append('')
doc3.append('Joints = `skins[].joints` counted from the default GLB\'s JSON chunk on the branch (Range fetch, not the full file). Moveset = registry key in `roster_movesets.json`. Proc-last / Editable are mechanism checks (same mechanism for all — see the findings).')
doc3.append('')
rows = []
for k in ORDER:
    c = audit[k]
    j = joints.get(k, {})
    jj = j.get('joints')
    ms = MOVESET_YES.get(k)
    if k == 'RIC_FLAIR':
        ms_txt = 'PARTIAL (RONALD_SLUMP_JR key)'
    elif ms:
        ms_txt = f'YES ({ms})'
    else:
        ms_txt = 'NO'
    if k == 'GRAVE':
        rig = f'{jj} joints'
        verdict = 'FULL PASS (only one)'
    elif ms or k == 'RIC_FLAIR':
        rig = f'{jj} joints'
        verdict = 'MODEL-KEY PASS / CANON FAIL (Finding 1)'
    else:
        rig = f'{jj} joints'
        verdict = 'MODEL-KEY PASS, NO MOVESET / CANON FAIL'
    rows.append([k, PR_OF[c['branch']], c['canon'],
                 'YES' if c['defaults_row'] else 'NO',
                 str(c['library_rows']), str(c['ms_n_attires']), rig, ms_txt,
                 'PASS', 'PASS', verdict])
doc3.append(md_table(rows, ['Model key', 'PR', 'Canon name', 'Default', 'Lib rows', 'MS attires', 'Rigged', 'Moveset', 'Proc-last', 'Editable', 'Verdict']))
doc3.append('')
doc3.append('## Findings')
doc3.append('')
doc3.append('### 1. THE CANON/MODEL KEY SPLIT — the canon characters do not get their models (CRITICAL)')
doc3.append('')
doc3.append('The engine has two key spaces that never meet:')
doc3.append('')
doc3.append('- **Model keys** (`SCOTT_HALL`, `RANDY_ORTON`, `CM_PUNK`…) own everything model-side: `CHAR_MODEL_DEFAULTS`, `CHAR_ALT_MODELS`, `MODEL_LIBRARY`, and `model_sources.json` are all keyed by model key.')
doc3.append('- **Canon keys** (`VATO`, `DRAKE_VANE`, `THE_SAINT`…) own everything character-side: the moveset registry, `CHAR_META` (procedural params), factions, and the `_addChar` roster entries are all keyed by canon key.')
doc3.append('- The model lookup is `charModelFor(ck)` (integration.html ~18184): it looks up `CHAR_MODEL_DEFAULTS[ck]` where `ck` comes from the fighter\'s name (`charModelKey` uppercases `f.opts.name`). A fighter named Vato looks up `VATO` — no row. A fighter named Scott Hall looks up `SCOTT_HALL` — hit.')
doc3.append('- **No canon→model mapping exists anywhere** in the HTML, model_sources, or the registries (verified: 0 of the 20 canon keys checked appear in `CHAR_MODEL_DEFAULTS`; only GRAVE appears, because its canon key IS its model key).')
doc3.append('- Worse, the model_sources backfill (integration.html ~66900) adds every model key as its OWN roster entry — so the select screen lists both Vato (procedural) and Scott Hall (real model) as separate playable characters. The player picks Vato and gets procedural; the real model sits under a different name.')
doc3.append('- **Fix:** a canon→model alias (e.g. `CHAR_MODEL_DEFAULTS[VATO] = CHAR_MODEL_DEFAULTS[SCOTT_HALL]`, or a `CANON_MODEL_ALIAS` table consulted by `charModelFor` + `altsFor`), plus a select-screen dedup so the canon entry is the one the player picks. This is the single highest-value fix in this audit — without it, none of the 33 wave models reach the characters Mars named.')
doc3.append('')
doc3.append('### 2. v2 does NOT include waves 3a/3c (integration predates them)')
doc3.append('')
doc3.append('The integration branch (`d47ebc26`, built ~03:27 EST) contains PR #198 + #215 + #216 but NOT PR #221/#222 — none of the 3a/3c keys (AJ Styles, Karl Anderson, Ric Flair, The Miz, Cactus Jack, Jericho, Nash, Steiner, Sting, Rock, Titus) are in its defaults, library, or model_sources. The live v2 deploy therefore lacks 11 of the 34 audited characters. In-game verification of 3a/3c needs a v3 deploy or an integration refresh. (Integration also has 4 duplicate library URLs — BANNON/VIPER/BRUTUS under two names each — pre-existing merge duplication, not wave-caused.)')
doc3.append('')
doc3.append('### 3. Moveset gap: 23 of 34 have no moveset')
doc3.append('')
doc3.append('Only 10 have a moveset under their canon-name key (The Saint, Finn Mac, Drake Vane, Vato, Grave, Judas Messiah, Big Cash, Aaron Reiner, Toxin, The Boulder). Donny Jr. has one under the mismatched key RONALD_SLUMP_JR. The other 23 — including John Cena, Roman Reigns, Edge, AJ Styles, Ric Flair (under DONNY_JR), Karl Anderson, Cactus Jack, and Titus — have none. Nuance: a character without a registry set still fights with 4 generic archetype moves (the `_addChar` / backfill fallback), so they are playable, not moveless — but they do not fight like themselves. The 209-moveset program (arcade side) is the source for new sets; 8 in-flight characters are not in the 127 at all.')
doc3.append('')
doc3.append('### 4. The 4-slot cap vs "every version is an attire"')
doc3.append('')
doc3.append('model_sources attires are capped at 4 slots (ring1/ring2/entrance1/entrance2). Randy Orton has 5 GLBs, Scott Hall 7, Sting 7 — the extras live in MODEL_LIBRARY only, not as attires. Mars\'s rule is that EVERY version stays as a different attire. Whether library-only counts as an attire is a design decision for Mars/parent — the audit records the cap, it does not rule on it.')
doc3.append('')
doc3.append('### 5. GRAVE naming inconsistency')
doc3.append('')
doc3.append('The only fully-wired character\'s default is named "GANGREL · Default" and its GLBs live under `assets/models/2k20/gangrel/` — the character is Grave. Cosmetic, but the name the player sees should be Grave.')
doc3.append('')
doc3.append('### 6. Nine unapproved proposal names (PR #198)')
doc3.append('')
doc3.append('El Dorado, Blondie, Breaker, Dawn, Showoff, High Chief, Grey, Bulgar, Speed are proposals in model_sources, not Mars-approved canon names. They are wired as model keys (which is fine) but their canon names need Mars\'s word before they are presented as book characters. (The Miz\'s new character is a tenth TBD name — canon null since the 08:44 re-wire.)')
doc3.append('')
doc3.append('### 7. Donny Jr. has three names and none of them line up')
doc3.append('')
doc3.append('Model canon_name: "Donny Jr." (key DONNY_JR). Moveset key: RONALD_SLUMP_JR. Mars\'s ruling (2026-11-21 ~07:20): full name Donald Slump Junior (key DONALD_SLUMP_JR — exists nowhere). The Flair/Miz models, the moveset, and Mars\'s name are on three different keys. Needs a rename/alias decision, not a hunt.')
doc3.append('')
doc3.append('### 8. Sting was static at the first snapshot — rigged during this audit (verified by re-derivation)')
doc3.append('')
doc3.append('At the first snapshot (PR #222 `6de75a66`) all 7 Sting GLBs were 0 joints / 0 skins / 16 nodes, with no defaults row. The auto-rig lane finished during this audit (commit `a2414301`, 2026-11-21 ~08:53): all 7 attires now ride the 2K26 universal 175-joint rig (Tier-2 transfer from Cody), wired as MAIN attire with havoc89 as the default, 4 attires in model_sources (3 library-only — see Finding 4). This audit re-derived the joint counts from the branch files at the new head: 175 joints / 1 skin / 191 nodes on all 7. Caveats from the rig lane: naive posing looks wrong on both files (Y-down frame artifact — needs the FK bake; do not present posed renders as correct).')
doc3.append('')
doc3.append('### 9. Static MOVESET_DB is 20 fighters, not 6')
doc3.append('')
doc3.append('Correction to an earlier reading: the inline MOVESET_DB has 20 unique keys (6 original + 14 via an immediate `Object.assign`), and the runtime roster grows to ~121 via `_addChar` (canon cast) + the model_sources backfill (model keys) + forged characters. The 127-set JSON is a move-lookup service (`BANNON_ROSTER_MOVESETS.slot/pick`), not a roster merge — it does not extend MOVESET_DB.')
doc3.append('')
doc3.append('### 10. The live build renders the procedural ON TOP of the real model (Mars\'s playtest, 2026-11-21 ~08:30)')
doc3.append('')
doc3.append('Mars played v2 on his phone: the procedural 3JS model renders on top of the real model, in the fight AND in the select ring preview. The attire-LIST order audited here (procedural last) is correct — this is a separate RENDER-layer bug: both bodies are drawn at once. Repo-side PASS does not mean in-game visible. The playtest-and-fix lane (`muse/v2-playtest-fixes`, spawned ~08:31) owns it, along with the rest of his verdict (no readable attack feedback, character won\'t move, slow load, giant mid-screen text). No in-game verification in this audit can pass until that lane\'s fix lands and a fresh deploy goes up. The harness-passing "verified playable" claim was wrong; his phone is the truth.')
doc3.append('')
doc3.append('## In-game follow-up (QUEUED — exact steps)')
doc3.append('')
doc3.append('Repo-side audit is done. In-game verification runs when ALL THREE are true: (a) the playtest-and-fix lane has landed the procedural-on-top fix, (b) a fresh deploy includes waves 3a/3c (v3 or an integration refresh — v2 lacks them), (c) the select restyle lane\'s menu is either landed or its state is known (the select chrome is changing; the steps below assume the current select screen).')
doc3.append('')
doc3.append('Harness: `~/workspace/bannon-deploy-v2/select_probe.cjs` — wait for `#bootScreen` REMOVAL, not offsetParent (the old check is broken for position:fixed #bootScreen). Phone viewport (412px). Per character (all 34 now have defaults, including Sting since the rig commit):')
doc3.append('')
doc3.append('**Deploy note:** VM disk recovered to 20G free ~08:58 (was 39M) — the v3 deploy is unblocked for now, but the PPP listener is still alive and can refill the disk. Confirm disk headroom before starting a deploy run.')
doc3.append('')
doc3.append('1. Open the deploy URL, wait for boot (note the boot time — ~83s throttled is a known flaw).')
doc3.append('2. On the select screen, find the character TWICE: under its canon name (Vato) and under its model name (Scott Hall). Record which entry shows the real model in the ring preview and which shows procedural. (Before the Finding-1 fix: expect model-name = real, canon-name = procedural. After the fix: canon-name = real, model-name entry deduped or aliased.)')
doc3.append('3. Pick the real-model entry, start a fight. Verify: the real model is visible at the bell, the procedural body is NOT drawn on top of it, the model animates (idle + walk + at least one strike/grapple), and the character\'s own moves fire (for the 10 with movesets, check a signature; for the 23 without, confirm the 4 generic moves fire and note "generic").')
doc3.append('4. Open the attire picker for that character. Verify: the real GLB attires come first, the procedural is LAST and labelled legacy, and picking an attire swaps the model.')
doc3.append('5. Open the creation suite (CREATE tile → CREATE A WRESTLER), find the character, confirm it is editable (body/attire/paint screens open without error).')
doc3.append('6. Screenshot every step (Mars\'s visual-proof rule). One row per character: shows / fights / plays / attires / editable, PASS/FAIL with the screenshot path.')
doc3.append('')
doc3.append('Order: Grave first (the only fully-wired character — the control case), then the 8 other moveset-holding characters, then the 23 without movesets, then Sting (display-only check).')
doc3.append('')
doc3.append('---')
doc3.append('_Evidence: branch HTMLs (dist + src, verified equal on all sections audited) + model_sources.json at the SHAs above; GLB joint counts re-derived from the branch files via Range fetch of the JSON chunk (see `parsed/glb_joints.json` in the workdir); moveset registry `assets/moves/roster_movesets.json` (127 sets); engine trace: `charModelFor`/`charModelKey` (~18184), `altsFor`, model_sources backfill (~66900), `_addChar` (~16740), `assignCharModel` (18379), CAW front (~47529), model picker (`MODEL_LIBRARY.forEach`, ~18935)._')

open('WIRING_AUDIT.md', 'w').write('\n'.join(doc3) + '\n')
print('wrote ROSTER_GAP_LIST.md, ROSTER_GAP_481.md, WIRING_AUDIT.md')
import os
for f in ['ROSTER_GAP_LIST.md', 'ROSTER_GAP_481.md', 'WIRING_AUDIT.md']:
    print(f, os.path.getsize(f), 'bytes')
