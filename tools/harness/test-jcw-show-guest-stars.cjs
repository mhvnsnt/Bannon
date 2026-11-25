'use strict';
// Headless tests for the unified JCW show + guest-star brick.
// Run: node test-jcw-show-guest-stars.cjs   (from this directory)
// Also re-runs the source-record tests in ../bannon-tarzanian-devil/test-guest.cjs.
const fs = require('fs');
const path = require('path');
const here = __dirname;
const brick = JSON.parse(fs.readFileSync(path.join(here, 'JCW_SHOW_GUEST_STARS.json'), 'utf8'));
const guestSrc = JSON.parse(fs.readFileSync(path.join(here, '..', 'bannon-tarzanian-devil', 'TARZANIAN_DEVIL_GUEST.json'), 'utf8'));
const arenaSrc = JSON.parse(fs.readFileSync(path.join(here, '..', 'bannon-tarzanian-devil', 'JCW_GUEST_ARENAS.json'), 'utf8'));
const profile = fs.readFileSync(path.join(here, 'jcw_lunacy.showprofile'), 'utf8');
let pass = 0, fail = 0;
function t(name, cond) { if (cond) { pass++; console.log('PASS', name); } else { fail++; console.log('FAIL', name); } }

// --- show definition ---
t('brick schemaVersion 1', brick.schemaVersion === 1);
t('show id jcw_main_event', brick.show.showId === 'jcw_main_event');
t('show name JCW LUNACY, show MAIN EVENT', brick.show.name === 'JCW LUNACY' && brick.show.showName === 'MAIN EVENT');
t('show arena is jcw_lunacy', brick.show.arenaId === 'jcw_lunacy');
t('show announcer DISABLED', brick.show.announcer === 'DISABLED');
t('show template SMALL VENUE, venue NORMAL', brick.show.template === 'SMALL VENUE' && brick.show.venue === 'NORMAL');
t('show promotion JCW, not a book promotion', brick.show.promotion === 'JCW' && brick.show.promotionFull.includes('NOT a Bannon book promotion'));
t('show TBD fields are TBD, not invented', brick.show.day.startsWith('TBD') && brick.show.gm.startsWith('TBD') && brick.show.championships.startsWith('TBD'));
t('show kind guest_show', brick.show.kind === 'guest_show');

// --- referee override (owner-approved 2026-11-22, DECIDED) ---
t('referee override base is Standard Referee 3', brick.refereeOverride.base === 'Standard Referee 3');
t('referee override replacement is Jeff the Ref', brick.refereeOverride.replacement === 'Jeff the Ref');
t('referee override is show-scoped to jcw_main_event', brick.refereeOverride.scope === 'show-scoped' && brick.refereeOverride.showId === 'jcw_main_event');
t('referee override approval recorded as DECIDED/APPROVED', brick.refereeOverride.ownerApproval.includes('DECIDED/APPROVED'));
t('referee override does NOT invent a file path', brick.refereeOverride.asset.status === 'INSIDE_CAK' && !JSON.stringify(brick.refereeOverride.asset).includes('.glb') && !JSON.stringify(brick.refereeOverride.asset).includes('.png'));
t('referee override rule says it must not leak to other shows', brick.refereeOverride.rule.includes('must NOT leak'));

// --- ShowAssets (owner-approved 2026-11-22, DECIDED) ---
t('showassets approval recorded as DECIDED/APPROVED', brick.showAssets.ownerApproval.includes('DECIDED/APPROVED'));
t('showassets has 11 items (incl. transition)', brick.showAssets.items.length === 11);
t('transition slot present, inside CAK', brick.showAssets.items.some(i => i.id === 'gfx_transition' && i.status === 'INSIDE_CAK'));
t('theme wem recorded with size', brick.showAssets.items.find(i => i.id === 'theme_wem').bytes === 4694950);
t('faygo prop recorded 168 B', brick.showAssets.items.find(i => i.id === 'prop_faygo').bytes === 168);
t('hatchet prop recorded 168 B', brick.showAssets.items.find(i => i.id === 'prop_hatchet').bytes === 168);
t('all six graphics present', ['gfx_location', 'gfx_nameplate', 'gfx_universe_bg', 'gfx_matchup', 'gfx_replay', 'gfx_results'].every(id => brick.showAssets.items.some(i => i.id === id)));
t('intro bk2 present', brick.showAssets.items.some(i => i.id === 'intro_bk2' && i.file.includes('cav_207.bk2')));
t('graphics TBD sizes are null, not invented', brick.showAssets.items.filter(i => i.id.startsWith('gfx_')).every(i => i.bytes === null && i.note.includes('TBD')));
t('showassets status is MIXED (verified on disk)', brick.showAssets.status.startsWith('MIXED'));
t('propmaps are IN_HAND_EXTRACTED on disk', brick.showAssets.items.find(i => i.id === 'prop_faygo').status === 'IN_HAND_EXTRACTED' && brick.showAssets.items.find(i => i.id === 'prop_hatchet').status === 'IN_HAND_EXTRACTED');
t('propmap disk paths point at extracted2', brick.showAssets.items.find(i => i.id === 'prop_faygo').inHandAt.includes('pwm-scratch/inventory/extracted2'));
t('wem is IN_ZIP_ONLY, not claimed extracted', brick.showAssets.items.find(i => i.id === 'theme_wem').status === 'IN_ZIP_ONLY');
t('graphics + bk2 are INSIDE_CAK', brick.showAssets.items.filter(i => i.id.startsWith('gfx_') || i.id === 'intro_bk2').every(i => i.status === 'INSIDE_CAK'));
t('referee texture is INSIDE_CAK', brick.refereeOverride.asset.status === 'INSIDE_CAK');
t('gap 9 (Jeff + ShowAssets carry-or-drop) recorded resolved', brick['gapsResolvedByOwnerApproval2026-11-22'][0].includes('RESOLVED'));
t('landing rule forbids committing raw cak/zip', brick.showAssets.landingRule.includes('Do NOT commit the raw .cak'));

// --- guest stars (wired like Tarzanian Devil) ---
t('exactly 1 verified guest star', brick.guestStars.length === 1 && brick.guestStarCount === 1);
t('guest star is tarzanian_devil', brick.guestStars[0].characterId === 'tarzanian_devil');
t('guest star flag true', brick.guestStars[0].guestStar === true);
t('guest home promotion JCW, home arena jcw_lunacy', brick.guestStars[0].homePromotion === 'JCW' && brick.guestStars[0].homeArenaId === 'jcw_lunacy');
t('guest may appear in jcw_lunacy + netfed + exhibition', brick.guestStars[0].definition.mayAppearIn.includes('jcw_lunacy') && brick.guestStars[0].definition.mayAppearIn.includes('netfed'));
t('guest is NOT a NETFED roster member', brick.guestStars[0].definition.notIn.includes('NOT a NETFED brand roster member'));
t('guest finisher Jungle Juice with clip', brick.guestStars[0].moveset.finisher.name === 'JUNGLE JUICE' && brick.guestStars[0].moveset.finisher.clip.endsWith('JUNGLE_JUICE.json'));
t('guest missing sigs have null clips, not invented', brick.guestStars[0].moveset.signatures.filter(s => s.clip === null).length === 2);
t('guest model glb already in repo', brick.guestStars[0].model.defaultGlb === 'assets/characters/tarzanian_devil/tarzanian_devil_attire01.glb');
t('guest source of record matches source file', brick.guestStars[0].characterId === guestSrc.characterId && brick.guestStars[0].guestStar === guestSrc.guestStar);
t('brick guest matches source guest record', guestSrc.homeArenaId === 'jcw_lunacy' && guestSrc.homePromotion === 'JCW');
t('no other guest star invented', !JSON.stringify(brick.guestStars).includes('characterId') || brick.guestStars.every(g => g.characterId === 'tarzanian_devil'));

// --- arenas: jcw_lunacy original + netfed rebrand, distinct ids ---
t('two arenas, distinct ids', brick.arenas.length === 2 && brick.arenas[0].arenaId === 'jcw_lunacy' && brick.arenas[1].arenaId === 'netfed');
t('arena kinds differ', brick.arenas[0].kind === 'guest_arena' && brick.arenas[1].kind === 'rebrand_arena');
t('original arena keeps JCW branding', brick.arenas[0].brandingRule.includes('Keep ALL JCW'));
t('rebrand strips JCW branding', brick.arenas[1].brandingRule.includes('Zero JCW'));
t('original arena links guest star + referee override + show', brick.arenas[0].guestStar === 'tarzanian_devil' && brick.arenas[0].refereeOverride === 'jeff_the_ref' && brick.arenas[0].showId === 'jcw_main_event');
t('rebrand has no referee override', brick.arenas[1].refereeOverride === null);
t('rebrand source is jcw_lunacy', brick.arenas[1].sourceArenaId === 'jcw_lunacy');
t('rebrand not yet selectable (honest)', brick.arenas[1].selectable === false);
t('arena ids match source record', arenaSrc.arenas[0].arenaId === brick.arenas[0].arenaId && arenaSrc.arenas[1].arenaId === brick.arenas[1].arenaId);
t('picker rule is two separate entries', brick.pickerRule.includes('Two separate picker entries'));

// --- owner approvals block ---
t('three+ owner approvals recorded', brick['ownerApprovals2026-11-22'].length >= 3);
t('jeff approval is DECIDED, not open', brick['ownerApprovals2026-11-22'].find(a => a.id === 'jeff_the_ref').decision.includes('DECIDED/APPROVED'));
t('showassets approval is DECIDED, not open', brick['ownerApprovals2026-11-22'].find(a => a.id === 'jcw_showassets_all').decision.includes('DECIDED/APPROVED'));
t('own-show approval is DECIDED', brick['ownerApprovals2026-11-22'].find(a => a.id === 'jcw_lunacy_own_show').decision.includes('DECIDED/APPROVED'));
t('no approval is marked open/owed — every decision is DECIDED/APPROVED', brick['ownerApprovals2026-11-22'].every(a => a.decision.includes('DECIDED/APPROVED') && !a.decision.toLowerCase().includes('decision owed') && !a.decision.toLowerCase().startsWith('open')));

// --- KAOS still open ---
t('KAOS decision made: include as separate arena, content still unexamined', brick.bundledSecondArena.status.includes('DECIDED') && brick.bundledSecondArena.status.includes('ship as a separate arena') && brick.bundledSecondArena.status.includes('UNEXAMINED'));
t('KAOS approval recorded', brick['ownerApprovals2026-11-22'].some(a => a.id === 'kaos_include_separate' && a.decision.includes('DECIDED')));

// --- .showprofile file ---
t('showprofile starts ShowProfileStart', profile.startsWith('ShowProfileStart'));
t('showprofile name JCW LUNACY', profile.includes('name=JCW LUNACY'));
t('showprofile arena jcw_lunacy', profile.includes('arena=jcw_lunacy'));
t('showprofile show MAIN EVENT', profile.includes('show=MAIN EVENT'));
t('showprofile referee override line', profile.includes('refereeOverride=Jeff the Ref (replaces Standard Referee 3, show-scoped'));
t('showprofile records both approvals', profile.includes('Jeff the Ref replacing Standard Referee 3 DECIDED/APPROVED') && profile.includes('using ALL ShowAssets DECIDED/APPROVED'));

// --- landing honesty ---
t('landing status is workspace-ready only', brick.landing.status.includes('WORKSPACE-READY ONLY'));
t('landing records owner authorization to land', brick.landing.status.includes('OWNER AUTHORIZED LANDING'));
t('landing text list includes Gatherer 1 + 2 files', brick.landing.textFilesReady.some(f => f.includes('jcw_lunacy_show.json')) && brick.landing.textFilesReady.some(f => f.includes('referee-resolution.js')) && brick.landing.textFilesReady.some(f => f.includes('guest-stars-search.md')));
t('landing lists binaries needing git-authed machine', brick.landing.binariesNeedingGitAuthedMachineOrVM.length >= 8);
t('landing text files list includes this brick', brick.landing.textFilesReady.some(f => f.includes('JCW_SHOW_GUEST_STARS.json')));

// --- owner directions 2026-11-22 (MEMORY.md) applied to guest gaps ---
t('consent gap CLOSED by owner direction, do not ask', brick.guestStars[0].gapsOwnerCalls.some(g => g.startsWith('Written consent: CLOSED')));
t('second attire gap is FIND BOTH, one red one green mask', brick.guestStars[0].gapsOwnerCalls.some(g => g.includes('FIND BOTH') && g.includes('green mask')));
t('stats gap is derive 2K26-style, not raw numbers', brick.guestStars[0].gapsOwnerCalls.some(g => g.includes('2K26-style') && g.includes('do NOT use raw')));
t('missing moves get 2K26 substitutes', brick.guestStars[0].gapsOwnerCalls.some(g => g.includes('closest WWE 2K26 moves as substitutes')));
t('real-name Wikipedia note recorded, canonical stays Tarzan Duran', brick.guestStars[0].realName === 'Tarzan Duran' && brick.guestStars[0].realNameNote.includes('Randall Michael Christie'));
t('netfed weekly is an owner-delegated pick, not an owner call', brick.arenas[1].show.includes('PICK a name/day'));
t('zip sha256 full value recorded', brick.show.source.zipSha256 === 'f40bfaaf12606c62febd0d775b48154f7bffe1563e415d2cb0f4de5c09253796');
t('zip entries clarified as 8 files + 3 folders', brick.show.source.zipEntries.includes('8 files + 3 folders'));
t('referee source discrepancy recorded (Ref 44 vs Standard Referee 3)', brick.refereeOverride.sourceDiscrepancy.includes('Ref 44'));
t('referee arena-id alias recorded', brick.refereeOverride.showIdAliases.includes('jcw_lunacy'));
t('referee rule forbids global bake-over', brick.refereeOverride.rule.includes('must NOT copy that'));
t('referee resolver brick named', brick.refereeOverride.resolver === 'referee-resolution.js');

// --- agreement with Gatherer 1 brick (jcw_lunacy_show.json) ---
const g1 = JSON.parse(fs.readFileSync(path.join(here, 'jcw_lunacy_show.json'), 'utf8'));
t('G1 brick agrees on show id', g1.showId === brick.show.showId);
t('G1 brick agrees on arena id', g1.arenaId === brick.show.arenaId);
t('G1 brick agrees referee is show-scoped', g1.referee.showReferee.scope.includes('show-scoped') && g1.referee.showReferee.id === 'jeff_the_ref');
t('G1 brick agrees approvals are DECIDED', g1.ownerApproval.jeffTheRef.startsWith('APPROVED') && g1.ownerApproval.allShowAssets.startsWith('APPROVED'));
t('G1 brick agrees KAOS include-as-separate', g1.bundledSecondArena.status.includes('ship as a SEPARATE arena'));
t('G1 brick agrees zip sha256', g1.source.zipSha256 === brick.show.source.zipSha256);
t('G1 brick agrees zip bytes', g1.source.zipBytes === brick.show.source.zipBytes);
t('G1 brick has all 8 graphics slots', g1.showAssetsGraphics.slots.length === 8);
t('G1 resolver file exists and loads', typeof require('./referee-resolution.js').resolveReferee === 'function');
t('G1 resolver: jcw_main_event -> jeff', require('./referee-resolution.js').resolveReferee('jcw_main_event').id === 'jeff_the_ref');
t('G1 resolver: netfed -> standard', require('./referee-resolution.js').resolveReferee('netfed').id === 'standard_referee_3');

console.log(`\n${pass} passed, ${fail} failed`);
process.exit(fail ? 1 : 0);
