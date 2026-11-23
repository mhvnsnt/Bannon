#!/usr/bin/env python3
"""Lane 2 — build the three Bannon Universe/GM/Rosters bricks from BANNON_SHOWS_WIRING.json.

Single source of truth: the JSON registry. Re-run to regenerate all three bricks.
Each brick is standalone (data embedded inline, no fetch, no external deps), works
with or without a DOM, and REFUSES rather than invents: sims without a roster,
budgets with no values, rivalries with unknown actions, and roster assignments
with no book authority all return {ok:false, reason} instead of fake data.
Bannon content first, WWE 2K26 structures as extras, never deleted.
"""
import json, os

HERE = os.path.dirname(os.path.abspath(__file__))
REG = os.path.join(HERE, "BANNON_SHOWS_WIRING.json")

with open(REG) as f:
    DATA = json.load(f)

HDR = """<!--
  {title} — Bannon Universe/GM/Rosters wiring brick, Lane 2, 2026-11-22.
  DRAFT. Data embedded from BANNON_SHOWS_WIRING.json (single source of truth).
  Bannon-first ordering (bannonFirst: true); WWE 2K26 structures kept as extras
  (wweExtras: true), never deleted. Nothing here is merged or appended to
  BANNON_v150.html yet. Refuses, never invents: see the brick API.
-->"""

def esc_js(data):
    # Safe to embed inside <script>: no </script> sequence exists in the data,
    # but guard anyway.
    return json.dumps(data, ensure_ascii=False).replace("</", "<\\/")

def html_shell(title, div_id, script):
    return ("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"utf-8\">\n"
            "<title>" + title + "</title>\n"
            "<style>body{font-family:system-ui,sans-serif;background:#111;color:#eee;margin:16px}"
            "table{border-collapse:collapse;margin:8px 0}td,th{border:1px solid #555;padding:4px 8px;text-align:left}"
            "h2{color:#ffcf33}.tbd{color:#f66}.ok{color:#3f6}.extra{color:#8af}</style>\n</head>\n<body>\n"
            "<div id=\"" + div_id + "\"></div>\n<script>\n" + script + "\n</script>\n</body>\n</html>\n")

def iife(ns, body):
    return (";(function (global) {\n'use strict';\n" + body +
            "\nif (typeof document !== 'undefined' && document.getElementById) {\n"
            "  var el = document.getElementById('" + ns.lower().replace('_', '-') + "');\n"
            "  if (el && typeof API.render === 'function') { try { API.render(el); } catch (e) { /* render is best-effort */ } }\n"
            "}\nglobal." + ns + " = API;\n})(typeof window !== 'undefined' ? window : globalThis);\n")

# ---------------------------------------------------------------- UNIVERSE
UNIVERSE_BODY = """
var DATA = __DATA__;
var MAX_DRAFTED = 8;
var draftState = { count: 0, moves: [] };
var rivalryLog = [];

function esc(s) { return String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;'); }
function findShow(id) {
  var all = DATA.weeklyShows.concat(DATA.eventShows);
  for (var i = 0; i < all.length; i++) if (all[i].id === id) return all[i];
  return null;
}
function findPerson(name) {
  for (var i = 0; i < DATA.rosters.people.length; i++)
    if (DATA.rosters.people[i].name === name) return DATA.rosters.people[i];
  return null;
}
function listShows(opts) {
  opts = opts || {};
  var bannon = DATA.weeklyShows.concat(DATA.eventShows);
  if (opts.includeExtras === false) return bannon.slice();
  var extras = DATA.wweExtras.universeShowsDecoded.namedInHand.map(function (n) {
    return { id: 'wwe-extra-' + n.toLowerCase().replace(/[^a-z0-9]+/g, '-'), name: n,
      kind: 'wwe-extra', brand: 'WWE 2K26 (extra)', day: 'TBD',
      status: 'EXTRA — decoded 2K26 Universe show, kept as an option, never deleted.' };
  });
  extras.push({ id: 'wwe-extra-unnamed-25', name: '25 further decoded 2K26 Universe shows (names TBD)',
    kind: 'wwe-extra', brand: 'WWE 2K26 (extra)', day: 'TBD',
    status: 'EXTRA — names are in assets/modes/wwe2k26-universe-data.json in the repo; read them from there, do not guess.' });
  return bannon.concat(extras);
}
function getShow(id) {
  var s = findShow(id);
  if (!s) return { ok: false, reason: 'Unknown show id: ' + id };
  return { ok: true, show: s };
}
function showProfile(id) {
  var s = findShow(id);
  if (!s) return { ok: false, reason: 'Unknown show id: ' + id };
  if (s.kind === 'event') return { ok: false, reason: 'Event shows use the story chapter file, not a weekly .showprofile: ' + id };
  var out = { header: 'ShowProfileStart' };
  DATA.showProfileFields19.forEach(function (f) {
    out[f] = (s[f] !== undefined && s[f] !== null) ? s[f] : 'TBD';
  });
  out._schemaNote = DATA.showProfileSchemaNote;
  return { ok: true, profile: out };
}
function startRivalry(a, b, action) {
  if (!findPerson(a)) return { ok: false, reason: 'Unknown wrestler (not in the books in hand): ' + a };
  if (!findPerson(b)) return { ok: false, reason: 'Unknown wrestler (not in the books in hand): ' + b };
  if (DATA.universe.uniActions.namedInHand.indexOf(action) < 0)
    return { ok: false, reason: 'UNI_Action not in hand: ' + action,
      namedActionsInHand: DATA.universe.uniActions.namedInHand,
      unnamedActionsCount: DATA.universe.uniActions.unnamedCount,
      hint: 'Read the other 162 names from assets/modes/wwe2k26-modes-registry.json; do not invent them.' };
  var r = { a: a, b: b, action: action };
  rivalryLog.push(r);
  return { ok: true, rivalry: r };
}
function bookMatch(showId, a, b, matchType) {
  var s = findShow(showId);
  if (!s) return { ok: false, reason: 'Unknown show id: ' + showId };
  if (!findPerson(a)) return { ok: false, reason: 'Unknown wrestler (not in the books in hand): ' + a };
  if (!findPerson(b)) return { ok: false, reason: 'Unknown wrestler (not in the books in hand): ' + b };
  if (!matchType) return { ok: false, reason: 'matchType is required (no match type was given).' };
  return { ok: true, booked: { show: s.name, a: a, b: b, matchType: matchType, status: 'BOOKED — result TBD until played or simmed' } };
}
function simShow(showId) {
  var s = findShow(showId);
  if (!s) return { ok: false, reason: 'Unknown show id: ' + showId };
  return { ok: false, reason: 'Cannot sim ' + s.name + ': roster is TBD (no participants assigned). ' +
    'SIM refuses rather than inventing a card or results. Wire the roster first (Lane 1 TXT grep), then sim.' };
}
function draftMove(wrestler, fromShowId, toShowId) {
  if (!findPerson(wrestler)) return { ok: false, reason: 'Unknown wrestler (not in the books in hand): ' + wrestler };
  if (!findShow(fromShowId)) return { ok: false, reason: 'Unknown show id: ' + fromShowId };
  if (!findShow(toShowId)) return { ok: false, reason: 'Unknown show id: ' + toShowId };
  if (draftState.count >= MAX_DRAFTED)
    return { ok: false, reason: 'Draft limit reached: max ' + MAX_DRAFTED + ' drafted per playthrough (2K26 rule).',
      drafted: draftState.count };
  draftState.count++;
  var m = { wrestler: wrestler, from: fromShowId, to: toShowId };
  draftState.moves.push(m);
  return { ok: true, move: m, drafted: draftState.count, remaining: MAX_DRAFTED - draftState.count };
}
function render(el) {
  var h = '<h2>BANNON UNIVERSE — weekly shows (Bannon first)</h2>';
  h += '<p>9 weekly shows named in the books (UNLOCKED + CIPHER, Bk4, and the 7 Book-5 shows); 10 brand slots TBD; 21 book event shows named. '
    + 'WWE 2K26 Universe shows are extras, listed last, never deleted.</p>';
  h += '<table><tr><th>Show</th><th>Day</th><th>Brand</th><th>Arena</th><th>GM / Manager</th><th>Status</th></tr>';
  DATA.weeklyShows.forEach(function (s) {
    var gmCell = s.gm && s.gm.name ? esc(s.gm.name) + ' (GM, confirmed)'
      : (s.gm && s.gm.manager ? esc(s.gm.manager) + ' (Manager, NOT a GM)' : 'TBD');
    h += '<tr><td>' + esc(s.name) + '</td><td>' + esc(s.day) + '</td><td>' + esc(s.brand) + '</td><td>' + esc(s.arena) + '</td><td class="tbd">' + gmCell + '</td><td>' + esc(s.status) + '</td></tr>';
  });
  h += '</table>';
  h += '<p class="tbd">TBD weekly slots (10): ' + DATA.tbdWeeklySlots.map(function (t) { return esc(t.brand); }).join(', ') + ' — names are in the books; search the TXT files, do not invent.</p>';
  h += '<p>UNI_Action registry: ' + DATA.universe.uniActions.namedCount + ' of ' + DATA.universe.uniActions.total + ' names in hand (' + DATA.universe.uniActions.namedInHand.join(', ') + '); ' + DATA.universe.uniActions.unnamedCount + ' TBD.</p>';
  h += '<p class="extra">WWE extras: ' + DATA.wweExtras.universeShowsDecoded.total + ' decoded 2K26 Universe shows, ' + DATA.wweExtras.universeShowsDecoded.namedCount + ' names in hand (' + DATA.wweExtras.universeShowsDecoded.namedInHand.join(', ') + '); weekly templates: ' + DATA.wweExtras.weeklyTemplates.join(', ') + '.</p>';
  el.innerHTML = h;
}
var API = { version: DATA.version, ordering: DATA.ordering, listShows: listShows, getShow: getShow,
  showProfile: showProfile, startRivalry: startRivalry, bookMatch: bookMatch, simShow: simShow,
  draftMove: draftMove, draftCount: function () { return draftState.count; },
  rivalryLog: function () { return rivalryLog.slice(); }, render: render };
"""

# ---------------------------------------------------------------- GM MODE
GM_BODY = """
var DATA = __DATA__;
var MAX_DRAFTED = 8;
var draftState = { count: 0, moves: [] };
var seasonState = null;

function esc(s) { return String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;'); }
function listTables() {
  var named = DATA.mygm.tablesNamed.map(function (n) { return { name: n, valuesInHand: false, status: 'STRUCTURE ONLY — values inside unextracted .jsfb MISSING from the decoded base in hand' }; });
  for (var i = 0; i < DATA.mygm.tablesUnnamedCount; i++)
    named.push({ name: 'TBD-table-' + (i + 1), valuesInHand: false, status: 'TBD — table name NOT in hand; do not invent' });
  return named;
}
function getTable(name) {
  var t = listTables();
  for (var i = 0; i < t.length; i++) if (t[i].name === name) return { ok: true, table: t[i] };
  return { ok: false, reason: 'Unknown MyGM table: ' + name, tablesNamed: DATA.mygm.tablesNamed };
}
function listGMs() {
  return { confirmed: DATA.mygm.gms.confirmed, managers: DATA.mygm.gms.managers,
    notGMs: DATA.mygm.gms.notGMs, tbdBrands: DATA.mygm.gms.tbdBrands,
    showsWithNamedGM: DATA.mygm.gms.showsWithNamedGM, rule: DATA.mygm.gms.rule };
}
function listManagers() { return DATA.mygm.gms.managers.slice(); }
function pickGM(showId, gmId) {
  var show = null;
  for (var i = 0; i < DATA.weeklyShows.length; i++) if (DATA.weeklyShows[i].id === showId) show = DATA.weeklyShows[i];
  if (!show) return { ok: false, reason: 'Unknown show id: ' + showId };
  var gm = null;
  DATA.mygm.gms.confirmed.forEach(function (g) { if (g.id === gmId) gm = g; });
  if (!gm) {
    var mgr = null;
    DATA.mygm.gms.managers.forEach(function (m) { if (m.showId === showId) mgr = m; });
    if (mgr) return { ok: false, reason: 'Not a GM: ' + mgr.name + ' is the ' + mgr.role + ' of ' + show.name +
      '. The books never call a Show Runner/Manager a General Manager. Only Cody Callahan and Hall Nighter are ever called GM.',
      manager: mgr };
    return { ok: false, reason: 'Unknown GM id: ' + gmId + '. Confirmed GMs: Cody Callahan, Hall Nighter. Use listGMs().', confirmed: DATA.mygm.gms.confirmed };
  }
  if (!gm.showId) return { ok: false, reason: gm.name + ' is GM of ' + gm.of + ' — not a weekly show GM. Cannot assign to ' + show.name + '.' };
  if (gm.showId !== showId) return { ok: false, reason: gm.name + ' is GM of ' + gm.of + ' — not of ' + show.name + '. The books do not move GMs between shows.' };
  return { ok: true, assignment: { show: show.name, gm: gm.name, gmConfirmed: true, source: gm.source } };
}
function setBudget(amount, currency) {
  return { ok: false, reason: 'No budget values exist in any source in hand. GM mode refuses to invent a budget. Budget stays null until decoded from the 2K26 files or set by the owner.',
    attempted: { amount: amount, currency: currency }, budget: null };
}
function startSeason() {
  var missing = [];
  DATA.weeklyShows.forEach(function (s) {
    if (!s.gm || !s.gm.name) missing.push(s.name + ': GM unconfirmed');
    if (s.participants === 'TBD') missing.push(s.name + ': roster TBD');
  });
  DATA.tbdWeeklySlots.forEach(function (t) { missing.push(t.brand + ': weekly show name TBD'); });
  return { ok: false, reason: 'Season cannot start: ' + missing.length + ' blockers. A 50-week season needs a confirmed GM and a roster per show.',
    seasonWeeks: DATA.mygm.seasonWeeks, blockers: missing };
}
function draftMove(wrestler, fromShowId, toShowId) {
  var known = false;
  DATA.rosters.people.forEach(function (p) { if (p.name === wrestler) known = true; });
  if (!known) return { ok: false, reason: 'Unknown wrestler (not in the books in hand): ' + wrestler };
  if (draftState.count >= MAX_DRAFTED)
    return { ok: false, reason: 'Draft limit reached: max ' + MAX_DRAFTED + ' drafted per playthrough (2K26 rule).', drafted: draftState.count };
  draftState.count++;
  var m = { wrestler: wrestler, from: fromShowId, to: toShowId };
  draftState.moves.push(m);
  return { ok: true, move: m, drafted: draftState.count, remaining: MAX_DRAFTED - draftState.count };
}
function seasonFacts() {
  return { weeks: DATA.mygm.seasonWeeks, factsInHand: DATA.mygm.seasonFactsInHand,
    stars: DATA.mygm.stars, powerCards: DATA.mygm.powerCards, dramas: DATA.mygm.dramas };
}
function render(el) {
  var h = '<h2>BANNON GM MODE (Promoter) — MyGM 30-table structure</h2>';
  h += '<p>50-week default season. ' + esc(DATA.mygm.seasonFactsInHand) + '</p>';
  h += '<p>Confirmed GMs (the only two people ever called GM in the books): '
    + DATA.mygm.gms.confirmed.map(function (g) { return esc(g.name + ' — ' + g.of); }).join('; ')
    + '. Shows with a named GM: ' + esc(DATA.mygm.gms.showsWithNamedGM) + ' (UNLOCKED — Cody). '
    + 'Show Runners/Managers (NOT GMs): ' + DATA.mygm.gms.managers.length + ' listed. TBD brands: ' + DATA.mygm.gms.tbdBrands.join(', ') + '.</p>';
  h += '<p>Tables: ' + DATA.mygm.tablesNamedCount + ' of ' + DATA.mygm.tablesTotal + ' named; '
    + DATA.mygm.tablesUnnamedCount + ' TBD. Stars: ' + DATA.mygm.stars.total + ' decoded, '
    + DATA.mygm.stars.namesInHand + ' names in hand. Power Cards: ' + DATA.mygm.powerCards.cardsWired + ' wired (toggleable, structure only).</p>';
  h += '<p class="tbd">Budget: TBD — refused, never invented.</p>';
  h += '<p class="extra">WWE extras: 3 new playable GMs and 11 new PLEs in 2K26 — 0 names in hand; kept as extras, TBD.</p>';
  el.innerHTML = h;
}
var API = { version: DATA.version, ordering: DATA.ordering, listTables: listTables, getTable: getTable,
  listGMs: listGMs, listManagers: listManagers, pickGM: pickGM, setBudget: setBudget, startSeason: startSeason,
  draftMove: draftMove, draftCount: function () { return draftState.count; },
  seasonFacts: seasonFacts, render: render };
"""

# ---------------------------------------------------------------- ROSTERS
ROSTER_BODY = """
var DATA = __DATA__;

function esc(s) { return String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;'); }
function getRoster(brandKey) {
  for (var i = 0; i < DATA.rosters.brands.length; i++) {
    var r = DATA.rosters.brands[i];
    if (r.brand === brandKey) return { ok: true, roster: r };
  }
  return { ok: false, reason: 'Unknown brand: ' + brandKey };
}
function listPeople() { return DATA.rosters.people.slice(); }
function findPerson(name) {
  for (var i = 0; i < DATA.rosters.people.length; i++)
    if (DATA.rosters.people[i].name === name) return { ok: true, person: DATA.rosters.people[i] };
  return { ok: false, reason: 'Unknown person (not in the books in hand): ' + name };
}
function assignPerson(name, brandKey) {
  var p = findPerson(name);
  if (!p.ok) return p;
  return { ok: false, reason: 'Cannot assign ' + name + ' to ' + brandKey + ': roster assignment is TBD (owner decision). ' +
    'Faction membership and home are book facts, not roster assignments. Lane 1 (rosters-from-books.md) does not exist yet — do the TXT grep first.' };
}
function gaps() { return DATA.gaps.slice(); }
function model() { return DATA.rosters.model; }
function render(el) {
  var h = '<h2>BANNON ROSTERS — per brand / show</h2>';
  h += '<p class="tbd">Rosters FULLY wired: 0 of ' + DATA.rosters.brands.length + ' brands. Partial, era-pinned: '
    + DATA.counts.rostersPartial + ' brands. Groups-only: SHINOBI. Zero book presence: ' + DATA.counts.rostersTbd + ' brands. '
    + DATA.rosters.peopleCount + ' book-named people are listed with faction + home; nobody is assigned to a single show roster '
    + 'without an era snapshot (Bk3 / Bk4 / Bk5-Act-I / Bk5-post-Crash / Bk5-pt2).</p>';
  h += '<table><tr><th>Brand</th><th>Show</th><th>Members</th><th>Associated factions</th><th>Status</th></tr>';
  DATA.rosters.brands.forEach(function (r) {
    h += '<tr><td>' + esc(r.brand) + '</td><td>' + esc(r.showId || '—') + '</td><td>' + r.members.length + '</td><td>' + esc(r.associatedFactions.join('; ')) + '</td><td class="tbd">' + esc(r.status) + '</td></tr>';
  });
  h += '</table>';
  h += '<p>Stables / tag teams: ' + DATA.rosters.teams.total + ' decoded (Tier 0), ' + DATA.rosters.teams.namesInHand + ' names in hand — structure only.</p>';
  el.innerHTML = h;
}
var API = { version: DATA.version, ordering: DATA.ordering, getRoster: getRoster, listPeople: listPeople,
  findPerson: findPerson, assignPerson: assignPerson, gaps: gaps, model: model, render: render };
"""

BRICKS = [
    ("BANNON_UNIVERSE.html", "BANNON UNIVERSE — weekly shows, show profiles, Universe booking",
     "bannon-universe", UNIVERSE_BODY),
    ("BANNON_GM_MODE.html", "BANNON GM MODE (Promoter) — MyGM 30-table structure",
     "bannon-gm-mode", GM_BODY),
    ("BANNON_ROSTERS.html", "BANNON ROSTERS — roster data model per brand/show",
     "bannon-rosters", ROSTER_BODY),
]

for fname, title, div_id, body in BRICKS:
    ns = {"BANNON_UNIVERSE.html": "BANNON_UNIVERSE",
          "BANNON_GM_MODE.html": "BANNON_GM_MODE",
          "BANNON_ROSTERS.html": "BANNON_ROSTERS"}[fname]
    full_script = iife(ns, body.replace("__DATA__", esc_js(DATA)))
    out = HDR.format(title=title) + "\n" + html_shell(title, div_id, full_script)
    with open(os.path.join(HERE, fname), "w") as f:
        f.write(out)
    print("wrote", fname, len(out), "bytes")
