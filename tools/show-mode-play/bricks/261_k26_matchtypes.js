// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 261 of 274, 8387 chars, sha256 71bd6836568e08f5…
// DO NOT EDIT the body below; the harness loads it as-is.

(function(){
'use strict';
/* __DATA_JSON__ */
var DATA = {"types":[["singles","Singles",["PinSubmission"]],["tag_2v2","Tag Team",["PinSubmission"]],["tag_3v3","6-Man Tag",["PinSubmission"]],["tag_2v3","Handicap Tag 2v3",["PinSubmission"]],["triple_threat","Triple Threat",["PinSubmission"]],["fatal_4way","Fatal 4-Way",["PinSubmission"]],["multi_5man","5-Man",["PinSubmission","OverTheTopRope"]],["multi_6man","6-Man",["PinSubmission","OverTheTopRope"]],["multi_7man","7-Man",["PinSubmission","OverTheTopRope"]],["multi_8man","8-Man",["PinSubmission","OverTheTopRope"]],["royal_rumble","Royal Rumble",["OverTheTopRope"]],["elimination_chamber","Elimination Chamber",["PinSubmission"]],["wargames","WarGames",["PinSubmission"]],["mitb_ladder","Money in the Bank / Ladder",["GrabHangingObject"]],["steel_cage","Steel Cage",["ClimbOutOfTheCage","ForceOutOfTheCage","PinSubmission"]],["hiac","Hell in a Cell",["PinSubmission"]],["inferno","Inferno",["CatchOnFire"]],["ambulance","Ambulance",["TrapInObject"]],["casket","Casket",["TrapInObject"]],["last_man_standing","Last Man Standing",["LastManStanding","KO"]],["i_quit","I Quit",["IQuit"]],["iron_man","Iron Man",["Ironman"]],["three_stages_of_hell","3 Stages of Hell",["PinSubmission"]],["first_blood","First Blood",["FirstBlood"]],["table","Table",["TableBreak"]],["finisher_match","Finisher Match",["FinisherMatch"]],["gauntlet","Gauntlet",["PinSubmission"]],["dumpster","Dumpster",["TrapInObject"]],["underground","Underground",["KO"]],["submission_match","Submission",["PinSubmission"]],["falls_count_anywhere","Falls Count Anywhere",["Falls","PinSubmission"]],["battle_royal","Battle Royal",["OverTheTopRope"]],["extreme_rules","Extreme Rules",["PinSubmission"]]],"winConditions":["CatchOnFire","ClimbOutOfTheCage","Falls","FinisherMatch","FirstBlood","ForceOutOfTheCage","GrabHangingObject","IQuit","Ironman","KO","LastManStanding","OverTheTopRope","PinSubmission","TableBreak","TrapInObject"],"ruleSettings":["BloodEnabled","DQ","Elimination","EntranceInterval","EntranceRunIn","Falls","MidMatchRunIn","PinMiniGame","PostMatchRunIn","RingCapacity","RingOut","RopeBreak","SubmissionMiniGame","TeamAdvantage","TimeLimit","VitalityRegen"],"envSettings":["DefaultFinisher","DefaultHealth","HIACType","SteelCageType","UndergroundSpectators"],"minigames":["pin","submission","ladder","cage_escape","royal_rumble","comeback","trading_blows","last_man_standing","quit_match","super_finisher","hotspot"]};

var LS_STORE = 'bannon_2k26_matchtypes';
var enabled = true;
try{ enabled = window.localStorage.getItem(LS_STORE) !== '0'; }catch(e){}

var TYPES = {};
DATA.types.forEach(function(t){ TYPES[t[0]] = { id:t[0], name:t[1], winConditions:t[2] }; });
/* Rule defaults that follow directly from the type's own definition.
   Everything else stays at Bannon's current default until
   MatchCreatorTables.jsfb is extracted and the real per-type values land. */
var RULE_DEFAULTS = {
  extreme_rules: { dq:false, weapons:true },
  falls_count_anywhere: { countOut:false },
  submission_match: { winBy:'submission' },
  iron_man: { timed:true },
  royal_rumble: { overTopRope:true, timedEntries:true },
  battle_royal: { overTopRope:true },
  last_man_standing: { pin:false, ko:true },
  i_quit: { pin:false, quit:true },
  inferno: { pin:false, catchOnFire:true },
  ambulance: { pin:false, trapInObject:'ambulance' },
  casket: { pin:false, trapInObject:'casket' },
  dumpster: { pin:false, trapInObject:'dumpster' },
  mitb_ladder: { pin:false, grabHanging:true },
  steel_cage: { pin:true, cageEscape:true },
  first_blood: { pin:false, firstBlood:true },
  table: { pin:false, tableBreak:true },
  finisher_match: { pin:false, finisherOnly:true },
  underground: { pin:false, ko:true, ropeBreak:false }
};
function listTypes(){ return DATA.types.map(function(t){ return TYPES[t[0]]; }); }
function getType(id){ return TYPES[id] || null; }
function applyToMatch(setup, typeId){
  var t = TYPES[typeId]; if(!t) return null;
  setup = setup || {};
  setup.matchType2k26 = t.id;
  setup.matchTypeName = t.name;
  setup.winConditions = t.winConditions.slice();
  var d = RULE_DEFAULTS[t.id];
  if(d){ Object.keys(d).forEach(function(k){ setup[k] = d[k]; }); }
  setup.rulesPending2k26 = 'Per-type rule values pending MatchCreatorTables.jsfb extraction';
  return setup;
}
/* Extend BANNON_RULES.MATCH_TYPES in whichever shape it has. */
function install(){
  try{
    if(!window.BANNON_RULES) return;
    var mt = window.BANNON_RULES.MATCH_TYPES;
    if(Array.isArray(mt)){
      listTypes().forEach(function(t){
        if(!mt.some(function(x){ return x && (x.id === t.id || x === t.id); })) mt.push(t);
      });
    } else if(mt && typeof mt === 'object'){
      listTypes().forEach(function(t){ if(!mt[t.id]) mt[t.id] = t; });
    }
  }catch(e){}
}
install();
if(document.readyState === 'loading'){ document.addEventListener('DOMContentLoaded', install); }
try{ setTimeout(install, 1500); }catch(e){}

/* ---- Match creator panel (menu-only) ---- */
function openCreator(setup){
  if(!enabled) return null;
  var existing = document.getElementById('k26-matchtypes');
  if(existing) existing.remove();
  var panel = document.createElement('div');
  panel.id = 'k26-matchtypes';
  panel.style.cssText = 'position:fixed;inset:8% 6%;z-index:9999;background:#0d0d12;color:#eee;font-family:system-ui,sans-serif;border:2px solid #c9a227;border-radius:12px;padding:18px;overflow:auto;';
  var rows = DATA.types.map(function(t){
    return '<tr><td style="padding:6px 8px;border-bottom:1px solid #222;color:#eee">' + t[1] + '</td>' +
      '<td style="padding:6px 8px;border-bottom:1px solid #222;color:#aaa">' + t[2].join(', ') + '</td>' +
      '<td style="padding:6px 8px;border-bottom:1px solid #222"><button data-mt="'+t[0]+'" style="padding:4px 10px;background:#c9a227;color:#000;border:0;border-radius:6px">Use</button></td></tr>';
  }).join('');
  panel.innerHTML =
    '<h2 style="margin:0 0 4px;color:#ffd700">Match Creator — WWE 2K26</h2>' +
    '<p style="margin:0 0 12px;color:#aaa;font-size:13px">33 match types from 2K26\'s HUD layouts + win conditions. ' +
    'Rule options in hand: ' + DATA.winConditions.length + ' win conditions, ' + DATA.ruleSettings.length + ' rule settings, ' + DATA.envSettings.length + ' environment settings. ' +
    'Per-type rule values pending MatchCreatorTables.jsfb extraction.</p>' +
    '<table style="width:100%;border-collapse:collapse;font-size:14px"><tr><th style="text-align:left;padding:6px 8px;color:#ffd700">Match type</th><th style="text-align:left;padding:6px 8px;color:#ffd700">Win by</th><th></th></tr>' + rows + '</table>' +
    '<p style="color:#aaa;font-size:13px;margin:12px 0">Minigames wired: ' + DATA.minigames.join(', ') + '.</p>' +
    '<button id="k26mt-close" style="padding:10px 18px;background:#333;color:#fff;border:0;border-radius:8px">Close</button>';
  document.body.appendChild(panel);
  panel.querySelectorAll('[data-mt]').forEach(function(btn){
    btn.addEventListener('click', function(){
      var s = applyToMatch(setup || (window.MATCH_SETUP = window.MATCH_SETUP || {}), btn.getAttribute('data-mt'));
      if(s && window.BANNON_UI && typeof window.BANNON_UI.showToast === 'function'){
        window.BANNON_UI.showToast('Match type: ' + s.matchTypeName);
      }
      panel.remove();
    });
  });
  document.getElementById('k26mt-close').addEventListener('click', function(){ panel.remove(); });
  return panel;
}

window.BANNON_2K26_MATCHTYPES = {
  list: listTypes, get: getType,
  winConditions: DATA.winConditions.slice(),
  ruleSettings: DATA.ruleSettings.slice(),
  envSettings: DATA.envSettings.slice(),
  minigames: DATA.minigames.slice(),
  applyToMatch: applyToMatch,
  openCreator: openCreator,
  isEnabled: function(){ return enabled; },
  setEnabled: function(v){
    enabled = !!v;
    try{ window.localStorage.setItem(LS_STORE, enabled ? '1' : '0'); }catch(e){}
  },
  status: function(){
    var mt = window.BANNON_RULES && window.BANNON_RULES.MATCH_TYPES;
    return { enabled:enabled, types:DATA.types.length,
      winConditions:DATA.winConditions.length, ruleSettings:DATA.ruleSettings.length,
      envSettings:DATA.envSettings.length, minigames:DATA.minigames.length,
      rulesExtended:!!mt };
  }
};
try{ console.log('%c[BANNON_2K26_MATCHTYPES] live — 33 2K26 match types + rules + minigames', 'color:#ffd700'); }catch(e){}
})();
