'use strict';
// Generate tools/bricks-2k26/BANNON_2K26_TIER0.html from payload/ registries.
// Follows the PR #174 sweep brick pattern: IIFE, __DATA_JSON__, kill switch,
// status(), console banner, menu-only editor panel, wrap-never-replace hooks.
const fs = require('node:fs');
const W = '/home/hatch/workspace/bannon-2k26-boltin/pull-tiers/';
const P = W + 'payload/';
const load = (n) => JSON.parse(fs.readFileSync(P + n, 'utf8'));

const ent = load('wwe2k26-tier0-entrance-assignments.json');
const teams = load('wwe2k26-tier0-teams.json');
const mc = load('wwe2k26-match-creator-tables.json');
const uni = load('wwe2k26-universe-data.json');
const stars = load('wwe2k26-mygm-stars.json');
const t23 = load('wwe2k26-tier23-tables.json');

// Compact brick DATA (lookup subsets; full registries live as JSON files).
const tronByChar = {};
const teamTrons = [];
for (const t of ent.tron) {
  const [, charId, , , , movie, c6, c7, c8, c9, c10, c11, c12] = t;
  if (typeof charId === 'number' && typeof movie === 'string') tronByChar[charId] = [movie, c6, c7, c8, c9, c10, c11, c12];
  else if (typeof movie === 'string') teamTrons.push([t[0], movie]);
}
const starByChar = {};
for (const s of stars.stars) {
  const [charId, f2, name, f4, f5, , , f9, f10] = s;
  starByChar[charId] = [name, typeof f2 === 'string' ? f2 : null, typeof f5 === 'string' ? f5 : null, f4, f9, f10];
}
const teamRows = teams.teams.map((t, i) => [i, t[0], t[1].map((m) => m[0]), t[3] ? t[3][1] : null, t[4] ? t[4][0] : null]);
const entranceByRow = {};
for (const r of ent.entrance_sets) entranceByRow[r[0]] = [r[3], r[4], r[5], r[6], r[7], r[8]];
const victoryByRow = {};
for (const r of ent.victory) victoryByRow[r[0]] = [r[4], r[5], r[6], r[7], r[8], r[9]];
// Universe f5 (charId pairs) + f6 (charId stats): field-indexed per registry.
const uniF5 = uni.sections.f5.records;
const uniF6 = uni.sections.f6.records;
const uniF6Fields = uni.sections.f6.fields;
const uniF5Fields = uni.sections.f5.fields;

const DATA = {
  tronByChar,
  teamTrons,
  starByChar,
  teams: teamRows,
  entranceByRow,
  victoryByRow,
  matchConfigs: mc.configs,
  matchDefs: mc.definitions,
  shows: uni.shows,
  uniF5Fields,
  uniF5,
  uniF6Fields,
  uniF6,
  tagFinishers: t23.tag_finishers,
  starPhrases: stars.star_phrases,
};
const dataJson = JSON.stringify(DATA);
console.log('brick DATA bytes:', dataJson.length);

const html = `<!-- BANNON_2K26_TIER0 v1.0.0 — 2K26 Tier 0/2-3 decoded tables (bf02 + bf01 subsets).
     Source: WWE 2K26 v1.06, decoded 2026-11-20 by lane bannon-2k26-boltin/pull-tiers.
     Files: EntranceListData, VictoryListData, SuperStarTronSetup, TeamsTable,
     MatchCreatorTables, UniverseData, GMMode/stars + StarPhrases, TagFinisherData,
     RefereeSelect, WeightClassData, LocationsData, StringDatabases, GameplayGroup
     + MotionParameterGroup (structural summaries). Full registries:
     assets/creation/wwe2k26-tier0-*.json, assets/matchtypes/wwe2k26-match-creator-tables.json,
     assets/modes/wwe2k26-universe-data.json + wwe2k26-mygm-stars.json,
     assets/data/wwe2k26-tier23-tables.json. Decode notes: docs/2K26-PULL-TIERS.md.
     Field meanings are VERIFIED only where a join is stated in the docs; raw
     field indices carry no invented meaning. Sdb strings are BLOCKED (2K26 .sdb
     files are file-level encrypted) — names here come from GMMode/stars.jsfb.
     Kill switch: localStorage bannon_2k26_tier0 = "off". -->
<script>
(function () {
  'use strict';
  if (typeof localStorage !== 'undefined') {
    try { if (localStorage.getItem('bannon_2k26_tier0') === 'off') { console.log('[TIER0] disabled via kill switch'); return; } } catch (e) {}
  }
  /* __DATA_JSON__ */
  var DATA = ${dataJson};
  var tronByChar = DATA.tronByChar, starByChar = DATA.starByChar;
  var teams = DATA.teams, entranceByRow = DATA.entranceByRow, victoryByRow = DATA.victoryByRow;
  var matchConfigs = DATA.matchConfigs, matchDefs = DATA.matchDefs;
  var shows = DATA.shows, uniF5 = DATA.uniF5, uniF6 = DATA.uniF6;
  var uniF5Fields = DATA.uniF5Fields, uniF6Fields = DATA.uniF6Fields;
  var tagFinishers = DATA.tagFinishers, starPhrases = DATA.starPhrases;

  var teamByCharCache = null;
  function teamByChar() {
    if (teamByCharCache) return teamByCharCache;
    var m = {};
    teams.forEach(function (t) {
      t[2].forEach(function (cid) { (m[cid] = m[cid] || []).push(t[0]); });
    });
    teamByCharCache = m;
    return m;
  }
  function maskBits(mask) {
    var out = [];
    for (var i = 0; i < 32; i++) if (mask & (1 << i)) out.push(i);
    return out;
  }

  var api = {
    version: '1.0.0',
    source: 'WWE 2K26 v1.06 bf02/bf01 decoded tables (2026-11-20)',
    // -- names (from GMMode/stars.jsfb; 479 superstars, Sdb-free) --
    nameFor: function (charId) { var s = starByChar[charId]; return s ? s[0] : null; },
    mygmStar: function (charId) {
      var s = starByChar[charId];
      if (!s) return null;
      return { charId: charId, name: s[0], nickname: s[1], lastName: s[2], f4: s[3], f9: s[4], f10: s[5] };
    },
    starCount: function () { return Object.keys(starByChar).length; },
    // -- titantron / victory / entrance --
    tronFor: function (charId) {
      var t = tronByChar[charId];
      return t ? { movie: t[0], chase: t.slice(1) } : null;
    },
    teamTrons: function () { return DATA.teamTrons.slice(); },
    entranceFor: function (rowKey) {
      var r = entranceByRow[rowKey];
      if (!r) return null;
      return { rowKey: rowKey, f4: r[0], f5: r[1], f6: r[2], f7: r[3], f8: r[4], f9: r[5] };
    },
    victoryFor: function (rowKey) {
      var r = victoryByRow[rowKey];
      if (!r) return null;
      return { rowKey: rowKey, f4: r[0], f5: r[1], f6: r[2], f7: r[3], f8: r[4], f9: r[5] };
    },
    // Resolve a victory/entrance motion id through the sweep entrance brick when present.
    motionFor: function (motionId) {
      var e = window.BANNON_2K26_ENTRANCE;
      if (e && typeof e.motionFor === 'function') return e.motionFor(motionId);
      return null;
    },
    // -- teams --
    teamById: function (idx) {
      var t = teams[idx];
      if (!t) return null;
      return { index: t[0], teamId: t[1], members: t[2].slice(), tableAId: t[3], tableBId: t[4] };
    },
    teamsFor: function (charId) {
      var idxs = teamByChar()[charId] || [];
      return idxs.map(function (i) { return api.teamById(i); });
    },
    teamCount: function () { return teams.length; },
    tagFinisherFor: function (a, b) {
      for (var i = 0; i < tagFinishers.length; i++) {
        var t = tagFinishers[i];
        if ((t[0] === a && t[1] === b) || (t[0] === b && t[1] === a)) return { charA: t[0], charB: t[1], finisherId: t[2], f3: t[3] };
      }
      return null;
    },
    starPhraseFor: function (charId) {
      for (var i = 0; i < starPhrases.length; i++) if (starPhrases[i][0] === charId) return { charId: charId, f1: starPhrases[i][1], sdbHash: starPhrases[i][2] };
      return null;
    },
    // -- match creator (156 configs; bit i = slot i enabled, value always 0) --
    matchConfig: function (i) {
      var c = matchConfigs[i];
      if (!c) return null;
      return { index: i, winMask: c[0], ruleMask: c[1], envMask: c[2],
        winEnabled: maskBits(c[0]), ruleEnabled: maskBits(c[1]), envEnabled: maskBits(c[2]) };
    },
    matchConfigCount: function () { return matchConfigs.length; },
    matchDefs: function () { return matchDefs; },
    // -- universe --
    universeShows: function () { return shows.map(function (s) { return { index: s[0], name: s[1] }; }); },
    universePairs: function () {
      return uniF5.map(function (r) {
        var o = {};
        uniF5Fields.forEach(function (f, i) { o[f] = r[i]; });
        return o;
      });
    },
    universeStatsFor: function (charId) {
      for (var i = 0; i < uniF6.length; i++) {
        if (uniF6[i][0] === charId) {
          var o = {};
          uniF6Fields.forEach(function (f, j) { o[f] = uniF6[i][j]; });
          return o;
        }
      }
      return null;
    },
    status: function () {
      return {
        version: api.version,
        stars: api.starCount(), trons: Object.keys(tronByChar).length,
        teams: teams.length, entranceRows: Object.keys(entranceByRow).length,
        victoryRows: Object.keys(victoryByRow).length, matchConfigs: matchConfigs.length,
        shows: shows.length, universePairs: uniF5.length, universeStats: uniF6.length,
        tagFinishers: tagFinishers.length, starPhrases: starPhrases.length,
        siblings: {
          entrance: !!window.BANNON_2K26_ENTRANCE,
          matchtypes: !!window.BANNON_2K26_MATCHTYPES,
          modes: !!window.BANNON_2K26_MODES,
        },
      };
    },
  };
  window.BANNON_2K26_TIER0 = api;

  // Extend the sweep entrance brick at runtime when it is present (never replace it).
  function extendSiblings() {
    var e = window.BANNON_2K26_ENTRANCE;
    if (e && !e.tier0) {
      e.tier0 = api;
      if (typeof e.entranceFor !== 'function') e.entranceFor = api.entranceFor;
      if (typeof e.victoryFor !== 'function') e.victoryFor = api.victoryFor;
      if (typeof e.tronFor !== 'function') e.tronFor = api.tronFor;
    }
    var m = window.BANNON_2K26_MODES;
    if (m && !m.tier0) {
      m.tier0 = api;
      if (typeof m.universeShows !== 'function') m.universeShows = api.universeShows;
      if (typeof m.mygmStar !== 'function') m.mygmStar = api.mygmStar;
    }
  }
  extendSiblings();
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', extendSiblings);
  setTimeout(extendSiblings, 1500);

  // Menu-only editor panel: charId lookup (name / tron / teams). No in-match UI.
  function installPanel() {
    try {
      if (document.getElementById('bannon-tier0-panel')) return;
      var host = document.querySelector('[data-bannon-menu], .bannon-menu, #menu, body');
      if (!host) return;
      var d = document.createElement('div');
      d.id = 'bannon-tier0-panel';
      d.style.cssText = 'border:1px solid #888;padding:8px;margin:8px 0;font:12px/1.5 system-ui,sans-serif;';
      d.innerHTML = '<b>2K26 Tier 0 tables</b> <span style="opacity:.7">(bf02 decoded; Sdb names blocked)</span><br>' +
        '<label>charId <input id="bannon-tier0-cid" type="number" value="100" style="width:80px"></label> ' +
        '<button id="bannon-tier0-go">Look up</button> <span id="bannon-tier0-out"></span>';
      host.appendChild(d);
      d.querySelector('#bannon-tier0-go').addEventListener('click', function () {
        var cid = parseInt(d.querySelector('#bannon-tier0-cid').value, 10);
        var out = [];
        var s = api.mygmStar(cid);
        out.push(s ? s.name : 'no star');
        var t = api.tronFor(cid);
        out.push(t ? t.movie : 'no tron');
        var tm = api.teamsFor(cid);
        out.push(tm.length ? 'teams: ' + tm.map(function (x) { return x.index; }).join(',') : 'no team');
        d.querySelector('#bannon-tier0-out').textContent = out.join(' | ');
      });
    } catch (err) { console.warn('[TIER0] panel install failed', err); }
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', installPanel);
  else installPanel();
  setTimeout(installPanel, 1500);

  console.log('[BANNON_2K26_TIER0 v1.0.0] ' + api.starCount() + ' stars, ' + Object.keys(tronByChar).length +
    ' trons, ' + teams.length + ' teams, ' + Object.keys(entranceByRow).length + ' entrance rows, ' +
    Object.keys(victoryByRow).length + ' victory rows, ' + matchConfigs.length + ' match configs, ' +
    shows.length + ' universe shows. Kill switch: localStorage bannon_2k26_tier0 = "off".');
})();
</script>
`;

fs.mkdirSync(W + 'brick/', { recursive: true });
fs.writeFileSync(W + 'brick/BANNON_2K26_TIER0.html', html);
console.log('brick bytes:', html.length);
