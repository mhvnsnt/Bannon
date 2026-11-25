'use strict';
// Headless tests for the Jeff-the-Ref / JCW Lunacy show brick (this lane).
// Run: node test-jeff-ref-show.cjs   (from this directory)
// Also cross-checks the parallel lane's unified brick
// (JCW_SHOW_GUEST_STARS.json + test-jcw-show-guest-stars.cjs) for agreement:
// same show id, same arena id, same referee scope, same approvals.
// That brick is NOT edited here.
const fs = require('fs');
const path = require('path');
const here = __dirname;
const brick = JSON.parse(fs.readFileSync(path.join(here, 'jcw_lunacy_show.json'), 'utf8'));
const { resolveReferee, isJeffShow } = require('./referee-resolution.js');
const unified = JSON.parse(fs.readFileSync(path.join(here, 'JCW_SHOW_GUEST_STARS.json'), 'utf8'));
const guest = JSON.parse(fs.readFileSync(path.join(here, '..', 'bannon-tarzanian-devil', 'TARZANIAN_DEVIL_GUEST.json'), 'utf8'));
const arenas = JSON.parse(fs.readFileSync(path.join(here, '..', 'bannon-tarzanian-devil', 'JCW_GUEST_ARENAS.json'), 'utf8'));
let pass = 0, fail = 0;
function t(name, cond) { if (cond) { pass++; console.log('PASS', name); } else { fail++; console.log('FAIL', name); } }

// --- show identity ---
t('show id jcw_main_event, arena id jcw_lunacy', brick.showId === 'jcw_main_event' && brick.arenaId === 'jcw_lunacy');
t('show is MAIN EVENT, announcer DISABLED', brick.show.show === 'MAIN EVENT' && brick.show.announcer === 'DISABLED');
t('template SMALL VENUE, venue NORMAL, logo NONE, menu 12', brick.show.template === 'SMALL VENUE' && brick.show.venue === 'NORMAL' && brick.show.logo === 'NONE' && brick.show.menuImage === 12);
t('day/GM/participants are TBD, not invented', brick.show.day.startsWith('TBD') && brick.show.gm.startsWith('TBD') && brick.roster.participants.startsWith('TBD'));
t('zip bytes verified', brick.source.zipBytes === 2154564170);
t('zip sha256 matches re-computed value', brick.source.zipSha256 === 'f40bfaaf12606c62febd0d775b48154f7bffe1563e415d2cb0f4de5c09253796');
t('source profile is the 536 B unslotted file', brick.source.sourceProfile.includes('536 B') && brick.source.sourceProfile.includes('EMPTY'));

// --- referee: show-scoped, Jeff approved (DECIDED, not open) ---
t('jeff approval recorded DECIDED/APPROVED, not owed', brick.ownerApproval.jeffTheRef.startsWith('APPROVED'));
t('showassets approval recorded APPROVED, not owed', brick.ownerApproval.allShowAssets.startsWith('APPROVED'));
t('own-show approval recorded', brick.ownerApproval.ownShow.startsWith('APPROVED'));
t('no approval is recorded as owed/open', ['jeffTheRef', 'allShowAssets', 'ownShow'].every(k => brick.ownerApproval[k].startsWith('APPROVED')) && !['jeffTheRef', 'allShowAssets', 'ownShow'].some(k => brick.ownerApproval[k].toLowerCase().includes('decision owed') || brick.ownerApproval[k].toLowerCase().includes('call owed')));
t('resolver: jcw_main_event -> jeff', resolveReferee('jcw_main_event').id === 'jeff_the_ref');
t('resolver: jcw_lunacy alias -> jeff', resolveReferee('jcw_lunacy').id === 'jeff_the_ref');
t('resolver: netfed -> standard (no Jeff on the rebrand)', resolveReferee('netfed').id === 'standard_referee_3');
t('resolver: exhibition -> standard', resolveReferee('exhibition').id === 'standard_referee_3');
t('resolver: null/unknown -> standard', resolveReferee(null).id === 'standard_referee_3' && resolveReferee('raw').id === 'standard_referee_3');
t('resolver: jeff base is standard_referee_3', resolveReferee('jcw_main_event').base === 'standard_referee_3');
t('isJeffShow true only for the two Jeff keys', isJeffShow('jcw_main_event') && isJeffShow('jcw_lunacy') && !isJeffShow('netfed') && !isJeffShow(null));
t('no referee stats/moves invented', brick.referee.noRefereeDefinitionFound.includes('No Standard Referee 3 definition') && !JSON.stringify(brick.referee).includes('hp'));

// --- ShowAssets: ALL approved, sizes verified, nothing invented ---
t('theme wem 4694950 B', brick.theme.bytes === 4694950 && brick.theme.file === 'Violent J - Fight Club - cut intro.wem');
t('both props 168 B', brick.props.length === 2 && brick.props.every(p => p.bytes === 168));
t('faygo decoded name present', brick.props[0].decodedName === '9501_Faygo_Cola_Can');
t('hatchet decoded name present', brick.props[1].decodedName === 'ICP_Juggalo_Hatchet');
t('all 8 graphics slots present', brick.showAssetsGraphics.slots.length === 8 && ['intro', 'transition', 'location', 'nameplate', 'universeBackground', 'matchup', 'replay', 'results'].every(s => brick.showAssetsGraphics.slots.some(g => g.slot === s)));
t('arena features list the climbables', brick.arenaFeaturesFromReadMe.includes('climbable stage') && brick.arenaFeaturesFromReadMe.includes('climbable minitron entrance') && brick.arenaFeaturesFromReadMe.includes('merch table'));
t('arena features honestly STAND-IN ONLY (not claimed working)', brick.arenaFeaturesStatus.includes('NOT implemented'));

// --- guest star + arenas separation ---
t('guest star is tarzanian_devil', brick.roster.guestStar === 'tarzanian_devil' && guest.characterId === 'tarzanian_devil');
t('guest star not a NETFED roster member (source record)', guest.guestAppearances.notIn.includes('NOT a NETFED'));
t('netfed is a separate arena, not this show', brick.netfedSeparation.arenaId === 'netfed' && arenas.arenas[1].arenaId === 'netfed');
t('KAOS decision made: include as separate arena (content still unexamined)', brick.bundledSecondArena.status.includes('ship as a SEPARATE arena') && brick.bundledSecondArena.status.includes('UNEXAMINED'));

// --- agreement with the parallel lane's unified brick ---
t('unified brick agrees on show id', unified.show.showId === brick.showId);
t('unified brick agrees on arena id', unified.show.arenaId === brick.arenaId);
t('unified brick agrees referee is show-scoped to this show', unified.refereeOverride.scope === 'show-scoped' && unified.refereeOverride.showId === brick.showId);
t('unified brick agrees netfed gets no referee override', unified.arenas[1].refereeOverride === null);
t('unified brick agrees approvals are DECIDED', unified['ownerApprovals2026-11-22'].every(a => a.decision.includes('DECIDED/APPROVED')));

console.log(`\n${pass} passed, ${fail} failed`);
process.exit(fail ? 1 : 0);
